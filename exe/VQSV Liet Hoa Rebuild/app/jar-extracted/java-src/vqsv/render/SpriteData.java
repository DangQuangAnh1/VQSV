/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;
import vqsv.render.Cursor;
import vqsv.resource.AssetPaths;

final class SpriteData {
    final short[][] frames;
    final short[][] cells;
    final short[][] anim;
    final short[][] hitMasks;
    final short[][] collisionMasks;
    final BufferedImage[] images;

    SpriteData(short[][] sArray, short[][] sArray2, short[][] sArray3, short[][] sArray4, short[][] sArray5, BufferedImage[] bufferedImageArray) {
        this.frames = sArray;
        this.cells = sArray2;
        this.anim = sArray3;
        this.hitMasks = sArray4;
        this.collisionMasks = sArray5;
        this.images = bufferedImageArray;
    }

    BufferedImage imageForFrame(int n) {
        short s = this.frames[n][0];
        if (s < 0 || s >= this.images.length) {
            throw new IllegalStateException("Frame " + n + " references missing image slot " + s);
        }
        return this.images[s];
    }

    static SpriteData load(AssetPaths assetPaths, int n, int[] nArray) {
        try {
            byte[] byArray = SpriteData.readSpriteBytes(assetPaths, n);
            Cursor cursor = new Cursor();
            short[][] sArray = SpriteData.asRows(SpriteData.readFlat(byArray, cursor));
            short[][] sArray2 = SpriteData.readMatrix(byArray, cursor);
            short[][] sArray3 = SpriteData.readMatrix(byArray, cursor);
            short[][] sArray4 = SpriteData.masksByCell(SpriteData.readFlat(byArray, cursor), sArray2.length);
            short[][] sArray5 = SpriteData.masksByCell(SpriteData.readFlat(byArray, cursor), sArray2.length);
            if (nArray == null || nArray.length == 0) {
                throw new IOException("Missing image mapping for sprite " + n);
            }
            BufferedImage[] bufferedImageArray = new BufferedImage[nArray.length];
            for (int i = 0; i < nArray.length; ++i) {
                bufferedImageArray[i] = SpriteData.readSpriteImage(assetPaths, nArray[i]);
                if (bufferedImageArray[i] != null) continue;
                throw new IOException("Missing image " + nArray[i] + " for sprite " + n);
            }
            return new SpriteData(sArray, sArray2, sArray3, sArray5, sArray4, bufferedImageArray);
        }
        catch (Exception exception) {
            return SpriteData.blank();
        }
    }

    static SpriteData blank() {
        return new SpriteData(new short[0][0], new short[0][0], new short[0][0], null, null, new BufferedImage[0]);
    }

    static byte[] readSpriteBytes(AssetPaths assetPaths, int n) throws IOException {
        Path path = assetPaths.sprOriginal(n);
        if (Files.isRegularFile(path, new LinkOption[0])) {
            return Files.readAllBytes(path);
        }
        return SpriteData.readAll("/spr_" + n + "_all(r)");
    }

    static BufferedImage readSpriteImage(AssetPaths assetPaths, int n) throws IOException {
        Path path = assetPaths.imgDecodedPng(n);
        if (Files.isRegularFile(path, new LinkOption[0])) {
            return ImageIO.read(path.toFile());
        }
        return ImageIO.read(SpriteData.class.getResource("/img/" + n + ".png"));
    }

    int[] cellBounds(int n) {
        if (n < 0 || n >= this.cells.length || this.cells[n].length == 0) {
            return null;
        }
        int n2 = Integer.MAX_VALUE;
        int n3 = Integer.MAX_VALUE;
        int n4 = Integer.MIN_VALUE;
        int n5 = Integer.MIN_VALUE;
        short[] sArray = this.cells[n];
        for (int i = 0; i < sArray.length; i += 4) {
            short s = sArray[i];
            if (s < 0 || s >= this.frames.length) continue;
            short s2 = sArray[i + 1];
            short s3 = sArray[i + 2];
            short s4 = this.frames[s][3];
            short s5 = this.frames[s][4];
            n2 = Math.min(n2, s2);
            n3 = Math.min(n3, s3);
            n4 = Math.max(n4, s2 + s4);
            n5 = Math.max(n5, s3 + s5);
        }
        if (n2 == Integer.MAX_VALUE) {
            return null;
        }
        return new int[]{n2, n3, n4 - n2, n5 - n3};
    }

