/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle;

public final class BattleSelectionEngine {
    public SkillValidationResult decideSkillValidation(SkillValidationInput skillValidationInput) {
        if (!skillValidationInput.hasSkillSelection || !skillValidationInput.hasPlayerUnit) {
            return new SkillValidationResult(SkillValidationOutcome.SKILL_EMPTY);
        }
        if (skillValidationInput.skillSlot < 0 || skillValidationInput.skillPp <= 0) {
            return new SkillValidationResult(SkillValidationOutcome.SKILL_NO_PP);
        }
        return new SkillValidationResult(SkillValidationOutcome.READY);
    }

    public SkillTargetResult decideSkillTarget(SkillTargetInput skillTargetInput) {
        if (skillTargetInput.targetCount <= 0) {
            return new SkillTargetResult(SkillTargetOutcome.NO_TARGET);
        }
        return new SkillTargetResult(skillTargetInput.formation == 0 ? SkillTargetOutcome.EXECUTE_DIRECT : SkillTargetOutcome.SELECT_TARGET);
    }

    public TargetConfirmResult decideTargetConfirm(TargetConfirmInput targetConfirmInput) {
        return new TargetConfirmResult(targetConfirmInput.targetCount <= 0 ? TargetConfirmOutcome.NO_TARGET : TargetConfirmOutcome.EXECUTE_SELECTED);
    }

    public TargetPlan planTargets(TargetInput targetInput) {
        int[] nArray = this.normalTargetSlots(targetInput);
        if (targetInput.actorHasDebuff9) {
            int[] nArray2;
            return new TargetPlan(nArray, nArray2, TargetMode.DEBUFF9_RANDOM, (nArray2 = this.livingExceptAttacker(targetInput)).length > 0 ? nArray2.length : 0);
        }
        if (targetInput.targetSide == 0 && targetInput.actorHasDebuff8) {
            return new TargetPlan(nArray, this.selfThenOpponent(targetInput), TargetMode.DEBUFF8_ROLL, 100);
        }
        return new TargetPlan(nArray, nArray, TargetMode.NORMAL, 0);
    }

    public int resolveTargetIndex(TargetPlan targetPlan, int n) {
        if (targetPlan.targetSlots.length == 0) {
            return 0;
        }
        if (targetPlan.mode == TargetMode.DEBUFF9_RANDOM) {
            return Math.max(0, Math.min(targetPlan.targetSlots.length - 1, n));
        }
        if (targetPlan.mode == TargetMode.DEBUFF8_ROLL) {
            return n < 55 ? 0 : Math.min(1, targetPlan.targetSlots.length - 1);
        }
        return 0;
    }

    public CatchSelectionResult decideCatchSelection(CatchSelectionInput catchSelectionInput) {
        if (!catchSelectionInput.hasSelection) {
            return new CatchSelectionResult(CatchSelectionOutcome.NO_BALLS);
        }
        if (catchSelectionInput.itemCount <= 0) {
            return new CatchSelectionResult(catchSelectionInput.itemId == 0 ? CatchSelectionOutcome.GRANT_PC_FREE_BALL : CatchSelectionOutcome.NO_BALLS);
        }
        return new CatchSelectionResult(CatchSelectionOutcome.USE_BALL);
    }

    public ItemListResult decideItemList(ItemListInput itemListInput) {
        if (!itemListInput.hasSelection) {
            return new ItemListResult(ItemListOutcome.NO_ITEMS);
        }
        if (itemListInput.behavior >= 7 && itemListInput.behavior <= 10) {
            return new ItemListResult(ItemListOutcome.NOT_IN_BATTLE);
        }
        return new ItemListResult(ItemListOutcome.OPEN_TARGET_LIST);
    }

