/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import vqsv.battle.ai.BattleAiDecision;
import vqsv.battle.ai.BattleAiItemOption;
import vqsv.battle.ai.BattleAiProfile;
import vqsv.battle.ai.BattleAiTier;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleUnit;

public final class BattleAiDecisionEngine {
    public BattleAiDecision decide(Input input) {
        if (!input.actor.alive()) {
            return BattleAiDecision.none("actor-fainted");
        }
        BattleAiDecision battleAiDecision = this.chooseUrgentItem(input);
        if (battleAiDecision != null) {
            return battleAiDecision;
        }
        BattleAiDecision battleAiDecision2 = this.chooseTacticalSwitch(input);
        if (battleAiDecision2 != null) {
            return battleAiDecision2;
        }
        BattleAiDecision battleAiDecision3 = null;
        for (int i = 0; i < input.actor.skillIds.length; ++i) {
            BattleUnit[] battleUnitArray;
            BattleSkillRow battleSkillRow;
            int n = input.actor.skillAt(i);
            if (n < 0 || !input.actor.hasSkillPp(i) || !input.actor.canUseSourceSkillId(n) || (battleSkillRow = VqsvBattleTables.instance().skill(n)) == null) continue;
            for (BattleUnit battleUnit : battleUnitArray = battleSkillRow.targetSide == 1 ? input.allies : input.opponents) {
                if (battleUnit == null || !battleUnit.alive()) continue;
                int n2 = this.scoreSkill(input, battleSkillRow, battleUnit);
                if (battleAiDecision3 != null && n2 <= battleAiDecision3.score) continue;
                battleAiDecision3 = BattleAiDecision.skill(n, battleUnit, n2, BattleAiDecisionEngine.skillRationale(battleSkillRow, battleUnit));
            }
        }
        return battleAiDecision3 == null ? BattleAiDecision.none("no-legal-skill") : battleAiDecision3;
    }

    private BattleAiDecision chooseUrgentItem(Input input) {
        BattleAiItemOption battleAiItemOption;
        BattleAiItemOption battleAiItemOption2;
        if (input.profile.itemBudget <= 0 || input.itemBudgetRemaining <= 0 || input.itemOptions.isEmpty()) {
            return null;
        }
        int n = input.actor.hpPercentValue();
        BattleAiItemOption battleAiItemOption3 = BattleAiDecisionEngine.option(input.itemOptions, 1, 3);
        if (battleAiItemOption3 != null && n <= input.profile.healingThresholdPercent && input.actor.validateBattleItem(battleAiItemOption3.itemId) == -1) {
            return BattleAiDecision.item(battleAiItemOption3.itemId, input.actor, 300 - n, "low-hp=" + n);
        }
        BattleAiItemOption battleAiItemOption4 = BattleAiDecisionEngine.option(input.itemOptions, 5);
        if (battleAiItemOption4 != null && input.actor.activeDebuffCount() > 0 && input.actor.validateBattleItem(battleAiItemOption4.itemId) == -1) {
            int n2;
            int n3 = n2 = input.actor.hasDangerousControlStatus() ? 70 : 0;
            if (n2 > 0 || input.profile.tier == BattleAiTier.BOSS || input.profile.tier == BattleAiTier.ELITE) {
                return BattleAiDecision.item(battleAiItemOption4.itemId, input.actor, 230 + n2, "cleanse-debuff");
            }
        }
        if ((battleAiItemOption2 = BattleAiDecisionEngine.option(input.itemOptions, 2, 3)) != null && input.actor.usableSkillCount() <= 1 && input.actor.totalSkillPpValue() <= 2 && input.actor.validateBattleItem(battleAiItemOption2.itemId) == -1) {
            return BattleAiDecision.item(battleAiItemOption2.itemId, input.actor, 205, "low-pp");
        }
        if (input.profile.mayRevive && (battleAiItemOption = BattleAiDecisionEngine.option(input.itemOptions, 4)) != null) {
            for (BattleUnit battleUnit : input.reserves) {
                if (battleUnit == null || battleUnit.alive() || battleUnit.validateBattleItem(battleAiItemOption.itemId) != -1) continue;
                return BattleAiDecision.item(battleAiItemOption.itemId, battleUnit, 215, "boss-revive");
            }
        }
        return null;
    }

