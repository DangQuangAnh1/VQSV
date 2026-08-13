/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Objects;
import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.NiemThoC4StoryData;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldEncounterProducer;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.XhtC2StoryData;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class XhtC2Runtime {
    private static final int SHAPE_FIRST = 0;
    private static final int SHAPE_LAST = 27;
    private static final int GUARDIAN = 29;
    private static final int GUARDIAN_TRIGGER_X = 160;
    private static final int GUARDIAN_TRIGGER_Y = 80;
    private static final int GUARDIAN_TRIGGER_W = 64;
    private static final int GUARDIAN_TRIGGER_H = 16;
    private static final short[] PLAYER_MASK_FALLBACK = new short[]{-8, -8, 16, 16};
    private Blocking event;
    private Blocking boundaryEvent;
    private Actor roomAnchor;
    private Actor boundaryAnchor;
    private boolean guardianTriggerLatched;
    private boolean sceneryTriggerLatched;
    private boolean warningLatched;

    XhtC2Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 12;
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null || this.boundaryEvent != null;
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.owns(scene)) {
            throw new IllegalStateException("XHT-C2 owner invoked outside room10:12");
        }
        XhtC2Runtime.reconcileLegacyProgress(scene);
        if (this.roomAnchor != XhtC2Runtime.actor(scene, 28)) {
            this.roomAnchor = XhtC2Runtime.actor(scene, 28);
            this.event = null;
            this.guardianTriggerLatched = false;
            this.sceneryTriggerLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            XhtC2Runtime.reconcilePersistentActors(scene);
            XhtC2Runtime.traceGuardianGate(scene, "room-entry");
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source XHT-C2 Chi\u1ebfn Th\u1ea7n \u0110\u00e0 owner active room=[10,12]");
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                XhtC2Runtime.reconcilePersistentActors(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (!XhtC2Runtime.complete(scene, 10, 12, 0) && XhtC2Runtime.allShapesNonZero(scene)) {
            XhtC2Runtime.traceGuardianGate(scene, "all-shapes-tableau-start");
            this.event = new EntryTableau();
            return false;
        }
        if (XhtC2Runtime.complete(scene, 10, 12, 2) && !XhtC2Runtime.complete(scene, 10, 12, 3)) {
            this.event = new RoomSavePrompt();
            return false;
        }
        if (this.tryRoomTriggers(scene) || XhtC2Runtime.tryTransition(scene, 28, 2, 4, 10, 1)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (this.tryStartShapeBreak(scene) || this.tryRoomTriggers(scene)) {
            return false;
        }
        return XhtC2Runtime.tryTransition(scene, 28, 2, 4, 10, 1);
    }

    boolean tickNiemThoBoundary(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 4 || scene.session.world.currentRoomIndex != 10) {
            throw new IllegalStateException("XHT-C2 boundary invoked outside room4:10");
        }
        Actor actor = XhtC2Runtime.actor(scene, 1);
        if (this.boundaryAnchor != actor) {
            this.boundaryAnchor = actor;
            this.boundaryEvent = null;
            this.warningLatched = false;
        }
        if (this.boundaryEvent != null) {
            if (this.boundaryEvent.tick(scene)) {
                this.boundaryEvent = null;
            }
            return false;
        }
        if (XhtC2Runtime.complete(scene, 10, 11, 0) && !XhtC2Runtime.complete(scene, 4, 10, 1)) {
            scene.session.story.eventState.op23MarkEventComplete(4, 10, 0);
            scene.session.story.eventState.op14CompleteEvent(4, 10, 1);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source XHT-C2 4:10:g1 op15 [10,11,0] -> op23 [4,10,0] -> op14");
            return false;
        }
        if (XhtC2Runtime.tryTransition(scene, 0, 2, 4, 9, 2)) {
            return false;
        }
        if (!XhtC2Runtime.complete(scene, 4, 10, 0)) {
            boolean bl = scene.playerIntersectsSourceRect(95, 48, 48, 16);
            if (!bl) {
                this.warningLatched = false;
            }
            if (bl && !this.warningLatched) {
                this.warningLatched = true;
                this.boundaryEvent = new BoundaryWarning();
                return false;
            }
        } else if (XhtC2Runtime.tryTransition(scene, 1, 0, 10, 12, 28)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return XhtC2Runtime.tryTransition(scene, 0, 2, 4, 9, 2) || XhtC2Runtime.complete(scene, 4, 10, 0) && XhtC2Runtime.tryTransition(scene, 1, 0, 10, 12, 28);
    }

    static void reconcileLegacyProgress(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.mainTaskProgress == 43 && XhtC2Runtime.complete(scene, 10, 12, 1)) {
            XhtC2Runtime.advanceTask44(scene, "XHT-C2 legacy guardian completion reconciliation");
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED XHT-C2 idempotent task43->44 migration event10:12:g1 already inactive; retry state preserved");
        }
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 10 || scene.session.world.currentRoomIndex != 12) {
            return;
        }
        boolean bl = XhtC2Runtime.complete(scene, 10, 12, 0);
        for (int i = 0; i <= 27; ++i) {
            Actor actor = XhtC2Runtime.actor(scene, i);
            if (actor == null || !bl && !scene.session.world.sourceWorldFlags.contains(XhtC2Runtime.shapeFlag(i))) continue;
            actor.applyMode(2);
        }
        Actor actor = XhtC2Runtime.actor(scene, 29);
        if (actor != null) {
            boolean bl2 = XhtC2Runtime.complete(scene, 10, 12, 1) && XhtC2Runtime.complete(scene, 10, 12, 4);
            actor.visible = bl && !bl2;
            actor.applyMode(0);
        }
    }

    private boolean tryRoomTriggers(VqsvGameRuntime.Scene scene) {
        boolean bl = XhtC2Runtime.playerIntersectsGuardianTrigger(scene);
        if (!bl) {
            this.guardianTriggerLatched = false;
        }
        if (bl && !this.guardianTriggerLatched) {
            XhtC2Runtime.traceGuardianGate(scene, "guardian-rect-enter");
        }
        if (bl && !this.guardianTriggerLatched && XhtC2Runtime.complete(scene, 10, 12, 0) && !XhtC2Runtime.complete(scene, 10, 12, 1)) {
            this.guardianTriggerLatched = true;
            XhtC2Runtime.traceGuardianGate(scene, "guardian-initial-event-start");
            this.event = new GuardianEvent(false);
            return true;
        }
        if (bl && !this.guardianTriggerLatched && XhtC2Runtime.complete(scene, 10, 12, 1) && !XhtC2Runtime.complete(scene, 10, 12, 4)) {
            this.guardianTriggerLatched = true;
            XhtC2Runtime.traceGuardianGate(scene, "guardian-retry-event-start");
            this.event = new GuardianEvent(true);
            return true;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(96, 305, 64, 32);
        if (!bl2) {
            this.sceneryTriggerLatched = false;
        }
        if (bl2 && !this.sceneryTriggerLatched && !XhtC2Runtime.complete(scene, 10, 12, 2)) {
            this.sceneryTriggerLatched = true;
            this.event = new SingleLine(this, XhtC2StoryData.SCENERY_NOTICE){
                {
                    Objects.requireNonNull(xhtC2Runtime);
                    super(line);
                }

                @Override
                void onComplete(VqsvGameRuntime.Scene scene) {
                    XhtC2Runtime.finish(scene, 2, "scenery notice op13 [96,305,64,32]");
                }
            };
            return true;
        }
        return this.tryStartShapeBreak(scene);
    }

    private boolean tryStartShapeBreak(VqsvGameRuntime.Scene scene) {
        if (XhtC2Runtime.complete(scene, 10, 12, 0)) {
            return false;
        }
        for (int i = 0; i <= 27; ++i) {
            if (XhtC2Runtime.shapeNonZero(scene, i) || !scene.playerIntersectsActorSourceMask(i, true)) continue;
            this.event = new ShapeBreak(i);
            return true;
        }
        return false;
    }

    private static boolean allShapesNonZero(VqsvGameRuntime.Scene scene) {
        for (int i = 0; i <= 27; ++i) {
            if (XhtC2Runtime.shapeNonZero(scene, i)) continue;
            return false;
        }
        return true;
    }

    private static int nonZeroShapeCount(VqsvGameRuntime.Scene scene) {
        int n = 0;
        for (int i = 0; i <= 27; ++i) {
            if (!XhtC2Runtime.shapeNonZero(scene, i)) continue;
            ++n;
        }
        return n;
    }

    private static boolean playerIntersectsGuardianTrigger(VqsvGameRuntime.Scene scene) {
        if (VqsvFreeWorldEncounterProducer.battleActive(scene)) {
            return false;
        }
        short[] sArray = scene.player.collisionMask();
        if (sArray == null || sArray.length < 4) {
            sArray = PLAYER_MASK_FALLBACK;
        }
        return 224 >= scene.player.x + sArray[0] && 160 <= scene.player.x + sArray[0] + sArray[2] && 80 <= scene.player.y + sArray[1] + sArray[3] && 96 >= scene.player.y + sArray[1];
    }

    private static void traceGuardianGate(VqsvGameRuntime.Scene scene, String string) {
        Actor actor = XhtC2Runtime.actor(scene, 29);
        short[] sArray = scene.player.collisionMask();
        if (sArray == null || sArray.length < 4) {
            sArray = PLAYER_MASK_FALLBACK;
        }
        VqsvFreeWorldRuntime.writeMovementTrace(scene, "[VQSV-CHIEN-THAN-DA] stage=" + string + " scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex + " task=" + scene.session.story.mainTaskProgress + " player=[" + scene.player.x + "," + scene.player.y + "] playerMask=[" + sArray[0] + "," + sArray[1] + "," + sArray[2] + "," + sArray[3] + "] trigger=[160,80,64,16] shapes=" + XhtC2Runtime.nonZeroShapeCount(scene) + "/28 states={g0=" + XhtC2Runtime.sourceState(scene, 0) + ",g1=" + XhtC2Runtime.sourceState(scene, 1) + ",g2=" + XhtC2Runtime.sourceState(scene, 2) + ",g3=" + XhtC2Runtime.sourceState(scene, 3) + ",g4=" + XhtC2Runtime.sourceState(scene, 4) + "} guardian=" + (String)(actor == null ? "null" : "[" + actor.x + "," + actor.y + ",visible=" + actor.visible + ",mode=" + actor.appliedMode + "]"));
    }

    private static int sourceState(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.story.eventState.sourceEventState(10, 12, n);
    }

    private static boolean shapeNonZero(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = XhtC2Runtime.actor(scene, n);
        return actor != null && (actor.appliedMode > 0 || scene.session.world.sourceWorldFlags.contains(XhtC2Runtime.shapeFlag(n)));
    }

    static int shapeFlag(int n) {
        return 410000 + n;
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateInactive(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, String string) {
        scene.session.story.eventState.op14CompleteEvent(10, 12, n);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source XHT-C2 10:12:g" + n + " op14 " + string);
    }

    private static void advanceTask44(VqsvGameRuntime.Scene scene, String string) {
        if (scene.session.story.mainTaskProgress <= 44) {
            scene.sourceSetMainTaskProgress(44, string);
        } else {
            scene.session.story.trace().add("PORTED XHT-C2 task44 non-regression guard current=" + scene.session.story.mainTaskProgress + " source=" + string);
        }
    }

    private static void show(VqsvGameRuntime.Scene scene, XhtC2StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
        scene.session.story.trace().add("PORTED source XHT-C2 op4 record=" + line.record + " speaker=\"" + line.speaker + "\"");
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void showGuardian(VqsvGameRuntime.Scene scene) {
        scene.op56ActorVisibility(0, new int[]{29}, new int[]{0});
        scene.session.story.trace().add("PORTED source XHT-C2 op56 [0,1] actor29 state0 visible");
    }

    private static void hideGuardian(VqsvGameRuntime.Scene scene) {
        scene.op56ActorVisibility(1, new int[]{29}, new int[]{0});
        scene.session.story.trace().add("PORTED source XHT-C2 op56 [1,1] actor29 hidden");
    }

    private static void retireFutureWarning(VqsvGameRuntime.Scene scene) {
        scene.session.story.eventState.op23MarkEventComplete(4, 4, 1);
        scene.session.story.trace().add("PORTED source XHT-C2 op23 [4,4,1] future T\u01b0\u1edbng Qu\u00e2n warning retired; door remains C3-owned");
    }

    private static final class EntryTableau
    implements Blocking {
        private int phase;
        private Blocking wait;

        private EntryTableau() {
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
                    if (!XhtC2Runtime.allShapesNonZero(scene)) {
                        return false;
                    }
                    XhtC2Runtime.traceGuardianGate(scene, "tableau-camera-start");
                    scene.session.story.trace().add("PORTED source XHT-C2 opcode59 actors0-27 all state nonzero");
                    this.wait = new CameraMove(196, 56, false, 8);
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("XHT-C2 10:12:g0 guardian reveal", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    XhtC2Runtime.showGuardian(scene);
                    XhtC2Runtime.traceGuardianGate(scene, "tableau-guardian-shown");
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = new CameraMove(0, 0, true, 8);
                    return false;
                }
            }
            XhtC2Runtime.finish(scene, 0, "opcode59 -> op11 -> op9 -> op56 -> op11");
            XhtC2Runtime.traceGuardianGate(scene, "tableau-complete");
            return true;
        }
    }

    private static final class RoomSavePrompt
    implements Blocking {
        private final VqsvSavePromptBlocking prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint("scene10-room12-group3-op46", 10, 12, 3));
        private boolean entered;

        private RoomSavePrompt() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (!this.entered) {
                this.entered = true;
                scene.session.story.trace().add("PORTED source XHT-C2 10:12:g3 op15 [10,12,2] -> op46 canonical save prompt");
            }
            if (!this.prompt.tick(scene)) {
                return false;
            }
            XhtC2Runtime.finish(scene, 3, "save prompt saved=" + this.prompt.savedSuccessfully() + " cancelled=" + this.prompt.cancelled());
            return true;
        }
    }

    private static final class BoundaryWarning
    implements Blocking {
        private int phase;
        private Blocking wait;

        private BoundaryWarning() {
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
                NiemThoC4StoryData.Line line = NiemThoC4StoryData.EAST_WARNING;
                scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                return false;
            }
            scene.session.story.trace().add("PORTED source XHT-C2 4:10:g0 op13 warning -> op10 pushback -> op42 repeat");
            return true;
        }
    }

    private static final class GuardianEvent
    implements Blocking {
        private final boolean retry;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        private BattleRequest request;

        GuardianEvent(boolean bl) {
            this.retry = bl;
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
            return this.retry ? this.tickRetry(scene) : this.tickInitial(scene);
        }

        private boolean tickInitial(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    XhtC2Runtime.traceGuardianGate(scene, "guardian-initial-dialogue-start");
                    this.wait = new Lines(XhtC2StoryData.INITIAL_INTRO);
                    return false;
                }
                case 1: {
                    this.request = VqsvBattleEventDescriptor.SCENE10_ROOM12_GROUP1_CHIEN_THAN_DA.request(scene, 0);
                    XhtC2Runtime.traceGuardianGate(scene, "guardian-initial-battle-request");
                    ++this.phase;
                    return false;
                }
                case 2: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE10_ROOM12_GROUP1_CHIEN_THAN_DA.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        scene.session.story.trace().add("PORTED source XHT-C2 10:12:g1 player defeat: no task/event mutation");
                        return true;
                    }
                    this.phase = scene.battleResultIndex == 1 ? 3 : 9;
                    return false;
                }
                case 3: {
                    this.wait = new Lines(XhtC2StoryData.SUCCESS);
                    return false;
                }
                case 4: {
                    XhtC2Runtime.hideGuardian(scene);
                    ++this.phase;
                    return false;
                }
                case 5: {
                    XhtC2Runtime.retireFutureWarning(scene);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    XhtC2Runtime.advanceTask44(scene, "XHT-C2 10:12:g1 op45 capture");
                    scene.text = TextBox.taskTip("Ni\u00eam Th\u1ed5 Th\u00e0nh, tinh qu\u1eb7ng m\u1ecf, th\u1ee9c t\u1ec9nh T\u01b0\u1edbng Qu\u00e2n Gi\u1ea3i.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 7: {
                    scene.session.story.eventState.op23MarkEventComplete(10, 12, 4);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    XhtC2Runtime.finish(scene, 1, "initial guardian capture; retry retired");
                    return true;
                }
                case 9: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 10: {
                    this.wait = new Lines(XhtC2StoryData.SUCCESS);
                    return false;
                }
                case 11: {
                    XhtC2Runtime.retireFutureWarning(scene);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    XhtC2Runtime.advanceTask44(scene, "XHT-C2 10:12:g1 op45 non-capture");
                    scene.text = TextBox.taskTip("Ni\u00eam Th\u1ed5 Th\u00e0nh, tinh qu\u1eb7ng m\u1ecf, th\u1ee9c t\u1ec9nh T\u01b0\u1edbng Qu\u00e2n Gi\u1ea3i.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            XhtC2Runtime.finish(scene, 1, "initial guardian non-capture; retry remains active");
            return true;
        }

        private boolean tickRetry(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    XhtC2Runtime.traceGuardianGate(scene, "guardian-retry-dialogue-start");
                    this.wait = new Lines(XhtC2StoryData.RETRY_INTRO);
                    return false;
                }
                case 1: {
                    this.request = VqsvBattleEventDescriptor.SCENE10_ROOM12_GROUP4_CHIEN_THAN_DA.request(scene, 0);
                    XhtC2Runtime.traceGuardianGate(scene, "guardian-retry-battle-request");
                    ++this.phase;
                    return false;
                }
                case 2: {
                    if (!this.tickBattle(scene)) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE10_ROOM12_GROUP4_CHIEN_THAN_DA.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        scene.session.story.trace().add("PORTED source XHT-C2 10:12:g4 player defeat: retry remains active");
                        return true;
                    }
                    this.phase = scene.battleResultIndex == 1 ? 3 : 6;
                    return false;
                }
                case 3: {
                    this.wait = new Lines(XhtC2StoryData.RETRY_CAPTURE);
                    return false;
                }
                case 4: {
                    XhtC2Runtime.hideGuardian(scene);
                    ++this.phase;
                    return false;
                }
                case 5: {
                    XhtC2Runtime.finish(scene, 4, "retry guardian capture");
                    return true;
                }
                case 6: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 7: {
                    this.wait = new Lines(XhtC2StoryData.RETRY_MISS);
                    return false;
                }
            }
            scene.session.story.trace().add("PORTED source XHT-C2 10:12:g4 op42 retry remains active after non-capture");
            return true;
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene) {
            if (this.battle == null) {
                this.battle = XhtC2Runtime.transitionBattle(this.request);
                this.request = null;
                XhtC2Runtime.traceGuardianGate(scene, this.retry ? "guardian-retry-battle-runtime-start" : "guardian-initial-battle-runtime-start");
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            XhtC2Runtime.traceGuardianGate(scene, (this.retry ? "guardian-retry-battle-runtime-complete-result-" : "guardian-initial-battle-runtime-complete-result-") + scene.battleResultIndex);
            return true;
        }
    }

    private static final class ShapeBreak
    implements Blocking {
        private final int actorId;
        private int phase;
        private Blocking wait;

        ShapeBreak(int n) {
            this.actorId = n;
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
                this.wait = new ActorCycle(this.actorId, 1);
                return false;
            }
            Actor actor = XhtC2Runtime.actor(scene, this.actorId);
            if (actor != null) {
                actor.applyMode(2);
            }
            scene.session.world.sourceWorldFlags.add(XhtC2Runtime.shapeFlag(this.actorId));
            scene.session.story.trace().add("PORTED source XHT-C2 behavior6 shape actor=" + this.actorId + " state0->1->2 persistent=true");
            if (XhtC2Runtime.allShapesNonZero(scene)) {
                XhtC2Runtime.traceGuardianGate(scene, "last-shape-committed");
            }
            return true;
        }
    }

    private static final class Lines
    implements Blocking {
        private final XhtC2StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        Lines(XhtC2StoryData.Line ... lineArray) {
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
            XhtC2Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static class SingleLine
    implements Blocking {
        private final XhtC2StoryData.Line line;
        private Blocking wait;
        private boolean shown;

        SingleLine(XhtC2StoryData.Line line) {
            this.line = line;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (!this.shown) {
                this.shown = true;
                XhtC2Runtime.show(scene, this.line);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (!this.wait.tick(scene)) {
                return false;
            }
            this.onComplete(scene);
            return true;
        }

        void onComplete(VqsvGameRuntime.Scene scene) {
        }
    }

    private static final class CameraMove
    implements Blocking {
        private final int x;
        private final int y;
        private final boolean player;
        private final int speed;

        CameraMove(int n, int n2, boolean bl, int n3) {
            this.x = n;
            this.y = n2;
            this.player = bl;
            this.speed = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            int n = this.player ? scene.player.x : this.x;
            int n2 = this.player ? scene.player.y : this.y;
            scene.stopCameraFollow();
            scene.moveCameraToward(n, n2, this.speed);
            return scene.cameraCenteredOn(n, n2);
        }
    }

    private static final class ActorCycle
    implements Blocking {
        private final int actorId;
        private final int mode;
        private boolean started;
        private int waited;

        ActorCycle(int n, int n2) {
            this.actorId = n;
            this.mode = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor = XhtC2Runtime.actor(scene, this.actorId);
            if (actor == null) {
                return true;
            }
            if (!this.started) {
                this.started = true;
                actor.applyMode(this.mode);
                return false;
            }
            ++this.waited;
            return actor.consumeCycleComplete() || actor.anim.isOnLastFrame() || this.waited > 90;
        }
    }
}

