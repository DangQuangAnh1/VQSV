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

public final class BattleAiObservation {
    public static final int UNKNOWN_STAT = -1;
    public final String profileVersion;
    public final String encounterKey;
    public final int turn;
    public final BattleAiEncounterCatalog.BattleFormat battleFormat;
    public final BattleAiEncounterCatalog.IntelligenceProfile intelligenceProfile;
    public final String personaKey;
    public final BattleAiEncounterCatalog.InformationPolicy informationPolicy;
    public final String phaseKey;
    public final BattleAiActorKey activeActor;
    public final List<UnitView> ownRoster;
    public final List<UnitView> visibleOpponents;
    public final List<ItemView> itemLoadout;
    public final List<String> memoryEvents;
    public final int turnsSinceNpcSwitch;
    public final int consecutiveNonDamageActions;

    BattleAiObservation(String string, String string2, int n, BattleAiEncounterCatalog.BattleFormat battleFormat, BattleAiEncounterCatalog.IntelligenceProfile intelligenceProfile, String string3, BattleAiEncounterCatalog.InformationPolicy informationPolicy, String string4, BattleAiActorKey battleAiActorKey, List<UnitView> list, List<UnitView> list2, List<ItemView> list3, List<String> list4, int n2, int n3) {
        this.profileVersion = BattleAiObservation.required(string, "profileVersion");
        this.encounterKey = BattleAiObservation.required(string2, "encounterKey");
        this.turn = Math.max(1, n);
        this.battleFormat = Objects.requireNonNull(battleFormat, "battleFormat");
        this.intelligenceProfile = Objects.requireNonNull(intelligenceProfile, "intelligenceProfile");
        this.personaKey = BattleAiObservation.required(string3, "personaKey");
        this.informationPolicy = Objects.requireNonNull(informationPolicy, "informationPolicy");
        this.phaseKey = BattleAiObservation.required(string4, "phaseKey");
        this.activeActor = Objects.requireNonNull(battleAiActorKey, "activeActor");
        this.ownRoster = BattleAiObservation.immutable(list);
        this.visibleOpponents = BattleAiObservation.immutable(list2);
        this.itemLoadout = BattleAiObservation.immutable(list3);
        this.memoryEvents = BattleAiObservation.immutable(list4);
        this.turnsSinceNpcSwitch = Math.max(0, n2);
        this.consecutiveNonDamageActions = Math.max(0, n3);
    }

    public UnitView activeOwnUnit() {
        for (UnitView unitView : this.ownRoster) {
            if (!unitView.actorKey.equals(this.activeActor)) continue;
            return unitView;
        }
        return null;
    }

    private static String required(String string, String string2) {
        String string3 = Objects.requireNonNull(string, string2).trim();
        if (string3.isEmpty()) {
            throw new IllegalArgumentException(string2 + " is required");
        }
        return string3;
    }

    private static <T> List<T> immutable(List<T> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<T>(list));
    }

    public static final class UnitView {
        public final BattleAiActorKey actorKey;
        public final int memberSlot;
        public final String petKey;
        public final int speciesId;
        public final int level;
        public final boolean active;
        public final boolean alive;
        public final int hp;
        public final int maxHp;
        public final int hpPercent;
        public final int combatElementId;
        public final int attack;
        public final int defense;
        public final int agility;
        public final String physicalTraitKey;
        public final String speciesTraitKey;
        public final List<SkillView> skills;
        public final List<StatusView> statuses;

        UnitView(BattleAiActorKey battleAiActorKey, int n, String string, int n2, int n3, boolean bl, boolean bl2, int n4, int n5, int n6, int n7, int n8, int n9, String string2, String string3, List<SkillView> list, List<StatusView> list2) {
            this.actorKey = Objects.requireNonNull(battleAiActorKey, "actorKey");
            this.memberSlot = n;
            this.petKey = BattleAiObservation.required(string, "petKey");
            this.speciesId = n2;
            this.level = Math.max(1, n3);
            this.active = bl;
            this.alive = bl2;
            this.hp = Math.max(0, n4);
            this.maxHp = Math.max(1, n5);
            this.hpPercent = Math.max(0, Math.min(100, this.hp * 100 / this.maxHp));
            this.combatElementId = n6;
            this.attack = n7;
            this.defense = n8;
            this.agility = n9;
            this.physicalTraitKey = string2 == null ? "" : string2;
            this.speciesTraitKey = string3 == null ? "" : string3;
            this.skills = BattleAiObservation.immutable(list);
            this.statuses = BattleAiObservation.immutable(list2);
        }
    }

    public static final class ItemView {
        public final String itemKey;
        public final int runtimeId;
        public final String eligibleTargets;
        public final String phaseGate;
        public final int remainingUses;
        public final boolean legalForActiveActor;

        ItemView(String string, int n, String string2, String string3, int n2, boolean bl) {
            this.itemKey = BattleAiObservation.required(string, "itemKey");
            this.runtimeId = n;
            this.eligibleTargets = BattleAiObservation.required(string2, "eligibleTargets");
            this.phaseGate = BattleAiObservation.required(string3, "phaseGate");
            this.remainingUses = Math.max(0, n2);
            this.legalForActiveActor = bl;
        }
    }

    public static final class StatusView {
        public final int bank;
        public final int effectId;
        public final int remainingActions;
        public final int stacks;

        StatusView(int n, int n2, int n3, int n4) {
            this.bank = n;
            this.effectId = n2;
            this.remainingActions = Math.max(0, n3);
            this.stacks = Math.max(0, n4);
        }

        public String stableKey() {
            return (this.bank == 0 ? "BUFF-" : "DEBUFF-") + String.format("%02d", this.effectId);
        }
    }

    public static final class SkillView {
        public final String skillKey;
        public final int runtimeId;
        public final int currentPp;
        public final int maxPp;
        public final int targetSide;
        public final boolean exactPpKnown;
        public final boolean usable;

        SkillView(String string, int n, int n2, int n3, int n4, boolean bl, boolean bl2) {
            this.skillKey = BattleAiObservation.required(string, "skillKey");
            this.runtimeId = n;
            this.currentPp = n2;
            this.maxPp = n3;
            this.targetSide = n4;
            this.exactPpKnown = bl;
            this.usable = bl2;
        }
    }
}

