/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPlayerAppearanceRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.inventory.SpecialRewardState;
import vqsv.progression.RideProgression;
import vqsv.world.VqsvWorldRideTable;
import vqsv.world.WorldEngine;

final class VqsvRideRuntime {
    private static final VqsvWorldRideTable RIDE_TABLE = VqsvWorldRideTable.instance();
    private static final WorldEngine WORLD_ENGINE = new WorldEngine();

    private VqsvRideRuntime() {
    }

    static void applyRoomPolicy(VqsvGameRuntime.Scene scene, String string) {
        VqsvRideRuntime.applyRoomPolicy(scene, false, string);
    }

    static void restoreAfterLoad(VqsvGameRuntime.Scene scene) {
        VqsvRideRuntime.applyRoomPolicy(scene, true, "save-resume");
    }

    static void applySelectedRide(VqsvGameRuntime.Scene scene, String string) {
        VqsvRideRuntime.applyPlayerVisual(scene);
        scene.player.applyMode(0);
        scene.session.story.trace().add("PORTED source game.j.h ride selected source=" + string + " activeRide=" + scene.session.progression.ride.activeIndex + " speed=" + scene.session.progression.ride.playerMoveSpeed + " visual=" + scene.player.visualSpriteIndex);
    }

    static void dismount(VqsvGameRuntime.Scene scene, String string) {
        int n = scene.session.progression.ride.activeIndex;
        int n2 = scene.session.progression.ride.playerMoveSpeed;
        scene.session.progression.ride.dismount();
        VqsvRideRuntime.applyPlayerVisual(scene);
        scene.player.applyMode(0);
        scene.session.story.trace().add("PORTED source game.j.t ride dismount source=" + string + " activeRide=" + n + "->-1 speed=" + n2 + "->" + scene.session.progression.ride.playerMoveSpeed + " visual=" + scene.player.visualSpriteIndex);
    }

    static boolean tryDismountFromWorld(VqsvGameRuntime.Scene scene, String string) {
        block2: {
            block3: {
                if (scene.session.progression.ride.activeIndex != 2) break block2;
                if (scene.mapRenderer == null) break block3;
                if (WORLD_ENGINE.canLandFromHaiAu(scene.player.x, scene.player.y, scene.mapRenderer::terrainAtWorld)) break block2;
            }
            scene.session.story.trace().add("PORTED source game.j.s blocked Hai Au landing source=" + string + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return false;
        }
        VqsvRideRuntime.dismount(scene, string);
        return true;
    }

    static boolean rideUnlocked(VqsvGameRuntime.Scene scene, int n) {
        SpecialRewardState specialRewardState = scene.session.inventory.specialRewards.get(n + 1);
        return VqsvSourceOps.sourceSpecialUnlocked(specialRewardState);
    }

    private static void applyRoomPolicy(VqsvGameRuntime.Scene scene, boolean bl, String string) {
        boolean bl2;
        RideProgression rideProgression = scene.session.progression.ride;
        VqsvWorldRideTable.RoomPolicy roomPolicy = RIDE_TABLE.roomPolicy(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        if (roomPolicy == null) {
            rideProgression.applyRoomRestrictions(new int[]{1, 1, 1, 1});
        } else {
            rideProgression.applyRoomRestrictions(roomPolicy.restrictions());
        }
        int n = rideProgression.activeIndex;
        boolean bl3 = n < 0 || rideProgression.roomAllows(n);
        boolean bl4 = bl2 = n < 0 || !bl || VqsvRideRuntime.rideUnlocked(scene, n);
        if (!bl3 || !bl2) {
            rideProgression.dismount();
        } else if (n >= 0) {
            rideProgression.select(n);
        }
        VqsvRideRuntime.applyPlayerVisual(scene);
        scene.player.applyMode(0);
        scene.session.story.trace().add("PORTED source petRide.mid room policy source=" + string + " scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] restrictions=" + Arrays.toString(rideProgression.blocked) + " activeRide=" + n + "->" + rideProgression.activeIndex + " speed=" + rideProgression.playerMoveSpeed + " visual=" + scene.player.visualSpriteIndex);
    }

    private static void applyPlayerVisual(VqsvGameRuntime.Scene scene) {
        VqsvPlayerAppearanceRuntime.applyEffectiveAppearance(scene, "ride-projection");
    }
}

