package org.scapegod.platform;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.MotionEvent;

/** Presents original client raster tiles without altering their contents. */
public final class OriginalFrameView extends View {
    public interface PointerSink {
        void pointer(int action, int x, int y);
    }
    private final Object lock = new Object();
    private final Bitmap frame = Bitmap.createBitmap(765, 503, Bitmap.Config.ARGB_8888);
    private final Paint paint = new Paint();
    private final RectF destination = new RectF();
    private volatile PointerSink pointerSink;
    private int[] opaque = new int[0];
    public OriginalFrameView(Context context) {
        super(context);
        frame.eraseColor(Color.BLACK);
        paint.setFilterBitmap(false);
        setFocusableInTouchMode(true);
    }
    public void setPointerSink(PointerSink sink) { pointerSink = sink; }
    public void blit(int[] rgb, int width, int height, int x, int y) {
        if (width <= 0 || height <= 0 || (long) width * height > rgb.length)
            throw new IllegalArgumentException("Invalid raster dimensions");
        int left = Math.max(0, x), top = Math.max(0, y);
        int right = (int)Math.min(765L, (long)x + width);
        int bottom = (int)Math.min(503L, (long)y + height);
        if (right <= left || bottom <= top) return;
        int w = right-left, h = bottom-top;
        synchronized (lock) {
            if (opaque.length < w*h) opaque = new int[w*h];
            for (int row=0; row<h; row++) {
                int source = (top-y+row)*width + left-x;
                for (int col=0; col<w; col++)
                    opaque[row*w+col] = rgb[source+col] | 0xff000000;
            }
            frame.setPixels(opaque, 0, w, left, top, w, h);
        }
    }
    public void present() { postInvalidateOnAnimation(); }
    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        float scale = Math.min(w/765f, h/503f);
        float left = (w-765*scale)/2f, top = (h-503*scale)/2f;
        destination.set(left, top, left+765*scale, top+503*scale);
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.BLACK);
        synchronized (lock) { canvas.drawBitmap(frame, null, destination, paint); }
    }
    private int activePointer = -1;
    @Override public boolean onTouchEvent(MotionEvent event) {
        PointerSink sink = pointerSink;
        if (sink == null || destination.isEmpty()) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            if (!destination.contains(event.getX(), event.getY())) return false;
            activePointer = event.getPointerId(0);
        }
        if (activePointer == -1) return false;
        if (action == MotionEvent.ACTION_POINTER_DOWN) return true;
        int index = event.findPointerIndex(activePointer);
        if (index < 0) { sink.pointer(MotionEvent.ACTION_CANCEL, 0, 0); activePointer=-1; return true; }
        if (action == MotionEvent.ACTION_POINTER_UP) {
            if (event.getPointerId(event.getActionIndex()) != activePointer) return true;
            action = MotionEvent.ACTION_UP;
        }
        int x = Math.max(0, Math.min(764, (int)((event.getX(index)-destination.left)*765/destination.width())));
        int y = Math.max(0, Math.min(502, (int)((event.getY(index)-destination.top)*503/destination.height())));
        sink.pointer(action, x, y);
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) activePointer = -1;
        if (action == MotionEvent.ACTION_UP) performClick();
        return true;
    }
    @Override public boolean performClick() { super.performClick(); return true; }
}
