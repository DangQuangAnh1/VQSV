/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldRoomCatalog;

final class XhtC3RoomCatalog {
    private static final int[][] TUONG_QUAN_GIAI = new int[][]{{0, 3, 243, 0, 272, 356, 1, 0, 1, 10, 2, 31, 0}, {1, 0, 149, 0, 129, 65, 1, 1, 1, 0, 0, 0, 0, -1}, {2, 1, 223, 1, 48, 352, 1, 1, 2, 4, 4, 31}, {3, 0, 278, 16, 40, 95, 1, 0, 1, 0, 0, 0, 0, -1}, {4, 0, 278, 16, 72, 227, 1, 0, 1, 0, 0, 0, 0, -1}, {5, 0, 278, 16, 105, 195, 1, 0, 1, 0, 0, 0, 0, -1}, {6, 0, 278, 16, 120, 210, 1, 0, 1, 0, 0, 0, 0, -1}, {7, 0, 278, 16, 201, 33, 1, 0, 1, 0, 0, 0, 0, -1}, {8, 0, 278, 16, 232, 209, 1, 0, 1, 0, 0, 0, 0, -1}, {9, 0, 278, 16, 217, 291, 1, 0, 1, 0, 0, 0, 0, -1}, {10, 0, 278, 16, 137, 307, 1, 0, 1, 0, 0, 0, 0, -1}, {11, 0, 278, 16, 153, 306, 1, 0, 1, 0, 0, 0, 0, -1}};

    private XhtC3RoomCatalog() {
    }

    static WorldRoomCatalog.RoomDefinition room(int n, int n2) {
        return n == 10 && n2 == 0 ? XhtC3RoomCatalog.definition(n, n2, 32, TUONG_QUAN_GIAI) : null;
    }

    private static WorldRoomCatalog.RoomDefinition definition(int n, int n2, int n3, int[][] nArray) {
        int[][] nArrayArray = new int[nArray.length][];
        for (int i = 0; i < nArray.length; ++i) {
            int[] nArray2 = nArray[i];
            int n4 = nArray2[1];
            int n5 = n4 == 0 ? Math.max(0, nArray2[9]) : 0;
            nArrayArray[i] = new int[]{nArray2[0], nArray2[2], nArray2[3], nArray2[4], nArray2[5], nArray2[6], nArray2[7], nArray2[8], n4, n5};
        }
        return WorldRoomCatalog.definition(n, n2, n3, nArrayArray);
    }
}

