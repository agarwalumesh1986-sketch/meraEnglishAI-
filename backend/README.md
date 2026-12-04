# Mera English AI backend deployment

This service powers Coach Mia chat, AI Grammar Checker, the temporary Realtime session-token endpoint, and the optional D-ID avatar configuration.

## Deploy on Render

The repository contains a root-level `render.yaml` Blueprint. It defines a Node web service named `mera-english-ai-coach-api`, uses `backend/` as its root directory, runs `npm install` and `npm start`, and checks `/health`.

1. Sign in to Render and choose **New → Blueprint**.
2. Connect the GitHub repository `agarwalumesh1986-sketch/meraEnglishAI-` and select branch `main`.
3. Review the service named `mera-english-ai-coach-api` and apply the Blueprint.
4. In the service's **Environment** page, set these secret values:
   - `OPENAI_API_KEY`: an active OpenAI API key with API billing/access enabled.
   - `APP_ACCESS_CODE`: create a long, random private code. Do not reuse an account password.
   - `DID_AGENT_ID`: your D-ID Studio agent ID.
   - `DID_CLIENT_KEY`: the client key for that D-ID agent, with the exact Render service origin allowed in D-ID settings.
5. Save changes and wait for Render to finish deploying.
6. Open `https://mera-english-ai-coach-api.onrender.com/health` (or the actual service URL assigned by Render).

## Health check interpretation

Expected JSON fields:
- `ok: true`: the Node service is responding.
- `chatConfigured: true`: both `OPENAI_API_KEY` and `APP_ACCESS_CODE` are present.
- `voiceConfigured: true`: OpenAI key, app code and a Realtime model name are present. This does not prove a live audio session has been tested.
- `avatarConfigured: true`: both D-ID settings are present. This does not prove the D-ID agent can connect, stream video, or has available credits.

The AI Grammar Checker is available at `POST /api/coach/grammar`. It requires the `x-app-code` header and JSON body `{"text":"He go to school."}`. A successful response contains `{"reply":"..." }`. Coach chat uses `POST /api/coach/chat` with `{"message":"..." }`.

## Configure the Android app

In Coach Mia settings, enter the Render service's HTTPS base URL and the same `APP_ACCESS_CODE` value. Save it. The Grammar Checker uses these saved settings too.

## Security and cost notes

- Never commit `OPENAI_API_KEY`, `APP_ACCESS_CODE`, or `DID_CLIENT_KEY` to GitHub, source code, screenshots, or public messages.
- Do not expose the OpenAI API key in the Android app. It belongs only in Render environment variables.
- The D-ID client key is used by the browser SDK and must be restricted to the exact service origin in D-ID settings. Do not use a wildcard allowed domain.
- OpenAI and D-ID usage may incur charges. Set provider-side usage limits/alerts and review current pricing before public release.
- The in-memory rate limit resets when the service restarts and is not a replacement for production abuse monitoring.
- A healthy endpoint only verifies service configuration. Test chat, grammar, speech recognition, avatar video and audio separately on an actual Android device.
