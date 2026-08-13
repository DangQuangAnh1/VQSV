/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntUnaryOperator;
import vqsv.status.RainbowControlMechanics;
import vqsv.status.RainbowStatusCatalog;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;
import vqsv.status.StatusState;

public final class RainbowCharmCorrosionMechanics {
    public static final String SKILL_TWINE = "CV-SKILL-00";
    public static final String SKILL_PIERCING_THORN = "CV-SKILL-01";
    public static final String SKILL_SEED_DETONATION = "CV-SKILL-02";
    public static final String SKILL_LEAF_BLADE = "CV-SKILL-03";
    public static final String SKILL_PLANT_STORM = "CV-SKILL-04";
    public static final String SKILL_WATER_PILLAR = "CV-SKILL-20";
    public static final String SKILL_CLOSE_WATER_ORB = "CV-SKILL-22";
    public static final String SKILL_SEA_GOD_REVENGE = "CV-SKILL-24";
    public static final String VQSV4_SKILL_TWINE = "V4-SKILL-00";
    public static final String VQSV4_SKILL_PIERCING_THORN = "V4-SKILL-01";
    public static final String VQSV4_SKILL_SEED_DETONATION = "V4-SKILL-02";
    public static final String VQSV4_SKILL_LEAF_BLADE = "V4-SKILL-03";
    public static final String VQSV4_SKILL_PLANT_STORM = "V4-SKILL-04";
    public static final String VQSV4_SKILL_WATER_PILLAR = "V4-SKILL-20";
    public static final String VQSV4_SKILL_CLOSE_WATER_ORB = "V4-SKILL-22";
    public static final String VQSV4_SKILL_SEA_GOD_REVENGE = "V4-SKILL-24";
    public static final int CHARMED_ID = 3;
    public static final int CORROSION_ID = 5;
    public static final int CHARM_CAPTURE_BONUS_POINTS = 30;
    public static final int CHARM_OUTGOING_DAMAGE_REDUCTION_PERCENT = 15;
    private static final int[] CORROSION_TICK_PERCENTS = new int[]{3, 6, 9};
    private static final Map<String, SkillRule> SKILLS;

    private RainbowCharmCorrosionMechanics() {
    }

    public static Map<String, SkillRule> skills() {
        return SKILLS;
    }

    public static SkillRule skill(String string) {
        return string == null ? null : SKILLS.get(string);
    }

