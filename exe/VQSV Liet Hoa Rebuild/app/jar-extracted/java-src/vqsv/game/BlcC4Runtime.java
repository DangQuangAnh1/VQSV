/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.BlcC4StoryData;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSceneView;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.XhtC4Runtime;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class BlcC4Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int[][] GYM_RECTS = new int[][]{{96, 304, 16, 48}, {0, 32, 64, 16}, {225, 17, 16, 64}, {227, 225, 48, 16}, {80, 192, 96, 16}};
    private static final int[] GYM_ACTORS = new int[]{10, 8, 9, 7, 6};
    private static final VqsvBattleEventDescriptor[] GYM_BATTLES = new VqsvBattleEventDescriptor[]{VqsvBattleEventDescriptor.SCENE9_ROOM7_GROUP0_PHI, VqsvBattleEventDescriptor.SCENE9_ROOM7_GROUP1_JOEY, VqsvBattleEventDescriptor.SCENE9_ROOM7_GROUP2_YURI, VqsvBattleEventDescriptor.SCENE9_ROOM7_GROUP3_BURCH, VqsvBattleEventDescriptor.SCENE9_ROOM7_GROUP4_LEADER};
    private Blocking event;
    private final XhtC4Runtime xhtC4;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private final boolean[] gymLatched = new boolean[5];
    private boolean barrierLatched;

    BlcC4Runtime() {
        this(new XhtC4Runtime());
    }

    BlcC4Runtime(XhtC4Runtime xhtC4Runtime) {
        this.xhtC4 = xhtC4Runtime;
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 9 && n2 == 7 || n == 7 && (n2 == 0 || n2 == 1);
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
            BlcC4Runtime.reconcileRoomEntry(scene);
            this.xhtC4.reconcileSharedRoom(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-blc-c4");
            scene.session.story.trace().add("PORTED source BLC-C4 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                BlcC4Runtime.reconcileRoomEntry(scene);
                this.xhtC4.reconcileSharedRoom(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 9) {
            return this.tickGym(scene);
        }
        if (n2 == 1) {
            return this.tickReturnRoute(scene);
        }
        return this.tickTemple(scene);
    }

    private boolean tickGym(VqsvGameRuntime.Scene scene) {
        if (BlcC4Runtime.tryTransition(scene, 5, 2, 7, 2, 5)) {
            return false;
        }
        if (this.tryStartGymBattle(scene)) {
            return false;
        }
        Blocking blocking = BlcC4Runtime.requestedAmbient(scene, BlcC4StoryData.GYM_AMBIENT);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        if (this.tryStartGymBattle(scene)) {
            return false;
        }
        BlcC4Runtime.tryTransition(scene, 5, 2, 7, 2, 5);
        return false;
    }

    private boolean tryStartGymBattle(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.mainTaskProgress != 40) {
            return false;
        }
        for (int i = 0; i < GYM_RECTS.length; ++i) {
            int[] nArray = GYM_RECTS[i];
            boolean bl = scene.playerIntersectsSourceRect(nArray[0], nArray[1], nArray[2], nArray[3]);
            if (!bl) {
                this.gymLatched[i] = false;
            }
            if (BlcC4Runtime.complete(scene, 9, 7, i) || !BlcC4Runtime.previousGymGroupsComplete(scene, i) || this.gymLatched[i] || !bl) continue;
            this.gymLatched[i] = true;
            this.start(scene, new GymBattle(i, GYM_ACTORS[i], GYM_BATTLES[i]));
            return true;
        }
        return false;
    }

    private boolean tickReturnRoute(VqsvGameRuntime.Scene scene) {
        BlcC4Runtime.reconcileReturnPrerequisite(scene);
        if (this.tryReturnTransition(scene)) {
            return false;
        }
        if (this.tickReturnBarrier(scene)) {
            return false;
        }
        Blocking blocking = BlcC4Runtime.requestedAmbient(scene, BlcC4StoryData.RETURN_AMBIENT);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        if (this.tickReturnBarrier(scene)) {
            return false;
        }
        this.tryReturnTransition(scene);
        return false;
    }

    private boolean tickTemple(VqsvGameRuntime.Scene scene) {
        if (this.tryStartReturnRitual(scene)) {
            return false;
        }
        if (this.xhtC4.tryHandleTemple(scene)) {
            return false;
        }
        if (this.tryTempleTransition(scene)) {
            return false;
        }
        if (scene.actorActivationRequested(19)) {
            this.event = new VqsvSourceNpcDialogueFlow(19, 22, "Tomas", "Ta s\u1ebd l\u1ea1i \u0111\u1ee3i c\u1eadu.");
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        this.tryTempleTransition(scene);
        return false;
    }

    private boolean tryStartReturnRitual(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.actorActivationRequested(19);
        if (!BlcC4Runtime.complete(scene, 9, 7, 4) || BlcC4Runtime.complete(scene, 7, 0, 0) || !bl) {
            return false;
        }
        this.start(scene, new ReturnRitual());
        scene.session.story.trace().add("PORTED source BLC-C4 7:0:g0 op86 [9,7,4] -> op56 tableau -> op16 actor19 activation");
        return true;
    }

    private boolean tryReturnTransition(VqsvGameRuntime.Scene scene) {
        if (BlcC4Runtime.tryTransition(scene, 5, 0, 7, 2, 8)) {
            return true;
        }
        return BlcC4Runtime.complete(scene, 7, 1, 1) && BlcC4Runtime.tryTransition(scene, 4, 2, 7, 0, 18);
    }

    private boolean tryTempleTransition(VqsvGameRuntime.Scene scene) {
        if (BlcC4Runtime.tryTransition(scene, 18, 0, 7, 1, 4)) {
            return true;
        }
        return BlcC4Runtime.complete(scene, 7, 0, 0) && BlcC4Runtime.tryTransition(scene, 17, 2, 6, 1, 1);
    }

    private boolean tickReturnBarrier(VqsvGameRuntime.Scene scene) {
        if (BlcC4Runtime.complete(scene, 7, 1, 1)) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(96, 288, 64, 32);
        if (!bl) {
            this.barrierLatched = false;
        }
        if (!this.barrierLatched && bl) {
            this.barrierLatched = true;
            this.start(scene, new PushbackBarrier());
            return true;
        }
        return false;
    }

    private static Blocking requestedAmbient(VqsvGameRuntime.Scene scene, BlcC4StoryData.Ambient[] ambientArray) {
        for (BlcC4StoryData.Ambient ambient : ambientArray) {
            Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, VqsvSourceNpcDispatchFlow.ordinary(ambient.actorId, BlcC4Runtime.ambientDialogueRow(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, ambient.actorId), ambient.speaker, ambient.text));
            if (blocking == null) continue;
            return blocking;
        }
        return null;
    }

    private static int ambientDialogueRow(int n, int n2, int n3) {
        if (n == 9 && n2 == 7) {
            if (n3 == 6) {
                return 58;
            }
            if (n3 == 7) {
                return 54;
            }
            if (n3 == 8) {
                return 50;
            }
            if (n3 == 9) {
                return 55;
            }
            if (n3 == 10) {
                return 74;
            }
        } else if (n == 7 && n2 == 1) {
            if (n3 == 6) {
                return 138;
            }
            if (n3 == 7) {
                return 139;
            }
        }
        throw new IllegalArgumentException("Unsupported BLC-C4 ambient NPC room=[" + n + "," + n2 + "] actor=" + n3);
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
    }

    private void clearLatches() {
        for (int i = 0; i < this.gymLatched.length; ++i) {
            this.gymLatched[i] = false;
        }
        this.barrierLatched = false;
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 7 && scene.session.world.currentRoomIndex == 1) {
            BlcC4Runtime.reconcileReturnPrerequisite(scene);
        }
        if (scene.session.world.currentSceneId == 7 && scene.session.world.currentRoomIndex == 0 && BlcC4Runtime.complete(scene, 7, 0, 0)) {
            BlcC4Runtime.revealRitualActors(scene);
        }
    }

    private static void reconcileReturnPrerequisite(VqsvGameRuntime.Scene scene) {
        if (!BlcC4Runtime.complete(scene, 9, 7, 4)) {
            return;
        }
        if (!BlcC4Runtime.complete(scene, 7, 1, 1)) {
            scene.session.story.eventState.op23MarkEventComplete(7, 1, 1);
            scene.session.story.trace().add("PORTED source scene7 room1 group0 op23 completes barrier group1");
        }
        if (!BlcC4Runtime.complete(scene, 7, 1, 0)) {
            BlcC4Runtime.finish(scene, 7, 1, 0, "op15 scene9 room7 group4 prerequisite");
        }
    }

    private static void revealRitualActors(VqsvGameRuntime.Scene scene) {
        scene.op56ActorVisibility(0, new int[]{19, 20, 21, 22, 23, 24}, new int[]{0, 0, 0, 0, 0, 0});
    }

    private static boolean previousGymGroupsComplete(VqsvGameRuntime.Scene scene, int n) {
        for (int i = 0; i < n; ++i) {
            if (BlcC4Runtime.complete(scene, 9, 7, i)) continue;
            return false;
        }
        return true;
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source BLC-C4 event=[" + n + "," + n2 + "," + n3 + "] op14 " + string);
    }

    static boolean completedTrainerIsPassable(VqsvGameRuntime.Scene scene, int n) {
        if (scene.session.world.currentSceneId != 9 || scene.session.world.currentRoomIndex != 7) {
            return false;
        }
        for (int i = 0; i < GYM_ACTORS.length; ++i) {
            if (n != GYM_ACTORS[i] || !BlcC4Runtime.complete(scene, 9, 7, i)) continue;
            return true;
        }
        return false;
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void show(VqsvGameRuntime.Scene scene, BlcC4StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static final class GymBattle
    implements Blocking {
        private final int group;
        private final int actorId;
        private final VqsvBattleEventDescriptor descriptor;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GymBattle(int n, int n2, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
            this.group = n;
            this.actorId = n2;
            this.descriptor = vqsvBattleEventDescriptor;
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
                this.wait = new Lines(BlcC4StoryData.GYM_LINES[this.group], 0, 1);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "blc-c4-gym-group" + this.group);
                    this.battle = BlcC4Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "blc-c4-gym-group" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (scene.battleResultIndex != 0) {
                    VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 5, 16);
                    scene.session.story.trace().add("PORTED source BLC-C4 gym op42 retry group=" + this.group + " actor=" + this.actorId + " result=" + scene.battleResultIndex + " no completion/reward");
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(BlcC4StoryData.GYM_LINES[this.group], 1, 2);
                return false;
            }
            if (this.group < 4) {
                BlcC4Runtime.finish(scene, 9, 7, this.group, "ordered gym trainer actor=" + this.actorId);
                return true;
            }
            if (this.phase == 4) {
                boolean bl = scene.session.progression.badges.grant(5);
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceBadgeAward(scene, 5, "U Linh Ch\u01b0\u01a1ng: c\u00f3 th\u1ec3 d\u00f9ng th\u1ea7n ch\u00fa l\u00e0m cho h\u1ea1t gi\u1ed1ng sinh tr\u01b0\u1edfng (Nh\u1ea5n n\u00fat 5).");
                scene.session.story.trace().add("PORTED source scene9 room7 group4 op53 [5,0] badgeGranted=" + bl);
                this.wait = new WaitForPanelClosed();
                return false;
            }
            if (this.phase == 5) {
                scene.sourceSetMainTaskProgress(41, "BLC-C4 scene9 room7 group4 op45");
                this.wait = new Tip("\u0110\u1ebfn [B\u1ea1ch Long Th\u00e1nh \u0110i\u1ec7n] g\u1eb7p Tomas \u0111\u1ec3 xem h\u01b0\u1edbng quay l\u1ea1i \u0110\u1ecba Gi\u1edbi.");
                return false;
            }
            BlcC4Runtime.finish(scene, 9, 7, 4, "gym leader badge5 task41");
            return true;
        }
    }

    private static final class ReturnRitual
    implements Blocking {
        private int phase;
        private Blocking wait;

        private ReturnRitual() {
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
                    BlcC4Runtime.revealRitualActors(scene);
                    scene.session.world.worldEventActor = 19;
                    scene.session.world.battleEventActor = 19;
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new Lines(BlcC4StoryData.RITUAL, 0, 5);
                    return false;
                }
                case 2: {
                    this.wait = new Tip("V\u1ecb th\u1ea7n c\u1ee7a b\u1ea7u tr\u1eddi nh\u1eafm m\u1eaft, khu\u00f4n m\u1eb7t \u00f4n h\u00f2a y\u00ean t\u0129nh. Ng\u00e0i c\u1ea5t ti\u1ebfng, \u00e2m thanh nh\u01b0 ti\u1ebfng \u0111\u00e0n h\u1ea1c ng\u00e2n l\u00ean.");
                    return false;
                }
                case 3: {
                    this.wait = new Tip("Tomas ch\u1eadm r\u00e3i m\u1edf m\u1eaft ra.");
                    return false;
                }
                case 4: {
                    this.wait = new CameraMove(17, false, 8);
                    return false;
                }
                case 5: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 6: {
                    this.wait = new CameraMove(-1, true, 8);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BlcC4StoryData.RITUAL, 5, 7);
                    return false;
                }
                case 8: {
                    this.wait = new Tip("Tomas n\u1edf n\u1ee5 c\u01b0\u1eddi nh\u1eb9.");
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BlcC4StoryData.RITUAL, 7, 10);
                    return false;
                }
                case 10: {
                    scene.session.story.eventState.op23MarkEventComplete(6, 1, 1);
                    ++this.phase;
                    return false;
                }
                case 11: {
                    scene.sourceSetMainTaskProgress(42, "BLC-C4 scene7 room0 group0 op45");
                    this.wait = new Tip("\u0110i ph\u00eda b\u1eafc Nguy\u00ean M\u1ed9c Th\u00e0nh [Nguy\u00ean M\u1ed9c Qu\u1eb7ng M\u1ecf] t\u00ecm ki\u1ebfm Linh Quang L\u1ed9c.");
                    return false;
                }
            }
            BlcC4Runtime.finish(scene, 7, 0, 0, "return ritual marks 6:1:g1 and task42");
            return true;
        }
    }

    private static final class PushbackBarrier
    implements Blocking {
        private int phase;
        private Blocking wait;

        private PushbackBarrier() {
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
                this.wait = new Lines(new BlcC4StoryData.Line("Neil", "M\u1ed9t l\u1ef1c l\u01b0\u1ee3ng ng\u0103n c\u1ea3n \u0111\u00e3 tr\u1edf l\u1ea1i.", 0, 0));
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(2, 4, 4);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            scene.session.story.trace().add("PORTED source scene7 room1 group1 op42 barrier repeatable");
            return true;
        }
    }

    private static final class CameraMove
    implements Blocking {
        private final int actorId;
        private final boolean player;
        private final int speed;

        private CameraMove(int n, boolean bl, int n2) {
            this.actorId = n;
            this.player = bl;
            this.speed = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            int n = this.player ? scene.player.x : scene.actors[this.actorId].x;
            int n2 = this.player ? scene.player.y : scene.actors[this.actorId].y;
            VqsvSceneView.moveCameraToward(scene, n, n2, this.speed);
            return VqsvSceneView.cameraCenteredOn(scene, n, n2);
        }
    }

    private static final class Delay
    implements Blocking {
        private int ticks;

        private Delay(int n) {
            this.ticks = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return this.ticks-- <= 0;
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
        private final BlcC4StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(BlcC4StoryData.Line line) {
            this(new BlcC4StoryData.Line[]{line});
        }

        private Lines(BlcC4StoryData.Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(BlcC4StoryData.Line[] lineArray, int n, int n2) {
            this.lines = lineArray;
            this.index = n;
            this.end = Math.min(lineArray.length, n2);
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
            if (this.index >= this.end) {
                return true;
            }
            BlcC4Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

