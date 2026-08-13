/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

public enum PetStatProfileVersion {
    SOURCE_V1("source-v1"),
    UNIFIED_PET_GROWTH_V2("unified-pet-growth-v2"),
    UNIFIED_PET_GROWTH_V3("unified-pet-growth-v3"),
    UNIFIED_PET_GROWTH_V4("unified-pet-growth-v4"),
    UNIFIED_PET_GROWTH_V5("unified-pet-growth-v5");

    public static final String RUNTIME_PROPERTY = "vqsv.petStatProfile";
    public static final String RUNTIME_ENVIRONMENT = "VQSV_PET_STAT_PROFILE";
    public static final PetStatProfileVersion DEFAULT;
    private final String runtimeToken;

    private PetStatProfileVersion(String string2) {
        this.runtimeToken = string2;
    }

    public String runtimeToken() {
        return this.runtimeToken;
    }

    public static PetStatProfileVersion runtimeSelection() {
        String string = System.getProperty(RUNTIME_PROPERTY);
        if (string == null || string.isBlank()) {
            string = System.getenv(RUNTIME_ENVIRONMENT);
        }
        if (string == null || string.isBlank()) {
            return DEFAULT;
        }
        return PetStatProfileVersion.parse(string);
    }

    public static PetStatProfileVersion parse(String string) {
        String string2 = string == null ? "" : string.trim();
        for (PetStatProfileVersion petStatProfileVersion : PetStatProfileVersion.values()) {
            if (!petStatProfileVersion.runtimeToken.equalsIgnoreCase(string2) && !petStatProfileVersion.name().equalsIgnoreCase(string2)) continue;
            return petStatProfileVersion;
        }
        throw new IllegalArgumentException("Unsupported Pet stat profile '" + string + "'. Expected source-v1, unified-pet-growth-v2, unified-pet-growth-v3, unified-pet-growth-v4, or unified-pet-growth-v5.");
    }

    static {
        DEFAULT = UNIFIED_PET_GROWTH_V5;
    }
}

