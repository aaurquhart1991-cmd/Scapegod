package org.scapegod.platform;

import android.content.Context;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.io.IOException;

public final class PlatformServices {
    private final Context context;
    public PlatformServices(Context context) {
        this.context = context.getApplicationContext();
    }
    public String cacheDirectory() throws IOException {
        File dir = new File(context.getFilesDir(), "2006scape-cache");
        if (!dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory())
            throw new IOException("Cannot create cache directory");
        return dir.getAbsolutePath() + File.separator;
    }
    public String clipboard() {
        ClipboardManager manager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = manager == null ? null : manager.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) return "";
        CharSequence value = clip.getItemAt(0).coerceToText(context);
        return value == null ? "" : value.toString();
    }
    public static final class Raster {
        public final int width, height;
        public final int[] pixels;
        Raster(int width, int height, int[] pixels) {
            this.width = width; this.height = height; this.pixels = pixels;
        }
    }
    public Raster decode(byte[] encoded) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bitmap = BitmapFactory.decodeByteArray(encoded, 0, encoded.length, options);
        if (bitmap == null) throw new IOException("Invalid image data");
        try {
            int w = bitmap.getWidth(), h = bitmap.getHeight();
            int[] pixels = new int[Math.multiplyExact(w,h)];
            bitmap.getPixels(pixels,0,w,0,0,w,h);
            return new Raster(w,h,pixels);
        } finally { bitmap.recycle(); }
    }
}
