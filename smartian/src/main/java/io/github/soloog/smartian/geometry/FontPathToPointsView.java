package io.github.soloog.smartian.geometry;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import java.util.ArrayList;
import java.util.List;

/** Animated points sampled along glyph contours. See articles/geometry/text-outline-animation.md. */
public final class FontPathToPointsView extends View {
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private float[] points = new float[0];
    private String text = "母亲节快乐";
    private ValueAnimator animator;
    private float progress = 1f;

    public FontPathToPointsView(Context context) {
        this(context, null);
    }

    public FontPathToPointsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        pointPaint.setColor(0xff1767a2);
        pointPaint.setStrokeCap(Paint.Cap.ROUND);
        pointPaint.setStrokeWidth(3 * getResources().getDisplayMetrics().density);
    }

    public void setText(String text) {
        this.text = text == null ? "" : text;
        rebuild();
        invalidate();
    }

    public void replay() {
        stop();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2200);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(value -> {
            progress = (float) value.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        rebuild();
    }

    private void rebuild() {
        points = new float[0];
        if (text.isEmpty() || getWidth() == 0 || getHeight() == 0) return;
        textPaint.setTextSize(getHeight() * 0.65f);
        float width = textPaint.measureText(text);
        if (width > getWidth() * 0.9f) textPaint.setTextSize(textPaint.getTextSize() * getWidth() * 0.9f / width);
        Path path = new Path();
        textPaint.getTextPath(text, 0, text.length(), 0f, 0f, path);
        path.computeBounds(bounds, true);
        path.offset(getWidth() / 2f - bounds.centerX(), getHeight() / 2f - bounds.centerY());
        List<PointF> sampled = sample(path);
        points = new float[sampled.size() * 2];
        for (int i = 0; i < sampled.size(); i++) {
            points[i * 2] = sampled.get(i).x;
            points[i * 2 + 1] = sampled.get(i).y;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int count = (int) (points.length / 2 * progress) * 2;
        if (count > 0) canvas.drawPoints(points, 0, count, pointPaint);
    }

    public static List<PointF> textPathToPoints(String text, TextPaint paint) {
        Path path = new Path();
        paint.getTextPath(text, 0, text.length(), 0f, 0f, path);
        return sample(path);
    }

    private static List<PointF> sample(Path path) {
        PathMeasure measure = new PathMeasure(path, false);
        List<PointF> result = new ArrayList<>();
        float[] point = new float[2];
        do {
            float length = measure.getLength();
            for (float distance = 0f; distance < length; distance += 2f) {
                if (measure.getPosTan(distance, point, null)) result.add(new PointF(point[0], point[1]));
            }
        } while (measure.nextContour());
        return result;
    }

    @Override
    protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    private void stop() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }
}
