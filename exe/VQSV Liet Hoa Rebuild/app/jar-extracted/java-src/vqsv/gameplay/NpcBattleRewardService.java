/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.ArrayList;
import java.util.List;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.CurrencyState;

public final class NpcBattleRewardService {
    private static final int MINIMUM_REWARD = 50;
    private static final int MAXIMUM_REWARD = 3000;
    private static final int REWARD_STEP = 25;
    private final BattleAiEncounterCatalog catalog;
    private final CurrencyEngine currencyEngine;

    public NpcBattleRewardService() {
        this(BattleAiEncounterCatalog.instance(), new CurrencyEngine());
    }

    NpcBattleRewardService(BattleAiEncounterCatalog battleAiEncounterCatalog, CurrencyEngine currencyEngine) {
        this.catalog = battleAiEncounterCatalog;
        this.currencyEngine = currencyEngine;
    }

    public RewardQuote quote(BattleAiEncounterCatalog.EncounterSpec encounterSpec) {
        if (!NpcBattleRewardService.eligible(encounterSpec)) {
            return RewardQuote.ineligible(encounterSpec);
        }
        List<BattleAiEncounterCatalog.MemberSpec> list = this.catalog.members(encounterSpec.encounterKey);
        if (list.isEmpty()) {
            return RewardQuote.ineligible(encounterSpec);
        }
        ArrayList<BattleAiEncounterCatalog.MemberSpec> arrayList = new ArrayList<BattleAiEncounterCatalog.MemberSpec>();
        for (BattleAiEncounterCatalog.MemberSpec object : list) {
            if ("unified_design".equals(object.provenance)) continue;
            arrayList.add(object);
        }
        int n = 0;
        for (BattleAiEncounterCatalog.MemberSpec bl2 : arrayList) {
            n += bl2.effectiveLevel;
        }
        boolean bl = "SCENE2_ROOM0_GROUP1_SOLDIERS".equals(encounterSpec.descriptorSymbol);
        boolean bl2 = !bl && arrayList.size() > 1;
        int n2 = 6 * n + 50 * (arrayList.size() - 1) + NpcBattleRewardService.classBonus(encounterSpec.encounterClass) + (encounterSpec.mayUseItems ? 50 : 0) + (bl2 ? 75 : 0) + (encounterSpec.mayUsePhasePolicy ? 100 : 0) + (bl ? 75 : 0);
        int n3 = (n2 + 12) / 25 * 25;
        int n4 = Math.max(50, Math.min(3000, n3));
        return new RewardQuote(true, encounterSpec.encounterKey, encounterSpec.encounterClass, n2, n4);
    }

    public RewardResult grant(BattleAiEncounterCatalog.EncounterSpec encounterSpec, CurrencyState currencyState) {
        return this.grant(encounterSpec, currencyState, -1);
    }

    public RewardResult grant(BattleAiEncounterCatalog.EncounterSpec encounterSpec, CurrencyState currencyState, int n) {
        RewardQuote rewardQuote = this.quote(encounterSpec);
        int n2 = this.currencyEngine.balance(currencyState, CurrencyEngine.CurrencyKind.MONEY);
        if (!rewardQuote.eligible) {
            return new RewardResult(rewardQuote, 0, n2, n2);
        }
        int n3 = n >= 0 ? n : rewardQuote.money;
        CurrencyEngine.Mutation mutation = this.currencyEngine.adjustFloorZero(currencyState, CurrencyEngine.CurrencyKind.MONEY, n3);
        return new RewardResult(rewardQuote, n3, mutation.before, mutation.after);
    }

    private static boolean eligible(BattleAiEncounterCatalog.EncounterSpec encounterSpec) {
        return encounterSpec != null && encounterSpec.encounterClass != BattleAiEncounterCatalog.EncounterClass.WILD && encounterSpec.encounterClass != BattleAiEncounterCatalog.EncounterClass.QUEST_PET;
    }

    private static int classBonus(BattleAiEncounterCatalog.EncounterClass encounterClass) {
        switch (encounterClass) {
            case NPC: {
                return 25;
            }
            case ELITE_NPC: {
                return 75;
            }
            case GYM_TRAINER: {
                return 125;
            }
            case GYM_LEADER: {
                return 300;
            }
            case STORY_BOSS: {
                return 450;
            }
            case QUEST_BOSS_CAPTURE: {
                return 350;
            }
        }
        return 0;
    }

    public static final class RewardQuote {
        public final boolean eligible;
        public final String encounterKey;
        public final BattleAiEncounterCatalog.EncounterClass encounterClass;
        public final int difficultyScore;
        public final int money;

        private RewardQuote(boolean bl, String string, BattleAiEncounterCatalog.EncounterClass encounterClass, int n, int n2) {
            this.eligible = bl;
            this.encounterKey = string;
            this.encounterClass = encounterClass;
            this.difficultyScore = n;
            this.money = n2;
        }

        private static RewardQuote ineligible(BattleAiEncounterCatalog.EncounterSpec encounterSpec) {
            return new RewardQuote(false, encounterSpec == null ? "" : encounterSpec.encounterKey, encounterSpec == null ? null : encounterSpec.encounterClass, 0, 0);
        }
    }

    public static final class RewardResult {
        public final boolean eligible;
        public final String encounterKey;
        public final BattleAiEncounterCatalog.EncounterClass encounterClass;
        public final int difficultyScore;
        public final int money;
        public final int moneyBefore;
        public final int moneyAfter;

        private RewardResult(RewardQuote rewardQuote, int n, int n2, int n3) {
            this.eligible = rewardQuote.eligible;
            this.encounterKey = rewardQuote.encounterKey;
            this.encounterClass = rewardQuote.encounterClass;
            this.difficultyScore = rewardQuote.difficultyScore;
            this.money = n;
            this.moneyBefore = n2;
            this.moneyAfter = n3;
        }
    }
}

