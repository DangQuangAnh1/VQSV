/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.function.IntUnaryOperator;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.trait.PetTraitStatusAttemptBridge;
import vqsv.battle.trait.PetTraitStatusOutcome;
import vqsv.status.RainbowCharmCorrosionMechanics;
import vqsv.status.RainbowControlMechanics;
import vqsv.status.StatusInstance;

public final class UnifiedSkillMechanics {
    private UnifiedSkillMechanics() {
    }

    public static Prepared prepare(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord) {
        return UnifiedSkillMechanics.prepare(battleUnit, battleUnit2, unifiedSkillRecord, null);
    }

    public static Prepared prepare(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        boolean bl = battleUnit != null && battleUnit2 != null && battleUnit.currentStats[4] > battleUnit2.currentStats[4];
        return UnifiedSkillMechanics.prepare(battleUnit, battleUnit2, unifiedSkillRecord, bl, petTraitStatusAttemptBridge);
    }

    public static Prepared prepare(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, boolean bl, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        RainbowCharmCorrosionMechanics.CharmPowerPlan charmPowerPlan;
        int n;
        int n2;
        if (battleUnit == null || battleUnit2 == null || unifiedSkillRecord == null) {
            return null;
        }
        int n3 = UnifiedSkillMechanics.resolvedPower(battleUnit, battleUnit2, unifiedSkillRecord, bl);
        if ("random_power".equals(unifiedSkillRecord.mechanicsType)) {
            n2 = battleUnit.sourceRandomPercent("unified.skill." + unifiedSkillRecord.stableKey + ".random-power");
            n = Math.max(1, unifiedSkillRecord.maximumPower - unifiedSkillRecord.minimumPower + 1);
            n3 = Math.min(unifiedSkillRecord.maximumPower, unifiedSkillRecord.minimumPower + n2 * n / 100);
        }
        n2 = UnifiedSkillMechanics.resolvedDefenseIgnore(battleUnit2, unifiedSkillRecord);
        n = battleUnit.sourceRandomPercent("unified.skill." + unifiedSkillRecord.stableKey + ".effect");
        RainbowCharmCorrosionMechanics.CharmPowerPlan charmPowerPlan2 = charmPowerPlan = "consume_for_power".equals(unifiedSkillRecord.mechanicsType) && "charmed".equals(unifiedSkillRecord.status) ? RainbowCharmCorrosionMechanics.planCharmPower(unifiedSkillRecord.stableKey, battleUnit2.statusState) : null;
        if (charmPowerPlan != null) {
            n3 = charmPowerPlan.power;
        }
        RainbowCharmCorrosionMechanics.CorrosionLifeStealPlan corrosionLifeStealPlan = "corrosion_life_steal".equals(unifiedSkillRecord.mechanicsType) ? RainbowCharmCorrosionMechanics.planCorrosionLifeSteal(unifiedSkillRecord.stableKey, battleUnit2.statusState) : null;
        RainbowCharmCorrosionMechanics.CorrosionDetonationPlan corrosionDetonationPlan = "corrosion_detonate".equals(unifiedSkillRecord.mechanicsType) ? RainbowCharmCorrosionMechanics.planCorrosionDetonation(unifiedSkillRecord.stableKey, battleUnit2.statusState, battleUnit2.maxHp(), 0) : null;
        return new Prepared(battleUnit, battleUnit2, unifiedSkillRecord, bl, n3, n2, n, charmPowerPlan, corrosionLifeStealPlan, corrosionDetonationPlan, petTraitStatusAttemptBridge);
    }

    public static NoDamageResult resolveNoDamage(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord) {
        return UnifiedSkillMechanics.resolveNoDamage(battleUnit, battleUnit2, unifiedSkillRecord, n -> n);
    }

    public static NoDamageResult resolveNoDamage(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, IntUnaryOperator intUnaryOperator) {
        return UnifiedSkillMechanics.resolveNoDamage(battleUnit, battleUnit2, unifiedSkillRecord, intUnaryOperator, null);
    }

