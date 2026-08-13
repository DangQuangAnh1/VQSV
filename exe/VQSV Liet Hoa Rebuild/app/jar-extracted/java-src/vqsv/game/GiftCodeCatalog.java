/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.world.V4EggCatalog;

final class GiftCodeCatalog {
    static final String PROFILE_VERSION = "unified-giftcode-v8";
    private static final String ROOT = "/vqsv/data/unified/giftcodes/giftcodes-v8/";
    private static final GiftCodeCatalog INSTANCE = GiftCodeCatalog.load();
    private final Map<String, Definition> definitions;

    GiftCodeCatalog(List<Definition> list) {
        LinkedHashMap<String, Definition> linkedHashMap = new LinkedHashMap<String, Definition>();
        for (Definition definition : list) {
            GiftCodeCatalog.validate(definition);
            if (linkedHashMap.put(definition.code, definition) == null) continue;
            throw new IllegalArgumentException("Duplicate normalized Giftcode: " + definition.code);
        }
        this.definitions = Collections.unmodifiableMap(linkedHashMap);
    }

    static GiftCodeCatalog instance() {
        return INSTANCE;
    }

    Definition byCode(String string) {
        return this.definitions.get(string);
    }

    int activeCount() {
        int n = 0;
        for (Definition definition : this.definitions.values()) {
            if (!definition.active) continue;
            ++n;
        }
        return n;
    }

    static String normalize(String string) {
        return string == null ? "" : string.trim().toUpperCase(Locale.ROOT);
    }

