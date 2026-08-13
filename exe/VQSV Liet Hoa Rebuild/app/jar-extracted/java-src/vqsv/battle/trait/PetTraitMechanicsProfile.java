/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

public enum PetTraitMechanicsProfile {
    SOURCE_V1("source-v1", false),
    UNIFIED_PET_TRAITS_V1("unified-pet-traits-v1", true),
    UNIFIED_PET_TRAITS_V2("unified-pet-traits-v2", true);

    private final String token;
    private final boolean verificationEnabled;

    private PetTraitMechanicsProfile(String string2, boolean bl) {
        this.token = string2;
        this.verificationEnabled = bl;
    }

    public String token() {
        return this.token;
    }

    public boolean verificationEnabled() {
        return this.verificationEnabled;
    }

    public static PetTraitMechanicsProfile require(String string) {
        for (PetTraitMechanicsProfile petTraitMechanicsProfile : PetTraitMechanicsProfile.values()) {
            if (!petTraitMechanicsProfile.token.equals(string)) continue;
            return petTraitMechanicsProfile;
        }
        throw new IllegalArgumentException("Unknown Pet trait mechanics profile: " + string);
    }
}

