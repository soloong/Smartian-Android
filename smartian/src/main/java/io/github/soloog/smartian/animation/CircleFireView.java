package io.github.soloog.smartian.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import androidx.core.graphics.BlendModeCompat;
import androidx.core.graphics.PaintCompat;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.List;

import static android.graphics.Color.alpha;
import static android.graphics.Color.blue;
import static android.graphics.Color.green;
import static android.graphics.Color.red;

// Adapted from articles/animation/flame-particles.md.
public class CircleFireView extends View {
    private TextPaint mPaint;
    private DisplayMetrics mDM;

    public CircleFireView(Context context) {
        this(context, null);
    }

    public CircleFireView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClickable(true);
        mDM = getResources().getDisplayMetrics();
        initPaint();
    }

    private void initPaint() {
        //否则提供给外部纹理绘制
        mPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setAntiAlias(true);
        mPaint.setStrokeCap(Paint.Cap.BUTT);
        mPaint.setStyle(Paint.Style.FILL);
        PaintCompat.setBlendMode(mPaint, BlendModeCompat.LIGHTEN);

    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);

        if (widthMode != MeasureSpec.EXACTLY) {
            widthSize = mDM.widthPixels / 2;
        }
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        if (heightMode != MeasureSpec.EXACTLY) {
            heightSize = widthSize / 2;
        }
        setMeasuredDimension(widthSize, heightSize);

    }

    private final List<Particle> particles = new ArrayList<>();
    private final ArrayDeque<Particle> available = new ArrayDeque<>();

    float angle = 0;
    float circleRadius = 20;
    float speed = 3.5f;
    final int NUM = 300;

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        float radius = Math.min(width, height) / 2f;

        canvas.drawColor(Color.BLACK);
        int save = canvas.save();
        canvas.translate(width / 2f, height / 2f);
        float distance = radius / 2f;

        double preRadian = Math.toRadians(angle);
        float lx = (float) (distance * Math.cos(preRadian));
        float ly = (float) (distance * Math.sin(preRadian));

        mPaint.setColor(Color.CYAN);
        canvas.drawCircle(lx , ly, circleRadius, mPaint);

        if (particles.size() < NUM) {
            emit(lx, ly);
        }

        double rightRadian = Math.toRadians(angle - 180);
        float rx = (float) (distance * Math.cos(rightRadian));
        float ry = (float) (distance * Math.sin(rightRadian));

        mPaint.setColor(Color.CYAN);
        canvas.drawCircle(rx , ry, circleRadius, mPaint);

        if (particles.size() < NUM) {
            emit(rx, ry);
        }

        for (int i = 0; i < particles.size();) {
            Particle particle = particles.get(i);
            particle.draw(canvas, mPaint);
            if (particle.alpha < 0.05f) {
                available.addLast(particles.remove(i));
            } else {
                i++;
            }
        }

        canvas.restoreToCount(save);
        if (isShown()) postInvalidateOnAnimation();

        angle -= 3.0f;
        if (angle <-360f) {
            angle = 0;
        }
    }

    private void emit(float x, float y) {
        Particle particle = available.pollFirst();
        if (particle == null) particle = new Particle();
        particle.reset(x, y, circleRadius, 1f, speed, speed);
        particles.add(particle);
    }

    private static final class Particle {

        private float alpha;
        private float radius;
        private int color;
        private float x;
        private float y;
        private float speedx;
        private float speedy;

        void reset(float x, float y, float radius, float alpha, float spx, float spy) {

            this.x = x;
            this.y = y;
            this.speedx = (float) ((Math.random() - 0.5) * spx);
            this.speedy = (float) ((Math.random() - 0.5) * spy);
            this.radius = radius;
            this.alpha = alpha;
            this.color = argb((float) Math.random(), (float) Math.random(), (float) Math.random());
        }

        void update() {
            this.alpha *= 0.97;
            this.x += this.speedx;
            this.y += this.speedy;
        }

        void draw(Canvas canvas, Paint paint) {
            paint.setColor(color);
            paint.setAlpha((int) (this.alpha * 255));
            canvas.drawCircle(this.x, this.y, this.radius, paint);
            this.update();
        }
    }

    public static int argb(float red, float green, float blue) {
        return ((int) (1 * 255.0f + 0.5f) << 24) |
                ((int) (red * 255.0f + 0.5f) << 16) |
                ((int) (green * 255.0f + 0.5f) << 8) |
                (int) (blue * 255.0f + 0.5f);
    }

}
