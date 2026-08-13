/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import vqsv.battle.ai.BattleAiDecision;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiCanaryDecisionAdapter;
import vqsv.battle.ai.v2.BattleAiJointRoundPlanner;
import vqsv.battle.ai.v2.BattleAiObservationFactory;
import vqsv.battle.ai.v2.BattleAiV2RuntimeSelector;

public final class BattleAiJointRoundDecisionAdapter {
    public Result project(BattleAiV2RuntimeSelector.Mode mode, List<BattleAiObservationFactory.Input> list, BattleAiJointRoundPlanner.Result result, List<BattleAiDecision> list2) {
        Objects.requireNonNull(mode, "mode");
        BattleAiJointRoundDecisionAdapter.requirePair(list, "inputs");
        BattleAiJointRoundDecisionAdapter.requirePair(list2, "sourceDecisions");
        Objects.requireNonNull(result, "proposal");
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = list.get((int)0).encounter;
        if (encounterSpec.battleFormat != BattleAiEncounterCatalog.BattleFormat.SIMULTANEOUS_2V2 || !encounterSpec.encounterKey.equals(list.get((int)1).encounter.encounterKey) || !encounterSpec.encounterKey.equals(result.encounterKey)) {
            return BattleAiJointRoundDecisionAdapter.fallback(list2, "joint-encounter-mismatch");
        }
        if (mode != BattleAiV2RuntimeSelector.Mode.ALL_ENCOUNTERS_V2 || !mode.canCommit(encounterSpec)) {
            return BattleAiJointRoundDecisionAdapter.fallback(list2, "mode-does-not-commit-2v2");
        }
        if (result.actorProposals.size() != 2 || !result.actorProposals.get((int)0).encounterCommissioned || !result.actorProposals.get((int)1).encounterCommissioned) {
            return BattleAiJointRoundDecisionAdapter.fallback(list2, "policy-not-commissioned");
        }
        BattleAiJointRoundPlanner.JointCandidate jointCandidate = result.selectedCandidate;
        if (jointCandidate == null) {
            return BattleAiJointRoundDecisionAdapter.fallback(list2, "no-legal-joint-candidate");
        }
        if (!list.get((int)0).activeActor.equals(jointCandidate.first.actor) || !list.get((int)1).activeActor.equals(jointCandidate.second.actor) || jointCandidate.first.actor.equals(jointCandidate.second.actor)) {
            return BattleAiJointRoundDecisionAdapter.fallback(list2, "joint-actor-mismatch");
        }
        if (!BattleAiJointRoundPlanner.sharedResourcesLegal(list.get(0), list.get(1), jointCandidate.first, jointCandidate.second)) {
            return BattleAiJointRoundDecisionAdapter.fallback(list2, "joint-resource-budget-stale");
        }
        try {
            ArrayList<BattleAiDecision> arrayList = new ArrayList<BattleAiDecision>(2);
            arrayList.add(BattleAiCanaryDecisionAdapter.convert(list.get(0), jointCandidate.first, "ai-v2-joint:"));
            arrayList.add(BattleAiCanaryDecisionAdapter.convert(list.get(1), jointCandidate.second, "ai-v2-joint:"));
            return new Result(arrayList, true, false, jointCandidate.jointActionKey, "committed");
        }
        catch (RuntimeException runtimeException) {
            return BattleAiJointRoundDecisionAdapter.fallback(list2, "invalid-joint-candidate-" + runtimeException.getClass().getSimpleName());
        }
    }

    private static Result fallback(List<BattleAiDecision> list, String string) {
        return new Result(list, false, true, "", string);
    }

    private static void requirePair(List<?> list, String string) {
        if (list == null || list.size() != 2) {
            throw new IllegalArgumentException(string + " must contain exactly two entries");
        }
        for (Object obj : list) {
            Objects.requireNonNull(obj, string + " entry");
        }
    }

    public static final class Result {
        public final List<BattleAiDecision> decisions;
        public final boolean controlsGameplay;
        public final boolean fallback;
        public final String selectedJointKey;
        public final String reason;

        private Result(List<BattleAiDecision> list, boolean bl, boolean bl2, String string, String string2) {
            this.decisions = Collections.unmodifiableList(new ArrayList<BattleAiDecision>(list));
            this.controlsGameplay = bl;
            this.fallback = bl2;
            this.selectedJointKey = string == null ? "" : string;
            this.reason = string2 == null ? "" : string2;
        }

        public String traceLine(String string) {
            return "UNIFIED-DESIGN AI-V2-C simultaneous 2v2 joint commit encounter=" + string + " selectedV2=" + (this.selectedJointKey.isEmpty() ? "none" : this.selectedJointKey) + " controlsGameplay=" + this.controlsGameplay + " fallback=" + this.fallback + " reason=" + this.reason;
        }
    }
}

