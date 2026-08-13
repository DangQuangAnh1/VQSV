/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;
import vqsv.pet.PetQuality;
import vqsv.pet.PetState;
import vqsv.progression.EvolutionCandidate;

public final class EvolutionProgression {
    public final List<EvolutionCandidate> queue = new ArrayList<EvolutionCandidate>();
    public final int[] selection = new int[]{-1, -1};

    public void clearQueue() {
        this.queue.clear();
        this.selection[0] = -1;
        this.selection[1] = -1;
    }

    public boolean enqueueIfEligible(EvolutionCandidate evolutionCandidate, boolean bl) {
        if (evolutionCandidate == null || !evolutionCandidate.available() || evolutionCandidate.currentLevel < evolutionCandidate.requiredLevel) {
            return false;
        }
        this.queue.add(evolutionCandidate);
        if (bl || this.selection[0] == -1) {
            this.selection[0] = evolutionCandidate.currentLevel;
            this.selection[1] = evolutionCandidate.currentSpeciesId;
        }
        return true;
    }

    public ConfirmOutcome confirm(EvolutionCandidate evolutionCandidate, int n, int n2) {
        if (evolutionCandidate == null || !evolutionCandidate.available()) {
            return ConfirmOutcome.NO_TARGET;
        }
        if (n < evolutionCandidate.requiredLevel) {
            return ConfirmOutcome.LEVEL_TOO_LOW;
        }
        if (n2 < evolutionCandidate.materialNeed) {
            return ConfirmOutcome.MATERIAL_TOO_LOW;
        }
        return ConfirmOutcome.READY;
    }

    public ConfirmOutcome confirm(EvolutionCandidate evolutionCandidate, int n, IntUnaryOperator intUnaryOperator) {
        if (evolutionCandidate == null || !evolutionCandidate.available()) {
            return ConfirmOutcome.NO_TARGET;
        }
        if (n < evolutionCandidate.requiredLevel) {
            return ConfirmOutcome.LEVEL_TOO_LOW;
        }
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        for (EvolutionCandidate.Ingredient object : evolutionCandidate.ingredients) {
            linkedHashMap.merge(object.materialId, object.quantity, Integer::sum);
        }
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            if (intUnaryOperator.applyAsInt((Integer)entry.getKey()) >= (Integer)entry.getValue()) continue;
            return ConfirmOutcome.MATERIAL_TOO_LOW;
        }
        return ConfirmOutcome.READY;
    }

    public void apply(PetState petState, EvolutionCandidate evolutionCandidate, int n, int n2, int n3) {
        if (petState == null || evolutionCandidate == null || !evolutionCandidate.available()) {
            return;
        }
        petState.quality = EvolutionProgression.evolvedQuality(petState.quality, n3);
        petState.speciesId = evolutionCandidate.targetSpeciesId;
        petState.currentHp = Math.max(1, n);
        petState.visualSpriteId = n2;
        ++petState.refreshCount;
    }

    public static int evolvedQuality(int n, int n2) {
        int n3 = PetQuality.resolve(n2, 3);
        return PetQuality.valid(n) ? Math.max(n, n3) : n3;
    }

    public static enum ConfirmOutcome {
        NO_TARGET,
        LEVEL_TOO_LOW,
        MATERIAL_TOO_LOW,
        READY;

    }
}

