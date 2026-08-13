/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;

final class Scene2Room1Group6ElizaScript {
    private Scene2Room1Group6ElizaScript() {
    }

    static Blocking startCompletion(VqsvGameRuntime.Scene scene) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = 73;
        scene.session.story.trace().add("PORTED scene2 room1 group6 opcode44 start short=[1,1,2,1,73,1,0,9,0,4,68,0]");
        return new CompletionFlow();
    }

    static Blocking startTask2Interaction(VqsvGameRuntime.Scene scene) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = 73;
        scene.session.story.trace().add("PORTED scene2 room1 group7 opcode43 start short=[2,1,2,1,73,2,1,6,1,0,0]");
        return new Task2Flow();
    }

    private static final class CompletionFlow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private CompletionFlow() {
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
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "Xin h\u1ecfi t\u00ecm ta c\u00f3 chuy\u1ec7n g\u00ec?");
                    return false;
                }
                case 1: {
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "A, Dodo cho ng\u01b0\u01a1i mang \u0111\u1ed3 t\u1edbi cho ta sao?");
                    return false;
                }
                case 2: {
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "\u0110\u00e1ng y\u00eau qu\u00e1! C\u00e1m \u01a1n c\u00e1c ng\u01b0\u01a1i!");
                    return false;
                }
                case 3: {
                    this.wait = scene.op17Item(0, 1, 3);
                    scene.session.story.trace().add("PORTED scene2 room1 group6 op17 reward [0,1,3]");
                    return false;
                }
                case 4: {
                    scene.sourceCompleteBranchTask(1);
                    scene.session.story.eventState.op14CompleteEvent(2, 1, 6);
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED scene2 room1 group6 op14 complete and source game.e.m(1) status=3");
                    this.phase = 99;
                    return true;
                }
            }
            return true;
        }

        private static Blocking startDialog(VqsvGameRuntime.Scene scene, String string, String string2) {
            scene.session.story.trace().add("PORTED op4 dialog.ui speaker=\"" + string + "\" side=-1 portrait=0");
            scene.text = TextBox.dialog(scene.font, string, string2, -1, 0);
            return VqsvSceneScriptSupport.waitForText();
        }
    }

    private static final class Task2Flow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private Task2Flow() {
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
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "Ch\u1edd m\u1ed9t ch\u00fat!");
                    return false;
                }
                case 1: {
                    this.wait = CompletionFlow.startDialog(scene, "Neil", "C\u00f2n chuy\u1ec7n g\u00ec h\u1ea3?");
                    return false;
                }
                case 2: {
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "\u0110\u1ea1i ca c\u1ee7a ta Kate hi\u1ec7n \u0111ang nghi\u00ean c\u1ee9u ti\u1ebfn h\u00f3a c\u1ee7a M\u1ed9c H\u1ec7 s\u1ee7ng v\u1eadt. Ta nghe n\u00f3i La Ph\u1ee5c C\u1ecf c\u00f3 kh\u1ea3 n\u0103ng ti\u1ebfn h\u00f3a phi th\u01b0\u1eddng d\u01b0\u1edbi h\u00ecnh d\u1ea1ng r\u1ea5t \u0111\u00e1ng y\u00eau.");
                    return false;
                }
                case 3: {
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "N\u1ebfu c\u00f3 th\u1eddi gian, c\u00f3 th\u1ec3 t\u00ecm m\u1ed9t c\u00e2y La Ph\u1ee5c C\u1ecf \u0111\u01b0a cho Y gi\u00fap ta kh\u00f4ng?");
                    return false;
                }
                case 4: {
                    ((VqsvPanelRuntime)scene.session.runtime.ui).openBranchTaskAcceptOption(scene, 2, false);
                    scene.session.story.trace().add("PORTED scene2 room1 group7 op49 task2 option short=[0,5,-1,-1] options=7,11");
                    scene.key0 = false;
                    scene.keyBack = false;
                    scene.keyDown = false;
                    scene.keyUp = false;
                    this.phase = 5;
                    return false;
                }
                case 5: {
                    if (((VqsvPanelRuntime)scene.session.runtime.ui).visible && "TASK_OPTION".equals(((VqsvPanelRuntime)scene.session.runtime.ui).modeName())) {
                        return false;
                    }
                    if (scene.sourceBranchTaskStatus(2) == 1) {
                        scene.session.story.trace().add("PORTED scene2 room1 group7 op49 accept branch task2");
                        this.phase = 10;
                    } else {
                        scene.session.story.trace().add("PORTED scene2 room1 group7 op49 reject/back branch task2");
                        this.phase = 20;
                    }
                    return false;
                }
                case 10: {
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "La Ph\u1ee5c C\u1ecf c\u00f3 th\u1ec3 t\u00ecm \u0111\u01b0\u1ee3c tr\u00ean \u0111\u01b0\u1eddng \u0111\u1ebfn Nguy\u00ean, ca ca c\u1ee7a ta hi\u1ec7n c\u0169ng \u0111ang \u1edf Nguy\u00ean M\u1ed9c Th\u00e0nh.");
                    return false;
                }
                case 11: {
                    this.wait = Task2Flow.startTaskTip(scene, "Kate hi\u1ec7n \u0111ang \u1edf Nguy\u00ean M\u1ed9c Th\u00e0nh.");
                    return false;
                }
                case 12: {
                    this.wait = Task2Flow.startTaskTip(scene, "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 c\u1eadp nh\u1eadt, vui l\u00f2ng nh\u1ea5n n\u00fat 1 \u0111\u1ec3 tra x\u00e9t nhi\u1ec7m v\u1ee5.");
                    return false;
                }
                case 13: {
                    scene.session.story.eventState.op14CompleteEvent(2, 1, 7);
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED scene2 room1 group7 op14 complete after accept aq[2]=[3,3,1] completion marker outside current room");
                    this.phase = 99;
                    return true;
                }
                case 20: {
                    this.wait = CompletionFlow.startDialog(scene, "Eliza", "Kh\u00f4ng c\u00f3 v\u1ea5n \u0111\u1ec1 g\u00ec.");
                    return false;
                }
                case 21: {
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED source scene2 room1 group7 reject closes via op42");
                    this.phase = 99;
                    return true;
                }
            }
            return true;
        }

        private static Blocking startTaskTip(VqsvGameRuntime.Scene scene, String string) {
            scene.session.story.trace().add("PORTED scene2 room1 group7 op40 taskTip.ui text=\"" + string + "\"");
            scene.text = TextBox.taskTip(string);
            return VqsvSceneScriptSupport.waitForText();
        }
    }
}