    private BattleAiDecision chooseTacticalSwitch(Input input) {
        int n;
        boolean bl;
        if (!input.profile.tacticalSwitch || input.reserves.length == 0 || input.turnsSinceSwitch < input.profile.switchCooldownTurns) {
            return null;
        }
        BattleUnit battleUnit = BattleAiDecisionEngine.mostThreateningOpponent(input.opponents);
        if (battleUnit == null) {
            return null;
        }
        int n2 = BattleAiDecisionEngine.matchupScore(input.actor, battleUnit);
        boolean bl2 = bl = input.actor.hpPercentValue() <= 35 || n2 < 0 || input.actor.hasDangerousControlStatus();
        if (!bl) {
            return null;
        }
        int n3 = -1;
        int n4 = n2;
        for (n = 0; n < input.reserves.length; ++n) {
            int n5;
            BattleUnit battleUnit2 = input.reserves[n];
            if (battleUnit2 == null || !battleUnit2.alive() || battleUnit2 == input.actor || (n5 = BattleAiDecisionEngine.matchupScore(battleUnit2, battleUnit) + battleUnit2.hpPercentValue() / 5) <= n4) continue;
            n4 = n5;
            n3 = n;
        }
        n = n4 - n2;
        if (n3 < 0 || n < 30) {
            return null;
        }
        int n6 = input.profile.switchChancePercent + Math.min(45, Math.max(0, n - 30));
        if (input.roller.nextInt("switch", 100) >= Math.min(100, n6)) {
            return null;
        }
        return BattleAiDecision.switchTo(n3, 180 + n, "matchup-improvement=" + n);
    }

    private int scoreSkill(Input input, BattleSkillRow battleSkillRow, BattleUnit battleUnit) {
        int n;
        UnifiedSkillRecord unifiedSkillRecord = battleSkillRow.approvedBalance;
        String string = unifiedSkillRecord == null ? "source" : unifiedSkillRecord.mechanicsType;
        String string2 = unifiedSkillRecord == null ? "" : unifiedSkillRecord.status;
        int n2 = Math.max(0, battleSkillRow.powerPercent);
        if (battleSkillRow.powerPercent > 0 && battleSkillRow.targetSide != 1) {
            n = input.actor.skillElementRelationTo(battleUnit, battleSkillRow.id);
            if (n == 0) {
                n2 += Math.max(35, battleSkillRow.powerPercent / 2);
            } else if (n == 1) {
                n2 -= Math.max(25, battleSkillRow.powerPercent / 3);
            }
            n2 += Math.max(0, 45 - battleUnit.hpPercentValue() / 2);
        }
        if ("direct_heal".equals(string)) {
            n = 100 - battleUnit.hpPercentValue();
            n2 = n <= 0 ? -300 : 80 + n * 2 + Math.max(0, unifiedSkillRecord.heal);
        } else if (BattleAiDecisionEngine.isRegeneration(string)) {
            n = 100 - battleUnit.hpPercentValue();
            n2 += 45 + n;
        } else if (BattleAiDecisionEngine.isCleanse(string)) {
            n2 += battleUnit.activeDebuffCount() == 0 ? -120 : 120;
        } else if ("apply_status".equals(string) || "first_action_status".equals(string) || "low_hp_power_status".equals(string)) {
            n = unifiedSkillRecord == null ? Math.max(0, battleSkillRow.chanceOrParam) : Math.max(unifiedSkillRecord.statusChance, unifiedSkillRecord.chance);
            n2 += battleUnit.hasSemanticStatus(string2) ? -95 : 35 + Math.max(0, n) / 2;
        } else if (BattleAiDecisionEngine.isBuff(string)) {
            n2 += battleUnit.activeBuffCount() > 0 ? 18 : 72;
            n2 += Math.max(0, 5 - input.turn) * 6;
        } else if ("remove_buff".equals(string) || "remove_buff_power".equals(string)) {
            n2 += battleUnit.activeBuffCount() > 0 ? 85 : -35;
        } else if ("steal_buffs".equals(string)) {
            n2 = battleUnit.activeBuffCount() > 0 ? 155 : -80;
        } else if ("consume_for_power".equals(string) || "conditional_power".equals(string) || "conditional_pierce".equals(string)) {
            if (battleUnit.hasSemanticStatus(string2)) {
                n2 += 80;
            }
        } else if ("life_steal".equals(string) || "corrosion_life_steal".equals(string)) {
            n2 += (100 - input.actor.hpPercentValue()) / 2;
        } else if ("self_hp_damage".equals(string)) {
            n2 -= input.actor.hpPercentValue() < 45 ? 90 : 0;
        } else if ("exhaust_pp".equals(string)) {
            n2 += battleUnit.totalSkillPpValue() > 3 ? 35 : -50;
        }
        if (battleSkillRow.id == input.lastSkillId) {
            n2 -= input.profile.repetitionPenalty * Math.max(1, input.repeatedUses);
        }
        if (battleSkillRow.ppMax > 0 && input.actor.skillPpForId(battleSkillRow.id) <= 1 && input.profile.tier != BattleAiTier.BOSS) {
            n2 -= Math.max(5, battleSkillRow.learnTier * 5);
        }
        n = input.profile.randomness == 0 ? 0 : input.roller.nextInt("skill-" + battleSkillRow.id, input.profile.randomness * 2 + 1) - input.profile.randomness;
        return n2 + n;
    }

