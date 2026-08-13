/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.trait.PetTraitBattleFormation;
import vqsv.battle.trait.PetTraitBattleParticipant;
import vqsv.battle.trait.PetTraitCanonicalStatus;
import vqsv.battle.trait.PetTraitDamageKind;
import vqsv.battle.trait.PetTraitEventContexts;
import vqsv.battle.trait.PetTraitEventPhase;
import vqsv.battle.trait.PetTraitLifecycleDispatcher;
import vqsv.battle.trait.PetTraitMechanicsProfile;
import vqsv.battle.trait.PetTraitRuntimeSelector;
import vqsv.battle.trait.PetTraitStatusOutcome;

public final class PetTraitBattleProjection {
    private final PetTraitBattleFormation formation;
    private final PetTraitLifecycleDispatcher dispatcher;
    private final Map<Integer, BattleUnit> activeUnitsBySlot = new HashMap<Integer, BattleUnit>();

    private PetTraitBattleProjection(PetTraitBattleFormation petTraitBattleFormation, PetTraitMechanicsProfile petTraitMechanicsProfile) {
        if (petTraitBattleFormation == null) {
            throw new IllegalArgumentException("Pet trait projection requires a battle formation.");
        }
        this.formation = petTraitBattleFormation;
        this.dispatcher = new PetTraitLifecycleDispatcher(petTraitMechanicsProfile);
    }

    public static PetTraitBattleProjection production(PetTraitBattleFormation petTraitBattleFormation) {
        return new PetTraitBattleProjection(petTraitBattleFormation, PetTraitRuntimeSelector.productionDefault());
    }

    public static PetTraitBattleProjection verification(PetTraitBattleFormation petTraitBattleFormation, PetTraitMechanicsProfile petTraitMechanicsProfile) {
        return new PetTraitBattleProjection(petTraitBattleFormation, petTraitMechanicsProfile);
    }

    public PetTraitMechanicsProfile profile() {
        return this.dispatcher.profile();
    }

    public void onBattleEnter(BattleUnit battleUnit, int n, int n2, int n3) {
        this.activeUnitsBySlot.put(n, battleUnit);
        PetTraitBattleParticipant petTraitBattleParticipant = this.participant(battleUnit, n);
        this.dispatcher.onBattleEnter(new PetTraitEventContexts.BattleEnterContext(this.formation, n2, n3, petTraitBattleParticipant));
        this.applyPermanentStatsOnce(battleUnit, n, n2, n3);
        this.dispatcher.refreshDynamicStats(petTraitBattleParticipant, n2);
    }

    public PetTraitEventContexts.PermanentStatContext projectPermanentStats(BattleUnit battleUnit, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        return this.dispatcher.modifyPermanentStats(new PetTraitEventContexts.PermanentStatContext(this.formation, n2, n3, this.participant(battleUnit, n), n4, n5, n6, n7));
    }

    public PetTraitEventContexts.AccuracyEvasionContext projectAccuracyAndEvasion(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, int n6) {
        return this.dispatcher.modifyAccuracyAndEvasion(new PetTraitEventContexts.AccuracyEvasionContext(this.formation, n3, n4, this.participant(battleUnit, n), this.participant(battleUnit2, n2), n5, n6));
    }

    public PetTraitEventContexts.AccuracyEvasionContext projectAccuracyAndEvasion(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, int n6, int n7) {
        return this.dispatcher.modifyAccuracyAndEvasion(new PetTraitEventContexts.AccuracyEvasionContext(this.formation, n3, n4, this.participant(battleUnit, n), this.participant(battleUnit2, n2), n5, n6, n7));
    }

    public int projectTargetDefenseIgnorePercent(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4) {
        return this.dispatcher.modifyTargetDefense((PetTraitEventContexts.TargetDefenseContext)new PetTraitEventContexts.TargetDefenseContext((PetTraitBattleFormation)this.formation, (int)n3, (int)n4, (PetTraitBattleParticipant)this.participant((BattleUnit)battleUnit, (int)n), (PetTraitBattleParticipant)this.participant((BattleUnit)battleUnit2, (int)n2), (int)0)).defenseIgnorePercent;
    }

    public int projectMissChance(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, boolean bl) {
        return this.projectMissChance(battleUnit, n, battleUnit2, n2, n3, n4, n5, bl, 0);
    }

    public int projectMissChance(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, boolean bl, int n6) {
        if (bl) {
            return 0;
        }
        int n7 = PetTraitBattleProjection.clampPercent(n5);
        PetTraitEventContexts.AccuracyEvasionContext accuracyEvasionContext = this.projectAccuracyAndEvasion(battleUnit, n, battleUnit2, n2, n3, n4, 100 - n7, 0, n6);
        return PetTraitBattleProjection.clampPercent(100 - accuracyEvasionContext.accuracyPercent + accuracyEvasionContext.evasionPercent);
    }

    public PetTraitEventContexts.StatusAttemptContext projectStatusAttempt(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, String string, int n5, int n6, int n7, PetTraitEventPhase petTraitEventPhase) {
        return this.dispatcher.modifyStatusChanceAndResistance(new PetTraitEventContexts.StatusAttemptContext(this.formation, n3, n4, this.participant(battleUnit, n), this.participant(battleUnit2, n2), PetTraitCanonicalStatus.normalizeStableKey(string), n5, n6, n7, petTraitEventPhase));
    }

