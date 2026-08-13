/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

public final class LietHoaBuffMechanics {
    public static final String BALANCE_VERSION = "unified-v5";
    private static final Rule[] RULES = new Rule[]{LietHoaBuffMechanics.rule(0, 3, 15, 190, 1, 0), LietHoaBuffMechanics.rule(1, 3, 50, 25, 1, 0), LietHoaBuffMechanics.rule(2, 3, 15, 10, 1, 0), LietHoaBuffMechanics.rule(3, 3, 8, 7, 1, 0), LietHoaBuffMechanics.rule(4, 2, 7, 0, 3, 0), LietHoaBuffMechanics.rule(5, 2, 10, 30, 1, 0), LietHoaBuffMechanics.rule(6, 3, 50, 50, 1, 0), LietHoaBuffMechanics.rule(7, 2, 0, 0, 1, 0), LietHoaBuffMechanics.rule(8, 3, 40, 0, 1, 0), LietHoaBuffMechanics.rule(9, 3, 50, 25, 1, 0), LietHoaBuffMechanics.rule(10, 2, 0, 0, 1, 0), LietHoaBuffMechanics.rule(11, 0, 2, 0, 1, 0), LietHoaBuffMechanics.rule(12, 0, 60, 0, 1, 2), LietHoaBuffMechanics.rule(13, 3, 5, 0, 1, 0), LietHoaBuffMechanics.rule(14, 2, 0, 0, 1, 0)};

    private LietHoaBuffMechanics() {
    }

    public static Rule require(int n) {
        if (n < 0 || n >= RULES.length) {
            throw new IllegalArgumentException("Unknown Li\u1ec7t H\u1ecfa buff " + n);
        }
        return RULES[n];
    }

    public static int producerValue(int n, int n2) {
        if (n == 7) {
            return n2 == 48 ? 20 : 10;
        }
        if (n == 10) {
            return n2 == 68 ? 20 : 10;
        }
        return LietHoaBuffMechanics.require((int)n).primary;
    }

    public static int producerStacks(int n, int n2) {
        return n == 4 && n2 == 27 ? 2 : 1;
    }

    private static Rule rule(int n, int n2, int n3, int n4, int n5, int n6) {
        return new Rule(n, n2, n3, n4, n5, n6);
    }

    public static final class Rule {
        public final int id;
        public final int duration;
        public final int primary;
        public final int secondary;
        public final int stackCap;
        public final int actionCharges;

        private Rule(int n, int n2, int n3, int n4, int n5, int n6) {
            this.id = n;
            this.duration = n2;
            this.primary = n3;
            this.secondary = n4;
            this.stackCap = n5;
            this.actionCharges = n6;
        }
    }
}

