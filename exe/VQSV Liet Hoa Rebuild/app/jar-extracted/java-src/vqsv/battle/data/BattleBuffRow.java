/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import vqsv.battle.data.BattleEffectRow;
import vqsv.battle.data.VqsvBattleTables;

public final class BattleBuffRow
implements BattleEffectRow {
    public final int id;
    public final int nameTextId;
    public final int descriptionTextId;
    public final int duration;
    public final int paramA;
    public final int paramB;
    private final VqsvBattleTables tables;

    BattleBuffRow(VqsvBattleTables vqsvBattleTables, int n, short[] sArray) {
        this.tables = vqsvBattleTables;
        this.id = n;
        this.nameTextId = VqsvBattleTables.get(sArray, 0, -1);
        this.descriptionTextId = VqsvBattleTables.get(sArray, 1, -1);
        this.duration = VqsvBattleTables.get(sArray, 2, 0);
        this.paramA = VqsvBattleTables.get(sArray, 3, 0);
        this.paramB = VqsvBattleTables.get(sArray, 4, 0);
    }

    @Override
    public String name(String string) {
        return this.tables.text(this.nameTextId, string);
    }

    @Override
    public int bank() {
        return 0;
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
        return this.paramA;
    }

    @Override
    public int paramB() {
        return this.paramB;
    }
}

