/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiActionCandidate;
import vqsv.battle.ai.v2.BattleAiActorKey;
import vqsv.battle.ai.v2.BattleAiObservation;
import vqsv.battle.ai.v2.BattleAiPilotPolicyCatalog;
import vqsv.battle.ai.v2.BattleAiPolicyBias;
import vqsv.battle.ai.v2.BattleAiPolicyProjection;
import vqsv.battle.ai.v2.BattleAiRationaleToken;
import vqsv.battle.ai.v2.BattleAiUtilityDecision;
import vqsv.battle.ai.v2.BattleAiUtilityWeights;
import vqsv.battle.data.UnifiedLietHoaSkillCatalog;
import vqsv.battle.data.UnifiedSkillCatalog;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemRecord;

public final class BattleAiUtilityEvaluator {
    private static final Pattern JSON_INTEGER = Pattern.compile("\\\"([a-z_]+)\\\"\\s*:\\s*(-?\\d+)");
    private static final Set<String> SUPPORTED_MECHANICS = Set.of((Object[])new String[]{"apply_status", "chance_heal", "cleanse_immunity", "cleanse_on_hit", "cleanse_regeneration", "conditional_pierce", "conditional_power", "consume_defense_power", "consume_for_power", "corrosion_detonate", "corrosion_life_steal", "corrosion_storm", "damage", "damage_reduction_chance", "defense_pierce", "defense_reflect", "defense_stack", "delayed_damage", "detonate_or_apply", "direct_heal", "exhaust_pp", "first_action_power", "first_action_status", "heal_reflect_chance", "heal_regeneration", "life_steal", "low_hp_power_status", "missing_hp_power", "next_attack", "pp_overdrive", "pp_refund", "random_power", "remove_buff", "remove_buff_power", "repeat_buff", "repeat_hit", "retaliation_power", "self_buff_on_hit", "self_hp_damage", "status_or_power", "steal_buffs", "target_hp_power", "tradeoff_buff", "tradeoff_speed"});

    public BattleAiUtilityDecision evaluate(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, List<BattleAiActionCandidate> list, long l) {
        BattleAiPolicyProjection battleAiPolicyProjection = BattleAiPilotPolicyCatalog.instance().project(encounterSpec, battleAiObservation.phaseKey);
        return this.evaluate(encounterSpec, battleAiObservation, list, l, battleAiPolicyProjection);
    }

    public BattleAiUtilityDecision evaluate(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, List<BattleAiActionCandidate> list, long l, BattleAiPolicyProjection battleAiPolicyProjection) {
        BattleAiActionCandidate battleAiActionCandidate;
        Objects.requireNonNull(encounterSpec, "encounter");
        Objects.requireNonNull(battleAiObservation, "observation");
        Objects.requireNonNull(list, "candidates");
        Objects.requireNonNull(battleAiPolicyProjection, "policy");
        if (!encounterSpec.encounterKey.equals(battleAiObservation.encounterKey)) {
            throw new IllegalArgumentException("AI utility encounter and observation identities differ");
        }
        BattleAiUtilityWeights battleAiUtilityWeights = BattleAiUtilityWeights.forProfile(encounterSpec.intelligenceProfile).with(battleAiPolicyProjection.modifiers);
        ArrayList<BattleAiActionCandidate> arrayList = new ArrayList<BattleAiActionCandidate>();
        int n = Integer.MIN_VALUE;
        for (BattleAiActionCandidate battleAiActionCandidate2 : list) {
            if (battleAiActionCandidate2.type == BattleAiActionCandidate.Type.SWITCH) continue;
            battleAiActionCandidate = BattleAiUtilityEvaluator.evaluateCandidate(encounterSpec, battleAiObservation, battleAiActionCandidate2, battleAiUtilityWeights, l, battleAiPolicyProjection, null);
            arrayList.add(battleAiActionCandidate);
            n = Math.max(n, battleAiActionCandidate.finalUtility);
        }
        for (BattleAiActionCandidate battleAiActionCandidate2 : list) {
            if (battleAiActionCandidate2.type != BattleAiActionCandidate.Type.SWITCH) continue;
            battleAiActionCandidate = BattleAiUtilityEvaluator.evaluateCandidate(encounterSpec, battleAiObservation, battleAiActionCandidate2, battleAiUtilityWeights, l, battleAiPolicyProjection, n == Integer.MIN_VALUE ? null : Integer.valueOf(n));
            arrayList.add(battleAiActionCandidate);
        }
        return new BattleAiUtilityDecision(arrayList);
    }

