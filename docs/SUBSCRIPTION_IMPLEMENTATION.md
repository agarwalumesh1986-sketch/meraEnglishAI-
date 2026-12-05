# Mera English AI — Subscription implementation specification

Status: design and prerequisites only. Google Play Billing and server-side purchase verification are NOT implemented yet.

## Proposed offer
- Introductory offer requested: ₹1 for 1 day.
- Renewal requested: ₹299 per month, auto-renewing.
- The ₹1 introductory offer must only be displayed after the exact offer is created and confirmed in Play Console for the selected subscription product/base plan. Do not promise it until Play Console confirms eligibility and terms.
- Before purchase, show the exact first charge, introductory duration, renewal amount and period, auto-renewal, cancellation instructions, and applicable taxes/terms.
- Never describe a paid ₹1 offer as a free trial.

## Entitlements
- Basic/free: introductory English lessons, basic speaking practice, grammar examples and selected Kids lessons.
- Premium: full English learning paths, full Kids library/games, competitive-exam courses (English, Reasoning, Quantitative Aptitude, General Awareness), mock tests and premium notes.
- Final entitlement matrix must be approved before implementation.

## Required secure architecture
1. Android app uses Google Play Billing Library and launches the Play purchase flow. The app never decides that a purchase is valid.
2. App sends the Google Play purchase token and product ID to the backend over HTTPS.
3. Backend verifies the token using Google Play Developer API purchases.subscriptionsv2.get, using a Google service account with least-privilege access.
4. Backend stores the verified purchase token, product/base-plan identifiers, package name, purchase state, expiry time, acknowledgement state, and linked app account in a durable database.
5. Backend acknowledges the purchase with Google Play where required, and processes Real-time Developer Notifications for renewals, cancellations, grace period, account hold, expiry and refunds.
6. Every premium API/content request checks the server-side entitlement and expiry. Hiding a button in Android is not access control.
7. Premium question banks and PDFs must not be shipped in the public APK or exposed as static unauthenticated URLs. Deliver them only after entitlement checks.
8. Provide restore-purchases flow and a clear manage/cancel subscription link.

## Blocking prerequisites
- A stable user identity/account flow is needed so purchases can be linked to the correct learner across reinstall/device changes. Current app has no real account/login system.
- A durable database is required. The current Render service is configured on the free plan and has no database attached; in-memory state or local files are not an acceptable subscription ledger.
- Play Console subscription product ID, base plan ID, offer ID, package name and approved pricing/regions are needed.
- A Google Play Developer API service account must be created and granted access to the Play Console app. Store credentials only as Render environment secrets; never paste the private key into chat or commit it to GitHub.
- A Play Console internal-testing track and licensed tester accounts are needed for end-to-end purchase, renewal, cancellation and restore tests.

## Security and release gates
- Do not grant premium access based on a client boolean, locally stored flag, screenshot, order ID alone, or unverified purchase token.
- Do not expose OpenAI API keys, Play service-account credentials, purchase tokens, or app access secrets in logs or UI.
- Test valid purchase, invalid token, wrong package/product, expired purchase, cancelled subscription, refund/revocation, pending purchase, grace period/account hold, restore, and repeated verification.
- Keep free/basic content available when billing services are temporarily unavailable; fail closed for premium access.

## Current repository gaps
- backend/server.js currently has health, avatar-config, chat, grammar and realtime-token routes only.
- No Google Play Billing dependency or purchase flow is wired in Android.
- No Google Play Developer API verification, durable purchase ledger, account identity, acknowledgement or RTDN handler exists.
- Competitive exam JSON banks are packaged in Android assets by the current build workflow. This must change before treating those banks as paid-only premium content.

## Implementation order
1. Add account identity and database schema/migrations.
2. Create Play Console subscription/base plan/offer and service-account access.
3. Implement backend purchase verification, acknowledgement, entitlement and RTDN processing.
4. Integrate Android Billing Library, purchase/restore UI and clear offer disclosures.
5. Move premium exam banks/notes behind authenticated entitlement-checked APIs.
6. Test end-to-end in Play internal testing, then prepare production release.
