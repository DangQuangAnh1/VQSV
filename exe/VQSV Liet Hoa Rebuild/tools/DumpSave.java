/*
 * Tool doc lap, khong phu thuoc vqsv-liet-hoa-rebuild.jar.
 *
 * CHI DOC, khong sua gi ca. Giai ma toan bo file save (dinh dang AES-GCM cua
 * vqsv.save.SaveEnvelopeCodec, logic chep lai y nguyen tu AddCurrency.java)
 * va ghi ra 1 file text thuong (khong ma hoa) de xem bang text editor.
 *
 * Cach dung thu cong (java co san tren PATH):
 *   java -cp tools DumpSave [duongDanFileSave] [duongDanFileOutput]
 */
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.zip.GZIPInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class DumpSave {

    // --- Cac hang so nay chep y nguyen tu vqsv.save.SaveEnvelopeCodec ---
    private static final byte[] MAGIC = {86, 81, 83, 86, 83, 65, 86, 69};
    private static final int[] KEY_PART_A = {154, 201, 130, 72, 133, 36, 70, 188, 92, 95, 77, 188, 99, 174, 191, 251, 172, 110, 163, 251, 174, 61, 33, 17, 44, 166, 13, 129, 88, 198, 71, 73};
    private static final int[] KEY_PART_B = {13, 147, 41, 120, 156, 221, 48, 193, 248, 34, 249, 69, 83, 61, 35, 92, 18, 91, 80, 112, 173, 220, 137, 219, 214, 153, 248, 28, 68, 60, 18, 53};
    private static final SecretKeySpec KEY = new SecretKeySpec(deriveKey(), "AES");
    private static final String SAVE_FILE_NAME = "vqsv_autosave.properties";

    public static void main(String[] args) throws Exception {
        Path savePath = args.length > 0 ? Paths.get(args[0]) : defaultSavePath();
        Path outPath = args.length > 1 ? Paths.get(args[1]) : toolDir().resolve("save-decoded.txt");

        if (!Files.isRegularFile(savePath)) {
            System.err.println("Khong tim thay file save: " + savePath);
            System.exit(1);
            return;
        }

        Properties props = decode(Files.readAllBytes(savePath));

        List<String> keys = new ArrayList<>();
        for (Object k : props.keySet()) {
            keys.add((String) k);
        }
        Collections.sort(keys);

        StringBuilder out = new StringBuilder();
        out.append("# Giai ma tu: ").append(savePath).append(System.lineSeparator());
        out.append("# CHI DE XEM - sua file nay khong anh huong save that.").append(System.lineSeparator());
        out.append(System.lineSeparator());
        for (String key : keys) {
            out.append(key).append(" = ").append(props.getProperty(key)).append(System.lineSeparator());
        }

        Files.write(outPath, out.toString().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        System.out.println("Da giai ma " + keys.size() + " property -> " + outPath);
    }

    private static Path toolDir() throws Exception {
        Path location = Paths.get(DumpSave.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        return Files.isDirectory(location) ? location : location.getParent();
    }

    private static Path defaultSavePath() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.trim().isEmpty()) {
            return Paths.get(appData, "VQSV Liet Hoa Rebuild", "save", SAVE_FILE_NAME);
        }
        return Paths.get(System.getProperty("user.home", "."), ".vqsv-liet-hoa-rebuild", "save", SAVE_FILE_NAME);
    }

    // ---------------------------------------------------------------------
    // Tu day xuong: chep nguyen logic giai ma tu SaveEnvelopeCodec
    // (dinh dang VQSV-SAVE-BIN-V1: header 16 byte + nonce 12 byte + AES/GCM).
    // ---------------------------------------------------------------------

    private static Properties decode(byte[] envelope) {
        if (!isEncrypted(envelope)) {
            throw new IllegalArgumentException("File save khong dung dinh dang ma hoa VQSV da biet (khong co magic header).");
        }
        if (envelope.length < 44) {
            throw new IllegalArgumentException("File save bi cat ngan / hong.");
        }
        ByteBuffer header = ByteBuffer.wrap(envelope, 0, 16);
        byte[] magic = new byte[MAGIC.length];
        header.get(magic);
        int version = Byte.toUnsignedInt(header.get());
        int flags = Byte.toUnsignedInt(header.get());
        int nonceLen = Byte.toUnsignedInt(header.get());
        int reserved = Byte.toUnsignedInt(header.get());
        int payloadLen = header.getInt();
        if (version != 1) {
            throw new IllegalArgumentException("Phien ban envelope khong ho tro: " + version);
        }
        if (flags != 1 || nonceLen != 12 || reserved != 0) {
            throw new IllegalArgumentException("Header envelope khong hop le.");
        }
        if (payloadLen < 16 || payloadLen > 0x1000000 || envelope.length != 16 + nonceLen + payloadLen) {
            throw new IllegalArgumentException("Do dai envelope khong hop le.");
        }
        byte[] nonce = Arrays.copyOfRange(envelope, 16, 16 + nonceLen);
        byte[] ciphertext = Arrays.copyOfRange(envelope, 16 + nonceLen, envelope.length);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, (Key) KEY, new GCMParameterSpec(128, nonce));
            cipher.updateAAD(Arrays.copyOfRange(envelope, 0, 16));
            byte[] plain = cipher.doFinal(ciphertext);
            return deserializeProperties(decompress(plain));
        } catch (AEADBadTagException e) {
            throw new IllegalArgumentException("Xac thuc save that bai (sai key hoac file bi sua bang tay khong dung dinh dang).", e);
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalArgumentException("Khong giai ma duoc save.", e);
        }
    }

    private static boolean isEncrypted(byte[] data) {
        if (data == null || data.length < MAGIC.length) return false;
        for (int i = 0; i < MAGIC.length; i++) {
            if (data[i] != MAGIC[i]) return false;
        }
        return true;
    }

    private static Properties deserializeProperties(byte[] data) throws IOException {
        Properties props = new Properties();
        try (ByteArrayInputStream in = new ByteArrayInputStream(data)) {
            props.load(in);
        }
        return props;
    }

    private static byte[] decompress(byte[] data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(data))) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = gz.read(buf)) >= 0) {
                if (out.size() + n > 0x1000000) {
                    throw new IOException("Save sau khi giai nen qua lon.");
                }
                out.write(buf, 0, n);
            }
        }
        return out.toByteArray();
    }

    private static byte[] deriveKey() {
        byte[] mixed = new byte[KEY_PART_A.length];
        for (int i = 0; i < mixed.length; i++) {
            int j = (i * 11 + 7) % KEY_PART_B.length;
            mixed[i] = (byte) (KEY_PART_A[i] ^ KEY_PART_B[j] ^ (i * 29) ^ 0xA7);
        }
        try {
            return MessageDigest.getInstance("SHA-256").digest(mixed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 khong ho tro tren may nay.", e);
        } finally {
            Arrays.fill(mixed, (byte) 0);
        }
    }
}
