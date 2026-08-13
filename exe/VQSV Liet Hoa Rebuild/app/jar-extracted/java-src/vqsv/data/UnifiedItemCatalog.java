/*
 * Decompiled with CFR 0.152.
 */
package vqsv.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import vqsv.data.UnifiedItemAliasRecord;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;

public final class UnifiedItemCatalog {
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/items/unified-item-v1/";
    public static final String ITEM_BALANCE_VERSION = "unified-item-v1";
    public static final int ACTIVE_COUNT = 87;
    public static final int LIET_HOA_COUNT = 52;
    public static final int RAINBOW_COUNT = 35;
    public static final int ALIAS_COUNT = 25;
    public static final int ORDINARY_SHOP_ALIAS_COUNT = 10;
    public static final int REMOVED_COUNT = 10;
    private static final Set<String> IMPLEMENTED_RAINBOW_TEAM_CHARMS = Set.of((Object[])new String[]{"CV-ITEM-0-37", "CV-ITEM-0-39", "CV-ITEM-0-40", "CV-ITEM-0-41", "CV-ITEM-0-42", "CV-ITEM-0-43", "CV-ITEM-0-44", "CV-ITEM-0-47", "CV-ITEM-0-48", "CV-ITEM-0-50", "CV-ITEM-0-51", "CV-ITEM-0-57"});
    public static final String UNSUPPORTED_MESSAGE = "Ch\u1ee9c n\u0103ng c\u1ee7a v\u1eadt ph\u1ea9m n\u00e0y ch\u01b0a \u0111\u01b0\u1ee3c m\u1edf.";
    private static final UnifiedItemCatalog INSTANCE = UnifiedItemCatalog.load();
    private final Map<String, UnifiedItemRecord> byStableKey;
    private final Map<String, UnifiedItemRecord> byRuntimeIdentity;
    private final Map<String, String> aliases;
    private final List<UnifiedItemAliasRecord> ordinaryShopAliases;
    private final List<RemovedItem> removed;
    private final Properties manifest;

    private UnifiedItemCatalog(Map<String, UnifiedItemRecord> map, Map<String, UnifiedItemRecord> map2, Map<String, String> map3, List<UnifiedItemAliasRecord> list, List<RemovedItem> list2, Properties properties) {
        this.byStableKey = Collections.unmodifiableMap(map);
        this.byRuntimeIdentity = Collections.unmodifiableMap(map2);
        this.aliases = Collections.unmodifiableMap(map3);
        this.ordinaryShopAliases = Collections.unmodifiableList(list);
        this.removed = Collections.unmodifiableList(list2);
        this.manifest = properties;
    }

    public static UnifiedItemCatalog instance() {
        return INSTANCE;
    }

    public List<UnifiedItemRecord> records() {
        return Collections.unmodifiableList(new ArrayList<UnifiedItemRecord>(this.byStableKey.values()));
    }

    public UnifiedItemRecord byStableKey(String string) {
        if (string == null) {
            return null;
        }
        String string2 = this.aliases.getOrDefault(string, string);
        return this.byStableKey.get(string2);
    }

    public UnifiedItemRecord byRuntime(UnifiedItemInventoryKind unifiedItemInventoryKind, int n) {
        return unifiedItemInventoryKind == null ? null : this.byRuntimeIdentity.get(UnifiedItemCatalog.identity(unifiedItemInventoryKind, n));
    }

    public UnifiedItemRecord requireActive(String string) {
        UnifiedItemRecord unifiedItemRecord = this.byStableKey(string);
        if (unifiedItemRecord == null) {
            throw new IllegalArgumentException("Unknown, removed or inactive unified Item: " + string);
        }
        return unifiedItemRecord;
    }

    public Map<String, String> aliases() {
        return this.aliases;
    }

    public List<UnifiedItemAliasRecord> ordinaryShopAliases() {
        return this.ordinaryShopAliases;
    }

    public List<RemovedItem> removed() {
        return this.removed;
    }

    public String snapshotSha256() {
        return this.manifest.getProperty("snapshot_sha256", "");
    }

