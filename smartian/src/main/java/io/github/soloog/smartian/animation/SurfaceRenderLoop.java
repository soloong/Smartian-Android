package io.github.soloog.smartian.animation;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.view.Surface;

/** Owns one drawing thread and one persistent bitmap. Surface ownership stays with the caller. */
final class SurfaceRenderLoop {
    interface Renderer {
        void resize(int width, int height);
        void draw(Canvas canvas);
    }

    private final Surface surface;
    private final Renderer renderer;
    private final int scale;
    private final Thread thread;
    private volatile long size;

    SurfaceRenderLoop(Surface surface, Renderer renderer, int scale) {
        this.surface = surface;
        this.renderer = renderer;
        this.scale = scale;
        thread = new Thread(this::render, "Smartian surface");
    }

    void start(int width, int height) {
        resize(width, height);
        thread.start();
    }

    void resize(int width, int height) {
        size = ((long) width << 32) | (height & 0xffffffffL);
    }

    void stop() {
        thread.interrupt();
        boolean interrupted = false;
        while (thread.isAlive()) {
            try {
                thread.join();
            } catch (InterruptedException exception) {
                interrupted = true;
            }
        }
        if (interrupted) Thread.currentThread().interrupt();
    }

    private void render() {
        Bitmap buffer = null;
        Canvas drawing = null;
        Rect bounds = new Rect();
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        long previousSize = -1;
        try {
            while (!Thread.currentThread().isInterrupted() && surface.isValid()) {
                long started = SystemClock.uptimeMillis();
                long currentSize = size;
                int width = (int) (currentSize >> 32);
                int height = (int) currentSize;
                if (width > 0 && height > 0) {
                    if (previousSize != currentSize) {
                        if (buffer != null) buffer.recycle();
                        buffer = Bitmap.createBitmap(Math.max(1, width / scale), Math.max(1, height / scale),
                                Bitmap.Config.ARGB_8888);
                        buffer.eraseColor(Color.BLACK);
                        drawing = new Canvas(buffer);
                        bounds.set(0, 0, width, height);
                        renderer.resize(buffer.getWidth(), buffer.getHeight());
                        previousSize = currentSize;
                    }
                    renderer.draw(drawing);
                    try {
                        Canvas frame = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                                ? surface.lockHardwareCanvas() : surface.lockCanvas(null);
                        try {
                            frame.drawColor(Color.BLACK);
                            frame.drawBitmap(buffer, null, bounds, paint);
                        } finally {
                            surface.unlockCanvasAndPost(frame);
                        }
                    } catch (IllegalArgumentException | IllegalStateException | Surface.OutOfResourcesException exception) {
                        android.util.Log.w("Smartian", "Surface rendering stopped", exception);
                        return;
                    }
                }
                Thread.sleep(Math.max(1L, 32L - (SystemClock.uptimeMillis() - started)));
            }
        } catch (InterruptedException expected) {
            Thread.currentThread().interrupt();
        } finally {
            if (buffer != null) buffer.recycle();
        }
    }
}
