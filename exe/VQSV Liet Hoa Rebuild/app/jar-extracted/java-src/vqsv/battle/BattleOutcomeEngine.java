/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle;

public final class BattleOutcomeEngine {
    public CatchResult decideCatch(CatchInput catchInput) {
        int n = this.calculateCatchChance(catchInput);
        return new CatchResult(n, !catchInput.forceFail && catchInput.roll < n);
    }

    public int calculateCatchChance(CatchInput catchInput) {
        int n;
        int[] nArray;
        if (catchInput.itemId == 0) {
            return 100;
        }
        int n2 = 1;
        if (catchInput.enemyHp <= catchInput.enemyMaxHp * 15 / 100) {
            n2 = 85;
        } else if (catchInput.enemyHp <= catchInput.enemyMaxHp * 50 / 100) {
            n2 = 45;
        } else if (catchInput.enemyHp <= catchInput.enemyMaxHp) {
            n2 = 20;
        }
        n2 = n2 * catchInput.itemParamA / 100;
        int[] nArray2 = new int[]{110, 100, 95, 80, 70};
        int n3 = Math.max(0, Math.min(nArray2.length - 1, catchInput.enemyNature - 1));
        n2 = n2 * nArray2[n3] / 100;
        int n4 = 0;
        if (catchInput.targetDebuff1) {
            n4 = 1;
        }
        if (catchInput.targetDebuff2) {
            n4 = 2;
        }
        if (catchInput.targetDebuff10) {
            n4 = 3;
        }
        if (catchInput.attackerHeldItem11) {
            n4 = 4;
        }
        int[] nArray3 = new int[]{10, 11, 12, 12, 12};
        n2 = n2 * nArray3[n4] / 10;
        if (catchInput.attackerHeldItem11) {
            n2 = n2 * (100 + catchInput.heldItem11Bonus) / 100;
        }
        int[] nArray4 = new int[]{1000, 500, 1, 1000};
        int n5 = Math.max(0, Math.min(nArray4.length - 1, catchInput.enemyRelationClass));
        n2 = n2 * nArray4[n5] / 1000;
        if (catchInput.enemyLevel >= 20 && n2 >= (nArray = new int[]{0, 15, 35, 65})[n = Math.max(0, Math.min(nArray.length - 1, catchInput.itemId))]) {
            n2 = nArray[n];
        }
        return Math.max(1, Math.min(100, n2 += Math.max(0, catchInput.captureBonusPoints)));
    }

    public CatchStorageResult decideCatchStorage(CatchStorageInput catchStorageInput) {
        if (catchStorageInput.rosterSize < 6) {
            return new CatchStorageResult(CatchStorageOutcome.ROSTER, 0);
        }
        if (catchStorageInput.bankSize < catchStorageInput.bankCapacity) {
            return new CatchStorageResult(CatchStorageOutcome.BANK, 1);
        }
        return new CatchStorageResult(CatchStorageOutcome.RELEASE, 2);
    }

    public CatchOpenBoxResult decideCatchOpenBox(int n) {
        if (n == 2) {
            return new CatchOpenBoxResult(CatchOpenBoxOutcome.SHOW_BANK_NOTICE);
        }
        if (n == 1 || n == 4) {
            return new CatchOpenBoxResult(CatchOpenBoxOutcome.COMPLETE);
        }
        return new CatchOpenBoxResult(CatchOpenBoxOutcome.WAIT);
    }

    public CatchFailureOutcome decideCatchFailure(boolean bl) {
        return bl ? CatchFailureOutcome.QUEUE_BUNNY_RETRY : CatchFailureOutcome.RETURN_DISPATCH;
    }

    public int winResultIndex(boolean bl, int n) {
        return bl ? n : 0;
    }

    public int winResultIndex(boolean bl, int n, boolean bl2, int n2) {
        if (n2 >= 0 && bl2) {
            return n2;
        }
        return this.winResultIndex(bl, n);
    }

    public int loseResultIndex(int n) {
        return Math.max(0, n);
    }

    public int loseResultIndex(int n, int n2) {
        return n2 >= 0 ? n2 : this.loseResultIndex(n);
    }

    public boolean expEligible(ExpEligibilityInput expEligibilityInput) {
        return expEligibilityInput.enemyPresent && expEligibilityInput.enemyHp <= 0 && expEligibilityInput.playerPresent && expEligibilityInput.playerUnitPresent && !expEligibilityInput.bunnyCapture;
    }