    public static NoDamageResult resolveNoDamage(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, IntUnaryOperator intUnaryOperator, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        if (battleUnit == null || unifiedSkillRecord == null || unifiedSkillRecord.power != 0) {
            return NoDamageResult.none();
        }
        if ("direct_heal".equals(unifiedSkillRecord.mechanicsType)) {
            BattleUnit battleUnit3;
            BattleUnit battleUnit4 = battleUnit3 = battleUnit2 == null ? battleUnit : battleUnit2;
            if (!battleUnit3.alive()) {
                return NoDamageResult.none();
            }
            int n = battleUnit3.hp();
            int n2 = UnifiedSkillMechanics.percent(battleUnit3.maxHp(), unifiedSkillRecord.value);
            int n3 = intUnaryOperator == null ? n2 : intUnaryOperator.applyAsInt(n2);
            battleUnit3.heal(Math.max(0, n3));
            return new NoDamageResult(Math.max(0, battleUnit3.hp() - n), false, battleUnit3, "direct_heal");
        }
        if ("apply_status".equals(unifiedSkillRecord.mechanicsType)) {
            BattleUnit battleUnit5 = battleUnit2;
            if (battleUnit5 == null || !battleUnit5.alive()) {
                return NoDamageResult.none();
            }
            boolean bl = battleUnit.currentStats[4] > battleUnit5.currentStats[4];
            int n = battleUnit.sourceRandomPercent("unified.skill." + unifiedSkillRecord.stableKey + ".effect");
            boolean bl2 = UnifiedSkillMechanics.applyStatus(battleUnit, battleUnit5, unifiedSkillRecord, true, bl, n, petTraitStatusAttemptBridge);
            return new NoDamageResult(0, bl2, battleUnit5, unifiedSkillRecord.status);
        }
        throw new IllegalStateException("Zero-Power unified Skill lacks handler: " + unifiedSkillRecord.stableKey + " / " + unifiedSkillRecord.mechanicsType);
    }

    private static int resolvedPower(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, boolean bl) {
        switch (unifiedSkillRecord.mechanicsType) {
            case "first_action_power": {
                return bl ? unifiedSkillRecord.conditionalPower : unifiedSkillRecord.power;
            }
            case "target_hp_power": {
                return battleUnit2.hp() * 2 < battleUnit2.maxHp() ? unifiedSkillRecord.conditionalPower : unifiedSkillRecord.power;
            }
            case "self_hp_damage": {
                return battleUnit.hp() * 2 < battleUnit.maxHp() ? unifiedSkillRecord.power * (100 + unifiedSkillRecord.value) / 100 : unifiedSkillRecord.power;
            }
            case "retaliation_power": {
                return battleUnit.receivedDamageSinceAction() ? unifiedSkillRecord.conditionalPower : unifiedSkillRecord.power;
            }
            case "low_hp_power_status": {
                return battleUnit.hp() * 100 < battleUnit.maxHp() * 35 ? unifiedSkillRecord.conditionalPower : unifiedSkillRecord.power;
            }
            case "conditional_power": 
            case "consume_for_power": {
                return battleUnit2.hasSemanticStatus(unifiedSkillRecord.status) ? unifiedSkillRecord.conditionalPower : unifiedSkillRecord.power;
            }
            case "consume_defense_power": {
                return unifiedSkillRecord.power + Math.min(unifiedSkillRecord.cap, battleUnit.unifiedBuffStacks(4)) * unifiedSkillRecord.value;
            }
        }
        return unifiedSkillRecord.power;
    }

    public static int resolvedPower(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord) {
        if (battleUnit == null || battleUnit2 == null || unifiedSkillRecord == null) {
            return 0;
        }
        boolean bl = battleUnit.currentStats[4] > battleUnit2.currentStats[4];
        return UnifiedSkillMechanics.resolvedPower(battleUnit, battleUnit2, unifiedSkillRecord, bl);
    }

    private static int resolvedDefenseIgnore(BattleUnit battleUnit, UnifiedSkillRecord unifiedSkillRecord) {
        if ("defense_pierce".equals(unifiedSkillRecord.mechanicsType)) {
            return unifiedSkillRecord.value;
        }
        if ("conditional_pierce".equals(unifiedSkillRecord.mechanicsType)) {
            return RainbowCharmCorrosionMechanics.conditionalDefenseIgnorePercent(unifiedSkillRecord.stableKey, battleUnit.statusState);
        }
        return 0;
    }

