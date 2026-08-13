/*
 * Decompiled with CFR 0.152.
 */
package vqsv.source;

import java.util.Arrays;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.UnifiedSkillLearnsetCatalog;
import vqsv.battle.data.UnifiedSkillProfile;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.trait.PetTraitPermanentStatResolver;
import vqsv.pet.PetQuality;
import vqsv.pet.PetState;
import vqsv.pet.data.PetTraitRoller;

public final class PetSourceAdapter {
    private PetSourceAdapter() {
    }

    public static PetState create(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        return PetSourceAdapter.createWithPhysicalTrait(n, n2, n3, n4, n5, PetTraitRoller.instance().rollNew(), n6, n7);
    }

    public static PetState createWithPhysicalTrait(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8) {
        PetState petState = new PetState();
        petState.slot = n;
        petState.speciesId = n2;
        petState.level = n3;
        petState.quality = PetSourceAdapter.resolveQuality(n2, n4);
        petState.nature = n5;
        petState.physicalTraitId = PetTraitRoller.instance().requireValid(n6);
        petState.skillIds[0] = n7;
        petState.skillIds[1] = n8;
        if (UnifiedSkillProfile.unifiedEnabled()) {
            Arrays.fill(petState.skillIds, -1);
            int[] nArray = UnifiedSkillLearnsetCatalog.instance().initialSkillIds(UnifiedSkillLearnsetCatalog.petKey(n2), n3);
            System.arraycopy(nArray, 0, petState.skillIds, 0, Math.min(nArray.length, petState.skillIds.length));
        }
        PetSourceAdapter.refresh(petState);
        return petState;
    }

    public static void refresh(PetState petState) {
        for (int i = 0; i < petState.skillIds.length; ++i) {
            if (petState.skillIds[i] == -1) continue;
            petState.skillCooldowns[i] = PetSourceAdapter.sourceSkillCooldown(petState.skillIds[i]);
        }
        petState.heldEquipmentId = -1;
        petState.battleSideFlag = -1;
        petState.currentHp = PetSourceAdapter.maxHp(petState);
        petState.experience = 0;
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
        petState.visualSpriteId = battleSpeciesRow == null ? -1 : battleSpeciesRow.spriteId;
        ++petState.refreshCount;
    }

    public static void lossResetOneHpOnePp(PetState petState) {
        petState.currentHp = 1;
        for (int i = 0; i < petState.skillIds.length; ++i) {
            if (petState.skillIds[i] == -1) continue;
            petState.skillCooldowns[i] = 1;
        }
        PetSourceAdapter.clearBattleFlags(petState);
        ++petState.refreshCount;
    }

    public static void reviveFull(PetState petState) {
        petState.currentHp = PetSourceAdapter.maxHp(petState);
        for (int i = 0; i < petState.skillIds.length; ++i) {
            if (petState.skillIds[i] == -1) continue;
            petState.skillCooldowns[i] = PetSourceAdapter.sourceSkillCooldown(petState.skillIds[i]);
        }
        PetSourceAdapter.clearBattleFlags(petState);
        ++petState.refreshCount;
    }

    public static int ensureCurrentHp(PetState petState) {
        if (petState.currentHp < 0) {
            petState.currentHp = PetSourceAdapter.maxHp(petState);
        }
        return petState.currentHp;
    }

    public static int maxHp(PetState petState) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
        if (battleSpeciesRow == null || !battleSpeciesRow.validForBattle()) {
            return PetTraitPermanentStatResolver.projectMaxHp(petState.physicalTraitId, Math.max(1, 80 + Math.max(1, petState.level) * 4));
        }
        return PetTraitPermanentStatResolver.projectMaxHp(petState.physicalTraitId, Math.max(1, battleSpeciesRow.statHp(Math.max(1, petState.level), petState.quality)));
    }

    public static int resolveQuality(int n, int n2) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        return battleSpeciesRow == null ? PetQuality.resolve(n2, 3) : battleSpeciesRow.resolveQuality(n2);
    }

    private static int sourceSkillCooldown(int n) {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
        return battleSkillRow == null ? 0 : battleSkillRow.ppMax;
    }

    private static void clearBattleFlags(PetState petState) {
        petState.sourceActive = false;
        petState.sourceTurnUsed = false;
        petState.sourceF = 0;
    }
}

