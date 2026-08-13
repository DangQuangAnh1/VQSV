/*
 * Decompiled with CFR 0.152.
 */
package vqsv.charm;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import vqsv.battle.model.BattleUnit;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.charm.RainbowCharmState;
import vqsv.pet.data.PetTaxonomyCatalog;
import vqsv.pet.data.PetTaxonomyEntry;
import vqsv.status.RainbowStatusCatalog;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;

public final class RainbowCharmBattleState {
    private final Active survival;
    private final Active tactical;
    private final Active exploration;
    private boolean emergencyHealUsed;
    private boolean reviveUsed;
    private int captureFailureBonusPoints;
    private final Set<BattleUnit> entryApplied = Collections.newSetFromMap(new IdentityHashMap());

    public RainbowCharmBattleState(RainbowCharmState rainbowCharmState) {
        this.survival = RainbowCharmBattleState.active(rainbowCharmState, RainbowCharmCatalog.Slot.SURVIVAL);
        this.tactical = RainbowCharmBattleState.active(rainbowCharmState, RainbowCharmCatalog.Slot.TACTICAL);
        this.exploration = RainbowCharmBattleState.active(rainbowCharmState, RainbowCharmCatalog.Slot.EXPLORATION);
    }

    public int activeId(RainbowCharmCatalog.Slot slot) {
        Active active = slot == RainbowCharmCatalog.Slot.SURVIVAL ? this.survival : (slot == RainbowCharmCatalog.Slot.TACTICAL ? this.tactical : this.exploration);
        return active == null ? -1 : active.definition.runtimeId;
    }

    public int activeTier(RainbowCharmCatalog.Slot slot) {
        Active active = slot == RainbowCharmCatalog.Slot.SURVIVAL ? this.survival : (slot == RainbowCharmCatalog.Slot.TACTICAL ? this.tactical : this.exploration);
        return active == null ? 0 : active.tier;
    }

    public boolean hasMechanic(RainbowCharmCatalog.Mechanic mechanic) {
        return this.mechanic(mechanic) != null;
    }

