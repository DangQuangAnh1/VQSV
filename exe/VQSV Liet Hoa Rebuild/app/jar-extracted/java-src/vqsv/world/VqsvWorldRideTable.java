/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import java.util.Arrays;
import vqsv.core.GameConfig;
import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.ResourceLocator;

public final class VqsvWorldRideTable {
    private static final int RIDE_COUNT = 4;
    private static final int[] SOURCE_SCENE_OFFSETS = new int[]{0, 2, 9, 17, 25, 38, 45, 47, 60, 67, 75, 90};
    private static VqsvWorldRideTable cached;
    private final byte[][] rows;

    private VqsvWorldRideTable(byte[][] byArray) {
        this.rows = byArray;
    }

    public static VqsvWorldRideTable instance() {
        if (cached == null) {
            cached = VqsvWorldRideTable.load();
        }
        return cached;
    }

    public RoomPolicy roomPolicy(int n, int n2) {
        int n3;
        if (n < 0 || n >= SOURCE_SCENE_OFFSETS.length || n2 < 0) {
            return null;
        }
        int n4 = SOURCE_SCENE_OFFSETS[n] + n2;
        if (n4 < 0 || n4 >= this.rows.length) {
            return null;
        }
        byte[] byArray = this.rows[n4];
        if (byArray == null || byArray.length < 4) {
            return null;
        }
        int[] nArray = new int[4];
        for (n3 = 0; n3 < nArray.length; ++n3) {
            nArray[n3] = byArray[n3];
        }
        n3 = byArray.length > 4 ? byArray[4] : -1;
        return new RoomPolicy(n, n2, nArray, n3);
    }

    private static VqsvWorldRideTable load() {
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            BinaryReader binaryReader = new ResourceLocator(assetPaths).binary(assetPaths.scriptOriginal("petRide.mid"));
            int n = binaryReader.readUnsignedShort();
            byte[][] byArrayArray = new byte[n][];
            for (int i = 0; i < n; ++i) {
                int n2 = binaryReader.readUnsignedShort();
                byArrayArray[i] = binaryReader.readBytes(n2);
            }
            if (binaryReader.hasRemaining()) {
                throw new IllegalStateException("Trailing petRide.mid bytes: " + binaryReader.remaining());
            }
            return new VqsvWorldRideTable(byArrayArray);
        }
        catch (RuntimeException runtimeException) {
            return new VqsvWorldRideTable(new byte[0][]);
        }
    }

    public static final class RoomPolicy {
        public final int sceneId;
        public final int roomIndex;
        public final int mapType;
        private final int[] restrictions;

        private RoomPolicy(int n, int n2, int[] nArray, int n3) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.restrictions = Arrays.copyOf(nArray, nArray.length);
            this.mapType = n3;
        }

        public int[] restrictions() {
            return Arrays.copyOf(this.restrictions, this.restrictions.length);
        }

        public boolean allows(int n) {
            return n >= 0 && n < this.restrictions.length && this.restrictions[n] != 1;
        }
    }
}

