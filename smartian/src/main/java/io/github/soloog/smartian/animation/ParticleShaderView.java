package io.github.soloog.smartian.animation;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

import static android.graphics.Color.alpha;
import static java.lang.Math.max;
import static java.lang.Math.min;

// Adapted from articles/animation/loading-effects.md.
public class ParticleShaderView extends View {
    private TextPaint mPaint;
    private TextPaint mParticlePaint;
    private final List<Particle> particles = new ArrayList<>();
    private final List<Particle> recycleParticles = new ArrayList<>();
    private final List<Particle> aliveParticles = new ArrayList<>();
    private final Matrix matrix = new Matrix();
    private float angle = 45;
    private float imageAngle = 45;
    private final float particleCircleRadius = 4.5f;
    private final int MAX_NUM = 2048;

    private boolean isResume = true;
    private int primaryColor = Color.TRANSPARENT;
    private float particleTrackWidth;
    private boolean isShouldCreate = false;

    private final String TAG = "DeepMusicPlayingView";
    private TextPaint mBitmapPaint;
    private int secondaryColor;

    private Matrix particleMatrix = new Matrix();
    private int particleColor = 0xFFFF1493;

    public ParticleShaderView(Context context) {
        super(context);
    }

    public ParticleShaderView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ParticleShaderView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    private Bitmap primaryImageBitmap;
    private Shader primaryBitmapShader;

    private Shader particleShader;


    private final int threshold;

    {
        initPaint();
        threshold = MAX_NUM - 50;

    }

    private void initPaint() {
        //否则提供给外部纹理绘制
        this.mPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        this.mPaint.setAntiAlias(true);
        this.mPaint.setDither(true);
        this.mPaint.setStrokeCap(Paint.Cap.ROUND);
        this.mPaint.setStyle(Paint.Style.FILL);
        this.mPaint.setTextSize(sp2px(14));
        this.mPaint.setStrokeWidth(5);

        this.mParticlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        this.mParticlePaint.setAntiAlias(true);
        this.mParticlePaint.setDither(true);
        this.mParticlePaint.setStrokeCap(Paint.Cap.ROUND);
        this.mParticlePaint.setStyle(Paint.Style.FILL);

        this.mBitmapPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        this.mBitmapPaint.setAntiAlias(true);
        this.mBitmapPaint.setDither(true);
        this.mBitmapPaint.setStyle(Paint.Style.FILL);

        this.particleTrackWidth = dp2px(30);
    }


    public void setPrimaryColor(int primaryColor) {
        this.primaryColor = primaryColor;
        this.primaryBitmapShader = null;
        postInvalidate();
    }

    public void pause() {
        this.isResume = false;
        invalidate();
    }

    public void resume() {
        this.isResume = true;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(width, height);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        boolean isResume = this.isResume;

        float radius = Math.min(width, height) / 2f;

        int save = canvas.save();
        canvas.translate(width / 2f, height / 2f);
        float distance = radius - particleTrackWidth *2/3f ;
        float textureRadius = radius - particleTrackWidth;

        if(this.particleShader == null && this.particleColor != Color.TRANSPARENT){
            this.mParticlePaint.setColor(this.particleColor);
            this.particleShader = new RadialGradient(0, 0, particleCircleRadius, new int[]{this.particleColor, Color.TRANSPARENT}, new float[]{
                0, 0.85f
            }, Shader.TileMode.CLAMP);
            this.mParticlePaint.setShader(this.particleShader);
        }

        mPaint.setColor(this.primaryColor);
        canvas.drawCircle(0, 0, textureRadius, mPaint);


        if (this.secondaryColor != Color.TRANSPARENT) {
            mPaint.setColor(this.secondaryColor);
            canvas.drawCircle(0, 0, radius * 3 / 5f, mPaint);
        }

        drawPrimaryBitmap(canvas, radius * 3 / 5f - this.particleTrackWidth/2f);

        double preRadian = Math.toRadians(angle);
        float lx = (float) (distance * Math.cos(preRadian));
        float ly = (float) (distance * Math.sin(preRadian));


        mPaint.setColor(this.primaryColor);
        canvas.drawCircle(lx, ly, particleCircleRadius, mPaint);

        aliveParticles.clear();

        for (int i = 0; i < particles.size(); i++) {
            Particle next = particles.get(i);
            next.draw(canvas, mParticlePaint, particleMatrix);
            if(isResume) {
                next.update();
                if (next.alpha >= 0.05f) {
                    aliveParticles.add(next);
                } else {
                    recycleParticles.add(next);
                }
            }
        }
        canvas.restoreToCount(save);
        if (isResume) {

            particles.clear();
            particles.addAll(aliveParticles);

            int particleCount = particles.size();

            if (!isShouldCreate && particleCount < threshold) {
                isShouldCreate = true;
            }

            if (isShouldCreate) {
                final float speed = 1.5f;
                if (MAX_NUM - particleCount >= 20) {
                    int count = (int) (1 + Math.random() * 19);
                    for (int i = 0; i < count; i++) {
                        Particle particle = createParticle(lx, ly, 1, speed, speed);
                        particles.add(particle);
                    }
                } else {
                    Particle particle = createParticle(lx, ly, 1, speed, speed);
                    particles.add(particle);
                }
            }
            if (particles.size() >= MAX_NUM - 50) {
                isShouldCreate = false;
            }

            if (angle <= 360f) {
                angle += 1.5f;
            } else {
                angle = angle - 360f;
            }
            if (imageAngle <= 360f) {
                imageAngle += 0.5f;
            } else {
                imageAngle = imageAngle - 360f;
            }
            postInvalidateDelayed(16);
        }

    }

