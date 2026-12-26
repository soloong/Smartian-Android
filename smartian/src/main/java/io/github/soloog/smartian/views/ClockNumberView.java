package io.github.soloog.smartian.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Looper;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.SparseIntArray;
import android.util.TypedValue;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

// Adapted from articles/views/lcd-digits.md.
public class ClockNumberView extends View {
    private DisplayMetrics displayMetrics;
    private TextPaint mPaint;
    private float lineWidth = 0l;
    private int number = 8;
    private NumberStroke numberStroke;

    public ClockNumberView(Context context) {
        this(context, null);
    }

    public ClockNumberView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ClockNumberView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        displayMetrics = context.getResources().getDisplayMetrics();
        initPaint();

        if (isInEditMode()) {
            number = 8;
        }
    }

    public void setNumber(int number) {
        if (number < -1 || number > 10) {
            throw new IllegalArgumentException("number should be between -1 and 10,current value " + number);
        }
        this.number = number;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            invalidate();
        } else {
            postInvalidate();
        }
    }

    public void setLineWidth(float lineWidth) {
        this.lineWidth = lineWidth;
        postInvalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (numberStroke == null) {
            numberStroke = new NumberStroke(w, h, lineWidth);
            return;
        }

        if (numberStroke.shouldResize(w, h, lineWidth)) {
            numberStroke.update(w, h, lineWidth);
        }
    }

    private void initPaint() {
        // 实例化画笔并打开抗锯齿
        mPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setStrokeCap(Paint.Cap.SQUARE);
        mPaint.setDither(true);
        lineWidth = dpTopx(6);
    }

    private float dpTopx(int dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);

        if (widthMode != MeasureSpec.EXACTLY) {
            widthSize = displayMetrics.widthPixels / 3;
        }

        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        if (heightMode != MeasureSpec.EXACTLY) {
            heightSize = displayMetrics.widthPixels / 3;
        }

        setMeasuredDimension(widthSize, heightSize);
    }


    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();

        if (w == 0 || h == 0) return;
        if (numberStroke == null) return;

        if (numberStroke.shouldResize(w, h, lineWidth)) {
            numberStroke.update(w, h, lineWidth);
        }

        List<StrokePath> strokeNumberPaths = numberStroke.getStorkePaths(number);
        if (strokeNumberPaths == null) return;
        List<StrokePath> strokePaths = numberStroke.getStrokePaths();

        int restoreId = canvas.save();
        canvas.translate(w / 2f, h / 2f);

        for (int i = 0; i < strokePaths.size(); i++) {
            StrokePath sp = strokePaths.get(i);
            if (strokeIsInPath(sp, strokeNumberPaths)) {
                mPaint.setColor(Color.DKGRAY);
                canvas.drawPath(sp, mPaint);
            } else {
                mPaint.setColor(0xeeeeeeee);
                canvas.drawPath(sp, mPaint);
            }
        }
        canvas.restoreToCount(restoreId);
    }

    private boolean strokeIsInPath(StrokePath sp, List<StrokePath> strokeNumberPaths) {
        if (strokeNumberPaths == null || strokeNumberPaths.size() == 0) {
            return false;
        }
        for (int i = 0; i < strokeNumberPaths.size(); i++) {
            if (strokeNumberPaths.get(i) == sp) {
                return true;
            }
        }
        return false;
    }


    public static class NumberStroke {

        private int width;
        private int height;
        private float xLineLength = 0;
        private float yLineLength = 0;
        private float lineWidth = 0l;
        private final SparseIntArray numberTables = new SparseIntArray();
        private final List<StrokePath> strokePaths = new ArrayList<StrokePath>();

        public NumberStroke(int width, int height, float lineWidth) {
            this.update(width, height, lineWidth);

        }

        List<StrokePath> getStorkePaths(int num) {
            int integer = numberTables.get(num, 0);
            if (integer == 0) return null;

            List<StrokePath> strokeNumPaths = new ArrayList<>();
            for (int i = 0; i < strokePaths.size(); i++) {
                StrokePath sp = strokePaths.get(i);
                if ((sp.flag & integer) != 0) {
                    strokeNumPaths.add(sp);
                }

            }

            if (strokeNumPaths.isEmpty()) {
                return null;
            }
            return strokeNumPaths;
        }

        private void initStrokePath() {
            strokePaths.clear();

            StrokePath[] paths = {
                    getLeftTopLine(),    //0b0000001
                    getTopLine(),        //0b0000010
                    getRightTopLine(),   //0b0000100
                    getRightBottomLine(),//0b0001000
                    getBottomLine(),     //0b0010000
                    getLeftBottomLine(), //0b0100000
                    getCenterLine()      //0b1000000
            };

            for (int i = 0; i < paths.length; i++) {
                paths[i].flag = 1 << i;
                strokePaths.add(paths[i]);
            }

            numberTables.put(-1, 0b1000000);
            numberTables.put(0, 0b0111111);
            numberTables.put(1, 0b0001100);
            numberTables.put(2, 0b1110110);
            numberTables.put(3, 0b1011110);
            numberTables.put(4, 0b1001101);
            numberTables.put(5, 0b1011011);
            numberTables.put(6, 0b1111011);
            numberTables.put(7, 0b0001110);
            numberTables.put(8, 0b1111111);
            numberTables.put(9, 0b1011111);

        }


        private StrokePath getLeftTopLine() {
            StrokePath path = new StrokePath();
            path.moveTo(-xLineLength / 2, -yLineLength + lineWidth / 2);
            path.lineTo(-xLineLength / 2, -lineWidth / 2);
            path.lineTo(-xLineLength / 2 + lineWidth, -lineWidth);
            path.lineTo(-xLineLength / 2 + lineWidth, -yLineLength + lineWidth + lineWidth / 2);
            path.close();

            return path;
        }

        private StrokePath getLeftBottomLine() {
            StrokePath path = new StrokePath();
            path.moveTo(-xLineLength / 2, yLineLength - lineWidth / 2);
            path.lineTo(-xLineLength / 2, lineWidth / 2);
            path.lineTo(-xLineLength / 2 + lineWidth, lineWidth);
            path.lineTo(-xLineLength / 2 + lineWidth, yLineLength - lineWidth - lineWidth / 2);
            path.close();

            return path;
        }


        private StrokePath getTopLine() {
            StrokePath path = new StrokePath();
            path.moveTo(-xLineLength / 2, -yLineLength);
            path.lineTo(xLineLength / 2, -yLineLength);
            path.lineTo(xLineLength / 2 - lineWidth, -yLineLength + lineWidth);
            path.lineTo(-xLineLength / 2 + lineWidth, -yLineLength + lineWidth);
            path.close();

            return path;
        }


        private StrokePath getCenterLine() {

            StrokePath path = new StrokePath();
            path.moveTo(-xLineLength / 2, 0);
            path.lineTo(-xLineLength / 2 + lineWidth, -lineWidth / 2);
            path.lineTo(xLineLength / 2 - lineWidth, -lineWidth / 2);

            path.lineTo(xLineLength / 2, 0);
            path.lineTo(xLineLength / 2 - lineWidth, lineWidth / 2);
            path.lineTo(-xLineLength / 2 + lineWidth, lineWidth / 2);

            path.close();

            return path;
        }

        private StrokePath getBottomLine() {
            StrokePath path = new StrokePath();
            path.moveTo(-xLineLength / 2, yLineLength);
            path.lineTo(xLineLength / 2, yLineLength);
            path.lineTo(xLineLength / 2 - lineWidth, yLineLength - lineWidth);
            path.lineTo(-xLineLength / 2 + lineWidth, yLineLength - lineWidth);
            path.close();

            return path;
        }


        private StrokePath getRightBottomLine() {
            StrokePath path = new StrokePath();
            path.moveTo(xLineLength / 2, yLineLength - lineWidth / 2);
            path.lineTo(xLineLength / 2, lineWidth / 2);
            path.lineTo(xLineLength / 2 - lineWidth, lineWidth);
            path.lineTo(xLineLength / 2 - lineWidth, yLineLength - lineWidth - lineWidth / 2);
            path.close();

            return path;
        }


        private StrokePath getRightTopLine() {
            StrokePath path = new StrokePath();
            path.moveTo(xLineLength / 2, -yLineLength + lineWidth / 2);
            path.lineTo(xLineLength / 2, -lineWidth / 2);
            path.lineTo(xLineLength / 2 - lineWidth, -lineWidth);
            path.lineTo(xLineLength / 2 - lineWidth, -yLineLength + lineWidth + lineWidth / 2);
            path.close();

            return path;
        }


        public void update(int w, int h, float lineWidth) {
            this.width = w;
            this.height = h;

            this.xLineLength = w;
            this.yLineLength = h / 2;
            this.lineWidth = lineWidth;

            initStrokePath();
        }


        public boolean shouldResize(int w, int h, float lineWidth) {

            return w != this.width || h != this.height || lineWidth != this.lineWidth;
        }

        public List<StrokePath> getStrokePaths() {
            return strokePaths;
        }
    }

    static class StrokePath extends Path {
        private int flag = 0;

        public void setFlag(int flag) {
            this.flag = flag;
        }

        public int getFlag() {
            return flag;
        }
    }

}
