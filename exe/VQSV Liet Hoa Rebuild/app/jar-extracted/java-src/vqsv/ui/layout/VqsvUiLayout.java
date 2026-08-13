/*
 * Decompiled with CFR 0.152.
 */
package vqsv.ui.layout;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vqsv.core.GameConfig;
import vqsv.resource.AssetPaths;

public final class VqsvUiLayout {
    private static final Map<String, VqsvUiLayout> CACHE = new HashMap<String, VqsvUiLayout>();
    private static final Pattern ALT_PATTERN = Pattern.compile("\"alt_image_ref\"\\s*:\\s*\\{\\s*\"id\"\\s*:\\s*(-?\\d+)\\s*,\\s*\"mode\"\\s*:\\s*(-?\\d+)", 32);
    private static final Pattern IMAGE_PATTERN = Pattern.compile("\"image_ref\"\\s*:\\s*\\{\\s*\"id\"\\s*:\\s*(-?\\d+)\\s*,\\s*\"mode\"\\s*:\\s*(-?\\d+)", 32);
    public final String name;
    public final boolean binarySource;
    private final Map<Integer, UiWidget> widgets;

    private VqsvUiLayout(String string, boolean bl, Map<Integer, UiWidget> map) {
        this.name = string;
        this.binarySource = bl;
        this.widgets = map;
    }

    public static VqsvUiLayout load(String string) {
        VqsvUiLayout vqsvUiLayout = CACHE.get(string);
        if (vqsvUiLayout != null) {
            return vqsvUiLayout;
        }
        VqsvUiLayout vqsvUiLayout2 = VqsvUiLayout.loadBinary(string);
        if (vqsvUiLayout2.widgets.isEmpty()) {
            vqsvUiLayout2 = VqsvUiLayout.loadDecoded(string);
        }
        CACHE.put(string, vqsvUiLayout2);
        return vqsvUiLayout2;
    }

    public UiWidget widget(int n) {
        return this.widgets.get(n);
    }

    public int x(int n, int n2) {
        UiWidget uiWidget = this.widget(n);
        return uiWidget == null ? n2 : uiWidget.x;
    }

    public int y(int n, int n2) {
        UiWidget uiWidget = this.widget(n);
        return uiWidget == null ? n2 : uiWidget.y;
    }

    public int w(int n, int n2) {
        UiWidget uiWidget = this.widget(n);
        return uiWidget == null || uiWidget.w <= 0 ? n2 : uiWidget.w;
    }

    public int h(int n, int n2) {
        UiWidget uiWidget = this.widget(n);
        return uiWidget == null || uiWidget.h <= 0 ? n2 : uiWidget.h;
    }

    public int bandHeight(int n, int n2) {
        UiWidget uiWidget = this.widget(n);
        if (uiWidget == null) {
            return n2;
        }
        if (uiWidget.h > 0) {
            return uiWidget.h;
        }
        int n3 = Integer.MAX_VALUE;
        for (UiWidget uiWidget2 : this.widgets.values()) {
            if (uiWidget2.id == uiWidget.id || uiWidget2.y <= uiWidget.y || uiWidget2.x != uiWidget.x || Math.abs(uiWidget2.w - uiWidget.w) > 1) continue;
            n3 = Math.min(n3, uiWidget2.y);
        }
        if (n3 != Integer.MAX_VALUE) {
            return Math.max(1, n3 - uiWidget.y);
        }
        return n2;
    }

    public String text(int n, String string) {
        UiWidget uiWidget = this.widget(n);
        if (uiWidget == null || uiWidget.text == null || uiWidget.text.isEmpty()) {
            return string;
        }
        return uiWidget.text;
    }

    public int widgetCount() {
        return this.widgets.size();
    }

