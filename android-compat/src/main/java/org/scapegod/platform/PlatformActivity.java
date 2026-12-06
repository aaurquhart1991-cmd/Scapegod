package org.scapegod.platform;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;

/** Platform host; concrete engine binding is supplied by the Android port. */
public abstract class PlatformActivity extends Activity {
    public interface Engine {
        void start(OriginalFrameView display);
        void resume();
        void pause();
        void stop();
        void pointer(int action, int x, int y);
        boolean key(int action, int keyCode, int unicode);
    }
    private Engine engine;
    private OriginalFrameView display;
    protected abstract Engine createEngine();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        display = new OriginalFrameView(this);
        setContentView(display);
        display.requestFocus();
        engine = createEngine();
        display.setPointerSink((action,x,y) -> engine.pointer(action,x,y));
        engine.start(display);
    }
    @Override protected void onResume() {
        super.onResume();
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        if (engine != null) engine.resume();
    }
    @Override protected void onPause() {
        if (engine != null) engine.pause();
        super.onPause();
    }
    @Override protected void onDestroy() {
        if (display != null) display.setPointerSink(null);
        if (engine != null) engine.stop();
        super.onDestroy();
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() != KeyEvent.KEYCODE_BACK && engine != null &&
            engine.key(event.getAction(), event.getKeyCode(), event.getUnicodeChar())) return true;
        return super.dispatchKeyEvent(event);
    }
    public void showKeyboard() {
        runOnUiThread(() -> {
            display.requestFocus();
            ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
                .showSoftInput(display, InputMethodManager.SHOW_IMPLICIT);
        });
    }
    public void hideKeyboard() {
        runOnUiThread(() -> ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(display.getWindowToken(), 0));
    }
}
