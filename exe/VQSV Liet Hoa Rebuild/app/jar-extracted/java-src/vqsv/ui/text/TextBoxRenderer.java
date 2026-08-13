/*
 * Decompiled with CFR 0.152.
 */
package vqsv.ui.text;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import vqsv.render.SpriteAnimator;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.TextBox;
import vqsv.ui.text.UiFont;

public final class TextBoxRenderer {
    private final TextBox state;
    private final int x;
    private final int y;
    private final int w;
    private final int h;
    private final boolean fullBackdrop;
    private final boolean boxBackdrop;
    private final boolean dialogBackdrop;
    private final int sourceUiKind;
    private final String sourcePrompt;
    private final SpriteAnimator sourceUiAnim;
    private final String speaker;
    private final int dialogMode;
    private final SpriteAnimator dialogUiAnim;
    private final SpriteAnimator dialogPortraitAnim;
    private final int sourceTextOffset;
    private final int visibleChars;
    private final boolean readyForKey;
    private final int doneTicks;

    private TextBoxRenderer(TextBox textBox) {
        this.state = textBox;
        this.x = textBox.x;
        this.y = textBox.y;
        this.w = textBox.w;
        this.h = textBox.h;
        this.fullBackdrop = textBox.fullBackdrop;
        this.boxBackdrop = textBox.boxBackdrop;
        this.dialogBackdrop = textBox.dialogBackdrop;
        this.sourceUiKind = textBox.sourceUiKind;
        this.sourcePrompt = textBox.sourcePrompt;
        this.sourceUiAnim = textBox.sourceUiAnim;
        this.speaker = textBox.speaker;
        this.dialogMode = textBox.dialogMode;
        this.dialogUiAnim = textBox.dialogUiAnim;
        this.dialogPortraitAnim = textBox.dialogPortraitAnim;
        this.sourceTextOffset = textBox.sourceTextOffset;
        this.visibleChars = textBox.visibleChars;
        this.readyForKey = textBox.readyForKey;
        this.doneTicks = textBox.doneTicks;
    }

    public static void render(TextBox textBox, Graphics2D graphics2D, UiFont uiFont) {
        new TextBoxRenderer(textBox).render(graphics2D, uiFont);
    }

    private void render(Graphics2D graphics2D, UiFont uiFont) {
        if (this.fullBackdrop) {
            graphics2D.setColor(Color.BLACK);
            graphics2D.fillRect(0, 0, 240, 320);
        } else if (this.boxBackdrop) {
            graphics2D.setColor(Color.BLACK);
            graphics2D.fillRect(this.x - 4, this.y - 4, this.w + 8, this.h + 8);
            graphics2D.setColor(Color.WHITE);
            graphics2D.drawRect(this.x - 4, this.y - 4, this.w + 7, this.h + 7);
        } else if (this.dialogBackdrop) {
            this.renderDialogFrame(graphics2D, uiFont);
        } else if (this.sourceUiKind != 0) {
            this.renderSourceUiFrame(graphics2D);
        }
        if (this.sourceUiKind != 0) {
            this.renderSourceUiText(graphics2D, uiFont);
            return;
        }
        uiFont.drawTagged(graphics2D, this.currentText(), this.x, this.y, this.w, this.visibleChars);
        if (this.readyForKey && this.doneTicks / 5 % 2 == 0) {
            if (this.dialogBackdrop) {
                graphics2D.setColor(Color.BLACK);
                int[] nArray = new int[]{226, 234, 230};
                int[] nArray2 = new int[]{307, 307, 313};
                graphics2D.fillPolygon(nArray, nArray2, 3);
            } else {
                String string = "Nh\u1ea5n n\u00fat 0 \u0111\u1ec3 ti\u1ebfp t\u1ee5c";
                graphics2D.setColor(Color.WHITE);
                int n = (240 - uiFont.width(string)) / 2;
                uiFont.drawTagged(graphics2D, string, n, 302, 240, string.length());
            }
        }
        if (this.dialogBackdrop) {
            this.renderDialogueSkipButton(graphics2D, uiFont);
        }
    }

    private void renderDialogueSkipButton(Graphics2D graphics2D, UiFont uiFont) {
        String string = "B\u1ecf qua";
        graphics2D.setColor(new Color(540505));
        graphics2D.fillRect(86, 235, 68, 18);
        graphics2D.setColor(new Color(8251380));
        graphics2D.drawRect(86, 235, 67, 17);
        graphics2D.setColor(new Color(0xFFFFFF));
        graphics2D.drawRect(87, 236, 65, 15);
        int n = 86 + Math.max(0, (68 - uiFont.width(string)) / 2);
        int n2 = 235 + Math.max(0, (18 - uiFont.height) / 2);
        uiFont.drawTaggedLine(graphics2D, string, n, n2, string.length(), 0xFFFFFF);
    }

