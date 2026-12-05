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
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class PronunciationPracticeActivity extends Activity {
  private final String[] lines={
    "I would like a glass of water, please.",
    "My name is Umesh Agarwal.",
    "I practise English every day.",
    "Could you help me with this question?",
    "The weather is beautiful today.",
    "I am learning something new.",
    "Please speak a little more slowly.",
    "I want to become confident in English.",
    "Where is the nearest bus stop?",
    "Thank you for helping me today."
  };
  private final String[] hindi={
    "मुझे एक गिलास पानी चाहिए, कृपया।",
    "मेरा नाम उमेश अग्रवाल है।",
    "मैं हर दिन अंग्रेज़ी का अभ्यास करता हूँ।",
    "क्या आप इस सवाल में मेरी मदद कर सकते हैं?",
    "आज मौसम बहुत सुहावना है।",
    "मैं कुछ नया सीख रहा हूँ।",
    "कृपया थोड़ा और धीरे बोलिए।",
    "मैं अंग्रेज़ी में आत्मविश्वासी बनना चाहता हूँ।",
    "सबसे नज़दीकी बस स्टॉप कहाँ है?",
    "आज मेरी मदद करने के लिए धन्यवाद।"
  };
  private int index=0;
  private TextView target,translation,feedback,progress,spokenTitle,spokenText,matchTitle,matchText,missingText,extraText;
  private TextToSpeech tts;
  private final int purple=Color.rgb(91,83,235),dark=Color.rgb(28,31,59),muted=Color.rgb(112,117,145),pale=Color.rgb(239,238,255),bg=Color.rgb(246,247,255);
  private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
  private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);return t;}
  private TextView button(String s,int b,int f){TextView t=text(s,16,f,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(15),dp(15),dp(15),dp(15));t.setBackground(shape(b,16));t.setClickable(true);return t;}
  private LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(18),dp(18),dp(18),dp(18));c.setBackground(shape(Color.WHITE,20));return c;}
  private void gap(LinearLayout box,int h){Space s=new Space(this);box.addView(s,new LinearLayout.LayoutParams(1,dp(h)));}
  @Override public void onCreate(Bundle b){super.onCreate(b);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);
    LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(22),dp(18),dp(24));scroll.addView(root);
    root.addView(text("COACH MIA · SPEAKING LAB",12,purple,true));
    TextView heading=text("बोलने का अभ्यास",27,dark,true);heading.setPadding(0,dp(8),0,dp(5));root.addView(heading);
    root.addView(text("पहले वाक्य सुनें। फिर वही वाक्य बोलें। Mia आपको बताएगी कि कौन-से शब्द मिले।",15,muted,false));
    gap(root,16);

    LinearLayout lesson=card();
    lesson.addView(text("STEP 1 · सुनें और समझें",12,purple,true));gap(lesson,10);
    progress=text("वाक्य 1 / "+lines.length,13,muted,true);lesson.addView(progress);
    target=text(lines[index],24,dark,true);target.setPadding(0,dp(10),0,dp(8));lesson.addView(target);
    translation=text(hindi[index],17,muted,false);lesson.addView(translation);gap(lesson,14);
    TextView hear=button("🔊  वाक्य सुनें",pale,purple);lesson.addView(hear);
    hear.setOnClickListener(v->{if(tts!=null)tts.speak(lines[index],TextToSpeech.QUEUE_FLUSH,null,"practice_line");});
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);root.addView(lesson,cp);

    gap(root,14);
    LinearLayout speak=card();speak.addView(text("STEP 2 · अब आप बोलें",12,purple,true));gap(speak,7);
    speak.addView(text("माइक्रोफोन दबाएँ और ऊपर लिखा अंग्रेज़ी वाक्य बोलें।",15,dark,false));gap(speak,12);
    TextView mic=button("🎙  बोलना शुरू करें",purple,Color.WHITE);speak.addView(mic);
    mic.setOnClickListener(v->listen());
    root.addView(speak, new LinearLayout.LayoutParams(-1,-2));
    gap(root,14);

    LinearLayout result=card();result.addView(text("STEP 3 · आपका परिणाम",12,purple,true));gap(result,10);
    feedback=text("अभी आपने अभ्यास नहीं किया है। बोलने के बाद आपका परिणाम यहाँ दिखेगा।",15,muted,false);result.addView(feedback);
    gap(result,10);
    spokenTitle=text("आपने क्या कहा",14,dark,true);result.addView(spokenTitle);
    spokenText=text("—",15,muted,false);spokenText.setPadding(0,dp(5),0,dp(8));result.addView(spokenText);
    matchTitle=text("शब्दों का मिलान",14,dark,true);result.addView(matchTitle);
    matchText=text("—",15,muted,false);matchText.setPadding(0,dp(5),0,dp(8));result.addView(matchText);
    missingText=text("छूटे हुए शब्द: —",14,muted,false);result.addView(missingText);
    extraText=text("अलग से बोले गए शब्द: —",14,muted,false);result.addView(extraText);
    root.addView(result, new LinearLayout.LayoutParams(-1,-2));
    gap(root,14);
    TextView retry=button("↻  फिर से बोलें",pale,purple);root.addView(retry);retry.setOnClickListener(v->listen());
    gap(root,9);
    TextView next=button("अगला वाक्य  →",dark,Color.WHITE);root.addView(next);
    next.setOnClickListener(v->{index=(index+1)%lines.length;updateSentence();resetResult();});
    gap(root,14);
    root.addView(text("ध्यान दें: यह केवल बोले गए शब्दों का मिलान है। यह आपके उच्चारण या accent का सटीक स्कोर नहीं है। आवाज़ पहचानने की सुविधा फोन और इंटरनेट पर निर्भर करती है।",12,muted,false));
    tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS&&tts!=null){int l=tts.setLanguage(Locale.forLanguageTag("en-IN"));tts.setSpeechRate(0.82f);if(l==TextToSpeech.LANG_MISSING_DATA||l==TextToSpeech.LANG_NOT_SUPPORTED){runOnUiThread(()->Toast.makeText(this,"इस फोन में English (India) आवाज़ उपलब्ध नहीं है। कृपया Text-to-Speech सेटिंग में English (India) voice डाउनलोड करें।",Toast.LENGTH_LONG).show());}}});
    setContentView(scroll);
  }
  private void updateSentence(){progress.setText("वाक्य "+(index+1)+" / "+lines.length);target.setText(lines[index]);translation.setText(hindi[index]);}
  private void resetResult(){feedback.setText("नया वाक्य तैयार है। पहले सुनें, फिर बोलें।");spokenText.setText("—");matchText.setText("—");missingText.setText("छूटे हुए शब्द: —");extraText.setText("अलग से बोले गए शब्द: —");}
  private void listen(){
    if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},41);return;}
    try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.forLanguageTag("en-IN").toLanguageTag());i.putExtra(RecognizerIntent.EXTRA_PROMPT,"ऊपर दिया गया English sentence बोलें");startActivityForResult(i,42);}
    catch(Exception e){feedback.setText("इस फोन में आवाज़ पहचानने की सुविधा उपलब्ध नहीं है।");}
  }
  @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r==42){if(result==RESULT_OK&&data!=null){ArrayList<String>a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty()&&!a.get(0).trim().isEmpty())showComparison(a.get(0));else feedback.setText("आपकी आवाज़ समझ नहीं आई। कृपया फिर से कोशिश करें।");}else feedback.setText("बोलने की प्रक्रिया पूरी नहीं हुई। फिर से कोशिश करें।");}}
  private void showComparison(String spoken){
    String[] expected=normal(lines[index]).split(" "),actual=normal(spoken).split(" ");
    int matched=0;boolean[] used=new boolean[actual.length];StringBuilder missing=new StringBuilder();
    for(String word:expected){boolean found=false;for(int j=0;j<actual.length;j++){if(!used[j]&&word.equals(actual[j])){used[j]=true;found=true;matched++;break;}}if(!found){if(missing.length()>0)missing.append(", ");missing.append(word);}}
    int percent=expected.length==0?0:Math.round(matched*100f/expected.length);
    StringBuilder extra=new StringBuilder();for(int j=0;j<actual.length;j++)if(!used[j]){if(extra.length()>0)extra.append(", ");extra.append(actual[j]);}
    feedback.setText("आपके बोले हुए वाक्य में "+matched+" में से "+expected.length+" लक्ष्य शब्द मिले।");
    spokenText.setText(spoken);
    matchText.setText("लगभग "+percent+"% शब्द-मिलान ("+matched+"/"+expected.length+")");
    missingText.setText("छूटे हुए शब्द: "+(missing.length()>0?missing.toString():"कोई नहीं"));
    extraText.setText("अलग से बोले गए शब्द: "+(extra.length()>0?extra.toString():"कोई नहीं"));
  }
  private String normal(String s){return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]"," ").trim().replaceAll("\\s+"," ");}
  @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==41&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)listen();}
  @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
