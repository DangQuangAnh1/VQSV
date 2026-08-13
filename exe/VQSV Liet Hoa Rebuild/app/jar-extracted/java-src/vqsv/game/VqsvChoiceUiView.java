/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.ui.text.TextBox;

final class VqsvChoiceUiView {
    static final int ROW_ICON_SPRITE_ID = 258;
    static final int ROW_ICON_MODE = 2;
    static final VqsvChoiceUiView EMPTY = new VqsvChoiceUiView("", "", "", "Quay l\u1ea1i", new String[0], new String[0], new String[0], new int[0], new int[0], new String[0], 0, 0, -1, 5, true, true, false, false);
    final String title;
    final String subtitle;
    final String action;
    final String backAction;
    final String[] names;
    final String[] values;
    final String[] descriptions;
    final int[] ids;
    final int[] iconIds;
    final String[] iconResources;
    final int selectedIndex;
    final int scroll;
    final int sourceListMode;
    final int visibleRows;
    final boolean actionVisible;
    final boolean backVisible;
    final boolean altActionVisible;
    final boolean altBackVisible;

    private VqsvChoiceUiView(String string, String string2, String string3, String string4, String[] stringArray, String[] stringArray2, String[] stringArray3, int[] nArray, int[] nArray2, String[] stringArray4, int n, int n2, int n3, int n4, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        this.title = string == null ? "" : string;
        this.subtitle = string2 == null ? "" : string2;
        this.action = string3 == null ? "" : string3;
        this.backAction = string4 == null ? "" : string4;
        this.names = stringArray == null ? new String[]{} : (String[])stringArray.clone();
        this.values = stringArray2 == null ? new String[]{} : (String[])stringArray2.clone();
        this.descriptions = stringArray3 == null ? new String[]{} : (String[])stringArray3.clone();
        this.ids = nArray == null ? new int[]{} : (int[])nArray.clone();
        this.iconIds = nArray2 == null ? new int[]{} : (int[])nArray2.clone();
        this.iconResources = stringArray4 == null ? new String[]{} : (String[])stringArray4.clone();
        this.sourceListMode = n3;
        this.visibleRows = Math.max(1, n4);
        this.selectedIndex = VqsvChoiceUiView.clampIndex(n, this.names.length);
        this.scroll = VqsvChoiceUiView.clampViewportScroll(n2, this.names.length, this.visibleRows);
        this.actionVisible = bl;
        this.backVisible = bl2;
        this.altActionVisible = bl3;
        this.altBackVisible = bl4;
    }

    static VqsvChoiceUiView battle(String string, String string2, String string3, List<String> list, List<String> list2, List<String> list3, List<Integer> list4, List<Integer> list5, int n, int n2) {
        String[] stringArray = VqsvChoiceUiView.toStringArray(list);
        String[] stringArray2 = VqsvChoiceUiView.toStringArray(list2);
        String[] stringArray3 = VqsvChoiceUiView.toStringArray(list3);
        int[] nArray = VqsvChoiceUiView.toIntArray(list4, stringArray.length, -1);
        int[] nArray2 = VqsvChoiceUiView.toIntArray(list5, stringArray.length, -1);
        return new VqsvChoiceUiView(string, string2, string3, "Quay l\u1ea1i", stringArray, stringArray2, stringArray3, nArray, nArray2, new String[0], n, n2, VqsvChoiceUiView.sourceListMode(string, stringArray.length), 5, true, true, false, false);
    }

    static VqsvChoiceUiView battle(String string, String string2, String string3, List<String> list, List<String> list2, List<String> list3, List<Integer> list4, List<Integer> list5, List<String> list6, int n, int n2) {
        String[] stringArray = VqsvChoiceUiView.toStringArray(list);
        return new VqsvChoiceUiView(string, string2, string3, "Quay l\u1ea1i", stringArray, VqsvChoiceUiView.toStringArray(list2), VqsvChoiceUiView.toStringArray(list3), VqsvChoiceUiView.toIntArray(list4, stringArray.length, -1), VqsvChoiceUiView.toIntArray(list5, stringArray.length, -1), VqsvChoiceUiView.toStringArray(list6), n, n2, VqsvChoiceUiView.sourceListMode(string, stringArray.length), 5, true, true, false, false);
    }

    VqsvChoiceUiView withCursor(int n, int n2) {
        return new VqsvChoiceUiView(this.title, this.subtitle, this.action, this.backAction, this.names, this.values, this.descriptions, this.ids, this.iconIds, this.iconResources, n, n2, this.sourceListMode, this.visibleRows, this.actionVisible, this.backVisible, this.altActionVisible, this.altBackVisible);
    }

