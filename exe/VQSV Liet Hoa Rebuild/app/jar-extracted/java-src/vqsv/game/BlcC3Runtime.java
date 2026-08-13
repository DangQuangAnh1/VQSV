/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.BlcC3StoryData;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class BlcC3Runtime
implements Blocking,
SourceWorldPanelOpen {
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private int roomEntryX;
    private int roomEntryY;
    private boolean barrierLatched;
    private boolean positionLatched;

    BlcC3Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 7 && n2 >= 7 && n2 <= 12 || n == 10 && n2 >= 5 && n2 <= 8) {
            return true;
        }
        return n == 11 && n2 == 3 && BlcC3Runtime.complete(scene, 10, 7, 0) && !BlcC3Runtime.complete(scene, 11, 3, 5);
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.roomEntryX = scene.player.x;
            this.roomEntryY = scene.player.y;
            this.event = null;
            this.barrierLatched = false;
            this.positionLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            BlcC3Runtime.reconcileRoomEntry(scene);
            BlcC3Runtime.initializeTraversalHazards(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-blc-c3");
            scene.session.story.trace().add("PORTED source BLC-C3 runtime active scene=" + n + " room=" + n2 + " entry=[" + this.roomEntryX + "," + this.roomEntryY + "]");
        }
        if (this.event != null) {
            this.advanceTraversalHazards(scene);
            if (this.event.tick(scene)) {
                this.event = null;
                BlcC3Runtime.reconcileRoomEntry(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 7) {
            return this.tickSkyRoute(scene, n2);
        }
        if (n == 10) {
            return this.tickGuardianRoute(scene, n2);
        }
        return this.tickTemple(scene);
    }

    private boolean tickSkyRoute(VqsvGameRuntime.Scene scene, int n) {
        if (n == 8 && this.tickBarrier(scene, 224, 32, 32, 64, "M\u1ed9t l\u1ef1c l\u01b0\u1ee3ng ng\u0103n c\u1ea3n \u0111\u00e3 quay tr\u1edf l\u1ea1i.", 3)) {
            return false;
        }
        if (n == 11 && this.tickBarrier(scene, 144, 288, 80, 32, "M\u1ed9t l\u1ef1c l\u01b0\u1ee3ng ng\u0103n c\u1ea3n \u0111\u00e3 tr\u1edf l\u1ea1i.", 2)) {
            return false;
        }
        if (BlcC3Runtime.trySkyTransition(scene, n)) {
            return false;
        }
        if (this.tickSkyEvents(scene, n)) {
            return false;
        }
        Blocking blocking = this.requestedAmbient(scene, n);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        if (n == 8 && this.tickBarrier(scene, 224, 32, 32, 64, "M\u1ed9t l\u1ef1c l\u01b0\u1ee3ng ng\u0103n c\u1ea3n \u0111\u00e3 quay tr\u1edf l\u1ea1i.", 3)) {
            return false;
        }
        if (n == 11 && this.tickBarrier(scene, 144, 288, 80, 32, "M\u1ed9t l\u1ef1c l\u01b0\u1ee3ng ng\u0103n c\u1ea3n \u0111\u00e3 tr\u1edf l\u1ea1i.", 2)) {
            return false;
        }
        BlcC3Runtime.trySkyTransition(scene, n);
        return false;
    }

    private boolean tickSkyEvents(VqsvGameRuntime.Scene scene, int n) {
        if (n == 8 && scene.actorActivationRequested(13) && scene.sourceBranchTaskStatus(26) == 1 && scene.session.world.sourceWorldFlags.contains(20) && !BlcC3Runtime.complete(scene, 7, 8, 0)) {
            this.start(scene, new AimieFruitCompletion());
            return true;
        }
        if (n == 9 && !BlcC3Runtime.complete(scene, 7, 9, 1) && scene.actorActivationRequested(22)) {
            this.start(scene, new TrainerBattle(7, 9, 1, BlcC3StoryData.LILIA_CHALLENGE, VqsvBattleEventDescriptor.SCENE7_ROOM9_GROUP1_LILIA, 2, 1));
            return true;
        }
        if (n == 10 && scene.actorActivationRequested(13)) {
            int n2 = scene.sourceBranchTaskStatus(23);
            if (n2 < 0 && !BlcC3Runtime.complete(scene, 7, 10, 0)) {
                this.start(scene, new Task23Offer());
                return true;
            }
            if (n2 == 1 && !BlcC3Runtime.complete(scene, 7, 10, 1)) {
                this.start(scene, new Task23Quiz());
                return true;
            }
        }
        if (n == 10 && !BlcC3Runtime.complete(scene, 7, 10, 2) && scene.actorActivationRequested(16)) {
            this.start(scene, new TrainerBattle(7, 10, 2, BlcC3StoryData.AILIE_CLOUD_CHALLENGE, VqsvBattleEventDescriptor.SCENE7_ROOM10_GROUP2_AILIE, 5, 1));
            return true;
        }
        if (n == 11 && !BlcC3Runtime.complete(scene, 7, 11, 0) && scene.actorActivationRequested(9)) {
            this.start(scene, new TrainerBattle(7, 11, 0, BlcC3StoryData.AILIE_LOWER_CHALLENGE, VqsvBattleEventDescriptor.SCENE7_ROOM11_GROUP0_AILIE, 13, 1));
            return true;
        }
        if (n == 12 && !BlcC3Runtime.complete(scene, 7, 12, 0) && scene.actorActivationRequested(24)) {
            this.start(scene, new TrainerBattle(7, 12, 0, BlcC3StoryData.YAQILA_CHALLENGE, VqsvBattleEventDescriptor.SCENE7_ROOM12_GROUP0_YAQILA, 5, 1));
            return true;
        }
        if (n == 12 && !BlcC3Runtime.complete(scene, 7, 12, 1) && scene.actorActivationRequested(26)) {
            this.start(scene, new TrainerBattle(7, 12, 1, BlcC3StoryData.BURCH_CHALLENGE, VqsvBattleEventDescriptor.SCENE7_ROOM12_GROUP1_BURCH, 10, 1));
            return true;
        }
        return false;
    }

    private boolean tickGuardianRoute(VqsvGameRuntime.Scene scene, int n) {
        if (BlcC3Runtime.tryGuardianTransition(scene, n)) {
            return false;
        }
        if (n == 5 && this.tickTinhVanStart(scene)) {
            return false;
        }
        if (n == 8 && this.tickMinhVuongSanctum(scene)) {
            return false;
        }
        if (n == 7 && this.tickTinhVanGuardian(scene)) {
            return false;
        }
        this.advanceTraversalHazards(scene);
        int n2 = BlcC3Runtime.contactingTraversalHazard(scene);
        if (n2 >= 0) {
            this.start(scene, new VortexReset(n2, this.roomEntryX, this.roomEntryY));
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        n2 = BlcC3Runtime.contactingTraversalHazard(scene);
        if (n2 >= 0) {
            this.start(scene, new VortexReset(n2, this.roomEntryX, this.roomEntryY));
            return false;
        }
        BlcC3Runtime.tryGuardianTransition(scene, n);
        return false;
    }

    private boolean tickTinhVanStart(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(98, 272, 48, 16);
        if (!bl) {
            this.positionLatched = false;
        }
        if (!this.positionLatched && bl && BlcC3Runtime.complete(scene, 10, 8, 0) && !BlcC3Runtime.complete(scene, 10, 5, 0)) {
            this.positionLatched = true;
            this.start(scene, new NoticeThenFinish("Tr\u00f4ng th\u1ea5y s\u1ef1 chuy\u1ec3n \u0111\u1ed9ng c\u1ee7a nh\u1eefng d\u00f2ng n\u01b0\u1edbc xo\u00e1y ch\u1ee9? Ng\u00e0n v\u1ea1n nguy hi\u1ec3m kh\u00f4ng n\u00ean t\u1edbi g\u1ea7n, b\u1eb1ng kh\u00f4ng s\u1ebd b\u1ecb truy\u1ec1n t\u1ed1ng \u0111\u01b0a \u0111\u1ebfn \u0111i\u1ec3m xu\u1ea5t ph\u00e1t.", 10, 5, 0, "vortex warning"));
            return true;
        }
        if (BlcC3Runtime.complete(scene, 10, 5, 0) && !BlcC3Runtime.complete(scene, 10, 5, 1)) {
            this.start(scene, new SavePrompt(10, 5, 1, "scene10-room5-vortex-op46"));
            return true;
        }
        return false;
    }

    private boolean tickMinhVuongSanctum(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(96, 288, 48, 48);
        if (!bl) {
            this.positionLatched = false;
        }
        if (!this.positionLatched && bl && !BlcC3Runtime.complete(scene, 10, 8, 1)) {
            this.positionLatched = true;
            this.start(scene, new NoticeThenFinish("Th\u1eafp s\u00e1ng ng\u1ecdn \u0111u\u1ed1c tr\u00ean t\u01b0\u1eddng! C\u00f3 l\u1ebd Minh V\u01b0\u01a1ng Long s\u1ebd kh\u00f4ng xu\u1ea5t hi\u1ec7n!", 10, 8, 1, "torch warning"));
            return true;
        }
        if (BlcC3Runtime.complete(scene, 10, 8, 1) && !BlcC3Runtime.complete(scene, 10, 8, 2)) {
            this.start(scene, new SavePrompt(10, 8, 2, "scene10-room8-minh-vuong-op46"));
            return true;
        }
        if (BlcC3Runtime.complete(scene, 10, 8, 2) && !BlcC3Runtime.complete(scene, 10, 8, 0) && scene.session.story.mainTaskProgress == 37) {
            this.start(scene, new GuardianEvent(Guardian.MINH_VUONG, false));
            return true;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(80, 144, 80, 16);
        if (!bl2) {
            this.positionLatched = false;
        }
        if (!this.positionLatched && bl2 && BlcC3Runtime.complete(scene, 10, 8, 0) && !BlcC3Runtime.complete(scene, 10, 8, 3)) {
            this.positionLatched = true;
            this.start(scene, new GuardianEvent(Guardian.MINH_VUONG, true));
            return true;
        }
        return false;
    }

    private boolean tickTinhVanGuardian(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(160, 240, 32, 16);
        if (!bl) {
            this.positionLatched = false;
        }
        if (!this.positionLatched && bl && !BlcC3Runtime.complete(scene, 10, 7, 0) && scene.session.story.mainTaskProgress == 38) {
            this.positionLatched = true;
            this.start(scene, new GuardianEvent(Guardian.TINH_VAN, false));
            return true;
        }
        if (!this.positionLatched && bl && BlcC3Runtime.complete(scene, 10, 7, 0) && !BlcC3Runtime.complete(scene, 10, 7, 1)) {
            this.positionLatched = true;
            this.start(scene, new GuardianEvent(Guardian.TINH_VAN, true));
            return true;
        }
        return false;
    }

    private boolean tickTemple(VqsvGameRuntime.Scene scene) {
        if (BlcC3Runtime.tryTransition(scene, 0, 2, 7, 2, 7)) {
            return false;
        }
        if (scene.actorActivationRequested(19) && BlcC3Runtime.complete(scene, 10, 7, 0) && !BlcC3Runtime.complete(scene, 11, 3, 5) && scene.session.story.mainTaskProgress == 39) {
            this.start(scene, new TempleHandoff());
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        BlcC3Runtime.tryTransition(scene, 0, 2, 7, 2, 7);
        return false;
    }

    private boolean tickBarrier(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, String string, int n5) {
        if (this.barrierCompleteForRoom(scene)) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl) {
            this.barrierLatched = false;
        }
        if (!this.barrierLatched && bl) {
            this.barrierLatched = true;
            this.start(scene, new PushbackBarrier(string, n5));
            return true;
        }
        return false;
    }

    private boolean barrierCompleteForRoom(VqsvGameRuntime.Scene scene) {
        return this.activeRoom == 8 && BlcC3Runtime.complete(scene, 7, 8, 1) || this.activeRoom == 11 && BlcC3Runtime.complete(scene, 7, 11, 1);
    }

    private static boolean trySkyTransition(VqsvGameRuntime.Scene scene, int n) {
        switch (n) {
            case 7: {
                return BlcC3Runtime.tryTransition(scene, 0, 1, 7, 2, 10) || BlcC3Runtime.tryTransition(scene, 1, 0, 7, 8, 8) || BlcC3Runtime.tryTransition(scene, 2, 2, 7, 11, 0) || BlcC3Runtime.tryTransition(scene, 3, 3, 7, 10, 0);
            }
            case 8: {
                return BlcC3Runtime.tryTransition(scene, 8, 2, 7, 7, 1) || BlcC3Runtime.tryTransition(scene, 9, 3, 7, 9, 0);
            }
            case 9: {
                return BlcC3Runtime.tryTransition(scene, 0, 1, 7, 8, 9) || BlcC3Runtime.tryTransition(scene, 19, 0, 10, 5, 3);
            }
            case 10: {
                return BlcC3Runtime.tryTransition(scene, 0, 1, 7, 7, 3);
            }
            case 11: {
                return BlcC3Runtime.tryTransition(scene, 0, 0, 7, 7, 2) || BlcC3Runtime.tryTransition(scene, 1, 2, 7, 12, 0);
            }
            case 12: {
                return BlcC3Runtime.tryTransition(scene, 0, 0, 7, 11, 1) || BlcC3Runtime.tryTransition(scene, 1, 1, 10, 8, 4);
            }
        }
        return false;
    }

    private static boolean tryGuardianTransition(VqsvGameRuntime.Scene scene, int n) {
        switch (n) {
            case 5: {
                return BlcC3Runtime.tryTransition(scene, 2, 0, 10, 6, 4) || BlcC3Runtime.tryTransition(scene, 3, 2, 7, 9, 19);
            }
            case 6: {
                return BlcC3Runtime.tryTransition(scene, 4, 3, 10, 5, 2) || BlcC3Runtime.tryTransition(scene, 5, 0, 10, 7, 1) || BlcC3Runtime.tryTransition(scene, 6, 2, 10, 7, 2) || BlcC3Runtime.tryTransition(scene, 7, 1, 10, 7, 0);
            }
            case 7: {
                return BlcC3Runtime.tryTransition(scene, 0, 1, 10, 6, 7) || BlcC3Runtime.tryTransition(scene, 1, 0, 10, 6, 5) || BlcC3Runtime.tryTransition(scene, 2, 3, 10, 6, 6);
            }
            case 8: {
                return BlcC3Runtime.tryTransition(scene, 4, 2, 7, 12, 1);
            }
        }
        return false;
    }

    private Blocking requestedAmbient(VqsvGameRuntime.Scene scene, int n) {
        BlcC3StoryData.Ambient[] ambientArray;
        switch (n) {
            case 7: {
                ambientArray = BlcC3StoryData.ROOM_7_7_NPCS;
                break;
            }
            case 8: {
                ambientArray = new BlcC3StoryData.Ambient[]{BlcC3StoryData.AIMIE_AMBIENT};
                break;
            }
            case 9: {
                ambientArray = BlcC3StoryData.ROOM_7_9_NPCS;
                break;
            }
            case 10: {
                ambientArray = BlcC3StoryData.ROOM_7_10_NPCS;
                break;
            }
            case 11: {
                ambientArray = new BlcC3StoryData.Ambient[]{BlcC3StoryData.ROOM_7_11_AILIE};
                break;
            }
            case 12: {
                ambientArray = BlcC3StoryData.ROOM_7_12_NPCS;
                break;
            }
            default: {
                return null;
            }
        }
        for (BlcC3StoryData.Ambient ambient : ambientArray) {
            Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, VqsvSourceNpcDispatchFlow.ordinary(ambient.actorId, BlcC3Runtime.ambientDialogueRow(n, ambient.actorId), ambient.speaker, ambient.text));
            if (blocking == null) continue;
            return blocking;
        }
        return null;
    }

    private static int ambientDialogueRow(int n, int n2) {
        switch (n) {
            case 7: {
                if (n2 == 14) {
                    return 141;
                }
                if (n2 == 15) {
                    return 140;
                }
                if (n2 == 16) {
                    return 142;
                }
                if (n2 != 17) break;
                return 143;
            }
            case 8: {
                if (n2 != 13) break;
                return 76;
            }
            case 9: {
                if (n2 == 20) {
                    return 0;
                }
                if (n2 == 22) {
                    return 51;
                }
                if (n2 != 23) break;
                return 58;
            }
            case 10: {
                if (n2 == 13) {
                    return 53;
                }
                if (n2 != 14 && n2 != 16) break;
                return 52;
            }
            case 11: {
                if (n2 != 10) break;
                return 55;
            }
            case 12: {
                if (n2 == 25) {
                    return 50;
                }
                if (n2 == 26) {
                    return 74;
                }
                if (n2 != 27) break;
                return 61;
            }
        }
        throw new IllegalArgumentException("Unsupported BLC-C3 ambient NPC room=" + n + " actor=" + n2);
    }

    private void advanceTraversalHazards(VqsvGameRuntime.Scene scene) {
        if (this.activeRoom < 5 || this.activeRoom > 7 || scene.mapRenderer == null) {
            return;
        }
        for (Actor actor : scene.actors) {
            boolean bl;
            if (actor == null || !actor.visible || actor.sourceKind != 0 || actor.variant != 12 && actor.variant != 13) continue;
            int n = actor.x + BlcC3Runtime.directionDx(actor.direction, 4);
            int n2 = actor.y + BlcC3Runtime.directionDy(actor.direction, 4);
            short[] sArray = actor.collisionMask();
            int n3 = n;
            int n4 = n2;
            if (actor.direction == 1) {
                n3 += sArray[2] / 2;
            }
            if (actor.direction == 3) {
                n3 -= sArray[2] / 2;
            }
            if (actor.direction == 2) {
                n4 -= sArray[3];
            }
            boolean bl2 = bl = n3 < 0 || n4 < 0 || n3 >= scene.mapRenderer.mapWidthPixels() || n4 >= scene.mapRenderer.mapHeightPixels();
            if (bl || scene.mapRenderer.terrainAtWorld(n3, n4) != 0) {
                actor.direction = BlcC3Runtime.reverse(actor.direction);
                continue;
            }
            actor.x = n;
            actor.y = n2;
        }
    }

    private static int contactingTraversalHazard(VqsvGameRuntime.Scene scene) {
        for (int i = 0; i < scene.actors.length; ++i) {
            Actor actor = scene.actors[i];
            if (actor == null || !actor.visible || actor.sourceKind != 0 || actor.variant != 12 && actor.variant != 13 || !scene.playerIntersectsActorSourceMask(i, false)) continue;
            return i;
        }
        return -1;
    }

    private static int directionDx(int n, int n2) {
        return n == 1 ? n2 : (n == 3 ? -n2 : 0);
    }

    private static int directionDy(int n, int n2) {
        return n == 0 ? n2 : (n == 2 ? -n2 : 0);
    }

    private static int reverse(int n) {
        return n == 0 ? 2 : (n == 2 ? 0 : (n == 1 ? 3 : 1));
    }

    private static void initializeTraversalHazards(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != 10 || n2 < 5 || n2 > 7) {
            return;
        }
        for (Actor actor : scene.actors) {
            if (actor == null || actor.sourceKind != 0) continue;
            if (actor.variant == 12) {
                actor.direction = 0;
            }
            if (actor.variant != 13) continue;
            actor.direction = 1;
        }
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source BLC-C3 event=[" + n + "," + n2 + "," + n3 + "] op14 " + string);
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 7 && n2 == 8 && BlcC3Runtime.complete(scene, 10, 8, 0) && !BlcC3Runtime.complete(scene, 7, 8, 2)) {
            scene.session.story.eventState.op23MarkEventComplete(7, 8, 1);
            BlcC3Runtime.finish(scene, 7, 8, 2, "guardian prerequisite retires route barrier g1");
        }
        if (n == 7 && n2 == 11 && BlcC3Runtime.complete(scene, 11, 3, 4) && !BlcC3Runtime.complete(scene, 7, 11, 2)) {
            scene.session.story.eventState.op23MarkEventComplete(7, 11, 1);
            BlcC3Runtime.finish(scene, 7, 11, 2, "wings prerequisite retires route barrier g1");
        }
        if (n == 10 && n2 == 8) {
            boolean bl = BlcC3Runtime.complete(scene, 10, 8, 0);
            boolean bl2 = BlcC3Runtime.complete(scene, 10, 8, 3);
            scene.actors[5].visible = !bl;
            boolean bl3 = scene.actors[6].visible = bl && !bl2;
            if (scene.actors[6].visible) {
                scene.actors[6].direction = 0;
                scene.actors[6].applyMode(0);
            }
        }
        if (n == 10 && n2 == 7 && BlcC3Runtime.complete(scene, 10, 7, 1)) {
            scene.actors[6].visible = false;
            scene.actors[6].applyMode(0);
        }
    }

    static boolean completedTrainerIsPassable(VqsvGameRuntime.Scene scene, int n) {
        int n2 = scene.session.world.currentSceneId;
        int n3 = scene.session.world.currentRoomIndex;
        if (n2 != 7) {
            return false;
        }
        return n3 == 9 && n == 22 && BlcC3Runtime.complete(scene, 7, 9, 1) || n3 == 10 && n == 16 && BlcC3Runtime.complete(scene, 7, 10, 2) || n3 == 11 && n == 9 && BlcC3Runtime.complete(scene, 7, 11, 0) || n3 == 12 && n == 24 && BlcC3Runtime.complete(scene, 7, 12, 0) || n3 == 12 && n == 26 && BlcC3Runtime.complete(scene, 7, 12, 1);
    }

    private static void show(VqsvGameRuntime.Scene scene, BlcC3StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static final class AimieFruitCompletion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private AimieFruitCompletion() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene.stopPlayerForSourceEvent();
            if (this.phase == 0) {
                this.wait = new Lines(BlcC3StoryData.AIMIE_FRUIT);
                return false;
            }
            if (this.phase == 1) {
                scene.session.world.sourceWorldFlags.remove(20);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = scene.op17Item(0, 11, 2);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            scene.sourceCompleteBranchTask(26);
            BlcC3Runtime.finish(scene, 7, 8, 0, "task26 completion consumes flag20 reward item11 x2");
            return true;
        }
    }

    private static final class TrainerBattle
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final BlcC3StoryData.Line line;
        private final VqsvBattleEventDescriptor descriptor;
        private final int rewardItem;
        private final int rewardQuantity;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private TrainerBattle(int n, int n2, int n3, BlcC3StoryData.Line line, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n4, int n5) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.line = line;
            this.descriptor = vqsvBattleEventDescriptor;
            this.rewardItem = n4;
            this.rewardQuantity = n5;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene.stopPlayerForSourceEvent();
            if (this.phase == 0) {
                this.wait = new Lines(this.line);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "blc-c3-trainer");
                    this.battle = BlcC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "blc-c3-trainer");
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (scene.battleResultIndex != 0) {
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, this.rewardItem, this.rewardQuantity);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            BlcC3Runtime.finish(scene, this.scene, this.room, this.group, "trainer op54 battle reward item" + this.rewardItem + " x" + this.rewardQuantity);
            return true;
        }
    }

    private static final class Task23Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task23Offer() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene2) {
            if (this.wait != null) {
                if (!this.wait.tick(scene2)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene2.stopPlayerForSourceEvent();
            if (this.phase == 0) {
                this.wait = new Lines(BlcC3StoryData.TASK23_OFFER);
                return false;
            }
            if (this.phase == 1) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 23, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            if (this.phase == 2) {
                if (scene2.sourceBranchTaskStatus(23) != 1) {
                    this.wait = new Lines(BlcC3StoryData.TASK23_REJECT);
                    this.phase = 90;
                    return false;
                }
                this.wait = new Tip("\u0110\u1ed1i tho\u1ea1i c\u00f9ng YaQila gi\u1ea3i quy\u1ebft nghi v\u1ea5n");
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Tip("Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 c\u1eadp nh\u1eadt, vui l\u00f2ng \u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5");
                return false;
            }
            if (this.phase == 4) {
                BlcC3Runtime.finish(scene2, 7, 10, 0, "task23 offer accepted");
                return true;
            }
            return this.phase >= 91;
        }
    }

    private static final class Task23Quiz
    implements Blocking {
        private int phase;
        private int selected = -1;
        private Blocking wait;
        private final ChoiceInput choice = new ChoiceInput();

        private Task23Quiz() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene.stopPlayerForSourceEvent();
            if (this.phase == 0) {
                this.wait = new Lines(BlcC3StoryData.TASK23_QUESTION);
                return false;
            }
            if (this.phase == 1) {
                this.choice.open(scene, BlcC3StoryData.TASK23_QUIZ_OPTIONS);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                Integer n = this.choice.poll(scene);
                if (n == null) {
                    return false;
                }
                this.selected = n;
                this.phase = this.selected == 3 ? 3 : 20;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(BlcC3StoryData.TASK23_CORRECT);
                return false;
            }
            if (this.phase == 4) {
                this.wait = scene.op17Item(0, 4, 5);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 5) {
                scene.sourceCompleteBranchTask(23);
                BlcC3Runtime.finish(scene, 7, 10, 1, "task23 correct answer reward item4 x5");
                return true;
            }
            if (this.phase == 20) {
                this.wait = new Lines(BlcC3StoryData.TASK23_WRONG);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene7 room10 group1 op42 wrong quiz answer=" + this.selected + " remains repeatable");
            return true;
        }
    }

    private static final class VortexReset
    implements Blocking {
        private final int actorId;
        private final int entryX;
        private final int entryY;
        private int ticks = 16;

        private VortexReset(int n, int n2, int n3) {
            this.actorId = n;
            this.entryX = n2;
            this.entryY = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.ticks-- > 0) {
                scene.player.direction = Math.floorMod(16 - this.ticks, 4);
                scene.player.applyMode(7);
                return false;
            }
            int[] nArray = VqsvFreeWorldRuntime.clampPlayerToMapBounds(scene, this.entryX, this.entryY);
            scene.setPlayerPositionApprox(nArray[0], nArray[1]);
            scene.session.story.trace().add("PORTED source game.j state8 vortex actor=" + this.actorId + " room=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] reset=[" + nArray[0] + "," + nArray[1] + "]");
            return true;
        }
    }

    private static final class NoticeThenFinish
    implements Blocking {
        private final String text;
        private final int scene;
        private final int room;
        private final int group;
        private final String reason;
        private Blocking wait;

        private NoticeThenFinish(String string, int n, int n2, int n3, String string2) {
            this.text = string;
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.reason = string2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait == null) {
                this.wait = new Lines(new BlcC3StoryData.Line("Neil", this.text, -1, 0));
                return false;
            }
            if (!this.wait.tick(scene)) {
                return false;
            }
            BlcC3Runtime.finish(scene, this.scene, this.room, this.group, this.reason);
            return true;
        }
    }

    private static final class SavePrompt
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final VqsvSavePromptBlocking prompt;

        private SavePrompt(int n, int n2, int n3, String string) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint(string, n, n2, n3));
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.prompt.tick(scene)) {
                return false;
            }
            BlcC3Runtime.finish(scene, this.scene, this.room, this.group, "canonical save prompt saved=" + this.prompt.savedSuccessfully() + " cancelled=" + this.prompt.cancelled());
            return true;
        }
    }

    private static final class GuardianEvent
    implements Blocking {
        private final Guardian guardian;
        private final boolean retry;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GuardianEvent(Guardian guardian, boolean bl) {
            this.guardian = guardian;
            this.retry = bl;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene.stopPlayerForSourceEvent();
            if (this.guardian == Guardian.MINH_VUONG) {
                return this.retry ? this.tickMinhRetry(scene) : this.tickMinhFirst(scene);
            }
            return this.retry ? this.tickTinhRetry(scene) : this.tickTinhFirst(scene);
        }

        private boolean tickMinhFirst(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("BLC-C3 Minh swap flash A", 10, 1, 0, 0, 0, 0);
                    return false;
                }
                case 1: {
                    scene.op56ActorVisibility(1, new int[]{5}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("BLC-C3 Minh swap flash B", 10, 1, 0, 0, 0, 0);
                    return false;
                }
                case 3: {
                    scene.op56ActorVisibility(0, new int[]{6}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("BLC-C3 Minh arrival fade-out", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 5: {
                    scene.setPlayerPositionApprox(122, 144);
                    scene.player.direction = 2;
                    scene.player.applyMode(0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = scene.op9SourceEffect("BLC-C3 Minh arrival fade-in", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BlcC3StoryData.MINH_VUONG_INTRO, 0, 1);
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(0, 0, 9, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BlcC3StoryData.MINH_VUONG_INTRO, 1, 5);
                    return false;
                }
                case 10: {
                    return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM8_GROUP0_MINH_VUONG);
                }
                case 11: {
                    VqsvBattleEventDescriptor.SCENE10_ROOM8_GROUP0_MINH_VUONG.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        return true;
                    }
                    this.phase = scene.battleResultIndex == 1 ? 12 : 20;
                    return false;
                }
                case 12: {
                    this.wait = new Lines(BlcC3StoryData.MINH_CAPTURED);
                    return false;
                }
                case 13: {
                    scene.op56ActorVisibility(1, new int[]{6}, new int[]{0});
                    scene.sourceSetMainTaskProgress(38, "BLC-C3 scene10 room8 group0 op45");
                    this.wait = new Tip("\u0110\u1ebfn [Ch\u00f2m sao \u00c2n Di\u1ec7u] th\u1ee9c t\u1ec9nh Tinh V\u00e2n H\u1ea1c.");
                    return false;
                }
                case 14: {
                    scene.session.story.eventState.op23MarkEventComplete(10, 8, 3);
                    ++this.phase;
                    return false;
                }
                case 15: {
                    BlcC3Runtime.finish(scene, 10, 8, 0, "Minh captured task38");
                    return true;
                }
                case 20: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    return false;
                }
                case 21: {
                    this.wait = new Lines(BlcC3StoryData.MINH_NOT_CAPTURED);
                    return false;
                }
                case 22: {
                    scene.sourceSetMainTaskProgress(38, "BLC-C3 scene10 room8 group0 op45");
                    this.wait = new Tip("\u0110\u1ebfn [Ch\u00f2m sao \u00c2n Di\u1ec7u] th\u1ee9c t\u1ec9nh Tinh V\u00e2n H\u1ea1c.");
                    return false;
                }
            }
            BlcC3Runtime.finish(scene, 10, 8, 0, "Minh defeated without capture task38");
            return true;
        }

        private boolean tickMinhRetry(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                this.wait = new Lines(BlcC3StoryData.MINH_RETRY);
                return false;
            }
            if (this.phase == 1) {
                return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM8_GROUP3_MINH_VUONG_RETRY);
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor.SCENE10_ROOM8_GROUP3_MINH_VUONG_RETRY.consumeOp47(scene);
                if (scene.battleResultIndex == 2) {
                    return true;
                }
                this.phase = scene.battleResultIndex == 1 ? 3 : 10;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(BlcC3StoryData.MINH_RETRY_CAPTURED);
                return false;
            }
            if (this.phase == 4) {
                scene.op56ActorVisibility(1, new int[]{6}, new int[]{0});
                BlcC3Runtime.finish(scene, 10, 8, 3, "Minh retry captured");
                return true;
            }
            if (this.phase == 10) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                return false;
            }
            if (this.phase == 11) {
                this.wait = new Lines(BlcC3StoryData.MINH_RETRY_MISSED);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene10 room8 group3 op42 retry remains active");
            return true;
        }

        private boolean tickTinhFirst(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                this.wait = new Lines(BlcC3StoryData.TINH_VAN_INTRO);
                return false;
            }
            if (this.phase == 1) {
                return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM7_GROUP0_TINH_VAN);
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor.SCENE10_ROOM7_GROUP0_TINH_VAN.consumeOp47(scene);
                if (scene.battleResultIndex == 2) {
                    return true;
                }
                this.phase = scene.battleResultIndex == 1 ? 3 : 10;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(BlcC3StoryData.TINH_VAN_SUCCESS);
                return false;
            }
            if (this.phase == 4) {
                scene.op56ActorVisibility(1, new int[]{6}, new int[]{0});
                scene.sourceSetMainTaskProgress(39, "BLC-C3 scene10 room7 group0 op45");
                this.wait = new Tip("Tr\u1edf l\u1ea1i [V\u0129nh H\u1eb1ng \u0110\u00edch Kinh Phi\u00ean] Th\u00e1nh \u0110i\u1ec7n t\u00ecm Tomas.");
                return false;
            }
            if (this.phase == 5) {
                scene.session.story.eventState.op23MarkEventComplete(10, 7, 1);
                ++this.phase;
                return false;
            }
            if (this.phase == 6) {
                BlcC3Runtime.finish(scene, 10, 7, 0, "Tinh Van captured task39");
                return true;
            }
            if (this.phase == 10) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                return false;
            }
            if (this.phase == 11) {
                this.wait = new Lines(BlcC3StoryData.TINH_VAN_SUCCESS);
                return false;
            }
            if (this.phase == 12) {
                scene.sourceSetMainTaskProgress(39, "BLC-C3 scene10 room7 group0 op45");
                this.wait = new Tip("Tr\u1edf l\u1ea1i [V\u0129nh H\u1eb1ng \u0110\u00edch Kinh Phi\u00ean] Th\u00e1nh \u0110i\u1ec7n t\u00ecm Tomas.");
                return false;
            }
            BlcC3Runtime.finish(scene, 10, 7, 0, "Tinh Van defeated without capture task39");
            return true;
        }

        private boolean tickTinhRetry(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                this.wait = new Lines(BlcC3StoryData.TINH_VAN_RETRY);
                return false;
            }
            if (this.phase == 1) {
                return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM7_GROUP1_TINH_VAN_RETRY);
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor.SCENE10_ROOM7_GROUP1_TINH_VAN_RETRY.consumeOp47(scene);
                if (scene.battleResultIndex == 2) {
                    return true;
                }
                this.phase = scene.battleResultIndex == 1 ? 3 : 10;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(BlcC3StoryData.TINH_VAN_RETRY_CAPTURED);
                return false;
            }
            if (this.phase == 4) {
                scene.op56ActorVisibility(1, new int[]{6}, new int[]{0});
                BlcC3Runtime.finish(scene, 10, 7, 1, "Tinh Van retry captured");
                return true;
            }
            if (this.phase == 10) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                return false;
            }
            if (this.phase == 11) {
                this.wait = new Lines(BlcC3StoryData.TINH_VAN_RETRY_MISSED);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene10 room7 group1 op42 retry remains active");
            return true;
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            if (this.battle == null) {
                BattleRequest battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
                NguyenMocRoutePresentationPolicy.enterBattle(scene, "blc-c3-guardian");
                this.battle = BlcC3Runtime.transitionBattle(battleRequest);
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            NguyenMocRoutePresentationPolicy.resumeWorld(scene, "blc-c3-guardian");
            ++this.phase;
            return false;
        }
    }

    private static enum Guardian {
        MINH_VUONG,
        TINH_VAN;

    }

    private static final class TempleHandoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private TempleHandoff() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene.stopPlayerForSourceEvent();
            if (this.phase == 0) {
                this.wait = new Lines(BlcC3StoryData.TEMPLE_HANDOFF, 0, 2);
                return false;
            }
            if (this.phase == 1) {
                this.wait = new Tip("Tomas h\u01b0\u1edbng ra ph\u00eda Th\u00e1nh k\u00ednh c\u1ea9n h\u1ea1 ng\u01b0\u1eddi h\u00e0nh l\u1ec5.");
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(BlcC3StoryData.TEMPLE_HANDOFF, 2, 9);
                return false;
            }
            if (this.phase == 3) {
                scene.session.story.eventState.op23MarkEventComplete(7, 2, 7);
                ++this.phase;
                return false;
            }
            if (this.phase == 4) {
                scene.sourceSetMainTaskProgress(40, "BLC-C3 scene11 room3 group5 op45");
                this.wait = new Tip("\u0110\u1ebfn [Thi\u00ean Gi\u1edbi \u0110\u1ea1o Qu\u00e1n] l\u1ea5y U Linh Ch\u01b0\u01a1ng.");
                return false;
            }
            BlcC3Runtime.finish(scene, 11, 3, 5, "three guardians complete task40 gym handoff");
            return true;
        }
    }

    private static final class PushbackBarrier
    implements Blocking {
        private final String message;
        private final int direction;
        private int phase;
        private Blocking wait;

        private PushbackBarrier(String string, int n) {
            this.message = string;
            this.direction = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 0) {
                this.wait = new Lines(new BlcC3StoryData.Line("Neil", this.message, -1, 0));
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(this.direction, 4, 4);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            scene.session.story.trace().add("PORTED source BLC-C3 barrier op42 direction=" + this.direction);
            return true;
        }
    }

    private static final class ChoiceInput {
        private boolean up;
        private boolean down;
        private boolean left;
        private boolean right;

        private ChoiceInput() {
        }

        private void open(VqsvGameRuntime.Scene scene, String[] stringArray) {
            this.up = scene.keyUp;
            this.down = scene.keyDown;
            this.left = scene.keyLeft;
            this.right = scene.keyRight;
            scene.choice = ChoiceBox.optionUi(0, stringArray);
        }

        private Integer poll(VqsvGameRuntime.Scene scene) {
            if (scene.choice == null) {
                return null;
            }
            if (scene.keyUp && !this.up || scene.keyLeft && !this.left) {
                scene.choice.move(-1);
            }
            if (scene.keyDown && !this.down || scene.keyRight && !this.right) {
                scene.choice.move(1);
            }
            this.up = scene.keyUp;
            this.down = scene.keyDown;
            this.left = scene.keyLeft;
            this.right = scene.keyRight;
            if (scene.keyBack) {
                scene.keyBack = false;
                scene.choice = null;
                return -1;
            }
            if (!scene.consumeConfirm()) {
                return null;
            }
            int n = scene.choice.selectedIndex();
            scene.choice = null;
            return n;
        }
    }

    private static final class Delay
    implements Blocking {
        private int ticks;

        private Delay(int n) {
            this.ticks = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return this.ticks-- <= 0;
        }
    }

    private static final class Tip
    implements Blocking {
        private final String text;
        private Blocking wait;

        private Tip(String string) {
            this.text = string;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait == null) {
                scene.text = TextBox.taskTip(this.text);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            return this.wait.tick(scene);
        }
    }

    private static final class Lines
    implements Blocking {
        private final BlcC3StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(BlcC3StoryData.Line line) {
            this(new BlcC3StoryData.Line[]{line});
        }

        private Lines(BlcC3StoryData.Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(BlcC3StoryData.Line[] lineArray, int n, int n2) {
            this.lines = lineArray;
            this.index = n;
            this.end = Math.min(lineArray.length, n2);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.index;
            }
            if (this.index >= this.end) {
                return true;
            }
            BlcC3Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

