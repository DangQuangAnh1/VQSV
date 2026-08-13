/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSaveRuntime;
import vqsv.ui.layout.VqsvUiLayout;

final class VqsvSavePromptBlocking
implements Blocking {
    private final VqsvSaveRuntime.SaveRequest request;
    private int phase;
    private int ticks;
    private boolean saved;
    private boolean cancelled;

    VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest saveRequest) {
        this.request = saveRequest;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        scene.savePromptVisible = true;
        if (this.phase == 0) {
            scene.savePromptMessage = "B\u1ea1n c\u00f3 mu\u1ed1n l\u01b0u tr\u1eef kh\u00f4ng?";
            scene.savePromptStatus = "";
            this.applyPointerChoice(scene);
            if (scene.keyLeft) {
                scene.savePromptSelected = 1;
            } else if (scene.keyRight) {
                scene.savePromptSelected = 0;
            }
            if (!scene.key0) {
                return false;
            }
            scene.key0 = false;
            if (scene.savePromptSelected == 1) {
                this.cancelled = true;
                this.close(scene, "skip");
                return true;
            }
            scene.savePromptStatus = "\u0110ang l\u01b0u...";
            scene.session.story.trace().add("PORTED save opcode46 key=196640 confirm right tick -> canonical save engine");
            VqsvSaveRuntime.SaveResult saveResult = VqsvSaveRuntime.save(scene, this.request);
            this.saved = saveResult.success;
            scene.savePromptStatus = this.saved ? "L\u01b0u th\u00e0nh c\u00f4ng" : "L\u01b0u th\u1ea5t b\u1ea1i";
            scene.session.story.trace().add((String)(this.saved ? "PORTED save opcode46 canonical write/read-back success" : "PENDING save opcode46 canonical save failed; success state withheld error=" + saveResult.detail));
            this.phase = 1;
            this.ticks = 0;
            return false;
        }
        ++this.ticks;
        if (this.ticks >= 1 || scene.key0) {
            this.close(scene, "success-close");
            return true;
        }
        return false;
    }

    boolean savedSuccessfully() {
        return this.saved;
    }

    boolean cancelled() {
        return this.cancelled;
    }

    private void applyPointerChoice(VqsvGameRuntime.Scene scene) {
        if (scene.savePromptClickX < 0 || scene.savePromptClickY < 0) {
            return;
        }
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgtip.ui");
        if (this.withinWidget(vqsvUiLayout, 3, scene.savePromptClickX, scene.savePromptClickY, 218, 298, 23, 20)) {
            scene.savePromptSelected = 0;
            scene.key0 = true;
            scene.session.story.trace().add("PORTED save opcode46 pointer right tick widget=3 -> key=196640");
        } else if (this.withinWidget(vqsvUiLayout, 4, scene.savePromptClickX, scene.savePromptClickY, 1, 298, 23, 20)) {
            scene.savePromptSelected = 1;
            scene.key0 = true;
            scene.session.story.trace().add("PORTED save opcode46 pointer left X widget=4 -> key=262144");
        } else {
            scene.key0 = false;
            scene.session.story.trace().add("PORTED save opcode46 pointer ignored outside msgtip softkeys");
        }
        scene.savePromptClickX = -1;
        scene.savePromptClickY = -1;
    }

    private boolean withinWidget(VqsvUiLayout vqsvUiLayout, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n8 = uiWidget == null ? n4 : uiWidget.x;
        int n9 = uiWidget == null ? n5 : uiWidget.y;
        int n10 = uiWidget == null ? n6 : Math.max(n6, uiWidget.w);
        int n11 = uiWidget == null ? n7 : Math.max(n7, vqsvUiLayout.h(n, n7));
        return n2 >= n8 && n2 < n8 + n10 && n3 >= n9 && n3 < n9 + n11;
    }

    private void close(VqsvGameRuntime.Scene scene, String string) {
        scene.savePromptVisible = false;
        scene.savePromptMessage = "";
        scene.savePromptStatus = "";
        scene.savePromptClickX = -1;
        scene.savePromptClickY = -1;
        scene.session.story.trace().add("PORTED save prompt closed reason=" + string);
    }
}

