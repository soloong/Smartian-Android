package io.github.soloog.smartian;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(16), dp(20), dp(20));
        content.setBackgroundColor(Color.WHITE);

        TextView title = addText(content, "Smartian-Android", 27);
        title.setTextColor(0xff173047);
        addText(content, "Glyph outlines", 20);
        addText(content, "Watch the stroke move through each contour, including the holes in the letters.", 15);

        GlyphOutlineView outline = new GlyphOutlineView(this);
        outline.setContentDescription("Animated outlines of the word Android");
        content.addView(outline, new LinearLayout.LayoutParams(-1, dp(128)));
        Button replay = new Button(this);
        replay.setText("Replay outline");
        replay.setOnClickListener(view -> outline.replay());
        content.addView(replay);

        addText(content, "Bitmap processing", 20);
        addText(content, "Compare the same source image across four operations.", 15);
        BitmapLabView bitmapLab = new BitmapLabView(this);
        bitmapLab.setContentDescription("Original bitmap, brightness, grayscale and Otsu threshold");
        content.addView(bitmapLab, new LinearLayout.LayoutParams(-1, dp(267)));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
    }

    private TextView addText(LinearLayout parent, String text, int textSize) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(textSize);
        view.setTextColor(0xff33475b);
        view.setPadding(0, dp(5), 0, dp(5));
        parent.addView(view);
        return view;
    }

    private int dp(float amount) {
        return Math.round(amount * getResources().getDisplayMetrics().density);
    }
}