    short[] collisionMask(int n) {
        if (this.collisionMasks == null || n < 0 || n >= this.collisionMasks.length) {
            return null;
        }
        return this.collisionMasks[n];
    }

    short[] hitMask(int n) {
        if (this.hitMasks == null || n < 0 || n >= this.hitMasks.length) {
            return null;
        }
        return this.hitMasks[n];
    }

    static short[][] masksByCell(short[] sArray, int n) {
        if (sArray == null) {
            return null;
        }
        short[][] sArrayArray = new short[n][];
        int n2 = 0;
        while (n2 + 4 < sArray.length) {
            short s = sArray[n2];
            if (s >= 0 && s < sArrayArray.length) {
                short[] sArray2 = new short[]{sArray[n2 + 1], sArray[n2 + 2], sArray[n2 + 3], sArray[n2 + 4]};
                sArrayArray[s] = SpriteData.appendMaskRect(sArrayArray[s], sArray2);
            }
            n2 += 5;
        }
        return sArrayArray;
    }

    static short[] appendMaskRect(short[] sArray, short[] sArray2) {
        if (sArray == null) {
            return sArray2;
        }
        short[] sArray3 = Arrays.copyOf(sArray, sArray.length + sArray2.length);
        System.arraycopy(sArray2, 0, sArray3, sArray.length, sArray2.length);
        return sArray3;
    }

    static short[][] asRows(short[] sArray) {
        short[][] sArray2 = new short[sArray.length / 5][5];
        for (int i = 0; i < sArray2.length; ++i) {
            System.arraycopy(sArray, i * 5, sArray2[i], 0, 5);
        }
        return sArray2;
    }

    static short[] readFlat(byte[] byArray, Cursor cursor) {
        int n = SpriteData.readShort(byArray, cursor);
        int n2 = SpriteData.readShort(byArray, cursor);
        if (n == 0) {
            return null;
        }
        short[] sArray = new short[n * n2];
        for (int i = 0; i < sArray.length; ++i) {
            sArray[i] = (short)SpriteData.readShort(byArray, cursor);
        }
        return sArray;
    }

    static short[][] readMatrix(byte[] byArray, Cursor cursor) {
        int n = SpriteData.readShort(byArray, cursor);
        int n2 = SpriteData.readShort(byArray, cursor);
        if (n == 0) {
            return null;
        }
        short[][] sArrayArray = new short[n][];
        for (int i = 0; i < n; ++i) {
            int n3 = SpriteData.readShort(byArray, cursor);
            sArrayArray[i] = new short[n3 * n2];
            for (int j = 0; j < sArrayArray[i].length; ++j) {
                sArrayArray[i][j] = (short)SpriteData.readShort(byArray, cursor);
            }
        }
        return sArrayArray;
    }

    static int readShort(byte[] byArray, Cursor cursor) {
        int n;
        return (n = (byArray[cursor.pos++] & 0xFF) << 8 | byArray[cursor.pos++] & 0xFF) >= 32768 ? n - 65536 : n;
    }

    static byte[] readAll(String string) throws IOException {
        try (InputStream inputStream = SpriteData.class.getResourceAsStream(string);){
            int n;
            if (inputStream == null) {
                throw new IOException("Missing resource " + string);
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] byArray = new byte[4096];
            while ((n = inputStream.read(byArray)) >= 0) {
                byteArrayOutputStream.write(byArray, 0, n);
            }
            byte[] byArray2 = byteArrayOutputStream.toByteArray();
            return byArray2;
        }
    }
}

