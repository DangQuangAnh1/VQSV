/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.Delay;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.NiemThoC1StoryData;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.game.XhtC3Runtime;
import vqsv.gameplay.PetBankExpansionService;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NiemThoC1Runtime
implements Blocking,
SourceWorldPanelOpen {
    static final int SCENE = 4;
    static final int ARRIVAL_ROOM = 0;
    private static final int FIELD_SHOP_SCENE = 11;
    private static final int FIELD_SHOP_ROOM = 17;
    private static final VqsvSourceNpcDispatchFlow.Entry WEST_RUINS_NPC = VqsvSourceNpcDispatchFlow.ordinary(46, 65, "Owen", "K\u1ef3 th\u1eadt ch\u00ednh ta \u0111\u00e3 b\u1ecf \u0111\u00f3i c\u00e1c vong linh n\u00e0y... Ha ha! Th\u1ebf n\u00e0o? Tin r\u1ed3i ch\u1ee9?");
    private static final VqsvSourceNpcDispatchFlow.Entry[] ARRIVAL_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(9, 10, "Binh l\u00ednh H\u1eafc Long", "M\u1ed9t k\u1ebb tr\u00f4ng coi th\u1ee9c \u0103n cho s\u1ee7ng v\u1eadt th\u1eadt l\u00e0 t\u1ebb nh\u1ea1t...A a a"), VqsvSourceNpcDispatchFlow.wharfService(12, 0, "Thuy\u1ec1n tr\u01b0\u1edfng", "Mu\u1ed1n l\u00ean thuy\u1ec1n \u0111i \u0111\u00e2u?", 2)};
    private static final VqsvSourceNpcDispatchFlow.Entry[] MINE_ONE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(10, 162, "Senta", "Hi\u1ec7n t\u1ea1i c\u00f3 r\u1ea5t nhi\u1ec1u nghi\u00ean c\u1ee9u v\u1ec1 s\u1ee7ng v\u1eadt."), VqsvSourceNpcDispatchFlow.ordinary(12, 102, "Atai", "H\u00f4m nay nh\u00ecn ai c\u0169ng th\u1ea5y ng\u1ee9a m\u1eaft th\u1eadt."), VqsvSourceNpcDispatchFlow.ordinary(14, 101, "Kewpie", "Ta kh\u00f4ng mu\u1ed1n g\u00e2y b\u1ea5t h\u00f2a v\u1edbi k\u1ebb l\u1ea1.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] MINE_TWO_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(22, 103, "QiuSe", "L\u1ea1i mu\u1ed1n \u0111\u00e1nh \u0111\u1ea5m ch\u00fat r\u1ed3i."), VqsvSourceNpcDispatchFlow.ordinary(24, 0, "Hani", "..."), VqsvSourceNpcDispatchFlow.ordinary(26, 104, "Nasha", "\u0110\u1eebng nh\u00ecn ta nh\u01b0 v\u1eady ch\u1ee9, ta c\u0169ng l\u00e0 hu\u1ea5n luy\u1ec7n s\u01b0 s\u1ee7ng v\u1eadt \u0111\u1ea5y")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] MINE_THREE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(35, 105, "Stephen", "\u0110\u1eebng qu\u1ea5y r\u1ea7y ta \u0111ang hu\u1ea5n luy\u1ec7n s\u1ee7ng v\u1eadt."), VqsvSourceNpcDispatchFlow.ordinary(37, 0, "Kuluoli", "..."), VqsvSourceNpcDispatchFlow.ordinary(39, 107, "Tonys", "Nghe n\u00f3i t\u1eeb th\u1eddi xa x\u01b0a \u0111\u00e3 c\u00f3 r\u1ed3i.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] FIELD_SHOP_SERVICES = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.service(5, 156, "ABell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_ITEM_SHOP), VqsvSourceNpcDispatchFlow.service(6, 156, "Dbell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_MATERIAL_SHOP), VqsvSourceNpcDispatchFlow.service(7, 156, "Lily", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.PET_BANK)};
    private Blocking event;
    private final XhtC3Runtime xhtC3;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean arrivalBarrierLatched;

    NiemThoC1Runtime() {
        this(new XhtC3Runtime());
    }

    NiemThoC1Runtime(XhtC3Runtime xhtC3Runtime) {
        this.xhtC3 = xhtC3Runtime;
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 4 && n2 >= 0 && n2 <= 4 || n == 11 && n2 == 17;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.arrivalBarrierLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NiemThoC1Runtime.reconcilePersistentActors(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-ntc-c1");
            scene.session.story.trace().add("PORTED source NTC-C1 runtime active scene=" + n + " room=" + n2);
        }
        NiemThoC1Runtime.syncChestVisuals(scene);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                NiemThoC1Runtime.reconcilePersistentActors(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 11) {
            return this.tickFieldShop(scene);
        }
        switch (n2) {
            case 0: {
                return this.tickArrival(scene);
            }
            case 1: {
                return this.tickWestRuins(scene);
            }
            case 2: {
                return this.tickMineOne(scene);
            }
            case 3: {
                return this.tickMineTwo(scene);
            }
            case 4: {
                return this.tickMineThree(scene);
            }
            case 5: {
                return this.tickCityFrontier(scene);
            }
        }
        return false;
    }

    private boolean tickArrival(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.mainTaskProgress >= 19 && !NiemThoC1Runtime.complete(scene, 4, 0, 0)) {
            NiemThoC1Runtime.finish(scene, 0, 0, "recover task19 arrival handoff already installed");
        }
        if (scene.session.story.mainTaskProgress == 18 && !NiemThoC1Runtime.complete(scene, 4, 0, 0) && NiemThoC1Runtime.complete(scene, 3, 6, 3)) {
            this.event = new Arrival();
            return false;
        }
        this.arrivalBarrierLatched = !scene.session.story.eventState.sourceEventStateInactive(4, 0, 1) ? this.updateWarningLatch(scene, this.arrivalBarrierLatched, 206, 177, 32, 48, NiemThoC1StoryData.DOCK_WARNING, "arrival-room barrier") : false;
        if (this.event != null) {
            return false;
        }
        if (NiemThoC1Runtime.tryArrivalTransitions(scene)) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, ARRIVAL_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.tickFreeWorldPlayer();
        return NiemThoC1Runtime.tryArrivalTransitions(scene);
    }

    private boolean tickWestRuins(VqsvGameRuntime.Scene scene) {
        if (NiemThoC1Runtime.complete(scene, 9, 2, 1) && !NiemThoC1Runtime.complete(scene, 4, 1, 0) && scene.playerIntersectsSourceRect(112, 160, 32, 16)) {
            scene.stopPlayerForSourceEvent();
            this.event = new WestRuinsHagenReward();
            return false;
        }
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 47, 1, 9);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = VqsvSourceNpcDispatchFlow.firstRequested(scene, WEST_RUINS_NPC);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        if (scene.trySourceTransition(44, 1, 4, 0, 3) || scene.trySourceTransition(45, 3, 4, 5, 22)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return scene.trySourceTransition(44, 1, 4, 0, 3) || scene.trySourceTransition(45, 3, 4, 5, 22);
    }

    private boolean tickMineOne(VqsvGameRuntime.Scene scene) {
        if (scene.actorActivationRequested(10)) {
            if (scene.sourceBranchTaskStatus(3) == 1 && NiemThoC1Runtime.complete(scene, 3, 3, 2) && scene.session.world.sourceWorldFlags.contains(6) && !NiemThoC1Runtime.complete(scene, 4, 2, 0)) {
                NiemThoC1Runtime.consumeNpcActivation(scene, 10);
                this.event = new Task3Completion();
                return false;
            }
            if (NiemThoC1Runtime.complete(scene, 4, 2, 0) && scene.sourceBranchTaskStatus(4) < 0 && !NiemThoC1Runtime.complete(scene, 4, 2, 1)) {
                NiemThoC1Runtime.consumeNpcActivation(scene, 10);
                this.event = new Task4Offer();
                return false;
            }
            if (NiemThoC1Runtime.sentaTask9ChallengeAvailable(scene)) {
                NiemThoC1Runtime.consumeNpcActivation(scene, 10);
                this.event = new Task9Challenge();
                return false;
            }
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 2, 3) && scene.actorActivationRequested(12)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 12);
            this.event = TrainerBattle.op37(2, 3, 12, NiemThoC1StoryData.ATAI, VqsvBattleEventDescriptor.SCENE4_ROOM2_GROUP3_ATAI, 5, 1);
            return false;
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 2, 4) && scene.actorActivationRequested(14)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 14);
            this.event = TrainerBattle.op54(2, 4, 14, NiemThoC1StoryData.KEWPIE, VqsvBattleEventDescriptor.SCENE4_ROOM2_GROUP4_KEWPIE, 6, 1);
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, MINE_ONE_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (scene.trySourceTransition(0, 2, 4, 0, 6) || scene.trySourceTransition(1, 3, 4, 3, 0)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return scene.trySourceTransition(0, 2, 4, 0, 6) || scene.trySourceTransition(1, 3, 4, 3, 0);
    }

    private boolean tickMineTwo(VqsvGameRuntime.Scene scene) {
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 1, 1, 5);
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 2, 1, 6);
        }
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 3, 2, 2);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 3, 0) && scene.actorActivationRequested(22)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 22);
            this.event = TrainerBattle.op54(3, 0, 22, NiemThoC1StoryData.QIUSE, VqsvBattleEventDescriptor.SCENE4_ROOM3_GROUP0_QIUSE, 10, 1);
            return false;
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 3, 1) && scene.actorActivationRequested(24)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 24);
            this.event = TrainerBattle.op54(3, 1, 24, NiemThoC1StoryData.HAGEN, VqsvBattleEventDescriptor.SCENE4_ROOM3_GROUP1_HAGEN, 8, 1);
            return false;
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 3, 2) && scene.actorActivationRequested(26)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 26);
            this.event = TrainerBattle.op54(3, 2, 26, NiemThoC1StoryData.NASHA, VqsvBattleEventDescriptor.SCENE4_ROOM3_GROUP2_NASHA, 5, 2);
            return false;
        }
        Blocking blocking2 = VqsvSourceNpcDispatchFlow.firstRequested(scene, MINE_TWO_NPCS);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        if (scene.trySourceTransition(0, 2, 4, 2, 1) || scene.trySourceTransition(12, 3, 4, 4, 0)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return scene.trySourceTransition(0, 2, 4, 2, 1) || scene.trySourceTransition(12, 3, 4, 4, 0);
    }

    private boolean tickMineThree(VqsvGameRuntime.Scene scene) {
        if (this.xhtC3.tryHandleRoom4Boundary(scene)) {
            return false;
        }
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 16, 2, 5);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 4, 2) && scene.actorActivationRequested(35)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 35);
            this.event = TrainerBattle.op37(4, 2, 35, NiemThoC1StoryData.STEPHEN, VqsvBattleEventDescriptor.SCENE4_ROOM4_GROUP2_STEPHEN, 5, 1);
            return false;
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 4, 3) && scene.actorActivationRequested(37)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 37);
            this.event = TrainerBattle.op54(4, 3, 37, NiemThoC1StoryData.KULUOLI, VqsvBattleEventDescriptor.SCENE4_ROOM4_GROUP3_KULUOLI, 4, 3);
            return false;
        }
        if (!NiemThoC1Runtime.complete(scene, 4, 4, 4) && scene.actorActivationRequested(39)) {
            NiemThoC1Runtime.consumeNpcActivation(scene, 39);
            this.event = TrainerBattle.op54(4, 4, 39, NiemThoC1StoryData.TONYS, VqsvBattleEventDescriptor.SCENE4_ROOM4_GROUP4_TONYS, 9, 1);
            return false;
        }
        Blocking blocking2 = VqsvSourceNpcDispatchFlow.firstRequested(scene, MINE_THREE_NPCS);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        if (scene.trySourceTransition(0, 1, 4, 3, 12) || scene.trySourceTransition(1, 2, 4, 5, 2)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        if (this.xhtC3.tryHandleRoom4Boundary(scene)) {
            return false;
        }
        return scene.trySourceTransition(0, 1, 4, 3, 12) || scene.trySourceTransition(1, 2, 4, 5, 2);
    }

    private boolean tickCityFrontier(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(2, 0, 4, 4, 1) || scene.trySourceTransition(22, 1, 4, 1, 45)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return scene.trySourceTransition(2, 0, 4, 4, 1) || scene.trySourceTransition(22, 1, 4, 1, 45);
    }

    private boolean tickFieldShop(VqsvGameRuntime.Scene scene) {
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, FIELD_SHOP_SERVICES);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (scene.trySourceTransition(0, 2, 4, 0, 5)) {
            return false;
        }
        scene.tickFreeWorldPlayerWithoutEncounters();
        return scene.trySourceTransition(0, 2, 4, 0, 5);
    }

    private boolean updateWarningLatch(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, NiemThoC1StoryData.Line line, String string) {
        boolean bl2 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl2) {
            bl = false;
        }
        if (bl2 && !bl) {
            this.event = new WarningPushback(line, string);
            return true;
        }
        return bl;
    }

    private static boolean tryArrivalTransitions(VqsvGameRuntime.Scene scene) {
        return scene.trySourceTransition(3, 3, 4, 1, 44) || scene.trySourceTransition(5, 0, 11, 17, 0) || scene.trySourceTransition(6, 0, 4, 2, 0);
    }

    private static void consumeNpcActivation(VqsvGameRuntime.Scene scene, int n) {
        scene.consumeActorActivation();
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
    }

    private static void syncChestVisuals(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentRoomIndex;
        if (scene.session.world.currentSceneId != 4) {
            return;
        }
        if (n == 1) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 47);
        }
        if (n == 3) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 1, 2, 3);
        }
        if (n == 4) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 16);
        }
    }

    private static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex == 0 && NiemThoC1Runtime.complete(scene, 4, 0, 0) && scene.actors[8] != null) {
            scene.actors[8].visible = false;
            scene.actors[8].applyMode(0);
        }
        if (scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex == 4 && NiemThoC1Runtime.complete(scene, 4, 4, 0) && scene.actors[31] != null) {
            scene.actors[31].applyMode(2);
        }
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    static boolean sentaTask9ChallengeAvailable(VqsvGameRuntime.Scene scene) {
        return scene.sourceBranchTaskStatus(9) == 1 && NiemThoC1Runtime.complete(scene, 3, 3, 4) && !NiemThoC1Runtime.complete(scene, 4, 2, 2);
    }

    static boolean sentaTask9AcceptedChoice(int n) {
        return n == 0;
    }

    static boolean sentaTask9VictoryResult(int n) {
        return n == 0;
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, String string) {
        scene.session.story.eventState.op14CompleteEvent(4, n, n2);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene=4 room=" + n + " group=" + n2 + " op14 " + string);
    }

    private static void show(VqsvGameRuntime.Scene scene, NiemThoC1StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static final class Arrival
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Arrival() {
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
            if (this.phase == 0 && scene.session.story.mainTaskProgress != 18) {
                scene.session.story.trace().add("PENDING NTC-TASK-I1 arrival rejected expected=18 actual=" + scene.session.story.mainTaskProgress);
                return true;
            }
            scene.stopPlayerForSourceEvent();
            Actor actor = scene.actors[8];
            switch (this.phase) {
                case 0: {
                    actor.visible = true;
                    actor.direction = 0;
                    actor.applyMode(0);
                    NiemThoC1Runtime.show(scene, NiemThoC1StoryData.ARRIVAL[0]);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 1: {
                    scene.op5ActorEffect(0, -1, 13, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 2: {
                    NiemThoC1Runtime.show(scene, NiemThoC1StoryData.ARRIVAL[1]);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(1, 8, 11, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 4: {
                    NiemThoC1Runtime.show(scene, NiemThoC1StoryData.ARRIVAL[2]);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 5: {
                    NiemThoC1Runtime.show(scene, NiemThoC1StoryData.ARRIVAL[3]);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(1, 8, 14, 0, 0);
                    NiemThoC1Runtime.show(scene, NiemThoC1StoryData.ARRIVAL[4]);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 7: {
                    this.wait = new ActorTimedMove(8, 1, 4, 18);
                    return false;
                }
                case 8: {
                    this.wait = new ActorTimedMove(8, 2, 4, 12);
                    return false;
                }
                case 9: {
                    actor.visible = false;
                    actor.applyMode(0);
                    scene.sourceSetMainTaskProgress(19, "scene4 room0 group0 op45");
                    scene.text = TextBox.taskTip("T\u00ecm Jones h\u1ecfi xem c\u00f3 th\u1ec3 c\u00f3 g\u00ec d\u00f9ng \u0111\u01b0\u1ee3c.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 10: {
                    scene.text = TextBox.openBox("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            NiemThoC1Runtime.finish(scene, 0, 0, "task19 arrival handoff");
            return true;
        }
    }

    private static final class WestRuinsHagenReward
    implements Blocking {
        private int phase;
        private Blocking wait;

        private WestRuinsHagenReward() {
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
                this.wait = new Lines(NiemThoC1StoryData.HAGEN_POST_GYM_REWARD);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op31CurrencyReward(0, 1, 2);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            NiemThoC1Runtime.finish(scene, 1, 0, "post-gym Hagen badge reward x2");
            return true;
        }
    }

    private static final class Task3Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task3Completion() {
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
            if (this.phase == 0) {
                this.wait = new Lines(NiemThoC1StoryData.TASK3_COMPLETION);
                return false;
            }
            if (this.phase == 1) {
                scene.session.world.sourceWorldFlags.remove(6);
                this.wait = scene.op17Item(0, 2, 1);
                return false;
            }
            scene.sourceCompleteBranchTask(3);
            NiemThoC1Runtime.finish(scene, 2, 0, "task3 completion consume flag6 reward item2 x1");
            return true;
        }
    }

    private static final class Task4Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task4Offer() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene2) {
            boolean bl;
            if (this.wait != null) {
                if (!this.wait.tick(scene2)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 0) {
                this.wait = new Lines(NiemThoC1StoryData.TASK4_OFFER);
                return false;
            }
            if (this.phase == 1) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 4, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            boolean bl2 = bl = scene2.sourceBranchTaskStatus(4) == 1;
            if (this.phase == 2) {
                this.wait = bl ? new Lines(NiemThoC1StoryData.TASK4_ACCEPT) : new Lines(NiemThoC1StoryData.TASK4_REJECT);
                return false;
            }
            if (!bl) {
                scene2.sourceRefreshBqTaskMarkers();
                return true;
            }
            if (this.phase == 3) {
                scene2.text = TextBox.taskTip("Ki\u1ebfm Gi\u00e1p H\u1ea1n Quy l\u00e0 ti\u1ebfn h\u00f3a m\u1ee9c cao h\u01a1n c\u1ee7a Nham Nham Quy.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 4) {
                scene2.text = TextBox.taskTip("Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 c\u1eadp nh\u1eadt, m\u1eddi ch\u1ecdn n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            NiemThoC1Runtime.finish(scene2, 2, 1, "accepted task4");
            return true;
        }
    }

    private static final class Task9Challenge
    implements Blocking {
        private int phase;
        private int choice = -1;
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        private boolean up;
        private boolean down;

        private Task9Challenge() {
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
            if (this.phase == 0 && scene.session.pets.roster.size() >= 6 && new PetBankExpansionService().full(scene.session.pets.bank.size(), scene.session.progression.petBankExpansionPurchases)) {
                scene.text = TextBox.openBox("S\u1ee7ng v\u1eadt \u0111\u00e3 \u0111\u1ea7y, l\u01b0u \u00fd khu trang b\u1ecb s\u1ee7ng v\u1eadt c\u1ee7a b\u1ea1n.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                this.phase = 90;
                return false;
            }
            if (this.phase == 0) {
                this.wait = new Lines(NiemThoC1StoryData.TASK9_CHALLENGE);
                return false;
            }
            if (this.phase == 1) {
                scene.choice = ChoiceBox.optionUi(0, new String[]{"C\u00f3", "Kh\u00f4ng"});
                this.phase = 2;
                return false;
            }
            if (this.phase == 2) {
                if (scene.keyUp && !this.up) {
                    scene.choice.move(-1);
                }
                if (scene.keyDown && !this.down) {
                    scene.choice.move(1);
                }
                this.up = scene.keyUp;
                this.down = scene.keyDown;
                if (scene.keyBack) {
                    this.choice = 1;
                } else if (scene.key0) {
                    this.choice = scene.choice.selectedIndex();
                } else {
                    return false;
                }
                scene.choice = null;
                scene.consumeConfirm();
                this.phase = NiemThoC1Runtime.sentaTask9AcceptedChoice(this.choice) ? 3 : 20;
                return false;
            }
            if (this.phase == 3) {
                if (this.battle == null) {
                    BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE4_ROOM2_GROUP2_SENTA.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c1-task9");
                    this.battle = NiemThoC1Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c1-task9");
                this.phase = 4;
                return false;
            }
            if (this.phase == 4) {
                VqsvBattleEventDescriptor.SCENE4_ROOM2_GROUP2_SENTA.consumeOp47(scene);
                if (!NiemThoC1Runtime.sentaTask9VictoryResult(scene.battleResultIndex)) {
                    return true;
                }
                this.phase = 5;
                return false;
            }
            if (this.phase == 5) {
                this.wait = new Lines(NiemThoC1StoryData.TASK9_WIN, NiemThoC1StoryData.TASK9_REWARD);
                return false;
            }
            if (this.phase == 6) {
                VqsvSourceOps.op36PetReward(scene, "scene4 room2 group2", 74, 4, 5, 0, 40, 45);
                scene.text = TextBox.openBox("Ch\u00fac m\u1eebng b\u1ea1n! \u0110\u00e3 c\u00f3 \u0111\u01b0\u1ee3c s\u1ee7ng v\u1eadt si\u00eau hi\u1ebfm!");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 7) {
                scene.sourceCompleteBranchTask(9);
                NiemThoC1Runtime.finish(scene, 2, 2, "task9 victory pet reward species74");
                return true;
            }
            if (this.phase == 20) {
                NiemThoC1Runtime.show(scene, NiemThoC1StoryData.TASK9_DECLINE);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            return true;
        }
    }

    private static final class TrainerBattle
    implements Blocking {
        private final int room;
        private final int group;
        private final int actorId;
        private final NiemThoC1StoryData.Line challenge;
        private final VqsvBattleEventDescriptor descriptor;
        private final int rewardItem;
        private final int rewardQuantity;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private TrainerBattle(int n, int n2, int n3, NiemThoC1StoryData.Line line, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n4, int n5) {
            this.room = n;
            this.group = n2;
            this.actorId = n3;
            this.challenge = line;
            this.descriptor = vqsvBattleEventDescriptor;
            this.rewardItem = n4;
            this.rewardQuantity = n5;
        }

        private static TrainerBattle op37(int n, int n2, int n3, NiemThoC1StoryData.Line line, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n4, int n5) {
            return new TrainerBattle(n, n2, n3, line, vqsvBattleEventDescriptor, n4, n5);
        }

        private static TrainerBattle op54(int n, int n2, int n3, NiemThoC1StoryData.Line line, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n4, int n5) {
            return new TrainerBattle(n, n2, n3, line, vqsvBattleEventDescriptor, n4, n5);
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
            scene.session.world.worldEventActor = this.actorId;
            if (this.phase == 0) {
                NiemThoC1Runtime.show(scene, this.challenge);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c1-trainer-room" + this.room + "-group" + this.group);
                    this.battle = NiemThoC1Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c1-trainer-room" + this.room + "-group" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (scene.battleResultIndex != 0) {
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, this.rewardItem, this.rewardQuantity);
                return false;
            }
            NiemThoC1Runtime.finish(scene, this.room, this.group, "trainer victory reward=[0," + this.rewardItem + "," + this.rewardQuantity + "]");
            return true;
        }
    }

    private static final class WarningPushback
    implements Blocking {
        private final NiemThoC1StoryData.Line line;
        private final String reason;
        private int phase;
        private Blocking wait;

        private WarningPushback(NiemThoC1StoryData.Line line, String string) {
            this.line = line;
            this.reason = string;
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
                NiemThoC1Runtime.show(scene, this.line);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(3, 4, 8);
                return false;
            }
            scene.session.story.trace().add("PORTED source NTC-C1 warning pushback " + this.reason);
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

    private static final class Lines
    implements Blocking {
        private final NiemThoC1StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        private Lines(NiemThoC1StoryData.Line ... lineArray) {
            this.lines = lineArray;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
            }
            if (this.index >= this.lines.length) {
                return true;
            }
            NiemThoC1Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

