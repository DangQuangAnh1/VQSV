/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class VqsvPetStateUiLayout {
    static final int PANEL_X = 15;
    static final int PANEL_Y = 40;
    static final int PANEL_W = 208;
    static final int PANEL_H = 249;
    static final int HEADER_X = 15;
    static final int HEADER_Y = 40;
    static final int HEADER_W = 208;
    static final int HEADER_H = 33;
    static final int CONTENT_X = 25;
    static final int CONTENT_Y = 81;
    static final int CONTENT_W = 188;
    static final int CONTENT_H = 132;
    static final int ROSTER_X = 32;
    static final int ROSTER_Y = 228;
    static final int ROSTER_CARD_W = 52;
    static final int ROSTER_CARD_H = 15;
    static final int ROSTER_COLUMN_STRIDE = 60;
    static final int ROSTER_ROW_STRIDE = 18;
    static final int ROSTER_COLUMNS = 3;
    static final int ROSTER_ROWS = 2;
    static final int VISIBLE_PETS = 6;
    static final int PREVIOUS_X = 202;
    static final int PREVIOUS_Y = 223;
    static final int ARROW_W = 14;
    static final int ARROW_H = 14;
    static final int NEXT_X = 202;
    static final int NEXT_Y = 242;
    static final int ACTION_X = 42;
    static final int ACTION_Y = 263;
    static final int ACTION_W = 64;
    static final int ACTION_H = 22;
    static final int BACK_X = 144;
    static final int BACK_Y = 263;
    static final int BACK_W = 56;
    static final int BACK_H = 22;
    static final int HEADER_BACK_X = 30;
    static final int HEADER_BACK_Y = 53;
    static final int HEADER_BACK_W = 24;
    static final int HEADER_BACK_H = 25;

    private VqsvPetStateUiLayout() {
    }

    static int petIndexAt(int n, int n2, int n3, int n4) {
        if (n < 32 || n2 < 228) {
            return -1;
        }
        int n5 = n - 32;
        int n6 = n2 - 228;
        int n7 = n5 / 60;
        int n8 = n6 / 18;
        if (n7 < 0 || n7 >= 3 || n8 < 0 || n8 >= 2 || n5 % 60 >= 52 || n6 % 18 >= 15) {
            return -1;
        }
        int n9 = Math.max(0, n4) + n8 * 3 + n7;
        return n9 < n3 ? n9 : -1;
    }

    static boolean previousHit(int n, int n2) {
        return VqsvPetStateUiLayout.contains(n, n2, 202, 223, 14, 14);
    }

    static boolean nextHit(int n, int n2) {
        return VqsvPetStateUiLayout.contains(n, n2, 202, 242, 14, 14);
    }

    static boolean actionHit(int n, int n2) {
        return VqsvPetStateUiLayout.contains(n, n2, 42, 263, 64, 22);
    }

    static boolean backHit(int n, int n2) {
        return VqsvPetStateUiLayout.contains(n, n2, 144, 263, 56, 22);
    }

    static boolean headerBackHit(int n, int n2) {
        return VqsvPetStateUiLayout.contains(n, n2, 30, 53, 24, 25);
    }

    private static boolean contains(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + n5 && n2 >= n4 && n2 < n4 + n6;
    }
}

