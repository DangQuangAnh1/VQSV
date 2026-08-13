/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

public final class BattleBadgeProfile {
    public static final BattleBadgeProfile NONE = new BattleBadgeProfile(0, 0, 0, 0, 0, 0, 0, false);
    public final int maxHpPercent;
    public final int baseDefensePercent;
    public final int targetDefensePercent;
    public final int hitCheckSpeedBonus;
    public final int roundGrowthPercent;
    public final int roundGrowthCap;
    public final int damagePercent;
    public final boolean halveDebuffDuration;

    public BattleBadgeProfile(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean bl) {
        this.maxHpPercent = Math.max(0, n);
        this.baseDefensePercent = Math.max(0, n2);
        this.targetDefensePercent = Math.max(0, n3);
        this.hitCheckSpeedBonus = Math.max(0, n4);
        this.roundGrowthPercent = Math.max(0, n5);
        this.roundGrowthCap = Math.max(0, n6);
        this.damagePercent = Math.max(0, n7);
        this.halveDebuffDuration = bl;
    }
}

