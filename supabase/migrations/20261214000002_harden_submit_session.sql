-- Scope session_events idempotency keys per user and perform atomic overlap checks + XP ledger updates.

alter table public.session_events
    drop constraint if exists session_events_idempotency_key_key;

alter table public.session_events
    add constraint session_events_user_idempotency_key unique (user_id, idempotency_key);

create index if not exists idx_session_events_user_interval
    on public.session_events (user_id, started_at, ended_at);

create or replace function public.record_session_and_xp(
    p_user_id uuid,
    p_idempotency_key text,
    p_started_at timestamptz,
    p_ended_at timestamptz,
    p_elapsed_ms bigint,
    p_planned_ms bigint,
    p_mode text,
    p_strict boolean,
    p_status text,
    p_source_type text,
    p_schedule_id text,
    p_emergency_unlock_reason text
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
    v_wall_span_ms bigint;
    v_validated_elapsed_ms bigint;
    v_session_id uuid;
    v_minutes int;
    v_quarters int;
    v_base_xp numeric;
    v_awarded_xp int := 0;
    v_today_xp int := 0;
    v_daily_cap constant int := 300;
    v_cohort_id uuid;
    v_today_date date := timezone('utc', now())::date;
    v_yesterday_date date := timezone('utc', now())::date - 1;
begin
    perform pg_advisory_xact_lock(hashtext(p_user_id::text));

    if exists (
        select 1
        from public.session_events
        where user_id = p_user_id
          and idempotency_key = p_idempotency_key
    ) then
        return jsonb_build_object('status', 'deduplicated', 'awarded_xp', 0);
    end if;

    if p_ended_at > p_started_at and exists (
        select 1
        from public.session_events
        where user_id = p_user_id
          and started_at < p_ended_at
          and ended_at > p_started_at
    ) then
        return jsonb_build_object('status', 'overlap', 'awarded_xp', 0);
    end if;

    v_wall_span_ms := greatest(0::bigint, floor(extract(epoch from (p_ended_at - p_started_at)) * 1000)::bigint);
    v_validated_elapsed_ms := least(greatest(0::bigint, p_elapsed_ms), v_wall_span_ms + 60000, 12::bigint * 3600000);

    insert into public.session_events (
        user_id,
        idempotency_key,
        started_at,
        ended_at,
        elapsed_ms,
        planned_ms,
        mode,
        strict,
        status,
        source_type,
        schedule_id,
        emergency_unlock_reason
    ) values (
        p_user_id,
        p_idempotency_key,
        p_started_at,
        p_ended_at,
        v_validated_elapsed_ms,
        p_planned_ms,
        p_mode,
        p_strict,
        p_status,
        coalesce(p_source_type, 'MANUAL'),
        p_schedule_id,
        p_emergency_unlock_reason
    )
    returning id into v_session_id;

    if p_status = 'COMPLETED' then
        v_minutes := floor(v_validated_elapsed_ms / 60000.0)::int;
        v_quarters := floor(v_minutes / 15.0)::int;
        v_base_xp := v_quarters * 2.5;
        v_awarded_xp := floor(case when p_strict then v_base_xp * 1.5 else v_base_xp end)::int;

        select coalesce(sum(amount), 0)::int into v_today_xp
        from public.xp_ledger
        where user_id = p_user_id
          and created_at >= date_trunc('day', timezone('utc', now()));

        v_awarded_xp := greatest(0, least(v_awarded_xp, v_daily_cap - v_today_xp));
    end if;

    if v_awarded_xp > 0 then
        insert into public.xp_ledger (user_id, amount, reason, source_id)
        values (
            p_user_id,
            v_awarded_xp,
            case when p_schedule_id is not null then 'SCHEDULE_COMPLETED' else 'FOCUS_COMPLETED' end,
            v_session_id::text
        );

        v_cohort_id := public.ensure_user_cohort(p_user_id);
        if v_cohort_id is not null then
            update public.cohort_members
            set weekly_xp = weekly_xp + v_awarded_xp
            where cohort_id = v_cohort_id
              and user_id = p_user_id;
        end if;

        insert into public.user_stats as us (
            user_id,
            total_xp,
            streak,
            last_active_date,
            best_day_ms,
            updated_at
        ) values (
            p_user_id,
            v_awarded_xp,
            1,
            v_today_date,
            v_validated_elapsed_ms,
            now()
        )
        on conflict (user_id) do update set
            total_xp = us.total_xp + excluded.total_xp,
            streak = case
                when us.last_active_date = v_today_date then us.streak
                when us.last_active_date = v_yesterday_date then us.streak + 1
                else 1
            end,
            last_active_date = v_today_date,
            best_day_ms = greatest(us.best_day_ms, excluded.best_day_ms),
            updated_at = now();
    end if;

    return jsonb_build_object('status', 'inserted', 'awarded_xp', v_awarded_xp);
end;
$$;

revoke execute on function public.record_session_and_xp(uuid, text, timestamptz, timestamptz, bigint, bigint, text, boolean, text, text, text, text) from public, anon, authenticated;
grant execute on function public.record_session_and_xp(uuid, text, timestamptz, timestamptz, bigint, bigint, text, boolean, text, text, text, text) to service_role;
