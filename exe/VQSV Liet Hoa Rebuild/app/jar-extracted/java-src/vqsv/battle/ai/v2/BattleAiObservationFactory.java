/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiActorKey;
import vqsv.battle.ai.v2.BattleAiMemory;
import vqsv.battle.ai.v2.BattleAiObservation;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.UnifiedLietHoaSkillCatalog;
import vqsv.battle.data.UnifiedSkillCatalog;
import vqsv.battle.data.UnifiedSkillLearnsetCatalog;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleUnit;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemRecord;
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.PetTraitDefinition;
import vqsv.status.StatusInstance;

public final class BattleAiObservationFactory {
    public BattleAiObservation capture(Input input) {
        if (input.encounter.informationPolicy != BattleAiEncounterCatalog.InformationPolicy.PUBLIC_BATTLE_STATE_V1) {
            throw new IllegalStateException("Unsupported AI information policy " + String.valueOf((Object)input.encounter.informationPolicy));
        }
        ArrayList<BattleAiObservation.UnitView> arrayList = new ArrayList<BattleAiObservation.UnitView>();
        BattleUnit battleUnit = null;
        for (OwnedUnit list2 : input.ownRoster) {
            arrayList.add(BattleAiObservationFactory.ownUnit(list2));
            if (!list2.actorKey.equals(input.activeActor)) continue;
            battleUnit = list2.unit;
        }
        if (battleUnit == null) {
            throw new IllegalStateException("AI observation active actor is absent from its own roster");
        }
        ArrayList arrayList2 = new ArrayList();
        for (VisibleUnit visibleUnit : input.visibleOpponents) {
            arrayList2.add(BattleAiObservationFactory.visibleOpponent(visibleUnit.actorKey, visibleUnit.unit, input.memory, input.turn));
        }
        List<BattleAiObservation.ItemView> list = BattleAiObservationFactory.itemViews(input.encounter, battleUnit, input.memory);
        ArrayList<String> arrayList3 = new ArrayList<String>();
        for (BattleAiMemory.Event event : input.memory.events(input.turn)) {
            arrayList3.add(event.canonical());
        }
        return new BattleAiObservation("unified-battle-ai-v2", input.encounter.encounterKey, input.turn, input.encounter.battleFormat, input.encounter.intelligenceProfile, input.encounter.personaKey, input.encounter.informationPolicy, input.memory.phaseKey(), input.activeActor, arrayList, arrayList2, list, arrayList3, input.memory.turnsSinceSwitch(BattleAiActorKey.Side.NPC, input.turn), input.memory.consecutiveNonDamageActions(input.activeActor));
    }

    private static BattleAiObservation.UnitView ownUnit(OwnedUnit ownedUnit) {
        BattleUnit battleUnit = ownedUnit.unit;
        return new BattleAiObservation.UnitView(ownedUnit.actorKey, ownedUnit.memberSlot, BattleAiObservationFactory.petKey(battleUnit.speciesId), battleUnit.speciesId, battleUnit.level, ownedUnit.active, battleUnit.alive(), battleUnit.hp(), battleUnit.maxHp(), BattleAiObservationFactory.elementId(battleUnit.speciesId), battleUnit.currentStats[2], battleUnit.currentStats[3], battleUnit.currentStats[4], BattleAiObservationFactory.physicalTraitKey(battleUnit.physicalTraitId), BattleAiObservationFactory.speciesTraitKey(battleUnit.speciesTraitId), BattleAiObservationFactory.ownSkills(battleUnit), BattleAiObservationFactory.statuses(battleUnit));
    }

    private static BattleAiObservation.UnitView visibleOpponent(BattleAiActorKey battleAiActorKey, BattleUnit battleUnit, BattleAiMemory battleAiMemory, int n) {
        String string = "";
        String string2 = "";
        for (String string3 : battleAiMemory.revealedTraits(battleAiActorKey, n)) {
            if (string3.startsWith("TC-")) {
                string = string3;
                continue;
            }
            string2 = string3;
        }
        return new BattleAiObservation.UnitView(battleAiActorKey, -1, BattleAiObservationFactory.petKey(battleUnit.speciesId), battleUnit.speciesId, battleUnit.level, true, battleUnit.alive(), battleUnit.hp(), battleUnit.maxHp(), BattleAiObservationFactory.elementId(battleUnit.speciesId), -1, -1, -1, string, string2, BattleAiObservationFactory.revealedSkills(battleAiActorKey, battleAiMemory, n), BattleAiObservationFactory.statuses(battleUnit));
    }

