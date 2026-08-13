/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import vqsv.battle.ai.BattleAiDecision;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiActionCandidate;
import vqsv.battle.ai.v2.BattleAiActorKey;
import vqsv.battle.ai.v2.BattleAiObservation;
import vqsv.battle.ai.v2.BattleAiObservationFactory;
import vqsv.battle.ai.v2.BattleAiShadowPlanner;
import vqsv.battle.data.UnifiedLietHoaSkillCatalog;
import vqsv.battle.data.UnifiedSkillCatalog;
import vqsv.battle.data.UnifiedSkillRecord;

public final class BattleAiJointRoundPlanner {
    private static final Comparator<JointCandidate> RANKING = Comparator.comparingInt(jointCandidate -> jointCandidate.finalUtility).reversed().thenComparing(jointCandidate -> jointCandidate.jointActionKey);
    private final BattleAiShadowPlanner shadowPlanner = new BattleAiShadowPlanner();

    public Result inspect(List<BattleAiObservationFactory.Input> list, List<BattleAiDecision> list2, List<String> list3) {
        return this.inspect(list, list2, list3, 0L);
    }

    public Result inspect(List<BattleAiObservationFactory.Input> list, List<BattleAiDecision> list2, List<String> list3, long l) {
        BattleAiJointRoundPlanner.requirePair(list, "inputs");
        BattleAiJointRoundPlanner.requirePair(list2, "sourceDecisions");
        BattleAiJointRoundPlanner.requirePair(list3, "sourceActionKeys");
        BattleAiObservationFactory.Input input = list.get(0);
        BattleAiObservationFactory.Input input2 = list.get(1);
        if (!input.encounter.encounterKey.equals(input2.encounter.encounterKey) || input.encounter.battleFormat != BattleAiEncounterCatalog.BattleFormat.SIMULTANEOUS_2V2) {
            throw new IllegalArgumentException("Joint AI requires two actors from one simultaneous 2v2 encounter");
        }
        if (input.activeActor.equals(input2.activeActor)) {
            throw new IllegalArgumentException("Joint AI actors must be distinct");
        }
        ArrayList<BattleAiShadowPlanner.Result> arrayList = new ArrayList<BattleAiShadowPlanner.Result>(2);
        arrayList.add(this.shadowPlanner.inspect(input, list2.get(0), list3.get(0), l));
        arrayList.add(this.shadowPlanner.inspect(input2, list2.get(1), list3.get(1), l + 1L));
        ArrayList<JointCandidate> arrayList2 = new ArrayList<JointCandidate>();
        for (BattleAiActionCandidate battleAiActionCandidate : ((BattleAiShadowPlanner.Result)arrayList.get((int)0)).candidates) {
            for (BattleAiActionCandidate battleAiActionCandidate2 : ((BattleAiShadowPlanner.Result)arrayList.get((int)1)).candidates) {
                if (!BattleAiJointRoundPlanner.sharedResourcesLegal(input, input2, battleAiActionCandidate, battleAiActionCandidate2)) continue;
                arrayList2.add(BattleAiJointRoundPlanner.score(input, input2, battleAiActionCandidate, battleAiActionCandidate2));
            }
        }
        arrayList2.sort(RANKING);
        return new Result(input.encounter.encounterKey, arrayList, arrayList2, arrayList2.isEmpty() ? null : (JointCandidate)arrayList2.get(0));
    }

