/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import vqsv.battle.data.VqsvBattleTables;

public final class BattleStatusRow {
    public final int id;
    public final int nameTextId;
    public final int iconOrType;
    public final int descriptionTextId;
    private final short[] raw;
    private final VqsvBattleTables tables;

    BattleStatusRow(VqsvBattleTables vqsvBattleTables, int n, short[] sArray) {
        this.tables = vqsvBattleTables;
        this.id = n;
        this.raw = sArray;
        this.nameTextId = VqsvBattleTables.get(sArray, 0, -1);
        this.iconOrType = VqsvBattleTables.get(sArray, 1, -1);
        this.descriptionTextId = VqsvBattleTables.get(sArray, 2, -1);
    }

    public String name(String string) {
        return this.tables.text(this.nameTextId, string);
    }

    public String description(String string) {
        return this.tables.text(this.descriptionTextId, string);
    }

    public int param(int n, int n2) {
        return VqsvBattleTables.get(this.raw, n, n2);
    }
}

