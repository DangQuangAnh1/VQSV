/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.CurrencyState;

public final class DailyBadgeRewardService {
    public static final int REWARD_BADGES = 10;
    public static final long COOLDOWN_MILLIS = 86400000L;
    private final CurrencyEngine currencyEngine = new CurrencyEngine();

    public Status status(long l, long l2, long l3) {
        long l4 = Math.max(0L, l3);
        if (l <= 0L) {
            return new Status(true, l4, 0L, 0L);
        }
        long l5 = Math.max(0L, l4 - Math.max(0L, l2));
        long l6 = Math.max(0L, 86400000L - l5);
        return new Status(l6 == 0L, l4, l5, l6);
    }

    public ClaimResult claim(CurrencyState currencyState, long l, long l2, long l3, long l4) {
        Status status = this.status(l, l2, l4);
        int n = this.currencyEngine.balance(currencyState, CurrencyEngine.CurrencyKind.BADGES);
        if (!status.available) {
            return new ClaimResult(false, status, l, l2, n, n);
        }
        CurrencyEngine.Mutation mutation = this.currencyEngine.adjustFloorZero(currencyState, CurrencyEngine.CurrencyKind.BADGES, 10);
        return new ClaimResult(true, status, Math.max(1L, l3), status.currentPlayTimeMillis, mutation.before, mutation.after);
    }

    public static final class Status {
        public final boolean available;
        public final long currentPlayTimeMillis;
        public final long elapsedMillis;
        public final long remainingMillis;

        private Status(boolean bl, long l, long l2, long l3) {
            this.available = bl;
            this.currentPlayTimeMillis = l;
            this.elapsedMillis = l2;
            this.remainingMillis = l3;
        }
    }

    public static final class ClaimResult {
        public final boolean granted;
        public final Status status;
        public final long lastClaimEpochMillis;
        public final long lastClaimPlayTimeMillis;
        public final int badgesBefore;
        public final int badgesAfter;

        private ClaimResult(boolean bl, Status status, long l, long l2, int n, int n2) {
            this.granted = bl;
            this.status = status;
            this.lastClaimEpochMillis = l;
            this.lastClaimPlayTimeMillis = l2;
            this.badgesBefore = n;
            this.badgesAfter = n2;
        }
    }
}

