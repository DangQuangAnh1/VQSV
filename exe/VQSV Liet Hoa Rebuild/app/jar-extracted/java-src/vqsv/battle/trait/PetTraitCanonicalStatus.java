/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

public enum PetTraitCanonicalStatus {
    BURN("burn"),
    CORROSION("corrosion"),
    POISON("poison"),
    PARALYSIS("paralysis"),
    PETRIFICATION("petrification"),
    BIND("bind"),
    ACCURACY_DOWN("accuracy_down"),
    STRENGTH_DOWN("strength_down"),
    DEFENSE_DOWN("defense_down"),
    AGILITY_DOWN("agility_down");

    public final String stableKey;

    private PetTraitCanonicalStatus(String string2) {
        this.stableKey = string2;
    }

    public static PetTraitCanonicalStatus fromStableKey(String string) {
        String string2 = PetTraitCanonicalStatus.normalizeStableKey(string);
        for (PetTraitCanonicalStatus petTraitCanonicalStatus : PetTraitCanonicalStatus.values()) {
            if (!petTraitCanonicalStatus.stableKey.equals(string2)) continue;
            return petTraitCanonicalStatus;
        }
        return null;
    }

    public static String normalizeStableKey(String string) {
        if (string == null) {
            return "";
        }
        switch (string) {
            case "petrified": {
                return PetTraitCanonicalStatus.PETRIFICATION.stableKey;
            }
            case "bound": {
                return PetTraitCanonicalStatus.BIND.stableKey;
            }
            case "damage_down": {
                return PetTraitCanonicalStatus.STRENGTH_DOWN.stableKey;
            }
        }
        return string;
    }

    public boolean isStatDebuff() {
        return this == STRENGTH_DOWN || this == DEFENSE_DOWN || this == AGILITY_DOWN;
    }
}

