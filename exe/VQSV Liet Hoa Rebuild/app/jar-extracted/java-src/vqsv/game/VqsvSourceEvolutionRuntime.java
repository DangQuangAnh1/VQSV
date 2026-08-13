/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.model.PetBattleAdapter;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.pet.PetState;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.progression.EvolutionCandidate;
import vqsv.progression.EvolutionProgression;
import vqsv.progression.UnifiedEvolutionCatalog;
import vqsv.source.PetSourceAdapter;

final class VqsvSourceEvolutionRuntime {
    private static final int[] SOURCE_LEVELS = new int[]{12, 30, 5};

    private VqsvSourceEvolutionRuntime() {
    }

    static EvolutionCandidate noticeForPet(VqsvGameRuntime.Scene scene, int n) {
        return VqsvSourceEvolutionRuntime.noticeForPet(scene, n, null);
    }

    static EvolutionCandidate noticeForPet(VqsvGameRuntime.Scene scene, int n, EvolutionCandidate.Kind kind) {
        if (n < 0 || n >= scene.session.pets.roster.size()) {
            return null;
        }
        PetState petState = scene.session.pets.roster.get(n);
        return VqsvSourceEvolutionRuntime.noticeForSpecies(petState.speciesId, petState.level, kind);
    }

    static EvolutionCandidate noticeForSpecies(int n, int n2, EvolutionCandidate.Kind kind) {
        UnifiedEvolutionCatalog.Rule rule;
        if (UnifiedV4PetCatalog.isV4Species(n)) {
            UnifiedV4PetCatalog.EvolutionRule evolutionRule;
            UnifiedV4PetCatalog unifiedV4PetCatalog = UnifiedV4PetCatalog.instance();
            UnifiedV4PetCatalog.EvolutionRule evolutionRule2 = evolutionRule = kind == null ? VqsvSourceEvolutionRuntime.firstV4Rule(unifiedV4PetCatalog.evolutionsFrom(n)) : unifiedV4PetCatalog.evolutionFrom(n, kind);
            if (evolutionRule == null) {
                return null;
            }
            ArrayList<EvolutionCandidate.Ingredient> arrayList = new ArrayList<EvolutionCandidate.Ingredient>();
            for (UnifiedV4PetCatalog.Ingredient ingredient : evolutionRule.ingredients) {
                arrayList.add(new EvolutionCandidate.Ingredient(ingredient.itemKey, ingredient.runtimeMaterialId, ingredient.name, ingredient.quantity));
            }
            return new EvolutionCandidate(n, n2, evolutionRule.toSpeciesId, evolutionRule.kind == EvolutionCandidate.Kind.MUTATION ? 3 : 1, evolutionRule.kind, evolutionRule.requiredLevel, evolutionRule.stableKey, arrayList);
        }
        UnifiedEvolutionCatalog unifiedEvolutionCatalog = UnifiedEvolutionCatalog.instance();
        UnifiedEvolutionCatalog.Rule rule2 = rule = kind == null ? VqsvSourceEvolutionRuntime.firstRule(unifiedEvolutionCatalog.evolutionsFrom(n)) : unifiedEvolutionCatalog.evolutionFrom(n, kind);
        if (rule == null) {
            return null;
        }
        ArrayList<EvolutionCandidate.Ingredient> arrayList = new ArrayList<EvolutionCandidate.Ingredient>();
        for (UnifiedEvolutionCatalog.Ingredient ingredient : rule.ingredients) {
            arrayList.add(new EvolutionCandidate.Ingredient(ingredient.itemKey, ingredient.runtimeMaterialId, ingredient.name, ingredient.quantity));
        }
        return new EvolutionCandidate(n, n2, rule.toSpeciesId, rule.kind == EvolutionCandidate.Kind.MUTATION ? 3 : 1, rule.kind, rule.requiredLevel, rule.stableKey, arrayList);
    }

