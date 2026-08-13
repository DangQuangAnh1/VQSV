/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class VqsvCatchBallUiLayout {
    static final int PANEL_X = 15;
    static final int PANEL_Y = 44;
    static final int PANEL_W = 210;
    static final int PANEL_H = 242;
    static final int TARGET_X = 23;
    static final int TARGET_Y = 77;
    static final int TARGET_W = 194;
    static final int TARGET_H = 18;
    static final int LIST_X = 23;
    static final int LIST_Y = 99;
    static final int LIST_W = 92;
    static final int ROW_H = 21;
    static final int ROW_STRIDE = 23;
    static final int VISIBLE_ROWS = 5;
    static final int DETAIL_X = 121;
    static final int DETAIL_Y = 99;
    static final int DETAIL_W = 96;
    static final int DETAIL_H = 113;
    static final int DESCRIPTION_X = 23;
    static final int DESCRIPTION_Y = 216;
    static final int DESCRIPTION_W = 194;
    static final int DESCRIPTION_H = 38;
    static final int SCROLL_X = 116;
    static final int SCROLL_Y = 99;
    static final int SCROLL_W = 3;
    static final int SCROLL_H = 113;
    static final int ACTION_X = 34;
    static final int ACTION_Y = 263;
    static final int ACTION_W = 72;
    static final int ACTION_H = 19;
    static final int BACK_X = 137;
    static final int BACK_Y = 263;
    static final int BACK_W = 69;
    static final int BACK_H = 19;

    private VqsvCatchBallUiLayout() {
    }

    static int ballIndexAt(int n, int n2, int n3, int n4) {
        if (n < 23 || n >= 115 || n2 < 99) {
            return -1;
        }
        int n5 = n2 - 99;
        int n6 = n5 / 23;
        if (n6 < 0 || n6 >= 5 || n5 % 23 >= 21) {
            return -1;
        }
        int n7 = n4 + n6;
        return n7 >= 0 && n7 < n3 ? n7 : -1;
    }

    static boolean actionHit(int n, int n2) {
        return VqsvCatchBallUiLayout.hit(n, n2, 34, 263, 72, 19);
    }

    static boolean backHit(int n, int n2) {
        return VqsvCatchBallUiLayout.hit(n, n2, 137, 263, 69, 19);
    }

    private static boolean hit(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + n5 && n2 >= n4 && n2 < n4 + n6;
    }
}

