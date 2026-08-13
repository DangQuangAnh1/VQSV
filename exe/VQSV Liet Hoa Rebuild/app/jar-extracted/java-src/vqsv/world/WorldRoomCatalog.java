/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.BichThuyC4DependencyRoomCatalog;
import vqsv.world.BichThuyRoomCatalog;
import vqsv.world.BichThuyWs3RoomCatalog;
import vqsv.world.BlcC1RoomCatalog;
import vqsv.world.BlcC2RoomCatalog;
import vqsv.world.BlcC3RoomCatalog;
import vqsv.world.BlcC4RoomCatalog;
import vqsv.world.HacThachC1RoomCatalog;
import vqsv.world.HacThachC2RoomCatalog;
import vqsv.world.HacThachC3RoomCatalog;
import vqsv.world.HacThachC4RoomCatalog;
import vqsv.world.NguyenMocC2RoomCatalog;
import vqsv.world.NguyenMocC3RoomCatalog;
import vqsv.world.NguyenMocC4RoomCatalog;
import vqsv.world.NguyenMocRoomCatalog;
import vqsv.world.NiemThoC1RoomCatalog;
import vqsv.world.NiemThoC2RoomCatalog;
import vqsv.world.NiemThoC3RoomCatalog;
import vqsv.world.NiemThoC4RoomCatalog;
import vqsv.world.PhoenixC1RoomCatalog;
import vqsv.world.PhoenixC3RoomCatalog;
import vqsv.world.PhoenixC4RoomCatalog;
import vqsv.world.Sc8C1RoomCatalog;
import vqsv.world.Sc8C2RoomCatalog;
import vqsv.world.XhtC2RoomCatalog;
import vqsv.world.XhtC3RoomCatalog;
import vqsv.world.XhtC4RoomCatalog;

