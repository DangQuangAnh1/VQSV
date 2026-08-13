/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.BichThuyC4StoryData;
import vqsv.game.BichThuyStoryData;
import vqsv.game.Blocking;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class XhtC1Runtime {
    private static final int ROUTE_TASK = 42;
    private static final int ENTRANCE_SCENE = 2;
    private static final int ENTRANCE_ROOM = 7;
    private static final int ENTRANCE_DOOR = 46;
    private static final int[] ENTRANCE_SWITCHES = new int[]{47, 48, 49, 50};
    private Blocking event;
    private boolean started;
    private boolean legendaryTriggerLatched;

    XhtC1Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex >= 9 && scene.session.world.currentRoomIndex <= 11;
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.owns(scene)) {
            throw new IllegalStateException("XHT-C1 owner invoked outside rooms10:9-11");
        }
        if (!XhtC1Runtime.routeAuthorized(scene)) {
            XhtC1Runtime.quarantineUnauthorizedInterior(scene, "runtime-owner");
            this.event = null;
            this.started = false;
            this.legendaryTriggerLatched = false;
            return false;
        }
        XhtC1Runtime.reconcileLegacyProgress(scene);
        if (!this.started) {
            this.started = true;
            XhtC1Runtime.reconcilePersistentActors(scene);
            scene.session.story.trace().add("PORTED source XHT-C1 Linh Quang owner active room=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        switch (scene.session.world.currentRoomIndex) {
            case 9: {
                return this.tickRoom9(scene);
            }
            case 10: {
                return this.tickRoom10(scene);
            }
            case 11: {
                return this.tickRoom11(scene);
            }
        }
        throw new IllegalStateException("Unreachable XHT-C1 room");
    }

    boolean tryHandleRoom7Boundary(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 2 || scene.session.world.currentRoomIndex != 7) {
            return false;
        }
        if (!XhtC1Runtime.routeAuthorized(scene)) {
            this.event = null;
            XhtC1Runtime.reconcileLockedEntrance(scene);
            return false;
        }
        XhtC1Runtime.reconcileLegacyProgress(scene);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return true;
        }
        if (this.tryPuzzleSwitches(scene, 2, 7, 3, 46, ENTRANCE_SWITCHES)) {
            return true;
        }
        return XhtC1Runtime.complete(scene, 2, 7, 3) && XhtC1Runtime.tryTransition(scene, 46, 0, 10, 9, 0);
    }

    static void reconcileLegacyProgress(VqsvGameRuntime.Scene scene) {
        if (XhtC1Runtime.routeAuthorized(scene) && scene.session.story.mainTaskProgress == 42 && XhtC1Runtime.complete(scene, 10, 11, 0)) {
            scene.sourceSetMainTaskProgress(43, "XHT-C1 legacy BTC Linh Quang completion reconciliation");
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED XHT-C1 idempotent task42->43 migration event10:11:g0 already inactive; no dialogue/battle replay");
        }
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 2 && n2 == 7) {
            if (!XhtC1Runtime.routeAuthorized(scene)) {
                XhtC1Runtime.reconcileLockedEntrance(scene);
                return;
            }
            XhtC1Runtime.reconcilePuzzle(scene, n, n2, 3, 46, ENTRANCE_SWITCHES);
        } else if (n == 10 && n2 == 9) {
            XhtC1Runtime.reconcilePuzzle(scene, n, n2, 0, 1, new int[]{3, 4});
            XhtC1Runtime.reconcilePuzzle(scene, n, n2, 1, 2, new int[]{5, 6});
        } else if (n == 10 && n2 == 10) {
            XhtC1Runtime.reconcilePuzzle(scene, n, n2, 0, 0, new int[]{1, 2, 3, 4});
        } else if (n == 10 && n2 == 11 && XhtC1Runtime.complete(scene, 10, 11, 1) && scene.actors.length > 0) {
            scene.actors[0].visible = false;
            scene.actors[0].applyMode(0);
        }
    }

    static boolean routeAuthorized(VqsvGameRuntime.Scene scene) {
        return scene.session.progression.badges.achieved(5) && scene.session.story.mainTaskProgress >= 42;
    }

    static boolean repairUnauthorizedRoomResume(VqsvGameRuntime.Scene scene) {
        if (!XhtC1Runtime.isRouteInterior(scene) || XhtC1Runtime.routeAuthorized(scene)) {
            return false;
        }
        XhtC1Runtime.quarantineUnauthorizedInterior(scene, "save-resume");
        return true;
    }

    private static boolean isRouteInterior(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex >= 9 && scene.session.world.currentRoomIndex <= 11;
    }

    private static void quarantineUnauthorizedInterior(VqsvGameRuntime.Scene scene, String string) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        scene.loadWorldRoom(2, 7, scene.player.x, scene.player.y);
        VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 46, 16);
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        XhtC1Runtime.reconcileLockedEntrance(scene);
        scene.session.story.trace().add("PORTED XHT-C1 unauthorized route quarantined source=" + string + " from=[" + n + "," + n2 + "] to=[2,7] badge5=" + scene.session.progression.badges.sourceStatus(5) + " task=" + scene.session.story.mainTaskProgress);
    }

    private static void reconcileLockedEntrance(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 2 || scene.session.world.currentRoomIndex != 7) {
            return;
        }
        XhtC1Runtime.resetActorMode(scene, 46);
        for (int n : ENTRANCE_SWITCHES) {
            XhtC1Runtime.resetActorMode(scene, n);
        }
    }

    private static void resetActorMode(VqsvGameRuntime.Scene scene, int n) {
        if (n >= 0 && n < scene.actors.length && scene.actors[n] != null) {
            scene.actors[n].restoreSourcePresentationAfterSave();
        }
    }

    private boolean tickRoom9(VqsvGameRuntime.Scene scene) {
        if (this.tryPuzzleSwitches(scene, 10, 9, 0, 1, new int[]{3, 4}) || this.tryPuzzleSwitches(scene, 10, 9, 1, 2, new int[]{5, 6})) {
            return false;
        }
        if (XhtC1Runtime.tryTransition(scene, 0, 2, 2, 7, 46) || XhtC1Runtime.complete(scene, 10, 9, 1) && XhtC1Runtime.tryTransition(scene, 2, 0, 10, 10, 5)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return XhtC1Runtime.tryTransition(scene, 0, 2, 2, 7, 46) || XhtC1Runtime.complete(scene, 10, 9, 1) && XhtC1Runtime.tryTransition(scene, 2, 0, 10, 10, 5);
    }

    private boolean tickRoom10(VqsvGameRuntime.Scene scene) {
        if (this.tryPuzzleSwitches(scene, 10, 10, 0, 0, new int[]{1, 2, 3, 4})) {
            return false;
        }
        if (XhtC1Runtime.tryTransition(scene, 5, 2, 10, 9, 2) || XhtC1Runtime.complete(scene, 10, 10, 0) && XhtC1Runtime.tryTransition(scene, 0, 0, 10, 11, 1)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return XhtC1Runtime.tryTransition(scene, 5, 2, 10, 9, 2) || XhtC1Runtime.complete(scene, 10, 10, 0) && XhtC1Runtime.tryTransition(scene, 0, 0, 10, 11, 1);
    }

    private boolean tickRoom11(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(96, 240, 48, 16);
        if (!bl) {
            this.legendaryTriggerLatched = false;
        }
        if (bl && !this.legendaryTriggerLatched && !XhtC1Runtime.complete(scene, 10, 11, 0)) {
            this.legendaryTriggerLatched = true;
            this.event = new LegendaryEvent(false);
            return false;
        }
        if (bl && !this.legendaryTriggerLatched && XhtC1Runtime.complete(scene, 10, 11, 0) && !XhtC1Runtime.complete(scene, 10, 11, 1)) {
            this.legendaryTriggerLatched = true;
            this.event = new LegendaryEvent(true);
            return false;
        }
        if (XhtC1Runtime.tryTransition(scene, 1, 2, 10, 10, 0)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return XhtC1Runtime.tryTransition(scene, 1, 2, 10, 10, 0);
    }

    private boolean tryPuzzleSwitches(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int[] nArray) {
        if (XhtC1Runtime.complete(scene, n, n2, n3)) {
            return false;
        }
        for (int n5 : nArray) {
            Actor actor;
            if (XhtC1Runtime.switchActivated(scene, n, n2, n5) || !scene.actorActivationRequested(n5)) continue;
            Actor actor2 = actor = n5 >= 0 && n5 < scene.actors.length ? scene.actors[n5] : null;
            if (actor == null || actor.variant != 4 && actor.variant != 5) {
                throw new IllegalStateException("Source puzzle actor mismatch [" + n + "," + n2 + "," + n5 + "]");
            }
            scene.consumeActorActivation();
            this.event = new PuzzleSwitchActivation(n, n2, n5);
            return true;
        }
        for (int n5 : nArray) {
            if (XhtC1Runtime.switchActivated(scene, n, n2, n5)) continue;
            return false;
        }
        this.event = new PuzzleDoorEvent(n, n2, n3, n4, nArray);
        return true;
    }

    static int puzzleSwitchFlag(int n, int n2, int n3) {
        return 300000 + n * 10000 + n2 * 100 + n3;
    }

    private static boolean switchActivated(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.world.sourceWorldFlags.contains(XhtC1Runtime.puzzleSwitchFlag(n, n2, n3));
    }

    private static void reconcilePuzzle(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int[] nArray) {
        boolean bl = XhtC1Runtime.complete(scene, n, n2, n3);
        for (int n5 : nArray) {
            if (!bl && !XhtC1Runtime.switchActivated(scene, n, n2, n5)) continue;
            scene.actors[n5].applyMode(2);
        }
        if (bl) {
            scene.actors[n4].applyMode(2);
        }
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateInactive(n, n2, n3);
    }

    private static void advanceTask43(VqsvGameRuntime.Scene scene, String string) {
        if (scene.session.story.mainTaskProgress == 42 && scene.session.progression.badges.achieved(5)) {
            scene.sourceSetMainTaskProgress(43, string);
        } else if (scene.session.story.mainTaskProgress < 43) {
            scene.session.story.trace().add("PORTED XHT-C1 blocked illegal task43 advance current=" + scene.session.story.mainTaskProgress + " badge5=" + scene.session.progression.badges.sourceStatus(5) + " source=" + string);
        } else {
            scene.session.story.trace().add("PORTED XHT-C1 task43 non-regression guard current=" + scene.session.story.mainTaskProgress + " source=" + string);
        }
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static final class LegendaryEvent
    implements Blocking {
        private final boolean retry;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        private BattleRequest battleRequest;

        LegendaryEvent(boolean bl) {
            this.retry = bl;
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
            return this.retry ? this.tickRetry(scene) : this.tickFirst(scene);
        }

        private boolean tickFirst(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BichThuyC4StoryData.S10_R11_G0, 1, 2);
                    return false;
                }
                case 1: {
                    this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM11_GROUP0_LINH_QUANG_LOC);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE10_ROOM11_GROUP0_LINH_QUANG_LOC.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        scene.session.story.trace().add("PORTED source XHT-C1 10:11:g0 player defeat: no task/event mutation");
                        return true;
                    }
                    this.phase = scene.battleResultIndex == 1 ? 3 : 8;
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BichThuyC4StoryData.S10_R11_G0, 7, 9);
                    return false;
                }
                case 4: {
                    scene.actors[0].visible = false;
                    scene.session.story.trace().add("PORTED source XHT-C1 10:11:g0 op56 hide actor0");
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BichThuyC4StoryData.S10_R11_G0, 11, 11);
                    return false;
                }
                case 6: {
                    scene.session.story.eventState.op23MarkEventComplete(10, 11, 1);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    LegendaryEvent.completeLegendary(scene, 0);
                    return true;
                }
                case 8: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BichThuyC4StoryData.S10_R11_G0, 15, 18);
                    return false;
                }
            }
            LegendaryEvent.completeLegendary(scene, 0);
            return true;
        }

        private boolean tickRetry(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BichThuyC4StoryData.S10_R11_G1, 2, 2);
                    return false;
                }
                case 1: {
                    this.prepareBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM11_GROUP1_LINH_QUANG_LOC);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE10_ROOM11_GROUP1_LINH_QUANG_LOC.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        scene.session.story.trace().add("PORTED source XHT-C1 10:11:g1 player defeat: retry remains active");
                        return true;
                    }
                    this.phase = scene.battleResultIndex == 1 ? 3 : 6;
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BichThuyC4StoryData.S10_R11_G1, 7, 7);
                    return false;
                }
                case 4: {
                    scene.actors[0].visible = false;
                    scene.session.story.trace().add("PORTED source XHT-C1 10:11:g1 op56 hide actor0");
                    ++this.phase;
                    return false;
                }
                case 5: {
                    LegendaryEvent.completeLegendary(scene, 1);
                    return true;
                }
                case 6: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BichThuyC4StoryData.S10_R11_G1, 11, 11);
                    return false;
                }
            }
            scene.session.story.trace().add("PORTED source XHT-C1 10:11:g1 op42 retry remains active after non-capture");
            return true;
        }

        private void prepareBattle(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            this.battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene) {
            if (this.battle == null) {
                this.battle = XhtC1Runtime.transitionBattle(this.battleRequest);
                this.battleRequest = null;
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            return true;
        }

        private static void completeLegendary(VqsvGameRuntime.Scene scene, int n) {
            scene.session.story.eventState.op14CompleteEvent(10, 11, n);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source XHT-C1 10:11 op14 complete group=" + n);
        }
    }

    private static final class PuzzleSwitchActivation
    implements Blocking {
        private final int scene;
        private final int room;
        private final int actorId;
        private Blocking animation;
        private int phase;

        PuzzleSwitchActivation(int n, int n2, int n3) {
            this.scene = n;
            this.room = n2;
            this.actorId = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.animation != null) {
                if (!this.animation.tick(scene)) {
                    return false;
                }
                this.animation = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 0) {
                this.animation = new SourceActorStateAnimation(this.actorId, 1);
                return false;
            }
            scene.actors[this.actorId].applyMode(2);
            scene.session.world.sourceWorldFlags.add(XhtC1Runtime.puzzleSwitchFlag(this.scene, this.room, this.actorId));
            scene.session.story.trace().add("PORTED source XHT-C1 puzzle switch state0->1->2 actor=" + this.actorId + " room=[" + this.scene + "," + this.room + "] persistent=true");
            return true;
        }
    }

    private static final class PuzzleDoorEvent
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final int doorActor;
        private final int[] switchActors;
        private Blocking animation;
        private int phase;

        PuzzleDoorEvent(int n, int n2, int n3, int n4, int[] nArray) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.doorActor = n4;
            this.switchActors = Arrays.copyOf(nArray, nArray.length);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.animation != null) {
                if (!this.animation.tick(scene)) {
                    return false;
                }
                this.animation = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 0) {
                scene.session.story.trace().add("PORTED source XHT-C1 opcode61 switches=" + Arrays.toString(this.switchActors) + " all nonzero room=[" + this.scene + "," + this.room + "]");
                this.animation = new SourceActorStateAnimation(this.doorActor, 1);
                return false;
            }
            if (this.phase == 1) {
                this.animation = new SourceActorStateAnimation(this.doorActor, 2);
                return false;
            }
            scene.session.story.eventState.op14CompleteEvent(this.scene, this.room, this.group);
            scene.session.story.trace().add("PORTED source XHT-C1 opcode60 door=" + this.doorActor + " states=[1,2] then op14 complete [" + this.scene + "," + this.room + "," + this.group + "]");
            return true;
        }
    }

    private static final class Lines
    implements Blocking {
        private final BichThuyStoryData.Line[] lines;
        private final int minRecord;
        private final int maxRecord;
        private int index;
        private Blocking wait;

        Lines(BichThuyStoryData.Line[] lineArray, int n, int n2) {
            this.lines = lineArray;
            this.minRecord = n;
            this.maxRecord = n2;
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
            while (this.index < this.lines.length && (this.lines[this.index].recordIndex < this.minRecord || this.lines[this.index].recordIndex > this.maxRecord)) {
                ++this.index;
            }
            if (this.index >= this.lines.length) {
                return true;
            }
            BichThuyStoryData.Line line = this.lines[this.index];
            if (line.opcode == 4) {
                scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
                scene.session.story.trace().add("PORTED source XHT-C1 op4 record=" + line.recordIndex + " speaker=\"" + line.speaker + "\"");
            } else {
                if (line.opcode == 45) {
                    XhtC1Runtime.advanceTask43(scene, "XHT-C1 10:11:g0 op45 record=" + line.recordIndex);
                }
                scene.text = TextBox.taskTip(line.text);
                scene.session.story.trace().add("PORTED source XHT-C1 op" + line.opcode + " record=" + line.recordIndex);
            }
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static final class SourceActorStateAnimation
    implements Blocking {
        private final int actorId;
        private final int state;
        private int waited;
        private boolean started;

        SourceActorStateAnimation(int n, int n2) {
            this.actorId = n;
            this.state = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor = scene.actors[this.actorId];
            if (!this.started) {
                this.started = true;
                actor.applyMode(this.state);
                return false;
            }
            ++this.waited;
            return actor.consumeCycleComplete() || actor.anim.isOnLastFrame() || this.waited > 90;
        }
    }
}

