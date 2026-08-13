/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.List;
import java.util.Map;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.BagItemState;
import vqsv.inventory.SpecialRewardEngine;
import vqsv.inventory.SpecialRewardState;
import vqsv.pet.PetState;

public final class PetItemService {
    private static final int SPECIAL_ITEM_REQUIRED_LEVEL = 50;
    private final BagInventoryEngine bagEngine = new BagInventoryEngine();
    private final SpecialRewardEngine specialRewardEngine = new SpecialRewardEngine();

    public SpecialItemResult useSpecialItem(List<PetState> list, int n, Map<Integer, SpecialRewardState> map, int n2) {
        if (!PetItemService.validPetIndex(list, n)) {
            return SpecialItemResult.invalid(n, n2);
        }
        PetState petState = list.get(n);
        if (petState.level < 50) {
            return SpecialItemResult.levelTooLow(n, n2, petState.level, petState.sourceSpecialUseId);
        }
        SpecialRewardState specialRewardState = map.get(n2);
        if (!this.specialRewardEngine.canConsume(specialRewardState)) {
            return SpecialItemResult.missingReward(n, n2, petState.level, petState.sourceSpecialUseId);
        }
        int n3 = petState.sourceSpecialUseId;
        SpecialRewardEngine.Mutation mutation = this.specialRewardEngine.consume(specialRewardState, 1);
        petState.sourceSpecialUseId = n2;
        ++petState.refreshCount;
        return SpecialItemResult.applied(n, n2, petState.level, n3, petState.sourceSpecialUseId, mutation.stackBefore, mutation.stackAfter);
    }

    public BattleItemResult useBattleItem(BattleItemTarget battleItemTarget, Map<Integer, BagItemState> map, int n, int n2, boolean bl) {
        if (n < 0) {
            return BattleItemResult.invalidItem(n, n2);
        }
        if (bl) {
            return BattleItemResult.forbidden(n, n2);
        }
        if (battleItemTarget == null) {
            return BattleItemResult.noTarget(n, n2);
        }
        int n3 = battleItemTarget.validateBattleItem(n);
        if (n3 != -1) {
            return BattleItemResult.targetRejected(n, n2, n3);
        }
        if (!this.bagEngine.canRemove(map, n, 1)) {
            return BattleItemResult.missingItem(n, n2);
        }
        if (n2 < 1 || n2 > 6) {
            return BattleItemResult.unsupportedBehavior(n, n2);
        }
        BattleItemEffect battleItemEffect = battleItemTarget.applyBattleItem(n);
        BagInventoryEngine.Mutation mutation = this.bagEngine.remove(map, n, 1);
        return BattleItemResult.applied(n, n2, battleItemEffect, mutation.before, this.bagEngine.count(map, n));
    }

    private static boolean validPetIndex(List<PetState> list, int n) {
        return list != null && n >= 0 && n < list.size();
    }

    public static final class SpecialItemResult {
        public final SpecialItemOutcome outcome;
        public final int selectedPetIndex;
        public final int specialId;
        public final int petLevel;
        public final int specialUseBefore;
        public final int specialUseAfter;
        public final int stackBefore;
        public final int stackAfter;

        private SpecialItemResult(SpecialItemOutcome specialItemOutcome, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.outcome = specialItemOutcome;
            this.selectedPetIndex = n;
            this.specialId = n2;
            this.petLevel = n3;
            this.specialUseBefore = n4;
            this.specialUseAfter = n5;
            this.stackBefore = n6;
            this.stackAfter = n7;
        }

        private static SpecialItemResult invalid(int n, int n2) {
            return new SpecialItemResult(SpecialItemOutcome.INVALID_SELECTION, n, n2, -1, -1, -1, -1, -1);
        }

        private static SpecialItemResult levelTooLow(int n, int n2, int n3, int n4) {
            return new SpecialItemResult(SpecialItemOutcome.LEVEL_TOO_LOW, n, n2, n3, n4, n4, -1, -1);
        }

