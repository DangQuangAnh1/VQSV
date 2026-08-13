/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.Graphics2D;

public interface WorldRenderable {
    public int group();

    public int worldY();

    public boolean visible();

    public void tick();

    public void render(Graphics2D var1, int var2, int var3);
}

