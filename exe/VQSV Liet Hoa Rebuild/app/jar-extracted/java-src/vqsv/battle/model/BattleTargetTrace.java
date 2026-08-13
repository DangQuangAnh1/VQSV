/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.Arrays;
import java.util.List;
import vqsv.battle.model.BattleUnit;

public final class BattleTargetTrace {
    private static final String PROPERTY = "vqsv.targetTrace";

    private BattleTargetTrace() {
    }

    public static void emit(List<String> list, String string, int n, int n2, int n3, BattleUnit battleUnit, BattleUnit battleUnit2, BattleUnit battleUnit3, boolean bl) {
        if (!Boolean.parseBoolean(System.getProperty(PROPERTY, "false"))) {
            return;
        }
        String string2 = BattleTargetTrace.format(string, n, n2, n3, battleUnit, battleUnit2, battleUnit3, bl);
        System.out.println(string2);
        if (list != null) {
            list.add(string2);
        }
    }

    public static String format(String string, int n, int n2, int n3, BattleUnit battleUnit, BattleUnit battleUnit2, BattleUnit battleUnit3, boolean bl) {
        return "[TARGET-TRACE] stage=" + BattleTargetTrace.safe(string) + " turn=" + n + " skill=" + n2 + " effect=" + n3 + " backfire=" + bl + " actor=" + BattleTargetTrace.unit(battleUnit) + " declared=" + BattleTargetTrace.unit(battleUnit2) + " receiver=" + BattleTargetTrace.unit(battleUnit3) + " actorPointer=" + BattleTargetTrace.unit(battleUnit == null ? null : battleUnit.target) + " actorSelectedSlot=" + (battleUnit == null ? (byte)-1 : (byte)battleUnit.selectedTargetSlot) + " actorDebuffs=" + BattleTargetTrace.statuses(battleUnit, 1) + " declaredDebuffs=" + BattleTargetTrace.statuses(battleUnit2, 1);
    }

    private static String unit(BattleUnit battleUnit) {
        if (battleUnit == null) {
            return "null";
        }
        return "{species=" + battleUnit.speciesId + ",side=" + battleUnit.ownerSide + ",slot=" + battleUnit.formationSlot + ",hp=" + battleUnit.hp() + "}";
    }

    private static String statuses(BattleUnit battleUnit, int n) {
        return battleUnit == null ? "[]" : Arrays.toString(battleUnit.activeStatusIds(n));
    }

    private static String safe(String string) {
        return string == null || string.isBlank() ? "UNKNOWN" : string.replace(' ', '_');
    }
}