    public static ApplyResult apply(ApplyInput applyInput) {
        if (applyInput == null || applyInput.target == null) {
            return new ApplyResult(ApplyOutcome.INVALID_TARGET, 0, -1, 0, 0);
        }
        SkillRule skillRule = RainbowCharmCorrosionMechanics.skill(applyInput.stableSkillKey);
        if (skillRule == null) {
            return new ApplyResult(ApplyOutcome.UNKNOWN_SKILL, 0, -1, 0, 0);
        }
        int n = RainbowCharmCorrosionMechanics.statusId(skillRule.type);
        if (n < 0) {
            return new ApplyResult(ApplyOutcome.NOT_AN_APPLY_SKILL, 0, -1, 0, 0);
        }
        if (!applyInput.attackHit) {
            return new ApplyResult(ApplyOutcome.ATTACK_MISSED, 0, n, RainbowCharmCorrosionMechanics.currentTurns(applyInput.target, n), 0);
        }
        StatusInstance statusInstance = applyInput.target.get(2, n);
        if (skillRule.type == SkillType.CORROSION_LIFE_STEAL && statusInstance != null) {
            return new ApplyResult(ApplyOutcome.ALREADY_ACTIVE_CONSUMER_BRANCH, 0, n, statusInstance.remainingTurns, 0);
        }
        int n2 = skillRule.chance;
        if (n2 < 100 && applyInput.chanceProjection != null) {
            n2 = RainbowCharmCorrosionMechanics.clampPercent(applyInput.chanceProjection.applyAsInt(n2));
        }
        if (n2 < 100 && !RainbowControlMechanics.exactRollPasses(applyInput.roll, n2)) {
            return new ApplyResult(ApplyOutcome.CHANCE_FAILED, n2, n, statusInstance == null ? 0 : statusInstance.remainingTurns, 0);
        }
        int n3 = skillRule.duration;
        if (applyInput.halveDuration) {
            n3 /= 2;
        }
        n3 = Math.max(1, n3);
        int n4 = 0;
        int n5 = 0;
        if (skillRule.type == SkillType.CORROSION_STORM) {
            n4 = 1;
            n5 = RainbowCharmCorrosionMechanics.corrosionTickDamage(applyInput.targetMaxHp, 0, applyInput.corrosionDamageBonusPercent);
            --n3;
        }
        if (n3 > 0) {
            StatusDefinition statusDefinition = RainbowStatusCatalog.instance().bySource(n);
            if (statusDefinition == null) {
                throw new IllegalStateException("Approved Rainbow status is missing: " + n);
            }
            int n6 = n == 3 ? skillRule.value : CORROSION_TICK_PERCENTS[0];
            applyInput.target.put(new StatusInstance(statusDefinition, n3, 0, n6, 0, 1, applyInput.sourceSide, applyInput.sourceSlot, skillRule.sourceNumericSkillId, RainbowCharmCorrosionMechanics.packCorrosionElapsed(n4)));
        } else {
            applyInput.target.remove(2, n);
        }
        return new ApplyResult(ApplyOutcome.APPLIED, n2, n, n3, n5);
    }

    public static int beforeOutgoingDirectDamage(StatusState statusState, int n) {
        StatusInstance statusInstance;
        int n2 = Math.max(0, n);
        StatusInstance statusInstance2 = statusInstance = statusState == null ? null : statusState.get(2, 3);
        if (statusInstance == null || n2 == 0) {
            return n2;
        }
        int n3 = Math.max(0, Math.min(100, statusInstance.primaryValue));
        return Math.max(1, n2 * (100 - n3) / 100);
    }

    public static boolean blocksRun(StatusState statusState) {
        return statusState != null && statusState.has(2, 3);
    }

    public static int captureBonusPoints(StatusState statusState) {
        return RainbowCharmCorrosionMechanics.blocksRun(statusState) ? 30 : 0;
    }

    public static CharmPowerPlan planCharmPower(String string, StatusState statusState) {
        SkillRule skillRule = RainbowCharmCorrosionMechanics.skill(string);
        if (skillRule == null) {
            return new CharmPowerPlan(PlanOutcome.UNKNOWN_SKILL, 0, null, null, false);
        }
        if (skillRule.type != SkillType.CHARM_POWER_CONSUME) {
            return new CharmPowerPlan(PlanOutcome.WRONG_CONSUMER, skillRule.basePower, null, null, false);
        }
        StatusInstance statusInstance = statusState == null ? null : statusState.get(2, 3);
        return new CharmPowerPlan(PlanOutcome.READY, statusInstance == null ? skillRule.basePower : skillRule.conditionalPower, statusState, statusInstance, statusInstance != null);
    }

    public static boolean commitCharmPower(CharmPowerPlan charmPowerPlan, boolean bl) {
        if (charmPowerPlan == null || charmPowerPlan.outcome != PlanOutcome.READY || !bl || !charmPowerPlan.consumeOnCommit || charmPowerPlan.target == null) {
            return false;
        }
        StatusInstance statusInstance = charmPowerPlan.target.get(2, 3);
        return statusInstance == charmPowerPlan.observed && charmPowerPlan.target.remove(2, 3);
    }

