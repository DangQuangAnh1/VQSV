/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class VqsvBattleSkillRenderState {
    public static final VqsvBattleSkillRenderState EMPTY = new VqsvBattleSkillRenderState(new String[0], new String[0], new int[0], 0, 0, "", 5);
    public final String[] names;
    public final String[] ppLabels;
    public final int[] ids;
    public final int selectedIndex;
    public final int scroll;
    public final String description;
    public final int visibleRows;

    public VqsvBattleSkillRenderState(String[] stringArray, String[] stringArray2, int[] nArray, int n, int n2, String string, int n3) {
        this.names = VqsvBattleSkillRenderState.copyStrings(stringArray);
        this.ppLabels = VqsvBattleSkillRenderState.copyStrings(stringArray2);
        this.ids = nArray == null ? new int[]{} : (int[])nArray.clone();
        this.selectedIndex = n;
        this.scroll = Math.max(0, n2);
        this.description = string == null ? "" : string;
        this.visibleRows = Math.max(1, n3);
    }

    public String nameAt(int n) {
        return n >= 0 && n < this.names.length ? this.names[n] : "";
    }

    public String ppAt(int n) {
        return n >= 0 && n < this.ppLabels.length ? this.ppLabels[n] : "";
    }

    private static String[] copyStrings(String[] stringArray) {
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

