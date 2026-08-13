/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

public enum PetTraitPolarity {
    NEUTRAL("neutral"),
    BENEFICIAL("beneficial"),
    HARMFUL("harmful"),
    MIXED("mixed");

    public final String stableKey;

    private PetTraitPolarity(String string2) {
        this.stableKey = string2;
    }

    static PetTraitPolarity require(String string) {
        for (PetTraitPolarity petTraitPolarity : PetTraitPolarity.values()) {
            if (!petTraitPolarity.stableKey.equals(string)) continue;
            return petTraitPolarity;
        }
        throw new IllegalStateException("Unknown Pet trait polarity: " + string);
    }
}

