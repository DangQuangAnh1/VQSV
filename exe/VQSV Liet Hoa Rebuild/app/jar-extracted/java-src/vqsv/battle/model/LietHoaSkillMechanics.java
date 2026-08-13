/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import vqsv.battle.data.UnifiedLietHoaSkillCatalog;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.model.BattleUnit;

public final class LietHoaSkillMechanics {
    private LietHoaSkillMechanics() {
    }

    public static UnifiedSkillRecord record(int n) {
        return UnifiedLietHoaSkillCatalog.instance().byRuntimeId(n);
    }

    public static int resolvedPower(BattleUnit battleUnit, BattleUnit battleUnit2, int n) {
        UnifiedSkillRecord unifiedSkillRecord = LietHoaSkillMechanics.record(n);
        if (unifiedSkillRecord == null) {
            return 0;
        }
        int n2 = Math.max(0, unifiedSkillRecord.power);
        switch (unifiedSkillRecord.mechanicsType) {
            case "conditional_power": 
            case "consume_for_power": 
            case "status_or_power": {
                return LietHoaSkillMechanics.hasStatus(battleUnit2, unifiedSkillRecord.status) ? Math.max(n2, unifiedSkillRecord.conditionalPower) : n2;
            }
            case "missing_hp_power": {
                if (battleUnit2 == null) {
                    return n2;
                }
                int n3 = Math.max(0, (battleUnit2.maxHp() - battleUnit2.hp()) * 100 / Math.max(1, battleUnit2.maxHp()));
                int n4 = n3 * Math.max(0, unifiedSkillRecord.value) / 10;
                return Math.min(Math.max(n2, unifiedSkillRecord.conditionalPower), n2 + n4);
            }
            case "remove_buff_power": {
                return battleUnit2 != null && battleUnit2.activeStatusIds(0).length > 0 ? Math.max(n2, unifiedSkillRecord.conditionalPower) : n2;
            }
        }
        return n2;
    }

    public static int requestedPostDamageHealing(BattleUnit battleUnit, int n, boolean bl, int n2) {
        UnifiedSkillRecord unifiedSkillRecord = LietHoaSkillMechanics.record(n);
        if (unifiedSkillRecord == null || battleUnit == null || !bl) {
            return 0;
        }
        switch (unifiedSkillRecord.mechanicsType) {
            case "life_steal": {
                return Math.min(Math.max(0, n2) * Math.max(0, unifiedSkillRecord.value) / 100, battleUnit.maxHp() * Math.max(0, unifiedSkillRecord.cap) / 100);
            }
            case "chance_heal": {
                int n3 = battleUnit.sourceRandomPercent("unified.liet-hoa.skill." + n + ".chance-heal");
                return n3 < Math.max(0, Math.min(100, unifiedSkillRecord.chance)) ? battleUnit.maxHp() * Math.max(0, unifiedSkillRecord.value) / 100 : 0;
            }
        }
        return 0;
    }

    public static boolean ownsPostDamageHealing(int n) {
        UnifiedSkillRecord unifiedSkillRecord = LietHoaSkillMechanics.record(n);
        return unifiedSkillRecord != null && ("life_steal".equals(unifiedSkillRecord.mechanicsType) || "chance_heal".equals(unifiedSkillRecord.mechanicsType));
    }

    public static int targetBuffRemovalCount(int n) {
        UnifiedSkillRecord unifiedSkillRecord = LietHoaSkillMechanics.record(n);
        if (unifiedSkillRecord == null) {
            return 0;
        }
        return "remove_buff".equals(unifiedSkillRecord.mechanicsType) || "remove_buff_power".equals(unifiedSkillRecord.mechanicsType) ? 1 : 0;
    }

    public static int consumedTargetDebuffId(int n, BattleUnit battleUnit) {
        UnifiedSkillRecord unifiedSkillRecord = LietHoaSkillMechanics.record(n);
        if (unifiedSkillRecord == null || !"consume_for_power".equals(unifiedSkillRecord.mechanicsType) || !LietHoaSkillMechanics.hasStatus(battleUnit, unifiedSkillRecord.status)) {
            return -1;
        }
        if ("seeded_damage".equals(unifiedSkillRecord.status)) {
            return 0;
        }
        if ("dazed".equals(unifiedSkillRecord.status)) {
            return 1;
        }
        return -1;
    }

    public static int repeatChance(int n) {
        UnifiedSkillRecord unifiedSkillRecord = LietHoaSkillMechanics.record(n);
        return unifiedSkillRecord != null && "repeat_hit".equals(unifiedSkillRecord.mechanicsType) ? Math.max(0, Math.min(100, unifiedSkillRecord.chance)) : 0;
    }

    public static int repeatPowerPercent(int n) {
        UnifiedSkillRecord unifiedSkillRecord = LietHoaSkillMechanics.record(n);
        return unifiedSkillRecord != null && "repeat_hit".equals(unifiedSkillRecord.mechanicsType) ? Math.max(0, unifiedSkillRecord.value) : 0;
    }

    private static boolean hasStatus(BattleUnit battleUnit, String string) {
        if (battleUnit == null || string == null) {
            return false;
        }
        switch (string) {
            case "seeded_damage": {
                return battleUnit.hasDebuff(0);
            }
            case "dazed": {
                return battleUnit.hasDebuff(1);
            }
            case "entangled": {
                return battleUnit.hasDebuff(2);
            }
        }
        return false;
    }
}

