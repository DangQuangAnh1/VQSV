/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.Delay;
import vqsv.game.ThuyMocAmbientData;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.game.VqsvSourceOps;
import vqsv.ui.text.TextBox;

final class Scene1ThreeMapInteractionRuntime {
    private Scene1ThreeMapInteractionRuntime() {
    }

    static Blocking tryStartRoom0(VqsvGameRuntime.Scene scene) {
        for (ThuyMocAmbientData.Entry entry : ThuyMocAmbientData.room(1, 0)) {
            Blocking blocking;
            if (entry.actorId == 35 || (blocking = Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, entry)) == null) continue;
            return blocking;
        }
        return null;
    }

    static Blocking tryStartRoom1(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 25, 44);
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 25, 2, 5);
        if (blocking != null) {
            return blocking;
        }
        blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 44, 3, 4);
        if (blocking != null) {
            return blocking;
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 1, 2) && Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, 49)) {
            return new SourceNpcBattleFlow(1, 1, 2, 49, VqsvBattleEventDescriptor.SCENE1_ROOM1_GROUP2_MAGHULL, "Maghull", "Cho ta bi\u1ebft th\u1ef1c l\u1ef1c c\u1ee7a ng\u01b0\u01a1i \u0111\u1ebfn \u0111\u00e2u!", new String[]{"Nh\u1eefng th\u1ee9 n\u00e0y l\u00e0 ph\u1ea7n th\u01b0\u1edfng d\u00e0nh cho ng\u01b0\u01a1i."}, 4, 3);
        }
        if (scene.session.story.eventState.sourceEventStateComplete(1, 1, 2)) {
            return Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 1, 49));
        }
        return null;
    }

    static Blocking tryStartRoom2(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 4, 25);
        if (scene.session.story.eventState.sourceEventStateComplete(1, 2, 3) && !scene.session.story.eventState.sourceEventStateComplete(1, 2, 0) && scene.playerIntersectsSourceRect(47, 144, 144, 16)) {
            return new Room2LanniGiftFlow();
        }
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 4, 1, 6);
        if (blocking != null) {
            return blocking;
        }
        blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 25, 1, 2);
        if (blocking != null) {
            return blocking;
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 2, 1) && Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, 27)) {
            return new SourceNpcBattleFlow(1, 2, 1, 27, VqsvBattleEventDescriptor.SCENE1_ROOM2_GROUP1_LANNI, "Lanni", "Tr\u01b0\u1edbc khi \u0111i, trao \u0111\u1ed5i qua m\u1ed9t ch\u00fat \u0111\u00e3!", new String[]{"Neil qu\u1ea3 nhi\u00ean l\u00e0 \u01b0u t\u00fa nh\u1ea5t.", "Nh\u1eefng th\u1ee9 n\u00e0y cho ng\u01b0\u01a1i."}, 5, 2);
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 2, 2) && Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, 28)) {
            return new SourceNpcBattleFlow(1, 2, 2, 28, VqsvBattleEventDescriptor.SCENE1_ROOM2_GROUP2_JOHNNY, "Johnny", "L\u1ea7n tr\u01b0\u1edbc ng\u01b0\u01a1i may m\u1eafn m\u1edbi th\u1eafng ta, l\u1ea7n n\u00e0y ta mu\u1ed1n khi\u00eau chi\u1ebfn l\u1ea1i tr\u01b0\u1edbc khi ng\u01b0\u01a1i \u0111i.", new String[]{"\u00c0 ... ta thua, nh\u01b0ng ng\u01b0\u01a1i c\u0169ng c\u00f2n \u00edt..."}, 1, 2);
        }
        if (scene.session.story.eventState.sourceEventStateComplete(1, 2, 1) && (blocking = Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 2, 27))) != null) {
            return blocking;
        }
        if (scene.session.story.eventState.sourceEventStateComplete(1, 2, 2)) {
            return Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 2, 28));
        }
        return null;
    }

    static Blocking tryStartRoom3(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.eventState.op15CheckEventState(1, 0, 0) && !scene.session.story.eventState.sourceEventStateComplete(1, 3, 8) && scene.playerIntersectsSourceRect(32, 96, 64, 48)) {
            return new PhoenixTempleBarrierFlow();
        }
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 0, 47);
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 0, 2, 9);
        if (blocking != null) {
            return blocking;
        }
        blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 47, 2, 1);
        if (blocking != null) {
            return blocking;
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 3, 5) && Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, 52)) {
            return new SourceNpcBattleFlow(1, 3, 5, 52, VqsvBattleEventDescriptor.SCENE1_ROOM3_GROUP5_GEORGE, "George", "\u0110\u1ebfn \u0111\u00e2y trao \u0111\u1ed5i qua \u0111\u00e3.", new String[]{"Qu\u1ea3 nhi\u00ean r\u1ea5t m\u1ea1nh."}, 4, 2);
        }
        if (scene.session.story.eventState.sourceEventStateComplete(1, 3, 5) && (blocking = Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 3, 52))) != null) {
            return blocking;
        }
        return Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 3, 57));
    }

    static Blocking tryStartRoom4(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 30);
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 30, 2, 1);
        if (blocking != null) {
            return blocking;
        }
        if (scene.session.story.eventState.sourceEventStateComplete(1, 4, 0)) {
            return Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 4, 53));
        }
        return null;
    }

    static Blocking tryStartRoom5(VqsvGameRuntime.Scene scene) {
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, VqsvSourceNpcDispatchFlow.wharfService(26, 0, "Thuy\u1ec1n tr\u01b0\u1edfng", "Mu\u1ed1n l\u00ean thuy\u1ec1n \u0111i \u0111\u00e2u?", 0));
        if (blocking != null) {
            return blocking;
        }
        blocking = Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 5, 27));
        if (blocking != null) {
            return blocking;
        }
        blocking = Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 5, 28));
        if (blocking != null) {
            return blocking;
        }
        return Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, 29) ? new AbellShopFlow(ThuyMocAmbientData.entry(1, 5, 29)) : null;
    }

    static Blocking tryStartRoom6(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 23);
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 23, 2, 5);
        if (blocking != null) {
            return blocking;
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 6, 0) && Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, 25)) {
            return new SourceNpcBattleFlow(1, 6, 0, 25, VqsvBattleEventDescriptor.SCENE1_ROOM6_GROUP0_HARRY, "Harry", "Ng\u00e0y h\u00f4m nay kh\u00e1 t\u1ed1t.", new String[]{"Nh\u1eefng v\u1eadt n\u00e0y cho ng\u01b0\u01a1i, c\u00f3 th\u1ec3 c\u00f3 t\u00e1c d\u1ee5ng."}, 4, 2);
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 6, 1) && Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, 27)) {
            return new SourceNpcBattleFlow(1, 6, 1, 27, VqsvBattleEventDescriptor.SCENE1_ROOM6_GROUP1_ASIA, "Asia", "A a a ~ ta l\u00e0 hu\u1ea5n luy\u1ec7n s\u01b0 s\u1ee7ng v\u1eadt vui v\u1ebb", new String[]{"Gh\u00e9t th\u1eadt, ng\u01b0\u01a1i l\u00e0m ti\u00eau tan k\u1ebf ho\u1ea1ch l\u1eadp k\u1ef7 l\u1ee5c 200 l\u1ea7n b\u1ea5t b\u1ea1i c\u1ee7a ta r\u1ed3i ..."}, 1, 2);
        }
        if (scene.session.story.eventState.sourceEventStateComplete(1, 6, 0) && (blocking = Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 6, 25))) != null) {
            return blocking;
        }
        if (scene.session.story.eventState.sourceEventStateComplete(1, 6, 1)) {
            return Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(1, 6, 27));
        }
        return null;
    }

    static Blocking tryStartScene11Room7(VqsvGameRuntime.Scene scene) {
        return Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(11, 7, 8));
    }

    static Blocking tryStartScene11Room4(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 11);
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 11, 1, 4);
        if (blocking != null) {
            return blocking;
        }
        blocking = Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(11, 4, 9));
        return blocking != null ? blocking : Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(11, 4, 10));
    }

    static Blocking tryStartScene11Room5(VqsvGameRuntime.Scene scene) {
        Scene1ThreeMapInteractionRuntime.syncChestVisuals(scene, 9);
        Blocking blocking = Scene1ThreeMapInteractionRuntime.tryStartChest(scene, 9, 1, 5);
        return blocking != null ? blocking : Scene1ThreeMapInteractionRuntime.tryStartAmbient(scene, ThuyMocAmbientData.entry(11, 5, 8));
    }

    private static boolean sourceInteraction(VqsvGameRuntime.Scene scene, int n) {
        return !((VqsvPanelRuntime)scene.session.runtime.ui).visible && scene.actorActivationRequested(n);
    }

    static Blocking tryStartChest(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        if (n3 == 0) {
            throw new IllegalArgumentException("Source world chest cannot grant Tat Trung Cau (item 0): " + scene.session.world.currentSceneId + ":" + scene.session.world.currentRoomIndex + ":" + n);
        }
        if (n2 <= 0) {
            throw new IllegalArgumentException("Source world chest reward quantity must be positive: " + n2);
        }
        if (((VqsvPanelRuntime)scene.session.runtime.ui).visible || !scene.chestActivationRequested(n)) {
            return null;
        }
        return new ChestInteractionFlow(n, n2, n3);
    }

    private static Blocking tryStartAmbient(VqsvGameRuntime.Scene scene, ThuyMocAmbientData.Entry entry) {
        if (entry == null || !Scene1ThreeMapInteractionRuntime.sourceInteraction(scene, entry.actorId)) {
            return null;
        }
        return new VqsvSourceNpcDialogueFlow(entry.actorId, entry.dialogRow, entry.speaker, entry.text);
    }

    static void syncChestVisuals(VqsvGameRuntime.Scene scene, int ... nArray) {
        for (int n : nArray) {
            if (!Scene1ThreeMapInteractionRuntime.chestOpened(scene, n) || n < 0 || n >= scene.actors.length || scene.actors[n] == null) continue;
            scene.actors[n].applyMode(1);
        }
    }

    private static boolean chestOpened(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.world.openedChests.contains(Scene1ThreeMapInteractionRuntime.chestKey(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, n));
    }

    private static String chestKey(int n, int n2, int n3) {
        return n + ":" + n2 + ":" + n3;
    }

    private static void dialog(VqsvGameRuntime.Scene scene, String string, String string2) {
        scene.text = TextBox.dialog(scene.font, string, string2, -1, 0);
    }

    private static void dialog(VqsvGameRuntime.Scene scene, String string, String string2, int n, int n2) {
        scene.text = TextBox.dialog(scene.font, string, string2, n, n2);
    }

    private static void notice(VqsvGameRuntime.Scene scene, String string) {
        scene.text = TextBox.openBox(string);
    }

    private static final class SourceNpcBattleFlow
    implements Blocking {
        private final int sceneId;
        private final int roomIndex;
        private final int groupIndex;
        private final int actorId;
        private final VqsvBattleEventDescriptor descriptor;
        private final String speaker;
        private final String challenge;
        private final String[] afterBattle;
        private final int rewardItemId;
        private final int rewardQuantity;
        private int phase;
        private int afterIndex;
        private Blocking wait;
        private BattleRuntimeAdapter battle;

        private SourceNpcBattleFlow(int n, int n2, int n3, int n4, VqsvBattleEventDescriptor vqsvBattleEventDescriptor, String string, String string2, String[] stringArray, int n5, int n6) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.groupIndex = n3;
            this.actorId = n4;
            this.descriptor = vqsvBattleEventDescriptor;
            this.speaker = string;
            this.challenge = string2;
            this.afterBattle = stringArray;
            this.rewardItemId = n5;
            this.rewardQuantity = n6;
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
                    scene.consumeConfirm();
                    scene.stopPlayerForSourceEvent();
                    scene.session.world.worldEventActor = this.actorId;
                    Scene1ThreeMapInteractionRuntime.dialog(scene, this.speaker, this.challenge);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source scene" + this.sceneId + " room" + this.roomIndex + " group" + this.groupIndex + " op16 actor=" + this.actorId + " and op4 challenge");
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    if (this.battle == null) {
                        this.battle = VqsvBattleRuntimeFactory.create(this.descriptor.request(scene, 0));
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    this.descriptor.consumeOp47(scene);
                    this.phase = 3;
                    return false;
                }
                case 3: {
                    if (this.afterIndex < this.afterBattle.length) {
                        Scene1ThreeMapInteractionRuntime.dialog(scene, this.speaker, this.afterBattle[this.afterIndex++]);
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        return false;
                    }
                    this.phase = 4;
                    return false;
                }
                case 4: {
                    this.wait = scene.op17Item(0, this.rewardItemId, this.rewardQuantity);
                    this.phase = 5;
                    return false;
                }
                case 5: {
                    scene.session.story.eventState.op14CompleteEvent(this.sceneId, this.roomIndex, this.groupIndex);
                    scene.session.story.trace().add("PORTED source scene" + this.sceneId + " room" + this.roomIndex + " group" + this.groupIndex + " op14 complete reward=[0," + this.rewardItemId + "," + this.rewardQuantity + "]");
                    return true;
                }
            }
            return true;
        }
    }

    private static final class Room2LanniGiftFlow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Room2LanniGiftFlow() {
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
                    scene.session.world.worldEventActor = 27;
                    Scene1ThreeMapInteractionRuntime.dialog(scene, "Lanni", "Neil, t\u1edbi \u0111\u00e2y m\u1ed9t ch\u00fat.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source scene1 room2 group0 op15 [1,2,3] op13 rect=[47,144,144,16] start");
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    scene.player.applyMode(3);
                    this.wait = new Delay(12);
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    scene.player.applyMode(0);
                    this.wait = scene.op9SourceEffect("scene1 room2 group0", 2, 0, 0, 0, 0, 0);
                    this.phase = 3;
                    return false;
                }
                case 3: {
                    scene.setPlayerPositionApprox(23, 166);
                    scene.player.applyMode(2);
                    this.wait = new Delay(12);
                    this.phase = 4;
                    return false;
                }
                case 4: {
                    scene.player.applyMode(0);
                    this.wait = scene.op9SourceEffect("scene1 room2 group0", 1, 0, 0, 0, 0, 0);
                    this.phase = 5;
                    return false;
                }
                case 5: {
                    Scene1ThreeMapInteractionRuntime.dialog(scene, "Lanni", "Xem, \u0111\u00e1ng y\u00eau \u0111\u1ea5y ch\u1ee9?");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 6;
                    return false;
                }
                case 6: {
                    Scene1ThreeMapInteractionRuntime.dialog(scene, "Neil", "\u1eeam.", 0, 1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 7;
                    return false;
                }
                case 7: {
                    Scene1ThreeMapInteractionRuntime.dialog(scene, "Lanni", "T\u1eb7ng cho ng\u01b0\u01a1i.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 8;
                    return false;
                }
                case 8: {
                    scene.op5ActorEffect(0, 0, 1, 0, 0);
                    Scene1ThreeMapInteractionRuntime.dialog(scene, "Lanni", "Tuy kh\u00f4ng \u0111\u01b0\u1ee3c t\u1ed1t l\u1eafm nh\u01b0ng l\u00e0 ta \u0111\u00edch th\u00e2n chu\u1ea9n b\u1ecb cho ng\u01b0\u01a1i. \u00c0, s\u1ee7ng v\u1eadt c\u1ee7a ng\u01b0\u01a1i \u0111ang b\u1ecb tr\u1ecdng th\u01b0\u01a1ng, n\u1ebfu kh\u00f4ng cho n\u00f3 u\u1ed1ng thu\u1ed1c, c\u00f3 th\u1ec3 ch\u1ebft trong tr\u1eadn chi\u1ebfn. Ta t\u1ea1m cho n\u00f3 th\u00eam gi\u00e1 tr\u1ecb sinh m\u1ea1ng \u0111\u1ec3 h\u1ed3i ph\u1ee5c.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 9;
                    return false;
                }
                case 9: {
                    scene.op39RefreshPets();
                    Scene1ThreeMapInteractionRuntime.notice(scene, "H\u1ed3i ph\u1ee5c tr\u1ecb s\u1ed1 sinh m\u1ea1ng.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 10;
                    return false;
                }
                case 10: {
                    Scene1ThreeMapInteractionRuntime.dialog(scene, "Neil", "Lanni, tr\u01b0\u1edbc ng\u01b0\u01a1i lu\u00f4n t\u00ecm c\u00e1ch g\u00e2y kh\u00f3 d\u1ec5 cho ta, gi\u1edd l\u1edbn n\u00ean c\u0169ng hi\u1ec3u chuy\u1ec7n r\u1ed3i \u0111\u1ea5y.", 0, 1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 11;
                    return false;
                }
                case 11: {
                    scene.op5ActorEffect(1, 27, 3, 0, 0);
                    Scene1ThreeMapInteractionRuntime.dialog(scene, "Neil", "Ha ha, ta sai! Lanni, c\u00e1m \u01a1n.", 0, 1);
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 12;
                    return false;
                }
                case 12: {
                    VqsvSourceOps.op36PetReward(scene, "scene1 room2 group0", 48, 5, 2, 0, 30, 45);
                    Scene1ThreeMapInteractionRuntime.notice(scene, "\u0110\u1ea1t \u0111\u01b0\u1ee3c \" Tuy\u1ebft C\u1ea7u B\u1ea3o B\u1ea3o \"");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 13;
                    return false;
                }
                case 13: {
                    Scene1ThreeMapInteractionRuntime.notice(scene, "Ti\u1ebfp t\u1ee5c \u0111\u1ebfn B\u00edch Th\u1ee7y Th\u00e0nh");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 14;
                    return false;
                }
                case 14: {
                    scene.player.applyMode(0);
                    scene.session.story.eventState.op14CompleteEvent(1, 2, 0);
                    scene.session.story.trace().add("PORTED source scene1 room2 group0 op14 complete");
                    return true;
                }
            }
            return true;
        }
    }

    private static final class PhoenixTempleBarrierFlow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private PhoenixTempleBarrierFlow() {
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
                scene.stopPlayerForSourceEvent();
                Scene1ThreeMapInteractionRuntime.dialog(scene, "Neil", "Ph\u01b0\u1ee3ng Ho\u00e0ng Th\u1ea7n \u0110i\u1ec7n c\u0169ng kh\u00f4ng ph\u1ea3i l\u00e0 n\u01a1i ng\u01b0\u1eddi th\u01b0\u1eddng c\u00f3 th\u1ec3 \u0111\u1ebfn.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                scene.session.story.trace().add("PORTED source scene1 room3 group2 op15 [1,0,0] op13 rect=[32,96,64,48] op4 barrier");
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 13);
                scene.session.story.trace().add("PORTED source scene1 room3 group2 op10 player=[direction=0,speed=4,duration=13]");
                return false;
            }
            return true;
        }
    }

    private static final class AbellShopFlow
    implements Blocking {
        private final int actorId;
        private int phase;
        private Blocking wait;

        private AbellShopFlow(ThuyMocAmbientData.Entry entry) {
            this.actorId = entry.actorId;
            this.wait = new VqsvSourceNpcDialogueFlow(entry.actorId, entry.dialogRow, entry.speaker, entry.text);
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
            ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceSouthWharfShopFromWorld(scene, this.actorId);
            scene.session.story.trace().add("PORTED source game.l state23 sprite24 -> state1 game.k.F shop.ui four-option menu");
            return true;
        }
    }

    private static final class ChestInteractionFlow
    implements Blocking {
        private final int actorId;
        private final int quantity;
        private final int itemId;
        private Blocking wait;
        private boolean started;

        private ChestInteractionFlow(int n, int n2, int n3) {
            this.actorId = n;
            this.quantity = n2;
            this.itemId = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                String string;
                this.started = true;
                scene.consumeActorActivation();
                scene.stopPlayerForSourceEvent();
                scene.session.world.worldEventActor = this.actorId;
                if (this.actorId >= 0 && this.actorId < scene.actors.length && scene.actors[this.actorId] != null) {
                    scene.actors[this.actorId].applyMode(1);
                }
                if (!scene.session.world.openedChests.add(string = Scene1ThreeMapInteractionRuntime.chestKey(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, this.actorId))) {
                    Scene1ThreeMapInteractionRuntime.notice(scene, "B\u1ea3o r\u01b0\u01a1ng n\u00e0y \u0111\u00e3 tr\u1ed1ng");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    scene.session.story.trace().add("PORTED source game.j.w chest-empty key=" + string);
                } else {
                    this.wait = scene.op17Item(0, this.itemId, this.quantity);
                    scene.session.story.trace().add("PORTED source game.j.w chest-open key=" + string + " rawReward=[quantity=" + this.quantity + ",category=0,item=" + this.itemId + "]");
                }
                return false;
            }
            return this.wait == null || this.wait.tick(scene);
        }
    }
}

