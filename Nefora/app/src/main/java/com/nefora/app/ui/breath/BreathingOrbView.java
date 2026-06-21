package com.nefora.app.ui.breath;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

public class BreathingOrbView extends View {

    public enum State {
        INHALE,
        HOLD_FULL,
        EXHALE,
        HOLD_EMPTY
    }

    private State currentState = State.HOLD_EMPTY;
    private float animationProgress = 0f; // 0.0 to 1.0 within current phase
    private float orbScale = 0.6f;
    private int orbColor = Color.parseColor("#38BDF8"); // Starts with blue

    // Paints
    private Paint fillPaint;
    private Paint borderBgPaint;
    private Paint borderIndicatorPaint;
    private Paint glowPaint;
    private Paint particlePaint;

    // Pulse animation factor for hold states
    private float idlePulse = 0f;
    private float pulseDirection = 1f;

    // Background particles
    private float[][] particles = new float[25][5]; // x, y, speed, radius, angle
    private RectF arcBounds = new RectF();

    public BreathingOrbView(Context context) {
        super(context);
        init();
    }

    public BreathingOrbView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BreathingOrbView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Inner fill paint (transparent/semi-transparent)
        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);

        // Background boundary ring
        borderBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderBgPaint.setStyle(Paint.Style.STROKE);
        borderBgPaint.setStrokeWidth(6f);
        borderBgPaint.setColor(withAlpha(resolveThemeColor(com.google.android.material.R.attr.colorOnSurface), 40));

        // Active indicator ring (thick stroke on border)
        borderIndicatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderIndicatorPaint.setStyle(Paint.Style.STROKE);
        borderIndicatorPaint.setStrokeWidth(14f);
        borderIndicatorPaint.setStrokeCap(Paint.Cap.ROUND);

        // Soft outer glow paint
        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(28f);

        // Background particles
        particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        particlePaint.setColor(resolveThemeColor(com.google.android.material.R.attr.colorOnSurface));
        particlePaint.setAlpha(30);

        // Initialize particles
        for (int i = 0; i < particles.length; i++) {
            particles[i][0] = (float) (Math.random() * 1000);
            particles[i][1] = (float) (Math.random() * 1000);
            particles[i][2] = (float) (0.4 + Math.random() * 1.2); // speed
            particles[i][3] = (float) (3 + Math.random() * 6);    // radius
            particles[i][4] = (float) (Math.random() * Math.PI * 2); // angle
        }
    }

    public void setState(State state, float progress) {
        this.currentState = state;
        this.animationProgress = progress;

        int inhaleColor = resolveThemeColor(com.google.android.material.R.attr.colorPrimary);
        int holdColor = resolveThemeColor(com.google.android.material.R.attr.colorPrimaryContainer);
        int exhaleColor = resolveThemeColor(com.google.android.material.R.attr.colorSecondary);

        // Calculate visual attributes based on state and progress
        switch (state) {
            case INHALE:
                // Scale up from 0.65 to 1.0
                orbScale = 0.65f + (0.35f * progress);
                orbColor = interpolateColor(inhaleColor, holdColor, progress);
                break;
            case HOLD_FULL:
                orbScale = 1.0f;
                orbColor = holdColor;
                break;
            case EXHALE:
                // Scale down from 1.0 to 0.65
                orbScale = 1.0f - (0.35f * progress);
                orbColor = interpolateColor(holdColor, exhaleColor, progress);
                break;
            case HOLD_EMPTY:
                orbScale = 0.65f;
                orbColor = interpolateColor(exhaleColor, inhaleColor, progress);
                break;
        }

        invalidate();
    }

    private int interpolateColor(int colorStart, int colorEnd, float progress) {
        int a = (int) (Color.alpha(colorStart) + (Color.alpha(colorEnd) - Color.alpha(colorStart)) * progress);
        int r = (int) (Color.red(colorStart) + (Color.red(colorEnd) - Color.red(colorStart)) * progress);
        int g = (int) (Color.green(colorStart) + (Color.green(colorEnd) - Color.green(colorStart)) * progress);
        int b = (int) (Color.blue(colorStart) + (Color.blue(colorEnd) - Color.blue(colorStart)) * progress);
        return Color.argb(a, r, g, b);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        float baseRadius = Math.min(getWidth(), getHeight()) * 0.28f;

        // Draw background floating particles
        int onSurface = resolveThemeColor(com.google.android.material.R.attr.colorOnSurface);
        borderBgPaint.setColor(withAlpha(onSurface, 40));
        particlePaint.setColor(onSurface);
        particlePaint.setAlpha(30);
        drawParticles(canvas);

        // Adjust scale for subtle breathing idle pulse during hold states
        float currentScale = orbScale;
        if (currentState == State.HOLD_FULL) {
            idlePulse += 0.003f * pulseDirection;
            if (idlePulse > 0.03f || idlePulse < -0.03f) pulseDirection *= -1;
            currentScale += idlePulse;
        } else if (currentState == State.HOLD_EMPTY) {
            idlePulse += 0.002f * pulseDirection;
            if (idlePulse > 0.02f || idlePulse < -0.02f) pulseDirection *= -1;
            currentScale += idlePulse;
        }

        float radius = baseRadius * currentScale;

        // Set Paint colors dynamically
        fillPaint.setColor(orbColor);
        fillPaint.setAlpha(45); // Make it a little transparent inside (18% opacity)

        borderIndicatorPaint.setColor(orbColor);
        borderIndicatorPaint.setAlpha(255); // Fully solid border indicator

        glowPaint.setColor(orbColor);
        glowPaint.setAlpha(60); // Soft glowing halo border

        // 1. Draw Glassy Semi-Transparent Inner Filled Circle
        canvas.drawCircle(cx, cy, radius, fillPaint);

        // 2. Draw Soft Glow Outer Ring
        canvas.drawCircle(cx, cy, radius, glowPaint);

        // 3. Draw Background Border Ring
        canvas.drawCircle(cx, cy, radius, borderBgPaint);

        // 4. Draw Border Progress Indicator Arc
        arcBounds.set(cx - radius, cy - radius, cx + radius, cy + radius);
        float sweepAngle = 360f * animationProgress;
        // Start from top (270 degrees)
        canvas.drawArc(arcBounds, 270f, sweepAngle, false, borderIndicatorPaint);

        // Request continuous rendering for smooth particle and glow animation
        invalidate();
    }

    private void drawParticles(Canvas canvas) {
        float speedMultiplier = 1.0f;
        if (currentState == State.INHALE) {
            speedMultiplier = 2.2f;
        } else if (currentState == State.EXHALE) {
            speedMultiplier = -1.6f; // Flow inward
        }

        for (int i = 0; i < particles.length; i++) {
            float[] p = particles[i];
            p[0] += (float) (Math.cos(p[4]) * p[2] * speedMultiplier);
            p[1] += (float) (Math.sin(p[4]) * p[2] * speedMultiplier);

            // Wrap around screen boundaries
            if (p[0] < 0) p[0] = getWidth();
            if (p[0] > getWidth()) p[0] = 0;
            if (p[1] < 0) p[1] = getHeight();
            if (p[1] > getHeight()) p[1] = 0;

            canvas.drawCircle(p[0], p[1], p[3], particlePaint);
        }
    }

    private int resolveThemeColor(int attr) {
        TypedValue value = new TypedValue();
        getContext().getTheme().resolveAttribute(attr, value, true);
        return value.data;
    }

    private int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
