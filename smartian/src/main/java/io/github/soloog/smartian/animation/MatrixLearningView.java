package io.github.soloog.smartian.animation;

import android.animation.TimeInterpolator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.os.SystemClock;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static android.graphics.Color.blue;
import static android.graphics.Color.green;
import static android.graphics.Color.red;

// Adapted from articles/animation/sequential-animation.md.
public class MatrixLearningView extends View {
    private static final String TAG = "MatrixLearningView";
    private final DisplayMetrics mDM;
    private TextPaint mCommonPaint;
    Matrix matrix = new Matrix();
    private float[] vertex = new float[9];
    private int mLineCount = 5;

    private int spanWidth = 10;
    private int padding = 10;
    private int minSpanHeight = 50;
    private int spanHeightOffset = 50;

    private List<Item> items = new ArrayList<>();

    private int contentWidth;
    private int blockWidth;

    private TimeInterpolator interpolator;

    private long keyFrameStartDelayInterval = 100;  //每个帧之间开始的时间间隔
    private long keyFrameDuration = 350;
    private Random random = new Random();


    public MatrixLearningView(Context context) {
        this(context, null);
    }

    public MatrixLearningView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MatrixLearningView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mDM = getResources().getDisplayMetrics();
        initPaint();

    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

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


    public float dp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, mDM);
    }

    public float sp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, dp, mDM);
    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 1 || height <= (minSpanHeight + spanHeightOffset) || mLineCount <= 0) {
            return;
        }
        contentWidth = (spanWidth + padding) * mLineCount - padding;

        if (contentWidth > width) {
            return;
        }

        mCommonPaint.setStrokeWidth(spanWidth);
        int count = canvas.save();

        vertex[0] = 1;
        vertex[1] = 0;
        vertex[2] = width / 2F;

        vertex[3] = 0;
        vertex[4] = 1;
        vertex[5] = height / 2F;

        vertex[6] = 0;
        vertex[7] = 0;
        vertex[8] = 1;
        matrix.reset();
        matrix.setValues(vertex);

        canvas.concat(matrix);
        blockWidth = spanWidth + padding;

        if (items == null || items.isEmpty()) {
            if (items == null) {
                items = new ArrayList<>();
            } else {
                items.clear();
            }
            long millis = SystemClock.uptimeMillis();
            for (int i = 0; i < mLineCount; i++) {
                float centerX = -contentWidth / 2F + i * blockWidth + spanWidth / 2F;
                float centerY = minSpanHeight / 2F;
                Item item = new Item();
                item.positionX = centerX;
                item.positionY = centerY;
                item.startTime = millis; //开始时间
                item.startDelayTime = i * keyFrameStartDelayInterval;  //延迟开始时间
                item.duration = keyFrameDuration;  //每一个点位的执行时间
                item.spanHeightOffset = spanHeightOffset; //缩放范围
                item.interpolator = interpolator; //插值器
                item.color = argb(random.nextFloat(),random.nextFloat(),random.nextFloat());
                items.add(item);
            }
        }

        int size = items.size();
        if (size > 0) {
            boolean isAllFinished = items.get(size - 1).isFinished;
            long millis = SystemClock.uptimeMillis();
            for (int j = 0; j < size; j++) {
                Item item = items.get(j);
                item.draw(canvas, mCommonPaint, millis, isAllFinished);
            }
        }
        canvas.restoreToCount(count);
        postInvalidateDelayed(32);
    }

    private void initPaint() {
        //否则提供给外部纹理绘制
        mCommonPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mCommonPaint.setAntiAlias(true);
        mCommonPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        mCommonPaint.setStrokeCap(Paint.Cap.ROUND);
        interpolator = new AccelerateDecelerateInterpolator();
    }

    public void start() {
        postInvalidateDelayed(16);
    }


    static class Item {
        private long duration;
        private long startDelayTime;
        private long startTime;
        private float positionX;
        private float positionY;
        private boolean isFinished = false;
        private float spanHeightOffset;

        private int color;

        private TimeInterpolator interpolator;

        public void draw(Canvas canvas, Paint paint, long clockTime, boolean isAllFinished) {

            if (isAllFinished) {
                //重制时间，开始下一次播放
                isFinished = false;
                startTime = clockTime;
            }
            long t = clockTime - startTime - startDelayTime;
            float offsetHeight = 0;
            if (t > 0 && !isFinished) {
                float fraction = t * 1F / duration;
                if (fraction > 1) {
                    //防止抖动
                    fraction = 1F;
                }

                float vfraction = interpolator != null ? interpolator.getInterpolation(fraction) : fraction;  //使用插值
//                float degree = vfraction * 180;
//                offsetHeight = (float) (spanHeightOffset * Math.sin(Math.toRadians(degree)));
                //  用sin曲线，当然sin曲线带有速度，和差值有些冲突，正确的做法是分时间段
                if (fraction <= 0.5f) {
                    float upFraction = vfraction * 2F;  //拉伸时间
                    if (upFraction > 1) {
                        upFraction = 1F;
                        //因为使用过插值，因此必须保证不能超过1，避免引起抖动
                    }
                    offsetHeight = spanHeightOffset * upFraction;
                } else {
                    float downFraction = (vfraction - 0.5f) * 2F; //拉伸时间
                    if (downFraction < 0F) {
                        downFraction = 0;
                        //因为使用过插值，因此必须保证不小于0，避免引起抖动
                    }
                    offsetHeight = spanHeightOffset * (1F - downFraction);
                }
            }
            float centerX = positionX;
            float centerY = positionY + offsetHeight / 2;
            paint.setColor(color);
            canvas.drawLine(centerX, centerY, centerX, -centerY, paint);

            if (t >= duration) {
                isFinished = true;
                //重制绘制条件
            }
        }

    }

    public void setKeyFrameDuration(long keyFrameDuration) {
        this.keyFrameDuration = keyFrameDuration;
        items.clear();
    }

    public void setKeyFrameStartDelayInterval(long keyFrameStartDelayInterval) {
        this.keyFrameStartDelayInterval = keyFrameStartDelayInterval;
        items.clear();
    }

    public static int argb(float red, float green, float blue) {
        return ((int) (1 * 255.0f + 0.5f) << 24) |
                ((int) (red * 255.0f + 0.5f) << 16) |
                ((int) (green * 255.0f + 0.5f) << 8) |
                (int) (blue * 255.0f + 0.5f);
    }
}
