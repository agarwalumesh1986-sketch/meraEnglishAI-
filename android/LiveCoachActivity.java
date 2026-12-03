package com.meraenglishai.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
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
    private PermissionRequest pendingAudioRequest;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        backendUrl = getSharedPreferences("mera_ai", MODE_PRIVATE).getString("backend_url", "https://mera-english-ai-coach-api.onrender.com");
        appCode = getSharedPreferences("mera_ai", MODE_PRIVATE).getString("app_access_code", "");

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
        note.setText("Real-time AI voice practice. Coach Mia is an AI-generated teacher.");
        note.setTextColor(Color.rgb(105,110,135));
        note.setTextSize(12);
        note.setPadding(0, 4, 0, 8);
        root.addView(note);

        backendInput = new EditText(this);
        backendInput.setSingleLine(true);
        backendInput.setTextSize(14);
        backendInput.setHint("Your HTTPS backend URL");
        backendInput.setText(backendUrl);
        root.addView(backendInput, new LinearLayout.LayoutParams(-1, -2));

        codeInput = new EditText(this);
        codeInput.setSingleLine(true);
        codeInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        codeInput.setTextSize(14);
        codeInput.setHint("App access code (from backend setup)");
        codeInput.setText(appCode);
        root.addView(codeInput, new LinearLayout.LayoutParams(-1, -2));

        Button save = new Button(this);
        save.setText("Save backend settings");
        root.addView(save);
        save.setOnClickListener(v -> saveSettings(true));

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
        webView.loadUrl("file:///android_asset/live_coach.html");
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
        @JavascriptInterface public void requestMicPermission() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MIC_PERMISSION);
            });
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
        super.onDestroy();
    }
}
