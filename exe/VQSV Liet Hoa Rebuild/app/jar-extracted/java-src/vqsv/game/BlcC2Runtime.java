/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.BlcC2StoryData;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSceneView;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;
import vqsv.world.WorldRoomCatalog;

final class BlcC2Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final ResetContract[] RESET_CONTRACTS = new ResetContract[]{new ResetContract(1, 1, 2, 112, 208, 112, 208, 3, false), new ResetContract(1, 2, 1, 160, 128, 160, 128, 4, false), new ResetContract(2, 0, 3, 160, 208, 160, 208, 2, true), new ResetContract(2, 1, 4, 128, 96, 128, 96, 5, true), new ResetContract(2, 2, 8, 192, 160, 192, 160, 9, true), new ResetContract(3, 0, 5, 111, 84, 111, 84, 3, true), new ResetContract(3, 1, 4, 119, 212, 119, 212, 2, true), new ResetContract(3, 2, 8, 192, 112, 192, 112, 9, true), new ResetContract(3, 3, 10, 256, 192, 256, 192, 11, true), new ResetContract(4, 0, 1, 47, 143, 47, 143, 6, true), new ResetContract(4, 1, 0, 48, 304, 48, 308, 8, true), new ResetContract(4, 2, 2, 256, 256, 256, 256, 7, true), new ResetContract(4, 4, 11, 240, 48, 240, 48, 12, true)};
    private static final VqsvSourceNpcDispatchFlow.Entry[] ROUTE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(29, 50, "Ailie", "Thi\u00ean Gi\u1edbi kh\u00f4ng c\u1ea7n ph\u1ea3i thay \u0111\u1ed5i."), VqsvSourceNpcDispatchFlow.ordinary(30, 57, "Rachel", "Cu\u1ed9c s\u1ed1ng c\u1ee7a nh\u00e2n lo\u1ea1i v\u1ed1n ng\u1eafn ng\u1ee7i nh\u01b0ng ng\u01b0\u1ee3c l\u1ea1i Thi\u00ean nh\u00e2n l\u1ea1i c\u00f3 th\u1ec3 s\u1ed1ng l\u00e2u h\u00e0ng tr\u0103m n\u0103m.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] TEMPLE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(16, 59, "Doranle", "K\u1ef3 th\u1eadt Thi\u00ean \u0110\u1ecba kh\u00f4ng ph\u1ea3i m\u1ed9t tr\u0103m n\u0103m m\u1edbi c\u00f3 th\u1ec3 li\u00ean th\u00f4ng m\u1ed9t l\u1ea7n. N\u1ebfu c\u00f3 th\u1ec3 t\u1eadp h\u1ee3p \u0111\u1ee7 3 v\u1ecb th\u00e1nh th\u00fa Thi\u00ean Gi\u1edbi, th\u1ea7n quan Thi\u00ean Gi\u1edbi c\u00f3 th\u1ec3 ph\u00e1t \u0111\u1ed9ng kh\u00f4ng gian truy\u1ec1n t\u1ed1ng thu\u1eadt \u0111\u1ec3 Thi\u00ean \u0110\u1ecba li\u00ean th\u00f4ng. Nh\u01b0nng n\u1ebfu l\u00e0m \u0111i\u1ec1u n\u00e0y c\u00f3 th\u1ec3 s\u1ebd ph\u1ea3i ch\u1ecbu s\u1ef1 tr\u1eebng ph\u1ea1t, m\u1ed9t c\u00e1i gi\u00e1 r\u1ea5t l\u1edbn \u0111\u1ec3 \u0111\u00e1nh \u0111\u1ed5i \u0111\u01b0\u1ee3c."), VqsvSourceNpcDispatchFlow.ordinary(17, 60, "Camille", "Thi\u00ean Gi\u1edbi V\u01b0\u01a1ng L\u00f4i D\u1ea1 b\u1ec7 h\u1ea1 c\u00f3 2 ng\u01b0\u1eddi con trai nh\u01b0ng \u0111\u1ec1u l\u1ea7n l\u01b0\u1ee3t b\u1ecb ti\u00eau vong. C\u00f2n 1 n\u1eef nhi l\u1ea1i m\u1ea5t t\u00edch. Th\u1eadt \u0111\u00e1ng ti\u1ebfc h\u1ecd c\u00f2n qu\u00e1 tr\u1ebb \u0111\u1ec3 g\u00e1nh v\u00e1c s\u1ee9 m\u1ec7nh n\u1eb7ng n\u1ec1."), VqsvSourceNpcDispatchFlow.ordinary(19, 126, "Tomas", "Ch\u00fang ta \u0111\u1ec1u mang huy\u1ebft th\u1ed1ng Thi\u00ean Gi\u1edbi, ch\u1ec9 c\u1ea7n huy v\u0169 c\u00e1nh, l\u00e0 c\u00f3 th\u1ec3 bay l\u01b0\u1ee3n.")};
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean introLatched;
    private boolean guardianLatched;

    BlcC2Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 7 && n2 == 4 || n == 10 && n2 >= 1 && n2 <= 4) {
            return true;
        }
        return n == 11 && n2 == 3 && BlcC2Runtime.complete(scene, 10, 4, 3) && !BlcC2Runtime.complete(scene, 11, 3, 4);
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.event = null;
            this.introLatched = false;
            this.guardianLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            BlcC2Runtime.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-blc-c2");
            scene.session.story.trace().add("PORTED source BLC-C2 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                BlcC2Runtime.reconcileRoomEntry(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 7) {
            return this.tickRouteEntry(scene);
        }
        if (n == 10) {
            return this.tickLaserRoute(scene, n2);
        }
        return this.tickTemple(scene);
    }

    private boolean tickRouteEntry(VqsvGameRuntime.Scene scene) {
        if (BlcC2Runtime.tryTransition(scene, 0, 2, 7, 3, 1) || BlcC2Runtime.tryTransition(scene, 1, 0, 10, 1, 7)) {
            return false;
        }
        if (!BlcC2Runtime.complete(scene, 7, 4, 0) && scene.actorActivationRequested(29)) {
            this.start(scene, new AilieBattle());
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, ROUTE_NPCS);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        BlcC2Runtime.tryTransition(scene, 0, 2, 7, 3, 1);
        BlcC2Runtime.tryTransition(scene, 1, 0, 10, 1, 7);
        return false;
    }

    private boolean tickLaserRoute(VqsvGameRuntime.Scene scene, int n) {
        ResetContract resetContract;
        boolean bl;
        if (BlcC2Runtime.tryLaserTransition(scene, n)) {
            return false;
        }
        if (n == 1) {
            bl = scene.playerIntersectsSourceRect(81, 257, 80, 16);
            if (!bl) {
                this.introLatched = false;
            }
            if (!this.introLatched && bl && scene.session.story.mainTaskProgress == 35 && BlcC2Runtime.complete(scene, 7, 3, 3) && !BlcC2Runtime.complete(scene, 10, 1, 0)) {
                this.introLatched = true;
                this.start(scene, new RouteIntroduction());
                return false;
            }
            if (BlcC2Runtime.complete(scene, 10, 1, 0) && !BlcC2Runtime.complete(scene, 10, 1, 3)) {
                this.start(scene, new RouteSavePrompt());
                return false;
            }
        }
        if (n == 4) {
            bl = scene.playerIntersectsSourceRect(130, 97, 32, 16);
            if (!bl) {
                this.guardianLatched = false;
            }
            if (!this.guardianLatched && bl && !BlcC2Runtime.complete(scene, 10, 4, 3) && scene.session.story.mainTaskProgress == 35) {
                this.guardianLatched = true;
                this.start(scene, new GuardianEvent(false));
                return false;
            }
            if (!this.guardianLatched && bl && BlcC2Runtime.complete(scene, 10, 4, 3) && !BlcC2Runtime.complete(scene, 10, 4, 5)) {
                this.guardianLatched = true;
                this.start(scene, new GuardianEvent(true));
                return false;
            }
        }
        if ((resetContract = BlcC2Runtime.requestedReset(scene, n)) != null) {
            this.start(scene, new LaserReset(resetContract));
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        BlcC2Runtime.tryLaserTransition(scene, n);
        return false;
    }

    private boolean tickTemple(VqsvGameRuntime.Scene scene) {
        if (BlcC2Runtime.tryTransition(scene, 0, 2, 7, 2, 7)) {
            return false;
        }
        if (scene.actorActivationRequested(19)) {
            this.start(scene, new WingGrant());
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, TEMPLE_NPCS);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        BlcC2Runtime.tryTransition(scene, 0, 2, 7, 2, 7);
        return false;
    }

    private static boolean tryLaserTransition(VqsvGameRuntime.Scene scene, int n) {
        switch (n) {
            case 1: {
                return BlcC2Runtime.tryTransition(scene, 5, 3, 10, 2, 6) || BlcC2Runtime.tryTransition(scene, 7, 2, 7, 4, 1);
            }
            case 2: {
                return BlcC2Runtime.tryTransition(scene, 6, 1, 10, 1, 5) || BlcC2Runtime.tryTransition(scene, 7, 0, 10, 3, 6);
            }
            case 3: {
                return BlcC2Runtime.tryTransition(scene, 6, 2, 10, 2, 7) || BlcC2Runtime.tryTransition(scene, 7, 2, 10, 4, 9);
            }
            case 4: {
                return BlcC2Runtime.tryTransition(scene, 9, 0, 10, 3, 7);
            }
        }
        return false;
    }

    private static ResetContract requestedReset(VqsvGameRuntime.Scene scene, int n) {
        for (ResetContract resetContract : RESET_CONTRACTS) {
            Actor actor = scene.actors[resetContract.targetActor];
            if (resetContract.room != n || actor == null || actor.x == resetContract.gateX && actor.y == resetContract.gateY || !scene.sourceObstacleActivationRequested(resetContract.triggerActor)) continue;
            scene.consumeActorActivation();
            return resetContract;
        }
        return null;
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    static boolean completedAilieTableauIsPassable(VqsvGameRuntime.Scene scene, int n) {
        return !(scene.session.world.currentSceneId != 7 || scene.session.world.currentRoomIndex != 4 || n != 28 && n != 29 || !BlcC2Runtime.complete(scene, 7, 4, 0) && scene.session.story.mainTaskProgress < 36);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source BLC-C2 event=[" + n + "," + n2 + "," + n3 + "] op14 " + string);
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        VqsvFreeWorldRuntime.reconcileBlcRouteCloudForCurrentSide(scene);
        if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 4 && BlcC2Runtime.complete(scene, 10, 4, 5) && scene.actors[10] != null) {
            scene.actors[10].visible = false;
            scene.actors[10].applyMode(0);
        }
    }

    private static void show(VqsvGameRuntime.Scene scene, BlcC2StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static final class AilieBattle
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private AilieBattle() {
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
                this.wait = new Lines(BlcC2StoryData.AILIE_CHALLENGE);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE7_ROOM4_GROUP0_AILIE.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "blc-c2-ailie");
                    this.battle = BlcC2Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "blc-c2-ailie");
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor.SCENE7_ROOM4_GROUP0_AILIE.consumeOp47(scene);
                if (scene.battleBranchTarget != 6) {
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, 5, 1);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            BlcC2Runtime.finish(scene, 7, 4, 0, "Ailie ordered opcode54 roster and item5 x1");
            return true;
        }
    }

    private static final class RouteIntroduction
    implements Blocking {
        private int phase;
        private Blocking wait;

        private RouteIntroduction() {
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
                    this.wait = scene.op9SourceEffect("BLC-C2 route intro fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    scene.setPlayerPositionApprox(112, 224);
                    scene.player.applyMode(0);
                    scene.player.direction = 2;
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("BLC-C2 route intro fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    this.wait = new Tip("Th\u00f4i T\u01b0\u01a1ng T\u1eed Di\u1ec5n K\u1ef3.");
                    return false;
                }
                case 4: {
                    this.wait = new RouteDemonstrationMove();
                    return false;
                }
                case 5: {
                    this.wait = new Tip("D\u00f9ng tia laser c\u00f3 th\u1ec3 th\u00f4ng qua. N\u1ebfu b\u1ea1n v\u00f4 t\u00ecnh \u0111\u1ea9y sai, c\u00f3 th\u1ec3 nh\u1ea5n v\u00e0o n\u00fat m\u00e0u tr\u1eafng \u0111\u1ec3 ph\u1ee5c h\u1ed3i.");
                    return false;
                }
                case 6: {
                    this.wait = new Tip("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    return false;
                }
            }
            BlcC2Runtime.finish(scene, 10, 1, 0, "laser route introduction");
            return true;
        }
    }

    private static final class RouteSavePrompt
    implements Blocking {
        private final VqsvSavePromptBlocking prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint("scene10-room1-laser-op46", 10, 1, 3));
        private boolean entered;

        private RouteSavePrompt() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.entered) {
                this.entered = true;
                scene.session.story.trace().add("PORTED source scene10 room1 group3 op15 [10,1,0] op46 canonical save prompt");
            }
            if (!this.prompt.tick(scene)) {
                return false;
            }
            BlcC2Runtime.finish(scene, 10, 1, 3, "save prompt saved=" + this.prompt.savedSuccessfully() + " cancelled=" + this.prompt.cancelled());
            return true;
        }
    }

    private static final class GuardianEvent
    implements Blocking {
        private final boolean retry;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GuardianEvent(boolean bl) {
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
            if (this.phase == 0) {
                this.wait = new Lines(BlcC2StoryData.GUARDIAN_INTRO);
                return false;
            }
            if (this.phase == 1) {
                return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM4_GROUP3_LOI_KY_LAN);
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor.SCENE10_ROOM4_GROUP3_LOI_KY_LAN.consumeOp47(scene);
                if (scene.battleResultIndex == 2) {
                    return true;
                }
                this.phase = scene.battleResultIndex == 1 ? 3 : 6;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(BlcC2StoryData.GUARDIAN_SUCCESS);
                return false;
            }
            if (this.phase == 4) {
                GuardianEvent.hideGuardian(scene);
                scene.session.story.eventState.op23MarkEventComplete(10, 4, 5);
                ++this.phase;
                return false;
            }
            if (this.phase == 6) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 7) {
                this.wait = new Lines(BlcC2StoryData.GUARDIAN_SUCCESS);
                return false;
            }
            if (this.phase == 5 || this.phase == 8) {
                scene.sourceSetMainTaskProgress(36, "BLC-C2 scene10 room4 group3 op45");
                this.wait = new Tip("Tr\u1edf l\u1ea1i [V\u0129nh H\u1eb1ng \u0110\u00edch Kinh Phi\u00ean] Th\u00e1nh \u0110i\u1ec7n t\u00ecm Tomas.");
                this.phase = 9;
                return false;
            }
            BlcC2Runtime.finish(scene, 10, 4, 3, "L\u00f4i K\u1ef3 L\u00e2n guardian result=" + scene.battleResultIndex);
            return true;
        }

        private boolean tickRetry(VqsvGameRuntime.Scene scene) {
            if (this.phase == 0) {
                this.wait = new Lines(BlcC2StoryData.RETRY_OPEN);
                return false;
            }
            if (this.phase == 1) {
                return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE10_ROOM4_GROUP5_LOI_KY_LAN_RETRY);
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor.SCENE10_ROOM4_GROUP5_LOI_KY_LAN_RETRY.consumeOp47(scene);
                if (scene.battleResultIndex == 2) {
                    return true;
                }
                this.phase = scene.battleResultIndex == 1 ? 3 : 6;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(BlcC2StoryData.RETRY_CAPTURED);
                return false;
            }
            if (this.phase == 4) {
                GuardianEvent.hideGuardian(scene);
                BlcC2Runtime.finish(scene, 10, 4, 5, "L\u00f4i K\u1ef3 L\u00e2n retry captured");
                return true;
            }
            if (this.phase == 6) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 7) {
                this.wait = new Lines(BlcC2StoryData.RETRY_MISSED);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene10 room4 group5 op42 non-capture retry remains active");
            return true;
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            if (this.battle == null) {
                BattleRequest battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
                NguyenMocRoutePresentationPolicy.enterBattle(scene, "blc-c2-loi-ky-lan");
                this.battle = BlcC2Runtime.transitionBattle(battleRequest);
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            NguyenMocRoutePresentationPolicy.resumeWorld(scene, "blc-c2-loi-ky-lan");
            ++this.phase;
            return false;
        }

        private static void hideGuardian(VqsvGameRuntime.Scene scene) {
            scene.op56ActorVisibility(1, new int[]{10}, new int[]{0});
            scene.session.story.trace().add("PORTED source scene10 room4 op56 hide actor10");
        }
    }

    private static final class ResetContract {
        final int room;
        final int group;
        final int targetActor;
        final int gateX;
        final int gateY;
        final int resetX;
        final int resetY;
        final int triggerActor;
        final boolean cameraSequence;

        private ResetContract(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, boolean bl) {
            this.room = n;
            this.group = n2;
            this.targetActor = n3;
            this.gateX = n4;
            this.gateY = n5;
            this.resetX = n6;
            this.resetY = n7;
            this.triggerActor = n8;
            this.cameraSequence = bl;
        }
    }

    private static final class LaserReset
    implements Blocking {
        private final ResetContract contract;
        private int phase;

        private LaserReset(ResetContract resetContract) {
            this.contract = resetContract;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.contract.cameraSequence) {
                LaserReset.resetActor(scene, this.contract);
                return true;
            }
            if (this.phase == 0) {
                Actor actor = scene.actors[this.contract.targetActor];
                VqsvSceneView.moveCameraToward(scene, actor.x, actor.y, 8);
                if (VqsvSceneView.cameraCenteredOn(scene, actor.x, actor.y)) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 1) {
                VqsvSceneView.moveCameraToward(scene, this.contract.resetX, this.contract.resetY, 8);
                if (VqsvSceneView.cameraCenteredOn(scene, this.contract.resetX, this.contract.resetY)) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 2) {
                LaserReset.resetActor(scene, this.contract);
                ++this.phase;
                return false;
            }
            VqsvSceneView.moveCameraToward(scene, scene.player.x, scene.player.y, 8);
            return VqsvSceneView.cameraCenteredOn(scene, scene.player.x, scene.player.y);
        }

        private static void resetActor(VqsvGameRuntime.Scene scene, ResetContract resetContract) {
            Actor actor = scene.actors[resetContract.targetActor];
            actor.x = resetContract.resetX;
            actor.y = resetContract.resetY;
            actor.applyMode(0);
            WorldRoomCatalog.ActorDefinition actorDefinition = WorldRoomCatalog.room(10, resetContract.room).actor(resetContract.targetActor);
            if (actorDefinition.x == actor.x && actorDefinition.y == actor.y) {
                scene.session.world.forgetActorPosition(10, resetContract.room, resetContract.targetActor);
            } else {
                scene.session.world.rememberActorPosition(10, resetContract.room, resetContract.targetActor, actor.x, actor.y);
            }
            scene.session.story.trace().add("PORTED source scene10 room=" + resetContract.room + " group=" + resetContract.group + " op57 keyboard-contact trigger=" + resetContract.triggerActor + " op58 reset actor=" + resetContract.targetActor + " position=[" + actor.x + "," + actor.y + "] op42 repeatable");
        }
    }

    private static final class WingGrant
    implements Blocking {
        private int phase;
        private Blocking wait;

        private WingGrant() {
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
                this.wait = new Lines(BlcC2StoryData.WINGS);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op19SpecialReward(3, 1);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 2) {
                scene.sourceSetMainTaskProgress(37, "BLC-C2 scene11 room3 group4 op45");
                this.wait = new Tip("\u0110\u1ebfn [Kh\u00f4ng Gian Minh T\u01b0\u1edfng] th\u1ee9c t\u1ec9nh Minh V\u01b0\u01a1ng Long.");
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Tip("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                return false;
            }
            BlcC2Runtime.finish(scene, 11, 3, 4, "Tomas wings special reward3 x1 and task37");
            return true;
        }
    }

    private static final class Tip
    implements Blocking {
        private final String text;
        private Blocking wait;

        private Tip(String string) {
            this.text = string;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait == null) {
                scene.text = TextBox.taskTip(this.text);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            return this.wait.tick(scene);
        }
    }

    private static final class Lines
    implements Blocking {
        private final BlcC2StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        private Lines(BlcC2StoryData.Line line) {
            this(new BlcC2StoryData.Line[]{line});
        }

        private Lines(BlcC2StoryData.Line[] lineArray) {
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
            }
            if (this.index >= this.lines.length) {
                return true;
            }
            BlcC2Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static final class RouteDemonstrationMove
    implements Blocking {
        private int remaining = 16;
        private boolean started;

        private RouteDemonstrationMove() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor = scene.actors[2];
            if (!this.started) {
                this.started = true;
                scene.player.direction = 2;
                scene.player.applyMode(3);
                actor.direction = 2;
                actor.applyMode(0);
            }
            if (this.remaining-- <= 0) {
                scene.player.applyMode(0);
                actor.applyMode(0);
                scene.session.world.rememberActorPosition(10, 1, 2, actor.x, actor.y);
                scene.session.story.trace().add("PORTED source scene10 room1 group0 op10 actors=[2,-1] direction=[2,2] speed=[4,4] duration=[16,16] laser=[" + actor.x + "," + actor.y + "] player=[" + scene.player.x + "," + scene.player.y + "]");
                return true;
            }
            actor.y -= 4;
            scene.player.y -= 4;
            scene.session.world.playerX = scene.player.x;
            scene.session.world.playerY = scene.player.y;
            scene.setCameraCenter(scene.player.x, scene.player.y);
            return false;
        }
    }
}

