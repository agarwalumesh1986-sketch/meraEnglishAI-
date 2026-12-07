package com.meraenglishai.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class SpeakingCoursePdfActivity extends Activity {
    private PdfRenderer renderer;
    private ParcelFileDescriptor descriptor;
    private int pageIndex = 0;
    private ImageView pageImage;
    private TextView pageLabel;
    private Button previousButton, nextButton;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            File pdfFile = new File(getCacheDir(), "speaking_course.pdf");
            if (!pdfFile.exists() || pdfFile.length() == 0) {
                try (InputStream in = getAssets().open("speaking_course.pdf");
                     FileOutputStream out = new FileOutputStream(pdfFile)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                }
            }
            descriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
            renderer = new PdfRenderer(descriptor);
            if (renderer.getPageCount() == 0) throw new IllegalStateException("PDF has no pages");
            buildReader();
            renderPage();
        } catch (Exception error) {
            Toast.makeText(this, "Speaking Course PDF नहीं खुल सकी: " + error.getMessage(),
                    Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void buildReader() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(246, 247, 255));
        root.setPadding(16, 12, 16, 12);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("English Speaking Course");
        title.setTextColor(Color.rgb(25, 29, 55));
        title.setTextSize(19);
        title.setTypeface(null, 1);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        Button close = new Button(this);
        close.setText("Back");
        close.setOnClickListener(v -> finish());
        header.addView(close);
        root.addView(header);

        pageLabel = new TextView(this);
        pageLabel.setTextColor(Color.rgb(91, 83, 235));
        pageLabel.setGravity(Gravity.CENTER);
        pageLabel.setPadding(0, 8, 0, 8);
        root.addView(pageLabel);

        ScrollView scroll = new ScrollView(this);
        pageImage = new ImageView(this);
        pageImage.setAdjustViewBounds(true);
        pageImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        pageImage.setBackgroundColor(Color.WHITE);
        scroll.addView(pageImage, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        previousButton = new Button(this);
        previousButton.setText("← Previous");
        previousButton.setOnClickListener(v -> {
            if (pageIndex > 0) { pageIndex--; renderPage(); }
        });
        nextButton = new Button(this);
        nextButton.setText("Next →");
        nextButton.setOnClickListener(v -> {
            if (renderer != null && pageIndex < renderer.getPageCount() - 1) {
                pageIndex++;
                renderPage();
            }
        });
        controls.addView(previousButton, new LinearLayout.LayoutParams(0, -2, 1));
        controls.addView(nextButton, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(controls);
        setContentView(root);
    }

    private void renderPage() {
        if (renderer == null) return;
        PdfRenderer.Page page = renderer.openPage(pageIndex);
        try {
            int availableWidth = Math.max(400, getResources().getDisplayMetrics().widthPixels
                    - getResources().getDisplayMetrics().densityDpi / 2);
            float scale = Math.min(2.0f, availableWidth / (float) page.getWidth());
            int width = Math.max(1, Math.round(page.getWidth() * scale));
            int height = Math.max(1, Math.round(page.getHeight() * scale));
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.eraseColor(Color.WHITE);
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            pageImage.setImageBitmap(bitmap);
            pageLabel.setText("Page " + (pageIndex + 1) + " of " + renderer.getPageCount());
            previousButton.setEnabled(pageIndex > 0);
            nextButton.setEnabled(pageIndex < renderer.getPageCount() - 1);
        } finally {
            page.close();
        }
    }

    @Override protected void onDestroy() {
        if (renderer != null) renderer.close();
        if (descriptor != null) {
            try { descriptor.close(); } catch (Exception ignored) { }
        }
        super.onDestroy();
    }
}
