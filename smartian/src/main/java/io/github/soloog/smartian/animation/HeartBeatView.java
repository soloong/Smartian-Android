package io.github.soloog.smartian.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.os.Build;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.core.graphics.BlendModeCompat;
import androidx.core.graphics.PaintCompat;
import java.util.Random;

import static android.graphics.Color.alpha;
import static android.graphics.Color.blue;
import static android.graphics.Color.green;
import static android.graphics.Color.red;

// Adapted from articles/animation/heartbeat.md.
public class HeartBeatView extends View {
    private final DisplayMetrics mDM;
    private TextPaint mCommonPaint;
    Path oriPath = new Path();
    Path transformPath = new Path();
    Path dotsPath = new Path();
    PathMeasure pathMeasure = new PathMeasure();
    float[] pos = new float[2];
    int pointNum = 200;
    Matrix matrix = new Matrix();
    RectF rect = new RectF();
    private float padding;
    private ValueAnimator animator;
    private float scale = 17;
    private Random random = new Random();

    private int[] COLOR_TABLE = new int[]{0xFFE91E63, 0xFF00ACC1, 0XFF00ACC1};
    private int colorIndex = 0;
    private int nextIndex = 0;
    private int color = COLOR_TABLE[colorIndex];

    public HeartBeatView(Context context) {
        this(context, null);
    }

    public HeartBeatView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public HeartBeatView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mDM = getResources().getDisplayMetrics();
        initPaint();
    }

    private void initPaint() {
        //否则提供给外部纹理绘制
        mCommonPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mCommonPaint.setAntiAlias(true);
        mCommonPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        mCommonPaint.setStrokeCap(Paint.Cap.ROUND);
        padding = dp2px(20);
        PaintCompat.setBlendMode(mCommonPaint, BlendModeCompat.LIGHTEN);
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


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width < padding || height < padding) {
            return;
        }
        mCommonPaint.setColor(color);

        float radius = Math.min(width / 2f, height / 2f) - padding;
        int save = canvas.save();
        canvas.translate(width / 2f, height / 2f);
        //  mCommonPaint.setStyle(Paint.Style.STROKE);
        // canvas.drawCircle(0,0,radius,mCommonPaint);
        mCommonPaint.setStyle(Paint.Style.FILL);

        oriPath.reset();
        dotsPath.reset();
        transformPath.reset();
        mCommonPaint.setStrokeWidth(dp2px(.5f));

        double dt = 2 * Math.PI / pointNum;
        for (int i = 0; i < pointNum; i++) {
            float x = (float) (16 * Math.pow(Math.sin(i * dt), 3));
            float y = -(float) (13 * Math.cos(i * dt) - 5 * Math.cos(2 * i * dt) - 2 * Math.cos(3 * i * dt) - Math.cos(4 * i * dt));
            if (i == 0) {
                oriPath.moveTo(x, y);
            } else {
                oriPath.lineTo(x, y);
            }
        }

        oriPath.close(); //构建闭合空间

        matrix.reset();
        //将原始图像放大scale倍
        matrix.setScale(scale, scale);
        oriPath.transform(matrix, transformPath);  //矩阵转换
        transformPath.computeBounds(rect, false);

        float dotRadius = Math.max(rect.width(), rect.height()) / 2L;
        for (int i = 0; i < 600; i++) {
            float radian = (float) (random.nextFloat() * 2 * Math.PI);
            float r = (float) dotRadius * random.nextFloat() * 3 / 5 + radius * 2 / 5;
            float dx = (float) (r * Math.cos(radian));
            float dy = (float) (r * Math.sin(radian));
            dotsPath.addCircle(dx, dy, 2, Path.Direction.CCW);
        }
        for (int i = 0; i < 300; i++) {
            float radian = (float) (random.nextFloat() * 2 * Math.PI);
            float r = (float) dotRadius * random.nextFloat();
            float dx = (float) (r * Math.cos(radian));
            float dy = (float) (r * Math.sin(radian));
            dotsPath.addCircle(dx, dy, 2, Path.Direction.CCW);
        }


        transformPath.op(dotsPath, Path.Op.INTERSECT);
        //绘制合成的点
        canvas.drawPath(transformPath, mCommonPaint);


        mCommonPaint.setStyle(Paint.Style.FILL);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            mCommonPaint.setBlendMode(BlendMode.DARKEN);
        }

        transformPath.reset();
        matrix.reset();
        matrix.setScale(scale - 0.5f, scale - 0.5f);
        oriPath.transform(matrix, transformPath);
        pathMeasure.setPath(transformPath, true);
        int dotNum = 200;
        float fragmentLength = pathMeasure.getLength() / dotNum;

        for (int i = 0; i < dotNum; i++) {
            pathMeasure.getPosTan(fragmentLength * i, pos, null);
            canvas.drawPoint(pos[0], pos[1], mCommonPaint);
            for (int j = 0; j < 5; j++) {
                canvas.drawCircle(pos[0] + random.nextFloat() * 10 * (random.nextBoolean() ? 1 : -1), pos[1] + random.nextFloat() * 15 * (random.nextBoolean() ? 1 : -1), 2f, mCommonPaint);
            }
            canvas.drawCircle(pos[0], pos[1], 2f, mCommonPaint);
        }
        canvas.restoreToCount(save);

    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startHeartBeat();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }

    public void startHeartBeat() {
        if (!isAttachedToWindow()) return;

        if (animator != null) {
            animator.cancel();
        }

        ValueAnimator valueAnimator = ValueAnimator.ofFloat(15, 14, 15, 19, 19, 15);
        valueAnimator.setStartDelay(1000);
        valueAnimator.setDuration(800);
        valueAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        valueAnimator.setRepeatCount(ValueAnimator.INFINITE);
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                scale = (float) animation.getAnimatedValue();

                float animatedFraction = animation.getAnimatedFraction();

                if (colorIndex != nextIndex && COLOR_TABLE.length > 1) {
                    int alpha = (int) (Color.alpha(COLOR_TABLE[nextIndex]) * animatedFraction + Color.alpha(COLOR_TABLE[colorIndex]) * (1 - animatedFraction));
                    int red = (int) (Color.red(COLOR_TABLE[nextIndex]) * animatedFraction + Color.red(COLOR_TABLE[colorIndex]) * (1 - animatedFraction));
                    int green = (int) (Color.green(COLOR_TABLE[nextIndex]) * animatedFraction + Color.green(COLOR_TABLE[colorIndex]) * (1 - animatedFraction));
                    int blue = (int) (Color.blue(COLOR_TABLE[nextIndex]) * animatedFraction + Color.blue(COLOR_TABLE[colorIndex]) * (1 - animatedFraction));
                    color = Color.argb(alpha, red, green, blue);
                } else if (COLOR_TABLE.length > 0) {
                    color = COLOR_TABLE[0];
                }

                postInvalidate();
            }
        });
        valueAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationRepeat(Animator animation) {
                if (COLOR_TABLE.length > 1) {
                    colorIndex++;
                    colorIndex = colorIndex % COLOR_TABLE.length;
                    nextIndex = colorIndex + 1;
                    nextIndex = nextIndex % COLOR_TABLE.length;
                } else {
                    colorIndex = nextIndex = 0;
                }
            }
        });
        valueAnimator.start();
        animator = valueAnimator;

    }

    public float dp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, mDM);
    }

    public float sp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, dp, mDM);
    }

}
