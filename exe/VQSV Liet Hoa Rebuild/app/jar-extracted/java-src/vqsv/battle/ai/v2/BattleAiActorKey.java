/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.Objects;

public final class BattleAiActorKey
implements Comparable<BattleAiActorKey> {
    public final Side side;
    public final String stableKey;

    public BattleAiActorKey(Side side, String string) {
        this.side = Objects.requireNonNull(side, "side");
        String string2 = Objects.requireNonNull(string, "stableKey").trim();
        if (string2.isEmpty() || string2.indexOf(9) >= 0 || string2.indexOf(10) >= 0) {
            throw new IllegalArgumentException("Invalid battle AI actor key");
        }
        this.stableKey = string2;
    }

    public static BattleAiActorKey npcMember(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("NPC member slot must be positive");
        }
        return new BattleAiActorKey(Side.NPC, String.format("NPC-M%02d", n));
    }

    public static BattleAiActorKey playerMember(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("Player member slot must be positive");
        }
        return new BattleAiActorKey(Side.PLAYER, String.format("PLAYER-M%02d", n));
    }

    @Override
    public int compareTo(BattleAiActorKey battleAiActorKey) {
        int n = this.side.compareTo(battleAiActorKey.side);
        return n == 0 ? this.stableKey.compareTo(battleAiActorKey.stableKey) : n;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof BattleAiActorKey)) {
            return false;
        }
        BattleAiActorKey battleAiActorKey = (BattleAiActorKey)object;
        return this.side == battleAiActorKey.side && this.stableKey.equals(battleAiActorKey.stableKey);
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.side, this.stableKey});
    }

    public String toString() {
        return String.valueOf((Object)this.side) + ":" + this.stableKey;
    }

    public static enum Side {
        NPC,
        PLAYER;

    }
}

