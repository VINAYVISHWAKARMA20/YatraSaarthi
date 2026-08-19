package com.sih.touristsafety.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

public class IncidentMapView extends View {

    private Paint gridPaint;
    private Paint routePlannedPaint;
    private Paint routeActualPaint;
    private Paint markerPaint;
    private Paint textPaint;
    private Paint cardBgPaint;
    private Paint btnBgPaint;
    private Paint btnTextPaint;

    private float scaleFactor = 1.0f;
    private float panX = 0f;
    private float panY = 0f;

    private float lastTouchX;
    private float lastTouchY;
    private boolean isDragging = false;

    private RectF btnZoomInRect;
    private RectF btnZoomOutRect;
    private RectF btnRecenterRect;

    public IncidentMapView(Context context) {
        super(context);
        init();
    }

    public IncidentMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#E2E8F0"));
        gridPaint.setStrokeWidth(2f);

        routePlannedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        routePlannedPaint.setColor(Color.parseColor("#0284C7"));
        routePlannedPaint.setStrokeWidth(9f);
        routePlannedPaint.setStyle(Paint.Style.STROKE);

        routeActualPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        routeActualPaint.setColor(Color.parseColor("#DC2626"));
        routeActualPaint.setStrokeWidth(9f);
        routeActualPaint.setStyle(Paint.Style.STROKE);
        routeActualPaint.setPathEffect(new DashPathEffect(new float[]{14, 10}, 0));

        markerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(24f);
        textPaint.setFakeBoldText(true);

        cardBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardBgPaint.setColor(Color.parseColor("#FEE2E2"));
        cardBgPaint.setStyle(Paint.Style.FILL);

        btnBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        btnBgPaint.setColor(Color.parseColor("#0F172A"));
        btnBgPaint.setStyle(Paint.Style.FILL);

        btnTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        btnTextPaint.setColor(Color.WHITE);
        btnTextPaint.setTextSize(28f);
        btnTextPaint.setFakeBoldText(true);

        btnZoomInRect = new RectF();
        btnZoomOutRect = new RectF();
        btnRecenterRect = new RectF();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (btnZoomInRect.contains(x, y)) {
                    scaleFactor = Math.min(scaleFactor * 1.25f, 3.5f);
                    invalidate();
                    return true;
                } else if (btnZoomOutRect.contains(x, y)) {
                    scaleFactor = Math.max(scaleFactor * 0.8f, 0.6f);
                    invalidate();
                    return true;
                } else if (btnRecenterRect.contains(x, y)) {
                    scaleFactor = 1.0f;
                    panX = 0f;
                    panY = 0f;
                    invalidate();
                    return true;
                }
                lastTouchX = x;
                lastTouchY = y;
                isDragging = true;
                return true;

            case MotionEvent.ACTION_MOVE:
                if (isDragging) {
                    float dx = x - lastTouchX;
                    float dy = y - lastTouchY;
                    panX += dx;
                    panY += dy;
                    lastTouchX = x;
                    lastTouchY = y;
                    invalidate();
                }
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDragging = false;
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        // 1. Draw Surface
        canvas.drawColor(Color.parseColor("#F8FAFC"));

        canvas.save();
        canvas.translate(panX, panY);
        canvas.scale(scaleFactor, scaleFactor, width / 2.0f, height / 2.0f);

        // Grid lines
        for (int x = -width; x < width * 2; x += 70) {
            canvas.drawLine(x, -height, x, height * 2, gridPaint);
        }
        for (int y = -height; y < height * 2; y += 70) {
            canvas.drawLine(-width, y, width * 2, y, gridPaint);
        }

        // Coordinates
        float pStartX = width * 0.12f;
        float pStartY = height * 0.78f;

        float pChkAX = width * 0.38f;
        float pChkAY = height * 0.58f;

        float pChkBX = width * 0.65f;
        float pChkBY = height * 0.38f;

        float pEndX = width * 0.88f;
        float pEndY = height * 0.18f;

