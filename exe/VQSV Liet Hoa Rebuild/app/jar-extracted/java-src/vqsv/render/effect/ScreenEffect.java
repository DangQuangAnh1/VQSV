/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render.effect;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Random;
import javax.imageio.ImageIO;
import vqsv.core.GameConfig;
import vqsv.resource.AssetPaths;

public final class ScreenEffect {
    private static final int W = 240;
    private static final int H = 320;
    private static final int[][] EFFECT_SPEED = new int[][]{{1, 3}, {1, 4}, {2, 5}, {2, 6}};
    private static final int[] SOURCE_SHAKE_PATTERN_2 = new int[]{-5, 10, -5};
    private int overlayType = -1;
    private int solidColor;
    private int tick;
    private int flashLimit;
    private int flashMode;
    private int battleTransitionMode;
    private int battleTransitionProgress;
    private int barsMode;
    private int barsProgress;
    private int barsTotal;
    private int barsStep;
    private int barsWidth;
    private int barsTop;
    private int barsBottom;
    private boolean barsDone = true;
    private boolean overlayDone = true;
    private int circleMode;
    private int circleState;
    private int circleX;
    private int circleY;
    private int circleR;
    private int fadeColor;
    private int fadeAlpha;
    private int fadeType;
    private int pixelTransitionProgress;
    private int pixelTransitionPattern;
    private BufferedImage iconImage;
    private int iconX;
    private int iconY;
    private int iconAlpha;
    private int iconStep;
    private boolean iconBlackBackdrop;
    private final int[] circleColors = new int[]{0xFFFFFF, 9115396};
    private BufferedImage[] particleImages;
    private Particle[] particles = new Particle[0];
    private final Random random = new Random(7L);
    private int shakeMode;
    private int shakeIndex;
    private int shakeRepeats;
    private int shakeOffset;
    private boolean shakeDone = true;

    public void clearOverlay() {
        this.overlayType = -1;
        this.overlayDone = true;
    }

    public void startSolid(int n) {
        this.overlayType = 9;
        this.solidColor = n;
        this.overlayDone = false;
    }

    public void startFlash(int n, int n2) {
        this.overlayType = 10;
        this.tick = 0;
        this.flashLimit = n;
        this.flashMode = n2;
        this.overlayDone = false;
    }

    public void startBattleEntryTransition(int n) {
        this.overlayType = 106;
        this.tick = 0;
        this.battleTransitionMode = Math.max(0, Math.min(2, n));
        this.battleTransitionProgress = 0;
        this.overlayDone = false;
    }

    public void startFade(int n, int n2) {
        this.overlayType = n;
        this.fadeType = n;
        this.fadeColor = n2 & 0xFFFFFF;
        this.fadeAlpha = n == 1 ? 255 : 0;
        this.tick = 0;
        this.overlayDone = false;
    }

    public void startShake(int n, int n2, int n3) {
        if (n2 != 2) {
            throw new IllegalArgumentException("Unsupported source shake pattern: " + n2);
        }
        this.shakeMode = n;
        this.shakeIndex = 0;
        this.shakeRepeats = Math.max(1, n3);
        this.shakeOffset = SOURCE_SHAKE_PATTERN_2[0];
        this.shakeDone = false;
    }

    public boolean doneShake(Object object) {
        return this.shakeDone;
    }

    public int shakeX() {
        return !this.shakeDone && this.shakeMode == 0 ? this.shakeOffset : 0;
    }

    public int shakeY() {
        return !this.shakeDone && this.shakeMode != 0 ? this.shakeOffset : 0;
    }

    public void startPixelTransition(int n, int n2) {
        if (n != 19 && n != 20) {
            throw new IllegalArgumentException("Unsupported pixel transition type: " + n);
        }
        this.overlayType = n;
        this.solidColor = n2 & 0xFFFFFF;
        this.pixelTransitionProgress = 0;
        this.pixelTransitionPattern = this.random.nextInt(8);
        this.overlayDone = false;
    }

    public void startBars(int n, int n2, int n3, int n4, int n5, int n6) {
        this.barsMode = n;
        this.barsTotal = Math.max(1, n2);
        this.barsStep = n3;
        this.barsWidth = n4;
        this.barsTop = n5;
        this.barsBottom = n6;
        this.barsProgress = 0;
        this.barsDone = false;
    }

    public void startCircle(int n, int n2, int n3, int n4, int n5) {
        this.overlayType = 17;
        this.circleMode = n;
        this.circleState = n2;
        this.circleX = n3;
        this.circleY = n4;
        this.circleR = n5;
        this.tick = 0;
        this.overlayDone = false;
    }

