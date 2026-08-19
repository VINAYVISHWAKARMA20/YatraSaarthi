package com.sih.touristsafety.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class QrCodeView extends View {

    private Paint blackPaint;
    private Paint whitePaint;
    private Paint accentPaint;
    private String qrData = "YATRASAARTHI_EMERGENCY_DATA";

    public QrCodeView(Context context) {
        super(context);
        init();
    }

    public QrCodeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        blackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        blackPaint.setColor(Color.parseColor("#0F172A"));
        blackPaint.setStyle(Paint.Style.FILL);

        whitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        whitePaint.setColor(Color.WHITE);
        whitePaint.setStyle(Paint.Style.FILL);

        accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        accentPaint.setColor(Color.parseColor("#0284C7"));
        accentPaint.setStyle(Paint.Style.FILL);
    }

    public void setQrData(String data) {
        if (data != null) {
            this.qrData = data;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height);
        if (size <= 0) return;

        // White background card
        canvas.drawColor(Color.WHITE);

        int matrixSize = 25; // 25x25 grid
        float cellSize = (float) size / matrixSize;

        // Deterministic pseudo-random seed based on qrData string length and hash
        int seed = qrData.hashCode();

        // Draw 25x25 QR matrix modules
        for (int row = 0; row < matrixSize; row++) {
            for (int col = 0; col < matrixSize; col++) {
                // Skip finder patterns (top-left, top-right, bottom-left 7x7 areas)
                if ((row < 7 && col < 7) || (row < 7 && col >= matrixSize - 7) || (row >= matrixSize - 7 && col < 7)) {
                    continue;
                }

                // Deterministic module placement formula
                boolean isBlack = (((row * 37 + col * 19 + seed) % 3) == 0) || (((row + col) % 2) == 0 && ((row * col) % 5) != 0);
                if (isBlack) {
                    float left = col * cellSize;
                    float top = row * cellSize;
                    canvas.drawRect(left, top, left + cellSize, top + cellSize, blackPaint);
                }
            }
        }

        // Draw 3 Finder Patterns (Top-Left, Top-Right, Bottom-Left)
        drawFinderPattern(canvas, 0, 0, cellSize);
        drawFinderPattern(canvas, (matrixSize - 7) * cellSize, 0, cellSize);
        drawFinderPattern(canvas, 0, (matrixSize - 7) * cellSize, cellSize);

        // Center emblem accent square
        float cx = size / 2.0f;
        float cy = size / 2.0f;
        float emblemR = cellSize * 2.5f;
        canvas.drawRoundRect(new RectF(cx - emblemR, cy - emblemR, cx + emblemR, cy + emblemR), 8, 8, whitePaint);
        canvas.drawRoundRect(new RectF(cx - emblemR + 3, cy - emblemR + 3, cx + emblemR - 3, cy + emblemR - 3), 6, 6, accentPaint);
    }

    private void drawFinderPattern(Canvas canvas, float left, float top, float cellSize) {
        float size = 7 * cellSize;
        // Outer black 7x7 square
        canvas.drawRect(left, top, left + size, top + size, blackPaint);
        // Inner white 5x5 square
        canvas.drawRect(left + cellSize, top + cellSize, left + size - cellSize, top + size - cellSize, whitePaint);
        // Center black 3x3 square
        canvas.drawRect(left + 2 * cellSize, top + 2 * cellSize, left + size - 2 * cellSize, top + size - 2 * cellSize, blackPaint);
    }
}
