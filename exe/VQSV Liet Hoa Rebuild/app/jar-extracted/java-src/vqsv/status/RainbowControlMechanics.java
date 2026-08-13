/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import vqsv.status.RainbowStatusCatalog;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;
import vqsv.status.StatusState;

public final class RainbowControlMechanics {
    public static final String SKILL_THIET_CHUY = "CV-SKILL-05";
    public static final String SKILL_KIM_LOAI_LIET_TRAM = "CV-SKILL-09";
    public static final String SKILL_BAO_PHONG_TOAN_TRAN = "CV-SKILL-11";
    public static final String SKILL_THIEN_NO = "CV-SKILL-14";
    public static final String SKILL_PHONG_BE = "CV-SKILL-30";
    public static final String VQSV4_SKILL_THIET_CHUY = "V4-SKILL-05";
    public static final String VQSV4_SKILL_KIM_LOAI_LIET_TRAM = "V4-SKILL-09";
    public static final String VQSV4_SKILL_BAO_PHONG_TOAN_TRAN = "V4-SKILL-11";
    public static final String VQSV4_SKILL_THIEN_NO = "V4-SKILL-14";
    public static final int PETRIFIED_ID = 0;
    public static final int BOUND_ID = 4;
    public static final int TIER_LOCK_ID = 6;
    private static final Map<String, ProducerRule> PRODUCERS;

    private RainbowControlMechanics() {
    }

    public static Map<String, ProducerRule> producers() {
        return PRODUCERS;
    }

    public static ProducerRule producer(String string) {
        return string == null ? null : PRODUCERS.get(string);
    }

    public static ApplyResult apply(ApplyInput applyInput) {
        int n;
        if (applyInput == null || applyInput.target == null) {
            return new ApplyResult(ApplyOutcome.INVALID_TARGET, 0, -1, 0);
        }
        ProducerRule producerRule = RainbowControlMechanics.producer(applyInput.stableSkillKey);
        if (producerRule == null) {
            return new ApplyResult(ApplyOutcome.UNKNOWN_PRODUCER, 0, -1, 0);
        }
        if (!applyInput.attackHit) {
            return new ApplyResult(ApplyOutcome.ATTACK_MISSED, 0, producerRule.statusNumericId, 0);
        }
        StatusInstance statusInstance = applyInput.target.get(2, producerRule.statusNumericId);
        if (producerRule.noRefresh && statusInstance != null) {
            return new ApplyResult(ApplyOutcome.ALREADY_ACTIVE, 0, producerRule.statusNumericId, statusInstance.remainingTurns);
        }
        int n2 = n = applyInput.actedFirst ? producerRule.firstActionChance : producerRule.baseChance;
        if (!RainbowControlMechanics.exactRollPasses(applyInput.roll, n)) {
            return new ApplyResult(ApplyOutcome.CHANCE_FAILED, n, producerRule.statusNumericId, statusInstance == null ? 0 : statusInstance.remainingTurns);
        }
        int n3 = applyInput.halveDuration ? producerRule.duration / 2 : producerRule.duration;
        n3 = Math.max(1, n3);
        StatusDefinition statusDefinition = RainbowStatusCatalog.instance().bySource(producerRule.statusNumericId);
        if (statusDefinition == null) {
            throw new IllegalStateException("Approved control status is missing: " + producerRule.statusNumericId);
        }
        int n4 = producerRule.statusNumericId == 0 ? 1 : 0;
        applyInput.target.put(new StatusInstance(statusDefinition, n3, n4, producerRule.value, 0, 1, applyInput.sourceSide, applyInput.sourceSlot, producerRule.sourceNumericSkillId, 0));
        return new ApplyResult(ApplyOutcome.APPLIED, n, producerRule.statusNumericId, n3);
    }

    public static boolean exactRollPasses(int n, int n2) {
        return n >= 0 && n < Math.max(0, Math.min(100, n2));
    }

    public static int beforeIncomingDirectDamage(StatusState statusState, int n) {
        StatusInstance statusInstance;
        int n2 = Math.max(0, n);
        StatusInstance statusInstance2 = statusInstance = statusState == null ? null : statusState.get(2, 0);
        if (statusInstance == null || n2 == 0) {
            return n2;
        }
        int n3 = Math.max(0, Math.min(100, statusInstance.primaryValue));
        return Math.max(1, n2 * (100 - n3) / 100);
    }

    public static boolean consumePetrifiedAction(StatusState statusState) {
        if (statusState == null) {
            return false;
        }
        StatusInstance statusInstance = statusState.get(2, 0);
        if (statusInstance == null || statusInstance.remainingActions <= 0) {
            return false;
        }
        StatusInstance statusInstance2 = statusInstance.copy();
        --statusInstance2.remainingActions;
        statusInstance2.remainingTurns = Math.max(0, statusInstance2.remainingTurns - 1);
        if (statusInstance2.remainingActions <= 0 || statusInstance2.remainingTurns <= 0) {
            statusState.remove(2, 0);
        } else {
            statusState.put(statusInstance2);
        }
        return true;
    }