    private static BattleAiActionCandidate evaluateCandidate(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, BattleAiUtilityWeights battleAiUtilityWeights, long l, BattleAiPolicyProjection battleAiPolicyProjection, Integer n) {
        MutableScore mutableScore = new MutableScore();
        boolean bl = switch (battleAiActionCandidate.type) {
            case BattleAiActionCandidate.Type.SKILL -> BattleAiUtilityEvaluator.evaluateSkill(battleAiObservation, battleAiActionCandidate, mutableScore);
            case BattleAiActionCandidate.Type.ITEM -> BattleAiUtilityEvaluator.evaluateItem(battleAiObservation, battleAiActionCandidate, mutableScore);
            case BattleAiActionCandidate.Type.SWITCH -> BattleAiUtilityEvaluator.evaluateSwitch(encounterSpec, battleAiObservation, battleAiActionCandidate, mutableScore);
            default -> throw new IllegalArgumentException("Unsupported AI candidate type " + String.valueOf((Object)battleAiActionCandidate.type));
        };
        BattleAiUtilityEvaluator.applyRepetition(battleAiObservation, battleAiActionCandidate, mutableScore);
        BattleAiUtilityEvaluator.applyNonDamageLimit(encounterSpec, battleAiObservation, battleAiActionCandidate, bl, mutableScore);
        BattleAiUtilityEvaluator.applyPersona(encounterSpec, battleAiObservation, battleAiActionCandidate, battleAiPolicyProjection, mutableScore);
        int n2 = BattleAiUtilityEvaluator.controlledJitter(encounterSpec, battleAiObservation, battleAiActionCandidate, l);
        if (encounterSpec.controlledRandomnessBand > 0) {
            mutableScore.tokens.add(BattleAiRationaleToken.DETERMINISTIC_JITTER);
        }
        int n3 = battleAiUtilityWeights.total(mutableScore.immediate, mutableScore.survival, mutableScore.setup, mutableScore.tempo, mutableScore.resource, mutableScore.future, mutableScore.risk, mutableScore.repetition, mutableScore.persona, n2);
        if (battleAiActionCandidate.type == BattleAiActionCandidate.Type.SWITCH && n != null) {
            int n4 = n + battleAiUtilityWeights.switchMargin;
            if (n3 < n4) {
                mutableScore.tokens.add(BattleAiRationaleToken.SWITCH_MARGIN_NOT_MET);
                if (n3 >= n) {
                    int n5 = n3 - n + 1;
                    mutableScore.risk += Math.max(1, n5 * 100 / Math.max(1, battleAiUtilityWeights.riskPercent));
                    n3 = battleAiUtilityWeights.total(mutableScore.immediate, mutableScore.survival, mutableScore.setup, mutableScore.tempo, mutableScore.resource, mutableScore.future, mutableScore.risk, mutableScore.repetition, mutableScore.persona, n2);
                    while (n3 >= n) {
                        ++mutableScore.risk;
                        n3 = battleAiUtilityWeights.total(mutableScore.immediate, mutableScore.survival, mutableScore.setup, mutableScore.tempo, mutableScore.resource, mutableScore.future, mutableScore.risk, mutableScore.repetition, mutableScore.persona, n2);
                    }
                }
            } else {
                mutableScore.tokens.add(BattleAiRationaleToken.SWITCH_MARGIN_MET);
            }
        }
        BattleAiActionCandidate.Evaluation evaluation = new BattleAiActionCandidate.Evaluation(mutableScore.immediate, mutableScore.survival, mutableScore.setup, mutableScore.tempo, mutableScore.resource, mutableScore.future, mutableScore.risk, mutableScore.repetition, mutableScore.persona, n2, n3, new ArrayList<BattleAiRationaleToken>(mutableScore.tokens));
        return battleAiActionCandidate.evaluated(evaluation);
    }

