package io.github.soloog.smartian.bitmaps;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.os.Build;

/** Bitmap operations from the image processing article. Inputs remain caller-owned. */
public final class BitmapUtil {
    private BitmapUtil() {}

    public static Bitmap bitmap2GrayBitmap(Bitmap source) {
        ColorMatrix matrix = new ColorMatrix();
        matrix.setSaturation(0f);
        return apply(source, matrix);
    }

    public static Bitmap bitmap2LightBitmap(Bitmap source) {
        return adjustBrightness(source, 50);
    }

    public static Bitmap adjustBrightness(Bitmap source, int offset) {
        ColorMatrix matrix = new ColorMatrix();
        float[] values = matrix.getArray();
        values[4] = values[9] = values[14] = offset;
        return apply(source, matrix);
    }

    public static Bitmap grayBitmap2BinaryBitmap(Bitmap source, boolean reverse) {
        return threshold(source, readPixels(source), 128, reverse);
    }

    public static Bitmap grayAverageBitmap2BinaryBitmap(Bitmap source) {
        int[] pixels = readPixels(source);
        long sum = 0;
        for (int pixel : pixels) sum += luminance(pixel);
        return threshold(source, pixels, (int) (sum / pixels.length), false);
    }

    public static Bitmap bitmap2OTSUBitmap(Bitmap source) {
        int[] pixels = readPixels(source);
        int[] histogram = new int[256];
        long sum = 0;
        for (int pixel : pixels) {
            int intensity = luminance(pixel);
            histogram[intensity]++;
            sum += intensity;
        }
        int boundary = (int) (sum / pixels.length);
        int darkCount = 0;
        long darkSum = 0;
        double bestScore = -1;
        for (int level = 0; level < histogram.length; level++) {
            darkCount += histogram[level];
            darkSum += (long) level * histogram[level];
            int lightCount = pixels.length - darkCount;
            if (darkCount == 0 || lightCount == 0) continue;
            double difference = (double) darkSum / darkCount - (double) (sum - darkSum) / lightCount;
            double score = (double) darkCount * lightCount * difference * difference;
            if (score > bestScore) {
                bestScore = score;
                boundary = level;
            }
        }
        return threshold(source, pixels, boundary, false);
    }

    private static Bitmap threshold(Bitmap source, int[] pixels, int boundary, boolean reverse) {
        for (int i = 0; i < pixels.length; i++) {
            boolean light = luminance(pixels[i]) > boundary;
            pixels[i] = light != reverse ? Color.WHITE : Color.BLACK;
        }
        Bitmap result = Bitmap.createBitmap(pixels, source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        result.setDensity(source.getDensity());
        return result;
    }

    private static Bitmap apply(Bitmap source, ColorMatrix matrix) {
        Bitmap readable = softwareBitmap(source);
        try {
            Bitmap result = Bitmap.createBitmap(source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
            result.setDensity(source.getDensity());
            Paint paint = new Paint();
            paint.setColorFilter(new ColorMatrixColorFilter(matrix));
            new Canvas(result).drawBitmap(readable, 0, 0, paint);
            return result;
        } finally {
            if (readable != source) readable.recycle();
        }
    }

    static Bitmap softwareBitmap(Bitmap source) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && source.getConfig() == Bitmap.Config.HARDWARE) {
            Bitmap copy = source.copy(Bitmap.Config.ARGB_8888, false);
            if (copy == null) throw new IllegalArgumentException("Cannot read hardware bitmap");
            copy.setDensity(source.getDensity());
            return copy;
        }
        return source;
    }

    static int[] readPixels(Bitmap source) {
        Bitmap readable = softwareBitmap(source);
        try {
            int width = readable.getWidth();
            int height = readable.getHeight();
            int[] pixels = new int[width * height];
            readable.getPixels(pixels, 0, width, 0, 0, width, height);
            return pixels;
        } finally {
            if (readable != source) readable.recycle();
        }
    }

    static int luminance(int color) {
        return (38 * Color.red(color) + 75 * Color.green(color) + 15 * Color.blue(color)) >> 7;
    }
}
