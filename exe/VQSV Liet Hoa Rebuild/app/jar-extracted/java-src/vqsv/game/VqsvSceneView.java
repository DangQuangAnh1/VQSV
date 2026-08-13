/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import vqsv.game.Actor;
import vqsv.game.NguyenMocC4RaceRuntime;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.TempSprite;
import vqsv.game.VqsvBattleRenderer;
import vqsv.game.VqsvChoiceUiView;
import vqsv.game.VqsvDarkRoomPresentation;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvQuestMarkerRuntime;
import vqsv.game.VqsvSourceLaserRuntime;
import vqsv.game.VqsvTalkPromptRuntime;
import vqsv.game.VqsvWharfTravelRuntime;
import vqsv.quest.QuestMarker;
import vqsv.render.SpriteAnimator;
import vqsv.render.UnifiedItemIconRenderer;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.TextBox;
import vqsv.ui.text.TextBoxRenderer;
import vqsv.world.WorldTalkPromptEngine;

final class VqsvSceneView {
    private static final int AVOID_MONSTER_PLAYER_ALPHA = 64;
    private static final SpriteAnimator PLAYER_SHADOW = SpriteAnimator.load(337);

    private VqsvSceneView() {
    }

    static void render(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        if (scene.sourceMapLoading.active()) {
            scene.sourceMapLoading.render(scene, graphics2D);
            return;
        }
        if (scene.session.runtime.activity instanceof VqsvWharfTravelRuntime && ((VqsvWharfTravelRuntime)scene.session.runtime.activity).renderExclusive(scene, graphics2D)) {
            return;
        }
        AffineTransform affineTransform = graphics2D.getTransform();
        graphics2D.translate(scene.effect.shakeX(), scene.effect.shakeY());
        VqsvSceneView.renderWorld(scene, graphics2D, true, true, true, false);
        NguyenMocC4RaceRuntime.renderOverlay(scene, graphics2D);
        VqsvDarkRoomPresentation.render(scene, graphics2D);
        graphics2D.setTransform(affineTransform);
        VqsvBattleRenderer.render(scene, graphics2D);
        scene.effect.renderOverlay(graphics2D);
        if (scene.session.runtime.battleOverlayTicks <= 0 && !((VqsvPanelRuntime)scene.session.runtime.ui).visible && !scene.sourceReleaseConfirmVisible) {
            scene.worldUi.render(graphics2D, scene.font, scene.session.world.useMap, scene.session.runtime.speedX2);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.worldPetstateVisible) {
            VqsvBattleRenderer.renderPetStateOverlay(graphics2D, scene.font, scene, false);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.sourcePetSettingVisible) {
            VqsvSceneView.renderSourcePetSetting(scene, graphics2D);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.sourceSkillVisible) {
            VqsvSceneView.renderSourceSkillUi(scene, graphics2D);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.sourceItemChoiceVisible) {
            VqsvSceneView.renderSourceItemChoiceUi(scene, graphics2D);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.sourceEquipmentChoiceVisible) {
            VqsvSceneView.renderSourceChoiceUi(scene, graphics2D, scene.sourceEquipmentChoiceView());
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.sourceReleaseConfirmVisible) {
            VqsvSceneView.renderSourceReleaseConfirm(scene, graphics2D);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.qualityUpgradeVisible) {
            VqsvBattleRenderer.renderQualityUpgradeOverlay(graphics2D, scene.font, scene);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && scene.sourceEvolveVisible) {
            VqsvBattleRenderer.renderEvolutionOverlay(graphics2D, scene.font, scene);
        }
        if (scene.session.runtime.battleOverlayTicks <= 0 && ((VqsvPanelRuntime)scene.session.runtime.ui).visible) {
            ((VqsvPanelRuntime)scene.session.runtime.ui).render(graphics2D, scene.font, scene);
        }
        if (scene.text != null) {
            TextBoxRenderer.render(scene.text, graphics2D, scene.font);
        }
        if (scene.choice != null) {
            scene.choice.render(graphics2D, scene.font);
        }
        if (scene.savePromptVisible) {
            VqsvSceneView.renderSavePrompt(scene, graphics2D);
        }
    }

