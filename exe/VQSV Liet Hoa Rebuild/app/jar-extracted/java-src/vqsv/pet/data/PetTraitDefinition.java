/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

import vqsv.pet.data.PetSpecies;
import vqsv.pet.data.PetTraitPolarity;
import vqsv.pet.data.PetTraitSlotType;

public final class PetTraitDefinition {
    public final int runtimeId;
    public final String stableKey;
    public final PetTraitSlotType slotType;
    public final PetSpecies species;
    public final String name;
    public final PetTraitPolarity polarity;
    public final String description;
    public final String parametersJson;
    public final int rollWeight;
    public final boolean cleanseEligible;
    public final String provenance;

    PetTraitDefinition(int n, String string, PetTraitSlotType petTraitSlotType, PetSpecies petSpecies, String string2, PetTraitPolarity petTraitPolarity, String string3, String string4, int n2, boolean bl, String string5) {
        this.runtimeId = n;
        this.stableKey = string;
        this.slotType = petTraitSlotType;
        this.species = petSpecies;
        this.name = string2;
        this.polarity = petTraitPolarity;
        this.description = string3;
        this.parametersJson = string4;
        this.rollWeight = n2;
        this.cleanseEligible = bl;
        this.provenance = string5;
    }
}

