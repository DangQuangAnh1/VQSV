/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import vqsv.battle.ai.v2.BattleAiActorKey;
import vqsv.battle.ai.v2.BattleAiRationaleToken;

public final class BattleAiActionCandidate
implements Comparable<BattleAiActionCandidate> {
    public final String actionKey;
    public final Type type;
    public final Legality legality;
    public final BattleAiActorKey actor;
    public final BattleAiActorKey target;
    public final String skillKey;
    public final int skillRuntimeId;
    public final String itemKey;
    public final int itemRuntimeId;
    public final int switchMemberSlot;
    public final int immediateValue;
    public final int koAndSurvivalValue;
    public final int statusAndSetupValue;
    public final int tempoValue;
    public final int ppAndResourceValue;
    public final int teamFutureValue;
    public final int riskCost;
    public final int repetitionOrLoopCost;
    public final int personaModifier;
    public final int controlledJitter;
    public final int finalUtility;
    public final boolean evaluated;
    public final List<BattleAiRationaleToken> rationaleTokens;

    private BattleAiActionCandidate(String string, Type type, BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, String string2, int n, String string3, int n2, int n3, List<BattleAiRationaleToken> list, Evaluation evaluation) {
        this.actionKey = BattleAiActionCandidate.required(string, "actionKey");
        this.type = Objects.requireNonNull(type, "type");
        this.legality = Legality.LEGAL;
        this.actor = Objects.requireNonNull(battleAiActorKey, "actor");
        this.target = battleAiActorKey2;
        this.skillKey = string2 == null ? "" : string2;
        this.skillRuntimeId = n;
        this.itemKey = string3 == null ? "" : string3;
        this.itemRuntimeId = n2;
        this.switchMemberSlot = n3;
        this.immediateValue = evaluation == null ? 0 : evaluation.immediateValue;
        this.koAndSurvivalValue = evaluation == null ? 0 : evaluation.koAndSurvivalValue;
        this.statusAndSetupValue = evaluation == null ? 0 : evaluation.statusAndSetupValue;
        this.tempoValue = evaluation == null ? 0 : evaluation.tempoValue;
        this.ppAndResourceValue = evaluation == null ? 0 : evaluation.ppAndResourceValue;
        this.teamFutureValue = evaluation == null ? 0 : evaluation.teamFutureValue;
        this.riskCost = evaluation == null ? 0 : evaluation.riskCost;
        this.repetitionOrLoopCost = evaluation == null ? 0 : evaluation.repetitionOrLoopCost;
        this.personaModifier = evaluation == null ? 0 : evaluation.personaModifier;
        this.controlledJitter = evaluation == null ? 0 : evaluation.controlledJitter;
        this.finalUtility = evaluation == null ? 0 : evaluation.finalUtility;
        this.evaluated = evaluation != null;
        this.rationaleTokens = BattleAiActionCandidate.immutable(list);
    }

    public static BattleAiActionCandidate skill(BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, String string, int n) {
        String string2 = "SKILL:" + BattleAiActionCandidate.required(string, "skillKey") + ":" + String.valueOf(Objects.requireNonNull(battleAiActorKey2, "target"));
        return new BattleAiActionCandidate(string2, Type.SKILL, battleAiActorKey, battleAiActorKey2, string, n, "", -1, -1, Collections.singletonList(BattleAiRationaleToken.LEGAL_SKILL), null);
    }

    public static BattleAiActionCandidate item(BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, String string, int n) {
        String string2 = "ITEM:" + BattleAiActionCandidate.required(string, "itemKey") + ":" + String.valueOf(Objects.requireNonNull(battleAiActorKey2, "target"));
        return new BattleAiActionCandidate(string2, Type.ITEM, battleAiActorKey, battleAiActorKey2, "", -1, string, n, -1, Collections.singletonList(BattleAiRationaleToken.LEGAL_ITEM), null);
    }

    public static BattleAiActionCandidate switchTo(BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, int n) {
        if (n < 1) {
            throw new IllegalArgumentException("Switch member slot must be positive");
        }
        String string = "SWITCH:" + String.valueOf(Objects.requireNonNull(battleAiActorKey2, "incoming"));
        return new BattleAiActionCandidate(string, Type.SWITCH, battleAiActorKey, battleAiActorKey2, "", -1, "", -1, n, Collections.singletonList(BattleAiRationaleToken.LEGAL_SWITCH), null);
    }

    public BattleAiActionCandidate evaluated(Evaluation evaluation) {
        Objects.requireNonNull(evaluation, "evaluation");
        ArrayList<BattleAiRationaleToken> arrayList = new ArrayList<BattleAiRationaleToken>(this.rationaleTokens);
        arrayList.addAll(evaluation.rationaleTokens);
        return new BattleAiActionCandidate(this.actionKey, this.type, this.actor, this.target, this.skillKey, this.skillRuntimeId, this.itemKey, this.itemRuntimeId, this.switchMemberSlot, arrayList, evaluation);
    }

    @Override
    public int compareTo(BattleAiActionCandidate battleAiActionCandidate) {
        return this.actionKey.compareTo(battleAiActionCandidate.actionKey);
    }

    private static String required(String string, String string2) {
        String string3 = Objects.requireNonNull(string, string2).trim();
        if (string3.isEmpty()) {
            throw new IllegalArgumentException(string2 + " is required");
        }
        return string3;
    }

    private static List<BattleAiRationaleToken> immutable(List<BattleAiRationaleToken> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<BattleAiRationaleToken>(list));
    }

    public static enum Type {
        SKILL,
        ITEM,
        SWITCH;

    }

    public static enum Legality {
        LEGAL;

    }

    public static final class Evaluation {
        public final int immediateValue;
        public final int koAndSurvivalValue;
        public final int statusAndSetupValue;
        public final int tempoValue;
        public final int ppAndResourceValue;
        public final int teamFutureValue;
        public final int riskCost;
        public final int repetitionOrLoopCost;
        public final int personaModifier;
        public final int controlledJitter;
        public final int finalUtility;
        public final List<BattleAiRationaleToken> rationaleTokens;

        public Evaluation(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, List<BattleAiRationaleToken> list) {
            this.immediateValue = n;
            this.koAndSurvivalValue = n2;
            this.statusAndSetupValue = n3;
            this.tempoValue = n4;
            this.ppAndResourceValue = n5;
            this.teamFutureValue = n6;
            this.riskCost = Math.max(0, n7);
            this.repetitionOrLoopCost = Math.max(0, n8);
            this.personaModifier = n9;
            this.controlledJitter = n10;
            this.finalUtility = n11;
            this.rationaleTokens = BattleAiActionCandidate.immutable(list);
        }
    }
}

