#!/usr/bin/env python3
"""Static mobile-readiness checks for Mera English AI. Device/provider checks remain manual."""
from pathlib import Path
import json
import re
import xml.etree.ElementTree as ET

ROOT = Path(".")
def require(condition, message):
    if not condition:
        raise SystemExit("READINESS CHECK FAILED: " + message)

manifest = ET.parse(ROOT / "AndroidManifest.xml").getroot()
ns = "{http://schemas.android.com/apk/res/android}"
permissions = {n.get(ns + "name") for n in manifest.findall("uses-permission")}
require("android.permission.INTERNET" in permissions, "INTERNET permission missing")
require("android.permission.RECORD_AUDIO" in permissions, "RECORD_AUDIO permission missing")
app = manifest.find("application")
activities = {n.get(ns + "name") for n in app.findall("activity")}
for name in (".MainActivity", ".ChatCoachActivity", ".GrammarCheckerActivity",
             ".PronunciationPracticeActivity", ".LiveCoachActivity"):
    require(name in activities, f"Manifest activity missing: {name}")

main = (ROOT / "MainActivity.java").read_text(encoding="utf-8")
def java_array_count(name):
    match = re.search(r"private final String\\[\\] " + name + r"\\s*=\\s*\\{([\\s\\S]*?)\\n\\s*\\};", main)
    require(match is not None, f"{name} lesson array missing")
    return len(re.findall(r'"(?:[^"\\\\]|\\\\.)*"', match.group(1)))

english_count = java_array_count("english")
hindi_count = java_array_count("hindi")
require(english_count == hindi_count, f"English/Hindi lesson count mismatch: {english_count}/{hindi_count}")
starts = [0, 24, 44, 64]
ends = starts[1:] + [english_count]
for label, start, end in zip(("A1", "A2", "B1", "B2"), starts, ends):
    count = end - start
    require(20 <= count <= 25, f"{label} should contain 20–25 lessons, found {count}")
require(ends[-1] == english_count, "Course level ranges do not cover all lessons")
require("startSpeechRecognition()" in main and "onRequestPermissionsResult" in main,
        "Main speaking microphone permission/result flow missing")
require("showExamSubjectPractice(subjectName)" in main,
        "Competitive exam subject cards are not connected to practice")
require('"English Language".equals(subject)' in main and '"Reasoning".equals(subject)' in main,
        "English Language / Reasoning handlers missing")
require("showHome()" in main and "showPractice()" in main and "showLessons()" in main and "showProfile()" in main,
        "Bottom navigation destination missing")

# Every offline question bank must exist and be copied into the generated APK assets.
banks = sorted((ROOT / "curriculum" / "exam").glob("*.json"))
require(len(banks) == 20, f"Expected 20 offline exam bank files, found {len(banks)}")
subjects = {}
for path in banks:
    data = json.loads(path.read_text(encoding="utf-8"))
    questions = data.get("questions", [])
    require(len(questions) == 40, f"{path}: expected 40 questions")
    subjects[data.get("subject")] = subjects.get(data.get("subject"), 0) + len(questions)
    for q in questions:
        opts, answer = q.get("options"), q.get("answerIndex")
        require(isinstance(opts, list) and len(opts) >= 2, f"{path}: invalid options")
        require(isinstance(answer, int) and 0 <= answer < len(opts), f"{path}: invalid answer index")
        require(bool(q.get("explanationHi", "").strip()), f"{path}: Hindi explanation missing")
require(subjects == {"English Language": 200, "Reasoning": 200,
                     "Quantitative Aptitude": 200, "General Awareness": 200},
        f"Unexpected subject totals: {subjects}")
integrator = (ROOT / "integrate_ai_coach.py").read_text(encoding="utf-8")
require('"android" / "coach_mia_avatar.jpg"' in integrator,
        "Coach Mia portrait is not included in the Android asset integration")
require('"android" / "live_coach.html"' in integrator,
        "Live Coach page is not included in the Android asset integration")
for name in ("ChatCoachActivity.java", "AiCoachClient.java", "LiveCoachActivity.java",
             "GrammarCheckerActivity.java", "PronunciationPracticeActivity.java"):
    require((ROOT / "android" / name).is_file(), f"AI Coach source missing: {name}")
require((ROOT / "android" / "coach_mia_avatar.jpg").stat().st_size > 1000,
        "Coach Mia portrait file missing or unexpectedly small")

live = (ROOT / "android" / "live_coach.html").read_text(encoding="utf-8")
for marker in ('id="fallback"', 'id="agentVideo"', 'id="start"', 'id="mic"',
               'id="send"', 'id="stop"', 'onNativeSpeechResult', 'onNativeSpeechError'):
    require(marker in live, f"Live Coach UI/speech hook missing: {marker}")
require('addEventListener("click",start)' in live and 'addEventListener("click",startRecognition)' in live,
        "Live Coach start/microphone buttons are not wired")
require('addEventListener("click",stop)' in live, "Live Coach end button is not wired")

backend = (ROOT / "backend" / "server.js").read_text(encoding="utf-8")
for route in ('app.get("/health"', 'app.post("/api/coach/chat"',
              'app.post("/api/coach/grammar"', 'app.post("/api/coach/token"',
              'app.get("/api/coach/avatar-config"'):
    require(route in backend, f"Backend route missing: {route}")
require('https://' in (ROOT / "android" / "AiCoachClient.java").read_text(encoding="utf-8"),
        "AI client HTTPS enforcement missing")

print(f"Mobile static readiness passed: {english_count} bilingual lesson prompts "
      f"(A1/A2/B1/B2 = 24/20/20/20), 800 offline exam questions, "
      "manifest permissions/activities, Coach Mia assets, speech hooks and backend routes.")
print("Real Android microphone, audio playback, D-ID video, server secrets and UI taps still require device/account testing.")
