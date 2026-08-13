/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import java.util.Arrays;

public final class VqsvBattleLevelUpView {
    public static final VqsvBattleLevelUpView EMPTY = new VqsvBattleLevelUpView(false, false, "", -1, -1, 0, 0, 1, 0, new int[4], new int[4], "");
    public final boolean visible;
    public final boolean leveled;
    public final String name;
    public final int visualId;
    public final int elementId;
    public final int level;
    public final int expValue;
    public final int expMax;
    public final int expPercent;
    public final int[] oldStats;
    public final int[] newStats;
    public final String message;

    public VqsvBattleLevelUpView(boolean bl, boolean bl2, String string, int n, int n2, int n3, int n4, int n5, int n6, int[] nArray, int[] nArray2, String string2) {
        this.visible = bl;
        this.leveled = bl2;
        this.name = string == null ? "" : string;
        this.visualId = n;
        this.elementId = n2;
        this.level = n3;
        this.expValue = Math.max(0, n4);
        this.expMax = Math.max(1, n5);
        this.expPercent = Math.max(0, Math.min(100, n6));
        this.oldStats = nArray == null ? new int[4] : Arrays.copyOf(nArray, 4);
        this.newStats = nArray2 == null ? new int[4] : Arrays.copyOf(nArray2, 4);
        this.message = string2 == null ? "" : string2;
    }
}

