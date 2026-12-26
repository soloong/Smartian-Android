package io.github.soloog.smartian;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Spinner;
import androidx.recyclerview.widget.RecyclerView;
import io.github.soloog.smartian.bitmaps.BitmapUtil;
import io.github.soloog.smartian.bitmaps.PerceptualHash;

/** Exercises the public library through the demo on an emulator or test device. */
public final class SmartianSmokeRunner extends Instrumentation {
    @Override
    public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override
    public void onStart() {
        Activity activity = null;
        Bundle result = new Bundle();
        int status = Activity.RESULT_OK;
        sendStatus(1, testStatus());
        try {
            verifyBitmaps();
            Intent intent = new Intent(getTargetContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity = startActivitySync(intent);
            View content = activity.findViewById(android.R.id.content);
            Spinner picker = find(content, Spinner.class);
            check(picker != null && picker.getCount() == 30, "Demo gallery is incomplete");
            for (int i = 0; i < picker.getCount(); i++) {
                final int position = i;
                runOnMainSync(() -> picker.setSelection(position));
                SystemClock.sleep(160);
                runOnMainSync(() -> {
                    check(picker.getSelectedItemPosition() == position, "Unexpected demo selection");
                    Button button = find(content, Button.class);
                    if (button != null && button.isShown()) button.performClick();
                    RecyclerView list = find(content, RecyclerView.class);
                    if (list != null) {
                        list.scrollBy(0, 680);
                        list.scrollBy(0, -200);
                    }
                });
                SystemClock.sleep(180);
                Bundle step = new Bundle();
                step.putString("stream", "Rendered " + picker.getItemAtPosition(i) + "\n");
                sendStatus(2, step);
            }
            result.putString("stream", "\nPASS: 30 gallery entries and bitmap ownership/threshold checks.\n");
        } catch (Throwable failure) {
            status = Activity.RESULT_CANCELED;
            result.putString("stream", android.util.Log.getStackTraceString(failure));
        } finally {
            if (activity != null) {
                Activity finalActivity = activity;
                runOnMainSync(finalActivity::finish);
            }
            Bundle testResult = testStatus();
            if (status != Activity.RESULT_OK) testResult.putString("stack", result.getString("stream"));
            sendStatus(status == Activity.RESULT_OK ? 0 : -2, testResult);
            finish(status, result);
        }
    }

    private static Bundle testStatus() {
        Bundle details = new Bundle();
        details.putString("id", "SmartianSmokeRunner");
        details.putString("class", SmartianSmokeRunner.class.getName());
        details.putString("test", "galleryAndBitmapOperations");
        details.putInt("current", 1);
        details.putInt("numtests", 1);
        return details;
    }

    private static void verifyBitmaps() {
        Bitmap source = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
        source.eraseColor(Color.BLACK);
        source.setPixel(31, 31, Color.WHITE);
        Bitmap binary = BitmapUtil.bitmap2OTSUBitmap(source);
        try {
            check(binary.getPixel(0, 0) == Color.BLACK, "Otsu should retain black");
            check(binary.getPixel(31, 31) == Color.WHITE, "Otsu should retain white");
            long first = PerceptualHash.hash(source);
            check(first == PerceptualHash.hash(source), "Perceptual hash must be repeatable");
            check(!source.isRecycled(), "Hash recycled a caller-owned 32×32 bitmap");
            check(PerceptualHash.hammingDistance(0, -1L) == 64, "Hamming distance lost high bits");
        } finally {
            binary.recycle();
            if (!source.isRecycled()) source.recycle();
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static <T extends View> T find(View root, Class<T> type) {
        if (type.isInstance(root)) return type.cast(root);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                T result = find(group.getChildAt(i), type);
                if (result != null) return result;
            }
        }
        return null;
    }
}
