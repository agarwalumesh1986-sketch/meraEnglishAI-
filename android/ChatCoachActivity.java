package com.meraenglishai.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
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
import java.util.ArrayList;
import java.util.Locale;

public class ChatCoachActivity extends Activity {
  private final int PURPLE=Color.rgb(91,83,235), DARK=Color.rgb(28,31,59), MUTED=Color.rgb(112,117,145);
  private LinearLayout chatList, settingsPanel;
  private EditText input, urlInput, codeInput;
  private TextView send, settingsToggle, status;
  private ScrollView chatScroll;
  private JSONArray history=new JSONArray();
  private TextToSpeech tts;
  private String serverUrl="", appCode="";
  private boolean waiting=false, settingsOpen=false;

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    serverUrl=getSharedPreferences("mera_ai",MODE_PRIVATE).getString("backend_url","https://mera-english-ai-coach-api.onrender.com");
    appCode=getSharedPreferences("mera_ai",MODE_PRIVATE).getString("app_access_code","");
    tts=new TextToSpeech(this,s->{
      if(s==TextToSpeech.SUCCESS && tts!=null){
        int language=tts.setLanguage(Locale.forLanguageTag("en-IN"));
        // Do not silently fall back to a British voice; this app is designed
        // for Indian beginners and children. Let the learner know if the
        // device does not have an English (India) TTS voice installed.
        tts.setSpeechRate(0.78f);
        tts.setPitch(1.0f);
        if(language==TextToSpeech.LANG_MISSING_DATA||language==TextToSpeech.LANG_NOT_SUPPORTED) {
          runOnUiThread(()->Toast.makeText(this,
            "इस फोन में Indian English आवाज़ उपलब्ध नहीं है। कृपया Text-to-Speech में English (India) voice डाउनलोड करें।",
            Toast.LENGTH_LONG).show());
        }
      }
    });
    buildUi();
    addBubble("Hello! I'm Mia, your AI English teacher. Let's practice together. You can type or use the microphone.",false);
  }
  private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
  private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(2),1f);return t;}
  private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  private TextView button(String s,int bg,int fg){TextView t=text(s,14,fg,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(12),dp(14),dp(12));t.setBackground(shape(bg,15));t.setClickable(true);t.setFocusable(true);return t;}

  private View coachAvatar(){
    FrameLayout frame=new FrameLayout(this);
    GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(125,117,255),Color.rgb(69,62,180)});
    bg.setCornerRadius(dp(26));frame.setBackground(bg);
    ImageView image=new ImageView(this);
    try(java.io.InputStream stream=getAssets().open("coach_mia_avatar.jpg")){
      Bitmap bitmap=BitmapFactory.decodeStream(stream);
      if(bitmap!=null){image.setImageBitmap(bitmap);image.setScaleType(ImageView.ScaleType.CENTER_CROP);frame.addView(image,new FrameLayout.LayoutParams(-1,-1));}
      else addAvatarFallback(frame);
    }catch(Exception e){addAvatarFallback(frame);}
    return frame;
  }
  private void addAvatarFallback(FrameLayout frame){
    LinearLayout fallback=column();fallback.setGravity(Gravity.CENTER);
    TextView initials=text("M",40,Color.WHITE,true);initials.setGravity(Gravity.CENTER);
    TextView name=text("COACH MIA",10,Color.WHITE,true);name.setGravity(Gravity.CENTER);
    fallback.addView(initials);fallback.addView(name);
    frame.addView(fallback,new FrameLayout.LayoutParams(-1,-1));
  }

  private void buildUi(){
    LinearLayout root=column();root.setBackgroundColor(Color.rgb(246,247,255));
    LinearLayout header=row();header.setPadding(dp(18),dp(12),dp(18),dp(10));
    LinearLayout brand=column();brand.addView(text("MERA ENGLISH AI",11,PURPLE,true));brand.addView(text("Speaking Coach",23,DARK,true));
    header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
    // Customer-facing screen stays clean. Technical settings are available only
    // through a deliberate long-press on the header for device maintenance.
    settingsToggle=button("⚙ Technical settings",Color.WHITE,PURPLE);
    settingsToggle.setOnClickListener(v->toggleSettings());
    header.setOnLongClickListener(v->{toggleSettings();return true;});
    root.addView(header);

    LinearLayout teacher=row();teacher.setPadding(dp(16),dp(10),dp(16),dp(12));
    View avatar=coachAvatar();teacher.addView(avatar,new LinearLayout.LayoutParams(dp(72),dp(82)));
    LinearLayout bio=column();bio.setPadding(dp(13),0,0,0);
    bio.addView(text("YOUR PERSONAL AI TEACHER",10,PURPLE,true));
    bio.addView(text("Coach Mia",20,DARK,true));
    bio.addView(text("Listen · Speak · Improve",12,MUTED,false));
    teacher.addView(bio,new LinearLayout.LayoutParams(0,-2,1));root.addView(teacher);

    TextView liveTeacher=button("▶  Meet Coach Mia · Live Video",PURPLE,Color.WHITE);
    LinearLayout.LayoutParams liveParams=new LinearLayout.LayoutParams(-1,-2);liveParams.setMargins(dp(16),0,dp(16),dp(10));root.addView(liveTeacher,liveParams);
    liveTeacher.setOnClickListener(v->startActivity(new Intent(this,LiveCoachActivity.class)));

    settingsPanel=column();settingsPanel.setPadding(dp(16),dp(12),dp(16),dp(12));settingsPanel.setBackground(shape(Color.WHITE,18));
    settingsPanel.addView(text("CONNECT YOUR AI TEACHER",11,PURPLE,true));
    TextView hint=text("Paste your secure Render HTTPS URL and App Access Code here. These are saved only on this phone.",12,MUTED,false);hint.setPadding(0,dp(5),0,dp(7));settingsPanel.addView(hint);
    urlInput=new EditText(this);urlInput.setSingleLine(true);urlInput.setTextSize(14);urlInput.setHint("https://your-backend.onrender.com");urlInput.setText(serverUrl);settingsPanel.addView(urlInput);
    codeInput=new EditText(this);codeInput.setSingleLine(true);codeInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);codeInput.setTextSize(14);codeInput.setHint("App access code");codeInput.setText(appCode);settingsPanel.addView(codeInput);
    TextView save=button("Save connection settings",PURPLE,Color.WHITE);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(8);settingsPanel.addView(save,sp);
    save.setOnClickListener(v->saveSettings());
    LinearLayout.LayoutParams setp=new LinearLayout.LayoutParams(-1,-2);setp.setMargins(dp(16),0,dp(16),dp(8));root.addView(settingsPanel,setp);settingsPanel.setVisibility(View.GONE);

    LinearLayout chatHeader=row();chatHeader.setPadding(dp(18),dp(8),dp(18),dp(5));
    chatHeader.addView(text("YOUR CONVERSATION",10,PURPLE,true),new LinearLayout.LayoutParams(0,-2,1));
    status=text("● Ready",11,Color.rgb(28,145,100),true);chatHeader.addView(status);root.addView(chatHeader);

    chatScroll=new ScrollView(this);chatScroll.setFillViewport(true);chatList=column();chatList.setPadding(dp(14),dp(10),dp(14),dp(14));chatScroll.addView(chatList);
    root.addView(chatScroll,new LinearLayout.LayoutParams(-1,0,1));

    LinearLayout quick=row();quick.setPadding(dp(12),dp(6),dp(12),dp(6));
    String[] prompts={"Introduce me","Daily talk","Correct my English"};
    for(String p:prompts){TextView chip=button(p,Color.WHITE,PURPLE);chip.setTextSize(11);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp(3),0,dp(3),0);quick.addView(chip,cp);chip.setOnClickListener(v->{input.setText(p.equals("Introduce me")?"Help me introduce myself in English.":p.equals("Daily talk")?"Let's practice a daily conversation.":"Please correct my English.");input.setSelection(input.length());});}
    root.addView(quick);

    LinearLayout bottom=row();bottom.setPadding(dp(12),dp(8),dp(12),dp(10));bottom.setBackgroundColor(Color.WHITE);
    input=new EditText(this);input.setTextSize(15);input.setHint("Write or speak in English…");input.setMinLines(1);input.setMaxLines(3);
    bottom.addView(input,new LinearLayout.LayoutParams(0,-2,1));
    TextView mic=button("🎙",Color.rgb(239,238,255),PURPLE);LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(48),dp(48));mp.setMargins(dp(5),0,dp(7),0);bottom.addView(mic,mp);mic.setOnClickListener(v->listen());
    send=button("Send",PURPLE,Color.WHITE);bottom.addView(send,new LinearLayout.LayoutParams(dp(76),dp(48)));send.setOnClickListener(v->sendMessage());
    root.addView(bottom);setContentView(root);
  }
  private void toggleSettings(){settingsOpen=!settingsOpen;settingsPanel.setVisibility(settingsOpen?View.VISIBLE:View.GONE);settingsToggle.setText(settingsOpen?"✕ Close":"⚙ Settings");}
  private void saveSettings(){
    String u=urlInput.getText().toString().trim().replaceAll("/+$","");
    String c=codeInput.getText().toString().trim();
    if(!u.startsWith("https://")){toast("Backend URL https:// से शुरू होना चाहिए।");return;}
    if(c.isEmpty()){toast("App Access Code डालें।");return;}
    serverUrl=u;appCode=c;
    getSharedPreferences("mera_ai",MODE_PRIVATE).edit().putString("backend_url",u).putString("app_access_code",c).apply();
    toast("AI connection settings सेव हो गईं।");toggleSettings();
  }
  private void addBubble(String message,boolean user){
    LinearLayout line=row();line.setGravity(user?Gravity.RIGHT:Gravity.LEFT);
    TextView bubble=text(message,15,user?Color.WHITE:DARK,false);bubble.setPadding(dp(14),dp(11),dp(14),dp(11));bubble.setBackground(shape(user?PURPLE:Color.WHITE,18));bubble.setMaxWidth(getResources().getDisplayMetrics().widthPixels-dp(78));
    line.addView(bubble,new LinearLayout.LayoutParams(-2,-2));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(9);chatList.addView(line,p);
    chatScroll.post(()->chatScroll.fullScroll(View.FOCUS_DOWN));
  }
  private void sendMessage(){
    if(waiting)return;String message=input.getText().toString().trim();if(message.isEmpty())return;
    if(serverUrl.isEmpty()||appCode.isEmpty()){toast("पहले Settings खोलकर Backend URL और App Access Code सेव करें।");toggleSettings();return;}
    addBubble(message,true);input.setText("");waiting=true;send.setText("…");status.setText("● Mia is thinking");status.setTextColor(PURPLE);
    AiCoachClient.send(serverUrl,appCode,message,history,new AiCoachClient.Callback(){
      @Override public void onSuccess(String reply){runOnUiThread(()->{waiting=false;send.setText("Send");status.setText("● Ready");status.setTextColor(Color.rgb(28,145,100));addBubble(reply,false);
        try{history.put(new JSONObject().put("role","user").put("content",message));history.put(new JSONObject().put("role","assistant").put("content",reply));}catch(Exception ignored){}
        if(tts!=null)tts.speak(reply,TextToSpeech.QUEUE_FLUSH,null,"mia_reply");});}
      @Override public void onError(String e){runOnUiThread(()->{waiting=false;send.setText("Send");status.setText("● Connection issue");status.setTextColor(Color.rgb(190,65,70));addBubble("I couldn't connect just now. "+e,false);});}
    });
  }
  private void listen(){
    if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},31);return;}
    try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.forLanguageTag("en-IN").toLanguageTag());i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak in English");startActivityForResult(i,32);}
    catch(Exception e){toast("इस फोन में Speech Recognition उपलब्ध नहीं है।");}
  }
  @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if(r==32&&result==RESULT_OK&&data!=null){ArrayList<String>a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty()){input.setText(a.get(0));input.setSelection(input.length());}}}
  @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==31&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)listen();}
  private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
  @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
