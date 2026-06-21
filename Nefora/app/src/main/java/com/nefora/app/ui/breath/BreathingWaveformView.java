package com.nefora.app.ui.breath;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class BreathingWaveformView extends View {

    private int inhaleSeconds = 4;
    private int holdFullSeconds = 4;
    private int exhaleSeconds = 4;
    private int holdEmptySeconds = 4;

    private Paint linePaint;
    private Paint fillPaint;
    private Paint dotPaint;
    private Path wavePath;
    private Path fillPath;

    private float animationProgress = 0f; // moves from 0 to 1
    private boolean isAnimating = true;

    public BreathingWaveformView(Context context) {
        super(context);
        init();
    }

    public BreathingWaveformView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BreathingWaveformView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(5f);

        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);

        dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(Color.WHITE);
        dotPaint.setStyle(Paint.Style.FILL);

        wavePath = new Path();
        fillPath = new Path();
    }

    public void setTimings(int inhale, int holdFull, int exhale, int holdEmpty) {
        this.inhaleSeconds = Math.max(1, inhale);
        this.holdFullSeconds = Math.max(0, holdFull);
        this.exhaleSeconds = Math.max(1, exhale);
        this.holdEmptySeconds = Math.max(0, holdEmpty);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) return;

        // Configure paints and gradients
        int primaryColor = Color.parseColor("#D32F2F"); // Crimson
        int accentColor = Color.parseColor("#FF5722");  // Orange
        
        linePaint.setShader(new LinearGradient(0, 0, width, 0,
                new int[]{primaryColor, accentColor, primaryColor}, null, Shader.TileMode.CLAMP));

        fillPaint.setShader(new LinearGradient(0, 0, 0, height,
                new int[]{Color.argb(80, 211, 47, 47), Color.TRANSPARENT}, null, Shader.TileMode.CLAMP));

        wavePath.reset();
        fillPath.reset();

        float totalCycleSeconds = inhaleSeconds + holdFullSeconds + exhaleSeconds + holdEmptySeconds;
        float padding = 20f;
        float drawWidth = width;
        float drawHeight = height - padding * 2;

        wavePath.moveTo(0, height - padding);
        fillPath.moveTo(0, height);

        // Draw 1.5 cycles to fill screen nicely
        float dotX = 0f;
        float dotY = height - padding;

        int numPoints = 120;
        for (int i = 0; i <= numPoints; i++) {
            float ratio = (float) i / numPoints;
            float x = ratio * drawWidth;
            float timePosition = (ratio * 1.5f * totalCycleSeconds) % totalCycleSeconds;

            float yVal = getWaveYValue(timePosition, totalCycleSeconds, drawHeight, padding);
            
            wavePath.lineTo(x, yVal);
            fillPath.lineTo(x, yVal);

            // Calculate dot position based on current progress animation
            if (isAnimating) {
                float targetProgressRatio = animationProgress;
                if (Math.abs(ratio - targetProgressRatio) < 1.0f / numPoints) {
                    dotX = x;
                    dotY = yVal;
                }
            }
        }

        fillPath.lineTo(width, height);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(wavePath, linePaint);

        if (isAnimating && dotX > 0) {
            dotPaint.setShadowLayer(10f, 0, 0, primaryColor);
            canvas.drawCircle(dotX, dotY, 12f, dotPaint);
            dotPaint.clearShadowLayer();
        }

        // Animate the dot horizontally
        if (isAnimating) {
            animationProgress += 0.005f;
            if (animationProgress > 1.0f) {
                animationProgress = 0f;
            }
            postInvalidateDelayed(16);
        }
    }

    private float getWaveYValue(float time, float total, float drawHeight, float padding) {
        float t1 = inhaleSeconds;
        float t2 = t1 + holdFullSeconds;
        float t3 = t2 + exhaleSeconds;

        if (time < t1) {
            // Inhale: goes up (smooth sine curve from bottom to top)
            float progress = time / t1;
            float smooth = (float) (1.0 - Math.cos(progress * Math.PI)) / 2f;
            return padding + (drawHeight * (1.0f - smooth));
        } else if (time < t2) {
            // Hold Full: flat at top
            return padding;
        } else if (time < t3) {
            // Exhale: goes down (smooth sine curve from top to bottom)
            float progress = (time - t2) / (t3 - t2);
            float smooth = (float) (1.0 - Math.cos(progress * Math.PI)) / 2f;
            return padding + (drawHeight * smooth);
        } else {
            // Hold Empty: flat at bottom
            return padding + drawHeight;
        }
    }
}
