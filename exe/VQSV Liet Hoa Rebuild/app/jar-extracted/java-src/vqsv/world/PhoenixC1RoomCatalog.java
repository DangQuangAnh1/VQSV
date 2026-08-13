/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldRoomCatalog;

final class PhoenixC1RoomCatalog {
    private static final int[][] RELIC_GATE = new int[][]{{0, 1, 223, 1, 112, 274, 0, 1, 2}, {1, 1, 280, 0, 121, 48, 1, 3, 0}, {2, 0, 238, 0, 56, 47, 1, 4, 1}, {3, 0, 238, 0, 185, 48, 1, 4, 1}, {4, 0, 7, 0, 135, 240, 0, 1, 1}, {5, 0, 7, 0, 140, 96, 0, 1, 1}, {6, 0, 278, 5, 41, 240, 1, 0, 1}, {7, 0, 278, 5, 200, 178, 1, 0, 1}, {8, 0, 278, 4, 88, 176, 1, 0, 1}, {9, 0, 278, 1, 184, 98, 1, 0, 1}};
    private static final int[][] PHOENIX_CHAMBER = new int[][]{{0, 1, 223, 1, 128, 318, 1, 1, 2}, {1, 0, 272, 8, 129, 134, 0, 0, 0}, {2, 0, 272, 4, 97, 158, 0, 0, 2}, {3, 0, 272, 4, 97, 125, 0, 0, 0}, {4, 0, 272, 4, 98, 91, 0, 0, 0}, {5, 0, 272, 5, 162, 157, 0, 0, 2}, {6, 0, 272, 5, 161, 122, 0, 0, 0}, {7, 0, 272, 5, 159, 89, 0, 0, 0}, {8, 0, 101, 0, 133, 114, 0, 1, 0}, {9, 0, 7, 0, 139, 177, 0, 1, 1}, {10, 0, 278, 1, 41, 275, 1, 0, 1}, {11, 0, 278, 0, 215, 243, 1, 0, 1}, {12, 0, 278, 0, 168, 291, 1, 0, 1}, {13, 0, 278, 4, 201, 273, 1, 0, 1}, {14, 0, 278, 4, 56, 305, 1, 0, 1}, {15, 0, 278, 5, 56, 258, 1, 0, 1}};

    private PhoenixC1RoomCatalog() {
    }

    static WorldRoomCatalog.RoomDefinition room(int n, int n2) {
        if (n != 10) {
            return null;
        }
        if (n2 == 13) {
            return PhoenixC1RoomCatalog.definition(n, n2, 88, RELIC_GATE);
        }
        if (n2 == 14) {
            return PhoenixC1RoomCatalog.definition(n, n2, 89, PHOENIX_CHAMBER);
        }
        return null;
    }

    private static WorldRoomCatalog.RoomDefinition definition(int n, int n2, int n3, int[][] nArray) {
        int[][] nArrayArray = new int[nArray.length][];
        for (int i = 0; i < nArray.length; ++i) {
            int[] nArray2 = nArray[i];
            nArrayArray[i] = new int[]{nArray2[0], nArray2[2], nArray2[3], nArray2[4], nArray2[5], nArray2[6], nArray2[7], nArray2[8], nArray2[1], 0};
        }
        return WorldRoomCatalog.definition(n, n2, n3, nArrayArray);
    }
}