    static int[] visibleStats(VqsvGameRuntime.Scene scene, PetState petState) {
        if (petState == null) {
            return new int[]{0, 0, 0, 0};
        }
        BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(petState, (byte)0, scene.session.progression.badges);
        return battleUnit.sourceVisibleStats();
    }

    static int[] targetVisibleStats(VqsvGameRuntime.Scene scene, PetState petState, int n) {
        if (petState == null || n < 0) {
            return new int[]{0, 0, 0, 0};
        }
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        int n2 = battleSpeciesRow == null ? petState.quality : battleSpeciesRow.defaultQuality();
        int n3 = EvolutionProgression.evolvedQuality(petState.quality, n2);
        PetState petState2 = PetSourceAdapter.createWithPhysicalTrait(petState.slot, n, petState.level, n3, petState.nature, petState.physicalTraitId, -1, -1);
        BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(petState2, (byte)0, scene.session.progression.badges);
        return battleUnit.sourceVisibleStats();
    }

    static String materialName(EvolutionCandidate evolutionCandidate) {
        if (evolutionCandidate == null || evolutionCandidate.materialId < 0) {
            return "";
        }
        UnifiedEvolutionCatalog.MaterialSource materialSource = UnifiedEvolutionCatalog.instance().materialSource(evolutionCandidate.materialId);
        if (materialSource != null) {
            return materialSource.name;
        }
        for (UnifiedV4PetCatalog.EvolutionRule evolutionRule : UnifiedV4PetCatalog.instance().evolutionsFrom(evolutionCandidate.currentSpeciesId)) {
            for (UnifiedV4PetCatalog.Ingredient ingredient : evolutionRule.ingredients) {
                if (ingredient.runtimeMaterialId != evolutionCandidate.materialId) continue;
                return ingredient.name;
            }
        }
        return VqsvSourceOps.sourceMaterialName(evolutionCandidate.materialId);
    }

