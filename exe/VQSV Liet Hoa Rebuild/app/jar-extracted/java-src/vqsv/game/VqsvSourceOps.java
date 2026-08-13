/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import vqsv.battle.BattleOutcomeEngine;
import vqsv.battle.data.BattleHeldItemRow;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.SpecialRewardRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.data.ItemDefinition;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.gameplay.PetBankExpansionService;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.BagItemState;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.EquipmentEngine;
import vqsv.inventory.EquipmentState;
import vqsv.inventory.MaterialInventoryEngine;
import vqsv.inventory.MaterialStack;
import vqsv.inventory.SpecialRewardEngine;
import vqsv.inventory.SpecialRewardState;
import vqsv.pet.PetState;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.source.PetSourceAdapter;
import vqsv.ui.text.TextBox;
import vqsv.world.V4EggCatalog;

final class VqsvSourceOps {
    private static final int ITEM_TABLE_MATERIAL_OFFSET = 1000;
    private static final int HELD_TABLE_MATERIAL_OFFSET = 2000;
    private static final MaterialInventoryEngine MATERIAL_ENGINE = new MaterialInventoryEngine();
    private static final SpecialRewardEngine SPECIAL_REWARD_ENGINE = new SpecialRewardEngine();
    private static final EquipmentEngine EQUIPMENT_ENGINE = new EquipmentEngine();
    private static final BagInventoryEngine BAG_ENGINE = new BagInventoryEngine();
    private static final CurrencyEngine CURRENCY_ENGINE = new CurrencyEngine();
    private static final BattleOutcomeEngine BATTLE_OUTCOME_ENGINE = new BattleOutcomeEngine();

    private VqsvSourceOps() {
    }

