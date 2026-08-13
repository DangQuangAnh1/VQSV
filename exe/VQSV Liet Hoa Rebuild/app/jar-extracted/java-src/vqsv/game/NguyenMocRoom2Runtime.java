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
import vqsv.game.Scene1ThreeMapInteractionRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocRoom2Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 3;
    private static final int ROOM = 2;
    private static final int LIAN_GROUP = 0;
    private static final int LIAN_ACTOR = 23;
    private static final int KEYED_CHEST_ACTOR = 13;
    private static final int FREE_CHEST_ACTOR = 14;
    private static final int GOLDEN_KEY_ITEM = 17;
    private Blocking event;
    private boolean started;

    NguyenMocRoom2Runtime() {
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-room2");
            scene.session.story.trace().add("PORTED source NMC-C1-I3 room2 runtime active map48 actors=29 room3-frontier=locked");
        }
        NguyenMocRoom2Runtime.syncChestVisuals(scene);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        Blocking blocking = NguyenMocRoom2Runtime.tryStartKeyedChest(scene);
        if (blocking == null) {
            blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 14, 1, 4);
        }
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (!NguyenMocRoom2Runtime.lianComplete(scene) && scene.actorActivationRequested(23)) {
            scene.consumeActorActivation();
            this.event = new LianEvent();
            return false;
        }
        if (NguyenMocRoom2Runtime.lianComplete(scene) && scene.actorActivationRequested(23)) {
            this.event = new VqsvSourceNpcDialogueFlow(23, 94, "Lian", "Hoan ngh\u00eanh \u0111\u1ebfn Nguy\u00ean M\u1ed9c Th\u00e0nh!");
            return false;
        }
        if (NguyenMocRoom2Runtime.tryRoomTransitions(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        NguyenMocRoom2Runtime.tryRoomTransitions(scene);
        return false;
    }

    private static boolean tryRoomTransitions(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(0, 3, 3, 1, 48)) {
            return true;
        }
        return scene.trySourceTransition(1, 1, 3, 3, 0);
    }

    private static boolean lianComplete(VqsvGameRuntime.Scene scene) {
        return scene.session.story.eventState.sourceEventStateComplete(3, 2, 0);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static Blocking tryStartKeyedChest(VqsvGameRuntime.Scene scene) {
        if (((VqsvPanelRuntime)scene.session.runtime.ui).visible || !scene.chestActivationRequested(13)) {
            return null;
        }
        return new KeyedChestEvent();
    }

    private static void syncChestVisuals(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 14);
        if (NguyenMocRoom2Runtime.chestOpened(scene, 13) && 13 < scene.actors.length && scene.actors[13] != null) {
            scene.actors[13].applyMode(1);
        }
    }

    private static boolean chestOpened(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.world.openedChests.contains(NguyenMocRoom2Runtime.chestKey(n));
    }

    private static String chestKey(int n) {
        return "3:2:" + n;
    }

    private static void faceActorTowardPlayer(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = scene.actors[n];
        if (actor == null || actor.spriteIndex > 85) {
            return;
        }
        actor.direction = NguyenMocRoom2Runtime.oppositeDirection(scene.player.direction);
        actor.applyMode(0);
        scene.session.story.trace().add("PORTED source scene3 room2 actor=" + n + " faces player before op4 direction=" + actor.direction);
    }

    private static int oppositeDirection(int n) {
        switch (n) {
            case 0: {
                return 2;
            }
            case 2: {
                return 0;
            }
            case 3: {
                return 1;
            }
            case 1: {
                return 3;
            }
        }
        return n;
    }

    private static final class LianEvent
    implements Blocking {
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        private int phase;

        private LianEvent() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    scene.stopPlayerForSourceEvent();
                    scene.session.world.worldEventActor = 23;
                    NguyenMocRoom2Runtime.faceActorTowardPlayer(scene, 23);
                    scene.text = TextBox.dialog(scene.font, "Lian", "Kh\u00e1ch t\u1eeb n\u01a1i xa \u0111\u1ebfn \u00e0? Cho ta coi s\u1ee7ng v\u1eadt ng\u01b0\u01a1i \u0111ang c\u00f3.", -1, 0);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE3_ROOM2_GROUP0_LIAN.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "room2-Lian");
                        this.battle = NguyenMocRoom2Runtime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "room2-Lian");
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    VqsvBattleEventDescriptor.SCENE3_ROOM2_GROUP0_LIAN.consumeOp47(scene);
                    if (scene.battleResultIndex != 0) {
                        scene.session.story.trace().add("PORTED source scene3 room2 group0 non-victory gives no reward/completion; retry remains active");
                        return true;
                    }
                    this.phase = 3;
                    return false;
                }
                case 3: {
                    scene.text = TextBox.dialog(scene.font, "Lian", "Hoan ngh\u00eanh \u0111\u1ebfn Nguy\u00ean M\u1ed9c Th\u00e0nh, nh\u1eefng th\u1ee9 n\u00e0y t\u1eb7ng ng\u01b0\u01a1i coi nh\u01b0 l\u1ec5 g\u1eb7p m\u1eb7t.", -1, 0);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 4;
                    return false;
                }
                case 4: {
                    this.wait = scene.op17Item(0, 2, 1);
                    this.phase = 5;
                    return false;
                }
            }
            scene.session.story.eventState.op14CompleteEvent(3, 2, 0);
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PORTED source scene3 room2 group0 op14 complete once after reward item2 x1");
            return true;
        }
    }

    private static final class KeyedChestEvent
    implements Blocking {
        private Blocking wait;
        private boolean started;

        private KeyedChestEvent() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.consumeActorActivation();
                scene.stopPlayerForSourceEvent();
                scene.session.world.worldEventActor = 13;
                String string = NguyenMocRoom2Runtime.chestKey(13);
                if (NguyenMocRoom2Runtime.chestOpened(scene, 13)) {
                    scene.text = TextBox.openBox("B\u1ea3o r\u01b0\u01a1ng n\u00e0y \u0111\u00e3 tr\u1ed1ng");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source game.j.w keyed chest-empty key=" + string);
                    return false;
                }
                if (VqsvSourceOps.sourceMaterialCount(scene, 17) < 1) {
                    scene.text = TextBox.openBox("Kh\u00f4ng c\u00f3 c\u00e1i ch\u00eca kh\u00f3a, c\u00f3 th\u1ec3 \u0111\u1ebfn t\u00e0i li\u1ec7u c\u1eeda h\u00e0ng mua s\u1eafm");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source game.j.w keyed chest missing canonical=[category2,item17,quantity1] key=" + string);
                    return false;
                }
                if (scene.actors[13] != null) {
                    scene.actors[13].applyMode(1);
                }
                scene.session.world.openedChests.add(string);
                VqsvSourceOps.sourceRemoveMaterial(scene, 17, 1);
                this.wait = scene.op17Item(0, 2, 2);
                scene.session.story.trace().add("PORTED source game.j.w keyed chest-open key=" + string + " consumed=[category2,item17,quantity1] reward=[category0,item2,quantity2]");
                return false;
            }
            return this.wait == null || this.wait.tick(scene);
        }
    }
}