public final class WorldRoomCatalog {
    private static final RoomDefinition SCENE7_ROOM2_INTRO = WorldRoomCatalog.definition(7, 2, 20, new int[][]{{32, 85, 0, 56, 173, 0, 0, 1}, {33, 84, 0, 522, 278, 0, 0, 1}, {36, 264, 0, 286, 196, 0, 0, 1}, {37, 264, 0, 236, 218, 0, 0, 1}, {38, 264, 0, 343, 202, 0, 0, 1}, {39, 265, 0, 320, 260, 0, 0, 1}, {40, 265, 0, 265, 209, 0, 0, 1}, {41, 266, 0, 252, 248, 0, 0, 1}, {42, 266, 0, 288, 202, 0, 0, 1}, {43, 266, 0, 329, 270, 0, 0, 1}, {44, 266, 0, 310, 236, 0, 0, 1}, {45, 266, 0, 337, 185, 0, 0, 1}, {57, 262, 0, 226, 219, 0, 0, 1}, {58, 262, 0, 286, 213, 0, 0, 1}, {59, 262, 0, 343, 226, 0, 0, 1}});
    private static final RoomDefinition INTRO_ROOM1 = WorldRoomCatalog.definition(-1, -1, 100, new int[][]{{0, 247, 0, 167, 201, 1, 0, 1}, {1, 282, 0, 176, 224, 1, 0, 1}, {2, 282, 0, 239, 79, 1, 0, 1}, {3, 282, 1, 48, 127, 1, 0, 1}, {4, 282, 2, 65, 110, 1, 0, 1}, {5, 282, 2, 528, 127, 1, 0, 1}, {6, 282, 2, 336, 287, 1, 0, 1}, {7, 282, 4, 64, 160, 1, 0, 1}, {8, 282, 4, 464, 112, 1, 0, 1}, {9, 282, 4, 208, 207, 1, 0, 1}, {10, 282, 5, 498, 158, 1, 0, 1}, {11, 282, 5, 464, 255, 1, 0, 1}, {12, 282, 5, 289, 191, 1, 0, 1}, {13, 282, 5, 193, 79, 1, 0, 1}, {14, 282, 18, 30, 286, 1, 0, 1}, {15, 282, 18, 49, 316, 1, 0, 1}, {16, 282, 18, 30, 347, 1, 0, 1}, {17, 282, 18, 63, 349, 1, 0, 1}, {18, 282, 19, 237, 314, 1, 0, 1}, {19, 282, 19, 237, 345, 1, 0, 1}, {20, 282, 19, 240, 412, 1, 0, 1}, {21, 282, 19, 272, 429, 1, 0, 1}, {22, 282, 19, 304, 429, 1, 0, 1}, {23, 284, 1, 385, 142, 1, 0, 1}, {24, 284, 4, 385, 142, 1, 0, 1}, {25, 247, 0, 406, 154, 1, 0, 1}, {26, 247, 0, 439, 204, 1, 0, 1}, {27, 247, 0, 600, 317, 1, 0, 1}, {28, 259, 8, 214, 135, 0, 0, 1}, {29, 326, 0, 220, 155, 0, 0, 1}, {30, 83, 1, 633, 70, 0, 0, 1}});
    private static final RoomDefinition SCENE5_ROOM3_INTRO = WorldRoomCatalog.definition(5, 3, 64, new int[][]{{0, 270, 0, 335, 160, 1, 0, 1}, {1, 270, 3, 110, 384, 1, 0, 1}, {2, 270, 1, 584, 350, 1, 0, 1}, {3, 271, 0, 110, 393, 1, 0, 0}, {4, 314, 0, 584, 351, 1, 0, 0}, {5, 273, 20, 61, 129, 1, 0, 1}, {6, 273, 20, 159, 128, 1, 0, 1}, {7, 273, 20, 511, 127, 1, 0, 1}, {8, 273, 20, 608, 129, 1, 0, 1}, {9, 243, 0, 104, 81, 1, 0, 1}, {10, 243, 0, 552, 80, 1, 0, 1}, {11, 273, 0, 24, 110, 1, 0, 1}, {12, 273, 1, 41, 192, 1, 0, 1}, {13, 273, 1, 23, 223, 1, 0, 1}, {14, 273, 14, 69, 207, 1, 0, 1}, {15, 273, 14, 55, 219, 1, 0, 1}, {16, 273, 3, 60, 240, 1, 0, 1}, {17, 273, 19, 100, 187, 1, 0, 1}, {18, 275, 0, 97, 202, 1, 0, 1}, {19, 275, 0, 80, 234, 1, 0, 1}, {20, 273, 3, 285, 252, 1, 0, 1}, {21, 273, 1, 310, 255, 1, 0, 1}, {22, 275, 0, 331, 248, 1, 0, 1}, {23, 273, 1, 359, 256, 1, 0, 1}, {24, 273, 3, 384, 254, 1, 0, 1}, {25, 273, 16, 135, 476, 1, 0, 1}, {26, 273, 17, 199, 475, 1, 0, 1}, {27, 273, 12, 370, 478, 1, 0, 1}, {28, 273, 13, 306, 479, 1, 0, 1}, {29, 273, 16, 471, 475, 1, 0, 1}, {30, 273, 17, 537, 474, 1, 0, 1}, {31, 243, 0, 663, 303, 1, 0, 1}, {32, 273, 15, 645, 430, 1, 0, 1}, {33, 275, 0, 624, 425, 1, 0, 1}, {34, 273, 0, 631, 465, 1, 0, 1}, {35, 273, 0, 663, 463, 1, 0, 1}, {36, 289, 8, 337, 368, 1, 0, 1}, {37, 223, 1, 167, 481, 1, 1, 2}, {38, 223, 1, 339, 478, 1, 1, 2}, {39, 223, 1, 503, 481, 1, 1, 2}, {40, 271, 0, 335, 163, 1, 0, 2}, {41, 65, 0, 340, 382, 0, 0, 1}, {42, 31, 2, 279, 416, 0, 0, 1}, {43, 31, 2, 343, 416, 0, 0, 1}, {44, 31, 2, 376, 417, 0, 0, 1}, {45, 31, 2, 409, 418, 0, 0, 1}, {46, 31, 2, 311, 416, 0, 0, 1}, {47, 30, 2, 279, 447, 0, 0, 1}, {48, 30, 2, 312, 450, 0, 0, 1}, {49, 30, 2, 345, 448, 0, 0, 1}, {50, 30, 2, 379, 449, 0, 0, 1}, {51, 30, 2, 410, 449, 0, 0, 1}, {53, 13, 0, 52, 398, 1, 1, 1}, {54, 30, 2, 279, 473, 0, 0, 0}, {55, 30, 2, 410, 474, 0, 0, 0}, {56, 7, 1, 360, 192, 0, 1, 1}, {57, 342, 1, 111, 344, 1, 0, 0}, {58, 342, 0, 586, 318, 1, 0, 0}, {59, 17, 0, 168, 401, 1, 1, 1}, {60, 30, 4, 120, 207, 1, 3, 1}, {61, 31, 4, 137, 222, 1, 3, 1}, {62, 32, 1, 57, 433, 1, 3, 1}, {63, 29, 1, 42, 448, 1, 1, 1}, {64, 29, 1, 122, 239, 1, 0, 1}, {65, 31, 0, 600, 174, 1, 1, 1}, {66, 31, 2, 601, 210, 1, 1, 1}});
    private static final RoomDefinition SCENE1_ROOM0 = WorldRoomCatalog.definition(1, 0, 2, new int[][]{{0, 208, 1, 354, 150, 1, 0, 1}, {1, 208, 1, 52, 224, 1, 0, 1}, {2, 208, 1, 201, 86, 1, 0, 1}, {3, 213, 0, 192, 81, 1, 0, 0}, {4, 213, 0, 45, 220, 1, 0, 0}, {5, 213, 0, 346, 145, 1, 0, 0}, {6, 339, 0, 41, 30, 1, 0, 1}, {7, 339, 0, 42, 80, 1, 0, 1}, {8, 200, 1, 121, 48, 1, 0, 1}, {9, 200, 1, 282, 49, 1, 0, 1}, {10, 200, 1, 326, 49, 1, 0, 1}, {11, 200, 1, 370, 49, 1, 0, 1}, {12, 200, 1, 414, 50, 1, 0, 1}, {13, 225, 1, 73, 17, 1, 0, 2}, {14, 225, 0, 313, 63, 1, 0, 2}, {15, 225, 1, 392, 224, 1, 0, 2}, {16, 225, 0, 297, 273, 1, 0, 2}, {17, 225, 0, 122, 113, 1, 0, 2}, {18, 202, 0, 136, 127, 1, 0, 1}, {19, 202, 1, 260, 128, 1, 0, 1}, {20, 209, 0, 297, 145, 1, 0, 1}, {21, 230, 0, 53, 146, 1, 0, 0}, {22, 200, 1, -5, 278, 1, 0, 1}, {23, 200, 1, -5, 319, 1, 0, 1}, {24, 200, 1, 40, 321, 1, 0, 1}, {25, 200, 1, 89, 321, 1, 0, 1}, {26, 200, 1, 136, 321, 1, 0, 1}, {27, 200, 1, 326, 321, 1, 0, 1}, {28, 198, 0, 198, 272, 1, 0, 1}, {29, 202, 3, 292, 249, 1, 0, 1}, {30, 223, 3, 408, 273, 1, 1, 3}, {31, 223, 1, 200, 318, 1, 1, 2}, {32, 211, 1, 234, 95, 1, 0, 1}, {33, 10, 0, 127, 79, 1, 1, 1}, {34, 9, 0, 88, 234, 1, 1, 1}, {35, 38, 0, 294, 175, 1, 1, 1}, {36, 74, 1, 152, 212, 0, 1, 1}, {37, 201, 0, 200, 316, 1, 0, 1}, {38, 66, 1, 153, 233, 0, 1, 1}, {39, 16, 1, 148, 179, 0, 1, 1}, {40, 81, 1, 142, 249, 0, 1, 1}, {41, 69, 1, 124, 186, 0, 1, 1}, {42, 50, 1, 134, 202, 0, 1, 1}, {43, 53, 0, 159, 144, 0, 1, 1}, {44, 55, 1, 128, 231, 0, 1, 1}, {45, 54, 0, 242, 152, 0, 1, 1}, {46, 39, 1, 263, 170, 0, 1, 1}, {47, 40, 0, 131, 149, 0, 1, 1}, {48, 25, 0, 180, 153, 0, 1, 1}, {49, 23, 0, 208, 131, 0, 1, 1}, {50, 17, 0, 223, 160, 0, 1, 1}, {51, 66, 0, 383, 207, 1, 1, 1}, {52, 51, 0, 200, 190, 1, 1, 1}, {53, 137, 0, 149, 153, 0, 1, 1}, {54, 102, 0, 198, 148, 0, 1, 1}, {55, 92, 0, 246, 155, 0, 1, 1}, {56, 51, 0, 61, 234, 0, 1, 1}, {57, 6, 2, 224, 224, 0, 1, 1}});
    private static final RoomDefinition SCENE1_ROOM1 = WorldRoomCatalog.definition(1, 1, 5, new int[][]{{0, 205, 0, 7, 26, 1, 0, 1}, {1, 200, 1, 56, 52, 1, 0, 1}, {2, 200, 1, 103, 30, 1, 0, 1}, {3, 200, 1, 152, 30, 1, 0, 1}, {4, 200, 1, 200, 30, 1, 0, 1}, {5, 204, 0, 233, 40, 1, 0, 1}, {6, 200, 0, 244, 66, 1, 0, 1}, {7, 200, 0, 257, 97, 1, 0, 1}, {8, 200, 0, 243, 128, 1, 0, 1}, {9, 200, 1, 297, 129, 1, 0, 1}, {10, 200, 1, 342, 95, 1, 0, 1}, {11, 204, 1, 348, 116, 1, 0, 1}, {12, 200, 1, 326, 146, 1, 0, 1}, {13, 205, 1, 279, 138, 1, 0, 1}, {14, 200, 1, 260, 156, 1, 0, 1}, {15, 225, 1, 440, 16, 1, 0, 2}, {16, 225, 1, 280, 34, 1, 0, 2}, {17, 225, 1, 360, 143, 1, 0, 2}, {18, 225, 1, 7, 176, 1, 0, 2}, {19, 225, 1, 168, 254, 1, 0, 2}, {20, 225, 0, 27, 65, 1, 0, 2}, {21, 225, 0, 232, 272, 1, 0, 2}, {22, 200, 0, 356, 192, 1, 0, 1}, {23, 200, 0, 368, 225, 1, 0, 1}, {24, 328, 0, 361, 234, 1, 0, 1}, {25, 243, 0, 312, 32, 1, 0, 2}, {26, 200, 1, 451, 130, 1, 0, 1}, {27, 200, 0, 438, 163, 1, 0, 1}, {28, 200, 0, 452, 257, 1, 0, 1}, {29, 200, 1, 454, 289, 1, 0, 1}, {30, 200, 0, 405, 355, 1, 0, 1}, {31, 200, 1, 311, 354, 1, 0, 1}, {32, 200, 0, 54, 128, 1, 0, 1}, {33, 200, 1, 55, 167, 1, 0, 1}, {34, 200, 1, 55, 205, 1, 0, 1}, {35, 200, 1, 22, 224, 1, 0, 1}, {36, 202, 2, 56, 223, 1, 0, 1}, {37, 223, 2, 19, 273, 1, 1, 1}, {38, 200, 1, 23, 322, 1, 0, 1}, {39, 200, 0, 100, 338, 1, 0, 1}, {40, 200, 1, 152, 116, 1, 0, 1}, {41, 200, 1, 151, 163, 1, 0, 1}, {42, 204, 1, 157, 199, 1, 0, 1}, {43, 200, 1, 148, 226, 1, 0, 1}, {44, 243, 0, 208, 240, 1, 0, 3}, {45, 204, 0, 249, 253, 1, 0, 1}, {46, 200, 0, 243, 322, 1, 0, 1}, {47, 205, 0, 150, 315, 1, 0, 1}, {48, 140, 0, 118, 52, 1, 1, 1}, {49, 23, 0, 97, 60, 1, 1, 1}, {50, 120, 0, 409, 176, 1, 1, 1, 0, 7}});
    private static final RoomDefinition SCENE1_ROOM2 = WorldRoomCatalog.definition(1, 2, 6, new int[][]{{0, 200, 1, 70, 49, 1, 0, 1}, {1, 200, 1, 167, 51, 1, 0, 1}, {2, 223, 0, 120, 23, 1, 1, 0}, {3, 223, 1, 121, 320, 1, 1, 2}, {4, 243, 0, 216, 33, 1, 0, 1}, {5, 225, 0, 97, 61, 1, 0, 2}, {6, 225, 0, 216, 80, 1, 0, 2}, {7, 225, 0, 24, 239, 1, 0, 2}, {8, 225, 0, 53, 319, 1, 0, 2}, {9, 225, 1, 87, 143, 1, 0, 2}, {10, 225, 1, 10, 256, 1, 0, 2}, {11, 225, 1, 5, 130, 1, 0, 2}, {12, 200, 1, 71, 95, 1, 0, 1}, {13, 200, 1, 168, 97, 0, 0, 1}, {14, 328, 0, 73, 137, 1, 0, 1}, {15, 204, 1, 12, 56, 1, 0, 1}, {16, 205, 1, 23, 72, 1, 0, 1}, {17, 200, 1, 168, 175, 1, 0, 1}, {18, 200, 1, 174, 216, 1, 0, 1}, {19, 204, 0, 172, 262, 1, 0, 1}, {20, 205, 0, 167, 279, 1, 0, 1}, {21, 200, 1, 167, 322, 1, 0, 1}, {22, 204, 1, 236, 312, 1, 0, 1}, {23, 200, 0, 72, 226, 1, 0, 1}, {24, 200, 1, 68, 272, 1, 0, 1}, {25, 243, 0, 56, 288, 1, 0, 1}, {26, 140, 0, 29, 119, 1, 1, 1}, {27, 54, 0, 22, 144, 1, 1, 1}, {28, 14, 0, 214, 229, 1, 1, 1}, {29, 86, 0, 199, 194, 1, 1, 1}});
    private static final RoomDefinition SCENE1_ROOM3 = WorldRoomCatalog.definition(1, 3, 8, new int[][]{{0, 244, 0, 329, 32, 1, 1, 2}, {1, 205, 0, 135, 26, 1, 0, 1}, {2, 328, 0, 25, 10, 1, 0, 1}, {3, 328, 0, 89, 41, 1, 0, 1}, {4, 328, 0, 40, 265, 1, 0, 1}, {5, 204, 1, 44, 45, 1, 0, 1}, {6, 205, 1, 8, 60, 1, 0, 1}, {7, 205, 0, 391, 183, 1, 0, 1}, {8, 204, 0, 393, 43, 1, 0, 1}, {9, 204, 1, 26, 250, 1, 0, 1}, {10, 328, 0, 120, 328, 1, 0, 1}, {11, 205, 1, 216, 281, 1, 0, 1}, {12, 200, 1, 247, 51, 1, 0, 1}, {13, 225, 1, 121, 32, 1, 0, 2}, {14, 225, 1, 56, 46, 1, 0, 2}, {15, 225, 1, 133, 62, 1, 0, 2}, {16, 225, 1, 10, 161, 1, 0, 2}, {17, 225, 1, 7, 303, 1, 0, 2}, {18, 225, 1, 80, 284, 1, 0, 2}, {19, 225, 1, 164, 316, 1, 0, 2}, {20, 225, 1, 358, 53, 1, 0, 2}, {21, 225, 1, 388, 121, 1, 0, 2}, {22, 225, 1, 205, 246, 1, 0, 2}, {23, 225, 1, 250, 208, 1, 0, 2}, {24, 223, 0, 201, 29, 1, 1, 0}, {25, 223, 3, 397, 273, 1, 1, 3}, {26, 200, 1, 247, 82, 1, 0, 1}, {27, 200, 0, 67, 339, 1, 0, 1}, {28, 200, 0, 147, 290, 1, 0, 1}, {29, 200, 0, 196, 355, 1, 0, 1}, {30, 200, 1, 183, 178, 1, 0, 1}, {31, 200, 1, 231, 177, 1, 0, 1}, {32, 200, 1, 279, 177, 1, 0, 1}, {33, 203, 0, 65, 98, 1, 1, 0}, {34, 200, 1, 183, 226, 1, 0, 1}, {35, 200, 1, 278, 228, 1, 0, 1}, {36, 200, 1, 279, 273, 1, 0, 1}, {37, 204, 1, 284, 297, 1, 0, 1}, {38, 200, 1, 294, 324, 1, 0, 1}, {39, 200, 1, 343, 323, 1, 0, 1}, {40, 200, 1, 390, 323, 1, 0, 1}, {41, 200, 0, 418, 69, 1, 0, 1}, {42, 202, 1, 357, 223, 1, 0, 1}, {43, 289, 5, 26, 143, 1, 0, 1}, {44, 289, 4, 107, 141, 1, 0, 1}, {45, 289, 5, 25, 191, 1, 0, 1}, {46, 289, 4, 107, 193, 1, 0, 1}, {47, 243, 0, 233, 191, 1, 0, 2}, {48, 5, 1, 13, 186, 0, 1, 1}, {49, 6, 2, 196, 90, 0, 1, 1}, {50, 83, 2, 182, 85, 0, 1, 1}, {51, 148, 0, 361, 98, 1, 1, 1}, {52, 14, 0, 354, 112, 1, 1, 1}, {53, 30, 0, 188, 52, 0, 1, 1}, {54, 30, 0, 188, 22, 0, 1, 1}, {55, 30, 0, 214, 22, 0, 1, 1}, {56, 30, 0, 214, 52, 0, 1, 1}, {57, 73, 0, 401, 130, 0, 1, 1}, {58, 6, 0, 143, 168, 0, 1, 1}, {59, 5, 2, 144, 236, 0, 1, 1}, {60, 7, 0, 76, 192, 0, 1, 1}, {61, 7, 0, 127, 56, 0, 1, 1}, {62, 83, 1, 222, 106, 0, 0, 2}});
    private static final RoomDefinition SCENE1_ROOM4 = WorldRoomCatalog.definition(1, 4, 7, new int[][]{{0, 200, 0, 0, 65, 1, 0, 1}, {1, 200, 0, 21, 147, 1, 0, 1}, {2, 200, 0, 188, 34, 1, 0, 1}, {3, 200, 0, 241, 35, 1, 0, 1}, {4, 200, 0, 286, 34, 1, 0, 1}, {5, 200, 0, 324, 50, 1, 0, 1}, {6, 200, 0, 359, 66, 1, 0, 1}, {7, 200, 0, 359, 98, 1, 0, 1}, {8, 200, 0, 360, 131, 1, 0, 1}, {9, 204, 0, 364, 149, 1, 0, 1}, {10, 200, 0, 360, 183, 1, 0, 1}, {11, 200, 0, 359, 216, 1, 0, 1}, {12, 200, 0, 131, 130, 1, 0, 1}, {13, 200, 0, 164, 130, 1, 0, 1}, {14, 200, 0, 198, 131, 1, 0, 1}, {15, 200, 0, 227, 131, 1, 0, 1}, {16, 200, 0, 258, 130, 1, 0, 1}, {17, 223, 2, 16, 273, 1, 1, 1}, {18, 200, 0, 130, 165, 1, 0, 1}, {19, 204, 1, 134, 178, 1, 0, 1}, {20, 200, 0, 133, 212, 1, 0, 1}, {21, 200, 0, 194, 194, 1, 0, 1}, {22, 200, 0, 227, 227, 1, 0, 1}, {23, 202, 1, 359, 239, 1, 0, 1}, {24, 225, 0, 119, 318, 1, 0, 2}, {25, 225, 1, 167, 205, 1, 0, 2}, {26, 225, 1, 245, 286, 1, 0, 2}, {27, 225, 1, 23, 15, 1, 0, 2}, {28, 225, 0, 393, 190, 1, 0, 2}, {29, 205, 0, 103, 31, 1, 0, 1}, {30, 243, 0, 240, 144, 1, 0, 2}, {31, 200, 0, 131, 244, 1, 0, 1}, {32, 200, 0, 287, 148, 1, 0, 1}, {33, 223, 3, 401, 273, 1, 1, 3}, {34, 328, 0, 39, 233, 1, 0, 1}, {35, 200, 0, 288, 177, 1, 0, 1}, {36, 200, 0, 291, 209, 1, 0, 1}, {37, 200, 0, 258, 226, 1, 0, 1}, {38, 200, 0, 163, 259, 1, 0, 1}, {39, 200, 0, 133, 275, 1, 0, 1}, {40, 200, 0, 243, 274, 1, 0, 1}, {41, 205, 0, 262, 279, 1, 0, 1}, {42, 200, 0, 289, 291, 1, 0, 1}, {43, 200, 0, 324, 323, 1, 0, 1}, {44, 200, 0, 355, 322, 1, 0, 1}, {45, 202, 3, 116, 301, 1, 0, 1}, {46, 200, 0, 19, 323, 1, 0, 1}, {47, 200, 0, 52, 323, 1, 0, 1}, {48, 200, 0, 84, 323, 1, 0, 1}, {49, 208, 1, 437, 118, 1, 0, 1}, {50, 213, 0, 426, 113, 1, 0, 0}, {51, 200, 0, 136, 34, 1, 0, 1}, {52, 86, 0, 160, 40, 1, 1, 1}, {53, 14, 0, 182, 57, 1, 1, 1}});
    private static final RoomDefinition SCENE1_ROOM5 = WorldRoomCatalog.definition(1, 5, 9, new int[][]{{0, 208, 1, 164, 84, 1, 0, 1}, {1, 208, 1, 27, 114, 1, 0, 1}, {2, 213, 0, 156, 79, 1, 0, 0}, {3, 213, 0, 17, 109, 1, 0, 1}, {4, 209, 0, 204, 85, 1, 0, 1}, {5, 328, 0, 248, 89, 1, 0, 1}, {6, 225, 0, 18, 184, 1, 0, 2}, {7, 225, 1, 217, 257, 1, 0, 2}, {8, 230, 0, 25, 39, 1, 0, 0}, {9, 200, 0, 84, 147, 1, 0, 1}, {10, 200, 0, 84, 177, 1, 0, 1}, {11, 200, 0, 52, 177, 1, 0, 1}, {12, 200, 0, 52, 243, 1, 0, 1}, {13, 200, 0, 84, 243, 1, 0, 1}, {14, 200, 0, 85, 325, 1, 0, 1}, {15, 200, 0, 193, 176, 1, 0, 1}, {16, 200, 0, 226, 176, 1, 0, 1}, {17, 217, 0, 210, 221, 1, 0, 1}, {18, 339, 0, 209, 285, 1, 0, 1}, {19, 339, 0, 210, 330, 1, 0, 1}, {20, 223, 1, 137, 313, 1, 1, 2}, {21, 223, 2, 17, 273, 1, 1, 1}, {22, 206, 0, 303, 264, 1, 0, 1}, {23, 206, 1, 335, 299, 1, 0, 1}, {24, 211, 0, 294, 112, 1, 0, 1}, {25, 211, 0, 295, 160, 1, 0, 1}, {26, 68, 0, 265, 113, 1, 1, 1, 0, 16}, {27, 52, 1, 168, 197, 1, 1, 1}, {28, 54, 1, 166, 232, 1, 1, 1}, {29, 24, 0, 120, 209, 1, 1, 1, 0, 17}});
    private static final RoomDefinition SCENE1_ROOM6 = WorldRoomCatalog.definition(1, 6, 1, new int[][]{{0, 223, 0, 121, 27, 1, 1, 0}, {1, 339, 0, 194, 15, 1, 0, 1}, {2, 339, 0, 195, 62, 1, 0, 1}, {3, 225, 0, 24, 74, 1, 0, 2}, {4, 225, 1, 40, 146, 1, 0, 2}, {5, 225, 1, 120, 210, 1, 0, 2}, {6, 225, 1, 134, 175, 1, 0, 2}, {7, 225, 0, 226, 193, 1, 0, 2}, {8, 200, 0, 68, 49, 1, 0, 1}, {9, 200, 0, 68, 82, 1, 0, 1}, {10, 200, 0, 68, 112, 1, 0, 1}, {11, 200, 0, 68, 145, 1, 0, 1}, {12, 200, 0, 68, 176, 1, 0, 1}, {13, 200, 0, 163, 82, 1, 0, 1}, {14, 200, 0, 163, 108, 1, 0, 1}, {15, 200, 0, 163, 146, 1, 0, 1}, {16, 200, 0, 163, 179, 1, 0, 1}, {17, 328, 0, 167, 199, 1, 0, 1}, {18, 191, 8, 112, 246, 1, 0, 2}, {19, 191, 8, 112, 270, 1, 0, 2}, {20, 191, 8, 111, 295, 1, 0, 2}, {21, 191, 8, 112, 319, 1, 0, 2}, {22, 223, 1, 111, 307, 1, 1, 2}, {23, 243, 0, 216, 129, 1, 0, 2}, {24, 95, 0, 32, 114, 1, 1, 1}, {25, 10, 0, 23, 129, 1, 1, 1}, {26, 112, 0, 209, 201, 1, 1, 1}, {27, 37, 0, 205, 218, 1, 1, 1}});
    private static final RoomDefinition SCENE11_ROOM4 = WorldRoomCatalog.definition(11, 4, 4, new int[][]{{0, 223, 1, 87, 320, 1, 1, 2}, {1, 228, 2, 175, 80, 1, 0, 1}, {2, 227, 0, 41, 80, 1, 0, 1}, {3, 236, 0, 23, 271, 1, 0, 1}, {4, 236, 0, 23, 287, 1, 0, 1}, {5, 235, 0, 81, 61, 1, 0, 1}, {6, 228, 1, 186, 219, 1, 0, 1}, {7, 234, 1, 161, 221, 1, 0, 1}, {8, 234, 0, 210, 221, 1, 0, 1}, {9, 67, 0, 66, 112, 1, 1, 1}, {10, 66, 0, 98, 112, 1, 1, 1}, {11, 243, 0, 217, 96, 1, 0, 1}});
    private static final RoomDefinition SCENE11_ROOM5 = WorldRoomCatalog.definition(11, 5, 21, new int[][]{{0, 223, 1, 96, 320, 1, 1, 2}, {1, 228, 2, 176, 79, 1, 0, 1}, {2, 235, 0, 32, 58, 1, 0, 1}, {3, 235, 0, 64, 59, 1, 0, 1}, {4, 233, 0, 144, 238, 1, 0, 1}, {5, 233, 0, 176, 238, 1, 0, 1}, {6, 233, 0, 208, 237, 1, 0, 1}, {7, 234, 0, 25, 253, 1, 0, 1}, {8, 50, 0, 163, 113, 1, 1, 1}, {9, 243, 0, 24, 96, 1, 0, 1}});
    private static final RoomDefinition SCENE11_ROOM6 = WorldRoomCatalog.definition(11, 6, 74, new int[][]{{0, 223, 1, 88, 320, 1, 1, 2}, {1, 226, 0, 192, 81, 1, 0, 1}, {2, 227, 0, 40, 81, 1, 0, 1}, {3, 24, 0, 61, 196, 1, 1, 1}, {4, 25, 0, 97, 196, 1, 1, 1}, {5, 229, 1, 80, 226, 1, 0, 1}, {6, 229, 0, 113, 113, 1, 0, 1}, {7, 235, 0, 200, 206, 1, 0, 1}, {8, 229, 2, 46, 197, 1, 0, 0}, {9, 229, 4, 127, 191, 1, 0, 0}, {10, 229, 5, 85, 77, 1, 0, 0}, {11, 229, 3, 114, 198, 1, 0, 0}, {12, 229, 2, 129, 85, 1, 0, 0}});
    private static final RoomDefinition SCENE11_ROOM7 = WorldRoomCatalog.definition(11, 7, 77, new int[][]{{0, 237, 1, 176, 124, 1, 0, 1}, {1, 236, 0, 136, 223, 1, 0, 1}, {2, 236, 0, 152, 223, 1, 0, 1}, {3, 236, 0, 23, 255, 1, 0, 1}, {4, 234, 0, 47, 61, 1, 0, 1}, {5, 233, 0, 208, 222, 1, 0, 1}, {6, 226, 3, 58, 110, 1, 0, 1}, {7, 223, 1, 104, 320, 1, 1, 2}, {8, 37, 0, 112, 111, 1, 1, 1}});