    public ItemTargetResult decideItemTarget(ItemTargetInput itemTargetInput) {
        if (!itemTargetInput.hasTargetSelection) {
            return new ItemTargetResult(ItemTargetOutcome.NO_TARGET, -1);
        }
        if (itemTargetInput.itemCount <= 0) {
            return new ItemTargetResult(ItemTargetOutcome.NO_ITEM_COUNT, -1);
        }
        if (!itemTargetInput.targetAvailable) {
            return new ItemTargetResult(ItemTargetOutcome.NO_TARGET, -1);
        }
        if (itemTargetInput.validationCode != -1) {
            return new ItemTargetResult(ItemTargetOutcome.VALIDATION_WARNING, itemTargetInput.validationCode);
        }
        if (itemTargetInput.behavior >= 1 && itemTargetInput.behavior <= 6) {
            return new ItemTargetResult(ItemTargetOutcome.APPLY_ITEM, -1);
        }
        return new ItemTargetResult(ItemTargetOutcome.NOT_IN_BATTLE, -1);
    }

    public PetSwitchResult decidePetSwitch(PetSwitchInput petSwitchInput) {
        if (!petSwitchInput.hasSelection || !petSwitchInput.selectedIndexValid) {
            return new PetSwitchResult(PetSwitchOutcome.NO_SWITCH_PET);
        }
        if (!petSwitchInput.selectedPetAlive) {
            return new PetSwitchResult(PetSwitchOutcome.PET_CANNOT_BATTLE);
        }
        if (petSwitchInput.selectedPetActive) {
            return new PetSwitchResult(PetSwitchOutcome.PET_ALREADY_ACTIVE);
        }
        return new PetSwitchResult(PetSwitchOutcome.APPLY_SWITCH);
    }

    public ShopSelectionResult decideShopSelection(ShopSelectionInput shopSelectionInput) {
        if (!shopSelectionInput.hasSelection || !shopSelectionInput.rowAvailable) {
            return new ShopSelectionResult(ShopSelectionOutcome.NO_SHOP_ITEMS);
        }
        if (shopSelectionInput.maxQuantity <= 0) {
            return new ShopSelectionResult(ShopSelectionOutcome.SHOP_ITEM_FULL);
        }
        return new ShopSelectionResult(ShopSelectionOutcome.OPEN_CONFIRM);
    }

    public ShopPurchaseResult decideShopPurchase(ShopPurchaseInput shopPurchaseInput) {
        return new ShopPurchaseResult(shopPurchaseInput.canPay ? ShopPurchaseOutcome.BUY : ShopPurchaseOutcome.NOT_ENOUGH_CURRENCY);
    }

    private int[] normalTargetSlots(TargetInput targetInput) {
        if (targetInput.targetSide == 1) {
            if (targetInput.actorPlayer && targetInput.playerAlive) {
                return new int[]{1};
            }
            if (!targetInput.actorPlayer && targetInput.enemyAlive) {
                return new int[]{0};
            }
            return new int[0];
        }
        if (targetInput.actorPlayer && targetInput.enemyAlive) {
            return new int[]{0};
        }
        if (!targetInput.actorPlayer && targetInput.playerAlive) {
            return new int[]{1};
        }
        return new int[0];
    }

    private int[] livingExceptAttacker(TargetInput targetInput) {
        int[] nArray;
        if (targetInput.actorPlayer) {
            int[] nArray2;
            if (targetInput.enemyAlive) {
                int[] nArray3 = new int[1];
                nArray2 = nArray3;
                nArray3[0] = 0;
            } else {
                nArray2 = new int[]{};
            }
            return nArray2;
        }
        if (targetInput.playerAlive) {
            int[] nArray4 = new int[1];
            nArray = nArray4;
            nArray4[0] = 1;
        } else {
            nArray = new int[]{};
        }
        return nArray;
    }

