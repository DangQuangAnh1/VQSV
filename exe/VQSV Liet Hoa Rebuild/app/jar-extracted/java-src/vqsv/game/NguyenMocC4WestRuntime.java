/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocC4WestStoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocC4WestRuntime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 3;
    private static final int WEST_FIELD = 4;
    private static final int WEST_CAPTURE = 5;
    private static final int KATE_GROUP = 0;
    private static final int CAPTURE_GROUP = 0;
    private static final int TONYS_GROUP = 1;
    private static final int STEPHEN_GROUP = 2;
    private static final int CAPTURE_ACTOR = 5;
    private Blocking event;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean captureLatched;

    NguyenMocC4WestRuntime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 3 && (scene.session.world.currentRoomIndex == 4 || scene.session.world.currentRoomIndex == 5);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentRoomIndex;
        if (n != this.activeRoom) {
            this.activeRoom = n;
            this.captureLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocC4WestRuntime.reconcilePersistentActors(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-c4-g1");
            scene.session.story.trace().add("PORTED source NMC-C4-G1 west runtime active scene=3 room=" + n + " room6-frontier=locked");
        }
        if (n == 4) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 13, 14);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        return n == 4 ? this.tickWestField(scene) : this.tickWestCapture(scene);
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 3 || scene.session.world.currentRoomIndex != 5 || 5 >= scene.actors.length || scene.actors[5] == null) {
            return;
        }
        if (NguyenMocC4WestRuntime.complete(scene, 5, 0)) {
            scene.actors[5].visible = false;
            scene.actors[5].applyMode(0);
        }
    }

    private boolean tickWestField(VqsvGameRuntime.Scene scene) {
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 13, 1, 1);
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 14, 1, 5);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (!NguyenMocC4WestRuntime.complete(scene, 4, 0) && scene.actorActivationRequested(18)) {
            scene.consumeActorActivation();
            NguyenMocC4WestRuntime.prepareNpcEvent(scene, 18);
            this.event = new TrainerBattle(4, 0, 18, NguyenMocC4WestStoryData.KATE_CHALLENGE, NguyenMocC4WestStoryData.KATE_VICTORY, VqsvBattleEventDescriptor.SCENE3_ROOM4_GROUP0_KATE, 5, 2);
            return false;
        }
        if (NguyenMocC4WestRuntime.complete(scene, 4, 0) && scene.actorActivationRequested(18)) {
            this.event = NguyenMocC4WestRuntime.ambient(18, 98, NguyenMocC4WestStoryData.KATE_AMBIENT);
            return false;
        }
        if (scene.actorActivationRequested(19)) {
            this.event = NguyenMocC4WestRuntime.ambient(19, 33, NguyenMocC4WestStoryData.KAMA_AMBIENT);
            return false;
        }
        if (NguyenMocC4WestRuntime.tryWestFieldTransitions(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return NguyenMocC4WestRuntime.tryWestFieldTransitions(scene) || this.tryWestFieldAmbient(scene);
    }

    private boolean tickWestCapture(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(16, 272, 32, 16);
        if (!bl) {
            this.captureLatched = false;
        }
        if (!NguyenMocC4WestRuntime.complete(scene, 5, 0) && NguyenMocC4WestRuntime.complete(scene, 9, 1, 2) && bl && !this.captureLatched) {
            this.captureLatched = true;
            this.event = new RareCapture();
            return false;
        }
        if (!NguyenMocC4WestRuntime.complete(scene, 5, 1) && scene.actorActivationRequested(7)) {
            scene.consumeActorActivation();
            NguyenMocC4WestRuntime.prepareNpcEvent(scene, 7);
            this.event = new TrainerBattle(5, 1, 7, NguyenMocC4WestStoryData.TONYS_CHALLENGE, NguyenMocC4WestStoryData.TONYS_VICTORY, VqsvBattleEventDescriptor.SCENE3_ROOM5_GROUP1_TONYS, 8, 1);
            return false;
        }
        if (!NguyenMocC4WestRuntime.complete(scene, 5, 2) && scene.actorActivationRequested(9)) {
            scene.consumeActorActivation();
            NguyenMocC4WestRuntime.prepareNpcEvent(scene, 9);
            this.event = new TrainerBattle(5, 2, 9, NguyenMocC4WestStoryData.STEPHEN_CHALLENGE, NguyenMocC4WestStoryData.STEPHEN_VICTORY, VqsvBattleEventDescriptor.SCENE3_ROOM5_GROUP2_STEPHEN, 11, 2);
            return false;
        }
        if (this.tryWestCaptureAmbient(scene)) {
            return false;
        }
        if (scene.trySourceTransition(0, 3, 3, 4, 15)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return scene.trySourceTransition(0, 3, 3, 4, 15) || this.tryWestCaptureAmbient(scene);
    }

    private static boolean tryWestFieldTransitions(VqsvGameRuntime.Scene scene) {
        return scene.trySourceTransition(15, 1, 3, 5, 0) || scene.trySourceTransition(16, 3, 3, 3, 1);
    }

    private boolean tryWestFieldAmbient(VqsvGameRuntime.Scene scene) {
        if (NguyenMocC4WestRuntime.complete(scene, 4, 0) && scene.actorActivationRequested(18)) {
            this.event = NguyenMocC4WestRuntime.ambient(18, 98, NguyenMocC4WestStoryData.KATE_AMBIENT);
            return true;
        }
        if (scene.actorActivationRequested(19)) {
            this.event = NguyenMocC4WestRuntime.ambient(19, 33, NguyenMocC4WestStoryData.KAMA_AMBIENT);
            return true;
        }
        return false;
    }

    private boolean tryWestCaptureAmbient(VqsvGameRuntime.Scene scene) {
        if (NguyenMocC4WestRuntime.complete(scene, 5, 1) && scene.actorActivationRequested(7)) {
            this.event = NguyenMocC4WestRuntime.ambient(7, 99, NguyenMocC4WestStoryData.TONYS_AMBIENT);
            return true;
        }
        if (NguyenMocC4WestRuntime.complete(scene, 5, 2) && scene.actorActivationRequested(9)) {
            this.event = NguyenMocC4WestRuntime.ambient(9, 92, NguyenMocC4WestStoryData.STEPHEN_AMBIENT);
            return true;
        }
        return false;
    }

    private static Blocking ambient(int n, int n2, NguyenMocC4WestStoryData.Line line) {
        return new VqsvSourceNpcDialogueFlow(n, n2, line.speaker, line.text);
    }

    private static void prepareNpcEvent(VqsvGameRuntime.Scene scene, int n) {
        Actor actor;
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (actor == null || actor.spriteIndex > 85) {
            return;
        }
        switch (scene.player.direction) {
            case 0: {
                actor.direction = 2;
                break;
            }
            case 2: {
                actor.direction = 0;
                break;
            }
            case 1: {
                actor.direction = 3;
                break;
            }
            case 3: {
                actor.direction = 1;
                break;
            }
        }
        actor.applyMode(0);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2) {
        return NguyenMocC4WestRuntime.complete(scene, 3, n, n2);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, String string) {
        scene.session.story.eventState.op14CompleteEvent(3, n, n2);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene=3 room=" + n + " group=" + n2 + " op14 " + string);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void showLine(VqsvGameRuntime.Scene scene, NguyenMocC4WestStoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static final class TrainerBattle
    implements Blocking {
        private final int room;
        private final int group;
        private final int actorId;
        private final NguyenMocC4WestStoryData.Line challenge;
        private final NguyenMocC4WestStoryData.Line victory;
        private final VqsvBattleEventDescriptor descriptor;
        private final int rewardItem;
        private final int rewardQuantity;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private TrainerBattle(int n, int n2, int n3, NguyenMocC4WestStoryData.Line line, NguyenMocC4WestStoryData.Line line2, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n4, int n5) {
            this.room = n;
            this.group = n2;
            this.actorId = n3;
            this.challenge = line;
            this.victory = line2;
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
            scene.session.world.worldEventActor = this.actorId;
            switch (this.phase) {
                case 0: {
                    NguyenMocC4WestRuntime.showLine(scene, this.challenge);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 1: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = this.descriptor.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "c4-west-trainer-room" + this.room + "-group" + this.group);
                        this.battle = NguyenMocC4WestRuntime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "c4-west-trainer-room" + this.room + "-group" + this.group);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.descriptor.consumeOp47(scene);
                    if (scene.battleResultIndex != 0) {
                        scene.session.story.trace().add("PORTED source scene3 room" + this.room + " group" + this.group + " trainer result=" + scene.battleResultIndex + " closes without completion/reward");
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 3: {
                    NguyenMocC4WestRuntime.showLine(scene, this.victory);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 4: {
                    this.wait = scene.op17Item(0, this.rewardItem, this.rewardQuantity);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
            }
            NguyenMocC4WestRuntime.finish(scene, this.room, this.group, "trainer victory reward=[0," + this.rewardItem + "," + this.rewardQuantity + "]");
            return true;
        }
    }

    private static final class RareCapture
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private RareCapture() {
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
            scene.session.world.worldEventActor = 5;
            switch (this.phase) {
                case 0: {
                    NguyenMocC4WestRuntime.showLine(scene, NguyenMocC4WestStoryData.CAPTURE_START);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source scene3 room5 group0 op15 [9,1,2] op13 [16,272,32,16] op67 actor5");
                    return false;
                }
                case 1: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE3_ROOM5_GROUP0_CAPTURE.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "c4-west-rare-capture");
                        this.battle = NguyenMocC4WestRuntime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "c4-west-rare-capture");
                    ++this.phase;
                    return false;
                }
                case 2: {
                    VqsvBattleEventDescriptor.SCENE3_ROOM5_GROUP0_CAPTURE.consumeOp47(scene);
                    if (scene.battleResultIndex == 1) {
                        this.phase = 3;
                        return false;
                    }
                    if (scene.battleResultIndex == 0) {
                        this.phase = 20;
                        return false;
                    }
                    scene.session.story.trace().add("PORTED source scene3 room5 group0 player defeat result=" + scene.battleResultIndex + " leaves actor5 visible, task17 active and group incomplete");
                    return true;
                }
                case 3: {
                    scene.actors[5].visible = false;
                    scene.actors[5].applyMode(0);
                    scene.session.story.trace().add("PORTED source scene3 room5 group0 op56 hide actor5 only after capture result1");
                    ++this.phase;
                    return false;
                }
                case 4: {
                    NguyenMocC4WestRuntime.showLine(scene, NguyenMocC4WestStoryData.CAPTURE_SUCCESS);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 5: {
                    scene.sourceSetMainTaskProgress(18, "scene3 room5 group0 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn [\u0110\u00f4ng Th\u00e0nh M\u00e3 \u0110\u1ea7u] g\u1eb7p Yafei.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 9;
                    return false;
                }
                case 10: {
                    NguyenMocC4WestRuntime.finish(scene, 5, 0, "capture result1 hide actor5 mainTask18");
                    return true;
                }
                case 20: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 21: {
                    NguyenMocC4WestRuntime.showLine(scene, NguyenMocC4WestStoryData.CAPTURE_RETRY);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            scene.session.story.trace().add("PORTED source scene3 room5 group0 op42 non-capture retry leaves actor5/task17/group intact");
            return true;
        }
    }
}