    private static boolean applyStatus(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, boolean bl, boolean bl2, int n, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        if (!bl || battleUnit2.hasBuff(14)) {
            return false;
        }
        if ("bleeding".equals(unifiedSkillRecord.status) || "sleep".equals(unifiedSkillRecord.status)) {
            int n2;
            int n3 = UnifiedSkillMechanics.statusChance(unifiedSkillRecord);
            PetTraitStatusAttemptBridge.Attempt attempt = UnifiedSkillMechanics.project(petTraitStatusAttemptBridge, unifiedSkillRecord.status, n3, unifiedSkillRecord.duration, unifiedSkillRecord.value);
            if (!UnifiedSkillMechanics.passes(petTraitStatusAttemptBridge, attempt, n)) {
                UnifiedSkillMechanics.failed(petTraitStatusAttemptBridge, attempt, n);
                return false;
            }
            int n4 = n2 = attempt == null ? unifiedSkillRecord.duration : attempt.durationTurns;
            if (battleUnit2.ownerSide == 0 && battleUnit2.sourcePassiveDebuffDurationHalve) {
                n2 /= 2;
            }
            boolean bl3 = battleUnit.applyVqsv4Status(battleUnit2, unifiedSkillRecord.status, Math.max(1, n2), attempt == null ? unifiedSkillRecord.value : attempt.magnitudePercent, unifiedSkillRecord.runtimeId, true);
            UnifiedSkillMechanics.after(petTraitStatusAttemptBridge, attempt, bl3);
            return bl3;
        }
        if ("petrified".equals(unifiedSkillRecord.status) || "bound".equals(unifiedSkillRecord.status) || "tier_lock".equals(unifiedSkillRecord.status)) {
            boolean bl4;
            int n5;
            int n6;
            RainbowControlMechanics.ProducerRule producerRule = RainbowControlMechanics.producer(unifiedSkillRecord.stableKey);
            int n7 = producerRule == null ? UnifiedSkillMechanics.statusChance(unifiedSkillRecord) : (bl2 ? producerRule.firstActionChance : producerRule.baseChance);
            PetTraitStatusAttemptBridge.Attempt attempt = UnifiedSkillMechanics.project(petTraitStatusAttemptBridge, unifiedSkillRecord.status, n7, n6 = producerRule == null ? unifiedSkillRecord.duration : producerRule.duration, n5 = producerRule == null ? unifiedSkillRecord.value : producerRule.value);
            if (!UnifiedSkillMechanics.passes(petTraitStatusAttemptBridge, attempt, n)) {
                UnifiedSkillMechanics.failed(petTraitStatusAttemptBridge, attempt, n);
                return false;
            }
            RainbowControlMechanics.ApplyResult applyResult = battleUnit.applyRainbowControlSkill(unifiedSkillRecord.stableKey, battleUnit2, bl, bl2, petTraitStatusAttemptBridge == null ? n : 0);
            boolean bl5 = bl4 = applyResult.outcome == RainbowControlMechanics.ApplyOutcome.APPLIED;
            if (bl4 && attempt != null) {
                UnifiedSkillMechanics.projectCommittedStatus(battleUnit2, unifiedSkillRecord.status, attempt);
            }
            UnifiedSkillMechanics.after(petTraitStatusAttemptBridge, attempt, bl4);
            return bl4;
        }
        if ("charmed".equals(unifiedSkillRecord.status) || "corrosion".equals(unifiedSkillRecord.status)) {
            RainbowCharmCorrosionMechanics.ApplyResult applyResult = UnifiedSkillMechanics.applyCharmCorrosionStatus(battleUnit, battleUnit2, unifiedSkillRecord, bl, n, petTraitStatusAttemptBridge);
            return applyResult != null && applyResult.outcome == RainbowCharmCorrosionMechanics.ApplyOutcome.APPLIED;
        }
        if ("paralysis".equals(unifiedSkillRecord.status)) {
            boolean bl6 = !battleUnit2.hasSemanticStatus("paralysis");
            int n8 = UnifiedSkillMechanics.statusChance(unifiedSkillRecord);
            PetTraitStatusAttemptBridge.Attempt attempt = UnifiedSkillMechanics.project(petTraitStatusAttemptBridge, unifiedSkillRecord.status, n8, unifiedSkillRecord.duration, unifiedSkillRecord.value);
            if (!UnifiedSkillMechanics.passes(petTraitStatusAttemptBridge, attempt, n)) {
                UnifiedSkillMechanics.failed(petTraitStatusAttemptBridge, attempt, n);
                return false;
            }
            boolean bl7 = battleUnit.applyUnifiedParalysis(battleUnit2, attempt == null ? unifiedSkillRecord.duration : attempt.durationTurns, attempt == null ? unifiedSkillRecord.value : attempt.magnitudePercent, unifiedSkillRecord.runtimeId, petTraitStatusAttemptBridge == null ? n : 0, attempt == null ? n8 : attempt.effectiveChancePercent());
            if (bl7) {
                battleUnit.tryExtendNewRainbowCharmParalysis(battleUnit2, bl6);
            }
            UnifiedSkillMechanics.after(petTraitStatusAttemptBridge, attempt, bl7);
            return bl7;
        }
        throw new IllegalStateException("Unknown unified status producer " + unifiedSkillRecord.stableKey + " -> " + unifiedSkillRecord.status);
    }