    public static CorrosionLifeStealPlan planCorrosionLifeSteal(String string, StatusState statusState) {
        SkillRule skillRule = RainbowCharmCorrosionMechanics.skill(string);
        if (skillRule == null) {
            return new CorrosionLifeStealPlan(PlanOutcome.UNKNOWN_SKILL, false, 0, 0);
        }
        if (skillRule.type != SkillType.CORROSION_LIFE_STEAL) {
            return new CorrosionLifeStealPlan(PlanOutcome.WRONG_CONSUMER, false, 0, 0);
        }
        boolean bl = statusState != null && statusState.has(2, 5);
        return new CorrosionLifeStealPlan(PlanOutcome.READY, bl, skillRule.value, skillRule.cap);
    }

    public static int corrosionLifeStealHealing(CorrosionLifeStealPlan corrosionLifeStealPlan, boolean bl, int n, int n2) {
        if (corrosionLifeStealPlan == null || corrosionLifeStealPlan.outcome != PlanOutcome.READY || !corrosionLifeStealPlan.corrosionActiveAtPlan || !bl) {
            return 0;
        }
        return RainbowCharmCorrosionMechanics.cappedHealing(n, corrosionLifeStealPlan.healPercent, n2, corrosionLifeStealPlan.capMaxHpPercent);
    }

    public static CorrosionDetonationPlan planCorrosionDetonation(String string, StatusState statusState, int n, int n2) {
        SkillRule skillRule = RainbowCharmCorrosionMechanics.skill(string);
        if (skillRule == null) {
            return new CorrosionDetonationPlan(PlanOutcome.UNKNOWN_SKILL, statusState, null, 0, 0, 0);
        }
        if (skillRule.type != SkillType.CORROSION_DETONATE) {
            return new CorrosionDetonationPlan(PlanOutcome.WRONG_CONSUMER, statusState, null, 0, 0, 0);
        }
        StatusInstance statusInstance = statusState == null ? null : statusState.get(2, 5);
        int n3 = 0;
        int n4 = 0;
        if (statusInstance != null) {
            int n5 = RainbowCharmCorrosionMechanics.corrosionElapsed(statusInstance);
            n4 = Math.min(Math.max(0, statusInstance.remainingTurns), CORROSION_TICK_PERCENTS.length - n5);
            for (int i = n5; i < n5 + n4; ++i) {
                n3 += RainbowCharmCorrosionMechanics.corrosionTickDamage(n, i, n2);
            }
        }
        return new CorrosionDetonationPlan(PlanOutcome.READY, statusState, statusInstance, n3, skillRule.value, skillRule.cap);
    }

    public static int commitCorrosionDetonation(CorrosionDetonationPlan corrosionDetonationPlan, boolean bl) {
        if (corrosionDetonationPlan == null || corrosionDetonationPlan.outcome != PlanOutcome.READY || !bl || corrosionDetonationPlan.target == null || corrosionDetonationPlan.observed == null) {
            return 0;
        }
        StatusInstance statusInstance = corrosionDetonationPlan.target.get(2, 5);
        if (statusInstance != corrosionDetonationPlan.observed) {
            return 0;
        }
        corrosionDetonationPlan.target.remove(2, 5);
        return corrosionDetonationPlan.damageRequest;
    }

    public static int corrosionDetonationHealing(CorrosionDetonationPlan corrosionDetonationPlan, int n, int n2) {
        if (corrosionDetonationPlan == null || corrosionDetonationPlan.outcome != PlanOutcome.READY) {
            return 0;
        }
        return RainbowCharmCorrosionMechanics.cappedHealing(n, corrosionDetonationPlan.healPercent, n2, corrosionDetonationPlan.capMaxHpPercent);
    }

    public static int conditionalDefenseIgnorePercent(String string, StatusState statusState) {
        SkillRule skillRule = RainbowCharmCorrosionMechanics.skill(string);
        return skillRule != null && skillRule.type == SkillType.CORROSION_PIERCE && statusState != null && statusState.has(2, 5) ? skillRule.value : 0;
    }

