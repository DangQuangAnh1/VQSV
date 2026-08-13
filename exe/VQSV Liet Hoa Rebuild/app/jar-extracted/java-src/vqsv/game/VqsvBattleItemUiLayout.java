/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class VqsvBattleItemUiLayout {
    static final int PANEL_X = 23;
    static final int PANEL_Y = 50;
    static final int PANEL_W = 194;
    static final int PANEL_H = 232;
    static final int LIST_X = 32;
    static final int LIST_Y = 88;
    static final int LIST_W = 176;
    static final int ROW_H = 21;
    static final int ROW_STRIDE = 23;
    static final int VISIBLE_ROWS = 5;
    static final int SCROLL_X = 211;
    static final int SCROLL_Y = 88;
    static final int SCROLL_W = 4;
    static final int SCROLL_H = 113;
    static final int DETAIL_X = 32;
    static final int DETAIL_Y = 208;
    static final int DETAIL_W = 176;
    static final int DETAIL_H = 37;
    static final int ACTION_X = 42;
    static final int ACTION_Y = 254;
    static final int ACTION_W = 66;
    static final int ACTION_H = 20;
    static final int BACK_X = 138;
    static final int BACK_Y = 254;
    static final int BACK_W = 60;
    static final int BACK_H = 20;

    private VqsvBattleItemUiLayout() {
    }

    static int itemIndexAt(int n, int n2, int n3, int n4) {
        if (n < 32 || n >= 208 || n2 < 88) {
            return -1;
        }
        int n5 = n2 - 88;
        int n6 = n5 / 23;
        if (n6 < 0 || n6 >= 5 || n5 % 23 >= 21) {
            return -1;
        }
        int n7 = n4 + n6;
        return n7 >= 0 && n7 < n3 ? n7 : -1;
    }

    static boolean actionHit(int n, int n2) {
        return VqsvBattleItemUiLayout.hit(n, n2, 42, 254, 66, 20);
    }

    static boolean backHit(int n, int n2) {
        return VqsvBattleItemUiLayout.hit(n, n2, 138, 254, 60, 20);
    }

    private static boolean hit(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + n5 && n2 >= n4 && n2 < n4 + n6;
    }
}

