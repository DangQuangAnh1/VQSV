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
import vqsv.game.PhoenixC3StoryData;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceWorldObstacleRuntime;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class PhoenixC3Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int[][] GYM_VORTEX_ROUTES = new int[][]{{0, 5}, {1, 6}, {2, 7}, {3, 9}, {4, 6}, {5, 0}, {6, 4}, {7, 2}, {9, 3}};
    private static final VqsvSourceNpcDispatchFlow.Entry TEMPLE_CAPTAIN = VqsvSourceNpcDispatchFlow.wharfService(2, 0, "Thuy\u1ec1n tr\u01b0\u1edfng", "Mu\u1ed1n l\u00ean thuy\u1ec1n \u0111i \u0111\u00e2u?", 4);
    private static final VqsvSourceNpcDispatchFlow.Entry[] WHARF_GUARDS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(3, 125, "Binh l\u00ednh H\u1eafc Long", "Ng\u01b0\u01a1i t\u1ef1 ti\u1ec7n x\u00f4ng v\u00e0o th\u1ea7n \u0111i\u1ec7n th\u1ebf l\u00e0 ph\u1ec9 b\u00e1ng th\u1ea7n th\u00e1nh!"), VqsvSourceNpcDispatchFlow.ordinary(4, 125, "Binh l\u00ednh H\u1eafc Long", "Ng\u01b0\u01a1i t\u1ef1 ti\u1ec7n x\u00f4ng v\u00e0o th\u1ea7n \u0111i\u1ec7n th\u1ebf l\u00e0 ph\u1ec9 b\u00e1ng th\u1ea7n th\u00e1nh!")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] GYM_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(11, 125, "H\u1eafc Long Qu\u00e1n Ch\u1ee7", "Ng\u01b0\u01a1i t\u1ef1 ti\u1ec7n x\u00f4ng v\u00e0o th\u1ea7n \u0111i\u1ec7n th\u1ebf l\u00e0 ph\u1ec9 b\u00e1ng th\u1ea7n th\u00e1nh!"), VqsvSourceNpcDispatchFlow.ordinary(12, 125, "Gaelle", "Ng\u01b0\u01a1i t\u1ef1 ti\u1ec7n x\u00f4ng v\u00e0o th\u1ea7n \u0111i\u1ec7n th\u1ebf l\u00e0 ph\u1ec9 b\u00e1ng th\u1ea7n th\u00e1nh!"), VqsvSourceNpcDispatchFlow.ordinary(13, 125, "Abe", "Ng\u01b0\u01a1i t\u1ef1 ti\u1ec7n x\u00f4ng v\u00e0o th\u1ea7n \u0111i\u1ec7n th\u1ebf l\u00e0 ph\u1ec9 b\u00e1ng th\u1ea7n th\u00e1nh!")};
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean group0Latched;
    private boolean group1Latched;
    private boolean group2Latched;
    private boolean templeStoryLatched;
    private boolean templeGateLatched;

    PhoenixC3Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 6 && (n2 == 0 || n2 == 1) || n == 9 && n2 == 6;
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
            this.clearLatches();
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            PhoenixC3Runtime.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-phc-c3");
            scene.session.story.trace().add("PORTED source PHC-C3 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                PhoenixC3Runtime.reconcileRoomEntry(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 6 && n2 == 0) {
            return this.tickTempleWharf(scene);
        }
        if (n == 9) {
            return this.tickGym(scene);
        }
        return this.tickTemple(scene);
    }

    private boolean tickTempleWharf(VqsvGameRuntime.Scene scene) {
        if (PhoenixC3Runtime.tryTransition(scene, 0, 0, 9, 6, 8)) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(80, 176, 64, 16);
        if (!bl) {
            this.group0Latched = false;
        }
        if (!this.group0Latched && bl && PhoenixC3Runtime.complete(scene, 1, 0, 10) && !PhoenixC3Runtime.complete(scene, 6, 0, 0) && scene.session.story.mainTaskProgress == 31) {
            this.group0Latched = true;
            scene.stopPlayerForSourceEvent();
            this.event = new WharfGuardBattle();
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, TEMPLE_CAPTAIN);
        if (blocking == null) {
            blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, WHARF_GUARDS);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return PhoenixC3Runtime.tryTransition(scene, 0, 0, 9, 6, 8);
    }

    private boolean tickGym(VqsvGameRuntime.Scene scene) {
        if (this.tryGymTransitions(scene)) {
            return false;
        }
        this.group0Latched = this.updateGymRect(scene, this.group0Latched, 112, 320, 48, 16, 0, 13, PhoenixC3StoryData.GYM_ABE, VqsvBattleEventDescriptor.SCENE9_ROOM6_GROUP0_ABE, false);
        if (this.event != null) {
            return false;
        }
        if (PhoenixC3Runtime.complete(scene, 9, 6, 0)) {
            this.group1Latched = this.updateGymRect(scene, this.group1Latched, 120, 160, 32, 64, 1, 12, PhoenixC3StoryData.GYM_GAELLE, VqsvBattleEventDescriptor.SCENE9_ROOM6_GROUP1_GAELLE, false);
        }
        if (this.event != null) {
            return false;
        }
        if (PhoenixC3Runtime.complete(scene, 9, 6, 0) && PhoenixC3Runtime.complete(scene, 9, 6, 1) && scene.session.story.mainTaskProgress == 31) {
            this.group2Latched = this.updateGymRect(scene, this.group2Latched, 80, 48, 96, 16, 2, 11, PhoenixC3StoryData.GYM_LEADER, VqsvBattleEventDescriptor.SCENE9_ROOM6_GROUP2_LEADER, true);
        }
        if (this.event != null) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, GYM_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        this.tryGymTransitions(scene);
        return false;
    }

    private boolean tickTemple(VqsvGameRuntime.Scene scene) {
        if (PhoenixC3Runtime.tryTransition(scene, 0, 2, 9, 6, 10) || PhoenixC3Runtime.tryTransition(scene, 1, 0, 7, 0, 17)) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(144, 386, 32, 16);
        if (!bl) {
            this.templeStoryLatched = false;
        }
        if (!this.templeStoryLatched && bl && PhoenixC3Runtime.complete(scene, 9, 6, 2) && !PhoenixC3Runtime.complete(scene, 6, 1, 0) && scene.session.story.mainTaskProgress == 31) {
            this.templeStoryLatched = true;
            scene.stopPlayerForSourceEvent();
            this.event = new TempleHandoff();
            return false;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(128, 128, 64, 16);
        if (!bl2) {
            this.templeGateLatched = false;
        }
        if (!this.templeGateLatched && bl2 && !PhoenixC3Runtime.heavenReturnPortalOpen(scene)) {
            this.templeGateLatched = true;
            scene.stopPlayerForSourceEvent();
            this.event = new TempleGateBarrier();
            return false;
        }
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 17, 2, 12);
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 18, 2, 11);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (VqsvSourceWorldObstacleRuntime.tick(scene)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return PhoenixC3Runtime.tryTransition(scene, 0, 2, 9, 6, 10) || PhoenixC3Runtime.tryTransition(scene, 1, 0, 7, 0, 17);
    }

    private boolean updateGymRect(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, int n5, int n6, PhoenixC3StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl2) {
        boolean bl3 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl3) {
            bl = false;
        }
        if (!bl && bl3 && !PhoenixC3Runtime.complete(scene, 9, 6, n5)) {
            scene.stopPlayerForSourceEvent();
            this.event = new GymBattle(n5, n6, lineArray, vqsvBattleEventDescriptor, bl2);
            return true;
        }
        return bl;
    }

    private boolean tryGymTransitions(VqsvGameRuntime.Scene scene) {
        if (this.tryGymVortexTransition(scene)) {
            return true;
        }
        return PhoenixC3Runtime.tryTransition(scene, 8, 2, 6, 0, 0) || PhoenixC3Runtime.tryTransition(scene, 10, 0, 6, 1, 0);
    }

    private boolean tryGymVortexTransition(VqsvGameRuntime.Scene scene) {
        for (int[] nArray : GYM_VORTEX_ROUTES) {
            int n = nArray[0];
            if (PhoenixC3Runtime.gymVortexArrivalLatched(scene, n) || !scene.playerIntersectsSourceTransitionMask(n)) continue;
            Actor actor = PhoenixC3Runtime.sourceGymVortex(scene, n);
            int n2 = nArray[1];
            PhoenixC3Runtime.sourceGymVortex(scene, n2);
            this.event = new GymVortexTravel(n, n2, actor.direction);
            this.event.tick(scene);
            return true;
        }
        return false;
    }

    private static boolean gymVortexArrivalLatched(VqsvGameRuntime.Scene scene, int n) {
        if (scene.session.world.nextWorldF != 9 || scene.session.world.nextWorldG != 6 || scene.session.world.nextWorldActor != n) {
            return false;
        }
        if (scene.playerIntersectsSourceTransitionMask(n)) {
            return true;
        }
        scene.session.world.nextWorldF = -1;
        scene.session.world.nextWorldG = -1;
        scene.session.world.nextWorldActor = -1;
        scene.session.story.trace().add("PORTED source gym vortex arrival latch released actor=" + n);
        return false;
    }

    private static Actor sourceGymVortex(VqsvGameRuntime.Scene scene, int n) {
        Actor actor;
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (actor == null || actor.sourceKind != 1 || actor.spriteIndex != 320 || actor.variant != 4) {
            throw new IllegalStateException("Missing source scene9 room6 behavior4 vortex actor=" + n);
        }
        return actor;
    }

    static boolean completedActorIsPassable(VqsvGameRuntime.Scene scene, int n) {
        int n2 = scene.session.world.currentSceneId;
        int n3 = scene.session.world.currentRoomIndex;
        if (n2 == 6 && n3 == 0) {
            return n == 4 && PhoenixC3Runtime.complete(scene, 6, 0, 0);
        }
        if (n2 != 9 || n3 != 6) {
            return false;
        }
        if (n == 13) {
            return PhoenixC3Runtime.complete(scene, 9, 6, 0);
        }
        if (n == 12) {
            return PhoenixC3Runtime.complete(scene, 9, 6, 1);
        }
        return n == 11 && PhoenixC3Runtime.complete(scene, 9, 6, 2);
    }

    private void clearLatches() {
        this.group0Latched = false;
        this.group1Latched = false;
        this.group2Latched = false;
        this.templeStoryLatched = false;
        this.templeGateLatched = false;
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 6 && scene.session.world.currentRoomIndex == 1) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 17, 18);
            if (PhoenixC3Runtime.complete(scene, 6, 1, 0)) {
                PhoenixC3Runtime.hide(scene, 19, 0);
                PhoenixC3Runtime.hide(scene, 20, 0);
            } else {
                PhoenixC3Runtime.hide(scene, 20, 0);
            }
        }
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    static boolean heavenReturnPortalOpen(VqsvGameRuntime.Scene scene) {
        return PhoenixC3Runtime.complete(scene, 6, 1, 1) || scene.session.story.mainTaskProgress >= 33;
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.session.story.trace().add("PORTED source scene" + n + " room" + n2 + " group" + n3 + " op14 " + string);
    }

    private static void show(VqsvGameRuntime.Scene scene, PhoenixC3StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
    }

    private static void reveal(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        scene.actors[n].visible = true;
        scene.actors[n].applyMode(n2);
        scene.actors[n].direction = n3;
    }

    private static void hide(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        scene.actors[n].visible = false;
        scene.actors[n].applyMode(n2);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static final class WharfGuardBattle
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private WharfGuardBattle() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            boolean bl;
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
                this.wait = new Lines(PhoenixC3StoryData.WHARF_GUARD);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE6_ROOM0_GROUP0_GUARD.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "phc-c3-wharf-guard");
                    this.battle = PhoenixC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "phc-c3-wharf-guard");
                ++this.phase;
                return false;
            }
            VqsvBattleEventDescriptor.SCENE6_ROOM0_GROUP0_GUARD.consumeOp47(scene);
            VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE6_ROOM0_GROUP0_GUARD;
            boolean bl2 = bl = scene.battleResultIndex >= 0 && scene.battleResultIndex < vqsvBattleEventDescriptor.op47BranchTargets.length && vqsvBattleEventDescriptor.op47BranchTargets[scene.battleResultIndex] == vqsvBattleEventDescriptor.op47BranchTargets[0];
            if (bl) {
                PhoenixC3Runtime.finish(scene, 6, 0, 0, "guard op47 branch reaches op14");
            } else {
                VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 2, 16);
                scene.session.story.trace().add("PORTED source PHC-C3 wharf guard non-victory result=" + scene.battleResultIndex + " group remains incomplete");
            }
            return true;
        }
    }

    private static final class TempleHandoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private TempleHandoff() {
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
                    this.wait = scene.op9SourceEffect("PHC-C3 temple handoff fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    scene.setPlayerPositionApprox(160, 386);
                    scene.player.applyMode(0);
                    scene.player.direction = 2;
                    PhoenixC3Runtime.reveal(scene, 20, 1, 2);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("PHC-C3 temple handoff fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    this.wait = new Lines(PhoenixC3StoryData.TEMPLE_HANDOFF, 0, 1);
                    return false;
                }
                case 4: {
                    PhoenixC3Runtime.hide(scene, 19, 0);
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Lines(PhoenixC3StoryData.TEMPLE_HANDOFF, 1, 2);
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(1, 20, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 8: {
                    PhoenixC3Runtime.reveal(scene, 20, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(PhoenixC3StoryData.TEMPLE_HANDOFF, 2, 3);
                    return false;
                }
                case 10: {
                    this.wait = scene.op9SourceEffect("PHC-C3 temple handoff flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 11: {
                    PhoenixC3Runtime.hide(scene, 20, 1);
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 13: {
                    this.wait = new Lines(PhoenixC3StoryData.TEMPLE_HANDOFF, 3, 4);
                    return false;
                }
                case 14: {
                    if (scene.session.story.mainTaskProgress != 31) {
                        throw new IllegalStateException("PHC-C3 task32 expected task31 actual=" + scene.session.story.mainTaskProgress);
                    }
                    scene.sourceSetMainTaskProgress(32, "scene6 room1 group0 op45");
                    scene.text = TextBox.taskTip("\u0110u\u1ed5i t\u1edbi Ni\u00eam Th\u1ed5 Th\u00e0nh [C\u0103n c\u1ee9 Phi Kh\u00f4ng \u0110\u0129nh], ng\u0103n c\u1ea3n Phi Kh\u00f4ng \u0110\u0129nh c\u1ea5t c\u00e1nh.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            PhoenixC3Runtime.finish(scene, 6, 1, 0, "Yafei handoff task31->32");
            return true;
        }
    }

    private static final class TempleGateBarrier
    implements Blocking {
        private int phase;
        private Blocking wait;

        private TempleGateBarrier() {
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
                PhoenixC3Runtime.show(scene, PhoenixC3StoryData.TEMPLE_GATE);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene6 room1 group1 op42 retryable gate barrier no completion");
            return true;
        }
    }

    private static final class GymBattle
    implements Blocking {
        private final int group;
        private final int actorId;
        private final PhoenixC3StoryData.Line[] lines;
        private final VqsvBattleEventDescriptor descriptor;
        private final boolean leader;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GymBattle(int n, int n2, PhoenixC3StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl) {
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
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "phc-c3-gym-group" + this.group);
                    this.battle = PhoenixC3Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "phc-c3-gym-group" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (scene.battleResultIndex != 0) {
                    VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 8, 16);
                    scene.session.story.trace().add("PORTED source PHC-C3 gym op42 retry group=" + this.group + " result=" + scene.battleResultIndex + " no completion/reward");
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(this.lines, 1, 2);
                return false;
            }
            if (!this.leader) {
                PhoenixC3Runtime.finish(scene, 9, 6, this.group, "trainer victory actor=" + this.actorId);
                return true;
            }
            if (this.phase == 4) {
                boolean bl = scene.session.progression.badges.grant(6);
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceBadgeAward(scene, 6, "L\u00f4i \u0110i\u1ec7n Ch\u01b0\u01a1ng: Mang theo t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt c\u00f4ng k\u00edch c\u00f3 thu\u1ed9c t\u00ednh c\u01b0\u1eddng h\u00f3a.");
                scene.session.story.trace().add("PORTED source scene9 room6 group2 op53 [6,0] badgeGranted=" + bl);
                this.wait = new WaitForPanelClosed();
                return false;
            }
            PhoenixC3Runtime.finish(scene, 9, 6, 2, "leader victory badge6");
            return true;
        }
    }

    private static final class GymVortexTravel
    implements Blocking {
        private static final int SOURCE_SPIN_TICKS = 16;
        private final int sourceActorId;
        private final int targetActorId;
        private final int sourceDirection;
        private int enterTick;
        private int exitCounter = 16;
        private int phase;

        private GymVortexTravel(int n, int n2, int n3) {
            this.sourceActorId = n;
            this.targetActorId = n2;
            this.sourceDirection = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.clearInputForManualCheckpoint();
            Actor actor = PhoenixC3Runtime.sourceGymVortex(scene, this.sourceActorId);
            Actor actor2 = PhoenixC3Runtime.sourceGymVortex(scene, this.targetActorId);
            if (this.phase == 0) {
                if (this.enterTick == 0) {
                    GymVortexTravel.setPlayerExact(scene, actor.x, actor.y);
                    scene.session.story.trace().add("PORTED source game.j state9 gym vortex enter actor=" + this.sourceActorId + " targetActor=" + this.targetActorId + " player=[" + scene.player.x + "," + scene.player.y + "]");
                }
                if (this.enterTick < 16) {
                    GymVortexTravel.applySourceSpinFrame(scene, this.enterTick);
                    ++this.enterTick;
                    return false;
                }
                GymVortexTravel.placePlayerAtTargetWithoutCameraJump(scene, actor2);
                scene.moveCameraToward(scene.player.x, scene.player.y, 8);
                this.phase = 1;
                scene.session.story.trace().add("PORTED source game.j state9->10 gym vortex relocate targetActor=" + this.targetActorId + " player=[" + scene.player.x + "," + scene.player.y + "]");
                return false;
            }
            if (this.exitCounter > 0) {
                GymVortexTravel.applySourceSpinFrame(scene, Math.floorMod(this.exitCounter, 4));
                scene.moveCameraToward(scene.player.x, scene.player.y, 8);
                --this.exitCounter;
                return false;
            }
            scene.player.direction = actor2.direction;
            scene.player.appliedMode = Integer.MIN_VALUE;
            scene.player.applyMode(0);
            scene.session.world.playerX = scene.player.x;
            scene.session.world.playerY = scene.player.y;
            scene.markWorldTransition(9, 6, this.targetActorId);
            scene.session.story.trace().add("PORTED source game.j state10 gym vortex complete sourceActor=" + this.sourceActorId + " targetActor=" + this.targetActorId + " direction=" + this.sourceDirection);
            return true;
        }

        private static void setPlayerExact(VqsvGameRuntime.Scene scene, int n, int n2) {
            scene.player.x = n;
            scene.player.y = n2;
            scene.session.world.playerX = n;
            scene.session.world.playerY = n2;
            scene.player.visible = true;
            scene.setCameraCenter(n, n2);
        }

        private static void placePlayerAtTargetWithoutCameraJump(VqsvGameRuntime.Scene scene, Actor actor) {
            int n = actor.x - Math.floorMod(actor.x, 16);
            int n2 = actor.y - Math.floorMod(actor.y, 16);
            int[] nArray = VqsvFreeWorldRuntime.clampPlayerToMapBounds(scene, n, n2);
            scene.player.x = nArray[0];
            scene.player.y = nArray[1];
            scene.session.world.playerX = nArray[0];
            scene.session.world.playerY = nArray[1];
            scene.player.direction = actor.direction;
            scene.player.visible = true;
        }

        private static void applySourceSpinFrame(VqsvGameRuntime.Scene scene, int n) {
            int n2 = Math.floorMod(n, 4);
            int n3 = n2 == 3 ? 1 : n2;
            scene.player.direction = n2;
            scene.player.appliedMode = Integer.MIN_VALUE;
            scene.player.anim.setAnimation((byte)n3, (byte)-1, false);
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

    private static final class Delay
    implements Blocking {
        private int ticks;

        private Delay(int n) {
            this.ticks = Math.max(0, n);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return --this.ticks <= 0;
        }
    }

    private static final class Lines
    implements Blocking {
        private final PhoenixC3StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(PhoenixC3StoryData.Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(PhoenixC3StoryData.Line[] lineArray, int n, int n2) {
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
            PhoenixC3Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

