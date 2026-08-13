/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.BinaryTables;
import vqsv.resource.ResourceLocator;

public final class SpriteMetadata {
    private final int sprId;
    private final short[] frames;
    private final short[][] cells;
    private final short[][] animations;
    private final short[][] hitBoxes;
    private final short[][] collisionBoxes;
    private boolean extendedAnimation;

    private SpriteMetadata(int n, short[] sArray, short[][] sArray2, short[][] sArray3, short[][] sArray4, short[][] sArray5) {
        this.sprId = n;
        this.frames = sArray;
        this.cells = sArray2;
        this.animations = sArray3;
        this.hitBoxes = sArray4;
        this.collisionBoxes = sArray5;
    }

    public static SpriteMetadata load(AssetPaths assetPaths, int n) {
        ResourceLocator resourceLocator = new ResourceLocator(assetPaths);
        BinaryReader binaryReader = resourceLocator.binary(assetPaths.sprOriginal(n));
        short[] sArray = BinaryTables.readPackedFlatShorts(binaryReader);
        short[][] sArray2 = BinaryTables.readPackedShortRows(binaryReader);
        short[][] sArray3 = BinaryTables.readPackedShortRows(binaryReader);
        short[][] sArray4 = SpriteMetadata.remapBoxes(BinaryTables.readPackedFlatShorts(binaryReader), sArray2.length);
        short[][] sArray5 = SpriteMetadata.remapBoxes(BinaryTables.readPackedFlatShorts(binaryReader), sArray2.length);
        return new SpriteMetadata(n, sArray, sArray2, sArray3, sArray5, sArray4);
    }

    public int sprId() {
        return this.sprId;
    }

    public int frameCount() {
        return this.frames == null ? 0 : this.frames.length / 5;
    }

    public int cellCount() {
        return this.cells == null ? 0 : this.cells.length;
    }

    public int animationCount() {
        return this.animations == null ? 0 : this.animations.length;
    }

    public short[] frames() {
        return this.frames;
    }

    public short[][] cells() {
        return this.cells;
    }

    public short[][] animations() {
        return this.animations;
    }

    public short[][] hitBoxes() {
        return this.hitBoxes;
    }

    public short[][] collisionBoxes() {
        return this.collisionBoxes;
    }

    public boolean extendedAnimation() {
        return this.extendedAnimation;
    }

    public void setExtendedAnimation(boolean bl) {
        this.extendedAnimation = bl;
    }

    private static short[][] remapBoxes(short[] sArray, int n) {
        if (sArray == null) {
            return null;
        }
        short[][] sArrayArray = new short[n][];
        for (int i = 0; i < sArray.length / 5; ++i) {
            int n2 = i * 5;
            short s = sArray[n2];
            short[] sArray2 = new short[]{sArray[n2 + 1], sArray[n2 + 2], sArray[n2 + 3], sArray[n2 + 4]};
            sArrayArray[s] = BinaryTables.append(sArrayArray[s], sArray2);
        }
        return sArrayArray;
    }
}

