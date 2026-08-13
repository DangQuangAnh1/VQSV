/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.HacThachC1StoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class HacThachC1Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry[] MOUNTAIN_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC1Runtime.npc(11, 68, "Binh l\u00ednh H\u1eafc Long", "T\u1eeb n\u01a1i n\u00e0y ti\u1ebfn v\u00e0o Trung t\u00e2m H\u1eafc Th\u1ea1ch Th\u00e0nh."), HacThachC1Runtime.npc(12, 69, "Binh l\u00ednh H\u1eafc Long", "T\u1eeb n\u01a1i n\u00e0y ti\u1ebfn v\u00e0o ph\u00eda \u0111\u00f4ng H\u1eafc Th\u1ea1ch Th\u00e0nh.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] ARRIVAL_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC1Runtime.npc(42, 41, "Binh l\u00ednh H\u1eafc Long", "\u0110\u1ebfn c\u1ea3 ta cho t\u1edbi b\u00e2y gi\u1edd ch\u01b0a t\u1eebng th\u1ea5y qua Red \u0111\u1ea1i nh\u00e2n g\u1ee1 b\u1ecf t\u1ea5m che m\u1eb7t."), HacThachC1Runtime.npc(43, 12, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Qu\u00e2n v\u1ea1n tu\u1ebf!"), HacThachC1Runtime.npc(44, 12, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Qu\u00e2n v\u1ea1n tu\u1ebf!"), HacThachC1Runtime.npc(45, 43, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc B\u1ea3o Ch\u00e2u nh\u1ea5t \u0111\u1ecbnh l\u00e0 b\u1ecb chi\u1ebfn \u0111\u1ed9i s\u1ee7ng v\u1eadt Ho\u00e0ng Gia mang \u0111i!")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] DOCK_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.wharfService(10, 0, "Thuy\u1ec1n tr\u01b0\u1edfng", "Mu\u1ed1n l\u00ean thuy\u1ec1n \u0111i \u0111\u00e2u?", 3), HacThachC1Runtime.npc(11, 70, "Binh l\u00ednh H\u1eafc Long", "Ch\u1ed7 n\u00e0y kh\u00f4ng c\u00f3 vi\u1ec7c g\u00ec ch\u1edb v\u00e0o!"), HacThachC1Runtime.npc(12, 71, "Binh l\u00ednh H\u1eafc Long", "Th\u1ee7 l\u0129nh \u0111i\u1ec3n trai!")};
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean mountainWarningLatched;

    HacThachC1Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 5 && n2 >= 0 && n2 <= 2 || n == 11 && (n2 == 23 || n2 == 24);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.event = null;
            this.mountainWarningLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            HacThachC1Runtime.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-htc-c1");
            HacThachC1Runtime.syncChests(scene);
            scene.session.story.trace().add("PORTED source HTC-C1 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                HacThachC1Runtime.reconcileRoomEntry(scene);
                HacThachC1Runtime.syncChests(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 11) {
            return n2 == 23 ? this.tickMountainHouse(scene) : this.tickDockInterior(scene);
        }
        switch (n2) {
            case 0: {
                return this.tickMountainPass(scene);
            }
            case 1: {
                return this.tickCityArrival(scene);
            }
            case 2: {
                return this.tickCityDock(scene);
            }
        }
        return false;
    }

    private boolean tickMountainPass(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (HacThachC1Runtime.tryTransition(scene, 0, 2, 4, 12, 1) || HacThachC1Runtime.tryTransition(scene, 1, 1, 5, 1, 40) || HacThachC1Runtime.complete(scene, 5, 0, 0) && HacThachC1Runtime.tryTransition(scene, 2, 3, 5, 4, 22) || HacThachC1Runtime.tryTransition(scene, 4, 0, 11, 23, 0)) {
            return false;
        }
        if (!HacThachC1Runtime.complete(scene, 5, 0, 0)) {
            this.mountainWarningLatched = this.warning(scene, this.mountainWarningLatched, 208, 112, 32, 48, HacThachC1StoryData.MOUNTAIN_WARNING);
            if (this.event != null) {
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, MOUNTAIN_NPCS)) != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return HacThachC1Runtime.tryTransition(scene, 0, 2, 4, 12, 1) || HacThachC1Runtime.tryTransition(scene, 1, 1, 5, 1, 40) || HacThachC1Runtime.complete(scene, 5, 0, 0) && HacThachC1Runtime.tryTransition(scene, 2, 3, 5, 4, 22) || HacThachC1Runtime.tryTransition(scene, 4, 0, 11, 23, 0);
    }

    private boolean tickCityArrival(VqsvGameRuntime.Scene scene) {
        if (HacThachC1Runtime.tryTransition(scene, 36, 0, 5, 3, 37) || HacThachC1Runtime.tryTransition(scene, 37, 0, 5, 3, 38) || HacThachC1Runtime.tryTransition(scene, 38, 0, 5, 3, 39) || HacThachC1Runtime.tryTransition(scene, 39, 1, 5, 2, 9) || HacThachC1Runtime.tryTransition(scene, 40, 3, 5, 0, 1)) {
            return false;
        }
        if (scene.session.story.mainTaskProgress == 24 && HacThachC1Runtime.complete(scene, 4, 8, 0) && !HacThachC1Runtime.complete(scene, 5, 1, 0) && scene.playerIntersectsSourceRect(223, 114, 64, 16)) {
            scene.stopPlayerForSourceEvent();
            this.event = new CityArrival();
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, ARRIVAL_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC1Runtime.tryTransition(scene, 36, 0, 5, 3, 37) || HacThachC1Runtime.tryTransition(scene, 37, 0, 5, 3, 38) || HacThachC1Runtime.tryTransition(scene, 38, 0, 5, 3, 39) || HacThachC1Runtime.tryTransition(scene, 39, 1, 5, 2, 9) || HacThachC1Runtime.tryTransition(scene, 40, 3, 5, 0, 1);
    }

    private boolean tickCityDock(VqsvGameRuntime.Scene scene) {
        if (HacThachC1Runtime.tryTransition(scene, 1, 0, 11, 24, 0) || HacThachC1Runtime.tryTransition(scene, 9, 3, 5, 1, 39)) {
            return false;
        }
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 2, 1, 8);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = VqsvSourceNpcDispatchFlow.firstRequested(scene, DOCK_NPCS);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC1Runtime.tryTransition(scene, 1, 0, 11, 24, 0) || HacThachC1Runtime.tryTransition(scene, 9, 3, 5, 1, 39);
    }

    private boolean tickMountainHouse(VqsvGameRuntime.Scene scene) {
        if (HacThachC1Runtime.tryTransition(scene, 0, 2, 5, 0, 4)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC1Runtime.tryTransition(scene, 0, 2, 5, 0, 4);
    }

    private boolean tickDockInterior(VqsvGameRuntime.Scene scene) {
        if (HacThachC1Runtime.tryTransition(scene, 0, 2, 5, 2, 1)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC1Runtime.tryTransition(scene, 0, 2, 5, 2, 1);
    }

    private boolean warning(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, HacThachC1StoryData.Line line) {
        boolean bl2 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl2) {
            bl = false;
        }
        if (bl2 && !bl) {
            this.event = new WarningPushback(line);
            return true;
        }
        return bl;
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 5 && scene.session.world.currentRoomIndex == 1 && scene.actors.length > 41 && scene.actors[41] != null && HacThachC1Runtime.complete(scene, 5, 1, 0)) {
            scene.actors[41].visible = false;
            scene.actors[41].applyMode(1);
        }
    }

    private static void syncChests(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 5 && scene.session.world.currentRoomIndex == 2) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 2);
        }
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void show(VqsvGameRuntime.Scene scene, HacThachC1StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
    }

    private static VqsvSourceNpcDispatchFlow.Entry npc(int n, int n2, String string, String string2) {
        return VqsvSourceNpcDispatchFlow.ordinary(n, n2, string, string2);
    }

    private static void setPlayerPosition(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.session.world.playerX = n;
        scene.session.world.playerY = n2;
        scene.player.x = n;
        scene.player.y = n2;
        scene.player.visible = true;
        scene.player.applyMode(0);
        scene.setCameraCenter(n, n2);
        scene.session.story.trace().add("PORTED source scene5 room1 group0 op8 player position=[" + n + "," + n2 + "]");
    }

    private static final class CityArrival
    implements Blocking {
        private int phase;
        private Blocking wait;

        private CityArrival() {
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
                    this.wait = scene.op9SourceEffect("HTC-C1 scene5 room1 group0 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    HacThachC1Runtime.setPlayerPosition(scene, 230, 128);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new PlayerAnimation(0, 1);
                    return false;
                }
                case 3: {
                    Actor actor = scene.actors[41];
                    actor.visible = true;
                    actor.direction = 3;
                    actor.applyMode(1);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("HTC-C1 scene5 room1 group0 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(HacThachC1StoryData.ARRIVAL, 0, 1);
                    return false;
                }
                case 6: {
                    this.wait = new Lines(HacThachC1StoryData.ARRIVAL, 1, 2);
                    return false;
                }
                case 7: {
                    this.wait = new ActorTimedMove(41, 2, 4, 24);
                    return false;
                }
                case 8: {
                    scene.actors[41].visible = false;
                    scene.actors[41].applyMode(1);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(HacThachC1StoryData.ARRIVAL, 2, 3);
                    return false;
                }
                case 10: {
                    if (scene.session.story.mainTaskProgress != 24) {
                        throw new IllegalStateException("HTC-C1 task25 commit expected task24 actual=" + scene.session.story.mainTaskProgress);
                    }
                    scene.sourceSetMainTaskProgress(25, "scene5 room1 group0 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn [H\u01b0\u1edbng T\u00e2y H\u1eafc Th\u1ea1ch \u0110\u1ea1o Qu\u00e1n].");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(5, 1, 0);
            scene.session.story.trace().add("PORTED source scene5 room1 group0 op14 arrival complete task24->25 actor41 hidden");
            return true;
        }
    }

    private static final class WarningPushback
    implements Blocking {
        private final HacThachC1StoryData.Line line;
        private int phase;
        private Blocking wait;

        private WarningPushback(HacThachC1StoryData.Line line) {
            this.line = line;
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
                this.wait = new Lines(this.line);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(3, 4, 8);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene5 room0 group0 op42 repeatable warning; event state unchanged");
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
                scene.player.visible = true;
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

    private static final class Lines
    implements Blocking {
        private final HacThachC1StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(HacThachC1StoryData.Line ... lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(HacThachC1StoryData.Line[] lineArray, int n, int n2) {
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
            HacThachC1Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

