/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import vqsv.battle.ai.v2.BattleAiActorKey;

public final class BattleAiMemory {
    public static final int FULL_BATTLE_HORIZON = -1;
    private static final int MAX_EVENT_COUNT = 512;
    private final int horizonTurns;
    private final List<Event> events = new ArrayList<Event>();
    private final Map<BattleAiActorKey, LinkedHashMap<String, Integer>> revealedSkills = new LinkedHashMap<BattleAiActorKey, LinkedHashMap<String, Integer>>();
    private final Map<BattleAiActorKey, LinkedHashMap<String, Integer>> revealedTraits = new LinkedHashMap<BattleAiActorKey, LinkedHashMap<String, Integer>>();
    private final Map<String, Integer> itemUses = new LinkedHashMap<String, Integer>();
    private final EnumMap<BattleAiActorKey.Side, Integer> lastSwitchTurn = new EnumMap(BattleAiActorKey.Side.class);
    private final Map<BattleAiActorKey, Integer> consecutiveNonDamageActions = new LinkedHashMap<BattleAiActorKey, Integer>();
    private String phaseKey = "NONE";

    public BattleAiMemory(int n) {
        if (n == 0 || n < -1) {
            throw new IllegalArgumentException("AI memory horizon must be -1 or a positive turn count");
        }
        this.horizonTurns = n;
    }

    public int horizonTurns() {
        return this.horizonTurns;
    }

    public void observeSkill(int n, BattleAiActorKey battleAiActorKey, String string, boolean bl) {
        BattleAiMemory.requireTurn(n);
        BattleAiMemory.requireKey(string, "Skill");
        BattleAiMemory.remember(this.revealedSkills, battleAiActorKey, string, n);
        this.record(n, EventKind.SKILL_REVEALED, battleAiActorKey, null, string, bl ? 1 : 0);
        int n2 = this.consecutiveNonDamageActions.getOrDefault(battleAiActorKey, 0);
        this.consecutiveNonDamageActions.put(battleAiActorKey, bl ? 0 : n2 + 1);
    }

    public void observeTrait(int n, BattleAiActorKey battleAiActorKey, String string) {
        BattleAiMemory.requireTurn(n);
        BattleAiMemory.requireKey(string, "Trait");
        BattleAiMemory.remember(this.revealedTraits, battleAiActorKey, string, n);
        this.record(n, EventKind.TRAIT_REVEALED, battleAiActorKey, null, string, 0);
    }

    public void observeDamage(int n, BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, int n2) {
        BattleAiMemory.requireTurn(n);
        if (n2 <= 0) {
            return;
        }
        this.record(n, EventKind.DAMAGE_OBSERVED, Objects.requireNonNull(battleAiActorKey, "actor"), Objects.requireNonNull(battleAiActorKey2, "target"), "", n2);
    }

    public void observeStatus(int n, BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, String string) {
        BattleAiMemory.requireTurn(n);
        BattleAiMemory.requireKey(string, "Status");
        this.record(n, EventKind.STATUS_OBSERVED, Objects.requireNonNull(battleAiActorKey, "actor"), battleAiActorKey2, string, 0);
    }

    public void observeSwitch(int n, BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2) {
        BattleAiMemory.requireTurn(n);
        Objects.requireNonNull(battleAiActorKey2, "incoming");
        this.lastSwitchTurn.put(battleAiActorKey2.side, n);
        this.record(n, EventKind.SWITCH_OBSERVED, battleAiActorKey, battleAiActorKey2, "", 0);
    }

    public void observeKnockout(int n, BattleAiActorKey battleAiActorKey) {
        BattleAiMemory.requireTurn(n);
        this.record(n, EventKind.KNOCKOUT_OBSERVED, null, Objects.requireNonNull(battleAiActorKey, "target"), "", 0);
    }

    public void observeItem(int n, BattleAiActorKey battleAiActorKey, String string) {
        BattleAiMemory.requireTurn(n);
        BattleAiMemory.requireKey(string, "Item");
        this.itemUses.put(string, this.itemUses.getOrDefault(string, 0) + 1);
        this.record(n, EventKind.ITEM_USED, Objects.requireNonNull(battleAiActorKey, "actor"), null, string, this.itemUses.get(string));
    }

    public void changePhase(int n, String string) {
        BattleAiMemory.requireTurn(n);
        BattleAiMemory.requireKey(string, "Phase");
        if (string.equals(this.phaseKey)) {
            return;
        }
        this.phaseKey = string;
        this.record(n, EventKind.PHASE_CHANGED, null, null, string, 0);
    }

    public List<String> revealedSkills(BattleAiActorKey battleAiActorKey, int n) {
        this.prune(n);
        return BattleAiMemory.knownKeys(this.revealedSkills.get(battleAiActorKey));
    }

