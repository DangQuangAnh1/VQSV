/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.CameraPanPoint;
import vqsv.game.Delay;
import vqsv.game.Event;
import vqsv.game.Move;
import vqsv.game.Path;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.text.VqsvText;
import vqsv.ui.text.TextBox;

final class Scene0IntroScript {
    private Scene0IntroScript() {
    }

    static void appendTo(List<Event> list) {
        list.add(scene2 -> {
            scene2.effect.startSolid(0);
            scene2.text = TextBox.full(30, 90, VqsvText.Scene0Intro.TEXT[0], true);
            return scene -> {
                if (scene.text != null && scene.text.readyForKey && scene.key0) {
                    scene.text.disposed = true;
                    scene.effect.clearOverlay();
                    return true;
                }
                return false;
            };
        });
        list.add(scene -> {
            scene.effect.startBars(13, 1, 1, 240, 10, 10);
            return scene.effect::doneBars;
        });
        list.add(scene -> {
            scene.effect.startParticles(80);
            return null;
        });
        list.add(scene -> {
            scene.setCameraCenter(190, 0);
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{1, 0}, new int[]{1, 3});
            return null;
        });
        list.add(scene -> new Move(new int[]{0, 1}, new int[]{-26, 23}, new int[]{0, 0}, new int[]{5, 5}, new int[]{0, 0}));
        list.add(scene -> new Move(new int[]{0, 1}, new int[]{0, 0}, new int[]{3, -3}, new int[]{0, 0}, new int[]{20, 20}));
        list.add(scene -> new Move(new int[]{0, 1}, new int[]{0, 0}, new int[]{-3, 3}, new int[]{0, 0}, new int[]{10, 10}));
        list.add(scene -> new Path(new int[]{0, 1}, new int[][]{{257, 262, 249}, {125, 120, 133}}, new int[][]{{193, 188, 195}, {248, 253, 247}}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{18, 19, 20, 22, 23, 24}, new int[]{1, 3, 1, 1, 1, 1});
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{18, 19, 20, 22, 23, 24});
            return null;
        });
        list.add(scene -> new Path(new int[]{0, 1}, new int[][]{{257, 262, 249}, {125, 120, 133}}, new int[][]{{193, 188, 195}, {248, 253, 247}}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{26, 27, 28, 14, 15, 16}, new int[]{1, 1, 1, 1, 1, 1});
            return null;
        });
        list.add(scene -> new Delay(30));
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{26, 27, 28, 14, 15, 16});
            return null;
        });
        list.add(scene -> new Path(new int[]{0, 1}, new int[][]{{257, 262, 249}, {125, 120, 133}}, new int[][]{{193, 188, 195}, {248, 253, 247}}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{32, 33, 35}, new int[]{1, 1, 1});
            return null;
        });
        list.add(scene -> new Delay(30));
        list.add(scene -> {
            scene.effect.startCircle(0, 0, 120, 160, 25);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{32, 33, 35});
            return null;
        });
        list.add(scene -> new Move(new int[]{0}, new int[]{75}, new int[]{0}, new int[]{2}, new int[]{0}));
        list.add(scene -> new Path(new int[]{1}, new int[][]{{185}}, new int[][]{{200}}));
        list.add(scene -> new Move(new int[]{1}, new int[]{0}, new int[]{4}, new int[]{0}, new int[]{6}));
        list.add(scene -> {
            scene.effect.startCircle(0, 1, 120, 160, 160);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.effect.startBars(13, 1, 1, 240, 10, 50);
            return scene.effect::doneBars;
        });
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[1], false);
            return null;
        });
        list.add(scene -> new Move(new int[]{1}, new int[]{0}, new int[]{-4}, new int[]{0}, new int[]{18}));
        list.add(scene -> new Delay(50));
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{2, 3, 4}, new int[]{1, 1, 3});
            return null;
        });
        list.add(scene -> new Move(new int[]{2}, new int[]{35}, new int[]{0}, new int[]{2}, new int[]{0}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> new Move(new int[]{4}, new int[]{-30}, new int[]{0}, new int[]{4}, new int[]{0}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> new Move(new int[]{3}, new int[]{0}, new int[]{-32}, new int[]{0}, new int[]{5}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{1, 2, 3, 4});
            return null;
        });
        list.add(scene -> new Move(new int[]{0}, new int[]{-100}, new int[]{-14}, new int[]{2}, new int[]{2}));
        list.add(scene -> {
            scene.effect.startParticles(90);
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[2], false);
            return null;
        });
        list.add(scene -> new Delay(60));
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{5, 6, 7, 8}, new int[]{1, 1, 1, 1});
            return null;
        });
        list.add(scene -> new Move(new int[]{7}, new int[]{30}, new int[]{0}, new int[]{3}, new int[]{0}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> new Move(new int[]{8}, new int[]{-38}, new int[]{0}, new int[]{3}, new int[]{0}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> new Move(new int[]{6}, new int[]{-33}, new int[]{0}, new int[]{3}, new int[]{0}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> new Move(new int[]{5}, new int[]{38}, new int[]{0}, new int[]{3}, new int[]{0}));
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> new Delay(5));
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{5, 6, 7, 8});
            return null;
        });
        list.add(scene -> {
            scene.loadScene7Room2(296, 140);
            scene.session.story.eventState.op14CompleteEvent(0, 0, 0);
            return null;
        });
        list.add(scene -> {
            scene.effect.startFade(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[3], false);
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{32, 33}, new int[]{1, 3});
            return null;
        });
        list.add(scene -> new Move(new int[]{32, 33}, new int[]{10, -10}, new int[]{0, 0}, new int[]{13, 12}, new int[]{0, 0}));
        list.add(scene -> new Move(new int[]{32, 33}, new int[]{0, 0}, new int[]{5, -5}, new int[]{0, 0}, new int[]{18, 30}));
        list.add(scene -> new Delay(15));
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{36, 37, 38}, new int[]{1, 1, 1});
            return null;
        });
        list.add(scene -> new Delay(30));
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{36, 37, 38});
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{39, 40}, new int[]{1, 1});
            return null;
        });
        list.add(scene -> new Delay(30));
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{39, 40});
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{41, 42, 43, 44, 45}, new int[]{1, 1, 1, 1, 1});
            return null;
        });
        list.add(scene -> new Delay(30));
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{41, 42, 43, 44, 45});
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{57, 58, 59}, new int[]{1, 1, 1});
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(scene -> {
            scene.effect.startCircle(0, 0, 120, 160, 25);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{57, 58, 59});
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{32, 33});
            return null;
        });
        list.add(scene -> {
            scene.effect.stopParticles();
            return null;
        });
        list.add(scene -> {
            scene.effect.startCircle(0, 1, 120, 160, 160);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[4], false);
            return null;
        });
        list.add(scene -> new Delay(50));
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.prepareTransition(95, 280, 240, 320);
            scene.markWorldTransition(0, 0, 0);
            scene.reloadBlankRoomCenteredOnActor(9);
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{9}, new int[]{1});
            return null;
        });
        list.add(scene -> {
            scene.effect.startFade(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[5], false);
            return null;
        });
        list.add(scene -> new Delay(140));
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[6], false);
            return null;
        });
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.effect.startParticles(80);
            return null;
        });
        list.add(scene -> new Move(new int[]{9}, new int[]{0}, new int[]{-2}, new int[]{0}, new int[]{52}));
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.prepareTransition(340, 412, 240, 320);
            scene.markWorldTransition(5, 3, 36);
            scene.loadScene5Room3(340, 412);
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51}, new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
            return null;
        });
        list.add(scene -> {
            scene.effect.startFlash(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[7], false);
            return null;
        });
        list.add(scene -> new CameraPanPoint(340, 412, 2));
        list.add(scene -> new Delay(200));
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[8], false);
            return null;
        });
        list.add(scene -> new Delay(110));
        list.add(scene -> {
            scene.text = TextBox.box(10, 270, 220, 50, VqsvText.Scene0Intro.TEXT[9], false);
            return null;
        });
        list.add(scene -> new Delay(35));
        list.add(scene -> {
            scene.text = TextBox.full(30, 90, VqsvText.Scene0Intro.TEXT[10], true);
            return VqsvSceneScriptSupport.waitForText();
        });
        list.add(scene -> {
            scene.effect.startBars(12, 1, 1, 240, 10, 50);
            return scene.effect::doneBars;
        });
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene2 -> {
            scene2.loadRoom1(340, 412);
            scene2.text = TextBox.full(30, 90, VqsvText.Scene0Intro.TEXT[11], true);
            return scene -> {
                if (scene.text != null && scene.text.readyForKey && scene.key0) {
                    scene.text.disposed = true;
                    scene.effect.clearOverlay();
                    return true;
                }
                return false;
            };
        });
        list.add(scene -> {
            scene.effect.startFireParticles(100);
            return null;
        });
        list.add(scene -> new Delay(8));
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{29, 28, 30}, new int[]{1, 1, 3});
            return null;
        });
        list.add(scene -> {
            scene.followActor(30);
            return null;
        });
        list.add(scene -> new Move(new int[]{30}, new int[]{-5}, new int[]{1}, new int[]{84}, new int[]{84}));
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{28});
            return null;
        });
        list.add(scene -> new Move(new int[]{30, 29}, new int[]{-5, -5}, new int[]{-2, -2}, new int[]{50, 50}, new int[]{50, 50}));
        list.add(scene -> {
            scene.stopCameraFollow();
            return null;
        });
        list.add(scene -> {
            scene.effect.stopParticles();
            return null;
        });
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.prepareTransition(199, 79, 240, 320);
            scene.markWorldTransition(1, 3, 0);
            scene.loadScene1Room3Entry(199, 79);
            return null;
        });
    }
}

