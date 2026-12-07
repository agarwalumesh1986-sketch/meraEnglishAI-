package com.meraenglishai.app;

import android.app.Activity;
import android.content.Intent;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private final int purple = Color.rgb(91,83,235);
    private final int dark = Color.rgb(25,29,55);
    private final int muted = Color.rgb(112,117,145);

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        showHome();
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        return t;
    }

    private TextView action(String value, int background, int foreground) {
        TextView t = text(value, 16, foreground, true);
        t.setBackground(shape(background, 18));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    private void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        root.setBackgroundColor(Color.rgb(246,247,255));

        TextView brand = text("MERA ENGLISH AI", 13, purple, true);
        root.addView(brand);
        TextView title = text("Learn to speak English\nwith confidence", 26, dark, true);
        title.setPadding(dp(8), dp(10), dp(8), dp(8));
        root.addView(title);
        TextView intro = text("आपकी अपनी AI English Teacher — Coach Mia", 15, muted, false);
        root.addView(intro);

        TextView teacher = action("🎓  AI ENGLISH TEACHER · COACH MIA", purple, Color.WHITE);
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(-1, -2);
        p1.topMargin = dp(28);
        root.addView(teacher, p1);
        teacher.setOnClickListener(v -> {
            try {
                startActivity(new Intent(this, ChatCoachActivity.class));
            } catch (Exception e) {
                Toast.makeText(this, "AI Teacher अभी नहीं खुल सकीं।", Toast.LENGTH_LONG).show();
            }
        });

        TextView live = action("🎙  Live Speaking Practice", dark, Color.WHITE);
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(-1, -2);
        p2.topMargin = dp(12);
        root.addView(live, p2);
        live.setOnClickListener(v -> {
            try {
                startActivity(new Intent(this, LiveCoachActivity.class));
            } catch (Exception e) {
                Toast.makeText(this, "Live Speaking अभी उपलब्ध नहीं है।", Toast.LENGTH_LONG).show();
            }
        });

        TextView pdf = action("📘  English Speaking Course PDF", Color.WHITE, purple);
        pdf.setBackground(shape(Color.WHITE, 18));
        pdf.setElevation(dp(2));
        LinearLayout.LayoutParams p3 = new LinearLayout.LayoutParams(-1, -2);
        p3.topMargin = dp(12);
        root.addView(pdf, p3);
        pdf.setOnClickListener(v -> openSpeakingCourse());

        TextView note = text("सिर्फ दो सुविधाएँ: AI English Teacher और English Speaking Course.", 13, muted, false);
        LinearLayout.LayoutParams p4 = new LinearLayout.LayoutParams(-1, -2);
        p4.topMargin = dp(28);
        root.addView(note, p4);

        setContentView(root);
    }

    private void openSpeakingCourse() {
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(this, "PDF खोलने के लिए Android 10 या नया संस्करण चाहिए।", Toast.LENGTH_LONG).show();
            return;
        }
        Uri uri = null;
        try (InputStream input = getAssets().open("study_books/Complete_English_Speaking_Course.pdf")) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, "Mera_English_AI_English_Speaking_Course.pdf");
            values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            values.put(MediaStore.Downloads.RELATIVE_PATH, "Download/Mera English AI");
            values.put(MediaStore.Downloads.IS_PENDING, 1);
            uri = getContentResolver().insert(
                MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values);
            if (uri == null) throw new IllegalStateException("Cannot create PDF download");
            try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IllegalStateException("Cannot write PDF");
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            }
            values.clear();
            values.put(MediaStore.Downloads.IS_PENDING, 0);
            getContentResolver().update(uri, values, null, null);
            Intent open = new Intent(Intent.ACTION_VIEW);
            open.setDataAndType(uri, "application/pdf");
            open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(open, "Speaking Course PDF खोलें"));
        } catch (Exception e) {
            Toast.makeText(this,
                "Speaking Course PDF अभी APK में शामिल नहीं है। PDF जोड़ने के बाद यह बटन काम करेगा।",
                Toast.LENGTH_LONG).show();
        }
    }
}
