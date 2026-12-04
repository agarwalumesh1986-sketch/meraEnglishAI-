// Safe deployment smoke test: checks health and rejects missing app credentials.
// Usage: BACKEND_URL=https://your-service.onrender.com npm run test:smoke
const base = (process.env.BACKEND_URL || "https://mera-english-ai-coach-api.onrender.com").replace(/\/+$/, "");

async function main() {
  const healthResponse = await fetch(base + "/health", { signal: AbortSignal.timeout(15000) });
  if (!healthResponse.ok) throw new Error("Health endpoint returned HTTP " + healthResponse.status);
  const health = await healthResponse.json();
  if (health.ok !== true) throw new Error("Health endpoint did not report ok:true");

  const protectedResponse = await fetch(base + "/api/coach/grammar", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ text: "I goes to school." }),
    signal: AbortSignal.timeout(15000)
  });
  if (protectedResponse.status !== 401) {
    throw new Error("Grammar endpoint should reject a request without x-app-code (expected HTTP 401, got " + protectedResponse.status + ")");
  }

  console.log(JSON.stringify({
    ok: true,
    service: health.service || "unknown",
    chatConfigured: Boolean(health.chatConfigured),
    voiceConfigured: Boolean(health.voiceConfigured),
    avatarConfigured: Boolean(health.avatarConfigured),
    grammarRejectsMissingCredential: true
  }, null, 2));
  if (!health.chatConfigured) console.warn("Warning: chatConfigured is false; set OPENAI_API_KEY and APP_ACCESS_CODE in Render.");
  if (!health.avatarConfigured) console.warn("Warning: avatarConfigured is false; set DID_AGENT_ID and DID_CLIENT_KEY in Render.");
}
main().catch(error => { console.error("Smoke test failed:", error.message); process.exitCode = 1; });