    public List<String> revealedTraits(BattleAiActorKey battleAiActorKey, int n) {
        this.prune(n);
        return BattleAiMemory.knownKeys(this.revealedTraits.get(battleAiActorKey));
    }

    public int itemUses(String string) {
        return this.itemUses.getOrDefault(string, 0);
    }

    public int turnsSinceSwitch(BattleAiActorKey.Side side, int n) {
        Integer n2 = this.lastSwitchTurn.get((Object)side);
        return n2 == null ? Integer.MAX_VALUE : Math.max(0, n - n2);
    }

    public int consecutiveNonDamageActions(BattleAiActorKey battleAiActorKey) {
        return this.consecutiveNonDamageActions.getOrDefault(battleAiActorKey, 0);
    }

    public String phaseKey() {
        return this.phaseKey;
    }

    public List<Event> events(int n) {
        this.prune(n);
        return Collections.unmodifiableList(new ArrayList<Event>(this.events));
    }

    public int eventCount(int n) {
        this.prune(n);
        return this.events.size();
    }

    public void clear() {
        this.events.clear();
        this.revealedSkills.clear();
        this.revealedTraits.clear();
        this.itemUses.clear();
        this.lastSwitchTurn.clear();
        this.consecutiveNonDamageActions.clear();
        this.phaseKey = "NONE";
    }

    private void record(int n, EventKind eventKind, BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, String string, int n2) {
        this.prune(n);
        this.events.add(new Event(n, eventKind, battleAiActorKey, battleAiActorKey2, string, n2));
        while (this.events.size() > 512) {
            this.events.remove(0);
        }
    }

    private void prune(int n) {
        BattleAiMemory.requireTurn(n);
        if (this.horizonTurns == -1) {
            return;
        }
        int n2 = Math.max(1, n - this.horizonTurns + 1);
        this.events.removeIf(event -> event.turn < n2);
        BattleAiMemory.pruneKnowledge(this.revealedSkills, n2);
        BattleAiMemory.pruneKnowledge(this.revealedTraits, n2);
    }

    private static void pruneKnowledge(Map<BattleAiActorKey, LinkedHashMap<String, Integer>> map, int n) {
        Iterator<Map.Entry<BattleAiActorKey, LinkedHashMap<String, Integer>>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            LinkedHashMap<String, Integer> linkedHashMap = iterator.next().getValue();
            linkedHashMap.entrySet().removeIf(entry -> (Integer)entry.getValue() < n);
            if (!linkedHashMap.isEmpty()) continue;
            iterator.remove();
        }
    }

    private static void remember(Map<BattleAiActorKey, LinkedHashMap<String, Integer>> map, BattleAiActorKey battleAiActorKey2, String string, int n) {
        map.computeIfAbsent(Objects.requireNonNull(battleAiActorKey2, "actor"), battleAiActorKey -> new LinkedHashMap()).put(string, n);
    }

    private static List<String> knownKeys(LinkedHashMap<String, Integer> linkedHashMap) {
        if (linkedHashMap == null || linkedHashMap.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<String>(linkedHashMap.keySet()));
    }

    private static void requireKey(String string, String string2) {
        if (string == null || string.trim().isEmpty()) {
            throw new IllegalArgumentException(string2 + " key is required");
        }
    }

    private static void requireTurn(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("Battle AI turn must be positive");
        }
    }

    public static enum EventKind {
        SKILL_REVEALED,
        TRAIT_REVEALED,
        DAMAGE_OBSERVED,
        STATUS_OBSERVED,
        SWITCH_OBSERVED,
        KNOCKOUT_OBSERVED,
        ITEM_USED,
        PHASE_CHANGED;

    }

    public static final class Event {
        public final int turn;
        public final EventKind kind;
        public final BattleAiActorKey actor;
        public final BattleAiActorKey target;
        public final String stableValue;
        public final int numericValue;

        private Event(int n, EventKind eventKind, BattleAiActorKey battleAiActorKey, BattleAiActorKey battleAiActorKey2, String string, int n2) {
            this.turn = n;
            this.kind = Objects.requireNonNull(eventKind, "kind");
            this.actor = battleAiActorKey;
            this.target = battleAiActorKey2;
            this.stableValue = string == null ? "" : string;
            this.numericValue = n2;
        }

        public String canonical() {
            return this.turn + "|" + String.valueOf((Object)this.kind) + "|" + Event.key(this.actor) + "|" + Event.key(this.target) + "|" + this.stableValue + "|" + this.numericValue;
        }

        private static String key(BattleAiActorKey battleAiActorKey) {
            return battleAiActorKey == null ? "" : battleAiActorKey.toString();
        }
    }
}

