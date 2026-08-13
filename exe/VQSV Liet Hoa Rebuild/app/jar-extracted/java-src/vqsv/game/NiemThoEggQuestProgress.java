/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.VqsvGameRuntime;
import vqsv.gameplay.EggService;

final class NiemThoEggQuestProgress {
    static final int TASK_ID = 6;
    static final int READY_FLAG = 16006;
    static final int TRACKING_INITIALIZED_FLAG = 16007;

    private NiemThoEggQuestProgress() {
    }

    static void onAccepted(VqsvGameRuntime.Scene scene) {
        scene.session.world.sourceWorldFlags.remove(16006);
        scene.session.world.sourceWorldFlags.add(16007);
        scene.session.story.trace().add("UNIFIED task16 egg objective armed drawIndex=" + scene.session.progression.egg.drawIndex());
    }

    static void recordHatch(VqsvGameRuntime.Scene scene, EggService.HatchResult hatchResult) {
        if (hatchResult == null || hatchResult.outcome != EggService.HatchOutcome.HATCHED || scene.sourceBranchTaskStatus(6) != 1 || scene.session.story.eventState.sourceEventStateComplete(4, 5, 4)) {
            return;
        }
        scene.session.world.sourceWorldFlags.add(16007);
        scene.session.world.sourceWorldFlags.add(16006);
        scene.session.story.trace().add("UNIFIED task16 egg objective ready species=" + hatchResult.speciesId + " drawIndex=" + scene.session.progression.egg.drawIndex());
    }

    static boolean isReady(VqsvGameRuntime.Scene scene) {
        if (scene.sourceBranchTaskStatus(6) != 1 || scene.session.story.eventState.sourceEventStateComplete(4, 5, 4)) {
            return false;
        }
        NiemThoEggQuestProgress.migrateLegacyStuckSave(scene);
        return scene.session.world.sourceWorldFlags.contains(16006);
    }

    static void onCompleted(VqsvGameRuntime.Scene scene) {
        scene.session.world.sourceWorldFlags.remove(16006);
        scene.session.world.sourceWorldFlags.remove(16007);
    }

    private static void migrateLegacyStuckSave(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.sourceWorldFlags.contains(16007)) {
            return;
        }
        scene.session.world.sourceWorldFlags.add(16007);
        if (scene.session.progression.egg.drawIndex() <= 0L) {
            return;
        }
        scene.session.world.sourceWorldFlags.add(16006);
        scene.session.story.trace().add("MIGRATED task16 legacy egg objective drawIndex=" + scene.session.progression.egg.drawIndex());
    }
}

