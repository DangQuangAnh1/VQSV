/*
 * Decompiled with CFR 0.152.
 */
package vqsv.state;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import vqsv.cutscene.TextCutsceneRenderer;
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
import vqsv.state.GameState;
import vqsv.state.GameStateMachine;

public final class IntroCutsceneState
implements GameState {
    private static final String OPENING_TEXT = "#FFFFFF Nghe \u0111\u1ed3n Thi\u00ean \u0110\u1ecba chi s\u01a1, v\u1ea1n n\u0103m v\u1ec1 tr\u01b0\u1edbc c\u00f3 hai v\u1ecb th\u1ea7n, m\u1ed9t ng\u01b0\u1eddi duy tr\u00ec tr\u1eadt t\u1ef1, m\u1ed9t ng\u01b0\u1eddi cai qu\u1ea3n th\u1ebf gi\u1edbi h\u1ed7n lo\u1ea1n, ki\u1ec1m ch\u1ebf l\u1eabn nhau, duy tr\u00ec c\u00e2n b\u1eb1ng c\u1ee7a th\u1ebf gi\u1edbi.";
    private static final String WHITE_DRAGON_TEXT = "#FFFFFF Vi B\u1ea1ch Long, v\u1ecb th\u1ea7n \u0111\u1ee9ng \u0111\u1ea7u Thi\u00ean Gi\u1edbi ph\u1ee5 tr\u00e1ch cai qu\u1ea3n tr\u1eadt t\u1ef1. Ba v\u1ecb th\u1ee7 h\u1ed9 th\u00e1nh th\u00fa l\u1ea7n l\u01b0\u1ee3t l\u00e0 L\u00f4i K\u1ef3 L\u00e2n, Tinh V\u00e2n H\u1ea1c c\u00f9ng Minh V\u01b0\u01a1ng Long.";
    private final TextCutsceneRenderer textRenderer;
    private final WorldRenderer worldRenderer;
    private Phase phase = Phase.OPENING_TEXT;

    public IntroCutsceneState(AssetPaths assetPaths) {
        BitmapFont bitmapFont = BitmapFont.load(assetPaths);
        this.textRenderer = new TextCutsceneRenderer(bitmapFont);
        this.worldRenderer = IntroCutsceneState.createWorldPreview(assetPaths);
        this.startOpeningText();
    }

    @Override
    public void tick(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        long l = System.currentTimeMillis();
        this.textRenderer.tick(l);
        if (this.phase == Phase.UPPER_SCENE) {
            this.worldRenderer.tick();
        }
        if (this.phase == Phase.OPENING_TEXT && inputSnapshot.confirmPressed() && this.textRenderer.canConfirm()) {
            this.textRenderer.acknowledge();
            this.startUpperSceneText();
        }
    }

    @Override
    public void render(Graphics2D graphics2D) {
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
        if (this.phase == Phase.UPPER_SCENE) {
            this.renderUpperScene(graphics2D);
        }
        this.textRenderer.render(graphics2D);
    }

    private void startOpeningText() {
        this.phase = Phase.OPENING_TEXT;
        this.textRenderer.setPosition(30, 90);
        this.textRenderer.setMode0(OPENING_TEXT, 0);
        this.textRenderer.setWaitForConfirm(true);
    }

    private void startUpperSceneText() {
        this.phase = Phase.UPPER_SCENE;
        this.textRenderer.setPosition(10, 270);
        this.textRenderer.setMode0(WHITE_DRAGON_TEXT, 0);
        this.textRenderer.setBox(220, 50);
    }

    private void renderUpperScene(Graphics2D graphics2D) {
        Shape shape = graphics2D.getClip();
        graphics2D.setClip(0, 0, 240, 270);
        try {
            this.worldRenderer.render(graphics2D);
        }
        finally {
            graphics2D.setClip(shape);
        }
        graphics2D.setColor(new Color(0x202020));
        graphics2D.drawLine(0, 269, 240, 269);
    }

    private static WorldRenderer createWorldPreview(AssetPaths assetPaths) {
        MapModInfo mapModInfo = MapModInfo.load(assetPaths);
        GameMap gameMap = GameMap.load(assetPaths, 0);
        MapRenderer mapRenderer = new MapRenderer(gameMap, TileSet.load(assetPaths, mapModInfo, gameMap.modId()));
        mapRenderer.centerCameraOn(gameMap.widthPixels() / 2, gameMap.heightPixels() / 2);
        WorldRenderer worldRenderer = new WorldRenderer(mapRenderer);
        SpriteAnimator spriteAnimator = SpriteAnimator.load(assetPaths, 0, false);
        worldRenderer.add(new SpriteActor(spriteAnimator, 1, gameMap.widthPixels() - 142, gameMap.heightPixels() - 76, 0));
        return worldRenderer;
    }

    private static enum Phase {
        OPENING_TEXT,
        UPPER_SCENE;

    }
}

