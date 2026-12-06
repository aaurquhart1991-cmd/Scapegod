/**
 * Desktop stub for AndroidHooks so that guarded code compiles cleanly under Maven.
 * In the Android build, this file is replaced by the actual Android implementation.
 */
public final class AndroidHooks {

    private AndroidHooks() {}

    public interface Services {
        void decodeImage(Sprite sprite, byte[] encoded);
        String getCacheDir();
        String getClipboard();
        boolean isBackground();
        void keyboard(boolean visible);
        void playSound(byte[] buffer, int offset, int length, int level, int delay);
        void setSoundVolume(int config);
        void playMidi(String location, int volume);
        void stopMidi();
        boolean setMidiVolume(int value);
        Object getMusicPlayer();
        void pauseMidi();
        void resumeMidi();
    }
    private static volatile Services services;
    public static void install(Services implementation) { services = implementation; }

    public static boolean isAppInBackground() {
        Services s = services;
        return s != null && s.isBackground();
    }

    public static void decodeImage(Sprite sprite, byte[] abyte0) {
        Services s = services;
        if (s != null) s.decodeImage(sprite, abyte0);
    }

    public static String getClipBoard() {
        Services s = services;
        return s == null ? "" : s.getClipboard();
    }

    public static void takeScreenshot(Game game, boolean sendMessage, String... subfolders) {}

    public static void showErrorScreen(Game game, boolean loadingError, boolean genericLoadingError, boolean rsAlreadyLoaded) {}

    public static void playSound(byte[] buffer, int offset, int length, int level, int delay) { Services s = services; if (s != null) s.playSound(buffer, offset, length, level, delay); }

    public static void setSoundVolume(int config) { Services s = services; if (s != null) s.setSoundVolume(config); }

    public static String getCacheDir() {
        Services s = services;
        return s == null ? "" : s.getCacheDir();
    }

    public static void playMidi(String location, int midiVolume) { Services s = services; if (s != null) s.playMidi(location, midiVolume); }

    public static void stopMidi() { Services s = services; if (s != null) s.stopMidi(); }

    public static boolean setMidiVolume(int value) {
        Services s = services;
        return s != null && s.setMidiVolume(value);
    }

    public static Object getMusicPlayer() {
        Services s = services;
        return s == null ? null : s.getMusicPlayer();
    }

    public static void pauseMidi() { Services s = services; if (s != null) s.pauseMidi(); }

    public static void resumeMidi() { Services s = services; if (s != null) s.resumeMidi(); }

    public static void showKeyboard() { Services s = services; if (s != null) s.keyboard(true); }

    public static void hideKeyboard() { Services s = services; if (s != null) s.keyboard(false); }

    public static void drawModernMinimap(Object graphics, int[] minimapPixels, int windowWidth) {}

    public static Object getRenderGraphics(Object screenGraphics) {
        return screenGraphics;
    }

    public static void flip(Object screenGraphics) {}

    public static void loadExternalDexPlugins(java.io.File file, java.util.List<ClientPlugin> plugins, java.util.List<ClientScript> scripts) {}

    public static void showPluginManagerDialog(Game game) {}

    public static void openScriptsFolder() {
        try {
            java.io.File dir = new java.io.File(Signlink.findcachedir(), "scripts");
            if (!dir.exists()) dir.mkdirs();
            java.awt.Desktop.getDesktop().open(dir);
        } catch (Throwable ignored) {}
    }
}
