/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.v2.BattleAiPolicyModifiers;

public final class BattleAiUtilityWeights {
    public final int immediatePercent;
    public final int survivalPercent;
    public final int setupPercent;
    public final int tempoPercent;
    public final int resourcePercent;
    public final int futurePercent;
    public final int riskPercent;
    public final int repetitionPercent;
    public final int switchMargin;

    private BattleAiUtilityWeights(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
        this.immediatePercent = n;
        this.survivalPercent = n2;
        this.setupPercent = n3;
        this.tempoPercent = n4;
        this.resourcePercent = n5;
        this.futurePercent = n6;
        this.riskPercent = n7;
        this.repetitionPercent = n8;
        this.switchMargin = n9;
    }

    public static BattleAiUtilityWeights forProfile(BattleAiEncounterCatalog.IntelligenceProfile intelligenceProfile) {
        switch (intelligenceProfile) {
            case INSTINCT: {
                return new BattleAiUtilityWeights(115, 80, 55, 60, 45, 25, 80, 60, 60);
            }
            case BASIC: {
                return new BattleAiUtilityWeights(110, 100, 80, 75, 75, 55, 95, 90, 35);
            }
            case TACTICAL: {
                return new BattleAiUtilityWeights(105, 110, 115, 110, 100, 100, 105, 115, 25);
            }
            case STRATEGIST: {
                return new BattleAiUtilityWeights(100, 120, 120, 120, 110, 125, 115, 125, 20);
            }
            case ADAPTIVE_BOSS: {
                return new BattleAiUtilityWeights(105, 125, 125, 125, 115, 130, 120, 130, 15);
            }
        }
        throw new IllegalArgumentException("Unsupported AI intelligence profile " + String.valueOf((Object)intelligenceProfile));
    }

    public BattleAiUtilityWeights with(BattleAiPolicyModifiers battleAiPolicyModifiers) {
        if (battleAiPolicyModifiers == null || battleAiPolicyModifiers == BattleAiPolicyModifiers.NONE) {
            return this;
        }
        return new BattleAiUtilityWeights(BattleAiUtilityWeights.bounded(this.immediatePercent + battleAiPolicyModifiers.immediatePercentDelta), BattleAiUtilityWeights.bounded(this.survivalPercent + battleAiPolicyModifiers.survivalPercentDelta), BattleAiUtilityWeights.bounded(this.setupPercent + battleAiPolicyModifiers.setupPercentDelta), BattleAiUtilityWeights.bounded(this.tempoPercent + battleAiPolicyModifiers.tempoPercentDelta), BattleAiUtilityWeights.bounded(this.resourcePercent + battleAiPolicyModifiers.resourcePercentDelta), BattleAiUtilityWeights.bounded(this.futurePercent + battleAiPolicyModifiers.futurePercentDelta), BattleAiUtilityWeights.bounded(this.riskPercent + battleAiPolicyModifiers.riskPercentDelta), BattleAiUtilityWeights.bounded(this.repetitionPercent + battleAiPolicyModifiers.repetitionPercentDelta), Math.max(0, this.switchMargin + battleAiPolicyModifiers.switchMarginDelta));
    }

    public int total(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10) {
        return BattleAiUtilityWeights.scale(n, this.immediatePercent) + BattleAiUtilityWeights.scale(n2, this.survivalPercent) + BattleAiUtilityWeights.scale(n3, this.setupPercent) + BattleAiUtilityWeights.scale(n4, this.tempoPercent) + BattleAiUtilityWeights.scale(n5, this.resourcePercent) + BattleAiUtilityWeights.scale(n6, this.futurePercent) - BattleAiUtilityWeights.scale(n7, this.riskPercent) - BattleAiUtilityWeights.scale(n8, this.repetitionPercent) + n9 + n10;
    }

    private static int scale(int n, int n2) {
        return n * n2 / 100;
    }

    private static int bounded(int n) {
        return Math.max(25, Math.min(200, n));
    }
}

