/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.Event;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.ui.text.TextBox;

final class VqsvSceneScriptSupport {
    private VqsvSceneScriptSupport() {
    }

    static void setActive(VqsvGameRuntime.Scene scene, int[] nArray, int[] nArray2) {
        for (int i = 0; i < nArray.length; ++i) {
            Actor actor = scene.actors[nArray[i]];
            if (actor == null) continue;
            actor.direction = nArray2[i];
            actor.applyMode(0);
            actor.visible = true;
        }
    }

    static void hide(VqsvGameRuntime.Scene scene, int[] nArray) {
        for (int n : nArray) {
            if (scene.actors[n] == null) continue;
            scene.actors[n].visible = false;
        }
    }

    static Event dialog(String string, String string2) {
        return scene -> {
            scene.text = TextBox.dialog(scene.font, string, string2, 0);
            return VqsvSceneScriptSupport.waitForText();
        };
    }

    static Event dialog(String string, String string2, int n) {
        return scene -> {
            scene.text = TextBox.dialog(scene.font, string, string2, n);
            return VqsvSceneScriptSupport.waitForText();
        };
    }

    static Event dialogOp4(String string, String string2, int n, int n2) {
        return scene -> {
            scene.session.story.trace().add("PORTED op4 dialog.ui speaker=\"" + string + "\" side=" + n + " portrait=" + n2);
            scene.text = TextBox.dialog(scene.font, string, string2, n, n2);
            return VqsvSceneScriptSupport.waitForText();
        };
    }

    static Event taskNotice(String string) {
        return scene -> {
            scene.text = TextBox.taskTip(string);
            return VqsvSceneScriptSupport.waitForText();
        };
    }

    static Event taskNoticeOp45(int n, String string, String string2) {
        return scene -> {
            scene.sourceSetMainTaskProgress(n, "op45 taskTip.ui route=" + string2);
            scene.session.story.trace().add("PORTED op45 taskTip.ui route=" + string2 + " taskFlag=" + n + " text=\"" + string + "\"");
            scene.text = TextBox.taskTip(string);
            return VqsvSceneScriptSupport.waitForText();
        };
    }

    static Event branchTaskAcceptOp49(int n, String string) {
        return scene2 -> {
            ((VqsvPanelRuntime)scene2.session.runtime.ui).openBranchTaskAcceptOption(scene2, n, false);
            scene2.session.story.trace().add("PORTED/PARTIAL op49 branch task option route=" + string + " taskId=" + n);
            return scene -> !((VqsvPanelRuntime)scene.session.runtime.ui).visible || !"TASK_OPTION".equals(((VqsvPanelRuntime)scene.session.runtime.ui).modeName());
        };
    }

    static Blocking waitForText() {
        return scene -> {
            if (scene.text != null && scene.text.readyForKey && scene.consumeConfirm()) {
                return scene.text.confirm();
            }
            return false;
        };
    }
}

