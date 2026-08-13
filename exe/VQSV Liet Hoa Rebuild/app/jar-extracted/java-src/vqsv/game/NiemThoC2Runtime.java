/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.Delay;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.NiemThoC2StoryData;
import vqsv.game.NiemThoEggQuestProgress;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.gameplay.V4EggShopService;
import vqsv.ui.text.TextBox;
import vqsv.world.V4EggCatalog;
import vqsv.world.WorldResumeMode;

final class NiemThoC2Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int CITY_SCENE = 4;
    private static final int CITY_ROOM = 5;
    private static final int INTERIOR_SCENE = 11;
    private static final V4EggShopService V4_EGG_SHOP = new V4EggShopService();
    private static final VqsvSourceNpcDispatchFlow.Entry[] CITY_NPCS = new VqsvSourceNpcDispatchFlow.Entry[]{NiemThoC2Runtime.npc(27, 11, "Atai", "Mu\u1ed1n s\u1ee7ng v\u1eadt m\u1ea1nh m\u1ebd h\u01a1n c\u00e1ch t\u1ed1t nh\u1ea5t l\u00e0 gi\u00fap ch\u00fang ti\u1ebfn h\u00f3a!"), NiemThoC2Runtime.npc(28, 152, "Sherman", "\u0110\u1eebng xem th\u01b0\u1eddng, v\u1eabn c\u00f3 nhi\u1ec1u lo\u1ea1i th\u1ef1c v\u1eadt b\u00e1m tr\u1ee5 t\u1ed1t nh\u1eefng \u0111\u1ee3t kh\u1eafc nghi\u1ec7t th\u1ebf n\u00e0y. Xem lo\u1ea1i c\u1ecf n\u00e0y xem. C\u00f3 v\u1ebb kh\u00e1 ph\u1ebft? Ha ha"), NiemThoC2Runtime.npc(29, 66, "Gottardo", "Ai c\u00f3 th\u1ec3 th\u00edch Jahila qu\u00e1i d\u1ecb kia ch\u1ee9."), NiemThoC2Runtime.npc(30, 67, "Nailuo", "Hay l\u00e0 tr\u1edf v\u1ec1 ..."), NiemThoC2Runtime.npc(31, 21, "Binh l\u00ednh H\u1eafc Long", "\u0110\u1eebng l\u00e0m phi\u1ec1n ta n\u1eefa."), NiemThoC2Runtime.npc(32, 164, "Hughes", "Ch\u1ed7 c\u1ee7a ta c\u00f3 b\u00e1n ch\u00fat \u00edt \u0111\u1ed3 linh tinh, ng\u01b0\u01a1i c\u1ee9 xem tho\u1ea3i m\u00e1i."), NiemThoC2Runtime.npc(33, 12, "Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Qu\u00e2n v\u1ea1n tu\u1ebf!"), NiemThoC2Runtime.npc(34, 158, "Jones", "Th\u1ebf Gi\u1edbi c\u00f3 5 s\u1ee7ng v\u1eadt ch\u1ec9 c\u00f3 th\u1ec3 \u0111\u01b0\u1ee3c n\u1edf ra t\u1eeb tr\u1ee9ng."), VqsvSourceNpcDispatchFlow.directService(39, VqsvSourceNpcDispatchFlow.Continuation.CONVENIENCE_SHOP), NiemThoC2Runtime.npc(43, 154, "Moose", "N\u1ebfu ch\u1edd tr\u1ee9ng s\u1ee7ng v\u1eadt \u1ea5p tr\u1ee9ng l\u00e2u qu\u00e1 c\u00f3 th\u1ec3 s\u1eed d\u1ee5ng nghi\u00ean c\u1ee9u c\u1ee7a ta \u0111\u1ec3 t\u0103ng t\u1ed1c gi\u1ea3m th\u1eddi gian \u1ea5p tr\u1ee9ng"), NiemThoC2Runtime.npc(44, 36, "Kela", "Nghe n\u00f3i khu ph\u1ebf t\u00edch \u1edf ph\u00eda t\u00e2y th\u00e0nh c\u00f3 b\u1ea3o t\u00e0ng, nh\u01b0ng ng\u01b0\u1eddi th\u01b0\u1eddng c\u0103n b\u1ea3n kh\u00f4ng c\u00e1ch n\u00e0o th\u00f4ng qua \u0111\u01b0\u1ee3c."), NiemThoC2Runtime.npc(45, 38, "Kewpie", "T\u1eeb nh\u1ecf ta \u0111\u00e3 luy\u1ec7n t\u1eadp nh\u01b0 v\u1eady"), NiemThoC2Runtime.npc(46, 39, "ShaLuomu", "Binh l\u00ednh H\u1eafc Long tuy t\u1ed1 ch\u1ea5t h\u01a1i th\u1ea5p k\u00e9m nh\u01b0ng l\u1ea1i l\u00e0 \u0111\u1ed9i qu\u00e2n r\u1ea5t bi\u1ebft ph\u00e2n r\u00f5 ph\u1ea3i tr\u00e1i. C\u00f3 m\u1ed9t l\u1ea7n ta b\u1ecb ng\u00e3 tr\u01b0\u1edbc m\u1eb7t YaQi \u0111\u1ea1i nh\u00e2n m\u00e0 y c\u00f2n \u0111\u1ee1 ta d\u1eady."), NiemThoC2Runtime.npc(47, 35, "TaliSi", "\u1ede Ni\u00eam Th\u1ed5 Th\u00e0nh c\u00f3 m\u1ed9t ng\u01b0\u1eddi duy nh\u1ea5t c\u00f3 th\u1ec3 s\u1ea3n xu\u1ea5t tr\u1ee9ng s\u1ee7ng v\u1eadt th\u00e0nh th\u1ecb."), NiemThoC2Runtime.npc(48, 34, "Hagen", "Ni\u00eam Th\u1ed5 Th\u00e0nh l\u00e0 n\u01a1i \u0111\u00e0o t\u1ea1o s\u1ee7ng v\u1eadt n\u1ed5i ti\u1ebfng, r\u1ea5t nhi\u1ec1u ng\u01b0\u1eddi t\u00e0i gi\u1ecfi \u0111\u00e3 t\u1ee5 h\u1ed9i v\u1ec1 \u0111\u00e2y.")};
    private static final VqsvSourceNpcDispatchFlow.Entry[] SHOP_SERVICES = new VqsvSourceNpcDispatchFlow.Entry[]{VqsvSourceNpcDispatchFlow.service(4, 156, "Dbell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_MATERIAL_SHOP), VqsvSourceNpcDispatchFlow.service(5, 156, "ABell", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.WORLD_ITEM_SHOP), VqsvSourceNpcDispatchFlow.service(6, 156, "Lily", "Hoan ngh\u00eanh gh\u00e9 qua!", VqsvSourceNpcDispatchFlow.Continuation.PET_BANK)};
    private static final VqsvSourceNpcDispatchFlow.Entry HOME_ONE_NPC = NiemThoC2Runtime.npc(8, 133, "MeiLisha", "Ta r\u1ea5t c\u1ea3m ph\u1ee5c s\u1ef1 c\u1ed1 g\u1eafng c\u1ee7a ng\u01b0\u01a1i");
    private static final VqsvSourceNpcDispatchFlow.Entry HOME_THREE_NPC = NiemThoC2Runtime.npc(9, 134, "Jahila", "V\u00ec c\u00e1i g\u00ec Gottardo lu\u00f4n g\u00e2y kh\u00f3 d\u1ec5 cho ta v\u1eady nh\u1ec9? Hay h\u1eafn ng\u1ee9a m\u1eaft v\u1edbi ta?");
    private static final VqsvSourceNpcDispatchFlow.Entry HOME_FOUR_NPC = NiemThoC2Runtime.npc(9, 135, "Locke", "Th\u1eddi ti\u1ebft kh\u1eafc nghi\u1ec7t, ph\u01a1i n\u1eafng su\u1ed1t ch\u1eafc s\u1eafp th\u00e0nh than \u0111en r\u1ed3i. C\u00f3 th\u1ebf m\u1edbi hi\u1ec3u t\u1ea1i sao c\u00e1c ch\u1ecb em l\u00fac n\u00e0o c\u0169ng b\u1ecbt k\u00edn m\u1eb7t m\u00e0y th\u1ebf.");
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean eastWarningLatched;
    private boolean southWarningLatched;

    NiemThoC2Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 4 && n2 == 5 || n == 11 && n2 >= 18 && n2 <= 22;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.eastWarningLatched = false;
            this.southWarningLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-ntc-c2");
            scene.session.story.trace().add("PORTED source NTC-C2 runtime active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                scene.sourceRefreshBqTaskMarkers();
            }
            return false;
        }
        if (n == 4) {
            return this.tickCity(scene);
        }
        switch (n2) {
            case 18: {
                return this.tickShop(scene);
            }
            case 19: {
                return this.tickHomeOne(scene);
            }
            case 20: {
                return this.tickHomeTwo(scene);
            }
            case 21: {
                return this.tickHomeThree(scene);
            }
            case 22: {
                return this.tickHomeFour(scene);
            }
        }
        return false;
    }

    private boolean tickCity(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (!NiemThoC2Runtime.complete(scene, 4, 5, 16)) {
            NiemThoC2Runtime.finish(scene, 4, 5, 16, "silent source group16");
        }
        if (NiemThoC2Runtime.postGymCityHandoffPending(scene) && scene.playerIntersectsSourceRect(48, 321, 144, 32)) {
            this.event = new FutureTask22Handoff();
            return false;
        }
        if (NiemThoC2Runtime.tryCityTransitions(scene)) {
            return false;
        }
        if (NiemThoC2Runtime.postGymCityHandoffPending(scene) && scene.playerIntersectsSourceRect(48, 321, 64, 16)) {
            this.event = new FutureTask22Handoff();
            return false;
        }
        if (scene.session.story.mainTaskProgress == 23 && NiemThoC2Runtime.complete(scene, 4, 8, 0) && !NiemThoC2Runtime.complete(scene, 4, 5, 19)) {
            this.event = new FutureTask24Handoff();
            return false;
        }
        if (!NiemThoC2Runtime.complete(scene, 4, 5, 13)) {
            this.eastWarningLatched = this.warning(scene, this.eastWarningLatched, 128, 337, 48, 16, new NiemThoC2StoryData.Line("Neil", "\u0110\u1ebfn tr\u01b0\u1edbc l\u00e0m nh\u1eefng vi\u1ec7c trong t\u1ea7m tay c\u00f3 th\u1ec3.", 0, false), 0, 4, 4, "group13 east frontier");
        }
        this.southWarningLatched = !NiemThoC2Runtime.complete(scene, 4, 5, 14) ? this.warning(scene, this.southWarningLatched, 15, 336, 16, 48, new NiemThoC2StoryData.Line("Neil", "Nghe n\u00f3i ph\u00eda tr\u01b0\u1edbc l\u00e0 khu v\u1ef1c kh\u00e1 nguy hi\u1ec3m. N\u1ebfu c\u00f3 th\u1ec3 \u0111\u00e1nh th\u1eafng Ni\u00eam Th\u1ed5 \u0110\u1ea1o Qu\u00e1n Nh\u00e2n may ra c\u00f3 ch\u00fat hi v\u1ecdng c\u00f2n s\u1ed1ng tr\u1edf v\u1ec1 ...", 0, false), 1, 4, 8, "group14 south frontier") : false;
        if (this.event != null) {
            return false;
        }
        if (scene.actorActivationRequested(27)) {
            if (NiemThoC2Runtime.status(scene, 4) == 1 && scene.sourcePetRecordObtained(2, 38) && !NiemThoC2Runtime.complete(scene, 4, 5, 0)) {
                this.start(scene, 27, new CompletionFlow(4, 5, 0, 4, -1, RewardKind.ITEM, 14, 1, NiemThoC2StoryData.TASK4_COMPLETE));
                return false;
            }
            if (NiemThoC2Runtime.complete(scene, 4, 5, 0) && NiemThoC2Runtime.status(scene, 5) < 0 && !NiemThoC2Runtime.complete(scene, 4, 5, 1)) {
                this.start(scene, 27, NiemThoC2Runtime.offer(5, 1, -1, NiemThoC2StoryData.TASK5_OFFER, NiemThoC2StoryData.TASK5_ACCEPT, NiemThoC2StoryData.TASK5_REJECT));
                return false;
            }
        }
        if (scene.actorActivationRequested(43)) {
            if (NiemThoC2Runtime.status(scene, 5) == 1 && NiemThoC2Runtime.complete(scene, 4, 5, 1) && !NiemThoC2Runtime.complete(scene, 4, 5, 2)) {
                this.start(scene, 43, new BattleFlow(2, VqsvBattleEventDescriptor.SCENE4_ROOM5_GROUP2_MOOSE, new SourceEffect(1, 43, 13), NiemThoC2StoryData.TASK5_COMPLETE_PRE, NiemThoC2StoryData.TASK5_COMPLETE_POST, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK5_BATTLE_LOSS}, RewardKind.ITEM, 11, 2, -1, 5));
                return false;
            }
            if (NiemThoC2Runtime.complete(scene, 4, 5, 2) && NiemThoC2Runtime.status(scene, 6) < 0 && !NiemThoC2Runtime.complete(scene, 4, 5, 3)) {
                this.start(scene, 43, NiemThoC2Runtime.offer(6, 3, -1, NiemThoC2StoryData.TASK6_OFFER, NiemThoC2StoryData.TASK6_ACCEPT, NiemThoC2StoryData.TASK6_REJECT));
                return false;
            }
            if (NiemThoC2Runtime.status(scene, 6) == 1 && NiemThoEggQuestProgress.isReady(scene) && !NiemThoC2Runtime.complete(scene, 4, 5, 4)) {
                this.start(scene, 43, new CompletionFlow(4, 5, 4, 6, -1, RewardKind.ITEM, 9, 2, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK6_COMPLETE}));
                return false;
            }
            if (NiemThoC2Runtime.complete(scene, 4, 5, 4) && NiemThoC2Runtime.status(scene, 7) < 0 && !NiemThoC2Runtime.complete(scene, 4, 5, 5)) {
                this.start(scene, 43, new OfferFlow(4, 5, 7, 5, 2, NiemThoC2StoryData.TASK7_OFFER, NiemThoC2StoryData.TASK7_ACCEPT, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK7_REJECT}, new SourceEffect(1, 28, 14)));
                return false;
            }
        }
        if (scene.actorActivationRequested(29) && NiemThoC2Runtime.status(scene, 12) == 1 && NiemThoC2Runtime.complete(scene, 11, 21, 0) && !NiemThoC2Runtime.complete(scene, 4, 5, 6)) {
            this.start(scene, 29, new BattleFlow(6, VqsvBattleEventDescriptor.SCENE4_ROOM5_GROUP6_GOTTARDO, null, NiemThoC2StoryData.TASK12_MIDDLE_PRE, NiemThoC2StoryData.TASK12_MIDDLE_POST, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK12_BATTLE_LOSS}, RewardKind.NONE, -1, 0, 13, -1));
            return false;
        }
        if (scene.actorActivationRequested(30)) {
            if (NiemThoC2Runtime.status(scene, 17) < 0 && !NiemThoC2Runtime.complete(scene, 4, 5, 7)) {
                this.start(scene, 30, NiemThoC2Runtime.offer(17, 7, -1, NiemThoC2StoryData.TASK17_OFFER, NiemThoC2StoryData.TASK17_ACCEPT, NiemThoC2StoryData.TASK17_REJECT));
                return false;
            }
            if (NiemThoC2Runtime.status(scene, 17) == 1 && NiemThoC2Runtime.complete(scene, 4, 5, 8) && scene.session.world.sourceWorldFlags.contains(14) && !NiemThoC2Runtime.complete(scene, 4, 5, 9)) {
                this.start(scene, 30, new CompletionFlow(4, 5, 9, 17, 14, RewardKind.MONEY, 0, 1000, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK17_COMPLETE, NiemThoC2StoryData.TASK17_COMPLETE_NOTICE}));
                return false;
            }
        }
        if (scene.actorActivationRequested(31) && NiemThoC2Runtime.status(scene, 17) == 1 && NiemThoC2Runtime.complete(scene, 4, 5, 7) && !NiemThoC2Runtime.complete(scene, 4, 5, 8)) {
            this.start(scene, 31, new BattleFlow(8, VqsvBattleEventDescriptor.SCENE4_ROOM5_GROUP8_SOLDIER, new SourceEffect(0, -1, 13), NiemThoC2StoryData.TASK17_BATTLE_PRE, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK17_BATTLE_POST}, new NiemThoC2StoryData.Line[0], RewardKind.NONE, -1, 0, 14, -1));
            return false;
        }
        if (scene.actorActivationRequested(32)) {
            if (NiemThoC2Runtime.status(scene, 18) == 1 && NiemThoC2Runtime.complete(scene, 3, 3, 7) && scene.session.world.sourceWorldFlags.contains(11) && !NiemThoC2Runtime.complete(scene, 4, 5, 10)) {
                this.start(scene, 32, new Task18Quiz());
                return false;
            }
            if (NiemThoC2Runtime.complete(scene, 4, 5, 10) && NiemThoC2Runtime.status(scene, 19) < 0 && !NiemThoC2Runtime.complete(scene, 4, 5, 11)) {
                this.start(scene, 32, NiemThoC2Runtime.offer(19, 11, 12, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK19_OFFER}, NiemThoC2StoryData.TASK19_ACCEPT, NiemThoC2StoryData.TASK19_REJECT));
                return false;
            }
        }
        if (scene.actorActivationRequested(34)) {
            if (scene.session.story.mainTaskProgress == 19 && !NiemThoC2Runtime.complete(scene, 4, 5, 17)) {
                this.start(scene, 34, new JonesHandoff(false));
                return false;
            }
            if (scene.session.story.mainTaskProgress == 20 && NiemThoC2Runtime.complete(scene, 4, 5, 17) && scene.sourcePetRecordObtained(1, 19) && !NiemThoC2Runtime.complete(scene, 4, 5, 18)) {
                this.start(scene, 34, new JonesHandoff(true));
                return false;
            }
            if (NiemThoC2Runtime.complete(scene, 4, 5, 18)) {
                this.start(scene, 34, new JonesExchange());
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, CITY_NPCS)) != null) {
            this.event = blocking;
            return false;
        }
        if (NiemThoC2Runtime.tryCityTransitions(scene)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return NiemThoC2Runtime.tryCityTransitions(scene);
    }

    private boolean tickShop(VqsvGameRuntime.Scene scene) {
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, SHOP_SERVICES);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        return this.tickInteriorTransition(scene, 0, 7);
    }

    private boolean tickHomeOne(VqsvGameRuntime.Scene scene) {
        if (scene.actorActivationRequested(8) && NiemThoC2Runtime.status(scene, 10) < 0 && !NiemThoC2Runtime.complete(scene, 11, 19, 0)) {
            this.start(scene, 8, new OfferFlow(11, 19, 10, 0, 7, NiemThoC2StoryData.TASK10_OFFER, NiemThoC2StoryData.TASK10_ACCEPT, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK10_REJECT}));
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, HOME_ONE_NPC);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        return this.tickInteriorTransition(scene, 0, 26);
    }

    private boolean tickHomeTwo(VqsvGameRuntime.Scene scene) {
        return this.tickInteriorTransition(scene, 0, 16);
    }

    private boolean tickHomeThree(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (scene.actorActivationRequested(9)) {
            if (NiemThoC2Runtime.status(scene, 12) == 1 && NiemThoC2Runtime.complete(scene, 4, 5, 6) && scene.session.world.sourceWorldFlags.contains(13) && !NiemThoC2Runtime.complete(scene, 11, 21, 1)) {
                this.start(scene, 9, new CompletionFlow(11, 21, 1, 12, 13, RewardKind.ITEM, 10, 5, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK12_COMPLETE}));
                return false;
            }
            if (NiemThoC2Runtime.status(scene, 12) < 0 && !NiemThoC2Runtime.complete(scene, 11, 21, 0)) {
                this.start(scene, 9, new OfferFlow(11, 21, 12, 0, -1, NiemThoC2StoryData.TASK12_OFFER, NiemThoC2StoryData.TASK12_ACCEPT, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK12_REJECT}));
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, HOME_THREE_NPC)) != null) {
            this.event = blocking;
            return false;
        }
        return this.tickInteriorTransition(scene, 0, 17);
    }

    private boolean tickHomeFour(VqsvGameRuntime.Scene scene) {
        Blocking blocking;
        if (scene.actorActivationRequested(9)) {
            if (NiemThoC2Runtime.status(scene, 19) == 1 && NiemThoC2Runtime.complete(scene, 4, 5, 11) && scene.session.world.sourceWorldFlags.contains(12) && !NiemThoC2Runtime.complete(scene, 11, 22, 0)) {
                this.start(scene, 9, new CompletionFlow(11, 22, 0, 19, 12, RewardKind.ITEM, 1, 5, NiemThoC2StoryData.TASK19_COMPLETE));
                return false;
            }
            if (NiemThoC2Runtime.complete(scene, 11, 22, 0) && NiemThoC2Runtime.status(scene, 20) < 0 && !NiemThoC2Runtime.complete(scene, 11, 22, 1)) {
                this.start(scene, 9, new OfferFlow(11, 22, 20, 1, 1, new NiemThoC2StoryData.Line[]{NiemThoC2StoryData.TASK20_OFFER}, NiemThoC2StoryData.TASK20_ACCEPT, NiemThoC2StoryData.TASK20_REJECT));
                return false;
            }
        }
        if ((blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, HOME_FOUR_NPC)) != null) {
            this.event = blocking;
            return false;
        }
        return this.tickInteriorTransition(scene, 0, 18);
    }

    private boolean tickInteriorTransition(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (scene.trySourceTransition(n, 2, 4, 5, n2)) {
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return scene.trySourceTransition(n, 2, 4, 5, n2);
    }

    private static boolean tryCityTransitions(VqsvGameRuntime.Scene scene) {
        return scene.trySourceTransition(2, 0, 4, 4, 1) || scene.trySourceTransition(6, 0, 9, 2, 7) || scene.trySourceTransition(20, 0, 4, 6, 0) || NiemThoC2Runtime.complete(scene, 4, 5, 19) && scene.session.story.mainTaskProgress >= 24 && scene.trySourceTransition(21, 3, 4, 9, 0) || scene.trySourceTransition(22, 1, 4, 1, 45) || scene.trySourceTransition(7, 0, 11, 18, 0) || scene.trySourceTransition(16, 0, 11, 20, 0) || scene.trySourceTransition(17, 0, 11, 21, 0) || scene.trySourceTransition(18, 0, 11, 22, 0) || scene.trySourceTransition(26, 0, 11, 19, 0);
    }

    private static boolean postGymCityHandoffPending(VqsvGameRuntime.Scene scene) {
        return !NiemThoC2Runtime.complete(scene, 4, 5, 12) && (NiemThoC2Runtime.complete(scene, 9, 2, 1) || NiemThoC2Runtime.complete(scene, 4, 5, 14) || scene.session.progression.badges.achieved(4));
    }

    private void start(VqsvGameRuntime.Scene scene, int n, Blocking blocking) {
        scene.consumeActorActivation();
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        this.event = blocking;
    }

    private boolean warning(VqsvGameRuntime.Scene scene, boolean bl, int n, int n2, int n3, int n4, NiemThoC2StoryData.Line line, int n5, int n6, int n7, String string) {
        boolean bl2 = scene.playerIntersectsSourceRect(n, n2, n3, n4);
        if (!bl2) {
            bl = false;
        }
        if (bl2 && !bl) {
            this.event = new WarningPushback(line, n5, n6, n7, string);
            return true;
        }
        return bl;
    }

    private static OfferFlow offer(int n, int n2, int n3, NiemThoC2StoryData.Line[] lineArray, NiemThoC2StoryData.Line[] lineArray2, NiemThoC2StoryData.Line line) {
        return new OfferFlow(4, 5, n, n2, n3, lineArray, lineArray2, new NiemThoC2StoryData.Line[]{line});
    }

    private static VqsvSourceNpcDispatchFlow.Entry npc(int n, int n2, String string, String string2) {
        return VqsvSourceNpcDispatchFlow.ordinary(n, n2, string, string2);
    }

    private static int status(VqsvGameRuntime.Scene scene, int n) {
        return scene.sourceBranchTaskStatus(n);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene=" + n + " room=" + n2 + " group=" + n3 + " op14 " + string);
    }

    private static void show(VqsvGameRuntime.Scene scene, NiemThoC2StoryData.Line line) {
        scene.text = line.taskTip ? TextBox.taskTip(line.text) : TextBox.dialog(scene.font, line.speaker, line.text, line.side, 0);
    }

    private static BattleRuntimeAdapter transitionBattle(BattleRequest battleRequest) {
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
    }

    private static Blocking grant(VqsvGameRuntime.Scene scene, RewardKind rewardKind, int n, int n2) {
        switch (rewardKind.ordinal()) {
            case 1: {
                return scene.op17Item(0, n, n2);
            }
            case 2: {
                return scene.op18Material(0, n, n2);
            }
            case 3: {
                return scene.op19SpecialReward(n, n2);
            }
            case 4: {
                return scene.op31CurrencyReward(0, n, n2);
            }
        }
        return null;
    }

    private static final class FutureTask22Handoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private FutureTask22Handoff() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (scene.session.story.mainTaskProgress != 21 && !NiemThoC2Runtime.postGymCityHandoffPending(scene)) {
                scene.session.story.trace().add("PENDING NTC-TASK-I1 task22 handoff rejected expected=21 actual=" + scene.session.story.mainTaskProgress);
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
            Actor actor = scene.actors[33];
            if (this.phase == 0) {
                actor.visible = true;
                actor.direction = 3;
                actor.applyMode(1);
                this.wait = new ActorTimedMove(33, 3, 4, 44);
                return false;
            }
            if (this.phase == 1) {
                this.wait = new SourceOpcode7ActorAnimation(33, 0, 2);
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NiemThoC2StoryData.FUTURE_TASK22[0]);
                return false;
            }
            if (this.phase == 3) {
                scene.op5ActorEffect(0, -1, 7, 0, 0);
                this.wait = new Delay(15);
                return false;
            }
            if (this.phase == 4) {
                this.wait = new Lines(NiemThoC2StoryData.FUTURE_TASK22[1], NiemThoC2StoryData.FUTURE_TASK22[2]);
                return false;
            }
            if (this.phase == 5) {
                this.wait = new ActorTimedMove(33, 1, 8, 20);
                return false;
            }
            if (this.phase == 6) {
                actor.visible = false;
                actor.applyMode(0);
                this.wait = new Lines(NiemThoC2StoryData.FUTURE_TASK22[3]);
                return false;
            }
            if (scene.session.story.mainTaskProgress < 22) {
                scene.sourceSetMainTaskProgress(22, "scene4 room5 group12 future handoff");
            } else {
                scene.session.story.trace().add("PORTED source scene4 room5 group12 preserves main task progress=" + scene.session.story.mainTaskProgress);
            }
            NiemThoC2Runtime.finish(scene, 4, 5, 12, "gated task22 handoff after scene9 room2 group1");
            return true;
        }
    }

    private static final class FutureTask24Handoff
    implements Blocking {
        private int phase;
        private Blocking wait;

        private FutureTask24Handoff() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (scene.session.story.mainTaskProgress != 23) {
                scene.session.story.trace().add("PENDING NTC-TASK-I1 task24 handoff rejected expected=23 actual=" + scene.session.story.mainTaskProgress);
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
            Actor actor = scene.actors[49];
            Actor actor2 = scene.actors[50];
            if (this.phase == 0) {
                actor.visible = true;
                actor.direction = 2;
                actor.applyMode(1);
                actor2.visible = true;
                actor2.direction = 1;
                actor2.applyMode(1);
                this.wait = new ActorTimedMove(50, 1, 4, 40);
                return false;
            }
            if (this.phase == 1) {
                this.wait = new ActorTimedMove(50, 0, 4, 8);
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NiemThoC2StoryData.FUTURE_TASK24[0], NiemThoC2StoryData.FUTURE_TASK24[1], NiemThoC2StoryData.FUTURE_TASK24[2]);
                return false;
            }
            if (this.phase == 3) {
                scene.op5ActorEffect(1, 49, 7, 0, 0);
                scene.op5ActorEffect(1, -1, 7, 0, 0);
                scene.session.story.trace().add("PORTED source scene4 room5 group19 op72 ids=[49,-1] animations=[7,7]");
                this.wait = new Delay(15);
                return false;
            }
            if (this.phase == 4) {
                this.wait = new Lines(NiemThoC2StoryData.FUTURE_TASK24[3], NiemThoC2StoryData.FUTURE_TASK24[4], NiemThoC2StoryData.FUTURE_TASK24[5], NiemThoC2StoryData.FUTURE_TASK24[6]);
                return false;
            }
            if (this.phase == 5) {
                this.wait = new ActorTimedMove(49, 3, 4, 4);
                return false;
            }
            if (this.phase == 6) {
                actor.visible = false;
                actor.applyMode(0);
                actor2.visible = false;
                actor2.applyMode(0);
                this.wait = new Lines(NiemThoC2StoryData.FUTURE_TASK24[7]);
                return false;
            }
            scene.sourceSetMainTaskProgress(24, "scene4 room5 group19 future handoff");
            NiemThoC2Runtime.finish(scene, 4, 5, 19, "gated task24 handoff after scene4 room8 group0");
            return true;
        }
    }

    private static final class CompletionFlow
    implements Blocking {
        private final int scene;
        private final int room;
        private final int group;
        private final int task;
        private final int consumeFlag;
        private final RewardKind reward;
        private final int rewardId;
        private final int quantity;
        private final NiemThoC2StoryData.Line[] lines;
        private int phase;
        private Blocking wait;

        private CompletionFlow(int n, int n2, int n3, int n4, int n5, RewardKind rewardKind, int n6, int n7, NiemThoC2StoryData.Line[] lineArray) {
            this.scene = n;
            this.room = n2;
            this.group = n3;
            this.task = n4;
            this.consumeFlag = n5;
            this.reward = rewardKind;
            this.rewardId = n6;
            this.quantity = n7;
            this.lines = lineArray;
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
                this.wait = new Lines(this.lines);
                return false;
            }
            if (this.phase == 1) {
                if (this.consumeFlag >= 0) {
                    scene.session.world.sourceWorldFlags.remove(this.consumeFlag);
                }
                this.wait = NiemThoC2Runtime.grant(scene, this.reward, this.rewardId, this.quantity);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.task >= 0) {
                scene.sourceCompleteBranchTask(this.task);
            }
            NiemThoC2Runtime.finish(scene, this.scene, this.room, this.group, "completion task=" + this.task + " consumeFlag=" + this.consumeFlag + " reward=" + String.valueOf((Object)this.reward));
            return true;
        }
    }

    private static enum RewardKind {
        NONE,
        ITEM,
        MATERIAL,
        SPECIAL,
        MONEY;

    }

    private static final class OfferFlow
    implements Blocking {
        private final int scene;
        private final int room;
        private final int task;
        private final int group;
        private final int flag;
        private final NiemThoC2StoryData.Line[] pre;
        private final NiemThoC2StoryData.Line[] acceptedLines;
        private final NiemThoC2StoryData.Line[] rejectedLines;
        private final SourceEffect preEffect;
        private int phase;
        private Blocking wait;

        private OfferFlow(int n, int n2, int n3, int n4, int n5, NiemThoC2StoryData.Line[] lineArray, NiemThoC2StoryData.Line[] lineArray2, NiemThoC2StoryData.Line[] lineArray3) {
            this(n, n2, n3, n4, n5, lineArray, lineArray2, lineArray3, null);
        }

        private OfferFlow(int n, int n2, int n3, int n4, int n5, NiemThoC2StoryData.Line[] lineArray, NiemThoC2StoryData.Line[] lineArray2, NiemThoC2StoryData.Line[] lineArray3, SourceEffect sourceEffect) {
            this.scene = n;
            this.room = n2;
            this.task = n3;
            this.group = n4;
            this.flag = n5;
            this.pre = lineArray;
            this.acceptedLines = lineArray2;
            this.rejectedLines = lineArray3;
            this.preEffect = sourceEffect;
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
            if (this.phase == 0) {
                this.wait = this.preEffect == null ? new Lines(this.pre) : new EffectLines(this.pre, this.preEffect);
                return false;
            }
            if (this.phase == 1) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, this.task, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            boolean bl2 = bl = NiemThoC2Runtime.status(scene2, this.task) == 1;
            if (this.phase == 2) {
                this.wait = new Lines(bl ? this.acceptedLines : this.rejectedLines);
                if (!bl) {
                    this.phase = 90;
                }
                return false;
            }
            if (!bl || this.phase >= 90) {
                return true;
            }
            if (this.flag >= 0) {
                scene2.session.world.sourceWorldFlags.add(this.flag);
            }
            NiemThoC2Runtime.finish(scene2, this.scene, this.room, this.group, "accepted branch task" + this.task + " flag=" + this.flag);
            return true;
        }
    }

    private static final class BattleFlow
    implements Blocking {
        private final int group;
        private final VqsvBattleEventDescriptor descriptor;
        private final SourceEffect preEffect;
        private final NiemThoC2StoryData.Line[] pre;
        private final NiemThoC2StoryData.Line[] post;
        private final NiemThoC2StoryData.Line[] loss;
        private final RewardKind reward;
        private final int rewardId;
        private final int quantity;
        private final int flag;
        private final int completeTask;
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private BattleFlow(int n, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, SourceEffect sourceEffect, NiemThoC2StoryData.Line[] lineArray, NiemThoC2StoryData.Line[] lineArray2, NiemThoC2StoryData.Line[] lineArray3, RewardKind rewardKind, int n2, int n3, int n4, int n5) {
            this.group = n;
            this.descriptor = vqsvBattleEventDescriptor;
            this.preEffect = sourceEffect;
            this.pre = lineArray;
            this.post = lineArray2;
            this.loss = lineArray3;
            this.reward = rewardKind;
            this.rewardId = n2;
            this.quantity = n3;
            this.flag = n4;
            this.completeTask = n5;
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
                this.wait = this.preEffect == null ? new Lines(this.pre) : new EffectLines(this.pre, this.preEffect);
                return false;
            }
            if (this.phase == 1) {
                if (this.battle == null) {
                    BattleRequest battleRequest = this.descriptor.request(scene, 0);
                    NguyenMocRoutePresentationPolicy.enterBattle(scene, "ntc-c2-group" + this.group);
                    this.battle = NiemThoC2Runtime.transitionBattle(battleRequest);
                }
                if (!this.battle.tick(scene)) {
                    return false;
                }
                this.battle = null;
                NguyenMocRoutePresentationPolicy.resumeWorld(scene, "ntc-c2-group" + this.group);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                boolean bl;
                this.descriptor.consumeOp47(scene);
                boolean bl2 = bl = scene.battleResultIndex >= 0 && this.descriptor.op47BranchTargets[scene.battleResultIndex] == this.descriptor.op47BranchTargets[0];
                if (!bl) {
                    if (this.loss.length == 0) {
                        return true;
                    }
                    this.wait = new Lines(this.loss);
                    this.phase = 90;
                    return false;
                }
                ++this.phase;
                return false;
            }
            if (this.phase >= 90) {
                return true;
            }
            if (this.phase == 3) {
                this.wait = new Lines(this.post);
                return false;
            }
            if (this.phase == 4) {
                this.wait = NiemThoC2Runtime.grant(scene, this.reward, this.rewardId, this.quantity);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.flag >= 0) {
                scene.session.world.sourceWorldFlags.add(this.flag);
            }
            if (this.completeTask >= 0) {
                scene.sourceCompleteBranchTask(this.completeTask);
            }
            NiemThoC2Runtime.finish(scene, 4, 5, this.group, "battle victory flag=" + this.flag + " completeTask=" + this.completeTask + " reward=" + String.valueOf((Object)this.reward));
            return true;
        }
    }

    private static final class SourceEffect {
        private final int mode;
        private final int actor;
        private final int animation;

        private SourceEffect(int n, int n2, int n3) {
            this.mode = n;
            this.actor = n2;
            this.animation = n3;
        }
    }

    private static final class Task18Quiz
    implements Blocking {
        private int phase;
        private int choice = -1;
        private Blocking wait;
        private boolean up;
        private boolean down;

        private Task18Quiz() {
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
                this.wait = new Lines(NiemThoC2StoryData.TASK18_QUIZ);
                return false;
            }
            if (this.phase == 1) {
                scene.choice = ChoiceBox.optionUi(0, NiemThoC2StoryData.TASK18_OPTIONS);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                if (scene.keyUp && !this.up) {
                    scene.choice.move(-1);
                }
                if (scene.keyDown && !this.down) {
                    scene.choice.move(1);
                }
                this.up = scene.keyUp;
                this.down = scene.keyDown;
                if (scene.keyBack) {
                    this.choice = 0;
                } else if (scene.key0) {
                    this.choice = scene.choice.selectedIndex();
                } else {
                    return false;
                }
                scene.choice = null;
                scene.consumeConfirm();
                this.phase = this.choice == 1 ? 3 : 20;
                return false;
            }
            if (this.phase == 3) {
                this.wait = new Lines(NiemThoC2StoryData.TASK18_CORRECT[0], NiemThoC2StoryData.TASK18_CORRECT[1]);
                return false;
            }
            if (this.phase == 4) {
                scene.session.world.sourceWorldFlags.remove(11);
                this.wait = new Lines(NiemThoC2StoryData.TASK18_CORRECT[2]);
                return false;
            }
            if (this.phase == 5) {
                this.wait = scene.op17Item(0, 6, 5);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 6) {
                scene.sourceCompleteBranchTask(18);
                NiemThoC2Runtime.finish(scene, 4, 5, 10, "task18 correct quiz option1 reward item6x5");
                return true;
            }
            if (this.phase == 20) {
                this.wait = new Lines(NiemThoC2StoryData.TASK18_WRONG);
                this.phase = 90;
                return false;
            }
            return this.phase >= 90;
        }
    }

    private static final class JonesHandoff
    implements Blocking {
        private final boolean completion;
        private int phase;
        private Blocking wait;

        private JonesHandoff(boolean bl) {
            this.completion = bl;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            int n;
            int n2 = n = this.completion ? 20 : 19;
            if (scene.session.story.mainTaskProgress != n) {
                scene.session.story.trace().add("PENDING NTC-TASK-I1 Jones handoff rejected expected=" + n + " actual=" + scene.session.story.mainTaskProgress);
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
            if (!this.completion) {
                if (this.phase == 0) {
                    this.wait = new Lines(NiemThoC2StoryData.JONES_19_TO_20[0], NiemThoC2StoryData.JONES_19_TO_20[1]);
                    return false;
                }
                if (this.phase == 1) {
                    scene.op5ActorEffect(0, -1, 11, 0, 0);
                    this.wait = new Delay(15);
                    return false;
                }
                if (this.phase == 2) {
                    this.wait = new Lines(NiemThoC2StoryData.JONES_19_TO_20[2], NiemThoC2StoryData.JONES_19_TO_20[3], NiemThoC2StoryData.JONES_19_TO_20[4], NiemThoC2StoryData.JONES_19_TO_20[5], NiemThoC2StoryData.JONES_19_TO_20[6], NiemThoC2StoryData.JONES_19_TO_20[7]);
                    return false;
                }
                scene.sourceSetMainTaskProgress(20, "scene4 room5 group17 Jones");
                NiemThoC2Runtime.finish(scene, 4, 5, 17, "main task19->20");
                return true;
            }
            if (this.phase == 0) {
                this.wait = new Lines(NiemThoC2StoryData.JONES_20_TO_21[0], NiemThoC2StoryData.JONES_20_TO_21[1]);
                return false;
            }
            if (this.phase == 1) {
                scene.op5ActorEffect(0, -1, 11, 0, 0);
                this.wait = new Delay(15);
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NiemThoC2StoryData.JONES_20_TO_21[2], NiemThoC2StoryData.JONES_20_TO_21[3]);
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op19SpecialReward(0, 1);
                return false;
            }
            if (this.phase == 4) {
                this.wait = scene.op17Item(0, 14, 1);
                return false;
            }
            if (this.phase == 5) {
                NguyenMocRoutePresentationPolicy.enterWorld(scene, "scene4-room5-group18-op66-mode6");
                scene.session.story.trace().add("PORTED source scene4 room5 group18 op66 mode6 track3");
                this.wait = new Lines(NiemThoC2StoryData.JONES_20_TO_21[4], NiemThoC2StoryData.JONES_20_TO_21[5], NiemThoC2StoryData.JONES_20_TO_21[6], NiemThoC2StoryData.JONES_20_TO_21[7]);
                return false;
            }
            scene.sourceSetMainTaskProgress(21, "scene4 room5 group18 Jones");
            NiemThoC2Runtime.finish(scene, 4, 5, 13, "op23 release east frontier");
            NiemThoC2Runtime.finish(scene, 4, 5, 18, "main task20->21 rewards special0 item14");
            return true;
        }
    }

    private static final class JonesExchange
    implements Blocking {
        private int phase;
        private int choice = -1;
        private Blocking wait;
        private boolean up;
        private boolean down;

        private JonesExchange() {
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
                int n = scene.session.progression.collection.collectedSpeciesCount();
                scene.text = TextBox.dialog(scene.font, "Jones", "Hi\u1ec7n t\u1ea1i \u0111\u00e3 t\u00ecm \u0111\u01b0\u1ee3c " + n + " lo\u1ea1i s\u1ee7ng v\u1eadt, c\u00f2n " + Math.max(0, 202 - n) + " lo\u1ea1i ch\u01b0a \u0111\u1ea1t \u0111\u01b0\u1ee3c.", -1, 0);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                scene.text = TextBox.dialog(scene.font, "Jones", "\u1ed4n c\u1ea3 ch\u1ee9, c\u00f2n c\u1ea7n tr\u1ee9ng s\u1ee7ng v\u1eadt n\u1eefa kh\u00f4ng?", -1, 0);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 2) {
                scene.choice = ChoiceBox.optionUi(0, new String[]{"Tr\u1ee9ng s\u1ee7ng v\u1eadt - 5000", "Tr\u1ee9ng Pet V4 - 7000", "Tr\u1ee9ng Pet th\u1ea7n V4 - 150000", "R\u1eddi \u0111i"});
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                if (scene.keyUp && !this.up) {
                    scene.choice.move(-1);
                }
                if (scene.keyDown && !this.down) {
                    scene.choice.move(1);
                }
                this.up = scene.keyUp;
                this.down = scene.keyDown;
                if (scene.keyBack) {
                    this.choice = 3;
                } else if (scene.key0) {
                    this.choice = scene.choice.selectedIndex();
                } else {
                    return false;
                }
                scene.choice = null;
                scene.consumeConfirm();
                if (this.choice == 3) {
                    return true;
                }
                if (this.choice == 1 || this.choice == 2) {
                    ++this.phase;
                    return false;
                }
                if (!VqsvSourceOps.sourceCanPay(scene, 0, 5000)) {
                    scene.text = TextBox.openBox("Kh\u00f4ng \u0111\u1ee7 5000 ti\u1ec1n \u0111\u1ec3 \u0111\u1ed5i tr\u1ee9ng s\u1ee7ng v\u1eadt.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 90;
                    return false;
                }
                ++this.phase;
                return false;
            }
            if (this.phase == 4) {
                if (this.choice == 1 || this.choice == 2) {
                    int n = this.choice == 1 ? 11 : 12;
                    V4EggShopService.PurchaseResult purchaseResult = V4_EGG_SHOP.purchase(n, scene.session.inventory.currency, scene.session.inventory.specialRewards);
                    if (purchaseResult.outcome != V4EggShopService.Outcome.PURCHASED) {
                        scene.text = TextBox.openBox("Kh\u00f4ng \u0111\u1ee7 kim ti\u1ec1n \u0111\u1ec3 mua " + V4EggCatalog.instance().name(n) + ".");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        this.phase = 90;
                        return false;
                    }
                    scene.text = TextBox.openBox("\u0110\u00e3 mua " + V4EggCatalog.instance().name(n) + " x1.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("UNIFIED-DESIGN Jones V4 egg purchase item=" + n + " price=" + purchaseResult.price + " money=" + purchaseResult.moneyAfter + " count=" + purchaseResult.eggCountAfter);
                    return false;
                }
                this.wait = scene.op31CurrencyReward(1, 0, 5000);
                return false;
            }
            if (this.phase == 5) {
                if (this.choice == 1 || this.choice == 2) {
                    NiemThoC2Runtime.finish(scene, 4, 5, 15, "Jones repeat V4 egg purchase item=" + (this.choice == 1 ? 11 : 12));
                    return true;
                }
                this.wait = scene.op19SpecialReward(0, 1);
                return false;
            }
            if (this.phase == 6) {
                NiemThoC2Runtime.finish(scene, 4, 5, 15, "Jones repeat exchange money5000 special0x1");
                return true;
            }
            return this.phase >= 90;
        }
    }

    private static final class WarningPushback
    implements Blocking {
        private final NiemThoC2StoryData.Line line;
        private final int direction;
        private final int speed;
        private final int duration;
        private final String reason;
        private int phase;
        private Blocking wait;

        private WarningPushback(NiemThoC2StoryData.Line line, int n, int n2, int n3, String string) {
            this.line = line;
            this.direction = n;
            this.speed = n2;
            this.duration = n3;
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
                NiemThoC2Runtime.show(scene, this.line);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(this.direction, this.speed, this.duration);
                return false;
            }
            scene.session.story.trace().add("PORTED source NTC-C2 warning " + this.reason);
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

    private static final class SourceOpcode7ActorAnimation
    implements Blocking {
        private final int actorId;
        private final int state;
        private final int direction;
        private boolean started;
        private int waited;

        private SourceOpcode7ActorAnimation(int n, int n2, int n3) {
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
            ++this.waited;
            if (!actor.consumeCycleComplete() && !actor.anim.isOnLastFrame() && this.waited <= 45) {
                return false;
            }
            actor.applyMode(0);
            return true;
        }
    }

    private static final class EffectLines
    implements Blocking {
        private final NiemThoC2StoryData.Line[] lines;
        private final SourceEffect effect;
        private int index;
        private boolean effectApplied;
        private Blocking wait;

        private EffectLines(NiemThoC2StoryData.Line[] lineArray, SourceEffect sourceEffect) {
            this.lines = lineArray == null ? new NiemThoC2StoryData.Line[]{} : lineArray;
            this.effect = sourceEffect;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
            }
            if (this.index == 1 && !this.effectApplied) {
                scene.op5ActorEffect(this.effect.mode, this.effect.actor, this.effect.animation, 0, 0);
                this.effectApplied = true;
                return false;
            }
            if (this.index >= this.lines.length) {
                return true;
            }
            NiemThoC2Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static final class Lines
    implements Blocking {
        private final NiemThoC2StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        private Lines(NiemThoC2StoryData.Line ... lineArray) {
            this.lines = lineArray == null ? new NiemThoC2StoryData.Line[]{} : lineArray;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
            }
            if (this.index >= this.lines.length) {
                return true;
            }
            NiemThoC2Runtime.show(scene, this.lines[this.index++]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

