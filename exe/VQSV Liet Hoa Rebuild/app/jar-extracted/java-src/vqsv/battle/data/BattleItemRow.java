/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import vqsv.battle.data.VqsvBattleTables;

public final class BattleItemRow {
    public final int id;
    public final int nameTextId;
    public final int iconId;
    public final int descriptionTextId;
    public final int priceOrValue;
    public final int currencyOrType;
    public final int behavior;
    public final int paramA;
    public final int paramB;
    public final int paramC;
    private final VqsvBattleTables tables;

    BattleItemRow(VqsvBattleTables vqsvBattleTables, int n, short[] sArray) {
        this.tables = vqsvBattleTables;
        this.id = n;
        this.nameTextId = VqsvBattleTables.get(sArray, 0, -1);
        this.iconId = VqsvBattleTables.get(sArray, 1, -1);
        this.descriptionTextId = VqsvBattleTables.get(sArray, 2, -1);
        this.priceOrValue = VqsvBattleTables.get(sArray, 3, 0);
        this.currencyOrType = VqsvBattleTables.get(sArray, 4, 0);
        this.behavior = VqsvBattleTables.get(sArray, 5, -1);
        this.paramA = VqsvBattleTables.get(sArray, 6, 0);
        this.paramB = VqsvBattleTables.get(sArray, 7, 0);
        this.paramC = VqsvBattleTables.get(sArray, 8, 0);
    }

    public String name(String string) {
        return this.tables.text(this.nameTextId, string);
    }

    public String description(String string) {
        return this.tables.text(this.descriptionTextId, string);
    }
}

