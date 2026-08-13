/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiPilotPolicyCatalog;

public final class BattleAiV2RuntimeSelector {
    public static final String SYSTEM_PROPERTY = "vqsv.battleAiV2Mode";
    public static final String ENVIRONMENT_VARIABLE = "VQSV_BATTLE_AI_V2_MODE";
    public static final String SOURCE_V1 = "source-v1";
    public static final String SHADOW_V2 = "shadow-v2";
    public static final String LEADER_BOSS_CANARY_V2 = "leader-boss-canary-v2";
    public static final String ELIGIBLE_ENCOUNTERS_V2 = "eligible-encounters-v2";
    public static final String ALL_ENCOUNTERS_V2 = "all-encounters-v2";

    private BattleAiV2RuntimeSelector() {
    }

    public static Mode current() {
        String string = System.getProperty(SYSTEM_PROPERTY);
        if (string == null || string.trim().isEmpty()) {
            string = System.getenv(ENVIRONMENT_VARIABLE);
        }
        return BattleAiV2RuntimeSelector.parse(string);
    }

    public static Mode parse(String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string.trim();
        if (string2.isEmpty() || ALL_ENCOUNTERS_V2.equalsIgnoreCase(string2)) {
            return Mode.ALL_ENCOUNTERS_V2;
        }
        if (SOURCE_V1.equalsIgnoreCase(string2)) {
            return Mode.SOURCE_V1;
        }
        if (SHADOW_V2.equalsIgnoreCase(string2)) {
            return Mode.SHADOW_V2;
        }
        if (LEADER_BOSS_CANARY_V2.equalsIgnoreCase(string2)) {
            return Mode.LEADER_BOSS_CANARY_V2;
        }
        if (ELIGIBLE_ENCOUNTERS_V2.equalsIgnoreCase(string2)) {
            return Mode.ELIGIBLE_ENCOUNTERS_V2;
        }
        throw new IllegalArgumentException("Unsupported Battle AI v2 mode: " + string + ". Expected source-v1, shadow-v2, leader-boss-canary-v2 or eligible-encounters-v2 or all-encounters-v2.");
    }

    public static enum Mode {
        SOURCE_V1(false, false),
        SHADOW_V2(true, false),
        LEADER_BOSS_CANARY_V2(true, true),
        ELIGIBLE_ENCOUNTERS_V2(true, true),
        ALL_ENCOUNTERS_V2(true, true);

        public final boolean shadowEnabled;
        public final boolean gameplayCommitEnabled;

        private Mode(boolean bl, boolean bl2) {
            this.shadowEnabled = bl;
            this.gameplayCommitEnabled = bl2;
        }

        public boolean canCommit(BattleAiEncounterCatalog.EncounterSpec encounterSpec) {
            if (!this.gameplayCommitEnabled || encounterSpec == null) {
                return false;
            }
            if (encounterSpec.battleFormat == BattleAiEncounterCatalog.BattleFormat.SIMULTANEOUS_2V2) {
                return this == ALL_ENCOUNTERS_V2 && BattleAiPilotPolicyCatalog.instance().isCommissioned(encounterSpec.encounterKey);
            }
            if (this == LEADER_BOSS_CANARY_V2) {
                return BattleAiPilotPolicyCatalog.instance().isActivationReviewed(encounterSpec.encounterKey);
            }
            return (this == ELIGIBLE_ENCOUNTERS_V2 || this == ALL_ENCOUNTERS_V2) && BattleAiPilotPolicyCatalog.instance().isCommissioned(encounterSpec.encounterKey);
        }
    }
}