    private static RainbowCharmCorrosionMechanics.ApplyResult applyCharmCorrosionStatus(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, boolean bl, int n, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        boolean bl2;
        int n2;
        int n3;
        if (!bl || battleUnit2 == null || battleUnit2.hasBuff(14)) {
            return null;
        }
        RainbowCharmCorrosionMechanics.SkillRule skillRule = RainbowCharmCorrosionMechanics.skill(unifiedSkillRecord.stableKey);
        int n4 = skillRule == null ? UnifiedSkillMechanics.statusChance(unifiedSkillRecord) : skillRule.chance;
        PetTraitStatusAttemptBridge.Attempt attempt = UnifiedSkillMechanics.project(petTraitStatusAttemptBridge, unifiedSkillRecord.status, n4, n3 = skillRule == null ? unifiedSkillRecord.duration : skillRule.duration, n2 = skillRule == null ? unifiedSkillRecord.value : skillRule.value);
        if (!UnifiedSkillMechanics.passes(petTraitStatusAttemptBridge, attempt, n)) {
            UnifiedSkillMechanics.failed(petTraitStatusAttemptBridge, attempt, n);
            return null;
        }
        RainbowCharmCorrosionMechanics.ApplyResult applyResult = battleUnit.applyRainbowCharmCorrosionSkill(unifiedSkillRecord.stableKey, battleUnit2, bl, petTraitStatusAttemptBridge == null ? n : 0, null, battleUnit.rainbowCharmCorrosionBonus());
        boolean bl3 = bl2 = applyResult.outcome == RainbowCharmCorrosionMechanics.ApplyOutcome.APPLIED;
        if (bl2 && attempt != null) {
            UnifiedSkillMechanics.projectCommittedStatus(battleUnit2, unifiedSkillRecord.status, attempt);
        }
        UnifiedSkillMechanics.after(petTraitStatusAttemptBridge, attempt, bl2);
        return applyResult;
    }

    private static PetTraitStatusAttemptBridge.Attempt project(PetTraitStatusAttemptBridge petTraitStatusAttemptBridge, String string, int n, int n2, int n3) {
        return petTraitStatusAttemptBridge == null ? null : petTraitStatusAttemptBridge.project(string, n, n2, n3);
    }

    private static boolean passes(PetTraitStatusAttemptBridge petTraitStatusAttemptBridge, PetTraitStatusAttemptBridge.Attempt attempt, int n) {
        return petTraitStatusAttemptBridge == null || attempt.passes(n);
    }

    private static void failed(PetTraitStatusAttemptBridge petTraitStatusAttemptBridge, PetTraitStatusAttemptBridge.Attempt attempt, int n) {
        if (petTraitStatusAttemptBridge != null) {
            petTraitStatusAttemptBridge.after(attempt, attempt.failedOutcome(n));
        }
    }

