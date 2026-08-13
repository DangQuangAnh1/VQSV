/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.Graphics2D;
import vqsv.render.SpriteAnimator;
import vqsv.render.WorldRenderable;

public final class SpriteActor
implements WorldRenderable {
    private final SpriteAnimator sprite;
    private final int group;
    private final int worldX;
    private final int worldY;
    private final byte direction;
    private boolean visible = true;

    public SpriteActor(SpriteAnimator spriteAnimator, int n, int n2, int n3, byte by) {
        this.sprite = spriteAnimator;
        this.group = n;
        this.worldX = n2;
        this.worldY = n3;
        this.direction = by;
    }

    @Override
    public int group() {
        return this.group;
    }

    @Override
    public int worldY() {
        return this.worldY;
    }

    @Override
    public boolean visible() {
        return this.visible;
    }

    public void setVisible(boolean bl) {
        this.visible = bl;
    }

    @Override
    public void tick() {
        this.sprite.tick();
    }

    @Override
    public void render(Graphics2D graphics2D, int n, int n2) {
        this.sprite.draw(graphics2D, this.worldX - n, this.worldY - n2, this.direction);
    }
}

