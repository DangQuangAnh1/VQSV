/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.BagItemState;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.CurrencyState;
import vqsv.inventory.EquipmentState;
import vqsv.inventory.MaterialInventoryEngine;
import vqsv.inventory.MaterialStack;
import vqsv.pet.PetState;
import vqsv.progression.EvolutionCandidate;
import vqsv.progression.EvolutionProgression;

public final class PortableShopService {
    public static final String DEVELOPER_REWARDS_PROPERTY = "vqsv.developer.portableServiceRewards";
    private static final int MAX_STOCK = 99;
    private static final int MAX_LEVEL = 50;
    private final BagInventoryEngine bagEngine = new BagInventoryEngine();
    private final MaterialInventoryEngine materialEngine = new MaterialInventoryEngine();
    private final CurrencyEngine currencyEngine = new CurrencyEngine();
    private final boolean developerRewardsEnabled;

    public PortableShopService() {
        this(Boolean.getBoolean(DEVELOPER_REWARDS_PROPERTY));
    }

    public PortableShopService(boolean bl) {
        this.developerRewardsEnabled = bl;
    }

    public int originalPrice(StockKind stockKind, int n, int n2) {
        if (stockKind == StockKind.BAG_ITEM && n2 == 0) {
            return n * 3 / 2;
        }
        return n;
    }

    public int unitPrice(PricingPolicy pricingPolicy, int n, int n2) {
        if (pricingPolicy == PricingPolicy.PC_FREE || n2 == 2) {
            return 0;
        }
        return Math.max(0, n);
    }

    public int currentCount(StockKind stockKind, Map<Integer, BagItemState> map, List<MaterialStack> list, List<EquipmentState> list2, int n) {
        if (stockKind == StockKind.MATERIAL) {
            return this.materialEngine.count(list, n);
        }
        if (stockKind == StockKind.EQUIPMENT) {
            return PortableShopService.hasEquipment(list2, n) ? 1 : 0;
        }
        if (stockKind == StockKind.BAG_ITEM) {
            return this.bagEngine.count(map, n);
        }
        return 0;
    }

    public int maxQuantity(StockKind stockKind, Map<Integer, BagItemState> map, List<MaterialStack> list, List<EquipmentState> list2, int n) {
        if (stockKind == StockKind.EQUIPMENT) {
            return PortableShopService.hasEquipment(list2, n) ? 0 : 1;
        }
        return Math.max(0, 99 - this.currentCount(stockKind, map, list, list2, n));
    }

    public Quote quote(boolean bl, StockKind stockKind, int n, int n2, int n3, int n4, PricingPolicy pricingPolicy, Map<Integer, BagItemState> map, List<MaterialStack> list, List<EquipmentState> list2) {
        if (!bl || stockKind == null || n < 0) {
            return Quote.invalid(n, n4);
        }
        int n5 = this.currentCount(stockKind, map, list, list2, n);
        int n6 = this.maxQuantity(stockKind, map, list, list2, n);
        if (n6 <= 0) {
            return Quote.full(n, n4, n5);
        }
        int n7 = Math.max(1, Math.min(n2, n6));
        int n8 = stockKind == StockKind.MATERIAL ? this.materialEngine.storedQuantity(n, n7) : n7;
        int n9 = this.originalPrice(stockKind, n3, n4);
        int n10 = this.unitPrice(pricingPolicy, n9, n4);
        int n11 = n10 * n7;
        return Quote.ready(n, n7, n8, n5, n6, n4, n9, n10, n11);
    }

    public PurchaseResult purchase(boolean bl, StockKind stockKind, int n, int n2, int n3, int n4, int n5, PricingPolicy pricingPolicy, Map<Integer, BagItemState> map, List<MaterialStack> list, List<EquipmentState> list2, CurrencyState currencyState) {
        Quote quote = this.quote(bl, stockKind, n, n2, n3, n4, pricingPolicy, map, list, list2);
        if (quote.outcome == QuoteOutcome.INVALID_ROW) {
            return PurchaseResult.failed(PurchaseOutcome.INVALID_ROW, quote, currencyState);
        }
        if (quote.outcome == QuoteOutcome.FULL) {
            return PurchaseResult.failed(PurchaseOutcome.FULL, quote, currencyState);
        }
        CurrencyEngine.CurrencyKind currencyKind = PortableShopService.currencyKind(n4, pricingPolicy);
        if (!this.currencyEngine.canPay(currencyState, currencyKind, quote.total)) {
            return PurchaseResult.failed(PurchaseOutcome.INSUFFICIENT_CURRENCY, quote, currencyState);
        }
        int n6 = currencyState.money;
        int n7 = currencyState.badges;
        if (quote.total > 0) {
            this.currencyEngine.pay(currencyState, currencyKind, quote.total);
        }
        if (stockKind == StockKind.MATERIAL) {
            this.materialEngine.addStored(list, n, quote.storedQuantity);
        } else if (stockKind == StockKind.EQUIPMENT) {
            PortableShopService.addEquipment(list2, n);
        } else {
            this.bagEngine.add(map, n, quote.quantity, n5);
        }
        int n8 = this.currentCount(stockKind, map, list, list2, n);
        return PurchaseResult.purchased(quote, n8, n6, currencyState.money, n7, currencyState.badges);
    }

