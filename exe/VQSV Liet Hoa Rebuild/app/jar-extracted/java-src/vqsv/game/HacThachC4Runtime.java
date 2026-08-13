/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.Delay;
import vqsv.game.HacThachC4StoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class HacThachC4Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry[] NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC4Runtime.npc(4, 0, "Edern", "..."), HacThachC4Runtime.npc(5, 72, "Binh l\u00ednh H\u1eafc Long", "N\u01a1i n\u00e0y canh gi\u1eef t\u1ed9i ph\u1ea1m quan tr\u1ecdng, nh\u1eefng k\u1ebb kh\u00f4ng ph\u1eadn s\u1ef1 c\u1ea5m b\u00e9n m\u1ea3ng quanh \u0111\u00e2y!"), HacThachC4Runtime.npc(6, 72, "Binh l\u00ednh H\u1eafc Long", "N\u01a1i n\u00e0y canh gi\u1eef t\u1ed9i ph\u1ea1m quan tr\u1ecdng, nh\u1eefng k\u1ebb kh\u00f4ng ph\u1eadn s\u1ef1 c\u1ea5m b\u00e9n m\u1ea3ng quanh \u0111\u00e2y!")};
    private Blocking event;
    private boolean rescueLatched;
    private boolean handoffLatched;
    private boolean capture3Latched;
    private boolean capture4Latched;
    private boolean capture5Latched;
    private boolean barrierLatched;
    private Object roomLoadToken;

    HacThachC4Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 5 && scene.session.world.currentRoomIndex == 6;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (this.roomLoadToken != scene.mapRenderer) {
            this.roomLoadToken = scene.mapRenderer;
            this.event = null;
            this.resetLatches();
            scene.sourceCameraLightAnchorActive = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            HacThachC4Runtime.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-htc-c4");
            scene.session.story.trace().add("PORTED source HTC-C4 runtime active scene5 room6");
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                HacThachC4Runtime.reconcileRoomEntry(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (HacThachC4Runtime.tryTransitions(scene)) {
            return false;
        }
        if (!HacThachC4Runtime.complete(scene, 2) && HacThachC4Runtime.capturesTerminal(scene)) {
            this.start(scene, new StoneUnlock());
            return false;
        }
        this.rescueLatched = this.updateRect(scene, this.rescueLatched, 512, 303, 16, 48, !HacThachC4Runtime.complete(scene, 0) && HacThachC4Runtime.complete(scene, 5, 5, 1), new EdernRescue());
        if (this.event != null) {
            return false;
        }
        this.handoffLatched = this.updateRect(scene, this.handoffLatched, 767, 448, 48, 32, !HacThachC4Runtime.complete(scene, 1) && HacThachC4Runtime.complete(scene, 2) && scene.session.story.mainTaskProgress == 28, new Task29Handoff());
        if (this.event != null) {
            return false;
        }
        this.capture3Latched = this.updateRect(scene, this.capture3Latched, 96, 47, 16, 48, !HacThachC4Runtime.complete(scene, 3), HacThachC4Runtime.capture(3));
        if (this.event != null) {
            return false;
        }
        this.capture4Latched = this.updateRect(scene, this.capture4Latched, 512, 575, 16, 48, !HacThachC4Runtime.complete(scene, 4), HacThachC4Runtime.capture(4));
        if (this.event != null) {
            return false;
        }
        this.capture5Latched = this.updateRect(scene, this.capture5Latched, 608, 49, 16, 48, !HacThachC4Runtime.complete(scene, 5), HacThachC4Runtime.capture(5));
        if (this.event != null) {
            return false;
        }
        this.barrierLatched = this.updateRect(scene, this.barrierLatched, 768, 530, 48, 32, !HacThachC4Runtime.inactive(scene, 6), new BarrierWarning());
        if (this.event != null) {
            return false;
        }
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 2, 3);
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 2, 2, 12);
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 3, 2, 14);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = VqsvSourceNpcDispatchFlow.firstRequested(scene, NPCS);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        scene.tickFreeWorldPlayer();
        scene.clearWorldActorPointerActivation();
        return HacThachC4Runtime.tryTransitions(scene);
    }

    private boolean updateRect(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, boolean bl2, Blocking blocking) {
        boolean bl3 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl3) {
            bl = false;
        }
        if (bl2 && !bl && bl3) {
            this.start(scene, blocking);
            return true;
        }
        return bl;
    }

    private static CaptureBattle capture(int n) {
        if (n == 3) {
            return new CaptureBattle(3, 10, HacThachC4StoryData.CAPTURE_START[0], VqsvBattleEventDescriptor.SCENE5_ROOM6_GROUP3_CAPTURE);
        }
        if (n == 4) {
            return new CaptureBattle(4, 9, HacThachC4StoryData.CAPTURE_START[1], VqsvBattleEventDescriptor.SCENE5_ROOM6_GROUP4_CAPTURE);
        }
        return new CaptureBattle(5, 11, HacThachC4StoryData.CAPTURE_START[2], VqsvBattleEventDescriptor.SCENE5_ROOM6_GROUP5_CAPTURE);
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        this.event = blocking;
    }

    private void resetLatches() {
        this.rescueLatched = false;
        this.handoffLatched = false;
        this.capture3Latched = false;
        this.capture4Latched = false;
        this.capture5Latched = false;
        this.barrierLatched = false;
    }

    private static boolean tryTransitions(VqsvGameRuntime.Scene scene) {
        return scene.trySourceTransition(0, 2, 5, 4, 21) || scene.trySourceTransition(1, 2, 5, 5, 12);
    }

    private static boolean capturesTerminal(VqsvGameRuntime.Scene scene) {
        return HacThachC4Runtime.inactive(scene, 3) && HacThachC4Runtime.inactive(scene, 4) && HacThachC4Runtime.inactive(scene, 5);
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 2, 3);
        if (HacThachC4Runtime.complete(scene, 3)) {
            HacThachC4Runtime.hide(scene, 10, 0);
        }
        if (HacThachC4Runtime.complete(scene, 4)) {
            HacThachC4Runtime.hide(scene, 9, 0);
        }
        if (HacThachC4Runtime.complete(scene, 5)) {
            HacThachC4Runtime.hide(scene, 11, 0);
        }
        if (HacThachC4Runtime.complete(scene, 2)) {
            HacThachC4Runtime.hide(scene, 7, 0);
        }
        if (HacThachC4Runtime.complete(scene, 1)) {
            HacThachC4Runtime.hide(scene, 8, 0);
            HacThachC4Runtime.hide(scene, 12, 1);
        }
    }

    private static void hide(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        scene.actors[n].applyMode(n2);
        scene.actors[n].visible = false;
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n) {
        return HacThachC4Runtime.complete(scene, 5, 6, n);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static boolean inactive(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.story.eventState.sourceEventStateInactive(5, 6, n);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, String string) {
        scene.session.story.eventState.op14CompleteEvent(5, 6, n);
        scene.session.story.trace().add("PORTED source scene5 room6 group" + n + " op14 " + string);
    }

    private static VqsvSourceNpcDispatchFlow.Entry npc(int n, int n2, String string, String string2) {
        return VqsvSourceNpcDispatchFlow.ordinary(n, n2, string, string2);
    }

    private static void show(VqsvGameRuntime.Scene scene, HacThachC4StoryData.Line line) {
        scene.text = line.tip ? TextBox.openBox(line.text) : TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void setPlayerPosition(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.session.world.playerX = n;
        scene.session.world.playerY = n2;
        scene.player.x = n;
        scene.player.y = n2;
        scene.player.visible = true;
        scene.player.applyMode(0);
        scene.session.story.trace().add("PORTED source scene5 room6 group1 op8 player position=[" + n + "," + n2 + "] camera unchanged");
    }

    private static final class StoneUnlock
    implements Blocking {
        private int phase;
        private Blocking wait;

        private StoneUnlock() {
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
                this.wait = SourceLightCameraPan.toActor(7, 8);
                return false;
            }
            if (this.phase == 1) {
                scene.op56ActorVisibility(1, new int[]{7}, new int[]{0});
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = SourceLightCameraPan.toPoint(scene.player.x, scene.player.y, 8);
                return false;
            }
            if (this.phase == 3) {
                scene.session.story.eventState.op23MarkEventComplete(5, 6, 6);
                scene.session.story.trace().add("PORTED source scene5 room6 group2 op23 [5,6,6]");
                ++this.phase;
                return false;
            }
            if (this.phase == 4) {
                scene.text = TextBox.openBox("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 mang theo H\u1eafc Tinh Th\u1ea1ch.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            HacThachC4Runtime.finish(scene, 2, "all capture groups terminal hide actor7 release group6");
            return true;
        }
    }

    private static final class EdernRescue
    implements Blocking {
        private int phase;
        private Blocking wait;

        private EdernRescue() {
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
                this.wait = new Lines(HacThachC4StoryData.EDERN_RESCUE, 0, 3);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(3, 4, 4);
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(HacThachC4StoryData.EDERN_RESCUE, 3, 6);
                return false;
            }
            if (this.phase == 3) {
                scene.op5ActorEffect(1, 4, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 4) {
                this.wait = new Delay(15);
                return false;
            }
            if (this.phase == 5) {
                this.wait = new Lines(HacThachC4StoryData.EDERN_RESCUE, 6, 10);
                return false;
            }
            if (this.phase == 6) {
                scene.session.world.sourceWorldFlags.add(3);
                scene.text = TextBox.openBox("\u0110\u1ea1t \u0111\u01b0\u1ee3c: Gi\u1ea5y dai th\u01b0\u1ee3ng");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 7) {
                scene.text = TextBox.openBox("Tr\u1edf v\u1ec1 giao cho Jani Las.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            HacThachC4Runtime.finish(scene, 0, "Edern rescue op20 add flag3");
            return true;
        }
    }

    private static final class Task29Handoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task29Handoff() {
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
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("scene5 room6 group1", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 1: {
                    HacThachC4Runtime.setPlayerPosition(scene, 786, 465);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new PlayerAnimation(2, 0);
                    return false;
                }
                case 3: {
                    Actor actor = scene.actors[12];
                    actor.visible = true;
                    actor.direction = 2;
                    actor.applyMode(1);
                    scene.session.story.trace().add("PORTED source scene5 room6 group1 op2 actor12 direction2 state1 visible");
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("scene5 room6 group1", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(HacThachC4StoryData.TASK29_HANDOFF, 0, 1);
                    return false;
                }
                case 6: {
                    scene.op56ActorVisibility(1, new int[]{8}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Lines(HacThachC4StoryData.TASK29_HANDOFF, 1, 2);
                    return false;
                }
                case 8: {
                    this.wait = new PlayerAnimation(0, 0);
                    return false;
                }
                case 9: {
                    this.wait = new Lines(HacThachC4StoryData.TASK29_HANDOFF, 2, 14);
                    return false;
                }
                case 10: {
                    this.wait = new Lines(HacThachC4StoryData.TASK29_HANDOFF, 14, 15);
                    return false;
                }
                case 11: {
                    this.wait = new Lines(HacThachC4StoryData.TASK29_HANDOFF, 15, 17);
                    return false;
                }
                case 12: {
                    this.wait = new ActorTimedMove(12, 2, 4, 4);
                    return false;
                }
                case 13: {
                    HacThachC4Runtime.hide(scene, 12, 1);
                    scene.session.story.trace().add("PORTED source scene5 room6 group1 op3 actor12 state1");
                    ++this.phase;
                    return false;
                }
                case 14: {
                    scene.text = TextBox.openBox("L\u1ea5y \u0111\u01b0\u1ee3c H\u1eafc Tinh Th\u1ea1ch.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 15: {
                    if (scene.session.story.mainTaskProgress != 28) {
                        throw new IllegalStateException("HTC-C4 task29 expected task28 actual=" + scene.session.story.mainTaskProgress);
                    }
                    scene.session.story.eventState.op23MarkEventComplete(1, 3, 2);
                    scene.session.story.trace().add("PORTED source scene5 room6 group1 op23 [1,3,2]");
                    scene.sourceSetMainTaskProgress(29, "scene5 room6 group1 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn [Ph\u01b0\u1ee3ng Ho\u00e0ng Di T\u00edch] t\u00ecm H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            HacThachC4Runtime.finish(scene, 1, "task28->29 and Phoenix barrier release");
            return true;
        }
    }

    private static final class CaptureBattle
    implements Blocking {
        private final int group;
        private final int actorId;
        private final HacThachC4StoryData.Line startLine;
        private final VqsvBattleEventDescriptor descriptor;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private CaptureBattle(int n, int n2, HacThachC4StoryData.Line line, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            this.group = n;
            this.actorId = n2;
            this.startLine = line;
            this.descriptor = vqsvBattleEventDescriptor;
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
                this.wait = new Lines(this.startLine);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "htc-c4-capture-group" + this.group);
                    this.battle = HacThachC4Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "htc-c4-capture-group" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (scene.battleResultIndex == 1) {
                    this.phase = 3;
                    return false;
                }
                if (scene.battleResultIndex == 0) {
                    this.phase = 10;
                    return false;
                }
                scene.session.story.trace().add("PORTED source HTC-C4 capture group=" + this.group + " result=" + scene.battleResultIndex + " leaves actor visible and group retryable");
                return true;
            }
            if (this.phase == 3) {
                this.wait = new Lines(HacThachC4StoryData.CAPTURE_SUCCESS);
                return false;
            }
            if (this.phase == 4) {
                scene.op56ActorVisibility(1, new int[]{this.actorId}, new int[]{0});
                ++this.phase;
                return false;
            }
            if (this.phase == 5) {
                HacThachC4Runtime.finish(scene, this.group, "capture result1 hide actor=" + this.actorId);
                return true;
            }
            if (this.phase == 10) {
                this.wait = new Lines(HacThachC4StoryData.CAPTURE_RETRY);
                return false;
            }
            if (this.phase == 11) {
                this.wait = scene.op10PlayerTimedAction(1, 4, 4);
                return false;
            }
            scene.session.story.trace().add("PORTED source HTC-C4 capture group=" + this.group + " op42 non-capture retry actor=" + this.actorId);
            return true;
        }
    }

    private static final class BarrierWarning
    implements Blocking {
        private int phase;
        private Blocking wait;

        private BarrierWarning() {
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
                this.wait = new Lines(HacThachC4StoryData.BARRIER);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene5 room6 group6 op42 retryable barrier");
            return true;
        }
    }

    private static final class ActorTimedMove
    implements Blocking {
        private final int actorId;
        private final int direction;
        private final int speed;
        private int remaining;
        private boolean started;

        private ActorTimedMove(int n, int n2, int n3, int n4) {
            this.actorId = n;
            this.direction = n2;
            this.speed = n3;
            this.remaining = n4;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor = scene.actors[this.actorId];
            if (!this.started) {
                this.started = true;
                actor.visible = true;
                actor.direction = this.direction;
                actor.applyMode(3);
                return false;
            }
            if (this.remaining-- <= 0) {
                actor.applyMode(0);
                return true;
            }
            actor.direction = this.direction;
            actor.step(this.speed);
            return false;
        }
    }

    private static final class PlayerAnimation
    implements Blocking {
        private final int state;
        private final int direction;
        private int waited;
        private boolean started;

        private PlayerAnimation(int n, int n2) {
            this.state = n;
            this.direction = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.player.direction = this.direction;
                scene.player.applyMode(this.state);
                return false;
            }
            if (!scene.player.consumeCycleComplete() && !scene.player.anim.isOnLastFrame() && this.waited++ <= 45) {
                return false;
            }
            scene.player.applyMode(0);
            return true;
        }
    }

    private static final class SourceLightCameraPan
    implements Blocking {
        private final int actorId;
        private final int targetX;
        private final int targetY;
        private final int speed;
        private final boolean releaseAtTarget;
        private boolean started;

        private SourceLightCameraPan(int n, int n2, int n3, int n4, boolean bl) {
            this.actorId = n;
            this.targetX = n2;
            this.targetY = n3;
            this.speed = n4;
            this.releaseAtTarget = bl;
        }

        private static SourceLightCameraPan toActor(int n, int n2) {
            return new SourceLightCameraPan(n, 0, 0, n2, false);
        }

        private static SourceLightCameraPan toPoint(int n, int n2, int n3) {
            return new SourceLightCameraPan(-1, n, n2, n3, true);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            boolean bl;
            if (!this.started) {
                this.started = true;
                if (!scene.sourceCameraLightAnchorActive) {
                    scene.sourceCameraLightAnchorX = scene.player.x;
                    scene.sourceCameraLightAnchorY = scene.player.y;
                    scene.sourceCameraLightAnchorActive = true;
                }
                return false;
            }
            int n = this.actorId >= 0 ? scene.actors[this.actorId].x : this.targetX;
            int n2 = this.actorId >= 0 ? scene.actors[this.actorId].y : this.targetY;
            int n3 = n - scene.sourceCameraLightAnchorX;
            int n4 = n2 - scene.sourceCameraLightAnchorY;
            int n5 = (int)Math.sqrt(n3 * n3 + n4 * n4);
            if (this.speed <= 0 || n5 <= this.speed) {
                scene.sourceCameraLightAnchorX = n;
                scene.sourceCameraLightAnchorY = n2;
            } else {
                scene.sourceCameraLightAnchorX += n3 * this.speed / n5;
                scene.sourceCameraLightAnchorY += n4 * this.speed / n5;
            }
            scene.setCameraCenter(scene.sourceCameraLightAnchorX, scene.sourceCameraLightAnchorY);
            boolean bl2 = bl = scene.sourceCameraLightAnchorX == n && scene.sourceCameraLightAnchorY == n2;
            if (bl && this.releaseAtTarget) {
                scene.sourceCameraLightAnchorActive = false;
            }
            return bl;
        }
    }

    private static final class Lines
    implements Blocking {
        private final HacThachC4StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(HacThachC4StoryData.Line line) {
            this(new HacThachC4StoryData.Line[]{line}, 0, 1);
        }

        private Lines(HacThachC4StoryData.Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(HacThachC4StoryData.Line[] lineArray, int n, int n2) {
            this.lines = lineArray;
            this.index = n;
            this.end = Math.min(n2, lineArray.length);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
            }
            if (this.index >= this.end) {
                return true;
            }
            HacThachC4Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