    private static boolean isRegeneration(String string) {
        return "heal_regeneration".equals(string) || "cleanse_regeneration".equals(string) || "heal_reflect_chance".equals(string);
    }

    private static boolean isCleanse(String string) {
        return "cleanse_immunity".equals(string) || "cleanse_on_hit".equals(string);
    }

    private static boolean isBuff(String string) {
        return "next_attack".equals(string) || "tradeoff_buff".equals(string) || "defense_reflect".equals(string) || "defense_stack".equals(string) || "damage_reduction_chance".equals(string) || "pp_overdrive".equals(string) || "tradeoff_speed".equals(string) || "self_buff_on_hit".equals(string) || "repeat_buff".equals(string);
    }

    private static int matchupScore(BattleUnit battleUnit, BattleUnit battleUnit2) {
        byte by = battleUnit.elementRelationTo(battleUnit2);
        return by == 0 ? 55 : (by == 1 ? -50 : 0);
    }

    private static BattleUnit mostThreateningOpponent(BattleUnit[] battleUnitArray) {
        BattleUnit battleUnit = null;
        for (BattleUnit battleUnit2 : battleUnitArray) {
            if (battleUnit2 == null || !battleUnit2.alive() || battleUnit != null && battleUnit2.hpPercentValue() <= battleUnit.hpPercentValue()) continue;
            battleUnit = battleUnit2;
        }
        return battleUnit;
    }

    private static BattleAiItemOption option(List<BattleAiItemOption> list, int ... nArray) {
        for (int n : nArray) {
            for (BattleAiItemOption battleAiItemOption : list) {
                if (battleAiItemOption == null || battleAiItemOption.behavior != n) continue;
                return battleAiItemOption;
            }
        }
        return null;
    }

    private static String skillRationale(BattleSkillRow battleSkillRow, BattleUnit battleUnit) {
        return "typed=" + (battleSkillRow.approvedBalance == null ? "source" : battleSkillRow.approvedBalance.mechanicsType) + ",target=" + battleUnit.speciesId;
    }

    public static final class Input {
        public final BattleUnit actor;
        public final BattleUnit[] allies;
        public final BattleUnit[] opponents;
        public final BattleUnit[] reserves;
        public final BattleAiProfile profile;
        public final List<BattleAiItemOption> itemOptions;
        public final int itemBudgetRemaining;
        public final int lastSkillId;
        public final int repeatedUses;
        public final int turn;
        public final int turnsSinceSwitch;
        public final Roller roller;

        public Input(BattleUnit battleUnit, BattleUnit[] battleUnitArray, BattleUnit[] battleUnitArray2, BattleUnit[] battleUnitArray3, BattleAiProfile battleAiProfile, List<BattleAiItemOption> list, int n, int n2, int n3, int n4, int n5, Roller roller) {
            this.actor = Objects.requireNonNull(battleUnit, "actor");
            this.allies = Input.safe(battleUnitArray);
            this.opponents = Input.safe(battleUnitArray2);
            this.reserves = Input.safe(battleUnitArray3);
            this.profile = Objects.requireNonNull(battleAiProfile, "profile");
            this.itemOptions = list == null ? Collections.emptyList() : new ArrayList<BattleAiItemOption>(list);
            this.itemBudgetRemaining = Math.max(0, n);
            this.lastSkillId = n2;
            this.repeatedUses = Math.max(0, n3);
            this.turn = Math.max(1, n4);
            this.turnsSinceSwitch = Math.max(0, n5);
            this.roller = Objects.requireNonNull(roller, "roller");
        }

        private static BattleUnit[] safe(BattleUnit[] battleUnitArray) {
            return battleUnitArray == null ? new BattleUnit[]{} : (BattleUnit[])battleUnitArray.clone();
        }
    }

    public static interface Roller {
        public int nextInt(String var1, int var2);
    }
}

