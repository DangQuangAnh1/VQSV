/*
 * Decompiled with CFR 0.152.
 */
package vqsv.text;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

public final class VqsvTextCodec {
    private VqsvTextCodec() {
    }

    public static String decodeMojibake(String string) {
        String string2;
        if (string == null) {
            return null;
        }
        String string3 = Normalizer.normalize(string, Normalizer.Form.NFC);
        for (int i = 0; i < 4 && VqsvTextCodec.looksMojibake(string3) && !(string2 = VqsvTextCodec.decodeOnce(string3)).equals(string3); ++i) {
            string3 = Normalizer.normalize(string2, Normalizer.Form.NFC);
        }
        return string3;
    }

    private static String decodeOnce(String string) {
        try {
            ByteBuffer byteBuffer = Charset.forName("windows-1252").newEncoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).encode(CharBuffer.wrap(string));
            return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(byteBuffer).toString();
        }
        catch (CharacterCodingException characterCodingException) {
            return string;
        }
    }

    private static boolean looksMojibake(String string) {
        return string.indexOf(195) >= 0 || string.indexOf(194) >= 0 || string.indexOf(196) >= 0 || string.indexOf(197) >= 0 || string.indexOf(198) >= 0 || string.indexOf(226) >= 0 || string.indexOf(225) >= 0 || string.indexOf(193) >= 0 || string.indexOf(8364) >= 0;
    }
}