    private static void after(PetTraitStatusAttemptBridge petTraitStatusAttemptBridge, PetTraitStatusAttemptBridge.Attempt attempt, boolean bl) {
        if (petTraitStatusAttemptBridge != null) {
            petTraitStatusAttemptBridge.after(attempt, bl ? PetTraitStatusOutcome.APPLIED : PetTraitStatusOutcome.FAILED_OTHER);
        }
    }

    private static int statusChance(UnifiedSkillRecord unifiedSkillRecord) {
        return Math.max(0, unifiedSkillRecord.statusChance >= 0 ? unifiedSkillRecord.statusChance : unifiedSkillRecord.chance);
    }

    private static void projectCommittedStatus(BattleUnit battleUnit, String string, PetTraitStatusAttemptBridge.Attempt attempt) {
        int n;
        int n2;
        if ("petrified".equals(string)) {
            n2 = 2;
            n = 0;
        } else if ("bound".equals(string)) {
            n2 = 2;
            n = 4;
        } else {
            return;
        }
        StatusInstance statusInstance = battleUnit.statusState.get(n2, n);
        if (statusInstance == null) {
            return;
        }
        int n3 = attempt.durationTurns;
        if (battleUnit.ownerSide == 0 && battleUnit.sourcePassiveDebuffDurationHalve) {
            n3 /= 2;
        }
        statusInstance.remainingTurns = Math.max(1, n3);
        statusInstance.primaryValue = Math.max(0, attempt.magnitudePercent);
        battleUnit.restoreSourceStatusState();
    }

    private static int percent(int n, int n2) {
        return Math.max(0, n) * Math.max(0, n2) / 100;
    }

    private static boolean applySecondaryStatus(BattleUnit battleUnit, BattleUnit battleUnit2, String string, int n, int n2, int n3, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        if (string == null || string.isEmpty() || battleUnit2 == null) {
            return false;
        }
        PetTraitStatusAttemptBridge.Attempt attempt = null;
        if (UnifiedSkillMechanics.isSecondaryDebuff(string) && (attempt = UnifiedSkillMechanics.project(petTraitStatusAttemptBridge, string, 100, n, n2)) != null) {
            string = attempt.statusKey;
            n = attempt.durationTurns;
            n2 = attempt.magnitudePercent;
        }
        boolean bl = switch (string) {
            case "defense_up" -> {
                battleUnit2.applyUnifiedSkillBuff(4, n, n2, 1, 1, n3);
                yield true;
            }
            case "agility_up" -> {
                battleUnit2.applyUnifiedSkillBuff(7, n, n2, 1, 1, n3);
                yield true;
            }
            case "damage_down", "strength_down" -> battleUnit.applyUnifiedSkillDebuff(battleUnit2, 6, n, n2, n3);
            case "agility_down" -> battleUnit.applyUnifiedSkillDebuff(battleUnit2, 5, n, n2, n3);
            case "defense_down" -> battleUnit.applyUnifiedSkillDebuff(battleUnit2, 7, n, n2, n3);
            default -> throw new IllegalStateException("Unknown secondary unified status " + string);
        };
        if (attempt != null) {
            UnifiedSkillMechanics.after(petTraitStatusAttemptBridge, attempt, bl);
        }
        return bl;
    }

    private static boolean isSecondaryDebuff(String string) {
        return "damage_down".equals(string) || "strength_down".equals(string) || "agility_down".equals(string) || "defense_down".equals(string);
    }

    private static int jsonStatusValue(String string, String string2) {
        int n;
        if (string == null || string.isEmpty()) {
            return 0;
        }
        String string3 = "\"" + string2 + "\":";
        int n2 = string.indexOf(string3);
        if (n2 < 0) {
            return 0;
        }
        for (n = n2 += string3.length(); n < string.length() && Character.isDigit(string.charAt(n)); ++n) {
        }
        return n == n2 ? 0 : Integer.parseInt(string.substring(n2, n));
    }

    public static final class Prepared {
        public final int power;
        public final int defenseIgnorePercent;
        private final BattleUnit attacker;
        private final BattleUnit target;
        private final UnifiedSkillRecord skill;
        private final boolean actedFirst;
        private final int effectRoll;
        private final RainbowCharmCorrosionMechanics.CharmPowerPlan charmPower;
        private final RainbowCharmCorrosionMechanics.CorrosionLifeStealPlan corrosionLeech;
        private final RainbowCharmCorrosionMechanics.CorrosionDetonationPlan detonation;
        private final PetTraitStatusAttemptBridge traitStatusBridge;
        private boolean committed;
        private int committedHealing;

