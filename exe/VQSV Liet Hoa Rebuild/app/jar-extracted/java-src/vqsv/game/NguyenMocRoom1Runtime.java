/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocRoom1Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 3;
    private static final int ROOM = 1;
    private static final int AUTO_GROUP = 0;
    private static final int GEORGE_GROUP = 1;
    private static final int AUTO_ACTOR = 51;
    private static final int GEORGE_ACTOR = 53;
    private static final VqsvSourceNpcDispatchFlow.Entry AUTO_ACTOR_FALLBACK = VqsvSourceNpcDispatchFlow.ordinary(51, 0, "Th\u1ea3o Di\u1ec7p C\u00f4", "...");
    private Blocking event;
    private boolean started;
    private boolean autoTriggerLatched;

    NguyenMocRoom1Runtime() {
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (!this.started) {
            this.started = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoom1Runtime.reconcilePersistentActors(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-room1");
            scene.session.story.trace().add("PORTED source NMC-C1-I2 room1 runtime active map43 actors=58 room2-frontier=locked");
        }
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 40, 41, 42);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(65, 304, 16, 48);
        if (!bl) {
            this.autoTriggerLatched = false;
        }
        if (!NguyenMocRoom1Runtime.autoComplete(scene) && bl && !this.autoTriggerLatched) {
            this.autoTriggerLatched = true;
            this.event = new AutomaticPetEvent();
            return false;
        }
        if (!NguyenMocRoom1Runtime.autoComplete(scene) && (blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, AUTO_ACTOR_FALLBACK)) != null) {
            this.event = blocking;
            return false;
        }
        blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 40, 1, 4);
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 41, 1, 8);
        }
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 42, 2, 1);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (!NguyenMocRoom1Runtime.georgeComplete(scene) && scene.actorActivationRequested(53)) {
            scene.consumeActorActivation();
            this.event = new GeorgeEvent();
            return false;
        }
        if (NguyenMocRoom1Runtime.georgeComplete(scene) && scene.actorActivationRequested(53)) {
            this.event = new VqsvSourceNpcDialogueFlow(53, 93, "George", "Trong r\u1eebng s\u00e2u c\u00f3 m\u1ed9t s\u1ee7ng v\u1eadt hi\u1ebfm nh\u01b0ng ta l\u1ea1i kh\u00f4ng th\u1ec3 b\u1eaft \u0111\u01b0\u1ee3c ...");
            return false;
        }
        if (NguyenMocRoom1Runtime.tryRoomTransitions(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return NguyenMocRoom1Runtime.tryRoomTransitions(scene);
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 1 && scene.actors[51] != null && NguyenMocRoom1Runtime.autoComplete(scene)) {
            scene.actors[51].visible = false;
        }
    }

    private static boolean tryRoomTransitions(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(49, 0, 3, 0, 13)) {
            return true;
        }
        return scene.trySourceTransition(48, 1, 3, 2, 0);
    }

    private static boolean autoComplete(VqsvGameRuntime.Scene scene) {
        return scene.session.story.eventState.sourceEventStateComplete(3, 1, 0);
    }

    private static boolean georgeComplete(VqsvGameRuntime.Scene scene) {
        return scene.session.story.eventState.sourceEventStateComplete(3, 1, 1);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void faceActorTowardPlayer(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = scene.actors[n];
        if (actor == null || actor.spriteIndex > 85) {
            return;
        }
        actor.direction = NguyenMocRoom1Runtime.oppositeDirection(scene.player.direction);
        actor.applyMode(0);
        scene.session.story.trace().add("PORTED source scene3 room1 actor=" + n + " faces player before op4 direction=" + actor.direction);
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

    private static final class AutomaticPetEvent
    implements Blocking {
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        private int phase;

        private AutomaticPetEvent() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    scene.stopPlayerForSourceEvent();
                    scene.session.world.worldEventActor = 51;
                    scene.text = TextBox.dialog(scene.font, "Neil", "Haizz.. qua bao tr\u1eafc tr\u1edf m\u1edbi t\u00ecm th\u1ea5y \u0111\u1ea5y.", 0, 0);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source scene3 room1 group0 r0 op13 rect=[65,304,16,48] r1 op4 Neil");
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE3_ROOM1_GROUP0_AUTO_CAPTURE.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "room1-actor51");
                        this.battle = NguyenMocRoom1Runtime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "room1-actor51");
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    VqsvBattleEventDescriptor.SCENE3_ROOM1_GROUP0_AUTO_CAPTURE.consumeOp47(scene);
                    if (scene.battleResultIndex == 1) {
                        this.phase = 3;
                        return false;
                    }
                    if (scene.battleResultIndex == 0) {
                        this.phase = 6;
                        return false;
                    }
                    scene.session.story.trace().add("PORTED source scene3 room1 group0 player defeat closes without hide/op14; retry remains active");
                    return true;
                }
                case 3: {
                    scene.text = TextBox.dialog(scene.font, "Neil", "R\u1ea5t \u0111\u01a1n gi\u1ea3n sao?", 0, 0);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 4;
                    return false;
                }
                case 4: {
                    scene.actors[51].visible = false;
                    scene.session.story.trace().add("PORTED source scene3 room1 group0 r7 op56 hide actor51 after capture-success result1");
                    this.phase = 5;
                    return false;
                }
                case 5: {
                    scene.session.story.eventState.op14CompleteEvent(3, 1, 0);
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED source scene3 room1 group0 r8 op14 complete once");
                    return true;
                }
                case 6: {
                    scene.text = TextBox.dialog(scene.font, "Neil", "L\u00e0m sao \u0111\u1ec3 kh\u00f4ng b\u1ecb b\u1eaft? \u0110\u00e0nh ph\u1ea3i t\u1edbi th\u00eam l\u1ea7n n\u1eefa!", 0, 0);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 7;
                    return false;
                }
                case 7: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 4);
                    scene.session.story.trace().add("PORTED source scene3 room1 group0 r10 op10 player direction1 speed4 duration4");
                    this.phase = 8;
                    return false;
                }
            }
            scene.session.story.trace().add("PORTED source scene3 room1 group0 r11 op42 close without op14; retry remains active");
            return true;
        }
    }

    private static final class GeorgeEvent
    implements Blocking {
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        private int phase;

        private GeorgeEvent() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    scene.stopPlayerForSourceEvent();
                    scene.session.world.worldEventActor = 53;
                    NguyenMocRoom1Runtime.faceActorTowardPlayer(scene, 53);
                    scene.text = TextBox.dialog(scene.font, "George", "N\u01a1i n\u00e0y \u0111\u1ecba \u0111i\u1ec3m hu\u1ea5n luy\u1ec7n s\u1ee7ng v\u1eadt t\u1ed1t nh\u1ea5t, ta kh\u00f4ng cho ph\u00e9p b\u1ea5t lu\u1eadn l\u00e0 k\u1ebb n\u00e0o t\u1edbi qu\u1ea5y r\u1ea7y.", 1, -1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE3_ROOM1_GROUP1_GEORGE.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "room1-George");
                        this.battle = NguyenMocRoom1Runtime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "room1-George");
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    VqsvBattleEventDescriptor.SCENE3_ROOM1_GROUP1_GEORGE.consumeOp47(scene);
                    if (scene.battleResultIndex != 0) {
                        scene.session.story.trace().add("PORTED source scene3 room1 group1 non-victory gives no reward/completion; retry remains active");
                        return true;
                    }
                    this.phase = 3;
                    return false;
                }
                case 3: {
                    scene.text = TextBox.dialog(scene.font, "George", "Ta \u0111\u00e3 thua r\u1ed3i, ng\u01b0\u01a1i c\u00f3 th\u1ec3 gi\u1eef n\u00f3 trong m\u1ed9t th\u1eddi gian!", 1, -1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 4;
                    return false;
                }
                case 4: {
                    this.wait = scene.op17Item(0, 5, 2);
                    this.phase = 5;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(3, 1, 1);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source scene3 room1 group1 r7 op14 complete once after reward item5 x2");
            return true;
        }
    }
}

