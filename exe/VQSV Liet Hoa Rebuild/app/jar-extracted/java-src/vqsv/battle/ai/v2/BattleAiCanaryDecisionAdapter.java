/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.Objects;
import vqsv.battle.ai.BattleAiDecision;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiActionCandidate;
import vqsv.battle.ai.v2.BattleAiActorKey;
import vqsv.battle.ai.v2.BattleAiObservationFactory;
import vqsv.battle.ai.v2.BattleAiShadowPlanner;
import vqsv.battle.ai.v2.BattleAiV2RuntimeSelector;
import vqsv.battle.model.BattleUnit;

public final class BattleAiCanaryDecisionAdapter {
    public Result project(BattleAiObservationFactory.Input input, BattleAiShadowPlanner.Result result, BattleAiDecision battleAiDecision) {
        return this.project(BattleAiV2RuntimeSelector.Mode.LEADER_BOSS_CANARY_V2, input, result, battleAiDecision);
    }

    public Result project(BattleAiV2RuntimeSelector.Mode mode, BattleAiObservationFactory.Input input, BattleAiShadowPlanner.Result result, BattleAiDecision battleAiDecision) {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(result, "proposal");
        Objects.requireNonNull(battleAiDecision, "sourceDecision");
        String string = BattleAiCanaryDecisionAdapter.traceLabel(mode);
        if (input.encounter.battleFormat == BattleAiEncounterCatalog.BattleFormat.SIMULTANEOUS_2V2) {
            return BattleAiCanaryDecisionAdapter.fallback(battleAiDecision, "simultaneous-2v2-deferred", string);
        }
        if (!mode.canCommit(input.encounter)) {
            String string2 = mode == BattleAiV2RuntimeSelector.Mode.LEADER_BOSS_CANARY_V2 ? "encounter-not-certified" : "mode-does-not-commit";
            return BattleAiCanaryDecisionAdapter.fallback(battleAiDecision, string2, string);
        }
        if (!result.encounterCommissioned || !result.policy.commissioned) {
            return BattleAiCanaryDecisionAdapter.fallback(battleAiDecision, "policy-not-commissioned", string);
        }
        BattleAiActionCandidate battleAiActionCandidate = result.utilityDecision.selectedCandidate;
        if (battleAiActionCandidate == null) {
            return BattleAiCanaryDecisionAdapter.fallback(battleAiDecision, "no-legal-v2-candidate", string);
        }
        try {
            BattleAiDecision battleAiDecision2 = BattleAiCanaryDecisionAdapter.convert(input, battleAiActionCandidate, mode == BattleAiV2RuntimeSelector.Mode.ELIGIBLE_ENCOUNTERS_V2 || mode == BattleAiV2RuntimeSelector.Mode.ALL_ENCOUNTERS_V2 ? "ai-v2-live:" : "ai-v2-canary:");
            return new Result(battleAiDecision2, true, false, battleAiActionCandidate.actionKey, "committed", string);
        }
        catch (RuntimeException runtimeException) {
            return BattleAiCanaryDecisionAdapter.fallback(battleAiDecision, "invalid-v2-candidate-" + runtimeException.getClass().getSimpleName(), string);
        }
    }

    static BattleAiDecision convert(BattleAiObservationFactory.Input input, BattleAiActionCandidate battleAiActionCandidate) {
        return BattleAiCanaryDecisionAdapter.convert(input, battleAiActionCandidate, "ai-v2-canary:");
    }

