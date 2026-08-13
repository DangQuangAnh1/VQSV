/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class VqsvShopUiLayout {
    static final int PANEL_X = 12;
    static final int PANEL_Y = 42;
    static final int PANEL_W = 216;
    static final int PANEL_H = 246;
    static final int HEADER_X = 15;
    static final int HEADER_Y = 45;
    static final int HEADER_W = 210;
    static final int HEADER_H = 27;
    static final int WALLET_X = 20;
    static final int WALLET_Y = 76;
    static final int WALLET_W = 200;
    static final int WALLET_H = 19;
    static final int LIST_X = 20;
    static final int LIST_Y = 99;
    static final int LIST_W = 196;
    static final int ROW_H = 19;
    static final int ROW_STRIDE = 21;
    static final int VISIBLE_ROWS = 5;
    static final int SCROLL_X = 218;
    static final int SCROLL_Y = 99;
    static final int SCROLL_W = 4;
    static final int SCROLL_H = 103;
    static final int DETAIL_X = 20;
    static final int DETAIL_Y = 205;
    static final int DETAIL_W = 200;
    static final int DETAIL_H = 46;
    static final int ACTION_X = 25;
    static final int ACTION_Y = 264;
    static final int ACTION_W = 76;
    static final int ACTION_H = 19;
    static final int BACK_X = 140;
    static final int BACK_Y = 264;
    static final int BACK_W = 75;
    static final int BACK_H = 19;
    static final int SERVICE_X = 20;
    static final int SERVICE_Y = 79;
    static final int SERVICE_W = 200;
    static final int SERVICE_H = 27;
    static final int SERVICE_STRIDE = 29;
    static final int SERVICE_COUNT = 4;
    static final int SERVICE_DETAIL_X = 20;
    static final int SERVICE_DETAIL_Y = 226;
    static final int SERVICE_DETAIL_W = 200;
    static final int SERVICE_DETAIL_H = 31;
    static final int CONFIRM_X = 31;
    static final int CONFIRM_Y = 92;
    static final int CONFIRM_W = 178;
    static final int CONFIRM_H = 139;
    static final int QUANTITY_LEFT_X = 46;
    static final int QUANTITY_LEFT_Y = 136;
    static final int QUANTITY_LEFT_W = 38;
    static final int QUANTITY_LEFT_H = 31;
    static final int QUANTITY_RIGHT_X = 156;
    static final int QUANTITY_RIGHT_Y = 136;
    static final int QUANTITY_RIGHT_W = 38;
    static final int QUANTITY_RIGHT_H = 31;
    static final int CONFIRM_YES_X = 45;
    static final int CONFIRM_YES_Y = 200;
    static final int CONFIRM_YES_W = 64;
    static final int CONFIRM_YES_H = 20;
    static final int CONFIRM_NO_X = 132;
    static final int CONFIRM_NO_Y = 200;
    static final int CONFIRM_NO_W = 64;
    static final int CONFIRM_NO_H = 20;

    private VqsvShopUiLayout() {
    }

    static int itemIndexAt(int n, int n2, int n3, int n4) {
        if (n < 20 || n >= 216 || n2 < 99) {
            return -1;
        }
        int n5 = n2 - 99;
        int n6 = n5 / 21;
        if (n6 < 0 || n6 >= 5 || n5 % 21 >= 19) {
            return -1;
        }
        int n7 = n4 + n6;
        return n7 >= 0 && n7 < n3 ? n7 : -1;
    }

    static int serviceIndexAt(int n, int n2) {
        if (n < 20 || n >= 220 || n2 < 79) {
            return -1;
        }
        int n3 = n2 - 79;
        int n4 = n3 / 29;
        return n4 >= 0 && n4 < 4 && n3 % 29 < 27 ? n4 : -1;
    }

    static boolean actionHit(int n, int n2) {
        return VqsvShopUiLayout.hit(n, n2, 25, 264, 76, 19);
    }

    static boolean backHit(int n, int n2) {
        return VqsvShopUiLayout.hit(n, n2, 140, 264, 75, 19);
    }

    static boolean quantityLeftHit(int n, int n2) {
        return VqsvShopUiLayout.hit(n, n2, 46, 136, 38, 31);
    }

    static boolean quantityRightHit(int n, int n2) {
        return VqsvShopUiLayout.hit(n, n2, 156, 136, 38, 31);
    }

    static boolean confirmYesHit(int n, int n2) {
        return VqsvShopUiLayout.hit(n, n2, 45, 200, 64, 20);
    }

    static boolean confirmNoHit(int n, int n2) {
        return VqsvShopUiLayout.hit(n, n2, 132, 200, 64, 20);
    }

    private static boolean hit(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + n5 && n2 >= n4 && n2 < n4 + n6;
    }
}

