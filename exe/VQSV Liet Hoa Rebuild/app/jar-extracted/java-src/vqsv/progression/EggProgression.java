/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

import java.security.SecureRandom;
import java.util.Arrays;
import vqsv.progression.EggDrawStream;

public final class EggProgression {
    private static final int FIRST_EGG_TARGET = 10;
    private static final int LATER_EGG_TARGET = 30;
    private static final SecureRandom SEED_SOURCE = new SecureRandom();
    public boolean active;
    public int activeEggItemId;
    public int type;
    public int progress;
    private long drawSeed = SEED_SOURCE.nextLong();
    private long drawIndex;
    public final int[] knownSpecies = new int[39];

    public EggProgression() {
        Arrays.fill(this.knownSpecies, -1);
    }

    public int targetProgress() {
        return this.type == 0 ? 10 : 30;
    }

    public boolean ready() {
        return this.progress >= this.targetProgress();
    }

    public AccelerationOutcome accelerationOutcome() {
        if (!this.active || this.ready()) {
            return AccelerationOutcome.NOT_AVAILABLE;
        }
        return AccelerationOutcome.READY_TO_APPLY;
    }

    public void accelerateToReady() {
        this.progress = this.targetProgress();
    }

    public boolean activateFromSpecialReward() {
        return this.activateFromSpecialReward(0);
    }

    public boolean activateFromSpecialReward(int n) {
        if (this.active) {
            return false;
        }
        this.active = true;
        this.activeEggItemId = n;
        return true;
    }

    public boolean selectForIncubation(int n) {
        if (n < 0) {
            return false;
        }
        if (this.active && this.activeEggItemId != n) {
            this.progress = 0;
        }
        this.active = true;
        this.activeEggItemId = n;
        return true;
    }

    public boolean activateNextQueuedEgg(int n) {
        return this.activateNextQueuedEgg(n, this.activeEggItemId);
    }

    public boolean activateNextQueuedEgg(int n, int n2) {
        if (n <= 0) {
            this.active = false;
            this.activeEggItemId = 0;
            return false;
        }
        this.progress = 0;
        this.active = true;
        this.activeEggItemId = n2;
        return true;
    }

    public boolean recoverMissingFirstActivation(boolean bl) {
        if (!bl || this.active || this.type != 0) {
            return false;
        }
        this.active = true;
        this.activeEggItemId = 0;
        return true;
    }

    public void completeHatch(int n) {
        if (this.drawIndex == Long.MAX_VALUE) {
            throw new IllegalStateException("Egg draw index is exhausted.");
        }
        this.rememberSpecies(n);
        ++this.drawIndex;
        this.progress = 0;
        this.active = false;
        this.activeEggItemId = 0;
    }

    public long drawSeed() {
        return this.drawSeed;
    }

    public long drawIndex() {
        return this.drawIndex;
    }

    public boolean drawAvailable() {
        return this.drawIndex < Long.MAX_VALUE;
    }

    public int previewDraw(String string, int n) {
        return EggDrawStream.bounded(this.drawSeed, this.drawIndex, string, n);
    }

    public void restoreDrawState(long l, long l2) {
        if (l2 < 0L) {
            throw new IllegalArgumentException("Invalid egg draw index.");
        }
        this.drawSeed = l;
        this.drawIndex = l2;
    }

    public void restoreKnownSpecies(int[] nArray) {
        Arrays.fill(this.knownSpecies, -1);
        if (nArray != null) {
            System.arraycopy(nArray, 0, this.knownSpecies, 0, Math.min(nArray.length, this.knownSpecies.length));
        }
    }

    private void rememberSpecies(int n) {
        for (int i = 0; i < this.type && i < this.knownSpecies.length; ++i) {
            if (this.knownSpecies[i] != n) continue;
            return;
        }
        if (this.type < this.knownSpecies.length) {
            this.knownSpecies[this.type] = n;
        }
        this.type = Math.min(this.type + 1, this.knownSpecies.length);
    }

    public static enum AccelerationOutcome {
        NOT_AVAILABLE,
        READY_TO_APPLY;

    }
}