    private static boolean evaluateSkill(BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, MutableScore mutableScore) {
        BattleAiObservation.SkillView skillView;
        boolean bl;
        int n;
        int n2;
        UnifiedSkillRecord unifiedSkillRecord = BattleAiUtilityEvaluator.skill(battleAiActionCandidate.skillRuntimeId);
        if (unifiedSkillRecord == null || !unifiedSkillRecord.stableKey.equals(battleAiActionCandidate.skillKey)) {
            throw new IllegalStateException("AI candidate references an inactive or mismatched Skill " + battleAiActionCandidate.skillKey);
        }
        BattleAiObservation.UnitView unitView = BattleAiUtilityEvaluator.requireUnit(battleAiObservation, battleAiActionCandidate.actor);
        BattleAiObservation.UnitView unitView2 = BattleAiUtilityEvaluator.requireUnit(battleAiObservation, battleAiActionCandidate.target);
        String string = unifiedSkillRecord.mechanicsType;
        if (!SUPPORTED_MECHANICS.contains(string)) {
            throw new IllegalStateException("AI utility has no reviewed mechanics family for " + unifiedSkillRecord.stableKey + " / " + string);
        }
        boolean bl2 = unitView2.actorKey.side != unitView.actorKey.side;
        boolean bl3 = unifiedSkillRecord.power > 0 && bl2;
        boolean bl4 = false;
        if (bl3) {
            n2 = unifiedSkillRecord.power;
            if ("random_power".equals(string)) {
                if (unifiedSkillRecord.minimumPower <= 0 || unifiedSkillRecord.maximumPower < unifiedSkillRecord.minimumPower) {
                    throw new IllegalStateException("AI random-Power contract is invalid for " + unifiedSkillRecord.stableKey);
                }
                n2 = (unifiedSkillRecord.minimumPower + unifiedSkillRecord.maximumPower) / 2;
            }
            mutableScore.immediate += n2;
            mutableScore.tokens.add(BattleAiRationaleToken.DAMAGE_PRESSURE);
            n = BattleAiUtilityEvaluator.elementRelation(unifiedSkillRecord.combatElementId, unitView2.combatElementId);
            if (n > 0) {
                mutableScore.immediate += 42;
                mutableScore.tempo += 18;
                mutableScore.tokens.add(BattleAiRationaleToken.FAVORABLE_ELEMENT);
            } else if (n < 0) {
                mutableScore.immediate -= 28;
                mutableScore.risk += 18;
                mutableScore.tokens.add(BattleAiRationaleToken.RESISTED_ELEMENT);
            }
            int n3 = Math.max(8, n2 / 3 + (n > 0 ? 18 : 0));
            if (unitView2.hpPercent <= n3) {
                mutableScore.survival += 105;
                mutableScore.tempo += 28;
                mutableScore.tokens.add(BattleAiRationaleToken.KO_WINDOW);
            }
        }
        if (BattleAiUtilityEvaluator.isDirectHeal(string) || BattleAiUtilityEvaluator.isRegeneration(string)) {
            n2 = 100 - unitView2.hpPercent;
            if (n2 <= 0) {
                mutableScore.risk += 140;
                mutableScore.repetition += 80;
                mutableScore.tokens.add(BattleAiRationaleToken.OVERHEAL);
            } else {
                mutableScore.immediate += Math.min(150, n2 * 2);
                mutableScore.survival = mutableScore.survival + (unitView2.hpPercent <= 35 ? 90 : n2);
                bl4 = n2 >= 12;
                mutableScore.tokens.add(BattleAiRationaleToken.USEFUL_HEAL);
            }
        }
        if (BattleAiUtilityEvaluator.isCleanse(string)) {
            BattleAiObservation.UnitView unitView3 = "cleanse_on_hit".equals(string) ? unitView : unitView2;
            n = BattleAiUtilityEvaluator.debuffCount(unitView3);
            if (n == 0) {
                mutableScore.risk += 120;
                mutableScore.repetition += 90;
                mutableScore.tokens.add(BattleAiRationaleToken.EMPTY_CLEANSE);
            } else {
                mutableScore.setup += 65 + n * 25;
                mutableScore.survival += BattleAiUtilityEvaluator.dangerousControlCount(unitView3) * 45;
                bl4 = true;
                mutableScore.tokens.add(BattleAiRationaleToken.USEFUL_CLEANSE);
            }
        }
        boolean bl5 = bl = !unifiedSkillRecord.status.isEmpty() && BattleAiUtilityEvaluator.hasSemanticStatus(unitView2, unifiedSkillRecord.status);
        if (!unifiedSkillRecord.status.isEmpty() && BattleAiUtilityEvaluator.producesStatus(string)) {
            if (bl) {
                mutableScore.repetition += 105;
                mutableScore.tokens.add(BattleAiRationaleToken.STATUS_ALREADY_ACTIVE);
                mutableScore.tokens.add(BattleAiRationaleToken.REDUNDANT_STATUS_REFRESH);
            } else {
                n = Math.max(unifiedSkillRecord.statusChance, unifiedSkillRecord.chance);
                mutableScore.setup += 35 + Math.max(0, n) + Math.max(0, unifiedSkillRecord.duration) * 7;
                bl4 = true;
                mutableScore.tokens.add(BattleAiRationaleToken.NEW_STATUS_SETUP);
            }
        }
        if (BattleAiUtilityEvaluator.isExploit(string) && bl) {
            mutableScore.setup += 95;
            mutableScore.tempo += 35;
            bl4 = true;
            mutableScore.tokens.add(BattleAiRationaleToken.SETUP_EXPLOIT);
        }
        if ("corrosion_detonate".equals(string) && !bl) {
            mutableScore.risk += 110;
            mutableScore.repetition += 35;
            mutableScore.tokens.add(BattleAiRationaleToken.MISSING_SETUP);
        }
        if (BattleAiUtilityEvaluator.isBuff(string)) {
            int n4 = n = BattleAiUtilityEvaluator.buffCount(unitView2) > 0 ? 1 : 0;
            if (n != 0 && !bl3) {
                mutableScore.repetition += 45;
            } else {
                mutableScore.setup += 60;
                mutableScore.future += 25;
                bl4 = true;
                mutableScore.tokens.add(BattleAiRationaleToken.NEW_STATUS_SETUP);
            }
        }
        if (BattleAiUtilityEvaluator.isLifeSteal(string) && unitView.hpPercent < 100) {
            mutableScore.survival += Math.min(75, 100 - unitView.hpPercent);
            bl4 = true;
        }
        if ("chance_heal".equals(string) && unitView.hpPercent < 100) {
            n = Math.max(0, unifiedSkillRecord.chance);
            mutableScore.survival += Math.min(65, 100 - unitView.hpPercent + n / 2);
            bl4 = true;
            mutableScore.tokens.add(BattleAiRationaleToken.USEFUL_HEAL);
        }
        if ("remove_buff".equals(string) || "remove_buff_power".equals(string) || "steal_buffs".equals(string)) {
            n = BattleAiUtilityEvaluator.buffCount(unitView2);
            if (n > 0) {
                mutableScore.setup += 45 + n * 25;
                mutableScore.tempo += 22;
                bl4 = true;
                mutableScore.tokens.add(BattleAiRationaleToken.SETUP_EXPLOIT);
            } else if (!bl3) {
                mutableScore.repetition += 75;
            }
        }
        if ("defense_stack".equals(string)) {
            n = BattleAiUtilityEvaluator.unifiedDefenseStacks(unitView);
            if (n >= Math.max(1, unifiedSkillRecord.cap)) {
                mutableScore.risk += 150;
                mutableScore.repetition += 100;
                mutableScore.tokens.add(BattleAiRationaleToken.REDUNDANT_STATUS_REFRESH);
            } else {
                mutableScore.setup += 30 + (Math.max(1, unifiedSkillRecord.cap) - n) * 12;
                bl4 = true;
            }
        }
        if ("consume_defense_power".equals(string)) {
            n = BattleAiUtilityEvaluator.unifiedDefenseStacks(unitView);
            if (n > 0) {
                mutableScore.setup += 65 + n * 20;
                mutableScore.tempo += 25;
                bl4 = true;
                mutableScore.tokens.add(BattleAiRationaleToken.SETUP_EXPLOIT);
            } else {
                mutableScore.risk += 170;
                mutableScore.repetition += 70;
                mutableScore.tokens.add(BattleAiRationaleToken.MISSING_SETUP);
            }
        }
        if ("delayed_damage".equals(string)) {
            mutableScore.future += 35;
        }
        if ("self_hp_damage".equals(string)) {
            n = Math.max(10, unifiedSkillRecord.value > 0 ? unifiedSkillRecord.value : 20);
            mutableScore.risk = mutableScore.risk + (unitView.hpPercent <= n + 20 ? 130 : n);
            mutableScore.tokens.add(BattleAiRationaleToken.SELF_DAMAGE_RISK);
        }
        if ("exhaust_pp".equals(string)) {
            mutableScore.resource = mutableScore.resource + (unitView2.skills.isEmpty() ? 5 : 38);
        }
        if ("pp_refund".equals(string) || "pp_overdrive".equals(string)) {
            mutableScore.resource += 45;
            bl4 = true;
        }
        if ((skillView = BattleAiUtilityEvaluator.ownSkill(unitView, unifiedSkillRecord.stableKey)) != null && skillView.exactPpKnown && skillView.maxPp > 0) {
            if (skillView.currentPp <= 1) {
                mutableScore.risk += 38 + unifiedSkillRecord.tier * 10;
                mutableScore.tokens.add(BattleAiRationaleToken.LAST_PP_RESERVED);
            } else if (skillView.currentPp * 4 <= skillView.maxPp) {
                mutableScore.risk += 16 + unifiedSkillRecord.tier * 6;
                mutableScore.tokens.add(BattleAiRationaleToken.LOW_PP_CONSERVATION);
            } else if (unifiedSkillRecord.tier <= 1) {
                mutableScore.resource += 12;
            }
        }
        return bl3 || bl4;
    }