    public static int projectAgility(StatusState statusState, int n, int n2) {
        StatusInstance statusInstance;
        StatusInstance statusInstance2 = statusInstance = statusState == null ? null : statusState.get(2, 4);
        if (statusInstance == null) {
            return Math.max(0, n2);
        }
        int n3 = Math.max(0, statusInstance.primaryValue);
        int n4 = Math.max(0, n) * n3 / 100;
        return Math.max(0, n2 - n4);
    }

    public static boolean canUseSkillTier(StatusState statusState, int n) {
        return statusState == null || !statusState.has(2, 6) || n < 2 || n > 3;
    }

    public static TickResult tickActiveOwner(StatusState statusState, int n) {
        if (statusState == null) {
            return new TickResult(false, false, 0);
        }
        StatusInstance statusInstance = statusState.get(2, n);
        if (statusInstance == null || n == 0) {
            return new TickResult(false, false, statusInstance == null ? 0 : statusInstance.remainingTurns);
        }
        if (n != 4 && n != 6) {
            return new TickResult(false, false, statusInstance.remainingTurns);
        }
        StatusInstance statusInstance2 = statusInstance.copy();
        statusInstance2.remainingTurns = Math.max(0, statusInstance2.remainingTurns - 1);
        if (statusInstance2.remainingTurns <= 0) {
            statusState.remove(2, n);
            return new TickResult(true, true, 0);
        }
        statusState.put(statusInstance2);
        return new TickResult(true, false, statusInstance2.remainingTurns);
    }

    private static void register(Map<String, ProducerRule> map, ProducerRule producerRule) {
        if (map.put(producerRule.stableSkillKey, producerRule) != null) {
            throw new IllegalStateException("Duplicate Rainbow control producer " + producerRule.stableSkillKey);
        }
    }

    static {
        LinkedHashMap<String, ProducerRule> linkedHashMap = new LinkedHashMap<String, ProducerRule>();
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(SKILL_THIET_CHUY, 5, 0, 10, 10, 1, 30, false));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(SKILL_KIM_LOAI_LIET_TRAM, 9, 0, 25, 25, 1, 30, true));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(SKILL_BAO_PHONG_TOAN_TRAN, 11, 4, 100, 100, 2, 15, false));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(SKILL_THIEN_NO, 14, 4, 25, 40, 2, 15, false));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(SKILL_PHONG_BE, 30, 6, 60, 60, 2, 1, false));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(VQSV4_SKILL_THIET_CHUY, 106, 0, 10, 10, 1, 30, false));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(VQSV4_SKILL_KIM_LOAI_LIET_TRAM, 110, 0, 25, 25, 1, 30, true));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(VQSV4_SKILL_BAO_PHONG_TOAN_TRAN, 112, 4, 100, 100, 2, 15, false));
        RainbowControlMechanics.register(linkedHashMap, new ProducerRule(VQSV4_SKILL_THIEN_NO, 115, 4, 25, 40, 2, 15, false));
        PRODUCERS = Collections.unmodifiableMap(linkedHashMap);
    }

    public static final class ProducerRule {
        public final String stableSkillKey;
        public final int sourceNumericSkillId;
        public final int statusNumericId;
        public final int baseChance;
        public final int firstActionChance;
        public final int duration;
        public final int value;
        public final boolean noRefresh;

        private ProducerRule(String string, int n, int n2, int n3, int n4, int n5, int n6, boolean bl) {
            this.stableSkillKey = string;
            this.sourceNumericSkillId = n;
            this.statusNumericId = n2;
            this.baseChance = n3;
            this.firstActionChance = n4;
            this.duration = n5;
            this.value = n6;
            this.noRefresh = bl;
        }
    }

    public static final class ApplyInput {
        public final String stableSkillKey;
        public final StatusState target;
        public final boolean attackHit;
        public final boolean actedFirst;
        public final int roll;
        public final int sourceSide;
        public final int sourceSlot;
        public final boolean halveDuration;

        public ApplyInput(String string, StatusState statusState, boolean bl, boolean bl2, int n, int n2, int n3, boolean bl3) {
            this.stableSkillKey = string;
            this.target = statusState;
            this.attackHit = bl;
            this.actedFirst = bl2;
            this.roll = n;
            this.sourceSide = n2;
            this.sourceSlot = n3;
            this.halveDuration = bl3;
        }
    }

    public static final class ApplyResult {
        public final ApplyOutcome outcome;
        public final int chance;
        public final int statusNumericId;
        public final int remainingTurns;

        private ApplyResult(ApplyOutcome applyOutcome, int n, int n2, int n3) {
            this.outcome = applyOutcome;
            this.chance = n;
            this.statusNumericId = n2;
            this.remainingTurns = n3;
        }
    }

    public static enum ApplyOutcome {
        APPLIED,
        ATTACK_MISSED,
        CHANCE_FAILED,
        ALREADY_ACTIVE,
        UNKNOWN_PRODUCER,
        INVALID_TARGET;

    }

    public static final class TickResult {
        public final boolean changed;
        public final boolean expired;
        public final int remainingTurns;

        private TickResult(boolean bl, boolean bl2, int n) {
            this.changed = bl;
            this.expired = bl2;
            this.remainingTurns = n;
        }
    }
}

