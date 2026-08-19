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

import com.sih.touristsafety.model.TouristSession;

import java.util.List;

public class RouteMapView extends View {

    private Paint gridPaint;
    private Paint terrainPaint;
    private Paint routePlannedPaint;
    private Paint routeActualPaint;
    private Paint dangerZonePaint;
    private Paint markerPaint;
    private Paint textPaint;
    private Paint pulsePaint;
    private Paint btnBgPaint;
    private Paint btnTextPaint;

    private TouristSession session;
    private float animPulseRadius = 0;
    private boolean pulseGrowing = true;

    // Interactive Map Zoom & Drag Panning Matrix Controls
    private float scaleFactor = 1.0f;
    private float panX = 0f;
    private float panY = 0f;

    private float lastTouchX;
    private float lastTouchY;
    private boolean isDragging = false;

    // Touch Button Rectangles (Top Right Controls)
    private RectF btnZoomInRect;
    private RectF btnZoomOutRect;
    private RectF btnRecenterRect;

    public RouteMapView(Context context) {
        super(context);
        init();
    }

    public RouteMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#CBD5E1"));
        gridPaint.setStrokeWidth(2f);

        terrainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        terrainPaint.setColor(Color.parseColor("#E2E8F0"));
        terrainPaint.setStyle(Paint.Style.STROKE);
        terrainPaint.setStrokeWidth(1.5f);

        routePlannedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        routePlannedPaint.setColor(Color.parseColor("#0284C7"));
        routePlannedPaint.setStrokeWidth(10f);
        routePlannedPaint.setStyle(Paint.Style.STROKE);

        routeActualPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        routeActualPaint.setColor(Color.parseColor("#DC2626"));
        routeActualPaint.setStrokeWidth(10f);
        routeActualPaint.setStyle(Paint.Style.STROKE);
        routeActualPaint.setPathEffect(new DashPathEffect(new float[]{16, 12}, 0));

        dangerZonePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dangerZonePaint.setColor(Color.parseColor("#FEE2E2"));
        dangerZonePaint.setStyle(Paint.Style.FILL);

        markerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(24f);
        textPaint.setFakeBoldText(true);

        pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pulsePaint.setStyle(Paint.Style.FILL);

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

