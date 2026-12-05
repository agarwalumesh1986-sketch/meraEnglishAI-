#!/usr/bin/env python3
"""Audit exam-bank structure and report curriculum coverage gaps.

This checks data integrity, not factual correctness. Human subject-matter review
and official syllabus/source verification are still required before publication.
"""
from collections import Counter
from pathlib import Path
import json
import sys

ROOT = Path(__file__).resolve().parents[1]
BANK_DIR = ROOT / "curriculum" / "exam"
files = sorted(BANK_DIR.glob("*.json"))
errors, warnings = [], []
seen_ids, seen_questions = set(), set()
subject_counts = Counter()
topic_counts = Counter()
difficulty_counts = Counter()
total = 0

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
        options = q.get("options")
        answer = q.get("answerIndex")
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
            warnings.append(f"{where}: duplicate/near-duplicate prompt text")
        seen_questions.add(prompt)

        if not isinstance(options, list) or len(options) < 2 or any(not str(x).strip() for x in options):
            errors.append(f"{where}: invalid options")
        elif len(set(str(x).strip().casefold() for x in options)) != len(options):
            warnings.append(f"{where}: duplicate options")

        if not isinstance(answer, int) or isinstance(answer, bool) or not isinstance(options, list) or not 0 <= answer < len(options):
            errors.append(f"{where}: invalid answerIndex")
        if not explanation:
            errors.append(f"{where}: missing Hindi explanation")
        if not topic:
            warnings.append(f"{where}: missing topic tag")
        else:
            topic_counts[(subject, topic)] += 1
        if difficulty not in {"easy", "medium", "hard"}:
            warnings.append(f"{where}: missing/unknown difficulty")
        else:
            difficulty_counts[(subject, difficulty)] += 1
        if not q.get("source") and not q.get("sourceType"):
            warnings.append(f"{where}: no provenance/source metadata")
        if not q.get("examTracks"):
            warnings.append(f"{where}: no verified exam-track mapping")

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

if warnings:
    print(f"\nWARNINGS ({len(warnings)}):")
    for item in warnings[:80]:
        print("  - " + item)
    if len(warnings) > 80:
        print(f"  ... and {len(warnings) - 80} more")
if errors:
    print(f"\nERRORS ({len(errors)}):")
    for item in errors:
        print("  - " + item)
    sys.exit(1)

print("\nStructural audit passed. Warning items require editorial review; this is not a factual/content approval.")