    private static JointCandidate score(BattleAiObservationFactory.Input input, BattleAiObservationFactory.Input input2, BattleAiActionCandidate battleAiActionCandidate, BattleAiActionCandidate battleAiActionCandidate2) {
        int n = 0;
        ArrayList<String> arrayList = new ArrayList<String>();
        UnifiedSkillRecord unifiedSkillRecord = BattleAiJointRoundPlanner.skill(battleAiActionCandidate);
        UnifiedSkillRecord unifiedSkillRecord2 = BattleAiJointRoundPlanner.skill(battleAiActionCandidate2);
        boolean bl = battleAiActionCandidate.target != null && battleAiActionCandidate.target.equals(battleAiActionCandidate2.target);
        boolean bl2 = BattleAiJointRoundPlanner.enemyTarget(battleAiActionCandidate);
        boolean bl3 = BattleAiJointRoundPlanner.enemyTarget(battleAiActionCandidate2);
        if (bl && bl2 && bl3 && BattleAiJointRoundPlanner.damaging(unifiedSkillRecord) && BattleAiJointRoundPlanner.damaging(unifiedSkillRecord2)) {
            n += 24;
            arrayList.add("focus-fire");
        }
        if (bl && bl2 && bl3) {
            n += BattleAiJointRoundPlanner.setupFinisherBonus(input, input2, battleAiActionCandidate, battleAiActionCandidate2, unifiedSkillRecord, unifiedSkillRecord2, arrayList);
            n += BattleAiJointRoundPlanner.setupFinisherBonus(input2, input, battleAiActionCandidate2, battleAiActionCandidate, unifiedSkillRecord2, unifiedSkillRecord, arrayList);
        }
        if (bl && BattleAiJointRoundPlanner.duplicateStatus(unifiedSkillRecord, unifiedSkillRecord2)) {
            n -= 120;
            arrayList.add("duplicate-status-penalty");
        }
        if (bl && BattleAiJointRoundPlanner.support(unifiedSkillRecord, battleAiActionCandidate) && BattleAiJointRoundPlanner.support(unifiedSkillRecord2, battleAiActionCandidate2)) {
            n -= 80;
            arrayList.add("redundant-support-penalty");
        }
        return new JointCandidate(battleAiActionCandidate, battleAiActionCandidate2, n, arrayList);
    }

    private static int setupFinisherBonus(BattleAiObservationFactory.Input input, BattleAiObservationFactory.Input input2, BattleAiActionCandidate battleAiActionCandidate, BattleAiActionCandidate battleAiActionCandidate2, UnifiedSkillRecord unifiedSkillRecord, UnifiedSkillRecord unifiedSkillRecord2, List<String> list) {
        int n;
        if (!BattleAiJointRoundPlanner.producesSetup(unifiedSkillRecord) || !BattleAiJointRoundPlanner.damaging(unifiedSkillRecord2) || BattleAiJointRoundPlanner.duplicateStatus(unifiedSkillRecord, unifiedSkillRecord2)) {
            return 0;
        }
        int n2 = BattleAiJointRoundPlanner.actorSpeed(input, battleAiActionCandidate.actor);
        boolean bl = n2 >= (n = BattleAiJointRoundPlanner.actorSpeed(input2, battleAiActionCandidate2.actor));
        list.add(bl ? "setup-before-finisher" : "setup-after-finisher");
        return bl ? 56 : 18;
    }

