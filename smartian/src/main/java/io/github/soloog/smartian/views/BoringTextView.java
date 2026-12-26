package io.github.soloog.smartian.views;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.text.BoringLayout;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import io.github.soloog.smartian.R;

// Adapted from articles/views/textview-performance.md.
public class BoringTextView extends View {

    private static final int ANY_WIDTH = -1;
    private static final String TAG = "BoringTextView";
    private TextPaint mTextPaint;
    private DisplayMetrics mDisplayMetrics;
    private int mContentHeight = 0;
    private int mContentWidth = 0;
    private Layout mLayout;
    private Layout mHintLayout;
    private int mTextColor;
    private ColorStateList mTextColorStateList;
    private CharSequence mText = "";
    private boolean mIncludeFontPadding = false;
    private int measureWidthMode = -1;
    // fixed: mSpacingMult in android 4.4 must be greater 0
    private final float mLineSpacingMult = 1.0f;
    private final float mLineSpacingAdd = 0.0f;

    public static final BoringLayout.Metrics UNKNOWN_BORING = new BoringLayout.Metrics();


    public BoringTextView(Context context) {
        this(context, null);
    }

    public BoringTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaint(context, attrs, 0, 0);

    }

    public BoringTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaint(context, attrs, defStyleAttr, 0);
    }

    public BoringTextView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initPaint(context, attrs, defStyleAttr, defStyleRes);
    }

    private void initPaint(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        Resources resources = getResources();
        mDisplayMetrics = resources.getDisplayMetrics();
        mTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mTextPaint.setAntiAlias(true);
        mTextPaint.setStyle(Paint.Style.FILL);
        mTextPaint.setTextSize(dp2px(12));
        mTextColorStateList = ColorStateList.valueOf(Color.GRAY);

        TypedArray attributes = context.obtainStyledAttributes(
                attrs, R.styleable.BoringTextView, defStyleAttr, defStyleRes);
        try {
            CharSequence text = attributes.getText(R.styleable.BoringTextView_android_text);
            if (text != null) mText = text;
            ColorStateList colors = attributes.getColorStateList(R.styleable.BoringTextView_android_textColor);
            if (colors != null) mTextColorStateList = colors;
            mTextPaint.setTextSize(attributes.getDimension(
                    R.styleable.BoringTextView_android_textSize, mTextPaint.getTextSize()));
            mIncludeFontPadding = attributes.getBoolean(
                    R.styleable.BoringTextView_android_includeFontPadding, false);
        } finally {
            attributes.recycle();
        }

        setTextColor(mTextColorStateList);

    }

    public int getTextLineHeight(){
        if(mLayout == null){
            mLayout = buildTextLayout(mText,ANY_WIDTH);
        }
        return computeTextHeight(mTextPaint);
    }
    private int computeTextHeight(Paint paint) {
        return getTextLayoutHeight(mLayout);
    }

    public void setTypeface(Typeface tf, int style) {
        if (style > 0) {
            if (tf == null) {
                tf = Typeface.defaultFromStyle(style);
            } else {
                tf = Typeface.create(tf, style);
            }

            setTypeface(tf);
            // now compute what (if any) algorithmic styling is needed
            int typefaceStyle = tf != null ? tf.getStyle() : 0;
            int styleFlags = style & ~typefaceStyle;
            mTextPaint.setFakeBoldText((styleFlags & Typeface.BOLD) != 0);
            mTextPaint.setTextSkewX((styleFlags & Typeface.ITALIC) != 0 ? -0.25f : 0);
        } else {
            mTextPaint.setFakeBoldText(false);
            mTextPaint.setTextSkewX(0);
            setTypeface(tf);
        }
    }

    public void setFakeBoldText(boolean isBold){
        mTextPaint.setFakeBoldText(isBold);
    }

    public void setTypeface(Typeface tf) {
        if (mTextPaint.getTypeface() != tf) {
            mTextPaint.setTypeface(tf);
            if (mLayout != null) {
                requestLayout();
                invalidate();
            }
        }
    }

    public Typeface getTypeface() {
        if (mTextPaint != null) {
            return mTextPaint.getTypeface();
        }
        return null;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int defaultWidth = MeasureSpec.getSize(widthMeasureSpec);
        if (measureWidthMode != -1 && measureWidthMode != widthMode) {
            mHintLayout = null;
        }
        int widthSize = defaultWidth;

        if (widthMode != MeasureSpec.EXACTLY) {
            if (mHintLayout == null) {
                //在setText时已经计算过了，直接复用mHintLayout
                mLayout = buildTextLayout(this.mText, ANY_WIDTH);
            } else {
                mLayout = mHintLayout;
            }

            float layoutWidth = mLayout != null ? mLayout.getWidth() : 0;
            if(layoutWidth <= 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.N){
                float measuredTextWidth = mTextPaint.measureText(this.mText.toString());
                if((layoutWidth  - measuredTextWidth) >= mDisplayMetrics.density){
                    layoutWidth = measuredTextWidth;
                }
            }
            int requestWidth = (int) ((getPaddingRight() + getPaddingLeft()) + layoutWidth);

            if(widthMode == MeasureSpec.AT_MOST){
                widthSize = Math.min(requestWidth,defaultWidth);
            }else {
                widthSize = requestWidth;
            }

        } else {
            if (mHintLayout == null) {
                int contentWidth = (widthSize - (getPaddingRight() + getPaddingLeft()));
                mLayout = buildTextLayout(this.mText, contentWidth);
            } else {
                mLayout = mHintLayout;
            }
        }

        int defaultHeight = MeasureSpec.getSize(heightMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = defaultHeight;

        if (heightMode != MeasureSpec.EXACTLY) {
            int desireHeight = getTextLayoutHeight(mLayout);
            Log.d(TAG, "desireHeight = " + desireHeight + ",defaultHeight=" + defaultHeight);
            heightSize = (getPaddingTop() + getPaddingBottom()) + desireHeight;
            if (heightMode == MeasureSpec.AT_MOST) {
                heightSize = Math.min(defaultHeight, heightSize);
            }
        }

        setMeasuredDimension(widthSize, heightSize);
        Log.i(TAG, "widthSize=" + widthSize + ", heightSize=" + heightSize + ",paddingTop=" + getPaddingTop() + ",paddingBottom=" + getPaddingBottom());
        if (widthSize == defaultWidth) {
            if (measureWidthMode == -1) {
                measureWidthMode = widthMode;
            }
        } else {
            measureWidthMode = widthMode;
        }
        mHintLayout = null;
    }


    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        measureWidthMode = -1;
    }

    @Override
    public void setLayoutParams(ViewGroup.LayoutParams params) {
        measureWidthMode = -1;
        super.setLayoutParams(params);
    }

    private int getTextLayoutHeight(Layout layout) {
        if (layout == null) {
            return 0;
        }
        int desireHeight = layout.getHeight();
        if (desireHeight <= 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            Paint.FontMetricsInt fm = mTextPaint.getFontMetricsInt();
            float baseLineHeight = fm.bottom - fm.top;
            float calculatedSingleLineHeight = baseLineHeight * mLineSpacingMult + mLineSpacingAdd;
            // 最终的单行高度
            int singleLineHeight = Math.round(calculatedSingleLineHeight);
            int lineCount = layout.getLineCount();
            desireHeight = lineCount * singleLineHeight;
        }
        return desireHeight;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mContentHeight = (h - getPaddingTop() - getPaddingBottom());
        mContentWidth = (w - getPaddingLeft() - getPaddingRight());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float strokeWidth = mTextPaint.getStrokeWidth() * 2;
        if (mContentWidth <= strokeWidth || mContentHeight <= strokeWidth) {
            return;
        }
        int save = canvas.save();
        canvas.translate(getPaddingLeft(), getPaddingTop());
        if (mLayout != null) {
            mLayout.draw(canvas);
        }
        canvas.restoreToCount(save);
    }

    public void setText(final CharSequence text) {
        CharSequence targetText = text == null ? "" : text;
        if (mLayout != null && TextUtils.equals(targetText, this.mText)) {
            return;
        }
        this.mText = targetText;
        if (!isAttachedToWindow()) {
            mLayout = null;
            mHintLayout = null;
            return;
        }
        if (measureWidthMode == -1) {
            mLayout = null;
            mHintLayout = null;
            requestLayout();
            invalidate();
            return;
        }
        if(measureWidthMode == MeasureSpec.EXACTLY && getMeasuredWidth() <= 0){
            mLayout = null;
            mHintLayout = null;
            requestLayout();
            invalidate();
            return;
        }

        final int width = ANY_WIDTH;
        mHintLayout = buildTextLayout(text, width);
        int desireWidth = mHintLayout.getWidth() + getPaddingLeft() + getPaddingRight();
        int desireHeight = getTextLayoutHeight(mHintLayout)+ getPaddingTop() + getPaddingBottom();

        Log.i(TAG, "desireWidth=" + desireWidth + ",desireHeight=" + desireHeight);
        if (desireWidth != getWidth() || desireHeight != getHeight()) {
            mLayout = null;
            requestLayout();
        } else {
            mLayout = mHintLayout;
            mHintLayout = null;
        }
        invalidate();
    }

    protected Layout buildTextLayout(CharSequence text, int wantWidth) {
        // fixed: Chinese word is not boring in android 4.4，在Android 4.4长度可能小于measureText测量的
        float measureTextWidth = mTextPaint.measureText(text, 0, text.length());
        BoringLayout.Metrics boring = BoringLayout.isBoring(text, mTextPaint,UNKNOWN_BORING);

        float spaceDx = (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) ? 0.05F : 0;

        float lineSpaceMult = mLineSpacingMult + spaceDx;
        if (lineSpaceMult < 1F) {
            lineSpaceMult = 1.0f;
        }
        if (boring != null) {
            int outWidth = wantWidth != ANY_WIDTH ? wantWidth : (int) (Math.max(boring.width,measureTextWidth));
            return BoringLayout.make(text, mTextPaint,
                    outWidth,
                    Layout.Alignment.ALIGN_NORMAL,
                    spaceDx == 0 ? 0F : lineSpaceMult,
                    mLineSpacingAdd,
                    boring,
                    mIncludeFontPadding);
        }


        //fix Android  4.4  mLineSpacingMult 必须大于0
        float desiredWidthForStaticLayout = StaticLayout.getDesiredWidth(text, mTextPaint);
        int desiredWidth = (int) (Math.max(desiredWidthForStaticLayout,measureTextWidth) + 0.5f);
        int outWidth = wantWidth != ANY_WIDTH ? wantWidth : desiredWidth;
        Log.d(TAG, "buildTextLayout staticLayout=" + wantWidth + ",desiredWidth=" + desiredWidth);
        StaticLayout staticLayout = new StaticLayout(text,
                mTextPaint,
                outWidth,
                Layout.Alignment.ALIGN_NORMAL,
                lineSpaceMult,
                mLineSpacingAdd,
                mIncludeFontPadding);
        return staticLayout;
    }

    public float dp2px(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, mDisplayMetrics);
    }

    public void setIncludeFontPadding(boolean includePad) {
        this.mIncludeFontPadding = includePad;
        mHintLayout = null;
        mLayout = null;
        requestLayout();
        invalidate();
    }

    public void setTextColor(int color) {
        ColorStateList colorStateList = ColorStateList.valueOf(color);
        setTextColor(colorStateList);
    }

    public void setTextColor(ColorStateList colorStateList) {
        if (colorStateList == null) return;
        final int[] drawableState = getDrawableState();
        int forStateColor = colorStateList.getColorForState(drawableState, 0);
        mTextColor = forStateColor;
        mTextColorStateList = colorStateList;
        mTextPaint.setColor(forStateColor);
        postInvalidate();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if(mTextColorStateList!=null && mTextColorStateList.isStateful()) {
            setTextColor(mTextColorStateList);
        }
    }


    public int getCurrentTextColor() {
        return mTextColor;
    }

    public void setTextSize(float textSize) {
        mTextPaint.setTextSize(textSize);
    }

    public TextPaint getPaint() {
        return mTextPaint;
    }

    public CharSequence getText() {
        return mText;
    }

    public float getTextWidth() {
        if(TextUtils.isEmpty(mText)) {
            return 0;
        }
        float measureText = mTextPaint.measureText(mText.toString());
        return measureText;
    }
}
