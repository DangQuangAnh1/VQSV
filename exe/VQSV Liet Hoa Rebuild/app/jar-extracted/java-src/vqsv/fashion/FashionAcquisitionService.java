/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

import vqsv.fashion.FashionEconomyCatalog;
import vqsv.fashion.FashionEconomyEntry;
import vqsv.fashion.FashionEconomyState;
import vqsv.fashion.SourceFashionCatalog;
import vqsv.fashion.WardrobeState;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.CurrencyState;

public final class FashionAcquisitionService {
    private final CurrencyEngine currencyEngine = new CurrencyEngine();

    public PurchaseQuote planPurchase(CurrencyState currencyState, WardrobeState wardrobeState, int n) {
        int n2;
        if (currencyState == null || wardrobeState == null || !wardrobeState.economy().hasSupportedVersions()) {
            return PurchaseQuote.failure(PurchaseOutcome.UNSUPPORTED_PROFILE, n);
        }
        FashionEconomyState fashionEconomyState = wardrobeState.economy();
        if (n < 1 || n > 99) {
            return PurchaseQuote.failure(PurchaseOutcome.INVALID_QUANTITY, n);
        }
        if (n > 99 - fashionEconomyState.blindBagCount()) {
            return PurchaseQuote.failure(PurchaseOutcome.BAG_CAPACITY_EXCEEDED, n);
        }
        try {
            n2 = Math.multiplyExact(n, 500);
        }
        catch (ArithmeticException arithmeticException) {
            return PurchaseQuote.failure(PurchaseOutcome.ARITHMETIC_OVERFLOW, n);
        }
        int n3 = this.currencyEngine.balance(currencyState, CurrencyEngine.CurrencyKind.MONEY);
        if (!this.currencyEngine.canPay(currencyState, CurrencyEngine.CurrencyKind.MONEY, n2)) {
            return new PurchaseQuote(PurchaseOutcome.INSUFFICIENT_GOLD, n, n2, n3, n3, fashionEconomyState.blindBagCount(), fashionEconomyState.blindBagCount());
        }
        return new PurchaseQuote(PurchaseOutcome.READY, n, n2, n3, n3 - n2, fashionEconomyState.blindBagCount(), fashionEconomyState.blindBagCount() + n);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public PurchaseReceipt commitPurchase(CurrencyState currencyState, WardrobeState wardrobeState, PurchaseQuote purchaseQuote) {
        if (purchaseQuote == null) {
            return PurchaseReceipt.failure(PurchaseOutcome.INVALID_QUANTITY, null);
        }
        if (purchaseQuote.outcome != PurchaseOutcome.READY) {
            return PurchaseReceipt.failure(purchaseQuote.outcome, purchaseQuote);
        }
        if (currencyState == null || wardrobeState == null) {
            return PurchaseReceipt.failure(PurchaseOutcome.UNSUPPORTED_PROFILE, purchaseQuote);
        }
        WardrobeState wardrobeState2 = wardrobeState;
        synchronized (wardrobeState2) {
            PurchaseQuote purchaseQuote2 = this.planPurchase(currencyState, wardrobeState, purchaseQuote.quantity);
            if (!purchaseQuote.sameTransaction(purchaseQuote2)) {
                return PurchaseReceipt.failure(PurchaseOutcome.STALE_PLAN, purchaseQuote);
            }
            wardrobeState.economy().commitPurchase(purchaseQuote.quantity);
            CurrencyEngine.Mutation mutation = this.currencyEngine.pay(currencyState, CurrencyEngine.CurrencyKind.MONEY, purchaseQuote.totalPrice);
            return new PurchaseReceipt(PurchaseOutcome.PURCHASED, purchaseQuote.quantity, purchaseQuote.totalPrice, mutation.before, mutation.after, purchaseQuote.bagBefore, wardrobeState.economy().blindBagCount());
        }
    }

    public OpenPlan planOpen(WardrobeState wardrobeState) {
        int n;
        if (wardrobeState == null || !wardrobeState.economy().hasSupportedVersions()) {
            return OpenPlan.failure(OpenOutcome.UNSUPPORTED_PROFILE);
        }
        FashionEconomyState fashionEconomyState = wardrobeState.economy();
        if (fashionEconomyState.blindBagCount() <= 0) {
            return OpenPlan.failure(OpenOutcome.NO_BAG);
        }
        if (fashionEconomyState.drawIndex() == Long.MAX_VALUE) {
            return OpenPlan.failure(OpenOutcome.DRAW_INDEX_OVERFLOW);
        }
        FashionEconomyCatalog.DrawPreview drawPreview = fashionEconomyState.previewNextDraw();
        boolean bl = wardrobeState.isOwned(drawPreview.entry.stableKey);
        int n2 = n = bl ? drawPreview.tier.duplicateFragments : 0;
        if (n > 999999 - fashionEconomyState.fragmentCount()) {
            return OpenPlan.failure(OpenOutcome.FRAGMENT_CAPACITY_EXCEEDED);
        }
        return new OpenPlan(OpenOutcome.READY, fashionEconomyState.blindBagCount(), fashionEconomyState.blindBagCount() - 1, fashionEconomyState.drawIndex(), fashionEconomyState.drawIndex() + 1L, drawPreview.tier.code, drawPreview.entry.stableKey, bl, fashionEconomyState.fragmentCount(), fashionEconomyState.fragmentCount() + n, wardrobeState.ownedCount());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public OpenReceipt commitOpen(WardrobeState wardrobeState, OpenPlan openPlan) {
        if (openPlan == null) {
            return OpenReceipt.failure(OpenOutcome.NO_BAG, null);
        }
        if (openPlan.outcome != OpenOutcome.READY) {
            return OpenReceipt.failure(openPlan.outcome, openPlan);
        }
        if (wardrobeState == null) {
            return OpenReceipt.failure(OpenOutcome.UNSUPPORTED_PROFILE, openPlan);
        }
        WardrobeState wardrobeState2 = wardrobeState;
        synchronized (wardrobeState2) {
            OpenPlan openPlan2 = this.planOpen(wardrobeState);
            if (!openPlan.sameTransaction(openPlan2)) {
                return OpenReceipt.failure(OpenOutcome.STALE_PLAN, openPlan);
            }
            if (!openPlan.duplicate && !wardrobeState.grant(openPlan.stableKey)) {
                return OpenReceipt.failure(OpenOutcome.STALE_PLAN, openPlan);
            }
            int n = openPlan.fragmentAfter - openPlan.fragmentBefore;
            wardrobeState.economy().commitOpen(n);
            OpenOutcome openOutcome = openPlan.duplicate ? OpenOutcome.OPENED_DUPLICATE : OpenOutcome.OPENED_NEW;
            return new OpenReceipt(openOutcome, openPlan.bagBefore, wardrobeState.economy().blindBagCount(), openPlan.drawIndexBefore, wardrobeState.economy().drawIndex(), openPlan.tierCode, openPlan.stableKey, openPlan.duplicate, openPlan.fragmentBefore, wardrobeState.economy().fragmentCount());
        }
    }

    public ExchangePlan planExchange(WardrobeState wardrobeState, String string) {
        int n;
        if (wardrobeState == null || !wardrobeState.economy().hasSupportedVersions()) {
            return ExchangePlan.failure(ExchangeOutcome.UNSUPPORTED_PROFILE, string);
        }
        if (SourceFashionCatalog.instance().byStableKey(string) == null) {
            return ExchangePlan.failure(ExchangeOutcome.UNKNOWN_KEY, string);
        }
        FashionEconomyEntry fashionEconomyEntry = FashionEconomyCatalog.instance().byStableKey(string);
        if (fashionEconomyEntry == null) {
            return ExchangePlan.failure(ExchangeOutcome.NOT_IN_ACTIVE_POOL, string);
        }
        if (wardrobeState.isOwned(string)) {
            return ExchangePlan.failure(ExchangeOutcome.ALREADY_OWNED, string);
        }
        int n2 = wardrobeState.economy().fragmentCount();
        if (n2 < (n = fashionEconomyEntry.tier.exchangeFragments)) {
            return new ExchangePlan(ExchangeOutcome.INSUFFICIENT_FRAGMENTS, string, fashionEconomyEntry.tier.code, n, n2, n2, wardrobeState.ownedCount());
        }
        return new ExchangePlan(ExchangeOutcome.READY, string, fashionEconomyEntry.tier.code, n, n2, n2 - n, wardrobeState.ownedCount());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ExchangeReceipt commitExchange(WardrobeState wardrobeState, ExchangePlan exchangePlan) {
        if (exchangePlan == null) {
            return ExchangeReceipt.failure(ExchangeOutcome.UNKNOWN_KEY, null);
        }
        if (exchangePlan.outcome != ExchangeOutcome.READY) {
            return ExchangeReceipt.failure(exchangePlan.outcome, exchangePlan);
        }
        if (wardrobeState == null) {
            return ExchangeReceipt.failure(ExchangeOutcome.UNSUPPORTED_PROFILE, exchangePlan);
        }
        WardrobeState wardrobeState2 = wardrobeState;
        synchronized (wardrobeState2) {
            ExchangePlan exchangePlan2 = this.planExchange(wardrobeState, exchangePlan.stableKey);
            if (!exchangePlan.sameTransaction(exchangePlan2)) {
                return ExchangeReceipt.failure(ExchangeOutcome.STALE_PLAN, exchangePlan);
            }
            if (!wardrobeState.grant(exchangePlan.stableKey)) {
                return ExchangeReceipt.failure(ExchangeOutcome.STALE_PLAN, exchangePlan);
            }
            wardrobeState.economy().commitExchange(exchangePlan.fragmentCost);
            return new ExchangeReceipt(ExchangeOutcome.EXCHANGED, exchangePlan.stableKey, exchangePlan.tierCode, exchangePlan.fragmentCost, exchangePlan.fragmentBefore, wardrobeState.economy().fragmentCount());
        }
    }

    private static boolean equal(Object object, Object object2) {
        return object == null ? object2 == null : object.equals(object2);
    }

    public static enum PurchaseOutcome {
        READY,
        PURCHASED,
        INVALID_QUANTITY,
        UNSUPPORTED_PROFILE,
        BAG_CAPACITY_EXCEEDED,
        ARITHMETIC_OVERFLOW,
        INSUFFICIENT_GOLD,
        STALE_PLAN;

    }

    public static final class PurchaseQuote {
        public final PurchaseOutcome outcome;
        public final int quantity;
        public final int totalPrice;
        public final int moneyBefore;
        public final int moneyAfter;
        public final int bagBefore;
        public final int bagAfter;

        private PurchaseQuote(PurchaseOutcome purchaseOutcome, int n, int n2, int n3, int n4, int n5, int n6) {
            this.outcome = purchaseOutcome;
            this.quantity = n;
            this.totalPrice = n2;
            this.moneyBefore = n3;
            this.moneyAfter = n4;
            this.bagBefore = n5;
            this.bagAfter = n6;
        }

        private static PurchaseQuote failure(PurchaseOutcome purchaseOutcome, int n) {
            return new PurchaseQuote(purchaseOutcome, n, 0, 0, 0, 0, 0);
        }

        private boolean sameTransaction(PurchaseQuote purchaseQuote) {
            return purchaseQuote != null && this.outcome == PurchaseOutcome.READY && purchaseQuote.outcome == PurchaseOutcome.READY && this.quantity == purchaseQuote.quantity && this.totalPrice == purchaseQuote.totalPrice && this.moneyBefore == purchaseQuote.moneyBefore && this.moneyAfter == purchaseQuote.moneyAfter && this.bagBefore == purchaseQuote.bagBefore && this.bagAfter == purchaseQuote.bagAfter;
        }
    }

    public static final class PurchaseReceipt {
        public final PurchaseOutcome outcome;
        public final int quantity;
        public final int totalPrice;
        public final int moneyBefore;
        public final int moneyAfter;
        public final int bagBefore;
        public final int bagAfter;

        private PurchaseReceipt(PurchaseOutcome purchaseOutcome, int n, int n2, int n3, int n4, int n5, int n6) {
            this.outcome = purchaseOutcome;
            this.quantity = n;
            this.totalPrice = n2;
            this.moneyBefore = n3;
            this.moneyAfter = n4;
            this.bagBefore = n5;
            this.bagAfter = n6;
        }

        private static PurchaseReceipt failure(PurchaseOutcome purchaseOutcome, PurchaseQuote purchaseQuote) {
            return purchaseQuote == null ? new PurchaseReceipt(purchaseOutcome, 0, 0, 0, 0, 0, 0) : new PurchaseReceipt(purchaseOutcome, purchaseQuote.quantity, purchaseQuote.totalPrice, purchaseQuote.moneyBefore, purchaseQuote.moneyBefore, purchaseQuote.bagBefore, purchaseQuote.bagBefore);
        }
    }

    public static enum OpenOutcome {
        READY,
        OPENED_NEW,
        OPENED_DUPLICATE,
        NO_BAG,
        UNSUPPORTED_PROFILE,
        DRAW_INDEX_OVERFLOW,
        FRAGMENT_CAPACITY_EXCEEDED,
        STALE_PLAN;

    }

    public static final class OpenPlan {
        public final OpenOutcome outcome;
        public final int bagBefore;
        public final int bagAfter;
        public final long drawIndexBefore;
        public final long drawIndexAfter;
        public final String tierCode;
        public final String stableKey;
        public final boolean duplicate;
        public final int fragmentBefore;
        public final int fragmentAfter;
        public final int ownedCountBefore;

        private OpenPlan(OpenOutcome openOutcome, int n, int n2, long l, long l2, String string, String string2, boolean bl, int n3, int n4, int n5) {
            this.outcome = openOutcome;
            this.bagBefore = n;
            this.bagAfter = n2;
            this.drawIndexBefore = l;
            this.drawIndexAfter = l2;
            this.tierCode = string;
            this.stableKey = string2;
            this.duplicate = bl;
            this.fragmentBefore = n3;
            this.fragmentAfter = n4;
            this.ownedCountBefore = n5;
        }

        private static OpenPlan failure(OpenOutcome openOutcome) {
            return new OpenPlan(openOutcome, 0, 0, 0L, 0L, null, null, false, 0, 0, 0);
        }

        private boolean sameTransaction(OpenPlan openPlan) {
            return openPlan != null && this.outcome == OpenOutcome.READY && openPlan.outcome == OpenOutcome.READY && this.bagBefore == openPlan.bagBefore && this.bagAfter == openPlan.bagAfter && this.drawIndexBefore == openPlan.drawIndexBefore && this.drawIndexAfter == openPlan.drawIndexAfter && FashionAcquisitionService.equal(this.tierCode, openPlan.tierCode) && FashionAcquisitionService.equal(this.stableKey, openPlan.stableKey) && this.duplicate == openPlan.duplicate && this.fragmentBefore == openPlan.fragmentBefore && this.fragmentAfter == openPlan.fragmentAfter && this.ownedCountBefore == openPlan.ownedCountBefore;
        }
    }

    public static final class OpenReceipt {
        public final OpenOutcome outcome;
        public final int bagBefore;
        public final int bagAfter;
        public final long drawIndexBefore;
        public final long drawIndexAfter;
        public final String tierCode;
        public final String stableKey;
        public final boolean duplicate;
        public final int fragmentBefore;
        public final int fragmentAfter;

        private OpenReceipt(OpenOutcome openOutcome, int n, int n2, long l, long l2, String string, String string2, boolean bl, int n3, int n4) {
            this.outcome = openOutcome;
            this.bagBefore = n;
            this.bagAfter = n2;
            this.drawIndexBefore = l;
            this.drawIndexAfter = l2;
            this.tierCode = string;
            this.stableKey = string2;
            this.duplicate = bl;
            this.fragmentBefore = n3;
            this.fragmentAfter = n4;
        }

        private static OpenReceipt failure(OpenOutcome openOutcome, OpenPlan openPlan) {
            return openPlan == null ? new OpenReceipt(openOutcome, 0, 0, 0L, 0L, null, null, false, 0, 0) : new OpenReceipt(openOutcome, openPlan.bagBefore, openPlan.bagBefore, openPlan.drawIndexBefore, openPlan.drawIndexBefore, openPlan.tierCode, openPlan.stableKey, openPlan.duplicate, openPlan.fragmentBefore, openPlan.fragmentBefore);
        }
    }

    public static enum ExchangeOutcome {
        READY,
        EXCHANGED,
        UNKNOWN_KEY,
        NOT_IN_ACTIVE_POOL,
        ALREADY_OWNED,
        INSUFFICIENT_FRAGMENTS,
        UNSUPPORTED_PROFILE,
        STALE_PLAN;

    }

    public static final class ExchangePlan {
        public final ExchangeOutcome outcome;
        public final String stableKey;
        public final String tierCode;
        public final int fragmentCost;
        public final int fragmentBefore;
        public final int fragmentAfter;
        public final int ownedCountBefore;

        private ExchangePlan(ExchangeOutcome exchangeOutcome, String string, String string2, int n, int n2, int n3, int n4) {
            this.outcome = exchangeOutcome;
            this.stableKey = string;
            this.tierCode = string2;
            this.fragmentCost = n;
            this.fragmentBefore = n2;
            this.fragmentAfter = n3;
            this.ownedCountBefore = n4;
        }

        private static ExchangePlan failure(ExchangeOutcome exchangeOutcome, String string) {
            return new ExchangePlan(exchangeOutcome, string, null, 0, 0, 0, 0);
        }

        private boolean sameTransaction(ExchangePlan exchangePlan) {
            return exchangePlan != null && this.outcome == ExchangeOutcome.READY && exchangePlan.outcome == ExchangeOutcome.READY && FashionAcquisitionService.equal(this.stableKey, exchangePlan.stableKey) && FashionAcquisitionService.equal(this.tierCode, exchangePlan.tierCode) && this.fragmentCost == exchangePlan.fragmentCost && this.fragmentBefore == exchangePlan.fragmentBefore && this.fragmentAfter == exchangePlan.fragmentAfter && this.ownedCountBefore == exchangePlan.ownedCountBefore;
        }
    }

    public static final class ExchangeReceipt {
        public final ExchangeOutcome outcome;
        public final String stableKey;
        public final String tierCode;
        public final int fragmentCost;
        public final int fragmentBefore;
        public final int fragmentAfter;

        private ExchangeReceipt(ExchangeOutcome exchangeOutcome, String string, String string2, int n, int n2, int n3) {
            this.outcome = exchangeOutcome;
            this.stableKey = string;
            this.tierCode = string2;
            this.fragmentCost = n;
            this.fragmentBefore = n2;
            this.fragmentAfter = n3;
        }

        private static ExchangeReceipt failure(ExchangeOutcome exchangeOutcome, ExchangePlan exchangePlan) {
            return exchangePlan == null ? new ExchangeReceipt(exchangeOutcome, null, null, 0, 0, 0) : new ExchangeReceipt(exchangeOutcome, exchangePlan.stableKey, exchangePlan.tierCode, exchangePlan.fragmentCost, exchangePlan.fragmentBefore, exchangePlan.fragmentBefore);
        }
    }
}

