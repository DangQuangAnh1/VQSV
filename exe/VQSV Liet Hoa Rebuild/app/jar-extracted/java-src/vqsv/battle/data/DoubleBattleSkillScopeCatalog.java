/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.UnifiedSkillRecord;

public final class DoubleBattleSkillScopeCatalog {
    public static final String VERSION = "double-skill-scopes-v1";
    public static final String PROVENANCE = "unified_design";
    private static final Set<String> ALL_ENEMIES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList("LH-SKILL-08", "LH-SKILL-18", "LH-SKILL-28", "LH-SKILL-38", "LH-SKILL-47", "LH-SKILL-55", "LH-SKILL-67", "CV-SKILL-04", "CV-SKILL-09", "CV-SKILL-14", "CV-SKILL-19", "CV-SKILL-22", "CV-SKILL-29", "CV-SKILL-30", "V4-SKILL-04", "V4-SKILL-09", "V4-SKILL-14", "V4-SKILL-19", "V4-SKILL-22", "V4-SKILL-29", "V4-SKILL-30")));
    private static final Set<String> ALL_ALLIES = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList("LH-SKILL-15", "LH-SKILL-24", "LH-SKILL-25", "CV-SKILL-27", "CV-SKILL-28", "V4-SKILL-27", "V4-SKILL-28")));

    private DoubleBattleSkillScopeCatalog() {
    }

    public static Scope scope(BattleSkillRow battleSkillRow) {
        if (battleSkillRow == null) {
            return Scope.SINGLE;
        }
        UnifiedSkillRecord unifiedSkillRecord = battleSkillRow.approvedBalance;
        if (unifiedSkillRecord != null) {
            if (unifiedSkillRecord.targetPattern.contains("all_enemies")) {
                return Scope.ALL_ENEMIES;
            }
            if (unifiedSkillRecord.targetPattern.contains("all_allies")) {
                return Scope.ALL_ALLIES;
            }
        }
        if (ALL_ENEMIES.contains(battleSkillRow.stableKey)) {
            return Scope.ALL_ENEMIES;
        }
        if (ALL_ALLIES.contains(battleSkillRow.stableKey)) {
            return Scope.ALL_ALLIES;
        }
        return Scope.SINGLE;
    }

    public static int powerScalePercent(Scope scope, BattleSkillRow battleSkillRow) {
        return scope == Scope.ALL_ENEMIES && battleSkillRow != null && battleSkillRow.powerPercent > 0 ? 75 : 100;
    }

    public static Set<String> allEnemyKeys() {
        return ALL_ENEMIES;
    }

    public static Set<String> allAllyKeys() {
        return ALL_ALLIES;
    }

    public static enum Scope {
        SINGLE,
        ALL_ENEMIES,
        ALL_ALLIES;

    }
}

