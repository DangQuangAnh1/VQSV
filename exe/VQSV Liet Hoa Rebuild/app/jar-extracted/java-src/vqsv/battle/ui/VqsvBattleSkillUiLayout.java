/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class VqsvBattleSkillUiLayout {
    public static final int PANEL_X = 8;
    public static final int PANEL_Y = 53;
    public static final int PANEL_W = 224;
    public static final int PANEL_H = 236;
    public static final int LIST_X = 14;
    public static final int LIST_Y = 88;
    public static final int LIST_W = 121;
    public static final int ROW_H = 23;
    public static final int VISIBLE_ROWS = 5;
    public static final int SCROLL_X = 137;
    public static final int SCROLL_Y = 90;
    public static final int SCROLL_W = 4;
    public static final int SCROLL_H = 111;
    public static final int DETAIL_X = 146;
    public static final int DETAIL_Y = 88;
    public static final int DETAIL_W = 80;
    public static final int DETAIL_H = 115;
    public static final int DESCRIPTION_X = 14;
    public static final int DESCRIPTION_Y = 208;
    public static final int DESCRIPTION_W = 212;
    public static final int DESCRIPTION_H = 50;
    public static final int ACTION_X = 14;
    public static final int ACTION_Y = 264;
    public static final int ACTION_W = 91;
    public static final int ACTION_H = 22;
    public static final int BACK_X = 135;
    public static final int BACK_Y = 264;
    public static final int BACK_W = 91;
    public static final int BACK_H = 22;

    private VqsvBattleSkillUiLayout() {
    }

    public static int skillIndexAt(int n, int n2, int n3, int n4) {
        if (!VqsvBattleSkillUiLayout.contains(n, n2, 14, 88, 121, 115)) {
            return -1;
        }
        int n5 = (n2 - 88) / 23;
        int n6 = Math.max(0, n4) + n5;
        return n6 >= 0 && n6 < n3 ? n6 : -1;
    }

    public static boolean actionHit(int n, int n2) {
        return VqsvBattleSkillUiLayout.contains(n, n2, 14, 264, 91, 22);
    }

    public static boolean backHit(int n, int n2) {
        return VqsvBattleSkillUiLayout.contains(n, n2, 135, 264, 91, 22);
    }

    private static boolean contains(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + n5 && n2 >= n4 && n2 < n4 + n6;
    }
}

