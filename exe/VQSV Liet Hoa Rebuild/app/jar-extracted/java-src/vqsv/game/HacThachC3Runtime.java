/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.HacThachC3StoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class HacThachC3Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry[] DUNGEON_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC3Runtime.npc(25, 0, "George", "..."), HacThachC3Runtime.npc(26, 46, "Binh l\u00ednh H\u1eafc Long", "\u0110\u1ecba lao H\u1eafc Th\u1ea1ch l\u00e0 n\u01a1i v\u00e0o th\u00ec d\u1ec5 ra th\u00ec c\u1ef1c k\u1ef3 kh\u00f3!")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] CITY_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC3Runtime.npc(13, 155, "Jani Las", "Kh\u00f4ng bi\u1ebft ra sao ..."), HacThachC3Runtime.npc(16, 6, "PeiJiya", "C\u00e0ng thu th\u1eadp nhi\u1ec1u s\u1ee7ng v\u1eadt c\u00e0ng t\u1ed1t."), VqsvSourceNpcDispatchFlow.directService(17, VqsvSourceNpcDispatchFlow.Continuation.CONVENIENCE_SHOP), HacThachC3Runtime.npc(18, 48, "Binh l\u00ednh H\u1eafc Long", "Silia \u0111\u1ea1i nh\u00e2n \u0111\u00e3 th\u1ed1ng tr\u1ecb h\u01a1n hai m\u01b0\u01a1i n\u0103m, \u0111\u1ebfn gi\u1edd v\u1eabn gi\u1eef \u0111\u01b0\u1ee3c v\u1ebb uy nghi c\u1ee7a m\u00ecnh, l\u00e0 m\u1ed9t trong nh\u1eefng t\u01b0\u1edbng \u0111i\u1ec3n trai v\u00e0 m\u1ea1nh nh\u1ea5t."), HacThachC3Runtime.npc(19, 49, "Binh l\u00ednh H\u1eafc Long", "Chi\u1ebfn \u0111\u1ed9i s\u1ee7ng v\u1eadt Ho\u00e0ng Gia th\u00ec c\u00f3 g\u00ec h\u01a1n ch\u1ee9, ch\u1ea3 c\u00f3 g\u00ec xu\u1ea5t s\u1eafc c\u1ea3! Xem H\u1eafc Th\u1ea1ch Th\u00e0nh ch\u00fang ta, hai \u0111\u1ea1o qu\u00e1n! Ta d\u00e1m n\u00f3i, l\u1ef1c l\u01b0\u1ee3ng c\u1ee7a ch\u00fang ta m\u1ea1nh h\u01a1n, ph\u1ea1m vi r\u1ed9ng h\u01a1n!")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] SHOP_SERVICES = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.service(4, 156, "Dbell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_MATERIAL_SHOP), VqsvSourceNpcDispatchFlow.service(5, 156, "ABell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_ITEM_SHOP), VqsvSourceNpcDispatchFlow.service(6, 156, "Lily", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.PET_BANK)};
    private static final VqsvSourceNpcDispatchFlow.Entry[] GYM_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC3Runtime.npc(21, 124, "H\u1eafc Th\u1ea1ch Qu\u00e1n Ch\u1ee7", "H\u1eafc Long Qu\u00e2n gi\u1edd kh\u00f4ng c\u00f3 thi nh\u00e2n ... ngo\u1ea1i tr\u1eeb ta."), HacThachC3Runtime.npc(22, 122, "Sadie", "Ta c\u0169ng kh\u00f4ng mu\u1ed1n b\u1ecb mang ti\u1ebfng l\u00e0 c\u1eady l\u1edbn \u0103n hi\u1ebfp nh\u1ecf"), HacThachC3Runtime.npc(23, 116, "Ed", "Ti\u1ec3u t\u1eed, c\u1ed1 g\u1eafng l\u00ean!"), HacThachC3Runtime.npc(24, 80, "Walter", "\u00d4 a a a")};
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean gym0Latched;
    private boolean gym1Latched;
    private boolean gym2Latched;
    private boolean gym3Latched;

    HacThachC3Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 5 && (n2 == 4 || n2 == 5) || n == 11 && (n2 == 26 || n2 == 27) || n == 9 && n2 == 5;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.event = null;
            this.gym0Latched = false;
            this.gym1Latched = false;
            this.gym2Latched = false;
            this.gym3Latched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            HacThachC3Runtime.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-htc-c3");
            scene.session.story.trace().add("PORTED source HTC-C3 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                HacThachC3Runtime.reconcileRoomEntry(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 5) {
            return n2 == 4 ? this.tickDungeonEntrance(scene) : this.tickSecondCity(scene);
        }
        if (n == 11) {
            return n2 == 26 ? this.tickShopTwo(scene) : this.tickResident(scene);
        }
        return this.tickLowerGym(scene);
    }

    private boolean tickDungeonEntrance(VqsvGameRuntime.Scene scene) {
        if (HacThachC3Runtime.tryDungeonTransitions(scene)) {
            return false;
        }
        if (!HacThachC3Runtime.complete(scene, 5, 4, 0) && scene.actorActivationRequested(25)) {
            this.start(scene, 25, new DungeonGuardBattle());
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, DUNGEON_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return HacThachC3Runtime.tryDungeonTransitions(scene);
    }

    private boolean tickSecondCity(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (HacThachC3Runtime.tryCityTransitions(scene)) {
            return false;
        }
        if (scene.actorActivationRequested(13)) {
            if (!HacThachC3Runtime.complete(scene, 5, 5, 0) && scene.sourceBranchTaskStatus(20) == 1 && HacThachC3Runtime.complete(scene, 11, 22, 1) && scene.session.world.sourceWorldFlags.contains(1)) {
                this.start(scene, 13, new Task20Completion());
                return false;
            }
            if (HacThachC3Runtime.complete(scene, 5, 5, 0) && !HacThachC3Runtime.complete(scene, 5, 5, 1) && scene.sourceBranchTaskStatus(21) < 0) {
                this.start(scene, 13, new Task21Offer());
                return false;
            }
            if (!HacThachC3Runtime.complete(scene, 5, 5, 2) && scene.sourceBranchTaskStatus(21) == 1 && HacThachC3Runtime.complete(scene, 5, 6, 0) && scene.session.world.sourceWorldFlags.contains(3)) {
                this.start(scene, 13, new Task21Completion());
                return false;
            }
        }
        if ((blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 5, 1, 7)) != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = VqsvSourceNpcDispatchFlow.firstRequested(scene, CITY_NPCS);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC3Runtime.tryCityTransitions(scene);
    }

    private boolean tickShopTwo(VqsvGameRuntime.Scene scene) {
        if (HacThachC3Runtime.tryTransition(scene, 0, 2, 5, 5, 11)) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, SHOP_SERVICES);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC3Runtime.tryTransition(scene, 0, 2, 5, 5, 11);
    }

    private boolean tickResident(VqsvGameRuntime.Scene scene) {
        if (HacThachC3Runtime.tryTransition(scene, 0, 2, 5, 5, 10)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC3Runtime.tryTransition(scene, 0, 2, 5, 5, 10);
    }

    private boolean tickLowerGym(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (HacThachC3Runtime.tryTransition(scene, 20, 2, 5, 5, 9)) {
            return false;
        }
        this.gym0Latched = this.updateGymRect(scene, this.gym0Latched, 48, 225, 32, 16, 0, 23, HacThachC3StoryData.ED, VqsvBattleEventDescriptor.SCENE9_ROOM5_GROUP0_ED, false);
        if (this.event != null) {
            return false;
        }
        this.gym1Latched = this.updateGymRect(scene, this.gym1Latched, 16, 112, 32, 16, 1, 22, HacThachC3StoryData.SADIE, VqsvBattleEventDescriptor.SCENE9_ROOM5_GROUP1_SADIE, false);
        if (this.event != null) {
            return false;
        }
        this.gym2Latched = this.updateGymRect(scene, this.gym2Latched, 192, 224, 32, 16, 2, 24, HacThachC3StoryData.WALTER, VqsvBattleEventDescriptor.SCENE9_ROOM5_GROUP2_WALTER, false);
        if (this.event != null) {
            return false;
        }
        if (HacThachC3Runtime.complete(scene, 9, 5, 0) && HacThachC3Runtime.complete(scene, 9, 5, 1) && HacThachC3Runtime.complete(scene, 9, 5, 2) && scene.session.story.mainTaskProgress == 27) {
            this.gym3Latched = this.updateGymRect(scene, this.gym3Latched, 96, 208, 64, 16, 3, 21, HacThachC3StoryData.LEADER, VqsvBattleEventDescriptor.SCENE9_ROOM5_GROUP3_LEADER, true);
            if (this.event != null) {
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, GYM_NPCS)) != null) {
            this.event = blocking;
            return false;
        }
        scene.tickFreeWorldPlayerWithoutEncounters();
        scene.clearWorldActorPointerActivation();
        return HacThachC3Runtime.tryTransition(scene, 20, 2, 5, 5, 9);
    }

    private boolean updateGymRect(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, int n5, int n6, HacThachC3StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl2) {
        boolean bl3 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl3) {
            bl = false;
        }
        if (!bl && bl3 && !HacThachC3Runtime.complete(scene, 9, 5, n5)) {
            scene.stopPlayerForSourceEvent();
            this.event = new GymBattle(n5, n6, lineArray, vqsvBattleEventDescriptor, bl2);
            return true;
        }
        return bl;
    }

    static boolean completedTrainerIsPassable(VqsvGameRuntime.Scene scene, int n) {
        if (scene.session.world.currentSceneId == 5 && scene.session.world.currentRoomIndex == 4) {
            return n == 25 && HacThachC3Runtime.complete(scene, 5, 4, 0);
        }
        if (scene.session.world.currentSceneId != 9 || scene.session.world.currentRoomIndex != 5) {
            return false;
        }
        if (n == 23) {
            return HacThachC3Runtime.complete(scene, 9, 5, 0);
        }
        if (n == 22) {
            return HacThachC3Runtime.complete(scene, 9, 5, 1);
        }
        if (n == 24) {
            return HacThachC3Runtime.complete(scene, 9, 5, 2);
        }
        return n == 21 && HacThachC3Runtime.complete(scene, 9, 5, 3);
    }

    private static boolean tryDungeonTransitions(VqsvGameRuntime.Scene scene) {
        return HacThachC3Runtime.tryTransition(scene, 21, 0, 5, 6, 0) || HacThachC3Runtime.tryTransition(scene, 22, 1, 5, 0, 2) || HacThachC3Runtime.tryTransition(scene, 23, 3, 5, 5, 0);
    }

    private static boolean tryCityTransitions(VqsvGameRuntime.Scene scene) {
        return HacThachC3Runtime.tryTransition(scene, 0, 1, 5, 4, 23) || HacThachC3Runtime.tryTransition(scene, 9, 0, 9, 5, 20) || HacThachC3Runtime.tryTransition(scene, 10, 0, 11, 27, 0) || HacThachC3Runtime.tryTransition(scene, 11, 0, 11, 26, 0) || HacThachC3Runtime.tryTransition(scene, 12, 0, 5, 6, 1);
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 5 && scene.session.world.currentRoomIndex == 5) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 5);
        }
    }

    private void start(VqsvGameRuntime.Scene scene, int n, Blocking blocking) {
        scene.consumeActorActivation();
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        this.event = blocking;
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.session.story.trace().add("PORTED source scene" + n + " room" + n2 + " group" + n3 + " op14 " + string);
    }

    private static VqsvSourceNpcDispatchFlow.Entry npc(int n, int n2, String string, String string2) {
        return VqsvSourceNpcDispatchFlow.ordinary(n, n2, string, string2);
    }

    private static void show(VqsvGameRuntime.Scene scene, HacThachC3StoryData.Line line) {
        scene.text = line.tip ? TextBox.openBox(line.text) : TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static boolean victoryBranch(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
        return scene.battleResultIndex >= 0 && scene.battleResultIndex < vqsvBattleEventDescriptor.op47BranchTargets.length && vqsvBattleEventDescriptor.op47BranchTargets[scene.battleResultIndex] == vqsvBattleEventDescriptor.op47BranchTargets[0];
    }

    private static final class DungeonGuardBattle
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private DungeonGuardBattle() {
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
                this.wait = new Lines(HacThachC3StoryData.GEORGE_CHALLENGE);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE5_ROOM4_GROUP0_GEORGE.request(scene, 0);
                    this.battle = HacThachC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE5_ROOM4_GROUP0_GEORGE;
                vqsvBattleEventDescriptor.consumeOp47(scene);
                if (!HacThachC3Runtime.victoryBranch(scene, vqsvBattleEventDescriptor)) {
                    VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 22, 16);
                    scene.session.story.trace().add("PORTED source HTC-C3 dungeon guard defeat returnActor=22 group remains incomplete");
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, 5, 1);
                return false;
            }
            HacThachC3Runtime.finish(scene, 5, 4, 0, "George victory reward tool5x1");
            return true;
        }
    }

    private static final class Task20Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task20Completion() {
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
                this.wait = new Lines(HacThachC3StoryData.TASK20_COMPLETION, 0, 1);
                return false;
            }
            if (this.phase == 1) {
                scene.session.world.sourceWorldFlags.remove(1);
                scene.text = TextBox.openBox("M\u1ea5t: Th\u01b0 g\u1eedi Jani Las");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(HacThachC3StoryData.TASK20_COMPLETION, 1, 3);
                return false;
            }
            if (this.phase == 3) {
                scene.op5ActorEffect(0, 0, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 4) {
                this.wait = new Lines(HacThachC3StoryData.TASK20_COMPLETION, 3, 5);
                return false;
            }
            if (this.phase == 5) {
                this.wait = scene.op17Item(0, 2, 2);
                return false;
            }
            scene.sourceCompleteBranchTask(20);
            HacThachC3Runtime.finish(scene, 5, 5, 0, "task20 consume flag1 reward item2x2");
            return true;
        }
    }

    private static final class Task21Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task21Offer() {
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
            scene2.stopPlayerForSourceEvent();
            if (this.phase == 0) {
                this.wait = new Lines(HacThachC3StoryData.TASK21_OFFER);
                return false;
            }
            if (this.phase == 1) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 21, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            boolean bl2 = bl = scene2.sourceBranchTaskStatus(21) == 1;
            if (this.phase == 2) {
                Blocking blocking = this.wait = bl ? new Lines(HacThachC3StoryData.TASK21_ACCEPT) : new Lines(HacThachC3StoryData.TASK21_REJECT);
                if (!bl) {
                    this.phase = 90;
                }
                return false;
            }
            if (!bl || this.phase >= 90) {
                return true;
            }
            HacThachC3Runtime.finish(scene2, 5, 5, 1, "accepted branch task21 rescue Edern");
            return true;
        }
    }

    private static final class Task21Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task21Completion() {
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
                this.wait = new Lines(HacThachC3StoryData.TASK21_COMPLETION, 0, 1);
                return false;
            }
            if (this.phase == 1) {
                scene.session.world.sourceWorldFlags.remove(3);
                scene.text = TextBox.openBox("M\u1ea5t: Gi\u1ea5y dai th\u01b0\u1ee3ng");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(HacThachC3StoryData.TASK21_COMPLETION, 1, 2);
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op19SpecialReward(2, 1);
                return false;
            }
            scene.sourceCompleteBranchTask(21);
            HacThachC3Runtime.finish(scene, 5, 5, 2, "task21 consume flag3 reward special2x1");
            return true;
        }
    }

    private static final class GymBattle
    implements Blocking {
        private final int group;
        private final int actorId;
        private final HacThachC3StoryData.Line[] lines;
        private final VqsvBattleEventDescriptor descriptor;
        private final boolean leader;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GymBattle(int n, int n2, HacThachC3StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl) {
            this.group = n;
            this.actorId = n2;
            this.lines = lineArray;
            this.descriptor = vqsvBattleEventDescriptor;
            this.leader = bl;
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
                this.wait = new Lines(this.lines, 0, 1);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "htc-c3-lower-gym-group" + this.group);
                    this.battle = HacThachC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "htc-c3-lower-gym-group" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (!HacThachC3Runtime.victoryBranch(scene, this.descriptor)) {
                    VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 20, 16);
                    scene.session.story.trace().add("PORTED source HTC-C3 lower gym defeat group=" + this.group + " returnActor=20 group remains incomplete");
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(this.lines, 1, this.lines.length);
                return false;
            }
            if (!this.leader) {
                HacThachC3Runtime.finish(scene, 9, 5, this.group, "trainer victory actor=" + this.actorId);
                return true;
            }
            if (this.phase == 4) {
                boolean bl = scene.session.progression.badges.grant(2);
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceBadgeAward(scene, 2, "\u0110\u1ea1i \u0110\u1ecba Ch\u01b0\u01a1ng: C\u00f3 th\u1ec3 ph\u00e1 h\u1ee7y nh\u1eefng t\u1ea3ng \u0111\u00e1 c\u1ea3n tr\u1edf tr\u00ean \u0111\u01b0\u1eddng (Nh\u1ea5n n\u00fat 5 khi \u0111\u1ebfn tr\u01b0\u1edbc t\u1ea3ng \u0111\u00e1).");
                scene.session.story.trace().add("PORTED source scene9 room5 group3 op53 [2,0] badgeGranted=" + bl);
                this.wait = new WaitForPanelClosed();
                return false;
            }
            if (this.phase == 5) {
                if (scene.session.story.mainTaskProgress != 27) {
                    throw new IllegalStateException("HTC-C3 task28 expected task27 actual=" + scene.session.story.mainTaskProgress);
                }
                scene.sourceSetMainTaskProgress(28, "scene9 room5 group3 op45");
                scene.text = TextBox.taskTip("\u0110\u1ebfn [\u0110\u1ecba lao H\u1eafc Th\u1ea1ch] l\u1ea5y H\u1eafc Tinh Th\u1ea1ch.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            HacThachC3Runtime.finish(scene, 9, 5, 3, "leader victory badge2 task27->28");
            return true;
        }
    }

    private static final class WaitForPanelClosed
    implements Blocking {
        private WaitForPanelClosed() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
        }
    }

    private static final class Lines
    implements Blocking {
        private final HacThachC3StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(HacThachC3StoryData.Line ... lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(HacThachC3StoryData.Line[] lineArray, int n, int n2) {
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
            HacThachC3Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

