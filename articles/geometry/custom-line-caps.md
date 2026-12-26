# Android 实现自定义线头

[English index](../../README.md) · [中文目录](../../README.zh-CN.md) · [掘金原文](https://juejin.cn/post/7305938219694817299)

作者：[时光少年](https://juejin.cn/user/923245500710296) · 2023-11-27

> **阅读提示** 对比三种系统线帽，再用叠画线条做分段进度和端点造型。

### 一、前言

Android 提供了线头设置的方法线头形状有三种：

BUTT 平头、ROUND 圆头、SQUARE 方头，默认为 BUTT。

而当线条变粗的时候，它们就会表现出不同的样子：

![原文配图](https://p3-juejin.byteimg.com/tos-cn-i-k3u1fbpfcp/1433f15ba965491baba432652789296e~tplv-k3u1fbpfcp-jj-mark:3024:0:0:0:q75.awebp#?w=882&h=340&s=69467&e=png&b=edebeb)

从上图我们能看出一些差别

* BUTT：      符合线条的真实长度
* ROUND:      线条真实长度 + 半径 （半径理论长度为线宽的一半）
* SQUARE：  线条真实长度 + 矩形宽度 （宽度理论上也是线宽的一半）

但是这些并不能满足所有需求方案，如果要绘制下图左下侧和有下侧弧形的起点和终点半圆角的线条，这些显然是不行的。

本篇将通过一个案例来介绍线头绘制，本篇案例如下。

![原文配图](https://p9-juejin.byteimg.com/tos-cn-i-k3u1fbpfcp/d5d53a449aea424a96ccf89020d5ecbb~tplv-k3u1fbpfcp-jj-mark:3024:0:0:0:q75.awebp#?w=238&h=179&s=76630&e=gif&f=64&b=000000)

### 二、解决方案

其实这类问题又2种处理方法，第一种是利用Path路径，构建闭合区间；第二种是线条描边，我们给线条添加 border，boder 宽度 \* 2 + 中心线条宽度 = 总宽度。

我们这里以第二种实现，原因是Path会增加一定的计算量和复杂程度、其次还要众所周知的原因，Path存在锯齿问题性能问题，当然最根本的原因还是我想这么写。

1条SQUARE + 2条ROUND，为什么这个组合呢？主要是BUTT长度是真实长度，需要增加一定的便宜，如果直线还好，但是曲线需要更多的计算。这里方式绘制2条ROUND，然后1条SQUARE可以，当然反正顺序也可以，至于要不要clip防止过度绘制，自行决定就行，绘制示意图如下。

![原文配图](https://p1-juejin.byteimg.com/tos-cn-i-k3u1fbpfcp/992951a95cb341828f6afa1e4621db7c~tplv-k3u1fbpfcp-jj-mark:3024:0:0:0:q75.awebp#?w=140&h=64&s=264&e=webp&b=faf9f9)

统一颜色后的效果

![原文配图](https://p3-juejin.byteimg.com/tos-cn-i-k3u1fbpfcp/4afb1fc63fee475083ca409ee2846763~tplv-k3u1fbpfcp-jj-mark:3024:0:0:0:q75.awebp#?w=170&h=61&s=300&e=webp&b=fbf9f9)

### 三、案例

本篇三种线头+自定义线头都会用到。

#### 3.1 进度和分段颜色

仪表是必须有进度的，我们这里支持任意进度，其实和progressBar类似了，也可以动态设置进度。

* setProgress
* setMaxProgress

进度方面实现这两个功能即可。

为了让文字的颜色在不同分段变化，我们定义一下着色范围

```scss
    public final ColorBlock[] colorBlocks = {
            ColorBlock.build(0f, 0xffFF1D1D),
            ColorBlock.build(0.1f, 0xffFF1D1D),
            ColorBlock.build(0.2f, 0xffF04D11),
            ColorBlock.build(0.3f, 0xffF04D11),
            ColorBlock.build(0.4f, 0xffFEA315),
            ColorBlock.build(0.5f, 0xffFEA315),
            ColorBlock.build(0.6f, 0xffFEA315),
            ColorBlock.build(0.7f, 0xffF8DF38),
            ColorBlock.build(0.8f, 0xffF8DF38),
            ColorBlock.build(0.9f, 0xff10D659),
            ColorBlock.build(1.0f, 0xff10D659),

    };
```

通过进度计算颜色，为每个进度段分配颜色

```ini
    //根据进度计算颜色范围，实现文字和指针的变色
    private ColorBlock computeColorBlock(float ratio) {
        if (disableComputeColorBlock) {
            return ColorBlock.build(ratio, Color.WHITE);
        }
        if (ratio <= 0) {
            return colorBlocks[0];
        }
        if (ratio >= 1f) {
            return colorBlocks[colorBlocks.length - 1];
        }
        for (int i = 0; i < colorBlocks.length; i++) {
            if (ratio > colorBlocks[i].ratio) {
                continue;
            }
            if (colorBlocks[i].ratio == ratio) {
                return colorBlocks[i];
            }
            int preIndex = i - 1;
            float dx = Math.abs(colorBlocks[i].ratio - ratio) - Math.abs(colorBlocks[preIndex].ratio - ratio);
            if (dx > 0) {
                return colorBlocks[preIndex];
            }
            return colorBlocks[i];
        }

        return ColorBlock.build(ratio, Color.WHITE);
    }
```

#### 3.2 线头绘制效果

对于特殊线头，本篇使用合成效果，即先用SQUARE线头绘制中心圆弧，然后使用ROUND线头绘制两侧效果。

```ini
    private void drawArcRoundLine(Canvas canvas, float outArcR, float startAngle, float swipeAngle, float centerLineWidth) {
        arcRoundLineRect.left = -outArcR;
        arcRoundLineRect.right = outArcR;
        arcRoundLineRect.top = -outArcR;
        arcRoundLineRect.bottom = outArcR;
        if (centerLineWidth <= 0) {
            //如果中间线宽为0，那么就没必要绘制圆角了，直接使用ROUND类型
            mTextPaint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawArc(arcRoundLineRect, startAngle, swipeAngle, false, mTextPaint);
        } else {

            mTextPaint.setStrokeCap(Paint.Cap.SQUARE);  //绘制中间圆弧
            mTextPaint.setStrokeWidth(centerLineWidth);
            canvas.drawArc(arcRoundLineRect, startAngle, swipeAngle, false, mTextPaint);

            //下面绘制两侧圆弧
            mTextPaint.setStrokeCap(Paint.Cap.ROUND);
            mTextPaint.setStrokeWidth(lineRadius * 2);

            arcRoundLineRect.left = -outArcR - centerLineWidth / 2;
            arcRoundLineRect.right = outArcR + centerLineWidth / 2;
            arcRoundLineRect.top = -outArcR - centerLineWidth / 2;
            arcRoundLineRect.bottom = outArcR + centerLineWidth / 2;

            canvas.drawArc(arcRoundLineRect, startAngle, swipeAngle, false, mTextPaint);

            RectF iArcRect = new RectF();
            iArcRect.left = -outArcR + centerLineWidth / 2;
            iArcRect.right = outArcR - centerLineWidth / 2;
            iArcRect.top = -outArcR + centerLineWidth / 2;
            iArcRect.bottom = outArcR - centerLineWidth / 2;
            canvas.drawArc(iArcRect, startAngle, swipeAngle, false, mTextPaint);
        }
    }
```

#### 3.3 线头分段

从3.1的核心逻辑我们可以看到，整个绘制其实是完整绘制了180度的，效果如下：

![原文配图](https://p1-juejin.byteimg.com/tos-cn-i-k3u1fbpfcp/8fe782a1868742238266c09401c3ff88~tplv-k3u1fbpfcp-jj-mark:3024:0:0:0:q75.awebp#?w=446&h=324&s=30002&e=png&b=000000)

如果中间要分段的话显然我们要多次绘制线头，这个工作量有些大，显然不是我们本篇想要的效果，我们需要对特定区域分段才行？

如何实现分段逻辑呢？

这里我们一定不要忘了Xfermode的作用，其本身支持图像合成和裁剪，使用这种方式显而易见的可以做到分片

```ini
PorterDuffXfermode MODE_CLEAR = new PorterDuffXfermode(PorterDuff.Mode.CLEAR);
```

调用逻辑如下：

```scss
mTextPaint.setXfermode(MODE_CLEAR);
drawSplitLines(canvas, outArcR, startAngle, degree, strokeWidth);
mTextPaint.setXfermode(null);
```

效果就实现了

![原文配图](https://p6-juejin.byteimg.com/tos-cn-i-k3u1fbpfcp/54006b9655f945f6a573e79bc887065c~tplv-k3u1fbpfcp-jj-mark:3024:0:0:0:q75.awebp#?w=444&h=334&s=30821&e=png&b=000000)

#### 3.4 全部代码

下面是完整的逻辑，可直接使用

```ini
public class SectionPointerMeterView extends View implements ValueAnimator.AnimatorUpdateListener {

    private final String TAG = "SectionPointerMeterView";
    private final boolean isDebug = true;  //注意这里是Debug
    private TextPaint mTextPaint;
    private DisplayMetrics mDisplayMetrics;
    private int mContentHeight = 0;
    private int mContentWidth = 0;

    private final float MIN_ARC_ANGLE = 120f;
    private final float MAX_ARC_ANGLE = 360 - MIN_ARC_ANGLE;
    private int progress = 0;
    private int maxProgress = 100;
    private String tagText = "";
    private final static String UNIT_PERCENT = "%";
    private ValueAnimator animatorProgress = null;
    private volatile boolean isRelease = false;
    private boolean disableComputeColorBlock = false;

    //清除区域颜色
    private PorterDuffXfermode MODE_CLEAR = new PorterDuffXfermode(PorterDuff.Mode.CLEAR);
    private SweepGradient colorShader = new SweepGradient(0, 0, new int[]{
            0x33ffffff,
            Color.TRANSPARENT,
            0x33ffffff,
            Color.WHITE,
            0x33ffffff
    }, new float[]{
            0,
            (90) / 360f,
            180f / 360f,
            270 / 360f,
            1.0f
    });

    private float MIN_PADDING = 0.0f;
    private float lineRadius = 0;

    private float minLength = 0f;
    private float outArcR = 0f;  //外边框半径
    private float centerX = 0f;
    private float centerY = 0f;
    private float startAngle = 0f;
    private float offsetDegree = 5f;

    private Bitmap targetBitmap;
    RectF pointerRectF = new RectF(); //指针外部轮廓

    RectF bitmapRectF = new RectF();
    RectF innerArcRect = new RectF();
    RectF arcLineRect = new RectF(); //弧线范围
    RectF arcSplitLineRect = new RectF(); //分割线区域
    RectF arcRoundLineRect = new RectF();

    Paint.FontMetrics fontMetrics = new Paint.FontMetrics();
    Paint.FontMetricsInt fm = new Paint.FontMetricsInt();

    BounceInterpolator bounceInterpolator = new BounceInterpolator();

    public static class ColorBlock {
        int color;
        float ratio;

        public ColorBlock(float ratio, int color) {
            this.color = color;
            this.ratio = ratio;
        }

        static ColorBlock build(float ratio, int color) {
            ColorBlock cb = new ColorBlock(ratio, color);
            return cb;
        }
    }

    public final ColorBlock[] colorBlocks = {
            ColorBlock.build(0f, 0xffFF1D1D),
            ColorBlock.build(0.1f, 0xffFF1D1D),
            ColorBlock.build(0.2f, 0xffF04D11),
            ColorBlock.build(0.3f, 0xffF04D11),
            ColorBlock.build(0.4f, 0xffFEA315),
            ColorBlock.build(0.5f, 0xffFEA315),
            ColorBlock.build(0.6f, 0xffFEA315),
            ColorBlock.build(0.7f, 0xffF8DF38),
            ColorBlock.build(0.8f, 0xffF8DF38),
            ColorBlock.build(0.9f, 0xff10D659),
            ColorBlock.build(1.0f, 0xff10D659),

    };

    public SectionPointerMeterView(Context context) {
        this(context, null);
    }

    public SectionPointerMeterView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SectionPointerMeterView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaint();
        if (isInEditMode() || isDebug) {
            setMaxProgress(100);
            setProgress(25);
            setTagText("功效");
        }
    }

    public void setMaxProgress(int maxProgress) {
        if (maxProgress <= 0) {
            throw new IllegalArgumentException(" max progress must be postive num");
        }
        this.maxProgress = maxProgress;
        invalidate();
    }

    public void setProgress(int progress) {

        if (progress < 0) {
            throw new IllegalArgumentException("  progress must be no-nagtive num");
        }
        this.progress = progress;
        invalidate();
    }

    public void setProgress(int progress, boolean isAnimate) {
        if (progress < 0) {
            throw new IllegalArgumentException("  progress must be no-nagtive num");
        }
        if (!isAnimate) {
            setProgress(progress);
            return;
        }

        int current = this.progress;
        int target = progress;

        if (animatorProgress != null) {
            animatorProgress.cancel();
            animatorProgress = null;
        }
        if (target == current) {
            return;
        }
        startProgressAnimation(current, target);

    }

    private void startProgressAnimation(int current, int target) {
        ValueAnimator animator = ValueAnimator.ofInt(current, target);
        animator.setDuration(1100);
        animator.setInterpolator(bounceInterpolator);
        animatorProgress = animator;
        animatorProgress.addUpdateListener(this);
        animator.start();
    }

    @Override
    public void onAnimationUpdate(ValueAnimator animation) {
        this.progress = (int) animation.getAnimatedValue();
        invalidate();
    }

    public void setTagText(String tagText) {
        this.tagText = tagText;
    }

    private void initPaint() {
        mDisplayMetrics = getResources().getDisplayMetrics();
        mTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mTextPaint.setAntiAlias(true);
        MIN_PADDING = dp2px(1);
        lineRadius = dp2px(5);

    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);

        if (widthMode != MeasureSpec.EXACTLY) {
            widthSize = mDisplayMetrics.widthPixels;
        }

        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        if (heightMode != MeasureSpec.EXACTLY) {
            heightSize = widthSize / 2;
        }
        setMeasuredDimension(widthSize, heightSize);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        mContentHeight = (int) (h - MIN_PADDING * 2);
        mContentWidth = (int) (w - MIN_PADDING * 2);
        if (targetBitmap != null && targetBitmap.isRecycled()) {
            targetBitmap.recycle();
        }
        targetBitmap = null;

    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (isRelease) {
            return;
        }

        mTextPaint.setStyle(Paint.Style.STROKE);

        mTextPaint.setStrokeWidth(dp2px(20));
        float arcStrokeWidth = mTextPaint.getStrokeWidth();
        if (mContentWidth <= arcStrokeWidth || mContentHeight <= arcStrokeWidth) {
            return;
        }

        minLength = Math.min(mContentWidth, mContentHeight) - arcStrokeWidth;
        outArcR = (float) (minLength / (1f + Math.cos(Math.toRadians(MIN_ARC_ANGLE / 2))));
        centerX = getWidth() / 2f;
        centerY = outArcR + MIN_PADDING + arcStrokeWidth / 2;
        startAngle = (180f - MIN_ARC_ANGLE) / 2f + MIN_ARC_ANGLE;

        if (targetBitmap == null) {
            targetBitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        }
        targetBitmap.eraseColor(Color.TRANSPARENT);
        drawArcSection(new Canvas(targetBitmap), arcStrokeWidth);
        bitmapRectF.set(0, 0, getWidth(), getHeight());
        canvas.drawBitmap(targetBitmap, null, bitmapRectF, null);

        int saveCount = canvas.save();
        canvas.translate(centerX, centerY);

        float totalDegree = 360f - (MIN_ARC_ANGLE + offsetDegree * 2);
        float perDegree = totalDegree / 10f;
        mTextPaint.setStrokeWidth(dp2px(1));
        mTextPaint.setColor(Color.WHITE);
        mTextPaint.setStrokeCap(Paint.Cap.BUTT);
        for (int i = 0; i < colorBlocks.length; i++) {
            float angle = (float) Math.toRadians(startAngle + offsetDegree + i * perDegree);
            float sx = (float) (Math.cos(angle) * (outArcR - arcStrokeWidth / 2));
            float sy = (float) (Math.sin(angle) * (outArcR - arcStrokeWidth / 2));

            float ex = (float) (Math.cos(angle) * (outArcR - arcStrokeWidth / 2 - dp2px(5)));
            float ey = (float) (Math.sin(angle) * (outArcR - arcStrokeWidth / 2 - dp2px(5)));

            canvas.drawLine(sx, sy, ex, ey, mTextPaint);
        }

        drawPointer(canvas, outArcR);

        float innerArcR = outArcR / 2f;

        mTextPaint.setStyle(Paint.Style.STROKE);
        mTextPaint.setShader(colorShader);

        innerArcRect.left = -innerArcR;
        innerArcRect.right = innerArcR;
        innerArcRect.top = -innerArcR;
        innerArcRect.bottom = innerArcR;
        canvas.drawArc(innerArcRect, startAngle + offsetDegree, MAX_ARC_ANGLE - 2 * offsetDegree, false, mTextPaint);

        mTextPaint.setShader(null);

        canvas.restoreToCount(saveCount);

        mTextPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        drawTextBlock(canvas, centerX, centerY);
        drawTextScale(canvas, centerX, centerY, outArcR - arcStrokeWidth - dp2px(8));

    }

    /**
     * 绘制指针
     *
     * @param canvas
     * @param compassRadius
     */
    private void drawPointer(Canvas canvas, float compassRadius) {
        int count = canvas.save();
        float ratio = (progress * 1F / maxProgress);
        float CONTENT_MAX_ARC_ANGEL = (MAX_ARC_ANGLE - offsetDegree * 2);
        float progressAngle = ratio * (MAX_ARC_ANGLE - offsetDegree * 2);

        canvas.rotate(-(CONTENT_MAX_ARC_ANGEL) / 2f + progressAngle);
        pointerRectF.left = -dp2px(1);
        pointerRectF.right = dp2px(1);
        pointerRectF.top = -compassRadius * 2 / 3f;
        pointerRectF.bottom = 0;

        mTextPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        mTextPaint.setColor(0xee5191FF);

        canvas.drawRoundRect(pointerRectF, 0, 0, mTextPaint);

        canvas.restoreToCount(count);
    }

    private void drawArcSection(Canvas canvas, float strokeWidth) {


        float centerLineWidth = strokeWidth - lineRadius * 2;
        float degree = MAX_ARC_ANGLE * 2f / colorBlocks.length;

        int saveCount = canvas.save();
        canvas.translate(centerX, centerY);

        mTextPaint.setColor(0xffFF1D1D);  //圆弧 - 最左侧边缘
        drawArcRoundLine(canvas, outArcR, startAngle, degree, centerLineWidth);

        mTextPaint.setColor(0xff10D659);//圆弧 - 最右侧边缘
        drawArcRoundLine(canvas, outArcR, startAngle + MAX_ARC_ANGLE - degree, degree, centerLineWidth);

        mTextPaint.setStrokeWidth(strokeWidth); //圆弧 - 最做侧第二半圆
        mTextPaint.setColor(0xffF04D11);
        drawArcLine(canvas, outArcR, startAngle + degree, degree);


        mTextPaint.setColor(0xffF8DF38);  //圆弧 - 最右侧第二半圆
        drawArcLine(canvas, outArcR, startAngle + MAX_ARC_ANGLE - degree * 2, degree);

        //圆弧 - 顶部半圆
        mTextPaint.setColor(0xffFEA315);
        drawArcLine(canvas, outArcR, startAngle + degree * 2, degree + degree / 2);

        mTextPaint.setXfermode(MODE_CLEAR);
        drawSplitLines(canvas, outArcR, startAngle, degree, strokeWidth);
        mTextPaint.setXfermode(null);

        canvas.restoreToCount(saveCount);
    }

    /**
     *  分割线
     * @param canvas
     * @param outArcR
     * @param startAngle
     * @param degree
     * @param strokeWith
     */
    private void drawSplitLines(Canvas canvas, float outArcR, float startAngle, float degree, float strokeWith) {
        final float degreePadding = 5f;

        int color = mTextPaint.getColor();
        mTextPaint.setColor(Color.MAGENTA);
        mTextPaint.setStrokeWidth(strokeWith + dp2px(1));

        drawSplitLine(canvas, outArcR, startAngle + degree - degreePadding / 2, degreePadding / 2);

        drawSplitLine(canvas, outArcR, startAngle + degree * 2 - degreePadding / 2, degreePadding / 2);

        drawSplitLine(canvas, outArcR, (startAngle + degree * 2 + degree + degree / 2), degreePadding / 2);

        drawSplitLine(canvas, outArcR, startAngle + MAX_ARC_ANGLE - degree, degreePadding / 2);

        mTextPaint.setColor(color);
    }


    private void drawArcLine(Canvas canvas, float outArcR, float startAngle, float swipeAngle) {
        arcLineRect.left = -outArcR;
        arcLineRect.right = outArcR;
        arcLineRect.top = -outArcR;
        arcLineRect.bottom = outArcR;

        mTextPaint.setStrokeCap(Paint.Cap.BUTT);
        canvas.drawArc(arcLineRect, startAngle, swipeAngle, false, mTextPaint);

    }

    private void drawSplitLine(Canvas canvas, float outArcR, float startAngle, float swipeAngle) {
        arcSplitLineRect.left = -outArcR;
        arcSplitLineRect.right = outArcR;
        arcSplitLineRect.top = -outArcR;
        arcSplitLineRect.bottom = outArcR;

        mTextPaint.setStrokeCap(Paint.Cap.BUTT);
        canvas.drawArc(arcSplitLineRect, startAngle, swipeAngle, false, mTextPaint);

    }


    private void drawArcRoundLine(Canvas canvas, float outArcR, float startAngle, float swipeAngle, float centerLineWidth) {
        arcRoundLineRect.left = -outArcR;
        arcRoundLineRect.right = outArcR;
        arcRoundLineRect.top = -outArcR;
        arcRoundLineRect.bottom = outArcR;
        if (centerLineWidth <= 0) {
            //如果中间线宽为0，那么就没必要绘制圆角了，直接使用ROUND类型
            mTextPaint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawArc(arcRoundLineRect, startAngle, swipeAngle, false, mTextPaint);
        } else {

            mTextPaint.setStrokeCap(Paint.Cap.SQUARE);  //绘制中间圆弧
            mTextPaint.setStrokeWidth(centerLineWidth);
            canvas.drawArc(arcRoundLineRect, startAngle, swipeAngle, false, mTextPaint);

            //下面绘制两侧圆弧
            mTextPaint.setStrokeCap(Paint.Cap.ROUND);
            mTextPaint.setStrokeWidth(lineRadius * 2);

            arcRoundLineRect.left = -outArcR - centerLineWidth / 2;
            arcRoundLineRect.right = outArcR + centerLineWidth / 2;
            arcRoundLineRect.top = -outArcR - centerLineWidth / 2;
            arcRoundLineRect.bottom = outArcR + centerLineWidth / 2;

            canvas.drawArc(arcRoundLineRect, startAngle, swipeAngle, false, mTextPaint);

            RectF iArcRect = new RectF();
            iArcRect.left = -outArcR + centerLineWidth / 2;
            iArcRect.right = outArcR - centerLineWidth / 2;
            iArcRect.top = -outArcR + centerLineWidth / 2;
            iArcRect.bottom = outArcR - centerLineWidth / 2;
            canvas.drawArc(iArcRect, startAngle, swipeAngle, false, mTextPaint);
        }
    }

    private void drawTextScale(Canvas canvas, float centerX, float centerY, float pointerLength) {
        int id = canvas.save();
        canvas.translate(centerX, centerY);
        final String startText = "0%";
        final String endText = maxProgress + "%";

        mTextPaint.setTextSize(dp2px(12));

        float offsetAngle = (180 - MIN_ARC_ANGLE) / 2f; //计算从X轴方向逆时针的角度
        float sx = (float) (Math.cos(Math.toRadians((MIN_ARC_ANGLE + offsetAngle + offsetDegree))) * pointerLength);
        float sy = (float) (Math.sin(Math.toRadians((MIN_ARC_ANGLE + offsetAngle + offsetDegree))) * pointerLength);

        canvas.drawText(startText, sx - mTextPaint.measureText(startText) / 2, sy + getTextPaintBaseline(mTextPaint), mTextPaint);

        float x = (float) (Math.cos(Math.toRadians((offsetAngle - offsetDegree))) * pointerLength);
        float y = (float) (Math.sin(Math.toRadians((offsetAngle - offsetDegree))) * pointerLength);
        canvas.drawText(endText, x - mTextPaint.measureText(endText) / 2, y + getTextPaintBaseline(mTextPaint), mTextPaint);


        canvas.restoreToCount(id);
    }

    private void drawTextBlock(Canvas canvas, float centerX, float centerY) {

        float ratio = (progress * 1F / maxProgress);

        int id = canvas.save();
        canvas.translate(centerX, centerY);

        final String text = "+" + progress;
        ColorBlock colorBlock = computeColorBlock(ratio);

        if (colorBlock != null) {
            mTextPaint.setColor(colorBlock.color);
        }
        final float textSize = dp2px(40);
        final float textUnitSize = dp2px(20);
        final float textPadding = dp2px(2);
        final float topOffset = dp2px(5) * -1f;

        mTextPaint.setTextSize(textSize);
        mTextPaint.setFakeBoldText(true);
        final float textBaseline = getTextPaintBaseline(mTextPaint);
        float textWidth = mTextPaint.measureText(text);

        mTextPaint.setTextSize(textUnitSize);
        mTextPaint.setFakeBoldText(false);

        float textUnitWidth = mTextPaint.measureText(UNIT_PERCENT);
        float topTextWidth = textWidth + textUnitWidth + textPadding;


        mTextPaint.setTextSize(textSize);
        mTextPaint.setFakeBoldText(true);

        canvas.drawText(text, -topTextWidth / 2, textBaseline + topOffset, mTextPaint);

        mTextPaint.setTextSize(textUnitSize);
        mTextPaint.setFakeBoldText(false);
        canvas.drawText(UNIT_PERCENT, -topTextWidth / 2 + textWidth + textPadding, textBaseline + topOffset, mTextPaint);

        mTextPaint.setTextSize(dp2px(15));
        mTextPaint.setFakeBoldText(false);
        mTextPaint.setColor(0xddffffff);
        float bottomTextWidth = mTextPaint.measureText(tagText);

        canvas.drawText(tagText, -bottomTextWidth / 2, topOffset + textBaseline + getTextHeight(mTextPaint) + getTextPaintBaseline(mTextPaint), mTextPaint);
        canvas.restoreToCount(id);
    }

    //根据进度计算颜色范围，实现文字和指针的变色
    private ColorBlock computeColorBlock(float ratio) {
        if (disableComputeColorBlock) {
            return ColorBlock.build(ratio, Color.WHITE);
        }
        if (ratio <= 0) {
            return colorBlocks[0];
        }
        if (ratio >= 1f) {
            return colorBlocks[colorBlocks.length - 1];
        }
        for (int i = 0; i < colorBlocks.length; i++) {
            if (ratio > colorBlocks[i].ratio) {
                continue;
            }
            if (colorBlocks[i].ratio == ratio) {
                return colorBlocks[i];
            }
            int preIndex = i - 1;
            float dx = Math.abs(colorBlocks[i].ratio - ratio) - Math.abs(colorBlocks[preIndex].ratio - ratio);
            if (dx > 0) {
                return colorBlocks[preIndex];
            }
            return colorBlocks[i];
        }

        return ColorBlock.build(ratio, Color.WHITE);
    }

    public float dp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, mDisplayMetrics);
    }

    public float sp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, dp, mDisplayMetrics);
    }

    public static int argb(
            int alpha,
            int red,
            int green,
            int blue) {
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }


    //真实宽度 + 笔画上下两侧间隙（符合文本绘制基线）
    private  int getTextHeight(Paint paint) {
        paint.getFontMetricsInt(fm);
        int textHeight = ~fm.top - (~fm.top - ~fm.ascent) - (fm.bottom - fm.descent);
        return textHeight;
    }

    /**
     * 基线到中线的距离=(Descent+Ascent)/2-Descent
     * 注意，实际获取到的Ascent是负数。公式推导过程如下：
     * 中线到BOTTOM的距离是(Descent+Ascent)/2，这个距离又等于Descent+中线到基线的距离，即(Descent+Ascent)/2=基线到中线的距离+Descent。
     */

    public  float getTextPaintBaseline(Paint p) {
        p.getFontMetrics(fontMetrics);
        return (fontMetrics.descent - fontMetrics.ascent) / 2 - fontMetrics.descent;
    }


    public void setDisableComputeColorBlock(boolean disableComputeColorBlock) {
        this.disableComputeColorBlock = disableComputeColorBlock;
        invalidate();
    }
}
```

使用方式如下，总体上类似于ProgressBar的用法

```scss
meterView.setMaxProgress(200);
meterView.setTagText("强度");
meterView.setProgress(150)
```

### 四、总结

线头看似是简单的问题，但是也是容易被忽略的细节，绘制View时，一定要了解线头的意义，毕竟在渲染过程中，线头的种类也是非常多的。了解各种线头的绘制，可以帮助我们实现更复杂的组合，避免出现绘制不理想的情况。