    public ConfirmOpenResult planConfirmOpen(boolean bl, StockKind stockKind, int n, int n2, int n3, PricingPolicy pricingPolicy, Map<Integer, BagItemState> map, List<MaterialStack> list, List<EquipmentState> list2) {
        Quote quote = this.quote(bl, stockKind, n, 1, n2, n3, pricingPolicy, map, list, list2);
        if (quote.outcome == QuoteOutcome.INVALID_ROW) {
            return new ConfirmOpenResult(ConfirmOpenOutcome.INVALID_ROW, quote);
        }
        if (quote.outcome == QuoteOutcome.FULL) {
            return new ConfirmOpenResult(ConfirmOpenOutcome.FULL, quote);
        }
        return new ConfirmOpenResult(ConfirmOpenOutcome.OPEN_CONFIRM, quote);
    }

    public PurchaseRoute routePurchase(PurchaseResult purchaseResult) {
        if (purchaseResult.outcome == PurchaseOutcome.FULL) {
            return new PurchaseRoute(PurchaseRouteOutcome.FULL, "full on commit");
        }
        if (purchaseResult.outcome == PurchaseOutcome.INSUFFICIENT_CURRENCY) {
            return new PurchaseRoute(PurchaseRouteOutcome.INSUFFICIENT_CURRENCY, "insufficient currency");
        }
        if (purchaseResult.outcome == PurchaseOutcome.PURCHASED) {
            return new PurchaseRoute(PurchaseRouteOutcome.PURCHASED, "success");
        }
        if (purchaseResult.outcome == PurchaseOutcome.INVALID_ROW) {
            return new PurchaseRoute(PurchaseRouteOutcome.INVALID_ROW, "invalid purchase");
        }
        return new PurchaseRoute(PurchaseRouteOutcome.INVALID_ROW, "invalid purchase");
    }

    public boolean allPetsMaxLevel(List<PetState> list) {
        if (list.isEmpty()) {
            return true;
        }
        for (PetState petState : list) {
            if (petState.level >= 50) continue;
            return false;
        }
        return true;
    }

    public LevelUpResult levelUpRoster(List<PetState> list, EvolutionProgression evolutionProgression, PetRefresher petRefresher, EvolutionCandidateProvider evolutionCandidateProvider) {
        evolutionProgression.clearQueue();
        ArrayList<LevelUpPetResult> arrayList = new ArrayList<LevelUpPetResult>();
        int n = 0;
        for (int i = 0; i < list.size(); ++i) {
            PetState petState = list.get(i);
            int n2 = petState.level;
            if (n2 < 50) {
                petState.level = Math.min(50, n2 + 5);
                ++n;
            } else {
                petState.level = 50;
            }
            petState.slot = i;
            petRefresher.refresh(petState);
            EvolutionCandidate evolutionCandidate = evolutionCandidateProvider.candidateFor(i);
            boolean bl = evolutionProgression.enqueueIfEligible(evolutionCandidate, false);
            arrayList.add(new LevelUpPetResult(i, petState.speciesId, n2, petState.level, evolutionCandidate, bl));
        }
        return new LevelUpResult(n, evolutionProgression.queue.size(), evolutionProgression.queue.isEmpty() ? 2 : 1, evolutionProgression.selection[0], evolutionProgression.selection[1], arrayList);
    }

    public CurrencyRewardResult grantMoney(CurrencyState currencyState, int n) {
        return this.grantCurrency(currencyState, CurrencyEngine.CurrencyKind.MONEY, n);
    }

    public CurrencyRewardResult grantBadges(CurrencyState currencyState, int n) {
        return this.grantCurrency(currencyState, CurrencyEngine.CurrencyKind.BADGES, n);
    }