    static ItemDefinition sourceSpecialRewardItem(int n) {
        if (V4EggCatalog.isV4Egg(n)) {
            V4EggCatalog v4EggCatalog = V4EggCatalog.instance();
            return new ItemDefinition(n, 0, 55, 0, v4EggCatalog.name(n), v4EggCatalog.description(n), 3);
        }
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.SPECIAL, n);
        if (unifiedItemRecord != null) {
            return new ItemDefinition(unifiedItemRecord, 3);
        }
        SpecialRewardRow specialRewardRow = VqsvBattleTables.instance().specialReward(n);
        if (specialRewardRow != null) {
            return new ItemDefinition(n, specialRewardRow.nameTextId, specialRewardRow.iconCell, specialRewardRow.descriptionTextId, specialRewardRow.name("Reward " + n), specialRewardRow.description(""), 3);
        }
        return new ItemDefinition(n, 0, 0, 0, "Reward " + n, "", 3);
    }

    static Blocking op17Item(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        ItemDefinition itemDefinition = VqsvSourceOps.sourceItem(n2);
        if (n == 0) {
            int n4 = BAG_ENGINE.remainingCapacity(scene.session.inventory.bagItems, n2);
            int n5 = Math.min(Math.max(0, n3), n4);
            int n6 = Math.max(0, n3 - n5);
            if (n5 > 0) {
                VqsvSourceOps.sourceAddItem(scene, n2, n5);
            }
            if (n6 > 0) {
                MATERIAL_ENGINE.addRewardOverflow(scene.session.inventory.materialItems, VqsvSourceOps.sourceItemTableMaterialInventoryId(n2), n6);
            }
            scene.session.story.trace().add("UNIFIED-DESIGN safe source op17 add [" + n + "," + n2 + "," + n3 + "] bagQuantity=" + n5 + " overflowQuantity=" + n6 + " bagChannel=" + itemDefinition.bagChannel + " totalCount=" + VqsvSourceOps.sourceItemCount(scene, n2));
            scene.text = VqsvSourceOps.sourceInventoryPopup("\u0110\u1ea1t \u0111\u01b0\u1ee3c: " + itemDefinition.name, n3);
        } else if (VqsvSourceOps.sourceCanRemoveItem(scene, n2, n3)) {
            VqsvSourceOps.sourceRemoveItem(scene, n2, n3);
            scene.session.story.trace().add("PORTED source op17 remove [" + n + "," + n2 + "," + n3 + "] bagChannel=" + itemDefinition.bagChannel + " count=" + VqsvSourceOps.sourceItemCount(scene, n2));
            scene.text = VqsvSourceOps.sourceInventoryPopup("M\u1ea5t: " + itemDefinition.name, n3);
        } else {
            scene.session.story.trace().add("PORTED source op17 remove-missing [" + n + "," + n2 + "," + n3 + "]");
        }
        return scene.text == null ? null : VqsvSceneScriptSupport.waitForText();
    }

    static Blocking op31CurrencyReward(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        if (n == 0 && n2 == 0) {
            CurrencyEngine.Mutation mutation = CURRENCY_ENGINE.adjustRaw(scene.session.inventory.currency, CurrencyEngine.CurrencyKind.MONEY, n3);
            scene.session.story.trace().add("PORTED source op31 add money=" + n3 + " total=" + mutation.after);
            scene.text = TextBox.openBox("\u0110\u1ea1t \u0111\u01b0\u1ee3c: " + n3 + " kim ti\u1ec1n");
        } else if (n == 0 && n2 == 1) {
            CurrencyEngine.Mutation mutation = CURRENCY_ENGINE.adjustRaw(scene.session.inventory.currency, CurrencyEngine.CurrencyKind.BADGES, n3);
            scene.session.story.trace().add("PORTED source op31 add badge=" + n3 + " total=" + mutation.after);
            scene.text = TextBox.openBox("\u0110\u1ea1t \u0111\u01b0\u1ee3c: " + n3 + " Huy hi\u1ec7u");
        } else if (n == 1 && n2 == 0) {
            CurrencyEngine.Mutation mutation = CURRENCY_ENGINE.adjustRaw(scene.session.inventory.currency, CurrencyEngine.CurrencyKind.MONEY, -n3);
            scene.session.story.trace().add("PORTED source op31 remove money=" + n3 + " total=" + mutation.after);
            scene.text = TextBox.openBox("M\u1ea5t: " + n3 + " kim ti\u1ec1n");
        } else if (n == 1 && n2 == 1) {
            CurrencyEngine.Mutation mutation = CURRENCY_ENGINE.adjustRaw(scene.session.inventory.currency, CurrencyEngine.CurrencyKind.BADGES, -n3);
            scene.session.story.trace().add("PORTED source op31 remove badge=" + n3 + " total=" + mutation.after);
            scene.text = TextBox.openBox("M\u1ea5t: " + n3 + " huy hi\u1ec7u");
        } else {
            scene.session.story.trace().add("UNKNOWN room0 group6 op31 args=[" + n + "," + n2 + "," + n3 + "]");
            scene.text = null;
        }
        return scene.text == null ? null : VqsvSceneScriptSupport.waitForText();
    }

    static CurrencyEngine.Mutation sourceAdjustCurrencyFloorZero(VqsvGameRuntime.Scene scene, int n, int n2) {
        return CURRENCY_ENGINE.adjustFloorZero(scene.session.inventory.currency, VqsvSourceOps.sourceCurrencyKind(n), n2);
    }

    static boolean sourceCanPay(VqsvGameRuntime.Scene scene, int n, int n2) {
        return CURRENCY_ENGINE.canPay(scene.session.inventory.currency, VqsvSourceOps.sourceCurrencyKind(n), n2);
    }

    static CurrencyEngine.Mutation sourcePay(VqsvGameRuntime.Scene scene, int n, int n2) {
        return CURRENCY_ENGINE.pay(scene.session.inventory.currency, VqsvSourceOps.sourceCurrencyKind(n), n2);
    }

    static void sourceRestoreCurrency(VqsvGameRuntime.Scene scene, int n, int n2) {
        CURRENCY_ENGINE.restore(scene.session.inventory.currency, n, n2);
    }

    private static CurrencyEngine.CurrencyKind sourceCurrencyKind(int n) {
        switch (n) {
            case 0: {
                return CurrencyEngine.CurrencyKind.MONEY;
            }
            case 1: {
                return CurrencyEngine.CurrencyKind.BADGES;
            }
            case 2: {
                return CurrencyEngine.CurrencyKind.FREE;
            }
        }
        return CurrencyEngine.CurrencyKind.OTHER;
    }

    static Blocking op19SpecialReward(VqsvGameRuntime.Scene scene, int n, int n2) {
        SpecialRewardState specialRewardState = scene.session.inventory.specialRewards.computeIfAbsent(n, SpecialRewardState::new);
        boolean bl = scene.session.progression.egg.active;
        SpecialRewardEngine.Mutation mutation = VqsvSourceOps.sourceGrantSpecialReward(scene, n, n2);
        boolean bl2 = n == 0 && !bl && scene.session.progression.egg.active;
        ItemDefinition itemDefinition = VqsvSourceOps.sourceSpecialRewardItem(n);
        scene.session.story.trace().add("PORTED source opcode19 special rewardId=" + n + " qty=" + n2 + " sourceRow=[" + itemDefinition.textId + "," + itemDefinition.iconCell + "," + itemDefinition.descriptionTextId + "] game.g path=" + mutation.path.sourcePath + " unlocked=" + specialRewardState.unlocked + " stack=" + specialRewardState.stackCount + (String)(n == 0 ? " eggActivated=" + bl2 + " eggType=" + scene.session.progression.egg.type + " eggProgress=" + scene.session.progression.egg.progress : ""));
        scene.text = VqsvSourceOps.sourceInventoryPopup("\u0110\u1ea1t \u0111\u01b0\u1ee3c: " + itemDefinition.name, n2);
        return VqsvSceneScriptSupport.waitForText();
    }

    static int op36PetReward(VqsvGameRuntime.Scene scene, String string, int n, int n2, int n3, int n4, int n5, int n6) {
        PetState petState = PetSourceAdapter.create(scene.session.pets.roster.size(), n, n2, n3, n4, n5, n6);
        BattleOutcomeEngine.CatchStorageResult catchStorageResult = BATTLE_OUTCOME_ENGINE.decideCatchStorage(new BattleOutcomeEngine.CatchStorageInput(scene.session.pets.roster.size(), scene.session.pets.bank.size(), new PetBankExpansionService().capacity(scene.session)));
        switch (catchStorageResult.outcome) {
            case ROSTER: {
                petState.slot = scene.session.pets.roster.size();
                scene.session.pets.roster.add(petState);
                break;
            }
            case BANK: {
                petState.slot = scene.session.pets.bank.size();
                scene.session.pets.bank.add(petState);
                break;
            }
            case RELEASE: {
                petState.slot = scene.session.pets.bank.size();
                scene.session.pets.bank.add(petState);
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported source pet storage " + String.valueOf((Object)catchStorageResult.outcome));
            }
        }
        scene.session.progression.collection.markCollected(petState.speciesId);
        scene.session.story.trace().add("PORTED source " + string + " op36 args=[0," + n + "," + n2 + "," + n3 + "," + n4 + "," + n5 + "," + n6 + "] storage=" + String.valueOf((Object)catchStorageResult.outcome) + " sourceResult=" + (catchStorageResult.outcome == BattleOutcomeEngine.CatchStorageOutcome.RELEASE ? 1 : catchStorageResult.sourceResult) + (catchStorageResult.outcome == BattleOutcomeEngine.CatchStorageOutcome.RELEASE ? " guaranteedRewardBankOverflow=true" : "") + " roster=" + scene.session.pets.roster.size() + " bank=" + scene.session.pets.bank.size());
        return catchStorageResult.outcome == BattleOutcomeEngine.CatchStorageOutcome.RELEASE ? 1 : catchStorageResult.sourceResult;
    }

    static Blocking op18Material(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        ItemDefinition itemDefinition = VqsvSourceOps.sourceMaterialItem(n2);
        if (n == 0) {
            int n4 = VqsvSourceOps.sourceMaterialStoredQuantity(n2, n3);
            MATERIAL_ENGINE.addRewardOverflow(scene.session.inventory.materialItems, n2, n4);
            scene.session.story.trace().add("UNIFIED-DESIGN safe op18 aq.c[3] add [" + n + "," + n2 + "," + n3 + "] storedQty=" + n4 + " count=" + VqsvSourceOps.sourceMaterialCount(scene, n2) + " bucket=sourceMaterialItems");
            scene.text = VqsvSourceOps.sourceInventoryPopup("\u0110\u1ea1t \u0111\u01b0\u1ee3c: " + itemDefinition.name, n4);
        } else if (n == 1) {
            int n5 = Math.max(0, n3);
            VqsvSourceOps.sourceRemoveMaterial(scene, n2, n5);
            scene.session.story.trace().add("PORTED op18 aq.c[3] remove [" + n + "," + n2 + "," + n3 + "] count=" + VqsvSourceOps.sourceMaterialCount(scene, n2) + " bucket=sourceMaterialItems");
            scene.text = VqsvSourceOps.sourceInventoryPopup("M\u1ea5t: " + itemDefinition.name, n5);
        } else {
            scene.session.story.trace().add("UNKNOWN op18 aq.c[3] args=[" + n + "," + n2 + "," + n3 + "]");
            scene.text = null;
        }
        return scene.text == null ? null : VqsvSceneScriptSupport.waitForText();
    }

    static Map<Integer, BagItemState> initialSourceBagItems() {
        HashMap<Integer, BagItemState> hashMap = new HashMap<Integer, BagItemState>();
        BAG_ENGINE.seed(hashMap, 0, 0, 0, true);
        return hashMap;
    }

    static Map<Integer, SpecialRewardState> initialSourceSpecialRewards() {
        return new HashMap<Integer, SpecialRewardState>();
    }

    static List<EquipmentState> initialSourceEquipmentItems() {
        return new ArrayList<EquipmentState>();
    }

    static EquipmentEngine.Mutation sourceApplyEquipmentSelection(VqsvGameRuntime.Scene scene, int n, int n2) {
        return EQUIPMENT_ENGINE.applySelection(scene.session.inventory.equipmentItems, n, n2);
    }

    static boolean sourceEquipmentEquipped(EquipmentState equipmentState) {
        return EQUIPMENT_ENGINE.equipped(equipmentState);
    }

    static List<MaterialStack> initialSourceMaterialItems() {
        return new ArrayList<MaterialStack>();
    }

    static void sourceAddMaterial(VqsvGameRuntime.Scene scene, int n, int n2) {
        MATERIAL_ENGINE.addStored(scene.session.inventory.materialItems, n, n2);
    }

    static void sourceRemoveMaterial(VqsvGameRuntime.Scene scene, int n, int n2) {
        MATERIAL_ENGINE.removeStored(scene.session.inventory.materialItems, n, n2);
    }

    static int sourceMaterialCount(VqsvGameRuntime.Scene scene, int n) {
        return MATERIAL_ENGINE.count(scene.session.inventory.materialItems, n);
    }

    static boolean sourceCanAddMaterial(VqsvGameRuntime.Scene scene, int n, int n2) {
        return MATERIAL_ENGINE.canAdd(scene.session.inventory.materialItems, n, n2);
    }

    static int sourceMaterialStoredQuantity(int n, int n2) {
        return MATERIAL_ENGINE.storedQuantity(n, n2);
    }

    static int sourceItemTableMaterialInventoryId(int n) {
        return 1000 + Math.max(0, n);
    }

    static boolean sourceItemTableMaterialInventoryIdUsed(int n) {
        return n >= 1000 && n < 2000;
    }

    static int sourceItemTableMaterialSourceId(int n) {
        return n - 1000;
    }

    static int sourceHeldTableMaterialInventoryId(int n) {
        return 2000 + Math.max(0, n);
    }

    static boolean sourceHeldTableMaterialInventoryIdUsed(int n) {
        return n >= 2000;
    }

    static int sourceHeldTableMaterialSourceId(int n) {
        return n - 2000;
    }

    private static TextBox sourceInventoryPopup(String string, int n) {
        Object object = n > 0 ? " x " + n : "";
        return TextBox.openBox(string + (String)object);
    }

    static boolean sourceCanAddItem(VqsvGameRuntime.Scene scene, int n, int n2) {
        return BAG_ENGINE.canAdd(scene.session.inventory.bagItems, n, n2);
    }

    static boolean sourceCanRemoveItem(VqsvGameRuntime.Scene scene, int n, int n2) {
        return VqsvSourceOps.sourceItemCount(scene, n) >= n2;
    }

    static void sourceAddItem(VqsvGameRuntime.Scene scene, int n, int n2) {
        ItemDefinition itemDefinition = VqsvSourceOps.sourceItem(n);
        BAG_ENGINE.add(scene.session.inventory.bagItems, n, n2, itemDefinition.bagChannel);
    }

    static void sourceRemoveItem(VqsvGameRuntime.Scene scene, int n, int n2) {
        int n3;
        int n4 = BAG_ENGINE.count(scene.session.inventory.bagItems, n);
        int n5 = Math.min(Math.max(0, n2), n4);
        if (n5 > 0) {
            BAG_ENGINE.remove(scene.session.inventory.bagItems, n, n5);
        }
        if ((n3 = n2 - n5) > 0) {
            MATERIAL_ENGINE.removeStored(scene.session.inventory.materialItems, VqsvSourceOps.sourceItemTableMaterialInventoryId(n), n3);
        }
    }

    static void sourceSeedItem(VqsvGameRuntime.Scene scene, int n, int n2, int n3, boolean bl) {
        BAG_ENGINE.seed(scene.session.inventory.bagItems, n, n2, n3, bl);
    }

    static boolean sourceListedCatchRow(BagItemState bagItemState) {
        return BAG_ENGINE.listedCatchRow(bagItemState);
    }

    static SpecialRewardEngine.Mutation sourceGrantSpecialReward(VqsvGameRuntime.Scene scene, int n, int n2) {
        SpecialRewardState specialRewardState = scene.session.inventory.specialRewards.computeIfAbsent(n, SpecialRewardState::new);
        SpecialRewardEngine.Mutation mutation = SPECIAL_REWARD_ENGINE.grant(specialRewardState, n2);
        if (n == 0) {
            scene.session.progression.egg.activateFromSpecialReward();
        }
        return mutation;
    }

    static boolean sourceCanConsumeSpecial(SpecialRewardState specialRewardState) {
        return SPECIAL_REWARD_ENGINE.canConsume(specialRewardState);
    }

    static SpecialRewardEngine.Mutation sourceConsumeSpecial(SpecialRewardState specialRewardState, int n) {
        return SPECIAL_REWARD_ENGINE.consume(specialRewardState, n);
    }

    static boolean sourceSpecialVisible(SpecialRewardState specialRewardState) {
        UnifiedItemRecord unifiedItemRecord;
        if (specialRewardState != null && V4EggCatalog.isV4Egg(specialRewardState.id)) {
            return specialRewardState.unlocked || specialRewardState.stackCount > 0;
        }
        UnifiedItemRecord unifiedItemRecord2 = unifiedItemRecord = specialRewardState == null ? null : UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.SPECIAL, specialRewardState.id);
        if (unifiedItemRecord != null && unifiedItemRecord.rainbowImported()) {
            return specialRewardState.unlocked || specialRewardState.stackCount > 0;
        }
        return SPECIAL_REWARD_ENGINE.visible(specialRewardState);
    }

    static boolean sourceSpecialUnlocked(SpecialRewardState specialRewardState) {
        return SPECIAL_REWARD_ENGINE.unlocked(specialRewardState);
    }

    static boolean sourceSpecialStackable(int n) {
        if (V4EggCatalog.isV4Egg(n)) {
            return true;
        }
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.SPECIAL, n);
        if (unifiedItemRecord != null && unifiedItemRecord.rainbowImported()) {
            return true;
        }
        return SPECIAL_REWARD_ENGINE.isStackable(n);
    }

    static int sourceSpecialDisplayCount(SpecialRewardState specialRewardState) {
        UnifiedItemRecord unifiedItemRecord;
        if (specialRewardState != null && V4EggCatalog.isV4Egg(specialRewardState.id)) {
            return Math.max(0, specialRewardState.stackCount);
        }
        UnifiedItemRecord unifiedItemRecord2 = unifiedItemRecord = specialRewardState == null ? null : UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.SPECIAL, specialRewardState.id);
        if (unifiedItemRecord != null && unifiedItemRecord.rainbowImported()) {
            return Math.max(specialRewardState.unlocked ? 1 : 0, Math.max(0, specialRewardState.stackCount));
        }
        return SPECIAL_REWARD_ENGINE.displayCount(specialRewardState);
    }

    static int sourceItemCount(VqsvGameRuntime.Scene scene, int n) {
        return BAG_ENGINE.count(scene.session.inventory.bagItems, n) + MATERIAL_ENGINE.count(scene.session.inventory.materialItems, VqsvSourceOps.sourceItemTableMaterialInventoryId(n));
    }

    static ItemDefinition sourceItem(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.BAG, n);
        if (unifiedItemRecord != null && unifiedItemRecord.rainbowImported()) {
            return new ItemDefinition(unifiedItemRecord, 0);
        }
        return VqsvSourceOps.sourceTableItem(n, VqsvSourceOps.fallbackItemName(n), n, 0);
    }

    static ItemDefinition sourceMaterialItem(int n) {
        BattleHeldItemRow battleHeldItemRow;
        Object object;
        int n2;
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.MATERIAL, n);
        if (unifiedItemRecord != null) {
            return new ItemDefinition(unifiedItemRecord, 2);
        }
        UnifiedPetCatalog.EvolutionIngredient evolutionIngredient = UnifiedPetCatalog.instance().evolutionMaterial(n);
        if (evolutionIngredient != null) {
            return new ItemDefinition(n, 0, 0, 0, evolutionIngredient.name, "Nguy\u00ean li\u1ec7u ti\u1ebfn h\u00f3a C\u1ea7u V\u1ed3ng.", 2);
        }
        if (VqsvSourceOps.sourceItemTableMaterialInventoryIdUsed(n)) {
            n2 = VqsvSourceOps.sourceItemTableMaterialSourceId(n);
            object = VqsvBattleTables.instance().item(n2);
            if (object != null) {
                return new ItemDefinition(n, ((BattleItemRow)object).nameTextId, ((BattleItemRow)object).iconId, ((BattleItemRow)object).descriptionTextId, ((BattleItemRow)object).name("T\u00e0i li\u1ec7u " + n2), ((BattleItemRow)object).description(""), 2);
            }
        }
        if (VqsvSourceOps.sourceHeldTableMaterialInventoryIdUsed(n)) {
            n2 = VqsvSourceOps.sourceHeldTableMaterialSourceId(n);
            object = VqsvBattleTables.instance().heldItem(n2);
            if (object != null) {
                return new ItemDefinition(n, ((BattleHeldItemRow)object).nameTextId, ((BattleHeldItemRow)object).iconCell, ((BattleHeldItemRow)object).descriptionTextId, VqsvSourceOps.sourceMaterialName(n), ((BattleHeldItemRow)object).description(""), 2);
            }
        }
        if ((battleHeldItemRow = VqsvBattleTables.instance().heldItem(n)) == null) {
            return new ItemDefinition(n, 0, n, 0, "T\u00e0i li\u1ec7u " + n, "", 2);
        }
        return new ItemDefinition(n, battleHeldItemRow.nameTextId, battleHeldItemRow.iconCell, battleHeldItemRow.descriptionTextId, VqsvSourceOps.sourceMaterialName(n), battleHeldItemRow.description(""), 2);
    }

    private static ItemDefinition sourceTableItem(int n, String string, int n2, int n3) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        if (battleItemRow == null) {
            return new ItemDefinition(n, 0, n2, 0, string, "", n3);
        }
        return new ItemDefinition(n, battleItemRow.nameTextId, battleItemRow.iconId, battleItemRow.descriptionTextId, battleItemRow.name(string), battleItemRow.description(""), battleItemRow.behavior);
    }

    private static String fallbackItemName(int n) {
        switch (n) {
            case 0: {
                return "T\u1ea5t Trung C\u1ea7u";
            }
            case 1: {
                return "Phong \u1ea5n c\u1ea7u";
            }
            case 4: {
                return "B\u00e1nh Sandwich";
            }
            case 13: {
                return "Tr\u00e1nh qu\u00e1i ho\u00e0n";
            }
            case 14: {
                return "Gia t\u1ed1c d\u01b0\u1ee3c";
            }
        }
        return "Item " + n;
    }

    static int sourceEquipmentIconCell(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.EQUIPMENT, n);
        if (unifiedItemRecord != null) {
            return unifiedItemRecord.frameId < 0 ? 0 : unifiedItemRecord.frameId;
        }
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        return battleHeldItemRow == null ? n : battleHeldItemRow.iconCell;
    }

    static ItemDefinition sourceEquipmentItem(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.EQUIPMENT, n);
        if (unifiedItemRecord != null) {
            return new ItemDefinition(unifiedItemRecord, 1);
        }
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        int n2 = battleHeldItemRow == null ? -1 : battleHeldItemRow.nameTextId;
        int n3 = VqsvSourceOps.sourceEquipmentIconCell(n);
        int n4 = battleHeldItemRow == null ? -1 : battleHeldItemRow.descriptionTextId;
        return new ItemDefinition(n, n2, n3, n4, VqsvSourceOps.sourceEquipmentName(n), VqsvSourceOps.sourceEquipmentDescription(n), 1);
    }

    static String sourceEquipmentName(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.EQUIPMENT, n);
        if (unifiedItemRecord != null) {
            return unifiedItemRecord.name;
        }
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        return battleHeldItemRow == null ? "Trang s\u1ee9c " + n : battleHeldItemRow.name("Trang s\u1ee9c " + n);
    }

    static String sourceEquipmentDescription(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.EQUIPMENT, n);
        if (unifiedItemRecord != null) {
            return unifiedItemRecord.description;
        }
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        return battleHeldItemRow == null ? "" : battleHeldItemRow.description("");
    }

    static int sourceMaterialIconCell(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.MATERIAL, n);
        if (unifiedItemRecord != null) {
            return unifiedItemRecord.frameId < 0 ? 0 : unifiedItemRecord.frameId;
        }
        if (UnifiedPetCatalog.instance().evolutionMaterial(n) != null) {
            return 0;
        }
        if (VqsvSourceOps.sourceItemTableMaterialInventoryIdUsed(n)) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(VqsvSourceOps.sourceItemTableMaterialSourceId(n));
            return battleItemRow == null ? VqsvSourceOps.sourceItemTableMaterialSourceId(n) : battleItemRow.iconId;
        }
        if (VqsvSourceOps.sourceHeldTableMaterialInventoryIdUsed(n)) {
            BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(VqsvSourceOps.sourceHeldTableMaterialSourceId(n));
            return battleHeldItemRow == null ? VqsvSourceOps.sourceHeldTableMaterialSourceId(n) : battleHeldItemRow.iconCell;
        }
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        return battleHeldItemRow == null ? n : battleHeldItemRow.iconCell;
    }

    static String sourceMaterialName(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.MATERIAL, n);
        if (unifiedItemRecord != null) {
            return unifiedItemRecord.name;
        }
        UnifiedPetCatalog.EvolutionIngredient evolutionIngredient = UnifiedPetCatalog.instance().evolutionMaterial(n);
        if (evolutionIngredient != null) {
            return evolutionIngredient.name;
        }
        if (VqsvSourceOps.sourceItemTableMaterialInventoryIdUsed(n)) {
            int n2 = VqsvSourceOps.sourceItemTableMaterialSourceId(n);
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n2);
            return battleItemRow == null ? "T\u00e0i li\u1ec7u " + n2 : battleItemRow.name("T\u00e0i li\u1ec7u " + n2);
        }
        if (VqsvSourceOps.sourceHeldTableMaterialInventoryIdUsed(n)) {
            int n3 = VqsvSourceOps.sourceHeldTableMaterialSourceId(n);
            BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n3);
            return battleHeldItemRow == null ? "T\u00e0i li\u1ec7u " + n3 : battleHeldItemRow.name("T\u00e0i li\u1ec7u " + n3);
        }
        if (n == 17) {
            return "Ch\u00eca kh\u00f3a v\u00e0ng";
        }
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        return battleHeldItemRow == null ? "T\u00e0i li\u1ec7u " + n : battleHeldItemRow.name("T\u00e0i li\u1ec7u " + n);
    }

    static String sourceMaterialDescription(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.MATERIAL, n);
        if (unifiedItemRecord != null) {
            return unifiedItemRecord.description;
        }
        if (UnifiedPetCatalog.instance().evolutionMaterial(n) != null) {
            return "Nguy\u00ean li\u1ec7u ti\u1ebfn h\u00f3a C\u1ea7u V\u1ed3ng.";
        }
        if (VqsvSourceOps.sourceItemTableMaterialInventoryIdUsed(n)) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(VqsvSourceOps.sourceItemTableMaterialSourceId(n));
            return battleItemRow == null ? "" : battleItemRow.description("");
        }
        if (VqsvSourceOps.sourceHeldTableMaterialInventoryIdUsed(n)) {
            BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(VqsvSourceOps.sourceHeldTableMaterialSourceId(n));
            return battleHeldItemRow == null ? "" : battleHeldItemRow.description("");
        }
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        return battleHeldItemRow == null ? "" : battleHeldItemRow.description("");
    }
}

