/*
 * Tool doc lap, khong phu thuoc vqsv-liet-hoa-rebuild.jar.
 *
 * Cong them so luong cho toan bo 18 item loai BAG (bong bat, thuoc hoi phuc,
 * item nhiem vu/kham pha - xem GHI_CHU_MOD.md muc 5) vao file save da ma hoa
 * cua game, roi ghi lai dung dinh dang AES-GCM ma vqsv.save.SaveEnvelopeCodec
 * dang dung (logic ma hoa chep lai y nguyen tu AddCurrency.java).
 *
 * Dinh dang property "bag.<i>" chep dung theo vqsv.save.SavePropertiesCodec
 * (writeBag/readBag): "id,count,bagChannel,keepAtZero". Cac item BAG deu dung
 * bagChannel=0 (xem VqsvSourceOps.sourceItem()).
 *
 * Cach dung thu cong (java co san tren PATH):
 *   java -cp tools AddItems [soLuongCongThem] [duongDanFileSave]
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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AddItems {

    // --- Cac hang so nay chep y nguyen tu vqsv.save.SaveEnvelopeCodec ---
    private static final byte[] MAGIC = {86, 81, 83, 86, 83, 65, 86, 69};
    private static final int[] KEY_PART_A = {154, 201, 130, 72, 133, 36, 70, 188, 92, 95, 77, 188, 99, 174, 191, 251, 172, 110, 163, 251, 174, 61, 33, 17, 44, 166, 13, 129, 88, 198, 71, 73};
    private static final int[] KEY_PART_B = {13, 147, 41, 120, 156, 221, 48, 193, 248, 34, 249, 69, 83, 61, 35, 92, 18, 91, 80, 112, 173, 220, 137, 219, 214, 153, 248, 28, 68, 60, 18, 53};
    private static final SecretKeySpec KEY = new SecretKeySpec(deriveKey(), "AES");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String SAVE_FILE_NAME = "vqsv_autosave.properties";

    // id -> ten (chi de in log). Toan bo item inventory_kind=BAG trong items.tsv.
    private static final Map<Integer, String> BAG_ITEMS = new LinkedHashMap<>();
    static {
        BAG_ITEMS.put(0, "Tat Trung Cau");
        BAG_ITEMS.put(1, "Phong an cau");
        BAG_ITEMS.put(2, "Cao cap cau");
        BAG_ITEMS.put(3, "Dai su cau");
        BAG_ITEMS.put(4, "Banh Sandwich");
        BAG_ITEMS.put(5, "Chocolate");
        BAG_ITEMS.put(6, "Nang luong Thach");
        BAG_ITEMS.put(7, "Tu Nang Thach");
        BAG_ITEMS.put(8, "Khoi phuc te");
        BAG_ITEMS.put(9, "Sieu nang te");
        BAG_ITEMS.put(10, "Van nang duoc");
        BAG_ITEMS.put(11, "Sinh menh thach");
        BAG_ITEMS.put(12, "Linh Hon Thach");
        BAG_ITEMS.put(13, "Ti quai han");
        BAG_ITEMS.put(14, "Gia toc duoc");
        BAG_ITEMS.put(4031, "Tri het chi tam");
        BAG_ITEMS.put(4032, "Bao ruong");
        BAG_ITEMS.put(4033, "Cai chia khoa");
    }

    private static final class BagEntry {
        int count;
        int bagChannel;
        boolean keepAtZero;
        BagEntry(int count, int bagChannel, boolean keepAtZero) {
            this.count = count;
            this.bagChannel = bagChannel;
            this.keepAtZero = keepAtZero;
        }
    }

    public static void main(String[] args) throws Exception {
        long delta = args.length > 0 ? Long.parseLong(args[0]) : 100L;
        Path savePath = args.length > 1 ? Paths.get(args[1]) : defaultSavePath();

        if (!Files.isRegularFile(savePath)) {
            System.err.println("Khong tim thay file save: " + savePath);
            System.err.println("Mo game, choi/luu it nhat 1 lan de tao autosave, roi chay lai tool nay.");
            System.exit(1);
            return;
        }

        byte[] original = Files.readAllBytes(savePath);
        Properties props = decode(original);

        StringBuilder log = new StringBuilder();
        Map<Integer, BagEntry> bag = readBag(props);
        for (Map.Entry<Integer, String> item : BAG_ITEMS.entrySet()) {
            int id = item.getKey();
            BagEntry entry = bag.get(id);
            if (entry == null) {
                entry = new BagEntry(0, 0, false);
                bag.put(id, entry);
            }
            long updated = clamp(entry.count + delta);
            log.append(item.getValue()).append(" (id=").append(id).append("): ")
                    .append(entry.count).append(" -> ").append(updated).append(System.lineSeparator());
            entry.count = (int) updated;
        }
        writeBag(props, bag);

        Path backup = savePath.resolveSibling(savePath.getFileName().toString() + ".premod.bak");
        Files.write(backup, original, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        byte[] updatedBytes = encode(props);
        Path tmp = savePath.resolveSibling(savePath.getFileName().toString() + ".tmp");
        Files.write(tmp, updatedBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, savePath, StandardCopyOption.REPLACE_EXISTING);

        log.append("Da cap nhat: ").append(savePath).append(System.lineSeparator());
        log.append("Ban goc truoc khi sua: ").append(backup).append(System.lineSeparator());

        System.out.print(log);
        Path checkFile = toolDir().resolve("item-check.txt");
        Files.write(checkFile, log.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static Path toolDir() throws Exception {
        Path location = Paths.get(AddItems.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        return Files.isDirectory(location) ? location : location.getParent();
    }

    // --- Dinh dang "bag.*" chep dung theo vqsv.save.SavePropertiesCodec ---

    private static Map<Integer, BagEntry> readBag(Properties props) {
        LinkedHashMap<Integer, BagEntry> bag = new LinkedHashMap<>();
        int count = (int) parseLongProp(props, "bag.count");
        for (int i = 0; i < count; i++) {
            String raw = props.getProperty("bag." + i, "");
            String[] parts = raw.split(",");
            if (parts.length < 4) continue;
            try {
                int id = Integer.parseInt(parts[0].trim());
                int itemCount = Integer.parseInt(parts[1].trim());
                int bagChannel = Integer.parseInt(parts[2].trim());
                boolean keepAtZero = Integer.parseInt(parts[3].trim()) != 0;
                bag.put(id, new BagEntry(itemCount, bagChannel, keepAtZero));
            } catch (NumberFormatException e) {
                // bo qua dong hong, khong lam gian doan cac dong con lai
            }
        }
        return bag;
    }

    private static void writeBag(Properties props, Map<Integer, BagEntry> bag) {
        int oldCount = (int) parseLongProp(props, "bag.count");
        for (int i = 0; i < oldCount; i++) {
            props.remove("bag." + i);
        }
        props.setProperty("bag.count", String.valueOf(bag.size()));
        int i = 0;
        for (Map.Entry<Integer, BagEntry> e : bag.entrySet()) {
            BagEntry v = e.getValue();
            props.setProperty("bag." + i, e.getKey() + "," + v.count + "," + v.bagChannel + "," + (v.keepAtZero ? "1" : "0"));
            i++;
        }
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
