/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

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
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.data.VqsvBattleTables;

public final class UnifiedSkillCatalog {
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/skills/unified-skill-v8/";
    public static final String BALANCE_VERSION = "unified-v7";
    public static final String LEARNSET_VERSION = "pet_skill_learnsets-v2";
    public static final int SOURCE_SKILL_COUNT = 70;
    public static final int CV_RUNTIME_BASE = 70;
    public static final int RUNTIME_ID_LIMIT = 136;
    public static final int ACTIVE_CV_COUNT = 33;
    public static final int V4_RUNTIME_BASE = 101;
    public static final int ACTIVE_V4_COUNT = 33;
    public static final int LEARNSET_COUNT = 3404;
    public static final int LEGACY_LEARNSET_COUNT = 2028;
    public static final int V4_ADDITIVE_LEARNSET_COUNT = 690;
    public static final int V4_NATIVE_LEARNSET_COUNT = 426;
    public static final int V4_BRIDGE_LEARNSET_COUNT = 260;
    private static final Set<String> SUPPORTED_MECHANICS = Set.of((Object[])new String[]{"apply_status", "cleanse_on_hit", "conditional_pierce", "consume_defense_power", "consume_for_power", "corrosion_detonate", "corrosion_life_steal", "corrosion_storm", "defense_pierce", "defense_stack", "direct_heal", "exhaust_pp", "first_action_power", "first_action_status", "life_steal", "low_hp_power_status", "pp_refund", "retaliation_power", "self_buff_on_hit", "self_hp_damage", "target_hp_power", "conditional_power", "damage", "random_power"});
    private static final UnifiedSkillCatalog INSTANCE = UnifiedSkillCatalog.load();
    private final Map<Integer, UnifiedSkillRecord> byId;
    private final Map<String, UnifiedSkillRecord> byKey;
    private final List<UnifiedSkillRecord> records;
    private final Properties manifest;

    private UnifiedSkillCatalog(Map<Integer, UnifiedSkillRecord> map, Map<String, UnifiedSkillRecord> map2, List<UnifiedSkillRecord> list, Properties properties) {
        this.byId = Collections.unmodifiableMap(map);
        this.byKey = Collections.unmodifiableMap(map2);
        this.records = Collections.unmodifiableList(list);
        this.manifest = properties;
    }

    public static UnifiedSkillCatalog instance() {
        return INSTANCE;
    }

    public UnifiedSkillRecord byRuntimeId(int n) {
        return this.byId.get(n);
    }

    public UnifiedSkillRecord byStableKey(String string) {
        return string == null ? null : this.byKey.get(string);
    }

    public static int runtimeIdForSource(String string, int n) {
        if ("liet-hoa".equals(string)) {
            return n;
        }
        if ("cau-vong".equals(string)) {
            if (n <= 30) {
                return 70 + n;
            }
            if (n <= 32) {
                return 134 + n - 31;
            }
            throw new IllegalArgumentException("Unknown C\u1ea7u V\u1ed3ng Skill source ID " + n);
        }
        if ("vqsv4".equals(string)) {
            return 101 + n;
        }
        throw new IllegalArgumentException("Unknown Skill source " + string);
    }

    public List<UnifiedSkillRecord> records() {
        return this.records;
    }

    public String snapshotSha256() {
        return this.manifest.getProperty("snapshot_sha256");
    }

    BattleSkillRow battleRow(VqsvBattleTables vqsvBattleTables, int n) {
        UnifiedSkillRecord unifiedSkillRecord = this.byRuntimeId(n);
        return unifiedSkillRecord == null ? null : new BattleSkillRow(vqsvBattleTables, unifiedSkillRecord);
    }

