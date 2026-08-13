/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldRoomCatalog;

final class NiemThoC4RoomCatalog {
    private static final int[][] EAST_ONE = new int[][]{{0, 1, 223, 2, 11, 160, 1, 1, 1, 4, 5, 21}, {1, 1, 223, 0, 120, 17, 1, 1, 0, 4, 11, 0}, {2, 1, 223, 3, 232, 289, 1, 1, 3, 4, 10, 0}, {3, 0, 295, 4, 30, 42, 1, 0, 1, 0, 0, 0, 0, -1}, {4, 0, 295, 4, 205, 90, 1, 0, 1, 0, 0, 0, 0, -1}, {5, 0, 159, 0, 150, 116, 1, 1, 1, 0, 0, 0, 0, -1}, {6, 0, 60, 0, 153, 142, 1, 1, 1, 0, 0, 0, 112, 47}};
    private static final int[][] EAST_TWO = new int[][]{{0, 1, 223, 2, 11, 255, 1, 1, 1, 4, 9, 2}, {1, 1, 203, 0, 120, 49, 1, 1, 0, 10, 12, 28}};
    private static final int[][] NORTH = new int[][]{{0, 1, 223, 1, 120, 319, 1, 1, 2, 4, 9, 1}, {1, 1, 203, 0, 25, 48, 1, 1, 0, 4, 12, 0}, {2, 0, 295, 4, 13, 218, 1, 0, 1, 0, 0, 0, 0, -1}, {3, 0, 295, 4, 221, 43, 1, 0, 1, 0, 0, 0, 0, -1}, {4, 0, 295, 4, 221, 282, 1, 0, 1, 0, 0, 0, 0, -1}, {5, 0, 231, 11, 96, 20, 1, 0, 1, 0, 0, 0, 0, -1}, {6, 0, 231, 11, 32, 307, 1, 0, 1, 0, 0, 0, 0, -1}, {7, 0, 231, 11, 223, 211, 1, 0, 1, 0, 0, 0, 0, -1}, {8, 3, 243, 0, 7, 256, 1, 0, 1, 10, 13, 20, 1}, {9, 3, 243, 0, 233, 304, 1, 0, 1, 10, 10, 21, 1}, {10, 0, 169, 0, 26, 164, 1, 1, 1, 0, 0, 0, 0, -1}, {11, 0, 64, 0, 40, 188, 1, 1, 1, 0, 0, 0, 113, 48}};
    private static final int[][] DEPARTURE_CAVE = new int[][]{{0, 1, 223, 1, 120, 318, 1, 1, 2, 4, 11, 1}, {1, 1, 223, 0, 120, 19, 1, 1, 0, 5, 0, 0}, {2, 0, 238, 1, 56, 42, 1, 0, 1, 0, 0, 0, 0, -1}, {3, 0, 238, 1, 183, 44, 1, 0, 1, 0, 0, 0, 0, -1}, {4, 0, 278, 12, 30, 93, 1, 0, 1, 0, 0, 0, 0, -1}, {5, 0, 278, 2, 25, 104, 1, 0, 1, 0, 0, 0, 0, -1}, {6, 0, 278, 2, 41, 72, 1, 0, 1, 0, 0, 0, 0, -1}, {7, 0, 278, 14, 172, 173, 1, 0, 1, 0, 0, 0, 0, -1}, {8, 0, 278, 12, 190, 175, 1, 0, 1, 0, 0, 0, 0, -1}, {9, 0, 278, 0, 22, 248, 1, 0, 1, 0, 0, 0, 0, -1}, {10, 0, 278, 8, 39, 208, 1, 0, 1, 0, 0, 0, 0, -1}, {11, 0, 278, 8, 169, 192, 1, 0, 1, 0, 0, 0, 0, -1}, {12, 0, 278, 8, 216, 63, 1, 0, 1, 0, 0, 0, 0, -1}, {13, 0, 14, 0, 56, 163, 1, 1, 1, 0, 0, 0, 83, 49}, {14, 0, 122, 0, 123, 168, 0, 1, 1, 0, 0, 0, 0, -1}, {15, 0, 127, 0, 194, 214, 1, 1, 1, 0, 0, 0, 0, -1}, {16, 0, 11, 0, 184, 231, 1, 1, 1, 0, 0, 0, 0, 50}};

    private NiemThoC4RoomCatalog() {
    }

    static WorldRoomCatalog.RoomDefinition room(int n, int n2) {
        if (n == 4) {
            switch (n2) {
                case 9: {
                    return NiemThoC4RoomCatalog.definition(n, n2, 58, EAST_ONE);
                }
                case 10: {
                    return NiemThoC4RoomCatalog.definition(n, n2, 59, EAST_TWO);
                }
                case 11: {
                    return NiemThoC4RoomCatalog.definition(n, n2, 92, NORTH);
                }
                case 12: {
                    return NiemThoC4RoomCatalog.definition(n, n2, 86, DEPARTURE_CAVE);
                }
            }
            return null;
        }
        return null;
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

