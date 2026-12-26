package io.github.soloog.smartian.animation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import java.util.concurrent.ThreadLocalRandom;

/** Buffered glyph trails from articles/animation/buffered-code-rain.md. */
public final class CodeRainView extends SurfaceView implements SurfaceHolder.Callback {
    private static final String GLYPHS = "张三爱李四0123456789ANDROID";
    private SurfaceRenderLoop loop;

    public CodeRainView(Context context) {
        this(context, null);
    }

    public CodeRainView(Context context, AttributeSet attrs) {
        super(context, attrs);
        getHolder().addCallback(this);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        loop = new SurfaceRenderLoop(holder.getSurface(), new Rain(), 2);
        loop.start(holder.getSurfaceFrame().width(), holder.getSurfaceFrame().height());
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        if (loop != null) loop.resize(width, height);
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        if (loop != null) {
            loop.stop();
            loop = null;
        }
    }

    private static final class Rain implements SurfaceRenderLoop.Renderer {
        private static final int GLYPH_SIZE = 14;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int[] drops;
        private int rows;

        Rain() {
            paint.setTextSize(GLYPH_SIZE);
            paint.setColor(0xff73ff8d);
        }

        @Override
        public void resize(int width, int height) {
            drops = new int[Math.max(1, width / GLYPH_SIZE)];
            rows = Math.max(1, height / GLYPH_SIZE);
            for (int i = 0; i < drops.length; i++) {
                drops[i] = ThreadLocalRandom.current().nextInt(rows);
            }
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawColor(0x1a000000);
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < drops.length; i++) {
                int glyph = random.nextInt(GLYPHS.length());
                if (drops[i] > rows && random.nextInt(40) == 0) drops[i] = 0;
                canvas.drawText(GLYPHS, glyph, glyph + 1, i * GLYPH_SIZE, ++drops[i] * GLYPH_SIZE, paint);
            }
        }
    }
}
