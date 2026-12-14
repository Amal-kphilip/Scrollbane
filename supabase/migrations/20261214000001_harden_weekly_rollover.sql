-- Idempotent, concurrency-safe weekly league rollover ledger & atomic RPC.

create table if not exists public.weekly_rollovers (
    week_start date primary key,
    cohorts_created int not null default 0,
    members_placed int not null default 0,
    completed_at timestamptz not null default now()
);

alter table public.weekly_rollovers enable row level security;

create or replace function public.run_weekly_league_rollover(
    p_prev_week date,
    p_curr_week date
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
    v_row record;
    v_cohort_id uuid;
    v_cohorts_created int := 0;
    v_members_placed int := 0;
begin
    perform pg_advisory_xact_lock(hashtext('weekly_league_rollover'));

    if exists (select 1 from public.weekly_rollovers where week_start = p_curr_week) then
        return jsonb_build_object(
            'ok', true,
            'week', p_curr_week::text,
            'already_rolled_over', true,
            'cohorts_created', 0,
            'members_placed', 0
        );
    end if;

    for v_row in
        with ranked as (
            select
                cm.user_id,
                lc.tier as old_tier,
                cm.weekly_xp,
                row_number() over (
                    partition by cm.cohort_id
                    order by cm.weekly_xp desc, cm.joined_at asc
                ) as rn
            from public.cohort_members cm
            join public.league_cohorts lc on lc.id = cm.cohort_id
            where lc.week_start = p_prev_week
        )
        select
            r.user_id,
            case
                when r.rn <= 20 and r.old_tier < 5 and r.weekly_xp > 0 then r.old_tier + 1
                when r.rn > 25 and r.old_tier > 1 then r.old_tier - 1
                else r.old_tier
            end as next_tier
        from ranked r
        order by next_tier asc, r.weekly_xp desc, r.user_id asc
    loop
        update public.user_stats
        set current_tier = v_row.next_tier,
            updated_at = now()
        where user_id = v_row.user_id;

        if exists (
            select 1
            from public.cohort_members cm
            join public.league_cohorts lc on lc.id = cm.cohort_id
            where cm.user_id = v_row.user_id
              and lc.week_start = p_curr_week
        ) then
            continue;
        end if;

        select lc.id into v_cohort_id
        from public.league_cohorts lc
        left join public.cohort_members cm on cm.cohort_id = lc.id
        where lc.week_start = p_curr_week and lc.tier = v_row.next_tier
        group by lc.id
        having count(cm.user_id) < 30
        order by count(cm.user_id) desc, lc.created_at asc
        limit 1;

        if v_cohort_id is null then
            insert into public.league_cohorts (week_start, tier)
            values (p_curr_week, v_row.next_tier)
            returning id into v_cohort_id;
            v_cohorts_created := v_cohorts_created + 1;
        end if;

        insert into public.cohort_members (cohort_id, user_id, weekly_xp)
        values (v_cohort_id, v_row.user_id, 0)
        on conflict (cohort_id, user_id) do nothing;

        v_members_placed := v_members_placed + 1;
    end loop;

    insert into public.weekly_rollovers (week_start, cohorts_created, members_placed)
    values (p_curr_week, v_cohorts_created, v_members_placed);

    return jsonb_build_object(
        'ok', true,
        'week', p_curr_week::text,
        'already_rolled_over', false,
        'cohorts_created', v_cohorts_created,
        'members_placed', v_members_placed
    );
end;
$$;

revoke execute on function public.run_weekly_league_rollover(date, date) from public, anon, authenticated;
grant execute on function public.run_weekly_league_rollover(date, date) to service_role;
