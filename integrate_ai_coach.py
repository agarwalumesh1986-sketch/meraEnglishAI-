#!/usr/bin/env python3
from pathlib import Path
import shutil, sys

root = Path(".")
main = root / "MainActivity.java"
manifest = root / "AndroidManifest.xml"
coach = root / "android" / "ChatCoachActivity.java"
client = root / "android" / "AiCoachClient.java"

for f in (main, manifest, coach, client):
    if not f.exists():
        sys.exit(f"Required integration file missing: {f}")

src = main.read_text(encoding="utf-8")
marker = "card(hero);\n        LinearLayout stats=row();"
insert = """card(hero);
        LinearLayout aiCoach = column();
        aiCoach.addView(text("AI SPEAKING COACH",11,PURPLE,true));
        TextView aiTitle = text("Talk with your AI teacher",19,INK,true);
        aiTitle.setPadding(0,7,0,5); aiCoach.addView(aiTitle);
        aiCoach.addView(text("बातचीत करें, English सुधारें और जवाब सुनें।",14,MUTED,false));
        TextView aiOpen = button("Open AI Coach  →",PURPLE);
        LinearLayout.LayoutParams aiBp = lp(-1,-2); aiBp.topMargin=14; aiCoach.addView(aiOpen,aiBp);
        aiOpen.setOnClickListener(v -> startActivity(new Intent(this, ChatCoachActivity.class)));
        card(aiCoach);
        LinearLayout stats=row();"""
if "ChatCoachActivity.class" not in src:
    if marker not in src:
        sys.exit("MainActivity integration anchor did not match; no source was changed.")
    src = src.replace(marker, insert, 1)
    main.write_text(src, encoding="utf-8")

xml = manifest.read_text(encoding="utf-8")
if 'android.permission.INTERNET' not in xml:
    xml = xml.replace('<uses-permission android:name="android.permission.RECORD_AUDIO"/>',
                      '<uses-permission android:name="android.permission.RECORD_AUDIO"/>\n    <uses-permission android:name="android.permission.INTERNET"/>', 1)
if 'android:name=".ChatCoachActivity"' not in xml:
    xml = xml.replace('<activity android:name=".MainActivity" android:exported="true">',
                      '<activity android:name=".ChatCoachActivity" android:exported="false"/>\n        <activity android:name=".MainActivity" android:exported="true">', 1)
manifest.write_text(xml, encoding="utf-8")

target = root / "app" / "src" / "main" / "java" / "com" / "meraenglishai" / "app"
target.mkdir(parents=True, exist_ok=True)
shutil.copy(coach, target / "ChatCoachActivity.java")
shutil.copy(client, target / "AiCoachClient.java")
print("AI Coach integration prepared successfully.")
