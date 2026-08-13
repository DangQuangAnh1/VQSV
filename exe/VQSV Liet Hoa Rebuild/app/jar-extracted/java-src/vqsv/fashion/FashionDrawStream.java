/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

final class FashionDrawStream {
    private FashionDrawStream() {
    }

    static int bounded(String string, long l, long l2, String string2, int n) {
        byte[] byArray;
        if (string == null || string.isEmpty() || string2 == null || string2.isEmpty() || l2 < 0L || n <= 0) {
            throw new IllegalArgumentException("Invalid fashion draw request.");
        }
        String string3 = "fashion-draw-v1\u0000" + string + "\u0000" + l + "\u0000" + l2 + "\u0000" + string2;
        try {
            byArray = MessageDigest.getInstance("SHA-256").digest(string3.getBytes(StandardCharsets.UTF_8));
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 is unavailable.", noSuchAlgorithmException);
        }
        long l3 = 0L;
        for (int i = 0; i < 8; ++i) {
            l3 = l3 << 8 | (long)byArray[i] & 0xFFL;
        }
        return (int)Long.remainderUnsigned(l3, n);
    }
}

