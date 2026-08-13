/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.VqsvGameRuntime;
import vqsv.world.RecoveryCheckpointState;
import vqsv.world.RegionalShopRespawnPolicy;

final class RecoveryCheckpointService {
    private RecoveryCheckpointService() {
    }

    static void observeReachedHub(VqsvGameRuntime.Scene scene) {
        RegionalShopRespawnPolicy.Destination destination = RecoveryCheckpointService.reachedHub(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        if (destination == null) {
            return;
        }
        RecoveryCheckpointState recoveryCheckpointState = scene.session.progression.recoveryCheckpoint;
        if (destination.regionKey.equals(recoveryCheckpointState.checkpointId)) {
            return;
        }
        recoveryCheckpointState.unlock(destination);
        scene.session.story.trace().add("UNIFIED-DESIGN recovery checkpoint commissioned id=" + destination.regionKey + " room=[" + destination.sceneId + "," + destination.roomIndex + "] actor=" + destination.transitionActorId);
    }

    static void migrateLegacySave(VqsvGameRuntime.Scene scene, int n) {
        if (n >= 11) {
            return;
        }
        RegionalShopRespawnPolicy.Destination destination = scene.session.world.currentSceneId == 2 && scene.session.world.currentRoomIndex == 0 && !scene.session.story.eventState.sourceEventStateComplete(2, 0, 1) ? RegionalShopRespawnPolicy.byKey("village") : RegionalShopRespawnPolicy.resolve(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        if (destination != null) {
            scene.session.progression.recoveryCheckpoint.unlock(destination);
            scene.session.story.trace().add("PORTED legacy save recovery checkpoint migration version=" + n + " id=" + destination.regionKey);
        }
    }

    static RegionalShopRespawnPolicy.Destination currentDestination(VqsvGameRuntime.Scene scene) {
        RecoveryCheckpointState recoveryCheckpointState = scene.session.progression.recoveryCheckpoint;
        RegionalShopRespawnPolicy.Destination destination = RegionalShopRespawnPolicy.byKey(recoveryCheckpointState.checkpointId);
        return destination == null ? RegionalShopRespawnPolicy.byKey("village") : destination;
    }

    static RegionalShopRespawnPolicy.Destination battleLossDestination(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 7) {
            return RegionalShopRespawnPolicy.tinhVanGuardianRecovery();
        }
        return RecoveryCheckpointService.currentDestination(scene);
    }

    private static RegionalShopRespawnPolicy.Destination reachedHub(int n, int n2) {
        if (n == 1 && n2 == 0) {
            return RegionalShopRespawnPolicy.byKey("village");
        }
        if (n == 2 && n2 == 1) {
            return RegionalShopRespawnPolicy.byKey("bich-thuy");
        }
        if (n == 3 && n2 == 3) {
            return RegionalShopRespawnPolicy.byKey("nguyen-moc");
        }
        if (n == 4 && n2 == 0) {
            return RegionalShopRespawnPolicy.byKey("niem-tho");
        }
        if (n == 5 && n2 == 3) {
            return RegionalShopRespawnPolicy.byKey("hac-thach-north");
        }
        if (n == 5 && n2 == 5) {
            return RegionalShopRespawnPolicy.byKey("hac-thach-south");
        }
        if (n == 7 && n2 == 2) {
            return RegionalShopRespawnPolicy.byKey("blc");
        }
        return null;
    }
}

