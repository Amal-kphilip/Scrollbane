begin;
create extension if not exists pgtap with schema extensions;
set local search_path = public, extensions;
select plan(8);

insert into auth.users (id, email)
values
  ('44444444-4444-4444-4444-444444444441', 'sess1@example.com'),
  ('44444444-4444-4444-4444-444444444442', 'sess2@example.com')
on conflict (id) do nothing;

insert into public.profiles (id, username)
values
  ('44444444-4444-4444-4444-444444444441', 'sess_u1'),
  ('44444444-4444-4444-4444-444444444442', 'sess_u2')
on conflict (id) do nothing;

-- 1. First user records a 1h Beast Mode session -> 15 XP
select is(
  public.record_session_and_xp(
    '44444444-4444-4444-4444-444444444441',
    'shared-key-1',
    now() - interval '2 hours',
    now() - interval '1 hour',
    3600000,
    3600000,
    'SPECIFIC_APPS',
    true,
    'COMPLETED',
    'MANUAL',
    null,
    null
  ) ->> 'awarded_xp',
  '15',
  'First completed 1h strict session awards 15 XP'
);

-- 2. Same user retrying same idempotency_key deduplicates without awarding extra XP
select is(
  public.record_session_and_xp(
    '44444444-4444-4444-4444-444444444441',
    'shared-key-1',
    now() - interval '2 hours',
    now() - interval '1 hour',
    3600000,
    3600000,
    'SPECIFIC_APPS',
    true,
    'COMPLETED',
    'MANUAL',
    null,
    null
  ) ->> 'status',
  'deduplicated',
  'Same user + same idempotency_key deduplicates cleanly'
);

-- 3. Overlapping session for same user with new idempotency_key is rejected
select is(
  public.record_session_and_xp(
    '44444444-4444-4444-4444-444444444441',
    'overlap-key-2',
    now() - interval '90 minutes',
    now() - interval '30 minutes',
    3600000,
    3600000,
    'SPECIFIC_APPS',
    false,
    'COMPLETED',
    'MANUAL',
    null,
    null
  ) ->> 'status',
  'overlap',
  'Overlapping session for same user is rejected'
);

-- 4. Different user with the SAME idempotency_key succeeds (per-user scope)
select is(
  public.record_session_and_xp(
    '44444444-4444-4444-4444-444444444442',
    'shared-key-1',
    now() - interval '2 hours',
    now() - interval '1 hour',
    3600000,
    3600000,
    'ALL_APPS',
    false,
    'COMPLETED',
    'MANUAL',
    null,
    null
  ) ->> 'status',
  'inserted',
  'Second user can reuse the same idempotency_key string independently'
);

-- 5. Back-to-back non-overlapping session for User 1 succeeds and increments stats atomically
select is(
  public.record_session_and_xp(
    '44444444-4444-4444-4444-444444444441',
    'next-key-3',
    now() - interval '1 hour',
    now(),
    3600000,
    3600000,
    'SPECIFIC_APPS',
    false,
    'COMPLETED',
    'MANUAL',
    null,
    null
  ) ->> 'awarded_xp',
  '10',
  'Back-to-back non-overlapping session awards 10 XP'
);

select is(
  (select total_xp from public.user_stats where user_id = '44444444-4444-4444-4444-444444444441'),
  25,
  'user_stats.total_xp incremented atomically to 25'
);

select is(
  (
    select cm.weekly_xp
    from public.cohort_members cm
    where cm.user_id = '44444444-4444-4444-4444-444444444441'
    limit 1
  ),
  25,
  'cohort_members.weekly_xp incremented atomically to 25'
);

-- 6. Authenticated users cannot invoke record_session_and_xp directly
set local role authenticated;
select throws_ok(
  $$select public.record_session_and_xp('44444444-4444-4444-4444-444444444441', 'x', now(), now(), 0, 1000, 'ALL_APPS', false, 'COMPLETED', 'MANUAL', null, null)$$,
  '42501',
  null,
  'Authenticated users cannot call record_session_and_xp directly'
);

select * from finish();
rollback;
