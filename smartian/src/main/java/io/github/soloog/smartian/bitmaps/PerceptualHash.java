package io.github.soloog.smartian.bitmaps;

import android.graphics.Bitmap;
import java.io.IOException;

/** DCT-based image fingerprints for visual similarity. Persist the algorithm version with hashes. */
public final class PerceptualHash {
    private static final int SIZE = 32;
    private static final int FREQUENCIES = 8;
    private static final double[][] BASIS = buildBasis();

    private PerceptualHash() {}

    public static long hash(Bitmap source) {
        Bitmap resized = Bitmap.createScaledBitmap(source, SIZE, SIZE, true);
        try {
            int[] pixels = BitmapUtil.readPixels(resized);
            double[][] horizontal = new double[SIZE][FREQUENCIES];
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    int gray = BitmapUtil.luminance(pixels[y * SIZE + x]);
                    for (int u = 0; u < FREQUENCIES; u++) horizontal[y][u] += gray * BASIS[u][x];
                }
            }
            double[] coefficients = new double[FREQUENCIES * FREQUENCIES];
            double sum = 0;
            for (int v = 0; v < FREQUENCIES; v++) {
                for (int u = 0; u < FREQUENCIES; u++) {
                    double coefficient = 0;
                    for (int y = 0; y < SIZE; y++) coefficient += BASIS[v][y] * horizontal[y][u];
                    coefficients[v * FREQUENCIES + u] = coefficient;
                    sum += coefficient;
                }
            }
            double mean = sum / coefficients.length;
            long bits = 0;
            for (int i = 0; i < coefficients.length; i++) {
                if (coefficients[i] > mean) bits |= 1L << i;
            }
            return bits;
        } finally {
            if (resized != source) resized.recycle();
        }
    }

    /** Compatibility entry point. Prefer hash(Bitmap) to keep ownership with the caller. */
    public static long dctImageHash(Bitmap source, boolean recycle) throws IOException {
        if (source == null || source.isRecycled()) throw new IOException("Invalid image");
        try {
            return hash(source);
        } finally {
            if (recycle) source.recycle();
        }
    }

    public static int hammingDistance(long first, long second) {
        return Long.bitCount(first ^ second);
    }

    private static double[][] buildBasis() {
        double[][] result = new double[FREQUENCIES][SIZE];
        for (int u = 0; u < FREQUENCIES; u++) {
            double scale = Math.sqrt((u == 0 ? 1.0 : 2.0) / SIZE);
            for (int x = 0; x < SIZE; x++) {
                result[u][x] = scale * Math.cos(u * Math.PI * (x + 0.5) / SIZE);
            }
        }
        return result;
    }
}
