/*
 * Decompiled with CFR 0.152.
 */
package vqsv.save;

import vqsv.world.WorldResumeMode;

public final class SaveResumePolicy {
    private SaveResumePolicy() {
    }

    public static WorldResumeMode resolveSavePromptResumeMode(SavePromptContext savePromptContext) {
        if (savePromptContext.currentResumeMode == WorldResumeMode.BUNNY_QUEST_RETRY && !savePromptContext.scene1Room1Group0Complete && SaveResumePolicy.supportsPostGroup6FreeWorld(savePromptContext.sceneId, savePromptContext.roomIndex)) {
            return WorldResumeMode.BUNNY_QUEST_RETRY;
        }
        if (SaveResumePolicy.supportsBichThuyHub(savePromptContext.sceneId, savePromptContext.roomIndex)) {
            return WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        }
        if (savePromptContext.scene1Room0Group6Complete && SaveResumePolicy.supportsPostGroup6FreeWorld(savePromptContext.sceneId, savePromptContext.roomIndex)) {
            return WorldResumeMode.POST_GROUP6_FREE_WORLD;
        }
        if (savePromptContext.sceneId == 1 && savePromptContext.roomIndex == 1) {
            return savePromptContext.scene1Room1Group0Complete ? WorldResumeMode.BUNNY_RETURN_TO_ROOM0 : WorldResumeMode.BUNNY_OP13;
        }
        return WorldResumeMode.LINEAR_EVENTS;
    }

    public static WorldResumeMode resolveLegacyResumeMode(LegacyResumeContext legacyResumeContext) {
        if (SaveResumePolicy.supportsBichThuyHub(legacyResumeContext.sceneId, legacyResumeContext.roomIndex)) {
            return WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        }
        if (legacyResumeContext.scene1Room0Group6Complete && SaveResumePolicy.supportsPostGroup6FreeWorld(legacyResumeContext.sceneId, legacyResumeContext.roomIndex)) {
            return WorldResumeMode.POST_GROUP6_FREE_WORLD;
        }
        if (legacyResumeContext.sceneId == 1 && legacyResumeContext.roomIndex == 1 && legacyResumeContext.scene1Room1Group0Complete) {
            return WorldResumeMode.BUNNY_RETURN_TO_ROOM0;
        }
        if (!(legacyResumeContext.sceneId != 1 || legacyResumeContext.roomIndex != 1 || legacyResumeContext.scene1Room1Group0Complete || legacyResumeContext.eventIndex == null || legacyResumeContext.eventIndex != legacyResumeContext.room1BunnyOp13EventIndex && legacyResumeContext.eventIndex != legacyResumeContext.room1BunnyOp13EventIndex + 1)) {
            return WorldResumeMode.BUNNY_OP13;
        }
        return WorldResumeMode.LINEAR_EVENTS;
    }

    private static boolean supportsPostGroup6FreeWorld(int n, int n2) {
        return n == 1 && n2 >= 0 && n2 <= 6 || n == 11 && n2 >= 4 && n2 <= 7;
    }

    private static boolean supportsBichThuyHub(int n, int n2) {
        return n == 2 && n2 >= 0 && n2 <= 7 || n == 9 && n2 >= 0 && n2 <= 7 || n == 6 && n2 >= 0 && n2 <= 1 || n == 7 && n2 >= 0 && n2 <= 12 || n == 8 && n2 >= 0 && n2 <= 6 || n == 10 && (n2 >= 1 && n2 <= 8 || n2 == 0 || n2 >= 9 && n2 <= 11 || n2 == 12 || n2 == 13 || n2 == 14) || n == 3 && n2 >= 0 && n2 <= 7 || n == 4 && n2 >= 0 && n2 <= 12 || n == 5 && n2 >= 0 && n2 <= 6 || n == 11 && (n2 >= 0 && n2 <= 2 || n2 == 12 || n2 == 13 || n2 >= 16 && n2 <= 27 || n2 >= 8 && n2 <= 11 || n2 == 14 || n2 == 3 || n2 == 28);
    }

    public static KnownRouteRepair planKnownRouteRepair(KnownRouteRepairContext knownRouteRepairContext) {
        if (knownRouteRepairContext.sceneId == 1 && knownRouteRepairContext.roomIndex == 1 && knownRouteRepairContext.scene1Room1Group1Complete && !knownRouteRepairContext.scene1Room1Group0Complete && !knownRouteRepairContext.playerInBunnyOp13Rect && !knownRouteRepairContext.playerInBunnyRoomStagingRect) {
            return KnownRouteRepair.room1BunnyOp13Unstuck(knownRouteRepairContext.room1BunnyOp13EventIndex);
        }
        return KnownRouteRepair.none();
    }

    public static final class SavePromptContext {
        public final int sceneId;
        public final int roomIndex;
        public final Integer eventIndex;
        public final boolean scene1Room0Group6Complete;
        public final boolean scene1Room1Group0Complete;
        public final WorldResumeMode currentResumeMode;

        public SavePromptContext(int n, int n2, Integer n3, boolean bl, boolean bl2, WorldResumeMode worldResumeMode) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.eventIndex = n3;
            this.scene1Room0Group6Complete = bl;
            this.scene1Room1Group0Complete = bl2;
            this.currentResumeMode = worldResumeMode == null ? WorldResumeMode.LINEAR_EVENTS : worldResumeMode;
        }
    }

    public static final class LegacyResumeContext {
        public final int sceneId;
        public final int roomIndex;
        public final Integer eventIndex;
        public final int room1BunnyOp13EventIndex;
        public final boolean scene1Room0Group6Complete;
        public final boolean scene1Room1Group0Complete;

        public LegacyResumeContext(int n, int n2, Integer n3, int n4, boolean bl, boolean bl2) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.eventIndex = n3;
            this.room1BunnyOp13EventIndex = n4;
            this.scene1Room0Group6Complete = bl;
            this.scene1Room1Group0Complete = bl2;
        }
    }

    public static final class KnownRouteRepairContext {
        public final int sceneId;
        public final int roomIndex;
        public final int room1BunnyOp13EventIndex;
        public final boolean scene1Room1Group1Complete;
        public final boolean scene1Room1Group0Complete;
        public final boolean playerInBunnyOp13Rect;
        public final boolean playerInBunnyRoomStagingRect;

        public KnownRouteRepairContext(int n, int n2, int n3, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.room1BunnyOp13EventIndex = n3;
            this.scene1Room1Group1Complete = bl;
            this.scene1Room1Group0Complete = bl2;
            this.playerInBunnyOp13Rect = bl3;
            this.playerInBunnyRoomStagingRect = bl4;
        }
    }

    public static final class KnownRouteRepair {
        public final boolean apply;
        public final int playerX;
        public final int playerY;
        public final int eventIndex;

        private KnownRouteRepair(boolean bl, int n, int n2, int n3) {
            this.apply = bl;
            this.playerX = n;
            this.playerY = n2;
            this.eventIndex = n3;
        }

        private static KnownRouteRepair room1BunnyOp13Unstuck(int n) {
            return new KnownRouteRepair(true, 374, 180, n);
        }

        private static KnownRouteRepair none() {
            return new KnownRouteRepair(false, 0, 0, 0);
        }
    }
}

