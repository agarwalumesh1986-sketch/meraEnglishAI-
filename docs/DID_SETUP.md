# D-ID Coach Mia setup for this project

The D-ID Embed snippet supplied for Coach Mia identifies the agent below. The Android app does not need the whole HTML `<script>` snippet: it uses the D-ID Agents SDK from the hosted `/coach` page.

## Values from the supplied Embed snippet

- Render variable `DID_AGENT_ID`: `v2_agt_yODxJPD_`
- Render variable `DID_CLIENT_KEY`: copy the Client Key from the D-ID Studio agent's Embed panel. Do not commit it to GitHub.

## D-ID allowed domain

In D-ID Studio, open this agent → **Embed** → **Manage Embed** → **Allowed Domains** → **Add domain**. Add the hostname of the Render service:

`mera-english-ai-coach-api.onrender.com`

If D-ID asks for an origin rather than a hostname, use:

`https://mera-english-ai-coach-api.onrender.com`

Do not add a wildcard domain for a public app. The current D-ID Manage Embed screenshot confirms this Render hostname is already listed under Allowed Domains with a green confirmation mark. Do not add it again unless D-ID later shows it missing.

## Render environment

Open the Render service `mera-english-ai-coach-api` → **Environment** and set:

| Key | Value |
|---|---|
| `DID_AGENT_ID` | `v2_agt_yODxJPD_` |
| `DID_CLIENT_KEY` | Client Key copied from this agent's Embed panel |
| `OPENAI_API_KEY` | Your server-side OpenAI API key |
| `APP_ACCESS_CODE` | A strong private code you choose |

Keep secret values in Render only. Never commit the Client Key, OpenAI API key, or App Access Code to GitHub or paste them into a public page or chat. Save the changes and wait for Render to finish redeploying.

## Verify the service

Open:

`https://mera-english-ai-coach-api.onrender.com/health`

Expected status fields after configuration:

- `ok: true`
- `avatarConfigured: true`
- `chatConfigured: true` (requires both OpenAI API key and App Access Code)
- `voiceConfigured: true` (requires both OpenAI API key and App Access Code)

The health endpoint reports whether configuration values exist; it does not prove D-ID streaming, microphone access, provider credits, or live AI replies are working.

## Test in the Android app

1. Open **Coach Mia → Settings**.
2. Enter backend URL `https://mera-english-ai-coach-api.onrender.com`.
3. Enter the same App Access Code configured in Render and save.
4. Open **Meet Coach Mia · Live Video** and tap **Start lesson with Mia**.
5. Test the video, audio, typed chat, and microphone separately on a real Android phone.

The Android app's microphone speech recognition depends on Android WebView support. If speech recognition is unavailable, test typed chat first. D-ID video and OpenAI chat/voice may incur separate usage charges.
