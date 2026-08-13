/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public final class UnifiedWorldAcquisitionProfile {
    public static final String SYSTEM_PROPERTY = "vqsv.world.acquisition.profile";
    public static final String SOURCE_V1 = "source-v1";
    public static final String UNIFIED_V1 = "unified-world-acquisition-v1";

    private UnifiedWorldAcquisitionProfile() {
    }

    public static String selected() {
        String string = System.getProperty(SYSTEM_PROPERTY, UNIFIED_V1).trim();
        if (SOURCE_V1.equals(string) || UNIFIED_V1.equals(string)) {
            return string;
        }
        throw new IllegalStateException("Unsupported world acquisition profile " + string);
    }

    public static boolean unifiedEnabled() {
        return UNIFIED_V1.equals(UnifiedWorldAcquisitionProfile.selected());
    }
}

