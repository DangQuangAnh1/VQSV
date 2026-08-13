/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import vqsv.render.SpriteData;

final class RainbowSpriteDataLoader {
    private RainbowSpriteDataLoader() {
    }

    static SourceSprite load(Class<?> clazz, String string, int n) {
        if (n != 1 && n != 2) {
            throw new IllegalArgumentException("Rainbow metadata width must be one or two bytes.");
        }
        try {
            BufferedImage bufferedImage;
            byte[] byArray = RainbowSpriteDataLoader.readAll(clazz, string + ".data");
            if (byArray.length < 2) {
                throw new IOException("Missing length prefix");
            }
            int n2 = (byArray[0] & 0xFF) << 8 | byArray[1] & 0xFF;
            if (n2 != byArray.length - 2) {
                throw new IOException("Invalid Rainbow sprite payload length");
            }
            Reader reader = new Reader(byArray, 2, byArray.length, n);
            short[][] sArray = reader.table();
            short[][][] sArray2 = reader.cube();
            short[][][] sArray3 = reader.cube();
            if (!reader.finished()) {
                throw new IOException("Unread Rainbow sprite bytes");
            }
            short[][] sArray4 = RainbowSpriteDataLoader.projectRegions(sArray);
            short[][] sArray5 = RainbowSpriteDataLoader.projectCompositions(sArray2);
            try (InputStream inputStream = RainbowSpriteDataLoader.resource(clazz, string + ".png");){
                bufferedImage = ImageIO.read(inputStream);
            }
            if (bufferedImage == null) {
                throw new IOException("Unreadable Rainbow atlas");
            }
            RainbowSpriteDataLoader.validate(string, sArray4, sArray5, sArray3, bufferedImage);
            return new SourceSprite(sArray4, sArray5, sArray3, bufferedImage);
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load Rainbow sprite " + string, iOException);
        }
    }

    private static short[][] projectRegions(short[][] sArray) throws IOException {
        short[][] sArray2 = new short[sArray.length][5];
        for (int i = 0; i < sArray.length; ++i) {
            if (sArray[i].length < 4) {
                throw new IOException("Malformed Rainbow atlas region");
            }
            sArray2[i] = new short[]{0, sArray[i][0], sArray[i][1], sArray[i][2], sArray[i][3]};
        }
        return sArray2;
    }

    private static short[][] projectCompositions(short[][][] sArray) throws IOException {
        short[][] sArrayArray = new short[sArray.length][];
        for (int i = 0; i < sArray.length; ++i) {
            sArrayArray[i] = new short[sArray[i].length * 4];
            for (int j = 0; j < sArray[i].length; ++j) {
                if (sArray[i][j].length < 4) {
                    throw new IOException("Malformed Rainbow composition");
                }
                System.arraycopy(sArray[i][j], 0, sArrayArray[i], j * 4, 4);
            }
        }
        return sArrayArray;
    }

    private static void validate(String string, short[][] sArray, short[][] sArray2, short[][][] sArray3, BufferedImage bufferedImage) throws IOException {
        int n;
        for (n = 0; n < sArray.length; ++n) {
            short[] object = sArray[n];
            if (object.length >= 5 && object[1] >= 0 && object[2] >= 0 && object[3] > 0 && object[4] > 0 && object[1] + object[3] <= bufferedImage.getWidth() && object[2] + object[4] <= bufferedImage.getHeight()) continue;
            throw new IOException("Invalid Rainbow atlas region " + string + ":" + n);
        }
        for (n = 0; n < sArray2.length; ++n) {
            short[] sArray4 = sArray2[n];
            if ((sArray4.length & 3) != 0) {
                throw new IOException("Invalid Rainbow composition " + string + ":" + n);
            }
            for (int i = 0; i < sArray4.length; i += 4) {
                if (sArray4[i] >= 0 && sArray4[i] < sArray.length && sArray4[i + 3] >= 0 && sArray4[i + 3] <= 7) continue;
                throw new IOException("Invalid Rainbow composition component " + string + ":" + n);
            }
        }
        for (n = 0; n < sArray3.length; ++n) {
            for (short[] sArray5 : sArray3[n]) {
                if (sArray5.length >= 2 && sArray5[0] >= 0 && sArray5[0] < sArray2.length && sArray5[1] >= 0) continue;
                throw new IOException("Invalid Rainbow animation frame " + string + ":" + n);
            }
        }
    }

