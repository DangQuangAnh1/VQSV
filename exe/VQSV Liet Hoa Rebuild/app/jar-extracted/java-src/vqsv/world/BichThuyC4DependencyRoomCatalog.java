/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldRoomCatalog;

final class BichThuyC4DependencyRoomCatalog {
    private static final WorldRoomCatalog.RoomDefinition SCENE10_ROOM9 = WorldRoomCatalog.definition(10, 9, 44, new int[][]{{0, 223, 1, 160, 394, 1, 1, 2, 1}, {1, 280, 0, 160, 257, 1, 0, 1, 0}, {2, 280, 0, 159, 49, 1, 3, 0, 1}, {3, 250, 0, 121, 286, 1, 5, 1, 0}, {4, 251, 0, 201, 286, 1, 5, 1, 0}, {5, 252, 0, 120, 76, 1, 5, 1, 0}, {6, 253, 0, 198, 76, 1, 5, 1, 0}, {7, 278, 12, 77, 294, 1, 0, 1, 0}, {8, 278, 13, 227, 277, 1, 0, 1, 0}, {9, 273, 0, 69, 78, 1, 0, 1, 0}, {10, 273, 0, 78, 99, 1, 0, 1, 0}, {11, 273, 1, 255, 76, 1, 0, 1, 0}, {12, 273, 0, 249, 107, 1, 0, 1, 0}, {13, 278, 12, 254, 125, 1, 0, 1, 0}, {14, 273, 0, 249, 161, 1, 0, 1, 0}, {15, 273, 1, 66, 120, 1, 0, 1, 0}, {16, 278, 13, 63, 134, 1, 0, 1, 0}, {17, 273, 0, 83, 163, 1, 0, 1, 0}, {18, 278, 5, 265, 322, 1, 0, 1, 0}, {19, 278, 4, 215, 337, 1, 0, 1, 0}, {20, 278, 0, 55, 337, 1, 0, 1, 0}});
    private static final WorldRoomCatalog.RoomDefinition SCENE10_ROOM10 = WorldRoomCatalog.definition(10, 10, 45, new int[][]{{0, 280, 0, 116, 82, 1, 3, 0, 1}, {1, 250, 0, 87, 110, 1, 5, 1, 0}, {2, 251, 0, 152, 109, 1, 4, 1, 0}, {3, 252, 0, 87, 157, 1, 5, 1, 0}, {4, 253, 0, 152, 157, 1, 5, 1, 0}, {5, 223, 1, 120, 318, 1, 1, 2, 1}, {6, 273, 0, 62, 115, 1, 0, 1, 0}, {7, 273, 1, 177, 131, 1, 0, 1, 0}, {8, 273, 0, 63, 210, 1, 0, 1, 0}, {9, 273, 0, 155, 212, 1, 0, 1, 0}, {10, 273, 1, 182, 202, 1, 0, 1, 0}, {11, 278, 5, 105, 290, 1, 0, 1, 0}});
    private static final WorldRoomCatalog.RoomDefinition SCENE10_ROOM11 = WorldRoomCatalog.definition(10, 11, 46, new int[][]{{0, 117, 0, 134, 143, 1, 1, 1, 0}, {1, 223, 1, 129, 320, 0, 1, 2, 1}, {2, 288, 0, 214, 67, 1, 0, 1, 0}});

    private BichThuyC4DependencyRoomCatalog() {
    }

    static WorldRoomCatalog.RoomDefinition room(int n, int n2) {
        if (n == 10) {
            switch (n2) {
                case 9: {
                    return SCENE10_ROOM9;
                }
                case 10: {
                    return SCENE10_ROOM10;
                }
                case 11: {
                    return SCENE10_ROOM11;
                }
            }
            return null;
        }
        return null;
    }
}

