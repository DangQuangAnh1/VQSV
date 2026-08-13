/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import vqsv.render.SpriteAnimator;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.UiFont;

final class WorldUi {
    static final int BUTTON_NONE = 0;
    static final int BUTTON_SYSTEM = 1;
    static final int BUTTON_MENU = 2;
    static final int BUTTON_SPEED_X2 = 3;
    static final int BUTTON_TASK = 4;
    static final int BUTTON_RIDE = 5;
    static final int BUTTON_MAP = 6;
    static final int BUTTON_SHORTCUT_TOGGLE = 7;
    static final int SHORTCUT_TOGGLE_X = 6;
    static final int SHORTCUT_TOGGLE_Y = 276;
    static final int SHORTCUT_TOGGLE_W = 28;
    static final int SHORTCUT_TOGGLE_H = 23;
    private static final int TASK_SHORTCUT_WIDGET = 2;
    private static final int MAP_SHORTCUT_WIDGET = 3;
    private static final int RIDE_SHORTCUT_WIDGET = 4;
    private static final int TASK_SHORTCUT_ANIMATION = 6;
    private static final int MAP_SHORTCUT_ANIMATION = 7;
    private static final int RIDE_SHORTCUT_ANIMATION = 8;
    private static final int SHORTCUT_STABLE_FRAME_TICKS = 4;
    private static final int ROOM_TITLE_BANNER_WIDGET = 1;
    private static final int ROOM_TITLE_TEXT_WIDGET = 6;
    private static final int ROOM_TITLE_ANIMATION = 3;
    private static final int ROOM_TITLE_TEXT_FRAME = 4;
    private static final int ROOM_TITLE_CLEAR_FRAME = 5;
    private static final int ROOM_TITLE_TEXT_H = 13;
    final SpriteAnimator ui = SpriteAnimator.load(257);
    private final SpriteAnimator roomTitleBanner = SpriteAnimator.load(257);
    private final SpriteAnimator taskShortcut = SpriteAnimator.load(257);
    private final SpriteAnimator mapShortcut = SpriteAnimator.load(257);
    private final SpriteAnimator rideShortcut = SpriteAnimator.load(257);
    private boolean shortcutMenuExpanded;
    boolean visible;
    String roomTitle = "";
    int roomTitleScroll;
    int roomTitleTextWidth;
    boolean roomTitleAnimationActive;
    boolean roomTitleTextVisible;

    WorldUi() {
        this.taskShortcut.setState(6);
        this.mapShortcut.setState(7);
        this.rideShortcut.setState(8);
    }

    void render(Graphics2D graphics2D, UiFont uiFont, boolean bl, boolean bl2) {
        if (!this.visible || !bl) {
            return;
        }
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("world.ui");
        this.renderRoomTitle(graphics2D, uiFont, vqsvUiLayout);
        this.drawShortcutToggle(graphics2D);
        if (this.shortcutMenuExpanded) {
            WorldUi.drawWidgetAnimation(graphics2D, vqsvUiLayout, 2, this.taskShortcut, 42, 277);
            WorldUi.drawWidgetAnimation(graphics2D, vqsvUiLayout, 3, this.mapShortcut, 95, 278);
            WorldUi.drawWidgetAnimation(graphics2D, vqsvUiLayout, 4, this.rideShortcut, 143, 277);
        }
        this.drawWidgetCell(graphics2D, vqsvUiLayout, 7, 167, 1, 303);
        this.drawWidgetCell(graphics2D, vqsvUiLayout, 5, 68, 222, 303);
        WorldUi.drawSpeedCheckbox(graphics2D, uiFont, bl2);
    }

    void showRoomTitle(String string) {
        this.roomTitle = string == null ? "" : string.trim();
        this.roomTitleTextWidth = new UiFont().taggedWidth(this.roomTitle);
        this.roomTitleScroll = -VqsvUiLayout.load("world.ui").w(6, 72) / 2;
        this.roomTitleTextVisible = false;
        boolean bl = this.roomTitleAnimationActive = !this.roomTitle.isEmpty();
        if (this.roomTitleAnimationActive) {
            this.roomTitleBanner.setState(3);
        }
    }

