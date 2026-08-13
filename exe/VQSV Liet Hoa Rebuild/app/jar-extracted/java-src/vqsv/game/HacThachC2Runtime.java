/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.HacThachC2StoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class HacThachC2Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry[] CITY_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC2Runtime.npc(53, 130, "Fisher", "H\u1eafc Long Qu\u00e2n \u0111\u00fang l\u00e0 c\u00e1i l\u0169 ng\u01b0\u1eddi kh\u00f4ng bi\u1ebft \u0111\u1ea1o l\u00fd tr\u00e1i ph\u1ea3i l\u00e0 g\u00ec c\u1ea3!"), VqsvSourceNpcDispatchFlow.directService(59, VqsvSourceNpcDispatchFlow.Continuation.CONVENIENCE_SHOP), HacThachC2Runtime.npc(60, 43, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc B\u1ea3o Ch\u00e2u nh\u1ea5t \u0111\u1ecbnh l\u00e0 b\u1ecb chi\u1ebfn \u0111\u1ed9i s\u1ee7ng v\u1eadt Ho\u00e0ng Gia mang \u0111i!"), HacThachC2Runtime.npc(61, 42, "Binh l\u00ednh H\u1eafc Long", "D\u00f9 sao th\u00ec Yafei \u0111i\u1ec7n h\u1ea1 c\u0169ng l\u00e0 ng\u01b0\u1eddi tr\u1ebb tu\u1ed5i, kh\u00f4ng c\u00f3 kinh nghi\u1ec7m t\u00e1c chi\u1ebfn, n\u1ebfu nh\u01b0 l\u00e0 hai v\u1ecb \u0111\u1ea1i nh\u00e2n kia, Red v\u00e0 YaQi \u0111\u1ea1i nh\u00e2n, ch\u1eafc ch\u1eafn \u0111\u00e3 n\u1eafm b\u1eaft to\u00e0n b\u1ed9 \u0111\u1ea1i l\u1ee5c!"), HacThachC2Runtime.npc(62, 48, "Binh l\u00ednh H\u1eafc Long", "Silia \u0111\u1ea1i nh\u00e2n \u0111\u00e3 th\u1ed1ng tr\u1ecb h\u01a1n hai m\u01b0\u01a1i n\u0103m, \u0111\u1ebfn gi\u1edd v\u1eabn gi\u1eef \u0111\u01b0\u1ee3c v\u1ebb uy nghi c\u1ee7a m\u00ecnh, l\u00e0 m\u1ed9t trong nh\u1eefng t\u01b0\u1edbng \u0111i\u1ec3n trai v\u00e0 m\u1ea1nh nh\u1ea5t."), HacThachC2Runtime.npc(63, 44, "Binh l\u00ednh H\u1eafc Long", "Nghe n\u00f3i con ng\u01b0\u01a1i n\u01a1i Thi\u00ean Gi\u1edbi r\u1ea5t xinh \u0111\u1eb9p, l\u1ea7n n\u00e0y c\u00f3 th\u1ec3 l\u00ean tr\u1eddi ch\u1ee9ng th\u1ef1c nh\u1eefng \u0111i\u1ec1u t\u1eebng nghe th\u00ec c\u00f3 ch\u1ebft c\u0169ng kh\u00f4ng ti\u1ebfc nu\u1ed1i g\u00ec"), HacThachC2Runtime.npc(64, 45, "Binh l\u00ednh H\u1eafc Long", "M\u01b0\u1eddi s\u00e1u n\u0103m tr\u01b0\u1edbc Thi\u00ean \u0110\u1ecba li\u00ean th\u00f4ng, kh\u00f4ng ai d\u00e1m nh\u1eafc, \u0111\u1eb7c bi\u1ec7t l\u00e0 tr\u01b0\u1edbc m\u1eb7t Yafei \u0111\u1ea1i nh\u00e2n tr\u01b0\u1edbc m\u1eb7t x\u00e1ch."), HacThachC2Runtime.npc(65, 136, "Binh l\u00ednh H\u1eafc Long", "V\u1eeba r\u1ed3i th\u1ea5y Yafei \u0111\u1ea1i nh\u00e2n kh\u00f3c. D\u01b0\u1eddng nh\u01b0 c\u00f3 li\u00ean quan \u0111\u1ebfn c\u00e2u chuy\u1ec7n bu\u1ed5i tr\u01b0a v\u1edbi Silia \u0111\u1ea1i nh\u00e2n v\u1ec1 chi\u1ebfc v\u00f2ng th\u1ea5t l\u1ea1c n\u00e0o \u0111\u00f3."), HacThachC2Runtime.npc(66, 137, "Binh l\u00ednh H\u1eafc Long", "\u0110\u01b0\u01a1ng nhi\u00ean, c\u00e1i v\u00f2ng c\u1ed5 \u0111\u00f3 v\u1ed1n l\u00e0 c\u1ee7a Silia \u0111\u1ea1i nh\u00e2n. Ng\u00e0i t\u1ecf t\u01b0\u1eddng m\u1ecdi h\u1ecda ti\u1ebft tr\u00ean chi\u1ebfc v\u00f2ng. V\u00ec v\u1eady n\u00ean Yafei \u0111\u1ea1i nh\u00e2n m\u1edbi tin t\u01b0\u1edfng \u00f4ng \u00fd ch\u00ednh l\u00e0 th\u00e2n sinh ra m\u00ecnh.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] SHOP_SERVICES = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.service(4, 156, "Lily", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.PET_BANK), VqsvSourceNpcDispatchFlow.service(5, 156, "Dbell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_MATERIAL_SHOP), VqsvSourceNpcDispatchFlow.service(6, 156, "ABell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_ITEM_SHOP)};
    private static final VqsvSourceNpcDispatchFlow.Entry[] GYM_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{HacThachC2Runtime.npc(1, 119, "Raleigh", "(Tr\u1eddi \u01a1i, ta sao th\u1ebf n\u00e0y. M\u1ed9t t\u00ean ti\u1ec3u t\u1eed m\u1eb7t b\u00fang ra s\u1eefa m\u00e0 c\u0169ng \u0111\u00e1nh kh\u00f4ng l\u1ea1i!) b\u1ecf \u0111i b\u1ecf \u0111i! \u0110\u1eebng \u0111\u1ec3 ta g\u1eb7p l\u1ea1i ng\u01b0\u01a1i n\u1eefa!"), HacThachC2Runtime.npc(2, 122, "Quincy", "Ta c\u0169ng kh\u00f4ng mu\u1ed1n b\u1ecb mang ti\u1ebfng l\u00e0 c\u1eady l\u1edbn \u0103n hi\u1ebfp nh\u1ecf"), HacThachC2Runtime.npc(3, 0, "Dbell", "..."), HacThachC2Runtime.npc(4, 123, "Sade", "N\u00f3i th\u1ebf n\u00e0o ta gi\u1edd c\u0169ng l\u00e0 t\u01b0\u1edbng b\u1ea1i d\u01b0\u1edbi tay ng\u01b0\u01a1i r\u1ed3i!")};
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean gym0Latched;
    private boolean gym1Latched;
    private boolean gym2Latched;
    private boolean gym3Latched;

    HacThachC2Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 5 && n2 == 3 || n == 11 && n2 == 25 || n == 9 && n2 == 4;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.event = null;
            this.gym0Latched = false;
            this.gym1Latched = false;
            this.gym2Latched = false;
            this.gym3Latched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            HacThachC2Runtime.reconcileRoomEntry(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-htc-c2");
            scene.session.story.trace().add("PORTED source HTC-C2 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                HacThachC2Runtime.reconcileRoomEntry(scene);
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 5) {
            return this.tickCity(scene);
        }
        if (n == 11) {
            return this.tickShop(scene);
        }
        return this.tickGym(scene);
    }

    private boolean tickCity(VqsvGameRuntime.Scene scene) {
        if (HacThachC2Runtime.tryTransition(scene, 3, 0, 9, 4, 0) || HacThachC2Runtime.tryTransition(scene, 4, 0, 11, 25, 0) || HacThachC2Runtime.tryTransition(scene, 37, 2, 5, 1, 36) || HacThachC2Runtime.tryTransition(scene, 38, 2, 5, 1, 37) || HacThachC2Runtime.tryTransition(scene, 39, 2, 5, 1, 38)) {
            return false;
        }
        if (!HacThachC2Runtime.complete(scene, 5, 3, 1) && scene.sourceBranchTaskStatus(7) == 1 && scene.session.world.sourceWorldFlags.contains(2) && scene.actorActivationRequested(53)) {
            this.start(scene, 53, new FisherTask7Completion());
            return false;
        }
        if (HacThachC2Runtime.complete(scene, 5, 3, 1) && !HacThachC2Runtime.complete(scene, 5, 3, 2) && scene.sourceBranchTaskStatus(8) < 0 && scene.actorActivationRequested(53)) {
            this.start(scene, 53, new FisherTask8Offer());
            return false;
        }
        if (scene.session.story.mainTaskProgress == 26 && HacThachC2Runtime.complete(scene, 9, 4, 3) && !HacThachC2Runtime.complete(scene, 5, 3, 4) && scene.playerIntersectsSourceRect(208, 240, 256, 16)) {
            scene.stopPlayerForSourceEvent();
            this.event = new YafeiHandoff();
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, CITY_NPCS);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC2Runtime.tryTransition(scene, 3, 0, 9, 4, 0) || HacThachC2Runtime.tryTransition(scene, 4, 0, 11, 25, 0) || HacThachC2Runtime.tryTransition(scene, 37, 2, 5, 1, 36) || HacThachC2Runtime.tryTransition(scene, 38, 2, 5, 1, 37) || HacThachC2Runtime.tryTransition(scene, 39, 2, 5, 1, 38);
    }

    private boolean tickShop(VqsvGameRuntime.Scene scene) {
        if (HacThachC2Runtime.tryTransition(scene, 0, 2, 5, 3, 4)) {
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, SHOP_SERVICES);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC2Runtime.tryTransition(scene, 0, 2, 5, 3, 4);
    }

    private boolean tickGym(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (HacThachC2Runtime.tryTransition(scene, 0, 2, 5, 3, 3)) {
            return false;
        }
        this.gym0Latched = this.updateGymRect(scene, this.gym0Latched, 15, 224, 64, 16, 0, 2, HacThachC2StoryData.QUINCY, VqsvBattleEventDescriptor.SCENE9_ROOM4_GROUP0_QUINCY, false);
        if (this.event != null) {
            return false;
        }
        this.gym1Latched = this.updateGymRect(scene, this.gym1Latched, 96, 128, 16, 48, 1, 4, HacThachC2StoryData.SADE, VqsvBattleEventDescriptor.SCENE9_ROOM4_GROUP1_SADE, false);
        if (this.event != null) {
            return false;
        }
        this.gym2Latched = this.updateGymRect(scene, this.gym2Latched, 176, 96, 32, 16, 2, 1, HacThachC2StoryData.RALEIGH, VqsvBattleEventDescriptor.SCENE9_ROOM4_GROUP2_RALEIGH, false);
        if (this.event != null) {
            return false;
        }
        if (HacThachC2Runtime.complete(scene, 9, 4, 0) && HacThachC2Runtime.complete(scene, 9, 4, 1) && HacThachC2Runtime.complete(scene, 9, 4, 2) && scene.session.story.mainTaskProgress == 25) {
            this.gym3Latched = this.updateGymRect(scene, this.gym3Latched, 96, 15, 16, 80, 3, 3, HacThachC2StoryData.DBELL, VqsvBattleEventDescriptor.SCENE9_ROOM4_GROUP3_DBELL, true);
            if (this.event != null) {
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, GYM_NPCS)) != null) {
            this.event = blocking;
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return HacThachC2Runtime.tryTransition(scene, 0, 2, 5, 3, 3);
    }

    private boolean updateGymRect(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, int n5, int n6, HacThachC2StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl2) {
        boolean bl3 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl3) {
            bl = false;
        }
        if (!bl && bl3 && !HacThachC2Runtime.complete(scene, 9, 4, n5)) {
            scene.stopPlayerForSourceEvent();
            this.event = new GymBattle(n5, n6, lineArray, vqsvBattleEventDescriptor, bl2);
            return true;
        }
        return bl;
    }

    static boolean completedTrainerIsPassable(VqsvGameRuntime.Scene scene, int n) {
        if (scene.session.world.currentSceneId != 9 || scene.session.world.currentRoomIndex != 4) {
            return false;
        }
        if (n == 2) {
            return HacThachC2Runtime.complete(scene, 9, 4, 0);
        }
        if (n == 4) {
            return HacThachC2Runtime.complete(scene, 9, 4, 1);
        }
        if (n == 1) {
            return HacThachC2Runtime.complete(scene, 9, 4, 2);
        }
        return n == 3 && HacThachC2Runtime.complete(scene, 9, 4, 3);
    }

    private static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 5 || scene.session.world.currentRoomIndex != 3) {
            return;
        }
        if (!HacThachC2Runtime.complete(scene, 5, 3, 3)) {
            scene.session.story.eventState.op14CompleteEvent(5, 3, 3);
            scene.session.story.trace().add("PORTED source scene5 room3 group3 silent op14");
        }
        if (scene.actors.length > 56 && scene.actors[56] != null) {
            scene.actors[56].visible = false;
            scene.actors[56].applyMode(0);
        }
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

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.session.story.trace().add("PORTED source scene" + n + " room" + n2 + " group" + n3 + " op14 " + string);
    }

    private static VqsvSourceNpcDispatchFlow.Entry npc(int n, int n2, String string, String string2) {
        return VqsvSourceNpcDispatchFlow.ordinary(n, n2, string, string2);
    }

    private static void show(VqsvGameRuntime.Scene scene, HacThachC2StoryData.Line line) {
        scene.text = line.tip ? TextBox.openBox(line.text) : TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static void setPlayerPosition(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.session.world.playerX = n;
        scene.session.world.playerY = n2;
        scene.player.x = n;
        scene.player.y = n2;
        scene.setCameraCenter(n, n2);
    }

    private static final class FisherTask7Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private FisherTask7Completion() {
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
            if (this.phase == 0 && !VqsvSourceOps.sourceCanAddMaterial(scene, 15, 1)) {
                scene.text = TextBox.openBox("H\u00e0nh trang \u0111\u00e3 \u0111\u1ea7y, ch\u01b0a th\u1ec3 ho\u00e0n th\u00e0nh nhi\u1ec7m v\u1ee5.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                this.phase = 90;
                return false;
            }
            if (this.phase == 0) {
                this.wait = new Lines(HacThachC2StoryData.FISHER_TASK7, 0, 1);
                return false;
            }
            if (this.phase == 1) {
                scene.op5ActorEffect(1, 53, 7, 0, 0);
                scene.session.world.sourceWorldFlags.remove(2);
                scene.text = TextBox.openBox("M\u1ea5t: D\u1eef li\u1ec7u");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(HacThachC2StoryData.FISHER_TASK7, 1, 2);
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op18Material(0, 15, 1);
                return false;
            }
            if (this.phase >= 90) {
                return true;
            }
            scene.sourceCompleteBranchTask(7);
            HacThachC2Runtime.finish(scene, 5, 3, 1, "task7 consume flag2 reward material15x1");
            return true;
        }
    }

    private static final class FisherTask8Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private FisherTask8Offer() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene2) {
            boolean bl;
            if (this.wait != null) {
                if (!this.wait.tick(scene2)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            scene2.stopPlayerForSourceEvent();
            if (this.phase == 0) {
                this.wait = new Lines(HacThachC2StoryData.FISHER_TASK8_OFFER);
                return false;
            }
            if (this.phase == 1) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 8, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            boolean bl2 = bl = scene2.sourceBranchTaskStatus(8) == 1;
            if (this.phase == 2) {
                Blocking blocking = this.wait = bl ? new Lines(HacThachC2StoryData.FISHER_TASK8_ACCEPT, 0, 2) : new Lines(HacThachC2StoryData.FISHER_TASK8_REJECT);
                if (!bl) {
                    this.phase = 90;
                }
                return false;
            }
            if (!bl || this.phase >= 90) {
                return true;
            }
            if (this.phase == 3) {
                this.wait = new Lines(HacThachC2StoryData.FISHER_TASK8_ACCEPT, 2, 4);
                return false;
            }
            HacThachC2Runtime.finish(scene2, 5, 3, 2, "accepted task8");
            return true;
        }
    }

    private static final class YafeiHandoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private YafeiHandoff() {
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
                    this.wait = scene.op9SourceEffect("HTC-C2 scene5 room3 group4 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    HacThachC2Runtime.setPlayerPosition(scene, 328, 190);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new PlayerAnimation(0, 1);
                    return false;
                }
                case 3: {
                    Actor actor = scene.actors[56];
                    actor.visible = true;
                    actor.direction = 3;
                    actor.applyMode(0);
                    ++this.phase;
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("HTC-C2 scene5 room3 group4 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    this.wait = new Lines(HacThachC2StoryData.YAFEI_HANDOFF, 0, 2);
                    return false;
                }
                case 6: {
                    scene.op5ActorEffect(1, 56, 8, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(HacThachC2StoryData.YAFEI_HANDOFF, 2, 4);
                    return false;
                }
                case 8: {
                    this.wait = new Lines(HacThachC2StoryData.YAFEI_HANDOFF, 4, 6);
                    return false;
                }
                case 9: {
                    scene.op5ActorEffect(1, 56, 14, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 10: {
                    this.wait = new Lines(HacThachC2StoryData.YAFEI_HANDOFF, 6, 7);
                    return false;
                }
                case 11: {
                    scene.op5ActorEffect(0, 0, 10, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 12: {
                    this.wait = new Lines(HacThachC2StoryData.YAFEI_HANDOFF, 7, 11);
                    return false;
                }
                case 13: {
                    scene.op5ActorEffect(1, 56, 8, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                case 14: {
                    this.wait = new Lines(HacThachC2StoryData.YAFEI_HANDOFF, 11, 13);
                    return false;
                }
                case 15: {
                    this.wait = new ActorTimedMove(56, 3, 4, 4);
                    return false;
                }
                case 16: {
                    scene.actors[56].visible = false;
                    scene.actors[56].applyMode(0);
                    ++this.phase;
                    return false;
                }
                case 17: {
                    scene.session.story.eventState.op14CompleteEvent(5, 0, 0);
                    scene.session.story.trace().add("PORTED source scene5 room3 group4 op23 complete referenced scene5 room0 group0");
                    ++this.phase;
                    return false;
                }
                case 18: {
                    if (scene.session.story.mainTaskProgress != 26) {
                        throw new IllegalStateException("HTC-C2 task27 expected task26 actual=" + scene.session.story.mainTaskProgress);
                    }
                    scene.sourceSetMainTaskProgress(27, "scene5 room3 group4 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn [Ph\u00eda \u0111\u00f4ng H\u1eafc Th\u1ea1ch Th\u00e0nh] \u0111\u1ea1o qu\u00e1n t\u00ecm \u0110\u1ea1i \u0110\u1ecba Ch\u01b0\u01a1ng.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 19: {
                    scene.text = TextBox.openBox("Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            HacThachC2Runtime.finish(scene, 5, 3, 4, "Yafei handoff task26->27 actor56 hidden");
            return true;
        }
    }

    private static final class GymBattle
    implements Blocking {
        private final int group;
        private final int actorId;
        private final HacThachC2StoryData.Line[] lines;
        private final VqsvBattleEventDescriptor descriptor;
        private final boolean leader;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private GymBattle(int n, int n2, HacThachC2StoryData.Line[] lineArray, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, boolean bl) {
            this.group = n;
            this.actorId = n2;
            this.lines = lineArray;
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
                this.wait = new Lines(this.lines, 0, 1);
                return false;
            }
            int n3 = n + 1;
            if (this.phase == n3) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "htc-c2-gym-group" + this.group);
                    this.battle = HacThachC2Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "htc-c2-gym-group" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == n3 + 1) {
                this.descriptor.consumeOp47(scene);
                if (scene.battleResultIndex == -1) {
                    return true;
                }
                if (scene.battleResultIndex != 0) {
                    VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(scene, 0, 16);
                    scene.session.story.trace().add("PORTED source HTC-C2 gym defeat group=" + this.group + " returnActor=0 group remains incomplete");
                    return true;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == n3 + 2) {
                this.wait = new Lines(this.lines, 1, 2);
                return false;
            }
            if (!this.leader) {
                HacThachC2Runtime.finish(scene, 9, 4, this.group, "trainer victory actor=" + this.actorId);
                return true;
            }
            if (this.phase == n3 + 3) {
                boolean bl = scene.session.progression.badges.grant(0);
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceBadgeAward(scene, 0, "Li\u1ec7t H\u1ecfa Ch\u01b0\u01a1ng: Gia t\u0103ng n\u0103ng l\u1ef1c nh\u00ecn trong ph\u1ea1m vi r\u1ed9ng khi v\u00e0o b\u00f3ng t\u1ed1i.");
                scene.session.story.trace().add("PORTED source scene9 room4 group3 op53 [0,0] badgeGranted=" + bl);
                this.wait = new WaitForPanelClosed();
                return false;
            }
            if (this.phase == n3 + 4) {
                if (scene.session.story.mainTaskProgress != 25) {
                    throw new IllegalStateException("HTC-C2 task26 expected task25 actual=" + scene.session.story.mainTaskProgress);
                }
                scene.sourceSetMainTaskProgress(26, "scene9 room4 group3 op45");
                scene.text = TextBox.taskTip("\u0110\u1ebfn [Ch\u00ednh \u0110i\u1ec7n] t\u00ecm Yafei.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            HacThachC2Runtime.finish(scene, 9, 4, 3, "leader victory badge0 task25->26");
            return true;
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

    private static final class Lines
    implements Blocking {
        private final HacThachC2StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        private Lines(HacThachC2StoryData.Line ... lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        private Lines(HacThachC2StoryData.Line[] lineArray, int n, int n2) {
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
            HacThachC2Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

