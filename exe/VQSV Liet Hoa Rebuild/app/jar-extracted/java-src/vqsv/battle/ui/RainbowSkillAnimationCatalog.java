/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import javax.imageio.ImageIO;
import vqsv.render.AnimationTiming;

public final class RainbowSkillAnimationCatalog {
    public static final int GROUP_COUNT = 6;
    public static final int VQSV4_GROUP_BASE = 6;
    public static final int VQSV4_SKILL_COUNT = 33;
    public static final int VQSV4_GROUP_LIMIT = 39;
    public static final int SOURCE_TICK_MS = 60;
    private static final RainbowSkillAnimationCatalog INSTANCE = new RainbowSkillAnimationCatalog();
    private final Map<Integer, Group> groups = new HashMap<Integer, Group>();
    private final Map<Integer, Vqsv4Animation> vqsv4Animations = new HashMap<Integer, Vqsv4Animation>();

    private RainbowSkillAnimationCatalog() {
    }

    public static RainbowSkillAnimationCatalog instance() {
        return INSTANCE;
    }

    public Descriptor descriptor(String string) {
        int n = RainbowSkillAnimationCatalog.sourceSkillId(string, "CV-SKILL-");
        if (n >= 0 && n <= 32) {
            if (n == 32) {
                Vqsv4Animation vqsv4Animation = this.vqsv4Animation(6 + n);
                return new Descriptor(string, n, vqsv4Animation.groupId, vqsv4Animation.sourceAnimationId, vqsv4Animation.frameCount, vqsv4Animation.totalTicks(), true);
            }
            int n2 = Math.min(5, n / 5);
            int n3 = n2 == 5 ? n - 25 : n % 5;
            Group group = this.group(n2);
            if (n3 < 0 || n3 >= group.animationCount()) {
                return null;
            }
            return new Descriptor(string, n, n2, n3, group.frameCount(n3), group.totalTicks(n3), false);
        }
        n = RainbowSkillAnimationCatalog.sourceSkillId(string, "V4-SKILL-");
        if (n < 0 || n >= 33) {
            return null;
        }
        Vqsv4Animation vqsv4Animation = this.vqsv4Animation(6 + n);
        return new Descriptor(string, n, vqsv4Animation.groupId, vqsv4Animation.sourceAnimationId, vqsv4Animation.frameCount, vqsv4Animation.totalTicks(), true);
    }

    public synchronized Group group(int n) {
        if (n < 0 || n >= 6) {
            throw new IllegalArgumentException("Invalid C\u1ea7u V\u1ed3ng animation group " + n);
        }
        Group group = this.groups.get(n);
        if (group != null) {
            return group;
        }
        Group group2 = RainbowSkillAnimationCatalog.load(n);
        this.groups.put(n, group2);
        return group2;
    }

    public synchronized Vqsv4Animation vqsv4Animation(int n) {
        if (n < 6 || n >= 39) {
            throw new IllegalArgumentException("Invalid VQSV4 animation group " + n);
        }
        Vqsv4Animation vqsv4Animation = this.vqsv4Animations.get(n);
        if (vqsv4Animation != null) {
            return vqsv4Animation;
        }
        Vqsv4Animation vqsv4Animation2 = RainbowSkillAnimationCatalog.loadVqsv4(n - 6);
        this.vqsv4Animations.put(n, vqsv4Animation2);
        return vqsv4Animation2;
    }

    public static String pngResource(int n) {
        return "/vqsv/status/rainbow/battle/s" + n + ".png";
    }

    public static String dataResource(int n) {
        return "/vqsv/status/rainbow/battle/s" + n + ".data";
    }

    public static String vqsv4PngResource(int n) {
        return "/vqsv/status/vqsv4/skill-animations/" + n + ".png";
    }

    public static String vqsv4PropertiesResource(int n) {
        return "/vqsv/status/vqsv4/skill-animations/" + n + ".properties";
    }

