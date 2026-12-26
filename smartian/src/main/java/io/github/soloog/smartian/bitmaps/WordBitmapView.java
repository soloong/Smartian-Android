package io.github.soloog.smartian.bitmaps;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/** Colors a reusable character grid from the latest caller-supplied video frame. */
public final class WordBitmapView extends View {
    private static final String GLYPHS = "0123456789ABCDEF";
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private final float cellWidth;
    private final float cellHeight;
    private final float baseline;
    private Bitmap frame;
    private BitmapShader shader;

    public WordBitmapView(Context context) {
        this(context, null);
    }

    public WordBitmapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setTypeface(android.graphics.Typeface.MONOSPACE);
        paint.setTextSize(12f * getResources().getDisplayMetrics().scaledDensity);
        cellWidth = paint.measureText("M") * 1.2f;
        Paint.FontMetrics metrics = paint.getFontMetrics();
        cellHeight = metrics.descent - metrics.ascent;
        baseline = -metrics.ascent;
    }

    /** Call on the UI thread. The frame remains caller-owned and valid until replaced. */
    public void queueInputBitmap(Bitmap bitmap) {
        frame = bitmap;
        shader = bitmap == null ? null : new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        updateShader();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        updateShader();
    }

    private void updateShader() {
        if (frame == null || shader == null || getWidth() == 0 || getHeight() == 0) return;
        matrix.setScale(getWidth() / (float) frame.getWidth(), getHeight() / (float) frame.getHeight());
        shader.setLocalMatrix(matrix);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (frame == null || frame.isRecycled() || (!canvas.isHardwareAccelerated()
                && android.os.Build.VERSION.SDK_INT >= 26 && frame.getConfig() == Bitmap.Config.HARDWARE)) return;
        paint.setShader(shader);
        int index = 0;
        for (float y = baseline; y < getHeight(); y += cellHeight) {
            for (float x = 0; x < getWidth(); x += cellWidth) {
                int glyph = index++ % GLYPHS.length();
                canvas.drawText(GLYPHS, glyph, glyph + 1, x, y, paint);
            }
        }
        paint.setShader(null);
    }
}
