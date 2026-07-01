package com.example.b2b.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class Signaturecanvasview extends View {

    private Paint paint;
    private Path path;
    private Bitmap bitmap;
    private Canvas bitmapCanvas;

    // Smooth curve tracking
    private float lastX, lastY;
    private static final float TOUCH_TOLERANCE = 4f;

    public Signaturecanvasview(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setColor(0xFFA78BFA);          // purple ink — matches your theme
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);  // rounded ends = smooth pen feel
        paint.setStrokeWidth(6f);             // default medium stroke

        path = new Path();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        // Create offscreen bitmap — this is the key to smooth drawing
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bitmapCanvas = new Canvas(bitmap);
        bitmapCanvas.drawColor(0xFF111827); // match canvas background
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Draw committed strokes from bitmap
        canvas.drawBitmap(bitmap, 0, 0, null);
        // Draw current in-progress stroke live
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        // Tell parent ScrollView to not intercept — critical fix for lag
        getParent().requestDisallowInterceptTouchEvent(true);

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                path.moveTo(x, y);
                lastX = x;
                lastY = y;
                break;

            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(x - lastX);
                float dy = Math.abs(y - lastY);
                if (dx >= TOUCH_TOLERANCE || dy >= TOUCH_TOLERANCE) {
                    // Quadratic bezier for smooth curves (not jagged lines)
                    path.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
                    lastX = x;
                    lastY = y;
                }
                break;

            case MotionEvent.ACTION_UP:
                path.lineTo(x, y);
                // Commit stroke to bitmap so it persists
                bitmapCanvas.drawPath(path, paint);
                path.reset();
                break;
        }

        invalidate(); // triggers onDraw efficiently
        return true;
    }

    // Call from btnStrokeThin / Medium / Thick click listeners
    public void setStrokeWidth(float width) {
        paint.setStrokeWidth(width);
    }

    // Call from btnClearSignature
    public void clear() {
        bitmapCanvas.drawColor(0xFF111827);
        path.reset();
        invalidate();
    }

    // Call from btnSaveSignature — returns bitmap for upload/storage
    public Bitmap getSignatureBitmap() {
        return bitmap;
    }

    public boolean isEmpty() {
        // Simple check — compare to a blank bitmap
        Bitmap blank = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        new Canvas(blank).drawColor(0xFF111827);
        return bitmap.sameAs(blank);
    }
}