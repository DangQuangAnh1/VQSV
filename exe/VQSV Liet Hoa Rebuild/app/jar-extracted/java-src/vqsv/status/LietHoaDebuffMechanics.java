/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

public final class LietHoaDebuffMechanics {
    public static final String BALANCE_VERSION = "unified-v5";
    private static final Rule[] RULES = new Rule[]{LietHoaDebuffMechanics.rule(0, 3, 3, 0, 0), LietHoaDebuffMechanics.rule(1, 2, 20, 0, 0), LietHoaDebuffMechanics.rule(2, 2, 10, 0, 0), LietHoaDebuffMechanics.rule(3, 2, 120, 8, 0), LietHoaDebuffMechanics.rule(4, 2, 15, 0, 0), LietHoaDebuffMechanics.rule(5, 2, 15, 0, 0), LietHoaDebuffMechanics.rule(6, 2, 15, 0, 0), LietHoaDebuffMechanics.rule(7, 2, 12, 0, 0), LietHoaDebuffMechanics.rule(8, 1, 40, 0, 1), LietHoaDebuffMechanics.rule(9, 1, 50, 0, 1), LietHoaDebuffMechanics.rule(10, 2, 20, 0, 0)};
    private static final ProducerRule[] PRODUCERS = new ProducerRule[119];

    private LietHoaDebuffMechanics() {
    }

    public static Rule require(int n) {
        if (n < 0 || n >= RULES.length) {
            throw new IllegalArgumentException("Unknown Li\u1ec7t H\u1ecfa debuff " + n);
        }
        return RULES[n];
    }

    public static ProducerRule producer(int n, int n2) {
        if (n < 0 || n >= PRODUCERS.length) {
            return null;
        }
        ProducerRule producerRule = PRODUCERS[n];
        return producerRule != null && producerRule.debuffId == n2 ? producerRule : null;
    }

    public static int actionSelfHitChance(int n) {
        return n == 8 || n == 9 ? LietHoaDebuffMechanics.require((int)n).primary : 0;
    }

    public static int immediatePower(int n, boolean bl, int n2) {
        switch (n) {
            case 1: {
                return 75;
            }
            case 7: {
                return 105;
            }
            case 18: {
                return bl ? 170 : 140;
            }
            case 19: {
                return 120;
            }
        }
        return n2;
    }

    public static int packDelayedPayload(int n, int n2) {
        int n3 = Math.max(0, Math.min(0xFFFFFF, n));
        int n4 = Math.max(0, Math.min(255, n2 + 1));
        return n4 << 24 | n3;
    }

    public static int delayedDamage(int n) {
        return n & 0xFFFFFF;
    }

    public static int delayedSourceSpeciesId(int n) {
        return (n >>> 24) - 1;
    }

    private static Rule rule(int n, int n2, int n3, int n4, int n5) {
        return new Rule(n, n2, n3, n4, n5);
    }

    private static void producer(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        if (PRODUCERS[n] != null) {
            throw new IllegalStateException("Duplicate Li\u1ec7t H\u1ecfa debuff producer " + n);
        }
        LietHoaDebuffMechanics.PRODUCERS[n] = new ProducerRule(n, n2, n3, n4, n5, n6, n7);
    }

    static {
        LietHoaDebuffMechanics.producer(1, 0, 100, 3, 3, 0, 0);
        LietHoaDebuffMechanics.producer(7, 0, 100, 3, 3, 0, 0);
        LietHoaDebuffMechanics.producer(2, 1, 20, 2, 20, 0, 0);
        LietHoaDebuffMechanics.producer(8, 1, 25, 2, 20, 0, 0);
        LietHoaDebuffMechanics.producer(22, 1, 40, 2, 20, 0, 0);
        LietHoaDebuffMechanics.producer(28, 1, 50, 2, 20, 0, 0);
        LietHoaDebuffMechanics.producer(12, 2, 100, 2, 10, 0, 0);
        LietHoaDebuffMechanics.producer(18, 2, 100, 2, 10, 0, 170);
        LietHoaDebuffMechanics.producer(13, 3, 100, 2, 120, 8, 0);
        LietHoaDebuffMechanics.producer(19, 3, 100, 2, 160, 12, 0);
        LietHoaDebuffMechanics.producer(31, 4, 100, 2, 15, 0, 0);
        LietHoaDebuffMechanics.producer(37, 4, 100, 3, 25, 0, 0);
        LietHoaDebuffMechanics.producer(32, 5, 100, 2, 15, 0, 0);
        LietHoaDebuffMechanics.producer(38, 5, 100, 3, 25, 0, 0);
        LietHoaDebuffMechanics.producer(61, 5, 100, 2, 15, 0, 0);
        LietHoaDebuffMechanics.producer(67, 5, 100, 3, 25, 0, 0);
        LietHoaDebuffMechanics.producer(33, 6, 100, 2, 15, 0, 0);
        LietHoaDebuffMechanics.producer(39, 6, 100, 3, 25, 0, 0);
        LietHoaDebuffMechanics.producer(51, 7, 100, 2, 12, 0, 0);
        LietHoaDebuffMechanics.producer(57, 7, 100, 2, 20, 0, 0);
        LietHoaDebuffMechanics.producer(54, 8, 100, 1, 40, 0, 0);
        LietHoaDebuffMechanics.producer(55, 9, 100, 1, 50, 0, 0);
        LietHoaDebuffMechanics.producer(41, 10, 20, 2, 20, 0, 0);
        LietHoaDebuffMechanics.producer(47, 10, 35, 2, 20, 0, 0);
    }

    public static final class Rule {
        public final int id;
        public final int duration;
        public final int primary;
        public final int secondary;
        public final int actionCharges;

        private Rule(int n, int n2, int n3, int n4, int n5) {
            this.id = n;
            this.duration = n2;
            this.primary = n3;
            this.secondary = n4;
            this.actionCharges = n5;
        }
    }

    public static final class ProducerRule {
        public final int skillId;
        public final int debuffId;
        public final int chance;
        public final int duration;
        public final int primary;
        public final int secondary;
        public final int conditionalPower;

        private ProducerRule(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.skillId = n;
            this.debuffId = n2;
            this.chance = n3;
            this.duration = n4;
            this.primary = n5;
            this.secondary = n6;
            this.conditionalPower = n7;
        }
    }
}

