/*
 * Decompiled with CFR 0.152.
 */
package vqsv.integrity;

import vqsv.pet.PetState;
import vqsv.source.PetSourceAdapter;

public final class OfficialStarterPetDefinition {
    private OfficialStarterPetDefinition() {
    }

    public static PetState create() {
        StarterConfig starterConfig = OfficialStarterPetDefinition.config();
        return PetSourceAdapter.create(starterConfig.slot(), starterConfig.speciesId(), starterConfig.level(), starterConfig.quality(), starterConfig.nature(), starterConfig.skillA(), starterConfig.skillB());
    }

    static StarterConfig config() {
        return new StarterConfig(0, 68, 7, 2, 2, 40, 45);
    }

    record StarterConfig(int slot, int speciesId, int level, int quality, int nature, int skillA, int skillB) {
    }
}

