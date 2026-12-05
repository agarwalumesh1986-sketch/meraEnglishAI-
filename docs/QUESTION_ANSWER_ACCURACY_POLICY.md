# Question answer accuracy and release policy

## Non-negotiable rule
No question may be published as factually verified until its question text, all options, answer key, and Hindi explanation have been independently checked by a qualified reviewer against a reliable source or a reproducible calculation.

A legacy `reviewFlag` such as `reviewed-2026-12-05` is only historical metadata. It is not proof of independent verification.

## Verification record
For every checked question, add a `verification` object:
- `status`: `verified` only after review; otherwise `pending` or `needs-correction`.
- `reviewer`: reviewer name or accountable role.
- `sourceUrl`: HTTPS source that supports the answer (or a documented calculation/reference for quantitative questions).
- `verifiedAnswerIndex`: the checked zero-based answer index.
- `checkedAt`: ISO date.
- `reviewNote`: ambiguity, accepted variants, or correction details where needed.

The automated audit counts a question as independently evidenced only when status, reviewer, HTTPS source, and verified answer index are all present and match the current answer key. This is a minimum traceability check, not a substitute for human judgment.

## Review checklist
1. Confirm the question has one unambiguous best answer under the stated wording.
2. Recalculate quantitative answers independently; check units, rounding, and all plausible methods.
3. For reasoning questions, prove the pattern/logic and ensure no second option can also fit.
4. For English questions, check standard grammar, dialect/context, and whether alternatives are also acceptable.
5. For static general knowledge, cite an authoritative primary source where practical.
6. For current affairs, record the publication/effective date and refresh stale material.
7. Confirm the Hindi explanation actually supports the keyed answer.
8. Check distractors, spelling, translations, duplicated questions, and difficulty labels.
9. If a source conflicts or wording is ambiguous, mark `needs-correction` and keep it out of scored tests until fixed.

## Suitable source hierarchy
- Official exam notifications and syllabi for exam-pattern claims (SSC, IBPS, RRB, UPSC and relevant state recruiting bodies).
- Government ministries, statutory bodies, official gazettes, RBI, Election Commission, Parliament/Constitution text, and other primary public authorities for facts.
- Standard textbooks or reputable reference works for stable school-level concepts.
- For arithmetic and reasoning, a documented independent derivation is preferred.

Do not copy copyrighted question papers or claim original practice questions are official previous-year questions. Add a source attribution and exam-track mapping only when the actual source/syllabus has been checked.

## Current release status
The current bank contains 800 questions in 20 files. The automated structure audit can validate JSON shape, IDs, options, answer-index bounds, explanations, duplicates and metadata coverage. It cannot prove that an answer is factually correct. Until per-question evidence is recorded, the entire bank remains pending independent answer-key review and must not be advertised as 100% verified.
