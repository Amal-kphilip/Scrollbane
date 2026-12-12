begin;
create extension if not exists pgtap with schema extensions;
set local search_path = public, extensions;
select plan(5);

-- 1. Verify RLS is enabled on sensitive tables
select ok(
  (select relrowsecurity from pg_class where relname = 'xp_ledger' and relnamespace = 'public'::regnamespace),
  'RLS enabled on public.xp_ledger'
);
select ok(
  (select relrowsecurity from pg_class where relname = 'user_stats' and relnamespace = 'public'::regnamespace),
  'RLS enabled on public.user_stats'
);
select ok(
  (select relrowsecurity from pg_class where relname = 'profiles' and relnamespace = 'public'::regnamespace),
  'RLS enabled on public.profiles'
);

-- 2. Seed two test users as postgres
insert into auth.users (id, email)
values
  ('11111111-1111-1111-1111-111111111111', 'usera@example.com'),
  ('22222222-2222-2222-2222-222222222222', 'userb@example.com')
on conflict (id) do nothing;

insert into public.profiles (id, username)
values
  ('11111111-1111-1111-1111-111111111111', 'user_a'),
  ('22222222-2222-2222-2222-222222222222', 'user_b')
on conflict (id) do nothing;

-- 3. Switch to authenticated role as User A
set local role authenticated;
set local request.jwt.claim.sub = '11111111-1111-1111-1111-111111111111';
set local request.jwt.claim.role = 'authenticated';

-- User A must NOT see User B's profile
select is(
  (select count(*)::int from public.profiles where id = '22222222-2222-2222-2222-222222222222'),
  0,
  'User A cannot select User B profile'
);

-- User A must NOT be able to insert directly into xp_ledger
select throws_ok(
  $$insert into public.xp_ledger (user_id, amount, reason, source_id) values ('11111111-1111-1111-1111-111111111111', 9999, 'cheat', 'cheat-1')$$,
  '42501',
  null,
  'Authenticated client cannot write xp_ledger directly'
);

select * from finish();
rollback;
