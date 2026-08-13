/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.ActorTransitionFreeWorldTrigger;
import vqsv.game.Blocking;
import vqsv.game.BunnyQuestRetryService;
import vqsv.game.Op13FreeWorldTrigger;
import vqsv.game.Room0PostGroup6FreeWorld;
import vqsv.game.Scene2Room1FreeWorld;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.world.WorldResumeMode;

final class VqsvWorldResumeDescriptor {
    static final VqsvWorldResumeDescriptor SCENE1_ROOM1_AFTER_SAVE_TO_OP13 = new VqsvWorldResumeDescriptor("scene1 room1 after save -> op13 Bunny", 1, 1, 1, 1, 1, "Op13FreeWorldTrigger", WorldResumeMode.BUNNY_OP13);
    static final VqsvWorldResumeDescriptor SCENE1_ROOM1_AFTER_BUNNY_TO_ROOM0 = new VqsvWorldResumeDescriptor("scene1 room1 after Bunny group0 -> room0 transition", 1, 1, 1, 1, 0, "ActorTransitionFreeWorldTrigger", WorldResumeMode.BUNNY_RETURN_TO_ROOM0);
    static final VqsvWorldResumeDescriptor SCENE1_ROOM0_AFTER_GROUP6_FREEWORLD = new VqsvWorldResumeDescriptor("scene1 room0 after group6 -> post-group6 free-world", 1, 0, 1, 0, 6, "Room0PostGroup6FreeWorld", WorldResumeMode.POST_GROUP6_FREE_WORLD);
    private final String label;
    private final int sceneId;
    private final int roomIndex;
    private final int completedSceneId;
    private final int completedRoomIndex;
    private final int completedGroupIndex;
    private final String nextBlockingName;
    private final WorldResumeMode resumeMode;

    private VqsvWorldResumeDescriptor(String string, int n, int n2, int n3, int n4, int n5, String string2, WorldResumeMode worldResumeMode) {
        this.label = string;
        this.sceneId = n;
        this.roomIndex = n2;
        this.completedSceneId = n3;
        this.completedRoomIndex = n4;
        this.completedGroupIndex = n5;
        this.nextBlockingName = string2;
        this.resumeMode = worldResumeMode;
    }

    Blocking wrap(Blocking blocking) {
        return new WorldResumeTraceBlocking(this, blocking);
    }

