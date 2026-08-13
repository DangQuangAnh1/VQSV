/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import vqsv.core.GameConfig;
import vqsv.game.Blocking;
import vqsv.game.Room0PostGroup6FreeWorld;
import vqsv.game.Scene2Room1FreeWorld;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneView;
import vqsv.render.GameMap;
import vqsv.render.MapModInfo;
import vqsv.render.MapRenderer;
import vqsv.render.SpriteAnimator;
import vqsv.render.TileSet;
import vqsv.resource.AssetPaths;
import vqsv.world.WorldResumeMode;

final class VqsvWharfTravelRuntime
implements Blocking {
    private static final int SOURCE_MAP = 101;
    private static final int SOURCE_SPRITE = 343;
    private static final int SOURCE_STEP = 5;
    private static final int SOURCE_BAR_TICKS = 5;
    private static final int SOURCE_BAR_SIZE = 30;
    private final int gateScene;
    private final int gateRoom;
    private final int gateGroup;
    private final int targetScene;
    private final int targetRoom;
    private final int targetX;
    private final int targetY;
    private final int direction;
    private final int boatMode;
    private final String label;
    private final MapRenderer ocean;
    private final SpriteAnimator boat;
    private BufferedImage departureFrame;
    private int phase;
    private int boatY;

    VqsvWharfTravelRuntime(int[] nArray, String string) {
        if (nArray == null || nArray.length != 9) {
            throw new IllegalArgumentException("Source wharf route must contain nine values");
        }
        this.gateScene = nArray[0];
        this.gateRoom = nArray[1];
        this.gateGroup = nArray[2];
        this.targetScene = nArray[3];
        this.targetRoom = nArray[4];
        this.targetX = nArray[5];
        this.targetY = nArray[6];
        this.direction = nArray[7];
        this.boatMode = nArray[8];
        this.label = string;
        if (this.boatMode != 0 && this.boatMode != 2) {
            throw new IllegalArgumentException("Source wharf boat mode must be 0 or 2");
        }
        this.ocean = VqsvWharfTravelRuntime.loadOcean();
        this.boat = SpriteAnimator.load(343);
        this.boat.setAnimation((byte)this.boatMode, (byte)-1, true);
        this.boatY = this.boatMode == 0 ? 10 : 310;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        scene.stopPlayerForSourceEvent();
        switch (this.phase) {
            case 0: {
                this.departureFrame = VqsvSceneView.captureBattleBackground(scene);
                scene.effect.startFade(2, 0);
                this.phase = 1;
                scene.session.story.trace().add("PORTED source wharf state29 fade-out destination=[" + this.targetScene + "," + this.targetRoom + "]");
                return false;
            }
            case 1: {
                if (!scene.effect.doneOverlay(null)) {
                    return false;
                }
                scene.effect.clearOverlay();
                scene.effect.startBars(13, 5, 1, 240, 30, 30);
                this.phase = 2;
                scene.session.story.trace().add("PORTED source wharf game.f state23 enter map=101 sprite=343 boatMode=" + this.boatMode);
                return false;
            }
            case 2: {
                if (!scene.effect.doneBars(null)) {
                    return false;
                }
                this.phase = 3;
                return false;
            }
            case 3: {
                this.boat.tick();
                this.boatY += this.boatMode == 0 ? 5 : -5;
                if (this.boatMode == 0 ? this.boatY <= 320 : this.boatY >= 0) {
                    return false;
                }
                this.land(scene);
                scene.effect.startBars(12, 5, 1, 240, 30, 30);
                this.phase = 4;
                return false;
            }
            case 4: {
                if (!scene.effect.doneBars(null)) {
                    return false;
                }
                this.installFreeWorldOwner(scene);
                scene.session.story.trace().add("PORTED source wharf game.f state23 complete label=" + this.label + " gate=[" + this.gateScene + "," + this.gateRoom + "," + this.gateGroup + "] destination=[" + this.targetScene + "," + this.targetRoom + ",-1] player=[" + this.targetX + "," + this.targetY + "] direction=" + this.direction + " boatMode=" + this.boatMode);
                return true;
            }
        }
        return true;
    }

    boolean renderExclusive(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        if (this.phase <= 1) {
            if (this.departureFrame != null) {
                graphics2D.drawImage((Image)this.departureFrame, 0, 0, null);
            } else {
                graphics2D.setColor(Color.BLACK);
                graphics2D.fillRect(0, 0, 240, 320);
            }
            scene.effect.renderOverlay(graphics2D);
            return true;
        }
        if (this.phase >= 4) {
            return false;
        }
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
        if (this.ocean != null) {
            this.ocean.renderLayer(graphics2D, 1);
            this.ocean.renderLayer(graphics2D, 2);
        }
        this.boat.draw(graphics2D, 120, this.boatY, 0);
        if (this.ocean != null) {
            this.ocean.renderLayer(graphics2D, 3);
        }
        scene.effect.renderOverlay(graphics2D);
        return true;
    }

    private void land(VqsvGameRuntime.Scene scene) {
        scene.prepareTransition(this.targetX, this.targetY, 240, 320, this.direction);
        scene.markWorldTransition(this.targetScene, this.targetRoom, -1);
        scene.loadWorldRoomWithoutMapLoading(this.targetScene, this.targetRoom, this.targetX, this.targetY);
        scene.setPlayerPositionApprox(this.targetX, this.targetY);
        scene.player.direction = this.direction;
        scene.player.applyMode(0);
        scene.player.visible = true;
        scene.sourceRefreshBqTaskMarkers();
    }

    private void installFreeWorldOwner(VqsvGameRuntime.Scene scene) {
        if (this.targetScene == 1) {
            scene.session.world.resumeMode = WorldResumeMode.POST_GROUP6_FREE_WORLD;
            scene.session.runtime.activity = new Room0PostGroup6FreeWorld();
        } else {
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.session.runtime.activity = new Scene2Room1FreeWorld();
        }
    }

    private static MapRenderer loadOcean() {
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            GameMap gameMap = GameMap.load(assetPaths, 101);
            MapModInfo mapModInfo = MapModInfo.load(assetPaths);
            return new MapRenderer(gameMap, TileSet.load(assetPaths, mapModInfo, gameMap.modId()));
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }
}