    static BattleAiDecision convert(BattleAiObservationFactory.Input input, BattleAiActionCandidate battleAiActionCandidate, String string) {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(battleAiActionCandidate, "candidate");
        if (!input.activeActor.equals(battleAiActionCandidate.actor)) {
            throw new IllegalArgumentException("Candidate actor is not active");
        }
        BattleUnit battleUnit = BattleAiCanaryDecisionAdapter.resolve(input, battleAiActionCandidate.actor);
        if (battleUnit == null || !battleUnit.alive()) {
            throw new IllegalArgumentException("Candidate actor is unavailable");
        }
        switch (battleAiActionCandidate.type) {
            case SKILL: {
                BattleUnit battleUnit2 = BattleAiCanaryDecisionAdapter.resolve(input, battleAiActionCandidate.target);
                if (battleUnit2 == null || !battleUnit2.alive() || !BattleAiCanaryDecisionAdapter.ownsUsableSkill(battleUnit, battleAiActionCandidate.skillRuntimeId)) {
                    throw new IllegalArgumentException("Skill or target is no longer legal");
                }
                return BattleAiDecision.skill(battleAiActionCandidate.skillRuntimeId, battleUnit2, battleAiActionCandidate.finalUtility, string + battleAiActionCandidate.actionKey);
            }
            case ITEM: {
                if (!input.encounter.mayUseItems || !battleAiActionCandidate.actor.equals(battleAiActionCandidate.target) || battleUnit.validateBattleItem(battleAiActionCandidate.itemRuntimeId) != -1) {
                    throw new IllegalArgumentException("Item is no longer legal");
                }
                return BattleAiDecision.item(battleAiActionCandidate.itemRuntimeId, battleUnit, battleAiActionCandidate.finalUtility, string + battleAiActionCandidate.actionKey);
            }
            case SWITCH: {
                BattleAiObservationFactory.OwnedUnit ownedUnit = BattleAiCanaryDecisionAdapter.owned(input, battleAiActionCandidate.switchMemberSlot);
                if (!input.encounter.maySwitch || ownedUnit == null || ownedUnit.active || !ownedUnit.unit.alive() || !ownedUnit.actorKey.equals(battleAiActionCandidate.target)) {
                    throw new IllegalArgumentException("Switch is no longer legal");
                }
                return BattleAiDecision.switchTo(battleAiActionCandidate.switchMemberSlot - 1, battleAiActionCandidate.finalUtility, string + battleAiActionCandidate.actionKey);
            }
        }
        throw new IllegalArgumentException("Unsupported AI-v2 candidate type " + String.valueOf((Object)battleAiActionCandidate.type));
    }

    private static boolean ownsUsableSkill(BattleUnit battleUnit, int n) {
        for (int i = 0; i < battleUnit.skillIds.length; ++i) {
            if (battleUnit.skillAt(i) != n || battleUnit.skillPpAt(i) <= 0 || !battleUnit.canUseSourceSkillId(n)) continue;
            return true;
        }
        return false;
    }

    private static BattleUnit resolve(BattleAiObservationFactory.Input input, BattleAiActorKey battleAiActorKey) {
        if (battleAiActorKey == null) {
            return null;
        }
        for (BattleAiObservationFactory.VisibleUnit object : input.visibleOpponents) {
            if (!object.actorKey.equals(battleAiActorKey)) continue;
            return object.unit;
        }
        for (BattleAiObservationFactory.OwnedUnit ownedUnit : input.ownRoster) {
            if (!ownedUnit.actorKey.equals(battleAiActorKey)) continue;
            return ownedUnit.unit;
        }
        return null;
    }

    private static BattleAiObservationFactory.OwnedUnit owned(BattleAiObservationFactory.Input input, int n) {
        for (BattleAiObservationFactory.OwnedUnit ownedUnit : input.ownRoster) {
            if (ownedUnit.memberSlot != n) continue;
            return ownedUnit;
        }
        return null;
    }

    private static Result fallback(BattleAiDecision battleAiDecision, String string, String string2) {
        return new Result(battleAiDecision, false, true, "", string, string2);
    }

    private static String traceLabel(BattleAiV2RuntimeSelector.Mode mode) {
        if (mode == BattleAiV2RuntimeSelector.Mode.ALL_ENCOUNTERS_V2) {
            return "AI-V2-C all encounter activation";
        }
        return mode == BattleAiV2RuntimeSelector.Mode.ELIGIBLE_ENCOUNTERS_V2 ? "AI-V2-B4 eligible encounter activation" : "AI-V2-B2 Leader/Boss canary";
    }

    public static final class Result {
        public final BattleAiDecision decision;
        public final boolean controlsGameplay;
        public final boolean fallback;
        public final String selectedCandidateKey;
        public final String reason;
        private final String traceLabel;

        private Result(BattleAiDecision battleAiDecision, boolean bl, boolean bl2, String string, String string2, String string3) {
            this.decision = Objects.requireNonNull(battleAiDecision, "decision");
            this.controlsGameplay = bl;
            this.fallback = bl2;
            this.selectedCandidateKey = string == null ? "" : string;
            this.reason = string2 == null ? "" : string2;
            this.traceLabel = string3;
        }

        public String traceLine(String string) {
            return "UNIFIED-DESIGN " + this.traceLabel + " encounter=" + string + " selectedV2=" + (this.selectedCandidateKey.isEmpty() ? "none" : this.selectedCandidateKey) + " controlsGameplay=" + this.controlsGameplay + " fallback=" + this.fallback + " reason=" + this.reason;
        }
    }
}

