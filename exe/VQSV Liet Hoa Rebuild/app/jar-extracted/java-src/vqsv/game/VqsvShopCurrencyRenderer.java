/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.Graphics2D;
import vqsv.render.SpriteAnimator;
import vqsv.ui.text.UiFont;

final class VqsvShopCurrencyRenderer {
    private static final int SOURCE_UI_SPRITE_ID = 257;
    private static final int ICON_GAP = 2;

    private VqsvShopCurrencyRenderer() {
    }

    static void draw(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4, int n5, int n6, Color color) {
        int n7;
        String string = String.valueOf(n);
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        int[] nArray = spriteAnimator.cellBounds(n7 = VqsvShopCurrencyRenderer.iconCell(n2));
        if (nArray == null) {
            uiFont.drawTaggedLine(graphics2D, string, n3, n4 + Math.max(0, (n6 - uiFont.height) / 2), string.length(), color.getRGB() & 0xFFFFFF);
            return;
        }
        int n8 = uiFont.width(string);
        int n9 = nArray[2];
        int n10 = nArray[3];
        int n11 = n8 + 2 + n9;
        int n12 = n3 + Math.max(0, (n5 - n11) / 2);
        int n13 = n4 + Math.max(0, (n6 - uiFont.height) / 2);
        uiFont.drawTaggedLine(graphics2D, string, n12, n13, string.length(), color.getRGB() & 0xFFFFFF);
        int n14 = n12 + n8 + 2;
        int n15 = n4 + Math.max(0, (n6 - n10) / 2);
        spriteAnimator.drawCell(graphics2D, n7, n14 - nArray[0], n15 - nArray[1], 0);
    }

    static int iconCell(int n) {
        if (n == 1) {
            return 83;
        }
        if (n == 2) {
            return 74;
        }
        return 84;
    }
}

