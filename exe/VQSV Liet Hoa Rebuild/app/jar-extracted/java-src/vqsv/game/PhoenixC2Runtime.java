/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.Delay;
import vqsv.game.PhoenixC2StoryData;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;

final class PhoenixC2Runtime {
    private static final int REVEAL_SCENE = 1;
    private static final int REVEAL_ROOM = 3;
    private static final int REVEAL_GROUP = 6;
    private static final int ELDER_ROOM = 0;
    private static final int ELDER_GROUP = 10;
    private static final int ELDER_ACTOR = 52;
    private static final int YAFEI_ACTOR = 60;
    private static final int PHOENIX_ACTOR = 62;

    private PhoenixC2Runtime() {
    }

    static Blocking tryStartSophieReveal(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 1 || scene.session.world.currentRoomIndex != 3 || scene.session.story.eventState.sourceEventStateInactive(1, 3, 6) || !scene.session.story.eventState.sourceEventStateComplete(10, 14, 0) || scene.session.story.mainTaskProgress != 29) {
            return null;
        }
        return new SophieReveal();
    }

    static Blocking tryStartElderStory(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 1 || scene.session.world.currentRoomIndex != 0 || ((VqsvPanelRuntime)scene.session.runtime.ui).visible || scene.session.story.eventState.sourceEventStateInactive(1, 0, 10) || !scene.session.story.eventState.sourceEventStateComplete(1, 3, 6) || scene.session.story.mainTaskProgress != 30 || !scene.actorActivationRequested(52)) {
            return null;
        }
        return new ElderStory();
    }

    static void reconcileRoomActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 1 || scene.session.world.currentRoomIndex != 3 || !scene.session.story.eventState.sourceEventStateInactive(1, 3, 6)) {
            return;
        }
        PhoenixC2Runtime.hide(scene, 60);
        PhoenixC2Runtime.hide(scene, 62);
    }

    private static void show(VqsvGameRuntime.Scene scene, int n, int n2) {
        Actor actor = scene.actors[n];
        actor.direction = n2;
        actor.visible = true;
        if (actor.variant == 1 || actor.variant == 18) {
            actor.applyMode(0);
        }
    }

    private static void hide(VqsvGameRuntime.Scene scene, int n) {
        Actor actor;
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (actor != null) {
            actor.visible = false;
            actor.applyMode(0);
        }
    }

    private static void showLine(VqsvGameRuntime.Scene scene, PhoenixC2StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static final class SophieReveal
    implements Blocking {
        private int phase;
        private Blocking wait;

        private SophieReveal() {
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
                    scene.consumeConfirm();
                    PhoenixC2Runtime.show(scene, 60, 0);
                    scene.session.story.trace().add("PORTED source scene1 room3 group6 r0 op15 [10,14,0] pass; r1 op2 actor60 direction0 visible");
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("scene1 room3 group6 r2", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 2: {
                    this.wait = new Lines(PhoenixC2StoryData.REVEAL_OPENING);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    this.wait = new Delay(15);
                    scene.session.story.trace().add("PORTED source scene1 room3 group6 r7 op5 player effect13; r8 op12 wait15");
                    return false;
                }
                case 4: {
                    this.wait = new Lines(PhoenixC2StoryData.HIDE_AND_SEEK);
                    return false;
                }
                case 5: {
                    scene.text = TextBox.openBox("Neil nh\u1eafm m\u1eaft l\u1ea1i.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 6: {
                    this.wait = new ActorTimedMove(60, 0, 4, 10);
                    return false;
                }
                case 7: {
                    this.wait = new ActorTimedMove(60, 1, 4, 16);
                    return false;
                }
                case 8: {
                    this.wait = new Lines(PhoenixC2StoryData.YAFEI_OK);
                    return false;
                }
                case 9: {
                    this.wait = new ActorTimedMove(60, 2, 4, 25);
                    return false;
                }
                case 10: {
                    this.wait = new ActorTimedMove(60, 1, 4, 20);
                    return false;
                }
                case 11: {
                    this.wait = new Lines(PhoenixC2StoryData.RECOGNITION);
                    return false;
                }
                case 12: {
                    scene.text = TextBox.openBox("Yafei b\u1ed7ng b\u1eadt kh\u00f3c.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 13: {
                    this.wait = new Lines(PhoenixC2StoryData.CONFESSION);
                    return false;
                }
                case 14: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 10);
                    return false;
                }
                case 15: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 20);
                    return false;
                }
                case 16: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 28);
                    return false;
                }
                case 17: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 16);
                    return false;
                }
                case 18: {
                    PhoenixC2Runtime.hide(scene, 60);
                    scene.session.story.trace().add("PORTED source scene1 room3 group6 r28 op3 hide actor60 at [220,132]");
                    ++this.phase;
                    return false;
                }
                case 19: {
                    this.wait = new Lines(PhoenixC2StoryData.SOPHIE_DEPARTURE);
                    return false;
                }
                case 20: {
                    this.wait = scene.op9SourceEffect("scene1 room3 group6 r31", 10, 1, 0, 0, 0, 0);
                    return false;
                }
                case 21: {
                    PhoenixC2Runtime.show(scene, 62, 1);
                    scene.session.story.trace().add("PORTED source scene1 room3 group6 r32 op2 actor62 direction1 visible");
                    ++this.phase;
                    return false;
                }
                case 22: {
                    this.wait = new Lines(PhoenixC2StoryData.PHOENIX_GUIDANCE);
                    return false;
                }
                case 23: {
                    PhoenixC2Runtime.hide(scene, 62);
                    scene.session.story.trace().add("PORTED source scene1 room3 group6 r36 op3 hide actor62");
                    ++this.phase;
                    return false;
                }
                case 24: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 8);
                    return false;
                }
                case 25: {
                    this.wait = new Lines(PhoenixC2StoryData.REFLECTION);
                    return false;
                }
                case 26: {
                    if (scene.session.story.mainTaskProgress != 29) {
                        throw new IllegalStateException("PHC-C2 task30 expected task29 actual=" + scene.session.story.mainTaskProgress);
                    }
                    scene.sourceSetMainTaskProgress(30, "scene1 room3 group6 r39 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn [Ph\u01b0\u1ee3ng Chi Th\u1ee7 H\u1ed9 H\u01b0\u01a1ng] h\u01b0\u1edbng tr\u01b0\u1edfng th\u00f4n h\u1ecfi th\u0103m th\u00e2n th\u1ebf Sophie.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 27: {
                    scene.text = TextBox.openBox("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            PhoenixC2Runtime.hide(scene, 60);
            PhoenixC2Runtime.hide(scene, 62);
            scene.session.story.eventState.op14CompleteEvent(1, 3, 6);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source scene1 room3 group6 r41 op14 complete task29->30 player=[232,120] actor60=[220,132] hidden actor62=hidden");
            return true;
        }
    }

    private static final class ElderStory
    implements Blocking {
        private int phase;
        private Blocking wait;

        private ElderStory() {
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
                    scene.consumeActorActivation();
                    scene.session.world.worldEventActor = 52;
                    scene.session.story.trace().add("PORTED source scene1 room0 group10 r0 op15 [1,3,6] pass; r1 op16 actor52 consumed");
                    this.wait = new Lines(PhoenixC2StoryData.ELDER_OPENING);
                    return false;
                }
                case 1: {
                    scene.op5ActorEffect(1, 52, 13, 0, 0);
                    this.wait = new Delay(15);
                    scene.session.story.trace().add("PORTED source scene1 room0 group10 r4 op5 actor52 effect13; r5 op12 wait15");
                    return false;
                }
                case 2: {
                    this.wait = new Lines(PhoenixC2StoryData.ELDER_REVELATION);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    this.wait = new Delay(15);
                    scene.session.story.trace().add("PORTED source scene1 room0 group10 r12 op5 player effect13; r13 op12 wait15");
                    return false;
                }
                case 4: {
                    this.wait = new Lines(PhoenixC2StoryData.ELDER_FAMILY);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    this.wait = new Delay(15);
                    scene.session.story.trace().add("PORTED source scene1 room0 group10 r18 op5 player effect7; r19 op12 wait15");
                    return false;
                }
                case 6: {
                    this.wait = new Lines(PhoenixC2StoryData.ELDER_CONCLUSION);
                    return false;
                }
                case 7: {
                    if (scene.session.story.mainTaskProgress != 30) {
                        throw new IllegalStateException("PHC-C2 task31 expected task30 actual=" + scene.session.story.mainTaskProgress);
                    }
                    scene.sourceSetMainTaskProgress(31, "scene1 room0 group10 r22 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn [H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n] t\u00ecm Sophie.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(1, 0, 10);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source scene1 room0 group10 r23 op14 complete task30->31 Hac Long wharf gate open");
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
            if (this.remaining <= 0) {
                actor.applyMode(0);
                return true;
            }
            actor.direction = this.direction;
            actor.step(this.speed);
            --this.remaining;
            if (this.remaining > 0) {
                return false;
            }
            actor.applyMode(0);
            return true;
        }
    }

    private static final class Lines
    implements Blocking {
        private final PhoenixC2StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        private Lines(PhoenixC2StoryData.Line ... lineArray) {
            this.lines = lineArray;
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
            if (this.index >= this.lines.length) {
                return true;
            }
            PhoenixC2Runtime.showLine(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

