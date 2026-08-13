/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.Blocking;
import vqsv.game.Event;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;

final class Scene1Room0Group7DodoScript {
    private Scene1Room0Group7DodoScript() {
    }

    static void appendTo(List<Event> list) {
        list.add(Scene1Room0Group7DodoScript::startFreeWorldInteraction);
    }

    static Blocking startFreeWorldInteraction(VqsvGameRuntime.Scene scene) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = 35;
        scene.session.story.trace().add("PORTED scene1 room0 group7 op43 actor35 branch task0 start");
        return new DodoGroup7Flow();
    }

    private static final class DodoGroup7Flow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private DodoGroup7Flow() {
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
                    this.wait = DodoGroup7Flow.startDialog(scene, "Dodo", "Neil ~ ca ~ ca ~");
                    return false;
                }
                case 1: {
                    this.wait = DodoGroup7Flow.startDialog(scene, "Neil", "Chuy\u1ec7n g\u00ec?");
                    return false;
                }
                case 2: {
                    this.wait = DodoGroup7Flow.startDialog(scene, "Dodo", "Ta nghe n\u00f3i b\u00ean n\u00e0y c\u00f3 M\u1ed9c Linh l\u00e0 s\u1ee7ng v\u1eadt hay kh\u00f3c nh\u01b0ng c\u00f3 n\u0103ng l\u1ef1c phi th\u01b0\u1eddng, r\u1ea5t \u0111\u00e1ng y\u00eau. Ng\u01b0\u01a1i gi\u00fap ta b\u1eaft s\u1ee7ng v\u1eadt \u0111\u00f3 v\u1ec1 \u0111\u01b0\u1ee3c kh\u00f4ng?");
                    return false;
                }
                case 3: {
                    ((VqsvPanelRuntime)scene.session.runtime.ui).openBranchTaskAcceptOption(scene, 0, false);
                    scene.session.story.trace().add("PORTED scene1 room0 group7 op49 task0 option short=[0,1,-1,-1] options=6,10");
                    scene.key0 = false;
                    scene.keyBack = false;
                    scene.keyDown = false;
                    scene.keyUp = false;
                    this.phase = 4;
                    return false;
                }
                case 4: {
                    if (((VqsvPanelRuntime)scene.session.runtime.ui).visible && "TASK_OPTION".equals(((VqsvPanelRuntime)scene.session.runtime.ui).modeName())) {
                        return false;
                    }
                    if (scene.sourceBranchTaskStatus(0) == 1) {
                        scene.session.story.trace().add("PORTED scene1 room0 group7 op49 accept branch");
                        this.phase = 10;
                    } else {
                        scene.session.story.trace().add("PORTED scene1 room0 group7 op49 reject/back branch");
                        this.phase = 20;
                    }
                    return false;
                }
                case 10: {
                    this.wait = DodoGroup7Flow.startDialog(scene, "Dodo", "Niall t\u1ed1t nh\u1ea5t! M\u1ed9c Linh \u1edf ph\u00eda \u0111\u00f4ng r\u1eebng r\u1eadm. Nh\u1ea5n #1 #0 \u0111\u1ec3 \u0111i nhanh h\u01a1n");
                    return false;
                }
                case 11: {
                    this.wait = DodoGroup7Flow.startTaskTip(scene, "B\u1eaft M\u1ed9c Linh #2 #1");
                    return false;
                }
                case 12: {
                    this.wait = DodoGroup7Flow.startTaskTip(scene, "Nhi\u1ec7m v\u1ee5 ph\u1ee5 \u0111\u00e3 \u0111\u01b0\u1ee3c c\u1eadp nh\u1eadt, Nh\u1ea5n n\u00fat 1 \u0111\u1ec3 ki\u1ec3m tra nhi\u1ec7m v\u1ee5 th\u1ef1c thi.");
                    return false;
                }
                case 13: {
                    scene.session.story.eventState.op14CompleteEvent(1, 0, 7);
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED scene1 room0 group7 op14 complete after accept");
                    this.phase = 99;
                    return true;
                }
                case 20: {
                    this.wait = DodoGroup7Flow.startDialog(scene, "Dodo", "Th\u1eadt \u0111\u00e1ng ti\u1ebfc...");
                    return false;
                }
                case 21: {
                    scene.sourceRefreshBqTaskMarkers();
                    scene.session.story.trace().add("PORTED/PARTIAL scene1 room0 group7 reject closes via op42-equivalent");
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
            scene.session.story.trace().add("PORTED scene1 room0 group7 op40 taskTip.ui text=\"" + string + "\"");
            scene.text = TextBox.taskTip(string);
            return VqsvSceneScriptSupport.waitForText();
        }
    }
}