    private int[] selfThenOpponent(TargetInput targetInput) {
        int n;
        int n2 = (targetInput.actorPlayer ? targetInput.playerAlive : targetInput.enemyAlive) ? 1 : (n = 0);
        if (targetInput.actorPlayer ? targetInput.enemyAlive : targetInput.playerAlive) {
            ++n;
        }
        int[] nArray = new int[n];
        int n3 = 0;
        if (targetInput.actorPlayer ? targetInput.playerAlive : targetInput.enemyAlive) {
            int n4 = nArray[n3++] = targetInput.actorPlayer ? 1 : 0;
        }
        if (targetInput.actorPlayer ? targetInput.enemyAlive : targetInput.playerAlive) {
            nArray[n3] = targetInput.actorPlayer ? 0 : 1;
        }
        return nArray;
    }

    public static final class SkillValidationInput {
        public final boolean hasSkillSelection;
        public final boolean hasPlayerUnit;
        public final int skillSlot;
        public final int skillPp;

        public SkillValidationInput(boolean bl, boolean bl2, int n, int n2) {
            this.hasSkillSelection = bl;
            this.hasPlayerUnit = bl2;
            this.skillSlot = n;
            this.skillPp = n2;
        }
    }

    public static final class SkillValidationResult {
        public final SkillValidationOutcome outcome;

        private SkillValidationResult(SkillValidationOutcome skillValidationOutcome) {
            this.outcome = skillValidationOutcome;
        }
    }

    public static enum SkillValidationOutcome {
        SKILL_EMPTY,
        SKILL_NO_PP,
        READY;

    }

    public static final class SkillTargetInput {
        public final int targetCount;
        public final int formation;

        public SkillTargetInput(int n, int n2) {
            this.targetCount = n;
            this.formation = n2;
        }
    }

    public static final class SkillTargetResult {
        public final SkillTargetOutcome outcome;

        private SkillTargetResult(SkillTargetOutcome skillTargetOutcome) {
            this.outcome = skillTargetOutcome;
        }
    }

    public static enum SkillTargetOutcome {
        NO_TARGET,
        EXECUTE_DIRECT,
        SELECT_TARGET;

    }

    public static final class TargetConfirmResult {
        public final TargetConfirmOutcome outcome;

        private TargetConfirmResult(TargetConfirmOutcome targetConfirmOutcome) {
            this.outcome = targetConfirmOutcome;
        }
    }

    public static final class TargetConfirmInput {
        public final int targetCount;

        public TargetConfirmInput(int n) {
            this.targetCount = n;
        }
    }

    public static enum TargetConfirmOutcome {
        NO_TARGET,
        EXECUTE_SELECTED;

    }

    public static final class TargetInput {
        public final boolean actorPlayer;
        public final int targetSide;
        public final boolean playerAlive;
        public final boolean enemyAlive;
        public final boolean actorHasDebuff9;
        public final boolean actorHasDebuff8;

        public TargetInput(boolean bl, int n, boolean bl2, boolean bl3, boolean bl4, boolean bl5) {
            this.actorPlayer = bl;
            this.targetSide = n;
            this.playerAlive = bl2;
            this.enemyAlive = bl3;
            this.actorHasDebuff9 = bl4;
            this.actorHasDebuff8 = bl5;
        }
    }

    public static final class TargetPlan {
        public final int[] normalSlots;
        public final int[] targetSlots;
        public final TargetMode mode;
        public final int randomBound;

        private TargetPlan(int[] nArray, int[] nArray2, TargetMode targetMode, int n) {
            this.normalSlots = nArray;
            this.targetSlots = nArray2;
            this.mode = targetMode;
            this.randomBound = n;
        }
    }

    public static enum TargetMode {
        NORMAL,
        DEBUFF9_RANDOM,
        DEBUFF8_ROLL;

    }

    public static final class CatchSelectionInput {
        public final boolean hasSelection;
        public final int itemId;
        public final int itemCount;

        public CatchSelectionInput(boolean bl, int n, int n2) {
            this.hasSelection = bl;
            this.itemId = n;
            this.itemCount = n2;
        }
    }

    public static final class CatchSelectionResult {
        public final CatchSelectionOutcome outcome;