    public ServiceProductOpenResult planServiceProductOpen(int n, boolean bl) {
        if (n == 3 && bl) {
            return new ServiceProductOpenResult(ServiceProductOpenOutcome.ALL_PETS_MAX_LEVEL, n, PortableShopService.productRow(n));
        }
        if (n == 2 && !this.developerRewardsEnabled) {
            return new ServiceProductOpenResult(ServiceProductOpenOutcome.UNSUPPORTED, n, PortableShopService.productRow(n));
        }
        if (n == 2 || n == 3 || n == 4) {
            return new ServiceProductOpenResult(ServiceProductOpenOutcome.OPEN_CONFIRM, n, PortableShopService.productRow(n));
        }
        return new ServiceProductOpenResult(ServiceProductOpenOutcome.UNSUPPORTED, n, PortableShopService.productRow(n));
    }

    public ServiceProductConfirmResult planServiceProductConfirm(int n) {
        switch (n) {
            case 2: {
                if (!this.developerRewardsEnabled) {
                    return new ServiceProductConfirmResult(ServiceProductConfirmOutcome.UNSUPPORTED, n, PortableShopService.productRow(n));
                }
                return new ServiceProductConfirmResult(ServiceProductConfirmOutcome.GRANT_MONEY, n, PortableShopService.productRow(n));
            }
            case 3: {
                return new ServiceProductConfirmResult(ServiceProductConfirmOutcome.LEVEL_UP_ROSTER, n, PortableShopService.productRow(n));
            }
            case 4: {
                return new ServiceProductConfirmResult(ServiceProductConfirmOutcome.GRANT_BADGES, n, PortableShopService.productRow(n));
            }
        }
        return new ServiceProductConfirmResult(ServiceProductConfirmOutcome.UNSUPPORTED, n, PortableShopService.productRow(n));
    }

    public ServiceProductApplyResult applyServiceProductConfirm(int n, List<PetState> list, EvolutionProgression evolutionProgression, CurrencyState currencyState, PetRefresher petRefresher, EvolutionCandidateProvider evolutionCandidateProvider) {
        ServiceProductConfirmResult serviceProductConfirmResult = this.planServiceProductConfirm(n);
        if (serviceProductConfirmResult.outcome == ServiceProductConfirmOutcome.LEVEL_UP_ROSTER) {
            LevelUpResult levelUpResult = this.levelUpRoster(list, evolutionProgression, petRefresher, evolutionCandidateProvider);
            return ServiceProductApplyResult.levelUp(serviceProductConfirmResult, levelUpResult);
        }
        if (serviceProductConfirmResult.outcome == ServiceProductConfirmOutcome.GRANT_BADGES) {
            return ServiceProductApplyResult.badges(serviceProductConfirmResult, this.grantBadges(currencyState, 10));
        }
        if (serviceProductConfirmResult.outcome == ServiceProductConfirmOutcome.GRANT_MONEY) {
            return ServiceProductApplyResult.money(serviceProductConfirmResult, this.grantMoney(currencyState, 10000));
        }
        return ServiceProductApplyResult.unsupported(serviceProductConfirmResult);
    }

    private CurrencyRewardResult grantCurrency(CurrencyState currencyState, CurrencyEngine.CurrencyKind currencyKind, int n) {
        CurrencyEngine.Mutation mutation = this.currencyEngine.adjustFloorZero(currencyState, currencyKind, n);
        return new CurrencyRewardResult(currencyKind, mutation.before, mutation.after, n);
    }

    private static CurrencyEngine.CurrencyKind currencyKind(int n, PricingPolicy pricingPolicy) {
        if (pricingPolicy == PricingPolicy.PC_FREE || n == 2) {
            return CurrencyEngine.CurrencyKind.FREE;
        }
        if (n == 0) {
            return CurrencyEngine.CurrencyKind.MONEY;
        }
        if (n == 1) {
            return CurrencyEngine.CurrencyKind.BADGES;
        }
        return CurrencyEngine.CurrencyKind.OTHER;
    }

    private static boolean hasEquipment(List<EquipmentState> list, int n) {
        for (EquipmentState equipmentState : list) {
            if (equipmentState.id != n) continue;
            return true;
        }
        return false;
    }

    private static void addEquipment(List<EquipmentState> list, int n) {
        if (!PortableShopService.hasEquipment(list, n)) {
            list.add(new EquipmentState(n, false));
        }
    }

    private static int productRow(int n) {
        switch (n) {
            case 4: {
                return 1;
            }
        }
        return -1;
    }

