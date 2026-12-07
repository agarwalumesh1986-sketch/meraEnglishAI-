# Mera English AI — Subscription implementation specification

Status: pricing decision updated; Google Play Billing and server-side purchase verification are NOT implemented yet.

## Subscription pricing — confirmed user decision (2026-12-07)
- Monthly subscription price: ₹99 per month.
- No ₹1 trial, no ₹1 introductory payment, and no introductory pricing phase.
- The ₹99 monthly subscription starts from the first paid purchase. Show the exact Google Play checkout price, billing period, auto-renewal status, applicable taxes/terms and cancellation/manage-subscription instructions before purchase.
- Do not display ₹299 or ₹1 anywhere in the subscription purchase UI or offer disclosures.
- The subscription is intended to provide full premium access, including interactive learning, exam preparation, mock tests, analytics and downloadable PDFs, while the user has an active verified entitlement.
- Free/basic users retain only the explicitly designated basic content.

## Entitlement matrix

| Feature | Free/basic access | Active ₹99/month subscription |
|---|---|---|
| AI English teacher / Coach Mia and speaking practice | Basic limits | Full access |
| Interactive English lessons, grammar and vocabulary | Basic limits | Full access |
| Pronunciation and conversation practice | Basic limits | Full access |
| Competitive exam subject sections | Limited sample | Full access |
| Mock tests, timed tests and review | Limited sample | Full access |
| In-app notes and learning content | Basic content | Full access |
| Downloadable subject PDFs and Speaking Course PDF | Locked | Full access |
| PDF export / save-to-device | Locked | Full access |

## Required secure architecture
1. Android app uses Google Play Billing Library and launches the Play purchase flow. The app never decides that a purchase is valid.
2. App sends the Google Play purchase token and product ID to the backend over HTTPS.
3. Backend verifies the token using Google Play Developer API purchases.subscriptionsv2.get, using a Google service account with least-privilege access.
4. Backend stores the verified purchase token, product/base-plan/offer identifiers, package name, purchase state, expiry time, acknowledgement state, and linked app account in a durable database.
5. Backend acknowledges the purchase with Google Play where required, and processes Real-time Developer Notifications for renewals, cancellations, grace period, account hold, expiry and refunds.
6. Every premium API/content request checks the server-side entitlement and expiry. Hiding a button in Android is not access control.
7. Premium question banks and downloadable PDFs must not be shipped in the public APK or exposed as static unauthenticated URLs. Deliver premium content only after entitlement checks.
8. PDF download endpoints must require an active, verified ₹99/month subscription entitlement.
9. Provide restore-purchases flow and a clear manage/cancel subscription link.

## Blocking prerequisites
- A stable user identity/account flow is needed so purchases can be linked to the correct learner across reinstall/device changes. Current app has no real account/login system.
- A durable database is required. The current Render service is configured on the free plan and has no database attached; in-memory state or local files are not an acceptable subscription ledger.
- Play Console subscription product ID, base plan ID, ₹99 monthly price, package name and approved pricing/regions are needed. Do not create an introductory offer or trial.
- A Google Play Developer API service account must be created and granted access to the Play Console app. Store credentials only as Render environment secrets; never paste the private key into chat or commit it to GitHub.
- A Play Console internal-testing track and licensed tester accounts are needed for end-to-end purchase, renewal, cancellation and restore tests.

## Current repository gaps
- backend/server.js currently has health, avatar-config, chat, grammar and realtime-token routes only.
- No Google Play Billing dependency or purchase flow is wired in Android.
- No Google Play Developer API verification, durable purchase ledger, account identity, acknowledgement or RTDN handler exists.
- Competitive exam JSON banks are packaged in Android assets by the current build workflow. These must move behind authenticated entitlement-checked APIs before treating them as paid-only content.
- The current Android Digital Library displays PDF download buttons and copies bundled PDFs to Downloads. These buttons and assets must be gated for free/basic users; merely hiding the buttons is not secure if premium PDF files remain inside the APK.

## Implementation order
1. Add account identity and database schema/migrations.
2. Create the ₹99/month Play Console subscription/base plan and service-account access; do not configure a trial or introductory offer.
3. Implement backend purchase verification, acknowledgement, entitlement and RTDN processing.
4. Integrate Android Billing Library, purchase/restore UI and clear offer disclosures.
5. Enforce the ₹99/month entitlement: grant premium interactive features, mock tests and PDFs only while the verified monthly subscription is active.
6. Move premium exam banks/notes and downloadable PDFs behind authenticated entitlement-checked APIs; do not bundle protected PDFs in the public APK.
7. Test end-to-end in Play internal testing, then prepare production release.
