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
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocRoom0Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 3;
    private static final int ROOM = 0;
    private static final int HILDE_GROUP = 0;
    private static final int HILDE_ACTOR = 20;
    private Blocking event;
    private boolean started;

    NguyenMocRoom0Runtime() {
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start");
            scene.session.story.trace().add("PORTED source NMC-C1-I1 room0 runtime active map61 actors=27 actor13-frontier=locked");
        }
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 10, 11);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 10, 1, 4);
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 11, 1, 4);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (!NguyenMocRoom0Runtime.hildeComplete(scene) && scene.actorActivationRequested(20)) {
            scene.consumeActorActivation();
            this.event = new HildeEvent();
            return false;
        }
        if (NguyenMocRoom0Runtime.hildeComplete(scene) && scene.actorActivationRequested(20)) {
            this.event = new VqsvSourceNpcDialogueFlow(20, 92, "Hilde", "Con ng\u01b0\u1eddi tr\u1ebb tu\u1ed5i, th\u1eadt t\u1ed1t b\u1ee5ng.");
            return false;
        }
        if (NguyenMocRoom0Runtime.tryRoomTransitions(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        NguyenMocRoom0Runtime.tryRoomTransitions(scene);
        return false;
    }

    private static boolean tryRoomTransitions(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(12, 0, 2, 7, 15)) {
            return true;
        }
        return scene.trySourceTransition(13, 2, 3, 1, 49);
    }

    private static boolean hildeComplete(VqsvGameRuntime.Scene scene) {
        return scene.session.story.eventState.sourceEventStateComplete(3, 0, 0);
    }

    private static final class HildeEvent
    implements Blocking {
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        private int phase;

        private HildeEvent() {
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
                    scene.session.world.worldEventActor = 20;
                    HildeEvent.faceHildeTowardPlayer(scene);
                    scene.text = TextBox.dialog(scene.font, "Hilde", "Tr\u00f4ng c\u00f3 s\u1ee9c s\u1ed1ng \u0111\u1ea5y ch\u1ee9.", 1, -1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source scene3 room0 group0 r0 op16 actor20 r1 op4 Hilde pre-battle dialogue");
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    if (this.battle == null) {
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "Hilde");
                        BattleRequest battleRequest = HildeEvent.hildeBattleRequest();
                        this.battle = new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "Hilde");
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    int n;
                    int n2 = scene.battleResultIndex;
                    int n3 = n = n2 == 0 || n2 == 1 ? 6 : 0;
                    if (scene.battleBranchTarget != n) {
                        throw new IllegalStateException("Hilde op47 branch mismatch result=" + n2 + " expected=" + n + " actual=" + scene.battleBranchTarget);
                    }
                    scene.session.story.trace().add("PORTED source scene3 room0 group0 r4 op47 result=" + n2 + " branch=" + scene.battleBranchTarget);
                    if (n2 != 0) {
                        scene.session.story.trace().add("PORTED source scene3 room0 group0 non-victory closes without reward/completion; retry remains active");
                        return true;
                    }
                    this.phase = 3;
                    return false;
                }
                case 3: {
                    scene.text = TextBox.dialog(scene.font, "Hilde", "Tu\u1ed5i tr\u1ebb t\u00e0i cao...", 1, -1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source scene3 room0 group0 r5 op4 Hilde victory dialogue");
                    this.phase = 4;
                    return false;
                }
                case 4: {
                    this.wait = scene.op17Item(0, 7, 1);
                    scene.session.story.trace().add("PORTED source scene3 room0 group0 r6 op17 reward=[category0,item7,quantity1]");
                    this.phase = 5;
                    return false;
                }
                case 5: {
                    scene.session.story.eventState.op14CompleteEvent(3, 0, 0);
                    scene.session.story.trace().add("PORTED source scene3 room0 group0 r7 op14 complete once");
                    return true;
                }
            }
            return true;
        }

        private static void faceHildeTowardPlayer(VqsvGameRuntime.Scene scene) {
            Actor actor = scene.actors[20];
            if (actor == null || actor.spriteIndex > 85) {
                return;
            }
            actor.direction = HildeEvent.oppositeDirection(scene.player.direction);
            actor.applyMode(0);
            scene.session.story.trace().add("PORTED source scene3 room0 actor20 faces player before op4 direction=" + actor.direction);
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

        private static BattleRequest hildeBattleRequest() {
            return new BattleRequest(20, new BattleRequest.Encounter(23, 16, 2, 22, 17, 2), new BattleRequest.Flags(1, 1), new BattleRequest.Mode(0, 2), new BattleRequest.BranchTargets(6, 6, 0), new BattleRequest.RuntimeProfile(-1, true, true, "scene3 room0 group0 Hilde sequential roster", false, new int[0], -1, 2));
        }
    }
}

