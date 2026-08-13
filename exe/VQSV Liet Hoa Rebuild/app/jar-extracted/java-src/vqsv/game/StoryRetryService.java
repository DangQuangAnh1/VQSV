/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Scene2Room1FreeWorld;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSaveRuntime;
import vqsv.world.StoryRetryCheckpointState;
import vqsv.world.WorldResumeMode;

final class StoryRetryService {
    static final String HARRY_CHECKPOINT = "story:s2:r0:g1:harry-rescue";
    static final String HARRY_DESCRIPTOR = "SCENE2_ROOM0_GROUP1_SOLDIERS";
    static final String HARRY_TABLEAU = "bich-thuy-harry-rescue-prebattle-v1";

    private StoryRetryService() {
    }

    static void armHarry(VqsvGameRuntime.Scene scene, int[] nArray) {
        StoryRetryCheckpointState storyRetryCheckpointState = scene.session.progression.storyRetryCheckpoint;
        storyRetryCheckpointState.arm(HARRY_CHECKPOINT, HARRY_DESCRIPTOR, HARRY_TABLEAU, 2, 0, 1, 2, 110, 300, 3, nArray);
        StoryRetryService.reconcileHarryTableau(scene, false);
        VqsvSaveRuntime.SaveResult saveResult = VqsvSaveRuntime.save(scene, VqsvSaveRuntime.SaveRequest.storyRetry("story-retry-harry-prebattle"));
        scene.session.story.trace().add((String)(saveResult.success ? "UNIFIED-DESIGN Harry story retry checkpoint armed and saved" : "PENDING Harry story retry checkpoint save failed: " + saveResult.detail));
    }

    static boolean recoverPending(VqsvGameRuntime.Scene scene) {
        StoryRetryCheckpointState storyRetryCheckpointState = scene.session.progression.storyRetryCheckpoint;
        if (!storyRetryCheckpointState.active()) {
            return false;
        }
        storyRetryCheckpointState.recoverForPrompt();
        if (HARRY_CHECKPOINT.equals(storyRetryCheckpointState.checkpointId)) {
            StoryRetryService.reconcileHarryTableau(scene, true);
            scene.session.runtime.activity = new Scene2Room1FreeWorld();
            return true;
        }
        return false;
    }

    static void reconcileAfterLoad(VqsvGameRuntime.Scene scene) {
        StoryRetryCheckpointState storyRetryCheckpointState = scene.session.progression.storyRetryCheckpoint;
        if (storyRetryCheckpointState.state == StoryRetryCheckpointState.State.COMMITTED) {
            storyRetryCheckpointState.clear();
            return;
        }
        if (!storyRetryCheckpointState.active()) {
            return;
        }
        storyRetryCheckpointState.recoverForPrompt();
        if (HARRY_CHECKPOINT.equals(storyRetryCheckpointState.checkpointId) && !scene.session.story.eventState.sourceEventStateComplete(2, 0, 1)) {
            StoryRetryService.reconcileHarryTableau(scene, true);
            scene.session.runtime.activity = new Scene2Room1FreeWorld();
            scene.session.story.trace().add("UNIFIED-DESIGN restored armed Harry story retry checkpoint");
        } else {
            storyRetryCheckpointState.clear();
        }
    }

    static void commitHarry(VqsvGameRuntime.Scene scene) {
        StoryRetryCheckpointState storyRetryCheckpointState = scene.session.progression.storyRetryCheckpoint;
        if (!HARRY_CHECKPOINT.equals(storyRetryCheckpointState.checkpointId)) {
            return;
        }
        storyRetryCheckpointState.commit();
        VqsvSaveRuntime.SaveResult saveResult = VqsvSaveRuntime.save(scene, VqsvSaveRuntime.SaveRequest.postCommit("story-retry-harry-post-commit"));
        storyRetryCheckpointState.clear();
        scene.session.story.trace().add((String)(saveResult.success ? "UNIFIED-DESIGN Harry post-victory commit saved" : "PENDING Harry post-victory commit save failed: " + saveResult.detail));
    }

    static void reconcileHarryTableau(VqsvGameRuntime.Scene scene, boolean bl) {
        StoryRetryCheckpointState storyRetryCheckpointState = scene.session.progression.storyRetryCheckpoint;
        if (bl || scene.session.world.currentSceneId != 2 || scene.session.world.currentRoomIndex != 0) {
            scene.loadWorldRoomWithoutMapLoading(2, 0, storyRetryCheckpointState.playerX, storyRetryCheckpointState.playerY);
        }
        scene.setPlayerPositionApprox(storyRetryCheckpointState.playerX, storyRetryCheckpointState.playerY);
        scene.player.direction = storyRetryCheckpointState.playerDirection;
        scene.player.visible = true;
        scene.player.applyMode(0);
        StoryRetryService.setActor(scene, 10, false, 0);
        StoryRetryService.setActor(scene, 11, false, 0);
        StoryRetryService.setActor(scene, 12, false, 0);
        StoryRetryService.setActor(scene, 16, true, 1);
        StoryRetryService.setActor(scene, 17, true, 1);
        StoryRetryService.setActor(scene, 18, true, 3);
        scene.text = null;
        scene.choice = null;
        scene.session.runtime.battleOverlayTicks = 0;
        scene.battleResultIndex = -1;
        scene.battleBranchTarget = -1;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
    }

    private static void setActor(VqsvGameRuntime.Scene scene, int n, boolean bl, int n2) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        scene.actors[n].visible = bl;
        scene.actors[n].setState(n2);
    }
}

