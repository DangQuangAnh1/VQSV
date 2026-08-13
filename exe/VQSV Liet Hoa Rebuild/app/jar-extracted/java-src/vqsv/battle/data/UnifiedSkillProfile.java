/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

public final class UnifiedSkillProfile {
    public static final String SYSTEM_PROPERTY = "vqsv.skill.profile";
    public static final String ENVIRONMENT = "VQSV_SKILL_PROFILE";
    public static final String SOURCE_V1 = "source-v1";
    public static final String UNIFIED_V5 = "unified-v5";

    private UnifiedSkillProfile() {
    }

    public static boolean unifiedEnabled() {
        String string = System.getProperty(SYSTEM_PROPERTY);
        if (string == null || string.trim().isEmpty()) {
            string = System.getenv(ENVIRONMENT);
        }
        if (string == null || string.trim().isEmpty()) {
            return true;
        }
        if (UNIFIED_V5.equals(string = string.trim())) {
            return true;
        }
        if (SOURCE_V1.equals(string)) {
            return false;
        }
        throw new IllegalArgumentException("Unsupported Skill profile '" + string + "'. Expected source-v1 or unified-v5.");
    }
}

