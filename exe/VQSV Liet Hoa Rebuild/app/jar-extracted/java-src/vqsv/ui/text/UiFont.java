/*
 * Decompiled with CFR 0.152.
 */
package vqsv.ui.text;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.io.DataInputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
import vqsv.ui.text.TaggedText;

public final class UiFont {
    static final Font DISPLAY_FONT = new Font("Tahoma", 0, 9);
    static final FontRenderContext FONT_CONTEXT = new FontRenderContext(null, false, false);
    final Map<Character, Integer> index = new HashMap<Character, Integer>();
    final int[] widths;
    final int[] offsets;
    final byte[][] pixels;
    public final int height;
    public final int spaceWord;

    public UiFont() {
        try (DataInputStream dataInputStream = new DataInputStream(UiFont.class.getResourceAsStream("/font.bin"));){
            int n;
            String string = dataInputStream.readUTF();
            this.height = dataInputStream.readByte();
            this.widths = new int[string.length()];
            this.offsets = new int[string.length()];
            int n2 = 0;
            for (n = 0; n < string.length(); ++n) {
                this.widths[n] = dataInputStream.readByte();
                this.offsets[n] = n2;
                n2 += this.widths[n];
                this.index.put(Character.valueOf(string.charAt(n)), n);
            }
            this.pixels = new byte[this.height][n2];
            n = 7;
            int n3 = 0;
            for (int i = 0; i < this.height; ++i) {
                for (int j = 0; j < n2; ++j) {
                    if (++n >= 8) {
                        n = 0;
                        n3 = dataInputStream.readByte();
                    }
                    if (n3 & true) {
                        this.pixels[i][j] = 1;
                    }
                    n3 >>= 1;
                }
            }
            this.spaceWord = this.width("nhung1");
        }
        catch (IOException iOException) {
            throw new IllegalStateException(iOException);
        }
    }

    public int charWidth(char c) {
        if (c == ' ') {
            return 3;
        }
        return Math.max(1, (int)Math.ceil(DISPLAY_FONT.getStringBounds(String.valueOf(c), FONT_CONTEXT).getWidth()));
    }

    public int width(String string) {
        string = TaggedText.decode(string);
        int n = 0;
        for (int i = 0; i < string.length(); ++i) {
            n += this.charWidth(string.charAt(i));
        }
        return n;
    }

    public int taggedWidth(String string) {
        string = TaggedText.decode(string);
        int n = 0;
        for (int i = 0; i < string.length(); ++i) {
            if (TaggedText.isHexColorTag(string, i)) {
                i += 6;
                continue;
            }
            if (TaggedText.isSourceColorTag(string, i)) {
                ++i;
                continue;
            }
            n += this.charWidth(string.charAt(i));
        }
        return n;
    }

    void drawChar(Graphics2D graphics2D, char c, int n, int n2) {
        if (c == ' ') {
            return;
        }
        Font font = graphics2D.getFont();
        Object object = graphics2D.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
        graphics2D.setFont(DISPLAY_FONT);
        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        graphics2D.drawString(String.valueOf(c), n, n2 + 9);
        graphics2D.setFont(font);
        if (object != null) {
            graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, object);
        }
    }

    char glyphChar(char c) {
        char c2;
        if (c == '\u0111') {
            return 'd';
        }
        if (c == '\u0110') {
            return 'D';
        }
        String string = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD);
        if (string.indexOf(803) >= 0 && !string.isEmpty() && this.index.containsKey(Character.valueOf(c2 = string.charAt(0)))) {
            return c2;
        }
        if (this.index.containsKey(Character.valueOf(c))) {
            return c;
        }
        if (!string.isEmpty() && (c2 = string.charAt(0)) != c && this.index.containsKey(Character.valueOf(c2))) {
            return c2;
        }
        return c;
    }

    public void drawTagged(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4) {
        string = TaggedText.decode(string);
        int n5 = n;
        int n6 = n2;
        int n7 = 0xFFFFFF;
        graphics2D.setColor(new Color(n7));
        int n8 = 0;
        int n9 = n3 - this.spaceWord;
        for (int i = 0; i < string.length() && n8 < n4; ++i) {
            char c = string.charAt(i);
            if (TaggedText.isHexColorTag(string, i)) {
                String string2 = string.substring(i + 1, i + 7);
                n7 = Integer.parseInt(string2, 16);
                graphics2D.setColor(new Color(n7));
                i += 6;
                continue;
            }
            if (TaggedText.isSourceColorTag(string, i)) {
                n7 = UiFont.sourceTagColor(string.charAt(i + 1), n7);
                graphics2D.setColor(new Color(n7));
                ++i;
                continue;
            }
            int n10 = this.charWidth(c);
            int n11 = n5 + n10;
            if (n11 > n + n3 - 10 || c == ' ' && n11 > n + n9) {
                n5 = n;
                n6 += this.height + 1;
                if (c == ' ') {
                    ++n8;
                    continue;
                }
            }
            this.drawChar(graphics2D, c, n5, n6);
            n5 += n10;
            ++n8;
        }
    }

    public void drawTaggedLine(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4) {
        string = TaggedText.decode(string);
        int n5 = n;
        int n6 = n4;
        graphics2D.setColor(new Color(n6));
        int n7 = 0;
        for (int i = 0; i < string.length() && n7 < n3; ++i) {
            char c = string.charAt(i);
            if (TaggedText.isHexColorTag(string, i)) {
                String string2 = string.substring(i + 1, i + 7);
                n6 = Integer.parseInt(string2, 16);
                graphics2D.setColor(new Color(n6));
                i += 6;
                continue;
            }
            if (TaggedText.isSourceColorTag(string, i)) {
                n6 = UiFont.sourceTagColor(string.charAt(i + 1), n4);
                graphics2D.setColor(new Color(n6));
                ++i;
                continue;
            }
            this.drawChar(graphics2D, c, n5, n2);
            n5 += this.charWidth(c);
            ++n7;
        }
    }

    private static int sourceTagColor(char c, int n) {
        if (c == '2') {
            return 14178816;
        }
        return n;
    }
}

