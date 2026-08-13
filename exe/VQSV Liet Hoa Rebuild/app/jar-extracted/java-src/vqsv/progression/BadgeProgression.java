/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

import java.util.Arrays;

public final class BadgeProgression {
    public static final int BADGE_COUNT = 17;
    public static final int LIET_HOA = 0;
    public static final int MOC_QUY = 1;
    public static final int DAI_DIA = 2;
    public static final int THUY_LAM = 3;
    public static final int HOA_PHONG = 4;
    public static final int U_LINH = 5;
    public static final int LOI_DIEN = 6;
    public static final int HOANG_KIM = 7;
    public static final int DIEN_MIEU = 8;
    public static final int TUYET_CAU_BAO_BAO = 9;
    public static final int BA_TUOC_CANH_CUT = 10;
    public static final int YEU_TAC_KINH = 11;
    public static final int TIEU_BACH_LONG = 12;
    public static final int LOI_QUANG_HAU = 13;
    public static final int HOA_MAN_DA_LA = 14;
    public static final int NHAM_NHAM_QUY = 15;
    public static final int DOC_BA_LOI = 16;
    private static final int SOURCE_ACHIEVED = 2;
    private static final int SOURCE_ENHANCED = 1;
    private static final int BASE_DARK_RADIUS = 50;
    private static final int LIET_HOA_DARK_RADIUS = 110;
    private final int[] achieved = new int[17];
    private final int[] enhanced = new int[17];

    public boolean grant(int n) {
        if (!BadgeProgression.valid(n) || this.achieved(n)) {
            return false;
        }
        this.achieved[n] = 2;
        return true;
    }

    public boolean enhance(int n) {
        if (!this.enhanceable(n) || !this.achieved(n) || this.enhanced(n)) {
            return false;
        }
        this.enhanced[n] = 1;
        return true;
    }

    public boolean achieved(int n) {
        return BadgeProgression.valid(n) && this.achieved[n] == 2;
    }

    public boolean enhanced(int n) {
        return BadgeProgression.valid(n) && this.enhanced[n] == 1;
    }

    public boolean enhanceable(int n) {
        return BadgeProgression.valid(n) && n < 8 && n != 7;
    }

    public int sourceStatus(int n, int n2) {
        if (!BadgeProgression.valid(n)) {
            return 0;
        }
        if (n2 == 0) {
            return this.achieved[n];
        }
        return n2 == 1 ? this.enhanced[n] : 0;
    }

    public int sourceStatus(int n) {
        return this.sourceStatus(n, 0);
    }

    public int[] achievedSnapshot() {
        return Arrays.copyOf(this.achieved, this.achieved.length);
    }

    public int[] enhancedSnapshot() {
        return Arrays.copyOf(this.enhanced, this.enhanced.length);
    }

    public void restore(int[] nArray, int[] nArray2) {
        Arrays.fill(this.achieved, 0);
        Arrays.fill(this.enhanced, 0);
        for (int i = 0; i < 17; ++i) {
            if (BadgeProgression.value(nArray, i) > 0) {
                this.achieved[i] = 2;
            }
            if (!this.enhanceable(i) || BadgeProgression.value(nArray2, i) <= 0) continue;
            this.enhanced[i] = 1;
        }
    }

    public int darknessVisibilityRadius() {
        return this.achieved(0) ? 110 : 50;
    }

    public boolean canClearTrees() {
        return this.achieved(1);
    }

    public boolean canBreakRocks() {
        return this.achieved(2);
    }

    public boolean canTraverseWater() {
        return this.achieved(3);
    }

    public boolean canGrowSeeds() {
        return this.achieved(5);
    }

    private static boolean valid(int n) {
        return n >= 0 && n < 17;
    }

    private static int value(int[] nArray, int n) {
        return nArray != null && n < nArray.length ? nArray[n] : 0;
    }
}

