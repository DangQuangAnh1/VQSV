/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

public final class BattleAiCampaignTelemetry {
    public static final String SYSTEM_PROPERTY = "vqsv.battleAiTelemetry";
    public static final String ENVIRONMENT_VARIABLE = "VQSV_BATTLE_AI_TELEMETRY";
    public static final String RECORD_PREFIX = "AI-V2-E-TELEMETRY";
    private final boolean enabled;
    private final String encounterKey;
    private final String battleFormat;
    private final String aiMode;
    private final Consumer<String> sink;
    private boolean begun;
    private boolean finished;
    private int playerRosterSize;
    private int playerMaximumLevel;
    private int enemyMaximumLevel;
    private int playerSkillActions;
    private int enemySkillActions;
    private int playerDamagingActions;
    private int enemyDamagingActions;
    private int playerNonDamagingActions;
    private int enemyNonDamagingActions;
    private int playerItemUses;
    private int enemyItemUses;
    private int playerSwitches;
    private int enemySwitches;
    private int forcedReplacements;

    private BattleAiCampaignTelemetry(boolean bl, String string, String string2, String string3, Consumer<String> consumer) {
        this.enabled = bl && string != null && !string.isEmpty();
        this.encounterKey = BattleAiCampaignTelemetry.sanitize(string);
        this.battleFormat = BattleAiCampaignTelemetry.sanitize(string2);
        this.aiMode = BattleAiCampaignTelemetry.sanitize(string3);
        this.sink = Objects.requireNonNull(consumer, "sink");
    }

    public static BattleAiCampaignTelemetry create(String string, String string2, String string3) {
        return new BattleAiCampaignTelemetry(BattleAiCampaignTelemetry.configuredEnabled(), string, string2, string3, System.out::println);
    }

    public static BattleAiCampaignTelemetry forTesting(boolean bl, String string, String string2, String string3, Consumer<String> consumer) {
        return new BattleAiCampaignTelemetry(bl, string, string2, string3, consumer);
    }

    public void begin(int n, int n2, int n3) {
        if (!this.enabled || this.begun) {
            return;
        }
        this.playerRosterSize = Math.max(0, n);
        this.playerMaximumLevel = Math.max(0, n2);
        this.enemyMaximumLevel = Math.max(0, n3);
        this.begun = true;
    }

    public void recordSkill(boolean bl, boolean bl2) {
        if (!this.active()) {
            return;
        }
        if (bl) {
            ++this.playerSkillActions;
            if (bl2) {
                ++this.playerDamagingActions;
            } else {
                ++this.playerNonDamagingActions;
            }
        } else {
            ++this.enemySkillActions;
            if (bl2) {
                ++this.enemyDamagingActions;
            } else {
                ++this.enemyNonDamagingActions;
            }
        }
    }

    public void recordItem(boolean bl) {
        if (!this.active()) {
            return;
        }
        if (bl) {
            ++this.playerItemUses;
        } else {
            ++this.enemyItemUses;
        }
    }

    public void recordSwitch(boolean bl, boolean bl2) {
        if (!this.active()) {
            return;
        }
        if (bl) {
            ++this.playerSwitches;
        } else {
            ++this.enemySwitches;
        }
        if (bl2) {
            ++this.forcedReplacements;
        }
    }

    public void finish(int n, int n2, int n3) {
        if (!this.active()) {
            return;
        }
        this.finished = true;
        this.sink.accept("AI-V2-E-TELEMETRY|encounter=" + this.encounterKey + "|format=" + this.battleFormat + "|aiMode=" + this.aiMode + "|result=" + n + "|outcome=" + BattleAiCampaignTelemetry.outcome(n) + "|branch=" + n2 + "|turns=" + Math.max(0, n3) + "|playerRoster=" + this.playerRosterSize + "|playerMaxLevel=" + this.playerMaximumLevel + "|enemyMaxLevel=" + this.enemyMaximumLevel + "|playerSkills=" + this.playerSkillActions + "|enemySkills=" + this.enemySkillActions + "|playerDamageActions=" + this.playerDamagingActions + "|enemyDamageActions=" + this.enemyDamagingActions + "|playerNonDamageActions=" + this.playerNonDamagingActions + "|enemyNonDamageActions=" + this.enemyNonDamagingActions + "|playerItems=" + this.playerItemUses + "|enemyItems=" + this.enemyItemUses + "|playerSwitches=" + this.playerSwitches + "|enemySwitches=" + this.enemySwitches + "|forcedReplacements=" + this.forcedReplacements);
    }

    public static boolean configuredEnabled() {
        String string = System.getProperty(SYSTEM_PROPERTY);
        if (string == null || string.trim().isEmpty()) {
            string = System.getenv(ENVIRONMENT_VARIABLE);
        }
        if (string == null) {
            return false;
        }
        switch (string.trim().toLowerCase(Locale.ROOT)) {
            case "1": 
            case "true": 
            case "on": 
            case "enabled": {
                return true;
            }
        }
        return false;
    }

    private boolean active() {
        return this.enabled && this.begun && !this.finished;
    }

    private static String outcome(int n) {
        switch (n) {
            case 0: {
                return "WIN";
            }
            case 1: {
                return "LOSS";
            }
            case -1: {
                return "ESCAPE";
            }
        }
        return "RESULT_" + n;
    }

    private static String sanitize(String string) {
        if (string == null) {
            return "";
        }
        return string.replace('|', '_').replace('\r', '_').replace('\n', '_');
    }
}

