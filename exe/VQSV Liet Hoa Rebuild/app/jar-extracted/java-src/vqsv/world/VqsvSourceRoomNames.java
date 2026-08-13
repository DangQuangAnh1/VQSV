/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vqsv.core.GameConfig;
import vqsv.resource.AssetPaths;
import vqsv.text.VqsvTextCodec;

public final class VqsvSourceRoomNames {
    private static final int BASE_TEXT_ID = 384;
    private static final int[] SOURCE_SCENE_OFFSETS = new int[]{0, 2, 9, 17, 25, 38, 45, 47, 60, 67, 75, 90};
    private static String[] cachedTexts;

    private VqsvSourceRoomNames() {
    }

    public static String roomName(int n, int n2) {
        if (n < 0 || n >= SOURCE_SCENE_OFFSETS.length || n2 < 0) {
            return "";
        }
        int n3 = 384 + SOURCE_SCENE_OFFSETS[n] + n2;
        String[] stringArray = VqsvSourceRoomNames.sourceTexts();
        if (n3 < 0 || n3 >= stringArray.length) {
            return "";
        }
        return stringArray[n3] == null ? "" : stringArray[n3];
    }

    static int sourceTextId(int n, int n2) {
        if (n < 0 || n >= SOURCE_SCENE_OFFSETS.length || n2 < 0) {
            return -1;
        }
        return 384 + SOURCE_SCENE_OFFSETS[n] + n2;
    }

    private static String[] sourceTexts() {
        if (cachedTexts == null) {
            cachedTexts = VqsvSourceRoomNames.readTextRows();
        }
        return cachedTexts;
    }

    private static String[] readTextRows() {
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            Path path = assetPaths.modulesRoot().resolve("script").resolve("decoded").resolve("data__script__chs.mid.json");
            String string = Files.readString((Path)path, (Charset)StandardCharsets.UTF_8);
            ArrayList<String> arrayList = new ArrayList<String>();
            Matcher matcher = Pattern.compile("\\[\\s*\"((?:\\\\.|[^\"])*)\"\\s*\\]").matcher(string);
            while (matcher.find()) {
                arrayList.add(VqsvTextCodec.decodeMojibake(VqsvSourceRoomNames.unescapeJsonString(matcher.group(1))));
            }
            return arrayList.toArray(new String[0]);
        }
        catch (IOException iOException) {
            return new String[0];
        }
    }

    private static String unescapeJsonString(String string) {
        StringBuilder stringBuilder = new StringBuilder(string.length());
        block9: for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c != '\\' || i + 1 >= string.length()) {
                stringBuilder.append(c);
                continue;
            }
            char c2 = string.charAt(++i);
            switch (c2) {
                case '\"': 
                case '/': 
                case '\\': {
                    stringBuilder.append(c2);
                    continue block9;
                }
                case 'n': {
                    stringBuilder.append('\n');
                    continue block9;
                }
                case 'r': {
                    stringBuilder.append('\r');
                    continue block9;
                }
                case 't': {
                    stringBuilder.append('\t');
                    continue block9;
                }
                case 'b': {
                    stringBuilder.append('\b');
                    continue block9;
                }
                case 'f': {
                    stringBuilder.append('\f');
                    continue block9;
                }
                case 'u': {
                    if (i + 4 >= string.length()) continue block9;
                    stringBuilder.append((char)Integer.parseInt(string.substring(i + 1, i + 5), 16));
                    i += 4;
                    continue block9;
                }
                default: {
                    stringBuilder.append(c2);
                }
            }
        }
        return stringBuilder.toString();
    }
}

