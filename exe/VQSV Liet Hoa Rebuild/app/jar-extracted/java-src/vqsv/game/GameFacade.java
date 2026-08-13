/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvSourceStoryState;

public final class GameFacade {
    private final VqsvGameRuntime.Scene scene = new VqsvGameRuntime.Scene();

    public GameFacade(boolean bl, boolean bl2) {
        this(bl, bl2, false);
    }

    public GameFacade(boolean bl, boolean bl2, boolean bl3) {
        if (bl) {
            if (!VqsvSaveRuntime.loadInto(this.scene)) {
                throw new IllegalStateException("No compatible VQSV rebuild save found");
            }
        } else {
            VqsvSourceStoryState.ensureInitialDienMieu(this.scene, "new-game bootstrap before intro route");
            if (bl2) {
                this.scene.skipIntroToTenYearsLaterForRelease();
            }
        }
        if (!bl) {
            this.scene.setSpeedX2ForNewGame(bl3);
        }
    }

    public static boolean isSaveAvailable() {
        return VqsvSaveRuntime.hasSave();
    }

    public static boolean hasAnySaveFile() {
        return VqsvSaveRuntime.hasAnySaveFile();
    }

    public static boolean deleteSavesForNewGame() {
        return VqsvSaveRuntime.deleteSaves();
    }

    public void tick() {
        try {
            this.scene.tick();
        }
        finally {
            this.scene.clearWorldActorPointerActivation();
        }
        if (this.scene.speedX2Enabled() && !this.scene.sourceMapLoadingActive()) {
            this.scene.tick();
        }
    }

    public void render(Graphics2D graphics2D) {
        this.scene.render(graphics2D);
    }

    public void pressConfirm() {
        this.scene.press0();
    }

    public void pressRideShortcut() {
        this.scene.pressRideShortcut();
    }

    public void setMoveKey(int n, boolean bl) {
        this.scene.setMoveKey(n, bl);
    }

    public void click(int n, int n2) {
        this.scene.clickGame(n, n2);
    }

    public void hover(int n, int n2) {
        this.scene.hoverGame(n, n2);
    }

    public void pointerPressed(int n, int n2) {
        this.scene.pointerPressedGame(n, n2);
    }

    public void pointerMoved(int n, int n2) {
        this.scene.pointerMovedGame(n, n2);
    }

    public void pointerReleased(int n, int n2) {
        this.scene.pointerReleasedGame(n, n2);
    }

    public boolean pointerCaptureActive() {
        return this.scene.pointerCaptureActive();
    }

    public void mouseWheel(int n) {
        this.scene.mouseWheel(n);
    }

    public boolean textEntryActive() {
        return this.scene.panelTextEntryActive();
    }

    public void typeText(String string) {
        this.scene.typePanelText(string);
    }

    public boolean consumePanelTitleResetRequest() {
        return this.scene.consumePanelTitleResetRequestForRelease();
    }
}

