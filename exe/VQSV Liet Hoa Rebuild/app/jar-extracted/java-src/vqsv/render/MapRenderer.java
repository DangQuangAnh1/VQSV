/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import vqsv.render.GameMap;
import vqsv.render.MidpTransform;
import vqsv.render.TileSet;

public final class MapRenderer {
    private static final int[] TRANSFORM = new int[]{0, 5, 3, 6, 2, 4, 1, 7};
    private final GameMap map;
    private final TileSet tileSet;
    private final DenseLayerCache[] denseLayerCaches;
    private int cameraX;
    private int cameraY;

    public MapRenderer(GameMap gameMap, TileSet tileSet) {
        this.map = gameMap;
        this.tileSet = tileSet;
        this.denseLayerCaches = new DenseLayerCache[gameMap.layerCount()];
    }

    public void centerCameraOn(int n, int n2) {
        this.setCamera(n - 120, n2 - 160);
    }

    public void setCamera(int n, int n2) {
        int n3 = Math.max(0, this.map.widthPixels() - 240);
        int n4 = Math.max(0, this.map.heightPixels() - 320);
        this.cameraX = MapRenderer.clamp(n, 0, n3);
        this.cameraY = MapRenderer.clamp(n2, 0, n4);
    }

    public int cameraX() {
        return this.cameraX;
    }

    public int cameraY() {
        return this.cameraY;
    }

    public int mapWidthPixels() {
        return this.map.widthPixels();
    }

    public int mapHeightPixels() {
        return this.map.heightPixels();
    }

    public int terrainAtWorld(int n, int n2) {
        return this.map.terrainAtWorld(n, n2);
    }

    public int layerCount() {
        return this.map.layerCount();
    }

    public boolean hasLayer(int n) {
        return n >= 0 && n < this.map.layerCount();
    }

    public void render(Graphics2D graphics2D) {
        for (int i = 0; i < this.map.layerCount(); ++i) {
            this.renderLayer(graphics2D, i);
        }
    }

    public void renderLayer(Graphics2D graphics2D, int n) {
        if (!this.hasLayer(n)) {
            return;
        }
        int n2 = this.map.layerType(n);
        if (n2 == 0) {
            this.renderCachedDenseLayer(graphics2D, n);
        } else if (n2 == 1) {
            this.renderCachedDenseLayer(graphics2D, n);
        } else {
            this.renderSparseLayer(graphics2D, this.map.layer(n));
        }
    }

    public void renderLayerFull(Graphics2D graphics2D, int n) {
        if (!this.hasLayer(n)) {
            return;
        }
        int n2 = this.map.layerType(n);
        if (n2 == 0 || n2 == 1) {
            this.renderDenseLayer(graphics2D, n);
        } else {
            this.renderSparseLayer(graphics2D, this.map.layer(n));
        }
    }

    public void renderFull(Graphics2D graphics2D) {
        for (int i = 0; i < this.map.layerCount(); ++i) {
            this.renderLayerFull(graphics2D, i);
        }
    }

    public void invalidateCache() {
        for (DenseLayerCache denseLayerCache : this.denseLayerCaches) {
            if (denseLayerCache == null) continue;
            denseLayerCache.initialized = false;
        }
    }

    private void renderCachedDenseLayer(Graphics2D graphics2D, int n) {
        DenseLayerCache denseLayerCache = this.denseLayerCaches[n];
        if (denseLayerCache == null) {
            this.denseLayerCaches[n] = denseLayerCache = new DenseLayerCache();
        }
        if (!denseLayerCache.initialized) {
            MapRenderer.clear(denseLayerCache.graphics, 0, 0, 240, 320);
            this.renderDenseLayer(denseLayerCache.graphics, n);
            denseLayerCache.cameraX = this.cameraX;
            denseLayerCache.cameraY = this.cameraY;
            denseLayerCache.initialized = true;
        } else if (denseLayerCache.cameraX != this.cameraX || denseLayerCache.cameraY != this.cameraY) {
            int n2 = denseLayerCache.cameraX - this.cameraX;
            int n3 = denseLayerCache.cameraY - this.cameraY;
            if (Math.abs(n2) >= 240 || Math.abs(n3) >= 320) {
                MapRenderer.clear(denseLayerCache.graphics, 0, 0, 240, 320);
                this.renderDenseLayer(denseLayerCache.graphics, n);
            } else {
                Composite composite = denseLayerCache.graphics.getComposite();
                denseLayerCache.graphics.setComposite(AlphaComposite.Src);
                denseLayerCache.graphics.copyArea(0, 0, 240, 320, n2, n3);
                denseLayerCache.graphics.setComposite(composite);
                this.redrawExposedStrips(denseLayerCache.graphics, n, n2, n3);
            }
            denseLayerCache.cameraX = this.cameraX;
            denseLayerCache.cameraY = this.cameraY;
        }
        graphics2D.drawImage((Image)denseLayerCache.image, 0, 0, null);
    }

