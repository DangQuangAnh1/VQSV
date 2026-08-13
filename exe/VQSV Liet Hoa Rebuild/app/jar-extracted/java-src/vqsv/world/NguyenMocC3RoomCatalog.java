/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldRoomCatalog;

final class NguyenMocC3RoomCatalog {
    private static final int[][] SHOP = new int[][]{{0, 1, 223, 1, 88, 319, 1, 1, 2, 3, 3, 14}, {1, 0, 20, 0, 113, 84, 1, 1, 1, 0, 0, 0, 157, 30}, {2, 0, 24, 0, 60, 197, 1, 1, 1, 0, 0, 0, 157, 31}, {3, 0, 25, 0, 95, 197, 1, 1, 1, 0, 0, 0, 157, 32}, {4, 0, 229, 0, 112, 115, 1, 0, 1, 0, 0, 0, 0, -1}, {5, 0, 229, 1, 79, 225, 1, 0, 1, 0, 0, 0, 0, -1}, {6, 0, 226, 0, 193, 80, 1, 0, 1, 0, 0, 0, 0, -1}, {7, 0, 227, 0, 40, 82, 1, 0, 1, 0, 0, 0, 0, -1}, {8, 0, 229, 2, 47, 200, 1, 0, 0, 0, 0, 0, 0, -1}, {9, 0, 229, 2, 111, 200, 1, 0, 0, 0, 0, 0, 0, -1}, {10, 0, 229, 5, 81, 84, 1, 0, 0, 0, 0, 0, 0, -1}, {11, 0, 229, 4, 143, 84, 1, 0, 0, 0, 0, 0, 0, -1}, {12, 0, 226, 4, 209, 208, 1, 0, 1, 0, 0, 0, 0, -1}, {13, 0, 81, 0, 190, 245, 0, 1, 1, 0, 0, 0, 0, 33}};
    private static final WorldRoomCatalog.RoomDefinition SHOP_ROOM = WorldRoomCatalog.definition(11, 12, 74, NguyenMocC3RoomCatalog.rows(SHOP));

    private NguyenMocC3RoomCatalog() {
    }

    static WorldRoomCatalog.RoomDefinition room(int n, int n2) {
        return n == 11 && n2 == 12 ? SHOP_ROOM : null;
    }

    private static int[][] rows(int[][] nArray) {
        int[][] nArrayArray = new int[nArray.length][];
        for (int i = 0; i < nArray.length; ++i) {
            int[] nArray2 = nArray[i];
            int n = nArray2[1];
            int n2 = n == 0 ? Math.max(0, nArray2[9]) : 0;
            nArrayArray[i] = new int[]{nArray2[0], nArray2[2], nArray2[3], nArray2[4], nArray2[5], nArray2[6], nArray2[7], nArray2[8], n, n2};
        }
        return nArrayArray;
    }
}

