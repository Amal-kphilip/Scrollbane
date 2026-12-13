-- Scrollbane Initial Schema + RLS + Cohort & Leaderboard RPCs

create extension if not exists pgcrypto;

-- 1. Profiles
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    username text unique not null check (char_length(username) between 3 and 24),
    avatar_color text not null default '#0A3DFF',
    created_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

create policy "profiles_select_own"
on public.profiles for select
to authenticated
using ((select auth.uid()) = id);

create policy "profiles_insert_own"
on public.profiles for insert
to authenticated
with check ((select auth.uid()) = id);

create policy "profiles_update_own"
on public.profiles for update
to authenticated
using ((select auth.uid()) = id)
with check ((select auth.uid()) = id);

-- 2. Session Events (client submits via Edge Function; read-only for own rows)
create table if not exists public.session_events (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    idempotency_key text unique not null,
    started_at timestamptz not null,
    ended_at timestamptz not null,
    elapsed_ms bigint not null check (elapsed_ms >= 0),
    planned_ms bigint not null check (planned_ms > 0),
    mode text not null check (mode in ('ALL_APPS', 'SPECIFIC_APPS')),
    strict boolean not null default false,
    status text not null check (status in ('COMPLETED', 'CANCELLED', 'EMERGENCY_UNLOCKED')),
    source_type text not null default 'MANUAL',
    schedule_id text,
    emergency_unlock_reason text,
    created_at timestamptz not null default now()
);

create index if not exists idx_session_events_user_time
    on public.session_events (user_id, started_at desc);

alter table public.session_events enable row level security;

create policy "session_events_select_own"
on public.session_events for select
to authenticated
using ((select auth.uid()) = user_id);

-- 3. XP Ledger (server-authoritative, read-only for client)
create table if not exists public.xp_ledger (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    amount int not null,
    reason text not null,
    source_id text unique not null,
    created_at timestamptz not null default now()
);

create index if not exists idx_xp_ledger_user_created
    on public.xp_ledger (user_id, created_at desc);

alter table public.xp_ledger enable row level security;

create policy "xp_ledger_select_own"
on public.xp_ledger for select
to authenticated
using ((select auth.uid()) = user_id);

-- 4. User Stats (server-authoritative, read-only for client)
create table if not exists public.user_stats (
    user_id uuid primary key references auth.users(id) on delete cascade,
    total_xp int not null default 0,
    streak int not null default 0,
    last_active_date date,
    best_day_ms bigint not null default 0,
    current_tier int not null default 1 check (current_tier between 1 and 5),
    updated_at timestamptz not null default now()
);

alter table public.user_stats enable row level security;

create policy "user_stats_select_own"
on public.user_stats for select
to authenticated
using ((select auth.uid()) = user_id);

-- 5. Leagues & Cohorts
create table if not exists public.leagues (
    tier int primary key,
    name text not null,
    min_rank_promote int not null,
    max_rank_demote int not null
);

insert into public.leagues (tier, name, min_rank_promote, max_rank_demote) values
    (1, 'Bronze League', 20, 31),
    (2, 'Silver League', 20, 26),
    (3, 'Gold League', 20, 26),
    (4, 'Sapphire League', 20, 26),
    (5, 'Diamond League', 0, 26)
on conflict (tier) do nothing;

alter table public.leagues enable row level security;

create policy "leagues_select_authenticated"
on public.leagues for select
to authenticated
using (true);

create table if not exists public.league_cohorts (
    id uuid primary key default gen_random_uuid(),
    week_start date not null,
    tier int not null references public.leagues(tier),
    created_at timestamptz not null default now()
);

create index if not exists idx_league_cohorts_week_tier
    on public.league_cohorts (week_start, tier);

alter table public.league_cohorts enable row level security;

create table if not exists public.cohort_members (
    cohort_id uuid not null references public.league_cohorts(id) on delete cascade,
    user_id uuid not null references auth.users(id) on delete cascade,
    weekly_xp int not null default 0,
    joined_at timestamptz not null default now(),
    primary key (cohort_id, user_id)
);

create index if not exists idx_cohort_members_leaderboard
    on public.cohort_members (cohort_id, weekly_xp desc);

alter table public.cohort_members enable row level security;

create policy "league_cohorts_select_own"
on public.league_cohorts for select
to authenticated
using (
    exists (
        select 1 from public.cohort_members cm
        where cm.cohort_id = id and cm.user_id = (select auth.uid())
    )
);

create policy "cohort_members_select_own_cohort"
on public.cohort_members for select
to authenticated
using (
    exists (
        select 1 from public.cohort_members my_cm
        where my_cm.cohort_id = cohort_id and my_cm.user_id = (select auth.uid())
    )
);

-- Helper: current UTC Monday date
create or replace function public.current_week_start_utc()
returns date
language sql
stable
as $$
    select date_trunc('week', timezone('utc', now()))::date;
$$;

-- Security-definer RPC: place user in an open cohort (<30 members) of their tier, or create one
create or replace function public.ensure_user_cohort(p_user_id uuid)
returns uuid
language plpgsql
security definer
set search_path = public
as $$
declare
    v_week date := public.current_week_start_utc();
    v_tier int;
    v_cohort_id uuid;
begin
    select cm.cohort_id into v_cohort_id
    from public.cohort_members cm
    join public.league_cohorts lc on lc.id = cm.cohort_id
    where cm.user_id = p_user_id and lc.week_start = v_week
    limit 1;

    if v_cohort_id is not null then
        return v_cohort_id;
    end if;

    select coalesce(us.current_tier, 1) into v_tier
    from public.user_stats us
    where us.user_id = p_user_id;

    v_tier := coalesce(v_tier, 1);

    select lc.id into v_cohort_id
    from public.league_cohorts lc
    left join public.cohort_members cm on cm.cohort_id = lc.id
    where lc.week_start = v_week and lc.tier = v_tier
    group by lc.id
    having count(cm.user_id) < 30
    order by count(cm.user_id) desc, lc.created_at asc
    limit 1;

    if v_cohort_id is null then
        insert into public.league_cohorts (week_start, tier)
        values (v_week, v_tier)
        returning id into v_cohort_id;
    end if;

    insert into public.cohort_members (cohort_id, user_id, weekly_xp)
    values (v_cohort_id, p_user_id, 0)
    on conflict do nothing;

    return v_cohort_id;
end;
$$;

-- Security-definer RPC: returns only safe leaderboard fields for caller's current cohort
create or replace function public.get_leaderboard()
returns table (
    user_id uuid,
    username text,
    avatar_color text,
    weekly_xp int,
    rank bigint,
    tier int,
    league_name text,
    days_left int,
    is_current_user boolean
)
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_cohort_id uuid;
    v_week date := public.current_week_start_utc();
begin
    if v_uid is null then
        raise exception 'Not authenticated';
    end if;

    v_cohort_id := public.ensure_user_cohort(v_uid);

    return query
    select
        p.id as user_id,
        p.username,
        p.avatar_color,
        cm.weekly_xp,
        dense_rank() over (order by cm.weekly_xp desc, cm.joined_at asc) as rank,
        lc.tier,
        l.name as league_name,
        greatest(0, (v_week + 7) - timezone('utc', now())::date)::int as days_left,
        (p.id = v_uid) as is_current_user
    from public.cohort_members cm
    join public.league_cohorts lc on lc.id = cm.cohort_id
    join public.leagues l on l.tier = lc.tier
    join public.profiles p on p.id = cm.user_id
    where cm.cohort_id = v_cohort_id
    order by cm.weekly_xp desc, cm.joined_at asc;
end;
$$;
