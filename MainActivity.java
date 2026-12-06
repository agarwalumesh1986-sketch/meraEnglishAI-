package com.meraenglishai.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.content.ContentValues;
import android.provider.MediaStore;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;
import android.text.InputType;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.auth.PhoneAuthCredential;
import java.util.concurrent.TimeUnit;

import java.util.ArrayList;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.io.InputStream;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private final int PURPLE = Color.rgb(91, 83, 235);
    private final int DARK = Color.rgb(25, 29, 55);
    private final int MUTED = Color.rgb(112, 117, 145);
    private final int BACKGROUND = Color.rgb(246, 247, 255);
    private final int PALE = Color.rgb(235, 236, 255);
    private final int GREEN = Color.rgb(28, 145, 100);
    private final int RED = Color.rgb(198, 72, 75);

    private LinearLayout root, body;
    private TextToSpeech tts;
    private android.content.SharedPreferences prefs;
    private int sentenceIndex = 0;
    private String heard = "";
    private int lastScore = -1;
    private TextView feedbackView;
    private boolean ttsReady = false;
    private CountDownTimer mockTimer;
    private FirebaseAuth firebaseAuth;
    private String phoneVerificationId = "";
    private PhoneAuthProvider.ForceResendingToken phoneResendToken;
    private EditText phoneNumberField, otpField;
    private TextView phoneLoginStatus;

    private static final String[] questionsForReview = {
        "Choose the correct sentence.","What is the synonym of 'rapid'?","Choose the correct article.",
        "Choose the antonym of 'ancient'.","Choose the correctly spelt word.","Find the next number.",
        "If CAT is coded as DBU, how is DOG coded?","Choose the odd one out.","Who is shortest?",
        "Find the next letter.","What is 20% of 250?","Simplify the ratio 12:18.",
        "The average of 10, 20 and 30 is:","A book costs ₹80. Find price after 10% discount.",
        "If 5 pens cost ₹50, find cost of 8 pens.","Largest planet?","How many houses in Parliament?",
        "Capital of Uttar Pradesh?","Which gas do plants absorb?","When did Constitution come into effect?",
        "Plural of child?","Which number is different?","Distance at 60 km/h for 3 hours?",
        "National animal of India?","They ___ playing cricket."
    };
    private static final String[] answerForReview = {
        "She goes to school.","Quick","an","Modern","receive","32","EPH","9","C","I","50","2:3",
        "20","₹72","₹80","Jupiter","Two","Lucknow","Carbon dioxide","26 January 1950",
        "Children","48","180 km","Bengal tiger","are"
    };
    private static final String[] explanationsForReview = {
        "He/She/It के साथ verb में s/es लगता है.","Rapid का synonym quick है.",
        "Honest में h silent है; इसलिए an honest man.","Ancient का opposite modern है.",
        "सही spelling receive है.","हर बार संख्या दोगुनी होती है.","हर अक्षर एक आगे: EPH.",
        "9 prime नहीं है.","A > B > C, इसलिए C सबसे छोटा.","एक अक्षर छोड़कर I आता है.",
        "250 का 20% = 50.","12:18 को 6 से भाग दें: 2:3.",
        "औसत = कुल योग ÷ संख्या = 20.","10% discount के बाद ₹72.",
        "एक पेन ₹10; आठ पेन ₹80.","Jupiter सबसे बड़ा ग्रह है.",
        "लोकसभा और राज्यसभा दो सदन हैं.","लखनऊ उत्तर प्रदेश की राजधानी है.",
        "पौधे photosynthesis में CO₂ लेते हैं.","26 जनवरी 1950 को संविधान लागू हुआ.",
        "Child का plural Children है.","48 पूर्ण वर्ग नहीं है.","60 × 3 = 180 km.",
        "बंगाल टाइगर भारत का राष्ट्रीय पशु है.","They के साथ are आता है."
    };

    private final String[] english = {
            "Hello! How are you doing today?",
            "I would like to improve my English.",
            "Could you please speak a little slower?",
            "I am learning English every day.",
            "What do you like to do in your free time?",
            "It was a pleasure talking to you.",
            "I work as an accountant in a small company.",
            "Could you help me find the nearest bus stop?",
            "Could you send me the report by email?",
            "I have a meeting with my manager at ten.",
            "Let me explain the problem to the team.",
            "I will finish this task before the deadline.",
            "I appreciate your feedback and will consider your suggestions.",
            "Could you clarify the main objective of this project?",
            "Although the task was challenging, we completed it successfully.",
            "I am confident that consistent practice will improve my fluency.",
            "My name is Riya.",
            "I like apples.",
            "This is my red ball.",
            "I go to school every day.",
            "I have two best friends.",
            "The sun is bright today.",
            "I can count from one to ten.",
            "Thank you for helping me."
,
            "Could you tell me where the station is?",
            "I usually have breakfast at seven.",
            "I am going to visit my friend tomorrow.",
            "Would you like a cup of tea?",
            "I did not understand the last question.",
            "Please remind me to call the doctor.",
            "We should leave early to avoid traffic.",
            "How long does it take to reach the market?",
            "I have already finished my homework.",
            "She has been working here for two years.",
            "I prefer tea, but my brother likes coffee.",
            "If it rains, we will stay at home.",
            "Could you show me how to use this app?",
            "I need to return this book to the library.",
            "The shop is closed because today is a holiday.",
            "I am looking for a comfortable pair of shoes.",
            "We met our neighbours at the park.",
            "Please speak clearly so everyone can understand.",
            "I will send you the details this evening.",
            "What would you recommend for a beginner?",
            "I prepare monthly reports and check every entry carefully.",
            "I would like to discuss the project timeline.",
            "Could you share the updated sales figures?",
            "We need to resolve this issue before the meeting.",
            "I am responsible for maintaining the accounts.",
            "Please attach the invoice to your email.",
            "The payment has not been received yet.",
            "Let us compare the two options before deciding.",
            "I will coordinate with the team and update you.",
            "We should focus on the most urgent tasks first.",
            "The customer requested a detailed explanation.",
            "I can complete the reconciliation by Friday.",
            "There seems to be a mistake in this calculation.",
            "Could we reschedule the meeting for tomorrow?",
            "I agree with your suggestion, but I have one concern.",
            "We achieved our target despite the delay.",
            "Please keep a copy of all supporting documents.",
            "I need some clarification about the new policy.",
            "The report highlights the main financial trends.",
            "Thank you for your patience and cooperation.",
            "From my perspective, clear communication prevents misunderstandings.",
            "I would appreciate it if you could review the proposal.",
            "Although the deadline was tight, the team delivered quality work.",
            "We should evaluate the long-term impact before taking action.",
            "The figures indicate a steady improvement in performance.",
            "I am willing to take responsibility for the outcome.",
            "Could you elaborate on the assumptions behind this estimate?",
            "It is important to distinguish facts from personal opinions.",
            "We may need to revise the strategy based on new evidence.",
            "I understand your point; nevertheless, I see a different risk.",
            "The decision should be supported by reliable information.",
            "I would rather postpone the launch than compromise quality.",
            "Please let me know if any additional documents are required.",
            "Her presentation was concise, persuasive, and well structured.",
            "We are making progress, even though a few challenges remain.",
            "The purpose of this discussion is to identify practical solutions.",
            "I value constructive feedback because it helps me improve.",
            "Before reaching a conclusion, let us examine both sides.",
            "The company aims to expand while maintaining service quality.",
            "Consistent effort is more effective than occasional intense practice."
    };
    private final String[] hindi = {
            "नमस्ते! आज आप कैसे हैं?",
            "मैं अपनी अंग्रेज़ी बेहतर करना चाहता हूँ।",
            "क्या आप थोड़ा धीरे बोल सकते हैं?",
            "मैं हर दिन अंग्रेज़ी सीख रहा हूँ।",
            "आप खाली समय में क्या करना पसंद करते हैं?",
            "आपसे बात करके अच्छा लगा।",
            "मैं एक छोटी कंपनी में अकाउंटेंट के रूप में काम करता हूँ।",
            "क्या आप मुझे सबसे नज़दीकी बस स्टॉप बता सकते हैं?",
            "क्या आप रिपोर्ट मुझे ईमेल कर सकते हैं?",
            "दस बजे मेरी मैनेजर के साथ मीटिंग है।",
            "मैं टीम को समस्या समझाता हूँ।",
            "मैं समय-सीमा से पहले यह काम पूरा कर दूँगा।",
            "मैं आपकी प्रतिक्रिया की सराहना करता हूँ और आपके सुझावों पर विचार करूँगा।",
            "क्या आप इस प्रोजेक्ट का मुख्य उद्देश्य स्पष्ट कर सकते हैं?",
            "हालाँकि काम चुनौतीपूर्ण था, हमने इसे सफलतापूर्वक पूरा किया।",
            "मुझे विश्वास है कि नियमित अभ्यास से मेरी अंग्रेज़ी बोलने की क्षमता बेहतर होगी।",
            "मेरा नाम रिया है।",
            "मुझे सेब पसंद हैं।",
            "यह मेरी लाल गेंद है।",
            "मैं हर दिन स्कूल जाता हूँ।",
            "मेरे दो अच्छे दोस्त हैं।",
            "आज सूरज चमक रहा है।",
            "मैं एक से दस तक गिन सकता हूँ।",
            "मेरी मदद करने के लिए धन्यवाद।"
,
            "क्या आप मुझे बता सकते हैं कि स्टेशन कहाँ है?",
            "मैं आमतौर पर सात बजे नाश्ता करता हूँ।",
            "मैं कल अपने दोस्त से मिलने जा रहा हूँ।",
            "क्या आप एक कप चाय लेना चाहेंगे?",
            "मुझे पिछला सवाल समझ नहीं आया।",
            "कृपया मुझे डॉक्टर को फोन करने की याद दिला दीजिए।",
            "ट्रैफिक से बचने के लिए हमें जल्दी निकलना चाहिए।",
            "बाज़ार पहुँचने में कितना समय लगता है?",
            "मैं अपना होमवर्क पहले ही पूरा कर चुका हूँ।",
            "वह यहाँ दो साल से काम कर रही है।",
            "मुझे चाय पसंद है, लेकिन मेरे भाई को कॉफी पसंद है।",
            "अगर बारिश हुई, तो हम घर पर रहेंगे।",
            "क्या आप मुझे यह ऐप इस्तेमाल करना सिखा सकते हैं?",
            "मुझे यह किताब लाइब्रेरी में लौटानी है।",
            "आज छुट्टी होने के कारण दुकान बंद है।",
            "मैं आरामदायक जूतों की एक जोड़ी ढूँढ़ रहा हूँ।",
            "हम पार्क में अपने पड़ोसियों से मिले।",
            "कृपया साफ़ बोलें ताकि सभी समझ सकें।",
            "मैं आज शाम आपको पूरी जानकारी भेज दूँगा।",
            "आप शुरुआती विद्यार्थी को क्या सलाह देंगे?",
            "मैं मासिक रिपोर्ट तैयार करता हूँ और हर एंट्री ध्यान से जाँचता हूँ।",
            "मैं प्रोजेक्ट की समय-सीमा पर चर्चा करना चाहता हूँ।",
            "क्या आप बिक्री के अपडेट किए हुए आँकड़े साझा कर सकते हैं?",
            "हमें मीटिंग से पहले इस समस्या का समाधान करना होगा।",
            "मैं खातों का रखरखाव करने के लिए जिम्मेदार हूँ।",
            "कृपया अपने ईमेल के साथ इनवॉइस संलग्न करें।",
            "भुगतान अभी तक प्राप्त नहीं हुआ है।",
            "निर्णय लेने से पहले दोनों विकल्पों की तुलना करें।",
            "मैं टीम के साथ तालमेल करूँगा और आपको जानकारी दूँगा।",
            "हमें सबसे जरूरी कामों पर पहले ध्यान देना चाहिए।",
            "ग्राहक ने विस्तृत स्पष्टीकरण माँगा है।",
            "मैं शुक्रवार तक खातों का मिलान पूरा कर सकता हूँ।",
            "इस गणना में कोई गलती दिखाई दे रही है।",
            "क्या हम मीटिंग कल के लिए तय कर सकते हैं?",
            "मैं आपके सुझाव से सहमत हूँ, लेकिन मेरी एक चिंता है।",
            "देरी के बावजूद हमने अपना लक्ष्य हासिल किया।",
            "कृपया सभी सहायक दस्तावेज़ों की एक कॉपी रखें।",
            "मुझे नई नीति के बारे में कुछ स्पष्टीकरण चाहिए।",
            "यह रिपोर्ट मुख्य वित्तीय रुझानों को दिखाती है।",
            "आपके धैर्य और सहयोग के लिए धन्यवाद।",
            "मेरे विचार से स्पष्ट बातचीत गलतफहमियों को रोकती है।",
            "यदि आप प्रस्ताव की समीक्षा कर सकें तो मैं आपका आभारी रहूँगा।",
            "समय-सीमा कम होने के बावजूद टीम ने अच्छा काम पूरा किया।",
            "कार्रवाई करने से पहले हमें लंबे समय के प्रभाव का मूल्यांकन करना चाहिए।",
            "आँकड़े प्रदर्शन में लगातार सुधार दिखाते हैं।",
            "मैं परिणाम की जिम्मेदारी लेने के लिए तैयार हूँ।",
            "क्या आप इस अनुमान के पीछे की मान्यताओं को विस्तार से समझा सकते हैं?",
            "तथ्यों और व्यक्तिगत राय में अंतर करना महत्वपूर्ण है।",
            "नई जानकारी के आधार पर हमें अपनी रणनीति बदलनी पड़ सकती है।",
            "मैं आपकी बात समझता हूँ, फिर भी मुझे एक अलग जोखिम दिखाई देता है।",
            "निर्णय विश्वसनीय जानकारी पर आधारित होना चाहिए।",
            "गुणवत्ता से समझौता करने के बजाय मैं लॉन्च टालना पसंद करूँगा।",
            "कृपया बताइए कि क्या किसी अतिरिक्त दस्तावेज़ की आवश्यकता है।",
            "उसकी प्रस्तुति संक्षिप्त, प्रभावशाली और सुव्यवस्थित थी।",
            "हम प्रगति कर रहे हैं, हालाँकि कुछ चुनौतियाँ अभी बाकी हैं।",
            "इस चर्चा का उद्देश्य व्यावहारिक समाधान खोजना है।",
            "मैं उपयोगी प्रतिक्रिया को महत्व देता हूँ क्योंकि इससे मुझे सुधारने में मदद मिलती है।",
            "निष्कर्ष पर पहुँचने से पहले आइए दोनों पक्षों की जाँच करें।",
            "कंपनी सेवा की गुणवत्ता बनाए रखते हुए विस्तार करना चाहती है।",
            "लगातार प्रयास कभी-कभार बहुत अधिक अभ्यास करने से अधिक प्रभावी होता है।"
    };

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("learning_progress", MODE_PRIVATE);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                // Prefer familiar Indian English and a gentler pace for young
                // learners and beginners; fall back only if the device lacks en-IN.
                int languageResult = tts.setLanguage(Locale.forLanguageTag("en-IN"));
                // Do not silently switch to a British voice: that was difficult
                // for the intended beginner audience to understand.
                tts.setSpeechRate(0.76f);
                tts.setPitch(1.0f);
                ttsReady = languageResult != TextToSpeech.LANG_MISSING_DATA
                        && languageResult != TextToSpeech.LANG_NOT_SUPPORTED;
                if (!ttsReady) {
                    runOnUiThread(() -> Toast.makeText(this,
                            "इस फोन में Indian English आवाज़ उपलब्ध नहीं है। कृपया Text-to-Speech में English (India) voice डाउनलोड करें।",
                            Toast.LENGTH_LONG).show());
                }
            }
        });
        if (FirebaseApp.getApps(this).isEmpty()) {
            showFirebaseSetupRequired();
        } else {
            firebaseAuth = FirebaseAuth.getInstance();
            if (firebaseAuth.getCurrentUser() != null) showHome();
            else showPhoneLogin();
        }
    }

    private void showFirebaseSetupRequired() {
        root = vertical();
        root.setPadding(dp(24), dp(36), dp(24), dp(24));
        root.setBackgroundColor(BACKGROUND);
        root.addView(label("Mera English AI", 27, DARK, true));
        space(root, 18);
        root.addView(label("मोबाइल OTP लॉगिन सेटअप बाकी है", 20, DARK, true));
        space(root, 10);
        root.addView(label("सुरक्षा के लिए बिना असली SMS verification के ऐप नहीं खुलेगा। Firebase Console में Phone Authentication चालू करके google-services.json जोड़ना बाकी है।", 15, MUTED, false));
        setContentView(root);
    }

    private void showPhoneLogin() {
        root = vertical();
        root.setPadding(dp(24), dp(36), dp(24), dp(24));
        root.setBackgroundColor(BACKGROUND);
        root.addView(label("Welcome to Mera English AI", 25, DARK, true));
        space(root, 8);
        root.addView(label("आगे बढ़ने के लिए अपना मोबाइल नंबर verify करें।", 15, MUTED, false));
        space(root, 26);
        root.addView(label("मोबाइल नंबर", 14, DARK, true));
        space(root, 8);
        phoneNumberField = new EditText(this);
        phoneNumberField.setSingleLine(true);
        phoneNumberField.setInputType(InputType.TYPE_CLASS_PHONE);
        phoneNumberField.setHint("10 अंकों का मोबाइल नंबर");
        phoneNumberField.setTextSize(17);
        phoneNumberField.setPadding(dp(14), dp(12), dp(14), dp(12));
        phoneNumberField.setBackground(rounded(Color.WHITE, 14));
        root.addView(phoneNumberField, params(-1, dp(54)));
        space(root, 14);
        TextView sendCode = actionButton("OTP भेजें", PURPLE, Color.WHITE);
        sendCode.setContentDescription("OTP भेजने के लिए दबाएँ");
        root.addView(sendCode);
        // Visible press feedback on phones where the default ripple is subtle.
        sendCode.setOnTouchListener((view, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                view.setAlpha(0.72f);
                view.setScaleX(0.97f);
                view.setScaleY(0.97f);
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                    || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                view.setAlpha(1f);
                view.setScaleX(1f);
                view.setScaleY(1f);
            }
            return false;
        });
        sendCode.setOnClickListener(v -> {
            sendCode.setText("OTP भेजा जा रहा है…");
            sendCode.setEnabled(false);
            sendCode.setAlpha(0.8f);
            requestPhoneOtp();
        });
        space(root, 18);
        otpField = new EditText(this);
        otpField.setSingleLine(true);
        otpField.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        otpField.setHint("SMS में आया 6 अंकों का OTP");
        otpField.setTextSize(17);
        otpField.setPadding(dp(14), dp(12), dp(14), dp(12));
        otpField.setBackground(rounded(Color.WHITE, 14));
        root.addView(otpField, params(-1, dp(54)));
        space(root, 12);
        TextView verifyCode = actionButton("Verify करके ऐप खोलें", GREEN, Color.WHITE);
        root.addView(verifyCode);
        verifyCode.setOnClickListener(v -> verifyPhoneOtp());
        space(root, 14);
        phoneLoginStatus = label("भारत का country code +91 अपने-आप लगाया जाएगा।", 13, MUTED, false);
        root.addView(phoneLoginStatus);
        setContentView(root);
    }

    private void requestPhoneOtp() {
        String digits = phoneNumberField == null ? "" : phoneNumberField.getText().toString().replaceAll("\\D", "");
        if (digits.length() != 10) {
            Toast.makeText(this, "कृपया सही 10 अंकों का मोबाइल नंबर डालें।", Toast.LENGTH_LONG).show();
            return;
        }
        if (firebaseAuth == null || phoneLoginStatus == null) {
            Toast.makeText(this, "लॉगिन सेवा अभी तैयार नहीं है। ऐप दोबारा खोलकर कोशिश करें।", Toast.LENGTH_LONG).show();
            return;
        }

        String phone = "+91" + digits;
        phoneLoginStatus.setText("OTP भेजने की तैयारी हो रही है…");
        try {
            PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                    .setPhoneNumber(phone)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(this)
                    .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        @Override public void onVerificationCompleted(PhoneAuthCredential credential) {
                            signInWithPhoneCredential(credential);
                        }
                        @Override public void onVerificationFailed(com.google.firebase.FirebaseException e) {
                            runOnUiThread(() -> {
                                phoneLoginStatus.setText("OTP नहीं भेजा जा सका। Firebase Phone सेटिंग, SHA fingerprint और SMS सीमा जाँचें।");
                                Toast.makeText(MainActivity.this, "OTP भेजने में समस्या आई। ऐप बंद नहीं हुआ है; सेटिंग जाँचें।", Toast.LENGTH_LONG).show();
                                if (root != null) {
                                    for (int i = 0; i < root.getChildCount(); i++) {
                                        View child = root.getChildAt(i);
                                        if (child instanceof TextView && "OTP भेजा जा रहा है…".contentEquals(((TextView) child).getText())) {
                                            child.setEnabled(true);
                                            ((TextView) child).setText("दोबारा OTP भेजें");
                                            child.setAlpha(1f);
                                        }
                                    }
                                }
                            });
                        }
                        @Override public void onCodeSent(String id, PhoneAuthProvider.ForceResendingToken token) {
                            phoneVerificationId = id;
                            phoneResendToken = token;
                            runOnUiThread(() -> {
                                phoneLoginStatus.setText("OTP भेज दिया गया है। SMS में आया 6 अंकों का कोड डालें।");
                                otpField.requestFocus();
                                if (root != null) {
                                    for (int i = 0; i < root.getChildCount(); i++) {
                                        View child = root.getChildAt(i);
                                        if (child instanceof TextView && "OTP भेजा जा रहा है…".contentEquals(((TextView) child).getText())) {
                                            child.setEnabled(true);
                                            ((TextView) child).setText("OTP फिर से भेजें");
                                            child.setAlpha(1f);
                                        }
                                    }
                                }
                            });
                        }
                        @Override public void onCodeAutoRetrievalTimeOut(String id) {
                            phoneVerificationId = id;
                            runOnUiThread(() -> phoneLoginStatus.setText("OTP का समय पूरा हुआ। SMS कोड आए तो डालें या दोबारा OTP मँगाएँ।"));
                        }
                    }).build();

            phoneLoginStatus.setText("OTP भेजा जा रहा है…");
            PhoneAuthProvider.verifyPhoneNumber(options);
        } catch (Exception e) {
            android.util.Log.e("MeraEnglishAI", "Phone OTP request failed", e);
            phoneLoginStatus.setText("OTP सेवा शुरू नहीं हो सकी। Firebase सेटिंग या इंटरनेट कनेक्शन जाँचें।");
            Toast.makeText(this, "OTP शुरू नहीं हुआ। ऐप बंद नहीं होना चाहिए; Firebase सेटिंग जाँचें।", Toast.LENGTH_LONG).show();
        }
    }

    private void verifyPhoneOtp() {
        String code = otpField == null ? "" : otpField.getText().toString().trim();
        if (phoneVerificationId.isEmpty() || code.length() != 6) {
            Toast.makeText(this, "पहले OTP मँगाएँ और 6 अंकों का सही कोड डालें।", Toast.LENGTH_LONG).show();
            return;
        }
        signInWithPhoneCredential(PhoneAuthProvider.getCredential(phoneVerificationId, code));
    }

    private void signInWithPhoneCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                String verifiedPhone = firebaseAuth.getCurrentUser().getPhoneNumber();
                prefs.edit().putString("verified_phone", verifiedPhone == null ? "" : verifiedPhone).apply();
                Toast.makeText(this, "मोबाइल नंबर verify हो गया। स्वागत है!", Toast.LENGTH_SHORT).show();
                showHome();
            } else {
                Toast.makeText(this, "OTP गलत या expire हो गया है। दोबारा जाँचें।", Toast.LENGTH_LONG).show();
            }
        });
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private GradientDrawable gradient(int first, int second, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{first, second});
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setLineSpacing(dp(2), 1f);
        return view;
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout horizontal() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private void space(LinearLayout parent, int heightDp) {
        parent.addView(new View(this), params(1, dp(heightDp)));
    }

    private ImageView coachAvatar(int widthDp, int heightDp) {
        ImageView image = new ImageView(this);
        try (java.io.InputStream stream = getAssets().open("coach_mia_avatar.jpg")) {
            Bitmap bitmap = BitmapFactory.decodeStream(stream);
            if (bitmap != null) image.setImageBitmap(bitmap);
            else setCoachFallback(image);
        } catch (Exception ignored) {
            setCoachFallback(image);
        }
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(rounded(Color.WHITE, 18));
        image.setClipToOutline(true);
        image.setContentDescription("Coach Mia, your AI English teacher");
        return image;
    }

    private void setCoachFallback(ImageView image) {
        android.graphics.drawable.GradientDrawable fallback =
                new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.rgb(126, 113, 255), Color.rgb(62, 55, 157)});
        fallback.setCornerRadius(dp(18));
        // Keep the gradient visible; replacing it with the white system
        // app icon made the portrait area look like an empty white square.
        image.setImageDrawable(fallback);
        image.clearColorFilter();
    }

    private TextView actionButton(String text, int background, int foreground) {
        TextView button = label(text, 15, foreground, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(16), dp(14), dp(16), dp(14));
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(Color.argb(55, 40, 40, 80)),
                rounded(background, 16), null));
        button.setClickable(true);
        button.setFocusable(true);
        button.setMinimumHeight(dp(48));
        return button;
    }

    private void addCard(View view) {
        view.setBackground(rounded(Color.WHITE, 22));
        view.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams p = params(-1, -2);
        p.bottomMargin = dp(14);
        body.addView(view, p);
    }

    private void makeScreen(String title, String subtitle, int selectedTab) {
        root = vertical();
        root.setBackgroundColor(BACKGROUND);

        LinearLayout header = vertical();
        header.setPadding(dp(20), dp(15), dp(20), dp(12));
        header.addView(label("MERA ENGLISH AI  ·  SPEAKING COACH", 10, PURPLE, true));
        TextView heading = label(title, 25, DARK, true);
        heading.setPadding(0, dp(7), 0, dp(3));
        header.addView(heading);
        header.addView(label(subtitle, 14, MUTED, false));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        body = vertical();
        body.setPadding(dp(17), dp(4), dp(17), dp(18));
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = horizontal();
        nav.setBackgroundColor(Color.WHITE);
        nav.setPadding(dp(5), dp(5), dp(5), dp(5));
        String[] tabs = {"⌂  Home", "◉  Practice", "▤  Lessons", "●  Profile"};
        for (int i = 0; i < tabs.length; i++) {
            final int tab = i;
            TextView item = label(tabs[i], 11, i == selectedTab ? PURPLE : MUTED, true);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(3), dp(12), dp(3), dp(12));
            nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
            item.setOnClickListener(v -> {
                if (tab == 0) showHome();
                else if (tab == 1) showPractice();
                else if (tab == 2) showLessons();
                else showProfile();
            });
        }
        root.addView(nav);
        setContentView(root);
    }

    private void showHome() {
        makeScreen("Your English,\nyour confidence.",
                "रोज़ थोड़ी practice से बोलने का confidence बढ़ाएँ।", 0);

        LinearLayout hero = vertical();
        hero.setPadding(dp(20), dp(20), dp(20), dp(20));
        hero.setBackground(gradient(Color.rgb(100, 91, 245), Color.rgb(52, 54, 160), 26));

        LinearLayout coachRow = horizontal();
        ImageView avatar = coachAvatar(72, 76);
        coachRow.addView(avatar, params(dp(72), dp(76)));
        LinearLayout coachInfo = vertical();
        coachInfo.setPadding(dp(13), 0, 0, 0);
        coachInfo.addView(label("YOUR AI SPEAKING COACH", 10, Color.rgb(226, 226, 255), true));
        space(coachInfo, 5);
        coachInfo.addView(label("Coach Mia", 21, Color.WHITE, true));
        space(coachInfo, 3);
        coachInfo.addView(label("Listen · Speak · Improve", 12, Color.WHITE, false));
        coachRow.addView(coachInfo, new LinearLayout.LayoutParams(0, -2, 1));
        hero.addView(coachRow);
        space(hero, 19);
        hero.addView(label("Let’s practice real-life English.", 22, Color.WHITE, true));
        space(hero, 7);
        hero.addView(label("A friendly speaking session, one step at a time.",
                13, Color.rgb(238, 238, 255), false));
        space(hero, 17);

        LinearLayout grammarAi = vertical();
        grammarAi.setBackground(rounded(Color.WHITE, 22));
        grammarAi.setPadding(dp(18), dp(18), dp(18), dp(18));
        grammarAi.addView(label("AI GRAMMAR CHECKER", 10, PURPLE, true));
        space(grammarAi, 7);
        grammarAi.addView(label("अपना English sentence लिखें और Coach Mia से सुधार समझें।", 14, DARK, true));
        space(grammarAi, 11);
        TextView grammarOpen = actionButton("Check my English  →", PURPLE, Color.WHITE);
        grammarAi.addView(grammarOpen);
        grammarOpen.setOnClickListener(v -> startActivity(new Intent(this, GrammarCheckerActivity.class)));
        LinearLayout.LayoutParams grammarAiParams = params(-1, -2);
        grammarAiParams.bottomMargin = dp(14);
        body.addView(grammarAi, grammarAiParams);

        LinearLayout pronunciation = vertical();
        pronunciation.setBackground(rounded(Color.WHITE, 22));
        pronunciation.setPadding(dp(18), dp(18), dp(18), dp(18));
        pronunciation.addView(label("SPEAKING & PRONUNCIATION", 10, PURPLE, true));
        space(pronunciation, 7);
        pronunciation.addView(label("बोलकर अपना अभ्यास जाँचें", 18, DARK, true));
        space(pronunciation, 5);
        pronunciation.addView(label("वाक्य सुनें, बोलें और अनुमानित शब्द-मिलान देखें।", 13, MUTED, false));
        space(pronunciation, 11);
        TextView pronunciationOpen = actionButton("Start pronunciation practice  →", DARK, Color.WHITE);
        pronunciation.addView(pronunciationOpen);
        pronunciationOpen.setOnClickListener(v -> startActivity(new Intent(this, PronunciationPracticeActivity.class)));
        LinearLayout.LayoutParams pronunciationParams = params(-1, -2);
        pronunciationParams.bottomMargin = dp(14);
        body.addView(pronunciation, pronunciationParams);


        TextView start = actionButton("Start speaking practice  →", Color.WHITE, PURPLE);
        hero.addView(start);
        start.setOnClickListener(v -> showPractice());
        // Preserve the purple hero gradient. addCard() applies a white
        // background to ordinary cards, which washed out this card's white text.
        LinearLayout.LayoutParams heroParams = params(-1, -2);
        heroParams.bottomMargin = dp(14);
        body.addView(hero, heroParams);

        int xp = prefs.getInt("xp", 0);
        int words = prefs.getInt("words", 0);
        int weeklyWords = getWeeklyWords();
        int sessions = prefs.getInt("sessions", 0);
        LinearLayout progress = vertical();
        LinearLayout progressHeader = horizontal();
        progressHeader.addView(label("Your progress", 18, DARK, true));
        View spacer = new View(this);
        progressHeader.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
        progressHeader.addView(label(xp + " XP", 14, PURPLE, true));
        progress.addView(progressHeader);
        space(progress, 12);
        progress.addView(label("Weekly practice goal · " + weeklyWords + " / 50 words", 13, MUTED, false));
        space(progress, 8);
        android.widget.ProgressBar bar = new android.widget.ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(Math.min(100, Math.round(weeklyWords * 100f / 50f)));
        progress.addView(bar, params(-1, dp(8)));
        space(progress, 13);
        LinearLayout stats = horizontal();
        stats.addView(statBox(String.valueOf(sessions), "Practice attempts"),
                new LinearLayout.LayoutParams(0, -2, 1));
        View gap = new View(this);
        stats.addView(gap, params(dp(9), 1));
        stats.addView(statBox(String.valueOf(words), "Words practiced"),
                new LinearLayout.LayoutParams(0, -2, 1));
        progress.addView(stats);
        addCard(progress);

        LinearLayout chatCard = vertical();
        chatCard.setBackground(rounded(PALE, 22));
        chatCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        chatCard.addView(label("AI CONVERSATION", 10, PURPLE, true));
        space(chatCard, 7);
        chatCard.addView(label("Talk to your coach", 19, DARK, true));
        space(chatCard, 5);
        chatCard.addView(label("Guided conversation with your English coach.", 13, MUTED, false));
        space(chatCard, 13);
        TextView chat = actionButton("Open AI conversation  →", PURPLE, Color.WHITE);
        chatCard.addView(chat);
        chat.setOnClickListener(v -> openCoach());
        LinearLayout.LayoutParams chatCardParams = params(-1, -2);
        chatCardParams.bottomMargin = dp(14);
        body.addView(chatCard, chatCardParams);

        LinearLayout liveCard = vertical();
        liveCard.setBackground(gradient(Color.rgb(40, 43, 84), Color.rgb(81, 69, 180), 22));
        liveCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        liveCard.addView(label("REAL-TIME VOICE PRACTICE", 10, Color.rgb(220, 218, 255), true));
        space(liveCard, 7);
        liveCard.addView(label("Talk with Coach Mia", 19, Color.WHITE, true));
        space(liveCard, 5);
        liveCard.addView(label("बोलकर बातचीत करें और आवाज़ में जवाब सुनें।", 13,
                Color.rgb(238, 238, 255), false));
        space(liveCard, 13);
        TextView live = actionButton("Start Live Speaking  →", Color.WHITE, PURPLE);
        liveCard.addView(live);
        live.setOnClickListener(v -> openLiveCoach());
        LinearLayout.LayoutParams liveCardParams = params(-1, -2);
        liveCardParams.bottomMargin = dp(14);
        body.addView(liveCard, liveCardParams);

        LinearLayout tip = vertical();
        tip.addView(label("TODAY’S TIP", 10, PURPLE, true));
        space(tip, 6);
        tip.addView(label("Speak slowly and clearly. Confidence grows with practice.",
                15, DARK, true));
        addCard(tip);

        LinearLayout kids = vertical();
        kids.setBackground(gradient(Color.rgb(255, 244, 220), Color.rgb(255, 231, 201), 22));
        kids.setPadding(dp(18), dp(18), dp(18), dp(18));
        kids.addView(label("🌟 KIDS ENGLISH ZONE", 11, PURPLE, true));
        space(kids, 7);
        kids.addView(label("छोटे बच्चों के लिए आसान English", 18, DARK, true));
        space(kids, 5);
        kids.addView(label("रंग, स्कूल, दोस्त और रोज़मर्रा की छोटी-छोटी बातों से अंग्रेज़ी सीखें।",
                13, MUTED, false));
        space(kids, 12);
        TextView kidsStart = actionButton("Start Kids Learning  →", PURPLE, Color.WHITE);
        kids.addView(kidsStart);
        kidsStart.setOnClickListener(v -> showKidsZone());
        LinearLayout.LayoutParams kidsParams = params(-1, -2);
        kidsParams.bottomMargin = dp(14);
        body.addView(kids, kidsParams);

        LinearLayout study = vertical();
        study.setBackground(gradient(Color.rgb(237, 237, 255), Color.rgb(224, 231, 255), 22));
        study.setPadding(dp(18), dp(18), dp(18), dp(18));
        study.addView(label("⭐ SMART STUDY TOOLS", 10, PURPLE, true));
        space(study, 7);
        study.addView(label("Flashcards, daily quiz और word challenge", 18, DARK, true));
        space(study, 5);
        study.addView(label("नए शब्द याद करें, छोटे टेस्ट दें और अपनी पढ़ाई की प्रगति देखें।",
                13, MUTED, false));
        space(study, 12);
        TextView studyStart = actionButton("Open Study Centre  →", DARK, Color.WHITE);
        study.addView(studyStart);
        studyStart.setOnClickListener(v -> showStudyCentre());
        LinearLayout exam = vertical();
        exam.setBackground(gradient(Color.rgb(24, 31, 62), Color.rgb(61, 55, 135), 22));
        exam.setPadding(dp(18), dp(18), dp(18), dp(18));
        exam.addView(label("GOVERNMENT EXAM PREPARATION", 10, Color.rgb(222, 223, 255), true));
        space(exam, 7);
        exam.addView(label("SSC · Banking · Railway · Police · State Exams", 17, Color.WHITE, true));
        space(exam, 5);
        exam.addView(label("English, Reasoning, Maths और General Awareness की तैयारी एक जगह।",
                13, Color.rgb(235, 235, 255), false));
        space(exam, 12);
        TextView examStart = actionButton("Open Competitive Exam Zone  →", Color.WHITE, PURPLE);
        exam.addView(examStart);
        examStart.setOnClickListener(v -> showCompetitiveExamZone());
        LinearLayout.LayoutParams examParams = params(-1, -2);
        examParams.bottomMargin = dp(14);
        body.addView(exam, examParams);

        LinearLayout.LayoutParams studyParams = params(-1, -2);
        studyParams.bottomMargin = dp(14);
        body.addView(study, studyParams);
    }

    private int getCurrentWeekKey() {
        java.util.GregorianCalendar calendar = new java.util.GregorianCalendar();
        calendar.setFirstDayOfWeek(java.util.Calendar.MONDAY);
        calendar.setMinimalDaysInFirstWeek(4);
        return calendar.getWeekYear() * 100 + calendar.get(java.util.Calendar.WEEK_OF_YEAR);
    }

    private int getWeeklyWords() {
        int savedWeek = prefs.getInt("weekly_week_key", -1);
        return savedWeek == getCurrentWeekKey() ? prefs.getInt("weekly_words", 0) : 0;
    }

    private View statBox(String value, String title) {
        LinearLayout box = vertical();
        box.setBackground(rounded(BACKGROUND, 16));
        box.setPadding(dp(13), dp(12), dp(8), dp(12));
        box.addView(label(value, 21, DARK, true));
        space(box, 4);
        box.addView(label(title, 12, MUTED, false));
        return box;
    }

    private void showLearningPath(int pathIndex) {
        final String[] levels = {"A1 · BEGINNER", "A2 · ELEMENTARY",
                "B1 · INTERMEDIATE", "B2 · UPPER INTERMEDIATE"};
        final String[] titles = {"Greetings & introductions", "Daily conversations",
                "Speak at work", "Confident conversations"};
        final String[] hindiTitles = {"बुनियादी अभिवादन और अपना परिचय",
                "रोज़मर्रा की बातचीत और सामान्य स्थितियाँ",
                "ऑफिस, मीटिंग और काम से जुड़ी अंग्रेज़ी",
                "लंबी बातचीत और आत्मविश्वास से अपनी बात रखना"};
        final String[] goals = {
                "इस स्तर में नमस्ते कहना, अपना नाम बताना, हाल-चाल पूछना और छोटे जवाब देना सीखें।",
                "दुकान, यात्रा, परिवार और रोज़मर्रा की स्थितियों में सवाल पूछना और जवाब देना सीखें।",
                "ऑफिस में अपना काम बताना, ईमेल, मीटिंग और रिपोर्ट पर बात करना सीखें।",
                "अपनी राय देना, सुझाव रखना, कारण समझाना और बातचीत को सहजता से आगे बढ़ाना सीखें।"
        };
        final int[] starts = {0, 24, 44, 64};
        final int[] counts = {24, 20, 20, 20};
        final int startIndex = starts[pathIndex];
        final int endIndex = Math.min(english.length, startIndex + counts[pathIndex]);
        makeScreen(titles[pathIndex], levels[pathIndex] + " · " + hindiTitles[pathIndex], 2);

        LinearLayout overview = vertical();
        overview.addView(label("इस पाठ में क्या सीखेंगे?", 18, DARK, true));
        space(overview, 7);
        overview.addView(label(goals[pathIndex], 14, MUTED, false));
        space(overview, 8);
        overview.addView(label("कुल " + (endIndex - startIndex) + " guided speaking prompts", 13, PURPLE, true));
        addCard(overview);

        LinearLayout steps = vertical();
        steps.addView(label("कैसे अभ्यास करें", 17, DARK, true));
        space(steps, 6);
        steps.addView(label("1. पहले English वाक्य पढ़ें।\n2. 🔊 सुनें बटन दबाकर Mia की आवाज़ सुनें।\n3. हिंदी अर्थ समझें।\n4. बोलने का अभ्यास दबाकर माइक से वाक्य बोलें।\n5. परिणाम देखकर फिर कोशिश करें।",
                14, MUTED, false));
        addCard(steps);

        for (int i = startIndex; i < endIndex; i++) {
            final int promptIndex = i;
            LinearLayout prompt = vertical();
            prompt.addView(label("LESSON " + (i - startIndex + 1) + " / " + (endIndex - startIndex),
                    10, PURPLE, true));
            space(prompt, 5);
            prompt.addView(label(english[i], 17, DARK, true));
            space(prompt, 5);
            if (i < hindi.length) prompt.addView(label(hindi[i], 14, MUTED, false));
            space(prompt, 9);
            TextView listen = actionButton("🔊 वाक्य सुनें", PALE, PURPLE);
            prompt.addView(listen);
            listen.setOnClickListener(v -> {
                sentenceIndex = promptIndex;
                speakCurrentSentence();
            });
            space(prompt, 7);
            TextView practice = actionButton("🎙 इस वाक्य का अभ्यास करें", DARK, Color.WHITE);
            prompt.addView(practice);
            practice.setOnClickListener(v -> {
                sentenceIndex = promptIndex;
                heard = "";
                lastScore = -1;
                showPractice();
            });
            addCard(prompt);
        }

        TextView back = actionButton("← सभी Learning Paths पर वापस जाएँ", PURPLE, Color.WHITE);
        back.setOnClickListener(v -> showLessons());
        addCard(back);
    }

    private void showPractice() {
        makeScreen("Speaking practice", "Listen first, then speak aloud.", 1);

        LinearLayout lessonCard = vertical();
        lessonCard.setBackground(gradient(Color.rgb(39, 42, 78), Color.rgb(54, 57, 100), 23));
        lessonCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout teacher = horizontal();
        ImageView avatar = coachAvatar(58, 62);
        teacher.addView(avatar, params(dp(58), dp(62)));
        LinearLayout teacherInfo = vertical();
        teacherInfo.setPadding(dp(11), 0, 0, 0);
        teacherInfo.addView(label("COACH MIA", 10, Color.rgb(198, 199, 255), true));
        space(teacherInfo, 4);
        teacherInfo.addView(label("Let’s learn this sentence", 15, Color.WHITE, true));
        teacher.addView(teacherInfo, new LinearLayout.LayoutParams(0, -2, 1));
        lessonCard.addView(teacher);
        space(lessonCard, 16);
        lessonCard.addView(label("LESSON " + (sentenceIndex + 1) + " / " + english.length,
                11, Color.rgb(198, 199, 255), true));
        space(lessonCard, 8);
        lessonCard.addView(label(english[sentenceIndex], 24, Color.WHITE, true));
        space(lessonCard, 8);
        lessonCard.addView(label(hindi[sentenceIndex], 15, Color.rgb(220, 221, 239), false));
        space(lessonCard, 15);
        TextView listen = actionButton("▶  Listen to Coach Mia", Color.WHITE, PURPLE);
        lessonCard.addView(listen);
        listen.setOnClickListener(v -> speakCurrentSentence());
        // Keep the dark Coach Mia lesson gradient; addCard() intentionally
        // paints generic cards white and would erase this card's contrast.
        LinearLayout.LayoutParams lessonParams = params(-1, -2);
        lessonParams.bottomMargin = dp(14);
        body.addView(lessonCard, lessonParams);

        LinearLayout speakCard = vertical();
        speakCard.addView(label("YOUR TURN", 10, PURPLE, true));
        space(speakCard, 7);
        speakCard.addView(label("Now you try", 20, DARK, true));
        space(speakCard, 5);
        speakCard.addView(label("माइक दबाएँ और ऊपर दिया गया sentence बोलें।", 14, MUTED, false));
        space(speakCard, 13);
        TextView mic = actionButton("🎙  Tap to speak English", DARK, Color.WHITE);
        speakCard.addView(mic);
        mic.setOnClickListener(v -> startSpeechRecognition());
        addCard(speakCard);

        LinearLayout resultCard = vertical();
        resultCard.addView(label("YOUR SPEECH", 10, PURPLE, true));
        space(resultCard, 8);
        resultCard.addView(label(heard.isEmpty() ? "आपके बोले हुए शब्द यहाँ दिखेंगे।" : heard,
                16, DARK, false));
        if (!heard.isEmpty()) {
            space(resultCard, 7);
            resultCard.addView(label("अभ्यास वाला सही वाक्य:", 12, MUTED, true));
            space(resultCard, 3);
            resultCard.addView(label(english[sentenceIndex], 14, DARK, true));
        }
        space(resultCard, 8);
        feedbackView = label(heard.isEmpty()
                ? "पहले sentence सुनें, फिर अपनी आवाज़ बोलकर रिकॉर्ड करें।"
                : feedbackText() + " यह प्रतिशत केवल speech-to-text शब्द-मिलान है, उच्चारण की जाँच नहीं।", 14, feedbackColor(), false);
        resultCard.addView(feedbackView);
        space(resultCard, 5);
        resultCard.addView(label("यह अनुमान शब्दों के क्रम पर आधारित है, pronunciation या accent की जाँच नहीं।", 11, MUTED, false));

        if (!heard.isEmpty()) {
            space(resultCard, 12);
            TextView retry = actionButton("↻  Try this sentence again", PALE, PURPLE);
            resultCard.addView(retry);
            retry.setOnClickListener(v -> {
                heard = "";
                lastScore = -1;
                showPractice();
            });
        }
        TextView next = actionButton("Next sentence  →", PURPLE, Color.WHITE);
        LinearLayout.LayoutParams nextParams = params(-1, -2);
        nextParams.topMargin = dp(14);
        resultCard.addView(next, nextParams);
        next.setOnClickListener(v -> {
            sentenceIndex = (sentenceIndex + 1) % english.length;
            heard = "";
            lastScore = -1;
            showPractice();
        });
        addCard(resultCard);
    }

    private void speakCurrentSentence() {
        if (ttsReady && tts != null) {
            tts.speak(english[sentenceIndex], TextToSpeech.QUEUE_FLUSH, null, "coach_sentence");
        } else {
            Toast.makeText(this, "फोन में English Text-to-Speech आवाज़ उपलब्ध नहीं है।",
                    Toast.LENGTH_LONG).show();
        }
    }

    private String normalize(String text) {
        return text.toLowerCase(Locale.US).replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ").trim();
    }

    // Word-order-aware similarity score (not a pronunciation/accent assessment).
    private int calculateMatch(String target, String spoken) {
        String cleanTarget = normalize(target);
        String cleanSpoken = normalize(spoken);
        if (cleanTarget.isEmpty() || cleanSpoken.isEmpty()) return 0;
        String[] expected = cleanTarget.split(" ");
        String[] said = cleanSpoken.split(" ");
        int[][] distance = new int[expected.length + 1][said.length + 1];
        for (int i = 0; i <= expected.length; i++) distance[i][0] = i;
        for (int j = 0; j <= said.length; j++) distance[0][j] = j;
        for (int i = 1; i <= expected.length; i++) {
            for (int j = 1; j <= said.length; j++) {
                int cost = expected[i - 1].equals(said[j - 1]) ? 0 : 1;
                distance[i][j] = Math.min(
                        Math.min(distance[i - 1][j] + 1, distance[i][j - 1] + 1),
                        distance[i - 1][j - 1] + cost);
            }
        }
        int edits = distance[expected.length][said.length];
        return Math.max(0, Math.round(100f * (1f - edits / (float) Math.max(expected.length, said.length))));
    }

    private String feedbackText() {
        if (lastScore < 0) return "आपकी आवाज़ पहचान ली गई।";
        if (lastScore >= 85) return "Great job! लगभग " + lastScore + "% शब्द match हुए।";
        if (lastScore >= 55) return "अच्छी कोशिश! लगभग " + lastScore + "% शब्द match हुए। फिर प्रयास करें।";
        return "कोई बात नहीं। धीरे बोलें और फिर कोशिश करें। लगभग " + lastScore + "% शब्द match हुए।";
    }

    private int feedbackColor() {
        if (lastScore >= 85) return GREEN;
        if (lastScore >= 55) return PURPLE;
        if (lastScore >= 0) return RED;
        return MUTED;
    }

    private void startSpeechRecognition() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 77);
            return;
        }
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag("en-IN").toLanguageTag());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in English");
            startActivityForResult(intent, 88);
        } catch (Exception e) {
            Toast.makeText(this, "इस फोन में Speech Recognition उपलब्ध नहीं है।",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 88) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (results != null && !results.isEmpty() && !results.get(0).trim().isEmpty()) {
                    heard = results.get(0).trim();
                    lastScore = calculateMatch(english[sentenceIndex], heard);
                    int wordCount = normalize(heard).isEmpty() ? 0 : normalize(heard).split(" ").length;
                    int currentWeek = getCurrentWeekKey();
                    int savedWeek = prefs.getInt("weekly_week_key", -1);
                    int weeklyWords = savedWeek == currentWeek ? prefs.getInt("weekly_words", 0) : 0;
                    prefs.edit()
                            .putInt("words", prefs.getInt("words", 0) + wordCount)
                            .putInt("weekly_week_key", currentWeek)
                            .putInt("weekly_words", weeklyWords + wordCount)
                            .putInt("xp", prefs.getInt("xp", 0) + Math.max(2, lastScore / 10))
                            .putInt("sessions", prefs.getInt("sessions", 0) + 1)
                            .apply();
                    showPractice();
                } else {
                    Toast.makeText(this, "आवाज़ साफ़ नहीं सुनाई दी। कृपया थोड़ा धीरे और साफ़ बोलें।",
                            Toast.LENGTH_LONG).show();
                }
            } else if (resultCode == RESULT_CANCELED) {
                Toast.makeText(this, "रिकॉर्डिंग रद्द हुई। तैयार हों तो माइक्रोफोन फिर दबाएँ।",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                                     int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 77 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startSpeechRecognition();
        } else if (requestCode == 77) {
            Toast.makeText(this, "Speaking practice के लिए microphone permission जरूरी है।",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showLessons() {
        makeScreen("Learning paths", "अपनी level के अनुसार सीखें।", 2);
        body.addView(label("Choose your level", 18, DARK, true));
        space(body, 5);
        body.addView(label("हर स्तर में सुनने, बोलने और अभ्यास के लिए 20–24 prompts हैं।",
                13, MUTED, false));
        space(body, 12);

        LinearLayout learningFlow = vertical();
        learningFlow.setBackground(gradient(Color.rgb(237, 239, 255),
                Color.rgb(225, 231, 255), 20));
        learningFlow.setPadding(dp(16), dp(15), dp(16), dp(15));
        learningFlow.addView(label("हर पाठ कैसे पढ़ें?", 17, DARK, true));
        space(learningFlow, 7);
        learningFlow.addView(label(
                "1. पहले वाक्य और उसका हिंदी अर्थ पढ़ें।\\n" +
                "2. Listen बटन से सही उच्चारण सुनें।\\n" +
                "3. वाक्य को 2–3 बार ज़ोर से दोहराएँ।\\n" +
                "4. Practice में माइक्रोफोन से बोलें या उपलब्ध होने पर टाइप करें।\\n" +
                "5. अपनी गलती देखकर वाक्य फिर से बोलें।",
                13, MUTED, false));
        space(learningFlow, 7);
        learningFlow.addView(label(
                "सलाह: रोज़ 15 मिनट अभ्यास करें। पहले A1 पूरा करें, फिर A2, B1 और B2 पर जाएँ।",
                12, PURPLE, true));
        LinearLayout.LayoutParams flowParams = params(-1, -2);
        flowParams.bottomMargin = dp(14);
        body.addView(learningFlow, flowParams);

        String[][] lessons = {
                {"A1 · BEGINNER", "Greetings & introductions", "बुनियादी अभिवादन और परिचय",
                        "24 guided speaking prompts", "👋", "0"},
                {"A2 · ELEMENTARY", "Daily conversations", "रोज़मर्रा की बातचीत",
                        "20 practical speaking prompts", "💬", "24"},
                {"B1 · INTERMEDIATE", "Speak at work", "काम और ऑफिस में अंग्रेज़ी",
                        "20 workplace speaking prompts", "💼", "44"},
                {"B2 · UPPER", "Confident conversations", "आत्मविश्वास के साथ बातचीत",
                        "20 fluency speaking prompts", "🎯", "64"}
        };
        for (String[] lesson : lessons) {
            LinearLayout card = vertical();
            LinearLayout top = horizontal();
            TextView icon = label(lesson[4], 23, PURPLE, true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(rounded(PALE, 14));
            top.addView(icon, params(dp(48), dp(48)));
            LinearLayout details = vertical();
            details.setPadding(dp(12), 0, 0, 0);
            details.addView(label(lesson[0], 10, PURPLE, true));
            space(details, 4);
            details.addView(label(lesson[1], 17, DARK, true));
            top.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(top);
            space(card, 10);
            card.addView(label(lesson[2], 13, MUTED, false));
            space(card, 5);
            card.addView(label(lesson[3] + " · Listen + speak", 12, PURPLE, true));
            TextView start = actionButton("Start learning  →", DARK, Color.WHITE);
            LinearLayout.LayoutParams p = params(-1, -2);
            p.topMargin = dp(13);
            card.addView(start, p);
            final int pathIndex = Integer.parseInt(lesson[5]) / 20;
            start.setOnClickListener(v -> showLearningPath(pathIndex));
            addCard(card);
        }

        LinearLayout library = vertical();
        library.setBackground(gradient(Color.rgb(232, 241, 255), Color.rgb(225, 231, 255), 22));
        library.setPadding(dp(18), dp(18), dp(18), dp(18));
        library.addView(label("📚 DIGITAL LIBRARY", 10, PURPLE, true));
        space(library, 7);
        library.addView(label("पढ़ने के लिए छोटी-छोटी किताबें", 18, DARK, true));
        space(library, 5);
        library.addView(label("कंप्यूटर की बुनियादी जानकारी और अभ्यास प्रश्न अब ऐप के अंदर पढ़ें।", 13, MUTED, false));
        space(library, 12);
        TextView openLibrary = actionButton("Open Digital Library  →", PURPLE, Color.WHITE);
        library.addView(openLibrary);
        openLibrary.setOnClickListener(v -> showDigitalLibrary());
        LinearLayout.LayoutParams libraryParams = params(-1, -2);
        libraryParams.topMargin = dp(5);
        body.addView(library, libraryParams);
    }

    private void showDigitalLibrary() {
        makeScreen("Digital Library", "ऑफलाइन पढ़ाई की सामग्री", 2);
        LinearLayout intro = vertical();
        intro.addView(label("आपकी Study Library", 20, DARK, true));
        space(intro, 6);
        intro.addView(label("यहाँ उपलब्ध पाठ ऐप के अंदर पढ़े जा सकते हैं। इंटरनेट के बिना भी ये नोट्स खुलेंगे।", 13, MUTED, false));
        addCard(intro);

        LinearLayout book = vertical();
        book.setBackground(gradient(Color.rgb(35, 42, 83), Color.rgb(78, 69, 174), 22));
        book.setPadding(dp(18), dp(18), dp(18), dp(18));
        book.addView(label("COMPUTER AWARENESS  ·  BOOK 1", 10, Color.rgb(220, 220, 255), true));
        space(book, 8);
        book.addView(label("कंप्यूटर की बुनियादी जानकारी", 20, Color.WHITE, true));
        space(book, 6);
        book.addView(label("5 छोटे अध्याय · आसान हिंदी नोट्स · ऑफलाइन पढ़ें", 13, Color.rgb(238, 238, 255), false));
        space(book, 14);
        TextView read = actionButton("Read this book  →", Color.WHITE, PURPLE);
        book.addView(read);
        read.setOnClickListener(v -> showComputerAwarenessBook());
        LinearLayout.LayoutParams bookParams = params(-1, -2);
        bookParams.bottomMargin = dp(14);
        body.addView(book, bookParams);

        LinearLayout englishBank = vertical();
        englishBank.setBackground(rounded(Color.rgb(239, 241, 255), 18));
        englishBank.setPadding(dp(16), dp(16), dp(16), dp(16));
        englishBank.addView(label("ENGLISH LANGUAGE · QUESTION BANK", 10, PURPLE, true));
        space(englishBank, 7);
        englishBank.addView(label("अंग्रेज़ी भाषा के 200 अभ्यास प्रश्न", 18, DARK, true));
        space(englishBank, 5);
        englishBank.addView(label("Grammar, Vocabulary, Sentence Usage, Reading और Error Correction के 5 समूह · हिंदी व्याख्या · ऑफलाइन अभ्यास", 13, MUTED, false));
        space(englishBank, 12);
        TextView practiseEnglish = actionButton("अभी अभ्यास शुरू करें  →", PURPLE, Color.WHITE);
        englishBank.addView(practiseEnglish);
        practiseEnglish.setOnClickListener(v -> showExamSubjectPractice("English Language"));
        LinearLayout.LayoutParams englishParams = params(-1, -2);
        englishParams.bottomMargin = dp(14);
        body.addView(englishBank, englishParams);

        addStudyBookCard("ENGLISH LANGUAGE · FINAL STUDY BOOK", "अंग्रेज़ी भाषा: Grammar, Vocabulary और अभ्यास के संक्षिप्त नोट्स", "English Language", PURPLE);
        addStudyBookCard("REASONING · FINAL STUDY BOOK", "तर्कशक्ति, श्रृंखला, कोडिंग और पहेलियों के संक्षिप्त नोट्स", "Reasoning", Color.rgb(20, 130, 120));
        addStudyBookCard("MATHEMATICS · FINAL STUDY BOOK", "गणितीय सूत्र और अभ्यास के संक्षिप्त नोट्स", "Maths", Color.rgb(190, 112, 20));
        addStudyBookCard("GENERAL AWARENESS · FINAL STUDY BOOK", "भारत, विश्व, विज्ञान, संविधान और पर्यावरण के संक्षिप्त नोट्स", "General Awareness", Color.rgb(48, 105, 175));
        addSpeakingCourseCard();
    }

    private void addSpeakingCourseCard() {
        LinearLayout card = vertical();
        card.setBackground(rounded(Color.rgb(239, 248, 245), 18));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.addView(label("COMPLETE ENGLISH SPEAKING COURSE · 120 PAGES", 10, Color.rgb(20, 130, 100), true));
        space(card, 7);
        card.addView(label("शुरुआत से आत्मविश्वास के साथ English Speaking सीखें", 18, DARK, true));
        space(card, 6);
        card.addView(label("21 lessons · रोज़ बोलने का अभ्यास · संवाद · pronunciation · office और interview English · 30-day study plan", 13, MUTED, false));
        space(card, 12);
        TextView download = actionButton("पूरी 120-पेज Speaking Course PDF डाउनलोड करें", Color.rgb(20, 130, 100), Color.WHITE);
        card.addView(download);
        download.setOnClickListener(v -> downloadBundledStudyBook("Speaking Course"));
        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.bottomMargin = dp(14);
        body.addView(card, lp);
    }

    private void addStudyBookCard(String eyebrow, String heading, String subject, int accent) {
        LinearLayout card = vertical();
        card.setBackground(rounded(Color.WHITE, 18));
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.addView(label(eyebrow, 10, accent, true));
        space(card, 6);
        card.addView(label(heading, 17, DARK, true));
        space(card, 10);
        TextView open = actionButton("संक्षिप्त नोट्स पढ़ें  →", accent, Color.WHITE);
        card.addView(open);
        open.setOnClickListener(v -> showStudyBook(subject));
        space(card, 8);
        TextView fullPdf = actionButton("पूरी 47-पेज PDF डाउनलोड करें", Color.WHITE, accent);
        card.addView(fullPdf);
        fullPdf.setOnClickListener(v -> downloadBundledStudyBook(subject));
        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.bottomMargin = dp(12);
        body.addView(card, lp);
    }

    private void showStudyBook(String subject) {
        makeScreen(subject + " Quick Notes", "संक्षिप्त ऑफलाइन नोट्स · हिंदी सहायता", 2);
        String[][] chapters;
        if ("English Language".equals(subject)) {
            chapters = new String[][] {
                {"1. Parts of Speech", "Noun नाम बताता है; Pronoun संज्ञा के स्थान पर आता है; Verb काम या अवस्था बताता है; Adjective विशेषता; Adverb क्रिया की विशेषता; Preposition संबंध; Conjunction जोड़ता है; Interjection भावना बताता है। उदाहरण: The clever student speaks clearly."},
                {"2. Tenses", "Present Simple: Subject + V1(s/es), जैसे He works. Present Continuous: is/am/are + V-ing. Present Perfect: has/have + V3. Past Simple: V2. Past Continuous: was/were + V-ing. Future Simple: will + V1."},
                {"3. Articles और Prepositions", "A consonant sound से पहले (a book, a university); an vowel sound से पहले (an apple, an hour); the विशेष वस्तु के लिए। At समय-बिंदु, on दिन/सतह, in महीने/वर्ष/बड़े स्थान के लिए।"},
                {"4. Subject–Verb Agreement", "He works, They work. Each, every और everyone सामान्यतः singular verb लेते हैं। Either…or और neither…nor में verb निकटतम subject के अनुसार आता है।"},
                {"5. Voice और Narration", "Active: The clerk writes a letter. Passive: A letter is written by the clerk. Passive ढाँचा: Object + be का उचित रूप + V3. Reported speech में pronoun, tense और time words संदर्भानुसार बदलते हैं।"},
                {"6. Vocabulary और Sentence Correction", "Synonym समान अर्थ वाला शब्द; antonym विपरीत अर्थ वाला शब्द। गलत: He do not know. सही: He does not know. गलत: I have seen him yesterday. सही: I saw him yesterday."},
                {"7. Reading और Cloze Test", "Passage का मुख्य विचार समझें और उत्तर passage से प्रमाणित करें। Cloze में grammar, tense, collocation और वाक्य के अर्थ को साथ देखकर विकल्प चुनें।"},
                {"8. Articles: A, An और The", "A consonant sound से पहले और An vowel sound से पहले आता है: a university, an honest person. The किसी निश्चित व्यक्ति या वस्तु के लिए आता है। निर्णय spelling नहीं, pronunciation से करें।"},
                {"9. Subject–Verb Agreement", "Each, every, either और neither सामान्यतः singular verb लेते हैं। दो अलग subjects and से जुड़ें तो plural verb: Ravi and Mohan are ready. Along with मुख्य subject का number नहीं बदलता।"},
                {"10. Reading: Main Idea और Inference", "Main idea passage का केंद्रीय संदेश है। Inference वही निष्कर्ष है जो passage से तार्किक रूप से निकलता है। उत्तर में बाहरी जानकारी या अपनी कल्पना न जोड़ें।"}
            };
        } else if ("Reasoning".equals(subject)) {
            chapters = new String[][] {
                {"1. Analogy और Classification", "संबंध पहचानें: डॉक्टर : अस्पताल :: शिक्षक : विद्यालय। वर्गीकरण में अलग विकल्प खोजें; संख्या में सम-विषम, अभाज्य, वर्ग और अंकों का योग जाँचें।"},
                {"2. Number और Alphabet Series", "3, 6, 11, 18, 27 में अंतर 3, 5, 7, 9 है; अगला अंतर 11, उत्तर 38। Alphabet में A=1 से Z=26 मानकर आगे/पीछे की स्थिति देखें।"},
                {"3. Coding–Decoding", "यदि हर अक्षर एक स्थान आगे हो तो CAT → DBU। अक्षर बदलने का नियम, उल्टा वर्णक्रम, स्थान संख्या या अदला-बदली खोजें।"},
                {"4. Direction और Blood Relations", "दिशा प्रश्न में उत्तर ऊपर, दक्षिण नीचे, पूर्व दाएँ और पश्चिम बाएँ मानकर चित्र बनाएँ। रिश्तों के प्रश्न में वंश-वृक्ष बनाकर पीढ़ी और लिंग लिखें।"},
                {"5. Syllogism", "All A are B में A पूरा B के अंदर है; Some A are B में साझा सदस्य है; No A is B में समूह अलग हैं। निष्कर्ष तभी मानें जब हर संभव diagram में सत्य हो।"},
                {"6. Ranking, Calendar और Puzzle", "एक व्यक्ति के बाएँ-दाएँ स्थान दिए हों तो कुल = बाएँ स्थान + दाएँ स्थान − 1। सामान्य वर्ष 365 और लीप वर्ष 366 दिन का होता है। पहेली में शर्तों की तालिका बनाएँ।"},
                {"7. Blood Relations", "रिश्तों के प्रश्न में family tree बनाएँ। हर व्यक्ति का gender और generation लिखें। माँ का भाई maternal uncle और पिता की बहन paternal aunt होती है। कथन किसके दृष्टिकोण से है, यह स्पष्ट रखें।"},
                {"8. Number Series", "पहले लगातार पदों का अंतर निकालें। समान अंतर, बढ़ते अंतर, गुणा/भाग, alternate series, squares और cubes जैसे नियम जाँचें। चुना हुआ नियम सभी पदों पर सही होना चाहिए।"},
                {"9. Syllogism और Conclusions", "All A are B का अर्थ A पूरा B के अंदर है; इससे All B are A नहीं निकलता। Some का अर्थ कम-से-कम एक है। Venn diagram बनाकर हर संभव स्थिति में निष्कर्ष जाँचें।"}
            };
        } else if ("Maths".equals(subject)) {
            chapters = new String[][] {
                {"1. Number System", "2 से भाज्यता: अंतिम अंक सम; 3 से: अंकों का योग 3 से विभाज्य; 5 से: अंतिम अंक 0 या 5; 9 से: अंकों का योग 9 से विभाज्य। दो संख्याओं के लिए HCF × LCM = गुणनफल।"},
                {"2. Fractions और Percentage", "प्रतिशत = भाग/कुल × 100। 25%=1/4, 20%=1/5, 12.5%=1/8। भिन्न जोड़ने से पहले हर समान करें।"},
                {"3. Ratio, Average और Profit-Loss", "अनुपात 2:3 और कुल 50 हो तो मान 20 और 30। औसत = कुल योग/संख्या। लाभ = विक्रय मूल्य − क्रय मूल्य; लाभ% = लाभ/क्रय मूल्य × 100।"},
                {"4. Interest", "साधारण ब्याज SI = P × R × T / 100। राशि = P + SI। चक्रवृद्धि राशि = P(1 + R/100)^T; CI = राशि − मूलधन।"},
                {"5. Time and Work", "यदि A काम x दिन में करे तो एक दिन का काम 1/x है। A 10 दिन और B 15 दिन में करें तो संयुक्त दर 1/10 + 1/15 = 1/6; समय 6 दिन।"},
                {"6. Speed और Mensuration", "दूरी = गति × समय। km/h को m/s में बदलने के लिए 5/18 से गुणा करें। आयत क्षेत्रफल = l×b; त्रिभुज = 1/2×आधार×ऊँचाई; वृत्त = πr²; बेलन = πr²h।"},
                {"7. Successive Percentage Change", "दो successive discounts a% और b% का कुल discount = a+b−ab/100। 20% और 10% का कुल discount 28% है, 30% नहीं। प्रतिशत हमेशा मूल कीमत के आधार पर समझें।"},
                {"8. Relative Speed और Average Speed", "विपरीत दिशा में relative speed जोड़ते हैं; समान दिशा में अंतर लेते हैं। बराबर दूरियों के लिए average speed = 2uv/(u+v), केवल (u+v)/2 नहीं। इकाइयाँ समान रखें।"},
                {"9. Algebra और Identities", "Linear equation में variable वाले पद एक तरफ और constants दूसरी तरफ रखें। Identities: (a+b)²=a²+2ab+b²; (a−b)²=a²−2ab+b²; a²−b²=(a−b)(a+b)।"}
            };
        } else {
            chapters = new String[][] {
                {"1. भारतीय भूगोल", "भारत के भौतिक भाग: हिमालय, उत्तरी मैदान, प्रायद्वीपीय पठार, थार, तटीय मैदान और द्वीप। गोदावरी प्रायद्वीपीय भारत की सबसे लंबी नदी है।"},
                {"2. इतिहास और स्वतंत्रता आंदोलन", "हड़प्पा सभ्यता के स्थल: हड़प्पा, मोहनजोदड़ो, धोलावीरा और लोथल। 1857 का विद्रोह मेरठ से; कांग्रेस 1885; जलियांवाला बाग 1919; दांडी मार्च 1930; भारत छोड़ो 1942।"},
                {"3. संविधान और शासन", "संविधान 26 नवंबर 1949 को अंगीकृत और 26 जनवरी 1950 को लागू हुआ। मौलिक अधिकार भाग III, नीति निदेशक तत्व भाग IV और मौलिक कर्तव्य भाग IVA में हैं। अनुच्छेद 280 वित्त आयोग, 324 निर्वाचन आयोग और 368 संशोधन प्रक्रिया।"},
                {"4. अर्थव्यवस्था", "RBI ने 1935 में कार्य शुरू किया और 1949 में राष्ट्रीयकृत हुआ। GST 1 जुलाई 2017 को लागू हुआ। आयकर प्रत्यक्ष कर और GST अप्रत्यक्ष कर है। नीति आयोग ने योजना आयोग का स्थान लिया।"},
                {"5. विश्व और विज्ञान", "संयुक्त राष्ट्र की स्थापना 1945 में हुई। WHO स्वास्थ्य, UNESCO शिक्षा-विज्ञान-संस्कृति और UNICEF बच्चों के कल्याण से जुड़ा है। बल की इकाई न्यूटन, ऊर्जा जूल और शक्ति वाट है।"},
                {"6. पर्यावरण, कला और पुरस्कार", "विश्व पर्यावरण दिवस 5 जून और पृथ्वी दिवस 22 अप्रैल। रामसर संधि आर्द्रभूमि संरक्षण से जुड़ी है। भारत रत्न सर्वोच्च नागरिक सम्मान; दादासाहेब फाल्के सिनेमा और ज्ञानपीठ साहित्य से संबंधित है।"},
                {"7. Current Affairs तैयारी", "करेंट अफेयर्स बदलते हैं। परीक्षा से पहले पिछले 6–12 महीनों के राष्ट्रीय, अंतरराष्ट्रीय, अर्थव्यवस्था, विज्ञान, खेल और पुरस्कार समाचार अपडेट करें। हर तथ्य के साथ तारीख और आधिकारिक स्रोत नोट करें।"},
                {"8. Fundamental Duties और DPSP", "मौलिक अधिकार Part III में, नीति-निदेशक तत्व Part IV में और मौलिक कर्तव्य Part IVA, Article 51A में हैं। DPSP शासन के मार्गदर्शक सिद्धांत हैं; मौलिक कर्तव्य नागरिक जिम्मेदारियाँ बताते हैं।"},
                {"9. Human Body और Nutrition", "छोटी आंत पोषक तत्वों के अवशोषण का प्रमुख स्थान है। RBC का haemoglobin oxygen ले जाता है, WBC रोग-प्रतिरोध में और platelets clotting में मदद करते हैं। Vitamin C की कमी से scurvy हो सकता है।"},
                {"10. Climate, Soil और Water", "दक्षिण-पश्चिम मानसून भारत की अधिकांश वर्षा लाता है। काली मिट्टी कपास के लिए उपयुक्त है और जलोढ़ मिट्टी उत्तरी मैदानों में व्यापक है। Rainwater harvesting जल संरक्षण और groundwater recharge में मदद करता है।"}
            };
        }
        for (String[] chapter : chapters) {
            LinearLayout card = vertical();
            card.setBackground(rounded(Color.WHITE, 16));
            card.setPadding(dp(15), dp(14), dp(15), dp(14));
            card.addView(label(chapter[0], 16, DARK, true));
            space(card, 7);
            card.addView(label(chapter[1], 14, MUTED, false));
            LinearLayout.LayoutParams lp = params(-1, -2);
            lp.bottomMargin = dp(10);
            body.addView(card, lp);
        }
        TextView downloadPdf = actionButton("📄  Quick Notes PDF डाउनलोड करें", PURPLE, Color.WHITE);
        LinearLayout.LayoutParams pdfParams = params(-1, -2);
        pdfParams.topMargin = dp(4);
        pdfParams.bottomMargin = dp(12);
        body.addView(downloadPdf, pdfParams);
        downloadPdf.setOnClickListener(v -> createStudyPdf(subject, chapters));
    }

    private void showComputerAwarenessBook() {
        makeScreen("Computer Awareness", "Book 1 · आसान हिंदी नोट्स", 2);
        String[][] chapters = {
            {"1. कंप्यूटर का परिचय", "कंप्यूटर एक इलेक्ट्रॉनिक मशीन है जो निर्देशों के अनुसार डेटा को प्रोसेस करके उपयोगी जानकारी देती है। सामान्य प्रक्रिया है: Input → Processing → Output। CPU निर्देशों को प्रोसेस करता है।"},
            {"2. हार्डवेयर और सॉफ्टवेयर", "जिन हिस्सों को छू सकते हैं वे Hardware हैं, जैसे मॉनिटर, की-बोर्ड और माउस। Software निर्देशों और प्रोग्रामों का समूह है। की-बोर्ड Input Device और मॉनिटर Output Device है।"},
            {"3. मेमोरी और स्टोरेज", "RAM अस्थायी (volatile) मेमोरी है; बिजली बंद होने पर इसका डेटा सामान्यतः मिट जाता है। ROM में स्थायी निर्देश रखे जा सकते हैं। SSD और हार्ड डिस्क डेटा को लंबे समय तक सुरक्षित रखती हैं। एक Byte में 8 bits होते हैं।"},
            {"4. ऑपरेटिंग सिस्टम और इंटरनेट", "Windows, Linux, macOS और Android ऑपरेटिंग सिस्टम हैं। Chrome और Firefox वेब ब्राउज़र हैं। URL वेब पेज का पता है। HTTPS सुरक्षित, एन्क्रिप्टेड कनेक्शन उपलब्ध कराता है।"},
            {"5. साइबर सुरक्षा", "मजबूत और अलग-अलग पासवर्ड रखें। OTP किसी के साथ साझा न करें। Phishing में नकली संदेश या वेबसाइट के जरिए निजी जानकारी चुराने की कोशिश होती है। ऐप और सिस्टम अपडेट रखें।"}
        };
        for (String[] chapter : chapters) {
            LinearLayout card = vertical();
            card.addView(label(chapter[0], 16, DARK, true));
            space(card, 7);
            card.addView(label(chapter[1], 14, MUTED, false));
            addCard(card);
        }
        LinearLayout practice = vertical();
        practice.addView(label("अभ्यास के लिए तैयार?", 18, DARK, true));
        space(practice, 6);
        practice.addView(label("पाँच अध्याय ऑफलाइन पढ़ें या पूरी किताब PDF में सेव करें।", 13, MUTED, false));
        addCard(practice);
        TextView downloadPdf = actionButton("📄  PDF डाउनलोड करें", PURPLE, Color.WHITE);
        body.addView(downloadPdf);
        downloadPdf.setOnClickListener(v -> createStudyPdf("Computer Awareness", chapters));
        space(body, 10);
        TextView back = actionButton("Back to Digital Library", PURPLE, Color.WHITE);
        body.addView(back);
        back.setOnClickListener(v -> showDigitalLibrary());
    }

    // Creates a real, offline PDF from the same chapter content shown in the app.
    // Android 10+ saves it in the public Downloads collection.
    // Opens the final compact course PDF bundled under assets/study_books.
    private void downloadBundledStudyBook(String subject) {
        String fileName;
        if ("Speaking Course".equals(subject)) fileName = "Complete_English_Speaking_Course.pdf";
        else if ("English Language".equals(subject)) fileName = "English_Language.pdf";
        else if ("Reasoning".equals(subject)) fileName = "Reasoning.pdf";
        else if ("Maths".equals(subject)) fileName = "Mathematics.pdf";
        else fileName = "General_Awareness.pdf";
        String assetPath = "study_books/" + fileName;
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(this, "पूरी PDF डाउनलोड करने के लिए Android 10 या नया संस्करण चाहिए।", Toast.LENGTH_LONG).show();
            return;
        }
        Uri fileUri = null;
        try (InputStream input = getAssets().open(assetPath)) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, "Mera_English_AI_" + fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            values.put(MediaStore.Downloads.RELATIVE_PATH, "Download/Mera English AI");
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
            fileUri = getContentResolver().insert(collection, values);
            if (fileUri == null) throw new IllegalStateException("Download location unavailable");
            try (java.io.OutputStream output = getContentResolver().openOutputStream(fileUri)) {
                if (output == null) throw new IllegalStateException("Cannot open output");
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            }
            values.clear();
            values.put(MediaStore.Downloads.IS_PENDING, 0);
            getContentResolver().update(fileUri, values, null, null);
            Toast.makeText(this, "पूरी किताब डाउनलोड हो गई: Downloads/Mera English AI", Toast.LENGTH_LONG).show();
            Intent openIntent = new Intent(Intent.ACTION_VIEW);
            openIntent.setDataAndType(fileUri, "application/pdf");
            openIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(openIntent, "PDF खोलने के लिए ऐप चुनें"));
        } catch (Exception error) {
            if (fileUri == null) {
                Toast.makeText(this, "पूरी PDF अभी ऐप में शामिल नहीं है। अगली build में PDF assets जोड़ें।", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "PDF डाउनलोड नहीं हो सकी। Downloads फ़ोल्डर जाँचें।", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void createStudyPdf(String subject, String[][] chapters) {
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(this, "PDF डाउनलोड के लिए Android 10 या नया संस्करण आवश्यक है।",
                    Toast.LENGTH_LONG).show();
            return;
        }
        PdfDocument document = new PdfDocument();
        PdfPageWriter writer = new PdfPageWriter(document, subject);
        try {
            writer.startPage();
            writer.drawTitle(subject + " - Study Book");
            writer.drawText("Mera English AI | Offline Study Material", 11, Color.GRAY, 18);
            writer.drawText("Hindi explanations with topic-wise learning notes", 10, Color.GRAY, 25);
            for (String[] chapter : chapters) {
                writer.ensureSpace(62);
                writer.drawText(chapter[0], 16, Color.rgb(48, 55, 105), 25);
                writer.drawParagraph(chapter[1], 12, Color.rgb(45, 48, 60), 19);
                writer.addGap(12);
            }
            writer.finish();
            String safeName = subject.replaceAll("[^A-Za-z0-9]+", "_");
            String fileName = "Mera_English_AI_" + safeName + "_Study_Book.pdf";
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            values.put(MediaStore.Downloads.RELATIVE_PATH, "Download/Mera English AI");
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
            Uri fileUri = getContentResolver().insert(collection, values);
            if (fileUri == null) throw new IllegalStateException("Download location unavailable");
            try (java.io.OutputStream output = getContentResolver().openOutputStream(fileUri)) {
                if (output == null) throw new IllegalStateException("Cannot open PDF output");
                document.writeTo(output);
            }
            values.clear();
            values.put(MediaStore.Downloads.IS_PENDING, 0);
            getContentResolver().update(fileUri, values, null, null);
            Toast.makeText(this, "PDF डाउनलोड हो गई: Downloads/Mera English AI", Toast.LENGTH_LONG).show();
            Intent open = new Intent(Intent.ACTION_VIEW);
            open.setDataAndType(fileUri, "application/pdf");
            open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                startActivity(Intent.createChooser(open, "PDF खोलने के लिए ऐप चुनें"));
            } catch (Exception ignored) {
                Toast.makeText(this, "PDF आपके Downloads फ़ोल्डर में सेव है।", Toast.LENGTH_LONG).show();
            }
        } catch (Exception error) {
            Toast.makeText(this, "PDF नहीं बन सकी। कृपया दोबारा प्रयास करें।", Toast.LENGTH_LONG).show();
        } finally {
            document.close();
        }
    }

    private class PdfPageWriter {
        private final PdfDocument document;
        private final String subject;
        private PdfDocument.Page page;
        private Canvas canvas;
        private int pageNumber = 0;
        private float y = 48;
        private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Typeface regularTypeface = Typeface.create("sans-serif", Typeface.NORMAL);
        private final Typeface boldTypeface = Typeface.create("sans-serif", Typeface.BOLD);

        PdfPageWriter(PdfDocument document, String subject) {
            this.document = document;
            this.subject = subject;
        }

        void startPage() {
            PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, ++pageNumber).create();
            page = document.startPage(info);
            canvas = page.getCanvas();
            y = 48;
            // StaticLayout delegates complex-script shaping and fallback glyph selection
            // (including Devanagari) to Android's text layout engine.
        }

        private StaticLayout makeLayout(String value, float size, int color, boolean bold) {
            textPaint.setTextSize(size);
            textPaint.setColor(color);
            textPaint.setTypeface(bold ? boldTypeface : regularTypeface);
            return StaticLayout.Builder.obtain(value, 0, value.length(), textPaint, 510)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setIncludePad(true)
                    .setLineSpacing(2f, 1.08f)
                    .build();
        }

        private void drawLayout(String value, float size, int color, boolean bold, float extraGap) {
            if (value == null || value.trim().isEmpty()) return;
            StaticLayout layout = makeLayout(value, size, color, bold);
            ensureSpace(layout.getHeight() + extraGap);
            canvas.save();
            canvas.translate(42, y);
            layout.draw(canvas);
            canvas.restore();
            y += layout.getHeight() + extraGap;
        }

        void drawTitle(String value) {
            drawLayout(value, 22, Color.rgb(45, 48, 105), true, 10);
        }

        void drawText(String value, float size, int color, float lineHeight) {
            drawLayout(value, size, color, false, Math.max(2, lineHeight - size));
        }

        void drawParagraph(String value, float size, int color, float lineHeight) {
            drawLayout(value, size, color, false, Math.max(5, lineHeight - size + 5));
        }

        void ensureSpace(float needed) {
            if (y + needed > 790) {
                canvas.drawText("Mera English AI · " + subject + " · Page " + pageNumber,
                        42, 818, footerPaint());
                document.finishPage(page);
                startPage();
            }
        }

        void addGap(float amount) { y += amount; }

        Paint footerPaint() {
            Paint footer = new Paint(Paint.ANTI_ALIAS_FLAG);
            footer.setTextSize(9);
            footer.setColor(Color.GRAY);
            return footer;
        }

        void finish() {
            canvas.drawText("Mera English AI · " + subject + " · Page " + pageNumber,
                    42, 818, footerPaint());
            document.finishPage(page);
        }
    }

    private void showKidsZone() {
        makeScreen("Kids English Zone", "खेल-खेल में आसान अंग्रेज़ी सीखें।", 2);

        LinearLayout intro = vertical();
        intro.setBackground(rounded(Color.WHITE, 20));
        intro.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout johnHeader = horizontal();
        TextView johnAvatar = label("👦🏻", 42, DARK, true);
        johnAvatar.setGravity(Gravity.CENTER);
        johnAvatar.setBackground(rounded(Color.rgb(231, 240, 255), 18));
        johnHeader.addView(johnAvatar, params(dp(68), dp(68)));
        LinearLayout johnInfo = vertical();
        johnInfo.setPadding(dp(12), dp(2), 0, 0);
        johnInfo.addView(label("YOUR KIDS' ENGLISH BUDDY", 10, PURPLE, true));
        space(johnInfo, 4);
        johnInfo.addView(label("Meet Kids John! 👋", 20, DARK, true));
        space(johnInfo, 3);
        johnInfo.addView(label("चलो, खेल-खेल में English सीखें।", 13, MUTED, false));
        johnHeader.addView(johnInfo, new LinearLayout.LayoutParams(0, -2, 1));
        intro.addView(johnHeader);
        space(intro, 12);
        intro.addView(label("Hi! I am John. I will practise easy English with you. पहले हर वाक्य सुनें, फिर खुद बोलें।",
                14, DARK, false));
        TextView johnSpeak = actionButton("🔊  John से Hello सुनें", PALE, PURPLE);
        LinearLayout.LayoutParams johnSpeakParams = params(-1, -2);
        johnSpeakParams.topMargin = dp(10);
        intro.addView(johnSpeak, johnSpeakParams);
        johnSpeak.setOnClickListener(v -> {
            if (ttsReady && tts != null) {
                tts.speak("Hello! I am John. Let us learn English together. Are you ready?",
                        TextToSpeech.QUEUE_FLUSH, null, "kids_john_intro");
            } else {
                Toast.makeText(this, "फोन में Text-to-Speech आवाज़ उपलब्ध नहीं है।",
                        Toast.LENGTH_LONG).show();
            }
        });
        addCard(intro);

        // Keep Kids lessons self-contained: they must not depend on indexes in
        // the general speaking-course arrays, which may change independently.
        String[] topics = {"अपना परिचय", "फल और पसंद", "रंग और खिलौने", "स्कूल",
                "दोस्ती", "मौसम", "गिनती", "धन्यवाद"};
        String[] icons = {"👋", "🍎", "🔴", "🎒", "🧒", "☀️", "🔢", "⭐"};
        String[] kidEnglish = {
                "My name is Riya. I am a student. I am happy.",
                "I like apples. I like bananas. Fruits are healthy.",
                "My ball is red. The sky is blue. I have a yellow toy.",
                "I go to school. I read a book. I write with a pencil.",
                "This is my friend. We play together. We help each other.",
                "The sun is bright. It is a sunny day. I like the rain.",
                "One, two, three, four, five. I can count to ten.",
                "Thank you, teacher. Thank you for helping me. You are kind."
        };
        String[] kidHindi = {
                "मेरा नाम रिया है। मैं विद्यार्थी हूँ। मैं खुश हूँ।",
                "मुझे सेब पसंद हैं। मुझे केले पसंद हैं। फल सेहतमंद होते हैं।",
                "मेरी गेंद लाल है। आसमान नीला है। मेरे पास पीला खिलौना है।",
                "मैं स्कूल जाता हूँ। मैं किताब पढ़ता हूँ। मैं पेंसिल से लिखता हूँ।",
                "यह मेरा दोस्त है। हम साथ खेलते हैं। हम एक-दूसरे की मदद करते हैं।",
                "सूरज चमक रहा है। आज धूप वाला दिन है। मुझे बारिश पसंद है।",
                "एक, दो, तीन, चार, पाँच। मैं दस तक गिन सकता हूँ।",
                "धन्यवाद, शिक्षक। मेरी मदद करने के लिए धन्यवाद। आप दयालु हैं।"
        };

        for (int i = 0; i < topics.length; i++) {
            final String lessonText = kidEnglish[i];
            LinearLayout card = vertical();
            LinearLayout top = horizontal();
            TextView icon = label(icons[i], 24, PURPLE, true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(rounded(PALE, 14));
            top.addView(icon, params(dp(48), dp(48)));
            LinearLayout details = vertical();
            details.setPadding(dp(12), 0, 0, 0);
            details.addView(label("KIDS LESSON " + (i + 1), 10, PURPLE, true));
            space(details, 3);
            details.addView(label(topics[i], 17, DARK, true));
            top.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(top);
            space(card, 10);
            card.addView(label(lessonText, 17, DARK, true));
            space(card, 5);
            card.addView(label(kidHindi[i], 13, MUTED, false));

            TextView listen = actionButton("▶  Listen to lesson", PALE, PURPLE);
            LinearLayout.LayoutParams listenParams = params(-1, -2);
            listenParams.topMargin = dp(12);
            card.addView(listen, listenParams);
            listen.setOnClickListener(v -> {
                if (ttsReady && tts != null) {
                    tts.speak(lessonText, TextToSpeech.QUEUE_FLUSH, null, "kids_lesson");
                } else {
                    Toast.makeText(this, "फोन में Text-to-Speech आवाज़ उपलब्ध नहीं है।",
                            Toast.LENGTH_LONG).show();
                }
            });
            TextView openLesson = actionButton("पूरा पाठ खोलें  →", PURPLE, Color.WHITE);
            LinearLayout.LayoutParams openParams = params(-1, -2);
            openParams.topMargin = dp(9);
            card.addView(openLesson, openParams);
            final int lessonNumber = i;
            openLesson.setOnClickListener(v -> showKidsLesson(lessonNumber));
            addCard(card);
        }

        LinearLayout fun = vertical();
        fun.addView(label("🎮 PLAY & LEARN", 13, PURPLE, true));
        space(fun, 6);
        fun.addView(label("खेल, कविताओं और मज़ेदार रिदम से English सीखें।", 17, DARK, true));
        space(fun, 12);
        TextView games = actionButton("🎯  English Games खेलें", PALE, PURPLE);
        fun.addView(games);
        games.setOnClickListener(v -> showKidsGames());
        space(fun, 9);
        TextView poems = actionButton("📖  छोटी English Poems सुनें", PALE, PURPLE);
        fun.addView(poems);
        poems.setOnClickListener(v -> showKidsPoems());
        space(fun, 9);
        TextView songs = actionButton("🎵  Rhymes और English Songs", PALE, PURPLE);
        fun.addView(songs);
        songs.setOnClickListener(v -> showKidsSongs());
        addCard(fun);
    }

    private void showKidsLesson(int lessonIndex) {
        final String[] titles = {"अपना परिचय", "फल और पसंद", "रंग और खिलौने", "स्कूल",
                "दोस्ती", "मौसम", "गिनती", "धन्यवाद"};
        final String[][] englishLines = {
                {"My name is Riya.", "I am a student.", "I am eight years old.", "I live in Agra.", "I am happy today."},
                {"I like apples.", "I like bananas.", "Mangoes are sweet.", "I eat fresh fruit.", "Fruits are healthy."},
                {"My ball is red.", "The sky is blue.", "I have a yellow toy.", "Grass is green.", "My bag is pink."},
                {"I go to school.", "I read a book.", "I write with a pencil.", "My teacher is kind.", "I learn new things."},
                {"This is my friend.", "We play together.", "We share our toys.", "We help each other.", "Friends are special."},
                {"The sun is bright.", "It is a sunny day.", "The sky is cloudy.", "I like the rain.", "A rainbow has many colours."},
                {"One, two, three.", "Four, five, six.", "Seven, eight, nine.", "Ten fingers on my hands.", "I can count to ten."},
                {"Thank you, teacher.", "Thank you for helping me.", "You are very kind.", "I am grateful.", "Have a nice day."}
        };
        final String[][] hindiLines = {
                {"मेरा नाम रिया है।", "मैं विद्यार्थी हूँ।", "मेरी उम्र आठ साल है।", "मैं आगरा में रहती हूँ।", "मैं आज खुश हूँ।"},
                {"मुझे सेब पसंद हैं।", "मुझे केले पसंद हैं।", "आम मीठे होते हैं।", "मैं ताजे फल खाता/खाती हूँ।", "फल सेहतमंद होते हैं।"},
                {"मेरी गेंद लाल है।", "आसमान नीला है।", "मेरे पास पीला खिलौना है।", "घास हरी है।", "मेरा बैग गुलाबी है।"},
                {"मैं स्कूल जाता/जाती हूँ।", "मैं किताब पढ़ता/पढ़ती हूँ।", "मैं पेंसिल से लिखता/लिखती हूँ।", "मेरे शिक्षक दयालु हैं।", "मैं नई चीजें सीखता/सीखती हूँ।"},
                {"यह मेरा दोस्त है।", "हम साथ खेलते हैं।", "हम अपने खिलौने बाँटते हैं।", "हम एक-दूसरे की मदद करते हैं।", "दोस्त खास होते हैं।"},
                {"सूरज चमक रहा है।", "आज धूप वाला दिन है।", "आसमान में बादल हैं।", "मुझे बारिश पसंद है।", "इंद्रधनुष में कई रंग होते हैं।"},
                {"एक, दो, तीन।", "चार, पाँच, छह।", "सात, आठ, नौ।", "मेरे हाथों में दस उँगलियाँ हैं।", "मैं दस तक गिन सकता/सकती हूँ।"},
                {"धन्यवाद, शिक्षक।", "मेरी मदद करने के लिए धन्यवाद।", "आप बहुत दयालु हैं।", "मैं आपका आभारी हूँ।", "आपका दिन शुभ हो।"}
        };
        makeScreen("Kids Lesson " + (lessonIndex + 1), titles[lessonIndex] + " · सुनें, समझें और अभ्यास करें।", 2);
        LinearLayout intro = vertical();
        intro.addView(label("आज के पाठ में 5 आसान वाक्य सीखें", 18, DARK, true));
        space(intro, 5);
        intro.addView(label("हर वाक्य के सामने सुनने का बटन है। पहले सुनें, फिर हिंदी अर्थ पढ़कर खुद बोलें।",
                14, MUTED, false));
        addCard(intro);
        for (int i = 0; i < englishLines[lessonIndex].length; i++) {
            final String line = englishLines[lessonIndex][i];
            LinearLayout row = vertical();
            row.addView(label("वाक्य " + (i + 1), 11, PURPLE, true));
            space(row, 4);
            row.addView(label(line, 18, DARK, true));
            space(row, 4);
            row.addView(label(hindiLines[lessonIndex][i], 14, MUTED, false));
            space(row, 8);
            TextView listen = actionButton("🔊 वाक्य सुनें", PALE, PURPLE);
            row.addView(listen);
            listen.setOnClickListener(v -> ttsSpeakKids(line));
            addCard(row);
        }
        LinearLayout practice = vertical();
        practice.addView(label("✏️ छोटा अभ्यास", 17, DARK, true));
        space(practice, 6);
        final String[] prompts = {"“My name is Riya” का सही अर्थ क्या है?",
                "कौन-सा फल है?", "“Red” का अर्थ क्या है?", "किताब को English में क्या कहते हैं?",
                "Friend का अर्थ क्या है?", "“Sunny” का अर्थ क्या है?", "“Seven” कौन-सी संख्या है?",
                "“Thank you” कब कहते हैं?"};
        final String[][] choices = {
                {"मेरा नाम रिया है", "मैं खुश हूँ", "मैं स्कूल जाता हूँ"},
                {"सेब", "कुर्सी", "पेंसिल"}, {"लाल", "नीला", "हरा"},
                {"Book", "Ball", "Bag"}, {"दोस्त", "शिक्षक", "खिलौना"},
                {"धूप वाला", "बरसाती", "ठंडा"}, {"सात", "पाँच", "दस"},
                {"धन्यवाद देने के लिए", "सोने के लिए", "खेलने के लिए"}
        };
        final int[] correct = {0,0,0,0,0,0,0,0};
        final int[] selected = {-1};
        TextView question = label(prompts[lessonIndex], 16, DARK, true);
        practice.addView(question);
        final TextView result = label("एक सही जवाब चुनें।", 14, MUTED, false);
        space(practice, 8);
        practice.addView(result);
        for (int i = 0; i < 3; i++) {
            final int choiceIndex = i;
            space(practice, 7);
            TextView option = actionButton(choices[lessonIndex][i], PALE, PURPLE);
            practice.addView(option);
            option.setOnClickListener(v -> {
                selected[0] = choiceIndex;
                boolean ok = choiceIndex == correct[lessonIndex];
                result.setText(ok ? "⭐ बहुत अच्छा! आपका जवाब सही है।" :
                        "फिर कोशिश करें। सही जवाब: " + choices[lessonIndex][correct[lessonIndex]]);
                result.setTextColor(ok ? GREEN : RED);
                if (ok) ttsSpeakKids("Very good! " + choices[lessonIndex][correct[lessonIndex]]);
            });
        }
        addCard(practice);
        TextView back = actionButton("← सभी Kids Lessons पर वापस जाएँ", PURPLE, Color.WHITE);
        back.setOnClickListener(v -> showKidsZone());
        addCard(back);
    }

    private void showKidsGames() {
        makeScreen("Kids English Games", "खेलते-खेलते नए English शब्द सीखें।", 2);
        final String[] qs = {
                "Which one is a fruit?", "Which animal says “meow”?",
                "Choose the correct colour: The sky is usually…",
                "Complete: I ___ a student.", "What is the opposite of “big”?"
        };
        final String[][] opts = {
                {"Apple", "Chair", "Pencil", "Book"},
                {"Dog", "Cat", "Cow", "Lion"},
                {"Blue", "Table", "Seven", "Happy"},
                {"am", "is", "are", "be"},
                {"Tall", "Small", "Fast", "Long"}
        };
        final String[] answers = {"Apple", "Cat", "Blue", "am", "Small"};
        final String[] explain = {
                "Apple का अर्थ सेब है। यह एक फल है।",
                "Cat यानी बिल्ली meow की आवाज़ करती है।",
                "Blue का अर्थ नीला है। साफ़ दिन में आसमान नीला दिखता है।",
                "I के साथ am आता है: I am a student.",
                "Big का opposite small होता है।"
        };
        final int[] q = {0}, score = {0};
        TextView counter = label("प्रश्न 1 / " + qs.length, 13, PURPLE, true);
        addCard(counter);
        LinearLayout card = vertical();
        TextView question = label(qs[0], 21, DARK, true);
        card.addView(question);
        space(card, 12);
        TextView feedback = label("सही जवाब चुनें।", 15, MUTED, false);
        card.addView(feedback);
        final boolean[] answered = {false};
        final TextView[] choiceViews = new TextView[4];
        for (int i = 0; i < 4; i++) {
            final int option = i;
            space(card, 8);
            TextView choice = actionButton(opts[0][i], PALE, PURPLE);
            choiceViews[i] = choice;
            card.addView(choice);
            choice.setOnClickListener(v -> {
                if (answered[0]) return;
                boolean correct = opts[q[0]][option].equals(answers[q[0]]);
                if (correct) {
                    answered[0] = true;
                    score[0]++;
                    feedback.setText("⭐ शाबाश! सही जवाब। " + explain[q[0]]);
                    feedback.setTextColor(GREEN);
                    choice.setBackground(rounded(Color.rgb(220,247,231), 16));
                    ttsSpeakKids(explain[q[0]]);
                } else {
                    feedback.setText("अच्छी कोशिश! एक बार फिर सोचें और दूसरा विकल्प चुनें।");
                    feedback.setTextColor(RED);
                    choice.setBackground(rounded(Color.rgb(255,232,232), 16));
                    ttsSpeakKids("Try again. " + explain[q[0]]);
                }
            });
        }
        addCard(card);
        TextView next = actionButton("अगला सवाल  →", PURPLE, Color.WHITE);
        next.setOnClickListener(v -> {
            if (!answered[0]) {
                Toast.makeText(this, "पहले एक जवाब चुनिए।", Toast.LENGTH_SHORT).show();
                return;
            }
            if (q[0] == qs.length - 1) {
                makeScreen("Game complete!", "आपने " + score[0] + " / " + qs.length + " सही जवाब दिए।", 2);
                TextView again = actionButton("फिर से खेलें", PURPLE, Color.WHITE);
                again.setOnClickListener(w -> showKidsGames());
                addCard(again);
                TextView back = actionButton("Kids Zone पर वापस जाएँ", PALE, PURPLE);
                back.setOnClickListener(w -> showKidsZone());
                addCard(back);
                return;
            }
            q[0]++;
            answered[0] = false;
            counter.setText("प्रश्न " + (q[0] + 1) + " / " + qs.length);
            question.setText(qs[q[0]]);
            feedback.setText("सही जवाब चुनें।");
            feedback.setTextColor(MUTED);
            for (int j = 0; j < choiceViews.length; j++) {
                choiceViews[j].setText(opts[q[0]][j]);
                choiceViews[j].setBackground(rounded(PALE, 16));
            }
        });
        addCard(next);
    }

    private void showKidsPoems() {
        makeScreen("Little English Poems", "छोटी मौलिक कविताएँ सुनें और दोहराएँ।", 2);
        String[] titles = {"My Little Sun", "My Happy School", "My Little Friend"};
        String[] poems = {
                "Good morning, little sun,\\nShine on everyone.\\nI smile and say hello,\\nNow I am ready to go.",
                "I go to school each day,\\nI learn, I read, I play.\\nI share and help my friend,\\nA happy day till the end.",
                "A little bird can sing,\\nA little bell can ring.\\nI learn a word today,\\nAnd use it when I play."
        };
        String[] meanings = {
                "सुप्रभात, प्यारे सूरज। सब पर रोशनी करो। मैं मुस्कुराकर नमस्ते कहता हूँ और जाने के लिए तैयार हूँ।",
                "मैं रोज़ स्कूल जाता हूँ। सीखता, पढ़ता और खेलता हूँ। दोस्त के साथ बाँटता और मदद करता हूँ।",
                "छोटी चिड़िया गा सकती है, छोटी घंटी बज सकती है। मैं आज एक शब्द सीखता हूँ और खेलते समय उसका उपयोग करता हूँ।"
        };
        for (int i = 0; i < titles.length; i++) {
            final String poem = poems[i].replace("\\n", " ");
            LinearLayout card = vertical();
            card.addView(label(titles[i], 19, DARK, true));
            space(card, 8);
            card.addView(label(poems[i].replace("\\n", "\n"), 17, PURPLE, true));
            space(card, 8);
            card.addView(label( "हिंदी अर्थ: " + meanings[i], 14, MUTED, false));
            space(card, 10);
            TextView listen = actionButton("▶ कविता सुनें", PALE, PURPLE);
            card.addView(listen);
            listen.setOnClickListener(v -> ttsSpeakKids(poem));
            addCard(card);
        }
        TextView back = actionButton("Kids Zone पर वापस जाएँ", PURPLE, Color.WHITE);
        back.setOnClickListener(v -> showKidsZone());
        addCard(back);
    }

    private void showKidsSongs() {
        makeScreen("English Rhymes & Songs", "मौलिक छोटी रिदम के साथ शब्द याद करें।", 2);
        String[] titles = {"Hello, Hello!", "Clap Your Hands", "ABC Word Beat"};
        String[] songs = {
                "Hello, hello, how are you?\\nI am happy, how about you?\\nGood morning, good day,\\nLet us learn and play!",
                "Clap your hands, one, two, three,\\nJump up high and count with me.\\nTurn around and touch the ground,\\nEnglish words are all around!",
                "A is for apple, B is for ball,\\nC is for cat, come one and all.\\nD is for dog, E is for egg,\\nSay each letter, use your head!"
        };
        for (int i = 0; i < titles.length; i++) {
            final String chant = songs[i].replace("\\n", " ");
            LinearLayout card = vertical();
            card.addView(label("🎵 " + titles[i], 19, DARK, true));
            space(card, 8);
            card.addView(label(songs[i].replace("\\n", "\n"), 17, PURPLE, true));
            space(card, 10);
            card.addView(label("यह हमारी अपनी बनाई हुई छोटी English rhyme है। फोन की आवाज़ इसे बोलकर सुनाएगी; असली गाने की धुन/सिंगिंग अभी शामिल नहीं है।",
                    13, MUTED, false));
            space(card, 10);
            TextView listen = actionButton("▶ रिदम सुनें", PALE, PURPLE);
            card.addView(listen);
            listen.setOnClickListener(v -> ttsSpeakKids(chant));
            addCard(card);
        }
        TextView back = actionButton("Kids Zone पर वापस जाएँ", PURPLE, Color.WHITE);
        back.setOnClickListener(v -> showKidsZone());
        addCard(back);
    }

    private void ttsSpeakKids(String text) {
        if (ttsReady && tts != null) {
            tts.setSpeechRate(0.78f);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kids_fun");
        } else {
            Toast.makeText(this, "फोन में English (India) Text-to-Speech voice उपलब्ध नहीं है।",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showExamSubjectPractice(String subject) {
        makeScreen(subject, "विषयवार अभ्यास · उत्तर चुनें और कारण समझें।", 2);
        String[] questions;
        String[][] options;
        int[] answers;
        String[] explanations;

        if ("English Language".equals(subject)) {
            questions = new String[] {
                "Choose the correct sentence.",
                "What is the synonym of 'rapid'?",
                "Choose the correct article: He is ___ honest man.",
                "Choose the antonym of 'ancient'.",
                "Choose the correct plural of 'child'.",
                "She ___ to school every day.",
                "Choose the correctly spelt word.",
                "I have lived here ___ 2020.",
                "They ___ playing cricket now.",
                "Choose the opposite of 'generous'.",
                "What is the past tense of 'write'?",
                "Choose the correct preposition: The book is ___ the table.",
                "Neither Ram nor Shyam ___ present.",
                "Choose the synonym of 'begin'.",
                "Identify the adjective: It is a beautiful flower.",
                "Choose the correct question tag: You are ready, ___?",
                "What is the comparative form of 'good'?",
                "Choose the correct sentence.",
                "A person who writes poems is a ___.",
                "Choose the correct passive voice: Rita wrote a letter."
            };
            options = new String[][] {
                {"She go to school.", "She goes to school.", "She going school."},
                {"Slow", "Fast", "Weak"},
                {"a honest man", "an honest man", "the honest man"},
                {"Modern", "Old", "Historic"},
                {"Childs", "Childes", "Children"},
                {"go", "goes", "going"},
                {"recieve", "receive", "receeve"},
                {"for", "since", "from"},
                {"is", "are", "was"},
                {"Selfish", "Kind", "Helpful"},
                {"Writed", "Written", "Wrote"},
                {"in", "on", "at"},
                {"are", "is", "be"},
                {"Finish", "Commence", "Close"},
                {"It", "Beautiful", "Flower"},
                {"isn't you", "aren't you", "don't you"},
                {"Gooder", "Best", "Better"},
                {"He does not like tea.", "He do not like tea.", "He not likes tea."},
                {"Poet", "Painter", "Singer"},
                {"A letter is written by Rita.", "A letter was written by Rita.", "A letter wrote Rita."}
            };
            answers = new int[] {1,1,1,0,2,1,1,1,1,0,2,1,1,1,1,1,2,0,0,1};
            explanations = new String[] {
                "She के साथ Present Simple में goes आता है।",
                "Rapid का अर्थ fast यानी तेज़ होता है।",
                "Honest में h की आवाज़ नहीं निकलती, इसलिए an लगता है।",
                "Ancient का विलोम modern है।",
                "Child का irregular plural children होता है।",
                "She के साथ verb में s/es लगता है: goes।",
                "सही spelling receive है।",
                "किसी समय-बिंदु से अब तक के लिए since का प्रयोग होता है।",
                "Plural subject they के साथ are आता है।",
                "Generous का opposite selfish है।",
                "Write का past tense wrote है।",
                "किसी सतह के ऊपर होने पर on प्रयोग होता है।",
                "Neither...nor में निकट subject Shyam singular है, इसलिए is।",
                "Commence का अर्थ begin यानी शुरू करना है।",
                "Beautiful किसी संज्ञा की विशेषता बताता है, इसलिए adjective है।",
                "You are के साथ question tag aren't you आता है।",
                "Good का comparative form better है।",
                "He के साथ does not प्रयोग होता है।",
                "कविताएँ लिखने वाले व्यक्ति को poet कहते हैं।",
                "Simple Past passive: object + was/were + past participle।"
            };
        } else if ("Reasoning".equals(subject)) {
            questions = new String[] {
                "श्रृंखला पूरी करें: 2, 4, 8, 16, ?",
                "यदि CAT को DBU लिखा जाए, तो DOG कैसे लिखा जाएगा?",
                "अलग संख्या चुनें: 3, 5, 7, 9",
                "अगला अक्षर चुनें: A, C, E, G, ?",
                "राम, मोहन से लंबा है। मोहन, सोहन से लंबा है। सबसे छोटा कौन?",
                "श्रृंखला पूरी करें: 5, 10, 15, 20, ?",
                "यदि PEN को QFO लिखा जाए, तो BOOK कैसे लिखा जाएगा?",
                "अलग शब्द चुनें।",
                "श्रृंखला पूरी करें: 1, 4, 9, 16, ?",
                "आज सोमवार है। 10 दिन बाद कौन-सा दिन होगा?",
                "किताब : पढ़ना :: भोजन : ?",
                "श्रृंखला पूरी करें: 3, 6, 12, 24, ?",
                "यदि SOUTH को HTUOS लिखा जाए, तो NORTH कैसे लिखा जाएगा?",
                "अलग संख्या चुनें: 16, 25, 36, 48",
                "एक पंक्ति में सीमा बाएँ से 7वीं और दाएँ से 9वीं है। कुल कितने व्यक्ति हैं?",
                "श्रृंखला पूरी करें: Z, X, V, T, ?",
                "यदि A=1, B=2, C=3, तो CAB का योग कितना है?",
                "घड़ी में 3 बजे घंटे और मिनट की सुई के बीच कोण कितना है?",
                "पक्षी : घोंसला :: मधुमक्खी : ?",
                "एक व्यक्ति उत्तर की ओर 5 km और फिर दाएँ 3 km चलता है। अब वह किस दिशा में है?"
            };
            options = new String[][] {
                {"20", "24", "32"}, {"EPH", "EOG", "DPH"}, {"3", "7", "9"},
                {"H", "I", "J"}, {"राम", "मोहन", "सोहन"}, {"25", "30", "35"},
                {"CPPL", "CPPM", "DQPL"}, {"गुलाब", "कमल", "आम"}, {"20", "25", "36"},
                {"बुधवार", "गुरुवार", "शुक्रवार"}, {"पकाना", "खाना", "पीना"},
                {"36", "42", "48"}, {"HTRON", "NROTH", "HTNOR"},
                {"16", "25", "48"}, {"14", "15", "16"}, {"R", "S", "Q"},
                {"5", "6", "7"}, {"45°", "90°", "180°"},
                {"छत्ता", "बिल", "अस्तबल"}, {"उत्तर", "पूर्व", "पश्चिम"}
            };
            answers = new int[] {2,0,2,1,2,1,0,2,1,1,1,2,0,2,0,0,1,1,0,1};
            explanations = new String[] {
                "हर संख्या दोगुनी हो रही है, इसलिए 16 × 2 = 32।",
                "हर अक्षर के बाद वाला अक्षर लें: D→E, O→P, G→H।",
                "3, 5 और 7 अभाज्य हैं; 9 अभाज्य नहीं है।",
                "एक-एक अक्षर छोड़कर क्रम A, C, E, G, I है।",
                "राम > मोहन > सोहन, इसलिए सोहन सबसे छोटा है।",
                "हर बार 5 जोड़ रहे हैं, इसलिए 20 + 5 = 25।",
                "हर अक्षर एक आगे: B→C, O→P, O→P, K→L।",
                "गुलाब और कमल फूल हैं, आम फल है।",
                "ये 1², 2², 3², 4² हैं; अगला 5² = 25।",
                "7 दिन बाद सोमवार; 3 दिन और बाद गुरुवार।",
                "किताब पढ़ते हैं और भोजन खाते हैं।",
                "हर संख्या दोगुनी है: 24 × 2 = 48।",
                "शब्द को उल्टा लिखने पर NORTH = HTRON।",
                "16, 25 और 36 पूर्ण वर्ग हैं; 48 पूर्ण वर्ग नहीं है।",
                "कुल = बाएँ स्थान + दाएँ स्थान − 1 = 7 + 9 − 1 = 15।",
                "हर बार दो अक्षर पीछे: Z, X, V, T, R।",
                "C(3) + A(1) + B(2) = 6।",
                "3 बजे दोनों सुइयों के बीच 90° का कोण होता है।",
                "पक्षी घोंसले में और मधुमक्खियाँ छत्ते में रहती हैं।",
                "उत्तर की ओर से दाएँ मुड़ने पर पूर्व दिशा होती है।"
            };
        } else if ("Quantitative Aptitude".equals(subject)) {
            questions = new String[] {
                "250 का 20% कितना है?",
                "12:18 का सरलतम अनुपात क्या है?",
                "10, 20 और 30 का औसत कितना है?",
                "₹100 पर 10% छूट के बाद कीमत क्या होगी?",
                "60 km दूरी 2 घंटे में तय हो, गति क्या है?",
                "15 का 40% कितना है?",
                "यदि x + 7 = 15, तो x कितना है?",
                "एक दर्जन में कितनी वस्तुएँ होती हैं?",
                "5 पेन की कीमत ₹50 है। 8 पेन की कीमत?",
                "त्रिभुज के तीनों कोणों का योग कितना होता है?",
                "0.5 को भिन्न में लिखें।",
                "₹2,000 पर 5% वार्षिक साधारण ब्याज कितना होगा (1 वर्ष)?",
                "24 और 36 का महत्तम समापवर्तक (HCF) क्या है?",
                "7 × 8 + 4 का मान क्या है?",
                "एक वस्तु ₹80 में खरीदी और ₹100 में बेची। लाभ कितना?",
                "3/4 का दशमलव रूप क्या है?",
                "यदि 5 मजदूर काम 10 दिन में करते हैं, समान दर पर 10 मजदूर कितने दिन लेंगे?",
                "वर्ग की भुजा 6 cm है। परिमाप कितना होगा?",
                "2, 4, 6, 8, 10 का माध्यिका (median) क्या है?",
                "एक वाहन 3 घंटे में 150 km चलता है। औसत गति?"
            };
            options = new String[][] {
                {"25", "50", "75"}, {"2:3", "3:4", "4:5"}, {"15", "20", "25"},
                {"₹80", "₹90", "₹95"}, {"20 km/h", "30 km/h", "40 km/h"},
                {"4", "6", "8"}, {"6", "8", "22"}, {"10", "12", "15"},
                {"₹70", "₹80", "₹90"}, {"90°", "180°", "360°"},
                {"1/2", "1/3", "2/5"}, {"₹50", "₹100", "₹150"},
                {"6", "8", "12"}, {"52", "56", "60"}, {"₹10", "₹20", "₹25"},
                {"0.25", "0.5", "0.75"}, {"2 दिन", "5 दिन", "20 दिन"},
                {"12 cm", "24 cm", "36 cm"}, {"4", "6", "8"}, {"40 km/h", "50 km/h", "60 km/h"}
            };
            answers = new int[] {1,0,1,1,1,1,1,1,1,1,0,1,2,2,1,2,1,1,1,1};
            explanations = new String[] {
                "250 × 20 ÷ 100 = 50।",
                "दोनों संख्याओं को 6 से भाग दें: 2:3।",
                "(10 + 20 + 30) ÷ 3 = 20।",
                "10% of ₹100 = ₹10; देय कीमत ₹90।",
                "गति = दूरी ÷ समय = 60 ÷ 2 = 30 km/h।",
                "15 × 40 ÷ 100 = 6।",
                "x = 15 − 7 = 8।",
                "एक दर्जन में 12 वस्तुएँ होती हैं।",
                "एक पेन ₹10 का; 8 पेन ₹80 के।",
                "त्रिभुज के आंतरिक कोणों का योग 180° है।",
                "0.5 = 5/10 = 1/2।",
                "साधारण ब्याज = 2000 × 5 × 1 ÷ 100 = ₹100।",
                "24 और 36 का महत्तम समापवर्तक 12 है।",
                "7 × 8 + 4 = 56 + 4 = 60।",
                "लाभ = विक्रय मूल्य − क्रय मूल्य = ₹20।",
                "3 ÷ 4 = 0.75।",
                "मजदूर दोगुने होने पर समय आधा: 5 दिन।",
                "वर्ग का परिमाप = 4 × 6 = 24 cm।",
                "बीच की संख्या 6 है।",
                "150 ÷ 3 = 50 km/h।"
            };
            // Append the reviewed offline Maths question bank to the legacy starter questions.
            try {
                java.util.ArrayList<String> bankQuestions = new java.util.ArrayList<>();
                java.util.ArrayList<String[]> bankOptions = new java.util.ArrayList<>();
                java.util.ArrayList<Integer> bankAnswers = new java.util.ArrayList<>();
                java.util.ArrayList<String> bankExplanations = new java.util.ArrayList<>();
                String[] bankFiles = {"exam/maths_arithmetic_foundations_40.json", "exam/maths_fractions_ratio_average_40.json", "exam/maths_geometry_algebra_40.json", "exam/maths_data_mixtures_partnership_40.json", "exam/maths_mixed_revision_40.json"};
                for (String bankFile : bankFiles) {
                    try (InputStream input = getAssets().open(bankFile)) {
                        byte[] bytes = new byte[input.available()];
                        int offset = 0;
                        while (offset < bytes.length) {
                            int count = input.read(bytes, offset, bytes.length - offset);
                            if (count < 0) break;
                            offset += count;
                        }
                        JSONObject bank = new JSONObject(new String(bytes, "UTF-8"));
                        JSONArray items = bank.getJSONArray("questions");
                        for (int index = 0; index < items.length(); index++) {
                            JSONObject item = items.getJSONObject(index);
                            String questionEn = item.getString("question");
                            String questionHi = item.optString("questionHi", "");
                            bankQuestions.add(questionHi.isEmpty() || questionHi.equals(questionEn) ? questionEn : questionEn + "\nहिंदी: " + questionHi);
                            JSONArray choices = item.getJSONArray("options");
                            String[] choiceArray = new String[choices.length()];
                            for (int option = 0; option < choices.length(); option++) {
                                String optionEn = choices.getString(option);
                                String optionHi = item.optJSONArray("optionsHi") == null ? "" : item.optJSONArray("optionsHi").optString(option, "");
                                choiceArray[option] = optionHi.isEmpty() || optionHi.equals(optionEn) ? optionEn : optionEn + " — " + optionHi;
                            }
                            bankOptions.add(choiceArray);
                            bankAnswers.add(item.getInt("answerIndex"));
                            bankExplanations.add(item.getString("explanationHi"));
                        }
                    }
                }
                if (!bankQuestions.isEmpty()) {
                    String[] combinedQuestions = new String[questions.length + bankQuestions.size()];
                    System.arraycopy(questions, 0, combinedQuestions, 0, questions.length);
                    for (int i = 0; i < bankQuestions.size(); i++) combinedQuestions[questions.length + i] = bankQuestions.get(i);
                    String[][] combinedOptions = new String[options.length + bankOptions.size()][];
                    System.arraycopy(options, 0, combinedOptions, 0, options.length);
                    for (int i = 0; i < bankOptions.size(); i++) combinedOptions[options.length + i] = bankOptions.get(i);
                    int[] combinedAnswers = new int[answers.length + bankAnswers.size()];
                    System.arraycopy(answers, 0, combinedAnswers, 0, answers.length);
                    for (int i = 0; i < bankAnswers.size(); i++) combinedAnswers[answers.length + i] = bankAnswers.get(i);
                    String[] combinedExplanations = new String[explanations.length + bankExplanations.size()];
                    System.arraycopy(explanations, 0, combinedExplanations, 0, explanations.length);
                    for (int i = 0; i < bankExplanations.size(); i++) combinedExplanations[explanations.length + i] = bankExplanations.get(i);
                    questions = combinedQuestions;
                    options = combinedOptions;
                    answers = combinedAnswers;
                    explanations = combinedExplanations;
                }
            } catch (Exception error) {
                Toast.makeText(this, "Maths प्रश्न बैंक नहीं खुल पाया: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            questions = new String[] {
                "भारत का संविधान कब लागू हुआ?",
                "भारत की राजधानी क्या है?",
                "सौरमंडल का सबसे बड़ा ग्रह कौन-सा है?",
                "ताजमहल किस शहर में है?",
                "भारत का राष्ट्रीय पशु कौन है?",
                "भारत का राष्ट्रीय फूल कौन-सा है?",
                "भारतीय रिज़र्व बैंक (RBI) का मुख्यालय कहाँ है?",
                "भारत का स्वतंत्रता दिवस कब मनाया जाता है?",
                "भारत के प्रथम राष्ट्रपति कौन थे?",
                "लोकसभा का सामान्य कार्यकाल कितने वर्ष का होता है?",
                "गंगा नदी का उद्गम किस हिमनद से माना जाता है?",
                "पौधे प्रकाश संश्लेषण में कौन-सी गैस लेते हैं?",
                "क्षेत्रफल की दृष्टि से भारत का सबसे बड़ा राज्य कौन-सा है?",
                "भारत का राष्ट्रीय गान किसने लिखा?",
                "कंप्यूटर का 'मस्तिष्क' किसे कहा जाता है?",
                "पानी का रासायनिक सूत्र क्या है?",
                "विश्व पर्यावरण दिवस कब मनाया जाता है?",
                "भारत में पंचायती राज को संवैधानिक दर्जा किस संशोधन से मिला?",
                "उत्तर प्रदेश की राजधानी क्या है?",
                "भारत का सर्वोच्च नागरिक सम्मान कौन-सा है?"
            };
            options = new String[][] {
                {"15 अगस्त 1947", "26 जनवरी 1950", "2 अक्टूबर 1950"},
                {"मुंबई", "नई दिल्ली", "कोलकाता"}, {"पृथ्वी", "मंगल", "बृहस्पति"},
                {"आगरा", "जयपुर", "लखनऊ"}, {"शेर", "बाघ", "हाथी"},
                {"कमल", "गुलाब", "सूरजमुखी"}, {"नई दिल्ली", "मुंबई", "चेन्नई"},
                {"15 अगस्त", "26 जनवरी", "2 अक्टूबर"}, {"डॉ. राजेंद्र प्रसाद", "डॉ. सर्वपल्ली राधाकृष्णन", "जवाहरलाल नेहरू"},
                {"4 वर्ष", "5 वर्ष", "6 वर्ष"}, {"गंगोत्री हिमनद", "सियाचिन हिमनद", "पिंडारी हिमनद"},
                {"ऑक्सीजन", "कार्बन डाइऑक्साइड", "नाइट्रोजन"}, {"मध्य प्रदेश", "राजस्थान", "महाराष्ट्र"},
                {"रवीन्द्रनाथ टैगोर", "बंकिमचंद्र चट्टोपाध्याय", "सरोजिनी नायडू"},
                {"CPU", "Monitor", "Keyboard"}, {"CO₂", "H₂O", "O₂"},
                {"5 जून", "15 जून", "5 जुलाई"}, {"42वाँ", "73वाँ", "86वाँ"},
                {"कानपुर", "लखनऊ", "आगरा"}, {"पद्मश्री", "पद्मभूषण", "भारत रत्न"}
            };
            answers = new int[] {1,1,2,0,1,0,1,0,0,1,0,1,1,0,0,1,0,1,1,2};
            explanations = new String[] {
                "भारतीय संविधान 26 जनवरी 1950 को लागू हुआ।",
                "भारत की राजधानी नई दिल्ली है।",
                "बृहस्पति सौरमंडल का सबसे बड़ा ग्रह है।",
                "ताजमहल उत्तर प्रदेश के आगरा शहर में है।",
                "बाघ भारत का राष्ट्रीय पशु है।",
                "कमल भारत का राष्ट्रीय पुष्प है।",
                "RBI का मुख्यालय मुंबई में है।",
                "भारत 15 अगस्त को स्वतंत्रता दिवस मनाता है।",
                "डॉ. राजेंद्र प्रसाद भारत के प्रथम राष्ट्रपति थे।",
                "लोकसभा का सामान्य कार्यकाल 5 वर्ष होता है, यदि पहले भंग न हो।",
                "गंगा का उद्गम गंगोत्री हिमनद के गोमुख क्षेत्र से माना जाता है।",
                "प्रकाश संश्लेषण में पौधे कार्बन डाइऑक्साइड लेते हैं।",
                "राजस्थान क्षेत्रफल की दृष्टि से भारत का सबसे बड़ा राज्य है।",
                "राष्ट्रीय गान जन गण मन रवीन्द्रनाथ टैगोर ने लिखा।",
                "CPU को कंप्यूटर का मस्तिष्क कहा जाता है।",
                "पानी का रासायनिक सूत्र H₂O है।",
                "विश्व पर्यावरण दिवस 5 जून को मनाया जाता है।",
                "73वें संविधान संशोधन ने पंचायती राज संस्थाओं को संवैधानिक दर्जा दिया।",
                "लखनऊ उत्तर प्रदेश की राजधानी है।",
                "भारत रत्न भारत का सर्वोच्च नागरिक सम्मान है।"
            };
        }

        // Load reviewed offline General Awareness question banks.
        if ("General Awareness".equals(subject)) {
            try {
                java.util.ArrayList<String> bankQuestions = new java.util.ArrayList<>();
                java.util.ArrayList<String[]> bankOptions = new java.util.ArrayList<>();
                java.util.ArrayList<Integer> bankAnswers = new java.util.ArrayList<>();
                java.util.ArrayList<String> bankExplanations = new java.util.ArrayList<>();
                String[] bankFiles = {"exam/general_awareness_india_basics_40.json", "exam/general_awareness_world_science_40.json", "exam/general_awareness_culture_heritage_40.json", "exam/general_awareness_geography_history_40.json", "exam/general_awareness_economy_polity_environment_40.json"};
                for (String bankFile : bankFiles) {
                    try (InputStream input = getAssets().open(bankFile)) {
                        byte[] bytes = new byte[input.available()]; int offset = 0;
                        while (offset < bytes.length) { int count = input.read(bytes, offset, bytes.length - offset); if (count < 0) break; offset += count; }
                        JSONObject bank = new JSONObject(new String(bytes, "UTF-8"));
                        JSONArray items = bank.getJSONArray("questions");
                        for (int index = 0; index < items.length(); index++) {
                            JSONObject item = items.getJSONObject(index);
                            String questionEn = item.getString("question");
                            String questionHi = item.optString("questionHi", "");
                            bankQuestions.add(questionHi.isEmpty() || questionHi.equals(questionEn) ? questionEn : questionEn + "\nहिंदी: " + questionHi);
                            JSONArray choices = item.getJSONArray("options"); String[] choiceArray = new String[choices.length()];
                            for (int option = 0; option < choices.length(); option++) {
                                String optionEn = choices.getString(option);
                                String optionHi = item.optJSONArray("optionsHi") == null ? "" : item.optJSONArray("optionsHi").optString(option, "");
                                choiceArray[option] = optionHi.isEmpty() || optionHi.equals(optionEn) ? optionEn : optionEn + " — " + optionHi;
                            }
                            bankOptions.add(choiceArray); bankAnswers.add(item.getInt("answerIndex")); bankExplanations.add(item.getString("explanationHi"));
                        }
                    }
                }
                String[] combinedQuestions = new String[questions.length + bankQuestions.size()]; System.arraycopy(questions,0,combinedQuestions,0,questions.length);
                for (int i=0;i<bankQuestions.size();i++) combinedQuestions[questions.length+i]=bankQuestions.get(i);
                String[][] combinedOptions = new String[options.length + bankOptions.size()][]; System.arraycopy(options,0,combinedOptions,0,options.length);
                for (int i=0;i<bankOptions.size();i++) combinedOptions[options.length+i]=bankOptions.get(i);
                int[] combinedAnswers = new int[answers.length + bankAnswers.size()]; System.arraycopy(answers,0,combinedAnswers,0,answers.length);
                for (int i=0;i<bankAnswers.size();i++) combinedAnswers[answers.length+i]=bankAnswers.get(i);
                String[] combinedExplanations = new String[explanations.length + bankExplanations.size()]; System.arraycopy(explanations,0,combinedExplanations,0,explanations.length);
                for (int i=0;i<bankExplanations.size();i++) combinedExplanations[explanations.length+i]=bankExplanations.get(i);
                questions=combinedQuestions; options=combinedOptions; answers=combinedAnswers; explanations=combinedExplanations;
            } catch (Exception error) { Toast.makeText(this, "General Awareness प्रश्न बैंक नहीं खुल पाया: " + error.getMessage(), Toast.LENGTH_LONG).show(); }
        }

        // Load reviewed English question banks from local Android assets.
        // The JSON files are bundled in the APK, so practice works offline.
        if ("English Language".equals(subject)) {
            try {
                java.util.ArrayList<String> loadedQuestions = new java.util.ArrayList<>();
                java.util.ArrayList<String[]> loadedOptions = new java.util.ArrayList<>();
                java.util.ArrayList<Integer> loadedAnswers = new java.util.ArrayList<>();
                java.util.ArrayList<String> loadedExplanations = new java.util.ArrayList<>();
                String[] bankFiles = {
                    "exam/english_language_grammar_40.json",
                    "exam/english_language_vocabulary_40.json",
                    "exam/english_language_sentence_usage_40.json",
                    "exam/english_language_reading_cloze_40.json",
                    "exam/english_language_error_improvement_40.json"
                };
                for (String bankFile : bankFiles) {
                    try (InputStream input = getAssets().open(bankFile)) {
                        byte[] bytes = new byte[input.available()];
                        int offset = 0;
                        while (offset < bytes.length) {
                            int count = input.read(bytes, offset, bytes.length - offset);
                            if (count < 0) break;
                            offset += count;
                        }
                        JSONObject bank = new JSONObject(new String(bytes, "UTF-8"));
                        JSONArray items = bank.getJSONArray("questions");
                        for (int index = 0; index < items.length(); index++) {
                            JSONObject item = items.getJSONObject(index);
                            String questionEn = item.getString("question");
                            String questionHi = item.optString("questionHi", "");
                            loadedQuestions.add(questionHi.isEmpty() || questionHi.equals(questionEn) ? questionEn : questionEn + "\nहिंदी: " + questionHi);
                            JSONArray choices = item.getJSONArray("options");
                            String[] choiceArray = new String[choices.length()];
                            for (int option = 0; option < choices.length(); option++) {
                                String optionEn = choices.getString(option);
                                String optionHi = item.optJSONArray("optionsHi") == null ? "" : item.optJSONArray("optionsHi").optString(option, "");
                                choiceArray[option] = optionHi.isEmpty() || optionHi.equals(optionEn) ? optionEn : optionEn + " — " + optionHi;
                            }
                            loadedOptions.add(choiceArray);
                            loadedAnswers.add(item.getInt("answerIndex"));
                            loadedExplanations.add(item.getString("explanationHi"));
                        }
                    }
                }
                if (!loadedQuestions.isEmpty()) {
                    questions = loadedQuestions.toArray(new String[0]);
                    options = loadedOptions.toArray(new String[0][]);
                    answers = new int[loadedAnswers.size()];
                    explanations = loadedExplanations.toArray(new String[0]);
                    for (int index = 0; index < loadedAnswers.size(); index++) {
                        answers[index] = loadedAnswers.get(index);
                    }
                }
            } catch (Exception error) {
                Toast.makeText(this, "English प्रश्न बैंक नहीं खुल पाया: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
                return;
            }
        }

        // Load reviewed Reasoning question banks from bundled offline assets.
        if ("Reasoning".equals(subject)) {
            try {
                java.util.ArrayList<String> loadedQuestions = new java.util.ArrayList<>();
                java.util.ArrayList<String[]> loadedOptions = new java.util.ArrayList<>();
                java.util.ArrayList<Integer> loadedAnswers = new java.util.ArrayList<>();
                java.util.ArrayList<String> loadedExplanations = new java.util.ArrayList<>();
                String[] bankFiles = {"exam/reasoning_analogy_classification_40.json",
                    "exam/reasoning_number_series_40.json",
                    "exam/reasoning_direction_blood_relations_40.json",
                    "exam/reasoning_coding_syllogism_40.json",
                    "exam/reasoning_mixed_logic_40.json"};
                for (String bankFile : bankFiles) {
                    try (InputStream input = getAssets().open(bankFile)) {
                        byte[] bytes = new byte[input.available()];
                        int offset = 0;
                        while (offset < bytes.length) {
                            int count = input.read(bytes, offset, bytes.length - offset);
                            if (count < 0) break;
                            offset += count;
                        }
                        JSONObject bank = new JSONObject(new String(bytes, "UTF-8"));
                        JSONArray items = bank.getJSONArray("questions");
                        for (int index = 0; index < items.length(); index++) {
                            JSONObject item = items.getJSONObject(index);
                            String questionEn = item.getString("question");
                            String questionHi = item.optString("questionHi", "");
                            loadedQuestions.add(questionHi.isEmpty() || questionHi.equals(questionEn) ? questionEn : questionEn + "\nहिंदी: " + questionHi);
                            JSONArray choices = item.getJSONArray("options");
                            String[] choiceArray = new String[choices.length()];
                            for (int option = 0; option < choices.length(); option++) {
                                String optionEn = choices.getString(option);
                                String optionHi = item.optJSONArray("optionsHi") == null ? "" : item.optJSONArray("optionsHi").optString(option, "");
                                choiceArray[option] = optionHi.isEmpty() || optionHi.equals(optionEn) ? optionEn : optionEn + " — " + optionHi;
                            }
                            loadedOptions.add(choiceArray);
                            loadedAnswers.add(item.getInt("answerIndex"));
                            loadedExplanations.add(item.getString("explanationHi"));
                        }
                    }
                }
                if (!loadedQuestions.isEmpty()) {
                    questions = loadedQuestions.toArray(new String[0]);
                    options = loadedOptions.toArray(new String[0][]);
                    answers = new int[loadedAnswers.size()];
                    explanations = loadedExplanations.toArray(new String[0]);
                    for (int index = 0; index < loadedAnswers.size(); index++) {
                        answers[index] = loadedAnswers.get(index);
                    }
                }
            } catch (Exception error) {
                Toast.makeText(this, "Reasoning प्रश्न बैंक नहीं खुल पाया: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
                return;
            }
        }

        // Keep the question bank extensible: each subject can grow from the
        // starter set to the required 200-question curriculum without a UI rewrite.
        if (questions.length == 0 || options.length != questions.length
                || answers.length != questions.length || explanations.length != questions.length) {
            Toast.makeText(this, "इस विषय की प्रश्न-सूची में त्रुटि है।", Toast.LENGTH_LONG).show();
            return;
        }
        for (int i = 0; i < questions.length; i++) {
            if (options[i] == null || options[i].length < 2
                    || answers[i] < 0 || answers[i] >= options[i].length
                    || explanations[i] == null || explanations[i].trim().isEmpty()) {
                Toast.makeText(this, "प्रश्न " + (i + 1) + " में उत्तर या विकल्प की त्रुटि है।",
                        Toast.LENGTH_LONG).show();
                return;
            }
        }
        addCard(label("इस अभ्यास में " + questions.length
                + " प्रश्न हैं। हर प्रश्न का उत्तर चुनें।", 14, MUTED, false));
        final int[] answerKey = answers;
        final String[][] optionText = options;
        final String[] explanationText = explanations;
        for (int q = 0; q < questions.length; q++) {
            final int questionIndex = q;
            LinearLayout questionCard = vertical();
            questionCard.addView(label("प्रश्न " + (q + 1) + " / " + questions.length, 11, PURPLE, true));
            space(questionCard, 7);
            questionCard.addView(label(questions[q], 17, DARK, true));
            space(questionCard, 10);
            TextView feedback = label("अपना उत्तर चुनें।", 13, MUTED, false);
            for (int j = 0; j < options[q].length; j++) {
                final int optionIndex = j;
                TextView choice = actionButton(options[q][j], PALE, DARK);
                LinearLayout.LayoutParams choiceParams = params(-1, -2);
                choiceParams.bottomMargin = dp(7);
                questionCard.addView(choice, choiceParams);
                choice.setOnClickListener(v -> {
                    if (optionIndex == answerKey[questionIndex]) {
                        feedback.setText("बिल्कुल सही! " + explanationText[questionIndex]);
                        feedback.setTextColor(GREEN);
                    } else {
                        feedback.setText("यह सही उत्तर नहीं है। सही उत्तर: "
                                 + optionText[questionIndex][answerKey[questionIndex]] + ". "
                                + explanationText[questionIndex]);
                        feedback.setTextColor(RED);
                    }
                    for (int k = 0; k < questionCard.getChildCount(); k++) {
                        android.view.View child = questionCard.getChildAt(k);
                        if (child instanceof TextView && child != feedback) child.setEnabled(false);
                    }
                });
            }
            questionCard.addView(feedback);
            addCard(questionCard);
        }
    }

    private void startCompetitiveMockTest() {
        if (mockTimer != null) mockTimer.cancel();
        final String[] subjects = {
            "English","English","English","English","English",
            "Reasoning","Reasoning","Reasoning","Reasoning","Reasoning",
            "Maths","Maths","Maths","Maths","Maths",
            "General Awareness","General Awareness","General Awareness","General Awareness","General Awareness",
            "English","Reasoning","Maths","General Awareness","English"
        };
        final String[] questions = {
            "Choose the correct sentence.",
            "What is the synonym of 'rapid'?",
            "Choose the correct article: He is ___ honest man.",
            "Choose the antonym of 'ancient'.",
            "Choose the correctly spelt word.",
            "Find the next number: 2, 4, 8, 16, __.",
            "If CAT is coded as DBU, how is DOG coded?",
            "Choose the odd one out: 3, 5, 7, 9.",
            "A is taller than B. B is taller than C. Who is shortest?",
            "Find the next letter: A, C, E, G, __.",
            "What is 20% of 250?",
            "Simplify the ratio 12:18.",
            "The average of 10, 20 and 30 is:",
            "A book costs ₹80. What is its cost after a 10% discount?",
            "If 5 pens cost ₹50, what is the cost of 8 pens?",
            "Which is the largest planet in our solar system?",
            "How many houses are there in the Parliament of India?",
            "What is the capital of Uttar Pradesh?",
            "Which gas do plants absorb during photosynthesis?",
            "The Constitution of India came into effect on:",
            "Choose the correct plural of 'child'.",
            "Which number is different: 16, 25, 36, 48?",
            "A train travels 60 km in 1 hour. How far in 3 hours at same speed?",
            "Which is the national animal of India?",
            "Choose the correct form: They ___ playing cricket."
        };
        final String[][] options = {
            {"She go to school.","She goes to school.","She going school.","She gone school."},
            {"Slow","Quick","Weak","Late"},
            {"a","an","the","no article"},
            {"Old","Historic","Modern","Past"},
            {" recieve","receive","receeve","receve"},
            {"18","24","32","64"},
            {"EPH","CNG","FQI","DOG"},
            {"3","5","7","9"},
            {"A","B","C","Cannot say"},
            {"H","I","J","K"},
            {"25","40","50","75"},
            {"2:3","3:2","4:9","6:9"},
            {"15","20","25","30"},
            {"₹70","₹72","₹74","₹78"},
            {"₹60","₹70","₹80","₹100"},
            {"Earth","Mars","Jupiter","Venus"},
            {"One","Two","Three","Four"},
            {"Agra","Lucknow","Kanpur","Varanasi"},
            {"Oxygen","Carbon dioxide","Nitrogen","Hydrogen"},
            {"15 August 1947","26 January 1950","2 October 1950","26 November 1949"},
            {"Childs","Childes","Children","Childrens"},
            {"16","25","36","48"},
            {"120 km","150 km","180 km","200 km"},
            {"Lion","Bengal tiger","Elephant","Leopard"},
            {"is","am","are","be"}
        };
        final int[] correct = {1,1,1,2,1,2,0,3,2,2,2,0,1,1,2,2,1,1,1,1,2,3,2,1,2};
        final String[] explanations = {
            "He/She/It के साथ Simple Present में verb में s/es लगता है: goes.",
            "Rapid का अर्थ fast या quick होता है.",
            "Honest में h silent है, इसलिए vowel sound से पहले 'an' आता है.",
            "Ancient का opposite modern है.",
            "सही spelling receive है: i before e, except after c.",
            "हर बार संख्या दोगुनी हो रही है: 16 × 2 = 32.",
            "हर अक्षर एक आगे बढ़ता है: D→E, O→P, G→H; इसलिए EPH.",
            "3, 5 और 7 prime हैं; 9 prime नहीं है.",
            "C सबसे छोटा है क्योंकि A > B > C.",
            "एक अक्षर छोड़कर अगला: A, C, E, G, I.",
            "250 का 20% = 250 × 20/100 = 50.",
            "12:18 को 6 से भाग देने पर 2:3.",
            "(10 + 20 + 30) ÷ 3 = 20.",
            "10% of ₹80 = ₹8; ₹80 − ₹8 = ₹72.",
            "एक पेन ₹10 का है; 8 पेन ₹80 के होंगे.",
            "Jupiter हमारे सौरमंडल का सबसे बड़ा ग्रह है.",
            "भारतीय संसद के दो सदन हैं: लोकसभा और राज्यसभा.",
            "उत्तर प्रदेश की राजधानी लखनऊ है.",
            "प्रकाश संश्लेषण में पौधे carbon dioxide लेते हैं.",
            "संविधान 26 जनवरी 1950 को लागू हुआ.",
            "Child का plural Children है.",
            "16, 25, 36 पूर्ण वर्ग हैं; 48 पूर्ण वर्ग नहीं है.",
            "60 km प्रति घंटे × 3 घंटे = 180 km.",
            "भारत का राष्ट्रीय पशु बंगाल टाइगर है.",
            "They के साथ are आता है: They are playing."
        };
        final int[] selected = new int[questions.length];
        java.util.Arrays.fill(selected, -1);
        final int[] current = {0};
        final int[] secondsLeft = {15 * 60};
        makeScreen("Timed Mock Test", "25 प्रश्न · 15 मिनट · सभी विषय", 2);
        LinearLayout timerCard = vertical();
        timerCard.setBackground(rounded(PALE, 18));
        timerCard.setPadding(dp(15), dp(13), dp(15), dp(13));
        TextView timerText = label("TIME LEFT · 15:00", 17, PURPLE, true);
        timerCard.addView(timerText);
        space(timerCard, 7);
        android.widget.ProgressBar progress = new android.widget.ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        progress.setMax(questions.length);
        timerCard.addView(progress, params(-1, dp(7)));
        body.addView(timerCard, params(-1, -2));

        LinearLayout questionCard = vertical();
        questionCard.setPadding(dp(17), dp(17), dp(17), dp(17));
        questionCard.setBackground(rounded(Color.WHITE, 20));
        LinearLayout.LayoutParams qc = params(-1, -2);
        qc.topMargin = dp(13);
        body.addView(questionCard, qc);

        TextView subject = label("", 11, PURPLE, true);
        TextView number = label("", 13, MUTED, true);
        TextView question = label("", 19, DARK, true);
        TextView explanation = label("", 13, MUTED, false);
        TextView[] answerViews = new TextView[4];
        for (int i = 0; i < 4; i++) {
            answerViews[i] = actionButton("", PALE, DARK);
            LinearLayout.LayoutParams ap = params(-1, -2);
            ap.topMargin = dp(8);
            questionCard.addView(answerViews[i], ap);
        }
        questionCard.addView(subject);
        questionCard.addView(number);
        questionCard.addView(question);
        // Move headings before the options for a clear question layout.
        questionCard.removeView(subject);
        questionCard.removeView(number);
        questionCard.removeView(question);
        questionCard.addView(subject, 0);
        questionCard.addView(number, 1);
        questionCard.addView(question, 2);
        questionCard.addView(explanation);
        TextView next = actionButton("Next question  →", PURPLE, Color.WHITE);
        LinearLayout.LayoutParams np = params(-1, -2);
        np.topMargin = dp(12);
        questionCard.addView(next, np);

        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            int q = current[0];
            subject.setText(subjects[q].toUpperCase(Locale.ROOT));
            number.setText("QUESTION " + (q + 1) + " OF " + questions.length);
            question.setText(questions[q]);
            explanation.setText(selected[q] == -1 ? "एक उत्तर चुनें।" : explanations[q]);
            explanation.setTextColor(MUTED);
            for (int j = 0; j < 4; j++) {
                final int choice = j;
                answerViews[j].setText((char)('A' + j) + ".  " + options[q][j]);
                answerViews[j].setBackground(rounded(selected[q] == j ? PALE : Color.rgb(247,248,252), 13));
                answerViews[j].setOnClickListener(v -> {
                    selected[q] = choice;
                    explanation.setText(choice == correct[q]
                            ? "सही उत्तर! " + explanations[q]
                            : "सही उत्तर: " + options[q][correct[q]] + ". " + explanations[q]);
                    explanation.setTextColor(choice == correct[q] ? GREEN : RED);
                    for (int k = 0; k < 4; k++)
                        answerViews[k].setBackground(rounded(k == correct[q] ? Color.rgb(225,247,237)
                                : (k == choice ? Color.rgb(255,232,233) : Color.rgb(247,248,252)), 13));
                });
            }
            progress.setProgress(q);
            next.setText(q == questions.length - 1 ? "Submit test  ✓" : "Next question  →");
        };
        render[0].run();
        next.setOnClickListener(v -> {
            if (current[0] == questions.length - 1) {
                finishCompetitiveMockTest(selected, correct, subjects, explanations);
            } else {
                current[0]++;
                render[0].run();
            }
        });
        mockTimer = new CountDownTimer(15 * 60 * 1000L, 1000L) {
            @Override public void onTick(long millisUntilFinished) {
                secondsLeft[0] = (int)(millisUntilFinished / 1000L);
                timerText.setText(String.format(Locale.US, "TIME LEFT · %02d:%02d",
                        secondsLeft[0] / 60, secondsLeft[0] % 60));
            }
            @Override public void onFinish() {
                finishCompetitiveMockTest(selected, correct, subjects, explanations);
            }
        }.start();
    }

    private void finishCompetitiveMockTest(int[] selected, int[] correct,
            String[] subjects, String[] explanations) {
        if (mockTimer != null) {
            mockTimer.cancel();
            mockTimer = null;
        }
        int score = 0, attempted = 0;
        java.util.HashMap<String, int[]> breakdown = new java.util.HashMap<>();
        for (int i = 0; i < selected.length; i++) {
            if (selected[i] != -1) attempted++;
            if (selected[i] == correct[i]) score++;
            int[] counts = breakdown.get(subjects[i]);
            if (counts == null) { counts = new int[2]; breakdown.put(subjects[i], counts); }
            if (selected[i] == correct[i]) counts[0]++;
            counts[1]++;
        }
        int wrong = attempted - score;
        prefs.edit().putInt("mock_tests_completed", prefs.getInt("mock_tests_completed", 0) + 1)
                .putInt("mock_last_score", score).apply();
        makeScreen("Mock Test Report", "आपके 25 प्रश्नों के टेस्ट का परिणाम", 2);
        LinearLayout summary = vertical();
        summary.setBackground(gradient(Color.rgb(37, 42, 82), Color.rgb(75, 66, 165), 22));
        summary.setPadding(dp(18), dp(18), dp(18), dp(18));
        summary.addView(label("YOUR SCORE", 11, Color.rgb(226,226,255), true));
        space(summary, 8);
        summary.addView(label(score + " / " + selected.length, 32, Color.WHITE, true));
        summary.addView(label("सही उत्तर · " + score + "     गलत · " + wrong
                + "     छोड़े · " + (selected.length - attempted), 13, Color.WHITE, false));
        summary.addView(label("Accuracy · " + Math.round(score * 100f / selected.length) + "%",
                14, Color.WHITE, true));
        LinearLayout.LayoutParams summaryParams = params(-1, -2);
        summaryParams.bottomMargin = dp(14);
        body.addView(summary, summaryParams);
        LinearLayout report = vertical();
        report.addView(label("SUBJECT-WISE PERFORMANCE", 11, PURPLE, true));
        for (String key : new String[]{"English","Reasoning","Maths","General Awareness"}) {
            int[] counts = breakdown.get(key);
            if (counts != null) {
                space(report, 9);
                report.addView(label(key + " · " + counts[0] + " / " + counts[1]
                        + " correct", 15, DARK, true));
                report.addView(label(counts[0] < Math.max(1, counts[1] / 2)
                        ? "इस विषय पर और अभ्यास करें।" : "अच्छा काम! नियमित अभ्यास जारी रखें।",
                        12, MUTED, false));
            }
        }
        addCard(report);
        LinearLayout review = vertical();
        review.addView(label("REVIEW YOUR ANSWERS", 11, PURPLE, true));
        for (int i = 0; i < selected.length; i++) {
            if (selected[i] != correct[i]) {
                space(review, 10);
                review.addView(label((i + 1) + ". " + questionsForReview[i], 14, DARK, true));
                review.addView(label("सही उत्तर: " + answerForReview[i], 13, GREEN, true));
                review.addView(label(explanationsForReview[i], 12, MUTED, false));
            }
        }
        if (score == selected.length) review.addView(label("शानदार! सभी उत्तर सही हैं।", 14, GREEN, true));
        if (attempted == selected.length && score == 0) review.addView(label("गलतियों की समीक्षा करें और फिर से प्रयास करें।", 13, MUTED, false));
        addCard(review);
        TextView retry = actionButton("Retake mock test  ↻", PURPLE, Color.WHITE);
        body.addView(retry, params(-1, -2));
        retry.setOnClickListener(v -> startCompetitiveMockTest());
    }

    private void showCompetitiveExamZone() {
        makeScreen("Competitive Exam Zone", "सरकारी नौकरी की तैयारी के लिए अभ्यास।", 2);
        LinearLayout intro = vertical();
        intro.addView(label("अपनी परीक्षा की तैयारी व्यवस्थित करें", 19, DARK, true));
        space(intro, 6);
        intro.addView(label("SSC, Banking, Railway, Police और State-level परीक्षाओं के लिए विषयवार अभ्यास।",
                13, MUTED, false));
        addCard(intro);

        String target = prefs.getString("exam_target", "SSC / सामान्य प्रतियोगी परीक्षा");
        LinearLayout goal = vertical();
        goal.addView(label("YOUR TARGET EXAM", 10, PURPLE, true));
        space(goal, 8);
        String[] targets = {"SSC / सामान्य प्रतियोगी परीक्षा", "Banking", "Railway",
                "Police / Defence", "UPSC / State PCS", "अन्य State Exams"};
        android.widget.Spinner spinner = new android.widget.Spinner(this);
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, targets);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        int selected = 0;
        for (int i = 0; i < targets.length; i++) if (targets[i].equals(target)) selected = i;
        spinner.setSelection(selected);
        goal.addView(spinner, params(-1, dp(50)));
        TextView saveGoal = actionButton("Save my exam target", PURPLE, Color.WHITE);
        LinearLayout.LayoutParams saveParams = params(-1, -2);
        saveParams.topMargin = dp(10);
        goal.addView(saveGoal, saveParams);
        saveGoal.setOnClickListener(v -> {
            prefs.edit().putString("exam_target", String.valueOf(spinner.getSelectedItem())).apply();
            Toast.makeText(this, "आपकी परीक्षा का लक्ष्य सेव हो गया।", Toast.LENGTH_SHORT).show();
        });
        addCard(goal);

        String[] subjects = {"English Language", "Reasoning", "Quantitative Aptitude",
                "General Awareness"};
        String[] descriptions = {
                "Grammar, vocabulary, comprehension और error spotting",
                "Series, analogy, coding-decoding और logical puzzles",
                "प्रतिशत, अनुपात, औसत, समय और गणितीय सवाल",
                "इतिहास, भूगोल, संविधान और सामान्य विज्ञान"
        };
        String[] icons = {"📘", "🧠", "🔢", "🌍"};
        for (int i = 0; i < subjects.length; i++) {
            LinearLayout card = vertical();
            LinearLayout row = horizontal();
            TextView icon = label(icons[i], 24, PURPLE, true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(rounded(PALE, 14));
            row.addView(icon, params(dp(48), dp(48)));
            LinearLayout details = vertical();
            details.setPadding(dp(12), 0, 0, 0);
            details.addView(label(subjects[i], 17, DARK, true));
            space(details, 4);
            details.addView(label(descriptions[i], 12, MUTED, false));
            row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(row);
            final String subjectName = subjects[i];
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> showExamSubjectPractice(subjectName));
            addCard(card);
        }

        LinearLayout studyBooks = vertical();
        studyBooks.setBackground(rounded(Color.rgb(238, 240, 255), 18));
        studyBooks.setPadding(dp(16), dp(16), dp(16), dp(16));
        studyBooks.addView(label("📚 SUBJECT-WISE NOTES & PDF", 11, PURPLE, true));
        space(studyBooks, 6);
        studyBooks.addView(label("हर विषय की हिंदी Study Book खोलें और PDF डाउनलोड करें।",
                14, DARK, true));
        space(studyBooks, 10);
        TextView englishNotes = actionButton("📄 English Language Notes + PDF", Color.WHITE, PURPLE);
        studyBooks.addView(englishNotes);
        englishNotes.setOnClickListener(v -> showStudyBook("English Language"));
        space(studyBooks, 8);
        TextView reasoningNotes = actionButton("📄 Reasoning Notes + PDF", Color.WHITE, PURPLE);
        studyBooks.addView(reasoningNotes);
        reasoningNotes.setOnClickListener(v -> showStudyBook("Reasoning"));
        space(studyBooks, 8);
        TextView mathsNotes = actionButton("📄 Maths Notes + PDF", Color.WHITE, PURPLE);
        studyBooks.addView(mathsNotes);
        mathsNotes.setOnClickListener(v -> showStudyBook("Maths"));
        space(studyBooks, 8);
        TextView gaNotes = actionButton("📄 General Awareness Notes + PDF", Color.WHITE, PURPLE);
        studyBooks.addView(gaNotes);
        gaNotes.setOnClickListener(v -> showStudyBook("General Awareness"));
        LinearLayout.LayoutParams booksParams = params(-1, -2);
        booksParams.bottomMargin = dp(14);
        body.addView(studyBooks, booksParams);

        LinearLayout quiz = vertical();
        quiz.addView(label("QUICK PRACTICE · ENGLISH", 10, PURPLE, true));
        space(quiz, 8);
        quiz.addView(label("Choose the grammatically correct sentence:", 17, DARK, true));
        space(quiz, 10);
        TextView result = label("हर सवाल का जवाब चुनें।", 13, MUTED, false);
        String[] options = {"She go to school every day.",
                "She goes to school every day.",
                "She going to school every day."};
        for (int i = 0; i < options.length; i++) {
            final boolean correct = i == 1;
            TextView option = actionButton(options[i], PALE, DARK);
            LinearLayout.LayoutParams p = params(-1, -2);
            p.bottomMargin = dp(8);
            quiz.addView(option, p);
            option.setOnClickListener(v -> {
                if (correct) {
                    result.setText("सही जवाब! ‘She’ के साथ ‘goes’ आता है।");
                    result.setTextColor(GREEN);
                    prefs.edit().putInt("exam_english_correct",
                            prefs.getInt("exam_english_correct", 0) + 1).apply();
                } else {
                    result.setText("फिर कोशिश करें। सही जवाब: She goes to school every day.");
                    result.setTextColor(RED);
                }
            });
        }
        quiz.addView(result);
        addCard(quiz);

        LinearLayout mock = vertical();
        mock.setBackground(gradient(Color.rgb(37, 42, 82), Color.rgb(75, 66, 165), 22));
        mock.setPadding(dp(18), dp(18), dp(18), dp(18));
        mock.addView(label("FULL-LENGTH PRACTICE", 10, Color.rgb(226,226,255), true));
        space(mock, 7);
        mock.addView(label("25 Questions · 15 Minutes", 19, Color.WHITE, true));
        space(mock, 5);
        mock.addView(label("English, Reasoning, Maths और General Awareness का timed mock test दें।",
                13, Color.rgb(235,235,255), false));
        space(mock, 12);
        TextView startMock = actionButton("Start Mock Test  →", Color.WHITE, PURPLE);
        mock.addView(startMock);
        startMock.setOnClickListener(v -> startCompetitiveMockTest());
        LinearLayout.LayoutParams mockParams = params(-1, -2);
        mockParams.bottomMargin = dp(14);
        body.addView(mock, mockParams);

        LinearLayout planner = vertical();
        planner.addView(label("DAILY EXAM STUDY PLAN", 10, PURPLE, true));
        space(planner, 7);
        planner.addView(label("आज का सुझाव: English 20 मिनट · Reasoning 20 मिनट · Maths 20 मिनट · General Awareness 15 मिनट।",
                14, DARK, true));
        space(planner, 6);
        planner.addView(label("यह शुरुआती नमूना टाइमटेबल है। अपनी परीक्षा और उपलब्ध समय के अनुसार बदलें।",
                12, MUTED, false));
        addCard(planner);

        LinearLayout note = vertical();
        note.addView(label("IMPORTANT", 10, PURPLE, true));
        space(note, 6);
        note.addView(label("यह शुरुआती अभ्यास सामग्री है, आधिकारिक प्रश्नपत्र या नवीनतम Current Affairs नहीं। परीक्षा की अधिसूचना, पाठ्यक्रम और तारीखें संबंधित आधिकारिक वेबसाइट से जाँचें।",
                12, MUTED, false));
        addCard(note);
    }

    private void showStudyCentre() {
        makeScreen("Smart Study Centre", "सीखें · याद करें · अपना टेस्ट दें।", 2);

        LinearLayout intro = vertical();
        intro.addView(label("आपका छोटा Daily Study Plan", 19, DARK, true));
        space(intro, 6);
        intro.addView(label("रोज़ 10 मिनट: 3 नए शब्द, 1 छोटा quiz और 1 बोलने का अभ्यास।",
                13, MUTED, false));
        addCard(intro);

        String[] words = {"Apple", "Beautiful", "Brave", "Book", "Friend",
                "Happy", "School", "Water", "Family", "Thank you"};
        String[] meanings = {"सेब", "सुंदर", "बहादुर", "किताब", "दोस्त",
                "खुश", "स्कूल", "पानी", "परिवार", "धन्यवाद"};
        final int[] cardIndex = {prefs.getInt("flashcard_index", 0) % words.length};
        LinearLayout flash = vertical();
        flash.setBackground(gradient(Color.rgb(42, 45, 86), Color.rgb(79, 68, 177), 22));
        flash.setPadding(dp(18), dp(18), dp(18), dp(18));
        flash.addView(label("VOCABULARY FLASHCARDS", 10, Color.rgb(220, 220, 255), true));
        space(flash, 12);
        TextView word = label(words[cardIndex[0]], 28, Color.WHITE, true);
        word.setGravity(Gravity.CENTER);
        flash.addView(word, params(-1, dp(66)));
        TextView meaning = label("अर्थ देखने के लिए नीचे दबाएँ", 16, Color.WHITE, false);
        meaning.setGravity(Gravity.CENTER);
        flash.addView(meaning, params(-1, dp(48)));
        TextView reveal = actionButton("Show Hindi meaning", Color.WHITE, PURPLE);
        flash.addView(reveal);
        reveal.setOnClickListener(v -> meaning.setText(meaningFor(words, meanings, cardIndex[0])));
        TextView listenWord = actionButton("🔊  Listen to pronunciation", Color.WHITE, PURPLE);
        LinearLayout.LayoutParams listenParams = params(-1, -2);
        listenParams.topMargin = dp(9);
        flash.addView(listenWord, listenParams);
        listenWord.setOnClickListener(v -> {
            if (ttsReady && tts != null) {
                tts.speak(words[cardIndex[0]], TextToSpeech.QUEUE_FLUSH, null,
                        "vocabulary_word_" + cardIndex[0]);
            } else {
                Toast.makeText(this, "English India voice उपलब्ध नहीं है। फोन की Text-to-Speech सेटिंग में English voice डाउनलोड करें।",
                        Toast.LENGTH_LONG).show();
            }
        });
        TextView nextWord = actionButton("Next word  →", PALE, PURPLE);
        LinearLayout.LayoutParams nextWordParams = params(-1, -2);
        nextWordParams.topMargin = dp(9);
        flash.addView(nextWord, nextWordParams);
        nextWord.setOnClickListener(v -> {
            cardIndex[0] = (cardIndex[0] + 1) % words.length;
            prefs.edit().putInt("flashcard_index", cardIndex[0]).apply();
            word.setText(words[cardIndex[0]]);
            meaning.setText("अर्थ देखने के लिए नीचे दबाएँ");
        });
        LinearLayout.LayoutParams flashParams = params(-1, -2);
        flashParams.bottomMargin = dp(14);
        body.addView(flash, flashParams);

        LinearLayout quiz = vertical();
        quiz.addView(label("DAILY MINI QUIZ", 10, PURPLE, true));
        space(quiz, 8);
        quiz.addView(label("‘Apple’ का सही हिंदी अर्थ क्या है?", 18, DARK, true));
        space(quiz, 10);
        TextView quizResult = label("एक उत्तर चुनें।", 13, MUTED, false);
        String[] choices = {"सेब", "किताब", "पानी"};
        for (int i = 0; i < choices.length; i++) {
            final boolean correct = i == 0;
            TextView option = actionButton(choices[i], PALE, DARK);
            LinearLayout.LayoutParams optionParams = params(-1, -2);
            optionParams.bottomMargin = dp(8);
            quiz.addView(option, optionParams);
            option.setOnClickListener(v -> {
                if (correct) {
                    quizResult.setText("बहुत अच्छे! Apple का अर्थ सेब है। ⭐");
                    quizResult.setTextColor(GREEN);
                    prefs.edit().putInt("quiz_correct",
                            prefs.getInt("quiz_correct", 0) + 1).apply();
                } else {
                    quizResult.setText("फिर कोशिश करें। सही उत्तर है: सेब।");
                    quizResult.setTextColor(RED);
                }
            });
        }
        quiz.addView(quizResult);
        addCard(quiz);

        LinearLayout speak = vertical();
        speak.addView(label("SPEAKING CHALLENGE", 10, PURPLE, true));
        space(speak, 7);
        speak.addView(label("आज बोलें: “The sun is bright today.”", 18, DARK, true));
        space(speak, 5);
        speak.addView(label("अर्थ: आज सूरज चमक रहा है।", 14, MUTED, false));
        space(speak, 11);
        TextView listen = actionButton("▶  Listen to the sentence", PURPLE, Color.WHITE);
        speak.addView(listen);
        listen.setOnClickListener(v -> {
            if (ttsReady && tts != null) {
                tts.speak("The sun is bright today.", TextToSpeech.QUEUE_FLUSH, null, "daily_speaking_challenge");
            } else {
                Toast.makeText(this, "फोन में English India voice उपलब्ध नहीं है।",
                        Toast.LENGTH_LONG).show();
            }
        });
        TextView practise = actionButton("Practise speaking  →", DARK, Color.WHITE);
        LinearLayout.LayoutParams practiseParams = params(-1, -2);
        practiseParams.topMargin = dp(9);
        speak.addView(practise, practiseParams);
        practise.setOnClickListener(v -> {
            sentenceIndex = 21;
            heard = "";
            lastScore = -1;
            showPractice();
        });
        addCard(speak);

        LinearLayout grammar = vertical();
        grammar.addView(label("GRAMMAR QUICK FIX", 10, PURPLE, true));
        space(grammar, 7);
        grammar.addView(label("Choose the correct sentence:", 17, DARK, true));
        space(grammar, 9);
        TextView grammarResult = label("एक सही उत्तर चुनें।", 13, MUTED, false);
        String[] grammarOptions = {"He don't like tea.", "He doesn't like tea.", "He not like tea."};
        for (int i = 0; i < grammarOptions.length; i++) {
            final boolean correct = i == 1;
            TextView option = actionButton(grammarOptions[i], PALE, DARK);
            LinearLayout.LayoutParams op = params(-1, -2);
            op.bottomMargin = dp(8);
            grammar.addView(option, op);
            option.setOnClickListener(v -> {
                grammarResult.setText(correct
                        ? "सही! He/She/It के साथ doesn't + base verb आता है."
                        : "सही उत्तर: He doesn't like tea. यहाँ doesn't के बाद like आएगा.");
                grammarResult.setTextColor(correct ? GREEN : RED);
                if (correct) prefs.edit().putInt("grammar_correct",
                        prefs.getInt("grammar_correct", 0) + 1).apply();
            });
        }
        grammar.addView(grammarResult);
        addCard(grammar);

        LinearLayout spelling = vertical();
        spelling.addView(label("SPELLING CHALLENGE", 10, PURPLE, true));
        space(spelling, 7);
        spelling.addView(label("Choose the correct spelling:", 17, DARK, true));
        space(spelling, 9);
        TextView spellingResult = label("सही spelling चुनें।", 13, MUTED, false);
        String[] spellingOptions = {"Beautifull", "Beutiful", "Beautiful"};
        for (int i = 0; i < spellingOptions.length; i++) {
            final boolean correct = i == 2;
            TextView option = actionButton(spellingOptions[i], PALE, DARK);
            LinearLayout.LayoutParams op = params(-1, -2);
            op.bottomMargin = dp(8);
            spelling.addView(option, op);
            option.setOnClickListener(v -> {
                spellingResult.setText(correct ? "बहुत अच्छे! सही spelling Beautiful है."
                        : "फिर कोशिश करें। सही spelling Beautiful है.");
                spellingResult.setTextColor(correct ? GREEN : RED);
                if (correct) prefs.edit().putInt("spelling_correct",
                        prefs.getInt("spelling_correct", 0) + 1).apply();
            });
        }
        spelling.addView(spellingResult);
        addCard(spelling);

        LinearLayout planner = vertical();
        planner.addView(label("MY DAILY STUDY PLANNER", 10, PURPLE, true));
        space(planner, 7);
        planner.addView(label("आज के छोटे लक्ष्य पूरे करें:", 16, DARK, true));
        String todayKey = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        if (!todayKey.equals(prefs.getString("daily_task_date", ""))) {
            android.content.SharedPreferences.Editor reset = prefs.edit()
                    .putString("daily_task_date", todayKey).putInt("daily_tasks_done", 0);
            for (int i = 0; i < 4; i++) reset.putBoolean("daily_task_" + i, false);
            reset.apply();
        }
        String[] dailyTasks = {"10 नए शब्द पढ़ें", "5 मिनट English बोलें",
                "Grammar का एक अभ्यास करें", "एक छोटा Quiz पूरा करें"};
        int completedTasks = 0;
        for (int i = 0; i < dailyTasks.length; i++) {
            final int taskIndex = i;
            android.widget.CheckBox check = new android.widget.CheckBox(this);
            check.setText(dailyTasks[i]);
            check.setTextColor(DARK);
            check.setTextSize(14);
            boolean wasDone = prefs.getBoolean("daily_task_" + i, false);
            check.setChecked(wasDone);
            if (wasDone) completedTasks++;
            check.setOnCheckedChangeListener((button, checked) -> {
                prefs.edit().putBoolean("daily_task_" + taskIndex, checked).apply();
                int done = 0;
                for (int j = 0; j < 4; j++) {
                    if (prefs.getBoolean("daily_task_" + j, false)) done++;
                }
                prefs.edit().putInt("daily_tasks_done", done).apply();
            });
            planner.addView(check);
        }
        prefs.edit().putInt("daily_tasks_done", completedTasks).apply();
        addCard(planner);

        LinearLayout parentNote = vertical();
        parentNote.addView(label("PARENT CORNER", 10, PURPLE, true));
        space(parentNote, 6);
        parentNote.addView(label("आज पूरे किए गए Study Tasks: "
                + prefs.getInt("daily_tasks_done", 0) + " / 4", 15, DARK, true));
        space(parentNote, 5);
        parentNote.addView(label("Mock Tests: " + prefs.getInt("mock_tests_completed", 0)
                + " · पिछला Mock Score: " + prefs.getInt("mock_last_score", 0) + " / 25",
                13, MUTED, false));
        space(parentNote, 6);
        parentNote.addView(label("बच्चे की पढ़ाई में मदद करें। खरीद या भुगतान का निर्णय माता-पिता / अभिभावक की अनुमति से होना चाहिए।",
                12, MUTED, false));
        addCard(parentNote);
    }

    private String meaningFor(String[] words, String[] meanings, int index) {
        return words[index] + " = " + meanings[index];
    }

    private void showProfile() {
        makeScreen("Your profile", "आपकी learning progress", 3);
        LinearLayout welcome = vertical();
        welcome.addView(label("Welcome, learner! 👋", 20, DARK, true));
        space(welcome, 7);
        welcome.addView(label("रोज़ practice करें और अपनी progress देखें।", 14, MUTED, false));
        addCard(welcome);

        int xp = prefs.getInt("xp", 0);
        int words = prefs.getInt("words", 0);
        int sessions = prefs.getInt("sessions", 0);
        int weeklyWords = getWeeklyWords();

        LinearLayout weekly = vertical();
        weekly.addView(label("THIS WEEK'S GOAL", 10, PURPLE, true));
        space(weekly, 8);
        LinearLayout weeklyHeader = horizontal();
        weeklyHeader.addView(label("Words recognized", 15, DARK, true));
        View weeklySpacer = new View(this);
        weeklyHeader.addView(weeklySpacer, new LinearLayout.LayoutParams(0, 1, 1));
        weeklyHeader.addView(label(weeklyWords + " / 50", 14, PURPLE, true));
        weekly.addView(weeklyHeader);
        space(weekly, 9);
        android.widget.ProgressBar weeklyBar = new android.widget.ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        weeklyBar.setMax(50);
        weeklyBar.setProgress(Math.min(50, weeklyWords));
        weekly.addView(weeklyBar, params(-1, dp(9)));
        space(weekly, 7);
        weekly.addView(label("यह गिनती बोलने पर फोन द्वारा पहचाने गए शब्दों की है; गलत पहचाने गए शब्द भी इसमें जुड़ सकते हैं। हर सप्ताह 50 शब्द बोलने का लक्ष्य रखें।",
                12, MUTED, false));
        addCard(weekly);

        LinearLayout stats = vertical();
        stats.addView(label("YOUR LEARNING SUMMARY", 10, PURPLE, true));
        space(stats, 12);
        LinearLayout firstRow = horizontal();
        firstRow.addView(statBox(xp + " XP", "Total experience"),
                new LinearLayout.LayoutParams(0, -2, 1));
        View firstGap = new View(this);
        firstRow.addView(firstGap, params(dp(10), 1));
        firstRow.addView(statBox(String.valueOf(words), "Words recognized"),
                new LinearLayout.LayoutParams(0, -2, 1));
        stats.addView(firstRow);
        space(stats, 10);
        stats.addView(statBox(String.valueOf(sessions), "Speaking attempts"));
        addCard(stats);
    }

    private void openCoach() {
        try {
            startActivity(new Intent(this, ChatCoachActivity.class));
        } catch (Exception e) {
            Toast.makeText(this,
                    "AI conversation activity अभी project में connect नहीं है।",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openLiveCoach() {
        try {
            startActivity(new Intent(this, LiveCoachActivity.class));
        } catch (Exception e) {
            Toast.makeText(this,
                    "Live Speaking अभी उपलब्ध नहीं है।",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
