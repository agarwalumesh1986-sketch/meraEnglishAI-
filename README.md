# Mera English AI

Mera English AI is an Android English-learning app with Coach Mia chat, speaking practice, and an optional D-ID real-time talking-avatar lesson.

## Coach Mia live video setup

The live video avatar is an optional, internet-connected service. The app build can succeed without a D-ID account, but the talking avatar cannot connect until a D-ID agent and client key are configured.

1. Create an Agent in [D-ID Studio](https://studio.d-id.com/). Choose an avatar, voice, and English-teacher instructions. Complete the agent setup.
2. In the Agent gallery, open the agent's **</> Embed** instructions and copy its **Agent ID** and **Client Key**.
3. The Client Key must allow the exact HTTPS origin of the Render service (for example, `https://mera-english-ai-coach-api.onrender.com`). D-ID restricts client keys by allowed domain. Do not use a wildcard for a public production app.
4. In the Render dashboard, open the `mera-english-ai-coach-api` service → **Environment** and set:
   - `OPENAI_API_KEY`: server-side OpenAI API key used by Coach Mia chat.
   - `APP_ACCESS_CODE`: a strong private code that you choose.
   - `DID_AGENT_ID`: Agent ID from D-ID Studio.
   - `DID_CLIENT_KEY`: Client Key from the agent's Embed panel.
   Keep all secret values in Render. Never commit them to GitHub or paste them into chat.
5. Save the Render environment changes and wait for the service to redeploy.
6. Open `https://mera-english-ai-coach-api.onrender.com/health`. The expected JSON should show `ok: true` and `avatarConfigured: true`. It should also show `chatConfigured: true` after the OpenAI key and app code are set.
7. In the app, open **Coach Mia → Settings**, enter the Render HTTPS URL and the same `APP_ACCESS_CODE`, and save.
8. Open **Meet Coach Mia · Live Video** and tap **Start lesson with Mia**. Test video, sound, typed chat, and microphone permission on a real Android phone.

## Important notes

- D-ID agent video uses the D-ID client SDK and WebRTC. D-ID requires a configured agent, an allowed origin, and available account credits/plan.
- Microphone speech-to-text depends on Android WebView speech-recognition support. If it is unavailable on a particular phone, use the text input; video and typed agent chat can still be tested separately.
- D-ID and OpenAI usage may incur charges. Check the provider's current plan and pricing before enabling public access.
- A successful GitHub Actions build proves the APK compiles; it does not prove that provider accounts, Render secrets, video streaming, or microphone behavior work. Those require live configuration and device testing.
