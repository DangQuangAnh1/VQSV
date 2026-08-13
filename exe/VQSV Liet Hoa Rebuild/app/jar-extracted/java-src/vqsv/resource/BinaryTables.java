/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

import vqsv.resource.BinaryReader;
import vqsv.resource.ResourceException;

public final class BinaryTables {
    private BinaryTables() {
    }

    public static short[][] readShortRows(BinaryReader binaryReader) {
        int n = binaryReader.readShort();
        if (n < 0) {
            throw new ResourceException("Negative row count in short table: " + n);
        }
        short[][] sArrayArray = new short[n][];
        for (int i = 0; i < n; ++i) {
            int n2 = binaryReader.readShort();
            if (n2 < 0) {
                throw new ResourceException("Negative row length in short table row " + i + ": " + n2);
            }
            sArrayArray[i] = new short[n2];
            for (int j = 0; j < n2; ++j) {
                sArrayArray[i][j] = binaryReader.readShort();
            }
        }
        return sArrayArray;
    }

    public static short[] readPackedFlatShorts(BinaryReader binaryReader) {
        int n = binaryReader.readUnsignedShort();
        int n2 = binaryReader.readUnsignedShort();
        if (n == 0) {
            return null;
        }
        short[] sArray = new short[n * n2];
        for (int i = 0; i < sArray.length; ++i) {
            sArray[i] = binaryReader.readShort();
        }
        return sArray;
    }

    public static short[][] readPackedShortRows(BinaryReader binaryReader) {
        int n = binaryReader.readUnsignedShort();
        int n2 = binaryReader.readUnsignedShort();
        if (n == 0) {
            return null;
        }
        short[][] sArrayArray = new short[n][];
        for (int i = 0; i < n; ++i) {
            int n3 = binaryReader.readUnsignedShort();
            sArrayArray[i] = new short[n3 * n2];
            for (int j = 0; j < sArrayArray[i].length; ++j) {
                sArrayArray[i][j] = binaryReader.readShort();
            }
        }
        return sArrayArray;
    }

    public static short[] append(short[] sArray, short[] sArray2) {
        int n = sArray == null ? 0 : sArray.length;
        short[] sArray3 = new short[n + sArray2.length];
        if (sArray != null) {
            System.arraycopy(sArray, 0, sArray3, 0, sArray.length);
        }
        System.arraycopy(sArray2, 0, sArray3, n, sArray2.length);
        return sArray3;
    }
}