    public static int corrosionStormHealing(String string, int n, int n2) {
        SkillRule skillRule = RainbowCharmCorrosionMechanics.skill(string);
        if (skillRule == null || skillRule.type != SkillType.CORROSION_STORM) {
            return 0;
        }
        return RainbowCharmCorrosionMechanics.cappedHealing(n, skillRule.value, n2, skillRule.cap);
    }

    public static TickResult tickActiveOwner(StatusState statusState, int n, int n2, int n3) {
        boolean bl;
        if (statusState == null) {
            return new TickResult(false, false, 0, 0, 0, 0);
        }
        StatusInstance statusInstance = statusState.get(2, n);
        if (statusInstance == null) {
            return new TickResult(false, false, 0, 0, 0, 0);
        }
        if (n != 3 && n != 5) {
            return new TickResult(false, false, statusInstance.remainingTurns, 0, 0, 0);
        }
        StatusInstance statusInstance2 = statusInstance.copy();
        int n4 = 0;
        int n5 = 0;
        if (n == 5 && (n5 = RainbowCharmCorrosionMechanics.corrosionElapsed(statusInstance)) < CORROSION_TICK_PERCENTS.length) {
            n4 = RainbowCharmCorrosionMechanics.corrosionTickDamage(n2, n5, n3);
            statusInstance2.flags = RainbowCharmCorrosionMechanics.packCorrosionElapsed(++n5);
        }
        statusInstance2.remainingTurns = Math.max(0, statusInstance2.remainingTurns - 1);
        boolean bl2 = bl = statusInstance2.remainingTurns <= 0 || n == 5 && n5 >= CORROSION_TICK_PERCENTS.length;
        if (bl) {
            statusState.remove(2, n);
        } else {
            statusState.put(statusInstance2);
        }
        return new TickResult(true, bl, bl ? 0 : statusInstance2.remainingTurns, n4, 0, n5);
    }

    public static int corrosionTickDamage(int n, int n2, int n3) {
        if (n <= 0 || n2 < 0 || n2 >= CORROSION_TICK_PERCENTS.length) {
            return 0;
        }
        int n4 = RainbowCharmCorrosionMechanics.roundedPercent(n, CORROSION_TICK_PERCENTS[n2], true);
        return RainbowCharmCorrosionMechanics.roundedPercent(n4, 100 + Math.max(0, n3), true);
    }

    public static int cappedHealing(int n, int n2, int n3, int n4) {
        int n5 = RainbowCharmCorrosionMechanics.roundedPercent(Math.max(0, n), Math.max(0, n2), false);
        int n6 = RainbowCharmCorrosionMechanics.roundedPercent(Math.max(0, n3), Math.max(0, n4), false);
        return Math.max(0, Math.min(n5, n6));
    }

    public static int corrosionElapsed(StatusInstance statusInstance) {
        return statusInstance == null ? 0 : Math.max(0, Math.min(CORROSION_TICK_PERCENTS.length, statusInstance.flags));
    }

    public static int packCorrosionElapsed(int n) {
        return Math.max(0, Math.min(CORROSION_TICK_PERCENTS.length, n));
    }

    private static int statusId(SkillType skillType) {
        if (skillType == SkillType.APPLY_CHARM) {
            return 3;
        }
        if (skillType == SkillType.APPLY_CORROSION || skillType == SkillType.CORROSION_LIFE_STEAL || skillType == SkillType.CORROSION_STORM) {
            return 5;
        }
        return -1;
    }

    private static int currentTurns(StatusState statusState, int n) {
        StatusInstance statusInstance = statusState.get(2, n);
        return statusInstance == null ? 0 : statusInstance.remainingTurns;
    }

    private static int roundedPercent(int n, int n2, boolean bl) {
        long l = Math.max(0L, (long)n) * Math.max(0L, (long)n2);
        int n3 = l > 214748364700L ? Integer.MAX_VALUE : (int)((l + 50L) / 100L);
        return bl && n > 0 && n2 > 0 ? Math.max(1, n3) : n3;
    }

