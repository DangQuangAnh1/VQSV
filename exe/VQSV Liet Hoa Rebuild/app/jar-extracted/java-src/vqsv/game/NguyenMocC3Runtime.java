/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocC2StoryData;
import vqsv.game.NguyenMocC3StoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocC3Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 11;
    private static final int SHOP_ROOM = 12;
    private static final int PRISON_ROOM = 0;
    private static final int MANOR_ROOM = 13;
    private static final int PREPARATION_GROUP = 0;
    private static final int PRISON_RESCUE_GROUP = 0;
    private static final int PRISON_BRIDGE_GROUP = 1;
    private static final int PRISON_SAVE_GROUP = 2;
    private static final int MANOR_RESCUE_GROUP = 2;
    private static final int WESTA = 13;
    private static final int GYM_SCENE = 9;
    private static final int GYM_ROOM = 1;
    private static final int GYM_LEADER_GROUP = 2;
    private static final int GYM_OLDEN_GROUP = 3;
    private static final int GYM_MCCANQI_GROUP = 4;
    private static final int GYM_CHINIYA_GROUP = 5;
    private static final int GYM_RULES_GROUP = 6;
    private static final VqsvSourceNpcDispatchFlow.Entry[] SHOP_SERVICES = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.service(1, 157, "Dbell", "Hoan ngh\u00eanh gh\u00e9 qua", VqsvSourceNpcDispatchFlow.Continuation.WORLD_MATERIAL_SHOP), VqsvSourceNpcDispatchFlow.service(2, 157, "ABell", "Hoan ngh\u00eanh gh\u00e9 qua", VqsvSourceNpcDispatchFlow.Continuation.WORLD_ITEM_SHOP), VqsvSourceNpcDispatchFlow.service(3, 157, "Lily", "Hoan ngh\u00eanh gh\u00e9 qua", VqsvSourceNpcDispatchFlow.Continuation.PET_BANK)};
    private static final VqsvSourceNpcDispatchFlow.Entry[] PRISON_FALLBACKS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(2, 0, "Qu\u00e1n tr\u01b0\u1edfng \u0110\u1ea1o Qu\u00e1n", "..."), VqsvSourceNpcDispatchFlow.ordinary(7, 0, "Mebene", "..."), VqsvSourceNpcDispatchFlow.ordinary(8, 0, "Abra", "..."), VqsvSourceNpcDispatchFlow.ordinary(9, 0, "Dodo", "..."), VqsvSourceNpcDispatchFlow.ordinary(10, 0, "Westa", "..."), VqsvSourceNpcDispatchFlow.ordinary(11, 0, "Fruita", "..."), VqsvSourceNpcDispatchFlow.ordinary(12, 0, "Rose", "..."), VqsvSourceNpcDispatchFlow.ordinary(13, 0, "Yafei", "...")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] MANOR_FALLBACKS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(8, 132, "Tr\u01b0\u1edfng th\u00f4n", "Nh\u1edb r\u00f5 sau 3h bu\u1ed5i chi\u1ec1u h\u00e3y quay l\u1ea1i!"), VqsvSourceNpcDispatchFlow.ordinary(9, 0, "Yafei", "...")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] GYM_FALLBACKS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(17, 118, "Nguy\u00ean M\u1ed9c Qu\u00e1n Ch\u1ee7", "Neil, t\u01b0\u01a1ng lai ng\u01b0\u01a1i s\u1ebd c\u00f2n nhi\u1ec1u g\u00e1nh n\u1eb7ng gian nan n\u1eefa."), VqsvSourceNpcDispatchFlow.ordinary(19, 0, "ChiNiya", "..."), VqsvSourceNpcDispatchFlow.ordinary(20, 116, "McCanQi", "Ti\u1ec3u t\u1eed, c\u1ed1 g\u1eafng l\u00ean!"), VqsvSourceNpcDispatchFlow.ordinary(23, 115, "Olden", "Ti\u1ebfp t\u1ee5c c\u1ed1 g\u1eafng."), VqsvSourceNpcDispatchFlow.ordinary(24, 114, "Kela", "Ca ca, huynh th\u1ef1c r\u1ea5t gi\u1ecfi!")};
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean preparationLatched;
    private boolean prisonSaveLatched;
    private boolean manorRescueLatched;
    private boolean manorBarrierLatched;
    private boolean gymRulesLatched;
    private boolean gymOldenLatched;
    private boolean gymMcCanQiLatched;
    private boolean gymChiNiyaLatched;
    private boolean gymLeaderLatched;
    private boolean gymTableauProjected;

    NguyenMocC3Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 9 && n2 == 1) {
            return NguyenMocC3Runtime.complete(scene, 3, 3, 11);
        }
        if (n != 11) {
            return false;
        }
        return n2 == 12 || (n2 == 0 || n2 == 13) && NguyenMocC3Runtime.complete(scene, 11, 12, 0);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.preparationLatched = false;
            this.prisonSaveLatched = false;
            this.manorRescueLatched = false;
            this.manorBarrierLatched = false;
            this.gymRulesLatched = false;
            this.gymOldenLatched = false;
            this.gymMcCanQiLatched = false;
            this.gymChiNiyaLatched = false;
            this.gymLeaderLatched = false;
            this.gymTableauProjected = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocC3Runtime.reconcilePersistentActors(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-c3-g2");
            scene.session.story.trace().add("PORTED source NMC-C3 staged runtime active scene=" + n + " room=" + n2 + " G1=preparation/service G2=rescue G3=gym/farewell");
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        if (n2 == 12) {
            return this.tickShop(scene);
        }
        if (n2 == 0) {
            return this.tickPrison(scene);
        }
        if (n2 == 13) {
            return this.tickManor(scene);
        }
        if (n == 9 && n2 == 1) {
            return this.tickGym(scene);
        }
        return false;
    }

    private boolean tickGym(VqsvGameRuntime.Scene scene) {
        if (!this.gymTableauProjected) {
            this.gymTableauProjected = true;
            NguyenMocC3Runtime.projectGymTableau(scene);
        }
        this.gymRulesLatched = this.updateGymLatch(scene, this.gymRulesLatched, 80, 288, 80, 16, 6, new GymRules());
        if (this.event != null) {
            return false;
        }
        this.gymOldenLatched = this.updateGymLatch(scene, this.gymOldenLatched, 16, 160, 64, 16, 3, GymBattle.trainer(3, 23, NguyenMocC3StoryData.GYM_OLDEN, VqsvBattleEventDescriptor.SCENE9_ROOM1_GROUP3_OLDEN));
        if (this.event != null) {
            return false;
        }
        this.gymMcCanQiLatched = this.updateGymLatch(scene, this.gymMcCanQiLatched, 100, 180, 96, 16, 4, GymBattle.trainer(4, 20, NguyenMocC3StoryData.GYM_MCCANQI, VqsvBattleEventDescriptor.SCENE9_ROOM1_GROUP4_MCCANQI));
        if (this.event != null) {
            return false;
        }
        this.gymChiNiyaLatched = this.updateGymLatch(scene, this.gymChiNiyaLatched, 175, 160, 64, 16, 5, GymBattle.trainer(5, 19, NguyenMocC3StoryData.GYM_CHINIYA, VqsvBattleEventDescriptor.SCENE9_ROOM1_GROUP5_CHINIYA));
        if (this.event != null) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(160, 0, 16, 64);
        if (!bl) {
            this.gymLeaderLatched = false;
        }
        if (NguyenMocC3Runtime.complete(scene, 9, 1, 6) && !NguyenMocC3Runtime.complete(scene, 9, 1, 2) && bl && !this.gymLeaderLatched) {
            this.gymLeaderLatched = true;
            this.event = GymBattle.leader();
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, GYM_FALLBACKS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (scene.trySourceTransition(21, 2, 3, 3, 11)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        scene.trySourceTransition(21, 2, 3, 3, 11);
        return false;
    }

    private boolean updateGymLatch(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, int n5, Blocking blocking) {
        boolean bl2 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl2) {
            bl = false;
        }
        if (!NguyenMocC3Runtime.complete(scene, 9, 1, n5) && bl2 && !bl) {
            this.event = blocking;
            return true;
        }
        return bl;
    }

    private boolean tickShop(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(64, 273, 48, 32);
        if (!bl) {
            this.preparationLatched = false;
        }
        if (!NguyenMocC3Runtime.complete(scene, 11, 12, 0) && NguyenMocC3Runtime.complete(scene, 11, 13, 0) && bl && !this.preparationLatched) {
            this.preparationLatched = true;
            this.event = new Preparation();
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, SHOP_SERVICES);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (scene.trySourceTransition(0, 2, 3, 3, 14)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        scene.trySourceTransition(0, 2, 3, 3, 14);
        return false;
    }

    private boolean tickPrison(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (!NguyenMocC3Runtime.complete(scene, 11, 0, 1) && NguyenMocC3Runtime.complete(scene, 1, 2, 4)) {
            NguyenMocC3Runtime.finish(scene, 11, 0, 1, "silent op15 [1,2,4] bridge");
            return false;
        }
        if (NguyenMocC3Runtime.complete(scene, 11, 13, 2) && !NguyenMocC3Runtime.complete(scene, 11, 0, 0)) {
            this.event = new PrisonRescue();
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(96, 272, 48, 16);
        if (!bl) {
            this.prisonSaveLatched = false;
        }
        if (!NguyenMocC3Runtime.complete(scene, 11, 0, 2) && NguyenMocC3Runtime.complete(scene, 11, 12, 0) && bl && !this.prisonSaveLatched) {
            this.prisonSaveLatched = true;
            this.event = new PrisonSavePrompt();
            return false;
        }
        if (NguyenMocC3Runtime.complete(scene, 11, 0, 0) && (blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, PRISON_FALLBACKS)) != null) {
            this.event = blocking;
            return false;
        }
        if (scene.trySourceTransition(0, 2, 11, 13, 7)) {
            return false;
        }
        if (scene.trySourceTransition(1, 0, 11, 1, 1)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (scene.trySourceTransition(0, 2, 11, 13, 7)) {
            return false;
        }
        scene.trySourceTransition(1, 0, 11, 1, 1);
        return false;
    }

    private boolean tickManor(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(96, 80, 48, 32);
        if (!bl) {
            this.manorRescueLatched = false;
        }
        if (!NguyenMocC3Runtime.complete(scene, 11, 13, 2) && NguyenMocC3Runtime.complete(scene, 11, 12, 0) && bl && !this.manorRescueLatched) {
            this.manorRescueLatched = true;
            this.event = new ManorConfrontation();
            return false;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(65, 288, 48, 16);
        if (!bl2) {
            this.manorBarrierLatched = false;
        }
        if (bl2 && !this.manorBarrierLatched) {
            this.manorBarrierLatched = true;
            this.event = new ManorDoorPushback();
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, MANOR_FALLBACKS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (scene.trySourceTransition(7, 0, 11, 0, 0)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        scene.trySourceTransition(7, 0, 11, 0, 0);
        return false;
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 9 && scene.session.world.currentRoomIndex == 1) {
            for (int i = 0; i <= 9; ++i) {
                scene.session.world.openedChests.remove("tree:9:1:" + i);
            }
            NguyenMocC3Runtime.setActorPersistent(scene, 16, false, 0, Integer.MIN_VALUE, Integer.MIN_VALUE);
            if (NguyenMocC3Runtime.complete(scene, 9, 1, 6)) {
                NguyenMocC3Runtime.projectGymTableau(scene);
            } else {
                NguyenMocC3Runtime.hideActors(scene, 17, 19, 20, 23);
            }
            return;
        }
        if (scene.session.world.currentSceneId != 11) {
            return;
        }
        int n = scene.session.world.currentRoomIndex;
        if (n == 12) {
            if (13 < scene.actors.length && scene.actors[13] != null && NguyenMocC3Runtime.complete(scene, 11, 12, 0)) {
                scene.actors[13].visible = false;
                scene.actors[13].applyMode(0);
            }
            return;
        }
        if (n == 13 && NguyenMocC3Runtime.complete(scene, 11, 13, 2)) {
            NguyenMocC3Runtime.setActorPersistent(scene, 9, true, 2, 119, 188);
            for (int n2 : new int[]{10, 11, 12, 13}) {
                NguyenMocC3Runtime.setActorPersistent(scene, n2, false, 0, Integer.MIN_VALUE, Integer.MIN_VALUE);
            }
            return;
        }
        if (n == 0 && NguyenMocC3Runtime.complete(scene, 11, 0, 0)) {
            for (int n3 : new int[]{2, 7, 8, 9, 10, 11, 12}) {
                NguyenMocC3Runtime.setActorPersistent(scene, n3, true, 0, Integer.MIN_VALUE, Integer.MIN_VALUE);
            }
            NguyenMocC3Runtime.setActorPersistent(scene, 13, true, 2, 121, 193);
            NguyenMocC3Runtime.setActorPersistent(scene, 14, false, 0, Integer.MIN_VALUE, Integer.MIN_VALUE);
        }
    }

    private static void projectGymTableau(VqsvGameRuntime.Scene scene) {
        NguyenMocC3Runtime.setActorPersistent(scene, 16, false, 0, Integer.MIN_VALUE, Integer.MIN_VALUE);
        NguyenMocC3Runtime.showActors(scene, new int[]{17, 19, 20, 23}, new int[]{1, 0, 2, 0});
        scene.session.story.trace().add("PORTED source scene9 room1 group6 op56 actors=[17,19,20,23] directions=[1,0,2,0] actor16 remains hidden");
    }

    private static void setActorPersistent(VqsvGameRuntime.Scene scene, int n, boolean bl, int n2, int n3, int n4) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        Actor actor = scene.actors[n];
        actor.visible = bl;
        actor.direction = n2;
        if (n3 != Integer.MIN_VALUE) {
            actor.x = n3;
        }
        if (n4 != Integer.MIN_VALUE) {
            actor.y = n4;
        }
        actor.applyMode(bl ? 1 : 0);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene=" + n + " room=" + n2 + " group=" + n3 + " op14 " + string);
    }

    private static void forceRoomAtPosition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        scene.markWorldTransition(n, n2, -1);
        scene.loadWorldRoom(n, n2, n3, n4);
        scene.setPlayerPositionApprox(n3, n4);
        scene.player.visible = true;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source NMC-C3-G2 actor-disabled opcode6 -> [" + n + "," + n2 + "] position=[" + n3 + "," + n4 + "]");
    }

    private static void showActors(VqsvGameRuntime.Scene scene, int[] nArray, int[] nArray2) {
        for (int i = 0; i < nArray.length; ++i) {
            int n = nArray[i];
            if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) continue;
            Actor actor = scene.actors[n];
            actor.visible = true;
            actor.direction = nArray2[Math.min(i, nArray2.length - 1)];
            actor.applyMode(1);
        }
    }

    private static void hideActors(VqsvGameRuntime.Scene scene, int ... nArray) {
        for (int n : nArray) {
            if (n < 0) {
                scene.player.visible = false;
                continue;
            }
            if (n >= scene.actors.length || scene.actors[n] == null) continue;
            scene.actors[n].visible = false;
            scene.actors[n].applyMode(0);
        }
    }

    private static void attachEffects(VqsvGameRuntime.Scene scene, int ... nArray) {
        for (int n : nArray) {
            scene.op5ActorEffect(1, n, 7, 0, 0);
        }
        scene.session.story.trace().add("PORTED source NMC-C3-G2 op72 effect7 anchors=" + Arrays.toString(nArray));
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void resetGymAfterDefeat(VqsvGameRuntime.Scene scene, int n) {
        VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 21, 16);
        scene.session.story.trace().add("PORTED source scene9 room1 gym defeat group=" + n + " result=" + scene.battleResultIndex + " branch=" + scene.battleBranchTarget + " returnActor=21 group remains incomplete");
    }

    private static final class GymRules
    implements Blocking {
        private Blocking wait;
        private boolean shown;

        private GymRules() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
            }
            if (!this.shown) {
                this.shown = true;
                this.wait = new Lines(NguyenMocC3StoryData.GYM_RULES, 0, 1);
                return false;
            }
            NguyenMocC3Runtime.finish(scene, 9, 1, 6, "rules tableau at source rect [80,288,80,16]");
            return true;
        }
    }

    private static final class GymBattle
    implements Blocking {
        private final int group;
        private final int actorId;
        private final NguyenMocC3StoryData.Line[] lines;
        private final VqsvBattleEventDescriptor descriptor;
        private final boolean leader;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GymBattle(int n, int n2, NguyenMocC3StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl) {
            this.group = n;
            this.actorId = n2;
            this.lines = lineArray;
            this.descriptor = vqsvBattleEventDescriptor;
            this.leader = bl;
        }

        static GymBattle trainer(int n, int n2, NguyenMocC3StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            return new GymBattle(n, n2, lineArray, vqsvBattleEventDescriptor, false);
        }

        static GymBattle leader() {
            return new GymBattle(2, 17, NguyenMocC3StoryData.GYM_LEADER, VqsvBattleEventDescriptor.SCENE9_ROOM1_GROUP2_LEADER, true);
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
            return this.leader ? this.tickLeader(scene) : this.tickTrainer(scene);
        }

        private boolean tickTrainer(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(this.lines, 0, 1);
                    return false;
                }
                case 1: {
                    return this.tickOrStartBattle(scene);
                }
                case 2: {
                    this.descriptor.consumeOp47(scene);
                    if (scene.battleResultIndex == -1) {
                        scene.session.story.trace().add("PORTED source scene9 room1 group" + this.group + " op42 Run closes without completion/reward/reset");
                        return true;
                    }
                    if (scene.battleResultIndex != 0) {
                        NguyenMocC3Runtime.resetGymAfterDefeat(scene, this.group);
                        return true;
                    }
                    this.wait = new Lines(this.lines, 1, 2);
                    return false;
                }
            }
            NguyenMocC3Runtime.finish(scene, 9, 1, this.group, "trainer victory actor=" + this.actorId + " op42");
            return true;
        }

        private boolean tickLeader(VqsvGameRuntime.Scene scene) {
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(this.lines, 0, 9);
                    return false;
                }
                case 1: {
                    scene.op5ActorEffect(1, this.actorId, 10, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 3: {
                    this.wait = new Lines(this.lines, 9, 10);
                    return false;
                }
                case 4: {
                    return this.tickOrStartBattle(scene);
                }
                case 5: {
                    this.descriptor.consumeOp47(scene);
                    if (scene.battleResultIndex == -1) {
                        scene.session.story.trace().add("PORTED source scene9 room1 group2 op42 Run closes without badge/tool/task17/completion");
                        return true;
                    }
                    if (scene.battleResultIndex != 0) {
                        NguyenMocC3Runtime.resetGymAfterDefeat(scene, this.group);
                        return true;
                    }
                    this.wait = new Lines(this.lines, 10, 16);
                    return false;
                }
                case 6: {
                    boolean bl = scene.session.progression.badges.grant(1);
                    ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceBadgeAward(scene, 1, "M\u1ed9c Qu\u1ef3 Ch\u01b0\u01a1ng: C\u00f3 th\u1ec3 ch\u1eb7t c\u00e2y, \u0111\u1eb7c bi\u1ec7t c\u00e2y c\u1ed1i ch\u01b0\u1edbng ng\u1ea1i v\u1eadt tr\u00ean \u0111\u01b0\u1eddng (\u1ea4n n\u00fat 5 khi \u0111\u1ee9ng tr\u01b0\u1edbc c\u00e1c c\u00e2y c\u1ed1i c\u1ea7n lo\u1ea1i b\u1ecf).");
                    scene.session.story.trace().add("PORTED source scene9 room1 group2 op53 [1,0] badgeGranted=" + bl + " blocking badge.ui opened");
                    this.wait = new WaitForPanelClosed();
                    return false;
                }
                case 7: {
                    this.wait = scene.op17Item(0, 0, 1);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 8: {
                    scene.sourceSetMainTaskProgress(17, "scene9 room1 group2 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn ph\u00eda t\u00e2y th\u00e0nh n\u01a1i giao v\u1edbi b\u00ecnh nguy\u00ean b\u1eaft s\u1ee7ng v\u1eadt!");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            NguyenMocC3Runtime.finish(scene, 9, 1, 2, "leader victory badge1 tool0 task17 op42");
            return true;
        }

        private boolean tickOrStartBattle(VqsvGameRuntime.Scene scene) {
            if (this.battle == null) {
                BattleRequest battleRequest = this.descriptor.request(scene, 0);
                NguyenMocRoutePresentationPolicy.enterBattle(scene, "scene9-room1-gym-group" + this.group);
                this.battle = NguyenMocC3Runtime.transitionBattle(battleRequest);
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            NguyenMocRoutePresentationPolicy.resumeWorld(scene, "scene9-room1-gym-group" + this.group);
            ++this.phase;
            return false;
        }
    }

    private static final class Preparation
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Preparation() {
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
                    Actor actor = scene.actors[13];
                    actor.visible = true;
                    actor.direction = 3;
                    actor.applyMode(1);
                    scene.session.story.trace().add("PORTED source scene11 room12 group0 op2 actor13 direction3 state1 visible");
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new ActorTimedMove(13, 3, 4, 24);
                    return false;
                }
                case 2: {
                    this.wait = new ActorAnimation(13, 0, 0);
                    return false;
                }
                case 3: {
                    this.wait = new Lines(NguyenMocC3StoryData.PREPARATION, 0, 4);
                    return false;
                }
                case 4: {
                    this.wait = scene.op31CurrencyReward(0, 1, 5);
                    scene.session.story.trace().add("PORTED source scene11 room12 group0 op31 [0,1,5] badge currency +5");
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(NguyenMocC3StoryData.PREPARATION, 4, 6);
                    return false;
                }
                case 6: {
                    this.wait = new ActorTimedMove(13, 0, 4, 20);
                    return false;
                }
                case 7: {
                    scene.actors[13].visible = false;
                    scene.actors[13].applyMode(0);
                    scene.session.story.trace().add("PORTED source scene11 room12 group0 op3 deactivate actor13");
                    ++this.phase;
                    return false;
                }
                case 8: {
                    scene.session.story.eventState.op23MarkEventComplete(11, 1, 0);
                    scene.session.story.trace().add("PORTED source scene11 room12 group0 op23 complete [11,1,0]");
                    ++this.phase;
                    return false;
                }
                case 9: {
                    scene.sourceSetMainTaskProgress(15, "scene11 room12 group0 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn Dinh th\u1ef1 c\u1ee7a tr\u01b0\u1edfng th\u00f4n c\u1ee9u tr\u01b0\u1edfng th\u00f4n v\u00e0 chi\u1ebfn \u0111\u1ed9i s\u1ee7ng v\u1eadt Ho\u00e0ng Gia.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(11, 12, 0);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source scene11 room12 group0 op14 complete preparation once");
            return true;
        }
    }

    private static final class PrisonRescue
    implements Blocking {
        private int phase;
        private Blocking wait;

        private PrisonRescue() {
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
                    NguyenMocC3Runtime.showActors(scene, new int[]{2, 7, 8, 9, 10, 11, 12}, new int[]{0, 0, 0, 0, 0, 0, 0});
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("NMC-C3-G2 prison group0 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    this.wait = new Lines(NguyenMocC3StoryData.PRISON_RESCUE, 0, 7);
                    return false;
                }
                case 3: {
                    NguyenMocC3Runtime.attachEffects(scene, 7, 8, 9, 10, 11, 12, -1);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(NguyenMocC3StoryData.PRISON_RESCUE, 7, 9);
                    return false;
                }
                case 6: {
                    NguyenMocC3Runtime.showActors(scene, new int[]{13}, new int[]{2});
                    ++this.phase;
                    return false;
                }
                case 7: {
                    NguyenMocC3Runtime.attachEffects(scene, 2, 7, 8, 9, 10, 11, 12, -1);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 9: {
                    this.wait = new Lines(NguyenMocC3StoryData.PRISON_RESCUE, 9, 10);
                    return false;
                }
                case 10: {
                    this.wait = new ActorTimedMove(13, 2, 4, 32);
                    return false;
                }
                case 11: {
                    this.wait = new Lines(NguyenMocC3StoryData.PRISON_RESCUE, 10, 31);
                    return false;
                }
                case 12: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 13: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 14: {
                    this.wait = new Lines(NguyenMocC3StoryData.PRISON_RESCUE, 31, 32);
                    return false;
                }
                case 15: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 16: {
                    this.wait = new Lines(NguyenMocC3StoryData.PRISON_RESCUE, 32, 33);
                    return false;
                }
                case 17: {
                    this.wait = scene.op9SourceEffect("NMC-C3-G2 prison group0 room3 handoff fade", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 18: {
                    NguyenMocC3Runtime.finish(scene, 11, 0, 0, "durable before actor-disabled room3 handoff");
                    ++this.phase;
                    return false;
                }
            }
            NguyenMocC3Runtime.forceRoomAtPosition(scene, 3, 3, 216, 192);
            return true;
        }
    }

    private static final class PrisonSavePrompt
    implements Blocking {
        private final VqsvSavePromptBlocking prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint("scene11-room0-group2-rescue-checkpoint", 11, 0, 2));
        private boolean entered;

        private PrisonSavePrompt() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (!this.entered) {
                this.entered = true;
                scene.session.story.trace().add("PORTED source scene11 room0 group2 op15 [11,12,0] op13 [96,272,48,16] op46 save prompt");
            }
            if (!this.prompt.tick(scene)) {
                return false;
            }
            NguyenMocC3Runtime.finish(scene, 11, 0, 2, "save prompt closed saved=" + this.prompt.savedSuccessfully() + " cancelled=" + this.prompt.cancelled());
            return true;
        }
    }

    private static final class ManorConfrontation
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private ManorConfrontation() {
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
                    NguyenMocC3Runtime.showActors(scene, new int[]{9}, new int[]{0});
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 0, 4);
                    return false;
                }
                case 2: {
                    this.wait = new ActorTimedMove(9, 1, 4, 16);
                    return false;
                }
                case 3: {
                    this.wait = new ActorTimedMove(9, 2, 4, 16);
                    return false;
                }
                case 4: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 4, 6);
                    return false;
                }
                case 6: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE11_ROOM13_GROUP2_YAFEI.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "room13-Yafei-rescue");
                        this.battle = NguyenMocC3Runtime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "room13-Yafei-rescue");
                    VqsvBattleEventDescriptor.SCENE11_ROOM13_GROUP2_YAFEI.consumeOp47(scene);
                    if (scene.battleResultIndex == -1) {
                        ManorConfrontation.resetManorRunRetry(scene);
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 6, 10);
                    return false;
                }
                case 8: {
                    scene.text = TextBox.taskTip("Yafei r\u00fat ra chi\u1ebfc v\u00f2ng c\u1ed5.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 9: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 10, 13);
                    return false;
                }
                case 10: {
                    scene.op5ActorEffect(1, 9, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 11: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 13, 16);
                    return false;
                }
                case 12: {
                    scene.text = TextBox.taskTip("Yafei c\u00fai \u0111\u1ea7u k\u00e9o \u0111\u1ee9t v\u00f2ng c\u1ed5, gi\u1ecdt n\u01b0\u1edbc m\u1eaft l\u0103n d\u00e0i tr\u00ean m\u00e1 v\u00e0 th\u1ea5m xu\u1ed1ng m\u1eb7t \u0111\u1ea5t.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 13: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 16, 17);
                    return false;
                }
                case 15: {
                    NguyenMocC3Runtime.showActors(scene, new int[]{10, 11, 12}, new int[]{2, 0, 0});
                    ++this.phase;
                    return false;
                }
                case 16: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 17, 18);
                    return false;
                }
                case 17: {
                    this.wait = scene.op9SourceEffect("NMC-C3-G2 manor group2 Red entrance", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 18: {
                    NguyenMocC3Runtime.hideActors(scene, 10);
                    ++this.phase;
                    return false;
                }
                case 19: {
                    NguyenMocC3Runtime.showActors(scene, new int[]{13}, new int[]{2});
                    ++this.phase;
                    return false;
                }
                case 20: {
                    this.wait = new ActorTimedMoveGroup(new int[]{11, 12}, new int[]{0, 0}, new int[]{4, 4}, new int[]{8, 8});
                    return false;
                }
                case 21: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 18, 19);
                    return false;
                }
                case 22: {
                    this.wait = new PlayerAnimation(0, 2);
                    return false;
                }
                case 23: {
                    this.wait = new ActorAnimationGroup(new int[]{11, 12}, new int[]{0, 0}, new int[]{2, 2});
                    return false;
                }
                case 24: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 4);
                    return false;
                }
                case 25: {
                    this.wait = new ActorTimedMoveGroup(new int[]{11, 12}, new int[]{2, 2}, new int[]{4, 4}, new int[]{8, 8});
                    return false;
                }
                case 26: {
                    NguyenMocC3Runtime.hideActors(scene, -1);
                    ++this.phase;
                    return false;
                }
                case 27: {
                    NguyenMocC3Runtime.hideActors(scene, 11, 12);
                    ++this.phase;
                    return false;
                }
                case 28: {
                    scene.op5ActorEffect(1, 9, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 29: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 19, 22);
                    return false;
                }
                case 30: {
                    this.wait = scene.op9SourceEffect("NMC-C3-G2 manor group2 Red exit", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 31: {
                    NguyenMocC3Runtime.hideActors(scene, 13);
                    ++this.phase;
                    return false;
                }
                case 32: {
                    this.wait = new Lines(NguyenMocC3StoryData.MANOR_RESCUE, 22, 23);
                    return false;
                }
                case 33: {
                    this.wait = scene.op9SourceEffect("NMC-C3-G2 manor group2 handoff fade", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 34: {
                    NguyenMocC3Runtime.finish(scene, 11, 13, 2, "durable before actor-disabled prison handoff");
                    ++this.phase;
                    return false;
                }
            }
            NguyenMocC3Runtime.forceRoomAtPosition(scene, 11, 0, 132, 129);
            return true;
        }

        private static void resetManorRunRetry(VqsvGameRuntime.Scene scene) {
            NguyenMocC3Runtime.setActorPersistent(scene, 9, false, 0, 55, 252);
            for (int n : new int[]{10, 11, 12, 13}) {
                NguyenMocC3Runtime.setActorPersistent(scene, n, false, 0, Integer.MIN_VALUE, Integer.MIN_VALUE);
            }
            scene.player.visible = true;
            scene.session.story.trace().add("PORTED source scene11 room13 group2 Run result=-1 retryable; no completion/reward/handoff");
        }
    }

    private static final class ManorDoorPushback
    implements Blocking {
        private int phase;
        private Blocking wait;

        private ManorDoorPushback() {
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
                NguyenMocC2StoryData.Line line = NguyenMocC2StoryData.MANOR_BLOCK;
                scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(2, 4, 8);
                return false;
            }
            return true;
        }
    }

    private static final class ActorAnimation
    implements Blocking {
        private final int actorId;
        private final int state;
        private final int direction;
        private int waited;
        private boolean started;

        private ActorAnimation(int n, int n2, int n3) {
            this.actorId = n;
            this.state = n2;
            this.direction = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor = scene.actors[this.actorId];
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
            actor.applyMode(0);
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
            if (this.remaining <= 0) {
                actor.applyMode(0);
                return true;
            }
            actor.direction = this.direction;
            actor.step(this.speed);
            --this.remaining;
            if (this.remaining > 0) {
                return false;
            }
            actor.applyMode(0);
            return true;
        }
    }

    private static final class ActorTimedMoveGroup
    implements Blocking {
        private final int[] actorIds;
        private final int[] directions;
        private final int[] speeds;
        private final int[] durations;
        private int tick;
        private boolean started;

        private ActorTimedMoveGroup(int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4) {
            this.actorIds = (int[])nArray.clone();
            this.directions = (int[])nArray2.clone();
            this.speeds = (int[])nArray3.clone();
            this.durations = (int[])nArray4.clone();
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                for (int i = 0; i < this.actorIds.length; ++i) {
                    Actor actor = scene.actors[this.actorIds[i]];
                    actor.visible = true;
                    actor.direction = this.directions[Math.min(i, this.directions.length - 1)];
                    actor.applyMode(3);
                }
                return false;
            }
            boolean bl = false;
            for (int i = 0; i < this.actorIds.length; ++i) {
                int n = this.durations[Math.min(i, this.durations.length - 1)];
                Actor actor = scene.actors[this.actorIds[i]];
                if (this.tick < n) {
                    actor.direction = this.directions[Math.min(i, this.directions.length - 1)];
                    actor.step(this.speeds[Math.min(i, this.speeds.length - 1)]);
                    bl = true;
                    continue;
                }
                actor.applyMode(0);
            }
            ++this.tick;
            return !bl;
        }
    }

    private static final class ActorAnimationGroup
    implements Blocking {
        private final int[] actorIds;
        private final int[] states;
        private final int[] directions;
        private int waited;
        private boolean started;

        private ActorAnimationGroup(int[] nArray, int[] nArray2, int[] nArray3) {
            this.actorIds = (int[])nArray.clone();
            this.states = (int[])nArray2.clone();
            this.directions = (int[])nArray3.clone();
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                for (int i = 0; i < this.actorIds.length; ++i) {
                    Actor actor = scene.actors[this.actorIds[i]];
                    actor.visible = true;
                    actor.direction = this.directions[Math.min(i, this.directions.length - 1)];
                    actor.applyMode(this.states[Math.min(i, this.states.length - 1)]);
                }
                return false;
            }
            ++this.waited;
            boolean bl = true;
            for (int n : this.actorIds) {
                Actor actor = scene.actors[n];
                if (actor.consumeCycleComplete() || actor.anim.isOnLastFrame()) continue;
                bl = false;
            }
            if (!bl && this.waited <= 45) {
                return false;
            }
            for (int n : this.actorIds) {
                scene.actors[n].applyMode(0);
            }
            return true;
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
            ++this.waited;
            if (!scene.player.consumeCycleComplete() && !scene.player.anim.isOnLastFrame() && this.waited <= 45) {
                return false;
            }
            scene.player.applyMode(0);
            return true;
        }
    }

    private static final class Delay
    implements Blocking {
        private final int ticks;
        private int elapsed;

        private Delay(int n) {
            this.ticks = Math.max(1, n);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return ++this.elapsed >= this.ticks;
        }
    }

    private static final class Lines
    implements Blocking {
        private final NguyenMocC3StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(NguyenMocC3StoryData.Line[] lineArray, int n, int n2) {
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
                ++this.index;
                return false;
            }
            if (this.index >= this.end) {
                return true;
            }
            NguyenMocC3StoryData.Line line = this.lines[this.index];
            scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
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
}

