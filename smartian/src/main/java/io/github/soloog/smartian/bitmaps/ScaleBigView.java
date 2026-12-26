package io.github.soloog.smartian.bitmaps;

import android.content.Context;
import android.util.AttributeSet;

/** A BitmapShader lens centered on the touch point. */
public final class ScaleBigView extends MagnifierView {
    public ScaleBigView(Context context) {
        this(context, null);
    }

    public ScaleBigView(Context context, AttributeSet attrs) {
        super(context, attrs, false);
    }
}
