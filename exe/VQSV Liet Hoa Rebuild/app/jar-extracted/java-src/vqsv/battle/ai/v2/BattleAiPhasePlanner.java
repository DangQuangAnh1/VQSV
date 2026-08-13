/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.List;
import java.util.Objects;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiActorKey;
import vqsv.battle.ai.v2.BattleAiObservationFactory;
import vqsv.battle.ai.v2.BattleAiPilotPolicyCatalog;

public final class BattleAiPhasePlanner {
    public BattleAiEncounterCatalog.PhaseEntry advance(BattleAiObservationFactory.Input input) {
        Objects.requireNonNull(input, "input");
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = input.encounter;
        if (!encounterSpec.mayUsePhasePolicy || !BattleAiPilotPolicyCatalog.instance().isCommissioned(encounterSpec.encounterKey)) {
            return null;
        }
        List<BattleAiEncounterCatalog.PhaseEntry> list = BattleAiEncounterCatalog.instance().phases(encounterSpec.encounterKey);
        int n = BattleAiPhasePlanner.phaseOrder(list, input.memory.phaseKey());
        BattleAiEncounterCatalog.PhaseEntry phaseEntry = null;
        for (BattleAiEncounterCatalog.PhaseEntry phaseEntry2 : list) {
            if (phaseEntry2.phaseOrder < n || !BattleAiPhasePlanner.triggered(phaseEntry2, input)) continue;
            phaseEntry = phaseEntry2;
        }
        if (phaseEntry != null && phaseEntry.phaseOrder > n) {
            input.memory.changePhase(input.turn, phaseEntry.phaseKey);
        } else if (phaseEntry != null && n == 0) {
            input.memory.changePhase(input.turn, phaseEntry.phaseKey);
        }
        return phaseEntry;
    }

    private static boolean triggered(BattleAiEncounterCatalog.PhaseEntry phaseEntry, BattleAiObservationFactory.Input input) {
        switch (phaseEntry.triggerType) {
            case BATTLE_START: {
                return input.turn >= phaseEntry.triggerValue;
            }
            case ROSTER_ALIVE_AT_MOST: {
                return BattleAiPhasePlanner.alive(input.ownRoster) <= phaseEntry.triggerValue;
            }
            case ACTIVE_MEMBER_SLOT: {
                return BattleAiPhasePlanner.activeSlot(input.ownRoster, input.activeActor) == phaseEntry.triggerValue;
            }
            case OPPONENT_NON_DAMAGE_OBSERVED: {
                return input.memory.consecutiveNonDamageActions(input.visibleOpponentKey) >= phaseEntry.triggerValue;
            }
            case ACTIVE_HP_PERCENT_AT_MOST: {
                return BattleAiPhasePlanner.activeHpPercentAtMost(input.ownRoster, input.activeActor, phaseEntry.triggerValue);
            }
        }
        throw new IllegalArgumentException("Unsupported AI A5 phase trigger " + String.valueOf((Object)phaseEntry.triggerType));
    }

    private static boolean activeHpPercentAtMost(List<BattleAiObservationFactory.OwnedUnit> list, BattleAiActorKey battleAiActorKey, int n) {
        for (BattleAiObservationFactory.OwnedUnit ownedUnit : list) {
            if (!ownedUnit.actorKey.equals(battleAiActorKey)) continue;
            return (long)ownedUnit.unit.hp() * 100L <= (long)ownedUnit.unit.maxHp() * (long)n;
        }
        throw new IllegalStateException("AI B1 active actor is absent from its own roster");
    }

    private static int alive(List<BattleAiObservationFactory.OwnedUnit> list) {
        int n = 0;
        for (BattleAiObservationFactory.OwnedUnit ownedUnit : list) {
            if (!ownedUnit.unit.alive()) continue;
            ++n;
        }
        return n;
    }

    private static int activeSlot(List<BattleAiObservationFactory.OwnedUnit> list, BattleAiActorKey battleAiActorKey) {
        for (BattleAiObservationFactory.OwnedUnit ownedUnit : list) {
            if (!ownedUnit.actorKey.equals(battleAiActorKey)) continue;
            return ownedUnit.memberSlot;
        }
        return -1;
    }

    private static int phaseOrder(List<BattleAiEncounterCatalog.PhaseEntry> list, String string) {
        if (string == null || "NONE".equals(string)) {
            return 0;
        }
        for (BattleAiEncounterCatalog.PhaseEntry phaseEntry : list) {
            if (!phaseEntry.phaseKey.equals(string)) continue;
            return phaseEntry.phaseOrder;
        }
        throw new IllegalStateException("AI A5 memory references an unknown phase " + string);
    }
}

