/*
 * Decompiled with CFR 0.152.
 */
package vqsv.save;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Objects;
import java.util.Properties;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class SaveEnvelopeCodec {
    public static final String FORMAT_ID = "VQSV-SAVE-BIN-V1";
    private static final byte[] MAGIC = new byte[]{86, 81, 83, 86, 83, 65, 86, 69};
    private static final int ENVELOPE_VERSION = 1;
    private static final int WEB_ENVELOPE_VERSION = 2;
    private static final int FLAGS_GZIP = 1;
    private static final int NONCE_LENGTH = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final int GCM_TAG_BYTES = 16;
    private static final int WEB_TAG_BYTES = 32;
    private static final int HEADER_LENGTH = 16;
    private static final int MAX_PAYLOAD_BYTES = 0x1000000;
    private static final int MAX_STORED_BYTES = 0x100001C;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int[] KEY_PART_A = new int[]{154, 201, 130, 72, 133, 36, 70, 188, 92, 95, 77, 188, 99, 174, 191, 251, 172, 110, 163, 251, 174, 61, 33, 17, 44, 166, 13, 129, 88, 198, 71, 73};
    private static final int[] KEY_PART_B = new int[]{13, 147, 41, 120, 156, 221, 48, 193, 248, 34, 249, 69, 83, 61, 35, 92, 18, 91, 80, 112, 173, 220, 137, 219, 214, 153, 248, 28, 68, 60, 18, 53};
    private static final SecretKeySpec KEY = new SecretKeySpec(SaveEnvelopeCodec.deriveKey(), "AES");

    public byte[] encode(Properties properties) {
        Objects.requireNonNull(properties, "properties");
        try {
            byte[] byArray = SaveEnvelopeCodec.serializeProperties(properties);
            byte[] byArray2 = SaveEnvelopeCodec.compress(byArray);
            if (byArray2.length > 0xFFFFF0) {
                throw new IllegalArgumentException("Compressed save payload is too large.");
            }
            byte[] byArray3 = new byte[12];
            RANDOM.nextBytes(byArray3);
            int n = byArray2.length + 16;
            byte[] byArray4 = SaveEnvelopeCodec.header(n);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(1, (Key)KEY, new GCMParameterSpec(128, byArray3));
            cipher.updateAAD(byArray4);
            byte[] byArray5 = cipher.doFinal(byArray2);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(byArray4.length + byArray3.length + byArray5.length);
            byteArrayOutputStream.write(byArray4);
            byteArrayOutputStream.write(byArray3);
            byteArrayOutputStream.write(byArray5);
            return byteArrayOutputStream.toByteArray();
        }
        catch (IOException | GeneralSecurityException exception) {
            throw new IllegalStateException("Could not encode encrypted save envelope.", exception);
        }
    }

    public Properties decode(byte[] byArray) {
        Objects.requireNonNull(byArray, "envelope");
        if (!this.isEncrypted(byArray)) {
            throw new IllegalArgumentException("Missing VQSV encrypted save header.");
        }
        if (byArray.length < 44) {
            throw new IllegalArgumentException("Encrypted save envelope is truncated.");
        }
        ByteBuffer byteBuffer = ByteBuffer.wrap(byArray, 0, 16);
        byte[] byArray2 = new byte[MAGIC.length];
        byteBuffer.get(byArray2);
        int n = Byte.toUnsignedInt(byteBuffer.get());
        int n2 = Byte.toUnsignedInt(byteBuffer.get());
        int n3 = Byte.toUnsignedInt(byteBuffer.get());
        int n4 = Byte.toUnsignedInt(byteBuffer.get());
        int n5 = byteBuffer.getInt();
        if (n != 1) {
            throw new IllegalArgumentException("Unsupported save envelope version " + n + ".");
        }
        if (n2 != 1 || n3 != 12 || n4 != 0) {
            throw new IllegalArgumentException("Invalid encrypted save envelope header.");
        }
        if (n5 < 16 || n5 > 0x1000000 || byArray.length != 16 + n3 + n5) {
            throw new IllegalArgumentException("Invalid encrypted save envelope length.");
        }
        byte[] byArray3 = Arrays.copyOfRange(byArray, 16, 16 + n3);
        byte[] byArray4 = Arrays.copyOfRange(byArray, 16 + n3, byArray.length);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(2, (Key)KEY, new GCMParameterSpec(128, byArray3));
            cipher.updateAAD(Arrays.copyOfRange(byArray, 0, 16));
            byte[] byArray5 = cipher.doFinal(byArray4);
            return SaveEnvelopeCodec.deserializeProperties(SaveEnvelopeCodec.decompress(byArray5));
        }
        catch (AEADBadTagException aEADBadTagException) {
            throw new IllegalArgumentException("Encrypted save authentication failed.", aEADBadTagException);
        }
        catch (IOException | GeneralSecurityException exception) {
            throw new IllegalArgumentException("Could not decode encrypted save.", exception);
        }
    }

    public Properties decodeCompatible(byte[] byArray) {
        Objects.requireNonNull(byArray, "storedBytes");
        if (this.isEncrypted(byArray)) {
            if (byArray.length > 0x100001C) {
                throw new IllegalArgumentException("Encrypted save payload is too large.");
            }
            if (byArray.length >= 48 && Byte.toUnsignedInt(byArray[8]) == 2) {
                return this.decodeWebEnvelope(byArray);
            }
            return this.decode(byArray);
        }
        if (byArray.length > 0x1000000) {
            throw new IllegalArgumentException("Legacy save payload is too large.");
        }
        try {
            return SaveEnvelopeCodec.deserializeProperties(byArray);
        }
        catch (IOException iOException) {
            throw new IllegalArgumentException("Could not decode legacy plaintext save.", iOException);
        }
    }

    private Properties decodeWebEnvelope(byte[] byArray) {
        if (byArray.length < 48) {
            throw new IllegalArgumentException("Web save envelope is truncated.");
        }
        ByteBuffer byteBuffer = ByteBuffer.wrap(byArray, 0, 16);
        byte[] byArray2 = new byte[MAGIC.length];
        byteBuffer.get(byArray2);
        int n = Byte.toUnsignedInt(byteBuffer.get());
        int n2 = Byte.toUnsignedInt(byteBuffer.get());
        int n3 = Byte.toUnsignedInt(byteBuffer.get());
        int n4 = Byte.toUnsignedInt(byteBuffer.get());
        int n5 = byteBuffer.getInt();
        if (n != 2 || n2 != 3 || n3 != 0 || n4 != 0 || n5 < 32 || n5 > 0x1000000 || byArray.length != 16 + n5) {
            throw new IllegalArgumentException("Unsupported web save envelope header.");
        }
        int n6 = byArray.length - 32;
        byte[] byArray3 = Arrays.copyOfRange(byArray, 16, n6);
        byte[] byArray4 = Arrays.copyOfRange(byArray, n6, byArray.length);
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(byArray, 0, 16);
            messageDigest.update(byArray3);
            if (!MessageDigest.isEqual(byArray4, messageDigest.digest())) {
                throw new IllegalArgumentException("Web save integrity check failed.");
            }
            return SaveEnvelopeCodec.deserializeProperties(SaveEnvelopeCodec.decompress(byArray3));
        }
        catch (IOException | NoSuchAlgorithmException exception) {
            throw new IllegalArgumentException("Could not decode web save envelope.", exception);
        }
    }

    public boolean isEncrypted(byte[] byArray) {
        if (byArray == null || byArray.length < MAGIC.length) {
            return false;
        }
        for (int i = 0; i < MAGIC.length; ++i) {
            if (byArray[i] == MAGIC[i]) continue;
            return false;
        }
        return true;
    }

    private static byte[] header(int n) {
        return ByteBuffer.allocate(16).put(MAGIC).put((byte)1).put((byte)1).put((byte)12).put((byte)0).putInt(n).array();
    }

    private static byte[] serializeProperties(Properties properties) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        properties.store(byteArrayOutputStream, "VQSV internal save payload");
        return byteArrayOutputStream.toByteArray();
    }

    private static Properties deserializeProperties(byte[] byArray) throws IOException {
        Properties properties = new Properties();
        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byArray);){
            properties.load(byteArrayInputStream);
        }
        return properties;
    }

    private static byte[] compress(byte[] byArray) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (GZIPOutputStream gZIPOutputStream = new GZIPOutputStream(byteArrayOutputStream);){
            gZIPOutputStream.write(byArray);
        }
        return byteArrayOutputStream.toByteArray();
    }

    private static byte[] decompress(byte[] byArray) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (GZIPInputStream gZIPInputStream = new GZIPInputStream(new ByteArrayInputStream(byArray));){
            int n;
            byte[] byArray2 = new byte[4096];
            while ((n = gZIPInputStream.read(byArray2)) >= 0) {
                if (byteArrayOutputStream.size() + n > 0x1000000) {
                    throw new IOException("Decompressed save payload is too large.");
                }
                byteArrayOutputStream.write(byArray2, 0, n);
            }
        }
        return byteArrayOutputStream.toByteArray();
    }

    private static byte[] deriveKey() {
        byte[] byArray = new byte[KEY_PART_A.length];
        for (int i = 0; i < byArray.length; ++i) {
            int n = (i * 11 + 7) % KEY_PART_B.length;
            byArray[i] = (byte)(KEY_PART_A[i] ^ KEY_PART_B[n] ^ i * 29 ^ 0xA7);
        }
        try {
            byte[] byArray2 = MessageDigest.getInstance("SHA-256").digest(byArray);
            return byArray2;
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 is unavailable.", noSuchAlgorithmException);
        }
        finally {
            Arrays.fill(byArray, (byte)0);
        }
    }
}

