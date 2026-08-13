/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

public final class BagItemState {
    public final int id;
    public int count;
    public final int bagChannel;
    public final boolean keepAtZero;

    public BagItemState(int n, int n2, int n3, boolean bl) {
        this.id = n;
        this.count = n2;
        this.bagChannel = n3;
        this.keepAtZero = bl;
    }
}

