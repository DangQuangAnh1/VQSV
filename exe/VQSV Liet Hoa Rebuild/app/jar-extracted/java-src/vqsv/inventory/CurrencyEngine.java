/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

import vqsv.inventory.CurrencyState;

public final class CurrencyEngine {
    public int balance(CurrencyState currencyState, CurrencyKind currencyKind) {
        if (currencyKind == CurrencyKind.MONEY) {
            return currencyState.money;
        }
        if (currencyKind == CurrencyKind.BADGES || currencyKind == CurrencyKind.OTHER) {
            return currencyState.badges;
        }
        return 0;
    }

    public Mutation adjustRaw(CurrencyState currencyState, CurrencyKind currencyKind, int n) {
        int n2 = this.balance(currencyState, currencyKind);
        if (currencyKind == CurrencyKind.MONEY) {
            currencyState.money += n;
            return new Mutation(MutationType.RAW_ADJUSTMENT, currencyKind, n2, currencyState.money, n);
        }
        if (currencyKind == CurrencyKind.BADGES) {
            currencyState.badges += n;
            return new Mutation(MutationType.RAW_ADJUSTMENT, currencyKind, n2, currencyState.badges, n);
        }
        return new Mutation(MutationType.UNCHANGED, currencyKind, n2, n2, n);
    }

    public Mutation adjustFloorZero(CurrencyState currencyState, CurrencyKind currencyKind, int n) {
        int n2 = this.balance(currencyState, currencyKind);
        if (currencyKind == CurrencyKind.MONEY) {
            currencyState.money = Math.max(0, currencyState.money + n);
            return new Mutation(MutationType.FLOOR_ZERO_ADJUSTMENT, currencyKind, n2, currencyState.money, n);
        }
        if (currencyKind == CurrencyKind.BADGES) {
            currencyState.badges = Math.max(0, currencyState.badges + n);
            return new Mutation(MutationType.FLOOR_ZERO_ADJUSTMENT, currencyKind, n2, currencyState.badges, n);
        }
        return new Mutation(MutationType.UNCHANGED, currencyKind, n2, n2, n);
    }

    public boolean canPay(CurrencyState currencyState, CurrencyKind currencyKind, int n) {
        if (currencyKind == CurrencyKind.FREE) {
            return true;
        }
        return this.balance(currencyState, currencyKind) >= n;
    }

    public Mutation pay(CurrencyState currencyState, CurrencyKind currencyKind, int n) {
        int n2 = this.balance(currencyState, currencyKind);
        if (currencyKind == CurrencyKind.MONEY) {
            currencyState.money -= n;
            return new Mutation(MutationType.PAYMENT, currencyKind, n2, currencyState.money, -n);
        }
        if (currencyKind == CurrencyKind.BADGES) {
            currencyState.badges -= n;
            return new Mutation(MutationType.PAYMENT, currencyKind, n2, currencyState.badges, -n);
        }
        return new Mutation(MutationType.UNCHANGED, currencyKind, n2, n2, 0);
    }

    public void restore(CurrencyState currencyState, int n, int n2) {
        currencyState.money = n;
        currencyState.badges = n2;
    }

    public static enum CurrencyKind {
        MONEY,
        BADGES,
        FREE,
        OTHER;

    }

    public static final class Mutation {
        public final MutationType type;
        public final CurrencyKind kind;
        public final int before;
        public final int after;
        public final int delta;

        private Mutation(MutationType mutationType, CurrencyKind currencyKind, int n, int n2, int n3) {
            this.type = mutationType;
            this.kind = currencyKind;
            this.before = n;
            this.after = n2;
            this.delta = n3;
        }
    }

    public static enum MutationType {
        RAW_ADJUSTMENT,
        FLOOR_ZERO_ADJUSTMENT,
        PAYMENT,
        UNCHANGED;

    }
}

