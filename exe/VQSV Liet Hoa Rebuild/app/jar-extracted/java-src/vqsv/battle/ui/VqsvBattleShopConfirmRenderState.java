/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class VqsvBattleShopConfirmRenderState {
    public static final VqsvBattleShopConfirmRenderState EMPTY = new VqsvBattleShopConfirmRenderState(-1, 1, 0, 0);
    public final int itemId;
    public final int quantity;
    public final int total;
    public final int currency;

    public VqsvBattleShopConfirmRenderState(int n, int n2, int n3, int n4) {
        this.itemId = n;
        this.quantity = Math.max(1, n2);
        this.total = Math.max(0, n3);
        this.currency = Math.max(0, n4);
    }
}

