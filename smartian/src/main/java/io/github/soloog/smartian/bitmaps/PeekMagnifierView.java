package io.github.soloog.smartian.bitmaps;

import android.content.Context;
import android.util.AttributeSet;

/** A fixed lens that previews the image under the touch point. */
public final class PeekMagnifierView extends MagnifierView {
    public PeekMagnifierView(Context context) {
        this(context, null);
    }

    public PeekMagnifierView(Context context, AttributeSet attrs) {
        super(context, attrs, true);
    }
}
