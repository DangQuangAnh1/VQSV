/*
 * Decompiled with CFR 0.152.
 */
package vqsv.cutscene;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import vqsv.render.BitmapFont;

public final class TextCutsceneRenderer {
    private static final int MODE_0 = 0;
    private static final int DEFAULT_COLOR = 0xFFFFFF;
    private static final int FINISH_DELAY_MS = 2500;
    private static final String PROMPT = "Nh\u1ea5n n\u00fat 0 \u0111\u1ec3 ti\u1ebfp t\u1ee5c";
    private final BitmapFont font;
    private int mode;
    private char[] text;
    private int x;
    private int y;
    private int wrapWidth;
    private int lineCountOrPageHeight;
    private int layout;
    private int visibleEnd;
    private int typeCursor;
    private int lineWidth;
    private int blinkCounter;
    private boolean active;
    private boolean complete;
    private boolean waitForConfirm;
    private long finishDeadline;

    public TextCutsceneRenderer(BitmapFont bitmapFont) {
        this.font = bitmapFont;
    }

    public void setPosition(int n, int n2) {
        this.x = n;
        this.y = n2;
        this.wrapWidth = 240 - 2 * n;
    }

    public void setMode0(String string, int n) {
        this.mode = 0;
        this.text = string.toCharArray();
        this.layout = n;
        this.lineCountOrPageHeight = this.estimateLineCount();
        this.visibleEnd = 0;
        this.typeCursor = 0;
        this.lineWidth = 0;
        this.blinkCounter = 0;
        this.finishDeadline = 0L;
        this.active = true;
        this.complete = false;
        this.waitForConfirm = false;
    }

    public void setWaitForConfirm(boolean bl) {
        this.waitForConfirm = bl;
    }

    public void setBox(int n, int n2) {
        this.lineCountOrPageHeight = n2 / Math.max(1, this.font.height());
        this.wrapWidth = n;
    }

    public boolean active() {
        return this.active;
    }

    public boolean complete() {
        return this.complete;
    }

    public boolean canConfirm() {
        return this.active && this.waitForConfirm && this.complete;
    }

    public int visibleEnd() {
        return Math.min(this.visibleEnd, this.text == null ? 0 : this.text.length);
    }

    public int missingGlyphCount() {
        if (this.text == null) {
            return 0;
        }
        int n = 0;
        for (int i = 0; i < this.text.length; ++i) {
            if (this.isColorTagStart(i)) {
                i += 6;
                continue;
            }
            char c = this.text[i];
            if (c == ' ' || this.font.hasGlyph(c)) continue;
            ++n;
        }
        return n;
    }

    public void acknowledge() {
        if (!this.canConfirm()) {
            return;
        }
        this.clear();
    }

    public void clear() {
        this.text = null;
        this.active = false;
        this.complete = false;
        this.waitForConfirm = false;
        this.blinkCounter = 0;
    }

    public void tick(long l) {
        if (!this.active || this.mode != 0 || this.text == null) {
            return;
        }
        for (int i = 0; i < 2; ++i) {
            if (this.visibleEnd < this.text.length) {
                this.finishDeadline = 0L;
                this.advanceVisibleEnd();
                continue;
            }
            if (this.finishDeadline == 0L) {
                this.finishDeadline = l + 2500L;
                continue;
            }
            if (l <= this.finishDeadline) continue;
            if (!this.waitForConfirm) {
                this.clear();
                return;
            }
            this.complete = true;
            ++this.blinkCounter;
        }
    }

    public void render(Graphics2D graphics2D) {
        if (!this.active || this.mode != 0 || this.text == null) {
            return;
        }
        int n = this.layout == 1 ? this.y - (this.font.height() >> 1) : this.y;
        graphics2D.setColor(new Color(0xFFFFFF));
        this.drawMode0(graphics2D, this.x, n);
        if (this.waitForConfirm && this.complete && this.blinkCounter % 10 < 5) {
            this.drawPrompt(graphics2D);
        }
    }

