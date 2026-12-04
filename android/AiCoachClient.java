// Android Java helper: sends requests to your own HTTPS backend.
package com.meraenglishai.app;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class AiCoachClient {
  public interface Callback { void onSuccess(String reply); void onError(String message); }
  private AiCoachClient() {}

  public static void send(String baseUrl, String appCode, String message, JSONArray history, Callback callback) {
    sendTo(baseUrl, appCode, "/api/coach/chat", "message", message, history, callback);
  }
  public static void checkGrammar(String baseUrl, String appCode, String text, Callback callback) {
    sendTo(baseUrl, appCode, "/api/coach/grammar", "text", text, null, callback);
  }
  private static void sendTo(String baseUrl, String appCode, String endpoint, String field, String message, JSONArray history, Callback callback) {
    new Thread(() -> {
      HttpURLConnection connection = null;
      try {
        String base = baseUrl == null ? "" : baseUrl.trim().replaceAll("/+$","");
        if (!base.startsWith("https://")) throw new IllegalArgumentException("Backend URL must start with https://");
        if (appCode == null || appCode.trim().isEmpty()) throw new IllegalArgumentException("पहले App access code सेव करें।");
        URL url = new URL(base + endpoint);
        connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(45000);
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type","application/json; charset=utf-8");
        connection.setRequestProperty("x-app-code",appCode.trim());
        JSONObject body = new JSONObject();
        body.put("message",message);
        body.put("history",history == null ? new JSONArray() : history);
        byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
        try (OutputStream out = connection.getOutputStream()) { out.write(bytes); }
        int code = connection.getResponseCode();
        InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))) {
          String line; while ((line=reader.readLine()) != null) result.append(line);
        }
        JSONObject json = new JSONObject(result.toString());
        if (code >= 200 && code < 300) callback.onSuccess(json.optString("reply",""));
        else callback.onError(json.optString("error","Server request failed (HTTP "+code+")."));
      } catch (Exception e) {
        callback.onError(e.getMessage() == null ? "Could not connect to AI coach server." : e.getMessage());
      } finally { if (connection != null) connection.disconnect(); }
    }).start();
  }
}
