package io.github.soloog.smartian;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import io.github.soloog.smartian.animation.CircleFireView;
import io.github.soloog.smartian.animation.CodeRainView;
import io.github.soloog.smartian.animation.FireExploreView;
import io.github.soloog.smartian.animation.FireView;
import io.github.soloog.smartian.animation.FluidLoadingView;
import io.github.soloog.smartian.animation.HeartBeatView;
import io.github.soloog.smartian.animation.LoadingView;
import io.github.soloog.smartian.animation.MatrixCircleLearningView;
import io.github.soloog.smartian.animation.MatrixLearningView;
import io.github.soloog.smartian.animation.ParticleShaderView;
import io.github.soloog.smartian.animation.SpeechRadarView;
import io.github.soloog.smartian.animation.WordParticleView;
import io.github.soloog.smartian.bitmaps.BitmapMosaicView;
import io.github.soloog.smartian.bitmaps.BitmapUtil;
import io.github.soloog.smartian.bitmaps.ConvexLensView;
import io.github.soloog.smartian.bitmaps.MosaicView;
import io.github.soloog.smartian.bitmaps.PeekMagnifierView;
import io.github.soloog.smartian.bitmaps.PerceptualHash;
import io.github.soloog.smartian.bitmaps.ScaleBigView;
import io.github.soloog.smartian.bitmaps.ViewHighLight;
import io.github.soloog.smartian.bitmaps.WordBitmapView;
import io.github.soloog.smartian.geometry.FontPathToPointsView;
import io.github.soloog.smartian.geometry.RegionView;
import io.github.soloog.smartian.geometry.SectionPointerMeterView;
import io.github.soloog.smartian.geometry.Smartian3D3View;
import io.github.soloog.smartian.views.BoringTextView;
import io.github.soloog.smartian.views.ClockNumberView;
import io.github.soloog.smartian.views.EditableTextView;
import io.github.soloog.smartian.views.MathExpressTextView;
import io.github.soloog.smartian.views.StickyGridLayoutManager;
import io.github.soloog.smartian.views.TextAlignTextView;
import java.util.Collections;

public final class MainActivity extends Activity {
    private static final String[] EXAMPLES = {
        "Glyph outlines", "Bitmap filters and similarity", "Sticky section headers", "Verification input",
        "Marquee", "Paragraph justification", "Math and chemistry text", "LCD digit", "Section meter",
        "Region collision", "Sphere textures", "Partial mosaic", "Full mosaic", "Moving magnifier",
        "Fixed magnifier", "Flashing alpha outline", "Convex lens", "Video-style text grid",
        "Sequenced animation", "Circular sequence", "Loading dots", "Fluid loading", "Particle loading",
        "Listening and processing radar", "Heartbeat", "Flame emitters", "Ring emitters",
        "Buffered fireworks", "Dot matrix", "Buffered code rain"
    };