    static String materialSummary(EvolutionCandidate evolutionCandidate) {
        if (evolutionCandidate == null || evolutionCandidate.ingredients.isEmpty()) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (EvolutionCandidate.Ingredient ingredient : evolutionCandidate.ingredients) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(" + ");
            }
            stringBuilder.append(ingredient.name.isEmpty() ? VqsvSourceOps.sourceMaterialName(ingredient.materialId) : ingredient.name).append(" x").append(ingredient.quantity);
        }
        return stringBuilder.toString();
    }

    static String materialCountSummary(VqsvGameRuntime.Scene scene, EvolutionCandidate evolutionCandidate) {
        if (evolutionCandidate == null || evolutionCandidate.ingredients.isEmpty()) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (EvolutionCandidate.Ingredient ingredient : evolutionCandidate.ingredients) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append("; ");
            }
            stringBuilder.append(VqsvSourceEvolutionRuntime.materialCount(scene, ingredient.materialId)).append('/').append(ingredient.quantity);
        }
        return stringBuilder.toString();
    }

    static int materialCount(VqsvGameRuntime.Scene scene, int n) {
        return VqsvSourceOps.sourceMaterialCount(scene, n) + VqsvSourceOps.sourceMaterialCount(scene, VqsvSourceOps.sourceHeldTableMaterialInventoryId(n));
    }

    static void consumeMaterial(VqsvGameRuntime.Scene scene, int n, int n2) {
        int n3;
        int n4 = VqsvSourceOps.sourceHeldTableMaterialInventoryId(n);
        int n5 = VqsvSourceOps.sourceMaterialCount(scene, n4);
        int n6 = Math.min(Math.max(0, n2), n5);
        if (n6 > 0) {
            VqsvSourceOps.sourceRemoveMaterial(scene, n4, n6);
        }
        if ((n3 = n2 - n6) > 0) {
            VqsvSourceOps.sourceRemoveMaterial(scene, n, n3);
        }
    }

    static boolean consumeMaterials(VqsvGameRuntime.Scene scene, EvolutionCandidate evolutionCandidate) {
        if (evolutionCandidate == null || evolutionCandidate.ingredients.isEmpty()) {
            return false;
        }
        Map<Integer, Integer> map = VqsvSourceEvolutionRuntime.aggregateIngredients(evolutionCandidate);
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (VqsvSourceEvolutionRuntime.materialCount(scene, entry.getKey()) >= entry.getValue()) continue;
            return false;
        }
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            VqsvSourceEvolutionRuntime.consumeMaterial(scene, entry.getKey(), entry.getValue());
        }
        return true;
    }

    static void mutatePet(VqsvGameRuntime.Scene scene, int n, EvolutionCandidate evolutionCandidate) {
        if (evolutionCandidate == null || n < 0 || n >= scene.session.pets.roster.size()) {
            return;
        }
        PetState petState = scene.session.pets.roster.get(n);
        int n2 = petState.experience;
        int n3 = petState.quality;
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(evolutionCandidate.targetSpeciesId);
        int n4 = battleSpeciesRow == null ? -1 : battleSpeciesRow.spriteId;
        int n5 = battleSpeciesRow == null ? petState.quality : battleSpeciesRow.defaultQuality();
        int n6 = EvolutionProgression.evolvedQuality(petState.quality, n5);
        PetState petState2 = PetSourceAdapter.createWithPhysicalTrait(petState.slot, evolutionCandidate.targetSpeciesId, petState.level, n6, petState.nature, petState.physicalTraitId, -1, -1);
        petState2.heldEquipmentId = petState.heldEquipmentId;
        petState2.battleSideFlag = petState.battleSideFlag;
        petState2.sourceSpecialUseId = petState.sourceSpecialUseId;
        BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(petState2, (byte)0, scene.session.progression.badges);
        int n7 = battleUnit.maxHp();
        scene.session.progression.evolution.apply(petState, evolutionCandidate, n7, n4, n5);
        scene.session.progression.collection.markCollected(evolutionCandidate.targetSpeciesId);
        scene.session.story.trace().add("PORTED/PARTIAL game.h.bh mutate pet index=" + n + " species=" + evolutionCandidate.currentSpeciesId + "->" + evolutionCandidate.targetSpeciesId + " visual=" + n4 + " quality=" + n3 + "->" + petState.quality + " targetDefaultQuality=" + n5 + " hp=" + petState.currentHp + " expPreserved=" + n2);
    }

    static EvolutionCandidate.Kind sourceEvolutionKind(int n) {
        if (n == 1 || n == 2) {
            return EvolutionCandidate.Kind.EVOLUTION;
        }
        if (n == 3) {
            return EvolutionCandidate.Kind.MUTATION;
        }
        return EvolutionCandidate.Kind.NONE;
    }

    static int sourceEvolutionRequiredLevel(int n) {
        int n2 = n - 1;
        if (n2 < 0 || n2 >= SOURCE_LEVELS.length) {
            return Integer.MAX_VALUE;
        }
        return SOURCE_LEVELS[n2];
    }

    private static Map<Integer, Integer> aggregateIngredients(EvolutionCandidate evolutionCandidate) {
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        for (EvolutionCandidate.Ingredient ingredient : evolutionCandidate.ingredients) {
            linkedHashMap.merge(ingredient.materialId, ingredient.quantity, Integer::sum);
        }
        return linkedHashMap;
    }

    private static UnifiedEvolutionCatalog.Rule firstRule(List<UnifiedEvolutionCatalog.Rule> list) {
        for (UnifiedEvolutionCatalog.Rule rule : list) {
            if (rule.kind != EvolutionCandidate.Kind.EVOLUTION) continue;
            return rule;
        }
        return list.isEmpty() ? null : list.get(0);
    }

    private static UnifiedV4PetCatalog.EvolutionRule firstV4Rule(List<UnifiedV4PetCatalog.EvolutionRule> list) {
        for (UnifiedV4PetCatalog.EvolutionRule evolutionRule : list) {
            if (evolutionRule.kind != EvolutionCandidate.Kind.EVOLUTION) continue;
            return evolutionRule;
        }
        return list.isEmpty() ? null : list.get(0);
    }
}

