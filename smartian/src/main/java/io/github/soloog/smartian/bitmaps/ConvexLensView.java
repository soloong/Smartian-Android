package io.github.soloog.smartian.bitmaps;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** Radial mesh distortion from articles/bitmaps/convex-lens.md. */
public final class ConvexLensView extends View {
    private static final int CELLS = 40;
    private final float[] vertices = new float[(CELLS + 1) * (CELLS + 1) * 2];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private Bitmap bitmap;
    private float centerX;
    private float centerY;

    public ConvexLensView(Context context) {
        this(context, null);
    }

    public ConvexLensView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClickable(true);
    }

    /** Supplies the caller-owned source image. Passing null clears the effect. */
    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        centerX = width / 2f;
        centerY = height / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (bitmap == null || bitmap.isRecycled() || getWidth() == 0 || getHeight() == 0) return;
        float radius = Math.min(getWidth(), getHeight()) * 0.36f;
        int index = 0;
        for (int row = 0; row <= CELLS; row++) {
            float y = getHeight() * (row / (float) CELLS);
            for (int column = 0; column <= CELLS; column++) {
                float x = getWidth() * (column / (float) CELLS);
                float dx = x - centerX;
                float dy = y - centerY;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                float influence = Math.max(0f, 1f - distance / radius);
                float scale = 1f + 0.85f * influence * influence;
                vertices[index++] = centerX + dx * scale;
                vertices[index++] = centerY + dy * scale;
            }
        }
        canvas.drawBitmapMesh(bitmap, CELLS, CELLS, vertices, 0, null, 0, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                centerX = event.getX();
                centerY = event.getY();
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
