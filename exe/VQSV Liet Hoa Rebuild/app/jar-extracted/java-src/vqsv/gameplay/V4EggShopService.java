/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.Map;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.CurrencyState;
import vqsv.inventory.SpecialRewardEngine;
import vqsv.inventory.SpecialRewardState;
import vqsv.world.V4EggCatalog;

public final class V4EggShopService {
    private final CurrencyEngine currencyEngine = new CurrencyEngine();
    private final SpecialRewardEngine rewards = new SpecialRewardEngine();

    public PurchaseResult purchase(int n, CurrencyState currencyState, Map<Integer, SpecialRewardState> map) {
        if (!V4EggCatalog.isV4Egg(n) || currencyState == null || map == null) {
            return PurchaseResult.invalid(n, currencyState);
        }
        int n2 = V4EggCatalog.instance().price(n);
        if (!this.currencyEngine.canPay(currencyState, CurrencyEngine.CurrencyKind.MONEY, n2)) {
            return PurchaseResult.insufficient(n, n2, currencyState.money);
        }
        SpecialRewardState specialRewardState = map.computeIfAbsent(n, SpecialRewardState::new);
        int n3 = currencyState.money;
        this.currencyEngine.pay(currencyState, CurrencyEngine.CurrencyKind.MONEY, n2);
        this.rewards.grant(specialRewardState, 1);
        return PurchaseResult.purchased(n, n2, n3, currencyState.money, specialRewardState.stackCount);
    }

    public static final class PurchaseResult {
        public final Outcome outcome;
        public final int itemId;
        public final int price;
        public final int moneyBefore;
        public final int moneyAfter;
        public final int eggCountAfter;

        private PurchaseResult(Outcome outcome, int n, int n2, int n3, int n4, int n5) {
            this.outcome = outcome;
            this.itemId = n;
            this.price = n2;
            this.moneyBefore = n3;
            this.moneyAfter = n4;
            this.eggCountAfter = n5;
        }

        private static PurchaseResult invalid(int n, CurrencyState currencyState) {
            int n2 = currencyState == null ? 0 : currencyState.money;
            return new PurchaseResult(Outcome.INVALID_ITEM, n, 0, n2, n2, 0);
        }

        private static PurchaseResult insufficient(int n, int n2, int n3) {
            return new PurchaseResult(Outcome.INSUFFICIENT_MONEY, n, n2, n3, n3, 0);
        }

        private static PurchaseResult purchased(int n, int n2, int n3, int n4, int n5) {
            return new PurchaseResult(Outcome.PURCHASED, n, n2, n3, n4, n5);
        }
    }

    public static enum Outcome {
        INVALID_ITEM,
        INSUFFICIENT_MONEY,
        PURCHASED;

    }
}

