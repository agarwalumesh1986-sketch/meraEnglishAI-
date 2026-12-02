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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private final int PURPLE=Color.rgb(91,83,235), INK=Color.rgb(25,29,55),
        MUTED=Color.rgb(112,117,145), BG=Color.rgb(246,247,255),
        LAV=Color.rgb(235,236,255), GREEN=Color.rgb(28,145,100), RED=Color.rgb(198,72,75);
    private LinearLayout root, body;
    private TextToSpeech tts;
    private int index=0;
    private String heard="";
    private TextView feedback;
    private android.content.SharedPreferences prefs;
    private final String[] en={
        "Hello! How are you doing today?",
        "I would like to improve my English.",
        "Could you please speak a little slower?",
        "I am learning English every day.",
        "What do you like to do in your free time?",
        "It was a pleasure talking to you."
    };
    private final String[] hi={
        "नमस्ते! आज आप कैसे हैं?",
        "मैं अपनी अंग्रेज़ी बेहतर करना चाहता हूँ।",
        "क्या आप थोड़ा धीरे बोल सकते हैं?",
        "मैं हर दिन अंग्रेज़ी सीख रहा हूँ।",
        "आप खाली समय में क्या करना पसंद करते हैं?",
        "आपसे बात करके अच्छा लगा।"
    };

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("learning_progress",MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS)tts.setLanguage(Locale.US);});
        home();
    }
    private GradientDrawable shape(int color,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView txt(String s,int size,int color,boolean bold){
        TextView v=new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return v;
    }
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private void gap(LinearLayout l,int h){l.addView(new View(this),lp(1,h));}
    private TextView button(String s,int color,int fg){
        TextView v=txt(s,15,fg,true);v.setGravity(Gravity.CENTER);v.setPadding(15,15,15,15);
        v.setBackground(shape(color,18));v.setClickable(true);return v;
    }
    private void card(View v){
        v.setBackground(shape(Color.WHITE,22));v.setPadding(18,18,18,18);
        LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=13;body.addView(v,p);
    }
    private void screen(String title,String subtitle,int tab){
        root=col();root.setBackgroundColor(BG);
        LinearLayout header=col();header.setPadding(20,16,20,13);
        header.addView(txt("MERA ENGLISH AI  ·  SPEAKING COACH",10,PURPLE,true));
        TextView h=txt(title,25,INK,true);h.setPadding(0,7,0,3);header.addView(h);
        header.addView(txt(subtitle,14,MUTED,false));root.addView(header);
        ScrollView scroll=new ScrollView(this);body=col();body.setPadding(17,4,17,18);scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row();nav.setBackgroundColor(Color.WHITE);nav.setPadding(4,6,4,6);
        String[] names={"⌂ Home","◉ Practice","▤ Lessons","● Profile"};
        for(int i=0;i<4;i++){
            final int n=i;TextView item=txt(names[i],11,i==tab?PURPLE:MUTED,true);
            item.setGravity(Gravity.CENTER);nav.addView(item,new LinearLayout.LayoutParams(0,52,1));
            item.setOnClickListener(v->{if(n==0)home();else if(n==1)practice();else if(n==2)lessons();else profile();});
        }
        root.addView(nav);setContentView(root);
    }
    private void home(){
        screen("Your English,\nyour confidence.","रोज़ थोड़ी practice से बोलने का confidence बढ़ाएँ।",0);
        LinearLayout hero=col();hero.setPadding(20,20,20,20);
        GradientDrawable gradient=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(100,91,245),Color.rgb(52,54,160)});gradient.setCornerRadius(26);hero.setBackground(gradient);
        LinearLayout coach=row();
        TextView avatar=txt("👩🏻‍🏫",40,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(Color.WHITE,60));avatar.setPadding(9,8,9,8);coach.addView(avatar,lp(70,70));
        LinearLayout who=col();who.setPadding(13,0,0,0);who.addView(txt("YOUR AI SPEAKING COACH",10,Color.rgb(226,226,255),true));
        gap(who,5);who.addView(txt("Coach Mia",21,Color.WHITE,true));gap(who,3);
        who.addView(txt("Listen · Speak · Improve",12,Color.WHITE,false));coach.addView(who,new LinearLayout.LayoutParams(0,-2,1));hero.addView(coach);
        gap(hero,18);hero.addView(txt("Let’s practice real-life English.",22,Color.WHITE,true));gap(hero,7);
        hero.addView(txt("A friendly speaking session, one step at a time.",13,Color.rgb(238,238,255),false));gap(hero,16);
        TextView start=button("Start speaking practice  →",Color.WHITE,PURPLE);hero.addView(start);start.setOnClickListener(v->practice());card(hero);
        int words=prefs.getInt("words",0),xp=prefs.getInt("xp",0),sessions=prefs.getInt("sessions",0);
        LinearLayout progress=col();LinearLayout top=row();top.addView(txt("Your progress",18,INK,true));
        top.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));top.addView(txt(xp+" XP",14,PURPLE,true));progress.addView(top);
        gap(progress,13);progress.addView(txt("Words practiced",13,MUTED,false));gap(progress,8);
        View bar=new View(this);bar.setBackground(shape(LAV,9));progress.addView(bar,lp(-1,9));gap(progress,13);
        LinearLayout stats=row();stats.addView(stat(""+sessions,"Sessions"),new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(new View(this),lp(9,1));stats.addView(stat(""+words,"Words practiced"),new LinearLayout.LayoutParams(0,-2,1));
        progress.addView(stats);card(progress);
        LinearLayout ai=col();ai.setBackground(shape(LAV,22));ai.setPadding(18,18,18,18);
        ai.addView(txt("AI CONVERSATION",10,PURPLE,true));gap(ai,7);ai.addView(txt("Talk to your coach",19,INK,true));gap(ai,5);
        ai.addView(txt("Try a guided conversation and ask for help in English.",13,MUTED,false));gap(ai,13);
        TextView chat=button("Open AI conversation  →",PURPLE,Color.WHITE);ai.addView(chat);chat.setOnClickListener(v->openCoach());card(ai);
        LinearLayout tip=col();tip.addView(txt("TODAY’S TIP",10,PURPLE,true));gap(tip,6);
        tip.addView(txt("Speak slowly and clearly. Confidence grows with practice.",15,INK,true));card(tip);
    }
    private View stat(String value,String label){
        LinearLayout l=col();l.setBackground(shape(BG,16));l.setPadding(13,12,8,12);
        l.addView(txt(value,21,INK,true));gap(l,4);l.addView(txt(label,12,MUTED,false));return l;
    }
    private void practice(){
        screen("Speaking practice","Listen first, then speak aloud.",1);
        LinearLayout teacher=col();teacher.setBackground(shape(Color.rgb(39,42,78),23));teacher.setPadding(18,18,18,18);
        LinearLayout top=row();TextView face=txt("👩🏻‍🏫",34,Color.WHITE,true);top.addView(face,lp(52,52));
        LinearLayout who=col();who.setPadding(11,0,0,0);who.addView(txt("COACH MIA",10,Color.rgb(198,199,255),true));
        gap(who,4);who.addView(txt("Let me teach you this sentence.",15,Color.WHITE,true));
        top.addView(who,new LinearLayout.LayoutParams(0,-2,1));teacher.addView(top);gap(teacher,15);
        teacher.addView(txt("LESSON "+(index+1)+" / "+en.length,11,Color.rgb(198,199,255),true));gap(teacher,7);
        teacher.addView(txt(en[index],24,Color.WHITE,true));gap(teacher,8);teacher.addView(txt(hi[index],15,Color.rgb(220,221,239),false));gap(teacher,15);
        TextView listen=button("▶  Listen to Coach Mia",Color.WHITE,PURPLE);teacher.addView(listen);
        listen.setOnClickListener(v->{if(tts!=null)tts.speak(en[index],TextToSpeech.QUEUE_FLUSH,null,"phrase");});card(teacher);
        LinearLayout speak=col();speak.addView(txt("YOUR TURN",10,PURPLE,true));gap(speak,7);
        speak.addView(txt("Now you try",20,INK,true));gap(speak,5);
        speak.addView(txt("माइक दबाएँ और ऊपर दिया गया sentence बोलें।",14,MUTED,false));gap(speak,13);
        TextView mic=button("🎙  Tap to speak English",INK,Color.WHITE);speak.addView(mic);mic.setOnClickListener(v->listenSpeech());card(speak);
        LinearLayout result=col();result.addView(txt("YOUR SPEECH",10,PURPLE,true));gap(result,8);
        result.addView(txt(heard.isEmpty()?"आपके बोले हुए शब्द यहाँ दिखेंगे।":heard,16,INK,false));gap(result,8);
        feedback=txt(heard.isEmpty()?"पहले sentence सुनें, फिर अपनी आवाज़ रिकॉर्ड करें।":"",14,MUTED,false);result.addView(feedback);
        if(!heard.isEmpty()){gap(result,12);TextView retry=button("↻  Try this sentence again",LAV,PURPLE);result.addView(retry);retry.setOnClickListener(v->{heard="";practice();});}
        TextView next=button("Next sentence  →",PURPLE,Color.WHITE);LinearLayout.LayoutParams q=lp(-1,-2);q.topMargin=14;result.addView(next,q);
        next.setOnClickListener(v->{index=(index+1)%en.length;heard="";practice();});card(result);
        if(!heard.isEmpty())showFeedback();
    }
    private void showFeedback(){
        String target=normalize(en[index]),spoken=normalize(heard);
        if(spoken.isEmpty()){feedback.setText("आवाज़ के शब्द स्पष्ट नहीं मिले। फिर से बोलें।");feedback.setTextColor(RED);return;}
        String[] expected=target.split(" "),said=spoken.split(" ");Set<String> set=new HashSet<>();
        for(String word:said)set.add(word);int matched=0;for(String word:expected)if(set.contains(word))matched++;
        int pct=Math.min(100,Math.round(100f*matched/Math.max(1,expected.length)));
        if(pct>=85){feedback.setText("Great job! लगभग "+pct+"% शब्द sentence से match हुए। एक बार फिर बोलें।");feedback.setTextColor(GREEN);}
        else if(pct>=55){feedback.setText("अच्छी कोशिश! लगभग "+pct+"% शब्द match हुए। छूटे हुए शब्दों पर ध्यान दें।");feedback.setTextColor(PURPLE);}
        else{feedback.setText("कोई बात नहीं। धीरे बोलें, sentence फिर सुनें और दोबारा प्रयास करें। लगभग "+pct+"% शब्द match हुए।");feedback.setTextColor(RED);}
        prefs.edit().putInt("words",prefs.getInt("words",0)+said.length).putInt("xp",prefs.getInt("xp",0)+Math.max(2,pct/10)).putInt("sessions",prefs.getInt("sessions",0)+1).apply();
        // Text matching is only an estimate; it does not evaluate pronunciation acoustically.
    }
    private String normalize(String s){return s.toLowerCase(Locale.US).replaceAll("[^a-z0-9 ]"," ").replaceAll("\\s+"," ").trim();}
    private void listenSpeech(){
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},77);return;}
        try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.US.toString());i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak in English");
            startActivityForResult(i,88);
        }catch(Exception e){Toast.makeText(this,"इस फोन में Speech Recognition उपलब्ध नहीं है।",Toast.LENGTH_LONG).show();}
    }
    @Override protected void onActivityResult(int r,int result,Intent data){
        super.onActivityResult(r,result,data);if(r==88&&result==RESULT_OK&&data!=null){
            ArrayList<String>a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty()){heard=a.get(0);practice();}}
    }
    @Override public void onRequestPermissionsResult(int r,String[]s,int[]g){
        super.onRequestPermissionsResult(r,s,g);if(r==77&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)listenSpeech();
        else if(r==77)Toast.makeText(this,"Speaking practice के लिए microphone permission जरूरी है।",Toast.LENGTH_LONG).show();
    }
    private void lessons(){
        screen("Learning paths","अपनी level के अनुसार सीखें।",2);
        String[][] d={{"A1 · BEGINNER","Greetings & introductions","10 short lessons"},{"A2 · ELEMENTARY","Daily conversations","15 practical lessons"},{"B1 · INTERMEDIATE","Speak at work","12 guided lessons"},{"B2 · UPPER","Confident conversations","10 fluency lessons"}};
        for(String[]x:d){LinearLayout c=col();c.addView(txt(x[0],10,PURPLE,true));gap(c,7);c.addView(txt(x[1],18,INK,true));gap(c,5);c.addView(txt(x[2]+" · Listen + speak",13,MUTED,false));
            TextView b=button("Start learning  →",INK,Color.WHITE);LinearLayout.LayoutParams q=lp(-1,-2);q.topMargin=13;c.addView(b,q);b.setOnClickListener(v->{index=0;heard="";practice();});card(c);}
    }
    private void profile(){
        screen("Your profile","आपकी learning progress",3);LinearLayout c=col();c.addView(txt("Welcome, learner! 👋",20,INK,true));gap(c,7);
        c.addView(txt("रोज़ practice करें और अपनी progress देखें।",14,MUTED,false));card(c);
        card(stat(prefs.getInt("xp",0)+" XP","Total experience"));card(stat(""+prefs.getInt("words",0),"Words practiced"));
        card(stat(""+prefs.getInt("sessions",0),"Practice sessions"));
    }
    private void openCoach(){try{startActivity(new Intent(this,ChatCoachActivity.class));}
        catch(Exception e){Toast.makeText(this,"AI Coach अभी उपलब्ध नहीं है।",Toast.LENGTH_LONG).show();}}
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