    private FrameLayout preview;
    private Button action;
    private Bitmap source;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        source = BitmapLabView.createSource();
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(16), dp(12), dp(16), dp(16));
        layout.setBackgroundColor(0xfff3f7fc);

        TextView title = new TextView(this);
        title.setText("Smartian-Android");
        title.setTextSize(24);
        title.setTextColor(0xff173047);
        layout.addView(title);

        Spinner picker = new Spinner(this);
        picker.setContentDescription("Choose an example");
        picker.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, EXAMPLES));
        layout.addView(picker, new LinearLayout.LayoutParams(-1, dp(52)));

        preview = new FrameLayout(this);
        preview.setBackgroundColor(0xffe5eef8);
        layout.addView(preview, new LinearLayout.LayoutParams(-1, 0, 1));

        action = new Button(this);
        action.setVisibility(View.GONE);
        layout.addView(action, new LinearLayout.LayoutParams(-1, -2));
        setContentView(layout);
        picker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showExample(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void showExample(int index) {
        preview.removeAllViews();
        action.setVisibility(View.GONE);
        action.setOnClickListener(null);

        View example;
        switch (index) {
            case 0: {
                FontPathToPointsView outlines = new FontPathToPointsView(this);
                outlines.setText("Android");
                button("Replay outline", outlines::replay);
                example = outlines;
                break;
            }
            case 1: {
                example = new BitmapLabView(this);
                long original = PerceptualHash.hash(source);
                Bitmap grayscale = BitmapUtil.bitmap2GrayBitmap(source);
                long desaturated;
                try {
                    desaturated = PerceptualHash.hash(grayscale);
                } finally {
                    grayscale.recycle();
                }
                button("Compare image fingerprints", () -> android.widget.Toast.makeText(this,
                        "Hamming distance: " + PerceptualHash.hammingDistance(original, desaturated),
                        android.widget.Toast.LENGTH_SHORT).show());
                break;
            }
            case 2:
                example = stickyHeaders();
                break;
            case 3: {
                EditableTextView input = new EditableTextView(this);
                input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                input.setInputBoxNum(6);
                input.setContentDescription("Six-digit verification code");
                mount(input, new FrameLayout.LayoutParams(-1, dp(60), android.view.Gravity.CENTER));
                return;
            }
            case 4: {
                BoringTextView text = new BoringTextView(this);
                text.setText("An example of the article’s custom text layout and marquee rendering.");
                text.setTextColor(0xff173047);
                text.setTextSize(dp(20));
                example = text;
                break;
            }
            case 5: {
                TextAlignTextView text = new TextAlignTextView(this);
                text.setText("Text should preserve shaping and spans while the platform lays out each paragraph. 中文文字与 emoji 👩‍💻 can share one layout.");
                text.setTextSize(20);
                text.setPadding(dp(16), dp(16), dp(16), dp(16));
                example = text;
                break;
            }
            case 6: {
                MathExpressTextView text = new MathExpressTextView(this);
                text.setText("2H", "2", "", 8).appendMarkText("+").appendText("O", "2", "", 8)
                        .appendMarkText("→").appendText("2H", "2", "", 8).appendText("O", "", "", 8);
                example = text;
                break;
            }
            case 7: {
                ClockNumberView digit = new ClockNumberView(this);
                digit.setNumber(8);
                mount(digit, new FrameLayout.LayoutParams(dp(110), dp(165), android.view.Gravity.CENTER));
                return;
            }
            case 8: {
                SectionPointerMeterView meter = new SectionPointerMeterView(this);
                meter.setMaxProgress(100);
                meter.setTagText("Level");
                meter.setProgress(45, false);
                button("Raise level", () -> meter.setProgress(80, true));
                example = meter;
                break;
            }
            case 9: example = new RegionView(this); break;
            case 10: {
                Smartian3D3View sphere = new Smartian3D3View(this);
                sphere.setTextures(Collections.singletonList(source));
                example = sphere;
                break;
            }
            case 11: {
                MosaicView mosaic = new MosaicView(this);
                mosaic.setBitmap(source);
                mosaic.setRegion(new android.graphics.Rect(30, 20, 160, 90));
                mosaic.openMask();
                example = mosaic;
                break;
            }
            case 12: {
                BitmapMosaicView mosaic = new BitmapMosaicView(this);
                mosaic.setBitmap(source);
                example = mosaic;
                break;
            }
            case 13: {
                ScaleBigView lens = new ScaleBigView(this);
                lens.setBitmap(source);
                example = lens;
                break;
            }
            case 14: {
                PeekMagnifierView lens = new PeekMagnifierView(this);
                lens.setBitmap(source);
                example = lens;
                break;
            }
            case 15: {
                ViewHighLight highlight = new ViewHighLight(this);
                Bitmap shape = Bitmap.createBitmap(dp(180), dp(120), Bitmap.Config.ARGB_8888);
                android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                paint.setColor(0xff4272a8);
                new android.graphics.Canvas(shape).drawCircle(dp(80), dp(60), dp(48), paint);
                highlight.setBitmap(shape);
                button("Flash outline", highlight::shake);
                example = highlight;
                break;
            }
            case 16: {
                ConvexLensView lens = new ConvexLensView(this);
                lens.setBitmap(source);
                example = lens;
                break;
            }
            case 17: {
                WordBitmapView grid = new WordBitmapView(this);
                grid.queueInputBitmap(source);
                example = grid;
                break;
            }
            case 18: {
                MatrixLearningView view = new MatrixLearningView(this);
                button("Start sequence", view::start);
                example = view;
                break;
            }
            case 19: {
                MatrixCircleLearningView view = new MatrixCircleLearningView(this);
                button("Start sequence", view::start);
                example = view;
                break;
            }
            case 20: example = new LoadingView(this); break;
            case 21: example = new FluidLoadingView(this); break;
            case 22: example = new ParticleShaderView(this); break;
            case 23: {
                SpeechRadarView radar = new SpeechRadarView(this);
                button("Switch listening / processing", new Runnable() {
                    private boolean processing;
                    @Override public void run() {
                        if (processing) radar.startListeningAnim();
                        else radar.startLoadingAnim();
                        processing = !processing;
                    }
                });
                example = radar;
                break;
            }
            case 24: example = new HeartBeatView(this); break;
            case 25: {
                FireView fire = new FireView(this);
                fire.startFireFillWidth();
                example = fire;
                break;
            }
            case 26: example = new CircleFireView(this); break;
            case 27: {
                FireExploreView fire = new FireExploreView(this);
                button("Launch fireworks", fire::startExplore);
                example = fire;
                break;
            }
            case 28: example = new WordParticleView(this); break;
            case 29: example = new CodeRainView(this); break;
            default: throw new IllegalArgumentException("Unknown demo: " + index);
        }
        mount(example, new FrameLayout.LayoutParams(-1, -1));
    }

    private void mount(View example, FrameLayout.LayoutParams params) {
        preview.addView(example, params);
    }

    private void button(String label, Runnable runnable) {
        action.setText(label);
        action.setOnClickListener(view -> runnable.run());
        action.setVisibility(View.VISIBLE);
    }

    private View stickyHeaders() {
        RecyclerView list = new RecyclerView(this);
        StickyGridLayoutManager layout = new StickyGridLayoutManager(this, new int[]{1}, 2);
        layout.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override public int getSpanSize(int position) { return position % 9 == 0 ? 2 : 1; }
        });
        list.setLayoutManager(layout);
        list.setAdapter(new RecyclerView.Adapter<Row>() {
            @Override public int getItemCount() { return 54; }
            @Override public int getItemViewType(int position) { return position % 9 == 0 ? 1 : 0; }
            @Override public Row onCreateViewHolder(ViewGroup parent, int type) {
                TextView view = new TextView(MainActivity.this);
                view.setPadding(dp(12), dp(12), dp(12), dp(12));
                view.setLayoutParams(new RecyclerView.LayoutParams(-1, dp(type == 1 ? 44 : 64)));
                view.setBackgroundColor(type == 1 ? 0xff1767a2 : 0xfff3f7fc);
                view.setTextColor(type == 1 ? 0xffffffff : 0xff173047);
                return new Row(view);
            }
            @Override public void onBindViewHolder(Row row, int position) {
                ((TextView) row.itemView).setText(position % 9 == 0
                        ? "Section " + (1 + position / 9) : "Item " + position % 9);
            }
        });
        return list;
    }

    private static final class Row extends RecyclerView.ViewHolder {
        Row(View item) { super(item); }
    }

    private int dp(float amount) {
        return Math.round(amount * getResources().getDisplayMetrics().density);
    }
}