        private Prepared(BattleUnit battleUnit, BattleUnit battleUnit2, UnifiedSkillRecord unifiedSkillRecord, boolean bl, int n, int n2, int n3, RainbowCharmCorrosionMechanics.CharmPowerPlan charmPowerPlan, RainbowCharmCorrosionMechanics.CorrosionLifeStealPlan corrosionLifeStealPlan, RainbowCharmCorrosionMechanics.CorrosionDetonationPlan corrosionDetonationPlan, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
            this.attacker = battleUnit;
            this.target = battleUnit2;
            this.skill = unifiedSkillRecord;
            this.actedFirst = bl;
            this.power = n;
            this.defenseIgnorePercent = Math.max(0, Math.min(100, n2));
            this.effectRoll = n3;
            this.charmPower = charmPowerPlan;
            this.corrosionLeech = corrosionLifeStealPlan;
            this.detonation = corrosionDetonationPlan;
            this.traitStatusBridge = petTraitStatusAttemptBridge;
        }

        public int commitAfterDamage(boolean bl, int n2) {
            return this.commitAfterDamage(bl, n2, n -> n);
        }

        public void commitOnUse() {
            if ("exhaust_pp".equals(this.skill.mechanicsType)) {
                this.attacker.exhaustAllSkillPp();
            }
        }

