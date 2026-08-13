/*
 * Decompiled with CFR 0.152.
 */
package vqsv.data;

import java.util.Map;

public final class UnifiedItemAliasRecord {
    public final String stableKey;
    public final String canonicalKey;
    public final String sourceKey;
    public final int sourceTable;
    public final int sourceGameId;
    public final String name;
    public final String description;
    public final String category;
    public final int frameId;
    public final String iconResource;
    public final boolean ordinaryShopOffer;
    public final String sourceSha256;
    public final String packagedSha256;

    UnifiedItemAliasRecord(String[] stringArray, Map<String, Integer> map) {
        this.stableKey = UnifiedItemAliasRecord.text(stringArray, map, "alias_key");
        this.canonicalKey = UnifiedItemAliasRecord.text(stringArray, map, "canonical_key");
        this.sourceKey = UnifiedItemAliasRecord.text(stringArray, map, "source_key");
        this.sourceTable = UnifiedItemAliasRecord.integer(stringArray, map, "source_table", -1);
        this.sourceGameId = UnifiedItemAliasRecord.integer(stringArray, map, "source_game_id", -1);
        this.name = UnifiedItemAliasRecord.text(stringArray, map, "name");
        this.description = UnifiedItemAliasRecord.text(stringArray, map, "description");
        this.category = UnifiedItemAliasRecord.text(stringArray, map, "category");
        this.frameId = UnifiedItemAliasRecord.integer(stringArray, map, "frame_id", -1);
        this.iconResource = UnifiedItemAliasRecord.text(stringArray, map, "icon_resource");
        this.ordinaryShopOffer = UnifiedItemAliasRecord.integer(stringArray, map, "ordinary_shop_offer", 0) != 0;
        this.sourceSha256 = UnifiedItemAliasRecord.text(stringArray, map, "source_sha256");
        this.packagedSha256 = UnifiedItemAliasRecord.text(stringArray, map, "packaged_sha256");
    }

    private static String text(String[] stringArray, Map<String, Integer> map, String string) {
        Integer n = map.get(string);
        return n == null || n < 0 || n >= stringArray.length ? "" : stringArray[n];
    }

    private static int integer(String[] stringArray, Map<String, Integer> map, String string, int n) {
        String string2 = UnifiedItemAliasRecord.text(stringArray, map, string);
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

