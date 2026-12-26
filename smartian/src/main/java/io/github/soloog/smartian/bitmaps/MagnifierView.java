package io.github.soloog.smartian.bitmaps;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** Shared shader and touch handling for two lens positions. */
abstract class MagnifierView extends View {
    private final boolean fixedLens;
    private final Matrix transform = new Matrix();
    private final RectF destination = new RectF();
    private final Paint imagePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint lensPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private Bitmap bitmap;
    private BitmapShader shader;
    private float touchX;
    private float touchY;

    MagnifierView(Context context, AttributeSet attributes, boolean fixedLens) {
        super(context, attributes);
        this.fixedLens = fixedLens;
        setClickable(true);
        lensPaint.setColor(Color.WHITE);
    }

    /** Supplies a caller-owned image. Passing null clears it. */
    public final void setBitmap(Bitmap image) {
        bitmap = image;
        shader = image == null ? null : new BitmapShader(image, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        touchX = width / 2f;
        touchY = height / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (bitmap == null || bitmap.isRecycled() || getWidth() == 0 || getHeight() == 0) return;
        if (!canvas.isHardwareAccelerated() && android.os.Build.VERSION.SDK_INT >= 26
                && bitmap.getConfig() == Bitmap.Config.HARDWARE) return;
        destination.set(0, 0, getWidth(), getHeight());
        canvas.drawBitmap(bitmap, null, destination, imagePaint);
        float lensX = fixedLens ? getWidth() * 0.75f : touchX;
        float lensY = fixedLens ? getHeight() * 0.25f : touchY;
        float radius = Math.min(getWidth(), getHeight()) * 0.18f;
        float zoom = 1.6f;
        transform.setScale(zoom * getWidth() / bitmap.getWidth(), zoom * getHeight() / bitmap.getHeight());
        transform.postTranslate(lensX - zoom * touchX, lensY - zoom * touchY);
        shader.setLocalMatrix(transform);
        canvas.drawCircle(lensX, lensY, radius + 2f, lensPaint);
        lensPaint.setShader(shader);
        canvas.drawCircle(lensX, lensY, radius, lensPaint);
        lensPaint.setShader(null);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                touchX = Math.max(0, Math.min(getWidth(), event.getX()));
                touchY = Math.max(0, Math.min(getHeight(), event.getY()));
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
