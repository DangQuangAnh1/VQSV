/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import vqsv.game.Actor;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.world.WorldEngine;

final class VqsvSourceWorldObstacleRuntime {
    private static final int ROCK_BEHAVIOR = 6;
    private static final int TREE_BEHAVIOR = 7;
    private static final int TREE_CLOSED_MODE = 0;
    private static final int TREE_CLEARING_MODE = 1;
    private static final int TREE_CLEARED_MODE = 2;
    private static final WorldEngine WORLD_ENGINE = new WorldEngine();

    private VqsvSourceWorldObstacleRuntime() {
    }

    static boolean tick(VqsvGameRuntime.Scene scene) {
        if (!VqsvSourceWorldObstacleRuntime.ownsTrees(scene) || !scene.session.world.useMap || scene.mapRenderer == null) {
            VqsvSourceWorldObstacleRuntime.clearPrompt(scene);
            return false;
        }
        if (scene.sourceTreeCutActive) {
            VqsvSourceWorldObstacleRuntime.tickCut(scene);
            return true;
        }
        int[] nArray = VqsvSourceWorldObstacleRuntime.obstacleCandidates(scene);
        VqsvSourceWorldObstacleRuntime.setPrompt(scene, nArray);
        if (nArray.length == 0) {
            return false;
        }
        for (int n : nArray) {
            if (!scene.sourceObstacleActivationRequested(n)) continue;
            scene.consumeActorActivation();
            VqsvSourceWorldObstacleRuntime.startCut(scene, nArray);
            return true;
        }
        return false;
    }

    static void reconcile(VqsvGameRuntime.Scene scene) {
        VqsvSourceWorldObstacleRuntime.clearPrompt(scene);
        scene.sourceTreeCutActive = false;
        scene.sourceTreeCutActors = new int[0];
        for (int i = 0; i < scene.actors.length; ++i) {
            boolean bl;
            Actor actor = scene.actors[i];
            if (!VqsvSourceWorldObstacleRuntime.isOwnedObstacle(scene, actor)) continue;
            actor.sourceObstacleCleared = bl = scene.session.world.openedChests.contains(VqsvSourceWorldObstacleRuntime.obstacleKey(scene, i, actor.variant));
            actor.applyMode(bl ? 2 : 0);
        }
    }

    static boolean cleared(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
        return VqsvSourceWorldObstacleRuntime.isOwnedObstacle(scene, actor) && actor.sourceObstacleCleared;
    }

    static boolean promptVisible(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
        return actor != null && actor.sourceObstacleMarker != null;
    }

    static boolean blocksMovement(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
        return VqsvSourceWorldObstacleRuntime.isOwnedObstacle(scene, actor) && !actor.sourceObstacleCleared;
    }

