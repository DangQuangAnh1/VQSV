/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.util.HashMap;
import java.util.Map;

public final class UnifiedSkillRecord {
    public final int runtimeId;
    public final String stableKey;
    public final int sourceGameId;
    public final String name;
    public final String description;
    public final String combatElement;
    public final int combatElementId;
    public final String speciesAffinity;
    public final String combatCategory;
    public final String targetPattern;
    public final String effectTargetPattern;
    public final String battleFormat;
    public final String effectKey;
    public final int tier;
    public final int power;
    public final int pp;
    public final int statusChance;
    public final int targetSide;
    public final String mechanicsType;
    public final String status;
    public final int duration;
    public final int value;
    public final int cap;
    public final int chance;
    public final int conditionalPower;
    public final int secondaryValue;
    public final String secondaryStatus;
    public final int secondaryDuration;
    public final String secondaryStatusesJson;
    public final int minimumPower;
    public final int maximumPower;
    public final int heal;
    public final String balanceVersion;
    public final String mechanicsJson;
    public final String provenanceJson;

    UnifiedSkillRecord(String[] stringArray, Header header) {
        this.runtimeId = UnifiedSkillRecord.integer(stringArray, header, "runtime_id", -1);
        this.stableKey = UnifiedSkillRecord.text(stringArray, header, "skill_key");
        this.sourceGameId = UnifiedSkillRecord.integer(stringArray, header, "source_game_id", -1);
        this.name = UnifiedSkillRecord.text(stringArray, header, "name");
        this.description = UnifiedSkillRecord.text(stringArray, header, "description");
        this.combatElement = UnifiedSkillRecord.text(stringArray, header, "combat_element");
        this.combatElementId = UnifiedSkillRecord.elementId(this.combatElement);
        this.speciesAffinity = UnifiedSkillRecord.text(stringArray, header, "species_affinity");
        this.combatCategory = UnifiedSkillRecord.text(stringArray, header, "combat_category");
        this.targetPattern = UnifiedSkillRecord.text(stringArray, header, "target_pattern");
        this.effectTargetPattern = UnifiedSkillRecord.text(stringArray, header, "effect_target_pattern");
        this.battleFormat = UnifiedSkillRecord.text(stringArray, header, "battle_format");
        this.effectKey = UnifiedSkillRecord.text(stringArray, header, "effect_key");
        this.tier = UnifiedSkillRecord.integer(stringArray, header, "tier", 0);
        this.power = UnifiedSkillRecord.integer(stringArray, header, "power", 0);
        this.pp = UnifiedSkillRecord.integer(stringArray, header, "pp", 0);
        this.statusChance = UnifiedSkillRecord.integer(stringArray, header, "status_chance", -1);
        this.targetSide = UnifiedSkillRecord.integer(stringArray, header, "target_side", 0);
        this.mechanicsType = UnifiedSkillRecord.text(stringArray, header, "mechanics_type");
        this.status = UnifiedSkillRecord.text(stringArray, header, "status");
        this.duration = UnifiedSkillRecord.integer(stringArray, header, "duration", 0);
        this.value = UnifiedSkillRecord.integer(stringArray, header, "value", 0);
        this.cap = UnifiedSkillRecord.integer(stringArray, header, "cap", 0);
        this.chance = UnifiedSkillRecord.integer(stringArray, header, "chance", -1);
        this.conditionalPower = UnifiedSkillRecord.integer(stringArray, header, "conditional_power", -1);
        this.secondaryValue = UnifiedSkillRecord.integer(stringArray, header, "secondary_value", 0);
        this.secondaryStatus = UnifiedSkillRecord.text(stringArray, header, "secondary_status");
        this.secondaryDuration = UnifiedSkillRecord.integer(stringArray, header, "secondary_duration", 0);
        this.secondaryStatusesJson = UnifiedSkillRecord.text(stringArray, header, "secondary_statuses_json");
        this.minimumPower = UnifiedSkillRecord.integer(stringArray, header, "minimum_power", -1);
        this.maximumPower = UnifiedSkillRecord.integer(stringArray, header, "maximum_power", -1);
        this.heal = UnifiedSkillRecord.integer(stringArray, header, "heal", 0);
        this.balanceVersion = UnifiedSkillRecord.text(stringArray, header, "balance_version");
        this.mechanicsJson = UnifiedSkillRecord.text(stringArray, header, "mechanics_json");
        this.provenanceJson = UnifiedSkillRecord.text(stringArray, header, "provenance_json");
    }

    private static String text(String[] stringArray, Header header, String string) {
        String string2;
        int n = header.index(string);
        String string3 = string2 = n < stringArray.length ? stringArray[n] : "";
        if (string2.length() >= 2 && string2.charAt(0) == '\"' && string2.charAt(string2.length() - 1) == '\"') {
            return string2.substring(1, string2.length() - 1).replace("\"\"", "\"");
        }
        return string2;
    }

    private static int integer(String[] stringArray, Header header, String string, int n) {
        String string2 = UnifiedSkillRecord.text(stringArray, header, string);
        return string2.isEmpty() ? n : Integer.parseInt(string2);
    }

    private static int elementId(String string) {
        switch (string) {
            case "hoa": {
                return 0;
            }
            case "moc": {
                return 1;
            }
            case "tho": {
                return 2;
            }
            case "thuy": {
                return 3;
            }
            case "dien": {
                return 4;
            }
            case "quy": {
                return 5;
            }
            case "phong": {
                return 6;
            }
            case "": {
                return -1;
            }
        }
        throw new IllegalArgumentException("Unknown combat element " + string);
    }

    static final class Header {
        private final Map<String, Integer> indexes = new HashMap<String, Integer>();

        Header(String string) {
            String[] stringArray = string.split("\\t", -1);
            for (int i = 0; i < stringArray.length; ++i) {
                if (this.indexes.put(stringArray[i], i) == null) continue;
                throw new IllegalStateException("Duplicate TSV column " + stringArray[i]);
            }
        }

        int index(String string) {
            Integer n = this.indexes.get(string);
            if (n == null) {
                throw new IllegalStateException("Missing TSV column " + string);
            }
            return n;
        }
    }
}

