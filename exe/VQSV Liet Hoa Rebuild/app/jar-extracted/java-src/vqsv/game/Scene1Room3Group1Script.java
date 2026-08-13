/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.CameraPan;
import vqsv.game.CameraPanPoint;
import vqsv.game.Delay;
import vqsv.game.TimedAction;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;

final class Scene1Room3Group1Script {
    private static final int TRIGGER_X = 160;
    private static final int TRIGGER_Y = 72;
    private static final int TRIGGER_W = 90;
    private static final int TRIGGER_H = 16;

    private Scene1Room3Group1Script() {
    }

    static Blocking tryStart(VqsvGameRuntime.Scene scene) {
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 2, 0) || scene.session.story.eventState.sourceEventStateComplete(1, 3, 1) || !scene.playerIntersectsSourceRect(160, 72, 90, 16)) {
            return null;
        }
        return new Flow();
    }

    private static final class Flow
    implements Blocking {
        private static final String[] DIALOGS = new String[]{"M\u1eb7c d\u00f9 ta r\u1ea5t mu\u1ed1n g\u1eb7p cha m\u1eb9, nh\u01b0ng c\u00f3 th\u1ec3 c\u00f9ng gia gia v\u00e0 Neil s\u1ed1ng chung d\u01b0\u1edbi m\u1ed9t m\u00e1i nh\u00e0 \u0111\u00e3 l\u00e0 qu\u00e1 \u0111\u1ee7! Nh\u1ea5t l\u00e0 \u0111\u01b0\u1ee3c c\u00f9ng Neil \u1edf chung m\u1ed9t ch\u1ed7 l\u00e0 qu\u00e3ng th\u1eddi gian vui v\u1ebb nh\u1ea5t!", "... Ta quy\u1ebft \u0111\u1ecbnh k\u1ec3 t\u1eeb gi\u1edd ph\u00fat n\u00e0y ch\u00fang ta s\u1ebd lu\u00f4n b\u00ean c\u1ea1nh nhau, c\u00f9ng \u1edf m\u1ed9t n\u01a1i.", "Th\u1eadt ch\u1ee9? Neil c\u00f9ng v\u1edbi Sophie sao?", "...", "N\u00f3i th\u1eadt nha ~ Neil th\u1eadt s\u1ef1 c\u00f9ng v\u1edbi Sophie sao?", "\u0110\u00fang v\u1eady! Nam nh\u00e2n \u0111\u1ea1i tr\u01b0\u1ee3ng phu n\u00f3i m\u1ed9t l\u1eddi kh\u00f4ng thay \u0111\u1ed5i! Kh\u00f4ng ch\u1ec9 b\u00ean c\u1ea1nh, Neil s\u1ebd b\u1ea3o v\u1ec7, kh\u00f4ng cho b\u1ea5t k\u1ef3 ai l\u00e0m t\u1ed5n th\u01b0\u01a1ng \u0111\u1ebfn Sophie!", "\u1eeam ~ \u01af\u1edbc \u0111\u1ecbnh ~ Neil c\u00f9ng v\u1edbi Sophie, v\u0129nh vi\u1ec5n kh\u00f4ng xa r\u1eddi nhau.", "\u01af\u1edbc \u0111\u1ecbnh.", "(Sophie, ta r\u1ed1t c\u1ee5c \u0111\u00e3 tr\u1edf m\u1ed9t th\u00e0nh vi\u00ean trong \u0111\u1ed9i qu\u00e2n hu\u1ea5n luy\u1ec7n s\u1ee7ng v\u1eadt Ho\u00e0ng Gia. Kh\u00f4ng bi\u1ebft gi\u1edd n\u00e0ng th\u1ebf n\u00e0o?)", "(10 n\u0103m tr\u01b0\u1edbc \u01b0\u1edbc \u0111\u1ecbnh, gi\u1edd l\u00e0 l\u00fac ph\u1ea3i th\u1ef1c hi\u1ec7n.)"};
        private static final String[] SPEAKERS = new String[]{"Sophie", "Neil", "Sophie", "Neil", "Sophie", "Neil", "Sophie", "Neil", "Neil", "Neil"};
        private int phase;
        private Blocking wait;

        private Flow() {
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
                    scene.stopPlayerForSourceEvent();
                    scene.session.story.trace().add("PORTED source scene1 room3 group1 op15 [1,2,0] pass op13 rect=[160,72,90,16]");
                    ++this.phase;
                    return false;
                }
                case 1: {
                    scene.op5ActorEffect(0, 1, 13, 0, 0);
                    scene.session.story.trace().add("PORTED source scene1 room3 group1 op5 [0,1,13,0,0]");
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new Delay(20);
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("scene1 room3 group1", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 4: {
                    scene.player.visible = false;
                    scene.player.applyMode(0);
                    scene.session.story.trace().add("PORTED source scene1 room3 group1 op3 hide player");
                    ++this.phase;
                    return false;
                }
                case 5: {
                    VqsvSceneScriptSupport.setActive(scene, new int[]{58, 59}, new int[]{0, 2});
                    scene.session.story.trace().add("PORTED source scene1 room3 group1 op2 show actors ids=[58,59] dirs=[0,2]");
                    ++this.phase;
                    return false;
                }
                case 6: {
                    Flow.traceSourceMapRefresh(scene, 2);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new CameraPan(59, 0);
                    return false;
                }
                case 8: {
                    this.wait = scene.op9SourceEffect("scene1 room3 group1", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 9: {
                    this.wait = new Delay(30);
                    return false;
                }
                case 10: {
                    this.wait = Flow.startDialog(scene, 0);
                    return false;
                }
                case 11: {
                    this.wait = new TimedAction(new int[]{59}, new int[]{2}, new int[]{4}, new int[]{10});
                    return false;
                }
                case 12: 
                case 13: 
                case 14: 
                case 15: 
                case 16: 
                case 17: 
                case 18: {
                    this.wait = Flow.startDialog(scene, this.phase - 11);
                    return false;
                }
                case 19: {
                    this.wait = scene.op9SourceEffect("scene1 room3 group1", 2, 0, 0, 0, 0, 0);
                    return false;
                }
                case 20: {
                    Flow.traceSourceMapRefresh(scene, 3);
                    ++this.phase;
                    return false;
                }
                case 21: {
                    VqsvSceneScriptSupport.hide(scene, new int[]{58, 59});
                    scene.session.story.trace().add("PORTED source scene1 room3 group1 op3 hide actors [58,59]");
                    ++this.phase;
                    return false;
                }
                case 22: {
                    this.wait = new CameraPanPoint(scene.player.x, scene.player.y, 0);
                    return false;
                }
                case 23: {
                    scene.player.visible = true;
                    scene.player.direction = 0;
                    scene.player.applyMode(0);
                    scene.session.story.trace().add("PORTED source scene1 room3 group1 op2 show player dir=0");
                    ++this.phase;
                    return false;
                }
                case 24: {
                    this.wait = scene.op9SourceEffect("scene1 room3 group1", 1, 0, 0, 0, 0, 0);
                    return false;
                }
                case 25: {
                    this.wait = Flow.startDialog(scene, 8);
                    return false;
                }
                case 26: {
                    this.wait = Flow.startDialog(scene, 9);
                    return false;
                }
                case 27: {
                    scene.session.story.eventState.op14CompleteEvent(1, 3, 1);
                    scene.session.story.trace().add("PORTED source scene1 room3 group1 op14 complete");
                    return true;
                }
            }
            return true;
        }

        private static Blocking startDialog(VqsvGameRuntime.Scene scene, int n) {
            scene.text = TextBox.dialog(scene.font, SPEAKERS[n], DIALOGS[n], -1, 0);
            scene.session.story.trace().add("PORTED source scene1 room3 group1 op4 speaker=\"" + SPEAKERS[n] + "\" dialog=" + n);
            return VqsvSceneScriptSupport.waitForText();
        }

        private static void traceSourceMapRefresh(VqsvGameRuntime.Scene scene, int n) {
            scene.session.story.trace().add("PORTED source scene1 room3 group1 op33 mode=" + n + " map/sprite refresh owned continuously by PC renderer");
        }
    }
}