    private static InputStream resource(Class<?> clazz, String string) throws IOException {
        InputStream inputStream = clazz.getResourceAsStream(string);
        if (inputStream == null) {
            throw new IOException("Missing resource " + string);
        }
        return inputStream;
    }

    private static byte[] readAll(Class<?> clazz, String string) throws IOException {
        try (InputStream inputStream = RainbowSpriteDataLoader.resource(clazz, string);){
            byte[] byArray;
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();){
                int n;
                byte[] byArray2 = new byte[4096];
                while ((n = inputStream.read(byArray2)) >= 0) {
                    byteArrayOutputStream.write(byArray2, 0, n);
                }
                byArray = byteArrayOutputStream.toByteArray();
            }
            return byArray;
        }
    }

    private static final class Reader {
        private final byte[] bytes;
        private final int limit;
        private final int width;
        private int offset;

        Reader(byte[] byArray, int n, int n2, int n3) {
            this.bytes = byArray;
            this.offset = n;
            this.limit = n2;
            this.width = n3;
        }

        int unsigned() throws IOException {
            this.require(this.width);
            int n = 0;
            for (int i = 0; i < this.width; ++i) {
                n = n << 8 | this.bytes[this.offset++] & 0xFF;
            }
            return n;
        }

        short signed() throws IOException {
            int n = this.unsigned();
            if (this.width == 1 && n >= 128) {
                n -= 256;
            }
            if (this.width == 2 && n >= 32768) {
                n -= 65536;
            }
            return (short)n;
        }

        short[] array() throws IOException {
            int n = this.unsigned();
            short[] sArray = new short[n];
            for (int i = 0; i < n; ++i) {
                sArray[i] = this.signed();
            }
            return sArray;
        }

        short[][] table() throws IOException {
            int n = this.unsigned();
            short[][] sArrayArray = new short[n][];
            for (int i = 0; i < n; ++i) {
                sArrayArray[i] = this.array();
            }
            return sArrayArray;
        }

        short[][][] cube() throws IOException {
            int n = this.unsigned();
            short[][][] sArrayArray = new short[n][][];
            for (int i = 0; i < n; ++i) {
                sArrayArray[i] = this.table();
            }
            return sArrayArray;
        }

        void require(int n) throws IOException {
            if (this.offset + n > this.limit) {
                throw new IOException("Truncated Rainbow sprite metadata");
            }
        }

        boolean finished() {
            return this.offset == this.limit;
        }
    }

    static final class SourceSprite {
        private final short[][] frames;
        private final short[][] cells;
        private final short[][][] animations;
        private final BufferedImage atlas;

        SourceSprite(short[][] sArray, short[][] sArray2, short[][][] sArray3, BufferedImage bufferedImage) {
            this.frames = sArray;
            this.cells = sArray2;
            this.animations = sArray3;
            this.atlas = bufferedImage;
        }

        int animationCount() {
            return this.animations.length;
        }

        SpriteData project(int n, int n2) {
            if (n < 0 || n2 <= 0 || n + n2 > this.animations.length) {
                throw new IllegalStateException("Missing Rainbow animation bank " + n + "+" + n2);
            }
            short[][] sArrayArray = new short[n2][];
            for (int i = 0; i < n2; ++i) {
                short[][] sArray = this.animations[n + i];
                short[] sArray2 = new short[sArray.length * 2];
                for (int j = 0; j < sArray.length; ++j) {
                    if (sArray[j].length < 2) {
                        throw new IllegalStateException("Malformed Rainbow animation frame");
                    }
                    sArray2[j * 2] = (short)Math.max(1, sArray[j][1] + 1);
                    sArray2[j * 2 + 1] = sArray[j][0];
                }
                sArrayArray[i] = sArray2;
            }
            return new SpriteData(this.frames, this.cells, sArrayArray, null, null, new BufferedImage[]{this.atlas});
        }
    }
}

