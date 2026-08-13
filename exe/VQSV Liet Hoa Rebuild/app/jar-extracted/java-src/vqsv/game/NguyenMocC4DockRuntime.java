/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocC4DockStoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;
import vqsv.world.WorldRoomCatalog;

final class NguyenMocC4DockRuntime
implements Blocking,
SourceWorldPanelOpen {
    private static final int DOCK_SCENE = 3;
    private static final int DOCK_ROOM = 6;
    private static final int INTERIOR_SCENE = 11;
    private static final int INTERIOR_ROOM = 16;
    private static final int AMOXIC = 25;
    private static final int CAPTAIN = 28;
    private static final int LITTLE_WHITE = 26;
    private static final int LITTLE_BLACK = 27;
    private static final int YAFEI = 29;
    private static final VqsvSourceNpcDispatchFlow.Entry CAPTAIN_DISPATCH = VqsvSourceNpcDispatchFlow.wharfService(28, 0, "Thuy\u1ec1n tr\u01b0\u1edfng", "Mu\u1ed1n l\u00ean thuy\u1ec1n \u0111i \u0111\u00e2u?", 1);
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;

    NguyenMocC4DockRuntime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 3 && n2 == 6 || n == 11 && n2 == 16;
    }

    boolean blocksPanelForAtomicDeparture() {
        return this.event instanceof YafeiDeparturePreparation;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocC4DockRuntime.reconcilePersistentActors(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-c4-g2");
            scene.session.story.trace().add("PORTED source NMC-C4-G2 dock runtime active scene=" + n + " room=" + n2 + " room7=commissioned opcode76=atomic-G4");
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        return n == 3 ? this.tickDock(scene) : this.tickInterior(scene);
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 3 || scene.session.world.currentRoomIndex != 6) {
            return;
        }
        if (NguyenMocC4DockRuntime.departurePreparationReady(scene)) {
            NguyenMocC4DockRuntime.reveal(scene, 29, 3);
        } else {
            NguyenMocC4DockRuntime.hide(scene, 29);
        }
        if (NguyenMocC4DockRuntime.complete(scene, 3, 6, 2)) {
            NguyenMocC4DockRuntime.hide(scene, 26);
            NguyenMocC4DockRuntime.hide(scene, 27);
        }
    }

    private boolean tickDock(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (NguyenMocC4DockRuntime.departurePreparationReady(scene)) {
            NguyenMocC4DockRuntime.reveal(scene, 29, 3);
            if (scene.actorActivationRequested(29)) {
                scene.consumeActorActivation();
                this.event = new YafeiDeparturePreparation();
                return false;
            }
        }
        if (scene.actorActivationRequested(25)) {
            if (NguyenMocC4DockRuntime.canOfferTask14(scene)) {
                scene.consumeActorActivation();
                NguyenMocC4DockRuntime.prepareNpcEvent(scene, 25);
                this.event = new Task14Offer();
                return false;
            }
            if (NguyenMocC4DockRuntime.canCompleteTask14(scene)) {
                scene.consumeActorActivation();
                NguyenMocC4DockRuntime.prepareNpcEvent(scene, 25);
                this.event = new Task14Completion();
                return false;
            }
            if (NguyenMocC4DockRuntime.canCompleteTask15(scene)) {
                scene.consumeActorActivation();
                NguyenMocC4DockRuntime.prepareNpcEvent(scene, 25);
                this.event = new Task15Completion();
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, CAPTAIN_DISPATCH)) != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = NguyenMocC4DockRuntime.ordinaryNpc(scene);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        if (NguyenMocC4DockRuntime.tryDockTransitions(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return NguyenMocC4DockRuntime.tryDockTransitions(scene) || this.tryDockAmbient(scene);
    }

    private boolean tickInterior(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(0, 2, 3, 6, 3)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return scene.trySourceTransition(0, 2, 3, 6, 3);
    }

    private static boolean tryDockTransitions(VqsvGameRuntime.Scene scene) {
        return scene.trySourceTransition(3, 0, 11, 16, 0) || scene.trySourceTransition(7, 1, 3, 3, 4) || scene.trySourceTransition(8, 1, 3, 7, 39);
    }

    private boolean tryDockAmbient(VqsvGameRuntime.Scene scene) {
        Blocking blocking = NguyenMocC4DockRuntime.ordinaryNpc(scene);
        if (blocking == null) {
            return false;
        }
        this.event = blocking;
        return true;
    }

    private static Blocking ordinaryNpc(VqsvGameRuntime.Scene scene) {
        for (NguyenMocC4DockStoryData.Ambient ambient : NguyenMocC4DockStoryData.AMBIENT) {
            if (!scene.actorActivationRequested(ambient.actorId)) continue;
            return new VqsvSourceNpcDialogueFlow(ambient.actorId, ambient.row, ambient.speaker, ambient.text);
        }
        return null;
    }

    private static boolean canOfferTask14(VqsvGameRuntime.Scene scene) {
        return scene.sourceBranchTaskStatus(14) < 0 && !NguyenMocC4DockRuntime.complete(scene, 6, 0);
    }

    private static boolean canCompleteTask14(VqsvGameRuntime.Scene scene) {
        return scene.sourceBranchTaskStatus(14) == 1 && NguyenMocC4DockRuntime.complete(scene, 6, 0) && !NguyenMocC4DockRuntime.complete(scene, 6, 1) && scene.sourcePetRecordObtained(2, 39);
    }

    private static boolean canCompleteTask15(VqsvGameRuntime.Scene scene) {
        return scene.sourceBranchTaskStatus(15) == 1 && !NguyenMocC4DockRuntime.complete(scene, 6, 2) && NguyenMocC4DockRuntime.complete(scene, 4, 7, 0);
    }

    private static boolean departurePreparationReady(VqsvGameRuntime.Scene scene) {
        return !NguyenMocC4DockRuntime.complete(scene, 6, 3) && NguyenMocC4DockRuntime.complete(scene, 3, 5, 0);
    }

    private static void prepareNpcEvent(VqsvGameRuntime.Scene scene, int n) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        Actor actor = NguyenMocC4DockRuntime.actor(scene, n);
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

    private static void showLine(VqsvGameRuntime.Scene scene, NguyenMocC4DockStoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static void showTip(VqsvGameRuntime.Scene scene, String string) {
        scene.text = TextBox.taskTip(string);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2) {
        return NguyenMocC4DockRuntime.complete(scene, 3, n, n2);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, String string) {
        scene.session.story.eventState.op14CompleteEvent(3, 6, n);
        scene.sourceRefreshBqTaskMarkers();
        NguyenMocRoutePresentationPolicy.finishC4DockEvent(scene, n, string);
        scene.session.story.trace().add("PORTED source scene3 room6 group=" + n + " op14 " + string);
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
    }

    private static void reveal(VqsvGameRuntime.Scene scene, int n, int n2) {
        Actor actor = NguyenMocC4DockRuntime.actor(scene, n);
        if (actor == null) {
            return;
        }
        actor.visible = true;
        actor.applyMode(n2);
    }

    private static void hide(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = NguyenMocC4DockRuntime.actor(scene, n);
        if (actor == null) {
            return;
        }
        actor.visible = false;
        actor.applyMode(0);
    }

    private static final class YafeiDeparturePreparation
    implements Blocking {
        private int phase;
        private Blocking wait;

        private YafeiDeparturePreparation() {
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
                    NguyenMocC4DockRuntime.reveal(scene, 29, 3);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    scene.session.world.worldEventActor = 29;
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("NMC-C4-G2 room6 group3 player staging", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    scene.player.x = 272;
                    scene.player.y = 224;
                    scene.player.direction = 1;
                    scene.player.applyMode(0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("NMC-C4-G2 room6 group3 player staging", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.YAFEI_DEPARTURE[0], NguyenMocC4DockStoryData.YAFEI_DEPARTURE[1], NguyenMocC4DockStoryData.YAFEI_DEPARTURE[2], NguyenMocC4DockStoryData.YAFEI_DEPARTURE[3]);
                    return false;
                }
                case 6: {
                    this.wait = new Tips("Yafei b\u1ed7ng b\u1eadt c\u01b0\u1eddi.");
                    return false;
                }
                case 7: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.YAFEI_DEPARTURE[4]);
                    return false;
                }
            }
            YafeiDeparturePreparation.commitDeparture(scene);
            return true;
        }

        private static void commitDeparture(VqsvGameRuntime.Scene scene) {
            if (scene.session.world.currentSceneId != 3 || scene.session.world.currentRoomIndex != 6 || NguyenMocC4DockRuntime.complete(scene, 6, 3) || !NguyenMocC4DockRuntime.complete(scene, 3, 5, 0)) {
                throw new IllegalStateException("NMC-C4-G4 departure gate changed before commit");
            }
            WorldRoomCatalog.RoomDefinition roomDefinition = WorldRoomCatalog.room(4, 0);
            if (roomDefinition == null || roomDefinition.mapId != 54 || roomDefinition.actorCount() != 13) {
                throw new IllegalStateException("NMC-C4-G4 scene4 frontier is not commissioned");
            }
            scene.prepareTransition(48, 160, 240, 320, 2);
            scene.markWorldTransition(4, 0, -1);
            scene.session.story.eventState.op14CompleteEvent(3, 6, 3);
            scene.loadWorldRoom(4, 0, 48, 160);
            scene.setPlayerPositionApprox(48, 160);
            scene.player.direction = 2;
            scene.player.applyMode(0);
            scene.player.visible = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source scene3 room6 group3 atomic departure op22=[1,2,48,160,240,320] opcode76=[4,0,0] sourceTargetActor=-1 complete=[3,6,3] destination=[4,0] player=[48,160] direction=2 viewport=[240,320] scene4-groups=untouched");
        }
    }

    private static final class Task14Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task14Offer() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene2) {
            if (this.wait != null) {
                if (!this.wait.tick(scene2)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene2.stopPlayerForSourceEvent();
            switch (this.phase) {
                case 0: {
                    NguyenMocRoutePresentationPolicy.enterC4DockEvent(scene2, 0, "task14-offer");
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK14_OFFER);
                    return false;
                }
                case 1: {
                    ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 14, false);
                    this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                    return false;
                }
                case 2: {
                    this.wait = new Lines(scene2.sourceBranchTaskStatus(14) == 1 ? NguyenMocC4DockStoryData.TASK14_ACCEPT : NguyenMocC4DockStoryData.TASK14_REJECT);
                    return false;
                }
                case 3: {
                    if (scene2.sourceBranchTaskStatus(14) != 1) {
                        NguyenMocRoutePresentationPolicy.finishC4DockEvent(scene2, 0, "op42 reject");
                        return true;
                    }
                    this.wait = new Tips("\u0110i v\u1ec1 ph\u00eda t\u00e2y r\u1eebng r\u1eadm b\u1eaft B\u1ea1ch Ch\u00e2m Y\u1ec3n B\u1ea3o B\u1ea3o.", "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt, vui l\u00f2ng nh\u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                    return false;
                }
            }
            NguyenMocC4DockRuntime.finish(scene2, 0, "accepted branch task14");
            return true;
        }
    }

    private static final class Task14Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task14Completion() {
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
                NguyenMocRoutePresentationPolicy.enterC4DockEvent(scene, 1, "task14-completion");
                this.wait = new Lines(NguyenMocC4DockStoryData.TASK14_COMPLETION);
                return false;
            }
            scene.sourceCompleteBranchTask(14);
            NguyenMocC4DockRuntime.finish(scene, 1, "branch task14 complete species39 gate");
            return true;
        }
    }

    private static final class Task15Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task15Completion() {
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
                    NguyenMocRoutePresentationPolicy.enterC4DockEvent(scene, 2, "task15-completion");
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_NEIL_OPEN);
                    return false;
                }
                case 1: {
                    NguyenMocC4DockRuntime.reveal(scene, 26, 0);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_EAR);
                    return false;
                }
                case 3: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_CONFIRM);
                    return false;
                }
                case 4: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_CERTAIN);
                    return false;
                }
                case 5: {
                    NguyenMocC4DockRuntime.reveal(scene, 27, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(1, 27, 8, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_LITTLE_BLACK);
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(1, 25, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_LITTLE_WHITE);
                    return false;
                }
                case 10: {
                    scene.op5ActorEffect(1, 27, 6, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 11: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_REALIZATION);
                    return false;
                }
                case 12: {
                    this.wait = new Tips("Amoxic \u00f4m l\u1ea5y H\u1eafc Ch\u00e2m Y\u1ec3n B\u1ea3o B\u1ea3o.");
                    return false;
                }
                case 13: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_EVOLUTION);
                    return false;
                }
                case 14: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_EXPLANATION);
                    return false;
                }
                case 15: {
                    this.wait = new Tips("H\u1eafc Ch\u00e2m Y\u1ec3n B\u1ea3o B\u1ea3o k\u00eau l\u00ean m\u1ea5y ti\u1ebfng... \u00d4...\u00d4.");
                    return false;
                }
                case 16: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_REUNION);
                    return false;
                }
                case 17: {
                    this.wait = new Lines(NguyenMocC4DockStoryData.TASK15_REWARD);
                    return false;
                }
                case 18: {
                    this.wait = scene.op17Item(0, 2, 2);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 19: {
                    NguyenMocC4DockRuntime.hide(scene, 26);
                    NguyenMocC4DockRuntime.hide(scene, 27);
                    ++this.phase;
                    return false;
                }
            }
            scene.sourceCompleteBranchTask(15);
            NguyenMocC4DockRuntime.finish(scene, 2, "branch task15 complete prerequisite=[4,7,0] reward=[0,2,2] hide actors26,27");
            return true;
        }
    }

    private static final class Tips
    implements Blocking {
        private final String[] tips;
        private int index;
        private Blocking wait;

        private Tips(String ... stringArray) {
            this.tips = stringArray;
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
            if (this.index >= this.tips.length) {
                return true;
            }
            NguyenMocC4DockRuntime.showTip(scene, this.tips[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static final class Lines
    implements Blocking {
        private final NguyenMocC4DockStoryData.Line[] lines;
        private int index;
        private Blocking wait;

        private Lines(NguyenMocC4DockStoryData.Line ... lineArray) {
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
            NguyenMocC4DockRuntime.showLine(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

