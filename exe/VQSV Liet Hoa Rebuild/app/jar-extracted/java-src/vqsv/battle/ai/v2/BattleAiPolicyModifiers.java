/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

public final class BattleAiPolicyModifiers {
    public static final BattleAiPolicyModifiers NONE = new BattleAiPolicyModifiers(0, 0, 0, 0, 0, 0, 0, 0, 0);
    public final int immediatePercentDelta;
    public final int survivalPercentDelta;
    public final int setupPercentDelta;
    public final int tempoPercentDelta;
    public final int resourcePercentDelta;
    public final int futurePercentDelta;
    public final int riskPercentDelta;
    public final int repetitionPercentDelta;
    public final int switchMarginDelta;

    public BattleAiPolicyModifiers(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
        this.immediatePercentDelta = n;
        this.survivalPercentDelta = n2;
        this.setupPercentDelta = n3;
        this.tempoPercentDelta = n4;
        this.resourcePercentDelta = n5;
        this.futurePercentDelta = n6;
        this.riskPercentDelta = n7;
        this.repetitionPercentDelta = n8;
        this.switchMarginDelta = n9;
    }

    public BattleAiPolicyModifiers plus(BattleAiPolicyModifiers battleAiPolicyModifiers) {
        if (battleAiPolicyModifiers == null) {
            return this;
        }
        return new BattleAiPolicyModifiers(this.immediatePercentDelta + battleAiPolicyModifiers.immediatePercentDelta, this.survivalPercentDelta + battleAiPolicyModifiers.survivalPercentDelta, this.setupPercentDelta + battleAiPolicyModifiers.setupPercentDelta, this.tempoPercentDelta + battleAiPolicyModifiers.tempoPercentDelta, this.resourcePercentDelta + battleAiPolicyModifiers.resourcePercentDelta, this.futurePercentDelta + battleAiPolicyModifiers.futurePercentDelta, this.riskPercentDelta + battleAiPolicyModifiers.riskPercentDelta, this.repetitionPercentDelta + battleAiPolicyModifiers.repetitionPercentDelta, this.switchMarginDelta + battleAiPolicyModifiers.switchMarginDelta);
    }
}

