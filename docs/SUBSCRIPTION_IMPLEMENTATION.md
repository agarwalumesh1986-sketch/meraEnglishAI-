# Mera English AI — Subscription implementation specification

Status: entitlement policy clarified; Google Play Billing and server-side purchase verification are NOT implemented yet.

## Requested ₹1 introductory access
The ₹1 introductory purchase should unlock the full interactive learning experience, except downloadable PDF files.

Included during the ₹1 introductory period:
- AI English female teacher / Coach Mia experience, including speaking practice, listening and conversation features that are implemented and available.
- Kids learning section and Kids John character/activities, where present in the app.
- All interactive English lessons, grammar practice, vocabulary, pronunciation and speaking exercises.
- Competitive exam sections: English Language, Reasoning, Mathematics/Quantitative Aptitude and General Awareness.
- Separate mock tests, timed tests, results and review screens.
- In-app quick notes and interactive learning content, provided they are not downloadable PDF files.

Excluded during the ₹1 introductory period:
- Every downloadable PDF: English Language, Reasoning, Mathematics, General Awareness and the full English Speaking Course.
- Any PDF export or PDF download button that creates a downloadable copy of learning material.

Important distinction: the PDF exclusion is about downloadable PDF files. It does not automatically exclude interactive lessons, mock tests, questions, teacher sessions or ordinary in-app text content.

## Paid full-access subscription
A separately configured full-access paid subscription may include the downloadable PDF library as well as all interactive features. Exact renewal price, billing period, offer duration, taxes and cancellation terms must match the actual Play Console configuration and be shown before purchase.

## Offer and disclosure rules
- The ₹1 introductory offer must only be displayed after the exact offer is created and confirmed in Play Console for the selected subscription product/base plan.
- Do not call a paid ₹1 offer a free trial.
- Before purchase, show the exact first charge, introductory duration, renewal amount and period, auto-renewal status, cancellation instructions, and applicable taxes/terms.
- Do not promise a renewal price until it is configured and verified in Play Console.



## Confirmed commercial terms (user decision, 2026-12-06)
- Introductory phase: ₹1 as a single payment for exactly 1 day.
- Renewal base plan: ₹299 for 1 month, auto-renewing monthly.
- At the end of the 1-day introductory phase, Google Play should transition the subscription to the ₹299 monthly base-plan price, provided the user accepted the auto-renewing purchase and the payment method is valid.
- The purchase disclosure must state prominently: "आज ₹1 / 1 दिन; उसके बाद ₹299 प्रति माह, अपने-आप हर महीने रिन्यू होगा, जब तक आप कैंसिल नहीं करते।" Also show applicable taxes, cancellation/manage-subscription instructions and the exact Google Play checkout price.
- The ₹1 offer must be configured as a single-payment introductory pricing phase for 1 day on an auto-renewing monthly base plan. Do not use a prepaid base plan for this offer. Confirm ₹1 is accepted as a valid price for India in Play Console before publishing; Google Play regional price limits apply.
- This is a paid introductory offer, not a free trial.

## Entitlement matrix

| Feature | ₹1 introductory access | Full paid access |
|---|---|---|
| AI female English teacher / Coach Mia | Included | Included |
| Kids section / Kids John | Included | Included |
| Interactive English lessons and speaking practice | Included | Included |
| Grammar, vocabulary and pronunciation practice | Included | Included |
| Competitive exam subject sections | Included | Included |
| Separate mock tests, timed tests and review | Included | Included |
| In-app quick notes and non-PDF learning content | Included | Included |
| Downloadable subject PDFs | Excluded | Included, if entitlement active |
| Downloadable full Speaking Course PDF | Excluded | Included, if entitlement active |
| PDF export / save-to-device | Excluded | Included, if entitlement active |

Free/basic users retain only the explicitly designated basic content; they do not receive the ₹1 introductory entitlement unless a valid purchase is verified.

## Required secure architecture
1. Android app uses Google Play Billing Library and launches the Play purchase flow. The app never decides that a purchase is valid.
2. App sends the Google Play purchase token and product ID to the backend over HTTPS.
3. Backend verifies the token using Google Play Developer API purchases.subscriptionsv2.get, using a Google service account with least-privilege access.
4. Backend stores the verified purchase token, product/base-plan/offer identifiers, package name, purchase state, expiry time, acknowledgement state, and linked app account in a durable database.
5. Backend acknowledges the purchase with Google Play where required, and processes Real-time Developer Notifications for renewals, cancellations, grace period, account hold, expiry and refunds.
6. Every premium API/content request checks the server-side entitlement and expiry. Hiding a button in Android is not access control.
7. Premium question banks and downloadable PDFs must not be shipped in the public APK or exposed as static unauthenticated URLs. Deliver premium content only after entitlement checks.
8. For the ₹1 tier, PDF download endpoints must deny access even when the introductory entitlement is active. The full-access entitlement may allow PDF downloads.
9. Provide restore-purchases flow and a clear manage/cancel subscription link.

## Blocking prerequisites
- A stable user identity/account flow is needed so purchases can be linked to the correct learner across reinstall/device changes. Current app has no real account/login system.
- A durable database is required. The current Render service is configured on the free plan and has no database attached; in-memory state or local files are not an acceptable subscription ledger.
- Play Console subscription product ID, base plan ID, offer ID, exact introductory duration, renewal product/price, package name and approved pricing/regions are needed.
- A Google Play Developer API service account must be created and granted access to the Play Console app. Store credentials only as Render environment secrets; never paste the private key into chat or commit it to GitHub.
- A Play Console internal-testing track and licensed tester accounts are needed for end-to-end purchase, renewal, cancellation and restore tests.

## Current repository gaps
- backend/server.js currently has health, avatar-config, chat, grammar and realtime-token routes only.
- No Google Play Billing dependency or purchase flow is wired in Android.
- No Google Play Developer API verification, durable purchase ledger, account identity, acknowledgement or RTDN handler exists.
- Competitive exam JSON banks are packaged in Android assets by the current build workflow. These must move behind authenticated entitlement-checked APIs before treating them as paid-only content.
- The current Android Digital Library displays PDF download buttons and copies bundled PDFs to Downloads. These buttons and assets must be gated/removed for the ₹1 tier; merely hiding the buttons is not secure if PDF files remain inside the APK.

## Implementation order
1. Add account identity and database schema/migrations.
2. Create Play Console subscription/base plan/offer and service-account access.
3. Implement backend purchase verification, acknowledgement, entitlement and RTDN processing.
4. Integrate Android Billing Library, purchase/restore UI and clear offer disclosures.
5. Enforce the ₹1 entitlement: all interactive features and mock tests included; all PDF download/export functions denied.
6. Move premium exam banks/notes and downloadable PDFs behind authenticated entitlement-checked APIs; do not bundle protected PDFs in the public APK.
7. Test end-to-end in Play internal testing, then prepare production release.
