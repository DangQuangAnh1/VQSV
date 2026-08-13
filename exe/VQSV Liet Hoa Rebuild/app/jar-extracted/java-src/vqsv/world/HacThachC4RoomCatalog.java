/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldRoomCatalog;

final class HacThachC4RoomCatalog {
    private static final int[][] DUNGEON = new int[][]{{0, 1, 223, 1, 263, 634, 1, 1, 2, 5, 4, 21}, {1, 1, 223, 1, 704, 638, 1, 1, 2, 5, 5, 12}, {2, 3, 244, 0, 295, 320, 1, 1, 2, 10, 12, 27, 2}, {3, 3, 244, 0, 777, 334, 1, 1, 2, 10, 14, 28, 2}, {4, 0, 36, 0, 467, 335, 1, 1, 1, 0, 0, 0, 0, 26}, {5, 0, 31, 1, 510, 319, 1, 1, 1, 0, 0, 0, 72, 27}, {6, 0, 31, 1, 511, 350, 1, 1, 1, 0, 0, 0, 72, 28}, {7, 0, 278, 13, 782, 545, 1, 0, 1, 0, 0, 0, 0, -1}, {8, 0, 344, 1, 786, 450, 1, 0, 1, 0, 0, 0, 0, -1}, {9, 0, 91, 0, 475, 601, 1, 1, 1, 0, 0, 0, 0, -1}, {10, 0, 93, 0, 59, 77, 1, 1, 1, 0, 0, 0, 0, -1}, {11, 0, 172, 0, 559, 70, 1, 1, 1, 0, 0, 0, 0, -1}, {12, 0, 7, 2, 784, 501, 0, 1, 1, 0, 0, 0, 0, 29}, {13, 0, 242, 0, 200, 588, 1, 6, 1, 0, 1, 0, 0, -1}, {14, 0, 242, 0, 200, 606, 1, 6, 1, 0, 1, 0, 0, -1}, {15, 0, 242, 0, 696, 557, 1, 6, 1, 0, 1, 0, 0, -1}, {16, 0, 242, 0, 712, 557, 1, 6, 1, 0, 1, 0, 0, -1}};

    private HacThachC4RoomCatalog() {
    }

    static WorldRoomCatalog.RoomDefinition room(int n, int n2) {
        if (n != 5 || n2 != 6) {
            return null;
        }
        int[][] nArrayArray = new int[DUNGEON.length][];
        for (int i = 0; i < DUNGEON.length; ++i) {
            int[] nArray = DUNGEON[i];
            int n3 = nArray[1];
            int n4 = n3 == 0 ? Math.max(0, nArray[9]) : 0;
            nArrayArray[i] = new int[]{nArray[0], nArray[2], nArray[3], nArray[4], nArray[5], nArray[6], nArray[7], nArray[8], n3, n4};
        }
        return WorldRoomCatalog.definition(n, n2, 67, nArrayArray);
    }
}

