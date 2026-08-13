/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoom3StoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocRoom3Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 3;
    private static final int ROOM = 3;
    private static final int KATE = 51;
    private static final int ARNOLD = 52;
    private static final int YAFEI = 55;
    private Blocking event;
    private boolean started;
    private boolean arrivalLatched;
    private boolean barrier9Latched;
    private boolean barrier10Latched;

    NguyenMocRoom3Runtime() {
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (!this.started) {
            this.started = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoom3Runtime.reconcilePersistentActors(scene);
            NguyenMocRoom3Runtime.completeNoOpGroups(scene);
            scene.sourceRefreshBqTaskMarkers();
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-room3");
            scene.session.story.trace().add("PORTED source NMC-C1-I4 room3 occupied hub active map49 actors=71 groups=15 records=119 downstream-frontiers=locked");
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(33, 48, 64, 16);
        if (!bl2) {
            this.arrivalLatched = false;
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 0) && bl2 && !this.arrivalLatched) {
            this.arrivalLatched = true;
            this.event = new OccupiedArrival();
            return false;
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 5) && NguyenMocRoom3Runtime.complete(scene, 1, 2, 4)) {
            NguyenMocRoom3Runtime.finishGroup(scene, 5, "source op15 [1,2,4] bridge");
            return false;
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 11) && NguyenMocRoom3Runtime.complete(scene, 11, 0, 0)) {
            this.event = new PostRescueTask16();
            return false;
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 12) && NguyenMocRoom3Runtime.complete(scene, 9, 1, 2)) {
            this.event = new PostGymRideReward();
            return false;
        }
        boolean bl3 = bl = scene.playerIntersectsSourceRect(346, 350, 32, 16) || VqsvFreeWorldRuntime.playerInteractsActorSourceMask(scene, 44);
        if (!bl) {
            this.barrier9Latched = false;
        }
        if (bl && !this.barrier9Latched) {
            this.barrier9Latched = true;
            this.event = new BarrierEvent(9, "Binh l\u00ednh H\u1eafc Long", "H\u1eebm, m\u1ed9t t\u00ean th\u01b0\u1eddng d\u00e2n th\u00edch th\u00ec n\u00f3i th\u00edch th\u00ec v\u00e0o h\u1ea3? Mau c\u00fat x\u00e9o \u0111i!");
            return false;
        }
        boolean bl4 = scene.playerIntersectsSourceRect(511, 144, 48, 16);
        if (!bl4) {
            this.barrier10Latched = false;
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 10) && bl4 && !this.barrier10Latched) {
            this.barrier10Latched = true;
            this.event = new BarrierEvent(10, "Neil", "\u0110\u1ebfn \u0111\u1ea1o qu\u00e1n th\u0103m d\u00f2 t\u00ecnh h\u00ecnh quan tr\u1ecdng h\u01a1n.");
            return false;
        }
        if (scene.actorActivationRequested(51)) {
            Blocking blocking = NguyenMocRoom3Runtime.kateEvent(scene);
            if (blocking != null) {
                scene.consumeActorActivation();
                NguyenMocRoom3Runtime.prepareNpcEvent(scene, 51);
                this.event = blocking;
                return false;
            }
            this.event = NguyenMocRoom3Runtime.ambient(51, 29, "Kate", "\u0110\u1ed3 Th\u01b0 Qu\u00e1n l\u00e0 th\u01b0 vi\u1ec7n l\u1edbn nh\u1ea5t v\u00e0 x\u01b0a nh\u1ea5t c\u1ee7a \u0111\u1ea1i l\u1ee5c. L\u00e0 n\u01a1i ch\u01b0a \u0111\u1ee9ng v\u00e0 g\u00f3p nh\u1eb7t kh\u00f4ng bi\u1ebft bao c\u00e2u chuy\u1ec7n t\u1eeb thu\u1edf xa x\u01b0a.");
            return false;
        }
        if (scene.actorActivationRequested(52)) {
            Blocking blocking = NguyenMocRoom3Runtime.arnoldEvent(scene);
            if (blocking != null) {
                scene.consumeActorActivation();
                NguyenMocRoom3Runtime.prepareNpcEvent(scene, 52);
                this.event = blocking;
                return false;
            }
            this.event = NguyenMocRoom3Runtime.ambient(52, 32, "Arnold", "C\u00e2y c\u1ed1i v\u00e0 s\u1ee7ng v\u1eadt \u0111\u1ec1u l\u00e0 nh\u1eefng ng\u01b0\u1eddi b\u1ea1n quan tr\u1ecdng c\u1ee7a ch\u00fang ta. \u1ede Nguy\u00ean M\u1ed9c Th\u00e0nh nghi\u00eam c\u1ea5m ch\u1eb7t ph\u00e1 c\u00e2y v\u00e0 ng\u01b0\u1ee3c \u0111\u00e3i s\u1ee7ng v\u1eadt.");
            return false;
        }
        if (scene.actorActivationRequested(60)) {
            scene.consumeActorActivation();
            NguyenMocRoom3Runtime.prepareNpcEvent(scene, 60);
            ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceNguyenMocConvenienceFromWorld(scene, 60);
            return false;
        }
        Blocking blocking = NguyenMocRoom3Runtime.ordinaryNpc(scene);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (NguyenMocRoom3Runtime.tryTransitions(scene)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        NguyenMocRoom3Runtime.tryTransitions(scene);
        return false;
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId != 3 || scene.session.world.currentRoomIndex != 3) {
            return;
        }
        if (scene.actors[55] != null) {
            scene.actors[55].visible = false;
        }
    }

    private static void completeNoOpGroups(VqsvGameRuntime.Scene scene) {
        if (!NguyenMocRoom3Runtime.complete(scene, 13)) {
            NguyenMocRoom3Runtime.finishGroup(scene, 13, "sole opcode14");
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 14)) {
            NguyenMocRoom3Runtime.finishGroup(scene, 14, "sole opcode14");
        }
    }

    private static Blocking kateEvent(VqsvGameRuntime.Scene scene) {
        if (!NguyenMocRoom3Runtime.complete(scene, 1) && scene.sourceBranchTaskStatus(2) == 1 && NguyenMocRoom3Runtime.complete(scene, 2, 1, 7) && scene.sourcePetRecordObtained(1, 24)) {
            return new KateTask2Completion();
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 2) && scene.sourceBranchTaskStatus(3) < 0 && NguyenMocRoom3Runtime.complete(scene, 1)) {
            return new SimpleOffer(3, 2, new NguyenMocRoom3StoryData.Line[]{NguyenMocRoom3StoryData.GROUP2_OFFER}, new NguyenMocRoom3StoryData.Line[0], NguyenMocRoom3StoryData.GROUP2_REJECT, 6, "C\u00f4ng c\u1ee5", new String[]{"Senta \u0111ang t\u1ea1i Ni\u00eam Th\u1ed5 Th\u00e0nh nghi\u00ean c\u1ee9u tinh qu\u1eb7ng m\u1ecf.", "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt, vui l\u00f2ng nh\u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5."}, false);
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 3) && scene.sourceBranchTaskStatus(8) == 1 && NguyenMocRoom3Runtime.complete(scene, 5, 3, 2) && scene.sourcePetRecordObtained(5, 83)) {
            return new SimpleCompletion(8, 3, NguyenMocRoom3StoryData.GROUP3, 12, 2);
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 4) && scene.sourceBranchTaskStatus(9) < 0 && NguyenMocRoom3Runtime.complete(scene, 3)) {
            return new SimpleOffer(9, 4, new NguyenMocRoom3StoryData.Line[]{NguyenMocRoom3StoryData.GROUP4_OFFER}, new NguyenMocRoom3StoryData.Line[0], NguyenMocRoom3StoryData.GROUP4_REJECT, -1, "", new String[]{"Senta hi\u1ec7n \u0111ang \u1edf Ni\u00eam Th\u1ed5 Th\u00e0nh nghi\u00ean c\u1ee9u tinh qu\u1eb7ng m\u1ecf.", "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt, vui l\u00f2ng nh\u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5."}, false);
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 6) && scene.sourceBranchTaskStatus(15) < 0 && NguyenMocRoom3Runtime.complete(scene, 3, 6, 1)) {
            return new KateTask15Offer();
        }
        return null;
    }

    private static Blocking arnoldEvent(VqsvGameRuntime.Scene scene) {
        if (!NguyenMocRoom3Runtime.complete(scene, 7) && scene.sourceBranchTaskStatus(18) < 0 && NguyenMocRoom3Runtime.complete(scene, 9, 1, 2)) {
            return new ArnoldTask18Offer();
        }
        if (!NguyenMocRoom3Runtime.complete(scene, 8) && scene.sourceBranchTaskStatus(13) == 1 && NguyenMocRoom3Runtime.complete(scene, 11, 10, 0) && scene.session.world.sourceWorldFlags.contains(0)) {
            return new ArnoldTask13Completion();
        }
        return null;
    }

    private static Blocking ordinaryNpc(VqsvGameRuntime.Scene scene) {
        int[] nArray = new int[]{41, 42, 43, 44, 45, 46, 47, 48, 49, 50};
        int[] nArray2 = new int[]{21, 95, 21, 0, 97, 96, 165, 166, 28, 30};
        String[] stringArray = new String[]{"Binh l\u00ednh H\u1eafc Long", "Binh l\u00ednh H\u1eafc Long", "Binh l\u00ednh H\u1eafc Long", "Binh l\u00ednh H\u1eafc Long", "Binh l\u00ednh H\u1eafc Long", "Binh l\u00ednh H\u1eafc Long", "Binh l\u00ednh H\u1eafc Long", "Sullbac", "Dalits", "Maxim"};
        String[] stringArray2 = new String[]{"\u0110\u1eebng l\u00e0m phi\u1ec1n ta n\u1eefa.", "Khi n\u00e0o th\u00ec thay ca nh\u1ec9? Th\u1eadt l\u00e0 phi\u1ec1n to\u00e1i qu\u00e1!", "\u0110\u1eebng l\u00e0m phi\u1ec1n ta n\u1eefa.", "...", "Red \u0111\u1ea1i nh\u00e2n qu\u00e1 \u0111\u1ec9nh, ch\u1ec9 trong n\u1eeda ng\u00e0y c\u00f3 th\u1ec3 n\u1eafm g\u1ecdn Nguy\u00ean M\u1ed9c Th\u00e0nh trong tay!", "Kh\u00f4ng th\u1ea5y ta \u0111ang r\u1ea5t v\u1ed9i \u00e0?! B\u1ecf \u0111i!", "Nhanh \u0111i mua r\u01b0\u1ee3u u\u1ed1ng!", "V\u1eabn ch\u01b0a \u0111\u01b0a ti\u1ec1n cho ta \u0111\u1ea5y...", "V\u00f9ng \u0111\u1ed3ng b\u1eb1ng Nguy\u00ean M\u1ed9c Th\u00e0nh c\u00f3 r\u1ea5t nhi\u1ec1u L\u1ee5c H\u00e0nh \u0110i\u1ec3u, c\u00f3 l\u1ebd v\u1eady n\u00ean \u0111a ph\u1ea7n m\u1ecdi ng\u01b0\u1eddi \u0111\u1ec1u s\u1eed d\u1ee5ng n\u00f3 l\u00e0m v\u1eadt c\u01b0\u1ee1i.", "H\u1eafc Long Qu\u00e2n chi\u1ebfm gi\u1eef th\u00e0nh l\u00e0 nh\u1eefng k\u1ebb t\u00f3c h\u1ed3ng, d\u00e0i, kh\u00f4ng r\u00f5 l\u00e0 nam hay n\u1eef. L\u00e0 nam th\u00ec h\u1eb3n v\u00f4 c\u00f9ng thanh t\u00fa. L\u00e0 n\u1eef th\u00ec l\u1ea1i v\u00f4 c\u00f9ng s\u1eafc b\u00e9n."};
        for (int i = 0; i < nArray.length; ++i) {
            if (!scene.actorActivationRequested(nArray[i])) continue;
            return NguyenMocRoom3Runtime.ambient(nArray[i], nArray2[i], stringArray[i], stringArray2[i]);
        }
        return null;
    }

    private static Blocking ambient(int n, int n2, String string, String string2) {
        return new VqsvSourceNpcDialogueFlow(n, n2, string, string2);
    }

    private static void prepareNpcEvent(VqsvGameRuntime.Scene scene, int n) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        Actor actor = scene.actors[n];
        if (actor == null || actor.spriteIndex > 85) {
            return;
        }
        switch (scene.player.direction) {
            case 0: {
                actor.direction = 2;
                break;
            }
            case 2: {
                actor.direction = 0;
                break;
            }
            case 1: {
                actor.direction = 3;
                break;
            }
            case 3: {
                actor.direction = 1;
                break;
            }
        }
        actor.applyMode(0);
    }

    private static boolean tryTransitions(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(0, 0, 3, 2, 1)) {
            return true;
        }
        if (NguyenMocRoom3Runtime.complete(scene, 9, 1, 2) && scene.trySourceTransition(1, 1, 3, 4, 16)) {
            return true;
        }
        if (scene.trySourceTransition(4, 3, 3, 6, 7)) {
            return true;
        }
        if (scene.trySourceTransition(11, 0, 9, 1, 21)) {
            return true;
        }
        if (scene.trySourceTransition(14, 0, 11, 12, 0)) {
            return true;
        }
        if (scene.trySourceTransition(15, 0, 11, 1, 0)) {
            return true;
        }
        return NguyenMocRoom3Runtime.complete(scene, 11, 0, 0) && scene.trySourceTransition(40, 0, 11, 13, 0);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n) {
        return NguyenMocRoom3Runtime.complete(scene, 3, 3, n);
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finishGroup(VqsvGameRuntime.Scene scene, int n, String string) {
        scene.session.story.eventState.op14CompleteEvent(3, 3, n);
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source scene3 room3 group" + n + " op14 " + string);
    }

    private static void dialog(VqsvGameRuntime.Scene scene, NguyenMocRoom3StoryData.Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static final class OccupiedArrival
    implements Blocking {
        private int phase;
        private Blocking wait;

        private OccupiedArrival() {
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
                    NguyenMocRoutePresentationPolicy.enterRoom3Event(scene, 0, "occupied-arrival");
                    int[] nArray = new int[]{41, 42, 43, 44, 45, 46, 47, 48};
                    int[] nArray2 = new int[]{0, 0, 0, 0, 0, 0, 1, 3};
                    for (int i = 0; i < nArray.length; ++i) {
                        Actor actor = scene.actors[nArray[i]];
                        actor.visible = true;
                        actor.direction = nArray2[i];
                        actor.applyMode(1);
                    }
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = new CameraPan(45, 8);
                    return false;
                }
                case 2: {
                    this.wait = new CameraPan(44, 8);
                    return false;
                }
                case 3: {
                    this.wait = new CameraPan(-1, 8);
                    return false;
                }
                case 4: {
                    this.wait = new Lines(NguyenMocRoom3StoryData.GROUP0, 0, 1);
                    return false;
                }
                case 5: {
                    this.wait = new CameraPan(48, 8);
                    return false;
                }
                case 6: {
                    this.wait = new Lines(NguyenMocRoom3StoryData.GROUP0, 1, 4);
                    return false;
                }
                case 7: {
                    this.wait = new CameraPan(-1, 8);
                    return false;
                }
                case 8: {
                    this.wait = new Lines(NguyenMocRoom3StoryData.GROUP0, 4, 5);
                    return false;
                }
                case 9: {
                    scene.sourceSetMainTaskProgress(12, "scene3 room3 group0 op45");
                    scene.text = TextBox.taskTip("\u0110\u1ebfn Nguy\u00ean M\u1ed9c \u0110\u1ea1o Qu\u00e1n h\u1ecfi t\u00ecnh h\u00ecnh.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
            }
            NguyenMocRoom3Runtime.finishGroup(scene, 0, "occupied arrival task12");
            scene.followActor(-1);
            NguyenMocRoutePresentationPolicy.finishRoom3Event(scene, 0, "op14");
            return true;
        }
    }

    private static final class PostRescueTask16
    implements Blocking {
        private int phase;
        private Blocking wait;

        private PostRescueTask16() {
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
                scene.text = TextBox.full(10, 60, "#FFFFFF Nh\u1eefng ng\u01b0\u1eddi b\u1ecb tr\u1ee5c xu\u1ea5t tr\u1edf l\u1ea1i Nguy\u00ean M\u1ed9c \u0110\u1ea1o Qu\u00e1n nh\u01b0ng c\u01a1 b\u1ea3n kh\u00f4ng \u0111\u01b0\u1ee3c t\u1ef1 do ho\u00e0n to\u00e0n.", true);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                scene.sourceSetMainTaskProgress(16, "scene3 room3 group11 op45");
                scene.text = TextBox.taskTip("T\u1eeb bi\u1ec7t t\u1ea1i \u0111\u1ea1o qu\u00e1n.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            NguyenMocRoom3Runtime.finishGroup(scene, 11, "post-rescue task16");
            return true;
        }
    }

    private static final class PostGymRideReward
    implements Blocking {
        private int phase;
        private Blocking wait;

        private PostGymRideReward() {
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
                Actor actor = scene.actors[55];
                actor.visible = true;
                actor.direction = 2;
                actor.applyMode(1);
                ++this.phase;
                return false;
            }
            if (this.phase == 1) {
                scene.op5ActorEffect(0, 0, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP12);
                return false;
            }
            if (this.phase == 3) {
                this.wait = new ActorMove(55, 1, 4, 24);
                return false;
            }
            if (this.phase == 4) {
                scene.actors[55].visible = false;
                ++this.phase;
                return false;
            }
            if (this.phase == 5) {
                this.wait = scene.op19SpecialReward(1, 1);
                return false;
            }
            if (this.phase == 6) {
                this.wait = new Tips("\u0110\u1ea1t \u0111\u01b0\u1ee3c L\u1ee5c d\u00e2y c\u01b0\u01a1ng H\u00e0nh \u0110i\u1ec3u.", "\u1ea4n n\u00fat 9 \u0111\u1ec3 l\u1ef1a ch\u1ecdn s\u1ee7ng v\u1eadt c\u01b0\u1ee1i.", "\u0110i v\u1ec1 ph\u00eda t\u00e2y r\u1eebng r\u1eadm b\u1eaft s\u1ee7ng v\u1eadt, sau \u0111\u00f3 t\u00ecm g\u1eb7p Yafei.");
                return false;
            }
            NguyenMocRoom3Runtime.finishGroup(scene, 12, "post-gym ride reward special1 x1");
            return true;
        }
    }

    private static final class BarrierEvent
    implements Blocking {
        private final int group;
        private final NguyenMocRoom3StoryData.Line line;
        private Blocking wait;
        private int phase;

        BarrierEvent(int n, String string, String string2) {
            this.group = n;
            this.line = NguyenMocRoom3StoryData.line(string, string2, -1, 0);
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
                NguyenMocRoom3Runtime.dialog(scene, this.line);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op10PlayerTimedAction(0, 4, 4);
                return false;
            }
            scene.session.story.trace().add("PORTED source scene3 room3 group" + this.group + " op42 retryable barrier");
            return true;
        }
    }

    private static final class KateTask2Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private KateTask2Completion() {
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
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP1, 0, 1);
                return false;
            }
            if (this.phase == 1) {
                scene.op5ActorEffect(1, 51, 14, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP1, 1, 2);
                return false;
            }
            if (this.phase == 3) {
                this.wait = scene.op17Item(0, 5, 2);
                return false;
            }
            scene.sourceCompleteBranchTask(2);
            NguyenMocRoom3Runtime.finishGroup(scene, 1, "task2 completion item5 x2");
            return true;
        }
    }

    private static final class SimpleOffer
    implements Blocking {
        private final int task;
        private final int group;
        private final int flag;
        private final String flagName;
        private final NguyenMocRoom3StoryData.Line[] before;
        private final NguyenMocRoom3StoryData.Line[] accepted;
        private final NguyenMocRoom3StoryData.Line rejected;
        private final String[] tips;
        private final boolean media;
        private int phase;
        private Blocking wait;

        SimpleOffer(int n, int n2, NguyenMocRoom3StoryData.Line[] lineArray, NguyenMocRoom3StoryData.Line[] lineArray2, NguyenMocRoom3StoryData.Line line, int n3, String string, String[] stringArray, boolean bl) {
            this.task = n;
            this.group = n2;
            this.before = lineArray;
            this.accepted = lineArray2;
            this.rejected = line;
            this.flag = n3;
            this.flagName = string;
            this.tips = stringArray;
            this.media = bl;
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
                if (this.media) {
                    NguyenMocRoutePresentationPolicy.enterRoom3Event(scene2, this.group, "branch-offer");
                }
                this.wait = new Lines(this.before);
                return false;
            }
            if (this.phase == 1) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, this.task, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            boolean bl2 = bl = scene2.sourceBranchTaskStatus(this.task) == 1;
            if (this.phase == 2) {
                this.wait = bl ? new Lines(this.accepted) : new Lines(new NguyenMocRoom3StoryData.Line[]{this.rejected});
                return false;
            }
            if (!bl) {
                if (this.media) {
                    NguyenMocRoutePresentationPolicy.finishRoom3Event(scene2, this.group, "op42 reject");
                }
                return true;
            }
            if (this.phase == 3 && this.flag >= 0 && !scene2.session.world.sourceWorldFlags.contains(this.flag)) {
                scene2.session.world.sourceWorldFlags.add(this.flag);
                scene2.text = TextBox.openBox("\u0110\u1ea1t \u0111\u01b0\u1ee3c: " + this.flagName);
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 3 && this.flag < 0 || this.phase == 4 && this.flag >= 0) {
                this.wait = new Tips(this.tips);
                return false;
            }
            NguyenMocRoom3Runtime.finishGroup(scene2, this.group, "accepted branch task" + this.task);
            if (this.media) {
                NguyenMocRoutePresentationPolicy.finishRoom3Event(scene2, this.group, "op14 accept");
            }
            return true;
        }
    }

    private static final class SimpleCompletion
    implements Blocking {
        private final int task;
        private final int group;
        private final int item;
        private final int qty;
        private final NguyenMocRoom3StoryData.Line[] lines;
        private int phase;
        private Blocking wait;

        SimpleCompletion(int n, int n2, NguyenMocRoom3StoryData.Line[] lineArray, int n3, int n4) {
            this.task = n;
            this.group = n2;
            this.lines = lineArray;
            this.item = n3;
            this.qty = n4;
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
                this.wait = new Lines(this.lines);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene.op17Item(0, this.item, this.qty);
                return false;
            }
            scene.sourceCompleteBranchTask(this.task);
            NguyenMocRoom3Runtime.finishGroup(scene, this.group, "task" + this.task + " completion");
            return true;
        }
    }

    private static final class KateTask15Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private KateTask15Offer() {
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
                NguyenMocRoutePresentationPolicy.enterRoom3Event(scene2, 6, "Kate-task15");
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP6_BEFORE_CHOICE, 0, 5);
                return false;
            }
            if (this.phase == 1) {
                this.wait = scene2.op17Item(0, 2, 2);
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP6_BEFORE_CHOICE, 5, 10);
                return false;
            }
            if (this.phase == 3) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 15, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            boolean bl2 = bl = scene2.sourceBranchTaskStatus(15) == 1;
            if (this.phase == 4) {
                this.wait = bl ? new Lines(NguyenMocRoom3StoryData.GROUP6_ACCEPT) : new Lines(new NguyenMocRoom3StoryData.Line[]{NguyenMocRoom3StoryData.GROUP6_REJECT});
                return false;
            }
            if (!bl) {
                NguyenMocRoutePresentationPolicy.finishRoom3Event(scene2, 6, "op42 reject");
                return true;
            }
            if (this.phase == 5) {
                this.wait = new Tips("T\u00ecm ki\u1ebfm B\u1ea1ch Ch\u00e2m Y\u1ec3n B\u1ea3o B\u1ea3o.", "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt, vui l\u00f2ng nh\u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                return false;
            }
            NguyenMocRoom3Runtime.finishGroup(scene2, 6, "accepted task15 item2 x2 before choice");
            NguyenMocRoutePresentationPolicy.finishRoom3Event(scene2, 6, "op14 accept");
            return true;
        }
    }

    private static final class ArnoldTask18Offer
    implements Blocking {
        private int phase;
        private Blocking wait;

        private ArnoldTask18Offer() {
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
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP7_BEFORE_CHOICE, 0, 3);
                return false;
            }
            if (this.phase == 1) {
                scene2.op5ActorEffect(0, 0, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP7_BEFORE_CHOICE, 3, 4);
                return false;
            }
            if (this.phase == 3) {
                ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, 18, false);
                this.wait = scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible;
                return false;
            }
            boolean bl2 = bl = scene2.sourceBranchTaskStatus(18) == 1;
            if (this.phase == 4) {
                this.wait = bl ? new Lines(new NguyenMocRoom3StoryData.Line[]{NguyenMocRoom3StoryData.GROUP7_ACCEPT}) : new Lines(new NguyenMocRoom3StoryData.Line[]{NguyenMocRoom3StoryData.GROUP7_REJECT});
                return false;
            }
            if (!bl) {
                return true;
            }
            if (this.phase == 5 && !scene2.session.world.sourceWorldFlags.contains(11)) {
                scene2.session.world.sourceWorldFlags.add(11);
                scene2.text = TextBox.openBox("\u0110\u1ea1t \u0111\u01b0\u1ee3c: Th\u01b0 m\u1eadt");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 6) {
                this.wait = new Tips("\u0110\u1ebfn Ni\u00eam Th\u1ed5 Th\u00e0nh.", "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt, vui l\u00f2ng nh\u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                return false;
            }
            NguyenMocRoom3Runtime.finishGroup(scene2, 7, "accepted task18 worldFlag11");
            return true;
        }
    }

    private static final class ArnoldTask13Completion
    implements Blocking {
        private int phase;
        private Blocking wait;

        private ArnoldTask13Completion() {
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
                this.wait = new Lines(NguyenMocRoom3StoryData.GROUP8);
                return false;
            }
            if (this.phase == 1) {
                scene.session.world.sourceWorldFlags.remove(0);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = scene.op17Item(0, 4, 3);
                return false;
            }
            scene.sourceCompleteBranchTask(13);
            NguyenMocRoom3Runtime.finishGroup(scene, 8, "task13 completion consume flag0 reward item4 x3");
            return true;
        }
    }

    private static final class ActorMove
    implements Blocking {
        private final int actor;
        private final int dir;
        private final int speed;
        private final int duration;
        private int ticks;
        private boolean started;

        ActorMove(int n, int n2, int n3, int n4) {
            this.actor = n;
            this.dir = n2;
            this.speed = n3;
            this.duration = n4;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor = scene.actors[this.actor];
            if (!this.started) {
                this.started = true;
                actor.direction = this.dir;
                actor.applyMode(3);
                return false;
            }
            if (this.ticks++ < this.duration) {
                actor.step(this.speed);
                return false;
            }
            actor.applyMode(0);
            return true;
        }
    }

    private static final class CameraPan
    implements Blocking {
        private final int actorId;
        private final int speed;
        private boolean started;

        CameraPan(int n, int n2) {
            this.actorId = n;
            this.speed = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.stopCameraFollow();
                return false;
            }
            Actor actor = this.actorId < 0 ? scene.player : scene.actors[this.actorId];
            scene.moveCameraToward(actor.x, actor.y, this.speed);
            if (!scene.cameraCenteredOn(actor.x, actor.y)) {
                return false;
            }
            scene.followActor(this.actorId);
            return true;
        }
    }

    private static final class Tips
    implements Blocking {
        private final String[] tips;
        private int index;
        private Blocking wait;

        Tips(String ... stringArray) {
            this.tips = stringArray;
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
            if (this.index >= this.tips.length) {
                return true;
            }
            scene.text = TextBox.taskTip(this.tips[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }

    private static final class Lines
    implements Blocking {
        private final NguyenMocRoom3StoryData.Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        Lines(NguyenMocRoom3StoryData.Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        Lines(NguyenMocRoom3StoryData.Line[] lineArray, int n, int n2) {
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
                ++this.index;
                return false;
            }
            if (this.index >= this.end) {
                return true;
            }
            NguyenMocRoom3Runtime.dialog(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

