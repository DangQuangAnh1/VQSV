/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Scene2Room1FreeWorld;
import vqsv.game.TimedAction;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class T42To48EpilogueRuntime {
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private static final Line[] G3_OPENING = new Line[]{T42To48EpilogueRuntime.l("XianLa", "T\u1eeb khi c\u00f2n l\u00e0 \u0111\u1ee9a tr\u1ebb \u0111\u00e3 th\u1ea5y c\u1eadu \u1edf n\u01a1i n\u00e0y, m\u1ecdi th\u1ee9 t\u1ed1t \u0111\u1eb9p ch\u1ee9?"), T42To48EpilogueRuntime.l("Neil", "\u1eea, r\u1ea5t t\u1ed1t.")};
    private static final Line[] G3_MIDDLE = new Line[]{T42To48EpilogueRuntime.l("XianLa", "N\u00f3i v\u1eady l\u00e0 \u00fd g\u00ec nh\u1ec9? C\u00f2n nhi\u1ec1u \u0111i\u1ec1u th\u00fa v\u1ecb h\u01a1n \u0111\u1ec3 l\u00e0m m\u00e0."), T42To48EpilogueRuntime.l("Neil", "\u1eea, Thi\u00ean Gi\u1edbi bi\u1ebfn h\u00f3a th\u1eadt s\u1ef1 r\u1ea5t l\u1edbn."), T42To48EpilogueRuntime.l("XianLa", "Ha ha b\u00e0 m\u1ee5 n\u00f3i tr\u01b0\u1edbc khi ta sinh ra, cu\u1ed9c s\u1ed1ng Thi\u00ean Gi\u1edbi \u0111\u00e3 h\u00ecnh th\u00e0nh kh\u00f4ng thay \u0111\u1ed5i, con ng\u01b0\u1eddi c\u00f3 m\u1ed9t cu\u1ed9c s\u1ed1ng l\u00e2u d\u00e0i nh\u01b0ng l\u1ea1i c\u1ea3m th\u1ea5y th\u1edd \u01a1. Hi\u1ec7n t\u1ea1i v\u00e0 qu\u00e1 kh\u1ee9 kh\u00f4ng gi\u1ed1ng nhau!"), T42To48EpilogueRuntime.l("Neil", "Bi\u1ebft t\u1ea1i sao kh\u00f4ng?"), T42To48EpilogueRuntime.l("XianLa", "\u0110\u1eebng coi th\u01b0\u1eddng ta! Ta \u0111\u01b0\u01a1ng nhi\u00ean bi\u1ebft! Ch\u00ednh b\u1edfi hai v\u1ecb th\u1ea7n H\u1eafc B\u1ea1ch \u0111em tr\u1eadt t\u1ef1 c\u00f9ng h\u1ed7n lo\u1ea1n chia \u0111\u1ec1u cho tr\u1eddi \u0111\u1ea5t, l\u00e0m cho Thi\u00ean Gi\u1edbi c\u00f3 bi\u1ebfn h\u00f3a c\u00f9ng sinh c\u01a1, l\u00e0m cho \u0110\u1ecba Gi\u1edbi c\u00f3 tr\u1eadt t\u1ef1 c\u00f9ng quy ph\u1ea1m"), T42To48EpilogueRuntime.l("Neil", "Ngoan l\u1eafm. Ha ha"), T42To48EpilogueRuntime.l("XianLa", "Hey hey...")};
    private static final Line[] G3_END = new Line[]{T42To48EpilogueRuntime.l("XianLa", "Tr\u1ee9ng! Tr\u1ee9ng s\u1eafp n\u1edf r\u1ed3i k\u00eca! A a!!")};
    private static final String G5_NARRATIVE = "Sophie, cu\u1ed1i c\u00f9ng n\u00e0ng \u0111\u00e3 ho\u00e0n th\u00e0nh s\u1ee9 m\u1ea1ng. Ta c\u0169ng v\u1eady r\u1ed1t c\u1ee5c \u0111\u00e3 \u0111\u1ee3i \u0111\u01b0\u1ee3c. (Sophie: Neil t\u00ecm Sophie th\u1eadt kh\u1ed5 c\u1ef1c, l\u00fac n\u00e0y \u0111\u00e2y, Sophie mu\u1ed1n tr\u1edf l\u1ea1i l\u00e0 ch\u00ednh m\u00ecnh. Neil ch\u1ec9 c\u1ea7n nh\u1eafm m\u1eaft l\u1ea1i ch\u1edd Sophie th\u00ec t\u1ed1t r\u1ed3i.) Sophie, ...";
    private static final Line[] G11_OPENING = new Line[]{T42To48EpilogueRuntime.l("Tr\u01b0\u1edfng th\u00f4n", "M\u1edbi v\u1eeba v\u1ec1 n\u1eeda n\u0103m l\u1ea1i mu\u1ed1n \u0111i sao?"), T42To48EpilogueRuntime.l("Neil", "Tr\u01b0\u1edbc kia ta v\u00e0 Sophie \u0111\u1ec1u qu\u00e1 v\u1ed9i v\u00e0ng. Gi\u1edd ta mu\u1ed1n \u0111\u01b0\u1ee3c kh\u00e1m ph\u00e1 m\u1ecdi ng\u00f3c ng\u00e1ch c\u1ee7a th\u1ebf gi\u1edbi, t\u1eadp h\u1ee3p \u0111\u1ee7 t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt c\u00f9ng huy hi\u1ec7u."), T42To48EpilogueRuntime.l("Tr\u01b0\u1edfng th\u00f4n", "Ha ha, nghe r\u1ea5t l\u00e3ng m\u1ea1n.")};
    private static final Line[] G11_REST = new Line[]{T42To48EpilogueRuntime.l("Neil", "Ha ha, K\u1ef3 th\u1eadt m\u1ee5c \u0111\u00edch c\u1ee7a ch\u00fang ta l\u00e0 Ho\u00e0ng Kim huy hi\u1ec7u ..."), T42To48EpilogueRuntime.l("Tr\u01b0\u1edfng th\u00f4n", " \u0110\u00fang l\u00e0 c\u00f3 nghe n\u00f3i \u0111\u1ebfn Ho\u00e0ng Kim huy hi\u1ec7u,..."), T42To48EpilogueRuntime.l("Neil", "\u1eea, Ho\u00e0ng Kim huy hi\u1ec7u ch\u1ec9 c\u00f3 m\u1ed9t, do ng\u01b0\u1eddi \u0111\u1ee9ng \u0111\u1ea7u t\u1ea5t c\u1ea3 nh\u1eefng hu\u1ea5n luy\u1ec7n s\u01b0 s\u1ee7ng v\u1eadt li\u00ean minh vi \u0111\u1ea1i l\u1ee5c n\u00e0y n\u1eafm gi\u1eef. Ch\u1ec9 c\u00f3 t\u1eadp h\u1ee3p \u0111\u1ee7 t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt tr\u00ean th\u1ebf gi\u1edbi m\u1edbi c\u00f3 th\u1ec3 \u0111\u01b0\u1ee3c trao t\u1eb7ng."), T42To48EpilogueRuntime.l("Tr\u01b0\u1edfng th\u00f4n", "Cho n\u00ean, c\u00e1c ng\u01b0\u01a1i ph\u1ea3i chu\u1ea9n b\u1ecb l\u00ean \u0111\u01b0\u1eddng thu th\u1eadp s\u1ee7ng v\u1eadt \u0111i."), T42To48EpilogueRuntime.l("Neil", "\u1eea."), T42To48EpilogueRuntime.l("Tr\u01b0\u1edfng th\u00f4n", "Ti\u1ec3u t\u01b0 ng\u01b0\u01a1i ta kh\u00f4ng n\u00f3i nh\u01b0ng Sophie th\u00ec..."), T42To48EpilogueRuntime.l("Sophie", "Kh\u00f4ng c\u00f3 v\u1ea5n \u0111\u1ec1 g\u00ec \u0111\u00e2u"), T42To48EpilogueRuntime.l("Neil", "\u0110\u00fang ro\u00e0i! Sophie tr\u00f4ng nh\u1ecf b\u00e9 th\u1ebf nh\u01b0ng l\u00e0 c\u00e1o s\u1ed1ng ng\u00e0n v\u1ea1n n\u0103m ro\u00e0i. Ha ha!"), T42To48EpilogueRuntime.l("Sophie", "Neil! Mu\u1ed1n ch\u1ebft h\u1ea3!"), T42To48EpilogueRuntime.l("Neil", "Ha ha!")};
    private static final String TASK48 = "T\u1eadp h\u1ee3p \u0111\u1ee7 t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt r\u1ed3i t\u00ecm li\u00ean minh s\u1ee9 gi\u1ea3 \u0111\u1ea1t \u0111\u01b0\u1ee3c Ho\u00e0ng Kim huy hi\u1ec7u.";

    T42To48EpilogueRuntime() {
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        if (this.event != null) {
            return true;
        }
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 7 && n2 == 2) {
            return T42To48EpilogueRuntime.inactive(scene, 8, 6, 2) && !T42To48EpilogueRuntime.inactive(scene, 7, 2, 3) || T42To48EpilogueRuntime.inactive(scene, 7, 2, 3) && !T42To48EpilogueRuntime.inactive(scene, 7, 2, 4) || T42To48EpilogueRuntime.inactive(scene, 7, 2, 4) && !T42To48EpilogueRuntime.inactive(scene, 7, 2, 5);
        }
        if (n == 1 && n2 == 0) {
            return T42To48EpilogueRuntime.inactive(scene, 7, 2, 5) && !T42To48EpilogueRuntime.inactive(scene, 1, 0, 11);
        }
        if (n == 1 && n2 == 2) {
            return T42To48EpilogueRuntime.inactive(scene, 1, 0, 11) && !T42To48EpilogueRuntime.inactive(scene, 1, 2, 4);
        }
        return false;
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.owns(scene)) {
            throw new IllegalStateException("T42-48 epilogue invoked outside pending boundary");
        }
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.event = null;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "t42-48-epilogue-room-entry");
            T42To48EpilogueRuntime.reconcileActors(scene);
            scene.sourceRefreshBqTaskMarkers();
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                T42To48EpilogueRuntime.reconcileActors(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 7 && n2 == 2) {
            if (T42To48EpilogueRuntime.inactive(scene, 8, 6, 2) && !T42To48EpilogueRuntime.inactive(scene, 7, 2, 3)) {
                this.start(scene, new EggCrackG3());
            } else if (T42To48EpilogueRuntime.inactive(scene, 7, 2, 3) && !T42To48EpilogueRuntime.inactive(scene, 7, 2, 4)) {
                this.start(scene, new HatchG4());
            } else if (T42To48EpilogueRuntime.inactive(scene, 7, 2, 4) && !T42To48EpilogueRuntime.inactive(scene, 7, 2, 5)) {
                this.start(scene, new EndingG5());
            }
        } else if (n == 1 && n2 == 0) {
            this.start(scene, new HalfYearDepartureG11());
        } else if (n == 1 && n2 == 2) {
            this.start(scene, new Task48HandoffG4());
        }
        return false;
    }

    static void reconcileLegacyProgress(VqsvGameRuntime.Scene scene) {
        if (T42To48EpilogueRuntime.inactive(scene, 1, 2, 4) && scene.session.story.mainTaskProgress < 48) {
            scene.sourceSetMainTaskProgress(48, "T42-48-A6 legacy reconciliation from terminal 1:2:g4");
        }
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
        scene.session.story.trace().add("PORTED source T42-48-A6 atomic epilogue owner start " + blocking.getClass().getSimpleName());
    }

    private static void reconcileActors(VqsvGameRuntime.Scene scene) {
        if (!T42To48EpilogueRuntime.room(scene, 7, 2)) {
            return;
        }
        if (T42To48EpilogueRuntime.inactive(scene, 7, 2, 5)) {
            T42To48EpilogueRuntime.hidePlayer(scene);
            T42To48EpilogueRuntime.hide(scene, 65, 66, 67, 68, 69, 70, 71);
            T42To48EpilogueRuntime.show(scene, 72, 3, 1);
            T42To48EpilogueRuntime.show(scene, 73, 1, 1);
            T42To48EpilogueRuntime.show(scene, 62, 0, 2);
            return;
        }
        if (T42To48EpilogueRuntime.inactive(scene, 7, 2, 4)) {
            T42To48EpilogueRuntime.hide(scene, 60);
            T42To48EpilogueRuntime.show(scene, 65, 3, 1);
            T42To48EpilogueRuntime.show(scene, 66, 0, 1);
            T42To48EpilogueRuntime.show(scene, 67, 2, 1);
            T42To48EpilogueRuntime.show(scene, 68, 2, 1);
            T42To48EpilogueRuntime.show(scene, 69, 2, 1);
            T42To48EpilogueRuntime.show(scene, 70, 0, 1);
            T42To48EpilogueRuntime.show(scene, 71, 0, 1);
            T42To48EpilogueRuntime.show(scene, 72, 0, 3);
            return;
        }
        if (T42To48EpilogueRuntime.inactive(scene, 7, 2, 3)) {
            T42To48EpilogueRuntime.show(scene, 65, 3, 1);
            T42To48EpilogueRuntime.show(scene, 60, 0, 1);
            T42To48EpilogueRuntime.hide(scene, 62);
        }
    }

    private static Blocking flash(VqsvGameRuntime.Scene scene, String string) {
        return scene.op9SourceEffect("T42-48-A6 " + string, 10, 1, 0, 0, 0, 0);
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
        scene.session.runtime.activity = new Scene2Room1FreeWorld();
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source T42-48-A6 atomic transfer target=[" + n + "," + n2 + "," + n3 + "] player=[" + n4 + "," + n5 + "] direction=" + n6 + " " + string);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source T42-48-A6 event=[" + n + "," + n2 + "," + n3 + "] op14 " + string);
    }

    private static void show(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        Actor actor = T42To48EpilogueRuntime.actor(scene, n);
        if (actor == null) {
            return;
        }
        actor.visible = true;
        actor.direction = n3;
        actor.applyMode(n2);
    }

    private static void hide(VqsvGameRuntime.Scene scene, int ... nArray) {
        for (int n : nArray) {
            Actor actor = T42To48EpilogueRuntime.actor(scene, n);
            if (actor == null) continue;
            actor.visible = false;
            actor.applyMode(0);
        }
    }

    private static void hidePlayer(VqsvGameRuntime.Scene scene) {
        scene.player.visible = false;
        scene.player.applyMode(0);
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

    private static Line l(String string, String string2) {
        return new Line(string, string2, -1);
    }

    private static final class EggCrackG3
    extends Phased {
        private EggCrackG3() {
        }

        @Override
        protected boolean step(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    T42To48EpilogueRuntime.show(scene, 65, 3, 1);
                    T42To48EpilogueRuntime.show(scene, 60, 0, 1);
                    scene.op56ActorVisibility(1, new int[]{62}, new int[]{2});
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 7:2:g3 fade-in", 1, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
                case 2: {
                    this.wait = new Lines(G3_OPENING);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(1, 65, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(1, 65, 4, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(G3_MIDDLE);
                    return false;
                }
                case 8: {
                    scene.text = TextBox.taskTip("B\u1ed7ng xu\u1ea5t hi\u1ec7n v\u1ebft r\u1ea1n tr\u00ean tr\u1ee9ng.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 9: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 10: {
                    this.wait = new Lines(G3_END);
                    return false;
                }
                case 11: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 7:2:g3 fade-out", 2, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
            }
            T42To48EpilogueRuntime.finish(scene, 7, 2, 3, "egg crack after 8:6:g2");
            return true;
        }
    }

    private static final class HatchG4
    extends Phased {
        private HatchG4() {
        }

        @Override
        protected boolean step(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    scene.setPlayerPositionApprox(257, 230);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new ActorCycle(-1, 0, 1);
                    return false;
                }
                case 2: {
                    T42To48EpilogueRuntime.show(scene, 65, 3, 1);
                    T42To48EpilogueRuntime.show(scene, 66, 0, 1);
                    T42To48EpilogueRuntime.show(scene, 67, 2, 1);
                    T42To48EpilogueRuntime.show(scene, 68, 2, 1);
                    T42To48EpilogueRuntime.show(scene, 69, 2, 1);
                    T42To48EpilogueRuntime.show(scene, 70, 0, 1);
                    T42To48EpilogueRuntime.show(scene, 71, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 7:2:g4 fade-in", 1, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
                case 4: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 5: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 1");
                    return this.waitOrAdvance();
                }
                case 6: {
                    T42To48EpilogueRuntime.hide(scene, 72);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    T42To48EpilogueRuntime.show(scene, 60, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    for (int i = 65; i <= 73; ++i) {
                        scene.op5ActorEffect(1, i, 7, 0, 0);
                    }
                    scene.session.story.trace().add("PORTED source T42-48-A6 7:2:g4 op72 actors65-73 anim7");
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 2");
                    return this.waitOrAdvance();
                }
                case 10: {
                    T42To48EpilogueRuntime.show(scene, 72, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 11: {
                    T42To48EpilogueRuntime.hide(scene, 60);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 3");
                    return this.waitOrAdvance();
                }
                case 13: {
                    T42To48EpilogueRuntime.show(scene, 60, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    T42To48EpilogueRuntime.hide(scene, 72);
                    ++this.phase;
                    return false;
                }
                case 15: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 4");
                    return this.waitOrAdvance();
                }
                case 16: {
                    T42To48EpilogueRuntime.show(scene, 72, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 17: {
                    T42To48EpilogueRuntime.hide(scene, 60);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 5");
                    return this.waitOrAdvance();
                }
                case 19: {
                    T42To48EpilogueRuntime.show(scene, 60, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 20: {
                    T42To48EpilogueRuntime.hide(scene, 72);
                    ++this.phase;
                    return false;
                }
                case 21: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 6");
                    return this.waitOrAdvance();
                }
                case 22: {
                    T42To48EpilogueRuntime.hide(scene, 60);
                    ++this.phase;
                    return false;
                }
                case 23: {
                    T42To48EpilogueRuntime.show(scene, 72, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 24: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 7");
                    return this.waitOrAdvance();
                }
                case 25: {
                    T42To48EpilogueRuntime.hide(scene, 72);
                    ++this.phase;
                    return false;
                }
                case 26: {
                    T42To48EpilogueRuntime.show(scene, 60, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 27: {
                    this.wait = T42To48EpilogueRuntime.flash(scene, "g4 hatch flash 8");
                    return this.waitOrAdvance();
                }
                case 28: {
                    T42To48EpilogueRuntime.show(scene, 72, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 29: {
                    T42To48EpilogueRuntime.hide(scene, 60);
                    ++this.phase;
                    return false;
                }
                case 30: {
                    this.wait = new Delay(24);
                    return false;
                }
                case 31: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 32: {
                    this.wait = new ActorCycle(72, 0, 3);
                    return false;
                }
                case 33: {
                    scene.op5ActorEffect(1, 72, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 34: {
                    this.wait = new Delay(24);
                    return false;
                }
                case 35: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 7:2:g4 fade-out", 2, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
            }
            T42To48EpilogueRuntime.finish(scene, 7, 2, 4, "egg hatch presentation");
            return true;
        }
    }

    private static final class EndingG5
    extends Phased {
        private EndingG5() {
        }

        @Override
        protected boolean step(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    T42To48EpilogueRuntime.hidePlayer(scene);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    T42To48EpilogueRuntime.hide(scene, 65, 66, 67, 68, 69, 70, 71);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    T42To48EpilogueRuntime.show(scene, 72, 3, 1);
                    T42To48EpilogueRuntime.show(scene, 73, 1, 1);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 7:2:g5 fade-in", 1, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
                case 4: {
                    scene.text = TextBox.dialog(scene.font, "", T42To48EpilogueRuntime.G5_NARRATIVE, -1, -1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 5: {
                    scene.text = TextBox.full(10, 30, "#FFFFFF Ch\u00fac m\u1eebng b\u1ea1n \u0111\u00e3 qua c\u1eeda, ti\u1ebfp t\u1ee5c ph\u1ea5n \u0111\u1ea5u thu th\u1eadp nhi\u1ec1u s\u1ee7ng v\u1eadt!", true);
                    scene.session.story.trace().add("PORTED/APPROX source T42-48-A6 7:2:g5 opcode1 [10,30,90]");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 6: {
                    this.wait = scene.op31CurrencyReward(0, 0, 10000);
                    return this.waitOrAdvance();
                }
                case 7: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 7:2:g5 fade-out", 2, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
                case 8: {
                    scene.op56ActorVisibility(0, new int[]{62}, new int[]{2});
                    ++this.phase;
                    return false;
                }
            }
            T42To48EpilogueRuntime.finish(scene, 7, 2, 5, "ending and 10000 reward");
            T42To48EpilogueRuntime.transfer(scene, 1, 0, 52, 192, 224, 2, "7:2:g5 opcode22/opcode6");
            return true;
        }
    }

    private static final class HalfYearDepartureG11
    extends Phased {
        private HalfYearDepartureG11() {
        }

        @Override
        protected boolean step(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    int[] nArray = new int[]{36, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 57};
                    int[] nArray2 = new int[]{1, 1, 1, 1, 1, 1, 0, 1, 0, 3, 1, 0, 0, 0, 3, 2};
                    for (int i = 0; i < nArray.length; ++i) {
                        T42To48EpilogueRuntime.show(scene, nArray[i], nArray2[i], 1);
                    }
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 1:0:g11 fade-in", 1, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
                case 2: {
                    this.wait = new Lines(G11_OPENING);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 0, 8, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(G11_REST);
                    return false;
                }
                case 6: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 12);
                    return false;
                }
                case 7: {
                    this.wait = new TimedAction(new int[]{57}, new int[]{0}, new int[]{4}, new int[]{8});
                    return false;
                }
                case 8: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 1:0:g11 fade-out", 2, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
            }
            T42To48EpilogueRuntime.finish(scene, 1, 0, 11, "half-year departure");
            T42To48EpilogueRuntime.transfer(scene, 1, 2, 2, 120, 64, 0, "1:0:g11 opcode22/opcode6");
            return true;
        }
    }

    private static final class Task48HandoffG4
    extends Phased {
        private Task48HandoffG4() {
        }

        @Override
        protected boolean step(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op9SourceEffect("T42-48-A6 1:2:g4 fade-in", 1, 0, 0, 0, 0, 0);
                    return this.waitOrAdvance();
                }
                case 1: {
                    if (scene.session.story.mainTaskProgress < 48) {
                        scene.sourceSetMainTaskProgress(48, "T42-48-A6 1:2:g4 opcode45");
                    }
                    scene.text = TextBox.taskTip(T42To48EpilogueRuntime.TASK48);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 2: {
                    scene.text = TextBox.openBox("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            T42To48EpilogueRuntime.finish(scene, 1, 2, 4, "task48 and free movement");
            return true;
        }
    }

    private static final class Line {
        final String speaker;
        final String text;
        final int side;

        Line(String string, String string2, int n) {
            this.speaker = string;
            this.text = string2;
            this.side = n;
        }
    }

    private static final class ActorCycle
    implements Blocking {
        private final int id;
        private final int state;
        private final int direction;
        private boolean started;
        private int waited;

        ActorCycle(int n, int n2, int n3) {
            this.id = n;
            this.state = n2;
            this.direction = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor;
            Actor actor2 = actor = this.id < 0 ? scene.player : T42To48EpilogueRuntime.actor(scene, this.id);
            if (actor == null) {
                return true;
            }
            if (!this.started) {
                this.started = true;
                actor.visible = true;
                actor.direction = this.direction;
                actor.applyMode(this.state);
                return false;
            }
            ++this.waited;
            if (!actor.consumeCycleComplete() && !actor.anim.isOnLastFrame() && this.waited <= 45) {
                return false;
            }
            actor.direction = this.direction;
            actor.applyMode(0);
            return true;
        }
    }

    private static final class Delay
    implements Blocking {
        private final int total;
        private int elapsed;

        Delay(int n) {
            this.total = Math.max(0, n);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return ++this.elapsed >= this.total;
        }
    }

    private static final class Lines
    implements Blocking {
        private final Line[] lines;
        private int index;
        private Blocking wait;

        Lines(Line[] lineArray) {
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
            Line line = this.lines[this.index];
            scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static abstract class Phased
    implements Blocking {
        int phase;
        Blocking wait;

        private Phased() {
        }

        @Override
        public final boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            return this.step(scene);
        }

        protected abstract boolean step(VqsvGameRuntime.Scene var1);

        boolean waitOrAdvance() {
            if (this.wait == null) {
                ++this.phase;
            }
            return false;
        }
    }
}