    public boolean guaranteesWildEscape(int n) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.ESCAPE_RETRY);
        return active != null && RainbowCharmBattleState.passes(n, active.value());
    }

    public int recordCaptureFailureBonus() {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.PREVENT_CAPTURE_FLEE);
        if (active == null) {
            return 0;
        }
        int n = this.captureFailureBonusPoints;
        this.captureFailureBonusPoints = Math.min(100, this.captureFailureBonusPoints + active.value());
        return this.captureFailureBonusPoints - n;
    }

    public int captureFailureBonusPoints() {
        return this.captureFailureBonusPoints;
    }

    public int applyEntryDefense(BattleUnit battleUnit) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.METAL_DEFENSE);
        if (battleUnit == null) {
            return 0;
        }
        short s = battleUnit.currentStats[3];
        battleUnit.setRainbowCharmDefenseBonus(active != null && RainbowCharmBattleState.matches(active, battleUnit) ? active.value() : 0);
        battleUnit.restoreStatsForCheck();
        return battleUnit.currentStats[3] - s;
    }

    public void applyUnitModifiers(BattleUnit battleUnit) {
        if (battleUnit == null || !this.entryApplied.add(battleUnit)) {
            return;
        }
        this.applyEntryDefense(battleUnit);
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.CORROSION_POWER);
        battleUnit.setRainbowCharmCorrosionBonus(active != null && RainbowCharmBattleState.matches(active, battleUnit) ? active.value() : 0);
        Active active2 = this.mechanic(RainbowCharmCatalog.Mechanic.PARALYSIS_DURATION);
        boolean bl = active2 != null && RainbowCharmBattleState.matches(active2, battleUnit);
        battleUnit.setRainbowCharmParalysisExtension(bl ? active2.value() : 0, bl ? (active2.tier >= 3 ? 2 : 1) : 0);
    }

    public int tryEmergencyHeal(BattleUnit battleUnit) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.EMERGENCY_HEAL);
        if (active == null || this.emergencyHealUsed || battleUnit == null || !battleUnit.alive() || battleUnit.hp() * 100 >= battleUnit.maxHp() * 50) {
            return 0;
        }
        this.emergencyHealUsed = true;
        int n = battleUnit.hp();
        battleUnit.heal(Math.max(1, battleUnit.maxHp() * active.value() / 100));
        return battleUnit.hp() - n;
    }

    public int tryRevive(BattleUnit battleUnit, int n) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.BATTLE_REVIVE);
        if (active == null || this.reviveUsed || battleUnit == null || battleUnit.alive() || !RainbowCharmBattleState.passes(n, active.value())) {
            return 0;
        }
        this.reviveUsed = true;
        int n2 = (new int[]{0, 20, 25, 30, 40, 50})[active.tier];
        int n3 = Math.max(1, battleUnit.maxHp() * n2 / 100);
        battleUnit.reviveTo(n3);
        return n3;
    }

    public boolean tryEvade(BattleUnit battleUnit, boolean bl, int n) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.EVASION);
        return active != null && battleUnit != null && battleUnit.ownerSide == 0 && !bl && RainbowCharmBattleState.passes(n, active.value());
    }

    public boolean trySeal(BattleUnit battleUnit, int n) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.SKILL_SEAL);
        if (active == null || battleUnit == null || !RainbowCharmBattleState.passes(n, active.value())) {
            return false;
        }
        StatusDefinition statusDefinition = RainbowStatusCatalog.instance().bySource(6);
        battleUnit.statusState.put(new StatusInstance(statusDefinition, 2, 0, 3, 0, 1, 0, -1, -1, 0));
        battleUnit.setRainbowCharmSealedSkillSlots(3);
        battleUnit.restoreSourceStatusState();
        return true;
    }

    public int corrosionDamageBonus(BattleUnit battleUnit) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.CORROSION_POWER);
        return active != null && RainbowCharmBattleState.matches(active, battleUnit) ? active.value() : 0;
    }

    public boolean tryExtendParalysis(BattleUnit battleUnit, BattleUnit battleUnit2, boolean bl, int n) {
        Active active = this.mechanic(RainbowCharmCatalog.Mechanic.PARALYSIS_DURATION);
        if (!(active != null && RainbowCharmBattleState.matches(active, battleUnit) && battleUnit2 != null && bl && RainbowCharmBattleState.passes(n, active.value()))) {
            return false;
        }
        StatusInstance statusInstance = battleUnit2.statusState.get(1, 10);
        if (statusInstance == null) {
            return false;
        }
        StatusInstance statusInstance2 = statusInstance.copy();
        statusInstance2.remainingTurns = statusInstance2.remainingTurns + (active.tier >= 3 ? 2 : 1);
        battleUnit2.statusState.put(statusInstance2);
        battleUnit2.restoreSourceStatusState();
        return true;
    }

    public boolean afterSkillPp(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3) {
        Active active;
        boolean bl = false;
        Active active2 = this.mechanic(RainbowCharmCatalog.Mechanic.ENEMY_PP_DRAIN);
        if (active2 != null && RainbowCharmBattleState.matches(active2, battleUnit) && battleUnit2 != null && RainbowCharmBattleState.passes(n2, active2.value())) {
            bl |= battleUnit2.drainSelectedSkillPp(1);
        }
        if ((active = this.mechanic(RainbowCharmCatalog.Mechanic.SELF_PP_REFUND)) != null && RainbowCharmBattleState.matches(active, battleUnit) && battleUnit != null && RainbowCharmBattleState.passes(n3, active.value())) {
            int n4 = battleUnit.skillPpForId(n);
            battleUnit.restoreSkillPpForId(n, 1);
            bl |= battleUnit.skillPpForId(n) > n4;
        }
        return bl;
    }

    private Active mechanic(RainbowCharmCatalog.Mechanic mechanic) {
        if (this.survival != null && this.survival.definition.mechanic == mechanic) {
            return this.survival;
        }
        if (this.tactical != null && this.tactical.definition.mechanic == mechanic) {
            return this.tactical;
        }
        return this.exploration != null && this.exploration.definition.mechanic == mechanic ? this.exploration : null;
    }

    private static Active active(RainbowCharmState rainbowCharmState, RainbowCharmCatalog.Slot slot) {
        if (rainbowCharmState == null) {
            return null;
        }
        int n = rainbowCharmState.activeId(slot);
        RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(n);
        int n2 = rainbowCharmState.tier(n);
        return definition == null || definition.slot != slot || n2 <= 0 ? null : new Active(definition, n2);
    }

    private static boolean matches(Active active, BattleUnit battleUnit) {
        if (active == null || battleUnit == null || battleUnit.ownerSide != 0) {
            return false;
        }
        if (active.definition.species == null) {
            return true;
        }
        PetTaxonomyEntry petTaxonomyEntry = PetTaxonomyCatalog.instance().byRuntimeSpeciesId(battleUnit.speciesId);
        return petTaxonomyEntry != null && petTaxonomyEntry.species == active.definition.species;
    }

    private static boolean passes(int n, int n2) {
        return n >= 0 && n < Math.max(0, Math.min(100, n2));
    }

    private static final class Active {
        final RainbowCharmCatalog.Definition definition;
        final int tier;

        Active(RainbowCharmCatalog.Definition definition, int n) {
            this.definition = definition;
            this.tier = RainbowCharmCatalog.clampTier(n);
        }

        int value() {
            return this.definition.valueAtTier(this.tier);
        }
    }
}