    static BufferedImage captureBattleBackground(VqsvGameRuntime.Scene scene) {
        BufferedImage bufferedImage = new BufferedImage(240, 320, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        VqsvSceneView.renderWorld(scene, graphics2D, false, false, false, true);
        VqsvDarkRoomPresentation.render(scene, graphics2D);
        graphics2D.dispose();
        return bufferedImage;
    }

    private static void renderWorld(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        Color color = NguyenMocRoutePresentationPolicy.background(scene);
        graphics2D.setColor(scene.session.world.useMap ? (color == null ? Color.BLACK : color) : new Color(8, 16, 80));
        graphics2D.fillRect(0, 0, 240, 320);
        if (scene.session.world.useMap) {
            VqsvSceneView.renderSourceBackPic(scene, graphics2D);
            VqsvSceneView.renderMapLayer(scene, graphics2D, 1);
            VqsvSceneView.renderMapLayer(scene, graphics2D, 2);
        }
        if (bl3 || bl4) {
            if (bl3) {
                VqsvSceneView.renderActorLayer(scene, graphics2D, 2, false, false);
                VqsvSceneView.renderActorAndPlayerLayer(scene, graphics2D);
            } else {
                VqsvSceneView.renderActorLayer(scene, graphics2D, 1, true, true);
                VqsvSceneView.renderActorLayer(scene, graphics2D, 2, false, true);
            }
        }
        if (scene.session.world.useMap) {
            VqsvSceneView.renderMapLayer(scene, graphics2D, 3);
        }
        if (bl3 || bl4) {
            VqsvSceneView.renderActorLayer(scene, graphics2D, 0, false, bl4 && !bl3);
        }
        if (bl2) {
            for (TempSprite object : scene.tempSprites) {
                object.render(graphics2D, scene);
            }
            VqsvSceneView.renderSourceActorMarkers(scene, graphics2D);
            for (QuestMarker questMarker : scene.session.story.questMarkers) {
                VqsvQuestMarkerRuntime.render(questMarker, graphics2D, scene);
            }
            VqsvTalkPromptRuntime.render(graphics2D, scene);
        }
        if (bl) {
            scene.effect.renderParticles(graphics2D);
        }
    }

    private static void renderSourceBackPic(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        BufferedImage bufferedImage = NguyenMocRoutePresentationPolicy.backgroundImage(scene);
        if (bufferedImage == null || bufferedImage.getWidth() <= 0) {
            return;
        }
        int n = 240 / bufferedImage.getWidth();
        for (int i = 0; i < n; ++i) {
            graphics2D.drawImage((Image)bufferedImage, i * bufferedImage.getWidth(), 0, null);
        }
    }

    private static void renderSourceActorMarkers(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        if (scene.text != null || ((VqsvPanelRuntime)scene.session.runtime.ui).visible) {
            return;
        }
        WorldTalkPromptEngine.TalkPromptRenderState talkPromptRenderState = VqsvFreeWorldRuntime.talkPromptRenderState(scene);
        for (int i = 0; i < scene.actors.length; ++i) {
            Actor actor = scene.actors[i];
            if (actor == null || talkPromptRenderState.visible && talkPromptRenderState.actorId == i) continue;
            actor.renderSourceMarker(graphics2D, scene.session.world.cameraX, scene.session.world.cameraY);
        }
    }

    static void setCameraCenter(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (scene.session.world.useMap && scene.mapRenderer != null) {
            scene.mapRenderer.centerCameraOn(n, n2);
            scene.session.world.cameraX = scene.mapRenderer.cameraX();
            scene.session.world.cameraY = scene.mapRenderer.cameraY();
        } else {
            scene.session.world.cameraX = VqsvSceneView.clamp(n - 120, 0, 400);
            scene.session.world.cameraY = VqsvSceneView.clamp(n2 - 160, 0, 160);
        }
    }

    static void moveCameraToward(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        int n4;
        int n5;
        if (scene.session.world.useMap && scene.mapRenderer != null) {
            scene.mapRenderer.centerCameraOn(n, n2);
            n5 = scene.mapRenderer.cameraX();
            n4 = scene.mapRenderer.cameraY();
        } else {
            n5 = VqsvSceneView.clamp(n - 120, 0, 400);
            n4 = VqsvSceneView.clamp(n2 - 160, 0, 160);
        }
        if (n3 <= 0) {
            scene.session.world.cameraX = n5;
            scene.session.world.cameraY = n4;
        } else {
            int n6 = n5 - scene.session.world.cameraX;
            int n7 = n4 - scene.session.world.cameraY;
            int n8 = (int)Math.sqrt(n6 * n6 + n7 * n7);
            if (n8 <= n3) {
                scene.session.world.cameraX = n5;
                scene.session.world.cameraY = n4;
            } else {
                scene.session.world.cameraX += n6 * n3 / n8;
                scene.session.world.cameraY += n7 * n3 / n8;
            }
        }
        if (scene.session.world.useMap && scene.mapRenderer != null) {
            scene.mapRenderer.setCamera(scene.session.world.cameraX, scene.session.world.cameraY);
            scene.session.world.cameraX = scene.mapRenderer.cameraX();
            scene.session.world.cameraY = scene.mapRenderer.cameraY();
        }
    }

    static boolean cameraCenteredOn(VqsvGameRuntime.Scene scene, int n, int n2) {
        int n3 = scene.session.world.cameraX;
        int n4 = scene.session.world.cameraY;
        if (scene.session.world.useMap && scene.mapRenderer != null) {
            scene.mapRenderer.centerCameraOn(n, n2);
            boolean bl = n3 == scene.mapRenderer.cameraX() && n4 == scene.mapRenderer.cameraY();
            scene.mapRenderer.setCamera(n3, n4);
            return bl;
        }
        return n3 == VqsvSceneView.clamp(n - 120, 0, 400) && n4 == VqsvSceneView.clamp(n2 - 160, 0, 160);
    }

    static void followActor(VqsvGameRuntime.Scene scene, int n) {
        scene.session.world.followActorId = n;
        VqsvSceneView.updateCameraFollow(scene);
    }

    static void stopCameraFollow(VqsvGameRuntime.Scene scene) {
        scene.session.world.followActorId = -1;
    }

    static void updateCameraFollow(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.followActorId < 0 || scene.session.world.followActorId >= scene.actors.length || scene.actors[scene.session.world.followActorId] == null) {
            return;
        }
        Actor actor = scene.actors[scene.session.world.followActorId];
        VqsvSceneView.setCameraCenter(scene, actor.x, actor.y);
    }

    private static void renderMapLayer(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, int n) {
        if (scene.session.world.useMap && scene.mapRenderer != null && scene.mapRenderer.hasLayer(n)) {
            scene.mapRenderer.renderLayer(graphics2D, n);
        }
    }

    private static void renderActorLayer(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, int n, boolean bl, boolean bl2) {
        ArrayList<Actor> arrayList = new ArrayList<Actor>();
        for (Actor actor2 : scene.actors) {
            if (actor2 == null || !actor2.visible || actor2.layer != n || bl2 && actor2.variant != 0) continue;
            arrayList.add(actor2);
        }
        if (bl) {
            arrayList.sort(Comparator.comparingInt(actor -> actor.y));
        }
        for (Actor actor3 : arrayList) {
            VqsvSceneView.renderSourceActor(scene, graphics2D, actor3);
        }
    }