    private static int sourceSkillId(String string, String string2) {
        if (string == null || !string.startsWith(string2)) {
            return -1;
        }
        try {
            return Integer.parseInt(string.substring(string2.length()));
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static Vqsv4Animation loadVqsv4(int n) {
        String string = RainbowSkillAnimationCatalog.vqsv4PngResource(n);
        String string2 = RainbowSkillAnimationCatalog.vqsv4PropertiesResource(n);
        try (InputStream inputStream = RainbowSkillAnimationCatalog.class.getResourceAsStream(string);){
            Vqsv4Animation vqsv4Animation;
            block16: {
                InputStream inputStream2 = RainbowSkillAnimationCatalog.class.getResourceAsStream(string2);
                try {
                    if (inputStream == null || inputStream2 == null) {
                        throw new IllegalStateException("Missing VQSV4 animation asset for Skill " + n);
                    }
                    BufferedImage bufferedImage = ImageIO.read(inputStream);
                    if (bufferedImage == null) {
                        throw new IllegalStateException("Invalid VQSV4 animation PNG for Skill " + n);
                    }
                    Properties properties = new Properties();
                    properties.load(new InputStreamReader(inputStream2, StandardCharsets.UTF_8));
                    vqsv4Animation = new Vqsv4Animation(n, bufferedImage, properties);
                    if (inputStream2 == null) break block16;
                }
                catch (Throwable throwable) {
                    if (inputStream2 != null) {
                        try {
                            inputStream2.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                inputStream2.close();
            }
            return vqsv4Animation;
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load VQSV4 animation for Skill " + n, iOException);
        }
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static Group load(int n) {
        try (InputStream inputStream = RainbowSkillAnimationCatalog.class.getResourceAsStream(RainbowSkillAnimationCatalog.pngResource(n));){
            Group group;
            block19: {
                InputStream inputStream2 = RainbowSkillAnimationCatalog.class.getResourceAsStream(RainbowSkillAnimationCatalog.dataResource(n));
                try {
                    if (inputStream == null || inputStream2 == null) {
                        throw new IllegalStateException("Missing C\u1ea7u V\u1ed3ng animation asset group " + n);
                    }
                    BufferedImage bufferedImage = ImageIO.read(inputStream);
                    if (bufferedImage == null) {
                        throw new IllegalStateException("Invalid C\u1ea7u V\u1ed3ng animation PNG group " + n);
                    }
                    byte[] byArray = RainbowSkillAnimationCatalog.readAll(inputStream2);
                    if (byArray.length < 2) {
                        throw new IllegalStateException("Truncated C\u1ea7u V\u1ed3ng animation DATA group " + n);
                    }
                    int n2 = (byArray[0] & 0xFF) << 8 | byArray[1] & 0xFF;
                    if (n2 != byArray.length - 2) {
                        throw new IllegalStateException("C\u1ea7u V\u1ed3ng DATA envelope mismatch for group " + n);
                    }
                    Cursor cursor = new Cursor(byArray, 2);
                    short[][] sArray = cursor.matrix();
                    short[][][] sArray2 = cursor.matrix3();
                    short[][][] sArray3 = cursor.matrix3();
                    if (cursor.position != byArray.length) {
                        throw new IllegalStateException("Unread C\u1ea7u V\u1ed3ng DATA bytes for group " + n);
                    }
                    group = new Group(n, bufferedImage, sArray, sArray2, sArray3);
                    if (inputStream2 == null) break block19;
                }
                catch (Throwable throwable) {
                    if (inputStream2 != null) {
                        try {
                            inputStream2.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                inputStream2.close();
            }
            return group;
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load C\u1ea7u V\u1ed3ng animation group " + n, iOException);
        }
    }

    private static byte[] readAll(InputStream inputStream) throws IOException {
        int n;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] byArray = new byte[4096];
        while ((n = inputStream.read(byArray)) >= 0) {
            byteArrayOutputStream.write(byArray, 0, n);
        }
        return byteArrayOutputStream.toByteArray();
    }

    public static final class Vqsv4Animation {
        public final String stableSkillKey;
        public final int sourceSkillId;
        public final int groupId;
        public final int sourceAtlasGroup;
        public final int sourceAnimationId;
        public final BufferedImage image;
        public final int frameCount;
        public final int frameWidth;
        public final int frameHeight;
        public final String anchor;
        public final int anchorX;
        public final int anchorY;
        public final int originX;
        public final int originY;
        public final int globalTransform;
        public final String timelineMode;
        public final String sourceProvenance;
        public final String presentationProvenance;
        public final String sourceJarSha256;
        public final String sourceWebpSha256;
        public final String pngSha256;
        private final int[] durationTicks;

        private Vqsv4Animation(int n, BufferedImage bufferedImage, Properties properties) {
            this.stableSkillKey = Vqsv4Animation.required(properties, "stable_key");
            this.sourceSkillId = Vqsv4Animation.integer(properties, "source_skill_id");
            this.groupId = 6 + this.sourceSkillId;
            this.sourceAtlasGroup = Vqsv4Animation.integer(properties, "source_atlas_group");
            this.sourceAnimationId = Vqsv4Animation.integer(properties, "source_animation_id");
            this.image = bufferedImage;
            this.frameCount = Vqsv4Animation.integer(properties, "frame_count");
            this.frameWidth = Vqsv4Animation.integer(properties, "frame_width");
            this.frameHeight = Vqsv4Animation.integer(properties, "frame_height");
            this.durationTicks = AnimationTiming.scaleTicks(Vqsv4Animation.integers(properties, "duration_ticks"), 60);
            this.anchor = Vqsv4Animation.required(properties, "anchor");
            this.anchorX = Vqsv4Animation.integer(properties, "anchor_x");
            this.anchorY = Vqsv4Animation.integer(properties, "anchor_y");
            this.originX = Vqsv4Animation.integer(properties, "origin_x");
            this.originY = Vqsv4Animation.integer(properties, "origin_y");
            this.globalTransform = Vqsv4Animation.integer(properties, "global_transform");
            this.timelineMode = Vqsv4Animation.required(properties, "timeline_mode");
            this.sourceProvenance = Vqsv4Animation.required(properties, "source_provenance");
            this.presentationProvenance = Vqsv4Animation.required(properties, "presentation_provenance");
            this.sourceJarSha256 = Vqsv4Animation.required(properties, "source_jar_sha256");
            this.sourceWebpSha256 = Vqsv4Animation.required(properties, "source_webp_sha256");
            this.pngSha256 = Vqsv4Animation.required(properties, "png_sha256");
            this.validate(n);
        }

        public int durationTicksAt(int n) {
            if (n < 0 || n >= this.durationTicks.length) {
                throw new IllegalArgumentException("Invalid VQSV4 animation frame " + n);
            }
            return this.durationTicks[n];
        }

        public int[] durationTicks() {
            return Arrays.copyOf(this.durationTicks, this.durationTicks.length);
        }

        public int totalTicks() {
            int n = 0;
            for (int n2 : this.durationTicks) {
                n += n2;
            }
            return n;
        }

        public BufferedImage frame(int n) {
            if (n < 0 || n >= this.frameCount) {
                throw new IllegalArgumentException("Invalid VQSV4 animation frame " + n);
            }
            return this.image.getSubimage(0, n * this.frameHeight, this.frameWidth, this.frameHeight);
        }

        public boolean anchoredToCaster() {
            return "caster".equals(this.anchor);
        }

        private void validate(int n) {
            String string = String.format("V4-SKILL-%02d", n);
            if (!(this.sourceSkillId == n && string.equals(this.stableSkillKey) && this.frameCount > 0 && this.frameWidth > 0 && this.frameHeight > 0 && this.durationTicks.length == this.frameCount && this.image.getWidth() == this.frameWidth && this.image.getHeight() == this.frameHeight * this.frameCount && this.sourceAtlasGroup >= 0 && this.sourceAtlasGroup < 6 && this.sourceAnimationId >= 0 && this.globalTransform >= 0 && this.globalTransform <= 7 && ("caster".equals(this.anchor) || "opponent".equals(this.anchor)) && "concurrent_caster_action".equals(this.timelineMode) && "decoded_source".equals(this.sourceProvenance) && "unified_design".equals(this.presentationProvenance) && this.sourceJarSha256.length() == 64 && this.sourceWebpSha256.length() == 64 && this.pngSha256.length() == 64)) {
                throw new IllegalStateException("Invalid VQSV4 animation contract for Skill " + n);
            }
            for (int n2 : this.durationTicks) {
                if (n2 > 0) continue;
                throw new IllegalStateException("Invalid VQSV4 frame duration for Skill " + n);
            }
        }

        private static String required(Properties properties, String string) {
            String string2 = properties.getProperty(string, "").trim();
            if (string2.isEmpty()) {
                throw new IllegalStateException("Missing VQSV4 animation property " + string);
            }
            return string2;
        }

        private static int integer(Properties properties, String string) {
            return Integer.parseInt(Vqsv4Animation.required(properties, string));
        }

        private static int[] integers(Properties properties, String string) {
            String[] stringArray = Vqsv4Animation.required(properties, string).split(",");
            int[] nArray = new int[stringArray.length];
            for (int i = 0; i < stringArray.length; ++i) {
                nArray[i] = Integer.parseInt(stringArray[i].trim());
            }
            return nArray;
        }
    }

    public static final class Descriptor {
        public final String stableSkillKey;
        public final int sourceSkillId;
        public final int groupId;
        public final int animationId;
        public final int frameCount;
        public final int totalTicks;
        public final boolean vqsv4;

        private Descriptor(String string, int n, int n2, int n3, int n4, int n5, boolean bl) {
            this.stableSkillKey = string;
            this.sourceSkillId = n;
            this.groupId = n2;
            this.animationId = n3;
            this.frameCount = n4;
            this.totalTicks = n5;
            this.vqsv4 = bl;
        }
    }

    public static final class Group {
        public final int groupId;
        public final BufferedImage image;
        private final short[][] frames;
        private final short[][][] cells;
        private final short[][][] animations;

        private Group(int n, BufferedImage bufferedImage, short[][] sArray, short[][][] sArray2, short[][][] sArray3) {
            this.groupId = n;
            this.image = bufferedImage;
            this.frames = sArray;
            this.cells = sArray2;
            this.animations = sArray3;
            this.validate();
        }

        public int sourceFrameCount() {
            return this.frames.length;
        }

        public int cellCount() {
            return this.cells.length;
        }

        public int animationCount() {
            return this.animations.length;
        }

        public int frameCount(int n) {
            return this.animation(n).length;
        }

        public int cellIdAt(int n, int n2) {
            return this.animationFrame(n, n2)[0];
        }

        public int durationTicksAt(int n, int n2) {
            return this.animationFrame(n, n2)[1];
        }

        public int totalTicks(int n) {
            int n2 = 0;
            for (int i = 0; i < this.frameCount(n); ++i) {
                n2 += this.durationTicksAt(n, i);
            }
            return n2;
        }

        public int[] frameRegion(int n) {
            if (n < 0 || n >= this.frames.length || this.frames[n].length < 4) {
                return null;
            }
            return new int[]{this.frames[n][0], this.frames[n][1], this.frames[n][2], this.frames[n][3]};
        }

        public int[][] cellComponents(int n) {
            if (n < 0 || n >= this.cells.length) {
                return new int[0][0];
            }
            int[][] nArrayArray = new int[this.cells[n].length][];
            for (int i = 0; i < nArrayArray.length; ++i) {
                nArrayArray[i] = new int[this.cells[n][i].length];
                for (int j = 0; j < nArrayArray[i].length; ++j) {
                    nArrayArray[i][j] = this.cells[n][i][j];
                }
            }
            return nArrayArray;
        }

        private short[][] animation(int n) {
            if (n < 0 || n >= this.animations.length) {
                throw new IllegalArgumentException("Invalid animation " + n + " for C\u1ea7u V\u1ed3ng group " + this.groupId);
            }
            return this.animations[n];
        }

        private short[] animationFrame(int n, int n2) {
            short[][] sArray = this.animation(n);
            if (n2 < 0 || n2 >= sArray.length) {
                throw new IllegalArgumentException("Invalid animation frame " + n2);
            }
            return sArray[n2];
        }

        private void validate() {
            int n;
            for (n = 0; n < this.frames.length; ++n) {
                short[] object = this.frames[n];
                if (object.length >= 4 && object[2] > 0 && object[3] > 0 && object[0] >= 0 && object[1] >= 0 && object[0] + object[2] <= this.image.getWidth() && object[1] + object[3] <= this.image.getHeight()) continue;
                throw new IllegalStateException("Invalid frame bounds " + n + " in C\u1ea7u V\u1ed3ng group " + this.groupId);
            }
            for (n = 0; n < this.cells.length; ++n) {
                for (short[] sArray : this.cells[n]) {
                    if (sArray.length >= 4 && sArray[0] >= 0 && sArray[0] < this.frames.length) continue;
                    throw new IllegalStateException("Invalid cell component " + n + " in C\u1ea7u V\u1ed3ng group " + this.groupId);
                }
            }
            for (n = 0; n < this.animations.length; ++n) {
                for (short[] sArray : this.animations[n]) {
                    if (sArray.length >= 2 && sArray[0] >= 0 && sArray[0] < this.cells.length && sArray[1] > 0) continue;
                    throw new IllegalStateException("Invalid animation timing " + n + " in C\u1ea7u V\u1ed3ng group " + this.groupId);
                }
            }
        }
    }

    private static final class Cursor {
        private final byte[] bytes;
        private int position;

        private Cursor(byte[] byArray, int n) {
            this.bytes = byArray;
            this.position = n;
        }

        private short[][] matrix() {
            int n = this.unsignedShort();
            short[][] sArrayArray = new short[n][];
            for (int i = 0; i < n; ++i) {
                int n2 = this.unsignedShort();
                sArrayArray[i] = new short[n2];
                for (int j = 0; j < n2; ++j) {
                    sArrayArray[i][j] = this.signedShort();
                }
            }
            return sArrayArray;
        }

        private short[][][] matrix3() {
            int n = this.unsignedShort();
            short[][][] sArrayArray = new short[n][][];
            for (int i = 0; i < n; ++i) {
                sArrayArray[i] = this.matrix();
            }
            return sArrayArray;
        }

        private int unsignedShort() {
            this.require(2);
            return (this.bytes[this.position++] & 0xFF) << 8 | this.bytes[this.position++] & 0xFF;
        }

        private short signedShort() {
            return (short)this.unsignedShort();
        }

        private void require(int n) {
            if (this.position + n > this.bytes.length) {
                throw new IllegalStateException("Truncated C\u1ea7u V\u1ed3ng animation DATA");
            }
        }
    }
}