        // Planned route
        Path plannedPath = new Path();
        plannedPath.moveTo(pStartX, pStartY);
        plannedPath.lineTo(pChkAX, pChkAY);
        plannedPath.lineTo(pChkBX, pChkBY);
        plannedPath.lineTo(pEndX, pEndY);
        canvas.drawPath(plannedPath, routePlannedPaint);

        // Actual route line
        float lastKnownX = width * 0.76f;
        float lastKnownY = height * 0.68f;

        Path actualPath = new Path();
        actualPath.moveTo(pStartX, pStartY);
        actualPath.lineTo(pChkAX, pChkAY);
        actualPath.lineTo(lastKnownX, lastKnownY);
        canvas.drawPath(actualPath, routeActualPaint);

        // Markers
        drawMarker(canvas, pStartX, pStartY, "Start", "#059669");
        drawMarker(canvas, pChkAX, pChkAY, "Checkpoint A (Verified 11:42 AM)", "#059669");
        drawMarker(canvas, pChkBX, pChkBY, "Missed Checkpoint B", "#D97706");

        // Last Known Location Prominent Callout
        markerPaint.setColor(Color.parseColor("#DC2626"));
        canvas.drawCircle(lastKnownX, lastKnownY, 14, markerPaint);

        // Callout card box
        RectF rect = new RectF(lastKnownX - 160, lastKnownY - 110, lastKnownX + 160, lastKnownY - 20);
        cardBgPaint.setColor(Color.parseColor("#FEE2E2"));
        canvas.drawRoundRect(rect, 12, 12, cardBgPaint);

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(3f);
        stroke.setColor(Color.parseColor("#DC2626"));
        canvas.drawRoundRect(rect, 12, 12, stroke);

        textPaint.setColor(Color.parseColor("#991B1B"));
        textPaint.setTextSize(22f);
        canvas.drawText("🔴 LAST KNOWN LOCATION", lastKnownX - 145, lastKnownY - 80, textPaint);
        textPaint.setColor(Color.parseColor("#0F172A"));
        canvas.drawText("Time: 15:42 PM  |  Battery: 18%", lastKnownX - 145, lastKnownY - 40, textPaint);

        canvas.restore();

        // 2. Draw Floating Controls (Top Right: +, -, 🎯)
        float btnW = dpToPx(40);
        float btnH = dpToPx(40);
        float margin = dpToPx(10);

        float right = width - margin;
        float top = margin;

        btnZoomInRect.set(right - btnW, top, right, top + btnH);
        canvas.drawRoundRect(btnZoomInRect, 8, 8, btnBgPaint);
        canvas.drawText("+", btnZoomInRect.centerX() - 7, btnZoomInRect.centerY() + 9, btnTextPaint);

        top += btnH + 8;
        btnZoomOutRect.set(right - btnW, top, right, top + btnH);
        canvas.drawRoundRect(btnZoomOutRect, 8, 8, btnBgPaint);
        canvas.drawText("−", btnZoomOutRect.centerX() - 8, btnZoomOutRect.centerY() + 8, btnTextPaint);

        top += btnH + 8;
        btnRecenterRect.set(right - btnW, top, right, top + btnH);
        canvas.drawRoundRect(btnRecenterRect, 8, 8, btnBgPaint);
        btnTextPaint.setTextSize(18f);
        canvas.drawText("🎯", btnRecenterRect.centerX() - 11, btnRecenterRect.centerY() + 6, btnTextPaint);
        btnTextPaint.setTextSize(28f);
    }

    private void drawMarker(Canvas canvas, float x, float y, String title, String colorHex) {
        markerPaint.setColor(Color.parseColor(colorHex));
        canvas.drawCircle(x, y, 10, markerPaint);

        textPaint.setColor(Color.parseColor("#334155"));
        textPaint.setTextSize(20f);
        canvas.drawText(title, x - 30, y + 25, textPaint);
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
