/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class UnifiedWorldAcquisitionCatalog {
    private static final String ROOT = "/vqsv/data/unified/world-acquisition/unified-world-acquisition-v1/";
    private static final UnifiedWorldAcquisitionCatalog INSTANCE = UnifiedWorldAcquisitionCatalog.load();
    private final Map<Long, List<EncounterEntry>> encounters;
    private final Map<Integer, AcquisitionRoute> routes;
    private final List<Integer> commonEggSpecies;
    private final List<Integer> divineEggSpecies;
    private final Map<Integer, List<Integer>> eggSpeciesByQualityTier;
    private final int[] eggTierRatesBasisPoints;
    private final Properties manifest;

    private UnifiedWorldAcquisitionCatalog(Map<Long, List<EncounterEntry>> map, Map<Integer, AcquisitionRoute> map2, List<Integer> list, List<Integer> list2, Map<Integer, List<Integer>> map3, int[] nArray, Properties properties) {
        this.encounters = UnifiedWorldAcquisitionCatalog.freeze(map);
        this.routes = Collections.unmodifiableMap(new LinkedHashMap<Integer, AcquisitionRoute>(map2));
        this.commonEggSpecies = Collections.unmodifiableList(new ArrayList<Integer>(list));
        this.divineEggSpecies = Collections.unmodifiableList(new ArrayList<Integer>(list2));
        this.eggSpeciesByQualityTier = UnifiedWorldAcquisitionCatalog.freeze(map3);
        this.eggTierRatesBasisPoints = (int[])nArray.clone();
        this.manifest = properties;
    }

    public static UnifiedWorldAcquisitionCatalog instance() {
        return INSTANCE;
    }

    public List<EncounterEntry> entriesFor(int n, int n2, int n3) {
        List<EncounterEntry> list = this.encounters.getOrDefault(UnifiedWorldAcquisitionCatalog.roomKey(n, n2), Collections.emptyList());
        if (list.isEmpty()) {
            return list;
        }
        ArrayList<EncounterEntry> arrayList = new ArrayList<EncounterEntry>();
        for (EncounterEntry encounterEntry : list) {
            if (encounterEntry.terrainId != n3) continue;
            arrayList.add(encounterEntry);
        }
        return arrayList;
    }

    public List<EncounterEntry> encounterEntries() {
        ArrayList<EncounterEntry> arrayList = new ArrayList<EncounterEntry>();
        for (List<EncounterEntry> list : this.encounters.values()) {
            arrayList.addAll(list);
        }
        return Collections.unmodifiableList(arrayList);
    }

    public AcquisitionRoute route(int n) {
        return this.routes.get(n);
    }

    public List<AcquisitionRoute> routes() {
        return Collections.unmodifiableList(new ArrayList<AcquisitionRoute>(this.routes.values()));
    }

    public List<Integer> commonEggSpecies() {
        return this.commonEggSpecies;
    }

    public List<Integer> divineEggSpecies() {
        return this.divineEggSpecies;
    }

    public List<Integer> eggSpeciesForQualityTier(int n) {
        return this.eggSpeciesByQualityTier.getOrDefault(n, Collections.emptyList());
    }

    public int eggTierRateBasisPoints(int n) {
        if (n < 1 || n > 5) {
            throw new IllegalArgumentException("Egg quality tier must be in [1,5]");
        }
        return this.eggTierRatesBasisPoints[n];
    }

    public int eggRollBound(boolean bl) {
        return bl ? 10000 : 10000 - this.eggTierRatesBasisPoints[5];
    }

    public int eggQualityTierForRoll(int n, boolean bl) {
        int n2 = this.eggRollBound(bl);
        if (n < 0 || n >= n2) {
            throw new IllegalArgumentException("Egg tier roll must be in [0," + (n2 - 1) + "]");
        }
        int n3 = 0;
        for (int i = 5; i >= 1; --i) {
            if (i == 5 && !bl || n >= (n3 += this.eggTierRatesBasisPoints[i])) continue;
            return i;
        }
        throw new IllegalStateException("Egg tier rates do not cover their roll bound");
    }

    public String contractSha256() {
        return this.manifest.getProperty("contract_sha256");
    }

    public int qualityForRoll(int n, int n2) {
        if (n2 < 0 || n2 >= 100) {
            throw new IllegalArgumentException("Wild quality roll must be in [0,99]");
        }
        if (n <= 11) {
            return n2 < 85 ? 1 : 2;
        }
        if (n <= 20) {
            return n2 < 65 ? 1 : (n2 < 95 ? 2 : 3);
        }
        if (n <= 40) {
            return n2 < 45 ? 1 : (n2 < 80 ? 2 : 3);
        }
        if (n <= 46) {
            return n2 < 25 ? 1 : (n2 < 60 ? 2 : (n2 < 90 ? 3 : 4));
        }
        return n2 < 15 ? 1 : (n2 < 45 ? 2 : (n2 < 80 ? 3 : 4));
    }

    private static UnifiedWorldAcquisitionCatalog load() {
        byte[] byArray = UnifiedWorldAcquisitionCatalog.resourceBytes("encounters.tsv");
        byte[] byArray2 = UnifiedWorldAcquisitionCatalog.resourceBytes("acquisition-routes.tsv");
        byte[] byArray3 = UnifiedWorldAcquisitionCatalog.resourceBytes("egg-pools.tsv");
        Properties properties = UnifiedWorldAcquisitionCatalog.properties("manifest.properties");
        UnifiedWorldAcquisitionCatalog.require(properties, "catalog_version", "unified-world-acquisition-v1");
        UnifiedWorldAcquisitionCatalog.require(properties, "schema_version", "1.0.0");
        UnifiedWorldAcquisitionCatalog.require(properties, "data_version", "unified-2026-07-28");
        UnifiedWorldAcquisitionCatalog.require(properties, "snapshot_sha256", "eccd58bb5e8d69553fd6ee290325deb1e7947af4179cc38594590f77e06e9a95");
        UnifiedWorldAcquisitionCatalog.require(properties, "pet_area_sha256", "2cf6b5feb37aef976c66e29e13ed35714302b1b1bc2edf094c3e2a5b99c05500");
        UnifiedWorldAcquisitionCatalog.require(properties, "total_species_count", "202");
        UnifiedWorldAcquisitionCatalog.require(properties, "rainbow_overlay_species_count", "49");
        UnifiedWorldAcquisitionCatalog.require(properties, "egg_species_count", "28");
        UnifiedWorldAcquisitionCatalog.require(properties, "rainbow_egg_species_count", "23");
        UnifiedWorldAcquisitionCatalog.require(properties, "rainbow_divine_egg_species_count", "7");
        UnifiedWorldAcquisitionCatalog.require(properties, "egg_tier_rates_basis_points", "1:6000,2:2700,3:1000,4:290,5:10");
        UnifiedWorldAcquisitionCatalog.require(properties, "vip_egg_rate_basis_points", "10");
        String string = UnifiedWorldAcquisitionCatalog.hex(UnifiedWorldAcquisitionCatalog.sha256(byArray, byArray2, byArray3));
        UnifiedWorldAcquisitionCatalog.require(properties, "contract_sha256", string);
        Map<Long, List<EncounterEntry>> map = UnifiedWorldAcquisitionCatalog.loadEncounters(byArray);
        Map<Integer, AcquisitionRoute> map2 = UnifiedWorldAcquisitionCatalog.loadRoutes(byArray2);
        int[] nArray = new int[]{0, 6000, 2700, 1000, 290, 10};
        EggPools eggPools = UnifiedWorldAcquisitionCatalog.loadEggs(byArray3, nArray);
        return new UnifiedWorldAcquisitionCatalog(map, map2, eggPools.common, eggPools.divine, eggPools.byQualityTier, nArray, properties);
    }

    private static Map<Long, List<EncounterEntry>> loadEncounters(byte[] byArray) {
        LinkedHashMap<Long, List<EncounterEntry>> linkedHashMap = new LinkedHashMap<Long, List<EncounterEntry>>();
        LinkedHashSet<Integer> linkedHashSet = new LinkedHashSet<Integer>();
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        try (BufferedReader bufferedReader = UnifiedWorldAcquisitionCatalog.reader(byArray);){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                String[] stringArray = string.split("\\t", -1);
                EncounterEntry encounterEntry = new EncounterEntry(header.integer(stringArray, "scene_id"), header.integer(stringArray, "room_index"), header.text(stringArray, "room_name"), header.integer(stringArray, "terrain_id"), header.text(stringArray, "pet_key"), header.integer(stringArray, "runtime_species_id"), header.text(stringArray, "family_root"), header.integer(stringArray, "evolution_stage"), header.integer(stringArray, "species_quality_tier"), header.integer(stringArray, "min_level"), header.integer(stringArray, "max_level"), header.integer(stringArray, "weight"), header.integer(stringArray, "min_nature"), header.integer(stringArray, "max_nature"), header.text(stringArray, "source_reference"), header.text(stringArray, "provenance"));
                UnifiedWorldAcquisitionCatalog.validateEncounter(encounterEntry);
                if (!linkedHashSet.add(encounterEntry.runtimeSpeciesId)) {
                    throw new IllegalStateException("C\u1ea7u V\u1ed3ng habitat species appears more than once " + encounterEntry.petKey);
                }
                Integer n = hashMap.putIfAbsent(encounterEntry.familyRoot, encounterEntry.sceneId);
                if (n != null && n != encounterEntry.sceneId) {
                    throw new IllegalStateException("C\u1ea7u V\u1ed3ng family crosses progression regions " + encounterEntry.familyRoot);
                }
                linkedHashMap.computeIfAbsent(UnifiedWorldAcquisitionCatalog.roomKey(encounterEntry.sceneId, encounterEntry.roomIndex), l -> new ArrayList()).add(encounterEntry);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified encounters", iOException);
        }
        if (linkedHashSet.size() != 49) {
            throw new IllegalStateException("Expected 49 C\u1ea7u V\u1ed3ng habitat forms, got " + linkedHashSet.size());
        }
        return linkedHashMap;
    }

    private static Map<Integer, AcquisitionRoute> loadRoutes(byte[] byArray) {
        LinkedHashMap<Integer, AcquisitionRoute> linkedHashMap = new LinkedHashMap<Integer, AcquisitionRoute>();
        try (BufferedReader bufferedReader = UnifiedWorldAcquisitionCatalog.reader(byArray);){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                String[] stringArray = string.split("\\t", -1);
                AcquisitionRoute acquisitionRoute = new AcquisitionRoute(header.integer(stringArray, "runtime_species_id"), header.text(stringArray, "pet_key"), header.text(stringArray, "name"), header.text(stringArray, "family_root"), header.text(stringArray, "direct_route"), header.text(stringArray, "collection_route"), header.text(stringArray, "coverage_via"), header.text(stringArray, "route_reference"), header.text(stringArray, "provenance"));
                UnifiedWorldAcquisitionCatalog.validateStableId(acquisitionRoute.runtimeSpeciesId, acquisitionRoute.petKey);
                if (!acquisitionRoute.collectionRoute.isEmpty() && !acquisitionRoute.coverageVia.isEmpty() && !acquisitionRoute.routeReference.isEmpty() && !acquisitionRoute.provenance.isEmpty() && linkedHashMap.put(acquisitionRoute.runtimeSpeciesId, acquisitionRoute) == null) continue;
                throw new IllegalStateException("Invalid acquisition route " + acquisitionRoute.petKey);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified acquisition routes", iOException);
        }
        if (linkedHashMap.size() != 202) {
            throw new IllegalStateException("Expected 202 acquisition routes, got " + linkedHashMap.size());
        }
        for (int i = 0; i < 202; ++i) {
            if (linkedHashMap.containsKey(i)) continue;
            throw new IllegalStateException("Missing acquisition route for runtime species " + i);
        }
        return linkedHashMap;
    }

    private static EggPools loadEggs(byte[] byArray, int[] nArray) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        LinkedHashMap<Integer, List<Integer>> linkedHashMap = new LinkedHashMap<Integer, List<Integer>>();
        LinkedHashSet<Integer> linkedHashSet = new LinkedHashSet<Integer>();
        try (BufferedReader bufferedReader = UnifiedWorldAcquisitionCatalog.reader(byArray);){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                String[] stringArray = string.split("\\t", -1);
                String string2 = header.text(stringArray, "pool");
                String string3 = header.text(stringArray, "pet_key");
                int n2 = header.integer(stringArray, "runtime_species_id");
                int n3 = header.integer(stringArray, "quality_tier");
                int n4 = header.integer(stringArray, "tier_rate_basis_points");
                int n5 = header.integer(stringArray, "weight");
                int n6 = header.integer(stringArray, "five_star");
                UnifiedWorldAcquisitionCatalog.validateStableId(n2, string3);
                if (n3 < 1 || n3 > 5 || n4 != nArray[n3] || n5 != 1 || !linkedHashSet.add(n2) || !"unified_design".equals(header.text(stringArray, "provenance"))) {
                    throw new IllegalStateException("Invalid/duplicate egg row " + string3);
                }
                if ("COMMON".equals(string2) && n6 == 0 && n3 < 5) {
                    arrayList.add(n2);
                } else if ("DIVINE".equals(string2) && n6 == 1 && n3 == 5 && n2 >= 100) {
                    arrayList2.add(n2);
                } else {
                    throw new IllegalStateException("Invalid egg pool row " + string3);
                }
                linkedHashMap.computeIfAbsent(n3, n -> new ArrayList()).add(n2);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified egg pools", iOException);
        }
        if (linkedHashSet.size() != 28 || arrayList.size() != 21 || arrayList2.size() != 7) {
            throw new IllegalStateException("Unified egg pool count mismatch");
        }
        int n7 = 0;
        for (int i = 1; i <= 5; ++i) {
            n7 += nArray[i];
            if (linkedHashMap.containsKey(i) && !((List)linkedHashMap.get(i)).isEmpty()) continue;
            throw new IllegalStateException("Empty unified egg tier " + i);
        }
        if (n7 != 10000) {
            throw new IllegalStateException("Unified egg tier rates must total 10000");
        }
        return new EggPools(arrayList, arrayList2, linkedHashMap);
    }

    private static void validateEncounter(EncounterEntry encounterEntry) {
        boolean bl;
        UnifiedWorldAcquisitionCatalog.validateStableId(encounterEntry.runtimeSpeciesId, encounterEntry.petKey);
        boolean bl2 = bl = ("CV-065".equals(encounterEntry.petKey) || "CV-067".equals(encounterEntry.petKey)) && encounterEntry.evolutionStage == 3;
        if (!encounterEntry.petKey.startsWith("CV-") || encounterEntry.evolutionStage < 1 || encounterEntry.evolutionStage > 2 && !bl || encounterEntry.speciesQualityTier >= 5 || encounterEntry.minLevel < 1 || encounterEntry.maxLevel < encounterEntry.minLevel || encounterEntry.weight <= 0 || encounterEntry.minNature < 1 || encounterEntry.maxNature < encounterEntry.minNature || !"unified_design".equals(encounterEntry.provenance)) {
            throw new IllegalStateException("Invalid unified habitat row " + encounterEntry.petKey);
        }
    }

    private static void validateStableId(int n, String string) {
        String string2;
        String string3 = string2 = n < 100 ? String.format("LH-%03d", n) : String.format("CV-%03d", n - 100);
        if (!string2.equals(string) || n < 0 || n >= 202) {
            throw new IllegalStateException("Unfrozen acquisition runtime ID " + string + "=" + n);
        }
    }

    private static long roomKey(int n, int n2) {
        return (long)n << 32 ^ (long)n2 & 0xFFFFFFFFL;
    }

    private static <K, V> Map<K, List<V>> freeze(Map<K, List<V>> map) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Map.Entry<K, List<V>> entry : map.entrySet()) {
            linkedHashMap.put(entry.getKey(), Collections.unmodifiableList(new ArrayList(entry.getValue())));
        }
        return Collections.unmodifiableMap(linkedHashMap);
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = UnifiedWorldAcquisitionCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load unified world manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static byte[] resourceBytes(String string) {
        try (InputStream inputStream = UnifiedWorldAcquisitionCatalog.resource(string);){
            byte[] byArray;
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();){
                int n;
                byte[] byArray2 = new byte[8192];
                while ((n = inputStream.read(byArray2)) >= 0) {
                    byteArrayOutputStream.write(byArray2, 0, n);
                }
                byArray = byteArrayOutputStream.toByteArray();
            }
            return byArray;
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified world resource " + string, iOException);
        }
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedWorldAcquisitionCatalog.class.getResourceAsStream(ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified world resource " + string);
        }
        return inputStream;
    }

    private static BufferedReader reader(byte[] byArray) {
        return new BufferedReader(new InputStreamReader((InputStream)new ByteArrayInputStream(byArray), StandardCharsets.UTF_8));
    }

    private static byte[] sha256(byte[] ... byArray) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            for (byte[] byArray2 : byArray) {
                messageDigest.update(byArray2);
            }
            return messageDigest.digest();
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 unavailable", noSuchAlgorithmException);
        }
    }

    private static String hex(byte[] byArray) {
        StringBuilder stringBuilder = new StringBuilder(byArray.length * 2);
        for (byte by : byArray) {
            stringBuilder.append(String.format("%02x", by & 0xFF));
        }
        return stringBuilder.toString();
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("Unified world manifest mismatch for " + string);
        }
    }

    public static final class EncounterEntry {
        public final int sceneId;
        public final int roomIndex;
        public final String roomName;
        public final int terrainId;
        public final String petKey;
        public final int runtimeSpeciesId;
        public final String familyRoot;
        public final int evolutionStage;
        public final int speciesQualityTier;
        public final int minLevel;
        public final int maxLevel;
        public final int weight;
        public final int minNature;
        public final int maxNature;
        public final String sourceReference;
        public final String provenance;

        private EncounterEntry(int n, int n2, String string, int n3, String string2, int n4, String string3, int n5, int n6, int n7, int n8, int n9, int n10, int n11, String string4, String string5) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.roomName = string;
            this.terrainId = n3;
            this.petKey = string2;
            this.runtimeSpeciesId = n4;
            this.familyRoot = string3;
            this.evolutionStage = n5;
            this.speciesQualityTier = n6;
            this.minLevel = n7;
            this.maxLevel = n8;
            this.weight = n9;
            this.minNature = n10;
            this.maxNature = n11;
            this.sourceReference = string4;
            this.provenance = string5;
        }
    }

    public static final class AcquisitionRoute {
        public final int runtimeSpeciesId;
        public final String petKey;
        public final String name;
        public final String familyRoot;
        public final String directRoute;
        public final String collectionRoute;
        public final String coverageVia;
        public final String routeReference;
        public final String provenance;

        private AcquisitionRoute(int n, String string, String string2, String string3, String string4, String string5, String string6, String string7, String string8) {
            this.runtimeSpeciesId = n;
            this.petKey = string;
            this.name = string2;
            this.familyRoot = string3;
            this.directRoute = string4;
            this.collectionRoute = string5;
            this.coverageVia = string6;
            this.routeReference = string7;
            this.provenance = string8;
        }
    }

    private static final class EggPools {
        private final List<Integer> common;
        private final List<Integer> divine;
        private final Map<Integer, List<Integer>> byQualityTier;

        private EggPools(List<Integer> list, List<Integer> list2, Map<Integer, List<Integer>> map) {
            this.common = list;
            this.divine = list2;
            this.byQualityTier = map;
        }
    }

    private static final class Header {
        private final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        private Header() {
        }

        static Header read(BufferedReader bufferedReader) throws IOException {
            String string = bufferedReader.readLine();
            if (string == null) {
                throw new IllegalStateException("Empty unified world resource");
            }
            Header header = new Header();
            String[] stringArray = string.split("\\t", -1);
            for (int i = 0; i < stringArray.length; ++i) {
                header.indexes.put(stringArray[i], i);
            }
            return header;
        }

        String text(String[] stringArray, String string) {
            Integer n = this.indexes.get(string);
            if (n == null || n >= stringArray.length) {
                throw new IllegalStateException("Missing unified world column " + string);
            }
            return stringArray[n];
        }

        int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
    }
}