    public static enum StockKind {
        BAG_ITEM,
        MATERIAL,
        EQUIPMENT;

    }

    public static enum PricingPolicy {
        PC_FREE,
        SOURCE_PRICE;

    }

    public static final class Quote {
        public final QuoteOutcome outcome;
        public final int itemId;
        public final int quantity;
        public final int storedQuantity;
        public final int currentCount;
        public final int maxQuantity;
        public final int sourceCurrencyCode;
        public final int originalPrice;
        public final int unitPrice;
        public final int total;

        private Quote(QuoteOutcome quoteOutcome, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
            this.outcome = quoteOutcome;
            this.itemId = n;
            this.quantity = n2;
            this.storedQuantity = n3;
            this.currentCount = n4;
            this.maxQuantity = n5;
            this.sourceCurrencyCode = n6;
            this.originalPrice = n7;
            this.unitPrice = n8;
            this.total = n9;
        }

        private static Quote invalid(int n, int n2) {
            return new Quote(QuoteOutcome.INVALID_ROW, n, 0, 0, 0, 0, n2, 0, 0, 0);
        }

        private static Quote full(int n, int n2, int n3) {
            return new Quote(QuoteOutcome.FULL, n, 0, 0, n3, 0, n2, 0, 0, 0);
        }

        private static Quote ready(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
            return new Quote(QuoteOutcome.READY, n, n2, n3, n4, n5, n6, n7, n8, n9);
        }
    }

    public static enum QuoteOutcome {
        INVALID_ROW,
        FULL,
        READY;

    }

    public static enum PurchaseOutcome {
        INVALID_ROW,
        FULL,
        INSUFFICIENT_CURRENCY,
        PURCHASED;

    }

    public static final class PurchaseResult {
        public final PurchaseOutcome outcome;
        public final Quote quote;
        public final int countAfter;
        public final int moneyBefore;
        public final int moneyAfter;
        public final int badgesBefore;
        public final int badgesAfter;

        private PurchaseResult(PurchaseOutcome purchaseOutcome, Quote quote, int n, int n2, int n3, int n4, int n5) {
            this.outcome = purchaseOutcome;
            this.quote = quote;
            this.countAfter = n;
            this.moneyBefore = n2;
            this.moneyAfter = n3;
            this.badgesBefore = n4;
            this.badgesAfter = n5;
        }

        private static PurchaseResult failed(PurchaseOutcome purchaseOutcome, Quote quote, CurrencyState currencyState) {
            return new PurchaseResult(purchaseOutcome, quote, quote.currentCount, currencyState.money, currencyState.money, currencyState.badges, currencyState.badges);
        }

        private static PurchaseResult purchased(Quote quote, int n, int n2, int n3, int n4, int n5) {
            return new PurchaseResult(PurchaseOutcome.PURCHASED, quote, n, n2, n3, n4, n5);
        }
    }

    public static final class ConfirmOpenResult {
        public final ConfirmOpenOutcome outcome;
        public final Quote quote;

        private ConfirmOpenResult(ConfirmOpenOutcome confirmOpenOutcome, Quote quote) {
            this.outcome = confirmOpenOutcome;
            this.quote = quote;
        }
    }

    public static enum ConfirmOpenOutcome {
        INVALID_ROW,
        FULL,
        OPEN_CONFIRM;

    }

    public static final class PurchaseRoute {
        public final PurchaseRouteOutcome outcome;
        public final String closeReason;

        private PurchaseRoute(PurchaseRouteOutcome purchaseRouteOutcome, String string) {
            this.outcome = purchaseRouteOutcome;
            this.closeReason = string;
        }
    }

    public static enum PurchaseRouteOutcome {
        INVALID_ROW,
        FULL,
        INSUFFICIENT_CURRENCY,
        PURCHASED;

    }

    public static interface PetRefresher {
        public void refresh(PetState var1);
    }

    public static interface EvolutionCandidateProvider {
        public EvolutionCandidate candidateFor(int var1);
    }

    public static final class LevelUpPetResult {
        public final int petIndex;
        public final int speciesId;
        public final int levelBefore;
        public final int levelAfter;
        public final EvolutionCandidate candidate;
        public final boolean enqueued;

        private LevelUpPetResult(int n, int n2, int n3, int n4, EvolutionCandidate evolutionCandidate, boolean bl) {
            this.petIndex = n;
            this.speciesId = n2;
            this.levelBefore = n3;
            this.levelAfter = n4;
            this.candidate = evolutionCandidate;
            this.enqueued = bl;
        }
    }

