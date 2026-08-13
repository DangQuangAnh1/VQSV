/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class VqsvBattleTargetRenderState {
    public static final VqsvBattleTargetRenderState EMPTY = new VqsvBattleTargetRenderState(new String[0], new int[0], 0, 0, false);
    public final String[] names;
    public final int[] slots;
    public final int selectedIndex;
    public final int count;
    public final boolean playerSide;

    public VqsvBattleTargetRenderState(String[] stringArray, int[] nArray, int n, int n2, boolean bl) {
        this.names = VqsvBattleTargetRenderState.copyNames(stringArray);
        this.slots = nArray == null ? new int[]{} : (int[])nArray.clone();
        this.selectedIndex = n;
        this.count = Math.max(0, n2);
        this.playerSide = bl;
    }

    public String selectedName() {
        return this.selectedIndex >= 0 && this.selectedIndex < this.names.length ? this.names[this.selectedIndex] : "";
    }

    public int selectedSlot() {
        return this.selectedIndex >= 0 && this.selectedIndex < this.slots.length ? this.slots[this.selectedIndex] : -1;
    }

    private static String[] copyNames(String[] stringArray) {
        if (stringArray == null) {
            return new String[0];
        }
        String[] stringArray2 = (String[])stringArray.clone();
        for (int i = 0; i < stringArray2.length; ++i) {
            if (stringArray2[i] != null) continue;
            stringArray2[i] = "";
        }
        return stringArray2;
    }
}