    private static List<BattleAiObservation.SkillView> ownSkills(BattleUnit battleUnit) {
        ArrayList<BattleAiObservation.SkillView> arrayList = new ArrayList<BattleAiObservation.SkillView>();
        for (int i = 0; i < battleUnit.skillIds.length; ++i) {
            int n = battleUnit.skillAt(i);
            UnifiedSkillRecord unifiedSkillRecord = BattleAiObservationFactory.skill(n);
            if (n < 0 || unifiedSkillRecord == null) continue;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
            int n2 = battleUnit.skillPpAt(i);
            arrayList.add(new BattleAiObservation.SkillView(unifiedSkillRecord.stableKey, n, n2, battleSkillRow == null ? unifiedSkillRecord.pp : battleSkillRow.ppMax, battleSkillRow == null ? unifiedSkillRecord.targetSide : battleSkillRow.targetSide, true, n2 > 0 && battleUnit.canUseSourceSkillId(n)));
        }
        return arrayList;
    }

    private static List<BattleAiObservation.SkillView> revealedSkills(BattleAiActorKey battleAiActorKey, BattleAiMemory battleAiMemory, int n) {
        ArrayList<BattleAiObservation.SkillView> arrayList = new ArrayList<BattleAiObservation.SkillView>();
        for (String string : battleAiMemory.revealedSkills(battleAiActorKey, n)) {
            UnifiedSkillRecord unifiedSkillRecord = BattleAiObservationFactory.skill(string);
            if (unifiedSkillRecord == null) {
                throw new IllegalStateException("AI memory references an inactive Skill " + string);
            }
            arrayList.add(new BattleAiObservation.SkillView(unifiedSkillRecord.stableKey, unifiedSkillRecord.runtimeId, -1, unifiedSkillRecord.pp, unifiedSkillRecord.targetSide, false, true));
        }
        return arrayList;
    }

    private static List<BattleAiObservation.StatusView> statuses(BattleUnit battleUnit) {
        ArrayList<BattleAiObservation.StatusView> arrayList = new ArrayList<BattleAiObservation.StatusView>();
        for (int n : battleUnit.activeStatusIds(0)) {
            arrayList.add(new BattleAiObservation.StatusView(0, n, battleUnit.buffRemainingActions(n), battleUnit.unifiedBuffStacks(n)));
        }
        for (int n : battleUnit.activeStatusIds(1)) {
            arrayList.add(new BattleAiObservation.StatusView(1, n, battleUnit.debuffRemainingActions(n), 0));
        }
        for (int n : battleUnit.activeStatusIds(2)) {
            StatusInstance statusInstance = battleUnit.statusState.get(2, n);
            if (statusInstance == null) continue;
            arrayList.add(new BattleAiObservation.StatusView(2, n, statusInstance.remainingActions, statusInstance.stackCount));
        }
        return arrayList;
    }

    private static List<BattleAiObservation.ItemView> itemViews(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleUnit battleUnit, BattleAiMemory battleAiMemory) {
        if (!encounterSpec.mayUseItems) {
            return Collections.emptyList();
        }
        ArrayList<BattleAiObservation.ItemView> arrayList = new ArrayList<BattleAiObservation.ItemView>();
        for (BattleAiEncounterCatalog.ItemEntry itemEntry : BattleAiEncounterCatalog.instance().items(encounterSpec.encounterKey)) {
            UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().requireActive(itemEntry.itemKey);
            int n = Math.min(itemEntry.quantity, itemEntry.useLimit);
            int n2 = Math.max(0, n - battleAiMemory.itemUses(itemEntry.itemKey));
            boolean bl = "ANY".equals(itemEntry.phaseGate) || itemEntry.phaseGate.equals(battleAiMemory.phaseKey());
            boolean bl2 = "ACTIVE_SELF".equals(itemEntry.eligibleTargets);
            boolean bl3 = n2 > 0 && bl && bl2 && battleUnit.validateBattleItem(unifiedItemRecord.runtimeId) == -1;
            arrayList.add(new BattleAiObservation.ItemView(itemEntry.itemKey, unifiedItemRecord.runtimeId, itemEntry.eligibleTargets, itemEntry.phaseGate, n2, bl3));
        }
        return arrayList;
    }

