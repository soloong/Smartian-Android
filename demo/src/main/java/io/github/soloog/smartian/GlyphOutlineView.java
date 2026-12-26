package io.github.soloog.smartian;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.LinearInterpolator;

final class GlyphOutlineView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path glyphs = new Path();
    private final Path drawn = new Path();
    private final PathMeasure measure = new PathMeasure();
    private float totalLength;
    private float progress = 1f;
    private ValueAnimator animator;

    GlyphOutlineView(Context context) {
        super(context);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        glyphs.reset();
        totalLength = 0;
        if (width == 0 || height == 0) {
            return;
        }
        String text = "Android";
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextSize(height * 0.55f);
        if (paint.measureText(text) > width * 0.9f) {
            paint.setTextSize(paint.getTextSize() * width * 0.9f / paint.measureText(text));
        }
        paint.getTextPath(text, 0, text.length(), 0, 0, glyphs);
        RectF bounds = new RectF();
        glyphs.computeBounds(bounds, true);
        glyphs.offset(width / 2f - bounds.centerX(), height / 2f - bounds.centerY());
        measure.setPath(glyphs, false);
        do {
            totalLength += measure.getLength();
        } while (measure.nextContour());
    }

    void replay() {
        stopAnimator();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2200);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xffeef6fd);
        drawn.reset();
        float remaining = progress * totalLength;
        measure.setPath(glyphs, false);
        while (remaining > 0f) {
            float length = measure.getLength();
            measure.getSegment(0, Math.min(remaining, length), drawn, true);
            remaining -= length;
            if (!measure.nextContour()) {
                break;
            }
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * getResources().getDisplayMetrics().density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0xff1767a2);
        canvas.drawPath(drawn, paint);
    }

    @Override
    protected void onDetachedFromWindow() {
        stopAnimator();
        super.onDetachedFromWindow();
    }

    private void stopAnimator() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }
}
