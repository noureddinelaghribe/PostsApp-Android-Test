package com.example.postsapp.utils;

import android.animation.ObjectAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;

import com.example.postsapp.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Drives the custom API-loading UI: a rotating spinner, sliding shimmer
 * sweeps on skeleton cards, and optional pulsing dots for pagination.
 */
public final class ShimmerHelper {

    private static final long SPINNER_DURATION_MS = 900L;
    private static final long SWEEP_DURATION_MS = 1200L;
    private static final long DOT_DURATION_MS = 500L;

    private ShimmerHelper() {
    }

    /**
     * Starts the spinner rotation immediately and schedules shimmer sweeps
     * after the container is laid out. Pass the same list to
     * {@link #stopAll(List)} when loading finishes.
     */
    public static void startLoading(ViewGroup container, List<ObjectAnimator> animators) {
        View spinner = container.findViewById(R.id.image_loading_spinner);
        if (spinner != null) {
            animators.add(startSpinnerRotation(spinner));
        }

        container.post(() -> startShimmerSweeps(container, animators));
    }

    /** Cancels every animator tracked by the caller. */
    public static void stopAll(List<ObjectAnimator> animators) {
        if (animators == null) {
            return;
        }
        for (ObjectAnimator animator : animators) {
            if (animator != null) {
                animator.cancel();
            }
        }
        animators.clear();
    }

    /** Starts a staggered alpha pulse on three dot views (pagination footer). */
    public static List<ObjectAnimator> startDotPulse(View dot1, View dot2, View dot3) {
        List<ObjectAnimator> animators = new ArrayList<>();
        animators.add(createDotPulse(dot1, 0L));
        animators.add(createDotPulse(dot2, DOT_DURATION_MS / 3));
        animators.add(createDotPulse(dot3, (DOT_DURATION_MS * 2) / 3));
        return animators;
    }

    private static ObjectAnimator startSpinnerRotation(View spinner) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(spinner, View.ROTATION, 0f, 360f);
        animator.setDuration(SPINNER_DURATION_MS);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
        return animator;
    }

    private static void startShimmerSweeps(ViewGroup container, List<ObjectAnimator> animators) {
        List<View> overlays = new ArrayList<>();
        collectShimmerOverlays(container, overlays);
        for (View overlay : overlays) {
            animators.add(startShimmerSweep(overlay));
        }
    }

    private static void collectShimmerOverlays(ViewGroup container, List<View> overlays) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child.getId() == R.id.shimmer_overlay) {
                overlays.add(child);
            } else if (child instanceof ViewGroup) {
                collectShimmerOverlays((ViewGroup) child, overlays);
            }
        }
    }

    private static ObjectAnimator startShimmerSweep(View overlay) {
        View parent = (View) overlay.getParent();
        float travelDistance = parent != null && parent.getWidth() > 0
                ? parent.getWidth() + overlay.getWidth()
                : 800f;

        ObjectAnimator animator = ObjectAnimator.ofFloat(overlay, View.TRANSLATION_X,
                -overlay.getWidth(), travelDistance);
        animator.setDuration(SWEEP_DURATION_MS);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
        return animator;
    }

    private static ObjectAnimator createDotPulse(View dot, long startDelay) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(dot, View.ALPHA, 0.25f, 1f);
        animator.setDuration(DOT_DURATION_MS);
        animator.setStartDelay(startDelay);
        animator.setRepeatMode(ObjectAnimator.REVERSE);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.start();
        return animator;
    }
}
