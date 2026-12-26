package io.github.soloog.smartian.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.SurfaceTexture;
import android.util.AttributeSet;
import android.view.Surface;
import android.view.TextureView;
import androidx.core.graphics.BlendModeCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.PaintCompat;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

/** Particle trails from articles/animation/buffered-fireworks.md. Call startExplore() to launch. */
public final class FireExploreView extends TextureView implements TextureView.SurfaceTextureListener {
    private final AtomicBoolean launchRequested = new AtomicBoolean();
    private Surface surface;
    private SurfaceRenderLoop loop;

    public FireExploreView(Context context) {
        this(context, null);
    }

    public FireExploreView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setSurfaceTextureListener(this);
    }

    public void startExplore() {
        launchRequested.set(true);
    }

    /** Stops rendering until the framework supplies a new surface. Call on the UI thread. */
    public void release() {
        if (loop != null) {
            loop.stop();
            loop = null;
        }
        if (surface != null) {
            surface.release();
            surface = null;
        }
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture texture, int width, int height) {
        release();
        surface = new Surface(texture);
        loop = new SurfaceRenderLoop(surface, new Burst(), 2);
        loop.start(width, height);
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture texture, int width, int height) {
        if (loop != null) loop.resize(width, height);
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
        release();
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture texture) {}

    private final class Burst implements SurfaceRenderLoop.Renderer {
        private static final int COUNT = 300;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] hsl = {0f, 0.75f, 0.62f};
        private final Particle[] particles = new Particle[COUNT];
        private int width;
        private int height;

        Burst() {
            PaintCompat.setBlendMode(paint, BlendModeCompat.PLUS);
            for (int i = 0; i < COUNT; i++) particles[i] = new Particle();
        }

        @Override
        public void resize(int width, int height) {
            this.width = width;
            this.height = height;
            for (Particle particle : particles) particle.alpha = 0;
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawColor(0x22000000);
            if (launchRequested.getAndSet(false)) explode();
            for (Particle particle : particles) {
                if (particle.alpha < 3) continue;
                paint.setColor(particle.color);
                paint.setAlpha((int) particle.alpha);
                canvas.drawCircle(particle.x, particle.y, 1.6f, paint);
                particle.x += particle.dx;
                particle.y += particle.dy;
                particle.dx *= 0.95f;
                particle.dy = particle.dy * 0.95f + 0.16f;
                particle.alpha *= 0.93f;
            }
        }

        private void explode() {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < COUNT; i++) {
                Particle particle = particles[i];
                double angle = i * Math.PI * 2 / COUNT;
                float speed = (float) (random.nextDouble(0.15, 1) * Math.min(width, height) / 31f);
                hsl[0] = random.nextInt(360);
                particle.color = ColorUtils.HSLToColor(hsl);
                particle.x = width / 2f;
                particle.y = height / 2f;
                particle.dx = (float) (Math.cos(angle) * speed);
                particle.dy = (float) (Math.sin(angle) * speed);
                particle.alpha = 255;
            }
        }
    }

    private static final class Particle {
        float x;
        float y;
        float dx;
        float dy;
        float alpha;
        int color = Color.WHITE;
    }
}
