package com.meraenglishai.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Locale;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Toast;
import org.json.JSONObject;

public class LiveCoachActivity extends Activity {
    private EditText backendInput, codeInput;
    private WebView webView;
    private String backendUrl = "https://mera-english-ai-coach-api.onrender.com", appCode = "";
    private static final int MIC_PERMISSION = 401;
    private static final int SPEECH_REQUEST = 402;
    private PermissionRequest pendingAudioRequest;
    private TextToSpeech coachTts;
    private boolean coachTtsReady = false;
    private String pendingCoachSpeech = "";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        backendUrl = getSharedPreferences("mera_ai", MODE_PRIVATE).getString("backend_url", "https://mera-english-ai-coach-api.onrender.com");
        appCode = getSharedPreferences("mera_ai", MODE_PRIVATE).getString("app_access_code", "");
        coachTts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && coachTts != null) {
                int language = coachTts.setLanguage(new Locale("en", "IN"));
                if (language == TextToSpeech.LANG_MISSING_DATA || language == TextToSpeech.LANG_NOT_SUPPORTED)
                    coachTts.setLanguage(Locale.US);
                coachTts.setSpeechRate(0.90f);
                coachTtsReady = true;
                if (!pendingCoachSpeech.isEmpty()) speakCoachText(pendingCoachSpeech);
            }
        });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(246,247,255));
        root.setPadding(16, 12, 16, 8);

        TextView title = new TextView(this);
        title.setText("Coach Mia · Live Speaking");
        title.setTextColor(Color.rgb(25,29,55));
        title.setTextSize(22);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("AI English practice. Your speech is recognized and sent to Coach Mia. Free mode shows a portrait with chat replies; live talking-avatar video is not enabled.");
        note.setTextColor(Color.rgb(105,110,135));
        note.setTextSize(12);
        note.setPadding(0, 4, 0, 8);
        root.addView(note);

        // Keep technical backend credentials out of the normal customer screen.
        // They remain available in a collapsed maintenance section for setup/support.
        LinearLayout settingsPanel = new LinearLayout(this);
        settingsPanel.setOrientation(LinearLayout.VERTICAL);
        settingsPanel.setVisibility(android.view.View.GONE);

        backendInput = new EditText(this);
        backendInput.setSingleLine(true);
        backendInput.setTextSize(14);
        backendInput.setHint("Your HTTPS backend URL");
        backendInput.setText(backendUrl);
        settingsPanel.addView(backendInput, new LinearLayout.LayoutParams(-1, -2));

        codeInput = new EditText(this);
        codeInput.setSingleLine(true);
        codeInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        codeInput.setTextSize(14);
        codeInput.setHint("App access code (from backend setup)");
        codeInput.setText(appCode);
        settingsPanel.addView(codeInput, new LinearLayout.LayoutParams(-1, -2));

        Button save = new Button(this);
        save.setText("Save backend settings");
        settingsPanel.addView(save);
        save.setOnClickListener(v -> saveSettings(true));

        Button settingsToggle = new Button(this);
        settingsToggle.setText("⚙ Technical settings");
        settingsToggle.setAllCaps(false);
        settingsToggle.setTextSize(12);
        settingsToggle.setOnClickListener(v -> {
            boolean show = settingsPanel.getVisibility() != android.view.View.VISIBLE;
            settingsPanel.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
            settingsToggle.setText(show ? "✕ Hide technical settings" : "⚙ Technical settings");
        });
        root.addView(settingsToggle, new LinearLayout.LayoutParams(-1, -2));
        root.addView(settingsPanel, new LinearLayout.LayoutParams(-1, -2));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(246,247,255));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        webView.addJavascriptInterface(new ConfigBridge(), "CoachConfig");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(PermissionRequest request) {
                runOnUiThread(() -> {
                    boolean audio = false;
                    for (String resource : request.getResources()) {
                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) audio = true;
                    }
                    if (!audio) {
                        request.deny();
                        return;
                    }
                    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
                    } else {
                        // Keep the WebView request pending while Android displays its runtime
                        // permission dialog. Denying it immediately breaks getUserMedia().
                        if (pendingAudioRequest != null) pendingAudioRequest.deny();
                        pendingAudioRequest = request;
                        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MIC_PERMISSION);
                    }
                });
            }
        });
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        // Request microphone access only when the user starts a live session.
        // This avoids racing the initial Android permission dialog against WebView
        // onPermissionRequest/getUserMedia().
        webView.loadUrl(backendUrl + "/coach");
    }

    private void saveSettings(boolean reload) {
        backendUrl = backendInput.getText().toString().trim().replaceAll("/+$", "");
        appCode = codeInput.getText().toString().trim();
        if (!backendUrl.startsWith("https://")) {
            Toast.makeText(this, "Backend URL https:// से शुरू होना चाहिए।", Toast.LENGTH_LONG).show();
            return;
        }
        if (appCode.isEmpty()) {
            Toast.makeText(this, "Backend का App access code डालें।", Toast.LENGTH_LONG).show();
            return;
        }
        getSharedPreferences("mera_ai", MODE_PRIVATE).edit()
            .putString("backend_url", backendUrl)
            .putString("app_access_code", appCode).apply();
        Toast.makeText(this, "Settings सेव हो गईं।", Toast.LENGTH_SHORT).show();
        if (reload && webView != null) webView.reload();
    }

    private class ConfigBridge {
        @JavascriptInterface public String getConfig() {
            try {
                JSONObject config = new JSONObject();
                config.put("backendUrl", backendUrl);
                config.put("appCode", appCode);
                return config.toString();
            } catch (Exception e) { return "{}"; }
        }
        @JavascriptInterface public void speakText(String text) {
            if (text == null) return;
            String clean = text.trim();
            if (clean.isEmpty()) return;
            runOnUiThread(() -> {
                if (coachTtsReady && coachTts != null) {
                    coachTts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "coach-mia-reply");
                } else {
                    pendingCoachSpeech = clean;
                }
            });
        }
        @JavascriptInterface public void stopSpeaking() {
            runOnUiThread(() -> { if (coachTts != null) coachTts.stop(); pendingCoachSpeech = ""; });
        }
        @JavascriptInterface public void requestMicPermission() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MIC_PERMISSION);
            });
        }
        @JavascriptInterface public void startNativeSpeechRecognition() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MIC_PERMISSION);
                    Toast.makeText(LiveCoachActivity.this, "Microphone permission दें, फिर Speak दोबारा दबाएँ।", Toast.LENGTH_LONG).show();
                    return;
                }
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.forLanguageTag("en-IN").toLanguageTag());
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in English");
                try { startActivityForResult(intent, SPEECH_REQUEST); }
                catch (Exception e) { sendSpeechError("इस फोन में speech recognition service उपलब्ध नहीं है।"); }
            });
        }
    }

    private void speakCoachText(String text) {
        if (coachTtsReady && coachTts != null && text != null && !text.trim().isEmpty())
            coachTts.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, null, "coach-mia-reply");
    }

    private void sendSpeechError(String message) {
        if (webView != null) webView.post(() ->
            webView.evaluateJavascript("window.onNativeSpeechError && window.onNativeSpeechError(" + JSONObject.quote(message) + ")", null));
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SPEECH_REQUEST) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty() && webView != null) {
                    String spoken = matches.get(0);
                    webView.evaluateJavascript("window.onNativeSpeechResult && window.onNativeSpeechResult(" + JSONObject.quote(spoken) + ")", null);
                } else sendSpeechError("आवाज़ समझ नहीं आई। फिर से बोलें।");
            } else sendSpeechError("Speech recognition रद्द हुआ। फिर कोशिश करें।");
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == MIC_PERMISSION) {
            boolean granted = results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED
                    && checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
            if (pendingAudioRequest != null) {
                if (granted) {
                    pendingAudioRequest.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
                } else {
                    pendingAudioRequest.deny();
                }
                pendingAudioRequest = null;
            }
            if (!granted) {
                Toast.makeText(this, "Live speaking के लिए microphone permission जरूरी है।", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override protected void onDestroy() {
        if (pendingAudioRequest != null) {
            pendingAudioRequest.deny();
            pendingAudioRequest = null;
        }
        if (webView != null) { webView.loadUrl("about:blank"); webView.destroy(); }
        if (coachTts != null) { coachTts.stop(); coachTts.shutdown(); coachTts = null; }
        super.onDestroy();
    }
}
