/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai;

import java.util.Objects;
import vqsv.battle.ai.BattleAiTier;

public final class BattleAiProfile {
    public static final BattleAiProfile WILD = new BattleAiProfile(BattleAiTier.WILD, 54, 22, 0, false, 0, 0, 0, false);
    public static final BattleAiProfile TRAINER = new BattleAiProfile(BattleAiTier.TRAINER, 34, 30, 1, true, 26, 3, 22, false);
    public static final BattleAiProfile ELITE = new BattleAiProfile(BattleAiTier.ELITE, 18, 40, 1, true, 34, 2, 55, false);
    public static final BattleAiProfile BOSS = new BattleAiProfile(BattleAiTier.BOSS, 8, 48, 2, true, 42, 2, 85, true);
    public static final BattleAiProfile COMPANION = new BattleAiProfile(BattleAiTier.COMPANION, 20, 38, 0, false, 30, 3, 0, false);
    public final BattleAiTier tier;
    public final int randomness;
    public final int repetitionPenalty;
    public final int itemBudget;
    public final boolean tacticalSwitch;
    public final int healingThresholdPercent;
    public final int switchCooldownTurns;
    public final int switchChancePercent;
    public final boolean mayRevive;

    private BattleAiProfile(BattleAiTier battleAiTier, int n, int n2, int n3, boolean bl, int n4, int n5, int n6, boolean bl2) {
        this.tier = Objects.requireNonNull(battleAiTier, "tier");
        this.randomness = Math.max(0, n);
        this.repetitionPenalty = Math.max(0, n2);
        this.itemBudget = Math.max(0, n3);
        this.tacticalSwitch = bl;
        this.healingThresholdPercent = Math.max(0, Math.min(100, n4));
        this.switchCooldownTurns = Math.max(0, n5);
        this.switchChancePercent = Math.max(0, Math.min(100, n6));
        this.mayRevive = bl2;
    }

    public static BattleAiProfile forTier(BattleAiTier battleAiTier) {
        switch (Objects.requireNonNull(battleAiTier, "tier")) {
            case WILD: {
                return WILD;
            }
            case TRAINER: {
                return TRAINER;
            }
            case ELITE: {
                return ELITE;
            }
            case BOSS: {
                return BOSS;
            }
            case COMPANION: {
                return COMPANION;
            }
        }
        throw new IllegalArgumentException("Unsupported AI tier " + String.valueOf((Object)battleAiTier));
    }

    public static BattleAiProfile defaultFor(boolean bl) {
        return bl ? TRAINER : WILD;
    }
}