    public int expAward(ExpAwardInput expAwardInput) {
        long l;
        int n = Math.max(1, expAwardInput.enemyLevel);
        int n2 = Math.max(1, Math.min(5, expAwardInput.enemyNature));
        int[] nArray = new int[]{10, 11, 12, 13, 15};
        int[] nArray2 = new int[]{10, 12, 13, 14, 15, 16};
        int[] nArray3 = new int[]{105, 100, 80, 60, 40, 20, 5};
        int n3 = ((n << 1) * n + 50) * nArray[n2 - 1] / 10 + 400;
        int n4 = Math.max(1, expAwardInput.levelFactorLevel) - n;
        int n5 = n4 >= 6 ? nArray3[6] : (n4 > 0 ? nArray3[n4] : (n4 == 0 ? nArray3[1] : nArray3[0]));
        int n6 = Math.max(1, Math.min(6, expAwardInput.participantCount));
        int n7 = Math.max(0, n3 / n6 * nArray2[n6 - 1] * n5 / Math.max(1, expAwardInput.divisor));
        int n8 = expAwardInput.heldItem5 ? Math.max(0, expAwardInput.heldItem5Multiplier + 100) : 100;
        int n9 = Math.max(0, expAwardInput.experienceMultiplierPercent);
        if (!expAwardInput.experienceMultiplierStackable && n9 >= 100) {
            l = (long)n7 * (long)Math.max(n8, n9) / 100L;
        } else {
            l = (long)n7 * (long)n8 / 100L;
            l = l * (long)n9 / 100L;
        }
        return l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)l;
    }

    public ReserveShareResult decideReserveShare(ReserveShareInput reserveShareInput) {
        if (reserveShareInput.globalShare) {
            return new ReserveShareResult(ReserveShareOutcome.SHARE, 3000);
        }
        if (reserveShareInput.heldItem6) {
            return new ReserveShareResult(ReserveShareOutcome.SHARE, 1000);
        }
        return new ReserveShareResult(ReserveShareOutcome.SKIP, 0);
    }

    public boolean expDisplayEligible(boolean bl, int n) {
        return bl && n < 50;
    }

    public ExpCompletionOutcome decideExpCompletion(boolean bl, boolean bl2) {
        if (bl) {
            return ExpCompletionOutcome.OPEN_SKILL_LEARN;
        }
        if (bl2) {
            return ExpCompletionOutcome.LEVEL_AGAIN;
        }
        return ExpCompletionOutcome.FINISH_PET;
    }

    public int passiveHealAmount(int n, int n2) {
        return Math.max(0, n * n2 / 100);
    }

    public EvolutionResult decideEvolution(EvolutionInput evolutionInput) {
        int n;
        int n2 = evolutionInput.targetKind == 1 || evolutionInput.targetKind == 2 ? 1 : (n = evolutionInput.targetKind == 3 ? 2 : 0);
        int n3 = evolutionInput.targetKind == 1 ? 12 : (evolutionInput.targetKind == 2 ? 30 : (evolutionInput.targetKind == 3 ? 5 : Integer.MAX_VALUE));
        boolean bl = evolutionInput.currentValid && evolutionInput.targetValid && evolutionInput.targetSpeciesId >= 0 && n > 0 && evolutionInput.currentLevel >= n3;
        return new EvolutionResult(bl, n, n3, evolutionInput.materialNeed <= 0 || evolutionInput.materialCount >= evolutionInput.materialNeed);
    }

    public LoseOutcome decideLose(boolean bl) {
        return bl ? LoseOutcome.SHOW_REVIVE_PROMPT : LoseOutcome.RESET_TO_WORLD;
    }

    public LoseReviveOutcome decideLoseRevive(LoseReviveInput loseReviveInput) {
        if (loseReviveInput.cancelled || loseReviveInput.insufficientPhase) {
            return LoseReviveOutcome.FALLBACK_TO_WORLD;
        }
        return loseReviveInput.money >= loseReviveInput.cost ? LoseReviveOutcome.REVIVE : LoseReviveOutcome.SHOW_INSUFFICIENT;
    }

    public static final class CatchInput {
        public final int itemId;
        public final int itemParamA;
        public final int enemyHp;
        public final int enemyMaxHp;
        public final int enemyNature;
        public final int heldItem11Bonus;
        public final int captureBonusPoints;
        public final int enemyRelationClass;
        public final int enemyLevel;
        public final int roll;
        public final boolean targetDebuff1;
        public final boolean targetDebuff2;
        public final boolean targetDebuff10;
        public final boolean attackerHeldItem11;
        public final boolean forceFail;

        public CatchInput(int n, int n2, int n3, int n4, int n5, boolean bl, boolean bl2, boolean bl3, boolean bl4, int n6, int n7, int n8, int n9, int n10, boolean bl5) {
            this.itemId = n;
            this.itemParamA = n2;
            this.enemyHp = n3;
            this.enemyMaxHp = n4;
            this.enemyNature = n5;
            this.targetDebuff1 = bl;
            this.targetDebuff2 = bl2;
            this.targetDebuff10 = bl3;
            this.attackerHeldItem11 = bl4;
            this.heldItem11Bonus = n6;
            this.captureBonusPoints = Math.max(0, n7);
            this.enemyRelationClass = n8;
            this.enemyLevel = n9;
            this.roll = n10;
            this.forceFail = bl5;
        }
    }

    public static final class CatchResult {
        public final int chance;
        public final boolean caught;

        private CatchResult(int n, boolean bl) {
            this.chance = n;
            this.caught = bl;
        }
    }

    public static final class CatchStorageInput {
        public final int rosterSize;
        public final int bankSize;
        public final int bankCapacity;

        public CatchStorageInput(int n, int n2) {
            this(n, n2, 100);
        }

        public CatchStorageInput(int n, int n2, int n3) {
            this.rosterSize = n;
            this.bankSize = n2;
            this.bankCapacity = Math.max(0, n3);
        }
    }

    public static final class CatchStorageResult {
        public final CatchStorageOutcome outcome;
        public final int sourceResult;

        private CatchStorageResult(CatchStorageOutcome catchStorageOutcome, int n) {
            this.outcome = catchStorageOutcome;
            this.sourceResult = n;
        }
    }

    public static enum CatchStorageOutcome {
        ROSTER,
        BANK,
        RELEASE;

    }

    public static final class CatchOpenBoxResult {
        public final CatchOpenBoxOutcome outcome;

        private CatchOpenBoxResult(CatchOpenBoxOutcome catchOpenBoxOutcome) {
            this.outcome = catchOpenBoxOutcome;
        }
    }

    public static enum CatchOpenBoxOutcome {
        WAIT,
        SHOW_BANK_NOTICE,
        COMPLETE;

    }

    public static enum CatchFailureOutcome {
        QUEUE_BUNNY_RETRY,
        RETURN_DISPATCH;

    }

    public static final class ExpEligibilityInput {
        public final boolean enemyPresent;
        public final boolean playerPresent;
        public final boolean playerUnitPresent;
        public final boolean bunnyCapture;
        public final int enemyHp;

        public ExpEligibilityInput(boolean bl, int n, boolean bl2, boolean bl3, boolean bl4) {
            this.enemyPresent = bl;
            this.enemyHp = n;
            this.playerPresent = bl2;
            this.playerUnitPresent = bl3;
            this.bunnyCapture = bl4;
        }
    }

    public static final class ExpAwardInput {
        public final int enemyLevel;
        public final int enemyNature;
        public final int levelFactorLevel;
        public final int participantCount;
        public final int divisor;
        public final int heldItem5Multiplier;
        public final int experienceMultiplierPercent;
        public final boolean heldItem5;
        public final boolean experienceMultiplierStackable;

        public ExpAwardInput(int n, int n2, int n3, int n4, int n5, boolean bl, int n6) {
            this(n, n2, n3, n4, n5, bl, n6, 100, true);
        }

        public ExpAwardInput(int n, int n2, int n3, int n4, int n5, boolean bl, int n6, int n7, boolean bl2) {
            this.enemyLevel = n;
            this.enemyNature = n2;
            this.levelFactorLevel = n3;
            this.participantCount = n4;
            this.divisor = n5;
            this.heldItem5 = bl;
            this.heldItem5Multiplier = n6;
            this.experienceMultiplierPercent = Math.max(0, n7);
            this.experienceMultiplierStackable = bl2;
        }
    }

    public static final class ReserveShareInput {
        public final boolean globalShare;
        public final boolean heldItem6;

        public ReserveShareInput(boolean bl, boolean bl2) {
            this.globalShare = bl;
            this.heldItem6 = bl2;
        }
    }

    public static final class ReserveShareResult {
        public final ReserveShareOutcome outcome;
        public final int divisor;

        private ReserveShareResult(ReserveShareOutcome reserveShareOutcome, int n) {
            this.outcome = reserveShareOutcome;
            this.divisor = n;
        }
    }

    public static enum ReserveShareOutcome {
        SKIP,
        SHARE;

    }

    public static enum ExpCompletionOutcome {
        OPEN_SKILL_LEARN,
        LEVEL_AGAIN,
        FINISH_PET;

    }

    public static final class EvolutionInput {
        public final boolean currentValid;
        public final boolean targetValid;
        public final int targetSpeciesId;
        public final int targetKind;
        public final int currentLevel;
        public final int materialNeed;
        public final int materialCount;

        public EvolutionInput(boolean bl, boolean bl2, int n, int n2, int n3, int n4, int n5) {
            this.currentValid = bl;
            this.targetValid = bl2;
            this.targetSpeciesId = n;
            this.targetKind = n2;
            this.currentLevel = n3;
            this.materialNeed = n4;
            this.materialCount = n5;
        }
    }

    public static final class EvolutionResult {
        public final boolean eligible;
        public final boolean materialEnough;
        public final int sourceKind;
        public final int requiredLevel;

        private EvolutionResult(boolean bl, int n, int n2, boolean bl2) {
            this.eligible = bl;
            this.sourceKind = n;
            this.requiredLevel = n2;
            this.materialEnough = bl2;
        }
    }

    public static enum LoseOutcome {
        SHOW_REVIVE_PROMPT,
        RESET_TO_WORLD;

    }

    public static final class LoseReviveInput {
        public final boolean cancelled;
        public final boolean insufficientPhase;
        public final int money;
        public final int cost;

        public LoseReviveInput(boolean bl, boolean bl2, int n, int n2) {
            this.cancelled = bl;
            this.insufficientPhase = bl2;
            this.money = n;
            this.cost = n2;
        }
    }

    public static enum LoseReviveOutcome {
        FALLBACK_TO_WORLD,
        REVIVE,
        SHOW_INSUFFICIENT;

    }
}

