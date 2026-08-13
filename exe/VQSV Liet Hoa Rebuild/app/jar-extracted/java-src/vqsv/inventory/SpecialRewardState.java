/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

public final class SpecialRewardState {
    public final int id;
    public boolean unlocked;
    public int stackCount;

    public SpecialRewardState(int n) {
        this(n, false, 0);
    }

    public SpecialRewardState(int n, boolean bl, int n2) {
        this.id = n;
        this.unlocked = bl;
        this.stackCount = n2;
    }
}