    private static int clampPercent(int n) {
        return Math.max(0, Math.min(100, n));
    }

    private static void register(Map<String, SkillRule> map, SkillRule skillRule) {
        if (map.put(skillRule.stableSkillKey, skillRule) != null) {
            throw new IllegalStateException("Duplicate Rainbow Skill " + skillRule.stableSkillKey);
        }
    }

    static {
        LinkedHashMap<String, SkillRule> linkedHashMap = new LinkedHashMap<String, SkillRule>();
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_TWINE, 0, SkillType.APPLY_CORROSION, 60, 60, 100, 3, 3, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_PIERCING_THORN, 1, SkillType.CORROSION_LIFE_STEAL, 90, 90, 30, 3, 35, 8));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_SEED_DETONATION, 2, SkillType.CORROSION_DETONATE, 110, 110, 0, 0, 50, 12));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_LEAF_BLADE, 3, SkillType.CORROSION_PIERCE, 140, 140, 0, 0, 20, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_PLANT_STORM, 4, SkillType.CORROSION_STORM, 160, 160, 100, 3, 50, 5));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_WATER_PILLAR, 20, SkillType.APPLY_CHARM, 90, 90, 25, 3, 15, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_CLOSE_WATER_ORB, 22, SkillType.APPLY_CHARM, 110, 110, 60, 2, 15, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(SKILL_SEA_GOD_REVENGE, 24, SkillType.CHARM_POWER_CONSUME, 185, 220, 0, 0, 0, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_TWINE, 101, SkillType.APPLY_CORROSION, 60, 60, 100, 3, 3, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_PIERCING_THORN, 102, SkillType.CORROSION_LIFE_STEAL, 90, 90, 30, 3, 35, 8));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_SEED_DETONATION, 103, SkillType.CORROSION_DETONATE, 110, 110, 0, 0, 50, 12));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_LEAF_BLADE, 104, SkillType.CORROSION_PIERCE, 140, 140, 0, 0, 20, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_PLANT_STORM, 105, SkillType.CORROSION_STORM, 170, 170, 100, 3, 50, 5));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_WATER_PILLAR, 121, SkillType.APPLY_CHARM, 90, 90, 25, 3, 15, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_CLOSE_WATER_ORB, 123, SkillType.APPLY_CHARM, 110, 110, 60, 2, 15, 0));
        RainbowCharmCorrosionMechanics.register(linkedHashMap, new SkillRule(VQSV4_SKILL_SEA_GOD_REVENGE, 125, SkillType.CHARM_POWER_CONSUME, 185, 220, 0, 0, 0, 0));
        SKILLS = Collections.unmodifiableMap(linkedHashMap);
    }

    public static final class SkillRule {
        public final String stableSkillKey;
        public final int sourceNumericSkillId;
        public final SkillType type;
        public final int basePower;
        public final int conditionalPower;
        public final int chance;
        public final int duration;
        public final int value;
        public final int cap;

        private SkillRule(String string, int n, SkillType skillType, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.stableSkillKey = string;
            this.sourceNumericSkillId = n;
            this.type = skillType;
            this.basePower = n2;
            this.conditionalPower = n3;
            this.chance = n4;
            this.duration = n5;
            this.value = n6;
            this.cap = n7;
        }
    }

    public static final class ApplyInput {
        public final String stableSkillKey;
        public final StatusState target;
        public final int targetMaxHp;
        public final boolean attackHit;
        public final int roll;
        public final int sourceSide;
        public final int sourceSlot;
        public final boolean halveDuration;
        public final IntUnaryOperator chanceProjection;
        public final int corrosionDamageBonusPercent;

        public ApplyInput(String string, StatusState statusState, int n, boolean bl, int n2, int n3, int n4, boolean bl2, IntUnaryOperator intUnaryOperator, int n5) {
            this.stableSkillKey = string;
            this.target = statusState;
            this.targetMaxHp = Math.max(0, n);
            this.attackHit = bl;
            this.roll = n2;
            this.sourceSide = n3;
            this.sourceSlot = n4;
            this.halveDuration = bl2;
            this.chanceProjection = intUnaryOperator;
            this.corrosionDamageBonusPercent = Math.max(0, n5);
        }
    }

    public static final class ApplyResult {
        public final ApplyOutcome outcome;
        public final int chance;
        public final int statusNumericId;
        public final int remainingTurns;
        public final int immediateDamageRequest;

        private ApplyResult(ApplyOutcome applyOutcome, int n, int n2, int n3, int n4) {
            this.outcome = applyOutcome;
            this.chance = n;
            this.statusNumericId = n2;
            this.remainingTurns = n3;
            this.immediateDamageRequest = n4;
        }
    }

    public static enum ApplyOutcome {
        APPLIED,
        ATTACK_MISSED,
        CHANCE_FAILED,
        ALREADY_ACTIVE_CONSUMER_BRANCH,
        NOT_AN_APPLY_SKILL,
        UNKNOWN_SKILL,
        INVALID_TARGET;

    }

    public static enum SkillType {
        APPLY_CHARM,
        CHARM_POWER_CONSUME,
        APPLY_CORROSION,
        CORROSION_LIFE_STEAL,
        CORROSION_DETONATE,
        CORROSION_PIERCE,
        CORROSION_STORM;

    }

    public static final class CharmPowerPlan {
        public final PlanOutcome outcome;
        public final int power;
        private final StatusState target;
        private final StatusInstance observed;
        private final boolean consumeOnCommit;

        private CharmPowerPlan(PlanOutcome planOutcome, int n, StatusState statusState, StatusInstance statusInstance, boolean bl) {
            this.outcome = planOutcome;
            this.power = n;
            this.target = statusState;
            this.observed = statusInstance;
            this.consumeOnCommit = bl;
        }
    }

    public static enum PlanOutcome {
        READY,
        UNKNOWN_SKILL,
        WRONG_CONSUMER;

    }

    public static final class CorrosionLifeStealPlan {
        public final PlanOutcome outcome;
        public final boolean corrosionActiveAtPlan;
        public final int healPercent;
        public final int capMaxHpPercent;

        private CorrosionLifeStealPlan(PlanOutcome planOutcome, boolean bl, int n, int n2) {
            this.outcome = planOutcome;
            this.corrosionActiveAtPlan = bl;
            this.healPercent = n;
            this.capMaxHpPercent = n2;
        }
    }

    public static final class CorrosionDetonationPlan {
        public final PlanOutcome outcome;
        public final int damageRequest;
        public final int healPercent;
        public final int capMaxHpPercent;
        private final StatusState target;
        private final StatusInstance observed;

        private CorrosionDetonationPlan(PlanOutcome planOutcome, StatusState statusState, StatusInstance statusInstance, int n, int n2, int n3) {
            this.outcome = planOutcome;
            this.target = statusState;
            this.observed = statusInstance;
            this.damageRequest = n;
            this.healPercent = n2;
            this.capMaxHpPercent = n3;
        }
    }

    public static final class TickResult {
        public final boolean changed;
        public final boolean expired;
        public final int remainingTurns;
        public final int requestedDamage;
        public final int committedDamage;
        public final int elapsedTicks;

        private TickResult(boolean bl, boolean bl2, int n, int n2, int n3, int n4) {
            this.changed = bl;
            this.expired = bl2;
            this.remainingTurns = n;
            this.requestedDamage = n2;
            this.committedDamage = n3;
            this.elapsedTicks = n4;
        }

        public TickResult withCommittedDamage(int n) {
            return new TickResult(this.changed, this.expired, this.remainingTurns, this.requestedDamage, Math.max(0, n), this.elapsedTicks);
        }
    }
}

