/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import vqsv.battle.trait.PetTraitMechanicsProfile;

public final class PetTraitRuntimeSelector {
    private PetTraitRuntimeSelector() {
    }

    public static PetTraitMechanicsProfile productionDefault() {
        return PetTraitMechanicsProfile.UNIFIED_PET_TRAITS_V2;
    }

    public static PetTraitMechanicsProfile verificationProfile(String string) {
        return PetTraitMechanicsProfile.require(string);
    }
}

