package io.github.soloog.smartian.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

import static android.graphics.Color.alpha;
import static android.graphics.Color.blue;
import static android.graphics.Color.green;
import static android.graphics.Color.red;
import static java.lang.Math.max;
import static java.lang.Math.min;

// Adapted from articles/animation/loading-effects.md.
public class FluidLoadingView extends View {
    private TextPaint mPaint;
    public FluidLoadingView(Context context) {
        super(context);
    }
    public FluidLoadingView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
    public FluidLoadingView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }
    {
        initPaint();
    }

    private void initPaint() {
        //否则提供给外部纹理绘制
        mPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setAntiAlias(true);
        mPaint.setDither(true);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setTextSize(sp2px(14));
        mPaint.setStrokeWidth(10);
    }


    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
    }

    List<Particle> particles = new ArrayList<>();
    float angle = (float) (45);

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int count = canvas.save();
        final float radius = Math.min(width,height) / 5f ;

        canvas.translate(width/2f,height/2f);
        if(particles.size() < 100){
            Particle particle = createParticle(angle,radius);
            particles.add(particle);
        }
        for (int j = 0; j < particles.size(); j++) {
            Particle p = particles.get(j);
            boolean update = p.update();
            p.draw(canvas,mPaint);
            if(!update){
                double radians = Math.toRadians(angle);
                float x = (float) (radius * Math.sin(radians));
                float y = (float) (radius * Math.cos(radians));
                p.init(x,y);
            }
        }
        canvas.restoreToCount(count);
        if (angle <=  360f) {
            angle += 2.5f;
        } else {
            angle = angle - 360f;
        }
        postInvalidate();

    }

    private Particle createParticle(float angle,float radius) {

        double radians = Math.toRadians(angle);
        float x = (float) (radius * Math.sin(radians));
        float y = (float) (radius * Math.cos(radians));
        Particle p = new Particle();
        p.init(x,y);
        return p;

    }

    public float sp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, dp, getResources().getDisplayMetrics());
    }

    public float dp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    static float getRandomRange(float min, float max) {
        return (float) (min + Math.floor(Math.random() * (max - min + 1)));
    }


    static class Particle {
        float radius;
        float x;
        float y;
        PointF speed = null;
        PointF randomSpeed = null;
        float alpha = 1f;

        Particle(){
            this.speed = new PointF();
            this.randomSpeed = new PointF();
        }

        private void init(float x, float y) {
            this.x = x;
            this.y = y;
            this.radius = getRandomRange(10, 16);
            this.speed.x = 0;
            this.speed.y = 0;
            this.randomSpeed.x = 0;
            this.randomSpeed.y = 0;
            this.alpha = 1f;
        }

        boolean update() {
            this.randomSpeed.x = getRandomRange(-0.001f, 0.001f);
            this.randomSpeed.y = getRandomRange(0.01f, 0.02f);
            this.speed.x += this.randomSpeed.x;
            this.speed.y += this.randomSpeed.y;
            this.x += this.speed.x;
            this.y += this.speed.y;

            if (this.radius >= 0.01f) {
                this.radius -= 0.2f;
                this.alpha -= 0.001f;
                return true;
            }
            this.radius = 0f;
            this.alpha = 0f;
            return false;
        }

        void draw(Canvas canvas,Paint paint) {
            paint.setColor(argb(1,1,1,this.alpha));
            canvas.drawCircle(this.x, this.y, this.radius, paint);
        }
    }

    public static int argb(float alpha, float red, float green, float blue) {
        return ((int) (alpha * 255.0f + 0.5f) << 24) |
                ((int) (red * 255.0f + 0.5f) << 16) |
                ((int) (green * 255.0f + 0.5f) << 8) |
                (int) (blue * 255.0f + 0.5f);
    }

}
