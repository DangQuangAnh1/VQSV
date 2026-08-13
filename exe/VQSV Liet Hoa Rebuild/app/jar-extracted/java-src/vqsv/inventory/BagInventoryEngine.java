/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

import java.util.Map;
import vqsv.inventory.BagItemState;

public final class BagInventoryEngine {
    private static final int MAX_COUNT = 99;

    public boolean canAdd(Map<Integer, BagItemState> map, int n, int n2) {
        return n2 > 0 && n2 <= this.remainingCapacity(map, n);
    }

    public int remainingCapacity(Map<Integer, BagItemState> map, int n) {
        BagItemState bagItemState = map.get(n);
        return Math.max(0, 99 - (bagItemState == null ? 0 : Math.max(0, bagItemState.count)));
    }

    public boolean canRemove(Map<Integer, BagItemState> map, int n, int n2) {
        BagItemState bagItemState = map.get(n);
        return bagItemState != null && bagItemState.count - n2 >= 0;
    }

    public Mutation add(Map<Integer, BagItemState> map, int n, int n2, int n3) {
        BagItemState bagItemState = map.get(n);
        if (bagItemState == null) {
            int n4 = Math.min(n2, 99);
            map.put(n, new BagItemState(n, n4, n3, false));
            return new Mutation(MutationType.ADDED, n, 0, n4, true);
        }
        int n5 = bagItemState.count;
        bagItemState.count = Math.min(bagItemState.count + n2, 99);
        return new Mutation(MutationType.UPDATED, n, n5, bagItemState.count, true);
    }

    public Mutation remove(Map<Integer, BagItemState> map, int n, int n2) {
        BagItemState bagItemState = map.get(n);
        if (bagItemState == null) {
            return new Mutation(MutationType.UNCHANGED, n, 0, 0, false);
        }
        int n3 = bagItemState.count;
        bagItemState.count -= n2;
        if (bagItemState.count <= 0 && !bagItemState.keepAtZero) {
            int n4 = bagItemState.count;
            map.remove(n);
            return new Mutation(MutationType.REMOVED, n, n3, n4, false);
        }
        return new Mutation(MutationType.UPDATED, n, n3, bagItemState.count, true);
    }

    public Mutation seed(Map<Integer, BagItemState> map, int n, int n2, int n3, boolean bl) {
        BagItemState bagItemState = map.put(n, new BagItemState(n, n2, n3, bl));
        return new Mutation(MutationType.SEEDED, n, bagItemState == null ? 0 : bagItemState.count, n2, true);
    }

    public int count(Map<Integer, BagItemState> map, int n) {
        BagItemState bagItemState = map.get(n);
        return bagItemState == null ? 0 : bagItemState.count;
    }

    public boolean listedCatchRow(BagItemState bagItemState) {
        return bagItemState != null && (bagItemState.count > 0 || bagItemState.count == 0 && !bagItemState.keepAtZero);
    }

    public static final class Mutation {
        public final MutationType type;
        public final int itemId;
        public final int before;
        public final int after;
        public final boolean retained;

        private Mutation(MutationType mutationType, int n, int n2, int n3, boolean bl) {
            this.type = mutationType;
            this.itemId = n;
            this.before = n2;
            this.after = n3;
            this.retained = bl;
        }
    }

    public static enum MutationType {
        ADDED,
        UPDATED,
        REMOVED,
        SEEDED,
        UNCHANGED;

    }
}

