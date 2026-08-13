/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleRenderUnit;
import vqsv.battle.model.BattleUnit;

public final class VqsvBattleRenderAdapter {
    private VqsvBattleRenderAdapter() {
    }

    public static BattleRenderUnit toRenderUnit(BattleUnit battleUnit, boolean bl) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(battleUnit.speciesId);
        String string = battleUnit.speciesId < 0 && bl ? "Neil" : (bl ? "Pet " + battleUnit.speciesId : "Enemy " + battleUnit.speciesId);
        String string2 = battleSpeciesRow == null ? string : battleSpeciesRow.name(string);
        int n = battleSpeciesRow == null ? -1 : battleSpeciesRow.element;
        int n2 = battleSpeciesRow == null ? 0 : battleSpeciesRow.relationClass;
        return new BattleRenderUnit(battleUnit.speciesId, battleUnit.level, battleUnit.baseStats[0], string2, Math.max(1, battleUnit.baseStats[1]), Math.max(1, battleUnit.currentStats[4]), n, battleUnit.visualSpriteId, n2);
    }
}

