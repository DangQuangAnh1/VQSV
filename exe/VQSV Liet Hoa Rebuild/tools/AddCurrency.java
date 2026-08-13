/*
 * Tool doc lap, khong phu thuoc vqsv-liet-hoa-rebuild.jar.
 *
 * Moi lan chay: cong them tien (sourceMoney) va huy hieu/huy chuong (sourceBadges)
 * vao file save da ma hoa cua game, roi ghi lai dung dinh dang AES-GCM ma
 * vqsv.save.SaveEnvelopeCodec dang dung (logic ma hoa duoc chep lai y nguyen
 * o day de tool nay chay doc lap, khong can classpath toi jar goc).
 *
 * Cach dung (Windows, dung ban Java dong goi san trong runtime\bin):
 *   add_currency.bat
 *   add_currency.bat 500000 5000        (tuy chinh so tien / so huy hieu cong them)
 *   add_currency.bat 500000 5000 "C:\duong\dan\vqsv_autosave.properties"
 *
 * Cach dung thu cong (java co san tren PATH):
 *   java -cp tools AddCurrency [moneyDelta] [badgeDelta] [duongDanFileSave]
 */
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Properties;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AddCurrency {

    // --- Cac hang so nay chep y nguyen tu vqsv.save.SaveEnvelopeCodec ---
    private static final byte[] MAGIC = {86, 81, 83, 86, 83, 65, 86, 69};
    private static final int[] KEY_PART_A = {154, 201, 130, 72, 133, 36, 70, 188, 92, 95, 77, 188, 99, 174, 191, 251, 172, 110, 163, 251, 174, 61, 33, 17, 44, 166, 13, 129, 88, 198, 71, 73};
    private static final int[] KEY_PART_B = {13, 147, 41, 120, 156, 221, 48, 193, 248, 34, 249, 69, 83, 61, 35, 92, 18, 91, 80, 112, 173, 220, 137, 219, 214, 153, 248, 28, 68, 60, 18, 53};
    private static final SecretKeySpec KEY = new SecretKeySpec(deriveKey(), "AES");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String SAVE_FILE_NAME = "vqsv_autosave.properties";

    public static void main(String[] args) throws Exception {
        long moneyDelta = args.length > 0 ? Long.parseLong(args[0]) : 1_000_000L;
        long badgeDelta = args.length > 1 ? Long.parseLong(args[1]) : 10_000L;
        Path savePath = args.length > 2 ? Paths.get(args[2]) : defaultSavePath();

        if (!Files.isRegularFile(savePath)) {
            System.err.println("Khong tim thay file save: " + savePath);
            System.err.println("Mo game, choi/luu it nhat 1 lan de tao autosave, roi chay lai tool nay.");
            System.exit(1);
            return;
        }

        byte[] original = Files.readAllBytes(savePath);
        Properties props = decode(original);

        long money = clamp(parseLongProp(props, "sourceMoney") + moneyDelta);
        long badges = clamp(parseLongProp(props, "sourceBadges") + badgeDelta);
        props.setProperty("sourceMoney", String.valueOf(money));
        props.setProperty("sourceBadges", String.valueOf(badges));

        Path backup = savePath.resolveSibling(savePath.getFileName().toString() + ".premod.bak");
        Files.write(backup, original, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        byte[] updated = encode(props);
        Path tmp = savePath.resolveSibling(savePath.getFileName().toString() + ".tmp");
        Files.write(tmp, updated, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, savePath, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Da cap nhat: " + savePath);
        System.out.println("Money:  +" + moneyDelta + " -> " + money);
        System.out.println("HuyHieu:+" + badgeDelta + " -> " + badges);
        System.out.println("Ban goc truoc khi sua: " + backup);
    }

    private static long parseLongProp(Properties props, String key) {
        try {
            return Long.parseLong(props.getProperty(key, "0").trim());
        } catch (RuntimeException e) {
            return 0L;
        }
    }

    private static long clamp(long value) {
        if (value < 0L) return 0L;
        if (value > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        return value;
    }

    private static Path defaultSavePath() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.trim().isEmpty()) {
            return Paths.get(appData, "VQSV Liet Hoa Rebuild", "save", SAVE_FILE_NAME);
        }
        return Paths.get(System.getProperty("user.home", "."), ".vqsv-liet-hoa-rebuild", "save", SAVE_FILE_NAME);
    }

    // ---------------------------------------------------------------------
    // Tu day xuong: chep nguyen logic ma hoa/giai ma tu SaveEnvelopeCodec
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

    private static byte[] encode(Properties props) {
        try {
            byte[] serialized = serializeProperties(props);
            byte[] compressed = compress(serialized);
            if (compressed.length > 0xFFFFF0) {
                throw new IllegalArgumentException("Save qua lon sau khi nen.");
            }
            byte[] nonce = new byte[12];
            RANDOM.nextBytes(nonce);
            int payloadLen = compressed.length + 16;
            byte[] header = header(payloadLen);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, (Key) KEY, new GCMParameterSpec(128, nonce));
            cipher.updateAAD(header);
            byte[] ciphertext = cipher.doFinal(compressed);
            ByteArrayOutputStream out = new ByteArrayOutputStream(header.length + nonce.length + ciphertext.length);
            out.write(header);
            out.write(nonce);
            out.write(ciphertext);
            return out.toByteArray();
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("Khong ma hoa duoc save.", e);
        }
    }

    private static boolean isEncrypted(byte[] data) {
        if (data == null || data.length < MAGIC.length) return false;
        for (int i = 0; i < MAGIC.length; i++) {
            if (data[i] != MAGIC[i]) return false;
        }
        return true;
    }

    private static byte[] header(int payloadLen) {
        return ByteBuffer.allocate(16).put(MAGIC).put((byte) 1).put((byte) 1).put((byte) 12).put((byte) 0).putInt(payloadLen).array();
    }

    private static byte[] serializeProperties(Properties props) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        props.store(out, "VQSV internal save payload");
        return out.toByteArray();
    }

    private static Properties deserializeProperties(byte[] data) throws IOException {
        Properties props = new Properties();
        try (ByteArrayInputStream in = new ByteArrayInputStream(data)) {
            props.load(in);
        }
        return props;
    }

    private static byte[] compress(byte[] data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
            gz.write(data);
        }
        return out.toByteArray();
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
