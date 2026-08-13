/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class VqsvDoubleBattlePresentationState {
    public static final VqsvDoubleBattlePresentationState EMPTY = new VqsvDoubleBattlePresentationState(new SlotState[0]);
    public final SlotState[] slots;
    public final int actionActorSlot;
    public final int actionTargetSlot;
    public final int damageReceiverSlot;
    public final int effectSlot;
    public final int postEffectSlot;
    public final int deathSlot;
    public final int lEffectSlot;

    public VqsvDoubleBattlePresentationState(SlotState[] slotStateArray) {
        this(slotStateArray, -1, -1, -1, -1, -1);
    }

    public VqsvDoubleBattlePresentationState(SlotState[] slotStateArray, int n, int n2, int n3, int n4, int n5) {
        this(slotStateArray, n, n2, n2, n3, n4, n5, -1);
    }

    public VqsvDoubleBattlePresentationState(SlotState[] slotStateArray, int n, int n2, int n3, int n4, int n5, int n6) {
        this(slotStateArray, n, n2, n2, n3, n4, n5, n6);
    }

    public VqsvDoubleBattlePresentationState(SlotState[] slotStateArray, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        this.actionActorSlot = n;
        this.actionTargetSlot = n2;
        this.damageReceiverSlot = n3;
        this.effectSlot = n4;
        this.postEffectSlot = n5;
        this.deathSlot = n6;
        this.lEffectSlot = n7;
        if (slotStateArray == null || slotStateArray.length == 0) {
            this.slots = new SlotState[0];
            return;
        }
        this.slots = new SlotState[slotStateArray.length];
        for (int i = 0; i < slotStateArray.length; ++i) {
            this.slots[i] = slotStateArray[i] == null ? SlotState.EMPTY : slotStateArray[i];
        }
    }

    public boolean hasSlot(int n) {
        return n >= 0 && n < this.slots.length;
    }

    public SlotState slotAt(int n) {
        return this.hasSlot(n) ? this.slots[n] : SlotState.EMPTY;
    }

    public static final class SlotState {
        public static final SlotState EMPTY = new SlotState(0, 0, 0, 0, false, 0, -1);
        public final int actorX;
        public final int actorY;
        public final int markerX;
        public final int markerY;
        public final boolean visible;
        public final int spriteState;
        public final int spriteCursor;

        public SlotState(int n, int n2, int n3, int n4, boolean bl, int n5, int n6) {
            this.actorX = n;
            this.actorY = n2;
            this.markerX = n3;
            this.markerY = n4;
            this.visible = bl;
            this.spriteState = Math.max(0, n5);
            this.spriteCursor = n6;
        }
    }
}

