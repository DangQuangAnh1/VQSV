/*
 * Decompiled with CFR 0.152.
 */
package vqsv.state;

import java.awt.Graphics2D;
import vqsv.audio.VqsvMusicPlayer;
import vqsv.core.GameConfig;
import vqsv.game.GameFacade;
import vqsv.input.InputSnapshot;
import vqsv.resource.AssetPaths;
import vqsv.state.BootFlowState;
import vqsv.state.GameState;
import vqsv.state.GameStateMachine;

public final class GameplayState
implements GameState {
    private final GameFacade game;

    public GameplayState() {
        this(false);
    }

    public GameplayState(boolean bl) {
        this(bl, false);
    }

    public GameplayState(boolean bl, boolean bl2) {
        this(bl, bl2, false);
    }

    public GameplayState(boolean bl, boolean bl2, boolean bl3) {
        this.game = new GameFacade(bl, bl2, bl3);
    }

    @Override
    public void tick(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        boolean bl = this.game.textEntryActive();
        if (!inputSnapshot.typedText().isEmpty()) {
            this.game.typeText(inputSnapshot.typedText());
        }
        this.game.setMoveKey(38, inputSnapshot.isDown(38) || inputSnapshot.isDown(87) || inputSnapshot.isDown(104));
        this.game.setMoveKey(40, inputSnapshot.isDown(40) || inputSnapshot.isDown(83) || inputSnapshot.isDown(98));
        this.game.setMoveKey(37, inputSnapshot.isDown(37) || inputSnapshot.isDown(65) || inputSnapshot.isDown(100));
        this.game.setMoveKey(39, inputSnapshot.isDown(39) || inputSnapshot.isDown(68) || inputSnapshot.isDown(102));
        this.game.setMoveKey(27, inputSnapshot.isDown(27) || !bl && inputSnapshot.isDown(8));
        if (inputSnapshot.pointerMoved() && !inputSnapshot.pointerPressed()) {
            this.game.pointerMoved(inputSnapshot.pointerX(), inputSnapshot.pointerY());
        }
        if (inputSnapshot.pointerPressed()) {
            this.game.pointerPressed(inputSnapshot.pointerPressX(), inputSnapshot.pointerPressY());
        } else if (inputSnapshot.confirmPressed() || inputSnapshot.wasPressed(53) || inputSnapshot.wasPressed(101)) {
            this.game.pressConfirm();
        }
        if (inputSnapshot.wasPressed(57) || inputSnapshot.wasPressed(105)) {
            this.game.pressRideShortcut();
        }
        if (inputSnapshot.pointerMoved() && inputSnapshot.pointerPressed() && this.game.pointerCaptureActive()) {
            this.game.pointerMoved(inputSnapshot.pointerX(), inputSnapshot.pointerY());
        }
        if (inputSnapshot.wheelRotation() != 0) {
            this.game.mouseWheel(inputSnapshot.wheelRotation());
        }
        if (inputSnapshot.pointerReleased()) {
            this.game.pointerReleased(inputSnapshot.pointerReleaseX(), inputSnapshot.pointerReleaseY());
        }
        this.game.tick();
        if (this.game.consumePanelTitleResetRequest()) {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            VqsvMusicPlayer.startLoopIfEnabled(assetPaths, "0");
            gameStateMachine.replace(new BootFlowState(assetPaths, true));
        }
    }

    @Override
    public void render(Graphics2D graphics2D) {
        this.game.render(graphics2D);
    }
}

