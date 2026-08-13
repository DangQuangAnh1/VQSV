/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import vqsv.battle.trait.PetTraitHook;
import vqsv.battle.trait.PetTraitMechanicFamily;
import vqsv.battle.trait.PetTraitMechanicParameters;
import vqsv.pet.data.PetTraitSlotType;

public final class PetTraitMechanicSpec {
    public final String stableKey;
    public final int runtimeId;
    public final PetTraitSlotType slotType;
    public final PetTraitMechanicFamily family;
    public final String parameterSchema;
    public final PetTraitMechanicParameters parameters;
    public final String parametersJson;
    public final String provenance;
    private final Set<PetTraitHook> hooks;

    PetTraitMechanicSpec(String string, int n, PetTraitSlotType petTraitSlotType, PetTraitMechanicFamily petTraitMechanicFamily, EnumSet<PetTraitHook> enumSet, String string2, PetTraitMechanicParameters petTraitMechanicParameters, String string3, String string4) {
        this.stableKey = string;
        this.runtimeId = n;
        this.slotType = petTraitSlotType;
        this.family = petTraitMechanicFamily;
        this.hooks = Collections.unmodifiableSet(EnumSet.copyOf(enumSet));
        this.parameterSchema = string2;
        this.parameters = petTraitMechanicParameters;
        this.parametersJson = string3;
        this.provenance = string4;
    }

    public boolean hasHook(PetTraitHook petTraitHook) {
        return this.hooks.contains((Object)petTraitHook);
    }

    public Set<PetTraitHook> hooks() {
        return this.hooks;
    }
}

