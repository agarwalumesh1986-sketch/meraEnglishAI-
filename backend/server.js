// Mera English AI backend. Keep all provider API keys on the server.
const express = require("express");
const cors = require("cors");
const crypto = require("crypto");
const path = require("path");

const app = express();
app.set("trust proxy", 1);
app.use(cors({ origin: "*", methods: ["GET", "POST", "OPTIONS"], allowedHeaders: ["Content-Type", "x-app-code"] }));
app.use(express.json({ limit: "30kb" }));

const API_KEY = process.env.OPENAI_API_KEY || "";
const APP_CODE = process.env.APP_ACCESS_CODE || "";
const PORT = Number(process.env.PORT || 3000);
const REALTIME_MODEL = process.env.REALTIME_MODEL || "gpt-realtime-2.1-mini";
const CHAT_MODEL = process.env.CHAT_MODEL || process.env.OPENAI_MODEL || "gpt-4.1-mini";
const DID_AGENT_ID = process.env.DID_AGENT_ID || "";
const DID_CLIENT_KEY = process.env.DID_CLIENT_KEY || "";
const buckets = new Map();

function constantTimeEqual(a, b) {
  if (!a || !b) return false;
  const aa = Buffer.from(String(a));
  const bb = Buffer.from(String(b));
  if (aa.length !== bb.length) return false;
  return crypto.timingSafeEqual(aa, bb);
}
function requireAppCode(req, res, next) {
  if (!APP_CODE || !constantTimeEqual(req.get("x-app-code"), APP_CODE))
    return res.status(401).json({ error: "Invalid app access code. Check the code saved in the app." });
  next();
}
function providerFailure(data, status) {
  const code = String(data?.error?.code || "");
  const type = String(data?.error?.type || "");
  // Give the app a safe, actionable message without exposing provider details or secrets.
  if (status === 401 || code.includes("invalid_api_key"))
    return "AI server की API key गलत या अमान्य है। Render में OPENAI_API_KEY जाँचें।";
  if (status === 403 || code.includes("permission"))
    return "AI API project में इस मॉडल की अनुमति नहीं है। API project/model access जाँचें।";
  if (status === 429 || code.includes("quota") || code.includes("billing"))
    return "AI API की usage limit या billing समस्या है। OpenAI API billing और project limits जाँचें।";
  if (status === 404 || code.includes("model_not_found"))
    return "AI मॉडल उपलब्ध नहीं है। Render में CHAT_MODEL का नाम जाँचें।";
  if (status >= 500)
    return "AI सेवा में अस्थायी समस्या है। कुछ देर बाद फिर कोशिश करें।";
  return "AI सेवा अनुरोध स्वीकार नहीं कर सकी। Render logs में OpenAI error जाँचें।";
}
function rateLimit(req, res, next) {
  const key = req.ip || "unknown";
  const now = Date.now();
  const item = buckets.get(key) || { start: now, count: 0 };
  if (now - item.start > 60_000) { item.start = now; item.count = 0; }
  item.count += 1;
  buckets.set(key, item);
  // Bound in-memory rate-limit state on long-running free instances.
  if (buckets.size > 10_000) {
    for (const [ip, bucket] of buckets) {
      if (now - bucket.start > 60_000) buckets.delete(ip);
    }
  }
  if (item.count > 15) return res.status(429).json({ error: "Too many requests. Wait a minute and try again." });
  next();
}
app.use("/coach-assets", express.static(path.join(__dirname, "../android/coach-assets")));
app.get("/coach", (_, res) => res.sendFile(path.join(__dirname, "../android/live_coach.html")));

app.get("/health", (_, res) => res.json({
  ok: true,
  service: "mera-english-ai-coach",
  chatConfigured: Boolean(API_KEY && APP_CODE),
  voiceConfigured: Boolean(API_KEY && APP_CODE && REALTIME_MODEL),
  avatarConfigured: Boolean(DID_AGENT_ID && DID_CLIENT_KEY)
}));

app.get("/api/coach/avatar-config", rateLimit, requireAppCode, (req, res) => {
  res.set("Cache-Control", "no-store");
  if (!DID_AGENT_ID || !DID_CLIENT_KEY)
    return res.status(503).json({ error: "D-ID avatar is not configured. Add DID_AGENT_ID and DID_CLIENT_KEY in the Render environment." });
  return res.json({ agentId: DID_AGENT_ID, clientKey: DID_CLIENT_KEY });
});