    void clearRoomTitle() {
        this.roomTitle = "";
        this.roomTitleScroll = 0;
        this.roomTitleTextWidth = 0;
        this.roomTitleAnimationActive = false;
        this.roomTitleTextVisible = false;
    }

    void tick() {
        if (!this.roomTitleAnimationActive) {
            return;
        }
        if (this.roomTitleBanner.cursor() == 4) {
            this.roomTitleTextVisible = true;
        } else if (this.roomTitleTextVisible && this.roomTitleBanner.cursor() >= 5) {
            this.clearRoomTitle();
            return;
        }
        if (this.roomTitleTextVisible) {
            this.advanceRoomTitleScroll(VqsvUiLayout.load("world.ui").w(6, 72));
        }
        this.roomTitleBanner.tick();
    }

    private void renderRoomTitle(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout) {
        if (!this.roomTitleAnimationActive) {
            return;
        }
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(1);
        if (uiWidget != null) {
            this.roomTitleBanner.drawAligned(graphics2D, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), Math.max(1, uiWidget.h), uiWidget.c, 0);
        }
        if (this.roomTitleTextVisible && !this.roomTitle.isEmpty()) {
            this.renderRoomTitleText(graphics2D, uiFont, vqsvUiLayout);
        }
    }

    private void renderRoomTitleText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(6);
        if (uiWidget == null) {
            return;
        }
        int n = vqsvUiLayout.w(6, 72);
        int n2 = vqsvUiLayout.h(6, 13);
        int n3 = uiWidget.lColor & 0xFFFFFF;
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y, n, n2);
        int n4 = this.roomTitleTextWidth > n ? uiWidget.x - this.roomTitleScroll : uiWidget.x + Math.max(0, (n - this.roomTitleTextWidth) / 2);
        int n5 = uiWidget.y + Math.max(0, (n2 - uiFont.height) / 2);
        uiFont.drawTaggedLine(graphics2D, this.roomTitle, n4, n5, this.roomTitle.length(), n3);
        graphics2D.setClip(shape);
    }

    private void advanceRoomTitleScroll(int n) {
        if (this.roomTitleTextWidth <= n) {
            this.roomTitleScroll = 0;
            return;
        }
        this.roomTitleScroll += 2;
        if (this.roomTitleScroll >= this.roomTitleTextWidth) {
            this.roomTitleScroll = -n;
        }
    }

    void drawCellTopLeft(Graphics2D graphics2D, int n, int n2, int n3) {
        int[] nArray = this.ui.cellBounds(n);
        if (nArray == null) {
            return;
        }
        this.ui.drawCell(graphics2D, n, n2 - nArray[0], n3 - nArray[1], 0);
    }

    private void drawWidgetCell(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3, int n4) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n5 = uiWidget != null && uiWidget.altId >= 0 ? uiWidget.altId : n2;
        int n6 = uiWidget == null ? n3 : uiWidget.x;
        int n7 = uiWidget == null ? n4 : uiWidget.y;
        this.drawCellTopLeft(graphics2D, n5, n6, n7);
    }

    private static void drawWidgetAnimation(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, SpriteAnimator spriteAnimator, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n4 = uiWidget == null ? n2 : uiWidget.x;
        int n5 = uiWidget == null ? n3 : uiWidget.y;
        spriteAnimator.draw(graphics2D, n4, n5, 0);
    }

    int buttonAt(int n, int n2) {
        if (!this.visible) {
            return 0;
        }
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("world.ui");
        if (WorldUi.shortcutToggleHit(n, n2)) {
            return 7;
        }
        if (WorldUi.speedCheckboxHit(n, n2)) {
            return 3;
        }
        if (this.shortcutMenuExpanded) {
            if (WorldUi.widgetHit(vqsvUiLayout, 2, n, n2, 42, 277, 44, 43)) {
                return 4;
            }
            if (WorldUi.widgetHit(vqsvUiLayout, 3, n, n2, 95, 278, 40, 42)) {
                return 6;
            }
            if (WorldUi.widgetHit(vqsvUiLayout, 4, n, n2, 143, 277, 45, 43)) {
                return 5;
            }
        }
        if (WorldUi.widgetHit(vqsvUiLayout, 7, n, n2, 1, 303, 18, 17)) {
            return 1;
        }
        if (WorldUi.widgetHit(vqsvUiLayout, 5, n, n2, 222, 303, 16, 17) || WorldUi.rightSoftkeyHit(n, n2)) {
            return 2;
        }
        return 0;
    }

    void toggleShortcutMenu() {
        boolean bl = this.shortcutMenuExpanded = !this.shortcutMenuExpanded;
        if (this.shortcutMenuExpanded) {
            WorldUi.prepareStableShortcutFrame(this.taskShortcut, 6);
            WorldUi.prepareStableShortcutFrame(this.mapShortcut, 7);
            WorldUi.prepareStableShortcutFrame(this.rideShortcut, 8);
        }
    }

    private static void prepareStableShortcutFrame(SpriteAnimator spriteAnimator, int n) {
        spriteAnimator.setState(n);
        for (int i = 0; i < 4; ++i) {
            spriteAnimator.tick();
        }
    }

    boolean shortcutMenuExpanded() {
        return this.shortcutMenuExpanded;
    }

    private void drawShortcutToggle(Graphics2D graphics2D) {
        int[] nArray;
        graphics2D.setColor(new Color(736592));
        graphics2D.fillRoundRect(6, 276, 28, 23, 8, 8);
        graphics2D.setColor(new Color(16309333));
        graphics2D.drawRoundRect(6, 276, 28, 23, 8, 8);
        int n = 20;
        int n2 = 287;
        int[] nArray2 = new int[]{n - 7, n, n + 7};
        if (this.shortcutMenuExpanded) {
            int[] nArray3 = new int[3];
            nArray3[0] = n2 - 4;
            nArray3[1] = n2 + 4;
            nArray = nArray3;
            nArray3[2] = n2 - 4;
        } else {
            int[] nArray4 = new int[3];
            nArray4[0] = n2 + 4;
            nArray4[1] = n2 - 4;
            nArray = nArray4;
            nArray4[2] = n2 + 4;
        }
        int[] nArray5 = nArray;
        graphics2D.fillPolygon(nArray2, nArray5, 3);
    }

    private static boolean shortcutToggleHit(int n, int n2) {
        return n >= 6 && n <= 34 && n2 >= 276 && n2 <= 299;
    }

    private static void drawSpeedCheckbox(Graphics2D graphics2D, UiFont uiFont, boolean bl) {
        int n = 198;
        int n2 = 7;
        graphics2D.setColor(new Color(736592));
        graphics2D.fillRect(n - 1, n2 - 1, 12, 12);
        graphics2D.setColor(new Color(bl ? 16773482 : 0xFFFFFF));
        graphics2D.drawRect(n, n2, 9, 9);
        if (bl) {
            graphics2D.drawLine(n + 2, n2 + 5, n + 4, n2 + 7);
            graphics2D.drawLine(n + 4, n2 + 7, n + 8, n2 + 2);
        }
        String string = "x2";
        uiFont.drawTaggedLine(graphics2D, string, n + 14, n2 + 1, string.length(), bl ? 16773482 : 0xFFFFFF);
    }

    private static boolean speedCheckboxHit(int n, int n2) {
        return n >= 194 && n <= 236 && n2 >= 2 && n2 <= 23;
    }

    private static boolean rightSoftkeyHit(int n, int n2) {
        return n >= 188 && n2 >= 288;
    }

    private static boolean widgetHit(VqsvUiLayout vqsvUiLayout, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n8 = uiWidget == null ? n4 : uiWidget.x;
        int n9 = uiWidget == null ? n5 : uiWidget.y;
        int n10 = uiWidget == null ? n6 : Math.max(n6, uiWidget.w);
        int n11 = uiWidget == null ? n7 : Math.max(n7, uiWidget.h);
        return n2 >= n8 && n2 <= n8 + n10 && n3 >= n9 && n3 <= n9 + n11;
    }
}

