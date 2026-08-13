/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import vqsv.battle.BattleRequest;
import vqsv.battle.ai.BattleAiCatalog;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.BattleAiProfile;
import vqsv.game.VqsvGameRuntime;

final class VqsvBattleEventDescriptor {
    static final VqsvBattleEventDescriptor SCENE1_ROOM1_GROUP0_BUNNY = new VqsvBattleEventDescriptor("scene1 room1 group0 Bunny", 1, 1, 0, -1, new int[]{34, 5, 1}, new int[]{0, 1}, new int[]{0, 0}, new int[]{12, 0, 0}, false, false);
    static final VqsvBattleEventDescriptor SCENE1_ROOM0_GROUP6_ELDER = new VqsvBattleEventDescriptor("scene1 room0 group6 Elder", 1, 0, 6, 52, new int[]{68, 5, 1}, new int[0], new int[]{0, 2}, new int[]{10, 10, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM3_GROUP0_SOPHIE = new VqsvBattleEventDescriptor("scene1 room3 group0 Sophie", 1, 3, 0, 56, new int[]{5, 20, 4}, new int[]{1, 1}, new int[]{0, 2}, new int[]{78, 78, 0}, false, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM1_GROUP2_MAGHULL = new VqsvBattleEventDescriptor("scene1 room1 group2 Maghull", 1, 1, 2, -1, new int[]{54, 6, 1}, new int[0], new int[]{0, 2}, new int[]{6, 6, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM2_GROUP1_LANNI = new VqsvBattleEventDescriptor("scene1 room2 group1 Lanni", 1, 2, 1, -1, new int[]{54, 5, 1}, new int[0], new int[]{0, 2}, new int[]{6, 6, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM2_GROUP2_JOHNNY = new VqsvBattleEventDescriptor("scene1 room2 group2 Johnny", 1, 2, 2, -1, new int[]{0, 6, 1}, new int[0], new int[]{0, 2}, new int[]{6, 6, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM3_GROUP5_GEORGE = new VqsvBattleEventDescriptor("scene1 room3 group5 George", 1, 3, 5, -1, new int[]{62, 6, 1}, new int[0], new int[]{0, 2}, new int[]{6, 6, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM4_GROUP0_CHALCONE = new VqsvBattleEventDescriptor("scene1 room4 group0 Chalcone", 1, 4, 0, 53, new int[]{68, 6, 2}, new int[0], new int[]{0, 2}, new int[]{9, 9, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM6_GROUP0_HARRY = new VqsvBattleEventDescriptor("scene1 room6 group0 Harry", 1, 6, 0, -1, new int[]{16, 7, 1}, new int[0], new int[]{0, 2}, new int[]{6, 6, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE1_ROOM6_GROUP1_ASIA = new VqsvBattleEventDescriptor("scene1 room6 group1 Asia", 1, 6, 1, -1, new int[]{26, 7, 1}, new int[0], new int[]{0, 2}, new int[]{6, 6, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM0_GROUP1_SOLDIERS = new VqsvBattleEventDescriptor("scene2 room0 group1 Black Dragon soldiers", 2, 0, 1, 11, new int[]{76, 7, 1, 79, 7, 1}, new int[]{1, 1}, new int[]{1, 2}, new int[]{8, 8, 0}, true, true, true, new int[]{16, 7, 1});
    static final VqsvBattleEventDescriptor SCENE2_ROOM1_GROUP1_PAYAQI = new VqsvBattleEventDescriptor("scene2 room1 group1 PaYaQi", 2, 1, 1, 59, new int[]{3, 9, 2}, new int[0], new int[]{0, 2}, new int[]{8, 8, 0}, true, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM2_GROUP0_CAPTURE = new VqsvBattleEventDescriptor("scene2 room2 group0 capture tutorial", 2, 2, 0, 12, new int[]{29, 11, 3}, new int[]{0, 1}, new int[]{0, 0}, new int[]{16, 16, 0}, true, false);
    static final VqsvBattleEventDescriptor SCENE2_ROOM4_GROUP0_RARE = VqsvBattleEventDescriptor.descriptor("scene2 room4 group0 rare pet", 2, 4, 0, -1, new int[]{52, 14, 3}, new int[]{0, 1}, new int[]{11, 0, 0}, false);
    static final VqsvBattleEventDescriptor SCENE2_ROOM4_GROUP1_KULUOLI = VqsvBattleEventDescriptor.descriptor("scene2 room4 group1 Kuluoli", 2, 4, 1, 8, new int[]{62, 14, 2, 55, 14, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM5_GROUP0_SOLDIERS = VqsvBattleEventDescriptor.descriptor("scene2 room5 group0 soldiers", 2, 5, 0, 13, new int[]{6, 13, 2}, new int[]{0, 2}, new int[]{13, 13, 0}, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM5_GROUP1_LILIA = VqsvBattleEventDescriptor.descriptor("scene2 room5 group1 Lilia", 2, 5, 1, 15, new int[]{88, 13, 2, 34, 13, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM6_GROUP0_BOEN = VqsvBattleEventDescriptor.c4Descriptor("scene2 room6 group0 Boen", 2, 6, 0, 23, new int[]{48, 14, 2, 48, 14, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM6_GROUP1_METERBENE = VqsvBattleEventDescriptor.c4Descriptor("scene2 room6 group1 Meterbene", 2, 6, 1, 25, new int[]{60, 14, 2, 58, 15, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM7_GROUP0_LANKA = VqsvBattleEventDescriptor.c4Descriptor("scene2 room7 group0 Lanka", 2, 7, 0, 41, new int[]{59, 15, 1, 62, 15, 1}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM7_GROUP1_ALI = VqsvBattleEventDescriptor.c4Descriptor("scene2 room7 group1 Ali", 2, 7, 1, 43, new int[]{22, 15, 2, 29, 16, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE2_ROOM7_GROUP2_ERIE = VqsvBattleEventDescriptor.c4Descriptor("scene2 room7 group2 Erie", 2, 7, 2, 45, new int[]{48, 16, 2, 48, 16, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE3_ROOM1_GROUP0_AUTO_CAPTURE = VqsvBattleEventDescriptor.captureDescriptor("scene3 room1 group0 automatic pet", 3, 1, 0, 51, new int[]{30, 20, 4}, new int[]{0, 1}, new int[]{10, 6, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE3_ROOM1_GROUP1_GEORGE = VqsvBattleEventDescriptor.c4Descriptor("scene3 room1 group1 George", 3, 1, 1, 53, new int[]{26, 19, 3, 24, 19, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE3_ROOM2_GROUP0_LIAN = VqsvBattleEventDescriptor.c4Descriptor("scene3 room2 group0 Lian", 3, 2, 0, 23, new int[]{29, 18, 2, 29, 19, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE3_ROOM4_GROUP0_KATE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene3 room4 group0 Kate", 3, 4, 0, 18, new int[]{24, 20, 3, 29, 21, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE3_ROOM5_GROUP0_CAPTURE = VqsvBattleEventDescriptor.captureDescriptor("scene3 room5 group0 rare pet", 3, 5, 0, 5, new int[]{2, 23, 4}, new int[]{0, 1}, new int[]{12, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE3_ROOM5_GROUP1_TONYS = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene3 room5 group1 Tonys", 3, 5, 1, 7, new int[]{16, 21, 2, 17, 22, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE3_ROOM5_GROUP2_STEPHEN = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene3 room5 group2 Stephen", 3, 5, 2, 9, new int[]{91, 22, 2, 51, 22, 2}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE10_ROOM11_GROUP0_LINH_QUANG_LOC = VqsvBattleEventDescriptor.captureDescriptor("scene10 room11 group0 Linh Quang Loc", 10, 11, 0, 0, new int[]{31, 49, 5}, new int[]{0, 1}, new int[]{15, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM11_GROUP1_LINH_QUANG_LOC = VqsvBattleEventDescriptor.captureDescriptor("scene10 room11 group1 Linh Quang Loc retry", 10, 11, 1, 0, new int[]{31, 49, 5}, new int[]{0, 1}, new int[]{11, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE8_ROOM2_GROUP0_WILD = VqsvBattleEventDescriptor.descriptor("scene8 room2 group0 wild", 8, 2, 0, 16, new int[]{45, 48, 5}, new int[]{0, 1}, new int[]{7, 0, 0}, true);
    static final VqsvBattleEventDescriptor SCENE8_ROOM4_GROUP0_WILD = VqsvBattleEventDescriptor.descriptor("scene8 room4 group0 wild", 8, 4, 0, 1, new int[]{45, 50, 5}, new int[]{0, 2}, new int[]{8, 8, 0}, true);
    static final VqsvBattleEventDescriptor SCENE8_ROOM6_GROUP0_GUARDIANS = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene8 room6 group0 four Earth guardians", 8, 6, 0, 20, new int[]{15, 52, 5, 31, 52, 5, 47, 52, 5, 63, 52, 5}, new int[]{0, 2}, new int[]{75, 75, 0}, true);
    static final VqsvBattleEventDescriptor SCENE10_ROOM12_GROUP1_CHIEN_THAN_DA = VqsvBattleEventDescriptor.captureDescriptor("scene10 room12 group1 Chien Than Da", 10, 12, 1, 29, new int[]{47, 50, 5}, new int[]{0, 1}, new int[]{19, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM12_GROUP4_CHIEN_THAN_DA = VqsvBattleEventDescriptor.captureDescriptor("scene10 room12 group4 Chien Than Da retry", 10, 12, 4, 29, new int[]{47, 50, 5}, new int[]{0, 1}, new int[]{11, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM0_GROUP1_TUONG_QUAN_GIAI = VqsvBattleEventDescriptor.captureDescriptor("scene10 room0 group1 Tuong Quan Giai", 10, 0, 1, 1, new int[]{63, 50, 5}, new int[]{0, 1}, new int[]{13, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM0_GROUP3_TUONG_QUAN_GIAI = VqsvBattleEventDescriptor.captureDescriptor("scene10 room0 group3 Tuong Quan Giai retry", 10, 0, 3, 1, new int[]{63, 50, 5}, new int[]{0, 1}, new int[]{11, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM14_GROUP0_PHOENIX = VqsvBattleEventDescriptor.c4Descriptor("scene10 room14 group0 Hoa Phuong Hoang", 10, 14, 0, 8, new int[]{15, 38, 5}, new int[]{0, 1}, new int[]{57, 57, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM0_GROUP1_LARRY = VqsvBattleEventDescriptor.descriptor("scene9 room0 group1 Larry", 9, 0, 1, 27, new int[]{56, 8, 2}, new int[]{0, 2}, new int[]{8, 11, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM0_GROUP2_PASILI = VqsvBattleEventDescriptor.descriptor("scene9 room0 group2 PasiLi", 9, 0, 2, 28, new int[]{51, 9, 2}, new int[]{0, 2}, new int[]{8, 11, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM0_GROUP3_AIDA = VqsvBattleEventDescriptor.descriptor("scene9 room0 group3 Aida", 9, 0, 3, 29, new int[]{57, 9, 2, 61, 9, 2}, new int[]{0, 2}, new int[]{8, 11, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM0_GROUP4_LEADER = VqsvBattleEventDescriptor.descriptor("scene9 room0 group4 Bich Thuy leader", 9, 0, 4, 21, new int[]{50, 10, 2, 52, 11, 2, 55, 11, 3}, new int[]{0, 2}, new int[]{7, 15, 0}, true);
    static final VqsvBattleEventDescriptor SCENE11_ROOM14_GROUP0_YAFEI = VqsvBattleEventDescriptor.descriptor("scene11 room14 group0 Yafei", 11, 14, 0, 8, new int[]{65, 14, 2, 24, 15, 2}, new int[]{0, 2}, new int[]{18, 18, 0}, true);
    static final VqsvBattleEventDescriptor SCENE11_ROOM13_GROUP2_YAFEI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene11 room13 group2 Yafei", 11, 13, 2, 9, new int[]{67, 19, 2, 25, 20, 2}, new int[]{0, 2}, new int[]{17, 17, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM1_GROUP3_OLDEN = VqsvBattleEventDescriptor.gymOp37Descriptor("scene9 room1 group3 Olden", 9, 1, 3, 23, new int[]{24, 19, 2}, new int[]{0, 2}, new int[]{8, 10, 0});
    static final VqsvBattleEventDescriptor SCENE9_ROOM1_GROUP4_MCCANQI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room1 group4 McCanQi", 9, 1, 4, 20, new int[]{16, 19, 2, 29, 20, 2}, new int[]{0, 2}, new int[]{8, 10, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM1_GROUP5_CHINIYA = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room1 group5 ChiNiya", 9, 1, 5, 19, new int[]{54, 20, 3, 27, 20, 3}, new int[]{0, 2}, new int[]{8, 10, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM1_GROUP2_LEADER = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room1 group2 Nguyen Moc leader", 9, 1, 2, 17, new int[]{17, 20, 3, 30, 21, 3, 9, 21, 4}, new int[]{0, 2}, new int[]{19, 29, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM2_GROUP2_SENTA = VqsvBattleEventDescriptor.gymOp37Descriptor("scene4 room2 group2 Senta", 4, 2, 2, 10, new int[]{21, 36, 4}, new int[]{0, 2}, new int[]{10, 15, 0});
    static final VqsvBattleEventDescriptor SCENE4_ROOM2_GROUP3_ATAI = VqsvBattleEventDescriptor.gymOp37Descriptor("scene4 room2 group3 Atai", 4, 2, 3, 12, new int[]{21, 23, 3}, new int[]{0, 2}, new int[]{6, 6, 0});
    static final VqsvBattleEventDescriptor SCENE4_ROOM2_GROUP4_KEWPIE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room2 group4 Kewpie", 4, 2, 4, 14, new int[]{35, 24, 3, 36, 25, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM3_GROUP0_QIUSE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room3 group0 QiuSe", 4, 3, 0, 22, new int[]{72, 25, 3, 73, 26, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM3_GROUP1_HAGEN = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room3 group1 Hagen", 4, 3, 1, 24, new int[]{19, 26, 3, 20, 26, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM3_GROUP2_NASHA = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room3 group2 Nasha", 4, 3, 2, 26, new int[]{35, 26, 3, 21, 27, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM4_GROUP2_STEPHEN = VqsvBattleEventDescriptor.gymOp37Descriptor("scene4 room4 group2 Stephen", 4, 4, 2, 35, new int[]{18, 26, 3}, new int[]{0, 2}, new int[]{6, 6, 0});
    static final VqsvBattleEventDescriptor SCENE4_ROOM4_GROUP3_KULUOLI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room4 group3 Kuluoli", 4, 4, 3, 37, new int[]{69, 26, 3, 70, 27, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM4_GROUP4_TONYS = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room4 group4 Tonys", 4, 4, 4, 39, new int[]{45, 27, 3, 44, 27, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM5_GROUP2_MOOSE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room5 group2 Moose", 4, 5, 2, 43, new int[]{2, 28, 2, 40, 28, 3}, new int[]{0, 2}, new int[]{12, 17, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM5_GROUP6_GOTTARDO = VqsvBattleEventDescriptor.gymOp37Descriptor("scene4 room5 group6 Gottardo", 4, 5, 6, 29, new int[]{37, 29, 3}, new int[]{0, 2}, new int[]{13, 17, 0});
    static final VqsvBattleEventDescriptor SCENE4_ROOM5_GROUP8_SOLDIER = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room5 group8 Black Dragon soldier", 4, 5, 8, 31, new int[]{70, 28, 3, 83, 29, 3}, new int[]{0, 2}, new int[]{10, 10, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM6_GROUP0_TALISI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room6 group0 TaliSi", 4, 6, 0, 10, new int[]{11, 28, 3, 12, 29, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM7_GROUP0_CAGE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room7 group0 Cage", 4, 7, 0, 10, new int[]{43, 29, 2, 39, 30, 3, 33, 31, 3}, new int[]{0, 2}, new int[]{11, 11, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM9_GROUP0_KEWPIE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room9 group0 Kewpie", 4, 9, 0, 6, new int[]{72, 31, 3, 73, 32, 3}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM11_GROUP2_HAGEN = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room11 group2 Hagen", 4, 11, 2, 11, new int[]{83, 32, 3, 82, 33, 4, 81, 34, 4}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM12_GROUP0_MU = VqsvBattleEventDescriptor.gymOp37Descriptor("scene4 room12 group0 Mu", 4, 12, 0, 13, new int[]{36, 35, 3}, new int[]{0, 2}, new int[]{19, 19, 0});
    static final VqsvBattleEventDescriptor SCENE4_ROOM12_GROUP1_PEI_JI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room12 group1 Pei Ji", 4, 12, 1, 16, new int[]{41, 33, 4, 42, 34, 4, 43, 35, 4}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM2_GROUP0_FANNY = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room2 group0 Fanny", 9, 2, 0, 10, new int[]{20, 28, 3, 7, 29, 3, 40, 29, 3}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM2_GROUP1_LEADER = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room2 group1 Ni\u00eam Th\u1ed5 leader", 9, 2, 1, 9, new int[]{21, 29, 3, 41, 30, 4, 45, 30, 4}, new int[]{0, 2}, new int[]{8, 13, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM3_GROUP0_CAMILLE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room3 group0 Camille", 9, 3, 0, 1, new int[]{32, 28, 3, 43, 28, 3}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM3_GROUP1_JACKLYN = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room3 group1 Jacklyn", 9, 3, 1, 2, new int[]{33, 28, 3, 38, 29, 3}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM4_GROUP0_QUINCY = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room4 group0 Quincy", 9, 4, 0, 2, new int[]{3, 35, 3, 2, 35, 3}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM4_GROUP1_SADE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room4 group1 Sade", 9, 4, 1, 4, new int[]{11, 35, 3, 13, 36, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM4_GROUP2_RALEIGH = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room4 group2 Raleigh", 9, 4, 2, 1, new int[]{82, 36, 4, 44, 36, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM4_GROUP3_DBELL = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room4 group3 Dbell", 9, 4, 3, 3, new int[]{8, 35, 4, 77, 36, 4, 96, 37, 4, 5, 37, 5}, new int[]{0, 2}, new int[]{8, 12, 0}, true);
    static final VqsvBattleEventDescriptor SCENE5_ROOM4_GROUP0_GEORGE = VqsvBattleEventDescriptor.interactionOp54Descriptor("scene5 room4 group0 George", 5, 4, 0, 25, new int[]{42, 33, 3, 41, 34, 4, 40, 35, 4}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM5_GROUP0_ED = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room5 group0 Ed", 9, 5, 0, 23, new int[]{4, 36, 3, 36, 36, 3}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM5_GROUP1_SADIE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room5 group1 Sadie", 9, 5, 1, 22, new int[]{12, 36, 4, 90, 37, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM5_GROUP2_WALTER = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room5 group2 Walter", 9, 5, 2, 24, new int[]{14, 36, 4, 42, 37, 4, 92, 37, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM5_GROUP3_LEADER = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room5 group3 Hac Thach leader", 9, 5, 3, 21, new int[]{42, 39, 5, 78, 37, 4, 58, 38, 5, 81, 38, 5}, new int[]{0, 2}, new int[]{7, 16, 0}, true);
    static final VqsvBattleEventDescriptor SCENE5_ROOM6_GROUP3_CAPTURE = VqsvBattleEventDescriptor.captureDescriptor("scene5 room6 group3 capture actor10", 5, 6, 3, 10, new int[]{7, 34, 3}, new int[]{0, 1}, new int[]{10, 8, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE5_ROOM6_GROUP4_CAPTURE = VqsvBattleEventDescriptor.captureDescriptor("scene5 room6 group4 capture actor9", 5, 6, 4, 9, new int[]{5, 36, 4}, new int[]{0, 1}, new int[]{10, 9, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE5_ROOM6_GROUP5_CAPTURE = VqsvBattleEventDescriptor.captureDescriptor("scene5 room6 group5 capture actor11", 5, 6, 5, 11, new int[]{86, 35, 3}, new int[]{0, 1}, new int[]{10, 9, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE6_ROOM0_GROUP0_GUARD = VqsvBattleEventDescriptor.descriptor("scene6 room0 group0 Hac Long guard", 6, 0, 0, 4, new int[]{35, 36, 3}, new int[]{0, 2}, new int[]{9, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM6_GROUP0_ABE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room6 group0 Abe", 9, 6, 0, 13, new int[]{8, 37, 3, 74, 37, 4, 59, 37, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM6_GROUP1_GAELLE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room6 group1 Gaelle", 9, 6, 1, 12, new int[]{73, 37, 4, 5, 38, 4, 84, 38, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM6_GROUP2_LEADER = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room6 group2 Hac Long leader", 9, 6, 2, 11, new int[]{86, 37, 4, 97, 38, 4, 70, 38, 5, 53, 36, 4, 46, 39, 5}, new int[]{0, 2}, new int[]{7, 10, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM8_GROUP1_RED = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room8 group1 Red", 4, 8, 1, 12, new int[]{12, 35, 4, 69, 36, 4, 74, 37, 4}, new int[]{0, 2}, new int[]{15, 15, 0}, true);
    static final VqsvBattleEventDescriptor SCENE4_ROOM8_GROUP1_TEYAQI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene4 room8 group1 TeYaQi", 4, 8, 1, 11, new int[]{11, 36, 4, 67, 37, 4, 85, 38, 4}, new int[]{0, 2}, new int[]{29, 29, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM6_GROUP5_METERLU = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room6 group5 MeterLu", 7, 6, 5, 24, new int[]{92, 37, 5, 93, 38, 5, 94, 39, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM5_GROUP0_YAQILA = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room5 group0 YaQila", 7, 5, 0, 16, new int[]{91, 38, 5, 92, 39, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM3_GROUP1_ZUZU = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room3 group1 Zuzu", 7, 3, 1, 22, new int[]{73, 40, 5, 94, 41, 5, 81, 42, 5}, new int[]{0, 2}, new int[]{7, 7, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM4_GROUP0_AILIE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room4 group0 Ailie", 7, 4, 0, 29, new int[]{28, 40, 5, 29, 41, 5, 30, 42, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE10_ROOM4_GROUP3_LOI_KY_LAN = VqsvBattleEventDescriptor.captureDescriptor("scene10 room4 group3 Loi Ky Lan", 10, 4, 3, 10, new int[]{75, 43, 5}, new int[]{0, 1}, new int[]{14, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM4_GROUP5_LOI_KY_LAN_RETRY = VqsvBattleEventDescriptor.captureDescriptor("scene10 room4 group5 Loi Ky Lan retry", 10, 4, 5, 10, new int[]{75, 43, 5}, new int[]{0, 1}, new int[]{11, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE7_ROOM9_GROUP1_LILIA = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room9 group1 Lilia", 7, 9, 1, 22, new int[]{93, 43, 5, 83, 44, 5, 73, 45, 5, 56, 46, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM10_GROUP2_AILIE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room10 group2 Ailie", 7, 10, 2, 16, new int[]{17, 42, 5, 40, 43, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM11_GROUP0_AILIE = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room11 group0 Ailie", 7, 11, 0, 9, new int[]{91, 41, 5, 71, 42, 5, 61, 43, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM12_GROUP0_YAQILA = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room12 group0 YaQila", 7, 12, 0, 24, new int[]{50, 43, 5, 46, 43, 5, 81, 44, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE7_ROOM12_GROUP1_BURCH = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene7 room12 group1 Burch", 7, 12, 1, 26, new int[]{30, 43, 5, 53, 44, 5, 71, 45, 5, 96, 56, 5}, new int[]{0, 2}, new int[]{6, 6, 0}, true);
    static final VqsvBattleEventDescriptor SCENE10_ROOM8_GROUP0_MINH_VUONG = VqsvBattleEventDescriptor.captureDescriptor("scene10 room8 group0 Minh Vuong Long", 10, 8, 0, 6, new int[]{87, 45, 5}, new int[]{0, 1}, new int[]{26, 26, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM8_GROUP3_MINH_VUONG_RETRY = VqsvBattleEventDescriptor.captureDescriptor("scene10 room8 group3 Minh Vuong Long retry", 10, 8, 3, 6, new int[]{87, 45, 5}, new int[]{0, 1}, new int[]{11, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM7_GROUP0_TINH_VAN = VqsvBattleEventDescriptor.captureDescriptor("scene10 room7 group0 Tinh Van Hac", 10, 7, 0, 6, new int[]{99, 47, 5}, new int[]{0, 1}, new int[]{12, 7, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE10_ROOM7_GROUP1_TINH_VAN_RETRY = VqsvBattleEventDescriptor.captureDescriptor("scene10 room7 group1 Tinh Van Hac retry", 10, 7, 1, 6, new int[]{99, 47, 5}, new int[]{0, 1}, new int[]{11, 0, 0}, 1);
    static final VqsvBattleEventDescriptor SCENE9_ROOM7_GROUP0_PHI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room7 group0 Phi", 9, 7, 0, 10, new int[]{1, 40, 4, 25, 40, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM7_GROUP1_JOEY = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room7 group1 Joey", 9, 7, 1, 8, new int[]{26, 40, 4, 67, 41, 4, 84, 41, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM7_GROUP2_YURI = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room7 group2 Yuri", 9, 7, 2, 9, new int[]{39, 40, 4, 74, 41, 4, 89, 42, 4, 94, 42, 4}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM7_GROUP3_BURCH = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room7 group3 Burch", 9, 7, 3, 7, new int[]{18, 41, 4, 30, 41, 5, 33, 42, 5, 58, 42, 5}, new int[]{0, 2}, new int[]{7, 9, 0}, true);
    static final VqsvBattleEventDescriptor SCENE9_ROOM7_GROUP4_LEADER = VqsvBattleEventDescriptor.sequentialOp54Descriptor("scene9 room7 group4 BLC leader", 9, 7, 4, 6, new int[]{64, 41, 5, 53, 41, 5, 85, 42, 5, 96, 42, 5, 73, 43, 5, 13, 43, 5}, new int[]{0, 2}, new int[]{7, 11, 0}, true);
    final String label;
    final int sceneId;
    final int roomIndex;
    final int groupIndex;
    final int op67ActorId;
    final int[] op37Encounter;
    final int[] battleFlags;
    final int[] op32Mode;
    final int[] op47BranchTargets;
    final boolean sourceBattleSlice;
    final boolean npcEnemyEntry;
    final boolean simultaneous2v2;
    final int[] companionRoster;
    final int captureSuccessResultIndex;
    final int playerDefeatResultIndex;
    final boolean sourceOp54Roster;
    final boolean sourceOp67;
    final BattleAiProfile aiProfile;

    private static VqsvBattleEventDescriptor descriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, boolean bl) {
        return new VqsvBattleEventDescriptor(string, n, n2, n3, n4, nArray, new int[0], nArray2, nArray3, true, bl);
    }

    private static VqsvBattleEventDescriptor sequentialOp54Descriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, boolean bl) {
        return new VqsvBattleEventDescriptor(string, n, n2, n3, n4, nArray, new int[0], nArray2, nArray3, true, bl, false, new int[0], -1, 1, true);
    }

    private static VqsvBattleEventDescriptor interactionOp54Descriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, boolean bl) {
        return new VqsvBattleEventDescriptor(string, n, n2, n3, n4, nArray, new int[0], nArray2, nArray3, true, bl, false, new int[0], -1, 1, true, false);
    }

    private static VqsvBattleEventDescriptor gymOp37Descriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3) {
        return new VqsvBattleEventDescriptor(string, n, n2, n3, n4, nArray, new int[0], nArray2, nArray3, true, true, false, new int[0], -1, 1, false);
    }

    private static VqsvBattleEventDescriptor c4Descriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, boolean bl) {
        return new VqsvBattleEventDescriptor(string, n, n2, n3, n4, nArray, new int[0], nArray2, nArray3, true, bl, false, new int[0], -1, 2);
    }

    private static VqsvBattleEventDescriptor captureDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int n5) {
        return new VqsvBattleEventDescriptor(string, n, n2, n3, n4, nArray, new int[0], nArray2, nArray3, true, false, false, new int[0], n5, 2);
    }

    private VqsvBattleEventDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, boolean bl, boolean bl2) {
        this(string, n, n2, n3, n4, nArray, nArray2, nArray3, nArray4, bl, bl2, false, new int[0], -1, -1);
    }

    private VqsvBattleEventDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, boolean bl, boolean bl2, boolean bl3) {
        this(string, n, n2, n3, n4, nArray, nArray2, nArray3, nArray4, bl, bl2, bl3, new int[0], -1, -1);
    }

    private VqsvBattleEventDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, boolean bl, boolean bl2, boolean bl3, int[] nArray5) {
        this(string, n, n2, n3, n4, nArray, nArray2, nArray3, nArray4, bl, bl2, bl3, nArray5, -1, -1);
    }

    private VqsvBattleEventDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, boolean bl, boolean bl2, boolean bl3, int[] nArray5, int n5) {
        this(string, n, n2, n3, n4, nArray, nArray2, nArray3, nArray4, bl, bl2, bl3, nArray5, n5, -1);
    }

    private VqsvBattleEventDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, boolean bl, boolean bl2, boolean bl3, int[] nArray5, int n5, int n6) {
        this(string, n, n2, n3, n4, nArray, nArray2, nArray3, nArray4, bl, bl2, bl3, nArray5, n5, n6, bl3);
    }

    private VqsvBattleEventDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, boolean bl, boolean bl2, boolean bl3, int[] nArray5, int n5, int n6, boolean bl4) {
        this(string, n, n2, n3, n4, nArray, nArray2, nArray3, nArray4, bl, bl2, bl3, nArray5, n5, n6, bl4, n4 >= 0);
    }

    private VqsvBattleEventDescriptor(String string, int n, int n2, int n3, int n4, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, boolean bl, boolean bl2, boolean bl3, int[] nArray5, int n5, int n6, boolean bl4, boolean bl5) {
        this.label = string;
        this.sceneId = n;
        this.roomIndex = n2;
        this.groupIndex = n3;
        this.op67ActorId = n4;
        this.op37Encounter = Arrays.copyOf(nArray, nArray.length);
        this.battleFlags = Arrays.copyOf(nArray2, nArray2.length);
        this.op32Mode = Arrays.copyOf(nArray3, nArray3.length);
        this.op47BranchTargets = Arrays.copyOf(nArray4, nArray4.length);
        this.sourceBattleSlice = bl;
        this.npcEnemyEntry = bl2;
        this.simultaneous2v2 = bl3;
        this.companionRoster = Arrays.copyOf(nArray5, nArray5.length);
        this.captureSuccessResultIndex = n5;
        this.playerDefeatResultIndex = n6;
        this.sourceOp54Roster = bl4;
        this.sourceOp67 = bl5;
        this.aiProfile = BattleAiCatalog.forEvent(n, n2, n3, bl2);
    }

    BattleRequest request(VqsvGameRuntime.Scene scene, int n) {
        int[] nArray;
        this.applyEventTrace(scene, n);
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = BattleAiEncounterCatalog.instance().byRuntimeDescriptor(this.sceneId, this.roomIndex, this.groupIndex, this.op67ActorId, this.op37Encounter);
        if (encounterSpec == null) {
            throw new IllegalStateException("Source battle descriptor lacks an A2 encounter identity: " + this.label);
        }
        boolean bl = encounterSpec.battleFormat == BattleAiEncounterCatalog.BattleFormat.SIMULTANEOUS_2V2;
        boolean bl2 = encounterSpec.encounterClass == BattleAiEncounterCatalog.EncounterClass.GYM_TRAINER || encounterSpec.encounterClass == BattleAiEncounterCatalog.EncounterClass.GYM_LEADER;
        boolean bl3 = !bl2 || VqsvBattleEventDescriptor.livingBattlePetCount(scene) >= 2;
        boolean bl4 = bl && bl3;
        int[] nArray2 = nArray = bl4 ? VqsvBattleEventDescriptor.runtimeEncounterRoster(encounterSpec) : this.op37Encounter;
        if (bl4 && !this.simultaneous2v2) {
            scene.session.story.trace().add("UNIFIED-DESIGN gym 2v2 request encounter=" + encounterSpec.encounterKey + " class=" + String.valueOf((Object)encounterSpec.encounterClass) + " sourceMembers=" + this.op37Encounter.length / 3 + " runtimeMembers=" + nArray.length / 3 + " playerOwnership=two-roster-pets");
        }
        if (bl && bl2 && !bl3) {
            scene.session.story.trace().add("UNIFIED-DESIGN gym 2v2 roster guard encounter=" + encounterSpec.encounterKey + " livingBattlePets=" + VqsvBattleEventDescriptor.livingBattlePetCount(scene) + " fallback=decoded-source-format");
        }
        return new BattleRequest(this.sourceActorId(), new BattleRequest.Encounter(nArray), new BattleRequest.Flags(this.battleFlagOrDefault(0), this.battleFlagOrDefault(1)), new BattleRequest.Mode(this.op32Mode[0], this.op32Mode[1]), new BattleRequest.BranchTargets(this.op47BranchTargets), new BattleRequest.RuntimeProfile(n, this.sourceBattleSlice, this.npcEnemyEntry, this.label, bl4, this.companionRoster, this.captureSuccessResultIndex, this.playerDefeatResultIndex, true, this.aiProfile, encounterSpec.encounterKey));
    }

    private static int[] runtimeEncounterRoster(BattleAiEncounterCatalog.EncounterSpec encounterSpec) {
        List<BattleAiEncounterCatalog.MemberSpec> list = BattleAiEncounterCatalog.instance().members(encounterSpec.encounterKey);
        int[] nArray = new int[list.size() * 3];
        for (int i = 0; i < list.size(); ++i) {
            BattleAiEncounterCatalog.MemberSpec memberSpec = list.get(i);
            nArray[i * 3] = memberSpec.sourceSpeciesId;
            nArray[i * 3 + 1] = memberSpec.sourceLevel;
            nArray[i * 3 + 2] = memberSpec.sourceNature;
        }
        return nArray;
    }

    private static int livingBattlePetCount(VqsvGameRuntime.Scene scene) {
        int n = 0;
        int n2 = Math.min(3, scene.session.pets.roster.size());
        for (int i = 0; i < n2; ++i) {
            if (scene.session.pets.roster.get((int)i).currentHp == 0) continue;
            ++n;
        }
        return n;
    }

    BattleRequest scriptedDefeatRequest(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n2 < 0 || n2 >= this.op47BranchTargets.length) {
            throw new IllegalArgumentException("Scripted defeat result is outside source op47 targets for " + this.label + ": " + n2);
        }
        BattleRequest battleRequest = this.request(scene, n);
        return new BattleRequest(battleRequest.actorId(), battleRequest.encounter(), battleRequest.flags(), battleRequest.mode(), battleRequest.branchTargets(), battleRequest.runtimeProfile().withPlayerDefeatResolution(n2, BattleRequest.RuntimeProfile.PlayerDefeatResolution.SCRIPTED_EVENT_CONTINUE));
    }

    BattleRequest storyRetryRequest(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n2 < 0 || n2 >= this.op47BranchTargets.length) {
            throw new IllegalArgumentException("Story retry defeat result is outside source op47 targets for " + this.label + ": " + n2);
        }
        BattleRequest battleRequest = this.request(scene, n);
        return new BattleRequest(battleRequest.actorId(), battleRequest.encounter(), battleRequest.flags(), battleRequest.mode(), battleRequest.branchTargets(), battleRequest.runtimeProfile().withPlayerDefeatResolution(n2, BattleRequest.RuntimeProfile.PlayerDefeatResolution.STORY_RETRY_LOCAL));
    }

    BattleRequest questPetWorldRetryRequest(VqsvGameRuntime.Scene scene, int n) {
        BattleRequest battleRequest = this.request(scene, n);
        if (battleRequest.runtimeProfile().npcEnemyEntry || !battleRequest.runtimeProfile().capturePolicy.captureAllowed()) {
            throw new IllegalStateException("Quest-Pet world retry requires a capturable wild encounter: " + this.label);
        }
        return new BattleRequest(battleRequest.actorId(), battleRequest.encounter(), battleRequest.flags(), battleRequest.mode(), battleRequest.branchTargets(), battleRequest.runtimeProfile().withPlayerDefeatResolution(BattleRequest.RuntimeProfile.PlayerDefeatResolution.QUEST_PET_RETRY_WORLD));
    }

    int[] companionRoster() {
        return Arrays.copyOf(this.companionRoster, this.companionRoster.length);
    }

    BattleRequest repeatableRequest(VqsvGameRuntime.Scene scene, int n, String string) {
        BattleRequest battleRequest = this.request(scene, 0);
        return new BattleRequest(battleRequest.actorId(), battleRequest.encounter(), battleRequest.flags(), battleRequest.mode(), battleRequest.branchTargets(), battleRequest.runtimeProfile().withNpcVictoryReward(n, string));
    }

    static VqsvBattleEventDescriptor byDescriptorSymbol(String string) {
        if (string == null || string.isEmpty()) {
            return null;
        }
        try {
            Field field = VqsvBattleEventDescriptor.class.getDeclaredField(string);
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != VqsvBattleEventDescriptor.class) {
                return null;
            }
            return (VqsvBattleEventDescriptor)field.get(null);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return null;
        }
    }

    private int battleFlagOrDefault(int n) {
        return n >= 0 && n < this.battleFlags.length ? this.battleFlags[n] : 1;
    }

    int sourceActorId() {
        return this.op67ActorId >= 0 ? this.op67ActorId : this.op37Encounter[0];
    }

    int op32Mode(int n) {
        return n >= 0 && n < this.op32Mode.length ? this.op32Mode[n] : 0;
    }

    void consumeOp47(VqsvGameRuntime.Scene scene) {
        int n = scene.battleResultIndex;
        if (n == -1) {
            if (scene.battleBranchTarget != -1) {
                throw new IllegalStateException("Source op47 skip expected branch -1 for " + this.label + " actual=" + scene.battleBranchTarget);
            }
            scene.session.story.trace().add("PORTED/PARTIAL source BattleEventDescriptor " + this.label + " op47 skip result=-1 branch=-1 no eventIndex mutation");
            return;
        }
        if (n < 0 || n >= this.op47BranchTargets.length) {
            throw new IllegalStateException("Source op47 result out of range for " + this.label + " result=" + n + " targets=" + Arrays.toString(this.op47BranchTargets));
        }
        int n2 = this.op47BranchTargets[n];
        int n3 = n2 - 2;
        if (scene.battleBranchTarget != n2) {
            throw new IllegalStateException("Source op47 raw target mismatch for " + this.label + " result=" + n + " rawTarget=" + n2 + " battleBranchTarget=" + scene.battleBranchTarget);
        }
        scene.session.story.trace().add("PORTED/PARTIAL source BattleEventDescriptor " + this.label + " op47 result=" + n + " rawTarget=" + n2 + " sourceCursor=" + n3 + " branchTarget=" + scene.battleBranchTarget + " no eventIndex mutation");
    }

    private void applyEventTrace(VqsvGameRuntime.Scene scene, int n) {
        if (this.sourceOp67) {
            scene.session.world.worldEventActor = this.op67ActorId;
            scene.session.world.battleEventActor = this.op67ActorId;
            scene.session.story.trace().add("PORTED source BattleEventDescriptor " + this.label + " op67 game.k.v=" + this.op67ActorId);
        }
        scene.session.story.trace().add("PORTED source BattleEventDescriptor " + this.label + (this.sourceOp54Roster ? " op54 enemyRows=" : " op37 encounter=") + Arrays.toString(this.op37Encounter) + " game.d.a(int[][])");
        scene.session.story.trace().add("PORTED/PARTIAL source BattleEventDescriptor " + this.label + " op32 mode=" + Arrays.toString(this.op32Mode) + " source game.d.a/b/c then game.i state12");
        scene.session.story.trace().add("PORTED/PARTIAL source BattleEventDescriptor " + this.label + " op47 targets=" + Arrays.toString(this.op47BranchTargets) + " forcedResult=" + n + " captureSuccessResult=" + this.captureSuccessResultIndex + " playerDefeatResult=" + this.playerDefeatResultIndex + " bridge=runtime battleResultIndex->battleBranchTarget");
        scene.session.story.trace().add((this.npcEnemyEntry ? "PORTED/PARTIAL" : "PORTED") + " source BattleEventDescriptor " + this.label + " npcEnemyEntry=" + this.npcEnemyEntry + " source gate=op67 NPC/enemy actor route; Bunny wild battle remains false");
    }
}