    public static final class LevelUpResult {
        public final int changed;
        public final int queueSize;
        public final int sourceG;
        public final int selectionLevel;
        public final int selectionSpecies;
        public final List<LevelUpPetResult> pets;

        private LevelUpResult(int n, int n2, int n3, int n4, int n5, List<LevelUpPetResult> list) {
            this.changed = n;
            this.queueSize = n2;
            this.sourceG = n3;
            this.selectionLevel = n4;
            this.selectionSpecies = n5;
            this.pets = list;
        }
    }

    public static final class CurrencyRewardResult {
        public final CurrencyEngine.CurrencyKind kind;
        public final int before;
        public final int after;
        public final int amount;

        private CurrencyRewardResult(CurrencyEngine.CurrencyKind currencyKind, int n, int n2, int n3) {
            this.kind = currencyKind;
            this.before = n;
            this.after = n2;
            this.amount = n3;
        }
    }

    public static final class ServiceProductOpenResult {
        public final ServiceProductOpenOutcome outcome;
        public final int productId;
        public final int selectedRow;

        private ServiceProductOpenResult(ServiceProductOpenOutcome serviceProductOpenOutcome, int n, int n2) {
            this.outcome = serviceProductOpenOutcome;
            this.productId = n;
            this.selectedRow = n2;
        }
    }

    public static enum ServiceProductOpenOutcome {
        ALL_PETS_MAX_LEVEL,
        OPEN_CONFIRM,
        UNSUPPORTED;

    }

    public static final class ServiceProductConfirmResult {
        public final ServiceProductConfirmOutcome outcome;
        public final int productId;
        public final int selectedRow;

        private ServiceProductConfirmResult(ServiceProductConfirmOutcome serviceProductConfirmOutcome, int n, int n2) {
            this.outcome = serviceProductConfirmOutcome;
            this.productId = n;
            this.selectedRow = n2;
        }
    }

    public static enum ServiceProductConfirmOutcome {
        LEVEL_UP_ROSTER,
        GRANT_BADGES,
        GRANT_MONEY,
        UNSUPPORTED;

    }

    public static final class ServiceProductApplyResult {
        public final ServiceProductApplyOutcome outcome;
        public final int productId;
        public final int selectedRow;
        public final boolean resetEvolutionRuntimeState;
        public final LevelUpResult levelUp;
        public final CurrencyRewardResult currencyReward;

        private ServiceProductApplyResult(ServiceProductApplyOutcome serviceProductApplyOutcome, int n, int n2, boolean bl, LevelUpResult levelUpResult, CurrencyRewardResult currencyRewardResult) {
            this.outcome = serviceProductApplyOutcome;
            this.productId = n;
            this.selectedRow = n2;
            this.resetEvolutionRuntimeState = bl;
            this.levelUp = levelUpResult;
            this.currencyReward = currencyRewardResult;
        }

        private static ServiceProductApplyResult levelUp(ServiceProductConfirmResult serviceProductConfirmResult, LevelUpResult levelUpResult) {
            return new ServiceProductApplyResult(ServiceProductApplyOutcome.LEVEL_UP_ROSTER, serviceProductConfirmResult.productId, serviceProductConfirmResult.selectedRow, true, levelUpResult, null);
        }

        private static ServiceProductApplyResult badges(ServiceProductConfirmResult serviceProductConfirmResult, CurrencyRewardResult currencyRewardResult) {
            return new ServiceProductApplyResult(ServiceProductApplyOutcome.GRANTED_BADGES, serviceProductConfirmResult.productId, serviceProductConfirmResult.selectedRow, false, null, currencyRewardResult);
        }

        private static ServiceProductApplyResult money(ServiceProductConfirmResult serviceProductConfirmResult, CurrencyRewardResult currencyRewardResult) {
            return new ServiceProductApplyResult(ServiceProductApplyOutcome.GRANTED_MONEY, serviceProductConfirmResult.productId, serviceProductConfirmResult.selectedRow, false, null, currencyRewardResult);
        }

        private static ServiceProductApplyResult unsupported(ServiceProductConfirmResult serviceProductConfirmResult) {
            return new ServiceProductApplyResult(ServiceProductApplyOutcome.UNSUPPORTED, serviceProductConfirmResult.productId, serviceProductConfirmResult.selectedRow, false, null, null);
        }
    }

    public static enum ServiceProductApplyOutcome {
        LEVEL_UP_ROSTER,
        GRANTED_BADGES,
        GRANTED_MONEY,
        UNSUPPORTED;

    }
}

