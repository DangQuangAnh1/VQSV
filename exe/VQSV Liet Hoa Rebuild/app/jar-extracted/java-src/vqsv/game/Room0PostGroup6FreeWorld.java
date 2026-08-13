/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.PhoenixC1Runtime;
import vqsv.game.PhoenixC2Runtime;
import vqsv.game.Scene1Room0Group7DodoScript;
import vqsv.game.Scene1Room0Group9DodoScript;
import vqsv.game.Scene1Room3Group1Script;
import vqsv.game.Scene1Room4Group0Script;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.ThuyMocAmbientData;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldEventEngine;
import vqsv.world.WorldResumeMode;

final class Room0PostGroup6FreeWorld
implements Blocking,
SourceWorldPanelOpen {
    private static final WorldEventEngine EVENT_ENGINE = new WorldEventEngine();
    private boolean started;
    private boolean room2Group3Started;
    private boolean dodoPendingLogged;
    private Blocking dodoEvent;
    private Blocking threeMapEvent;
    private Blocking room3Group1Event;
    private Blocking phoenixGatewayEvent;
    private Blocking phoenixC2Event;
    private Blocking room4Group0Event;

    Room0PostGroup6FreeWorld() {
    }

    static boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 1 && n2 >= 0 && n2 <= 6 || n == 11 && n2 >= 4 && n2 <= 7;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            if (scene.session.world.resumeMode != WorldResumeMode.BUNNY_QUEST_RETRY) {
                scene.session.world.resumeMode = WorldResumeMode.POST_GROUP6_FREE_WORLD;
            }
            scene.session.story.trace().add("PORTED/APPROX room0 group6 enters free-world after op40/op14");
        }
        switch (EVENT_ENGINE.resolvePostGroup6Route(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex)) {
            case ROOM_0: {
                return this.tickRoom0(scene);
            }
            case ROOM_1: {
                return this.tickRoom1(scene);
            }
            case ROOM_2: {
                return this.tickRoom2(scene);
            }
            case ROOM_3: {
                return this.tickRoom3(scene);
            }
            case ROOM_4: {
                return this.tickRoom4(scene);
            }
            case ROOM_5: {
                return this.tickRoom5(scene);
            }
            case ROOM_6: {
                return this.tickRoom6(scene);
            }
            case SCENE11_ROOM_4: {
                return this.tickScene11Room4(scene);
            }
            case SCENE11_ROOM_5: {
                return this.tickScene11Room5(scene);
            }
            case SCENE11_ROOM_6: {
                return this.tickScene11Room6(scene);
            }
            case SCENE11_ROOM_7: {
                return this.tickScene11Room7(scene);
            }
        }
        scene.tickFreeWorldPlayer();
        return false;
    }

    private boolean tickRoom0(VqsvGameRuntime.Scene scene) {
        if (this.tickPhoenixC2Event(scene)) {
            return false;
        }
        this.phoenixC2Event = PhoenixC2Runtime.tryStartElderStory(scene);
        if (this.phoenixC2Event != null) {
            return false;
        }
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        if (this.dodoEvent != null) {
            if (this.dodoEvent.tick(scene)) {
                this.dodoEvent = null;
            }
            return false;
        }
        if (scene.trySourceTransition(31, 2, 1, 2, 2)) {
            this.room2Group3Started = false;
            return false;
        }
        if (scene.trySourceTransition(30, 3, 1, 1, 37)) {
            return false;
        }
        if (scene.trySourceTransition(3, 0, 11, 5, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room0 actor3 -> scene11 room5 actor0 elder house interior");
            return false;
        }
        if (scene.trySourceTransition(4, 0, 11, 6, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room0 actor4 -> scene11 room6 actor0 village shop interior");
            return false;
        }
        if (scene.trySourceTransition(5, 0, 11, 4, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room0 actor5 -> scene11 room4 actor0 Neil house interior");
            return false;
        }
        boolean bl = scene.actorActivationRequested(35);
        if (bl) {
            scene.consumeActorActivation();
            int n = scene.sourceBranchTaskStatus(0);
            int n2 = scene.sourceBranchTaskStatus(1);
            WorldEventEngine.DodoOutcome dodoOutcome = EVENT_ENGINE.evaluateDodo(new WorldEventEngine.DodoInput(true, scene.session.story.eventState.sourceEventStateComplete(1, 0, 7), scene.session.story.eventState.sourceEventStateComplete(1, 0, 8), scene.session.story.eventState.sourceEventStateComplete(1, 0, 9), n, n2, scene.sourcePetRecordObtained(1, 23)));
            switch (dodoOutcome.command) {
                case START_GROUP7: {
                    this.dodoEvent = Scene1Room0Group7DodoScript.startFreeWorldInteraction(scene);
                    return false;
                }
                case COMPLETE_GROUP8: {
                    this.dodoEvent = new DodoGroup8CompletionFlow();
                    return false;
                }
                case OBJECTIVE_MISSING: {
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED/PARTIAL scene1 room0 group8 opcode44 objective missing task0Status=1 source game.j.a(1,23)!=2");
                    scene.key0 = false;
                    return false;
                }
                case START_GROUP9: {
                    this.dodoEvent = Scene1Room0Group9DodoScript.startFreeWorldInteraction(scene);
                    return false;
                }
                case PENDING: {
                    if (!this.dodoPendingLogged) {
                        this.dodoPendingLogged = true;
                        scene.session.story.trace().add("PORTED/PARTIAL room0 post-group6 Dodo actor35 no active source side quest event task0Status=" + n + " task1Status=" + n2);
                    }
                    ThuyMocAmbientData.Entry entry = ThuyMocAmbientData.entry(1, 0, 35);
                    this.dodoEvent = new VqsvSourceNpcDialogueFlow(entry.actorId, entry.dialogRow, entry.speaker, entry.text, true);
                    return false;
                }
            }
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom0(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (scene.trySourceTransition(31, 2, 1, 2, 2)) {
            this.room2Group3Started = false;
            return false;
        }
        if (scene.trySourceTransition(30, 3, 1, 1, 37)) {
            return false;
        }
        if (scene.trySourceTransition(3, 0, 11, 5, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room0 actor3 -> scene11 room5 actor0 elder house interior");
            return false;
        }
        if (scene.trySourceTransition(4, 0, 11, 6, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room0 actor4 -> scene11 room6 actor0 village shop interior");
            return false;
        }
        if (scene.trySourceTransition(5, 0, 11, 4, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room0 actor5 -> scene11 room4 actor0 Neil house interior");
            return false;
        }
        this.phoenixC2Event = PhoenixC2Runtime.tryStartElderStory(scene);
        if (this.phoenixC2Event == null) {
            this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom0(scene);
        }
        return false;
    }

    private boolean tickRoom1(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom1(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(37, 1, 1, 0, 30)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom1(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(37, 1, 1, 0, 30)) {
            return false;
        }
        return false;
    }

    private boolean tickRoom2(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        WorldEventEngine.EventOutcome eventOutcome = EVENT_ENGINE.evaluateTrigger(new WorldEventEngine.EventTriggerInput(true, true, !scene.session.story.eventState.op15CheckEventState(1, 2, 3) && !this.room2Group3Started, false, WorldEventEngine.EventCommandType.START_EVENT, -1));
        if (eventOutcome.command == WorldEventEngine.EventCommand.START_EVENT) {
            this.room2Group3Started = true;
            scene.session.story.trace().add("PORTED scene1 room2 group3 op15 [1,0,6] pass");
            scene.text = TextBox.openBox("Nh\u1ea5n n\u00fat 0 tra x\u00e9t ti\u1ec3u \u0111\u1ecba \u0111\u1ed3, nh\u1ea5n n\u00fat 1 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
            return false;
        }
        if (this.room2Group3Started) {
            if (scene.text != null && scene.text.readyForKey && scene.key0) {
                scene.text.confirm();
                return false;
            }
            if (scene.text == null) {
                scene.session.story.eventState.op14CompleteEvent(1, 2, 3);
                scene.session.story.trace().add("PORTED scene1 room2 group3 op14 complete");
                this.room2Group3Started = false;
            }
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom2(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(2, 0, 1, 0, 31)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom2(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(2, 0, 1, 0, 31)) {
            return false;
        }
        if (scene.trySourceTransition(3, 2, 1, 3, 24)) {
            scene.session.story.trace().add("PORTED source scene1 room2 actor3 -> room3 actor24 map8 free-world transition");
        }
        return false;
    }

    private boolean tickThreeMapEvent(VqsvGameRuntime.Scene scene) {
        if (this.threeMapEvent == null) {
            return false;
        }
        if (this.threeMapEvent.tick(scene)) {
            this.threeMapEvent = null;
        }
        return true;
    }

    private boolean tickRoom3(VqsvGameRuntime.Scene scene) {
        Room0PostGroup6FreeWorld.completeRoom3InertGroups(scene);
        PhoenixC2Runtime.reconcileRoomActors(scene);
        if (this.tickPhoenixC2Event(scene)) {
            return false;
        }
        this.phoenixC2Event = PhoenixC2Runtime.tryStartSophieReveal(scene);
        if (this.phoenixC2Event != null) {
            return false;
        }
        if (this.phoenixGatewayEvent != null) {
            if (this.phoenixGatewayEvent.tick(scene)) {
                this.phoenixGatewayEvent = null;
            }
            return false;
        }
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        if (this.room3Group1Event != null) {
            if (this.room3Group1Event.tick(scene)) {
                this.room3Group1Event = null;
            }
            return false;
        }
        this.room3Group1Event = Scene1Room3Group1Script.tryStart(scene);
        if (this.room3Group1Event != null) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom3(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        this.phoenixGatewayEvent = PhoenixC1Runtime.tryStartGateway(scene);
        if (this.phoenixGatewayEvent != null) {
            return false;
        }
        if (PhoenixC1Runtime.gatewayOpen(scene) && scene.trySourceTransition(33, 0, 10, 13, 0)) {
            return false;
        }
        if (scene.trySourceTransition(24, 0, 1, 2, 3)) {
            return false;
        }
        if (scene.trySourceTransition(25, 3, 1, 4, 17)) {
            scene.session.story.trace().add("PORTED source scene1 room3 actor25 -> room4 actor17 map7 free-world transition");
            return false;
        }
        scene.tickFreeWorldPlayer();
        this.room3Group1Event = Scene1Room3Group1Script.tryStart(scene);
        if (this.room3Group1Event != null) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom3(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        this.phoenixGatewayEvent = PhoenixC1Runtime.tryStartGateway(scene);
        if (this.phoenixGatewayEvent != null) {
            return false;
        }
        if (PhoenixC1Runtime.gatewayOpen(scene) && scene.trySourceTransition(33, 0, 10, 13, 0)) {
            return false;
        }
        if (scene.trySourceTransition(24, 0, 1, 2, 3)) {
            return false;
        }
        if (scene.trySourceTransition(25, 3, 1, 4, 17)) {
            scene.session.story.trace().add("PORTED source scene1 room3 actor25 -> room4 actor17 map7 free-world transition");
            return false;
        }
        return false;
    }

    private boolean tickPhoenixC2Event(VqsvGameRuntime.Scene scene) {
        if (this.phoenixC2Event == null) {
            return false;
        }
        if (this.phoenixC2Event.tick(scene)) {
            this.phoenixC2Event = null;
        }
        return true;
    }

    private static void completeRoom3InertGroups(VqsvGameRuntime.Scene scene) {
        for (int n : new int[]{4, 7}) {
            if (scene.session.story.eventState.sourceEventStateComplete(1, 3, n)) continue;
            scene.session.story.eventState.op14CompleteEvent(1, 3, n);
            scene.session.story.trace().add("PORTED source scene1 room3 group=" + n + " sole opcode14 complete");
        }
    }

    private boolean tickRoom4(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        if (this.room4Group0Event != null) {
            if (this.room4Group0Event.tick(scene)) {
                this.room4Group0Event = null;
            }
            return false;
        }
        this.room4Group0Event = Scene1Room4Group0Script.tryStart(scene);
        if (this.room4Group0Event != null) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom4(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(17, 2, 1, 3, 25)) {
            return false;
        }
        if (scene.trySourceTransition(33, 3, 1, 5, 21)) {
            scene.session.story.trace().add("PORTED source scene1 room4 actor33 -> room5 actor21 map9 free-world transition");
            return false;
        }
        if (scene.trySourceTransition(50, 0, 11, 7, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room4 actor50 -> scene11 room7 actor0 shared village dock interior");
            return false;
        }
        scene.tickFreeWorldPlayer();
        this.room4Group0Event = Scene1Room4Group0Script.tryStart(scene);
        if (this.room4Group0Event != null) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom4(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(17, 2, 1, 3, 25)) {
            return false;
        }
        if (scene.trySourceTransition(33, 3, 1, 5, 21)) {
            scene.session.story.trace().add("PORTED source scene1 room4 actor33 -> room5 actor21 map9 free-world transition");
            return false;
        }
        if (scene.trySourceTransition(50, 0, 11, 7, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room4 actor50 -> scene11 room7 actor0 shared village dock interior");
        }
        return false;
    }

    private boolean tickRoom5(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom5(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(21, 2, 1, 4, 33)) {
            return false;
        }
        if (scene.trySourceTransition(2, 0, 11, 7, 7)) {
            scene.session.story.trace().add("PORTED source scene1 room5 actor2 -> scene11 room7 actor7 shared village dock interior");
            return false;
        }
        if (scene.trySourceTransition(20, 1, 1, 6, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room5 actor20 -> room6 actor0 south road main route");
            return false;
        }
        scene.tickFreeWorldPlayer();
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom5(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(21, 2, 1, 4, 33)) {
            return false;
        }
        if (scene.trySourceTransition(2, 0, 11, 7, 7)) {
            scene.session.story.trace().add("PORTED source scene1 room5 actor2 -> scene11 room7 actor7 shared village dock interior");
            return false;
        }
        if (scene.trySourceTransition(20, 1, 1, 6, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room5 actor20 -> room6 actor0 south road main route");
        }
        return false;
    }

    private boolean tickRoom6(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom6(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(0, 0, 1, 5, 20)) {
            scene.session.story.trace().add("PORTED source scene1 room6 actor0 -> room5 actor20 south road return");
            return false;
        }
        if (scene.trySourceTransition(22, 1, 2, 0, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room6 actor22 -> scene2 room0 actor0 WS-2 Bich Thuy arrival");
            return false;
        }
        scene.tickFreeWorldPlayer();
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartRoom6(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(0, 0, 1, 5, 20)) {
            scene.session.story.trace().add("PORTED source scene1 room6 actor0 -> room5 actor20 south road return");
            return false;
        }
        if (scene.trySourceTransition(22, 1, 2, 0, 0)) {
            scene.session.story.trace().add("PORTED source scene1 room6 actor22 -> scene2 room0 actor0 WS-2 Bich Thuy arrival");
        }
        return false;
    }

    private boolean tickScene11Room4(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        if (scene.trySourceTransition(0, 2, 1, 0, 5)) {
            scene.session.story.trace().add("PORTED source scene11 room4 actor0 -> scene1 room0 actor5 Neil house exit");
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartScene11Room4(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (scene.trySourceTransition(0, 2, 1, 0, 5)) {
            scene.session.story.trace().add("PORTED source scene11 room4 actor0 -> scene1 room0 actor5 Neil house exit");
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartScene11Room4(scene);
        return false;
    }

    private boolean tickScene11Room5(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        if (scene.trySourceTransition(0, 2, 1, 0, 3)) {
            scene.session.story.trace().add("PORTED source scene11 room5 actor0 -> scene1 room0 actor3 elder house exit");
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartScene11Room5(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (scene.trySourceTransition(0, 2, 1, 0, 3)) {
            scene.session.story.trace().add("PORTED source scene11 room5 actor0 -> scene1 room0 actor3 elder house exit");
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartScene11Room5(scene);
        return false;
    }

    private boolean tickScene11Room6(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(0, 2, 1, 0, 4)) {
            scene.session.story.trace().add("PORTED source scene11 room6 actor0 -> scene1 room0 actor4 village shop exit");
            return false;
        }
        if (this.tryScene11Room6Interaction(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (scene.trySourceTransition(0, 2, 1, 0, 4)) {
            scene.session.story.trace().add("PORTED source scene11 room6 actor0 -> scene1 room0 actor4 village shop exit");
            return false;
        }
        this.tryScene11Room6Interaction(scene);
        return false;
    }

    private boolean tickScene11Room7(VqsvGameRuntime.Scene scene) {
        if (this.tickThreeMapEvent(scene)) {
            return false;
        }
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartScene11Room7(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(7, 1, 1, 5, 2)) {
            scene.session.story.trace().add("PORTED source scene11 room7 actor7 -> scene1 room5 actor2 shared village dock exit");
            return false;
        }
        scene.tickFreeWorldPlayer();
        this.threeMapEvent = Scene1ThreeMapInteractionRuntime.tryStartScene11Room7(scene);
        if (this.threeMapEvent != null) {
            return false;
        }
        if (scene.trySourceTransition(7, 1, 1, 5, 2)) {
            scene.session.story.trace().add("PORTED source scene11 room7 actor7 -> scene1 room5 actor2 shared village dock exit");
        }
        return false;
    }

    private boolean tryScene11Room6Interaction(VqsvGameRuntime.Scene scene) {
        if (((VqsvPanelRuntime)scene.session.runtime.ui).visible) {
            return false;
        }
        if (scene.actorActivationRequested(3)) {
            scene.consumeActorActivation();
            scene.stopPlayerForSourceEvent();
            scene.session.world.worldEventActor = 3;
            ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceVillageItemShopFromWorld(scene, 3);
            scene.session.story.trace().add("PORTED source scene11 room6 actor3 values=[0,24,0,61,196,1,1,1,0,0,0,157,20] sprite24 opens village item shop table=4 bucket=0");
            return true;
        }
        if (scene.actorActivationRequested(4)) {
            scene.consumeActorActivation();
            scene.stopPlayerForSourceEvent();
            scene.session.world.worldEventActor = 4;
            ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceVillagePetBankFromWorld(scene, 4);
            scene.session.story.trace().add("PORTED/PARTIAL source scene11 room6 actor4 values=[0,25,0,97,196,1,1,1,0,0,0,157,21] sprite25 -> game.l case16 -> game.k.D shop.ui pet bank not connected to item/material shop");
            return true;
        }
        return false;
    }

    private static final class DodoGroup8CompletionFlow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private DodoGroup8CompletionFlow() {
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
            switch (this.phase) {
                case 0: {
                    scene.stopPlayerForSourceEvent();
                    scene.session.world.worldEventActor = 35;
                    scene.session.story.trace().add("PORTED scene1 room0 group8 opcode44 start short=[0,1,1,0,35,1,0,7,0,1,23,0]");
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    scene.text = TextBox.dialog(scene.font, "Dodo", "D\u1ec5 th\u01b0\u01a1ng l\u1eafm! C\u00e1m \u01a1n, Neil! Nh\u1eefng v\u1eadt n\u00e0y t\u1eb7ng cho ng\u01b0\u01a1i", -1, 0);
                    scene.session.story.trace().add("PORTED op4 dialog.ui speaker=\"Dodo\" group8 task0 complete thanks");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 2: {
                    this.wait = scene.op17Item(0, 1, 3);
                    scene.session.story.trace().add("PORTED scene1 room0 group8 op17 reward [0,1,3]");
                    return false;
                }
                case 3: {
                    scene.sourceCompleteBranchTask(0);
                    scene.session.story.eventState.op14CompleteEvent(1, 0, 8);
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED scene1 room0 group8 op14 complete and source game.e.m(0) status=3");
                    this.phase = 99;
                    return true;
                }
            }
            return true;
        }
    }
}

