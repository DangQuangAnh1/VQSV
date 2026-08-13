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
import vqsv.game.PhoenixC4StoryData;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSceneView;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class PhoenixC4Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry[] CRASH_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(22, 56, "Karen", "M\u01b0\u1eddi s\u00e1u n\u0103m tr\u01b0\u1edbc, trong tr\u1eadn \u0111\u00e1nh Thi\u00ean Gi\u1edbi \u0111\u00e3 b\u1ecb tr\u1ecdng th\u01b0\u01a1ng \u0111\u1ebfn gi\u1edd v\u1eabn c\u00f2n d\u1ea5u v\u1ebft."), VqsvSourceNpcDispatchFlow.ordinary(24, 62, "MeterLu", "D\u01b0\u1edbi \u0111\u00e2y ch\u00ednh l\u00e0 Th\u00e1nh \u0111i\u1ec7n Thi\u00ean Gi\u1edbi.")};
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean group1Latched;
    private boolean group2Latched;

    PhoenixC4Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 11 && n2 == 2 || n == 7 && n2 == 6;
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    static Blocking tryStartSharedAirshipBase(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 4 || scene.session.world.currentRoomIndex != 8 || scene.session.story.mainTaskProgress != 32 || !PhoenixC4Runtime.complete(scene, 6, 1, 0) || PhoenixC4Runtime.complete(scene, 4, 8, 1) || !scene.playerIntersectsSourceRect(16, 160, 32, 48)) {
            return null;
        }
        scene.stopPlayerForSourceEvent();
        return new AirshipBasePursuit();
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.event = null;
            this.group1Latched = false;
            this.group2Latched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            PhoenixC4Runtime.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-phc-c4");
            scene.session.story.trace().add("PORTED source PHC-C4 runtime active scene=" + n + " room=" + n2);
            if (n == 11 && n2 == 2 && PhoenixC4Runtime.complete(scene, 4, 8, 1) && !PhoenixC4Runtime.complete(scene, 11, 2, 0) && scene.session.story.mainTaskProgress == 32) {
                this.event = new AirshipReveal();
            } else if (n == 7 && n2 == 6 && PhoenixC4Runtime.complete(scene, 11, 2, 2) && !PhoenixC4Runtime.complete(scene, 7, 6, 4) && scene.session.story.mainTaskProgress == 32) {
                this.event = new CrashHandoff();
            }
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                PhoenixC4Runtime.reconcileRoomEntry(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        return n == 11 ? this.tickAirship(scene) : this.tickCrashRoom(scene);
    }

    private boolean tickAirship(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(224, 176, 16, 48);
        if (!bl) {
            this.group1Latched = false;
        }
        if (!this.group1Latched && bl && PhoenixC4Runtime.complete(scene, 11, 2, 0) && !PhoenixC4Runtime.complete(scene, 11, 2, 1) && scene.session.story.mainTaskProgress == 32) {
            this.group1Latched = true;
            scene.stopPlayerForSourceEvent();
            this.event = new SophieRescue();
            return false;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(333, 63, 32, 32);
        if (!bl2) {
            this.group2Latched = false;
        }
        if (!this.group2Latched && bl2 && PhoenixC4Runtime.complete(scene, 11, 2, 1) && !PhoenixC4Runtime.complete(scene, 11, 2, 2) && scene.session.story.mainTaskProgress == 32) {
            this.group2Latched = true;
            scene.stopPlayerForSourceEvent();
            this.event = new CrashTransition();
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return false;
    }

    private boolean tickCrashRoom(VqsvGameRuntime.Scene scene) {
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, CRASH_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return false;
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 11 || scene.session.world.currentRoomIndex != 2) {
            return;
        }
        if (PhoenixC4Runtime.complete(scene, 11, 2, 0)) {
            PhoenixC4Runtime.hide(scene, 10, 1);
            PhoenixC4Runtime.hide(scene, new int[]{6, 7, 13, 20, 21, 22, 27, 28}, 1);
        }
        if (PhoenixC4Runtime.complete(scene, 11, 2, 1)) {
            PhoenixC4Runtime.hide(scene, 11, 0);
            PhoenixC4Runtime.hide(scene, 26, 1);
        }
    }

    private static boolean reachesPrimaryBranch(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
        int n = scene.battleResultIndex;
        return n >= 0 && n < vqsvBattleEventDescriptor.op47BranchTargets.length && vqsvBattleEventDescriptor.op47BranchTargets[n] == vqsvBattleEventDescriptor.op47BranchTargets[0];
    }

    private static void loadAirshipCutaway(VqsvGameRuntime.Scene scene) {
        scene.markWorldTransition(11, 2, 0);
        scene.loadWorldRoom(11, 2, 351, 98);
        scene.setPlayerPositionApprox(351, 98);
        scene.player.direction = 2;
        scene.player.applyMode(0);
        scene.player.visible = true;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene4 room8 group1 op22 [0,2,351,98,240,320] op6 [11,2,0,0]");
    }

    private static void loadCrashRoom(VqsvGameRuntime.Scene scene) {
        scene.markWorldTransition(7, 6, 0);
        scene.loadWorldRoom(7, 6, 48, 192);
        scene.effect.clearOverlay();
        scene.setPlayerPositionApprox(48, 192);
        scene.player.direction = 1;
        scene.player.applyMode(0);
        scene.player.visible = true;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene11 room2 group2 op22 [1,1,48,192,240,320] op6 [7,6,0,0] implicit scene-state22 overlay reset");
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene=" + n + " room=" + n2 + " group=" + n3 + " op14 " + string);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void show(VqsvGameRuntime.Scene scene, PhoenixC4StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static void reveal(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        Actor actor = scene.actors[n];
        actor.visible = true;
        actor.applyMode(n2);
        actor.direction = n3;
    }

    private static void hide(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n < 0 || n >= scene.actors.length || scene.actors[n] == null) {
            return;
        }
        scene.actors[n].visible = false;
        scene.actors[n].applyMode(n2);
    }

    private static void hide(VqsvGameRuntime.Scene scene, int[] nArray, int n) {
        for (int n2 : nArray) {
            PhoenixC4Runtime.hide(scene, n2, n);
        }
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static final class AirshipBasePursuit
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private AirshipBasePursuit() {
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
                    this.wait = scene.op9SourceEffect("PHC-C4 base pursuit fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    PhoenixC4Runtime.reveal(scene, 11, 0, 1);
                    PhoenixC4Runtime.reveal(scene, 12, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    scene.setPlayerPositionApprox(112, 239);
                    scene.player.direction = 2;
                    scene.player.applyMode(0);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("PHC-C4 base pursuit fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 4: {
                    for (int i = 5; i <= 12; ++i) {
                        scene.op5ActorEffect(1, i, 7, 0, 0);
                    }
                    scene.session.story.trace().add("PORTED source scene4 room8 group1 op72 actors=[5,6,7,8,9,10,11,12] effects=7");
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 6: {
                    this.wait = new Lines(PhoenixC4StoryData.RED_CHALLENGE);
                    return false;
                }
                case 7: {
                    return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE4_ROOM8_GROUP1_RED, "phc-c4-red");
                }
                case 8: {
                    VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE4_ROOM8_GROUP1_RED;
                    vqsvBattleEventDescriptor.consumeOp47(scene);
                    if (!PhoenixC4Runtime.reachesPrimaryBranch(scene, vqsvBattleEventDescriptor)) {
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(PhoenixC4StoryData.AFTER_RED);
                    return false;
                }
                case 10: {
                    scene.op5ActorEffect(0, 0, 10, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 11: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 12: {
                    this.wait = new Lines(PhoenixC4StoryData.ESCAPE_THOUGHT);
                    return false;
                }
                case 13: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 2);
                    return false;
                }
                case 14: {
                    this.wait = new Lines(PhoenixC4StoryData.STOPPED_BY_TEYAQI);
                    return false;
                }
                case 15: {
                    return this.tickBattle(scene, VqsvBattleEventDescriptor.SCENE4_ROOM8_GROUP1_TEYAQI, "phc-c4-teyaqi");
                }
                case 16: {
                    VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE4_ROOM8_GROUP1_TEYAQI;
                    vqsvBattleEventDescriptor.consumeOp47(scene);
                    if (!PhoenixC4Runtime.reachesPrimaryBranch(scene, vqsvBattleEventDescriptor)) {
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 17: {
                    this.wait = new Lines(PhoenixC4StoryData.AFTER_TEYAQI);
                    return false;
                }
                case 18: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 19: {
                    this.wait = scene.op24ViewportShake(1, 2, 4);
                    return false;
                }
                case 20: {
                    this.wait = new DeltaMove(1, 0, -2, 30);
                    return false;
                }
                case 21: {
                    this.wait = new Lines(PhoenixC4StoryData.FIRE_WARNING);
                    return false;
                }
                case 22: {
                    PhoenixC4Runtime.reveal(scene, 13, 2, 1);
                    ++this.phase;
                    return false;
                }
                case 23: {
                    this.wait = new Lines(PhoenixC4StoryData.PHOENIX_ESCAPE);
                    return false;
                }
                case 24: {
                    this.wait = new ActorTimedMove(13, 2, 4, 8);
                    return false;
                }
                case 25: {
                    this.wait = scene.op9SourceEffect("PHC-C4 base terminal fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
            }
            PhoenixC4Runtime.loadAirshipCutaway(scene);
            PhoenixC4Runtime.finish(scene, 4, 8, 1, "airship pursuit handoff to scene11 room2");
            return true;
        }

        private boolean tickBattle(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, String string) {
            if (this.battle == null) {
                BattleRequest battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
                NguyenMocRoutePresentationPolicy.enterBattle(scene, string);
                this.battle = PhoenixC4Runtime.transitionBattle(battleRequest);
            }
            if (!this.battle.tick(scene)) {
                return false;
            }
            this.battle = null;
            NguyenMocRoutePresentationPolicy.resumeWorld(scene, string);
            ++this.phase;
            return false;
        }
    }

    private static final class AirshipReveal
    implements Blocking {
        private int phase;
        private Blocking wait;

        private AirshipReveal() {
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
                    PhoenixC4Runtime.reveal(scene, 10, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("PHC-C4 airship reveal fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 3: {
                    scene.op5ActorEffect(0, 0, 4, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 5: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 6: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(PhoenixC4StoryData.AIRSHIP_REVEAL, 0, 1);
                    return false;
                }
                case 8: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 9: {
                    this.wait = new Lines(PhoenixC4StoryData.AIRSHIP_REVEAL, 1, 3);
                    return false;
                }
                case 10: {
                    this.wait = new CameraMove(157, 104, false, 8);
                    return false;
                }
                case 11: {
                    this.wait = new Lines(PhoenixC4StoryData.AIRSHIP_REVEAL, 3, 16);
                    return false;
                }
                case 12: {
                    this.wait = new Tip("Silia b\u1ed7ng nh\u00edu m\u00e0y.");
                    return false;
                }
                case 13: {
                    this.wait = new Lines(PhoenixC4StoryData.AIRSHIP_REVEAL, 16, 17);
                    return false;
                }
                case 14: {
                    scene.op5ActorEffect(1, 10, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 15: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 16: {
                    this.wait = new Lines(PhoenixC4StoryData.AIRSHIP_REVEAL, 17, 18);
                    return false;
                }
                case 17: {
                    scene.op5ActorEffect(1, 10, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 19: {
                    this.wait = new Lines(PhoenixC4StoryData.AIRSHIP_REVEAL, 18, 29);
                    return false;
                }
                case 20: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 21: {
                    PhoenixC4Runtime.reveal(scene, 27, 0, 1);
                    PhoenixC4Runtime.reveal(scene, 28, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 22: {
                    this.wait = new Delay(30);
                    return false;
                }
                case 23: {
                    PhoenixC4Runtime.hide(scene, new int[]{6, 7, 13, 20, 21, 22, 27, 28}, 1);
                    ++this.phase;
                    return false;
                }
                case 24: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 25: {
                    this.wait = scene.op9SourceEffect("PHC-C4 Silia flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 26: {
                    PhoenixC4Runtime.hide(scene, 10, 1);
                    ++this.phase;
                    return false;
                }
                case 27: {
                    scene.op5ActorEffect(1, 11, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 28: {
                    this.wait = scene.op24ViewportShake(0, 2, 4);
                    return false;
                }
                case 29: {
                    this.wait = new CameraMove(0, 0, true, 8);
                    return false;
                }
                case 30: {
                    this.wait = new Tip("Nhanh \u0111\u1ebfn xem Sophie th\u1ebf n\u00e0o.");
                    return false;
                }
            }
            PhoenixC4Runtime.finish(scene, 11, 2, 0, "Silia reveal and Sophie attack");
            return true;
        }
    }

    private static final class CrashHandoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private CrashHandoff() {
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
                    scene.text = TextBox.box(20, 90, 200, 100, "Phi Kh\u00f4ng \u0110\u0129nh n\u1ed5 m\u1ea1nh. H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng c\u1ee9u Sophie bay \u0111i, Neil c\u0169ng nhanh ch\u00f3ng nh\u1ea3y m\u1ea1nh l\u00ean t\u1ea7ng m\u00e2y.", true);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 1: {
                    this.wait = new Lines(PhoenixC4StoryData.CRASH_LANDING);
                    return false;
                }
                case 2: {
                    this.wait = new CameraMove(321, 65, false, 8);
                    return false;
                }
                case 3: {
                    this.wait = new CameraMove(0, 0, true, 8);
                    return false;
                }
                case 4: {
                    this.wait = new Lines(PhoenixC4StoryData.HEAVEN_SILENCE);
                    return false;
                }
                case 5: {
                    if (scene.session.story.mainTaskProgress != 32) {
                        throw new IllegalStateException("PHC-C4 task33 expected task32 actual=" + scene.session.story.mainTaskProgress);
                    }
                    scene.sourceSetMainTaskProgress(33, "scene7 room6 group4 op45");
                    this.wait = new Tip("T\u00ecm ki\u1ebfm Sophie.");
                    return false;
                }
                case 6: {
                    this.wait = new Tip("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    return false;
                }
            }
            PhoenixC4Runtime.finish(scene, 7, 6, 4, "task32->33 terminal handoff");
            return true;
        }
    }

    private static final class SophieRescue
    implements Blocking {
        private int phase;
        private Blocking wait;

        private SophieRescue() {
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
                    this.wait = scene.op9SourceEffect("PHC-C4 Sophie rescue fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    scene.setPlayerPositionApprox(160, 160);
                    scene.player.direction = 3;
                    scene.player.applyMode(0);
                    PhoenixC4Runtime.reveal(scene, 11, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("PHC-C4 Sophie rescue fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    this.wait = new Tip("Sophie l\u00fac n\u00e0y \u0111ang b\u1ea7n th\u1ea7n r\u01a1i l\u1ec7.");
                    return false;
                }
                case 4: {
                    scene.player.direction = 2;
                    ++this.phase;
                    return false;
                }
                case 5: {
                    scene.player.direction = 1;
                    ++this.phase;
                    return false;
                }
                case 6: {
                    scene.player.direction = 0;
                    ++this.phase;
                    return false;
                }
                case 7: {
                    scene.player.direction = 3;
                    ++this.phase;
                    return false;
                }
                case 8: {
                    this.wait = new Lines(PhoenixC4StoryData.SOPHIE_RESCUE, 0, 2);
                    return false;
                }
                case 9: {
                    scene.op5ActorEffect(1, 11, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 10: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 11: {
                    this.wait = new Lines(PhoenixC4StoryData.SOPHIE_RESCUE, 2, 3);
                    return false;
                }
                case 12: {
                    this.wait = scene.op9SourceEffect("PHC-C4 Sophie rescue flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 13: {
                    PhoenixC4Runtime.reveal(scene, 26, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = new Lines(PhoenixC4StoryData.SOPHIE_RESCUE, 3, 4);
                    return false;
                }
                case 15: {
                    this.wait = new ActorTimedMove(11, 1, 4, 4);
                    return false;
                }
                case 16: {
                    PhoenixC4Runtime.hide(scene, 11, 0);
                    ++this.phase;
                    return false;
                }
                case 17: {
                    PhoenixC4Runtime.hide(scene, 26, 1);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = new Tip("V\u1ed9i v\u00e0ng t\u1eeb h\u01b0\u1edbng c\u1eeda s\u1ed5 nh\u1ea3y ra ngo\u00e0i.");
                    return false;
                }
            }
            PhoenixC4Runtime.finish(scene, 11, 2, 1, "Sophie rescue and window escape");
            return true;
        }
    }

    private static final class CrashTransition
    implements Blocking {
        private int phase;
        private Blocking wait;

        private CrashTransition() {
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
                this.wait = scene.op9SourceEffect("PHC-C4 crash transition fade-out", 2, 0, 0, 0, 0, 0);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            PhoenixC4Runtime.loadCrashRoom(scene);
            PhoenixC4Runtime.finish(scene, 11, 2, 2, "airship crash handoff to scene7 room6");
            return true;
        }
    }

    private static final class CameraMove
    implements Blocking {
        private final int x;
        private final int y;
        private final boolean player;
        private final int speed;

        private CameraMove(int n, int n2, boolean bl, int n3) {
            this.x = n;
            this.y = n2;
            this.player = bl;
            this.speed = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            int n = this.player ? scene.player.x : this.x;
            int n2 = this.player ? scene.player.y : this.y;
            VqsvSceneView.moveCameraToward(scene, n, n2, this.speed);
            return VqsvSceneView.cameraCenteredOn(scene, n, n2);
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
            this.remaining = Math.max(0, n4);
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

    private static final class DeltaMove
    implements Blocking {
        private final int actorId;
        private final int dx;
        private final int dy;
        private int remaining;

        private DeltaMove(int n, int n2, int n3, int n4) {
            this.actorId = n;
            this.dx = n2;
            this.dy = n3;
            this.remaining = Math.max(0, n4);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.remaining-- <= 0) {
                return true;
            }
            Actor actor = scene.actors[this.actorId];
            actor.x += this.dx;
            actor.y += this.dy;
            return false;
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
        private final PhoenixC4StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(PhoenixC4StoryData.Line line) {
            this(new PhoenixC4StoryData.Line[]{line}, 0, 1);
        }

        private Lines(PhoenixC4StoryData.Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(PhoenixC4StoryData.Line[] lineArray, int n, int n2) {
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
            PhoenixC4Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

