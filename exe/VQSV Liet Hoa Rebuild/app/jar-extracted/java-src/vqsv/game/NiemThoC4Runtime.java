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
import vqsv.game.NiemThoC4StoryData;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.XhtC2Runtime;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NiemThoC4Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry EAST_ONE_NPC = NiemThoC4Runtime.npc(6, 112, "Kewpie", "S\u1ee7ng v\u1eadt b\u1ea3o b\u1ed1i, \u0111\u00e1ng y\u00eau c\u1ee7a ta");
    private static final VqsvSourceNpcDispatchFlow.Entry NORTH_NPC = NiemThoC4Runtime.npc(11, 113, "Hagen", "C\u1ea3 \u0111\u1eddi c\u1ea7u b\u1ea1i m\u00e0 kh\u00f4ng th\u1ec3 ... hix");
    private static final VqsvSourceNpcDispatchFlow.Entry[] DEPARTURE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{NiemThoC4Runtime.npc(13, 83, "Mu", "C\u1ed1 g\u1eafng th\u1ef1c hi\u1ec7n c\u00f4ng vi\u1ec7c g\u00ec \u0111\u00f3 c\u0169ng l\u00e0 m\u1ed9t th\u00fa vui"), NiemThoC4Runtime.npc(16, 0, "Pei Ji", "...")};
    private Blocking event;
    private final XhtC2Runtime xhtC2;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean warningLatched;

    NiemThoC4Runtime() {
        this(new XhtC2Runtime());
    }

    NiemThoC4Runtime(XhtC2Runtime xhtC2Runtime) {
        this.xhtC2 = xhtC2Runtime;
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 4 && n2 >= 9 && n2 <= 12;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.warningLatched = false;
            this.event = null;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            this.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-ntc-c4");
            NiemThoC4Runtime.syncChests(scene);
            scene.session.story.trace().add("PORTED source NTC-C4 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        switch (n2) {
            case 9: {
                return this.tickEastOne(scene);
            }
            case 10: {
                return this.tickEastTwo(scene);
            }
            case 11: {
                return this.tickNorth(scene);
            }
            case 12: {
                return this.tickDepartureCave(scene);
            }
        }
        return false;
    }

    private boolean tickEastOne(VqsvGameRuntime.Scene scene) {
        if (NiemThoC4Runtime.tryTransition(scene, 0, 2, 4, 5, 21) || NiemThoC4Runtime.tryTransition(scene, 1, 0, 4, 11, 0) || NiemThoC4Runtime.tryTransition(scene, 2, 3, 4, 10, 0)) {
            return false;
        }
        if (!NiemThoC4Runtime.complete(scene, 4, 9, 0) && scene.actorActivationRequested(6)) {
            this.start(scene, 6, new RewardBattle(4, 9, 0, NiemThoC4StoryData.KEWPIE_CHALLENGE, VqsvBattleEventDescriptor.SCENE4_ROOM9_GROUP0_KEWPIE, 5, 1));
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, EAST_ONE_NPC);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return NiemThoC4Runtime.tryTransition(scene, 0, 2, 4, 5, 21) || NiemThoC4Runtime.tryTransition(scene, 1, 0, 4, 11, 0) || NiemThoC4Runtime.tryTransition(scene, 2, 3, 4, 10, 0);
    }

    private boolean tickEastTwo(VqsvGameRuntime.Scene scene) {
        return this.xhtC2.tickNiemThoBoundary(scene);
    }

    private boolean tickNorth(VqsvGameRuntime.Scene scene) {
        if (NiemThoC4Runtime.tryTransition(scene, 0, 1, 4, 9, 1)) {
            return false;
        }
        if (!NiemThoC4Runtime.complete(scene, 4, 11, 0)) {
            this.warningLatched = this.warning(scene, this.warningLatched, 0, 65, 48, 16, NiemThoC4StoryData.NORTH_WARNING, "task23 north gate");
            if (this.event != null) {
                return false;
            }
        } else if (NiemThoC4Runtime.tryTransition(scene, 1, 0, 4, 12, 0)) {
            return false;
        }
        if (!NiemThoC4Runtime.complete(scene, 4, 11, 2) && scene.actorActivationRequested(11)) {
            this.start(scene, 11, new RewardBattle(4, 11, 2, NiemThoC4StoryData.HAGEN_CHALLENGE, VqsvBattleEventDescriptor.SCENE4_ROOM11_GROUP2_HAGEN, 2, 1));
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, NORTH_NPC);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        Blocking blocking2 = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 8, 1, 13);
        if (blocking2 == null) {
            blocking2 = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 9, 1, 10);
        }
        if (blocking2 != null) {
            this.event = blocking2;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return NiemThoC4Runtime.tryTransition(scene, 0, 1, 4, 9, 1) || NiemThoC4Runtime.complete(scene, 4, 11, 0) && NiemThoC4Runtime.tryTransition(scene, 1, 0, 4, 12, 0);
    }

    private boolean tickDepartureCave(VqsvGameRuntime.Scene scene) {
        if (NiemThoC4Runtime.tryTransition(scene, 0, 1, 4, 11, 1) || NiemThoC4Runtime.tryTransition(scene, 1, 0, 5, 0, 0)) {
            return false;
        }
        if (!NiemThoC4Runtime.complete(scene, 4, 12, 0) && NiemThoC4Runtime.task10Ready(scene) && scene.actorActivationRequested(13)) {
            this.start(scene, 13, new MuTask10Flow());
            return false;
        }
        if (!NiemThoC4Runtime.complete(scene, 4, 12, 1) && scene.actorActivationRequested(16)) {
            this.start(scene, 16, new RewardBattle(4, 12, 1, NiemThoC4StoryData.PEI_JI_CHALLENGE, VqsvBattleEventDescriptor.SCENE4_ROOM12_GROUP1_PEI_JI, 8, 1));
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, DEPARTURE_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return NiemThoC4Runtime.tryTransition(scene, 0, 1, 4, 11, 1) || NiemThoC4Runtime.tryTransition(scene, 1, 0, 5, 0, 0);
    }

    private void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex == 11 && NiemThoC4Runtime.complete(scene, 4, 8, 0)) {
            boolean bl = false;
            if (!NiemThoC4Runtime.complete(scene, 4, 11, 0)) {
                scene.session.story.eventState.op14CompleteEvent(4, 11, 0);
                bl = true;
            }
            if (!NiemThoC4Runtime.complete(scene, 4, 11, 1)) {
                scene.session.story.eventState.op14CompleteEvent(4, 11, 1);
                bl = true;
            }
            if (bl) {
                scene.session.story.trace().add("PORTED source scene4 room11 group1 op15 [4,8,0] -> op23 [4,11,0] -> op14");
            }
        }
        if (scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex == 12 && scene.actors.length > 14 && scene.actors[14] != null) {
            scene.actors[14].visible = false;
            scene.actors[14].applyMode(0);
        }
    }

    private boolean warning(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, NiemThoC4StoryData.Line line, String string) {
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

    private void start(VqsvGameRuntime.Scene scene, int n, Blocking blocking) {
        scene.consumeActorActivation();
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        this.event = blocking;
    }

    private static boolean task10Ready(VqsvGameRuntime.Scene scene) {
        return scene.sourceBranchTaskStatus(10) == 1 && NiemThoC4Runtime.complete(scene, 11, 19, 0) && scene.session.world.sourceWorldFlags.contains(7);
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static void syncChests(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 4 && scene.session.world.currentRoomIndex == 11) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 8, 9);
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

    private static void show(VqsvGameRuntime.Scene scene, NiemThoC4StoryData.Line line) {
        scene.text = line.taskTip ? TextBox.taskTip(line.text) : TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static boolean followsFirstBranch(VqsvBattleEventDescriptor vqsvBattleEventDescriptor, VqsvGameRuntime.Scene scene) {
        return scene.battleResultIndex >= 0 && vqsvBattleEventDescriptor.op47BranchTargets[scene.battleResultIndex] == vqsvBattleEventDescriptor.op47BranchTargets[0];
    }

    private static void hideActor14(VqsvGameRuntime.Scene scene) {
        if (scene.actors.length <= 14 || scene.actors[14] == null) {
            return;
        }
        scene.actors[14].visible = false;
        scene.actors[14].applyMode(0);
    }

    private static final class RewardBattle
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final NiemThoC4StoryData.Line challenge;
        private final VqsvBattleEventDescriptor descriptor;
        private final int item;
        private final int quantity;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private RewardBattle(int n, int n2, int n3, NiemThoC4StoryData.Line line, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n4, int n5) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.challenge = line;
            this.descriptor = vqsvBattleEventDescriptor;
            this.item = n4;
            this.quantity = n5;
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
                this.wait = new Lines(this.challenge);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c4-" + this.room + "-" + this.group);
                    this.battle = NiemThoC4Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c4-" + this.room + "-" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (!NiemThoC4Runtime.followsFirstBranch(this.descriptor, scene)) {
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, this.item, this.quantity);
                return false;
            }
            NiemThoC4Runtime.finish(scene, this.scene, this.room, this.group, "battle reward item" + this.item + " x" + this.quantity);
            return true;
        }
    }

    private static final class MuTask10Flow
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private MuTask10Flow() {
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
                    this.wait = new Lines(NiemThoC4StoryData.MU_TASK10, 0, 1);
                    return false;
                }
                case 1: {
                    scene.session.world.sourceWorldFlags.remove(7);
                    scene.text = TextBox.openBox(NiemThoC4StoryData.LOST_CUTE_BOX.text);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source scene4 room12 group0 op20 [1,7] consume world flag7");
                    return false;
                }
                case 2: {
                    this.wait = new Lines(NiemThoC4StoryData.MU_TASK10, 1, 2);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 0, 4, 0, 0);
                    scene.op5ActorEffect(1, 13, 14, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Lines(NiemThoC4StoryData.MU_TASK10, 2, 4);
                    return false;
                }
                case 5: {
                    Actor actor = scene.actors[14];
                    actor.visible = true;
                    actor.direction = 0;
                    actor.applyMode(0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    this.wait = new SourceShake();
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    scene.op5ActorEffect(1, 13, 8, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(NiemThoC4StoryData.MU_TASK10, 4, 6);
                    return false;
                }
                case 10: {
                    if (this.battle == null) {
                        VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE4_ROOM12_GROUP0_MU;
                        BattleRequest battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c4-mu-task10");
                        this.battle = NiemThoC4Runtime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c4-mu-task10");
                    ++this.phase;
                    return false;
                }
                case 11: {
                    VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE4_ROOM12_GROUP0_MU;
                    vqsvBattleEventDescriptor.consumeOp47(scene);
                    if (!NiemThoC4Runtime.followsFirstBranch(vqsvBattleEventDescriptor, scene)) {
                        NiemThoC4Runtime.hideActor14(scene);
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 13: {
                    NiemThoC4Runtime.hideActor14(scene);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = new Lines(NiemThoC4StoryData.MU_TASK10, 6, 10);
                    return false;
                }
                case 15: {
                    this.wait = scene.op17Item(0, 5, 2);
                    return false;
                }
            }
            scene.sourceCompleteBranchTask(10);
            NiemThoC4Runtime.finish(scene, 4, 12, 0, "task10 consume flag7 battle reward item5 x2");
            return true;
        }
    }

    private static final class WarningPushback
    implements Blocking {
        private final NiemThoC4StoryData.Line line;
        private final String reason;
        private int phase;
        private Blocking wait;

        private WarningPushback(NiemThoC4StoryData.Line line, String string) {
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
                this.wait = new Lines(this.line);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 8);
                return false;
            }
            scene.session.story.trace().add("PORTED source NTC-C4 op42 repeating warning " + this.reason);
            return true;
        }
    }

    private static final class SourceShake
    implements Blocking {
        private static final int[] OFFSETS = new int[]{-5, 10, -5};
        private int baseX;
        private int baseY;
        private int tick;
        private boolean started;

        private SourceShake() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                this.baseX = scene.session.world.cameraX;
                this.baseY = scene.session.world.cameraY;
                scene.session.story.trace().add("PORTED source scene4 room12 group0 op24 [0,2,4] camera shake");
            }
            if (this.tick >= OFFSETS.length * 4) {
                SourceShake.setCamera(scene, this.baseX, this.baseY);
                return true;
            }
            SourceShake.setCamera(scene, this.baseX + OFFSETS[this.tick % OFFSETS.length], this.baseY);
            ++this.tick;
            return false;
        }

        private static void setCamera(VqsvGameRuntime.Scene scene, int n, int n2) {
            if (scene.mapRenderer != null) {
                scene.mapRenderer.setCamera(n, n2);
                scene.session.world.cameraX = scene.mapRenderer.cameraX();
                scene.session.world.cameraY = scene.mapRenderer.cameraY();
            } else {
                scene.session.world.cameraX = n;
                scene.session.world.cameraY = n2;
            }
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

    private static final class Lines
    implements Blocking {
        private final NiemThoC4StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(NiemThoC4StoryData.Line ... lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(NiemThoC4StoryData.Line[] lineArray, int n, int n2) {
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
            NiemThoC4Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

