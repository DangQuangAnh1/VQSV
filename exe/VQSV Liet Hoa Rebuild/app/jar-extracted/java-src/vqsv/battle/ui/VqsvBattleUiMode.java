/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public enum VqsvBattleUiMode {
    BATTLE("battle"),
    CATCH_ANIM("catch_anim"),
    CHOICE("choice"),
    CHOICE_SKILL("choiceskill"),
    COMMAND("command"),
    LEVEL_UP("levelup"),
    NPC_ENEMY("npcEnemy"),
    PET_STATE("petstate"),
    SHOP_BUY("shopbuy"),
    SHOP_CONFIRM("shopconfirm"),
    SKILL("skill"),
    SMS_INFO("smsinfo"),
    TARGET("target"),
    WARNING("warning");

    private final String legacyId;

    private VqsvBattleUiMode(String string2) {
        this.legacyId = string2;
    }

    public String legacyId() {
        return this.legacyId;
    }

    public String toString() {
        return this.legacyId;
    }
}