    static boolean sharedResourcesLegal(BattleAiObservationFactory.Input input, BattleAiObservationFactory.Input input2, BattleAiActionCandidate battleAiActionCandidate, BattleAiActionCandidate battleAiActionCandidate2) {
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
        if (battleAiActionCandidate.type == BattleAiActionCandidate.Type.ITEM) {
            linkedHashMap.put(battleAiActionCandidate.itemKey, 1);
        }
        if (battleAiActionCandidate2.type == BattleAiActionCandidate.Type.ITEM) {
            linkedHashMap.put(battleAiActionCandidate2.itemKey, linkedHashMap.getOrDefault(battleAiActionCandidate2.itemKey, 0) + 1);
        }
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            int n = Math.min(BattleAiJointRoundPlanner.remainingItemUses(input, (String)entry.getKey()), BattleAiJointRoundPlanner.remainingItemUses(input2, (String)entry.getKey()));
            if ((Integer)entry.getValue() <= n) continue;
            return false;
        }
        return true;
    }

    private static int remainingItemUses(BattleAiObservationFactory.Input input, String string) {
        BattleAiObservation battleAiObservation = new BattleAiObservationFactory().capture(input);
        for (BattleAiObservation.ItemView itemView : battleAiObservation.itemLoadout) {
            if (!itemView.itemKey.equals(string)) continue;
            return itemView.remainingUses;
        }
        return 0;
    }

    private static int actorSpeed(BattleAiObservationFactory.Input input, BattleAiActorKey battleAiActorKey) {
        for (BattleAiObservationFactory.OwnedUnit ownedUnit : input.ownRoster) {
            if (!ownedUnit.actorKey.equals(battleAiActorKey)) continue;
            return ownedUnit.unit.currentStats[4];
        }
        throw new IllegalArgumentException("Joint candidate actor is outside its roster");
    }

    private static boolean enemyTarget(BattleAiActionCandidate battleAiActionCandidate) {
        return battleAiActionCandidate.target != null && battleAiActionCandidate.target.side != battleAiActionCandidate.actor.side;
    }

    private static boolean damaging(UnifiedSkillRecord unifiedSkillRecord) {
        return unifiedSkillRecord != null && unifiedSkillRecord.power > 0;
    }

    private static boolean support(UnifiedSkillRecord unifiedSkillRecord, BattleAiActionCandidate battleAiActionCandidate) {
        return unifiedSkillRecord != null && (unifiedSkillRecord.targetSide == 1 || unifiedSkillRecord.power <= 0) && battleAiActionCandidate.type == BattleAiActionCandidate.Type.SKILL;
    }

    private static boolean producesSetup(UnifiedSkillRecord unifiedSkillRecord) {
        if (unifiedSkillRecord == null) {
            return false;
        }
        String string = unifiedSkillRecord.mechanicsType;
        return !unifiedSkillRecord.status.isEmpty() || "apply_status".equals(string) || "first_action_status".equals(string) || "low_hp_power_status".equals(string) || "status_or_power".equals(string) || "detonate_or_apply".equals(string);
    }

    private static boolean duplicateStatus(UnifiedSkillRecord unifiedSkillRecord, UnifiedSkillRecord unifiedSkillRecord2) {
        return unifiedSkillRecord != null && unifiedSkillRecord2 != null && !unifiedSkillRecord.status.isEmpty() && unifiedSkillRecord.status.equals(unifiedSkillRecord2.status);
    }

    private static UnifiedSkillRecord skill(BattleAiActionCandidate battleAiActionCandidate) {
        if (battleAiActionCandidate.type != BattleAiActionCandidate.Type.SKILL) {
            return null;
        }
        UnifiedSkillRecord unifiedSkillRecord = UnifiedLietHoaSkillCatalog.instance().byRuntimeId(battleAiActionCandidate.skillRuntimeId);
        return unifiedSkillRecord == null ? UnifiedSkillCatalog.instance().byRuntimeId(battleAiActionCandidate.skillRuntimeId) : unifiedSkillRecord;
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
        public final String encounterKey;
        public final List<BattleAiShadowPlanner.Result> actorProposals;
        public final List<JointCandidate> rankedCandidates;
        public final JointCandidate selectedCandidate;

        private Result(String string, List<BattleAiShadowPlanner.Result> list, List<JointCandidate> list2, JointCandidate jointCandidate) {
            this.encounterKey = string;
            this.actorProposals = Collections.unmodifiableList(new ArrayList<BattleAiShadowPlanner.Result>(list));
            this.rankedCandidates = Collections.unmodifiableList(new ArrayList<JointCandidate>(list2));
            this.selectedCandidate = jointCandidate;
        }

        public String traceLine() {
            return "UNIFIED-DESIGN AI-V2-C simultaneous 2v2 joint round encounter=" + this.encounterKey + " candidates=" + this.rankedCandidates.size() + " selectedV2=" + (this.selectedCandidate == null ? "none" : this.selectedCandidate.jointActionKey) + " individualUtility=" + String.valueOf(this.selectedCandidate == null ? "none" : Integer.valueOf(this.selectedCandidate.individualUtility)) + " coordinationUtility=" + String.valueOf(this.selectedCandidate == null ? "none" : Integer.valueOf(this.selectedCandidate.coordinationUtility)) + " controlsGameplay=false";
        }
    }

    public static final class JointCandidate {
        public final BattleAiActionCandidate first;
        public final BattleAiActionCandidate second;
        public final String jointActionKey;
        public final int individualUtility;
        public final int coordinationUtility;
        public final int finalUtility;
        public final List<String> rationale;

        private JointCandidate(BattleAiActionCandidate battleAiActionCandidate, BattleAiActionCandidate battleAiActionCandidate2, int n, List<String> list) {
            this.first = Objects.requireNonNull(battleAiActionCandidate, "first");
            this.second = Objects.requireNonNull(battleAiActionCandidate2, "second");
            this.jointActionKey = String.valueOf(battleAiActionCandidate.actor) + "=" + battleAiActionCandidate.actionKey + "||" + String.valueOf(battleAiActionCandidate2.actor) + "=" + battleAiActionCandidate2.actionKey;
            this.individualUtility = battleAiActionCandidate.finalUtility + battleAiActionCandidate2.finalUtility;
            this.coordinationUtility = n;
            this.finalUtility = this.individualUtility + n;
            this.rationale = Collections.unmodifiableList(new ArrayList<String>(list));
        }
    }
}

