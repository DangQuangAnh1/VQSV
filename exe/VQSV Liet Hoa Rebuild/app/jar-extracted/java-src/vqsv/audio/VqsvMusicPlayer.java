/*
 * Decompiled with CFR 0.152.
 */
package vqsv.audio;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequencer;
import vqsv.resource.AssetPaths;

public final class VqsvMusicPlayer {
    private static Sequencer sequencer;
    private static boolean requested;
    private static String currentName;

    private VqsvMusicPlayer() {
    }

    public static synchronized void startLoop(AssetPaths assetPaths, String string) {
        requested = true;
        VqsvMusicPlayer.playLoop(assetPaths, string);
    }

    public static synchronized void startLoopIfEnabled(AssetPaths assetPaths, String string) {
        if (!requested) {
            return;
        }
        VqsvMusicPlayer.playLoop(assetPaths, string);
    }

    public static synchronized boolean isEnabled() {
        return requested;
    }

    private static void playLoop(AssetPaths assetPaths, String string) {
        if (Boolean.getBoolean("vqsv.audio.disabled")) {
            currentName = string;
            return;
        }
        try {
            Path path = assetPaths.soundOriginal(string + ".mid");
            if (!Files.isRegularFile(path, new LinkOption[0])) {
                System.err.println("VQSV music missing: " + String.valueOf(path));
                return;
            }
            if (sequencer != null && sequencer.isOpen()) {
                if (sequencer.isRunning() && string.equals(currentName)) {
                    return;
                }
                sequencer.stop();
                sequencer.close();
            }
            currentName = string;
            sequencer = MidiSystem.getSequencer();
            sequencer.open();
            sequencer.setSequence(MidiSystem.getSequence(path.toFile()));
            sequencer.setLoopCount(-1);
            sequencer.start();
        }
        catch (Exception exception) {
            System.err.println("VQSV music unavailable: " + exception.getMessage());
        }
    }

    public static synchronized void stop() {
        requested = false;
        currentName = "";
        if (sequencer == null) {
            return;
        }
        try {
            sequencer.stop();
            sequencer.close();
        }
        catch (Exception exception) {
        }
        finally {
            sequencer = null;
        }
    }

    static {
        currentName = "";
    }
}

