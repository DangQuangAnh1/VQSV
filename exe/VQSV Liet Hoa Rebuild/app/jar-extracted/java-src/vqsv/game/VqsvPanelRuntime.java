/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vqsv.battle.BattleRequest;
import vqsv.battle.data.BadgeRow;
import vqsv.battle.data.BattleHeldItemRow;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.SpecialRewardRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.charm.RainbowCharmService;
import vqsv.core.GameConfig;
import vqsv.data.ItemDefinition;
import vqsv.data.UnifiedBadgeCatalog;
import vqsv.data.UnifiedItemAliasRecord;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;
import vqsv.fashion.FashionAcquisitionService;
import vqsv.fashion.FashionEconomyCatalog;
import vqsv.fashion.FashionEconomyEntry;
import vqsv.fashion.FashionUiAssetCatalog;
import vqsv.fashion.SourceFashionCatalog;
import vqsv.fashion.SourceFashionRecord;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleThenResumeWorldRuntime;
import vqsv.game.BichThuyHubRuntime;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.GiftCodeCatalog;
import vqsv.game.GiftCodeService;
import vqsv.game.NiemThoEggQuestProgress;
import vqsv.game.VqsvBagUiLayout;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRenderer;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPlayerAppearanceRuntime;
import vqsv.game.VqsvRideRuntime;
import vqsv.game.VqsvSaveRuntime;
import vqsv.game.VqsvShopCurrencyRenderer;
import vqsv.game.VqsvShopUiLayout;
import vqsv.game.VqsvSourceEvolutionRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.game.VqsvSourceStoryState;
import vqsv.game.VqsvWharfTravelRuntime;
import vqsv.gameplay.DailyBadgeRewardService;
import vqsv.gameplay.EggService;
import vqsv.gameplay.PanelDecisionService;
import vqsv.gameplay.PetBankExpansionService;
import vqsv.gameplay.PortableShopService;
import vqsv.gameplay.RegionalChallengeService;
import vqsv.gameplay.WorldItemShopService;
import vqsv.gameplay.WorldPetRecoveryService;
import vqsv.gameplay.WorldRealtimeClock;
import vqsv.inventory.BagItemState;
import vqsv.inventory.EquipmentState;
import vqsv.inventory.MaterialStack;
import vqsv.inventory.SpecialRewardState;
import vqsv.pet.PetState;
import vqsv.progression.EvolutionCandidate;
import vqsv.progression.RideProgression;
import vqsv.progression.UnifiedEvolutionCatalog;
import vqsv.quest.BranchTask;
import vqsv.quest.SourceTaskOfferCatalog;
import vqsv.render.SpriteAnimator;
import vqsv.render.UnifiedBadgeIconRenderer;
import vqsv.render.UnifiedItemIconRenderer;
import vqsv.resource.AssetPaths;
import vqsv.resource.ResourceLocator;
import vqsv.source.PetSourceAdapter;
import vqsv.text.VqsvText;
import vqsv.ui.layout.UiScrollbarMath;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.TextBox;
import vqsv.ui.text.UiFont;
import vqsv.world.EggPreviewCatalog;
import vqsv.world.V4EggCatalog;
import vqsv.world.WorldTransmitEngine;

final class VqsvPanelRuntime {
    private static final int[] MENU_ROW_WIDGETS = new int[]{15, 5, 6, 7, 8, 9};
    private static final int GAME_MENU_VISIBLE_ROWS = 6;
    private static final int GAME_MENU_SCROLL_X = 157;
    private static final int GAME_MENU_SCROLL_Y = 105;
    private static final int GAME_MENU_SCROLL_W = 4;
    private static final int GAME_MENU_SCROLL_H = 100;
    private static final int[] SYSTEM_ROW_WIDGETS = new int[]{6, 7, 8, 9};
    private static final int[] PORTABLE_SHOP_ROW_WIDGETS = new int[]{16, 8, 9, 10};
    private static final int[] SOURCE_EAST_WHARF_ROW_WIDGETS = new int[]{5, 6, 7};
    private static final int[] SOURCE_TEMPLE_WHARF_ROW_WIDGETS = new int[]{5, 6, 7, 8, 9};
    private static final int[] SOURCE_CONVENIENCE_ROW_WIDGETS = new int[]{5, 6, 7, 8, 9};
    private static final int[] SOURCE_PET_BANK_ROW_WIDGETS = new int[]{6, 7, 9};
    private static final int[] SOURCE_WORLD_SHOP_ROW_WIDGETS = new int[]{6, 7, 9, 8};
    private static final int[] SHOPBUY_ROW_BACKGROUNDS = new int[]{12, 17, 22, 27, 32};
    private static final int[] SHOPBUY_ROW_ICONS = new int[]{51, 52, 53, 54, 55};
    private static final int[] SHOPBUY_ROW_NAMES = new int[]{14, 19, 24, 29, 34};
    private static final int[] SHOPBUY_ROW_PRICES = new int[]{15, 20, 25, 30, 35};
    private static final int[] SHOPBUY_ROW_CURRENCIES = new int[]{45, 46, 47, 48, 49};
    private static final int[] BAG_ROW_BACKGROUNDS = new int[]{17, 22, 27, 32, 37};
    private static final int[] BAG_ROW_ICONS = new int[]{18, 23, 28, 33, 38};
    private static final int[] BAG_ROW_NAMES = new int[]{19, 24, 29, 34, 39};
    private static final int[] BAG_ROW_COUNTS = new int[]{20, 25, 30, 35, 40};
    private static final int[] BAG_TAB_WIDGETS = new int[]{9, 10, 11, 12};
    private static final int[] BAG_EQUIP_ROW_BACKGROUNDS = new int[]{58, 63, 68, 73, 78};
    private static final int[] BAG_EQUIP_ROW_ICONS = new int[]{59, 64, 69, 74, 79};
    private static final int[] BAG_EQUIP_ROW_NAMES = new int[]{60, 65, 70, 75, 80};
    private static final int[] BAG_EQUIP_ROW_STATUS = new int[]{61, 66, 71, 76, 81};
    private static final int[] BAG_MATERIAL_ROW_BACKGROUNDS = new int[]{97, 102, 107, 112, 117};
    private static final int[] BAG_MATERIAL_ROW_ICONS = new int[]{98, 103, 108, 113, 118};
    private static final int[] BAG_MATERIAL_ROW_NAMES = new int[]{99, 104, 109, 114, 119};
    private static final int[] BAG_MATERIAL_ROW_COUNTS = new int[]{100, 105, 110, 115, 120};
    private static final int[] BAG_SPECIAL_ROW_ICONS = new int[]{137, 142, 147, 152, 157};
    private static final int[] BAG_SPECIAL_ROW_NAMES = new int[]{138, 143, 148, 153, 158};
    private static final int[] BAG_SPECIAL_ROW_COUNTS = new int[]{139, 144, 149, 154, 159};
    private static final int[] TRANSMIT_ROW_WIDGETS = new int[]{5, 6, 7, 8, 9};
    private static final String[] TRANSMIT_DESTINATIONS = new String[]{"Th\u1ee7y Kimura", "B\u00edch Th\u1ee7y th\u00e0nh", "Nguy\u00ean M\u1ed9c Th\u00e0nh", "Ni\u00eam Th\u1ed5 Th\u00e0nh", "H\u1eafc Th\u1ea1ch th\u00e0nh", "Thi\u00ean kh\u00f4ng", "Xa c\u1ed5"};
    private static final EggService EGG_SERVICE = new EggService();
    private static final PanelDecisionService PANEL_DECISIONS = new PanelDecisionService();
    private static final PortableShopService PORTABLE_SHOP_SERVICE = new PortableShopService();
    private static final DailyBadgeRewardService DAILY_BADGE_REWARD_SERVICE = new DailyBadgeRewardService();
    private static final FashionAcquisitionService FASHION_ACQUISITION_SERVICE = new FashionAcquisitionService();
    private static final WorldItemShopService WORLD_ITEM_SHOP_SERVICE = new WorldItemShopService();
    private static final WorldPetRecoveryService WORLD_PET_RECOVERY_SERVICE = new WorldPetRecoveryService();
    private static final WorldTransmitEngine TRANSMIT_ENGINE = new WorldTransmitEngine();
    private static final RegionalChallengeService REGIONAL_CHALLENGES = new RegionalChallengeService();
    private static final GiftCodeService GIFT_CODE_SERVICE = new GiftCodeService();
    private static final int[] TASK_ROW_BACKGROUNDS = new int[]{11, 16, 21, 26, 31};
    private static final int[] TASK_ROW_NUMBERS = new int[]{12, 17, 22, 27, 32};
    private static final int[] TASK_ROW_NAMES = new int[]{13, 18, 23, 28, 33};
    private static final int[] TASK_ROW_STATUS = new int[]{14, 19, 24, 29, 34};
    private static final int TASK_TAB_SELECTED_COLOR = 11290624;
    static final int RIDE_CLOSE_X = 6;
    static final int RIDE_CLOSE_Y = 6;
    static final int RIDE_CLOSE_SIZE = 22;
    private static final int[] PETMAP_TAB_CELLS = new int[]{6, 7, 8, 9, 10, 11, 12};
    private static final int[] PETMAP_TAB_LABELS = new int[]{13, 14, 15, 16, 17, 18, 19};
    private static final int[] PETMAP_ROW_BACKGROUNDS = new int[]{25, 29, 33, 37, 41};
    private static final int[] PETMAP_ROW_MARKERS = new int[]{44, 45, 46, 47, 48};
    private static final int[] PETMAP_ROW_NAMES = new int[]{27, 31, 35, 39, 43};
    private static final int[] BADGE_SLOT_WIDGETS = new int[]{17, 18, 19, 20, 21, 22, 23, 24};
    private static final int[] BADGE_ICON_WIDGETS = new int[]{25, 26, 27, 28, 29, 30, 31, 32};
    private static final int BADGE_GRID_COLUMNS = 5;
    private static final int BADGE_GRID_ROWS = 2;
    private static final int BADGE_GRID_CAPACITY = 10;
    private static final int BADGE_GRID_X = 50;
    private static final int BADGE_GRID_Y = 99;
    private static final int BADGE_GRID_CELL_SIZE = 30;
    private static final int BADGE_GRID_ICON_SIZE = 28;
    private static final int BADGE_GRID_X_STEP = 28;
    private static final int BADGE_GRID_Y_STEP = 33;
    private static final int BADGE_PREVIEW_X = 125;
    private static final int BADGE_PREVIEW_Y = 174;
    private static final int BADGE_PREVIEW_SIZE = 64;
    private static final Map<Integer, BufferedImage> BADGE_PREVIEW_CACHE = new HashMap<Integer, BufferedImage>();
    private static final String[] PETMAP_TAB_NAMES = new String[]{"H\u1ecfa", "M\u1ed9c", "Th\u1ed5", "Th\u1ee7y", "\u0110i\u1ec7n", "Qu\u1ef7", "Phong"};
    private static final Pattern TASK_TEXT_PATTERN = Pattern.compile("\\[\\s*\"((?:\\\\.|[^\"])*)\"\\s*\\]");
    private static final int TASK_ROUTE_UNKNOWN_INDEX = 20;
    private static final int[][] TASK_ROUTE_LINKS = new int[][]{{0, 1}, {0, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}, {5, 7}, {7, 8}, {7, 9}, {9, 10}, {10, 11}, {10, 12}, {10, 13}, {10, 14}, {11, 17}, {14, 15}, {14, 16}, {16, 18}, {9, 19}};
    private static final TaskMapNode[] TASK_ROUTE_NODES = new TaskMapNode[]{new TaskMapNode(1, 0, "Th\u1ee7y M\u1ed9c Th\u00f4n", 12, 97, "Th\u1ee7y M\u1ed9c", "Th\u00f4n"), new TaskMapNode(1, 1, "\u0110\u01b0\u1eddng nh\u1ecf ph\u00eda \u0110\u00f4ng", 56, 97, "\u0110\u01b0\u1eddng", "ph\u00eda \u0110\u00f4ng"), new TaskMapNode(1, 2, "\u0110\u01b0\u1eddng nh\u1ecf ph\u00eda Nam", 12, 121, "\u0110\u01b0\u1eddng", "ph\u00eda Nam"), new TaskMapNode(1, 3, "\u0110\u01b0\u1eddng nh\u1ecf Th\u1ee7y M\u1ed9c", 56, 121, "\u0110\u01b0\u1eddng", "M\u1ed9c Th\u1ee7y"), new TaskMapNode(1, 5, "B\u1ebfn t\u00e0u Th\u1ee7y M\u1ed9c", 100, 121, "B\u1ebfn t\u00e0u", "Th\u1ee7y M\u1ed9c"), new TaskMapNode(2, 1, "B\u00edch Th\u1ee7y Th\u00e0nh", 144, 121, "B\u00edch Th\u1ee7y", "Th\u00e0nh"), new TaskMapNode(9, 0, "B\u00edch Th\u1ee7y \u0110\u1ea1o Qu\u00e1n", 188, 121, "\u0110\u1ea1o qu\u00e1n", "B\u00edch Th\u1ee7y"), new TaskMapNode(3, 0, "Nguy\u00ean M\u1ed9c Th\u00e0nh", 144, 145, "Nguy\u00ean M\u1ed9c", "Th\u00e0nh"), new TaskMapNode(9, 1, "Nguy\u00ean M\u1ed9c \u0110\u1ea1o Qu\u00e1n", 100, 145, "\u0110\u1ea1o qu\u00e1n", "Nguy\u00ean M\u1ed9c"), new TaskMapNode(4, 0, "B\u1ebfn t\u00e0u ph\u00eda \u0110\u00f4ng", 144, 169, "B\u1ebfn \u0110\u00f4ng", "Nguy\u00ean M\u1ed9c"), new TaskMapNode(4, 5, "Trung t\u00e2m Ni\u00eam Th\u1ed5", 188, 169, "Trung t\u00e2m", "Ni\u00eam Th\u1ed5"), new TaskMapNode(4, 6, "Khu ch\u1ee3 ph\u00eda Nam", 12, 169, "Ch\u1ee3 Nam", "Ni\u00eam Th\u1ed5"), new TaskMapNode(4, 8, "C\u0103n c\u1ee9 Phi Kh\u00f4ng \u0110\u0129nh", 56, 169, "Phi Kh\u00f4ng", "\u0110\u0129nh"), new TaskMapNode(9, 2, "Ni\u00eam Th\u1ed5 \u0110\u1ea1o Qu\u00e1n", 12, 193, "\u0110\u1ea1o qu\u00e1n", "Ni\u00eam Th\u1ed5"), new TaskMapNode(5, 1, "H\u1eafc Th\u1ea1ch Th\u00e0nh", 56, 193, "H\u1eafc Th\u1ea1ch", "Th\u00e0nh"), new TaskMapNode(9, 4, "H\u1eafc Th\u1ea1ch \u0110\u1ea1o Qu\u00e1n", 100, 193, "\u0110\u1ea1o qu\u00e1n", "H\u1eafc Th\u1ea1ch"), new TaskMapNode(5, 4, "\u0110\u1ecba lao H\u1eafc Th\u1ea1ch", 144, 193, "\u0110\u1ecba lao", "H\u1eafc Th\u1ea1ch"), new TaskMapNode(4, 4, "M\u1ecf qu\u1eb7ng Ni\u00eam Th\u1ed5", 100, 97, "M\u1ecf qu\u1eb7ng", "Ni\u00eam Th\u1ed5"), new TaskMapNode(10, 13, "Ph\u01b0\u1ee3ng Ho\u00e0ng Di T\u00edch", 12, 145, "Ph\u01b0\u1ee3ng", "Di T\u00edch"), new TaskMapNode(6, 1, "H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n", 188, 193, "H\u1eafc Long", "Th\u1ea7n \u0110i\u1ec7n"), new TaskMapNode(-1, -1, "Ch\u01b0a \u0111\u1ecbnh tuy\u1ebfn", 188, 97, "Ch\u01b0a", "\u0111\u1ecbnh tuy\u1ebfn")};
    private static final String[] MENU_LABELS = new String[]{"T\u00f9y th\u00e2n c\u1eeda h\u00e0ng", "S\u1ee7ng v\u1eadt", "L\u01b0ng bao", "\u0110\u1ed3 gi\u00e1m", "Nhi\u1ec7m v\u1ee5", "L\u01b0u d\u1eef li\u1ec7u", "Th\u1eddi trang", "T\u00e1i \u0111\u1ea5u & Giftcode"};
    private static final String[] SYSTEM_LABELS = new String[]{"Ti\u1ebfp t\u1ee5c tr\u00f2 ch\u01a1i", "Tr\u1ee3 gi\u00fap ch\u01a1i", "Thi\u1ebft l\u1eadp tr\u00f2 ch\u01a1i", "Tr\u1edf l\u1ea1i menu ch\u00ednh"};
    private static final String[] PORTABLE_SHOP_LABELS = new String[]{"Th\u01b0\u01a1ng \u0111i\u1ebfm b\u00ecnh d\u00e2n", "Nh\u1eadn 10 huy hi\u1ec7u m\u1ed7i ng\u00e0y", "Th\u01b0\u01a1ng \u0111i\u1ebfm th\u1eddi trang", "C\u1eeda h\u00e0ng t\u00e0i li\u1ec7u"};
    private static final String[] SOURCE_CONVENIENCE_LABELS = new String[]{"D\u1eabn th\u01b0\u1edfng", "Ti\u1ebfn h\u00f3a", "D\u1ecb h\u00f3a", "T\u00e0i li\u1ec7u", "C\u00e1ch m\u1edf"};
    private static final String[] BICH_THUY_ENVOY_CONVENIENCE_LABELS = new String[]{"D\u1eabn th\u01b0\u1edfng", "Ti\u1ebfn h\u00f3a", "D\u1ecb h\u00f3a", "T\u00e0i li\u1ec7u", "B\u00f9a H\u1ed9 Tr\u1eadn", "M\u1edf r\u1ed9ng kho Pet", "C\u00e1ch m\u1edf"};
    private static final String[] SOURCE_WHARF_TITLES = new String[]{"B\u1ebfn t\u00e0u ph\u00eda Nam", "B\u1ebfn t\u00e0u ph\u00eda \u0110\u00f4ng", "B\u1ebfn t\u00e0u ph\u00eda T\u00e2y", "H\u1eafc Th\u1ea1ch M\u00e3 \u0110\u1ea7u", "Th\u1ea7n \u0110i\u1ec7n M\u00e3 \u0110\u1ea7u"};
    private static final String[][] SOURCE_WHARF_LABELS = new String[][]{{"H\u1eafc Th\u1ea1ch Th\u00e0nh", "H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n", "Kh\u00f4ng ra h\u00e0ng"}, {"Ni\u00eam Th\u1ed5 Th\u00e0nh", "H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n", "Kh\u00f4ng ra h\u00e0ng"}, {"Nguy\u00ean M\u1ed9c Th\u00e0nh", "H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n", "Kh\u00f4ng ra h\u00e0ng"}, {"B\u1eafc B\u00edch Th\u1ee7y Th\u00e0nh", "H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n", "Kh\u00f4ng ra h\u00e0ng"}, {"B\u1eafc B\u00edch Th\u1ee7y Th\u00e0nh", "Nguy\u00ean M\u1ed9c Th\u00e0nh", "Ni\u00eam Th\u1ed5 Th\u00e0nh", "H\u1eafc Th\u1ea1ch Th\u00e0nh", "Kh\u00f4ng ra h\u00e0ng"}};
    private static final int[][][] SOURCE_WHARF_ROUTES = new int[][][]{new int[][]{{5, 6, 1, 5, 2, 112, 224, 2, 2}, {1, 0, 10, 6, 0, 112, 224, 2, 0}}, new int[][]{{3, 6, 3, 4, 0, 48, 176, 2, 2}, {1, 0, 10, 6, 0, 112, 224, 2, 2}}, new int[][]{{3, 6, 3, 3, 6, 288, 224, 3, 0}, {1, 0, 10, 6, 0, 112, 224, 2, 2}}, new int[][]{{5, 6, 1, 1, 5, 272, 128, 3, 0}, {1, 0, 10, 6, 0, 112, 224, 2, 0}}, new int[][]{{0, 0, 0, 1, 5, 272, 128, 3, 2}, {0, 0, 0, 3, 6, 288, 224, 3, 0}, {0, 0, 0, 4, 0, 48, 176, 2, 0}, {0, 0, 0, 5, 2, 112, 224, 2, 2}}};
    private static final String[] SOURCE_PET_BANK_LABELS = new String[]{"G\u1edfi l\u1ea1i", "L\u1ea5y ra", "Ph\u00f3ng sinh"};
    private static final String[] SOURCE_WORLD_SHOP_LABELS = new String[]{"Mua s\u1eafm", "B\u00e1n \u0111i", "Kh\u00f4i ph\u1ee5c", "R\u1eddi \u0111i"};
    private static final int MATERIAL_SHOP_BODY_ROW = 3;
    private static final int MATERIAL_SHOP_BODY_ROW_X = 70;
    private static final int MATERIAL_SHOP_BODY_ROW_Y = 158;
    private static final int MATERIAL_SHOP_BODY_ROW_W = 108;
    private static final String[] RIDE_LABELS = new String[]{"L\u1ee5c \u0111i \u0111i\u1ec3u", "H\u01b0 kh\u00f4ng h\u00e0nh gi\u1ea3", "H\u1ea3i \u00e2u", "Nham s\u01a1n long"};
    private static final String[] MENU_TITLE_TOKENS = new String[]{"#P605", "#P606", "#P607", "#P608", "#P609", "#P610", "Th\u1eddi trang", "Qu\u00e0 t\u1eb7ng"};
    private static final int WARDROBE_VISIBLE_ROWS = 5;
    private static final int WARDROBE_LIST_X = 6;
    private static final int WARDROBE_LIST_Y = 38;
    private static final int WARDROBE_LIST_W = 112;
    private static final int WARDROBE_ROW_H = 38;
    private static final int WARDROBE_SCROLL_X = 120;
    private static final int WARDROBE_SCROLL_W = 6;
    private static final int WARDROBE_PREVIEW_X = 130;
    private static final int WARDROBE_PREVIEW_Y = 38;
    private static final int WARDROBE_PREVIEW_W = 104;
    private static final int WARDROBE_PREVIEW_H = 145;
    private static final String[] FASHION_SHOP_LABELS = new String[]{"Mua t\u00fai m\u00f9 - 500 K", "M\u1edf t\u00fai", "\u0110\u1ed5i m\u1ea3nh", "R\u1eddi \u0111i"};
    private static final int[][] FASHION_MENU_CARDS = new int[][]{{106, 66, 126, 48}, {106, 118, 126, 48}, {106, 170, 126, 48}, {8, 250, 224, 28}};
    private static final int[] FASHION_REVEAL_FRAME_TICKS = new int[]{4, 2, 2, 2, 1, 2, 2, 3, 6};
    private static final int FASHION_REVEAL_TOTAL_TICKS = 24;
    private static final int FASHION_CONFIRM_ACTION_X = 42;
    private static final int FASHION_CONFIRM_ACTION_Y = 196;
    private static final int FASHION_CONFIRM_ACTION_W = 156;
    private static final int FASHION_CONFIRM_ACTION_H = 32;
    private static final int FASHION_EXCHANGE_ACTION_X = 128;
    private static final int FASHION_EXCHANGE_ACTION_Y = 226;
    private static final int FASHION_EXCHANGE_ACTION_W = 104;
    private static final int FASHION_EXCHANGE_ACTION_H = 30;
    private static final int FASHION_EXCHANGE_VISIBLE_ROWS = 5;
    private static final int FASHION_EXCHANGE_LIST_X = 8;
    private static final int FASHION_EXCHANGE_LIST_Y = 64;
    private static final int FASHION_EXCHANGE_LIST_W = 112;
    private static final int FASHION_EXCHANGE_ROW_H = 36;
    private static final int FASHION_EXCHANGE_SCROLL_X = 121;
    private static final int FASHION_EXCHANGE_SCROLL_W = 4;
    boolean visible;
    int selected;
    int openedTicks;
    private Mode mode = Mode.GAMEMENU;
    private int taskTab;
    private int taskMapReturnTab;
    private int taskMapReturnSelected;
    private int taskMapReturnScroll;
    private String taskMapTitle = "Nhi\u1ec7m v\u1ee5";
    private String taskMapDetail = "";
    private int taskMapNumber;
    private boolean taskReturnToWorld;
    private int taskSelectedBeforeOption;
    private boolean taskOptionReturnToTask;
    private int taskOptionBranchTaskId = -1;
    private TaskOptionData taskOptionData = TaskOptionData.empty();
    private String taskSelectedLabelCache = "Nhi\u1ec7m v\u1ee5";
    private int recordSelected;
    private int recordMessageMode;
    private int petmapTab;
    private boolean petmapReturnToBag;
    private int petmapReturnBagSelected;
    private int petmapReturnBagScroll;
    private int savePhase;
    private int helpPage;
    private int settingsLevel;
    private int bagTab;
    private boolean badgeReturnToBag;
    private boolean badgeAwardReturnToWorld;
    private int badgeReturnBagSelected;
    private int badgeReturnBagScroll;
    private int transmitReturnBagSelected;
    private int transmitReturnBagScroll;
    private int rideSelected;
    private int listScroll;
    private int sourceWharfIndex;
    private boolean sourceConvenienceBankExpansionEnabled;
    private int rainbowCharmTab;
    private int rainbowCharmPendingId = -1;
    private String rainbowCharmMessage = "";
    private boolean rainbowCharmReturnToBag;
    private int rainbowCharmReturnBagSelected;
    private int rainbowCharmReturnBagScroll;
    private Mode scrollbarDragMode;
    private int scrollbarGrabOffset;
    private int bagMessageMode;
    private boolean eggPickerOpen;
    private int[] eggPickerRewardIds = new int[0];
    private boolean eggPreviewOpen;
    private int eggPreviewItemId;
    private int eggPreviewScroll;
    private int rideMessageMode;
    private int shopConfirmItemId = -1;
    private int shopConfirmQuantity = 1;
    private int shopConfirmTotal;
    private int shopConfirmCurrency;
    private int shopTable = 4;
    private byte shopBucket = 0;
    private boolean portableShopReturnToWorld;
    private boolean portableShopReturnToSourceWorldShop;
    private boolean portableShopReturnToSourceConvenience;
    private int sourceSellItemId = -1;
    private int sourceSellQuantity = 1;
    private int sourceSellTotal;
    private int sourceSellCurrency;
    private String sourceSellSelectedLabel = "B\u00e1n ra";
    private int sourceRecoveryCost = -1;
    private int sourceRecoverySavePhase;
    private String wardrobePreviewKey;
    private SpriteAnimator wardrobePreviewAnimator;
    private final Map<String, SpriteAnimator> wardrobeThumbnailAnimators = new HashMap<String, SpriteAnimator>();
    private int serviceProductId = -1;
    private String serviceConfirmTitle = "";
    private String serviceConfirmPrompt = "";
    private int fashionPurchaseQuantity = 1;
    private FashionAcquisitionService.PurchaseQuote fashionPurchaseQuote;
    private FashionAcquisitionService.OpenPlan fashionOpenPlan;
    private FashionAcquisitionService.ExchangePlan fashionExchangePlan;
    private String fashionRevealKey;
    private String fashionRevealTier;
    private String fashionRevealTitle = "";
    private String fashionRevealDetail = "";
    private boolean fashionRevealReturnExchange;
    private String pendingBagOpenBoxMessage = "";
    private int pendingHatchSpecies = -1;
    private int pendingHatchStorageResult = -1;
    private String saveMessage = "";
    private int challengeRegion = -1;
    private String giftCodeInput = "";
    private String giftCodeMessage = "Nh\u1eadp m\u00e3 do nh\u00e0 ph\u00e1t h\u00e0nh cung c\u1ea5p.";
    private boolean titlePanelMode;
    private static List<String> mainTaskRows;
    private static List<String> branchTaskRows;
    private static List<String> chsRows;

    VqsvPanelRuntime() {
    }

    void open(VqsvGameRuntime.Scene scene) {
        this.visible = true;
        this.mode = Mode.GAMEMENU;
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, MENU_LABELS.length - 1);
        this.resetGameMenuViewport();
        this.openedTicks = 0;
        this.titlePanelMode = false;
        this.badgeAwardReturnToWorld = false;
        this.taskReturnToWorld = false;
        scene.session.story.trace().add("PORTED/PARTIAL panel game.k P=6 game.h.k gamemenu.ui open selected=" + this.selected + " titleToken=" + MENU_TITLE_TOKENS[this.selected] + " money=" + scene.session.inventory.currency.money + " badges=" + scene.session.inventory.currency.badges);
    }

    void openSourceBadgeAward(VqsvGameRuntime.Scene scene, int n, String string) {
        this.visible = true;
        this.mode = Mode.BADGE;
        this.selected = VqsvPanelRuntime.badgeDisplayIndexForRuntimeId(scene, n);
        this.openedTicks = 0;
        this.titlePanelMode = false;
        this.badgeReturnToBag = false;
        this.badgeAwardReturnToWorld = true;
        scene.session.story.trace().add("PORTED source game.e opcode53 badge.ui award badgeId=" + n + " displayIndex=" + this.selected + " description=" + string + " return=blocking-world-event");
    }

    void openMenuAt(VqsvGameRuntime.Scene scene, int n, String string) {
        this.selected = VqsvPanelRuntime.clamp(n, 0, MENU_LABELS.length - 1);
        this.open(scene);
        scene.session.story.trace().add("PORTED/PARTIAL panel gamemenu reopened selected=" + this.selected + " reason=" + string);
    }

    void openBranchTaskAcceptOption(VqsvGameRuntime.Scene scene, int n, boolean bl) {
        this.visible = true;
        this.taskSelectedBeforeOption = this.selected;
        this.taskOptionReturnToTask = bl;
        this.taskOptionBranchTaskId = n;
        this.mode = Mode.TASK_OPTION;
        this.selected = 0;
        this.openedTicks = 0;
        this.taskOptionData = TaskOptionData.branchTask(n);
        scene.session.story.trace().add("PORTED/PARTIAL source game.e opcode49 taskOption.ui open taskId=" + n + " rewards=" + this.taskOptionData.rewards.length + " options=" + this.taskOptionData.options.length + " returnToTask=" + bl);
    }

    void openGameSystemFromWorld(VqsvGameRuntime.Scene scene) {
        this.visible = true;
        this.mode = Mode.GAMESYSTEM;
        this.selected = 0;
        this.openedTicks = 0;
        this.titlePanelMode = false;
        scene.session.story.trace().add("PORTED/PARTIAL world.ui left softkey source game.k P=0 key=131072 -> P=13 game.h.m gamesystem.ui open");
    }

    void openRideFromWorld(VqsvGameRuntime.Scene scene) {
        this.visible = true;
        this.mode = Mode.RIDE;
        this.rideSelected = scene.session.progression.ride.activeIndex >= 0 ? scene.session.progression.ride.activeIndex : 0;
        this.rideMessageMode = 0;
        this.openedTicks = 0;
        this.titlePanelMode = false;
        scene.session.story.trace().add("PORTED source key9=512 opens ride.ui selectedRide=" + this.rideSelected + " scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
    }

    void openTaskFromWorld(VqsvGameRuntime.Scene scene) {
        this.visible = true;
        this.mode = Mode.TASK;
        this.taskTab = 0;
        this.listScroll = 0;
        this.selected = VqsvPanelRuntime.mainTaskCursor(scene);
        this.keepSelectedVisible(VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab).size());
        this.openedTicks = 0;
        this.titlePanelMode = false;
        this.taskReturnToWorld = true;
        this.updateTaskSelectedLabel(scene);
        scene.session.story.trace().add("PORTED source world.ui task shortcut animation=6 widget=2 -> task.ui main tab selected=" + this.selected);
    }

    void openTitleHelp(VqsvGameRuntime.Scene scene) {
        this.visible = true;
        this.mode = Mode.HELP;
        this.selected = 0;
        this.helpPage = 0;
        this.openedTicks = 0;
        this.titlePanelMode = true;
        scene.session.story.trace().add("PC_QOL title menu opens source-style help1.ui");
    }

    void openTitleSettings(VqsvGameRuntime.Scene scene) {
        this.visible = true;
        this.mode = Mode.SETTINGS;
        this.selected = 0;
        this.openedTicks = 0;
        this.titlePanelMode = true;
        scene.session.story.trace().add("PC_QOL title menu opens source-style help.ui settings speedX2=" + scene.session.runtime.speedX2);
    }

    void openSourceMaterialShopFromWorld(VqsvGameRuntime.Scene scene, int n) {
        this.visible = true;
        this.titlePanelMode = false;
        this.openPortableShopBuy(scene, 3, (byte)2, "PORTED/PARTIAL world source actor type20 actor=" + n + " scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] -> game.l case2 -> game.k.a(3,(byte)2) shopbuy.ui", true);
    }

    void openSourceVillageItemShopFromWorld(VqsvGameRuntime.Scene scene, int n) {
        this.visible = true;
        this.titlePanelMode = false;
        this.openPortableShopBuy(scene, 4, (byte)0, "PORTED/PARTIAL world source scene11 room6 actor sprite24 actor=" + n + " scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] -> game.l case2 -> game.k.a(4,(byte)0) shopbuy.ui", true);
    }

    void openSourceSouthWharfShopFromWorld(VqsvGameRuntime.Scene scene, int n) {
        this.openSourceWorldShopFromWorld(scene, n, 4, (byte)0);
    }

    void openSourceWorldShopFromWorld(VqsvGameRuntime.Scene scene, int n, int n2, byte by) {
        if (!(n2 == 3 && by == 2 || n2 == 4 && by == 0)) {
            throw new IllegalArgumentException("Unsupported source world shop route " + n2 + "," + by);
        }
        this.visible = true;
        this.mode = Mode.SOURCE_WORLD_SHOP;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        this.titlePanelMode = false;
        this.shopTable = n2;
        this.shopBucket = by;
        this.portableShopReturnToWorld = false;
        this.portableShopReturnToSourceWorldShop = false;
        this.portableShopReturnToSourceConvenience = false;
        scene.session.world.worldEventActor = n;
        scene.session.story.trace().add("PORTED source world shop actor=" + n + " -> game.l state1 game.k.F shop.ui buyRoute=[" + n2 + "," + by + "] rows=[Mua sam,Ban di,Khoi phuc,Roi di]");
    }

    void openSourceNguyenMocConvenienceFromWorld(VqsvGameRuntime.Scene scene, int n) {
        this.openSourceConvenienceFromWorld(scene, n);
    }

    void openSourceConvenienceFromWorld(VqsvGameRuntime.Scene scene, int n) {
        this.visible = true;
        this.mode = Mode.SOURCE_CONVENIENCE_SHOP;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        this.titlePanelMode = false;
        this.portableShopReturnToWorld = false;
        this.portableShopReturnToSourceWorldShop = false;
        this.portableShopReturnToSourceConvenience = false;
        this.sourceConvenienceBankExpansionEnabled = BichThuyHubRuntime.isPetBankExpansionEnvoy(scene, n);
        scene.session.world.worldEventActor = n;
        scene.session.story.trace().add("PORTED source sprite17 convenience shop -> game.l state27 game.k.aS wharf2.ui title=Tien loi diem rows=" + Arrays.toString(this.sourceConvenienceLabels()) + " actor=" + n);
    }

    void openSourceWharfFromWorld(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n2 < 0 || n2 >= SOURCE_WHARF_LABELS.length) {
            throw new IllegalArgumentException("Source wharf index must be Q0-Q4");
        }
        this.visible = true;
        this.mode = Mode.SOURCE_EAST_WHARF;
        this.sourceWharfIndex = n2;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        this.titlePanelMode = false;
        scene.session.world.worldEventActor = n;
        scene.session.story.trace().add("PORTED source sprite68 wharf captain -> game.l state28 game.k.aP " + (n2 == 4 ? "wharf2.ui" : "wharf1.ui") + " Q=" + n2 + " R=0 titleRow=" + (616 + n2) + " actor=" + n);
    }

    void reopenSourceNguyenMocConvenienceAfterPetstate(VqsvGameRuntime.Scene scene, int n) {
        this.openSourceNguyenMocConvenienceFromWorld(scene, scene.session.world.worldEventActor);
        this.selected = VqsvPanelRuntime.clamp(n, 1, 2);
        scene.session.story.trace().add("PORTED source game.l state7 petstate back -> state27 wharf2.ui selected=" + this.selected + " actor=" + scene.session.world.worldEventActor);
    }

    void openSourceVillagePetBankFromWorld(VqsvGameRuntime.Scene scene, int n) {
        this.visible = true;
        this.mode = Mode.SOURCE_PET_BANK;
        this.selected = 0;
        this.openedTicks = 0;
        this.titlePanelMode = false;
        scene.session.world.worldEventActor = n;
        scene.session.story.trace().add("PORTED/PARTIAL world source actor sprite25 pet bank actor=" + n + " scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] -> game.l case16 -> game.k.D shop.ui title=Ng\u00e2n h\u00e0ng S\u1ee7ng v\u1eadt");
    }

    void openSourceBichThuyHeldItemShopFromWorld(VqsvGameRuntime.Scene scene, int n) {
        this.openSourceWorldShopFromWorld(scene, n, 3, (byte)2);
        scene.session.story.trace().add("REPAIR scene11 room8 tutorial held-item service actor=" + n + " -> full shop.ui menu before material shopbuy.ui");
    }

    void close(VqsvGameRuntime.Scene scene) {
        if (!this.visible) {
            return;
        }
        this.visible = false;
        this.titlePanelMode = false;
        this.badgeAwardReturnToWorld = false;
        scene.session.story.trace().add("PORTED/PARTIAL panel " + this.closeTrace() + " selected=" + this.selected);
    }

    void suspendForSourceSkillLearn(VqsvGameRuntime.Scene scene, boolean bl) {
        if (!this.visible) {
            return;
        }
        this.visible = false;
        if (bl) {
            this.mode = Mode.PORTABLE_SHOP;
            this.selected = VqsvPanelRuntime.portableShopProductRow(3);
        }
        this.openedTicks = 0;
        scene.session.story.trace().add("PORTED/PARTIAL panel suspended for source choiceskill.ui returnPortableShop=" + bl + " selected=" + this.selected);
    }

    void reopenPortableShopAfterSourceSkillLearn(VqsvGameRuntime.Scene scene) {
        this.visible = true;
        this.mode = Mode.PORTABLE_SHOP;
        this.selected = VqsvPanelRuntime.portableShopProductRow(3);
        this.openedTicks = 0;
        this.titlePanelMode = false;
        scene.session.story.trace().add("PORTED/PARTIAL panel reopen bodyShop.ui after source choiceskill.ui selected=" + this.selected);
    }

    void tick(VqsvGameRuntime.Scene scene) {
        if (!this.visible) {
            return;
        }
        ++this.openedTicks;
        if (!(scene.text == null || this.mode == Mode.BAG && this.bagMessageMode != 0 || this.mode == Mode.RECORD && this.recordMessageMode != 0)) {
            if ((scene.key0 || scene.keyBack) && (scene.text.confirm() || scene.text.disposed)) {
                scene.text = null;
                if (this.mode == Mode.RIDE && this.rideMessageMode != 0) {
                    int n = this.rideMessageMode;
                    this.rideMessageMode = 0;
                    scene.session.story.trace().add("PORTED panel game.h.ae ride msgwarm close mode=" + n + " return ride.ui selected=" + this.rideSelected);
                }
            }
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SAVE) {
            this.tickSave(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.BAG) {
            if (this.eggPreviewOpen) {
                if (scene.keyBack || scene.key0) {
                    this.eggPreviewOpen = false;
                    this.eggPreviewScroll = 0;
                    scene.session.story.trace().add("UNIFIED-DESIGN egg preview close itemId=" + this.eggPreviewItemId);
                } else if (scene.keyUp || scene.keyLeft) {
                    this.eggPreviewScroll = Math.max(0, this.eggPreviewScroll - 1);
                } else if (scene.keyDown || scene.keyRight) {
                    this.eggPreviewScroll = Math.min(this.eggPreviewMaxScroll(), this.eggPreviewScroll + 1);
                }
                VqsvPanelRuntime.consumeKeys(scene);
                return;
            }
            this.tickBag(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.TASK) {
            this.tickTask(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.TASK_MAP) {
            this.tickTaskMap(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.TASK_OPTION) {
            this.tickTaskOption(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.RECORD) {
            this.tickRecord(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.PETMAP) {
            this.tickPetmap(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.BADGE) {
            this.tickBadge(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.HELP) {
            this.tickHelp(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SETTINGS) {
            this.tickSettings(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.OPTION_CONFIRM) {
            this.tickOptionConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.RIDE) {
            this.tickRide(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.TRANSMIT) {
            this.tickTransmit(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            this.tickPortableShop(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            this.tickPortableShopBuy(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            this.tickPortableShopConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            this.tickPortableShopServiceConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.FASHION_SHOP) {
            this.tickFashionShop(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM) {
            this.tickFashionBuyConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.FASHION_OPEN_CONFIRM) {
            this.tickFashionOpenConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.FASHION_REVEAL) {
            this.tickFashionReveal(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            this.tickFashionExchange(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            this.tickFashionExchangeConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            this.tickSourceEastWharf(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            this.tickSourceConvenienceShop(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.RAINBOW_CHARM) {
            this.tickRainbowCharm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.RAINBOW_CHARM_CONFIRM) {
            this.tickRainbowCharmConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            this.tickSourceWorldShop(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            this.tickSourceWorldShopSell(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            this.tickSourceWorldShopSellConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            this.tickSourceWorldShopRecoverConfirm(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            this.tickSourcePetBank(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.WARDROBE) {
            this.tickWardrobe(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.CHALLENGE) {
            this.tickChallenge(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        if (this.mode == Mode.GIFT_CODE) {
            this.tickGiftCode(scene);
            VqsvPanelRuntime.consumeKeys(scene);
            return;
        }
        int n = this.labels().length - 1;
        if (scene.keyUp) {
            int n2 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, n);
            if (this.selected != n2) {
                scene.session.story.trace().add("PORTED/PARTIAL panel " + this.sourceTickMethod() + " key=4100 selected=" + this.selected + this.titleTraceSuffix());
            }
        } else if (scene.keyDown) {
            int n3 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, n);
            if (this.selected != n3) {
                scene.session.story.trace().add("PORTED/PARTIAL panel " + this.sourceTickMethod() + " key=8448 selected=" + this.selected + this.titleTraceSuffix());
            }
        } else if (scene.key0) {
            this.confirm(scene);
        } else if (scene.keyBack) {
            this.close(scene);
        }
        if (this.mode == Mode.GAMEMENU) {
            this.keepSelectedVisible(MENU_LABELS.length);
        }
        VqsvPanelRuntime.consumeKeys(scene);
    }

    void mouseWheel(VqsvGameRuntime.Scene scene, int n) {
        if (!this.visible || n == 0 || this.mode == Mode.SAVE || this.mode == Mode.HELP || this.mode == Mode.SETTINGS || this.mode == Mode.OPTION_CONFIRM || this.mode == Mode.TASK_MAP) {
            return;
        }
        int n2 = this.wheelRowCount(scene);
        int n3 = this.visibleRowsForCurrentList();
        int n4 = Math.max(0, n2 - n3);
        if (this.isScrollablePanelList() && n4 > 0) {
            int n5 = this.listScroll;
            int n6 = this.selected;
            this.listScroll = VqsvPanelRuntime.clamp(this.listScroll + n, 0, n4);
            this.selected = VqsvPanelRuntime.clampIndexIntoVisible(this.selected, this.listScroll, n2, n3);
            if (this.mode == Mode.TASK) {
                this.updateTaskSelectedLabel(scene);
            }
            if (this.selected != n6) {
                this.openedTicks = 0;
            }
            if (this.listScroll != n5 || this.selected != n6) {
                scene.session.story.trace().add("PC_QOL mouse wheel panel list scrollbar mode=" + String.valueOf((Object)this.mode) + " scroll=" + this.listScroll + " selected=" + this.selected + " rows=" + n2);
            }
            return;
        }
        this.moveSelectionByMouseWheel(scene, n);
    }

    boolean pointerPressedScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        int[] nArray = this.scrollbarGeometry(scene);
        if (nArray == null || nArray[4] <= nArray[5] || !UiScrollbarMath.trackContains(n, n2, nArray[0], nArray[1], nArray[2], nArray[3])) {
            return false;
        }
        int n3 = UiScrollbarMath.thumbHeight(nArray[3], nArray[4], nArray[5], nArray[6]);
        int n4 = UiScrollbarMath.thumbY(nArray[1], nArray[3], n3, nArray[4], nArray[5], this.listScroll);
        if (UiScrollbarMath.thumbContains(n, n2, nArray[0], nArray[2], n4, n3)) {
            this.scrollbarDragMode = this.mode;
            this.scrollbarGrabOffset = n2 - n4;
            scene.session.story.trace().add("PC_QOL panel scrollbar drag begin mode=" + String.valueOf((Object)this.mode) + " scroll=" + this.listScroll);
        } else {
            int n5 = UiScrollbarMath.pageScroll(n2, this.listScroll, nArray[1], nArray[3], nArray[4], nArray[5], nArray[6]);
            this.applyScrollbarScroll(scene, n5, "track");
        }
        return true;
    }

    boolean scrollbarDragging() {
        return this.visible && this.scrollbarDragMode != null && this.scrollbarDragMode == this.mode;
    }

    boolean dragScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (!this.scrollbarDragging()) {
            this.scrollbarDragMode = null;
            return false;
        }
        int[] nArray = this.scrollbarGeometry(scene);
        if (nArray == null || nArray[4] <= nArray[5]) {
            this.scrollbarDragMode = null;
            return false;
        }
        int n3 = UiScrollbarMath.dragScroll(n2, this.scrollbarGrabOffset, nArray[1], nArray[3], nArray[4], nArray[5], nArray[6]);
        this.applyScrollbarScroll(scene, n3, "drag");
        return true;
    }

    void releaseScrollbar(VqsvGameRuntime.Scene scene) {
        if (this.scrollbarDragMode != null) {
            scene.session.story.trace().add("PC_QOL panel scrollbar drag end mode=" + String.valueOf((Object)this.scrollbarDragMode) + " scroll=" + this.listScroll);
        }
        this.scrollbarDragMode = null;
        this.scrollbarGrabOffset = 0;
    }

    private void applyScrollbarScroll(VqsvGameRuntime.Scene scene, int n, String string) {
        int n2 = this.wheelRowCount(scene);
        int n3 = this.visibleRowsForCurrentList();
        int n4 = Math.max(0, n2 - n3);
        int n5 = this.listScroll;
        int n6 = this.selected;
        this.listScroll = VqsvPanelRuntime.clamp(n, 0, n4);
        this.selected = VqsvPanelRuntime.clampIndexIntoVisible(this.selected, this.listScroll, n2, n3);
        if (this.mode == Mode.TASK) {
            this.updateTaskSelectedLabel(scene);
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            this.updateSourceSellSelectedLabel(scene);
        }
        if (this.selected != n6) {
            this.openedTicks = 0;
        }
        if (this.listScroll != n5 || this.selected != n6) {
            scene.session.story.trace().add("PC_QOL panel scrollbar " + string + " mode=" + String.valueOf((Object)this.mode) + " scroll=" + this.listScroll + " selected=" + this.selected + " rows=" + n2);
        }
    }

    private int[] scrollbarGeometry(VqsvGameRuntime.Scene scene) {
        VqsvUiLayout.UiWidget uiWidget;
        int n;
        int n2;
        int n3;
        String string;
        if (!this.visible || scene.text != null || !this.isScrollablePanelList()) {
            return null;
        }
        int n4 = 8;
        if (this.mode == Mode.GAMEMENU) {
            int n5 = UiScrollbarMath.thumbHeight(100, MENU_LABELS.length, 6, 18);
            return new int[]{157, 105, 4, 100, MENU_LABELS.length, 6, n5};
        }
        if (this.mode == Mode.BAG) {
            int n6 = VqsvPanelRuntime.bagRows(scene, this.bagTab).size();
            int n7 = UiScrollbarMath.thumbHeight(108, n6, 5, 9);
            return new int[]{221, 115, 6, 108, n6, 5, n7};
        }
        if (this.mode == Mode.TASK) {
            string = "task.ui";
            n3 = 39;
            n2 = 40;
            n = 72;
        } else if (this.mode == Mode.PETMAP) {
            string = "petmap.ui";
            n3 = 22;
            n2 = 23;
            n = 72;
        } else if (this.mode == Mode.TRANSMIT) {
            string = "transmit.ui";
            n3 = 12;
            n2 = 13;
            n = 88;
            n4 = 10;
        } else {
            if (this.mode == Mode.PORTABLE_SHOP_BUY) {
                int n8 = this.portableShopItemCount();
                int n9 = UiScrollbarMath.thumbHeight(103, n8, 5, 9);
                return new int[]{217, 99, 6, 103, n8, 5, n9};
            }
            if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
                string = "shopbuy.ui";
                n3 = 38;
                n2 = -1;
                n = 84;
            } else {
                if (this.mode == Mode.WARDROBE) {
                    int n10 = SourceFashionCatalog.instance().records().size();
                    int n11 = 190;
                    int n12 = UiScrollbarMath.thumbHeight(n11, n10, 5, 8);
                    return new int[]{120, 38, 6, n11, n10, 5, n12};
                }
                if (this.mode == Mode.FASHION_EXCHANGE) {
                    int n13 = FashionEconomyCatalog.instance().entries().size();
                    int n14 = 180;
                    int n15 = UiScrollbarMath.thumbHeight(n14, n13, 5, 8);
                    return new int[]{121, 64, 4, n14, n13, 5, n15};
                }
                return null;
            }
        }
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load(string);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(n3);
        VqsvUiLayout.UiWidget uiWidget3 = uiWidget = n2 < 0 ? null : vqsvUiLayout.widget(n2);
        if (uiWidget2 == null) {
            return null;
        }
        int n16 = uiWidget == null ? uiWidget2.x : Math.min(uiWidget2.x, uiWidget.x);
        int n17 = Math.max(uiWidget2.x + Math.max(1, uiWidget2.w), uiWidget == null ? uiWidget2.x + 4 : uiWidget.x + Math.max(1, uiWidget.w));
        return new int[]{n16, uiWidget2.y, Math.max(1, n17 - n16), n, this.wheelRowCount(scene), 5, n4};
    }

    private boolean isScrollablePanelList() {
        return this.mode == Mode.GAMEMENU || this.mode == Mode.BAG || this.mode == Mode.TASK || this.mode == Mode.PETMAP || this.mode == Mode.TRANSMIT || this.mode == Mode.SOURCE_CONVENIENCE_SHOP || this.mode == Mode.PORTABLE_SHOP_BUY || this.mode == Mode.SOURCE_WORLD_SHOP_SELL || this.mode == Mode.WARDROBE || this.mode == Mode.FASHION_EXCHANGE;
    }

    private void moveSelectionByMouseWheel(VqsvGameRuntime.Scene scene, int n) {
        if (this.mode == Mode.RIDE) {
            int n2 = this.rideSelected;
            this.rideSelected = VqsvPanelRuntime.clamp(this.rideSelected + n, 0, RIDE_LABELS.length - 1);
            if (this.rideSelected != n2) {
                scene.session.story.trace().add("PC_QOL mouse wheel panel selection mode=" + String.valueOf((Object)this.mode) + " selected=" + this.rideSelected);
            }
            return;
        }
        if (!this.isMouseWheelSelectableMode()) {
            return;
        }
        int n3 = this.wheelRowCount(scene);
        if (n3 <= 0) {
            return;
        }
        int n4 = this.selected;
        this.selected = VqsvPanelRuntime.clamp(this.selected + n, 0, n3 - 1);
        if (this.isScrollablePanelList()) {
            this.keepSelectedVisible(n3);
        }
        if (this.mode == Mode.TASK) {
            this.updateTaskSelectedLabel(scene);
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            this.updateSourceSellSelectedLabel(scene);
        }
        if (this.selected != n4) {
            this.openedTicks = 0;
            scene.session.story.trace().add("PC_QOL mouse wheel panel selection mode=" + String.valueOf((Object)this.mode) + " selected=" + this.selected + " rows=" + n3);
        }
    }

    private boolean isMouseWheelSelectableMode() {
        return this.mode == Mode.GAMEMENU || this.mode == Mode.GAMESYSTEM || this.mode == Mode.BAG || this.mode == Mode.TASK || this.mode == Mode.TASK_OPTION || this.mode == Mode.PETMAP || this.mode == Mode.TRANSMIT || this.mode == Mode.PORTABLE_SHOP || this.mode == Mode.SOURCE_EAST_WHARF || this.mode == Mode.SOURCE_CONVENIENCE_SHOP || this.mode == Mode.PORTABLE_SHOP_BUY || this.mode == Mode.SOURCE_WORLD_SHOP || this.mode == Mode.SOURCE_WORLD_SHOP_SELL || this.mode == Mode.SOURCE_PET_BANK || this.mode == Mode.WARDROBE || this.mode == Mode.FASHION_SHOP || this.mode == Mode.FASHION_EXCHANGE;
    }

    private int visibleListStart(int n) {
        return VqsvPanelRuntime.clamp(this.listScroll, 0, Math.max(0, n - 5));
    }

    private void keepSelectedVisible(int n) {
        int n2 = this.visibleRowsForCurrentList();
        int n3 = Math.max(0, n - n2);
        if (this.selected < this.listScroll) {
            this.listScroll = this.selected;
        } else if (this.selected >= this.listScroll + n2) {
            this.listScroll = this.selected - n2 + 1;
        }
        this.listScroll = VqsvPanelRuntime.clamp(this.listScroll, 0, n3);
    }

    private int visibleRowsForCurrentList() {
        return this.mode == Mode.GAMEMENU ? 6 : 5;
    }

    private void resetGameMenuViewport() {
        this.listScroll = 0;
        this.keepSelectedVisible(MENU_LABELS.length);
    }

    private static int clampIndexIntoVisible(int n, int n2, int n3, int n4) {
        if (n3 <= 0) {
            return 0;
        }
        int n5 = VqsvPanelRuntime.clamp(n, 0, n3 - 1);
        if (n5 < n2) {
            n5 = n2;
        } else if (n5 >= n2 + n4) {
            n5 = n2 + n4 - 1;
        }
        return VqsvPanelRuntime.clamp(n5, 0, n3 - 1);
    }

    void render(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        if (!this.visible) {
            return;
        }
        if (this.mode == Mode.GAMESYSTEM) {
            this.renderGameSystem(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.SAVE) {
            this.renderSave(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.BAG) {
            this.renderBag(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.TASK) {
            this.renderTask(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.TASK_MAP) {
            this.renderTaskMap(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.TASK_OPTION) {
            this.renderTaskOption(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.RECORD) {
            this.renderRecord(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.PETMAP) {
            this.renderPetmap(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.BADGE) {
            this.renderBadge(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.HELP) {
            this.renderHelp(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.SETTINGS) {
            this.renderSettings(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.OPTION_CONFIRM) {
            this.renderOptionConfirm(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.RIDE) {
            this.renderRide(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.TRANSMIT) {
            this.renderTransmit(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            this.renderPortableShop(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            this.renderPortableShopBuy(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            this.renderPortableShopBuy(graphics2D, uiFont, scene);
            this.renderPortableShopConfirm(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            this.renderPortableShop(graphics2D, uiFont, scene);
            VqsvBattleRenderer.drawSmsInfoOverlay(graphics2D, uiFont, this.serviceConfirmTitle, this.serviceConfirmPrompt);
            return;
        }
        if (this.mode == Mode.FASHION_SHOP) {
            this.renderFashionShop(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM) {
            this.renderFashionBuyConfirm(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.FASHION_OPEN_CONFIRM) {
            this.renderFashionOpenConfirm(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.FASHION_REVEAL) {
            this.renderFashionReveal(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            this.renderFashionExchange(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            this.renderFashionExchangeConfirm(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            this.renderSourceEastWharf(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            this.renderSourceConvenienceShop(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.RAINBOW_CHARM || this.mode == Mode.RAINBOW_CHARM_CONFIRM) {
            this.renderRainbowCharm(graphics2D, uiFont, scene);
            if (this.mode == Mode.RAINBOW_CHARM_CONFIRM) {
                UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.EQUIPMENT, this.rainbowCharmPendingId);
                VqsvBattleRenderer.drawSmsInfoOverlay(graphics2D, uiFont, this.rainbowCharmTab == 1 ? "X\u00e1c nh\u1eadn ch\u1ebf t\u00e1c" : "X\u00e1c nh\u1eadn c\u01b0\u1eddng h\u00f3a", (String)(unifiedItemRecord == null ? "B\u00f9a H\u1ed9 Tr\u1eadn" : unifiedItemRecord.name + " - Enter \u0111\u1ec3 x\u00e1c nh\u1eadn"));
            }
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            this.renderSourceWorldShop(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            this.renderSourceWorldShopSell(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            this.renderSourceWorldShopSell(graphics2D, uiFont, scene);
            VqsvBattleRenderer.drawShopConfirmOverlay(graphics2D, uiFont, this.sourceSellQuantity, this.sourceSellTotal, this.sourceSellCurrency, this.openedTicks);
            return;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            this.renderSourceWorldShopRecoverConfirm(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            this.renderSourcePetBank(graphics2D, uiFont);
            return;
        }
        if (this.mode == Mode.WARDROBE) {
            this.renderWardrobe(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.CHALLENGE) {
            this.renderChallenge(graphics2D, uiFont, scene);
            return;
        }
        if (this.mode == Mode.GIFT_CODE) {
            this.renderGiftCode(graphics2D, uiFont);
            return;
        }
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("gamemenu.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawMenuFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        this.drawGameMenuRows(graphics2D, uiFont, vqsvUiLayout, spriteAnimator);
        this.drawGameMenuScrollbar(graphics2D);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 10, vqsvUiLayout.text(10, "Menu tro choi"), VqsvPanelRuntime.color(vqsvUiLayout.widget(10), 13631758));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 14, MENU_TITLE_TOKENS[this.selected], VqsvPanelRuntime.color(vqsvUiLayout.widget(14), 13631758));
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 12, vqsvUiLayout.text(12, "Xac dinh"), 13631758);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 11, vqsvUiLayout.text(11, "Quay lai"), 13631758);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 16);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 17);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 18, String.valueOf(scene.session.inventory.currency.badges), VqsvPanelRuntime.color(vqsvUiLayout.widget(18), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 19, String.valueOf(scene.session.inventory.currency.money), VqsvPanelRuntime.color(vqsvUiLayout.widget(19), 1862801));
    }

    boolean click(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (!this.visible) {
            return false;
        }
        if (scene.text != null) {
            if (scene.text.confirmClickHit(n, n2)) {
                scene.key0 = true;
            } else if (this.mode == Mode.RIDE && this.rideMessageMode != 0 && VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.FASHION_SHOP) {
            int n3 = VqsvPanelRuntime.fashionMenuRowAt(n, n2);
            if (n3 >= 0) {
                this.selectFromHover(scene, n3);
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
            } else if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM) {
            if (VqsvPanelRuntime.fashionQuantityLeftHit(n, n2)) {
                scene.keyLeft = true;
            } else if (VqsvPanelRuntime.fashionQuantityRightHit(n, n2)) {
                scene.keyRight = true;
            } else if (VqsvPanelRuntime.fashionConfirmActionHit(n, n2)) {
                scene.key0 = true;
            } else if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
            } else if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.FASHION_OPEN_CONFIRM || this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            if (VqsvPanelRuntime.fashionConfirmActionHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
            } else if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.FASHION_REVEAL) {
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2) || VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.key0 = true;
            }
            return true;
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            int n4 = VqsvPanelRuntime.fashionExchangeRowAt(n, n2);
            if (n4 >= 0) {
                int n5 = FashionEconomyCatalog.instance().entries().size();
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(this.listScroll + n4, 0, n5 - 1));
                this.ensureFashionExchangePreview();
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.fashionExchangeActionHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
            } else if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.SAVE) {
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.WARDROBE) {
            int n6 = VqsvPanelRuntime.wardrobeRowAt(n, n2);
            if (n6 >= 0) {
                int n7 = SourceFashionCatalog.instance().records().size();
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(this.listScroll + n6, 0, n7 - 1));
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.CHALLENGE) {
            if (n2 >= 77 && n2 <= 115 && n >= 18 && n <= 222) {
                this.selected = 0;
                scene.key0 = true;
                return true;
            }
            if (n2 >= 124 && n2 <= 162 && n >= 18 && n <= 222) {
                this.selected = 1;
                scene.key0 = true;
                return true;
            }
            if (n2 >= 43 && n2 <= 65 && n >= 48 && n <= 192) {
                if (n < 120) {
                    scene.keyLeft = true;
                } else {
                    scene.keyRight = true;
                }
                return true;
            }
            if (VqsvShopUiLayout.actionHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvShopUiLayout.backHit(n, n2) || VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.GIFT_CODE) {
            if (VqsvShopUiLayout.actionHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
            } else if (VqsvShopUiLayout.backHit(n, n2) || VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.BAG) {
            int n8;
            if (this.eggPreviewOpen) {
                if (n >= 10 && n < 230 && n2 >= 40 && n2 < 290) {
                    scene.keyBack = true;
                }
                return true;
            }
            int n9 = VqsvBagUiLayout.tabAt(n, n2);
            if (n9 >= 0) {
                int n10 = this.bagTab;
                this.bagTab = n9;
                this.selected = 0;
                this.listScroll = 0;
                scene.session.story.trace().add("PC_QOL panel bag.ui tab click b=" + n10 + "->" + this.bagTab + " title=" + VqsvPanelRuntime.bagTabTitle(this.bagTab));
                return true;
            }
            int n11 = VqsvPanelRuntime.bagRows(scene, this.bagTab).size();
            int n12 = VqsvBagUiLayout.rowIndexAt(n, n2, n11, n8 = this.visibleListStart(n11));
            if (n12 >= 0) {
                this.selected = n12;
                BagRow bagRow = VqsvPanelRuntime.bagRows(scene, this.bagTab).get(n12);
                if (bagRow.specialEgg && bagRow.count > 0 && VqsvPanelRuntime.eggPreviewHit(n, n2)) {
                    this.eggPreviewOpen = true;
                    this.eggPreviewItemId = bagRow.specialId;
                    this.eggPreviewScroll = 0;
                    scene.session.story.trace().add("UNIFIED-DESIGN egg preview open itemId=" + this.eggPreviewItemId + " count=" + EggPreviewCatalog.entries(this.eggPreviewItemId).size());
                    return true;
                }
                scene.key0 = true;
                return true;
            }
            if (VqsvBagUiLayout.actionHit(n, n2) || VqsvPanelRuntime.bagLeftSoftkeyHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvBagUiLayout.backHit(n, n2) || VqsvPanelRuntime.bagRightSoftkeyHit(n, n2) || VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.TASK) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("task.ui");
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(6);
            if (uiWidget != null && n >= uiWidget.x - 4 && n <= uiWidget.x + 68 && n2 >= uiWidget.y - 4 && n2 <= uiWidget.y + 22) {
                scene.keyLeft = true;
                return true;
            }
            VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(7);
            if (uiWidget2 != null && n >= uiWidget2.x - 4 && n <= uiWidget2.x + 68 && n2 >= uiWidget2.y - 4 && n2 <= uiWidget2.y + 22) {
                scene.keyRight = true;
                return true;
            }
            int n13 = VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab).size();
            int n14 = this.visibleListStart(n13);
            for (int i = 0; i < TASK_ROW_BACKGROUNDS.length; ++i) {
                VqsvUiLayout.UiWidget uiWidget3 = vqsvUiLayout.widget(TASK_ROW_BACKGROUNDS[i]);
                if (uiWidget3 == null || n < uiWidget3.x - 4 || n > uiWidget3.x + 136 || n2 < uiWidget3.y - 2 || n2 > uiWidget3.y + 14) continue;
                this.selected = VqsvPanelRuntime.clamp(n14 + i, 0, Math.max(0, n13 - 1));
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.TASK_MAP) {
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2) || VqsvPanelRuntime.taskMapBackButtonHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.TASK_OPTION) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("taskOption.ui");
            int[] nArray = new int[]{10, 11};
            for (int i = 0; i < nArray.length && i < this.taskOptionData.options.length; ++i) {
                VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(nArray[i]);
                if (uiWidget == null || n < uiWidget.x - 4 || n > uiWidget.x + 84 || n2 < uiWidget.y - 2 || n2 >= uiWidget.y + Math.max(15, uiWidget.h) + 2) continue;
                this.selected = i;
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.RECORD) {
            if (n < 120 && n2 >= 210 && n2 <= 260) {
                this.recordSelected = 0;
                scene.key0 = true;
                return true;
            }
            if (n >= 120 && n2 >= 210 && n2 <= 260) {
                this.recordSelected = 1;
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.PETMAP) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("petmap.ui");
            int n15 = VqsvPanelRuntime.petmapTabAt(vqsvUiLayout, n, n2);
            if (n15 >= 0) {
                int n16 = this.petmapTab;
                this.petmapTab = n15;
                this.selected = 0;
                this.listScroll = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PC_QOL panel petmap.ui tab click tab=" + n16 + "->" + this.petmapTab + " name=" + PETMAP_TAB_NAMES[this.petmapTab]);
                return true;
            }
            int n17 = VqsvPanelRuntime.petmapRowsForRender(scene, this.petmapTab).size();
            int n18 = this.visibleListStart(n17);
            for (int i = 0; i < PETMAP_ROW_BACKGROUNDS.length; ++i) {
                VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(PETMAP_ROW_BACKGROUNDS[i]);
                if (uiWidget == null || n < uiWidget.x - 4 || n > uiWidget.x + 136 || n2 < uiWidget.y - 2 || n2 > uiWidget.y + 14) continue;
                int n19 = this.selected;
                this.selected = VqsvPanelRuntime.clamp(n18 + i, 0, Math.max(0, n17 - 1));
                this.openedTicks = 0;
                scene.session.story.trace().add("PC_QOL panel petmap.ui row click selected=" + n19 + "->" + this.selected + " tab=" + this.petmapTab);
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.BADGE) {
            if (this.badgeAwardReturnToWorld) {
                if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                    scene.key0 = true;
                } else if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                    scene.keyBack = true;
                }
                return true;
            }
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("badge.ui");
            int n20 = this.badgeSlotAt(scene, vqsvUiLayout, n, n2);
            if (n20 >= 0) {
                int n21 = this.selected;
                this.selected = n20;
                this.openedTicks = 0;
                int n22 = VqsvPanelRuntime.badgeRuntimeIdAtDisplayIndex(scene, this.selected);
                scene.session.story.trace().add("PC_QOL panel badge.ui slot click displayIndex=" + n21 + "->" + this.selected + " badgeId=" + n22 + " status=" + VqsvPanelRuntime.badgeStatusText(scene, n22));
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.RIDE) {
            if (VqsvPanelRuntime.rideCloseHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("ride.ui");
            int n23 = VqsvPanelRuntime.rideSlotAt(vqsvUiLayout, n, n2);
            if (n23 >= 0) {
                this.rideSelected = n23;
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.HELP) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("help1.ui");
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(6);
            if (uiWidget != null && n >= uiWidget.x - 10 && n <= uiWidget.x + Math.max(48, uiWidget.w) + 12 && n2 >= uiWidget.y - 8 && n2 <= uiWidget.y + 22) {
                scene.keyBack = true;
                return true;
            }
            VqsvUiLayout.UiWidget uiWidget4 = vqsvUiLayout.widget(37);
            if (uiWidget4 != null && n >= uiWidget4.x - 12 && n <= uiWidget4.x + 24 && n2 >= uiWidget4.y - 12 && n2 <= uiWidget4.y + 24) {
                scene.keyLeft = true;
                return true;
            }
            VqsvUiLayout.UiWidget uiWidget5 = vqsvUiLayout.widget(38);
            if (uiWidget5 != null && n >= uiWidget5.x - 12 && n <= uiWidget5.x + 24 && n2 >= uiWidget5.y - 12 && n2 <= uiWidget5.y + 24) {
                scene.keyRight = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.SETTINGS) {
            if (VqsvPanelRuntime.settingsSpeedHit(n, n2)) {
                scene.toggleSpeedX2("settings.ui speed checkbox");
                return true;
            }
            if (n >= 112 && n <= 166 && n2 >= 136 && n2 <= 174) {
                int n24 = this.settingsLevel;
                this.settingsLevel = n < 133 ? 1 : (n < 147 ? 2 : 3);
                if (this.settingsLevel != n24) {
                    scene.session.story.trace().add("PC_QOL settings.ui volume click g=" + n24 + "->" + this.settingsLevel);
                }
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.toggleSpeedX2("settings.ui left softkey speed checkbox");
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY || this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            int n25;
            int n26;
            int n27 = n26 = this.mode == Mode.PORTABLE_SHOP_BUY ? this.portableShopItemCount() : VqsvPanelRuntime.sourceWorldShopSellRows(scene).size();
            int n28 = this.mode == Mode.PORTABLE_SHOP_BUY ? VqsvShopUiLayout.itemIndexAt(n, n2, n26, this.visibleListStart(n26)) : (n25 = VqsvPanelRuntime.shopbuyRowAt(n, n2) < 0 ? -1 : this.visibleListStart(n26) + VqsvPanelRuntime.shopbuyRowAt(n, n2));
            if (n25 >= 0) {
                this.selected = VqsvPanelRuntime.clamp(n25, 0, Math.max(0, n26 - 1));
                scene.key0 = true;
                return true;
            }
            if (this.mode == Mode.PORTABLE_SHOP_BUY && VqsvShopUiLayout.actionHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (this.mode == Mode.PORTABLE_SHOP_BUY && VqsvShopUiLayout.backHit(n, n2) || VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            int n29 = VqsvShopUiLayout.serviceIndexAt(n, n2);
            if (n29 >= 0) {
                this.selected = n29;
                scene.key0 = true;
                return true;
            }
            if (VqsvShopUiLayout.actionHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvShopUiLayout.backHit(n, n2) || VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.TRANSMIT) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("transmit.ui");
            int n30 = this.visibleListStart(TRANSMIT_DESTINATIONS.length);
            for (int i = 0; i < TRANSMIT_ROW_WIDGETS.length; ++i) {
                VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(TRANSMIT_ROW_WIDGETS[i]);
                if (uiWidget == null || n < uiWidget.x - 4 || n > uiWidget.x + Math.max(59, uiWidget.w) + 12 || n2 < uiWidget.y - 2 || n2 > uiWidget.y + 18) continue;
                this.selected = VqsvPanelRuntime.clamp(n30 + i, 0, TRANSMIT_DESTINATIONS.length - 1);
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM || this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            if (this.mode == Mode.PORTABLE_SHOP_CONFIRM && VqsvShopUiLayout.quantityLeftHit(n, n2) || VqsvPanelRuntime.msgynQuantityLeftHit(n, n2)) {
                scene.keyLeft = true;
                return true;
            }
            if (this.mode == Mode.PORTABLE_SHOP_CONFIRM && VqsvShopUiLayout.quantityRightHit(n, n2) || VqsvPanelRuntime.msgynQuantityRightHit(n, n2)) {
                scene.keyRight = true;
                return true;
            }
            if (this.mode == Mode.PORTABLE_SHOP_CONFIRM && VqsvShopUiLayout.confirmYesHit(n, n2) || VqsvPanelRuntime.msgynConfirmHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (this.mode == Mode.PORTABLE_SHOP_CONFIRM && VqsvShopUiLayout.confirmNoHit(n, n2) || VqsvPanelRuntime.msgynCancelHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            if (VqsvPanelRuntime.smsInfoConfirmHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.smsInfoCancelHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
            } else if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            int n31 = VqsvPanelRuntime.widgetRowAt("shop.ui", SOURCE_WORLD_SHOP_ROW_WIDGETS, n, n2, 92);
            if (n31 >= 0) {
                this.selected = VqsvPanelRuntime.clamp(n31, 0, SOURCE_WORLD_SHOP_LABELS.length - 1);
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        if (this.mode == Mode.RAINBOW_CHARM || this.mode == Mode.RAINBOW_CHARM_CONFIRM) {
            if (this.mode == Mode.RAINBOW_CHARM_CONFIRM) {
                if (VqsvPanelRuntime.smsInfoConfirmHit(n, n2)) {
                    scene.key0 = true;
                }
                if (VqsvPanelRuntime.smsInfoCancelHit(n, n2)) {
                    scene.keyBack = true;
                }
                return true;
            }
            if (n2 >= 65 && n2 <= 87 && n >= 20 && n <= 224) {
                this.rainbowCharmTab = VqsvPanelRuntime.clamp((n - 20) / 67, 0, 2);
                this.selected = 0;
                this.listScroll = 0;
                return true;
            }
            List<RainbowCharmCatalog.Definition> list = this.rainbowCharmRows(scene);
            int n32 = VqsvShopUiLayout.itemIndexAt(n, n2, list.size(), this.visibleListStart(list.size()));
            if (n32 >= 0) {
                this.selected = n32;
                return true;
            }
            if (VqsvShopUiLayout.actionHit(n, n2) || VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
            }
            if (VqsvShopUiLayout.backHit(n, n2) || VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
            }
            return true;
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            int n33 = VqsvPanelRuntime.widgetRowAt("shop.ui", SOURCE_PET_BANK_ROW_WIDGETS, n, n2, 92);
            if (n33 >= 0) {
                this.selected = VqsvPanelRuntime.clamp(n33, 0, SOURCE_PET_BANK_LABELS.length - 1);
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
                scene.key0 = true;
                return true;
            }
            if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
                scene.keyBack = true;
                return true;
            }
            return true;
        }
        int[] nArray = this.rowWidgets();
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load(this.uiName());
        for (int i = 0; i < nArray.length; ++i) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(nArray[i]);
            if (uiWidget == null || n < uiWidget.x - 4 || n > uiWidget.x + Math.max(59, uiWidget.w) + 12 || n2 < uiWidget.y - 2 || n2 > uiWidget.y + 14) continue;
            this.selected = this.mode == Mode.GAMEMENU ? this.gameMenuIndexAtSlot(i) : (this.mode == Mode.SOURCE_CONVENIENCE_SHOP ? this.listScroll + i : i);
            scene.key0 = true;
            return true;
        }
        if (VqsvPanelRuntime.leftSoftkeyHit(n, n2)) {
            scene.key0 = true;
            return true;
        }
        if (VqsvPanelRuntime.rightSoftkeyHit(n, n2)) {
            scene.keyBack = true;
            return true;
        }
        return true;
    }

    private static boolean leftSoftkeyHit(int n, int n2) {
        return n <= 90 && n2 >= 280;
    }

    private static boolean rightSoftkeyHit(int n, int n2) {
        return n >= 145 && n2 >= 280;
    }

    private static boolean taskMapBackButtonHit(int n, int n2) {
        return n >= 74 && n <= 166 && n2 >= 276 && n2 <= 302;
    }

    private static boolean bagLeftSoftkeyHit(int n, int n2) {
        return n >= 0 && n <= 78 && n2 >= 286;
    }

    private static boolean bagRightSoftkeyHit(int n, int n2) {
        return n >= 162 && n <= 240 && n2 >= 286;
    }

    private static boolean msgynConfirmHit(int n, int n2) {
        return n >= 74 && n <= 160 && n2 >= 158 && n2 <= 184;
    }

    private static boolean msgynCancelHit(int n, int n2) {
        return n >= 74 && n <= 160 && n2 >= 184 && n2 <= 210;
    }

    private static boolean msgynQuantityLeftHit(int n, int n2) {
        return n >= 74 && n <= 115 && n2 >= 116 && n2 <= 154;
    }

    private static boolean msgynQuantityRightHit(int n, int n2) {
        return n >= 116 && n <= 160 && n2 >= 116 && n2 <= 154;
    }

    private static boolean smsInfoConfirmHit(int n, int n2) {
        return n >= 44 && n <= 116 && n2 >= 228 && n2 <= 262 || VqsvPanelRuntime.leftSoftkeyHit(n, n2);
    }

    private static boolean smsInfoCancelHit(int n, int n2) {
        return n >= 124 && n <= 224 && n2 >= 228 && n2 <= 262 || VqsvPanelRuntime.rightSoftkeyHit(n, n2);
    }

    private static boolean settingsSpeedHit(int n, int n2) {
        return n >= 80 && n <= 166 && n2 >= 174 && n2 <= 207;
    }

    private static int bagTabAt(VqsvUiLayout vqsvUiLayout, int n, int n2) {
        for (int i = 0; i < BAG_TAB_WIDGETS.length; ++i) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(BAG_TAB_WIDGETS[i]);
            if (uiWidget == null || n < uiWidget.x - 6 || n > uiWidget.x + Math.max(32, uiWidget.w) + 8 || n2 < uiWidget.y - 6 || n2 > uiWidget.y + 30) continue;
            return i;
        }
        return -1;
    }

    private static int petmapTabAt(VqsvUiLayout vqsvUiLayout, int n, int n2) {
        for (int i = 0; i < PETMAP_TAB_CELLS.length; ++i) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(PETMAP_TAB_CELLS[i]);
            if (uiWidget == null || n < uiWidget.x || n >= uiWidget.x + Math.max(16, uiWidget.w) || n2 < uiWidget.y - 2 || n2 >= uiWidget.y + 20) continue;
            return i;
        }
        return -1;
    }

    private int badgeSlotAt(VqsvGameRuntime.Scene scene, VqsvUiLayout vqsvUiLayout, int n, int n2) {
        int n3 = VqsvPanelRuntime.badgeDisplayCount(scene);
        if (n3 > BADGE_SLOT_WIDGETS.length) {
            int n4 = VqsvPanelRuntime.badgeGridFirst(this.selected, n3);
            int n5 = Math.min(10, n3 - n4);
            for (int i = 0; i < n5; ++i) {
                int n6 = VqsvPanelRuntime.badgeGridX(i, n5);
                int n7 = VqsvPanelRuntime.badgeGridY(i);
                if (n < n6 || n >= n6 + 30 || n2 < n7 || n2 >= n7 + 30) continue;
                return n4 + i;
            }
            return -1;
        }
        for (int i = 0; i < BADGE_SLOT_WIDGETS.length; ++i) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(BADGE_SLOT_WIDGETS[i]);
            if (uiWidget == null || n < uiWidget.x || n >= uiWidget.x + Math.max(30, uiWidget.w) || n2 < uiWidget.y || n2 >= uiWidget.y + 31) continue;
            return i;
        }
        return -1;
    }

    boolean hover(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (!this.visible) {
            return false;
        }
        if (this.mode == Mode.FASHION_SHOP) {
            int n3 = VqsvPanelRuntime.fashionMenuRowAt(n, n2);
            if (n3 >= 0) {
                this.selectFromHover(scene, n3);
            }
            return true;
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            int n4 = VqsvPanelRuntime.fashionExchangeRowAt(n, n2);
            if (n4 >= 0) {
                int n5 = FashionEconomyCatalog.instance().entries().size();
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(this.listScroll + n4, 0, n5 - 1));
                this.ensureFashionExchangePreview();
            }
            return true;
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM || this.mode == Mode.FASHION_OPEN_CONFIRM || this.mode == Mode.FASHION_REVEAL || this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            return true;
        }
        if (this.mode == Mode.WARDROBE) {
            int n6 = VqsvPanelRuntime.wardrobeRowAt(n, n2);
            if (n6 >= 0) {
                int n7 = SourceFashionCatalog.instance().records().size();
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(this.listScroll + n6, 0, n7 - 1));
            }
            return true;
        }
        if (this.mode == Mode.CHALLENGE) {
            if (n2 >= 77 && n2 <= 115 && n >= 18 && n <= 222) {
                this.selectFromHover(scene, 0);
            } else if (n2 >= 124 && n2 <= 162 && n >= 18 && n <= 222) {
                this.selectFromHover(scene, 1);
            }
            return true;
        }
        if (this.mode == Mode.GIFT_CODE) {
            return true;
        }
        if (this.mode == Mode.BAG) {
            int n8 = VqsvPanelRuntime.bagRows(scene, this.bagTab).size();
            int n9 = VqsvBagUiLayout.rowIndexAt(n, n2, n8, this.visibleListStart(n8));
            if (n9 >= 0) {
                this.selectFromHover(scene, n9);
            }
            return true;
        }
        if (this.mode == Mode.TASK) {
            int n10 = VqsvPanelRuntime.widgetRowAt("task.ui", TASK_ROW_BACKGROUNDS, n, n2, 136);
            if (n10 >= 0) {
                int n11 = VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab).size();
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(this.visibleListStart(n11) + n10, 0, Math.max(0, n11 - 1)));
            }
            return true;
        }
        if (this.mode == Mode.TASK_OPTION) {
            int n12 = VqsvPanelRuntime.widgetRowAt("taskOption.ui", new int[]{10, 11}, n, n2, 84);
            if (n12 >= 0) {
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(n12, 0, Math.max(0, this.taskOptionData.options.length - 1)));
            }
            return true;
        }
        if (this.mode == Mode.PETMAP) {
            int n13 = VqsvPanelRuntime.widgetRowAt("petmap.ui", PETMAP_ROW_BACKGROUNDS, n, n2, 136);
            if (n13 >= 0) {
                int n14 = VqsvPanelRuntime.petmapRowsForRender(scene, this.petmapTab).size();
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(this.visibleListStart(n14) + n13, 0, Math.max(0, n14 - 1)));
            }
            return true;
        }
        if (this.mode == Mode.BADGE) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("badge.ui");
            int n15 = this.badgeSlotAt(scene, vqsvUiLayout, n, n2);
            if (n15 >= 0) {
                this.selectFromHover(scene, n15);
            }
            return true;
        }
        if (this.mode == Mode.RIDE) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("ride.ui");
            int n16 = VqsvPanelRuntime.rideSlotAt(vqsvUiLayout, n, n2);
            if (n16 >= 0) {
                this.rideSelected = n16;
            }
            return true;
        }
        if (this.mode == Mode.TRANSMIT) {
            int n17 = VqsvPanelRuntime.widgetRowAt("transmit.ui", TRANSMIT_ROW_WIDGETS, n, n2, 59);
            if (n17 >= 0) {
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(this.visibleListStart(TRANSMIT_DESTINATIONS.length) + n17, 0, TRANSMIT_DESTINATIONS.length - 1));
            }
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            int n18 = VqsvShopUiLayout.serviceIndexAt(n, n2);
            if (n18 >= 0) {
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(n18, 0, PORTABLE_SHOP_LABELS.length - 1));
            }
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY || this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            int n19;
            int n20;
            int n21 = this.mode == Mode.PORTABLE_SHOP_BUY ? this.portableShopItemCount() : VqsvPanelRuntime.sourceWorldShopSellRows(scene).size();
            int n22 = n20 = this.mode == Mode.PORTABLE_SHOP_BUY ? -1 : VqsvPanelRuntime.shopbuyRowAt(n, n2);
            int n23 = this.mode == Mode.PORTABLE_SHOP_BUY ? VqsvShopUiLayout.itemIndexAt(n, n2, n21, this.visibleListStart(n21)) : (n19 = n20 < 0 ? -1 : this.visibleListStart(n21) + n20);
            if (n19 >= 0) {
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(n19, 0, Math.max(0, n21 - 1)));
                return true;
            }
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM || this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return true;
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            return true;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return true;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            int n24 = VqsvPanelRuntime.widgetRowAt("shop.ui", SOURCE_WORLD_SHOP_ROW_WIDGETS, n, n2, 92);
            if (n24 >= 0) {
                this.selectFromHover(scene, VqsvPanelRuntime.clamp(n24, 0, SOURCE_WORLD_SHOP_LABELS.length - 1));
            }
            return true;
        }
        int n25 = VqsvPanelRuntime.widgetRowAt(this.uiName(), this.rowWidgets(), n, n2, 59);
        if (n25 >= 0) {
            int n26 = this.mode == Mode.GAMEMENU ? this.gameMenuIndexAtSlot(n25) : (this.mode == Mode.SOURCE_CONVENIENCE_SHOP ? this.listScroll + n25 : n25);
            this.selectFromHover(scene, VqsvPanelRuntime.clamp(n26, 0, this.labels().length - 1));
        }
        return true;
    }

    private int gameMenuIndexAtSlot(int n) {
        int n2 = VqsvPanelRuntime.clamp(this.listScroll, 0, Math.max(0, MENU_LABELS.length - 6));
        return VqsvPanelRuntime.clamp(n2 + n, 0, MENU_LABELS.length - 1);
    }

    private void selectFromHover(VqsvGameRuntime.Scene scene, int n) {
        int n2 = this.selected;
        this.selected = n;
        if (this.selected != n2) {
            this.openedTicks = 0;
            if (this.mode == Mode.TASK) {
                this.updateTaskSelectedLabel(scene);
            }
            if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
                this.updateSourceSellSelectedLabel(scene);
            }
            scene.session.story.trace().add("PC_QOL panel hover preview mode=" + String.valueOf((Object)this.mode) + " selected=" + this.selected);
        }
    }

    private static int widgetRowAt(String string, int[] nArray, int n, int n2, int n3) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load(string);
        for (int i = 0; i < nArray.length; ++i) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(nArray[i]);
            if (uiWidget == null || n < uiWidget.x - 4 || n > uiWidget.x + Math.max(n3, uiWidget.w) + 12 || n2 < uiWidget.y - 2 || n2 > uiWidget.y + 14) continue;
            return i;
        }
        return -1;
    }

    private static int shopbuyRowAt(int n, int n2) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("shopbuy.ui");
        for (int i = 0; i < SHOPBUY_ROW_BACKGROUNDS.length; ++i) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(SHOPBUY_ROW_BACKGROUNDS[i]);
            if (uiWidget == null || n < uiWidget.x - 8 || n > uiWidget.x + 146 || n2 < uiWidget.y - 5 || n2 > uiWidget.y + 23) continue;
            return i;
        }
        return -1;
    }

    String selectedLabel() {
        if (this.mode == Mode.BAG) {
            return "L\u01b0ng bao";
        }
        if (this.mode == Mode.TASK) {
            return this.taskSelectedLabelCache;
        }
        if (this.mode == Mode.TASK_MAP) {
            return this.taskMapTitle;
        }
        if (this.mode == Mode.TASK_OPTION) {
            return this.taskOptionData.option(VqsvPanelRuntime.clamp(this.selected, 0, this.taskOptionData.options.length - 1));
        }
        if (this.mode == Mode.RECORD) {
            return this.recordSelected == 0 ? "Minh h\u1ecda" : "K\u1ef7 l\u1ee5c";
        }
        if (this.mode == Mode.PETMAP) {
            List<PetmapRow> list = VqsvPanelRuntime.petmapRows(this.petmapTab);
            return list.isEmpty() ? "Minh h\u1ecda" : list.get((int)VqsvPanelRuntime.clamp((int)this.selected, (int)0, (int)(list.size() - 1))).name;
        }
        if (this.mode == Mode.HELP) {
            return "Tr\u1ee3 gi\u00fap " + (this.helpPage + 1) + "/3";
        }
        if (this.mode == Mode.SETTINGS) {
            return "T\u00f9y ch\u1ecdn " + this.settingsLevel + "/3";
        }
        if (this.mode == Mode.OPTION_CONFIRM) {
            return this.selected == 1 ? "Kh\u00f4ng" : "C\u00f3";
        }
        if (this.mode == Mode.RIDE) {
            return RIDE_LABELS[this.rideSelected];
        }
        if (this.mode == Mode.TRANSMIT) {
            return TRANSMIT_DESTINATIONS[VqsvPanelRuntime.clamp(this.selected, 0, TRANSMIT_DESTINATIONS.length - 1)];
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            return PORTABLE_SHOP_LABELS[this.selected];
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            ItemDefinition itemDefinition = this.portableShopSourceItem(this.selected);
            return itemDefinition == null ? "Mua" : itemDefinition.name;
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            ItemDefinition itemDefinition = this.portableShopSourceItem(this.shopConfirmItemId);
            return itemDefinition == null ? "X\u00e1c nh\u1eadn" : itemDefinition.name + " * " + this.shopConfirmQuantity;
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            return VqsvPanelRuntime.portableShopServiceTitle(this.serviceProductId);
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            return this.sourceWharfLabels()[this.selected];
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            return this.sourceConvenienceLabels()[this.selected];
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            return SOURCE_WORLD_SHOP_LABELS[this.selected];
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            return this.sourceSellSelectedLabel;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return this.sourceSellItemId < 0 ? "X\u00e1c nh\u1eadn" : this.sourceSellSelectedLabel + " * " + this.sourceSellQuantity;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return "Kh\u00f4i ph\u1ee5c " + Math.max(0, this.sourceRecoveryCost);
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            return SOURCE_PET_BANK_LABELS[this.selected];
        }
        if (this.mode == Mode.WARDROBE) {
            List<SourceFashionRecord> list = SourceFashionCatalog.instance().records();
            return VqsvPanelRuntime.fashionDisplayName(list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1)));
        }
        if (this.mode == Mode.FASHION_SHOP) {
            return FASHION_SHOP_LABELS[VqsvPanelRuntime.clamp(this.selected, 0, FASHION_SHOP_LABELS.length - 1)];
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM) {
            return "Mua " + this.fashionPurchaseQuantity + " t\u00fai m\u00f9";
        }
        if (this.mode == Mode.FASHION_OPEN_CONFIRM) {
            return "M\u1edf t\u00fai m\u00f9";
        }
        if (this.mode == Mode.FASHION_REVEAL) {
            return this.fashionRevealTitle;
        }
        if (this.mode == Mode.FASHION_EXCHANGE || this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            List<FashionEconomyEntry> list = FashionEconomyCatalog.instance().entries();
            if (list.isEmpty()) {
                return "\u0110\u1ed5i m\u1ea3nh";
            }
            return VqsvPanelRuntime.fashionDisplayName(list.get((int)VqsvPanelRuntime.clamp((int)this.selected, (int)0, (int)(list.size() - 1))).sourceFashion);
        }
        return this.labels()[this.selected];
    }

    String modeName() {
        return this.mode.name();
    }

    String giftCodeInputForTest() {
        return this.giftCodeInput;
    }

    String giftCodeMessageForTest() {
        return this.giftCodeMessage;
    }

    int badgeDisplayCountForTest(VqsvGameRuntime.Scene scene) {
        return VqsvPanelRuntime.badgeDisplayCount(scene);
    }

    int badgeRuntimeIdAtDisplayIndexForTest(VqsvGameRuntime.Scene scene, int n) {
        return VqsvPanelRuntime.badgeRuntimeIdAtDisplayIndex(scene, n);
    }

    int selectedBadgeRuntimeIdForTest(VqsvGameRuntime.Scene scene) {
        return this.mode == Mode.BADGE ? VqsvPanelRuntime.badgeRuntimeIdAtDisplayIndex(scene, this.selected) : -1;
    }

    String badgeNameForTest(int n) {
        return VqsvPanelRuntime.badgeName(n);
    }

    String badgeDescriptionForTest(VqsvGameRuntime.Scene scene, int n) {
        return VqsvPanelRuntime.badgeDescription(scene, n);
    }

    void openBadgeGridForTest(VqsvGameRuntime.Scene scene, int n) {
        this.visible = true;
        this.mode = Mode.BADGE;
        this.selected = VqsvPanelRuntime.badgeDisplayIndexForRuntimeId(scene, n);
        this.openedTicks = 0;
        this.titlePanelMode = false;
        this.badgeReturnToBag = false;
        this.badgeAwardReturnToWorld = false;
    }

    BufferedImage badgePreviewImageForTest(int n) {
        return VqsvPanelRuntime.badgePreviewImage(SpriteAnimator.load(257), n);
    }

    int[] selectedBadgeGridBoundsForTest(VqsvGameRuntime.Scene scene) {
        int n = VqsvPanelRuntime.badgeDisplayCount(scene);
        if (n <= BADGE_SLOT_WIDGETS.length) {
            int[] nArray;
            VqsvUiLayout.UiWidget uiWidget = VqsvUiLayout.load("badge.ui").widget(BADGE_SLOT_WIDGETS[this.selected]);
            if (uiWidget == null) {
                nArray = null;
            } else {
                int[] nArray2 = new int[4];
                nArray2[0] = uiWidget.x;
                nArray2[1] = uiWidget.y;
                nArray2[2] = Math.max(30, uiWidget.w);
                nArray = nArray2;
                nArray2[3] = 31;
            }
            return nArray;
        }
        int n2 = VqsvPanelRuntime.badgeGridFirst(this.selected, n);
        int n3 = Math.min(10, n - n2);
        int n4 = this.selected - n2;
        return new int[]{VqsvPanelRuntime.badgeGridX(n4, n3), VqsvPanelRuntime.badgeGridY(n4), 30, 30};
    }

    private void confirm(VqsvGameRuntime.Scene scene) {
        if (this.mode == Mode.GAMEMENU) {
            if (this.selected == 0) {
                this.mode = Mode.PORTABLE_SHOP;
                this.selected = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.l confirm selected=0 close gamemenu.ui -> P=14 game.k.aC bodyShop.ui open");
                return;
            }
            if (this.selected == 1) {
                this.visible = false;
                scene.openWorldPetstate();
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.l confirm selected=1 c=0 o.m -> P=7 game.h.W petstate.ui open");
                return;
            }
            if (this.selected == 2) {
                this.mode = Mode.BAG;
                this.selected = 0;
                this.bagTab = 0;
                this.listScroll = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.l confirm selected=2 o.m -> P=8 game.h.Y bag.ui open b=0 title=Vat pham");
                return;
            }
            if (this.selected == 3) {
                this.mode = Mode.RECORD;
                this.selected = 0;
                this.recordSelected = 0;
                this.recordMessageMode = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.l confirm selected=3 c=0 o.a(9) -> game.h.N record.ui open");
                return;
            }
            if (this.selected == 4) {
                this.mode = Mode.TASK;
                this.taskReturnToWorld = false;
                this.taskTab = 0;
                this.listScroll = 0;
                this.selected = VqsvPanelRuntime.mainTaskCursor(scene);
                this.keepSelectedVisible(VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab).size());
                this.openedTicks = 0;
                this.updateTaskSelectedLabel(scene);
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.l confirm selected=4 b=0 o.a(10) -> game.h.R task.ui open main tab");
                return;
            }
            if (this.selected == 5) {
                this.mode = Mode.SAVE;
                this.savePhase = 0;
                this.sourceRecoverySavePhase = 0;
                this.saveMessage = "C\u00f3 l\u01b0u d\u1eef li\u1ec7u kh\u00f4ng?";
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.l confirm selected=5 hide widgets 11/12 -> P=22 game.h.H msgtip.ui open text=Co luu du lieu khong?");
                return;
            }
            if (this.selected == 6) {
                this.mode = Mode.WARDROBE;
                this.selected = VqsvPanelRuntime.wardrobeSelectedIndex(scene);
                this.listScroll = 0;
                this.keepSelectedVisible(SourceFashionCatalog.instance().records().size());
                this.wardrobePreviewKey = null;
                this.wardrobePreviewAnimator = null;
                this.openedTicks = 0;
                scene.session.story.trace().add("FASH-I2 wardrobe open owned=" + scene.session.fashion.ownedCount() + " selected=" + scene.session.fashion.selectedStableKey());
                return;
            }
            if (this.selected == 7) {
                this.mode = Mode.CHALLENGE;
                this.selected = 0;
                this.challengeRegion = REGIONAL_CHALLENGES.resolveRegion(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, scene.session.progression.badges);
                this.openedTicks = 0;
                scene.session.story.trace().add("UNIFIED-DESIGN repeatable challenge open region=" + this.challengeRegion + " commissionUi=removed giftcodeUi=enabled unlocked=" + REGIONAL_CHALLENGES.unlockedRegions(scene.session.progression.badges).size());
                return;
            }
            scene.session.story.trace().add("PENDING panel game.h.l confirm selected=" + this.selected + " label=" + MENU_LABELS[this.selected] + " sourceTargetP=" + VqsvPanelRuntime.sourceTargetState(this.selected) + " subpage not implemented in gamemenu slice");
            return;
        }
        if (this.selected == 0) {
            this.visible = false;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n confirm selected=0 close gamesystem.ui -> P=0");
            return;
        }
        if (this.selected == 1) {
            this.mode = Mode.HELP;
            this.helpPage = 0;
            this.selected = 0;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n confirm selected=1 o.a(20) close gamesystem.ui -> game.h.u help1.ui open r=0");
            return;
        }
        if (this.selected == 2) {
            this.mode = Mode.SETTINGS;
            this.selected = 0;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n confirm selected=2 o.a(21) close gamesystem.ui -> game.h.w help.ui settings open g=" + this.settingsLevel);
            return;
        }
        if (this.selected == 3) {
            this.mode = Mode.OPTION_CONFIRM;
            this.selected = 1;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n confirm selected=3 f=0 open option.ui c=1 widget12=Co widget13=Khong");
            return;
        }
        scene.session.story.trace().add("PENDING panel game.h.n confirm selected=" + this.selected + " label=" + SYSTEM_LABELS[this.selected] + " sourceTargetP=" + VqsvPanelRuntime.sourceSystemTargetState(this.selected) + " subpage not implemented in gamesystem slice");
    }

    private void tickBag(VqsvGameRuntime.Scene scene) {
        if (this.eggPickerOpen) {
            this.tickEggPicker(scene);
            return;
        }
        if (this.bagMessageMode != 0) {
            if (scene.text != null && scene.text.readyForKey && scene.key0) {
                scene.text.confirm();
                if (scene.text.disposed) {
                    int n = this.bagMessageMode;
                    if (n == 18) {
                        scene.text = TextBox.openBox(this.pendingBagOpenBoxMessage);
                        this.bagMessageMode = 19;
                        scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac bagTab=3 q.O case0 f=2 close msgwarm.ui -> openbox.ui species=" + this.pendingHatchSpecies + " storageResult=" + this.pendingHatchStorageResult);
                    } else {
                        scene.text = null;
                        this.bagMessageMode = 0;
                        String string = n == 19 ? "f=3->0" : "f=1->0";
                        String string2 = n == 19 ? "openbox.ui" : "msgwarm.ui";
                        scene.session.story.trace().add("PORTED panel game.h.ac bag " + string2.replace(".ui", "") + " key=196640 close " + string2 + " " + string + " mode=" + n + " remain bag.ui b=" + this.bagTab + " selected=" + this.selected);
                    }
                }
            }
            return;
        }
        List<BagRow> list = VqsvPanelRuntime.bagRows(scene, this.bagTab);
        int n = Math.max(0, list.size() - 1);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, n);
        if (scene.keyLeft || scene.keyRight) {
            int n2 = this.bagTab;
            this.bagTab = scene.keyRight ? (this.bagTab + 1) % 4 : (this.bagTab + 3) % 4;
            this.selected = 0;
            this.listScroll = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac tab key b=" + n2 + "->" + this.bagTab + " title=" + VqsvPanelRuntime.bagTabTitle(this.bagTab));
        } else if (scene.keyUp) {
            int n3 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, n);
            this.keepSelectedVisible(list.size());
            if (this.selected != n3) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac key=4100 bagTab=" + this.bagTab + " selected=" + this.selected);
            }
        } else if (scene.keyDown) {
            int n4 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, n);
            this.keepSelectedVisible(list.size());
            if (this.selected != n4) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac key=8448 bagTab=" + this.bagTab + " selected=" + this.selected);
            }
        } else if (scene.keyBack) {
            this.mode = Mode.GAMEMENU;
            this.selected = 2;
            this.resetGameMenuViewport();
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac back b=" + this.bagTab + " o.a(6) close bag.ui -> gamemenu.ui selected=2");
        } else if (scene.key0) {
            if (list.isEmpty()) {
                scene.session.story.trace().add("PENDING panel game.h.ac confirm bag empty bagTab=" + this.bagTab + " item use not implemented in bag slice");
            } else {
                BagRow bagRow = list.get(this.selected);
                if (this.bagTab == 3) {
                    this.useSpecialBagRow(scene, bagRow);
                    return;
                }
                if (this.bagTab == 1) {
                    if (!bagRow.item.mechanicsImplemented) {
                        this.showUnifiedItemUnavailable(scene, bagRow, "bag-equipment");
                        return;
                    }
                    if (RainbowCharmCatalog.instance().byRuntimeId(bagRow.item.id) != null) {
                        if (scene.session.story.mainTaskProgress < 5) {
                            scene.text = TextBox.msgWarm("Ho\u00e0n th\u00e0nh h\u01b0\u1edbng d\u1eabn trang b\u1ecb Pet \u0111\u1ec3 m\u1edf B\u00f9a H\u1ed9 Tr\u1eadn.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM bag manager blocked task=" + scene.session.story.mainTaskProgress + " runtimeId=" + bagRow.item.id);
                            return;
                        }
                        this.rainbowCharmReturnToBag = true;
                        this.rainbowCharmReturnBagSelected = this.selected;
                        this.rainbowCharmReturnBagScroll = this.listScroll;
                        this.mode = Mode.RAINBOW_CHARM;
                        this.rainbowCharmTab = 0;
                        this.selected = 0;
                        this.listScroll = 0;
                        this.rainbowCharmMessage = "Qu\u1ea3n l\u00fd b\u00f9a \u0111\u1ed9i \u0111ang s\u1edf h\u1eefu.";
                        scene.session.story.trace().add("UNIFIED RAINBOW-CHARM bag equipment -> manager runtimeId=" + bagRow.item.id);
                        return;
                    }
                    scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac bagTab=1 q.M confirm equipmentId=" + bagRow.item.id + " name=" + bagRow.item.name + " status=" + bagRow.statusText() + " render/navigate/back only; equip action stays in petsetting.ui");
                    return;
                }
                if (this.bagTab == 2) {
                    if (!bagRow.item.mechanicsImplemented) {
                        this.showUnifiedItemUnavailable(scene, bagRow, "bag-material");
                        return;
                    }
                    scene.session.story.trace().add("PORTED panel game.h.ac bagTab=2 q.N material confirm itemId=" + bagRow.item.id + " name=" + bagRow.item.name + " count=" + bagRow.count + " source b=2 has no confirm action; render/navigate/back only");
                    return;
                }
                if (!bagRow.item.mechanicsImplemented) {
                    this.showUnifiedItemUnavailable(scene, bagRow, "bag-item");
                    return;
                }
                if (bagRow.item.id >= 0 && bagRow.item.id <= 3) {
                    scene.text = TextBox.msgWarm("Kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                    this.bagMessageMode = 1;
                    scene.session.story.trace().add("PORTED panel game.h.ac bagTab=0 itemId=" + bagRow.item.id + " case 0..3 -> msgwarm.ui f=1 text=Khong the su dung count=" + bagRow.count + " no inventory mutation");
                    return;
                }
                if (bagRow.item.id == 13) {
                    this.useAvoidMonsterItem(scene, bagRow);
                    return;
                }
                if (bagRow.item.id == 14) {
                    this.useEggAcceleratorItem(scene, bagRow);
                    return;
                }
                this.visible = false;
                scene.openPanelBagState17Petstate(bagRow.item.id);
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac confirm itemId=" + bagRow.item.id + " name=" + bagRow.item.name + " count=" + bagRow.count + " bagTab=0 default -> this.s=itemId P=17 navigation/back only; confirm game.h.bo PENDING");
            }
        }
    }

    void returnToBagFromState17Back(VqsvGameRuntime.Scene scene, int n) {
        this.visible = true;
        this.mode = Mode.BAG;
        this.bagTab = 0;
        this.openedTicks = 0;
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, VqsvPanelRuntime.bagRows(scene, this.bagTab).size() - 1));
        this.keepSelectedVisible(VqsvPanelRuntime.bagRows(scene, this.bagTab).size());
        scene.session.story.trace().add("PORTED/PARTIAL panel game.h.Z back itemId=" + n + " o.a(8) close petstate.ui -> bag.ui b=0 selected=" + this.selected);
    }

    void returnToBagFromSpecialUseBack(VqsvGameRuntime.Scene scene, int n) {
        this.visible = true;
        this.mode = Mode.BAG;
        this.bagTab = 3;
        this.openedTicks = 0;
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, VqsvPanelRuntime.bagRows(scene, this.bagTab).size() - 1));
        this.keepSelectedVisible(VqsvPanelRuntime.bagRows(scene, this.bagTab).size());
        scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ab back/close state19 specialId=" + n + " o.a(8) close petstate.ui -> bag.ui b=3 selected=" + this.selected);
    }

    private void useAvoidMonsterItem(final VqsvGameRuntime.Scene scene, BagRow bagRow) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(13);
        int n = battleItemRow == null ? 0 : battleItemRow.paramA;
        PanelDecisionService.AvoidMonsterResult avoidMonsterResult = PANEL_DECISIONS.useAvoidMonsterItem(new PanelDecisionService.AvoidMonsterPort(){
            {
                Objects.requireNonNull(vqsvPanelRuntime);
            }

            @Override
            public int ticks() {
                return scene.session.progression.avoidMonsterTicks;
            }

            @Override
            public void activate(int n) {
                scene.session.progression.avoidMonsterTicks = n;
                scene.session.progression.avoidMonsterElapsed = 0;
            }
        }, scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, 13, n, 1, scene.session.inventory.bagItems, scene.session.inventory.specialRewards);
        PanelDecisionService.AvoidMonsterRoute avoidMonsterRoute = PANEL_DECISIONS.routeAvoidMonster(avoidMonsterResult);
        if (avoidMonsterRoute.outcome == PanelDecisionService.AvoidMonsterRouteOutcome.ALREADY_ACTIVE_WARNING) {
            scene.text = TextBox.msgWarm("\u0110\u00e3 c\u00f3 \u0111\u01b0\u1ee3c th\u1eddi gian ng\u1eafn tr\u00e1nh qu\u00e1i hi\u1ec7u qu\u1ea3", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.bagMessageMode = avoidMonsterRoute.bagMessageMode;
            scene.session.story.trace().add("PORTED panel game.h.ac bagTab=0 itemId=13 q.y=" + avoidMonsterResult.ticksAfter + " already-active -> msgwarm.ui f=1 no inventory mutation");
            return;
        }
        if (avoidMonsterRoute.outcome == PanelDecisionService.AvoidMonsterRouteOutcome.FORBIDDEN_LOCATION_WARNING) {
            scene.text = TextBox.msgWarm("N\u01a1i n\u00e0y kh\u00f4ng c\u00e1ch n\u00e0o s\u1eed d\u1ee5ng tr\u00e1nh qu\u00e1i ho\u00e0n", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.bagMessageMode = avoidMonsterRoute.bagMessageMode;
            scene.session.story.trace().add("PORTED panel game.h.ac bagTab=0 itemId=13 source room game.k.a().f/g=3/7 forbidden -> msgwarm.ui f=1 no inventory mutation");
            return;
        }
        if (avoidMonsterRoute.outcome == PanelDecisionService.AvoidMonsterRouteOutcome.MISSING_ITEM_NO_UI) {
            scene.session.story.trace().add("PENDING panel game.h.ac bagTab=0 itemId=13 source q.b(item,1,0)=false unexpected visible row count=" + bagRow.count);
            return;
        }
        if (avoidMonsterRoute.clampSelection) {
            List<BagRow> list = VqsvPanelRuntime.bagRows(scene, this.bagTab);
            this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, list.size() - 1));
        }
        scene.text = TextBox.msgWarm("Th\u00e0nh c\u00f4ng s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5, c\u0169ng c\u00f3 th\u1eddi gian ng\u1eafn tr\u00e1nh qu\u00e1i hi\u1ec7u qu\u1ea3", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        this.bagMessageMode = avoidMonsterRoute.bagMessageMode;
        scene.session.story.trace().add("PORTED panel game.h.ac bagTab=0 itemId=13 q.d(item,1,0) count=" + avoidMonsterResult.inventoryAfter + " q.y=aq.c[4][13][6]=" + avoidMonsterResult.ticksAfter + " q.x=0 q.c(1) stack=" + avoidMonsterResult.rewardStackAfter + " -> msgwarm.ui f=1 selected=" + this.selected);
    }

    private void useEggAcceleratorItem(VqsvGameRuntime.Scene scene, BagRow bagRow) {
        List<Integer> list = this.availableEggRewardIds(scene);
        if (list.isEmpty()) {
            scene.text = TextBox.msgWarm("Kh\u00f4ng c\u00f3 tr\u1ee9ng c\u00f3 th\u1ec3 \u1ea5p tr\u1ee9ng", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.bagMessageMode = 16;
            scene.session.story.trace().add("PORTED panel game.h.ac item14 no egg reward available");
            return;
        }
        if (list.size() > 1) {
            this.eggPickerRewardIds = list.stream().mapToInt(Integer::intValue).toArray();
            String[] stringArray = new String[this.eggPickerRewardIds.length];
            for (int i = 0; i < this.eggPickerRewardIds.length; ++i) {
                int n = this.eggPickerRewardIds[i];
                stringArray[i] = V4EggCatalog.isV4Egg(n) ? V4EggCatalog.instance().name(n) : "Tr\u1ee9ng s\u1ee7ng v\u1eadt";
            }
            this.eggPickerOpen = true;
            scene.choice = ChoiceBox.optionUi(0, stringArray);
            scene.session.story.trace().add("UNIFIED-DESIGN panel item14 egg picker options=" + String.valueOf(list));
            return;
        }
        int n = list.get(0);
        if (scene.session.progression.egg.active && list.contains(scene.session.progression.egg.activeEggItemId)) {
            n = scene.session.progression.egg.activeEggItemId;
        }
        this.applyEggAccelerator(scene, n, bagRow);
    }

    private void tickEggPicker(VqsvGameRuntime.Scene scene) {
        if (scene.choice == null) {
            this.eggPickerOpen = false;
            return;
        }
        if (scene.keyUp) {
            scene.choice.move(-1);
        } else if (scene.keyDown) {
            scene.choice.move(1);
        } else if (scene.keyBack) {
            scene.choice = null;
            this.eggPickerOpen = false;
            this.eggPickerRewardIds = new int[0];
            scene.session.story.trace().add("UNIFIED-DESIGN panel item14 egg picker cancelled");
        } else if (scene.key0) {
            int n = this.eggPickerRewardIds[scene.choice.selectedIndex()];
            scene.choice = null;
            this.eggPickerOpen = false;
            this.eggPickerRewardIds = new int[0];
            this.applyEggAccelerator(scene, n, null);
        }
    }

    private List<Integer> availableEggRewardIds(VqsvGameRuntime.Scene scene) {
        int[] nArray;
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int n : nArray = new int[]{0, 11, 12}) {
            SpecialRewardState specialRewardState = scene.session.inventory.specialRewards.get(n);
            if (specialRewardState == null || specialRewardState.stackCount <= 0) continue;
            arrayList.add(n);
        }
        return arrayList;
    }

    private void applyEggAccelerator(VqsvGameRuntime.Scene scene, int n, BagRow bagRow) {
        if (!scene.session.progression.egg.selectForIncubation(n)) {
            return;
        }
        EggService.AccelerationResult accelerationResult = EGG_SERVICE.accelerate(scene.session.progression.egg, scene.session.inventory.bagItems, 14);
        EggService.AccelerationRoute accelerationRoute = EGG_SERVICE.routeAcceleration(accelerationResult);
        if (accelerationRoute.outcome == EggService.AccelerationRouteOutcome.NOT_AVAILABLE_WARNING) {
            scene.text = TextBox.msgWarm("Kh\u00f4ng c\u00f3 tr\u1ee9ng c\u00f3 th\u1ec3 \u1ea5p tr\u1ee9ng", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.bagMessageMode = accelerationRoute.bagMessageMode;
            scene.session.story.trace().add("PORTED panel game.h.ac bagTab=0 itemId=14 q.k(0)=" + accelerationResult.eggActive + " q.I=" + accelerationResult.eggType + " game.k.q=" + accelerationResult.progressAfter + " target=" + accelerationResult.targetProgress + " -> msgwarm.ui f=1 no inventory mutation");
            return;
        }
        if (accelerationRoute.outcome == EggService.AccelerationRouteOutcome.MISSING_ITEM_NO_UI) {
            scene.session.story.trace().add("PENDING panel game.h.ac bagTab=0 itemId=14 source q.b(item,1,0)=false unexpected visible row count=" + (bagRow == null ? 0 : bagRow.count));
            return;
        }
        if (accelerationRoute.clampSelection) {
            List<BagRow> list = VqsvPanelRuntime.bagRows(scene, this.bagTab);
            this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, list.size() - 1));
        }
        scene.text = TextBox.msgWarm("Th\u00e0nh c\u00f4ng s\u1eed d\u1ee5ng, tranh th\u1ee7 th\u1eddi gian \u0111i \u1ea5p tr\u1ee9ng tr\u1ee9ng s\u1ee7ng v\u1eadt a!", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        this.bagMessageMode = accelerationRoute.bagMessageMode;
        scene.session.story.trace().add("PORTED panel game.h.ac bagTab=0 itemId=14 q.k(0)=true eggItemId=" + n + " q.I=" + accelerationResult.eggType + " game.k.q=" + accelerationResult.progressAfter + " q.d(item,1,0) count=" + accelerationResult.inventoryAfter + " -> msgwarm.ui f=1 selected=" + this.selected);
    }

    private void useEggHatchAction(VqsvGameRuntime.Scene scene, BagRow bagRow) {
        String string2;
        if (!bagRow.specialEgg) {
            scene.session.story.trace().add("PENDING panel game.h.ac bagTab=3 confirm specialId=" + bagRow.item.id + " only q.O case0 hatch ported");
            return;
        }
        if (!scene.session.progression.egg.active) {
            scene.session.progression.egg.selectForIncubation(bagRow.specialId);
        } else if (scene.session.progression.egg.activeEggItemId != bagRow.specialId) {
            scene.text = TextBox.msgWarm("Tr\u1ee9ng n\u00e0y ch\u01b0a \u0111\u01b0\u1ee3c ch\u1ecdn \u0111\u1ec3 \u1ea5p.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.bagMessageMode = 20;
            scene.session.story.trace().add("UNIFIED-DESIGN panel egg hatch wrong active item row=" + bagRow.specialId + " active=" + scene.session.progression.egg.activeEggItemId);
            return;
        }
        int n3 = scene.session.progression.egg.activeEggItemId;
        EggService.RandomPort randomPort = (string, n) -> {
            int n2 = scene.session.progression.egg.previewDraw(string, n);
            scene.session.story.trace().add("DETERMINISTIC panel.bag.eggHatch." + string + " drawIndex=" + scene.session.progression.egg.drawIndex() + " bound=" + n + " roll=" + n2);
            return n2;
        };
        EggService.HatchResult hatchResult = V4EggCatalog.isV4Egg(n3) ? EGG_SERVICE.hatchFromPool(scene.session.progression.egg, scene.session.pets.roster, scene.session.pets.bank, new PetBankExpansionService().capacity(scene.session), randomPort, n -> scene.session.progression.collection.collected(n), V4EggCatalog.instance().species(n3), "egg.v4.species." + n3, (n, n2) -> VqsvPanelRuntime.sourceHatchedPet(scene, n, n2), scene.session.inventory.specialRewards.get(n3)) : EGG_SERVICE.hatchUnified(scene.session.progression.egg, scene.session.pets.roster, scene.session.pets.bank, new PetBankExpansionService().capacity(scene.session), randomPort, n -> scene.session.progression.collection.collected(n), true, (n, n2) -> VqsvPanelRuntime.sourceHatchedPet(scene, n, n2), scene.session.inventory.specialRewards.get(0));
        EggService.HatchRoute hatchRoute = EGG_SERVICE.routeHatch(hatchResult);
        if (hatchRoute.outcome == EggService.HatchRouteOutcome.INACTIVE_NO_UI) {
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac bagTab=3 q.O case0 q.k(0)=false -> source breaks without UI");
            return;
        }
        if (hatchRoute.outcome == EggService.HatchRouteOutcome.NOT_READY_WARNING) {
            scene.text = TextBox.msgWarm("V\u1eabn ch\u01b0a th\u1ec3 \u1ea5p tr\u1ee9ng", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.bagMessageMode = hatchRoute.bagMessageMode;
            scene.session.story.trace().add("PORTED panel game.h.ac bagTab=3 q.O case0 q.k(0)=true game.k.r=false q.I=" + hatchResult.eggTypeBefore + " game.k.q=" + hatchResult.progress + " -> msgwarm.ui f=1");
            return;
        }
        if (hatchRoute.outcome == EggService.HatchRouteOutcome.CREATION_FAILED_NO_UI) {
            scene.session.story.trace().add("PENDING panel game.h.ac bagTab=3 q.O case0 hatch factory returned null species=" + hatchResult.speciesId + " storageResult=" + hatchResult.storageResult + " no egg mutation");
            return;
        }
        NiemThoEggQuestProgress.recordHatch(scene, hatchResult);
        scene.session.progression.collection.markCollected(hatchResult.speciesId);
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(hatchResult.speciesId);
        String string3 = string2 = battleSpeciesRow == null ? "Pet " + hatchResult.speciesId : battleSpeciesRow.name("Pet " + hatchResult.speciesId);
        if (hatchRoute.clampSelection) {
            this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, VqsvPanelRuntime.bagRows(scene, this.bagTab).size() - 1));
        }
        if (hatchRoute.prepareOpenBox) {
            this.pendingHatchSpecies = hatchResult.speciesId;
            this.pendingHatchStorageResult = hatchResult.storageResult;
            this.pendingBagOpenBoxMessage = VqsvText.Battle.panelBagEggHatchResult(string2, hatchResult.storageResult);
        }
        scene.text = TextBox.msgWarm("\u1ea4p tr\u1ee9ng th\u00e0nh c\u00f4ng", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        this.bagMessageMode = hatchRoute.bagMessageMode;
        scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac bagTab=3 q.O case0 game.k.r=true q.y()=" + hatchResult.storageResult + " game.k.q=0 q.j(0) q.k(0)=false species=" + hatchResult.speciesId + " q.I=" + hatchResult.eggTypeAfter + " party=" + hatchResult.rosterSize + " bank=" + hatchResult.bankSize + " -> msgwarm.ui f=2 then openbox.ui f=3");
    }

    private void useSpecialBagRow(VqsvGameRuntime.Scene scene, BagRow bagRow) {
        if (!bagRow.item.mechanicsImplemented) {
            this.showUnifiedItemUnavailable(scene, bagRow, "bag-special");
            return;
        }
        if (bagRow.specialEgg) {
            this.useEggHatchAction(scene, bagRow);
            return;
        }
        switch (bagRow.specialId) {
            case 5: {
                this.petmapReturnToBag = true;
                this.petmapReturnBagSelected = this.selected;
                this.petmapReturnBagScroll = this.listScroll;
                this.mode = Mode.PETMAP;
                this.selected = 0;
                this.petmapTab = 0;
                this.listScroll = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED panel game.k.af bagTab=3 q.O case5 confirm -> o.a(11) game.k.S petmap.ui sourceRow=[" + bagRow.item.textId + "," + bagRow.item.iconCell + "," + bagRow.item.descriptionTextId + "] close bag.ui petmapTab=0 returnState=8");
                return;
            }
            case 6: {
                this.badgeReturnToBag = true;
                this.badgeReturnBagSelected = this.selected;
                this.badgeReturnBagScroll = this.listScroll;
                this.mode = Mode.BADGE;
                this.selected = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED panel game.h.ac bagTab=3 q.O case6 confirm -> o.a(12) game.h.W badge.ui sourceRow=[" + bagRow.item.textId + "," + bagRow.item.iconCell + "," + bagRow.item.descriptionTextId + "] close bag.ui previousState=8");
                return;
            }
            case 10: {
                this.transmitReturnBagSelected = this.selected;
                this.transmitReturnBagScroll = this.listScroll;
                this.mode = Mode.TRANSMIT;
                this.selected = 0;
                this.listScroll = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED panel game.h.ac bagTab=3 q.O case10 confirm -> o.a(24) game.k.h transmit.ui sourceRow=[" + bagRow.item.textId + "," + bagRow.item.iconCell + "," + bagRow.item.descriptionTextId + "] close bag.ui previousState=8 destinations=" + TRANSMIT_DESTINATIONS.length);
                return;
            }
            case 7: 
            case 8: 
            case 9: {
                this.visible = false;
                scene.openPanelBagSpecialUsePetstate(bagRow.specialId);
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ac bagTab=3 q.O case" + bagRow.specialId + " confirm -> s=id o.a(19) close bag.ui open petstate.ui stack=" + bagRow.count);
                return;
            }
            case 1: 
            case 2: 
            case 3: 
            case 4: {
                scene.session.story.trace().add("PORTED panel game.h.ac bagTab=3 q.O case" + bagRow.specialId + " confirm source has no action branch source render disables widget7; render/navigate/back only");
                return;
            }
        }
        scene.session.story.trace().add("PENDING panel game.h.ac bagTab=3 q.O case" + bagRow.specialId + " confirm invalid special reward id; no source group5 row");
    }

    private void showUnifiedItemUnavailable(VqsvGameRuntime.Scene scene, BagRow bagRow, String string) {
        scene.text = TextBox.msgWarm("Ch\u1ee9c n\u0103ng c\u1ee7a v\u1eadt ph\u1ea9m n\u00e0y ch\u01b0a \u0111\u01b0\u1ee3c m\u1edf.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        this.bagMessageMode = 1;
        scene.session.story.trace().add("UNIFIED_ITEM feature-not-open route=" + string + " stableKey=" + bagRow.item.stableKey + " mechanic=" + bagRow.item.name + " runtimeId=" + bagRow.item.id + " count=" + bagRow.count + " mutation=zero");
    }

    private void tickTransmit(VqsvGameRuntime.Scene scene) {
        int n = TRANSMIT_ENGINE.destinationCount() - 1;
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, n);
        if (scene.keyUp) {
            int n2 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, n);
            this.keepSelectedVisible(TRANSMIT_DESTINATIONS.length);
            if (this.selected != n2) {
                scene.session.story.trace().add("PORTED panel game.k.i transmit key=4100 selected=" + this.selected + " label=" + TRANSMIT_DESTINATIONS[this.selected]);
            }
        } else if (scene.keyDown) {
            int n3 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, n);
            this.keepSelectedVisible(TRANSMIT_DESTINATIONS.length);
            if (this.selected != n3) {
                scene.session.story.trace().add("PORTED panel game.k.i transmit key=8448 selected=" + this.selected + " label=" + TRANSMIT_DESTINATIONS[this.selected]);
            }
        } else if (scene.keyBack) {
            this.mode = Mode.BAG;
            this.bagTab = 3;
            this.selected = this.transmitReturnBagSelected;
            this.listScroll = this.transmitReturnBagScroll;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED panel game.k.i transmit back o.a(8) close transmit.ui -> P=8 bag.ui tab=3 selected=" + this.selected);
        } else if (scene.key0) {
            WorldTransmitEngine.TransmitRequest transmitRequest = TRANSMIT_ENGINE.request(this.selected);
            this.selected = transmitRequest.destinationIndex;
            scene.session.world.transmitScene = transmitRequest.sceneId;
            scene.session.world.transmitRoom = transmitRequest.roomIndex;
            scene.session.world.transmitX = transmitRequest.x;
            scene.session.world.transmitY = transmitRequest.y;
            scene.session.world.transmitG = transmitRequest.worldG;
            scene.session.world.transmitT = transmitRequest.worldT;
            scene.session.world.transmitConfirmed = true;
            this.visible = false;
            scene.session.story.trace().add("PORTED panel game.k.i transmit confirm h=" + this.selected + " label=" + TRANSMIT_DESTINATIONS[this.selected] + " -> game.l.B().p/q/r/s=[" + transmitRequest.sceneId + "," + transmitRequest.roomIndex + "," + transmitRequest.x + "," + transmitRequest.y + "] game.l.G=" + transmitRequest.worldG + " game.l.B().t=" + transmitRequest.worldT + " game.f.B().a(9) no q.O consume");
        }
    }

    private static boolean sourceEggReady(VqsvGameRuntime.Scene scene) {
        return scene.session.progression.egg.ready();
    }

    private static PetState sourceHatchedPet(VqsvGameRuntime.Scene scene, int n, int n2) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        int n3 = battleSpeciesRow == null ? 0 : battleSpeciesRow.element * 10;
        PetState petState = PetSourceAdapter.create(0, n, 5, -1, 2, n3, -1);
        scene.session.story.trace().add("PORTED/PARTIAL panel game.h.g hatch addPet species=" + n + " level=5 sourceQuality=-1 resolvedQuality=" + petState.quality + " nature=2 skillPayload=[1," + petState.skillIds[0] + "," + petState.skillCooldowns[0] + "] q.y()=" + n2);
        return petState;
    }

    private void tickTask(VqsvGameRuntime.Scene scene) {
        List<TaskRow> list = VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab);
        int n = Math.max(0, list.size() - 1);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, n);
        this.keepSelectedVisible(list.size());
        if (scene.keyUp) {
            int n2 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, n);
            this.keepSelectedVisible(list.size());
            if (this.selected != n2) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.S key=4100 taskTab=" + this.taskTab + " selected=" + this.selected);
            }
        } else if (scene.keyDown) {
            int n3 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, n);
            this.keepSelectedVisible(list.size());
            if (this.selected != n3) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.S key=8448 taskTab=" + this.taskTab + " selected=" + this.selected);
            }
        } else if (scene.keyLeft) {
            if (this.taskTab != 0) {
                this.taskTab = 0;
                this.listScroll = 0;
                this.selected = VqsvPanelRuntime.mainTaskCursor(scene);
                this.keepSelectedVisible(VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab).size());
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.S key=16400 task tab main b=0 ba/bb");
            }
        } else if (scene.keyRight) {
            if (this.taskTab != 1) {
                this.taskTab = 1;
                this.selected = 0;
                this.listScroll = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.S key=32832 task tab branch b=1 ba/bb");
            }
        } else if (scene.keyBack) {
            if (this.taskReturnToWorld) {
                this.visible = false;
                this.taskReturnToWorld = false;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED source task.ui shortcut back -> P=0 world.ui");
                this.updateTaskSelectedLabel(scene);
                return;
            }
            this.mode = Mode.GAMEMENU;
            this.selected = 4;
            this.resetGameMenuViewport();
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.S back close task.ui -> P=6 gamemenu selected=4");
        } else if (scene.key0) {
            this.openTaskMap(scene, list);
        }
        this.updateTaskSelectedLabel(scene);
    }

    private void openTaskMap(VqsvGameRuntime.Scene scene, List<TaskRow> list) {
        this.taskMapReturnTab = this.taskTab;
        this.taskMapReturnSelected = this.selected;
        this.taskMapReturnScroll = this.listScroll;
        if (list.isEmpty()) {
            this.taskMapNumber = -1;
            this.taskMapTitle = "Nhi\u1ec7m v\u1ee5";
            this.taskMapDetail = "Ch\u01b0a c\u00f3 nhi\u1ec7m v\u1ee5 \u0111\u1ec3 ch\u1ec9 \u0111\u01b0\u1eddng.";
        } else {
            TaskRow taskRow = list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
            this.taskMapNumber = taskRow.number;
            this.taskMapTitle = taskRow.title;
            this.taskMapDetail = taskRow.detail;
        }
        this.mode = Mode.TASK_MAP;
        this.openedTicks = 0;
        scene.session.story.trace().add("PC_QOL panel task.ui confirm opens task map hint taskTab=" + this.taskMapReturnTab + " selected=" + this.taskMapReturnSelected + " scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] player=[" + scene.player.x + "," + scene.player.y + "]");
    }

    private void tickTaskMap(VqsvGameRuntime.Scene scene) {
        if (scene.keyBack || scene.key0) {
            this.mode = Mode.TASK;
            this.taskTab = this.taskMapReturnTab;
            this.selected = this.taskMapReturnSelected;
            this.listScroll = this.taskMapReturnScroll;
            this.openedTicks = 0;
            this.updateTaskSelectedLabel(scene);
            scene.session.story.trace().add("PC_QOL panel task map hint back -> task.ui taskTab=" + this.taskTab + " selected=" + this.selected);
        }
    }

    private void updateTaskSelectedLabel(VqsvGameRuntime.Scene scene) {
        List<TaskRow> list = VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab);
        this.taskSelectedLabelCache = list.isEmpty() ? "Nhi\u1ec7m v\u1ee5" : list.get((int)VqsvPanelRuntime.clamp((int)this.selected, (int)0, (int)(list.size() - 1))).title;
    }

    private void tickTaskOption(VqsvGameRuntime.Scene scene) {
        int n = Math.max(0, this.taskOptionData.options.length - 1);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, n);
        if (scene.keyUp) {
            int n2 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, n);
            if (this.selected != n2) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.aG key=4100 taskOption selected=" + this.selected);
            }
        } else if (scene.keyDown) {
            int n3 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, n);
            if (this.selected != n3) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.aG key=8448 taskOption selected=" + this.selected);
            }
        } else if (scene.key0) {
            int n4 = this.selected;
            this.closeTaskOption(scene, "confirm result=" + n4, n4);
        } else if (scene.keyBack) {
            this.closeTaskOption(scene, "back result=1", 1);
        }
    }

    private void closeTaskOption(VqsvGameRuntime.Scene scene, String string) {
        this.closeTaskOption(scene, string, -1);
    }

    private void closeTaskOption(VqsvGameRuntime.Scene scene, String string, int n) {
        PanelDecisionService.TaskOptionResult taskOptionResult = PANEL_DECISIONS.resolveTaskOption(this.taskOptionBranchTaskId, n);
        if (taskOptionResult.outcome == PanelDecisionService.TaskOptionOutcome.ACCEPT) {
            scene.sourceAcceptBranchTask(taskOptionResult.branchTaskId);
        } else if (taskOptionResult.outcome == PanelDecisionService.TaskOptionOutcome.DECLINE) {
            scene.session.story.trace().add("PORTED source game.e opcode49 branch task not accepted taskId=" + taskOptionResult.branchTaskId + " result=" + taskOptionResult.result);
        }
        scene.session.story.trace().add("PORTED/PARTIAL panel game.k.aG " + string + " close taskOption.ui");
        this.taskOptionBranchTaskId = -1;
        if (this.taskOptionReturnToTask) {
            this.mode = Mode.TASK;
            this.selected = this.taskSelectedBeforeOption;
            this.openedTicks = 0;
            this.updateTaskSelectedLabel(scene);
            return;
        }
        this.visible = false;
    }

    private void tickRecord(VqsvGameRuntime.Scene scene) {
        if (this.recordMessageMode != 0) {
            if (scene.text != null && scene.text.readyForKey && scene.key0) {
                scene.text.confirm();
                if (scene.text.disposed) {
                    scene.text = null;
                    int n = this.recordMessageMode;
                    this.recordMessageMode = 0;
                    scene.session.story.trace().add("PORTED/PARTIAL panel game.h.O record msgwarm key=196640 close msgwarm.ui f=" + n + "->0 stay record.ui selected=" + this.recordSelected);
                }
            }
            return;
        }
        if (scene.keyLeft) {
            if (this.recordSelected != 0) {
                this.recordSelected = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.O key=16400 record selected=0");
            }
        } else if (scene.keyRight) {
            if (this.recordSelected != 1) {
                this.recordSelected = 1;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.O key=32832 record selected=1");
            }
        } else if (scene.keyBack) {
            this.mode = Mode.GAMEMENU;
            this.selected = 3;
            this.resetGameMenuViewport();
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.O back b=3 o.a(6) close record.ui -> gamemenu.ui selected=3");
        } else if (scene.key0) {
            if (this.recordSelected == 0) {
                PanelDecisionService.RecordAccessResult recordAccessResult = PANEL_DECISIONS.recordAccess(scene.session.inventory.specialRewards, 5);
                if (recordAccessResult.outcome == PanelDecisionService.RecordAccessOutcome.LOCKED) {
                    scene.text = TextBox.msgWarm("Kh\u00f4ng \u0111\u1ea1t \u0111\u01b0\u1ee3c s\u1ee7ng v\u1eadt s\u00e1ch tranh \u0111\u1ea1o c\u1ee5", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                    this.recordMessageMode = 1;
                    scene.session.story.trace().add("PORTED/PARTIAL panel game.h.O confirm c=0 game.j.p().l(5)=false -> msgwarm.ui f=1 stay record.ui selected=0");
                    return;
                }
                this.petmapReturnToBag = false;
                this.mode = Mode.PETMAP;
                this.selected = 0;
                this.petmapTab = 0;
                this.listScroll = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.O confirm c=0 -> o.a(11) game.h.P petmap.ui open");
            } else {
                this.badgeReturnToBag = false;
                this.mode = Mode.BADGE;
                this.selected = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.O confirm c=1 -> o.a(12) game.h.R badge.ui open");
            }
        }
    }

    private void tickBadge(VqsvGameRuntime.Scene scene) {
        int n = VqsvPanelRuntime.badgeDisplayCount(scene);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, n - 1);
        if (this.badgeAwardReturnToWorld && (scene.key0 || scene.keyBack)) {
            this.visible = false;
            this.badgeAwardReturnToWorld = false;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED source game.e opcode53 badge.ui close -> resume blocking world event badgeIndex=" + this.selected);
            return;
        }
        if (scene.keyBack) {
            if (this.badgeReturnToBag) {
                this.mode = Mode.BAG;
                this.bagTab = 3;
                this.selected = this.badgeReturnBagSelected;
                this.listScroll = this.badgeReturnBagScroll;
                this.openedTicks = 0;
                this.badgeReturnToBag = false;
                scene.session.story.trace().add("PORTED panel game.h.X back o.b=8 close badge.ui -> P=8 bag.ui tab=3 selected=" + this.selected);
                return;
            }
            this.mode = Mode.RECORD;
            this.selected = 0;
            this.recordSelected = 1;
            this.recordMessageMode = 0;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.X back close badge.ui -> P=9 record.ui selected=1");
            return;
        }
        int n2 = this.selected;
        int n3 = (n - 1) / 5 * 5;
        if (scene.keyUp && this.selected >= 5) {
            this.selected -= 5;
        } else if (scene.keyDown && this.selected < n3) {
            this.selected = Math.min(n - 1, this.selected + 5);
        } else if (scene.keyLeft && this.selected % 5 != 0) {
            --this.selected;
        } else if (scene.keyRight && this.selected % 5 != 4 && this.selected + 1 < n) {
            ++this.selected;
        }
        if (this.selected != n2) {
            this.openedTicks = 0;
            int n4 = VqsvPanelRuntime.badgeRuntimeIdAtDisplayIndex(scene, this.selected);
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.X navigation displayIndex=" + this.selected + " badgeId=" + n4 + " status=" + VqsvPanelRuntime.badgeStatusText(scene, n4));
        }
    }

    private void tickPetmap(VqsvGameRuntime.Scene scene) {
        List<PetmapRow> list = VqsvPanelRuntime.petmapRowsForRender(scene, this.petmapTab);
        int n = Math.max(0, list.size() - 1);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, n);
        if (scene.keyUp) {
            int n2 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, n);
            this.keepSelectedVisible(list.size());
            if (this.selected != n2) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.Q key=4100 petmapTab=" + this.petmapTab + " selected=" + this.selected);
            }
        } else if (scene.keyDown) {
            int n3 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, n);
            this.keepSelectedVisible(list.size());
            if (this.selected != n3) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.Q key=8448 petmapTab=" + this.petmapTab + " selected=" + this.selected);
            }
        } else if (scene.keyLeft) {
            int n4 = this.petmapTab;
            this.petmapTab = VqsvPanelRuntime.clamp(this.petmapTab - 1, 0, PETMAP_TAB_NAMES.length - 1);
            if (this.petmapTab != n4) {
                this.selected = 0;
                this.listScroll = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.Q key=16400 petmapTab=" + this.petmapTab + " aY/aZ");
            }
        } else if (scene.keyRight) {
            int n5 = this.petmapTab;
            this.petmapTab = VqsvPanelRuntime.clamp(this.petmapTab + 1, 0, PETMAP_TAB_NAMES.length - 1);
            if (this.petmapTab != n5) {
                this.selected = 0;
                this.listScroll = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.Q key=32832 petmapTab=" + this.petmapTab + " aY/aZ");
            }
        } else if (scene.keyBack) {
            if (this.petmapReturnToBag) {
                this.mode = Mode.BAG;
                this.bagTab = 3;
                this.selected = VqsvPanelRuntime.clamp(this.petmapReturnBagSelected, 0, Math.max(0, VqsvPanelRuntime.bagRows(scene, this.bagTab).size() - 1));
                this.listScroll = this.petmapReturnBagScroll;
                this.keepSelectedVisible(VqsvPanelRuntime.bagRows(scene, this.bagTab).size());
                this.petmapReturnToBag = false;
                scene.session.story.trace().add("PORTED panel game.k.T petmap back source caller state=8 -> bag.ui tab=3 selected=" + this.selected);
            } else {
                this.mode = Mode.RECORD;
                this.selected = 0;
                this.recordSelected = 0;
                this.recordMessageMode = 0;
                scene.session.story.trace().add("PORTED panel game.k.T petmap back source caller state!=8 -> record.ui selected=0");
            }
            this.openedTicks = 0;
        } else if (scene.key0) {
            scene.session.story.trace().add("VERIFIED source-inert panel game.h.Q confirm petmap entry source game.k.T handles navigation/back only");
        }
    }

    private void tickSave(VqsvGameRuntime.Scene scene) {
        if (this.sourceRecoverySavePhase != 0) {
            this.tickSourceWorldShopRecoverySave(scene);
            return;
        }
        if (this.savePhase == 0) {
            if (scene.key0) {
                this.savePhase = 1;
                this.saveMessage = "\u0110ang l\u01b0u...";
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.K f=0 confirm text=Dang luu hide widgets 3/4");
            } else if (scene.keyBack) {
                this.mode = Mode.GAMEMENU;
                this.selected = 5;
                this.resetGameMenuViewport();
                this.openedTicks = 0;
                this.saveMessage = "";
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.K f=0 back close msgtip.ui -> P=6 gamemenu selected=5");
            }
            return;
        }
        if (this.savePhase == 1) {
            VqsvSaveRuntime.SaveResult saveResult = VqsvSaveRuntime.save(scene, VqsvSaveRuntime.SaveRequest.manual("game-menu-softkey"));
            if (saveResult.success) {
                this.savePhase = 2;
                this.saveMessage = "L\u01b0u th\u00e0nh c\u00f4ng";
                scene.session.story.trace().add("PORTED panel game.h.K f=1 canonical save/write/read-back success text=Luu thanh cong");
            } else {
                this.savePhase = 2;
                this.saveMessage = "L\u01b0u th\u1ea5t b\u1ea1i";
                scene.session.story.trace().add("PENDING panel game.h.K f=1 canonical save failed text=Luu that bai error=" + saveResult.detail);
            }
            return;
        }
        if (this.savePhase == 2) {
            if (!scene.key0 && !scene.keyBack) {
                return;
            }
            this.visible = false;
            this.saveMessage = "";
            this.savePhase = 0;
            scene.session.story.trace().add("PORTED panel game.h.K f=2 acknowledged result; close msgtip.ui and gamemenu.ui -> P=0");
        }
    }

    private void tickHelp(VqsvGameRuntime.Scene scene) {
        if (scene.keyLeft) {
            int n = this.helpPage;
            this.helpPage = VqsvPanelRuntime.clamp(this.helpPage - 1, 0, 2);
            if (this.helpPage != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.v key=16400 help1.ui r=" + this.helpPage + " game.h.d(r)");
            }
        } else if (scene.keyRight) {
            int n = this.helpPage;
            this.helpPage = VqsvPanelRuntime.clamp(this.helpPage + 1, 0, 2);
            if (this.helpPage != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.v key=32832 help1.ui r=" + this.helpPage + " game.h.d(r)");
            }
        } else if (scene.keyBack) {
            if (this.titlePanelMode) {
                this.visible = false;
                this.titlePanelMode = false;
                this.helpPage = 0;
                this.openedTicks = 0;
                scene.session.story.trace().add("PC_QOL title menu close source-style help1.ui");
                return;
            }
            this.mode = Mode.GAMESYSTEM;
            this.selected = 1;
            this.helpPage = 0;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.v back close help1.ui -> P=13 gamesystem.ui selected=1");
        } else if (scene.key0) {
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.v confirm ignored help1.ui source handles page/back only");
        }
    }

    private void tickSettings(VqsvGameRuntime.Scene scene) {
        if (scene.keyLeft) {
            int n = this.settingsLevel;
            this.settingsLevel = VqsvPanelRuntime.clamp(this.settingsLevel - 1, 0, 3);
            if (this.settingsLevel != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.x key=16400 help.ui settings game.i.a().i g=" + this.settingsLevel);
            }
        } else if (scene.keyRight) {
            int n = this.settingsLevel;
            this.settingsLevel = VqsvPanelRuntime.clamp(this.settingsLevel + 1, 0, 3);
            if (this.settingsLevel != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.x key=32832 help.ui settings game.i.a().h g=" + this.settingsLevel);
            }
        } else if (scene.keyBack) {
            if (this.titlePanelMode) {
                this.visible = false;
                this.titlePanelMode = false;
                this.openedTicks = 0;
                scene.session.story.trace().add("PC_QOL title menu close source-style help.ui settings g=" + this.settingsLevel + " speedX2=" + scene.session.runtime.speedX2);
                return;
            }
            this.mode = Mode.GAMESYSTEM;
            this.selected = 2;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.x back close help.ui -> P=13 gamesystem.ui selected=2 g=" + this.settingsLevel);
        } else if (scene.key0) {
            if (this.titlePanelMode) {
                this.visible = false;
                this.titlePanelMode = false;
                this.openedTicks = 0;
                scene.session.story.trace().add("PC_QOL title menu confirm source-style help.ui settings g=" + this.settingsLevel + " speedX2=" + scene.session.runtime.speedX2);
                return;
            }
            this.mode = Mode.GAMESYSTEM;
            this.selected = 2;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.x confirm key=131072 save game.g.B().k=" + this.settingsLevel + " close help.ui -> P=13 gamesystem.ui selected=2");
        }
    }

    private void tickOptionConfirm(VqsvGameRuntime.Scene scene) {
        if (scene.keyUp) {
            int n = this.selected;
            this.selected = 0;
            if (this.selected != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n option.ui key=4100 c=0");
            }
        } else if (scene.keyDown) {
            int n = this.selected;
            this.selected = 1;
            if (this.selected != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n option.ui key=8448 c=1");
            }
        } else if (scene.keyBack) {
            this.mode = Mode.GAMESYSTEM;
            this.selected = 3;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n option.ui back close option.ui f=0 -> gamesystem.ui selected=3");
        } else if (scene.key0) {
            if (this.selected == 1) {
                this.mode = Mode.GAMESYSTEM;
                this.selected = 3;
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n option.ui confirm c=1 close option.ui f=0 no-reset -> gamesystem.ui selected=3");
            } else {
                this.visible = false;
                this.openedTicks = 0;
                scene.requestPanelTitleResetFromSourceOption();
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.n option.ui confirm c=0 close option.ui -> title menu without boot/intro reset");
            }
        }
    }

    private void tickRide(VqsvGameRuntime.Scene scene) {
        if (this.rideMessageMode != 0) {
            if (scene.text != null && scene.text.readyForKey && scene.key0) {
                scene.text.confirm();
                if (scene.text.disposed) {
                    int n = this.rideMessageMode;
                    scene.text = null;
                    this.rideMessageMode = 0;
                    scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ae ride msgwarm key=196640 close msgwarm.ui mode=" + n + " return ride.ui selected=" + this.rideSelected);
                }
            }
            return;
        }
        if (scene.keyLeft) {
            int n = this.rideSelected;
            this.rideSelected = VqsvPanelRuntime.clamp(this.rideSelected - 1, 0, 3);
            if (this.rideSelected != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ae key=16400 ride.ui selected=" + this.rideSelected + " label=" + RIDE_LABELS[this.rideSelected]);
            }
        } else if (scene.keyRight) {
            int n = this.rideSelected;
            this.rideSelected = VqsvPanelRuntime.clamp(this.rideSelected + 1, 0, 3);
            if (this.rideSelected != n) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ae key=32832 ride.ui selected=" + this.rideSelected + " label=" + RIDE_LABELS[this.rideSelected]);
            }
        } else if (scene.keyBack) {
            this.visible = false;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ae key=262144 close ride.ui -> P=0 selected=" + this.rideSelected);
        } else if (scene.key0) {
            boolean bl = VqsvPanelRuntime.sourceRideUnlocked(scene, this.rideSelected);
            PanelDecisionService.RideResult rideResult = PANEL_DECISIONS.selectRide(scene.session.progression.ride, this.rideSelected, bl);
            PanelDecisionService.RideRoute rideRoute = PANEL_DECISIONS.routeRide(rideResult);
            if (rideRoute.outcome == PanelDecisionService.RideRouteOutcome.LOCKED_WARNING) {
                scene.text = TextBox.msgWarm("Ch\u01b0a c\u00f3 s\u1ee7ng v\u1eadt c\u01b0\u1ee1i n\u00e0y", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.rideMessageMode = rideRoute.messageMode;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ae confirm ride q.f(" + this.rideSelected + ")=false -> msgwarm.ui text=Chua co sung vat cuoi nay");
                return;
            }
            if (rideRoute.outcome == PanelDecisionService.RideRouteOutcome.BLOCKED_WARNING) {
                scene.text = TextBox.msgWarm("N\u01a1i n\u00e0y kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng s\u1ee7ng v\u1eadt c\u01b0\u1ee1i", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.rideMessageMode = rideRoute.messageMode;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ae confirm ride q.f(" + this.rideSelected + ")=true q.g=false -> msgwarm.ui text=Noi nay khong the su dung sung vat cuoi");
                return;
            }
            if (rideRoute.resetPlayerMode) {
                VqsvRideRuntime.applySelectedRide(scene, "ride.ui-confirm");
            }
            if (rideRoute.closePanel) {
                this.visible = false;
                this.openedTicks = 0;
            }
            scene.session.story.trace().add("PORTED/PARTIAL panel game.h.ae confirm ride q.f(" + this.rideSelected + ")=true q.g=true q.h(" + this.rideSelected + ") activeRide=" + rideResult.activeBefore + "->" + rideResult.activeAfter + " d[0]=" + rideResult.speedBefore + "->" + rideResult.speedAfter + " close ride.ui -> P=0 PORTED visual super.a(" + (this.rideSelected + 1) + ",false) visualSprite=" + scene.player.visualSpriteIndex);
        }
    }

    private void openFashionShop(VqsvGameRuntime.Scene scene) {
        this.mode = Mode.FASHION_SHOP;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        this.fashionPurchaseQuote = null;
        this.fashionOpenPlan = null;
        this.fashionExchangePlan = null;
        this.fashionRevealKey = null;
        this.fashionRevealReturnExchange = false;
        this.wardrobePreviewKey = null;
        this.wardrobePreviewAnimator = null;
        scene.session.story.trace().add("FASH-I3-I3 fashion shop open money=" + scene.session.inventory.currency.money + " bags=" + scene.session.fashion.economy().blindBagCount() + " fragments=" + scene.session.fashion.economy().fragmentCount());
    }

    private void tickFashionShop(VqsvGameRuntime.Scene scene) {
        this.ensureEquippedFashionPreview(scene);
        if (this.wardrobePreviewAnimator != null) {
            this.wardrobePreviewAnimator.tick();
        }
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, FASHION_SHOP_LABELS.length - 1);
            this.openedTicks = 0;
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, FASHION_SHOP_LABELS.length - 1);
            this.openedTicks = 0;
        } else if (scene.keyBack || scene.key0 && this.selected == 3) {
            this.mode = Mode.PORTABLE_SHOP;
            this.selected = 3;
            this.listScroll = 0;
            this.openedTicks = 0;
            scene.session.story.trace().add("FASH-I3-I3 fashion shop close -> portable shop");
        } else if (scene.key0 && this.selected == 0) {
            int n = 99 - scene.session.fashion.economy().blindBagCount();
            if (n <= 0) {
                VqsvPanelRuntime.showFashionMessage(scene, "T\u00fai m\u00f9 \u0111\u00e3 \u0111\u1ea7y");
                return;
            }
            this.fashionPurchaseQuantity = 1;
            this.syncFashionPurchaseQuote(scene);
            this.mode = Mode.FASHION_BUY_CONFIRM;
            this.openedTicks = 0;
        } else if (scene.key0 && this.selected == 1) {
            this.fashionOpenPlan = FASHION_ACQUISITION_SERVICE.planOpen(scene.session.fashion);
            if (this.fashionOpenPlan.outcome != FashionAcquisitionService.OpenOutcome.READY) {
                VqsvPanelRuntime.showFashionMessage(scene, VqsvPanelRuntime.fashionOpenFailureText(this.fashionOpenPlan.outcome));
                return;
            }
            this.mode = Mode.FASHION_OPEN_CONFIRM;
            this.openedTicks = 0;
        } else if (scene.key0 && this.selected == 2) {
            this.mode = Mode.FASHION_EXCHANGE;
            this.selected = 0;
            this.listScroll = 0;
            this.openedTicks = 0;
            this.ensureFashionExchangePreview();
        }
    }

    private void tickFashionBuyConfirm(VqsvGameRuntime.Scene scene) {
        int n = Math.max(1, 99 - scene.session.fashion.economy().blindBagCount());
        if (scene.keyLeft) {
            --this.fashionPurchaseQuantity;
            if (this.fashionPurchaseQuantity < 1) {
                this.fashionPurchaseQuantity = n;
            }
            this.syncFashionPurchaseQuote(scene);
            this.openedTicks = 0;
        } else if (scene.keyRight) {
            ++this.fashionPurchaseQuantity;
            if (this.fashionPurchaseQuantity > n) {
                this.fashionPurchaseQuantity = 1;
            }
            this.syncFashionPurchaseQuote(scene);
            this.openedTicks = 0;
        } else if (scene.keyBack) {
            this.mode = Mode.FASHION_SHOP;
            this.selected = 0;
            this.openedTicks = 0;
        } else if (scene.key0) {
            this.fashionPurchaseQuote = FASHION_ACQUISITION_SERVICE.planPurchase(scene.session.inventory.currency, scene.session.fashion, this.fashionPurchaseQuantity);
            FashionAcquisitionService.PurchaseReceipt purchaseReceipt = FASHION_ACQUISITION_SERVICE.commitPurchase(scene.session.inventory.currency, scene.session.fashion, this.fashionPurchaseQuote);
            if (purchaseReceipt.outcome == FashionAcquisitionService.PurchaseOutcome.PURCHASED) {
                this.mode = Mode.FASHION_SHOP;
                this.selected = 0;
                this.openedTicks = 0;
                VqsvPanelRuntime.showFashionMessage(scene, "\u0110\u00e3 mua " + purchaseReceipt.quantity + " t\u00fai m\u00f9 - " + purchaseReceipt.totalPrice + " K");
                scene.session.story.trace().add("FASH-I3-I3 purchase committed qty=" + purchaseReceipt.quantity + " money=" + purchaseReceipt.moneyBefore + "->" + purchaseReceipt.moneyAfter + " bags=" + purchaseReceipt.bagBefore + "->" + purchaseReceipt.bagAfter);
            } else {
                VqsvPanelRuntime.showFashionMessage(scene, VqsvPanelRuntime.fashionPurchaseFailureText(purchaseReceipt.outcome));
            }
        }
    }

    private void tickFashionOpenConfirm(VqsvGameRuntime.Scene scene) {
        if (scene.keyBack) {
            this.mode = Mode.FASHION_SHOP;
            this.selected = 1;
            this.openedTicks = 0;
            return;
        }
        if (!scene.key0) {
            return;
        }
        FashionAcquisitionService.OpenReceipt openReceipt = FASHION_ACQUISITION_SERVICE.commitOpen(scene.session.fashion, this.fashionOpenPlan);
        if (openReceipt.outcome != FashionAcquisitionService.OpenOutcome.OPENED_NEW && openReceipt.outcome != FashionAcquisitionService.OpenOutcome.OPENED_DUPLICATE) {
            this.mode = Mode.FASHION_SHOP;
            this.selected = 1;
            this.openedTicks = 0;
            VqsvPanelRuntime.showFashionMessage(scene, VqsvPanelRuntime.fashionOpenFailureText(openReceipt.outcome));
            return;
        }
        this.fashionRevealKey = openReceipt.stableKey;
        this.fashionRevealTier = openReceipt.tierCode;
        this.fashionRevealTitle = openReceipt.duplicate ? "Trang ph\u1ee5c tr\u00f9ng" : "Trang ph\u1ee5c m\u1edbi!";
        this.fashionRevealDetail = openReceipt.duplicate ? "\u0110\u1ed5i th\u00e0nh " + (openReceipt.fragmentAfter - openReceipt.fragmentBefore) + " m\u1ea3nh th\u1eddi trang" : "\u0110\u00e3 th\u00eam v\u00e0o t\u1ee7 th\u1eddi trang";
        this.fashionRevealReturnExchange = false;
        this.mode = Mode.FASHION_REVEAL;
        this.wardrobePreviewKey = null;
        this.wardrobePreviewAnimator = null;
        this.openedTicks = 0;
        scene.session.story.trace().add("FASH-I3-I3 open reveal key=" + openReceipt.stableKey + " tier=" + openReceipt.tierCode + " duplicate=" + openReceipt.duplicate + " bags=" + openReceipt.bagBefore + "->" + openReceipt.bagAfter + " draw=" + openReceipt.drawIndexBefore + "->" + openReceipt.drawIndexAfter + " fragments=" + openReceipt.fragmentBefore + "->" + openReceipt.fragmentAfter);
    }

    private void tickFashionReveal(VqsvGameRuntime.Scene scene) {
        SourceFashionRecord sourceFashionRecord = SourceFashionCatalog.instance().byStableKey(this.fashionRevealKey);
        if (sourceFashionRecord != null) {
            this.ensureWardrobePreview(sourceFashionRecord);
            this.wardrobePreviewAnimator.tick();
        }
        if (scene.key0 || scene.keyBack) {
            if (this.fashionRevealAnimationActive()) {
                this.openedTicks = 24;
                return;
            }
            if (this.fashionRevealReturnExchange) {
                this.mode = Mode.FASHION_EXCHANGE;
                this.keepSelectedVisible(FashionEconomyCatalog.instance().entries().size());
                this.ensureFashionExchangePreview();
            } else {
                this.mode = Mode.FASHION_SHOP;
                this.selected = 1;
                this.listScroll = 0;
            }
            this.openedTicks = 0;
        }
    }

    private boolean fashionRevealAnimationActive() {
        return !this.fashionRevealReturnExchange && this.openedTicks < 24;
    }

    private static int fashionRevealFrameIndex(int n) {
        int n2 = Math.max(0, n);
        for (int i = 0; i < FASHION_REVEAL_FRAME_TICKS.length; ++i) {
            if (n2 < FASHION_REVEAL_FRAME_TICKS[i]) {
                return i;
            }
            n2 -= FASHION_REVEAL_FRAME_TICKS[i];
        }
        return FASHION_REVEAL_FRAME_TICKS.length - 1;
    }

    private void tickFashionExchange(VqsvGameRuntime.Scene scene) {
        List<FashionEconomyEntry> list = FashionEconomyCatalog.instance().entries();
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1);
        this.keepSelectedVisible(list.size());
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, list.size() - 1);
            this.keepSelectedVisible(list.size());
            this.openedTicks = 0;
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, list.size() - 1);
            this.keepSelectedVisible(list.size());
            this.openedTicks = 0;
        } else {
            if (scene.keyBack) {
                this.mode = Mode.FASHION_SHOP;
                this.selected = 2;
                this.listScroll = 0;
                this.openedTicks = 0;
                return;
            }
            if (scene.key0) {
                FashionEconomyEntry fashionEconomyEntry = list.get(this.selected);
                this.fashionExchangePlan = FASHION_ACQUISITION_SERVICE.planExchange(scene.session.fashion, fashionEconomyEntry.stableKey);
                if (this.fashionExchangePlan.outcome != FashionAcquisitionService.ExchangeOutcome.READY) {
                    VqsvPanelRuntime.showFashionMessage(scene, VqsvPanelRuntime.fashionExchangeFailureText(this.fashionExchangePlan.outcome));
                    return;
                }
                this.mode = Mode.FASHION_EXCHANGE_CONFIRM;
                this.openedTicks = 0;
                return;
            }
        }
        this.ensureFashionExchangePreview();
        this.wardrobePreviewAnimator.tick();
    }

    private void tickFashionExchangeConfirm(VqsvGameRuntime.Scene scene) {
        if (scene.keyBack) {
            this.mode = Mode.FASHION_EXCHANGE;
            this.openedTicks = 0;
            return;
        }
        if (!scene.key0) {
            return;
        }
        FashionAcquisitionService.ExchangeReceipt exchangeReceipt = FASHION_ACQUISITION_SERVICE.commitExchange(scene.session.fashion, this.fashionExchangePlan);
        if (exchangeReceipt.outcome != FashionAcquisitionService.ExchangeOutcome.EXCHANGED) {
            this.mode = Mode.FASHION_EXCHANGE;
            this.openedTicks = 0;
            VqsvPanelRuntime.showFashionMessage(scene, VqsvPanelRuntime.fashionExchangeFailureText(exchangeReceipt.outcome));
            return;
        }
        this.fashionRevealKey = exchangeReceipt.stableKey;
        this.fashionRevealTier = exchangeReceipt.tierCode;
        this.fashionRevealTitle = "\u0110\u1ed5i trang ph\u1ee5c th\u00e0nh c\u00f4ng";
        this.fashionRevealDetail = "\u0110\u00e3 d\u00f9ng " + exchangeReceipt.fragmentCost + " m\u1ea3nh th\u1eddi trang";
        this.fashionRevealReturnExchange = true;
        this.mode = Mode.FASHION_REVEAL;
        this.wardrobePreviewKey = null;
        this.wardrobePreviewAnimator = null;
        this.openedTicks = 0;
        scene.session.story.trace().add("FASH-I3-I3 exchange reveal key=" + exchangeReceipt.stableKey + " tier=" + exchangeReceipt.tierCode + " cost=" + exchangeReceipt.fragmentCost + " fragments=" + exchangeReceipt.fragmentBefore + "->" + exchangeReceipt.fragmentAfter);
    }

    private void syncFashionPurchaseQuote(VqsvGameRuntime.Scene scene) {
        this.fashionPurchaseQuote = FASHION_ACQUISITION_SERVICE.planPurchase(scene.session.inventory.currency, scene.session.fashion, this.fashionPurchaseQuantity);
    }

    private void ensureFashionExchangePreview() {
        List<FashionEconomyEntry> list = FashionEconomyCatalog.instance().entries();
        if (list.isEmpty()) {
            return;
        }
        FashionEconomyEntry fashionEconomyEntry = list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
        this.ensureWardrobePreview(fashionEconomyEntry.sourceFashion);
    }

    private void ensureEquippedFashionPreview(VqsvGameRuntime.Scene scene) {
        SourceFashionRecord sourceFashionRecord = SourceFashionCatalog.instance().byStableKey(scene.session.fashion.selectedStableKey());
        if (sourceFashionRecord == null) {
            sourceFashionRecord = SourceFashionCatalog.instance().byStableKey("FASH-BASE-NEIL");
        }
        if (sourceFashionRecord != null) {
            this.ensureWardrobePreview(sourceFashionRecord);
        }
    }

    private static void showFashionMessage(VqsvGameRuntime.Scene scene, String string) {
        scene.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
    }

    private static String fashionPurchaseFailureText(FashionAcquisitionService.PurchaseOutcome purchaseOutcome) {
        if (purchaseOutcome == FashionAcquisitionService.PurchaseOutcome.INSUFFICIENT_GOLD) {
            return "Kh\u00f4ng \u0111\u1ee7 kim ti\u1ec1n";
        }
        if (purchaseOutcome == FashionAcquisitionService.PurchaseOutcome.BAG_CAPACITY_EXCEEDED) {
            return "T\u00fai m\u00f9 \u0111\u00e3 \u0111\u1ea7y";
        }
        if (purchaseOutcome == FashionAcquisitionService.PurchaseOutcome.STALE_PLAN) {
            return "D\u1eef li\u1ec7u \u0111\u00e3 thay \u0111\u1ed5i, h\u00e3y x\u00e1c nh\u1eadn l\u1ea1i";
        }
        return "Kh\u00f4ng th\u1ec3 mua t\u00fai m\u00f9";
    }

    private static String fashionOpenFailureText(FashionAcquisitionService.OpenOutcome openOutcome) {
        if (openOutcome == FashionAcquisitionService.OpenOutcome.NO_BAG) {
            return "B\u1ea1n ch\u01b0a c\u00f3 t\u00fai m\u00f9";
        }
        if (openOutcome == FashionAcquisitionService.OpenOutcome.FRAGMENT_CAPACITY_EXCEEDED) {
            return "M\u1ea3nh th\u1eddi trang \u0111\u00e3 \u0111\u1ea7y";
        }
        if (openOutcome == FashionAcquisitionService.OpenOutcome.STALE_PLAN) {
            return "D\u1eef li\u1ec7u \u0111\u00e3 thay \u0111\u1ed5i, h\u00e3y x\u00e1c nh\u1eadn l\u1ea1i";
        }
        return "Kh\u00f4ng th\u1ec3 m\u1edf t\u00fai m\u00f9";
    }

    private static String fashionExchangeFailureText(FashionAcquisitionService.ExchangeOutcome exchangeOutcome) {
        if (exchangeOutcome == FashionAcquisitionService.ExchangeOutcome.ALREADY_OWNED) {
            return "B\u1ea1n \u0111\u00e3 s\u1edf h\u1eefu trang ph\u1ee5c n\u00e0y";
        }
        if (exchangeOutcome == FashionAcquisitionService.ExchangeOutcome.INSUFFICIENT_FRAGMENTS) {
            return "Kh\u00f4ng \u0111\u1ee7 m\u1ea3nh th\u1eddi trang";
        }
        if (exchangeOutcome == FashionAcquisitionService.ExchangeOutcome.STALE_PLAN) {
            return "D\u1eef li\u1ec7u \u0111\u00e3 thay \u0111\u1ed5i, h\u00e3y x\u00e1c nh\u1eadn l\u1ea1i";
        }
        return "Kh\u00f4ng th\u1ec3 \u0111\u1ed5i trang ph\u1ee5c";
    }

    private void renderFashionShop(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvPanelRuntime.renderFashionBackdrop(graphics2D, uiFont, scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm th\u1eddi trang");
        this.renderEquippedFashionPreview(graphics2D, uiFont, scene);
        for (int i = 0; i < FASHION_SHOP_LABELS.length; ++i) {
            this.renderFashionMenuCard(graphics2D, uiFont, scene, i);
        }
        VqsvPanelRuntime.drawFashionOddsCompact(graphics2D, uiFont, 229);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, this.selected == 3 ? "R\u1eddi \u0111i" : "Ch\u1ecdn", 0, 286, 112, true);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "Quay l\u1ea1i", 128, 286, 112, true);
    }

    private void renderEquippedFashionPreview(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        Object object;
        this.ensureEquippedFashionPreview(scene);
        SourceFashionRecord sourceFashionRecord = SourceFashionCatalog.instance().byStableKey(scene.session.fashion.selectedStableKey());
        if (sourceFashionRecord == null) {
            sourceFashionRecord = SourceFashionCatalog.instance().byStableKey("FASH-BASE-NEIL");
        }
        graphics2D.setColor(new Color(863286));
        graphics2D.fillRoundRect(8, 66, 90, 174, 8, 8);
        graphics2D.setColor(new Color(5212563));
        graphics2D.drawRoundRect(8, 66, 89, 173, 8, 8);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "\u0110ANG M\u1eb6C", 16, 75, 74, new Color(10410454));
        graphics2D.setColor(new Color(1391943));
        graphics2D.fillOval(22, 99, 62, 62);
        graphics2D.setColor(new Color(3235429));
        graphics2D.fillOval(26, 190, 54, 7);
        if (this.wardrobePreviewAnimator != null) {
            object = graphics2D.getClip();
            graphics2D.clipRect(11, 91, 84, 108);
            this.wardrobePreviewAnimator.drawAligned(graphics2D, 12, 93, 82, 104, 7, 0);
            graphics2D.setClip((Shape)object);
        }
        if (sourceFashionRecord != null) {
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, VqsvPanelRuntime.fashionDisplayName(sourceFashionRecord), 13, 204, 80, new Color(0xFFFFFF));
            object = sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.CAU_VONG ? "C\u1ea7u V\u1ed3ng" : "Li\u1ec7t H\u1ecfa";
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, (String)object, 11, 221, 84, VqsvPanelRuntime.fashionAccentColor(sourceFashionRecord));
        }
    }

    private void renderFashionMenuCard(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, int n) {
        Color color;
        boolean bl;
        int[] nArray = FASHION_MENU_CARDS[n];
        int n2 = nArray[0];
        int n3 = nArray[1];
        int n4 = nArray[2];
        int n5 = nArray[3];
        boolean bl2 = bl = this.selected == n;
        Color color2 = n == 3 ? new Color(bl ? 2116437 : 1060665) : new Color(bl ? 1790816 : 1060665);
        Color color3 = bl ? new Color(15911010) : new Color(3235177);
        graphics2D.setColor(color2);
        graphics2D.fillRoundRect(n2, n3, n4, n5, 7, 7);
        graphics2D.setColor(color3);
        graphics2D.drawRoundRect(n2, n3, n4 - 1, n5 - 1, 7, 7);
        if (n < 3) {
            VqsvPanelRuntime.drawFashionActionIcon(graphics2D, n, n2 + 7, n3 + 8);
        }
        Color color4 = new Color(15399157);
        Color color5 = color = bl ? new Color(16768131) : new Color(10208709);
        if (n == 0) {
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "Mua t\u00fai m\u00f9", n2 + 43, n3 + 8, n4 - 47, color4);
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "500 K / t\u00fai", n2 + 43, n3 + 25, n4 - 47, color);
        } else if (n == 1) {
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "M\u1edf t\u00fai", n2 + 43, n3 + 8, n4 - 47, color4);
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "Hi\u1ec7n c\u00f3 " + scene.session.fashion.economy().blindBagCount(), n2 + 43, n3 + 25, n4 - 47, color);
        } else if (n == 2) {
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "\u0110\u1ed5i m\u1ea3nh", n2 + 43, n3 + 8, n4 - 47, color4);
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, scene.session.fashion.economy().fragmentCount() + " m\u1ea3nh \u2022 35 m\u1eabu", n2 + 43, n3 + 25, n4 - 47, color);
        } else {
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "R\u1eddi c\u1eeda h\u00e0ng", n2 + 8, n3 + 7, n4 - 16, color4);
        }
    }

    private static void drawFashionActionIcon(Graphics2D graphics2D, int n, int n2, int n3) {
        String string = n < 2 ? "FASH-UI-ICON-BLIND-BAG" : "FASH-UI-ICON-FASHION";
        VqsvPanelRuntime.drawFashionUiImage(graphics2D, string, n2, n3, 32, 32);
    }

    private void renderFashionBuyConfirm(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        this.renderFashionShop(graphics2D, uiFont, scene);
        VqsvPanelRuntime.renderFashionConfirmCard(graphics2D, uiFont, "Mua t\u00fai m\u00f9");
        VqsvPanelRuntime.drawFashionUiImage(graphics2D, "FASH-UI-ICON-BLIND-BAG", 104, 98, 32, 32);
        int n = this.fashionPurchaseQuantity * 500;
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, this.fashionPurchaseQuantity + " t\u00fai", 42, 132, 72, new Color(15201778));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "= " + n + " K", 116, 132, 82, new Color(16768131));
        graphics2D.setColor(new Color(3113616));
        graphics2D.fillRoundRect(48, 151, 48, 32, 8, 8);
        graphics2D.fillRoundRect(144, 151, 48, 32, 8, 8);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "-", 50, 159, 44, new Color(0xFFFFFF));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "+", 146, 159, 44, new Color(0xFFFFFF));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, String.valueOf(this.fashionPurchaseQuantity), 99, 159, 42, new Color(0xFFFFFF));
        VqsvPanelRuntime.drawFashionConfirmAction(graphics2D, uiFont, "Mua ngay", true);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "Mua", 0, 286, 112, true);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "H\u1ee7y", 128, 286, 112, true);
    }

    private void renderFashionOpenConfirm(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        this.renderFashionShop(graphics2D, uiFont, scene);
        VqsvPanelRuntime.renderFashionConfirmCard(graphics2D, uiFont, "M\u1edf t\u00fai m\u00f9?");
        VqsvPanelRuntime.drawFashionUiImage(graphics2D, "FASH-UI-ICON-BLIND-BAG", 104, 99, 32, 32);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "S\u1ebd ti\u00eau hao 1 t\u00fai m\u00f9", 42, 139, 156, new Color(15201778));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "Hi\u1ec7n c\u00f3: " + scene.session.fashion.economy().blindBagCount(), 42, 158, 156, new Color(8315553));
        VqsvPanelRuntime.drawFashionConfirmAction(graphics2D, uiFont, "M\u1edf 1 t\u00fai", true);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "M\u1edf t\u00fai", 0, 286, 112, true);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "H\u1ee7y", 128, 286, 112, true);
    }

    private void renderFashionReveal(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        SourceFashionRecord sourceFashionRecord = SourceFashionCatalog.instance().byStableKey(this.fashionRevealKey);
        if (this.fashionRevealAnimationActive()) {
            VqsvPanelRuntime.renderFashionBackdrop(graphics2D, uiFont, scene, "M\u1edf t\u00fai m\u00f9");
            BufferedImage bufferedImage = FashionUiAssetCatalog.instance().frame("FASH-UI-ANIM-BLIND-BAG-OPEN", VqsvPanelRuntime.fashionRevealFrameIndex(this.openedTicks));
            if (bufferedImage != null) {
                graphics2D.drawImage((Image)bufferedImage, 56, 72, null);
            }
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "\u0110ang m\u1edf...", 32, 218, 176, new Color(16768131));
            VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "B\u1ecf qua", 0, 286, 240, true);
            return;
        }
        VqsvPanelRuntime.renderFashionBackdrop(graphics2D, uiFont, scene, this.fashionRevealTitle);
        if (sourceFashionRecord != null) {
            this.ensureWardrobePreview(sourceFashionRecord);
            Color color = VqsvPanelRuntime.fashionTierColor(this.fashionRevealTier);
            graphics2D.setColor(new Color(863286));
            graphics2D.fillRoundRect(42, 66, 156, 156, 12, 12);
            graphics2D.setColor(color);
            graphics2D.drawRoundRect(42, 66, 155, 155, 12, 12);
            graphics2D.setColor(new Color(1391943));
            graphics2D.fillOval(78, 84, 84, 84);
            graphics2D.setColor(new Color(3235429));
            graphics2D.fillOval(84, 190, 72, 12);
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(46, 70, 148, 138);
            this.wardrobePreviewAnimator.drawAligned(graphics2D, 50, 72, 140, 132, 7, 0);
            graphics2D.setClip(shape);
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, VqsvPanelRuntime.fashionDisplayName(sourceFashionRecord), 48, 226, 144, new Color(0xFFFFFF));
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, VqsvPanelRuntime.fashionTierLabel(this.fashionRevealTier), 48, 247, 144, color);
        }
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, this.fashionRevealDetail, 16, 268, 208, new Color(12445911));
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "Ti\u1ebfp t\u1ee5c", 0, 286, 240, true);
    }

    private void renderFashionExchange(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        List<FashionEconomyEntry> list = FashionEconomyCatalog.instance().entries();
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1);
        this.keepSelectedVisible(list.size());
        FashionEconomyEntry fashionEconomyEntry = list.get(this.selected);
        this.ensureWardrobePreview(fashionEconomyEntry.sourceFashion);
        VqsvPanelRuntime.renderFashionBackdrop(graphics2D, uiFont, scene, "\u0110\u1ed5i m\u1ea3nh th\u1eddi trang");
        int n2 = this.visibleListStart(list.size());
        for (int i = 0; i < 5 && (n = n2 + i) < list.size(); ++i) {
            FashionEconomyEntry fashionEconomyEntry2 = list.get(n);
            int n3 = 64 + i * 36;
            boolean bl = n == this.selected;
            boolean bl2 = scene.session.fashion.isOwned(fashionEconomyEntry2.stableKey);
            graphics2D.setColor(new Color(bl ? 1790816 : 1060665));
            graphics2D.fillRoundRect(8, n3, 112, 33, 5, 5);
            graphics2D.setColor(bl ? new Color(15911010) : new Color(3235177));
            graphics2D.drawRoundRect(8, n3, 111, 32, 5, 5);
            graphics2D.setColor(VqsvPanelRuntime.fashionTierColor(fashionEconomyEntry2.tier.code));
            graphics2D.fillRect(11, n3 + 4, 3, 25);
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, VqsvPanelRuntime.fashionDisplayName(fashionEconomyEntry2.sourceFashion), 12, n3 + 5, 104, new Color(15399157));
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, (String)(bl2 ? "\u0110\u00e3 c\u00f3" : fashionEconomyEntry2.tier.exchangeFragments + " m\u1ea3nh"), 12, n3 + 18, 104, new Color(bl2 ? 8315553 : 16768131));
        }
        this.drawFashionExchangeScrollbar(graphics2D, list.size());
        graphics2D.setColor(new Color(863286));
        graphics2D.fillRoundRect(128, 64, 104, 154, 8, 8);
        graphics2D.setColor(VqsvPanelRuntime.fashionTierColor(fashionEconomyEntry.tier.code));
        graphics2D.drawRoundRect(128, 64, 103, 153, 8, 8);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, VqsvPanelRuntime.fashionDisplayName(fashionEconomyEntry.sourceFashion), 134, 73, 92, new Color(0xFFFFFF));
        graphics2D.setColor(new Color(1391943));
        graphics2D.fillOval(146, 89, 68, 68);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(132, 82, 96, 128);
        this.wardrobePreviewAnimator.drawAligned(graphics2D, 134, 84, 92, 122, 7, 0);
        graphics2D.setClip(shape);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, VqsvPanelRuntime.fashionTierLabel(fashionEconomyEntry.tier.code), 134, 197, 92, VqsvPanelRuntime.fashionTierColor(fashionEconomyEntry.tier.code));
        n = !scene.session.fashion.isOwned(fashionEconomyEntry.stableKey) ? 1 : 0;
        graphics2D.setColor(new Color(n != 0 ? 1790816 : 2506308));
        graphics2D.fillRoundRect(128, 226, 104, 30, 6, 6);
        graphics2D.setColor(new Color(n != 0 ? 15911010 : 7439497));
        graphics2D.drawRoundRect(128, 226, 103, 29, 6, 6);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, (String)(n != 0 ? "\u0110\u1ed5i " + fashionEconomyEntry.tier.exchangeFragments + " m\u1ea3nh" : "\u0110\u00e3 s\u1edf h\u1eefu"), 132, 234, 96, new Color(n != 0 ? 0xFFFFFF : 10135208));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "M\u1ea3nh: " + scene.session.fashion.economy().fragmentCount(), 128, 262, 104, new Color(12445911));
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "Ch\u1ecdn \u0111\u1ed5i", 0, 286, 112, !scene.session.fashion.isOwned(fashionEconomyEntry.stableKey));
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "Quay l\u1ea1i", 128, 286, 112, true);
    }

    private void renderFashionExchangeConfirm(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        this.renderFashionExchange(graphics2D, uiFont, scene);
        VqsvPanelRuntime.renderFashionConfirmCard(graphics2D, uiFont, "X\u00e1c nh\u1eadn \u0111\u1ed5i");
        SourceFashionRecord sourceFashionRecord = this.fashionExchangePlan == null ? null : SourceFashionCatalog.instance().byStableKey(this.fashionExchangePlan.stableKey);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, sourceFashionRecord == null ? "Trang ph\u1ee5c" : VqsvPanelRuntime.fashionDisplayName(sourceFashionRecord), 42, 108, 156, new Color(15201778));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "Chi ph\u00ed: " + (this.fashionExchangePlan == null ? 0 : this.fashionExchangePlan.fragmentCost) + " m\u1ea3nh", 42, 136, 156, new Color(9067008));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "M\u1ea3nh c\u00f2n l\u1ea1i: " + (this.fashionExchangePlan == null ? 0 : this.fashionExchangePlan.fragmentAfter), 42, 164, 156, new Color(8315553));
        VqsvPanelRuntime.drawFashionConfirmAction(graphics2D, uiFont, "\u0110\u1ed5i trang ph\u1ee5c", true);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "\u0110\u1ed5i", 0, 286, 112, true);
        VqsvPanelRuntime.drawFashionSoftkey(graphics2D, uiFont, "H\u1ee7y", 128, 286, 112, true);
    }

    private static void renderFashionBackdrop(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene, String string) {
        graphics2D.setPaint(new GradientPaint(0.0f, 0.0f, new Color(466730), 0.0f, 320.0f, new Color(1461335)));
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setColor(new Color(934222));
        graphics2D.fillRect(0, 0, 240, 32);
        graphics2D.setColor(new Color(6726312));
        graphics2D.drawLine(0, 32, 240, 32);
        VqsvPanelRuntime.drawFashionUiImage(graphics2D, "FASH-UI-ICON-FASHION", 7, 4, 24, 24);
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, string, 38, 10, 194, new Color(0xFFFFFF));
        graphics2D.setColor(new Color(665393));
        graphics2D.fillRoundRect(8, 37, 224, 22, 6, 6);
        graphics2D.setColor(new Color(3235177));
        graphics2D.drawRoundRect(8, 37, 223, 21, 6, 6);
        VqsvPanelRuntime.drawFashionWalletChip(graphics2D, uiFont, "K", scene.session.inventory.currency.money, null, 9, 38, 69);
        VqsvPanelRuntime.drawFashionWalletChip(graphics2D, uiFont, "", scene.session.fashion.economy().blindBagCount(), "FASH-UI-ICON-BLIND-BAG", 84, 38, 69);
        VqsvPanelRuntime.drawFashionWalletChip(graphics2D, uiFont, "M\u1ea3nh", scene.session.fashion.economy().fragmentCount(), null, 159, 38, 69);
        graphics2D.setColor(new Color(3235177));
        graphics2D.drawLine(81, 41, 81, 55);
        graphics2D.drawLine(156, 41, 156, 55);
    }

    private static void drawFashionWalletChip(Graphics2D graphics2D, UiFont uiFont, String string, int n, String string2, int n2, int n3, int n4) {
        if (string2 != null) {
            VqsvPanelRuntime.drawFashionUiImage(graphics2D, string2, n2 + 5, n3 + 2, 18, 18);
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, String.valueOf(n), n2 + 25, n3 + 5, n4 - 27, new Color(15399157));
            return;
        }
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string + " " + n, n2 + 3, n3 + 5, n4 - 6, new Color(15399157));
    }

    private static void drawFashionUiImage(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4) {
        BufferedImage bufferedImage = FashionUiAssetCatalog.instance().image(string);
        if (bufferedImage != null) {
            graphics2D.drawImage(bufferedImage, n, n2, n3, n4, null);
        }
    }

    private static void drawFashionSourceTexture(Graphics2D graphics2D, SpriteAnimator spriteAnimator, int n, int n2, int n3, int n4, int n5) {
        int[] nArray = spriteAnimator.cellBounds(n);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0 || n4 <= 0 || n5 <= 0) {
            return;
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n2, n3, n4, n5);
        for (int i = n3; i < n3 + n5; i += nArray[3]) {
            for (int j = n2; j < n2 + n4; j += nArray[2]) {
                spriteAnimator.drawCell(graphics2D, n, j - nArray[0], i - nArray[1], 0);
            }
        }
        graphics2D.setClip(shape);
    }

    private static void drawFashionSourceCellCentered(Graphics2D graphics2D, SpriteAnimator spriteAnimator, int n, int n2, int n3, int n4, int n5) {
        int[] nArray = spriteAnimator.cellBounds(n);
        if (nArray == null) {
            return;
        }
        int n6 = n2 + (n4 - nArray[2]) / 2 - nArray[0];
        int n7 = n3 + (n5 - nArray[3]) / 2 - nArray[1];
        spriteAnimator.drawCell(graphics2D, n, n6, n7, 0);
    }

    private static void renderFashionConfirmCard(Graphics2D graphics2D, UiFont uiFont, String string) {
        graphics2D.setColor(new Color(0, 0, 0, 150));
        graphics2D.fillRect(0, 58, 240, 222);
        graphics2D.setColor(new Color(863286));
        graphics2D.fillRoundRect(24, 70, 192, 168, 10, 10);
        graphics2D.setColor(new Color(15911010));
        graphics2D.drawRoundRect(24, 70, 191, 167, 10, 10);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string, 34, 80, 172, new Color(0xFFFFFF));
        graphics2D.setColor(new Color(3235177));
        graphics2D.drawLine(38, 94, 202, 94);
    }

    private static void drawFashionConfirmAction(Graphics2D graphics2D, UiFont uiFont, String string, boolean bl) {
        graphics2D.setColor(new Color(bl ? 1790816 : 2506308));
        graphics2D.fillRoundRect(42, 196, 156, 32, 7, 7);
        graphics2D.setColor(new Color(bl ? 8376527 : 7439497));
        graphics2D.drawRoundRect(42, 196, 155, 31, 7, 7);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string, 46, 204, 148, new Color(bl ? 0xFFFFFF : 10135208));
    }

    private static void drawFashionOddsCompact(Graphics2D graphics2D, UiFont uiFont, int n) {
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "T\u1ef6 L\u1ec6", 106, n - 11, 126, new Color(7316904));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "55% \u2022 27% \u2022 14% \u2022 4%", 104, n, 128, new Color(10208709));
    }

    private static void drawFashionOdds(Graphics2D graphics2D, UiFont uiFont, int n) {
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "T\u1ef7 l\u1ec7: Ph\u1ed5 th\u00f4ng 55%  |  Hi\u1ebfm 27%", 8, n, 224, new Color(12445911));
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "S\u1eed thi 14%  |  Huy\u1ec1n tho\u1ea1i 4%", 8, n + 15, 224, new Color(16767083));
    }

    private static Color fashionTierColor(String string) {
        if ("LEGENDARY".equals(string)) {
            return new Color(16752412);
        }
        if ("EPIC".equals(string)) {
            return new Color(12019924);
        }
        if ("RARE".equals(string)) {
            return new Color(4166102);
        }
        return new Color(5018976);
    }

    private static String fashionTierLabel(String string) {
        if ("LEGENDARY".equals(string)) {
            return "Huy\u1ec1n tho\u1ea1i";
        }
        if ("EPIC".equals(string)) {
            return "S\u1eed thi";
        }
        if ("RARE".equals(string)) {
            return "Hi\u1ebfm";
        }
        return "Ph\u1ed5 th\u00f4ng";
    }

    private static int fashionTierItemCell(String string) {
        if ("LEGENDARY".equals(string)) {
            return 18;
        }
        if ("EPIC".equals(string)) {
            return 16;
        }
        if ("RARE".equals(string)) {
            return 21;
        }
        return 20;
    }

    private void drawFashionExchangeScrollbar(Graphics2D graphics2D, int n) {
        int n2 = 180;
        graphics2D.setColor(new Color(3235177));
        graphics2D.fillRoundRect(121, 64, 4, n2, 4, 4);
        int n3 = UiScrollbarMath.thumbHeight(n2, n, 5, 8);
        int n4 = UiScrollbarMath.thumbY(64, n2, n3, n, 5, this.listScroll);
        graphics2D.setColor(new Color(16767083));
        graphics2D.fillRoundRect(121, n4, 4, n3, 4, 4);
    }

    private void tickWardrobe(VqsvGameRuntime.Scene scene) {
        SourceFashionRecord sourceFashionRecord;
        List<SourceFashionRecord> list = SourceFashionCatalog.instance().records();
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1);
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, list.size() - 1);
            this.keepSelectedVisible(list.size());
            this.openedTicks = 0;
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, list.size() - 1);
            this.keepSelectedVisible(list.size());
            this.openedTicks = 0;
        } else if (scene.key0) {
            sourceFashionRecord = list.get(this.selected);
            if (scene.session.fashion.equip(sourceFashionRecord.stableKey)) {
                VqsvPlayerAppearanceRuntime.applyEffectiveAppearance(scene, "wardrobe-equip");
                scene.session.story.trace().add("FASH-I2 wardrobe equipped key=" + sourceFashionRecord.stableKey);
            } else {
                scene.session.story.trace().add("FASH-I2 wardrobe equip blocked unowned key=" + sourceFashionRecord.stableKey);
            }
        } else if (scene.keyBack) {
            this.mode = Mode.GAMEMENU;
            this.selected = 6;
            this.resetGameMenuViewport();
            this.wardrobePreviewKey = null;
            this.wardrobePreviewAnimator = null;
            this.openedTicks = 0;
            scene.session.story.trace().add("FASH-I2 wardrobe close -> gamemenu");
            return;
        }
        sourceFashionRecord = list.get(this.selected);
        this.ensureWardrobePreview(sourceFashionRecord);
        this.wardrobePreviewAnimator.tick();
    }

    private void renderWardrobe(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        int n2;
        List<SourceFashionRecord> list = SourceFashionCatalog.instance().records();
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1);
        this.keepSelectedVisible(list.size());
        SourceFashionRecord sourceFashionRecord = list.get(this.selected);
        this.ensureWardrobePreview(sourceFashionRecord);
        graphics2D.setColor(new Color(1062982));
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setColor(new Color(12445911));
        graphics2D.fillRoundRect(3, 3, 234, 28, 8, 8);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "T\u1ee7 th\u1eddi trang", 8, 11, 174, new Color(1527657));
        graphics2D.setColor(new Color(3113616));
        graphics2D.fillRoundRect(194, 8, 35, 18, 9, 9);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, scene.session.fashion.ownedCount() + "/" + list.size(), 196, 12, 31, new Color(0xFFFFFF));
        int n3 = this.visibleListStart(list.size());
        for (int i = 0; i < 5 && (n2 = n3 + i) < list.size(); ++i) {
            SourceFashionRecord sourceFashionRecord2 = list.get(n2);
            n = 38 + i * 38;
            boolean bl = n2 == this.selected;
            graphics2D.setColor(new Color(bl ? 16767083 : 12049638));
            graphics2D.fillRoundRect(6, n, 112, 35, 7, 7);
            graphics2D.setColor(new Color(bl ? 16742912 : 4618117));
            graphics2D.drawRoundRect(6, n, 111, 34, 7, 7);
            graphics2D.setColor(VqsvPanelRuntime.fashionAccentColor(sourceFashionRecord2));
            graphics2D.fillRoundRect(8, n + 3, 4, 29, 4, 4);
            graphics2D.setColor(new Color(bl ? 16773306 : 15267827));
            graphics2D.fillRoundRect(14, n + 4, 28, 28, 6, 6);
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(15, n + 5, 26, 26);
            this.wardrobeThumbnailAnimator(sourceFashionRecord2).drawAligned(graphics2D, 15, n + 5, 26, 26, 4, 0);
            graphics2D.setClip(shape);
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, VqsvPanelRuntime.fashionDisplayName(sourceFashionRecord2), 46, n + 5, 68, new Color(1527657));
            String string = sourceFashionRecord2.stableKey.equals(scene.session.fashion.selectedStableKey()) ? "\u0110ang d\u00f9ng" : (scene.session.fashion.isOwned(sourceFashionRecord2.stableKey) ? "\u0110\u00e3 c\u00f3" : "Ch\u01b0a m\u1edf");
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, string, 46, n + 19, 68, new Color(scene.session.fashion.isOwned(sourceFashionRecord2.stableKey) ? 2582586 : 9059131));
        }
        this.drawWardrobeScrollbar(graphics2D, list.size());
        graphics2D.setColor(new Color(15267827));
        graphics2D.fillRoundRect(130, 38, 104, 145, 10, 10);
        graphics2D.setColor(new Color(14020329));
        graphics2D.fillOval(148, 58, 68, 68);
        graphics2D.setColor(new Color(9616821));
        graphics2D.fillOval(153, 162, 58, 10);
        graphics2D.setColor(VqsvPanelRuntime.fashionAccentColor(sourceFashionRecord));
        graphics2D.drawRoundRect(130, 38, 103, 144, 10, 10);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(132, 40, 100, 141);
        this.wardrobePreviewAnimator.drawAligned(graphics2D, 134, 42, 96, 132, 7, 0);
        graphics2D.setClip(shape);
        graphics2D.setColor(new Color(12445911));
        graphics2D.fillRoundRect(130, 188, 104, 90, 8, 8);
        graphics2D.setColor(VqsvPanelRuntime.fashionAccentColor(sourceFashionRecord));
        graphics2D.fillRoundRect(130, 188, 4, 90, 4, 4);
        List<String> list2 = VqsvPanelRuntime.wardrobePresentationLines(sourceFashionRecord, scene.session.fashion.selectedStableKey(), scene.session.fashion.isOwned(sourceFashionRecord.stableKey), scene.session.progression.ride.activeIndex >= 0);
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, list2.get(0), 138, 196, 90, new Color(1527657));
        boolean bl = scene.session.fashion.isOwned(sourceFashionRecord.stableKey);
        n = sourceFashionRecord.stableKey.equals(scene.session.fashion.selectedStableKey()) ? 1 : 0;
        graphics2D.setColor(new Color(n != 0 ? 3113616 : (bl ? 5018976 : 8095113)));
        graphics2D.fillRoundRect(138, 216, 88, 20, 10, 10);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, list2.get(1), 140, 221, 84, new Color(0xFFFFFF));
        if (list2.size() > 2) {
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, list2.get(2), 137, 251, 90, new Color(9067008));
        }
        String string = sourceFashionRecord.stableKey.equals(scene.session.fashion.selectedStableKey()) ? "\u0110ang mang" : (scene.session.fashion.isOwned(sourceFashionRecord.stableKey) ? "Mang" : "Ch\u01b0a s\u1edf h\u1eefu");
        VqsvPanelRuntime.drawWardrobeSoftkey(graphics2D, uiFont, string, 0, 286, 112, scene.session.fashion.isOwned(sourceFashionRecord.stableKey));
        VqsvPanelRuntime.drawWardrobeSoftkey(graphics2D, uiFont, "Quay l\u1ea1i", 128, 286, 112, true);
    }

    private void ensureWardrobePreview(SourceFashionRecord sourceFashionRecord) {
        if (sourceFashionRecord.stableKey.equals(this.wardrobePreviewKey) && this.wardrobePreviewAnimator != null) {
            return;
        }
        this.wardrobePreviewKey = sourceFashionRecord.stableKey;
        this.wardrobePreviewAnimator = SpriteAnimator.loadFashion(sourceFashionRecord);
        this.wardrobePreviewAnimator.setState(sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.CAU_VONG ? 3 : 0);
    }

    private SpriteAnimator wardrobeThumbnailAnimator(SourceFashionRecord sourceFashionRecord) {
        SpriteAnimator spriteAnimator = this.wardrobeThumbnailAnimators.get(sourceFashionRecord.stableKey);
        if (spriteAnimator != null) {
            return spriteAnimator;
        }
        spriteAnimator = SpriteAnimator.loadFashion(sourceFashionRecord);
        spriteAnimator.setState(sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.CAU_VONG ? 3 : 0);
        this.wardrobeThumbnailAnimators.put(sourceFashionRecord.stableKey, spriteAnimator);
        return spriteAnimator;
    }

    private void drawWardrobeScrollbar(Graphics2D graphics2D, int n) {
        int n2 = 190;
        graphics2D.setColor(new Color(3235177));
        graphics2D.fillRoundRect(120, 38, 6, n2, 4, 4);
        int n3 = UiScrollbarMath.thumbHeight(n2, n, 5, 8);
        int n4 = UiScrollbarMath.thumbY(38, n2, n3, n, 5, this.listScroll);
        graphics2D.setColor(new Color(16767083));
        graphics2D.fillRoundRect(120, n4, 6, n3, 4, 4);
    }

    private static void drawWardrobeSoftkey(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, boolean bl) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvPanelRuntime.drawFashionSourceTexture(graphics2D, spriteAnimator, 28, n + 2, n2, n3 - 4, 28);
        if (!bl) {
            graphics2D.setColor(new Color(69, 85, 89, 190));
            graphics2D.fillRect(n + 2, n2, n3 - 4, 28);
        }
        graphics2D.setColor(new Color(bl ? 15911010 : 7439497));
        graphics2D.drawRect(n + 2, n2, n3 - 5, 27);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string, n + 4, n2 + 8, n3 - 8, new Color(bl ? 0xFFFFFF : 0xC2CACC));
    }

    private static void drawFashionSoftkey(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, boolean bl) {
        graphics2D.setColor(new Color(bl ? 1195079 : 2504765));
        graphics2D.fillRect(n + 2, n2, n3 - 4, 28);
        graphics2D.setColor(new Color(bl ? 6266276 : 5400170));
        graphics2D.drawRect(n + 2, n2, n3 - 5, 27);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string, n + 4, n2 + 8, n3 - 8, new Color(bl ? 0xFFFFFF : 9280414));
    }

    private static int wardrobeRowAt(int n, int n2) {
        if (n < 6 || n >= 118 || n2 < 38 || n2 >= 228) {
            return -1;
        }
        return (n2 - 38) / 38;
    }

    private static int fashionMenuRowAt(int n, int n2) {
        for (int i = 0; i < FASHION_MENU_CARDS.length; ++i) {
            int[] nArray = FASHION_MENU_CARDS[i];
            if (n < nArray[0] || n >= nArray[0] + nArray[2] || n2 < nArray[1] || n2 >= nArray[1] + nArray[3]) continue;
            return i;
        }
        return -1;
    }

    private static int fashionExchangeRowAt(int n, int n2) {
        if (n < 8 || n >= 120 || n2 < 64 || n2 >= 244) {
            return -1;
        }
        int n3 = (n2 - 64) / 36;
        int n4 = 64 + n3 * 36;
        return n2 < n4 + 36 - 3 ? n3 : -1;
    }

    private static boolean fashionQuantityLeftHit(int n, int n2) {
        return n >= 48 && n < 96 && n2 >= 151 && n2 < 183;
    }

    private static boolean fashionQuantityRightHit(int n, int n2) {
        return n >= 144 && n < 192 && n2 >= 151 && n2 < 183;
    }

    private static boolean fashionConfirmActionHit(int n, int n2) {
        return n >= 42 && n < 198 && n2 >= 196 && n2 < 228;
    }

    private static boolean fashionExchangeActionHit(int n, int n2) {
        return n >= 128 && n < 232 && n2 >= 226 && n2 < 256;
    }

    private static int wardrobeSelectedIndex(VqsvGameRuntime.Scene scene) {
        List<SourceFashionRecord> list = SourceFashionCatalog.instance().records();
        for (int i = 0; i < list.size(); ++i) {
            if (!list.get((int)i).stableKey.equals(scene.session.fashion.selectedStableKey())) continue;
            return i;
        }
        return 0;
    }

    private static String fashionDisplayName(SourceFashionRecord sourceFashionRecord) {
        if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.BASE) {
            return "Neil m\u1eb7c \u0111\u1ecbnh";
        }
        int n = 0;
        for (SourceFashionRecord sourceFashionRecord2 : SourceFashionCatalog.instance().records()) {
            if (sourceFashionRecord2.sourceKind == sourceFashionRecord.sourceKind) {
                ++n;
            }
            if (!sourceFashionRecord2.stableKey.equals(sourceFashionRecord.stableKey)) continue;
            break;
        }
        String string = sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.LIET_HOA ? "Li\u1ec7t H\u1ecfa" : "C\u1ea7u V\u1ed3ng";
        return String.format("%s %02d", string, n);
    }

    private static List<String> wardrobePresentationLines(SourceFashionRecord sourceFashionRecord, String string, boolean bl, boolean bl2) {
        String string2;
        String string3 = sourceFashionRecord.stableKey.equals(string) ? "\u0110ang s\u1eed d\u1ee5ng" : (string2 = bl ? "\u0110\u00e3 s\u1edf h\u1eefu" : "Ch\u01b0a m\u1edf kh\u00f3a");
        if (bl2) {
            return List.of((Object)VqsvPanelRuntime.fashionDisplayName(sourceFashionRecord), (Object)string2, (Object)"Khi c\u01b0\u1ee1i d\u00f9ng Neil");
        }
        return List.of((Object)VqsvPanelRuntime.fashionDisplayName(sourceFashionRecord), (Object)string2);
    }

    private static Color fashionAccentColor(SourceFashionRecord sourceFashionRecord) {
        if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.BASE) {
            return new Color(5023338);
        }
        if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.LIET_HOA) {
            return new Color(15303211);
        }
        return new Color(3768255);
    }

    private void renderRide(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("ride.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        SpriteAnimator spriteAnimator2 = SpriteAnimator.load(260);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 2);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 3);
        for (int i = 0; i < 4; ++i) {
            boolean bl = VqsvPanelRuntime.sourceRideUnlocked(scene, i);
            boolean bl2 = VqsvPanelRuntime.sourceRideUsable(scene, i);
            int n = bl ? (i == this.rideSelected ? i : i + 8) : i + 4;
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator2, graphics2D, n, vqsvUiLayout.x(i + 4, 32 + i * 44), vqsvUiLayout.y(i + 4, 270));
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, i + 8, i == this.rideSelected && bl ? RIDE_LABELS[i] : "", 0, vqsvUiLayout.w(i + 8, 44), VqsvPanelRuntime.color(vqsvUiLayout.widget(i + 8), 1862801));
            if (!bl || bl2) continue;
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, 131, vqsvUiLayout.x(i + 16, 45 + i * 44), vqsvUiLayout.y(i + 16, 298));
        }
        VqsvPanelRuntime.drawRideCloseButton(graphics2D);
    }

    private static void drawRideCloseButton(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(1060669));
        graphics2D.fillRoundRect(6, 6, 22, 22, 7, 7);
        graphics2D.setColor(new Color(16044907));
        graphics2D.drawRoundRect(6, 6, 22, 22, 7, 7);
        graphics2D.setColor(Color.WHITE);
        int n = 6;
        int n2 = 28 - n;
        int n3 = 28 - n;
        graphics2D.drawLine(6 + n, 6 + n, n2, n3);
        graphics2D.drawLine(n2, 6 + n, 6 + n, n3);
    }

    static boolean rideCloseHit(int n, int n2) {
        return n >= 6 && n <= 28 && n2 >= 6 && n2 <= 28;
    }

    private void renderGameSystem(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("gamesystem.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawSystemFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        this.drawRows(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, SYSTEM_ROW_WIDGETS, SYSTEM_LABELS);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 2, vqsvUiLayout.text(2, "He thong menu"), VqsvPanelRuntime.color(vqsvUiLayout.widget(2), 13631758));
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 10, vqsvUiLayout.text(10, "Xac dinh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 11, vqsvUiLayout.text(11, "Quay lai"), 0xFFFFFF);
    }

    private void renderHelp(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("help1.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        SpriteAnimator spriteAnimator2 = SpriteAnimator.load(325);
        this.drawHelpFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 5, "Tr\u1ee3 gi\u00fap", VqsvPanelRuntime.color(vqsvUiLayout.widget(5), 13631758));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 6, vqsvUiLayout.text(6, "Quay lai"), VqsvPanelRuntime.color(vqsvUiLayout.widget(6), 0xFFFFFF));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 39, this.helpPage + 1 + "/3", VqsvPanelRuntime.color(vqsvUiLayout.widget(39), 1862801));
        this.drawHelpPageArrows(graphics2D, uiFont, vqsvUiLayout, spriteAnimator);
        if (this.helpPage == 0) {
            VqsvPanelRuntime.drawMultilineText(graphics2D, uiFont, vqsvUiLayout, 8, "Nh\u1ea5n n\u00fat 2, 4, 6, 8 \u0111\u1ec3 di chuy\u1ec3n#nN\u00fat 5: c\u00f4ng k\u00edch, \u0111\u1ed1i tho\u1ea1i, x\u00e1c nh\u1eadn#nN\u00fat 1: Xem nhi\u1ec7m v\u1ee5#nN\u00fat 9: l\u1ef1a ch\u1ecdn s\u1ee7ng v\u1eadt c\u01b0\u1ee1i#nN\u00fat 0: Xem b\u1ea3n \u0111\u1ed3#nN\u00fat m\u1ec1m tr\u00e1i: menu h\u1ec7 th\u1ed1ng#nN\u00fat m\u1ec1m ph\u1ea3i: menu tr\u00f2 ch\u01a1i", VqsvPanelRuntime.color(vqsvUiLayout.widget(8), 1862801));
            return;
        }
        for (int i = 0; i < 14; ++i) {
            int n = (this.helpPage - 1) * 14 + i;
            int n2 = 9 + (i << 1);
            int n3 = n2 + 1;
            if (n >= 26) continue;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n2);
            if (uiWidget != null) {
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator2, graphics2D, n + 1, uiWidget.x, uiWidget.y);
            }
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, n3, VqsvPanelRuntime.helpEffectText(n), 0, 44, VqsvPanelRuntime.color(vqsvUiLayout.widget(n3), 1862801));
        }
    }

    private void drawHelpPageArrows(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        if (this.helpPage > 0) {
            VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 37);
        }
        if (this.helpPage < 2) {
            VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 38);
        }
    }

    private void renderSettings(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("help.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawHelpFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 7);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 5, "T\u00f9y ch\u1ecdn", VqsvPanelRuntime.color(vqsvUiLayout.widget(5), 13631758));
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 7, scene.session.runtime.speedX2 ? "x2: B\u1eadt" : "x2: T\u1eaftt", 0, 52, VqsvPanelRuntime.color(vqsvUiLayout.widget(7), 0xFFFFFF));
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 9, vqsvUiLayout.text(9, "Am luong"), 0, 42, VqsvPanelRuntime.color(vqsvUiLayout.widget(9), 1862801));
        for (int i = 10; i <= 12; ++i) {
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(i);
            if (uiWidget == null) continue;
            int n = i - 9;
            int n2 = n <= this.settingsLevel ? 16775068 : 8235140;
            graphics2D.setColor(new Color(n2 & 0xFFFFFF));
            graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(5, uiWidget.w), 12);
            graphics2D.setColor(new Color(3232363));
            graphics2D.drawRect(uiWidget.x, uiWidget.y, Math.max(5, uiWidget.w), 12);
        }
        VqsvPanelRuntime.drawSettingsSpeedCheckbox(graphics2D, uiFont, scene.session.runtime.speedX2);
    }

    private static void drawSettingsSpeedCheckbox(Graphics2D graphics2D, UiFont uiFont, boolean bl) {
        int n = 88;
        int n2 = 184;
        graphics2D.setColor(new Color(14219263));
        graphics2D.fillRect(n - 4, n2 - 5, 74, 20);
        graphics2D.setColor(new Color(3232363));
        graphics2D.drawRect(n - 4, n2 - 5, 74, 20);
        graphics2D.setColor(new Color(bl ? 13631758 : 1862801));
        graphics2D.drawRect(n, n2, 10, 10);
        if (bl) {
            graphics2D.drawLine(n + 2, n2 + 5, n + 4, n2 + 8);
            graphics2D.drawLine(n + 4, n2 + 8, n + 9, n2 + 2);
        }
        String string = "Speed x2";
        uiFont.drawTaggedLine(graphics2D, string, n + 16, n2 + 1, string.length(), bl ? 13631758 : 1862801);
    }

    private void renderOptionConfirm(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("option.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawOptionRow(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 0, 10, 12, 8, "C\u00f3");
        this.drawOptionRow(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 1, 11, 13, 9, "Kh\u00f4ng");
    }

    private void renderSave(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgtip.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 2, this.saveMessage, VqsvPanelRuntime.color(vqsvUiLayout.widget(2), 1862801));
        if (this.savePhase == 0) {
            VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 3);
            VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 4);
        }
    }

    private void renderBag(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n;
        int n2;
        int n3;
        int n4;
        SpriteAnimator spriteAnimator = SpriteAnimator.load(258);
        List<BagRow> list = VqsvPanelRuntime.bagRows(scene, this.bagTab);
        int n5 = this.visibleListStart(list.size());
        graphics2D.setColor(new Color(0, 18, 28, 132));
        graphics2D.fillRect(0, 32, 240, 263);
        graphics2D.setColor(new Color(466733));
        graphics2D.fillRoundRect(12, 46, 222, 246, 12, 12);
        graphics2D.setColor(new Color(13233651));
        graphics2D.fillRoundRect(9, 42, 222, 246, 11, 11);
        graphics2D.setColor(new Color(1527657));
        graphics2D.drawRoundRect(9, 42, 221, 245, 11, 11);
        graphics2D.setColor(new Color(1064790));
        graphics2D.fillRoundRect(12, 45, 216, 25, 8, 8);
        graphics2D.fillRect(12, 62, 216, 8);
        graphics2D.setColor(new Color(16773482));
        graphics2D.fillRect(12, 68, 216, 2);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "L\u01afNG BAO", 22, 52, 112, Color.WHITE);
        VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, list.size() + " m\u1ee5c", 167, 50, 52, 15, 16773482, 6244376);
        String[] stringArray = new String[]{"Ti\u00eau hao", "Trang s\u1ee9c", "T\u00e0i li\u1ec7u", "\u0110\u1eb7c th\u00f9"};
        int[] nArray = new int[]{2792387, 0x8B68BB, 4301676, 12679989};
        for (n4 = 0; n4 < stringArray.length; ++n4) {
            n3 = 15 + n4 * 53;
            n2 = n4 == this.bagTab ? 1 : 0;
            graphics2D.setColor(new Color(n2 != 0 ? nArray[n4] : 11064799));
            graphics2D.fillRoundRect(n3, 74, 51, 21, 6, 6);
            graphics2D.setColor(new Color(n2 != 0 ? 16773482 : 6134698));
            graphics2D.drawRoundRect(n3, 74, 50, 20, 6, 6);
            if (n2 != 0) {
                graphics2D.fillRect(n3 + 5, 92, 41, 2);
            }
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, stringArray[n4], n3 + 2, 80, 47, n2 != 0 ? Color.WHITE : new Color(1527657));
        }
        graphics2D.setColor(new Color(3111056));
        graphics2D.fillRoundRect(16, 98, 208, 15, 5, 5);
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "V\u1eacT PH\u1ea8M", 24, 101, 110, Color.WHITE);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, this.bagTab == 1 ? "TR\u1ea0NG TH\u00c1I" : "S\u1ed0 L\u01af\u1ee2NG", 161, 101, 57, Color.WHITE);
        n4 = nArray[VqsvPanelRuntime.clamp(this.bagTab, 0, nArray.length - 1)];
        for (n3 = 0; n3 < 5; ++n3) {
            n2 = n5 + n3;
            int n6 = 115 + n3 * 22;
            int n7 = n = n2 < list.size() && n2 == this.selected ? 1 : 0;
            if (n != 0) {
                graphics2D.setColor(new Color(601920));
                graphics2D.fillRoundRect(18, n6 + 2, 204, 20, 6, 6);
            }
            graphics2D.setColor(new Color(n != 0 ? VqsvPanelRuntime.darkerBagColor(n4) : 15267834));
            graphics2D.fillRoundRect(16, n6, 204, 20, 6, 6);
            graphics2D.setColor(new Color(n != 0 ? 16773482 : 8633546));
            graphics2D.drawRoundRect(16, n6, 203, 19, 6, 6);
            graphics2D.setColor(new Color(n != 0 ? 16773482 : n4));
            graphics2D.fillRoundRect(16, n6, 5, 20, 5, 5);
            if (n2 >= list.size()) {
                VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "\u00b7", 24, n6 + 5, 188, new Color(9222081));
                continue;
            }
            BagRow bagRow = list.get(n2);
            int n8 = 23;
            int n9 = n6 + 3;
            graphics2D.setColor(new Color(n != 0 ? 16769946 : 12969965));
            graphics2D.fillRoundRect(n8 - 2, n9 - 2, 18, 18, 5, 5);
            graphics2D.setColor(new Color(1527657));
            graphics2D.drawRoundRect(n8 - 2, n9 - 2, 17, 17, 5, 5);
            if (!UnifiedItemIconRenderer.draw(graphics2D, bagRow.item.iconResource, n8, n9, 14, 14)) {
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, bagRow.item.iconCell, n8, n9);
            }
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, bagRow.item.name, 43, n6 + 6, 115, n != 0 ? Color.WHITE : new Color(1527657), this.openedTicks);
            int n10 = bagRow.specialEgg && bagRow.count > 0 ? 38 : 49;
            VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, bagRow.statusText(), 164, n6 + 3, n10, 14, n != 0 ? 16773482 : 1523542, n != 0 ? 6309911 : 0xFFFFFF);
            if (!bagRow.specialEgg || bagRow.count <= 0) continue;
            VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, "?", 200, n6 + 2, 18, 16, n != 0 ? 16773482 : 2792387, n != 0 ? 6309911 : 0xFFFFFF);
        }
        String string = "Ch\u01b0a c\u00f3 v\u1eadt ph\u1ea9m trong nh\u00f3m n\u00e0y.";
        if (!list.isEmpty()) {
            BagRow bagRow = list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
            string = bagRow.item.description;
            RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(bagRow.item.id);
            if (definition != null) {
                n = scene.session.progression.rainbowCharms.tier(definition.runtimeId);
                string = VqsvPanelRuntime.rainbowCharmEffectDetail(definition, Math.max(1, n));
            }
        }
        graphics2D.setColor(new Color(1523542));
        graphics2D.fillRoundRect(16, 226, 208, 35, 7, 7);
        graphics2D.setColor(new Color(n4));
        graphics2D.fillRoundRect(16, 226, 49, 12, 6, 6);
        graphics2D.setColor(new Color(16773482));
        graphics2D.drawRoundRect(16, 226, 207, 34, 7, 7);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "CHI TI\u1ebeT", 19, 228, 43, Color.WHITE);
        VqsvPanelRuntime.drawBagWrappedFixed(graphics2D, uiFont, string, 70, 229, 148, 3, Color.WHITE);
        VqsvPanelRuntime.drawModernBagScrollbar(graphics2D, list.size(), n5);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, this.bagActionLabel(scene), 18, 265, 78, 19, true, n4);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "R\u1eddi \u0111i", 144, 265, 78, 19, false, n4);
        if (this.eggPreviewOpen) {
            this.renderEggPreview(graphics2D, uiFont);
        }
    }

    private void renderEggPreview(Graphics2D graphics2D, UiFont uiFont) {
        List<EggPreviewCatalog.Entry> list = EggPreviewCatalog.entries(this.eggPreviewItemId);
        int n = 12;
        int n2 = 44;
        int n3 = 216;
        int n4 = 242;
        graphics2D.setColor(new Color(466733));
        graphics2D.fillRoundRect(n + 3, n2 + 4, n3, n4, 10, 10);
        graphics2D.setColor(new Color(13233651));
        graphics2D.fillRoundRect(n, n2, n3, n4, 10, 10);
        graphics2D.setColor(new Color(1527657));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 10, 10);
        graphics2D.setColor(new Color(1064790));
        graphics2D.fillRoundRect(n + 4, n2 + 4, n3 - 8, 24, 7, 7);
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, EggPreviewCatalog.eggName(this.eggPreviewItemId), n + 12, n2 + 10, n3 - 54, Color.WHITE);
        VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, "?", n + n3 - 36, n2 + 8, 22, 16, 16773482, 6309911);
        int n5 = Math.min(this.eggPreviewScroll, Math.max(0, list.size() - 5));
        int n6 = 38;
        for (int i = 0; i < 5; ++i) {
            int n7 = n5 + i;
            int n8 = n2 + 34 + i * n6;
            graphics2D.setColor(new Color(15267834));
            graphics2D.fillRoundRect(n + 8, n8, n3 - 16, n6 - 3, 6, 6);
            graphics2D.setColor(new Color(8633546));
            graphics2D.drawRoundRect(n + 8, n8, n3 - 17, n6 - 4, 6, 6);
            if (n7 >= list.size()) continue;
            EggPreviewCatalog.Entry entry = list.get(n7);
            graphics2D.setColor(new Color(12969965));
            graphics2D.fillRoundRect(n + 12, n8 + 4, 30, 28, 5, 5);
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(n + 13, n8 + 5, 28, 26);
            SpriteAnimator spriteAnimator = SpriteAnimator.load(entry.visualId);
            spriteAnimator.setState(0);
            spriteAnimator.drawAligned(graphics2D, n + 13, n8 + 5, 28, 26, 4, 0);
            graphics2D.setClip(shape);
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, entry.name, n + 50, n8 + 12, n3 - 66, new Color(1527657), this.openedTicks);
        }
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "\u0110\u00f3ng", n + 73, n2 + n4 - 25, n3 - 146, 18, true, 2792387);
        if (n5 > 0) {
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "\u25b2", n + n3 - 24, n2 + 35, 14, new Color(1527657));
        }
        if (n5 < list.size() - 5) {
            VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, "\u25bc", n + n3 - 24, n2 + n4 - 47, 14, new Color(1527657));
        }
    }

    private int eggPreviewMaxScroll() {
        return Math.max(0, EggPreviewCatalog.entries(this.eggPreviewItemId).size() - 5);
    }

    private static boolean eggPreviewHit(int n, int n2) {
        int n3 = 197;
        return n >= n3 && n < n3 + 20;
    }

    private static void drawModernBagScrollbar(Graphics2D graphics2D, int n, int n2) {
        if (n <= 5) {
            return;
        }
        graphics2D.setColor(new Color(1208209));
        graphics2D.fillRoundRect(222, 115, 4, 108, 4, 4);
        int n3 = UiScrollbarMath.thumbHeight(108, n, 5, 9);
        int n4 = UiScrollbarMath.thumbY(115, 108, n3, n, 5, n2);
        graphics2D.setColor(new Color(16773482));
        graphics2D.fillRoundRect(221, n4, 6, n3, 4, 4);
    }

    private static void drawBagButton(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, boolean bl, int n5) {
        if (string == null || string.isEmpty()) {
            return;
        }
        graphics2D.setColor(new Color(731192));
        graphics2D.fillRoundRect(n + 2, n2 + 2, n3, n4, 7, 7);
        graphics2D.setColor(new Color(bl ? n5 : 12049638));
        graphics2D.fillRoundRect(n, n2, n3, n4, 7, 7);
        graphics2D.setColor(new Color(bl ? 16773482 : 4618117));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 7, 7);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string, n + 3, n2 + 5, n3 - 6, bl ? Color.WHITE : new Color(1527657));
    }

    private static void drawBagPill(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5, int n6) {
        graphics2D.setColor(new Color(n5));
        graphics2D.fillRoundRect(n, n2, n3, n4, 7, 7);
        graphics2D.setColor(new Color(n5 == 16773482 ? 0xFFFFFF : 7845829));
        graphics2D.drawRoundRect(n, n2, n3 - 1, n4 - 1, 7, 7);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string, n + 2, n2 + 3, n3 - 4, new Color(n6));
    }

    private static void drawBagText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, Color color) {
        String string2 = TextBox.decodeMojibake(string == null ? "" : string);
        String string3 = VqsvPanelRuntime.fitBagText(uiFont, string2, n3);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, Math.max(1, n3), uiFont.height + 2);
        uiFont.drawTaggedLine(graphics2D, string3, n, n2, TextBox.visibleLength(string3), color.getRGB() & 0xFFFFFF);
        graphics2D.setClip(shape);
    }

    private static void drawBagCenteredText(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, Color color) {
        String string2 = TextBox.decodeMojibake(string == null ? "" : string);
        String string3 = VqsvPanelRuntime.fitBagText(uiFont, string2, n3);
        int n4 = n + Math.max(0, (n3 - uiFont.taggedWidth(string3)) / 2);
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, string3, n4, n2, Math.max(1, n3 - (n4 - n)), color);
    }

    private static void drawBagMarquee(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, Color color, int n4) {
        String string2 = TextBox.decodeMojibake(string == null ? "" : string);
        int n5 = uiFont.taggedWidth(string2);
        int n6 = 0;
        if (n5 > n3) {
            int n7;
            int n8 = n5 - n3;
            int n9 = Math.max(0, n4 - 16) / 3;
            int n10 = n9 % (n7 = Math.max(1, n8 * 2 + 32));
            n6 = n10 <= n8 ? n10 : Math.max(0, n7 - n10 - 16);
            n6 = Math.min(n8, n6);
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, Math.max(1, n3), uiFont.height + 2);
        uiFont.drawTaggedLine(graphics2D, string2, n - n6, n2, TextBox.visibleLength(string2), color.getRGB() & 0xFFFFFF);
        graphics2D.setClip(shape);
    }

    private static void drawBagWrappedFixed(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, Color color) {
        List<String> list = VqsvPanelRuntime.wrapText(uiFont, TextBox.decodeMojibake(string), n3);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, Math.max(1, n3), n4 * (uiFont.height + 1));
        for (int i = 0; i < Math.min(n4, list.size()); ++i) {
            String string2 = list.get(i);
            string2 = i == n4 - 1 && list.size() > n4 ? VqsvPanelRuntime.fitBagText(uiFont, string2 + "...", n3) : VqsvPanelRuntime.fitBagText(uiFont, string2, n3);
            uiFont.drawTaggedLine(graphics2D, string2, n, n2 + i * (uiFont.height + 1), TextBox.visibleLength(string2), color.getRGB() & 0xFFFFFF);
        }
        graphics2D.setClip(shape);
    }

    private static String fitBagText(UiFont uiFont, String string, int n) {
        int n2;
        if (string == null || string.isEmpty() || uiFont.taggedWidth(string) <= n) {
            return string == null ? "" : string;
        }
        String string2 = "...";
        for (n2 = string.length(); n2 > 0 && uiFont.taggedWidth(string.substring(0, n2) + string2) > n; --n2) {
        }
        return n2 <= 0 ? string2 : string.substring(0, n2).trim() + string2;
    }

    private static int darkerBagColor(int n) {
        int n2 = (n >> 16 & 0xFF) * 62 / 100;
        int n3 = (n >> 8 & 0xFF) * 62 / 100;
        int n4 = (n & 0xFF) * 62 / 100;
        return n2 << 16 | n3 << 8 | n4;
    }

    private void renderTransmit(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("transmit.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 13037823, 7);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 12511218, 102);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 11, vqsvUiLayout.text(11, "G\u1eedi \u0111i"), 0, vqsvUiLayout.w(11, 48), VqsvPanelRuntime.color(vqsvUiLayout.widget(11), 13631758));
        int n = this.visibleListStart(TRANSMIT_DESTINATIONS.length);
        for (int i = 0; i < TRANSMIT_ROW_WIDGETS.length; ++i) {
            int n2 = n + i;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(TRANSMIT_ROW_WIDGETS[i]);
            if (uiWidget == null) continue;
            VqsvPanelRuntime.drawCellState(vqsvUiLayout, spriteAnimator, graphics2D, TRANSMIT_ROW_WIDGETS[i], n2 == this.selected);
            if (n2 >= TRANSMIT_DESTINATIONS.length) continue;
            VqsvPanelRuntime.drawTextMarquee(graphics2D, uiFont, vqsvUiLayout, TRANSMIT_ROW_WIDGETS[i], TRANSMIT_DESTINATIONS[n2], vqsvUiLayout.w(TRANSMIT_ROW_WIDGETS[i], 59), n2 == this.selected ? VqsvPanelRuntime.colorSelected(uiWidget) : VqsvPanelRuntime.color(uiWidget, 1862802), this.openedTicks);
        }
        this.drawTransmitScrollbar(graphics2D, vqsvUiLayout, n);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 14, vqsvUiLayout.text(14, "X\u00e1c \u0111\u1ecbnh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 15, vqsvUiLayout.text(15, "Quay l\u1ea1i"), 0xFFFFFF);
    }

    private void renderPortableShop(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        int n = 8083617;
        VqsvPanelRuntime.drawShopPanelBase(graphics2D, uiFont, "S\u1ee6NG V\u1eacT TH\u01af\u01a0NG \u0110I\u1ebeM", n);
        VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, "", 158, 51, 60, 15, 15911010, 6047770);
        VqsvShopCurrencyRenderer.draw(graphics2D, uiFont, scene.session.inventory.currency.money, 0, 158, 51, 60, 15, new Color(6047770));
        String[] stringArray = new String[]{"V\u1eadt ph\u1ea9m", "H\u00e0ng ng\u00e0y", "Th\u1eddi trang", "T\u00e0i li\u1ec7u"};
        int[] nArray = new int[]{3054715, 13674554, 4100549, 8083617};
        for (int i = 0; i < PORTABLE_SHOP_LABELS.length; ++i) {
            boolean bl;
            int n2 = 79 + i * 29;
            boolean bl2 = bl = i == this.selected;
            if (bl) {
                graphics2D.setColor(new Color(466733));
                graphics2D.fillRoundRect(23, n2 + 3, 200, 27, 7, 7);
            }
            graphics2D.setColor(new Color(bl ? VqsvPanelRuntime.darkerBagColor(nArray[i]) : 15924216));
            graphics2D.fillRoundRect(20, n2, 200, 27, 7, 7);
            graphics2D.setColor(new Color(bl ? 15911010 : 7711401));
            graphics2D.drawRoundRect(20, n2, 199, 26, 7, 7);
            graphics2D.setColor(new Color(nArray[i]));
            graphics2D.fillRoundRect(20, n2, 7, 27, 7, 7);
            int n3 = i == 0 ? 0 : i + 1;
            VqsvPanelRuntime.drawPortableShopServiceIcon(graphics2D, n3, 38, n2 + 6, nArray[i], bl);
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, PORTABLE_SHOP_LABELS[i], 62, n2 + 8, 112, bl ? Color.WHITE : new Color(1527657), this.openedTicks);
            VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, stringArray[i], 178, n2 + 6, 37, 15, bl ? 15911010 : 1523542, bl ? 6047770 : 0xFFFFFF);
            if (!bl) continue;
            Shape shape = graphics2D.getClip();
            graphics2D.clipRect(28, n2 + 2, 184, 23);
            int n4 = 32 + Math.max(0, this.openedTicks) * 2 % Math.max(1, 176);
            graphics2D.setColor(new Color(255, 255, 255, 38));
            graphics2D.fillRect(n4, n2 + 2, 8, 23);
            graphics2D.setClip(shape);
        }
        graphics2D.setColor(new Color(1523542));
        graphics2D.fillRoundRect(20, 226, 200, 31, 7, 7);
        graphics2D.setColor(new Color(15911010));
        graphics2D.drawRoundRect(20, 226, 199, 30, 7, 7);
        VqsvPanelRuntime.drawBagWrappedFixed(graphics2D, uiFont, VqsvPanelRuntime.portableShopDescription(scene, this.selected), 28, 231, 184, 2, Color.WHITE);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "M\u1edf qu\u1ea7y", 25, 264, 76, 19, true, n);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "Quay l\u1ea1i", 140, 264, 75, 19, false, n);
    }

    private void renderChallenge(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        Object object;
        int n = 13138476;
        VqsvPanelRuntime.drawShopPanelBase(graphics2D, uiFont, "T\u00c1I \u0110\u1ea4U & QU\u00c0 T\u1eb6NG", n);
        if (this.challengeRegion < 0) {
            this.drawChallengeRow(graphics2D, uiFont, 0, 77, "T\u00e1i \u0111\u1ea5u Th\u1ee7 l\u0129nh", "Ch\u01b0a m\u1edf");
        } else {
            object = REGIONAL_CHALLENGES.rematchPlan(this.challengeRegion);
            VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, "\u25c0 " + ((RegionalChallengeService.ChallengePlan)object).regionName + " \u25b6", 48, 43, 144, 20, 15911010, 6047770);
            this.drawChallengeRow(graphics2D, uiFont, 0, 77, "T\u00e1i \u0111\u1ea5u Th\u1ee7 l\u0129nh", "+" + ((RegionalChallengeService.ChallengePlan)object).rewardMoney + " kim");
        }
        this.drawChallengeRow(graphics2D, uiFont, 1, 124, "Giftcode", "Nh\u1eadp m\u00e3 nh\u1eadn qu\u00e0");
        object = this.selected == 1 ? "M\u1ed7i Giftcode ch\u1ec9 nh\u1eadn m\u1ed9t l\u1ea7n tr\u00ean m\u1ed9t save. Qu\u00e0 \u0111\u01b0\u1ee3c l\u01b0u ngay sau khi nh\u1eadn." : "T\u00e1i \u0111\u1ea5u kh\u00f4ng gi\u1edbi h\u1ea1n; kh\u00f4ng ph\u00e1t l\u1ea1i qu\u00e0 c\u1ed1t truy\u1ec7n.";
        VqsvPanelRuntime.drawBagWrappedFixed(graphics2D, uiFont, (String)object, 18, 174, 204, 3, Color.WHITE);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, this.selected == 1 ? "Nh\u1eadp m\u00e3" : "Chi\u1ebfn \u0111\u1ea5u", 25, 264, 76, 19, true, n);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "Quay l\u1ea1i", 140, 264, 75, 19, false, n);
    }

    private void renderGiftCode(Graphics2D graphics2D, UiFont uiFont) {
        int n = 4944578;
        VqsvPanelRuntime.drawShopPanelBase(graphics2D, uiFont, "GIFT CODE", n);
        VqsvPanelRuntime.drawBagWrappedFixed(graphics2D, uiFont, "Nh\u1eadp m\u00e3 b\u1eb1ng b\u00e0n ph\u00edm ho\u1eb7c d\u00e1n v\u1edbi Ctrl+V.", 18, 46, 204, 2, new Color(1527657));
        graphics2D.setColor(new Color(0xF7FCFF));
        graphics2D.fillRoundRect(18, 82, 204, 38, 8, 8);
        graphics2D.setColor(new Color(4944578));
        graphics2D.drawRoundRect(18, 82, 203, 37, 8, 8);
        String string = this.giftCodeInput.isEmpty() ? "NH\u1eacP GIFT CODE" : this.giftCodeInput;
        int n2 = this.giftCodeInput.isEmpty() ? 8559016 : 1523542;
        uiFont.drawTaggedLine(graphics2D, string, 28, 96, string.length(), n2);
        if (!this.giftCodeInput.isEmpty() && this.openedTicks / 8 % 2 == 0) {
            int n3 = Math.min(211, 28 + uiFont.taggedWidth(this.giftCodeInput));
            graphics2D.setColor(new Color(4944578));
            graphics2D.fillRect(n3 + 1, 94, 1, 13);
        }
        graphics2D.setColor(new Color(15200759));
        graphics2D.fillRoundRect(18, 132, 204, 78, 8, 8);
        graphics2D.setColor(new Color(7711401));
        graphics2D.drawRoundRect(18, 132, 203, 77, 8, 8);
        VqsvPanelRuntime.drawBagWrappedFixed(graphics2D, uiFont, this.giftCodeMessage, 28, 143, 184, 4, new Color(1527657));
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "\u0110\u1ed5i qu\u00e0", 25, 264, 76, 19, true, n);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "Quay l\u1ea1i", 140, 264, 75, 19, false, n);
    }

    private void drawChallengeRow(Graphics2D graphics2D, UiFont uiFont, int n, int n2, String string, String string2) {
        boolean bl = this.selected == n;
        graphics2D.setColor(new Color(bl ? 7619358 : 15924216));
        graphics2D.fillRoundRect(18, n2, 204, 38, 8, 8);
        graphics2D.setColor(new Color(bl ? 15911010 : 7711401));
        graphics2D.drawRoundRect(18, n2, 203, 37, 8, 8);
        uiFont.drawTaggedLine(graphics2D, string, 29, n2 + 7, string.length(), bl ? 0xFFFFFF : 1527657);
        uiFont.drawTaggedLine(graphics2D, string2, 29, n2 + 23, string2.length(), bl ? 15911010 : 9132576);
    }

    private static void drawShopPanelBase(Graphics2D graphics2D, UiFont uiFont, String string, int n) {
        graphics2D.setColor(new Color(0, 18, 28, 132));
        graphics2D.fillRect(0, 32, 240, 263);
        graphics2D.setColor(new Color(466733));
        graphics2D.fillRoundRect(15, 46, 216, 246, 12, 12);
        graphics2D.setColor(new Color(13167080));
        graphics2D.fillRoundRect(12, 42, 216, 246, 11, 11);
        graphics2D.setColor(new Color(1527657));
        graphics2D.drawRoundRect(12, 42, 215, 245, 11, 11);
        graphics2D.setColor(new Color(VqsvPanelRuntime.darkerBagColor(n)));
        graphics2D.fillRoundRect(15, 45, 210, 27, 8, 8);
        graphics2D.fillRect(15, 64, 210, 8);
        graphics2D.setColor(new Color(15911010));
        graphics2D.fillRect(15, 70, 210, 2);
        VqsvPanelRuntime.drawBagCenteredText(graphics2D, uiFont, string, 22, 53, 132, Color.WHITE);
    }

    private static void drawPortableShopServiceIcon(Graphics2D graphics2D, int n, int n2, int n3, int n4, boolean bl) {
        graphics2D.setColor(new Color(bl ? 15911010 : 0xD8EEEE));
        graphics2D.fillRoundRect(n2 - 3, n3 - 3, 23, 20, 6, 6);
        graphics2D.setColor(new Color(n4));
        switch (n) {
            case 0: {
                graphics2D.fillRect(n2 + 1, n3 + 4, 13, 8);
                graphics2D.drawRect(n2 + 4, n3 + 1, 7, 4);
                break;
            }
            case 1: {
                graphics2D.fillRect(n2 + 6, n3, 3, 14);
                graphics2D.fillRect(n2, n3 + 6, 15, 3);
                break;
            }
            case 2: {
                graphics2D.fillOval(n2 + 1, n3, 13, 13);
                graphics2D.setColor(new Color(bl ? 15911010 : 0xD8EEEE));
                graphics2D.fillOval(n2 + 5, n3 + 4, 5, 5);
                break;
            }
            case 3: {
                graphics2D.fillOval(n2, n3 + 2, 10, 10);
                graphics2D.drawOval(n2 + 5, n3, 10, 10);
                break;
            }
            default: {
                int[] nArray = new int[]{n2 + 7, n2 + 14, n2 + 10, n2 + 4, n2};
                int[] nArray2 = new int[]{n3, n3 + 6, n3 + 14, n3 + 14, n3 + 6};
                graphics2D.fillPolygon(nArray, nArray2, nArray.length);
            }
        }
    }

    private void renderSourceEastWharf(Graphics2D graphics2D, UiFont uiFont) {
        boolean bl = this.sourceWharfIndex == 4;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load(bl ? "wharf2.ui" : "wharf1.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 13037823, 7);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 12511218, 102);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        this.drawRows(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, this.sourceWharfRowWidgets(), this.sourceWharfLabels());
        int n = bl ? 10 : 8;
        int n2 = bl ? 12 : 9;
        int n3 = bl ? 11 : 10;
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, n, SOURCE_WHARF_TITLES[this.sourceWharfIndex], -8, vqsvUiLayout.w(n, 72), VqsvPanelRuntime.color(vqsvUiLayout.widget(n), 13631758));
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, n2, vqsvUiLayout.text(n2, "Di chuy\u1ec3n nhanh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, n3, vqsvUiLayout.text(n3, "Quay l\u1ea1i"), 0xFFFFFF);
    }

    private String[] sourceWharfLabels() {
        return SOURCE_WHARF_LABELS[VqsvPanelRuntime.clamp(this.sourceWharfIndex, 0, SOURCE_WHARF_LABELS.length - 1)];
    }

    private int[] sourceWharfRowWidgets() {
        return this.sourceWharfIndex == 4 ? SOURCE_TEMPLE_WHARF_ROW_WIDGETS : SOURCE_EAST_WHARF_ROW_WIDGETS;
    }

    private void renderSourceConvenienceShop(Graphics2D graphics2D, UiFont uiFont) {
        int n;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("wharf2.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 13037823, 7);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 12511218, 102);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        String[] stringArray = this.sourceConvenienceLabels();
        int n2 = this.visibleListStart(stringArray.length);
        for (int i = 0; i < SOURCE_CONVENIENCE_ROW_WIDGETS.length && (n = n2 + i) < stringArray.length; ++i) {
            int n3 = SOURCE_CONVENIENCE_ROW_WIDGETS[i];
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n3);
            if (uiWidget == null) continue;
            int n4 = n == this.selected ? uiWidget.altId : uiWidget.imageId;
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n4, uiWidget.x, uiWidget.y);
            VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, n3, stringArray[n], n == this.selected ? VqsvPanelRuntime.colorSelected(uiWidget) : VqsvPanelRuntime.color(uiWidget, 1862802));
        }
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 10, "Ti\u1ec7n l\u1ee3i \u0111i\u1ebfm", -8, vqsvUiLayout.w(10, 72), VqsvPanelRuntime.color(vqsvUiLayout.widget(10), 13631758));
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 12, "Ti\u1ebfn v\u00e0o", 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 11, vqsvUiLayout.text(11, "Quay l\u1ea1i"), 0xFFFFFF);
    }

    private static void drawPortableShopDescription(Graphics2D graphics2D, UiFont uiFont, String string) {
        if (string == null || string.isEmpty()) {
            return;
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(36, 223, 168, 28);
        int n = 224;
        for (String string2 : VqsvPanelRuntime.wrapText(uiFont, TextBox.decodeMojibake(string), 168)) {
            if (n > 252 - uiFont.height) break;
            int n2 = 36 + Math.max(0, (168 - uiFont.taggedWidth(string2)) / 2);
            uiFont.drawTaggedLine(graphics2D, string2, n2, n, TextBox.visibleLength(TextBox.decodeMojibake(string2)), 1862801);
            n += uiFont.height + 1;
        }
        graphics2D.setClip(shape);
    }

    private void drawPortableShopMaterialRow(Graphics2D graphics2D, UiFont uiFont, SpriteAnimator spriteAnimator, boolean bl) {
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, bl ? 126 : 127, 70, 158);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(70, 157, 114, 14);
        String string = PORTABLE_SHOP_LABELS[3];
        int n = uiFont.taggedWidth(string);
        int n2 = 70 + Math.max(0, (108 - n) / 2);
        uiFont.drawTaggedLine(graphics2D, string, n2, 158, TextBox.visibleLength(TextBox.decodeMojibake(string)), bl ? 16753920 : 1862801);
        graphics2D.setClip(shape);
    }

    private void renderPortableShopBuy(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(258);
        int n = this.shopTable == 3 && this.shopBucket == 2 ? 8083617 : 3054715;
        String string = this.shopTable == 3 && this.shopBucket == 2 ? "C\u1eecA H\u00c0NG T\u00c0I LI\u1ec6U" : "TH\u01af\u01a0NG \u0110I\u1ebeM B\u00ccNH D\u00c2N";
        VqsvPanelRuntime.drawShopPanelBase(graphics2D, uiFont, string, n);
        graphics2D.setColor(new Color(2318176));
        graphics2D.fillRoundRect(20, 76, 200, 19, 6, 6);
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "KIM TI\u1ec0N", 28, 81, 48, new Color(12577250));
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, String.valueOf(scene.session.inventory.currency.money), 79, 81, 48, new Color(15911010));
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, "HUY HI\u1ec6U", 136, 81, 51, new Color(12577250));
        VqsvPanelRuntime.drawBagText(graphics2D, uiFont, String.valueOf(scene.session.inventory.currency.badges), 191, 81, 23, new Color(15911010));
        int n2 = this.portableShopItemCount();
        int n3 = this.visibleListStart(n2);
        for (int i = 0; i < 5; ++i) {
            ItemDefinition itemDefinition;
            boolean bl;
            int n4 = n3 + i;
            int n5 = 99 + i * 21;
            boolean bl2 = bl = n4 < n2 && n4 == this.selected;
            if (bl) {
                graphics2D.setColor(new Color(466733));
                graphics2D.fillRoundRect(23, n5 + 2, 196, 19, 6, 6);
            }
            graphics2D.setColor(new Color(bl ? VqsvPanelRuntime.darkerBagColor(n) : 15793144));
            graphics2D.fillRoundRect(20, n5, 196, 19, 6, 6);
            graphics2D.setColor(new Color(bl ? 15911010 : 7711401));
            graphics2D.drawRoundRect(20, n5, 195, 18, 6, 6);
            graphics2D.setColor(new Color(bl ? 15911010 : n));
            graphics2D.fillRoundRect(20, n5, 5, 19, 5, 5);
            if (n4 >= n2 || (itemDefinition = this.portableShopSourceItem(n4)) == null) continue;
            int n6 = 29;
            int n7 = n5 + 3;
            if (!UnifiedItemIconRenderer.draw(graphics2D, itemDefinition.iconResource, n6, n7, 13, 13)) {
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, itemDefinition.iconCell, n6, n7);
            }
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, itemDefinition.name, 48, n5 + 5, 102, bl ? Color.WHITE : new Color(1527657), this.openedTicks);
            VqsvPanelRuntime.drawPanelShopPricePill(graphics2D, uiFont, this.portableShopPrice(n4), this.portableShopCurrency(n4), 157, n5 + 3, 51, 14, bl);
        }
        ItemDefinition itemDefinition = this.portableShopSourceItem(this.selected);
        String string2 = itemDefinition == null ? "Ch\u01b0a c\u00f3 m\u00f3n h\u00e0ng trong qu\u1ea7y n\u00e0y." : itemDefinition.description;
        graphics2D.setColor(new Color(1523542));
        graphics2D.fillRoundRect(20, 205, 200, 46, 7, 7);
        graphics2D.setColor(new Color(15911010));
        graphics2D.drawRoundRect(20, 205, 199, 45, 7, 7);
        String string3 = itemDefinition == null ? "Kh\u00f4ng c\u00f3 h\u00e0ng" : itemDefinition.name;
        VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, string3, 28, 210, 125, new Color(15911010), this.openedTicks);
        if (itemDefinition != null) {
            VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, "C\u00f3 " + this.portableShopCurrentCount(scene, this.selected), 165, 208, 47, 15, 3054715, 0xFFFFFF);
        }
        VqsvPanelRuntime.drawBagWrappedFixed(graphics2D, uiFont, string2, 28, 223, 184, 2, Color.WHITE);
        VqsvPanelRuntime.drawModernPanelShopScrollbar(graphics2D, n2, n3);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "Mua", 25, 264, 76, 19, true, n);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "Quay l\u1ea1i", 140, 264, 75, 19, false, n);
    }

    private static void drawPanelShopPricePill(Graphics2D graphics2D, UiFont uiFont, int n, int n2, int n3, int n4, int n5, int n6, boolean bl) {
        graphics2D.setColor(new Color(bl ? 15911010 : 1523542));
        graphics2D.fillRoundRect(n3, n4, n5, n6, 6, 6);
        graphics2D.setColor(new Color(bl ? 0xFFFFFF : 6924964));
        graphics2D.drawRoundRect(n3, n4, n5 - 1, n6 - 1, 6, 6);
        VqsvShopCurrencyRenderer.draw(graphics2D, uiFont, n, n2, n3 + 2, n4, n5 - 4, n6, bl ? new Color(6047770) : Color.WHITE);
    }

    private static void drawModernPanelShopScrollbar(Graphics2D graphics2D, int n, int n2) {
        if (n <= 5) {
            return;
        }
        graphics2D.setColor(new Color(2383207));
        graphics2D.fillRoundRect(218, 99, 4, 103, 4, 4);
        int n3 = UiScrollbarMath.thumbHeight(103, n, 5, 9);
        int n4 = UiScrollbarMath.thumbY(99, 103, n3, n, 5, n2);
        graphics2D.setColor(new Color(15911010));
        graphics2D.fillRoundRect(217, n4, 6, n3, 4, 4);
    }

    private void renderPortableShopConfirm(Graphics2D graphics2D, UiFont uiFont) {
        VqsvBattleRenderer.drawShopConfirmOverlay(graphics2D, uiFont, this.shopConfirmQuantity, this.shopConfirmTotal, this.shopConfirmCurrency, this.openedTicks);
    }

    private void renderSourceWorldShopSell(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("shopbuy.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        SpriteAnimator spriteAnimator2 = SpriteAnimator.load(258);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 4);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 1, 12511218, 160);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 5361769, 10);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 13037823, 8);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 8, 5363945, 91);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 5, "B\u00e1n ra", 0, vqsvUiLayout.w(5, 100), VqsvPanelRuntime.color(vqsvUiLayout.widget(5), 0xFFFFFF));
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 9, "V\u1eadt ph\u1ea9m", 0, 48, VqsvPanelRuntime.color(vqsvUiLayout.widget(9), 1862801));
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 10, "Gi\u00e1 b\u00e1n", -6, 52, VqsvPanelRuntime.color(vqsvUiLayout.widget(10), 1862801));
        List<SourceSellRow> list = VqsvPanelRuntime.sourceWorldShopSellRows(scene);
        int n = list.size();
        int n2 = this.visibleListStart(n);
        for (int i = 0; i < SHOPBUY_ROW_BACKGROUNDS.length; ++i) {
            int n3 = n2 + i;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(SHOPBUY_ROW_BACKGROUNDS[i]);
            if (uiWidget != null) {
                int n4 = n3 == this.selected ? uiWidget.altId : uiWidget.imageId;
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n4, uiWidget.x, uiWidget.y);
            }
            if (n3 >= n) continue;
            SourceSellRow sourceSellRow = list.get(n3);
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator2, graphics2D, sourceSellRow.item.iconCell, vqsvUiLayout.x(SHOPBUY_ROW_ICONS[i], 56), vqsvUiLayout.y(SHOPBUY_ROW_ICONS[i], 100 + i * 18));
            int n5 = n3 == this.selected ? 16753920 : VqsvPanelRuntime.color(vqsvUiLayout.widget(SHOPBUY_ROW_NAMES[i]), 1862801);
            VqsvPanelRuntime.drawTextMarquee(graphics2D, uiFont, vqsvUiLayout, SHOPBUY_ROW_NAMES[i], sourceSellRow.item.name, vqsvUiLayout.w(SHOPBUY_ROW_NAMES[i], 48), n5, this.openedTicks);
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, SHOPBUY_ROW_PRICES[i], String.valueOf(sourceSellRow.unitPrice), 0, vqsvUiLayout.w(SHOPBUY_ROW_PRICES[i], 36), n5);
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, VqsvPanelRuntime.shopCurrencyCell(sourceSellRow.currency), vqsvUiLayout.x(SHOPBUY_ROW_CURRENCIES[i], 170), vqsvUiLayout.y(SHOPBUY_ROW_CURRENCIES[i], 101 + i * 18));
        }
        SourceSellRow sourceSellRow = list.isEmpty() ? null : list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
        String string = sourceSellRow == null ? "" : sourceSellRow.item.description;
        VqsvPanelRuntime.drawWrappedTextBoxScrolled(graphics2D, uiFont, vqsvUiLayout, 56, string, vqsvUiLayout.w(56, 125), 44, VqsvPanelRuntime.color(vqsvUiLayout.widget(56), 1862801), this.openedTicks);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 41);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 42);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 43, String.valueOf(scene.session.inventory.currency.badges), VqsvPanelRuntime.color(vqsvUiLayout.widget(43), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 44, String.valueOf(scene.session.inventory.currency.money), VqsvPanelRuntime.color(vqsvUiLayout.widget(44), 1862801));
        VqsvPanelRuntime.drawShopbuyScrollbar(graphics2D, vqsvUiLayout, n, n2);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 57, vqsvUiLayout.text(57, "B\u00e1n \u0111i"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 58, vqsvUiLayout.text(58, "Quay l\u1ea1i"), 0xFFFFFF);
    }

    private void renderSourceWorldShop(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("shop.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawMenuFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 5, "Th\u01b0\u01a1ng \u0111i\u1ebfm", -8, vqsvUiLayout.w(5, 120), VqsvPanelRuntime.color(vqsvUiLayout.widget(5), 13631758));
        this.drawRows(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, SOURCE_WORLD_SHOP_ROW_WIDGETS, SOURCE_WORLD_SHOP_LABELS);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 10, vqsvUiLayout.text(10, "X\u00e1c \u0111\u1ecbnh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 11, vqsvUiLayout.text(11, "Quay l\u1ea1i"), 0xFFFFFF);
    }

    private void renderSourceWorldShopRecoverConfirm(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgRecover.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 3);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 4, "C\u00f3 kh\u00f4i ph\u1ee5c tr\u1ea1ng th\u00e1i ba l\u00f4 s\u1ee7ng v\u1eadt kh\u00f4ng?", 0, vqsvUiLayout.w(4, 132), VqsvPanelRuntime.color(vqsvUiLayout.widget(4), 1862801));
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 5, "C\u1ea7n ti\u1ec1n t\u00e0i: ", 0, vqsvUiLayout.w(5, 60), VqsvPanelRuntime.color(vqsvUiLayout.widget(5), 1862801));
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 6, String.valueOf(Math.max(0, this.sourceRecoveryCost)), 0, vqsvUiLayout.w(6, 40), VqsvPanelRuntime.color(vqsvUiLayout.widget(6), 15673492));
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 7);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 8, String.valueOf(scene.session.inventory.currency.money), 0, vqsvUiLayout.w(8, 48), VqsvPanelRuntime.color(vqsvUiLayout.widget(8), 15673492));
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 1, vqsvUiLayout.text(1, "X\u00e1c \u0111\u1ecbnh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 2, vqsvUiLayout.text(2, "Quay l\u1ea1i"), 0xFFFFFF);
    }

    private void renderSourcePetBank(Graphics2D graphics2D, UiFont uiFont) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("shop.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawMenuFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 5, "Ng\u00e2n h\u00e0ng S\u1ee7ng v\u1eadt", -8, vqsvUiLayout.w(5, 120), VqsvPanelRuntime.color(vqsvUiLayout.widget(5), 13631758));
        this.drawRows(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, SOURCE_PET_BANK_ROW_WIDGETS, SOURCE_PET_BANK_LABELS);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 10, vqsvUiLayout.text(10, "X\u00e1c \u0111\u1ecbnh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 11, vqsvUiLayout.text(11, "Quay l\u1ea1i"), 0xFFFFFF);
    }

    private void renderTask(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("task.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawTaskFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 2, vqsvUiLayout.text(2, "Nhiem vu"), -28, 80, VqsvPanelRuntime.color(vqsvUiLayout.widget(2), 13631758));
        VqsvPanelRuntime.drawCellState(vqsvUiLayout, spriteAnimator, graphics2D, 6, this.taskTab == 0);
        VqsvPanelRuntime.drawCellState(vqsvUiLayout, spriteAnimator, graphics2D, 7, this.taskTab == 1);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 8, vqsvUiLayout.text(8, "Nhiem vu chinh"), -2, 64, this.taskTab == 0 ? 11290624 : VqsvPanelRuntime.color(vqsvUiLayout.widget(8), 154));
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 9, vqsvUiLayout.text(9, "Nhiem vu phu"), -2, 64, this.taskTab == 1 ? 11290624 : VqsvPanelRuntime.color(vqsvUiLayout.widget(9), 154));
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 41, vqsvUiLayout.text(41, "Xac dinh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 42, vqsvUiLayout.text(42, "Quay lai"), 0xFFFFFF);
        List<TaskRow> list = VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, list.size() - 1));
        int n = this.visibleListStart(list.size());
        for (int i = 0; i < TASK_ROW_BACKGROUNDS.length; ++i) {
            int n2 = n + i;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(TASK_ROW_BACKGROUNDS[i]);
            if (uiWidget != null) {
                int n3 = n2 == this.selected ? uiWidget.altId : uiWidget.imageId;
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n3, uiWidget.x, uiWidget.y);
            }
            if (n2 >= list.size()) continue;
            TaskRow taskRow = list.get(n2);
            int n4 = n2 == this.selected ? VqsvPanelRuntime.activeTextColor(vqsvUiLayout.widget(TASK_ROW_NAMES[i]), 15673804) : VqsvPanelRuntime.color(vqsvUiLayout.widget(TASK_ROW_NAMES[i]), 1862801);
            VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, TASK_ROW_NUMBERS[i], String.valueOf(taskRow.number), n2 == this.selected ? VqsvPanelRuntime.activeTextColor(vqsvUiLayout.widget(TASK_ROW_NUMBERS[i]), 15673804) : VqsvPanelRuntime.color(vqsvUiLayout.widget(TASK_ROW_NUMBERS[i]), 1862801));
            VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(TASK_ROW_NAMES[i]);
            VqsvUiLayout.UiWidget uiWidget3 = vqsvUiLayout.widget(TASK_ROW_STATUS[i]);
            int n5 = uiWidget2 == null || uiWidget3 == null ? vqsvUiLayout.w(TASK_ROW_NAMES[i], 72) : Math.max(1, uiWidget3.x - uiWidget2.x - 10);
            VqsvPanelRuntime.drawTextMarquee(graphics2D, uiFont, vqsvUiLayout, TASK_ROW_NAMES[i], taskRow.title, n5, n4, n2 == this.selected ? this.openedTicks : 0);
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, TASK_ROW_STATUS[i], taskRow.completed ? "Ho\u00e0n th\u00e0nh" : "", 0, vqsvUiLayout.w(TASK_ROW_STATUS[i], 24), n2 == this.selected ? VqsvPanelRuntime.activeTextColor(vqsvUiLayout.widget(TASK_ROW_STATUS[i]), 15673804) : VqsvPanelRuntime.color(vqsvUiLayout.widget(TASK_ROW_STATUS[i]), 1862801));
        }
        String string = "";
        if (!list.isEmpty()) {
            string = list.get((int)VqsvPanelRuntime.clamp((int)this.selected, (int)0, (int)(list.size() - 1))).detail;
        }
        VqsvPanelRuntime.drawWrappedTextBoxScrolled(graphics2D, uiFont, vqsvUiLayout, 36, string, vqsvUiLayout.w(36, 128), 30, VqsvPanelRuntime.activeTextColor(vqsvUiLayout.widget(36), 0), this.openedTicks);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 37, this.taskTab == 0 ? "\u0110\u1ea7u m\u1ed1i ch\u00ednh ho\u00e0n th\u00e0nh \u0111\u1ed9: " : "Chi nh\u00e1nh ho\u00e0n th\u00e0nh \u0111\u1ed9: ", VqsvPanelRuntime.color(vqsvUiLayout.widget(37), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 38, VqsvPanelRuntime.taskProgressText(scene, this.taskTab), VqsvPanelRuntime.color(vqsvUiLayout.widget(38), 0xFFFFFF));
        VqsvPanelRuntime.drawTaskScrollbar(graphics2D, vqsvUiLayout, list.size(), n);
    }

    private void renderTaskMap(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        TaskRouteHint taskRouteHint = this.taskRouteHint(scene);
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        graphics2D.setColor(new Color(472902));
        graphics2D.fillRect(0, 0, 240, 320);
        VqsvPanelRuntime.drawTaskMapBackdrop(graphics2D);
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, 113, 14, 7);
        VqsvPanelRuntime.drawTaskMapLine(graphics2D, uiFont, "B\u1ea2N \u0110\u1ed2 NHI\u1ec6M V\u1ee4", 62, 11, 0xFFFFFF);
        VqsvPanelRuntime.drawTaskMapMarquee(graphics2D, uiFont, this.taskMapTitle, 62, 27, 158, 16772981, this.openedTicks);
        VqsvPanelRuntime.drawTaskMapLocationCard(graphics2D, uiFont, spriteAnimator, 12, 52, 104, 38, "B\u1ea0N \u0110ANG \u1ede", taskRouteHint.currentLabel, 18, 1473729);
        VqsvPanelRuntime.drawTaskMapLocationCard(graphics2D, uiFont, spriteAnimator, 124, 52, 104, 38, "\u0110I\u1ec2M \u0110\u1ebeN", taskRouteHint.targetLabel, 21, 12947737);
        VqsvPanelRuntime.drawTaskRouteBlocks(graphics2D, uiFont, spriteAnimator, taskRouteHint, this.openedTicks);
        graphics2D.setColor(new Color(743016));
        graphics2D.fillRoundRect(10, 228, 220, 43, 8, 8);
        graphics2D.setColor(new Color(6671058));
        graphics2D.drawRoundRect(10, 228, 220, 43, 8, 8);
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, taskRouteHint.currentIndex == taskRouteHint.targetIndex ? 75 : 22, 17, 238);
        VqsvPanelRuntime.drawTaskMapLine(graphics2D, uiFont, taskRouteHint.currentIndex == taskRouteHint.targetIndex ? "\u0110\u00c3 \u0110\u1ebeN N\u01a0I" : "B\u01af\u1edaC TI\u1ebeP THEO", 43, 234, 10482929);
        VqsvPanelRuntime.drawTaskMapTwoLineLabel(graphics2D, uiFont, taskRouteHint.nextLabel, 43, 248, 174, 0xFFFFFF);
        graphics2D.setColor(new Color(539467));
        graphics2D.fillRoundRect(74, 278, 92, 25, 8, 8);
        graphics2D.setColor(new Color(7462115));
        graphics2D.drawRoundRect(74, 278, 92, 25, 8, 8);
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, 87, 87, 287);
        VqsvPanelRuntime.drawTaskMapCentered(graphics2D, uiFont, "Quay l\u1ea1i", 74, 285, 92, 0xFFFFFF);
    }

    private static void drawTaskMapBackdrop(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(204331));
        graphics2D.fillRoundRect(5, 4, 230, 304, 13, 13);
        graphics2D.setColor(new Color(881024));
        graphics2D.fillRoundRect(7, 6, 226, 300, 11, 11);
        graphics2D.setColor(new Color(6017239));
        graphics2D.drawRoundRect(7, 6, 226, 300, 11, 11);
        graphics2D.setColor(new Color(611173));
        graphics2D.fillRoundRect(9, 8, 222, 41, 9, 9);
        graphics2D.setColor(new Color(11069926));
        graphics2D.drawLine(12, 48, 228, 48);
        graphics2D.setColor(new Color(12049865));
        graphics2D.fillRoundRect(9, 93, 222, 132, 9, 9);
        graphics2D.setColor(new Color(9619901));
        graphics2D.fillOval(18, 102, 76, 47);
        graphics2D.fillOval(72, 121, 96, 55);
        graphics2D.fillOval(143, 101, 76, 51);
        graphics2D.fillOval(33, 168, 91, 48);
        graphics2D.fillOval(126, 167, 91, 48);
        graphics2D.setColor(new Color(7911605));
        for (int i = 104; i <= 214; i += 18) {
            graphics2D.drawArc(13, i, 30, 8, 15, 150);
            graphics2D.drawArc(196, i + 5, 25, 7, 15, 150);
        }
        graphics2D.setColor(new Color(15135960));
        graphics2D.drawRoundRect(9, 93, 222, 132, 9, 9);
    }

    private static void drawTaskMapLocationCard(Graphics2D graphics2D, UiFont uiFont, SpriteAnimator spriteAnimator, int n, int n2, int n3, int n4, String string, String string2, int n5, int n6) {
        graphics2D.setColor(new Color(405054));
        graphics2D.fillRoundRect(n + 2, n2 + 2, n3, n4, 7, 7);
        graphics2D.setColor(new Color(15268847));
        graphics2D.fillRoundRect(n, n2, n3, n4, 7, 7);
        graphics2D.setColor(new Color(n6));
        graphics2D.fillRoundRect(n, n2, n3, 13, 7, 7);
        graphics2D.fillRect(n, n2 + 7, n3, 6);
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n5, n + 5, n2 + 2);
        VqsvPanelRuntime.drawTaskMapLine(graphics2D, uiFont, string, n + 20, n2 + 2, 0xFFFFFF);
        VqsvPanelRuntime.drawTaskMapTwoLineLabel(graphics2D, uiFont, string2, n + 5, n2 + 16, n3 - 10, 1527129);
    }

    private static void drawTaskRouteBlocks(Graphics2D graphics2D, UiFont uiFont, SpriteAnimator spriteAnimator, TaskRouteHint taskRouteHint, int n) {
        int n2;
        Stroke stroke = graphics2D.getStroke();
        graphics2D.setStroke(new BasicStroke(3.0f, 1, 1));
        graphics2D.setColor(new Color(5672841));
        for (int[] nArray : TASK_ROUTE_LINKS) {
            VqsvPanelRuntime.drawTaskRouteLink(graphics2D, nArray[0], nArray[1]);
        }
        graphics2D.setStroke(new BasicStroke(5.0f, 1, 1));
        graphics2D.setColor(new Color(1464941));
        for (n2 = 0; n2 < taskRouteHint.path.length - 1; ++n2) {
            VqsvPanelRuntime.drawTaskRouteLink(graphics2D, taskRouteHint.path[n2], taskRouteHint.path[n2 + 1]);
        }
        graphics2D.setStroke(new BasicStroke(2.0f, 1, 1));
        graphics2D.setColor(new Color(16770936));
        for (n2 = 0; n2 < taskRouteHint.path.length - 1; ++n2) {
            VqsvPanelRuntime.drawTaskRouteLink(graphics2D, taskRouteHint.path[n2], taskRouteHint.path[n2 + 1]);
        }
        graphics2D.setStroke(stroke);
        for (n2 = 0; n2 < TASK_ROUTE_NODES.length; ++n2) {
            int n3;
            boolean bl;
            TaskMapNode taskMapNode = TASK_ROUTE_NODES[n2];
            int n4 = n2 == taskRouteHint.currentIndex ? 1 : 0;
            boolean bl2 = n2 == taskRouteHint.targetIndex;
            boolean bl3 = n2 == taskRouteHint.nextIndex;
            boolean bl4 = bl = VqsvPanelRuntime.indexIn(taskRouteHint.path, n2) >= 0;
            int n5 = n4 != 0 ? 1342914 : (bl2 ? 12618774 : (bl3 ? 1475685 : (n3 = bl ? 3571591 : 5602681)));
            int n6 = n4 != 0 ? 0xFFFFFF : (bl2 ? 16772981 : (bl3 ? 10747856 : (bl ? 13957087 : 10406594)));
            graphics2D.setColor(new Color(1526864));
            graphics2D.fillRoundRect(taskMapNode.x + 2, taskMapNode.y + 3, 40, 22, 8, 8);
            graphics2D.setColor(new Color(n3));
            graphics2D.fillRoundRect(taskMapNode.x, taskMapNode.y, 40, 22, 8, 8);
            graphics2D.setColor(new Color(n6));
            graphics2D.drawRoundRect(taskMapNode.x, taskMapNode.y, 40, 22, 8, 8);
            if ((n4 != 0 || bl2 || bl3) && n / 8 % 2 == 0) {
                graphics2D.drawRoundRect(taskMapNode.x - 2, taskMapNode.y - 2, 44, 26, 10, 10);
            }
            int n7 = taskMapNode.y + 5;
            for (String string : taskMapNode.lines) {
                VqsvPanelRuntime.drawTaskMapCentered(graphics2D, uiFont, string, taskMapNode.x + 2, n7, 36, n4 != 0 || bl2 || bl3 ? 0xFFFFFF : 15202280);
                n7 += 11;
            }
            if (n4 != 0) {
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, 18, taskMapNode.x + 40 - 7, taskMapNode.y - 5);
                continue;
            }
            if (bl2) {
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, 21, taskMapNode.x + 40 - 6, taskMapNode.y - 4);
                continue;
            }
            if (!bl3) continue;
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, 22, taskMapNode.x + 40 - 11, taskMapNode.y - 2);
        }
    }

    private static void drawTaskRouteLink(Graphics2D graphics2D, int n, int n2) {
        TaskMapNode taskMapNode = TASK_ROUTE_NODES[n];
        TaskMapNode taskMapNode2 = TASK_ROUTE_NODES[n2];
        graphics2D.drawLine(taskMapNode.x + 20, taskMapNode.y + 11, taskMapNode2.x + 20, taskMapNode2.y + 11);
    }

    private TaskRouteHint taskRouteHint(VqsvGameRuntime.Scene scene) {
        String string;
        int n = VqsvPanelRuntime.taskRouteNodeIndex(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex);
        int n2 = this.taskTargetNodeIndex();
        int[] nArray = VqsvPanelRuntime.routePath(n, n2);
        int n3 = VqsvPanelRuntime.nextRouteNode(nArray, n, n2);
        String string2 = n == 20 ? VqsvPanelRuntime.sceneRoomRouteLabel(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex) : VqsvPanelRuntime.TASK_ROUTE_NODES[n].label;
        String string3 = string = n2 == 20 ? this.taskTargetLabelFallback() : VqsvPanelRuntime.TASK_ROUTE_NODES[n2].label;
        String string4 = n == n2 ? "\u0110ang \u1edf \u0111\u00fang khu v\u1ef1c" : (n == 20 || n2 == 20 ? "Ch\u01b0a \u0111\u1ecbnh tuy\u1ebfn ph\u00f2ng n\u00e0y" : VqsvPanelRuntime.TASK_ROUTE_NODES[n3].label);
        return new TaskRouteHint(n, n2, n3, nArray, string2, string, string4);
    }

    private int taskTargetNodeIndex() {
        int n;
        String string = (this.taskMapTitle + " " + this.taskMapDetail).toLowerCase();
        if (this.taskMapReturnTab == 0 && (n = VqsvPanelRuntime.mainTaskTargetNodeIndex(this.taskMapNumber)) != 20) {
            return n;
        }
        if (string.contains("bunny") || string.contains("th\u1ecf di l\u1eb7c") || string.contains("\u0111\u01b0\u1eddng nh\u1ecf ph\u00eda \u0111\u00f4ng")) {
            return 1;
        }
        if (string.contains("\u0111\u01b0\u1eddng nh\u1ecf ph\u00eda nam")) {
            return 2;
        }
        if (string.contains("h\u1eafc long th\u1ea7n")) {
            return 19;
        }
        if (string.contains("ph\u01b0\u1ee3ng ho\u00e0ng") || string.contains("truy \u1ee9c chi s\u00e2m")) {
            return 18;
        }
        if (string.contains("\u0111\u1ecba lao h\u1eafc th\u1ea1ch") || string.contains("h\u1eafc tinh th\u1ea1ch")) {
            return 16;
        }
        if (string.contains("h\u1eafc th\u1ea1ch \u0111\u1ea1o qu\u00e1n")) {
            return 15;
        }
        if (string.contains("h\u1eafc th\u1ea1ch")) {
            return 14;
        }
        if (string.contains("m\u1ecf qu\u1eb7ng") || string.contains("qu\u1eb7ng m\u1ecf")) {
            return 17;
        }
        if (string.contains("ni\u00eam th\u1ed5 \u0111\u1ea1o qu\u00e1n") || string.contains("ni\u00eam th\u1ed5 \u0111\u1ea1o qu\u00e1n")) {
            return 13;
        }
        if (string.contains("phi kh\u00f4ng \u0111\u0129nh")) {
            return 12;
        }
        if (string.contains("khu ch\u1ee3 ph\u00eda nam")) {
            return 11;
        }
        if (string.contains("trung t\u00e2m ni\u00eam th\u1ed5") || string.contains("ni\u00eam th\u1ed5 th\u00e0nh")) {
            return 10;
        }
        if (string.contains("b\u1ebfn t\u00e0u ph\u00eda \u0111\u00f4ng")) {
            return 9;
        }
        if (string.contains("nguy\u00ean m\u1ed9c \u0111\u1ea1o qu\u00e1n")) {
            return 8;
        }
        if (string.contains("nguy\u00ean m\u1ed9c")) {
            return 7;
        }
        if (string.contains("b\u00edch th\u1ee7y \u0111\u1ea1o qu\u00e1n")) {
            return 6;
        }
        if (string.contains("b\u00edch th\u1ee7y")) {
            return 5;
        }
        if (string.contains("b\u1ebfn t\u00e0u")) {
            return 4;
        }
        if (string.contains("th\u1ee7y m\u1ed9c")) {
            return 0;
        }
        return 20;
    }

    private static int taskRouteNodeIndex(int n, int n2) {
        if (n == 1) {
            switch (n2) {
                case 0: {
                    return 0;
                }
                case 1: {
                    return 1;
                }
                case 2: {
                    return 2;
                }
                case 3: {
                    return 3;
                }
                case 4: 
                case 5: 
                case 6: {
                    return 4;
                }
            }
            return 20;
        }
        if (n == 2) {
            return n2 >= 0 && n2 <= 7 ? 5 : 20;
        }
        if (n == 3 && n2 >= 0 && n2 <= 7) {
            return 7;
        }
        if (n == 4) {
            switch (n2) {
                case 0: 
                case 1: {
                    return 9;
                }
                case 2: 
                case 3: 
                case 4: {
                    return 17;
                }
                case 5: {
                    return 10;
                }
                case 6: 
                case 7: {
                    return 11;
                }
                case 8: {
                    return 12;
                }
                case 9: 
                case 10: 
                case 11: 
                case 12: {
                    return 14;
                }
            }
            return 20;
        }
        if (n == 5) {
            switch (n2) {
                case 0: 
                case 1: 
                case 2: 
                case 3: 
                case 5: 
                case 6: {
                    return 14;
                }
                case 4: {
                    return 16;
                }
            }
            return 20;
        }
        if (n == 6) {
            return n2 == 0 || n2 == 1 ? 19 : 20;
        }
        if (n == 7 || n == 8) {
            return 20;
        }
        if (n == 9) {
            switch (n2) {
                case 0: {
                    return 6;
                }
                case 1: {
                    return 8;
                }
                case 2: 
                case 3: {
                    return 13;
                }
                case 4: 
                case 5: {
                    return 15;
                }
                case 6: {
                    return 19;
                }
                case 7: {
                    return 20;
                }
            }
            return 20;
        }
        if (n == 10) {
            return n2 == 13 || n2 == 14 ? 18 : 20;
        }
        if (n == 11) {
            switch (n2) {
                case 0: 
                case 1: 
                case 12: 
                case 13: 
                case 16: {
                    return 7;
                }
                case 17: 
                case 18: 
                case 19: 
                case 20: 
                case 21: 
                case 22: {
                    return 10;
                }
                case 23: 
                case 24: 
                case 25: 
                case 26: 
                case 27: {
                    return 14;
                }
                case 3: 
                case 4: 
                case 5: 
                case 6: 
                case 7: 
                case 28: {
                    return 18;
                }
                case 8: 
                case 9: 
                case 10: 
                case 11: 
                case 14: {
                    return 5;
                }
            }
            return 20;
        }
        for (int i = 0; i < TASK_ROUTE_NODES.length; ++i) {
            if (VqsvPanelRuntime.TASK_ROUTE_NODES[i].sceneId != n || VqsvPanelRuntime.TASK_ROUTE_NODES[i].roomIndex != n2) continue;
            return i;
        }
        return 20;
    }

    private static int mainTaskTargetNodeIndex(int n) {
        switch (n) {
            case 1: {
                return 1;
            }
            case 2: {
                return 0;
            }
            case 3: 
            case 4: 
            case 5: 
            case 6: 
            case 7: 
            case 10: {
                return 5;
            }
            case 8: 
            case 9: {
                return 6;
            }
            case 11: {
                return 5;
            }
            case 12: {
                return 3;
            }
            case 13: 
            case 17: {
                return 8;
            }
            case 14: 
            case 15: 
            case 16: 
            case 18: {
                return 7;
            }
            case 19: {
                return 9;
            }
            case 20: 
            case 24: {
                return 10;
            }
            case 21: {
                return 11;
            }
            case 22: {
                return 13;
            }
            case 23: 
            case 33: {
                return 12;
            }
            case 25: 
            case 27: {
                return 14;
            }
            case 26: 
            case 28: {
                return 15;
            }
            case 29: {
                return 16;
            }
            case 30: 
            case 31: {
                return 18;
            }
            case 32: {
                return 19;
            }
            case 34: 
            case 37: 
            case 40: 
            case 42: {
                return 18;
            }
            case 47: 
            case 48: {
                return 17;
            }
        }
        return 20;
    }

    private String taskTargetLabelFallback() {
        Matcher matcher = Pattern.compile("\\[([^\\]]+)\\]").matcher(this.taskMapDetail);
        if (matcher.find()) {
            return VqsvPanelRuntime.stripTaskMarkup(matcher.group(1));
        }
        String string = VqsvPanelRuntime.stripTaskMarkup(this.taskMapDetail);
        return string.isEmpty() ? "Ch\u01b0a \u0111\u1ecbnh tuy\u1ebfn" : string;
    }

    private static String stripTaskMarkup(String string) {
        return string == null ? "" : string.replace("#0", "").replace("#1", "").replace("#2", "").replace("[", "").replace("]", "").trim();
    }

    private static String sceneRoomRouteLabel(int n, int n2) {
        return "Scene " + n + " ph\u00f2ng " + n2;
    }

    private static int[] routePath(int n, int n2) {
        int n3;
        int n4;
        if (n == 20 || n2 == 20) {
            return new int[]{n};
        }
        int n5 = TASK_ROUTE_NODES.length;
        int[] nArray = new int[n5];
        boolean[] blArray = new boolean[n5];
        int[] nArray2 = new int[n5];
        for (n4 = 0; n4 < n5; ++n4) {
            nArray[n4] = -1;
        }
        n4 = 0;
        int n6 = 0;
        nArray2[n6++] = n;
        blArray[n] = true;
        while (n4 < n6 && (n3 = nArray2[n4++]) != n2) {
            for (int[] nArray3 : TASK_ROUTE_LINKS) {
                int n7 = -1;
                if (nArray3[0] == n3) {
                    n7 = nArray3[1];
                } else if (nArray3[1] == n3) {
                    n7 = nArray3[0];
                }
                if (n7 < 0 || blArray[n7]) continue;
                blArray[n7] = true;
                nArray[n7] = n3;
                nArray2[n6++] = n7;
            }
        }
        if (!blArray[n2]) {
            return new int[]{n, n2};
        }
        n3 = 1;
        int n8 = n2;
        while (n8 != n) {
            ++n3;
            n8 = nArray[n8];
        }
        int[] nArray4 = new int[n3];
        int n9 = n2;
        for (int i = n3 - 1; i >= 0; --i) {
            nArray4[i] = n9;
            n9 = nArray[n9];
        }
        return nArray4;
    }

    private static int nextRouteNode(int[] nArray, int n, int n2) {
        if (n == n2 || nArray.length <= 1 || n2 == 20) {
            return n;
        }
        return nArray[1];
    }

    private static int indexIn(int[] nArray, int n) {
        for (int i = 0; i < nArray.length; ++i) {
            if (nArray[i] != n) continue;
            return i;
        }
        return -1;
    }

    private void tickSourcePetBank(VqsvGameRuntime.Scene scene) {
        int n = this.selected;
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, SOURCE_PET_BANK_LABELS.length - 1);
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, SOURCE_PET_BANK_LABELS.length - 1);
        } else {
            if (scene.keyBack) {
                this.close(scene);
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.E shop.ui back source pet bank -> world");
                return;
            }
            if (scene.key0) {
                if (this.selected == 0) {
                    this.visible = false;
                    scene.openSourcePetBankDepositPetstate();
                    scene.session.story.trace().add("PORTED/PARTIAL panel game.k.E shop.ui confirm b=0 c=0 o.a(7) close shop.ui -> petstate.ui action=G\u1edfi l\u1ea1i");
                    return;
                }
                this.visible = false;
                if (this.selected == 1) {
                    scene.openSourcePetBankWithdrawPetstate();
                } else {
                    scene.openSourcePetBankReleasePetstate();
                }
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.E shop.ui confirm b=" + this.selected + " label=" + SOURCE_PET_BANK_LABELS[this.selected] + " o.a(15) close shop.ui -> bank petstate.ui");
                return;
            }
        }
        if (this.selected != n) {
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.k.E shop.ui key selected=" + this.selected + " label=" + SOURCE_PET_BANK_LABELS[this.selected]);
        }
    }

    private void tickSourceWorldShop(VqsvGameRuntime.Scene scene) {
        int n = this.selected;
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, SOURCE_WORLD_SHOP_LABELS.length - 1);
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, SOURCE_WORLD_SHOP_LABELS.length - 1);
        } else {
            if (scene.keyBack || scene.key0 && this.selected == 3) {
                this.close(scene);
                this.portableShopReturnToSourceWorldShop = false;
                scene.session.story.trace().add("PORTED source game.k.G shop.ui exit selected=" + this.selected + " -> world state0");
                return;
            }
            if (scene.key0) {
                if (this.selected == 0) {
                    this.openPortableShopBuy(scene, this.shopTable, this.shopBucket, "PORTED source game.k.G shop.ui buy selected=0 route=[" + this.shopTable + "," + this.shopBucket + "] -> game.l state2 shopbuy.ui");
                    this.portableShopReturnToSourceWorldShop = true;
                    return;
                }
                if (this.selected == 1) {
                    this.openSourceWorldShopSell(scene);
                    return;
                }
                if (this.selected == 2) {
                    this.openSourceWorldShopRecover(scene);
                    return;
                }
            }
        }
        if (this.selected != n) {
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED source game.k.G shop.ui key selected=" + this.selected + " label=" + SOURCE_WORLD_SHOP_LABELS[this.selected]);
        }
    }

    private void openSourceWorldShopSell(VqsvGameRuntime.Scene scene) {
        this.mode = Mode.SOURCE_WORLD_SHOP_SELL;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        this.sourceSellItemId = -1;
        this.sourceSellQuantity = 1;
        this.sourceSellTotal = 0;
        this.sourceSellCurrency = 0;
        this.updateSourceSellSelectedLabel(scene);
        scene.session.story.trace().add("PORTED source game.k.G shop.ui sell selected=1 -> state3 game.k.O shopbuy.ui rows=" + VqsvPanelRuntime.sourceWorldShopSellRows(scene).size());
    }

    private void tickSourceWorldShopSell(VqsvGameRuntime.Scene scene) {
        List<SourceSellRow> list = VqsvPanelRuntime.sourceWorldShopSellRows(scene);
        int n = list.size();
        int n2 = this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, n - 1));
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, Math.max(0, n - 1));
            this.keepSelectedVisible(n);
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, Math.max(0, n - 1));
            this.keepSelectedVisible(n);
        } else {
            if (scene.keyBack) {
                this.mode = Mode.SOURCE_WORLD_SHOP;
                this.selected = 1;
                this.listScroll = 0;
                this.openedTicks = 0;
                this.sourceSellSelectedLabel = "B\u00e1n ra";
                scene.session.story.trace().add("PORTED source game.k.P shopbuy.ui back -> state1 game.k.F shop.ui selected=1");
                return;
            }
            if (scene.key0 && !list.isEmpty()) {
                this.openSourceWorldShopSellConfirm(scene, list.get(this.selected));
                return;
            }
        }
        this.updateSourceSellSelectedLabel(scene);
        if (this.selected != n2) {
            this.openedTicks = 0;
            SourceSellRow sourceSellRow = list.get(this.selected);
            scene.session.story.trace().add("PORTED source game.k.P shopbuy.ui key selected=" + this.selected + " item=" + sourceSellRow.item.id + " count=" + sourceSellRow.count + " unitPrice=" + sourceSellRow.unitPrice);
        }
    }

    private void openSourceWorldShopSellConfirm(VqsvGameRuntime.Scene scene, SourceSellRow sourceSellRow) {
        WorldItemShopService.Quote quote = WORLD_ITEM_SHOP_SERVICE.quote(sourceSellRow != null, sourceSellRow == null ? -1 : sourceSellRow.item.id, 1, sourceSellRow == null ? 0 : sourceSellRow.sourcePrice, sourceSellRow == null ? 0 : sourceSellRow.count);
        if (quote.outcome != WorldItemShopService.QuoteOutcome.READY) {
            return;
        }
        this.sourceSellItemId = quote.itemId;
        this.sourceSellQuantity = quote.quantity;
        this.sourceSellTotal = quote.total;
        this.sourceSellCurrency = sourceSellRow.currency;
        this.sourceSellSelectedLabel = sourceSellRow.item.name;
        this.mode = Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM;
        this.openedTicks = 0;
        scene.session.story.trace().add("PORTED source game.k.P sell open msgyn.ui item=" + this.sourceSellItemId + " qty=" + this.sourceSellQuantity + " unitPrice=" + quote.unitPrice + " total=" + this.sourceSellTotal);
    }

    private void tickSourceWorldShopSellConfirm(VqsvGameRuntime.Scene scene) {
        SourceSellRow sourceSellRow = VqsvPanelRuntime.sourceWorldShopSellRowById(scene, this.sourceSellItemId);
        if (sourceSellRow == null) {
            this.closeSourceWorldShopSellConfirm(scene, "missing row");
            return;
        }
        if (scene.keyLeft) {
            --this.sourceSellQuantity;
            if (this.sourceSellQuantity <= 0) {
                this.sourceSellQuantity = sourceSellRow.count;
            }
            this.syncSourceWorldShopSellConfirm(sourceSellRow);
            scene.session.story.trace().add("PORTED source game.k.P sell msgyn.ui key=16400 item=" + this.sourceSellItemId + " qty=" + this.sourceSellQuantity + " total=" + this.sourceSellTotal);
            return;
        }
        if (scene.keyRight) {
            ++this.sourceSellQuantity;
            if (this.sourceSellQuantity > sourceSellRow.count) {
                this.sourceSellQuantity = 1;
            }
            this.syncSourceWorldShopSellConfirm(sourceSellRow);
            scene.session.story.trace().add("PORTED source game.k.P sell msgyn.ui key=32832 item=" + this.sourceSellItemId + " qty=" + this.sourceSellQuantity + " total=" + this.sourceSellTotal);
            return;
        }
        if (scene.keyBack) {
            this.closeSourceWorldShopSellConfirm(scene, "back");
            return;
        }
        if (scene.key0) {
            this.commitSourceWorldShopSell(scene, sourceSellRow);
        }
    }

    private void syncSourceWorldShopSellConfirm(SourceSellRow sourceSellRow) {
        WorldItemShopService.Quote quote = WORLD_ITEM_SHOP_SERVICE.quote(true, sourceSellRow.item.id, this.sourceSellQuantity, sourceSellRow.sourcePrice, sourceSellRow.count);
        this.sourceSellQuantity = quote.quantity;
        this.sourceSellTotal = quote.total;
    }

    private void commitSourceWorldShopSell(VqsvGameRuntime.Scene scene, SourceSellRow sourceSellRow) {
        int n = this.sourceSellItemId;
        int n2 = this.sourceSellQuantity;
        WorldItemShopService.SellResult sellResult = WORLD_ITEM_SHOP_SERVICE.sell(sourceSellRow != null, n, n2, sourceSellRow == null ? 0 : sourceSellRow.sourcePrice, VqsvSourceOps.sourceItemTableMaterialInventoryId(n), scene.session.inventory.bagItems, scene.session.inventory.materialItems, scene.session.inventory.currency);
        if (sellResult.outcome != WorldItemShopService.SellOutcome.SOLD) {
            this.closeSourceWorldShopSellConfirm(scene, "invalid commit");
            return;
        }
        scene.session.story.trace().add("PORTED source game.k.P sell commit item=" + n + " qty=" + sellResult.quote.quantity + " sourcePrice=" + sourceSellRow.sourcePrice + " unitPrice=" + sellResult.quote.unitPrice + " total=" + sellResult.quote.total + " count=" + sellResult.quote.currentCount + "->" + sellResult.countAfter + " money=" + sellResult.moneyBefore + "->" + sellResult.moneyAfter);
        this.closeSourceWorldShopSellConfirm(scene, "sold");
    }

    private void closeSourceWorldShopSellConfirm(VqsvGameRuntime.Scene scene, String string) {
        this.mode = Mode.SOURCE_WORLD_SHOP_SELL;
        this.sourceSellItemId = -1;
        this.sourceSellQuantity = 1;
        this.sourceSellTotal = 0;
        this.sourceSellCurrency = 0;
        List<SourceSellRow> list = VqsvPanelRuntime.sourceWorldShopSellRows(scene);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, list.size() - 1));
        this.keepSelectedVisible(list.size());
        this.openedTicks = 0;
        this.updateSourceSellSelectedLabel(scene);
        scene.session.story.trace().add("PORTED source game.k.P close msgyn.ui refresh shopbuy.ui rows=" + list.size() + " reason=" + string);
    }

    private void updateSourceSellSelectedLabel(VqsvGameRuntime.Scene scene) {
        List<SourceSellRow> list = VqsvPanelRuntime.sourceWorldShopSellRows(scene);
        this.sourceSellSelectedLabel = list.isEmpty() ? "B\u00e1n ra" : list.get((int)VqsvPanelRuntime.clamp((int)this.selected, (int)0, (int)(list.size() - 1))).item.name;
    }

    private void openSourceWorldShopRecover(VqsvGameRuntime.Scene scene) {
        WorldPetRecoveryService.Quote quote = WORLD_PET_RECOVERY_SERVICE.quote(scene.session.pets.roster, this.sourceWorldShopRecoveryPort(scene));
        if (quote.outcome == WorldPetRecoveryService.QuoteOutcome.NO_RECOVERY_NEEDED) {
            this.sourceRecoveryCost = -1;
            this.selected = 2;
            scene.text = TextBox.msgWarm("To\u00e0n b\u1ed9 tr\u1ea1ng th\u00e1i \u0111\u00e3 \u0111\u1ea7y, kh\u00f4ng c\u1ea7n kh\u00f4i ph\u1ee5c", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED source game.k.G recovery quote=-1 -> warning; shop.ui selected=2; no mutation");
            return;
        }
        this.sourceRecoveryCost = quote.cost;
        this.mode = Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        scene.session.story.trace().add("PORTED source game.k.G recovery open msgRecover.ui cost=" + this.sourceRecoveryCost + " money=" + scene.session.inventory.currency.money + " pets=" + scene.session.pets.roster.size());
    }

    private void tickSourceWorldShopRecoverConfirm(VqsvGameRuntime.Scene scene) {
        if (scene.keyBack) {
            this.closeSourceWorldShopRecoverConfirm(scene, "back");
            return;
        }
        if (!scene.key0) {
            return;
        }
        WorldPetRecoveryService.RecoveryResult recoveryResult = WORLD_PET_RECOVERY_SERVICE.recover(scene.session.pets.roster, scene.session.inventory.currency, this.sourceWorldShopRecoveryPort(scene));
        if (recoveryResult.outcome == WorldPetRecoveryService.RecoveryOutcome.INSUFFICIENT_MONEY) {
            scene.text = TextBox.msgWarm("Kim ti\u1ec1n ch\u01b0a \u0111\u1ee7", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED source game.k.G recovery insufficient cost=" + recoveryResult.quote.cost + " money=" + recoveryResult.moneyBefore + " -> no mutation");
            this.closeSourceWorldShopRecoverConfirm(scene, "insufficient money");
            return;
        }
        if (recoveryResult.outcome == WorldPetRecoveryService.RecoveryOutcome.NO_RECOVERY_NEEDED) {
            scene.text = TextBox.msgWarm("To\u00e0n b\u1ed9 tr\u1ea1ng th\u00e1i \u0111\u00e3 \u0111\u1ea7y, kh\u00f4ng c\u1ea7n kh\u00f4i ph\u1ee5c", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED source game.k.G recovery re-quote=-1 -> warning; no mutation");
            this.closeSourceWorldShopRecoverConfirm(scene, "no recovery needed");
            return;
        }
        scene.text = TextBox.msgWarm("Ba l\u00f4 s\u1ee7ng v\u1eadt tr\u1ea1ng th\u00e1i to\u00e0n b\u1ed9 kh\u00f4i ph\u1ee5c", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        scene.session.story.trace().add("PORTED source game.k.G recovery commit cost=" + recoveryResult.quote.cost + " money=" + recoveryResult.moneyBefore + "->" + recoveryResult.moneyAfter + " pets=" + recoveryResult.petsRecovered + " refreshOps=" + scene.session.pets.refreshOperations);
        this.beginSourceWorldShopRecoverySave(scene);
    }

    private void beginSourceWorldShopRecoverySave(VqsvGameRuntime.Scene scene) {
        this.mode = Mode.SAVE;
        this.selected = 2;
        this.listScroll = 0;
        this.openedTicks = 0;
        this.sourceRecoveryCost = -1;
        this.sourceRecoverySavePhase = 1;
        this.savePhase = 1;
        this.saveMessage = "";
        scene.session.story.trace().add("PORTED source game.k.G recovery f=3 close msgRecover.ui; await recovery-success openbox -> source post-recovery save owner");
    }

    private void tickSourceWorldShopRecoverySave(VqsvGameRuntime.Scene scene) {
        if (this.sourceRecoverySavePhase == 1) {
            this.sourceRecoverySavePhase = 2;
            this.saveMessage = "\u0110ang l\u01b0u...";
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED source game.k.G recovery f=3->4 success notice closed; msgtip.ui text=Dang luu...");
            return;
        }
        if (this.sourceRecoverySavePhase == 2) {
            VqsvSaveRuntime.SaveResult saveResult = VqsvSaveRuntime.save(scene, VqsvSaveRuntime.SaveRequest.manual("world-shop-recovery"));
            this.sourceRecoverySavePhase = saveResult.success ? 3 : 4;
            this.saveMessage = saveResult.success ? "L\u01b0u th\u00e0nh c\u00f4ng" : "L\u01b0u th\u1ea5t b\u1ea1i";
            scene.session.story.trace().add((String)(saveResult.success ? "PORTED source game.k.G recovery f=4->5 canonical save success" : "PENDING source game.k.G recovery canonical save failed error=" + saveResult.detail));
            return;
        }
        if (!scene.key0 && !scene.keyBack) {
            return;
        }
        boolean bl = this.sourceRecoverySavePhase == 3;
        this.sourceRecoverySavePhase = 0;
        this.savePhase = 0;
        this.saveMessage = "";
        this.mode = Mode.SOURCE_WORLD_SHOP;
        this.selected = 2;
        this.listScroll = 0;
        this.openedTicks = 0;
        scene.session.story.trace().add("PORTED source game.k.G recovery save result acknowledged success=" + bl + " -> shop.ui selected=2; recovery transaction not replayed");
    }

    private void closeSourceWorldShopRecoverConfirm(VqsvGameRuntime.Scene scene, String string) {
        this.mode = Mode.SOURCE_WORLD_SHOP;
        this.selected = 2;
        this.listScroll = 0;
        this.openedTicks = 0;
        this.sourceRecoveryCost = -1;
        this.sourceRecoverySavePhase = 0;
        scene.session.story.trace().add("PORTED source game.k.G close msgRecover.ui -> shop.ui selected=2 reason=" + string);
    }

    private WorldPetRecoveryService.PetRecoveryPort sourceWorldShopRecoveryPort(final VqsvGameRuntime.Scene scene) {
        return new WorldPetRecoveryService.PetRecoveryPort(){
            {
                Objects.requireNonNull(vqsvPanelRuntime);
            }

            @Override
            public int maxHp(PetState petState) {
                return PetSourceAdapter.maxHp(petState);
            }

            @Override
            public void recoverFull(PetState petState) {
                PetSourceAdapter.reviveFull(petState);
                ++scene.session.pets.refreshOperations;
            }
        };
    }

    private void tickPortableShop(VqsvGameRuntime.Scene scene) {
        int n = this.selected;
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, PORTABLE_SHOP_LABELS.length - 1);
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, PORTABLE_SHOP_LABELS.length - 1);
        } else {
            if (scene.keyBack) {
                this.mode = Mode.GAMEMENU;
                this.selected = 0;
                this.resetGameMenuViewport();
                this.openedTicks = 0;
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.aD bodyShop.ui back -> P=6 gamemenu.ui selected=0");
                return;
            }
            if (scene.key0) {
                if (this.selected == 0) {
                    this.openPortableShopBuy(scene, 4, (byte)0, "PORTED/PARTIAL panel game.k.aD bodyShop.ui confirm c=0 -> P=26 game.k.a(4,0) shopbuy.ui");
                    return;
                }
                if (this.selected == 1) {
                    this.openPortableShopServiceConfirm(scene, 4);
                    return;
                }
                if (this.selected == 2) {
                    this.openFashionShop(scene);
                    return;
                }
                if (this.selected == 3) {
                    this.openPortableShopBuy(scene, 3, (byte)2, "PC_BRIDGE panel game.k.aD bodyShop.ui confirm c=material -> game.k.a(3,(byte)2) shopbuy.ui");
                    return;
                }
                scene.text = TextBox.msgWarm("Ch\u1ee9c n\u0103ng c\u00f2n ch\u01b0a m\u1edf", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                scene.session.story.trace().add("PARTIAL panel game.k.aD bodyShop.ui premium branch c=" + this.selected + " not ported in portable shop item slice");
                return;
            }
        }
        if (this.selected != n) {
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.k.aD bodyShop.ui key selected=" + this.selected + " description=" + VqsvPanelRuntime.portableShopDescription(scene, this.selected));
        }
    }

    private void tickSourceEastWharf(VqsvGameRuntime.Scene scene) {
        String[] stringArray = this.sourceWharfLabels();
        int n = this.selected;
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, stringArray.length - 1);
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, stringArray.length - 1);
        } else {
            if (scene.keyBack || scene.key0 && this.selected == stringArray.length - 1) {
                this.close(scene);
                scene.session.story.trace().add("PORTED source game.k.aP wharf exit Q=" + this.sourceWharfIndex + " selected=" + this.selected + " -> world state0");
                return;
            }
            if (scene.key0) {
                int[] nArray = SOURCE_WHARF_ROUTES[this.sourceWharfIndex][this.selected];
                boolean bl = scene.session.story.eventState.sourceEventStateComplete(nArray[0], nArray[1], nArray[2]);
                if (!bl) {
                    this.showClosedWaterRoute(scene, this.selected, false, true);
                    return;
                }
                this.travelSourceWharfRoute(scene, nArray, stringArray[this.selected]);
                return;
            }
        }
        if (this.selected != n) {
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED source game.k.aP wharf key Q=" + this.sourceWharfIndex + " selected=" + this.selected + " label=" + stringArray[this.selected]);
        }
    }

    private void travelSourceWharfRoute(VqsvGameRuntime.Scene scene, int[] nArray, String string) {
        this.close(scene);
        scene.session.runtime.activity = new VqsvWharfTravelRuntime(nArray, string);
        scene.session.story.trace().add("PORTED source game.k.aP wharf travel request Q=" + this.sourceWharfIndex + " selected=" + this.selected + " label=" + string + " gate=[" + nArray[0] + "," + nArray[1] + "," + nArray[2] + "] destination=[" + nArray[3] + "," + nArray[4] + ",-1] player=[" + nArray[5] + "," + nArray[6] + "] direction=" + nArray[7] + " boatMode=" + nArray[8] + " -> state29/game.f-state23 map101 sprite343");
    }

    private void showClosedWaterRoute(VqsvGameRuntime.Scene scene, int n, boolean bl, boolean bl2) {
        scene.text = TextBox.msgWarm("\u0110\u01b0\u1eddng th\u1ee7y ch\u01b0a m\u1edf", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        scene.session.story.trace().add("PORTED source game.k.aP wharf closed route selected=" + n + " label=" + this.sourceWharfLabels()[n] + " sourceGate=" + bl + " targetCommissioned=" + bl2 + " no world mutation");
    }

    private void tickSourceConvenienceShop(VqsvGameRuntime.Scene scene) {
        String[] stringArray = this.sourceConvenienceLabels();
        int n = this.selected;
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, stringArray.length - 1);
            this.keepSelectedVisible(stringArray.length);
        } else if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, stringArray.length - 1);
            this.keepSelectedVisible(stringArray.length);
        } else {
            if (scene.keyBack || scene.key0 && this.selected == stringArray.length - 1) {
                this.close(scene);
                this.portableShopReturnToSourceConvenience = false;
                scene.session.story.trace().add("PORTED source game.k.aT wharf2.ui exit selected=" + this.selected + " -> world state0");
                return;
            }
            if (scene.key0) {
                if (this.selected == 0) {
                    this.claimSourceConvenienceReward(scene);
                    return;
                }
                if (this.selected == 1 || this.selected == 2) {
                    if (!scene.session.progression.evolutionNoticeArmed) {
                        scene.text = TextBox.msgWarm("C\u00f4ng n\u0103ng theo \u0111\u1ea1o h\u1ecdc sau m\u1edf ra", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                        scene.session.story.trace().add("PORTED source game.k.aT wharf2.ui selected=" + this.selected + " label=" + stringArray[this.selected] + " blocked game.l.U=false -> msgwarm.ui stay state27");
                        return;
                    }
                    int n2 = this.selected;
                    this.visible = false;
                    scene.openSourceConveniencePetstate(n2);
                    scene.session.story.trace().add("PORTED source game.k.aT wharf2.ui selected=" + n2 + " label=" + stringArray[n2] + " -> game.l state7 petstate.ui c=0");
                    return;
                }
                if (this.selected == 3) {
                    this.openPortableShopBuy(scene, 3, (byte)2, "PORTED source game.k.aT wharf2.ui selected=3 Tai lieu -> game.l state32 game.k.a(3,(byte)2) shopbuy.ui", false);
                    this.portableShopReturnToSourceConvenience = true;
                    return;
                }
                if (this.sourceConvenienceBankExpansionEnabled && this.selected == 4) {
                    this.openRainbowCharm(scene);
                    return;
                }
                if (this.sourceConvenienceBankExpansionEnabled && this.selected == 5) {
                    this.purchasePetBankExpansion(scene);
                    return;
                }
            }
        }
        if (this.selected != n) {
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED source game.k.aT wharf2.ui key selected=" + this.selected + " label=" + stringArray[this.selected]);
        }
    }

    private void renderRainbowCharm(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        String string;
        int n;
        int n2;
        int n3;
        int n4;
        int n5 = 3054715;
        VqsvPanelRuntime.drawShopPanelBase(graphics2D, uiFont, "B\u00d9A H\u1ed8 TR\u1eacN C\u1ea6U V\u1ed2NG", n5);
        String[] stringArray = new String[]{"Trang b\u1ecb", "Ch\u1ebf t\u00e1c", "C\u01b0\u1eddng h\u00f3a"};
        for (int i = 0; i < stringArray.length; ++i) {
            n4 = 22 + i * 67;
            n3 = i == this.rainbowCharmTab ? 1 : 0;
            graphics2D.setColor(new Color(n3 != 0 ? 15911010 : 2383207));
            graphics2D.fillRoundRect(n4, 67, 63, 17, 5, 5);
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, stringArray[i], n4 + 2, 71, 59, new Color(n3 != 0 ? 1523542 : 0xFFFFFF));
        }
        VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, "Kim " + scene.session.inventory.currency.money, 20, 87, 90, 15, 1523542, 15911010);
        VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, "HH " + new RainbowCharmService().achievedBadgeCount(scene.session), 114, 87, 50, 15, 1523542, 0xFFFFFF);
        List<RainbowCharmCatalog.Definition> list = this.rainbowCharmRows(scene);
        n4 = this.visibleListStart(list.size());
        for (n3 = 0; n3 < 5; ++n3) {
            n2 = n4 + n3;
            int n6 = 99 + n3 * 21;
            n = n2 < list.size() && n2 == this.selected ? 1 : 0;
            graphics2D.setColor(new Color(n != 0 ? 15398900 : 16252155));
            graphics2D.fillRoundRect(20, n6, 196, 19, 5, 5);
            graphics2D.setColor(new Color(n != 0 ? 15911010 : 7711401));
            graphics2D.drawRoundRect(20, n6, 195, 18, 5, 5);
            if (n2 >= list.size()) continue;
            RainbowCharmCatalog.Definition definition = list.get(n2);
            UnifiedItemRecord unifiedItemRecord = definition.item();
            UnifiedItemIconRenderer.draw(graphics2D, unifiedItemRecord.iconResource, 27, n6 + 2, 15, 15);
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, unifiedItemRecord.name, 47, n6 + 5, 105, n != 0 ? new Color(1523542) : new Color(1862801), this.openedTicks);
            int n7 = scene.session.progression.rainbowCharms.tier(definition.runtimeId);
            string = n7 > 0 ? RainbowCharmCatalog.romanTier(n7) : (definition.badgeUnlock > 0 ? definition.badgeUnlock + " HH" : "M\u1edf s\u1eb5n");
            VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, string, 159, n6 + 2, 48, 15, n != 0 ? 3054715 : 2383207, 0xFFFFFF);
        }
        VqsvPanelRuntime.drawModernPanelShopScrollbar(graphics2D, list.size(), n4);
        RainbowCharmCatalog.Definition definition = list.isEmpty() ? null : list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
        graphics2D.setColor(new Color(1523542));
        graphics2D.fillRoundRect(20, 205, 200, 46, 6, 6);
        graphics2D.setColor(new Color(15911010));
        graphics2D.drawRoundRect(20, 205, 199, 45, 6, 6);
        if (definition != null) {
            n2 = scene.session.progression.rainbowCharms.tier(definition.runtimeId);
            String string2 = definition.slot == RainbowCharmCatalog.Slot.SURVIVAL ? "Sinh t\u1ed3n" : (definition.slot == RainbowCharmCatalog.Slot.TACTICAL ? "Chi\u1ebfn thu\u1eadt" : "Th\u00e1m hi\u1ec3m");
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, definition.item().name, 27, 209, 126, new Color(15911010), this.openedTicks);
            VqsvPanelRuntime.drawBagPill(graphics2D, uiFont, string2, 161, 208, 52, 14, 3054715, 0xFFFFFF);
            n = 27;
            int n8 = 186;
            int n9 = 205;
            String string3 = (scene.session.progression.rainbowCharms.activeId(definition.slot) == definition.runtimeId ? "\u0110ang d\u00f9ng" : "Ch\u01b0a d\u00f9ng") + " | C\u1ea5p " + RainbowCharmCatalog.romanTier(Math.max(1, n2));
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, string3, n, n9 + 18, n8, new Color(0xFFFFFF));
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, VqsvPanelRuntime.rainbowCharmEffectDetail(definition, Math.max(1, n2)), n, n9 + 27, n8, new Color(15911010), this.openedTicks);
            string = this.rainbowCharmTab == 0 ? "Gi\u1edbi h\u1ea1n: 1 b\u00f9a m\u1ed7i nh\u00f3m" : VqsvPanelRuntime.rainbowCharmCostLine(scene, definition, n2);
            VqsvPanelRuntime.drawBagMarquee(graphics2D, uiFont, string, n, n9 + 36, n8, new Color(0xFFFFFF), this.openedTicks);
        }
        if (!this.rainbowCharmMessage.isEmpty()) {
            VqsvPanelRuntime.drawBagText(graphics2D, uiFont, this.rainbowCharmMessage, 22, 253, 196, new Color(15911010));
        }
        String string4 = this.rainbowCharmTab == 0 ? "Trang b\u1ecb" : (this.rainbowCharmTab == 1 ? "Ch\u1ebf t\u00e1c" : "C\u01b0\u1eddng h\u00f3a");
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, string4, 25, 264, 76, 19, true, n5);
        VqsvPanelRuntime.drawBagButton(graphics2D, uiFont, "Quay l\u1ea1i", 140, 264, 75, 19, false, n5);
    }

    private static String activeCharmDetail(VqsvGameRuntime.Scene scene, RainbowCharmCatalog.Definition definition, int n) {
        boolean bl = scene.session.progression.rainbowCharms.activeId(definition.slot) == definition.runtimeId;
        return (bl ? "\u0110ang d\u00f9ng" : "Ch\u01b0a d\u00f9ng") + " | C\u1ea5p " + RainbowCharmCatalog.romanTier(Math.max(1, n)) + " | " + VqsvPanelRuntime.rainbowCharmEffectDetail(definition, Math.max(1, n));
    }

    private static String rainbowCharmRecipeDetail(VqsvGameRuntime.Scene scene, RainbowCharmCatalog.Definition definition, int n) {
        RainbowCharmService.Recipe recipe;
        RainbowCharmService rainbowCharmService = new RainbowCharmService();
        RainbowCharmService.Recipe recipe2 = recipe = n <= 0 ? rainbowCharmService.craftRecipe(definition.runtimeId) : rainbowCharmService.nextUpgradeRecipe(definition, n);
        if (recipe == null) {
            return VqsvPanelRuntime.rainbowCharmEffectDetail(definition, n) + " | B\u00f9a \u0111\u00e3 \u0111\u1ea1t c\u1ea5p V.";
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(VqsvPanelRuntime.rainbowCharmEffectDetail(definition, Math.max(1, n))).append(" | ");
        if (recipe.badgesRequired > 0) {
            stringBuilder.append("C\u1ea7n ").append(recipe.badgesRequired).append(" HH | ");
        }
        stringBuilder.append(recipe.money).append(" kim");
        for (Map.Entry<Integer, Integer> entry : recipe.materials.entrySet()) {
            UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.MATERIAL, entry.getKey());
            stringBuilder.append(" | ").append((String)(unifiedItemRecord == null ? "NL " + String.valueOf(entry.getKey()) : unifiedItemRecord.name)).append(' ').append(entry.getValue());
        }
        return stringBuilder.toString();
    }

    private static String rainbowCharmCostLine(VqsvGameRuntime.Scene scene, RainbowCharmCatalog.Definition definition, int n) {
        RainbowCharmService.Recipe recipe;
        RainbowCharmService rainbowCharmService = new RainbowCharmService();
        RainbowCharmService.Recipe recipe2 = recipe = n <= 0 ? rainbowCharmService.craftRecipe(definition.runtimeId) : rainbowCharmService.nextUpgradeRecipe(definition, n);
        if (recipe == null) {
            return "\u0110\u00e3 \u0111\u1ea1t c\u1ea5p V";
        }
        StringBuilder stringBuilder = new StringBuilder("C\u1ea7n ");
        if (recipe.badgesRequired > 0) {
            stringBuilder.append(recipe.badgesRequired).append(" HH | ");
        }
        stringBuilder.append(recipe.money).append(" kim");
        for (Map.Entry<Integer, Integer> entry : recipe.materials.entrySet()) {
            stringBuilder.append(" | ").append(VqsvSourceOps.sourceMaterialName(entry.getKey())).append('x').append(entry.getValue());
        }
        return stringBuilder.toString();
    }

    private static String rainbowCharmEffectDetail(RainbowCharmCatalog.Definition definition, int n) {
        int n2 = definition.valueAtTier(n);
        switch (definition.mechanic) {
            case EMERGENCY_HEAL: {
                return "H\u1ed3i " + n2 + "% HP khi d\u01b0\u1edbi 50%, 1 l\u1ea7n/tr\u1eadn";
            }
            case SKILL_SEAL: {
                return n2 + "% phong 3 Skill \u0111\u1ed1i th\u1ee7 trong 2 hi\u1ec7p";
            }
            case CORROSION_POWER: {
                return "+" + n2 + "% s\u00e1t th\u01b0\u01a1ng H\u1ee7 Th\u1ef1c cho Th\u1ef1c V\u1eadt";
            }
            case PARALYSIS_DURATION: {
                return n2 + "% c\u1ed9ng " + (n >= 3 ? 2 : 1) + " hi\u1ec7p T\u00ea Li\u1ec7t cho M\u00e3nh Th\u00fa";
            }
            case METAL_DEFENSE: {
                return "+" + n2 + "% Ph\u00f2ng ng\u1ef1 cho Kim Lo\u1ea1i";
            }
            case ENEMY_PP_DRAIN: {
                return n2 + "% tr\u1eeb th\u00eam 1 PP \u0111\u1ed1i th\u1ee7 cho Phi H\u00e0nh";
            }
            case SELF_PP_REFUND: {
                return n2 + "% ho\u00e0n 1 PP cho H\u1ea3i D\u01b0\u01a1ng";
            }
            case BATTLE_REVIVE: {
                int n3 = (new int[]{0, 20, 25, 30, 40, 50})[n];
                return n2 + "% h\u1ed3i sinh v\u1edbi " + n3 + "% HP, 1 l\u1ea7n/tr\u1eadn";
            }
            case RARE_ENCOUNTER: {
                return "+" + n2 + " \u0111i\u1ec3m l\u01b0\u1ee3t x\u00e1c \u0111\u1ecbnh \u0111\u1ed9 hi\u1ebfm";
            }
            case PREVENT_CAPTURE_FLEE: {
                return "+" + n2 + " \u0111i\u1ec3m b\u1eaft sau m\u1ed7i l\u1ea7n tr\u01b0\u1ee3t, c\u1ed9ng d\u1ed3n";
            }
            case ESCAPE_RETRY: {
                return n2 + "% ph\u00e1 c\u1ea5m ch\u1ea1y \u1edf tr\u1eadn Pet hoang th\u01b0\u1eddng";
            }
            case EVASION: {
                return n2 + "% n\u00e9 ho\u00e0n to\u00e0n \u0111\u00f2n \u0111\u00e1nh";
            }
        }
        return "Hi\u1ec7u l\u1ef1c " + n2 + "%";
    }

    private String[] sourceConvenienceLabels() {
        return this.sourceConvenienceBankExpansionEnabled ? BICH_THUY_ENVOY_CONVENIENCE_LABELS : SOURCE_CONVENIENCE_LABELS;
    }

    private void openRainbowCharm(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.mainTaskProgress < 5) {
            scene.text = TextBox.msgWarm("Ho\u00e0n th\u00e0nh h\u01b0\u1edbng d\u1eabn trang b\u1ecb Pet \u0111\u1ec3 m\u1edf B\u00f9a H\u1ed9 Tr\u1eadn.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            return;
        }
        this.rainbowCharmMessage = "Ch\u1ecdn b\u00f9a \u0111\u1ec3 ch\u1ebf t\u00e1c, c\u01b0\u1eddng h\u00f3a ho\u1eb7c trang b\u1ecb.";
        this.mode = Mode.RAINBOW_CHARM;
        this.rainbowCharmReturnToBag = false;
        this.rainbowCharmTab = 0;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        scene.session.story.trace().add("UNIFIED RAINBOW-CHARM UI open actor=62 autoGrant=false");
    }

    private void tickRainbowCharm(VqsvGameRuntime.Scene scene) {
        List<RainbowCharmCatalog.Definition> list = this.rainbowCharmRows(scene);
        if (scene.keyLeft || scene.keyRight) {
            this.rainbowCharmTab = (this.rainbowCharmTab + (scene.keyRight ? 1 : 2)) % 3;
            this.selected = 0;
            this.listScroll = 0;
            this.rainbowCharmMessage = "";
            return;
        }
        if (scene.keyUp) {
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, Math.max(0, list.size() - 1));
            this.keepSelectedVisible(list.size());
            return;
        }
        if (scene.keyDown) {
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, Math.max(0, list.size() - 1));
            this.keepSelectedVisible(list.size());
            return;
        }
        if (scene.keyBack) {
            if (this.rainbowCharmReturnToBag) {
                this.mode = Mode.BAG;
                this.bagTab = 1;
                this.selected = this.rainbowCharmReturnBagSelected;
                this.listScroll = this.rainbowCharmReturnBagScroll;
                this.rainbowCharmReturnToBag = false;
                return;
            }
            this.openSourceConvenienceFromWorld(scene, scene.session.world.worldEventActor);
            this.selected = 4;
            this.keepSelectedVisible(BICH_THUY_ENVOY_CONVENIENCE_LABELS.length);
            return;
        }
        if (!scene.key0 || list.isEmpty()) {
            return;
        }
        RainbowCharmCatalog.Definition definition = list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
        RainbowCharmService rainbowCharmService = new RainbowCharmService();
        if (this.rainbowCharmTab == 0) {
            RainbowCharmService.Result result = rainbowCharmService.equip(scene.session, definition.runtimeId);
            this.rainbowCharmMessage = VqsvPanelRuntime.charmResultMessage(result);
            VqsvPanelRuntime.traceRainbowCharmResult(scene, result);
            return;
        }
        if (this.rainbowCharmTab == 1 && scene.session.progression.rainbowCharms.owns(definition.runtimeId)) {
            this.rainbowCharmMessage = "B\u00f9a n\u00e0y \u0111\u00e3 c\u00f3 trong kho.";
            return;
        }
        if (this.rainbowCharmTab == 2 && scene.session.progression.rainbowCharms.tier(definition.runtimeId) >= 5) {
            this.rainbowCharmMessage = "B\u00f9a \u0111\u00e3 \u0111\u1ea1t c\u1ea5p V.";
            return;
        }
        this.rainbowCharmPendingId = definition.runtimeId;
        this.mode = Mode.RAINBOW_CHARM_CONFIRM;
    }

    private void tickRainbowCharmConfirm(VqsvGameRuntime.Scene scene) {
        if (scene.keyBack) {
            this.mode = Mode.RAINBOW_CHARM;
            this.rainbowCharmPendingId = -1;
            return;
        }
        if (!scene.key0) {
            return;
        }
        RainbowCharmService rainbowCharmService = new RainbowCharmService();
        RainbowCharmService.Result result = this.rainbowCharmTab == 1 ? rainbowCharmService.craft(scene.session, this.rainbowCharmPendingId) : rainbowCharmService.upgrade(scene.session, this.rainbowCharmPendingId);
        this.rainbowCharmMessage = VqsvPanelRuntime.charmResultMessage(result);
        VqsvPanelRuntime.traceRainbowCharmResult(scene, result);
        this.mode = Mode.RAINBOW_CHARM;
        this.rainbowCharmPendingId = -1;
        List<RainbowCharmCatalog.Definition> list = this.rainbowCharmRows(scene);
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, list.size() - 1));
        this.keepSelectedVisible(list.size());
    }

    private List<RainbowCharmCatalog.Definition> rainbowCharmRows(VqsvGameRuntime.Scene scene) {
        ArrayList<RainbowCharmCatalog.Definition> arrayList = new ArrayList<RainbowCharmCatalog.Definition>();
        for (RainbowCharmCatalog.Definition definition : RainbowCharmCatalog.instance().definitions()) {
            boolean bl = scene.session.progression.rainbowCharms.owns(definition.runtimeId);
            if (this.rainbowCharmTab == 0 && !bl || this.rainbowCharmTab == 2 && !bl) continue;
            arrayList.add(definition);
        }
        return arrayList;
    }

    private static String charmResultMessage(RainbowCharmService.Result result) {
        switch (result.outcome) {
            case STARTER_GRANTED: {
                return "\u0110\u00e3 nh\u1eadn b\u00f9a kh\u1edfi \u0111\u1ea7u.";
            }
            case CRAFTED: {
                return "Ch\u1ebf t\u00e1c th\u00e0nh c\u00f4ng b\u00f9a c\u1ea5p I.";
            }
            case UPGRADED: {
                return "C\u01b0\u1eddng h\u00f3a th\u00e0nh c\u00f4ng l\u00ean c\u1ea5p " + RainbowCharmCatalog.romanTier(result.tierAfter) + ".";
            }
            case EQUIPPED: {
                return "\u0110\u00e3 trang b\u1ecb b\u00f9a v\u00e0o \u00f4 \u0111\u1ed9i.";
            }
            case LOCKED: {
                return "Ch\u01b0a \u0111\u1ee7 s\u1ed1 huy hi\u1ec7u ti\u1ebfn tr\u00ecnh y\u00eau c\u1ea7u.";
            }
            case INSUFFICIENT_MONEY: {
                return "Kh\u00f4ng \u0111\u1ee7 kim ti\u1ec1n.";
            }
            case INSUFFICIENT_MATERIALS: {
                return "Kh\u00f4ng \u0111\u1ee7 nguy\u00ean li\u1ec7u.";
            }
            case ALREADY_MAX: {
                return "B\u00f9a \u0111\u00e3 \u0111\u1ea1t c\u1ea5p V.";
            }
            case ALREADY_OWNED: {
                return "B\u00f9a n\u00e0y \u0111\u00e3 c\u00f3 trong kho.";
            }
            case NOT_OWNED: {
                return "Ch\u01b0a s\u1edf h\u1eefu b\u00f9a n\u00e0y.";
            }
        }
        return "Kh\u00f4ng th\u1ec3 th\u1ef1c hi\u1ec7n thao t\u00e1c.";
    }

    private static void traceRainbowCharmResult(VqsvGameRuntime.Scene scene, RainbowCharmService.Result result) {
        scene.session.story.trace().add("UNIFIED RAINBOW-CHARM transaction outcome=" + String.valueOf((Object)result.outcome) + " runtimeId=" + result.runtimeId + " tier=" + result.tierBefore + "->" + result.tierAfter);
    }

    private void purchasePetBankExpansion(VqsvGameRuntime.Scene scene) {
        PetBankExpansionService petBankExpansionService = new PetBankExpansionService();
        PetBankExpansionService.PurchaseResult purchaseResult = petBankExpansionService.purchase(scene.session.inventory.currency, scene.session.progression.petBankExpansionPurchases);
        if (purchaseResult.outcome == PetBankExpansionService.Outcome.SUCCESS) {
            scene.session.progression.petBankExpansionPurchases = purchaseResult.purchasesAfter;
            scene.text = TextBox.msgWarm("M\u1edf r\u1ed9ng th\u00e0nh c\u00f4ng. Kho Pet hi\u1ec7n c\u00f3 " + purchaseResult.capacityAfter + " \u00f4.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        } else {
            scene.text = purchaseResult.outcome == PetBankExpansionService.Outcome.ALREADY_MAX ? TextBox.msgWarm("Kho Pet \u0111\u00e3 \u0111\u1ea1t t\u1ed1i \u0111a 400 \u00f4.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c") : TextBox.msgWarm("C\u1ea7n 10 Huy hi\u1ec7u \u0111\u1ec3 m\u1edf th\u00eam 100 \u00f4 kho Pet.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        }
        scene.session.story.trace().add("UNIFIED BANK-EXPANSION-V1 actor=62 outcome=" + String.valueOf((Object)purchaseResult.outcome) + " purchases=" + purchaseResult.purchasesBefore + "->" + purchaseResult.purchasesAfter + " capacity=" + purchaseResult.capacityAfter + " badges=" + purchaseResult.badgesBefore + "->" + purchaseResult.badgesAfter);
    }

    private void claimSourceConvenienceReward(VqsvGameRuntime.Scene scene) {
        int n = scene.session.progression.collection.nextConvenienceRewardTier();
        int n2 = scene.session.progression.collection.convenienceRewardMilestone(n);
        int n3 = scene.session.progression.collection.collectedSpeciesCount();
        if (n2 < 0) {
            scene.text = TextBox.msgWarm("T\u1ea5t c\u1ea3 d\u1eabn th\u01b0\u1edfng \u0111\u00e3 nh\u1eadn.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED source game.l state31 reward tiers exhausted collected=" + n3);
            return;
        }
        if (!scene.session.progression.collection.claimConvenienceReward(n)) {
            scene.text = TextBox.msgWarm("Hi\u1ec7n \u0111\u00e3 thu th\u1eadp " + n3 + " lo\u00e0i s\u1ee7ng v\u1eadt. C\u1ea7n " + n2 + " lo\u00e0i \u0111\u1ec3 nh\u1eadn d\u1eabn th\u01b0\u1edfng ti\u1ebfp theo.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED source game.l state31 reward not ready tier=" + n + " collected=" + n3 + " required=" + n2);
            return;
        }
        if (n == 6) {
            boolean bl = scene.session.progression.badges.grant(7);
            scene.text = TextBox.msgWarm("\u0110\u1ea1t \u0111\u01b0\u1ee3c ho\u00e0ng kim huy hi\u1ec7u", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED source game.l state31 final reward tier=6 collected=" + n3 + " goldBadgeGranted=" + bl);
            return;
        }
        VqsvSourceOps.sourceAdjustCurrencyFloorZero(scene, 1, 1);
        scene.text = TextBox.msgWarm("\u0110\u1ea1t \u0111\u01b0\u1ee3c 1 huy hi\u1ec7u", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        scene.session.story.trace().add("PORTED source game.l state31 reward tier=" + n + " milestone=" + n2 + " badges=" + scene.session.inventory.currency.badges);
    }

    private void tickPortableShopBuy(VqsvGameRuntime.Scene scene) {
        int n = this.portableShopItemCount();
        this.selected = VqsvPanelRuntime.clamp(this.selected, 0, Math.max(0, n - 1));
        if (scene.keyUp) {
            int n2 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected - 1, 0, Math.max(0, n - 1));
            this.keepSelectedVisible(n);
            if (this.selected != n2) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") shopbuy.ui key=4100 selected=" + this.selected);
            }
        } else if (scene.keyDown) {
            int n3 = this.selected;
            this.selected = VqsvPanelRuntime.clamp(this.selected + 1, 0, Math.max(0, n - 1));
            this.keepSelectedVisible(n);
            if (this.selected != n3) {
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") shopbuy.ui key=8448 selected=" + this.selected);
            }
        } else if (scene.keyBack) {
            if (this.portableShopReturnToWorld) {
                this.close(scene);
                scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") shopbuy.ui back -> source world state1 actor shop resume");
                return;
            }
            if (this.portableShopReturnToSourceWorldShop) {
                this.mode = Mode.SOURCE_WORLD_SHOP;
                this.selected = 0;
                this.listScroll = 0;
                this.openedTicks = 0;
                this.portableShopReturnToSourceWorldShop = false;
                scene.session.story.trace().add("PORTED source game.k.a(" + this.sourceShopTraceContext() + ") shopbuy.ui back -> game.k.F shop.ui selected=0");
                return;
            }
            if (this.portableShopReturnToSourceConvenience) {
                this.mode = Mode.SOURCE_CONVENIENCE_SHOP;
                this.selected = 3;
                this.listScroll = 0;
                this.openedTicks = 0;
                this.portableShopReturnToSourceConvenience = false;
                scene.session.story.trace().add("PORTED source game.k.a(3,2) shopbuy.ui back -> game.l state27 game.k.aS wharf2.ui selected=3");
                return;
            }
            this.mode = Mode.PORTABLE_SHOP;
            this.selected = this.shopTable == 3 && this.shopBucket == 2 ? 3 : 0;
            this.listScroll = 0;
            this.openedTicks = 0;
            scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") shopbuy.ui back -> P=14 bodyShop.ui");
        } else if (scene.key0) {
            this.openPortableShopConfirm(scene);
        }
    }

    private void tickPortableShopConfirm(VqsvGameRuntime.Scene scene) {
        ItemDefinition itemDefinition = this.portableShopSourceItem(this.shopConfirmItemId);
        if (itemDefinition == null) {
            this.closePortableShopConfirm(scene, "missing row");
            return;
        }
        int n = this.portableShopMaxQuantity(scene, this.shopConfirmItemId);
        if (scene.keyLeft) {
            --this.shopConfirmQuantity;
            if (this.shopConfirmQuantity <= 0) {
                this.shopConfirmQuantity = Math.max(1, n);
            }
            this.syncPortableShopConfirm(scene);
            scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") msgyn.ui key=16400 item=" + this.shopConfirmItemId + " qty=" + this.shopConfirmQuantity + " total=" + this.shopConfirmTotal);
            return;
        }
        if (scene.keyRight) {
            ++this.shopConfirmQuantity;
            if (this.shopConfirmQuantity > Math.max(1, n)) {
                this.shopConfirmQuantity = 1;
            }
            this.syncPortableShopConfirm(scene);
            scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") msgyn.ui key=32832 item=" + this.shopConfirmItemId + " qty=" + this.shopConfirmQuantity + " total=" + this.shopConfirmTotal);
            return;
        }
        if (scene.keyBack) {
            this.closePortableShopConfirm(scene, "back");
            return;
        }
        if (scene.key0) {
            this.commitPortableShopItem(scene);
        }
    }

    private void openPortableShopServiceConfirm(VqsvGameRuntime.Scene scene, int n) {
        long l = WorldRealtimeClock.nowMillis();
        if (n == 4) {
            long l2 = scene.session.progression.playTime.elapsedMillis();
            DailyBadgeRewardService.Status status = DAILY_BADGE_REWARD_SERVICE.status(scene.session.progression.dailyBadgeLastClaimEpochMillis, scene.session.progression.dailyBadgeLastClaimPlayTimeMillis, l2);
            if (!status.available) {
                scene.text = TextBox.msgWarm("C\u00f3 th\u1ec3 nh\u1eadn l\u1ea1i sau " + WorldRealtimeClock.displayRemaining(status.remainingMillis) + ".", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                scene.session.story.trace().add("UNIFIED-DESIGN daily badge reward blocked nowEpoch=" + l + " currentPlayTime=" + l2 + " lastClaimPlayTime=" + scene.session.progression.dailyBadgeLastClaimPlayTimeMillis + " remaining=" + status.remainingMillis);
                return;
            }
        }
        PortableShopService.ServiceProductOpenResult serviceProductOpenResult = PORTABLE_SHOP_SERVICE.planServiceProductOpen(n, VqsvPanelRuntime.allPortableShopPetsMaxLevel(scene));
        if (serviceProductOpenResult.outcome == PortableShopService.ServiceProductOpenOutcome.ALL_PETS_MAX_LEVEL) {
            if (this.openPortableShopLevelUpSkillLearnRepair(scene, "portable shop product3 all-max repair")) {
                return;
            }
            scene.text = TextBox.msgWarm("Trong ba l\u00f4 s\u1ee7ng v\u1eadt \u0111\u1ec1u \u0111\u00e3 max level", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED panel game.k.aD bodyShop.ui product3 all-max warning pets=" + scene.session.pets.roster.size() + " msgwarm.ui f=1");
            return;
        }
        if (serviceProductOpenResult.outcome != PortableShopService.ServiceProductOpenOutcome.OPEN_CONFIRM) {
            scene.text = TextBox.msgWarm("Ch\u1ee9c n\u0103ng c\u00f2n ch\u01b0a m\u1edf", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PARTIAL panel game.k.aD bodyShop.ui premium branch c=" + n + " service product not ported");
            return;
        }
        this.serviceConfirmTitle = VqsvPanelRuntime.portableShopServiceConfirmTitle(n);
        this.serviceConfirmPrompt = n == 4 ? "Nh\u1eadn 10 Huy hi\u1ec7u" : "Mi\u1ec5n ph\u00ed";
        this.serviceProductId = n;
        this.mode = Mode.PORTABLE_SHOP_SERVICE_CONFIRM;
        this.selected = serviceProductOpenResult.selectedRow;
        this.openedTicks = 0;
        scene.session.story.trace().add("PORTED/PARTIAL panel game.k.aD bodyShop.ui product" + n + " -> smsInfo.ui source-shaped PC-free confirm" + VqsvPanelRuntime.portableShopServiceTraceMetric(scene, n));
    }

    private void tickPortableShopServiceConfirm(VqsvGameRuntime.Scene scene) {
        if (scene.keyBack) {
            this.closePortableShopServiceConfirm(scene, "back");
            return;
        }
        if (scene.key0) {
            if (this.serviceProductId == 4) {
                this.claimDailyBadges(scene);
                return;
            }
            PortableShopService.ServiceProductApplyResult serviceProductApplyResult = PORTABLE_SHOP_SERVICE.applyServiceProductConfirm(this.serviceProductId, scene.session.pets.roster, scene.session.progression.evolution, scene.session.inventory.currency, PetSourceAdapter::refresh, n -> VqsvSourceEvolutionRuntime.noticeForPet(scene, n));
            if (serviceProductApplyResult.resetEvolutionRuntimeState) {
                scene.session.progression.evolutionNoticeIndex = 0;
                scene.session.progression.evolutionMode = 0;
            }
            if (serviceProductApplyResult.outcome == PortableShopService.ServiceProductApplyOutcome.LEVEL_UP_ROSTER) {
                VqsvPanelRuntime.tracePortableShopLevelUpProduct3(scene, serviceProductApplyResult.levelUp);
                if (!this.openPortableShopLevelUpSkillLearn(scene, serviceProductApplyResult.levelUp)) {
                    scene.text = TextBox.msgWarm("S\u1ee7ng v\u1eadt trong ba l\u00f4 \u0111\u00e3 th\u0103ng c\u1ea5p", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                }
            } else if (serviceProductApplyResult.outcome == PortableShopService.ServiceProductApplyOutcome.GRANTED_BADGES) {
                VqsvPanelRuntime.tracePortableShopBadgeProduct4(scene, serviceProductApplyResult.currencyReward);
                scene.text = TextBox.msgWarm("\u0110\u00e3 nh\u1eadn 10 Huy hi\u1ec7u", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            } else if (serviceProductApplyResult.outcome == PortableShopService.ServiceProductApplyOutcome.GRANTED_MONEY) {
                VqsvPanelRuntime.tracePortableShopMoneyProduct2(scene, serviceProductApplyResult.currencyReward);
                scene.text = TextBox.msgWarm("\u0110\u00e3 nh\u1eadn 10000 kim ti\u1ec1n", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            } else {
                scene.text = TextBox.msgWarm("Ch\u1ee9c n\u0103ng c\u00f2n ch\u01b0a m\u1edf", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            }
            this.closePortableShopServiceConfirm(scene, "success");
        }
    }

    private boolean openPortableShopLevelUpSkillLearn(VqsvGameRuntime.Scene scene, PortableShopService.LevelUpResult levelUpResult) {
        if (levelUpResult == null) {
            return false;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        for (PortableShopService.LevelUpPetResult levelUpPetResult : levelUpResult.pets) {
            arrayList.add(levelUpPetResult.petIndex);
            arrayList2.add(levelUpPetResult.levelBefore);
        }
        return scene.openSourceSkillLearnQueueForLevelTransitions(arrayList, arrayList2, true, "portable shop product3");
    }

    private boolean openPortableShopLevelUpSkillLearnRepair(VqsvGameRuntime.Scene scene, String string) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i = 0; i < scene.session.pets.roster.size(); ++i) {
            arrayList.add(i);
        }
        return scene.openSourceSkillLearnQueue(arrayList, true, string);
    }

    private static String portableShopServiceConfirmTitle(int n) {
        if (n == 3) {
            return "Th\u0103ng c\u1ea5p ch\u1eadm ch\u1ea1p, k\u1ebb \u0111\u1ecbch l\u1ea1i qu\u00e1 m\u1ea1nh? T\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt trong ba l\u00f4 c\u1ee7a b\u1ea1n \u0111\u1ec1u \u0111\u01b0\u1ee3c th\u0103ng l\u00ean 5 c\u1ea5p.";
        }
        if (n == 4) {
            return "Nh\u1eadn 10 Huy hi\u1ec7u sau m\u1ed7i 24 gi\u1edd ch\u01a1i.";
        }
        if (n == 2) {
            return "Ki\u1ebfm ti\u1ec1n v\u1ea5t v\u1ea3, v\u1eadt ph\u1ea9m \u0111\u1eaft \u0111\u1ecf? B\u1ea1n s\u1ebd \u0111\u1ea1t \u0111\u01b0\u1ee3c 10000 kim ti\u1ec1n.";
        }
        return "";
    }

    private void tickChallenge(VqsvGameRuntime.Scene scene) {
        if ((scene.keyLeft || scene.keyRight) && this.selected == 0 && this.challengeRegion >= 0) {
            this.challengeRegion = REGIONAL_CHALLENGES.cycleRegion(scene.session.progression.badges, this.challengeRegion, scene.keyLeft ? -1 : 1);
            this.openedTicks = 0;
            return;
        }
        if (scene.keyUp) {
            this.selected = 0;
            return;
        }
        if (scene.keyDown) {
            this.selected = 1;
            return;
        }
        if (scene.keyBack) {
            this.mode = Mode.GAMEMENU;
            this.selected = 7;
            this.keepSelectedVisible(MENU_LABELS.length);
            this.openedTicks = 0;
            return;
        }
        if (!scene.key0) {
            return;
        }
        if (this.selected == 1) {
            this.mode = Mode.GIFT_CODE;
            this.selected = 0;
            this.giftCodeInput = "";
            this.giftCodeMessage = "Nh\u1eadp m\u00e3 do nh\u00e0 ph\u00e1t h\u00e0nh cung c\u1ea5p.";
            this.openedTicks = 0;
            scene.session.story.trace().add("UNIFIED-DESIGN Giftcode input open activeCatalog=" + GiftCodeCatalog.instance().activeCount());
            return;
        }
        if (this.challengeRegion < 0) {
            scene.text = TextBox.msgWarm("C\u1ea7n ho\u00e0n th\u00e0nh m\u1ed9t \u0110\u1ea1o qu\u00e1n \u0111\u1ec3 m\u1edf th\u1eed th\u00e1ch.", "Ti\u1ebfp t\u1ee5c");
            return;
        }
        VqsvSourceStoryState.ensureInitialDienMieu(scene, "regional rematch battle entry");
        RegionalChallengeService.ChallengePlan challengePlan = REGIONAL_CHALLENGES.rematchPlan(this.challengeRegion);
        VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.byDescriptorSymbol(challengePlan.descriptorSymbol);
        if (vqsvBattleEventDescriptor == null) {
            throw new IllegalStateException("Missing repeatable descriptor " + challengePlan.descriptorSymbol);
        }
        BattleRequest battleRequest = vqsvBattleEventDescriptor.repeatableRequest(scene, challengePlan.rewardMoney, "unified-repeatable-economy-v1:" + String.valueOf((Object)challengePlan.kind) + ":" + challengePlan.regionIndex);
        Blocking blocking = (Blocking)scene.session.runtime.activity;
        this.visible = false;
        scene.session.runtime.activity = new BattleThenResumeWorldRuntime(new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode), blocking, scene.session.world.resumeMode, "repeatable-challenge");
        scene.session.story.trace().add("UNIFIED-DESIGN repeatable challenge start kind=" + String.valueOf((Object)challengePlan.kind) + " region=" + challengePlan.regionName + " encounter=" + challengePlan.encounterKey + " reward=" + challengePlan.rewardMoney + " commissionUsed=" + scene.session.progression.regionalCommissionCount + " resumeActivity=" + (blocking == null ? "null" : blocking.getClass().getSimpleName()));
    }

    private void tickGiftCode(VqsvGameRuntime.Scene scene) {
        if (scene.keyBack) {
            this.mode = Mode.CHALLENGE;
            this.selected = 1;
            this.openedTicks = 0;
            return;
        }
        if (!scene.key0) {
            return;
        }
        GiftCodeService.Result result = GIFT_CODE_SERVICE.redeem(scene, this.giftCodeInput, WorldRealtimeClock.nowMillis());
        this.giftCodeMessage = result.message;
        this.openedTicks = 0;
        scene.session.story.trace().add("UNIFIED-DESIGN Giftcode UI result=" + String.valueOf((Object)result.outcome) + " code=" + result.code);
    }

    boolean textEntryActive() {
        return this.visible && this.mode == Mode.GIFT_CODE;
    }

    void typeText(VqsvGameRuntime.Scene scene, String string) {
        if (!this.textEntryActive() || string == null || string.isEmpty()) {
            return;
        }
        boolean bl = false;
        for (int i = 0; i < string.length(); ++i) {
            boolean bl2;
            char c = string.charAt(i);
            if (c == '\b' || c == '\u007f') {
                if (this.giftCodeInput.isEmpty()) continue;
                this.giftCodeInput = this.giftCodeInput.substring(0, this.giftCodeInput.length() - 1);
                bl = true;
                continue;
            }
            boolean bl3 = bl2 = (c = Character.toUpperCase(c)) >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '-' || c == '_';
            if (!bl2 || this.giftCodeInput.length() >= 32) continue;
            this.giftCodeInput = this.giftCodeInput + c;
            bl = true;
        }
        if (bl) {
            this.giftCodeMessage = "Nh\u1ea5n Enter ho\u1eb7c \u0110\u1ed5i qu\u00e0 \u0111\u1ec3 ki\u1ec3m tra m\u00e3.";
            this.openedTicks = 0;
            scene.session.story.trace().add("PC_QOL Giftcode text edit length=" + this.giftCodeInput.length());
        }
    }

    private void claimDailyBadges(VqsvGameRuntime.Scene scene) {
        long l = WorldRealtimeClock.nowMillis();
        long l2 = scene.session.progression.playTime.elapsedMillis();
        DailyBadgeRewardService.ClaimResult claimResult = DAILY_BADGE_REWARD_SERVICE.claim(scene.session.inventory.currency, scene.session.progression.dailyBadgeLastClaimEpochMillis, scene.session.progression.dailyBadgeLastClaimPlayTimeMillis, l, l2);
        if (claimResult.granted) {
            scene.session.progression.dailyBadgeLastClaimEpochMillis = claimResult.lastClaimEpochMillis;
            scene.session.progression.dailyBadgeLastClaimPlayTimeMillis = claimResult.lastClaimPlayTimeMillis;
            scene.text = TextBox.msgWarm("\u0110\u00e3 nh\u1eadn 10 Huy hi\u1ec7u. M\u1eddi quay l\u1ea1i sau 24 gi\u1edd ch\u01a1i.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("UNIFIED-DESIGN daily badge reward granted nowEpoch=" + l + " currentPlayTime=" + l2 + " badges=" + claimResult.badgesBefore + "->" + claimResult.badgesAfter);
        } else {
            scene.text = TextBox.msgWarm("C\u00f3 th\u1ec3 nh\u1eadn l\u1ea1i sau " + WorldRealtimeClock.displayRemaining(claimResult.status.remainingMillis) + ".", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("UNIFIED-DESIGN daily badge reward duplicate blocked nowEpoch=" + l + " currentPlayTime=" + l2 + " lastClaimPlayTime=" + scene.session.progression.dailyBadgeLastClaimPlayTimeMillis + " remaining=" + claimResult.status.remainingMillis);
        }
        this.closePortableShopServiceConfirm(scene, claimResult.granted ? "daily-claim" : "daily-blocked");
    }

    private static String portableShopServiceTraceMetric(VqsvGameRuntime.Scene scene, int n) {
        if (n == 3) {
            return " pets=" + scene.session.pets.roster.size();
        }
        if (n == 4) {
            return " badges=" + scene.session.inventory.currency.badges;
        }
        if (n == 2) {
            return " money=" + scene.session.inventory.currency.money;
        }
        return "";
    }

    private void closePortableShopServiceConfirm(VqsvGameRuntime.Scene scene, String string) {
        this.mode = Mode.PORTABLE_SHOP;
        this.selected = VqsvPanelRuntime.portableShopProductRow(this.serviceProductId);
        this.openedTicks = 0;
        int n = this.serviceProductId;
        this.serviceProductId = -1;
        this.serviceConfirmTitle = "";
        this.serviceConfirmPrompt = "";
        scene.session.story.trace().add("PORTED/PARTIAL panel game.k.aD close smsInfo.ui product=" + n + " return bodyShop.ui reason=" + string);
    }

    private static boolean allPortableShopPetsMaxLevel(VqsvGameRuntime.Scene scene) {
        return PORTABLE_SHOP_SERVICE.allPetsMaxLevel(scene.session.pets.roster);
    }

    private static void tracePortableShopLevelUpProduct3(VqsvGameRuntime.Scene scene, PortableShopService.LevelUpResult levelUpResult) {
        for (PortableShopService.LevelUpPetResult levelUpPetResult : levelUpResult.pets) {
            EvolutionCandidate evolutionCandidate = levelUpPetResult.candidate;
            if (levelUpPetResult.enqueued) {
                scene.session.story.trace().add("PORTED/PARTIAL panel product3 evolution candidate petIndex=" + levelUpPetResult.petIndex + " species=" + evolutionCandidate.currentSpeciesId + " target=" + evolutionCandidate.targetSpeciesId + " level=" + evolutionCandidate.currentLevel + "/" + evolutionCandidate.requiredLevel + " materials=" + VqsvSourceEvolutionRuntime.materialSummary(evolutionCandidate) + " counts=" + VqsvSourceEvolutionRuntime.materialCountSummary(scene, evolutionCandidate));
            }
            scene.session.story.trace().add("PORTED panel an.b(true) product3 pet level index=" + levelUpPetResult.petIndex + " species=" + levelUpPetResult.speciesId + " level=" + levelUpPetResult.levelBefore + "->" + levelUpPetResult.levelAfter);
        }
        scene.session.story.trace().add("PORTED/PARTIAL panel an.b(true) product3 complete changed=" + levelUpResult.changed + " queue=" + levelUpResult.queueSize + " game.k.G=" + levelUpResult.sourceG + " game.k.L=[" + levelUpResult.selectionLevel + "," + levelUpResult.selectionSpecies + "]");
    }

    private static void tracePortableShopBadgeProduct4(VqsvGameRuntime.Scene scene, PortableShopService.CurrencyRewardResult currencyRewardResult) {
        scene.session.story.trace().add("PORTED panel an.b(true) product4 badges source game.g.o().u(10) badges=" + currencyRewardResult.before + "->" + currencyRewardResult.after);
    }

    private static void tracePortableShopMoneyProduct2(VqsvGameRuntime.Scene scene, PortableShopService.CurrencyRewardResult currencyRewardResult) {
        scene.session.story.trace().add("PORTED panel an.b(true) product2 money source game.g.o().s(10000) money=" + currencyRewardResult.before + "->" + currencyRewardResult.after);
    }

    private void renderTaskOption(Graphics2D graphics2D, UiFont uiFont) {
        Object object;
        int n;
        Object object2;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("taskOption.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        SpriteAnimator spriteAnimator2 = SpriteAnimator.load(258);
        this.drawTaskOptionFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        int[] nArray = new int[]{10, 11};
        int[] nArray2 = new int[]{7, 8};
        int[] nArray3 = new int[]{17, 18};
        for (int i = 0; i < nArray.length && i < this.taskOptionData.options.length; ++i) {
            object2 = vqsvUiLayout.widget(nArray[i]);
            if (object2 != null) {
                n = ((VqsvUiLayout.UiWidget)object2).altId >= 0 ? ((VqsvUiLayout.UiWidget)object2).altId : ((VqsvUiLayout.UiWidget)object2).imageId;
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n, ((VqsvUiLayout.UiWidget)object2).x, ((VqsvUiLayout.UiWidget)object2).y);
                if (i == this.selected && (object = vqsvUiLayout.widget(nArray2[i])) != null && ((VqsvUiLayout.UiWidget)object).imageId >= 0) {
                    VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, ((VqsvUiLayout.UiWidget)object).imageId, ((VqsvUiLayout.UiWidget)object).x, ((VqsvUiLayout.UiWidget)object).y);
                }
            }
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, nArray3[i], this.taskOptionData.option(i), 0, vqsvUiLayout.w(nArray3[i], 60), i == this.selected ? VqsvPanelRuntime.colorSelected(vqsvUiLayout.widget(nArray3[i])) : VqsvPanelRuntime.color(vqsvUiLayout.widget(nArray3[i]), 1862801));
        }
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 12, vqsvUiLayout.text(12, "Thuong"), VqsvPanelRuntime.color(vqsvUiLayout.widget(12), 13631758));
        int[] nArray4 = new int[]{13, 15};
        object2 = new int[]{14, 16};
        for (n = 0; n < nArray4.length && n < this.taskOptionData.rewards.length; ++n) {
            object = this.taskOptionData.rewards[n];
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(nArray4[n]);
            if (uiWidget != null) {
                if (((TaskOptionReward)object).iconSprite == 258) {
                    VqsvPanelRuntime.drawCellTopLeft(spriteAnimator2, graphics2D, ((TaskOptionReward)object).iconCell, uiWidget.x, uiWidget.y);
                } else {
                    VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, ((TaskOptionReward)object).iconCell, uiWidget.x, uiWidget.y);
                }
            }
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, (int)object2[n], ((TaskOptionReward)object).label, 0, vqsvUiLayout.w((int)object2[n], 48), VqsvPanelRuntime.color(vqsvUiLayout.widget((int)object2[n]), 13631758));
        }
        if (this.taskOptionData.summary != null && !this.taskOptionData.summary.isEmpty()) {
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 21, this.taskOptionData.summary, 0, vqsvUiLayout.w(21, 72), VqsvPanelRuntime.color(vqsvUiLayout.widget(21), 13631758));
        }
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 19, vqsvUiLayout.text(19, "Xac dinh"), 0xFFFFFF);
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 20, vqsvUiLayout.text(20, "Quay lai"), 0xFFFFFF);
    }

    private void renderRecord(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("record.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawRecordFrame(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, this.recordSelected);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 11, vqsvUiLayout.text(11, "Hinh Kam"), -8, 156, VqsvPanelRuntime.color(vqsvUiLayout.widget(11), 13631758));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 12, vqsvUiLayout.text(12, "Bat duoc sung vat"), VqsvPanelRuntime.color(vqsvUiLayout.widget(12), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 14, String.valueOf(scene.session.pets.roster.size() + scene.session.pets.bank.size()), VqsvPanelRuntime.color(vqsvUiLayout.widget(14), 0xFF0000));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 15, vqsvUiLayout.text(15, "Bat duoc sung vat"), VqsvPanelRuntime.color(vqsvUiLayout.widget(15), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 17, String.valueOf(scene.session.progression.collection.collectedSpeciesCount()), VqsvPanelRuntime.color(vqsvUiLayout.widget(17), 0xFF0000));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 18, vqsvUiLayout.text(18, "Dat duoc sung vat hiem"), VqsvPanelRuntime.color(vqsvUiLayout.widget(18), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 20, String.valueOf(VqsvPanelRuntime.collectedSpeciesByRelationClass(scene, 1)), VqsvPanelRuntime.color(vqsvUiLayout.widget(20), 0xFF0000));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 24, vqsvUiLayout.text(24, "Dat duoc than thu"), VqsvPanelRuntime.color(vqsvUiLayout.widget(24), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 26, String.valueOf(VqsvPanelRuntime.collectedSpeciesByRelationClass(scene, 2)), VqsvPanelRuntime.color(vqsvUiLayout.widget(26), 0xFF0000));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 27, vqsvUiLayout.text(27, "Dat duoc huy hieu"), VqsvPanelRuntime.color(vqsvUiLayout.widget(27), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 29, String.valueOf(scene.session.inventory.currency.badges), VqsvPanelRuntime.color(vqsvUiLayout.widget(29), 0xFF0000));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 30, vqsvUiLayout.text(30, "Tong thoi gian choi"), VqsvPanelRuntime.color(vqsvUiLayout.widget(30), 1862801));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 31, VqsvPanelRuntime.sourcePlayTime(scene.session.progression.playTime.elapsedMillis()), VqsvPanelRuntime.color(vqsvUiLayout.widget(31), 0xFF0000));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 33, vqsvUiLayout.text(33, "Xac dinh"), VqsvPanelRuntime.color(vqsvUiLayout.widget(33), 0xFFFFFF));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 34, vqsvUiLayout.text(34, "Quay lai"), VqsvPanelRuntime.color(vqsvUiLayout.widget(34), 0xFFFFFF));
        this.drawRecordSelection(graphics2D, vqsvUiLayout, this.recordSelected);
    }

    private void renderPetmap(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("petmap.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawPetmapFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 2, vqsvUiLayout.text(2, "Minh hoa"), -28, 84, VqsvPanelRuntime.color(vqsvUiLayout.widget(2), 13631758));
        for (int i = 0; i < PETMAP_TAB_CELLS.length; ++i) {
            VqsvPanelRuntime.drawCellState(vqsvUiLayout, spriteAnimator, graphics2D, PETMAP_TAB_CELLS[i], i == this.petmapTab);
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, PETMAP_TAB_LABELS[i], PETMAP_TAB_NAMES[i], -1, Math.max(1, vqsvUiLayout.w(PETMAP_TAB_LABELS[i], 12) - 6), i == this.petmapTab ? VqsvPanelRuntime.colorSelected(vqsvUiLayout.widget(PETMAP_TAB_LABELS[i])) : VqsvPanelRuntime.color(vqsvUiLayout.widget(PETMAP_TAB_LABELS[i]), 154));
        }
        List<PetmapRow> list = VqsvPanelRuntime.petmapRowsForRender(scene, this.petmapTab);
        int n = this.visibleListStart(list.size());
        for (int i = 0; i < PETMAP_ROW_BACKGROUNDS.length; ++i) {
            int n2 = n + i;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(PETMAP_ROW_BACKGROUNDS[i]);
            if (uiWidget != null) {
                int n3 = n2 == this.selected ? uiWidget.altId : uiWidget.imageId;
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n3, uiWidget.x, uiWidget.y);
            }
            if (n2 >= list.size()) continue;
            PetmapRow petmapRow = list.get(n2);
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, petmapRow.owned ? 101 : 102, vqsvUiLayout.x(PETMAP_ROW_MARKERS[i], 50), vqsvUiLayout.y(PETMAP_ROW_MARKERS[i], 101));
            VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, PETMAP_ROW_NAMES[i], petmapRow.name, n2 == this.selected ? 16753920 : VqsvPanelRuntime.color(vqsvUiLayout.widget(PETMAP_ROW_NAMES[i]), 1862801));
        }
        if (!list.isEmpty()) {
            PetmapRow petmapRow = list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
            VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 20, PETMAP_TAB_NAMES[this.petmapTab] + " " + VqsvPanelRuntime.ownedCount(list) + "/" + list.size(), VqsvPanelRuntime.color(vqsvUiLayout.widget(20), 1862801));
            if (petmapRow.seen && petmapRow.spriteId >= 0) {
                VqsvPanelRuntime.drawSpriteIdleTopLeft(graphics2D, petmapRow.spriteId, vqsvUiLayout.x(21, 104), vqsvUiLayout.y(21, 172));
            }
        }
        VqsvPanelRuntime.drawPetmapScrollbar(graphics2D, vqsvUiLayout, list.size(), n);
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 49, vqsvUiLayout.text(49, "Xac dinh"), VqsvPanelRuntime.color(vqsvUiLayout.widget(49), 0xFFFFFF));
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, 50, vqsvUiLayout.text(50, "Quay lai"), VqsvPanelRuntime.color(vqsvUiLayout.widget(50), 0xFFFFFF));
    }

    private void renderBadge(Graphics2D graphics2D, UiFont uiFont, VqsvGameRuntime.Scene scene) {
        Object object;
        int n;
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("badge.ui");
        SpriteAnimator spriteAnimator = SpriteAnimator.load(257);
        this.drawBadgeFrame(graphics2D, vqsvUiLayout, spriteAnimator);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 5, vqsvUiLayout.text(5, "Huy hieu"), 0, vqsvUiLayout.w(5, 100), VqsvPanelRuntime.color(vqsvUiLayout.widget(5), 13631758));
        VqsvPanelRuntime.drawSoftkey(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 6, vqsvUiLayout.text(6, "Quay lai"), 0xFFFFFF);
        int n2 = VqsvPanelRuntime.badgeDisplayCount(scene);
        if (n2 > BADGE_SLOT_WIDGETS.length) {
            this.renderExtendedBadgeGrid(graphics2D, scene, spriteAnimator, vqsvUiLayout);
        } else {
            for (n = 0; n < BADGE_SLOT_WIDGETS.length; ++n) {
                VqsvUiLayout.UiWidget uiWidget;
                object = vqsvUiLayout.widget(BADGE_SLOT_WIDGETS[n]);
                if (object != null) {
                    int n3 = n == this.selected && ((VqsvUiLayout.UiWidget)object).altId >= 0 ? ((VqsvUiLayout.UiWidget)object).altId : ((VqsvUiLayout.UiWidget)object).imageId;
                    VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n3, ((VqsvUiLayout.UiWidget)object).x, ((VqsvUiLayout.UiWidget)object).y);
                }
                if ((uiWidget = vqsvUiLayout.widget(BADGE_ICON_WIDGETS[n])) == null) continue;
                int n4 = VqsvPanelRuntime.sourceBadgeAchieved(scene, n) ? 46 + n : (uiWidget.altId >= 0 ? uiWidget.altId : uiWidget.imageId);
                VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n4, uiWidget.x, uiWidget.y);
            }
        }
        n = VqsvPanelRuntime.badgeRuntimeIdAtDisplayIndex(scene, this.selected);
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 13, VqsvPanelRuntime.badgeName(n), 0, 68, VqsvPanelRuntime.color(vqsvUiLayout.widget(13), 1862801));
        VqsvPanelRuntime.drawWrappedTextBox(graphics2D, uiFont, vqsvUiLayout, 14, VqsvPanelRuntime.badgeDescription(scene, n), 68, 45, VqsvPanelRuntime.activeTextColor(vqsvUiLayout.widget(14), 1862801));
        VqsvPanelRuntime.drawTextMarquee(graphics2D, uiFont, vqsvUiLayout, 15, vqsvUiLayout.text(15, "Trang thai"), vqsvUiLayout.w(15, 24), VqsvPanelRuntime.color(vqsvUiLayout.widget(15), 2115924), this.openedTicks, -4);
        VqsvPanelRuntime.drawTextMarquee(graphics2D, uiFont, vqsvUiLayout, 16, VqsvPanelRuntime.badgeStatusText(scene, n), vqsvUiLayout.w(16, 40), VqsvPanelRuntime.color(vqsvUiLayout.widget(16), 2115924), this.openedTicks, -4);
        if (VqsvPanelRuntime.sourceBadgeAchieved(scene, n)) {
            object = VqsvPanelRuntime.badgePreviewImage(spriteAnimator, n);
            if (object != null) {
                graphics2D.drawImage((Image)object, 125, 174, null);
            }
        } else {
            VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, 33, VqsvPanelRuntime.badgeName(n), 0, vqsvUiLayout.w(33, 36), VqsvPanelRuntime.color(vqsvUiLayout.widget(33), 1862801));
        }
    }

    private void drawMenuFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 13037823, 7);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 12511218, 102);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 13);
    }

    private void drawSystemFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 13037823, 7);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 12511218, 102);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 5, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
    }

    private void drawHelpFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 13037823, 9);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 1, 12511218, 158);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 4);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 6);
    }

    private void drawOptionRow(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, int n, int n2, int n3, int n4, String string) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n2);
        if (uiWidget != null && uiWidget.altId >= 0) {
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, uiWidget.altId, uiWidget.x, uiWidget.y);
            if (n == this.selected) {
                graphics2D.setColor(new Color(16753920));
                graphics2D.drawRect(uiWidget.x - 1, uiWidget.y - 1, Math.max(1, uiWidget.w), 23);
            }
        }
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(n4);
        if (n == this.selected && uiWidget2 != null && uiWidget2.imageId >= 0) {
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, uiWidget2.imageId, uiWidget2.x, uiWidget2.y);
        }
        VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, n3, string, n == this.selected ? 16753920 : VqsvPanelRuntime.color(vqsvUiLayout.widget(n3), 1862801));
    }

    private void drawBagFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 13037823, 9);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 1, 12511218, 159);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 4);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 6);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 7);
        for (int i = 9; i <= 12; ++i) {
            VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, i);
        }
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 13, 12441807, 14);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 44);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 45);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 41);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 42, 5361769, 72);
    }

    private void drawTaskFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 12445911, 10);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 12445911, 13);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 5, 12445911, 93);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 35);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 39, 5361769, 72);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 41);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 42);
    }

    private void drawTaskOptionFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 13037823, 7);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 12445911, 99);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 5361769, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 9);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 19);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 20);
    }

    private void drawRecordFrame(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, int n) {
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 12445911, 7);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 5361769, 132);
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(4);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(6);
        if (uiWidget != null && uiWidget2 != null) {
            graphics2D.setColor(new Color(5361769));
            graphics2D.fillRect(uiWidget.x - 8, uiWidget.y - 5, 144, Math.max(34, uiWidget2.y - uiWidget.y + 18));
        }
        VqsvPanelRuntime.drawRecordOptionButton(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 4, 6, "H\u1ec7 th\u1ed1ng", "S\u1ee7ng v\u1eadt", n == 0);
        VqsvPanelRuntime.drawRecordOptionButton(graphics2D, uiFont, vqsvUiLayout, spriteAnimator, 32, 7, "H\u1ec7 th\u1ed1ng", "Huy ch\u01b0\u01a1ng", n == 1);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 33);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 34);
    }

    private static void drawRecordOptionButton(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, int n, int n2, String string, String string2, boolean bl) {
        VqsvUiLayout.UiWidget uiWidget;
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(n);
        if (uiWidget2 == null) {
            return;
        }
        graphics2D.setColor(new Color(bl ? 16771174 : 16773786));
        graphics2D.fillRect(uiWidget2.x, uiWidget2.y, Math.max(1, uiWidget2.w), 24);
        graphics2D.setColor(new Color(bl ? 16742912 : 12152832));
        graphics2D.drawRect(uiWidget2.x, uiWidget2.y, Math.max(1, uiWidget2.w), 24);
        VqsvPanelRuntime.drawCenteredLine(graphics2D, uiFont, string, uiWidget2.x, uiWidget2.y + 3, Math.max(1, uiWidget2.w), 1453095);
        VqsvPanelRuntime.drawCenteredLine(graphics2D, uiFont, string2, uiWidget2.x, uiWidget2.y + 13, Math.max(1, uiWidget2.w), 1453095);
        if (bl && (uiWidget = vqsvUiLayout.widget(n2)) != null && uiWidget.imageId >= 0) {
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, uiWidget.imageId, uiWidget.x, uiWidget.y);
        }
    }

    private static void drawCenteredLine(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4) {
        int n5 = uiFont.taggedWidth(string);
        int n6 = n + Math.max(0, (n3 - n5) / 2);
        uiFont.drawTaggedLine(graphics2D, string, n6, n2, TextBox.visibleLength(TextBox.decodeMojibake(string)), n4);
    }

    private void drawRecordSelection(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(4);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(32);
        graphics2D.setColor(new Color(16753920));
        if (n == 0 && uiWidget != null) {
            graphics2D.drawRect(uiWidget.x - 1, uiWidget.y - 1, 65, 22);
        } else if (n == 1 && uiWidget2 != null) {
            graphics2D.drawRect(uiWidget2.x - 1, uiWidget2.y - 1, 65, 22);
        }
    }

    private void drawPetmapFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 1);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 12445911, 15);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 4, 12445911, 8);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 5, 12445911, 93);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 22, 5361769, 72);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 49);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 50);
    }

    private void drawBadgeFrame(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 3, 13037823, 9);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 1, 12511218, 159);
        VqsvPanelRuntime.fillBand(graphics2D, vqsvUiLayout, 2, 7124923, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 4);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 6);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 8);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 9);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 10);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 11);
        VqsvPanelRuntime.drawCell(vqsvUiLayout, spriteAnimator, graphics2D, 12);
    }

    private void drawRows(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, int[] nArray, String[] stringArray) {
        for (int i = 0; i < nArray.length; ++i) {
            int n = nArray[i];
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
            if (uiWidget == null) continue;
            int n2 = i == this.selected ? uiWidget.altId : uiWidget.imageId;
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n2, uiWidget.x, uiWidget.y);
            VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, n, stringArray[i], i == this.selected ? VqsvPanelRuntime.colorSelected(uiWidget) : VqsvPanelRuntime.color(uiWidget, 1862802));
        }
    }

    private void drawGameMenuRows(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator) {
        int n;
        int n2 = VqsvPanelRuntime.clamp(this.listScroll, 0, Math.max(0, MENU_LABELS.length - 6));
        for (int i = 0; i < 6 && (n = n2 + i) < MENU_LABELS.length; ++i) {
            int n3 = MENU_ROW_WIDGETS[i];
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n3);
            if (uiWidget == null) continue;
            int n4 = n == this.selected ? uiWidget.altId : uiWidget.imageId;
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n4, uiWidget.x, uiWidget.y);
            VqsvPanelRuntime.drawText(graphics2D, uiFont, vqsvUiLayout, n3, MENU_LABELS[n], n == this.selected ? VqsvPanelRuntime.colorSelected(uiWidget) : VqsvPanelRuntime.color(uiWidget, 1862802));
        }
    }

    private void drawGameMenuScrollbar(Graphics2D graphics2D) {
        if (MENU_LABELS.length <= 6) {
            return;
        }
        graphics2D.setColor(new Color(7124923));
        graphics2D.fillRect(157, 105, 4, 100);
        int n = UiScrollbarMath.thumbHeight(100, MENU_LABELS.length, 6, 18);
        int n2 = UiScrollbarMath.thumbY(105, 100, n, MENU_LABELS.length, 6, this.listScroll);
        graphics2D.setColor(new Color(13037823));
        graphics2D.fillRect(157, n2, 4, n);
        graphics2D.setColor(new Color(1862801));
        graphics2D.drawRect(157, n2, 3, Math.max(1, n - 1));
    }

    private static void fillBand(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n4 = vqsvUiLayout.bandHeight(n, n3);
        int n5 = uiWidget.jColor == 0 || uiWidget.jColor == -1 ? n2 : uiWidget.jColor & 0xFFFFFF;
        graphics2D.setColor(new Color(n5));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), Math.max(1, n4));
    }

    private static void drawBagScrollbar(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2, int n3) {
        int n4;
        int n5 = n3 == 1 ? 83 : (n4 = n3 == 2 ? 122 : 42);
        int n6 = n3 == 1 ? 84 : (n3 == 2 ? 123 : 43);
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n4);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(n6);
        if (uiWidget == null || uiWidget2 == null) {
            return;
        }
        int n7 = 72;
        graphics2D.setColor(new Color((uiWidget.jColor == 0 || uiWidget.jColor == -1 ? 5361769 : uiWidget.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), n7);
        int n8 = UiScrollbarMath.thumbHeight(n7, n, 5, 8);
        int n9 = UiScrollbarMath.thumbY(uiWidget.y, n7, n8, n, 5, n2);
        graphics2D.setColor(new Color((uiWidget2.jColor == 0 || uiWidget2.jColor == -1 ? 13037823 : uiWidget2.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget2.x, n9, Math.max(1, uiWidget2.w), Math.max(8, n8));
    }

    private static void drawTaskScrollbar(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(39);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(40);
        if (uiWidget == null || uiWidget2 == null) {
            return;
        }
        int n3 = 72;
        graphics2D.setColor(new Color((uiWidget.jColor == 0 || uiWidget.jColor == -1 ? 5361769 : uiWidget.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), n3);
        int n4 = UiScrollbarMath.thumbHeight(n3, n, 5, 8);
        int n5 = UiScrollbarMath.thumbY(uiWidget.y, n3, n4, n, 5, n2);
        graphics2D.setColor(new Color((uiWidget2.jColor == 0 || uiWidget2.jColor == -1 ? 13037823 : uiWidget2.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget2.x, n5, Math.max(1, uiWidget2.w), Math.max(8, n4));
    }

    private static void drawShopbuyScrollbar(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(38);
        if (uiWidget == null || n <= 5) {
            return;
        }
        int n3 = 84;
        int n4 = UiScrollbarMath.thumbHeight(n3, n, 5, 8);
        int n5 = UiScrollbarMath.thumbY(uiWidget.y, n3, n4, n, 5, n2);
        graphics2D.setColor(new Color((uiWidget.jColor == 0 || uiWidget.jColor == -1 ? 5363945 : uiWidget.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), n3);
        graphics2D.setColor(new Color(13038591));
        graphics2D.fillRect(uiWidget.x, n5, Math.max(1, uiWidget.w), n4);
    }

    private static void drawPetmapScrollbar(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(22);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(23);
        if (uiWidget == null || uiWidget2 == null) {
            return;
        }
        int n3 = 72;
        graphics2D.setColor(new Color((uiWidget.jColor == 0 || uiWidget.jColor == -1 ? 5361769 : uiWidget.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), n3);
        int n4 = UiScrollbarMath.thumbHeight(n3, n, 5, 8);
        int n5 = UiScrollbarMath.thumbY(uiWidget.y, n3, n4, n, 5, n2);
        graphics2D.setColor(new Color((uiWidget2.jColor == 0 || uiWidget2.jColor == -1 ? 13037823 : uiWidget2.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget2.x, n5, Math.max(1, uiWidget2.w), Math.max(8, n4));
    }

    private void drawTransmitScrollbar(Graphics2D graphics2D, VqsvUiLayout vqsvUiLayout, int n) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(12);
        VqsvUiLayout.UiWidget uiWidget2 = vqsvUiLayout.widget(13);
        if (uiWidget == null || uiWidget2 == null) {
            return;
        }
        int n2 = 88;
        graphics2D.setColor(new Color((uiWidget.jColor == 0 || uiWidget.jColor == -1 ? 27491 : uiWidget.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget.x, uiWidget.y, Math.max(1, uiWidget.w), n2);
        int n3 = UiScrollbarMath.thumbHeight(n2, TRANSMIT_DESTINATIONS.length, 5, 10);
        int n4 = UiScrollbarMath.thumbY(uiWidget.y, n2, n3, TRANSMIT_DESTINATIONS.length, 5, n);
        graphics2D.setColor(new Color((uiWidget2.jColor == 0 || uiWidget2.jColor == -1 ? 13037823 : uiWidget2.jColor) & 0xFFFFFF));
        graphics2D.fillRect(uiWidget2.x, n4, Math.max(1, uiWidget2.w), n3);
    }

    private static void drawText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2) {
        VqsvPanelRuntime.drawTextWide(graphics2D, uiFont, vqsvUiLayout, n, string, 0, vqsvUiLayout.w(n, Math.max(1, uiFont.taggedWidth(string))), n2);
    }

    private static void drawTaskMapLine(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3) {
        if (string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        uiFont.drawTaggedLine(graphics2D, string2, n, n2, TextBox.visibleLength(string2), n3);
    }

    private static void drawTaskMapCentered(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4) {
        if (string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        int n5 = n + Math.max(0, (n3 - uiFont.taggedWidth(string2)) / 2);
        uiFont.drawTaggedLine(graphics2D, string2, n5, n2, TextBox.visibleLength(string2), n4);
    }

    private static void drawTaskMapTwoLineLabel(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4) {
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2, Math.max(1, n3), uiFont.height * 2 + 2);
        List<String> list = VqsvPanelRuntime.wrapText(uiFont, string, n3);
        int n5 = n2;
        for (int i = 0; i < Math.min(2, list.size()); ++i) {
            VqsvPanelRuntime.drawTaskMapCentered(graphics2D, uiFont, list.get(i), n, n5, n3, n4);
            n5 += uiFont.height + 1;
        }
        graphics2D.setClip(shape);
    }

    private static void drawTaskMapMarquee(Graphics2D graphics2D, UiFont uiFont, String string, int n, int n2, int n3, int n4, int n5) {
        if (string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        int n6 = uiFont.taggedWidth(string2);
        int n7 = 0;
        if (n6 > n3) {
            int n8;
            int n9 = n6 - n3;
            int n10 = Math.max(0, n5 - 18) / 3;
            int n11 = n10 % (n8 = Math.max(1, n9 * 2 + 36));
            n7 = n11 <= n9 ? n11 : Math.max(0, n8 - n11 - 18);
            n7 = Math.min(n9, n7);
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n, n2 - 1, Math.max(1, n3), uiFont.height + 2);
        uiFont.drawTaggedLine(graphics2D, string2, n - n7, n2, TextBox.visibleLength(string2), n4);
        graphics2D.setClip(shape);
    }

    private static void drawMultilineText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y - 1, Math.max(1, uiWidget.w) + 8, Math.max(12, vqsvUiLayout.h(n, 112)));
        String[] stringArray = string.split("#n", -1);
        int n3 = uiWidget.y;
        for (String string2 : stringArray) {
            if (!string2.isEmpty()) {
                uiFont.drawTaggedLine(graphics2D, string2, uiWidget.x, n3, TextBox.visibleLength(TextBox.decodeMojibake(string2)), n2);
            }
            n3 += 14;
        }
        graphics2D.setClip(shape);
    }

    private static void drawWrappedTextBox(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, int n3, int n4) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        int n5 = Math.max(1, n2);
        int n6 = Math.max(uiFont.height + 1, n3);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y, n5, n6);
        int n7 = uiWidget.y;
        for (String string2 : string.split("#n", -1)) {
            for (String string3 : VqsvPanelRuntime.wrapText(uiFont, string2, n5)) {
                if (n7 > uiWidget.y + n6 - uiFont.height) {
                    graphics2D.setClip(shape);
                    return;
                }
                if (!string3.isEmpty()) {
                    uiFont.drawTaggedLine(graphics2D, string3, uiWidget.x, n7, TextBox.visibleLength(TextBox.decodeMojibake(string3)), n4);
                }
                n7 += uiFont.height + 1;
            }
        }
        graphics2D.setClip(shape);
    }

    private static void drawWrappedTextBoxScrolled(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, int n3, int n4, int n5) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        int n6 = Math.max(1, n2);
        int n7 = Math.max(uiFont.height + 1, n3);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string2 : string.split("#n", -1)) {
            arrayList.addAll(VqsvPanelRuntime.wrapText(uiFont, string2, n6));
        }
        int n8 = uiFont.height + 1;
        int n9 = arrayList.size() * n8;
        int n10 = 0;
        if (n9 > n7) {
            int n11 = Math.max(1, n9 - n7 + n8);
            n10 = Math.max(0, n5 - 18) / 3;
            n10 %= n11;
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y, n6, n7);
        int n12 = uiWidget.y - n10;
        for (String string3 : arrayList) {
            if (n12 > uiWidget.y + n7) break;
            if (n12 >= uiWidget.y - uiFont.height && !string3.isEmpty()) {
                uiFont.drawTaggedLine(graphics2D, string3, uiWidget.x, n12, TextBox.visibleLength(TextBox.decodeMojibake(string3)), n4);
            }
            n12 += n8;
        }
        graphics2D.setClip(shape);
    }

    private static List<String> wrapText(UiFont uiFont, String string, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        String string2 = TextBox.decodeMojibake(string == null ? "" : string).trim();
        if (string2.isEmpty()) {
            arrayList.add("");
            return arrayList;
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (String string3 : string2.split("\\s+")) {
            String string4;
            String string5 = string4 = stringBuilder.length() == 0 ? string3 : String.valueOf(stringBuilder) + " " + string3;
            if (uiFont.taggedWidth(string4) <= n || stringBuilder.length() == 0) {
                stringBuilder.setLength(0);
                stringBuilder.append(string4);
                continue;
            }
            arrayList.add(stringBuilder.toString());
            stringBuilder.setLength(0);
            stringBuilder.append(string3);
        }
        if (stringBuilder.length() > 0) {
            arrayList.add(stringBuilder.toString());
        }
        return arrayList;
    }

    private static void drawTextMarquee(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, int n3, int n4) {
        VqsvPanelRuntime.drawTextMarquee(graphics2D, uiFont, vqsvUiLayout, n, string, n2, n3, n4, 0);
    }

    private static void drawTextMarquee(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, int n3, int n4, int n5) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        int n6 = Math.max(1, n2);
        int n7 = uiFont.taggedWidth(string);
        Shape shape = graphics2D.getClip();
        int n8 = uiWidget.y + n5;
        graphics2D.clipRect(uiWidget.x, n8 - 1, n6, Math.max(12, vqsvUiLayout.h(n, 12) - Math.min(0, n5)));
        int n9 = uiWidget.x;
        if (n7 > n6) {
            int n10 = Math.max(0, n4 * 2);
            if (n10 > n7 - n6) {
                n10 = -n6 + (n10 - (n7 - n6)) % Math.max(1, n7 + n6);
            }
            n9 = uiWidget.x - n10;
        } else if (uiWidget.b == 4) {
            n9 = uiWidget.x + Math.max(0, (n6 - n7) / 2);
        }
        uiFont.drawTaggedLine(graphics2D, string, n9, n8, TextBox.visibleLength(TextBox.decodeMojibake(string)), n3);
        graphics2D.setClip(shape);
    }

    private static void drawTextWide(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, int n, String string, int n2, int n3, int n4) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        int n5 = Math.max(1, n3);
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x + n2, uiWidget.y - 1, n5 + 6, Math.max(12, vqsvUiLayout.h(n, 12)));
        int n6 = uiWidget.x + n2;
        if (uiWidget.b == 4) {
            int n7 = uiFont.taggedWidth(string);
            n6 = uiWidget.x + n2 + Math.max(0, (n5 - n7) / 2);
        }
        uiFont.drawTaggedLine(graphics2D, string, n6, uiWidget.y, TextBox.visibleLength(TextBox.decodeMojibake(string)), n4);
        graphics2D.setClip(shape);
    }

    private static void drawBagBottomActionText(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, int n, String string, int n2, boolean bl) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null || string == null || string.isEmpty()) {
            return;
        }
        String string2 = TextBox.decodeMojibake(string);
        int n3 = uiWidget.altId >= 0 ? uiWidget.altId : uiWidget.imageId;
        int[] nArray = spriteAnimator == null || n3 < 0 ? null : spriteAnimator.cellBounds(n3);
        int n4 = uiWidget.x;
        int n5 = nArray == null ? Math.max(1, vqsvUiLayout.w(n, 43)) : nArray[2];
        int n6 = nArray == null ? Math.max(14, vqsvUiLayout.h(n, 22)) : nArray[3];
        int n7 = uiWidget.y + Math.max(0, (n6 - uiFont.height) / 2) + 1;
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(n4, uiWidget.y, n5, Math.max(12, n6));
        int n8 = uiFont.taggedWidth(string2);
        int n9 = n4 + Math.max(0, (n5 - n8) / 2);
        uiFont.drawTaggedLine(graphics2D, string2, n9, n7, TextBox.visibleLength(string2), n2);
        graphics2D.setClip(shape);
    }

    private static void drawSoftkey(Graphics2D graphics2D, UiFont uiFont, VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, int n, String string, int n2) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n3 = uiWidget.altId >= 0 ? uiWidget.altId : uiWidget.imageId;
        int[] nArray = spriteAnimator.cellBounds(n3);
        int n4 = nArray == null ? Math.max(1, vqsvUiLayout.w(n, 43)) : nArray[2];
        int n5 = nArray == null ? Math.max(12, vqsvUiLayout.h(n, 20)) : nArray[3];
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n3, uiWidget.x, uiWidget.y);
        if (string == null || string.isEmpty()) {
            return;
        }
        Shape shape = graphics2D.getClip();
        graphics2D.clipRect(uiWidget.x, uiWidget.y - 1, Math.max(1, n4), Math.max(12, n5));
        int n6 = uiFont.taggedWidth(string);
        int n7 = uiWidget.x + (n4 - n6) / 2;
        int n8 = uiWidget.y + Math.max(0, (n5 - uiFont.height) / 2) + 1;
        int n9 = uiWidget.lColor == -1 ? 0xFFFFFF : VqsvPanelRuntime.color(uiWidget, n2);
        uiFont.drawTaggedLine(graphics2D, string, n7, n8, TextBox.visibleLength(TextBox.decodeMojibake(string)), n9);
        graphics2D.setClip(shape);
    }

    private static void drawCell(VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, Graphics2D graphics2D, int n) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n2 = uiWidget.altId >= 0 ? uiWidget.altId : uiWidget.imageId;
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n2, uiWidget.x, uiWidget.y);
    }

    private static void drawCellState(VqsvUiLayout vqsvUiLayout, SpriteAnimator spriteAnimator, Graphics2D graphics2D, int n, boolean bl) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(n);
        if (uiWidget == null) {
            return;
        }
        int n2 = bl && uiWidget.altId >= 0 ? uiWidget.altId : uiWidget.imageId;
        VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n2, uiWidget.x, uiWidget.y);
    }

    private static void drawCellTopLeft(SpriteAnimator spriteAnimator, Graphics2D graphics2D, int n, int n2, int n3) {
        int[] nArray = spriteAnimator.cellBounds(n);
        if (nArray == null) {
            return;
        }
        spriteAnimator.drawCell(graphics2D, n, n2 - nArray[0], n3 - nArray[1], 0);
    }

    private static void drawSpriteCellTopLeft(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        int[] nArray = spriteAnimator.cellBounds(n2);
        if (nArray == null) {
            return;
        }
        spriteAnimator.drawCell(graphics2D, n2, n3 - nArray[0], n4 - nArray[1], 0);
    }

    private static void drawSpriteIdleTopLeft(Graphics2D graphics2D, int n, int n2, int n3) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(0);
        int n4 = spriteAnimator.cellIdAtFrame(0);
        int[] nArray = spriteAnimator.cellBounds(n4);
        if (nArray == null) {
            return;
        }
        spriteAnimator.drawCell(graphics2D, n4, n2 - nArray[0], n3 - nArray[1], 0);
    }

    private static int color(VqsvUiLayout.UiWidget uiWidget, int n) {
        if (uiWidget == null || uiWidget.lColor == 0 || uiWidget.lColor == -1) {
            return n;
        }
        return uiWidget.lColor & 0xFFFFFF;
    }

    private static int colorSelected(VqsvUiLayout.UiWidget uiWidget) {
        if (uiWidget == null || uiWidget.jColor == 0 || uiWidget.jColor == -1) {
            return 16753920;
        }
        return uiWidget.jColor & 0xFFFFFF;
    }

    private static int activeTextColor(VqsvUiLayout.UiWidget uiWidget, int n) {
        if (uiWidget == null || uiWidget.gColor == 0 || uiWidget.gColor == -1) {
            return n;
        }
        return uiWidget.gColor & 0xFFFFFF;
    }

    private static int sourceTargetState(int n) {
        switch (n) {
            case 0: {
                return 14;
            }
            case 1: {
                return 7;
            }
            case 2: {
                return 8;
            }
            case 3: {
                return 9;
            }
            case 4: {
                return 10;
            }
            case 5: {
                return 22;
            }
        }
        return -1;
    }

    private static int sourceSystemTargetState(int n) {
        switch (n) {
            case 0: {
                return 0;
            }
            case 1: {
                return 20;
            }
            case 2: {
                return 21;
            }
            case 3: {
                return 7;
            }
        }
        return -1;
    }

    private static String bagTabTitle(int n) {
        switch (n) {
            case 0: {
                return "Vat pham";
            }
            case 1: {
                return "Trang suc";
            }
            case 2: {
                return "Tai lieu";
            }
            case 3: {
                return "Dac thu";
            }
        }
        return "Unknown";
    }

    private String bagActionLabel(VqsvGameRuntime.Scene scene) {
        BagRow bagRow;
        List<BagRow> list = VqsvPanelRuntime.bagRows(scene, this.bagTab);
        if (!list.isEmpty()) {
            bagRow = list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
            if (!bagRow.item.mechanicsImplemented) {
                return "Su dung";
            }
        }
        if (this.bagTab == 2) {
            return "";
        }
        if (this.bagTab != 3) {
            return "S\u1eed d\u1ee5ng";
        }
        if (list.isEmpty()) {
            return "";
        }
        bagRow = list.get(VqsvPanelRuntime.clamp(this.selected, 0, list.size() - 1));
        if (bagRow.specialEgg) {
            return scene.session.progression.egg.active ? "Ap trung" : "Mo ra";
        }
        if (bagRow.specialId == 5 || bagRow.specialId == 6 || bagRow.specialId == 10) {
            return "Mo ra";
        }
        if (bagRow.specialId == 7 || bagRow.specialId == 8 || bagRow.specialId == 9) {
            return "Su dung";
        }
        return "";
    }

    private String sourceTickMethod() {
        if (this.mode == Mode.GAMESYSTEM) {
            return "game.h.n";
        }
        if (this.mode == Mode.BAG) {
            return "game.h.ac";
        }
        if (this.mode == Mode.TASK) {
            return "game.h.S";
        }
        if (this.mode == Mode.TASK_MAP) {
            return "task.map";
        }
        if (this.mode == Mode.TASK_OPTION) {
            return "game.k.aG";
        }
        if (this.mode == Mode.RECORD) {
            return "game.h.O";
        }
        if (this.mode == Mode.PETMAP) {
            return "game.h.Q";
        }
        if (this.mode == Mode.BADGE) {
            return "game.h.X";
        }
        if (this.mode == Mode.SAVE) {
            return "game.h.K";
        }
        if (this.mode == Mode.HELP) {
            return "game.h.v";
        }
        if (this.mode == Mode.SETTINGS) {
            return "game.h.x";
        }
        if (this.mode == Mode.OPTION_CONFIRM) {
            return "game.h.n";
        }
        if (this.mode == Mode.RIDE) {
            return "game.h.ae";
        }
        if (this.mode == Mode.TRANSMIT) {
            return "game.k.i";
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            return "game.k.aD";
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            return "game.k.a(" + this.sourceShopTraceContext() + ")";
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            return "game.k.a(" + this.sourceShopTraceContext() + ").msgyn";
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            return "game.k.aD.product" + this.serviceProductId + ".smsInfo";
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            return "game.k.aP";
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            return "game.k.aT";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            return "game.k.G";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL || this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return "game.k.P";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return "game.k.G";
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            return "game.k.E";
        }
        if (this.mode == Mode.WARDROBE) {
            return "FASH-I2";
        }
        if (this.mode == Mode.FASHION_SHOP || this.mode == Mode.FASHION_BUY_CONFIRM || this.mode == Mode.FASHION_OPEN_CONFIRM || this.mode == Mode.FASHION_REVEAL || this.mode == Mode.FASHION_EXCHANGE || this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            return "FASH-I3-I3";
        }
        if (this.mode == Mode.CHALLENGE) {
            return "UNIFIED-REPEATABLE-ECONOMY";
        }
        if (this.mode == Mode.GIFT_CODE) {
            return "UNIFIED-GIFTCODE";
        }
        return "game.h.l";
    }

    private void renderExtendedBadgeGrid(Graphics2D graphics2D, VqsvGameRuntime.Scene scene, SpriteAnimator spriteAnimator, VqsvUiLayout vqsvUiLayout) {
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(BADGE_SLOT_WIDGETS[0]);
        int n = uiWidget == null ? 36 : uiWidget.imageId;
        int n2 = uiWidget == null || uiWidget.altId < 0 ? 37 : uiWidget.altId;
        int[] nArray = VqsvPanelRuntime.badgeDisplayIds(scene);
        int n3 = VqsvPanelRuntime.badgeGridFirst(this.selected, nArray.length);
        int n4 = Math.min(10, nArray.length - n3);
        for (int i = 0; i < n4; ++i) {
            Object object;
            int n5 = n3 + i;
            int n6 = nArray[n5];
            int n7 = VqsvPanelRuntime.badgeGridX(i, n4);
            int n8 = VqsvPanelRuntime.badgeGridY(i);
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n5 == this.selected ? n2 : n, n7, n8);
            UnifiedBadgeCatalog.Record record = UnifiedBadgeCatalog.instance().byRuntimeId(n6);
            if (record != null) {
                BufferedImage bufferedImage = UnifiedBadgeIconRenderer.image(record);
                if (bufferedImage == null) continue;
                object = (RenderingHints)graphics2D.getRenderingHints().clone();
                graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                graphics2D.drawImage(bufferedImage, n7 + 1, n8 + 1, 28, 28, null);
                graphics2D.setRenderingHints((Map<?, ?>)object);
                continue;
            }
            int n9 = VqsvPanelRuntime.sourceBadgeAchieved(scene, n6) ? 46 + n6 : 54 + n6;
            object = spriteAnimator.cellBounds(n9);
            if (object == null) continue;
            VqsvPanelRuntime.drawCellTopLeft(spriteAnimator, graphics2D, n9, n7 + (30 - object[2]) / 2, n8 + (30 - object[3]) / 2);
        }
    }

    private static BufferedImage badgePreviewImage(SpriteAnimator spriteAnimator, int n) {
        BufferedImage bufferedImage;
        BufferedImage bufferedImage2 = BADGE_PREVIEW_CACHE.get(n);
        if (bufferedImage2 != null) {
            return bufferedImage2;
        }
        UnifiedBadgeCatalog.Record record = UnifiedBadgeCatalog.instance().byRuntimeId(n);
        if (record != null) {
            bufferedImage = VqsvPanelRuntime.scaleBadgeImage(UnifiedBadgeIconRenderer.image(record), 64, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        } else {
            if (n < 0 || n >= 8) {
                return null;
            }
            bufferedImage = VqsvPanelRuntime.sourceBadgeCellImage(spriteAnimator, 46 + n, 64);
        }
        if (bufferedImage != null) {
            BADGE_PREVIEW_CACHE.put(n, bufferedImage);
        }
        return bufferedImage;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static BufferedImage scaleBadgeImage(BufferedImage bufferedImage, int n, Object object) {
        if (bufferedImage == null || bufferedImage.getWidth() <= 0 || bufferedImage.getHeight() <= 0) {
            return null;
        }
        int n2 = Math.max(1, n - 4);
        double d = Math.min((double)n2 / (double)bufferedImage.getWidth(), (double)n2 / (double)bufferedImage.getHeight());
        int n3 = Math.max(1, (int)Math.round((double)bufferedImage.getWidth() * d));
        int n4 = Math.max(1, (int)Math.round((double)bufferedImage.getHeight() * d));
        BufferedImage bufferedImage2 = new BufferedImage(n, n, 2);
        Graphics2D graphics2D = bufferedImage2.createGraphics();
        try {
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
            graphics2D.drawImage(bufferedImage, (n - n3) / 2, (n - n4) / 2, n3, n4, null);
        }
        finally {
            graphics2D.dispose();
        }
        return bufferedImage2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static BufferedImage sourceBadgeCellImage(SpriteAnimator spriteAnimator, int n, int n2) {
        int[] nArray = spriteAnimator.cellBounds(n);
        if (nArray == null || nArray[2] <= 0 || nArray[3] <= 0) {
            return null;
        }
        BufferedImage bufferedImage = new BufferedImage(nArray[2], nArray[3], 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        try {
            spriteAnimator.drawCell(graphics2D, n, -nArray[0], -nArray[1], 0);
        }
        finally {
            graphics2D.dispose();
        }
        int n3 = Math.max(1, n2 - 4);
        double d = Math.min((double)n3 / (double)nArray[2], (double)n3 / (double)nArray[3]);
        int n4 = Math.max(1, (int)Math.round((double)nArray[2] * d));
        int n5 = Math.max(1, (int)Math.round((double)nArray[3] * d));
        BufferedImage bufferedImage2 = new BufferedImage(n2, n2, 2);
        Graphics2D graphics2D2 = bufferedImage2.createGraphics();
        try {
            graphics2D2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics2D2.drawImage(bufferedImage, (n2 - n4) / 2, (n2 - n5) / 2, n4, n5, null);
        }
        finally {
            graphics2D2.dispose();
        }
        return bufferedImage2;
    }

    private String titleTraceSuffix() {
        return this.mode == Mode.GAMEMENU ? " titleToken=" + MENU_TITLE_TOKENS[this.selected] : "";
    }

    private String uiName() {
        if (this.mode == Mode.GAMESYSTEM) {
            return "gamesystem.ui";
        }
        if (this.mode == Mode.SAVE) {
            return "msgtip.ui";
        }
        if (this.mode == Mode.HELP) {
            return "help1.ui";
        }
        if (this.mode == Mode.SETTINGS) {
            return "help.ui";
        }
        if (this.mode == Mode.OPTION_CONFIRM) {
            return "option.ui";
        }
        if (this.mode == Mode.RIDE) {
            return "ride.ui";
        }
        if (this.mode == Mode.TRANSMIT) {
            return "transmit.ui";
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            return "bodyShop.ui";
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            return "shopbuy.ui";
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            return "msgyn.ui";
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            return "smsInfo.ui";
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            return this.sourceWharfIndex == 4 ? "wharf2.ui" : "wharf1.ui";
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            return "wharf2.ui";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            return "shop.ui";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            return "shopbuy.ui";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return "msgyn.ui";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return "msgRecover.ui";
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            return "shop.ui";
        }
        if (this.mode == Mode.FASHION_SHOP) {
            return "fashionShop.ui";
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM) {
            return "fashionBuyConfirm.ui";
        }
        if (this.mode == Mode.FASHION_OPEN_CONFIRM) {
            return "fashionOpenConfirm.ui";
        }
        if (this.mode == Mode.FASHION_REVEAL) {
            return "fashionReveal.ui";
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            return "fashionExchange.ui";
        }
        if (this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            return "fashionExchangeConfirm.ui";
        }
        if (this.mode == Mode.CHALLENGE) {
            return "gamemenu.ui";
        }
        if (this.mode == Mode.GIFT_CODE) {
            return "giftcode.ui";
        }
        if (this.mode == Mode.BAG) {
            return "bag.ui";
        }
        if (this.mode == Mode.TASK) {
            return "task.ui";
        }
        if (this.mode == Mode.TASK_MAP) {
            return "taskMap.ui";
        }
        if (this.mode == Mode.TASK_OPTION) {
            return "taskOption.ui";
        }
        if (this.mode == Mode.RECORD) {
            return "record.ui";
        }
        if (this.mode == Mode.PETMAP) {
            return "petmap.ui";
        }
        if (this.mode == Mode.BADGE) {
            return "badge.ui";
        }
        return "gamemenu.ui";
    }

    private int[] rowWidgets() {
        if (this.mode == Mode.GAMESYSTEM) {
            return SYSTEM_ROW_WIDGETS;
        }
        if (this.mode == Mode.BAG) {
            return VqsvPanelRuntime.bagRowBackgrounds(this.bagTab);
        }
        if (this.mode == Mode.TASK) {
            return TASK_ROW_BACKGROUNDS;
        }
        if (this.mode == Mode.TASK_MAP) {
            return new int[0];
        }
        if (this.mode == Mode.TASK_OPTION) {
            return new int[]{10, 11};
        }
        if (this.mode == Mode.PETMAP) {
            return PETMAP_ROW_BACKGROUNDS;
        }
        if (this.mode == Mode.RIDE) {
            return new int[]{4, 5, 6, 7};
        }
        if (this.mode == Mode.TRANSMIT) {
            return TRANSMIT_ROW_WIDGETS;
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            return PORTABLE_SHOP_ROW_WIDGETS;
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            return SHOPBUY_ROW_BACKGROUNDS;
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            return new int[]{13, 14};
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            return this.sourceWharfRowWidgets();
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            return SOURCE_CONVENIENCE_ROW_WIDGETS;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            return SOURCE_WORLD_SHOP_ROW_WIDGETS;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            return SHOPBUY_ROW_BACKGROUNDS;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return new int[]{13, 14};
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return new int[0];
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            return SOURCE_PET_BANK_ROW_WIDGETS;
        }
        if (this.mode == Mode.WARDROBE) {
            return new int[0];
        }
        if (this.mode == Mode.CHALLENGE || this.mode == Mode.GIFT_CODE) {
            return new int[0];
        }
        return MENU_ROW_WIDGETS;
    }

    private String[] labels() {
        if (this.mode == Mode.GAMESYSTEM) {
            return SYSTEM_LABELS;
        }
        if (this.mode == Mode.BAG) {
            return new String[]{"L\u01b0ng bao"};
        }
        if (this.mode == Mode.TASK) {
            return new String[]{"Nhi\u1ec7m v\u1ee5"};
        }
        if (this.mode == Mode.TASK_MAP) {
            return new String[]{"B\u1ea3n \u0111\u1ed3 nhi\u1ec7m v\u1ee5"};
        }
        if (this.mode == Mode.TASK_OPTION) {
            return this.taskOptionData.options;
        }
        if (this.mode == Mode.RECORD) {
            return new String[]{"Minh h\u1ecda", "K\u1ef7 l\u1ee5c"};
        }
        if (this.mode == Mode.PETMAP) {
            return new String[]{"Minh h\u1ecda"};
        }
        if (this.mode == Mode.BADGE) {
            return new String[]{"Huy hi\u1ec7u"};
        }
        if (this.mode == Mode.HELP) {
            return new String[]{"Tr\u1ee3 gi\u00fap"};
        }
        if (this.mode == Mode.SETTINGS) {
            return new String[]{"T\u00f9y ch\u1ecdn"};
        }
        if (this.mode == Mode.OPTION_CONFIRM) {
            return new String[]{"C\u00f3", "Kh\u00f4ng"};
        }
        if (this.mode == Mode.RIDE) {
            return RIDE_LABELS;
        }
        if (this.mode == Mode.TRANSMIT) {
            return TRANSMIT_DESTINATIONS;
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            return PORTABLE_SHOP_LABELS;
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            return new String[]{"Mua"};
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            return new String[]{"X\u00e1c nh\u1eadn", "Kh\u00f4ng"};
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            return new String[]{"X\u00e1c nh\u1eadn", "Ph\u1ea3n h\u1ed3i"};
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            return this.sourceWharfLabels();
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            return this.sourceConvenienceLabels();
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            return SOURCE_WORLD_SHOP_LABELS;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            return new String[]{"B\u00e1n \u0111i"};
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return new String[]{"X\u00e1c nh\u1eadn", "Kh\u00f4ng"};
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return new String[]{"X\u00e1c \u0111\u1ecbnh", "Quay l\u1ea1i"};
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            return SOURCE_PET_BANK_LABELS;
        }
        if (this.mode == Mode.WARDROBE) {
            return new String[]{"T\u1ee7 th\u1eddi trang"};
        }
        if (this.mode == Mode.FASHION_SHOP) {
            return FASHION_SHOP_LABELS;
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM) {
            return new String[]{"Mua", "H\u1ee7y"};
        }
        if (this.mode == Mode.FASHION_OPEN_CONFIRM) {
            return new String[]{"M\u1edf t\u00fai", "H\u1ee7y"};
        }
        if (this.mode == Mode.FASHION_REVEAL) {
            return new String[]{"Ti\u1ebfp t\u1ee5c"};
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            return new String[]{"\u0110\u1ed5i m\u1ea3nh"};
        }
        if (this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            return new String[]{"\u0110\u1ed5i", "H\u1ee7y"};
        }
        if (this.mode == Mode.CHALLENGE) {
            return new String[]{"T\u00e1i \u0111\u1ea5u Th\u1ee7 l\u0129nh", "Giftcode"};
        }
        if (this.mode == Mode.GIFT_CODE) {
            return new String[]{"Giftcode"};
        }
        return MENU_LABELS;
    }

    private int wheelRowCount(VqsvGameRuntime.Scene scene) {
        if (this.mode == Mode.BAG) {
            return VqsvPanelRuntime.bagRows(scene, this.bagTab).size();
        }
        if (this.mode == Mode.TASK) {
            return VqsvPanelRuntime.taskRowsForRender(scene, this.taskTab).size();
        }
        if (this.mode == Mode.TASK_MAP) {
            return 1;
        }
        if (this.mode == Mode.TASK_OPTION) {
            return this.taskOptionData.options.length;
        }
        if (this.mode == Mode.PETMAP) {
            return VqsvPanelRuntime.petmapRowsForRender(scene, this.petmapTab).size();
        }
        if (this.mode == Mode.TRANSMIT) {
            return TRANSMIT_DESTINATIONS.length;
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            return this.portableShopItemCount();
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            return 2;
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            return 2;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            return VqsvPanelRuntime.sourceWorldShopSellRows(scene).size();
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return 2;
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return 2;
        }
        if (this.mode == Mode.WARDROBE) {
            return SourceFashionCatalog.instance().records().size();
        }
        if (this.mode == Mode.FASHION_SHOP) {
            return FASHION_SHOP_LABELS.length;
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            return FashionEconomyCatalog.instance().entries().size();
        }
        return this.labels().length;
    }

    private String closeTrace() {
        if (this.mode == Mode.GAMESYSTEM) {
            return "game.h.n close gamesystem.ui -> P=0";
        }
        if (this.mode == Mode.BAG) {
            return "game.h.ac close bag.ui -> P=0";
        }
        if (this.mode == Mode.TASK) {
            return "game.h.S close task.ui -> P=0";
        }
        if (this.mode == Mode.TASK_MAP) {
            return "task.map close -> task.ui";
        }
        if (this.mode == Mode.TASK_OPTION) {
            return "game.k.aG close taskOption.ui";
        }
        if (this.mode == Mode.RECORD) {
            return "game.h.O close record.ui -> P=0";
        }
        if (this.mode == Mode.PETMAP) {
            return "game.h.Q close petmap.ui -> P=0";
        }
        if (this.mode == Mode.BADGE) {
            return "game.h.X close badge.ui -> P=0";
        }
        if (this.mode == Mode.SAVE) {
            return "game.h.K close msgtip.ui -> P=0";
        }
        if (this.mode == Mode.HELP) {
            return "game.h.v close help1.ui -> P=13";
        }
        if (this.mode == Mode.SETTINGS) {
            return "game.h.x close help.ui -> P=13";
        }
        if (this.mode == Mode.OPTION_CONFIRM) {
            return "game.h.n close option.ui f=0";
        }
        if (this.mode == Mode.RIDE) {
            return "game.h.ae close ride.ui -> P=0";
        }
        if (this.mode == Mode.TRANSMIT) {
            return "game.k.i close transmit.ui -> P=8";
        }
        if (this.mode == Mode.PORTABLE_SHOP) {
            return "game.k.aD close bodyShop.ui -> P=6";
        }
        if (this.mode == Mode.PORTABLE_SHOP_BUY) {
            return "game.k.a(" + this.sourceShopTraceContext() + ") close shopbuy.ui -> P=14";
        }
        if (this.mode == Mode.PORTABLE_SHOP_CONFIRM) {
            return "game.k.a(" + this.sourceShopTraceContext() + ") close msgyn.ui -> shopbuy.ui";
        }
        if (this.mode == Mode.PORTABLE_SHOP_SERVICE_CONFIRM) {
            return "game.k.aD close smsInfo.ui -> bodyShop.ui";
        }
        if (this.mode == Mode.SOURCE_EAST_WHARF) {
            return "game.k.aP close " + (this.sourceWharfIndex == 4 ? "wharf2.ui" : "wharf1.ui") + " -> world state0";
        }
        if (this.mode == Mode.SOURCE_CONVENIENCE_SHOP) {
            return "game.k.aT close wharf2.ui -> world state0";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP) {
            return "game.k.G close shop.ui source world shop -> P=0";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL) {
            return "game.k.P close shopbuy.ui source sell -> shop.ui";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_SELL_CONFIRM) {
            return "game.k.P close msgyn.ui source sell -> shopbuy.ui";
        }
        if (this.mode == Mode.SOURCE_WORLD_SHOP_RECOVER_CONFIRM) {
            return "game.k.G close msgRecover.ui source recovery -> shop.ui selected=2";
        }
        if (this.mode == Mode.SOURCE_PET_BANK) {
            return "game.k.E close shop.ui pet bank -> P=0";
        }
        if (this.mode == Mode.FASHION_SHOP) {
            return "FASH-I3-I3 close fashionShop.ui -> bodyShop.ui";
        }
        if (this.mode == Mode.FASHION_BUY_CONFIRM) {
            return "FASH-I3-I3 close fashionBuyConfirm.ui -> fashionShop.ui";
        }
        if (this.mode == Mode.FASHION_OPEN_CONFIRM) {
            return "FASH-I3-I3 close fashionOpenConfirm.ui -> fashionShop.ui";
        }
        if (this.mode == Mode.FASHION_REVEAL) {
            return "FASH-I3-I3 close fashionReveal.ui";
        }
        if (this.mode == Mode.FASHION_EXCHANGE) {
            return "FASH-I3-I3 close fashionExchange.ui -> fashionShop.ui";
        }
        if (this.mode == Mode.FASHION_EXCHANGE_CONFIRM) {
            return "FASH-I3-I3 close fashionExchangeConfirm.ui -> fashionExchange.ui";
        }
        return "game.h.l back close gamemenu.ui -> P=0";
    }

    private static String portableShopDescription(VqsvGameRuntime.Scene scene, int n) {
        switch (n) {
            case 1: {
                long l = scene.session.progression.playTime.elapsedMillis();
                DailyBadgeRewardService.Status status = DAILY_BADGE_REWARD_SERVICE.status(scene.session.progression.dailyBadgeLastClaimEpochMillis, scene.session.progression.dailyBadgeLastClaimPlayTimeMillis, l);
                return "M\u1ed7i 24 gi\u1edd ch\u01a1i nh\u1eadn 10 Huy hi\u1ec7u. " + (String)(status.available ? "C\u00f3 th\u1ec3 nh\u1eadn ngay." : "Nh\u1eadn l\u1ea1i sau " + WorldRealtimeClock.displayRemaining(status.remainingMillis) + ".");
            }
            case 2: {
                return "Mua t\u00fai m\u00f9, m\u1edf trang ph\u1ee5c v\u00e0 \u0111\u1ed5i m\u1ea3nh th\u1eddi trang.";
            }
            case 3: {
                return "Mua t\u00e0i li\u1ec7u, trang s\u1ee9c v\u00e0 nguy\u00ean li\u1ec7u ti\u1ebfn h\u00f3a.";
            }
        }
        return "T\u00f9y th\u1eddi mua s\u1eafm c\u00e1c lo\u1ea1i \u0111\u1ea1o c\u1ee5, gi\u00e0 tr\u1ebb kh\u00f4ng g\u1ea1t.";
    }

    private static int portableShopSyntheticRowAt(int n, int n2) {
        if (n >= 66 && n <= 190 && n2 >= 156 && n2 <= 174) {
            return 3;
        }
        return -1;
    }

    private static String portableShopServiceTitle(int n) {
        if (n == 3) {
            return "Mua \u0111\u1eb3ng c\u1ea5p";
        }
        if (n == 4) {
            return "Nh\u1eadn huy hi\u1ec7u h\u00e0ng ng\u00e0y";
        }
        if (n == 2) {
            return "Mua s\u1eafm kim ti\u1ec1n";
        }
        return "X\u00e1c nh\u1eadn";
    }

    private static int portableShopProductRow(int n) {
        if (n == 4) {
            return 1;
        }
        return 0;
    }

    private void openPortableShopBuy(VqsvGameRuntime.Scene scene, int n, byte by, String string) {
        this.openPortableShopBuy(scene, n, by, string, false);
    }

    private void openPortableShopBuy(VqsvGameRuntime.Scene scene, int n, byte by, String string, boolean bl) {
        this.shopTable = n;
        this.shopBucket = by;
        this.portableShopReturnToWorld = bl;
        this.portableShopReturnToSourceWorldShop = false;
        this.portableShopReturnToSourceConvenience = false;
        this.mode = Mode.PORTABLE_SHOP_BUY;
        this.selected = 0;
        this.listScroll = 0;
        this.openedTicks = 0;
        scene.session.story.trace().add(string + " rows=" + this.portableShopItemCount() + " table=" + this.shopTable + " bucket=" + this.shopBucket);
    }

    private int portableShopItemCount() {
        int n = 0;
        while (this.portableShopSourceItem(n) != null) {
            ++n;
        }
        return n;
    }

    private String sourceShopTraceContext() {
        if (this.shopTable == 4 && this.shopBucket == 0) {
            return "byte4,0";
        }
        if (this.shopTable == 3 && this.shopBucket == 2) {
            return "3,2";
        }
        return this.shopTable + "," + this.shopBucket;
    }

    private ItemDefinition portableShopSourceItem(int n) {
        if (n < 0) {
            return null;
        }
        if (this.shopTable == 3 && this.shopBucket == 2) {
            int n2 = this.portableShopLegacyHeldCount();
            if (n < n2) {
                return VqsvPanelRuntime.portableShopHeldItemEquipment(n) ? VqsvPanelRuntime.sourceEquipmentItem(n) : VqsvSourceOps.sourceMaterialItem(n);
            }
            UnifiedEvolutionCatalog.MaterialSource materialSource = this.portableShopEvolutionOverlay(n);
            return materialSource == null ? null : VqsvSourceOps.sourceMaterialItem(materialSource.runtimeMaterialId);
        }
        if (this.shopTable == 4 && this.shopBucket == 0) {
            int n3 = this.portableShopLegacyItemCount();
            if (n < n3) {
                return VqsvSourceOps.sourceItem(VqsvPanelRuntime.portableShopLegacySourceItemId(n));
            }
            UnifiedItemAliasRecord unifiedItemAliasRecord = this.portableShopOrdinaryAliasOffer(n);
            if (unifiedItemAliasRecord == null) {
                return null;
            }
            UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().requireActive(unifiedItemAliasRecord.canonicalKey);
            return new ItemDefinition(unifiedItemAliasRecord, unifiedItemRecord, 0);
        }
        return null;
    }

    private int portableShopOriginalPrice(int n) {
        return PORTABLE_SHOP_SERVICE.originalPrice(this.portableShopStockKind(n), this.portableShopSourcePrice(n), this.portableShopCurrency(n));
    }

    private int portableShopSourcePrice(int n) {
        if (this.shopTable == 3 && this.shopBucket == 2) {
            UnifiedEvolutionCatalog.MaterialSource materialSource = this.portableShopEvolutionOverlay(n);
            if (materialSource != null) {
                return materialSource.price;
            }
            BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
            return battleHeldItemRow == null ? 0 : battleHeldItemRow.priceOrValue;
        }
        if (this.shopTable == 4 && this.shopBucket == 0) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(this.portableShopCanonicalItemId(n));
            return battleItemRow == null ? 0 : battleItemRow.priceOrValue;
        }
        return 0;
    }

    private int portableShopPrice(int n) {
        if (this.portableShopSourceItem(n) == null) {
            return 0;
        }
        return PORTABLE_SHOP_SERVICE.unitPrice(this.portableShopPricingPolicy(n), this.portableShopOriginalPrice(n), this.portableShopCurrency(n));
    }

    private int portableShopCurrency(int n) {
        if (this.shopTable == 3 && this.shopBucket == 2) {
            UnifiedEvolutionCatalog.MaterialSource materialSource = this.portableShopEvolutionOverlay(n);
            if (materialSource != null) {
                return materialSource.currencyCode;
            }
            BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
            return battleHeldItemRow == null ? 0 : battleHeldItemRow.currencyOrType;
        }
        if (this.shopTable == 4 && this.shopBucket == 0) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(this.portableShopCanonicalItemId(n));
            return battleItemRow == null ? 0 : battleItemRow.currencyOrType;
        }
        return 0;
    }

    private static int shopCurrencyCell(int n) {
        return VqsvShopCurrencyRenderer.iconCell(n);
    }

    private void openPortableShopConfirm(VqsvGameRuntime.Scene scene) {
        ItemDefinition itemDefinition = this.portableShopSourceItem(this.selected);
        PortableShopService.ConfirmOpenResult confirmOpenResult = PORTABLE_SHOP_SERVICE.planConfirmOpen(itemDefinition != null, this.portableShopStockKind(this.selected), this.portableShopInventoryItemId(this.selected), this.portableShopSourcePrice(this.selected), this.portableShopCurrency(this.selected), this.portableShopPricingPolicy(this.selected), scene.session.inventory.bagItems, scene.session.inventory.materialItems, scene.session.inventory.equipmentItems);
        if (confirmOpenResult.outcome == PortableShopService.ConfirmOpenOutcome.INVALID_ROW) {
            scene.text = TextBox.msgWarm("Kh\u00f4ng c\u00f3 \u0111\u1ea1o c\u1ee5 b\u00e1n", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            return;
        }
        if (confirmOpenResult.outcome == PortableShopService.ConfirmOpenOutcome.FULL) {
            scene.text = TextBox.msgWarm("\u0110\u1ea1o c\u1ee5 n\u00e0y \u0111\u00e3 \u0111\u1ee7", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") shop full item=" + this.selected + " count=" + confirmOpenResult.quote.currentCount);
            return;
        }
        this.shopConfirmItemId = this.selected;
        this.shopConfirmQuantity = confirmOpenResult.quote.quantity;
        this.shopConfirmCurrency = confirmOpenResult.quote.sourceCurrencyCode;
        this.shopConfirmTotal = confirmOpenResult.quote.total;
        this.mode = Mode.PORTABLE_SHOP_CONFIRM;
        this.openedTicks = 0;
        scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") open msgyn.ui item=" + this.shopConfirmItemId + " qty=" + this.shopConfirmQuantity + " total=" + this.shopConfirmTotal + " currency=" + this.shopConfirmCurrency);
    }

    private void closePortableShopConfirm(VqsvGameRuntime.Scene scene, String string) {
        this.mode = Mode.PORTABLE_SHOP_BUY;
        this.shopConfirmItemId = -1;
        this.shopConfirmQuantity = 1;
        this.shopConfirmTotal = 0;
        this.shopConfirmCurrency = 0;
        this.openedTicks = 0;
        scene.session.story.trace().add("PORTED/PARTIAL panel game.k.a(" + this.sourceShopTraceContext() + ") close msgyn.ui return shopbuy.ui reason=" + string);
    }

    private void syncPortableShopConfirm(VqsvGameRuntime.Scene scene) {
        PortableShopService.Quote quote = this.portableShopQuote(scene, this.shopConfirmItemId, this.shopConfirmQuantity);
        this.shopConfirmQuantity = quote.outcome == PortableShopService.QuoteOutcome.READY ? quote.quantity : 1;
        this.shopConfirmCurrency = quote.sourceCurrencyCode;
        this.shopConfirmTotal = quote.total;
    }

    private int portableShopCurrentCount(VqsvGameRuntime.Scene scene, int n) {
        return PORTABLE_SHOP_SERVICE.currentCount(this.portableShopStockKind(n), scene.session.inventory.bagItems, scene.session.inventory.materialItems, scene.session.inventory.equipmentItems, this.portableShopInventoryItemId(n));
    }

    private int portableShopMaxQuantity(VqsvGameRuntime.Scene scene, int n) {
        return PORTABLE_SHOP_SERVICE.maxQuantity(this.portableShopStockKind(n), scene.session.inventory.bagItems, scene.session.inventory.materialItems, scene.session.inventory.equipmentItems, this.portableShopInventoryItemId(n));
    }

    private PortableShopService.StockKind portableShopStockKind(int n) {
        if (this.shopTable == 3 && this.shopBucket == 2) {
            return VqsvPanelRuntime.portableShopHeldItemEquipment(n) ? PortableShopService.StockKind.EQUIPMENT : PortableShopService.StockKind.MATERIAL;
        }
        if (this.shopTable == 4 && this.shopBucket == 0) {
            return PortableShopService.StockKind.BAG_ITEM;
        }
        return null;
    }

    private int portableShopInventoryItemId(int n) {
        if (this.shopTable == 3 && this.shopBucket == 2 && !VqsvPanelRuntime.portableShopHeldItemEquipment(n)) {
            UnifiedEvolutionCatalog.MaterialSource materialSource = this.portableShopEvolutionOverlay(n);
            if (materialSource != null) {
                return materialSource.runtimeMaterialId;
            }
            return VqsvSourceOps.sourceHeldTableMaterialInventoryId(n);
        }
        if (this.shopTable == 4 && this.shopBucket == 0) {
            return this.portableShopCanonicalItemId(n);
        }
        return n;
    }

    private PortableShopService.Quote portableShopQuote(VqsvGameRuntime.Scene scene, int n, int n2) {
        ItemDefinition itemDefinition = this.portableShopSourceItem(n);
        return PORTABLE_SHOP_SERVICE.quote(itemDefinition != null, this.portableShopStockKind(n), this.portableShopInventoryItemId(n), n2, this.portableShopSourcePrice(n), this.portableShopCurrency(n), this.portableShopPricingPolicy(n), scene.session.inventory.bagItems, scene.session.inventory.materialItems, scene.session.inventory.equipmentItems);
    }

    private void commitPortableShopItem(VqsvGameRuntime.Scene scene) {
        ItemDefinition itemDefinition = this.portableShopSourceItem(this.shopConfirmItemId);
        if (itemDefinition == null) {
            scene.text = TextBox.msgWarm("Kh\u00f4ng c\u00f3 \u0111\u1ea1o c\u1ee5 b\u00e1n", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.closePortableShopConfirm(scene, "missing row on commit");
            return;
        }
        PortableShopService.PurchaseResult purchaseResult = PORTABLE_SHOP_SERVICE.purchase(true, this.portableShopStockKind(this.shopConfirmItemId), this.portableShopInventoryItemId(this.shopConfirmItemId), this.shopConfirmQuantity, this.portableShopSourcePrice(this.shopConfirmItemId), this.portableShopCurrency(this.shopConfirmItemId), itemDefinition.bagChannel, this.portableShopPricingPolicy(this.shopConfirmItemId), scene.session.inventory.bagItems, scene.session.inventory.materialItems, scene.session.inventory.equipmentItems, scene.session.inventory.currency);
        PortableShopService.PurchaseRoute purchaseRoute = PORTABLE_SHOP_SERVICE.routePurchase(purchaseResult);
        if (purchaseRoute.outcome == PortableShopService.PurchaseRouteOutcome.FULL) {
            scene.text = TextBox.msgWarm("\u0110\u1ea1o c\u1ee5 n\u00e0y \u0111\u00e3 \u0111\u1ee7", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.closePortableShopConfirm(scene, purchaseRoute.closeReason);
            return;
        }
        if (purchaseRoute.outcome == PortableShopService.PurchaseRouteOutcome.INSUFFICIENT_CURRENCY) {
            String string = this.portableShopCurrency(this.shopConfirmItemId) == 0 ? "Kim ti\u1ec1n ch\u01b0a \u0111\u1ee7" : "S\u1ed1 l\u01b0\u1ee3ng Huy hi\u1ec7u ch\u01b0a \u0111\u1ee7";
            scene.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.closePortableShopConfirm(scene, purchaseRoute.closeReason);
            return;
        }
        if (purchaseRoute.outcome != PortableShopService.PurchaseRouteOutcome.PURCHASED) {
            scene.text = TextBox.msgWarm("Kh\u00f4ng c\u00f3 \u0111\u1ea1o c\u1ee5 b\u00e1n", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.closePortableShopConfirm(scene, purchaseRoute.closeReason);
            return;
        }
        scene.text = TextBox.msgWarm("\u0110\u00e3 th\u00e0nh c\u00f4ng mua s\u1eafm #2" + itemDefinition.name + " * " + purchaseResult.quote.storedQuantity, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        scene.session.story.trace().add("PORTED/PARTIAL panel game.k.b(" + this.sourceShopTraceContext() + ") shop buy item=" + this.shopConfirmItemId + " qty=" + purchaseResult.quote.quantity + " storedQty=" + purchaseResult.quote.storedQuantity + " total=" + purchaseResult.quote.total + " currency=" + purchaseResult.quote.sourceCurrencyCode + " originalPrice=" + purchaseResult.quote.originalPrice + " money=" + purchaseResult.moneyAfter + " badges=" + purchaseResult.badgesAfter + " count=" + purchaseResult.countAfter + " table=" + this.shopTable + " bucket=" + this.shopBucket + " stockKind=" + String.valueOf((Object)this.portableShopStockKind(this.shopConfirmItemId)) + " pricing=" + String.valueOf((Object)this.portableShopPricingPolicy(this.shopConfirmItemId)));
        this.closePortableShopConfirm(scene, purchaseRoute.closeReason);
    }

    private static boolean portableShopHeldItemEquipment(int n) {
        return n >= 0 && n <= 11;
    }

    private int portableShopLegacyHeldCount() {
        if (this.shopTable != 3 || this.shopBucket != 2) {
            return 0;
        }
        int n = 0;
        while (VqsvBattleTables.instance().heldItem(n) != null) {
            ++n;
        }
        return n;
    }

    private int portableShopLegacyItemCount() {
        if (this.shopTable != 4 || this.shopBucket != 0) {
            return 0;
        }
        int n = 0;
        while (VqsvBattleTables.instance().item(n) != null) {
            ++n;
        }
        return Math.max(0, n - 1);
    }

    private static int portableShopLegacySourceItemId(int n) {
        return n + 1;
    }

    private UnifiedItemAliasRecord portableShopOrdinaryAliasOffer(int n) {
        if (this.shopTable != 4 || this.shopBucket != 0) {
            return null;
        }
        int n2 = n - this.portableShopLegacyItemCount();
        List<UnifiedItemAliasRecord> list = UnifiedItemCatalog.instance().ordinaryShopAliases();
        return n2 < 0 || n2 >= list.size() ? null : list.get(n2);
    }

    private int portableShopCanonicalItemId(int n) {
        if (this.shopTable == 4 && this.shopBucket == 0 && n >= 0 && n < this.portableShopLegacyItemCount()) {
            return VqsvPanelRuntime.portableShopLegacySourceItemId(n);
        }
        UnifiedItemAliasRecord unifiedItemAliasRecord = this.portableShopOrdinaryAliasOffer(n);
        if (unifiedItemAliasRecord == null) {
            return n;
        }
        return UnifiedItemCatalog.instance().requireActive((String)unifiedItemAliasRecord.canonicalKey).runtimeId;
    }

    private UnifiedEvolutionCatalog.MaterialSource portableShopEvolutionOverlay(int n) {
        if (this.shopTable != 3 || this.shopBucket != 2) {
            return null;
        }
        return UnifiedEvolutionCatalog.instance().rainbowShopOverlay(n - this.portableShopLegacyHeldCount());
    }

    private PortableShopService.PricingPolicy portableShopPricingPolicy(int n) {
        return PortableShopService.PricingPolicy.SOURCE_PRICE;
    }

    private static boolean portableShopItemTableMaterial(int n) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        return battleItemRow != null && battleItemRow.behavior == 4;
    }

    private static List<SourceSellRow> sourceWorldShopSellRows(VqsvGameRuntime.Scene scene) {
        TreeSet<Integer> treeSet = new TreeSet<Integer>();
        for (BagItemState iterator2 : scene.session.inventory.bagItems.values()) {
            if (iterator2.count <= 0) continue;
            treeSet.add(iterator2.id);
        }
        for (MaterialStack materialStack : scene.session.inventory.materialItems) {
            if (materialStack.count <= 0 || !VqsvSourceOps.sourceItemTableMaterialInventoryIdUsed(materialStack.id)) continue;
            treeSet.add(VqsvSourceOps.sourceItemTableMaterialSourceId(materialStack.id));
        }
        ArrayList arrayList = new ArrayList();
        Iterator iterator = treeSet.iterator();
        while (iterator.hasNext()) {
            int n;
            int n2 = (Integer)iterator.next();
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n2);
            if (battleItemRow == null || (n = WORLD_ITEM_SHOP_SERVICE.currentCount(scene.session.inventory.bagItems, scene.session.inventory.materialItems, n2, VqsvSourceOps.sourceItemTableMaterialInventoryId(n2))) <= 0) continue;
            arrayList.add(new SourceSellRow(VqsvSourceOps.sourceItem(n2), n, battleItemRow.priceOrValue, battleItemRow.currencyOrType, WORLD_ITEM_SHOP_SERVICE.unitSalePrice(battleItemRow.priceOrValue)));
        }
        return arrayList;
    }

    private static SourceSellRow sourceWorldShopSellRowById(VqsvGameRuntime.Scene scene, int n) {
        for (SourceSellRow sourceSellRow : VqsvPanelRuntime.sourceWorldShopSellRows(scene)) {
            if (sourceSellRow.item.id != n) continue;
            return sourceSellRow;
        }
        return null;
    }

    private static List<BagRow> bagRows(VqsvGameRuntime.Scene scene, int n) {
        ArrayList<BagRow> arrayList = new ArrayList<BagRow>();
        if (n == 3) {
            if (scene.session.progression.egg.active || scene.session.inventory.specialRewards.containsKey(0)) {
                arrayList.add(VqsvPanelRuntime.sourceEggSpecialRow(scene));
            }
            for (SpecialRewardState specialRewardState : scene.session.inventory.specialRewards.values()) {
                if (specialRewardState.id == 0 || !VqsvPanelRuntime.sourceSpecialVisible(specialRewardState)) continue;
                arrayList.add(VqsvPanelRuntime.sourceSpecialRewardRow(scene, specialRewardState));
            }
            arrayList.sort(Comparator.comparingInt(bagRow -> bagRow.specialId));
            return arrayList;
        }
        if (n == 1) {
            for (EquipmentState equipmentState : scene.session.inventory.equipmentItems) {
                ItemDefinition itemDefinition = VqsvPanelRuntime.sourceEquipmentItem(equipmentState.id);
                arrayList.add(new BagRow(itemDefinition, 1, false, equipmentState.id, VqsvSourceOps.sourceEquipmentEquipped(equipmentState) ? "\u0110\u00e3 mang theo" : ""));
            }
            arrayList.sort(Comparator.comparingInt(bagRow -> bagRow.item.id));
            return arrayList;
        }
        if (n == 2) {
            for (MaterialStack materialStack : scene.session.inventory.materialItems) {
                if (materialStack.count <= 0 || VqsvSourceOps.sourceItemTableMaterialInventoryIdUsed(materialStack.id)) continue;
                arrayList.add(new BagRow(VqsvPanelRuntime.sourceMaterialItem(materialStack.id), materialStack.count));
            }
            arrayList.sort(Comparator.comparingInt(bagRow -> bagRow.item.id));
            return arrayList;
        }
        if (n != 0) {
            return arrayList;
        }
        for (BagItemState object : scene.session.inventory.bagItems.values()) {
            if (object.count <= 0) continue;
            arrayList.add(new BagRow(VqsvSourceOps.sourceItem(object.id), VqsvSourceOps.sourceItemCount(scene, object.id)));
        }
        for (MaterialStack materialStack : scene.session.inventory.materialItems) {
            int n2;
            if (materialStack.count <= 0 || !VqsvSourceOps.sourceItemTableMaterialInventoryIdUsed(materialStack.id) || scene.session.inventory.bagItems.containsKey(n2 = VqsvSourceOps.sourceItemTableMaterialSourceId(materialStack.id))) continue;
            arrayList.add(new BagRow(VqsvSourceOps.sourceItem(n2), VqsvSourceOps.sourceItemCount(scene, n2)));
        }
        arrayList.sort(Comparator.comparingInt(bagRow -> bagRow.item.id));
        return arrayList;
    }

    private static ItemDefinition sourceEquipmentItem(int n) {
        return VqsvSourceOps.sourceEquipmentItem(n);
    }

    private static ItemDefinition sourceMaterialItem(int n) {
        return VqsvSourceOps.sourceMaterialItem(n);
    }

    private static int[] bagRowBackgrounds(int n) {
        if (n == 1) {
            return BAG_EQUIP_ROW_BACKGROUNDS;
        }
        if (n == 2) {
            return BAG_MATERIAL_ROW_BACKGROUNDS;
        }
        return BAG_ROW_BACKGROUNDS;
    }

    private static int[] bagRowIcons(int n) {
        if (n == 1) {
            return BAG_EQUIP_ROW_ICONS;
        }
        if (n == 2) {
            return BAG_MATERIAL_ROW_ICONS;
        }
        if (n == 3) {
            return BAG_SPECIAL_ROW_ICONS;
        }
        return BAG_ROW_ICONS;
    }

    private static int[] bagRowNames(int n) {
        if (n == 1) {
            return BAG_EQUIP_ROW_NAMES;
        }
        if (n == 2) {
            return BAG_MATERIAL_ROW_NAMES;
        }
        if (n == 3) {
            return BAG_SPECIAL_ROW_NAMES;
        }
        return BAG_ROW_NAMES;
    }

    private static int[] bagRowCounts(int n) {
        if (n == 1) {
            return BAG_EQUIP_ROW_STATUS;
        }
        if (n == 2) {
            return BAG_MATERIAL_ROW_COUNTS;
        }
        if (n == 3) {
            return BAG_SPECIAL_ROW_COUNTS;
        }
        return BAG_ROW_COUNTS;
    }

    private static int bagDescriptionWidget(int n) {
        if (n == 1) {
            return 85;
        }
        if (n == 2) {
            return 124;
        }
        if (n == 3) {
            return 163;
        }
        return 46;
    }

    private static BagRow sourceEggSpecialRow(VqsvGameRuntime.Scene scene) {
        int n;
        int n2;
        SpecialRewardRow specialRewardRow = VqsvBattleTables.instance().specialReward(0);
        int n3 = specialRewardRow == null ? -1 : specialRewardRow.nameTextId;
        int n4 = n2 = specialRewardRow == null ? 0 : specialRewardRow.iconCell;
        int n5 = scene.session.progression.egg.active ? (specialRewardRow == null ? -1 : specialRewardRow.descriptionTextId) : 634;
        VqsvBattleTables vqsvBattleTables = VqsvBattleTables.instance();
        String string = vqsvBattleTables.text(n3, "\u1ea4p tr\u1ee9ng");
        String string2 = vqsvBattleTables.text(n5, "");
        SpecialRewardState specialRewardState = scene.session.inventory.specialRewards.get(0);
        int n6 = n = specialRewardState == null ? 0 : Math.max(0, specialRewardState.stackCount);
        Object object = !scene.session.progression.egg.active ? "0 c\u00e1i" : (VqsvPanelRuntime.sourceEggReady(scene) ? "Ho\u00e0n th\u00e0nh - " + n + " c\u00e1i" : n + " c\u00e1i");
        ItemDefinition itemDefinition = new ItemDefinition(0, n3, n2, n5, string, string2, 3);
        return new BagRow(itemDefinition, n, true, 0, (String)object);
    }

    private static boolean sourceSpecialVisible(SpecialRewardState specialRewardState) {
        return VqsvSourceOps.sourceSpecialVisible(specialRewardState);
    }

    private static boolean sourceRideUnlocked(VqsvGameRuntime.Scene scene, int n) {
        return VqsvRideRuntime.rideUnlocked(scene, n);
    }

    private static boolean sourceRideUsable(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.progression.ride.selectionOutcome(n, VqsvPanelRuntime.sourceRideUnlocked(scene, n)) == RideProgression.SelectionOutcome.READY;
    }

    private static int rideSlotAt(VqsvUiLayout vqsvUiLayout, int n, int n2) {
        int n3 = -1;
        int n4 = Integer.MAX_VALUE;
        for (int i = 0; i < RIDE_LABELS.length; ++i) {
            int n5;
            VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(i + 4);
            if (uiWidget == null) continue;
            int n6 = Math.max(34, uiWidget.w);
            if (n < uiWidget.x - 4 || n > uiWidget.x + n6 + 8 || n2 < uiWidget.y - 28 || n2 > uiWidget.y + 24 || (n5 = Math.abs(n - (uiWidget.x + n6 / 2))) >= n4) continue;
            n3 = i;
            n4 = n5;
        }
        return n3;
    }

    private static BagRow sourceSpecialRewardRow(VqsvGameRuntime.Scene scene, SpecialRewardState specialRewardState) {
        ItemDefinition itemDefinition = VqsvSourceOps.sourceSpecialRewardItem(specialRewardState.id);
        int n = VqsvSourceOps.sourceSpecialDisplayCount(specialRewardState);
        boolean bl = V4EggCatalog.isV4Egg(specialRewardState.id);
        Object object = VqsvPanelRuntime.specialStatus(specialRewardState);
        if (bl && scene.session.progression.egg.active && scene.session.progression.egg.activeEggItemId == specialRewardState.id) {
            object = scene.session.progression.egg.ready() ? "Ho\u00e0n th\u00e0nh - " + n + " c\u00e1i" : "\u0110ang \u1ea5p - " + n + " c\u00e1i";
        }
        return new BagRow(itemDefinition, n, bl, specialRewardState.id, (String)object);
    }

    private static String specialStatus(SpecialRewardState specialRewardState) {
        if (specialRewardState.id == 0) {
            return String.valueOf(Math.max(0, specialRewardState.stackCount));
        }
        if (VqsvSourceOps.sourceSpecialStackable(specialRewardState.id)) {
            return String.valueOf(Math.max(0, specialRewardState.stackCount));
        }
        return "";
    }

    private static int value(short[] sArray, int n, int n2) {
        return sArray == null || n < 0 || n >= sArray.length ? n2 : sArray[n];
    }

    private static List<TaskRow> taskRowsForRender(VqsvGameRuntime.Scene scene, int n) {
        List<String> list = n == 0 ? VqsvPanelRuntime.loadMainTasks() : VqsvPanelRuntime.loadBranchTasks();
        ArrayList<TaskRow> arrayList = new ArrayList<TaskRow>();
        if (list.isEmpty()) {
            return arrayList;
        }
        int n2 = Math.max(1, list.size() / 2);
        if (n == 1) {
            List<BranchTask> list2 = VqsvPanelRuntime.sourceBranchTasksForRender(scene);
            int n3 = Math.min(n2, list2.size());
            for (int i = 0; i < n3; ++i) {
                BranchTask branchTask = list2.get(i);
                int n4 = VqsvPanelRuntime.clamp(branchTask.taskId, 0, n2 - 1);
                String string = list.get(n4);
                Object object = n4 + n2 < list.size() ? list.get(n4 + n2) : string;
                SourceTaskOfferCatalog.Offer offer = SourceTaskOfferCatalog.offer(branchTask.taskId);
                if (scene != null && offer.grantedWorldFlag >= 0 && scene.session.world.sourceWorldFlags.contains(offer.grantedWorldFlag) && !offer.grantedQuestTokenLabel.isEmpty()) {
                    object = (String)object + "\nV\u1eadt ph\u1ea9m nhi\u1ec7m v\u1ee5: " + offer.grantedQuestTokenLabel;
                }
                arrayList.add(new TaskRow(i + 1, string, (String)object, branchTask.status == 3));
            }
            return arrayList;
        }
        int n5 = Math.min(n2, Math.max(1, VqsvPanelRuntime.mainTaskCursor(scene) + 1));
        for (int i = 0; i < n5; ++i) {
            String string = list.get(i);
            String string2 = i + n2 < list.size() ? list.get(i + n2) : string;
            boolean bl = i < VqsvPanelRuntime.mainTaskCursor(scene);
            arrayList.add(new TaskRow(i + 1, string, string2, bl));
        }
        return arrayList;
    }

    private static int mainTaskCursor(VqsvGameRuntime.Scene scene) {
        if (scene == null) {
            return 0;
        }
        return Math.max(0, scene.session.story.mainTaskProgress);
    }

    private static List<BranchTask> sourceBranchTasksForRender(VqsvGameRuntime.Scene scene) {
        if (scene == null) {
            return Collections.emptyList();
        }
        return scene.session.story.branchTasks;
    }

    private static String taskProgressText(VqsvGameRuntime.Scene scene, int n) {
        if (n == 0) {
            int n2 = Math.max(1, VqsvPanelRuntime.loadMainTasks().size() / 2);
            int n3 = VqsvPanelRuntime.mainTaskCursor(scene) * 1000 / n2;
            if (scene != null && scene.sourcePremiumUiPercent) {
                return n3 / 10 + "." + n3 % 10 + "%";
            }
            int n4 = n3 % 10;
            if (n4 == 0) {
                n4 = 1;
            }
            return n3 / 50 + "." + n4 + "%";
        }
        int n5 = Math.max(1, VqsvPanelRuntime.loadBranchTasks().size() / 2);
        int n6 = 0;
        for (BranchTask branchTask : VqsvPanelRuntime.sourceBranchTasksForRender(scene)) {
            if (branchTask.status != 3) continue;
            ++n6;
        }
        int n7 = n6 * 1000 / n5;
        return n7 / 10 + "." + n7 % 10 + "%";
    }

    private static List<String> loadMainTasks() {
        if (mainTaskRows == null) {
            mainTaskRows = VqsvPanelRuntime.loadTaskScript("data__script__mTask.mid.json");
        }
        return mainTaskRows;
    }

    private static List<String> loadBranchTasks() {
        if (branchTaskRows == null) {
            branchTaskRows = VqsvPanelRuntime.loadTaskScript("data__script__bTask.mid.json");
        }
        return branchTaskRows;
    }

    private static String helpEffectText(int n) {
        int n2 = n <= 10 ? 311 + n : 333 + n - 11;
        List<String> list = VqsvPanelRuntime.loadChsRows();
        return n2 >= 0 && n2 < list.size() ? list.get(n2) : "an.f(" + n2 + ")";
    }

    private static List<String> loadChsRows() {
        if (chsRows == null) {
            chsRows = VqsvPanelRuntime.loadTaskScript("data__script__chs.mid.json");
        }
        return chsRows;
    }

    private static List<String> loadTaskScript(String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            Path path = assetPaths.modulesRoot().resolve("script").resolve("decoded").resolve(string);
            String string2 = new ResourceLocator(assetPaths).readUtf8(path);
            Matcher matcher = TASK_TEXT_PATTERN.matcher(string2);
            while (matcher.find()) {
                String string3 = matcher.group(1);
                arrayList.add(TextBox.decodeMojibake(string3));
            }
        }
        catch (RuntimeException runtimeException) {
            arrayList.clear();
        }
        return arrayList;
    }

    private static List<PetmapRow> petmapRows(int n) {
        ArrayList<PetmapRow> arrayList = new ArrayList<PetmapRow>();
        VqsvBattleTables vqsvBattleTables = VqsvBattleTables.instance();
        for (int i = 0; i < 202; ++i) {
            BattleSpeciesRow battleSpeciesRow = vqsvBattleTables.species(i);
            if (battleSpeciesRow == null || !battleSpeciesRow.validForBattle() || battleSpeciesRow.element != n) continue;
            arrayList.add(new PetmapRow(i, battleSpeciesRow.name("Pet " + i), battleSpeciesRow.spriteId, false, false));
        }
        return arrayList;
    }

    private static List<PetmapRow> petmapRowsForRender(VqsvGameRuntime.Scene scene, int n) {
        List<PetmapRow> list = VqsvPanelRuntime.petmapRows(n);
        for (int i = 0; i < list.size(); ++i) {
            PetmapRow petmapRow = list.get(i);
            byte by = scene == null ? (byte)0 : scene.session.progression.collection.status(petmapRow.speciesId);
            list.set(i, new PetmapRow(petmapRow.speciesId, petmapRow.name, petmapRow.spriteId, by > 0, by == 2));
        }
        return list;
    }

    private static int ownedCount(List<PetmapRow> list) {
        int n = 0;
        for (PetmapRow petmapRow : list) {
            if (!petmapRow.owned) continue;
            ++n;
        }
        return n;
    }

    private static int collectedSpeciesByRelationClass(VqsvGameRuntime.Scene scene, int n) {
        return scene.session.progression.collection.countCollected(n2 -> {
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n2);
            return battleSpeciesRow != null && battleSpeciesRow.relationClass == n;
        });
    }

    private static String sourcePlayTime(long l) {
        long l2 = Math.max(0L, l) / 1000L;
        long l3 = l2 % 60L;
        long l4 = l2 / 60L % 60L;
        long l5 = l2 / 3600L;
        return l5 + "'" + l4 + "\"" + (l3 < 10L ? "0" : "") + l3;
    }

    private static boolean sourceBadgeAchieved(VqsvGameRuntime.Scene scene, int n) {
        return scene != null && scene.session.progression.badges.achieved(n);
    }

    private static String badgeName(int n) {
        UnifiedBadgeCatalog.Record record = UnifiedBadgeCatalog.instance().byRuntimeId(n);
        if (record != null) {
            return record.name;
        }
        BadgeRow badgeRow = VqsvBattleTables.instance().badge(n);
        return badgeRow == null ? "Huy hi\u1ec7u " + (n + 1) : badgeRow.name("Huy hi\u1ec7u " + (n + 1));
    }

    private static String badgeDescription(VqsvGameRuntime.Scene scene, int n) {
        UnifiedBadgeCatalog.Record record = UnifiedBadgeCatalog.instance().byRuntimeId(n);
        if (record != null) {
            return record.description;
        }
        BadgeRow badgeRow = VqsvBattleTables.instance().badge(n);
        return badgeRow == null ? "" : badgeRow.description(VqsvPanelRuntime.sourceBadgeEnhanced(scene, n), "");
    }

    private static String badgeStatusText(VqsvGameRuntime.Scene scene, int n) {
        if (!VqsvPanelRuntime.sourceBadgeAchieved(scene, n)) {
            return "Ch\u01b0a \u0111\u1ea1t";
        }
        if (!scene.session.progression.badges.enhanceable(n)) {
            return "\u0110\u00e3 \u0111\u1ea1t - Kh\u00f4ng th\u1ec3 c\u01b0\u1eddng h\u00f3a";
        }
        return VqsvPanelRuntime.sourceBadgeEnhanced(scene, n) ? "\u0110\u00e3 \u0111\u1ea1t - \u0110\u00e3 c\u01b0\u1eddng h\u00f3a" : "\u0110\u00e3 \u0111\u1ea1t - Ch\u01b0a c\u01b0\u1eddng h\u00f3a";
    }

    private static boolean sourceBadgeEnhanced(VqsvGameRuntime.Scene scene, int n) {
        return scene != null && scene.session.progression.badges.enhanced(n);
    }

    private static int badgeDisplayCount(VqsvGameRuntime.Scene scene) {
        return VqsvPanelRuntime.badgeDisplayIds(scene).length;
    }

    private static int[] badgeDisplayIds(VqsvGameRuntime.Scene scene) {
        int n;
        int n2 = 0;
        for (UnifiedBadgeCatalog.Record record : UnifiedBadgeCatalog.instance().records()) {
            if (record.hiddenUntilOwned && !VqsvPanelRuntime.sourceBadgeAchieved(scene, record.runtimeId)) continue;
            ++n2;
        }
        Object object = new int[BADGE_SLOT_WIDGETS.length + n2];
        for (n = 0; n < BADGE_SLOT_WIDGETS.length; ++n) {
            object[n] = n;
        }
        n = BADGE_SLOT_WIDGETS.length;
        for (UnifiedBadgeCatalog.Record record : UnifiedBadgeCatalog.instance().records()) {
            if (record.hiddenUntilOwned && !VqsvPanelRuntime.sourceBadgeAchieved(scene, record.runtimeId)) continue;
            object[n++] = record.runtimeId;
        }
        return object;
    }

    private static int badgeDisplayIndexForRuntimeId(VqsvGameRuntime.Scene scene, int n) {
        int[] nArray = VqsvPanelRuntime.badgeDisplayIds(scene);
        for (int i = 0; i < nArray.length; ++i) {
            if (nArray[i] != n) continue;
            return i;
        }
        return 0;
    }

    private static int badgeRuntimeIdAtDisplayIndex(VqsvGameRuntime.Scene scene, int n) {
        int[] nArray = VqsvPanelRuntime.badgeDisplayIds(scene);
        return nArray[VqsvPanelRuntime.clamp(n, 0, nArray.length - 1)];
    }

    private static int badgeGridFirst(int n, int n2) {
        int n3 = (n2 + 5 - 1) / 5;
        int n4 = VqsvPanelRuntime.clamp(n, 0, n2 - 1) / 5;
        int n5 = VqsvPanelRuntime.clamp(n4 - 2 + 1, 0, Math.max(0, n3 - 2));
        return n5 * 5;
    }

    private static int badgeGridX(int n, int n2) {
        int n3 = n / 5;
        int n4 = n % 5;
        int n5 = Math.min(5, n2 - n3 * 5);
        int n6 = (5 - n5) * 28 / 2;
        return 50 + n6 + n4 * 28;
    }

    private static int badgeGridY(int n) {
        return 99 + n / 5 * 33;
    }

    private static void consumeKeys(VqsvGameRuntime.Scene scene) {
        scene.key0 = false;
        scene.keyBack = false;
        scene.keyUp = false;
        scene.keyDown = false;
        scene.keyLeft = false;
        scene.keyRight = false;
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static enum Mode {
        GAMEMENU,
        GAMESYSTEM,
        BAG,
        TASK,
        TASK_MAP,
        TASK_OPTION,
        RECORD,
        PETMAP,
        BADGE,
        SAVE,
        HELP,
        SETTINGS,
        OPTION_CONFIRM,
        RIDE,
        TRANSMIT,
        PORTABLE_SHOP,
        PORTABLE_SHOP_BUY,
        PORTABLE_SHOP_CONFIRM,
        PORTABLE_SHOP_SERVICE_CONFIRM,
        FASHION_SHOP,
        FASHION_BUY_CONFIRM,
        FASHION_OPEN_CONFIRM,
        FASHION_REVEAL,
        FASHION_EXCHANGE,
        FASHION_EXCHANGE_CONFIRM,
        SOURCE_EAST_WHARF,
        SOURCE_CONVENIENCE_SHOP,
        RAINBOW_CHARM,
        RAINBOW_CHARM_CONFIRM,
        SOURCE_WORLD_SHOP,
        SOURCE_WORLD_SHOP_SELL,
        SOURCE_WORLD_SHOP_SELL_CONFIRM,
        SOURCE_WORLD_SHOP_RECOVER_CONFIRM,
        SOURCE_PET_BANK,
        WARDROBE,
        CHALLENGE,
        GIFT_CODE;

    }

    private static final class TaskOptionData {
        final TaskOptionReward[] rewards;
        final String[] options;
        final String summary;

        TaskOptionData(TaskOptionReward[] taskOptionRewardArray, String[] stringArray, String string) {
            this.rewards = taskOptionRewardArray;
            this.options = stringArray;
            this.summary = string;
        }

        String option(int n) {
            if (this.options.length == 0) {
                return "";
            }
            return this.options[VqsvPanelRuntime.clamp(n, 0, this.options.length - 1)];
        }

        static TaskOptionData empty() {
            return new TaskOptionData(new TaskOptionReward[0], new String[0], "");
        }

        static TaskOptionData branchTask(int n) {
            SourceTaskOfferCatalog.Offer offer = SourceTaskOfferCatalog.offer(n);
            ArrayList<TaskOptionReward> arrayList = new ArrayList<TaskOptionReward>();
            Object object = "";
            for (SourceTaskOfferCatalog.Reward reward : offer.rewards) {
                if (reward.type == SourceTaskOfferCatalog.RewardType.ITEM) {
                    arrayList.add(TaskOptionReward.item(VqsvSourceOps.sourceItem(reward.id), "\u00d7" + reward.quantity));
                    continue;
                }
                if (reward.type == SourceTaskOfferCatalog.RewardType.MATERIAL) {
                    arrayList.add(TaskOptionReward.item(VqsvSourceOps.sourceMaterialItem(reward.id), "\u00d7" + reward.quantity));
                    continue;
                }
                if (reward.type == SourceTaskOfferCatalog.RewardType.SPECIAL_REWARD) {
                    arrayList.add(TaskOptionReward.item(VqsvSourceOps.sourceSpecialRewardItem(reward.id), "\u00d7" + reward.quantity));
                    continue;
                }
                if (reward.type == SourceTaskOfferCatalog.RewardType.FIXED_UI_ICON) {
                    arrayList.add(TaskOptionReward.fixedUiIcon(84, "\u00d7" + reward.quantity));
                    continue;
                }
                if (reward.type == SourceTaskOfferCatalog.RewardType.MONEY) {
                    arrayList.add(TaskOptionReward.fixedUiIcon(84, reward.quantity + " kim ti\u1ec1n"));
                    continue;
                }
                if (reward.type != SourceTaskOfferCatalog.RewardType.PET_SPECIES) continue;
                BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(reward.id);
                object = "#2" + (String)(battleSpeciesRow == null ? "Pet " + reward.id : battleSpeciesRow.name("Pet " + reward.id)) + " #0x" + reward.quantity;
            }
            if (offer.rewards.length == 0) {
                object = "Kh\u00f4ng c\u00f3 ph\u1ea7n th\u01b0\u1edfng v\u1eadt ph\u1ea9m";
            }
            return new TaskOptionData(arrayList.toArray(new TaskOptionReward[0]), offer.options, (String)object);
        }
    }

    private static final class TaskOptionReward {
        final int iconSprite;
        final int iconCell;
        final String label;

        TaskOptionReward(int n, int n2, String string) {
            this.iconSprite = n;
            this.iconCell = n2;
            this.label = string;
        }

        static TaskOptionReward item(ItemDefinition itemDefinition, String string) {
            return new TaskOptionReward(258, itemDefinition.iconCell, itemDefinition.name + " " + string);
        }

        static TaskOptionReward fixedUiIcon(int n, String string) {
            return new TaskOptionReward(257, n, string);
        }
    }

    private static final class BagRow {
        final ItemDefinition item;
        final int count;
        final boolean specialEgg;
        final int specialId;
        final String status;

        BagRow(ItemDefinition itemDefinition, int n) {
            this(itemDefinition, n, false, itemDefinition.id, null);
        }

        BagRow(ItemDefinition itemDefinition, int n, boolean bl, int n2, String string) {
            this.item = itemDefinition;
            this.count = n;
            this.specialEgg = bl;
            this.specialId = n2;
            this.status = string;
        }

        String statusText() {
            return this.status == null ? String.valueOf(this.count) : this.status;
        }
    }

    private static final class PetmapRow {
        final int speciesId;
        final String name;
        final int spriteId;
        final boolean seen;
        final boolean owned;

        PetmapRow(int n, String string, int n2, boolean bl, boolean bl2) {
            this.speciesId = n;
            this.name = string;
            this.spriteId = n2;
            this.seen = bl;
            this.owned = bl2;
        }
    }

    private static final class TaskRow {
        final int number;
        final String title;
        final String detail;
        final boolean completed;

        TaskRow(int n, String string, String string2, boolean bl) {
            this.number = n;
            this.title = string;
            this.detail = string2;
            this.completed = bl;
        }
    }

    private static final class SourceSellRow {
        final ItemDefinition item;
        final int count;
        final int sourcePrice;
        final int currency;
        final int unitPrice;

        SourceSellRow(ItemDefinition itemDefinition, int n, int n2, int n3, int n4) {
            this.item = itemDefinition;
            this.count = n;
            this.sourcePrice = n2;
            this.currency = n3;
            this.unitPrice = n4;
        }
    }

    private static final class TaskRouteHint {
        final int currentIndex;
        final int targetIndex;
        final int nextIndex;
        final int[] path;
        final String currentLabel;
        final String targetLabel;
        final String nextLabel;

        TaskRouteHint(int n, int n2, int n3, int[] nArray, String string, String string2, String string3) {
            this.currentIndex = n;
            this.targetIndex = n2;
            this.nextIndex = n3;
            this.path = nArray;
            this.currentLabel = string;
            this.targetLabel = string2;
            this.nextLabel = string3;
        }
    }

    private static final class TaskMapNode {
        static final int W = 40;
        static final int H = 22;
        final int sceneId;
        final int roomIndex;
        final String label;
        final int x;
        final int y;
        final String[] lines;

        TaskMapNode(int n, int n2, String string, int n3, int n4, String ... stringArray) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.label = string;
            this.x = n3;
            this.y = n4;
            this.lines = stringArray;
        }
    }
}

