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
import vqsv.game.NiemThoC3StoryData;
import vqsv.game.PhoenixC4Runtime;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NiemThoC3Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry[] SOUTH_ONE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{NiemThoC3Runtime.npc(4, 110, "Eliza", "T\u00f4m c\u0169ng c\u00f3 v\u1ebb s\u1eafp ng\u1ecfm r\u1ed3i mau b\u00e1n \u0111i th\u00f4i."), NiemThoC3Runtime.npc(10, 111, "TaliSi", "Meo meo"), NiemThoC3Runtime.npc(11, 108, "Sula", "Ch\u00e0 ch\u00e0, h\u1ea3i s\u1ea3n t\u01b0\u01a1i s\u1ed1ng. Oa oa, cua, c\u00e1, t\u00f4m..."), NiemThoC3Runtime.npc(12, 109, "Paige", "Con cua n\u00e0y \u0111\u00e3 ch\u1ebft m\u1ea5t r\u1ed3i.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] SOUTH_TWO_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{NiemThoC3Runtime.npc(10, 167, "Cage", "Kh\u00f4ng may! B\u1eaft \u0111\u01b0\u1ee3c h\u1eafn th\u1eddi \u0111i\u1ec3m kh\u00f4ng c\u00f3 ch\u00fa \u00fd, tr\u00ean l\u1ed7 tai th\u1eadm ch\u00ed c\u00f3 c\u00e1 l\u1ed7 h\u1ed5ng!"), NiemThoC3Runtime.npc(12, 40, "Sloss", "Ta s\u1ebd cho bi\u1ebft m\u1ed9t b\u00ed m\u1eadt m\u00e0 kh\u00f4ng ph\u1ea3i ai c\u0169ng \u0111\u01b0\u1ee3c bi\u1ebft. N\u1ebfu mu\u1ed1n c\u00f3 \u0111\u01b0\u1ee3c s\u1ee7ng v\u1eadt c\u01b0\u1ee1i nhanh nh\u1ea5t \u0111\u1ea1i l\u1ee5c th\u00ec nh\u1ea5t \u0111\u1ecbnh ph\u1ea3i \u0111i ti\u1ebfp \u0111\u1ebfn Nguy\u00ean M\u1ed9c Th\u00e0nh g\u1eb7p Arnold th\u1ef1c hi\u1ec7n nhi\u1ec7m v\u1ee5, c\u1ea7n ph\u1ea3i th\u1ef1c s\u1ef1 ki\u00ean tr\u00ec \u0111\u1ea5y nh\u00e9.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] AIRSHIP_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{NiemThoC3Runtime.npc(5, 12, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Qu\u00e2n v\u1ea1n tu\u1ebf!"), NiemThoC3Runtime.npc(6, 12, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Qu\u00e2n v\u1ea1n tu\u1ebf!"), NiemThoC3Runtime.npc(7, 160, "Binh s\u0129 H\u1eafc Long Qu\u00e2n", "Ng\u01b0\u01a1i ngh\u0129 Phi Kh\u00f4ng \u0110\u0129nh c\u00f3 th\u1ec3 bay l\u00ean Thi\u00ean Gi\u1edbi sao? \u0110i \u0111i!"), NiemThoC3Runtime.npc(8, 81, "Binh s\u0129 H\u1eafc Long Qu\u00e2n", "N\u01a1i n\u00e0y thu\u1ed9c qu\u1ea3n l\u00fd c\u1ee7a H\u1eafc Long Qu\u00e2n, nh\u1eefng k\u1ebb h\u1ea1 \u0111\u1eb3ng mau tr\u00e1nh ra!"), NiemThoC3Runtime.npc(9, 12, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Qu\u00e2n v\u1ea1n tu\u1ebf!"), NiemThoC3Runtime.npc(10, 12, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Qu\u00e2n v\u1ea1n tu\u1ebf!")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] GYM_UPPER_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{NiemThoC3Runtime.npc(9, 119, "Ni\u00eam Th\u1ed5 Qu\u00e1n Ch\u1ee7", "(Tr\u1eddi \u01a1i, ta sao th\u1ebf n\u00e0y. M\u1ed9t t\u00ean ti\u1ec3u t\u1eed m\u1eb7t b\u00fang ra s\u1eefa m\u00e0 c\u0169ng \u0111\u00e1nh kh\u00f4ng l\u1ea1i!) b\u1ecf \u0111i b\u1ecf \u0111i! \u0110\u1eebng \u0111\u1ec3 ta g\u1eb7p l\u1ea1i ng\u01b0\u01a1i n\u1eefa!"), NiemThoC3Runtime.npc(10, 117, "Fanny", "Ch\u00fang ta c\u00f9ng n\u1ed7 l\u1ef1c, tr\u1edf th\u00e0nh hu\u1ea5n luy\u1ec7n s\u01b0 s\u1ee7ng v\u1eadt v\u0129 \u0111\u1ea1i")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] GYM_LOWER_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{NiemThoC3Runtime.npc(1, 121, "Camille", "Ng\u01b0\u01a1i... qu\u1ea3 th\u1ef1c r\u1ea5t m\u1ea1nh."), NiemThoC3Runtime.npc(2, 120, "Jacklyn", "Ta mu\u1ed1n n\u1ed7 l\u1ef1c h\u01a1n n\u1eefa.")};
    private static final int[] GYM_HOLE_ACTORS = new int[]{0, 1, 2, 3};
    private static final int GYM_FALL_TARGET_X = 112;
    private static final int GYM_FALL_TARGET_Y = 256;
    private static final int GYM_HOLE_FALL_TICKS = 16;
    private static final int POST_GYM_CITY_EXIT_X = 92;
    private static final int POST_GYM_CITY_EXIT_Y = 328;
    private static final int GYM_HOLE_PLAYER_OFFSET_Y = 16;
    private static final int GYM_HOLE_FALL_SPEED = 4;
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean rect0Latched;
    private boolean rect1Latched;
    private boolean rect2Latched;

    NiemThoC3Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 4 && n2 >= 6 && n2 <= 8 || n == 9 && (n2 == 2 || n2 == 3);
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
            this.rect0Latched = false;
            this.rect1Latched = false;
            this.rect2Latched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-ntc-c3");
            NiemThoC3Runtime.syncChests(scene);
            scene.session.story.trace().add("PORTED source NTC-C3 runtime active scene=" + n + " room=" + n2);
            if (n == 4 && n2 == 8 && scene.session.story.mainTaskProgress == 22 && NiemThoC3Runtime.complete(scene, 4, 5, 12) && !NiemThoC3Runtime.complete(scene, 4, 8, 0)) {
                this.event = new AirshipHandoff();
            }
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 4) {
            if (n2 == 6) {
                return this.tickSouthOne(scene);
            }
            if (n2 == 7) {
                return this.tickSouthTwo(scene);
            }
            return this.tickAirship(scene);
        }
        return n2 == 2 ? this.tickGymUpper(scene) : this.tickGymLower(scene);
    }

    private boolean tickSouthOne(VqsvGameRuntime.Scene scene) {
        if (NiemThoC3Runtime.tryTransition(scene, 0, 0, 4, 5, 20) || NiemThoC3Runtime.tryTransition(scene, 1, 3, 4, 7, 0)) {
            return false;
        }
        if (!NiemThoC3Runtime.complete(scene, 4, 6, 0) && scene.actorActivationRequested(10)) {
            this.start(scene, 10, new SouthernTrainerBattle());
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, SOUTH_ONE_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 8, 1, 2);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return NiemThoC3Runtime.tryTransition(scene, 0, 0, 4, 5, 20) || NiemThoC3Runtime.tryTransition(scene, 1, 3, 4, 7, 0);
    }

    private boolean tickSouthTwo(VqsvGameRuntime.Scene scene) {
        if (NiemThoC3Runtime.tryTransition(scene, 0, 2, 4, 6, 1) || NiemThoC3Runtime.tryTransition(scene, 1, 3, 4, 8, 0)) {
            return false;
        }
        if (scene.sourceBranchTaskStatus(15) == 1 && NiemThoC3Runtime.complete(scene, 3, 3, 6) && !NiemThoC3Runtime.complete(scene, 4, 7, 0) && scene.actorActivationRequested(10)) {
            this.start(scene, 10, new CagePetRewardBattle());
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, SOUTH_TWO_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return NiemThoC3Runtime.tryTransition(scene, 0, 2, 4, 6, 1) || NiemThoC3Runtime.tryTransition(scene, 1, 3, 4, 8, 0);
    }

    private boolean tickAirship(VqsvGameRuntime.Scene scene) {
        if (NiemThoC3Runtime.tryTransition(scene, 0, 2, 4, 7, 1)) {
            return false;
        }
        Blocking blocking = PhoenixC4Runtime.tryStartSharedAirshipBase(scene);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = VqsvSourceNpcDispatchFlow.firstRequested(scene, AIRSHIP_NPCS);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return NiemThoC3Runtime.tryTransition(scene, 0, 2, 4, 7, 1);
    }

    private boolean tickGymUpper(VqsvGameRuntime.Scene scene) {
        if (this.tryStartGymHoleFall(scene)) {
            return false;
        }
        if (NiemThoC3Runtime.tryTransition(scene, 6, 0, 9, 3, 0) || NiemThoC3Runtime.tryTransition(scene, 7, 2, 4, 5, 6) || this.tryGymUpperSideExit(scene)) {
            return false;
        }
        this.rect0Latched = this.updateRect(scene, this.rect0Latched, 193, 177, 32, 16, 9, 2, 0, new GymBattle(9, 2, 0, 10, NiemThoC3StoryData.GYM_FANNY_CHALLENGE, NiemThoC3StoryData.GYM_FANNY_WIN, VqsvBattleEventDescriptor.SCENE9_ROOM2_GROUP0_FANNY, false));
        if (this.event != null) {
            return false;
        }
        this.rect1Latched = this.updateRect(scene, this.rect1Latched, 160, 63, 16, 64, 9, 2, 1, new GymBattle(9, 2, 1, 9, NiemThoC3StoryData.GYM_LEADER_CHALLENGE, NiemThoC3StoryData.GYM_LEADER_WIN, VqsvBattleEventDescriptor.SCENE9_ROOM2_GROUP1_LEADER, true));
        if (this.event != null) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, GYM_UPPER_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 5, 1, 5);
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        if (this.tryStartGymHoleFall(scene)) {
            return false;
        }
        return NiemThoC3Runtime.tryTransition(scene, 6, 0, 9, 3, 0) || NiemThoC3Runtime.tryTransition(scene, 7, 2, 4, 5, 6) || this.tryGymUpperSideExit(scene);
    }

    private boolean tryGymUpperSideExit(VqsvGameRuntime.Scene scene) {
        if (NiemThoC3Runtime.postGymLeaderDefeated(scene)) {
            boolean bl = NiemThoC3Runtime.tryTransition(scene, 8, 2, 4, 5, 6);
            if (bl) {
                scene.setPlayerPositionApprox(92, 328);
                scene.player.direction = 0;
                scene.player.applyMode(0);
                scene.markWorldTransition(-1, -1, -1);
                scene.session.story.trace().add("PORTED source NTC-C3 post-gym exit repair actor8 routed to source city gym-door spawn after leader defeat player=[" + scene.player.x + "," + scene.player.y + "]");
            }
            return bl;
        }
        return NiemThoC3Runtime.tryTransition(scene, 8, 2, 4, 5, 2);
    }

    private static boolean postGymCityHandoffPending(VqsvGameRuntime.Scene scene) {
        return NiemThoC3Runtime.postGymLeaderDefeated(scene) && !NiemThoC3Runtime.complete(scene, 4, 5, 12);
    }

    private static boolean postGymLeaderDefeated(VqsvGameRuntime.Scene scene) {
        return NiemThoC3Runtime.complete(scene, 9, 2, 1) || NiemThoC3Runtime.complete(scene, 4, 0, 1) || NiemThoC3Runtime.complete(scene, 4, 5, 14) || scene.session.progression.badges.achieved(4);
    }

    private boolean tryStartGymHoleFall(VqsvGameRuntime.Scene scene) {
        for (int n : GYM_HOLE_ACTORS) {
            Actor actor;
            Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
            if (actor == null || !actor.visible || actor.sourceKind != 0 || actor.variant != 16 || !scene.playerIntersectsActorSourceMask(n, false)) continue;
            scene.clearInputForManualCheckpoint();
            scene.stopPlayerForSourceEvent();
            scene.session.world.worldEventActor = n;
            this.event = new GymHoleFall(n, scene.player.direction);
            scene.session.story.trace().add("PORTED source scene9 room2 behavior16 fall start actor=" + n + " direction=" + scene.player.direction + " player=[" + scene.player.x + "," + scene.player.y + "]");
            return true;
        }
        return false;
    }

    static boolean completedTrainerIsPassable(VqsvGameRuntime.Scene scene, int n) {
        if (scene.session.world.currentSceneId != 9) {
            return false;
        }
        int n2 = scene.session.world.currentRoomIndex;
        if (n2 == 3) {
            return n == 1 && NiemThoC3Runtime.complete(scene, 9, 3, 0) || n == 2 && NiemThoC3Runtime.complete(scene, 9, 3, 1);
        }
        return n2 == 2 && n == 10 && NiemThoC3Runtime.complete(scene, 9, 2, 0);
    }

    private boolean tickGymLower(VqsvGameRuntime.Scene scene) {
        if (NiemThoC3Runtime.tryTransition(scene, 0, 2, 9, 2, 6)) {
            return false;
        }
        this.rect0Latched = this.updateRect(scene, this.rect0Latched, 16, 176, 48, 16, 9, 3, 0, new GymBattle(9, 3, 0, 1, NiemThoC3StoryData.GYM_CAMILLE_CHALLENGE, NiemThoC3StoryData.GYM_CAMILLE_WIN, VqsvBattleEventDescriptor.SCENE9_ROOM3_GROUP0_CAMILLE, false));
        if (this.event != null) {
            return false;
        }
        this.rect1Latched = this.updateRect(scene, this.rect1Latched, 191, 143, 48, 16, 9, 3, 1, new GymBattle(9, 3, 1, 2, NiemThoC3StoryData.GYM_JACKLYN_CHALLENGE, NiemThoC3StoryData.GYM_JACKLYN_WIN, VqsvBattleEventDescriptor.SCENE9_ROOM3_GROUP1_JACKLYN, false));
        if (this.event != null) {
            return false;
        }
        this.rect2Latched = this.updateRect(scene, this.rect2Latched, 96, 240, 32, 32, 9, 3, 2, new NoticeGroup(9, 3, 2, NiemThoC3StoryData.GYM_ROOM_NOTICE));
        if (this.event != null) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, GYM_LOWER_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return NiemThoC3Runtime.tryTransition(scene, 0, 2, 9, 2, 6);
    }

    private boolean updateRect(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, int n5, int n6, int n7, Blocking blocking) {
        boolean bl2 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl2) {
            bl = false;
        }
        if (bl2 && !bl && !NiemThoC3Runtime.complete(scene, n5, n6, n7)) {
            this.event = blocking;
            return true;
        }
        return bl;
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

    private static void syncChests(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex == 6) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 8);
        } else if (scene.session.world.currentSceneId == 9 && scene.session.world.currentRoomIndex == 2) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 5);
        }
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene=" + n + " room=" + n2 + " group=" + n3 + " op14 " + string);
    }

    private static VqsvSourceNpcDispatchFlow.Entry npc(int n, int n2, String string, String string2) {
        return VqsvSourceNpcDispatchFlow.ordinary(n, n2, string, string2);
    }

    private static void show(VqsvGameRuntime.Scene scene, NiemThoC3StoryData.Line line) {
        scene.text = line.taskTip ? TextBox.taskTip(line.text) : TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static boolean followsFirstBranch(VqsvBattleEventDescriptor vqsvBattleEventDescriptor, VqsvGameRuntime.Scene scene) {
        return scene.battleResultIndex >= 0 && vqsvBattleEventDescriptor.op47BranchTargets[scene.battleResultIndex] == vqsvBattleEventDescriptor.op47BranchTargets[0];
    }

    private static final class AirshipHandoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private AirshipHandoff() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (scene.session.story.mainTaskProgress != 22) {
                scene.session.story.trace().add("PENDING NTC-TASK-I1 airship handoff rejected expected=22 actual=" + scene.session.story.mainTaskProgress);
                return true;
            }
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
                    Actor actor = scene.actors[14];
                    actor.visible = true;
                    actor.direction = 2;
                    actor.applyMode(1);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op10PlayerTimedAction(0, 4, 6);
                    return false;
                }
                case 2: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 14);
                    return false;
                }
                case 3: {
                    this.wait = new PlayerAnimation(0, 2);
                    return false;
                }
                case 4: {
                    this.wait = new Lines(NiemThoC3StoryData.AIRSHIP_HANDOFF, 0, 9);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(NiemThoC3StoryData.AIRSHIP_HANDOFF, 9, 11);
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 10: {
                    this.wait = new Lines(NiemThoC3StoryData.AIRSHIP_HANDOFF, 11, 13);
                    return false;
                }
                case 11: {
                    scene.op5ActorEffect(1, 4, 8, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 13: {
                    this.wait = new Lines(NiemThoC3StoryData.AIRSHIP_HANDOFF, 13, 21);
                    return false;
                }
                case 14: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 15: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 16: {
                    this.wait = new Lines(NiemThoC3StoryData.AIRSHIP_HANDOFF, 21, 25);
                    return false;
                }
                case 17: {
                    scene.op5ActorEffect(1, 14, 13, 0, 0);
                    scene.op5ActorEffect(0, -1, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = new Lines(NiemThoC3StoryData.AIRSHIP_HANDOFF, 25, 26);
                    return false;
                }
                case 19: {
                    this.wait = new ActorTimedMove(14, 3, 4, 4);
                    return false;
                }
                case 20: {
                    scene.actors[14].visible = false;
                    scene.actors[14].applyMode(0);
                    ++this.phase;
                    return false;
                }
                case 21: {
                    this.wait = new Lines(NiemThoC3StoryData.AIRSHIP_HANDOFF, 26, 27);
                    return false;
                }
            }
            scene.sourceSetMainTaskProgress(23, "scene4 room8 group0 op45");
            NiemThoC3Runtime.finish(scene, 4, 8, 0, "airship task22->23; group1 remains dormant");
            return true;
        }
    }

    private static final class SouthernTrainerBattle
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private SouthernTrainerBattle() {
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
                this.wait = new Lines(NiemThoC3StoryData.SOUTH_TALISI_CHALLENGE);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE4_ROOM6_GROUP0_TALISI.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c3-south-talisi");
                    this.battle = NiemThoC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c3-south-talisi");
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE4_ROOM6_GROUP0_TALISI;
                vqsvBattleEventDescriptor.consumeOp47(scene);
                if (!NiemThoC3Runtime.followsFirstBranch(vqsvBattleEventDescriptor, scene)) {
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, 1, 3);
                return false;
            }
            NiemThoC3Runtime.finish(scene, 4, 6, 0, "TaliSi battle reward item1 x3");
            return true;
        }
    }

    private static final class CagePetRewardBattle
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private CagePetRewardBattle() {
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
                this.wait = new Lines(NiemThoC3StoryData.CAGE_CHALLENGE);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE4_ROOM7_GROUP0_CAGE.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c3-cage");
                    this.battle = NiemThoC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c3-cage");
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE4_ROOM7_GROUP0_CAGE;
                vqsvBattleEventDescriptor.consumeOp47(scene);
                if (!NiemThoC3Runtime.followsFirstBranch(vqsvBattleEventDescriptor, scene)) {
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(NiemThoC3StoryData.CAGE_WIN);
                return false;
            }
            if (this.phase == 4) {
                int n = VqsvSourceOps.op36PetReward(scene, "scene4 room7 group0", 39, 5, 2, 0, 20, 45);
                if (n == 1) {
                    scene.text = TextBox.openBox("Ba l\u00f4 \u0111\u00e3 \u0111\u1ee7, \u0111\u00e3 \u0111\u1ec3 v\u00e0o ng\u00e2n h\u00e0ng");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                if (n == 2) {
                    scene.text = TextBox.openBox("Kh\u00f4ng c\u00f3 kh\u00f4ng gian, \u0111\u00e3 ph\u00f3ng sinh");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 5) {
                this.wait = new Lines(NiemThoC3StoryData.CAGE_REWARD);
                return false;
            }
            if (this.phase == 6) {
                this.wait = new Lines(NiemThoC3StoryData.CAGE_RETURN);
                return false;
            }
            NiemThoC3Runtime.finish(scene, 4, 7, 0, "Cage battle pet39 capacity flow");
            return true;
        }
    }

    private static final class GymBattle
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final int actorId;
        private final NiemThoC3StoryData.Line challenge;
        private final NiemThoC3StoryData.Line victory;
        private final VqsvBattleEventDescriptor descriptor;
        private final boolean leader;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GymBattle(int n, int n2, int n3, int n4, NiemThoC3StoryData.Line line, NiemThoC3StoryData.Line line2, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.actorId = n4;
            this.challenge = line;
            this.victory = line2;
            this.descriptor = vqsvBattleEventDescriptor;
            this.leader = bl;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            int n;
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene.stopPlayerForSourceEvent();
            if (this.leader && this.phase == 0) {
                this.wait = new ActorAnimation(this.actorId, 0, 1);
                return false;
            }
            int n2 = n = this.leader ? 1 : 0;
            if (this.phase == n) {
                this.wait = new Lines(this.challenge);
                return false;
            }
            int n3 = n + 1;
            if (this.phase == n3) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c3-gym-" + this.room + "-" + this.group);
                    this.battle = NiemThoC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c3-gym-" + this.room + "-" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == n3 + 1) {
                this.descriptor.consumeOp47(scene);
                if (!NiemThoC3Runtime.followsFirstBranch(this.descriptor, scene)) {
                    scene.session.story.trace().add("PORTED source NTC-C3 gym non-victory room=" + this.room + " group=" + this.group + " result=" + scene.battleResultIndex + " player=[" + scene.player.x + "," + scene.player.y + "] group remains incomplete and position preserved");
                    return true;
                }
                if (this.leader) {
                    scene.session.story.eventState.op14CompleteEvent(4, 5, 14);
                    scene.session.story.trace().add("PORTED source scene9 room2 group1 leader victory latch opens city gym-door return early");
                }
                ++this.phase;
                return false;
            }
            if (this.phase == n3 + 2) {
                this.wait = new Lines(this.victory);
                return false;
            }
            if (!this.leader) {
                NiemThoC3Runtime.finish(scene, this.scene, this.room, this.group, "gym trainer victory actor=" + this.actorId);
                return true;
            }
            if (this.phase == n3 + 3) {
                boolean bl = scene.session.progression.badges.grant(4);
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceBadgeAward(scene, 4, "H\u00f2a Phong Ch\u01b0\u01a1ng: T\u0103ng thu\u1ed9c t\u00ednh c\u01b0\u1eddng h\u00f3a ph\u00f2ng ng\u1ef1 c\u1ee7a t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt.");
                scene.session.story.trace().add("PORTED source scene9 room2 group1 op53 [4,0] badgeGranted=" + bl);
                this.wait = new WaitForPanelClosed();
                return false;
            }
            scene.session.story.eventState.op14CompleteEvent(4, 0, 1);
            scene.session.story.eventState.op14CompleteEvent(4, 5, 14);
            NiemThoC3Runtime.finish(scene, 9, 2, 1, "leader victory badge4 op23 scene4:0:1 and scene4:5:14");
            return true;
        }
    }

    private static final class GymHoleFall
    implements Blocking {
        private final int actorId;
        private final int approachDirection;
        private int tick;
        private int startX;
        private int startY;
        private boolean started;

        private GymHoleFall(int n, int n2) {
            this.actorId = n;
            this.approachDirection = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor;
            scene.clearInputForManualCheckpoint();
            Actor actor2 = actor = this.actorId >= 0 && this.actorId < scene.actors.length ? scene.actors[this.actorId] : null;
            if (actor == null || actor.sourceKind != 0 || actor.variant != 16) {
                throw new IllegalStateException("Missing source behavior16 gym hole actor=" + this.actorId);
            }
            if (!this.started) {
                this.started = true;
                this.startX = scene.player.x;
                this.startY = scene.player.y;
                scene.player.direction = this.approachDirection;
                scene.player.appliedMode = Integer.MIN_VALUE;
                scene.player.anim.setAnimation(GymHoleFall.sourceFallFrame(0), (byte)-1, false);
                GymHoleFall.traceFall(scene, "start actor=" + this.actorId + " start=[" + this.startX + "," + this.startY + "] hole=[" + actor.x + "," + actor.y + "] direction=" + this.approachDirection);
            }
            if (this.tick < 16) {
                GymHoleFall.stepSourceFallTowardHole(scene.player, actor, this.startX, this.startY, this.approachDirection);
                byte by = GymHoleFall.sourceFallFrame(this.tick);
                int n = GymHoleFall.sourceFallDirection(this.tick);
                scene.player.anim.setAnimation(by, (byte)-1, false);
                scene.player.anim.setCursorClamped(scene.player.anim.cursorAtElapsedTick(this.tick));
                scene.player.direction = n;
                GymHoleFall.syncPlayerAfterSourceFallStep(scene);
                GymHoleFall.traceFall(scene, "tick actor=" + this.actorId + " tick=" + this.tick + " frame=" + by + " dir=" + n + " cell=" + scene.player.anim.currentCellId() + " player=[" + scene.player.x + "," + scene.player.y + "]");
                ++this.tick;
                return false;
            }
            scene.loadWorldRoom(9, 3, 112, 256);
            scene.setPlayerPositionApprox(112, 256);
            scene.player.direction = this.approachDirection;
            scene.player.appliedMode = Integer.MIN_VALUE;
            scene.player.applyMode(0);
            scene.session.world.nextWorldF = -1;
            scene.session.world.nextWorldG = -1;
            scene.session.world.nextWorldActor = -1;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            GymHoleFall.traceFall(scene, "complete actor=" + this.actorId + " ticks=" + this.tick + " target=[9,3,112,256]");
            return true;
        }

        private static void stepSourceFallTowardHole(Actor actor, Actor actor2, int n, int n2, int n3) {
            int n4 = actor2.x;
            int n5 = actor2.y - 16;
            if (n3 == 1 || n3 == 3) {
                if (n3 == 3 && actor.x > n4) {
                    GymHoleFall.step(actor, 3);
                } else if (n3 == 1 && actor.x < n4) {
                    GymHoleFall.step(actor, 1);
                }
                GymHoleFall.alignVerticalFromSourceStart(actor, n2, n5);
                return;
            }
            if (n3 == 2 && actor.y > n5) {
                GymHoleFall.step(actor, 2);
            } else if (n3 == 0 && actor.y < n5) {
                GymHoleFall.step(actor, 0);
            }
            GymHoleFall.alignHorizontalFromSourceStart(actor, n, n4);
        }

        private static void alignVerticalFromSourceStart(Actor actor, int n, int n2) {
            if (n > n2) {
                if (actor.y <= n2) {
                    actor.y = n2;
                } else {
                    GymHoleFall.step(actor, 2);
                }
            } else if (n < n2) {
                if (actor.y >= n2) {
                    actor.y = n2;
                } else {
                    GymHoleFall.step(actor, 0);
                }
            }
        }

        private static void alignHorizontalFromSourceStart(Actor actor, int n, int n2) {
            if (n > n2) {
                if (actor.x <= n2) {
                    actor.x = n2;
                } else {
                    GymHoleFall.step(actor, 3);
                }
            } else if (n < n2) {
                if (actor.x >= n2) {
                    actor.x = n2;
                } else {
                    GymHoleFall.step(actor, 1);
                }
            }
        }

        private static void step(Actor actor, int n) {
            switch (n) {
                case 3: {
                    actor.x -= 4;
                    break;
                }
                case 1: {
                    actor.x += 4;
                    break;
                }
                case 2: {
                    actor.y -= 4;
                    break;
                }
                case 0: {
                    actor.y += 4;
                    break;
                }
            }
        }

        private static byte sourceFallFrame(int n) {
            int n2 = Math.floorMod(n, 4);
            return (byte)(n2 == 3 ? 1 : n2);
        }

        private static int sourceFallDirection(int n) {
            return Math.floorMod(n, 4);
        }

        private static void syncPlayerAfterSourceFallStep(VqsvGameRuntime.Scene scene) {
            scene.session.world.playerX = scene.player.x;
            scene.session.world.playerY = scene.player.y;
            scene.setCameraCenter(scene.player.x, scene.player.y);
        }

        private static void traceFall(VqsvGameRuntime.Scene scene, String string) {
            String string2 = "PORTED source scene9 room2 behavior16 fall " + string;
            scene.session.story.trace().add(string2);
        }
    }

    private static final class NoticeGroup
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final NiemThoC3StoryData.Line line;
        private Blocking wait;

        private NoticeGroup(int n, int n2, int n3, NiemThoC3StoryData.Line line) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.line = line;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.wait == null) {
                NiemThoC3Runtime.show(scene, this.line);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (!this.wait.tick(scene)) {
                return false;
            }
            NiemThoC3Runtime.finish(scene, this.scene, this.room, this.group, "source rect notice");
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
            if (!actor.consumeCycleComplete() && !actor.anim.isOnLastFrame() && this.waited++ <= 45) {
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
            if (this.remaining-- <= 0) {
                actor.applyMode(0);
                return true;
            }
            actor.direction = this.direction;
            actor.step(this.speed);
            return false;
        }
    }

    private static final class Delay
    implements Blocking {
        private final int ticks;
        private int elapsed;

        private Delay(int n) {
            this.ticks = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return ++this.elapsed >= this.ticks;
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
        private final NiemThoC3StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(NiemThoC3StoryData.Line ... lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(NiemThoC3StoryData.Line[] lineArray, int n, int n2) {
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
            NiemThoC3Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

