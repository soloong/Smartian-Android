package io.github.soloog.smartian.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/** Pins section rows by their adapter view types in a vertical, forward grid. */
public class StickyGridLayoutManager extends GridLayoutManager {
    private final int[] stickyTypes;
    private RecyclerView.Adapter<?> adapter;
    private View pinned;
    private boolean addedForPin;
    private float originalOffset;
    private float originalZ;

    public StickyGridLayoutManager(Context context, int[] stickyItemTypes, int spanCount) {
        this(context, stickyItemTypes, spanCount, RecyclerView.VERTICAL, false);
    }

    public StickyGridLayoutManager(Context context, int[] stickyItemTypes, int spanCount,
                                   int orientation, boolean reverseLayout) {
        super(context, spanCount, orientation, reverseLayout);
        stickyTypes = stickyItemTypes == null ? new int[0] : stickyItemTypes.clone();
    }

    public StickyGridLayoutManager(Context context, AttributeSet attrs, int[] stickyItemTypes,
                                   int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        stickyTypes = stickyItemTypes == null ? new int[0] : stickyItemTypes.clone();
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void onAdapterChanged(RecyclerView.Adapter oldAdapter, RecyclerView.Adapter newAdapter) {
        restorePinnedView();
        // RecyclerView is responsible for recycling the old adapter's children.
        pinned = null;
        super.onAdapterChanged(oldAdapter, newAdapter);
        adapter = newAdapter;
    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        clearPin(recycler);
        super.onLayoutChildren(recycler, state);
        pin(recycler, state);
    }

    @Override
    public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
        clearPin(recycler);
        int consumed = super.scrollVerticallyBy(dy, recycler, state);
        pin(recycler, state);
        return consumed;
    }

    @Override
    public boolean supportsPredictiveItemAnimations() {
        return stickyTypes.length == 0 && super.supportsPredictiveItemAnimations();
    }

    private void pin(RecyclerView.Recycler recycler, RecyclerView.State state) {
        if (stickyTypes.length == 0 || adapter == null || state.isPreLayout()
                || getReverseLayout() || getOrientation() != RecyclerView.VERTICAL) return;
        int first = findFirstVisibleItemPosition();
        int count = Math.min(adapter.getItemCount(), state.getItemCount());
        if (first < 0 || first >= count) return;
        int section = first;
        while (section >= 0 && !isSticky(adapter.getItemViewType(section))) section--;
        if (section < 0) return;

        int top = getPaddingTop();
        int nextTop = Integer.MAX_VALUE;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child == null) continue;
            int position = getPosition(child);
            if (position > section && position < count && isSticky(adapter.getItemViewType(position))) {
                nextTop = Math.min(nextTop, getDecoratedTop(child));
            }
        }

        View header = findViewByPosition(section);
        addedForPin = header == null;
        if (addedForPin) {
            header = recycler.getViewForPosition(section);
            addView(header);
            measureChildWithMargins(header, 0, 0);
            RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) header.getLayoutParams();
            int height = getDecoratedMeasuredHeight(header) + params.topMargin + params.bottomMargin;
            int width = getDecoratedMeasuredWidth(header) + params.leftMargin + params.rightMargin;
            layoutDecoratedWithMargins(header, getPaddingLeft(), top, getPaddingLeft() + width, top + height);
        } else if (getDecoratedTop(header) > top) {
            return;
        }

        pinned = header;
        originalOffset = header.getTranslationY();
        originalZ = header.getTranslationZ();
        int desiredTop = Math.min(top, nextTop - getDecoratedMeasuredHeight(header));
        header.setTranslationY(originalOffset + desiredTop - getDecoratedTop(header));
        header.setTranslationZ(Math.max(originalZ, 1f));
    }

    private boolean isSticky(int type) {
        for (int stickyType : stickyTypes) if (stickyType == type) return true;
        return false;
    }

    private void restorePinnedView() {
        if (pinned != null) {
            pinned.setTranslationY(originalOffset);
            pinned.setTranslationZ(originalZ);
        }
    }

    private void clearPin(RecyclerView.Recycler recycler) {
        if (pinned == null) return;
        restorePinnedView();
        if (addedForPin && indexOfChild(pinned) >= 0) removeAndRecycleView(pinned, recycler);
        pinned = null;
    }

    private int indexOfChild(View item) {
        for (int i = 0; i < getChildCount(); i++) if (getChildAt(i) == item) return i;
        return -1;
    }
}
