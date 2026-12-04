package com.meraenglishai.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;

public class GrammarCheckerActivity extends Activity {
  private EditText sentence;
  private TextView result, check;
  private String serverUrl="", appCode="";
  private boolean waiting=false;
  private int purple=Color.rgb(91,83,235), dark=Color.rgb(28,31,59), muted=Color.rgb(112,117,145);
  private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
  private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);return t;}
  private TextView button(String s,int bg,int fg){TextView t=text(s,15,fg,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(15),dp(14),dp(15),dp(14));t.setBackground(shape(bg,15));t.setClickable(true);return t;}
  @Override public void onCreate(Bundle b){super.onCreate(b);
    serverUrl=getSharedPreferences("mera_ai",MODE_PRIVATE).getString("backend_url","https://mera-english-ai-coach-api.onrender.com");
    appCode=getSharedPreferences("mera_ai",MODE_PRIVATE).getString("app_access_code","");
    LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(18),dp(18),dp(18));root.setBackgroundColor(Color.rgb(246,247,255));
    root.addView(text("COACH MIA · AI TOOL",11,purple,true));
    TextView title=text("AI Grammar Checker",26,dark,true);title.setPadding(0,dp(7),0,dp(5));root.addView(title);
    root.addView(text("अपना English वाक्य लिखें। Mia उसे सुधारकर आसान हिंदी में grammar rule समझाएगी।",14,muted,false));
    sentence=new EditText(this);sentence.setGravity(Gravity.TOP|Gravity.START);sentence.setMinLines(4);sentence.setMaxLines(7);sentence.setTextSize(16);sentence.setHint("Example: He go to office every day.");sentence.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES|InputType.TYPE_TEXT_FLAG_MULTI_LINE);sentence.setPadding(dp(14),dp(13),dp(14),dp(13));sentence.setBackground(shape(Color.WHITE,16));
    LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.topMargin=dp(18);root.addView(sentence,ep);
    check=button("Check my sentence  →",purple,Color.WHITE);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(12);root.addView(check,cp);
    result=text("आपका grammar review यहाँ दिखाई देगा।",15,dark,false);result.setPadding(dp(15),dp(15),dp(15),dp(15));result.setBackground(shape(Color.WHITE,16));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.topMargin=dp(15);root.addView(result,rp);
    TextView note=text("ध्यान दें: AI का सुझाव सहायक हो सकता है; महत्वपूर्ण लेखन में स्वयं भी जाँच करें।",12,muted,false);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.topMargin=dp(12);root.addView(note,np);
    check.setOnClickListener(v->runCheck());setContentView(root);
  }
  private void runCheck(){
    String value=sentence.getText().toString().trim();
    if(value.isEmpty()){sentence.setError("पहले English sentence लिखें।");return;}
    if(value.length()>1200){sentence.setError("अधिकतम 1,200 अक्षर लिखें।");return;}
    if(appCode.isEmpty()){result.setText("पहले AI Conversation खोलें → Settings में Backend URL और App Access Code सेव करें।");return;}
    if(waiting)return;waiting=true;check.setText("Checking…");result.setText("Coach Mia आपका वाक्य जाँच रही हैं…");
    AiCoachClient.checkGrammar(serverUrl,appCode,value,new AiCoachClient.Callback(){
      @Override public void onSuccess(String reply){runOnUiThread(()->{waiting=false;check.setText("Check my sentence  →");result.setText(reply);});}
      @Override public void onError(String error){runOnUiThread(()->{waiting=false;check.setText("Try again  →");result.setText("जाँच पूरी नहीं हो सकी।\n"+error);});}
    });
  }
}
