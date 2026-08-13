/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import java.util.List;
import vqsv.battle.model.BattleUnit;
import vqsv.pet.PetState;
import vqsv.status.StatusLifecycle;

final class BattlePetStateAdapter {
    private BattlePetStateAdapter() {
    }

    static PetState caught(int n, BattleUnit battleUnit) {
        PetState petState = new PetState();
        petState.slot = n;
        BattlePetStateAdapter.persist(petState, battleUnit);
        return petState;
    }

    static void persist(PetState petState, BattleUnit battleUnit) {
        if (petState == null || battleUnit == null) {
            return;
        }
        petState.speciesId = battleUnit.speciesId;
        petState.level = battleUnit.level;
        petState.quality = battleUnit.baseStats[0];
        petState.nature = battleUnit.natureType;
        petState.physicalTraitId = battleUnit.physicalTraitId;
        Arrays.fill(petState.skillIds, -1);
        Arrays.fill(petState.skillCooldowns, 0);
        int n = Math.min(petState.skillIds.length, battleUnit.skillCount);
        for (int i = 0; i < n; ++i) {
            petState.skillIds[i] = battleUnit.skillIds[i];
            petState.skillCooldowns[i] = battleUnit.skillPp[i];
        }
        petState.statusState.copyFrom(battleUnit.statusState);
        petState.projectStatusStateToLegacy();
        petState.heldEquipmentId = battleUnit.baseStats[5];
        petState.battleSideFlag = battleUnit.currentStats[6];
        petState.currentHp = battleUnit.currentStats[1];
        petState.experience = battleUnit.exp;
        petState.visualSpriteId = battleUnit.visualSpriteId;
        ++petState.refreshCount;
    }

    static void finishBattle(PetState petState, BattleUnit battleUnit) {
        if (battleUnit != null) {
            battleUnit.clearBuffsAtBattleEnd();
        }
        BattlePetStateAdapter.persist(petState, battleUnit);
    }

    static void finishBattleStatuses(List<PetState> list) {
        if (list == null) {
            return;
        }
        for (PetState petState : list) {
            StatusLifecycle.onBattleEnd(petState.statusState);
            petState.projectStatusStateToLegacy();
        }
    }

    private static void copySlots(short[][] sArray, short[][] sArray2) {
        int n = Math.min(sArray.length, sArray2.length);
        for (int i = 0; i < n; ++i) {
            System.arraycopy(sArray[i], 0, sArray2[i], 0, Math.min(sArray[i].length, sArray2[i].length));
        }
    }
}

