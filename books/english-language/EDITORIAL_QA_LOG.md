# English Language Foundation Book — Editorial QA Log

**Last updated:** 5 December 2026  
**Status:** Working editorial log; not a certificate of factual or exam-expert approval.

## Work completed in this pass

1. Added `PRACTICE_TESTS_04_05.md` with two original 25-question foundation tests (50 questions total).
2. Included bilingual question wording where appropriate, bilingual passage summaries, answer keys, and bilingual explanations.
3. Corrected the Chapter 27 Q20 explanation in `FOUNDATION_BOOK_DRAFT_01.md`: the answer is option B, “exchanged”. Removed an accidental drafting phrase (“Wait: …”) from the explanation.
4. Reviewed the new test keys against their explanations and passage/grammar context during drafting.

## Scope of the two new tests

- Test 4: subject–verb agreement, since/for, basic tense and passive voice, reported speech, question tags, gerund, vocabulary, reading comprehension, cloze, and sentence ordering.
- Test 5: subject–verb agreement, past perfect, articles, infinitive, passive voice, reported questions, question tags, fixed structures, vocabulary, reading comprehension, cloze, and sentence ordering.
- Both are compact 25-question practice sets with a suggested 25-minute duration.

## Important limits

- These are original foundation-level practice tests, not official previous-year questions (PYQs).
- They are not full-length SSC CGL, SSC CHSL, or IBPS mock tests.
- The new Markdown tests are not covered by `scripts/audit_exam_banks.py`; that script validates JSON exam-bank files under `curriculum/exam/`, not book manuscripts.
- A passing Android build does not establish that the book content, answer keys, Hindi typography, or PDF rendering are correct.
- The material still needs independent subject-expert review, Hindi-language proofreading, difficulty calibration, and mapping against the latest official exam syllabi before commercial publication.

## Remaining publication work

1. Conduct a chapter-by-chapter editorial review of all 27 existing manuscript chapters and both new tests.
2. Verify each answer key independently and check ambiguous grammar questions against context and accepted usage.
3. Expand the manuscript toward the planned 150–200-page target with substantive bilingual teaching, worked examples, graded exercises, and revision material—not filler.
4. Complete current official syllabus mapping before making exam-coverage claims.
5. The Android PDF writer now uses TextPaint and StaticLayout for Android's complex-script shaping and multiline layout. This is an improvement, not proof of embedded-font portability. Add a bundled, licensed Devanagari font if consistent cross-device rendering is required, then test conjuncts, matras, mixed Hindi-English text, search, and copy on Android and desktop.
6. Integrate book content into the Android app and test navigation, offline access, downloads, and readable typography on a real device.

## Review status

| Area | Status |
|---|---|
| New Tests 4–5 drafted | Complete |
| New tests' answer/explanation consistency spot-check | Complete at drafting level; independent review pending |
| Chapter 27 Q20 explanation correction | Complete |
| Full manuscript expert review | Pending |
| Official syllabus mapping | Pending |
| 150–200-page complete book | Not complete |
| Hindi PDF shaping improvement (StaticLayout) | Implemented; device QA pending |
| Embedded-font bilingual PDF | Not complete |
| Android book integration/device QA | Pending |