    private static GiftCodeCatalog load() {
        Object object;
        Properties properties = GiftCodeCatalog.properties("manifest.properties");
        GiftCodeCatalog.require(properties, "profile_version", PROFILE_VERSION);
        GiftCodeCatalog.require(properties, "provenance", "unified_design");
        GiftCodeCatalog.require(properties, "snapshot_sha256", "80fc0d2de1b64bedccf77bbeeebff6ea99102d64f62a5bd097dc17f946395043");
        ArrayList<Definition> arrayList = new ArrayList<Definition>();
        try {
            object = GiftCodeCatalog.reader("catalog.tsv");
            try {
                String string;
                Map<String, Integer> map = GiftCodeCatalog.header(((BufferedReader)object).readLine());
                while ((string = ((BufferedReader)object).readLine()) != null) {
                    if (string.isBlank()) continue;
                    String[] stringArray = string.split("\\t", -1);
                    arrayList.add(new Definition(GiftCodeCatalog.value(stringArray, map, "code"), GiftCodeCatalog.integer(stringArray, map, "active", 0) != 0, GiftCodeCatalog.integer(stringArray, map, "min_task", 0), GiftCodeCatalog.integer(stringArray, map, "max_task", -1), GiftCodeCatalog.integer(stringArray, map, "min_badges", 0), GiftCodeCatalog.events(GiftCodeCatalog.value(stringArray, map, "required_events")), GiftCodeCatalog.events(GiftCodeCatalog.value(stringArray, map, "forbidden_events")), GiftCodeCatalog.longValue(stringArray, map, "starts_at_epoch_millis", 0L), GiftCodeCatalog.longValue(stringArray, map, "expires_at_epoch_millis", -1L), GiftCodeCatalog.integer(stringArray, map, "money", 0), GiftCodeCatalog.integer(stringArray, map, "badges", 0), GiftCodeCatalog.rewards(GiftCodeCatalog.value(stringArray, map, "bag_items")), GiftCodeCatalog.rewards(GiftCodeCatalog.value(stringArray, map, "materials")), GiftCodeCatalog.rewards(GiftCodeCatalog.value(stringArray, map, "special_rewards")), GiftCodeCatalog.ids(GiftCodeCatalog.value(stringArray, map, "progression_badges")), GiftCodeCatalog.value(stringArray, map, "description")));
                }
            }
            finally {
                if (object != null) {
                    ((BufferedReader)object).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load Giftcode catalog", iOException);
        }
        object = new GiftCodeCatalog(arrayList);
        GiftCodeCatalog.require(properties, "record_count", String.valueOf(arrayList.size()));
        GiftCodeCatalog.require(properties, "active_count", String.valueOf(((GiftCodeCatalog)object).activeCount()));
        return object;
    }

    private static void validate(Definition definition) {
        if (!definition.code.matches("[A-Z0-9_-]{4,32}")) {
            throw new IllegalArgumentException("Invalid Giftcode identity: " + definition.code);
        }
        if (definition.minTask < 0 || definition.maxTask >= 0 && definition.maxTask < definition.minTask || definition.minBadges < 0 || definition.minBadges > 17 || definition.startsAtEpochMillis < 0L || definition.expiresAtEpochMillis >= 0L && definition.expiresAtEpochMillis < definition.startsAtEpochMillis || definition.money < 0 || definition.badges < 0 || definition.description.isBlank()) {
            throw new IllegalArgumentException("Invalid Giftcode condition/reward: " + definition.code);
        }
        GiftCodeCatalog.validateEvents(definition.requiredEvents, definition.code, "required");
        GiftCodeCatalog.validateEvents(definition.forbiddenEvents, definition.code, "forbidden");
        HashSet<EventRef> hashSet = new HashSet<EventRef>(definition.requiredEvents);
        hashSet.retainAll(definition.forbiddenEvents);
        if (!hashSet.isEmpty()) {
            throw new IllegalArgumentException("Giftcode event cannot be both required and forbidden: " + definition.code + " " + String.valueOf(hashSet));
        }
        GiftCodeCatalog.validateRewards(definition.bagItems, UnifiedItemInventoryKind.BAG, definition.code);
        GiftCodeCatalog.validateRewards(definition.materials, UnifiedItemInventoryKind.MATERIAL, definition.code);
        GiftCodeCatalog.validateRewards(definition.specialRewards, UnifiedItemInventoryKind.SPECIAL, definition.code);
        HashSet<Integer> hashSet2 = new HashSet<Integer>();
        for (int n : definition.progressionBadges) {
            if (n >= 0 && n < 17 && hashSet2.add(n)) continue;
            throw new IllegalArgumentException("Invalid/duplicate progression badge in Giftcode " + definition.code + ": " + n);
        }
        if (definition.money == 0 && definition.badges == 0 && definition.bagItems.isEmpty() && definition.materials.isEmpty() && definition.specialRewards.isEmpty() && definition.progressionBadges.isEmpty()) {
            throw new IllegalArgumentException("Giftcode has no reward: " + definition.code);
        }
    }

    private static void validateEvents(List<EventRef> list, String string, String string2) {
        HashSet<EventRef> hashSet = new HashSet<EventRef>();
        for (EventRef eventRef : list) {
            if (eventRef.sceneId >= 0 && eventRef.roomIndex >= 0 && eventRef.groupIndex >= 0 && hashSet.add(eventRef)) continue;
            throw new IllegalArgumentException("Invalid/duplicate " + string2 + " event in Giftcode " + string + ": " + String.valueOf(eventRef));
        }
    }

    private static void validateRewards(List<RewardEntry> list, UnifiedItemInventoryKind unifiedItemInventoryKind, String string) {
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (RewardEntry rewardEntry : list) {
            boolean bl;
            boolean bl2 = bl = unifiedItemInventoryKind == UnifiedItemInventoryKind.SPECIAL && V4EggCatalog.isV4Egg(rewardEntry.id);
            if (rewardEntry.id >= 0 && rewardEntry.quantity > 0 && hashSet.add(rewardEntry.id) && (bl || UnifiedItemCatalog.instance().byRuntime(unifiedItemInventoryKind, rewardEntry.id) != null)) continue;
            throw new IllegalArgumentException("Invalid " + String.valueOf((Object)unifiedItemInventoryKind) + " reward in Giftcode " + string + ": " + rewardEntry.id + "x" + rewardEntry.quantity);
        }
    }

    private static List<RewardEntry> rewards(String string) {
        if (string == null || string.isBlank()) {
            return List.of();
        }
        ArrayList<RewardEntry> arrayList = new ArrayList<RewardEntry>();
        for (String string2 : string.split("\\|")) {
            String[] stringArray = string2.trim().split(":", -1);
            if (stringArray.length != 2) {
                throw new IllegalArgumentException("Invalid Giftcode reward token: " + string2);
            }
            arrayList.add(new RewardEntry(Integer.parseInt(stringArray[0]), Integer.parseInt(stringArray[1])));
        }
        return Collections.unmodifiableList(arrayList);
    }

    private static List<Integer> ids(String string) {
        if (string == null || string.isBlank()) {
            return List.of();
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (String string2 : string.split("\\|")) {
            arrayList.add(Integer.parseInt(string2.trim()));
        }
        return Collections.unmodifiableList(arrayList);
    }

    private static List<EventRef> events(String string) {
        if (string == null || string.isBlank()) {
            return List.of();
        }
        ArrayList<EventRef> arrayList = new ArrayList<EventRef>();
        for (String string2 : string.split("\\|")) {
            String[] stringArray = string2.trim().split(":", -1);
            if (stringArray.length != 3) {
                throw new IllegalArgumentException("Invalid Giftcode event token: " + string2);
            }
            arrayList.add(new EventRef(Integer.parseInt(stringArray[0]), Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2])));
        }
        return Collections.unmodifiableList(arrayList);
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = GiftCodeCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load Giftcode manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(GiftCodeCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = GiftCodeCatalog.class.getResourceAsStream(ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing Giftcode resource: " + string);
        }
        return inputStream;
    }

    private static Map<String, Integer> header(String string) {
        if (string == null) {
            throw new IllegalStateException("Missing Giftcode TSV header");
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
        return n == null || n >= stringArray.length ? "" : stringArray[n].trim();
    }

    private static int integer(String[] stringArray, Map<String, Integer> map, String string, int n) {
        String string2 = GiftCodeCatalog.value(stringArray, map, string);
        return string2.isEmpty() ? n : Integer.parseInt(string2);
    }

    private static long longValue(String[] stringArray, Map<String, Integer> map, String string, long l) {
        String string2 = GiftCodeCatalog.value(stringArray, map, string);
        return string2.isEmpty() ? l : Long.parseLong(string2);
    }

    private static void require(Properties properties, String string, String string2) {
        String string3 = properties.getProperty(string, "");
        if (!string2.equals(string3)) {
            throw new IllegalStateException("Giftcode manifest " + string + " expected " + string2 + " but got " + string3);
        }
    }

    static final class Definition {
        final String code;
        final boolean active;
        final int minTask;
        final int maxTask;
        final int minBadges;
        final List<EventRef> requiredEvents;
        final List<EventRef> forbiddenEvents;
        final long startsAtEpochMillis;
        final long expiresAtEpochMillis;
        final int money;
        final int badges;
        final List<RewardEntry> bagItems;
        final List<RewardEntry> materials;
        final List<RewardEntry> specialRewards;
        final List<Integer> progressionBadges;
        final String description;

        Definition(String string, boolean bl, int n, int n2, int n3, List<EventRef> list, List<EventRef> list2, long l, long l2, int n4, int n5, List<RewardEntry> list3, List<RewardEntry> list4, List<RewardEntry> list5, List<Integer> list6, String string2) {
            this.code = GiftCodeCatalog.normalize(string);
            this.active = bl;
            this.minTask = n;
            this.maxTask = n2;
            this.minBadges = n3;
            this.requiredEvents = List.copyOf(list);
            this.forbiddenEvents = List.copyOf(list2);
            this.startsAtEpochMillis = l;
            this.expiresAtEpochMillis = l2;
            this.money = n4;
            this.badges = n5;
            this.bagItems = List.copyOf(list3);
            this.materials = List.copyOf(list4);
            this.specialRewards = List.copyOf(list5);
            this.progressionBadges = List.copyOf(list6);
            this.description = string2 == null ? "" : string2.trim();
        }

        Definition(String string, boolean bl, int n, int n2, int n3, List<EventRef> list, List<EventRef> list2, long l, long l2, int n4, int n5, List<RewardEntry> list3, List<RewardEntry> list4, List<RewardEntry> list5, String string2) {
            this(string, bl, n, n2, n3, list, list2, l, l2, n4, n5, list3, list4, list5, List.of(), string2);
        }

        Definition(String string, boolean bl, int n, int n2, int n3, long l, long l2, int n4, int n5, List<RewardEntry> list, List<RewardEntry> list2, List<RewardEntry> list3, String string2) {
            this(string, bl, n, n2, n3, List.of(), List.of(), l, l2, n4, n5, list, list2, list3, List.of(), string2);
        }
    }

    static final class EventRef {
        final int sceneId;
        final int roomIndex;
        final int groupIndex;

        EventRef(int n, int n2, int n3) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.groupIndex = n3;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof EventRef)) {
                return false;
            }
            EventRef eventRef = (EventRef)object;
            return this.sceneId == eventRef.sceneId && this.roomIndex == eventRef.roomIndex && this.groupIndex == eventRef.groupIndex;
        }

        public int hashCode() {
            return Objects.hash(this.sceneId, this.roomIndex, this.groupIndex);
        }

        public String toString() {
            return this.sceneId + ":" + this.roomIndex + ":" + this.groupIndex;
        }
    }

    static final class RewardEntry {
        final int id;
        final int quantity;

        RewardEntry(int n, int n2) {
            this.id = n;
            this.quantity = n2;
        }
    }
}

