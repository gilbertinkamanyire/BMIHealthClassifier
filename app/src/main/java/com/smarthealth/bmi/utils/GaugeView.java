package com.smarthealth.bmi.utils;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class GaugeView extends View {
    private float currentScore = 0f;
    private float targetScore = 22f;
    private ValueAnimator animator;
    
    private Paint arcPaint, needlePaint, textPaint;
    private RectF arcRect;
    
    private static final int COLOR_UNDERWEIGHT = 0xFF2196F3;
    private static final int COLOR_HEALTHY = 0xFF4CAF50;
    private static final int COLOR_OBESE = 0xFFF44336;
    private static final float MIN_BMI = 14f;
    private static final float MAX_BMI = 40f;
    
    public GaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    private void init() {
        arcRect = new RectF();
        
        arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(50f);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        
        needlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        needlePaint.setStyle(Paint.Style.STROKE);
        needlePaint.setStrokeWidth(6f);
        needlePaint.setColor(Color.WHITE);
        
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(48f);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }
    
    public void setBmiScore(float score) {
        this.targetScore = Math.max(MIN_BMI, Math.min(MAX_BMI, score));
        startAnimation();
    }
    
    private void startAnimation() {
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }
        
        animator = ValueAnimator.ofFloat(currentScore, targetScore);
        animator.setDuration(1000);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            currentScore = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int padding = 60;
        int w = getWidth() - padding * 2;
        int h = getHeight() - padding * 2;
        float left = padding;
        float top = padding;
        float right = left + w;
        float bottom = top + h;
        arcRect.set(left, top, right, bottom);
        
        float startAngle = 180f;
        float sweepAngle = 180f;
        
        float blueSpan = 18.5f - MIN_BMI;
        float greenSpan = 24.9f - 18.5f;
        float redSpan = MAX_BMI - 30.0f;
        float totalSpan = blueSpan + greenSpan + 6.0f + redSpan;
        
        float blueAngle = (blueSpan / totalSpan) * sweepAngle;
        float greenAngle = (greenSpan / totalSpan) * sweepAngle;
        float gapAngle = (6.0f / totalSpan) * sweepAngle;
        float redAngle = (redSpan / totalSpan) * sweepAngle;
        
        arcPaint.setColor(COLOR_UNDERWEIGHT);
        canvas.drawArc(arcRect, startAngle, blueAngle, false, arcPaint);
        
        arcPaint.setColor(COLOR_HEALTHY);
        canvas.drawArc(arcRect, startAngle + blueAngle, greenAngle, false, arcPaint);
        
        arcPaint.setColor(COLOR_OBESE);
        canvas.drawArc(arcRect, startAngle + blueAngle + greenAngle + gapAngle, redAngle, false, arcPaint);
        
        float angle = mapBmiToAngle(currentScore);
        float radius = (right - left) / 2f;
        float centerX = (left + right) / 2f;
        float centerY = (top + bottom) / 2f;
        float needleX = (float) (centerX + radius * Math.cos(Math.toRadians(angle)));
        float needleY = (float) (centerY + radius * Math.sin(Math.toRadians(angle)));
        
        canvas.drawLine(centerX, centerY, needleX, needleY, needlePaint);
        canvas.drawCircle(needleX, needleY, 24f, needlePaint);
        
        canvas.drawText(String.format("%.1f", currentScore), centerX, centerY + 16f, textPaint);
    }
    
    private float mapBmiToAngle(float bmi) {
        float clamped = Math.max(MIN_BMI, Math.min(MAX_BMI, bmi));
        float ratio = (clamped - MIN_BMI) / (MAX_BMI - MIN_BMI);
        return 180f + ratio * 180f;
    }
}
