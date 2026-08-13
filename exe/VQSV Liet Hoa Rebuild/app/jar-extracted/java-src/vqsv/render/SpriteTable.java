/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryTables;
import vqsv.resource.ResourceLocator;

public final class SpriteTable {
    private final short[][] rows;

    private SpriteTable(short[][] sArray) {
        this.rows = sArray;
    }

    public static SpriteTable load(AssetPaths assetPaths) {
        ResourceLocator resourceLocator = new ResourceLocator(assetPaths);
        return new SpriteTable(BinaryTables.readShortRows(resourceLocator.binary(assetPaths.spriteTableOriginal())));
    }

    public int size() {
        return this.rows.length;
    }

    public short[] row(int n) {
        if (n < 0 || n >= this.rows.length) {
            throw new IllegalArgumentException("Sprite index out of range: " + n);
        }
        return this.rows[n];
    }

    public int sprId(int n) {
        short[] sArray = this.row(n);
        if (sArray.length == 0) {
            return -1;
        }
        return sArray[0];
    }

    public int[] imageIds(int n) {
        short[] sArray = this.row(n);
        int[] nArray = new int[Math.max(0, sArray.length - 1)];
        for (int i = 1; i < sArray.length; ++i) {
            nArray[i - 1] = sArray[i];
        }
        return nArray;
    }
}

