/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import vqsv.fashion.SourceFashionRecord;
import vqsv.render.SpriteAnimator;

final class Actor {
    SpriteAnimator anim;
    private SpriteAnimator collisionAnim;
    private SpriteAnimator fashionAnim;
    final int spriteIndex;
    int visualSpriteIndex;
    final int variant;
    final int layer;
    int x;
    int y;
    int direction;
    boolean visible;
    int sourceKind = -1;
    int sourceActorType = -1;
    int sourceMarkerAnimation;
    SpriteAnimator sourceMarker;
    SpriteAnimator sourceObstacleMarker;
    int sourceObstacleMarkerOffsetY = 30;
    boolean sourceObstacleCleared;
    boolean cycleComplete;
    int appliedMode = Integer.MIN_VALUE;
    int appliedDirection = Integer.MIN_VALUE;
    int sourceLaserPulse;
    String effectiveFashionKey;
    boolean fullSkinProjection;
    private SourceFashionRecord.SourceKind fashionSourceKind;
    private int sourceRenderOrientation = -1;

    Actor(int n, int n2, int n3, int n4, int n5) {
        this(n, n2, n3, n4, n5, 0, 1);
    }

    Actor(int n, int n2, int n3, int n4, int n5, int n6) {
        this(n, n2, n3, n4, n5, n6, 1);
    }

    Actor(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        this.spriteIndex = n2;
        this.visualSpriteIndex = n2;
        this.collisionAnim = this.anim = SpriteAnimator.load(n2);
        this.variant = n6;
        this.layer = n7;
        this.x = n4;
        this.y = n5;
        this.direction = n3;
        if (n6 == 1 || n6 == 18) {
            this.applyMode(0);
        } else {
            this.anim.setState(n3);
        }
    }

    void tick() {
        if (this.visible) {
            if (this.anim.tick()) {
                this.cycleComplete = true;
            }
            if (this.collisionAnim != this.anim) {
                this.collisionAnim.tick();
            }
            if (this.sourceMarker != null) {
                this.sourceMarker.tick();
            }
            if (this.sourceObstacleMarker != null) {
                this.sourceObstacleMarker.tick();
            }
            if (this.sourceKind == 0 && this.variant == 14) {
                this.sourceLaserPulse = this.sourceLaserPulse < 4 ? this.sourceLaserPulse + 1 : 0;
            }
        }
    }

    void setSourceMarkerAnimation(int n) {
        this.sourceMarkerAnimation = n;
        SpriteAnimator spriteAnimator = this.sourceMarker = n == 0 ? null : SpriteAnimator.load(259);
        if (this.sourceMarker != null) {
            this.sourceMarker.setState(n);
        }
    }

    void setSourceObstacleMarker(boolean bl) {
        this.setSourceObstacleMarker(bl, 30);
    }

    void setSourceObstacleMarker(boolean bl, int n) {
        if (!bl) {
            this.sourceObstacleMarker = null;
            return;
        }
        this.sourceObstacleMarkerOffsetY = Math.max(0, n);
        if (this.sourceObstacleMarker == null) {
            this.sourceObstacleMarker = SpriteAnimator.load(259);
            this.sourceObstacleMarker.setState(7);
        }
    }

    void setState(int n) {
        this.anim.setState(n);
    }

    void setSourceRenderOrientation(int n) {
        this.sourceRenderOrientation = Math.max(0, Math.min(3, n));
    }

    void restoreSourcePresentationAfterSave() {
        this.appliedMode = Integer.MIN_VALUE;
        this.appliedDirection = Integer.MIN_VALUE;
        if (this.variant == 0) {
            this.setState(this.direction);
        } else {
            this.applyMode(0);
        }
    }

    void setVisualSpriteIndex(int n) {
        if (this.visualSpriteIndex == n && this.effectiveFashionKey == null) {
            return;
        }
        int n2 = this.appliedMode == Integer.MIN_VALUE ? 0 : this.appliedMode;
        this.visualSpriteIndex = n;
        this.collisionAnim = this.anim = SpriteAnimator.load(n);
        this.fashionAnim = null;
        this.effectiveFashionKey = null;
        this.fullSkinProjection = false;
        this.fashionSourceKind = null;
        this.appliedMode = Integer.MIN_VALUE;
        this.appliedDirection = Integer.MIN_VALUE;
        this.applyMode(n2);
    }

