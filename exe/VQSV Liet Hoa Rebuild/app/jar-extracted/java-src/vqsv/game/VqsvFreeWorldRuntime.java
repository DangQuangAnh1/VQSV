/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import vqsv.game.Actor;
import vqsv.game.BlcC2Runtime;
import vqsv.game.BlcC3Runtime;
import vqsv.game.BlcC4Runtime;
import vqsv.game.HacThachC2Runtime;
import vqsv.game.HacThachC3Runtime;
import vqsv.game.NiemThoC3Runtime;
import vqsv.game.PhoenixC3Runtime;
import vqsv.game.Room0PostGroup6FreeWorld;
import vqsv.game.Scene2Room1FreeWorld;
import vqsv.game.VqsvFreeWorldEncounterProducer;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSourceLaserRuntime;
import vqsv.game.VqsvSourceWorldObstacleRuntime;
import vqsv.game.VqsvWorldResumeDescriptor;
import vqsv.world.RegionalShopRespawnPolicy;
import vqsv.world.WorldActorPointerEngine;
import vqsv.world.WorldEngine;
import vqsv.world.WorldInteractionEngine;
import vqsv.world.WorldResumeMode;
import vqsv.world.WorldRoomCatalog;
import vqsv.world.WorldTalkPromptEngine;
import vqsv.world.WorldTransitionEngine;

final class VqsvFreeWorldRuntime {
    private static final int PLAYER_HALF_SIZE = 8;
    private static final int SOURCE_WATER_TERRAIN = 2;
    private static final int THUY_LAM_BADGE_ID = 3;
    private static final int PLAYER_WALK_MODE = 3;
    private static final int PLAYER_SWIM_MOVE_MODE = 6;
    private static final int PLAYER_SWIM_IDLE_MODE = 9;
    private static final short[] BLC_PUZZLE_FALLBACK_MASK = new short[]{-8, -8, 16, 16};
    private static final WorldEngine WORLD_ENGINE = new WorldEngine();
    private static final WorldActorPointerEngine POINTER_ENGINE = new WorldActorPointerEngine();
    private static final WorldInteractionEngine INTERACTION_ENGINE = new WorldInteractionEngine();
    private static final WorldTalkPromptEngine TALK_PROMPT_ENGINE = new WorldTalkPromptEngine();
    private static final WorldTransitionEngine TRANSITION_ENGINE = new WorldTransitionEngine();

    private VqsvFreeWorldRuntime() {
    }

