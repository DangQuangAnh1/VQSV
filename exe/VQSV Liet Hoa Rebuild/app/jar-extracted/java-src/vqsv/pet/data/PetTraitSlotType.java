/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

public enum PetTraitSlotType {
    PHYSICAL("physical"),
    SPECIES("species");

    public final String stableKey;

    private PetTraitSlotType(String string2) {
        this.stableKey = string2;
    }

    static PetTraitSlotType require(String string) {
        for (PetTraitSlotType petTraitSlotType : PetTraitSlotType.values()) {
            if (!petTraitSlotType.stableKey.equals(string)) continue;
            return petTraitSlotType;
        }
        throw new IllegalStateException("Unknown Pet trait slot type: " + string);
    }
}

