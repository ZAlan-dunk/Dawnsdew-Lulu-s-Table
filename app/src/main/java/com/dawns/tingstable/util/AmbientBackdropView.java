package com.dawns.tingstable.util;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;

import com.dawns.tingstable.model.ThemeMode;

/** Low-cost Canvas ambient aura layer shown only on thematic skins; stays GONE on minimalist skins. */
public final class AmbientBackdropView extends View {
    private final Paint orbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ThemeMode mode = ThemeMode.LIGHT;
    private float phase;
    private ValueAnimator animator;

    public AmbientBackdropView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        starPaint.setStyle(Paint.Style.FILL);
    }

    public void setThemeMode(ThemeMode themeMode) {
        this.mode = themeMode == null ? ThemeMode.LIGHT : themeMode;
        if (!this.mode.supportsAmbientFx()) {
            stopAnimation();
            setVisibility(GONE);
            return;
        }
        setVisibility(VISIBLE);
        if (isAttachedToWindow()) startAnimationIfAllowed();
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (mode.supportsAmbientFx()) startAnimationIfAllowed();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopAnimation();
        super.onDetachedFromWindow();
    }

    private void startAnimationIfAllowed() {
        stopAnimation();
        if (!mode.supportsAmbientFx() || !MotionSpec.enabled()) {
            phase = 0.25f;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
        animator.setDuration(12_000L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(valueAnimator -> {
            phase = (float) valueAnimator.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    private void stopAnimation() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!mode.supportsAmbientFx()) return;
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float driftX = (float) Math.sin(phase) * w * 0.035f;
        float driftY = (float) Math.cos(phase) * h * 0.02f;
        float r1 = Math.max(w, h) * 0.42f;
        float r2 = Math.max(w, h) * 0.36f;

        if (mode == ThemeMode.PLUM) {
            drawOrb(canvas, w * 0.88f + driftX, h * 0.10f + driftY, r1, Color.argb(46, 226, 152, 138));
            drawOrb(canvas, w * 0.12f - driftX, h * 0.42f - driftY, r2, Color.argb(40, 118, 184, 152));
            drawOrb(canvas, w * 0.82f + driftY, h * 0.82f, r2 * 0.9f, Color.argb(34, 232, 200, 126));
        } else if (mode == ThemeMode.PEACH) {
            drawOrb(canvas, w * 0.16f + driftX, h * 0.11f + driftY, r1, Color.argb(56, 242, 168, 134));
            drawOrb(canvas, w * 0.88f - driftX, h * 0.46f - driftY, r2, Color.argb(48, 244, 204, 142));
            drawOrb(canvas, w * 0.22f, h * 0.86f + driftY, r2 * 0.85f, Color.argb(30, 154, 194, 168));
        } else if (mode == ThemeMode.SEA) {
            drawOrb(canvas, w * 0.86f + driftX, h * 0.12f + driftY, r1, Color.argb(44, 112, 174, 214));
            drawOrb(canvas, w * 0.14f - driftX, h * 0.74f - driftY, r2, Color.argb(32, 228, 192, 114));
        } else if (mode == ThemeMode.STAR) {
            drawOrb(canvas, w * 0.50f + driftX * 0.5f, h * 0.04f, r1 * 1.05f, Color.argb(48, 236, 182, 100));
            drawOrb(canvas, w * 0.86f - driftX, h * 0.72f, r2 * 0.9f, Color.argb(30, 222, 134, 128));
            drawStar(canvas, w * 0.84f, h * 0.11f, 2.2f, 0f);
            drawStar(canvas, w * 0.14f, h * 0.18f, 1.8f, 1.5f);
            drawStar(canvas, w * 0.90f, h * 0.34f, 2.0f, 3.1f);
            drawStar(canvas, w * 0.18f, h * 0.76f, 1.9f, 4.4f);
        }
    }

    private void drawOrb(Canvas canvas, float cx, float cy, float radius, int centerColor) {
        orbPaint.setShader(new RadialGradient(cx, cy, Math.max(1f, radius),
                centerColor, Color.TRANSPARENT, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius, orbPaint);
    }

    private void drawStar(Canvas canvas, float x, float y, float dpRadius, float offset) {
        float density = getResources().getDisplayMetrics().density;
        float alphaFactor = 0.25f + 0.55f * (float) ((Math.sin(phase * 2.0 + offset) + 1.0) * 0.5);
        starPaint.setColor(Color.argb(Math.round(alphaFactor * 200), 244, 210, 143));
        canvas.drawCircle(x, y, dpRadius * density, starPaint);
    }
}