    void setFashionVisual(SourceFashionRecord sourceFashionRecord) {
        if (sourceFashionRecord.stableKey.equals(this.effectiveFashionKey)) {
            return;
        }
        int n = this.appliedMode == Integer.MIN_VALUE ? 0 : this.appliedMode;
        this.visualSpriteIndex = sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.CAU_VONG ? -1 : sourceFashionRecord.resourceId;
        this.fashionAnim = SpriteAnimator.loadFashion(sourceFashionRecord);
        this.collisionAnim = SpriteAnimator.load(this.spriteIndex);
        this.anim = this.fashionAnim;
        this.effectiveFashionKey = sourceFashionRecord.stableKey;
        this.fullSkinProjection = true;
        this.fashionSourceKind = sourceFashionRecord.sourceKind;
        this.appliedMode = Integer.MIN_VALUE;
        this.appliedDirection = Integer.MIN_VALUE;
        this.applyMode(n);
    }

    void applyMode(int n) {
        if (this.appliedMode == n && this.appliedDirection == this.direction) {
            return;
        }
        this.appliedMode = n;
        this.appliedDirection = this.direction;
        this.cycleComplete = false;
        if (this.sourceKind == 3) {
            this.sourceObstacleCleared = n == 1;
            this.setState(n);
        } else if (this.fullSkinProjection) {
            int n2 = this.direction == 3 ? 1 : this.direction;
            int n3 = Actor.canonicalDirectionalState(n, n2);
            if (n3 >= 0) {
                this.collisionAnim.setState(n3);
            }
            if (n == 6 || n == 9) {
                this.anim = this.collisionAnim;
            } else {
                this.anim = this.fashionAnim;
                int n4 = this.fashionDirectionalState(this.direction);
                this.setState(n == 3 || n == 7 ? 3 + n4 : n4);
            }
        } else if (this.variant == 1 || this.variant == 18) {
            int n5 = this.direction == 3 ? 1 : this.direction;
            int n6 = Actor.canonicalDirectionalState(n, n5);
            if (n6 >= 0) {
                this.setState(n6);
            }
        } else {
            this.setState(n);
        }
    }

    private static int canonicalDirectionalState(int n, int n2) {
        if (n == 7) {
            return 3 + n2;
        }
        int n3 = n / 3;
        if (n3 >= 0 && n3 <= 3) {
            return n3 * 3 + n2;
        }
        return -1;
    }

    private int fashionDirectionalState(int n) {
        if (this.fashionSourceKind == SourceFashionRecord.SourceKind.CAU_VONG) {
            if (n == 0) {
                return 0;
            }
            if (n == 2) {
                return 1;
            }
            return 2;
        }
        return n == 3 ? 1 : n;
    }

    boolean consumeCycleComplete() {
        boolean bl = this.cycleComplete;
        this.cycleComplete = false;
        return bl;
    }

    void step(int n) {
        int n2 = Math.max(1, Math.abs(n));
        switch (this.direction) {
            case 0: {
                this.y += n2;
                break;
            }
            case 1: {
                this.x += n2;
                break;
            }
            case 2: {
                this.y -= n2;
                break;
            }
            case 3: {
                this.x -= n2;
                break;
            }
        }
    }

    void render(Graphics2D graphics2D, int n, int n2) {
        this.render(graphics2D, n, n2, 255);
    }

    void render(Graphics2D graphics2D, int n, int n2, int n3) {
        int n4 = Math.max(0, Math.min(255, n3));
        if (n4 == 0) {
            return;
        }
        int n5 = this.renderTransform();
        if (n4 >= 255) {
            this.anim.draw(graphics2D, this.x - n, this.y - n2, n5);
            return;
        }
        Composite composite = graphics2D.getComposite();
        graphics2D.setComposite(AlphaComposite.getInstance(3, (float)n4 / 255.0f));
        this.anim.draw(graphics2D, this.x - n, this.y - n2, n5);
        graphics2D.setComposite(composite);
    }

    int renderTransform() {
        int n;
        int n2 = n = this.sourceRenderOrientation >= 0 ? this.sourceRenderOrientation : this.direction;
        if (this.fashionSourceKind == SourceFashionRecord.SourceKind.CAU_VONG && this.anim == this.fashionAnim) {
            return n == 1 ? 1 : 0;
        }
        return n == 3 ? 1 : 0;
    }

    void renderSourceMarker(Graphics2D graphics2D, int n, int n2) {
        if (this.visible && this.sourceMarker != null) {
            this.sourceMarker.draw(graphics2D, this.x - n, this.y - n2 - 40, 0);
        }
        if (this.visible && this.sourceObstacleMarker != null) {
            this.sourceObstacleMarker.draw(graphics2D, this.x - n, this.y - n2 - this.sourceObstacleMarkerOffsetY, 0);
        }
    }

    short[] collisionMask() {
        return this.collisionAnim.currentCollisionMask();
    }

    short[] hitMask() {
        return this.collisionAnim.currentHitMask();
    }
}

