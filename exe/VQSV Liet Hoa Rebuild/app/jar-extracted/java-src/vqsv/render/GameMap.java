/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.ResourceException;
import vqsv.resource.ResourceLocator;

public final class GameMap {
    private final int mapId;
    private final int modId;
    private final int widthTiles;
    private final int heightTiles;
    private final int tileWidth;
    private final int tileHeight;
    private final byte[] layerTypes;
    private final short[][][] layers;

    private GameMap(int n, int n2, int n3, int n4, int n5, byte[] byArray, short[][][] sArray) {
        this.mapId = n;
        this.modId = n2;
        this.widthTiles = n3;
        this.heightTiles = n4;
        this.tileWidth = n5;
        this.tileHeight = n5;
        this.layerTypes = byArray;
        this.layers = sArray;
    }

    public static GameMap load(AssetPaths assetPaths, int n) {
        BinaryReader binaryReader = new ResourceLocator(assetPaths).binary(assetPaths.mapOriginal(n));
        byte by = binaryReader.readByte();
        byte by2 = binaryReader.readByte();
        short s = by == 1 ? binaryReader.readByte() : binaryReader.readShort();
        short s2 = by == 1 ? binaryReader.readByte() : binaryReader.readShort();
        byte by3 = binaryReader.readByte();
        int n2 = binaryReader.readByte();
        byte[] byArray = new byte[n2];
        short[][][] sArrayArray = new short[n2][][];
        for (int i = 0; i < n2; ++i) {
            byte by4 = binaryReader.readByte();
            byte by5 = binaryReader.readByte();
            int n3 = binaryReader.readShort();
            byArray[by4] = by5;
            sArrayArray[by4] = GameMap.createLayer(by5, n3, s, s2);
            for (int j = 0; j < n3; ++j) {
                short s3 = by == 1 ? binaryReader.readByte() : binaryReader.readShort();
                short s4 = by == 1 ? binaryReader.readByte() : binaryReader.readShort();
                short s5 = binaryReader.readShort();
                if (by5 == 1) {
                    sArrayArray[by4][s3][s4] = s5;
                    continue;
                }
                if (by5 == 0) {
                    sArrayArray[by4][s3][s4] = (short)(s5 & 0xFFF);
                    continue;
                }
                sArrayArray[by4][j][0] = (short)(s5 & 0xFFF);
                sArrayArray[by4][j][1] = s3;
                sArrayArray[by4][j][2] = s4;
                sArrayArray[by4][j][3] = (short)((s5 & 0x7000) >> 12);
            }
        }
        return new GameMap(n, by2, s, s2, by3, byArray, sArrayArray);
    }

    public int mapId() {
        return this.mapId;
    }

    public int modId() {
        return this.modId;
    }

    public int widthTiles() {
        return this.widthTiles;
    }

    public int heightTiles() {
        return this.heightTiles;
    }

    public int widthPixels() {
        return this.widthTiles * this.tileWidth;
    }

    public int heightPixels() {
        return this.heightTiles * this.tileHeight;
    }

    public int tileWidth() {
        return this.tileWidth;
    }

    public int tileHeight() {
        return this.tileHeight;
    }

    public int layerCount() {
        return this.layers.length;
    }

    public int layerType(int n) {
        return this.layerTypes[n];
    }

    public short[][] layer(int n) {
        return this.layers[n];
    }

    public int layerRecordCount(int n) {
        int n2 = this.layerType(n);
        if (n2 == 0 || n2 == 1) {
            int n3 = 0;
            short[][] sArray = this.layers[n];
            for (int i = 0; i < sArray.length; ++i) {
                for (int j = 0; j < sArray[i].length; ++j) {
                    if (sArray[i][j] == -1) continue;
                    ++n3;
                }
            }
            return n3;
        }
        return this.layers[n].length;
    }

    public int terrainAtWorld(int n, int n2) {
        if (this.layers.length == 0 || this.layers[0] == null) {
            return -1;
        }
        if (n <= 0 || n >= this.widthPixels() || n2 <= 0 || n2 >= this.heightPixels()) {
            return 1;
        }
        int n3 = n / this.tileWidth;
        int n4 = n2 / this.tileHeight;
        return this.layers[0][n3][n4];
    }

    private static short[][] createLayer(int n, int n2, int n3, int n4) {
        if (n == 0 || n == 1) {
            short[][] sArray = new short[n3][n4];
            for (int i = 0; i < n3; ++i) {
                for (int j = 0; j < n4; ++j) {
                    sArray[i][j] = -1;
                }
            }
            return sArray;
        }
        if (n == 2 || n == 3 || n == 4) {
            return new short[n2][4];
        }
        throw new ResourceException("Unsupported map layer type: " + n);
    }
}

