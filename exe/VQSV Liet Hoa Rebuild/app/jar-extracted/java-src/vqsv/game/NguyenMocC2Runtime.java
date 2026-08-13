/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocC2StoryData;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceNpcDialogueFlow;
import vqsv.game.VqsvSourceNpcDispatchFlow;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocC2Runtime
implements Blocking,
SourceWorldPanelOpen {
    private static final VqsvSourceNpcDispatchFlow.Entry CHIEF_FALLBACK = VqsvSourceNpcDispatchFlow.ordinary(8, 132, "Tr\u01b0\u1edfng th\u00f4n", "Nh\u1edb r\u00f5 sau 3h bu\u1ed5i chi\u1ec1u h\u00e3y quay l\u1ea1i!");
    private Blocking event;
    private int activeScene = Integer.MIN_VALUE;
    private int activeRoom = Integer.MIN_VALUE;
    private boolean gymArrivalLatched;
    private boolean libraryMemoryLatched;
    private boolean libraryBarrierLatched;
    private boolean manorArrivalLatched;
    private boolean manorBarrierLatched;

    NguyenMocC2Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n == 9 && n2 == 1) {
            return true;
        }
        if (n == 11 && (n2 == 0 || n2 == 1 || n2 == 13)) {
            return true;
        }
        return n == 1 && n2 == 3 && NguyenMocC2Runtime.complete(scene, 11, 1, 1) && !NguyenMocC2Runtime.complete(scene, 1, 3, 3);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (n != this.activeScene || n2 != this.activeRoom) {
            this.activeScene = n;
            this.activeRoom = n2;
            this.gymArrivalLatched = false;
            this.libraryMemoryLatched = false;
            this.libraryBarrierLatched = false;
            this.manorArrivalLatched = false;
            this.manorBarrierLatched = false;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-c2");
            scene.session.story.trace().add("PORTED source NMC-C2 room active scene=" + n + " room=" + n2);
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        if (n == 9 && n2 == 1) {
            return this.tickGym(scene);
        }
        if (n == 11 && n2 == 1) {
            return this.tickLibrary(scene);
        }
        if (n == 11 && n2 == 0) {
            return this.tickPrison(scene);
        }
        if (n == 11 && n2 == 13) {
            return this.tickManor(scene);
        }
        if (n == 1 && n2 == 3) {
            this.event = new SophieCutaway();
            return false;
        }
        return false;
    }

    private boolean tickGym(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(80, 288, 80, 16);
        if (!bl) {
            this.gymArrivalLatched = false;
        }
        if (!NguyenMocC2Runtime.complete(scene, 9, 1, 0) && NguyenMocC2Runtime.complete(scene, 3, 3, 0) && bl && !this.gymArrivalLatched) {
            this.gymArrivalLatched = true;
            this.event = new GymArrival();
            return false;
        }
        if (scene.actorActivationRequested(24)) {
            scene.consumeActorActivation();
            NguyenMocC2Runtime.prepareNpc(scene, 24);
            this.event = NguyenMocC2Runtime.complete(scene, 9, 1, 0) && !NguyenMocC2Runtime.complete(scene, 9, 1, 1) ? new KelaReconnaissance() : new VqsvSourceNpcDialogueFlow(24, 114, "Kela", "Ca ca, huynh th\u1ef1c r\u1ea5t gi\u1ecfi!");
            return false;
        }
        if (scene.trySourceTransition(21, 2, 3, 3, 11)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        scene.trySourceTransition(21, 2, 3, 3, 11);
        return false;
    }

    private boolean tickLibrary(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (NguyenMocC2Runtime.complete(scene, 1, 3, 3) && !NguyenMocC2Runtime.complete(scene, 11, 1, 2)) {
            this.event = new LibraryReturn();
            return false;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(80, 304, 80, 16);
        if (!bl2) {
            this.libraryMemoryLatched = false;
        }
        if (NguyenMocC2Runtime.complete(scene, 11, 13, 0) && !NguyenMocC2Runtime.complete(scene, 11, 1, 1) && bl2 && !this.libraryMemoryLatched) {
            this.libraryMemoryLatched = true;
            this.event = new LibraryMemory();
            return false;
        }
        boolean bl3 = scene.playerIntersectsSourceRect(96, 60, 32, 32);
        if (!bl3) {
            this.libraryBarrierLatched = false;
        }
        if (NguyenMocC2Runtime.complete(scene, 11, 13, 0) && !NguyenMocC2Runtime.complete(scene, 11, 1, 0) && bl3 && !this.libraryBarrierLatched) {
            this.libraryBarrierLatched = true;
            this.event = new Pushback(NguyenMocC2StoryData.LIBRARY_BLOCK, 0, 4);
            return false;
        }
        if (scene.trySourceTransition(0, 2, 3, 3, 15)) {
            return false;
        }
        boolean bl4 = bl = !NguyenMocC2Runtime.complete(scene, 11, 13, 0) || NguyenMocC2Runtime.complete(scene, 11, 1, 0);
        if (bl && scene.trySourceTransition(1, 0, 11, 0, 1)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (scene.trySourceTransition(0, 2, 3, 3, 15)) {
            return false;
        }
        if (bl) {
            scene.trySourceTransition(1, 0, 11, 0, 1);
        }
        return false;
    }

    private boolean tickPrison(VqsvGameRuntime.Scene scene) {
        if (scene.trySourceTransition(0, 2, 11, 13, 7)) {
            return false;
        }
        if (scene.trySourceTransition(1, 0, 11, 1, 1)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        if (scene.trySourceTransition(0, 2, 11, 13, 7)) {
            return false;
        }
        scene.trySourceTransition(1, 0, 11, 1, 1);
        return false;
    }

    private boolean tickManor(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.playerIntersectsSourceRect(96, 80, 48, 32);
        if (!bl) {
            this.manorArrivalLatched = false;
        }
        if (NguyenMocC2Runtime.complete(scene, 9, 1, 1) && !NguyenMocC2Runtime.complete(scene, 11, 13, 0) && bl && !this.manorArrivalLatched) {
            this.manorArrivalLatched = true;
            this.event = new ChiefBriefing();
            return false;
        }
        boolean bl2 = scene.playerIntersectsSourceRect(65, 288, 48, 16);
        if (!bl2) {
            this.manorBarrierLatched = false;
        }
        if (bl2 && !this.manorBarrierLatched) {
            this.manorBarrierLatched = true;
            this.event = new Pushback(NguyenMocC2StoryData.MANOR_BLOCK, 2, 8);
            return false;
        }
        Blocking blocking = VqsvSourceNpcDispatchFlow.firstRequested(scene, CHIEF_FALLBACK);
        if (blocking != null) {
            this.event = blocking;
            return false;
        }
        if (scene.trySourceTransition(7, 0, 11, 0, 0)) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        scene.trySourceTransition(7, 0, 11, 0, 0);
        return false;
    }

    static void reconcilePersistentActors(VqsvGameRuntime.Scene scene) {
        block4: {
            int n;
            int n2;
            block5: {
                block3: {
                    n2 = scene.session.world.currentSceneId;
                    n = scene.session.world.currentRoomIndex;
                    if (n2 != 9 || n != 1) break block3;
                    for (int n3 : new int[]{16, 17, 19, 20, 23}) {
                        if (scene.actors[n3] == null) continue;
                        scene.actors[n3].visible = false;
                    }
                    break block4;
                }
                if (n2 != 11 || n != 0) break block5;
                for (int n4 : new int[]{2, 7, 8, 9, 10, 11, 12, 13, 14}) {
                    if (scene.actors[n4] == null) continue;
                    scene.actors[n4].visible = false;
                }
                break block4;
            }
            if (n2 != 11 || n != 13) break block4;
            for (int n5 : new int[]{9, 10, 11, 12, 13}) {
                if (scene.actors[n5] == null) continue;
                scene.actors[n5].visible = false;
            }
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

    private static void prepareNpc(VqsvGameRuntime.Scene scene, int n) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        Actor actor = scene.actors[n];
        if (actor == null) {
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

    private static void setPlayerPosition(VqsvGameRuntime.Scene scene, int n, int n2) {
        scene.session.world.playerX = n;
        scene.session.world.playerY = n2;
        scene.player.x = n;
        scene.player.y = n2;
        scene.player.applyMode(0);
        scene.player.visible = true;
        scene.session.story.trace().add("PORTED source op8 player position=[" + n + "," + n2 + "]");
    }

    private static void forceRoomAtPosition(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, boolean bl) {
        scene.markWorldTransition(n, n2, -1);
        scene.loadWorldRoom(n, n2, n3, n4);
        scene.setPlayerPositionApprox(n3, n4);
        scene.player.visible = bl;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.sourceRefreshBqTaskMarkers();
        scene.session.story.trace().add("PORTED source NMC-C2 actor-disabled opcode6 -> [" + n + "," + n2 + "] position=[" + n3 + "," + n4 + "]");
    }

    private static NguyenMocC2StoryData.Line[] slice(NguyenMocC2StoryData.Line[] lineArray, int n, int n2) {
        NguyenMocC2StoryData.Line[] lineArray2 = new NguyenMocC2StoryData.Line[n2 - n];
        System.arraycopy(lineArray, n, lineArray2, 0, lineArray2.length);
        return lineArray2;
    }

    private static final class SophieCutaway
    implements Blocking {
        private int phase;
        private Blocking wait;

        private SophieCutaway() {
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
                    scene.player.visible = false;
                    int[] nArray = new int[]{58, 59};
                    int[] nArray2 = new int[]{0, 2};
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
                    this.wait = scene.op9SourceEffect("NMC-C2 Sophie group3 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    this.wait = new Lines(NguyenMocC2StoryData.SOPHIE);
                    return false;
                }
                case 3: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("NMC-C2 Sophie group3 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    scene.session.story.trace().add("PORTED source scene1 room3 group3 op33 mode3 renderer refresh");
                    NguyenMocC2Runtime.forceRoomAtPosition(scene, 11, 1, 193, 336, true);
                    ++this.phase;
                    return false;
                }
            }
            NguyenMocC2Runtime.finish(scene, 1, 3, 3, "Sophie cutaway after opcode6 return");
            NguyenMocRoutePresentationPolicy.finishC2SophieCutaway(scene);
            return true;
        }
    }

    private static final class GymArrival
    implements Blocking {
        private int phase;
        private Blocking wait;

        private GymArrival() {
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
                this.wait = new Delay(15);
                return false;
            }
            if (this.phase == 1) {
                this.wait = new Lines(NguyenMocC2StoryData.GYM_ARRIVAL);
                return false;
            }
            if (this.phase == 2) {
                scene.text = TextBox.taskTip("H\u01b0\u1edbng v\u1ec1 ph\u00eda ti\u1ec3u c\u00f4 n\u01b0\u01a1ng h\u1ecfi th\u0103m tin t\u1ee9c.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            NguyenMocC2Runtime.finish(scene, 9, 1, 0, "gym reconnaissance arrival");
            return true;
        }
    }

    private static final class KelaReconnaissance
    implements Blocking {
        private int phase;
        private Blocking wait;

        private KelaReconnaissance() {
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
                this.wait = new Lines(NguyenMocC2StoryData.KELA);
                return false;
            }
            if (this.phase == 1) {
                scene.text = TextBox.taskTip("\u0110\u1ebfn \u0110\u1ed3 Th\u01b0 Qu\u00e1n.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            if (this.phase == 2) {
                NguyenMocC2Runtime.finish(scene, 3, 3, 10, "gym group1 op23 referenced completion");
                scene.sourceSetMainTaskProgress(13, "scene9 room1 group1 op45");
                scene.text = TextBox.taskTip("Theo m\u1eadt th\u1ea5t trong \u0110\u1ed3 Th\u01b0 Qu\u00e1n l\u1ebbn v\u00e0o dinh th\u1ef1 tr\u01b0\u1edfng th\u00f4n.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            NguyenMocC2Runtime.finish(scene, 9, 1, 1, "Kela task13");
            return true;
        }
    }

    private static final class LibraryReturn
    implements Blocking {
        private int phase;
        private Blocking wait;

        private LibraryReturn() {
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
                this.wait = scene.op9SourceEffect("NMC-C2 library group2 fade-in", 1, 0, 0, 0, 0, 0);
                if (this.wait == null) {
                    ++this.phase;
                }
                return false;
            }
            if (this.phase == 1) {
                this.wait = new Lines(NguyenMocC2StoryData.LIBRARY_RETURN);
                return false;
            }
            if (this.phase == 2) {
                scene.op5ActorEffect(0, 0, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 3) {
                scene.text = TextBox.taskTip("Mau \u0111\u1ebfn Th\u01b0\u01a1ng \u0110i\u1ebfm chu\u1ea9n b\u1ecb ch\u00fat \u0111\u1ed3!");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            NguyenMocC2Runtime.finish(scene, 11, 1, 2, "post-Sophie return");
            return true;
        }
    }

    private static final class LibraryMemory
    implements Blocking {
        private int phase;
        private Blocking wait;

        private LibraryMemory() {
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
                    this.wait = new Lines(NguyenMocC2StoryData.LIBRARY_MEMORY[0]);
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("NMC-C2 library group1 fade-out-a", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    NguyenMocC2Runtime.setPlayerPosition(scene, 48, 170);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = new PlayerAnimation(0, 2);
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("NMC-C2 library group1 fade-in-a", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    scene.text = TextBox.taskTip("Neil l\u1eadt nh\u1eefng trang s\u00e1ch.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 6: {
                    this.wait = new Lines(NguyenMocC2Runtime.slice(NguyenMocC2StoryData.LIBRARY_MEMORY, 1, 4));
                    return false;
                }
                case 7: {
                    scene.op5ActorEffect(0, 0, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 8: {
                    this.wait = new Lines(NguyenMocC2Runtime.slice(NguyenMocC2StoryData.LIBRARY_MEMORY, 4, 6));
                    return false;
                }
                case 9: {
                    this.wait = scene.op9SourceEffect("NMC-C2 library group1 fade-out-b", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 10: {
                    NguyenMocC2Runtime.setPlayerPosition(scene, 193, 336);
                    ++this.phase;
                    return false;
                }
                case 11: {
                    this.wait = new PlayerAnimation(0, 2);
                    return false;
                }
                case 12: {
                    this.wait = scene.op9SourceEffect("NMC-C2 library group1 fade-in-b", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 13: {
                    this.wait = new Lines(NguyenMocC2Runtime.slice(NguyenMocC2StoryData.LIBRARY_MEMORY, 6, 9));
                    return false;
                }
                case 14: {
                    scene.text = TextBox.taskTip("Neil nh\u1edb l\u1ea1i.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 15: {
                    this.wait = scene.op9SourceEffect("NMC-C2 library group1 cutaway", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 16: {
                    scene.session.story.trace().add("PORTED source scene11 room1 group1 op33 mode2 renderer refresh");
                    NguyenMocC2Runtime.finish(scene, 11, 1, 1, "before actor-disabled cutaway handoff");
                    ++this.phase;
                    return false;
                }
            }
            NguyenMocC2Runtime.forceRoomAtPosition(scene, 1, 3, 104, 198, false);
            NguyenMocRoutePresentationPolicy.enterC2SophieCutaway(scene);
            return true;
        }
    }

    private static final class Pushback
    implements Blocking {
        private final NguyenMocC2StoryData.Line line;
        private final int direction;
        private final int duration;
        private int phase;
        private Blocking wait;

        Pushback(NguyenMocC2StoryData.Line line, int n, int n2) {
            this.line = line;
            this.direction = n;
            this.duration = n2;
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
                this.wait = scene.op10PlayerTimedAction(this.direction, 4, this.duration);
                return false;
            }
            return true;
        }
    }

    private static final class ChiefBriefing
    implements Blocking {
        private int phase;
        private Blocking wait;

        private ChiefBriefing() {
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
                this.wait = new ActorAnimation(8, 0, 2);
                return false;
            }
            if (this.phase == 1) {
                scene.op5ActorEffect(1, 8, 7, 0, 0);
                ++this.phase;
                return false;
            }
            if (this.phase == 2) {
                this.wait = new Lines(NguyenMocC2StoryData.CHIEF);
                return false;
            }
            if (this.phase == 3) {
                scene.sourceSetMainTaskProgress(14, "scene11 room13 group0 op45");
                scene.text = TextBox.taskTip("\u0110\u1ebfn Nguy\u00ean M\u1ed9c Th\u01b0\u01a1ng \u0110i\u1ebfm chu\u1ea9n b\u1ecb.");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            NguyenMocC2Runtime.finish(scene, 11, 13, 0, "village chief task14");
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

        ActorAnimation(int n, int n2, int n3) {
            this.actorId = n;
            this.state = n2;
            this.direction = n3;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            Actor actor = scene.actors[this.actorId];
            if (!this.started) {
                this.started = true;
                actor.visible = true;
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

    private static final class PlayerAnimation
    implements Blocking {
        private final int state;
        private final int direction;
        private int waited;
        private boolean started;

        PlayerAnimation(int n, int n2) {
            this.state = n;
            this.direction = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.player.visible = true;
                scene.player.direction = this.direction;
                scene.player.applyMode(this.state);
                return false;
            }
            ++this.waited;
            if (!scene.player.consumeCycleComplete() && !scene.player.anim.isOnLastFrame() && this.waited <= 45) {
                return false;
            }
            scene.player.applyMode(0);
            return true;
        }
    }

    private static final class Delay
    implements Blocking {
        private final int ticks;
        private int elapsed;

        Delay(int n) {
            this.ticks = n;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            return ++this.elapsed >= this.ticks;
        }
    }

    private static final class Lines
    implements Blocking {
        private final NguyenMocC2StoryData.Line[] lines;
        private int index;
        private Blocking wait;

        Lines(NguyenMocC2StoryData.Line ... lineArray) {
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
            NguyenMocC2StoryData.Line line = this.lines[this.index];
            scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