    private void traceAndAssert(VqsvGameRuntime.Scene scene, Blocking blocking) {
        String string;
        int n = scene.session.world.eventIndex;
        if (scene.session.world.currentSceneId != this.sceneId || scene.session.world.currentRoomIndex != this.roomIndex) {
            throw new IllegalStateException("World resume descriptor room mismatch for " + this.label + " expected=[" + this.sceneId + "," + this.roomIndex + "] actual=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(this.completedSceneId, this.completedRoomIndex, this.completedGroupIndex)) {
            throw new IllegalStateException("World resume descriptor source event incomplete for " + this.label + " event=[" + this.completedSceneId + "," + this.completedRoomIndex + "," + this.completedGroupIndex + "] state=" + scene.session.story.eventState.sourceEventState(this.completedSceneId, this.completedRoomIndex, this.completedGroupIndex));
        }
        String string2 = string = blocking == null ? "null" : blocking.getClass().getSimpleName();
        if (!this.nextBlockingName.equals(string)) {
            throw new IllegalStateException("World resume descriptor next blocker mismatch for " + this.label + " expected=" + this.nextBlockingName + " actual=" + string);
        }
        if (scene.session.world.eventIndex != n) {
            throw new IllegalStateException("World resume descriptor mutated eventIndex for " + this.label + " before=" + n + " after=" + scene.session.world.eventIndex);
        }
        scene.session.world.resumeMode = this.resumeMode;
        scene.session.story.trace().add("PORTED/PARTIAL source WorldResumeDescriptor " + this.label + " game.i state10->11 game.k.p()->P0 scene=[" + this.sceneId + "," + this.roomIndex + "] completed=[" + this.completedSceneId + "," + this.completedRoomIndex + "," + this.completedGroupIndex + "] next=" + string + " resumeMode=" + String.valueOf((Object)this.resumeMode) + " no eventIndex mutation");
    }

    static Blocking restoreActivity(VqsvGameRuntime.Scene scene, WorldResumeMode worldResumeMode) {
        switch (worldResumeMode) {
            case BUNNY_OP13: {
                VqsvWorldResumeDescriptor.requireRoom(scene, worldResumeMode, 1, 1);
                if (!scene.session.story.eventState.sourceEventStateComplete(1, 1, 1)) {
                    scene.session.story.eventState.op14CompleteEvent(1, 1, 1);
                    scene.session.story.trace().add("PORTED save restore Bunny wrapper commit [1,1,1]=3 before resumed op13");
                }
                scene.session.world.eventIndex = Math.max(scene.session.world.eventIndex, VqsvGameRuntime.Scene.room1BunnyOp13EventIndex + 1);
                scene.session.world.resumeMode = worldResumeMode;
                scene.session.story.trace().add("PORTED save restore typed world resume " + String.valueOf((Object)worldResumeMode) + " eventIndex=" + scene.session.world.eventIndex);
                return new Op13FreeWorldTrigger(1, 1, 0, 370, 176, 80, 32);
            }
            case BUNNY_QUEST_RETRY: {
                return BunnyQuestRetryService.restoreAfterLoad(scene);
            }
            case BUNNY_RETURN_TO_ROOM0: {
                VqsvWorldResumeDescriptor.requireRoom(scene, worldResumeMode, 1, 1);
                VqsvWorldResumeDescriptor.requireComplete(scene, worldResumeMode, 1, 1, 0);
                scene.session.world.resumeMode = worldResumeMode;
                return SCENE1_ROOM1_AFTER_BUNNY_TO_ROOM0.wrap(new ActorTransitionFreeWorldTrigger(1, 1, 37, 3, 1, 0, 30));
            }
            case POST_GROUP6_FREE_WORLD: {
                if (!VqsvWorldResumeDescriptor.supportsPostGroup6FreeWorldResume(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex)) {
                    throw new IllegalStateException("Resume mode " + String.valueOf((Object)worldResumeMode) + " requires scene1 room0-6 or scene11 room4-7 actual=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
                }
                VqsvWorldResumeDescriptor.requireComplete(scene, worldResumeMode, 1, 0, 6);
                scene.session.world.resumeMode = worldResumeMode;
                scene.session.story.trace().add("PORTED save restore typed world resume " + String.valueOf((Object)worldResumeMode) + " room=" + scene.session.world.currentRoomIndex);
                return new Room0PostGroup6FreeWorld();
            }
            case SCENE2_ROOM1_FREE_WORLD: {
                if (!VqsvWorldResumeDescriptor.supportsBichThuyHubResume(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex)) {
                    throw new IllegalStateException("Resume mode " + String.valueOf((Object)worldResumeMode) + " requires a commissioned Bich Thuy/C4 room actual=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
                }
                scene.session.world.resumeMode = worldResumeMode;
                scene.session.story.trace().add("PORTED save restore typed world resume " + String.valueOf((Object)worldResumeMode));
                return new Scene2Room1FreeWorld();
            }
        }
        scene.session.world.resumeMode = WorldResumeMode.LINEAR_EVENTS;
        return null;
    }

    private static boolean supportsPostGroup6FreeWorldResume(int n, int n2) {
        return n == 1 && n2 >= 0 && n2 <= 6 || n == 11 && n2 >= 4 && n2 <= 7;
    }

    private static boolean supportsBichThuyHubResume(int n, int n2) {
        return n == 2 && n2 >= 0 && n2 <= 7 || n == 9 && n2 >= 0 && n2 <= 7 || n == 6 && n2 >= 0 && n2 <= 1 || n == 7 && n2 >= 0 && n2 <= 12 || n == 8 && n2 >= 0 && n2 <= 6 || n == 10 && (n2 >= 1 && n2 <= 8 || n2 == 0 || n2 >= 9 && n2 <= 11 || n2 == 12 || n2 == 13 || n2 == 14) || n == 3 && n2 >= 0 && n2 <= 7 || n == 4 && n2 >= 0 && n2 <= 12 || n == 5 && n2 >= 0 && n2 <= 6 || n == 11 && (n2 >= 0 && n2 <= 2 || n2 == 12 || n2 == 13 || n2 >= 16 && n2 <= 27 || n2 >= 8 && n2 <= 11 || n2 == 14 || n2 == 3 || n2 == 28);
    }

    private static void requireRoom(VqsvGameRuntime.Scene scene, WorldResumeMode worldResumeMode, int n, int n2) {
        if (scene.session.world.currentSceneId != n || scene.session.world.currentRoomIndex != n2) {
            throw new IllegalStateException("Resume mode " + String.valueOf((Object)worldResumeMode) + " room mismatch expected=[" + n + "," + n2 + "] actual=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
        }
    }

    private static void requireComplete(VqsvGameRuntime.Scene scene, WorldResumeMode worldResumeMode, int n, int n2, int n3) {
        if (!scene.session.story.eventState.sourceEventStateComplete(n, n2, n3)) {
            throw new IllegalStateException("Resume mode " + String.valueOf((Object)worldResumeMode) + " requires completed event=[" + n + "," + n2 + "," + n3 + "]");
        }
    }

    private static final class WorldResumeTraceBlocking
    implements Blocking,
    SourceWorldPanelOpen {
        private final VqsvWorldResumeDescriptor descriptor;
        private final Blocking next;
        private boolean traced;

        WorldResumeTraceBlocking(VqsvWorldResumeDescriptor vqsvWorldResumeDescriptor, Blocking blocking) {
            this.descriptor = vqsvWorldResumeDescriptor;
            this.next = blocking;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.traced) {
                this.traced = true;
                this.descriptor.traceAndAssert(scene, this.next);
            }
            return this.next.tick(scene);
        }
    }
}

