-- Restrict SECURITY DEFINER RPC execution permissions per Supabase security best practices.
-- ensure_user_cohort(uuid) takes an arbitrary user_id and must only be callable by internal definer
-- functions (such as get_leaderboard) and service_role Edge Functions (such as submit-session).
revoke execute on function public.ensure_user_cohort(uuid) from public, anon, authenticated;
grant execute on function public.ensure_user_cohort(uuid) to service_role;

-- get_leaderboard() validates auth.uid() internally and must only be callable by signed-in users.
revoke execute on function public.get_leaderboard() from public, anon;
grant execute on function public.get_leaderboard() to authenticated, service_role;
