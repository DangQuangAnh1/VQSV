/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import vqsv.battle.model.BattleUnit;
import vqsv.battle.trait.PetTraitBattleProjection;
import vqsv.battle.trait.PetTraitEventContexts;
import vqsv.battle.trait.PetTraitStatusOutcome;

public final class PetTraitStatusAttemptBridge {
    private final PetTraitBattleProjection projection;
    private final BattleUnit attacker;
    private final int attackerSlot;
    private final BattleUnit receiver;
    private final int receiverSlot;
    private final int roundIndex;
    private final int actionIndex;

    public PetTraitStatusAttemptBridge(PetTraitBattleProjection petTraitBattleProjection, BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3, int n4) {
        if (petTraitBattleProjection == null || battleUnit == null || battleUnit2 == null) {
            throw new IllegalArgumentException("Pet trait status bridge requires projection, attacker and receiver.");
        }
        this.projection = petTraitBattleProjection;
        this.attacker = battleUnit;
        this.attackerSlot = n;
        this.receiver = battleUnit2;
        this.receiverSlot = n2;
        this.roundIndex = n3;
        this.actionIndex = n4;
    }

    public Attempt project(String string, int n, int n2, int n3) {
        int n4 = this.receiver.projectIncomingStatusChanceForHeldItem(n);
        PetTraitEventContexts.StatusAttemptContext statusAttemptContext = this.projection.projectStatusAttempt(this.attacker, this.attackerSlot, this.receiver, this.receiverSlot, this.roundIndex, this.actionIndex, string, n4, 0, n2, n3);
        return new Attempt(statusAttemptContext.statusKey, PetTraitStatusAttemptBridge.clamp(statusAttemptContext.chancePercent), PetTraitStatusAttemptBridge.clamp(statusAttemptContext.resistancePercent), Math.max(0, statusAttemptContext.durationTurns), Math.max(0, statusAttemptContext.magnitudePercent));
    }

    public void after(Attempt attempt, PetTraitStatusOutcome petTraitStatusOutcome) {
        if (attempt == null) {
            return;
        }
        this.projection.afterStatusAttempt(this.attacker, this.attackerSlot, this.receiver, this.receiverSlot, this.roundIndex, this.actionIndex, attempt.statusKey, attempt.chancePercent, attempt.resistancePercent, attempt.durationTurns, attempt.magnitudePercent, petTraitStatusOutcome);
    }

    private static int clamp(int n) {
        return Math.max(0, Math.min(100, n));
    }

    public static final class Attempt {
        public final String statusKey;
        public final int chancePercent;
        public final int resistancePercent;
        public final int durationTurns;
        public final int magnitudePercent;

        private Attempt(String string, int n, int n2, int n3, int n4) {
            this.statusKey = string;
            this.chancePercent = n;
            this.resistancePercent = n2;
            this.durationTurns = n3;
            this.magnitudePercent = n4;
        }

        public int effectiveChancePercent() {
            return PetTraitStatusAttemptBridge.clamp(this.chancePercent - this.resistancePercent);
        }

        public boolean passes(int n) {
            return n >= 0 && n < this.effectiveChancePercent();
        }

        public PetTraitStatusOutcome failedOutcome(int n) {
            return n >= this.effectiveChancePercent() && n < this.chancePercent && this.resistancePercent > 0 ? PetTraitStatusOutcome.RESISTED : PetTraitStatusOutcome.FAILED_OTHER;
        }
    }
}