    private WorldRoomCatalog() {
    }

    public static RoomDefinition scene7Room2Intro() {
        return SCENE7_ROOM2_INTRO;
    }

    public static RoomDefinition introRoom1() {
        return INTRO_ROOM1;
    }

    public static RoomDefinition scene5Room3Intro() {
        return SCENE5_ROOM3_INTRO;
    }

    public static RoomDefinition room(int n, int n2) {
        if (n == 1) {
            switch (n2) {
                case 0: {
                    return SCENE1_ROOM0;
                }
                case 1: {
                    return SCENE1_ROOM1;
                }
                case 2: {
                    return SCENE1_ROOM2;
                }
                case 3: {
                    return SCENE1_ROOM3;
                }
                case 4: {
                    return SCENE1_ROOM4;
                }
                case 5: {
                    return SCENE1_ROOM5;
                }
                case 6: {
                    return SCENE1_ROOM6;
                }
            }
            return null;
        }
        if (n == 2 && n2 >= 0 && n2 <= 7) {
            return n2 <= 3 ? BichThuyRoomCatalog.room(n, n2) : BichThuyWs3RoomCatalog.room(n, n2);
        }
        if (n == 9) {
            if (n2 == 7) {
                return BlcC4RoomCatalog.room(n, n2);
            }
            if (n2 == 6) {
                return PhoenixC3RoomCatalog.room(n, n2);
            }
            if (n2 == 0) {
                return BichThuyWs3RoomCatalog.room(n, n2);
            }
            if (n2 == 1) {
                return NguyenMocC2RoomCatalog.room(n, n2);
            }
            if (n2 == 2 || n2 == 3) {
                return NiemThoC3RoomCatalog.room(n, n2);
            }
            if (n2 == 4) {
                return HacThachC2RoomCatalog.room(n, n2);
            }
            if (n2 == 5) {
                return HacThachC3RoomCatalog.room(n, n2);
            }
        }
        if (n == 10) {
            if (n2 == 0) {
                return XhtC3RoomCatalog.room(n, n2);
            }
            if (n2 == 12) {
                return XhtC2RoomCatalog.room(n, n2);
            }
            if (n2 >= 1 && n2 <= 4) {
                return BlcC2RoomCatalog.room(n, n2);
            }
            if (n2 >= 5 && n2 <= 8) {
                return BlcC3RoomCatalog.room(n, n2);
            }
            if (n2 >= 9 && n2 <= 11) {
                return BichThuyC4DependencyRoomCatalog.room(n, n2);
            }
            if (n2 == 13 || n2 == 14) {
                return PhoenixC1RoomCatalog.room(n, n2);
            }
        }
        if (n == 6 && (n2 == 0 || n2 == 1)) {
            return PhoenixC3RoomCatalog.room(n, n2);
        }
        if (n == 7) {
            if (n2 == 0 || n2 == 1) {
                return BlcC4RoomCatalog.room(n, n2);
            }
            if (n2 >= 7 && n2 <= 12) {
                return BlcC3RoomCatalog.room(n, n2);
            }
            if (n2 == 4) {
                return BlcC2RoomCatalog.room(n, n2);
            }
            if (n2 == 6) {
                return PhoenixC4RoomCatalog.room(n, n2);
            }
            if (n2 == 2 || n2 == 3 || n2 == 5) {
                return BlcC1RoomCatalog.room(n, n2);
            }
        }
        if (n == 8) {
            if (n2 == 0) {
                return XhtC4RoomCatalog.room(n, n2);
            }
            if (n2 >= 1 && n2 <= 5) {
                return Sc8C1RoomCatalog.room(n, n2);
            }
            if (n2 == 6) {
                return Sc8C2RoomCatalog.room(n, n2);
            }
            return null;
        }
        if (n == 3 && n2 >= 0 && n2 <= 7) {
            return n2 <= 3 ? NguyenMocRoomCatalog.room(n, n2) : NguyenMocC4RoomCatalog.room(n, n2);
        }
        if (n == 4) {
            if (n2 == 0) {
                return NguyenMocC4RoomCatalog.room(n, n2);
            }
            if (n2 == 5) {
                return NiemThoC2RoomCatalog.room(n, n2);
            }
            if (n2 >= 6 && n2 <= 8) {
                return NiemThoC3RoomCatalog.room(n, n2);
            }
            if (n2 >= 9 && n2 <= 12) {
                return NiemThoC4RoomCatalog.room(n, n2);
            }
            return NiemThoC1RoomCatalog.room(n, n2);
        }
        if (n == 5) {
            if (n2 >= 0 && n2 <= 2) {
                return HacThachC1RoomCatalog.room(n, n2);
            }
            if (n2 == 3) {
                return HacThachC2RoomCatalog.room(n, n2);
            }
            if (n2 == 4 || n2 == 5) {
                return HacThachC3RoomCatalog.room(n, n2);
            }
            if (n2 == 6) {
                return HacThachC4RoomCatalog.room(n, n2);
            }
        }
        if (n == 11) {
            switch (n2) {
                case 3: 
                case 28: {
                    return BlcC1RoomCatalog.room(n, n2);
                }
                case 2: {
                    return PhoenixC4RoomCatalog.room(n, n2);
                }
                case 0: 
                case 1: 
                case 13: {
                    return NguyenMocC2RoomCatalog.room(n, n2);
                }
                case 12: {
                    return NguyenMocC3RoomCatalog.room(n, n2);
                }
                case 16: {
                    return NguyenMocC4RoomCatalog.room(n, n2);
                }
                case 17: {
                    return NiemThoC1RoomCatalog.room(n, n2);
                }
                case 18: 
                case 19: 
                case 20: 
                case 21: 
                case 22: {
                    return NiemThoC2RoomCatalog.room(n, n2);
                }
                case 23: 
                case 24: {
                    return HacThachC1RoomCatalog.room(n, n2);
                }
                case 25: {
                    return HacThachC2RoomCatalog.room(n, n2);
                }
                case 26: 
                case 27: {
                    return HacThachC3RoomCatalog.room(n, n2);
                }
                case 4: {
                    return SCENE11_ROOM4;
                }
                case 5: {
                    return SCENE11_ROOM5;
                }
                case 6: {
                    return SCENE11_ROOM6;
                }
                case 7: {
                    return SCENE11_ROOM7;
                }
                case 8: 
                case 9: 
                case 10: 
                case 11: {
                    return BichThuyRoomCatalog.room(n, n2);
                }
                case 14: {
                    return BichThuyWs3RoomCatalog.room(n, n2);
                }
            }
            return null;
        }
        return null;
    }

