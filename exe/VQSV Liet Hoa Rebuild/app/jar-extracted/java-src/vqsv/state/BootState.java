/*
 * Decompiled with CFR 0.152.
 */
package vqsv.state;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Optional;
import vqsv.input.InputSnapshot;
import vqsv.render.BitmapFont;
import vqsv.render.GameMap;
import vqsv.render.MapModInfo;
import vqsv.render.MapRenderer;
import vqsv.render.SpriteActor;
import vqsv.render.SpriteAnimator;
import vqsv.render.TileSet;
import vqsv.render.WorldRenderer;
import vqsv.resource.AssetPaths;
import vqsv.resource.ImageAssetInventory;
import vqsv.resource.ImageAssetReport;
import vqsv.resource.ImageLoader;
import vqsv.state.GameState;
import vqsv.state.GameStateMachine;

public final class BootState
implements GameState {
    private final AssetPaths assets;
    private final ImageAssetReport imageReport;
    private final BufferedImage sampleImage;
    private final BitmapFont bitmapFont;
    private final WorldRenderer worldRenderer;
    private int ticks;

    public BootState(AssetPaths assetPaths) {
        this.assets = assetPaths;
        this.imageReport = new ImageAssetInventory(assetPaths).scan();
        Optional<BufferedImage> optional = new ImageLoader(assetPaths).findDecodedImage(0);
        this.sampleImage = optional.orElse(null);
        this.bitmapFont = BitmapFont.load(assetPaths);
        SpriteAnimator spriteAnimator = SpriteAnimator.load(assetPaths, 0, false);
        MapModInfo mapModInfo = MapModInfo.load(assetPaths);
        GameMap gameMap = GameMap.load(assetPaths, 0);
        MapRenderer mapRenderer = new MapRenderer(gameMap, TileSet.load(assetPaths, mapModInfo, gameMap.modId()));
        mapRenderer.centerCameraOn(gameMap.widthPixels() / 2, gameMap.heightPixels() / 2);
        this.worldRenderer = new WorldRenderer(mapRenderer);
        this.worldRenderer.add(new SpriteActor(spriteAnimator, 1, gameMap.widthPixels() - 142, gameMap.heightPixels() - 76, 0));
    }

    @Override
    public void tick(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        ++this.ticks;
        this.worldRenderer.tick();
        if (inputSnapshot.confirmPressed()) {
            this.ticks = 0;
        }
    }

    @Override
    public void render(Graphics2D graphics2D) {
        this.worldRenderer.render(graphics2D);
        graphics2D.setColor(new Color(18, 20, 24, 210));
        graphics2D.fillRect(0, 0, 240, 236);
        graphics2D.setColor(new Color(236, 238, 240));
        graphics2D.setFont(new Font("SansSerif", 1, 14));
        graphics2D.drawString("VQSV Rebuild", 16, 34);
        graphics2D.setFont(new Font("Monospaced", 0, 10));
        graphics2D.setColor(new Color(180, 210, 160));
        graphics2D.drawString("Release runtime is alive.", 16, 58);
        graphics2D.setColor(this.assets.modulesRootExists() ? new Color(120, 220, 140) : new Color(240, 110, 100));
        graphics2D.drawString("modules: " + String.valueOf(this.assets.modulesRoot()), 16, 82);
        graphics2D.setColor(this.assets.hasUi("world.ui") ? new Color(120, 220, 140) : new Color(240, 110, 100));
        graphics2D.drawString("ui/world.ui: " + (this.assets.hasUi("world.ui") ? "found" : "missing"), 16, 106);
        graphics2D.setColor(this.assets.hasUi("dialog.ui") ? new Color(120, 220, 140) : new Color(240, 110, 100));
        graphics2D.drawString("font.bin: " + (this.assets.fontBin().toFile().isFile() ? "found" : "missing"), 16, 130);
        graphics2D.setColor(new Color(200, 200, 200));
        graphics2D.drawString("logical screen: 240x320", 16, 154);
        graphics2D.drawString("img decoded/orig: " + this.imageReport.decodedCount() + "/" + this.imageReport.originalCount(), 16, 178);
        graphics2D.drawString("press 0 / Enter / Space", 16, 202);
        graphics2D.drawString("ticks: " + this.ticks, 16, 226);
        if (this.sampleImage != null) {
            graphics2D.setColor(new Color(70, 76, 84));
            graphics2D.drawRect(15, 242, 50, 50);
            graphics2D.drawImage((Image)this.sampleImage, 16, 243, null);
            graphics2D.setColor(new Color(200, 200, 200));
            graphics2D.drawString("img_0 " + this.sampleImage.getWidth() + "x" + this.sampleImage.getHeight(), 72, 270);
        }
        graphics2D.setColor(Color.WHITE);
        this.bitmapFont.drawString(graphics2D, "Bitmap font OK 0123", 16, 306);
    }
}