    private static UnifiedItemCatalog load() {
        String[] stringArray;
        Object object;
        Object object2;
        Object object3;
        ArrayList<RemovedItem> arrayList;
        Object object4;
        Object object5;
        Properties properties = UnifiedItemCatalog.properties("manifest.properties");
        UnifiedItemCatalog.require(properties, "schema_version", "1.0.0");
        UnifiedItemCatalog.require(properties, "data_version", "unified-2026-07-28");
        UnifiedItemCatalog.require(properties, "item_balance_version", ITEM_BALANCE_VERSION);
        UnifiedItemCatalog.require(properties, "snapshot_sha256", "eccd58bb5e8d69553fd6ee290325deb1e7947af4179cc38594590f77e06e9a95");
        UnifiedItemCatalog.require(properties, "active_count", String.valueOf(87));
        UnifiedItemCatalog.require(properties, "liet_hoa_count", String.valueOf(52));
        UnifiedItemCatalog.require(properties, "rainbow_count", String.valueOf(35));
        UnifiedItemCatalog.require(properties, "alias_count", String.valueOf(25));
        UnifiedItemCatalog.require(properties, "removed_count", String.valueOf(10));
        UnifiedItemCatalog.require(properties, "rainbow_icon_count", String.valueOf(35));
        UnifiedItemCatalog.require(properties, "rainbow_icon_manifest_count", String.valueOf(35));
        UnifiedItemCatalog.require(properties, "ordinary_shop_alias_count", String.valueOf(10));
        UnifiedItemCatalog.require(properties, "ordinary_shop_alias_icon_count", String.valueOf(10));
        UnifiedItemCatalog.require(properties, "rainbow_material_min", "3000");
        UnifiedItemCatalog.require(properties, "rainbow_material_max", "3014");
        LinkedHashMap<String, UnifiedItemRecord> linkedHashMap = new LinkedHashMap<String, UnifiedItemRecord>();
        LinkedHashMap<String, UnifiedItemRecord> linkedHashMap2 = new LinkedHashMap<String, UnifiedItemRecord>();
        try {
            object5 = UnifiedItemCatalog.reader("items.tsv");
            try {
                object4 = UnifiedItemCatalog.header(((BufferedReader)object5).readLine());
                while ((arrayList = ((BufferedReader)object5).readLine()) != null) {
                    if (((String)((Object)arrayList)).isEmpty()) continue;
                    object3 = new UnifiedItemRecord(((String)((Object)arrayList)).split("\\t", -1), (Map<String, Integer>)object4);
                    UnifiedItemCatalog.validate((UnifiedItemRecord)object3);
                    object2 = UnifiedItemCatalog.identity(((UnifiedItemRecord)object3).inventoryKind, ((UnifiedItemRecord)object3).runtimeId);
                    if (linkedHashMap.put(((UnifiedItemRecord)object3).stableKey, (UnifiedItemRecord)object3) == null && linkedHashMap2.put((String)object2, (UnifiedItemRecord)object3) == null) continue;
                    throw new IllegalStateException("Duplicate unified Item identity: " + ((UnifiedItemRecord)object3).stableKey);
                }
            }
            finally {
                if (object5 != null) {
                    ((BufferedReader)object5).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified Item catalog", iOException);
        }
        if (linkedHashMap.size() != 87) {
            throw new IllegalStateException("Expected 87 active Items, got " + linkedHashMap.size());
        }
        object5 = new LinkedHashMap();
        object4 = new ArrayList();
        try {
            arrayList = UnifiedItemCatalog.reader("aliases.tsv");
            try {
                object3 = UnifiedItemCatalog.header(((BufferedReader)((Object)arrayList)).readLine());
                while ((object2 = ((BufferedReader)((Object)arrayList)).readLine()) != null) {
                    if (((String)object2).isEmpty()) continue;
                    object = ((String)object2).split("\\t", -1);
                    stringArray = UnifiedItemCatalog.value((String[])object, (Map<String, Integer>)object3, "alias_key");
                    String string = UnifiedItemCatalog.value((String[])object, (Map<String, Integer>)object3, "canonical_key");
                    if (!linkedHashMap.containsKey(string) || object5.put(stringArray, string) != null) {
                        throw new IllegalStateException("Invalid unified Item alias: " + (String)stringArray);
                    }
                    UnifiedItemAliasRecord unifiedItemAliasRecord = new UnifiedItemAliasRecord((String[])object, (Map<String, Integer>)object3);
                    if (!unifiedItemAliasRecord.ordinaryShopOffer) continue;
                    UnifiedItemRecord unifiedItemRecord = (UnifiedItemRecord)linkedHashMap.get(string);
                    if (!"cau-vong".equals(unifiedItemAliasRecord.sourceKey) || unifiedItemAliasRecord.sourceTable != 0 || unifiedItemAliasRecord.sourceGameId < 0 || unifiedItemAliasRecord.name.isEmpty() || unifiedItemAliasRecord.description.isEmpty() || unifiedItemAliasRecord.frameId < 0 || unifiedItemAliasRecord.iconResource.isEmpty() || unifiedItemAliasRecord.sourceSha256.isEmpty() || !unifiedItemAliasRecord.sourceSha256.equals(unifiedItemAliasRecord.packagedSha256) || unifiedItemRecord.inventoryKind != UnifiedItemInventoryKind.BAG || !unifiedItemRecord.mechanicsImplemented) {
                        throw new IllegalStateException("Invalid ordinary-shop Item alias: " + (String)stringArray);
                    }
                    object4.add(unifiedItemAliasRecord);
                }
            }
            finally {
                if (arrayList != null) {
                    ((BufferedReader)((Object)arrayList)).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified Item aliases", iOException);
        }
        if (object5.size() != 25) {
            throw new IllegalStateException("Expected 25 aliases, got " + object5.size());
        }
        if (object4.size() != 10) {
            throw new IllegalStateException("Expected 10 ordinary-shop aliases, got " + object4.size());
        }
        arrayList = new ArrayList<RemovedItem>();
        try {
            object3 = UnifiedItemCatalog.reader("removed.tsv");
            try {
                object2 = UnifiedItemCatalog.header(((BufferedReader)object3).readLine());
                while ((object = ((BufferedReader)object3).readLine()) != null) {
                    if (((String)object).isEmpty()) continue;
                    stringArray = ((String)object).split("\\t", -1);
                    arrayList.add(new RemovedItem(UnifiedItemCatalog.value(stringArray, (Map<String, Integer>)object2, "decision_key"), UnifiedItemCatalog.value(stringArray, (Map<String, Integer>)object2, "original_name"), UnifiedItemCatalog.value(stringArray, (Map<String, Integer>)object2, "rationale")));
                }
            }
            finally {
                if (object3 != null) {
                    ((BufferedReader)object3).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load removed Item decisions", iOException);
        }
        if (arrayList.size() != 10) {
            throw new IllegalStateException("Expected 10 removed decisions, got " + arrayList.size());
        }
        return new UnifiedItemCatalog(linkedHashMap, linkedHashMap2, (Map<String, String>)object5, (List<UnifiedItemAliasRecord>)object4, arrayList, properties);
    }

    private static void validate(UnifiedItemRecord unifiedItemRecord) {
        if (unifiedItemRecord.stableKey.isEmpty() || unifiedItemRecord.sourceKey.isEmpty() || unifiedItemRecord.sourceTable < 0 || unifiedItemRecord.sourceGameId < 0 || unifiedItemRecord.runtimeId < 0 || unifiedItemRecord.name.isEmpty() || unifiedItemRecord.category.isEmpty() || unifiedItemRecord.mechanicKey.isEmpty() || unifiedItemRecord.usageScope.isEmpty() || unifiedItemRecord.provenanceJson.isEmpty() || !ITEM_BALANCE_VERSION.equals(unifiedItemRecord.balanceVersion)) {
            throw new IllegalStateException("Invalid unified Item: " + unifiedItemRecord.stableKey);
        }
        if (unifiedItemRecord.rainbowImported() && (unifiedItemRecord.mechanicsImplemented != IMPLEMENTED_RAINBOW_TEAM_CHARMS.contains(unifiedItemRecord.stableKey) || unifiedItemRecord.iconResource.isEmpty())) {
            throw new IllegalStateException("Unfrozen Rainbow Item boundary: " + unifiedItemRecord.stableKey);
        }
    }

    private static String identity(UnifiedItemInventoryKind unifiedItemInventoryKind, int n) {
        return unifiedItemInventoryKind.name() + ":" + n;
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = UnifiedItemCatalog.resource(string);
            try {
                properties2.load(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                properties = properties2;
                if (inputStream == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    throw new IllegalStateException("Cannot load unified Item manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(UnifiedItemCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedItemCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified Item resource: " + string);
        }
        return inputStream;
    }

    private static Map<String, Integer> header(String string) {
        if (string == null) {
            throw new IllegalStateException("Missing TSV header");
        }
        String[] stringArray = string.split("\\t", -1);
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < stringArray.length; ++i) {
            linkedHashMap.put(stringArray[i], i);
        }
        return linkedHashMap;
    }

    private static String value(String[] stringArray, Map<String, Integer> map, String string) {
        Integer n = map.get(string);
        return n == null || n >= stringArray.length ? "" : stringArray[n];
    }

    private static void require(Properties properties, String string, String string2) {
        String string3 = properties.getProperty(string);
        if (!string2.equals(string3)) {
            throw new IllegalStateException("Unified Item manifest " + string + " expected " + string2 + " but got " + string3);
        }
    }

    public static final class RemovedItem {
        public final String decisionKey;
        public final String originalName;
        public final String rationale;

        private RemovedItem(String string, String string2, String string3) {
            this.decisionKey = string;
            this.originalName = string2;
            this.rationale = string3;
        }
    }
}

