/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import vqsv.battle.data.VqsvBattleTables;

public final class BadgeRow {
    public final int id;
    public final int nameTextId;
    public final int iconCell;
    public final int baseDescriptionTextId;
    public final int enhancedDescriptionTextId;
    public final int acquisitionTextId;
    public final int effectParamA;
    public final int effectParamB;
    private final VqsvBattleTables tables;

    BadgeRow(VqsvBattleTables vqsvBattleTables, int n, short[] sArray) {
        this.tables = vqsvBattleTables;
        this.id = n;
        this.nameTextId = VqsvBattleTables.get(sArray, 0, -1);
        this.iconCell = VqsvBattleTables.get(sArray, 1, -1);
        this.baseDescriptionTextId = VqsvBattleTables.get(sArray, 2, -1);
        this.enhancedDescriptionTextId = VqsvBattleTables.get(sArray, 3, -1);
        this.acquisitionTextId = VqsvBattleTables.get(sArray, 4, -1);
        this.effectParamA = VqsvBattleTables.get(sArray, 5, 0);
        this.effectParamB = VqsvBattleTables.get(sArray, 6, 0);
    }

    public String name(String string) {
        return this.tables.text(this.nameTextId, string);
    }

    public String description(boolean bl, String string) {
        return this.tables.text(bl ? this.enhancedDescriptionTextId : this.baseDescriptionTextId, string);
    }
}

