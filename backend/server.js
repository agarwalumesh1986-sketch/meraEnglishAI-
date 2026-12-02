// Minimal token-minting backend for Mera English AI Live Coach.
// Node.js 18+ required. Keep OPENAI_API_KEY on the server only.
const express = require("express");
const cors = require("cors");
const crypto = require("crypto");

const app = express();
app.use(cors({ origin: "*", methods: ["GET", "POST", "OPTIONS"], allowedHeaders: ["Content-Type", "x-app-code"] }));
app.use(express.json({ limit: "20kb" }));

const API_KEY = process.env.OPENAI_API_KEY || "";
const APP_CODE = process.env.APP_ACCESS_CODE || "";
const PORT = Number(process.env.PORT || 3000);
const MODEL = process.env.REALTIME_MODEL || "gpt-realtime-2.1-mini";
const buckets = new Map();

function constantTimeEqual(a, b) {
  if (!a || !b) return false;
  const aa = Buffer.from(String(a));
  const bb = Buffer.from(String(b));
  if (aa.length !== bb.length) return false;
  return crypto.timingSafeEqual(aa, bb);
}
function rateLimit(req, res, next) {
  const key = req.ip || "unknown";
  const now = Date.now();
  const item = buckets.get(key) || { start: now, count: 0 };
  if (now - item.start > 60_000) { item.start = now; item.count = 0; }
  item.count += 1; buckets.set(key, item);
  if (item.count > 12) return res.status(429).json({ error: "Too many session requests. Wait a minute and try again." });
  next();
}
app.get("/health", (_, res) => res.json({ ok: true, service: "mera-english-ai-live-coach" }));

app.post("/api/coach/token", rateLimit, async (req, res) => {
  if (!API_KEY) return res.status(503).json({ error: "Server OPENAI_API_KEY is not configured." });
  if (!APP_CODE || !constantTimeEqual(req.get("x-app-code"), APP_CODE))
    return res.status(401).json({ error: "Invalid app access code." });

  const session = {
    type: "realtime",
    model: MODEL,
    output_modalities: ["audio"],
    instructions: "You are Coach Mia, a warm, encouraging female AI English speaking teacher for an adult beginner in India. Speak clearly in short, natural English at a gentle pace. Have a real two-way conversation, ask one simple follow-up at a time, and wait for the learner. Correct errors kindly: first repeat the corrected natural sentence, then briefly explain in simple Hindi only when helpful. Never shame the learner. Do not claim to be human. Keep replies conversational and concise. Tell users your voice is AI-generated if asked.",
    audio: {
      input: {
        format: { type: "audio/pcm", rate: 24000 },
        transcription: { model: "gpt-4o-mini-transcribe", language: "en" },
        noise_reduction: { type: "near_field" },
        turn_detection: { type: "server_vad", threshold: 0.5, prefix_padding_ms: 300, silence_duration_ms: 650 }
      },
      output: {
        format: { type: "audio/pcm", rate: 24000 },
        voice: "marin",
        speed: 1.0
      }
    },
    max_output_tokens: 512
  };

  try {
    const upstream = await fetch("https://api.openai.com/v1/realtime/client_secrets", {
      method: "POST",
      headers: { "Authorization": `Bearer ${API_KEY}`, "Content-Type": "application/json" },
      body: JSON.stringify({
        expires_after: { anchor: "created_at", seconds: 600 },
        session
      })
    });
    const data = await upstream.json();
    if (!upstream.ok) {
      console.error("OpenAI client secret request failed:", upstream.status, data.error?.type || data.error?.message || "unknown");
      return res.status(502).json({ error: "AI voice service could not create a session. Check API project access and billing." });
    }
    // Return only the short-lived client secret. Never expose the standard API key.
    return res.json({ token: data.value, expires_at: data.expires_at });
  } catch (e) {
    console.error("Token endpoint error:", e.message);
    return res.status(502).json({ error: "Could not reach AI voice service." });
  }
});

app.listen(PORT, "0.0.0.0", () => console.log(`Mera English AI backend listening on ${PORT}`));