    public static boolean supportsTransition(int n, int n2) {
        return WorldRoomCatalog.room(n, n2) != null;
    }

    static RoomDefinition definition(int n, int n2, int n3, int[][] nArray) {
        ActorDefinition[] actorDefinitionArray = new ActorDefinition[nArray.length];
        for (int i = 0; i < nArray.length; ++i) {
            int[] nArray2 = nArray[i];
            if (nArray2.length != 8 && nArray2.length != 9 && nArray2.length != 10 && nArray2.length != 11) {
                throw new IllegalArgumentException("Expected 8, 9, 10 or 11 actor columns for [" + n + "," + n2 + "] row=" + i);
            }
            int n4 = nArray2.length >= 9 ? nArray2[8] : WorldRoomCatalog.sourceKindFor(n, n2, nArray2[0]);
            actorDefinitionArray[i] = new ActorDefinition(nArray2[0], nArray2[1], nArray2[2], nArray2[3], nArray2[4], nArray2[5] == 1, nArray2[6], nArray2[7], n4, nArray2.length >= 10 ? nArray2[9] : 0, nArray2.length == 11 ? nArray2[10] : (n4 == 1 ? nArray2[7] : -1));
        }
        return new RoomDefinition(n, n2, n3, actorDefinitionArray);
    }

