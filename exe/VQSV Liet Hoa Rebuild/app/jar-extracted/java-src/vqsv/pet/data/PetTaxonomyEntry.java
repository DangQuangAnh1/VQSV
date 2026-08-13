/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

import vqsv.pet.data.PetCombatElement;
import vqsv.pet.data.PetSpecies;

public final class PetTaxonomyEntry {
    public final int runtimeSpeciesId;
    public final String petKey;
    public final PetCombatElement combatElement;
    public final PetSpecies species;
    public final int speciesTraitId;
    public final String speciesTraitKey;
    public final String provenance;

    PetTaxonomyEntry(int n, String string, PetCombatElement petCombatElement, PetSpecies petSpecies, int n2, String string2, String string3) {
        this.runtimeSpeciesId = n;
        this.petKey = string;
        this.combatElement = petCombatElement;
        this.species = petSpecies;
        this.speciesTraitId = n2;
        this.speciesTraitKey = string2;
        this.provenance = string3;
    }
}

