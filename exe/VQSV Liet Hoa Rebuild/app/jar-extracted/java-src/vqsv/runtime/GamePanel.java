/*
 * Decompiled with CFR 0.152.
 */
package vqsv.runtime;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.Objects;
import javax.swing.JPanel;
import vqsv.core.GameConfig;
import vqsv.input.InputState;
import vqsv.state.GameStateMachine;

public final class GamePanel
extends JPanel
implements Runnable {
    private final GameConfig config;
    private final InputState input;
    private final GameStateMachine states;
    private final boolean viewport320x240;
    private final Object frameLock = new Object();
    private BufferedImage renderBuffer;
    private BufferedImage displayBuffer;
    private Thread loopThread;
    private volatile boolean running;

    public GamePanel(GameConfig gameConfig, final InputState inputState, GameStateMachine gameStateMachine) {
        this.config = gameConfig;
        this.input = inputState;
        this.states = gameStateMachine;
        this.viewport320x240 = GamePanel.viewport320x240Presentation();
        this.renderBuffer = new BufferedImage(240, 320, 1);
        this.displayBuffer = new BufferedImage(240, 320, 1);
        this.setPreferredSize(new Dimension(this.displayLogicalWidth() * gameConfig.scale(), this.displayLogicalHeight() * gameConfig.scale()));
        this.setMinimumSize(this.getPreferredSize());
        this.setFocusable(true);
        this.setBackground(Color.BLACK);
        this.addFocusListener(new FocusAdapter(this){
            {
                Objects.requireNonNull(gamePanel);
            }

            @Override
            public void focusLost(FocusEvent focusEvent) {
                inputState.cancelForFocusLoss();
            }
        });
        this.addKeyListener(new KeyAdapter(this){
            {
                Objects.requireNonNull(gamePanel);
            }

            @Override
            public void keyPressed(KeyEvent keyEvent) {
                if (keyEvent.getKeyCode() == 86 && keyEvent.isControlDown()) {
                    inputState.typeText(GamePanel.clipboardText());
                }
                inputState.setKey(keyEvent.getKeyCode(), true);
            }

            @Override
            public void keyTyped(KeyEvent keyEvent) {
                inputState.typeCharacter(keyEvent.getKeyChar());
            }

            @Override
            public void keyReleased(KeyEvent keyEvent) {
                inputState.setKey(keyEvent.getKeyCode(), false);
            }
        });
        this.addMouseListener(new MouseAdapter(this){
            final /* synthetic */ GamePanel this$0;
            {
                GamePanel gamePanel2 = gamePanel;
                Objects.requireNonNull(gamePanel2);
                this.this$0 = gamePanel2;
            }

            @Override
            public void mousePressed(MouseEvent mouseEvent) {
                if (mouseEvent.getButton() != 1) {
                    return;
                }
                this.this$0.requestFocusInWindow();
                int[] nArray = this.this$0.logicalPoint(mouseEvent.getX(), mouseEvent.getY());
                inputState.pressPointer(GamePanel.clamp(nArray[0], 0, 239), GamePanel.clamp(nArray[1], 0, 319));
            }

            @Override
            public void mouseReleased(MouseEvent mouseEvent) {
                if (mouseEvent.getButton() != 1) {
                    return;
                }
                int[] nArray = this.this$0.logicalPoint(mouseEvent.getX(), mouseEvent.getY());
                inputState.releasePointer(GamePanel.clamp(nArray[0], 0, 239), GamePanel.clamp(nArray[1], 0, 319));
            }
        });
        MouseAdapter mouseAdapter = new MouseAdapter(this){
            final /* synthetic */ GamePanel this$0;
            {
                GamePanel gamePanel2 = gamePanel;
                Objects.requireNonNull(gamePanel2);
                this.this$0 = gamePanel2;
            }

            @Override
            public void mouseMoved(MouseEvent mouseEvent) {
                int[] nArray = this.this$0.logicalPoint(mouseEvent.getX(), mouseEvent.getY());
                inputState.movePointer(GamePanel.clamp(nArray[0], 0, 239), GamePanel.clamp(nArray[1], 0, 319));
            }

            @Override
            public void mouseDragged(MouseEvent mouseEvent) {
                this.mouseMoved(mouseEvent);
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
                this.this$0.requestFocusInWindow();
                inputState.rotateWheel(mouseWheelEvent.getWheelRotation());
            }
        };
        this.addMouseMotionListener(mouseAdapter);
        this.addMouseWheelListener(mouseAdapter);
    }

    public void startLoop() {
        if (this.running) {
            return;
        }
        this.running = true;
        this.loopThread = new Thread((Runnable)this, "vqsv-game-loop");
        this.loopThread.setDaemon(true);
        this.loopThread.start();
    }

    @Override
    public void run() {
        long l = (long)this.config.tickMillis() * 1000000L;
        long l2 = System.nanoTime();
        while (this.running) {
            long l3 = System.nanoTime();
            if (l3 >= l2) {
                this.tick();
                this.renderFrame();
                this.repaint();
                if ((l2 += l) >= l3 - l) continue;
                l2 = l3 + l;
                continue;
            }
            long l4 = Math.max(1L, (l2 - l3) / 1000000L);
            try {
                Thread.sleep(l4);
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                this.running = false;
            }
        }
    }

    private void tick() {
        this.states.tick(this.input.drainSnapshot());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void renderFrame() {
        Graphics2D graphics2D = this.renderBuffer.createGraphics();
        try {
            GamePanel.applySharpRenderingHints(graphics2D);
            graphics2D.setColor(Color.BLACK);
            graphics2D.fillRect(0, 0, this.renderBuffer.getWidth(), this.renderBuffer.getHeight());
            this.states.render(graphics2D);
        }
        finally {
            graphics2D.dispose();
        }
        Object object = this.frameLock;
        synchronized (object) {
            BufferedImage bufferedImage = this.displayBuffer;
            this.displayBuffer = this.renderBuffer;
            this.renderBuffer = bufferedImage;
        }
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private int[] logicalPoint(int n, int n2) {
        Presentation presentation = this.presentation();
        int n3 = n - presentation.drawX;
        int n4 = n2 - presentation.drawY;
        return new int[]{n3 / presentation.scale, n4 / presentation.scale};
    }

    private static String clipboardText() {
        try {
            Object object = Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            return object instanceof String ? (String)object : "";
        }
        catch (Exception exception) {
            return "";
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        try {
            GamePanel.applySharpRenderingHints(graphics2D);
            Object object = this.frameLock;
            synchronized (object) {
                Presentation presentation = this.presentation();
                graphics2D.clipRect(presentation.x, presentation.y, presentation.width, presentation.height);
                graphics2D.drawImage(this.displayBuffer, presentation.drawX, presentation.drawY, 240 * presentation.scale, 320 * presentation.scale, null);
            }
        }
        finally {
            graphics2D.dispose();
        }
    }

    private Presentation presentation() {
        int n = this.displayLogicalWidth();
        int n2 = this.displayLogicalHeight();
        int n3 = Math.max(1, Math.min(this.getWidth() / n, this.getHeight() / n2));
        int n4 = Math.max(1, Math.min(this.config.scale(), n3));
        int n5 = n * n4;
        int n6 = n2 * n4;
        int n7 = (this.getWidth() - n5) / 2;
        int n8 = (this.getHeight() - n6) / 2;
        int n9 = n7 + (n5 - 240 * n4) / 2;
        int n10 = n8 + (n6 - 320 * n4) / 2;
        return new Presentation(n7, n8, n5, n6, n9, n10, n4);
    }

    private int displayLogicalWidth() {
        return this.viewport320x240 ? 320 : 240;
    }

    private int displayLogicalHeight() {
        return this.viewport320x240 ? 240 : 320;
    }

    private static boolean viewport320x240Presentation() {
        String string = System.getProperty("vqsv.presentation");
        if (string == null || string.isBlank()) {
            string = System.getenv("VQSV_PRESENTATION");
        }
        return string != null && ("viewport320x240".equalsIgnoreCase(string) || "320x240".equalsIgnoreCase(string) || "landscape-crop".equalsIgnoreCase(string));
    }

    private static void applySharpRenderingHints(Graphics2D graphics2D) {
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        graphics2D.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
    }

    private static final class Presentation {
        final int x;
        final int y;
        final int width;
        final int height;
        final int drawX;
        final int drawY;
        final int scale;

        Presentation(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.x = n;
            this.y = n2;
            this.width = n3;
            this.height = n4;
            this.drawX = n5;
            this.drawY = n6;
            this.scale = n7;
        }
    }
}

