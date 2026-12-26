package io.github.soloog.smartian;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

final class BitmapLabView extends View {
    private static final int WIDTH = 240;
    private static final int HEIGHT = 120;
    private static final String[] LABELS = {"Original", "Brightness", "Grayscale", "Otsu threshold"};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF tile = new RectF();
    private final Bitmap[] samples;
    private final float density;

    BitmapLabView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        Bitmap original = createSource();
        ColorMatrix brightness = new ColorMatrix();
        float[] values = brightness.getArray();
        values[4] = values[9] = values[14] = 46;
        ColorMatrix grayscale = new ColorMatrix();
        grayscale.setSaturation(0f);
        Bitmap gray = convert(original, grayscale);
        samples = new Bitmap[]{original, convert(original, brightness), gray, threshold(gray)};
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float gap = 12 * density;
        float labelSpace = 26 * density;
        float width = (getWidth() - gap) / 2f;
        float height = (getHeight() - gap) / 2f;
        if (width <= 0 || height <= labelSpace) {
            return;
        }
        paint.setTextSize(14 * density);
        paint.setColor(0xff263e54);
        for (int i = 0; i < samples.length; i++) {
            float left = (i % 2) * (width + gap);
            float top = (i / 2) * (height + gap);
            canvas.drawText(LABELS[i], left, top + 18 * density, paint);
            float imageWidth = Math.min(width, (height - labelSpace) * WIDTH / HEIGHT);
            tile.set(left, top + labelSpace, left + imageWidth,
                    top + labelSpace + imageWidth * HEIGHT / WIDTH);
            canvas.drawBitmap(samples[i], null, tile, paint);
        }
    }

    private static Bitmap createSource() {
        Bitmap source = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(source);
        Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
        brush.setShader(new LinearGradient(0, 0, WIDTH, HEIGHT,
                0xff12396b, 0xff65c5b7, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, WIDTH, HEIGHT, brush);
        brush.setShader(null);
        brush.setColor(0xffffc45a);
        canvas.drawCircle(79, 62, 36, brush);
        brush.setColor(0xff982e55);
        canvas.drawRoundRect(110, 28, 208, 94, 10, 10, brush);
        brush.setColor(Color.WHITE);
        brush.setTextSize(26);
        canvas.drawText("Aa", 141, 70, brush);
        return source;
    }

    private static Bitmap convert(Bitmap source, ColorMatrix matrix) {
        Bitmap result = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Paint filter = new Paint();
        filter.setColorFilter(new ColorMatrixColorFilter(matrix));
        new Canvas(result).drawBitmap(source, 0, 0, filter);
        return result;
    }

    private static Bitmap threshold(Bitmap grayscale) {
        int[] pixels = new int[WIDTH * HEIGHT];
        grayscale.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT);
        int[] histogram = new int[256];
        long totalIntensity = 0;
        for (int pixel : pixels) {
            int intensity = Color.red(pixel);
            histogram[intensity]++;
            totalIntensity += intensity;
        }
        int threshold = otsu(histogram, pixels.length, totalIntensity);
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = Color.red(pixels[i]) > threshold ? Color.WHITE : Color.BLACK;
        }
        return Bitmap.createBitmap(pixels, WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
    }

    private static int otsu(int[] histogram, int count, long totalIntensity) {
        int threshold = 0;
        int darkCount = 0;
        long darkIntensity = 0;
        double bestScore = -1;
        for (int level = 0; level < histogram.length; level++) {
            darkCount += histogram[level];
            darkIntensity += (long) level * histogram[level];
            int lightCount = count - darkCount;
            if (darkCount == 0 || lightCount == 0) {
                continue;
            }
            double darkMean = (double) darkIntensity / darkCount;
            double lightMean = (double) (totalIntensity - darkIntensity) / lightCount;
            double difference = darkMean - lightMean;
            double score = (double) darkCount * lightCount * difference * difference;
            if (score > bestScore) {
                bestScore = score;
                threshold = level;
            }
        }
        return threshold;
    }
}
