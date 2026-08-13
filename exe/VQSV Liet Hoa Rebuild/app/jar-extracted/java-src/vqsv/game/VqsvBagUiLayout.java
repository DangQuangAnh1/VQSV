/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class VqsvBagUiLayout {
    static final int PANEL_X = 9;
    static final int PANEL_Y = 42;
    static final int PANEL_W = 222;
    static final int PANEL_H = 246;
    static final int HEADER_X = 12;
    static final int HEADER_Y = 45;
    static final int HEADER_W = 216;
    static final int HEADER_H = 25;
    static final int TAB_X = 15;
    static final int TAB_Y = 74;
    static final int TAB_W = 51;
    static final int TAB_H = 21;
    static final int TAB_GAP = 2;
    static final int TAB_COUNT = 4;
    static final int COLUMN_X = 16;
    static final int COLUMN_Y = 98;
    static final int COLUMN_W = 208;
    static final int COLUMN_H = 15;
    static final int LIST_X = 16;
    static final int LIST_Y = 115;
    static final int LIST_W = 204;
    static final int ROW_H = 20;
    static final int ROW_STRIDE = 22;
    static final int VISIBLE_ROWS = 5;
    static final int ICON_X_OFFSET = 7;
    static final int ICON_Y_OFFSET = 3;
    static final int ICON_SIZE = 14;
    static final int NAME_X_OFFSET = 27;
    static final int NAME_W = 115;
    static final int VALUE_X_OFFSET = 148;
    static final int VALUE_W = 49;
    static final int SCROLL_X = 222;
    static final int SCROLL_Y = 115;
    static final int SCROLL_W = 4;
    static final int SCROLL_H = 108;
    static final int DETAIL_X = 16;
    static final int DETAIL_Y = 226;
    static final int DETAIL_W = 208;
    static final int DETAIL_H = 35;
    static final int ACTION_X = 18;
    static final int ACTION_Y = 265;
    static final int ACTION_W = 78;
    static final int ACTION_H = 19;
    static final int BACK_X = 144;
    static final int BACK_Y = 265;
    static final int BACK_W = 78;
    static final int BACK_H = 19;

    private VqsvBagUiLayout() {
    }

    static int tabAt(int n, int n2) {
        if (n2 < 74 || n2 >= 95) {
            return -1;
        }
        for (int i = 0; i < 4; ++i) {
            int n3 = 15 + i * 53;
            if (n < n3 || n >= n3 + 51) continue;
            return i;
        }
        return -1;
    }

    static int rowIndexAt(int n, int n2, int n3, int n4) {
        if (n < 16 || n >= 220 || n2 < 115) {
            return -1;
        }
        int n5 = n2 - 115;
        int n6 = n5 / 22;
        if (n6 < 0 || n6 >= 5 || n5 % 22 >= 20) {
            return -1;
        }
        int n7 = n4 + n6;
        return n7 >= 0 && n7 < n3 ? n7 : -1;
    }

    static boolean actionHit(int n, int n2) {
        return VqsvBagUiLayout.hit(n, n2, 18, 265, 78, 19);
    }

    static boolean backHit(int n, int n2) {
        return VqsvBagUiLayout.hit(n, n2, 144, 265, 78, 19);
    }

    private static boolean hit(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + n5 && n2 >= n4 && n2 < n4 + n6;
    }
}