    private static void renderActorAndPlayerLayer(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        ArrayList<Actor> arrayList = new ArrayList<Actor>();
        for (Actor actor2 : scene.actors) {
            if (actor2 == null || !actor2.visible || actor2.layer != 1) continue;
            arrayList.add(actor2);
        }
        arrayList.sort(Comparator.comparingInt(actor -> actor.y));
        if (scene.session.world.useMap && scene.player.visible) {
            PLAYER_SHADOW.setState(scene.player.visualSpriteIndex == 4 ? 0 : 1);
            PLAYER_SHADOW.draw(graphics2D, scene.player.x - scene.session.world.cameraX, scene.player.y - scene.session.world.cameraY, 0);
        }
        boolean bl = false;
        for (Actor actor3 : arrayList) {
            if (!bl && scene.session.world.useMap && scene.player.visible && scene.player.y <= actor3.y) {
                VqsvSceneView.renderPlayer(scene, graphics2D);
                bl = true;
            }
            VqsvSceneView.renderSourceActor(scene, graphics2D, actor3);
        }
        if (!bl && scene.session.world.useMap && scene.player.visible) {
            VqsvSceneView.renderPlayer(scene, graphics2D);
        }
    }

    static int playerWorldAlpha(VqsvGameRuntime.Scene scene) {
        return scene.session.progression.avoidMonsterTicks > 0 ? 64 : 255;
    }

    private static void renderPlayer(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        scene.player.render(graphics2D, scene.session.world.cameraX, scene.session.world.cameraY, VqsvSceneView.playerWorldAlpha(scene));
    }

    private static void renderSourceActor(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, Actor actor) {
        actor.render(graphics2D, scene.session.world.cameraX, scene.session.world.cameraY);
        VqsvSourceLaserRuntime.render(scene, graphics2D, actor);
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static void renderSavePrompt(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgtip.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(1);
        int n = uiWidget != null && uiWidget.altId >= 0 ? uiWidget.altId : 124;
        VqsvSceneView.drawCellTopLeft(spriteAnimator, graphics2D, n, vqsvUiLayout.x(1, 51), vqsvUiLayout.y(1, 134));
        String string = scene.savePromptStatus == null || scene.savePromptStatus.isEmpty() ? scene.savePromptMessage : scene.savePromptStatus;
        VqsvSceneView.drawSavePromptText(scene, graphics2D, string, vqsvUiLayout);
        if (scene.savePromptStatus == null || scene.savePromptStatus.isEmpty()) {
            VqsvSceneView.drawSavePromptWidgetCell(spriteAnimator, graphics2D, vqsvUiLayout, 4, 75, 1, 298);
            VqsvSceneView.drawSavePromptWidgetCell(spriteAnimator, graphics2D, vqsvUiLayout, 3, 133, 218, 298);
        }
    }

    static void renderSourcePetSetting(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        int n;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("petsetting.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvSceneView.drawPetSettingBand(graphics2D, vqsvUiLayout, 1, 8, 13038591);
        VqsvSceneView.drawPetSettingBand(graphics2D, vqsvUiLayout, 2, 104, 12444911);
        VqsvSceneView.drawPetSettingBand(graphics2D, vqsvUiLayout, 3, 12, 7129979);
        VqsvSceneView.drawPetSettingWidgetCell(spriteAnimator, graphics2D, vqsvUiLayout, 4, false);
        int[] nArray = new int[]{5, 6, 7, 8, 10, 9};
        for (int i = 0; i < nArray.length && (n = scene.sourcePetSettingScroll + i) < scene.sourcePetSettingCount; ++i) {
            int n2 = nArray[i];
            boolean bl = n == scene.sourcePetSettingIndex;
            VqsvSceneView.drawPetSettingWidgetCell(spriteAnimator, graphics2D, vqsvUiLayout, n2, bl);
            VqsvSceneView.drawPetSettingText(scene, graphics2D, vqsvUiLayout, n2, scene.sourcePetSettingActionLabel(n), bl);
        }
    }

    private static void drawPetSettingBand(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n4 = uiWidget.jColor == 0 || uiWidget.jColor == -1 ? n3 : uiWidget.jColor & 0xFFFFFF;
        graphics2D.setColor(new Color(n4));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), Math.max(1, vqsvUiLayout.bandHeight(n, n2)));
    }

    private static void drawPetSettingWidgetCell(SpriteAnimator spriteAnimator, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, boolean bl) {
        int n2;
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n3 = n2 = bl && uiWidget.altId >= 0 ? uiWidget.altId : uiWidget.imageId;
        if (n2 < 0) {
            n2 = uiWidget.altId;
        }
        if (n2 < 0) {
            return;
        }
        VqsvSceneView.drawCellTopLeft(spriteAnimator, graphics2D, n2, uiWidget.x, uiWidget.y);
    }

