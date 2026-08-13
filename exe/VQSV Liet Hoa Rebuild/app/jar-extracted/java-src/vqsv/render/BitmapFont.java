/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.Graphics2D;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import vqsv.resource.AssetPaths;
import vqsv.resource.ResourceException;
import vqsv.resource.ResourceLocator;

public final class BitmapFont {
    public static final int HCENTER = 1;
    public static final int VCENTER = 2;
    public static final int RIGHT = 8;
    public static final int BOTTOM = 32;
    private final String glyphs;
    private final int height;
    private final int[] widths;
    private final int[] offsets;
    private final byte[][] pixels;
    private final Map<Character, Integer> glyphIndex;
    private final int totalBitmapWidth;
    private final int wrapReserveWidth;

    private BitmapFont(String string, int n, int[] nArray, int[] nArray2, byte[][] byArray, Map<Character, Integer> map, int n2) {
        this.glyphs = string;
        this.height = n;
        this.widths = nArray;
        this.offsets = nArray2;
        this.pixels = byArray;
        this.glyphIndex = map;
        this.totalBitmapWidth = n2;
        this.wrapReserveWidth = this.measureTextOriginalApi("nhung1");
    }

    public static BitmapFont load(AssetPaths assetPaths) {
        BitmapFont bitmapFont;
        byte[] byArray = new ResourceLocator(assetPaths).readBytes(assetPaths.fontBin());
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(byArray));
        try {
            String string = dataInputStream.readUTF();
            int n = dataInputStream.readByte();
            int n2 = string.length();
            int[] nArray = new int[n2];
            int[] nArray2 = new int[n2];
            HashMap<Character, Integer> hashMap = new HashMap<Character, Integer>();
            int n3 = 0;
            for (int i = 0; i < n2; ++i) {
                nArray[i] = dataInputStream.readByte();
                nArray2[i] = n3;
                n3 += nArray[i];
                hashMap.put(Character.valueOf(string.charAt(i)), i);
            }
            byte[][] byArray2 = new byte[n][n3];
            int n4 = 7;
            byte by = 0;
            for (int i = 0; i < n; ++i) {
                for (int j = 0; j < n3; ++j) {
                    if (++n4 >= 8) {
                        n4 = 0;
                        by = dataInputStream.readByte();
                    }
                    if (by & true) {
                        byArray2[i][j] = 1;
                    }
                    by = (byte)(by >> 1);
                }
            }
            bitmapFont = new BitmapFont(string, n, nArray, nArray2, byArray2, hashMap, n3);
        }
        catch (Throwable throwable) {
            try {
                try {
                    dataInputStream.close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (IOException iOException) {
                throw new ResourceException("Cannot parse font.bin", iOException);
            }
        }
        dataInputStream.close();
        return bitmapFont;
    }

    public int height() {
        return this.height;
    }

    public int glyphCount() {
        return this.glyphs.length();
    }

    public int totalBitmapWidth() {
        return this.totalBitmapWidth;
    }

    public int wrapReserveWidth() {
        return this.wrapReserveWidth;
    }

    public boolean hasGlyph(char c) {
        return this.glyphIndex.containsKey(Character.valueOf(c));
    }

    public int glyphWidth(char c) {
        Integer n = this.glyphIndex.get(Character.valueOf(c));
        if (n == null) {
            return 0;
        }
        return this.widths[n];
    }

    public int measureTextOriginalApi(String string) {
        if (string == null || string.isEmpty()) {
            return 0;
        }
        return this.measureRange(string, 0, string.length() - 1);
    }

    public int measureDrawnText(String string) {
        if (string == null || string.isEmpty()) {
            return 0;
        }
        return this.measureRange(string, 0, string.length());
    }

    public int measureRange(String string, int n, int n2) {
        int n3 = 0;
        int n4 = Math.max(0, n);
        int n5 = Math.min(string.length(), Math.max(n4, n2));
        for (int i = n4; i < n5; ++i) {
            n3 += this.glyphWidth(string.charAt(i));
        }
        return n3;
    }

    public int drawChar(Graphics2D graphics2D, char c, int n, int n2) {
        Integer n3 = this.glyphIndex.get(Character.valueOf(c));
        if (n3 == null) {
            return 0;
        }
        int n4 = this.widths[n3];
        int n5 = this.offsets[n3];
        for (int i = 0; i < this.height; ++i) {
            for (int j = 0; j < n4; ++j) {
                if (this.pixels[i][n5 + j] == 0) continue;
                graphics2D.drawLine(n + j, n2 + i, n + j, n2 + i);
            }
        }
        return n4;
    }

    public void drawString(Graphics2D graphics2D, String string, int n, int n2) {
        int n3 = n;
        for (int i = 0; i < string.length(); ++i) {
            n3 += this.drawChar(graphics2D, string.charAt(i), n3, n2);
        }
    }

    public void drawString(Graphics2D graphics2D, String string, int n, int n2, int n3) {
        int n4 = n;
        int n5 = n2;
        if ((n3 & 1) != 0) {
            n4 = n - this.measureTextOriginalApi(string) / 2;
        } else if ((n3 & 8) != 0) {
            n4 = n - this.measureTextOriginalApi(string);
        }
        if ((n3 & 2) != 0) {
            n5 = n2 - this.height / 2;
        } else if ((n3 & 0x20) != 0) {
            n5 = n2 - this.height;
        }
        this.drawString(graphics2D, string, n4, n5);
    }

    public String[] wrap(String string, int n) {
        String[] stringArray = new String[50];
        int n2 = string.length();
        int n3 = n - this.wrapReserveWidth;
        int n4 = 0;
        int n5 = 0;
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < n2; ++i) {
            char c = string.charAt(i);
            int n6 = this.glyphWidth(c);
            if ((n4 += n6) > n || c == ' ' && n4 > n3) {
                stringArray[n5++] = stringBuilder.toString();
                stringBuilder = new StringBuilder();
                if (c != ' ') {
                    n4 = n6;
                    stringBuilder.append(c);
                    continue;
                }
                n4 = 0;
                continue;
            }
            stringBuilder.append(c);
        }
        if (stringBuilder.length() > 0) {
            stringArray[n5++] = stringBuilder.toString();
        }
        String[] stringArray2 = new String[n5];
        System.arraycopy(stringArray, 0, stringArray2, 0, n5);
        return stringArray2;
    }
}

