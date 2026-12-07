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
}
html = root / "android" / "live_coach.html"
avatar = root / "android" / "coach_mia_avatar.jpg"
speaking_pdf = root / "books" / "pdfs" / "Mera_English_AI_Professional_Speaking_Course_100_Plus_Pages.pdf"

for file in [manifest, html, avatar, speaking_pdf, *sources.values()]:
    if not file.is_file() or file.stat().st_size == 0:
        sys.exit(f"Required English-teacher or Speaking Course file missing/empty: {file}")

try:
    tree = ET.parse(manifest)
except ET.ParseError as exc:
    sys.exit(f"AndroidManifest.xml is invalid: {exc}")

android = "{http://schemas.android.com/apk/res/android}"
root_tag = tree.getroot()
existing_permissions = {node.get(android + "name") for node in root_tag.findall("uses-permission")}
for permission in ("android.permission.INTERNET", "android.permission.RECORD_AUDIO"):
    if permission not in existing_permissions:
        ET.SubElement(root_tag, "uses-permission", {android + "name": permission})

application = root_tag.find("application")
if application is None:
    sys.exit("AndroidManifest.xml has no application element.")
application.set(android + "usesCleartextTraffic", "false")
application.set(android + "allowBackup", "false")

# Keep only the AI teacher activities. Remove obsolete exam/grammar/pronunciation activities.
keep = {".MainActivity", ".ChatCoachActivity", ".LiveCoachActivity"}
for node in list(application.findall("activity")):
    if node.get(android + "name") not in keep:
        application.remove(node)
existing = {node.get(android + "name") for node in application.findall("activity")}
for name in (".ChatCoachActivity", ".LiveCoachActivity"):
    if name not in existing:
        ET.SubElement(application, "activity", {android + "name": name, android + "exported": "false"})
tree.write(manifest, encoding="utf-8", xml_declaration=True)

java_target = root / "app" / "src" / "main" / "java" / "com" / "meraenglishai" / "app"
java_target.mkdir(parents=True, exist_ok=True)
for name, source in sources.items():
    shutil.copy2(source, java_target / name)

assets = root / "app" / "src" / "main" / "assets"
assets.mkdir(parents=True, exist_ok=True)
shutil.copy2(html, assets / "live_coach.html")
shutil.copy2(avatar, assets / "coach_mia_avatar.jpg")

pdf_target = assets / "study_books"
pdf_target.mkdir(parents=True, exist_ok=True)
destination = pdf_target / "Complete_English_Speaking_Course.pdf"
shutil.copy2(speaking_pdf, destination)
if destination.stat().st_size != speaking_pdf.stat().st_size or destination.stat().st_size < 1000:
    sys.exit("Speaking Course PDF asset copy verification failed.")

# Remove stale exam assets from a reused build workspace.
exam_target = assets / "exam"
if exam_target.exists():
    shutil.rmtree(exam_target)
for obsolete in ("English_Language.pdf", "Reasoning.pdf", "Mathematics.pdf", "General_Awareness.pdf"):
    old_pdf = pdf_target / obsolete
    if old_pdf.exists():
        old_pdf.unlink()

if (assets / "coach_mia_avatar.jpg").stat().st_size != avatar.stat().st_size:
    sys.exit("Coach Mia portrait asset copy verification failed.")

print("English Teacher integration complete. Verified Coach Mia portrait and the single Speaking Course PDF; exam assets excluded.")
