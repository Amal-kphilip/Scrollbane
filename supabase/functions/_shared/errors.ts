export function redactSensitiveText(raw: string): string {
  return raw
    .replace(/Bearer\s+[A-Za-z0-9._~+/-]+=*/gi, "Bearer [REDACTED]")
    .replace(/eyJ[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+/g, "[REDACTED_JWT]")
    .replace(/[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}/g, "[REDACTED_EMAIL]")
    .replace(/postgres(?:ql)?:\/\/[^\s"']+/gi, "postgres://[REDACTED]");
}

export function internalErrorResponse(
  functionName: string,
  err: unknown,
  corsHeaders: Record<string, string>,
  logger: (msg: string) => void = console.error,
): Response {
  const name = err instanceof Error ? err.name : "UnhandledError";
  const rawMessage = err instanceof Error ? err.message : "Non-Error value thrown";
  const safeMessage = redactSensitiveText(rawMessage).slice(0, 240);
  logger(`[${functionName}] ${name}: ${safeMessage}`);

  return new Response(JSON.stringify({ error: "Internal server error" }), {
    status: 500,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}
