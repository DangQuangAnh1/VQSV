/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.util.Arrays;

public final class LearnThresholdRow {
    public final int id;
    private final short[] thresholds;

    LearnThresholdRow(int n, short[] sArray) {
        this.id = n;
        this.thresholds = Arrays.copyOf(sArray, sArray.length);
    }

    public int maxLearnTier(int n, int n2) {
        if (n < 0 || n >= this.thresholds.length) {
            return n2;
        }
        return this.thresholds[n];
    }
}

