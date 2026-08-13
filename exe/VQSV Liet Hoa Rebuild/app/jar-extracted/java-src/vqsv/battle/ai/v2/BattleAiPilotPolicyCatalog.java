/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiPolicyBias;
import vqsv.battle.ai.v2.BattleAiPolicyModifiers;
import vqsv.battle.ai.v2.BattleAiPolicyProjection;

public final class BattleAiPilotPolicyCatalog {
    public static final int ENCOUNTER_COUNT = 109;
    public static final int LEGACY_PILOT_COUNT = 9;
    public static final int CERTIFIED_COUNTERPLAY_ENCOUNTER_COUNT = 22;
    private static final String ROOT = "/vqsv/data/unified/battle-ai/unified-battle-ai-v2/";
    private static final String POLICY_HEADER = "encounter_key\tscope\tpolicy_key\tphase_modifier_key\tpreferences\tpreference_bonus\timmediate_percent_delta\tsurvival_percent_delta\tsetup_percent_delta\ttempo_percent_delta\tresource_percent_delta\tfuture_percent_delta\trisk_percent_delta\trepetition_percent_delta\tswitch_margin_delta\tprovenance";
    private static final String COUNTERPLAY_HEADER = "encounter_key\tplan_type\tevidence_order\tpet_key\tskill_key\trequired_level\tacquisition_scene\tacquisition_room\trequired_before_scene\tproof\tprovenance";
    private static final String ACTIVATION_REVIEW_HEADER = "encounter_key\tstrategy_family\tactivation_status\tphase_required\tcounterplay_plan_count\tinformation_boundary\tprovenance";
    private static final BattleAiPilotPolicyCatalog INSTANCE = BattleAiPilotPolicyCatalog.load();
    private final Map<String, PolicySpec> personas;
    private final Map<String, PolicySpec> phases;
    private final List<CounterplayEvidence> counterplay;
    private final Map<String, ActivationReview> activationReviews;

    private BattleAiPilotPolicyCatalog(Map<String, PolicySpec> map, Map<String, PolicySpec> map2, List<CounterplayEvidence> list, Map<String, ActivationReview> map3) {
        this.personas = Collections.unmodifiableMap(map);
        this.phases = Collections.unmodifiableMap(map2);
        this.counterplay = Collections.unmodifiableList(list);
        this.activationReviews = Collections.unmodifiableMap(map3);
    }

    public static BattleAiPilotPolicyCatalog instance() {
        return INSTANCE;
    }

    public boolean isCommissioned(String string) {
        return string != null && this.personas.containsKey(string);
    }

    public int commissionedCount() {
        return this.personas.size();
    }

    public boolean isActivationReviewed(String string) {
        return string != null && this.activationReviews.containsKey(string);
    }

    public int activationReviewedCount() {
        return this.activationReviews.size();
    }

    public ActivationReview activationReview(String string) {
        return string == null ? null : this.activationReviews.get(string);
    }

    public List<CounterplayEvidence> counterplay(String string) {
        if (string == null) {
            return Collections.emptyList();
        }
        ArrayList<CounterplayEvidence> arrayList = new ArrayList<CounterplayEvidence>();
        for (CounterplayEvidence counterplayEvidence : this.counterplay) {
            if (!string.equals(counterplayEvidence.encounterKey)) continue;
            arrayList.add(counterplayEvidence);
        }
        return Collections.unmodifiableList(arrayList);
    }

    public BattleAiPolicyProjection project(BattleAiEncounterCatalog.EncounterSpec encounterSpec, String string) {
        PolicySpec policySpec;
        Objects.requireNonNull(encounterSpec, "encounter");
        String string2 = string == null || string.isEmpty() ? "NONE" : string;
        PolicySpec policySpec2 = this.personas.get(encounterSpec.encounterKey);
        if (policySpec2 == null) {
            return BattleAiPolicyProjection.uncommissioned(encounterSpec.encounterKey, encounterSpec.personaKey, string2);
        }
        if (!policySpec2.policyKey.equals(encounterSpec.personaKey)) {
            throw new IllegalStateException("AI A5 persona binding changed for " + encounterSpec.encounterKey);
        }
        PolicySpec policySpec3 = policySpec = "NONE".equals(string2) ? null : this.phases.get(BattleAiPilotPolicyCatalog.key(encounterSpec.encounterKey, string2));
        if (encounterSpec.mayUsePhasePolicy && !"NONE".equals(string2) && policySpec == null) {
            throw new IllegalStateException("AI A5 phase has no typed policy " + encounterSpec.encounterKey + "/" + string2);
        }
        EnumSet<BattleAiPolicyBias> enumSet = EnumSet.copyOf(policySpec2.biases);
        if (policySpec != null) {
            enumSet.addAll(policySpec.biases);
        }
        return new BattleAiPolicyProjection(true, encounterSpec.encounterKey, policySpec2.policyKey, string2, enumSet, policySpec2.preferenceBonus, policySpec == null ? 0 : policySpec.preferenceBonus, policySpec2.modifiers.plus(policySpec == null ? BattleAiPolicyModifiers.NONE : policySpec.modifiers));
    }

