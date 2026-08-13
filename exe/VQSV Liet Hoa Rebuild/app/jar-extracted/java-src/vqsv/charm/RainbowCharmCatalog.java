/*
 * Decompiled with CFR 0.152.
 */
package vqsv.charm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemRecord;
import vqsv.pet.data.PetSpecies;

public final class RainbowCharmCatalog {
    public static final int MIN_TIER = 1;
    public static final int MAX_TIER = 5;
    private static final RainbowCharmCatalog INSTANCE = new RainbowCharmCatalog();
    private final List<Definition> definitions;
    private final Map<Integer, Definition> byRuntimeId;
    private final Map<String, Definition> byStableKey;

    private RainbowCharmCatalog() {
        ArrayList<Definition> arrayList = new ArrayList<Definition>();
        arrayList.add(RainbowCharmCatalog.def(5037, "CV-ITEM-0-37", Slot.SURVIVAL, Mechanic.EMERGENCY_HEAL, null, new int[]{0, 10, 20, 30, 40, 50}, 0, 0));
        arrayList.add(RainbowCharmCatalog.def(5039, "CV-ITEM-0-39", Slot.TACTICAL, Mechanic.SKILL_SEAL, null, new int[]{0, 40, 55, 70, 85, 100}, 4, 0));
        arrayList.add(RainbowCharmCatalog.def(5040, "CV-ITEM-0-40", Slot.TACTICAL, Mechanic.CORROSION_POWER, PetSpecies.THUC_VAT, new int[]{0, 10, 20, 30, 40, 50}, 0, 3000));
        arrayList.add(RainbowCharmCatalog.def(5041, "CV-ITEM-0-41", Slot.TACTICAL, Mechanic.PARALYSIS_DURATION, PetSpecies.MANH_THU, new int[]{0, 40, 55, 70, 85, 100}, 0, 3009));
        arrayList.add(RainbowCharmCatalog.def(5042, "CV-ITEM-0-42", Slot.SURVIVAL, Mechanic.METAL_DEFENSE, PetSpecies.KIM_LOAI, new int[]{0, 6, 12, 18, 24, 30}, 0, 3003));
        arrayList.add(RainbowCharmCatalog.def(5043, "CV-ITEM-0-43", Slot.TACTICAL, Mechanic.ENEMY_PP_DRAIN, PetSpecies.PHI_HANH, new int[]{0, 10, 20, 30, 40, 50}, 0, 3006));
        arrayList.add(RainbowCharmCatalog.def(5044, "CV-ITEM-0-44", Slot.TACTICAL, Mechanic.SELF_PP_REFUND, PetSpecies.HAI_DUONG, new int[]{0, 10, 20, 30, 40, 50}, 0, 3012));
        arrayList.add(RainbowCharmCatalog.def(5047, "CV-ITEM-0-47", Slot.SURVIVAL, Mechanic.BATTLE_REVIVE, null, new int[]{0, 20, 40, 60, 80, 100}, 8, 0));
        arrayList.add(RainbowCharmCatalog.def(5048, "CV-ITEM-0-48", Slot.EXPLORATION, Mechanic.RARE_ENCOUNTER, null, new int[]{0, 8, 16, 24, 32, 40}, 0, 0));
        arrayList.add(RainbowCharmCatalog.def(5050, "CV-ITEM-0-50", Slot.EXPLORATION, Mechanic.PREVENT_CAPTURE_FLEE, null, new int[]{0, 10, 20, 30, 40, 50}, 0, 0));
        arrayList.add(RainbowCharmCatalog.def(5051, "CV-ITEM-0-51", Slot.EXPLORATION, Mechanic.ESCAPE_RETRY, null, new int[]{0, 20, 40, 60, 80, 100}, 0, 0));
        arrayList.add(RainbowCharmCatalog.def(5057, "CV-ITEM-0-57", Slot.SURVIVAL, Mechanic.EVASION, null, new int[]{0, 8, 16, 24, 32, 40}, 6, 0));
        LinkedHashMap<Integer, Definition> linkedHashMap = new LinkedHashMap<Integer, Definition>();
        LinkedHashMap<String, Definition> linkedHashMap2 = new LinkedHashMap<String, Definition>();
        for (Definition definition : arrayList) {
            UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().requireActive(definition.stableKey);
            if (unifiedItemRecord.runtimeId != definition.runtimeId || !unifiedItemRecord.rainbowImported()) {
                throw new IllegalStateException("Rainbow charm identity mismatch: " + definition.stableKey);
            }
            if (linkedHashMap.put(definition.runtimeId, definition) == null && linkedHashMap2.put(definition.stableKey, definition) == null) continue;
            throw new IllegalStateException("Duplicate Rainbow charm: " + definition.stableKey);
        }
        this.definitions = Collections.unmodifiableList(arrayList);
        this.byRuntimeId = Collections.unmodifiableMap(linkedHashMap);
        this.byStableKey = Collections.unmodifiableMap(linkedHashMap2);
    }

    public static RainbowCharmCatalog instance() {
        return INSTANCE;
    }

    public List<Definition> definitions() {
        return this.definitions;
    }

    public Definition byRuntimeId(int n) {
        return this.byRuntimeId.get(n);
    }

    public Definition byStableKey(String string) {
        return string == null ? null : this.byStableKey.get(string);
    }

    public Definition require(int n) {
        Definition definition = this.byRuntimeId(n);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown Rainbow charm runtime ID " + n);
        }
        return definition;
    }

    public static int clampTier(int n) {
        return Math.max(1, Math.min(5, n));
    }

    public static String romanTier(int n) {
        return (new String[]{"", "I", "II", "III", "IV", "V"})[RainbowCharmCatalog.clampTier(n)];
    }

    private static Definition def(int n, String string, Slot slot, Mechanic mechanic, PetSpecies petSpecies, int[] nArray, int n2, int n3) {
        return new Definition(n, string, slot, mechanic, petSpecies, nArray, n2, n3);
    }

    public static enum Slot {
        SURVIVAL,
        TACTICAL,
        EXPLORATION;

    }

    public static enum Mechanic {
        EMERGENCY_HEAL,
        SKILL_SEAL,
        CORROSION_POWER,
        PARALYSIS_DURATION,
        METAL_DEFENSE,
        ENEMY_PP_DRAIN,
        SELF_PP_REFUND,
        BATTLE_REVIVE,
        RARE_ENCOUNTER,
        PREVENT_CAPTURE_FLEE,
        ESCAPE_RETRY,
        EVASION;

    }

    public static final class Definition {
        public final int runtimeId;
        public final String stableKey;
        public final Slot slot;
        public final Mechanic mechanic;
        public final PetSpecies species;
        public final int badgeUnlock;
        public final int speciesBasicMaterial;
        private final int[] tierValues;

        private Definition(int n, String string, Slot slot, Mechanic mechanic, PetSpecies petSpecies, int[] nArray, int n2, int n3) {
            this.runtimeId = n;
            this.stableKey = string;
            this.slot = slot;
            this.mechanic = mechanic;
            this.species = petSpecies;
            this.tierValues = (int[])nArray.clone();
            this.badgeUnlock = n2;
            this.speciesBasicMaterial = n3;
        }

        public UnifiedItemRecord item() {
            return UnifiedItemCatalog.instance().requireActive(this.stableKey);
        }

        public int valueAtTier(int n) {
            return this.tierValues[RainbowCharmCatalog.clampTier(n)];
        }

        public boolean speciesRestricted() {
            return this.species != null;
        }
    }
}

