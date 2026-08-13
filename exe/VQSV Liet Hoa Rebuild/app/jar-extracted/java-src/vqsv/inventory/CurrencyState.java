/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

public final class CurrencyState {
    public int money;
    public int badges;

    public CurrencyState() {
        this(0, 0);
    }

    public CurrencyState(int n, int n2) {
        this.money = n;
        this.badges = n2;
    }
}

