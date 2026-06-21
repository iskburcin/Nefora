package com.nefora.app.ui.articulation;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * A row of 4 small dots that pulse sequentially at a given BPM,
 * visually indicating the exercise rhythm.
 */
public class RhythmIndicatorView extends View {

    private static final int DOT_COUNT = 4;
    private static final float DOT_RADIUS_DP = 4f;
    private int accentColor  = 0xFFE8720C; // default orange
    private int passiveColor = 0x40E8720C; // default 25% alpha orange

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int bpm = 80;
    private int activeDot = 0;
    private android.os.Handler handler;
    private Runnable ticker;
    private boolean running = false;

    private float dotRadius;
    private float[] dotAlpha = new float[DOT_COUNT];

    public RhythmIndicatorView(Context ctx) { super(ctx); init(ctx); }
    public RhythmIndicatorView(Context ctx, AttributeSet attrs) { super(ctx, attrs); init(ctx); }
    public RhythmIndicatorView(Context ctx, AttributeSet attrs, int def) { super(ctx, attrs, def); init(ctx); }

    private void init(Context ctx) {
        float density = ctx.getResources().getDisplayMetrics().density;
        dotRadius = DOT_RADIUS_DP * density;
        for (int i = 0; i < DOT_COUNT; i++) dotAlpha[i] = 0.25f;
        handler = new android.os.Handler(android.os.Looper.getMainLooper());

        android.util.TypedValue typedValue = new android.util.TypedValue();
        if (ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, typedValue, true)) {
            accentColor = typedValue.data;
            passiveColor = (accentColor & 0x00FFFFFF) | 0x40000000;
        }
    }

    public void setBpm(int bpm) {
        this.bpm = Math.max(40, Math.min(200, bpm));
    }

    public void startAnimation() {
        if (running) return;
        running = true;
        scheduleTick();
    }

    public void stopAnimation() {
        running = false;
        if (handler != null && ticker != null) handler.removeCallbacks(ticker);
    }

    private void scheduleTick() {
        long interval = 60_000L / bpm;
        ticker = () -> {
            if (!running) return;
            // Reset previous dot
            dotAlpha[activeDot] = 0.25f;
            activeDot = (activeDot + 1) % DOT_COUNT;
            dotAlpha[activeDot] = 1.0f;
            invalidate();
            scheduleTick();
        };
        handler.postDelayed(ticker, interval);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        // Minimum: DOT_COUNT dots with gaps, height = 2 * radius
        float density = getContext().getResources().getDisplayMetrics().density;
        int desiredW = (int) ((DOT_COUNT * (DOT_RADIUS_DP * 2 + 6)) * density);
        int desiredH = (int) (DOT_RADIUS_DP * 2 * density + 0.5f);
        setMeasuredDimension(resolveSize(desiredW, widthSpec), resolveSize(desiredH, heightSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        float spacing = w / (float) DOT_COUNT;
        float cy = h / 2f;

        for (int i = 0; i < DOT_COUNT; i++) {
            float cx = spacing * i + spacing / 2f;
            // Active dot: accent color; others: passive
            if (dotAlpha[i] > 0.5f) {
                paint.setColor(accentColor);
            } else {
                paint.setColor(passiveColor);
            }
            canvas.drawCircle(cx, cy, dotRadius, paint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimation();
    }
}
