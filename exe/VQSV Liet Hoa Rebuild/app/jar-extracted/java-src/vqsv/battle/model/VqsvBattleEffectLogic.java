/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.Arrays;
import java.util.function.BiFunction;
import java.util.function.IntUnaryOperator;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattlePendingDebuff;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.trait.PetTraitStatusAttemptBridge;
import vqsv.status.LietHoaBuffMechanics;
import vqsv.status.LietHoaDebuffMechanics;
import vqsv.status.LietHoaStatusCatalog;
import vqsv.status.RainbowControlMechanics;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;
import vqsv.status.StatusLifecycle;

public final class VqsvBattleEffectLogic {
    private VqsvBattleEffectLogic() {
    }

    static int applySourceBuff(BattleUnit battleUnit, int n, int n2, int n3) {
        return VqsvBattleEffectLogic.applySourceBuff(battleUnit, n, n2, n3, null);
    }

    static int applySourceBuff(BattleUnit battleUnit, int n, int n2, int n3, IntUnaryOperator intUnaryOperator) {
        if (n < 0 || n >= 15) {
            return 0;
        }
        LietHoaBuffMechanics.Rule rule = LietHoaBuffMechanics.require(n);
        int n4 = 0;
        int n5 = rule.primary;
        int n6 = rule.secondary;
        int n7 = 1;
        int n8 = rule.actionCharges;
        switch (n) {
            case 0: {
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], 15);
                break;
            }
            case 1: {
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], 25);
                n6 = 50;
                break;
            }
            case 2: {
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], 15);
                n6 = 10;
                break;
            }
            case 3: {
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.maxHp(), 7);
                n4 = VqsvBattleEffectLogic.projectHealing(intUnaryOperator, VqsvBattleEffectLogic.percentOf(battleUnit.maxHp(), 8));
                break;
            }
            case 4: {
                StatusInstance statusInstance = battleUnit.statusState.get(0, n);
                int n9 = statusInstance == null ? 0 : statusInstance.stackCount;
                n7 = Math.min(rule.stackCap, n9 + LietHoaBuffMechanics.producerStacks(n, n3));
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], rule.primary * n7);
                break;
            }
            case 5: {
                n5 = 30;
                n6 = 100;
                n4 = VqsvBattleEffectLogic.projectHealing(intUnaryOperator, VqsvBattleEffectLogic.percentOf(battleUnit.maxHp(), 10));
                break;
            }
            case 6: {
                n5 = 50;
                n6 = 50;
                break;
            }
            case 7: {
                int n10 = LietHoaBuffMechanics.producerValue(n, n3);
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[4], n10);
                n6 = n10;
                break;
            }
            case 8: {
                n5 = 40;
                break;
            }
            case 9: {
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[4], 50);
                n6 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], 25);
                break;
            }
            case 10: {
                int n11 = LietHoaBuffMechanics.producerValue(n, n3);
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[2], n11);
                n6 = n11;
                break;
            }
            case 11: {
                return 0;
            }
            case 12: {
                break;
            }
            case 13: {
                VqsvBattleEffectLogic.clearOneDebuff(battleUnit);
                n5 = VqsvBattleEffectLogic.percentOf(battleUnit.maxHp(), 5);
                break;
            }
            case 14: {
                VqsvBattleEffectLogic.clearDebuffs(battleUnit);
                break;
            }
            default: {
                throw new IllegalStateException("Unhandled unified Li\u1ec7t H\u1ecfa buff " + n);
            }
        }
        VqsvBattleEffectLogic.installBuff(battleUnit, n, rule.duration, n8, n5, n6, n7, n3);
        if (n4 > 0) {
            battleUnit.heal(n4);
        }
        return n4;
    }

    static void applyUnifiedSkillBuff(BattleUnit battleUnit, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7;
        int n8;
        if (battleUnit == null || n != 4 && n != 7) {
            throw new IllegalArgumentException("Unsupported unified Skill buff " + n);
        }
        int n9 = 1;
        if (n == 4) {
            StatusInstance statusInstance = battleUnit.statusState.get(0, n);
            int n10 = statusInstance == null ? 0 : statusInstance.stackCount;
            n9 = Math.min(Math.max(1, n5), n10 + Math.max(1, n4));
            n8 = Math.max(0, n3) * n9;
            n7 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], n8);
        } else {
            n8 = Math.max(0, n3);
            n7 = VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[4], n8);
        }
        VqsvBattleEffectLogic.installBuff(battleUnit, n, Math.max(1, n2), 0, n7, n8, n9, n6);
    }

    static int unifiedBuffStacks(BattleUnit battleUnit, int n) {
        StatusInstance statusInstance = battleUnit == null ? null : battleUnit.statusState.get(0, n);
        return statusInstance == null ? 0 : Math.max(0, statusInstance.stackCount);
    }

    static boolean consumeUnifiedSkillBuff(BattleUnit battleUnit, int n) {
        if (battleUnit == null || !battleUnit.hasBuff(n)) {
            return false;
        }
        VqsvBattleEffectLogic.clearSourceBuff(battleUnit, n);
        return true;
    }

    static boolean applyUnifiedParalysis(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3, int n4, int n5) {
        if (battleUnit == null || battleUnit2 == null || !RainbowControlMechanics.exactRollPasses(n4, n5)) {
            return false;
        }
        int n6 = n;
        if (battleUnit2.ownerSide == 0 && battleUnit2.sourcePassiveDebuffDurationHalve) {
            n6 /= 2;
        }
        n6 = Math.max(1, n6);
        StatusInstance statusInstance = battleUnit2.statusState.get(1, 10);
        if (statusInstance != null) {
            statusInstance.remainingTurns = Math.max(statusInstance.remainingTurns, n6);
            statusInstance.primaryValue = Math.max(0, n2);
            statusInstance.sourceSide = battleUnit.ownerSide;
            statusInstance.sourceSlot = battleUnit.formationSlot;
            statusInstance.sourceSkillId = n3;
        } else {
            battleUnit2.statusState.put(new StatusInstance(LietHoaStatusCatalog.instance().bySource(1, 10), n6, 0, Math.max(0, n2), 0, 1, battleUnit.ownerSide, battleUnit.formationSlot, n3, 0));
        }
        battleUnit2.projectStatusStateToLegacy();
        battleUnit2.restoreSourceStatusState();
        return true;
    }

    static boolean applyUnifiedSkillDebuff(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3, int n4) {
        if (battleUnit == null || battleUnit2 == null || battleUnit2.hasBuff(14)) {
            return false;
        }
        StatusDefinition statusDefinition = LietHoaStatusCatalog.instance().bySource(1, n);
        if (statusDefinition == null) {
            throw new IllegalArgumentException("Unsupported unified Skill debuff " + n);
        }
        int n5 = Math.max(1, n2);
        if (battleUnit2.ownerSide == 0 && battleUnit2.sourcePassiveDebuffDurationHalve) {
            n5 = Math.max(1, n5 / 2);
        }
        battleUnit2.statusState.put(new StatusInstance(statusDefinition, n5, 0, Math.max(0, n3), 0, 1, battleUnit.ownerSide, battleUnit.formationSlot, n4, 0));
        battleUnit2.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit2);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit2);
        return true;
    }

    static int tickSourceBuff(BattleUnit battleUnit, int n, int n2) {
        return VqsvBattleEffectLogic.tickSourceBuff(battleUnit, n, n2, null);
    }

    static int tickSourceBuff(BattleUnit battleUnit, int n, int n2, IntUnaryOperator intUnaryOperator) {
        if (!battleUnit.hasBuff(n)) {
            return 0;
        }
        int n3 = 0;
        switch (n) {
            case 3: {
                n3 = VqsvBattleEffectLogic.projectHealing(intUnaryOperator, Math.max(0, battleUnit.buffSlots[n][1]));
                battleUnit.heal(n3);
                break;
            }
            case 12: {
                return 0;
            }
            case 13: {
                n3 = VqsvBattleEffectLogic.projectHealing(intUnaryOperator, Math.max(0, battleUnit.buffSlots[n][1]));
                battleUnit.heal(n3);
                break;
            }
        }
        VqsvBattleEffectLogic.tickSourceBuffDuration(battleUnit, n, n2);
        return n3;
    }

    private static int projectHealing(IntUnaryOperator intUnaryOperator, int n) {
        int n2 = Math.max(0, n);
        return intUnaryOperator == null ? n2 : Math.max(0, intUnaryOperator.applyAsInt(n2));
    }

    private static int percentOf(int n, int n2) {
        return Math.max(0, n * Math.max(0, n2) / 100);
    }

    private static void installBuff(BattleUnit battleUnit, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        battleUnit.statusState.put(new StatusInstance(LietHoaStatusCatalog.instance().bySource(0, n), n2, n3, n4, n5, n6, battleUnit.ownerSide, battleUnit.formationSlot, n7, 0));
        battleUnit.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    static int applyNextDamagingSkillPower(BattleUnit battleUnit, int n, boolean bl) {
        if (!bl || !battleUnit.hasBuff(0)) {
            return -1;
        }
        StatusInstance statusInstance = battleUnit.statusState.get(0, 0);
        int n2 = statusInstance == null ? 190 : Math.max(0, statusInstance.secondaryValue);
        VqsvBattleEffectLogic.clearSourceBuff(battleUnit, 0);
        return Math.max(1, n * n2 / 100);
    }

    static int buffRemainingActions(BattleUnit battleUnit, int n) {
        StatusInstance statusInstance = battleUnit.statusState.get(0, n);
        return statusInstance == null ? 0 : Math.max(0, statusInstance.remainingActions);
    }

    static boolean consumeBuffAction(BattleUnit battleUnit, int n) {
        StatusInstance statusInstance = battleUnit.statusState.get(0, n);
        if (statusInstance == null || statusInstance.remainingActions <= 0) {
            return false;
        }
        StatusInstance statusInstance2 = statusInstance.copy();
        --statusInstance2.remainingActions;
        if (statusInstance2.remainingActions <= 0) {
            VqsvBattleEffectLogic.clearSourceBuff(battleUnit, n);
        } else {
            battleUnit.statusState.put(statusInstance2);
            battleUnit.projectStatusStateToLegacy();
        }
        return true;
    }

    static boolean exactRollPasses(int n, int n2) {
        return n >= 0 && n < Math.max(0, Math.min(100, n2));
    }

    static boolean buff5Reflects(BattleUnit battleUnit, int n) {
        return battleUnit != null && battleUnit.hasBuff(5) && VqsvBattleEffectLogic.exactRollPasses(n, battleUnit.buffSlots[5][1]);
    }

    static int tickSourceDebuff(BattleUnit battleUnit, int n, int n2) {
        return VqsvBattleEffectLogic.tickSourceDebuff(battleUnit, n, n2, null);
    }

    static int tickSourceDebuff(BattleUnit battleUnit, int n, int n2, IntUnaryOperator intUnaryOperator) {
        return VqsvBattleEffectLogic.tickSourceDebuff(battleUnit, n, n2, intUnaryOperator, null, null);
    }

    static int tickSourceDebuff(BattleUnit battleUnit, int n, int n2, IntUnaryOperator intUnaryOperator, BiFunction<Integer, Integer, BattleUnit> biFunction, BiFunction<BattleUnit, Integer, Integer> biFunction2) {
        if (!battleUnit.hasDebuff(n)) {
            return 0;
        }
        StatusInstance statusInstance = battleUnit.statusState.get(1, n);
        if (statusInstance == null) {
            return 0;
        }
        if (n == 8 || n == 9) {
            return 0;
        }
        int n3 = 0;
        switch (n) {
            case 0: {
                n3 = VqsvBattleEffectLogic.projectDamage(intUnaryOperator, Math.max(1, VqsvBattleEffectLogic.percentOf(battleUnit.maxHp(), statusInstance.primaryValue)));
                if (n3 <= 0) break;
                battleUnit.damage(n3);
                break;
            }
            case 3: {
                if (statusInstance.remainingTurns > 1) break;
                n3 = VqsvBattleEffectLogic.projectDamage(intUnaryOperator, Math.max(1, LietHoaDebuffMechanics.delayedDamage(statusInstance.flags)));
                if (n3 > 0) {
                    battleUnit.damage(n3);
                }
                BattleUnit battleUnit2 = biFunction == null ? null : biFunction.apply(statusInstance.sourceSide, statusInstance.sourceSlot);
                int n4 = LietHoaDebuffMechanics.delayedSourceSpeciesId(statusInstance.flags);
                if (battleUnit2 == null || !battleUnit2.alive() || battleUnit2.speciesId != n4) break;
                int n5 = VqsvBattleEffectLogic.percentOf(battleUnit2.maxHp(), statusInstance.secondaryValue);
                int n6 = biFunction2 == null ? n5 : Math.max(0, biFunction2.apply(battleUnit2, n5));
                battleUnit2.heal(n6);
                break;
            }
        }
        VqsvBattleEffectLogic.tickSourceDebuffDuration(battleUnit, n, n2);
        return n3;
    }

    private static int projectDamage(IntUnaryOperator intUnaryOperator, int n) {
        int n2 = Math.max(0, n);
        return intUnaryOperator == null ? n2 : Math.max(0, intUnaryOperator.applyAsInt(n2));
    }

    static int applyDamageFormulaHooks(BattleUnit battleUnit, BattleUnit battleUnit2, int n, boolean bl) {
        int n2;
        if (battleUnit.hasBuff(1)) {
            n += n * battleUnit.buffSlots[1][2] / 100;
        }
        if (battleUnit.hasDebuff(6)) {
            n2 = n;
            n -= n * battleUnit.debuffSlots[6][1] / 100;
            BattleUnit.addSourceRandomTrace("PORTED battle debuff6 Nhut Chi outgoing damage down percent=" + battleUnit.debuffSlots[6][1] + " damage=" + n2 + "->" + n + " source=game.b.b(target) attacker.p(6) formula");
        }
        if (!bl && battleUnit2.hasBuff(6)) {
            n2 = Math.max(0, battleUnit2.buffSlots[6][1]);
            int n3 = battleUnit.sourceRandomPercent("damage.buff6");
            if (n3 < n2) {
                int n4 = n;
                n = n * 50 / 100;
                BattleUnit.addSourceRandomTrace("INTENTIONAL battle buff6 Kien nhan incoming damage reduction roll=" + n3 + " chance=" + n2 + " reductionPercent=50 damage=" + n4 + "->" + n + " sourceDeviation=target buff params used instead of attacker.v[6]");
            }
        }
        if (battleUnit.hasBuff(8)) {
            n += n * battleUnit.buffSlots[8][1] / 100;
        }
        return n;
    }

    public static BattlePendingDebuff planTargetDebuff(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3, int n4) {
        return VqsvBattleEffectLogic.planTargetDebuff(battleUnit, battleUnit2, n, n2, n3, n4, null);
    }

    public static BattlePendingDebuff planTargetDebuff(BattleUnit battleUnit, BattleUnit battleUnit2, int n, int n2, int n3, int n4, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        int n5;
        int n6;
        int n7;
        if (n2 < 0 || n2 >= battleUnit2.debuffSlots.length) {
            return null;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
        LietHoaDebuffMechanics.ProducerRule producerRule = LietHoaDebuffMechanics.producer(n, n2);
        if (battleSkillRow == null || battleSkillRow.effectMode != 2 || producerRule == null) {
            return null;
        }
        if (n == 18 && battleUnit2.hasDebuff(2)) {
            return null;
        }
        if (battleUnit2.hasBuff(14)) {
            return null;
        }
        int n8 = producerRule.chance;
        if (petTraitStatusAttemptBridge == null) {
            n8 = battleUnit2.projectIncomingStatusChanceForHeldItem(n8);
        }
        PetTraitStatusAttemptBridge.Attempt attempt = petTraitStatusAttemptBridge == null ? null : petTraitStatusAttemptBridge.project(VqsvBattleEffectLogic.lietHoaStatusKey(n2), n8, producerRule.duration, producerRule.primary);
        int n9 = n7 = attempt == null ? n8 : attempt.effectiveChancePercent();
        if (n7 < 100) {
            n6 = battleUnit.sourceRandomPercent("damage.debuff");
            int n10 = n5 = attempt == null ? VqsvBattleEffectLogic.exactRollPasses(n6, n7) : attempt.passes(n6);
            if (n5 == 0) {
                if (petTraitStatusAttemptBridge != null) {
                    petTraitStatusAttemptBridge.after(attempt, attempt.failedOutcome(n6));
                }
                return null;
            }
        }
        if (n == 7 && battleUnit2.hasDebuff(0)) {
            StatusInstance statusInstance = battleUnit2.statusState.get(1, 0);
            n5 = statusInstance == null ? 0 : Math.max(0, statusInstance.remainingTurns);
            int n11 = VqsvBattleEffectLogic.percentOf(battleUnit2.maxHp(), producerRule.primary) * n5;
            return new BattlePendingDebuff(battleUnit, battleUnit2, n2, n, n4, battleUnit.ownerSide, battleUnit.formationSlot, battleUnit.speciesId, BattlePendingDebuff.Operation.DETONATE_AND_CLEAR, n11, 0);
        }
        n6 = n2 == 3 ? VqsvBattleEffectLogic.delayedStatusDamage(battleUnit, battleUnit2, producerRule.primary) : 0;
        return new BattlePendingDebuff(battleUnit, battleUnit2, n2, n, n4, battleUnit.ownerSide, battleUnit.formationSlot, battleUnit.speciesId, BattlePendingDebuff.Operation.APPLY_OR_REFRESH, 0, n6, attempt == null ? producerRule.duration : attempt.durationTurns, attempt == null ? producerRule.primary : attempt.magnitudePercent, petTraitStatusAttemptBridge, attempt);
    }

    private static String lietHoaStatusKey(int n) {
        switch (n) {
            case 0: {
                return "seeded_damage";
            }
            case 1: {
                return "dazed";
            }
            case 2: {
                return "entangled";
            }
            case 3: {
                return "poison";
            }
            case 4: {
                return "accuracy_down";
            }
            case 5: {
                return "agility_down";
            }
            case 6: {
                return "damage_down";
            }
            case 7: {
                return "defense_down";
            }
            case 8: {
                return "ghost_mirror";
            }
            case 9: {
                return "confusion";
            }
            case 10: {
                return "paralysis";
            }
        }
        return "";
    }

    static int targetDefenseForSourceFormula(BattleUnit battleUnit) {
        return Math.max(0, battleUnit.currentStats[3]);
    }

    static int debuffRemainingActions(BattleUnit battleUnit, int n) {
        StatusInstance statusInstance = battleUnit.statusState.get(1, n);
        return statusInstance == null ? 0 : Math.max(0, statusInstance.remainingActions);
    }

    static boolean consumeDebuffAction(BattleUnit battleUnit, int n) {
        StatusInstance statusInstance = battleUnit.statusState.get(1, n);
        if (statusInstance == null || statusInstance.remainingActions <= 0) {
            return false;
        }
        StatusInstance statusInstance2 = statusInstance.copy();
        --statusInstance2.remainingActions;
        if (statusInstance2.remainingActions <= 0) {
            VqsvBattleEffectLogic.clearSourceDebuff(battleUnit, n);
        } else {
            battleUnit.statusState.put(statusInstance2);
            battleUnit.projectStatusStateToLegacy();
        }
        return true;
    }

    static int delayedStatusDamage(BattleUnit battleUnit, BattleUnit battleUnit2, int n) {
        byte by;
        if (battleUnit == null || battleUnit2 == null) {
            return 0;
        }
        BattleUnit battleUnit3 = battleUnit.target;
        battleUnit.target = battleUnit2;
        int n2 = Math.max(1, battleUnit.sourceBaseAttackForCurrentTarget());
        battleUnit.target = battleUnit3;
        int n3 = Math.max(1, n2 * Math.max(0, n) / 100);
        if (battleUnit.hasBuff(1)) {
            n3 += n3 * battleUnit.buffSlots[1][2] / 100;
        }
        if (battleUnit.hasDebuff(6)) {
            n3 -= n3 * battleUnit.debuffSlots[6][1] / 100;
        }
        if (battleUnit.hasBuff(8)) {
            n3 += n3 * battleUnit.buffSlots[8][1] / 100;
        }
        if (battleUnit.ownerSide == 0 && battleUnit.sourcePassiveDamagePercent > 0) {
            n3 += n3 * battleUnit.sourcePassiveDamagePercent / 100;
        }
        if ((by = battleUnit.elementRelationTo(battleUnit2)) == 0) {
            n3 *= 3;
        } else if (by == 1) {
            n3 = n3 * 60 / 100;
        }
        return Math.max(1, n3);
    }

    static int pendingReflectDamage(BattleUnit battleUnit, BattleUnit battleUnit2, int n, boolean bl) {
        return 0;
    }

    static int applySkillPpHooks(BattleUnit battleUnit, int n) {
        int n2 = n;
        if (battleUnit.hasBuff(8)) {
            --n2;
        }
        return n2;
    }

    static void clearDebuffs(BattleUnit battleUnit) {
        StatusLifecycle.cleanseDebuffs(battleUnit.statusState);
        battleUnit.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    static int clearOneDebuff(BattleUnit battleUnit) {
        int[] nArray = battleUnit.activeStatusIds(1);
        if (nArray.length == 0) {
            return -1;
        }
        int n = nArray[0];
        battleUnit.statusState.remove(1, n);
        battleUnit.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
        return n;
    }

    static void clearBuffs(BattleUnit battleUnit) {
        battleUnit.statusState.clearBank(0);
        battleUnit.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    static boolean clearSourceBuffForSwitch(BattleUnit battleUnit, int n) {
        if (!battleUnit.hasBuff(n)) {
            return false;
        }
        VqsvBattleEffectLogic.clearSourceBuff(battleUnit, n);
        return true;
    }

    static void restoreStatsForCheck(BattleUnit battleUnit) {
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    static void restoreSourceStatusState(BattleUnit battleUnit) {
        battleUnit.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    static void commitPendingDebuff(BattlePendingDebuff battlePendingDebuff) {
        int n;
        BattleUnit battleUnit = battlePendingDebuff.target;
        int n2 = battlePendingDebuff.effectId;
        if (battlePendingDebuff.operation == BattlePendingDebuff.Operation.DETONATE_AND_CLEAR) {
            VqsvBattleEffectLogic.clearSourceDebuff(battleUnit, n2);
            return;
        }
        LietHoaDebuffMechanics.ProducerRule producerRule = LietHoaDebuffMechanics.producer(battlePendingDebuff.skillId, n2);
        if (producerRule == null) {
            return;
        }
        int n3 = n = battlePendingDebuff.projectedDuration >= 0 ? battlePendingDebuff.projectedDuration : producerRule.duration;
        if (battleUnit.ownerSide == 0 && battleUnit.sourcePassiveDebuffDurationHalve) {
            n /= 2;
        }
        n = Math.max(1, n);
        int n4 = 0;
        if (n2 == 3) {
            n4 = LietHoaDebuffMechanics.packDelayedPayload(Math.max(1, battlePendingDebuff.delayedDamage), battlePendingDebuff.sourceSpeciesId);
        }
        battleUnit.statusState.put(new StatusInstance(LietHoaStatusCatalog.instance().bySource(1, n2), n, producerRule.debuffId == 8 || producerRule.debuffId == 9 ? 1 : 0, battlePendingDebuff.projectedMagnitude >= 0 ? battlePendingDebuff.projectedMagnitude : producerRule.primary, producerRule.secondary, 1, battlePendingDebuff.sourceSide, battlePendingDebuff.sourceSlot, battlePendingDebuff.skillId, n4));
        battleUnit.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    static int removeBuffs(BattleUnit battleUnit, int n) {
        int[] nArray;
        int n2 = 0;
        for (int n3 : nArray = battleUnit.activeStatusIds(0)) {
            if (n2 >= Math.max(0, n)) break;
            if (!battleUnit.statusState.remove(0, n3)) continue;
            ++n2;
        }
        if (n2 > 0) {
            battleUnit.projectStatusStateToLegacy();
            VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
            VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
        }
        return n2;
    }

    static boolean removeDebuff(BattleUnit battleUnit, int n) {
        if (battleUnit == null || n < 0 || !battleUnit.statusState.remove(1, n)) {
            return false;
        }
        battleUnit.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
        return true;
    }

    private static void tickSourceBuffDuration(BattleUnit battleUnit, int n, int n2) {
        if (!battleUnit.hasBuff(n)) {
            return;
        }
        if (battleUnit.buffSlots[n][0] > 0) {
            battleUnit.buffSlots[n][0] = BattleUnit.toShort(battleUnit.buffSlots[n][0] - 1);
        }
        if (battleUnit.buffSlots[n][0] <= 0) {
            VqsvBattleEffectLogic.clearSourceBuff(battleUnit, n);
        } else {
            battleUnit.synchronizeStatusFromLegacy(0, n);
        }
    }

    private static void tickSourceDebuffDuration(BattleUnit battleUnit, int n, int n2) {
        if (!battleUnit.hasDebuff(n)) {
            return;
        }
        if (battleUnit.debuffSlots[n][0] > 0) {
            battleUnit.debuffSlots[n][0] = BattleUnit.toShort(battleUnit.debuffSlots[n][0] - 1);
        }
        if (battleUnit.debuffSlots[n][0] <= 0) {
            VqsvBattleEffectLogic.clearSourceDebuff(battleUnit, n);
        } else {
            battleUnit.synchronizeStatusFromLegacy(1, n);
        }
    }

    private static void clearSourceBuff(BattleUnit battleUnit, int n) {
        if (n < 0 || n >= battleUnit.buffSlots.length) {
            return;
        }
        battleUnit.buffSlots[n][4] = 0;
        battleUnit.synchronizeStatusFromLegacy(0, n);
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    private static void clearSourceDebuff(BattleUnit battleUnit, int n) {
        if (n < 0 || n >= battleUnit.debuffSlots.length) {
            return;
        }
        battleUnit.debuffSlots[n][4] = 0;
        battleUnit.synchronizeStatusFromLegacy(1, n);
        VqsvBattleEffectLogic.restoreMutableStats(battleUnit);
        VqsvBattleEffectLogic.reapplyActiveStatEffects(battleUnit);
    }

    private static void restoreMutableStats(BattleUnit battleUnit) {
        battleUnit.currentStats[2] = battleUnit.baseStats[2];
        battleUnit.currentStats[3] = battleUnit.baseStats[3];
        battleUnit.currentStats[4] = battleUnit.baseStats[4];
    }

    private static void reapplyActiveStatEffects(BattleUnit battleUnit) {
        int n;
        int n2 = battleUnit.baseStats[2];
        int n3 = battleUnit.baseStats[3];
        int n4 = battleUnit.baseStats[4];
        if (battleUnit.rainbowCharmDefenseBonus() > 0) {
            n3 += Math.max(1, VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], battleUnit.rainbowCharmDefenseBonus()));
        }
        if (battleUnit.hasSourceHeldItem(1)) {
            n = Math.max(0, battleUnit.sourceHeldItemParam(1, 5, 0));
            n2 = n2 * (100 + n) / 100;
        }
        if (battleUnit.hasBuff(0)) {
            n3 += battleUnit.buffSlots[0][1];
        }
        if (battleUnit.hasBuff(1)) {
            n3 -= battleUnit.buffSlots[1][1];
        }
        if (battleUnit.hasBuff(2)) {
            n3 += battleUnit.buffSlots[2][1];
        }
        if (battleUnit.hasBuff(4)) {
            n3 += battleUnit.buffSlots[4][1];
        }
        if (battleUnit.hasBuff(7)) {
            n4 += battleUnit.buffSlots[7][1];
        }
        if (battleUnit.hasBuff(9)) {
            n4 += battleUnit.buffSlots[9][1];
            n3 -= battleUnit.buffSlots[9][2];
        }
        if (battleUnit.hasBuff(10)) {
            n2 += battleUnit.buffSlots[10][1];
        }
        n = 0;
        if (battleUnit.hasDebuff(1)) {
            n += battleUnit.debuffSlots[1][1];
        }
        if (battleUnit.hasDebuff(5)) {
            n += battleUnit.debuffSlots[5][1];
        }
        if (battleUnit.hasDebuff(10)) {
            n += battleUnit.debuffSlots[10][1];
        }
        n4 -= VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[4], n);
        int n5 = 0;
        if (battleUnit.hasDebuff(2)) {
            n5 += battleUnit.debuffSlots[2][1];
        }
        if (battleUnit.hasDebuff(7)) {
            n5 += battleUnit.debuffSlots[7][1];
        }
        battleUnit.currentStats[2] = BattleUnit.toShort(Math.max(0, n2));
        battleUnit.currentStats[3] = BattleUnit.toShort(Math.max(0, n3 -= VqsvBattleEffectLogic.percentOf(battleUnit.baseStats[3], n5)));
        n4 = RainbowControlMechanics.projectAgility(battleUnit.statusState, battleUnit.baseStats[4], n4);
        battleUnit.currentStats[4] = BattleUnit.toShort(Math.max(0, n4));
    }

    private static void resetEffectQueue(BattleUnit battleUnit, int n) {
        Arrays.fill(battleUnit.activeEffectQueue[n], (byte)-1);
        battleUnit.activeEffectCount[n] = 0;
    }

    private static void removeActiveEffect(BattleUnit battleUnit, int n, int n2) {
        if (n < 0 || n >= battleUnit.activeEffectQueue.length || n2 < 0 || n2 >= battleUnit.activeEffectQueue[n].length) {
            return;
        }
        if (battleUnit.activeEffectQueue[n][n2] != -1) {
            battleUnit.activeEffectQueue[n][n2] = -1;
            if (battleUnit.activeEffectCount[n] > 0) {
                battleUnit.activeEffectCount[n] = (byte)(battleUnit.activeEffectCount[n] - 1);
            }
        }
    }
}