    private void redrawExposedStrips(Graphics2D graphics2D, int n, int n2, int n3) {
        if (n2 < 0) {
            this.redrawClipped(graphics2D, n, 240 + n2, 0, -n2, 320);
        } else if (n2 > 0) {
            this.redrawClipped(graphics2D, n, 0, 0, n2, 320);
        }
        if (n3 < 0) {
            this.redrawClipped(graphics2D, n, 0, 320 + n3, 240, -n3);
        } else if (n3 > 0) {
            this.redrawClipped(graphics2D, n, 0, 0, 240, n3);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void redrawClipped(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        if (n4 <= 0 || n5 <= 0) {
            return;
        }
        MapRenderer.clear(graphics2D, n2, n3, n4, n5);
        Shape shape = graphics2D.getClip();
        graphics2D.clip(new Rectangle(n2, n3, n4, n5));
        try {
            this.renderDenseLayer(graphics2D, n);
        }
        finally {
            graphics2D.setClip(shape);
        }
    }

    private void renderDenseLayer(Graphics2D graphics2D, int n) {
        short[][] sArray = this.map.layer(n);
        int n2 = this.map.layerType(n);
        int n3 = Math.max(0, this.cameraX / this.map.tileWidth());
        int n4 = Math.max(0, this.cameraY / this.map.tileHeight());
        int n5 = Math.min(this.map.widthTiles(), (this.cameraX + 240) / this.map.tileWidth() + 2);
        int n6 = Math.min(this.map.heightTiles(), (this.cameraY + 320) / this.map.tileHeight() + 2);
        for (int i = n3; i < n5; ++i) {
            for (int j = n4; j < n6; ++j) {
                int n7 = sArray[i][j];
                if (n7 == -1) continue;
                int n8 = n2 == 0 ? n7 : n7 & 0xFFF;
                int n9 = n2 == 0 ? 0 : (n7 & 0x7000) >> 12;
                this.drawTile(graphics2D, n8, n9, i * this.map.tileWidth() - this.cameraX, j * this.map.tileHeight() - this.cameraY);
            }
        }
    }

    private void renderSparseLayer(Graphics2D graphics2D, short[][] sArray) {
        for (short[] sArray2 : sArray) {
            short s = sArray2[0];
            short s2 = sArray2[1];
            short s3 = sArray2[2];
            short s4 = sArray2[3];
            short[] sArray3 = this.tileSet.rect(s);
            int n = s2 * this.map.tileWidth();
            int n2 = s3 * this.map.tileHeight();
            if (n + sArray3[3] < this.cameraX || n2 + sArray3[4] < this.cameraY || n > this.cameraX + 240 || n2 > this.cameraY + 320) continue;
            this.drawTile(graphics2D, s, s4, n - this.cameraX, n2 - this.cameraY);
        }
    }

    private void drawTile(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        short[] sArray = this.tileSet.rect(n);
        MidpTransform.drawRegion(graphics2D, this.tileSet.imageForRect(n), sArray[1], sArray[2], sArray[3], sArray[4], TRANSFORM[n2], n3, n4);
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static void clear(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        Composite composite = graphics2D.getComposite();
        graphics2D.setComposite(AlphaComposite.Clear);
        graphics2D.fillRect(n, n2, n3, n4);
        graphics2D.setComposite(composite);
    }

    private static final class DenseLayerCache {
        private final BufferedImage image = new BufferedImage(240, 320, 2);
        private final Graphics2D graphics = this.image.createGraphics();
        private boolean initialized;
        private int cameraX;
        private int cameraY;

        private DenseLayerCache() {
        }
    }
}