    private void advanceVisibleEnd() {
        if (this.typeCursor == 0) {
            this.lineWidth = 0;
        }
        if (this.typeCursor < this.text.length && this.text[this.typeCursor] == '#') {
            this.visibleEnd += 7;
            return;
        }
        if (this.typeCursor < this.text.length) {
            int n = this.wrapWidth - 10;
            int n2 = n - this.font.wrapReserveWidth();
            char c = this.text[this.typeCursor];
            int n3 = this.lineWidth + this.font.glyphWidth(c);
            this.lineWidth = n3 > n || c == ' ' && n3 > n2 ? (c == ' ' ? 0 : this.font.glyphWidth(c)) : n3;
            ++this.typeCursor;
            ++this.visibleEnd;
        } else {
            this.visibleEnd = this.text.length;
        }
        if (this.visibleEnd > this.text.length) {
            this.visibleEnd = this.text.length;
        }
    }

    private void drawMode0(Graphics2D graphics2D, int n, int n2) {
        int n3 = n;
        int n4 = n2;
        int n5 = n + this.wrapWidth - 10;
        int n6 = n5 - this.font.wrapReserveWidth();
        int n7 = 0xFFFFFF;
        for (int i = 0; i < this.visibleEnd && i < this.text.length; ++i) {
            if (this.isColorTagStart(i)) {
                n7 = this.parseColorTag(i);
                graphics2D.setColor(new Color(n7));
                i += 6;
                continue;
            }
            char c = this.text[i];
            int n8 = this.font.glyphWidth(c);
            int n9 = n3 + n8;
            if (n9 > n5 || c == ' ' && n9 > n6) {
                n3 = n;
                n9 = n;
                if (c != ' ') {
                    n9 = n3 + n8;
                }
                n4 += this.font.height() + 1;
            }
            graphics2D.setColor(new Color(n7));
            this.font.drawChar(graphics2D, c, n3, n4);
            n3 = n9;
        }
    }

    private void drawPrompt(Graphics2D graphics2D) {
        Font font = graphics2D.getFont();
        graphics2D.setFont(new Font("SansSerif", 0, 12));
        graphics2D.setColor(Color.WHITE);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        int n = (240 - fontMetrics.stringWidth(PROMPT)) / 2;
        int n2 = 312;
        graphics2D.drawString(PROMPT, n, n2);
        graphics2D.setFont(font);
    }

    private int estimateLineCount() {
        if (this.text == null) {
            return 0;
        }
        int n = 0;
        int n2 = 0;
        int n3 = this.wrapWidth - 10;
        int n4 = n3 - this.font.wrapReserveWidth();
        for (int i = 0; i < this.text.length; ++i) {
            if (this.isColorTagStart(i)) {
                i += 6;
                continue;
            }
            char c = this.text[i];
            int n5 = this.font.glyphWidth(c);
            int n6 = n2 + n5;
            if (n6 > n3 || c == ' ' && n6 > n4) {
                ++n;
                n2 = c == ' ' ? 0 : n5;
                continue;
            }
            n2 = n6;
        }
        if (n2 > 0) {
            ++n;
        }
        return n;
    }

    private boolean isColorTagStart(int n) {
        return this.text != null && n + 6 < this.text.length && this.text[n] == '#';
    }

    private int parseColorTag(int n) {
        int n2 = 0;
        for (int i = 1; i <= 6; ++i) {
            n2 = n2 << 4 | TextCutsceneRenderer.hexValue(this.text[n + i]);
        }
        return n2;
    }

    private static int hexValue(char c) {
        if (c >= '0' && c <= '9') {
            return c - 48;
        }
        if (c >= 'a' && c <= 'f') {
            return c - 97 + 10;
        }
        if (c >= 'A' && c <= 'F') {
            return c - 65 + 10;
        }
        return 0;
    }
}

