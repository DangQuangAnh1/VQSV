/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import vqsv.inventory.CurrencyState;
import vqsv.session.GameSession;

public final class PetBankExpansionService {
    public static final int BASE_CAPACITY = 100;
    public static final int SLOTS_PER_PURCHASE = 100;
    public static final int BADGE_COST = 10;
    public static final int MAX_PURCHASES = 3;
    public static final int MAX_CAPACITY = 400;

    public int capacity(int n) {
        return 100 + 100 * PetBankExpansionService.validPurchases(n);
    }

    public int capacity(GameSession<?, ?> gameSession) {
        if (gameSession == null) {
            return 100;
        }
        return this.capacity(gameSession.progression.petBankExpansionPurchases);
    }

    public boolean full(int n, int n2) {
        return Math.max(0, n) >= this.capacity(n2);
    }

    public PurchaseResult purchase(CurrencyState currencyState, int n) {
        int n2 = PetBankExpansionService.validPurchases(n);
        if (n2 >= 3) {
            return PurchaseResult.alreadyMax(n2, this.capacity(n2), currencyState == null ? 0 : currencyState.badges);
        }
        if (currencyState == null || currencyState.badges < 10) {
            return PurchaseResult.insufficient(n2, this.capacity(n2), currencyState == null ? 0 : currencyState.badges);
        }
        int n3 = currencyState.badges;
        currencyState.badges -= 10;
        int n4 = n2 + 1;
        return PurchaseResult.success(n2, n4, this.capacity(n4), n3, currencyState.badges);
    }

    public static int validPurchases(int n) {
        if (n < 0 || n > 3) {
            throw new IllegalArgumentException("Pet-bank expansion purchases must be between 0 and 3.");
        }
        return n;
    }

    public static final class PurchaseResult {
        public final Outcome outcome;
        public final int purchasesBefore;
        public final int purchasesAfter;
        public final int capacityAfter;
        public final int badgesBefore;
        public final int badgesAfter;

        private PurchaseResult(Outcome outcome, int n, int n2, int n3, int n4, int n5) {
            this.outcome = outcome;
            this.purchasesBefore = n;
            this.purchasesAfter = n2;
            this.capacityAfter = n3;
            this.badgesBefore = n4;
            this.badgesAfter = n5;
        }

        private static PurchaseResult success(int n, int n2, int n3, int n4, int n5) {
            return new PurchaseResult(Outcome.SUCCESS, n, n2, n3, n4, n5);
        }

        private static PurchaseResult insufficient(int n, int n2, int n3) {
            return new PurchaseResult(Outcome.INSUFFICIENT_BADGES, n, n, n2, n3, n3);
        }

        private static PurchaseResult alreadyMax(int n, int n2, int n3) {
            return new PurchaseResult(Outcome.ALREADY_MAX, n, n, n2, n3, n3);
        }
    }

    public static enum Outcome {
        SUCCESS,
        INSUFFICIENT_BADGES,
        ALREADY_MAX;

    }
}

