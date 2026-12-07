#!/usr/bin/env python3
"""Build four bilingual study-book manuscripts with the reviewed 200-question banks."""
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "dist"
SUBJECTS = {
    "English Language": {
        "book": "books/english-language/FOUNDATION_BOOK_DRAFT_01.md",
        "extra": "books/english-language/PRACTICE_TESTS_04_05.md",
        "prefix": "english_language_",
        "out": "Mera-English-AI-English-Language.pdf",
    },
    "Reasoning": {
        "book": "books/reasoning/REASONING_BOOK_DRAFT_01.md",
        "prefix": "reasoning_",
        "out": "Mera-English-AI-Reasoning.pdf",
    },
    "Quantitative Aptitude": {
        "book": "books/quantitative-aptitude/QUANTITATIVE_APTITUDE_BOOK_DRAFT_01.md",
        "prefix": "maths_",
        "out": "Mera-English-AI-Quantitative-Aptitude.pdf",
    },
    "General Awareness": {
        "book": "books/general-awareness/GENERAL_AWARENESS_BOOK_DRAFT_01.md",
        "prefix": "general_awareness_",
        "out": "Mera-English-AI-General-Awareness.pdf",
    },
}

def normalize_math(text):
    """Convert single or doubled TeX display delimiters to Pandoc dollar math."""
    return (text.replace("\\[", "$$").replace("\\]", "$$")
                .replace("\[", "$$").replace("\]", "$$"))

def md_escape(value):
    return str(value).replace("|", r"\|").replace("\n", " ").strip()

def main():
    OUT.mkdir(exist_ok=True)
    for subject, cfg in SUBJECTS.items():
        source = ROOT / cfg["book"]
        if not source.exists():
            raise SystemExit(f"Missing manuscript: {source}")
        parts = [normalize_math(source.read_text(encoding="utf-8"))]
        extra = cfg.get("extra")
        if extra and (ROOT / extra).exists():
            parts.append(normalize_math((ROOT / extra).read_text(encoding="utf-8")))
        bank_files = sorted((ROOT / "curriculum/exam").glob(cfg["prefix"] + "*.json"))
        questions = []
        for path in bank_files:
            data = json.loads(path.read_text(encoding="utf-8"))
            questions.extend(data.get("questions", []))
        if len(questions) != 200:
            raise SystemExit(f"{subject}: expected 200 MCQs, found {len(questions)}")
        parts.append(f"\n# पूर्ण अभ्यास प्रश्न-संग्रह / Complete MCQ Practice Bank\n\n")
        parts.append("प्रत्येक प्रश्न में चार विकल्प हैं। उत्तर-कुंजी और हिंदी व्याख्या प्रत्येक प्रश्न के साथ दी गई है।\n\n")
        for index, q in enumerate(questions, 1):
            options = q.get("optionsHi") or q.get("options") or []
            if len(options) != 4:
                raise SystemExit(f"{subject} {q.get('id')}: expected four options")
            answer = q.get("answerIndex")
            if not isinstance(answer, int) or not 0 <= answer < 4:
                raise SystemExit(f"{subject} {q.get('id')}: invalid answer index")
            prompt = q.get("questionHi") or q.get("question") or ""
            explanation = q.get("explanationHi") or ""
            if not prompt.strip() or not explanation.strip():
                raise SystemExit(f"{subject} {q.get('id')}: missing question/explanation")
            parts.append(f"## प्रश्न {index} / Question {index}\n\n")
            parts.append(f"**विषय:** {md_escape(q.get('topic','अभ्यास'))} · **स्तर:** {md_escape(q.get('difficulty','mixed'))}\n\n")
            parts.append(md_escape(prompt) + "\n\n")
            for n, option in enumerate(options):
                parts.append(f"{'ABCD'[n]}. {md_escape(option)}\n\n")
            parts.append(f"**सही उत्तर:** {'ABCD'[answer]}. {md_escape(options[answer])}\n\n")
            parts.append(f"**समाधान / Explanation:** {md_escape(explanation)}\n\n")
        target = OUT / (cfg["out"].replace(".pdf", ".md"))
        manuscript = "\n".join(parts)
        # Pandoc treats bracketed TeX math more reliably as display-dollar math.
        display_math = chr(36) * 2
        # Normalize escaped display-math delimiters throughout the assembled book,
        # including MCQ prompts and explanations imported from JSON banks.
        manuscript = re.sub(r"\\+\[", display_math, manuscript)
        manuscript = re.sub(r"\\+\]", display_math, manuscript)
        # Repair the legacy malformed distance/square-root expression.
        manuscript = re.sub(r"\{\[\s*d\s*=\s*\\sqrt\{([^{}]+)\}", r"d = √(\1)", manuscript)
        # Repair the Pandoc-escaped legacy form emitted as a literal brace before an opening bracket.
        manuscript = re.sub(r"\{\[\}\s*d\s*=\s*\\sqrt\{([^{}]+)\}", r"$d = \\sqrt{\1}$", manuscript)
        # Normalize a legacy escaped opening display-math marker that Pandoc otherwise sends to LaTeX as plain text.
        manuscript = manuscript.replace("{[}", display_math)
        target.write_text(manuscript, encoding="utf-8")
        print(f"{subject}: {len(questions)} four-option MCQs -> {target}")
if __name__ == "__main__":
    main()