    public PetTraitEventContexts.StatusAttemptContext projectStatusAttempt(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, String string, int n5, int n6, int n7, int n8) {
        return this.dispatcher.modifyStatusChanceAndResistance(new PetTraitEventContexts.StatusAttemptContext(this.formation, n3, n4, this.participant(battleUnit, n), this.participant(battleUnit2, n2), PetTraitCanonicalStatus.normalizeStableKey(string), n5, n6, n7, n8, PetTraitStatusOutcome.PENDING, PetTraitEventPhase.PRE_COMMIT));
    }

    public void afterStatusAttempt(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, String string, int n5, int n6, int n7, int n8, PetTraitStatusOutcome petTraitStatusOutcome) {
        this.dispatcher.afterStatusAttempt(new PetTraitEventContexts.StatusAttemptContext(this.formation, n3, n4, this.participant(battleUnit, n), this.participant(battleUnit2, n2), PetTraitCanonicalStatus.normalizeStableKey(string), n5, n6, n7, n8, petTraitStatusOutcome, PetTraitEventPhase.POST_COMMIT));
        this.dispatcher.refreshDynamicStats(this.participant(battleUnit2, n2), n3);
    }

    public int beforeDirectDamage(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, int n6) {
        return this.beforeDamage(battleUnit, n, battleUnit2, n2, n3, n4, n5, n6, PetTraitDamageKind.DIRECT);
    }

    public int beforeDamage(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, int n6, PetTraitDamageKind petTraitDamageKind) {
        PetTraitEventContexts.DirectDamageContext directDamageContext = new PetTraitEventContexts.DirectDamageContext(this.formation, n3, n4, battleUnit == null ? null : this.participant(battleUnit, n), this.participant(battleUnit2, n2), n5, n6, petTraitDamageKind, PetTraitEventPhase.PRE_COMMIT);
        if (petTraitDamageKind.isDirectDamage()) {
            directDamageContext = this.dispatcher.modifyOutgoingDirectDamage(directDamageContext);
            directDamageContext = this.dispatcher.modifyIncomingDirectDamage(directDamageContext);
        }
        directDamageContext = this.dispatcher.modifyIncomingDamage(directDamageContext);
        return directDamageContext.damage;
    }

    public void afterDirectDamage(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, int n6) {
        this.afterDirectDamageAndReflect(battleUnit, n, battleUnit2, n2, n3, n4, n5, n6);
    }

    public int afterDirectDamageAndReflect(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, int n6) {
        int n7 = this.dispatcher.afterDirectDamage(new PetTraitEventContexts.DirectDamageContext(this.formation, n3, n4, this.participant(battleUnit, n), this.participant(battleUnit2, n2), n5, n6, true, PetTraitEventPhase.POST_COMMIT));
        int n8 = 0;
        if (n7 > 0 && battleUnit.alive()) {
            int n9 = this.beforeDamage(battleUnit2, n2, battleUnit, n, n3, n4, n5, n7, PetTraitDamageKind.REFLECT);
            int n10 = battleUnit.hp();
            battleUnit.damage(n9);
            n8 = Math.max(0, n10 - battleUnit.hp());
            if (n8 > 0) {
                this.dispatcher.afterDamage(new PetTraitEventContexts.DamageCommittedContext(this.formation, n3, n4, this.participant(battleUnit2, n2), this.participant(battleUnit, n), n10, battleUnit.hp(), PetTraitDamageKind.REFLECT));
            }
        }
        this.dispatcher.refreshDynamicStats(this.participant(battleUnit2, n2), n3);
        this.dispatcher.refreshDynamicStats(this.participant(battleUnit, n), n3);
        return n8;
    }

    public void afterDamage(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, PetTraitDamageKind petTraitDamageKind) {
        this.dispatcher.afterDamage(new PetTraitEventContexts.DamageCommittedContext(this.formation, n3, n4, battleUnit == null ? null : this.participant(battleUnit, n), this.participant(battleUnit2, n2), n5, battleUnit2.hp(), petTraitDamageKind));
        this.dispatcher.refreshDynamicStats(this.participant(battleUnit2, n2), n3);
    }

    public PetTraitEventContexts.ExperienceContext projectExperience(BattleUnit battleUnit, int n, int n2, int n3) {
        return this.dispatcher.modifyExperience(new PetTraitEventContexts.ExperienceContext(this.formation, n2, n3, this.participant(battleUnit, n), 100, true));
    }

    public void afterHealing(BattleUnit battleUnit, int n, int n2) {
        this.dispatcher.refreshDynamicStats(this.participant(battleUnit, n), n2);
    }

