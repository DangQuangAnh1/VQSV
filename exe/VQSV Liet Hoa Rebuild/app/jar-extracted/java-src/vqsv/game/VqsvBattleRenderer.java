/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleAnimationTables;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.ui.BattleStatusPresentation;
import vqsv.battle.ui.PetStateDetailUiState;
import vqsv.battle.ui.RainbowSkillAnimationCatalog;
import vqsv.battle.ui.RainbowSkillAnimationView;
import vqsv.battle.ui.VqsvBattleCatchRenderState;
import vqsv.battle.ui.VqsvBattleCommandRenderState;
import vqsv.battle.ui.VqsvBattleLevelUpView;
import vqsv.battle.ui.VqsvBattleNoticeRenderState;
import vqsv.battle.ui.VqsvBattleNpcEnemyEntryRenderState;
import vqsv.battle.ui.VqsvBattlePetStateView;
import vqsv.battle.ui.VqsvBattleRenderState;
import vqsv.battle.ui.VqsvBattleShopConfirmRenderState;
import vqsv.battle.ui.VqsvBattleSkillRenderState;
import vqsv.battle.ui.VqsvBattleTargetRenderState;
import vqsv.battle.ui.VqsvBattleUiMode;
import vqsv.battle.ui.VqsvDoubleBattlePresentationState;
import vqsv.battle.ui.VqsvMsgWarmView;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.core.GameConfig;
import vqsv.data.ItemDefinition;
import vqsv.game.PetQualityUpgradeAssets;
import vqsv.game.VqsvChoiceUiView;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvShopCurrencyRenderer;
import vqsv.game.VqsvSourceEvolutionRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.gameplay.PetQualityUpgradeService;
import vqsv.pet.PetState;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.progression.EvolutionCandidate;
import vqsv.render.MidpTransform;
import vqsv.render.SpriteAnimator;
import vqsv.render.UnifiedItemIconRenderer;
import vqsv.resource.AssetPaths;
import vqsv.resource.ImageLoader;
import vqsv.text.VqsvText;
import vqsv.ui.layout.UiScrollbarMath;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.TextBox;
import vqsv.ui.text.UiFont;

final class VqsvBattleRenderer {
    private static final int W = 240;
    private static final int H = 320;
    private static final int ENEMY_RECT_X = 132;
    private static final int ENEMY_RECT_Y = 70;
    private static final int ENEMY_RECT_W = 96;
    private static final int ENEMY_RECT_H = 118;
    private static final int PLAYER_RECT_X = 18;
    private static final int PLAYER_RECT_Y = 140;
    private static final int PLAYER_RECT_W = 96;
    private static final int PLAYER_RECT_H = 95;
    private static final int JAVA_ME_EFFECT_TRANSPARENT_KEY = 0xFFFFFF;
    private static final Color SOURCE_UI_TEXT = new Color(1862801);
    private static final Map<Integer, BufferedImage> TEX_CACHE = new HashMap<Integer, BufferedImage>();
    private static final Map<String, BufferedImage> STATUS_ICON_CACHE = new HashMap<String, BufferedImage>();

    private VqsvBattleRenderer() {
    }

    static void render(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        if (scene.session.runtime.battleOverlayTicks <= 0) {
            return;
        }
        VqsvBattleRenderer.renderSourceLikeBattleUi(scene, graphics2D);
    }

