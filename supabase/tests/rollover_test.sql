begin;
create extension if not exists pgtap with schema extensions;
set local search_path = public, extensions;
select plan(7);

insert into auth.users (id, email)
values
  ('33333333-3333-3333-3333-333333333331', 'roll1@example.com'),
  ('33333333-3333-3333-3333-333333333332', 'roll2@example.com')
on conflict (id) do nothing;

insert into public.profiles (id, username)
values
  ('33333333-3333-3333-3333-333333333331', 'roll_u1'),
  ('33333333-3333-3333-3333-333333333332', 'roll_u2')
on conflict (id) do nothing;

insert into public.user_stats (user_id, total_xp, current_tier)
values
  ('33333333-3333-3333-3333-333333333331', 50, 1),
  ('33333333-3333-3333-3333-333333333332', 0, 1)
on conflict (user_id) do update set total_xp = excluded.total_xp, current_tier = excluded.current_tier;

insert into public.league_cohorts (id, week_start, tier)
values ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '2026-12-07', 1);

insert into public.cohort_members (cohort_id, user_id, weekly_xp)
values
  ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '33333333-3333-3333-3333-333333333331', 40),
  ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '33333333-3333-3333-3333-333333333332', 0);

-- 1. First rollover succeeds and promotes user with >0 XP (rank 1) while keeping 0-XP user in tier 1
select is(
  (public.run_weekly_league_rollover('2026-12-07', '2026-12-14') ->> 'already_rolled_over')::boolean,
  false,
  'First rollover runs and marks week complete'
);
select is(
  (select current_tier from public.user_stats where user_id = '33333333-3333-3333-3333-333333333331'),
  2,
  'Active top-20 user promotes to Silver (tier 2)'
);
select is(
  (select current_tier from public.user_stats where user_id = '33333333-3333-3333-3333-333333333332'),
  1,
  'Zero-XP user stays in Bronze (tier 1)'
);

-- 2. Re-running rollover in the same week is an idempotent no-op and does not double-promote
select is(
  (public.run_weekly_league_rollover('2026-12-07', '2026-12-14') ->> 'already_rolled_over')::boolean,
  true,
  'Second rollover in same week is idempotent'
);
select is(
  (select count(*)::int from public.league_cohorts where week_start = '2026-12-14'),
  2,
  'No duplicate cohorts created on second rollover'
);
select is(
  (select current_tier from public.user_stats where user_id = '33333333-3333-3333-3333-333333333331'),
  2,
  'Second rollover does not double-promote user'
);

-- 3. Authenticated role cannot call run_weekly_league_rollover
set local role authenticated;
select throws_ok(
  $$select public.run_weekly_league_rollover('2026-12-07', '2026-12-21')$$,
  '42501',
  null,
  'Authenticated users cannot invoke run_weekly_league_rollover'
);

select * from finish();
rollback;
