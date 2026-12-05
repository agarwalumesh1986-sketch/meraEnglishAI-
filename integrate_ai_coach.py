#!/usr/bin/env python3
from pathlib import Path
import shutil
import sys
import xml.etree.ElementTree as ET

root = Path(".")
manifest = root / "AndroidManifest.xml"
sources = {
    "ChatCoachActivity.java": root / "android" / "ChatCoachActivity.java",
    "AiCoachClient.java": root / "android" / "AiCoachClient.java",
    "LiveCoachActivity.java": root / "android" / "LiveCoachActivity.java",
    "GrammarCheckerActivity.java": root / "android" / "GrammarCheckerActivity.java",
    "PronunciationPracticeActivity.java": root / "android" / "PronunciationPracticeActivity.java",
}
html = root / "android" / "live_coach.html"
avatar = root / "android" / "coach_mia_avatar.jpg"

for file in [manifest, html, avatar, *sources.values()]:
    if not file.is_file() or file.stat().st_size == 0:
        sys.exit(f"Required project file missing or empty: {file}")

# Fail early if the manifest is malformed or required app permissions/activities are absent.
try:
    tree = ET.parse(manifest)
except ET.ParseError as exc:
    sys.exit(f"AndroidManifest.xml is invalid: {exc}")

android = "{http://schemas.android.com/apk/res/android}"
root_tag = tree.getroot()
existing_permissions = {
    node.get(android + "name") for node in root_tag.findall("uses-permission")
}
for permission in ("android.permission.INTERNET", "android.permission.RECORD_AUDIO"):
    if permission not in existing_permissions:
        ET.SubElement(root_tag, "uses-permission", {android + "name": permission})

application = root_tag.find("application")
if application is None:
    sys.exit("AndroidManifest.xml has no application element.")
application.set(android + "usesCleartextTraffic", "false")
application.set(android + "allowBackup", "false")

existing_activities = {
    node.get(android + "name") for node in application.findall("activity")
}
for name in (".ChatCoachActivity", ".LiveCoachActivity", ".GrammarCheckerActivity", ".PronunciationPracticeActivity"):
    if name not in existing_activities:
        ET.SubElement(application, "activity", {
            android + "name": name,
            android + "exported": "false",
        })

tree.write(manifest, encoding="utf-8", xml_declaration=True)

java_target = root / "app" / "src" / "main" / "java" / "com" / "meraenglishai" / "app"
java_target.mkdir(parents=True, exist_ok=True)
for name, source in sources.items():
    shutil.copy2(source, java_target / name)

assets = root / "app" / "src" / "main" / "assets"
assets.mkdir(parents=True, exist_ok=True)
shutil.copy2(html, assets / "live_coach.html")
shutil.copy2(avatar, assets / "coach_mia_avatar.jpg")

# Copy reviewed exam question-bank JSON files into Android assets so the app
# can load them locally without a network connection.
exam_source = root / "curriculum" / "exam"
exam_target = assets / "exam"
exam_target.mkdir(parents=True, exist_ok=True)
exam_files = sorted(exam_source.glob("english_language_*.json"))
if not exam_files:
    sys.exit("No English Language exam question-bank JSON files found.")
for source in exam_files:
    shutil.copy2(source, exam_target / source.name)
    if (exam_target / source.name).read_bytes() != source.read_bytes():
        sys.exit(f"Exam asset copy verification failed: {source.name}")

copied_avatar = assets / "coach_mia_avatar.jpg"
if copied_avatar.stat().st_size != avatar.stat().st_size:
    sys.exit("Coach Mia portrait asset copy verification failed.")

print(f"AI Coach integration completed; permissions, activities, portrait and {len(exam_files)} English exam bank asset(s) verified.")
