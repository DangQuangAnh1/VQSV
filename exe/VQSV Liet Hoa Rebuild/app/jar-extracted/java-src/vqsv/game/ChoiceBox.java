/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import vqsv.render.SpriteAnimator;
import vqsv.ui.text.UiFont;

final class ChoiceBox {
    static final int OPTION_FRAME_CELL = 155;
    static final int OPTION_MARKER_CELL = 31;
    static final int OPTION_X = 78;
    static final int OPTION_W = 88;
    static final int TEXT_X = 84;
    static final int TEXT_W = 74;
    static final int[] OPTION_Y = new int[]{131, 172};
    static final int[] TEXT_Y = new int[]{135, 176};
    static final int[] MARKER_Y = new int[]{138, 179};
    final SpriteAnimator ui = SpriteAnimator.load(257);
    final String[] options;
    int selected;
    int viewportStart;

    ChoiceBox(int n, String[] stringArray) {
        this.options = stringArray;
        this.selected = Math.max(0, Math.min(stringArray.length - 1, n));
        this.keepSelectedVisible();
    }

    static ChoiceBox optionUi(int n, String[] stringArray) {
        return new ChoiceBox(n, stringArray);
    }

    void move(int n) {
        if (this.options.length == 0) {
            this.selected = 0;
            return;
        }
        this.selected = Math.max(0, Math.min(this.options.length - 1, this.selected + n));
        this.keepSelectedVisible();
    }

    boolean click(int n, int n2) {
        int n3;
        for (int i = 0; i < OPTION_Y.length && (n3 = this.viewportStart + i) < this.options.length; ++i) {
            if (n < 78 || n > 166 || n2 < OPTION_Y[i] || n2 > OPTION_Y[i] + 34) continue;
            this.selected = n3;
            return true;
        }
        return false;
    }

    int selectedIndex() {
        return this.selected;
    }

    void render(Graphics2D graphics2D, UiFont uiFont) {
        int n;
        for (int i = 0; i < OPTION_Y.length && (n = this.viewportStart + i) < this.options.length; ++i) {
            this.drawCellTopLeft(graphics2D, 155, 78, OPTION_Y[i]);
            int n2 = uiFont.width(this.options[n]);
            uiFont.drawTaggedLine(graphics2D, this.options[n], 84 + (74 - n2) / 2, TEXT_Y[i], this.options[n].length(), 1862801);
            if (n != this.selected) continue;
            this.drawCellTopLeft(graphics2D, 31, 150, MARKER_Y[i]);
        }
    }

    private void keepSelectedVisible() {
        int n = OPTION_Y.length;
        int n2 = Math.max(0, this.options.length - n);
        if (this.selected < this.viewportStart) {
            this.viewportStart = this.selected;
        } else if (this.selected >= this.viewportStart + n) {
            this.viewportStart = this.selected - n + 1;
        }
        this.viewportStart = Math.max(0, Math.min(n2, this.viewportStart));
    }

    void drawCellTopLeft(Graphics2D graphics2D, int n, int n2, int n3) {
        int[] nArray = this.ui.cellBounds(n);
        if (nArray == null) {
            return;
        }
        this.ui.drawCell(graphics2D, n, n2 - nArray[0], n3 - nArray[1], 0);
    }
}

