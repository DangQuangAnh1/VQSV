/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.ArrayList;
import vqsv.battle.data.BadgeRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleBadgeProfile;
import vqsv.battle.model.BattlePetSnapshot;
import vqsv.battle.model.BattleUnit;
import vqsv.pet.PetState;
import vqsv.progression.BadgeProgression;
import vqsv.status.StatusInstance;

public final class PetBattleAdapter {
    private PetBattleAdapter() {
    }

    public static BattlePetSnapshot snapshot(PetState petState) {
        if (petState == null) {
            throw new IllegalArgumentException("Pet cannot be null");
        }
        short s = (short)petState.heldEquipmentId;
        short s2 = (short)petState.quality;
        byte by = (byte)petState.nature;
        if (petState.sourceSpecialUseId == 7 || petState.sourceSpecialUseId == 8 || petState.sourceSpecialUseId == 9) {
            by = (byte)petState.sourceSpecialUseId;
        }
        petState.ensureStatusStateFromLegacy();
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>();
        arrayList.addAll(petState.statusState.snapshot(0));
        arrayList.addAll(petState.statusState.snapshot(1));
        return new BattlePetSnapshot(petState.speciesId, Math.max(1, petState.level), s, s2, by, petState.physicalTraitId, petState.currentHp, petState.experience, petState.heldEquipmentId, petState.skillIds, petState.skillCooldowns, petState.sourceBuffSlots, petState.sourceDebuffSlots, arrayList);
    }

    public static BattleUnit toBattleUnit(PetState petState, byte by) {
        return BattleUnit.fromPet(PetBattleAdapter.snapshot(petState), by);
    }

    public static BattleUnit toBattleUnit(PetState petState, byte by, BadgeProgression badgeProgression) {
        BattleUnit battleUnit = BattleUnit.fromPet(PetBattleAdapter.snapshot(petState), by);
        if (by == 0 && badgeProgression != null) {
            battleUnit.applySourceBadgeProfile(PetBattleAdapter.battleBadgeProfile(badgeProgression), petState.currentHp);
        }
        return battleUnit;
    }

    public static BattleBadgeProfile battleBadgeProfile(BadgeProgression badgeProgression) {
        if (badgeProgression == null) {
            return BattleBadgeProfile.NONE;
        }
        BadgeRow badgeRow = PetBattleAdapter.badge(1);
        BadgeRow badgeRow2 = PetBattleAdapter.badge(2);
        BadgeRow badgeRow3 = PetBattleAdapter.badge(4);
        BadgeRow badgeRow4 = PetBattleAdapter.badge(5);
        BadgeRow badgeRow5 = PetBattleAdapter.badge(6);
        return new BattleBadgeProfile(PetBattleAdapter.verifiedEnhancedParamB(badgeProgression, 1, badgeRow), PetBattleAdapter.verifiedEnhancedParamB(badgeProgression, 2, badgeRow2), PetBattleAdapter.verifiedAchievedParamA(badgeProgression, 4, badgeRow3), PetBattleAdapter.verifiedEnhancedParamB(badgeProgression, 4, badgeRow3), PetBattleAdapter.verifiedEnhancedParamA(badgeProgression, 5, badgeRow4), PetBattleAdapter.verifiedEnhancedParamB(badgeProgression, 5, badgeRow4), PetBattleAdapter.verifiedAchievedParamA(badgeProgression, 6, badgeRow5), badgeProgression.achieved(6) && badgeProgression.enhanced(6));
    }

    private static BadgeRow badge(int n) {
        return VqsvBattleTables.instance().badge(n);
    }

    private static int verifiedAchievedParamA(BadgeProgression badgeProgression, int n, BadgeRow badgeRow) {
        return badgeProgression.achieved(n) && badgeRow != null ? Math.max(0, badgeRow.effectParamA) : 0;
    }

    private static int verifiedEnhancedParamA(BadgeProgression badgeProgression, int n, BadgeRow badgeRow) {
        return badgeProgression.achieved(n) && badgeProgression.enhanced(n) && badgeRow != null ? Math.max(0, badgeRow.effectParamA) : 0;
    }

    private static int verifiedEnhancedParamB(BadgeProgression badgeProgression, int n, BadgeRow badgeRow) {
        return badgeProgression.achieved(n) && badgeProgression.enhanced(n) && badgeRow != null ? Math.max(0, badgeRow.effectParamB) : 0;
    }
}

