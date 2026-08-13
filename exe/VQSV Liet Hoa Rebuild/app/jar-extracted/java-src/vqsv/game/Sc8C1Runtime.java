/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.Delay;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Sc8C1StoryData;
import vqsv.game.Sc8C2Runtime;
import vqsv.game.Sc8TomasPortalRuntime;
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.game.VqsvSourceWorldObstacleRuntime;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class Sc8C1Runtime {
    private static final VqsvSourceNpcDispatchFlow.Entry[] VILLAGE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(26, 79, "Yajin", "\u0110\u00f4 \u0111\u00f4!"), VqsvSourceNpcDispatchFlow.ordinary(27, 80, "Kay", "\u00d4 a a a"), VqsvSourceNpcDispatchFlow.ordinary(28, 78, "Keynes", "Quang qu\u00e1c!"), VqsvSourceNpcDispatchFlow.ordinary(29, 0, "Honey", "..."), VqsvSourceNpcDispatchFlow.ordinary(30, 77, "Maik", "H\u00f4 h\u00f4! H\u00f4 h\u00f4"), VqsvSourceNpcDispatchFlow.ordinary(31, 0, "Tamara", "..."), VqsvSourceNpcDispatchFlow.ordinary(32, 0, "Parker", "...")};
    private Blocking event;
    private final Sc8TomasPortalRuntime tomasPortal;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean room2WildLatched;
    private boolean room4WildLatched;
    private int interactionActor = -1;
    private int interactionActorDirection;

    Sc8C1Runtime() {
        this(new Sc8TomasPortalRuntime());
    }

    Sc8C1Runtime(Sc8TomasPortalRuntime sc8TomasPortalRuntime) {
        this.tomasPortal = sc8TomasPortalRuntime;
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 8 && scene.session.world.currentRoomIndex >= 0 && scene.session.world.currentRoomIndex <= 5 && Sc8C1Runtime.inactive(scene, 8, 0, 4);
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null || this.tomasPortal.blocksPanelForAtomicEvent();
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.owns(scene)) {
            throw new IllegalStateException("SC8-C1 invoked outside unlocked scene8 rooms0-5");
        }
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.event = null;
            this.room2WildLatched = false;
            this.room4WildLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-sc8-c1");
            Sc8C1Runtime.syncRoom(scene);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source SC8-C1 room owner active room=[8," + n2 + "]");
        }
        Sc8C1Runtime.syncRoom(scene);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                this.restoreInteractionActor(scene);
                Sc8C1Runtime.syncRoom(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        switch (n2) {
            case 0: {
                return this.tickVillage(scene);
            }
            case 1: {
                return this.tickRoom1(scene);
            }
            case 2: {
                return this.tickRoom2(scene);
            }
            case 3: {
                return this.tickRoom3(scene);
            }
            case 4: {
                return this.tickRoom4(scene);
            }
            case 5: {
                return this.tickRoom5(scene);
            }
        }
        throw new IllegalStateException("unreachable SC8-C1 room");
    }

    private boolean tickVillage(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (Sc8C1Runtime.transition(scene, 0, 2, 8, 1, 0) || Sc8C1Runtime.transition(scene, 1, 0, 8, 5, 0) || Sc8C1Runtime.transition(scene, 2, 1, 8, 3, 0)) {
            return false;
        }
        if (this.tomasPortal.tryHandleFuture(scene)) {
            return false;
        }
        if (scene.actorActivationRequested(26)) {
            if (scene.sourceBranchTaskStatus(28) < 0 && !Sc8C1Runtime.complete(scene, 8, 0, 0)) {
                this.startActor(scene, 26, new Task28Offer());
                return false;
            }
            if (scene.sourceBranchTaskStatus(28) == 1 && Sc8C1Runtime.complete(scene, 8, 4, 0) && !Sc8C1Runtime.complete(scene, 8, 0, 1)) {
                this.startActor(scene, 26, new Task28Completion());
                return false;
            }
        }
        if (scene.actorActivationRequested(27)) {
            if (Sc8C1Runtime.complete(scene, 8, 0, 1) && scene.sourceBranchTaskStatus(29) < 0 && !Sc8C1Runtime.complete(scene, 8, 0, 2)) {
                this.startActor(scene, 27, new Task29Offer());
                return false;
            }
            if (scene.sourceBranchTaskStatus(29) == 1 && Sc8C1Runtime.complete(scene, 8, 0, 2) && !Sc8C1Runtime.complete(scene, 8, 0, 3) && VqsvSourceOps.sourceCanRemoveItem(scene, 5, 20)) {
                this.startActor(scene, 27, new Task29Completion());
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, VILLAGE_NPCS)) != null) {
            this.start(scene, blocking);
            return false;
        }
        return Sc8C1Runtime.free(scene, () -> Sc8C1Runtime.transition(scene, 0, 2, 8, 1, 0) || Sc8C1Runtime.transition(scene, 1, 0, 8, 5, 0) || Sc8C1Runtime.transition(scene, 2, 1, 8, 3, 0));
    }

    private boolean tickRoom1(VqsvGameRuntime.Scene scene) {
        return Sc8C1Runtime.free(scene, () -> Sc8C1Runtime.transition(scene, 0, 0, 8, 0, 0) || Sc8C1Runtime.transition(scene, 1, 1, 8, 2, 0));
    }

    private boolean tickRoom2(VqsvGameRuntime.Scene scene) {
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 6, 2, 12);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(112, 240, 80, 16);
        if (!bl) {
            this.room2WildLatched = false;
        }
        if (bl && !this.room2WildLatched) {
            this.room2WildLatched = true;
            this.start(scene, new WildBattle(2));
            return false;
        }
        return Sc8C1Runtime.free(scene, () -> Sc8C1Runtime.transition(scene, 0, 3, 8, 1, 1));
    }

    private boolean tickRoom3(VqsvGameRuntime.Scene scene) {
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 9, 2, 7);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        return Sc8C1Runtime.free(scene, () -> Sc8C1Runtime.transition(scene, 0, 3, 8, 0, 2) || Sc8C1Runtime.transition(scene, 1, 0, 8, 4, 0));
    }

    private boolean tickRoom4(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(64, 144, 128, 16);
        if (!bl) {
            this.room4WildLatched = false;
        }
        if (Sc8C1Runtime.complete(scene, 8, 0, 0) && !Sc8C1Runtime.complete(scene, 8, 4, 0) && bl && !this.room4WildLatched) {
            this.room4WildLatched = true;
            this.start(scene, new WildBattle(4));
            return false;
        }
        return Sc8C1Runtime.free(scene, () -> Sc8C1Runtime.transition(scene, 0, 2, 8, 3, 1));
    }

    private boolean tickRoom5(VqsvGameRuntime.Scene scene) {
        return Sc8C1Runtime.free(scene, () -> Sc8C1Runtime.transition(scene, 0, 2, 8, 0, 1) || Sc8C2Runtime.tryEnterAncientTemple(scene));
    }

    private static boolean free(VqsvGameRuntime.Scene scene, Trigger trigger) {
        if (VqsvSourceWorldObstacleRuntime.tick(scene)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return trigger.trigger();
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
    }

    private void startActor(VqsvGameRuntime.Scene scene, int n, Blocking blocking) {
        Actor actor;
        this.interactionActor = n;
        scene.session.world.worldEventActor = n;
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (actor != null && actor.spriteIndex <= 85) {
            this.interactionActorDirection = actor.direction;
            actor.direction = Sc8C1Runtime.oppositeDirection(scene.player.direction);
            actor.applyMode(0);
        }
        this.start(scene, blocking);
    }

    private void restoreInteractionActor(VqsvGameRuntime.Scene scene) {
        Actor actor;
        if (this.interactionActor < 0) {
            return;
        }
        Actor actor2 = actor = this.interactionActor < scene.actors.length ? scene.actors[this.interactionActor] : null;
        if (actor != null && actor.spriteIndex <= 85) {
            actor.direction = this.interactionActorDirection;
            actor.applyMode(0);
        }
        this.interactionActor = -1;
        scene.player.applyMode(0);
    }

    private static int oppositeDirection(int n) {
        switch (n) {
            case 0: {
                return 2;
            }
            case 1: {
                return 3;
            }
            case 2: {
                return 0;
            }
            case 3: {
                return 1;
            }
        }
        return n;
    }

    private static boolean transition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static boolean inactive(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateInactive(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, String string) {
        scene.session.story.eventState.op14CompleteEvent(8, n, n2);
        scene.session.story.trace().add("PORTED source SC8-C1 [8," + n + "," + n2 + "] op14 " + string);
    }

    private static void syncRoom(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentRoomIndex == 2) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 6);
        }
        if (scene.session.world.currentRoomIndex == 3) {
            Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 9);
        }
    }

    private static final class Task28Offer
    implements Blocking {
        private int phase;
        private boolean declined;
        private Blocking wait;

        private Task28Offer() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene2) {
            if (this.wait != null) {
                if (!this.wait.tick(scene2)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(Sc8C1StoryData.TASK28_OFFER_BEFORE_EFFECT);
                    return false;
                }
                case 1: {
                    scene2.op5ActorEffect(1, 26, 7, 0, 0);
                    scene2.session.story.trace().add("PORTED source SC8-C1 8:0:g0 op5 record6 [1,26,7,0,0]");
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new Lines(Sc8C1StoryData.TASK28_OFFER_AFTER_EFFECT);
                    return false;
                }
                case 3: {
                    this.wait = new Tip(9, "Yajin trong l\u00f2ng \u0111\u1ea7y x\u00fac \u0111\u1ed9ng ch\u1ec9 v\u1ec1 ph\u00eda t\u00e2y.");
                    return false;
                }
                case 4: {
                    this.wait = new Lines(Sc8C1StoryData.TASK28_REQUEST);
                    return false;
                }
                case 5: {
                    ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 28, false);
                    this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                    scene2.session.story.trace().add("PORTED source SC8-C1 8:0:g0 op49 record11 task28");
                    return false;
                }
                case 6: {
                    this.declined = scene2.sourceBranchTaskStatus(28) != 1;
                    this.wait = new Lines(this.declined ? Sc8C1StoryData.TASK28_DECLINED : Sc8C1StoryData.TASK28_ACCEPTED);
                    return false;
                }
                case 7: {
                    if (this.declined) {
                        scene2.session.story.trace().add("PORTED source SC8-C1 8:0:g0 op42 decline retry");
                        return true;
                    }
                    this.wait = new Tip(13, "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 c\u1eadp nh\u1eadt, vui l\u00f2ng \u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                    return false;
                }
            }
            Sc8C1Runtime.finish(scene2, 0, 0, "records0-14 task28 accepted");
            return true;
        }
    }

    private static final class Task28Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task28Completion() {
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
                this.wait = new Lines(Sc8C1StoryData.TASK28_COMPLETION);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op17Item(0, 5, 3);
                return false;
            }
            scene.sourceCompleteBranchTask(28);
            Sc8C1Runtime.finish(scene, 0, 1, "op44 prerequisite 8:4:g0; op17 item5x3");
            return true;
        }
    }

    private static final class Task29Offer
    implements Blocking {
        private int phase;
        private boolean declined;
        private Blocking wait;

        private Task29Offer() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene2) {
            if (this.wait != null) {
                if (!this.wait.tick(scene2)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(Sc8C1StoryData.TASK29_OFFER);
                    return false;
                }
                case 1: {
                    ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 29, false);
                    this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                    scene2.session.story.trace().add("PORTED source SC8-C1 8:0:g2 op49 record9 task29");
                    return false;
                }
                case 2: {
                    this.declined = scene2.sourceBranchTaskStatus(29) != 1;
                    this.wait = new Lines(this.declined ? Sc8C1StoryData.TASK29_DECLINED : Sc8C1StoryData.TASK29_ACCEPTED);
                    return false;
                }
                case 3: {
                    if (this.declined) {
                        scene2.session.story.trace().add("PORTED source SC8-C1 8:0:g2 op42 decline retry");
                        return true;
                    }
                    this.wait = new Tip(11, "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 c\u1eadp nh\u1eadt, vui l\u00f2ng \u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                    return false;
                }
            }
            Sc8C1Runtime.finish(scene2, 0, 2, "records0-12 task29 accepted after task28 completion");
            return true;
        }
    }

    private static final class Task29Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task29Completion() {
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
            switch (this.phase) {
                case 0: {
                    this.wait = scene.op17Item(1, 5, 20);
                    return false;
                }
                case 1: {
                    this.wait = new Tip(2, "Nham S\u01a1n Long nh\u00ecn th\u1ea5y chocolate li\u1ec1n l\u1eadp t\u1ee9c nu\u1ed1t to\u00e0n b\u1ed9.");
                    return false;
                }
                case 2: {
                    this.wait = new Lines(Sc8C1StoryData.TASK29_COMPLETION_A);
                    return false;
                }
                case 3: {
                    this.wait = new Tip(6, "Neil \u0111em nh\u1eefng ki\u1ebfn th\u1ee9c m\u00ecnh \u0111\u00e3 bi\u1ebft v\u1ec1 s\u1ee7ng v\u1eadt d\u1ea1y cho m\u1ecdi ng\u01b0\u1eddi.");
                    return false;
                }
                case 4: {
                    this.wait = new Lines(Sc8C1StoryData.TASK29_COMPLETION_B);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    scene.session.story.trace().add("PORTED source SC8-C1 8:0:g3 op5 record11 [0,0,13,0,0]");
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Delay(15);
                    scene.session.story.trace().add("PORTED source SC8-C1 8:0:g3 op12 record12 ticks=15");
                    return false;
                }
                case 7: {
                    this.wait = new Lines(Sc8C1StoryData.TASK29_COMPLETION_C);
                    return false;
                }
                case 8: {
                    this.wait = scene.op19SpecialReward(4, 1);
                    return false;
                }
                case 9: {
                    this.wait = new Tip(17, "T\u00ecm \u0111\u01b0\u1ee3c d\u00e2y c\u01b0\u01a1ng r\u1ed3ng.");
                    return false;
                }
            }
            scene.sourceCompleteBranchTask(29);
            Sc8C1Runtime.finish(scene, 0, 3, "op44 item5x20; full records1-18; op19 special4x1");
            return true;
        }
    }

    private static interface Trigger {
        public boolean trigger();
    }

    private static final class WildBattle
    implements Blocking {
        private final int room;
        private int phase;
        private int result = -1;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        WildBattle(int n) {
            this.room = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            VqsvBattleEventDescriptor vqsvBattleEventDescriptor;
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            VqsvBattleEventDescriptor vqsvBattleEventDescriptor2 = vqsvBattleEventDescriptor = this.room == 2 ? VqsvBattleEventDescriptor.SCENE8_ROOM2_GROUP0_WILD : VqsvBattleEventDescriptor.SCENE8_ROOM4_GROUP0_WILD;
            if (this.phase == 0) {
                this.wait = new Lines(this.room == 2 ? Sc8C1StoryData.ROOM2_PRE_BATTLE : Sc8C1StoryData.ROOM4_PRE_BATTLE);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
                    this.battle = new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, vqsvBattleEventDescriptor.op32Mode(1));
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                vqsvBattleEventDescriptor.consumeOp47(scene);
                this.result = scene.battleResultIndex;
                ++this.phase;
                return false;
            }
            if (this.room == 2) {
                if (this.phase == 2) {
                    if (this.result != 0) {
                        scene.session.story.trace().add("PORTED source SC8-C1 8:2:g0 op47 result=" + this.result + " -> op42 retry");
                        return true;
                    }
                    this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                    scene.session.story.trace().add("PORTED source SC8-C1 8:2:g0 op10 record6 actor=-1 [0,2,4,4]");
                    return false;
                }
                if (this.phase == 3) {
                    this.wait = new Lines(Sc8C1StoryData.ROOM2_POST_BATTLE);
                    return false;
                }
                scene.session.story.trace().add("PORTED source SC8-C1 8:2:g0 op42 repeatable");
                return true;
            }
            if (this.phase == 2) {
                if (this.result == 2) {
                    scene.session.story.trace().add("PORTED source SC8-C1 8:4:g0 player defeat -> op47 target0 retry");
                    return true;
                }
                this.wait = new Lines(Sc8C1StoryData.ROOM4_POST_BATTLE);
                return false;
            }
            Sc8C1Runtime.finish(scene, 4, 0, "op47 success/capture; post-battle record7");
            return true;
        }
    }

    private static final class Tip
    implements Blocking {
        private final String text;
        private final int record;
        private Blocking wait;

        Tip(int n, String string) {
            this.record = n;
            this.text = string;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait == null) {
                scene.text = TextBox.taskTip(this.text);
                this.wait = VqsvSceneScriptSupport.waitForText();
                scene.session.story.trace().add("PORTED source SC8-C1 op40 record=" + this.record + " text=\"" + this.text + "\"");
                return false;
            }
            return this.wait.tick(scene);
        }
    }

    private static final class Lines
    implements Blocking {
        private final Sc8C1StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        Lines(Sc8C1StoryData.Line[] lineArray) {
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
            Sc8C1StoryData.Line line = this.lines[this.index];
            scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
            this.wait = VqsvSceneScriptSupport.waitForText();
            scene.session.story.trace().add("PORTED source SC8-C1 op4 record=" + line.recordIndex + " speaker=\"" + line.speaker + "\" portrait=" + line.portrait + " side=" + line.side);
            return false;
        }
    }
}

