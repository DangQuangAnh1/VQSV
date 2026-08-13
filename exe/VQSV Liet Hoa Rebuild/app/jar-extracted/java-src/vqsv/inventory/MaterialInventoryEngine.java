/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

import java.util.List;
import vqsv.inventory.MaterialStack;

public final class MaterialInventoryEngine {
    private static final int MAX_COUNT = 99;
    private static final int FIVE_UNIT_PACK_MATERIAL_ID = 17;

    public int storedQuantity(int n, int n2) {
        return n == 17 ? n2 * 5 : n2;
    }

    public int count(List<MaterialStack> list, int n) {
        if (n < 0) {
            return 0;
        }
        MaterialStack materialStack = MaterialInventoryEngine.first(list, n);
        return materialStack == null ? 0 : Math.max(0, materialStack.count);
    }

    public boolean canAdd(List<MaterialStack> list, int n, int n2) {
        if (n < 0 || n2 <= 0) {
            return false;
        }
        int n3 = this.storedQuantity(n, n2);
        int n4 = this.count(list, n);
        return n4 > 0 ? n4 < 99 : n3 <= 99;
    }

    public Mutation addStored(List<MaterialStack> list, int n, int n2) {
        if (n < 0 || n2 <= 0) {
            return Mutation.unchanged(n, this.count(list, n));
        }
        MaterialStack materialStack = MaterialInventoryEngine.first(list, n);
        if (materialStack != null) {
            int n3 = materialStack.count;
            materialStack.count = Math.min(99, Math.max(0, materialStack.count + n2));
            return new Mutation(MutationType.UPDATED, n, n3, materialStack.count);
        }
        int n4 = Math.min(99, n2);
        list.add(new MaterialStack(n, n4));
        return new Mutation(MutationType.ADDED, n, 0, n4);
    }

    public Mutation addRewardOverflow(List<MaterialStack> list, int n, int n2) {
        if (n < 0 || n2 <= 0) {
            return Mutation.unchanged(n, this.count(list, n));
        }
        MaterialStack materialStack = MaterialInventoryEngine.first(list, n);
        if (materialStack != null) {
            int n3 = Math.max(0, materialStack.count);
            long l = (long)n3 + (long)n2;
            materialStack.count = (int)Math.min(Integer.MAX_VALUE, l);
            return new Mutation(MutationType.UPDATED, n, n3, materialStack.count);
        }
        list.add(new MaterialStack(n, n2));
        return new Mutation(MutationType.ADDED, n, 0, n2);
    }

    public Mutation removeStored(List<MaterialStack> list, int n, int n2) {
        if (n < 0 || n2 <= 0) {
            return Mutation.unchanged(n, this.count(list, n));
        }
        MaterialStack materialStack = MaterialInventoryEngine.first(list, n);
        if (materialStack == null) {
            return Mutation.unchanged(n, 0);
        }
        int n3 = materialStack.count;
        materialStack.count = Math.max(0, materialStack.count - n2);
        return new Mutation(MutationType.UPDATED, n, n3, materialStack.count);
    }

    private static MaterialStack first(List<MaterialStack> list, int n) {
        for (MaterialStack materialStack : list) {
            if (materialStack.id != n) continue;
            return materialStack;
        }
        return null;
    }

    public static final class Mutation {
        public final MutationType type;
        public final int materialId;
        public final int before;
        public final int after;

        private Mutation(MutationType mutationType, int n, int n2, int n3) {
            this.type = mutationType;
            this.materialId = n;
            this.before = n2;
            this.after = n3;
        }

        private static Mutation unchanged(int n, int n2) {
            return new Mutation(MutationType.UNCHANGED, n, n2, n2);
        }
    }

    public static enum MutationType {
        ADDED,
        UPDATED,
        UNCHANGED;

    }
}

