/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import vqsv.battle.ai.BattleAiDecision;
import vqsv.battle.ai.v2.BattleAiActionCandidate;
import vqsv.battle.ai.v2.BattleAiCandidateGenerator;
import vqsv.battle.ai.v2.BattleAiObservation;
import vqsv.battle.ai.v2.BattleAiObservationFactory;
import vqsv.battle.ai.v2.BattleAiPhasePlanner;
import vqsv.battle.ai.v2.BattleAiPilotPolicyCatalog;
import vqsv.battle.ai.v2.BattleAiPolicyProjection;
import vqsv.battle.ai.v2.BattleAiRationaleToken;
import vqsv.battle.ai.v2.BattleAiUtilityDecision;
import vqsv.battle.ai.v2.BattleAiUtilityEvaluator;

public final class BattleAiShadowPlanner {
    private final BattleAiObservationFactory observationFactory = new BattleAiObservationFactory();
    private final BattleAiCandidateGenerator candidateGenerator = new BattleAiCandidateGenerator();
    private final BattleAiUtilityEvaluator utilityEvaluator = new BattleAiUtilityEvaluator();
    private final BattleAiPhasePlanner phasePlanner = new BattleAiPhasePlanner();

    public Result inspect(BattleAiObservationFactory.Input input, BattleAiDecision battleAiDecision, String string) {
        return this.inspect(input, battleAiDecision, string, 0L);
    }

    public Result inspect(BattleAiObservationFactory.Input input, BattleAiDecision battleAiDecision, String string, long l) {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(battleAiDecision, "productionDecision");
        this.phasePlanner.advance(input);
        BattleAiObservation battleAiObservation = this.observationFactory.capture(input);
        BattleAiPolicyProjection battleAiPolicyProjection = BattleAiPilotPolicyCatalog.instance().project(input.encounter, battleAiObservation.phaseKey);
        List<BattleAiActionCandidate> list = this.candidateGenerator.generate(input.encounter, battleAiObservation);
        BattleAiUtilityDecision battleAiUtilityDecision = this.utilityEvaluator.evaluate(input.encounter, battleAiObservation, list, l, battleAiPolicyProjection);
        List<BattleAiActionCandidate> list2 = battleAiUtilityDecision.rankedCandidates;
        String string2 = string == null ? "" : string;
        boolean bl = false;
        for (BattleAiActionCandidate battleAiActionCandidate : list2) {
            if (!battleAiActionCandidate.actionKey.equals(string2)) continue;
            bl = true;
            break;
        }
        return new Result(battleAiObservation, list2, battleAiDecision, string2, bl, battleAiUtilityDecision, battleAiPolicyProjection, BattleAiShadowPlanner.fingerprint(battleAiObservation, list2, battleAiPolicyProjection));
    }

