package io.github.soloog.smartian.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import androidx.annotation.IntRange;
import androidx.core.graphics.BlendModeCompat;
import androidx.core.graphics.PaintCompat;
import java.util.ArrayList;
import java.util.List;

import static android.graphics.Color.alpha;
import static android.graphics.Color.blue;
import static android.graphics.Color.green;
import static android.graphics.Color.red;

// Adapted from articles/animation/flame-particles.md.
public class FireView extends View {
    private TextPaint mPaint;
    private DisplayMetrics mDM;
    public FireView(Context context) {
        this(context, null);
    }
    public FireView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mDM = getResources().getDisplayMetrics();
        initPaint();
    }
    private void initPaint() {
        //否则提供给外部纹理绘制
        mPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setAntiAlias(true);
        mPaint.setStrokeCap(Paint.Cap.BUTT);
        mPaint.setStyle(Paint.Style.FILL);
        PaintCompat.setBlendMode(mPaint, BlendModeCompat.PLUS);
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


    FireParticleShooter[] fireParticleShooters = null;
    private int fireNum = -1;
    private boolean isStart = true;
    final float fireCircleRange = 100; //单个火焰范围

    public void startFire(int fireNum){
        this.fireNum = fireNum;
        this.isStart = true;
        invalidate();
    }
    public void startFireFillWidth(){
        startFire(-1);
    }

    public void stopFire(){
        isStart = false;
        fireParticleShooters = null;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (!isStart || fireNum == 0) {
            return;
        }
        int width = getWidth();
        int height = getHeight();

        canvas.drawColor(Color.BLACK);
        int save = canvas.save();
        canvas.translate(width / 2f, height - getPaddingBottom());

        int NUM = fireNum; // 火焰数量
        if(NUM < 0){
            NUM = (int) (width / fireCircleRange) ; // 负数表示平铺
        }
        if(fireParticleShooters == null){
            fireParticleShooters = new FireParticleShooter[NUM];
        }
        //第一把🔥的位置
        float startX =  - fireCircleRange * NUM /2 + fireCircleRange/2;
        for (int i = 0; i < NUM; i++) {
            FireParticleShooter fireParticleShooter = fireParticleShooters[i];
            if(fireParticleShooter == null){
                fireParticleShooter = new FireParticleShooter();
                fireParticleShooters[i] = fireParticleShooter;
                //初始化不位置
                fireParticleShooter.init((int) (startX + fireCircleRange * i), 0);
            }
            //绘制
            fireParticleShooter.drawAndUpdate(canvas, mPaint);
        }
        canvas.restoreToCount(save);
        postInvalidate();

    }

    public static int argb(
            @IntRange(from = 0, to = 255) int alpha,
            @IntRange(from = 0, to = 255) int red,
            @IntRange(from = 0, to = 255) int green,
            @IntRange(from = 0, to = 255) int blue) {
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    static class FireParticleShooter {
        int count = 50; //粒子数量
        List<FireParticle> particles = new ArrayList<>(); //粒子管理
        int[] colors = new int[3];  //radial gradient范围
        float[] colorStops = new float[]{
                0,
                0.5f,
                1f
        };

        public void init(float x, float y) {
            if (particles.isEmpty()) {
                for (int i = 0; i < count; i++) {
                    particles.add(new FireParticle(x,y));
                }
            }
        }

        public void drawAndUpdate(Canvas canvas, Paint paint) {

            for (int i = 0; i < particles.size(); i++) {
                FireParticle p = particles.get(i);
                p.opacity = Math.round(p.remaining_life / p.life * 100) / 100f;
                //RadialGradient 火焰模糊
                if (p.radius > 0) {
                    colors[0] = argb((int) (p.opacity * 255f), p.r, p.g, p.b);
                    colors[1] = argb((int) (p.opacity * 255f), p.r, p.g, p.b);
                    colors[2] = argb(0, p.r, p.g, p.b);

                    RadialGradient radialGradient = new RadialGradient(p.location.x, p.location.y, p.radius, colors, colorStops, Shader.TileMode.CLAMP);
                    paint.setShader(radialGradient);
                    //   mPaint.setAlpha((int) (p.opacity * 255));
                    //   mPaint.setColor(Color.RED);
                    canvas.drawCircle(p.location.x, p.location.y, p.radius, paint);
                }
                p.remaining_life--;
                p.radius--;
                p.location.x += p.speed.x;
                p.location.y += p.speed.y;

                // 对不符合规则的进行重置
                if (p.remaining_life < 0 || p.radius <= 0) {
                    p.reset();
                }
            }

        }
    }

    static class FireParticle {

        private final float initX;
        private final float initY;
        public float opacity;
        private PointF location;
        private int r;
        private int g;
        private int b;
        private float radius;
        private float life;
        private float remaining_life;
        private PointF speed;

        FireParticle(float x,float y) {
            this.initX = x;
            this.initY = y;
            init();
        }

        public void reset() {
            init();
        }

        private void init() {
            //计算X，Y、轴速度
            this.speed = new PointF(-4.5f + (float) (Math.random() * 8f), -20f + (float) (Math.random() * 10f));
            //初始位置
            this.location = new PointF(initX, initY);
            //随机半径
            this.radius = (float) (30 + Math.random() * 55);
            //duration - 生存时间
            this.life = (float) (20 + Math.random() * 20);
            //剩余生存时间
            this.remaining_life = this.life;
            //colors
            this.r = 200 + (int) Math.round(Math.random() * 55);
            this.g = (int) Math.round(Math.random() * 155);
            this.b = (int) Math.round(Math.random() * 100);
        }
    }
}
