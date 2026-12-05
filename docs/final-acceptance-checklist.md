# Mera English AI — Final acceptance checklist

This checklist separates code/CI checks from tests that require the owner's Android phone, Render account, D-ID account, and Google Play Console.

## A. Android device acceptance (owner must run on a real phone)
- [ ] Install the latest signed release APK on Android 12.
- [ ] Launch, rotate if supported, navigate every Home tile and return/back.
- [ ] Open Coach Mia image and confirm it is sharp, correctly cropped, and not stretched.
- [ ] Open each English course level and play every available lesson audio.
- [ ] Complete one lesson, close/reopen app, and confirm navigation remains stable.
- [ ] Open all four exam subjects; answer at least 5 questions in each; verify explanations and score.
- [ ] Open each study book; download its PDF; open the PDF in a viewer; inspect Hindi glyphs, page breaks, and all chapters.
- [ ] Enable airplane mode and test the features advertised as offline. Do not assume AI chat/live avatar works offline.
- [ ] Deny microphone permission once; confirm typed fallback works and app does not crash.
- [ ] Grant microphone permission; test speech recognition in a quiet room and noisy room; confirm transcript is inserted correctly.
- [ ] Test Live Coach WebView audio permission prompt; confirm microphone indicator appears only while recording and session can disconnect.
- [ ] Record app version, phone model, Android version, and screenshots/video for each failure.

## B. Render backend / OpenAI / D-ID acceptance
1. Import `render.yaml` as a Render Blueprint.
2. In Render Environment, set private values: `OPENAI_API_KEY`, `APP_ACCESS_CODE`, `DID_AGENT_ID`, and `DID_CLIENT_KEY`. Never put these in GitHub, APK source, or chat.
3. Use the exact Render HTTPS service origin in the D-ID allowed-origin configuration.
4. Open `/health`. Require `ok`, `chatConfigured`, `voiceConfigured`, and `avatarConfigured` to be true.
5. Test authenticated chat, grammar correction, Realtime voice session, D-ID avatar session, audio/video playback, reconnect, and disconnect.
6. Confirm logs do not expose API keys, app access code, client keys, transcripts, or other sensitive learner data.
7. Set provider usage/budget limits before giving the app to learners.

Health flags only indicate environment variables exist. They do not prove successful provider authentication or a working video/audio session.

## C. Privacy / Google Play readiness
- [ ] Publish a privacy policy at a stable public HTTPS URL and place the same URL in Play Console and the app listing.
- [ ] Complete Data safety based on the actual deployed behavior: speech/audio, transcripts, chat content, identifiers, diagnostics, third-party providers, retention, deletion, and sharing.
- [ ] Complete content rating, target audience, ads declaration, app access instructions, support contact, screenshots, icon, and store listing.
- [ ] If children are in the target audience, review Google Play Families requirements and applicable parental-consent rules before analytics, ads, or monetization.
- [ ] Run internal testing and review the Play pre-launch report before production rollout.

A policy draft is not a published policy. The final policy must match the actual server/provider retention and processing settings.

## D. Google Play subscriptions
- [ ] In Play Console create the subscription product(s), base plan(s), and exact product IDs/prices/regions/trial terms.
- [ ] Add the compatible Play Billing Library and implement product query, purchase flow, pending/cancel/error states, acknowledgement, restore/query purchases, and entitlement UI.
- [ ] Add backend purchase-token verification using a private Google Play Developer API service account; never embed service-account credentials in the APK.
- [ ] Verify package name, product ID, purchase state, acknowledgement, expiry, renewal, cancellation, refund/revocation; make token processing idempotent.
- [ ] Test with Play licensed testers for success, cancel, pending, restore, and expired/revoked cases.
- [ ] Do not advertise or sell subscriptions until all tests pass.

## E. Signing and release
- [ ] Keep the upload keystore and passwords private and backed up.
- [ ] Keep the same upload key for future updates.
- [ ] Verify final package name/version, install/upgrade behavior, AAB upload, Play pre-launch report, and staged rollout.
- [ ] CI success proves compilation/packaging only; it does not prove device, provider, billing, or Play policy acceptance.
