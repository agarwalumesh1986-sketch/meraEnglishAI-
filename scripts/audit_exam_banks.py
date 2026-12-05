#!/usr/bin/env python3
"""Structural audit plus a conservative question-answer verification ledger.

A legacy reviewFlag is not proof that the answer was independently checked.
Only a verification object with a reviewer, source URL, and matching verified
answer index counts as independently verified. This script cannot prove facts.
"""
from collections import Counter
from pathlib import Path
import json
import sys

ROOT = Path(__file__).resolve().parents[1]
BANK_DIR = ROOT / "curriculum" / "exam"
files = sorted(BANK_DIR.glob("*.json"))
errors, warnings = [], Counter()
seen_ids, seen_questions = set(), set()
subject_counts, topic_counts, difficulty_counts = Counter(), Counter(), Counter()
total = verified = 0
missing_provenance = missing_track_mapping = missing_review_flag = 0
legacy_review_flags = 0

if not files:
    errors.append("No exam bank JSON files found.")

for path in files:
    try:
        bank = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        errors.append(f"{path.name}: invalid JSON: {exc}")
        continue

    subject = str(bank.get("subject", "")).strip()
    group = str(bank.get("group", "")).strip()
    questions = bank.get("questions")
    if not subject or not group:
        errors.append(f"{path.name}: missing subject/group metadata")
    if not isinstance(questions, list) or not questions:
        errors.append(f"{path.name}: questions must be a non-empty array")
        continue
    if bank.get("questionCount") != len(questions):
        errors.append(f"{path.name}: questionCount does not match actual questions")

    subject_counts[subject] += len(questions)
    total += len(questions)

    for index, q in enumerate(questions, 1):
        where = f"{path.name} question {index}"
        if not isinstance(q, dict):
            errors.append(f"{where}: item must be an object")
            continue
        qid = str(q.get("id", "")).strip()
        prompt = " ".join(str(q.get("question", "")).lower().split())
        options, answer = q.get("options"), q.get("answerIndex")
        explanation = str(q.get("explanationHi", "")).strip()
        topic = str(q.get("topic", "")).strip()
        difficulty = str(q.get("difficulty", "")).strip().lower()

        if not qid:
            errors.append(f"{where}: missing id")
        elif qid in seen_ids:
            errors.append(f"{where}: duplicate id {qid}")
        seen_ids.add(qid)

        if not prompt:
            errors.append(f"{where}: empty question")
        elif prompt in seen_questions:
            warnings["duplicate/near-duplicate prompt"] += 1
        seen_questions.add(prompt)

        if not isinstance(options, list) or len(options) < 2 or any(not str(x).strip() for x in options):
            errors.append(f"{where}: invalid options")
        elif len(set(str(x).strip().casefold() for x in options)) != len(options):
            warnings["duplicate options"] += 1

        if (not isinstance(answer, int) or isinstance(answer, bool)
                or not isinstance(options, list) or not 0 <= answer < len(options)):
            errors.append(f"{where}: invalid answerIndex")
        if not explanation:
            errors.append(f"{where}: missing Hindi explanation")
        if not topic:
            warnings["missing topic tag"] += 1
        else:
            topic_counts[(subject, topic)] += 1
        if difficulty not in {"easy", "medium", "hard"}:
            warnings["missing/unknown difficulty"] += 1
        else:
            difficulty_counts[(subject, difficulty)] += 1

        if not q.get("source") and not q.get("sourceType"):
            missing_provenance += 1
        if not q.get("examTracks"):
            missing_track_mapping += 1
        if not q.get("reviewFlag"):
            missing_review_flag += 1
        if str(q.get("reviewFlag", "")).startswith("reviewed-"):
            legacy_review_flags += 1

        evidence = q.get("verification")
        if isinstance(evidence, dict):
            if (evidence.get("status") == "verified"
                    and str(evidence.get("reviewer", "")).strip()
                    and str(evidence.get("sourceUrl", "")).startswith("https://")
                    and evidence.get("verifiedAnswerIndex") == answer):
                verified += 1

print(f"Exam-bank audit: {len(files)} files, {total} questions")
print("Questions by subject:")
for subject, count in sorted(subject_counts.items()):
    print(f"  - {subject}: {count}")
print("Difficulty distribution:")
for (subject, level), count in sorted(difficulty_counts.items()):
    print(f"  - {subject} / {level}: {count}")
print("Topic coverage:")
for (subject, topic), count in sorted(topic_counts.items()):
    print(f"  - {subject} / {topic}: {count}")

print()
print("ANSWER-VERIFICATION STATUS:")
print(f"  - Independently evidenced answer verifications: {verified}/{total}")
print(f"  - Legacy 'reviewed-*' labels (not independent evidence): {legacy_review_flags}")
print(f"  - Questions missing source/provenance metadata: {missing_provenance}")
print(f"  - Questions missing exam-track mapping: {missing_track_mapping}")
print(f"  - Questions missing review flag: {missing_review_flag}")
print("  - Unverified questions must not be marketed as official PYQs.")

if warnings:
    print()
    print(f"WARNINGS ({sum(warnings.values())}):")
    for category, count in sorted(warnings.items()):
        print(f"  - {category}: {count}")
if errors:
    print()
    print(f"ERRORS ({len(errors)}):")
    for item in errors:
        print("  - " + item)
    sys.exit(1)

print()
print("Structural audit passed. This is not factual approval of the answer keys.")
