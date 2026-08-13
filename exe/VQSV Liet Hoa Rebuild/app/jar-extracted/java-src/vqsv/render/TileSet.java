/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.image.BufferedImage;
import vqsv.render.MapModInfo;
import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.ImageLoader;
import vqsv.resource.ResourceLocator;

public final class TileSet {
    private final int modId;
    private final BufferedImage[] images;
    private final short[][] rects;

    private TileSet(int n, BufferedImage[] bufferedImageArray, short[][] sArray) {
        this.modId = n;
        this.images = bufferedImageArray;
        this.rects = sArray;
    }

    public static TileSet load(AssetPaths assetPaths, MapModInfo mapModInfo, int n) {
        ImageLoader imageLoader = new ImageLoader(assetPaths);
        short[] sArray = mapModInfo.imageIds(n);
        BufferedImage[] bufferedImageArray = new BufferedImage[sArray.length];
        for (int i = 0; i < sArray.length; ++i) {
            bufferedImageArray[i] = imageLoader.loadDecodedImage(sArray[i]);
        }
        BinaryReader binaryReader = new ResourceLocator(assetPaths).binary(assetPaths.modOriginal(n));
        int n2 = binaryReader.readShort();
        short[][] sArray2 = new short[n2][5];
        for (int i = 0; i < n2; ++i) {
            sArray2[i][0] = binaryReader.readByte();
            sArray2[i][1] = binaryReader.readShort();
            sArray2[i][2] = binaryReader.readShort();
            sArray2[i][3] = binaryReader.readShort();
            sArray2[i][4] = binaryReader.readShort();
        }
        return new TileSet(n, bufferedImageArray, sArray2);
    }

    public int modId() {
        return this.modId;
    }

    public int imageCount() {
        return this.images.length;
    }

    public int rectCount() {
        return this.rects.length;
    }

    public BufferedImage imageForRect(int n) {
        return this.images[this.rects[n][0]];
    }

    public short[] rect(int n) {
        return this.rects[n];
    }
}

