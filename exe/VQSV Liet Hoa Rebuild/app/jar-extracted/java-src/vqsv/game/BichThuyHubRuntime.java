/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import vqsv.battle.BattleRequest;
import vqsv.game.ActionSet;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.BichThuyAmbientData;
import vqsv.game.BichThuySideTaskData;
import vqsv.game.BichThuyStoryData;
import vqsv.game.BichThuyWs3StoryData;
import vqsv.game.Blocking;
import vqsv.game.CameraPan;
import vqsv.game.ChoiceBox;
import vqsv.game.Delay;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Path;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.Scene2Room1Group6ElizaScript;
import vqsv.game.StoryRetryService;
import vqsv.game.TimedAction;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.game.XhtC1Runtime;
import vqsv.ui.text.TextBox;
import vqsv.world.StoryRetryCheckpointState;
import vqsv.world.WorldEventEngine;
import vqsv.world.WorldResumeMode;

final class BichThuyHubRuntime {
    private static final WorldEventEngine EVENT_ENGINE = new WorldEventEngine();
    private static final VqsvSourceNpcDispatchFlow.Entry[] ROOM8_SHOP_SERVICES = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.service(1, 157, "ABell", "Hoan ngh\u00eanh gh\u00e9 qua", VqsvSourceNpcDispatchFlow.Continuation.WORLD_ITEM_SHOP), VqsvSourceNpcDispatchFlow.service(2, 157, "Lily", "Hoan ngh\u00eanh gh\u00e9 qua", VqsvSourceNpcDispatchFlow.Continuation.PET_BANK), VqsvSourceNpcDispatchFlow.service(10, 157, "Dbell", "Hoan ngh\u00eanh gh\u00e9 qua", VqsvSourceNpcDispatchFlow.Continuation.WORLD_MATERIAL_SHOP)};
    private final XhtC1Runtime xhtC1;
    private Blocking event;
    private Blocking elizaEvent;
    private boolean started;
    private boolean room4RareTriggerLatched;
    private boolean harryRetryUp;
    private boolean harryRetryDown;

    BichThuyHubRuntime(XhtC1Runtime xhtC1Runtime) {
        this.xhtC1 = xhtC1Runtime;
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.session.story.trace().add("PORTED source WS-2 Bich Thuy hub runtime active room=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
            XhtC1Runtime.reconcilePersistentActors(scene);
            scene.sourceRefreshBqTaskMarkers();
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        if (this.elizaEvent != null) {
            if (this.elizaEvent.tick(scene)) {
                this.elizaEvent = null;
            }
            return false;
        }
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 2) {
            switch (n2) {
                case 0: {
                    return this.tickScene2Room0(scene);
                }
                case 1: {
                    return this.tickScene2Room1(scene);
                }
                case 2: {
                    return this.tickScene2Room2(scene);
                }
                case 3: {
                    return this.tickScene2Room3(scene);
                }
                case 4: {
                    return this.tickScene2Room4(scene);
                }
                case 5: {
                    return this.tickScene2Room5(scene);
                }
                case 6: {
                    return this.tickScene2Room6(scene);
                }
                case 7: {
                    return this.tickScene2Room7(scene);
                }
            }
        } else {
            if (n == 9 && n2 == 0) {
                return this.tickScene9Room0(scene);
            }
            if (n == 11) {
                switch (n2) {
                    case 8: {
                        return this.tickScene11Room8(scene);
                    }
                    case 9: {
                        return this.tickScene11Room9(scene);
                    }
                    case 10: {
                        return this.tickScene11Room10(scene);
                    }
                    case 11: {
                        return this.tickScene11Room11(scene);
                    }
                    case 14: {
                        return this.tickScene11Room14(scene);
                    }
                }
            }
        }
        scene.tickFreeWorldPlayer();
        return false;
    }

    private boolean tickScene2Room0(VqsvGameRuntime.Scene scene) {
        if (this.handleHarryRetryCheckpoint(scene)) {
            return false;
        }
        if (this.tryChests(scene, new int[]{2, 3}, new int[]{1, 1}, new int[]{1, 7})) {
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 0, 3) && BichThuyHubRuntime.complete(scene, 1, 3, 1) && scene.playerIntersectsSourceRect(128, 58, 48, 16)) {
            this.event = new CoreEvent(0);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 0, 0) && BichThuyHubRuntime.complete(scene, 2, 0, 3) && scene.playerIntersectsSourceRect(271, 63, 16, 64)) {
            this.event = new CoreEvent(1);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 0, 2) && BichThuyHubRuntime.complete(scene, 2, 0, 0) && scene.playerIntersectsSourceRect(160, 256, 16, 64)) {
            this.event = new CoreEvent(2);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 0, 1) && BichThuyHubRuntime.complete(scene, 2, 0, 2) && !scene.session.progression.storyRetryCheckpoint.matches("story:s2:r0:g1:harry-rescue")) {
            this.event = new CoreEvent(3);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 0, 0, 1, 6, 22) || BichThuyHubRuntime.tryTransition(scene, 1, 2, 2, 1, 10)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 0, 0, 1, 6, 22) || BichThuyHubRuntime.tryTransition(scene, 1, 2, 2, 1, 10) || this.tryAmbient(scene);
    }

    private boolean handleHarryRetryCheckpoint(VqsvGameRuntime.Scene scene) {
        StoryRetryCheckpointState storyRetryCheckpointState = scene.session.progression.storyRetryCheckpoint;
        if (!storyRetryCheckpointState.matches("story:s2:r0:g1:harry-rescue")) {
            return false;
        }
        if (storyRetryCheckpointState.state == StoryRetryCheckpointState.State.SUSPENDED) {
            if (!scene.key0 || !scene.playerIntersectsSourceRect(80, 240, 160, 80)) {
                return false;
            }
            scene.key0 = false;
            storyRetryCheckpointState.recoverForPrompt();
        }
        if (storyRetryCheckpointState.state != StoryRetryCheckpointState.State.ARMED) {
            return true;
        }
        if (scene.choice == null) {
            scene.text = TextBox.openBox("Harry v\u1eabn \u0111ang b\u1ecb qu\u00e2n H\u1eafc Long bao v\u00e2y. B\u1ea1n mu\u1ed1n l\u00e0m g\u00ec?");
            scene.choice = ChoiceBox.optionUi(0, new String[]{"Th\u1eed l\u1ea1i", "T\u1ea1m r\u00fat lui"});
            this.harryRetryUp = scene.keyUp;
            this.harryRetryDown = scene.keyDown;
            return true;
        }
        if (scene.keyUp && !this.harryRetryUp) {
            scene.choice.move(-1);
        }
        if (scene.keyDown && !this.harryRetryDown) {
            scene.choice.move(1);
        }
        this.harryRetryUp = scene.keyUp;
        this.harryRetryDown = scene.keyDown;
        boolean bl = scene.keyBack;
        if (!bl && !scene.key0) {
            return true;
        }
        int n = bl ? 1 : scene.choice.selectedIndex();
        scene.key0 = false;
        scene.keyBack = false;
        scene.choice = null;
        scene.text = null;
        if (n == 0) {
            storyRetryCheckpointState.beginBattle();
            this.event = new CoreEvent(3, storyRetryCheckpointState.retryPhase);
            scene.session.story.trace().add("UNIFIED-DESIGN Harry story retry selected");
        } else {
            storyRetryCheckpointState.suspend();
            scene.session.story.trace().add("UNIFIED-DESIGN Harry story retry temporarily withdrawn");
        }
        return true;
    }

    private boolean tickScene2Room1(VqsvGameRuntime.Scene scene) {
        if (this.tryChests(scene, new int[]{18}, new int[]{2}, new int[]{4})) {
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 0) && BichThuyHubRuntime.complete(scene, 2, 0, 1)) {
            this.event = new CoreEvent(4);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 1) && BichThuyHubRuntime.complete(scene, 2, 1, 0)) {
            this.event = new CoreEvent(5);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 2) && BichThuyHubRuntime.complete(scene, 11, 9, 0) && scene.playerIntersectsSourceRect(336, 176, 16, 48)) {
            this.event = new CoreEvent(6);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 5) && BichThuyHubRuntime.complete(scene, 11, 9, 1) && scene.playerIntersectsSourceRect(336, 176, 16, 48)) {
            this.event = new Ws3Event(1);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 4) && !BichThuyHubRuntime.complete(scene, 2, 1, 5) && scene.playerIntersectsSourceRect(448, 367, 16, 96)) {
            this.event = new Ws3Event(0);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 11) && !BichThuyHubRuntime.complete(scene, 2, 1, 5) && scene.playerIntersectsSourceRect(258, 0, 80, 32)) {
            this.event = new Ws3Event(4);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 9) && BichThuyHubRuntime.complete(scene, 9, 0, 4)) {
            this.event = new Ws3Event(2);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 10) && BichThuyHubRuntime.complete(scene, 2, 3, 0)) {
            this.event = new Ws3Event(3);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 8) && BichThuyHubRuntime.complete(scene, 1, 2, 4)) {
            scene.session.story.eventState.op14CompleteEvent(2, 1, 8);
        }
        if (this.tryBichThuyGymEntrance(scene)) {
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 3) && scene.playerIntersectsSourceRect(64, 144, 64, 32)) {
            this.event = new CoreEvent(12);
            return false;
        }
        if (this.tryEliza(scene)) {
            return false;
        }
        if (this.tryRoom1Transitions(scene)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (this.tryBichThuyGymEntrance(scene)) {
            return false;
        }
        if (this.tryEliza(scene)) {
            return false;
        }
        return this.tryRoom1Transitions(scene) || this.tryAmbient(scene);
    }

    private boolean tryBichThuyGymEntrance(VqsvGameRuntime.Scene scene) {
        if (!BichThuyHubRuntime.complete(scene, 2, 1, 5)) {
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 1, 0, 9, 0, 23)) {
            scene.session.story.trace().add("PORTED source-evidenced Bich Thuy gym entry actor1 walk transition -> scene9 room0 actor23");
            return true;
        }
        if (!scene.actorActivationRequested(1)) {
            return false;
        }
        scene.consumeActorActivation();
        BichThuyHubRuntime.forceRoom(scene, 9, 0, 23);
        scene.session.story.trace().add("PORTED source-evidenced Bich Thuy gym entry actor1 explicit activation -> scene9 room0 actor23");
        return true;
    }

    private boolean tickScene2Room2(VqsvGameRuntime.Scene scene) {
        if (this.tryChests(scene, new int[]{5, 6}, new int[]{1, 2}, new int[]{5, 1})) {
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 2, 0) && BichThuyHubRuntime.complete(scene, 11, 8, 1) && scene.playerIntersectsSourceRect(81, 225, 128, 16)) {
            this.event = new CoreEvent(10);
            return false;
        }
        if (scene.actorActivationRequested(13)) {
            int n = scene.sourceBranchTaskStatus(16);
            if (n < 0 && !BichThuyHubRuntime.complete(scene, 2, 2, 1)) {
                scene.consumeActorActivation();
                this.event = new SideTaskOffer(16, 2, 2, 1, BichThuySideTaskData.S2_R2_G1, 2, 4, 6, 8, -1);
                return false;
            }
            if (n == 1 && !BichThuyHubRuntime.complete(scene, 2, 2, 2) && VqsvSourceOps.sourceCanRemoveItem(scene, 8, 3)) {
                scene.consumeActorActivation();
                this.event = new SideTaskCompletion(16, 2, 2, 2, BichThuySideTaskData.S2_R2_G2, 8, 3, 5, 5, false);
                return false;
            }
        }
        if (BichThuyHubRuntime.tryTransition(scene, 0, 0, 2, 1, 11)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 0, 0, 2, 1, 11) || this.tryAmbient(scene);
    }

    private boolean tickScene2Room3(VqsvGameRuntime.Scene scene) {
        if (this.tryChests(scene, new int[]{1, 2, 8, 9}, new int[]{1, 1, 1, 1}, new int[]{7, 5, 1, 8})) {
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 5, 1, 2, 1, 12)) {
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 3, 0) && BichThuyHubRuntime.complete(scene, 11, 14, 0) && scene.playerIntersectsSourceRect(32, 337, 96, 32)) {
            this.event = new Ws3Event(5);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 3, 0, 2, 4, 5) || BichThuyHubRuntime.tryTransition(scene, 4, 2, 2, 5, 0)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 5, 1, 2, 1, 12) || BichThuyHubRuntime.tryTransition(scene, 3, 0, 2, 4, 5) || BichThuyHubRuntime.tryTransition(scene, 4, 2, 2, 5, 0) || this.tryAmbient(scene);
    }

    private boolean tickScene2Room4(VqsvGameRuntime.Scene scene) {
        if (this.tryChests(scene, new int[]{0}, new int[]{1}, new int[]{2})) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(160, 96, 64, 32);
        if (!bl) {
            this.room4RareTriggerLatched = false;
        }
        if (bl && !this.room4RareTriggerLatched) {
            this.room4RareTriggerLatched = true;
            this.event = new Ws3Event(6);
            return false;
        }
        if (scene.actorActivationRequested(8) && !BichThuyHubRuntime.complete(scene, 2, 4, 1)) {
            scene.consumeActorActivation();
            this.event = new Ws3Event(7);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 5, 2, 2, 3, 3)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 5, 2, 2, 3, 3) || this.tryAmbient(scene);
    }

    private boolean tickScene2Room5(VqsvGameRuntime.Scene scene) {
        if (!BichThuyHubRuntime.complete(scene, 2, 5, 2) && BichThuyHubRuntime.complete(scene, 2, 1, 9)) {
            this.event = new Ws3Event(10);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 5, 0) && BichThuyHubRuntime.complete(scene, 2, 5, 2) && scene.playerIntersectsSourceRect(16, 176, 64, 16)) {
            this.event = new Ws3Event(8);
            return false;
        }
        if (scene.actorActivationRequested(15) && !BichThuyHubRuntime.complete(scene, 2, 5, 1)) {
            scene.consumeActorActivation();
            this.event = new Ws3Event(9);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 0, 0, 2, 3, 4) || BichThuyHubRuntime.tryTransition(scene, 1, 2, 2, 6, 1) || BichThuyHubRuntime.tryTransition(scene, 11, 0, 11, 14, 6)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 0, 0, 2, 3, 4) || BichThuyHubRuntime.tryTransition(scene, 1, 2, 2, 6, 1) || BichThuyHubRuntime.tryTransition(scene, 11, 0, 11, 14, 6) || this.tryAmbient(scene);
    }

    private boolean tickScene2Room6(VqsvGameRuntime.Scene scene) {
        if (this.tryChests(scene, new int[]{3, 4}, new int[]{1, 2}, new int[]{5, 4})) {
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 6, 3) && BichThuyHubRuntime.complete(scene, 11, 9, 2)) {
            scene.session.story.eventState.op23MarkEventComplete(2, 6, 2);
            scene.session.story.eventState.op14CompleteEvent(2, 6, 3);
        }
        if (!BichThuyHubRuntime.complete(scene, 2, 6, 2) && scene.playerIntersectsSourceRect(80, 288, 80, 32)) {
            this.event = new Ws3Event(13);
            return false;
        }
        if (scene.actorActivationRequested(23) && !BichThuyHubRuntime.complete(scene, 2, 6, 0)) {
            scene.consumeActorActivation();
            this.event = new Ws3Event(11);
            return false;
        }
        if (scene.actorActivationRequested(25) && !BichThuyHubRuntime.complete(scene, 2, 6, 1)) {
            scene.consumeActorActivation();
            this.event = new Ws3Event(12);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 1, 0, 2, 5, 1) || BichThuyHubRuntime.tryTransition(scene, 2, 2, 2, 7, 0)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 1, 0, 2, 5, 1) || BichThuyHubRuntime.tryTransition(scene, 2, 2, 2, 7, 0) || this.tryAmbient(scene);
    }

    private boolean tickScene2Room7(VqsvGameRuntime.Scene scene) {
        int[] nArray = new int[]{41, 43, 45};
        int[] nArray2 = new int[]{0, 1, 2};
        int[] nArray3 = new int[]{14, 15, 16};
        for (int i = 0; i < nArray.length; ++i) {
            if (!scene.actorActivationRequested(nArray[i]) || BichThuyHubRuntime.complete(scene, 2, 7, nArray2[i])) continue;
            scene.consumeActorActivation();
            BichThuyHubRuntime.prepareRoom7TrainerPresentation(scene, nArray[i]);
            this.event = new Ws3Event(nArray3[i]);
            return false;
        }
        if (this.xhtC1.tryHandleRoom7Boundary(scene)) {
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 0, 0, 2, 6, 2) || BichThuyHubRuntime.tryTransition(scene, 15, 2, 3, 0, 12)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 0, 0, 2, 6, 2) || BichThuyHubRuntime.tryTransition(scene, 15, 2, 3, 0, 12) || this.xhtC1.tryHandleRoom7Boundary(scene) || this.tryAmbient(scene);
    }

    private boolean tickScene9Room0(VqsvGameRuntime.Scene scene) {
        if (this.tryChests(scene, new int[]{19}, new int[]{1}, new int[]{2})) {
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 9, 0, 0) && BichThuyHubRuntime.complete(scene, 2, 1, 5)) {
            this.event = new Ws3Event(17);
            return false;
        }
        int[][] nArrayArray = new int[][]{{1, 160, 320, 80, 32}, {2, 0, 288, 80, 16}, {3, 94, 98, 48, 32}};
        int[] nArray = new int[]{18, 19, 20};
        for (int i = 0; i < nArrayArray.length; ++i) {
            int n = nArrayArray[i][0];
            if (scene.sourceLeafRideActor >= 0 || BichThuyHubRuntime.complete(scene, 9, 0, n) || !BichThuyHubRuntime.complete(scene, 9, 0, n - 1) || !scene.playerIntersectsSourceRect(nArrayArray[i][1], nArrayArray[i][2], nArrayArray[i][3], nArrayArray[i][4])) continue;
            this.event = new Ws3Event(nArray[i]);
            return false;
        }
        if (scene.actorActivationRequested(21) && BichThuyHubRuntime.complete(scene, 9, 0, 3) && !BichThuyHubRuntime.complete(scene, 9, 0, 5)) {
            scene.consumeActorActivation();
            this.event = new Ws3Event(22);
            return false;
        }
        if (scene.actorActivationRequested(21) && BichThuyHubRuntime.complete(scene, 9, 0, 5) && !BichThuyHubRuntime.complete(scene, 9, 0, 4)) {
            scene.consumeActorActivation();
            this.event = new Ws3Event(21);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 23, 2, 2, 1, 29)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 23, 2, 2, 1, 29) || this.tryAmbient(scene);
    }

    static boolean resetGymLotusForBattleLoss(VqsvGameRuntime.Scene scene) {
        return BichThuyHubRuntime.resetGymLotusToCanonical(scene, "pre-recovery");
    }

    static boolean resetGymLotusForRoomEntry(VqsvGameRuntime.Scene scene) {
        return BichThuyHubRuntime.resetGymLotusToCanonical(scene, "room-entry");
    }

    private static boolean resetGymLotusToCanonical(VqsvGameRuntime.Scene scene, String string) {
        if (scene.session.world.currentSceneId != 9 || scene.session.world.currentRoomIndex != 0) {
            return false;
        }
        VqsvFreeWorldRuntime.resetSourceLeafActorsToCanonical(scene, 15, 16, 17, 18);
        scene.session.story.trace().add("PORTED source WS-3 scene9 room0 lotus reset reason=" + string + " actors=[15,16,17,18]");
        return true;
    }

    private boolean tickScene11Room14(VqsvGameRuntime.Scene scene) {
        if (!BichThuyHubRuntime.complete(scene, 11, 14, 0) && BichThuyHubRuntime.complete(scene, 2, 5, 0)) {
            this.event = new Ws3Event(23);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 6, 2, 2, 5, 11)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 6, 2, 2, 5, 11) || this.tryAmbient(scene);
    }

    private boolean tickScene11Room8(VqsvGameRuntime.Scene scene) {
        if (!BichThuyHubRuntime.complete(scene, 11, 8, 0) && BichThuyHubRuntime.complete(scene, 2, 1, 2) && scene.playerIntersectsSourceRect(80, 273, 48, 16)) {
            this.event = new CoreEvent(8);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 11, 8, 1) && BichThuyHubRuntime.complete(scene, 11, 8, 0)) {
            this.event = new CoreEvent(9);
            return false;
        }
        if (this.tryRoom8Service(scene) || BichThuyHubRuntime.tryTransition(scene, 0, 2, 2, 1, 9)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return this.tryRoom8Service(scene) || BichThuyHubRuntime.tryTransition(scene, 0, 2, 2, 1, 9) || this.tryAmbient(scene);
    }

    private boolean tickScene11Room9(VqsvGameRuntime.Scene scene) {
        if (!BichThuyHubRuntime.complete(scene, 11, 9, 0) && BichThuyHubRuntime.complete(scene, 2, 1, 1)) {
            this.event = new CoreEvent(7);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 11, 9, 1) && BichThuyHubRuntime.complete(scene, 2, 2, 0) && scene.actorActivationRequested(8)) {
            scene.consumeActorActivation();
            this.event = new CoreEvent(11);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 11, 9, 2) && BichThuyHubRuntime.complete(scene, 2, 1, 10)) {
            this.event = new Ws3Event(24);
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 11, 9, 3) && BichThuyHubRuntime.complete(scene, 11, 9, 0)) {
            this.event = new Room9Group3SavePrompt();
            return false;
        }
        if (!BichThuyHubRuntime.complete(scene, 11, 9, 4) && BichThuyHubRuntime.complete(scene, 11, 9, 0) && scene.playerIntersectsSourceRect(80, 288, 32, 32)) {
            this.event = new CoreEvent(13);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 7, 2, 2, 1, 8)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 7, 2, 2, 1, 8) || this.tryAmbient(scene);
    }

    private boolean tickScene11Room10(VqsvGameRuntime.Scene scene) {
        if (scene.actorActivationRequested(7) && scene.sourceBranchTaskStatus(13) < 0 && !BichThuyHubRuntime.complete(scene, 11, 10, 0)) {
            scene.consumeActorActivation();
            this.event = new SideTaskOffer(13, 11, 10, 0, BichThuySideTaskData.S11_R10_G0, 3, 5, 8, 10, 0);
            return false;
        }
        if (BichThuyHubRuntime.tryTransition(scene, 0, 2, 2, 1, 7)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 0, 2, 2, 1, 7) || this.tryAmbient(scene);
    }

    private boolean tickScene11Room11(VqsvGameRuntime.Scene scene) {
        if (scene.actorActivationRequested(9)) {
            int n = scene.sourceBranchTaskStatus(11);
            if (n < 0 && !BichThuyHubRuntime.complete(scene, 11, 11, 0)) {
                scene.consumeActorActivation();
                this.event = new SideTaskOffer(11, 11, 11, 0, BichThuySideTaskData.S11_R11_G0, 6, 8, 10, 12, -1);
                return false;
            }
            if (n == 1 && !BichThuyHubRuntime.complete(scene, 11, 11, 1) && scene.sourcePetRecordObtained(6, 88)) {
                scene.consumeActorActivation();
                this.event = new SideTaskCompletion(11, 11, 11, 1, BichThuySideTaskData.S11_R11_G1, -1, 0, 4, 3, true);
                return false;
            }
        }
        if (BichThuyHubRuntime.tryTransition(scene, 0, 2, 2, 1, 6)) {
            return false;
        }
        if (this.tryAmbient(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return BichThuyHubRuntime.tryTransition(scene, 0, 2, 2, 1, 6) || this.tryAmbient(scene);
    }

    private boolean tryRoom1Transitions(VqsvGameRuntime.Scene scene) {
        return BichThuyHubRuntime.tryTransition(scene, 6, 0, 11, 11, 0) || BichThuyHubRuntime.tryTransition(scene, 7, 0, 11, 10, 0) || BichThuyHubRuntime.tryTransition(scene, 8, 0, 11, 9, 7) || BichThuyHubRuntime.tryTransition(scene, 9, 0, 11, 8, 0) || BichThuyHubRuntime.tryTransition(scene, 10, 0, 2, 0, 1) || BichThuyHubRuntime.tryTransition(scene, 11, 2, 2, 2, 0) || BichThuyHubRuntime.tryTransition(scene, 12, 3, 2, 3, 5);
    }

    private boolean tryRoom8Service(VqsvGameRuntime.Scene scene) {
        if (((VqsvPanelRuntime)scene.session.runtime.ui).visible) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, ROOM8_SHOP_SERVICES);
        if (blocking != null) {
            this.event = blocking;
            return true;
        }
        return false;
    }

    private boolean tryEliza(VqsvGameRuntime.Scene scene) {
        if (!scene.actorActivationRequested(73)) {
            return false;
        }
        int n = scene.sourceBranchTaskStatus(1);
        int n2 = scene.sourceBranchTaskStatus(2);
        WorldEventEngine.ElizaOutcome elizaOutcome = EVENT_ENGINE.evaluateEliza(new WorldEventEngine.ElizaInput(true, n, n2, BichThuyHubRuntime.complete(scene, 2, 1, 6), BichThuyHubRuntime.complete(scene, 2, 1, 7), n == 1 && scene.sourcePetRecordObtained(4, 68)));
        switch (elizaOutcome.command) {
            case COMPLETE_GROUP6: {
                scene.consumeActorActivation();
                this.elizaEvent = Scene2Room1Group6ElizaScript.startCompletion(scene);
                return true;
            }
            case START_GROUP7: {
                scene.consumeActorActivation();
                this.elizaEvent = Scene2Room1Group6ElizaScript.startTask2Interaction(scene);
                return true;
            }
            case OBJECTIVE_MISSING: {
                scene.sourceRefreshBqTaskMarkers();
                return this.tryAmbient(scene);
            }
            case PENDING: {
                return this.tryAmbient(scene);
            }
        }
        return false;
    }

    private boolean tryChests(VqsvGameRuntime.Scene scene, int[] nArray, int[] nArray2, int[] nArray3) {
        if (nArray.length != nArray2.length || nArray.length != nArray3.length) {
            throw new IllegalArgumentException("Chest actor/reward matrix length mismatch");
        }
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, nArray);
        for (int i = 0; i < nArray.length; ++i) {
            Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, nArray[i], nArray2[i], nArray3[i]);
            if (blocking == null) continue;
            this.event = blocking;
            return true;
        }
        return false;
    }

    private boolean tryAmbient(VqsvGameRuntime.Scene scene) {
        if (((VqsvPanelRuntime)scene.session.runtime.ui).visible) {
            return false;
        }
        if (BichThuyHubRuntime.isPetBankExpansionEnvoy(scene, 62) && scene.actorActivationRequested(62)) {
            this.event = VqsvSourceNpcDispatchFlow.firstRequested(scene, VqsvSourceNpcDispatchFlow.directService(62, VqsvSourceNpcDispatchFlow.Continuation.CONVENIENCE_SHOP));
            return this.event != null;
        }
        for (BichThuyAmbientData.Entry entry : BichThuyAmbientData.room(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex)) {
            if (!scene.actorActivationRequested(entry.actorId)) continue;
            this.event = new AmbientFlow(entry);
            return true;
        }
        return false;
    }

    static boolean isPetBankExpansionEnvoy(VqsvGameRuntime.Scene scene, int n) {
        return scene != null && scene.session.world.currentSceneId == 2 && scene.session.world.currentRoomIndex == 1 && n == 62;
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateInactive(n, n2, n3);
    }

    private static void prepareRoom7TrainerPresentation(VqsvGameRuntime.Scene scene, int n) {
        Actor actor;
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (actor == null || actor.spriteIndex > 85) {
            return;
        }
        actor.direction = BichThuyHubRuntime.oppositeDirection(scene.player.direction);
        actor.applyMode(0);
        scene.session.story.trace().add("PORTED source scene2 room7 trainer actor=" + n + " faces player before op4 direction=" + actor.direction);
    }

    private static int oppositeDirection(int n) {
        switch (n) {
            case 0: {
                return 2;
            }
            case 2: {
                return 0;
            }
            case 3: {
                return 1;
            }
            case 1: {
                return 3;
            }
        }
        return n;
    }

    private static void setVisible(VqsvGameRuntime.Scene scene, boolean bl, int[] nArray, int[] nArray2) {
        for (int i = 0; i < nArray.length; ++i) {
            Actor actor;
            int n = nArray[i];
            Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
            if (actor == null) continue;
            actor.visible = bl;
            if (i >= nArray2.length) continue;
            actor.direction = nArray2[i];
            actor.applyMode(0);
        }
    }

    private static void setActorPresentation(VqsvGameRuntime.Scene scene, int[] nArray, int[] nArray2, int[] nArray3) {
        for (int i = 0; i < nArray.length; ++i) {
            Actor actor;
            int n = nArray[i];
            Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
            if (actor == null) continue;
            actor.visible = true;
            actor.direction = nArray2[Math.min(i, nArray2.length - 1)];
            actor.applyMode(nArray3[Math.min(i, nArray3.length - 1)]);
        }
    }

    private static void forceRoom(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        scene.markWorldTransition(n, n2, n3);
        scene.loadWorldRoom(n, n2, scene.player.x, scene.player.y);
        scene.placePlayerAtTransitionActorApprox(n3, 16);
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source WS-2 forced opcode6 scene=" + n + " room=" + n2 + " actor=" + n3);
    }

    private static void forceRoomAtSourcePosition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        scene.markWorldTransition(n, n2, -1);
        scene.loadWorldRoom(n, n2, n3, n4);
        scene.setPlayerPositionApprox(n3, n4);
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source WS-2 forced opcode6 scene=" + n + " room=" + n2 + " actor=-1 position=[" + n3 + "," + n4 + "]");
    }

    private static void setPlayerPositionFromSourceOp8(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.session.world.playerX = n;
        scene.session.world.playerY = n2;
        scene.player.x = n;
        scene.player.y = n2;
        scene.player.applyMode(0);
        scene.player.visible = true;
        scene.session.story.trace().add("PORTED source WS-2 op8 player position=[" + n + "," + n2 + "] camera unchanged");
    }

    private static final class CoreEvent
    implements Blocking {
        static final int ROOM0_GROUP3 = 0;
        static final int ROOM0_GROUP0 = 1;
        static final int ROOM0_GROUP2 = 2;
        static final int ROOM0_GROUP1 = 3;
        static final int ROOM1_GROUP0 = 4;
        static final int ROOM1_GROUP1 = 5;
        static final int ROOM1_GROUP2 = 6;
        static final int ROOM9_GROUP0 = 7;
        static final int ROOM8_GROUP0 = 8;
        static final int ROOM8_GROUP1 = 9;
        static final int ROOM2_GROUP0 = 10;
        static final int ROOM9_GROUP1 = 11;
        static final int ROOM1_GROUP3_GYM_GUARD = 12;
        static final int ROOM9_GROUP4_EVOLUTION = 13;
        private final int kind;
        private int phase;
        private Blocking wait;
        private BattleRequest battleRequest;
        private BattleRuntimeAdapter battle;
        private boolean playerStopped;

        CoreEvent(int n) {
            this.kind = n;
        }

        CoreEvent(int n, int n2) {
            this.kind = n;
            this.phase = Math.max(0, n2);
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
            if (!this.playerStopped) {
                this.playerStopped = true;
                scene.stopPlayerForSourceEvent();
            }
            switch (this.kind) {
                case 0: {
                    return this.simple(scene, BichThuyStoryData.S2_R0_G3, 2, 0, 3);
                }
                case 1: {
                    return this.room0Group0(scene);
                }
                case 2: {
                    return this.room0Group2(scene);
                }
                case 3: {
                    return this.room0Group1(scene);
                }
                case 4: {
                    return this.room1Group0(scene);
                }
                case 5: {
                    return this.room1Group1(scene);
                }
                case 6: {
                    return this.room1Group2(scene);
                }
                case 7: {
                    return this.room9Group0(scene);
                }
                case 8: {
                    return this.room8Group0(scene);
                }
                case 9: {
                    return this.room8Group1(scene);
                }
                case 10: {
                    return this.room2Group0(scene);
                }
                case 11: {
                    return this.room9Group1(scene);
                }
                case 12: {
                    return this.room1Group3GymGuard(scene);
                }
                case 13: {
                    return this.room9Group4Evolution(scene);
                }
            }
            return true;
        }

        private boolean simple(VqsvGameRuntime.Scene scene, BichThuyStoryData.Line[] lineArray, int n, int n2, int n3) {
            if (this.phase == 0) {
                this.wait = new Lines(lineArray, Integer.MIN_VALUE, Integer.MAX_VALUE);
                return false;
            }
            scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
            CoreEvent.traceComplete(scene, n, n2, n3);
            return true;
        }

        private boolean room0Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 6);
                    return false;
                }
                case 1: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    return false;
                }
                case 2: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G0, 4, 4);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 1, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G0, 7, 8);
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new PlayerAction(0, 0);
                    return false;
                }
                case 8: {
                    this.wait = new CameraPan(10, 4);
                    return false;
                }
                case 9: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{10}, new int[]{2});
                    ++this.phase;
                    return false;
                }
                case 10: {
                    this.wait = new TimedAction(new int[]{10}, new int[]{3}, new int[]{8}, new int[]{7});
                    return false;
                }
                case 11: {
                    this.wait = new ActionSet(new int[]{10}, new int[]{1}, new int[]{0});
                    return false;
                }
                case 12: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{11}, new int[]{2});
                    ++this.phase;
                    return false;
                }
                case 13: {
                    this.wait = new TimedAction(new int[]{11}, new int[]{2}, new int[]{4}, new int[]{6});
                    return false;
                }
                case 14: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{11, 12}, new int[]{3, 3});
                    ++this.phase;
                    return false;
                }
                case 15: {
                    this.wait = new ActionSet(new int[]{11, 12}, new int[]{3, 3}, new int[]{0, 0});
                    return false;
                }
                case 16: {
                    this.wait = new TimedAction(new int[]{10, 11, 12}, new int[]{3, 3, 3}, new int[]{4, 8, 8}, new int[]{10, 7, 7});
                    return false;
                }
                case 17: {
                    scene.op5ActorEffect(1, 10, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 19: {
                    this.wait = new ActionSet(new int[]{10}, new int[]{1}, new int[]{0});
                    return false;
                }
                case 20: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G0, 23, 23);
                    return false;
                }
                case 21: {
                    scene.setCameraCenter(scene.player.x, scene.player.y);
                    ++this.phase;
                    return false;
                }
                case 22: {
                    CoreEvent.commitSourceActorStates(scene, 10, 11, 12);
                    ++this.phase;
                    return false;
                }
                case 23: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G0, 26, 26);
                    return false;
                }
                case 24: {
                    scene.sourceSetMainTaskProgress(3, "source WS-2 scene2 room0 group0 op45 record=27");
                    ++this.phase;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(2, 0, 0);
            CoreEvent.traceComplete(scene, 2, 0, 0);
            return true;
        }

        private boolean room0Group2(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("WS-2 scene2 room0 group2", 19, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 110, 300);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new PlayerAction(0, 3);
                    return false;
                }
                case 3: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{10, 11, 12}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{16, 17, 18}, new int[]{1, 1, 3});
                    ++this.phase;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(2, 0, 2);
            CoreEvent.traceComplete(scene, 2, 0, 2);
            return true;
        }

        private boolean room0Group1(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("WS-2 scene2 room0 group1", 20, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G1, Integer.MIN_VALUE, 2);
                    return false;
                }
                case 2: {
                    if (!scene.session.progression.storyRetryCheckpoint.matches("story:s2:r0:g1:harry-rescue")) {
                        StoryRetryService.armHarry(scene, VqsvBattleEventDescriptor.SCENE2_ROOM0_GROUP1_SOLDIERS.companionRoster());
                    }
                    scene.session.progression.storyRetryCheckpoint.beginBattle();
                    this.battleRequest = VqsvBattleEventDescriptor.SCENE2_ROOM0_GROUP1_SOLDIERS.storyRetryRequest(scene, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 4: {
                    VqsvBattleEventDescriptor.SCENE2_ROOM0_GROUP1_SOLDIERS.consumeOp47(scene);
                    this.wait = scene.op17Item(0, 1, 2);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G1, 8, 12);
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(0, 0, 1, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Delay(10);
                    return false;
                }
                case 8: {
                    this.wait = new ActionSet(new int[]{18}, new int[]{0}, new int[]{0});
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G1, 16, 16);
                    return false;
                }
                case 10: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 11: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 12: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G1, 19, 19);
                    return false;
                }
                case 13: {
                    this.wait = new PlayerAction(0, 1);
                    return false;
                }
                case 14: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{14, 15}, new int[]{3, 3});
                    ++this.phase;
                    return false;
                }
                case 15: {
                    this.wait = new Lines(BichThuyStoryData.S2_R0_G1, 22, 23);
                    return false;
                }
                case 16: {
                    this.wait = scene.op9SourceEffect("WS-2 scene2 room0 group1", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 17: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{14, 15}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    scene.op56ActorVisibility(1, new int[]{16, 17, 18}, new int[]{0, 0, 0});
                    ++this.phase;
                    return false;
                }
                case 19: {
                    scene.prepareTransition(231, 161, 240, 320, 0);
                    ++this.phase;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(2, 0, 1);
            CoreEvent.traceComplete(scene, 2, 0, 1);
            BichThuyHubRuntime.forceRoomAtSourcePosition(scene, 2, 1, 231, 161);
            StoryRetryService.commitHarry(scene);
            return true;
        }

        private boolean room1Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{30, 49}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{32, 33, 34, 35, 36, 37, 38, 39, 45, 46, 47, 31, 40, 41, 42, 43, 50, 51, 44, 53}, new int[]{0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 0, 3});
                    ++this.phase;
                    return false;
                }
                case 2: {
                    scene.op56ActorVisibility(0, new int[]{30, 31, 48, 49, 52, 65, 66, 68}, new int[]{0, 1, 1, 0, 0, 0, 2, 0});
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("WS-2 scene2 room1 group0 entry", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 5, 6);
                    return false;
                }
                case 5: {
                    this.wait = new SourceOpcode7Action(7, new int[]{53}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 6: {
                    this.wait = new TimedAction(new int[]{53}, new int[]{2}, new int[]{8}, new int[]{22});
                    return false;
                }
                case 7: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{53}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 11, 11);
                    return false;
                }
                case 10: {
                    this.wait = new SourceOpcode7Action(12, new int[]{-1}, new int[]{0}, new int[]{3});
                    return false;
                }
                case 11: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 13, 13);
                    return false;
                }
                case 12: {
                    this.wait = new SourceOpcode7Action(14, new int[]{32}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 13: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 15, 15);
                    return false;
                }
                case 14: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 15: {
                    scene.op5ActorEffect(1, 32, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 16: {
                    this.wait = new SourceOpcode7Action(18, new int[]{32, 36, 37}, new int[]{0, 0, 0}, new int[]{3, 3, 3});
                    return false;
                }
                case 17: {
                    this.wait = new SourceActorCameraPan(36, 8);
                    return false;
                }
                case 18: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 20, 21);
                    return false;
                }
                case 19: {
                    scene.op5ActorEffect(0, 37, 8, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 20: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 21: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 24, 24);
                    return false;
                }
                case 22: {
                    this.wait = new SourceOpcode7Action(25, new int[]{36, 37}, new int[]{0, 0}, new int[]{1, 1});
                    return false;
                }
                case 23: {
                    this.wait = new SourcePlayerCameraPan(10);
                    return false;
                }
                case 24: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 27, 32);
                    return false;
                }
                case 25: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{54, 55, 56, 57, 58, 59}, new int[]{0, 0, 0, 0, 0, 0});
                    ++this.phase;
                    return false;
                }
                case 26: {
                    this.wait = new SourceActorCameraPan(57, 10);
                    return false;
                }
                case 27: {
                    this.wait = new TimedAction(new int[]{54, 55, 56, 57, 58, 59}, new int[]{0, 0, 0, 0, 0, 0}, new int[]{4, 4, 4, 4, 4, 4}, new int[]{33, 33, 33, 33, 33, 33});
                    return false;
                }
                case 28: {
                    this.wait = new SourceOpcode7Action(36, new int[]{54, 55, 56, 58, 59, 57}, new int[]{0, 0, 0, 0, 0, 0}, new int[]{3, 3, 3, 3, 3, 3});
                    return false;
                }
                case 29: {
                    this.wait = new TimedAction(new int[]{57}, new int[]{3}, new int[]{4}, new int[]{13});
                    return false;
                }
                case 30: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 38, 39);
                    return false;
                }
                case 31: {
                    this.wait = new SourceOpcode7Action(40, new int[]{57}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 32: {
                    scene.op5ActorEffect(1, 57, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 33: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 34: {
                    this.wait = new SourceOpcode7Action(43, new int[]{-1}, new int[]{0}, new int[]{0});
                    return false;
                }
                case 35: {
                    this.wait = new SourceOpcode7Action(44, new int[]{32}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 36: {
                    scene.op5ActorEffect(0, -1, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 37: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 38: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 47, 50);
                    return false;
                }
                case 39: {
                    this.wait = new TimedAction(new int[]{57}, new int[]{3}, new int[]{4}, new int[]{9});
                    return false;
                }
                case 40: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 52, 56);
                    return false;
                }
                case 41: {
                    this.wait = new SourceOpcode7Action(57, new int[]{57}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 42: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 58, 58);
                    return false;
                }
                case 43: {
                    this.wait = new SourceActorCameraPan(56, 10);
                    return false;
                }
                case 44: {
                    this.wait = new TimedAction(new int[]{56}, new int[]{3}, new int[]{4}, new int[]{7});
                    return false;
                }
                case 45: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 61, 62);
                    return false;
                }
                case 46: {
                    this.wait = new TimedAction(new int[]{57}, new int[]{3}, new int[]{4}, new int[]{6});
                    return false;
                }
                case 47: {
                    this.wait = new SourceOpcode7Action(64, new int[]{57}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 48: {
                    this.wait = new TimedAction(new int[]{56}, new int[]{3}, new int[]{4}, new int[]{19});
                    return false;
                }
                case 49: {
                    this.wait = new SourceOpcode7Action(66, new int[]{56}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 50: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 51: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 68, 68);
                    return false;
                }
                case 52: {
                    scene.op5ActorEffect(0, 0, 3, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 53: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 54: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G0, 71, 81);
                    return false;
                }
                case 55: {
                    this.wait = scene.op9SourceEffect("WS-2 scene2 room1 group0 closeout", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 56: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 174, 207);
                    ++this.phase;
                    return false;
                }
                case 57: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{54, 55, 56, 58}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 58: {
                    this.wait = new Path(new int[]{53, 57, 59}, new int[][]{{271}, {231}, {216}}, new int[][]{{204}, {177}, {203}});
                    return false;
                }
                case 59: {
                    this.wait = new SourceOpcode7Action(86, new int[]{-1}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 60: {
                    this.wait = new SourceOpcode7Action(87, new int[]{53, 57, 59}, new int[]{0, 0, 0}, new int[]{3, 0, 3});
                    return false;
                }
                case 61: {
                    scene.stopCameraFollow();
                    scene.setCameraCenter(scene.player.x, scene.player.y);
                    ++this.phase;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(2, 1, 0);
            CoreEvent.traceComplete(scene, 2, 1, 0);
            return true;
        }

        private static void commitSourceActorStates(VqsvGameRuntime.Scene scene, int ... nArray) {
            for (int n : nArray) {
                Actor actor;
                Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
                if (actor == null) continue;
                scene.session.story.trace().add("PORTED source WS-2 op82 actor state committed id=" + n + " position=[" + actor.x + "," + actor.y + "] direction=" + actor.direction + " visible=" + actor.visible);
            }
        }

        private boolean room1Group1(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{53}, new int[]{3});
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("WS-2 scene2 room1 group1 entry", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    return this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE2_ROOM1_GROUP1_PAYAQI);
                }
                case 3: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 4: {
                    VqsvBattleEventDescriptor.SCENE2_ROOM1_GROUP1_PAYAQI.consumeOp47(scene);
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 7, 7);
                    return false;
                }
                case 5: {
                    this.wait = scene.op31CurrencyReward(0, 0, 200);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 6: {
                    this.wait = scene.op17Item(0, 2, 1);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 10, 10);
                    return false;
                }
                case 8: {
                    this.wait = new TimedAction(new int[]{59}, new int[]{0}, new int[]{4}, new int[]{2});
                    return false;
                }
                case 9: {
                    this.wait = new TimedAction(new int[]{53, 59}, new int[]{3, 1}, new int[]{4, 4}, new int[]{14, 10});
                    return false;
                }
                case 10: {
                    this.wait = new SourceOpcode7Action(13, new int[]{59}, new int[]{0}, new int[]{3});
                    return false;
                }
                case 11: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 14, 14);
                    return false;
                }
                case 12: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{85}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 13: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 14: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{85}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 15: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{86}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 16: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 17: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{86}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 21, 22);
                    return false;
                }
                case 19: {
                    this.wait = new SourceOpcode7Action(23, new int[]{53}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 20: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 24, 24);
                    return false;
                }
                case 21: {
                    this.wait = new SourceActorCameraPan(57, 10);
                    return false;
                }
                case 22: {
                    scene.op5ActorEffect(1, 57, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 23: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 24: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 28, 28);
                    return false;
                }
                case 25: {
                    this.wait = new TimedAction(new int[]{57}, new int[]{0}, new int[]{4}, new int[]{6});
                    return false;
                }
                case 26: {
                    this.wait = new TimedAction(new int[]{53, 57}, new int[]{1, 1}, new int[]{4, 4}, new int[]{15, 15});
                    return false;
                }
                case 27: {
                    this.wait = new TimedAction(new int[]{53, 57}, new int[]{2, 2}, new int[]{4, 4}, new int[]{4, 4});
                    return false;
                }
                case 28: {
                    this.wait = new TimedAction(new int[]{53, 57}, new int[]{2, 2}, new int[]{4, 4}, new int[]{39, 39});
                    return false;
                }
                case 29: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{53, 57, 38}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 30: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{61}, new int[]{1});
                    ++this.phase;
                    return false;
                }
                case 31: {
                    this.wait = new SourcePlayerCameraPan(10);
                    return false;
                }
                case 32: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 36, 39);
                    return false;
                }
                case 33: {
                    this.wait = new SourceOpcode7Action(40, new int[]{-1}, new int[]{0}, new int[]{3});
                    return false;
                }
                case 34: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G1, 41, 42);
                    return false;
                }
                case 35: {
                    this.wait = scene.op9SourceEffect("WS-2 scene2 room1 group1 closeout", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 36: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{32, 33, 34, 35, 36, 37, 38, 39, 45, 46, 47, 31, 40, 41, 42, 43, 50, 51, 44, 53}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 37: {
                    scene.prepareTransition(160, 144, 240, 320, 2);
                    ++this.phase;
                    return false;
                }
                case 38: {
                    BichThuyHubRuntime.forceRoom(scene, 11, 9, 8);
                    ++this.phase;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(2, 1, 1);
            CoreEvent.traceComplete(scene, 2, 1, 1);
            return true;
        }

        private boolean room1Group2(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G2, 2, 2);
                    return false;
                }
                case 1: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new SourceOpcode7Action(4, new int[]{-1}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G2, 5, 11);
                    return false;
                }
                case 4: {
                    this.wait = scene.op31CurrencyReward(0, 1, 2);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BichThuyStoryData.S2_R1_G2, 13, 14);
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(2, 1, 2);
            CoreEvent.traceComplete(scene, 2, 1, 2);
            return true;
        }

        private boolean room9Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new SourceOpcode7Action(1, new int[]{-1}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("WS-2 scene11 room9 group0 entry", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    this.wait = new Lines(BichThuyStoryData.S11_R9_G0, 3, 21);
                    return false;
                }
                case 3: {
                    this.wait = scene.op18Material(0, 12, 2);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyStoryData.S11_R9_G0, 23, 25);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Lines(BichThuyStoryData.S11_R9_G0, 27, 28);
                    return false;
                }
                case 7: {
                    scene.op5ActorEffect(1, 8, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    this.wait = new Lines(BichThuyStoryData.S11_R9_G0, 30, 33);
                    return false;
                }
                case 9: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 10: {
                    this.wait = new Lines(BichThuyStoryData.S11_R9_G0, 35, 36);
                    return false;
                }
                case 11: {
                    this.wait = new Lines(BichThuyStoryData.S11_R9_G0, 37, 38);
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(11, 9, 0);
            CoreEvent.traceComplete(scene, 11, 9, 0);
            return true;
        }

        private boolean room8Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G0, 2, 2);
                    return false;
                }
                case 1: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 12);
                    return false;
                }
                case 2: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 4);
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G0, 5, 5);
                    return false;
                }
                case 4: {
                    scene.op39RefreshPets();
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G0, 7, 7);
                    return false;
                }
                case 6: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G0, 8, 8);
                    return false;
                }
                case 7: {
                    this.wait = scene.op10PlayerTimedAction(3, 4, 24);
                    return false;
                }
                case 8: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 28);
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G0, 11, 11);
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(11, 8, 0);
            CoreEvent.traceComplete(scene, 11, 8, 0);
            return true;
        }

        private boolean room8Group1(VqsvGameRuntime.Scene scene2) {
            switch (this.phase) {
                case 0: {
                    BichThuyHubRuntime.setVisible(scene2, true, new int[]{12}, new int[]{2});
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G1, 2, 2);
                    return false;
                }
                case 2: {
                    this.wait = new SourceOpcode7Action(3, new int[]{-1}, new int[]{0}, new int[]{0});
                    return false;
                }
                case 3: {
                    this.wait = scene2.op10PlayerTimedAction(0, 4, 24);
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G1, 5, 6);
                    return false;
                }
                case 5: {
                    this.wait = scene2.op31CurrencyReward(0, 1, 5);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 6: {
                    scene2.op5ActorEffect(0, 0, 14, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 8: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G1, 10, 12);
                    return false;
                }
                case 9: {
                    this.wait = scene2.op10PlayerTimedAction(2, 4, 24);
                    return false;
                }
                case 10: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G1, 14, 15);
                    return false;
                }
                case 11: {
                    ((VqsvPanelRuntime)scene2.session.runtime.ui).openSourceBichThuyHeldItemShopFromWorld(scene2, 10);
                    this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                    return false;
                }
                case 12: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G1, 17, 17);
                    return false;
                }
                case 13: {
                    scene2.openWorldPetstate();
                    this.wait = scene -> !scene.worldPetstateVisible;
                    return false;
                }
                case 14: {
                    this.wait = scene2.op10PlayerTimedAction(0, 4, 24);
                    return false;
                }
                case 15: {
                    this.wait = new Lines(BichThuyStoryData.S11_R8_G1, 20, 23);
                    return false;
                }
                case 16: {
                    BichThuyHubRuntime.setVisible(scene2, false, new int[]{12}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 17: {
                    scene2.sourceSetMainTaskProgress(5, "source WS-2 scene11 room8 group1 op45 record=25");
                    ++this.phase;
                    return false;
                }
            }
            scene2.session.story.eventState.op14CompleteEvent(11, 8, 1);
            CoreEvent.traceComplete(scene2, 11, 8, 1);
            return true;
        }

        private boolean room2Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room2 group0 capture", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 1: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 150, 224);
                    BichThuyHubRuntime.setActorPresentation(scene, new int[]{14}, new int[]{0}, new int[]{1});
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room2 group0 capture", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BichThuyStoryData.S2_R2_G0, 6, 7);
                    return false;
                }
                case 4: {
                    this.wait = scene.op17Item(0, 0, 1);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    return this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE2_ROOM2_GROUP0_CAPTURE);
                }
                case 6: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE2_ROOM2_GROUP0_CAPTURE.consumeOp47(scene);
                    if (scene.battleResultIndex > 1) {
                        scene.session.story.trace().add("PORTED source WS-3 scene2 room2 group0 non-success branch closes without op14 result=" + scene.battleResultIndex);
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 7: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{12}, new int[0]);
                    this.wait = new Lines(BichThuyStoryData.S2_R2_G0, 16, 16);
                    return false;
                }
                case 8: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{14}, new int[0]);
                    this.wait = new Lines(BichThuyStoryData.S2_R2_G0, 18, 19);
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(2, 2, 0);
            CoreEvent.traceComplete(scene, 2, 2, 0);
            return true;
        }

        private boolean room9Group1(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("WS-3 scene11 room9 group1 Abra plan", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 1: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 136, 144);
                    this.wait = new SourceOpcode7Action(4, new int[]{-1}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 2: {
                    BichThuyHubRuntime.setActorPresentation(scene, new int[]{9}, new int[]{2}, new int[]{0});
                    scene.session.story.trace().add("PORTED source WS-3 scene11 room9 group1 op82 actor state committed ids=[9]");
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("WS-3 scene11 room9 group1 Abra plan", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyStoryData.S11_R9_G1, 8, 13);
                    return false;
                }
                case 5: {
                    scene.session.story.eventState.op23MarkEventComplete(2, 1, 3);
                    ++this.phase;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(11, 9, 1);
            CoreEvent.traceComplete(scene, 11, 9, 1);
            return true;
        }

        private boolean room9Group4Evolution(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                this.wait = new Lines(BichThuyStoryData.S11_R9_G4, Integer.MIN_VALUE, 2);
                return false;
            }
            if (this.phase == 1) {
                scene.op5ActorEffect(0, 0, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(BichThuyStoryData.S11_R9_G4, 4, Integer.MAX_VALUE);
                return false;
            }
            scene.session.story.eventState.op14CompleteEvent(11, 9, 4);
            CoreEvent.traceComplete(scene, 11, 9, 4);
            return true;
        }

        private boolean room1Group3GymGuard(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                this.wait = new Lines(BichThuyStoryData.S2_R1_G3, Integer.MIN_VALUE, Integer.MAX_VALUE);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                return false;
            }
            scene.session.story.trace().add("PORTED source WS-2 scene2 room1 group3 repeatable gym guard; completion remains owned by [11,9,1]");
            return true;
        }

        private boolean prepareBattle(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            this.battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
            ++this.phase;
            return false;
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene) {
            if (this.battle == null) {
                this.battle = VqsvBattleRuntimeFactory.create(this.battleRequest);
                this.battleRequest = null;
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            return true;
        }

        private static void traceComplete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
            scene.session.story.trace().add("PORTED source WS-2 op14 complete [" + n + "," + n2 + "," + n3 + "]");
        }
    }

    private static final class Ws3Event
    implements Blocking {
        static final int ROOM1_GROUP4_BARRIER = 0;
        static final int ROOM1_GROUP5_DISTRACTION = 1;
        static final int ROOM1_GROUP9_AFTER_GYM = 2;
        static final int ROOM1_GROUP10_RETURN = 3;
        static final int ROOM1_GROUP11_BARRIER = 4;
        static final int ROOM3_GROUP0_RETURN = 5;
        static final int ROOM4_GROUP0_RARE = 6;
        static final int ROOM4_GROUP1_TRAINER = 7;
        static final int ROOM5_GROUP0_SOLDIERS = 8;
        static final int ROOM5_GROUP1_TRAINER = 9;
        static final int ROOM5_GROUP2_UNLOCK = 10;
        static final int ROOM6_GROUP0_TRAINER = 11;
        static final int ROOM6_GROUP1_TRAINER = 12;
        static final int ROOM6_GROUP2_BARRIER = 13;
        static final int ROOM7_GROUP0_TRAINER = 14;
        static final int ROOM7_GROUP1_TRAINER = 15;
        static final int ROOM7_GROUP2_TRAINER = 16;
        static final int GYM_GROUP0_RULES = 17;
        static final int GYM_GROUP1 = 18;
        static final int GYM_GROUP2 = 19;
        static final int GYM_GROUP3 = 20;
        static final int GYM_GROUP4_LEADER = 21;
        static final int GYM_GROUP5_INTRO = 22;
        static final int ROOM14_GROUP0_YAFEI = 23;
        static final int ROOM9_GROUP2_DEPARTURE = 24;
        private final int kind;
        private int phase;
        private Blocking wait;
        private BattleRequest battleRequest;
        private BattleRuntimeAdapter battle;
        private boolean nguyenMocRouteBattle;

        Ws3Event(int n) {
            this.kind = n;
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
            switch (this.kind) {
                case 0: {
                    return this.room1Group4Barrier(scene);
                }
                case 1: {
                    return this.room1Group5(scene);
                }
                case 2: {
                    return this.room1Group9(scene);
                }
                case 3: {
                    return this.room1Group10(scene);
                }
                case 4: {
                    return this.barrier(scene, BichThuyWs3StoryData.S2_R1_G11, 0, 4, 4);
                }
                case 5: {
                    return this.room3Group0(scene);
                }
                case 6: {
                    return this.rareEncounter(scene);
                }
                case 7: {
                    return this.trainer(scene, BichThuyWs3StoryData.S2_R4_G1, VqsvBattleEventDescriptor.SCENE2_ROOM4_GROUP1_KULUOLI, 2, 4, 1, 5, 2, -1);
                }
                case 8: {
                    return this.room5Group0(scene);
                }
                case 9: {
                    return this.trainer(scene, BichThuyWs3StoryData.S2_R5_G1, VqsvBattleEventDescriptor.SCENE2_ROOM5_GROUP1_LILIA, 2, 5, 1, 1, 2, -1);
                }
                case 10: {
                    return this.room5Group2(scene);
                }
                case 11: {
                    return this.trainer(scene, BichThuyWs3StoryData.S2_R6_G0, VqsvBattleEventDescriptor.SCENE2_ROOM6_GROUP0_BOEN, 2, 6, 0, 13, 1, -1);
                }
                case 12: {
                    return this.trainer(scene, BichThuyWs3StoryData.S2_R6_G1, VqsvBattleEventDescriptor.SCENE2_ROOM6_GROUP1_METERBENE, 2, 6, 1, 14, 1, -1);
                }
                case 13: {
                    return this.barrier(scene, BichThuyWs3StoryData.S2_R6_G2, 0, 4, 4);
                }
                case 14: {
                    return this.trainer(scene, BichThuyWs3StoryData.S2_R7_G0, VqsvBattleEventDescriptor.SCENE2_ROOM7_GROUP0_LANKA, 2, 7, 0, 8, 2, -1);
                }
                case 15: {
                    return this.trainer(scene, BichThuyWs3StoryData.S2_R7_G1, VqsvBattleEventDescriptor.SCENE2_ROOM7_GROUP1_ALI, 2, 7, 1, 2, 1, -1);
                }
                case 16: {
                    return this.trainer(scene, BichThuyWs3StoryData.S2_R7_G2, VqsvBattleEventDescriptor.SCENE2_ROOM7_GROUP2_ERIE, 2, 7, 2, 2, 2, -1);
                }
                case 17: {
                    return this.gymGroup0(scene);
                }
                case 18: {
                    return this.gymTrainer(scene, 1, BichThuyWs3StoryData.S9_R0_G1, VqsvBattleEventDescriptor.SCENE9_ROOM0_GROUP1_LARRY, 27);
                }
                case 19: {
                    return this.gymTrainer(scene, 2, BichThuyWs3StoryData.S9_R0_G2, VqsvBattleEventDescriptor.SCENE9_ROOM0_GROUP2_PASILI, 28);
                }
                case 20: {
                    return this.gymTrainer(scene, 3, BichThuyWs3StoryData.S9_R0_G3, VqsvBattleEventDescriptor.SCENE9_ROOM0_GROUP3_AIDA, 29);
                }
                case 21: {
                    return this.gymGroup4(scene);
                }
                case 22: {
                    return this.gymGroup5(scene);
                }
                case 23: {
                    return this.room14Group0(scene);
                }
                case 24: {
                    return this.room9Group2Departure(scene);
                }
            }
            return true;
        }

        private boolean simple(VqsvGameRuntime.Scene scene, BichThuyStoryData.Line[] lineArray, int n, int n2, int n3) {
            if (this.phase == 0) {
                this.wait = new Lines(lineArray, Integer.MIN_VALUE, Integer.MAX_VALUE);
                return false;
            }
            Ws3Event.completeEvent(scene, n, n2, n3);
            return true;
        }

        private boolean barrier(VqsvGameRuntime.Scene scene, BichThuyStoryData.Line[] lineArray, int n, int n2, int n3) {
            if (this.phase == 0) {
                this.wait = new Lines(lineArray, Integer.MIN_VALUE, Integer.MAX_VALUE);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(n, n2, n3);
                return false;
            }
            return true;
        }

        private boolean room9Group2Departure(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("BTC-C4 scene11 room9 group2 departure", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 1: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R9_G2, 2, 3);
                    return false;
                }
                case 2: {
                    scene.session.story.eventState.op23MarkEventComplete(2, 1, 3);
                    scene.session.story.trace().add("PORTED source scene11 room9 group2 record4 op23 complete [2,1,3]");
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R9_G2, 5, 6);
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 11, 9, 2);
            return true;
        }

        private boolean room1Group4Barrier(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                this.wait = new SourceOpcode7Action(2, new int[]{66, 65}, new int[]{0, 0}, new int[]{3, 3});
                return false;
            }
            if (this.phase == 1) {
                this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G4, Integer.MIN_VALUE, Integer.MAX_VALUE);
                return false;
            }
            if (this.phase == 2) {
                this.wait = scene.op10PlayerTimedAction(3, 4, 12);
                return false;
            }
            return true;
        }

        private boolean room1Group5(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room1 group5 distraction", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 1: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 152, 248);
                    this.wait = new SourceOpcode7Action(4, new int[]{-1}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 2: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{69, 70, 32, 35, 36, 37, 38, 39, 42, 41, 43}, new int[]{1, 3, 0, 0, 1, 1, 1, 1, 2, 2, 2});
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room1 group5 distraction", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G5, 7, 9);
                    return false;
                }
                case 5: {
                    this.wait = new SourceActorCameraPan(68, 10);
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(1, 49, 7, 0, 0);
                    scene.op5ActorEffect(1, 68, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new TimedAction(new int[]{68}, new int[]{0}, new int[]{4}, new int[]{14});
                    return false;
                }
                case 8: {
                    this.wait = new TimedAction(new int[]{68}, new int[]{1}, new int[]{4}, new int[]{16});
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G5, 15, 15);
                    return false;
                }
                case 10: {
                    this.wait = new SourceOpcode7Action(16, new int[]{69}, new int[]{0}, new int[]{3});
                    return false;
                }
                case 11: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G5, 17, 17);
                    return false;
                }
                case 12: {
                    this.wait = new SourceOpcode7Action(18, new int[]{69}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 13: {
                    this.wait = new TimedAction(new int[]{49}, new int[]{0}, new int[]{4}, new int[]{2});
                    return false;
                }
                case 14: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G5, 20, 20);
                    return false;
                }
                case 15: {
                    this.wait = new SourceOpcode7Action(21, new int[]{49}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 16: {
                    this.wait = new SourcePlayerCameraPan(0);
                    return false;
                }
                case 17: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G5, 23, 23);
                    return false;
                }
                case 18: {
                    scene.session.story.trace().add("PORTED source WS-3 scene2 room1 group5 op82 actor state committed ids=[69,70,32,35,36,37,38,39,42,41,43]");
                    ++this.phase;
                    return false;
                }
                case 19: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G5, 25, 25);
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 2, 1, 5);
            return true;
        }

        private boolean room1Group9(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{69, 70, 32, 35, 36, 37, 38, 39, 42, 41, 43}, new int[0]);
                    this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                    return false;
                }
                case 1: {
                    this.wait = new SourceOpcode7Action(3, new int[]{-1}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 2: {
                    BichThuyHubRuntime.setActorPresentation(scene, new int[]{72, 74}, new int[]{2, 2}, new int[]{1, 1});
                    ++this.phase;
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(1, 49, 7, 0, 0);
                    scene.op5ActorEffect(1, 68, 7, 0, 0);
                    scene.session.story.trace().add("PORTED source WS-3 scene2 room1 group9 op72 ids=[49,68] animations=[7,7]");
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G9, 6, 9);
                    return false;
                }
                case 5: {
                    scene.session.story.eventState.op77RetireEvent(2, 1, 3);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G9, 11, 11);
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 2, 1, 9);
            return true;
        }

        private boolean room1Group10(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    BichThuyHubRuntime.setActorPresentation(scene, new int[]{32, 33, 34, 35, 36, 37, 38, 39, 31, 40, 41, 42, 43, 44, 75, 76, 60}, new int[]{0, 0, 0, 0, 1, 1, 1, 1, 1, 2, 2, 2, 2, 0, 0, 0, 2}, new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1});
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{30, 31, 48, 49, 52, 65, 66, 68}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room1 group10 return", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 2: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G10, 4, 5);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(1, 39, 5, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G10, 7, 9);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(1, 60, 6, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G10, 11, 11);
                    return false;
                }
                case 7: {
                    scene.op5ActorEffect(0, 0, 8, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G10, 13, 17);
                    return false;
                }
                case 9: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 10: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G10, 19, 20);
                    return false;
                }
                case 11: {
                    scene.op5ActorEffect(0, 0, 1, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R1_G10, 22, 28);
                    return false;
                }
                case 13: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room1 group10 return", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 14: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{79, 80, 81, 82, 75, 83}, new int[]{0, 0, 0, 0, 0, 1});
                    ++this.phase;
                    return false;
                }
                case 15: {
                    scene.prepareTransition(136, 144, 240, 320, 2);
                    BichThuyHubRuntime.forceRoom(scene, 11, 9, 7);
                    ++this.phase;
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 2, 1, 10);
            return true;
        }

        private boolean room3Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    BichThuyHubRuntime.setActorPresentation(scene, new int[]{13, 15}, new int[]{0, 2}, new int[]{1, 1});
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R3_G0, 3, 4);
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room3 group0 return", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 3: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 80, 204);
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{15}, new int[0]);
                    BichThuyHubRuntime.setActorPresentation(scene, new int[]{14}, new int[]{2}, new int[]{1});
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room3 group0 return", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R3_G0, 10, 14);
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R3_G0, 16, 17);
                    return false;
                }
                case 8: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room3 group0 return", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 9: {
                    scene.prepareTransition(199, 188, 240, 320, 0);
                    BichThuyHubRuntime.forceRoom(scene, 2, 1, 2);
                    ++this.phase;
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 2, 3, 0);
            return true;
        }

        private boolean rareEncounter(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R4_G0, 1, 1);
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room4 group0", 19, 0, 0, 0, 0, 0);
                    return false;
                }
                case 2: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 196, 144);
                    this.wait = new SourceOpcode7Action(4, new int[]{-1}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room4 group0", 20, 0, 0, 0, 0, 0);
                    return false;
                }
                case 4: {
                    return this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE2_ROOM4_GROUP0_RARE);
                }
                case 5: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE2_ROOM4_GROUP0_RARE.consumeOp47(scene);
                    if (scene.battleResultIndex != 0) {
                        scene.session.story.trace().add("PORTED source WS-3 scene2 room4 group0 op42 close non-victory result=" + scene.battleResultIndex);
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R4_G0, 11, 11);
                    return false;
                }
            }
            scene.session.story.trace().add("PORTED source WS-3 scene2 room4 group0 op42 close repeatable trigger; no op14 state mutation");
            return true;
        }

        private boolean trainer(VqsvGameRuntime.Scene scene, BichThuyStoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n, int n2, int n3, int n4, int n5, int n6) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(lineArray, Integer.MIN_VALUE, 1);
                    return false;
                }
                case 1: {
                    return this.prepareBattle(scene, vqsvBattleEventDescriptor);
                }
                case 2: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 3: {
                    vqsvBattleEventDescriptor.consumeOp47(scene);
                    if (scene.battleResultIndex != 0) {
                        scene.session.story.trace().add("PORTED source trainer defeat keeps event active and grants no reward event=[" + n + "," + n2 + "," + n3 + "] result=" + scene.battleResultIndex);
                        return true;
                    }
                    this.wait = new Lines(lineArray, 5, Integer.MAX_VALUE);
                    return false;
                }
                case 4: {
                    this.wait = scene.op17Item(0, n4, n5);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
            }
            if (n6 >= 0) {
                BichThuyHubRuntime.setVisible(scene, false, new int[]{n6}, new int[0]);
            }
            Ws3Event.completeEvent(scene, n, n2, n3);
            return true;
        }

        private boolean room5Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room5 group0 soldiers", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 1: {
                    BichThuyHubRuntime.setPlayerPositionFromSourceOp8(scene, 48, 208);
                    this.wait = new SourceOpcode7Action(4, new int[]{-1}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("WS-3 scene2 room5 group0 soldiers", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R5_G0, 6, 7);
                    return false;
                }
                case 4: {
                    return this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE2_ROOM5_GROUP0_SOLDIERS);
                }
                case 5: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE2_ROOM5_GROUP0_SOLDIERS.consumeOp47(scene);
                    if (scene.battleResultIndex > 1) {
                        scene.session.story.trace().add("PORTED source WS-3 scene2 room5 group0 non-success branch closes without op14 result=" + scene.battleResultIndex);
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Lines(BichThuyWs3StoryData.S2_R5_G0, 12, 12);
                    return false;
                }
                case 7: {
                    this.wait = new TimedAction(new int[]{12, 13}, new int[]{0, 0}, new int[]{4, 4}, new int[]{8, 8});
                    return false;
                }
                case 8: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{12, 13}, new int[0]);
                    ++this.phase;
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 2, 5, 0);
            return true;
        }

        private boolean room5Group2(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                BichThuyHubRuntime.setVisible(scene, true, new int[]{12, 13}, new int[]{0, 0});
                scene.op5ActorEffect(0, 0, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 1) {
                this.wait = new Lines(BichThuyWs3StoryData.S2_R5_G2, 3, 4);
                return false;
            }
            Ws3Event.completeEvent(scene, 2, 5, 2);
            return true;
        }

        private boolean gymGroup0(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                BichThuyHubRuntime.setVisible(scene, true, new int[]{27, 28, 29}, new int[]{0, 0, 0});
                this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G0, Integer.MIN_VALUE, Integer.MAX_VALUE);
                return false;
            }
            if (this.phase == 1) {
                scene.session.story.eventState.op23MarkEventComplete(2, 1, 3);
                ++this.phase;
                return false;
            }
            Ws3Event.completeEvent(scene, 9, 0, 0);
            return true;
        }

        private boolean gymTrainer(VqsvGameRuntime.Scene scene, int n, BichThuyStoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n2) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(lineArray, 2, 2);
                    return false;
                }
                case 1: {
                    return this.prepareBattle(scene, vqsvBattleEventDescriptor);
                }
                case 2: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 3: {
                    vqsvBattleEventDescriptor.consumeOp47(scene);
                    if (scene.battleResultIndex != 0) {
                        Ws3Event.resetGymAfterDefeat(scene, n);
                        return true;
                    }
                    this.wait = new Lines(lineArray, 7, 7);
                    return false;
                }
            }
            BichThuyHubRuntime.setVisible(scene, false, new int[]{n2}, new int[0]);
            Ws3Event.completeEvent(scene, 9, 0, n);
            return true;
        }

        private boolean gymGroup4(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G4, 2, 2);
                    return false;
                }
                case 1: {
                    return this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE9_ROOM0_GROUP4_LEADER);
                }
                case 2: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 3: {
                    VqsvBattleEventDescriptor.SCENE9_ROOM0_GROUP4_LEADER.consumeOp47(scene);
                    if (scene.battleResultIndex != 0) {
                        Ws3Event.resetGymAfterDefeat(scene, 4);
                        return true;
                    }
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G4, 6, 6);
                    return false;
                }
                case 4: {
                    scene.session.progression.badges.grant(3);
                    scene.session.story.trace().add("PORTED source WS-3 scene9 room0 group4 op53 grant badge=3 Thuy Lam Chuong");
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G4, 7, 7);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G4, 8, 10);
                    return false;
                }
            }
            scene.session.story.eventState.op23MarkEventComplete(2, 1, 4);
            scene.session.story.eventState.op23MarkEventComplete(2, 1, 11);
            Ws3Event.completeEvent(scene, 9, 0, 4);
            return true;
        }

        private static void resetGymAfterDefeat(VqsvGameRuntime.Scene scene, int n) {
            boolean bl = BichThuyHubRuntime.resetGymLotusForBattleLoss(scene);
            if (bl) {
                VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 23, 16);
            }
            scene.session.story.trace().add("PORTED source WS-3 scene9 room0 gym defeat group=" + n + " result=" + scene.battleResultIndex + " branch=" + scene.battleBranchTarget + " returnActor=" + (bl ? "23" : "recovery-owned") + " group remains incomplete");
        }

        private boolean gymGroup5(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G5, 1, 4);
                    return false;
                }
                case 1: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G5, 6, 6);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G5, 8, 8);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Lines(BichThuyWs3StoryData.S9_R0_G5, 10, 12);
                    return false;
                }
                case 7: {
                    this.wait = scene.op9SourceEffect("WS-3 scene9 room0 group5 preview", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 8: {
                    scene.effect.startStoryBackdrop("ikon_2", 0, 70, 10);
                    scene.session.story.trace().add("PORTED source WS-3 scene9 room0 group5 op34 backdrop=ikon_2 topLeft=[0,70]");
                    this.wait = scene.effect::doneOverlay;
                    return false;
                }
                case 9: {
                    scene.text = TextBox.box(20, 220, 200, 40, BichThuyWs3StoryData.S9_R0_G5[6].text, true);
                    scene.session.story.trace().add("PORTED source WS-3 scene9 room0 group5 op48 story preview box=[20,220,200,40]");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 10: {
                    scene.effect.clearOverlay();
                    scene.session.story.trace().add("PORTED source WS-3 scene9 room0 group5 op65 legacy SMS activation classified already-satisfied on PC rebuild; no gameplay gate or charge");
                    ++this.phase;
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 9, 0, 5);
            return true;
        }

        private boolean room14Group0(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    BichThuyHubRuntime.setActorPresentation(scene, new int[]{7}, new int[]{0}, new int[]{1});
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 28);
                    return false;
                }
                case 2: {
                    this.wait = scene.op10PlayerTimedAction(3, 4, 4);
                    return false;
                }
                case 3: {
                    this.wait = new SourceOpcode7Action(4, new int[]{7}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 5, 6);
                    return false;
                }
                case 5: {
                    this.wait = new TimedAction(new int[]{8}, new int[]{2}, new int[]{4}, new int[]{28});
                    return false;
                }
                case 6: {
                    this.wait = new SourceOpcode7Action(8, new int[]{-1}, new int[]{0}, new int[]{0});
                    return false;
                }
                case 7: {
                    this.wait = new SourceOpcode7Action(9, new int[]{7}, new int[]{0}, new int[]{0});
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(1, 7, 7, 0, 0);
                    scene.op5ActorEffect(1, -1, 7, 0, 0);
                    scene.session.story.trace().add("PORTED source WS-3 scene11 room14 group0 op72 ids=[7,-1] animations=[7,7]");
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 11, 12);
                    return false;
                }
                case 10: {
                    return this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE11_ROOM14_GROUP0_YAFEI);
                }
                case 11: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE11_ROOM14_GROUP0_YAFEI.consumeOp47(scene);
                    if (scene.battleResultIndex > 1) {
                        scene.session.story.trace().add("PORTED source WS-3 scene11 room14 group0 non-success branch closes without op14 result=" + scene.battleResultIndex);
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 17, 21);
                    return false;
                }
                case 13: {
                    scene.op5ActorEffect(1, 1, 8, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 15: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 24, 24);
                    return false;
                }
                case 16: {
                    scene.op5ActorEffect(0, 0, 1, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 17: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 18: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 27, 28);
                    return false;
                }
                case 19: {
                    scene.op5ActorEffect(0, 0, 4, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 20: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 21: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 22: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 23: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 33, 33);
                    return false;
                }
                case 24: {
                    this.wait = new TimedAction(new int[]{8}, new int[]{0}, new int[]{4}, new int[]{24});
                    return false;
                }
                case 25: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{8}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 26: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 36, 37);
                    return false;
                }
                case 27: {
                    this.wait = new TimedAction(new int[]{7}, new int[]{1}, new int[]{4}, new int[]{4});
                    return false;
                }
                case 28: {
                    BichThuyHubRuntime.setVisible(scene, false, new int[]{7}, new int[0]);
                    ++this.phase;
                    return false;
                }
                case 29: {
                    this.wait = new Lines(BichThuyWs3StoryData.S11_R14_G0, 40, 40);
                    return false;
                }
            }
            Ws3Event.completeEvent(scene, 11, 14, 0);
            return true;
        }

        private boolean prepareBattle(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            this.battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
            this.nguyenMocRouteBattle = NguyenMocRoutePresentationPolicy.ownsMine(scene);
            if (this.nguyenMocRouteBattle) {
                NguyenMocRoutePresentationPolicy.enterBattle(scene, "room7-trainer");
            }
            ++this.phase;
            return false;
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene) {
            if (this.battle == null) {
                BattleRuntimeAdapter battleRuntimeAdapter = VqsvBattleRuntimeFactory.create(this.battleRequest);
                this.battle = this.nguyenMocRouteBattle ? new BattleEntryTransitionThenRuntime(battleRuntimeAdapter, 6, this.battleRequest.mode().backgroundMode) : battleRuntimeAdapter;
                this.battleRequest = null;
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            if (this.nguyenMocRouteBattle) {
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "room7-trainer");
                this.nguyenMocRouteBattle = false;
            }
            return true;
        }

        private static void completeEvent(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
            scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source WS-3 op14 complete [" + n + "," + n2 + "," + n3 + "]");
        }
    }

    private static final class SideTaskOffer
    implements Blocking {
        private final int taskId;
        private final int sceneId;
        private final int roomIndex;
        private final int groupIndex;
        private final BichThuyStoryData.Line[] lines;
        private final int preMax;
        private final int acceptMin;
        private final int acceptMax;
        private final int rejectRecord;
        private final int worldFlag;
        private int phase;
        private Blocking wait;

        SideTaskOffer(int n, int n2, int n3, int n4, BichThuyStoryData.Line[] lineArray, int n5, int n6, int n7, int n8, int n9) {
            this.taskId = n;
            this.sceneId = n2;
            this.roomIndex = n3;
            this.groupIndex = n4;
            this.lines = lineArray;
            this.preMax = n5;
            this.acceptMin = n6;
            this.acceptMax = n7;
            this.rejectRecord = n8;
            this.worldFlag = n9;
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
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(this.lines, Integer.MIN_VALUE, this.preMax);
                    return false;
                }
                case 1: {
                    ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, this.taskId, false);
                    this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                    return false;
                }
                case 2: {
                    this.wait = scene2.sourceBranchTaskStatus(this.taskId) == 1 ? (this.worldFlag >= 0 ? new Lines(this.lines, this.acceptMin, this.acceptMin) : new Lines(this.lines, this.acceptMin, this.acceptMax)) : new Lines(this.lines, this.rejectRecord, this.rejectRecord);
                    return false;
                }
                case 3: {
                    if (scene2.sourceBranchTaskStatus(this.taskId) == 1 && this.worldFlag >= 0 && !scene2.session.world.sourceWorldFlags.contains(this.worldFlag)) {
                        scene2.session.world.sourceWorldFlags.add(this.worldFlag);
                        scene2.text = TextBox.openBox("\u0110\u1ea1t \u0111\u01b0\u1ee3c: Ngu\u1ed3n cung c\u1ea5p v\u1eadt t\u01b0");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 4: {
                    if (scene2.sourceBranchTaskStatus(this.taskId) == 1 && this.worldFlag >= 0) {
                        this.wait = new Lines(this.lines, this.acceptMin + 2, this.acceptMax);
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
            }
            if (scene2.sourceBranchTaskStatus(this.taskId) == 1) {
                scene2.session.story.eventState.op14CompleteEvent(this.sceneId, this.roomIndex, this.groupIndex);
                scene2.sourceRefreshBqTaskMarkers();
            }
            return true;
        }
    }

    private static final class SideTaskCompletion
    implements Blocking {
        private final int taskId;
        private final int sceneId;
        private final int roomIndex;
        private final int groupIndex;
        private final BichThuyStoryData.Line[] lines;
        private final int consumeItem;
        private final int consumeQuantity;
        private final int rewardItem;
        private final int rewardQuantity;
        private final boolean petObjective;
        private int phase;
        private Blocking wait;

        SideTaskCompletion(int n, int n2, int n3, int n4, BichThuyStoryData.Line[] lineArray, int n5, int n6, int n7, int n8, boolean bl) {
            this.taskId = n;
            this.sceneId = n2;
            this.roomIndex = n3;
            this.groupIndex = n4;
            this.lines = lineArray;
            this.consumeItem = n5;
            this.consumeQuantity = n6;
            this.rewardItem = n7;
            this.rewardQuantity = n8;
            this.petObjective = bl;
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
            if (this.petObjective) {
                return this.tickPetObjective(scene);
            }
            scene.stopPlayerForSourceEvent();
            switch (this.phase) {
                case 0: {
                    if (this.consumeItem >= 0) {
                        this.wait = scene.op17Item(1, this.consumeItem, this.consumeQuantity);
                        if (this.wait == null) {
                            ++this.phase;
                        }
                    } else {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    this.wait = new Lines(this.lines, Integer.MIN_VALUE, Integer.MAX_VALUE);
                    return false;
                }
                case 2: {
                    this.wait = scene.op17Item(0, this.rewardItem, this.rewardQuantity);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
            }
            scene.sourceCompleteBranchTask(this.taskId);
            scene.session.story.eventState.op14CompleteEvent(this.sceneId, this.roomIndex, this.groupIndex);
            scene.sourceRefreshBqTaskMarkers();
            return true;
        }

        private boolean tickPetObjective(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(this.lines, 1, 1);
                    return false;
                }
                case 1: {
                    BichThuyHubRuntime.setVisible(scene, true, new int[]{10}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new Lines(this.lines, 3, 4);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(1, 9, 1, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(this.lines, 7, 9);
                    return false;
                }
                case 6: {
                    this.wait = scene.op17Item(0, this.rewardItem, this.rewardQuantity);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
            }
            scene.sourceCompleteBranchTask(this.taskId);
            scene.session.story.eventState.op14CompleteEvent(this.sceneId, this.roomIndex, this.groupIndex);
            scene.sourceRefreshBqTaskMarkers();
            return true;
        }
    }

    private static final class Room9Group3SavePrompt
    implements Blocking {
        private final VqsvSavePromptBlocking prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint("scene11-room9-abra-op46", 11, 9, 3));
        private boolean entered;

        private Room9Group3SavePrompt() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.entered) {
                this.entered = true;
                scene.session.story.trace().add("PORTED source scene11 room9 group3 op15 [11,9,0] op46 save prompt");
            }
            if (!this.prompt.tick(scene)) {
                return false;
            }
            scene.session.story.eventState.op14CompleteEvent(11, 9, 3);
            scene.session.story.trace().add("PORTED source scene11 room9 group3 op14 complete saved=" + this.prompt.savedSuccessfully() + " cancelled=" + this.prompt.cancelled());
            return true;
        }
    }

    private static final class AmbientFlow
    implements Blocking {
        private final VqsvSourceNpcDialogueFlow dialogue;

        AmbientFlow(BichThuyAmbientData.Entry entry) {
            this.dialogue = new VqsvSourceNpcDialogueFlow(entry.actorId, entry.dialogId, entry.speaker, entry.text);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return this.dialogue.tick(scene);
        }
    }

    private static final class Lines
    implements Blocking {
        private final BichThuyStoryData.Line[] lines;
        private final int minRecord;
        private final int maxRecord;
        private int index;
        private Blocking wait;

        Lines(BichThuyStoryData.Line[] lineArray, int n, int n2) {
            this.lines = lineArray;
            this.minRecord = n;
            this.maxRecord = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.index;
                return false;
            }
            while (this.index < this.lines.length && (this.lines[this.index].recordIndex < this.minRecord || this.lines[this.index].recordIndex > this.maxRecord)) {
                ++this.index;
            }
            if (this.index >= this.lines.length) {
                return true;
            }
            BichThuyStoryData.Line line = this.lines[this.index];
            if (line.opcode == 4) {
                scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
            } else {
                if (line.opcode == 45) {
                    scene.sourceSetMainTaskProgress(line.side, "source WS-2 op45 scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
                }
                scene.text = TextBox.taskTip(line.text);
            }
            if (line.opcode == 4) {
                scene.session.story.trace().add("PORTED source WS-2 op4 record=" + line.recordIndex + " speaker=\"" + line.speaker + "\" side=" + line.side + " portrait=" + line.portrait + " text=\"" + line.text + "\"");
            } else {
                scene.session.story.trace().add("PORTED source WS-2 op" + line.opcode + " record=" + line.recordIndex + " text=\"" + line.text + "\"");
            }
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static final class SourcePlayerCameraPan
    implements Blocking {
        private final int speed;
        private boolean started;

        SourcePlayerCameraPan(int n) {
            this.speed = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.stopCameraFollow();
                return false;
            }
            scene.moveCameraToward(scene.player.x, scene.player.y, this.speed);
            return this.speed <= 0 || scene.cameraCenteredOn(scene.player.x, scene.player.y);
        }
    }

    private static final class SourceActorCameraPan
    implements Blocking {
        private final int actorId;
        private final int speed;
        private boolean started;

        SourceActorCameraPan(int n, int n2) {
            this.actorId = n;
            this.speed = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.stopCameraFollow();
                return false;
            }
            Actor actor = scene.actors[this.actorId];
            scene.moveCameraToward(actor.x, actor.y, this.speed);
            if (this.speed > 0 && !scene.cameraCenteredOn(actor.x, actor.y)) {
                return false;
            }
            scene.followActor(this.actorId);
            return true;
        }
    }

    private static final class SourceOpcode7Action
    implements Blocking {
        private final int record;
        private final int[] actorIds;
        private final int[] states;
        private final int[] directions;
        private final boolean[] complete;
        private final int[] waited;
        private boolean started;

        SourceOpcode7Action(int n, int[] nArray, int[] nArray2, int[] nArray3) {
            if (nArray.length != nArray2.length || nArray.length != nArray3.length) {
                throw new IllegalArgumentException("Opcode 7 arrays must have equal lengths");
            }
            this.record = n;
            this.actorIds = nArray;
            this.states = nArray2;
            this.directions = nArray3;
            this.complete = new boolean[nArray.length];
            this.waited = new int[nArray.length];
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            int n;
            if (!this.started) {
                this.started = true;
                for (int i = 0; i < this.actorIds.length; ++i) {
                    Actor actor = SourceOpcode7Action.actor(scene, this.actorIds[i]);
                    if (actor == null) continue;
                    actor.direction = this.directions[i];
                    actor.applyMode(this.states[i]);
                    if (this.actorIds[i] != -1) continue;
                    actor.visible = true;
                }
                scene.session.story.trace().add("PORTED source WS-2 op7 record=" + this.record + " ids=" + Arrays.toString(this.actorIds) + " states=" + Arrays.toString(this.states) + " directions=" + Arrays.toString(this.directions));
                return false;
            }
            for (n = 0; n < this.actorIds.length; ++n) {
                if (this.complete[n]) continue;
                Object object = SourceOpcode7Action.actor(scene, this.actorIds[n]);
                if (object == null) {
                    this.complete[n] = true;
                    continue;
                }
                int n2 = n;
                this.waited[n2] = this.waited[n2] + 1;
                if (!((Actor)object).consumeCycleComplete() && !((Actor)object).anim.isOnLastFrame() && this.waited[n] <= 45) continue;
                ((Actor)object).applyMode(0);
                this.complete[n] = true;
            }
            n = 1;
            for (int n3 : this.complete) {
                n &= n3;
            }
            if (n != 0) {
                scene.session.story.trace().add("PORTED source WS-2 op7 record=" + this.record + " complete=animation-cycle");
            }
            return n != 0;
        }

        private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
            if (n == -1) {
                return scene.player;
            }
            return n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        }
    }

    private static final class PlayerAction
    implements Blocking {
        private final int direction;
        private final int mode;
        private int waited;
        private boolean started;

        PlayerAction(int n, int n2) {
            this.direction = n;
            this.mode = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.player.direction = this.direction;
                scene.player.applyMode(this.mode);
                scene.player.visible = true;
                return false;
            }
            ++this.waited;
            if (!scene.player.consumeCycleComplete() && this.waited <= 45) {
                return false;
            }
            scene.player.direction = this.direction;
            scene.player.applyMode(0);
            return true;
        }
    }
}

