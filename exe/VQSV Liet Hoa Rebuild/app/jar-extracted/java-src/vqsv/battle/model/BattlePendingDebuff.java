/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import vqsv.battle.model.BattleUnit;
import vqsv.battle.model.VqsvBattleEffectLogic;
import vqsv.battle.trait.PetTraitStatusAttemptBridge;
import vqsv.battle.trait.PetTraitStatusOutcome;

public final class BattlePendingDebuff {
    public final BattleUnit source;
    public final BattleUnit target;
    public final int effectId;
    public final int skillId;
    public final int preSkillRaw;
    public final int sourceSide;
    public final int sourceSlot;
    public final int sourceSpeciesId;
    public final Operation operation;
    public final int supplementalDamage;
    public final int delayedDamage;
    public final int projectedDuration;
    public final int projectedMagnitude;
    private final PetTraitStatusAttemptBridge traitStatusBridge;
    private final PetTraitStatusAttemptBridge.Attempt traitStatusAttempt;

    public BattlePendingDebuff(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3, int n4, int n5, int n6, Operation operation, int n7, int n8) {
        this(battleUnit, battleUnit2, n, n2, n3, n4, n5, n6, operation, n7, n8, -1, -1, null, null);
    }

    public BattlePendingDebuff(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3, int n4, int n5, int n6, Operation operation, int n7, int n8, int n9, int n10, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge, PetTraitStatusAttemptBridge.Attempt attempt) {
        this.source = battleUnit;
        this.target = battleUnit2;
        this.effectId = n;
        this.skillId = n2;
        this.preSkillRaw = n3;
        this.sourceSide = n4;
        this.sourceSlot = n5;
        this.sourceSpeciesId = n6;
        this.operation = operation == null ? Operation.APPLY_OR_REFRESH : operation;
        this.supplementalDamage = Math.max(0, n7);
        this.delayedDamage = Math.max(0, n8);
        this.projectedDuration = n9;
        this.projectedMagnitude = n10;
        this.traitStatusBridge = petTraitStatusAttemptBridge;
        this.traitStatusAttempt = attempt;
    }

    public void commit() {
        boolean bl = this.effectId == 10 && !this.target.hasSemanticStatus("paralysis");
        VqsvBattleEffectLogic.commitPendingDebuff(this);
        if (bl && this.appliesStatus() && this.source != null) {
            this.source.tryExtendNewRainbowCharmParalysis(this.target, true);
        }
        if (this.traitStatusBridge != null && this.appliesStatus()) {
            this.traitStatusBridge.after(this.traitStatusAttempt, PetTraitStatusOutcome.APPLIED);
        }
    }

    public boolean appliesStatus() {
        return this.operation == Operation.APPLY_OR_REFRESH;
    }

    public static enum Operation {
        APPLY_OR_REFRESH,
        DETONATE_AND_CLEAR;

    }
}