    private static UnifiedSkillCatalog load() {
        Properties properties = UnifiedSkillCatalog.properties("manifest.properties");
        UnifiedSkillCatalog.require(properties, "schema_version", "2.0.0");
        UnifiedSkillCatalog.require(properties, "data_version", "unified-2026-08-08.1");
        UnifiedSkillCatalog.require(properties, "skill_balance_version", BALANCE_VERSION);
        UnifiedSkillCatalog.require(properties, "learnset_version", LEARNSET_VERSION);
        UnifiedSkillCatalog.require(properties, "source_skill_count", String.valueOf(70));
        UnifiedSkillCatalog.require(properties, "active_cv_skill_count", String.valueOf(33));
        UnifiedSkillCatalog.require(properties, "active_v4_skill_count", String.valueOf(33));
        UnifiedSkillCatalog.require(properties, "learnset_count", String.valueOf(3404));
        UnifiedSkillCatalog.require(properties, "learnset_legacy_count", String.valueOf(2028));
        UnifiedSkillCatalog.require(properties, "learnset_v4_additive_count", String.valueOf(690));
        UnifiedSkillCatalog.require(properties, "learnset_v4_native_count", String.valueOf(426));
        UnifiedSkillCatalog.require(properties, "learnset_v4_bridge_count", String.valueOf(260));
        UnifiedSkillCatalog.require(properties, "learnset_v4_skill_coverage", String.valueOf(33));
        UnifiedSkillCatalog.require(properties, "cv_runtime_base", String.valueOf(70));
        UnifiedSkillCatalog.require(properties, "v4_runtime_base", String.valueOf(101));
        LinkedHashMap<Integer, UnifiedSkillRecord> linkedHashMap = new LinkedHashMap<Integer, UnifiedSkillRecord>();
        LinkedHashMap<String, UnifiedSkillRecord> linkedHashMap2 = new LinkedHashMap<String, UnifiedSkillRecord>();
        ArrayList<UnifiedSkillRecord> arrayList = new ArrayList<UnifiedSkillRecord>();
        try (BufferedReader bufferedReader = UnifiedSkillCatalog.reader("skills.tsv");){
            String string;
            String string2 = bufferedReader.readLine();
            if (string2 == null) {
                throw new IllegalStateException("Empty unified Skill catalog");
            }
            UnifiedSkillRecord.Header header = new UnifiedSkillRecord.Header(string2);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                UnifiedSkillRecord unifiedSkillRecord = new UnifiedSkillRecord(string.split("\\t", -1), header);
                UnifiedSkillCatalog.validate(unifiedSkillRecord);
                if (linkedHashMap.put(unifiedSkillRecord.runtimeId, unifiedSkillRecord) != null) {
                    throw new IllegalStateException("Duplicate unified Skill runtime ID " + unifiedSkillRecord.runtimeId);
                }
                if (linkedHashMap2.put(unifiedSkillRecord.stableKey, unifiedSkillRecord) != null) {
                    throw new IllegalStateException("Duplicate unified Skill key " + unifiedSkillRecord.stableKey);
                }
                arrayList.add(unifiedSkillRecord);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified Skill catalog", iOException);
        }
        if (arrayList.size() != 66) {
            throw new IllegalStateException("Expected 66 imported active Skills, got " + arrayList.size());
        }
        return new UnifiedSkillCatalog(linkedHashMap, linkedHashMap2, arrayList, properties);
    }

    private static void validate(UnifiedSkillRecord unifiedSkillRecord) {
        boolean bl;
        boolean bl2 = unifiedSkillRecord.runtimeId == UnifiedSkillCatalog.runtimeIdForSource("cau-vong", unifiedSkillRecord.sourceGameId) && unifiedSkillRecord.stableKey.equals(String.format("CV-SKILL-%02d", unifiedSkillRecord.sourceGameId));
        boolean bl3 = bl = unifiedSkillRecord.runtimeId == 101 + unifiedSkillRecord.sourceGameId && unifiedSkillRecord.stableKey.equals(String.format("V4-SKILL-%02d", unifiedSkillRecord.sourceGameId));
        if (!bl2 && !bl) {
            throw new IllegalStateException("Unfrozen unified Skill identity " + unifiedSkillRecord.stableKey);
        }
        if (unifiedSkillRecord.runtimeId < 70 || unifiedSkillRecord.runtimeId >= 136) {
            throw new IllegalStateException("Unified Skill runtime ID out of frozen range");
        }
        if (unifiedSkillRecord.pp <= 0 || unifiedSkillRecord.tier < 0 || unifiedSkillRecord.tier > 3 || !BALANCE_VERSION.equals(unifiedSkillRecord.balanceVersion)) {
            throw new IllegalStateException("Invalid unified Skill contract " + unifiedSkillRecord.stableKey);
        }
        if (!SUPPORTED_MECHANICS.contains(unifiedSkillRecord.mechanicsType)) {
            throw new IllegalStateException("Unsupported unified Skill mechanics " + unifiedSkillRecord.mechanicsType + " for " + unifiedSkillRecord.stableKey);
        }
        if (unifiedSkillRecord.provenanceJson.isEmpty()) {
            throw new IllegalStateException("Missing provenance for " + unifiedSkillRecord.stableKey);
        }
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = UnifiedSkillCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load unified Skill manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(UnifiedSkillCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedSkillCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified Skill resource " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        String string3 = properties.getProperty(string);
        if (!string2.equals(string3)) {
            throw new IllegalStateException("Unified Skill manifest " + string + " expected " + string2 + " but got " + string3);
        }
    }
}