    private void drawPrimaryBitmap(Canvas canvas, float textureRadius) {
        if (this.primaryImageBitmap != null && !this.primaryImageBitmap.isRecycled()) {
            if (primaryBitmapShader == null) {
                primaryBitmapShader = new BitmapShader(this.primaryImageBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            }
            drawRotateBitmap(canvas, this.primaryImageBitmap, textureRadius, primaryBitmapShader, mBitmapPaint);
        }
    }

    private void drawRotateBitmap(Canvas canvas, Bitmap primaryImageBitmap, float textureRadius, Shader primaryBitmapShader, Paint bitmapPaint) {
        matrix.reset();
        int bitmapWidth = primaryImageBitmap.getWidth();
        matrix.postTranslate(-bitmapWidth / 2f, -bitmapWidth / 2f);
        matrix.postScale(textureRadius * 2 / bitmapWidth, textureRadius * 2 / bitmapWidth);
        matrix.postRotate(imageAngle);
        primaryBitmapShader.setLocalMatrix(matrix);
        bitmapPaint.setShader(primaryBitmapShader);
        canvas.drawCircle(0, 0, textureRadius, bitmapPaint);
    }


    private Particle createParticle(float lx, float ly, int alpha, float spx, float spy) {
        if(!recycleParticles.isEmpty()){
            int i = recycleParticles.size() - 1;
            Particle particle = recycleParticles.remove(i);
            particle.reset(lx,ly,particleCircleRadius,alpha,spx,spy);
            return particle;
        }
        return new Particle(lx, ly, particleCircleRadius, alpha, spx, spy);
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

    public void setSecondaryColor(int secondaryColor) {
        this.secondaryColor = secondaryColor;
        postInvalidate();
    }

    public void setPrimaryImage(Bitmap bitmap) {
        this.primaryImageBitmap = bitmap;
        postInvalidate();
    }

    public void setParticleColor(int particleColor) {
        this.particleColor = particleColor;
        this.particleShader = null;
        if(this.mParticlePaint != null){
            this.mParticlePaint.setShader(null);
        }
        postInvalidate();
    }

    static class Particle {

        private float alpha;
        private float radius;
        private int color = Color.TRANSPARENT;
        private float x;
        private float y;
        private float speedx;
        private float speedy;
        private double alphaTransformer;

        Particle(float x, float y, float radius, float alpha, float spx, float spy) {

            init(x, y, radius, alpha, spx, spy);
        }

        private void init(float x, float y, float radius, float alpha, float spx, float spy) {
            this.x = x;
            this.y = y;
            this.speedx = (float) ((Math.random() - 0.5) * spx);
            this.speedy = (float) ((Math.random() - 0.5) * spy);
            this.radius = radius;
            this.alpha = alpha;
            this.alphaTransformer = 0.005 + 0.005 * Math.random();
           // this.color = argb(1f, (float) Math.random(), (float) Math.random(), (float) Math.random());
        }

        void update() {
            this.alpha -= alphaTransformer;
            this.x += this.speedx;
            this.y += this.speedy;
        }

        void draw(Canvas canvas, Paint paint, Matrix matrix) {
            Shader shader = paint.getShader();
            if(shader == null){
                paint.setColor(color);
            }else {
                if(matrix == null){
                    matrix = new Matrix();
                }else{
                    matrix.reset();
                }
                matrix.postTranslate(this.x,this.y);
                shader.setLocalMatrix(matrix);
            }
            paint.setAlpha((int) (this.alpha * 255));
            canvas.drawCircle(this.x, this.y, this.radius, paint);
        }

        public void reset(float x, float y, float radius, float alpha, float spx, float spy) {
            init(x, y, radius, alpha, spx, spy);
        }
    }

}