    private static boolean evaluateItem(BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, MutableScore mutableScore) {
        int n;
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().requireActive(battleAiActionCandidate.itemKey);
        if (unifiedItemRecord.runtimeId != battleAiActionCandidate.itemRuntimeId) {
            throw new IllegalStateException("AI candidate references mismatched Item " + battleAiActionCandidate.itemKey);
        }
        BattleAiObservation.UnitView unitView = BattleAiUtilityEvaluator.requireUnit(battleAiObservation, battleAiActionCandidate.target);
        String string = unifiedItemRecord.mechanicKey;
        boolean bl = false;
        mutableScore.risk += 18;
        if (BattleAiUtilityEvaluator.restoresHp(string)) {
            n = 100 - unitView.hpPercent;
            if (n == 0) {
                mutableScore.risk += 180;
                mutableScore.repetition += 90;
                mutableScore.tokens.add(BattleAiRationaleToken.OVERHEAL);
            } else {
                int n2 = BattleAiUtilityEvaluator.namedInteger(unifiedItemRecord.effectParametersJson, "hp_percent", 50);
                mutableScore.immediate += Math.min(n, n2) * 2;
                mutableScore.survival = mutableScore.survival + (unitView.hpPercent <= 35 ? 115 : n);
                bl = n >= 15;
                mutableScore.tokens.add(BattleAiRationaleToken.USEFUL_HEAL);
            }
        }
        if (BattleAiUtilityEvaluator.restoresPp(string)) {
            n = BattleAiUtilityEvaluator.missingPp(unitView);
            if (n == 0) {
                mutableScore.risk += 130;
                mutableScore.tokens.add(BattleAiRationaleToken.EMPTY_PP_RECOVERY);
            } else {
                mutableScore.resource += 55 + Math.min(80, n * 5);
                bl = true;
                mutableScore.tokens.add(BattleAiRationaleToken.USEFUL_PP_RECOVERY);
            }
        }
        if ("cleanse_status".equals(string)) {
            n = BattleAiUtilityEvaluator.debuffCount(unitView);
            if (n == 0) {
                mutableScore.risk += 170;
                mutableScore.repetition += 80;
                mutableScore.tokens.add(BattleAiRationaleToken.EMPTY_CLEANSE);
            } else {
                mutableScore.survival += 70 + BattleAiUtilityEvaluator.dangerousControlCount(unitView) * 55;
                mutableScore.setup += n * 25;
                bl = true;
                mutableScore.tokens.add(BattleAiRationaleToken.USEFUL_CLEANSE);
            }
        }
        if (!string.contains("restore") && !"cleanse_status".equals(string)) {
            mutableScore.risk += 90;
        }
        mutableScore.resource -= 12;
        return bl;
    }

