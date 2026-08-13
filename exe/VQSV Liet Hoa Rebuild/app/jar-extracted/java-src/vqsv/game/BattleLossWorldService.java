/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.BichThuyHubRuntime;
import vqsv.game.BunnyQuestRetryService;
import vqsv.game.RecoveryCheckpointService;
import vqsv.game.StoryRetryService;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSaveRuntime;
import vqsv.pet.PetState;
import vqsv.source.PetSourceAdapter;
import vqsv.world.RegionalShopRespawnPolicy;

final class BattleLossWorldService {
    private BattleLossWorldService() {
    }

    static void prepare(VqsvGameRuntime.Scene scene, String string) {
        BattleLossWorldService.prepare(scene, string, BattleRequest.RuntimeProfile.PlayerDefeatResolution.NORMAL_WORLD_RECOVERY);
    }

    static void prepare(VqsvGameRuntime.Scene scene, String string, BattleRequest.RuntimeProfile.PlayerDefeatResolution playerDefeatResolution) {
        BichThuyHubRuntime.resetGymLotusForBattleLoss(scene);
        for (PetState petState : scene.session.pets.roster) {
            PetSourceAdapter.reviveFull(petState);
            petState.statusState.clearAll();
            petState.projectStatusStateToLegacy();
        }
        scene.session.progression.battleLoseWorldMode = 1;
        scene.session.progression.battleLoseReviveArmed = true;
        boolean bl = playerDefeatResolution == BattleRequest.RuntimeProfile.PlayerDefeatResolution.STORY_RETRY_LOCAL && scene.session.progression.storyRetryCheckpoint.active();
        boolean bl2 = playerDefeatResolution == BattleRequest.RuntimeProfile.PlayerDefeatResolution.QUEST_PET_RETRY_WORLD;
        scene.pendingStoryRetryRecovery = bl;
        scene.pendingQuestPetRetryRecovery = bl2;
        RegionalShopRespawnPolicy.Destination destination = scene.pendingBattleLossRespawn = bl ? null : RecoveryCheckpointService.battleLossDestination(scene);
        if (bl) {
            scene.session.progression.storyRetryCheckpoint.recoverForPrompt();
        }
        scene.session.story.trace().add("UNIFIED-DESIGN battle loss full recovery reason=" + string + " resolution=" + String.valueOf((Object)playerDefeatResolution) + " pets=" + scene.session.pets.roster.size() + " respawn=" + (String)(bl ? "story-local@" + scene.session.progression.storyRetryCheckpoint.checkpointId : (scene.pendingBattleLossRespawn == null ? "unsupported" : scene.pendingBattleLossRespawn.regionKey + "@[" + scene.pendingBattleLossRespawn.sceneId + "," + scene.pendingBattleLossRespawn.roomIndex + "," + scene.pendingBattleLossRespawn.transitionActorId + "]")) + " questPetRetry=" + bl2);
    }

    static boolean applyPending(VqsvGameRuntime.Scene scene) {
        if (scene.pendingStoryRetryRecovery) {
            scene.pendingStoryRetryRecovery = false;
            boolean bl = StoryRetryService.recoverPending(scene);
            BattleLossWorldService.finishRecoveryBoundary(scene);
            if (bl) {
                BattleLossWorldService.saveRecoveredState(scene, "story-local-loss-recovery");
            }
            return bl;
        }
        RegionalShopRespawnPolicy.Destination destination = scene.pendingBattleLossRespawn;
        if (destination == null) {
            return false;
        }
        scene.pendingBattleLossRespawn = null;
        boolean bl = scene.pendingQuestPetRetryRecovery;
        scene.pendingQuestPetRetryRecovery = false;
        boolean bl2 = VqsvFreeWorldRuntime.respawnAtRegionalShopEntrance(scene, destination);
        BattleLossWorldService.finishRecoveryBoundary(scene);
        if (!bl2) {
            scene.session.story.trace().add("UNIFIED-DESIGN battle loss respawn failed region=" + destination.regionKey + " target=[" + destination.sceneId + "," + destination.roomIndex + "," + destination.transitionActorId + "]");
        }
        scene.key0 = false;
        scene.keyBack = false;
        if (bl2) {
            if (bl) {
                BunnyQuestRetryService.restoreWorldOwner(scene, "post-battle regional recovery");
            }
            BattleLossWorldService.saveRecoveredState(scene, "regional-loss-recovery");
        }
        return bl2;
    }

    private static void finishRecoveryBoundary(VqsvGameRuntime.Scene scene) {
        scene.session.progression.battleLoseReviveArmed = false;
        scene.key0 = false;
        scene.keyBack = false;
        scene.keyUp = false;
        scene.keyDown = false;
        scene.keyLeft = false;
        scene.keyRight = false;
        scene.text = null;
        scene.choice = null;
        scene.session.runtime.battleOverlayTicks = 0;
    }

    private static void saveRecoveredState(VqsvGameRuntime.Scene scene, String string) {
        VqsvSaveRuntime.SaveResult saveResult = VqsvSaveRuntime.save(scene, VqsvSaveRuntime.SaveRequest.postCommit(string));
        if (!saveResult.success) {
            scene.session.story.trace().add("PENDING battle loss recovery save failed label=" + string + " detail=" + saveResult.detail);
        }
    }
}

