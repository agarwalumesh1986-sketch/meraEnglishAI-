#!/usr/bin/env python3
from pathlib import Path
import shutil
import sys

root = Path(".")
manifest = root / "AndroidManifest.xml"
coach = root / "android" / "ChatCoachActivity.java"
client = root / "android" / "AiCoachClient.java"

required = [manifest, coach, client]

for file in required:
    if not file.is_file():
        sys.exit(f"Required file missing: {file}")

xml = manifest.read_text(encoding="utf-8")

if "android.permission.INTERNET" not in xml:
    xml = xml.replace(
        '<uses-permission android:name="android.permission.RECORD_AUDIO"/>',
        '<uses-permission android:name="android.permission.RECORD_AUDIO"/>'
        '\n    <uses-permission android:name="android.permission.INTERNET"/>',
        1
    )

if 'android:name=".ChatCoachActivity"' not in xml:
    xml = xml.replace(
        '<activity android:name=".MainActivity" android:exported="true">',
        '<activity android:name=".ChatCoachActivity" android:exported="false"/>'
        '\n        <activity android:name=".MainActivity" android:exported="true">',
        1
    )

if "android.permission.INTERNET" not in xml:
    sys.exit("Could not add INTERNET permission.")

if 'android:name=".ChatCoachActivity"' not in xml:
    sys.exit("Could not register ChatCoachActivity.")

manifest.write_text(xml, encoding="utf-8")

target = (
    root / "app" / "src" / "main" / "java"
    / "com" / "meraenglishai" / "app"
)

target.mkdir(parents=True, exist_ok=True)

shutil.copy2(coach, target / "ChatCoachActivity.java")
shutil.copy2(client, target / "AiCoachClient.java")

print("AI Coach integration completed.")
