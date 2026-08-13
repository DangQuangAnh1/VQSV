/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

public final class BattleAiEncounterCatalog {
    public static final String PROFILE_VERSION = "unified-battle-ai-v2";
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/battle-ai/unified-battle-ai-v2/";
    public static final int ENCOUNTER_COUNT = 109;
    public static final int MEMBER_COUNT = 218;
    public static final int DECK_COUNT = 897;
    public static final int ITEM_COUNT = 17;
    public static final int PHASE_COUNT = 55;
    public static final int POLICY_COUNT = 164;
    public static final int COUNTERPLAY_EVIDENCE_COUNT = 67;
    public static final int COUNTERPLAY_PLAN_COUNT = 66;
    public static final int ACTIVATION_REVIEW_COUNT = 22;
    public static final int CAPPED_MEMBER_COUNT = 5;
    private static final String SNAPSHOT_SHA256 = "3728139a4ab5bb1bf95e9250113d494af47dd00ec427e3f41a4da83747c2eeb4";
    private static final String[] DATA_FILES = new String[]{"encounters.tsv", "members.tsv", "decks.tsv", "items.tsv", "phases.tsv", "policies.tsv", "counterplay.tsv", "activation-review.tsv", "source-lock.tsv"};
    private static final BattleAiEncounterCatalog INSTANCE = BattleAiEncounterCatalog.load();
    private final List<EncounterSpec> encounters;
    private final Map<String, EncounterSpec> byKey;
    private final Map<String, EncounterSpec> byDescriptorSymbol;
    private final Map<String, EncounterSpec> bySourceLocator;
    private final Map<String, SourceLock> sourceLocks;
    private final Map<String, List<MemberSpec>> members;
    private final Map<String, List<DeckEntry>> decks;
    private final Map<String, List<ItemEntry>> items;
    private final Map<String, List<PhaseEntry>> phases;
    private final String bundleSha256;

    private BattleAiEncounterCatalog(List<EncounterSpec> list, Map<String, EncounterSpec> map, Map<String, EncounterSpec> map2, Map<String, EncounterSpec> map3, Map<String, SourceLock> map4, Map<String, List<MemberSpec>> map5, Map<String, List<DeckEntry>> map6, Map<String, List<ItemEntry>> map7, Map<String, List<PhaseEntry>> map8, String string) {
        this.encounters = Collections.unmodifiableList(list);
        this.byKey = Collections.unmodifiableMap(map);
        this.byDescriptorSymbol = Collections.unmodifiableMap(map2);
        this.bySourceLocator = Collections.unmodifiableMap(map3);
        this.sourceLocks = Collections.unmodifiableMap(map4);
        this.members = BattleAiEncounterCatalog.freezeLists(map5);
        this.decks = BattleAiEncounterCatalog.freezeLists(map6);
        this.items = BattleAiEncounterCatalog.freezeLists(map7);
        this.phases = BattleAiEncounterCatalog.freezeLists(map8);
        this.bundleSha256 = string;
    }

    public static BattleAiEncounterCatalog instance() {
        return INSTANCE;
    }

    public List<EncounterSpec> encounters() {
        return this.encounters;
    }

    public EncounterSpec byEncounterKey(String string) {
        return string == null ? null : this.byKey.get(string);
    }

    public EncounterSpec byDescriptorSymbol(String string) {
        return string == null ? null : this.byDescriptorSymbol.get(string);
    }

    public EncounterSpec bySourceLocator(int n, int n2, int n3, int n4, int n5) {
        return this.bySourceLocator.get(BattleAiEncounterCatalog.locator(n, n2, n3, n4, n5));
    }

    public EncounterSpec byRuntimeDescriptor(int n, int n2, int n3, int n4, int[] nArray) {
        String string = BattleAiEncounterCatalog.canonicalRoster(nArray);
        for (SourceLock sourceLock : this.sourceLocks.values()) {
            if (sourceLock.sceneId != n || sourceLock.roomIndex != n2 || sourceLock.groupIndex != n3 || sourceLock.sourceActorId != n4 || !sourceLock.sourceRoster.equals(string)) continue;
            return this.byKey.get(sourceLock.encounterKey);
        }
        return null;
    }

    public SourceLock sourceLock(String string) {
        return string == null ? null : this.sourceLocks.get(string);
    }

    public List<MemberSpec> members(String string) {
        return BattleAiEncounterCatalog.rows(this.members, string);
    }

    public List<DeckEntry> deck(String string, int n) {
        return BattleAiEncounterCatalog.rows(this.decks, BattleAiEncounterCatalog.memberIdentity(string, n));
    }

    public List<ItemEntry> items(String string) {
        return BattleAiEncounterCatalog.rows(this.items, string);
    }

    public List<PhaseEntry> phases(String string) {
        return BattleAiEncounterCatalog.rows(this.phases, string);
    }

    public String bundleSha256() {
        return this.bundleSha256;
    }

