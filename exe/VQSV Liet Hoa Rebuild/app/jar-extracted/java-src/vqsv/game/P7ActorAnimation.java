/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.render.SpriteAnimator;

final class P7ActorAnimation {
    private static final int[] SOURCE_AH_ACTOR_SPRITES = new int[]{262, 263, 264, 265, 266, 267, 268, 299, 300, 301, 304, 306, 307, 308, 309};
    final boolean playerSide;
    final int sourceEffectId;
    final int spriteId;
    final int state;
    private final SpriteAnimator anim;
    private boolean started;
    private boolean stopped;

    P7ActorAnimation(boolean bl, int n, int n2) {
        this.playerSide = bl;
        this.sourceEffectId = n;
        this.spriteId = P7ActorAnimation.spriteForSourceEffect(n);
        this.state = Math.max(0, n2);
        SpriteAnimator spriteAnimator = this.anim = this.spriteId >= 0 ? SpriteAnimator.load(this.spriteId) : null;
        if (this.anim != null) {
            this.anim.setState(this.state);
        }
    }

    void start() {
        this.started = true;
    }

    boolean started() {
        return this.started;
    }

    boolean stopped() {
        return this.stopped;
    }

    void stop() {
        this.stopped = true;
    }

    boolean frame(int n) {
        return this.started && !this.stopped && n >= 0 && this.cursor() == n;
    }

    boolean lastFrame() {
        return this.anim == null || this.anim.isOnLastFrame();
    }

    void tick() {
        if (this.started && !this.stopped && this.anim != null) {
            this.anim.tickHoldLast();
        }
    }

    int cursor() {
        return this.anim == null ? 0 : this.anim.cursor();
    }

    boolean complete() {
        return this.started && (this.anim == null || this.lastFrame());
    }

    private static int spriteForSourceEffect(int n) {
        int n2 = n - 20;
        if (n2 < 0 || n2 >= SOURCE_AH_ACTOR_SPRITES.length) {
            return -1;
        }
        return SOURCE_AH_ACTOR_SPRITES[n2];
    }
}

