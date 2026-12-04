# Release readiness checklist

## Backend / Render
- [ ] Import the repository's root `render.yaml` as a Render Blueprint.
- [ ] Set `OPENAI_API_KEY`, a strong `APP_ACCESS_CODE`, `DID_AGENT_ID`, and `DID_CLIENT_KEY` in Render Environment.
- [ ] Wait for deployment and verify `/health`: `ok`, `chatConfigured`, and `avatarConfigured` should be true.
- [ ] Test `POST /api/coach/chat` and `POST /api/coach/grammar` with the app access header.

## Coach Mia / microphone
- [ ] Confirm D-ID allowed domain exactly matches the Render HTTPS origin.
- [ ] Test Start lesson, typed chat, avatar video, avatar audio, and disconnect separately.
- [ ] Test Android microphone permission and speech recognition on a physical Android phone.
- [ ] Test the fallback text-entry path when Android speech recognition is unavailable.
- [ ] Confirm D-ID plan/credits and OpenAI API usage limits before inviting public users.

## Android release
- [ ] Download the signed APK and AAB from the successful GitHub Actions release artifact.
- [ ] Install the APK on a physical device and test all navigation and lessons.
- [ ] Test fresh install, app restart, offline behavior, microphone denial/grant, and Android 12 compatibility.
- [ ] Keep the signing keystore and passwords private and backed up. Never commit them to the repository.

## Google Play billing (not implemented yet)
- [ ] Create subscription products and base plans in Play Console; record exact product IDs.
- [ ] Add Google Play Billing Library and implement purchase, acknowledge, restore, pending purchase, cancellation and error states.
- [ ] Implement server-side purchase-token verification using a private Google Play Developer API service account.
- [ ] Test license testers and internal testing track before enabling subscriptions.
- [ ] For a child-focused learning app, complete the applicable Families, privacy, parental consent and ads policy review before monetization.

A successful GitHub Actions build is only a compile/package result. It is not proof of live provider configuration, microphone operation, avatar streaming, payment processing, or Play Store policy approval.
