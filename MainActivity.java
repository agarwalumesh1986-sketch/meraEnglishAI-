package com.meraenglishai.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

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
        showHome();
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
        button.setBackground(rounded(background, 16));
        button.setClickable(true);
        button.setFocusable(true);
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
        space(resultCard, 8);
        feedbackView = label(heard.isEmpty()
                ? "पहले sentence सुनें, फिर अपनी आवाज़ बोलकर रिकॉर्ड करें।"
                : feedbackText(), 14, feedbackColor(), false);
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
        body.addView(label("हर स्तर में सुनने, बोलने और अभ्यास के लिए 4 prompts हैं।",
                13, MUTED, false));
        space(body, 12);

        String[][] lessons = {
                {"A1 · BEGINNER", "Greetings & introductions", "बुनियादी अभिवादन और परिचय",
                        "4 guided speaking prompts", "👋", "0"},
                {"A2 · ELEMENTARY", "Daily conversations", "रोज़मर्रा की बातचीत",
                        "4 practical speaking prompts", "💬", "4"},
                {"B1 · INTERMEDIATE", "Speak at work", "काम और ऑफिस में अंग्रेज़ी",
                        "4 workplace speaking prompts", "💼", "8"},
                {"B2 · UPPER", "Confident conversations", "आत्मविश्वास के साथ बातचीत",
                        "4 fluency speaking prompts", "🎯", "12"}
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
            start.setOnClickListener(v -> {
                sentenceIndex = Integer.parseInt(lesson[5]);
                heard = "";
                lastScore = -1;
                showPractice();
            });
            addCard(card);
        }
    }

    private void showKidsZone() {
        makeScreen("Kids English Zone", "खेल-खेल में आसान अंग्रेज़ी सीखें।", 2);
        LinearLayout intro = vertical();
        intro.addView(label("Hello, young learner! 👋", 20, DARK, true));
        space(intro, 7);
        intro.addView(label("हर वाक्य पहले सुनें, फिर बोलकर अभ्यास करें। यहाँ छोटे और आसान वाक्य दिए गए हैं।",
                14, MUTED, false));
        addCard(intro);

        String[] topics = {"अपना परिचय", "फल और पसंद", "रंग और खिलौने", "स्कूल", "दोस्ती",
                "मौसम", "गिनती", "धन्यवाद"};
        String[] icons = {"👋", "🍎", "🔴", "🎒", "🧒", "☀️", "🔢", "⭐"};
        for (int i = 0; i < topics.length; i++) {
            final int index = 16 + i;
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
            card.addView(label(english[index], 17, DARK, true));
            space(card, 5);
            card.addView(label(hindi[index], 13, MUTED, false));
            TextView start = actionButton("Listen and practise  →", PURPLE, Color.WHITE);
            LinearLayout.LayoutParams p = params(-1, -2);
            p.topMargin = dp(12);
            card.addView(start, p);
            start.setOnClickListener(v -> {
                sentenceIndex = index;
                heard = "";
                lastScore = -1;
                showPractice();
            });
            addCard(card);
        }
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
            addCard(card);
        }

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
                tts.speak("I am happy.", TextToSpeech.QUEUE_FLUSH, null, "daily_speaking_challenge");
            } else {
                Toast.makeText(this, "फोन में English India voice उपलब्ध नहीं है।",
                        Toast.LENGTH_LONG).show();
            }
        });
        TextView practise = actionButton("Practise speaking  →", DARK, Color.WHITE);
        LinearLayout practiseParams = params(-1, -2);
        practiseParams.topMargin = dp(9);
        speak.addView(practise, practiseParams);
        practise.setOnClickListener(v -> {
            sentenceIndex = 21;
            heard = "";
            lastScore = -1;
            showPractice();
        });
        addCard(speak);

        LinearLayout parentNote = vertical();
        parentNote.addView(label("PARENT CORNER", 10, PURPLE, true));
        space(parentNote, 6);
        parentNote.addView(label("बच्चे की पढ़ाई में मदद करें। सब्सक्रिप्शन या भुगतान का निर्णय केवल माता-पिता / अभिभावक की अनुमति से होना चाहिए।",
                13, MUTED, false));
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
        weeklyHeader.addView(label("Words practiced", 15, DARK, true));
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
        weekly.addView(label("हर सप्ताह 50 शब्दों का अभ्यास करने का लक्ष्य रखें।",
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
        firstRow.addView(statBox(String.valueOf(words), "Words practiced"),
                new LinearLayout.LayoutParams(0, -2, 1));
        stats.addView(firstRow);
        space(stats, 10);
        stats.addView(statBox(String.valueOf(sessions), "Practice sessions"));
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
