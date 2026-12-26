package io.github.soloog.smartian.views;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.text.Layout;
import android.util.AttributeSet;
import android.widget.TextView;

/** Paragraph justification using the platform text layout, including Unicode shaping and spans. */
public class TextAlignTextView extends TextView {
    public TextAlignTextView(Context context) {
        this(context, null);
    }

    // Layout exposes the API 26 value; Lint lists its equivalent LineBreaker alias.
    @SuppressLint("WrongConstant")
    public TextAlignTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setJustificationMode(Layout.JUSTIFICATION_MODE_INTER_WORD);
        }
    }
}