    public void startIcon(String string, int n, int n2, int n3) {
        this.overlayType = 15;
        this.iconX = n;
        this.iconY = n2;
        this.iconBlackBackdrop = false;
        this.iconAlpha = 0;
        this.iconStep = Math.max(1, n3);
        try {
            Path path = AssetPaths.fromWorkingTree(GameConfig.defaultConfig()).texDecodedPng(string);
            this.iconImage = Files.isRegularFile(path, new LinkOption[0]) ? ImageIO.read(path.toFile()) : ImageIO.read(ScreenEffect.class.getResource("/tex/" + string + ".png"));
        }
        catch (IOException iOException) {
            this.iconImage = null;
        }
        this.overlayDone = false;
    }

    public void startStoryBackdrop(String string, int n, int n2, int n3) {
        this.startIcon(string, n, n2, n3);
        this.iconBlackBackdrop = true;
        if (this.iconImage != null) {
            this.iconX = n + this.iconImage.getWidth() / 2;
            this.iconY = n2 + this.iconImage.getHeight() / 2;
        }
    }

    public void startParticles(int n) {
        this.clearOverlay();
        try {
            this.particleImages = new BufferedImage[]{ImageIO.read(ScreenEffect.class.getResource("/tex/star0.png")), ImageIO.read(ScreenEffect.class.getResource("/tex/star1.png")), ImageIO.read(ScreenEffect.class.getResource("/tex/star2.png")), ImageIO.read(ScreenEffect.class.getResource("/tex/star3.png"))};
            this.particles = new Particle[n];
            for (int i = 0; i < n; ++i) {
                this.particles[i] = new Particle();
                this.resetParticle(this.particles[i]);
            }
        }
        catch (IOException iOException) {
            this.particles = new Particle[0];
        }
    }

    public void startFireParticles(int n) {
        this.clearOverlay();
        try {
            this.particleImages = new BufferedImage[]{ImageIO.read(ScreenEffect.class.getResource("/tex/fire0.png")), ImageIO.read(ScreenEffect.class.getResource("/tex/fire1.png")), ImageIO.read(ScreenEffect.class.getResource("/tex/fire2.png"))};
            this.particles = new Particle[n];
            for (int i = 0; i < n; ++i) {
                this.particles[i] = new Particle();
                this.resetParticle(this.particles[i]);
            }
        }
        catch (IOException iOException) {
            this.particles = new Particle[0];
        }
    }

    public void stopParticles() {
        this.particleImages = null;
        this.particles = new Particle[0];
    }

    public boolean doneBars(Object object) {
        return this.barsDone;
    }

    public boolean doneOverlay(Object object) {
        return this.overlayDone;
    }

    public void tick() {
        this.tickShake();
        if (!this.barsDone) {
            this.barsProgress += this.barsStep;
            if (this.barsProgress > this.barsTotal) {
                this.barsProgress = this.barsTotal;
                this.barsDone = true;
                if (this.barsMode == 12) {
                    this.barsMode = -1;
                }
            }
        }
        if (this.overlayType == 10) {
            ++this.tick;
            if (this.tick > this.flashLimit) {
                this.clearOverlay();
            }
        } else if (this.overlayType == 106) {
            ++this.tick;
            if (this.tick >= 10) {
                this.battleTransitionProgress += 15;
                if (this.battleTransitionProgress >= 240) {
                    this.overlayDone = true;
                }
            }
        } else if (this.overlayType == 1 || this.overlayType == 2) {
            ++this.tick;
            if (this.fadeType == 1) {
                this.fadeAlpha -= 17;
                if (this.fadeAlpha < 0) {
                    this.clearOverlay();
                }
            } else {
                this.fadeAlpha += 17;
                if (this.fadeAlpha > 255) {
                    this.fadeAlpha = 255;
                    this.overlayDone = true;
                }
            }
        } else if (this.overlayType == 19 || this.overlayType == 20) {
            this.pixelTransitionProgress += 2;
            if (this.pixelTransitionProgress > 40) {
                this.overlayDone = true;
                if (this.overlayType == 20) {
                    this.clearOverlay();
                }
            }
        } else if (this.overlayType == 17) {
            ++this.tick;
            if (this.circleState == 0) {
                int n = 240 - this.circleX;
                int n2 = 320 - this.circleY;
                if (n * n + n2 * n2 < this.circleR * this.circleR) {
                    this.overlayDone = true;
                }
                this.circleR += 10;
            } else if (this.circleState == 1) {
                this.circleR -= 10;
                if (this.circleR <= 0) {
                    this.clearOverlay();
                }
            } else if (this.tick <= 10) {
                this.circleR += 10;
            } else if (this.tick <= 20) {
                this.circleR -= 10;
            } else {
                this.clearOverlay();
            }
        } else if (this.overlayType == 15) {
            this.iconAlpha += this.iconStep;
            if (this.iconAlpha >= 255) {
                this.iconAlpha = 255;
                this.overlayDone = true;
            }
        }
        this.tickParticles();
    }

