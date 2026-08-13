/*
 * Decompiled with CFR 0.152.
 */
package vqsv.data;

import java.util.Map;
import vqsv.data.UnifiedItemInventoryKind;

public final class UnifiedItemRecord {
    public final String stableKey;
    public final String sourceKey;
    public final int sourceTable;
    public final int sourceGameId;
    public final UnifiedItemInventoryKind inventoryKind;
    public final int runtimeId;
    public final String name;
    public final String description;
    public final String category;
    public final String mechanicKey;
    public final String usageScope;
    public final String equipmentSlot;
    public final int frameId;
    public final String iconResource;
    public final boolean mechanicsImplemented;
    public final String effectParametersJson;
    public final String provenanceJson;
    public final String balanceVersion;

    UnifiedItemRecord(String[] stringArray, Map<String, Integer> map) {
        this.stableKey = UnifiedItemRecord.text(stringArray, map, "item_key");
        this.sourceKey = UnifiedItemRecord.text(stringArray, map, "source_key");
        this.sourceTable = UnifiedItemRecord.integer(stringArray, map, "source_table", -1);
        this.sourceGameId = UnifiedItemRecord.integer(stringArray, map, "source_game_id", -1);
        this.inventoryKind = UnifiedItemInventoryKind.valueOf(UnifiedItemRecord.text(stringArray, map, "inventory_kind"));
        this.runtimeId = UnifiedItemRecord.integer(stringArray, map, "runtime_id", -1);
        this.name = UnifiedItemRecord.text(stringArray, map, "name");
        this.description = UnifiedItemRecord.text(stringArray, map, "description");
        this.category = UnifiedItemRecord.text(stringArray, map, "category");
        this.mechanicKey = UnifiedItemRecord.text(stringArray, map, "mechanic_key");
        this.usageScope = UnifiedItemRecord.text(stringArray, map, "usage_scope");
        this.equipmentSlot = UnifiedItemRecord.text(stringArray, map, "equipment_slot");
        this.frameId = UnifiedItemRecord.integer(stringArray, map, "frame_id", -1);
        this.iconResource = UnifiedItemRecord.text(stringArray, map, "icon_resource");
        this.mechanicsImplemented = UnifiedItemRecord.integer(stringArray, map, "mechanics_implemented", 0) != 0;
        this.effectParametersJson = UnifiedItemRecord.text(stringArray, map, "effect_parameters_json");
        this.provenanceJson = UnifiedItemRecord.text(stringArray, map, "provenance_json");
        this.balanceVersion = UnifiedItemRecord.text(stringArray, map, "balance_version");
    }

    public boolean rainbowImported() {
        return "cau-vong".equals(this.sourceKey);
    }

    private static String text(String[] stringArray, Map<String, Integer> map, String string) {
        Integer n = map.get(string);
        return n == null || n < 0 || n >= stringArray.length ? "" : stringArray[n];
    }

    private static int integer(String[] stringArray, Map<String, Integer> map, String string, int n) {
        String string2 = UnifiedItemRecord.text(stringArray, map, string);
        if (string2.isEmpty()) {
            return n;
        }
        try {
            return Integer.parseInt(string2);
        }
        catch (NumberFormatException numberFormatException) {
            return n;
        }
    }
}