    private static VqsvUiLayout loadBinary(String string) {
        HashMap<Integer, UiWidget> hashMap = new HashMap<Integer, UiWidget>();
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            BinaryReader binaryReader = new BinaryReader(Files.readAllBytes(assetPaths.uiOriginal(string)));
            binaryReader.readShort();
            binaryReader.readShort();
            binaryReader.readUnsignedByte();
            binaryReader.readShort();
            binaryReader.readShort();
            binaryReader.readShort();
            binaryReader.readShort();
            binaryReader.readShort();
            VqsvUiLayout.parseContainer(binaryReader, hashMap);
            if (!binaryReader.isAtEnd()) {
                throw new IllegalStateException("ui parser did not consume " + string + " offset=" + binaryReader.offset + " total=" + binaryReader.bytes.length);
            }
        }
        catch (IOException | RuntimeException exception) {
            hashMap.clear();
        }
        return new VqsvUiLayout(string, true, hashMap);
    }

    private static void parseContainer(BinaryReader binaryReader, Map<Integer, UiWidget> map) {
        int n;
        int n2;
        int n3 = binaryReader.readUnsignedByte();
        for (n2 = 0; n2 < n3; ++n2) {
            binaryReader.readUnsignedByte();
            binaryReader.readUnsignedByte();
            binaryReader.readUnsignedByte();
            binaryReader.readUnsignedByte();
        }
        n2 = binaryReader.readUnsignedByte();
        for (n = 0; n < n2; ++n) {
            VqsvUiLayout.skipStyle(binaryReader);
        }
        n = binaryReader.readShort();
        for (int i = 0; i < n; ++i) {
            int n4 = binaryReader.readUnsignedByte();
            if (n4 == 0) {
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
                VqsvUiLayout.parseContainer(binaryReader, map);
                continue;
            }
            if (n4 == 1) {
                VqsvUiLayout.parseVisual(binaryReader, map);
                continue;
            }
            if (n4 == 2) {
                VqsvUiLayout.skipGrid(binaryReader);
                continue;
            }
            throw new IllegalStateException("Unsupported ui widget type " + n4);
        }
    }

    private static void skipStyle(BinaryReader binaryReader) {
        int n;
        binaryReader.readUnsignedByte();
        binaryReader.readUnsignedByte();
        binaryReader.readShort();
        int n2 = binaryReader.readShort();
        binaryReader.readUnsignedByte();
        binaryReader.readUnsignedByte();
        for (n = 0; n < n2; ++n) {
            binaryReader.readShort();
            binaryReader.skip(binaryReader.readShort());
        }
        n = binaryReader.readShort();
        for (int i = 0; i < n; ++i) {
            binaryReader.readShort();
            int n3 = binaryReader.readShort();
            for (int j = 0; j < n3; ++j) {
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
            }
        }
    }

    private static void parseVisual(BinaryReader binaryReader, Map<Integer, UiWidget> map) {
        int n = binaryReader.readShort();
        int n2 = binaryReader.readShort();
        int n3 = binaryReader.readShort();
        int n4 = binaryReader.readShort();
        int n5 = binaryReader.readShort();
        String string = binaryReader.readUtf16String(binaryReader.readShort());
        int n6 = binaryReader.readByte();
        int n7 = binaryReader.readByte();
        boolean bl = binaryReader.readByte() != 0;
        int n8 = binaryReader.readInt();
        int n9 = binaryReader.readInt();
        int n10 = binaryReader.readInt();
        int n11 = binaryReader.readShort();
        int n12 = binaryReader.readByte();
        int n13 = binaryReader.readInt();
        int n14 = binaryReader.readInt();
        int n15 = binaryReader.readInt();
        int n16 = binaryReader.readShort();
        int n17 = binaryReader.readByte();
        int n18 = binaryReader.readByte();
        map.put(n, new UiWidget(n, "visual", n2, n3, n4, n5, n6, n7, string, n11, n12, n16, n17, bl, n8, n9, n10, n13, n14, n15, n18));
        binaryReader.readByte();
        binaryReader.readByte();
    }

    private static void skipGrid(BinaryReader binaryReader) {
        int n;
        binaryReader.readShort();
        binaryReader.readShort();
        binaryReader.readShort();
        for (n = 0; n < 16; ++n) {
            binaryReader.readByte();
        }
        binaryReader.readInt();
        binaryReader.readShort();
        binaryReader.readByte();
        binaryReader.readShort();
        binaryReader.readByte();
        binaryReader.readShort();
        n = binaryReader.readByte();
        if (n == 1) {
            int n2 = binaryReader.readShort();
            for (int i = 0; i < n2; ++i) {
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readByte();
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
                binaryReader.readShort();
            }
        }
    }

    private static VqsvUiLayout loadDecoded(String string) {
        HashMap<Integer, UiWidget> hashMap = new HashMap<Integer, UiWidget>();
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            Path path = assetPaths.modulesRoot().resolve("ui").resolve("decoded").resolve("data__ui__" + string + ".json");
            List<String> list = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (int i = 0; i < list.size(); ++i) {
                Matcher matcher;
                int n;
                int n2;
                String string2;
                if (!list.get(i).trim().equals("{") || i + 1 >= list.size() || !list.get(i + 1).contains("\"type\": \"visual\"")) continue;
                StringBuilder stringBuilder = new StringBuilder();
                int n3 = 0;
                boolean bl = false;
                while (i < list.size()) {
                    string2 = list.get(i);
                    stringBuilder.append(string2).append('\n');
                    for (n2 = 0; n2 < string2.length(); ++n2) {
                        n = string2.charAt(n2);
                        if (n == 123) {
                            ++n3;
                            bl = true;
                            continue;
                        }
                        if (n != 125) continue;
                        --n3;
                    }
                    if (bl && n3 <= 0) break;
                    ++i;
                }
                if ((n2 = VqsvUiLayout.intValue(string2 = stringBuilder.toString(), "id", Integer.MIN_VALUE)) == Integer.MIN_VALUE) continue;
                n = -1;
                int n4 = -1;
                int n5 = -1;
                int n6 = -1;
                Matcher matcher2 = IMAGE_PATTERN.matcher(string2);
                if (matcher2.find()) {
                    n5 = Integer.parseInt(matcher2.group(1));
                    n6 = Integer.parseInt(matcher2.group(2));
                }
                if ((matcher = ALT_PATTERN.matcher(string2)).find()) {
                    n = Integer.parseInt(matcher.group(1));
                    n4 = Integer.parseInt(matcher.group(2));
                }
                hashMap.put(n2, new UiWidget(n2, "visual", VqsvUiLayout.intValue(string2, "x", 0), VqsvUiLayout.intValue(string2, "y", 0), VqsvUiLayout.intValue(string2, "w", 0), VqsvUiLayout.intValue(string2, "h", VqsvUiLayout.intValue(string2, "h_px", -1)), VqsvUiLayout.intValue(string2, "b", -1), VqsvUiLayout.intValue(string2, "c", -1), VqsvUiLayout.stringValue(string2, "text", ""), n5, n6, n, n4, Boolean.parseBoolean(VqsvUiLayout.stringValue(string2, "d", "false")), VqsvUiLayout.intValue(string2, "e_color", 0), VqsvUiLayout.intValue(string2, "f_color", 0), VqsvUiLayout.intValue(string2, "g_color", 0), VqsvUiLayout.intValue(string2, "j_color", 0), VqsvUiLayout.intValue(string2, "k_color", 0), VqsvUiLayout.intValue(string2, "l_color", 0), VqsvUiLayout.intValue(string2, "a_byte", -1)));
            }
        }
        catch (IOException | RuntimeException exception) {
            hashMap.clear();
        }
        return new VqsvUiLayout(string, false, hashMap);
    }

    private static int intValue(String string, String string2, int n) {
        Pattern pattern = Pattern.compile("\"" + string2 + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(string);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : n;
    }

    private static String stringValue(String string, String string2, String string3) {
        Pattern pattern = Pattern.compile("\"" + string2 + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(string);
        return matcher.find() ? matcher.group(1) : string3;
    }

    public static final class UiWidget {
        public final int id;
        public final String type;
        public final int x;
        public final int y;
        public final int w;
        public final int h;
        public final int b;
        public final int c;
        public final String text;
        public final int imageId;
        public final int imageMode;
        public final int altId;
        public final int altMode;
        public final boolean wraps;
        public final int eColor;
        public final int fColor;
        public final int gColor;
        public final int jColor;
        public final int kColor;
        public final int lColor;
        public final int animByte;

        UiWidget(int n, String string, int n2, int n3, int n4, int n5, int n6, int n7, String string2, int n8, int n9, int n10, int n11, boolean bl, int n12, int n13, int n14, int n15, int n16, int n17, int n18) {
            this.id = n;
            this.type = string;
            this.x = n2;
            this.y = n3;
            this.w = n4;
            this.h = n5;
            this.b = n6;
            this.c = n7;
            this.text = string2;
            this.imageId = n8;
            this.imageMode = n9;
            this.altId = n10;
            this.altMode = n11;
            this.wraps = bl;
            this.eColor = n12;
            this.fColor = n13;
            this.gColor = n14;
            this.jColor = n15;
            this.kColor = n16;
            this.lColor = n17;
            this.animByte = n18;
        }
    }

    private static final class BinaryReader {
        private final byte[] bytes;
        private int offset;

        BinaryReader(byte[] byArray) {
            this.bytes = byArray;
        }

        int readByte() {
            this.require(1);
            return this.bytes[this.offset++];
        }

        int readUnsignedByte() {
            return this.readByte() & 0xFF;
        }

        int readShort() {
            this.require(2);
            return (short)((this.bytes[this.offset++] & 0xFF) << 8 | this.bytes[this.offset++] & 0xFF);
        }

        int readInt() {
            this.require(4);
            return (this.bytes[this.offset++] & 0xFF) << 24 | (this.bytes[this.offset++] & 0xFF) << 16 | (this.bytes[this.offset++] & 0xFF) << 8 | this.bytes[this.offset++] & 0xFF;
        }

        String readUtf16String(int n) {
            if (n <= 0) {
                return "";
            }
            this.require(n);
            String string = new String(this.bytes, this.offset, n, StandardCharsets.UTF_16BE);
            this.offset += n;
            return string;
        }

        void skip(int n) {
            int n2 = Math.max(0, n);
            this.require(n2);
            this.offset += n2;
        }

        boolean isAtEnd() {
            return this.offset == this.bytes.length;
        }

        private void require(int n) {
            if (this.offset + n > this.bytes.length) {
                throw new IllegalStateException("ui binary read past EOF offset=" + this.offset + " count=" + n + " total=" + this.bytes.length);
            }
        }
    }
}