    private static int sourceKindFor(int n, int n2, int n3) {
        if (n == 1) {
            switch (n2) {
                case 0: {
                    return WorldRoomCatalog.contains(n3, 3, 4, 5, 30, 31) ? 1 : 0;
                }
                case 1: {
                    if (WorldRoomCatalog.contains(n3, 25, 44)) {
                        return 3;
                    }
                    return n3 == 37 ? 1 : 0;
                }
                case 2: {
                    if (WorldRoomCatalog.contains(n3, 4, 25)) {
                        return 3;
                    }
                    return WorldRoomCatalog.contains(n3, 2, 3) ? 1 : 0;
                }
                case 3: {
                    if (WorldRoomCatalog.contains(n3, 0, 47)) {
                        return 3;
                    }
                    return WorldRoomCatalog.contains(n3, 24, 25, 33) ? 1 : 0;
                }
                case 4: {
                    if (n3 == 30) {
                        return 3;
                    }
                    return WorldRoomCatalog.contains(n3, 17, 33, 50) ? 1 : 0;
                }
                case 5: {
                    return WorldRoomCatalog.contains(n3, 2, 20, 21) ? 1 : 0;
                }
                case 6: {
                    if (n3 == 23) {
                        return 3;
                    }
                    return WorldRoomCatalog.contains(n3, 0, 22) ? 1 : 0;
                }
            }
            return 0;
        }
        if (n == 11) {
            switch (n2) {
                case 4: {
                    return n3 == 0 ? 1 : (n3 == 11 ? 3 : 0);
                }
                case 5: {
                    return n3 == 0 ? 1 : (n3 == 9 ? 3 : 0);
                }
                case 6: {
                    return n3 == 0 ? 1 : 0;
                }
                case 7: {
                    return n3 == 7 ? 1 : 0;
                }
            }
            return 0;
        }
        return 0;
    }

