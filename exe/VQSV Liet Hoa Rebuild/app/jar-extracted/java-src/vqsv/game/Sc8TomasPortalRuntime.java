/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class Sc8TomasPortalRuntime {
    private static final int FUTURE_SCENE = 8;
    private static final int FUTURE_ROOM = 0;
    private static final int FUTURE_GROUP = 5;
    private static final int FUTURE_RECONCILE_GROUP = 6;
    private static final int FUTURE_TOMAS = 33;
    private static final int PAST_SCENE = 7;
    private static final int PAST_ROOM = 2;
    private static final int PAST_GROUP = 2;
    private static final int PAST_RECONCILE_GROUP = 8;
    private static final int PAST_TOMAS = 62;
    private static final String PORTAL_EXPLANATION = "Tr\u1eddi v\u00e0 \u0111\u1ea5t v\u1ed7n d\u0129 chia kh\u00f4ng gian th\u00e0nh hai c\u1ef1c. Kh\u00f4ng gian th\u00e1nh th\u00fa t\u1ee5 h\u1ed9i m\u1edf c\u00e1nh c\u1eeda Th\u1eddi Gian Thi\u00ean Kh\u1ea3i Chi M\u00f4n. L\u1ebd n\u00e0o ph\u1ea3i v\u1ec1 Thi\u00ean \u0110\u1ecba Chi S\u01a1 sao?";
    private static final String[] PORTAL_OPTIONS = new String[]{"\u0110\u00fang v\u1eady", "T\u1ea1m th\u1eddi ch\u01b0a th\u1ec3 \u0111i"};
    private Blocking event;

    Sc8TomasPortalRuntime() {
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    boolean tryHandleFuture(VqsvGameRuntime.Scene scene) {
        if (!Sc8TomasPortalRuntime.room(scene, 8, 0)) {
            return false;
        }
        if (this.tickActive(scene)) {
            return true;
        }
        if (Sc8TomasPortalRuntime.op15Ready(scene, 7, 2, 2) && Sc8TomasPortalRuntime.dispatchable(scene, 8, 0, 6)) {
            this.start(scene, new ReconcileEvent(true));
            return true;
        }
        if (Sc8TomasPortalRuntime.dispatchable(scene, 8, 0, 5) && scene.actorActivationRequested(33)) {
            this.start(scene, new PortalChoice(true));
            return true;
        }
        return false;
    }

    boolean tryHandlePast(VqsvGameRuntime.Scene scene) {
        if (!Sc8TomasPortalRuntime.room(scene, 7, 2)) {
            return false;
        }
        this.reconcileActors(scene);
        if (this.tickActive(scene)) {
            return true;
        }
        if (Sc8TomasPortalRuntime.op15Ready(scene, 8, 0, 5) && Sc8TomasPortalRuntime.dispatchable(scene, 7, 2, 8)) {
            this.start(scene, new ReconcileEvent(false));
            return true;
        }
        if (Sc8TomasPortalRuntime.dispatchable(scene, 7, 2, 2) && scene.actorActivationRequested(62)) {
            this.start(scene, new PortalChoice(false));
            return true;
        }
        return false;
    }

    void reconcileActors(VqsvGameRuntime.Scene scene) {
        if (!Sc8TomasPortalRuntime.room(scene, 7, 2) || !Sc8TomasPortalRuntime.inactive(scene, 7, 2, 6)) {
            return;
        }
        Actor actor = Sc8TomasPortalRuntime.actor(scene, 62);
        if (actor != null) {
            actor.visible = true;
            actor.direction = 0;
            actor.applyMode(0);
        }
    }

    private boolean tickActive(VqsvGameRuntime.Scene scene) {
        if (this.event == null) {
            return false;
        }
        if (this.event.tick(scene)) {
            this.event = null;
            this.reconcileActors(scene);
            scene.sourceRefreshBqTaskMarkers();
        }
        return true;
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
        scene.session.story.trace().add("PORTED source SC8 Tomas portal start=" + blocking.getClass().getSimpleName() + " room=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source SC8 Tomas portal event=[" + n + "," + n2 + "," + n3 + "] terminal via opcode6/op14 " + string);
    }

    private static void retire(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op77RetireEvent(n, n2, n3);
        scene.session.story.trace().add("PORTED source SC8 Tomas portal op77 event=[" + n + "," + n2 + "," + n3 + "] " + string);
    }

    private static void repeat(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op42RepeatEvent(n, n2, n3);
        scene.session.story.trace().add("PORTED source SC8 Tomas portal op42 event=[" + n + "," + n2 + "," + n3 + "] state4/repeatable " + string);
    }

    private static void transfer(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5, int n6, String string) {
        scene.prepareTransition(n4, n5, 240, 320, n6);
        scene.markWorldTransition(n, n2, n3);
        scene.loadWorldRoom(n, n2, n4, n5);
        scene.setPlayerPositionApprox(n4, n5);
        scene.player.direction = n6;
        scene.player.applyMode(0);
        scene.player.visible = true;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source SC8 Tomas portal atomic op22/opcode6 target=[" + n + "," + n2 + "," + n3 + "] player=[" + n4 + "," + n5 + "] direction=" + n6 + " viewport=[240,320] reason=" + string);
    }

    private static void show(VqsvGameRuntime.Scene scene, String string) {
        scene.text = TextBox.dialog(scene.font, "Tomas", string, -1, 0);
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
    }

    private static boolean room(VqsvGameRuntime.Scene scene, int n, int n2) {
        return scene.session.world.currentSceneId == n && scene.session.world.currentRoomIndex == n2;
    }

    private static boolean inactive(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateInactive(n, n2, n3);
    }

    private static boolean dispatchable(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateDispatchable(n, n2, n3);
    }

    private static boolean op15Ready(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.op15CheckEventState(n, n2, n3);
    }

    private static final class ReconcileEvent
    implements Blocking {
        private final boolean future;
        private Blocking wait;
        private int phase;

        ReconcileEvent(boolean bl) {
            this.future = bl;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 0) {
                if (this.future) {
                    Sc8TomasPortalRuntime.retire(scene, 8, 0, 5, "8:0:g6 prerequisite 7:2:g2 terminal");
                } else {
                    Sc8TomasPortalRuntime.retire(scene, 7, 2, 2, "7:2:g8 prerequisite 8:0:g5 terminal");
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op9SourceEffect(this.future ? "SC8 8:0:g6 return reconciliation fade-in" : "SC8 7:2:g8 return reconciliation fade-in", 1, 0, 0, 0, 0, 0);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.future) {
                Sc8TomasPortalRuntime.finish(scene, 8, 0, 6, "retire g5 after 7:2:g2 return");
            } else {
                Sc8TomasPortalRuntime.finish(scene, 7, 2, 8, "retire g2 after 8:0:g5 return");
            }
            return true;
        }
    }

    private static final class PortalChoice
    implements Blocking {
        private final boolean fromFuture;
        private final ChoiceInput choice = new ChoiceInput();
        private Blocking wait;
        private int phase;
        private int selected = -1;

        PortalChoice(boolean bl) {
            this.fromFuture = bl;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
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
                    Sc8TomasPortalRuntime.show(scene, Sc8TomasPortalRuntime.PORTAL_EXPLANATION);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 1: {
                    this.choice.open(scene, PORTAL_OPTIONS);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    Integer n = this.choice.poll(scene);
                    if (n == null) {
                        return false;
                    }
                    this.selected = n < 0 ? 1 : n;
                    scene.session.story.trace().add("PORTED source SC8 Tomas portal choice=" + this.selected + " fromFuture=" + this.fromFuture);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    if (this.selected != 0) {
                        Sc8TomasPortalRuntime.show(scene, this.fromFuture ? "\u1eea." : "\u1eeam.");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        return false;
                    }
                    if (this.fromFuture) {
                        Sc8TomasPortalRuntime.retire(scene, 7, 2, 8, "8:0:g5 affirmative branch");
                    } else {
                        Sc8TomasPortalRuntime.retire(scene, 8, 0, 6, "7:2:g2 affirmative branch");
                    }
                    ++this.phase;
                    return false;
                }
                case 4: {
                    if (this.selected != 0) {
                        Sc8TomasPortalRuntime.repeat(scene, this.fromFuture ? 8 : 7, this.fromFuture ? 0 : 2, this.fromFuture ? 5 : 2, "declined portal choice");
                        return true;
                    }
                    this.wait = scene.op9SourceEffect(this.fromFuture ? "SC8 8:0:g5 Tomas portal fade-out" : "SC8 7:2:g2 Tomas portal fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
            }
            if (this.fromFuture) {
                Sc8TomasPortalRuntime.repeat(scene, 8, 0, 5, "affirmative transfer to 7:2 actor60");
                Sc8TomasPortalRuntime.transfer(scene, 7, 2, 60, 262, 262, 0, "8:0:g5 op22/opcode6");
            } else {
                Sc8TomasPortalRuntime.repeat(scene, 7, 2, 2, "affirmative transfer to 8:0 actor0");
                Sc8TomasPortalRuntime.transfer(scene, 8, 0, 0, 144, 160, 2, "7:2:g2 op22/opcode6");
            }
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

        void open(VqsvGameRuntime.Scene scene, String[] stringArray) {
            this.up = scene.keyUp;
            this.down = scene.keyDown;
            this.left = scene.keyLeft;
            this.right = scene.keyRight;
            scene.choice = ChoiceBox.optionUi(0, stringArray);
        }

        Integer poll(VqsvGameRuntime.Scene scene) {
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
}