    /*
     * WARNING - void declaration
     */
    private static BattleAiPilotPolicyCatalog load() {
        Object object;
        BattleAiEncounterCatalog battleAiEncounterCatalog = BattleAiEncounterCatalog.instance();
        LinkedHashMap<String, PolicySpec> linkedHashMap = new LinkedHashMap<String, PolicySpec>();
        LinkedHashMap<String, PolicySpec> linkedHashMap2 = new LinkedHashMap<String, PolicySpec>();
        for (String[] object32 : BattleAiPilotPolicyCatalog.table("policies.tsv", POLICY_HEADER)) {
            void var7_14;
            object = new PolicySpec(object32);
            BattleAiEncounterCatalog.EncounterSpec encounterSpec = battleAiEncounterCatalog.byEncounterKey(((PolicySpec)object).encounterKey);
            if (encounterSpec == null) {
                throw new IllegalStateException("AI A5 policy references unknown encounter " + ((PolicySpec)object).encounterKey);
            }
            if (((PolicySpec)object).scope == Scope.PERSONA) {
                if ("NONE".equals(((PolicySpec)object).phaseModifierKey) && linkedHashMap.put(((PolicySpec)object).encounterKey, (PolicySpec)object) == null) continue;
                throw new IllegalStateException("Duplicate or malformed AI A5 persona policy");
            }
            Object var7_15 = null;
            for (BattleAiEncounterCatalog.PhaseEntry phaseEntry : battleAiEncounterCatalog.phases(((PolicySpec)object).encounterKey)) {
                if (!phaseEntry.phaseKey.equals(((PolicySpec)object).policyKey)) continue;
                BattleAiEncounterCatalog.PhaseEntry phaseEntry2 = phaseEntry;
                break;
            }
            if (var7_14 != null && var7_14.personaModifier.equals(((PolicySpec)object).phaseModifierKey) && linkedHashMap2.put(BattleAiPilotPolicyCatalog.key(((PolicySpec)object).encounterKey, ((PolicySpec)object).policyKey), (PolicySpec)object) == null) continue;
            throw new IllegalStateException("AI A5 phase policy binding changed");
        }
        if (linkedHashMap.size() != 109 || linkedHashMap2.size() != 55) {
            throw new IllegalStateException("AI rollout policy counts changed");
        }
        ArrayList arrayList = new ArrayList();
        LinkedHashMap<String, EnumSet> linkedHashMap3 = new LinkedHashMap<String, EnumSet>();
        for (String[] stringArray : BattleAiPilotPolicyCatalog.table("counterplay.tsv", COUNTERPLAY_HEADER)) {
            CounterplayEvidence counterplayEvidence = new CounterplayEvidence(stringArray);
            if (!linkedHashMap.containsKey(counterplayEvidence.encounterKey)) {
                throw new IllegalStateException("AI A5 counterplay has no commissioned owner");
            }
            arrayList.add(counterplayEvidence);
            linkedHashMap3.computeIfAbsent(counterplayEvidence.encounterKey, string -> EnumSet.noneOf(CounterplayPlanType.class)).add(counterplayEvidence.planType);
        }
        if (arrayList.size() != 67 || linkedHashMap3.size() != 22) {
            throw new IllegalStateException("AI A5 counterplay counts changed");
        }
        for (EnumSet enumSet : linkedHashMap3.values()) {
            if (enumSet.size() == CounterplayPlanType.values().length) continue;
            throw new IllegalStateException("AI A5 Leader/Boss lacks three counterplay plans");
        }
        object = new LinkedHashMap();
        for (String[] stringArray : BattleAiPilotPolicyCatalog.table("activation-review.tsv", ACTIVATION_REVIEW_HEADER)) {
            ActivationReview activationReview = new ActivationReview(stringArray);
            BattleAiEncounterCatalog.EncounterSpec encounterSpec = battleAiEncounterCatalog.byEncounterKey(activationReview.encounterKey);
            if (encounterSpec != null && BattleAiPilotPolicyCatalog.isLeaderBoss(encounterSpec.encounterClass) && encounterSpec.mayUsePhasePolicy && !battleAiEncounterCatalog.phases(activationReview.encounterKey).isEmpty() && linkedHashMap3.containsKey(activationReview.encounterKey) && ((EnumSet)linkedHashMap3.get(activationReview.encounterKey)).size() == activationReview.counterplayPlanCount && object.put(activationReview.encounterKey, activationReview) == null) continue;
            throw new IllegalStateException("Invalid AI B1 activation review " + activationReview.encounterKey);
        }
        if (object.size() != 22) {
            throw new IllegalStateException("AI B1 activation-review count changed");
        }
        for (BattleAiEncounterCatalog.EncounterSpec encounterSpec : battleAiEncounterCatalog.encounters()) {
            if (BattleAiPilotPolicyCatalog.isLeaderBoss(encounterSpec.encounterClass) == object.containsKey(encounterSpec.encounterKey)) continue;
            throw new IllegalStateException("AI B1 Leader/Boss review coverage changed");
        }
        return new BattleAiPilotPolicyCatalog(linkedHashMap, linkedHashMap2, arrayList, (Map<String, ActivationReview>)object);
    }