    public int projectReceivedHealing(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5) {
        PetTraitBattleParticipant petTraitBattleParticipant = battleUnit == null ? null : this.participant(battleUnit, n);
        return this.dispatcher.modifyReceivedHealing((PetTraitEventContexts.ReceivedHealingContext)new PetTraitEventContexts.ReceivedHealingContext((PetTraitBattleFormation)this.formation, (int)n3, (int)n4, (PetTraitBattleParticipant)petTraitBattleParticipant, (PetTraitBattleParticipant)this.participant((BattleUnit)battleUnit2, (int)n2), (int)n5)).amount;
    }

    public int afterSkillAction(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4, int n5, boolean bl, boolean bl2, boolean bl3, int n6) {
        PetTraitEventContexts.SkillActionContext skillActionContext = new PetTraitEventContexts.SkillActionContext(this.formation, n3, n4, this.participant(battleUnit, n), battleUnit2 == null ? null : this.participant(battleUnit2, n2), n5, bl, bl2, bl3, n6);
        int n7 = this.dispatcher.afterSkillAction(skillActionContext);
        for (Map.Entry<Integer, BattleUnit> entry : this.activeUnitsBySlot.entrySet()) {
            BattleUnit battleUnit3 = entry.getValue();
            if (battleUnit3 == null || !battleUnit3.alive() || battleUnit3 == battleUnit) continue;
            this.dispatcher.afterOpponentSkillAction(skillActionContext, this.participant(battleUnit3, entry.getKey()));
        }
        int n8 = 0;
        if (n7 > 0 && battleUnit.alive()) {
            int n9 = this.dispatcher.projectPassiveHealing(this.formation, this.participant(battleUnit, n), n3, n4, n7);
            int n10 = battleUnit.hp();
            battleUnit.heal(n9);
            n8 = Math.max(0, battleUnit.hp() - n10);
        }
        this.dispatcher.refreshDynamicStats(this.participant(battleUnit, n), n3);
        return n8;
    }

    public void onRoundEnd(BattleUnit battleUnit, int n, int n2, int n3) {
        if (battleUnit == null) {
            return;
        }
        this.dispatcher.onRoundEnd(new PetTraitEventContexts.RoundEndContext(this.formation, n2, n3, this.participant(battleUnit, n)));
    }

    public void onSwitch(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3, boolean bl) {
        PetTraitBattleParticipant petTraitBattleParticipant = battleUnit == null ? null : this.participant(battleUnit, n);
        PetTraitBattleParticipant petTraitBattleParticipant2 = battleUnit2 == null ? null : this.participant(battleUnit2, n);
        PetTraitEventContexts.SwitchContext switchContext = new PetTraitEventContexts.SwitchContext(this.formation, n2, n3, petTraitBattleParticipant, petTraitBattleParticipant2, bl);
        this.dispatcher.onSwitchOut(switchContext);
        this.dispatcher.onSwitchIn(switchContext);
        if (battleUnit2 != null) {
            this.activeUnitsBySlot.put(n, battleUnit2);
            this.applyPermanentStatsOnce(battleUnit2, n, n2, n3);
            this.dispatcher.refreshDynamicStats(petTraitBattleParticipant2, n2);
        } else {
            this.activeUnitsBySlot.remove(n);
        }
    }

    public List<String> probeTrace() {
        return this.dispatcher.probeTrace();
    }

    private PetTraitBattleParticipant participant(BattleUnit battleUnit, int n) {
        return new PetTraitBattleParticipant(battleUnit, n, this.ownerSideForSlot(n));
    }

    private int ownerSideForSlot(int n) {
        if (this.formation == PetTraitBattleFormation.ONE_V_ONE) {
            return n == 0 ? 1 : 0;
        }
        return n < 2 ? 1 : 0;
    }

    private void applyPermanentStatsOnce(BattleUnit battleUnit, int n, int n2, int n3) {
        if (!this.dispatcher.profile().verificationEnabled() || battleUnit.traitBattleState.permanentStatsApplied()) {
            return;
        }
        int n4 = Math.max(1, battleUnit.maxHp());
        int n5 = Math.max(0, battleUnit.hp());
        PetTraitEventContexts.PermanentStatContext permanentStatContext = this.projectPermanentStats(battleUnit, n, n2, n3, n4, battleUnit.baseStats[2], battleUnit.baseStats[3], battleUnit.baseStats[4]);
        battleUnit.baseStats[1] = BattleUnit.toShort(permanentStatContext.maxHp);
        battleUnit.baseStats[2] = BattleUnit.toShort(permanentStatContext.strength);
        battleUnit.baseStats[3] = BattleUnit.toShort(permanentStatContext.defense);
        battleUnit.baseStats[4] = BattleUnit.toShort(permanentStatContext.agility);
        battleUnit.restoreSourceStatusState();
        battleUnit.setHp(PetTraitBattleProjection.projectHpRatio(n5, n4, battleUnit.maxHp()));
        battleUnit.traitBattleState.markPermanentStatsApplied();
    }

    private static int projectHpRatio(int n, int n2, int n3) {
        if (n <= 0) {
            return 0;
        }
        long l = (long)n * (long)n3;
        long l2 = (l + (long)n2 / 2L) / (long)n2;
        return (int)Math.max(1L, Math.min((long)n3, l2));
    }

    private static int clampPercent(int n) {
        return Math.max(0, Math.min(100, n));
    }
}

