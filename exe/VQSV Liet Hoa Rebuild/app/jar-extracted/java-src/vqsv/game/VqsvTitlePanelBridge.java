/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.input.InputSnapshot;

public final class VqsvTitlePanelBridge {
    private final VqsvGameRuntime.Scene scene = new VqsvGameRuntime.Scene();

    public void openHelp() {
        ((VqsvPanelRuntime)this.scene.session.runtime.ui).openTitleHelp(this.scene);
    }

    public void openSettings(boolean bl) {
        this.scene.session.runtime.speedX2 = bl;
        ((VqsvPanelRuntime)this.scene.session.runtime.ui).openTitleSettings(this.scene);
    }

    public void tick(InputSnapshot inputSnapshot) {
        if (!((VqsvPanelRuntime)this.scene.session.runtime.ui).visible) {
            return;
        }
        if (inputSnapshot.pointerPressed()) {
            ((VqsvPanelRuntime)this.scene.session.runtime.ui).click(this.scene, inputSnapshot.pointerPressX(), inputSnapshot.pointerPressY());
        }
        if (inputSnapshot.confirmPressed() || inputSnapshot.wasPressed(53) || inputSnapshot.wasPressed(101)) {
            this.scene.key0 = true;
        }
        if (inputSnapshot.backPressed() || inputSnapshot.wasPressed(113)) {
            this.scene.keyBack = true;
        }
        if (inputSnapshot.wasPressed(38) || inputSnapshot.wasPressed(104) || inputSnapshot.wasPressed(56)) {
            this.scene.keyUp = true;
        }
        if (inputSnapshot.wasPressed(40) || inputSnapshot.wasPressed(98) || inputSnapshot.wasPressed(50)) {
            this.scene.keyDown = true;
        }
        if (inputSnapshot.wasPressed(37) || inputSnapshot.wasPressed(100) || inputSnapshot.wasPressed(52)) {
            this.scene.keyLeft = true;
        }
        if (inputSnapshot.wasPressed(39) || inputSnapshot.wasPressed(102) || inputSnapshot.wasPressed(54)) {
            this.scene.keyRight = true;
        }
        ((VqsvPanelRuntime)this.scene.session.runtime.ui).tick(this.scene);
    }

    public void render(Graphics2D graphics2D) {
        ((VqsvPanelRuntime)this.scene.session.runtime.ui).render(graphics2D, this.scene.font, this.scene);
    }

    public boolean visible() {
        return ((VqsvPanelRuntime)this.scene.session.runtime.ui).visible;
    }

    public boolean speedX2ForNewGame() {
        return this.scene.session.runtime.speedX2;
    }
}

