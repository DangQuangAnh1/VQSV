/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.XhtC4StoryData;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class XhtC4Runtime {
    private static final int TOMAS_TEMPLE = 19;
    private static final int TOMAS_CITY = 62;
    private static final int PHOENIX_CITY = 74;
    private Blocking event;
    private Actor roomAnchor;

    XhtC4Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 8 && n2 == 0 && !XhtC4Runtime.inactive(scene, 8, 0, 4) || n == 7 && n2 == 2 && XhtC4Runtime.inactive(scene, 7, 2, 6) && !XhtC4Runtime.inactive(scene, 8, 0, 4);
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        XhtC4Runtime.reconcileLegacyProgress(scene);
        if (scene.session.world.currentSceneId == 7 && scene.session.world.currentRoomIndex == 2) {
            XhtC4Runtime.forceScene8Arrival(scene, "recover completed 7:2:g6 atomic handoff");
            return false;
        }
        if (scene.session.world.currentSceneId != 8 || scene.session.world.currentRoomIndex != 0) {
            throw new IllegalStateException("XHT-C4 owner invoked outside scene8 room0");
        }
        if (this.roomAnchor != XhtC4Runtime.actor(scene, 0)) {
            this.roomAnchor = XhtC4Runtime.actor(scene, 0);
            this.event = null;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-xht-c4");
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source XHT-C4 scene8 room0 owner active successor groups excluded=[0,1,2,3,5,6]");
        }
        if (this.tickActiveEvent(scene)) {
            return false;
        }
        if (XhtC4Runtime.inactive(scene, 7, 2, 6) && !XhtC4Runtime.inactive(scene, 8, 0, 4)) {
            this.start(scene, new SuccessorArrival());
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return false;
    }

    boolean tryHandleTemple(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 7 || scene.session.world.currentRoomIndex != 0) {
            return false;
        }
        XhtC4Runtime.reconcileLegacyProgress(scene);
        if (this.tickActiveEvent(scene)) {
            return true;
        }
        if (!XhtC4Runtime.inactive(scene, 7, 0, 1) && XhtC4Runtime.threeGuardianGate(scene) && scene.actorActivationRequested(19)) {
            Actor actor = XhtC4Runtime.actor(scene, 19);
            if (actor == null || !actor.visible) {
                throw new IllegalStateException("XHT-C4 Tomas actor19 is unavailable");
            }
            actor.direction = Math.floorMod(scene.player.direction + 2, 4);
            actor.applyMode(0);
            this.start(scene, new TomasReturn());
            scene.session.story.trace().add("PORTED source XHT-C4 7:0:g1 op78 guardians=[10:11:g0,10:12:g1,10:0:g1] -> op16 actor19 activation");
            return true;
        }
        return false;
    }

    boolean tryHandleCity(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 7 || scene.session.world.currentRoomIndex != 2) {
            return false;
        }
        XhtC4Runtime.reconcileLegacyProgress(scene);
        if (this.tickActiveEvent(scene)) {
            return true;
        }
        if (XhtC4Runtime.inactive(scene, 7, 0, 1) && !XhtC4Runtime.inactive(scene, 7, 2, 6) && scene.playerIntersectsSourceRect(240, 352, 64, 32)) {
            this.start(scene, new TimeTransmission());
            scene.session.story.trace().add("PORTED source XHT-C4 7:2:g6 op15 [7,0,1] -> op13 [240,352,64,32]");
            return true;
        }
        return false;
    }

    void reconcileSharedRoom(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 7 && n2 == 0) {
            if (XhtC4Runtime.inactive(scene, 7, 0, 1)) {
                scene.op56ActorVisibility(1, new int[]{19, 20, 21, 22, 23, 24}, new int[]{0, 0, 0, 0, 0, 0});
            } else if (XhtC4Runtime.inactive(scene, 7, 0, 0)) {
                scene.op56ActorVisibility(0, new int[]{19, 20, 21, 22, 23, 24}, new int[]{0, 0, 0, 0, 0, 0});
            }
        }
    }

    static void reconcileLegacyProgress(VqsvGameRuntime.Scene scene) {
        if (XhtC4Runtime.inactive(scene, 10, 0, 1) && scene.session.story.mainTaskProgress <= 44) {
            scene.sourceSetMainTaskProgress(45, "XHT-C4 legacy prerequisite reconciliation 10:0:g1");
            scene.session.story.trace().add("PORTED XHT-C4 idempotent legacy task45 install");
        }
        if (XhtC4Runtime.inactive(scene, 7, 0, 1) && scene.session.story.mainTaskProgress <= 45) {
            scene.sourceSetMainTaskProgress(46, "XHT-C4 legacy completion reconciliation 7:0:g1");
            scene.session.story.trace().add("PORTED XHT-C4 idempotent legacy task46 install");
        }
        if (XhtC4Runtime.inactive(scene, 8, 0, 4) && scene.session.story.mainTaskProgress <= 46) {
            scene.sourceSetMainTaskProgress(47, "XHT-C4 legacy completion reconciliation 8:0:g4");
            scene.session.story.trace().add("PORTED XHT-C4 idempotent legacy task47 install");
        }
    }

    private boolean tickActiveEvent(VqsvGameRuntime.Scene scene) {
        if (this.event == null) {
            return false;
        }
        if (this.event.tick(scene)) {
            this.event = null;
            this.reconcileSharedRoom(scene);
            scene.sourceRefreshBqTaskMarkers();
        }
        return true;
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
    }

    private static boolean threeGuardianGate(VqsvGameRuntime.Scene scene) {
        return XhtC4Runtime.inactive(scene, 10, 11, 0) && XhtC4Runtime.inactive(scene, 10, 12, 1) && XhtC4Runtime.inactive(scene, 10, 0, 1);
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
    }

    private static boolean inactive(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateInactive(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source XHT-C4 event=[" + n + "," + n2 + "," + n3 + "] op14 " + string);
    }

    private static void advanceTask(VqsvGameRuntime.Scene scene, int n, String string) {
        if (scene.session.story.mainTaskProgress <= n) {
            scene.sourceSetMainTaskProgress(n, string);
        } else {
            scene.session.story.trace().add("PORTED XHT-C4 task non-regression requested=" + n + " current=" + scene.session.story.mainTaskProgress + " source=" + string);
        }
    }

    private static void show(VqsvGameRuntime.Scene scene, XhtC4StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
        scene.session.story.trace().add("PORTED source XHT-C4 op4 speaker=\"" + line.speaker + "\"");
    }

    private static Blocking notice(VqsvGameRuntime.Scene scene, String string, String string2) {
        scene.text = TextBox.taskTip(string);
        scene.session.story.trace().add("PORTED source XHT-C4 op40 " + string2);
        return VqsvSceneScriptSupport.waitForText();
    }

    private static void forceScene8Arrival(VqsvGameRuntime.Scene scene, String string) {
        scene.prepareTransition(144, 160, 240, 320, 2);
        scene.markWorldTransition(8, 0, -1);
        scene.loadWorldRoom(8, 0, 144, 160);
        scene.setPlayerPositionApprox(144, 160);
        scene.player.direction = 2;
        scene.player.applyMode(0);
        scene.player.visible = true;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source XHT-C4 atomic op22/op6 destination=[8,0] player=[144,160] direction=2 viewport=[240,320] reason=" + string);
    }

    private static final class SuccessorArrival
    implements Blocking {
        private int phase;
        private Blocking wait;

        private SuccessorArrival() {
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
                    this.wait = scene.op9SourceEffect("XHT-C4 8:0:g4 arrival fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    this.wait = new Lines(XhtC4StoryData.ARRIVAL);
                    return false;
                }
                case 2: {
                    XhtC4Runtime.advanceTask(scene, 47, "XHT-C4 8:0:g4 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn [Nguy\u00ean Th\u1ee7y \u0110\u00edch Ng\u1ef1 Toa] t\u00ecm \u0111\u01b0\u1ee3c Sophie v\u00e0 Silia.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 3: {
                    this.wait = XhtC4Runtime.notice(scene, "Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.", "successor free-movement release");
                    return false;
                }
            }
            XhtC4Runtime.finish(scene, 8, 0, 4, "task47 successor handoff and movement release");
            return true;
        }
    }

    private static final class TomasReturn
    implements Blocking {
        private int phase;
        private Blocking wait;

        private TomasReturn() {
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
                    this.wait = new Lines(XhtC4StoryData.TOMAS_RETURN);
                    return false;
                }
                case 1: {
                    this.wait = XhtC4Runtime.notice(scene, "Th\u1ea7n quan v\u1eabn gi\u1eef \u00e1nh m\u1eb7t \u0111\u1eb9p nh\u00ecn xu\u1ed1ng \u0110\u1ecba Gi\u1edbi, \u0111\u00f4i m\u1eaft ph\u1ea3n chi\u1ebfu m\u00e0u s\u1eafc xanh lam c\u1ee7a b\u1ea7u tr\u1eddi chi\u1ebfu xu\u1ed1ng nh\u00e2n gian.", "Tomas gaze");
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("XHT-C4 7:0:g1 dismiss tableau", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    scene.op56ActorVisibility(1, new int[]{20, 21, 22, 23, 24}, new int[]{1, 1, 1, 1, 1});
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = XhtC4Runtime.notice(scene, "Th\u1ea7n quan nh\u1eb9 nh\u00e0ng th\u1edf d\u00e0i.", "Tomas sigh");
                    return false;
                }
                case 5: {
                    this.wait = new Lines(XhtC4StoryData.TOMAS_DEPARTURE);
                    return false;
                }
                case 6: {
                    this.wait = XhtC4Runtime.notice(scene, "Th\u1ea7n quan \u00f4n h\u00f2a m\u1ec9m c\u01b0\u1eddi.", "Tomas smile");
                    return false;
                }
                case 7: {
                    this.wait = new Lines(XhtC4StoryData.TOMAS_PATH);
                    return false;
                }
                case 8: {
                    this.wait = scene.op9SourceEffect("XHT-C4 7:0:g1 Tomas departure", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 9: {
                    scene.op56ActorVisibility(1, new int[]{19}, new int[]{1});
                    ++this.phase;
                    return false;
                }
                case 10: {
                    XhtC4Runtime.advanceTask(scene, 46, "XHT-C4 7:0:g1 op45");
                    scene.text = TextBox.taskTip("T\u1ea1i [V\u0129nh H\u1eb1ng \u0110\u00edch Kinh Phi\u00ean] m\u1eddi Tomas ti\u1ebfn h\u00e0nh nghi th\u1ee9c th\u1eddi gian truy\u1ec1n t\u1ed1ng.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            XhtC4Runtime.finish(scene, 7, 0, 1, "three-guardian gate, Tomas departure and task46");
            return true;
        }
    }

    private static final class TimeTransmission
    implements Blocking {
        private int phase;
        private Blocking wait;

        private TimeTransmission() {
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
                    this.wait = scene.op9SourceEffect("XHT-C4 7:2:g6 transmission fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    scene.setPlayerPositionApprox(262, 262);
                    scene.player.applyMode(0);
                    scene.session.story.trace().add("PORTED source XHT-C4 7:2:g6 op8 player=[262,262]");
                    ++this.phase;
                    return false;
                }
                case 2: {
                    scene.player.y += 4;
                    scene.session.world.playerY = scene.player.y;
                    scene.setCameraCenter(scene.player.x, scene.player.y);
                    scene.session.story.trace().add("PORTED source XHT-C4 7:2:g6 op7 player step direction0 amount4");
                    ++this.phase;
                    return false;
                }
                case 3: {
                    scene.op56ActorVisibility(0, new int[]{62}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("XHT-C4 7:2:g6 transmission fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(XhtC4StoryData.TRANSMISSION_OPEN);
                    return false;
                }
                case 6: {
                    this.wait = scene.op9SourceEffect("XHT-C4 7:2:g6 gate flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 7: {
                    Actor actor = XhtC4Runtime.actor(scene, 74);
                    if (actor == null) {
                        throw new IllegalStateException("XHT-C4 actor74 is unavailable");
                    }
                    actor.visible = true;
                    actor.direction = 0;
                    actor.applyMode(1);
                    scene.session.story.trace().add("PORTED source XHT-C4 7:2:g6 op2 actor74 direction0 state1");
                    ++this.phase;
                    return false;
                }
                case 8: {
                    this.wait = new Lines(XhtC4StoryData.PHOENIX_GATE);
                    return false;
                }
                case 9: {
                    this.wait = scene.op9SourceEffect("XHT-C4 7:2:g6 transfer fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
            }
            XhtC4Runtime.finish(scene, 7, 2, 6, "op22 [1,2,144,160,240,320] before opcode6");
            XhtC4Runtime.forceScene8Arrival(scene, "7:2:g6 opcode6 [8,0,0,0]");
            return true;
        }
    }

    private static final class Lines
    implements Blocking {
        private final XhtC4StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        Lines(XhtC4StoryData.Line ... lineArray) {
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
            XhtC4Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

