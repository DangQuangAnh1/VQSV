/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.ResourceException;
import vqsv.resource.ResourceLocator;

public final class MapModInfo {
    private final short[][] imageIdsByMod;

    private MapModInfo(short[][] sArray) {
        this.imageIdsByMod = sArray;
    }

    public static MapModInfo load(AssetPaths assetPaths) {
        BinaryReader binaryReader = new ResourceLocator(assetPaths).binary(assetPaths.modInfoOriginal());
        int n = binaryReader.readByte();
        if (n < 0) {
            throw new ResourceException("Negative mod count in modInfo.mid: " + n);
        }
        short[][] sArrayArray = new short[n][];
        for (int i = 0; i < n; ++i) {
            int n2 = binaryReader.readByte();
            if (n2 < 0) {
                throw new ResourceException("Negative image count in modInfo row: " + i);
            }
            sArrayArray[i] = new short[n2];
            for (int j = 0; j < n2; ++j) {
                sArrayArray[i][j] = binaryReader.readShort();
            }
        }
        return new MapModInfo(sArrayArray);
    }

    public int modCount() {
        return this.imageIdsByMod.length;
    }

    public short[] imageIds(int n) {
        if (n < 0 || n >= this.imageIdsByMod.length) {
            throw new ResourceException("Map mod id out of range: " + n);
        }
        return this.imageIdsByMod[n];
    }
}

