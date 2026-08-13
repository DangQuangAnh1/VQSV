/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.CameraPanPoint;
import vqsv.game.Delay;
import vqsv.game.Move;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.PhoenixC1StoryData;
import vqsv.game.Room0PostGroup6FreeWorld;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.TimedAction;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceOps;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class PhoenixC1Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 10;
    private static final int RELIC_ROOM = 13;
    private static final int PHOENIX_ROOM = 14;
    private static final int[] RELIC_SWITCHES = new int[]{2, 3};
    private Blocking event;
    private Object roomLoadToken;
    private boolean trapLatched;
    private boolean phoenixLatched;

    PhoenixC1Runtime() {
    }

    static Blocking tryStartGateway(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 1 || scene.session.world.currentRoomIndex != 3 || PhoenixC1Runtime.complete(scene, 1, 3, 8) || !PhoenixC1Runtime.complete(scene, 5, 6, 1)) {
            return null;
        }
        return new GatewayEvent();
    }

    static boolean gatewayOpen(VqsvGameRuntime.Scene scene) {
        return PhoenixC1Runtime.complete(scene, 1, 3, 8);
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 10 && (scene.session.world.currentRoomIndex == 13 || scene.session.world.currentRoomIndex == 14);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (this.roomLoadToken != scene.mapRenderer) {
            this.roomLoadToken = scene.mapRenderer;
            this.event = null;
            this.trapLatched = false;
            this.phoenixLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            PhoenixC1Runtime.reconcileRoomEntry(scene);
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-phc-c1");
            scene.session.story.trace().add("PORTED source PHC-C1 runtime active scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                PhoenixC1Runtime.reconcileRoomEntry(scene);
            }
            return false;
        }
        if (scene.session.world.currentRoomIndex == 13) {
            return this.tickRelicRoom(scene);
        }
        return this.tickPhoenixRoom(scene);
    }

    private boolean tickRelicRoom(VqsvGameRuntime.Scene scene) {
        if (!PhoenixC1Runtime.complete(scene, 10, 13, 0) && PhoenixC1Runtime.complete(scene, 1, 3, 8)) {
            this.start(scene, new RelicArrival());
            return false;
        }
        if (this.tryTransitionToVillage(scene)) {
            return false;
        }
        this.trapLatched = this.updateRect(scene, this.trapLatched, 32, 64, 196, 16, PhoenixC1Runtime.complete(scene, 10, 13, 0) && !PhoenixC1Runtime.complete(scene, 10, 13, 2), new RelicTrap());
        if (this.event != null) {
            return false;
        }
        if (this.tryRelicSwitches(scene)) {
            return false;
        }
        if (PhoenixC1Runtime.complete(scene, 10, 13, 1) && scene.trySourceTransition(1, 0, 10, 14, 0)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        if (this.tryTransitionToVillage(scene)) {
            return false;
        }
        if (this.tryRelicSwitches(scene)) {
            return false;
        }
        return PhoenixC1Runtime.complete(scene, 10, 13, 1) && scene.trySourceTransition(1, 0, 10, 14, 0);
    }

    private boolean tickPhoenixRoom(VqsvGameRuntime.Scene scene) {
        if (PhoenixC1Runtime.complete(scene, 10, 14, 0)) {
            if (!PhoenixC1Runtime.complete(scene, 10, 14, 1)) {
                this.start(scene, new PhoenixSavePrompt());
            } else {
                PhoenixC1Runtime.forceVillageReturn(scene, "completed-room-entry");
            }
            return false;
        }
        if (scene.trySourceTransition(0, 2, 10, 13, 1)) {
            return false;
        }
        this.phoenixLatched = this.updateRect(scene, this.phoenixLatched, 30, 160, 256, 16, true, new PhoenixEvent());
        if (this.event != null) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        if (scene.trySourceTransition(0, 2, 10, 13, 1)) {
            return false;
        }
        this.phoenixLatched = this.updateRect(scene, this.phoenixLatched, 30, 160, 256, 16, true, new PhoenixEvent());
        return false;
    }

    private boolean tryTransitionToVillage(VqsvGameRuntime.Scene scene) {
        if (!scene.trySourceTransition(0, 2, 1, 3, 33)) {
            return false;
        }
        scene.session.world.resumeMode = WorldResumeMode.POST_GROUP6_FREE_WORLD;
        scene.session.runtime.activity = new Room0PostGroup6FreeWorld();
        scene.session.story.trace().add("PORTED source PHC-C1 room13 actor0 -> scene1 room3 actor33 post-group6 owner restored");
        return true;
    }

    private boolean tryRelicSwitches(VqsvGameRuntime.Scene scene) {
        if (PhoenixC1Runtime.complete(scene, 10, 13, 1)) {
            return false;
        }
        for (int n : RELIC_SWITCHES) {
            if (PhoenixC1Runtime.switchActivated(scene, n) || !scene.actorActivationRequested(n)) continue;
            Actor actor = scene.actors[n];
            if (actor == null || actor.variant != 4) {
                throw new IllegalStateException("PHC-C1 source torch mismatch actor=" + n);
            }
            scene.consumeActorActivation();
            this.start(scene, new RelicSwitch(n));
            return true;
        }
        for (int n : RELIC_SWITCHES) {
            if (PhoenixC1Runtime.switchActivated(scene, n)) continue;
            return false;
        }
        this.start(scene, new RelicDoor());
        return true;
    }

    private boolean updateRect(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, boolean bl2, Blocking blocking) {
        boolean bl3 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl3) {
            bl = false;
        }
        if (bl2 && !bl && bl3) {
            this.start(scene, blocking);
            return true;
        }
        return bl;
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        this.event = blocking;
    }

    private static int switchFlag(int n) {
        return 401300 + n;
    }

    private static boolean switchActivated(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.world.sourceWorldFlags.contains(PhoenixC1Runtime.switchFlag(n));
    }

    static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 10) {
            return;
        }
        if (scene.session.world.currentRoomIndex == 13) {
            if (PhoenixC1Runtime.complete(scene, 10, 13, 0)) {
                PhoenixC1Runtime.hide(scene, 4, 0);
            }
            if (PhoenixC1Runtime.complete(scene, 10, 13, 2)) {
                PhoenixC1Runtime.hide(scene, 5, 0);
            }
            for (int n : RELIC_SWITCHES) {
                if (!PhoenixC1Runtime.complete(scene, 10, 13, 1) && !PhoenixC1Runtime.switchActivated(scene, n)) continue;
                scene.actors[n].applyMode(2);
            }
            if (PhoenixC1Runtime.complete(scene, 10, 13, 1)) {
                scene.actors[1].applyMode(2);
            }
        } else if (scene.session.world.currentRoomIndex == 14 && !PhoenixC1Runtime.complete(scene, 10, 14, 0)) {
            PhoenixC1Runtime.resetPhoenixTableau(scene);
        }
    }

    private static void resetPhoenixTableau(VqsvGameRuntime.Scene scene) {
        int[][] nArrayArray;
        for (int[] nArray : nArrayArray = new int[][]{{1, 129, 134, 8}, {2, 97, 158, 4}, {3, 97, 125, 4}, {4, 98, 91, 4}, {5, 162, 157, 5}, {6, 161, 122, 5}, {7, 159, 89, 5}, {8, 133, 114, 0}, {9, 139, 177, 0}}) {
            Actor actor = scene.actors[nArray[0]];
            actor.x = nArray[1];
            actor.y = nArray[2];
            actor.direction = nArray[3];
            actor.visible = false;
            actor.applyMode(0);
        }
        scene.effect.stopParticles();
    }

    private static void forceVillageReturn(VqsvGameRuntime.Scene scene, String string) {
        scene.markWorldTransition(1, 3, 33);
        scene.loadWorldRoom(1, 3, 56, 192);
        scene.setPlayerPositionApprox(56, 192);
        scene.session.world.resumeMode = WorldResumeMode.POST_GROUP6_FREE_WORLD;
        scene.session.runtime.activity = new Room0PostGroup6FreeWorld();
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene10 room14 group0 op22 [1,0,56,192,240,320] op6 [1,3,33,0] terminal player=[56,192] reason=" + string);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene=" + n + " room=" + n2 + " group=" + n3 + " op14 " + string);
    }

    private static void show(VqsvGameRuntime.Scene scene, PhoenixC1StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static void show(VqsvGameRuntime.Scene scene, String string) {
        scene.text = TextBox.openBox(string);
    }

    private static void showActor(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        Actor actor = scene.actors[n];
        actor.visible = true;
        actor.direction = n2;
        actor.applyMode(n3);
    }

    private static void hide(VqsvGameRuntime.Scene scene, int n, int n2) {
        Actor actor;
        Actor actor2 = actor = n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
        if (actor == null) {
            return;
        }
        actor.applyMode(n2);
        actor.visible = false;
    }

    private static void setPlayerPosition(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.session.world.playerX = n;
        scene.session.world.playerY = n2;
        scene.player.x = n;
        scene.player.y = n2;
        scene.player.visible = true;
        scene.player.applyMode(0);
        scene.setCameraCenter(n, n2);
    }

    private static final class GatewayEvent
    implements Blocking {
        private int phase;
        private Blocking wait;

        private GatewayEvent() {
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
                    this.wait = new CameraPanPoint(65, 98, 8);
                    return false;
                }
                case 1: {
                    this.wait = new CameraPanPoint(scene.player.x, scene.player.y, 8);
                    return false;
                }
                case 2: {
                    PhoenixC1Runtime.show(scene, PhoenixC1StoryData.GATE_LINE);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 3: {
                    scene.text = TextBox.taskTip("\u0110i \u0111\u1ebfn khu di t\u00edch Ph\u01b0\u1ee3ng Ho\u00e0ng.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            PhoenixC1Runtime.finish(scene, 1, 3, 8, "op15 [5,6,1] camera=[65,98] Phoenix relic notice");
            return true;
        }
    }

    private static final class RelicArrival
    implements Blocking {
        private int phase;
        private Blocking wait;

        private RelicArrival() {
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
                    PhoenixC1Runtime.showActor(scene, 4, 2, 1);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new Lines(PhoenixC1StoryData.RELIC_ARRIVAL, 0, 2);
                    return false;
                }
                case 2: {
                    this.wait = new ActorCycle(-1, 0, 1);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Lines(PhoenixC1StoryData.RELIC_ARRIVAL, 2, 6);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(0, 0, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Lines(PhoenixC1StoryData.RELIC_ARRIVAL, 6, 8);
                    return false;
                }
                case 7: {
                    this.wait = new TimedAction(new int[]{4}, new int[]{3}, new int[]{4}, new int[]{4});
                    return false;
                }
                case 8: {
                    PhoenixC1Runtime.hide(scene, 4, 1);
                    ++this.phase;
                    return false;
                }
            }
            PhoenixC1Runtime.finish(scene, 10, 13, 0, "arrival actor4 reveal/dialogue/move/hide");
            return true;
        }
    }

    private static final class RelicTrap
    implements Blocking {
        private int phase;
        private Blocking wait;

        private RelicTrap() {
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
                    this.wait = scene.op9SourceEffect("PHC-C1 room13 group2 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    PhoenixC1Runtime.showActor(scene, 5, 2, 1);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    PhoenixC1Runtime.setPlayerPosition(scene, 104, 96);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = new ActorCycle(-1, 0, 2);
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("PHC-C1 room13 group2 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(PhoenixC1StoryData.RELIC_TRAP);
                    return false;
                }
                case 6: {
                    this.wait = new TimedAction(new int[]{5}, new int[]{3}, new int[]{4}, new int[]{4});
                    return false;
                }
                case 7: {
                    PhoenixC1Runtime.hide(scene, 5, 1);
                    ++this.phase;
                    return false;
                }
            }
            PhoenixC1Runtime.finish(scene, 10, 13, 2, "rect=[32,64,196,16] trap/torch explanation");
            return true;
        }
    }

    private static final class PhoenixSavePrompt
    implements Blocking {
        private final VqsvSavePromptBlocking prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint("scene10-room14-phoenix-op46", 10, 14, 1));
        private boolean entered;

        private PhoenixSavePrompt() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.entered) {
                this.entered = true;
                scene.session.story.trace().add("PORTED source scene10 room14 group1 op15 [10,13,2] op46 save prompt");
            }
            if (!this.prompt.tick(scene)) {
                return false;
            }
            if (!PhoenixC1Runtime.complete(scene, 10, 14, 1)) {
                PhoenixC1Runtime.finish(scene, 10, 14, 1, this.prompt.cancelled() ? "save cancelled" : "save prompt closed");
            }
            return true;
        }
    }

    private static final class PhoenixEvent
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private PhoenixEvent() {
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
                    PhoenixC1Runtime.resetPhoenixTableau(scene);
                    this.wait = scene.op9SourceEffect("PHC-C1 room14 group0 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    PhoenixC1Runtime.showActor(scene, 9, 2, 1);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    PhoenixC1Runtime.setPlayerPosition(scene, 112, 176);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = new ActorCycle(-1, 0, 2);
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("PHC-C1 room14 group0 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 6: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    PhoenixC1Runtime.showActor(scene, 1, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(0, 1, 1, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 10: {
                    this.wait = scene.op24ViewportShake(0, 2, 1);
                    return false;
                }
                case 11: {
                    PhoenixC1Runtime.showActor(scene, 4, 0, 1);
                    PhoenixC1Runtime.showActor(scene, 7, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 13: {
                    this.wait = scene.op24ViewportShake(0, 2, 1);
                    return false;
                }
                case 14: {
                    PhoenixC1Runtime.showActor(scene, 3, 0, 1);
                    PhoenixC1Runtime.showActor(scene, 6, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 15: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 16: {
                    this.wait = scene.op24ViewportShake(0, 2, 1);
                    return false;
                }
                case 17: {
                    PhoenixC1Runtime.showActor(scene, 2, 0, 1);
                    PhoenixC1Runtime.showActor(scene, 5, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = new Lines(PhoenixC1StoryData.PHOENIX_BEFORE_BATTLE, 0, 1);
                    return false;
                }
                case 19: {
                    this.wait = new Move(new int[]{1}, new int[]{0}, new int[]{-3}, new int[]{0}, new int[]{23});
                    return false;
                }
                case 20: {
                    this.wait = scene.op24ViewportShake(0, 2, 1);
                    return false;
                }
                case 21: {
                    this.wait = new Move(new int[]{4, 3, 2, 7, 6, 5}, new int[]{4, 4, 4, -4, -4, -4}, new int[]{0, 0, 0, 0, 0, 0}, new int[]{6, 6, 6, 6, 6, 6}, new int[]{0, 0, 0, 0, 0, 0});
                    return false;
                }
                case 22: {
                    this.wait = scene.op9SourceEffect("PHC-C1 room14 group0 flash-a", 10, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 23: {
                    this.wait = scene.op9SourceEffect("PHC-C1 room14 group0 flash-b", 10, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 24: {
                    for (int i = 1; i <= 7; ++i) {
                        PhoenixC1Runtime.hide(scene, i, 1);
                    }
                    ++this.phase;
                    return false;
                }
                case 25: {
                    scene.op9SourceEffect("PHC-C1 room14 group0 fire-particles", 16, 1, 100, 0, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 26: {
                    PhoenixC1Runtime.showActor(scene, 8, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 27: {
                    scene.op5ActorEffect(0, 1, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 28: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 29: {
                    this.wait = new Lines(PhoenixC1StoryData.PHOENIX_BEFORE_BATTLE, 1, 7);
                    return false;
                }
                case 30: {
                    scene.op5ActorEffect(0, 1, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 31: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE10_ROOM14_GROUP0_PHOENIX.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "phc-c1-phoenix");
                        this.battle = new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "phc-c1-phoenix");
                    ++this.phase;
                    return false;
                }
                case 32: {
                    VqsvBattleEventDescriptor.SCENE10_ROOM14_GROUP0_PHOENIX.consumeOp47(scene);
                    if (scene.battleResultIndex == 2) {
                        scene.session.story.trace().add("PORTED source scene10 room14 group0 op47 defeat target=0 replay without reward/commit");
                        PhoenixC1Runtime.resetPhoenixTableau(scene);
                        this.phase = 0;
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 33: {
                    int n = VqsvSourceOps.op36PetReward(scene, "scene10 room14 group0", 15, 30, 5, 0, 6, 30);
                    PhoenixC1Runtime.show(scene, n == 0 ? "Ch\u00fac m\u1eebng b\u1ea1n! \u0110\u00e3 c\u00f3 \u0111\u01b0\u1ee3c H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng!" : (n == 1 ? "Ba l\u00f4 \u0111\u00e3 \u0111\u1ee7, \u0111\u00e3 \u0111\u1ec3 v\u00e0o ng\u00e2n h\u00e0ng" : "Kh\u00f4ng c\u00f3 kh\u00f4ng gian, \u0111\u00e3 ph\u00f3ng sinh"));
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 34: {
                    this.wait = new Lines(PhoenixC1StoryData.PHOENIX_AFTER_BATTLE, 0, 3);
                    return false;
                }
                case 35: {
                    scene.op5ActorEffect(0, 1, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 36: {
                    this.wait = new Lines(PhoenixC1StoryData.PHOENIX_AFTER_BATTLE, 3, 4);
                    return false;
                }
                case 37: {
                    PhoenixC1Runtime.hide(scene, 8, 1);
                    ++this.phase;
                    return false;
                }
                case 38: {
                    this.wait = new Lines(PhoenixC1StoryData.PHOENIX_AFTER_BATTLE, 4, 8);
                    return false;
                }
                case 39: {
                    scene.op9SourceEffect("PHC-C1 room14 group0 stop-fire", 16, -1, 100, 0, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 40: {
                    this.wait = scene.op9SourceEffect("PHC-C1 room14 group0 return-fade", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 41: {
                    PhoenixC1Runtime.finish(scene, 10, 14, 0, "battle/reward/dialogue terminal before source save prompt");
                    ++this.phase;
                    return false;
                }
                case 42: {
                    this.wait = new PhoenixSavePrompt();
                    return false;
                }
            }
            PhoenixC1Runtime.forceVillageReturn(scene, "group0-result-capacity-branch");
            return true;
        }
    }

    private static final class RelicSwitch
    implements Blocking {
        private final int actorId;
        private Blocking animation;
        private int phase;

        RelicSwitch(int n) {
            this.actorId = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.animation != null) {
                if (!this.animation.tick(scene)) {
                    return false;
                }
                this.animation = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 0) {
                this.animation = new ActorCycle(this.actorId, 1, scene.actors[this.actorId].direction);
                return false;
            }
            scene.actors[this.actorId].applyMode(2);
            scene.session.world.sourceWorldFlags.add(PhoenixC1Runtime.switchFlag(this.actorId));
            scene.session.story.trace().add("PORTED source scene10 room13 group1 op59 torch actor=" + this.actorId + " state0->1->2 persistent");
            return true;
        }
    }

    private static final class RelicDoor
    implements Blocking {
        private int phase;
        private Blocking animation;

        private RelicDoor() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            scene.stopPlayerForSourceEvent();
            if (this.animation != null) {
                if (!this.animation.tick(scene)) {
                    return false;
                }
                this.animation = null;
                ++this.phase;
                return false;
            }
            if (this.phase == 0) {
                this.animation = new ActorCycle(1, 1, scene.actors[1].direction);
                return false;
            }
            if (this.phase == 1) {
                this.animation = new ActorCycle(1, 2, scene.actors[1].direction);
                return false;
            }
            PhoenixC1Runtime.finish(scene, 10, 13, 1, "op59 actors=[2,3] then op60 actor1 states=[1,2]");
            return true;
        }
    }

    private static final class ActorCycle
    implements Blocking {
        private final int actorId;
        private final int mode;
        private final int direction;
        private int waited;
        private boolean started;

        ActorCycle(int n, int n2, int n3) {
            this.actorId = n;
            this.mode = n2;
            this.direction = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor;
            Actor actor2 = actor = this.actorId < 0 ? scene.player : scene.actors[this.actorId];
            if (!this.started) {
                this.started = true;
                actor.visible = true;
                actor.direction = this.direction;
                actor.applyMode(this.mode);
                return false;
            }
            ++this.waited;
            return actor.consumeCycleComplete() || actor.anim.isOnLastFrame() || this.waited > 90;
        }
    }

    private static final class Lines
    implements Blocking {
        private final PhoenixC1StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        Lines(PhoenixC1StoryData.Line ... lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        Lines(PhoenixC1StoryData.Line[] lineArray, int n, int n2) {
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
            PhoenixC1Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

