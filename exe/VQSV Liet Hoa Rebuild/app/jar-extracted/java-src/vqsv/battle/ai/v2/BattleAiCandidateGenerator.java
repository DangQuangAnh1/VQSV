/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiActionCandidate;
import vqsv.battle.ai.v2.BattleAiObservation;

public final class BattleAiCandidateGenerator {
    public List<BattleAiActionCandidate> generate(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation) {
        Objects.requireNonNull(encounterSpec, "encounter");
        Objects.requireNonNull(battleAiObservation, "observation");
        if (!encounterSpec.encounterKey.equals(battleAiObservation.encounterKey)) {
            throw new IllegalArgumentException("AI encounter and observation identities differ");
        }
        BattleAiObservation.UnitView unitView = battleAiObservation.activeOwnUnit();
        if (unitView == null || !unitView.alive) {
            return Collections.emptyList();
        }
        ArrayList<BattleAiActionCandidate> arrayList = new ArrayList<BattleAiActionCandidate>();
        for (BattleAiObservation.SkillView object : unitView.skills) {
            if (!object.usable || !object.exactPpKnown || object.currentPp <= 0) continue;
            List<BattleAiObservation.UnitView> list = object.targetSide == 1 ? battleAiObservation.ownRoster : battleAiObservation.visibleOpponents;
            for (BattleAiObservation.UnitView unitView2 : list) {
                if (!unitView2.alive || object.targetSide == 1 && !unitView2.active) continue;
                arrayList.add(BattleAiActionCandidate.skill(unitView.actorKey, unitView2.actorKey, object.skillKey, object.runtimeId));
            }
        }
        if (encounterSpec.mayUseItems) {
            for (BattleAiObservation.ItemView itemView : battleAiObservation.itemLoadout) {
                if (itemView.remainingUses <= 0 || !itemView.legalForActiveActor) continue;
                arrayList.add(BattleAiActionCandidate.item(unitView.actorKey, unitView.actorKey, itemView.itemKey, itemView.runtimeId));
            }
        }
        if (encounterSpec.maySwitch && battleAiObservation.turnsSinceNpcSwitch >= encounterSpec.switchCooldownTurns) {
            for (BattleAiObservation.UnitView unitView3 : battleAiObservation.ownRoster) {
                if (unitView3.active || !unitView3.alive) continue;
                arrayList.add(BattleAiActionCandidate.switchTo(unitView.actorKey, unitView3.actorKey, unitView3.memberSlot));
            }
        }
        Collections.sort(arrayList);
        return Collections.unmodifiableList(arrayList);
    }
}

