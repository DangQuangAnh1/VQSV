/*
 * Decompiled with CFR 0.152.
 */
package vqsv.core;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GraphicsEnvironment;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import vqsv.core.GameConfig;
import vqsv.game.DesktopCloudSaveSession;
import vqsv.input.InputState;
import vqsv.resource.AssetPaths;
import vqsv.runtime.GamePanel;
import vqsv.state.BootFlowState;
import vqsv.state.DesktopCloudSaveState;
import vqsv.state.GameStateMachine;

public final class GameApp {
    private final GameConfig config;
    private final AssetPaths assets;
    private final InputState input;
    private final GameStateMachine states;

    public GameApp(GameConfig gameConfig, AssetPaths assetPaths) {
        this.config = gameConfig;
        this.assets = assetPaths;
        this.input = new InputState();
        this.states = new GameStateMachine();
        if (GraphicsEnvironment.isHeadless()) {
            DesktopCloudSaveSession.selectLocal();
            this.states.replace(new BootFlowState(assetPaths));
        } else {
            this.states.replace(new DesktopCloudSaveState(assetPaths));
        }
    }

    public void start() {
        SwingUtilities.invokeLater(this::createWindow);
    }

    private void createWindow() {
        GamePanel gamePanel = new GamePanel(this.config, this.input, this.states);
        JFrame jFrame = new JFrame(this.config.title());
        jFrame.setDefaultCloseOperation(3);
        jFrame.setLayout(new BorderLayout());
        jFrame.add((Component)gamePanel, "Center");
        jFrame.setResizable(false);
        jFrame.pack();
        jFrame.setLocationRelativeTo(null);
        jFrame.setVisible(true);
        gamePanel.requestFocusInWindow();
        gamePanel.startLoop();
    }
}