    static void renderSourceLikeBattleUi(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        VqsvBattleUiMode vqsvBattleUiMode = scene.session.runtime.battleUiMode;
        if (vqsvBattleUiMode == VqsvBattleUiMode.NPC_ENEMY || VqsvBattleRenderer.npcEnemyEntryRenderState((VqsvGameRuntime.Scene)scene).visibleEntry) {
            VqsvBattleRenderer.drawNpcEnemyEntryOverlay(graphics2D, scene.font, scene);
            return;
        }
        boolean bl = vqsvBattleUiMode == VqsvBattleUiMode.PET_STATE;
        boolean bl2 = vqsvBattleUiMode == VqsvBattleUiMode.LEVEL_UP && (scene.battleLevelUpView == null || scene.battleLevelUpView.leveled);
        boolean bl3 = bl || bl2;
        VqsvBattleRenderer.drawBattleBackground(graphics2D, scene);
        if (!bl3) {
            boolean bl4 = VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2();
            if (!bl4 || VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).enemy.hp > 0) {
                VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 92, 0, 0);
            }
            if (!bl4 || VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).player.hp > 0) {
                VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 93, 0, 235);
            }
            graphics2D.setColor(new Color(46552));
            graphics2D.fillRect(91, 248, 10, 10);
        }
        VqsvBattleRenderer.drawBattleGroundMarkers(graphics2D, scene);
        VqsvBattleRenderer.drawP7SpecialEffect(graphics2D, scene);
        if (VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2()) {
            VqsvBattleRenderer.drawSimultaneousFormationActors(graphics2D, scene);
        } else {
            VqsvBattleRenderer.drawBattleActorWithAttachedEffects(graphics2D, scene, false);
            VqsvBattleRenderer.drawBattleActorWithAttachedEffects(graphics2D, scene, true);
        }
        VqsvBattleRenderer.drawRainbowSkillAnimation(graphics2D, scene);
        VqsvBattleRenderer.drawP7DeathEffect(graphics2D, scene);
        if (!bl3) {
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 101, 97, 14);
        }
        if (vqsvBattleUiMode == VqsvBattleUiMode.COMMAND) {
            VqsvBattleRenderer.drawBattleCommandBar(graphics2D, scene.font, VqsvBattleRenderer.commandRenderState((VqsvGameRuntime.Scene)scene).selectedIndex);
        }
        if (!bl3) {
            VqsvBattleRenderer.drawBattleHudWidgets(graphics2D, scene.font, scene);
            if (VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2()) {
                VqsvBattleRenderer.drawSecondaryDoubleBattleHudWidgets(graphics2D, scene.font, scene);
            }
            VqsvBattleRenderer.drawRainbowCharmHud(graphics2D, scene.font, scene);
        }
        if (vqsvBattleUiMode == VqsvBattleUiMode.SHOP_BUY || vqsvBattleUiMode == VqsvBattleUiMode.SHOP_CONFIRM) {
            VqsvBattleRenderer.drawShopBuyOverlay(graphics2D, scene.font, scene);
            if (vqsvBattleUiMode == VqsvBattleUiMode.SHOP_CONFIRM) {
                VqsvBattleRenderer.drawShopConfirmOverlay(graphics2D, scene.font, scene);
            }
        } else if (vqsvBattleUiMode == VqsvBattleUiMode.CHOICE) {
            VqsvBattleRenderer.drawChoiceOverlay(graphics2D, scene.font, scene);
        } else if (vqsvBattleUiMode == VqsvBattleUiMode.CHOICE_SKILL) {
            VqsvBattleRenderer.drawChoiceSkillOverlay(graphics2D, scene.font, scene);
        } else if (vqsvBattleUiMode == VqsvBattleUiMode.PET_STATE) {
            VqsvBattleRenderer.renderPetStateOverlay(graphics2D, scene.font, scene, true);
        } else if (vqsvBattleUiMode == VqsvBattleUiMode.TARGET) {
            VqsvBattleRenderer.drawTargetCursor(graphics2D, scene.font, scene);
        } else if (vqsvBattleUiMode == VqsvBattleUiMode.SMS_INFO) {
            VqsvBattleRenderer.drawSmsInfoOverlay(graphics2D, scene.font, scene);
        } else if (vqsvBattleUiMode == VqsvBattleUiMode.WARNING && !VqsvBattleRenderer.hasSourceTextBox(scene, 3)) {
            VqsvBattleRenderer.drawWarningOverlay(graphics2D, scene.font, scene);
        } else if (vqsvBattleUiMode == VqsvBattleUiMode.LEVEL_UP) {
            VqsvBattleRenderer.drawLevelUpOverlay(graphics2D, scene.font, scene);
        }
        VqsvBattleCatchRenderState vqsvBattleCatchRenderState = VqsvBattleRenderer.catchRenderState(scene);
        if (vqsvBattleCatchRenderState.visible && vqsvBattleCatchRenderState.spriteId >= 0) {
            VqsvBattleRenderer.drawCatchAnimation(graphics2D, scene, vqsvBattleCatchRenderState);
        }
        if (scene.battleP7DamageVisible) {
            VqsvBattleRenderer.drawP7Damage(graphics2D, scene.font, scene);
        }
        if (scene.battleP7PostEffectVisible) {
            VqsvBattleRenderer.drawP7PostEffect(graphics2D, scene.font, scene);
        }
    }

    private static void drawRainbowCharmHud(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int[] nArray = new int[]{scene.session.progression.rainbowCharms.activeId(RainbowCharmCatalog.Slot.SURVIVAL), scene.session.progression.rainbowCharms.activeId(RainbowCharmCatalog.Slot.TACTICAL)};
        int n = 101;
        int n2 = 20;
        for (int i = 0; i < nArray.length; ++i) {
            int n3 = nArray[i];
            RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(n3);
            if (definition == null) continue;
            int n4 = scene.session.progression.rainbowCharms.tier(n3);
            int n5 = n + i * 23;
            graphics2D.setColor(new Color(0, 0, 0, 180));
            graphics2D.fillRoundRect(n5 - 2, n2, 20, 23, 4, 4);
            graphics2D.setColor(new Color(i == 0 ? 6607523 : 15911010));
            graphics2D.drawRoundRect(n5 - 2, n2, 19, 22, 4, 4);
            UnifiedItemIconRenderer.draw(graphics2D, definition.item().iconResource, n5, n2 + 2, 14, 14);
            String string = RainbowCharmCatalog.romanTier(n4);
            uiFont.drawTaggedLine(graphics2D, string, n5 + 4, n2 + 15, TextBox.visibleLength(string), 0xFFFFFF);
        }
    }

    private static boolean hasSourceTextBox(VqsvGameRuntime.Scene scene, int n) {
        return scene.text != null && scene.text.sourceUiKind == n;
    }

    private static void drawBattleBackground(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        if (scene.battleBackgroundSnapshot != null) {
            graphics2D.drawImage((Image)scene.battleBackgroundSnapshot, 0, 0, null);
            graphics2D.setColor(new Color(0, 0, 0, 140));
            graphics2D.fillRect(0, 0, 240, 320);
            return;
        }
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
    }

    private static void clearBattleBackgroundRegion(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, n3, n4);
        VqsvBattleRenderer.drawBattleBackground(graphics2D, scene);
        graphics2D.setClip(shape);
    }

    private static void drawBattleUiCellTopLeft(Graphics2D graphics2D, int n, int n2, int n3) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        int[] nArray = spriteAnimator.cellBounds(n);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return;
        }
        spriteAnimator.drawCell(graphics2D, n, n2 - nArray[0], n3 - nArray[1], 0);
    }

    private static void drawSpriteCellTopLeft(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        int[] nArray = spriteAnimator.cellBounds(n2);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return;
        }
        spriteAnimator.drawCell(graphics2D, n2, n3 - nArray[0], n4 - nArray[1], 0);
    }

    private static void drawBattleUiStateTopLeft(Graphics2D graphics2D, int n, int n2, int n3) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        spriteAnimator.setState(n);
        int[] nArray = spriteAnimator.animationBounds(n);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return;
        }
        spriteAnimator.draw(graphics2D, n2 - nArray[0], n3 - nArray[1], 0);
    }

    private static void drawBattleGroundMarkers(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        VqsvBattleRenderState vqsvBattleRenderState = VqsvBattleRenderer.battleRenderState(scene);
        VqsvBattleRenderState.MarkerState markerState = vqsvBattleRenderState.markers;
        if (!markerState.groundVisible) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(294);
        spriteAnimator.setState(0);
        spriteAnimator.setCursor(0);
        if (vqsvBattleRenderState.simultaneous2v2()) {
            for (int i = 0; i < vqsvBattleRenderState.formationSlots.length; ++i) {
                VqsvBattleRenderer.drawFormationMarker(graphics2D, spriteAnimator, scene, i);
            }
            if (markerState.activeVisible && vqsvBattleRenderState.activeActorSlot >= 0) {
                spriteAnimator.setState(1);
                spriteAnimator.setCursor(Math.max(0, scene.battleAnimationTick / 2 % 2));
                VqsvBattleRenderer.drawFormationMarker(graphics2D, spriteAnimator, scene, vqsvBattleRenderState.activeActorSlot);
            }
            return;
        }
        VqsvBattleRenderer.drawSourceMarker(graphics2D, spriteAnimator, scene, false, false);
        VqsvBattleRenderer.drawSourceMarker(graphics2D, spriteAnimator, scene, true, false);
        if (!markerState.activeVisible) {
            return;
        }
        spriteAnimator.setState(1);
        spriteAnimator.setCursor(Math.max(0, scene.battleAnimationTick / 2 % 2));
        VqsvBattleRenderer.drawSourceMarker(graphics2D, spriteAnimator, scene, markerState.activePlayerSide, true);
    }

    private static void drawSourceMarker(Graphics2D graphics2D, SpriteAnimator spriteAnimator, VqsvGameRuntime.Scene scene, boolean bl, boolean bl2) {
        int n = VqsvBattleRenderer.sourceBattleMarkerX(scene, bl) + VqsvBattleRenderer.sideOffsetX(scene, bl);
        int n2 = VqsvBattleRenderer.sourceBattleMarkerY(scene, bl) + VqsvBattleRenderer.sideOffsetY(scene, bl);
        if (bl2) {
            VqsvBattleRenderState.MarkerState markerState = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).markers;
            n = (bl ? markerState.playerX : markerState.enemyX) + VqsvBattleRenderer.sideOffsetX(scene, bl);
            n2 = (bl ? markerState.playerY : markerState.enemyY) + VqsvBattleRenderer.sideOffsetY(scene, bl);
        }
        spriteAnimator.draw(graphics2D, n, n2, 0);
    }

    private static void drawFormationMarker(Graphics2D graphics2D, SpriteAnimator spriteAnimator, VqsvGameRuntime.Scene scene, int n) {
        spriteAnimator.draw(graphics2D, VqsvBattleRenderer.formationMarkerX(scene, n), VqsvBattleRenderer.formationMarkerY(scene, n), 0);
    }

    private static int formationActorX(VqsvGameRuntime.Scene scene, int n) {
        int n2;
        VqsvDoubleBattlePresentationState vqsvDoubleBattlePresentationState = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation;
        if (vqsvDoubleBattlePresentationState.hasSlot(n)) {
            return vqsvDoubleBattlePresentationState.slotAt((int)n).actorX;
        }
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        return sArray.length >= (n2 = Math.max(0, n) << 2) + 4 ? sArray[n2] : (n < 2 ? 177 : 70);
    }

    private static int formationActorY(VqsvGameRuntime.Scene scene, int n) {
        int n2;
        VqsvDoubleBattlePresentationState vqsvDoubleBattlePresentationState = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation;
        if (vqsvDoubleBattlePresentationState.hasSlot(n)) {
            return vqsvDoubleBattlePresentationState.slotAt((int)n).actorY;
        }
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        return sArray.length >= (n2 = Math.max(0, n) << 2) + 4 ? sArray[n2 + 1] : (n < 2 ? 103 : 223);
    }

    private static int formationMarkerX(VqsvGameRuntime.Scene scene, int n) {
        int n2;
        VqsvDoubleBattlePresentationState vqsvDoubleBattlePresentationState = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation;
        if (vqsvDoubleBattlePresentationState.hasSlot(n)) {
            return vqsvDoubleBattlePresentationState.slotAt((int)n).markerX;
        }
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        return sArray.length >= (n2 = Math.max(0, n) << 2) + 4 ? sArray[n2 + 2] : (n < 2 ? 144 : 36);
    }

    private static int formationMarkerY(VqsvGameRuntime.Scene scene, int n) {
        int n2;
        VqsvDoubleBattlePresentationState vqsvDoubleBattlePresentationState = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation;
        if (vqsvDoubleBattlePresentationState.hasSlot(n)) {
            return vqsvDoubleBattlePresentationState.slotAt((int)n).markerY;
        }
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        return sArray.length >= (n2 = Math.max(0, n) << 2) + 4 ? sArray[n2 + 3] : (n < 2 ? 85 : 206);
    }

    private static int sourceBattleActorX(VqsvGameRuntime.Scene scene, boolean bl) {
        int n;
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        if (sArray.length >= (n = VqsvBattleRenderer.sourcePosQuadOffset(scene, bl)) + 4) {
            return sArray[n];
        }
        return bl ? 70 : 177;
    }

    private static int sourceBattleActorY(VqsvGameRuntime.Scene scene, boolean bl) {
        int n;
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        if (sArray.length >= (n = VqsvBattleRenderer.sourcePosQuadOffset(scene, bl)) + 4) {
            return sArray[n + 1];
        }
        return bl ? 223 : 103;
    }

    private static int sourceBattleMarkerX(VqsvGameRuntime.Scene scene, boolean bl) {
        int n;
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        if (sArray.length >= (n = VqsvBattleRenderer.sourcePosQuadOffset(scene, bl)) + 4) {
            return sArray[n + 2];
        }
        return bl ? 36 : 144;
    }

    private static int sourceBattleMarkerY(VqsvGameRuntime.Scene scene, boolean bl) {
        int n;
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        if (sArray.length >= (n = VqsvBattleRenderer.sourcePosQuadOffset(scene, bl)) + 4) {
            return sArray[n + 3];
        }
        return bl ? 206 : 85;
    }

    private static int sourceP8ExpAnchorX(VqsvGameRuntime.Scene scene) {
        int n;
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        if (sArray.length >= (n = VqsvBattleRenderer.sourcePosQuadOffset(scene, true)) + 2) {
            return sArray[n];
        }
        return 70;
    }

    private static int sourceP8ExpAnchorY(VqsvGameRuntime.Scene scene) {
        int n;
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(VqsvBattleRenderer.sourceCposGroup(scene));
        if (sArray.length >= (n = VqsvBattleRenderer.sourcePosQuadOffset(scene, true)) + 2) {
            return sArray[n + 1];
        }
        return 223;
    }

    private static int sourcePosQuadOffset(VqsvGameRuntime.Scene scene, boolean bl) {
        if (VqsvBattleRenderer.sourceCposGroup(scene) == 1) {
            return bl ? 8 : 0;
        }
        return bl ? 4 : 0;
    }

    private static int sourceCposGroup(VqsvGameRuntime.Scene scene) {
        return scene.battleMode == 0 ? (scene.battleBackgroundMode == 1 ? 2 : 0) : 1;
    }

    static int sourceBattleOrientation(boolean bl) {
        return bl ? 1 : 0;
    }

    static int battlePetOrientation(int n, boolean bl) {
        return UnifiedPetCatalog.instance().isRainbowVisual(n) || UnifiedV4PetCatalog.isV4Visual(n) ? VqsvBattleRenderer.sourceBattleOrientation(bl) : 0;
    }

    private static int battleSpriteAnchorX(VqsvGameRuntime.Scene scene, boolean bl) {
        return VqsvBattleRenderer.sourceBattleActorX(scene, bl) + VqsvBattleRenderer.sideOffsetX(scene, bl);
    }

    private static int battleSpriteAnchorY(VqsvGameRuntime.Scene scene, boolean bl) {
        return VqsvBattleRenderer.sourceBattleActorY(scene, bl) + VqsvBattleRenderer.sideOffsetY(scene, bl);
    }

    private static int battleSlotAnchorX(VqsvGameRuntime.Scene scene, boolean bl) {
        return VqsvBattleRenderer.sourceBattleActorX(scene, bl);
    }

    private static int battleSlotAnchorY(VqsvGameRuntime.Scene scene, boolean bl) {
        return VqsvBattleRenderer.sourceBattleActorY(scene, bl);
    }

    private static int battleSpriteAnchor(int n, int n2, int n3, int n4, boolean bl) {
        int n5;
        if (n < 0) {
            return n3;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        int[] nArray = spriteAnimator.animationBounds(Math.max(0, n2));
        if (nArray == null) {
            return n3;
        }
        int n6 = bl ? nArray[0] : nArray[1];
        int n7 = n5 = bl ? nArray[2] : nArray[3];
        if (bl) {
            return n3 + (n4 - n5) / 2 - n6;
        }
        return n3 + (n4 - n5) - n6;
    }

    private static void drawBattleSprite(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        VqsvBattleRenderer.drawBattleSprite(graphics2D, n, n2, n3, n4, n5, n6, n7, 0, 0);
    }

    private static void drawBattleSprite(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
        if (n < 0) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(Math.max(0, n8));
        spriteAnimator.setCursorClamped(n9);
        spriteAnimator.drawAligned(graphics2D, n2, n3, n4, n5, n6, n7);
    }

    private static void drawBattleSpriteAtSource(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, int n6) {
        if (n < 0) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(Math.max(0, n5));
        spriteAnimator.setCursorClamped(n6);
        spriteAnimator.draw(graphics2D, n2, n3, n4);
    }

    private static void drawBattlePanel(Graphics2D graphics2D, int n, int n2, int n3, int n4, boolean bl) {
        if (bl) {
            graphics2D.setColor(new Color(0, 0, 0, 150));
            graphics2D.fillRect(n, n2, n3, n4);
        }
        graphics2D.setColor(new Color(232, 244, 255));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        graphics2D.setColor(new Color(52, 88, 105));
        graphics2D.drawRect(n + 1, n2 + 1, n3 - 3, n4 - 3);
    }

    private static void drawBattleCommandBar(Graphics2D graphics2D, UiFont uiFont, int n) {
        String[][] stringArray = VqsvText.Battle.COMMAND_LABELS;
        int[] nArray = new int[]{7, 48, 88, 128, 168, 208};
        int[] nArray2 = new int[]{20, 56, 98, 137, 176, 218};
        if (n >= 0 && n < nArray2.length) {
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 31, nArray2[n], 293);
        }
        for (int i = 0; i < stringArray.length; ++i) {
            Color color = i == n ? new Color(16773482) : Color.WHITE;
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, stringArray[i][0], nArray[i], 299, 34, color);
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, stringArray[i][1], nArray[i], 309, 34, color);
        }
    }

    private static void drawBattleHudWidgets(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        VqsvBattleLevelUpView vqsvBattleLevelUpView;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("battle.ui");
        VqsvBattleRenderState vqsvBattleRenderState = VqsvBattleRenderer.battleRenderState(scene);
        VqsvBattleRenderState.UnitState unitState = vqsvBattleRenderState.enemy;
        VqsvBattleRenderState.UnitState unitState2 = vqsvBattleRenderState.player;
        boolean bl = vqsvBattleRenderState.simultaneous2v2();
        if (!bl || unitState.hp > 0) {
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 15, unitState.name, Color.WHITE, scene.battleAnimationTick);
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 16, "lv" + unitState.level, Color.WHITE, scene.battleAnimationTick);
            VqsvBattleRenderer.drawSourcePercentLayer(graphics2D, vqsvUiLayout, 42, VqsvBattleRenderer.hpPercent(unitState.hp, unitState.maxHp), 8);
            VqsvBattleRenderer.drawSourcePercentLayer(graphics2D, vqsvUiLayout, 56, VqsvBattleRenderer.hpPercent(unitState.hp, unitState.maxHp), 8);
            VqsvBattleRenderer.drawSourcePercentLayer(graphics2D, vqsvUiLayout, 14, VqsvBattleRenderer.hpPercent(unitState.hp, unitState.maxHp), 8);
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 39, unitState.hp + "/" + unitState.maxHp, new Color(16775601), scene.battleAnimationTick);
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 94 + Math.max(0, unitState.elementId), vqsvUiLayout.x(18, 92), vqsvUiLayout.y(18, 2));
            if (unitState.ownedSpecies) {
                VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 101, vqsvUiLayout.x(19, 97), vqsvUiLayout.y(19, 14));
            } else {
                VqsvBattleRenderer.clearBattleBackgroundRegion(graphics2D, scene, vqsvUiLayout.x(19, 97) - 1, vqsvUiLayout.y(19, 14) - 1, 15, 15);
            }
            VqsvBattleRenderer.drawStatusSlots(graphics2D, vqsvUiLayout.x(32, 2), vqsvUiLayout.y(32, 25), vqsvUiLayout.x(49, 10), vqsvUiLayout.y(49, 30), false, unitState.statusIconCells, unitState.statusDurationCells, unitState.statusPresentations);
        }
        String string = (vqsvBattleLevelUpView = VqsvBattleRenderer.normalP8ExpView(scene)) == null ? unitState2.name : vqsvBattleLevelUpView.name;
        int n2 = vqsvBattleLevelUpView == null ? unitState2.level : vqsvBattleLevelUpView.level;
        int n3 = vqsvBattleLevelUpView == null ? unitState2.energy : vqsvBattleLevelUpView.expValue;
        int n4 = vqsvBattleLevelUpView == null ? unitState2.maxEnergy : vqsvBattleLevelUpView.expMax;
        int n5 = vqsvBattleLevelUpView == null ? VqsvBattleRenderer.hpPercent(unitState2.energy, unitState2.maxEnergy) : vqsvBattleLevelUpView.expPercent;
        int n6 = n = vqsvBattleLevelUpView == null ? unitState2.elementId : vqsvBattleLevelUpView.elementId;
        if (!bl || unitState2.hp > 0) {
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 12, string, Color.WHITE, scene.battleAnimationTick);
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 13, "lv" + n2, Color.WHITE, scene.battleAnimationTick);
            VqsvBattleRenderer.drawSourcePercentLayer(graphics2D, vqsvUiLayout, 41, VqsvBattleRenderer.hpPercent(unitState2.hp, unitState2.maxHp), 8);
            VqsvBattleRenderer.drawSourcePercentLayer(graphics2D, vqsvUiLayout, 55, VqsvBattleRenderer.hpPercent(unitState2.hp, unitState2.maxHp), 8);
            VqsvBattleRenderer.drawSourcePercentLayer(graphics2D, vqsvUiLayout, 11, VqsvBattleRenderer.hpPercent(unitState2.hp, unitState2.maxHp), 8);
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 38, unitState2.hp + "/" + unitState2.maxHp, new Color(16775601), scene.battleAnimationTick);
            VqsvBattleRenderer.drawSourcePercentLayer(graphics2D, vqsvUiLayout, 9, n5, 8);
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 40, n3 + "/" + n4, new Color(16775601), scene.battleAnimationTick);
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 94 + Math.max(0, n), vqsvUiLayout.x(17, 139), vqsvUiLayout.y(17, 249));
            VqsvBattleRenderer.drawStatusSlots(graphics2D, vqsvUiLayout.x(26, 226), vqsvUiLayout.y(26, 221), vqsvUiLayout.x(43, 234), vqsvUiLayout.y(43, 226), true, unitState2.statusIconCells, unitState2.statusDurationCells, unitState2.statusPresentations);
        }
        if (Boolean.getBoolean("vqsv.battle.debugLog.visible")) {
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 10, vqsvBattleRenderState.log, Color.WHITE, scene.battleAnimationTick);
        }
        if (scene.battleCaptureTutorial) {
            VqsvBattleRenderer.drawBattleUiText(graphics2D, uiFont, vqsvUiLayout, 4, "B\u1eaft", new Color(16775601), scene.battleAnimationTick);
        }
    }

    private static void drawSecondaryDoubleBattleHudWidgets(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvBattleRenderState vqsvBattleRenderState = VqsvBattleRenderer.battleRenderState(scene);
        if (vqsvBattleRenderState.formationSlots.length != 4) {
            return;
        }
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("battle.ui");
        VqsvBattleRenderer.drawSecondaryEnemyHud(graphics2D, uiFont, vqsvUiLayout, vqsvBattleRenderState.formationSlots[1], 1, scene.battleAnimationTick);
        VqsvBattleRenderer.drawSecondaryPlayerHud(graphics2D, uiFont, vqsvUiLayout, vqsvBattleRenderState.formationSlots[3], 3, scene.battleAnimationTick);
    }

    private static void drawSecondaryEnemyHud(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvBattleRenderState.UnitState unitState, int n, int n2) {
        VqsvBattleRenderer.drawSecondaryCompactHud(graphics2D, uiFont, vqsvUiLayout, unitState, n, n2, 132, 0);
    }

    private static void drawSecondaryPlayerHud(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvBattleRenderState.UnitState unitState, int n, int n2) {
        VqsvBattleRenderer.drawSecondaryCompactHud(graphics2D, uiFont, vqsvUiLayout, unitState, n, n2, 0, 235);
    }

    private static void drawSecondaryCompactHud(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvBattleRenderState.UnitState unitState, int n, int n2, int n3, int n4) {
        if (unitState == null || unitState.hp <= 0) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.translate(n3, n4);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D2, 92, 0, 0);
        VqsvBattleRenderer.drawBattleUiText(graphics2D2, uiFont, vqsvUiLayout, 15, unitState.name, Color.WHITE, n2);
        VqsvBattleRenderer.drawBattleUiText(graphics2D2, uiFont, vqsvUiLayout, 16, "lv" + unitState.level, Color.WHITE, n2);
        VqsvBattleRenderer.drawSourcePercentLayer(graphics2D2, vqsvUiLayout, 42, VqsvBattleRenderer.hpPercent(unitState.hp, unitState.maxHp), 8);
        VqsvBattleRenderer.drawSourcePercentLayer(graphics2D2, vqsvUiLayout, 56, VqsvBattleRenderer.hpPercent(unitState.hp, unitState.maxHp), 8);
        VqsvBattleRenderer.drawSourcePercentLayer(graphics2D2, vqsvUiLayout, 14, VqsvBattleRenderer.hpPercent(unitState.hp, unitState.maxHp), 8);
        VqsvBattleRenderer.drawBattleUiText(graphics2D2, uiFont, vqsvUiLayout, 39, unitState.hp + "/" + unitState.maxHp, new Color(16775601), n2);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D2, 94 + Math.max(0, unitState.elementId), vqsvUiLayout.x(18, 92), vqsvUiLayout.y(18, 2));
        graphics2D2.dispose();
    }

    private static VqsvBattleRenderState battleRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleRenderState == null ? VqsvBattleRenderState.EMPTY : scene.battleRenderState;
    }

    private static VqsvBattleCatchRenderState catchRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleCatchRenderState == null ? VqsvBattleCatchRenderState.EMPTY : scene.battleCatchRenderState;
    }

    private static VqsvBattleTargetRenderState targetRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleTargetRenderState == null ? VqsvBattleTargetRenderState.EMPTY : scene.battleTargetRenderState;
    }

    private static VqsvBattleSkillRenderState skillRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleSkillRenderState == null ? VqsvBattleSkillRenderState.EMPTY : scene.battleSkillRenderState;
    }

    private static VqsvBattleShopConfirmRenderState shopConfirmRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleShopConfirmRenderState == null ? VqsvBattleShopConfirmRenderState.EMPTY : scene.battleShopConfirmRenderState;
    }

    private static VqsvBattleNoticeRenderState noticeRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleNoticeRenderState == null ? VqsvBattleNoticeRenderState.EMPTY : scene.battleNoticeRenderState;
    }

    private static VqsvBattleCommandRenderState commandRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleCommandRenderState == null ? VqsvBattleCommandRenderState.EMPTY : scene.battleCommandRenderState;
    }

    private static VqsvBattleNpcEnemyEntryRenderState npcEnemyEntryRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleNpcEnemyEntryRenderState == null ? VqsvBattleNpcEnemyEntryRenderState.EMPTY : scene.battleNpcEnemyEntryRenderState;
    }

    private static VqsvChoiceUiView choiceRenderState(VqsvGameRuntime.Scene scene) {
        return scene.battleChoiceUi == null ? VqsvChoiceUiView.EMPTY : scene.battleChoiceUi;
    }

    private static VqsvBattleLevelUpView normalP8ExpView(VqsvGameRuntime.Scene scene) {
        VqsvBattleLevelUpView vqsvBattleLevelUpView;
        VqsvBattleLevelUpView vqsvBattleLevelUpView2 = vqsvBattleLevelUpView = scene.battleLevelUpView == null ? VqsvBattleLevelUpView.EMPTY : scene.battleLevelUpView;
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.LEVEL_UP && vqsvBattleLevelUpView.visible && !vqsvBattleLevelUpView.leveled) {
            return vqsvBattleLevelUpView;
        }
        return null;
    }

    private static void drawBattleUiText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, Color color, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), VqsvBattleRenderer.sourceWidgetHeight(uiWidget), VqsvBattleRenderer.widgetTextColor(uiWidget, false, color), n2, uiWidget.b);
    }

    private static void drawSourcePercentLayer(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n4 = VqsvBattleRenderer.sourceWidgetHeight(uiWidget);
        if (n4 <= 0) {
            n4 = n3;
        }
        int n5 = Math.max(1, uiWidget.w);
        VqsvBattleRenderer.fillSourceColor(graphics2D, uiWidget.jColor, uiWidget.x, uiWidget.y, n5, n4);
        VqsvBattleRenderer.drawSourceRect(graphics2D, uiWidget.kColor, uiWidget.x, uiWidget.y, n5, n4);
        int n6 = Math.max(0, Math.min(n5, n2 * n5 / 100));
        if (n6 > 1 && n4 > 1) {
            VqsvBattleRenderer.fillSourceColor(graphics2D, uiWidget.lColor, uiWidget.x + 1, uiWidget.y + 1, n6 - 1, n4 - 1);
        }
    }

    private static void fillSourceColor(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        if (n4 <= 0 || n5 <= 0 || n >> 24 == 0) {
            return;
        }
        graphics2D.setColor(new Color(n, true));
        graphics2D.fillRect(n2, n3, n4, n5);
    }

    private static void drawSourceRect(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        if (n4 <= 0 || n5 <= 0 || n >> 24 == 0) {
            return;
        }
        graphics2D.setColor(new Color(n, true));
        graphics2D.drawRect(n2, n3, n4, n5);
    }

    private static Color battlePercentColor(int n) {
        return n > 100 ? new Color(16773536) : (n < 100 ? new Color(12114175) : Color.WHITE);
    }

    private static void drawShopBuyOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        int n2;
        VqsvChoiceUiView vqsvChoiceUiView = VqsvBattleRenderer.choiceRenderState(scene);
        int n3 = 3054715;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 15, 46, 216, 246, 466733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 12, 42, 216, 246, 13167080);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 15, 45, 210, 27, 1592911);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 15, 69, 210, 3, 15911010);
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, 12, 42, 216, 246);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "TH\u01af\u01a0NG \u0110I\u1ebeM TR\u1eacN", 22, 53, 126, Color.WHITE);
        VqsvBattleRenderer.drawModernChoiceHeaderPill(graphics2D, uiFont, (String)(vqsvChoiceUiView.size() == 0 ? "0/0" : vqsvChoiceUiView.selectedIndex + 1 + "/" + vqsvChoiceUiView.size()), 166, 51, 51, 16, n3);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 20, 76, 200, 19, 2318176);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "KIM TI\u1ec0N", 28, 81, 48, new Color(12577250));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, String.valueOf(scene.battleShopBuyMoney), 79, 81, 52, new Color(15911010));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "HUY HI\u1ec6U", 136, 81, 51, new Color(12577250));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, String.valueOf(scene.battleShopBuyBadges), 190, 81, 24, new Color(15911010));
        int n4 = vqsvChoiceUiView.visibleStart();
        for (n2 = 0; n2 < 5; ++n2) {
            n = n4 + n2;
            int n5 = 99 + n2 * 21;
            boolean bl = n < vqsvChoiceUiView.size() && n == vqsvChoiceUiView.selectedIndex;
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 20 + (bl ? 3 : 0), n5 + (bl ? 2 : 0), 196, 19, bl ? 601903 : 10867152);
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 20, n5, 196, 19, bl ? 2649957 : 15793144);
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 20, n5, 5, 19, bl ? 15911010 : n3);
            graphics2D.setColor(new Color(bl ? 15911010 : 7711401));
            graphics2D.drawRect(20, n5, 195, 18);
            if (n >= vqsvChoiceUiView.size()) continue;
            int n6 = vqsvChoiceUiView.idAt(n);
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n6);
            if (battleItemRow != null) {
                VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 258, battleItemRow.iconId, 29, n5 + 3);
            }
            VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvChoiceUiView.nameAt(n), 48, n5 + 5, 102, bl ? Color.WHITE : SOURCE_UI_TEXT, scene.battleAnimationTick);
            VqsvBattleRenderer.drawShopPricePill(graphics2D, uiFont, vqsvChoiceUiView.valueAt(n), 157, n5 + 3, 51, 14, battleItemRow == null ? 0 : battleItemRow.currencyOrType, bl);
        }
        if (vqsvChoiceUiView.size() > 5) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 218, 99, 4, 103, 2383207);
            n2 = UiScrollbarMath.thumbHeight(103, vqsvChoiceUiView.size(), 5, 9);
            n = UiScrollbarMath.thumbY(99, 103, n2, vqsvChoiceUiView.size(), 5, vqsvChoiceUiView.visibleStart());
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 217, n, 6, n2, 15911010);
        }
        n2 = vqsvChoiceUiView.size() == 0 ? -1 : vqsvChoiceUiView.idAt(vqsvChoiceUiView.selectedIndex);
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n2);
        String string = battleItemRow == null ? "" : battleItemRow.description("");
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 20, 205, 200, 46, 1592911);
        graphics2D.setColor(new Color(15911010));
        graphics2D.drawRoundRect(20, 205, 199, 45, 7, 7);
        String string2 = vqsvChoiceUiView.size() == 0 ? "Kh\u00f4ng c\u00f3 h\u00e0ng" : vqsvChoiceUiView.nameAt(vqsvChoiceUiView.selectedIndex);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string2, 28, 210, 184, new Color(15911010), scene.battleAnimationTick);
        VqsvBattleRenderer.drawFixedTinyLines(graphics2D, uiFont, string.isEmpty() ? "Ch\u1ecdn m\u00f3n h\u00e0ng \u0111\u1ec3 xem th\u00f4ng tin." : string, 28, 222, 184, 3, Color.WHITE);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 25, 264, 76, 19, "Mua", true, n3);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 140, 264, 75, 19, "Quay l\u1ea1i", false, n3);
    }

    private static void drawShopPricePill(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5, boolean bl) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, bl ? 15911010 : 1523542);
        graphics2D.setColor(new Color(bl ? 0xFFFFFF : 6924964));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 6, 6);
        String string2 = n5 == 1 ? "H " : (n5 == 2 ? "V " : "K ");
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string2 + string, n + 2, n2 + 3, n3 - 4, bl ? new Color(6047770) : Color.WHITE);
    }

    private static void drawShopConfirmOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvBattleShopConfirmRenderState vqsvBattleShopConfirmRenderState = VqsvBattleRenderer.shopConfirmRenderState(scene);
        VqsvBattleRenderer.drawShopConfirmOverlay(graphics2D, uiFont, vqsvBattleShopConfirmRenderState.quantity, vqsvBattleShopConfirmRenderState.total, vqsvBattleShopConfirmRenderState.currency, scene.battleAnimationTick);
    }

    static void drawShopConfirmOverlay(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4) {
        int n5 = 31;
        int n6 = 92;
        int n7 = 178;
        int n8 = 139;
        graphics2D.setColor(new Color(0, 16, 24, 170));
        graphics2D.fillRect(0, 36, 240, 252);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 3, n6 + 4, n7, n8, 466733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5, n6, n7, n8, 13955052);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 2, n6 + 2, n7 - 4, 28, 1592911);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 2, n6 + 29, n7 - 4, 3, 15911010);
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, n5, n6, n7, n8);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "X\u00c1C NH\u1eacN MUA", n5 + 20, n6 + 9, n7 - 40, Color.WHITE);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "S\u1ed1 l\u01b0\u1ee3ng", n5 + 10, n6 + 43, 56, SOURCE_UI_TEXT);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 64, n6 + 38, 50, 23, 0xFFFFFF);
        graphics2D.setColor(new Color(3054715));
        graphics2D.drawRoundRect(n5 + 64, n6 + 38, 49, 22, 7, 7);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, String.valueOf(n), n5 + 68, n6 + 45, 42, new Color(1592911));
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 46, 136, 38, 31, "-", false, 3054715);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 156, 136, 38, 31, "+", false, 3054715);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 11, n6 + 78, n7 - 22, 23, 2318176);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "T\u1ed5NG", n5 + 20, n6 + 85, 38, new Color(12577250));
        VqsvShopCurrencyRenderer.draw(graphics2D, uiFont, n2, n3, n5 + 70, n6 + 80, 84, 20, new Color(15911010));
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 45, 200, 64, 20, "X\u00e1c nh\u1eadn", true, 3054715);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 132, 200, 64, 20, "H\u1ee7y", false, 3054715);
    }

    private static int shopCurrencyCell(int n) {
        if (n == 1) {
            return 83;
        }
        if (n == 2) {
            return 74;
        }
        return 84;
    }

    private static void drawShopWidgetText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, Color color, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, uiWidget.x, uiWidget.y, Math.max(n2, Math.max(1, uiWidget.w)), VqsvBattleRenderer.sourceWidgetHeight(uiWidget), VqsvBattleRenderer.widgetTextColor(uiWidget, false, color), n3, uiWidget.b);
    }

    private static void drawShopSoftKeyText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n3 = n == 39 ? Math.max(1, vqsvUiLayout.x(41, 81) - uiWidget.x - 2) : Math.max(1, 240 - uiWidget.x - 43);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, uiWidget.x, uiWidget.y, n3, VqsvBattleRenderer.sourceWidgetHeight(uiWidget), VqsvBattleRenderer.widgetTextColor(uiWidget, false, SOURCE_UI_TEXT), n2, uiWidget.b);
    }

    private static void drawMsgynOptionText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n3 = vqsvUiLayout.x(5, 77);
        int n4 = Math.max(1, vqsvUiLayout.x(15, 128) - n3 - 8);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, n3, uiWidget.y, n4, VqsvBattleRenderer.sourceWidgetHeight(uiWidget), VqsvBattleRenderer.widgetTextColor(uiWidget, false, SOURCE_UI_TEXT), n2, 4);
    }

    private static void drawChoiceOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        int n2;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("choice.ui");
        VqsvChoiceUiView vqsvChoiceUiView = VqsvBattleRenderer.choiceRenderState(scene);
        if (vqsvChoiceUiView.isCatchMenu()) {
            VqsvBattleRenderer.drawCatchBallOverlay(graphics2D, uiFont, scene, vqsvChoiceUiView);
            return;
        }
        if (VqsvBattleRenderer.modernBattleChoice(vqsvChoiceUiView)) {
            VqsvBattleRenderer.drawModernBattleChoiceOverlay(graphics2D, uiFont, scene, vqsvChoiceUiView);
            return;
        }
        VqsvBattleRenderer.drawChoiceStaticWidgets(graphics2D, uiFont, vqsvUiLayout, vqsvChoiceUiView, scene.battleAnimationTick);
        int n3 = VqsvBattleRenderer.choiceAccentColor(vqsvChoiceUiView);
        int n4 = vqsvChoiceUiView.visibleStart();
        int n5 = vqsvChoiceUiView.visibleCount();
        for (int i = 0; i < n5; ++i) {
            Color color;
            n2 = n4 + i;
            boolean bl = n2 == vqsvChoiceUiView.selectedIndex;
            n = 11 + i * 5;
            int uiWidget2 = 54 + i;
            int n6 = 13 + i * 5;
            int n7 = 14 + i * 5;
            if (vqsvChoiceUiView.widgetVisible(n)) {
                VqsvBattleRenderer.drawChoiceRowPanel(graphics2D, vqsvUiLayout, n, i, bl, n3);
            }
            Color color2 = color = bl ? Color.WHITE : VqsvBattleRenderer.widgetTextColor(vqsvUiLayout.widget(n6), false, SOURCE_UI_TEXT);
            if (vqsvChoiceUiView.widgetVisible(uiWidget2) && vqsvChoiceUiView.rowIconVisible(i)) {
                VqsvBattleRenderer.drawChoiceRowIcon(graphics2D, vqsvUiLayout, vqsvChoiceUiView, i, uiWidget2, bl, n3);
            }
            if (vqsvChoiceUiView.widgetVisible(n6)) {
                VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, vqsvChoiceUiView.widgetText(n6, ""), vqsvUiLayout.x(n6, 77), vqsvUiLayout.y(n6, 97 + i * 15), vqsvUiLayout.w(n6, 72), VqsvBattleRenderer.sourceWidgetHeight(vqsvUiLayout.widget(n6)), color, scene.battleAnimationTick, vqsvUiLayout.widget(n6) == null ? 3 : vqsvUiLayout.widget((int)n6).b);
            }
            if (!vqsvChoiceUiView.widgetVisible(n7)) continue;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n7);
            int n8 = vqsvUiLayout.x(n7, 141);
            int n9 = vqsvUiLayout.y(n7, 97 + i * 15);
            int n10 = vqsvUiLayout.w(n7, 36);
            int n11 = Math.max(11, VqsvBattleRenderer.sourceWidgetHeight(uiWidget));
            VqsvBattleRenderer.drawChoiceValuePill(graphics2D, uiFont, vqsvChoiceUiView.widgetText(n7, ""), n8, n9, n10, n11, bl, n3, scene.battleAnimationTick);
        }
        if (vqsvChoiceUiView.size() > 5) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(50);
            VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 50, 72, 1208209);
            n2 = uiWidget == null ? 98 : uiWidget.y;
            int n12 = 72;
            n = vqsvChoiceUiView.scrollbarThumbY(n2, n12);
            VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(51);
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, vqsvUiLayout.x(51, 183), n, vqsvUiLayout.w(51, 4), 8, VqsvBattleRenderer.widgetFillColor(uiWidget2, false, new Color(16773482)).getRGB() & 0xFFFFFF);
        }
        if (vqsvChoiceUiView.size() == 0) {
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "...", 105, 136, 40, Color.WHITE);
        }
        String string = vqsvChoiceUiView.selectedDescription();
        if (vqsvChoiceUiView.widgetVisible(52) && (!string.isEmpty() || vqsvChoiceUiView.isCatchMenu())) {
            VqsvBattleRenderer.drawChoiceDescription(graphics2D, uiFont, vqsvUiLayout, vqsvChoiceUiView, string, scene.battleAnimationTick);
        }
        if (vqsvChoiceUiView.widgetVisible(5)) {
            VqsvBattleRenderer.drawChoiceSoftkey(graphics2D, uiFont, vqsvUiLayout, 5, vqsvChoiceUiView.widgetText(5, vqsvUiLayout.text(5, "")), true, n3);
        }
        if (vqsvChoiceUiView.widgetVisible(6)) {
            VqsvBattleRenderer.drawChoiceSoftkey(graphics2D, uiFont, vqsvUiLayout, 6, vqsvChoiceUiView.widgetText(6, vqsvUiLayout.text(6, "Quay l\u1ea1i")), false, n3);
        }
        if (vqsvChoiceUiView.widgetVisible(59)) {
            VqsvBattleRenderer.drawChoiceSoftkey(graphics2D, uiFont, vqsvUiLayout, 59, vqsvChoiceUiView.widgetText(59, vqsvUiLayout.text(59, "")), true, n3);
        }
        if (vqsvChoiceUiView.widgetVisible(60)) {
            VqsvBattleRenderer.drawChoiceSoftkey(graphics2D, uiFont, vqsvUiLayout, 60, vqsvChoiceUiView.widgetText(60, vqsvUiLayout.text(60, "Quay l\u1ea1i")), false, n3);
        }
    }

    private static void drawCatchBallOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView) {
        int n;
        int n2;
        int n3;
        int n4;
        int n5 = 15;
        int n6 = 44;
        int n7 = 210;
        int n8 = 242;
        int n9 = 14977594;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 3, n6 + 4, n7, n8, 466733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5, n6, n7, n8, 13430001);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 2, n6 + 2, n7 - 4, 28, 4797800);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 2, n6 + 29, n7 - 4, 3, n9);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5, n6 + n8 - 25, n7, 25, 7032195);
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, n5, n6, n7, n8);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "B\u1eaft s\u1ee7ng v\u1eadt", n5 + 9, n6 + 9, 105, Color.WHITE);
        VqsvBattleRenderer.drawModernChoiceHeaderPill(graphics2D, uiFont, (String)(vqsvChoiceUiView.size() == 0 ? "0 b\u00f3ng" : vqsvChoiceUiView.size() + " lo\u1ea1i"), n5 + 132, n6 + 7, 61, 16, n9);
        VqsvBattleRenderState.UnitState unitState = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).enemy;
        String string = unitState.name == null || unitState.name.isEmpty() ? "M\u1ee5c ti\u00eau hoang d\u00e3" : unitState.name;
        int n10 = unitState.maxHp <= 0 ? 100 : Math.max(0, Math.min(100, unitState.hp * 100 / unitState.maxHp));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 23, 77, 194, 18, 1523542);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 23, 77, 5, 18, n9);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string, 32, 81, 112, Color.WHITE, scene.battleAnimationTick);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "HP " + n10 + "%", 166, 81, 45, n10 <= 25 ? new Color(16748925) : new Color(10414784));
        int n11 = vqsvChoiceUiView.visibleStart();
        for (n4 = 0; n4 < 5; ++n4) {
            n3 = n11 + n4;
            n2 = 99 + n4 * 23;
            n = n3 < vqsvChoiceUiView.size() && n3 == vqsvChoiceUiView.selectedIndex ? 1 : 0;
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 23 + (n != 0 ? 3 : 0), n2 + (n != 0 ? 2 : 0), 92, 21, n != 0 ? 1840423 : 11196383);
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 23, n2, 92, 21, n != 0 ? 6900352 : 15399162);
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 23, n2, 5, 21, n != 0 ? 16763231 : n9);
            graphics2D.setColor(new Color(n != 0 ? 16763231 : 8105657));
            graphics2D.drawRect(23, n2, 91, 20);
            if (n3 >= vqsvChoiceUiView.size()) continue;
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 31, n2 + 3, 16, 16, n != 0 ? 0xFFD77D : 12969965);
            VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 258, vqsvChoiceUiView.iconAt(n3), 33, n2 + 5);
            VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvChoiceUiView.nameAt(n3), 52, n2 + 6, 56, n != 0 ? Color.WHITE : SOURCE_UI_TEXT, scene.battleAnimationTick);
        }
        if (vqsvChoiceUiView.size() > 5) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 116, 99, 3, 113, 2975104);
            n4 = UiScrollbarMath.thumbHeight(113, vqsvChoiceUiView.size(), 5, 9);
            n3 = UiScrollbarMath.thumbY(99, 113, n4, vqsvChoiceUiView.size(), 5, vqsvChoiceUiView.visibleStart());
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 115, n3, 5, n4, 16763231);
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 121, 99, 96, 113, 1523542);
        graphics2D.setColor(new Color(16763231));
        graphics2D.drawRoundRect(121, 99, 95, 112, 8, 8);
        String string2 = vqsvChoiceUiView.size() == 0 ? "Kh\u00f4ng c\u00f3 b\u00f3ng" : vqsvChoiceUiView.nameAt(vqsvChoiceUiView.selectedIndex);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string2, 129, 105, 80, new Color(0xFFD77D), scene.battleAnimationTick);
        n3 = Math.abs(scene.battleAnimationTick % 24 - 12);
        n2 = 169;
        n = 141;
        graphics2D.setColor(new Color(228, 138, 58, 55 + (12 - n3) * 8));
        graphics2D.fillOval(n2 - 19, n - 19, 38, 38);
        graphics2D.setColor(new Color(255, 201, 95, 120));
        graphics2D.drawOval(n2 - 15 - n3 / 3, n - 15 - n3 / 3, 30 + n3 * 2 / 3, 30 + n3 * 2 / 3);
        if (vqsvChoiceUiView.size() > 0) {
            VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 258, vqsvChoiceUiView.iconAt(vqsvChoiceUiView.selectedIndex), n2 - 6, n - 6 - (12 - n3) / 4);
        }
        String string3 = vqsvChoiceUiView.size() == 0 ? "--" : vqsvChoiceUiView.valueAt(vqsvChoiceUiView.selectedIndex);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "T\u1ef7 l\u1ec7 b\u1eaft", 129, 166, 80, new Color(12181480));
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string3, 129, 179, 80, new Color(16763231));
        int n12 = VqsvBattleRenderer.parsePercent(string3);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 131, 195, 76, 6, 665397);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 132, 196, Math.max(0, Math.min(74, n12 * 74 / 100)), 4, n12 >= 70 ? 5687690 : (n12 >= 35 ? 16763231 : 14641243));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 23, 216, 194, 38, 2904934);
        graphics2D.setColor(new Color(9226195));
        graphics2D.drawRect(23, 216, 193, 37);
        String string4 = vqsvChoiceUiView.selectedDescription();
        if (string4.isEmpty()) {
            string4 = "Kh\u00f4ng c\u00f3 b\u00f3ng ph\u00f9 h\u1ee3p.";
        }
        VqsvBattleRenderer.drawFixedTinyLines(graphics2D, uiFont, string4, 31, 221, 178, 3, Color.WHITE);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 34, 263, 72, 19, vqsvChoiceUiView.action, true, n9);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 137, 263, 69, 19, vqsvChoiceUiView.backAction, false, n9);
    }

    private static int parsePercent(String string) {
        if (string == null) {
            return 0;
        }
        try {
            return Math.max(0, Math.min(100, Integer.parseInt(string.replace("%", "").trim())));
        }
        catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }

    private static void drawFixedTinyLines(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, Color color) {
        List<String> list = VqsvBattleRenderer.wrapPetStateText(uiFont, TextBox.decodeMojibake(string), n3);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, n3, n4 * 10);
        for (int i = 0; i < Math.min(n4, list.size()); ++i) {
            String string2 = list.get(i);
            if (i == n4 - 1 && list.size() > n4) {
                string2 = VqsvBattleRenderer.fitTinyBattleText(uiFont, string2 + "...", n3);
            }
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string2, n, n2 + i * 10, n3, color);
        }
        graphics2D.setClip(shape);
    }

    private static void drawModernBattleChoiceOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView) {
        int n;
        int n2;
        int n3;
        int n4 = 23;
        int n5 = 50;
        int n6 = 194;
        int n7 = 232;
        int n8 = VqsvBattleRenderer.choiceAccentColor(vqsvChoiceUiView);
        boolean bl = vqsvChoiceUiView.isCatchMenu();
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 + 3, n5 + 4, n6, n7, 466733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4, n5, n6, n7, 12181480);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 + 2, n5 + 2, n6 - 4, 30, 1064790);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 + 2, n5 + 31, n6 - 4, 2, 16773482);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4, n5 + n7 - 25, n6, 25, 2792387);
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, n4, n5, n6, n7);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, bl ? "B\u00d3NG B\u1eaeT" : "H\u00c0NH TRANG TR\u1eacN", n4 + 8, n5 + 8, 112, Color.WHITE);
        VqsvBattleRenderer.drawModernChoiceHeaderPill(graphics2D, uiFont, (String)(vqsvChoiceUiView.size() == 0 ? "0/0" : vqsvChoiceUiView.selectedIndex + 1 + "/" + vqsvChoiceUiView.size()), n4 + 128, n5 + 7, 50, 16, n8);
        int n9 = 32;
        int n10 = 88;
        int n11 = 176;
        int n12 = 21;
        int n13 = 23;
        int n14 = vqsvChoiceUiView.visibleStart();
        int n15 = vqsvChoiceUiView.visibleCount();
        for (n3 = 0; n3 < 5; ++n3) {
            n2 = n14 + n3;
            n = n10 + n3 * n13;
            if (n3 >= n15 || n2 >= vqsvChoiceUiView.size()) {
                VqsvBattleRenderer.drawModernChoiceEmptyRow(graphics2D, n9, n, n11, n12);
                continue;
            }
            VqsvBattleRenderer.drawModernChoiceRow(graphics2D, uiFont, scene, vqsvChoiceUiView, n3, n2, n9, n, n11, n12, n8);
        }
        if (vqsvChoiceUiView.size() > 5) {
            n3 = 211;
            n2 = 88;
            n = 113;
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3, n2, 4, n, 1208209);
            int n16 = UiScrollbarMath.thumbHeight(n, vqsvChoiceUiView.size(), 5, 9);
            int n17 = UiScrollbarMath.thumbY(n2, n, n16, vqsvChoiceUiView.size(), 5, vqsvChoiceUiView.visibleStart());
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3 - 1, n17, 6, n16, 16773482);
        }
        VqsvBattleRenderer.drawModernChoiceDescription(graphics2D, uiFont, scene, vqsvChoiceUiView, n8);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 42, 254, 66, 20, vqsvChoiceUiView.action, true, n8);
        VqsvBattleRenderer.drawModernChoiceSoftkey(graphics2D, uiFont, 138, 254, 60, 20, vqsvChoiceUiView.backAction, false, n8);
    }

    private static void drawModernChoiceHeaderPill(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 16773482);
        graphics2D.setColor(new Color(n5));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 7, 7);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n + 2, n2 + 4, n3 - 4, new Color(6309911));
    }

    private static void drawModernChoiceRow(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        boolean bl;
        int n8;
        boolean bl2 = n2 == vqsvChoiceUiView.selectedIndex;
        int n9 = n8 = bl2 ? VqsvBattleRenderer.darkerColor(n7) : 15267834;
        if (bl2) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3 + 3, n4 + 3, n5, n6, 601920);
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3, n4, n5, n6, n8);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3, n4, 5, n6, bl2 ? 16773482 : n7);
        graphics2D.setColor(new Color(bl2 ? 16773482 : 5018021));
        graphics2D.drawRect(n3, n4, n5 - 1, n6 - 1);
        if (bl2) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3 + 5, n4 + 1, n5 - 6, 2, 16773482);
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3 + 8, n4 + 3, 16, 16, bl2 ? 16773482 : 13430003);
        graphics2D.setColor(new Color(1523542));
        graphics2D.drawRect(n3 + 8, n4 + 3, 15, 15);
        String string = vqsvChoiceUiView.rowIconResource(n);
        boolean bl3 = bl = !string.isEmpty() && UnifiedItemIconRenderer.draw(graphics2D, string, n3 + 10, n4 + 5, 12, 12);
        if (!bl && vqsvChoiceUiView.rowIconVisible(n)) {
            VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 258, vqsvChoiceUiView.rowIconCell(n), n3 + 10, n4 + 5);
        }
        Color color = bl2 ? Color.WHITE : SOURCE_UI_TEXT;
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvChoiceUiView.nameAt(n2), n3 + 30, n4 + 6, 92, color, scene.battleAnimationTick);
        VqsvBattleRenderer.drawModernChoiceValue(graphics2D, uiFont, vqsvChoiceUiView.valueAt(n2), n3 + 128, n4 + 4, 42, 14, bl2, n7, scene.battleAnimationTick);
    }

    private static void drawModernChoiceEmptyRow(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 13298417);
        graphics2D.setColor(new Color(9159118));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
    }

    private static void drawModernChoiceValue(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, boolean bl, int n5, int n6) {
        int n7 = bl ? 16773482 : 1523542;
        graphics2D.setColor(new Color(n7));
        graphics2D.fillRoundRect(n, n2, n3, n4, 6, 6);
        graphics2D.setColor(new Color(bl ? 0xFFFFFF : n5));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 6, 6);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, n + 2, n2 + 1, n3 - 4, n4 - 1, bl ? new Color(7162646) : Color.WHITE, n6, 4);
    }

    private static void drawModernChoiceDescription(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView, int n) {
        int n2 = 32;
        int n3 = 208;
        int n4 = 176;
        int n5 = 37;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 2, n3 + 2, n4, n5, 466733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, n4, n5, 1523542);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, 5, n5, n);
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, n2, n3, n4, n5);
        String string = vqsvChoiceUiView.size() == 0 ? "Ch\u01b0a c\u00f3 v\u1eadt ph\u1ea9m" : vqsvChoiceUiView.nameAt(vqsvChoiceUiView.selectedIndex);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string, n2 + 10, n3 + 4, n4 - 20, new Color(16773482), scene.battleAnimationTick);
        String string2 = vqsvChoiceUiView.selectedDescription();
        if (string2.isEmpty()) {
            string2 = vqsvChoiceUiView.isCatchMenu() ? "Ch\u1ecdn b\u00f3ng \u0111\u1ec3 b\u1eaft s\u1ee7ng v\u1eadt." : "Ch\u1ecdn \u0111\u1ea1o c\u1ee5 \u0111\u1ec3 s\u1eed d\u1ee5ng trong tr\u1eadn.";
        }
        List<String> list = VqsvBattleRenderer.wrapPetStateText(uiFont, TextBox.decodeMojibake(string2), n4 - 20);
        int n6 = 10;
        int n7 = 2;
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n2 + 10, n3 + 15, n4 - 20, n5 - 17);
        for (int i = 0; i < n7 && i < list.size(); ++i) {
            String string3 = list.get(i);
            if (i == n7 - 1 && list.size() > n7) {
                string3 = VqsvBattleRenderer.fitTinyBattleText(uiFont, string3 + "...", n4 - 20);
            }
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string3, n2 + 10, n3 + 15 + i * n6, n4 - 20, Color.WHITE);
        }
        graphics2D.setClip(shape);
    }

    private static void drawModernChoiceSoftkey(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4, String string, boolean bl, int n5) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3, n4, 731192);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, bl ? n5 : 12049638);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3 - 4, 2, bl ? 6276831 : 14939898);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + n4 - 4, n3 - 4, 2, bl ? 876414 : 7450301);
        graphics2D.setColor(new Color(bl ? 16773482 : 3432558));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, n + 2, n2, n3 - 4, n4, bl ? Color.WHITE : SOURCE_UI_TEXT, 0, 4);
    }

    private static boolean modernBattleChoice(VqsvChoiceUiView vqsvChoiceUiView) {
        String string = TextBox.decodeMojibake(vqsvChoiceUiView.title);
        return vqsvChoiceUiView.isCatchMenu() || "\u0110\u1ea1o c\u1ee5".equals(string);
    }

    private static void drawChoiceStaticWidgets(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvChoiceUiView vqsvChoiceUiView, int n) {
        int n2 = VqsvBattleRenderer.choiceAccentColor(vqsvChoiceUiView);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 4, 8, 731192);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 2, 160, 7981013);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 3, 14, 2067892);
        VqsvBattleRenderer.drawSourceWidgetCell(graphics2D, vqsvUiLayout, 1, false, false);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 7, 82, 11067369);
        int n3 = vqsvUiLayout.x(4, 45);
        int n4 = vqsvUiLayout.y(4, 70);
        int n5 = vqsvUiLayout.w(4, 150);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3, n4, n5, 12, n2);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3, n4 + 11, n5, 2, 16773482);
        if (vqsvChoiceUiView.widgetVisible(8)) {
            VqsvBattleRenderer.drawChoiceText(graphics2D, uiFont, vqsvUiLayout, 8, vqsvChoiceUiView.widgetText(8, ""), Color.WHITE, n);
        }
        if (vqsvChoiceUiView.widgetVisible(9)) {
            VqsvBattleRenderer.drawChoiceText(graphics2D, uiFont, vqsvUiLayout, 9, vqsvChoiceUiView.widgetText(9, ""), Color.WHITE, n);
        }
    }

    private static void drawChoiceText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, Color color, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, vqsvUiLayout.x(n, 0), vqsvUiLayout.y(n, 0), vqsvUiLayout.w(n, 1), VqsvBattleRenderer.sourceWidgetHeight(uiWidget), VqsvBattleRenderer.widgetTextColor(uiWidget, false, color), n2, uiWidget == null ? 0 : uiWidget.b);
    }

    private static void drawChoiceDescription(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvChoiceUiView vqsvChoiceUiView, String string, int n) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(52);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(53);
        int n2 = vqsvUiLayout.x(52, 52);
        int n3 = vqsvUiLayout.y(52, 174);
        int n4 = vqsvUiLayout.w(52, 136);
        int n5 = Math.max(26, vqsvUiLayout.bandHeight(52, 29));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 2, n3 + 2, n4, n5, 466733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, n4, n5, 1523542);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 2, n3 + 2, 43, 12, VqsvBattleRenderer.choiceAccentColor(vqsvChoiceUiView));
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, n2, n3, n4, n5);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, vqsvChoiceUiView.isCatchMenu() ? "B\u00f3ng" : "Chi ti\u1ebft", n2 + 6, n3 + 3, 38, Color.WHITE);
        int n6 = vqsvUiLayout.x(53, 57);
        int n7 = vqsvUiLayout.y(53, 180);
        int n8 = vqsvUiLayout.w(53, 125);
        int n9 = Math.max(12, VqsvBattleRenderer.sourceWidgetHeight(uiWidget2));
        List<String> list = VqsvBattleRenderer.wrapPetStateText(uiFont, TextBox.decodeMojibake(string == null ? "" : string), n8);
        int n10 = 10;
        int n11 = Math.max(1, n9 / n10);
        int n12 = Math.max(0, list.size() - n11);
        int n13 = n12 == 0 ? 0 : Math.max(0, n) / 48 % (n12 + 1);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n6, n7, n8, n9);
        for (int i = 0; i < n11 && n13 + i < list.size(); ++i) {
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, list.get(n13 + i), n6, n7 + i * n10, n8, Color.WHITE);
        }
        graphics2D.setClip(shape);
    }

    private static void drawChoiceRowPanel(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, boolean bl, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n4 = vqsvUiLayout.x(n, 54);
        int n5 = vqsvUiLayout.y(n, 95 + n2 * 15);
        int n6 = vqsvUiLayout.w(n, 128);
        int n7 = Math.max(13, VqsvBattleRenderer.sourceWidgetHeight(uiWidget));
        if (bl) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 + 3, n5 + 3, n6, n7, 601920);
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4, n5, n6, n7, bl ? VqsvBattleRenderer.darkerColor(n3) : 13823733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4, n5, 4, n7, bl ? 16773482 : n3);
        if (bl) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 + 4, n5 + 1, n6 - 5, 2, 16773482);
        }
        graphics2D.setColor(new Color(bl ? 16773482 : 5018021));
        graphics2D.drawRect(n4, n5, n6 - 1, n7 - 1);
    }

    private static void drawChoiceRowIcon(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, VqsvChoiceUiView vqsvChoiceUiView, int n, int n2, boolean bl, int n3) {
        boolean bl2;
        int n4 = vqsvUiLayout.x(n2, 54);
        int n5 = vqsvUiLayout.y(n2, 95 + n * 15);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 - 2, n5 - 2, 17, 17, bl ? 16773482 : VqsvBattleRenderer.lighterColor(n3));
        graphics2D.setColor(new Color(1523542));
        graphics2D.drawRect(n4 - 2, n5 - 2, 16, 16);
        String string = vqsvChoiceUiView.rowIconResource(n);
        boolean bl3 = bl2 = !string.isEmpty() && UnifiedItemIconRenderer.draw(graphics2D, string, n4, n5, 13, 13);
        if (!bl2) {
            VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 258, vqsvChoiceUiView.rowIconCell(n), n4, n5);
        }
    }

    private static void drawChoiceValuePill(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, boolean bl, int n5, int n6) {
        int n7 = bl ? 16773482 : 1523542;
        int n8 = bl ? 7162646 : 0xFFFFFF;
        graphics2D.setColor(new Color(n7));
        graphics2D.fillRoundRect(n - 2, n2 - 1, n3 + 4, n4 + 1, 6, 6);
        graphics2D.setColor(new Color(bl ? 0xFFFFFF : n5));
        graphics2D.drawRoundRect(n - 2, n2 - 1, n3 + 3, n4, 6, 6);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, n, n2, n3, n4, new Color(n8), n6, 4);
    }

    private static void drawChoiceSoftkey(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, boolean bl, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n3 = vqsvUiLayout.x(n, bl ? 47 : 147);
        int n4 = vqsvUiLayout.y(n, 235);
        int n5 = vqsvUiLayout.w(n, 48);
        int n6 = Math.max(15, VqsvBattleRenderer.sourceWidgetHeight(uiWidget));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3 + 2, n4 + 2, n5, n6, 731192);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3, n4, n5, n6, bl ? n2 : 12049638);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3 + 2, n4 + 2, n5 - 4, 2, bl ? 6276831 : 14939898);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n3 + 2, n4 + n6 - 4, n5 - 4, 2, bl ? 876414 : 7450301);
        graphics2D.setColor(new Color(bl ? 16773482 : 3432558));
        graphics2D.drawRect(n3, n4, n5 - 1, n6 - 1);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, n3 + 2, n4, Math.max(1, n5 - 4), n6, bl ? Color.WHITE : SOURCE_UI_TEXT, 0, 4);
    }

    private static void drawChoiceFrame(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        graphics2D.setColor(new Color(15267071));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        graphics2D.setColor(new Color(3432558));
        graphics2D.drawRect(n + 1, n2 + 1, n3 - 3, n4 - 3);
    }

    private static int choiceAccentColor(VqsvChoiceUiView vqsvChoiceUiView) {
        String string = TextBox.decodeMojibake(vqsvChoiceUiView.title);
        if ("Pokemon ball".equals(string)) {
            return 12077650;
        }
        if ("\u0110\u1ea1o c\u1ee5".equals(string)) {
            return 1277345;
        }
        return 1208209;
    }

    private static void drawSourceWidgetFill(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget != null) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), vqsvUiLayout.bandHeight(n, n2), VqsvBattleRenderer.widgetFillColor(uiWidget, false, new Color(n3)).getRGB() & 0xFFFFFF);
        }
    }

    private static void drawSourceWidgetCell(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, boolean bl, boolean bl2) {
        int n2;
        int n3;
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        if (bl) {
            n3 = bl2 ? uiWidget.altId : uiWidget.imageId;
            n2 = bl2 ? uiWidget.altMode : uiWidget.imageMode;
        } else {
            n3 = bl2 ? uiWidget.imageId : uiWidget.altId;
            int n4 = n2 = bl2 ? uiWidget.imageMode : uiWidget.altMode;
        }
        if (n3 < 0) {
            n3 = uiWidget.imageId >= 0 ? uiWidget.imageId : uiWidget.altId;
            int n5 = n2 = uiWidget.imageId >= 0 ? uiWidget.imageMode : uiWidget.altMode;
        }
        if (n3 < 0) {
            return;
        }
        if (n2 == 3) {
            VqsvBattleRenderer.drawBattleUiStateTopLeft(graphics2D, n3, uiWidget.x, uiWidget.y);
        } else {
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, n3, uiWidget.x, uiWidget.y);
        }
    }

    static void renderPetStateOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, boolean bl) {
        int n;
        VqsvChoiceUiView vqsvChoiceUiView = VqsvBattleRenderer.choiceRenderState(scene).withVisibleRows(6);
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("petstate.ui");
        VqsvBattleRenderer.drawPetStateStaticWidgets(graphics2D, uiFont, vqsvUiLayout, scene, vqsvChoiceUiView);
        VqsvBattleRenderer.drawPetStatePageTabs(graphics2D, uiFont, scene);
        VqsvBattleRenderer.drawPetStateArrows(graphics2D, vqsvUiLayout, vqsvChoiceUiView);
        for (n = 0; n < 6; ++n) {
            VqsvBattleRenderer.drawPetStateRow(graphics2D, uiFont, vqsvUiLayout, scene, vqsvChoiceUiView, n);
        }
        if (vqsvChoiceUiView.size() == 0) {
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "...", 43, 131, 66, SOURCE_UI_TEXT);
        }
        VqsvBattleRenderer.drawPetStateDetails(graphics2D, uiFont, vqsvUiLayout, scene, vqsvChoiceUiView);
        n = VqsvBattleRenderer.petstateUiTick(scene);
        String string = bl ? "Xu\u1ea5t chi\u1ebfn" : vqsvUiLayout.text(64, "X\u00e1c \u0111\u1ecbnh");
        String string2 = vqsvChoiceUiView.action;
        if (string2 == null || string2.isEmpty()) {
            string2 = scene.battleMenuAction == null || scene.battleMenuAction.isEmpty() ? string : scene.battleMenuAction;
        }
        VqsvBattleRenderer.drawPetStateSoftkey(graphics2D, uiFont, 42, 263, 64, 22, string2, true, n);
        VqsvBattleRenderer.drawPetStateSoftkey(graphics2D, uiFont, 144, 263, 56, 22, vqsvUiLayout.text(76, "Quay l\u1ea1i"), false, n);
    }

    static void renderQualityUpgradeOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        boolean bl;
        graphics2D.setColor(new Color(133390));
        graphics2D.fillRoundRect(5, 34, 230, 255, 12, 12);
        graphics2D.setColor(new Color(597803));
        graphics2D.fillRoundRect(7, 36, 226, 251, 10, 10);
        graphics2D.setColor(new Color(2850711));
        graphics2D.drawRoundRect(7, 36, 225, 250, 10, 10);
        graphics2D.setColor(new Color(1195344));
        graphics2D.fillRoundRect(9, 38, 222, 29, 8, 8);
        graphics2D.fillRect(9, 57, 222, 10);
        graphics2D.setColor(new Color(14133555));
        graphics2D.fillRect(12, 65, 216, 2);
        int n = scene.qualityUpgradeResult == null ? (scene.qualityUpgradeMain == null ? 0 : scene.qualityUpgradeMain.quality) : scene.qualityUpgradeResult.qualityBefore;
        int n2 = scene.qualityUpgradeResult == null ? Math.min(5, n + 1) : scene.qualityUpgradeResult.qualityAfter;
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "N\u00c2NG PH\u1ea8M  +" + n + "  \u2192  +" + n2, 35, 46, 170, new Color(16180643));
        if (scene.qualityUpgradePickerVisible) {
            VqsvBattleRenderer.renderQualityUpgradePicker(graphics2D, uiFont, scene);
            return;
        }
        PetState petState = scene.qualityUpgradeMain;
        VqsvBattleRenderer.drawQualityFodderCard(graphics2D, uiFont, scene, VqsvBattleRenderer.referencePet(scene.qualityUpgradeFodders[0]), 11, 78, 53, 97, "PH\u00d4I 1", scene.qualityUpgradeFocus == 0, scene.qualityUpgradePhase == 2);
        VqsvBattleRenderer.drawQualityFodderCard(graphics2D, uiFont, scene, VqsvBattleRenderer.referencePet(scene.qualityUpgradeFodders[1]), 176, 78, 53, 97, "PH\u00d4I 2", scene.qualityUpgradeFocus == 1, scene.qualityUpgradePhase == 2);
        int n3 = scene.qualityUpgradeResult == null ? n : n2;
        VqsvBattleRenderer.drawQualityMainCard(graphics2D, uiFont, scene, petState, 70, 72, 100, 113, n3, scene.qualityUpgradePhase);
        if (scene.qualityUpgradePhase == 1) {
            VqsvBattleRenderer.drawQualityCharging(graphics2D, scene);
        } else if (scene.qualityUpgradePhase == 2 && scene.qualityUpgradeResult != null) {
            VqsvBattleRenderer.drawQualityResultEffect(graphics2D, scene);
        }
        VqsvBattleRenderer.drawQualityStars(graphics2D, n, n2, scene);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "X\u00c1C SU\u1ea4T TH\u00c0NH C\u00d4NG", 12, 207, 216, new Color(0x88C8D8));
        int n4 = scene.qualityUpgradeRateBasisPoints;
        VqsvBattleRenderer.drawSegmentedQualityBar(graphics2D, n4);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, VqsvBattleRenderer.qualityPercent(n4), 188, 217, 40, new Color(n4 > 0 ? 15981170 : 8360858));
        boolean bl2 = VqsvBattleRenderer.qualityUpgradeResultReady(scene);
        if (scene.qualityUpgradePhase == 2) {
            String string;
            String string2 = !bl2 ? "\u0110ANG X\u00c1C \u0110\u1ecaNH..." : (string = scene.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.SUCCESS ? "TH\u00c0NH C\u00d4NG  +" + scene.qualityUpgradeResult.qualityAfter : "TH\u1ea4T B\u1ea0I  C\u00d2N +" + scene.qualityUpgradeResult.qualityAfter);
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, 12, 237, 216, new Color(!bl2 ? 10406871 : (scene.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.SUCCESS ? 6939818 : 0xFF8088)));
        } else {
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Th\u00e0nh c\u00f4ng: +" + Math.min(5, n + 1) + "   |   Th\u1ea5t b\u1ea1i: +" + Math.max(1, n - 1), 12, 237, 216, new Color(10406871));
        }
        boolean bl3 = bl = n4 > 0 && petState != null && petState.quality < 5;
        graphics2D.setColor(new Color(scene.qualityUpgradeFocus == 2 && scene.qualityUpgradePhase == 0 ? (bl ? 12817711 : 4477786) : (bl ? 9137964 : 4477786)));
        graphics2D.fillRoundRect(70, 251, 100, 28, 7, 7);
        graphics2D.setColor(new Color(bl ? 16045679 : 7307656));
        graphics2D.drawRoundRect(70, 251, 99, 27, 7, 7);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, scene.qualityUpgradePhase == 1 ? "\u0110ANG C\u01af\u1edcNG H\u00d3A" : (scene.qualityUpgradePhase == 2 ? (bl2 ? "TI\u1ebeP T\u1ee4C" : "...") : "N\u00c2NG PH\u1ea8M"), 73, 259, 94, Color.WHITE);
        String string = scene.qualityUpgradeStatus == null ? "" : scene.qualityUpgradeStatus;
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, 10, 281, 220, scene.qualityUpgradePhase == 2 && scene.qualityUpgradeResult != null && scene.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.FAILURE ? new Color(16747925) : new Color(9423062));
        VqsvBattleRenderer.drawEvolutionSoftkey(graphics2D, uiFont, 1, 291, 58, 25, scene.qualityUpgradePhase == 2 && bl2 ? "Ti\u1ebfp t\u1ee5c" : (scene.qualityUpgradePhase == 0 ? "Ch\u1ecdn ph\u00f4i" : ""), 2854259);
        VqsvBattleRenderer.drawEvolutionSoftkey(graphics2D, uiFont, 181, 291, 58, 25, scene.qualityUpgradePhase == 1 || scene.qualityUpgradePhase == 2 ? "" : "Quay l\u1ea1i", 2651542);
    }

    private static void drawSegmentedQualityBar(Graphics2D graphics2D, int n) {
        int n2 = 20;
        int n3 = (int)Math.round((double)(n2 * Math.max(0, Math.min(10000, n))) / 10000.0);
        for (int i = 0; i < n2; ++i) {
            int n4 = 14 + i * 8;
            graphics2D.setColor(new Color(i < n3 ? 14002488 : 2572620));
            graphics2D.fillRoundRect(n4, 219, 6, 10, 3, 3);
            if (i >= n3) continue;
            graphics2D.setColor(new Color(16112762));
            graphics2D.fillRect(n4 + 1, 220, 4, 2);
        }
    }

    private static boolean qualityUpgradeResultReady(VqsvGameRuntime.Scene scene) {
        return scene.qualityUpgradePhase == 2 && scene.qualityUpgradeResult != null && scene.qualityUpgradeTicks >= PetQualityUpgradeAssets.resultDurationTicks(scene.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.SUCCESS);
    }

    private static void renderQualityUpgradePicker(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Ch\u1ecdn ph\u00f4i cho \u00f4 " + (scene.qualityUpgradeFocus + 1), 12, 72, 216, new Color(15849589));
        int n = scene.qualityUpgradePickerScroll;
        for (int i = 0; i < 5; ++i) {
            Object object;
            int n2 = n + i;
            int n3 = 82 + i * 34;
            boolean bl = n2 == scene.qualityUpgradePickerIndex;
            graphics2D.setColor(new Color(bl ? 1460314 : 862774));
            graphics2D.fillRoundRect(12, n3, 216, 31, 7, 7);
            graphics2D.setColor(new Color(bl ? 13738810 : 3632508));
            graphics2D.drawRoundRect(12, n3, 215, 30, 7, 7);
            if (n2 >= scene.qualityUpgradeCandidates.size()) continue;
            PetQualityUpgradeService.PetReference petReference = scene.qualityUpgradeCandidates.get(n2);
            PetState petState = petReference.pet;
            if (petState.visualSpriteId >= 0) {
                object = graphics2D.getClip();
                graphics2D.clipRect(16, n3 + 2, 34, 27);
                VqsvBattleRenderer.drawBattleSprite(graphics2D, petState.visualSpriteId, 17, n3, 32, 30, 7, 0, 0, VqsvBattleRenderer.idleCursor(petState.visualSpriteId, 0, scene.battleAnimationTick));
                graphics2D.setClip((Shape)object);
            }
            object = petReference.location == PetQualityUpgradeService.Location.ROSTER ? "\u0110\u1ed9i" : "Ng\u00e2n h\u00e0ng";
            uiFont.drawTaggedLine(graphics2D, VqsvBattleRenderer.qualityPetName(petState), 54, n3 + 4, TextBox.visibleLength(VqsvBattleRenderer.qualityPetName(petState)), 15399163);
            uiFont.drawTaggedLine(graphics2D, "Lv " + petState.level + "  |  " + petState.quality + " sao  |  " + (String)object, 54, n3 + 16, 40, 8633802);
        }
        if (scene.qualityUpgradeCandidates.isEmpty()) {
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Kh\u00f4ng c\u00f3 Pet ph\u00f4i ph\u00f9 h\u1ee3p", 20, 150, 200, new Color(16747925));
        }
        VqsvBattleRenderer.drawEvolutionSoftkey(graphics2D, uiFont, 181, 291, 58, 25, "Quay l\u1ea1i", 2651542);
    }

    private static void drawQualityMainCard(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, PetState petState, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7 = n6 == 1 ? scene.qualityUpgradeTicks / 2 & 1 : 0;
        graphics2D.setColor(new Color(132875));
        graphics2D.fillRoundRect(n - 2 - n7, n2 - 2 - n7, n3 + 4 + n7 * 2, n4 + 4 + n7 * 2, 10, 10);
        graphics2D.setColor(new Color(n6 == 1 ? 5559784 : 13673017));
        graphics2D.fillRoundRect(n, n2, n3, n4, 9, 9);
        graphics2D.setColor(new Color(863032));
        graphics2D.fillRoundRect(n + 2, n2 + 2, n3 - 4, n4 - 4, 7, 7);
        graphics2D.setColor(new Color(1457999));
        graphics2D.fillRoundRect(n + 5, n2 + 22, n3 - 10, 63, 6, 6);
        graphics2D.setColor(new Color(14068285));
        graphics2D.fillRoundRect(n + 7, n2 + 6, 28, 18, 6, 6);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "+" + n5, n + 8, n2 + 10, 26, Color.WHITE);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "PET CH\u00cdNH", n + 37, n2 + 8, n3 - 42, new Color(10801371));
        if (petState == null) {
            return;
        }
        if (petState.visualSpriteId >= 0) {
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(n + 12, n2 + 23, n3 - 24, 60);
            VqsvBattleRenderer.drawBattleSprite(graphics2D, petState.visualSpriteId, n + 12, n2 + 18, n3 - 24, 70, 7, 0, 0, VqsvBattleRenderer.idleCursor(petState.visualSpriteId, 0, scene.battleAnimationTick));
            graphics2D.setClip(shape);
        }
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, VqsvBattleRenderer.qualityPetName(petState), n + 5, n2 + 86, n3 - 10, new Color(16054778));
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Lv " + petState.level + "  |  " + n5 + " sao", n + 5, n2 + 99, n3 - 10, new Color(8567238));
    }

    private static void drawQualityFodderCard(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, PetState petState, int n, int n2, int n3, int n4, String string, boolean bl, boolean bl2) {
        graphics2D.setColor(new Color(bl ? 13870138 : 3235693));
        graphics2D.fillRoundRect(n, n2, n3, n4, 7, 7);
        graphics2D.setColor(new Color(731188));
        graphics2D.fillRoundRect(n + 2, n2 + 2, n3 - 4, n4 - 4, 5, 5);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, bl2 ? "\u0110\u00c3 D\u00d9NG" : string, n + 2, n2 + 4, n3 - 4, new Color(bl ? 16112501 : 9355982));
        if (bl2) {
            BufferedImage bufferedImage = PetQualityUpgradeAssets.STAR_STATES[0];
            if (bufferedImage != null) {
                graphics2D.drawImage(bufferedImage, n + 14, n2 + 30, 24, 24, null);
            }
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "H\u1ea5p th\u1ee5", n + 2, n2 + 69, n3 - 4, new Color(7180955));
            return;
        }
        if (petState == null) {
            graphics2D.setColor(new Color(bl ? 14002755 : 5668231));
            graphics2D.drawRoundRect(n + 12, n2 + 29, 28, 28, 6, 6);
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "+", n + 13, n2 + 34, 27, new Color(bl ? 16112501 : 7379362));
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Ch\u1ecdn", n + 2, n2 + 68, n3 - 4, new Color(7904678));
            return;
        }
        if (petState.visualSpriteId >= 0) {
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(n + 6, n2 + 18, n3 - 12, 45);
            VqsvBattleRenderer.drawBattleSprite(graphics2D, petState.visualSpriteId, n + 5, n2 + 14, n3 - 10, 54, 7, 0, 0, VqsvBattleRenderer.idleCursor(petState.visualSpriteId, 0, scene.battleAnimationTick));
            graphics2D.setClip(shape);
        }
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, VqsvBattleRenderer.qualityPetName(petState), n + 2, n2 + 65, n3 - 4, new Color(15398648));
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, petState.quality + " sao", n + 2, n2 + 80, n3 - 4, new Color(14992989));
    }

    private static void drawQualityStars(Graphics2D graphics2D, int n, int n2, VqsvGameRuntime.Scene scene) {
        VqsvBattleRenderer.drawQualityStarGroup(graphics2D, 36, 188, n, scene, false);
        graphics2D.setColor(new Color(2978184));
        graphics2D.drawLine(105, 198, 130, 198);
        graphics2D.drawLine(125, 193, 130, 198);
        graphics2D.drawLine(125, 203, 130, 198);
        VqsvBattleRenderer.drawQualityStarGroup(graphics2D, 136, 188, n2, scene, true);
    }

    private static void drawQualityStarGroup(Graphics2D graphics2D, int n, int n2, int n3, VqsvGameRuntime.Scene scene, boolean bl) {
        int n4 = Math.max(1, Math.min(5, n3));
        for (int i = 0; i < 5; ++i) {
            int n5;
            int n6 = n5 = i < n4 ? 1 : 0;
            if (bl && scene.qualityUpgradePhase == 1 && i == n4 - 1) {
                n5 = 2;
            } else if (bl && scene.qualityUpgradePhase == 0 && scene.qualityUpgradeRateBasisPoints > 0 && i == n4 - 1) {
                n5 = 2;
            } else if (bl && scene.qualityUpgradePhase == 2 && scene.qualityUpgradeResult != null) {
                if (scene.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.SUCCESS && i == scene.qualityUpgradeResult.qualityAfter - 1) {
                    n5 = 3;
                } else if (scene.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.FAILURE && i == scene.qualityUpgradeResult.qualityBefore - 1) {
                    n5 = 4;
                }
            }
            BufferedImage bufferedImage = PetQualityUpgradeAssets.STAR_STATES[n5];
            if (bufferedImage == null) continue;
            graphics2D.drawImage(bufferedImage, n + i * 14, n2, 16, 16, null);
        }
    }

    private static void drawQualityCharging(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        int n;
        int n2 = scene.qualityUpgradeTicks - 4;
        int n3 = scene.qualityUpgradeTicks - 10;
        BufferedImage bufferedImage = n2 < 0 ? null : PetQualityUpgradeAssets.timedFrame(PetQualityUpgradeAssets.ENERGY_CORE, PetQualityUpgradeAssets.ENERGY_CORE_DURATIONS_MS, n2, false);
        BufferedImage bufferedImage2 = n3 < 0 ? null : PetQualityUpgradeAssets.timedFrame(PetQualityUpgradeAssets.ENERGY_STREAM, PetQualityUpgradeAssets.ENERGY_STREAM_DURATIONS_MS, n3, false);
        BufferedImage bufferedImage3 = PetQualityUpgradeAssets.timedFrame(PetQualityUpgradeAssets.STAR_GLOW, PetQualityUpgradeAssets.STAR_GLOW_DURATIONS_MS, scene.qualityUpgradeTicks, true);
        if (bufferedImage2 != null) {
            if (scene.qualityUpgradeFodders[0] != null) {
                graphics2D.drawImage(bufferedImage2, 55, 112, 111, 132, 0, 0, bufferedImage2.getWidth(), bufferedImage2.getHeight(), null);
            }
            if (scene.qualityUpgradeFodders[1] != null) {
                graphics2D.drawImage(bufferedImage2, 185, 112, 129, 132, 0, 0, bufferedImage2.getWidth(), bufferedImage2.getHeight(), null);
            }
        }
        if (bufferedImage != null) {
            graphics2D.drawImage(bufferedImage, 96, 99, 48, 48, null);
        }
        int n4 = n = scene.qualityUpgradeMain == null ? 1 : Math.min(5, scene.qualityUpgradeMain.quality + 1);
        if (bufferedImage3 != null) {
            graphics2D.drawImage(bufferedImage3, 132 + (n - 1) * 14, 184, 24, 24, null);
        }
    }

    private static void drawQualityResultEffect(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        boolean bl = scene.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.SUCCESS;
        BufferedImage bufferedImage = PetQualityUpgradeAssets.timedFrame(bl ? PetQualityUpgradeAssets.SUCCESS : PetQualityUpgradeAssets.FAILURE, bl ? PetQualityUpgradeAssets.SUCCESS_DURATIONS_MS : PetQualityUpgradeAssets.FAILURE_DURATIONS_MS, scene.qualityUpgradeTicks, false);
        if (bufferedImage != null) {
            graphics2D.drawImage(bufferedImage, 72, 78, 96, 96, null);
        }
    }

    private static PetState referencePet(PetQualityUpgradeService.PetReference petReference) {
        return petReference == null ? null : petReference.pet;
    }

    private static String qualityPetName(PetState petState) {
        if (petState == null) {
            return "";
        }
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
        return battleSpeciesRow == null ? "Pet " + petState.speciesId : battleSpeciesRow.name("Pet " + petState.speciesId);
    }

    private static String qualityPercent(int n) {
        if (n % 100 == 0) {
            return n / 100 + "%";
        }
        return n / 100 + "," + n % 100 / 10 + "%";
    }

    static void renderEvolutionOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        EvolutionCandidate evolutionCandidate = scene.sourceEvolveNotice;
        boolean bl = evolutionCandidate != null && evolutionCandidate.kind == EvolutionCandidate.Kind.MUTATION;
        String string = bl ? "D\u1ecb ho\u00e1" : "Ti\u1ebfn h\u00f3a";
        graphics2D.setColor(new Color(0, 24, 35, 180));
        graphics2D.fillRoundRect(7, 39, 226, 249, 12, 12);
        graphics2D.setColor(new Color(13498111));
        graphics2D.fillRoundRect(9, 41, 222, 245, 10, 10);
        graphics2D.setColor(new Color(1527657));
        graphics2D.drawRoundRect(9, 41, 221, 244, 10, 10);
        graphics2D.setColor(new Color(bl ? 7819688 : 2197933));
        graphics2D.fillRoundRect(11, 43, 218, 27, 8, 8);
        graphics2D.fillRect(11, 61, 218, 9);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 27, 0, 264);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, 70, 47, 100, Color.WHITE);
        VqsvBattleRenderer.drawEvolutionPill(graphics2D, uiFont, bl ? "Nh\u00e1nh d\u1ecb h\u00f3a" : "Nh\u00e1nh th\u01b0\u1eddng", 151, 48, 69, bl ? 12159711 : 8575464, 1589074);
        int n2 = n = scene.sourceEvolvePetIndex >= 0 && scene.sourceEvolvePetIndex < scene.session.pets.roster.size() ? scene.session.pets.roster.get((int)scene.sourceEvolvePetIndex).level : 0;
        int n3 = evolutionCandidate == null ? (scene.sourceEvolvePetIndex >= 0 && scene.sourceEvolvePetIndex < scene.session.pets.roster.size() ? scene.session.pets.roster.get((int)scene.sourceEvolvePetIndex).speciesId : -1) : evolutionCandidate.currentSpeciesId;
        int n4 = VqsvBattleRenderer.speciesFormStars(n3);
        int n5 = evolutionCandidate == null ? 0 : VqsvBattleRenderer.speciesFormStars(evolutionCandidate.targetSpeciesId);
        VqsvBattleRenderer.drawEvolutionPetCard(graphics2D, uiFont, scene, 14, 74, 89, 64, evolutionCandidate == null ? VqsvBattleRenderer.currentPetName(scene) : VqsvBattleRenderer.currentName(evolutionCandidate), "Hi\u1ec7n t\u1ea1i", "Lv " + n + "  |  " + n4 + " sao", scene.sourceEvolveOldVisualId, false);
        VqsvBattleRenderer.drawEvolutionPetCard(graphics2D, uiFont, scene, 137, 74, 89, 64, evolutionCandidate == null ? "Ch\u01b0a c\u00f3" : VqsvBattleRenderer.targetName(evolutionCandidate), bl ? "D\u1ecb h\u00f3a" : "Sau ti\u1ebfn h\u00f3a", (String)(evolutionCandidate == null ? "Kh\u00f4ng c\u00f3 nh\u00e1nh" : "Lv " + n + "  |  " + n5 + " sao"), scene.sourceEvolveNewVisualId, true);
        VqsvBattleRenderer.drawEvolutionArrow(graphics2D, evolutionCandidate != null, bl);
        if (scene.sourceEvolvePhase == 1) {
            graphics2D.setColor(new Color(10, 45, 61, 220));
            graphics2D.fillRoundRect(73, 75, 94, 62, 9, 9);
            VqsvBattleRenderer.drawSourceEvolutionType0Effect(graphics2D, scene, 75, 77, 90, 59);
        }
        VqsvBattleRenderer.drawEvolutionStats(graphics2D, uiFont, scene, evolutionCandidate);
        VqsvBattleRenderer.drawEvolutionMaterials(graphics2D, uiFont, scene, evolutionCandidate);
        VqsvBattleRenderer.drawEvolutionEligibility(graphics2D, uiFont, scene, evolutionCandidate, n);
        boolean bl2 = VqsvBattleRenderer.evolutionReady(scene, evolutionCandidate, n);
        VqsvBattleRenderer.drawEvolutionSoftkey(graphics2D, uiFont, 1, 291, 49, 25, scene.sourceEvolvePhase == 1 ? "\u0110ang..." : (bl2 ? "X\u00e1c nh\u1eadn" : "Ki\u1ec3m tra"), scene.sourceEvolvePhase == 1 ? 7505034 : (bl2 ? 2857842 : 9208177));
        VqsvBattleRenderer.drawEvolutionSoftkey(graphics2D, uiFont, 190, 291, 49, 25, "Quay l\u1ea1i", 2651542);
    }

    private static void drawEvolutionPetCard(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, String string, String string2, String string3, int n5, boolean bl) {
        graphics2D.setColor(new Color(bl ? 15400435 : 0xE8F8FF));
        graphics2D.fillRoundRect(n, n2, n3, n4, 8, 8);
        graphics2D.setColor(new Color(bl ? 5811587 : 5087166));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 8, 8);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string2, n + 3, n2 + 1, n3 - 6, new Color(bl ? 2585684 : 2319745));
        if (n5 >= 0) {
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(n + 15, n2 + 13, n3 - 30, 35);
            VqsvBattleRenderer.drawBattleSprite(graphics2D, n5, n + 15, n2 + 10, n3 - 30, 40, 7, 0, 0, VqsvBattleRenderer.idleCursor(n5, 0, scene.battleAnimationTick));
            graphics2D.setClip(shape);
        }
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string, n + 4, n2 + 45, n3 - 8, new Color(1523279), scene.battleAnimationTick);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string3, n + 4, n2 + 55, n3 - 8, new Color(4355206));
    }

    private static void drawEvolutionArrow(Graphics2D graphics2D, boolean bl, boolean bl2) {
        Color color = new Color(!bl ? 10071732 : (bl2 ? 9395636 : 2923388));
        graphics2D.setColor(color);
        graphics2D.fillRoundRect(108, 99, 18, 6, 5, 5);
        int[] nArray = new int[]{124, 124, 133};
        int[] nArray2 = new int[]{94, 110, 102};
        graphics2D.fillPolygon(nArray, nArray2, 3);
        graphics2D.setColor(new Color(0xFFFFFF));
        graphics2D.drawLine(110, 100, 124, 100);
    }

    private static void drawEvolutionStats(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, EvolutionCandidate evolutionCandidate) {
        int n = 14;
        int n2 = 142;
        int n3 = 212;
        graphics2D.setColor(new Color(0xF5FDFF));
        graphics2D.fillRoundRect(n, n2, n3, 69, 7, 7);
        graphics2D.setColor(new Color(7387080));
        graphics2D.drawRoundRect(n, n2, n3 - 1, 68, 7, 7);
        graphics2D.setColor(new Color(13233651));
        graphics2D.fillRoundRect(n + 1, n2 + 1, n3 - 2, 14, 6, 6);
        graphics2D.fillRect(n + 1, n2 + 8, n3 - 2, 7);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "Ch\u1ec9 s\u1ed1", 19, 143, 49, new Color(2580080));
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Tr\u01b0\u1edbc", 69, 143, 37, new Color(2580080));
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Sau", 122, 143, 37, new Color(2580080));
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Thay \u0111\u1ed5i", 166, 143, 55, new Color(2580080));
        graphics2D.setColor(new Color(10933471));
        graphics2D.drawLine(67, n2 + 2, 67, n2 + 66);
        graphics2D.drawLine(108, n2 + 2, 108, n2 + 66);
        graphics2D.drawLine(162, n2 + 2, 162, n2 + 66);
        String[] stringArray = new String[]{"Sinh m\u1ec7nh", "S\u1ee9c m\u1ea1nh", "Ph\u00f2ng ng\u1ef1", "Linh x\u1ea3o"};
        int[] nArray = new int[]{157, 170, 183, 196};
        for (int i = 0; i < stringArray.length; ++i) {
            Object object;
            if ((i & 1) == 1) {
                graphics2D.setColor(new Color(14939898));
                graphics2D.fillRect(n + 1, nArray[i] - 1, n3 - 2, 13);
            }
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, stringArray[i], 19, nArray[i], 45, new Color(2381674));
            int n4 = VqsvBattleRenderer.statAt(scene.sourceEvolveOldStats, i);
            int n5 = evolutionCandidate == null ? 0 : VqsvBattleRenderer.statAt(scene.sourceEvolveNewStats, i);
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, String.valueOf(n4), 70, nArray[i], 35, new Color(2706778));
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, evolutionCandidate == null ? "--" : String.valueOf(n5), 123, nArray[i], 35, new Color(2706778));
            if (evolutionCandidate == null) continue;
            int n6 = n5 - n4;
            Object object2 = object = n6 > 0 ? "+" + n6 : String.valueOf(n6);
            Color color = n6 > 0 ? new Color(1673044) : (n6 < 0 ? new Color(0xC44747) : new Color(6322046));
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, (String)object, 166, nArray[i], 55, color);
        }
    }

    private static void drawEvolutionMaterials(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, EvolutionCandidate evolutionCandidate) {
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "Nguy\u00ean li\u1ec7u", 16, 213, 74, new Color(2645616));
        if (evolutionCandidate == null || evolutionCandidate.ingredients.isEmpty()) {
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "Kh\u00f4ng c\u00f3 c\u00f4ng th\u1ee9c ph\u00f9 h\u1ee3p", 91, 213, 132, new Color(9070439));
            return;
        }
        int n = Math.min(4, evolutionCandidate.ingredients.size());
        for (int i = 0; i < n; ++i) {
            String string;
            EvolutionCandidate.Ingredient ingredient = evolutionCandidate.ingredients.get(i);
            int n2 = i & 1;
            int n3 = i >> 1;
            int n4 = 14 + n2 * 107;
            int n5 = 225 + n3 * 20;
            int n6 = VqsvSourceEvolutionRuntime.materialCount(scene, ingredient.materialId);
            boolean bl = n6 >= ingredient.quantity;
            graphics2D.setColor(new Color(bl ? 15137005 : 0xFFEEEE));
            graphics2D.fillRoundRect(n4, n5, 105, 18, 6, 6);
            graphics2D.setColor(new Color(bl ? 0x55A77A : 0xC66A6A));
            graphics2D.drawRoundRect(n4, n5, 104, 17, 6, 6);
            ItemDefinition itemDefinition = VqsvSourceOps.sourceMaterialItem(ingredient.materialId);
            if (!UnifiedItemIconRenderer.draw(graphics2D, itemDefinition.iconResource, n4 + 3, n5 + 2, 13, 13)) {
                VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 258, itemDefinition.iconCell, n4 + 3, n5 + 2);
            }
            String string2 = ingredient.name.isEmpty() ? itemDefinition.name : ingredient.name;
            VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string2, n4 + 19, n5 + 1, 50, new Color(2641241), scene.battleAnimationTick + i * 13);
            String string3 = string = scene.sourceEvolvePhase > 0 ? "\u0110\u00e3 tr\u1eeb" : n6 + "/" + ingredient.quantity;
            VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n4 + 69, n5 + 1, 33, new Color(scene.sourceEvolvePhase > 0 ? 2651542 : (bl ? 1673044 : 0xC44747)));
        }
    }

    private static void drawEvolutionEligibility(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, EvolutionCandidate evolutionCandidate, int n) {
        int n2;
        boolean bl = VqsvBattleRenderer.evolutionReady(scene, evolutionCandidate, n);
        int n3 = n2 = bl ? 2326369 : 0xB45555;
        if (scene.sourceEvolvePhase == 1) {
            n2 = 2651542;
        }
        graphics2D.setColor(new Color(scene.sourceEvolvePhase == 1 ? 14807544 : (bl ? 14677736 : 0xFFE9E9)));
        graphics2D.fillRoundRect(14, 266, 212, 17, 7, 7);
        graphics2D.setColor(new Color(n2));
        graphics2D.drawRoundRect(14, 266, 211, 16, 7, 7);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, VqsvBattleRenderer.evolutionEligibilityText(scene, evolutionCandidate, n), 18, 267, 204, new Color(n2));
    }

    static boolean evolutionReady(VqsvGameRuntime.Scene scene, EvolutionCandidate evolutionCandidate, int n) {
        if (evolutionCandidate == null || !evolutionCandidate.available() || n < evolutionCandidate.requiredLevel) {
            return false;
        }
        for (EvolutionCandidate.Ingredient ingredient : evolutionCandidate.ingredients) {
            if (VqsvSourceEvolutionRuntime.materialCount(scene, ingredient.materialId) >= ingredient.quantity) continue;
            return false;
        }
        return true;
    }

    static String evolutionEligibilityText(VqsvGameRuntime.Scene scene, EvolutionCandidate evolutionCandidate, int n) {
        if (scene.sourceEvolvePhase == 1) {
            return "\u0110ang chuy\u1ec3n h\u00f3a...";
        }
        if (scene.sourceEvolveSucceeded) {
            return "Chuy\u1ec3n h\u00f3a th\u00e0nh c\u00f4ng";
        }
        if (evolutionCandidate == null || !evolutionCandidate.available()) {
            return "Kh\u00f4ng c\u00f3 nh\u00e1nh ph\u00f9 h\u1ee3p";
        }
        if (n < evolutionCandidate.requiredLevel) {
            return "C\u1ea7n c\u1ea5p " + evolutionCandidate.requiredLevel + "  (hi\u1ec7n t\u1ea1i " + n + ")";
        }
        for (EvolutionCandidate.Ingredient ingredient : evolutionCandidate.ingredients) {
            int n2 = VqsvSourceEvolutionRuntime.materialCount(scene, ingredient.materialId);
            if (n2 >= ingredient.quantity) continue;
            String string = ingredient.name.isEmpty() ? VqsvSourceOps.sourceMaterialItem((int)ingredient.materialId).name : ingredient.name;
            return "Thi\u1ebfu " + string + ": " + n2 + "/" + ingredient.quantity;
        }
        return evolutionCandidate.kind == EvolutionCandidate.Kind.MUTATION ? "\u0110\u1ee7 \u0111i\u1ec1u ki\u1ec7n d\u1ecb h\u00f3a" : "\u0110\u1ee7 \u0111i\u1ec1u ki\u1ec7n ti\u1ebfn h\u00f3a";
    }

    private static void drawEvolutionPill(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5) {
        graphics2D.setColor(new Color(n4));
        graphics2D.fillRoundRect(n, n2, n3, 15, 8, 8);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n + 2, n2 + 1, n3 - 4, new Color(n5));
    }

    private static void drawEvolutionSoftkey(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4, String string, int n5) {
        graphics2D.setColor(new Color(800070));
        graphics2D.fillRoundRect(n + 1, n2 + 1, n3, n4, 8, 8);
        graphics2D.setColor(new Color(n5));
        graphics2D.fillRoundRect(n, n2, n3, n4, 8, 8);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n + 2, n2 + 5, n3 - 4, Color.WHITE);
    }

    private static void drawSourceEvolutionType0Effect(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        int n5;
        int n6;
        int n7;
        boolean bl;
        int n8 = Math.max(0, Math.min(9, scene.sourceEvolveEffectTicks));
        boolean bl2 = n8 >= 2 && n8 < 8;
        boolean bl3 = bl = bl2 && n8 % 4 != 1 && n8 % 4 != 2;
        if (n8 >= 8) {
            bl = true;
        }
        int n9 = n7 = bl ? scene.sourceEvolveNewVisualId : scene.sourceEvolveOldVisualId;
        if (n7 < 0) {
            int n10 = n7 = bl ? scene.sourceEvolveOldVisualId : scene.sourceEvolveNewVisualId;
        }
        if (n7 < 0) {
            return;
        }
        if (bl2) {
            n6 = n8 % 2 == 1 ? 8 : 4;
            n5 = n8 % 2 == 1 ? 8 : 4;
        } else {
            n6 = n8 % 2 == 1 ? 6 : 10;
            n5 = n8 % 2 == 1 ? 5 : 2;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteAnimationFrameImage(n7, 0, 0, 0);
        if (bufferedImage == null) {
            return;
        }
        BufferedImage bufferedImage2 = VqsvBattleRenderer.sourceMultiplyAddCopy(bufferedImage, n5, 1);
        int n11 = Math.max(1, bufferedImage2.getWidth() * n6 / 10);
        int n12 = Math.max(1, bufferedImage2.getHeight() * n6 / 10);
        int n13 = n + (n3 - n11) / 2;
        int n14 = n2 + n4 - n12;
        Shape shape = graphics2D.getClip();
        Object object = graphics2D.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        graphics2D.clipRect(n, n2, n3, n4);
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics2D.drawImage(bufferedImage2, n13, n14, n11, n12, null);
        if (object == null) {
            graphics2D.getRenderingHints().remove(RenderingHints.KEY_INTERPOLATION);
        } else {
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
        }
        graphics2D.setClip(shape);
    }

    private static BufferedImage sourceMultiplyAddCopy(BufferedImage bufferedImage, int n, int n2) {
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n3 = bufferedImage.getRGB(j, i);
                if (n3 >>> 24 == 0 || n3 == 0xFFFFFF) {
                    bufferedImage2.setRGB(j, i, 0xFFFFFF);
                    continue;
                }
                int n4 = n3 >>> 24;
                int n5 = Math.min(255, (n3 >>> 16 & 0xFF) * n + n2);
                int n6 = Math.min(255, (n3 >>> 8 & 0xFF) * n + n2);
                int n7 = Math.min(255, (n3 & 0xFF) * n + n2);
                bufferedImage2.setRGB(j, i, n4 << 24 | n5 << 16 | n6 << 8 | n7);
            }
        }
        return bufferedImage2;
    }

    private static int statAt(int[] nArray, int n) {
        return nArray == null || n < 0 || n >= nArray.length ? 0 : nArray[n];
    }

    private static String currentName(EvolutionCandidate evolutionCandidate) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(evolutionCandidate.currentSpeciesId);
        return battleSpeciesRow == null ? "Pet " + evolutionCandidate.currentSpeciesId : battleSpeciesRow.name("Pet " + evolutionCandidate.currentSpeciesId);
    }

    private static String targetName(EvolutionCandidate evolutionCandidate) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(evolutionCandidate.targetSpeciesId);
        return battleSpeciesRow == null ? "Pet " + evolutionCandidate.targetSpeciesId : battleSpeciesRow.name("Pet " + evolutionCandidate.targetSpeciesId);
    }

    private static String currentPetName(VqsvGameRuntime.Scene scene) {
        if (scene.sourceEvolvePetIndex < 0 || scene.sourceEvolvePetIndex >= scene.session.pets.roster.size()) {
            return "";
        }
        int n = scene.session.pets.roster.get((int)scene.sourceEvolvePetIndex).speciesId;
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        return battleSpeciesRow == null ? "Pet " + n : battleSpeciesRow.name("Pet " + n);
    }

    private static void drawPetStateStaticWidgets(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView) {
        VqsvBattlePetStateView vqsvBattlePetStateView = VqsvBattleRenderer.selectedPetStateView(scene, vqsvChoiceUiView);
        int n = VqsvBattleRenderer.petStateAccent(vqsvBattlePetStateView == null ? -1 : vqsvBattlePetStateView.elementId);
        int n2 = VqsvBattleRenderer.petstateUiTick(scene);
        graphics2D.setColor(new Color(399396));
        graphics2D.fillRoundRect(18, 44, 208, 249, 13, 13);
        graphics2D.setColor(new Color(15333108));
        graphics2D.fillRoundRect(15, 40, 208, 249, 12, 12);
        graphics2D.setColor(new Color(VqsvBattleRenderer.darkerColor(n)));
        graphics2D.fillRoundRect(15, 40, 208, 33, 10, 10);
        graphics2D.fillRect(15, 60, 208, 13);
        graphics2D.setColor(new Color(n));
        graphics2D.fillRect(15, 70, 208, 3);
        int n3 = 43 + n2 * 3 % 148;
        graphics2D.setColor(new Color(255, 255, 255, 42));
        graphics2D.fillRoundRect(n3, 43, 24, 14, 8, 8);
        graphics2D.setColor(new Color(VqsvBattleRenderer.lighterColor(n)));
        graphics2D.drawRoundRect(15, 40, 207, 248, 12, 12);
        graphics2D.setColor(new Color(0xFFFFFF));
        graphics2D.drawRoundRect(17, 42, 203, 244, 9, 9);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 25, 81, 188, 132, 14676206);
        graphics2D.setColor(new Color(12113876));
        for (int i = 33; i < 213; i += 16) {
            graphics2D.drawLine(i, 81, i, 212);
        }
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, 25, 81, 188, 132);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 25, 216, 188, 41, 1591642);
        VqsvBattleRenderer.drawChoiceFrame(graphics2D, 25, 216, 188, 41);
        VqsvBattleRenderer.drawPetStateHeaderBackArrow(graphics2D);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, "H\u1ed2 S\u01a0 S\u1ee6NG V\u1eacT", 59, 58, 107, Color.WHITE, n2);
        String string = vqsvChoiceUiView.size() == 0 ? "0/0" : Math.max(0, vqsvChoiceUiView.selectedIndex) + 1 + "/" + vqsvChoiceUiView.size();
        VqsvBattleRenderer.drawPetStatePill(graphics2D, uiFont, string, 174, 53, 28, 14, n, 0xFFFFFF);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "\u0110\u1ed9i h\u00ecnh nhanh", 31, 218, 92, new Color(0xF7FBFF));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "ch\u1ecdn \u0111\u1ec3 xem", 128, 218, 69, new Color(10409434));
    }

    private static void drawPetStateHeaderBackArrow(Graphics2D graphics2D) {
        int[] nArray = new int[]{33, 43, 43, 51, 51, 43, 43};
        int[] nArray2 = new int[]{61, 53, 57, 57, 65, 65, 69};
        graphics2D.setColor(new Color(600892));
        graphics2D.fillPolygon(nArray, nArray2, nArray.length);
        graphics2D.setColor(new Color(16765802));
        int[] nArray3 = new int[]{35, 43, 43, 49, 49, 43, 43};
        int[] nArray4 = new int[]{61, 55, 58, 58, 64, 64, 67};
        graphics2D.fillPolygon(nArray3, nArray4, nArray3.length);
        graphics2D.setColor(new Color(0xFFFFFF));
        graphics2D.drawLine(38, 61, 48, 61);
    }

    private static void drawPetStateColorBand(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget != null) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, uiWidget.x, uiWidget.y, uiWidget.w, vqsvUiLayout.bandHeight(n, n2), VqsvBattleRenderer.widgetColor(uiWidget, false, n3, false));
        }
    }

    private static void drawPetStateWidgetCell(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n) {
        VqsvBattleRenderer.drawPetStateWidgetCell(graphics2D, vqsvUiLayout, n, false);
    }

    private static void drawPetStateWidgetCell(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, boolean bl) {
        int n2;
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n3 = bl && uiWidget.imageId >= 0 ? uiWidget.imageId : uiWidget.altId;
        int n4 = n2 = bl && uiWidget.imageId >= 0 ? uiWidget.imageMode : uiWidget.altMode;
        if (n3 < 0 && uiWidget.imageId >= 0) {
            n3 = uiWidget.imageId;
            n2 = uiWidget.imageMode;
        }
        if (n3 < 0) {
            return;
        }
        if (n2 == 3) {
            VqsvBattleRenderer.drawBattleUiStateTopLeft(graphics2D, n3, uiWidget.x, uiWidget.y);
        } else {
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, n3, uiWidget.x, uiWidget.y);
        }
    }

    private static void drawPetStateArrows(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, VqsvChoiceUiView vqsvChoiceUiView) {
        if (vqsvChoiceUiView.selectedIndex > 0) {
            VqsvBattleRenderer.drawPetStateArrow(graphics2D, 203, 225, true);
        }
        if (vqsvChoiceUiView.selectedIndex < vqsvChoiceUiView.size() - 1) {
            VqsvBattleRenderer.drawPetStateArrow(graphics2D, 203, 244, false);
        }
    }

    private static void drawPetStatePageTabs(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        PetStateDetailUiState.Page page = scene.battlePetStateDetailUi.page();
        VqsvBattleRenderer.drawPetStatePageTab(graphics2D, uiFont, "H\u1ed3 s\u01a1", 30, 73, page == PetStateDetailUiState.Page.OVERVIEW);
        VqsvBattleRenderer.drawPetStatePageTab(graphics2D, uiFont, "Ch\u1ec9 s\u1ed1", 74, 116, page == PetStateDetailUiState.Page.STATS);
        VqsvBattleRenderer.drawPetStatePageTab(graphics2D, uiFont, "\u0110\u1eb7c t\u00ednh", 117, 161, page == PetStateDetailUiState.Page.TRAITS);
        VqsvBattleRenderer.drawPetStatePageTab(graphics2D, uiFont, "K\u1ef9 n\u0103ng", 162, 207, page == PetStateDetailUiState.Page.SKILLS);
    }

    private static void drawPetStatePageTab(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, boolean bl) {
        int n3 = Math.max(1, n2 - n);
        int n4 = 11;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, 68, n3, n4, bl ? 16765802 : 11196636);
        graphics2D.setColor(new Color(bl ? 6046231 : 6134948));
        graphics2D.drawRect(n, 68, n3 - 1, n4 - 1);
        Color color = bl ? new Color(6046231) : new Color(2382443);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n + 2, 68, n3 - 4, color);
    }

    private static void drawPetStateRow(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView, int n) {
        int n2 = n % 3;
        int n3 = n / 3;
        int n4 = 32 + n2 * 60;
        int n5 = 228 + n3 * 18;
        int n6 = 52;
        int n7 = 15;
        int n8 = VqsvBattleRenderer.petStateMenuIndexForRow(vqsvChoiceUiView, n);
        boolean bl = n8 == vqsvChoiceUiView.selectedIndex;
        VqsvBattlePetStateView vqsvBattlePetStateView = VqsvBattleRenderer.petStateViewAt(scene, n);
        if (vqsvBattlePetStateView == null || !vqsvBattlePetStateView.visible) {
            VqsvBattleRenderer.drawPetStateEmptyRow(graphics2D, n4, n5, n6, n7);
            return;
        }
        int n9 = VqsvBattleRenderer.petStateAccent(vqsvBattlePetStateView.elementId);
        if (bl) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 + 2, n5 + 2, n6, n7, 466733);
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4, n5, n6, n7, bl ? VqsvBattleRenderer.darkerColor(n9) : (vqsvBattlePetStateView.alive ? 15529971 : 9413537));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4, n5, 4, n7, vqsvBattlePetStateView.active ? 5429385 : (bl ? n9 : 6662578));
        if (bl && (VqsvBattleRenderer.petstateUiTick(scene) / 4 & 1) == 0) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n4 + 5, n5 + 1, n6 - 7, 2, VqsvBattleRenderer.lighterColor(n9));
        }
        graphics2D.setColor(new Color(bl ? 16769930 : 8369846));
        graphics2D.drawRect(n4, n5, n6 - 1, n7 - 1);
        Color color = bl ? Color.WHITE : (vqsvBattlePetStateView.alive ? new Color(2116696) : new Color(0x5D6565));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, String.valueOf(Math.max(0, n8) + 1), n4 + 6, n5 + 2, 9, bl ? new Color(16769930) : new Color(10967356));
        String string = vqsvBattlePetStateView.name == null || vqsvBattlePetStateView.name.isEmpty() ? (n8 >= 0 ? vqsvChoiceUiView.nameAt(n8) : "") : vqsvBattlePetStateView.name;
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string, n4 + 16, n5 + 2, 31, color, scene.battleAnimationTick);
        VqsvBattleRenderer.drawPetStateMiniGauge(graphics2D, n4 + 16, n5 + 12, 29, 2, vqsvBattlePetStateView.hpPercent, vqsvBattlePetStateView.alive ? 5622151 : 0x8A6A6A, 10269357);
    }

    private static void drawPetStateDetails(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView) {
        VqsvBattlePetStateView vqsvBattlePetStateView = VqsvBattleRenderer.selectedPetStateView(scene, vqsvChoiceUiView);
        if (vqsvBattlePetStateView == null || !vqsvBattlePetStateView.visible) {
            return;
        }
        switch (scene.battlePetStateDetailUi.page()) {
            case STATS: {
                VqsvBattleRenderer.drawPetStateStatDetails(graphics2D, uiFont, scene, vqsvBattlePetStateView);
                return;
            }
            case TRAITS: {
                VqsvBattleRenderer.drawPetStateTraitDetails(graphics2D, uiFont, scene, vqsvBattlePetStateView);
                return;
            }
            case SKILLS: {
                VqsvBattleRenderer.drawPetStateSkillDetails(graphics2D, uiFont, scene, vqsvBattlePetStateView);
                return;
            }
        }
        VqsvBattleRenderer.drawPetStateOverview(graphics2D, uiFont, scene, vqsvBattlePetStateView);
    }

    private static void drawPetStateOverview(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvBattlePetStateView vqsvBattlePetStateView) {
        int n = VqsvBattleRenderer.petstateUiTick(scene);
        int n2 = VqsvBattleRenderer.petStateAccent(vqsvBattlePetStateView.elementId);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 29, 84, 180, 29, VqsvBattleRenderer.darkerColor(n2));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 29, 111, 180, 2, 16768889);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvBattlePetStateView.name, 36, 87, 96, Color.WHITE, n);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "H\u1ec7 " + VqsvBattleRenderer.blankAsDash(vqsvBattlePetStateView.taxonomyElementName) + "  \u2022  " + VqsvBattleRenderer.blankAsDash(vqsvBattlePetStateView.taxonomySpeciesName), 36, 99, 113, new Color(13233648));
        VqsvBattleRenderer.drawPetStatePill(graphics2D, uiFont, "Lv " + vqsvBattlePetStateView.level, 153, 87, 46, 14, VqsvBattleRenderer.lighterColor(n2), 1521991);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, 117, 76, 70, 12048853);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 32, 119, 72, 66, 15989752);
        graphics2D.setColor(new Color(n2));
        graphics2D.drawRect(30, 117, 75, 69);
        int n3 = 20 + (n % 16 < 8 ? n % 8 : 15 - n % 16);
        graphics2D.setColor(new Color(n2 >> 16 & 0xFF, n2 >> 8 & 0xFF, n2 & 0xFF, 34));
        graphics2D.fillOval(51 - n3 / 4, 133 - n3 / 4, 36 + n3 / 2, 36 + n3 / 2);
        if (vqsvBattlePetStateView.visualId >= 0) {
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(32, 119, 72, 66);
            int n4 = (n / 7 & 1) == 0 ? 0 : -1;
            VqsvBattleRenderer.drawBattleSprite(graphics2D, vqsvBattlePetStateView.visualId, 32, 112 + n4, 72, 73, 7, 0, 0, VqsvBattleRenderer.idleCursor(vqsvBattlePetStateView.visualId, 0, scene.battleAnimationTick));
            graphics2D.setClip(shape);
        }
        VqsvBattleRenderer.drawPetStateInfoChip(graphics2D, uiFont, "Chi\u1ebfn", vqsvBattlePetStateView.alive ? (vqsvBattlePetStateView.active ? "Xu\u1ea5t chi\u1ebfn" : "S\u1eb5n s\u00e0ng") : "Kh\u00f4ng th\u1ec3 chi\u1ebfn", 111, 118, 96, vqsvBattlePetStateView.alive ? 4367987 : 11752532, n);
        VqsvBattleRenderer.drawPetStateStarChip(graphics2D, uiFont, vqsvBattlePetStateView, 111, 135, 96, 14064434);
        VqsvBattleRenderer.drawPetStateInfoChip(graphics2D, uiFont, "\u0110eo", VqsvBattleRenderer.blankAsDash(vqsvBattlePetStateView.heldItemName), 111, 152, 96, 5406640, n);
        VqsvBattleRenderer.drawPetStateInfoChip(graphics2D, uiFont, "H\u00f3a", vqsvBattlePetStateView.evolutionText == null || vqsvBattlePetStateView.evolutionText.isEmpty() ? "H\u00ecnh th\u00e1i cu\u1ed1i" : VqsvBattleRenderer.compactPetStateEvolution(vqsvBattlePetStateView.evolutionText), 111, 169, 96, 8807338, n);
        VqsvBattleRenderer.drawPetStateGauge(graphics2D, 31, 191, 176, 6, vqsvBattlePetStateView.hpPercent, new Color(5293180), new Color(10204334));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "HP " + vqsvBattlePetStateView.hp + "/" + vqsvBattlePetStateView.maxHp, 33, 198, 85, new Color(2382443));
        VqsvBattleRenderer.drawPetStateGauge(graphics2D, 31, 207, 121, 3, vqsvBattlePetStateView.expPercent, new Color(5149656), new Color(11913412));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "EXP " + vqsvBattlePetStateView.expPercent + "%", 156, 203, 48, new Color(2382443));
    }

    private static void drawPetStateStatDetails(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvBattlePetStateView vqsvBattlePetStateView) {
        int n = VqsvBattleRenderer.petstateUiTick(scene);
        int n2 = VqsvBattleRenderer.petStateAccent(vqsvBattlePetStateView.elementId);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 29, 84, 180, 25, VqsvBattleRenderer.darkerColor(n2));
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvBattlePetStateView.name, 36, 88, 80, Color.WHITE, n);
        VqsvBattleRenderer.drawPetQualityStars(graphics2D, 122, 90, vqsvBattlePetStateView);
        VqsvBattleRenderer.drawPetStatePill(graphics2D, uiFont, "Lv " + vqsvBattlePetStateView.level, 164, 87, 37, 14, VqsvBattleRenderer.lighterColor(n2), 1521991);
        VqsvBattleRenderer.drawPetStateStatDashboardCard(graphics2D, uiFont, "HP", vqsvBattlePetStateView.maxHp, 30, 114, 85, 38, 5160824);
        VqsvBattleRenderer.drawPetStateStatDashboardCard(graphics2D, uiFont, "S\u1ee8C M\u1ea0NH", vqsvBattlePetStateView.attack, 121, 114, 86, 38, 0xD55D55);
        VqsvBattleRenderer.drawPetStateStatDashboardCard(graphics2D, uiFont, "PH\u00d2NG NG\u1ef0", vqsvBattlePetStateView.defense, 30, 157, 85, 38, 4886465);
        VqsvBattleRenderer.drawPetStateStatDashboardCard(graphics2D, uiFont, "LINH X\u1ea2O", vqsvBattlePetStateView.speed, 121, 157, 86, 38, 12814902);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, 200, 177, 10, 1523542);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "HP " + vqsvBattlePetStateView.hp + "/" + vqsvBattlePetStateView.maxHp, 34, 201, 76, new Color(14283762));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "EXP " + vqsvBattlePetStateView.expPercent + "%", 111, 201, 42, new Color(12181503));
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "B" + vqsvBattlePetStateView.buffCount + " / D" + vqsvBattlePetStateView.debuffCount, 157, 201, 46, new Color(vqsvBattlePetStateView.debuffCount > 0 ? 16757417 : 13101785));
    }

    private static void drawPetStateTraitDetails(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvBattlePetStateView vqsvBattlePetStateView) {
        int n = VqsvBattleRenderer.petstateUiTick(scene);
        int n2 = VqsvBattleRenderer.petStateAccent(vqsvBattlePetStateView.elementId);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, 84, 178, 27, VqsvBattleRenderer.darkerColor(n2));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, 109, 178, 2, VqsvBattleRenderer.lighterColor(n2));
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvBattlePetStateView.name, 36, 88, 74, Color.WHITE, n);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, "H\u1ec7: " + vqsvBattlePetStateView.taxonomyElementName, 114, 88, 86, new Color(12380142), n);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, "Ch\u1ee7ng: " + vqsvBattlePetStateView.taxonomySpeciesName, 36, 99, 164, new Color(12380142), n + 17);
        boolean bl = scene.battlePetStateDetailUi.traitDetail() == PetStateDetailUiState.TraitDetail.SPECIES;
        VqsvBattleRenderer.drawPetStateTraitRow(graphics2D, uiFont, "\u0110\u1eb7c t\u00ednh: " + vqsvBattlePetStateView.speciesTraitName, 113, bl, n);
        VqsvBattleRenderer.drawPetStateTraitRow(graphics2D, uiFont, "Thi\u00ean ph\u00fa: " + vqsvBattlePetStateView.physicalTraitName, 128, !bl, n);
        String string = bl ? vqsvBattlePetStateView.speciesTraitKey : vqsvBattlePetStateView.physicalTraitKey;
        String string2 = bl ? vqsvBattlePetStateView.speciesTraitDescription : vqsvBattlePetStateView.physicalTraitDescription;
        String string3 = bl ? "Ch\u1ee7ng: " + vqsvBattlePetStateView.taxonomySpeciesName : "M\u00f4 t\u1ea3 thi\u00ean ph\u00fa";
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, 148, 176, 62, 15924217);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, 148, 176, 12, bl ? 13985106 : 2980994);
        graphics2D.setColor(new Color(8239288));
        graphics2D.drawRect(30, 148, 175, 61);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, (String)(string == null || string.isEmpty() ? string3 : string3 + " " + string), 36, 150, 164, Color.WHITE, n);
        VqsvBattleRenderer.drawWrappedPetStateText(graphics2D, uiFont, string2, 36, 164, 164, 41, n);
    }

    private static void drawPetStateSkillDetails(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvBattlePetStateView vqsvBattlePetStateView) {
        int n = VqsvBattleRenderer.petstateUiTick(scene);
        int n2 = VqsvBattleRenderer.petStateAccent(vqsvBattlePetStateView.elementId);
        int n3 = 0;
        for (int n4 : vqsvBattlePetStateView.skillIds) {
            if (n4 < 0) continue;
            ++n3;
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 29, 84, 180, 25, VqsvBattleRenderer.darkerColor(n2));
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvBattlePetStateView.name, 36, 88, 93, Color.WHITE, n);
        VqsvBattleRenderer.drawPetStatePill(graphics2D, uiFont, n3 + "/5 chi\u00eau", 143, 87, 58, 14, VqsvBattleRenderer.lighterColor(n2), 1521991);
        for (int i = 0; i < 5; ++i) {
            BattleSkillRow battleSkillRow;
            int n5 = 113 + i * 19;
            int n6 = i < vqsvBattlePetStateView.skillIds.length ? vqsvBattlePetStateView.skillIds[i] : -1;
            BattleSkillRow battleSkillRow2 = battleSkillRow = n6 < 0 ? null : VqsvBattleTables.instance().skill(n6);
            if (battleSkillRow == null) {
                VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, n5, 177, 17, 13097430);
                graphics2D.setColor(new Color(10204851));
                graphics2D.drawRect(30, n5, 176, 16);
                VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, String.valueOf(i + 1), 35, n5 + 3, 9, new Color(7506827));
                VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "Ch\u01b0a trang b\u1ecb k\u1ef9 n\u0103ng", 51, n5 + 3, 116, new Color(7506827));
                continue;
            }
            int n7 = VqsvBattleRenderer.skillElementColor(battleSkillRow.elementFamily);
            int n8 = i < vqsvBattlePetStateView.skillPp.length ? Math.max(0, vqsvBattlePetStateView.skillPp[i]) : 0;
            int n9 = Math.max(1, battleSkillRow.ppMax);
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, n5, 177, 17, 16055288);
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, n5, 5, 17, n7);
            graphics2D.setColor(new Color(VqsvBattleRenderer.lighterColor(n7)));
            graphics2D.drawRect(30, n5, 176, 16);
            VqsvBattleRenderer.drawPetStateSlotBadge(graphics2D, uiFont, i + 1, 37, n5 + 2, n7);
            if (battleSkillRow.elementFamily >= 0) {
                VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 94 + battleSkillRow.elementFamily, 51, n5 + 3);
            }
            VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, battleSkillRow.name("K\u1ef9 n\u0103ng " + n6), 66, n5 + 3, 76, new Color(1855070), n + i * 11);
            String string = n8 + "/" + n9;
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, 161, n5 + 3, 41, n8 > 0 ? new Color(2584455) : new Color(11750990));
            VqsvBattleRenderer.drawPetStateMiniGauge(graphics2D, 148, n5 + 13, 54, 2, n8 * 100 / n9, n8 > 0 ? n7 : 0x9A7777, 11452348);
        }
    }

    private static void drawPetStateTraitRow(Graphics2D graphics2D, UiFont uiFont, String string, int n, boolean bl, int n2) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, n, 176, 14, bl ? 16765802 : 14282733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 30, n, 5, 14, bl ? 0xB55252 : 7254711);
        graphics2D.setColor(new Color(bl ? 6046231 : 7711401));
        graphics2D.drawRect(30, n, 175, 13);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string, 39, n + 2, 160, bl ? new Color(6046231) : new Color(2382443), n2);
    }

    private static void drawPetStateEmptyRow(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 14017503);
        graphics2D.setColor(new Color(10796733));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        VqsvBattleRenderer.drawPetStateMiniGauge(graphics2D, n + 17, n2 + 11, 29, 2, 0, 9545384, 12044743);
        VqsvBattleRenderer.drawPetStateMiniGauge(graphics2D, n + 48, n2 + 11, 14, 2, 0, 9545384, 12044743);
    }

    private static void drawPetStateMiniGauge(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, n7);
        int n8 = Math.max(0, Math.min(n3, n3 * Math.max(0, Math.min(100, n5)) / 100));
        if (n8 > 0) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n8, n4, n6);
        }
    }

    private static void drawPetStateArrow(Graphics2D graphics2D, int n, int n2, boolean bl) {
        int[] nArray;
        int[] nArray2 = new int[]{n + 1, n + 5, n + 9};
        if (bl) {
            int[] nArray3 = new int[3];
            nArray3[0] = n2 + 8;
            nArray3[1] = n2 + 2;
            nArray = nArray3;
            nArray3[2] = n2 + 8;
        } else {
            int[] nArray4 = new int[3];
            nArray4[0] = n2 + 2;
            nArray4[1] = n2 + 8;
            nArray = nArray4;
            nArray4[2] = n2 + 2;
        }
        int[] nArray5 = nArray;
        graphics2D.setColor(new Color(600892));
        graphics2D.fillPolygon(nArray2, nArray5, 3);
        graphics2D.setColor(new Color(16765802));
        graphics2D.drawPolygon(nArray2, nArray5, 3);
    }

    private static void drawPetStatePill(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5, int n6) {
        graphics2D.setColor(new Color(n5));
        graphics2D.fillRoundRect(n, n2, n3, n4, 7, 7);
        graphics2D.setColor(new Color(0xFFFFFF));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 7, 7);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n + 2, n2 + 1, n3 - 4, new Color(n6));
    }

    private static void drawPetStateInfoChip(Graphics2D graphics2D, UiFont uiFont, String string, String string2, int n, int n2, int n3, int n4, int n5) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, 15, 16120824);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, 35, 15, n4);
        graphics2D.setColor(new Color(VqsvBattleRenderer.lighterColor(n4)));
        graphics2D.drawRect(n, n2, n3 - 1, 14);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n + 3, n2 + 2, 29, Color.WHITE);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string2, n + 40, n2 + 2, n3 - 44, new Color(1523542), n5);
    }

    private static void drawPetStateStarChip(Graphics2D graphics2D, UiFont uiFont, VqsvBattlePetStateView vqsvBattlePetStateView, int n, int n2, int n3, int n4) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, 15, 16120824);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, 35, 15, n4);
        graphics2D.setColor(new Color(VqsvBattleRenderer.lighterColor(n4)));
        graphics2D.drawRect(n, n2, n3 - 1, 14);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Sao", n + 3, n2 + 2, 29, Color.WHITE);
        int n5 = VqsvBattleRenderer.petStateDisplayedStarCount(vqsvBattlePetStateView);
        int n6 = 8;
        int n7 = n5 <= 0 ? 0 : n5 * n6 - 1;
        int n8 = n + 40;
        int n9 = n3 - 44;
        int n10 = n8 + Math.max(0, (n9 - n7) / 2);
        for (int i = 0; i < n5; ++i) {
            VqsvBattleRenderer.drawPetStateStarGlyph(graphics2D, n10 + i * n6, n2 + 5, true);
        }
    }

    private static void drawPetStateStatDashboardCard(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5, int n6) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 2, n3 + 2, n4, n5, 0x8AA8A5);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, n4, n5, 16186361);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, n4, 5, n6);
        graphics2D.setColor(new Color(VqsvBattleRenderer.lighterColor(n6)));
        graphics2D.drawRect(n2, n3, n4 - 1, n5 - 1);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n2 + 5, n3 + 9, n4 - 10, new Color(4614768));
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, String.valueOf(n), n2 + 5, n3 + 23, n4 - 10, new Color(1523542));
    }

    private static void drawPetStateSlotBadge(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4) {
        graphics2D.setColor(new Color(n4));
        graphics2D.fillOval(n2, n3, 11, 11);
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawOval(n2, n3, 10, 10);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, String.valueOf(n), n2 + 1, n3, 9, Color.WHITE);
    }

    private static int petStateAccent(int n) {
        return VqsvBattleRenderer.skillElementColor(n);
    }

    private static void drawPetStateSoftkey(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4, String string, boolean bl, int n5) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3, n4, 600892);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, bl ? 13985106 : 3573924);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3 - 4, 2, bl ? 16756883 : 9556444);
        graphics2D.setColor(new Color(bl ? 16765802 : 12315376));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, n + 2, n2, n3 - 4, n4, Color.WHITE, n5, 4);
    }

    private static void drawPetStateStatCard(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5, int n6) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, n4, n5, 16317431);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, 4, n5, n6);
        graphics2D.setColor(new Color(VqsvBattleRenderer.lighterColor(n6)));
        graphics2D.drawRect(n2, n3, n4 - 1, n5 - 1);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n2 + 6, n3 + 1, 21, new Color(2382443));
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, String.valueOf(n), n2 + 26, n3 + 1, n4 - 29, n5 - 1, new Color(1523542), 0, 2);
    }

    private static void drawPetStateMetricRow(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, n4, 14, 16317431);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, 4, 14, n5);
        graphics2D.setColor(new Color(VqsvBattleRenderer.lighterColor(n5)));
        graphics2D.drawRect(n2, n3, n4 - 1, 13);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n2 + 7, n3 + 2, 27, new Color(2382443));
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, String.valueOf(n), n2 + n4 - 28, n3 + 2, 24, 11, new Color(1523542), 0, 2);
        int n6 = Math.max(4, Math.min(31, n * 31 / 160));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 37, n3 + 10, 31, 2, 13031377);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 37, n3 + 10, n6, 2, n5);
    }

    private static void drawPetStateSummaryStrip(Graphics2D graphics2D, UiFont uiFont, VqsvBattlePetStateView vqsvBattlePetStateView, int n, int n2, int n3, int n4) {
        String string = vqsvBattlePetStateView.evolutionText == null || vqsvBattlePetStateView.evolutionText.isEmpty() ? "Ch\u01b0a m\u1edf" : VqsvBattleRenderer.compactPetStateEvolution(vqsvBattlePetStateView.evolutionText);
        String string2 = vqsvBattlePetStateView.heldItemName == null || vqsvBattlePetStateView.heldItemName.isEmpty() ? "Tr\u1ed1ng" : vqsvBattlePetStateView.heldItemName;
        String string3 = "H\u00f3a: " + string + "  \u0110C: " + string2;
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, string3, n, n2, n3, new Color(2382443), n4 + 23);
    }

    private static void drawPetStateSummaryPanel(Graphics2D graphics2D, UiFont uiFont, VqsvBattlePetStateView vqsvBattlePetStateView, int n, int n2, int n3) {
        VqsvBattleRenderer.drawPetStateSummaryPanel(graphics2D, uiFont, vqsvBattlePetStateView, n, n2, 69, 42, n3);
    }

    private static void drawPetStateSummaryPanel(Graphics2D graphics2D, UiFont uiFont, VqsvBattlePetStateView vqsvBattlePetStateView, int n, int n2, int n3, int n4, int n5) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 16186355);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, 11, 2980994);
        graphics2D.setColor(new Color(7121317));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "H\u1ed3 s\u01a1", n + 4, n2 + 1, n3 - 8, Color.WHITE);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, "Th\u00e2n: " + VqsvBattleRenderer.blankAsDash(vqsvBattlePetStateView.relationText), n + 4, n2 + 13, n3 - 8, new Color(2382443), n5);
        String string = vqsvBattlePetStateView.evolutionText == null || vqsvBattlePetStateView.evolutionText.isEmpty() ? "Ch\u01b0a m\u1edf" : vqsvBattlePetStateView.evolutionText;
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, "H\u00f3a: " + VqsvBattleRenderer.compactPetStateEvolution(string), n + 4, n2 + 23, n3 - 8, new Color(2382443), n5 + 19);
        String string2 = vqsvBattlePetStateView.heldItemName == null || vqsvBattlePetStateView.heldItemName.isEmpty() ? "Tr\u1ed1ng" : vqsvBattlePetStateView.heldItemName;
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, "\u0110C: " + string2, n + 4, n2 + 33, n3 - 8, new Color(2382443), n5 + 37);
    }

    private static String blankAsDash(String string) {
        return string == null || string.isEmpty() ? "--" : string;
    }

    static int petStateDisplayedStarCount(VqsvBattlePetStateView vqsvBattlePetStateView) {
        return vqsvBattlePetStateView == null ? 0 : Math.max(0, Math.min(5, vqsvBattlePetStateView.filledStars));
    }

    static int speciesFormStars(int n) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        return battleSpeciesRow == null ? 0 : Math.max(1, Math.min(5, battleSpeciesRow.quality));
    }

    private static String compactPetStateEvolution(String string) {
        String string2 = TextBox.decodeMojibake(string == null ? "" : string);
        if (string2.startsWith("C\u00f3 th\u1ec3 ")) {
            return string2.substring("C\u00f3 th\u1ec3 ".length());
        }
        return string2;
    }

    private static void drawWrappedPetStateText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5) {
        List<String> list = VqsvBattleRenderer.wrapPetStateText(uiFont, TextBox.decodeMojibake(string == null ? "" : string), n3);
        int n6 = 10;
        int n7 = Math.max(1, n4 / n6);
        int n8 = Math.max(0, list.size() - n7);
        int n9 = n8 == 0 ? 0 : Math.max(0, n5) / 45 % (n8 + 1);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, n3, n4);
        for (int i = 0; i < n7 && n9 + i < list.size(); ++i) {
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, list.get(n9 + i), n, n2 + i * n6, n3, SOURCE_UI_TEXT);
        }
        graphics2D.setClip(shape);
    }

    private static List<String> wrapPetStateText(UiFont uiFont, String string, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.trim().split("\\s+")) {
            String string3;
            if (string2.isEmpty()) continue;
            String string4 = string3 = stringBuilder.length() == 0 ? string2 : String.valueOf(stringBuilder) + " " + string2;
            if (stringBuilder.length() > 0 && uiFont.taggedWidth(string3) > n) {
                arrayList.add(stringBuilder.toString());
                stringBuilder.setLength(0);
                stringBuilder.append(string2);
                continue;
            }
            stringBuilder.setLength(0);
            stringBuilder.append(string3);
        }
        if (stringBuilder.length() > 0) {
            arrayList.add(stringBuilder.toString());
        }
        if (arrayList.isEmpty()) {
            arrayList.add("");
        }
        return arrayList;
    }

    private static VqsvBattlePetStateView selectedPetStateView(VqsvGameRuntime.Scene scene, VqsvChoiceUiView vqsvChoiceUiView) {
        int n = Math.max(0, Math.min(5, vqsvChoiceUiView.selectedIndex - vqsvChoiceUiView.visibleStart()));
        return VqsvBattleRenderer.petStateViewAt(scene, n);
    }

    private static VqsvBattlePetStateView petStateViewAt(VqsvGameRuntime.Scene scene, int n) {
        if (scene.battlePetStateRows == null || n < 0 || n >= scene.battlePetStateRows.length) {
            return null;
        }
        return scene.battlePetStateRows[n];
    }

    private static int petStateMenuIndexForRow(VqsvChoiceUiView vqsvChoiceUiView, int n) {
        if (n < 0 || n >= vqsvChoiceUiView.visibleCount()) {
            return -1;
        }
        return vqsvChoiceUiView.visibleStart() + n;
    }

    private static void drawPetStateGauge(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, Color color, Color color2) {
        graphics2D.setColor(color2);
        graphics2D.fillRect(n, n2, n3, n4);
        graphics2D.setColor(color);
        int n6 = Math.max(0, Math.min(n3, n3 * Math.max(0, Math.min(100, n5)) / 100));
        if (n6 > 1 && n4 > 1) {
            graphics2D.fillRect(n + 1, n2 + 1, n6 - 1, n4 - 1);
        }
        graphics2D.setColor(new Color(5275546));
        graphics2D.drawRect(n, n2, n3, n4);
    }

    private static void drawPetStateGauge(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, boolean bl, int n2, Color color, Color color2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            VqsvBattleRenderer.drawPetStateGauge(graphics2D, vqsvUiLayout.x(n, 73), vqsvUiLayout.y(n, 88), vqsvUiLayout.w(n, 26), 4, n2, color, color2);
            return;
        }
        Color color3 = VqsvBattleRenderer.widgetTextColor(uiWidget, bl, color);
        Color color4 = VqsvBattleRenderer.widgetFillColor(uiWidget, bl, color2);
        int n3 = uiWidget.h > 0 ? uiWidget.h : 4;
        VqsvBattleRenderer.drawPetStateGauge(graphics2D, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), n3, n2, color3, color4);
    }

    private static void drawPetQualityStars(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, VqsvBattlePetStateView vqsvBattlePetStateView) {
        VqsvBattleRenderer.drawPetStateWidgetCell(graphics2D, vqsvUiLayout, 69, false);
        int n = Math.max(0, Math.min(5, vqsvBattlePetStateView.filledStars));
        int n2 = Math.max(0, Math.min(5, vqsvBattlePetStateView.visibleStars));
        for (int i = 0; i < n2; ++i) {
            int n3;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(70 + i);
            if (uiWidget == null) continue;
            int n4 = n3 = i < n ? 14 : Math.max(0, uiWidget.altId);
            if (uiWidget.altMode == 3) {
                VqsvBattleRenderer.drawBattleUiStateTopLeft(graphics2D, n3, uiWidget.x, uiWidget.y);
                continue;
            }
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, n3, uiWidget.x, uiWidget.y);
        }
    }

    private static void drawPetQualityStars(Graphics2D graphics2D, int n, int n2, VqsvBattlePetStateView vqsvBattlePetStateView) {
        int n3 = Math.max(0, Math.min(5, vqsvBattlePetStateView.filledStars));
        for (int i = 0; i < n3; ++i) {
            VqsvBattleRenderer.drawPetStateStarGlyph(graphics2D, n - 1 + i * 4, n2, true);
        }
    }

    private static void drawPetStateStarGlyph(Graphics2D graphics2D, int n, int n2, boolean bl) {
        graphics2D.setColor(new Color(bl ? 16763215 : 12043458));
        int[] nArray = new int[]{n + 3, n + 4, n + 6, n + 4, n + 3, n + 2, n, n + 2};
        int[] nArray2 = new int[]{n2, n2 + 2, n2 + 2, n2 + 3, n2 + 5, n2 + 3, n2 + 2, n2 + 2};
        graphics2D.fillPolygon(nArray, nArray2, nArray.length);
        graphics2D.setColor(new Color(bl ? 9069601 : 7900042));
        graphics2D.drawPolygon(nArray, nArray2, nArray.length);
    }

    private static void drawPetStateText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, Color color) {
        VqsvBattleRenderer.drawPetStateText(graphics2D, uiFont, vqsvUiLayout, n, string, color, 0);
    }

    private static void drawPetStateText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, Color color, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget != null) {
            VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), VqsvBattleRenderer.sourceWidgetHeight(uiWidget), VqsvBattleRenderer.widgetTextColor(uiWidget, false, color), n2, uiWidget.b);
        }
    }

    private static void drawPetStateText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, Color color) {
        VqsvBattleRenderer.drawPetStateText(graphics2D, uiFont, vqsvUiLayout, n, string, n2, color, 0);
    }

    private static void drawPetStateText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, Color color, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget != null) {
            VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, uiWidget.x, uiWidget.y, Math.max(uiWidget.w, n2), VqsvBattleRenderer.sourceWidgetHeight(uiWidget), VqsvBattleRenderer.widgetTextColor(uiWidget, false, color), n3, uiWidget.b);
        }
    }

    private static int petstateUiTick(VqsvGameRuntime.Scene scene) {
        return Math.max(0, scene.battleAnimationTick - scene.session.runtime.battleUiModeStartTick);
    }

    private static int sourceWidgetHeight(VqsvUiLayout.UiWidget uiWidget) {
        return uiWidget != null && uiWidget.h > 0 ? uiWidget.h : 10;
    }

    private static void drawSourceWidgetText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, Color color, int n5, int n6) {
        int n7;
        String string2 = TextBox.decodeMojibake(string);
        int n8 = uiFont.taggedWidth(string2);
        if (n8 > n3) {
            n7 = n - VqsvBattleRenderer.sourceHorizontalScrollOffset(n8, n3, n5);
        } else {
            switch (n6) {
                case 1: 
                case 4: 
                case 7: {
                    n7 = n + Math.max(0, (n3 - n8) / 2);
                    break;
                }
                case 2: 
                case 5: 
                case 8: {
                    n7 = n + Math.max(0, n3 - n8);
                    break;
                }
                default: {
                    n7 = n;
                }
            }
        }
        int n9 = n6 == 3 || n6 == 4 || n6 == 5 ? n2 + Math.max(0, (n4 - 10) / 2) : (n6 == 6 || n6 == 7 || n6 == 8 ? n2 + Math.max(0, n4 - 10) : n2);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, n3, Math.max(1, n4));
        uiFont.drawTaggedLine(graphics2D, string2, n7, n9, TextBox.visibleLength(string2), color.getRGB() & 0xFFFFFF);
        graphics2D.setClip(shape);
    }

    private static int sourceHorizontalScrollOffset(int n, int n2, int n3) {
        int n4 = -n2 / 2;
        int n5 = Math.max(0, n3) + 1;
        for (int i = 0; i < n5; ++i) {
            if (n > n4) {
                n4 += 2;
                continue;
            }
            n4 = -n2;
        }
        return n4;
    }

    private static Color widgetTextColor(VqsvUiLayout.UiWidget uiWidget, boolean bl, Color color) {
        return new Color(VqsvBattleRenderer.widgetColor(uiWidget, bl, color.getRGB() & 0xFFFFFF, true));
    }

    private static Color widgetFillColor(VqsvUiLayout.UiWidget uiWidget, boolean bl, Color color) {
        return new Color(VqsvBattleRenderer.widgetColor(uiWidget, bl, color.getRGB() & 0xFFFFFF, false));
    }

    private static int widgetColor(VqsvUiLayout.UiWidget uiWidget, boolean bl, int n, boolean bl2) {
        int n2;
        if (uiWidget == null) {
            return n;
        }
        int n3 = bl ? (bl2 ? uiWidget.gColor : uiWidget.eColor) : (n2 = bl2 ? uiWidget.lColor : uiWidget.jColor);
        if (n2 >>> 24 == 0 && n2 < 0) {
            return n2 & 0xFFFFFF;
        }
        if (n2 == 0 || n2 == -16777216 || n2 == -1) {
            return n;
        }
        return n2 & 0xFFFFFF;
    }

    private static void drawCenteredTinyText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, Color color) {
        String string2 = TextBox.decodeMojibake(string);
        int n4 = Math.min(n3, uiFont.width(string2));
        int n5 = n + Math.max(0, (n3 - n4) / 2);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n5, n2, n3, color);
    }

    private static void drawChoiceSkillOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        VqsvBattleSkillRenderState vqsvBattleSkillRenderState = VqsvBattleRenderer.skillRenderState(scene);
        int n2 = 8;
        int n3 = 53;
        int n4 = 224;
        int n5 = 236;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 3, n3 + 3, n4, n5, 731192);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3, n4, n5, 7981013);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 2, n3 + 2, n4 - 4, 23, 1208209);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 2, n3 + 25, n4 - 4, 2, 16773482);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2, n3 + n5 - 26, n4, 26, 2067892);
        VqsvBattleRenderer.drawSkillFrame(graphics2D, n2, n3, n4, n5);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "K\u1ef9 n\u0103ng", n2 + 9, n3 + 8, 70, Color.WHITE);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "S\u1ed1 l\u1ea7n", 98, n3 + 8, 36, Color.WHITE);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "\u0110\u00f2n \u0111ang ch\u1ecdn", 150, n3 + 8, 75, Color.WHITE);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 14, 88, 121, 115, 11067369);
        VqsvBattleRenderer.drawSkillFrame(graphics2D, 14, 88, 121, 115);
        int n6 = Math.min(5, Math.max(1, vqsvBattleSkillRenderState.visibleRows));
        for (n = 0; n < n6; ++n) {
            boolean bl;
            int n7 = vqsvBattleSkillRenderState.scroll + n;
            int n8 = 88 + n * 23;
            boolean bl2 = bl = n7 == vqsvBattleSkillRenderState.selectedIndex;
            if (n7 >= vqsvBattleSkillRenderState.names.length) {
                VqsvBattleRenderer.drawSkillEmptyRow(graphics2D, n8);
                continue;
            }
            VqsvBattleRenderer.drawSkillRow(graphics2D, uiFont, scene, vqsvBattleSkillRenderState, n7, n8, bl);
        }
        VqsvBattleRenderer.drawChoiceSkillScroll(graphics2D, vqsvBattleSkillRenderState);
        n = VqsvBattleRenderer.skillPpAvailable(vqsvBattleSkillRenderState.ppAt(vqsvBattleSkillRenderState.selectedIndex)) ? 1 : 0;
        VqsvBattleRenderer.drawSkillDetail(graphics2D, uiFont, scene, vqsvBattleSkillRenderState);
        VqsvBattleRenderer.drawSkillDescription(graphics2D, uiFont, scene, vqsvBattleSkillRenderState.description);
        VqsvBattleRenderer.drawSkillButton(graphics2D, uiFont, 14, 264, 91, 22, "S\u1eed d\u1ee5ng", true, n != 0);
        VqsvBattleRenderer.drawSkillButton(graphics2D, uiFont, 135, 264, 91, 22, "Quay l\u1ea1i", false, true);
    }

    private static void drawChoiceSkillScroll(Graphics2D graphics2D, VqsvBattleSkillRenderState vqsvBattleSkillRenderState) {
        int n = Math.max(1, vqsvBattleSkillRenderState.ids.length);
        int n2 = 5;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 137, 90, 4, 111, 1801624);
        int n3 = UiScrollbarMath.thumbHeight(111, n, n2, 8);
        int n4 = UiScrollbarMath.thumbY(90, 111, n3, n, n2, vqsvBattleSkillRenderState.scroll);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 136, n4, 6, n3, 0xF3FDFF);
        graphics2D.setColor(new Color(1862801));
        graphics2D.drawRect(136, n4, 5, n3 - 1);
    }

    private static void drawSkillRow(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvBattleSkillRenderState vqsvBattleSkillRenderState, int n, int n2, boolean bl) {
        Color color;
        int n3;
        int n4;
        int n5 = 14;
        int n6 = 121;
        int n7 = 21;
        BattleSkillRow battleSkillRow = VqsvBattleRenderer.skillRow(vqsvBattleSkillRenderState, n);
        boolean bl2 = VqsvBattleRenderer.skillPpAvailable(vqsvBattleSkillRenderState.ppAt(n));
        int n8 = n4 = battleSkillRow == null ? 2391970 : VqsvBattleRenderer.skillElementColor(battleSkillRow.elementFamily);
        int n9 = bl ? VqsvBattleRenderer.darkerColor(n4) : (bl2 ? 13823733 : 9415348);
        int n10 = n3 = bl ? 16773482 : 6729412;
        if (bl) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 4, n2 + 4, n6 - 2, n7, 601920);
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 1, n2 + 1, n6 - 2, n7, n9);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 1, n2 + 1, 4, n7, bl2 ? n4 : 8559266);
        if (bl) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n5 + 5, n2 + 2, n6 - 7, 2, 16773482);
        }
        graphics2D.setColor(new Color(n3));
        graphics2D.drawRect(n5 + 1, n2 + 1, n6 - 3, n7 - 1);
        if (battleSkillRow != null && battleSkillRow.elementFamily >= 0) {
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 94 + battleSkillRow.elementFamily, n5 + 7, n2 + 4);
        }
        Color color2 = bl2 ? (bl ? new Color(0xFFFFFF) : SOURCE_UI_TEXT) : (color = new Color(6518397));
        Color color3 = bl2 ? (bl ? new Color(16773482) : new Color(1800349)) : new Color(6518397);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, vqsvBattleSkillRenderState.nameAt(n), n5 + 23, n2 + 4, 60, color);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, vqsvBattleSkillRenderState.ppAt(n), n5 + n6 - 35, n2 + 4, 32, color3);
        VqsvBattleRenderer.drawSkillMiniBar(graphics2D, n5 + n6 - 36, n2 + 16, 31, 3, VqsvBattleRenderer.skillPpCurrent(vqsvBattleSkillRenderState.ppAt(n)), VqsvBattleRenderer.skillPpMax(vqsvBattleSkillRenderState.ppAt(n)), bl2 ? n4 : 8559266);
    }

    private static void drawSkillEmptyRow(Graphics2D graphics2D, int n) {
        int n2 = 14;
        int n3 = 121;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n2 + 1, n + 1, n3 - 2, 21, 14020084);
        graphics2D.setColor(new Color(10406357));
        graphics2D.drawRect(n2 + 1, n + 1, n3 - 3, 20);
    }

    private static void drawSkillDetail(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, VqsvBattleSkillRenderState vqsvBattleSkillRenderState) {
        int n = 146;
        int n2 = 88;
        int n3 = 80;
        int n4 = 115;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3, n4, 3500923);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 12905202);
        VqsvBattleRenderer.drawSkillFrame(graphics2D, n, n2, n3, n4);
        BattleSkillRow battleSkillRow = VqsvBattleRenderer.skillRow(vqsvBattleSkillRenderState, vqsvBattleSkillRenderState.selectedIndex);
        if (battleSkillRow == null) {
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "...", n + 34, n2 + 48, 20, SOURCE_UI_TEXT);
            return;
        }
        int n5 = VqsvBattleRenderer.skillElementColor(battleSkillRow.elementFamily);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3 - 4, 20, VqsvBattleRenderer.darkerColor(n5));
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 21, n3 - 4, 2, 16773482);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, vqsvBattleSkillRenderState.nameAt(vqsvBattleSkillRenderState.selectedIndex), n + 5, n2 + 6, n3 - 10, Color.WHITE);
        if (battleSkillRow.elementFamily >= 0) {
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 94 + battleSkillRow.elementFamily, n + 6, n2 + 28);
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 22, n2 + 27, n3 - 28, 14, 14218747);
        graphics2D.setColor(new Color(n5));
        graphics2D.drawRect(n + 22, n2 + 27, n3 - 29, 13);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, VqsvBattleRenderer.skillElementName(battleSkillRow.elementFamily), n + 26, n2 + 29, 45, SOURCE_UI_TEXT);
        VqsvBattleRenderer.drawSkillMetaLine(graphics2D, uiFont, "\u0110\u1ed9 m\u1ea1nh", VqsvBattleRenderer.skillPowerLabel(battleSkillRow), n + 5, n2 + 45, n3 - 10);
        VqsvBattleRenderer.drawSkillMetaLine(graphics2D, uiFont, "PP", vqsvBattleSkillRenderState.ppAt(vqsvBattleSkillRenderState.selectedIndex), n + 5, n2 + 58, n3 - 10);
        VqsvBattleRenderer.drawSkillMeter(graphics2D, n + 42, n2 + 69, n3 - 52, 4, VqsvBattleRenderer.skillPpCurrent(vqsvBattleSkillRenderState.ppAt(vqsvBattleSkillRenderState.selectedIndex)), VqsvBattleRenderer.skillPpMax(vqsvBattleSkillRenderState.ppAt(vqsvBattleSkillRenderState.selectedIndex)), n5);
        if (!VqsvBattleRenderer.skillPpAvailable(vqsvBattleSkillRenderState.ppAt(vqsvBattleSkillRenderState.selectedIndex))) {
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "H\u1ebft PP", n + 45, n2 + 60, n3 - 48, new Color(11876665));
        }
        VqsvBattleRenderer.drawSkillMetaLine(graphics2D, uiFont, "B\u1eadc", String.valueOf(Math.max(1, battleSkillRow.learnTier)), n + 5, n2 + 76, n3 - 10);
        VqsvBattleRenderer.drawSkillMetaLine(graphics2D, uiFont, "\u0110\u00edch", VqsvBattleRenderer.skillTargetLabel(battleSkillRow.targetSide), n + 5, n2 + 89, n3 - 10);
        VqsvBattleRenderer.drawSkillMetaLine(graphics2D, uiFont, "TL", VqsvBattleRenderer.skillChanceLabel(battleSkillRow), n + 5, n2 + 102, n3 - 10);
    }

    private static void drawSkillDescription(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, String string) {
        int n = 14;
        int n2 = 208;
        int n3 = 212;
        int n4 = 50;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3, n4, 466733);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 1523542);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, 40, 12, 16773482);
        VqsvBattleRenderer.drawSkillFrame(graphics2D, n, n2, n3, n4);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "M\u00f4 t\u1ea3", n + 7, n2 + 3, 30, SOURCE_UI_TEXT);
        List<String> list = VqsvBattleRenderer.wrapPetStateText(uiFont, TextBox.decodeMojibake(string == null ? "" : string), n3 - 10);
        int n5 = 10;
        int n6 = Math.max(1, (n4 - 19) / n5);
        int n7 = 0;
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n + 5, n2 + 16, n3 - 10, n4 - 19);
        for (int i = 0; i < n6 && n7 + i < list.size(); ++i) {
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, list.get(n7 + i), n + 5, n2 + 16 + i * n5, n3 - 10, Color.WHITE);
        }
        graphics2D.setClip(shape);
    }

    private static void drawSkillMetaLine(Graphics2D graphics2D, UiFont uiFont, String string, String string2, int n, int n2, int n3) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, 13, 12049638);
        graphics2D.setColor(new Color(6133156));
        graphics2D.drawRect(n, n2, n3 - 1, 12);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n + 3, n2 + 2, 38, SOURCE_UI_TEXT);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string2, n + 41, n2 + 2, n3 - 44, new Color(941952));
    }

    private static void drawSkillButton(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4, String string, boolean bl, boolean bl2) {
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3, n4, 735818);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, bl2 ? (bl ? 1277345 : 12049638) : 7901851);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + 2, n3 - 4, 3, bl2 ? (bl ? 6276831 : 14939898) : 10993092);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n + 2, n2 + n4 - 5, n3 - 4, 3, bl2 ? (bl ? 876414 : 7450301) : 6322562);
        graphics2D.setColor(new Color(bl2 ? (bl ? 16773482 : 3432558) : 5269618));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        graphics2D.drawRect(n + 1, n2 + 1, n3 - 3, n4 - 3);
        Color color = bl2 ? (bl ? Color.WHITE : SOURCE_UI_TEXT) : new Color(14214632);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n + 3, n2 + 6, n3 - 6, color);
    }

    private static void drawSkillFrame(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        graphics2D.setColor(new Color(15267071));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
        graphics2D.setColor(new Color(3432558));
        graphics2D.drawRect(n + 1, n2 + 1, n3 - 3, n4 - 3);
    }

    private static void drawSkillMiniBar(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 7311257);
        int n9 = n8 = n6 <= 0 ? 0 : Math.max(0, Math.min(n3, n5 * n3 / n6));
        if (n8 > 0) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n8, n4, n7);
        }
    }

    private static void drawSkillMeter(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8;
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n3, n4, 12047580);
        int n9 = n8 = n6 <= 0 ? 0 : Math.max(0, Math.min(n3, n5 * n3 / n6));
        if (n8 > 0) {
            VqsvBattleRenderer.drawSourceUiFill(graphics2D, n, n2, n8, n4, n7);
        }
        graphics2D.setColor(new Color(6133156));
        graphics2D.drawRect(n, n2, n3 - 1, n4 - 1);
    }

    private static BattleSkillRow skillRow(VqsvBattleSkillRenderState vqsvBattleSkillRenderState, int n) {
        if (n < 0 || n >= vqsvBattleSkillRenderState.ids.length) {
            return null;
        }
        return VqsvBattleTables.instance().skill(vqsvBattleSkillRenderState.ids[n]);
    }

    private static boolean skillPpAvailable(String string) {
        if (string == null) {
            return true;
        }
        int n = string.indexOf(47);
        if (n <= 0) {
            return true;
        }
        try {
            return Integer.parseInt(string.substring(0, n).trim()) > 0;
        }
        catch (NumberFormatException numberFormatException) {
            return true;
        }
    }

    private static int skillPpCurrent(String string) {
        int n;
        int n2 = n = string == null ? -1 : string.indexOf(47);
        if (n <= 0) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(string.substring(0, n).trim()));
        }
        catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }

    private static int skillPpMax(String string) {
        int n;
        int n2 = n = string == null ? -1 : string.indexOf(47);
        if (n < 0 || n + 1 >= string.length()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(string.substring(n + 1).trim()));
        }
        catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }

    private static String skillPowerLabel(BattleSkillRow battleSkillRow) {
        return battleSkillRow.powerPercent > 0 ? String.valueOf(battleSkillRow.powerPercent) : "--";
    }

    private static String skillChanceLabel(BattleSkillRow battleSkillRow) {
        int n = Math.max(0, battleSkillRow.chanceOrParam);
        if (n <= 0) {
            return "Kh\u00f4ng";
        }
        if (n >= 100) {
            return "100%";
        }
        return n + "%";
    }

    private static String skillTargetLabel(int n) {
        return n == 1 ? "B\u00ean ta" : "\u0110\u1ed1i th\u1ee7";
    }

    private static String skillElementName(int n) {
        switch (n) {
            case 0: {
                return "H\u1ecfa";
            }
            case 1: {
                return "M\u1ed9c";
            }
            case 2: {
                return "Th\u1ed5";
            }
            case 3: {
                return "Th\u1ee7y";
            }
            case 4: {
                return "\u0110i\u1ec7n";
            }
            case 5: {
                return "Qu\u1ef7";
            }
            case 6: {
                return "Phong";
            }
        }
        return "Kh\u00f4ng";
    }

    private static int skillElementColor(int n) {
        switch (n) {
            case 0: {
                return 14048321;
            }
            case 1: {
                return 4954969;
            }
            case 2: {
                return 11700805;
            }
            case 3: {
                return 4231114;
            }
            case 4: {
                return 13676601;
            }
            case 5: {
                return 9133494;
            }
            case 6: {
                return 5220751;
            }
        }
        return 2391970;
    }

    private static int darkerColor(int n) {
        int n2 = Math.max(0, (n >>> 16 & 0xFF) * 65 / 100);
        int n3 = Math.max(0, (n >>> 8 & 0xFF) * 65 / 100);
        int n4 = Math.max(0, (n & 0xFF) * 65 / 100);
        return n2 << 16 | n3 << 8 | n4;
    }

    private static int lighterColor(int n) {
        int n2 = Math.min(255, (n >>> 16 & 0xFF) + 95);
        int n3 = Math.min(255, (n >>> 8 & 0xFF) + 95);
        int n4 = Math.min(255, (n & 0xFF) + 95);
        return n2 << 16 | n3 << 8 | n4;
    }

    private static void drawTargetCursor(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        VqsvBattleTargetRenderState vqsvBattleTargetRenderState = VqsvBattleRenderer.targetRenderState(scene);
        int n2 = vqsvBattleTargetRenderState.selectedSlot();
        int n3 = VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2() && n2 >= 0 ? VqsvBattleRenderer.formationActorX(scene, n2) - 10 : (n = vqsvBattleTargetRenderState.playerSide ? 55 : 171);
        int n4 = VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2() && n2 >= 0 ? VqsvBattleRenderer.formationActorY(scene, n2) - 38 : (vqsvBattleTargetRenderState.playerSide ? 130 : 60);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 31, n, n4);
        String string = vqsvBattleTargetRenderState.selectedName();
        if (!string.isEmpty()) {
            VqsvBattleRenderer.drawBattlePanel(graphics2D, 72, 268, 96, 18, true);
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, 78, 273, 84, new Color(16773482));
        }
    }

    private static void drawP7Damage(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        String string;
        Object object;
        int n = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.damageReceiverSlot;
        int n2 = VqsvBattleRenderer.p7ActorX(scene, n, scene.battleP7DamagePlayerSide);
        int n3 = VqsvBattleRenderer.p7ActorY(scene, n, scene.battleP7DamagePlayerSide);
        short[] sArray = VqsvBattleAnimationTables.instance().bloodRow(0);
        int n4 = VqsvBattleRenderer.bloodFrame(scene.battleP7Ticks, sArray);
        int n5 = VqsvBattleRenderer.bloodValue(sArray, n4, 0);
        int n6 = VqsvBattleRenderer.bloodValue(sArray, n4, 1);
        int n7 = scene.battleP7DamagePlayerSide ? n2 + n5 + 30 : n2 - n5 - 30;
        int n8 = n3 + n6 - 30;
        if (!scene.battleP7DamageText.isEmpty() && scene.battleP7Ticks < VqsvBattleRenderer.frameCount(sArray)) {
            object = scene.battleP7DamageCritical ? new Color(16735547) : new Color(16773482);
            VqsvBattleRenderer.drawOutlinedTinyBattleText(graphics2D, uiFont, scene.battleP7DamageText, n7 - 14, n8, 44, (Color)object, new Color(4130567));
        }
        object = VqsvBattleAnimationTables.instance().bloodRow(1);
        String string2 = string = !scene.battleP7MissText.isEmpty() ? scene.battleP7MissText : scene.battleP7DebuffText;
        if (!string.isEmpty() && scene.battleP7Ticks < VqsvBattleRenderer.frameCount(object)) {
            int n9 = VqsvBattleRenderer.bloodFrame(scene.battleP7Ticks, object);
            int n10 = VqsvBattleRenderer.bloodValue(object, n9, 1);
            int n11 = scene.battleP7DamagePlayerSide ? n2 - 10 : n2 + 10;
            int n12 = n3 + n10 - 30;
            VqsvBattleRenderer.drawOutlinedTinyBattleText(graphics2D, uiFont, string, n11 - 22, n12, 62, new Color(0xFFFFFF), new Color(1324106));
        }
    }

    private static int bloodFrame(int n, short[] sArray) {
        int n2;
        int n3 = n2 = sArray == null ? 0 : sArray.length / 2;
        if (n2 <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(n2 - 1, n));
    }

    private static int frameCount(short[] sArray) {
        return sArray == null ? 0 : sArray.length / 2;
    }

    private static int bloodValue(short[] sArray, int n, int n2) {
        int n3 = n * 2 + n2;
        if (sArray == null || n3 < 0 || n3 >= sArray.length) {
            return 0;
        }
        return sArray[n3];
    }

    private static void drawP7PostEffect(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.postEffectSlot;
        int n2 = VqsvBattleRenderer.p7ActorX(scene, n, scene.battleP7PostEffectPlayerSide);
        int n3 = VqsvBattleRenderer.p7ActorY(scene, n, scene.battleP7PostEffectPlayerSide);
        VqsvBattleRenderer.drawOutlinedTinyBattleText(graphics2D, uiFont, scene.battleP7PostEffectText, n2 - 20, n3 - 42, 64, new Color(0xFFFFFF), new Color(1324106));
    }

    private static void drawP7SpecialEffect(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        if (!scene.battleP7SpecialVisible || !VqsvBattleRenderer.isSupportedP7SpecialType(scene.battleP7SpecialType)) {
            return;
        }
        int n = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.effectSlot;
        int n2 = VqsvBattleRenderer.p7VisualId(scene, n, scene.battleP7SpecialOnPlayerSide ? scene.battlePlayerVisualId : scene.battleEnemyVisualId);
        if (n2 < 0) {
            return;
        }
        if (scene.battleP7SpecialType == 7) {
            VqsvBattleRenderer.drawP7SpecialType7(graphics2D, scene, n2);
            return;
        }
        if (scene.battleP7SpecialType == 1) {
            VqsvBattleRenderer.drawP7SpecialType1(graphics2D, scene, n2);
            return;
        }
        if (scene.battleP7SpecialType == 12) {
            VqsvBattleRenderer.drawP7SpecialType12(graphics2D, scene, n2);
            return;
        }
        BufferedImage bufferedImage = new BufferedImage(240, 320, 2);
        Graphics2D graphics2D2 = bufferedImage.createGraphics();
        VqsvBattleRenderer.drawP7SpecialBaseSpriteAtSource(graphics2D2, scene, n2);
        graphics2D2.dispose();
        if (scene.battleP7SpecialType == 9) {
            graphics2D.drawImage((Image)bufferedImage, 0, 0, null);
            if (scene.battleP7Ticks / Math.max(1, scene.battleP7SpecialInterval) % 2 == 0) {
                BufferedImage bufferedImage2 = VqsvBattleRenderer.copyImage(bufferedImage);
                VqsvBattleRenderer.applyAhType9Transform(bufferedImage2, scene.battleP7SpecialAlpha, scene.battleP7SpecialRed, scene.battleP7SpecialGreen, scene.battleP7SpecialBlue);
                graphics2D.drawImage((Image)bufferedImage2, 0, 0, null);
            }
        } else if (scene.battleP7SpecialType == 8) {
            VqsvBattleRenderer.drawP7SpecialType8(graphics2D, bufferedImage, scene);
        }
    }

    private static void drawP7SpecialBaseSpriteAtSource(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, int n) {
        int n2;
        boolean bl = scene.battleP7SpecialOnPlayerSide;
        int n3 = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.effectSlot;
        int n4 = bl ? scene.battleP7BaseStatePlayerSide : scene.battleP7BaseStateEnemySide;
        int n5 = n2 = bl ? scene.battleP7BaseCursorPlayerSide : scene.battleP7BaseCursorEnemySide;
        if (n2 < 0) {
            n2 = VqsvBattleRenderer.idleCursor(n, n4, scene.battleAnimationTick);
        }
        VqsvBattleRenderer.drawBattleSpriteAtSource(graphics2D, n, VqsvBattleRenderer.p7ActorX(scene, n3, bl), VqsvBattleRenderer.p7ActorY(scene, n3, bl), VqsvBattleRenderer.battlePetOrientation(n, bl), n4, n2);
    }

    private static boolean isSupportedP7SpecialType(int n) {
        return n == 1 || n == 7 || n == 8 || n == 9 || n == 12;
    }

    private static void drawP7SpecialType7(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, int n) {
        boolean bl;
        int n2;
        int n3;
        short[] sArray = scene.battleP7SpecialRow;
        if (sArray.length < 8) {
            return;
        }
        int n4 = scene.battleP7SpecialOnPlayerSide ? scene.battleP7BaseStatePlayerSide : scene.battleP7BaseStateEnemySide;
        int n5 = n3 = scene.battleP7SpecialOnPlayerSide ? scene.battleP7BaseCursorPlayerSide : scene.battleP7BaseCursorEnemySide;
        if (n3 < 0) {
            n3 = VqsvBattleRenderer.idleCursor(n, n4, scene.battleAnimationTick);
        }
        if ((n2 = VqsvBattleRenderer.currentCellId(n, n4, n3)) < 0) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        int[] nArray = spriteAnimator.cellBounds(n2);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteCellImage(n, n2, VqsvBattleRenderer.battlePetOrientation(n, scene.battleP7SpecialOnPlayerSide));
        if (bufferedImage == null) {
            return;
        }
        int n6 = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.effectSlot;
        int n7 = VqsvBattleRenderer.p7ActorX(scene, n6, scene.battleP7SpecialOnPlayerSide);
        int n8 = VqsvBattleRenderer.p7ActorY(scene, n6, scene.battleP7SpecialOnPlayerSide);
        int n9 = n7 + nArray[0];
        int n10 = n8 + nArray[1];
        int n11 = Math.max(1, sArray[3]);
        boolean bl2 = bl = Math.max(0, scene.battleP7Ticks) / n11 % 2 == 0;
        if (!bl) {
            graphics2D.drawImage((Image)bufferedImage, n9, n10, null);
            return;
        }
        short s = sArray.length > 4 ? sArray[4] : (short)1;
        int n12 = Math.max(1, sArray.length > 5 ? sArray[5] : 1);
        short s2 = sArray.length > 6 ? sArray[6] : s;
        int n13 = Math.max(1, sArray.length > 7 ? sArray[7] : n12);
        int n14 = Math.max(1, nArray[2] * s / n12);
        int n15 = Math.max(1, nArray[3] * s2 / n13);
        int n16 = (nArray[2] - n14) / 2;
        int n17 = nArray[3] - n15;
        Object object = graphics2D.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics2D.drawImage(bufferedImage, n9 + n16, n10 + n17, n14, n15, null);
        if (object == null) {
            graphics2D.getRenderingHints().remove(RenderingHints.KEY_INTERPOLATION);
        } else {
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
        }
    }

    private static void drawP7SpecialType8(Graphics2D graphics2D, BufferedImage bufferedImage, VqsvGameRuntime.Scene scene) {
        short[] sArray = scene.battleP7SpecialRow;
        if (sArray.length < 9) {
            graphics2D.drawImage((Image)bufferedImage, 0, 0, null);
            return;
        }
        int n = Math.max(1, (sArray.length - 6) / 3);
        int n2 = Math.max(n, sArray[2]);
        int n3 = Math.max(1, n2 / n);
        int n4 = Math.max(0, Math.min(n - 1, Math.max(0, scene.battleP7Ticks) / n3));
        int n5 = 6 + n4 * 3;
        int n6 = 10;
        short s = 0;
        short s2 = 0;
        if (n5 + 2 < sArray.length) {
            n6 = Math.max(1, sArray[n5]);
            s = sArray[n5 + 1];
            s2 = sArray[n5 + 2];
        }
        BufferedImage bufferedImage2 = VqsvBattleRenderer.brightenCopy(bufferedImage, 50);
        int n7 = Math.max(1, bufferedImage2.getWidth() * n6 / 10);
        int n8 = Math.max(1, bufferedImage2.getHeight() * n6 / 10);
        int n9 = s + (bufferedImage2.getWidth() - n7) / 2;
        int n10 = s2 + (bufferedImage2.getHeight() - n8) / 2;
        Object object = graphics2D.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics2D.drawImage(bufferedImage2, n9, n10, n7, n8, null);
        if (object == null) {
            graphics2D.getRenderingHints().remove(RenderingHints.KEY_INTERPOLATION);
        } else {
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
        }
    }

    private static BufferedImage brightenCopy(BufferedImage bufferedImage, int n) {
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n2 = bufferedImage.getRGB(j, i);
                int n3 = n2 >>> 24;
                if (n3 == 0) continue;
                int n4 = Math.min(255, (n2 >> 16 & 0xFF) + n);
                int n5 = Math.min(255, (n2 >> 8 & 0xFF) + n);
                int n6 = Math.min(255, (n2 & 0xFF) + n);
                bufferedImage2.setRGB(j, i, n3 << 24 | n4 << 16 | n5 << 8 | n6);
            }
        }
        return bufferedImage2;
    }

    private static BufferedImage copyImage(BufferedImage bufferedImage) {
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        Graphics2D graphics2D = bufferedImage2.createGraphics();
        graphics2D.drawImage((Image)bufferedImage, 0, 0, null);
        graphics2D.dispose();
        return bufferedImage2;
    }

    private static void drawP7SpecialType1(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, int n) {
        P7SpecialCell p7SpecialCell = VqsvBattleRenderer.p7SpecialCell(scene, n);
        if (p7SpecialCell == null) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.copyImage(p7SpecialCell.image);
        VqsvBattleRenderer.applyAhType1Texture(bufferedImage, scene);
        graphics2D.drawImage((Image)bufferedImage, p7SpecialCell.x, p7SpecialCell.y, null);
    }

    private static void drawP7SpecialType12(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, int n) {
        short[] sArray = scene.battleP7SpecialRow;
        if (sArray.length < 10) {
            return;
        }
        P7SpecialCell p7SpecialCell = VqsvBattleRenderer.p7SpecialCell(scene, n);
        if (p7SpecialCell == null) {
            return;
        }
        int n2 = Math.max(1, sArray[5]);
        int n3 = Math.max(1, sArray[7] + 1);
        int n4 = Math.max(0, Math.min(n2 - 1, Math.max(0, scene.battleP7Ticks) / n3));
        int n5 = 8;
        int n6 = n5 + n4 * 2;
        int n7 = n5 + n2 * 2 + n4 * 2;
        if (n7 + 1 >= sArray.length) {
            graphics2D.drawImage((Image)p7SpecialCell.image, p7SpecialCell.x, p7SpecialCell.y, null);
            return;
        }
        short s = sArray[n6];
        short s2 = sArray[n6 + 1];
        short s3 = sArray[n7];
        short s4 = sArray[n7 + 1];
        if (scene.battleP7SpecialOnPlayerSide) {
            s = -s;
            s3 = -s3;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.alphaCopy(p7SpecialCell.image, Math.max(0, Math.min(255, sArray[2])));
        BufferedImage bufferedImage2 = VqsvBattleRenderer.alphaCopy(p7SpecialCell.image, Math.max(0, Math.min(255, sArray[3])));
        graphics2D.drawImage((Image)bufferedImage2, p7SpecialCell.x + s + s3, p7SpecialCell.y + s2 - s4, null);
        graphics2D.drawImage((Image)bufferedImage, p7SpecialCell.x + s, p7SpecialCell.y + s2, null);
    }

    private static P7SpecialCell p7SpecialCell(VqsvGameRuntime.Scene scene, int n) {
        int n2;
        int n3;
        boolean bl = scene.battleP7SpecialOnPlayerSide;
        int n4 = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.effectSlot;
        int n5 = bl ? scene.battleP7BaseStatePlayerSide : scene.battleP7BaseStateEnemySide;
        int n6 = n3 = bl ? scene.battleP7BaseCursorPlayerSide : scene.battleP7BaseCursorEnemySide;
        if (n3 < 0) {
            n3 = VqsvBattleRenderer.idleCursor(n, n5, scene.battleAnimationTick);
        }
        if ((n2 = VqsvBattleRenderer.currentCellId(n, n5, n3)) < 0) {
            return null;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        int[] nArray = spriteAnimator.cellBounds(n2);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return null;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteCellImage(n, n2, VqsvBattleRenderer.battlePetOrientation(n, bl));
        if (bufferedImage == null) {
            return null;
        }
        int n7 = VqsvBattleRenderer.p7ActorX(scene, n4, bl);
        int n8 = VqsvBattleRenderer.p7ActorY(scene, n4, bl);
        return new P7SpecialCell(bufferedImage, n7 + nArray[0], n8 + nArray[1]);
    }

    private static int currentCellId(int n, int n2, int n3) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(Math.max(0, n2));
        return spriteAnimator.cellIdAtFrame(n3);
    }

    private static void drawBattleActorWithAttachedEffects(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, boolean bl) {
        if (scene.battleLVisible && scene.battleLPlayerSide == bl && !scene.battleLDrawAfter) {
            VqsvBattleRenderer.drawState1LEffect(graphics2D, scene);
        }
        if (bl) {
            if (!scene.battleP7BaseHiddenPlayerSide) {
                VqsvBattleRenderer.drawBattleSpriteAtSource(graphics2D, scene.battlePlayerVisualId, VqsvBattleRenderer.sourceBattleActorX(scene, true) + VqsvBattleRenderer.playerOffsetX(scene), VqsvBattleRenderer.sourceBattleActorY(scene, true) + VqsvBattleRenderer.playerOffsetY(scene), VqsvBattleRenderer.battlePetOrientation(scene.battlePlayerVisualId, true), scene.battleP7BaseStatePlayerSide, VqsvBattleRenderer.baseCursor(scene.battlePlayerVisualId, scene.battleP7BaseStatePlayerSide, scene.battleP7BaseCursorPlayerSide, scene.battleAnimationTick));
            }
        } else if (!VqsvBattleRenderer.catchRenderState((VqsvGameRuntime.Scene)scene).enemyHidden && !scene.battleP7BaseHiddenEnemySide) {
            VqsvBattleRenderer.drawBattleSpriteAtSource(graphics2D, scene.battleEnemyVisualId, VqsvBattleRenderer.sourceBattleActorX(scene, false) + VqsvBattleRenderer.enemyOffsetX(scene), VqsvBattleRenderer.sourceBattleActorY(scene, false) + VqsvBattleRenderer.enemyOffsetY(scene), VqsvBattleRenderer.battlePetOrientation(scene.battleEnemyVisualId, false), scene.battleP7BaseStateEnemySide, VqsvBattleRenderer.baseCursor(scene.battleEnemyVisualId, scene.battleP7BaseStateEnemySide, scene.battleP7BaseCursorEnemySide, scene.battleAnimationTick));
        }
        if (scene.battleLVisible && scene.battleLPlayerSide == bl && scene.battleLDrawAfter) {
            VqsvBattleRenderer.drawState1LEffect(graphics2D, scene);
        }
        VqsvBattleRenderer.drawP7ActorEffectForSide(graphics2D, scene, bl);
    }

    private static void drawSimultaneousFormationActors(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        VqsvBattleRenderState vqsvBattleRenderState = VqsvBattleRenderer.battleRenderState(scene);
        VqsvDoubleBattlePresentationState vqsvDoubleBattlePresentationState = vqsvBattleRenderState.doubleBattlePresentation;
        for (int i = 0; i < vqsvBattleRenderState.formationSlots.length; ++i) {
            int n;
            boolean bl;
            VqsvDoubleBattlePresentationState.SlotState slotState;
            VqsvBattleRenderState.UnitState unitState = vqsvBattleRenderState.formationSlots[i];
            VqsvDoubleBattlePresentationState.SlotState slotState2 = slotState = vqsvDoubleBattlePresentationState.hasSlot(i) ? vqsvDoubleBattlePresentationState.slotAt(i) : null;
            boolean bl2 = slotState == null ? unitState != null && unitState.hp > 0 : (bl = slotState.visible);
            if (unitState == null || unitState.visualId < 0 || !bl) continue;
            boolean bl3 = i >= 2;
            int n2 = slotState == null ? 0 : slotState.spriteState;
            int n3 = n = slotState == null ? -1 : slotState.spriteCursor;
            if (n < 0) {
                n = VqsvBattleRenderer.idleCursor(unitState.visualId, n2, scene.battleAnimationTick);
            }
            if (scene.battleLVisible && !scene.battleLDrawAfter && vqsvDoubleBattlePresentationState.lEffectSlot == i) {
                VqsvBattleRenderer.drawState1LEffect(graphics2D, scene);
            }
            VqsvBattleRenderer.drawBattleSpriteAtSource(graphics2D, unitState.visualId, VqsvBattleRenderer.formationActorX(scene, i), VqsvBattleRenderer.formationActorY(scene, i), VqsvBattleRenderer.battlePetOrientation(unitState.visualId, bl3), n2, n);
            if (scene.battleLVisible && scene.battleLDrawAfter && vqsvDoubleBattlePresentationState.lEffectSlot == i) {
                VqsvBattleRenderer.drawState1LEffect(graphics2D, scene);
            }
            VqsvBattleRenderer.drawP7ActorEffectForSlot(graphics2D, scene, i);
        }
    }

    private static void drawP7ActorEffectForSlot(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, int n) {
        if (!scene.battleP7ActorEffectVisible || scene.battleP7ActorEffectSpriteId < 0 || VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.effectSlot != n) {
            return;
        }
        boolean bl = n >= 2;
        int n2 = VqsvBattleRenderer.formationActorX(scene, n);
        int n3 = VqsvBattleRenderer.formationActorY(scene, n);
        if (scene.battleP7ActorEffectSourceId == 20 && scene.battleP7ActorEffectState == 3 || scene.battleP7ActorEffectSourceId == 22 && scene.battleP7ActorEffectState == 4) {
            int n4 = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).formationSlots[n].visualId;
            n3 -= VqsvBattleRenderer.battleSpriteFrameHeight(n4, 0);
        }
        VqsvBattleRenderer.drawBattleSpriteAtSource(graphics2D, scene.battleP7ActorEffectSpriteId, n2, n3, VqsvBattleRenderer.sourceBattleOrientation(bl), scene.battleP7ActorEffectState, scene.battleP7ActorEffectCursor);
    }

    private static void drawP7ActorEffectForSide(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, boolean bl) {
        if (!scene.battleP7ActorEffectVisible || scene.battleP7ActorEffectSpriteId < 0) {
            return;
        }
        if (scene.battleP7ActorEffectOnPlayerSide != bl) {
            return;
        }
        int n = VqsvBattleRenderer.sourceBattleActorX(scene, bl) + VqsvBattleRenderer.sideOffsetX(scene, bl);
        int n2 = VqsvBattleRenderer.sourceBattleActorY(scene, bl) + VqsvBattleRenderer.sideOffsetY(scene, bl);
        if (scene.battleP7ActorEffectSourceId == 20 && scene.battleP7ActorEffectState == 3 || scene.battleP7ActorEffectSourceId == 22 && scene.battleP7ActorEffectState == 4) {
            int n3 = bl ? scene.battlePlayerVisualId : scene.battleEnemyVisualId;
            int n4 = VqsvBattleRenderer.battleSpriteFrameHeight(n3, 0);
            n2 -= n4;
        }
        VqsvBattleRenderer.drawBattleSpriteAtSource(graphics2D, scene.battleP7ActorEffectSpriteId, n, n2, VqsvBattleRenderer.sourceBattleOrientation(bl), scene.battleP7ActorEffectState, scene.battleP7ActorEffectCursor);
    }

    private static int battleSpriteFrameHeight(int n, int n2) {
        if (n < 0) {
            return 0;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        int[] nArray = spriteAnimator.animationBounds(Math.max(0, n2));
        return nArray == null ? 0 : Math.max(0, nArray[3]);
    }

    private static void drawP7DeathEffect(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        int n;
        int n2;
        int n3;
        if (!scene.battleP7DeathEffectVisible || scene.battleP7DeathEffectSpriteId < 0) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(scene.battleP7DeathEffectSpriteId);
        if (UnifiedPetCatalog.instance().isRainbowVisual(scene.battleP7DeathEffectSpriteId)) {
            int n4 = 2;
            int n5 = spriteAnimator.cursorAtElapsedTickHoldLast(n4, scene.battleP7DeathEffectTick);
            int n6 = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.deathSlot;
            VqsvBattleRenderer.drawBattleSpriteAtSource(graphics2D, scene.battleP7DeathEffectSpriteId, VqsvBattleRenderer.p7ActorX(scene, n6, scene.battleP7DeathEffectPlayerSide), VqsvBattleRenderer.p7ActorY(scene, n6, scene.battleP7DeathEffectPlayerSide), VqsvBattleRenderer.sourceBattleOrientation(scene.battleP7DeathEffectPlayerSide), n4, n5);
            return;
        }
        int n7 = spriteAnimator.cellIdAtFrame(0, 0);
        int[] nArray = spriteAnimator.cellBounds(n7);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteCellImage(scene.battleP7DeathEffectSpriteId, n7, scene.battleP7DeathEffectPlayerSide ? 0 : 1);
        if (bufferedImage == null) {
            return;
        }
        int n8 = Math.max(1, scene.battleP7DeathEffectDuration);
        int n9 = Math.max(0, Math.min(n8, scene.battleP7DeathEffectTick));
        int n10 = 4;
        int n11 = Math.max(1, bufferedImage.getHeight() / n10);
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        for (n3 = 0; n3 < bufferedImage.getHeight(); ++n3) {
            n2 = Math.min(n10 - 1, n3 / n11);
            n = n2 * n8 / n10;
            boolean bl = n9 >= n;
            int n12 = bl ? Math.max(0, 255 - (n9 - n) * 255 / n8) : 255;
            for (int i = 0; i < bufferedImage.getWidth(); ++i) {
                int n13 = bufferedImage.getRGB(i, n3);
                int n14 = n13 >>> 24;
                if (n14 == 0) continue;
                bufferedImage2.setRGB(i, n3, Math.min(n14, n12) << 24 | n13 & 0xFFFFFF);
            }
        }
        n3 = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.deathSlot;
        n2 = VqsvBattleRenderer.p7ActorX(scene, n3, scene.battleP7DeathEffectPlayerSide) + nArray[0];
        n = VqsvBattleRenderer.p7ActorY(scene, n3, scene.battleP7DeathEffectPlayerSide) + nArray[1];
        graphics2D.drawImage((Image)bufferedImage2, n2, n, null);
    }

    private static int p7ActorX(VqsvGameRuntime.Scene scene, int n, boolean bl) {
        return VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2() && n >= 0 ? VqsvBattleRenderer.formationActorX(scene, n) : VqsvBattleRenderer.sourceBattleActorX(scene, bl) + VqsvBattleRenderer.sideOffsetX(scene, bl);
    }

    private static int p7ActorY(VqsvGameRuntime.Scene scene, int n, boolean bl) {
        return VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2() && n >= 0 ? VqsvBattleRenderer.formationActorY(scene, n) : VqsvBattleRenderer.sourceBattleActorY(scene, bl) + VqsvBattleRenderer.sideOffsetY(scene, bl);
    }

    private static int p7VisualId(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvBattleRenderState vqsvBattleRenderState = VqsvBattleRenderer.battleRenderState(scene);
        return vqsvBattleRenderState.simultaneous2v2() && n >= 0 && n < vqsvBattleRenderState.formationSlots.length ? vqsvBattleRenderState.formationSlots[n].visualId : n2;
    }

    private static void drawState1LEffect(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        if (!scene.battleLVisible || scene.battleLRow.length == 0 || scene.battleLSpriteId < 0) {
            return;
        }
        if (scene.battleLType == 12) {
            VqsvBattleRenderer.drawState1LEffectType12(graphics2D, scene);
            return;
        }
        if (scene.battleLType == 13) {
            VqsvBattleRenderer.drawState1LEffectType13(graphics2D, scene);
            return;
        }
        if (scene.battleLType == 14) {
            VqsvBattleRenderer.drawState1LEffectType14(graphics2D, scene);
            return;
        }
        if (scene.battleLType == 15) {
            VqsvBattleRenderer.drawState1LEffectType15(graphics2D, scene);
            return;
        }
        if (scene.battleLType != 11) {
            return;
        }
        int n = Math.max(1, scene.battleLRow[1]);
        int n2 = n - 1;
        int n3 = 2 + (n2 << 2);
        if (n3 + 4 >= scene.battleLRow.length) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteAnimationFrameImage(scene.battleLSpriteId, 0, 0, scene.battleLDirection);
        if (bufferedImage == null) {
            return;
        }
        int n4 = VqsvBattleRenderer.state1LEffectX(scene);
        int n5 = VqsvBattleRenderer.state1LEffectY(scene);
        int n6 = Math.max(0, Math.min(scene.battleLFrame, Math.max(0, scene.battleLRow[n3 + 1] - 1)));
        for (int i = 1; i < n; ++i) {
            int n7 = 2 + (i - 1 << 2);
            int n8 = n3 + 4 + (n6 * n2 + i - 1 << 1);
            if (n7 + 3 >= scene.battleLRow.length || n8 + 1 >= scene.battleLRow.length) continue;
            BufferedImage bufferedImage2 = VqsvBattleRenderer.tintOpaque(bufferedImage, scene.battleLRow[n7], scene.battleLRow[n7 + 1], scene.battleLRow[n7 + 2], scene.battleLRow[n7 + 3]);
            short s = scene.battleLRow[n8];
            short s2 = scene.battleLRow[n8 + 1];
            if (scene.battleLDirection == 1) {
                s = -s;
            }
            graphics2D.drawImage((Image)bufferedImage2, n4 + s, n5 + s2, null);
        }
    }

    private static void drawState1LEffectType14(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        int n = Math.max(1, scene.battleLRow[1]);
        int n2 = n - 1;
        int n3 = 2 + (n2 << 2);
        if (n2 <= 0 || n3 + 4 >= scene.battleLRow.length) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteAnimationFrameImage(scene.battleLSpriteId, 0, 0, scene.battleLDirection);
        if (bufferedImage == null) {
            return;
        }
        int n4 = VqsvBattleRenderer.state1LEffectX(scene);
        int n5 = VqsvBattleRenderer.state1LEffectY(scene);
        int n6 = Math.max(0, Math.min(scene.battleLFrame, Math.max(0, scene.battleLRow[n3 + 1] - 1)));
        for (int i = 1; i < n; ++i) {
            int n7 = 2 + (i - 1 << 2);
            int n8 = n3 + 4 + (n6 * n2 + i - 1 << 1);
            if (n7 + 1 >= scene.battleLRow.length || n8 + 1 >= scene.battleLRow.length) continue;
            BufferedImage bufferedImage2 = VqsvBattleRenderer.adjustRgb(bufferedImage, scene.battleLRow[n7], scene.battleLRow[n7 + 1]);
            short s = scene.battleLRow[n8];
            short s2 = scene.battleLRow[n8 + 1];
            if (scene.battleLDirection == 1) {
                s = -s;
            }
            graphics2D.drawImage((Image)bufferedImage2, n4 + s, n5 + s2, null);
        }
    }

    private static void drawState1LEffectType13(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        int n = Math.max(1, scene.battleLRow[1]);
        int n2 = 2 + n;
        if (n < 1 || n2 + 4 >= scene.battleLRow.length) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteAnimationFrameImage(scene.battleLSpriteId, 0, 0, scene.battleLDirection);
        if (bufferedImage == null) {
            return;
        }
        int n3 = Math.max(1, scene.battleLRow[n2 + 1]);
        int n4 = Math.max(0, Math.min(n3 - 1, scene.battleLFrame));
        int n5 = VqsvBattleRenderer.state1LEffectX(scene);
        int n6 = VqsvBattleRenderer.state1LEffectY(scene);
        for (int i = 0; i < n; ++i) {
            int n7 = 2 + i;
            int n8 = n2 + 4 + (n4 * n + i << 1);
            if (n7 >= scene.battleLRow.length || n8 + 1 >= scene.battleLRow.length) continue;
            BufferedImage bufferedImage2 = VqsvBattleRenderer.alphaCopy(bufferedImage, scene.battleLRow[n7]);
            short s = scene.battleLRow[n8];
            short s2 = scene.battleLRow[n8 + 1];
            if (scene.battleLDirection == 1) {
                s = -s;
            }
            graphics2D.drawImage((Image)bufferedImage2, n5 + s, n6 + s2, null);
        }
    }

    private static void drawState1LEffectType15(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        int n;
        int n2 = Math.max(1, scene.battleLRow[1]);
        int n3 = 2 + (n2 - 1 << 2);
        if (n2 < 1 || n3 + 4 >= scene.battleLRow.length) {
            return;
        }
        int n4 = Math.max(1, scene.battleLRow[n3 + 1]);
        int n5 = Math.max(0, Math.min(n4 - 1, scene.battleLFrame));
        int n6 = n3 + 4 + n5 * 3;
        if (n6 + 2 >= scene.battleLRow.length) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteAnimationFrameImage(scene.battleLSpriteId, 0, 0, scene.battleLDirection);
        if (bufferedImage == null) {
            return;
        }
        int n7 = Math.max(0, Math.min(n2 - 1, scene.battleLRow[n6]));
        BufferedImage bufferedImage2 = bufferedImage;
        if (n7 > 0) {
            n = 2 + (n7 - 1 << 2);
            if (n + 3 >= scene.battleLRow.length) {
                return;
            }
            bufferedImage2 = VqsvBattleRenderer.tintOpaque(bufferedImage, scene.battleLRow[n], scene.battleLRow[n + 1], scene.battleLRow[n + 2], scene.battleLRow[n + 3]);
        }
        n = VqsvBattleRenderer.state1LEffectX(scene);
        int n8 = VqsvBattleRenderer.state1LEffectY(scene);
        short s = scene.battleLRow[n6 + 1];
        short s2 = scene.battleLRow[n6 + 2];
        if (scene.battleLDirection == 1) {
            s = -s;
        }
        graphics2D.drawImage((Image)bufferedImage2, n + s, n8 + s2, null);
    }

    private static void drawState1LEffectType12(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        if (scene.battleLRow.length < 10) {
            return;
        }
        int n = Math.max(1, scene.battleLRow[1]);
        if (n < 2) {
            return;
        }
        int n2 = 4;
        int n3 = Math.max(1, scene.battleLRow[n2 + 1]);
        int n4 = n2 + 4 + Math.max(0, Math.min(n3 - 1, scene.battleLFrame)) * 2;
        int n5 = n2 + 4 + (n3 << 1) + Math.max(0, Math.min(n3 - 1, scene.battleLFrame)) * 2;
        if (n5 + 1 >= scene.battleLRow.length) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteAnimationFrameImage(scene.battleLSpriteId, 0, 0, scene.battleLDirection);
        if (bufferedImage == null) {
            return;
        }
        BufferedImage bufferedImage2 = VqsvBattleRenderer.alphaCopy(bufferedImage, scene.battleLRow[2]);
        BufferedImage bufferedImage3 = VqsvBattleRenderer.alphaCopy(bufferedImage, scene.battleLRow[3]);
        int n6 = VqsvBattleRenderer.state1LEffectX(scene);
        int n7 = VqsvBattleRenderer.state1LEffectY(scene);
        short s = scene.battleLRow[n4];
        short s2 = scene.battleLRow[n4 + 1];
        short s3 = scene.battleLRow[n5];
        short s4 = scene.battleLRow[n5 + 1];
        if (scene.battleLDirection == 1) {
            graphics2D.drawImage((Image)bufferedImage3, n6 - (s3 + s), n7 - s4 + s2, null);
            graphics2D.drawImage((Image)bufferedImage2, n6 - s, n7 + s2, null);
        } else {
            graphics2D.drawImage((Image)bufferedImage3, n6 + s3 + s, n7 - s4 + s2, null);
            graphics2D.drawImage((Image)bufferedImage2, n6 + s, n7 + s2, null);
        }
    }

    private static int state1LEffectX(VqsvGameRuntime.Scene scene) {
        int n = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.lEffectSlot;
        if (VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2() && n >= 0) {
            return VqsvBattleRenderer.formationActorX(scene, n) + (scene.battleLPlayerSide ? -52 : -45);
        }
        return (scene.battleLPlayerSide ? 18 : 132) + VqsvBattleRenderer.sideOffsetX(scene, scene.battleLPlayerSide);
    }

    private static int state1LEffectY(VqsvGameRuntime.Scene scene) {
        int n = VqsvBattleRenderer.battleRenderState((VqsvGameRuntime.Scene)scene).doubleBattlePresentation.lEffectSlot;
        if (VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2() && n >= 0) {
            return VqsvBattleRenderer.formationActorY(scene, n) + (scene.battleLPlayerSide ? -83 : -33);
        }
        return (scene.battleLPlayerSide ? 140 : 70) + VqsvBattleRenderer.sideOffsetY(scene, scene.battleLPlayerSide);
    }

    private static BufferedImage renderSpriteCellImage(int n, int n2, int n3) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        int[] nArray = spriteAnimator.cellBounds(n2);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return null;
        }
        BufferedImage bufferedImage = new BufferedImage(nArray[2], nArray[3], 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        spriteAnimator.drawCell(graphics2D, n2, -nArray[0], -nArray[1], n3);
        graphics2D.dispose();
        VqsvBattleRenderer.normalizeJavaMeEffectPixels(bufferedImage);
        return bufferedImage;
    }

    private static BufferedImage renderSpriteAnimationFrameImage(int n, int n2, int n3, int n4) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        return VqsvBattleRenderer.renderSpriteCellImage(n, spriteAnimator.cellIdAtFrame(n2, n3), n4);
    }

    private static void normalizeJavaMeEffectPixels(BufferedImage bufferedImage) {
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n = bufferedImage.getRGB(j, i);
                if (n >>> 24 != 0 && n != -1 && n != -16777216) continue;
                bufferedImage.setRGB(j, i, 0xFFFFFF);
            }
        }
    }

    private static BufferedImage tintOpaque(BufferedImage bufferedImage, int n, int n2, int n3, int n4) {
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        int n5 = n < 0 || n > 255 ? n2 << 16 | n3 << 8 | n4 : n << 24 | n2 << 16 | n3 << 8 | n4;
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n6 = bufferedImage.getRGB(j, i);
                if (n6 == 0xFFFFFF) {
                    bufferedImage2.setRGB(j, i, 0xFFFFFF);
                    continue;
                }
                bufferedImage2.setRGB(j, i, n5);
            }
        }
        return bufferedImage2;
    }

    private static BufferedImage alphaCopy(BufferedImage bufferedImage, int n) {
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        if (n < 0 || n > 255) {
            Graphics2D graphics2D = bufferedImage2.createGraphics();
            graphics2D.drawImage((Image)bufferedImage, 0, 0, null);
            graphics2D.dispose();
            return bufferedImage2;
        }
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n2 = bufferedImage.getRGB(j, i);
                if (n2 == 0xFFFFFF || n2 == 0) {
                    bufferedImage2.setRGB(j, i, n2);
                    continue;
                }
                bufferedImage2.setRGB(j, i, n2 == -16777216 ? 0 : n << 24 | n2 & 0xFFFFFF);
            }
        }
        return bufferedImage2;
    }

    private static BufferedImage adjustRgb(BufferedImage bufferedImage, int n, int n2) {
        BufferedImage bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), 2);
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n3 = bufferedImage.getRGB(j, i);
                int n4 = VqsvBattleRenderer.clamp((n3 >> 16 & 0xFF) * n + n2);
                int n5 = VqsvBattleRenderer.clamp((n3 >> 8 & 0xFF) * n + n2);
                int n6 = VqsvBattleRenderer.clamp((n3 & 0xFF) * n + n2);
                bufferedImage2.setRGB(j, i, n3 & 0xFF000000 | n4 << 16 | n5 << 8 | n6);
            }
        }
        return bufferedImage2;
    }

    private static int clamp(int n) {
        return Math.max(0, Math.min(255, n));
    }

    private static int sideOffsetX(VqsvGameRuntime.Scene scene, boolean bl) {
        return bl ? VqsvBattleRenderer.playerOffsetX(scene) : VqsvBattleRenderer.enemyOffsetX(scene);
    }

    private static int sideOffsetY(VqsvGameRuntime.Scene scene, boolean bl) {
        return bl ? VqsvBattleRenderer.playerOffsetY(scene) : VqsvBattleRenderer.enemyOffsetY(scene);
    }

    private static int playerOffsetX(VqsvGameRuntime.Scene scene) {
        return scene.battleP7PlayerOffsetX;
    }

    private static int playerOffsetY(VqsvGameRuntime.Scene scene) {
        return scene.battleP7PlayerOffsetY;
    }

    private static int enemyOffsetX(VqsvGameRuntime.Scene scene) {
        return scene.battleP7EnemyOffsetX;
    }

    private static int enemyOffsetY(VqsvGameRuntime.Scene scene) {
        return scene.battleP7EnemyOffsetY;
    }

    private static void applyAhType9Transform(BufferedImage bufferedImage, int n, int n2, int n3, int n4) {
        int n5 = Math.max(0, Math.min(255, n));
        int n6 = Math.max(0, Math.min(255, n2));
        int n7 = Math.max(0, Math.min(255, n3));
        int n8 = Math.max(0, Math.min(255, n4));
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n9 = bufferedImage.getRGB(j, i);
                int n10 = n9 >>> 24;
                if (n10 == 0) continue;
                int n11 = Math.min(255, n5 + 50);
                int n12 = Math.min(255, n6 + 50);
                int n13 = Math.min(255, n7 + 50);
                int n14 = Math.min(255, n8 + 50);
                bufferedImage.setRGB(j, i, n11 << 24 | n12 << 16 | n13 << 8 | n14);
            }
        }
    }

    private static void applyAhType1Texture(BufferedImage bufferedImage, VqsvGameRuntime.Scene scene) {
        BufferedImage bufferedImage2 = VqsvBattleRenderer.loadTexImage(scene.battleP7SpecialTextureId);
        if (bufferedImage2 == null || bufferedImage2.getWidth() <= 0 || bufferedImage2.getHeight() <= 0) {
            return;
        }
        int n = scene.battleP7Ticks * 4;
        int n2 = scene.battleP7SpecialScrollMode;
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n3 = bufferedImage.getRGB(j, i);
                if (n3 >>> 24 == 0) continue;
                int n4 = j;
                int n5 = i;
                if (n2 == 0) {
                    n5 = i + n;
                } else if (n2 == 1) {
                    n5 = i - n;
                } else if (n2 == 2) {
                    n4 = j + n;
                } else if (n2 == 3) {
                    n4 = j - n;
                }
                int n6 = bufferedImage2.getRGB(Math.floorMod(n4, bufferedImage2.getWidth()), Math.floorMod(n5, bufferedImage2.getHeight()));
                int n7 = VqsvBattleRenderer.brightenForAhType1(n3);
                int n8 = scene.battleP7SpecialBlendMode == 1 ? n7 | n6 : (scene.battleP7SpecialBlendMode == 2 ? n6 : n7 & n6);
                bufferedImage.setRGB(j, i, n8);
            }
        }
    }

    private static int brightenForAhType1(int n) {
        int n2 = n >>> 24;
        int n3 = Math.min(255, (n >>> 16 & 0xFF) * 5 + 5);
        int n4 = Math.min(255, (n >>> 8 & 0xFF) * 5 + 5);
        int n5 = Math.min(255, (n & 0xFF) * 5 + 5);
        return n2 << 24 | n3 << 16 | n4 << 8 | n5;
    }

    private static BufferedImage loadTexImage(int n) {
        if (n < 0) {
            return null;
        }
        if (TEX_CACHE.containsKey(n)) {
            return TEX_CACHE.get(n);
        }
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            Path path = assetPaths.texDecodedPng("tex_" + n);
            BufferedImage bufferedImage = new ImageLoader(assetPaths).load(path);
            TEX_CACHE.put(n, bufferedImage);
            return bufferedImage;
        }
        catch (RuntimeException runtimeException) {
            TEX_CACHE.put(n, null);
            return null;
        }
    }

    private static void drawSourceUiFill(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        Color color = graphics2D.getColor();
        graphics2D.setColor(new Color(n5));
        graphics2D.fillRect(n, n2, n3, n4);
        graphics2D.setColor(color);
    }

    private static void drawWarningOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvMsgWarmView vqsvMsgWarmView = VqsvBattleRenderer.noticeRenderState(scene).warningView();
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgwarm.ui");
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 1, 7, 13038591);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 2, 59, 12510962);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 3, 10, 7127803);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 5, 54, 5363945);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 128, vqsvUiLayout.x(8, 76), vqsvUiLayout.y(8, 106));
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvMsgWarmView.widgetText(7), vqsvUiLayout.x(7, 85), vqsvUiLayout.y(7, 119), vqsvUiLayout.w(7, 70), SOURCE_UI_TEXT, scene.battleAnimationTick);
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvMsgWarmView.widgetText(6), vqsvUiLayout.x(6, 89), vqsvUiLayout.y(6, 170), vqsvUiLayout.w(6, 60), SOURCE_UI_TEXT, scene.battleAnimationTick);
    }

    static void drawSmsInfoOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvBattleNoticeRenderState vqsvBattleNoticeRenderState = VqsvBattleRenderer.noticeRenderState(scene);
        VqsvBattleRenderer.drawSmsInfoOverlay(graphics2D, uiFont, vqsvBattleNoticeRenderState.title, vqsvBattleNoticeRenderState.prompt);
    }

    static void drawSmsInfoOverlay(Graphics2D graphics2D, UiFont uiFont, String string, String string2) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("smsInfo.ui");
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 3, 9, 13038079);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 1, 159, 12444911);
        VqsvBattleRenderer.drawSourceWidgetFill(graphics2D, vqsvUiLayout, 2, 11, 8573179);
        VqsvBattleRenderer.drawSourceWidgetCell(graphics2D, vqsvUiLayout, 4, false, false);
        VqsvBattleRenderer.drawSmsInfoWrappedText(graphics2D, uiFont, vqsvUiLayout, 8, string, SOURCE_UI_TEXT);
        VqsvBattleRenderer.drawSmsInfoCenteredText(graphics2D, uiFont, vqsvUiLayout, 5, string2, SOURCE_UI_TEXT);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "X\u00e1c nh\u1eadn", vqsvUiLayout.x(10, 52), vqsvUiLayout.y(10, 240), Math.max(54, vqsvUiLayout.w(10, 24)), Color.WHITE);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Ph\u1ea3n h\u1ed3i", Math.max(130, vqsvUiLayout.x(11, 167) - 36), vqsvUiLayout.y(11, 240), Math.max(58, vqsvUiLayout.w(11, 24)), Color.WHITE);
    }

    private static void drawSmsInfoWrappedText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, Color color) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n2 = uiWidget == null ? 62 : uiWidget.x;
        int n3 = uiWidget == null ? 101 : uiWidget.y;
        int n4 = uiWidget == null ? 118 : Math.max(1, uiWidget.w);
        int n5 = uiWidget == null ? 68 : Math.max(1, uiWidget.h);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n2, n3 - 1, n4, n5 + 2);
        String string2 = String.format("#%06x%s", color.getRGB() & 0xFFFFFF, TextBox.decodeMojibake(string));
        uiFont.drawTagged(graphics2D, string2, n2, n3, n4, TextBox.visibleLength(string2));
        graphics2D.setClip(shape);
    }

    private static void drawSmsInfoCenteredText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, Color color) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        int n2 = uiWidget == null ? 66 : uiWidget.x;
        int n3 = uiWidget == null ? 188 : uiWidget.y;
        int n4 = uiWidget == null ? 100 : Math.max(1, uiWidget.w);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, string, n2, n3, n4, color);
    }

    private static void drawLevelUpOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvBattleLevelUpView vqsvBattleLevelUpView;
        VqsvBattleLevelUpView vqsvBattleLevelUpView2 = vqsvBattleLevelUpView = scene.battleLevelUpView == null ? VqsvBattleLevelUpView.EMPTY : scene.battleLevelUpView;
        if (!vqsvBattleLevelUpView.visible) {
            return;
        }
        if (!vqsvBattleLevelUpView.leveled) {
            return;
        }
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 43, 55, 158, 202, 9033967);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 46, 78, 150, 9, 13038591);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 46, 87, 150, 159, 0xF7FFFF);
        VqsvBattleRenderer.drawSourceUiFill(graphics2D, 46, 246, 150, 11, 8573179);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 1, 43, 55);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 8, 78, 94);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 17, 50, 90);
        VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 15, 144, 90);
        VqsvBattleRenderer.drawCenteredTinyText(graphics2D, uiFont, "Th\u0103ng c\u1ea5p", 70, 60, 100, Color.WHITE);
        if (vqsvBattleLevelUpView.visualId >= 0) {
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(78, 90, 90, 88);
            VqsvBattleRenderer.drawBattleSprite(graphics2D, vqsvBattleLevelUpView.visualId, 78, 90, 90, 88, 7, 0, 0, VqsvBattleRenderer.idleCursor(vqsvBattleLevelUpView.visualId, 0, scene.battleAnimationTick));
            graphics2D.setClip(shape);
        }
        VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvBattleLevelUpView.name, 53, 84, 72, SOURCE_UI_TEXT, scene.battleLevelUpTicks);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, "lv", 150, 82, 12, SOURCE_UI_TEXT);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, String.valueOf(vqsvBattleLevelUpView.level), 165, 82, 24, SOURCE_UI_TEXT);
        VqsvBattleRenderer.drawLevelUpStats(graphics2D, uiFont, vqsvBattleLevelUpView, scene.battleLevelUpTicks);
        if (!vqsvBattleLevelUpView.message.isEmpty()) {
            VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, vqsvBattleLevelUpView.message, 76, 240, 96, SOURCE_UI_TEXT, scene.battleLevelUpTicks);
        }
    }

    private static void drawLevelUpStats(Graphics2D graphics2D, UiFont uiFont, VqsvBattleLevelUpView vqsvBattleLevelUpView, int n) {
        String[] stringArray = new String[]{"M\u1ec7nh", "C\u00f4ng", "Ph\u00f2ng", "Min"};
        int[] nArray = new int[]{182, 196, 209, 222};
        int[] nArray2 = new int[]{188, 201, 214, 227};
        for (int i = 0; i < 4; ++i) {
            int n2 = i == 0 ? 15 : 16;
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, n2, 59, nArray2[i]);
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, n2, 139, nArray2[i]);
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, 22, 114, nArray2[i] - 1);
            VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, stringArray[i], 65, nArray[i], 12, SOURCE_UI_TEXT, n);
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, String.valueOf(vqsvBattleLevelUpView.oldStats[i]), 80, nArray[i], 24, SOURCE_UI_TEXT);
            VqsvBattleRenderer.drawMarqueeTinyBattleText(graphics2D, uiFont, stringArray[i], 145, nArray[i], 12, SOURCE_UI_TEXT, n);
            VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, String.valueOf(vqsvBattleLevelUpView.newStats[i]), 160, nArray[i], 24, SOURCE_UI_TEXT);
        }
    }

    private static void drawCatchAnimation(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, VqsvBattleCatchRenderState vqsvBattleCatchRenderState) {
        if (vqsvBattleCatchRenderState.effectVisible) {
            VqsvBattleRenderer.drawCatchEffectType8(graphics2D, scene, vqsvBattleCatchRenderState);
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(vqsvBattleCatchRenderState.spriteId);
        spriteAnimator.setState(Math.max(0, vqsvBattleCatchRenderState.phase));
        spriteAnimator.setCursor(Math.max(0, vqsvBattleCatchRenderState.animCursor));
        if (vqsvBattleCatchRenderState.phase == 3) {
            int[] nArray = VqsvBattleRenderer.enemyCatchSuccessGroundPoint(scene);
            VqsvBattleRenderer.drawCatchBallVisibleCenterAt(graphics2D, spriteAnimator, nArray[0], nArray[1]);
        } else if (vqsvBattleCatchRenderState.phase == 0) {
            int[] nArray = VqsvBattleRenderer.catchThrowPoint(scene, spriteAnimator);
            VqsvBattleRenderer.drawCatchBallVisibleCenterAt(graphics2D, spriteAnimator, nArray[0], nArray[1]);
        } else {
            int[] nArray = VqsvBattleRenderer.enemyCaptureBallPoint(scene, spriteAnimator);
            VqsvBattleRenderer.drawCatchBallVisibleCenterAt(graphics2D, spriteAnimator, nArray[0], nArray[1]);
        }
    }

    private static void drawNpcEnemyEntryOverlay(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout.UiWidget uiWidget;
        VqsvBattleNpcEnemyEntryRenderState vqsvBattleNpcEnemyEntryRenderState = VqsvBattleRenderer.npcEnemyEntryRenderState(scene);
        if (vqsvBattleNpcEnemyEntryRenderState.step >= 5) {
            VqsvBattleRenderer.drawBattleBackground(graphics2D, scene);
        } else {
            graphics2D.setColor(Color.BLACK);
            graphics2D.fillRect(0, 0, 240, 320);
        }
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("npcEnemy.ui");
        VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 296, vqsvBattleNpcEnemyEntryRenderState.mainCell, vqsvUiLayout.x(1, 0), vqsvUiLayout.y(1, 71));
        VqsvBattleRenderer.drawNpcEntryPortraits(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState);
        VqsvBattleRenderer.drawNpcEntryTeamSlots(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState);
        VqsvBattleRenderer.drawNpcEntryLabels(graphics2D, uiFont, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, scene.battleAnimationTick);
        if (vqsvBattleNpcEnemyEntryRenderState.overlay36 && (uiWidget = vqsvUiLayout.widget(36)) != null) {
            Color color = graphics2D.getColor();
            graphics2D.setColor(new Color(255, 255, 255, 92));
            graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), VqsvBattleRenderer.sourceWidgetHeight(uiWidget));
            graphics2D.setColor(color);
        }
    }

    private static void drawNpcEntryPortraits(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, VqsvBattleNpcEnemyEntryRenderState vqsvBattleNpcEnemyEntryRenderState) {
        VqsvBattleRenderer.drawNpcEntryPortrait(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 2, vqsvBattleNpcEnemyEntryRenderState.enemyVisualId, false);
        VqsvBattleRenderer.drawNpcEntryPortrait(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 3, vqsvBattleNpcEnemyEntryRenderState.playerVisualId, true);
        VqsvBattleRenderer.drawNpcEntryPortrait(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 34, vqsvBattleNpcEnemyEntryRenderState.enemyVisualId, false);
        VqsvBattleRenderer.drawNpcEntryPortrait(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 35, vqsvBattleNpcEnemyEntryRenderState.playerVisualId, true);
        VqsvBattleRenderer.drawNpcEntryPortrait(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 4, vqsvBattleNpcEnemyEntryRenderState.enemyVisualId, false);
        VqsvBattleRenderer.drawNpcEntryPortrait(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 5, vqsvBattleNpcEnemyEntryRenderState.playerVisualId, true);
    }

    private static void drawNpcEntryPortrait(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, VqsvBattleNpcEnemyEntryRenderState vqsvBattleNpcEnemyEntryRenderState, int n, int n2, boolean bl) {
        if (!vqsvBattleNpcEnemyEntryRenderState.visible[n]) {
            return;
        }
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n3 = Math.max(48, VqsvBattleRenderer.sourceWidgetHeight(uiWidget));
        VqsvBattleRenderer.drawNpcEntryPortrait(graphics2D, n2, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), n3, bl);
    }

    private static void drawNpcEntryPortrait(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, boolean bl) {
        if (n < 0) {
            return;
        }
        VqsvBattleRenderer.drawBattleSprite(graphics2D, n, n2, n3, Math.max(1, n4), Math.max(1, n5), bl ? 7 : 1, VqsvBattleRenderer.battlePetOrientation(n, bl));
    }

    private static void drawNpcEntryTeamSlots(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, VqsvBattleNpcEnemyEntryRenderState vqsvBattleNpcEnemyEntryRenderState) {
        for (int i = 6; i <= 29; ++i) {
            VqsvUiLayout.UiWidget uiWidget;
            if (vqsvBattleNpcEnemyEntryRenderState.cells[i] < 0 || (uiWidget = vqsvUiLayout.widget(i)) == null) continue;
            int n = uiWidget.x;
            if (vqsvBattleNpcEnemyEntryRenderState.exitSlotRows && i >= 7 && i < 19 && i % 2 == 1) {
                n = 172 + 17 * (i - 7) / 2;
            } else if (vqsvBattleNpcEnemyEntryRenderState.exitSlotRows && i >= 19 && i < 31 && i % 2 == 1) {
                n = -30 + 17 * (i - 19) / 2;
            }
            VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 296, vqsvBattleNpcEnemyEntryRenderState.cells[i], n, uiWidget.y);
        }
    }

    private static void drawNpcEntryLabels(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, VqsvBattleNpcEnemyEntryRenderState vqsvBattleNpcEnemyEntryRenderState, int n) {
        VqsvBattleRenderer.drawNpcEntryCell(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 30);
        VqsvBattleRenderer.drawNpcEntryCell(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 31);
        VqsvBattleRenderer.drawNpcEntryCell(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 32);
        VqsvBattleRenderer.drawNpcEntryCell(graphics2D, vqsvUiLayout, vqsvBattleNpcEnemyEntryRenderState, 33);
        if (vqsvBattleNpcEnemyEntryRenderState.cells[30] >= 0) {
            VqsvBattleRenderer.drawNpcEntryText(graphics2D, uiFont, vqsvUiLayout, 30, vqsvBattleNpcEnemyEntryRenderState.enemyName, new Color(0xFFFFFF), n);
        }
        if (vqsvBattleNpcEnemyEntryRenderState.cells[31] >= 0) {
            VqsvBattleRenderer.drawNpcEntryText(graphics2D, uiFont, vqsvUiLayout, 31, vqsvBattleNpcEnemyEntryRenderState.playerName, new Color(0xFFFFFF), n);
        }
        if (vqsvBattleNpcEnemyEntryRenderState.cells[32] >= 0) {
            VqsvBattleRenderer.drawNpcEntryText(graphics2D, uiFont, vqsvUiLayout, 32, "VS", new Color(16773482), n);
        }
    }

    private static void drawNpcEntryCell(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, VqsvBattleNpcEnemyEntryRenderState vqsvBattleNpcEnemyEntryRenderState, int n) {
        if (vqsvBattleNpcEnemyEntryRenderState.cells[n] < 0) {
            return;
        }
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget != null) {
            VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 296, vqsvBattleNpcEnemyEntryRenderState.cells[n], uiWidget.x, uiWidget.y);
        }
    }

    private static void drawNpcEntryText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, Color color, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        VqsvBattleRenderer.drawSourceWidgetText(graphics2D, uiFont, string, uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), VqsvBattleRenderer.sourceWidgetHeight(uiWidget), color, n2, uiWidget.b);
    }

    private static void drawCatchBallVisibleCenterAt(Graphics2D graphics2D, SpriteAnimator spriteAnimator, int n, int n2) {
        int n3 = spriteAnimator.currentCellId();
        int[] nArray = spriteAnimator.currentCellBounds();
        if (n3 < 0 || nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteCellImage(spriteAnimator, n3, nArray, 0);
        if (bufferedImage == null) {
            return;
        }
        int[] nArray2 = VqsvBattleRenderer.opaqueBounds(bufferedImage);
        if (nArray2 == null) {
            return;
        }
        int n4 = n - nArray2[0] - nArray2[2] / 2;
        int n5 = n2 - nArray2[1] - nArray2[3] / 2;
        graphics2D.drawImage((Image)bufferedImage, n4, n5, null);
    }

    private static int[] catchThrowPoint(VqsvGameRuntime.Scene scene, SpriteAnimator spriteAnimator) {
        int[] nArray = VqsvBattleRenderer.playerThrowBallPoint(scene);
        int[] nArray2 = VqsvBattleRenderer.enemyCaptureBallPoint(scene, spriteAnimator);
        int n = Math.max(1, spriteAnimator.frameCount());
        int n2 = Math.max(0, Math.min(spriteAnimator.cursor(), n - 1));
        int n3 = nArray[0] + (nArray2[0] - nArray[0]) * n2 / Math.max(1, n - 1);
        int n4 = nArray[1] + (nArray2[1] - nArray[1]) * n2 / Math.max(1, n - 1);
        return new int[]{n3, n4};
    }

    private static int[] playerThrowBallPoint(VqsvGameRuntime.Scene scene) {
        int[] nArray = VqsvBattleRenderer.playerVisibleSpriteRect(scene);
        return new int[]{nArray[0] + nArray[2] / 2, nArray[1] + nArray[3] / 2};
    }

    private static int[] enemyCaptureBallPoint(VqsvGameRuntime.Scene scene, SpriteAnimator spriteAnimator) {
        int[] nArray = VqsvBattleRenderer.enemyVisibleSpriteRect(scene);
        int[] nArray2 = VqsvBattleRenderer.enemyGroundMarkerRect(scene);
        int n = VqsvBattleRenderer.catchBallVisibleHeight(spriteAnimator);
        int n2 = nArray2[0] + nArray2[2] / 2;
        int n3 = nArray[1] - Math.max(3, n / 2) + 1;
        return new int[]{n2, n3};
    }

    private static int[] enemyCatchSuccessGroundPoint(VqsvGameRuntime.Scene scene) {
        int[] nArray = VqsvBattleRenderer.enemyGroundMarkerRect(scene);
        int n = nArray[0] + nArray[2] / 2;
        int n2 = nArray[1] + nArray[3] / 2;
        return new int[]{n, n2};
    }

    private static int catchBallVisibleHeight(SpriteAnimator spriteAnimator) {
        int n = spriteAnimator.currentCellId();
        int[] nArray = spriteAnimator.currentCellBounds();
        if (n < 0 || nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return 12;
        }
        BufferedImage bufferedImage = VqsvBattleRenderer.renderSpriteCellImage(spriteAnimator, n, nArray, 0);
        int[] nArray2 = bufferedImage == null ? null : VqsvBattleRenderer.opaqueBounds(bufferedImage);
        return nArray2 == null ? Math.max(1, nArray[3]) : Math.max(1, nArray2[3]);
    }

    private static BufferedImage renderSpriteCellImage(SpriteAnimator spriteAnimator, int n, int[] nArray, int n2) {
        BufferedImage bufferedImage = new BufferedImage(nArray[2], nArray[3], 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        spriteAnimator.drawCell(graphics2D, n, -nArray[0], -nArray[1], n2);
        graphics2D.dispose();
        VqsvBattleRenderer.normalizeJavaMeEffectPixels(bufferedImage);
        return bufferedImage;
    }

    private static void drawCatchEffectType8(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, VqsvBattleCatchRenderState vqsvBattleCatchRenderState) {
        int n;
        if (scene.battleEnemyVisualId < 0) {
            return;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(scene.battleEnemyVisualId);
        int[] nArray = spriteAnimator.cellBounds(n = spriteAnimator.cellIdAtFrame(0, 0));
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            VqsvBattleRenderer.drawBattleSprite(graphics2D, scene.battleEnemyVisualId, VqsvBattleRenderer.sourceBattleActorX(scene, false) + VqsvBattleRenderer.enemyOffsetX(scene) + vqsvBattleCatchRenderState.effectDx, VqsvBattleRenderer.sourceBattleActorY(scene, false) + VqsvBattleRenderer.enemyOffsetY(scene) + vqsvBattleCatchRenderState.effectDy, 96, 118, 7, 0);
            return;
        }
        BufferedImage bufferedImage = new BufferedImage(nArray[2], nArray[3], 2);
        Graphics2D graphics2D2 = bufferedImage.createGraphics();
        graphics2D2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        spriteAnimator.drawCell(graphics2D2, n, -nArray[0], -nArray[1], 0);
        graphics2D2.dispose();
        VqsvBattleRenderer.brightenOpaquePixels(bufferedImage, 50);
        int n2 = Math.max(1, vqsvBattleCatchRenderState.effectScale10);
        int n3 = Math.max(1, bufferedImage.getWidth() * n2 / 10);
        int n4 = Math.max(1, bufferedImage.getHeight() * n2 / 10);
        int n5 = VqsvBattleRenderer.sourceBattleActorX(scene, false) + VqsvBattleRenderer.enemyOffsetX(scene);
        int n6 = VqsvBattleRenderer.sourceBattleActorY(scene, false) + VqsvBattleRenderer.enemyOffsetY(scene);
        int n7 = nArray[0] * n2 / 10;
        int n8 = nArray[1] * n2 / 10;
        int n9 = n5 + n7 + vqsvBattleCatchRenderState.effectDx;
        int n10 = n6 + n8 + vqsvBattleCatchRenderState.effectDy;
        Object object = graphics2D.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics2D.drawImage(bufferedImage, n9, n10, n3, n4, null);
        if (object == null) {
            graphics2D.getRenderingHints().remove(RenderingHints.KEY_INTERPOLATION);
        } else {
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
        }
    }

    private static int[] enemyVisibleSpriteRect(VqsvGameRuntime.Scene scene) {
        int n = VqsvBattleRenderer.sourceBattleActorX(scene, false) + VqsvBattleRenderer.enemyOffsetX(scene);
        int n2 = VqsvBattleRenderer.sourceBattleActorY(scene, false) + VqsvBattleRenderer.enemyOffsetY(scene);
        if (scene.battleEnemyVisualId < 0) {
            return new int[]{n, n2, 96, 118};
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(scene.battleEnemyVisualId);
        int[] nArray = spriteAnimator.animationBounds(Math.max(0, scene.battleP7BaseStateEnemySide));
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return new int[]{n, n2, 96, 118};
        }
        return new int[]{n + nArray[0], n2 + nArray[1], nArray[2], nArray[3]};
    }

    private static int[] playerVisibleSpriteRect(VqsvGameRuntime.Scene scene) {
        int n = VqsvBattleRenderer.sourceBattleActorX(scene, true) + VqsvBattleRenderer.playerOffsetX(scene);
        int n2 = VqsvBattleRenderer.sourceBattleActorY(scene, true) + VqsvBattleRenderer.playerOffsetY(scene);
        if (scene.battlePlayerVisualId < 0) {
            return new int[]{n, n2, 96, 95};
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(scene.battlePlayerVisualId);
        int[] nArray = spriteAnimator.animationBounds(Math.max(0, scene.battleP7BaseStatePlayerSide));
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return new int[]{n, n2, 96, 95};
        }
        return new int[]{n + nArray[0], n2 + nArray[1], nArray[2], nArray[3]};
    }

    private static int[] enemyGroundMarkerRect(VqsvGameRuntime.Scene scene) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(294);
        spriteAnimator.setState(0);
        int n = VqsvBattleRenderer.sourceBattleMarkerX(scene, false) + VqsvBattleRenderer.sideOffsetX(scene, false);
        int n2 = VqsvBattleRenderer.sourceBattleMarkerY(scene, false) + VqsvBattleRenderer.sideOffsetY(scene, false);
        int[] nArray = spriteAnimator.animationBounds(0);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return new int[]{n, n2, 64, 24};
        }
        return new int[]{n + nArray[0], n2 + nArray[1], nArray[2], nArray[3]};
    }

    private static int[] opaqueBounds(BufferedImage bufferedImage) {
        int n = Integer.MAX_VALUE;
        int n2 = Integer.MAX_VALUE;
        int n3 = Integer.MIN_VALUE;
        int n4 = Integer.MIN_VALUE;
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n5 = bufferedImage.getRGB(j, i);
                if (n5 >>> 24 == 0 || n5 == 0xFFFFFF) continue;
                n = Math.min(n, j);
                n2 = Math.min(n2, i);
                n3 = Math.max(n3, j);
                n4 = Math.max(n4, i);
            }
        }
        if (n == Integer.MAX_VALUE) {
            return null;
        }
        return new int[]{n, n2, n3 - n + 1, n4 - n2 + 1};
    }

    private static void brightenOpaquePixels(BufferedImage bufferedImage, int n) {
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                int n2 = bufferedImage.getRGB(j, i);
                int n3 = n2 >>> 24;
                if (n3 == 0) continue;
                int n4 = Math.min(255, (n2 >>> 16 & 0xFF) + n);
                int n5 = Math.min(255, (n2 >>> 8 & 0xFF) + n);
                int n6 = Math.min(255, (n2 & 0xFF) + n);
                bufferedImage.setRGB(j, i, n3 << 24 | n4 << 16 | n5 << 8 | n6);
            }
        }
    }

    private static void drawStatusSlots(Graphics2D graphics2D, int n, int n2, int n3, int n4, boolean bl, int[] nArray, int[] nArray2, BattleStatusPresentation[] battleStatusPresentationArray) {
        if (battleStatusPresentationArray != null && battleStatusPresentationArray.length > 0) {
            int n5 = Math.min(6, battleStatusPresentationArray.length);
            for (int i = 0; i < n5; ++i) {
                int n6;
                BattleStatusPresentation battleStatusPresentation = battleStatusPresentationArray[i];
                int n7 = n6 = bl ? -i * 15 : i * 15;
                if (battleStatusPresentation.iconKind == BattleStatusPresentation.IconKind.RAINBOW_RESOURCE) {
                    BufferedImage bufferedImage = VqsvBattleRenderer.rainbowStatusIcon(battleStatusPresentation.resourcePath);
                    if (bufferedImage != null) {
                        graphics2D.drawImage((Image)bufferedImage, n + n6, n2, null);
                    }
                } else {
                    VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 325, battleStatusPresentation.lietHoaAtlasCell, n + n6, n2);
                }
                VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, VqsvBattleRenderer.durationCell(battleStatusPresentation.remainingDuration), n3 + n6, n4);
            }
            return;
        }
        for (int i = 0; i < 6; ++i) {
            int n8 = bl ? -i * 15 : i * 15;
            VqsvBattleRenderer.drawSpriteCellTopLeft(graphics2D, 325, VqsvBattleRenderer.statusCell(nArray, i, 0), n + n8, n2);
            VqsvBattleRenderer.drawBattleUiCellTopLeft(graphics2D, VqsvBattleRenderer.statusCell(nArray2, i, 145), n3 + n8, n4);
        }
    }

    private static void drawRainbowSkillAnimation(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        RainbowSkillAnimationView rainbowSkillAnimationView = scene.battleRainbowSkillAnimation;
        if (rainbowSkillAnimationView == null || !rainbowSkillAnimationView.visible || rainbowSkillAnimationView.groupId < 0 || rainbowSkillAnimationView.cellId < 0) {
            return;
        }
        if (rainbowSkillAnimationView.groupId >= 6) {
            VqsvBattleRenderer.drawVqsv4SkillAnimation(graphics2D, scene, rainbowSkillAnimationView);
            return;
        }
        RainbowSkillAnimationCatalog.Group group = RainbowSkillAnimationCatalog.instance().group(rainbowSkillAnimationView.groupId);
        int[][] nArray = group.cellComponents(rainbowSkillAnimationView.cellId);
        boolean bl = rainbowSkillAnimationView.targetPlayerSide;
        int n = rainbowSkillAnimationView.targetSlot;
        boolean bl2 = rainbowSkillAnimationView.targetPlayerSide;
        if (rainbowSkillAnimationView.stableSkillKey.endsWith("-27") || rainbowSkillAnimationView.stableSkillKey.endsWith("-28")) {
            boolean bl3 = bl2 = !bl2;
            if (VqsvBattleRenderer.battleRenderState(scene).simultaneous2v2() && n >= 0) {
                n = (n + 2) % 4;
            }
        }
        int n2 = VqsvBattleRenderer.p7ActorX(scene, n, bl2) + (bl2 ? -24 : 0);
        int n3 = VqsvBattleRenderer.p7ActorY(scene, n, bl2) + (bl2 ? -17 : -6);
        int[] nArray2 = new int[]{0, 5, 3, 6, 2, 4, 1, 7};
        for (int[] nArray3 : nArray) {
            int[] nArray4;
            if (nArray3.length < 4 || (nArray4 = group.frameRegion(nArray3[0])) == null) continue;
            int n4 = Math.floorMod(nArray3[3], 8);
            int n5 = !bl ? n4 : (n4 + 4) % 8;
            int n6 = nArray2[n5];
            BufferedImage bufferedImage = group.image.getSubimage(nArray4[0], nArray4[1], nArray4[2], nArray4[3]);
            BufferedImage bufferedImage2 = MidpTransform.transform(bufferedImage, n6);
            int n7 = n2 + nArray3[1] * (!bl ? 1 : -1);
            if (bl) {
                n7 -= bufferedImage2.getWidth();
            }
            int n8 = n3 + nArray3[2];
            graphics2D.drawImage((Image)bufferedImage2, n7, n8, null);
        }
    }

    private static void drawVqsv4SkillAnimation(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, RainbowSkillAnimationView rainbowSkillAnimationView) {
        RainbowSkillAnimationCatalog.Vqsv4Animation vqsv4Animation = RainbowSkillAnimationCatalog.instance().vqsv4Animation(rainbowSkillAnimationView.groupId);
        if (rainbowSkillAnimationView.frameIndex < 0 || rainbowSkillAnimationView.frameIndex >= vqsv4Animation.frameCount) {
            return;
        }
        boolean bl = vqsv4Animation.anchoredToCaster();
        int n = bl ? rainbowSkillAnimationView.casterSlot : rainbowSkillAnimationView.targetSlot;
        boolean bl2 = bl ? rainbowSkillAnimationView.casterPlayerSide : rainbowSkillAnimationView.targetPlayerSide;
        boolean bl3 = bl;
        int n2 = bl3 ? 46 : 177;
        int n3 = bl3 ? 206 : 97;
        int n4 = vqsv4Animation.anchorX - n2 + vqsv4Animation.originX;
        int n5 = vqsv4Animation.anchorY - n3 + vqsv4Animation.originY;
        boolean bl4 = bl2 != bl3;
        int[] nArray = new int[]{0, 5, 3, 6, 2, 4, 1, 7};
        int n6 = Math.floorMod(vqsv4Animation.globalTransform + (bl4 ? 4 : 0), 8);
        BufferedImage bufferedImage = MidpTransform.transform(vqsv4Animation.frame(rainbowSkillAnimationView.frameIndex), nArray[n6]);
        int n7 = VqsvBattleRenderer.p7ActorX(scene, n, bl2);
        int n8 = VqsvBattleRenderer.p7ActorY(scene, n, bl2);
        int n9 = bl4 ? n7 - n4 - bufferedImage.getWidth() : n7 + n4;
        int n10 = n8 + n5;
        graphics2D.drawImage((Image)bufferedImage, n9, n10, null);
    }

    private static int durationCell(int n) {
        return n <= 0 ? 145 : 134 + Math.min(11, n);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static BufferedImage rainbowStatusIcon(String string) {
        if (string == null) return null;
        if (string.isEmpty()) {
            return null;
        }
        if (STATUS_ICON_CACHE.containsKey(string)) {
            return STATUS_ICON_CACHE.get(string);
        }
        try (InputStream inputStream = VqsvBattleRenderer.class.getResourceAsStream(string);){
            if (inputStream == null) {
                BufferedImage bufferedImage2 = null;
                return bufferedImage2;
            }
            BufferedImage bufferedImage3 = ImageIO.read(inputStream);
            if (bufferedImage3 != null) {
                STATUS_ICON_CACHE.put(string, bufferedImage3);
            }
            BufferedImage bufferedImage = bufferedImage3;
            return bufferedImage;
        }
        catch (IOException iOException) {
            return null;
        }
    }

    private static int statusCell(int[] nArray, int n, int n2) {
        if (nArray == null || n < 0 || n >= nArray.length) {
            return n2;
        }
        return nArray[n];
    }

    private static void drawBattlePercent(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3) {
        Color color = n3 > 100 ? new Color(16773536) : (n3 < 100 ? new Color(12114175) : Color.WHITE);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, n3 + "%", n, n2 + 1, 28, color);
    }

    private static void drawTinyBattleText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, Color color) {
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, n3, 18);
        uiFont.drawTaggedLine(graphics2D, string, n, n2, TextBox.visibleLength(TextBox.decodeMojibake(string)), color.getRGB() & 0xFFFFFF);
        graphics2D.setClip(shape);
    }

    private static String fitTinyBattleText(UiFont uiFont, String string, int n) {
        int n2;
        String string2 = TextBox.decodeMojibake(string == null ? "" : string);
        if (uiFont.taggedWidth(string2) <= n) {
            return string2;
        }
        String string3 = "...";
        for (n2 = string2.length(); n2 > 0 && uiFont.taggedWidth(string2.substring(0, n2) + string3) > n; --n2) {
        }
        return n2 <= 0 ? string3 : string2.substring(0, n2).trim() + string3;
    }

    private static void drawMarqueeTinyBattleText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, Color color, int n4) {
        String string2 = TextBox.decodeMojibake(string);
        int n5 = uiFont.taggedWidth(string2);
        int n6 = 0;
        if (n5 > n3) {
            int n7 = n5 + n3;
            n6 = (Math.max(0, n4) + n3 / 2) % Math.max(1, n7) - n3;
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, n3, 18);
        uiFont.drawTaggedLine(graphics2D, string2, n - n6, n2, TextBox.visibleLength(string2), color.getRGB() & 0xFFFFFF);
        graphics2D.setClip(shape);
    }

    private static void drawOutlinedTinyBattleText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, Color color, Color color2) {
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n - 1, n2, n3, color2);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n + 1, n2, n3, color2);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n, n2 - 1, n3, color2);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n, n2 + 1, n3, color2);
        VqsvBattleRenderer.drawTinyBattleText(graphics2D, uiFont, string, n, n2, n3, color);
    }

    private static int idleCursor(int n, int n2, int n3) {
        if (n < 0) {
            return 0;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(Math.max(0, n2));
        return spriteAnimator.cursorAtElapsedTick(n3);
    }

    private static int baseCursor(int n, int n2, int n3, int n4) {
        if (n3 >= 0) {
            return n3;
        }
        return VqsvBattleRenderer.idleCursor(n, n2, n4);
    }

    private static void drawSourceHpBar(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        int n5 = Math.max(0, Math.min(n3 - 2, n4 * (n3 - 2) / 100));
        graphics2D.setColor(new Color(0x575757));
        graphics2D.fillRect(n, n2, n3, 8);
        graphics2D.setColor(new Color(926000));
        graphics2D.drawRect(n, n2, n3 - 1, 7);
        graphics2D.setColor(new Color(5894472));
        if (n5 > 0) {
            graphics2D.fillRect(n + 1, n2 + 1, n5, 6);
        }
        graphics2D.setColor(new Color(0xFFFFFF));
        graphics2D.drawLine(n + 1, n2 + 1, n + n3 - 2, n2 + 1);
    }

    private static int hpPercent(int n, int n2) {
        return Math.max(0, Math.min(100, n * 100 / Math.max(1, n2)));
    }

    private static void drawBattleHpTrack(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        int n6 = Math.max(1, n5);
        int n7 = Math.max(0, Math.min(n3 - 2, n4 * (n3 - 2) / n6));
        graphics2D.setColor(new Color(0x646464));
        graphics2D.fillRect(n, n2, n3, 6);
        graphics2D.setColor(Color.BLACK);
        graphics2D.drawRect(n, n2, n3, 6);
        graphics2D.setColor(new Color(5817672));
        graphics2D.fillRect(n + 1, n2 + 1, n7, 5);
    }

    private static void drawBattleHpBar(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5) {
        int n6 = Math.max(1, n4);
        int n7 = Math.max(0, Math.min(96, n3 * 96 / n6));
        graphics2D.setColor(Color.WHITE);
        graphics2D.drawRect(n, n2, 100, 8);
        graphics2D.setColor(new Color(n5));
        graphics2D.fillRect(n + 2, n2 + 2, n7, 5);
    }

    private static final class P7SpecialCell {
        final BufferedImage image;
        final int x;
        final int y;

        P7SpecialCell(BufferedImage bufferedImage, int n, int n2) {
            this.image = bufferedImage;
            this.x = n;
            this.y = n2;
        }
    }
}

