/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

import vqsv.inventory.SpecialRewardState;
import vqsv.world.V4EggCatalog;

public final class SpecialRewardEngine {
    private static final int MAX_STACK = 99;

    public Mutation grant(SpecialRewardState specialRewardState, int n) {
        MutationPath mutationPath;
        int n2 = specialRewardState.stackCount;
        boolean bl = specialRewardState.unlocked;
        if (this.isStackable(specialRewardState.id)) {
            specialRewardState.stackCount = Math.min(99, specialRewardState.stackCount + n);
            if (specialRewardState.id == 0) {
                specialRewardState.unlocked = true;
            }
            mutationPath = MutationPath.GRANT_STACK;
        } else {
            specialRewardState.unlocked = true;
            mutationPath = specialRewardState.id == 0 ? MutationPath.GRANT_ACTIVE : MutationPath.GRANT_UNLOCK;
        }
        return new Mutation(mutationPath, bl, specialRewardState.unlocked, n2, specialRewardState.stackCount);
    }

    public Mutation stackDirect(SpecialRewardState specialRewardState, int n) {
        int n2 = specialRewardState.stackCount;
        specialRewardState.stackCount = Math.min(99, Math.max(0, specialRewardState.stackCount + n));
        return new Mutation(MutationPath.DIRECT_STACK, specialRewardState.unlocked, specialRewardState.unlocked, n2, specialRewardState.stackCount);
    }

    public Mutation consume(SpecialRewardState specialRewardState, int n) {
        int n2 = specialRewardState.stackCount;
        specialRewardState.stackCount = Math.max(0, specialRewardState.stackCount - Math.max(0, n));
        return new Mutation(MutationPath.CONSUME, specialRewardState.unlocked, specialRewardState.unlocked, n2, specialRewardState.stackCount);
    }

    public boolean canConsume(SpecialRewardState specialRewardState) {
        return specialRewardState != null && specialRewardState.stackCount > 0;
    }

    public boolean visible(SpecialRewardState specialRewardState) {
        return specialRewardState != null && (specialRewardState.unlocked || specialRewardState.stackCount > 0);
    }

    public boolean unlocked(SpecialRewardState specialRewardState) {
        return specialRewardState != null && specialRewardState.unlocked;
    }

    public int displayCount(SpecialRewardState specialRewardState) {
        if (specialRewardState == null) {
            return 0;
        }
        return this.isStackable(specialRewardState.id) ? Math.max(0, specialRewardState.stackCount) : (specialRewardState.unlocked ? 1 : 0);
    }

    public boolean isStackable(int n) {
        return n == 0 || n == 7 || n == 8 || n == 9 || V4EggCatalog.isV4Egg(n);
    }

    public static enum MutationPath {
        GRANT_STACK("game.g.d -> game.g.c stack special item"),
        GRANT_ACTIVE("game.g.d -> game.g.e(id,-1) mark active special"),
        GRANT_UNLOCK("game.g.d -> game.g.i(id) unlock vector entry"),
        DIRECT_STACK("game.g.c(id,qty) stack q.O special row"),
        CONSUME("game.g.e special item consumed by pet");

        public final String sourcePath;

        private MutationPath(String string2) {
            this.sourcePath = string2;
        }
    }

    public static final class Mutation {
        public final MutationPath path;
        public final boolean unlockedBefore;
        public final boolean unlockedAfter;
        public final int stackBefore;
        public final int stackAfter;

        private Mutation(MutationPath mutationPath, boolean bl, boolean bl2, int n, int n2) {
            this.path = mutationPath;
            this.unlockedBefore = bl;
            this.unlockedAfter = bl2;
            this.stackBefore = n;
            this.stackAfter = n2;
        }
    }
}