        public int commitAfterDamage(boolean bl, int n, IntUnaryOperator intUnaryOperator) {
            if (this.committed) {
                throw new IllegalStateException("Unified Skill committed twice: " + this.skill.stableKey);
            }
            this.committed = true;
            if (!bl) {
                return 0;
            }
            int n2 = 0;
            switch (this.skill.mechanicsType) {
                case "apply_status": 
                case "first_action_status": 
                case "low_hp_power_status": {
                    UnifiedSkillMechanics.applyStatus(this.attacker, this.target, this.skill, true, this.actedFirst, this.effectRoll, this.traitStatusBridge);
                    break;
                }
                case "defense_stack": {
                    this.attacker.applyUnifiedSkillBuff(4, this.skill.duration, this.skill.value, 1, this.skill.cap, this.skill.runtimeId);
                    break;
                }
                case "consume_defense_power": {
                    this.attacker.consumeUnifiedSkillBuff(4);
                    break;
                }
                case "self_buff_on_hit": {
                    this.attacker.applyUnifiedSkillBuff(7, this.skill.duration, this.skill.value, 1, 1, this.skill.runtimeId);
                    break;
                }
                case "cleanse_on_hit": {
                    this.attacker.clearOneDebuff();
                    break;
                }
                case "life_steal": {
                    this.healAttacker(RainbowCharmCorrosionMechanics.cappedHealing(n, this.skill.value, this.attacker.maxHp(), this.skill.cap), intUnaryOperator);
                    break;
                }
                case "pp_refund": {
                    if (!RainbowControlMechanics.exactRollPasses(this.effectRoll, this.skill.chance)) break;
                    this.attacker.restoreSkillPpForId(this.skill.runtimeId, this.skill.value);
                    break;
                }
                case "consume_for_power": {
                    if (this.attacker.commitRainbowCharmPower(this.charmPower, true) || !this.target.hasSemanticStatus(this.skill.status)) break;
                    this.target.removeSemanticStatus(this.skill.status);
                    break;
                }
                case "corrosion_life_steal": {
                    int n3 = RainbowCharmCorrosionMechanics.corrosionLifeStealHealing(this.corrosionLeech, true, n, this.attacker.maxHp());
                    if (n3 > 0) {
                        this.healAttacker(n3, intUnaryOperator);
                        UnifiedSkillMechanics.applySecondaryStatus(this.attacker, this.attacker, this.skill.secondaryStatus, this.skill.secondaryDuration, this.skill.secondaryValue, this.skill.runtimeId, this.traitStatusBridge);
                        break;
                    }
                    UnifiedSkillMechanics.applyCharmCorrosionStatus(this.attacker, this.target, this.skill, true, this.effectRoll, this.traitStatusBridge);
                    break;
                }
                case "corrosion_detonate": {
                    int n4 = this.attacker.commitRainbowCorrosionDetonation(this.detonation, true);
                    if (n4 <= 0 || !this.target.alive()) break;
                    int n5 = this.target.hp();
                    this.target.damage(n4);
                    n2 = Math.max(0, n5 - this.target.hp());
                    this.healAttacker(RainbowCharmCorrosionMechanics.corrosionDetonationHealing(this.detonation, n2, this.attacker.maxHp()), intUnaryOperator);
                    UnifiedSkillMechanics.applySecondaryStatus(this.attacker, this.target, this.skill.secondaryStatus, this.skill.secondaryDuration, this.skill.secondaryValue, this.skill.runtimeId, this.traitStatusBridge);
                    break;
                }
                case "corrosion_storm": {
                    RainbowCharmCorrosionMechanics.ApplyResult applyResult = UnifiedSkillMechanics.applyCharmCorrosionStatus(this.attacker, this.target, this.skill, true, this.effectRoll, this.traitStatusBridge);
                    if (applyResult == null || applyResult.immediateDamageRequest <= 0 || !this.target.alive()) break;
                    int n6 = this.target.hp();
                    this.target.damage(applyResult.immediateDamageRequest);
                    n2 = Math.max(0, n6 - this.target.hp());
                    this.healAttacker(RainbowCharmCorrosionMechanics.corrosionStormHealing(this.skill.stableKey, n2, this.attacker.maxHp()), intUnaryOperator);
                    int n7 = UnifiedSkillMechanics.jsonStatusValue(this.skill.secondaryStatusesJson, "damage_down");
                    int n8 = UnifiedSkillMechanics.jsonStatusValue(this.skill.secondaryStatusesJson, "agility_down");
                    if (n7 > 0) {
                        UnifiedSkillMechanics.applySecondaryStatus(this.attacker, this.target, "damage_down", this.skill.secondaryDuration, n7, this.skill.runtimeId, this.traitStatusBridge);
                    }
                    if (n8 <= 0) break;
                    UnifiedSkillMechanics.applySecondaryStatus(this.attacker, this.target, "agility_down", this.skill.secondaryDuration, n8, this.skill.runtimeId, this.traitStatusBridge);
                    break;
                }
                case "conditional_pierce": {
                    if (this.defenseIgnorePercent <= 0) break;
                    UnifiedSkillMechanics.applySecondaryStatus(this.attacker, this.target, this.skill.secondaryStatus, this.skill.secondaryDuration, this.skill.secondaryValue, this.skill.runtimeId, this.traitStatusBridge);
                    break;
                }
                case "defense_pierce": 
                case "first_action_power": 
                case "conditional_power": 
                case "damage": 
                case "random_power": 
                case "retaliation_power": 
                case "self_hp_damage": 
                case "target_hp_power": {
                    break;
                }
                case "exhaust_pp": {
                    this.attacker.exhaustAllSkillPp();
                    break;
                }
                default: {
                    throw new IllegalStateException("No unified Skill handler for " + this.skill.stableKey + " / " + this.skill.mechanicsType);
                }
            }
            return n2;
        }

        public int committedHealing() {
            return this.committedHealing;
        }

        private void healAttacker(int n, IntUnaryOperator intUnaryOperator) {
            int n2 = intUnaryOperator == null ? n : intUnaryOperator.applyAsInt(Math.max(0, n));
            int n3 = this.attacker.hp();
            this.attacker.heal(Math.max(0, n2));
            this.committedHealing += Math.max(0, this.attacker.hp() - n3);
        }
    }

    public static final class NoDamageResult {
        public final int healing;
        public final boolean statusApplied;
        public final BattleUnit target;
        public final String effect;

        private NoDamageResult(int n, boolean bl, BattleUnit battleUnit, String string) {
            this.healing = Math.max(0, n);
            this.statusApplied = bl;
            this.target = battleUnit;
            this.effect = string == null ? "" : string;
        }

        private static NoDamageResult none() {
            return new NoDamageResult(0, false, null, "");
        }
    }
}