    public void updateState(TouristSession session) {
        this.session = session;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (btnZoomInRect.contains(x, y)) {
                    zoomIn();
                    return true;
                } else if (btnZoomOutRect.contains(x, y)) {
                    zoomOut();
                    return true;
                } else if (btnRecenterRect.contains(x, y)) {
                    recenterMap();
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

    public void zoomIn() {
        if (scaleFactor < 3.5f) {
            scaleFactor *= 1.25f;
            invalidate();
        }
    }

    public void zoomOut() {
        if (scaleFactor > 0.6f) {
            scaleFactor *= 0.8f;
            invalidate();
        }
    }

    public void recenterMap() {
        scaleFactor = 1.0f;
        panX = 0f;
        panY = 0f;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        // 1. Draw Map Surface
        canvas.drawColor(Color.parseColor("#F8FAFC"));

        String originStr = "Shillong";
        String destStr = "Nongriat";
        if (session != null && session.getRoute() != null) {
            String[] parts = session.getRoute().split("→");
            if (parts.length == 2) {
                originStr = parts[0].trim();
                destStr = parts[1].trim();
            }
        }

        canvas.save();
        canvas.translate(panX, panY);
        canvas.scale(scaleFactor, scaleFactor, width / 2.0f, height / 2.0f);

        // Draw Geographic Grid Lines
        for (int x = -width; x < width * 2; x += 70) {
            canvas.drawLine(x, -height, x, height * 2, gridPaint);
        }
        for (int y = -height; y < height * 2; y += 70) {
            canvas.drawLine(-width, y, width * 2, y, gridPaint);
        }

        // Draw Geo-Fence Danger Zone Circle if Breached
        boolean isGeoFenceBreached = (session != null && session.isGeoFenceBreached());
        if (isGeoFenceBreached) {
            float hazardX = width * 0.74f;
            float hazardY = height * 0.64f;
            dangerZonePaint.setColor(Color.parseColor("#FEE2E2"));
            canvas.drawCircle(hazardX, hazardY, 110, dangerZonePaint);
            
            Paint dangerBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
            dangerBorder.setStyle(Paint.Style.STROKE);
            dangerBorder.setColor(Color.parseColor("#DC2626"));
            dangerBorder.setStrokeWidth(3f);
            dangerBorder.setPathEffect(new DashPathEffect(new float[]{10, 8}, 0));
            canvas.drawCircle(hazardX, hazardY, 110, dangerBorder);

            textPaint.setColor(Color.parseColor("#991B1B"));
            textPaint.setTextSize(18f);
            canvas.drawText("⛔ HAZARD ZONE", hazardX - 60, hazardY - 120, textPaint);
        }

        // Contour Lines
        canvas.drawCircle(width * 0.5f, height * 0.5f, width * 0.35f, terrainPaint);

        // Start & End Points
        float pStartX = width * 0.15f;
        float pStartY = height * 0.75f;

        float pEndX = width * 0.85f;
        float pEndY = height * 0.20f;

        List<String> checkpoints = (session != null) ? session.getCheckpointsList() : null;
        int chkCount = (checkpoints != null && !checkpoints.isEmpty()) ? checkpoints.size() : 2;

        Path plannedPath = new Path();
        plannedPath.moveTo(pStartX, pStartY);

        float[] chkX = new float[chkCount];
        float[] chkY = new float[chkCount];

        for (int i = 0; i < chkCount; i++) {
            float ratio = (float) (i + 1) / (chkCount + 1);
            chkX[i] = pStartX + ratio * (pEndX - pStartX);
            chkY[i] = pStartY + ratio * (pEndY - pStartY) - ((i % 2 == 0) ? 40 : -30);
            plannedPath.lineTo(chkX[i], chkY[i]);
        }
        plannedPath.lineTo(pEndX, pEndY);

        canvas.drawPath(plannedPath, routePlannedPaint);

        boolean isDeviated = (session != null && session.isDeviated());

        float currentX;
        float currentY;

        if (isDeviated) {
            currentX = width * 0.74f;
            currentY = height * 0.64f;

            float lastChkX = (chkCount > 0) ? chkX[0] : pStartX;
            float lastChkY = (chkCount > 0) ? chkY[0] : pStartY;

            Path actualPath = new Path();
            actualPath.moveTo(lastChkX, lastChkY);
            actualPath.lineTo(currentX, currentY);
            canvas.drawPath(actualPath, routeActualPaint);
        } else {
            currentX = (chkCount > 1) ? chkX[1] : (pStartX + pEndX) / 2.0f;
            currentY = (chkCount > 1) ? chkY[1] : (pStartY + pEndY) / 2.0f;
        }

        drawCheckpointMarker(canvas, pStartX, pStartY, originStr, "Start Point", "#059669");

        for (int i = 0; i < chkCount; i++) {
            String chkName = (checkpoints != null && i < checkpoints.size()) ? checkpoints.get(i) : "Checkpoint " + (i + 1);
            String chkColor = (i == 0) ? "#059669" : (isDeviated ? "#DC2626" : "#D97706");
            drawCheckpointMarker(canvas, chkX[i], chkY[i], chkName, (i == 0) ? "Verified" : "ETA Next", chkColor);
        }

        drawCheckpointMarker(canvas, pEndX, pEndY, destStr, "Destination", "#0284C7");

        if (pulseGrowing) {
            animPulseRadius += 0.6f;
            if (animPulseRadius > 22) pulseGrowing = false;
        } else {
            animPulseRadius -= 0.6f;
            if (animPulseRadius < 8) pulseGrowing = true;
        }

        String pinColor = (session != null) ? session.getCurrentState().getColorHex() : "#059669";
        pulsePaint.setColor(Color.parseColor(pinColor));
        pulsePaint.setAlpha(90);
        canvas.drawCircle(currentX, currentY, 18 + animPulseRadius, pulsePaint);

        pulsePaint.setAlpha(255);
        canvas.drawCircle(currentX, currentY, 12, pulsePaint);

        textPaint.setColor(Color.parseColor("#0F172A"));
        canvas.drawText("Code Catalysts Location", currentX + 18, currentY - 8, textPaint);

        if (isGeoFenceBreached) {
            textPaint.setColor(Color.parseColor("#DC2626"));
            textPaint.setTextSize(20f);
            canvas.drawText("🚨 GEO-FENCE BREACH DETECTED!", currentX + 18, currentY + 16, textPaint);
            textPaint.setTextSize(24f);
        } else if (isDeviated) {
            textPaint.setColor(Color.parseColor("#DC2626"));
            textPaint.setTextSize(20f);
            canvas.drawText("⚠️ ROUTE DEVIATION DETECTED", currentX + 18, currentY + 16, textPaint);
            textPaint.setTextSize(24f);
        }

        canvas.restore();

        // 2. Draw Floating Map Controls HUD
        float btnW = dpToPx(44);
        float btnH = dpToPx(44);
        float margin = dpToPx(12);

        float right = width - margin;
        float top = margin;

        btnZoomInRect.set(right - btnW, top, right, top + btnH);
        canvas.drawRoundRect(btnZoomInRect, 10, 10, btnBgPaint);
        canvas.drawText("+", btnZoomInRect.centerX() - 7, btnZoomInRect.centerY() + 9, btnTextPaint);

        top += btnH + 10;
        btnZoomOutRect.set(right - btnW, top, right, top + btnH);
        canvas.drawRoundRect(btnZoomOutRect, 10, 10, btnBgPaint);
        canvas.drawText("−", btnZoomOutRect.centerX() - 8, btnZoomOutRect.centerY() + 8, btnTextPaint);

        top += btnH + 10;
        btnRecenterRect.set(right - btnW, top, right, top + btnH);
        canvas.drawRoundRect(btnRecenterRect, 10, 10, btnBgPaint);
        btnTextPaint.setTextSize(20f);
        canvas.drawText("🎯", btnRecenterRect.centerX() - 12, btnRecenterRect.centerY() + 7, btnTextPaint);
        btnTextPaint.setTextSize(28f);

        textPaint.setColor(Color.parseColor("#475569"));
        textPaint.setTextSize(20f);
        canvas.drawText(String.format("Zoom: %.1fx  |  Route: %s → %s", scaleFactor, originStr, destStr), 16, height - 16, textPaint);

        postInvalidateDelayed(50);
    }

    private void drawCheckpointMarker(Canvas canvas, float x, float y, String label, String sub, String colorHex) {
        markerPaint.setColor(Color.parseColor(colorHex));
        canvas.drawCircle(x, y, 9, markerPaint);

        textPaint.setColor(Color.parseColor("#334155"));
        textPaint.setTextSize(20f);
        canvas.drawText(label, x - 20, y + 24, textPaint);
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