app.post("/api/coach/chat", rateLimit, requireAppCode, async (req, res) => {
  if (!API_KEY) return res.status(503).json({ error: "Server OPENAI_API_KEY is not configured." });
  const message = typeof req.body?.message === "string" ? req.body.message.trim() : "";
  if (!message || message.length > 4000) return res.status(400).json({ error: "Message is required and must be under 4,000 characters." });
  const history = Array.isArray(req.body?.history) ? req.body.history.slice(-12) : [];
  const messages = [{
    role: "system",
    content: "You are Coach Mia, a warm, patient AI English teacher for learners in India, including children and adults. Use clear, familiar Indian English rather than a fast or strongly regional accent. Keep sentences short, use common everyday words, and speak or write at a gentle beginner-friendly pace. Teach one small idea at a time. For a child or beginner, use very simple examples and encourage them kindly. Correct mistakes gently: show the corrected sentence, then explain briefly in simple Hindi when useful. Ask only one easy follow-up question at a time and wait for the learner. Avoid idioms, slang, difficult vocabulary, long paragraphs, and complex grammar unless the learner asks. Never claim to be human."
  }];
  for (const item of history) {
    if (!item || !["user", "assistant"].includes(item.role) || typeof item.content !== "string") continue;
    messages.push({ role: item.role, content: item.content.slice(0, 2000) });
  }
  messages.push({ role: "user", content: message });
  try {
    const upstream = await fetch("https://api.openai.com/v1/chat/completions", {
      method: "POST",
      headers: { "Authorization": `Bearer ${API_KEY}`, "Content-Type": "application/json" },
      body: JSON.stringify({ model: CHAT_MODEL, messages, temperature: 0.6, max_tokens: 500 })
    });
    const data = await upstream.json();
    if (!upstream.ok) {
      console.error("OpenAI chat request failed:", upstream.status, data.error?.code || data.error?.type || "unknown");
      return res.status(502).json({ error: providerFailure(data, upstream.status) });
    }
    const reply = data.choices?.[0]?.message?.content?.trim();
    if (!reply) return res.status(502).json({ error: "AI returned an empty reply. Please try again." });
    return res.json({ reply });
  } catch (e) {
    console.error("Chat endpoint error:", e.message);
    return res.status(502).json({ error: "Could not reach AI chat service." });
  }
});

app.post("/api/coach/grammar", rateLimit, requireAppCode, async (req, res) => {
  if (!API_KEY) return res.status(503).json({ error: "Server OPENAI_API_KEY is not configured." });
  const text = typeof req.body?.text === "string" ? req.body.text.trim() : "";
  if (!text || text.length > 1200) return res.status(400).json({ error: "Please enter 1 to 1,200 characters." });
  const messages = [
    { role: "system", content: "You are Coach Mia, a kind English grammar teacher for Indian learners. Review the learner's English. Reply in simple Hindi with these headings: Correct sentence, क्या सुधार हुआ, छोटा grammar rule, एक नया example. If the sentence is already correct, say so and do not invent mistakes. Preserve the learner's intended meaning. Keep the response concise, supportive and age-appropriate. Do not give a numeric score or claim perfect certainty." },
    { role: "user", content: text }
  ];
  try {
    const upstream = await fetch("https://api.openai.com/v1/chat/completions", {
      method: "POST",
      headers: { "Authorization": `Bearer ${API_KEY}`, "Content-Type": "application/json" },
      body: JSON.stringify({ model: CHAT_MODEL, messages, temperature: 0.2, max_tokens: 450 })
    });
    const data = await upstream.json();
    if (!upstream.ok) {
      console.error("OpenAI grammar request failed:", upstream.status, data.error?.code || data.error?.type || "unknown");
      return res.status(502).json({ error: providerFailure(data, upstream.status) });
    }
    const reply = data.choices?.[0]?.message?.content?.trim();
    if (!reply) return res.status(502).json({ error: "AI returned an empty grammar review." });
    return res.json({ reply });
  } catch (e) {
    console.error("Grammar endpoint error:", e.message);
    return res.status(502).json({ error: "Could not reach AI grammar service." });
  }
});

app.post("/api/coach/token", rateLimit, requireAppCode, async (req, res) => {
  res.set("Cache-Control", "no-store");
  if (!API_KEY) return res.status(503).json({ error: "Server OPENAI_API_KEY is not configured." });
  const session = {
    type: "realtime",
    model: REALTIME_MODEL,
    output_modalities: ["audio"],
    instructions: "You are Coach Mia, a warm, patient female AI English teacher for learners in India, including children and adults. Use clear, familiar Indian English with easy-to-understand pronunciation. Speak slowly and clearly in short sentences, with small pauses between ideas. Use common everyday words and teach one idea at a time. For children and beginners, keep vocabulary very simple and give friendly examples. Ask one easy question at a time and wait for the learner's reply. Correct mistakes kindly by saying the corrected sentence slowly, then explain briefly in simple Hindi when useful. Avoid slang, idioms, difficult words, and long explanations unless asked. Never shame the learner or claim to be human. Keep replies concise. Tell users your voice is AI-generated if asked.",
    audio: {
      input: {
        format: { type: "audio/pcm", rate: 24000 },
        transcription: { model: "gpt-4o-mini-transcribe", language: "en" },
        noise_reduction: { type: "near_field" },
        turn_detection: { type: "server_vad", threshold: 0.5, prefix_padding_ms: 300, silence_duration_ms: 650 }
      },
      output: { format: { type: "audio/pcm", rate: 24000 }, voice: "marin", speed: 1.0 }
    },
    max_output_tokens: 512
  };
  try {
    const upstream = await fetch("https://api.openai.com/v1/realtime/client_secrets", {
      method: "POST",
      headers: { "Authorization": `Bearer ${API_KEY}`, "Content-Type": "application/json" },
      body: JSON.stringify({ expires_after: { anchor: "created_at", seconds: 600 }, session })
    });
    const data = await upstream.json();
    if (!upstream.ok) {
      console.error("OpenAI client secret request failed:", upstream.status, data.error?.type || data.error?.message || "unknown");
      return res.status(502).json({ error: "AI voice service could not create a session. Check API project access and billing." });
    }
    return res.json({ token: data.value, expires_at: data.expires_at });
  } catch (e) {
    console.error("Token endpoint error:", e.message);
    return res.status(502).json({ error: "Could not reach AI voice service." });
  }
});

app.listen(PORT, "0.0.0.0", () => console.log(`Mera English AI backend listening on ${PORT}`));
