package io.github.soloog.smartian.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

/** Staggered dots or an arc from articles/animation/loading-effects.md. */
public class LoadingView extends View {
    public static final int LINE_STYLE_DOT = 0;
    public static final int LINE_STYLE_ARC = 1;

    private static final int DOTS = 5;
    private static final float PERIOD_MS = 1500f;
    private static final long DELAY_MS = 100L;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final float density;
    private int lineStyle = LINE_STYLE_DOT;
    private long start;

    public LoadingView(Context context) {
        this(context, null);
    }

    public LoadingView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LoadingView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        density = getResources().getDisplayMetrics().density;
        paint.setColor(0xff1767a2);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setLineStyle(int style) {
        if (style != LINE_STYLE_DOT && style != LINE_STYLE_ARC) {
            throw new IllegalArgumentException("Unknown loading line style");
        }
        lineStyle = style;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        start = SystemClock.uptimeMillis();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float radius = Math.min(getWidth(), getHeight()) * 0.36f;
        if (radius <= 0f) return;
        float x = getWidth() / 2f;
        float y = getHeight() / 2f;
        long elapsed = SystemClock.uptimeMillis() - start;
        if (lineStyle == LINE_STYLE_ARC) {
            float head = angle(elapsed, 0);
            float tail = angle(elapsed, DOTS - 1);
            oval.set(x - radius, y - radius, x + radius, y + radius);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3f * density);
            canvas.drawArc(oval, tail, (head - tail + 360f) % 360f, false, paint);
        } else {
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < DOTS; i++) {
                double angle = Math.toRadians(angle(elapsed, i));
                canvas.drawCircle(x + (float) Math.cos(angle) * radius,
                        y + (float) Math.sin(angle) * radius, 4f * density, paint);
            }
        }
        if (isShown()) postInvalidateOnAnimation();
    }

    private static float angle(long elapsed, int position) {
        float phase = Math.max(0L, elapsed - position * DELAY_MS) % PERIOD_MS / PERIOD_MS;
        return (0.5f - (float) Math.cos(phase * Math.PI) / 2f) * 360f - position * 12f;
    }
}
