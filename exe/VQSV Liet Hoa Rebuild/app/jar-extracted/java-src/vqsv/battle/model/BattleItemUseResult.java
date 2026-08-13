/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

public final class BattleItemUseResult {
    public final int itemId;
    public final int behavior;
    public final int hpBefore;
    public final int hpAfter;
    public final int ppBefore;
    public final int ppAfter;
    public final int debuffsBefore;
    public final int debuffsAfter;
    public final int sourceStateFlag;

    public BattleItemUseResult(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
        this.itemId = n;
        this.behavior = n2;
        this.hpBefore = n3;
        this.hpAfter = n4;
        this.ppBefore = n5;
        this.ppAfter = n6;
        this.debuffsBefore = n7;
        this.debuffsAfter = n8;
        this.sourceStateFlag = n9;
    }
}