    private static String fingerprint(BattleAiObservation battleAiObservation, List<BattleAiActionCandidate> list, BattleAiPolicyProjection battleAiPolicyProjection) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(battleAiObservation.profileVersion).append('|').append(battleAiObservation.encounterKey).append('|').append(battleAiObservation.turn).append('|').append(battleAiObservation.activeActor).append('|').append(battleAiObservation.phaseKey).append('|').append(battleAiPolicyProjection.commissioned).append('|').append(battleAiPolicyProjection.personaKey).append('|').append(battleAiPolicyProjection.phaseKey).append('|').append(battleAiPolicyProjection.biases).append('|').append(battleAiObservation.turnsSinceNpcSwitch).append('|').append(battleAiObservation.consecutiveNonDamageActions);
        BattleAiShadowPlanner.appendUnits(stringBuilder, battleAiObservation.ownRoster);
        BattleAiShadowPlanner.appendUnits(stringBuilder, battleAiObservation.visibleOpponents);
        for (BattleAiObservation.ItemView object : battleAiObservation.itemLoadout) {
            stringBuilder.append("|I:").append(object.itemKey).append(':').append(object.remainingUses).append(':').append(object.legalForActiveActor);
        }
        for (String string : battleAiObservation.memoryEvents) {
            stringBuilder.append("|M:").append(string);
        }
        for (BattleAiActionCandidate battleAiActionCandidate : list) {
            stringBuilder.append("|C:").append(battleAiActionCandidate.actionKey).append(':').append(battleAiActionCandidate.immediateValue).append(':').append(battleAiActionCandidate.koAndSurvivalValue).append(':').append(battleAiActionCandidate.statusAndSetupValue).append(':').append(battleAiActionCandidate.tempoValue).append(':').append(battleAiActionCandidate.ppAndResourceValue).append(':').append(battleAiActionCandidate.teamFutureValue).append(':').append(battleAiActionCandidate.riskCost).append(':').append(battleAiActionCandidate.repetitionOrLoopCost).append(':').append(battleAiActionCandidate.personaModifier).append(':').append(battleAiActionCandidate.controlledJitter).append(':').append(battleAiActionCandidate.finalUtility);
            for (BattleAiRationaleToken battleAiRationaleToken : battleAiActionCandidate.rationaleTokens) {
                stringBuilder.append('/').append((Object)battleAiRationaleToken);
            }
        }
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] byArray = messageDigest.digest(stringBuilder.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder stringBuilder2 = new StringBuilder(byArray.length * 2);
            for (byte by : byArray) {
                stringBuilder2.append(String.format("%02x", by & 0xFF));
            }
            return stringBuilder2.toString();
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 unavailable", noSuchAlgorithmException);
        }
    }

    private static void appendUnits(StringBuilder stringBuilder, List<BattleAiObservation.UnitView> list) {
        for (BattleAiObservation.UnitView unitView : list) {
            stringBuilder.append("|U:").append(unitView.actorKey).append(':').append(unitView.petKey).append(':').append(unitView.active).append(':').append(unitView.hp).append(':').append(unitView.maxHp).append(':').append(unitView.attack).append(':').append(unitView.defense).append(':').append(unitView.agility).append(':').append(unitView.physicalTraitKey).append(':').append(unitView.speciesTraitKey);
            for (BattleAiObservation.SkillView skillView : unitView.skills) {
                stringBuilder.append("/S:").append(skillView.skillKey).append(':').append(skillView.currentPp).append(':').append(skillView.exactPpKnown);
            }
            for (BattleAiObservation.StatusView statusView : unitView.statuses) {
                stringBuilder.append("/T:").append(statusView.stableKey()).append(':').append(statusView.remainingActions).append(':').append(statusView.stacks);
            }
        }
    }

    public static final class Result {
        public final BattleAiObservation observation;
        public final List<BattleAiActionCandidate> candidates;
        public final BattleAiDecision productionDecision;
        public final String productionActionKey;
        public final boolean productionCandidateMatched;
        public final BattleAiUtilityDecision utilityDecision;
        public final String fingerprint;
        public final boolean controlsGameplay = false;
        public final String selectedCandidateKey;
        public final boolean encounterCommissioned;
        @Deprecated
        public final boolean pilotCommissioned;
        public final BattleAiPolicyProjection policy;

        private Result(BattleAiObservation battleAiObservation, List<BattleAiActionCandidate> list, BattleAiDecision battleAiDecision, String string, boolean bl, BattleAiUtilityDecision battleAiUtilityDecision, BattleAiPolicyProjection battleAiPolicyProjection, String string2) {
            this.observation = battleAiObservation;
            this.candidates = Collections.unmodifiableList(new ArrayList<BattleAiActionCandidate>(list));
            this.productionDecision = battleAiDecision;
            this.productionActionKey = string;
            this.productionCandidateMatched = bl;
            this.utilityDecision = Objects.requireNonNull(battleAiUtilityDecision, "utilityDecision");
            this.policy = Objects.requireNonNull(battleAiPolicyProjection, "policy");
            this.pilotCommissioned = this.encounterCommissioned = battleAiPolicyProjection.commissioned;
            this.selectedCandidateKey = battleAiUtilityDecision.selectedActionKey();
            this.fingerprint = string2;
        }

        public BattleAiDecision decisionForCommit() {
            return this.productionDecision;
        }

        public String traceLine() {
            BattleAiActionCandidate battleAiActionCandidate = this.utilityDecision.selectedCandidate;
            return "UNIFIED-DESIGN " + (this.encounterCommissioned ? "AI-V2-B encounter-shadow" : "AI-V2-A4 shadow") + " encounter=" + this.observation.encounterKey + " turn=" + this.observation.turn + " actor=" + String.valueOf(this.observation.activeActor) + " candidates=" + this.candidates.size() + " production=" + String.valueOf((Object)this.productionDecision.type) + " candidateMatch=" + this.productionCandidateMatched + " selectedV2=" + (battleAiActionCandidate == null ? "none" : battleAiActionCandidate.actionKey) + " selectedUtility=" + String.valueOf(battleAiActionCandidate == null ? "none" : Integer.valueOf(battleAiActionCandidate.finalUtility)) + " commissioned=" + this.encounterCommissioned + " persona=" + this.policy.personaKey + " phase=" + this.policy.phaseKey + " controlsGameplay=false fingerprint=" + this.fingerprint;
        }
    }
}

