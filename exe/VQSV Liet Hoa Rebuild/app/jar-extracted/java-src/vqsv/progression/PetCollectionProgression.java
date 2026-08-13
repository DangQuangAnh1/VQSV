/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

import java.util.Arrays;
import java.util.function.IntPredicate;

public final class PetCollectionProgression {
    public static final byte UNSEEN = 0;
    public static final byte SEEN = 1;
    public static final byte COLLECTED = 2;
    public static final int SPECIES_COUNT = 202;
    public static final int V4_SPECIES_BASE = 202;
    public static final int V4_SPECIES_COUNT = 72;
    private static final int[] CONVENIENCE_REWARD_MILESTONES = new int[]{10, 15, 20, 30, 40, 50, 100};
    private final byte[] states = new byte[202];
    private final byte[] v4States = new byte[72];
    private final boolean[] convenienceRewardsClaimed = new boolean[CONVENIENCE_REWARD_MILESTONES.length];

    public byte status(int n) {
        if (PetCollectionProgression.validSpecies(n)) {
            return this.states[n];
        }
        return PetCollectionProgression.validV4Species(n) ? this.v4States[n - 202] : (byte)0;
    }

    public boolean seen(int n) {
        return this.status(n) >= 1;
    }

    public boolean collected(int n) {
        return this.status(n) == 2;
    }

    public boolean markSeen(int n) {
        if (PetCollectionProgression.validSpecies(n)) {
            if (this.states[n] >= 1) {
                return false;
            }
            this.states[n] = 1;
            return true;
        }
        if (!PetCollectionProgression.validV4Species(n) || this.v4States[n - 202] >= 1) {
            return false;
        }
        this.v4States[n - 202] = 1;
        return true;
    }

    public boolean markCollected(int n) {
        if (PetCollectionProgression.validSpecies(n)) {
            if (this.states[n] == 2) {
                return false;
            }
            this.states[n] = 2;
            return true;
        }
        if (!PetCollectionProgression.validV4Species(n) || this.v4States[n - 202] == 2) {
            return false;
        }
        this.v4States[n - 202] = 2;
        return true;
    }

    public int v4CollectedSpeciesCount() {
        int n = 0;
        for (byte by : this.v4States) {
            if (by != 2) continue;
            ++n;
        }
        return n;
    }

    public int collectedSpeciesCount() {
        return this.countCollected(n -> true);
    }

    public int countCollected(IntPredicate intPredicate) {
        int n = 0;
        for (int i = 0; i < this.states.length; ++i) {
            if (this.states[i] != 2 || !intPredicate.test(i)) continue;
            ++n;
        }
        return n;
    }

    public byte[] snapshot() {
        return Arrays.copyOf(this.states, this.states.length);
    }

    public int nextConvenienceRewardTier() {
        for (int i = 0; i < this.convenienceRewardsClaimed.length; ++i) {
            if (this.convenienceRewardsClaimed[i]) continue;
            return i;
        }
        return this.convenienceRewardsClaimed.length;
    }

    public int convenienceRewardMilestone(int n) {
        return n >= 0 && n < CONVENIENCE_REWARD_MILESTONES.length ? CONVENIENCE_REWARD_MILESTONES[n] : -1;
    }

    public boolean convenienceRewardReady(int n) {
        return n >= 0 && n < this.convenienceRewardsClaimed.length && !this.convenienceRewardsClaimed[n] && this.collectedSpeciesCount() >= CONVENIENCE_REWARD_MILESTONES[n];
    }

    public boolean claimConvenienceReward(int n) {
        if (!this.convenienceRewardReady(n)) {
            return false;
        }
        this.convenienceRewardsClaimed[n] = true;
        return true;
    }

    public boolean[] convenienceRewardsSnapshot() {
        return Arrays.copyOf(this.convenienceRewardsClaimed, this.convenienceRewardsClaimed.length);
    }

    public void restore(byte[] byArray) {
        byte by;
        int n;
        Arrays.fill(this.states, (byte)0);
        Arrays.fill(this.v4States, (byte)0);
        if (byArray == null) {
            return;
        }
        for (n = 0; n < this.states.length && n < byArray.length; ++n) {
            by = byArray[n];
            this.states[n] = by < 0 || by > 2 ? (byte)0 : by;
        }
        for (n = 0; n < this.v4States.length && 202 + n < byArray.length; ++n) {
            by = byArray[202 + n];
            this.v4States[n] = by < 0 || by > 2 ? (byte)0 : by;
        }
    }

    public void restoreConvenienceRewards(boolean[] blArray) {
        Arrays.fill(this.convenienceRewardsClaimed, false);
        if (blArray == null) {
            return;
        }
        System.arraycopy(blArray, 0, this.convenienceRewardsClaimed, 0, Math.min(blArray.length, this.convenienceRewardsClaimed.length));
    }

    private static boolean validSpecies(int n) {
        return n >= 0 && n < 202;
    }

    private static boolean validV4Species(int n) {
        return n >= 202 && n < 274;
    }
}

