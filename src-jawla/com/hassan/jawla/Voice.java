package com.hassan.jawla;

import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.media.MediaRecorder;

import java.io.File;

/**
 * The voice note: recorded into the app's own folder, played back from it, and never turned into a
 * transcript. The audio file is the record; any text he types is his own words, not a machine's.
 */
public final class Voice {

    private static MediaRecorder recorder;
    private static MediaPlayer player;
    private static String playing = "";

    private Voice() { }

    /** Starts recording into this file. Returns "" on success, or the reason it could not start. */
    public static String start(File out) {
        stopRecorder();
        try {
            if (out.getParentFile() != null && !out.getParentFile().exists()) out.getParentFile().mkdirs();
            if (out.exists()) out.delete();
            MediaRecorder r = new MediaRecorder();
            r.setAudioSource(MediaRecorder.AudioSource.MIC);
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            r.setAudioSamplingRate(44100);
            r.setAudioEncodingBitRate(64000);
            r.setOutputFile(out.getAbsolutePath());
            r.prepare();
            r.start();
            recorder = r;
            return "";
        } catch (Throwable t) {
            stopRecorder();
            if (out.exists()) out.delete();
            return String.valueOf(t.getMessage());
        }
    }

    public static boolean recording() {
        return recorder != null;
    }

    /** Stops and returns the length in milliseconds, or 0 when nothing usable was written. */
    public static long stop(File out) {
        if (recorder == null) return 0;
        try {
            recorder.stop();
        } catch (Throwable t) {
            try {
                recorder.reset();
            } catch (Throwable ignored) {
            }
            stopRecorder();
            if (out != null && out.exists()) out.delete();
            return 0;
        }
        stopRecorder();
        long ms = duration(out);
        if (out == null || !out.isFile() || out.length() == 0) return 0;
        return ms;
    }

    private static void stopRecorder() {
        if (recorder == null) return;
        try {
            recorder.reset();
        } catch (Throwable ignored) {
        }
        try {
            recorder.release();
        } catch (Throwable ignored) {
        }
        recorder = null;
    }

    /** The real length of the file, read from the file itself rather than remembered. */
    public static long duration(File f) {
        if (f == null || !f.isFile()) return 0;
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            r.setDataSource(f.getAbsolutePath());
            String ms = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            return ms == null ? 0 : Long.parseLong(ms.trim());
        } catch (Throwable t) {
            return 0;
        } finally {
            try {
                r.release();
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean playing(String name) {
        return player != null && name != null && name.equals(playing);
    }

    /** Plays a stored note. onEnd runs on the calling thread's looper when it finishes. */
    public static boolean play(File f, final Runnable onEnd) {
        stopPlay();
        if (f == null || !f.isFile()) return false;
        try {
            MediaPlayer p = new MediaPlayer();
            p.setDataSource(f.getAbsolutePath());
            p.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                public void onCompletion(MediaPlayer mp) {
                    stopPlay();
                    if (onEnd != null) onEnd.run();
                }
            });
            p.prepare();
            p.start();
            player = p;
            playing = f.getName();
            return true;
        } catch (Throwable t) {
            stopPlay();
            return false;
        }
    }

    public static void stopPlay() {
        if (player == null) return;
        try {
            player.stop();
        } catch (Throwable ignored) {
        }
        try {
            player.release();
        } catch (Throwable ignored) {
        }
        player = null;
        playing = "";
    }

    /** 0:07 / 1:42, so a length never depends on the interface language. */
    public static String clock(long ms) {
        return Clock.of(ms);
    }
}
