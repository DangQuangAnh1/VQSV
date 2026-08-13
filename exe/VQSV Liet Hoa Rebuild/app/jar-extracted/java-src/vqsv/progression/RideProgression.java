/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

public final class RideProgression {
    public final int[] blocked = new int[4];
    public int activeIndex = -1;
    public int playerMoveSpeed = 4;

    public SelectionOutcome selectionOutcome(int n, boolean bl) {
        if (!bl) {
            return SelectionOutcome.LOCKED;
        }
        if (n < 0 || n >= this.blocked.length || this.blocked[n] == 1) {
            return SelectionOutcome.BLOCKED;
        }
        return SelectionOutcome.READY;
    }

    public void select(int n) {
        this.activeIndex = n;
        this.playerMoveSpeed = RideProgression.speedFor(n);
    }

    public void dismount() {
        this.activeIndex = -1;
        this.playerMoveSpeed = RideProgression.speedFor(-1);
    }

    public void applyRoomRestrictions(int[] nArray) {
        for (int i = 0; i < this.blocked.length; ++i) {
            this.blocked[i] = nArray != null && i < nArray.length && nArray[i] == 1 ? 1 : 0;
        }
    }

    public boolean roomAllows(int n) {
        return n >= 0 && n < this.blocked.length && this.blocked[n] != 1;
    }

    public boolean suppressesEncounters() {
        return this.activeIndex == 1 || this.activeIndex == 3;
    }

    public void restoreBlocked(int[] nArray) {
        if (nArray != null) {
            System.arraycopy(nArray, 0, this.blocked, 0, Math.min(nArray.length, this.blocked.length));
        }
    }

    public static int speedFor(int n) {
        return n == 0 || n == 1 ? 8 : 4;
    }

    public static enum SelectionOutcome {
        LOCKED,
        BLOCKED,
        READY;

    }
}