        private static SpecialItemResult missingReward(int n, int n2, int n3, int n4) {
            return new SpecialItemResult(SpecialItemOutcome.MISSING_REWARD, n, n2, n3, n4, n4, 0, 0);
        }

        private static SpecialItemResult applied(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            return new SpecialItemResult(SpecialItemOutcome.APPLIED, n, n2, n3, n4, n5, n6, n7);
        }
    }

    public static final class BattleItemResult {
        public final BattleItemOutcome outcome;
        public final int itemId;
        public final int behavior;
        public final int validation;
        public final BattleItemEffect effect;
        public final int inventoryBefore;
        public final int inventoryAfter;

        private BattleItemResult(BattleItemOutcome battleItemOutcome, int n, int n2, int n3, BattleItemEffect battleItemEffect, int n4, int n5) {
            this.outcome = battleItemOutcome;
            this.itemId = n;
            this.behavior = n2;
            this.validation = n3;
            this.effect = battleItemEffect;
            this.inventoryBefore = n4;
            this.inventoryAfter = n5;
        }

        private static BattleItemResult invalidItem(int n, int n2) {
            return BattleItemResult.unchanged(BattleItemOutcome.INVALID_ITEM, n, n2, -1);
        }

        private static BattleItemResult forbidden(int n, int n2) {
            return BattleItemResult.unchanged(BattleItemOutcome.FORBIDDEN, n, n2, -1);
        }

        private static BattleItemResult noTarget(int n, int n2) {
            return BattleItemResult.unchanged(BattleItemOutcome.NO_TARGET, n, n2, -1);
        }

        private static BattleItemResult targetRejected(int n, int n2, int n3) {
            return BattleItemResult.unchanged(BattleItemOutcome.TARGET_REJECTED, n, n2, n3);
        }

        private static BattleItemResult missingItem(int n, int n2) {
            return BattleItemResult.unchanged(BattleItemOutcome.MISSING_ITEM, n, n2, -1);
        }

        private static BattleItemResult unsupportedBehavior(int n, int n2) {
            return BattleItemResult.unchanged(BattleItemOutcome.UNSUPPORTED_BEHAVIOR, n, n2, -1);
        }

        private static BattleItemResult applied(int n, int n2, BattleItemEffect battleItemEffect, int n3, int n4) {
            return new BattleItemResult(BattleItemOutcome.APPLIED, n, n2, -1, battleItemEffect, n3, n4);
        }

        private static BattleItemResult unchanged(BattleItemOutcome battleItemOutcome, int n, int n2, int n3) {
            return new BattleItemResult(battleItemOutcome, n, n2, n3, null, -1, -1);
        }
    }

    public static interface BattleItemTarget {
        public int validateBattleItem(int var1);

        public BattleItemEffect applyBattleItem(int var1);
    }

    public static final class BattleItemEffect {
        public final int hpBefore;
        public final int hpAfter;
        public final int ppBefore;
        public final int ppAfter;
        public final int debuffsBefore;
        public final int debuffsAfter;
        public final int sourceStateFlag;

        public BattleItemEffect(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.hpBefore = n;
            this.hpAfter = n2;
            this.ppBefore = n3;
            this.ppAfter = n4;
            this.debuffsBefore = n5;
            this.debuffsAfter = n6;
            this.sourceStateFlag = n7;
        }
    }

    public static enum BattleItemOutcome {
        INVALID_ITEM,
        FORBIDDEN,
        NO_TARGET,
        TARGET_REJECTED,
        MISSING_ITEM,
        UNSUPPORTED_BEHAVIOR,
        APPLIED;

    }

    public static enum SpecialItemOutcome {
        INVALID_SELECTION,
        LEVEL_TOO_LOW,
        MISSING_REWARD,
        APPLIED;

    }
}

