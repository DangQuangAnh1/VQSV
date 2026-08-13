/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.core.GameConfig;
import vqsv.game.Actor;
import vqsv.game.BichThuyHubRuntime;
import vqsv.game.NguyenMocC2Runtime;
import vqsv.game.NguyenMocC3Runtime;
import vqsv.game.NguyenMocC4DockRuntime;
import vqsv.game.NguyenMocC4RaceRuntime;
import vqsv.game.NguyenMocC4WestRuntime;
import vqsv.game.NguyenMocRoom1Runtime;
import vqsv.game.NguyenMocRoom3Runtime;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvRideRuntime;
import vqsv.game.VqsvSourceWorldObstacleRuntime;
import vqsv.game.XhtC1Runtime;
import vqsv.game.XhtC2Runtime;
import vqsv.game.XhtC3Runtime;
import vqsv.render.GameMap;
import vqsv.render.MapModInfo;
import vqsv.render.MapRenderer;
import vqsv.render.TileSet;
import vqsv.resource.AssetPaths;
import vqsv.session.GameSession;
import vqsv.world.VqsvSourceRoomNames;
import vqsv.world.WorldRoomCatalog;

final class VqsvSceneLoaders {
    private VqsvSceneLoaders() {
    }

    private static MapRenderer loadMapRenderer(int n) {
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            GameMap gameMap = GameMap.load(assetPaths, n);
            MapModInfo mapModInfo = MapModInfo.load(assetPaths);
            return new MapRenderer(gameMap, TileSet.load(assetPaths, mapModInfo, gameMap.modId()));
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }

    static void loadScene7Room2(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCinematicRoom(scene, WorldRoomCatalog.scene7Room2Intro(), true, false, n, n2);
    }

    static void loadRoom1(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCinematicRoom(scene, WorldRoomCatalog.introRoom1(), false, false, n, n2);
    }

    static void loadScene5Room3(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCinematicRoom(scene, WorldRoomCatalog.scene5Room3Intro(), true, true, n, n2);
    }

    private static void loadCinematicRoom(VqsvGameRuntime.Scene scene, WorldRoomCatalog.RoomDefinition roomDefinition, boolean bl, boolean bl2, int n, int n2) {
        scene.session.world.useMap = true;
        scene.sourceLeafRideActor = -1;
        scene.sourceLeafRideDirection = -1;
        scene.sourceLeafRidePhase = 0;
        scene.sourceLeafRideTicks = 0;
        scene.mapRenderer = VqsvSceneLoaders.loadMapRenderer(roomDefinition.mapId);
        scene.session.world.followActorId = -1;
        if (bl2) {
            scene.tempSprites.clear();
        }
        if (bl) {
            VqsvSceneLoaders.clearActors(scene);
        } else {
            VqsvSceneLoaders.hideActors(scene);
        }
        VqsvSceneLoaders.applyActors(scene, roomDefinition);
        scene.setCameraCenter(n, n2);
    }

    private static void clearActors(VqsvGameRuntime.Scene scene) {
        for (int i = 0; i < scene.actors.length; ++i) {
            scene.actors[i] = null;
        }
    }

    private static void hideActors(VqsvGameRuntime.Scene scene) {
        for (Actor actor : scene.actors) {
            if (actor == null) continue;
            actor.visible = false;
        }
    }

    private static void applyActors(VqsvGameRuntime.Scene scene, WorldRoomCatalog.RoomDefinition roomDefinition) {
        for (int i = 0; i < roomDefinition.actorCount(); ++i) {
            WorldRoomCatalog.ActorDefinition actorDefinition = roomDefinition.actor(i);
            Actor actor = new Actor(actorDefinition.id, actorDefinition.spriteIndex, actorDefinition.state, actorDefinition.x, actorDefinition.y, actorDefinition.variant, actorDefinition.sourceKind == 1 ? (actorDefinition.spriteIndex == 320 ? 2 : 1) : actorDefinition.layer);
            actor.visible = actorDefinition.visible;
            actor.sourceKind = actorDefinition.sourceKind;
            if (actorDefinition.sourceKind == 1) {
                actor.setState(actorDefinition.state);
                actor.setSourceRenderOrientation(0);
            } else if (actorDefinition.sourceKind == 3 && scene.session.world.openedChests.contains(roomDefinition.sceneId + ":" + roomDefinition.roomIndex + ":" + actorDefinition.id)) {
                actor.applyMode(1);
            }
            actor.setSourceMarkerAnimation(actorDefinition.markerAnimation);
            scene.actors[actorDefinition.id] = actor;
        }
    }

