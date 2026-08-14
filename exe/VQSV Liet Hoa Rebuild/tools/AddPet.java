/*
 * Tool doc lap, khong phu thuoc vqsv-liet-hoa-rebuild.jar.
 *
 * Them 1 pet moi (theo speciesId) vao roster trong save da ma hoa, luon 5 sao
 * (quality toi da - xem PetQuality.MAX), cap 50 (MAX_LEVEL - xem
 * PortableShopService.java / PetStatProfileOwner.java), trait "Khi luc cuong
 * trang" (+8% max HP, id=2 trong pet-traits/unified-pet-traits-v2/traits.csv -
 * 1 trong so it trait beneficial, hop le theo PetTraitRoller.requireValid()),
 * nature=2 (trung tinh, an toan, giong nature cua pet khoi dau chinh thuc bi
 * khoa hash trong ClientIntegrityGuard.java), 2 ky nang id 40/45 (dung lai
 * cap ky nang cua pet khoi dau chinh thuc, chac chan hop le).
 *
 * QUAN TRONG ve maxHpAtSave: theo PetSaveHpMigration.java, gia tri nay CHI
 * dung de tinh ty le hoi phuc HP khi load save (khong phai HP that duoc hien
 * thi - HP that luon duoc tinh lai tu dau qua ProfileMaxHpResolver dua tren
 * speciesId/level/quality/trait). Chi can > 0 la an toan (<=0 se nem
 * "Corrupted Pet save" khi load). Tool nay dat maxHpAtSave = currentHp de ty
 * le = 1 (100% mau) sau khi game tinh lai HP that.
 *
 * speciesId hop le: 0-273 (todi dau 0-99, rainbow-pets 100-201, v4-pets
 * 202-273 - xem GHI_CHU_MOD.md).
 *
 * Cach dung thu cong (java co san tren PATH):
 *   java -cp tools AddPet <speciesId> [duongDanFileSave]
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

public final class AddPet {

    // --- Cac hang so nay chep y nguyen tu vqsv.save.SaveEnvelopeCodec ---
    private static final byte[] MAGIC = {86, 81, 83, 86, 83, 65, 86, 69};
    private static final int[] KEY_PART_A = {154, 201, 130, 72, 133, 36, 70, 188, 92, 95, 77, 188, 99, 174, 191, 251, 172, 110, 163, 251, 174, 61, 33, 17, 44, 166, 13, 129, 88, 198, 71, 73};
    private static final int[] KEY_PART_B = {13, 147, 41, 120, 156, 221, 48, 193, 248, 34, 249, 69, 83, 61, 35, 92, 18, 91, 80, 112, 173, 220, 137, 219, 214, 153, 248, 28, 68, 60, 18, 53};
    private static final SecretKeySpec KEY = new SecretKeySpec(deriveKey(), "AES");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String SAVE_FILE_NAME = "vqsv_autosave.properties";

    // --- Gia tri co dinh cho pet moi - xem ghi chu dau file ---
    private static final int LEVEL = 50;
    private static final int QUALITY = 5;
    private static final int NATURE = 2;
    private static final int PHYSICAL_TRAIT_ID = 2;
    private static final int[] SKILL_IDS = {40, 45};
    private static final int[] SKILL_COOLDOWNS = {0, 0};
    private static final int PLACEHOLDER_HP = 1000;

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Dung: AddPet <speciesId> [duongDanFileSave]");
            System.exit(1);
            return;
        }
        int speciesId = Integer.parseInt(args[0].trim());
        if (speciesId < 0 || speciesId >= 274) {
            System.err.println("speciesId khong hop le: " + speciesId + " (phai trong khoang 0-273).");
            System.exit(1);
            return;
        }
        Path savePath = args.length > 1 ? Paths.get(args[1]) : defaultSavePath();

        if (!Files.isRegularFile(savePath)) {
            System.err.println("Khong tim thay file save: " + savePath);
            System.err.println("Mo game, choi/luu it nhat 1 lan de tao autosave, roi chay lai tool nay.");
            System.exit(1);
            return;
        }

        byte[] original = Files.readAllBytes(savePath);
        Properties props = decode(original);

        int count = (int) parseLongProp(props, "pet.count");
        int slot = count;
        String prefix = "pet." + count;

        props.setProperty(prefix + ".core", slot + "," + speciesId + "," + LEVEL + "," + QUALITY + "," + NATURE + ",0");
        props.setProperty(prefix + ".skills", join(SKILL_IDS));
        props.setProperty(prefix + ".cooldowns", join(SKILL_COOLDOWNS));
        props.setProperty(prefix + ".payload", join(petPayload(speciesId)));
        props.setProperty(prefix + ".maxHpAtSave", String.valueOf(PLACEHOLDER_HP));
        props.setProperty(prefix + ".physicalTraitId", String.valueOf(PHYSICAL_TRAIT_ID));
        props.setProperty(prefix + ".status.count", "0");
        props.setProperty(prefix + ".specialUse", "-1");
        props.setProperty("pet.count", String.valueOf(count + 1));

        Path backup = savePath.resolveSibling(savePath.getFileName().toString() + ".premod.bak");
        Files.write(backup, original, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        byte[] updatedBytes = encode(props);
        Path tmp = savePath.resolveSibling(savePath.getFileName().toString() + ".tmp");
        Files.write(tmp, updatedBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, savePath, StandardCopyOption.REPLACE_EXISTING);

        StringBuilder log = new StringBuilder();
        log.append("Da them pet: slot=").append(slot).append(" speciesId=").append(speciesId)
                .append(" level=").append(LEVEL).append(" quality=").append(QUALITY).append(" sao")
                .append(" nature=").append(NATURE).append(" trait=").append(PHYSICAL_TRAIT_ID)
                .append(" skills=").append(join(SKILL_IDS)).append(System.lineSeparator());
        log.append("Da cap nhat: ").append(savePath).append(System.lineSeparator());
        log.append("Ban goc truoc khi sua: ").append(backup).append(System.lineSeparator());

        System.out.print(log);
        Path checkFile = toolDir().resolve("pet-check.txt");
        Files.write(checkFile, log.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    // payload dung dinh dang petPayload() trong vqsv.save.SavePropertiesCodec:
    // [speciesId, level, heldEquipmentId, battleSideFlag, quality, nature,
    //  currentHp, experience, visualSpriteId, soKyNang, ...skillIds, ...cooldowns]
    private static int[] petPayload(int speciesId) {
        int n = SKILL_IDS.length;
        int[] payload = new int[10 + n * 2];
        payload[0] = speciesId;
        payload[1] = LEVEL;
        payload[2] = -1; // heldEquipmentId: khong trang bi gi
        payload[3] = 0;  // battleSideFlag
        payload[4] = QUALITY;
        payload[5] = NATURE;
        payload[6] = PLACEHOLDER_HP; // currentHp = maxHpAtSave -> ty le 100% mau
        payload[7] = 0;  // experience
        payload[8] = 0;  // visualSpriteId
        payload[9] = n;
        for (int i = 0; i < n; i++) {
            payload[10 + i] = SKILL_IDS[i];
            payload[10 + n + i] = SKILL_COOLDOWNS[i];
        }
        return payload;
    }

    private static String join(int[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(values[i]);
        }
        return sb.toString();
    }

    private static long parseLongProp(Properties props, String key) {
        try {
            return Long.parseLong(props.getProperty(key, "0").trim());
        } catch (RuntimeException e) {
            return 0L;
        }
    }

    private static Path toolDir() throws Exception {
        Path location = Paths.get(AddPet.class.getProtectionDomain().getCodeSource().getLocation().toURI());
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
