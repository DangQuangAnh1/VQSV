/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

public enum PetTraitProfileVersion {
    LEGACY_UNASSIGNED("legacy-unassigned"),
    UNIFIED_PET_TRAITS_V1("unified-pet-traits-v1"),
    UNIFIED_PET_TRAITS_V2("unified-pet-traits-v2");

    private final String token;

    private PetTraitProfileVersion(String string2) {
        this.token = string2;
    }

    public String token() {
        return this.token;
    }

    public boolean persistable() {
        return this != LEGACY_UNASSIGNED;
    }

    public static PetTraitProfileVersion parse(String string) {
        for (PetTraitProfileVersion petTraitProfileVersion : PetTraitProfileVersion.values()) {
            if (!petTraitProfileVersion.persistable() || !petTraitProfileVersion.token.equals(string)) continue;
            return petTraitProfileVersion;
        }
        throw new IllegalArgumentException("Unsupported Pet trait profile: " + string);
    }
}

