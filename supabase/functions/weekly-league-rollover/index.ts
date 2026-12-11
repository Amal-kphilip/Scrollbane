import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
    const cronSecret = Deno.env.get("CRON_SECRET");
    if (cronSecret && req.headers.get("x-cron-secret") !== cronSecret) {
      return new Response(JSON.stringify({ error: "Forbidden" }), { status: 403, headers: corsHeaders });
    }

    const admin = createClient(supabaseUrl, serviceKey);

    const now = new Date();
    const dayOfWeek = now.getUTCDay() === 0 ? 7 : now.getUTCDay();
    const currentWeekStart = new Date(Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate() - (dayOfWeek - 1)));
    const prevWeekStart = new Date(currentWeekStart.getTime() - 7 * 86_400_000);
    const prevWeekIso = prevWeekStart.toISOString().slice(0, 10);
    const currWeekIso = currentWeekStart.toISOString().slice(0, 10);

    const { data: cohorts } = await admin
      .from("league_cohorts")
      .select("id, tier")
      .eq("week_start", prevWeekIso);

    const tierBuckets: Record<number, string[]> = { 1: [], 2: [], 3: [], 4: [], 5: [] };

    for (const cohort of cohorts ?? []) {
      const { data: members } = await admin
        .from("cohort_members")
        .select("user_id, weekly_xp")
        .eq("cohort_id", cohort.id)
        .order("weekly_xp", { ascending: false });

      (members ?? []).forEach((m, index) => {
        const rank = index + 1;
        let nextTier = cohort.tier;
        if (rank <= 20 && cohort.tier < 5 && m.weekly_xp > 0) {
          nextTier = cohort.tier + 1;
        } else if (rank > 25 && cohort.tier > 1) {
          nextTier = cohort.tier - 1;
        }
        tierBuckets[nextTier].push(m.user_id);
      });
    }

    for (const tierStr of Object.keys(tierBuckets)) {
      const tier = Number(tierStr);
      const users = tierBuckets[tier];
      for (let i = 0; i < users.length; i += 30) {
        const chunk = users.slice(i, i + 30);
        const { data: newCohort } = await admin
          .from("league_cohorts")
          .insert({ week_start: currWeekIso, tier })
          .select("id")
          .single();

        if (newCohort) {
          await admin.from("cohort_members").insert(
            chunk.map((uid) => ({ cohort_id: newCohort.id, user_id: uid, weekly_xp: 0 })),
          );
          await admin.from("user_stats").update({ current_tier: tier }).in("user_id", chunk);
        }
      }
    }

    return new Response(JSON.stringify({ ok: true, week: currWeekIso }), {
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return new Response(JSON.stringify({ error: String(err) }), { status: 500, headers: corsHeaders });
  }
});
