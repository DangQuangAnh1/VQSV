/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import vqsv.battle.ai.v2.BattleAiActionCandidate;

public final class BattleAiUtilityDecision {
    private static final Comparator<BattleAiActionCandidate> RANKING = Comparator.comparingInt(battleAiActionCandidate -> battleAiActionCandidate.finalUtility).reversed().thenComparing(battleAiActionCandidate -> battleAiActionCandidate.actionKey);
    public final List<BattleAiActionCandidate> rankedCandidates;
    public final BattleAiActionCandidate selectedCandidate;

    BattleAiUtilityDecision(List<BattleAiActionCandidate> list) {
        ArrayList<BattleAiActionCandidate> arrayList = new ArrayList<BattleAiActionCandidate>(list);
        arrayList.sort(RANKING);
        this.rankedCandidates = Collections.unmodifiableList(arrayList);
        this.selectedCandidate = arrayList.isEmpty() ? null : (BattleAiActionCandidate)arrayList.get(0);
    }

    public String selectedActionKey() {
        return this.selectedCandidate == null ? "" : this.selectedCandidate.actionKey;
    }
}