    private void renderSourceUiFrame(Graphics2D graphics2D) {
        if (this.sourceUiKind == 3) {
            this.renderMsgWarmFrame(graphics2D);
            return;
        }
        if (this.sourceUiKind == 1) {
            this.renderOpenBoxFrame(graphics2D);
            return;
        }
        if (this.sourceUiAnim == null) {
            return;
        }
        if (this.sourceUiKind == 2) {
            int[] nArray;
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("taskTip.ui");
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(1);
            this.sourceUiAnim.drawAligned(graphics2D, vqsvUiLayout.x(1, 14), vqsvUiLayout.y(1, 147), vqsvUiLayout.w(1, 212), uiWidget == null ? -1 : uiWidget.h, uiWidget == null ? 0 : uiWidget.b, 0);
            VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(3);
            if (uiWidget2 != null && uiWidget2.altId >= 0 && (nArray = this.sourceUiAnim.cellBounds(uiWidget2.altId)) != null) {
                this.sourceUiAnim.drawCell(graphics2D, uiWidget2.altId, uiWidget2.x - nArray[0], uiWidget2.y - nArray[1], 0);
            }
        }
    }

    private void renderSourceUiText(Graphics2D graphics2D, UiFont uiFont) {
        int n;
        if (!this.sourceUiTextReady()) {
            return;
        }
        if (this.sourceUiKind == 3) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgwarm.ui");
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(7);
            VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(6);
            int n2 = vqsvUiLayout.x(7, 85);
            int n3 = vqsvUiLayout.y(7, 119);
            int n4 = vqsvUiLayout.w(7, 70);
            int n5 = vqsvUiLayout.y(6, 170);
            this.drawSourceUiLine(graphics2D, uiFont, this.currentText(), n2, n3, n4, Math.max(12, n5 - n3 - 3), uiWidget == null ? 4 : uiWidget.b, TextBoxRenderer.widgetTextColor(uiWidget, 1862801));
            this.drawSourceUiPromptLine(graphics2D, uiFont, this.sourcePrompt, vqsvUiLayout.x(6, 89), n5, vqsvUiLayout.w(6, 60), Math.max(12, vqsvUiLayout.h(6, 13)), uiWidget2 == null ? 4 : uiWidget2.b, TextBoxRenderer.widgetTextColor(uiWidget2, 1862801));
            return;
        }
        if (this.sourceUiKind == 1) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("openbox.ui");
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(2);
            int[] nArray = this.openBoxSpriteRect();
            int n6 = nArray[1] + Math.max(0, (nArray[3] - uiFont.height) / 2);
            this.drawSourceUiLine(graphics2D, uiFont, this.currentText(), nArray[0] + 4, n6, Math.max(1, nArray[2] - 8), nArray[3], uiWidget == null ? 4 : uiWidget.b, 1862801);
            return;
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(this.x, this.y, this.w, this.h);
        int n7 = uiFont.taggedWidth(this.currentText());
        int n8 = this.sourceUiKind == 2 ? 4 : 4;
        int n9 = n = this.sourceUiKind == 2 ? 1862801 : 1862801;
        if (this.sourceUiKind == 2) {
            int n10 = this.x + this.w - this.sourceTextOffset;
            uiFont.drawTaggedLine(graphics2D, this.currentText(), n10, this.y, TextBoxRenderer.visibleLength(this.currentText()), n);
        } else if (n7 > this.w) {
            int n11 = this.x + this.w - this.sourceTextOffset;
            uiFont.drawTaggedLine(graphics2D, this.currentText(), n11, this.y, TextBoxRenderer.visibleLength(this.currentText()), n);
        } else {
            int n12 = n8 == 4 ? this.x + (this.w - n7) / 2 : this.x;
            uiFont.drawTaggedLine(graphics2D, this.currentText(), n12, this.y, TextBoxRenderer.visibleLength(this.currentText()), n);
        }
        graphics2D.setClip(shape);
    }

    private void drawSourceUiLine(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5, int n6) {
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, n3, n4);
        int n7 = uiFont.taggedWidth(string);
        if (n7 > n3) {
            int n8 = n - this.sourceTextOffset;
            uiFont.drawTaggedLine(graphics2D, string, n8, n2, TextBoxRenderer.visibleLength(string), n6);
        } else {
            int n9 = n5 == 4 ? n + (n3 - n7) / 2 : n;
            uiFont.drawTaggedLine(graphics2D, string, n9, n2, TextBoxRenderer.visibleLength(string), n6);
        }
        graphics2D.setClip(shape);
    }

    private void renderMsgWarmFrame(Graphics2D graphics2D) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgwarm.ui");
        TextBoxRenderer.drawMsgWarmFill(graphics2D, vqsvUiLayout, 1, 7, 13038591);
        TextBoxRenderer.drawMsgWarmFill(graphics2D, vqsvUiLayout, 2, 59, 12510962);
        TextBoxRenderer.drawMsgWarmFill(graphics2D, vqsvUiLayout, 3, 10, 7127803);
        TextBoxRenderer.drawMsgWarmFill(graphics2D, vqsvUiLayout, 5, 54, 5363945);
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(8);
        int n = uiWidget != null && uiWidget.altId >= 0 ? uiWidget.altId : 128;
        int n2 = uiWidget == null ? 76 : uiWidget.x;
        int n3 = uiWidget == null ? 106 : uiWidget.y;
        int[] nArray = spriteAnimator.cellBounds(n);
        if (nArray != null) {
            spriteAnimator.drawCell(graphics2D, n, n2 - nArray[0], n3 - nArray[1], 0);
        }
    }

    private static void drawMsgWarmFill(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n4 = vqsvUiLayout.x(n, n == 5 ? 82 : 79);
        int n5 = vqsvUiLayout.y(n, n == 1 ? 109 : (n == 3 ? 175 : 116));
        int n6 = vqsvUiLayout.w(n, n == 5 ? 76 : 81);
        int n7 = vqsvUiLayout.bandHeight(n, n2);
        graphics2D.setColor(new Color(TextBoxRenderer.widgetFillColor(uiWidget, n3)));
        graphics2D.fillRect(n4, n5, n6, n7);
    }

    private static int widgetFillColor(VqsvUiLayout.UiWidget uiWidget, int n) {
        if (uiWidget == null) {
            return n;
        }
        int n2 = uiWidget.jColor;
        if (n2 >>> 24 == 0 && n2 < 0) {
            return n2 & 0xFFFFFF;
        }
        if (n2 == 0 || n2 == -16777216 || n2 == -1) {
            return n;
        }
        return n2 & 0xFFFFFF;
    }

    private static int widgetTextColor(VqsvUiLayout.UiWidget uiWidget, int n) {
        if (uiWidget == null) {
            return n;
        }
        int n2 = uiWidget.lColor;
        if (n2 >>> 24 == 0 && n2 < 0) {
            return n2 & 0xFFFFFF;
        }
        if (n2 == 0 || n2 == -16777216 || n2 == -1) {
            return n;
        }
        return n2 & 0xFFFFFF;
    }

    private void drawSourceUiMarqueeLine(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4) {
        String string2 = string == null ? "" : string;
        int n5 = uiFont.taggedWidth(string2);
        int n6 = n;
        if (n5 > n3) {
            int n7 = n5 + 12;
            n6 = n - this.sourceTextOffset % Math.max(1, n7);
        } else {
            n6 = n + Math.max(0, (n3 - n5) / 2);
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, n3, 12);
        uiFont.drawTaggedLine(graphics2D, string2, n6, n2, TextBoxRenderer.visibleLength(string2), n4);
        graphics2D.setClip(shape);
    }

    private void drawSourceUiWrappedText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5) {
        String string2 = string == null ? "" : string;
        String string3 = String.format("#%06X%s", n5 & 0xFFFFFF, string2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, Math.max(1, n3), Math.max(1, n4));
        uiFont.drawTagged(graphics2D, string3, n, n2, n3, TextBoxRenderer.visibleLength(string3));
        graphics2D.setClip(shape);
    }

    private void drawSourceUiPromptLine(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7;
        int n8;
        String string2 = string == null ? "" : string;
        int n9 = uiFont.taggedWidth(string2);
        if (n9 > n3) {
            n8 = n9 + n3 + 12;
            n7 = n - this.sourceTextOffset % Math.max(1, n8);
        } else {
            n7 = n5 == 4 ? n + Math.max(0, (n3 - n9) / 2) : n;
        }
        n8 = n2 + Math.max(0, (n4 - uiFont.height) / 2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, Math.max(1, n3), Math.max(1, n4));
        uiFont.drawTaggedLine(graphics2D, string2, n7, n8, TextBoxRenderer.visibleLength(string2), n6);
        graphics2D.setClip(shape);
    }

    private void renderOpenBoxFrame(Graphics2D graphics2D) {
        if (this.sourceUiAnim != null) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("openbox.ui");
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(1);
            int n = vqsvUiLayout.x(1, 45);
            int n2 = vqsvUiLayout.y(1, 147);
            int n3 = vqsvUiLayout.w(1, 150);
            int n4 = uiWidget == null ? -1 : uiWidget.h;
            int n5 = n4 > 0 ? n4 : 40;
            graphics2D.setColor(new Color(0, 22, 32, 155));
            graphics2D.fillRoundRect(n + 3, n2 + 4, n3, n5, 8, 8);
            this.sourceUiAnim.drawAligned(graphics2D, n, n2, n3, uiWidget == null ? -1 : uiWidget.h, uiWidget == null ? 4 : uiWidget.b, 0);
            int[] nArray = this.openBoxSpriteRect();
            graphics2D.setColor(new Color(16773482));
            graphics2D.drawLine(nArray[0] + 8, nArray[1] + nArray[3] - 3, nArray[0] + nArray[2] - 9, nArray[1] + nArray[3] - 3);
            graphics2D.setColor(new Color(941952));
            graphics2D.drawRect(nArray[0] + 1, nArray[1] + 1, nArray[2] - 3, nArray[3] - 3);
        }
    }

    private int[] openBoxSpriteRect() {
        int n;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("openbox.ui");
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(1);
        int n2 = vqsvUiLayout.x(1, 45);
        int n3 = vqsvUiLayout.y(1, 147);
        int n4 = vqsvUiLayout.w(1, 150);
        int n5 = n = uiWidget == null ? -1 : uiWidget.h;
        if (this.sourceUiAnim == null) {
            return new int[]{n2, n3, n4, 26};
        }
        int[] nArray = this.sourceUiAnim.animationBounds(9);
        if (nArray == null) {
            return new int[]{n2, n3, n4, 26};
        }
        int n6 = n2 + (n4 - nArray[2]) / 2 - nArray[0];
        int n7 = n3 + (n - nArray[3]) / 2 - nArray[1];
        return new int[]{n6, n7, nArray[2], nArray[3]};
    }

    private void renderDialogFrame(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("dialog.ui");
        SpriteAnimator spriteAnimator = this.dialogUiAnim == null ? SpriteAnimator.load(257) : this.dialogUiAnim;
        this.renderDialogPortrait(graphics2D, vqsvUiLayout);
        TextBoxRenderer.drawDialogCell(spriteAnimator, graphics2D, vqsvUiLayout, 1, 129, 0, 256);
        if (this.dialogMode == 0 || this.dialogMode == 1) {
            int n = this.dialogMode == 0 ? 12 : 13;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
            int n2 = vqsvUiLayout.x(n, this.dialogMode == 0 ? 1 : 178);
            int n3 = vqsvUiLayout.y(n, 231);
            int n4 = vqsvUiLayout.w(n, 62);
            TextBoxRenderer.drawDialogCell(spriteAnimator, graphics2D, vqsvUiLayout, n, 130, n2, n3);
            if (this.speaker != null && this.speaker.length() > 0 && !"??".equals(this.speaker)) {
                int n5 = uiFont.taggedWidth(this.speaker);
                int n6 = n2 + Math.max(0, (n4 - n5) / 2);
                uiFont.drawTaggedLine(graphics2D, this.speaker, n6, n3 + 8, this.speaker.length(), 1862801);
            } else if ("??".equals(this.speaker)) {
                uiFont.drawTaggedLine(graphics2D, "??", n2 + Math.max(0, (n4 - uiFont.width("??")) / 2), n3 + 8, 2, 1862801);
            }
        }
    }

    private void renderDialogPortrait(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout) {
        if (this.dialogPortraitAnim == null || this.dialogMode < 0) {
            return;
        }
        int n = this.dialogMode == 0 ? 11 : 8;
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n2 = vqsvUiLayout.x(n, this.dialogMode == 0 ? -149 : 93);
        int n3 = vqsvUiLayout.y(n, this.dialogMode == 0 ? 114 : 120);
        int n4 = vqsvUiLayout.w(n, 311);
        int n5 = uiWidget == null || uiWidget.h <= 0 ? 142 : uiWidget.h;
        int n6 = uiWidget == null ? 8 : uiWidget.b;
        this.dialogPortraitAnim.drawAligned(graphics2D, n2, n3, n4, n5, n6, 0);
    }

    private static void drawDialogCell(SpriteAnimator spriteAnimator, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3, int n4) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n5 = uiWidget != null && uiWidget.altId >= 0 ? uiWidget.altId : n2;
        int[] nArray = spriteAnimator.cellBounds(n5);
        if (nArray == null) {
            return;
        }
        int n6 = uiWidget == null ? n3 : uiWidget.x;
        int n7 = uiWidget == null ? n4 : uiWidget.y;
        spriteAnimator.drawCell(graphics2D, n5, n6 - nArray[0], n7 - nArray[1], 0);
    }

    private String currentText() {
        return this.state.currentText();
    }

    private boolean sourceUiTextReady() {
        return this.state.sourceUiTextReady();
    }

    private static int visibleLength(String string) {
        return TextBox.visibleLength(string);
    }
}