    private static void drawPetSettingText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, String string, boolean bl) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        int n2 = bl && uiWidget.jColor != 0 && uiWidget.jColor != -1 ? uiWidget.jColor & 0xFFFFFF : (uiWidget.lColor != 0 && uiWidget.lColor != -1 ? uiWidget.lColor & 0xFFFFFF : 1862801);
        Shape shape = graphics2D.getClip();
        int n3 = Math.max(uiWidget.w, 76);
        graphics2D.clipRect(uiWidget.x - 18, uiWidget.y - 1, n3, Math.max(12, vqsvUiLayout.h(n, 12)));
        int n4 = uiWidget.x;
        if (uiWidget.b == 4) {
            n4 = uiWidget.x - 18 + Math.max(0, (n3 - scene.font.taggedWidth(string)) / 2);
        }
        scene.font.drawTaggedLine(graphics2D, string, n4, uiWidget.y, TextBox.visibleLength(TextBox.decodeMojibake(string)), n2);
        graphics2D.setClip(shape);
    }

    private static void renderSourceSkillUi(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        int n;
        int n2;
        int n3;
        int n4;
        graphics2D.setColor(new Color(2, 12, 28, 155));
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setColor(new Color(2, 18, 34, 225));
        graphics2D.fillRect(8, 34, 224, 260);
        graphics2D.setColor(new Color(16172879));
        graphics2D.fillRect(10, 32, 220, 258);
        graphics2D.setColor(new Color(409441));
        graphics2D.fillRect(12, 34, 216, 254);
        graphics2D.setColor(new Color(12381425));
        graphics2D.drawRect(14, 36, 211, 249);
        graphics2D.setColor(new Color(554650));
        graphics2D.fillRect(15, 37, 210, 20);
        graphics2D.setColor(new Color(16172879));
        graphics2D.fillRect(15, 56, 210, 2);
        String string = scene.sourceSkillLearnMode ? (scene.sourceSkillLearnReplaceMode ? "CH\u1eccN K\u1ef8 N\u0102NG C\u1ea6N QU\u00caN" : "H\u1eccC K\u1ef8 N\u0102NG") : "QU\u1ea2N L\u00dd K\u1ef8 N\u0102NG";
        VqsvSceneView.drawSkillDashboardText(scene, graphics2D, string, 18, 41, 204, true, 0xFFFFFF);
        graphics2D.setColor(new Color(15398900));
        graphics2D.fillRect(15, 60, 210, 47);
        graphics2D.setColor(new Color(8440277));
        graphics2D.drawRect(15, 60, 209, 46);
        VqsvSceneView.drawSkillDashboardPet(graphics2D, scene.sourceSkillPetVisualId(), 18, 62, 48, 43);
        VqsvSceneView.drawSkillDashboardText(scene, graphics2D, scene.sourceSkillPetName(), 70, 64, 147, false, 1195861);
        VqsvSceneView.drawSkillDashboardText(scene, graphics2D, "C\u1ea5p " + scene.sourceSkillPetLevel(), 70, 77, 56, false, 12991302);
        VqsvSceneView.drawSkillDashboardChip(scene, graphics2D, "Trang b\u1ecb " + scene.sourceSkillEquippedCount() + "/5", 70, 91, 70, 13, 1535875);
        VqsvSceneView.drawSkillDashboardChip(scene, graphics2D, "B\u1ec3 " + scene.sourceSkillPoolUnlockedCount() + "/" + scene.sourceSkillPoolTotalCount(), 144, 91, 73, 13, 7296916);
        if (scene.sourceSkillLearnMode) {
            Object object;
            graphics2D.setColor(new Color(1527145));
            graphics2D.fillRect(18, 110, 204, 22);
            if (scene.sourceSkillLearnReplaceMode) {
                object = "Ch\u1ecdn chi\u00eau c\u0169 \u0111\u1ec3 thay th\u1ebf";
            } else {
                n4 = Math.max(1, scene.sourceSkillLearnQueueIndex + 1);
                n3 = Math.max(1, scene.sourceSkillLearnQueueSkillIds.length);
                object = "Chi\u00eau m\u1edbi " + n4 + "/" + n3;
            }
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, (String)object, 21, 115, 198, true, 0xFFFFFF);
        } else {
            VqsvSceneView.drawSkillDashboardTab(scene, graphics2D, 18, 110, 102, 22, "TRANG B\u1eca " + scene.sourceSkillEquippedCount() + "/5", !scene.sourceSkillPoolTab());
            VqsvSceneView.drawSkillDashboardTab(scene, graphics2D, 120, 110, 102, 22, "B\u1ec2 CHI\u00caU " + scene.sourceSkillPoolTotalCount(), scene.sourceSkillPoolTab());
        }
        for (n2 = 0; n2 < 4; ++n2) {
            int n5;
            n4 = scene.sourceSkillDisplayIndexAt(n2);
            n3 = 134 + n2 * 19;
            boolean bl = n4 >= 0 && n4 < scene.sourceSkillCount;
            n = bl && n4 == scene.sourceSkillIndex ? 1 : 0;
            int n6 = n5 = bl ? scene.sourceSkillStateAt(n4) : 4;
            int n7 = n != 0 ? 16773018 : (n5 == 2 ? 14542051 : (n5 == 3 ? 15261424 : (n5 == 4 ? 14147042 : 16055285)));
            graphics2D.setColor(new Color(n7));
            graphics2D.fillRect(18, n3, 204, 18);
            graphics2D.setColor(new Color(n != 0 ? 14781225 : 7646905));
            graphics2D.drawRect(18, n3, 203, 17);
            if (!bl) continue;
            graphics2D.setColor(new Color(VqsvSceneView.sourceSkillStateColor(n5)));
            graphics2D.fillRect(22, n3 + 4, 5, 10);
            int n8 = n5 >= 2 ? 6583420 : 1195861;
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, scene.sourceSkillNameAt(n4), 31, n3 + 3, 112, false, n8);
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, scene.sourceSkillRowStatusAt(n4), 145, n3 + 3, 72, true, VqsvSceneView.sourceSkillStateColor(n5));
        }
        if (scene.sourceSkillCount == 0) {
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, "Ch\u01b0a c\u00f3 k\u1ef9 n\u0103ng", 22, 163, 196, true, 6583420);
        }
        VqsvSceneView.drawSkillDashboardScrollbar(graphics2D, scene.sourceSkillScroll, scene.sourceSkillCount, 4);
        graphics2D.setColor(new Color(15398900));
        graphics2D.fillRect(18, 212, 204, 75);
        graphics2D.setColor(new Color(16172879));
        graphics2D.drawRect(18, 212, 203, 74);
        if (scene.sourceSkillCount > 0) {
            n2 = scene.sourceSkillIndex;
            n4 = scene.sourceSkillStateAt(n2);
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, scene.sourceSkillNameAt(n2), 23, 216, 125, false, 1195861);
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, scene.sourceSkillStatusAt(n2), 150, 216, 66, true, VqsvSceneView.sourceSkillStateColor(n4));
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, scene.sourceSkillMetaAt(n2), 23, 229, 194, false, 1535875);
            String string2 = TextBox.decodeMojibake(scene.sourceSkillDescription()).trim();
            List<String> list = VqsvSceneView.wrapChoiceDescription(scene, string2, 194, 3);
            for (n = 0; n < list.size(); ++n) {
                VqsvSceneView.drawSkillDashboardText(scene, graphics2D, list.get(n), 23, 244 + n * 12, 194, false, 3755350);
            }
        } else {
            VqsvSceneView.drawSkillDashboardText(scene, graphics2D, "Ch\u1ecdn B\u1ec2 CHI\u00caU \u0111\u1ec3 xem l\u1ed9 tr\u00ecnh h\u1ecdc.", 23, 242, 194, true, 3755350);
        }
        VqsvSceneView.drawSkillDashboardSoftkey(scene, graphics2D, true, scene.sourceSkillPrimaryActionLabel());
        VqsvSceneView.drawSkillDashboardSoftkey(scene, graphics2D, false, "Quay l\u1ea1i");
    }

    private static void drawSkillDashboardTab(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, int n, int n2, int n3, int n4, String string, boolean bl) {
        graphics2D.setColor(new Color(bl ? 16172879 : 1527145));
        graphics2D.fillRect(n, n2, n3, n4);
        graphics2D.setColor(new Color(bl ? 8145952 : 8440277));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        VqsvSceneView.drawSkillDashboardText(scene, graphics2D, string, n + 2, n2 + 5, n3 - 4, true, bl ? 1523282 : 0xFFFFFF);
    }

    private static void drawSkillDashboardChip(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, String string, int n, int n2, int n3, int n4, int n5) {
        graphics2D.setColor(new Color(n5));
        graphics2D.fillRect(n, n2, n3, n4);
        VqsvSceneView.drawSkillDashboardText(scene, graphics2D, string, n + 2, n2 + 1, n3 - 4, true, 0xFFFFFF);
    }

    private static void drawSkillDashboardPet(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        if (n < 0) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(0);
        spriteAnimator.setCursor(0);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n2, n3, n4, n5);
        spriteAnimator.drawAligned(graphics2D, n2, n3, n4, n5, 7, 0);
        graphics2D.setClip(shape);
    }

    private static void drawSkillDashboardScrollbar(Graphics2D graphics2D, int n, int n2, int n3) {
        if (n2 <= n3) {
            return;
        }
        int n4 = 135;
        int n5 = 73;
        int n6 = Math.max(10, n5 * n3 / n2);
        int n7 = Math.max(1, n2 - n3);
        int n8 = n4 + (n5 - n6) * n / n7;
        graphics2D.setColor(new Color(2379618));
        graphics2D.fillRect(224, n4, 3, n5);
        graphics2D.setColor(new Color(16172879));
        graphics2D.fillRect(224, n8, 3, n6);
    }

    private static int sourceSkillStateColor(int n) {
        switch (n) {
            case 0: {
                return 1410141;
            }
            case 1: {
                return 1472666;
            }
            case 2: {
                return 11889441;
            }
            case 3: {
                return 7754138;
            }
        }
        return 6845562;
    }

    private static void drawSkillDashboardSoftkey(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, boolean bl, String string) {
        int n = bl ? 0 : 177;
        int n2 = 63;
        graphics2D.setColor(new Color(409441));
        graphics2D.fillRect(n, 294, n2, 26);
        graphics2D.setColor(new Color(16172879));
        graphics2D.drawRect(n, 294, n2 - 1, 25);
        VqsvSceneView.drawSkillDashboardText(scene, graphics2D, string, n + 2, 301, n2 - 4, true, 0xFFFFFF);
    }

    private static void drawSkillDashboardText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, String string, int n, int n2, int n3, boolean bl, int n4) {
        if (string == null || string.isEmpty() || n3 <= 0) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        String string3 = VqsvSceneView.fitSkillDashboardText(scene, string2, n3);
        int n5 = bl ? n + Math.max(0, (n3 - scene.font.taggedWidth(string3)) / 2) : n;
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, n3, 13);
        scene.font.drawTaggedLine(graphics2D, string3, n5, n2, TextBox.visibleLength(string3), n4);
        graphics2D.setClip(shape);
    }

    private static String fitSkillDashboardText(VqsvGameRuntime.Scene scene, String string, int n) {
        int n2;
        if (scene.font.taggedWidth(string) <= n) {
            return string;
        }
        String string2 = "..";
        for (n2 = string.length(); n2 > 0 && scene.font.taggedWidth(string.substring(0, n2) + string2) > n; --n2) {
        }
        return string.substring(0, n2) + string2;
    }

    private static void drawSkillBand(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n4 = uiWidget.jColor == 0 || uiWidget.jColor == -1 ? n3 : uiWidget.jColor & 0xFFFFFF;
        graphics2D.setColor(new Color(n4));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), Math.max(1, vqsvUiLayout.bandHeight(n, n2)));
    }

    private static void drawSkillCell(SpriteAnimator spriteAnimator, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, boolean bl) {
        int n2;
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n3 = n2 = bl && uiWidget.altId >= 0 ? uiWidget.altId : uiWidget.imageId;
        if (n2 < 0) {
            n2 = uiWidget.altId;
        }
        VqsvSceneView.drawCellTopLeft(spriteAnimator, graphics2D, n2, uiWidget.x, uiWidget.y);
    }

    private static void drawSkillPetSprite(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(16);
        if (uiWidget == null || n < 0) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(0);
        spriteAnimator.setCursor(0);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), Math.max(1, vqsvUiLayout.h(16, 88)));
        spriteAnimator.drawAligned(graphics2D, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), Math.max(1, vqsvUiLayout.h(16, 88)), 7, 0);
        graphics2D.setClip(shape);
    }

    private static void drawSkillWidgetText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, boolean bl, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        int n4 = vqsvUiLayout.w(n, n2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y - 1, Math.max(1, n4), Math.max(12, vqsvUiLayout.h(n, 13)));
        int n5 = uiWidget.x;
        if (bl || uiWidget.b == 4) {
            n5 = uiWidget.x + Math.max(0, (n4 - scene.font.taggedWidth(string2)) / 2);
        }
        scene.font.drawTaggedLine(graphics2D, string2, n5, uiWidget.y, TextBox.visibleLength(string2), n3);
        graphics2D.setClip(shape);
    }

    private static int sourceWidgetColor(VqsvUiLayout vqsvUiLayout, int n, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        return uiWidget == null || uiWidget.lColor == 0 || uiWidget.lColor == -1 ? n2 : uiWidget.lColor & 0xFFFFFF;
    }

    private static int sourceWidgetJColor(VqsvUiLayout vqsvUiLayout, int n, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        return uiWidget == null || uiWidget.jColor == 0 || uiWidget.jColor == -1 ? n2 : uiWidget.jColor & 0xFFFFFF;
    }

    private static void renderSourceItemChoiceUi(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        VqsvSceneView.renderSourceChoiceUi(scene, graphics2D, scene.sourceItemChoiceView());
    }

    private static void renderSourceReleaseConfirm(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgconfirm.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(1);
        int n = uiWidget != null && uiWidget.altId >= 0 ? uiWidget.altId : 124;
        VqsvSceneView.drawCellTopLeft(spriteAnimator, graphics2D, n, vqsvUiLayout.x(1, 50), vqsvUiLayout.y(1, 137));
        VqsvSceneView.drawPromptMessageText(scene, graphics2D, vqsvUiLayout, scene.sourceReleaseConfirmMessage, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 4, 1862801));
        VqsvSceneView.drawPromptSoftkeyBackground(spriteAnimator, graphics2D, vqsvUiLayout, 2, 15, 1, 296);
        VqsvSceneView.drawPromptSoftkeyText(scene, graphics2D, vqsvUiLayout, 2, scene.sourceReleaseConfirmAction, true, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 2, 0xFFFFFF));
        VqsvSceneView.drawPromptSoftkeyBackground(spriteAnimator, graphics2D, vqsvUiLayout, 3, 15, 196, 296);
        VqsvSceneView.drawPromptSoftkeyText(scene, graphics2D, vqsvUiLayout, 3, "Quay l\u1ea1i", false, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 3, 0xFFFFFF));
    }

    private static void renderSourceChoiceUi(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, VqsvChoiceUiView vqsvChoiceUiView) {
        String string;
        int n;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("choice.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvSceneView.drawSkillBand(graphics2D, vqsvUiLayout, 4, 8, 13038079);
        VqsvSceneView.drawSkillBand(graphics2D, vqsvUiLayout, 2, 160, 12444911);
        VqsvSceneView.drawSkillBand(graphics2D, vqsvUiLayout, 3, 14, 8571643);
        VqsvSceneView.drawSkillBand(graphics2D, vqsvUiLayout, 7, 82, 12444911);
        VqsvSceneView.drawSkillCell(spriteAnimator, graphics2D, vqsvUiLayout, 1, false);
        VqsvSceneView.drawChoiceWidgetText(scene, graphics2D, vqsvUiLayout, 8, vqsvChoiceUiView.widgetText(8, "\u0110\u1ea1o c\u1ee5"), 46, true, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 8, 1862801));
        VqsvSceneView.drawChoiceWidgetText(scene, graphics2D, vqsvUiLayout, 9, vqsvChoiceUiView.widgetText(9, "S\u1ed1 l\u01b0\u1ee3ng"), 36, true, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 9, 1862801));
        int n2 = vqsvChoiceUiView.visibleStart();
        int n3 = vqsvChoiceUiView.visibleCount();
        SpriteAnimator spriteAnimator2 = SpriteAnimator.load(258);
        for (n = 0; n < 5; ++n) {
            int n4;
            int n5;
            int n6 = n2 + n;
            boolean bl = n6 == vqsvChoiceUiView.selectedIndex;
            int n7 = 11 + n * 5;
            int n8 = 54 + n;
            int n9 = 13 + n * 5;
            int n10 = 14 + n * 5;
            VqsvSceneView.drawSkillCell(spriteAnimator, graphics2D, vqsvUiLayout, n7, bl);
            if (n >= n3) continue;
            if (vqsvChoiceUiView.rowIconVisible(n)) {
                n5 = vqsvUiLayout.x(n8, 54);
                n4 = vqsvUiLayout.y(n8, 95 + n * 15);
                if (!UnifiedItemIconRenderer.draw(graphics2D, vqsvChoiceUiView.rowIconResource(n), n5, n4, 13, 13)) {
                    VqsvSceneView.drawCellTopLeft(spriteAnimator2, graphics2D, vqsvChoiceUiView.rowIconCell(n), n5, n4);
                }
            }
            n5 = bl ? VqsvSceneView.sourceWidgetJColor(vqsvUiLayout, n9, 16773482) : VqsvSceneView.sourceWidgetColor(vqsvUiLayout, n9, 1862801);
            VqsvSceneView.drawChoiceWidgetText(scene, graphics2D, vqsvUiLayout, n9, vqsvChoiceUiView.widgetText(n9, ""), 72, false, n5);
            n4 = bl ? VqsvSceneView.sourceWidgetJColor(vqsvUiLayout, n10, n5) : VqsvSceneView.sourceWidgetColor(vqsvUiLayout, n10, 1862801);
            VqsvSceneView.drawChoiceWidgetText(scene, graphics2D, vqsvUiLayout, n10, vqsvChoiceUiView.widgetText(n10, ""), 36, true, n4);
        }
        if (vqsvChoiceUiView.size() > 5) {
            VqsvSceneView.drawSkillBand(graphics2D, vqsvUiLayout, 50, 72, 5363945);
            n = vqsvChoiceUiView.scrollbarThumbY(vqsvUiLayout.y(50, 98), 72);
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(51);
            graphics2D.setColor(new Color(VqsvSceneView.sourceWidgetJColor(vqsvUiLayout, 51, 13038079)));
            graphics2D.fillRect(vqsvUiLayout.x(51, 183), n, vqsvUiLayout.w(51, 4), Math.max(1, uiWidget == null ? 8 : vqsvUiLayout.h(51, 8)));
        }
        if (vqsvChoiceUiView.size() == 0) {
            VqsvSceneView.drawChoiceWidgetText(scene, graphics2D, vqsvUiLayout, 13, "...", 72, true, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 13, 1862801));
        }
        if (!(string = vqsvChoiceUiView.selectedDescription()).isEmpty()) {
            VqsvSceneView.drawSkillCell(spriteAnimator, graphics2D, vqsvUiLayout, 52, false);
            VqsvSceneView.drawChoiceDescriptionText(scene, graphics2D, string);
        }
        VqsvSceneView.drawSkillCell(spriteAnimator, graphics2D, vqsvUiLayout, 59, false);
        VqsvSceneView.drawChoiceWidgetText(scene, graphics2D, vqsvUiLayout, 59, vqsvChoiceUiView.widgetText(59, "S\u1eed d\u1ee5ng"), 43, true, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 59, 0xFFFFFF));
        VqsvSceneView.drawSkillCell(spriteAnimator, graphics2D, vqsvUiLayout, 60, false);
        VqsvSceneView.drawChoiceWidgetText(scene, graphics2D, vqsvUiLayout, 60, vqsvChoiceUiView.widgetText(60, "Quay l\u1ea1i"), 43, true, VqsvSceneView.sourceWidgetColor(vqsvUiLayout, 60, 0xFFFFFF));
    }

    private static void drawChoiceWidgetText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, boolean bl, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        int n4 = vqsvUiLayout.w(n, n2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y - 1, Math.max(1, n4), Math.max(12, vqsvUiLayout.h(n, 13)));
        int n5 = uiWidget.x;
        if (bl || uiWidget.b == 4) {
            n5 = uiWidget.x + Math.max(0, (n4 - scene.font.taggedWidth(string2)) / 2);
        }
        scene.font.drawTaggedLine(graphics2D, string2, n5, uiWidget.y, TextBox.visibleLength(string2), n3);
        graphics2D.setClip(shape);
    }

    private static void drawChoiceDescriptionText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, String string) {
        if (string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string).trim();
        if (string2.isEmpty()) {
            return;
        }
        List<String> list = VqsvSceneView.wrapChoiceDescription(scene, string2, 128, 2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(56, 180, 128, 26);
        for (int i = 0; i < list.size(); ++i) {
            String string3 = list.get(i);
            int n = 56 + Math.max(0, (128 - scene.font.taggedWidth(string3)) / 2);
            scene.font.drawTaggedLine(graphics2D, string3, n, 181 + i * 12, TextBox.visibleLength(string3), 1862801);
        }
        graphics2D.setClip(shape);
    }

    private static List<String> wrapChoiceDescription(VqsvGameRuntime.Scene scene, String string, int n, int n2) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.split("\\s+")) {
            String string3;
            if (string2.isEmpty()) continue;
            String string4 = string3 = stringBuilder.length() == 0 ? string2 : String.valueOf(stringBuilder) + " " + string2;
            if (stringBuilder.length() > 0 && scene.font.taggedWidth(string3) > n && arrayList.size() + 1 < n2) {
                arrayList.add(stringBuilder.toString());
                stringBuilder.setLength(0);
                stringBuilder.append(string2);
                continue;
            }
            stringBuilder.setLength(0);
            stringBuilder.append(string3);
        }
        if (stringBuilder.length() > 0 && arrayList.size() < n2) {
            arrayList.add(stringBuilder.toString());
        }
        return arrayList;
    }

    private static void drawSavePromptText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, String string, VqsvUiLayout vqsvUiLayout) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(2);
        int n = vqsvUiLayout.x(2, 56);
        int n2 = vqsvUiLayout.y(2, 137);
        int n3 = vqsvUiLayout.w(2, 138);
        int n4 = vqsvUiLayout.h(2, 16);
        int n5 = uiWidget == null || uiWidget.lColor == 0 || uiWidget.lColor == -1 ? 1862801 : uiWidget.lColor & 0xFFFFFF;
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, n3, Math.max(1, n4));
        String string2 = TextBox.decodeMojibake(string);
        int n6 = scene.font.taggedWidth(string2);
        int n7 = n + Math.max(0, (n3 - n6) / 2);
        scene.font.drawTaggedLine(graphics2D, string2, n7, n2, TextBox.visibleLength(string2), n5);
        graphics2D.setClip(shape);
    }

    private static void drawSavePromptWidgetCell(SpriteAnimator spriteAnimator, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3, int n4) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n5 = uiWidget != null && uiWidget.altId >= 0 ? uiWidget.altId : n2;
        VqsvSceneView.drawCellTopLeft(spriteAnimator, graphics2D, n5, vqsvUiLayout.x(n, n3), vqsvUiLayout.y(n, n4));
    }

    private static void drawPromptMessageText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, String string, int n) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(4);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        int n2 = vqsvUiLayout.x(4, 50);
        int n3 = vqsvUiLayout.y(4, 137);
        int n4 = vqsvUiLayout.w(4, 150);
        int n5 = 28;
        int n6 = n2 + Math.max(0, (n4 - scene.font.taggedWidth(string2)) / 2);
        int n7 = n3 + Math.max(0, (n5 - 10) / 2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n2, n3, n4, n5);
        scene.font.drawTaggedLine(graphics2D, string2, n6, n7, TextBox.visibleLength(string2), n);
        graphics2D.setClip(shape);
    }

    private static void drawPromptSoftkeyText(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, String string, boolean bl, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        int n3 = scene.font.taggedWidth(string2);
        int n4 = Math.max(1, vqsvUiLayout.w(n, 44));
        int n5 = Math.max(14, vqsvUiLayout.h(n, 13));
        BufferedImage bufferedImage = new BufferedImage(Math.max(1, n3 + 4), n5 + 4, 2);
        Graphics2D graphics2D2 = bufferedImage.createGraphics();
        graphics2D2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics2D2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        scene.font.drawTaggedLine(graphics2D2, string2, 2, 2, TextBox.visibleLength(string2), n2);
        graphics2D2.dispose();
        int[] nArray = VqsvSceneView.opaqueBounds(bufferedImage);
        if (nArray == null) {
            return;
        }
        BufferedImage bufferedImage2 = bufferedImage.getSubimage(nArray[0], nArray[1], nArray[2], nArray[3]);
        int n6 = bufferedImage2.getWidth();
        int n7 = bufferedImage2.getHeight();
        int n8 = Math.max(1, n4 - 2);
        int n9 = Math.max(1, n5 - 2);
        if (n6 > n8) {
            n7 = Math.max(1, n7 * n8 / n6);
            n6 = n8;
        }
        if (n7 > n9) {
            n6 = Math.max(1, n6 * n9 / n7);
            n7 = n9;
        }
        int n10 = uiWidget.x + Math.max(0, (n4 - n6) / 2);
        int n11 = uiWidget.y + Math.max(0, (n5 - n7) / 2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y - 1, n4, n5);
        graphics2D.drawImage(bufferedImage2, n10, n11, n6, n7, null);
        graphics2D.setClip(shape);
    }

    private static int[] opaqueBounds(BufferedImage bufferedImage) {
        int n = bufferedImage.getWidth();
        int n2 = bufferedImage.getHeight();
        int n3 = -1;
        int n4 = -1;
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                if ((bufferedImage.getRGB(j, i) >>> 24 & 0xFF) == 0) continue;
                n = Math.min(n, j);
                n2 = Math.min(n2, i);
                n3 = Math.max(n3, j);
                n4 = Math.max(n4, i);
            }
        }
        if (n3 < n || n4 < n2) {
            return null;
        }
        return new int[]{n, n2, n3 - n + 1, n4 - n2 + 1};
    }

    private static void drawPromptSoftkeyBackground(SpriteAnimator spriteAnimator, Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3, int n4) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n5 = vqsvUiLayout.x(n, n3);
        int n6 = vqsvUiLayout.y(n, n4);
        int n7 = Math.max(1, vqsvUiLayout.w(n, 44));
        int n8 = Math.max(14, vqsvUiLayout.h(n, 16));
        if (uiWidget != null && uiWidget.altId >= 0 && uiWidget.altMode == 3) {
            spriteAnimator.setState(uiWidget.altId);
            spriteAnimator.drawAligned(graphics2D, n5, n6, n7, n8, uiWidget.c, 0);
            return;
        }
        if (uiWidget != null && uiWidget.altId >= 0 && uiWidget.altMode == 2) {
            VqsvSceneView.drawSavePromptWidgetCell(spriteAnimator, graphics2D, vqsvUiLayout, n, n2, n3, n4);
            return;
        }
        graphics2D.setColor(new Color(528464));
        graphics2D.fillRect(n5, n6, n7, n8);
        graphics2D.setColor(new Color(1812712));
        graphics2D.drawRect(n5, n6, n7 - 1, n8 - 1);
    }

    private static void drawCellTopLeft(SpriteAnimator spriteAnimator, Graphics2D graphics2D, int n, int n2, int n3) {
        int[] nArray = spriteAnimator.cellBounds(n);
        if (nArray == null) {
            return;
        }
        spriteAnimator.drawCell(graphics2D, n, n2 - nArray[0], n3 - nArray[1], 0);
    }

    private static void drawConfirmSoftkey(Graphics2D graphics2D, int n, int n2, boolean bl) {
        Stroke stroke = graphics2D.getStroke();
        graphics2D.setColor(new Color(1812712));
        graphics2D.fillOval(n, n2, 24, 24);
        graphics2D.setColor(Color.WHITE);
        graphics2D.setStroke(new BasicStroke(4.0f, 1, 1));
        if (bl) {
            graphics2D.drawLine(n + 5, n2 + 13, n + 10, n2 + 18);
            graphics2D.drawLine(n + 10, n2 + 18, n + 20, n2 + 6);
        } else {
            graphics2D.drawLine(n + 7, n2 + 7, n + 17, n2 + 17);
            graphics2D.drawLine(n + 17, n2 + 7, n + 7, n2 + 17);
        }
        graphics2D.setStroke(stroke);
    }
}

