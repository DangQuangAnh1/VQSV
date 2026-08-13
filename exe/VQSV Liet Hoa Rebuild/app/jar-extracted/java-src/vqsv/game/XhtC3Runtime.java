/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.XhtC3StoryData;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class XhtC3Runtime {
    private static final int SWITCH_A = 10;
    private static final int SWITCH_B = 30;
    private static final int DOOR = 31;
    private static final int GUARDIAN = 1;
    private static final int MINE_WARNING_X = 480;
    private static final int MINE_WARNING_Y = 48;
    private static final int MINE_WARNING_W = 16;
    private static final int MINE_WARNING_H = 64;
    private static final int ICE_TERRAIN = 3;
    private static final int BLOCKED_TERRAIN = 1;
    private static final int BADGE_GATED_TERRAIN = 2;
    private static final int THUY_LAM_BADGE = 3;
    private static final int ICE_LOOK_AHEAD = 16;
    private static final int ICE_CARRY_SPEED = 8;
    private static final int ICE_FINAL_STEP = 4;
    private Blocking event;
    private Blocking boundaryEvent;
    private Actor roomAnchor;
    private Actor boundaryAnchor;
    private boolean warningLatched;
    private boolean guardianTriggerLatched;
    private boolean iceNoticeLatched;
    private boolean iceSliding;
    private int iceDirection;

    XhtC3Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 0;
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null || this.boundaryEvent != null;
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.owns(scene)) {
            throw new IllegalStateException("XHT-C3 owner invoked outside room10:0");
        }
        XhtC3Runtime.reconcileLegacyProgress(scene);
        if (this.roomAnchor != XhtC3Runtime.actor(scene, 2)) {
            this.roomAnchor = XhtC3Runtime.actor(scene, 2);
            this.event = null;
            this.guardianTriggerLatched = false;
            this.iceNoticeLatched = false;
            this.iceSliding = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            XhtC3Runtime.reconcilePersistentActors(scene);
            XhtC3Runtime.syncChest(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-xht-c3");
            scene.session.story.trace().add("PORTED source XHT-C3 T\u01b0\u01a1ng Qu\u00e2n Gi\u1ea3i owner active room=[10,0]");
        }
        XhtC3Runtime.syncChest(scene);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                XhtC3Runtime.reconcilePersistentActors(scene);
                XhtC3Runtime.syncChest(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (XhtC3Runtime.complete(scene, 10, 0, 0) && !XhtC3Runtime.complete(scene, 10, 0, 2)) {
            this.startEvent(new RoomSavePrompt());
            return false;
        }
        if (this.tryRoomInteractions(scene) || XhtC3Runtime.tryTransition(scene, 2, 2, 4, 4, 31)) {
            return false;
        }
        this.tickIceWorld(scene);
        if (this.tryRoomInteractions(scene)) {
            return false;
        }
        return XhtC3Runtime.tryTransition(scene, 2, 2, 4, 4, 31);
    }

    boolean tryHandleRoom4Boundary(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 4 || scene.session.world.currentRoomIndex != 4) {
            return false;
        }
        Actor actor = XhtC3Runtime.actor(scene, 31);
        if (this.boundaryAnchor != actor) {
            this.boundaryAnchor = actor;
            this.boundaryEvent = null;
            this.warningLatched = false;
            XhtC3Runtime.reconcilePersistentActors(scene);
        }
        if (this.boundaryEvent != null) {
            if (this.boundaryEvent.tick(scene)) {
                this.boundaryEvent = null;
                XhtC3Runtime.reconcilePersistentActors(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return true;
        }
        if (!XhtC3Runtime.complete(scene, 4, 4, 0)) {
            if (this.tryActivateSwitch(scene, 10) || this.tryActivateSwitch(scene, 30)) {
                return true;
            }
            if (XhtC3Runtime.switchActive(scene, 10) && XhtC3Runtime.switchActive(scene, 30)) {
                this.boundaryEvent = new MineDoorEvent();
                return true;
            }
        }
        if (!XhtC3Runtime.complete(scene, 4, 4, 1)) {
            boolean bl = XhtC3Runtime.playerMaskIntersectsMineWarning(scene);
            if (!bl) {
                this.warningLatched = false;
            }
            if (bl && !this.warningLatched) {
                this.warningLatched = true;
                this.boundaryEvent = new MineWarning();
                return true;
            }
        }
        return XhtC3Runtime.complete(scene, 4, 4, 0) && XhtC3Runtime.complete(scene, 4, 4, 1) && XhtC3Runtime.tryTransition(scene, 31, 0, 10, 0, 2);
    }

    static void reconcileLegacyProgress(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.mainTaskProgress == 44 && XhtC3Runtime.complete(scene, 10, 0, 1)) {
            XhtC3Runtime.advanceTask45(scene, "XHT-C3 legacy guardian completion reconciliation");
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED XHT-C3 idempotent task44->45 migration event10:0:g1 already inactive; retry state preserved");
        }
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        Actor actor;
        if (scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex == 4) {
            boolean bl = XhtC3Runtime.complete(scene, 4, 4, 0);
            for (int n : new int[]{10, 30}) {
                Actor actor2 = XhtC3Runtime.actor(scene, n);
                if (actor2 == null || !bl && !XhtC3Runtime.switchActive(scene, n)) continue;
                actor2.applyMode(2);
            }
            Object object = XhtC3Runtime.actor(scene, 31);
            if (object != null && bl) {
                ((Actor)object).applyMode(2);
            }
        }
        if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 0 && (actor = XhtC3Runtime.actor(scene, 1)) != null) {
            boolean bl = XhtC3Runtime.complete(scene, 10, 0, 1) && XhtC3Runtime.complete(scene, 10, 0, 3);
            actor.visible = !bl;
            actor.applyMode(0);
        }
    }

    private boolean tryActivateSwitch(VqsvGameRuntime.Scene scene, int n) {
        if (XhtC3Runtime.switchActive(scene, n) || !scene.actorActivationRequested(n)) {
            return false;
        }
        Actor actor = XhtC3Runtime.actor(scene, n);
        if (actor == null || actor.variant != 4) {
            throw new IllegalStateException("XHT-C3 mine switch mismatch actor=" + n);
        }
        scene.consumeActorActivation();
        this.boundaryEvent = new SwitchActivation(n);
        return true;
    }

    private boolean tryRoomInteractions(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(96, 96, 64, 16);
        if (!bl) {
            this.guardianTriggerLatched = false;
        }
        if (bl && !this.guardianTriggerLatched && !XhtC3Runtime.complete(scene, 10, 0, 1)) {
            this.guardianTriggerLatched = true;
            this.startEvent(new GuardianEvent(false));
            return true;
        }
        if (bl && !this.guardianTriggerLatched && XhtC3Runtime.complete(scene, 10, 0, 1) && !XhtC3Runtime.complete(scene, 10, 0, 3)) {
            this.guardianTriggerLatched = true;
            this.startEvent(new GuardianEvent(true));
            return true;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(16, 304, 64, 16);
        if (!bl2) {
            this.iceNoticeLatched = false;
        }
        if (bl2 && !this.iceNoticeLatched && !XhtC3Runtime.complete(scene, 10, 0, 0)) {
            this.iceNoticeLatched = true;
            this.startEvent(new IceNotice());
            return true;
        }
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 0, 1, 2);
        if (blocking != null) {
            this.startEvent(blocking);
            return true;
        }
        return false;
    }

    private void tickIceWorld(VqsvGameRuntime.Scene scene) {
        int n = scene.player.x;
        int n2 = scene.player.y;
        if (!this.iceSliding) {
            scene.tickFreeWorldPlayerWithoutEncounters();
            if ((scene.player.x != n || scene.player.y != n2) && XhtC3Runtime.terrain(scene, scene.player.x, scene.player.y) == 3) {
                this.iceSliding = true;
                this.iceDirection = scene.player.direction;
                scene.player.applyMode(0);
                scene.session.story.trace().add("PORTED source XHT-C3 terrain3 enter player state6 direction=" + this.iceDirection);
            }
            return;
        }
        if (!this.sourceIceCanCarry(scene)) {
            XhtC3Runtime.moveIcePlayerUnchecked(scene, this.iceDirection, 4);
            this.iceSliding = false;
            scene.player.direction = this.iceDirection;
            scene.player.applyMode(0);
            scene.setCameraCenter(scene.player.x, scene.player.y);
            scene.session.story.trace().add("PORTED source XHT-C3 terrain3 exit player state6 direction=" + this.iceDirection + " finalStep=4");
            return;
        }
        XhtC3Runtime.moveIcePlayerUnchecked(scene, this.iceDirection, 8);
        scene.player.applyMode(0);
        scene.setCameraCenter(scene.player.x, scene.player.y);
    }

    private void startEvent(Blocking blocking) {
        this.iceSliding = false;
        this.event = blocking;
    }

    private static int terrain(VqsvGameRuntime.Scene scene, int n, int n2) {
        return scene.mapRenderer == null ? -1 : scene.mapRenderer.terrainAtWorld(n, n2);
    }

    private boolean sourceIceCanCarry(VqsvGameRuntime.Scene scene) {
        if (XhtC3Runtime.terrain(scene, scene.player.x, scene.player.y) != 3) {
            return false;
        }
        int n = scene.player.x;
        int n2 = scene.player.y;
        if (this.iceDirection == 0) {
            n2 += 16;
        } else if (this.iceDirection == 1) {
            n += 16;
        } else if (this.iceDirection == 2) {
            n2 -= 16;
        } else if (this.iceDirection == 3) {
            n -= 16;
        }
        int n3 = XhtC3Runtime.terrain(scene, n, n2);
        return n3 != 1 && (n3 != 2 || scene.session.progression.badges.achieved(3));
    }

    private static void moveIcePlayerUnchecked(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n == 0) {
            scene.player.y += n2;
        } else if (n == 1) {
            scene.player.x += n2;
        } else if (n == 2) {
            scene.player.y -= n2;
        } else if (n == 3) {
            scene.player.x -= n2;
        }
        scene.player.direction = n;
        scene.session.world.playerX = scene.player.x;
        scene.session.world.playerY = scene.player.y;
    }

    private static void syncChest(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 0) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 0);
        }
    }

    private static boolean switchActive(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.world.sourceWorldFlags.contains(XhtC3Runtime.switchFlag(n));
    }

    static int switchFlag(int n) {
        return 420000 + n;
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

    private static boolean playerMaskIntersectsMineWarning(VqsvGameRuntime.Scene scene) {
        return scene.playerIntersectsSourceRect(480, 48, 16, 64);
    }

    private static void repairMineWarningExit(VqsvGameRuntime.Scene scene) {
        if (!XhtC3Runtime.playerMaskIntersectsMineWarning(scene)) {
            return;
        }
        scene.session.world.playerX = scene.player.x = Math.min(scene.player.x, 471);
        scene.session.world.playerY = scene.player.y;
        scene.setCameraCenter(scene.player.x, scene.player.y);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, String string) {
        scene.session.story.eventState.op14CompleteEvent(10, 0, n);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source XHT-C3 10:0:g" + n + " op14 " + string);
    }

    private static void advanceTask45(VqsvGameRuntime.Scene scene, String string) {
        if (scene.session.story.mainTaskProgress <= 45) {
            scene.sourceSetMainTaskProgress(45, string);
        } else {
            scene.session.story.trace().add("PORTED XHT-C3 task45 non-regression guard current=" + scene.session.story.mainTaskProgress + " source=" + string);
        }
    }

    private static void show(VqsvGameRuntime.Scene scene, XhtC3StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
        scene.session.story.trace().add("PORTED source XHT-C3 op4 record=" + line.record + " speaker=\"" + line.speaker + "\"");
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void hideGuardian(VqsvGameRuntime.Scene scene) {
        scene.op56ActorVisibility(1, new int[]{1}, new int[]{0});
        scene.session.story.trace().add("PORTED source XHT-C3 op56 [1,1] actor1 hidden");
    }

    private static final class RoomSavePrompt
    implements Blocking {
        private final VqsvSavePromptBlocking prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint("scene10-room0-group2-op46", 10, 0, 2));
        private boolean entered;

        private RoomSavePrompt() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (!this.entered) {
                this.entered = true;
                scene.session.story.trace().add("PORTED source XHT-C3 10:0:g2 op15 [10,0,0] -> op46 canonical save prompt");
            }
            if (!this.prompt.tick(scene)) {
                return false;
            }
            XhtC3Runtime.finish(scene, 2, "save prompt saved=" + this.prompt.savedSuccessfully() + " cancelled=" + this.prompt.cancelled());
            return true;
        }
    }

    private static final class MineDoorEvent
    implements Blocking {
        private Blocking wait;
        private int phase;

        private MineDoorEvent() {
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
                scene.session.story.trace().add("PORTED source XHT-C3 opcode59 actors=[10,30] all state nonzero");
                this.wait = new ActorCycle(31, 1);
                return false;
            }
            if (this.phase == 1) {
                this.wait = new ActorCycle(31, 2);
                return false;
            }
            scene.session.story.eventState.op14CompleteEvent(4, 4, 0);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source XHT-C3 4:4:g0 op60 actor31 states1->2 -> op14");
            return true;
        }
    }

    private static final class MineWarning
    implements Blocking {
        private Blocking wait;
        private int phase;

        private MineWarning() {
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
                scene.text = TextBox.dialog(scene.font, "Neil", "Th\u1ea7n th\u00fa l\u00e0 n\u01a1i kh\u00f4ng th\u1ec3 t\u00f9y ti\u1ec7n ra v\u00e0o.", 0, 0);
                this.wait = new MineWarningTextWait();
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(3, 4, 8);
                return false;
            }
            XhtC3Runtime.repairMineWarningExit(scene);
            scene.session.story.trace().add("PORTED source XHT-C3 4:4:g1 warning -> op10 [-1,3,4,8] -> op42 repeat");
            return true;
        }
    }

    private static final class SwitchActivation
    implements Blocking {
        private final int actorId;
        private Blocking wait;
        private int phase;

        SwitchActivation(int n) {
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
            Actor actor = XhtC3Runtime.actor(scene, this.actorId);
            if (actor != null) {
                actor.applyMode(2);
            }
            scene.session.world.sourceWorldFlags.add(XhtC3Runtime.switchFlag(this.actorId));
            scene.session.story.trace().add("PORTED source XHT-C3 mine switch actor=" + this.actorId + " state0->1->2 persistent=true");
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
                    this.wait = new Lines(XhtC3StoryData.GUARDIAN_INTRO);
                    return false;
                }
                case 1: {
                    this.request = VqsvBattleEventDescriptor.SCENE10_ROOM0_GROUP1_TUONG_QUAN_GIAI.request(scene, 0);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    if (!this.tickBattle(scene, "initial")) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE10_ROOM0_GROUP1_TUONG_QUAN_GIAI.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        scene.session.story.trace().add("PORTED source XHT-C3 10:0:g1 player defeat: no task/event mutation");
                        return true;
                    }
                    this.phase = scene.battleResultIndex == 1 ? 3 : 9;
                    return false;
                }
                case 3: {
                    this.wait = new Lines(XhtC3StoryData.CAPTURE_SUCCESS);
                    return false;
                }
                case 4: {
                    XhtC3Runtime.advanceTask45(scene, "XHT-C3 10:0:g1 op45 capture");
                    scene.text = TextBox.taskTip("Tr\u1edf l\u1ea1i Thi\u00ean Gi\u1edbi t\u00ecm Tomas \u0111\u1ec3 t\u00ecm c\u00e1ch quay l\u1ea1i Thi\u00ean \u0110\u1ecba chi s\u01a1.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 5: {
                    XhtC3Runtime.hideGuardian(scene);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    scene.session.story.eventState.op23MarkEventComplete(10, 0, 3);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    XhtC3Runtime.finish(scene, 1, "initial guardian capture; retry retired");
                    return true;
                }
                case 9: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 10: {
                    this.wait = new Lines(XhtC3StoryData.NON_CAPTURE_SUCCESS);
                    return false;
                }
                case 11: {
                    XhtC3Runtime.advanceTask45(scene, "XHT-C3 10:0:g1 op45 non-capture");
                    scene.text = TextBox.taskTip("Tr\u1edf l\u1ea1i Thi\u00ean Gi\u1edbi t\u00ecm Tomas \u0111\u1ec3 t\u00ecm c\u00e1ch quay l\u1ea1i Thi\u00ean \u0110\u1ecba chi s\u01a1.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            XhtC3Runtime.finish(scene, 1, "initial guardian non-capture; retry remains active");
            return true;
        }

        private boolean tickRetry(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(XhtC3StoryData.RETRY_INTRO);
                    return false;
                }
                case 1: {
                    this.request = VqsvBattleEventDescriptor.SCENE10_ROOM0_GROUP3_TUONG_QUAN_GIAI.request(scene, 0);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    if (!this.tickBattle(scene, "retry")) {
                        return false;
                    }
                    VqsvBattleEventDescriptor.SCENE10_ROOM0_GROUP3_TUONG_QUAN_GIAI.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        scene.session.story.trace().add("PORTED source XHT-C3 10:0:g3 player defeat: retry remains active");
                        return true;
                    }
                    this.phase = scene.battleResultIndex == 1 ? 3 : 6;
                    return false;
                }
                case 3: {
                    this.wait = new Lines(XhtC3StoryData.RETRY_CAPTURE);
                    return false;
                }
                case 4: {
                    XhtC3Runtime.hideGuardian(scene);
                    ++this.phase;
                    return false;
                }
                case 5: {
                    XhtC3Runtime.finish(scene, 3, "retry guardian capture");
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
                    this.wait = new Lines(XhtC3StoryData.RETRY_MISS);
                    return false;
                }
            }
            scene.session.story.trace().add("PORTED source XHT-C3 10:0:g3 op42 retry remains active after non-capture");
            return true;
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene, String string) {
            if (this.battle == null) {
                NguyenMocRoutePresentationPolicy.enterBattle(scene, "xht-c3-tuong-quan-" + string);
                this.battle = XhtC3Runtime.transitionBattle(this.request);
                this.request = null;
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            NguyenMocRoutePresentationPolicy.resumeWorld(scene, "xht-c3-tuong-quan-" + string);
            return true;
        }
    }

    private static final class IceNotice
    implements Blocking {
        private Blocking wait;
        private boolean shown;

        private IceNotice() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (!this.shown) {
                this.shown = true;
                scene.text = TextBox.taskTip("\u0110\u00e2y l\u00e0 m\u1ed9t s\u00e2n tr\u01b0\u1ee3t, mu\u1ed1n ph\u00e1t huy c\u1ea7n ph\u1ea3i bi\u1ebft v\u1eadn d\u1ee5ng s\u1ef1 kh\u00e9o l\u00e9o v\u1ed1n c\u00f3!");
                scene.session.story.trace().add("PORTED source XHT-C3 10:0:g0 op40 ice-field notice");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (!this.wait.tick(scene)) {
                return false;
            }
            XhtC3Runtime.finish(scene, 0, "ice-field op13 [16,304,64,16] notice");
            return true;
        }
    }

    private static final class Lines
    implements Blocking {
        private final XhtC3StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        Lines(XhtC3StoryData.Line ... lineArray) {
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
            XhtC3Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static final class MineWarningTextWait
    implements Blocking {
        private MineWarningTextWait() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (scene.text == null) {
                return true;
            }
            if (scene.text.readyForKey && scene.consumeConfirm()) {
                return scene.text.confirm();
            }
            return false;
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
            Actor actor = XhtC3Runtime.actor(scene, this.actorId);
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

