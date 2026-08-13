/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import vqsv.battle.data.BattleEffectRow;
import vqsv.battle.data.VqsvBattleTables;

public final class BattleDebuffRow
implements BattleEffectRow {
    public final int id;
    public final int nameTextId;
    public final int descriptionTextId;
    public final int duration;
    private final VqsvBattleTables tables;

    BattleDebuffRow(VqsvBattleTables vqsvBattleTables, int n, short[] sArray) {
        this.tables = vqsvBattleTables;
        this.id = n;
        this.nameTextId = VqsvBattleTables.get(sArray, 0, -1);
        this.descriptionTextId = VqsvBattleTables.get(sArray, 1, -1);
        this.duration = VqsvBattleTables.get(sArray, 2, 0);
    }

    @Override
    public String name(String string) {
        return this.tables.text(this.nameTextId, string);
    }

    @Override
    public int bank() {
        return 1;
    }

    @Override
    public int id() {
        return this.id;
    }

    @Override
    public int nameTextId() {
        return this.nameTextId;
    }

    @Override
    public int descriptionTextId() {
        return this.descriptionTextId;
    }

    @Override
    public int duration() {
        return this.duration;
    }

    @Override
    public int paramA() {
        return 0;
    }

    @Override
    public int paramB() {
        return 0;
    }
}

