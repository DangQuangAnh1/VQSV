/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.Room0PostGroup6FreeWorld;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.world.WorldResumeMode;

final class BunnyQuestRetryService {
    private static final int SCENE = 1;
    private static final int ROOM = 1;
    private static final int GROUP = 0;
    private static final int TRIGGER_X = 370;
    private static final int TRIGGER_Y = 176;
    private static final int TRIGGER_WIDTH = 80;
    private static final int TRIGGER_HEIGHT = 32;

    private BunnyQuestRetryService() {
    }

    static void restoreWorldOwner(VqsvGameRuntime.Scene scene, String string) {
        if (!BunnyQuestRetryService.retryEligible(scene)) {
            throw new IllegalStateException("Bunny Quest-Pet retry owner requires incomplete source group 1:1:0");
        }
        scene.session.world.resumeMode = WorldResumeMode.BUNNY_QUEST_RETRY;
        scene.session.runtime.activity = new BunnyQuestRetryWorld();
        scene.session.story.trace().add("UNIFIED-DESIGN Bunny Quest-Pet retry owner restored reason=" + string + " room=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] eventIndex=" + scene.session.world.eventIndex);
    }

    static Blocking restoreAfterLoad(VqsvGameRuntime.Scene scene) {
        if (!Room0PostGroup6FreeWorld.owns(scene)) {
            throw new IllegalStateException("Bunny Quest-Pet retry requires a Thuy Moc route room actual=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
        }
        if (!BunnyQuestRetryService.retryEligible(scene)) {
            throw new IllegalStateException("Bunny Quest-Pet retry cannot restore after group completion");
        }
        scene.session.world.resumeMode = WorldResumeMode.BUNNY_QUEST_RETRY;
        scene.session.story.trace().add("UNIFIED-DESIGN restored saved Bunny Quest-Pet retry owner");
        return new BunnyQuestRetryWorld();
    }

    static WorldResumeMode repairLegacyStrandedResume(VqsvGameRuntime.Scene scene, WorldResumeMode worldResumeMode) {
        int n = VqsvGameRuntime.Scene.room1BunnyOp13EventIndex + 2;
        if ((worldResumeMode == WorldResumeMode.LINEAR_EVENTS || worldResumeMode == WorldResumeMode.POST_GROUP6_FREE_WORLD) && Room0PostGroup6FreeWorld.owns(scene) && BunnyQuestRetryService.retryEligible(scene) && scene.session.world.eventIndex == n) {
            scene.session.story.trace().add("UNIFIED-DESIGN repaired legacy stranded Bunny loss save oldMode=" + String.valueOf((Object)worldResumeMode) + " eventIndex=" + scene.session.world.eventIndex);
            return WorldResumeMode.BUNNY_QUEST_RETRY;
        }
        return worldResumeMode;
    }

    static boolean ownsActiveRetry(VqsvGameRuntime.Scene scene) {
        return scene.session.runtime.activity instanceof BunnyQuestRetryWorld;
    }

    private static boolean retryEligible(VqsvGameRuntime.Scene scene) {
        return scene.session.story.eventState.sourceEventStateComplete(1, 1, 1) && !scene.session.story.eventState.sourceEventStateComplete(1, 1, 0);
    }

    private static final class BunnyQuestRetryWorld
    implements Blocking,
    SourceWorldPanelOpen {
        private final Room0PostGroup6FreeWorld world = new Room0PostGroup6FreeWorld();
        private boolean started;

        private BunnyQuestRetryWorld() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.session.world.resumeMode = WorldResumeMode.BUNNY_QUEST_RETRY;
                scene.session.story.trace().add("UNIFIED-DESIGN Bunny Quest-Pet retry free-world active");
            }
            if (!BunnyQuestRetryService.retryEligible(scene)) {
                return true;
            }
            if (this.tryHandoffToLinearBattle(scene)) {
                return true;
            }
            this.world.tick(scene);
            return this.tryHandoffToLinearBattle(scene);
        }

        private boolean tryHandoffToLinearBattle(VqsvGameRuntime.Scene scene) {
            if (scene.session.world.currentSceneId != 1 || scene.session.world.currentRoomIndex != 1 || !scene.playerIntersectsSourceRect(370, 176, 80, 32)) {
                return false;
            }
            scene.stopPlayerForSourceEvent();
            scene.session.world.resumeMode = WorldResumeMode.LINEAR_EVENTS;
            scene.session.world.eventIndex = VqsvGameRuntime.Scene.room1BunnyOp13EventIndex + 1;
            scene.session.story.trace().add("UNIFIED-DESIGN Bunny Quest-Pet retry op13 handoff source=[1,1,0] rect=[370,176,80,32] nextEventIndex=" + scene.session.world.eventIndex);
            return true;
        }
    }
}

