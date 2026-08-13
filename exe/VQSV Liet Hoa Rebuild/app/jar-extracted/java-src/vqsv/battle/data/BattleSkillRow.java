/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import vqsv.battle.data.UnifiedLietHoaSkillCatalog;
import vqsv.battle.data.UnifiedSkillProfile;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.data.VqsvBattleTables;

public final class BattleSkillRow {
    public final int id;
    public final int elementFamily;
    public final int nameTextId;
    public final int descriptionTextId;
    public final int powerPercent;
    public final int learnTier;
    public final int ppMax;
    public final int effectMode;
    public final int effectId;
    public final int chanceOrParam;
    public final int targetSide;
    public final String stableKey;
    public final UnifiedSkillRecord unified;
    public final UnifiedSkillRecord approvedBalance;
    private final VqsvBattleTables tables;
    private final String nameOverride;
    private final String descriptionOverride;

    BattleSkillRow(VqsvBattleTables vqsvBattleTables, int n, short[] sArray) {
        UnifiedSkillRecord unifiedSkillRecord = UnifiedSkillProfile.unifiedEnabled() ? UnifiedLietHoaSkillCatalog.instance().byRuntimeId(n) : null;
        this.tables = vqsvBattleTables;
        this.id = n;
        this.elementFamily = VqsvBattleTables.get(sArray, 0, -1);
        this.nameTextId = VqsvBattleTables.get(sArray, 1, -1);
        this.descriptionTextId = VqsvBattleTables.get(sArray, 2, -1);
        this.powerPercent = unifiedSkillRecord == null ? VqsvBattleTables.get(sArray, 3, 0) : unifiedSkillRecord.power;
        this.learnTier = unifiedSkillRecord == null ? VqsvBattleTables.get(sArray, 4, 0) : unifiedSkillRecord.tier;
        this.ppMax = unifiedSkillRecord == null ? VqsvBattleTables.get(sArray, 5, 0) : unifiedSkillRecord.pp;
        this.effectMode = VqsvBattleTables.get(sArray, 6, 0);
        this.effectId = VqsvBattleTables.get(sArray, 7, -1);
        this.chanceOrParam = VqsvBattleTables.get(sArray, 8, -1);
        this.targetSide = VqsvBattleTables.get(sArray, 9, 0);
        this.stableKey = String.format("LH-SKILL-%02d", n);
        this.unified = null;
        this.approvedBalance = unifiedSkillRecord;
        this.nameOverride = unifiedSkillRecord == null ? null : unifiedSkillRecord.name;
        this.descriptionOverride = unifiedSkillRecord == null ? null : unifiedSkillRecord.description;
    }

    BattleSkillRow(VqsvBattleTables vqsvBattleTables, UnifiedSkillRecord unifiedSkillRecord) {
        this.tables = vqsvBattleTables;
        this.id = unifiedSkillRecord.runtimeId;
        this.elementFamily = unifiedSkillRecord.combatElementId;
        this.nameTextId = -1;
        this.descriptionTextId = -1;
        this.powerPercent = unifiedSkillRecord.power;
        this.learnTier = unifiedSkillRecord.tier;
        this.ppMax = unifiedSkillRecord.pp;
        this.effectMode = 0;
        this.effectId = -1;
        this.chanceOrParam = unifiedSkillRecord.statusChance;
        this.targetSide = unifiedSkillRecord.targetSide;
        this.stableKey = unifiedSkillRecord.stableKey;
        this.unified = unifiedSkillRecord;
        this.approvedBalance = unifiedSkillRecord;
        this.nameOverride = unifiedSkillRecord.name;
        this.descriptionOverride = unifiedSkillRecord.description;
    }

    public String name(String string) {
        if (this.nameOverride != null && !this.nameOverride.isEmpty()) {
            return this.nameOverride;
        }
        return this.tables.text(this.nameTextId, string);
    }

    public String description(String string) {
        if (this.descriptionOverride != null && !this.descriptionOverride.isEmpty()) {
            return this.descriptionOverride;
        }
        return this.tables.text(this.descriptionTextId, string);
    }

    public boolean unifiedV5() {
        return this.unified != null;
    }

    public boolean lietHoaUnifiedV5() {
        return this.unified == null && this.approvedBalance != null;
    }
}