    private static UnifiedSkillRecord skill(int n) {
        if (n < 0) {
            return null;
        }
        UnifiedSkillRecord unifiedSkillRecord = UnifiedLietHoaSkillCatalog.instance().byRuntimeId(n);
        return unifiedSkillRecord == null ? UnifiedSkillCatalog.instance().byRuntimeId(n) : unifiedSkillRecord;
    }

    private static UnifiedSkillRecord skill(String string) {
        if (string == null || string.isEmpty()) {
            return null;
        }
        if (string.startsWith("LH-SKILL-")) {
            try {
                int n = Integer.parseInt(string.substring("LH-SKILL-".length()));
                return UnifiedLietHoaSkillCatalog.instance().byRuntimeId(n);
            }
            catch (NumberFormatException numberFormatException) {
                return null;
            }
        }
        return UnifiedSkillCatalog.instance().byStableKey(string);
    }

    private static String petKey(int n) {
        return UnifiedSkillLearnsetCatalog.petKey(n);
    }

    private static int elementId(int n) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        return battleSpeciesRow == null ? -1 : battleSpeciesRow.element;
    }

    private static String physicalTraitKey(int n) {
        PetTraitDefinition petTraitDefinition = PetTraitCatalog.instance().physicalTrait(n);
        return petTraitDefinition == null ? "" : petTraitDefinition.stableKey;
    }

    private static String speciesTraitKey(int n) {
        PetTraitDefinition petTraitDefinition = PetTraitCatalog.instance().speciesTrait(n);
        return petTraitDefinition == null ? "" : petTraitDefinition.stableKey;
    }

    public static final class Input {
        public final BattleAiEncounterCatalog.EncounterSpec encounter;
        public final int turn;
        public final BattleAiActorKey activeActor;
        public final List<OwnedUnit> ownRoster;
        public final List<VisibleUnit> visibleOpponents;
        public final BattleAiActorKey visibleOpponentKey;
        public final BattleUnit visibleOpponent;
        public final BattleAiMemory memory;

        public Input(BattleAiEncounterCatalog.EncounterSpec encounterSpec, int n, BattleAiActorKey battleAiActorKey, List<OwnedUnit> list, BattleAiActorKey battleAiActorKey2, BattleUnit battleUnit, BattleAiMemory battleAiMemory) {
            this(encounterSpec, n, battleAiActorKey, list, Collections.singletonList(new VisibleUnit(battleAiActorKey2, battleUnit)), battleAiMemory);
        }

        public Input(BattleAiEncounterCatalog.EncounterSpec encounterSpec, int n, BattleAiActorKey battleAiActorKey, List<OwnedUnit> list, List<VisibleUnit> list2, BattleAiMemory battleAiMemory) {
            this.encounter = Objects.requireNonNull(encounterSpec, "encounter");
            this.turn = Math.max(1, n);
            this.activeActor = Objects.requireNonNull(battleAiActorKey, "activeActor");
            ArrayList<OwnedUnit> arrayList = this.ownRoster = list == null ? Collections.emptyList() : new ArrayList<OwnedUnit>(list);
            if (list2 == null || list2.isEmpty()) {
                throw new IllegalArgumentException("AI observation requires at least one visible opponent");
            }
            this.visibleOpponents = Collections.unmodifiableList(new ArrayList<VisibleUnit>(list2));
            VisibleUnit visibleUnit = this.visibleOpponents.get(0);
            this.visibleOpponentKey = visibleUnit.actorKey;
            this.visibleOpponent = visibleUnit.unit;
            this.memory = Objects.requireNonNull(battleAiMemory, "memory");
        }
    }

    public static final class OwnedUnit {
        public final BattleAiActorKey actorKey;
        public final int memberSlot;
        public final BattleUnit unit;
        public final boolean active;

        public OwnedUnit(BattleAiActorKey battleAiActorKey, int n, BattleUnit battleUnit, boolean bl) {
            this.actorKey = Objects.requireNonNull(battleAiActorKey, "actorKey");
            this.memberSlot = n;
            this.unit = Objects.requireNonNull(battleUnit, "unit");
            this.active = bl;
        }
    }

    public static final class VisibleUnit {
        public final BattleAiActorKey actorKey;
        public final BattleUnit unit;

        public VisibleUnit(BattleAiActorKey battleAiActorKey, BattleUnit battleUnit) {
            this.actorKey = Objects.requireNonNull(battleAiActorKey, "actorKey");
            this.unit = Objects.requireNonNull(battleUnit, "unit");
        }
    }
}

