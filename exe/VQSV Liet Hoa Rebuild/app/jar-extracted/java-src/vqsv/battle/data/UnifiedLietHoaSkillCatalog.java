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
import java.util.Set;
import vqsv.battle.data.UnifiedSkillRecord;

public final class UnifiedLietHoaSkillCatalog {
    public static final int ACTIVE_COUNT = 70;
    private static final Set<String> SUPPORTED_MECHANICS = Set.of((Object[])new String[]{"apply_status", "chance_heal", "cleanse_immunity", "cleanse_regeneration", "conditional_power", "consume_for_power", "damage", "damage_reduction_chance", "defense_reflect", "defense_stack", "delayed_damage", "detonate_or_apply", "heal_reflect_chance", "heal_regeneration", "life_steal", "missing_hp_power", "next_attack", "pp_overdrive", "remove_buff", "remove_buff_power", "repeat_buff", "repeat_hit", "self_buff_on_hit", "status_or_power", "steal_buffs", "tradeoff_buff", "tradeoff_speed"});
    private static final UnifiedLietHoaSkillCatalog INSTANCE = UnifiedLietHoaSkillCatalog.load();
    private final Map<Integer, UnifiedSkillRecord> byId;
    private final List<UnifiedSkillRecord> records;

    private UnifiedLietHoaSkillCatalog(Map<Integer, UnifiedSkillRecord> map, List<UnifiedSkillRecord> list) {
        this.byId = Collections.unmodifiableMap(map);
        this.records = Collections.unmodifiableList(list);
    }

    public static UnifiedLietHoaSkillCatalog instance() {
        return INSTANCE;
    }

    public UnifiedSkillRecord byRuntimeId(int n) {
        return this.byId.get(n);
    }

    public List<UnifiedSkillRecord> records() {
        return this.records;
    }

    private static UnifiedLietHoaSkillCatalog load() {
        LinkedHashMap<Integer, UnifiedSkillRecord> linkedHashMap = new LinkedHashMap<Integer, UnifiedSkillRecord>();
        ArrayList<UnifiedSkillRecord> arrayList = new ArrayList<UnifiedSkillRecord>();
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(UnifiedLietHoaSkillCatalog.resource("liet-hoa-skills.tsv"), StandardCharsets.UTF_8));){
            String string;
            String string2 = bufferedReader.readLine();
            if (string2 == null) {
                throw new IllegalStateException("Empty Li\u1ec7t H\u1ecfa Skill balance catalog");
            }
            UnifiedSkillRecord.Header header = new UnifiedSkillRecord.Header(string2);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                UnifiedSkillRecord unifiedSkillRecord = new UnifiedSkillRecord(string.split("\\t", -1), header);
                UnifiedLietHoaSkillCatalog.validate(unifiedSkillRecord);
                if (linkedHashMap.put(unifiedSkillRecord.runtimeId, unifiedSkillRecord) != null) {
                    throw new IllegalStateException("Duplicate Li\u1ec7t H\u1ecfa Skill runtime ID " + unifiedSkillRecord.runtimeId);
                }
                arrayList.add(unifiedSkillRecord);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load Li\u1ec7t H\u1ecfa Skill balance catalog", iOException);
        }
        if (arrayList.size() != 70) {
            throw new IllegalStateException("Expected 70 Li\u1ec7t H\u1ecfa Skills, got " + arrayList.size());
        }
        return new UnifiedLietHoaSkillCatalog(linkedHashMap, arrayList);
    }

    private static void validate(UnifiedSkillRecord unifiedSkillRecord) {
        if (unifiedSkillRecord.runtimeId != unifiedSkillRecord.sourceGameId || unifiedSkillRecord.runtimeId < 0 || unifiedSkillRecord.runtimeId >= 70 || !unifiedSkillRecord.stableKey.equals(String.format("LH-SKILL-%02d", unifiedSkillRecord.sourceGameId))) {
            throw new IllegalStateException("Unfrozen Li\u1ec7t H\u1ecfa Skill identity " + unifiedSkillRecord.stableKey);
        }
        if (unifiedSkillRecord.pp <= 0 || unifiedSkillRecord.tier < 0 || unifiedSkillRecord.tier > 3 || !"unified-v7".equals(unifiedSkillRecord.balanceVersion) || !SUPPORTED_MECHANICS.contains(unifiedSkillRecord.mechanicsType) || unifiedSkillRecord.provenanceJson.isEmpty()) {
            throw new IllegalStateException("Invalid Li\u1ec7t H\u1ecfa Skill contract " + unifiedSkillRecord.stableKey);
        }
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedLietHoaSkillCatalog.class.getResourceAsStream("/vqsv/data/unified/skills/unified-skill-v8/" + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing Li\u1ec7t H\u1ecfa Skill resource " + string);
        }
        return inputStream;
    }
}