    private static boolean evaluateSwitch(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, MutableScore mutableScore) {
        boolean bl;
        boolean bl2;
        BattleAiObservation.UnitView unitView = BattleAiUtilityEvaluator.requireUnit(battleAiObservation, battleAiActionCandidate.actor);
        BattleAiObservation.UnitView unitView2 = BattleAiUtilityEvaluator.requireUnit(battleAiObservation, battleAiActionCandidate.target);
        BattleAiObservation.UnitView unitView3 = BattleAiUtilityEvaluator.firstAlive(battleAiObservation.visibleOpponents);
        if (unitView3 == null) {
            mutableScore.risk += 200;
            return false;
        }
        int n = BattleAiUtilityEvaluator.matchupValue(unitView, unitView3);
        int n2 = BattleAiUtilityEvaluator.matchupValue(unitView2, unitView3);
        int n3 = n2 - n;
        boolean bl3 = bl2 = unitView.hpPercent <= 28 || n <= -45;
        if (n < 0 || unitView.hpPercent <= 35) {
            mutableScore.survival += 75 + Math.max(0, 35 - unitView.hpPercent) * 2;
            mutableScore.tokens.add(BattleAiRationaleToken.BAD_MATCHUP_ESCAPE);
        }
        if (n3 > 0) {
            mutableScore.tempo += n3;
            mutableScore.survival += Math.min(60, n3 / 2);
            mutableScore.tokens.add(BattleAiRationaleToken.RESERVE_MATCHUP_GAIN);
        } else {
            mutableScore.risk += 55 + Math.abs(n3);
        }
        mutableScore.future += Math.max(0, unitView2.hpPercent - 25) / 3;
        BattleAiEncounterCatalog.MemberSpec memberSpec = BattleAiUtilityEvaluator.member(encounterSpec.encounterKey, unitView2.memberSlot);
        if (memberSpec != null) {
            mutableScore.future += memberSpec.switchValue / 2;
            mutableScore.tokens.add(BattleAiRationaleToken.TEAM_FUTURE_VALUE);
            if (encounterSpec.mayPreserveAce && memberSpec.acePriority > 0) {
                if (bl2 || n3 >= 75 || unitView.hpPercent <= 20) {
                    mutableScore.tempo += memberSpec.acePriority / 4;
                    mutableScore.tokens.add(BattleAiRationaleToken.ACE_EMERGENCY_OVERRIDE);
                } else {
                    mutableScore.risk += memberSpec.acePriority / 2;
                    mutableScore.future += memberSpec.acePriority / 5;
                    mutableScore.tokens.add(BattleAiRationaleToken.ACE_PRESERVED);
                }
            }
        }
        if (unitView2.hpPercent <= 25) {
            mutableScore.risk += 75;
        }
        if (bl = BattleAiUtilityEvaluator.recentSwitchTo(battleAiObservation, unitView2.actorKey)) {
            mutableScore.repetition += 150;
            mutableScore.tokens.add(BattleAiRationaleToken.SWITCH_LOOP);
        }
        return n3 >= 35 || bl2;
    }

    private static void applyRepetition(BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, MutableScore mutableScore) {
        int n = BattleAiUtilityEvaluator.recentActionCount(battleAiObservation, battleAiActionCandidate);
        if (n > 0) {
            mutableScore.repetition += 28 * n * n;
            mutableScore.tokens.add(BattleAiRationaleToken.REPEATED_ACTION);
        }
    }

    private static void applyNonDamageLimit(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, boolean bl, MutableScore mutableScore) {
        if (BattleAiUtilityEvaluator.isDamaging(battleAiActionCandidate) || battleAiObservation.consecutiveNonDamageActions < encounterSpec.maxConsecutiveNonDamageActions) {
            return;
        }
        if (bl) {
            mutableScore.tokens.add(BattleAiRationaleToken.GENUINE_NEW_VALUE);
            return;
        }
        mutableScore.repetition += 280;
        mutableScore.tokens.add(BattleAiRationaleToken.STALE_NON_DAMAGE_ACTION);
    }

