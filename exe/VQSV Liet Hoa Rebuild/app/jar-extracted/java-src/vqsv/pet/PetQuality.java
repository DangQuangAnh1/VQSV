/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet;

public final class PetQuality {
    public static final int MIN = 1;
    public static final int MAX = 5;
    public static final int NEUTRAL = 3;
    private static final int[] STAT_PERCENT = new int[]{90, 95, 100, 110, 125};

    private PetQuality() {
    }

    public static boolean valid(int n) {
        return n >= 1 && n <= 5;
    }

    public static int resolve(int n, int n2) {
        if (PetQuality.valid(n)) {
            return n;
        }
        if (PetQuality.valid(n2)) {
            return n2;
        }
        return 3;
    }

    public static int statPercent(int n) {
        return STAT_PERCENT[PetQuality.resolve(n, 3) - 1];
    }
}

