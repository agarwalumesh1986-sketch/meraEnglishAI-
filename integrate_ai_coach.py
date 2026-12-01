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
import java.util.Locale;

public class MainActivity extends Activity {
    int purple=Color.rgb(91,83,235), ink=Color.rgb(27,31,58), muted=Color.rgb(112,117,145), bg=Color.rgb(247,247,255);
    LinearLayout root,body; TextToSpeech tts; int index=0; String heard="";
    String[] en={"Hello! How are you doing today?","I would like to improve my English.","Could you please speak a little slower?","I am learning English every day.","What do you like to do in your free time?"};
    String[] hi={"नमस्ते! आज आप कैसे हैं?","मैं अपनी अंग्रेज़ी बेहतर करना चाहता हूँ।","क्या आप थोड़ा धीरे बोल सकते हैं?","मैं हर दिन अंग्रेज़ी सीख रहा हूँ।","आप खाली समय में क्या करना पसंद करते हैं?"};
    public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(Color.WHITE);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS)tts.setLanguage(Locale.US);});home();}
    GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
    TextView t(String s,int z,int c,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(z);v.setTextColor(c);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    LinearLayout.LayoutParams p(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    void gap(LinearLayout l,int h){l.addView(new View(this),p(1,h));}
    TextView btn(String s,int c,int fg){TextView v=t(s,14,fg,true);v.setGravity(Gravity.CENTER);v.setPadding(16,13,16,13);v.setBackground(shape(c,18));return v;}
    void card(View v){v.setBackground(shape(Color.WHITE,22));v.setPadding(17,17,17,17);LinearLayout.LayoutParams q=p(-1,-2);q.bottomMargin=12;body.addView(v,q);}
    void screen(String title,String sub,int tab){
        root=col();root.setBackgroundColor(bg);LinearLayout h=col();h.setPadding(20,15,20,12);h.addView(t("MERA ENGLISH AI  ·  SPEAKING COACH",10,purple,true));TextView titleV=t(title,23,ink,true);titleV.setPadding(0,5,0,2);h.addView(titleV);h.addView(t(sub,13,muted,false));root.addView(h);
        ScrollView sc=new ScrollView(this);body=col();body.setPadding(18,4,18,18);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row();nav.setBackgroundColor(Color.WHITE);nav.setPadding(5,7,5,7);String[] names={"⌂ Home","◉ Practice","▤ Lessons","● Profile"};
        for(int i=0;i<4;i++){final int n=i;TextView item=t(names[i],11,i==tab?purple:muted,true);item.setGravity(Gravity.CENTER);nav.addView(item,new LinearLayout.LayoutParams(0,52,1));item.setOnClickListener(v->{if(n==0)home();else if(n==1)practice();else if(n==2)lessons();else profile();});}
        root.addView(nav);setContentView(root);
    }
    void home(){
        screen("Speak with confidence","आपका personal English learning साथी",0);
        LinearLayout hero=col();hero.setPadding(19,20,19,19);GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(93,84,239),Color.rgb(54,58,177)});g.setCornerRadius(25);hero.setBackground(g);
        hero.addView(t("YOUR PERSONAL ENGLISH COACH",10,Color.rgb(224,224,255),true));gap(hero,8);hero.addView(t("Let’s speak English.\nOne sentence at a time.",25,Color.WHITE,true));gap(hero,8);hero.addView(t("Listen, speak and build real confidence.",13,Color.WHITE,false));gap(hero,16);
        TextView start=btn("Start speaking  →",Color.WHITE,purple);hero.addView(start);start.setOnClickListener(v->practice());card(hero);
        LinearLayout prog=col();LinearLayout top=row();top.addView(t("Your learning journey",17,ink,true));top.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));top.addView(t("0 XP",13,purple,true));prog.addView(top);gap(prog,12);prog.addView(t("Daily goal  ·  0 / 10 minutes",12,muted,false));gap(prog,8);View bar=new View(this);bar.setBackground(shape(Color.rgb(235,235,250),8));prog.addView(bar,p(-1,8));gap(prog,12);
        LinearLayout stats=row();stats.addView(stat("0","Day streak"),new LinearLayout.LayoutParams(0,-2,1));stats.addView(new View(this),p(8,1));stats.addView(stat("0","Words spoken"),new LinearLayout.LayoutParams(0,-2,1));prog.addView(stats);card(prog);
        LinearLayout today=col();today.addView(t("TODAY’S PRACTICE",10,purple,true));gap(today,7);today.addView(t("Everyday conversation",18,ink,true));gap(today,5);today.addView(t("Learn a friendly greeting and answer naturally.",13,muted,false));gap(today,12);LinearLayout action=row();action.addView(t("5 min · Beginner",12,muted,false));action.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));TextView go=btn("Practice →",ink,Color.WHITE);action.addView(go);today.addView(action);go.setOnClickListener(v->practice());card(today);
        LinearLayout coach=col();coach.setBackground(shape(Color.rgb(237,238,255),21));coach.setPadding(17,17,17,17);coach.addView(t("AI CONVERSATION",10,purple,true));gap(coach,6);coach.addView(t("Talk about your day",17,ink,true));gap(coach,5);coach.addView(t("Start a guided conversation with your English coach.",13,muted,false));gap(coach,12);TextView chat=btn("Open AI Coach  →",purple,Color.WHITE);coach.addView(chat);chat.setOnClickListener(v->openCoach());card(coach);
    }
    View stat(String val,String label){LinearLayout l=col();l.setBackground(shape(bg,16));l.setPadding(13,12,8,12);l.addView(t(val,19,ink,true));gap(l,3);l.addView(t(label,11,muted,false));return l;}
    void practice(){
        screen("Speaking practice","Listen · Speak · Try again",1);LinearLayout prompt=col();prompt.addView(t("LESSON "+(index+1)+" OF "+en.length,10,purple,true));gap(prompt,8);prompt.addView(t("Say this out loud",17,ink,true));gap(prompt,8);prompt.addView(t(en[index],22,ink,true));gap(prompt,6);prompt.addView(t(hi[index],14,muted,false));gap(prompt,14);TextView listen=btn("▶ Listen to pronunciation",purple,Color.WHITE);prompt.addView(listen);listen.setOnClickListener(v->{if(tts!=null)tts.speak(en[index],TextToSpeech.QUEUE_FLUSH,null,"phrase");});card(prompt);
        LinearLayout speak=col();speak.addView(t("YOUR TURN",10,purple,true));gap(speak,7);speak.addView(t("Now you speak",17,ink,true));gap(speak,4);speak.addView(t("माइक्रोफोन दबाएँ और ऊपर वाला वाक्य बोलें।",13,muted,false));gap(speak,12);TextView mic=btn("● Tap to speak",ink,Color.WHITE);speak.addView(mic);mic.setOnClickListener(v->listenSpeech());card(speak);
        LinearLayout result=col();result.addView(t("YOUR SPEECH",10,purple,true));gap(result,8);result.addView(t(heard.isEmpty()?"आपकी पहचानी गई आवाज़ यहाँ दिखाई देगी।":heard,16,ink,false));gap(result,6);result.addView(t(heard.isEmpty()?"बोलने के बाद फोन द्वारा पहचाने गए शब्द यहाँ दिखेंगे।":"आपने speaking practice की। अब sentence सुनकर फिर से बोलें।",12,muted,false));TextView next=btn("Next sentence →",purple,Color.WHITE);LinearLayout.LayoutParams q=p(-1,-2);q.topMargin=13;result.addView(next,q);next.setOnClickListener(v->{index=(index+1)%en.length;heard="";practice();});card(result);
    }
    void listenSpeech(){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},77);return;}try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.US.toString());i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak in English");startActivityForResult(i,88);}catch(Exception e){Toast.makeText(this,"इस फोन में Speech Recognition उपलब्ध नहीं है।",Toast.LENGTH_LONG).show();}}
    protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r==88&&result==RESULT_OK&&data!=null){ArrayList<String>a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty())heard=a.get(0);practice();}}
    public void onRequestPermissionsResult(int r,String[]s,int[]g){super.onRequestPermissionsResult(r,s,g);if(r==77&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)listenSpeech();else if(r==77)Toast.makeText(this,"Microphone permission speaking practice के लिए जरूरी है।",Toast.LENGTH_LONG).show();}
    void lessons(){screen("Learning paths","अपनी level के अनुसार सीखें",2);String[][]d={{"A1 · BEGINNER","Greetings & introductions","10 short lessons"},{"A2 · ELEMENTARY","Daily conversations","15 practical lessons"},{"B1 · INTERMEDIATE","Speak at work","12 guided lessons"},{"B2 · UPPER","Confident conversations","10 fluency lessons"}};for(String[]x:d){LinearLayout c=col();c.addView(t(x[0],10,purple,true));gap(c,7);c.addView(t(x[1],17,ink,true));gap(c,5);c.addView(t(x[2]+" · Listen + speak",13,muted,false));TextView b=btn("Start lesson →",ink,Color.WHITE);LinearLayout.LayoutParams q=p(-1,-2);q.topMargin=13;c.addView(b,q);b.setOnClickListener(v->practice());card(c);}}
    void profile(){screen("Your profile","आपकी learning progress",3);LinearLayout c=col();c.addView(t("Welcome, learner! 👋",19,ink,true));gap(c,6);c.addView(t("रोज़ थोड़ी practice आपकी fluency बढ़ाने में मदद करेगी।",13,muted,false));card(c);card(stat("0 XP","Total experience"));card(stat("0","Speaking minutes"));}
    void openCoach(){try{Class<?>c=Class.forName("com.meraenglishai.app.ChatCoachActivity");startActivity(new Intent(this,c));}catch(Exception e){Toast.makeText(this,"AI Coach setup अभी पूरा नहीं है।",Toast.LENGTH_LONG).show();}}
    protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