    private void tickShake() {
        if (this.shakeDone) {
            return;
        }
        ++this.shakeIndex;
        if (this.shakeIndex >= SOURCE_SHAKE_PATTERN_2.length) {
            this.shakeIndex = 0;
            --this.shakeRepeats;
            if (this.shakeRepeats <= 0) {
                this.shakeOffset = 0;
                this.shakeDone = true;
                return;
            }
        }
        this.shakeOffset = SOURCE_SHAKE_PATTERN_2[this.shakeIndex];
    }

    public void renderParticles(Graphics2D graphics2D) {
        if (this.particleImages == null) {
            return;
        }
        for (Particle particle : this.particles) {
            BufferedImage bufferedImage = this.particleImages[particle.img];
            if (bufferedImage == null) continue;
            graphics2D.drawImage((Image)bufferedImage, particle.x, particle.y, null);
        }
    }

    private void tickParticles() {
        if (this.particleImages == null) {
            return;
        }
        for (Particle particle : this.particles) {
            BufferedImage bufferedImage = this.particleImages[particle.img];
            if (bufferedImage == null) continue;
            particle.x -= particle.speed;
            particle.y -= particle.speed;
            if (particle.x >= -bufferedImage.getWidth() && particle.y >= -bufferedImage.getHeight()) continue;
            this.resetParticle(particle);
            particle.x = 240 + this.random.nextInt(80);
            particle.y = this.random.nextInt(320);
        }
    }

    public void renderOverlay(Graphics2D graphics2D) {
        int n;
        if (this.overlayType == 9) {
            graphics2D.setColor(new Color(this.solidColor));
            graphics2D.fillRect(0, 0, 240, 320);
        } else if (this.overlayType == 1 || this.overlayType == 2) {
            n = Math.max(0, Math.min(255, this.fadeAlpha));
            graphics2D.setColor(new Color(n << 24 | this.fadeColor, true));
            graphics2D.fillRect(0, 0, 240, 320);
        } else if (this.overlayType == 10) {
            if (this.tick <= this.flashLimit) {
                if (this.tick % 3 / (this.flashMode + 1) == 0) {
                    graphics2D.setColor(Color.WHITE);
                    graphics2D.fillRect(0, 0, 240, 320);
                } else if (this.tick % 3 / (this.flashMode + 1) == 1) {
                    graphics2D.setColor(Color.BLACK);
                    graphics2D.fillRect(0, 0, 240, 320);
                }
            }
        } else if (this.overlayType == 106) {
            this.renderBattleEntryTransition(graphics2D);
        } else if (this.overlayType == 19 || this.overlayType == 20) {
            this.renderPixelTransition(graphics2D);
        } else if (this.overlayType == 17) {
            graphics2D.setColor(new Color(this.circleColors[Math.max(0, Math.min(this.circleMode, 1))]));
            graphics2D.fillOval(this.circleX - this.circleR, this.circleY - this.circleR, this.circleR * 2, this.circleR * 2);
        } else if (this.overlayType == 15) {
            if (this.iconBlackBackdrop) {
                graphics2D.setColor(Color.BLACK);
                graphics2D.fillRect(0, 0, 240, 320);
            }
            if (this.iconImage != null) {
                Composite composite = graphics2D.getComposite();
                graphics2D.setComposite(AlphaComposite.getInstance(3, (float)this.iconAlpha / 255.0f));
                graphics2D.drawImage((Image)this.iconImage, this.iconX - this.iconImage.getWidth() / 2, this.iconY - this.iconImage.getHeight() / 2, null);
                graphics2D.setComposite(composite);
            }
        }
        if (this.barsMode == 12 || this.barsMode == 13) {
            graphics2D.setColor(Color.BLACK);
            if (this.barsMode == 13) {
                n = this.barsProgress * this.barsTop / this.barsTotal;
                int n2 = this.barsProgress * this.barsBottom / this.barsTotal;
                graphics2D.fillRect(0, 0, this.barsWidth, n);
                graphics2D.fillRect(0, 320 - n2, this.barsWidth, n2);
            } else {
                n = this.barsTop - this.barsProgress * this.barsTop / this.barsTotal;
                int n3 = this.barsBottom - this.barsProgress * this.barsBottom / this.barsTotal;
                graphics2D.fillRect(0, 0, this.barsWidth, n);
                graphics2D.fillRect(0, 320 - n3, this.barsWidth, n3);
            }
        }
    }

