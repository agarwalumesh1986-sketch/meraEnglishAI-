# Competitive Exam Premium — Product and Curriculum Plan

Status: implementation plan; this document does not claim that the listed features are already in the app.

## Product promise
Help learners prepare consistently for selected objective competitive examinations through syllabus-mapped lessons, practice, timed tests, explanations, revision and progress tracking. Do not claim that an app alone guarantees selection or completely replaces books, official notices, or classroom coaching.

## First supported exam tracks
1. SSC CGL / CHSL foundation track.
2. Banking foundation track (IBPS Clerk/CSA and PO).
3. Railway and state-level foundation track only after their current official notices and syllabi have been mapped and reviewed.

Every exam track must store its source notice, exam cycle, checked date, sections, marks, timing, negative marking and syllabus version. Exam patterns are configurable and must never be hard-coded as universal rules.

## Syllabus map

### Common core
- English: grammar, vocabulary, error detection, sentence improvement, cloze test, fillers, para jumbles, reading comprehension.
- Reasoning: analogy, classification, series, coding-decoding, direction, blood relation, syllogism, Venn diagram, order/ranking, puzzles, seating arrangement, non-verbal reasoning, data sufficiency.
- Quantitative aptitude: number system, simplification, percentage, ratio, average, profit/loss/discount, interest, partnership, mixture, time/work, pipes, speed/time/distance, algebra, geometry, mensuration, trigonometry, data interpretation, statistics and probability where required.
- General awareness: history, geography, polity, economy, science, static GK and current affairs with dated sources.
- Banking add-on: banking/financial awareness, RBI and monetary policy, digital banking, economy, data analysis and interpretation, descriptive English for relevant PO tracks.
- SSC Tier-II add-ons: higher mathematical abilities, advanced reasoning, English comprehension and any post-specific modules (such as statistics or finance/economics) only for the applicable posts.

## Learning experience required
1. Diagnostic test at onboarding; assign a level and baseline by subject/topic.
2. Topic lessons with concept, worked examples, formula/shortcut where valid, common traps and a short practice set.
3. Practice modes: topic-wise, mixed, easy/medium/hard, timed and untimed.
4. Full mocks and sectional mocks configured per exam cycle; include section timers and negative marking only when the official pattern requires them.
5. After every test: score, accuracy, time per question, attempted/unattempted, topic-wise strengths/weaknesses, wrong-answer review and retry queue.
6. Revision: bookmarks, mistake notebook, spaced revision reminders and weak-topic drills.
7. Monthly freshness: a dated current-affairs pack, new reviewed question sets, new mock tests and a release note describing what was added.
8. Accessibility: Hindi explanations, readable fonts, low-data mode, clear answer feedback and screen-reader labels.

## Question-bank quality rules
- Every item must have a unique ID, exam track, subject, topic, subtopic, difficulty, source/provenance, review status, answer and explanation.
- Quantitative questions need a verified calculation and a worked solution; reasoning questions need an unambiguous rule; English items need a grammar/rationale check; current affairs need an as-of date and reliable source.
- Distractors must be plausible and exactly one answer should be correct unless the item explicitly states otherwise.
- Review every question before publication. Do not label generated or memory-based items as official previous-year questions.
- Keep official previous-year questions separate and use only material with appropriate rights/provenance.
- Track duplicate questions, answer distribution, difficulty balance and topic coverage in automated validation.

## Monthly subscription value
A paid learner should receive continuing value, not merely the same 800 questions:
- New reviewed practice packs and mock tests on a published schedule.
- Updated current affairs with dates and references.
- Personalised weak-topic revision and progress history.
- Exam-pattern updates when official notices change.
- Clear release notes and an in-app report-an-error option.

## Entitlement rules
- Introductory/Trial entitlement: general English learning, speaking, grammar, pronunciation and Kids English only.
- Active paid monthly entitlement: all exam tracks, premium question banks, notes, PDFs, mock tests, analytics and revision features.
- The server must verify Google Play purchase tokens and subscription state before returning premium content. Never rely on a hidden button, local preference, app access code or a client-supplied `isPremium` flag.
- Do not package premium question banks or downloadable premium notes in the public APK. Do not expose static public URLs for premium files.
- Cache only what the entitlement policy explicitly permits; re-check access on expiry and restore purchases.
- Explain price, introductory phase, renewal price, billing period, auto-renewal and cancellation before purchase. The exact ₹1/one-day offer must be validated in Play Console before it is advertised.

## Delivery phases and acceptance criteria

### Phase 1 — Secure foundation
- Move all exam JSON banks out of Android assets.
- Add server-side entitlement and protected exam-content APIs.
- Add Google Play Billing purchase flow and backend purchase-token verification.
- Acceptance: a trial account cannot retrieve premium content by calling the API directly; an active subscriber can; expired/cancelled entitlement is denied after state refresh.

### Phase 2 — Study engine
- Build reusable question, answer, timer, scoring and review models.
- Add topic-wise and difficulty filters, bookmarks, wrong-answer notebook and progress persistence.
- Acceptance: scores and review records survive app restart and are associated with the correct learner.

### Phase 3 — Exam tracks and mock tests
- Implement separate exam templates and configurable sectional timers/marking.
- Start with SSC CGL/CHSL and IBPS Clerk/PO; add Railway/state tracks only after syllabus verification.
- Acceptance: test structure matches the selected official cycle; no one-size-fits-all pattern.

### Phase 4 — Freshness and retention
- Publish monthly current-affairs packs, reviewed question additions and new mocks.
- Show last-updated dates and release notes.
- Acceptance: every current-affairs item has a dated source; monthly pack has a QA report.

### Phase 5 — Pilot and improvement
- Pilot with 20–30 learners; measure activation, weekly active use, mock completion, accuracy improvement, renewal intent, refunds and support issues.
- Improve based on observed usage; do not promise selection or guaranteed scores.

## Current known gap
The repository currently contains 20 JSON banks (800 questions) and the integration script copies them into Android assets for offline access. The existing app also has exam/library screens that can reach exam content. This is incompatible with secure trial-versus-paid access and must be redesigned before launch.
