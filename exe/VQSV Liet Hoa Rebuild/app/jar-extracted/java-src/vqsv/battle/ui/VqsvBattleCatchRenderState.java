/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class VqsvBattleCatchRenderState {
    public static final VqsvBattleCatchRenderState EMPTY = new VqsvBattleCatchRenderState(-1, -1, 0, 0, -1, 0, -1, false, false, false, 0, 0, 10, false);
    public final int spriteId;
    public final int phase;
    public final int ticks;
    public final int animCursor;
    public final int itemId;
    public final int chance;
    public final int roll;
    public final boolean caught;
    public final boolean visible;
    public final boolean effectVisible;
    public final int effectDx;
    public final int effectDy;
    public final int effectScale10;
    public final boolean enemyHidden;

    public VqsvBattleCatchRenderState(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean bl, boolean bl2, boolean bl3, int n8, int n9, int n10, boolean bl4) {
        this.spriteId = n;
        this.phase = n2;
        this.ticks = Math.max(0, n3);
        this.animCursor = Math.max(0, n4);
        this.itemId = n5;
        this.chance = Math.max(0, n6);
        this.roll = n7;
        this.caught = bl;
        this.visible = bl2;
        this.effectVisible = bl3;
        this.effectDx = n8;
        this.effectDy = n9;
        this.effectScale10 = Math.max(1, n10);
        this.enemyHidden = bl4;
    }
}