    VqsvChoiceUiView withAlternateSoftkeys(String string) {
        return new VqsvChoiceUiView(this.title, this.subtitle, string, this.backAction, this.names, this.values, this.descriptions, this.ids, this.iconIds, this.iconResources, this.selectedIndex, this.scroll, this.sourceListMode, this.visibleRows, false, false, true, true);
    }

    VqsvChoiceUiView withSourceCursor(int n, int n2) {
        int n3 = VqsvChoiceUiView.clampIndex(n, this.names.length);
        int n4 = this.sourceBeOffset(VqsvChoiceUiView.clampScroll(n2, n3, this.names.length, this.visibleRows), n3);
        return this.withCursor(n3, n4);
    }

    VqsvChoiceUiView withViewportScroll(int n, int n2) {
        int n3 = Math.max(0, Math.min(Math.max(0, this.names.length - this.visibleRows), n2));
        int n4 = VqsvChoiceUiView.clampIndexIntoVisible(VqsvChoiceUiView.clampIndex(n, this.names.length), n3, this.names.length, this.visibleRows);
        return this.withCursor(n4, n3);
    }

    VqsvChoiceUiView withVisibleRows(int n) {
        return new VqsvChoiceUiView(this.title, this.subtitle, this.action, this.backAction, this.names, this.values, this.descriptions, this.ids, this.iconIds, this.iconResources, this.selectedIndex, this.scroll, this.sourceListMode, n, this.actionVisible, this.backVisible, this.altActionVisible, this.altBackVisible);
    }

    VqsvChoiceUiView moveUpSource() {
        if (this.names.length <= 1) {
            return this.withCursor(0, 0);
        }
        int n = this.selectedIndex - 1;
        int n2 = this.scroll;
        if (n < 0) {
            n = this.names.length - 1;
            n2 = Math.max(0, this.names.length - this.visibleRows - (this.names.length - n - 1));
        } else if (n < n2) {
            n2 = n;
        }
        return this.withCursor(n, this.sourceBeOffset(n2, n));
    }

    VqsvChoiceUiView moveDownSource() {
        if (this.names.length <= 1) {
            return this.withCursor(0, 0);
        }
        int n = this.selectedIndex + 1;
        int n2 = this.scroll;
        if (n >= this.names.length) {
            n = 0;
            n2 = 0;
        } else if (n >= n2 + this.visibleRows && ++n2 + this.visibleRows >= this.names.length) {
            n2 = Math.max(0, this.names.length - this.visibleRows);
        }
        return this.withCursor(n, this.sourceBeOffset(n2, n));
    }

    int size() {
        return this.names.length;
    }

    int visibleStart() {
        return Math.max(0, Math.min(this.scroll, Math.max(0, this.names.length - this.visibleRows)));
    }

    int visibleCount() {
        return Math.min(this.visibleRows, Math.max(0, this.names.length - this.visibleStart()));
    }

    int scrollbarThumbY(int n, int n2) {
        int n3 = Math.max(0, this.names.length - this.visibleRows);
        if (n3 == 0) {
            return n;
        }
        int n4 = Math.max(1, Math.min(n2, 8));
        return n + (n2 - n4) * this.visibleStart() / n3;
    }

    String nameAt(int n) {
        return n >= 0 && n < this.names.length ? this.names[n] : "";
    }

    String valueAt(int n) {
        return n >= 0 && n < this.values.length ? this.values[n] : "";
    }

    int iconAt(int n) {
        return n >= 0 && n < this.iconIds.length ? this.iconIds[n] : -1;
    }

    int idAt(int n) {
        return n >= 0 && n < this.ids.length ? this.ids[n] : -1;
    }

    String selectedDescription() {
        if (this.descriptions.length == 0) {
            return "";
        }
        int n = VqsvChoiceUiView.clampIndex(this.selectedIndex, this.descriptions.length);
        String string = this.descriptions[n];
        return string == null ? "" : string;
    }

    boolean isCatchMenu() {
        return "Pokemon ball".equals(TextBox.decodeMojibake(this.title));
    }

    boolean widgetVisible(int n) {
        if (n == 5) {
            return this.actionVisible;
        }
        if (n == 6) {
            return this.backVisible;
        }
        if (n == 59) {
            return this.altActionVisible;
        }
        if (n == 60) {
            return this.altBackVisible;
        }
        if (n == 52 || n == 53) {
            return this.descriptionVisible();
        }
        int n2 = VqsvChoiceUiView.rowForWidget(n);
        return n2 < 0 || n2 < this.visibleCount();
    }

