package io.github.soloog.smartian.bitmaps;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

/** Full-image mosaic using a small bitmap enlarged with nearest-neighbor sampling. */
public class BitmapMosaicView extends View {
    private final Paint paint = new Paint();
    private final Rect destination = new Rect();
    private Bitmap thumbnail;

    public BitmapMosaicView(Context context) {
        this(context, null);
    }

    public BitmapMosaicView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setBitmap(Bitmap source) {
        if (source == null) {
            thumbnail = null;
        } else {
            Bitmap readable = BitmapUtil.softwareBitmap(source);
            try {
                thumbnail = Bitmap.createBitmap(Math.max(1, source.getWidth() / 28),
                        Math.max(1, source.getHeight() / 28), Bitmap.Config.ARGB_8888);
                Rect small = new Rect(0, 0, thumbnail.getWidth(), thumbnail.getHeight());
                new Canvas(thumbnail).drawBitmap(readable, null, small, paint);
            } finally {
                if (readable != source) readable.recycle();
            }
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (thumbnail == null) return;
        destination.set(0, 0, getWidth(), getHeight());
        canvas.drawBitmap(thumbnail, null, destination, paint);
    }
}
