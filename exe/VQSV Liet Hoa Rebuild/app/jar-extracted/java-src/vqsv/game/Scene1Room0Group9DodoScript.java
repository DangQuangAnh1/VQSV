/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;

final class Scene1Room0Group9DodoScript {
    private Scene1Room0Group9DodoScript() {
    }

    static Blocking startFreeWorldInteraction(VqsvGameRuntime.Scene scene) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = 35;
        scene.session.story.trace().add("PORTED scene1 room0 group9 op43 actor35 branch task1 start short=[1,1,1,0,35,1,0,8,1,0,0]");
        return new DodoGroup9Flow();
    }

    private static final class DodoGroup9Flow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private DodoGroup9Flow() {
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
                    this.wait = DodoGroup9Flow.startDialog(scene, "Dodo", "Nepal ~ Seoul ~ ... ~ ... ~");
                    return false;
                }
                case 1: {
                    this.wait = DodoGroup9Flow.startDialog(scene, "Dodo", "C\u00f3 h\u1ee9ng th\u00fa gi\u00fap ta m\u1ed9t chuy\u1ec7n nho nh\u1ecf kh\u00f4ng?");
                    return false;
                }
                case 2: {
                    this.wait = DodoGroup9Flow.startDialog(scene, "Dodo", "B\u1eb1ng h\u1eefu c\u1ee7a ta t\u1ea1i B\u00edch Th\u1ee7y Th\u00e0nh r\u1ea5t mu\u1ed1n c\u00f3 \u0111\u01b0\u1ee3c \u0110i\u1ec7n Mi\u00eau.");
                    return false;
                }
                case 3: {
                    this.wait = DodoGroup9Flow.startDialog(scene, "Dodo", "Ng\u01b0\u01a1i gi\u00fap ta mang n\u00f3 v\u1ec1 cho n\u00e0ng");
                    return false;
                }
                case 4: {
                    ((VqsvPanelRuntime)scene.session.runtime.ui).openBranchTaskAcceptOption(scene, 1, false);
                    scene.session.story.trace().add("PORTED scene1 room0 group9 op49 task1 option short=[0,1,-1,-1] options=7,11");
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
                    if (scene.sourceBranchTaskStatus(1) == 1) {
                        scene.session.story.trace().add("PORTED scene1 room0 group9 op49 accept branch task1");
                        this.phase = 10;
                    } else {
                        scene.session.story.trace().add("PORTED scene1 room0 group9 op49 reject/back branch task1");
                        this.phase = 20;
                    }
                    return false;
                }
                case 10: {
                    this.wait = DodoGroup9Flow.startDialog(scene, "Dodo", "\u0110i\u1ec7n Mi\u00eau \u1edf ph\u00eda \u0111\u01b0\u1eddng \u0111i B\u00edch Th\u1ee7y Th\u00e0nh");
                    return false;
                }
                case 11: {
                    this.wait = DodoGroup9Flow.startTaskTip(scene, "B\u1eaft #2\u0110i\u1ec7n Mi\u00eau#1 \u1edf B\u00edch Th\u1ee7y Th\u00e0nh cho Eliza.");
                    return false;
                }
                case 12: {
                    this.wait = DodoGroup9Flow.startTaskTip(scene, "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt, Nh\u1ea5n n\u00fat 1 \u0111\u1ec3 ki\u1ec3m tra nhi\u1ec7m v\u1ee5 th\u1ef1c thi.");
                    return false;
                }
                case 13: {
                    scene.session.story.eventState.op14CompleteEvent(1, 0, 9);
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED scene1 room0 group9 op14 complete after accept aq[1]=[2,1,6] completion marker pending");
                    this.phase = 99;
                    return true;
                }
                case 20: {
                    this.wait = DodoGroup9Flow.startDialog(scene, "Dodo", "H\u1eeb, Neil ng\u01b0\u01a1i \u0111\u00fang l\u00e0 \u0111\u1ea1i ngu ng\u1ed1c!");
                    return false;
                }
                case 21: {
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED/PARTIAL scene1 room0 group9 reject closes via op42-equivalent");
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

        private static Blocking startTaskTip(VqsvGameRuntime.Scene scene, String string) {
            scene.session.story.trace().add("PORTED scene1 room0 group9 op40 taskTip.ui text=\"" + string + "\"");
            scene.text = TextBox.taskTip(string);
            return VqsvSceneScriptSupport.waitForText();
        }
    }
}

