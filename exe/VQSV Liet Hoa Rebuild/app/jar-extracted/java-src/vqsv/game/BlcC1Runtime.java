/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.BlcC1StoryData;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.Delay;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Sc8TomasPortalRuntime;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSceneView;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.XhtC4Runtime;
import vqsv.pet.PetState;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class BlcC1Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int FRUIT_FLAG = 20;
    private static final int[] FRUIT_TASKS = new int[]{24, 25, 26, 27};
    private static final int[] FRUIT_GROUPS = new int[]{0, 1, 2, 3};
    private static final int[] FRUIT_REWARD_ITEMS = new int[]{5, 2, 13};
    private static final int[] FRUIT_REWARD_QUANTITIES = new int[]{3, 2, 2};
    private static final VqsvSourceNpcDispatchFlow.Entry[] CRASH_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(22, 56, "Karen", "M\u01b0\u1eddi s\u00e1u n\u0103m tr\u01b0\u1edbc, trong tr\u1eadn \u0111\u00e1nh Thi\u00ean Gi\u1edbi \u0111\u00e3 b\u1ecb tr\u1ecdng th\u01b0\u01a1ng \u0111\u1ebfn gi\u1edd v\u1eabn c\u00f2n d\u1ea5u v\u1ebft."), VqsvSourceNpcDispatchFlow.ordinary(24, 62, "MeterLu", "D\u01b0\u1edbi \u0111\u00e2y ch\u00ednh l\u00e0 Th\u00e1nh \u0111i\u1ec7n Thi\u00ean Gi\u1edbi.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] LOWER_LEFT_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(17, 73, "YaQila", "K\u1ebft qu\u1ea3... Th\u1eadt l\u00e0 may m\u1eafn n\u1ed1i ti\u1ebfp may m\u1eafn")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] LEFT_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(22, 54, "Zuzu", "B\u1ea1ch Long Th\u1ea7n l\u00e0 v\u1ecb th\u1ea7n duy nh\u1ea5t m\u00e0 ch\u00fang ta th\u1edd ph\u1ee5ng.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] TEMPLE_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.ordinary(16, 59, "Doranle", "K\u1ef3 th\u1eadt Thi\u00ean \u0110\u1ecba kh\u00f4ng ph\u1ea3i m\u1ed9t tr\u0103m n\u0103m m\u1edbi c\u00f3 th\u1ec3 li\u00ean th\u00f4ng m\u1ed9t l\u1ea7n. N\u1ebfu c\u00f3 th\u1ec3 t\u1eadp h\u1ee3p \u0111\u1ee7 3 v\u1ecb th\u00e1nh th\u00fa Thi\u00ean Gi\u1edbi, th\u1ea7n quan Thi\u00ean Gi\u1edbi c\u00f3 th\u1ec3 ph\u00e1t \u0111\u1ed9ng kh\u00f4ng gian truy\u1ec1n t\u1ed1ng thu\u1eadt \u0111\u1ec3 Thi\u00ean \u0110\u1ecba li\u00ean th\u00f4ng. Nh\u01b0nng n\u1ebfu l\u00e0m \u0111i\u1ec1u n\u00e0y c\u00f3 th\u1ec3 s\u1ebd ph\u1ea3i ch\u1ecbu s\u1ef1 tr\u1eebng ph\u1ea1t, m\u1ed9t c\u00e1i gi\u00e1 r\u1ea5t l\u1edbn \u0111\u1ec3 \u0111\u00e1nh \u0111\u1ed5i \u0111\u01b0\u1ee3c."), VqsvSourceNpcDispatchFlow.ordinary(17, 60, "Camille", "Thi\u00ean Gi\u1edbi V\u01b0\u01a1ng L\u00f4i D\u1ea1 b\u1ec7 h\u1ea1 c\u00f3 2 ng\u01b0\u1eddi con trai nh\u01b0ng \u0111\u1ec1u l\u1ea7n l\u01b0\u1ee3t b\u1ecb ti\u00eau vong. C\u00f2n 1 n\u1eef nhi l\u1ea1i m\u1ea5t t\u00edch. Th\u1eadt \u0111\u00e1ng ti\u1ebfc h\u1ecd c\u00f2n qu\u00e1 tr\u1ebb \u0111\u1ec3 g\u00e1nh v\u00e1c s\u1ee9 m\u1ec7nh n\u1eb7ng n\u1ec1."), VqsvSourceNpcDispatchFlow.ordinary(19, 126, "Tomas", "Ch\u00fang ta \u0111\u1ec1u mang huy\u1ebft th\u1ed1ng Thi\u00ean Gi\u1edbi, ch\u1ec9 c\u1ea7n huy v\u0169 c\u00e1nh, l\u00e0 c\u00f3 th\u1ec3 bay l\u01b0\u1ee3n.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] SHOP_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.service(1, 14, "ABell", "Hoan ngh\u00eanh.", VqsvSourceNpcDispatchFlow.Continuation.WORLD_ITEM_SHOP), VqsvSourceNpcDispatchFlow.service(2, 14, "Dbell", "Hoan ngh\u00eanh.", VqsvSourceNpcDispatchFlow.Continuation.WORLD_MATERIAL_SHOP), VqsvSourceNpcDispatchFlow.service(3, 14, "Lily", "Hoan ngh\u00eanh.", VqsvSourceNpcDispatchFlow.Continuation.PET_BANK)};
    private Blocking event;
    private final XhtC4Runtime xhtC4;
    private final Sc8TomasPortalRuntime tomasPortal;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean templeRevealLatched;
    private boolean templeFollowupLatched;
    private boolean gymBarrierLatched;
    private boolean routeBarrierLatched;

    BlcC1Runtime() {
        this(new XhtC4Runtime(), new Sc8TomasPortalRuntime());
    }

    BlcC1Runtime(XhtC4Runtime xhtC4Runtime) {
        this(xhtC4Runtime, new Sc8TomasPortalRuntime());
    }

    BlcC1Runtime(XhtC4Runtime xhtC4Runtime, Sc8TomasPortalRuntime sc8TomasPortalRuntime) {
        this.xhtC4 = xhtC4Runtime;
        this.tomasPortal = sc8TomasPortalRuntime;
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 7 && n2 == 6) {
            return BlcC1Runtime.complete(scene, 7, 6, 4);
        }
        return n == 7 && (n2 == 2 || n2 == 3 || n2 == 5) || n == 11 && (n2 == 3 || n2 == 28);
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null || this.tomasPortal.blocksPanelForAtomicEvent();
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
            BlcC1Runtime.reconcileRoomEntry(scene);
            this.xhtC4.reconcileSharedRoom(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-blc-c1");
            scene.session.story.trace().add("PORTED source BLC-C1 runtime active scene=" + n + " room=" + n2);
            if (n == 7 && n2 == 3 && BlcC1Runtime.complete(scene, 7, 6, 4) && !BlcC1Runtime.complete(scene, 7, 3, 2)) {
                this.start(scene, new SophieReveal());
            } else if (n == 7 && n2 == 2 && BlcC1Runtime.complete(scene, 7, 3, 2) && !BlcC1Runtime.complete(scene, 7, 2, 1)) {
                this.start(scene, new CityArrival());
            }
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                BlcC1Runtime.reconcileRoomEntry(scene);
                this.xhtC4.reconcileSharedRoom(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 7 && n2 == 6) {
            return this.tickCrashRoom(scene);
        }
        if (n == 7 && n2 == 5) {
            return this.tickLowerLeft(scene);
        }
        if (n == 7 && n2 == 3) {
            return this.tickLeftApproach(scene);
        }
        if (n == 7 && n2 == 2) {
            return this.tickCity(scene);
        }
        if (n == 11 && n2 == 3) {
            return this.tickTemple(scene);
        }
        return this.tickShop(scene);
    }

    private boolean tickCrashRoom(VqsvGameRuntime.Scene scene) {
        int n;
        if (BlcC1Runtime.tryTransition(scene, 0, 0, 7, 5, 5)) {
            return false;
        }
        if (scene.actorActivationRequested(22) && (n = BlcC1Runtime.availableFruitOffer(scene)) >= 0) {
            this.start(scene, new FruitOffer(n));
            return false;
        }
        if (!BlcC1Runtime.complete(scene, 7, 6, 5) && scene.actorActivationRequested(24)) {
            this.start(scene, new TrainerBattle(7, 6, 5, BlcC1StoryData.METERLU_CHALLENGE, VqsvBattleEventDescriptor.SCENE7_ROOM6_GROUP5_METERLU, 12, 1));
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, CRASH_NPCS);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return BlcC1Runtime.tryTransition(scene, 0, 0, 7, 5, 5);
    }

    private boolean tickLowerLeft(VqsvGameRuntime.Scene scene) {
        if (BlcC1Runtime.tryLowerLeftTransitions(scene)) {
            return false;
        }
        if (!BlcC1Runtime.complete(scene, 7, 5, 0) && scene.actorActivationRequested(16)) {
            this.start(scene, new TrainerBattle(7, 5, 0, BlcC1StoryData.YAQILA_CHALLENGE, VqsvBattleEventDescriptor.SCENE7_ROOM5_GROUP0_YAQILA, 5, 1));
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, LOWER_LEFT_NPCS);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        return BlcC1Runtime.tryLowerLeftTransitions(scene);
    }

    private boolean tickLeftApproach(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (BlcC1Runtime.tryLeftTransitions(scene)) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(80, 0, 48, 32);
        if (!bl) {
            this.routeBarrierLatched = false;
        }
        if (!this.routeBarrierLatched && bl && !BlcC1Runtime.complete(scene, 7, 3, 3)) {
            this.routeBarrierLatched = true;
            this.start(scene, new PushbackBarrier(BlcC1StoryData.ROUTE_BARRIER));
            return false;
        }
        if (scene.actorActivationRequested(22)) {
            int n = scene.sourceBranchTaskStatus(22);
            if (n < 0 && !BlcC1Runtime.complete(scene, 7, 3, 0)) {
                this.start(scene, new Task22Offer());
                return false;
            }
            if (n == 1 && !BlcC1Runtime.complete(scene, 7, 3, 1) && BlcC1Runtime.task22ObjectiveReady(scene)) {
                this.start(scene, new Task22Completion());
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, LEFT_NPCS)) != null) {
            this.start(scene, blocking);
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayer();
        if (BlcC1Runtime.tryLeftTransitions(scene)) {
            return false;
        }
        bl = scene.playerIntersectsSourceRect(80, 0, 48, 32);
        if (!bl) {
            this.routeBarrierLatched = false;
        }
        if (!this.routeBarrierLatched && bl && !BlcC1Runtime.complete(scene, 7, 3, 3)) {
            this.routeBarrierLatched = true;
            this.start(scene, new PushbackBarrier(BlcC1StoryData.ROUTE_BARRIER));
        }
        return false;
    }

    private boolean tickCity(VqsvGameRuntime.Scene scene) {
        if (this.xhtC4.tryHandleCity(scene)) {
            return false;
        }
        if (this.tomasPortal.tryHandlePast(scene)) {
            return false;
        }
        if (BlcC1Runtime.tryCityTransitions(scene)) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(0, 0, 96, 80);
        if (!bl) {
            this.gymBarrierLatched = false;
        }
        if (!this.gymBarrierLatched && bl && !BlcC1Runtime.complete(scene, 7, 2, 7)) {
            this.gymBarrierLatched = true;
            this.start(scene, new PushbackBarrier(BlcC1StoryData.GYM_BARRIER));
            return false;
        }
        if (scene.actorActivationRequested(76)) {
            this.start(scene, new LeitaTempleEscort());
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        if (this.xhtC4.tryHandleCity(scene)) {
            return false;
        }
        if (this.tomasPortal.tryHandlePast(scene)) {
            return false;
        }
        if (BlcC1Runtime.tryCityTransitions(scene)) {
            return false;
        }
        bl = scene.playerIntersectsSourceRect(0, 0, 96, 80);
        if (!bl) {
            this.gymBarrierLatched = false;
        }
        if (!this.gymBarrierLatched && bl && !BlcC1Runtime.complete(scene, 7, 2, 7)) {
            this.gymBarrierLatched = true;
            this.start(scene, new PushbackBarrier(BlcC1StoryData.GYM_BARRIER));
        }
        return false;
    }

    private boolean tickTemple(VqsvGameRuntime.Scene scene) {
        if (BlcC1Runtime.tryTransition(scene, 0, 2, 7, 2, 7)) {
            return false;
        }
        boolean bl = scene.playerIntersectsSourceRect(225, 272, 32, 32);
        if (!bl) {
            this.templeRevealLatched = false;
        }
        if (!this.templeRevealLatched && bl && BlcC1Runtime.complete(scene, 7, 2, 1) && !BlcC1Runtime.complete(scene, 11, 3, 2)) {
            this.templeRevealLatched = true;
            this.start(scene, new TempleReveal());
            return false;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(191, 288, 96, 16);
        if (!bl2) {
            this.templeFollowupLatched = false;
        }
        if (!this.templeFollowupLatched && bl2 && BlcC1Runtime.complete(scene, 11, 3, 2) && !BlcC1Runtime.complete(scene, 11, 3, 3)) {
            this.templeFollowupLatched = true;
            this.start(scene, new TomasFollowup());
            return false;
        }
        int n = BlcC1Runtime.requestedFruitCompletion(scene);
        if (n >= 0) {
            this.start(scene, new FruitCompletion(n));
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, TEMPLE_NPCS);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return BlcC1Runtime.tryTransition(scene, 0, 2, 7, 2, 7);
    }

    private boolean tickShop(VqsvGameRuntime.Scene scene) {
        if (BlcC1Runtime.tryTransition(scene, 0, 2, 7, 2, 6)) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, SHOP_NPCS);
        if (blocking != null) {
            this.start(scene, blocking);
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return BlcC1Runtime.tryTransition(scene, 0, 2, 7, 2, 6);
    }

    private static boolean tryLowerLeftTransitions(VqsvGameRuntime.Scene scene) {
        return BlcC1Runtime.tryTransition(scene, 4, 0, 7, 3, 2) || BlcC1Runtime.tryTransition(scene, 5, 2, 7, 6, 0);
    }

    private static boolean tryLeftTransitions(VqsvGameRuntime.Scene scene) {
        return BlcC1Runtime.tryTransition(scene, 0, 3, 7, 2, 9) || BlcC1Runtime.complete(scene, 7, 3, 3) && BlcC1Runtime.tryTransition(scene, 1, 0, 7, 4, 0) || BlcC1Runtime.tryTransition(scene, 2, 2, 7, 5, 4);
    }

    private static boolean tryCityTransitions(VqsvGameRuntime.Scene scene) {
        return BlcC1Runtime.complete(scene, 7, 2, 7) && BlcC1Runtime.tryTransition(scene, 5, 0, 9, 7, 5) || BlcC1Runtime.tryTransition(scene, 8, 2, 7, 1, 5) || BlcC1Runtime.tryTransition(scene, 9, 1, 7, 3, 0) || BlcC1Runtime.tryTransition(scene, 10, 3, 7, 7, 0) || BlcC1Runtime.tryTransition(scene, 7, 0, 11, 3, 0) || BlcC1Runtime.tryTransition(scene, 6, 0, 11, 28, 0);
    }

    private static boolean tryTransition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        return scene.trySourceTransition(n, n2, n3, n4, n5);
    }

    private static int availableFruitOffer(VqsvGameRuntime.Scene scene) {
        if (scene.sourceBranchTaskStatus(24) < 0 && !BlcC1Runtime.complete(scene, 7, 6, 0)) {
            return 0;
        }
        if (BlcC1Runtime.complete(scene, 11, 3, 0) && scene.sourceBranchTaskStatus(25) < 0 && !BlcC1Runtime.complete(scene, 7, 6, 1)) {
            return 1;
        }
        if (BlcC1Runtime.complete(scene, 11, 3, 1) && scene.sourceBranchTaskStatus(26) < 0 && !BlcC1Runtime.complete(scene, 7, 6, 2)) {
            return 2;
        }
        if (BlcC1Runtime.complete(scene, 7, 8, 0) && scene.sourceBranchTaskStatus(27) < 0 && !BlcC1Runtime.complete(scene, 7, 6, 3)) {
            return 3;
        }
        return -1;
    }

    private static int requestedFruitCompletion(VqsvGameRuntime.Scene scene) {
        if (!scene.session.world.sourceWorldFlags.contains(20)) {
            return -1;
        }
        if (scene.actorActivationRequested(16) && scene.sourceBranchTaskStatus(24) == 1 && !BlcC1Runtime.complete(scene, 11, 3, 0)) {
            return 0;
        }
        if (scene.actorActivationRequested(17) && scene.sourceBranchTaskStatus(25) == 1 && !BlcC1Runtime.complete(scene, 11, 3, 1)) {
            return 1;
        }
        if (scene.actorActivationRequested(23) && scene.sourceBranchTaskStatus(27) == 1 && !BlcC1Runtime.complete(scene, 11, 3, 6)) {
            return 2;
        }
        return -1;
    }

    private static boolean task22ObjectiveReady(VqsvGameRuntime.Scene scene) {
        boolean[] blArray = new boolean[4];
        for (PetState petState : scene.session.pets.roster) {
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
            if (battleSpeciesRow == null || battleSpeciesRow.element < 0 || battleSpeciesRow.element >= blArray.length) continue;
            blArray[battleSpeciesRow.element] = true;
        }
        for (Object object : (Object)blArray) {
            if (object != false) continue;
            return false;
        }
        return true;
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source BLC-C1 event=[" + n + "," + n2 + "," + n3 + "] op14 " + string);
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 7 && n2 == 3) {
            if (BlcC1Runtime.complete(scene, 7, 3, 2)) {
                BlcC1Runtime.hide(scene, 23, 1);
                BlcC1Runtime.hide(scene, 24, 1);
                BlcC1Runtime.reveal(scene, 25, 0, 3);
            }
            return;
        }
        if (n == 7 && n2 == 2 && BlcC1Runtime.complete(scene, 7, 2, 1)) {
            BlcC1Runtime.reveal(scene, 60, 2, 0);
            BlcC1Runtime.hide(scene, 61, 0);
            return;
        }
        if (n == 11 && n2 == 3 && BlcC1Runtime.complete(scene, 11, 3, 2)) {
            BlcC1Runtime.hide(scene, 18, 0);
            BlcC1Runtime.hide(scene, 20, 0);
            BlcC1Runtime.hide(scene, 21, 0);
            BlcC1Runtime.hide(scene, 22, 0);
        }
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

    private static void show(VqsvGameRuntime.Scene scene, BlcC1StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static boolean reachesPrimaryBranch(VqsvGameRuntime.Scene scene, VqsvBattleEventDescriptor vqsvBattleEventDescriptor) {
        int n = scene.battleResultIndex;
        return n >= 0 && n < vqsvBattleEventDescriptor.op47BranchTargets.length && vqsvBattleEventDescriptor.op47BranchTargets[n] == vqsvBattleEventDescriptor.op47BranchTargets[0];
    }

    private void clearLatches() {
        this.templeRevealLatched = false;
        this.templeFollowupLatched = false;
        this.gymBarrierLatched = false;
        this.routeBarrierLatched = false;
    }

    private static final class SophieReveal
    implements Blocking {
        private int phase;
        private Blocking wait;

        private SophieReveal() {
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
                    BlcC1Runtime.reveal(scene, 23, 0, 1);
                    BlcC1Runtime.reveal(scene, 24, 0, 2);
                    BlcC1Runtime.reveal(scene, 25, 0, 3);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new Lines(BlcC1StoryData.SOPHIE_REVEAL, 0, 1);
                    return false;
                }
                case 2: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 28);
                    return false;
                }
                case 3: {
                    this.wait = scene.op10PlayerTimedAction(1, 4, 16);
                    return false;
                }
                case 4: {
                    scene.player.applyMode(0);
                    scene.player.direction = 2;
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BlcC1StoryData.SOPHIE_REVEAL, 1, 3);
                    return false;
                }
                case 6: {
                    BlcC1Runtime.reveal(scene, 24, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BlcC1StoryData.SOPHIE_REVEAL, 3, 11);
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(1, 24, 13, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 10: {
                    this.wait = new Lines(BlcC1StoryData.SOPHIE_REVEAL, 11, 23);
                    return false;
                }
                case 11: {
                    scene.op5ActorEffect(1, 24, 5, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 13: {
                    this.wait = new Lines(BlcC1StoryData.SOPHIE_REVEAL, 23, 26);
                    return false;
                }
                case 14: {
                    this.wait = new ActorTimedMove(24, 0, 4, 4);
                    return false;
                }
                case 15: {
                    BlcC1Runtime.hide(scene, 24, 1);
                    BlcC1Runtime.hide(scene, 23, 1);
                    ++this.phase;
                    return false;
                }
                case 16: {
                    scene.sourceSetMainTaskProgress(34, "BLC-C1 scene7 room3 group2 op45");
                    this.wait = new Tip("\u0110\u1ebfn [V\u0129nh H\u1eb1ng \u0110\u00edch Kinh Phi\u00ean] th\u0103m d\u00f2 t\u00ecnh h\u00ecnh.");
                    return false;
                }
                case 17: {
                    this.wait = new Tip("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    return false;
                }
            }
            BlcC1Runtime.finish(scene, 7, 3, 2, "Sophie reveal installs task34");
            return true;
        }
    }

    private static final class CityArrival
    implements Blocking {
        private int phase;
        private Blocking wait;

        private CityArrival() {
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
                    this.wait = scene.op9SourceEffect("BLC-C1 city fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    BlcC1Runtime.reveal(scene, 60, 2, 0);
                    BlcC1Runtime.reveal(scene, 61, 0, 1);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    scene.setPlayerPositionApprox(168, 225);
                    scene.player.applyMode(0);
                    scene.player.direction = 1;
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("BLC-C1 city fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 4: {
                    this.wait = new CameraMove(60, false, 4);
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BlcC1StoryData.CITY_ARRIVAL, 0, 1);
                    return false;
                }
                case 6: {
                    this.wait = new Tip("Sophie b\u1ed7ng b\u1eadt c\u01b0\u1eddi.");
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BlcC1StoryData.CITY_ARRIVAL, 1, 6);
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(0, 0, 1, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 10: {
                    this.wait = new Lines(BlcC1StoryData.CITY_ARRIVAL, 6, 7);
                    return false;
                }
                case 11: {
                    this.wait = new CameraMove(-1, true, 4);
                    return false;
                }
                case 12: {
                    this.wait = new ActorTimedMove(61, 0, 4, 4);
                    return false;
                }
                case 13: {
                    BlcC1Runtime.hide(scene, 61, 0);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = new Tip("\u0110\u1ebfn Th\u00e1nh \u0110i\u1ec7n.");
                    return false;
                }
            }
            BlcC1Runtime.finish(scene, 7, 2, 1, "city arrival tableau");
            return true;
        }
    }

    private static final class FruitOffer
    implements Blocking {
        private final int index;
        private int phase;
        private Blocking wait;

        private FruitOffer(int n) {
            this.index = n;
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
            scene2.stopPlayerForSourceEvent();
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BlcC1StoryData.FRUIT_OFFERS[this.index]);
                    return false;
                }
                case 1: {
                    ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, FRUIT_TASKS[this.index], false);
                    this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                    return false;
                }
                case 2: {
                    if (scene2.sourceBranchTaskStatus(FRUIT_TASKS[this.index]) != 1) {
                        return true;
                    }
                    this.wait = new Lines(BlcC1StoryData.FRUIT_ACCEPT[this.index]);
                    return false;
                }
                case 3: {
                    scene2.session.world.sourceWorldFlags.add(20);
                    this.wait = new Tip("\u0110\u1ea1t \u0111\u01b0\u1ee3c: Qu\u1ea3 may m\u1eafn");
                    return false;
                }
                case 4: {
                    this.wait = new Tip(BlcC1StoryData.FRUIT_OBJECTIVES[this.index]);
                    return false;
                }
                case 5: {
                    this.wait = new Tip("Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 c\u1eadp nh\u1eadt, vui l\u00f2ng \u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                    return false;
                }
            }
            BlcC1Runtime.finish(scene2, 7, 6, FRUIT_GROUPS[this.index], "task" + FRUIT_TASKS[this.index] + " offer and world flag20");
            return true;
        }
    }

    private static final class TrainerBattle
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final BlcC1StoryData.Line challenge;
        private final VqsvBattleEventDescriptor descriptor;
        private final int rewardItem;
        private final int rewardQuantity;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private TrainerBattle(int n, int n2, int n3, BlcC1StoryData.Line line, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, int n4, int n5) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.challenge = line;
            this.descriptor = vqsvBattleEventDescriptor;
            this.rewardItem = n4;
            this.rewardQuantity = n5;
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
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "blc-c1-trainer");
                    this.battle = BlcC1Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "blc-c1-trainer");
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.descriptor.consumeOp47(scene);
                if (!BlcC1Runtime.reachesPrimaryBranch(scene, this.descriptor)) {
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, this.rewardItem, this.rewardQuantity);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            BlcC1Runtime.finish(scene, this.scene, this.room, this.group, "trainer battle and op17 reward");
            return true;
        }
    }

    private static final class PushbackBarrier
    implements Blocking {
        private final BlcC1StoryData.Line line;
        private int phase;
        private Blocking wait;

        private PushbackBarrier(BlcC1StoryData.Line line) {
            this.line = line;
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
                this.wait = new Lines(this.line);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                return false;
            }
            return true;
        }
    }

    private static final class Task22Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task22Offer() {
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
            scene2.stopPlayerForSourceEvent();
            switch (this.phase) {
                case 0: {
                    this.wait = new Lines(BlcC1StoryData.TASK22_OFFER);
                    return false;
                }
                case 1: {
                    ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 22, false);
                    this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                    return false;
                }
                case 2: {
                    this.wait = scene2.sourceBranchTaskStatus(22) == 1 ? new Tip("Trong h\u00e0nh trang ph\u1ea3i c\u00f3 \u00edt nh\u1ea5t s\u1ee7ng v\u1eadt mang c\u00e1c thu\u1ed9c t\u00ednh th\u1ee7y, h\u1ecfa, m\u1ed9c, th\u1ed5.") : new Lines(BlcC1StoryData.TASK22_REJECT);
                    return false;
                }
                case 3: {
                    if (scene2.sourceBranchTaskStatus(22) == 1) {
                        this.wait = new Tip("Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 c\u1eadp nh\u1eadt, vui l\u00f2ng \u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                        return false;
                    }
                    return true;
                }
            }
            if (scene2.sourceBranchTaskStatus(22) == 1) {
                BlcC1Runtime.finish(scene2, 7, 3, 0, "task22 offer accepted");
            }
            return true;
        }
    }

    private static final class Task22Completion
    implements Blocking {
        private int phase;
        private Blocking wait;
        private SourceChoice choice;
        private BattleRuntimeAdapter battle;

        private Task22Completion() {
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
                    this.wait = new Lines(BlcC1StoryData.TASK22_CHALLENGE);
                    return false;
                }
                case 1: {
                    if (this.choice == null) {
                        this.choice = new SourceChoice();
                    }
                    if (!this.choice.tick(scene)) {
                        return false;
                    }
                    if (!this.choice.accepted) {
                        this.wait = new Lines(BlcC1StoryData.TASK22_DECLINE_BATTLE);
                        this.phase = 90;
                        return false;
                    }
                    ++this.phase;
                    return false;
                }
                case 2: {
                    if (this.battle == null) {
                        BattleRequest battleRequest = VqsvBattleEventDescriptor.SCENE7_ROOM3_GROUP1_ZUZU.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "blc-c1-task22");
                        this.battle = BlcC1Runtime.transitionBattle(battleRequest);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "blc-c1-task22");
                    ++this.phase;
                    return false;
                }
                case 3: {
                    VqsvBattleEventDescriptor.SCENE7_ROOM3_GROUP1_ZUZU.consumeOp47(scene);
                    if (!BlcC1Runtime.reachesPrimaryBranch(scene, VqsvBattleEventDescriptor.SCENE7_ROOM3_GROUP1_ZUZU)) {
                        return true;
                    }
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BlcC1StoryData.TASK22_SUCCESS);
                    return false;
                }
                case 5: {
                    this.wait = scene.op17Item(0, 1, 3);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 6: {
                    scene.sourceCompleteBranchTask(22);
                    BlcC1Runtime.finish(scene, 7, 3, 1, "task22 battle completion reward item1 x3");
                    return true;
                }
            }
            return this.phase >= 91;
        }
    }

    private static final class LeitaTempleEscort
    implements Blocking {
        private final Blocking dialogue = new VqsvSourceNpcDialogueFlow(76, 51, "Leita", "Th\u1ea7n tr\u1ee5 tr\u00f4ng th\u1eadt thanh khi\u1ebft. C\u00f3 l\u1ebd ngay c\u1ea3 ng\u1ecdn l\u1eeda chi\u1ebfn tranh c\u0169ng ch\u1eb3ng th\u1ec3 l\u00e0m \u00f4 u\u1ebf \u0111\u01b0\u1ee3c.", true);
        private boolean dialogueComplete;

        private LeitaTempleEscort() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.dialogueComplete) {
                if (!this.dialogue.tick(scene)) {
                    return false;
                }
                this.dialogueComplete = true;
                return false;
            }
            scene.stopPlayerForSourceEvent();
            scene.prepareTransition(160, 192, 240, 320, 2);
            scene.markWorldTransition(11, 3, 0);
            scene.loadWorldRoom(11, 3, 160, 192);
            scene.setPlayerPositionApprox(160, 192);
            scene.player.direction = 2;
            scene.player.applyMode(0);
            scene.player.visible = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.sourceRefreshBqTaskMarkers();
            scene.session.story.trace().add("PC_QOL Leita repeatable temple escort source=[7,2,76] target=[11,3,0] player=[160,192]");
            return true;
        }
    }

    private static final class TempleReveal
    implements Blocking {
        private int phase;
        private Blocking wait;

        private TempleReveal() {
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
                    this.wait = scene.op9SourceEffect("BLC-C1 temple fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    BlcC1Runtime.reveal(scene, 20, 0, 2);
                    scene.setPlayerPositionApprox(256, 256);
                    scene.player.applyMode(0);
                    scene.player.direction = 2;
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("BLC-C1 temple fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    this.wait = new Lines(BlcC1StoryData.TEMPLE_REVEAL, 0, 3);
                    return false;
                }
                case 4: {
                    TempleReveal.effect(scene, new int[]{16, 17, 19}, 7);
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Lines(BlcC1StoryData.TEMPLE_REVEAL, 3, 8);
                    return false;
                }
                case 6: {
                    BlcC1Runtime.reveal(scene, 22, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    BlcC1Runtime.hide(scene, 22, 1);
                    BlcC1Runtime.reveal(scene, 18, 0, 0);
                    TempleReveal.effect(scene, new int[]{16, 17, 19, -1}, 7);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BlcC1StoryData.TEMPLE_REVEAL, 8, 9);
                    return false;
                }
                case 10: {
                    this.wait = new Tip("Silia ch\u1ec9 v\u00e0o Sophie.");
                    return false;
                }
                case 11: {
                    this.wait = new Lines(BlcC1StoryData.TEMPLE_REVEAL, 9, 12);
                    return false;
                }
                case 12: {
                    this.wait = scene.op9SourceEffect("BLC-C1 temple flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 13: {
                    BlcC1Runtime.hide(scene, 18, 1);
                    BlcC1Runtime.hide(scene, 20, 1);
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = new Lines(BlcC1StoryData.TEMPLE_REVEAL, 12, 13);
                    return false;
                }
                case 15: {
                    BlcC1Runtime.reveal(scene, 21, 0, 2);
                    ++this.phase;
                    return false;
                }
                case 16: {
                    this.wait = new Lines(BlcC1StoryData.TEMPLE_REVEAL, 13, 25);
                    return false;
                }
                case 17: {
                    BlcC1Runtime.hide(scene, 21, 1);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    scene.sourceSetMainTaskProgress(35, "BLC-C1 scene11 room3 group2 op45");
                    this.wait = new Tip("\u0110\u1ebfn [Phi\u00eau phi \u0111\u00edch v\u0169 linh] th\u1ee9c t\u1ec9nh L\u00f4i K\u1ef3 L\u00e2n.");
                    return false;
                }
            }
            BlcC1Runtime.finish(scene, 11, 3, 2, "temple reveal installs task35");
            return true;
        }

        private static void effect(VqsvGameRuntime.Scene scene, int[] nArray, int n) {
            for (int n2 : nArray) {
                scene.op5ActorEffect(n2 < 0 ? 0 : 1, n2 < 0 ? 0 : n2, n, 0, 0);
            }
        }
    }

    private static final class TomasFollowup
    implements Blocking {
        private int phase;
        private Blocking wait;

        private TomasFollowup() {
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
                    this.wait = new Lines(BlcC1StoryData.TOMAS_FOLLOWUP, 0, 1);
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("BLC-C1 Tomas fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    scene.setPlayerPositionApprox(160, 192);
                    scene.player.applyMode(0);
                    scene.player.direction = 2;
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("BLC-C1 Tomas fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 4: {
                    this.wait = new Lines(BlcC1StoryData.TOMAS_FOLLOWUP, 1, 7);
                    return false;
                }
                case 5: {
                    scene.op5ActorEffect(0, 0, 11, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(BlcC1StoryData.TOMAS_FOLLOWUP, 7, 9);
                    return false;
                }
                case 8: {
                    this.wait = new Tip("Tomas m\u1ec9m c\u01b0\u1eddi, m\u1ed9t ng\u00f4i sao tr\u1eafng ch\u1ee3t xu\u1ea5t hi\u1ec7n.");
                    return false;
                }
                case 9: {
                    this.wait = new Lines(BlcC1StoryData.TOMAS_FOLLOWUP, 9, 11);
                    return false;
                }
                case 10: {
                    BlcC1Runtime.finish(scene, 7, 3, 3, "Tomas op23 unlocks left guardian route");
                    ++this.phase;
                    return false;
                }
                case 11: {
                    this.wait = new Tip("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    return false;
                }
            }
            BlcC1Runtime.finish(scene, 11, 3, 3, "Tomas route instruction");
            return true;
        }
    }

    private static final class FruitCompletion
    implements Blocking {
        private final int index;
        private int phase;
        private Blocking wait;

        private FruitCompletion(int n) {
            this.index = n;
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
                this.wait = new Lines(BlcC1StoryData.FRUIT_COMPLETIONS[this.index]);
                return false;
            }
            if (this.phase == 1) {
                scene.session.world.sourceWorldFlags.remove(20);
                ++this.phase;
                return false;
            }
            if (this.phase == 2 && FRUIT_REWARD_ITEMS[this.index] > 0) {
                this.wait = scene.op17Item(0, FRUIT_REWARD_ITEMS[this.index], FRUIT_REWARD_QUANTITIES[this.index]);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            int n = this.index == 2 ? 27 : FRUIT_TASKS[this.index];
            int n2 = this.index == 2 ? 6 : this.index;
            scene.sourceCompleteBranchTask(n);
            BlcC1Runtime.finish(scene, 11, 3, n2, "task" + n + " completion consumes world flag20");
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

    private static final class SourceChoice
    implements Blocking {
        private boolean started;
        private boolean up;
        private boolean down;
        private boolean left;
        private boolean right;
        private boolean accepted;

        private SourceChoice() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                this.up = scene.keyUp;
                this.down = scene.keyDown;
                this.left = scene.keyLeft;
                this.right = scene.keyRight;
                scene.choice = ChoiceBox.optionUi(0, new String[]{"Ti\u1ebfp nh\u1eadn", "T\u1eeb ch\u1ed1i"});
                return false;
            }
            if (scene.keyUp && !this.up || scene.keyLeft && !this.left) {
                scene.choice.move(-1);
            }
            if (scene.keyDown && !this.down || scene.keyRight && !this.right) {
                scene.choice.move(1);
            }
            this.up = scene.keyUp;
            this.down = scene.keyDown;
            this.left = scene.keyLeft;
            this.right = scene.keyRight;
            if (scene.choice != null && scene.consumeConfirm()) {
                this.accepted = scene.choice.selectedIndex() == 0;
                scene.choice = null;
                return true;
            }
            return false;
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
        private final BlcC1StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(BlcC1StoryData.Line line) {
            this(new BlcC1StoryData.Line[]{line}, 0, 1);
        }

        private Lines(BlcC1StoryData.Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(BlcC1StoryData.Line[] lineArray, int n, int n2) {
            this.lines = lineArray;
            this.index = Math.max(0, n);
            this.end = Math.min(lineArray.length, Math.max(this.index, n2));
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
            BlcC1Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

