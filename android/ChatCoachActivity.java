package com.meraenglishai.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

public class ChatCoachActivity extends Activity {
  private final int PURPLE=Color.rgb(91,95,239), INK=Color.rgb(30,34,62), MUTED=Color.rgb(112,117,145);
  private LinearLayout chatList;
  private EditText input, urlInput, codeInput;
  private TextView send;
  private JSONArray history=new JSONArray();
  private TextToSpeech tts;
  private String serverUrl="", appCode="";
  private boolean waiting=false;

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    serverUrl=getSharedPreferences("mera_ai",MODE_PRIVATE).getString("server_url","");
    appCode=getSharedPreferences("mera_ai",MODE_PRIVATE).getString("chat_app_code","");
    tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS)tts.setLanguage(Locale.US);});
    buildUi();
    addBubble("Hi! I'm your Mera English AI coach. Tell me something in English, or ask me to practice a conversation with you.",false);
  }
  private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
  private TextView label(String s,int size,int color,boolean bold){
    TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
    if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
  }
  private ImageView coachPortrait(){
    ImageView image=new ImageView(this);
    try(java.io.InputStream stream=getAssets().open("coach_mia_avatar.jpg")){image.setImageBitmap(BitmapFactory.decodeStream(stream));}
    catch(Exception ignored){image.setImageResource(android.R.drawable.ic_menu_camera);}
    image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setContentDescription("Coach Mia AI English teacher");
    image.setBackground(shape(Color.WHITE,24));image.setClipToOutline(true);return image;
  }
  private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  private void buildUi(){
    LinearLayout root=vertical();root.setBackgroundColor(Color.rgb(245,246,255));
    LinearLayout head=vertical();head.setPadding(18,16,18,12);
    head.addView(label("MERA ENGLISH AI",12,PURPLE,true));
    head.addView(label("AI Speaking Coach",23,INK,true));
    ImageView teacherPhoto=coachPortrait();LinearLayout.LayoutParams photoParams=new LinearLayout.LayoutParams(-1,dp(190));photoParams.topMargin=dp(12);head.addView(teacherPhoto,photoParams);
    head.addView(label("Meet Coach Mia · Your personal AI English teacher",13,PURPLE,true));
    head.addView(label("Practice • Get corrections • Build confidence",13,MUTED,false));
    Button live=new Button(this);live.setText("Start live speaking with Coach Mia");
    head.addView(live);live.setOnClickListener(v->startActivity(new Intent(this,LiveCoachActivity.class)));
    root.addView(head);
    LinearLayout config=new LinearLayout(this);config.setPadding(14,8,14,8);config.setGravity(Gravity.CENTER_VERTICAL);
    urlInput=new EditText(this);urlInput.setSingleLine(true);urlInput.setTextSize(12);
    urlInput.setHint("Your secure HTTPS backend URL");urlInput.setText(serverUrl);
    config.addView(urlInput,new LinearLayout.LayoutParams(0,-2,1));
    TextView save=label("Save",13,PURPLE,true);save.setPadding(12,12,12,12);config.addView(save);
    save.setOnClickListener(v->{
      String u=urlInput.getText().toString().trim().replaceAll("/+$","");
      if(!u.startsWith("https://")){toast("कृपया https:// वाला backend URL डालें।");return;}
      serverUrl=u;getSharedPreferences("mera_ai",MODE_PRIVATE).edit().putString("server_url",u).apply();
      toast("Backend URL सेव हो गया।");
    });
    root.addView(config);
    LinearLayout codeConfig=new LinearLayout(this);codeConfig.setPadding(14,0,14,8);codeConfig.setGravity(Gravity.CENTER_VERTICAL);
    codeInput=new EditText(this);codeInput.setSingleLine(true);codeInput.setTextSize(12);
    codeInput.setHint("App access code");codeInput.setText(appCode);
    codeConfig.addView(codeInput,new LinearLayout.LayoutParams(0,-2,1));
    TextView saveCode=label("Save code",13,PURPLE,true);saveCode.setPadding(12,12,12,12);codeConfig.addView(saveCode);
    saveCode.setOnClickListener(v->{String c=codeInput.getText().toString().trim();if(c.isEmpty()){toast("App access code डालें।");return;}appCode=c;getSharedPreferences("mera_ai",MODE_PRIVATE).edit().putString("chat_app_code",c).apply();toast("App access code सेव हो गया।");});
    root.addView(codeConfig);
    ScrollView scroll=new ScrollView(this);chatList=vertical();chatList.setPadding(14,12,14,12);
    scroll.addView(chatList);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout bottom=new LinearLayout(this);bottom.setPadding(12,10,12,12);bottom.setGravity(Gravity.CENTER_VERTICAL);bottom.setBackgroundColor(Color.WHITE);
    input=new EditText(this);input.setTextSize(15);input.setHint("Type in English…");input.setMinLines(1);input.setMaxLines(3);
    bottom.addView(input,new LinearLayout.LayoutParams(0,-2,1));
    TextView mic=label("🎙",20,PURPLE,true);mic.setPadding(12,12,12,12);bottom.addView(mic);mic.setOnClickListener(v->listen());
    send=label("Send",15,Color.WHITE,true);send.setGravity(Gravity.CENTER);send.setPadding(18,13,18,13);send.setBackground(shape(PURPLE,24));bottom.addView(send);
    send.setOnClickListener(v->sendMessage());root.addView(bottom);setContentView(root);
  }
  private void addBubble(String message,boolean user){
    LinearLayout line=new LinearLayout(this);line.setGravity(user?Gravity.RIGHT:Gravity.LEFT);
    TextView bubble=label(message,15,user?Color.WHITE:INK,false);bubble.setPadding(14,12,14,12);
    bubble.setBackground(shape(user?PURPLE:Color.WHITE,20));bubble.setMaxWidth(getResources().getDisplayMetrics().widthPixels-70);
    line.addView(bubble,new LinearLayout.LayoutParams(-2,-2));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;chatList.addView(line,p);
  }
  private void sendMessage(){
    if(waiting)return;String message=input.getText().toString().trim();if(message.isEmpty())return;
    if(serverUrl.isEmpty()){toast("पहले ऊपर HTTPS backend URL सेव करें।");return;}
    if(appCode.isEmpty()){toast("पहले App access code सेव करें।");return;}
    addBubble(message,true);input.setText("");waiting=true;send.setText("…");
    AiCoachClient.send(serverUrl,appCode,message,history,new AiCoachClient.Callback(){
      @Override public void onSuccess(String reply){runOnUiThread(()->{waiting=false;send.setText("Send");addBubble(reply,false);
        try{history.put(new JSONObject().put("role","user").put("content",message));history.put(new JSONObject().put("role","assistant").put("content",reply));}catch(Exception ignored){}
        if(tts!=null)tts.speak(reply,TextToSpeech.QUEUE_FLUSH,null,"coach_reply");});}
      @Override public void onError(String error){runOnUiThread(()->{waiting=false;send.setText("Send");addBubble("Connection issue: "+error,false);});}
    });
  }
  private void listen(){
    if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},31);return;}
    try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
      i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.US.toString());i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak in English");startActivityForResult(i,32);}
    catch(Exception e){toast("इस मोबाइल में speech recognition उपलब्ध नहीं है।");}
  }
  @Override protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);if(request==32&&result==RESULT_OK&&data!=null){ArrayList<String> results=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
      if(results!=null&&!results.isEmpty()){input.setText(results.get(0));input.setSelection(input.length());}}
  }
  @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==31&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)listen();}
  private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
  @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