    static boolean repairLegacyStrandedSave(VqsvGameRuntime.Scene scene) {
        if (scene.session.progression.badges.canClearTrees() || scene.session.world.currentSceneId != 3 || scene.session.world.currentRoomIndex != 1 && scene.session.world.currentRoomIndex != 3) {
            return false;
        }
        int n = scene.session.world.currentRoomIndex == 1 ? 49 : 0;
        Actor actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
        if (actor == null || VqsvSourceWorldObstacleRuntime.reachableFromCurrentPosition(scene, actor)) {
            return false;
        }
        int n2 = scene.player.x;
        int n3 = scene.player.y;
        VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, n, 16);
        scene.session.story.trace().add("PORTED compatibility repaired pre-R1 tree pass-through save scene=3 room=" + scene.session.world.currentRoomIndex + " player=[" + n2 + "," + n3 + "] -> entryActor=" + n + " position=[" + scene.player.x + "," + scene.player.y + "]");
        return true;
    }

    private static void startCut(VqsvGameRuntime.Scene scene, int[] nArray) {
        VqsvSourceWorldObstacleRuntime.clearPrompt(scene);
        scene.sourceTreeCutActors = (int[])nArray.clone();
        scene.sourceTreeCutActive = true;
        scene.stopPlayerForSourceEvent();
        scene.player.applyMode(7);
        for (int n : nArray) {
            Actor actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
            if (!VqsvSourceWorldObstacleRuntime.isOwnedObstacle(scene, actor) || actor.sourceObstacleCleared) continue;
            actor.applyMode(1);
        }
        scene.session.story.trace().add("PORTED source game.j behavior6/7 obstacle clear start scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex + " actors=" + Arrays.toString(nArray));
    }

    private static void tickCut(VqsvGameRuntime.Scene scene) {
        Actor actor;
        boolean bl = scene.sourceTreeCutActors.length > 0;
        for (int n : scene.sourceTreeCutActors) {
            actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
            if (!VqsvSourceWorldObstacleRuntime.isOwnedObstacle(scene, actor) || actor.sourceObstacleCleared || actor.cycleComplete) continue;
            bl = false;
        }
        if (!bl) {
            return;
        }
        for (int n : scene.sourceTreeCutActors) {
            actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
            if (!VqsvSourceWorldObstacleRuntime.isOwnedObstacle(scene, actor)) continue;
            actor.consumeCycleComplete();
            actor.applyMode(2);
            actor.sourceObstacleCleared = true;
            scene.session.world.openedChests.add(VqsvSourceWorldObstacleRuntime.obstacleKey(scene, n, actor.variant));
        }
        scene.player.applyMode(0);
        scene.sourceTreeCutActive = false;
        scene.session.story.trace().add("PORTED source game.h behavior6/7 animation state1->state2 scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex + " actors=" + Arrays.toString(scene.sourceTreeCutActors));
        scene.sourceTreeCutActors = new int[0];
    }

    private static int[] obstacleCandidates(VqsvGameRuntime.Scene scene) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i = 0; i < scene.actors.length; ++i) {
            Actor actor = scene.actors[i];
            if (!VqsvSourceWorldObstacleRuntime.isOwnedObstacle(scene, actor) || actor.sourceObstacleCleared || !VqsvSourceWorldObstacleRuntime.badgeReady(scene, actor) || !VqsvFreeWorldRuntime.playerInteractsActorSourceMask(scene, i)) continue;
            arrayList.add(i);
        }
        int[] nArray = new int[arrayList.size()];
        for (int i = 0; i < arrayList.size(); ++i) {
            nArray[i] = (Integer)arrayList.get(i);
        }
        return nArray;
    }

    private static void setPrompt(VqsvGameRuntime.Scene scene, int[] nArray) {
        Actor actor;
        for (int n : scene.sourceTreePromptActors) {
            actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
            if (actor == null || VqsvSourceWorldObstacleRuntime.contains(nArray, n)) continue;
            actor.setSourceObstacleMarker(false);
        }
        for (int n : nArray) {
            actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
            if (actor == null || VqsvSourceWorldObstacleRuntime.contains(scene.sourceTreePromptActors, n)) continue;
            actor.setSourceObstacleMarker(true, actor.variant == 6 ? 20 : 30);
        }
        scene.sourceTreePromptActors = (int[])nArray.clone();
    }

    private static boolean contains(int[] nArray, int n) {
        for (int n2 : nArray) {
            if (n2 != n) continue;
            return true;
        }
        return false;
    }

    private static void clearPrompt(VqsvGameRuntime.Scene scene) {
        VqsvSourceWorldObstacleRuntime.setPrompt(scene, new int[0]);
    }

    private static boolean isTree(Actor actor) {
        return actor != null && actor.visible && actor.sourceKind == 0 && actor.variant == 7;
    }

    private static boolean isRock(Actor actor) {
        return actor != null && actor.visible && actor.sourceKind == 0 && actor.variant == 6;
    }

    private static boolean isOwnedObstacle(VqsvGameRuntime.Scene scene, Actor actor) {
        return VqsvSourceWorldObstacleRuntime.isTree(actor) && VqsvSourceWorldObstacleRuntime.ownsTrees(scene) || VqsvSourceWorldObstacleRuntime.isRock(actor) && VqsvSourceWorldObstacleRuntime.ownsRocks(scene);
    }

    private static boolean badgeReady(VqsvGameRuntime.Scene scene, Actor actor) {
        return actor.variant == 6 ? scene.session.progression.badges.canBreakRocks() : scene.session.progression.badges.canClearTrees();
    }

    private static boolean ownsTrees(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId != 3 || scene.session.world.currentRoomIndex != 7;
    }

    private static boolean ownsRocks(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return !(n == 3 && n2 == 7 || n == 10 && n2 == 12);
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n < 0 || n >= scene.actors.length ? null : scene.actors[n];
    }

    private static String obstacleKey(VqsvGameRuntime.Scene scene, int n, int n2) {
        return (n2 == 6 ? "rock:" : "tree:") + scene.session.world.currentSceneId + ":" + scene.session.world.currentRoomIndex + ":" + n;
    }

    private static boolean reachableFromCurrentPosition(VqsvGameRuntime.Scene scene, Actor actor) {
        if (scene.mapRenderer == null) {
            return true;
        }
        int n2 = scene.player.x;
        int n3 = scene.player.y;
        ArrayDeque<int[]> arrayDeque = new ArrayDeque<int[]>();
        HashSet<Long> hashSet = new HashSet<Long>();
        arrayDeque.add(new int[]{n2, n3});
        hashSet.add(VqsvSourceWorldObstacleRuntime.positionKey(n2, n3));
        WorldEngine.MapBounds mapBounds = new WorldEngine.MapBounds(true, scene.mapRenderer.mapWidthPixels(), scene.mapRenderer.mapHeightPixels(), 8);
        WorldEngine.ActorLookup actorLookup = VqsvSourceWorldObstacleRuntime.collisionActors(scene);
        while (!arrayDeque.isEmpty()) {
            int[] nArray = (int[])arrayDeque.remove();
            if (Math.abs(nArray[0] - actor.x) <= 20 && Math.abs(nArray[1] - actor.y) <= 20) {
                return true;
            }
            for (int i = 0; i < 4; ++i) {
                WorldEngine.MovementResult movementResult = WORLD_ENGINE.tickMovement(VqsvSourceWorldObstacleRuntime.movementInput(i), new WorldEngine.MovementState(nArray[0], nArray[1], i, 4), mapBounds, scene.mapRenderer::terrainAtWorld, n -> false, actorLookup);
                if (!movementResult.moved || !hashSet.add(VqsvSourceWorldObstacleRuntime.positionKey(movementResult.x, movementResult.y))) continue;
                arrayDeque.add(new int[]{movementResult.x, movementResult.y});
            }
        }
        return false;
    }

    private static WorldEngine.ActorLookup collisionActors(final VqsvGameRuntime.Scene scene) {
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
                Actor actor = VqsvSourceWorldObstacleRuntime.actor(scene, n);
                return actor == null ? WorldEngine.ActorSnapshot.missing() : new WorldEngine.ActorSnapshot(true, actor.visible && !actor.sourceObstacleCleared, actor.sourceKind, actor.variant, actor.x, actor.y, actor.collisionMask());
            }
        };
    }

    private static WorldEngine.MovementInput movementInput(int n) {
        return new WorldEngine.MovementInput(n == 2, n == 0, n == 3, n == 1);
    }

    private static long positionKey(int n, int n2) {
        return (long)n << 32 ^ (long)n2 & 0xFFFFFFFFL;
    }
}

