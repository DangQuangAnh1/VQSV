/*
 * Decompiled with CFR 0.152.
 */
package vqsv.state;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Random;
import vqsv.audio.VqsvMusicPlayer;
import vqsv.game.GameFacade;
import vqsv.game.VqsvTitlePanelBridge;
import vqsv.input.InputSnapshot;
import vqsv.resource.AssetPaths;
import vqsv.resource.ImageLoader;
import vqsv.state.GameState;
import vqsv.state.GameStateMachine;
import vqsv.state.GameplayState;

public final class BootFlowState
implements GameState {
    private static final int LOGO_TICKS = 20;
    private static final int MENU_PARTICLE_COUNT = 10;
    private static final int[] MENU_OUTLINE_COLORS = new int[]{3958719, 3958719, 3958719, 7248110, 7248110, 9943031};
    private static final int[] PARTICLE_RECTS = new int[]{28, 3, 21, 22, 50, 5, 17, 17};
    private static final String[] MENU_WITHOUT_SAVE = new String[]{"Ch\u01a1i m\u1edbi", "T\u00f9y ch\u1ecdn", "Tr\u1ee3 gi\u00fap", "Gi\u1edbi thi\u1ec7u", "Tho\u00e1t"};
    private static final String[] MENU_WITH_SAVE = new String[]{"Ch\u01a1i ti\u1ebfp", "Ch\u01a1i m\u1edbi", "T\u00f9y ch\u1ecdn", "Tr\u1ee3 gi\u00fap", "Gi\u1edbi thi\u1ec7u", "Tho\u00e1t"};
    private final AssetPaths assets;
    private final BufferedImage logo0;
    private final BufferedImage cwaLogo;
    private final BufferedImage menuBackground;
    private final BufferedImage particleImage;
    private final VqsvTitlePanelBridge titlePanel = new VqsvTitlePanelBridge();
    private final Random random = new Random(System.currentTimeMillis());
    private final int[][] menuParticles = new int[10][5];
    private final int[] particleFinished = new int[10];
    private Phase phase = Phase.LOGO_0;
    private int phaseTicks;
    private int selectedMenu;
    private int colorTick;
    private boolean menuParticlesPaused;
    private int menuParticlePauseTicks;
    private boolean saveAvailable;
    private boolean musicEnabled;
    private boolean speedX2ForNewGame;
    private boolean pendingNewGameOverwrite;
    private boolean newGameDeleteFailed;

    public BootFlowState(AssetPaths assetPaths) {
        this(assetPaths, false);
    }

    public BootFlowState(AssetPaths assetPaths, boolean bl) {
        this.assets = assetPaths;
        ImageLoader imageLoader = new ImageLoader(assetPaths);
        Path path = assetPaths.logoCustomPng("vqsvlogo");
        this.logo0 = Files.isRegularFile(path, new LinkOption[0]) ? imageLoader.load(path) : imageLoader.load(assetPaths.logoDecodedPng("0"));
        this.cwaLogo = Files.isRegularFile(path, new LinkOption[0]) ? imageLoader.load(path) : imageLoader.load(assetPaths.logoDecodedPng("cwalogo"));
        this.menuBackground = imageLoader.load(assetPaths.texDecodedPng("menu.mid"));
        this.particleImage = imageLoader.loadDecodedImage(833);
        this.saveAvailable = GameFacade.isSaveAvailable();
        this.resetMenuParticles();
        if (bl) {
            this.switchPhase(Phase.TITLE_MENU);
        }
    }

    @Override
    public void tick(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        ++this.phaseTicks;
        switch (this.phase.ordinal()) {
            case 0: {
                if (this.phaseTicks < 20) break;
                this.switchPhase(Phase.CWA_LOGO);
                break;
            }
            case 1: {
                if (this.phaseTicks < 20) break;
                this.switchPhase(Phase.MUSIC_PROMPT);
                break;
            }
            case 2: {
                if (inputSnapshot.softLeftPressed() || inputSnapshot.confirmPressed()) {
                    this.chooseMusic(true);
                } else if (inputSnapshot.softRightPressed()) {
                    this.chooseMusic(false);
                }
                if (this.phase != Phase.TITLE_MENU) break;
                this.refreshSaveAvailability();
                break;
            }
            case 3: {
                this.tickTitleMenuAnimation();
                this.refreshSaveAvailability();
                this.updateTitleMenu(inputSnapshot, gameStateMachine);
                break;
            }
            case 4: 
            case 5: {
                this.tickTitleMenuAnimation();
                this.updateSourceTitlePanel(inputSnapshot);
                break;
            }
            case 6: {
                this.tickTitleMenuAnimation();
                this.updateTitleInfo(inputSnapshot);
                break;
            }
            case 7: {
                this.updateNewGameOverwritePrompt(inputSnapshot);
                break;
            }
            case 8: {
                this.updateSkipIntroPrompt(inputSnapshot, gameStateMachine);
                if (this.phase != Phase.TITLE_MENU) break;
                this.refreshSaveAvailability();
            }
        }
    }

    @Override
    public void render(Graphics2D graphics2D) {
        switch (this.phase.ordinal()) {
            case 0: {
                this.renderLogo0(graphics2D);
                break;
            }
            case 1: {
                this.renderCenteredLogo(graphics2D, this.cwaLogo, Color.BLACK);
                break;
            }
            case 2: {
                this.renderMusicPrompt(graphics2D);
                break;
            }
            case 3: {
                this.renderTitleMenu(graphics2D);
                break;
            }
            case 4: {
                this.renderTitlePanel(graphics2D);
                break;
            }
            case 5: {
                this.renderTitlePanel(graphics2D);
                break;
            }
            case 6: {
                this.renderTitleInfo(graphics2D, "Gi\u1edbi thi\u1ec7u", "VQSV Li\u1ec7t H\u00f3a Rebuild", "B\u1ea3n rebuild \u0111ang \u0111\u01b0\u1ee3c ho\u00e0n thi\u1ec7n", "theo t\u1eebng ch\u1ee9c n\u0103ng gameplay.");
                break;
            }
            case 7: {
                this.renderNewGameOverwritePrompt(graphics2D);
                break;
            }
            case 8: {
                this.renderSkipIntroPrompt(graphics2D);
            }
        }
    }

    public String phaseName() {
        return this.phase.name();
    }

    private void updateTitleMenu(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        if (inputSnapshot.wasPressed(38) || inputSnapshot.wasPressed(104) || inputSnapshot.wasPressed(56) || inputSnapshot.wasPressed(37) || inputSnapshot.wasPressed(100) || inputSnapshot.wasPressed(52)) {
            this.previousMenu();
        } else if (inputSnapshot.wasPressed(40) || inputSnapshot.wasPressed(98) || inputSnapshot.wasPressed(50) || inputSnapshot.wasPressed(39) || inputSnapshot.wasPressed(102) || inputSnapshot.wasPressed(54)) {
            this.nextMenu();
        } else if (this.clickedPreviousMenu(inputSnapshot)) {
            this.previousMenu();
        } else if (this.clickedNextMenu(inputSnapshot)) {
            this.nextMenu();
        } else if (inputSnapshot.confirmPressed() || this.clickedSelectedMenu(inputSnapshot)) {
            this.activateTitleMenu(gameStateMachine);
        }
        if (this.selectedMenu >= this.menuLabels().length) {
            this.selectedMenu = 0;
        }
    }

    private void updateSkipIntroPrompt(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        if (inputSnapshot.softLeftPressed() || inputSnapshot.confirmPressed()) {
            this.startNewGame(gameStateMachine, true);
        } else if (inputSnapshot.softRightPressed()) {
            this.startNewGame(gameStateMachine, false);
        } else if (inputSnapshot.backPressed()) {
            this.pendingNewGameOverwrite = false;
            this.newGameDeleteFailed = false;
            this.switchPhase(Phase.TITLE_MENU);
        }
    }

    private void updateNewGameOverwritePrompt(InputSnapshot inputSnapshot) {
        if (inputSnapshot.softLeftPressed() || inputSnapshot.confirmPressed()) {
            this.pendingNewGameOverwrite = true;
            this.newGameDeleteFailed = false;
            this.switchPhase(Phase.SKIP_INTRO_PROMPT);
        } else if (inputSnapshot.softRightPressed() || inputSnapshot.backPressed()) {
            this.pendingNewGameOverwrite = false;
            this.newGameDeleteFailed = false;
            this.switchPhase(Phase.TITLE_MENU);
            this.refreshSaveAvailability();
        }
    }

    private void updateSourceTitlePanel(InputSnapshot inputSnapshot) {
        this.titlePanel.tick(inputSnapshot);
        this.speedX2ForNewGame = this.titlePanel.speedX2ForNewGame();
        if (!this.titlePanel.visible()) {
            this.switchPhase(Phase.TITLE_MENU);
        }
    }

    private void updateTitleInfo(InputSnapshot inputSnapshot) {
        if (inputSnapshot.softRightPressed() || inputSnapshot.backPressed() || inputSnapshot.confirmPressed() || this.clickedSelectedMenu(inputSnapshot)) {
            this.switchPhase(Phase.TITLE_MENU);
        }
    }

    private void activateTitleMenu(GameStateMachine gameStateMachine) {
        int n = this.selectedMenu;
        if (this.saveAvailable) {
            if (n == 0) {
                gameStateMachine.replace(new GameplayState(true));
            } else if (n == 1) {
                this.beginNewGame();
            } else if (n == 2) {
                this.titlePanel.openSettings(this.speedX2ForNewGame);
                this.switchPhase(Phase.TITLE_OPTIONS);
            } else if (n == 3) {
                this.titlePanel.openHelp();
                this.switchPhase(Phase.TITLE_HELP);
            } else if (n == 4) {
                this.switchPhase(Phase.TITLE_ABOUT);
            } else if (n == 5) {
                System.exit(0);
            }
            return;
        }
        if (n == 0) {
            this.beginNewGame();
        } else if (n == 1) {
            this.titlePanel.openSettings(this.speedX2ForNewGame);
            this.switchPhase(Phase.TITLE_OPTIONS);
        } else if (n == 2) {
            this.titlePanel.openHelp();
            this.switchPhase(Phase.TITLE_HELP);
        } else if (n == 3) {
            this.switchPhase(Phase.TITLE_ABOUT);
        } else if (n == 4) {
            System.exit(0);
        }
    }

    private void beginNewGame() {
        this.pendingNewGameOverwrite = GameFacade.hasAnySaveFile();
        this.newGameDeleteFailed = false;
        this.switchPhase(this.pendingNewGameOverwrite ? Phase.NEW_GAME_OVERWRITE_PROMPT : Phase.SKIP_INTRO_PROMPT);
    }

    private void startNewGame(GameStateMachine gameStateMachine, boolean bl) {
        if (this.pendingNewGameOverwrite && !GameFacade.deleteSavesForNewGame()) {
            this.newGameDeleteFailed = true;
            this.switchPhase(Phase.NEW_GAME_OVERWRITE_PROMPT);
            return;
        }
        this.pendingNewGameOverwrite = false;
        this.newGameDeleteFailed = false;
        this.saveAvailable = GameFacade.isSaveAvailable();
        gameStateMachine.replace(new GameplayState(false, bl, this.speedX2ForNewGame));
    }

    private String[] menuLabels() {
        return this.saveAvailable ? MENU_WITH_SAVE : MENU_WITHOUT_SAVE;
    }

    private void refreshSaveAvailability() {
        boolean bl = GameFacade.isSaveAvailable();
        if (bl != this.saveAvailable) {
            this.saveAvailable = bl;
            if (this.selectedMenu >= this.menuLabelsLength()) {
                this.selectedMenu = 0;
            }
        }
    }

    private void chooseMusic(boolean bl) {
        this.musicEnabled = bl;
        if (bl) {
            VqsvMusicPlayer.startLoop(this.assets, "0");
        } else {
            VqsvMusicPlayer.stop();
        }
        this.switchPhase(Phase.TITLE_MENU);
        this.resetMenuParticles();
    }

    private void previousMenu() {
        --this.selectedMenu;
        if (this.selectedMenu < 0) {
            this.selectedMenu = this.menuLabels().length - 1;
        }
    }

    private void nextMenu() {
        ++this.selectedMenu;
        if (this.selectedMenu >= this.menuLabels().length) {
            this.selectedMenu = 0;
        }
    }

    private int menuLabelsLength() {
        return this.saveAvailable ? MENU_WITH_SAVE.length : MENU_WITHOUT_SAVE.length;
    }

    private void renderLogo0(Graphics2D graphics2D) {
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
        this.drawImageCentered(graphics2D, this.logo0);
    }

    private void renderCenteredLogo(Graphics2D graphics2D, BufferedImage bufferedImage, Color color) {
        graphics2D.setColor(color);
        graphics2D.fillRect(0, 0, 240, 320);
        this.drawImageCentered(graphics2D, bufferedImage);
    }

    private void renderMusicPrompt(Graphics2D graphics2D) {
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setFont(new Font("SansSerif", 0, 12));
        this.drawCenteredString(graphics2D, "B\u1ea1n c\u00f3 mu\u1ed1n b\u1eadt nh\u1ea1c kh\u00f4ng?", 148, Color.WHITE);
        this.drawCenteredString(graphics2D, "T\u1eaft nh\u1ea1c c\u00f3 th\u1ec3 t\u0103ng t\u1ed1c \u0111\u1ed9 ch\u01a1i", 172, new Color(0xFF6600));
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString("C\u00f3", 2, 318);
        this.drawRightString(graphics2D, "Kh\u00f4ng", 238, 318);
    }

    private void renderTitleMenu(Graphics2D graphics2D) {
        graphics2D.drawImage((Image)this.menuBackground, 0, 0, null);
        this.renderMenuParticles(graphics2D);
        String[] stringArray = this.menuLabels();
        String string = stringArray[Math.max(0, Math.min(this.selectedMenu, stringArray.length - 1))];
        graphics2D.setFont(new Font("SansSerif", 0, 12));
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        int n = (240 - fontMetrics.stringWidth(string)) / 2;
        int n2 = 300;
        Color color = new Color(MENU_OUTLINE_COLORS[this.colorTick]);
        graphics2D.setColor(color);
        graphics2D.drawString(string, n, n2 - 1);
        graphics2D.drawString(string, n, n2 + 1);
        graphics2D.drawString(string, n - 1, n2);
        graphics2D.drawString(string, n + 1, n2);
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString(string, n, n2);
    }

    private void renderTitlePanel(Graphics2D graphics2D) {
        graphics2D.drawImage((Image)this.menuBackground, 0, 0, null);
        this.renderMenuParticles(graphics2D);
        this.titlePanel.render(graphics2D);
    }

    private void renderTitleInfo(Graphics2D graphics2D, String string, String string2, String string3, String string4) {
        graphics2D.drawImage((Image)this.menuBackground, 0, 0, null);
        this.renderMenuParticles(graphics2D);
        graphics2D.setFont(new Font("SansSerif", 0, 12));
        this.drawPanelBox(graphics2D, 24, 86, 192, 128);
        this.drawCenteredString(graphics2D, string, 112, Color.WHITE);
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString(string2, 40, 140);
        graphics2D.drawString(string3, 40, 160);
        graphics2D.drawString(string4, 40, 180);
        this.drawRightString(graphics2D, "Quay l\u1ea1i", 238, 318);
    }

    private void renderSkipIntroPrompt(Graphics2D graphics2D) {
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setFont(new Font("SansSerif", 0, 12));
        this.drawCenteredString(graphics2D, "B\u1ecf qua \u0111o\u1ea1n gi\u1edbi thi\u1ec7u?", 148, Color.WHITE);
        this.drawCenteredString(graphics2D, "Nh\u1ea3y t\u1edbi m\u01b0\u1eddi n\u0103m sau", 172, new Color(0xFFDD66));
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString("C\u00f3", 2, 318);
        this.drawRightString(graphics2D, "Kh\u00f4ng", 238, 318);
    }

    private void renderNewGameOverwritePrompt(Graphics2D graphics2D) {
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setFont(new Font("SansSerif", 0, 12));
        this.drawCenteredString(graphics2D, "Ch\u01a1i m\u1edbi s\u1ebd x\u00f3a d\u1eef li\u1ec7u c\u0169.", 140, Color.WHITE);
        this.drawCenteredString(graphics2D, "B\u1ea1n c\u00f3 ch\u1eafc mu\u1ed1n ti\u1ebfp t\u1ee5c?", 160, new Color(0xFFDD66));
        if (this.newGameDeleteFailed) {
            this.drawCenteredString(graphics2D, "Kh\u00f4ng th\u1ec3 x\u00f3a b\u1ea3n l\u01b0u. H\u00e3y th\u1eed l\u1ea1i.", 184, new Color(0xFF6666));
        }
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawString("X\u00f3a", 2, 318);
        this.drawRightString(graphics2D, "H\u1ee7y", 238, 318);
    }

    private void renderMenuParticles(Graphics2D graphics2D) {
        if (this.particleImage == null || this.menuParticlesPaused) {
            return;
        }
        for (int i = 0; i < 10; ++i) {
            int n = this.menuParticles[i][2];
            int n2 = n << 2;
            int n3 = PARTICLE_RECTS[n2];
            int n4 = PARTICLE_RECTS[n2 + 1];
            int n5 = PARTICLE_RECTS[n2 + 2];
            int n6 = PARTICLE_RECTS[n2 + 3];
            int n7 = this.menuParticles[i][0];
            int n8 = this.menuParticles[i][1];
            graphics2D.drawImage(this.particleImage, n7, n8, n7 + n5, n8 + n6, n3, n4, n3 + n5, n4 + n6, null);
        }
    }

    private void tickTitleMenuAnimation() {
        int n;
        ++this.colorTick;
        if (this.colorTick >= MENU_OUTLINE_COLORS.length) {
            this.colorTick = 0;
        }
        if (this.menuParticlesPaused) {
            ++this.menuParticlePauseTicks;
            if (this.menuParticlePauseTicks >= 100) {
                this.resetMenuParticles();
            }
            return;
        }
        if (this.particleImage == null) {
            return;
        }
        for (n = 0; n < 10; ++n) {
            int[] nArray = this.menuParticles[n];
            nArray[0] = nArray[0] + this.menuParticles[n][3];
            int[] nArray2 = this.menuParticles[n];
            nArray2[1] = nArray2[1] - this.menuParticles[n][4];
            if (this.menuParticles[n][0] <= 240 && this.menuParticles[n][1] >= 0) continue;
            int n2 = n;
            this.particleFinished[n2] = this.particleFinished[n2] + 1;
        }
        for (n = 0; n < 10; ++n) {
            if (this.particleFinished[n] > 0) continue;
            return;
        }
        this.menuParticlesPaused = true;
    }

    private void resetMenuParticles() {
        for (int i = 0; i < 10; ++i) {
            this.menuParticles[i][0] = -this.randomLessThan(30);
            this.menuParticles[i][1] = 320 + this.randomLessThan(30);
            this.menuParticles[i][2] = this.randomLessThan(2);
            this.menuParticles[i][3] = this.randomBetweenInclusive(1, 5);
            this.menuParticles[i][4] = this.randomBetweenInclusive(3, 5);
            this.particleFinished[i] = 0;
        }
        this.menuParticlePauseTicks = 0;
        this.menuParticlesPaused = false;
    }

    private int randomLessThan(int n) {
        return (this.random.nextInt() >>> 1) % n;
    }

    private int randomBetweenInclusive(int n, int n2) {
        return (this.random.nextInt() >>> 1) % (n2 - n + 1) + n;
    }

    private boolean clickedSelectedMenu(InputSnapshot inputSnapshot) {
        return inputSnapshot.pointerPressed() && inputSnapshot.pointerPressX() > 80 && inputSnapshot.pointerPressX() < 160 && inputSnapshot.pointerPressY() >= 278 && inputSnapshot.pointerPressY() <= 320;
    }

    private boolean clickedPreviousMenu(InputSnapshot inputSnapshot) {
        return inputSnapshot.pointerPressed() && inputSnapshot.pointerPressX() >= 0 && inputSnapshot.pointerPressX() <= 80 && inputSnapshot.pointerPressY() >= 278 && inputSnapshot.pointerPressY() <= 320;
    }

    private boolean clickedNextMenu(InputSnapshot inputSnapshot) {
        return inputSnapshot.pointerPressed() && inputSnapshot.pointerPressX() >= 160 && inputSnapshot.pointerPressX() < 240 && inputSnapshot.pointerPressY() >= 278 && inputSnapshot.pointerPressY() <= 320;
    }

    private void drawImageCentered(Graphics2D graphics2D, BufferedImage bufferedImage) {
        graphics2D.drawImage((Image)bufferedImage, (240 - bufferedImage.getWidth()) / 2, (320 - bufferedImage.getHeight()) / 2, null);
    }

    private void drawCenteredString(Graphics2D graphics2D, String string, int n, Color color) {
        graphics2D.setColor(color);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        graphics2D.drawString(string, (240 - fontMetrics.stringWidth(string)) / 2, n);
    }

    private void drawRightString(Graphics2D graphics2D, String string, int n, int n2) {
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        graphics2D.drawString(string, n - fontMetrics.stringWidth(string), n2);
    }

    private void drawPanelBox(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        graphics2D.setColor(new Color(0, 0, 0, 170));
        graphics2D.fillRoundRect(n, n2, n3, n4, 12, 12);
        graphics2D.setColor(new Color(5160168));
        graphics2D.drawRoundRect(n, n2, n3, n4, 12, 12);
    }

    private void switchPhase(Phase phase) {
        this.phase = phase;
        this.phaseTicks = 0;
    }

    private static enum Phase {
        LOGO_0,
        CWA_LOGO,
        MUSIC_PROMPT,
        TITLE_MENU,
        TITLE_OPTIONS,
        TITLE_HELP,
        TITLE_ABOUT,
        NEW_GAME_OVERWRITE_PROMPT,
        SKIP_INTRO_PROMPT;

    }
}

