/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

final class PetQualityUpgradeAssets {
    private static final String ROOT = "/vqsv/data/unified/pet-quality-upgrade/";
    static final BufferedImage[] STAR_STATES = PetQualityUpgradeAssets.frames("quality-star-assets-v1/assets/states/", new String[]{"empty-gray.png", "normal-gold.png", "prepare-glow.png", "new-success.png", "failed-crack.png"});
    static final BufferedImage[] STAR_GLOW = PetQualityUpgradeAssets.numbered("quality-star-assets-v1/assets/glow/glow-", 5);
    static final BufferedImage[] ENERGY_CORE = PetQualityUpgradeAssets.numbered("energy-core-v1/assets/frames/energy-core-", 7);
    static final BufferedImage[] ENERGY_STREAM = PetQualityUpgradeAssets.numbered("energy-stream-v1/assets/frames/energy-stream-", 6);
    static final BufferedImage[] SUCCESS = PetQualityUpgradeAssets.numbered("quality-success-effect-v1/assets/frames/success-", 10);
    static final BufferedImage[] FAILURE = PetQualityUpgradeAssets.numbered("quality-failure-effect-v1/assets/frames/failure-", 8);
    static final int[] STAR_GLOW_DURATIONS_MS = new int[]{90, 90, 90, 90, 90};
    static final int[] ENERGY_CORE_DURATIONS_MS = new int[]{110, 100, 100, 110, 130, 100, 180};
    static final int[] ENERGY_STREAM_DURATIONS_MS = new int[]{90, 90, 100, 110, 130, 150};
    static final int[] SUCCESS_DURATIONS_MS = new int[]{80, 80, 90, 110, 90, 90, 80, 70, 70, 360};
    static final int[] FAILURE_DURATIONS_MS = new int[]{100, 100, 100, 110, 110, 100, 120, 260};
    static final int CORE_START_TICK = 4;
    static final int STREAM_START_TICK = 10;
    static final int CHARGE_COMMIT_TICK = Math.max(4 + PetQualityUpgradeAssets.durationTicks(ENERGY_CORE_DURATIONS_MS), 10 + PetQualityUpgradeAssets.durationTicks(ENERGY_STREAM_DURATIONS_MS)) + 5;

    private PetQualityUpgradeAssets() {
    }

    static BufferedImage timedFrame(BufferedImage[] bufferedImageArray, int[] nArray, int n, boolean bl) {
        if (bufferedImageArray.length == 0 || nArray.length != bufferedImageArray.length) {
            return null;
        }
        return bufferedImageArray[PetQualityUpgradeAssets.frameIndex(nArray, n, bl)];
    }

    static int frameIndex(int[] nArray, int n, boolean bl) {
        int n2 = PetQualityUpgradeAssets.totalDurationMs(nArray);
        if (n2 <= 0) {
            return 0;
        }
        long l = (long)Math.max(0, n) * 66L;
        int n3 = bl ? (int)(l % (long)n2) : (int)Math.min((long)n2 - 1L, l);
        int n4 = 0;
        for (int i = 0; i < nArray.length; ++i) {
            if (n3 >= (n4 += Math.max(1, nArray[i]))) continue;
            return i;
        }
        return nArray.length - 1;
    }

    static int durationTicks(int[] nArray) {
        int n = PetQualityUpgradeAssets.totalDurationMs(nArray);
        return Math.max(1, (n + 66 - 1) / 66);
    }

    static int resultDurationTicks(boolean bl) {
        return PetQualityUpgradeAssets.durationTicks(bl ? SUCCESS_DURATIONS_MS : FAILURE_DURATIONS_MS);
    }

    private static int totalDurationMs(int[] nArray) {
        int n = 0;
        for (int n2 : nArray) {
            n += Math.max(1, n2);
        }
        return n;
    }

    private static BufferedImage[] numbered(String string, int n) {
        String[] stringArray = new String[n];
        for (int i = 0; i < n; ++i) {
            stringArray[i] = string + PetQualityUpgradeAssets.twoDigits(i) + ".png";
        }
        return PetQualityUpgradeAssets.frames("", stringArray);
    }

    private static BufferedImage[] frames(String string, String[] stringArray) {
        BufferedImage[] bufferedImageArray = new BufferedImage[stringArray.length];
        for (int i = 0; i < stringArray.length; ++i) {
            bufferedImageArray[i] = PetQualityUpgradeAssets.load(ROOT + string + stringArray[i]);
        }
        return bufferedImageArray;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static BufferedImage load(String string) {
        try (InputStream inputStream = PetQualityUpgradeAssets.class.getResourceAsStream(string);){
            if (inputStream == null) {
                BufferedImage bufferedImage2 = null;
                return bufferedImage2;
            }
            BufferedImage bufferedImage = ImageIO.read(inputStream);
            return bufferedImage;
        }
        catch (IOException iOException) {
            return null;
        }
    }

    private static String twoDigits(int n) {
        return n < 10 ? "0" + n : String.valueOf(n);
    }
}

