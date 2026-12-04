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
  private final String[] lines={"I would like a glass of water, please.","I practise English every day.","Could you help me with this question?","The weather is beautiful today.","I am learning something new."};
  private int index=0;
  private TextView target,feedback,listenButton;
  private TextToSpeech tts;
  private final int purple=Color.rgb(91,83,235),dark=Color.rgb(28,31,59),muted=Color.rgb(112,117,145);
  private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
  private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);return t;}
  private TextView button(String s,int bg,int fg){TextView t=text(s,15,fg,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(15),dp(14),dp(15),dp(14));t.setBackground(shape(bg,15));t.setClickable(true);return t;}
  @Override public void onCreate(Bundle b){super.onCreate(b);
    LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(20),dp(18),dp(18));root.setBackgroundColor(Color.rgb(246,247,255));
    root.addView(text("COACH MIA · SPEAKING LAB",11,purple,true));
    TextView heading=text("Pronunciation Practice",25,dark,true);heading.setPadding(0,dp(8),0,dp(8));root.addView(heading);
    root.addView(text("वाक्य सुनें, फिर माइक्रोफोन से बोलें। ऐप आपके बोले हुए शब्दों को पहचानकर लक्ष्य वाक्य से अनुमानित मिलान दिखाएगा।",14,muted,false));
    LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(17),dp(18),dp(17),dp(18));card.setBackground(shape(Color.WHITE,20));
    LinearLayout.LayoutParams cardp=new LinearLayout.LayoutParams(-1,-2);cardp.topMargin=dp(18);root.addView(card,cardp);
    card.addView(text("READ THIS SENTENCE",10,purple,true));
    target=text(lines[index],22,dark,true);target.setPadding(0,dp(12),0,dp(12));card.addView(target);
    TextView hear=button("🔊  Listen to sentence",Color.rgb(239,238,255),purple);card.addView(hear);
    listenButton=button("🎙  Speak now",purple,Color.WHITE);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);card.addView(listenButton,lp);
    feedback=text("आपकी आवाज़ पहचानने के बाद यहाँ Feedback आएगा।",15,dark,false);feedback.setPadding(dp(15),dp(15),dp(15),dp(15));feedback.setBackground(shape(Color.WHITE,16));LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=dp(15);root.addView(feedback,fp);
    TextView next=button("Next sentence  →",dark,Color.WHITE);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.topMargin=dp(13);root.addView(next,np);
    TextView note=text("नोट: यह Speech-to-Text के आधार पर अनुमानित शब्द-मिलान है। यह phoneme-level उच्चारण जाँच या प्रमाणित pronunciation score नहीं है। पहचान की गुणवत्ता फोन और इंटरनेट पर निर्भर करती है।",12,muted,false);LinearLayout.LayoutParams nt=new LinearLayout.LayoutParams(-1,-2);nt.topMargin=dp(14);root.addView(note,nt);
    tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS&&tts!=null){int l=tts.setLanguage(Locale.forLanguageTag("en-IN"));if(l==TextToSpeech.LANG_MISSING_DATA||l==TextToSpeech.LANG_NOT_SUPPORTED)tts.setLanguage(Locale.UK);tts.setSpeechRate(0.82f);}});
    hear.setOnClickListener(v->{if(tts!=null)tts.speak(lines[index],TextToSpeech.QUEUE_FLUSH,null,"practice_line");});
    listenButton.setOnClickListener(v->listen());
    next.setOnClickListener(v->{index=(index+1)%lines.length;target.setText(lines[index]);feedback.setText("अब नया वाक्य बोलकर अभ्यास करें।");});
    setContentView(root);
  }
  private void listen(){
    if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},41);return;}
    try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.forLanguageTag("en-IN").toLanguageTag());i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Read the sentence aloud");startActivityForResult(i,42);}
    catch(Exception e){feedback.setText("इस फोन में Speech Recognition उपलब्ध नहीं है।");}
  }
  @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r==42){if(result==RESULT_OK&&data!=null){ArrayList<String>a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty())showComparison(a.get(0));else feedback.setText("आवाज़ पहचान नहीं हुई। कृपया दोबारा बोलें।");}else feedback.setText("Speech recognition रद्द हुआ या उपलब्ध नहीं है।");}}
  private void showComparison(String spoken){
    String[] expected=normal(lines[index]).split(" "),actual=normal(spoken).split(" ");
    int matched=0;boolean[] used=new boolean[actual.length];StringBuilder missing=new StringBuilder();
    for(String word:expected){boolean found=false;for(int j=0;j<actual.length;j++){if(!used[j]&&word.equals(actual[j])){used[j]=true;found=true;matched++;break;}}if(!found){if(missing.length()>0)missing.append(", ");missing.append(word);}}
    int percent=expected.length==0?0:Math.round(matched*100f/expected.length);
    StringBuilder extra=new StringBuilder();for(int j=0;j<actual.length;j++)if(!used[j]){if(extra.length()>0)extra.append(", ");extra.append(actual[j]);}
    feedback.setText("आपने कहा:\n"+spoken+"\n\nशब्द-मिलान: लगभग "+percent+"% ("+matched+"/"+expected.length+")\n"+(missing.length()>0?"छूटे शब्द: "+missing+"\n":"कोई लक्ष्य शब्द छूटा नहीं।\n")+(extra.length()>0?"अतिरिक्त/अलग शब्द: "+extra:"") );
  }
  private String normal(String s){return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]"," ").trim().replaceAll("\\s+"," ");}
  @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==41&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)listen();}
  @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
