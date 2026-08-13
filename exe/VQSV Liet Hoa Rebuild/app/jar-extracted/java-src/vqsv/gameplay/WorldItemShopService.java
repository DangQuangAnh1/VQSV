/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.List;
import java.util.Map;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.BagItemState;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.CurrencyState;
import vqsv.inventory.MaterialInventoryEngine;
import vqsv.inventory.MaterialStack;

public final class WorldItemShopService {
    private final BagInventoryEngine bagEngine = new BagInventoryEngine();
    private final MaterialInventoryEngine materialEngine = new MaterialInventoryEngine();
    private final CurrencyEngine currencyEngine = new CurrencyEngine();

    public int currentCount(Map<Integer, BagItemState> map, List<MaterialStack> list, int n, int n2) {
        return this.bagEngine.count(map, n) + this.materialEngine.count(list, n2);
    }

    public int unitSalePrice(int n) {
        return Math.max(0, n) / 2;
    }

    public Quote quote(boolean bl, int n, int n2, int n3, int n4) {
        if (!bl || n < 0 || n4 <= 0) {
            return Quote.invalid(n, n4);
        }
        int n5 = Math.max(1, Math.min(n2, n4));
        int n6 = this.unitSalePrice(n3);
        return Quote.ready(n, n5, n4, n6, n6 * n5);
    }

    public SellResult sell(boolean bl, int n, int n2, int n3, int n4, Map<Integer, BagItemState> map, List<MaterialStack> list, CurrencyState currencyState) {
        int n5;
        int n6 = this.currentCount(map, list, n, n4);
        Quote quote = this.quote(bl, n, n2, n3, n6);
        if (quote.outcome != QuoteOutcome.READY) {
            return SellResult.invalid(quote, currencyState.money);
        }
        int n7 = this.bagEngine.count(map, n);
        int n8 = Math.min(quote.quantity, n7);
        if (n8 > 0) {
            this.bagEngine.remove(map, n, n8);
        }
        if ((n5 = quote.quantity - n8) > 0) {
            this.materialEngine.removeStored(list, n4, n5);
        }
        int n9 = currencyState.money;
        this.currencyEngine.adjustRaw(currencyState, CurrencyEngine.CurrencyKind.MONEY, quote.total);
        int n10 = this.currentCount(map, list, n, n4);
        return SellResult.sold(quote, n10, n9, currencyState.money);
    }

    public static final class Quote {
        public final QuoteOutcome outcome;
        public final int itemId;
        public final int quantity;
        public final int currentCount;
        public final int unitPrice;
        public final int total;

        private Quote(QuoteOutcome quoteOutcome, int n, int n2, int n3, int n4, int n5) {
            this.outcome = quoteOutcome;
            this.itemId = n;
            this.quantity = n2;
            this.currentCount = n3;
            this.unitPrice = n4;
            this.total = n5;
        }

        private static Quote invalid(int n, int n2) {
            return new Quote(QuoteOutcome.INVALID_ROW, n, 0, Math.max(0, n2), 0, 0);
        }

        private static Quote ready(int n, int n2, int n3, int n4, int n5) {
            return new Quote(QuoteOutcome.READY, n, n2, n3, n4, n5);
        }
    }

    public static enum QuoteOutcome {
        INVALID_ROW,
        READY;

    }

    public static final class SellResult {
        public final SellOutcome outcome;
        public final Quote quote;
        public final int countAfter;
        public final int moneyBefore;
        public final int moneyAfter;

        private SellResult(SellOutcome sellOutcome, Quote quote, int n, int n2, int n3) {
            this.outcome = sellOutcome;
            this.quote = quote;
            this.countAfter = n;
            this.moneyBefore = n2;
            this.moneyAfter = n3;
        }

        private static SellResult invalid(Quote quote, int n) {
            return new SellResult(SellOutcome.INVALID_ROW, quote, quote.currentCount, n, n);
        }

        private static SellResult sold(Quote quote, int n, int n2, int n3) {
            return new SellResult(SellOutcome.SOLD, quote, n, n2, n3);
        }
    }

    public static enum SellOutcome {
        INVALID_ROW,
        SOLD;

    }
}

