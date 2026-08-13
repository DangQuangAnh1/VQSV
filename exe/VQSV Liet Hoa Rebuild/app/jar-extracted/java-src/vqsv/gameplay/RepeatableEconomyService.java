/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

public final class RepeatableEconomyService {
    public static final long ACTIVITY_WINDOW_MILLIS = 86400000L;
    public static final int RACE_ATTEMPT_LIMIT = 5;
    public static final int COMMISSION_LIMIT = 3;
    public static final int RACE_ENTRY_FEE = 500;

    public WindowStatus windowStatus(long l, int n, int n2, long l2) {
        long l3 = Math.max(1L, l2);
        int n3 = Math.max(0, n2);
        int n4 = Math.max(0, Math.min(n3, n));
        if (l <= 0L || l3 - l >= 86400000L) {
            return new WindowStatus(l3, 0, n3, true, 0L);
        }
        long l4 = Math.max(0L, l3 - l);
        long l5 = Math.max(0L, 86400000L - l4);
        return new WindowStatus(l, n4, n3, n4 < n3, l5);
    }

    public WindowStatus recordStart(WindowStatus windowStatus) {
        int n = Math.min(windowStatus.limit, windowStatus.usedCount + 1);
        return new WindowStatus(windowStatus.windowStartEpochMillis, n, windowStatus.limit, n < windowStatus.limit, windowStatus.remainingMillis);
    }

    public int rematchReward(int n) {
        return RepeatableEconomyService.clamp(RepeatableEconomyService.roundTo25(Math.max(0, n) / 2), 100, 1500);
    }

    public int commissionReward(int n) {
        return RepeatableEconomyService.clamp(RepeatableEconomyService.roundTo25(Math.max(0, n) * 3 / 5), 350, 1000);
    }

    public RaceReward raceReward(int n, boolean bl) {
        if (n == 0 && !bl) {
            return new RaceReward(RaceRewardKind.UNIQUE_PET, 54, 0);
        }
        if (n == 0 || n == 1) {
            return new RaceReward(RaceRewardKind.MONEY, -1, 1000);
        }
        if (n == 2) {
            return new RaceReward(RaceRewardKind.MONEY, -1, 750);
        }
        if (n == 3) {
            return new RaceReward(RaceRewardKind.MONEY, -1, 600);
        }
        return new RaceReward(RaceRewardKind.NONE, -1, 0);
    }

    private static int roundTo25(int n) {
        return (Math.max(0, n) + 12) / 25 * 25;
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    public static final class WindowStatus {
        public final long windowStartEpochMillis;
        public final int usedCount;
        public final int limit;
        public final boolean available;
        public final long remainingMillis;

        private WindowStatus(long l, int n, int n2, boolean bl, long l2) {
            this.windowStartEpochMillis = l;
            this.usedCount = n;
            this.limit = n2;
            this.available = bl;
            this.remainingMillis = l2;
        }

        public int remainingUses() {
            return Math.max(0, this.limit - this.usedCount);
        }
    }

    public static final class RaceReward {
        public final RaceRewardKind kind;
        public final int speciesId;
        public final int money;

        private RaceReward(RaceRewardKind raceRewardKind, int n, int n2) {
            this.kind = raceRewardKind;
            this.speciesId = n;
            this.money = n2;
        }
    }

    public static enum RaceRewardKind {
        NONE,
        MONEY,
        UNIQUE_PET;

    }
}