        private CatchSelectionResult(CatchSelectionOutcome catchSelectionOutcome) {
            this.outcome = catchSelectionOutcome;
        }
    }

    public static enum CatchSelectionOutcome {
        NO_BALLS,
        GRANT_PC_FREE_BALL,
        USE_BALL;

    }

    public static final class ItemListInput {
        public final boolean hasSelection;
        public final int behavior;

        public ItemListInput(boolean bl, int n) {
            this.hasSelection = bl;
            this.behavior = n;
        }
    }

    public static final class ItemListResult {
        public final ItemListOutcome outcome;

        private ItemListResult(ItemListOutcome itemListOutcome) {
            this.outcome = itemListOutcome;
        }
    }

    public static enum ItemListOutcome {
        NO_ITEMS,
        NOT_IN_BATTLE,
        OPEN_TARGET_LIST;

    }

    public static final class ItemTargetInput {
        public final boolean hasTargetSelection;
        public final int itemCount;
        public final boolean targetAvailable;
        public final int validationCode;
        public final int behavior;

        public ItemTargetInput(boolean bl, int n, boolean bl2, int n2, int n3) {
            this.hasTargetSelection = bl;
            this.itemCount = n;
            this.targetAvailable = bl2;
            this.validationCode = n2;
            this.behavior = n3;
        }
    }

    public static final class ItemTargetResult {
        public final ItemTargetOutcome outcome;
        public final int validationCode;

        private ItemTargetResult(ItemTargetOutcome itemTargetOutcome, int n) {
            this.outcome = itemTargetOutcome;
            this.validationCode = n;
        }
    }

    public static enum ItemTargetOutcome {
        NO_TARGET,
        NO_ITEM_COUNT,
        VALIDATION_WARNING,
        APPLY_ITEM,
        NOT_IN_BATTLE;

    }

    public static final class PetSwitchInput {
        public final boolean hasSelection;
        public final boolean selectedIndexValid;
        public final boolean selectedPetAlive;
        public final boolean selectedPetActive;

        public PetSwitchInput(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
            this.hasSelection = bl;
            this.selectedIndexValid = bl2;
            this.selectedPetAlive = bl3;
            this.selectedPetActive = bl4;
        }
    }

    public static final class PetSwitchResult {
        public final PetSwitchOutcome outcome;

        private PetSwitchResult(PetSwitchOutcome petSwitchOutcome) {
            this.outcome = petSwitchOutcome;
        }
    }

    public static enum PetSwitchOutcome {
        NO_SWITCH_PET,
        PET_CANNOT_BATTLE,
        PET_ALREADY_ACTIVE,
        APPLY_SWITCH;

    }

    public static final class ShopSelectionInput {
        public final boolean hasSelection;
        public final boolean rowAvailable;
        public final int maxQuantity;

        public ShopSelectionInput(boolean bl, boolean bl2, int n) {
            this.hasSelection = bl;
            this.rowAvailable = bl2;
            this.maxQuantity = n;
        }
    }

    public static final class ShopSelectionResult {
        public final ShopSelectionOutcome outcome;

        private ShopSelectionResult(ShopSelectionOutcome shopSelectionOutcome) {
            this.outcome = shopSelectionOutcome;
        }
    }

    public static enum ShopSelectionOutcome {
        NO_SHOP_ITEMS,
        SHOP_ITEM_FULL,
        OPEN_CONFIRM;

    }

    public static final class ShopPurchaseResult {
        public final ShopPurchaseOutcome outcome;

        private ShopPurchaseResult(ShopPurchaseOutcome shopPurchaseOutcome) {
            this.outcome = shopPurchaseOutcome;
        }
    }

    public static final class ShopPurchaseInput {
        public final boolean canPay;

        public ShopPurchaseInput(boolean bl) {
            this.canPay = bl;
        }
    }

    public static enum ShopPurchaseOutcome {
        NOT_ENOUGH_CURRENCY,
        BUY;

    }
}