    private static void applyPersona(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, BattleAiPolicyProjection battleAiPolicyProjection, MutableScore mutableScore) {
        if (!battleAiPolicyProjection.commissioned) {
            return;
        }
        UnifiedSkillRecord unifiedSkillRecord = battleAiActionCandidate.type == BattleAiActionCandidate.Type.SKILL ? BattleAiUtilityEvaluator.skill(battleAiActionCandidate.skillRuntimeId) : null;
        boolean bl = unifiedSkillRecord != null && unifiedSkillRecord.power > 0;
        boolean bl2 = unifiedSkillRecord != null && (BattleAiUtilityEvaluator.producesStatus(unifiedSkillRecord.mechanicsType) || BattleAiUtilityEvaluator.isBuff(unifiedSkillRecord.mechanicsType));
        boolean bl3 = false;
        int n = battleAiPolicyProjection.personaPreferenceBonus + battleAiPolicyProjection.phasePreferenceBonus;
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.DAMAGE) && bl) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_DAMAGE);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.SETUP) && bl2) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_SETUP);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.CONTROL) && unifiedSkillRecord != null && BattleAiUtilityEvaluator.producesStatus(unifiedSkillRecord.mechanicsType)) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_CONTROL);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.TEMPO) && BattleAiUtilityEvaluator.isTempo(battleAiActionCandidate, unifiedSkillRecord)) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_TEMPO);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.ATTRITION) && unifiedSkillRecord != null && (BattleAiUtilityEvaluator.isLifeSteal(unifiedSkillRecord.mechanicsType) || BattleAiUtilityEvaluator.isRegeneration(unifiedSkillRecord.mechanicsType) || BattleAiUtilityEvaluator.isDirectHeal(unifiedSkillRecord.mechanicsType))) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_ATTRITION);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.EXPLOIT) && unifiedSkillRecord != null && BattleAiUtilityEvaluator.isExploit(unifiedSkillRecord.mechanicsType)) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_EXPLOIT);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.SWITCH) && battleAiActionCandidate.type == BattleAiActionCandidate.Type.SWITCH) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_TEMPO);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.FINISHER) && bl && BattleAiUtilityEvaluator.finisherWindow(battleAiObservation, battleAiActionCandidate, unifiedSkillRecord)) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_FINISHER);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.OFF_ELEMENT) && bl && BattleAiUtilityEvaluator.offElement(battleAiObservation, battleAiActionCandidate, unifiedSkillRecord)) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_OFF_ELEMENT);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.FORTIFY) && unifiedSkillRecord != null && BattleAiUtilityEvaluator.isFortify(unifiedSkillRecord.mechanicsType)) {
            mutableScore.persona += n * 2;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_DEFENSE);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.DEFENSE_CONVERSION) && unifiedSkillRecord != null && "consume_defense_power".equals(unifiedSkillRecord.mechanicsType)) {
            mutableScore.persona += n * 2;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_DEFENSE);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.CLEANSE) && BattleAiUtilityEvaluator.isCleanseCandidate(battleAiActionCandidate, unifiedSkillRecord)) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_CLEANSE);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.PUNISH_PASSIVE) && bl) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_PUNISH);
            bl3 = true;
        }
        if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.ACE_RELEASE) && BattleAiUtilityEvaluator.aceCandidate(encounterSpec, battleAiObservation, battleAiActionCandidate)) {
            mutableScore.persona += n;
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_ACE);
            bl3 = true;
        } else if (battleAiPolicyProjection.prefers(BattleAiPolicyBias.ACE_PRESERVE) && BattleAiUtilityEvaluator.aceCandidate(encounterSpec, battleAiObservation, battleAiActionCandidate)) {
            mutableScore.persona = mutableScore.persona + (battleAiActionCandidate.type == BattleAiActionCandidate.Type.SWITCH ? -Math.max(1, n / 2) : Math.max(1, n / 3));
            mutableScore.tokens.add(BattleAiRationaleToken.PERSONA_ACE);
            bl3 = true;
        }
        if (bl3 && !"NONE".equals(battleAiPolicyProjection.phaseKey)) {
            mutableScore.tokens.add(BattleAiRationaleToken.PHASE_POLICY);
        }
    }

    private static boolean isTempo(BattleAiActionCandidate battleAiActionCandidate, UnifiedSkillRecord unifiedSkillRecord) {
        return battleAiActionCandidate.type == BattleAiActionCandidate.Type.SWITCH || unifiedSkillRecord != null && ("exhaust_pp".equals(unifiedSkillRecord.mechanicsType) || "pp_refund".equals(unifiedSkillRecord.mechanicsType) || "apply_status".equals(unifiedSkillRecord.mechanicsType) && ("bound".equals(unifiedSkillRecord.status) || "agility_down".equals(unifiedSkillRecord.status) || "tier_lock".equals(unifiedSkillRecord.status)));
    }

    private static boolean finisherWindow(BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, UnifiedSkillRecord unifiedSkillRecord) {
        BattleAiObservation.UnitView unitView = BattleAiUtilityEvaluator.requireUnit(battleAiObservation, battleAiActionCandidate.target);
        return unitView.hpPercent <= 40 || unifiedSkillRecord.power >= 130 || unifiedSkillRecord.tier >= 2;
    }

    private static boolean offElement(BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, UnifiedSkillRecord unifiedSkillRecord) {
        BattleAiObservation.UnitView unitView = BattleAiUtilityEvaluator.requireUnit(battleAiObservation, battleAiActionCandidate.actor);
        return unifiedSkillRecord.combatElementId >= 0 && unitView.combatElementId >= 0 && unifiedSkillRecord.combatElementId != unitView.combatElementId;
    }

    private static boolean isFortify(String string) {
        return "defense_stack".equals(string) || "defense_reflect".equals(string) || "damage_reduction_chance".equals(string);
    }

    private static boolean isCleanseCandidate(BattleAiActionCandidate battleAiActionCandidate, UnifiedSkillRecord unifiedSkillRecord) {
        if (unifiedSkillRecord != null && BattleAiUtilityEvaluator.isCleanse(unifiedSkillRecord.mechanicsType)) {
            return true;
        }
        if (battleAiActionCandidate.type != BattleAiActionCandidate.Type.ITEM) {
            return false;
        }
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().requireActive(battleAiActionCandidate.itemKey);
        return "cleanse_status".equals(unifiedItemRecord.mechanicKey);
    }

    private static boolean aceCandidate(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate) {
        int n = battleAiActionCandidate.type == BattleAiActionCandidate.Type.SWITCH ? battleAiActionCandidate.switchMemberSlot : BattleAiUtilityEvaluator.requireUnit((BattleAiObservation)battleAiObservation, (BattleAiActorKey)battleAiActionCandidate.actor).memberSlot;
        BattleAiEncounterCatalog.MemberSpec memberSpec = BattleAiUtilityEvaluator.member(encounterSpec.encounterKey, n);
        return memberSpec != null && memberSpec.acePriority > 0;
    }

    private static int controlledJitter(BattleAiEncounterCatalog.EncounterSpec encounterSpec, BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate, long l) {
        int n = Math.max(0, encounterSpec.controlledRandomnessBand);
        if (n == 0) {
            return 0;
        }
        String string = l + "|" + battleAiObservation.encounterKey + "|" + battleAiObservation.turn + "|" + String.valueOf(battleAiObservation.activeActor) + "|" + battleAiObservation.phaseKey + "|" + battleAiActionCandidate.actionKey;
        int n2 = n * 2 + 1;
        return Math.floorMod(string.hashCode(), n2) - n;
    }

    private static int matchupValue(BattleAiObservation.UnitView unitView, BattleAiObservation.UnitView unitView2) {
        int n = BattleAiUtilityEvaluator.relationScore(BattleAiUtilityEvaluator.elementRelation(unitView.combatElementId, unitView2.combatElementId));
        for (BattleAiObservation.SkillView skillView : unitView.skills) {
            UnifiedSkillRecord unifiedSkillRecord = BattleAiUtilityEvaluator.skill(skillView.runtimeId);
            if (unifiedSkillRecord == null || unifiedSkillRecord.power <= 0 || !skillView.usable) continue;
            n = Math.max(n, BattleAiUtilityEvaluator.relationScore(BattleAiUtilityEvaluator.elementRelation(unifiedSkillRecord.combatElementId, unitView2.combatElementId)));
        }
        return n;
    }

    private static int relationScore(int n) {
        return n > 0 ? 55 : (n < 0 ? -50 : 0);
    }

    private static int elementRelation(int n, int n2) {
        if (n < 0 || n2 < 0) {
            return 0;
        }
        if (BattleAiUtilityEvaluator.beats(n, n2)) {
            return 1;
        }
        return BattleAiUtilityEvaluator.beats(n2, n) ? -1 : 0;
    }

    private static boolean beats(int n, int n2) {
        return n == 0 && n2 == 1 || n == 1 && n2 == 2 || n == 2 && n2 == 3 || n == 3 && n2 == 0 || n == 5 && n2 == 6 || n == 6 && n2 == 4 || n == 4 && n2 == 5;
    }

    private static UnifiedSkillRecord skill(int n) {
        UnifiedSkillRecord unifiedSkillRecord = UnifiedLietHoaSkillCatalog.instance().byRuntimeId(n);
        return unifiedSkillRecord == null ? UnifiedSkillCatalog.instance().byRuntimeId(n) : unifiedSkillRecord;
    }

    private static BattleAiObservation.UnitView requireUnit(BattleAiObservation battleAiObservation, BattleAiActorKey battleAiActorKey) {
        for (BattleAiObservation.UnitView unitView : battleAiObservation.ownRoster) {
            if (!unitView.actorKey.equals(battleAiActorKey)) continue;
            return unitView;
        }
        for (BattleAiObservation.UnitView unitView : battleAiObservation.visibleOpponents) {
            if (!unitView.actorKey.equals(battleAiActorKey)) continue;
            return unitView;
        }
        throw new IllegalStateException("AI candidate references hidden unit " + String.valueOf(battleAiActorKey));
    }

    private static BattleAiObservation.UnitView firstAlive(List<BattleAiObservation.UnitView> list) {
        for (BattleAiObservation.UnitView unitView : list) {
            if (!unitView.alive) continue;
            return unitView;
        }
        return null;
    }

    private static BattleAiObservation.SkillView ownSkill(BattleAiObservation.UnitView unitView, String string) {
        for (BattleAiObservation.SkillView skillView : unitView.skills) {
            if (!skillView.skillKey.equals(string)) continue;
            return skillView;
        }
        return null;
    }

    private static BattleAiEncounterCatalog.MemberSpec member(String string, int n) {
        for (BattleAiEncounterCatalog.MemberSpec memberSpec : BattleAiEncounterCatalog.instance().members(string)) {
            if (memberSpec.memberSlot != n) continue;
            return memberSpec;
        }
        return null;
    }

    private static int buffCount(BattleAiObservation.UnitView unitView) {
        int n = 0;
        for (BattleAiObservation.StatusView statusView : unitView.statuses) {
            if (statusView.bank != 0) continue;
            ++n;
        }
        return n;
    }

    private static int unifiedDefenseStacks(BattleAiObservation.UnitView unitView) {
        for (BattleAiObservation.StatusView statusView : unitView.statuses) {
            if (statusView.bank != 0 || statusView.effectId != 4) continue;
            return Math.max(1, statusView.stacks);
        }
        return 0;
    }

    private static int debuffCount(BattleAiObservation.UnitView unitView) {
        int n = 0;
        for (BattleAiObservation.StatusView statusView : unitView.statuses) {
            if (statusView.bank == 0) continue;
            ++n;
        }
        return n;
    }

    private static int dangerousControlCount(BattleAiObservation.UnitView unitView) {
        int n = 0;
        for (BattleAiObservation.StatusView statusView : unitView.statuses) {
            if ((statusView.bank != 1 || statusView.effectId != 2 && statusView.effectId != 8 && statusView.effectId != 9 && statusView.effectId != 10) && (statusView.bank != 2 || statusView.effectId != 0 && statusView.effectId != 3 && statusView.effectId != 4 && statusView.effectId != 6)) continue;
            ++n;
        }
        return n;
    }

    private static boolean hasSemanticStatus(BattleAiObservation.UnitView unitView, String string) {
        int n;
        int n2;
        switch (string) {
            case "seeded_damage": {
                n2 = 1;
                n = 0;
                break;
            }
            case "dazed": {
                n2 = 1;
                n = 1;
                break;
            }
            case "entangled": {
                n2 = 1;
                n = 2;
                break;
            }
            case "accuracy_down": {
                n2 = 1;
                n = 4;
                break;
            }
            case "agility_down": {
                n2 = 1;
                n = 5;
                break;
            }
            case "damage_down": {
                n2 = 1;
                n = 6;
                break;
            }
            case "defense_down": {
                n2 = 1;
                n = 7;
                break;
            }
            case "ghost_mirror": {
                n2 = 1;
                n = 8;
                break;
            }
            case "confusion": {
                n2 = 1;
                n = 9;
                break;
            }
            case "paralysis": {
                n2 = 1;
                n = 10;
                break;
            }
            case "petrified": {
                n2 = 2;
                n = 0;
                break;
            }
            case "charmed": {
                n2 = 2;
                n = 3;
                break;
            }
            case "bound": {
                n2 = 2;
                n = 4;
                break;
            }
            case "corrosion": {
                n2 = 2;
                n = 5;
                break;
            }
            case "tier_lock": {
                n2 = 2;
                n = 6;
                break;
            }
            case "agility_up": {
                n2 = 0;
                n = 7;
                break;
            }
            case "strength_up": {
                n2 = 0;
                n = 10;
                break;
            }
            default: {
                return false;
            }
        }
        for (BattleAiObservation.StatusView statusView : unitView.statuses) {
            if (statusView.bank != n2 || statusView.effectId != n) continue;
            return true;
        }
        return false;
    }

    private static int missingPp(BattleAiObservation.UnitView unitView) {
        int n = 0;
        for (BattleAiObservation.SkillView skillView : unitView.skills) {
            if (!skillView.exactPpKnown || skillView.maxPp <= 0) continue;
            n += Math.max(0, skillView.maxPp - skillView.currentPp);
        }
        return n;
    }

    private static int namedInteger(String string, String string2, int n) {
        Matcher matcher = JSON_INTEGER.matcher(string == null ? "" : string);
        while (matcher.find()) {
            if (!string2.equals(matcher.group(1))) continue;
            return Integer.parseInt(matcher.group(2));
        }
        return n;
    }

    private static int recentActionCount(BattleAiObservation battleAiObservation, BattleAiActionCandidate battleAiActionCandidate) {
        int n = 0;
        for (int i = battleAiObservation.memoryEvents.size() - 1; i >= 0 && i >= battleAiObservation.memoryEvents.size() - 6; --i) {
            String[] stringArray = battleAiObservation.memoryEvents.get(i).split("\\|", -1);
            if (stringArray.length < 6 || !battleAiActionCandidate.actor.toString().equals(stringArray[2])) continue;
            if (battleAiActionCandidate.type == BattleAiActionCandidate.Type.SKILL && "SKILL_REVEALED".equals(stringArray[1]) && battleAiActionCandidate.skillKey.equals(stringArray[4])) {
                ++n;
                continue;
            }
            if (battleAiActionCandidate.type != BattleAiActionCandidate.Type.ITEM || !"ITEM_USED".equals(stringArray[1]) || !battleAiActionCandidate.itemKey.equals(stringArray[4])) continue;
            ++n;
        }
        return n;
    }

    private static boolean recentSwitchTo(BattleAiObservation battleAiObservation, BattleAiActorKey battleAiActorKey) {
        for (int i = battleAiObservation.memoryEvents.size() - 1; i >= 0 && i >= battleAiObservation.memoryEvents.size() - 4; --i) {
            String[] stringArray = battleAiObservation.memoryEvents.get(i).split("\\|", -1);
            if (stringArray.length < 4 || !"SWITCH_OBSERVED".equals(stringArray[1]) || !battleAiActorKey.toString().equals(stringArray[3])) continue;
            return true;
        }
        return false;
    }

    private static boolean isDamaging(BattleAiActionCandidate battleAiActionCandidate) {
        if (battleAiActionCandidate.type != BattleAiActionCandidate.Type.SKILL) {
            return false;
        }
        UnifiedSkillRecord unifiedSkillRecord = BattleAiUtilityEvaluator.skill(battleAiActionCandidate.skillRuntimeId);
        return unifiedSkillRecord != null && unifiedSkillRecord.power > 0;
    }

    private static boolean isDirectHeal(String string) {
        return "direct_heal".equals(string);
    }

    private static boolean restoresHp(String string) {
        return "restore_hp".equals(string) || "restore_hp_pp".equals(string);
    }

    private static boolean restoresPp(String string) {
        return "restore_pp".equals(string) || "restore_hp_pp".equals(string);
    }

    private static boolean isRegeneration(String string) {
        return "heal_regeneration".equals(string) || "cleanse_regeneration".equals(string) || "heal_reflect_chance".equals(string);
    }

    private static boolean isCleanse(String string) {
        return "cleanse_immunity".equals(string) || "cleanse_regeneration".equals(string) || "cleanse_on_hit".equals(string);
    }

    private static boolean isLifeSteal(String string) {
        return "life_steal".equals(string) || "corrosion_life_steal".equals(string) || "corrosion_detonate".equals(string) || "corrosion_storm".equals(string);
    }

    private static boolean producesStatus(String string) {
        return "apply_status".equals(string) || "first_action_status".equals(string) || "low_hp_power_status".equals(string) || "detonate_or_apply".equals(string) || "status_or_power".equals(string) || "corrosion_life_steal".equals(string);
    }

    private static boolean isExploit(String string) {
        return "consume_for_power".equals(string) || "conditional_power".equals(string) || "conditional_pierce".equals(string) || "status_or_power".equals(string) || "corrosion_life_steal".equals(string) || "corrosion_detonate".equals(string) || "corrosion_storm".equals(string) || "detonate_or_apply".equals(string);
    }

    private static boolean isBuff(String string) {
        return "next_attack".equals(string) || "tradeoff_buff".equals(string) || "defense_reflect".equals(string) || "defense_stack".equals(string) || "damage_reduction_chance".equals(string) || "pp_overdrive".equals(string) || "tradeoff_speed".equals(string) || "self_buff_on_hit".equals(string) || "repeat_buff".equals(string);
    }

    private static final class MutableScore {
        int immediate;
        int survival;
        int setup;
        int tempo;
        int resource;
        int future;
        int risk;
        int repetition;
        int persona;
        final Set<BattleAiRationaleToken> tokens = new LinkedHashSet<BattleAiRationaleToken>();

        private MutableScore() {
        }
    }
}

