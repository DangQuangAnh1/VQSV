/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

final class EggDrawStream {
    private static final String PROFILE_VERSION = "egg-draw-v1";

    private EggDrawStream() {
    }

    static int bounded(long l, long l2, String string, int n) {
        byte[] byArray;
        if (string == null || string.isEmpty() || l2 < 0L || n <= 0) {
            throw new IllegalArgumentException("Invalid egg draw request.");
        }
        String string2 = "egg-draw-v1\u0000" + l + "\u0000" + l2 + "\u0000" + string;
        try {
            byArray = MessageDigest.getInstance("SHA-256").digest(string2.getBytes(StandardCharsets.UTF_8));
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