    String widgetText(int n, String string) {
        if (n == 5) {
            return this.action.isEmpty() ? string : this.action;
        }
        if (n == 6) {
            return this.backAction.isEmpty() ? string : this.backAction;
        }
        if (n == 8) {
            return this.title;
        }
        if (n == 9) {
            return this.subtitle;
        }
        if (n == 59) {
            return this.action.isEmpty() ? string : this.action;
        }
        if (n == 60) {
            return this.backAction.isEmpty() ? string : this.backAction;
        }
        int n2 = VqsvChoiceUiView.rowForNameWidget(n);
        if (n2 >= 0) {
            return this.nameAt(this.visibleStart() + n2);
        }
        int n3 = VqsvChoiceUiView.rowForValueWidget(n);
        if (n3 >= 0) {
            return this.valueAt(this.visibleStart() + n3);
        }
        return string;
    }

    boolean rowIconVisible(int n) {
        return n >= 0 && n < this.visibleCount() && this.iconAt(this.visibleStart() + n) >= 0;
    }

    int rowIconCell(int n) {
        return this.iconAt(this.visibleStart() + n);
    }

    String rowIconResource(int n) {
        int n2 = this.visibleStart() + n;
        return n2 >= 0 && n2 < this.iconResources.length && this.iconResources[n2] != null ? this.iconResources[n2] : "";
    }

    boolean descriptionVisible() {
        return this.isCatchMenu() || !this.selectedDescription().isEmpty();
    }

    private static String[] toStringArray(List<String> list) {
        return list == null ? new String[]{} : list.toArray(new String[0]);
    }

    private static int[] toIntArray(List<Integer> list, int n, int n2) {
        int[] nArray = new int[n];
        for (int i = 0; i < nArray.length; ++i) {
            nArray[i] = list != null && i < list.size() && list.get(i) != null ? list.get(i) : n2;
        }
        return nArray;
    }

    private static int clampIndex(int n, int n2) {
        if (n2 <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(n2 - 1, n));
    }

    private static int clampIndexIntoVisible(int n, int n2, int n3, int n4) {
        if (n3 <= 0) {
            return 0;
        }
        int n5 = VqsvChoiceUiView.clampIndex(n, n3);
        if (n5 < n2) {
            n5 = n2;
        } else if (n5 >= n2 + n4) {
            n5 = n2 + n4 - 1;
        }
        return VqsvChoiceUiView.clampIndex(n5, n3);
    }

    private int sourceBeOffset(int n, int n2) {
        int n3 = VqsvChoiceUiView.clampScroll(n, n2, this.names.length, this.visibleRows);
        if (this.sourceListMode == 1 && n3 > 0 && n2 - n3 < this.visibleRows - 1) {
            --n3;
        }
        return VqsvChoiceUiView.clampScroll(n3, n2, this.names.length, this.visibleRows);
    }

    private static int clampScroll(int n, int n2, int n3, int n4) {
        int n5 = Math.max(0, n3 - n4);
        int n6 = Math.max(0, Math.min(n5, n));
        if (n2 < n6) {
            n6 = n2;
        } else if (n2 >= n6 + n4) {
            n6 = n2 - (n4 - 1);
        }
        return Math.max(0, Math.min(n5, n6));
    }

    private static int clampViewportScroll(int n, int n2, int n3) {
        return Math.max(0, Math.min(Math.max(0, n2 - n3), n));
    }

    private static int sourceListMode(String string, int n) {
        if ("Pokemon ball".equals(TextBox.decodeMojibake(string))) {
            return -1;
        }
        return n > 5 ? 1 : -1;
    }

    private static int rowForWidget(int n) {
        int n2 = VqsvChoiceUiView.rowForNameWidget(n);
        if (n2 >= 0) {
            return n2;
        }
        int n3 = VqsvChoiceUiView.rowForValueWidget(n);
        if (n3 >= 0) {
            return n3;
        }
        if (n >= 54 && n <= 58) {
            return n - 54;
        }
        if (n == 11 || n == 16 || n == 21 || n == 26 || n == 31) {
            return (n - 11) / 5;
        }
        return -1;
    }

    private static int rowForNameWidget(int n) {
        if (n == 13 || n == 18 || n == 23 || n == 28 || n == 33) {
            return (n - 13) / 5;
        }
        return -1;
    }

    private static int rowForValueWidget(int n) {
        if (n == 14 || n == 19 || n == 24 || n == 29 || n == 34) {
            return (n - 14) / 5;
        }
        return -1;
    }
}