    private static boolean isLeaderBoss(BattleAiEncounterCatalog.EncounterClass encounterClass) {
        return encounterClass == BattleAiEncounterCatalog.EncounterClass.GYM_LEADER || encounterClass == BattleAiEncounterCatalog.EncounterClass.STORY_BOSS || encounterClass == BattleAiEncounterCatalog.EncounterClass.QUEST_BOSS_CAPTURE;
    }

    private static List<String[]> table(String string, String string2) {
        InputStream inputStream = BattleAiPilotPolicyCatalog.class.getResourceAsStream(ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing AI A5 resource " + string);
        }
        ArrayList<String[]> arrayList = new ArrayList<String[]>();
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));){
            String string3;
            String string4 = bufferedReader.readLine();
            if (!string2.equals(string4)) {
                throw new IllegalStateException("AI A5 resource header mismatch " + string);
            }
            while ((string3 = bufferedReader.readLine()) != null) {
                if (string3.isEmpty()) continue;
                arrayList.add(string3.split("\\t", -1));
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot read AI A5 resource " + string, iOException);
        }
        return arrayList;
    }

    private static EnumSet<BattleAiPolicyBias> parseBiases(String string) {
        EnumSet<BattleAiPolicyBias> enumSet = EnumSet.noneOf(BattleAiPolicyBias.class);
        for (String string2 : string.split(",")) {
            enumSet.add(BattleAiPolicyBias.valueOf(BattleAiPilotPolicyCatalog.required(string2, "preference")));
        }
        return enumSet;
    }

    private static String key(String string, String string2) {
        return string + "|" + string2;
    }

    private static int positive(String string, String string2) {
        int n = BattleAiPilotPolicyCatalog.integer(string, string2);
        if (n < 1) {
            throw new IllegalStateException(string2 + " must be positive");
        }
        return n;
    }

    private static int nonNegative(String string, String string2) {
        int n = BattleAiPilotPolicyCatalog.integer(string, string2);
        if (n < 0) {
            throw new IllegalStateException(string2 + " must be non-negative");
        }
        return n;
    }

    private static int integer(String string, String string2) {
        try {
            return Integer.parseInt(BattleAiPilotPolicyCatalog.required(string, string2));
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalStateException("Invalid AI A5 integer " + string2, numberFormatException);
        }
    }

    private static String required(String string, String string2) {
        String string3 = Objects.requireNonNull(string, string2).trim();
        if (string3.isEmpty()) {
            throw new IllegalStateException(string2 + " is required");
        }
        return string3;
    }

    public static final class ActivationReview {
        public final String encounterKey;
        public final String strategyFamily;
        public final ActivationStatus activationStatus;
        public final boolean phaseRequired;
        public final int counterplayPlanCount;
        public final InformationBoundary informationBoundary;

        private ActivationReview(String[] stringArray) {
            if (stringArray.length != 7) {
                throw new IllegalStateException("AI B1 activation-review row width mismatch");
            }
            this.encounterKey = BattleAiPilotPolicyCatalog.required(stringArray[0], "encounter_key");
            this.strategyFamily = BattleAiPilotPolicyCatalog.required(stringArray[1], "strategy_family");
            this.activationStatus = ActivationStatus.valueOf(BattleAiPilotPolicyCatalog.required(stringArray[2], "activation_status"));
            this.phaseRequired = BattleAiPilotPolicyCatalog.integer(stringArray[3], "phase_required") == 1;
            this.counterplayPlanCount = BattleAiPilotPolicyCatalog.positive(stringArray[4], "counterplay_plan_count");
            this.informationBoundary = InformationBoundary.valueOf(BattleAiPilotPolicyCatalog.required(stringArray[5], "information_boundary"));
            if (!this.phaseRequired || this.counterplayPlanCount != 3 || !"unified_design".equals(BattleAiPilotPolicyCatalog.required(stringArray[6], "provenance"))) {
                throw new IllegalStateException("AI B1 activation-review contract changed");
            }
        }
    }

    public static final class CounterplayEvidence {
        public final String encounterKey;
        public final CounterplayPlanType planType;
        public final int evidenceOrder;
        public final String petKey;
        public final String skillKey;
        public final int requiredLevel;
        public final int acquisitionScene;
        public final int acquisitionRoom;
        public final int requiredBeforeScene;
        public final String proof;

        private CounterplayEvidence(String[] stringArray) {
            if (stringArray.length != 11) {
                throw new IllegalStateException("AI A5 counterplay row width mismatch");
            }
            this.encounterKey = BattleAiPilotPolicyCatalog.required(stringArray[0], "encounter_key");
            this.planType = CounterplayPlanType.valueOf(BattleAiPilotPolicyCatalog.required(stringArray[1], "plan_type"));
            this.evidenceOrder = BattleAiPilotPolicyCatalog.positive(stringArray[2], "evidence_order");
            this.petKey = BattleAiPilotPolicyCatalog.required(stringArray[3], "pet_key");
            this.skillKey = BattleAiPilotPolicyCatalog.required(stringArray[4], "skill_key");
            this.requiredLevel = BattleAiPilotPolicyCatalog.positive(stringArray[5], "required_level");
            this.acquisitionScene = BattleAiPilotPolicyCatalog.positive(stringArray[6], "acquisition_scene");
            this.acquisitionRoom = BattleAiPilotPolicyCatalog.nonNegative(stringArray[7], "acquisition_room");
            this.requiredBeforeScene = BattleAiPilotPolicyCatalog.positive(stringArray[8], "required_before_scene");
            this.proof = BattleAiPilotPolicyCatalog.required(stringArray[9], "proof");
            if (this.acquisitionScene >= this.requiredBeforeScene || !"unified_design".equals(BattleAiPilotPolicyCatalog.required(stringArray[10], "provenance"))) {
                throw new IllegalStateException("AI A5 counterplay availability contract failed");
            }
        }
    }

    public static final class PolicySpec {
        public final String encounterKey;
        public final Scope scope;
        public final String policyKey;
        public final String phaseModifierKey;
        public final EnumSet<BattleAiPolicyBias> biases;
        public final int preferenceBonus;
        public final BattleAiPolicyModifiers modifiers;

        private PolicySpec(String[] stringArray) {
            if (stringArray.length != 16) {
                throw new IllegalStateException("AI A5 policy row width mismatch");
            }
            this.encounterKey = BattleAiPilotPolicyCatalog.required(stringArray[0], "encounter_key");
            this.scope = Scope.valueOf(BattleAiPilotPolicyCatalog.required(stringArray[1], "scope"));
            this.policyKey = BattleAiPilotPolicyCatalog.required(stringArray[2], "policy_key");
            this.phaseModifierKey = BattleAiPilotPolicyCatalog.required(stringArray[3], "phase_modifier_key");
            this.biases = BattleAiPilotPolicyCatalog.parseBiases(BattleAiPilotPolicyCatalog.required(stringArray[4], "preferences"));
            this.preferenceBonus = BattleAiPilotPolicyCatalog.nonNegative(stringArray[5], "preference_bonus");
            this.modifiers = new BattleAiPolicyModifiers(BattleAiPilotPolicyCatalog.integer(stringArray[6], "immediate_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[7], "survival_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[8], "setup_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[9], "tempo_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[10], "resource_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[11], "future_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[12], "risk_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[13], "repetition_percent_delta"), BattleAiPilotPolicyCatalog.integer(stringArray[14], "switch_margin_delta"));
            String string = BattleAiPilotPolicyCatalog.required(stringArray[15], "provenance");
            if (!"unified_design".equals(string) && !"generated_unified_design".equals(string)) {
                throw new IllegalStateException("AI A5 policy provenance changed");
            }
        }
    }

    public static enum Scope {
        PERSONA,
        PHASE;

    }

    public static enum CounterplayPlanType {
        MATCHUP_COUNTER,
        MECHANIC_COUNTER,
        TEMPO_COUNTER;

    }

    public static enum InformationBoundary {
        PUBLIC_STATE_NO_HIDDEN_BONUS;

    }

    public static enum ActivationStatus {
        CERTIFIED_FOR_CANARY;

    }
}