    private static boolean contains(int n, int ... nArray) {
        for (int n2 : nArray) {
            if (n2 != n) continue;
            return true;
        }
        return false;
    }

    public static final class RoomDefinition {
        public final int sceneId;
        public final int roomIndex;
        public final int mapId;
        private final ActorDefinition[] actors;

        private RoomDefinition(int n, int n2, int n3, ActorDefinition[] actorDefinitionArray) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.mapId = n3;
            this.actors = actorDefinitionArray;
        }

        public int actorCount() {
            return this.actors.length;
        }

        public ActorDefinition actor(int n) {
            return this.actors[n];
        }
    }

    public static final class ActorDefinition {
        public final int id;
        public final int spriteIndex;
        public final int state;
        public final int x;
        public final int y;
        public final boolean visible;
        public final int variant;
        public final int layer;
        public final int sourceKind;
        public final int markerAnimation;
        public final int sourceTransitionDirection;

        private ActorDefinition(int n, int n2, int n3, int n4, int n5, boolean bl, int n6, int n7, int n8, int n9, int n10) {
            this.id = n;
            this.spriteIndex = n2;
            this.state = n3;
            this.x = n4;
            this.y = n5;
            this.visible = bl;
            this.variant = n6;
            this.layer = n7;
            this.sourceKind = n8;
            this.markerAnimation = n9;
            this.sourceTransitionDirection = n10;
        }
    }
}

