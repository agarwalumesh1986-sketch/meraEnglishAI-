#!/usr/bin/env python3
from pathlib import Path
import shutil
import sys

root = Path(".")
manifest = root / "AndroidManifest.xml"
coach = root / "android" / "ChatCoachActivity.java"
client = root / "android" / "AiCoachClient.java"
live = root / "android" / "LiveCoachActivity.java"
html = root / "android" / "live_coach.html"
avatar = root / "android" / "coach_mia_avatar.jpg"
required = [manifest, coach, client, live, html, avatar]
for file in required:
    if not file.is_file():
        sys.exit(f"Required file missing: {file}")

xml = manifest.read_text(encoding="utf-8")
if "android.permission.INTERNET" not in xml:
    xml = xml.replace(
        '<uses-permission android:name="android.permission.RECORD_AUDIO"/>',
        '<uses-permission android:name="android.permission.RECORD_AUDIO"/>'
        '\n    <uses-permission android:name="android.permission.INTERNET"/>', 1)
for activity in ['.ChatCoachActivity', '.LiveCoachActivity']:
    if f'android:name="{activity}"' not in xml:
        xml = xml.replace(
            '<activity android:name=".MainActivity" android:exported="true">',
            f'<activity android:name="{activity}" android:exported="false"/>'
            '\n        <activity android:name=".MainActivity" android:exported="true">', 1)
if "android.permission.INTERNET" not in xml:
    sys.exit("Could not add INTERNET permission.")
for activity in ['.ChatCoachActivity', '.LiveCoachActivity']:
    if f'android:name="{activity}"' not in xml:
        sys.exit(f"Could not register {activity}.")
manifest.write_text(xml, encoding="utf-8")

target = root / "app" / "src" / "main" / "java" / "com" / "meraenglishai" / "app"
target.mkdir(parents=True, exist_ok=True)
shutil.copy2(coach, target / "ChatCoachActivity.java")
shutil.copy2(client, target / "AiCoachClient.java")
shutil.copy2(live, target / "LiveCoachActivity.java")
assets = root / "app" / "src" / "main" / "assets"
assets.mkdir(parents=True, exist_ok=True)
shutil.copy2(html, assets / "live_coach.html")
shutil.copy2(avatar, assets / "coach_mia_avatar.jpg")
print("AI Coach and Live Coach integration completed.")
