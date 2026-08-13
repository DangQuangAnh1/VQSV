/*
 * Decompiled with CFR 0.152.
 */
package vqsv.ui.layout;

public final class UiScrollbarMath {
    private UiScrollbarMath() {
    }

    public static int maxScroll(int n, int n2) {
        return Math.max(0, n - Math.max(1, n2));
    }

    public static int thumbHeight(int n, int n2, int n3, int n4) {
        int n5 = Math.max(1, n);
        if (n2 <= Math.max(1, n3)) {
            return n5;
        }
        return Math.min(n5, Math.max(Math.max(1, n4), n5 * Math.max(1, n3) / Math.max(1, n2)));
    }

    public static int thumbY(int n, int n2, int n3, int n4, int n5, int n6) {
        int n7 = UiScrollbarMath.maxScroll(n4, n5);
        int n8 = Math.max(0, n2 - n3);
        if (n7 == 0 || n8 == 0) {
            return n;
        }
        return n + n8 * UiScrollbarMath.clamp(n6, 0, n7) / n7;
    }

    public static boolean trackContains(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + Math.max(1, n5) && n2 >= n4 && n2 < n4 + Math.max(1, n6);
    }

    public static boolean thumbContains(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n3 + Math.max(1, n4) && n2 >= n5 && n2 < n5 + Math.max(1, n6);
    }

    public static int pageScroll(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8 = UiScrollbarMath.maxScroll(n5, n6);
        int n9 = UiScrollbarMath.clamp(n2, 0, n8);
        int n10 = UiScrollbarMath.thumbHeight(n4, n5, n6, n7);
        int n11 = UiScrollbarMath.thumbY(n3, n4, n10, n5, n6, n9);
        if (n < n11) {
            return UiScrollbarMath.clamp(n9 - Math.max(1, n6), 0, n8);
        }
        if (n >= n11 + n10) {
            return UiScrollbarMath.clamp(n9 + Math.max(1, n6), 0, n8);
        }
        return n9;
    }

    public static int pageScrollWithThumbHeight(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8 = UiScrollbarMath.maxScroll(n6, n7);
        int n9 = UiScrollbarMath.clamp(n2, 0, n8);
        int n10 = UiScrollbarMath.thumbY(n3, n4, n5, n6, n7, n9);
        if (n < n10) {
            return UiScrollbarMath.clamp(n9 - Math.max(1, n7), 0, n8);
        }
        if (n >= n10 + n5) {
            return UiScrollbarMath.clamp(n9 + Math.max(1, n7), 0, n8);
        }
        return n9;
    }

    public static int dragScroll(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8 = UiScrollbarMath.maxScroll(n5, n6);
        int n9 = UiScrollbarMath.thumbHeight(n4, n5, n6, n7);
        int n10 = Math.max(0, n4 - n9);
        if (n8 == 0 || n10 == 0) {
            return 0;
        }
        int n11 = UiScrollbarMath.clamp(n - n2, n3, n3 + n10);
        int n12 = (n11 - n3) * n8;
        return UiScrollbarMath.clamp((n12 + n10 / 2) / n10, 0, n8);
    }

    public static int dragScrollWithThumbHeight(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8 = UiScrollbarMath.maxScroll(n6, n7);
        int n9 = Math.max(0, n4 - n5);
        if (n8 == 0 || n9 == 0) {
            return 0;
        }
        int n10 = UiScrollbarMath.clamp(n - n2, n3, n3 + n9);
        int n11 = (n10 - n3) * n8;
        return UiScrollbarMath.clamp((n11 + n9 / 2) / n9, 0, n8);
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }
}

