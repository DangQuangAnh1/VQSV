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
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class UnifiedBadgeCatalog {
    public static final String PROFILE_VERSION = "unified-badge-v4";
    private static final String ROOT = "/vqsv/data/unified/badges/unified-badge-v4/";
    private static final UnifiedBadgeCatalog INSTANCE = UnifiedBadgeCatalog.load();
    private final List<Record> records;
    private final Map<Integer, Record> byRuntimeId;
    private final Map<String, Record> byStableKey;

    private UnifiedBadgeCatalog(List<Record> list) {
        ArrayList<Record> arrayList = new ArrayList<Record>(list);
        arrayList.sort(Comparator.comparingInt(record -> record.runtimeId));
        LinkedHashMap<Integer, Record> linkedHashMap = new LinkedHashMap<Integer, Record>();
        LinkedHashMap<String, Record> linkedHashMap2 = new LinkedHashMap<String, Record>();
        for (Record record2 : arrayList) {
            if (record2.runtimeId >= 8 && record2.runtimeId < 17 && !record2.stableKey.isBlank() && !record2.name.isBlank() && !record2.description.isBlank() && !record2.assetResource.isBlank() && linkedHashMap.put(record2.runtimeId, record2) == null && linkedHashMap2.put(record2.stableKey, record2) == null) continue;
            throw new IllegalArgumentException("Invalid/duplicate unified badge: " + record2.stableKey);
        }
        this.records = Collections.unmodifiableList(arrayList);
        this.byRuntimeId = Collections.unmodifiableMap(linkedHashMap);
        this.byStableKey = Collections.unmodifiableMap(linkedHashMap2);
    }

    public static UnifiedBadgeCatalog instance() {
        return INSTANCE;
    }

    public Record byRuntimeId(int n) {
        return this.byRuntimeId.get(n);
    }

    public Record byStableKey(String string) {
        return this.byStableKey.get(string);
    }

    public int size() {
        return this.byRuntimeId.size();
    }

    public List<Record> records() {
        return this.records;
    }

    private static UnifiedBadgeCatalog load() {
        Properties properties = UnifiedBadgeCatalog.properties("manifest.properties");
        UnifiedBadgeCatalog.require(properties, "profile_version", PROFILE_VERSION);
        UnifiedBadgeCatalog.require(properties, "provenance", "unified_design");
        UnifiedBadgeCatalog.require(properties, "snapshot_sha256", "80fc0d2de1b64bedccf77bbeeebff6ea99102d64f62a5bd097dc17f946395043");
        ArrayList<Record> arrayList = new ArrayList<Record>();
        try (BufferedReader bufferedReader = UnifiedBadgeCatalog.reader("catalog.tsv");){
            String string;
            String string2 = bufferedReader.readLine();
            if (!"stable_key\truntime_id\thidden_until_owned\tenhanceable\tname\tdescription\tasset_resource".equals(string2)) {
                throw new IllegalStateException("Unexpected unified badge TSV header");
            }
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isBlank()) continue;
                String[] stringArray = string.split("\\t", -1);
                if (stringArray.length != 7) {
                    throw new IllegalStateException("Invalid unified badge row: " + string);
                }
                arrayList.add(new Record(stringArray[0].trim(), Integer.parseInt(stringArray[1].trim()), UnifiedBadgeCatalog.integerBoolean(stringArray[2]), UnifiedBadgeCatalog.integerBoolean(stringArray[3]), stringArray[4].trim(), stringArray[5].trim(), stringArray[6].trim()));
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified badge catalog", iOException);
        }
        UnifiedBadgeCatalog.require(properties, "record_count", String.valueOf(arrayList.size()));
        return new UnifiedBadgeCatalog(arrayList);
    }

    private static boolean integerBoolean(String string) {
        if ("1".equals(string.trim())) {
            return true;
        }
        if ("0".equals(string.trim())) {
            return false;
        }
        throw new IllegalArgumentException("Expected 0/1 boolean but got: " + string);
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = UnifiedBadgeCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load unified badge manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(UnifiedBadgeCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedBadgeCatalog.class.getResourceAsStream(ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified badge resource: " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        String string3 = properties.getProperty(string, "");
        if (!string2.equals(string3)) {
            throw new IllegalStateException("Unified badge manifest " + string + " expected " + string2 + " but got " + string3);
        }
    }

    public static final class Record {
        public final String stableKey;
        public final int runtimeId;
        public final boolean hiddenUntilOwned;
        public final boolean enhanceable;
        public final String name;
        public final String description;
        public final String assetResource;

        private Record(String string, int n, boolean bl, boolean bl2, String string2, String string3, String string4) {
            this.stableKey = string;
            this.runtimeId = n;
            this.hiddenUntilOwned = bl;
            this.enhanceable = bl2;
            this.name = string2;
            this.description = string3;
            this.assetResource = string4;
        }
    }
}