    static void prepareTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        VqsvFreeWorldRuntime.prepareTransition(scene, n, n2, n3, n4, scene.session.world.transitionDirection);
    }

    static void prepareTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        scene.session.world.transitionCenterX = n;
        scene.session.world.transitionCenterY = n2;
        scene.session.world.transitionWidth = n3;
        scene.session.world.transitionHeight = n4;
        scene.session.world.transitionDirection = n5;
    }

    static void markWorldTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        scene.session.world.nextWorldF = n;
        scene.session.world.nextWorldG = n2;
        scene.session.world.nextWorldActor = n3;
    }

    static boolean trySourceTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        if (scene.session.world.currentSceneId == scene.session.world.nextWorldF && scene.session.world.currentRoomIndex == scene.session.world.nextWorldG && n == scene.session.world.nextWorldActor) {
            if (VqsvFreeWorldRuntime.playerIntersectsSourceTransitionMask(scene, n)) {
                return false;
            }
            scene.session.world.nextWorldF = -1;
            scene.session.world.nextWorldG = -1;
            scene.session.world.nextWorldActor = -1;
            scene.session.story.trace().add("PORTED source transition arrival latch released actor=" + n);
        }
        int n6 = scene.session.world.currentSceneId;
        int n7 = scene.session.world.currentRoomIndex;
        Actor actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        boolean bl = actor != null && (actor.spriteIndex == 310 || actor.spriteIndex == 320);
        WorldTransitionEngine.TransitionResult transitionResult = TRANSITION_ENGINE.evaluate(new WorldTransitionEngine.TransitionInput(VqsvFreeWorldEncounterProducer.battleActive(scene), scene.player.direction, n2, n3, n4, n5, bl), () -> VqsvFreeWorldRuntime.playerIntersectsSourceTransitionMask(scene, n));
        if (transitionResult.status == WorldTransitionEngine.TransitionStatus.BLOCKED) {
            return false;
        }
        if (transitionResult.status == WorldTransitionEngine.TransitionStatus.UNSUPPORTED_TARGET) {
            scene.session.story.trace().add("PENDING type1 transition target not implemented [" + n3 + "," + n4 + "," + n5 + "] sourceActor=" + n + " no world mutation");
            return false;
        }
        WorldTransitionEngine.RoomLoadRequest roomLoadRequest = transitionResult.loadRequest;
        VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
        scene.session.story.trace().add("PORTED source type1 transition trigger actor=" + n + " sourceC=" + n2 + " requiredDir=" + transitionResult.requiredDirection + " from=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] target=[" + roomLoadRequest.targetSceneId + "," + roomLoadRequest.targetRoomIndex + "," + roomLoadRequest.targetActorId + "]");
        VqsvFreeWorldRuntime.markWorldTransition(scene, roomLoadRequest.targetSceneId, roomLoadRequest.targetRoomIndex, roomLoadRequest.targetActorId);
        return VqsvFreeWorldRuntime.loadImplementedTransitionTarget(scene, roomLoadRequest.targetSceneId, roomLoadRequest.targetRoomIndex, roomLoadRequest.targetActorId, n6, n7);
    }

    static boolean respawnAtRegionalShopEntrance(VqsvGameRuntime.Scene scene, RegionalShopRespawnPolicy.Destination destination) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (destination == null || !WorldRoomCatalog.supportsTransition(destination.sceneId, destination.roomIndex)) {
            return false;
        }
        VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
        VqsvFreeWorldRuntime.markWorldTransition(scene, destination.sceneId, destination.roomIndex, destination.transitionActorId);
        boolean bl = VqsvFreeWorldRuntime.loadImplementedTransitionTarget(scene, destination.sceneId, destination.roomIndex, destination.transitionActorId, n, n2);
        if (bl && destination.sceneId == 1) {
            scene.session.world.resumeMode = WorldResumeMode.POST_GROUP6_FREE_WORLD;
            scene.session.runtime.activity = new Room0PostGroup6FreeWorld();
        }
        if (bl) {
            scene.session.story.trace().add("UNIFIED-DESIGN battle loss respawn region=" + destination.regionKey + " from=[" + n + "," + n2 + "] target=[" + destination.sceneId + "," + destination.roomIndex + "," + destination.transitionActorId + "] player=[" + scene.player.x + "," + scene.player.y + "]");
        }
        return bl;
    }

    private static boolean loadImplementedTransitionTarget(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        if (n == 1 && n2 == 0) {
            scene.loadScene1Room0(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            VqsvFreeWorldRuntime.restoreScene1PostGroup6WorldOwnerIfReady(scene);
            scene.session.story.trace().add("PORTED/APPROX loaded scene=1 room=0 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        if (n == 1 && n2 == 1) {
            scene.loadScene1Room1(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            VqsvFreeWorldRuntime.restoreScene1PostGroup6WorldOwnerIfReady(scene);
            scene.session.story.trace().add("PORTED/APPROX loaded scene=1 room=1 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        if (n == 1 && n2 == 2) {
            scene.loadScene1Room2(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            VqsvFreeWorldRuntime.restoreScene1PostGroup6WorldOwnerIfReady(scene);
            scene.session.story.trace().add("PORTED/APPROX loaded scene=1 room=2 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        if (n == 1 && n2 == 3) {
            scene.loadScene1Room3FreeWorld(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            VqsvFreeWorldRuntime.restoreScene1PostGroup6WorldOwnerIfReady(scene);
            scene.session.story.trace().add("PORTED source loaded scene=1 room=3 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "] map8 no intro replay");
            return true;
        }
        if (n == 1 && n2 == 4) {
            scene.loadScene1Room4(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            VqsvFreeWorldRuntime.restoreScene1PostGroup6WorldOwnerIfReady(scene);
            scene.session.story.trace().add("PORTED source loaded scene=1 room=4 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "] map7 actors=54");
            return true;
        }
        if (n == 1 && n2 == 5) {
            scene.loadScene1Room5(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            VqsvFreeWorldRuntime.restoreScene1PostGroup6WorldOwnerIfReady(scene);
            scene.session.story.trace().add("PORTED source loaded scene=1 room=5 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "] map9 actors=30");
            return true;
        }
        if (n == 1 && n2 == 6) {
            scene.loadScene1Room6(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            VqsvFreeWorldRuntime.restoreScene1PostGroup6WorldOwnerIfReady(scene);
            scene.session.story.trace().add("PORTED source loaded scene=1 room=6 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "] map1 actors=28");
            return true;
        }
        if (n == 2 && n2 >= 0 && n2 <= 7 || n == 9 && n2 >= 0 && n2 <= 7 || n == 6 && n2 >= 0 && n2 <= 1 || n == 7 && n2 >= 0 && n2 <= 12 || n == 8 && n2 >= 0 && n2 <= 6 || n == 10 && (n2 >= 1 && n2 <= 8 || n2 == 0 || n2 >= 9 && n2 <= 11 || n2 == 12 || n2 == 13 || n2 == 14) || n == 3 && n2 >= 0 && n2 <= 7 || n == 4 && n2 >= 0 && n2 <= 12 || n == 5 && n2 >= 0 && n2 <= 6 || n == 11 && (n2 >= 0 && n2 <= 3 || n2 == 12 || n2 == 13 || n2 >= 16 && n2 <= 28 || n2 >= 8 && n2 <= 11 || n2 == 14)) {
            scene.loadWorldRoom(n, n2, scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.reconcileBichThuyLeafArrival(scene, n4, n5, n, n2, n3);
            VqsvFreeWorldRuntime.reconcileBlcRouteCloudArrival(scene, n4, n5, n, n2, n3);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.session.runtime.activity = new Scene2Room1FreeWorld();
            scene.session.story.trace().add("PORTED source Bich Thuy transition loaded scene=" + n + " room=" + n2 + " targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        if (n == 11 && n2 == 4) {
            scene.loadScene11Room4(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            scene.session.story.trace().add("PORTED source loaded scene=11 room=4 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        if (n == 11 && n2 == 5) {
            scene.loadScene11Room5(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            scene.session.story.trace().add("PORTED source loaded scene=11 room=5 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        if (n == 11 && n2 == 6) {
            scene.loadScene11Room6(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            scene.session.story.trace().add("PORTED source loaded scene=11 room=6 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        if (n == 11 && n2 == 7) {
            scene.loadScene11Room7(scene.player.x, scene.player.y);
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n3, 16);
            scene.session.story.trace().add("PORTED source loaded scene=11 room=7 targetActor=" + n3 + " player=[" + scene.player.x + "," + scene.player.y + "] map77 actors=9");
            return true;
        }
        return false;
    }

    private static void restoreScene1PostGroup6WorldOwnerIfReady(VqsvGameRuntime.Scene scene) {
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 0, 6)) {
            return;
        }
        scene.session.world.resumeMode = WorldResumeMode.POST_GROUP6_FREE_WORLD;
        scene.session.runtime.activity = VqsvWorldResumeDescriptor.restoreActivity(scene, WorldResumeMode.POST_GROUP6_FREE_WORLD);
        scene.session.story.trace().add("PORTED source scene1 transition installs canonical post-group6 world owner room=" + scene.session.world.currentRoomIndex);
    }

    static void reconcileBichThuyLeafArrival(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        if (n == 11 && n2 == 9 && n3 == 2 && n4 == 1 && n5 == 8) {
            VqsvFreeWorldRuntime.resetSourceLeafActorsToCanonical(scene, 13, 14);
            scene.session.story.trace().add("PORTED source Bich Thuy hub lotus reset reason=return-from-Abra-house actors=[13,14]");
            return;
        }
        if (n == 2 && n2 == 2 && n3 == 2 && n4 == 1 && n5 == 11 && scene.session.world.actorPosition(2, 1, 14) == null) {
            VqsvFreeWorldRuntime.positionLeafAtDownstreamShore(scene, 14, "return-from-scene2-room2");
        }
    }

    static void reconcileBlcRouteCloudArrival(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        if (n == 7 && n2 == 3 && n3 == 7 && n4 == 4 && n5 == 0) {
            VqsvFreeWorldRuntime.stageBlcRouteCloudsForOutwardEntry(scene, "outward-from-scene7-room3");
            return;
        }
        if (n == 10 && n2 == 1 && n3 == 7 && n4 == 4 && n5 == 1) {
            VqsvFreeWorldRuntime.stageBlcRouteCloudsForReturnEntry(scene, "return-from-scene10-room1");
        }
    }

    static void reconcileBlcRouteCloudForCurrentSide(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 7 || scene.session.world.currentRoomIndex != 4 || scene.actors[2] == null || scene.actors[2].variant != 9 || scene.mapRenderer == null) {
            return;
        }
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(7, 4);
        if (roomDefinition == null) {
            return;
        }
        if (scene.player.y < roomDefinition.actor((int)25).y - 16) {
            VqsvFreeWorldRuntime.stageBlcRouteCloudsForReturnEntry(scene, "player-restored-on-upper-island");
            return;
        }
        if (scene.player.x < roomDefinition.actor((int)23).x - 16 && scene.player.y < roomDefinition.actor((int)24).y - 16) {
            VqsvFreeWorldRuntime.ensureSourcePlatformAtShore(scene, 23, 3, "player-restored-on-left-middle-island");
        }
        if (scene.player.x > roomDefinition.actor((int)2).x + 16 && scene.player.y > roomDefinition.actor((int)23).y - 16) {
            VqsvFreeWorldRuntime.ensureSourcePlatformAtShore(scene, 2, 1, "player-restored-on-right-lower-island");
        }
        if (scene.player.x < roomDefinition.actor((int)24).x + 64 && scene.player.y > roomDefinition.actor((int)24).y + 16) {
            VqsvFreeWorldRuntime.ensureSourcePlatformAtShore(scene, 24, 0, "player-restored-on-lower-left-island");
        }
    }

    private static void stageBlcRouteCloudsForOutwardEntry(VqsvGameRuntime.Scene scene, String string) {
        VqsvFreeWorldRuntime.resetSourceLeafActorsToCanonical(scene, 2, 23, 24, 25);
        scene.session.story.trace().add("PORTED BLC route outward cloud formation reason=" + string);
    }

    private static void stageBlcRouteCloudsForReturnEntry(VqsvGameRuntime.Scene scene, String string) {
        VqsvFreeWorldRuntime.resetSourceLeafActorsToCanonical(scene, 2, 23, 24, 25);
        VqsvFreeWorldRuntime.positionSourcePlatformAtShore(scene, 2, 1, string);
        VqsvFreeWorldRuntime.positionSourcePlatformAtShore(scene, 23, 3, string);
        VqsvFreeWorldRuntime.positionSourcePlatformAtShore(scene, 25, 2, string);
        scene.session.story.trace().add("PORTED BLC route return cloud formation reason=" + string);
    }

    private static void ensureSourcePlatformAtShore(VqsvGameRuntime.Scene scene, int n, int n2, String string) {
        int[] nArray = VqsvFreeWorldRuntime.sourcePlatformEndpointFromCanonical(scene, n, n2);
        Actor actor = scene.actors[n];
        if (actor.x != nArray[0] || actor.y != nArray[1]) {
            VqsvFreeWorldRuntime.positionSourcePlatformAtShore(scene, n, n2, string);
        }
    }

    static void reconcileLowerBichThuyLeafAfterSaveRestore(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 2 || scene.session.world.currentRoomIndex != 1 || scene.session.world.actorPosition(2, 1, 14) != null || scene.actors[14] == null) {
            return;
        }
        int[] nArray = VqsvFreeWorldRuntime.downstreamLeafEndpoint(scene, 14);
        if (scene.player.y > nArray[1] + 16) {
            VqsvFreeWorldRuntime.positionLeafAtDownstreamShore(scene, 14, "save-player-on-lower-shore");
        }
    }

    private static void positionLeafAtDownstreamShore(VqsvGameRuntime.Scene scene, int n, String string) {
        Actor actor;
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (actor == null || actor.variant != 10 || scene.mapRenderer == null) {
            return;
        }
        int[] nArray = VqsvFreeWorldRuntime.downstreamLeafEndpoint(scene, n);
        actor.x = nArray[0];
        actor.y = nArray[1];
        actor.direction = 0;
        actor.applyMode(0);
        scene.session.world.rememberActorPosition(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, n, actor.x, actor.y);
        scene.session.story.trace().add("PORTED source Bich Thuy lower-route leaf recovery actor=" + n + " position=[" + actor.x + "," + actor.y + "] reason=" + string);
    }

    private static int[] downstreamLeafEndpoint(VqsvGameRuntime.Scene scene, int n) {
        int n2;
        int n3;
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        if (roomDefinition == null || n < 0 || n >= roomDefinition.actorCount()) {
            return new int[]{scene.actors[n].x, scene.actors[n].y};
        }
        WorldRoomCatalog.ActorDefinition actorDefinition = roomDefinition.actor(n);
        int n4 = actorDefinition.x;
        int n5 = actorDefinition.y;
        for (int i = 0; i < 512 && (n3 = scene.mapRenderer.terrainAtWorld(n4, n2 = n5 + 4)) != 1; ++i) {
            n5 = n2;
            if (n3 != 2) break;
        }
        return new int[]{n4, n5};
    }

    static void setPlayerPositionApprox(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.session.world.playerX = n;
        scene.session.world.playerY = n2;
        scene.player.x = n;
        scene.player.y = n2;
        scene.player.direction = scene.session.world.transitionDirection;
        VqsvFreeWorldRuntime.applySourcePlayerIdleMode(scene, n, n2);
        scene.player.visible = true;
        scene.setCameraCenter(n, n2);
    }

    static void placePlayerAtTransitionActorApprox(VqsvGameRuntime.Scene scene, int n, int n2) {
        WorldRoomCatalog.ActorDefinition actorDefinition;
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        Actor actor = scene.actors[n];
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        WorldRoomCatalog.ActorDefinition actorDefinition2 = actorDefinition = roomDefinition != null && n < roomDefinition.actorCount() ? roomDefinition.actor(n) : null;
        if (actorDefinition != null && actorDefinition.sourceKind == 1 && actorDefinition.sourceTransitionDirection >= 0) {
            VqsvFreeWorldRuntime.placePlayerAtExactSourceTransitionActor(scene, n, actor, actorDefinition.sourceTransitionDirection);
            return;
        }
        int n3 = actor.x - Math.floorMod(actor.x, n2);
        int n4 = actor.y - Math.floorMod(actor.y, n2);
        int[] nArray = VqsvFreeWorldRuntime.clampPlayerToMapBounds(scene, n3, n4, n2);
        scene.session.world.playerX = nArray[0];
        scene.session.world.playerY = nArray[1];
        scene.player.x = scene.session.world.playerX;
        scene.player.y = scene.session.world.playerY;
        scene.player.direction = actor.direction;
        VqsvFreeWorldRuntime.applySourcePlayerIdleMode(scene, scene.player.x, scene.player.y);
        scene.player.visible = true;
        scene.setCameraCenter(scene.session.world.playerX, scene.session.world.playerY);
        if (nArray[0] != n3 || nArray[1] != n4) {
            scene.session.story.trace().add("PORTED PS-2 transition spawn bounds repair actor=" + n + " snapped=[" + n3 + "," + n4 + "] repaired=[" + nArray[0] + "," + nArray[1] + "]");
        }
    }

    private static void placePlayerAtExactSourceTransitionActor(VqsvGameRuntime.Scene scene, int n, Actor actor, int n2) {
        int n3 = actor.x - Math.floorMod(actor.x, 8);
        int n4 = actor.y - Math.floorMod(actor.y, 8);
        int n5 = actor.spriteIndex == 222 ? 24 : 32;
        int[] nArray = VqsvFreeWorldRuntime.clampPlayerToMapBounds(scene, n3 += VqsvFreeWorldRuntime.directionDx(n2, n5), n4 += VqsvFreeWorldRuntime.directionDy(n2, n5));
        scene.session.world.playerX = nArray[0];
        scene.session.world.playerY = nArray[1];
        scene.player.x = nArray[0];
        scene.player.y = nArray[1];
        scene.player.direction = n2;
        VqsvFreeWorldRuntime.applySourcePlayerIdleMode(scene, scene.player.x, scene.player.y);
        scene.player.visible = true;
        scene.setCameraCenter(scene.player.x, scene.player.y);
        scene.session.story.trace().add("PORTED source game.l.ad transition arrival actor=" + n + " grid=8 direction=" + n2 + " inward=" + n5 + " player=[" + scene.player.x + "," + scene.player.y + "]");
    }

    static int[] clampPlayerToMapBounds(VqsvGameRuntime.Scene scene, int n, int n2) {
        return VqsvFreeWorldRuntime.clampPlayerToMapBounds(scene, n, n2, 8);
    }

    private static int[] clampPlayerToMapBounds(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        if (scene.mapRenderer == null) {
            return new int[]{n, n2};
        }
        return new int[]{VqsvFreeWorldRuntime.clampWorldCoordinate(n, scene.mapRenderer.mapWidthPixels(), n3), VqsvFreeWorldRuntime.clampWorldCoordinate(n2, scene.mapRenderer.mapHeightPixels(), n3)};
    }

    private static int clampWorldCoordinate(int n, int n2, int n3) {
        int n4 = Math.max(0, Math.min(n3, n2 / 2));
        return Math.max(n4, Math.min(n, n2 - n4));
    }

    static void tickFreeWorldPlayer(VqsvGameRuntime.Scene scene) {
        VqsvFreeWorldRuntime.tickFreeWorldPlayer(scene, true);
    }

    static void tickFreeWorldPlayerWithoutEncounters(VqsvGameRuntime.Scene scene) {
        VqsvFreeWorldRuntime.tickFreeWorldPlayer(scene, false);
    }

    private static void tickFreeWorldPlayer(VqsvGameRuntime.Scene scene, boolean bl) {
        boolean bl2;
        if (VqsvSourceWorldObstacleRuntime.tick(scene)) {
            scene.setCameraCenter(scene.player.x, scene.player.y);
            return;
        }
        boolean bl3 = bl2 = scene.session.progression.ride.activeIndex == 2 && scene.session.progression.ride.roomAllows(2);
        if (VqsvFreeWorldRuntime.tickSourceLeafRide(scene) || !bl2 && VqsvFreeWorldRuntime.tryStartSourceLeafRide(scene)) {
            scene.setCameraCenter(scene.player.x, scene.player.y);
            return;
        }
        WorldEngine.MovementInput movementInput = new WorldEngine.MovementInput(scene.keyUp, scene.keyDown, scene.keyLeft, scene.keyRight);
        WorldEngine.MovementState movementState = new WorldEngine.MovementState(scene.player.x, scene.player.y, scene.player.direction, scene.session.progression.ride.playerMoveSpeed, bl2 ? WorldEngine.MovementMode.HAI_AU_FLIGHT : WorldEngine.MovementMode.NORMAL);
        WorldEngine.MapBounds mapBounds = new WorldEngine.MapBounds(scene.mapRenderer != null, scene.mapRenderer == null ? 0 : scene.mapRenderer.mapWidthPixels(), scene.mapRenderer == null ? 0 : scene.mapRenderer.mapHeightPixels(), 8);
        BlcLaserPush blcLaserPush = bl2 ? null : VqsvFreeWorldRuntime.tryPrepareBlcLaserPush(scene);
        WorldEngine.MovementResult movementResult = WORLD_ENGINE.tickMovement(movementInput, movementState, mapBounds, (n, n2) -> scene.mapRenderer == null ? -1 : scene.mapRenderer.terrainAtWorld(n, n2), n -> scene.session.progression.badges.achieved(n), VqsvFreeWorldRuntime.actorLookup(scene));
        if (blcLaserPush != null) {
            if (movementResult.moved) {
                VqsvFreeWorldRuntime.rememberBlcLaserPosition(scene, blcLaserPush.actorId, blcLaserPush.actor);
                scene.session.story.trace().add("PORTED source BLC-C2 behavior8 push actor=" + blcLaserPush.actorId + " position=[" + blcLaserPush.actor.x + "," + blcLaserPush.actor.y + "] direction=" + movementResult.direction);
            } else {
                blcLaserPush.rollback();
            }
        }
        int n3 = movementResult.moved ? movementResult.x : scene.player.x;
        int n4 = movementResult.moved ? movementResult.y : scene.player.y;
        boolean bl4 = VqsvFreeWorldRuntime.sourcePlayerSwimming(scene, n3, n4);
        if (!movementResult.movementIntent) {
            VqsvFreeWorldRuntime.applySourcePlayerIdleMode(scene, n3, n4);
        } else {
            scene.player.direction = movementResult.direction;
            scene.player.applyMode(bl4 ? 6 : 3);
        }
        if (movementResult.moved) {
            scene.player.x = movementResult.x;
            scene.player.y = movementResult.y;
            scene.session.world.playerX = movementResult.x;
            scene.session.world.playerY = movementResult.y;
            VqsvFreeWorldRuntime.tickSourceWorldTimers(scene, bl);
        } else {
            VqsvFreeWorldEncounterProducer.afterSuccessfulMovementWithoutEncounter(scene);
        }
        scene.setCameraCenter(scene.player.x, scene.player.y);
    }

    static void writeMovementTrace(VqsvGameRuntime.Scene scene, String string) {
        System.out.println(string);
        try {
            Files.write(VqsvFreeWorldRuntime.movementTracePath(), (string + System.lineSeparator()).getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static Path movementTracePath() {
        String string = System.getProperty("vqsv.movementTrace");
        if (string != null && !string.isEmpty()) {
            return Paths.get(string, new String[0]);
        }
        string = System.getenv("VQSV_MOVEMENT_TRACE");
        if (string != null && !string.isEmpty()) {
            return Paths.get(string, new String[0]);
        }
        String string2 = System.getProperty("vqsv.trace.dir");
        if (string2 != null && !string2.isEmpty()) {
            return Paths.get(string2, "vqsv-movement-trace.log");
        }
        return Paths.get(System.getProperty("user.dir", "."), "vqsv-movement-trace.log");
    }

    private static boolean sourcePlayerSwimming(VqsvGameRuntime.Scene scene, int n, int n2) {
        return scene.mapRenderer != null && scene.session.progression.ride.activeIndex < 0 && scene.session.progression.badges.achieved(3) && scene.mapRenderer.terrainAtWorld(n, n2) == 2;
    }

    private static void applySourcePlayerIdleMode(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.player.applyMode(VqsvFreeWorldRuntime.sourcePlayerSwimming(scene, n, n2) ? 9 : 0);
    }

    private static boolean tryStartSourceLeafRide(VqsvGameRuntime.Scene scene) {
        if (!VqsvFreeWorldRuntime.supportsSourcePlatformRide(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex) || scene.mapRenderer == null) {
            return false;
        }
        int n = VqsvFreeWorldRuntime.requestedDirection(scene);
        if (n < 0) {
            return false;
        }
        int n2 = scene.mapRenderer.terrainAtWorld(scene.player.x, scene.player.y);
        if (n2 == 1 || n2 == 2) {
            return false;
        }
        for (int i = 0; i < scene.actors.length; ++i) {
            boolean bl;
            Actor actor = scene.actors[i];
            if (actor == null || !actor.visible || actor.sourceKind != 0 || actor.variant != 9 && actor.variant != 10) continue;
            boolean bl2 = bl = actor.variant == 9;
            if (bl && n != 1 && n != 3 || !bl && n != 0 && n != 2 || !VqsvFreeWorldRuntime.sourcePlatformCanAdvance(actor, VqsvFreeWorldRuntime.sourcePlatformTerrainAhead(scene, actor, actor.x, actor.y, n, 4))) continue;
            scene.player.direction = n;
            if (!VqsvFreeWorldRuntime.projectedPlayerIntersectsActorSourceMask(scene, i, n)) continue;
            scene.sourceLeafRideActor = i;
            scene.sourceLeafRideDirection = n;
            scene.sourceLeafRidePhase = 0;
            scene.sourceLeafRideTicks = 7;
            actor.direction = n;
            actor.applyMode(bl ? 1 : 2);
            scene.player.applyMode(7);
            scene.session.story.trace().add("PORTED source leaf platform attach scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] actor=" + i + " behavior=" + actor.variant + " direction=" + n + " boardingTicks=7");
            return true;
        }
        return false;
    }

    private static boolean projectedPlayerIntersectsActorSourceMask(VqsvGameRuntime.Scene scene, int n, int n2) {
        int n3 = Math.max(1, Math.abs(scene.session.progression.ride.playerMoveSpeed));
        int n4 = scene.player.x + VqsvFreeWorldRuntime.directionDx(n2, n3);
        int n5 = scene.player.y + VqsvFreeWorldRuntime.directionDy(n2, n3);
        WorldInteractionEngine.ActorQueryResult actorQueryResult = INTERACTION_ENGINE.evaluate(new WorldInteractionEngine.ActorQueryInput(VqsvFreeWorldEncounterProducer.battleActive(scene), WorldInteractionEngine.ActorQueryType.INTERSECTION, n, n4, n5, n2), () -> VqsvFreeWorldRuntime.actorSnapshot(scene, n, false));
        return actorQueryResult.matches();
    }

    private static boolean tickSourceLeafRide(VqsvGameRuntime.Scene scene) {
        boolean bl;
        int n;
        Actor actor;
        if (scene.sourceLeafRideActor < 0) {
            return false;
        }
        Actor actor2 = actor = scene.sourceLeafRideActor < scene.actors.length ? scene.actors[scene.sourceLeafRideActor] : null;
        if (actor == null || scene.mapRenderer == null) {
            VqsvFreeWorldRuntime.finishSourceLeafRide(scene, actor);
            return true;
        }
        int n2 = scene.sourceLeafRideDirection;
        int n3 = VqsvFreeWorldRuntime.sourcePlatformTravelTerrain(actor);
        int n4 = n = n3 == 1 ? 2 : 1;
        if (scene.sourceLeafRidePhase == 0) {
            VqsvFreeWorldRuntime.movePlayerUnchecked(scene, n2, 4);
            if (--scene.sourceLeafRideTicks <= 0) {
                scene.sourceLeafRidePhase = 1;
            }
            return true;
        }
        if (scene.sourceLeafRidePhase == 1) {
            int n5 = VqsvFreeWorldRuntime.sourcePlatformTerrainAhead(scene, actor, actor.x, actor.y, n2, 4);
            if (!VqsvFreeWorldRuntime.sourcePlatformCanAdvance(actor, n5)) {
                scene.sourceLeafRidePhase = 2;
                scene.sourceLeafRideTicks = 7;
                scene.session.story.trace().add("PORTED source leaf platform shore scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] actor=" + scene.sourceLeafRideActor + " position=[" + actor.x + "," + actor.y + "]");
                return true;
            }
            int n6 = actor.x + VqsvFreeWorldRuntime.directionDx(n2, 4);
            int n7 = actor.y + VqsvFreeWorldRuntime.directionDy(n2, 4);
            actor.x = n6;
            actor.y = n7;
            VqsvFreeWorldRuntime.movePlayerUnchecked(scene, n2, 4);
            return true;
        }
        int n8 = scene.mapRenderer.terrainAtWorld(scene.player.x, scene.player.y);
        int n9 = scene.player.x + VqsvFreeWorldRuntime.directionDx(n2, 4);
        int n10 = scene.player.y + VqsvFreeWorldRuntime.directionDy(n2, 4);
        int n11 = scene.mapRenderer.terrainAtWorld(n9, n10);
        boolean bl2 = bl = n8 != 1 && n8 != 2;
        if (n11 == n || bl && n11 == n3) {
            VqsvFreeWorldRuntime.finishSourceLeafRide(scene, actor);
            return true;
        }
        VqsvFreeWorldRuntime.movePlayerUnchecked(scene, n2, 4);
        if (--scene.sourceLeafRideTicks <= 0) {
            VqsvFreeWorldRuntime.finishSourceLeafRide(scene, actor);
        }
        return true;
    }

    private static void finishSourceLeafRide(VqsvGameRuntime.Scene scene, Actor actor) {
        if (actor != null) {
            actor.applyMode(0);
            if (actor.variant == 9 || actor.variant == 10) {
                scene.session.world.rememberActorPosition(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, scene.sourceLeafRideActor, actor.x, actor.y);
            }
        }
        VqsvFreeWorldRuntime.applySourcePlayerIdleMode(scene, scene.player.x, scene.player.y);
        scene.session.story.trace().add("PORTED source leaf platform detach scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] actor=" + scene.sourceLeafRideActor + " player=[" + scene.player.x + "," + scene.player.y + "]");
        scene.sourceLeafRideActor = -1;
        scene.sourceLeafRideDirection = -1;
        scene.sourceLeafRidePhase = 0;
        scene.sourceLeafRideTicks = 0;
    }

    private static boolean supportsSourcePlatformRide(int n, int n2) {
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(n, n2);
        if (roomDefinition == null) {
            return false;
        }
        for (int i = 0; i < roomDefinition.actorCount(); ++i) {
            WorldRoomCatalog.ActorDefinition actorDefinition = roomDefinition.actor(i);
            if (actorDefinition.sourceKind != 0 || actorDefinition.variant != 9 && actorDefinition.variant != 10) continue;
            return true;
        }
        return false;
    }

    private static int sourcePlatformTravelTerrain(Actor actor) {
        return actor != null && (actor.spriteIndex == 298 || actor.spriteIndex == 302) ? 1 : 2;
    }

    private static boolean sourcePlatformCanAdvance(Actor actor, int n) {
        return n == 2 || n == 1 && actor != null && (actor.spriteIndex == 298 || actor.spriteIndex == 302);
    }

    private static int sourcePlatformTerrainAhead(VqsvGameRuntime.Scene scene, Actor actor, int n, int n2, int n3, int n4) {
        short[] sArray = VqsvFreeWorldRuntime.maskOrFallback(actor == null ? null : actor.collisionMask());
        int n5 = n;
        int n6 = n2;
        switch (n3) {
            case 0: {
                n6 += n4;
                break;
            }
            case 1: {
                n5 += n4 + sArray[2] / 2;
                break;
            }
            case 2: {
                n6 -= sArray[3] + n4;
                break;
            }
            case 3: {
                n5 -= n4 + sArray[2] / 2;
                break;
            }
            default: {
                return -1;
            }
        }
        return scene.mapRenderer.terrainAtWorld(n5, n6);
    }

    static void resetSourceLeafActorsToCanonical(VqsvGameRuntime.Scene scene, int ... nArray) {
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        if (roomDefinition == null) {
            return;
        }
        for (int n : nArray) {
            if (n < 0 || n >= scene.actors.length || n >= roomDefinition.actorCount() || scene.actors[n] == null) continue;
            WorldRoomCatalog.ActorDefinition actorDefinition = roomDefinition.actor(n);
            Actor actor = scene.actors[n];
            if (actor.variant != 9 && actor.variant != 10) continue;
            actor.x = actorDefinition.x;
            actor.y = actorDefinition.y;
            actor.direction = actorDefinition.state;
            actor.visible = actorDefinition.visible;
            actor.applyMode(0);
            scene.session.world.forgetActorPosition(roomDefinition.sceneId, roomDefinition.roomIndex, n);
        }
        scene.sourceLeafRideActor = -1;
        scene.sourceLeafRideDirection = -1;
        scene.sourceLeafRidePhase = 0;
        scene.sourceLeafRideTicks = 0;
        VqsvFreeWorldRuntime.applySourcePlayerIdleMode(scene, scene.player.x, scene.player.y);
        scene.session.story.trace().add("PORTED source leaf platform canonical reset scene=[" + roomDefinition.sceneId + "," + roomDefinition.roomIndex + "] actors=" + Arrays.toString(nArray));
    }

    private static void positionSourcePlatformAtShore(VqsvGameRuntime.Scene scene, int n, int n2, String string) {
        Actor actor;
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (roomDefinition == null || actor == null || actor.variant != 9 && actor.variant != 10 || actor.variant == 9 && n2 != 1 && n2 != 3 || actor.variant == 10 && n2 != 0 && n2 != 2 || scene.mapRenderer == null) {
            return;
        }
        int[] nArray = VqsvFreeWorldRuntime.sourcePlatformEndpointFromCanonical(scene, n, n2);
        actor.x = nArray[0];
        actor.y = nArray[1];
        actor.direction = n2;
        actor.visible = roomDefinition.actor((int)n).visible;
        actor.applyMode(0);
        scene.session.world.rememberActorPosition(roomDefinition.sceneId, roomDefinition.roomIndex, n, actor.x, actor.y);
        scene.session.story.trace().add("PORTED source platform shore recovery scene=[" + roomDefinition.sceneId + "," + roomDefinition.roomIndex + "] actor=" + n + " direction=" + n2 + " position=[" + actor.x + "," + actor.y + "] reason=" + string);
    }

    private static int[] sourcePlatformEndpointFromCanonical(VqsvGameRuntime.Scene scene, int n, int n2) {
        int n3;
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        WorldRoomCatalog.ActorDefinition actorDefinition = roomDefinition.actor(n);
        Actor actor = scene.actors[n];
        int n4 = actorDefinition.x;
        int n5 = actorDefinition.y;
        for (int i = 0; i < 512 && VqsvFreeWorldRuntime.sourcePlatformCanAdvance(actor, n3 = VqsvFreeWorldRuntime.sourcePlatformTerrainAhead(scene, actor, n4, n5, n2, 4)); ++i) {
            n4 += VqsvFreeWorldRuntime.directionDx(n2, 4);
            n5 += VqsvFreeWorldRuntime.directionDy(n2, 4);
        }
        return new int[]{n4, n5};
    }

    private static void movePlayerUnchecked(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.player.x += VqsvFreeWorldRuntime.directionDx(n, n2);
        scene.player.y += VqsvFreeWorldRuntime.directionDy(n, n2);
        scene.player.direction = n;
        scene.session.world.playerX = scene.player.x;
        scene.session.world.playerY = scene.player.y;
    }

    private static int requestedDirection(VqsvGameRuntime.Scene scene) {
        if (scene.keyUp) {
            return 2;
        }
        if (scene.keyDown) {
            return 0;
        }
        if (scene.keyLeft) {
            return 3;
        }
        if (scene.keyRight) {
            return 1;
        }
        return -1;
    }

    private static int directionDx(int n, int n2) {
        return n == 1 ? n2 : (n == 3 ? -n2 : 0);
    }

    private static int directionDy(int n, int n2) {
        return n == 0 ? n2 : (n == 2 ? -n2 : 0);
    }

    private static BlcLaserPush tryPrepareBlcLaserPush(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        int n3 = VqsvFreeWorldRuntime.requestedDirection(scene);
        if (n != 10 || n2 < 1 || n2 > 4 || n3 < 0 || scene.mapRenderer == null) {
            return null;
        }
        int n4 = Math.max(1, scene.session.progression.ride.playerMoveSpeed);
        int n5 = scene.player.x + VqsvFreeWorldRuntime.directionDx(n3, n4);
        int n6 = scene.player.y + VqsvFreeWorldRuntime.directionDy(n3, n4);
        short[] sArray = VqsvFreeWorldRuntime.maskOrFallback(scene.player.collisionMask());
        for (int i = 0; i < scene.actors.length; ++i) {
            int n7;
            short[] sArray2;
            Actor actor = scene.actors[i];
            if (actor == null || !actor.visible || actor.sourceKind != 0 || actor.variant != 8 || !VqsvFreeWorldRuntime.sourceMaskOverlap(n5, n6, sArray, actor.x, actor.y, sArray2 = VqsvFreeWorldRuntime.maskOrFallback(actor.collisionMask()))) continue;
            int n8 = actor.x + VqsvFreeWorldRuntime.directionDx(n3, n4);
            if (!VqsvFreeWorldRuntime.blcLaserDestinationAllowed(scene, i, n8, n7 = actor.y + VqsvFreeWorldRuntime.directionDy(n3, n4), sArray2)) {
                return null;
            }
            BlcLaserPush blcLaserPush = new BlcLaserPush(i, actor, actor.x, actor.y);
            actor.x = n8;
            actor.y = n7;
            return blcLaserPush;
        }
        return null;
    }

    private static boolean blcLaserDestinationAllowed(VqsvGameRuntime.Scene scene, int n, int n2, int n3, short[] sArray) {
        int n4 = n2 + sArray[0];
        int n5 = n3 + sArray[1];
        int n6 = n4 + sArray[2] - 1;
        int n7 = n5 + sArray[3] - 1;
        if (n4 < 0 || n5 < 0 || n6 >= scene.mapRenderer.mapWidthPixels() || n7 >= scene.mapRenderer.mapHeightPixels()) {
            return false;
        }
        if (scene.mapRenderer.terrainAtWorld(n4, n5) == 1 || scene.mapRenderer.terrainAtWorld(n6, n5) == 1 || scene.mapRenderer.terrainAtWorld(n4, n7) == 1 || scene.mapRenderer.terrainAtWorld(n6, n7) == 1) {
            return false;
        }
        for (int i = 0; i < scene.actors.length; ++i) {
            Actor actor = scene.actors[i];
            if (i == n || actor == null || !actor.visible || actor.sourceKind != 0 || actor.variant != 8 && actor.variant != 11 || !VqsvFreeWorldRuntime.sourceMaskOverlap(n2, n3, sArray, actor.x, actor.y, VqsvFreeWorldRuntime.maskOrFallback(actor.collisionMask()))) continue;
            return false;
        }
        return true;
    }

    private static void rememberBlcLaserPosition(VqsvGameRuntime.Scene scene, int n, Actor actor) {
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        WorldRoomCatalog.ActorDefinition actorDefinition = roomDefinition.actor(n);
        if (actorDefinition.x == actor.x && actorDefinition.y == actor.y) {
            scene.session.world.forgetActorPosition(roomDefinition.sceneId, roomDefinition.roomIndex, n);
            return;
        }
        scene.session.world.rememberActorPosition(roomDefinition.sceneId, roomDefinition.roomIndex, n, actor.x, actor.y);
    }

    private static short[] maskOrFallback(short[] sArray) {
        return sArray != null && sArray.length >= 4 ? sArray : BLC_PUZZLE_FALLBACK_MASK;
    }

    private static boolean sourceMaskOverlap(int n, int n2, short[] sArray, int n3, int n4, short[] sArray2) {
        return n + sArray[0] + sArray[2] >= n3 + sArray2[0] && n + sArray[0] <= n3 + sArray2[0] + sArray2[2] && n2 + sArray[1] <= n4 + sArray2[1] + sArray2[3] && n2 + sArray[1] + sArray[3] >= n4 + sArray2[1];
    }

    private static WorldEngine.ActorLookup actorLookup(final VqsvGameRuntime.Scene scene) {
        return new WorldEngine.ActorLookup(){

            @Override
            public short[] playerCollisionMask() {
                return scene.player.collisionMask();
            }

            @Override
            public int actorCount() {
                return scene.actors.length;
            }

            @Override
            public WorldEngine.ActorSnapshot actorAt(int n) {
                if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
                    return WorldEngine.ActorSnapshot.missing();
                }
                Actor actor = scene.actors[n];
                int n2 = actor.variant;
                short[] sArray = actor.collisionMask();
                if (VqsvSourceLaserRuntime.isLaser(actor)) {
                    n2 = 0;
                    sArray = VqsvSourceLaserRuntime.expandedCollisionMask(scene, actor);
                }
                if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex >= 1 && scene.session.world.currentRoomIndex <= 4 && actor.sourceKind == 0 && (n2 == 8 || n2 == 11)) {
                    n2 = 0;
                }
                if (n2 == 1 && NiemThoC3Runtime.completedTrainerIsPassable(scene, n)) {
                    n2 = 2;
                }
                if (n2 == 1 && HacThachC2Runtime.completedTrainerIsPassable(scene, n)) {
                    n2 = 2;
                }
                if (n2 == 1 && HacThachC3Runtime.completedTrainerIsPassable(scene, n)) {
                    n2 = 2;
                }
                if (n2 == 1 && PhoenixC3Runtime.completedActorIsPassable(scene, n)) {
                    n2 = 2;
                }
                if (n2 == 1 && BlcC3Runtime.completedTrainerIsPassable(scene, n)) {
                    n2 = 2;
                }
                if (n2 == 1 && BlcC2Runtime.completedAilieTableauIsPassable(scene, n)) {
                    n2 = 2;
                }
                if (n2 == 1 && BlcC4Runtime.completedTrainerIsPassable(scene, n)) {
                    n2 = 2;
                }
                if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 12 && n == 29 && actor.spriteIndex == 133 && actor.sourceKind == 0 && n2 == 1 && sArray == null) {
                    n2 = 2;
                }
                if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 7 && (n == 0 || n == 1) && actor.sourceKind == 0 && n2 == 6) {
                    n2 = 0;
                }
                if (actor.sourceKind == 0 && n2 == 6 && VqsvSourceWorldObstacleRuntime.blocksMovement(scene, n)) {
                    n2 = 0;
                }
                if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 6 && (n == 38 || n == 39 || n == 40 || n == 44 || n == 45 || n == 46) && actor.spriteIndex == 140 && actor.sourceKind == 0 && n2 == 1 && actor.collisionMask() == null) {
                    n2 = 2;
                }
                if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 7 && n == 42 && actor.spriteIndex == 320 && actor.sourceKind == 0 && n2 == 0) {
                    n2 = 2;
                }
                if (VqsvFreeWorldRuntime.sourceMineDecorIsMovementPassable(scene, actor)) {
                    n2 = 2;
                }
                return new WorldEngine.ActorSnapshot(true, actor.visible && !actor.sourceObstacleCleared, actor.sourceKind, n2, actor.x, actor.y, sArray);
            }
        };
    }

    private static boolean sourceMineDecorIsMovementPassable(VqsvGameRuntime.Scene scene, Actor actor) {
        if (actor.sourceKind != 0 || actor.sourceMarkerAnimation != 0) {
            return false;
        }
        boolean bl = scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex >= 2 && scene.session.world.currentRoomIndex <= 4 && (actor.spriteIndex == 238 || actor.spriteIndex == 278);
        boolean bl2 = scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 0 && actor.spriteIndex == 278 && actor.collisionMask() == null;
        return bl || bl2;
    }

    private static void tickSourceWorldTimers(VqsvGameRuntime.Scene scene, boolean bl) {
        if (bl) {
            VqsvFreeWorldEncounterProducer.afterSuccessfulMovement(scene);
        } else {
            VqsvFreeWorldEncounterProducer.afterSuccessfulMovementWithoutEncounter(scene);
        }
    }

    static boolean playerIntersectsSourceRect(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        if (VqsvFreeWorldEncounterProducer.battleActive(scene)) {
            return false;
        }
        return n + n3 >= scene.player.x - 8 && n <= scene.player.x - 8 + 16 && n2 <= scene.player.y - 8 + 16 && n2 + n4 >= scene.player.y - 8;
    }

    static boolean playerSourcePointInRect(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        if (VqsvFreeWorldEncounterProducer.battleActive(scene)) {
            return false;
        }
        return scene.player.x >= n && scene.player.x <= n + n3 && scene.player.y >= n2 && scene.player.y <= n2 + n4;
    }

    static boolean playerIntersectsActorSourceMask(VqsvGameRuntime.Scene scene, int n, boolean bl) {
        WorldInteractionEngine.ActorQueryResult actorQueryResult = INTERACTION_ENGINE.evaluate(new WorldInteractionEngine.ActorQueryInput(VqsvFreeWorldEncounterProducer.battleActive(scene), WorldInteractionEngine.ActorQueryType.INTERSECTION, n, scene.player.x, scene.player.y, scene.player.direction), () -> VqsvFreeWorldRuntime.actorSnapshot(scene, n, bl));
        return actorQueryResult.matches();
    }

    static boolean playerIntersectsSourceTransitionMask(VqsvGameRuntime.Scene scene, int n) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return false;
        }
        Actor actor = scene.actors[n];
        if (actor.visible || actor.sourceKind != 1) {
            return VqsvFreeWorldRuntime.playerIntersectsActorSourceMask(scene, n, true);
        }
        WorldInteractionEngine.ActorQueryResult actorQueryResult = INTERACTION_ENGINE.evaluate(new WorldInteractionEngine.ActorQueryInput(VqsvFreeWorldEncounterProducer.battleActive(scene), WorldInteractionEngine.ActorQueryType.INTERSECTION, n, scene.player.x, scene.player.y, scene.player.direction), () -> new WorldInteractionEngine.ActorSnapshot(true, true, actor.x, actor.y, scene.player.collisionMask(), actor.hitMask()));
        return actorQueryResult.matches();
    }

    static boolean playerInteractsActorSourceMask(VqsvGameRuntime.Scene scene, int n) {
        WorldInteractionEngine.ActorQueryResult actorQueryResult = INTERACTION_ENGINE.evaluate(new WorldInteractionEngine.ActorQueryInput(VqsvFreeWorldEncounterProducer.battleActive(scene), WorldInteractionEngine.ActorQueryType.INTERACTION, n, scene.player.x, scene.player.y, scene.player.direction), () -> VqsvFreeWorldRuntime.actorSnapshot(scene, n, false));
        return actorQueryResult.matches();
    }

    static boolean worldPointerHitsActor(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        WorldActorPointerEngine.PointerHitResult pointerHitResult = POINTER_ENGINE.evaluate(new WorldActorPointerEngine.PointerHitInput(n, n2, n3), () -> VqsvFreeWorldRuntime.worldPointerActorSnapshot(scene, n));
        return pointerHitResult.hit;
    }

    static boolean playerInteractsSourceChestMask(VqsvGameRuntime.Scene scene, int n) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null || scene.actors[n].sourceKind != 3) {
            return false;
        }
        Actor actor = scene.actors[n];
        WorldInteractionEngine.ActorQueryResult actorQueryResult = INTERACTION_ENGINE.evaluate(new WorldInteractionEngine.ActorQueryInput(VqsvFreeWorldEncounterProducer.battleActive(scene), WorldInteractionEngine.ActorQueryType.INTERACTION, n, scene.player.x, scene.player.y, scene.player.direction), () -> new WorldInteractionEngine.ActorSnapshot(true, true, actor.x, actor.y, scene.player.collisionMask(), actor.collisionMask()));
        return actorQueryResult.matches();
    }

    static WorldTalkPromptEngine.TalkPromptRenderState talkPromptRenderState(VqsvGameRuntime.Scene scene) {
        return TALK_PROMPT_ENGINE.evaluate(new WorldTalkPromptEngine.TalkPromptInput(scene.session.world.useMap, VqsvFreeWorldEncounterProducer.battleActive(scene), VqsvFreeWorldRuntime.talkPromptBlockedByUi(scene), scene.player.x, scene.player.y, scene.player.direction, scene.player.collisionMask()), VqsvFreeWorldRuntime.talkPromptActorLookup(scene));
    }

    private static boolean talkPromptBlockedByUi(VqsvGameRuntime.Scene scene) {
        return scene.text != null || scene.choice != null || scene.savePromptVisible || scene.session.runtime.battleOverlayTicks > 0 || ((VqsvPanelRuntime)scene.session.runtime.ui).visible || scene.worldPetstateVisible || scene.sourcePetSettingVisible || scene.sourceSkillVisible || scene.sourceItemChoiceVisible || scene.sourceEquipmentChoiceVisible || scene.sourceReleaseConfirmVisible || scene.sourceEvolveVisible || scene.sourceTreeCutActive;
    }

    private static WorldTalkPromptEngine.ActorCandidateLookup talkPromptActorLookup(final VqsvGameRuntime.Scene scene) {
        return new WorldTalkPromptEngine.ActorCandidateLookup(){

            @Override
            public int actorCount() {
                return scene.actors.length;
            }

            @Override
            public WorldTalkPromptEngine.ActorCandidate actorAt(int n) {
                if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
                    return WorldTalkPromptEngine.ActorCandidate.missing(n);
                }
                Actor actor = scene.actors[n];
                return new WorldTalkPromptEngine.ActorCandidate(true, actor.visible, n, actor.spriteIndex, actor.sourceKind, actor.variant, actor.x, actor.y, actor.collisionMask());
            }
        };
    }

    private static WorldInteractionEngine.ActorSnapshot actorSnapshot(VqsvGameRuntime.Scene scene, int n, boolean bl) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return WorldInteractionEngine.ActorSnapshot.missing();
        }
        Actor actor = scene.actors[n];
        if (!actor.visible) {
            return new WorldInteractionEngine.ActorSnapshot(true, false, actor.x, actor.y, null, null);
        }
        return new WorldInteractionEngine.ActorSnapshot(true, true, actor.x, actor.y, scene.player.collisionMask(), bl ? actor.hitMask() : actor.collisionMask());
    }

    private static WorldActorPointerEngine.ActorSnapshot worldPointerActorSnapshot(VqsvGameRuntime.Scene scene, int n) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return WorldActorPointerEngine.ActorSnapshot.missing();
        }
        Actor actor = scene.actors[n];
        return new WorldActorPointerEngine.ActorSnapshot(true, actor.visible, actor.x, actor.y, actor.direction == 3, actor.hitMask());
    }

    static void stopPlayerForSourceEvent(VqsvGameRuntime.Scene scene) {
        if (scene.sourceLeafRideActor >= 0) {
            int n = scene.sourceLeafRideActor;
            Actor actor = n < scene.actors.length ? scene.actors[n] : null;
            VqsvFreeWorldRuntime.finishSourceLeafRide(scene, actor);
            scene.session.story.trace().add("PORTED source leaf platform normalized before blocking event actor=" + n);
        }
        VqsvFreeWorldRuntime.applySourcePlayerIdleMode(scene, scene.player.x, scene.player.y);
        scene.setCameraCenter(scene.player.x, scene.player.y);
    }

    private static final class BlcLaserPush {
        final int actorId;
        final Actor actor;
        final int oldX;
        final int oldY;

        private BlcLaserPush(int n, Actor actor, int n2, int n3) {
            this.actorId = n;
            this.actor = actor;
            this.oldX = n2;
            this.oldY = n3;
        }

        private void rollback() {
            this.actor.x = this.oldX;
            this.actor.y = this.oldY;
        }
    }
}

