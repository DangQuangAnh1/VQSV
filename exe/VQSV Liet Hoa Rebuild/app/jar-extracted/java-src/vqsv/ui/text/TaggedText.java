/*
 * Decompiled with CFR 0.152.
 */
package vqsv.ui.text;

import vqsv.text.VqsvTextCodec;

public final class TaggedText {
    private TaggedText() {
    }

    public static String decode(String string) {
        return VqsvTextCodec.decodeMojibake(string);
    }

    public static int visibleLength(String string) {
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
            ++n;
        }
        return n;
    }

    static boolean isHexColorTag(String string, int n) {
        if (n < 0 || n + 6 >= string.length() || string.charAt(n) != '#') {
            return false;
        }
        for (int i = n + 1; i <= n + 6; ++i) {
            char c = string.charAt(i);
            if (c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F') continue;
            return false;
        }
        return true;
    }

    static boolean isSourceColorTag(String string, int n) {
        return n >= 0 && n + 1 < string.length() && string.charAt(n) == '#' && string.charAt(n + 1) >= '0' && string.charAt(n + 1) <= '2';
    }
}

