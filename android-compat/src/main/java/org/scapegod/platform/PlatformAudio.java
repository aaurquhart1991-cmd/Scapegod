package org.scapegod.platform;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.AudioAttributes;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class PlatformAudio implements AutoCloseable {
    private final File cache;
    private final Map<MediaPlayer,File> effects = new HashMap<>();
    private MediaPlayer midi;
    private boolean closed;
    private float musicVolume = 1f;
    public PlatformAudio(Context context) { cache = context.getCacheDir(); }
    private MediaPlayer player(File file, int usage) throws IOException {
        MediaPlayer p = new MediaPlayer();
        try {
            p.setAudioAttributes(new AudioAttributes.Builder().setUsage(usage).build());
            p.setDataSource(file.getAbsolutePath());
            p.prepare();
            return p;
        } catch (IOException | RuntimeException e) { p.release(); throw e; }
    }
    public synchronized void playWave(byte[] data, int offset, int length, float volume) throws IOException {
        if (closed) return;
        if (offset < 0 || length <= 0 || offset > data.length-length) throw new IllegalArgumentException();
        File file = File.createTempFile("scape-sound-", ".wav", cache);
        MediaPlayer p = null;
        try {
            try (FileOutputStream out = new FileOutputStream(file)) { out.write(data,offset,length); }
            p = player(file, AudioAttributes.USAGE_GAME);
            effects.put(p,file);
            p.setVolume(clamp(volume),clamp(volume));
            p.setOnCompletionListener(this::releaseEffect);
            p.setOnErrorListener((mp,what,extra) -> { releaseEffect(mp); return true; });
            p.start();
        } catch (IOException | RuntimeException e) {
            if (p != null) { effects.remove(p); p.release(); }
            file.delete();
            throw e;
        }
    }
    private synchronized void releaseEffect(MediaPlayer p) {
        File file = effects.remove(p);
        if (file != null) { p.release(); file.delete(); }
    }
    public synchronized void playMidi(File file) throws IOException {
        if (closed) return;
        stopMidi();
        midi = player(file, AudioAttributes.USAGE_GAME);
        midi.setVolume(musicVolume,musicVolume);
        midi.start();
    }
    public synchronized void stopMidi() { if (midi != null) { midi.release(); midi=null; } }
    public synchronized void pauseMidi() { if (midi != null && midi.isPlaying()) midi.pause(); }
    public synchronized void resumeMidi() { if (midi != null) midi.start(); }
    public synchronized void setMusicVolume(float volume) {
        musicVolume=clamp(volume);
        if (midi != null) midi.setVolume(musicVolume,musicVolume);
    }
    private static float clamp(float v) { return Math.max(0f,Math.min(1f,v)); }
    @Override public synchronized void close() {
        closed=true;
        stopMidi();
        for (MediaPlayer p : effects.keySet()) { p.release(); effects.get(p).delete(); }
        effects.clear();
    }
}
