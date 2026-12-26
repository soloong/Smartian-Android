package io.github.soloog.smartian.geometry;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Camera;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.RectF;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static android.graphics.Color.alpha;
import static android.graphics.Color.blue;
import static android.graphics.Color.green;
import static android.graphics.Color.red;
import static java.lang.Math.max;

// Adapted from articles/geometry/sphere-texture.md.
public class Smartian3D3View extends View {

    private TextPaint mCommonPaint;
    private DisplayMetrics mDM;
    private Matrix matrix = new Matrix();
    private final Camera camera = new Camera();
    private final RectF tile = new RectF();
    double xr = Math.toRadians(5f);  //绕x轴旋转
    double yr = Math.toRadians(2f);  //绕y轴旋转;
    double zr = 0;
    private List<Point> pointList = new ArrayList<>();
    private Random random = new Random();
    private final List<Bitmap> bitmaps = new ArrayList<>();

    /** Sets the caller-owned textures used by the rotating sphere. */
    public void setTextures(List<Bitmap> textures) {
        bitmaps.clear();
        if (textures != null) {
            for (Bitmap texture : textures) {
                if (texture != null && !texture.isRecycled()) bitmaps.add(texture);
            }
        }
        invalidate();
    }

    public Smartian3D3View(Context context) {
        this(context, null);
    }

    public Smartian3D3View(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaint();
    }

    private void initPaint() {
        mDM = getResources().getDisplayMetrics();
        //否则提供给外部纹理绘制
        mCommonPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        mCommonPaint.setAntiAlias(true);
        mCommonPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        mCommonPaint.setStrokeCap(Paint.Cap.ROUND);
        mCommonPaint.setFilterBitmap(true);
        mCommonPaint.setDither(true);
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
        if (width < 1) return;
        int height = getHeight();
        if (height < 1) return;

        float radius = Math.min(width, height) / 3f;
        int save = canvas.save();
        canvas.translate(width / 2f, height / 2f);


        for (int i = 0; i < pointList.size(); i++) {

            Point point = pointList.get(i);

            rotateX(point,xr);
            rotateY(point,yr);
            rotateZ(point,zr);

            // 透视除法，z轴向内的方向
            float scale = (radius + point.z) / (2 * radius);
            point.scale = Math.max(scale, 0.35f);
        }

        mCommonPaint.setStyle(Paint.Style.STROKE);
        mCommonPaint.setColor(Color.GRAY);
        canvas.drawCircle(0,0,radius,mCommonPaint);
        mCommonPaint.setStyle(Paint.Style.FILL);

        //排序，先画背面的，再画正面的
        Collections.sort(pointList, comparator);

        for (int i = 0; i < pointList.size(); i++) {

            int saveCount = canvas.save();
            Point point = pointList.get(i);

            float positionX = point.x;
            float positionY = point.y;
            double rx = Math.sqrt(Math.max(0, radius * radius - positionX * positionX));
            float rotationX = (float) -Math.asin(rx == 0 ? 0 : clamp(positionY / rx));
            float rotationY = (float) -Math.asin(clamp(-positionX / radius));

            matrix.reset();
            camera.save();
            //先旋转X，再旋转Y，顺序不能变
            camera.rotateX((float) Math.toDegrees(rotationX));
            camera.rotateY((float) Math.toDegrees(rotationY));
            camera.getMatrix(matrix);
            camera.restore();

            matrix.postTranslate(point.x, point.y);
            canvas.concat(matrix);
            float halfSize = radius * point.scale * 0.21f;
            mCommonPaint.setColor(point.color);
            mCommonPaint.setAlpha((int) (255 * point.scale));
            if (bitmaps.isEmpty()) {
                canvas.drawCircle(0, 0, halfSize, mCommonPaint);
            } else {
                Bitmap texture = bitmaps.get(point.textureIndex % bitmaps.size());
                if (!texture.isRecycled()) {
                    tile.set(-halfSize, -halfSize, halfSize, halfSize);
                    canvas.drawBitmap(texture, null, tile, mCommonPaint);
                }
            }
            canvas.restoreToCount(saveCount);

        }
        canvas.restoreToCount(save);
        if (isShown()) postInvalidateDelayed(32);

    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        pointList.clear();
        float radius = Math.min(width, height) / 3f;
        if (radius <= 0) return;
        int count = 20;
        for (int i = 0; i < count; i++) {
            double inclination = Math.acos(1.0 - (2.0 * i + 1.0) / count);
            double azimuth = Math.sqrt(count * Math.PI) * inclination;
            Point point = new Point();
            point.x = (float) (radius * Math.cos(azimuth) * Math.sin(inclination));
            point.y = (float) (radius * Math.sin(azimuth) * Math.sin(inclination));
            point.z = (float) (radius * Math.cos(inclination));
            point.color = argb(random.nextFloat(), random.nextFloat(), random.nextFloat());
            point.textureIndex = i;
            pointList.add(point);
        }
    }

    private static double clamp(double value) {
        return Math.max(-1d, Math.min(1d, value));
    }

    private void rotateZ(Point point, double zr) {

        // 绕Z轴旋转,乘以Z轴的旋转矩阵

        float x = point.x;
        float y = point.y;
        float z = point.z;

        point.x = (float) (x * Math.cos(zr) + y * -Math.sin(zr));
        point.y = (float) (x * Math.sin(zr) + y * Math.cos(zr));
        point.z = z;
    }

    private void rotateY(Point point, double yr) {
        //绕Y轴旋转，乘以Y轴的旋转矩阵
        float x = point.x;
        float y = point.y;
        float z = point.z;

        point.x = (float) (x * Math.cos(yr) + z * Math.sin(yr));
        point.y = y;
        point.z = (float) (x * -Math.sin(yr) + z * Math.cos(yr));
    }

    private void rotateX(Point point, double xr) {
        //绕X轴旋转，乘以X轴的旋转矩阵
        float x = point.x;
        float y = point.y;
        float z = point.z;

        point.x = x;
        point.y = (float) (y * Math.cos(xr) + z * -Math.sin(xr));
        point.z = (float) (y * Math.sin(xr) + z * Math.cos(xr));
    }

    private final Comparator<Point> comparator = new Comparator<Point>() {
        @Override
        public int compare(Point left, Point right) {
            if (left.scale - right.scale > 0) {
                return 1;
            }
            if (left.scale == right.scale) {
                return 0;
            }
            return -1;
        }
    };

    static class Point {
        int textureIndex;
        private int color;
        private float x;
        private float y;
        private float z;

        private float scale = 1f;
    }


    public static int argb(float red, float green, float blue) {
        return ((int) (1 * 255.0f + 0.5f) << 24) |
                ((int) (red * 255.0f + 0.5f) << 16) |
                ((int) (green * 255.0f + 0.5f) << 8) |
                (int) (blue * 255.0f + 0.5f);
    }

}
