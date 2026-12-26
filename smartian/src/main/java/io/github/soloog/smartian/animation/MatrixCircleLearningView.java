package io.github.soloog.smartian.animation;

import android.animation.TimeInterpolator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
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
public class MatrixCircleLearningView extends View {
    private static final String TAG = "MatrixLearningView";
    private final DisplayMetrics mDM;
    private TextPaint mCommonPaint;
    Matrix matrix = new Matrix();

    private float[] vertex = new float[9];
    private int mLineCount = 20;
    private int spanHeightOffset = 50;

    private List<Item> items = new ArrayList<>();
    private TimeInterpolator interpolator;
    private long duration = 1500;  //每个帧之间开始的时间间隔
    private float padding = 20F;
    private int spanWidth = 10;

    private Random random = new Random();
    //自定义时钟，防止因线程卡顿休眠引起的时间堆积问题
    private long clockTime = 0L;

    public MatrixCircleLearningView(Context context) {
        this(context, null);
    }
    public MatrixCircleLearningView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }
    public MatrixCircleLearningView(Context context, AttributeSet attrs, int defStyleAttr) {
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
        if (width <= padding || height <= padding || mLineCount <= 0) {
            return;
        }

        clockTime += 32;
        float radius = Math.min(width, height) / 2F - padding * 2;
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

        if (items == null || items.isEmpty()) {
            if (items == null) {
                items = new ArrayList<>();
            } else {
                items.clear();
            }
            long keyFrameStartDelayInterval = duration / mLineCount;  //时间间隔
            long time = clockTime;
            //这类动画对时间敏感，卡顿和线程休眠容易造成时间堆积问题，导致最终效果趋同，因此我们用自己的时钟
            float degree = 360f / mLineCount;
            for (int i = 0; i < mLineCount; i++) {
                double radians = Math.toRadians(degree * i);
                float centerX = (float) (radius * Math.cos(radians));
                float centerY = (float) (radius * Math.sin(radians));
                Item item = new Item();
                item.positionX = centerX;
                item.positionY = centerY;
                item.startTime = time;
                item.startDelayTime = i * keyFrameStartDelayInterval;  //设置延迟时间
                item.duration = duration; //设置每个点位的执行时间
                item.spanHeightOffset = spanHeightOffset; //设置拉伸大小
                item.interpolator = interpolator; //设置插值起
                item.radians = radians; //设置角度
                item.color = argb(random.nextFloat(),random.nextFloat(),random.nextFloat()); //设置颜色
                items.add(item);
            }
        }

        mCommonPaint.setStrokeWidth(spanWidth);
        int size = items.size();
        if (size > 0) {
            long clockTime = this.clockTime;
            for (int j = 0; j < size; j++) {
                Item item = items.get(j);
                item.draw(canvas, mCommonPaint, clockTime);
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
        private float spanHeightOffset;
        private double radians;
        private TimeInterpolator interpolator;
        private int color;

        public void draw(Canvas canvas, Paint paint, long clockTime) {

            long t = getRunningTime(clockTime);
            float offsetHeight = 0;
            if (t > 0) {
                float fraction = t * 1F / duration;
                if (fraction > 1) {
                    //防止抖动
                    fraction = 1F;
                }
                float vfraction = interpolator != null ? interpolator.getInterpolation(fraction) : fraction;  //使用插值
                if (fraction <= 0.5f) {
                    float upFraction = vfraction * 2F;
                    if (upFraction > 1) {
                        upFraction = 1F;
                    }
                    offsetHeight = spanHeightOffset * upFraction;
                } else {
                    float downFraction = (vfraction - 0.5f) * 2F;
                    if (downFraction < 0F) {
                        downFraction = 0;
                    }
                    offsetHeight = spanHeightOffset * (1F - downFraction);
                }

            }

            paint.setColor(color);

            if(offsetHeight != 0) {
                double xOffset = Math.cos(radians) * offsetHeight / 2F;
                double yOffset = Math.sin(radians) * offsetHeight / 2F;
                float startX = (float) (positionX + xOffset);
                float startY = (float) (positionY + yOffset);
                float stopX = (float) (positionX - xOffset);
                float stopY = (float) (positionY - yOffset);
                canvas.drawLine(startX, startY, stopX, stopY, paint);
            }else{
               // offsetHeight  为0时，线条时看不见的，这样会出现闪烁问题，这里使用Point代替
                canvas.drawPoint(positionX,positionY,paint);
            }

            if(t >= duration){
                startTime = clockTime;
                startDelayTime = 0;
             //  这里是最大的区别，任何一个点，首次播放动画后下次，会一直延续首次的时间间隔，这里如果在使用时间间隔，将造成乱序和延迟
            }
        }
        private long getRunningTime(long clockTime) {
            return clockTime - startTime - startDelayTime;
        }

    }

    public static int argb(float red, float green, float blue) {
        return ((int) (1 * 255.0f + 0.5f) << 24) |
                ((int) (red * 255.0f + 0.5f) << 16) |
                ((int) (green * 255.0f + 0.5f) << 8) |
                (int) (blue * 255.0f + 0.5f);
    }
}