    private void renderBattleEntryTransition(Graphics2D graphics2D) {
        if (this.tick < 10) {
            if (this.tick % 3 == 1) {
                graphics2D.setColor(Color.WHITE);
                graphics2D.fillRect(0, 0, 240, 320);
            }
            return;
        }
        int n = Math.max(0, Math.min(240, this.battleTransitionProgress));
        graphics2D.setColor(Color.BLACK);
        if (this.battleTransitionMode == 0) {
            int n2;
            int n3;
            int n4 = 160;
            graphics2D.fillRect(0, 0, n, n4);
            for (n3 = 1; n3 < 6; ++n3) {
                n2 = Math.max(0, 15 - n3 * 3);
                graphics2D.fillRect(n + n3 * 15, 0, n2, n4);
            }
            graphics2D.fillRect(240 - n, n4, n, 320 - n4);
            for (n3 = 1; n3 < 6; ++n3) {
                n2 = Math.max(0, 15 - n3 * 3);
                graphics2D.fillRect(240 - n - n3 * 15, n4, n2, 320 - n4);
            }
        } else if (this.battleTransitionMode == 1) {
            boolean bl = false;
            for (int i = 0; i < 320; i += 10) {
                if (bl) {
                    graphics2D.fillRect(0, i, n, 10);
                } else {
                    graphics2D.fillRect(240 - n, i, n, 10);
                }
                bl = !bl;
            }
        } else {
            boolean bl = false;
            for (int i = 0; i < 240; i += 10) {
                if (bl) {
                    graphics2D.fillRect(i, 0, 10, n);
                } else {
                    graphics2D.fillRect(i, 320 - n, 10, n);
                }
                bl = !bl;
            }
        }
        if (this.overlayDone) {
            graphics2D.fillRect(0, 0, 240, 320);
        }
    }

    private void renderPixelTransition(Graphics2D graphics2D) {
        int n = 12;
        int n2 = 16;
        int n3 = this.overlayType == 19 ? -1 : 1;
        int n4 = this.overlayType == 19 ? 0 : 20;
        graphics2D.setColor(new Color(this.solidColor));
        for (int i = 0; i < n; ++i) {
            for (int j = 0; j < n2; ++j) {
                int n5 = Math.max(0, Math.min(20, n4 + (switch (this.pixelTransitionPattern) {
                    case 0 -> j - this.pixelTransitionProgress;
                    case 1 -> n2 - j - this.pixelTransitionProgress;
                    case 2 -> i - this.pixelTransitionProgress;
                    case 3 -> 8 - i - this.pixelTransitionProgress;
                    case 4 -> (i + j >> 1) - this.pixelTransitionProgress;
                    case 5 -> (8 - i + j >> 1) - this.pixelTransitionProgress;
                    case 6 -> (i + n2 - j >> 1) - this.pixelTransitionProgress;
                    default -> (8 - i + n2 - j >> 1) - this.pixelTransitionProgress;
                }) * n3));
                int n6 = 20 - n5 >> 1;
                graphics2D.fillRect(20 * i + n6, 20 * j + n6, n5, n5);
            }
        }
        if (this.overlayDone && this.overlayType == 19) {
            graphics2D.fillRect(0, 0, 240, 320);
        }
    }

    private void resetParticle(Particle particle) {
        int n = this.random.nextInt(100);
        particle.img = this.particleImages != null && this.particleImages.length == 3 ? (n < 20 ? 2 : (n < 55 ? 1 : 0)) : (n < 3 ? 3 : (n < 15 ? 2 : (n < 50 ? 1 : 0)));
        particle.x = this.random.nextInt(240);
        particle.y = this.random.nextInt(320);
        particle.speed = this.random.nextInt(EFFECT_SPEED[particle.img][1] - EFFECT_SPEED[particle.img][0]) + EFFECT_SPEED[particle.img][0];
    }

    private static final class Particle {
        int img;
        int x;
        int y;
        int speed;

        private Particle() {
        }
    }
}

