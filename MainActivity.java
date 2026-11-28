package com.meraenglishai.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int PURPLE = Color.rgb(91,95,239), INK = Color.rgb(30,34,62), MUTED = Color.rgb(112,117,145);
    private LinearLayout root, content;
    private TextToSpeech tts;
    private String recognized = "";
    private int lessonIndex = 0;
    private final String[] phrases = {
        "Hello! How are you doing today?",
        "I would like to improve my English.",
        "Could you please speak a little slower?",
        "I am learning English every day.",
        "What do you like to do in your free time?"
    };
    private final String[] translations = {
        "नमस्ते! आज आप कैसे हैं?",
        "मैं अपनी अंग्रेज़ी बेहतर करना चाहता हूँ।",
        "क्या आप थोड़ा धीरे बोल सकते हैं?",
        "मैं हर दिन अंग्रेज़ी सीख रहा हूँ।",
        "आप खाली समय में क्या करना पसंद करते हैं?"
    };

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(245,246,255));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        tts = new TextToSpeech(this, status -> { if(status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US); });
        showHome();
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void pad(View v,int a) { v.setPadding(a,a,a,a); }
    private LinearLayout.LayoutParams lp(int w,int h) { return new LinearLayout.LayoutParams(w,h); }
    private TextView button(String label, int color) {
        TextView b=text(label,15,Color.WHITE,true); b.setGravity(Gravity.CENTER); b.setPadding(18,15,18,15); b.setBackground(bg(color,28)); return b;
    }
    private void setup(String title, String subtitle) {
        root=column(); root.setBackgroundColor(Color.rgb(245,246,255));
        ScrollView scroll=new ScrollView(this); content=column(); content.setPadding(22,22,22,24);
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout header=column(); header.setPadding(22,18,22,16);
        header.addView(text("MERA ENGLISH AI",12,PURPLE,true));
        TextView h=text(title,26,INK,true); h.setPadding(0,5,0,3); header.addView(h);
        header.addView(text(subtitle,14,MUTED,false));
        root.addView(header);
        LinearLayout nav=row(); nav.setBackgroundColor(Color.WHITE); nav.setPadding(8,10,8,10);
        String[] tabs={"🏠 Home","🎙 Practice","📚 Lessons","👤 Profile"};
        for(int i=0;i<tabs.length;i++){
            final int n=i; TextView item=text(tabs[i],11,i==0?PURPLE:MUTED,true); item.setGravity(Gravity.CENTER);
            nav.addView(item,new LinearLayout.LayoutParams(0,52,1)); item.setOnClickListener(v->{if(n==0)showHome();else if(n==1)showPractice();else if(n==2)showLessons();else showProfile();});
        }
        root.addView(nav); setContentView(root);
    }
    private void card(View v) {
        v.setBackground(bg(Color.WHITE,24)); v.setPadding(18,18,18,18);
        LinearLayout.LayoutParams p=lp(-1,-2); p.bottomMargin=14; content.addView(v,p);
    }
    private void showHome() {
        setup("Speak English with confidence","आपका personal English learning साथी");
        LinearLayout hero=column(); hero.setBackground(bg(PURPLE,26)); hero.setPadding(20,22,20,20);
        hero.addView(text("YOUR DAILY SPEAKING GOAL",11,Color.rgb(224,225,255),true));
        TextView big=text("10 minutes",28,Color.WHITE,true); big.setPadding(0,8,0,4); hero.addView(big);
        hero.addView(text("छोटी practice, बड़ा improvement.",14,Color.WHITE,false));
        TextView start=button("Start speaking  →",Color.WHITE); start.setTextColor(PURPLE); start.setPadding(18,14,18,14);
        LinearLayout.LayoutParams bp=lp(-1,-2); bp.topMargin=18; hero.addView(start,bp); start.setOnClickListener(v->showPractice()); card(hero);
        LinearLayout stats=row();
        stats.addView(stat("🔥 1","Day streak"),new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(stat("⭐ 0","XP earned"),new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(stat("🎯 0%","Weekly goal"),new LinearLayout.LayoutParams(0,-2,1)); card(stats);
        LinearLayout lesson=column(); lesson.addView(text("TODAY'S LESSON",11,PURPLE,true));
        lesson.addView(text("Everyday Conversation",19,INK,true)); TextView desc=text("Useful phrases for real-life situations.",14,MUTED,false); desc.setPadding(0,6,0,14); lesson.addView(desc);
        TextView go=button("Continue lesson",INK); lesson.addView(go); go.setOnClickListener(v->showLessons()); card(lesson);
        LinearLayout premium=column(); premium.addView(text("Unlock your speaking potential",18,INK,true)); premium.addView(text("Personalized AI feedback and unlimited practice — coming soon.",13,MUTED,false)); card(premium);
    }
    private View stat(String value,String label) {
        LinearLayout l=column(); l.setBackground(bg(Color.WHITE,20)); l.setPadding(12,16,8,16);
        l.addView(text(value,17,INK,true)); l.addView(text(label,11,MUTED,false)); return l;
    }
    private void showPractice() {
        setup("Speaking practice","बोलिए, सुनिए और confidence बढ़ाइए");
        LinearLayout prompt=column(); prompt.addView(text("SAY THIS OUT LOUD",11,PURPLE,true));
        TextView phrase=text(phrases[lessonIndex%phrases.length],23,INK,true); phrase.setPadding(0,12,0,8); prompt.addView(phrase);
        prompt.addView(text(translations[lessonIndex%translations.length],15,MUTED,false));
        TextView listen=button("🔊  Listen to pronunciation",PURPLE); LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=18;prompt.addView(listen,p); listen.setOnClickListener(v->{if(tts!=null)tts.speak(phrases[lessonIndex%phrases.length],TextToSpeech.QUEUE_FLUSH,null,"phrase");}); card(prompt);
        LinearLayout speaking=column(); speaking.addView(text("YOUR TURN",11,PURPLE,true)); speaking.addView(text("माइक्रोफोन दबाकर वाक्य बोलें।",16,INK,true));
        TextView mic=button("🎙  Start speaking",INK); LinearLayout.LayoutParams mp=lp(-1,-2);mp.topMargin=14;speaking.addView(mic,mp);
        mic.setOnClickListener(v->startListening()); card(speaking);
        LinearLayout result=column(); result.addView(text("YOUR SPEECH",11,PURPLE,true));
        TextView answer=text(recognized.isEmpty()?"आपकी बोली हुई English यहाँ दिखाई देगी।":recognized,16,INK,false); answer.setPadding(0,10,0,8); result.addView(answer);
        result.addView(text("Tip: पहले धीरे और साफ़ बोलने की कोशिश करें।",13,MUTED,false));
        TextView next=button("Next sentence  →",PURPLE); LinearLayout.LayoutParams np=lp(-1,-2);np.topMargin=12;result.addView(next,np);
        next.setOnClickListener(v->{lessonIndex++;recognized="";showPractice();}); card(result);
    }
    private void startListening() {
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},77); return;
        }
        try {
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.US.toString());
            i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak in English");
            startActivityForResult(i,88);
        } catch(Exception e) { Toast.makeText(this,"इस मोबाइल में Speech Recognition उपलब्ध नहीं है।",Toast.LENGTH_LONG).show(); }
    }
    @Override protected void onActivityResult(int req,int res,Intent data) {
        super.onActivityResult(req,res,data);
        if(req==88 && res==RESULT_OK && data!=null) {
            ArrayList<String> list=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if(list!=null&&!list.isEmpty()) recognized=list.get(0);
            showPractice();
        }
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g) {
        super.onRequestPermissionsResult(r,p,g); if(r==77&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)startListening();
        else if(r==77)Toast.makeText(this,"Speaking practice के लिए microphone permission जरूरी है।",Toast.LENGTH_LONG).show();
    }
    private void showLessons() {
        setup("Learning paths","अपनी level के अनुसार सीखें");
        String[][] data={{"Beginner","Greetings & introductions","10 lessons"},{"Elementary","Daily conversations","15 lessons"},{"Intermediate","Speak at work","12 lessons"},{"Advanced","Fluent conversations","10 lessons"}};
        for(String[] d:data){LinearLayout c=column();c.addView(text(d[0].toUpperCase(),11,PURPLE,true));TextView title=text(d[1],19,INK,true);title.setPadding(0,6,0,5);c.addView(title);c.addView(text(d[2]+"  •  Speaking + listening",13,MUTED,false));TextView b=button("Start learning  →",INK);LinearLayout.LayoutParams bp=lp(-1,-2);bp.topMargin=14;c.addView(b,bp);b.setOnClickListener(v->showPractice());card(c);}
    }
    private void showProfile() {
        setup("Your learning profile","आपकी progress एक जगह");
        LinearLayout c=column();c.addView(text("👋  Welcome learner!",20,INK,true));c.addView(text("Daily practice करते रहें और अपनी fluency बढ़ाएँ।",14,MUTED,false));card(c);
        card(stat("0 XP","Total experience"));card(stat("1 day","Current streak"));
        LinearLayout premium=column();premium.addView(text("Mera English AI Premium",19,INK,true));premium.addView(text("Unlimited AI conversation, detailed feedback और personalized learning plan.",14,MUTED,false));TextView b=button("Premium plans — coming soon",PURPLE);LinearLayout.LayoutParams bp=lp(-1,-2);bp.topMargin=14;premium.addView(b,bp);card(premium);
    }
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
