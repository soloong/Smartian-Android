package io.github.soloog.smartian.bitmaps;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

/** Samples a color per block within a source-image rectangle. */
public class MosaicView extends View {
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect region = new Rect();
    private final Rect destination = new Rect();
    private Bitmap source;
    private Bitmap mosaic;
    private int blockSize = 20;
    private boolean showMask;

    public MosaicView(Context context) {
        this(context, null);
    }

    public MosaicView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setBitmap(Bitmap bitmap) {
        source = bitmap;
        if (bitmap == null) region.setEmpty();
        else region.set(0, 0, bitmap.getWidth(), bitmap.getHeight());
        rebuild();
    }

    public void setRegion(Rect area) {
        region.set(area);
        rebuild();
    }

    public void setBlockSize(int pixels) {
        if (pixels < 1) throw new IllegalArgumentException("Block size must be positive");
        blockSize = pixels;
        rebuild();
    }

    public void openMask() {
        showMask = true;
        invalidate();
    }

    public void closeMask() {
        showMask = false;
        invalidate();
    }

    private void rebuild() {
        mosaic = null;
        if (source != null && !source.isRecycled()) {
            Rect bounds = new Rect(region);
            if (bounds.intersect(0, 0, source.getWidth(), source.getHeight())) {
                Bitmap readable = BitmapUtil.softwareBitmap(source);
                try {
                    mosaic = readable.copy(Bitmap.Config.ARGB_8888, true);
                    if (mosaic != null) {
                        Canvas canvas = new Canvas(mosaic);
                        Paint block = new Paint();
                        block.setXfermode(SRC);
                        for (int y = bounds.top; y < bounds.bottom;) {
                            int bottom = y + Math.min(blockSize, bounds.bottom - y);
                            for (int x = bounds.left; x < bounds.right;) {
                                int right = x + Math.min(blockSize, bounds.right - x);
                                block.setColor(readable.getPixel(x + (right - x) / 2, y + (bottom - y) / 2));
                                canvas.drawRect(x, y, right, bottom, block);
                                x = right;
                            }
                            y = bottom;
                        }
                    }
                } finally {
                    if (readable != source) readable.recycle();
                }
            }
        }
        invalidate();
    }

    private static final android.graphics.PorterDuffXfermode SRC =
            new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC);

    @Override
    protected void onDraw(Canvas canvas) {
        if (source == null || source.isRecycled()) return;
        destination.set(0, 0, getWidth(), getHeight());
        Bitmap image = showMask && mosaic != null ? mosaic : source;
        if (!canvas.isHardwareAccelerated() && android.os.Build.VERSION.SDK_INT >= 26
                && image.getConfig() == Bitmap.Config.HARDWARE) return;
        canvas.drawBitmap(image, null, destination, paint);
    }
}