    static void loadScene1Room3Entry(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 3), false, n, n2);
    }

    static void loadScene1Room3FreeWorld(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 3), true, n, n2);
        scene.session.story.trace().add("PORTED source scene1 room3 free-world loader map8 actors=63 entryActor24 target=[1,2,3]");
    }

    static void loadScene1Room4(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 4), true, n, n2);
        scene.session.story.trace().add("PORTED source scene1 room4 free-world loader map7 actors=54 entryActor17 target=[1,3,25] nextActor33=[1,5,21] eventGroup0=Chalcone chestActor30");
    }

    static void loadScene1Room5(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 5), true, n, n2);
        scene.session.story.trace().add("PORTED source scene1 room5 free-world loader map9 actors=30 entryActor21 target=[1,4,33] nextActor20=[1,6,0] dockActor2=[11,7,7]");
    }

    static void loadScene1Room6(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 6), true, n, n2);
        scene.session.story.trace().add("PORTED source scene1 room6 free-world loader map1 actors=28 returnActor0=[1,5,20] frontierActor22=[2,0,0] chestActor23 trainerActors=[25,27]");
    }

    static void loadScene1Room0(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 0), true, n, n2);
    }

    static void loadScene1Room1(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 1), true, n, n2);
    }

    static void loadScene1Room2(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(1, 2), true, n, n2);
    }

    static void loadScene2Room1(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadWorldRoom(scene, 2, 1, n, n2);
    }

    static void loadWorldRoom(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        VqsvSceneLoaders.loadWorldRoom(scene, n, n2, n3, n4, true);
    }

    static void loadWorldRoomWithoutMapLoading(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        VqsvSceneLoaders.loadWorldRoom(scene, n, n2, n3, n4, false);
    }

    private static void loadWorldRoom(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, boolean bl) {
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(n, n2);
        if (roomDefinition == null) {
            throw new IllegalArgumentException("Unsupported world room [" + n + "," + n2 + "]");
        }
        boolean bl2 = n == 9 && n2 == 0 && (!scene.session.world.useMap || scene.session.world.currentSceneId != n || scene.session.world.currentRoomIndex != n2);
        VqsvSceneLoaders.loadCanonicalRoom(scene, roomDefinition, true, n3, n4, bl);
        NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
        VqsvSceneLoaders.reconcileBichThuyPersistentActors(scene, n, n2);
        if (bl2) {
            BichThuyHubRuntime.resetGymLotusForRoomEntry(scene);
        }
        XhtC1Runtime.reconcilePersistentActors(scene);
        XhtC2Runtime.reconcilePersistentActors(scene);
        XhtC3Runtime.reconcilePersistentActors(scene);
        NguyenMocRoom1Runtime.reconcilePersistentActors(scene);
        NguyenMocRoom3Runtime.reconcilePersistentActors(scene);
        NguyenMocC2Runtime.reconcilePersistentActors(scene);
        NguyenMocC3Runtime.reconcilePersistentActors(scene);
        NguyenMocC4WestRuntime.reconcilePersistentActors(scene);
        NguyenMocC4DockRuntime.reconcilePersistentActors(scene);
        NguyenMocC4RaceRuntime.reconcileRoomEntry(scene);
        VqsvSourceWorldObstacleRuntime.reconcile(scene);
        NguyenMocRoutePresentationPolicy.enterWorld(scene, "room-load");
        scene.session.story.trace().add("PORTED source WS-2/WS-3 world loader scene=" + n + " room=" + n2 + " map=" + roomDefinition.mapId + " actors=" + roomDefinition.actorCount());
    }

    private static void reconcileBichThuyPersistentActors(VqsvGameRuntime.Scene scene, int n, int n2) {
        Object object;
        int n3;
        boolean bl;
        if (n == 2 && n2 == 2 && scene.session.story.eventState.sourceEventStateComplete(2, 2, 0)) {
            scene.actors[12].visible = false;
            scene.actors[14].visible = false;
        }
        if (n == 2 && n2 == 1) {
            Object object2;
            Object object3;
            Object object4;
            VqsvSceneLoaders.reconcileBichThuyGymGuards(scene);
            bl = scene.session.story.eventState.sourceEventStateInactive(2, 1, 0);
            n3 = scene.session.story.eventState.sourceEventStateInactive(2, 1, 10);
            object = new int[]{30, 31, 48};
            int[] nArray = new int[]{0, 1, 1};
            for (int i = 0; i < ((Object)object).length; ++i) {
                object4 = scene.actors[object[i]];
                boolean bl2 = ((Actor)object4).visible = bl && n3 == 0;
                if (!((Actor)object4).visible) continue;
                ((Actor)object4).direction = nArray[i];
                ((Actor)object4).applyMode(0);
            }
            int[] nArray2 = new int[]{52, 65, 66};
            object4 = new int[]{0, 0, 2};
            for (int i = 0; i < nArray2.length; ++i) {
                object3 = scene.actors[nArray2[i]];
                boolean bl3 = ((Actor)object3).visible = n3 == 0;
                if (!((Actor)object3).visible) continue;
                ((Actor)object3).direction = (int)object4[i];
                ((Actor)object3).applyMode(0);
            }
            int[] nArray3 = new int[]{79, 80, 81, 82, 75, 83};
            object3 = new int[]{0, 0, 0, 0, 0, 1};
            for (int i = 0; i < nArray3.length; ++i) {
                object2 = scene.actors[nArray3[i]];
                ((Actor)object2).visible = n3;
                if (!((Actor)object2).visible) continue;
                ((Actor)object2).direction = (int)object3[i];
                ((Actor)object2).applyMode(0);
            }
            int[] nArray4 = new int[]{69, 70, 32, 35, 36, 37, 38, 39, 42, 41, 43};
            object2 = new int[]{1, 3, 0, 0, 1, 1, 1, 1, 2, 2, 2};
            boolean bl4 = scene.session.story.eventState.sourceEventStateInactive(2, 1, 5);
            boolean bl5 = scene.session.story.eventState.sourceEventStateInactive(2, 1, 9);
            for (int i = 0; i < nArray4.length; ++i) {
                Actor actor = scene.actors[nArray4[i]];
                boolean bl6 = actor.visible = bl4 && !bl5;
                if (!actor.visible) continue;
                actor.direction = (int)object2[i];
                actor.applyMode(0);
            }
            if (bl5) {
                int[] nArray5 = new int[]{72, 74};
                for (Object object5 : (Actor)nArray5) {
                    scene.actors[object5].visible = true;
                    scene.actors[object5].direction = 2;
                    scene.actors[object5].applyMode(0);
                }
            }
        }
        if (n == 11 && n2 == 9 && scene.session.story.eventState.sourceEventStateComplete(11, 9, 1)) {
            scene.actors[9].visible = true;
            scene.actors[9].direction = 2;
            scene.actors[9].applyMode(0);
        }
        if (n == 11 && n2 == 11 && scene.session.story.eventState.sourceEventStateComplete(11, 11, 1)) {
            scene.actors[10].visible = true;
            scene.actors[10].direction = 0;
            scene.actors[10].applyMode(0);
        }
        if (n == 2 && n2 == 5 && scene.session.story.eventState.sourceEventStateComplete(2, 5, 0)) {
            scene.actors[12].visible = false;
            scene.actors[13].visible = false;
        }
        if (n == 9 && n2 == 0) {
            bl = scene.session.story.eventState.sourceEventStateComplete(9, 0, 0);
            for (n3 = 1; n3 <= 3; ++n3) {
                object = scene.actors[26 + n3];
                boolean bl7 = ((Actor)object).visible = bl && !scene.session.story.eventState.sourceEventStateComplete(9, 0, n3);
                if (!((Actor)object).visible) continue;
                ((Actor)object).direction = 0;
                ((Actor)object).applyMode(0);
            }
        }
        if (n == 11 && n2 == 14) {
            scene.actors[7].visible = false;
            if (scene.session.story.eventState.sourceEventStateComplete(11, 14, 0)) {
                scene.actors[8].visible = false;
            }
        }
    }

    static void reconcileBichThuyPersistentActorsAfterSaveRestore(VqsvGameRuntime.Scene scene) {
        VqsvSceneLoaders.reconcileBichThuyPersistentActors(scene, scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
    }

    private static void reconcileBichThuyGymGuards(VqsvGameRuntime.Scene scene) {
        Actor actor = scene.actors[49];
        Actor actor2 = scene.actors[68];
        if (actor == null || actor2 == null) {
            return;
        }
        boolean bl = scene.session.story.eventState.sourceEventStateInactive(2, 1, 0);
        boolean bl2 = scene.session.story.eventState.sourceEventStateInactive(2, 1, 5);
        boolean bl3 = scene.session.story.eventState.sourceEventStateInactive(2, 1, 10);
        if (!bl || bl3) {
            actor.visible = false;
            actor2.visible = false;
            return;
        }
        WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(2, 1);
        WorldRoomCatalog.ActorDefinition actorDefinition = roomDefinition.actor(49);
        WorldRoomCatalog.ActorDefinition actorDefinition2 = roomDefinition.actor(68);
        actor.visible = true;
        actor2.visible = true;
        if (bl2) {
            actor.x = actorDefinition.x;
            actor.y = actorDefinition.y + 8;
            actor2.x = actorDefinition2.x + 64;
            actor2.y = actorDefinition2.y + 56;
            actor.direction = 1;
            actor2.direction = 1;
        } else {
            actor.x = actorDefinition.x;
            actor.y = actorDefinition.y;
            actor2.x = actorDefinition2.x;
            actor2.y = actorDefinition2.y;
            actor.direction = actorDefinition.state;
            actor2.direction = actorDefinition2.state;
        }
        actor.applyMode(0);
        actor2.applyMode(0);
        scene.session.story.trace().add("PORTED source Bich Thuy gym guard tableau phase=" + (bl2 ? "post-distraction" : "guarding") + " actor49=[" + actor.x + "," + actor.y + "] actor68=[" + actor2.x + "," + actor2.y + "]");
    }

    static void loadScene11Room4(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(11, 4), true, n, n2);
        scene.session.story.trace().add("PORTED source scene11 room4 interior loader map4 actors=12 exitActor0 target=[1,0,5]");
    }

    static void loadScene11Room5(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(11, 5), true, n, n2);
        scene.session.story.trace().add("PORTED source scene11 room5 interior loader map21 actors=10 exitActor0 target=[1,0,3]");
    }

    static void loadScene11Room6(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(11, 6), true, n, n2);
        scene.session.story.trace().add("PORTED source scene11 room6 shop interior loader map74 actors=13 exitActor0 target=[1,0,4]");
    }

    static void loadScene11Room7(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, WorldRoomCatalog.room(11, 7), true, n, n2);
        scene.session.story.trace().add("PORTED source scene11 room7 dock interior loader map77 actors=9 exitActor7 target=[1,5,2] entryActor0=[1,4,50]");
    }

    private static void loadCanonicalRoom(VqsvGameRuntime.Scene scene, WorldRoomCatalog.RoomDefinition roomDefinition, boolean bl, int n, int n2) {
        VqsvSceneLoaders.loadCanonicalRoom(scene, roomDefinition, bl, n, n2, true);
    }

    private static void loadCanonicalRoom(VqsvGameRuntime.Scene scene, WorldRoomCatalog.RoomDefinition roomDefinition, boolean bl, int n, int n2, boolean bl2) {
        if (roomDefinition == null) {
            throw new IllegalArgumentException("Missing canonical room definition");
        }
        int n3 = scene.session.world.currentSceneId;
        int n4 = scene.session.world.currentRoomIndex;
        boolean bl3 = !scene.session.world.useMap || n3 != roomDefinition.sceneId || n4 != roomDefinition.roomIndex;
        NguyenMocC4RaceRuntime.onRoomReplacement(scene, roomDefinition.sceneId, roomDefinition.roomIndex);
        scene.sourceLeafRideActor = -1;
        scene.sourceLeafRideDirection = -1;
        scene.sourceLeafRidePhase = 0;
        scene.sourceLeafRideTicks = 0;
        scene.session.world.currentSceneId = roomDefinition.sceneId;
        scene.session.world.currentRoomIndex = roomDefinition.roomIndex;
        scene.session.world.useMap = true;
        scene.mapRenderer = VqsvSceneLoaders.loadMapRenderer(roomDefinition.mapId);
        scene.session.world.followActorId = -1;
        scene.tempSprites.clear();
        scene.worldUi.visible = bl;
        if (bl) {
            scene.worldUi.showRoomTitle(VqsvSourceRoomNames.roomName(roomDefinition.sceneId, roomDefinition.roomIndex));
        } else {
            scene.worldUi.clearRoomTitle();
        }
        VqsvSceneLoaders.clearActors(scene);
        VqsvSceneLoaders.applyActors(scene, roomDefinition);
        VqsvSceneLoaders.applyPersistentMovingActorPositions(scene, roomDefinition);
        VqsvRideRuntime.applyRoomPolicy(scene, "room-load");
        scene.setCameraCenter(n, n2);
        if (bl3 && bl2) {
            scene.beginSourceMapLoading(n3, n4, roomDefinition.sceneId, roomDefinition.roomIndex);
        }
    }

    private static void applyPersistentMovingActorPositions(VqsvGameRuntime.Scene scene, WorldRoomCatalog.RoomDefinition roomDefinition) {
        for (int i = 0; i < scene.actors.length; ++i) {
            GameSession.WorldActorPosition worldActorPosition;
            Actor actor = scene.actors[i];
            if (actor == null || actor.variant != 8 && actor.variant != 9 && actor.variant != 10 || (worldActorPosition = scene.session.world.actorPosition(roomDefinition.sceneId, roomDefinition.roomIndex, i)) == null) continue;
            actor.x = worldActorPosition.x;
            actor.y = worldActorPosition.y;
            scene.session.story.trace().add("PORTED source moving actor room-state restore scene=[" + roomDefinition.sceneId + "," + roomDefinition.roomIndex + "] actor=" + i + " position=[" + actor.x + "," + actor.y + "]");
        }
    }
}