    private static BattleAiEncounterCatalog load() {
        Object object;
        LinkedHashMap<String, List<PhaseEntry>> linkedHashMap;
        LinkedHashMap<String, List<ItemEntry>> linkedHashMap2;
        Object object2;
        LinkedHashMap<String, List<MemberSpec>> linkedHashMap3;
        Object object3;
        Object object4;
        Properties properties = BattleAiEncounterCatalog.properties("manifest.properties");
        BattleAiEncounterCatalog.require(properties, "schema_version", "2.0.0");
        BattleAiEncounterCatalog.require(properties, "data_version", "unified-2026-08-08.1");
        BattleAiEncounterCatalog.require(properties, "skill_balance_version", "unified-v7");
        BattleAiEncounterCatalog.require(properties, "learnset_version", "pet_skill_learnsets-v2");
        BattleAiEncounterCatalog.require(properties, "item_balance_version", "unified-item-v1");
        BattleAiEncounterCatalog.require(properties, "ai_profile_version", PROFILE_VERSION);
        BattleAiEncounterCatalog.require(properties, "generator_version", "liet-hoa-battle-ai-encounter-v4");
        BattleAiEncounterCatalog.require(properties, "snapshot_sha256", SNAPSHOT_SHA256);
        BattleAiEncounterCatalog.require(properties, "encounter_count", String.valueOf(109));
        BattleAiEncounterCatalog.require(properties, "member_count", String.valueOf(218));
        BattleAiEncounterCatalog.require(properties, "deck_count", String.valueOf(897));
        BattleAiEncounterCatalog.require(properties, "item_count", String.valueOf(17));
        BattleAiEncounterCatalog.require(properties, "phase_count", String.valueOf(55));
        BattleAiEncounterCatalog.require(properties, "policy_count", String.valueOf(164));
        BattleAiEncounterCatalog.require(properties, "commissioned_encounter_count", String.valueOf(109));
        BattleAiEncounterCatalog.require(properties, "authored_member_count", String.valueOf(218));
        BattleAiEncounterCatalog.require(properties, "legacy_pilot_count", "9");
        BattleAiEncounterCatalog.require(properties, "legacy_pilot_deck_count", "51");
        BattleAiEncounterCatalog.require(properties, "counterplay_evidence_count", String.valueOf(67));
        BattleAiEncounterCatalog.require(properties, "counterplay_plan_count", String.valueOf(66));
        BattleAiEncounterCatalog.require(properties, "activation_review_count", String.valueOf(22));
        BattleAiEncounterCatalog.require(properties, "activation_certified_count", String.valueOf(22));
        BattleAiEncounterCatalog.require(properties, "leader_boss_encounter_count", String.valueOf(22));
        BattleAiEncounterCatalog.require(properties, "source_lock_count", String.valueOf(109));
        BattleAiEncounterCatalog.require(properties, "capped_member_count", String.valueOf(5));
        LinkedHashMap<String, byte[]> linkedHashMap4 = new LinkedHashMap<String, byte[]>();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : DATA_FILES) {
            object4 = BattleAiEncounterCatalog.resourceBytes(string2);
            object3 = BattleAiEncounterCatalog.sha256((byte[])object4);
            BattleAiEncounterCatalog.require(properties, "sha256." + string2, (String)object3);
            linkedHashMap4.put(string2, (byte[])object4);
            if (stringBuilder.length() > 0) {
                stringBuilder.append('\n');
            }
            stringBuilder.append(string2).append('=').append((String)object3);
        }
        String string3 = BattleAiEncounterCatalog.sha256(stringBuilder.toString().getBytes(StandardCharsets.UTF_8));
        BattleAiEncounterCatalog.require(properties, "output_bundle_sha256", string3);
        ArrayList<EncounterSpec> arrayList = new ArrayList<EncounterSpec>();
        LinkedHashMap<String, EncounterSpec> linkedHashMap5 = new LinkedHashMap<String, EncounterSpec>();
        LinkedHashMap<String, EncounterSpec> linkedHashMap6 = new LinkedHashMap<String, EncounterSpec>();
        object4 = BattleAiEncounterCatalog.table((byte[])linkedHashMap4.get("encounters.tsv"), "encounter_key\tprofile_version\tdescriptor_symbol\tencounter_class\tintelligence_profile\tpersona_key\tbattle_format\troster_policy\tswitch_policy_key\titem_policy_key\tphase_policy_key\tinformation_policy\tmay_use_items\tmay_switch\tmay_revive\tmay_preserve_ace\tmay_use_phase_policy\tmemory_horizon\tcontrolled_randomness_band\tswitch_cooldown_turns\tmax_consecutive_non_damage_actions\tprovenance").iterator();
        while (object4.hasNext()) {
            object3 = (String[])object4.next();
            linkedHashMap3 = new EncounterSpec((String[])object3);
            BattleAiEncounterCatalog.validate((EncounterSpec)((Object)linkedHashMap3));
            if (linkedHashMap5.put(((EncounterSpec)((Object)linkedHashMap3)).encounterKey, (EncounterSpec)((Object)linkedHashMap3)) != null || linkedHashMap6.put(((EncounterSpec)((Object)linkedHashMap3)).descriptorSymbol, (EncounterSpec)((Object)linkedHashMap3)) != null) {
                throw new IllegalStateException("Duplicate AI encounter identity " + ((EncounterSpec)((Object)linkedHashMap3)).encounterKey);
            }
            arrayList.add((EncounterSpec)((Object)linkedHashMap3));
        }
        if (arrayList.size() != 109) {
            throw new IllegalStateException("Expected 109 AI encounter rows, got " + arrayList.size());
        }
        object4 = new LinkedHashMap();
        object3 = new LinkedHashMap();
        for (String[] stringArray : BattleAiEncounterCatalog.table((byte[])linkedHashMap4.get("source-lock.tsv"), "encounter_key\tdescriptor_symbol\tscene_id\troom_index\tgroup_index\tbattle_ordinal\tsource_opcode\tsource_actor_id\tsource_roster\tsource_roster_sha256\tprovenance")) {
            SourceLock sourceLock = new SourceLock(stringArray);
            object2 = (EncounterSpec)linkedHashMap5.get(sourceLock.encounterKey);
            if (object2 == null || !((EncounterSpec)object2).descriptorSymbol.equals(sourceLock.descriptorSymbol)) {
                throw new IllegalStateException("Unknown or mismatched AI source lock " + sourceLock.encounterKey);
            }
            BattleAiEncounterCatalog.validate(sourceLock);
            String[] stringArray2 = sourceLock.locator();
            if (object4.put(sourceLock.encounterKey, sourceLock) == null && object3.put(stringArray2, object2) == null) continue;
            throw new IllegalStateException("Duplicate AI source lock " + (String)stringArray2);
        }
        if (object4.size() != 109) {
            throw new IllegalStateException("Expected 109 AI source locks, got " + object4.size());
        }
        linkedHashMap3 = new LinkedHashMap<String, List<MemberSpec>>();
        int n = 0;
        int n2 = 0;
        for (String[] stringArray2 : BattleAiEncounterCatalog.table((byte[])linkedHashMap4.get("members.tsv"), "encounter_key\tmember_slot\tpet_key\tsource_species_id\tsource_level\teffective_level\tsource_nature\tdeck_policy\tphysical_trait_mode\tphysical_trait_key\tteam_role\tentry_priority\tace_priority\tswitch_value\tprovenance")) {
            linkedHashMap2 = new MemberSpec(stringArray2);
            if (!linkedHashMap5.containsKey(((MemberSpec)((Object)linkedHashMap2)).encounterKey)) {
                throw new IllegalStateException("AI member references unknown encounter " + ((MemberSpec)((Object)linkedHashMap2)).encounterKey);
            }
            BattleAiEncounterCatalog.validate((MemberSpec)((Object)linkedHashMap2));
            linkedHashMap3.computeIfAbsent(((MemberSpec)((Object)linkedHashMap2)).encounterKey, string -> new ArrayList()).add(linkedHashMap2);
            ++n;
            if (((MemberSpec)((Object)linkedHashMap2)).sourceLevel <= 50) continue;
            ++n2;
        }
        if (n != 218 || n2 != 5) {
            throw new IllegalStateException("AI member count/level-cap contract mismatch");
        }
        object2 = new LinkedHashMap<String, List<DeckEntry>>();
        int n3 = 0;
        for (String[] stringArray : BattleAiEncounterCatalog.table((byte[])linkedHashMap4.get("decks.tsv"), "encounter_key\tmember_slot\tdeck_slot\tskill_key\tprovenance")) {
            linkedHashMap = new DeckEntry(stringArray);
            String[] stringArray3 = BattleAiEncounterCatalog.member(linkedHashMap3, ((DeckEntry)((Object)linkedHashMap)).encounterKey, ((DeckEntry)((Object)linkedHashMap)).memberSlot);
            if (stringArray3 == null || stringArray3.deckPolicy != DeckPolicy.AUTHORED) {
                throw new IllegalStateException("Authored deck has no authored member owner " + ((DeckEntry)((Object)linkedHashMap)).encounterKey);
            }
            object = object2.computeIfAbsent(BattleAiEncounterCatalog.memberIdentity(((DeckEntry)((Object)linkedHashMap)).encounterKey, ((DeckEntry)((Object)linkedHashMap)).memberSlot), string -> new ArrayList());
            if (((DeckEntry)((Object)linkedHashMap)).deckSlot != object.size() + 1 || ((DeckEntry)((Object)linkedHashMap)).deckSlot > 5) {
                throw new IllegalStateException("Invalid authored deck slot for " + ((DeckEntry)((Object)linkedHashMap)).encounterKey);
            }
            object.add(linkedHashMap);
            ++n3;
        }
        if (n3 != 897) {
            throw new IllegalStateException("Expected 897 authored deck rows, got " + n3);
        }
        linkedHashMap2 = new LinkedHashMap<String, List<ItemEntry>>();
        int n4 = 0;
        for (String[] stringArray3 : BattleAiEncounterCatalog.table((byte[])linkedHashMap4.get("items.tsv"), "encounter_key\titem_key\tquantity\teligible_targets\tuse_limit\tphase_gate\tprovenance")) {
            object = new ItemEntry(stringArray3);
            String[] stringArray = (String[])linkedHashMap5.get(((ItemEntry)object).encounterKey);
            if (stringArray == null || stringArray.itemPolicy != ItemPolicy.AUTHORED_LOADOUT || ((ItemEntry)object).quantity < 1 || ((ItemEntry)object).useLimit < 1) {
                throw new IllegalStateException("Invalid authored encounter Item " + ((ItemEntry)object).itemKey);
            }
            linkedHashMap2.computeIfAbsent(((ItemEntry)object).encounterKey, string -> new ArrayList()).add(object);
            ++n4;
        }
        if (n4 != 17) {
            throw new IllegalStateException("Expected 17 authored Item rows, got " + n4);
        }
        linkedHashMap = new LinkedHashMap<String, List<PhaseEntry>>();
        int n5 = 0;
        for (String[] stringArray : BattleAiEncounterCatalog.table((byte[])linkedHashMap4.get("phases.tsv"), "encounter_key\tphase_order\tphase_key\ttrigger_type\ttrigger_value\tpersona_modifier\tprovenance")) {
            PhaseEntry phaseEntry = new PhaseEntry(stringArray);
            EncounterSpec encounterSpec = (EncounterSpec)linkedHashMap5.get(phaseEntry.encounterKey);
            if (encounterSpec == null || !encounterSpec.mayUsePhasePolicy) {
                throw new IllegalStateException("Phase row has no phase-enabled owner " + phaseEntry.encounterKey);
            }
            List list = linkedHashMap.computeIfAbsent(phaseEntry.encounterKey, string -> new ArrayList());
            if (phaseEntry.phaseOrder != list.size() + 1) {
                throw new IllegalStateException("Invalid phase order for " + phaseEntry.encounterKey);
            }
            list.add(phaseEntry);
            ++n5;
        }
        if (n5 != 55) {
            throw new IllegalStateException("Expected 55 authored phase rows, got " + n5);
        }
        BattleAiEncounterCatalog.validateSourceRosters(arrayList, (Map<String, SourceLock>)object4, linkedHashMap3);
        BattleAiEncounterCatalog.validateRolloutOwnership(arrayList, linkedHashMap3, object2, linkedHashMap2, linkedHashMap);
        return new BattleAiEncounterCatalog((List<EncounterSpec>)arrayList, (Map<String, EncounterSpec>)linkedHashMap5, (Map<String, EncounterSpec>)linkedHashMap6, (Map<String, EncounterSpec>)object3, (Map<String, SourceLock>)object4, (Map<String, List<MemberSpec>>)linkedHashMap3, (Map<String, List<DeckEntry>>)object2, (Map<String, List<ItemEntry>>)linkedHashMap2, (Map<String, List<PhaseEntry>>)linkedHashMap, string3);
    }

    private static void validate(EncounterSpec encounterSpec) {
        if (!PROFILE_VERSION.equals(encounterSpec.profileVersion) || encounterSpec.encounterKey.isEmpty() || encounterSpec.descriptorSymbol.isEmpty() || encounterSpec.personaKey.isEmpty() || encounterSpec.rosterPolicy != RosterPolicy.KEEP_SOURCE_MEMBERS && encounterSpec.rosterPolicy != RosterPolicy.SOURCE_PLUS_REVIEWED_PARTNER || encounterSpec.informationPolicy != InformationPolicy.PUBLIC_BATTLE_STATE_V1 || encounterSpec.mayRevive || encounterSpec.maxConsecutiveNonDamageActions != 2 || !"unified_design".equals(encounterSpec.provenance)) {
            throw new IllegalStateException("Invalid AI encounter row " + encounterSpec.encounterKey);
        }
        if (encounterSpec.maySwitch != (encounterSpec.switchPolicy == SwitchPolicy.UTILITY) || encounterSpec.mayUseItems != (encounterSpec.itemPolicy == ItemPolicy.AUTHORED_LOADOUT) || encounterSpec.mayUsePhasePolicy != (encounterSpec.phasePolicy != PhasePolicy.NONE)) {
            throw new IllegalStateException("AI encounter permission/policy mismatch " + encounterSpec.encounterKey);
        }
    }

    private static void validate(SourceLock sourceLock) {
        String string = BattleAiEncounterCatalog.sha256(("opcode=" + sourceLock.sourceOpcode + "|roster=" + sourceLock.sourceRoster).getBytes(StandardCharsets.UTF_8));
        if (sourceLock.sceneId < 1 || sourceLock.roomIndex < 0 || sourceLock.groupIndex < 0 || sourceLock.battleOrdinal < 1 || sourceLock.sourceOpcode != 37 && sourceLock.sourceOpcode != 54 || !string.equals(sourceLock.sourceRosterSha256) || !"decoded_source".equals(sourceLock.provenance)) {
            throw new IllegalStateException("Invalid AI decoded-source lock " + sourceLock.encounterKey);
        }
    }

    private static void validate(MemberSpec memberSpec) {
        String string = String.format("LH-%03d", memberSpec.sourceSpeciesId);
        if (memberSpec.memberSlot < 1 || memberSpec.sourceSpeciesId < 0 || memberSpec.sourceSpeciesId >= 100 || !string.equals(memberSpec.petKey) || memberSpec.sourceLevel < 1 || memberSpec.effectiveLevel != Math.min(50, memberSpec.sourceLevel) || memberSpec.sourceNature < 1 || memberSpec.sourceNature > 5 || memberSpec.deckPolicy != DeckPolicy.AUTHORED || memberSpec.teamRole.isEmpty() || "UNASSIGNED".equals(memberSpec.teamRole) || memberSpec.physicalTraitMode == PhysicalTraitMode.PRESET != !memberSpec.physicalTraitKey.isEmpty() || memberSpec.physicalTraitMode == PhysicalTraitMode.PRESET && !memberSpec.physicalTraitKey.matches("TC-\\d{2}") || !"decoded_source+unified_design".equals(memberSpec.provenance) && !"decoded_source+generated_unified_design".equals(memberSpec.provenance) && !"unified_design".equals(memberSpec.provenance)) {
            throw new IllegalStateException("Invalid AI encounter member " + memberSpec.encounterKey + "/" + memberSpec.memberSlot);
        }
    }

    private static void validateSourceRosters(List<EncounterSpec> list, Map<String, SourceLock> map, Map<String, List<MemberSpec>> map2) {
        for (EncounterSpec encounterSpec : list) {
            Object object;
            int n;
            SourceLock sourceLock = map.get(encounterSpec.encounterKey);
            List<MemberSpec> list2 = map2.get(encounterSpec.encounterKey);
            if (sourceLock == null || list2 == null || list2.isEmpty()) {
                throw new IllegalStateException("Incomplete AI source/member ownership " + encounterSpec.encounterKey);
            }
            StringBuilder stringBuilder = new StringBuilder();
            int n2 = 0;
            for (n = 0; n < list2.size(); ++n) {
                object = list2.get(n);
                if (object.memberSlot != n + 1) {
                    throw new IllegalStateException("Non-contiguous AI member slots " + encounterSpec.encounterKey);
                }
                if ("unified_design".equals(object.provenance)) {
                    ++n2;
                    continue;
                }
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(',');
                }
                stringBuilder.append(object.sourceSpeciesId).append(',').append(object.sourceLevel).append(',').append(object.sourceNature);
            }
            if (!stringBuilder.toString().equals(sourceLock.sourceRoster)) {
                throw new IllegalStateException("AI members differ from decoded source " + encounterSpec.encounterKey);
            }
            n = encounterSpec.encounterClass == EncounterClass.GYM_TRAINER || encounterSpec.encounterClass == EncounterClass.GYM_LEADER ? 1 : 0;
            if (n2 > 0 != (encounterSpec.rosterPolicy == RosterPolicy.SOURCE_PLUS_REVIEWED_PARTNER) || n2 > 1 || n2 > 0 && n == 0) {
                throw new IllegalStateException("AI reviewed partner ownership mismatch " + encounterSpec.encounterKey);
            }
            Object object2 = object = list2.size() == 1 ? BattleFormat.SINGLE : BattleFormat.SEQUENTIAL_ROSTER;
            if (encounterSpec.battleFormat == BattleFormat.SIMULTANEOUS_2V2) {
                if (n == 0 && !"SCENE2_ROOM0_GROUP1_SOLDIERS".equals(encounterSpec.descriptorSymbol)) {
                    throw new IllegalStateException("Unexpected simultaneous 2v2 AI encounter " + encounterSpec.encounterKey);
                }
                if (list2.size() >= 2) continue;
                throw new IllegalStateException("Simultaneous 2v2 encounter lacks an opening pair " + encounterSpec.encounterKey);
            }
            if (encounterSpec.battleFormat == object) continue;
            throw new IllegalStateException("AI battle format/roster mismatch " + encounterSpec.encounterKey);
        }
    }

    private static void validateRolloutOwnership(List<EncounterSpec> list, Map<String, List<MemberSpec>> map, Map<String, List<DeckEntry>> map2, Map<String, List<ItemEntry>> map3, Map<String, List<PhaseEntry>> map4) {
        int n = 0;
        for (List<MemberSpec> list2 : map.values()) {
            for (MemberSpec object : list2) {
                if (object.deckPolicy != DeckPolicy.AUTHORED) continue;
                ++n;
                if (!BattleAiEncounterCatalog.rows(map2, BattleAiEncounterCatalog.memberIdentity(object.encounterKey, object.memberSlot)).isEmpty()) continue;
                throw new IllegalStateException("Authored AI member is missing a deck " + object.encounterKey);
            }
        }
        if (n != 218) {
            throw new IllegalStateException("Expected every AI member to own an authored deck, got " + n);
        }
        int n2 = 0;
        int n3 = 0;
        for (EncounterSpec encounterSpec : list) {
            if (encounterSpec.mayUseItems) {
                ++n2;
                if (BattleAiEncounterCatalog.rows(map3, encounterSpec.encounterKey).isEmpty()) {
                    throw new IllegalStateException("Item-enabled encounter has no authored loadout " + encounterSpec.encounterKey);
                }
            }
            if (!encounterSpec.mayUsePhasePolicy) continue;
            ++n3;
            if (!BattleAiEncounterCatalog.rows(map4, encounterSpec.encounterKey).isEmpty()) continue;
            throw new IllegalStateException("Phase-enabled encounter has no authored phases " + encounterSpec.encounterKey);
        }
        if (n2 != 11 || n3 != 22) {
            throw new IllegalStateException("AI B1 owner counts changed");
        }
    }

    private static MemberSpec member(Map<String, List<MemberSpec>> map, String string, int n) {
        for (MemberSpec memberSpec : BattleAiEncounterCatalog.rows(map, string)) {
            if (memberSpec.memberSlot != n) continue;
            return memberSpec;
        }
        return null;
    }

    private static String memberIdentity(String string, int n) {
        return string + "|" + n;
    }

    private static String locator(int n, int n2, int n3, int n4, int n5) {
        return n + ":" + n2 + ":" + n3 + ":" + n4 + ":" + n5;
    }

    private static String canonicalRoster(int[] nArray) {
        if (nArray == null || nArray.length == 0) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < nArray.length; ++i) {
            if (i > 0) {
                stringBuilder.append(',');
            }
            stringBuilder.append(nArray[i]);
        }
        return stringBuilder.toString();
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static Properties properties(String string) {
        Properties properties = new Properties();
        try (InputStream inputStream = BattleAiEncounterCatalog.resource(string);){
            Properties properties2;
            try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);){
                properties.load(inputStreamReader);
                properties2 = properties;
            }
            return properties2;
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load AI encounter manifest", iOException);
        }
    }

    private static void require(Properties properties, String string, String string2) {
        String string3 = properties.getProperty(string);
        if (!Objects.equals(string2, string3)) {
            throw new IllegalStateException("AI encounter manifest mismatch for " + string + ": expected " + string2 + ", got " + string3);
        }
    }

    private static InputStream resource(String string) {
        InputStream inputStream = BattleAiEncounterCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing AI encounter resource " + string);
        }
        return inputStream;
    }

    private static byte[] resourceBytes(String string) {
        byte[] byArray;
        block8: {
            InputStream inputStream = BattleAiEncounterCatalog.resource(string);
            try {
                byArray = inputStream.readAllBytes();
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
                    throw new IllegalStateException("Cannot read AI encounter resource " + string, iOException);
                }
            }
            inputStream.close();
        }
        return byArray;
    }

    private static List<String[]> table(byte[] byArray, String string) {
        ArrayList<String[]> arrayList;
        ArrayList<String[]> arrayList2 = new ArrayList<String[]>();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader((InputStream)new ByteArrayInputStream(byArray), StandardCharsets.UTF_8));
        try {
            String string2;
            String string3 = bufferedReader.readLine();
            if (!string.equals(string3)) {
                throw new IllegalStateException("AI encounter TSV header mismatch");
            }
            while ((string2 = bufferedReader.readLine()) != null) {
                if (string2.isEmpty()) {
                    throw new IllegalStateException("Blank AI encounter TSV row");
                }
                arrayList2.add(string2.split("\\t", -1));
            }
            arrayList = arrayList2;
        }
        catch (Throwable throwable) {
            try {
                try {
                    bufferedReader.close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (IOException iOException) {
                throw new IllegalStateException("Cannot parse AI encounter TSV", iOException);
            }
        }
        bufferedReader.close();
        return arrayList;
    }

    private static String sha256(byte[] byArray) {
        try {
            byte[] byArray2 = MessageDigest.getInstance("SHA-256").digest(byArray);
            StringBuilder stringBuilder = new StringBuilder(byArray2.length * 2);
            for (byte by : byArray2) {
                stringBuilder.append(String.format("%02x", by & 0xFF));
            }
            return stringBuilder.toString();
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 is unavailable", noSuchAlgorithmException);
        }
    }

    private static int integer(String[] stringArray, int n, String string) {
        if (n >= stringArray.length) {
            throw new IllegalStateException("Missing AI encounter field " + string);
        }
        try {
            return Integer.parseInt(stringArray[n]);
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalStateException("Invalid AI encounter integer " + string, numberFormatException);
        }
    }

    private static boolean bool(String[] stringArray, int n, String string) {
        int n2 = BattleAiEncounterCatalog.integer(stringArray, n, string);
        if (n2 != 0 && n2 != 1) {
            throw new IllegalStateException("Invalid AI encounter boolean " + string);
        }
        return n2 == 1;
    }

    private static String text(String[] stringArray, int n, String string) {
        if (n >= stringArray.length) {
            throw new IllegalStateException("Missing AI encounter field " + string);
        }
        return stringArray[n];
    }

    private static <T> Map<String, List<T>> freezeLists(Map<String, List<T>> map) {
        LinkedHashMap<String, List<T>> linkedHashMap = new LinkedHashMap<String, List<T>>();
        for (Map.Entry<String, List<T>> entry : map.entrySet()) {
            linkedHashMap.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
        }
        return Collections.unmodifiableMap(linkedHashMap);
    }

    private static <T> List<T> rows(Map<String, List<T>> map, String string) {
        List<T> list = string == null ? null : map.get(string);
        return list == null ? Collections.emptyList() : list;
    }

    public static final class EncounterSpec {
        private static final String HEADER = "encounter_key\tprofile_version\tdescriptor_symbol\tencounter_class\tintelligence_profile\tpersona_key\tbattle_format\troster_policy\tswitch_policy_key\titem_policy_key\tphase_policy_key\tinformation_policy\tmay_use_items\tmay_switch\tmay_revive\tmay_preserve_ace\tmay_use_phase_policy\tmemory_horizon\tcontrolled_randomness_band\tswitch_cooldown_turns\tmax_consecutive_non_damage_actions\tprovenance";
        public final String encounterKey;
        public final String profileVersion;
        public final String descriptorSymbol;
        public final EncounterClass encounterClass;
        public final IntelligenceProfile intelligenceProfile;
        public final String personaKey;
        public final BattleFormat battleFormat;
        public final RosterPolicy rosterPolicy;
        public final SwitchPolicy switchPolicy;
        public final ItemPolicy itemPolicy;
        public final PhasePolicy phasePolicy;
        public final InformationPolicy informationPolicy;
        public final boolean mayUseItems;
        public final boolean maySwitch;
        public final boolean mayRevive;
        public final boolean mayPreserveAce;
        public final boolean mayUsePhasePolicy;
        public final int memoryHorizon;
        public final int controlledRandomnessBand;
        public final int switchCooldownTurns;
        public final int maxConsecutiveNonDamageActions;
        public final String provenance;

        private EncounterSpec(String[] stringArray) {
            if (stringArray.length != 22) {
                throw new IllegalStateException("AI encounter row width mismatch");
            }
            this.encounterKey = BattleAiEncounterCatalog.text(stringArray, 0, "encounter_key");
            this.profileVersion = BattleAiEncounterCatalog.text(stringArray, 1, "profile_version");
            this.descriptorSymbol = BattleAiEncounterCatalog.text(stringArray, 2, "descriptor_symbol");
            this.encounterClass = EncounterClass.valueOf(BattleAiEncounterCatalog.text(stringArray, 3, "encounter_class"));
            this.intelligenceProfile = IntelligenceProfile.valueOf(BattleAiEncounterCatalog.text(stringArray, 4, "intelligence_profile"));
            this.personaKey = BattleAiEncounterCatalog.text(stringArray, 5, "persona_key");
            this.battleFormat = BattleFormat.valueOf(BattleAiEncounterCatalog.text(stringArray, 6, "battle_format"));
            this.rosterPolicy = RosterPolicy.valueOf(BattleAiEncounterCatalog.text(stringArray, 7, "roster_policy"));
            this.switchPolicy = SwitchPolicy.valueOf(BattleAiEncounterCatalog.text(stringArray, 8, "switch_policy_key"));
            this.itemPolicy = ItemPolicy.valueOf(BattleAiEncounterCatalog.text(stringArray, 9, "item_policy_key"));
            this.phasePolicy = PhasePolicy.valueOf(BattleAiEncounterCatalog.text(stringArray, 10, "phase_policy_key"));
            this.informationPolicy = InformationPolicy.valueOf(BattleAiEncounterCatalog.text(stringArray, 11, "information_policy"));
            this.mayUseItems = BattleAiEncounterCatalog.bool(stringArray, 12, "may_use_items");
            this.maySwitch = BattleAiEncounterCatalog.bool(stringArray, 13, "may_switch");
            this.mayRevive = BattleAiEncounterCatalog.bool(stringArray, 14, "may_revive");
            this.mayPreserveAce = BattleAiEncounterCatalog.bool(stringArray, 15, "may_preserve_ace");
            this.mayUsePhasePolicy = BattleAiEncounterCatalog.bool(stringArray, 16, "may_use_phase_policy");
            this.memoryHorizon = BattleAiEncounterCatalog.integer(stringArray, 17, "memory_horizon");
            this.controlledRandomnessBand = BattleAiEncounterCatalog.integer(stringArray, 18, "controlled_randomness_band");
            this.switchCooldownTurns = BattleAiEncounterCatalog.integer(stringArray, 19, "switch_cooldown_turns");
            this.maxConsecutiveNonDamageActions = BattleAiEncounterCatalog.integer(stringArray, 20, "max_consecutive_non_damage_actions");
            this.provenance = BattleAiEncounterCatalog.text(stringArray, 21, "provenance");
        }
    }

    public static final class SourceLock {
        private static final String HEADER = "encounter_key\tdescriptor_symbol\tscene_id\troom_index\tgroup_index\tbattle_ordinal\tsource_opcode\tsource_actor_id\tsource_roster\tsource_roster_sha256\tprovenance";
        public final String encounterKey;
        public final String descriptorSymbol;
        public final int sceneId;
        public final int roomIndex;
        public final int groupIndex;
        public final int battleOrdinal;
        public final int sourceOpcode;
        public final int sourceActorId;
        public final String sourceRoster;
        public final String sourceRosterSha256;
        public final String provenance;

        private SourceLock(String[] stringArray) {
            if (stringArray.length != 11) {
                throw new IllegalStateException("AI source-lock row width mismatch");
            }
            this.encounterKey = BattleAiEncounterCatalog.text(stringArray, 0, "encounter_key");
            this.descriptorSymbol = BattleAiEncounterCatalog.text(stringArray, 1, "descriptor_symbol");
            this.sceneId = BattleAiEncounterCatalog.integer(stringArray, 2, "scene_id");
            this.roomIndex = BattleAiEncounterCatalog.integer(stringArray, 3, "room_index");
            this.groupIndex = BattleAiEncounterCatalog.integer(stringArray, 4, "group_index");
            this.battleOrdinal = BattleAiEncounterCatalog.integer(stringArray, 5, "battle_ordinal");
            this.sourceOpcode = BattleAiEncounterCatalog.integer(stringArray, 6, "source_opcode");
            this.sourceActorId = BattleAiEncounterCatalog.integer(stringArray, 7, "source_actor_id");
            this.sourceRoster = BattleAiEncounterCatalog.text(stringArray, 8, "source_roster");
            this.sourceRosterSha256 = BattleAiEncounterCatalog.text(stringArray, 9, "source_roster_sha256");
            this.provenance = BattleAiEncounterCatalog.text(stringArray, 10, "provenance");
        }

        public String locator() {
            return BattleAiEncounterCatalog.locator(this.sceneId, this.roomIndex, this.groupIndex, this.battleOrdinal, this.sourceOpcode);
        }
    }

    public static final class MemberSpec {
        private static final String HEADER = "encounter_key\tmember_slot\tpet_key\tsource_species_id\tsource_level\teffective_level\tsource_nature\tdeck_policy\tphysical_trait_mode\tphysical_trait_key\tteam_role\tentry_priority\tace_priority\tswitch_value\tprovenance";
        public final String encounterKey;
        public final int memberSlot;
        public final String petKey;
        public final int sourceSpeciesId;
        public final int sourceLevel;
        public final int effectiveLevel;
        public final int sourceNature;
        public final DeckPolicy deckPolicy;
        public final PhysicalTraitMode physicalTraitMode;
        public final String physicalTraitKey;
        public final String teamRole;
        public final int entryPriority;
        public final int acePriority;
        public final int switchValue;
        public final String provenance;

        private MemberSpec(String[] stringArray) {
            if (stringArray.length != 15) {
                throw new IllegalStateException("AI member row width mismatch");
            }
            this.encounterKey = BattleAiEncounterCatalog.text(stringArray, 0, "encounter_key");
            this.memberSlot = BattleAiEncounterCatalog.integer(stringArray, 1, "member_slot");
            this.petKey = BattleAiEncounterCatalog.text(stringArray, 2, "pet_key");
            this.sourceSpeciesId = BattleAiEncounterCatalog.integer(stringArray, 3, "source_species_id");
            this.sourceLevel = BattleAiEncounterCatalog.integer(stringArray, 4, "source_level");
            this.effectiveLevel = BattleAiEncounterCatalog.integer(stringArray, 5, "effective_level");
            this.sourceNature = BattleAiEncounterCatalog.integer(stringArray, 6, "source_nature");
            this.deckPolicy = DeckPolicy.valueOf(BattleAiEncounterCatalog.text(stringArray, 7, "deck_policy"));
            this.physicalTraitMode = PhysicalTraitMode.valueOf(BattleAiEncounterCatalog.text(stringArray, 8, "physical_trait_mode"));
            this.physicalTraitKey = BattleAiEncounterCatalog.text(stringArray, 9, "physical_trait_key");
            this.teamRole = BattleAiEncounterCatalog.text(stringArray, 10, "team_role");
            this.entryPriority = BattleAiEncounterCatalog.integer(stringArray, 11, "entry_priority");
            this.acePriority = BattleAiEncounterCatalog.integer(stringArray, 12, "ace_priority");
            this.switchValue = BattleAiEncounterCatalog.integer(stringArray, 13, "switch_value");
            this.provenance = BattleAiEncounterCatalog.text(stringArray, 14, "provenance");
        }
    }

    public static final class DeckEntry {
        private static final String HEADER = "encounter_key\tmember_slot\tdeck_slot\tskill_key\tprovenance";
        public final String encounterKey;
        public final int memberSlot;
        public final int deckSlot;
        public final String skillKey;
        public final String provenance;

        private DeckEntry(String[] stringArray) {
            if (stringArray.length != 5) {
                throw new IllegalStateException("AI deck row width mismatch");
            }
            this.encounterKey = BattleAiEncounterCatalog.text(stringArray, 0, "encounter_key");
            this.memberSlot = BattleAiEncounterCatalog.integer(stringArray, 1, "member_slot");
            this.deckSlot = BattleAiEncounterCatalog.integer(stringArray, 2, "deck_slot");
            this.skillKey = BattleAiEncounterCatalog.text(stringArray, 3, "skill_key");
            this.provenance = BattleAiEncounterCatalog.text(stringArray, 4, "provenance");
            if (!this.skillKey.matches("(?:LH|CV|V4)-SKILL-\\d{2}") || !"unified_design".equals(this.provenance) && !"generated_unified_design".equals(this.provenance)) {
                throw new IllegalStateException("Invalid authored AI Skill " + this.skillKey);
            }
        }
    }

    public static enum DeckPolicy {
        DEFAULT_UNLOCKED,
        AUTHORED;

    }

    public static final class ItemEntry {
        private static final String HEADER = "encounter_key\titem_key\tquantity\teligible_targets\tuse_limit\tphase_gate\tprovenance";
        public final String encounterKey;
        public final String itemKey;
        public final int quantity;
        public final String eligibleTargets;
        public final int useLimit;
        public final String phaseGate;
        public final String provenance;

        private ItemEntry(String[] stringArray) {
            if (stringArray.length != 7) {
                throw new IllegalStateException("AI Item row width mismatch");
            }
            this.encounterKey = BattleAiEncounterCatalog.text(stringArray, 0, "encounter_key");
            this.itemKey = BattleAiEncounterCatalog.text(stringArray, 1, "item_key");
            this.quantity = BattleAiEncounterCatalog.integer(stringArray, 2, "quantity");
            this.eligibleTargets = BattleAiEncounterCatalog.text(stringArray, 3, "eligible_targets");
            this.useLimit = BattleAiEncounterCatalog.integer(stringArray, 4, "use_limit");
            this.phaseGate = BattleAiEncounterCatalog.text(stringArray, 5, "phase_gate");
            this.provenance = BattleAiEncounterCatalog.text(stringArray, 6, "provenance");
            if (!this.itemKey.matches("(?:LH|CV)-ITEM-\\d+-\\d{2}") || !"unified_design".equals(this.provenance)) {
                throw new IllegalStateException("Invalid authored AI Item " + this.itemKey);
            }
        }
    }

    public static enum ItemPolicy {
        NONE,
        AUTHORED_LOADOUT;

    }

    public static final class PhaseEntry {
        private static final String HEADER = "encounter_key\tphase_order\tphase_key\ttrigger_type\ttrigger_value\tpersona_modifier\tprovenance";
        public final String encounterKey;
        public final int phaseOrder;
        public final String phaseKey;
        public final PhaseTriggerType triggerType;
        public final int triggerValue;
        public final String personaModifier;
        public final String provenance;

        private PhaseEntry(String[] stringArray) {
            if (stringArray.length != 7) {
                throw new IllegalStateException("AI phase row width mismatch");
            }
            this.encounterKey = BattleAiEncounterCatalog.text(stringArray, 0, "encounter_key");
            this.phaseOrder = BattleAiEncounterCatalog.integer(stringArray, 1, "phase_order");
            this.phaseKey = BattleAiEncounterCatalog.text(stringArray, 2, "phase_key");
            this.triggerType = PhaseTriggerType.valueOf(BattleAiEncounterCatalog.text(stringArray, 3, "trigger_type"));
            this.triggerValue = BattleAiEncounterCatalog.integer(stringArray, 4, "trigger_value");
            this.personaModifier = BattleAiEncounterCatalog.text(stringArray, 5, "persona_modifier");
            this.provenance = BattleAiEncounterCatalog.text(stringArray, 6, "provenance");
            if (this.phaseOrder < 1 || this.phaseKey.isEmpty() || this.triggerValue < 1 || this.personaModifier.isEmpty() || !"unified_design".equals(this.provenance)) {
                throw new IllegalStateException("Invalid authored AI phase " + this.phaseKey);
            }
        }
    }

    public static enum RosterPolicy {
        KEEP_SOURCE_MEMBERS,
        SOURCE_PLUS_REVIEWED_PARTNER;

    }

    public static enum InformationPolicy {
        PUBLIC_BATTLE_STATE_V1;

    }

    public static enum SwitchPolicy {
        NONE,
        UTILITY;

    }

    public static enum PhasePolicy {
        NONE,
        COLD_CURRENT_V1,
        VERDANT_ATTRITION_V1,
        STONE_CONVERSION_V1,
        FEINT_AND_BIND_V1,
        FOUR_REALMS_TRIAL_V1,
        VENOMOUS_TIDE_V1,
        BLACK_DRAGON_GAMBIT_V1,
        PRISMATIC_GAUNTLET_V1,
        CAPTURE_DUEL_V1,
        PHOENIX_OATH_V1,
        YAFEI_REMATCH_V1;

    }

    public static enum PhysicalTraitMode {
        DETERMINISTIC_ENCOUNTER_ROLL,
        ENCOUNTER_SEEDED_ROLL,
        PRESET;

    }

    public static enum EncounterClass {
        WILD,
        QUEST_PET,
        NPC,
        ELITE_NPC,
        GYM_TRAINER,
        GYM_LEADER,
        STORY_BOSS,
        QUEST_BOSS_CAPTURE;

    }

    public static enum BattleFormat {
        SINGLE,
        SEQUENTIAL_ROSTER,
        SIMULTANEOUS_2V2;

    }

    public static enum PhaseTriggerType {
        BATTLE_START,
        ROSTER_ALIVE_AT_MOST,
        ACTIVE_MEMBER_SLOT,
        OPPONENT_NON_DAMAGE_OBSERVED,
        ACTIVE_HP_PERCENT_AT_MOST;

    }

    public static enum IntelligenceProfile {
        INSTINCT,
        BASIC,
        TACTICAL,
        STRATEGIST,
        ADAPTIVE_BOSS;

    }
}

