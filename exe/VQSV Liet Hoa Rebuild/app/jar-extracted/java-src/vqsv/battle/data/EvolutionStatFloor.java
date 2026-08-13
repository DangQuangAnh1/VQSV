/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.progression.UnifiedEvolutionCatalog;

public final class EvolutionStatFloor {
    private static final int SPECIES_COUNT = 202;
    private static final int[][] ANCESTORS = EvolutionStatFloor.buildAncestors();

    private EvolutionStatFloor() {
    }

    static int apply(VqsvBattleTables vqsvBattleTables, int n, int n2, int n3, int n4, int n5) {
        if (vqsvBattleTables.petStatProfileVersion() != PetStatProfileVersion.UNIFIED_PET_GROWTH_V5) {
            return n5;
        }
        if (UnifiedV4PetCatalog.isV4Species(n)) {
            return n5;
        }
        if (n < 0 || n >= ANCESTORS.length) {
            throw new IllegalArgumentException("Evolution stat floor has no runtime species ID " + n);
        }
        int n6 = n5;
        for (int n7 : ANCESTORS[n]) {
            BattleSpeciesRow battleSpeciesRow = vqsvBattleTables.species(n7);
            if (battleSpeciesRow == null || !battleSpeciesRow.validForBattle()) {
                throw new IllegalStateException("Evolution ancestor has no battle row: " + n7);
            }
            n6 = Math.max(n6, battleSpeciesRow.rawStat(n2, n3, n4));
        }
        return n6;
    }

    static int ancestorCount(int n) {
        return n < 0 || n >= ANCESTORS.length ? 0 : ANCESTORS[n].length;
    }

    public static int[] ancestors(int n) {
        return n < 0 || n >= ANCESTORS.length ? new int[]{} : (int[])ANCESTORS[n].clone();
    }

    private static int[][] buildAncestors() {
        LinkedHashMap<Integer, List<Integer>> linkedHashMap = new LinkedHashMap<Integer, List<Integer>>();
        for (UnifiedEvolutionCatalog.Rule rule : UnifiedEvolutionCatalog.instance().rules()) {
            linkedHashMap.computeIfAbsent(rule.toSpeciesId, n -> new ArrayList()).add(rule.fromSpeciesId);
        }
        Object object = new int[202][];
        for (int i = 0; i < 202; ++i) {
            LinkedHashSet<Integer> linkedHashSet = new LinkedHashSet<Integer>();
            EvolutionStatFloor.collectAncestors(i, linkedHashMap, linkedHashSet, new ArrayDeque<Integer>());
            object[i] = linkedHashSet.stream().mapToInt(Integer::intValue).toArray();
        }
        return object;
    }

    private static void collectAncestors(int n, Map<Integer, List<Integer>> map, Set<Integer> set, ArrayDeque<Integer> arrayDeque) {
        if (arrayDeque.contains(n)) {
            throw new IllegalStateException("Cycle in unified evolution topology: " + String.valueOf(arrayDeque) + " -> " + n);
        }
        arrayDeque.addLast(n);
        Iterator iterator = map.getOrDefault(n, Collections.emptyList()).iterator();
        while (iterator.hasNext()) {
            int n2 = (Integer)iterator.next();
            EvolutionStatFloor.collectAncestors(n2, map, set, arrayDeque);
            set.add(n2);
        }
        arrayDeque.removeLast();
    }
}

