/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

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
import vqsv.fashion.FashionDrawStream;
import vqsv.fashion.FashionEconomyEntry;
import vqsv.fashion.FashionEconomyTier;
import vqsv.fashion.SourceFashionCatalog;
import vqsv.fashion.SourceFashionRecord;

public final class FashionEconomyCatalog {
    public static final String PROFILE_VERSION = "unified-fashion-economy-v1";
    public static final String POOL_VERSION = "FASH-POOL-SOURCE-V1";
    public static final String BAG_KEY = "FASH-BAG-SOURCE-V1";
    public static final String FRAGMENT_KEY = "FASH-FRAGMENT-V1";
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/fashion/unified-fashion-economy-v1/";
    public static final int BAG_PRICE = 500;
    public static final int BAG_CAPACITY = 99;
    public static final int FRAGMENT_CAPACITY = 999999;
    public static final int TIER_COUNT = 4;
    public static final int COLLECTIBLE_COUNT = 35;
    public static final int TOTAL_PROBABILITY_BPS = 10000;
    private static final String GENERATED_PROVENANCE = "generated_unified_design";
    private static final FashionEconomyCatalog INSTANCE = FashionEconomyCatalog.load();
    private final List<FashionEconomyTier> tiers;
    private final List<FashionEconomyEntry> entries;
    private final Map<String, FashionEconomyEntry> byStableKey;
    private final Map<String, List<FashionEconomyEntry>> entriesByTier;
    private final Properties manifest;

    private FashionEconomyCatalog(List<FashionEconomyTier> list, List<FashionEconomyEntry> list2, Map<String, FashionEconomyEntry> map, Map<String, List<FashionEconomyEntry>> map2, Properties properties) {
        this.tiers = Collections.unmodifiableList(new ArrayList<FashionEconomyTier>(list));
        this.entries = Collections.unmodifiableList(new ArrayList<FashionEconomyEntry>(list2));
        this.byStableKey = Collections.unmodifiableMap(new LinkedHashMap<String, FashionEconomyEntry>(map));
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Map.Entry<String, List<FashionEconomyEntry>> entry : map2.entrySet()) {
            linkedHashMap.put(entry.getKey(), Collections.unmodifiableList(new ArrayList(entry.getValue())));
        }
        this.entriesByTier = Collections.unmodifiableMap(linkedHashMap);
        this.manifest = properties;
    }

    public static FashionEconomyCatalog instance() {
        return INSTANCE;
    }

    public List<FashionEconomyTier> tiers() {
        return this.tiers;
    }

    public List<FashionEconomyEntry> entries() {
        return this.entries;
    }

    public FashionEconomyEntry byStableKey(String string) {
        return string == null ? null : this.byStableKey.get(string);
    }

    public String bundleSha256() {
        return this.manifest.getProperty("bundle_sha256");
    }

    public DrawPreview preview(long l, long l2) {
        if (l2 < 0L) {
            throw new IllegalArgumentException("Negative fashion draw index.");
        }
        int n = FashionDrawStream.bounded(POOL_VERSION, l, l2, "tier", 10000);
        FashionEconomyTier fashionEconomyTier = null;
        int n2 = 0;
        for (FashionEconomyTier fashionEconomyTier2 : this.tiers) {
            if (n >= (n2 += fashionEconomyTier2.probabilityBps)) continue;
            fashionEconomyTier = fashionEconomyTier2;
            break;
        }
        if (fashionEconomyTier == null) {
            throw new IllegalStateException("Fashion tier probability coverage failed.");
        }
        List<FashionEconomyEntry> list = this.entriesByTier.get(fashionEconomyTier.code);
        int n3 = FashionDrawStream.bounded(POOL_VERSION, l, l2, "within-tier:" + fashionEconomyTier.code, list.size());
        return new DrawPreview(l2, n, n3, fashionEconomyTier, (FashionEconomyEntry)list.get(n3));
    }

    /*
     * WARNING - void declaration
     */
    private static FashionEconomyCatalog load() {
        void var8_18;
        Object object2;
        Object object3;
        Object object4;
        Object object5;
        Properties properties = FashionEconomyCatalog.properties("manifest.properties");
        FashionEconomyCatalog.require(properties, "schema_version", "1.0.0");
        FashionEconomyCatalog.require(properties, "profile_version", PROFILE_VERSION);
        FashionEconomyCatalog.require(properties, "pool_version", POOL_VERSION);
        FashionEconomyCatalog.require(properties, "exporter_version", "fashion-economy-export-v1");
        FashionEconomyCatalog.require(properties, "bag_key", BAG_KEY);
        FashionEconomyCatalog.require(properties, "fragment_key", FRAGMENT_KEY);
        FashionEconomyCatalog.require(properties, "bag_price", String.valueOf(500));
        FashionEconomyCatalog.require(properties, "bag_capacity", String.valueOf(99));
        FashionEconomyCatalog.require(properties, "fragment_capacity", String.valueOf(999999));
        FashionEconomyCatalog.require(properties, "tier_count", String.valueOf(4));
        FashionEconomyCatalog.require(properties, "collectible_count", String.valueOf(35));
        FashionEconomyCatalog.require(properties, "total_probability_bps", String.valueOf(10000));
        ArrayList<FashionEconomyTier> arrayList = new ArrayList<FashionEconomyTier>();
        LinkedHashMap<String, FashionEconomyTier> linkedHashMap = new LinkedHashMap<String, FashionEconomyTier>();
        int n = 0;
        try {
            object5 = FashionEconomyCatalog.reader("tiers.tsv");
            try {
                object4 = Header.read((BufferedReader)object5);
                while ((object3 = ((BufferedReader)object5).readLine()) != null) {
                    if (((String)object3).isEmpty()) continue;
                    object2 = ((String)object3).split("\\t", -1);
                    FashionEconomyTier object6 = new FashionEconomyTier(((Header)object4).text((String[])object2, "tier_code"), ((Header)object4).text((String[])object2, "tier_label"), ((Header)object4).integer((String[])object2, "probability_bps"), ((Header)object4).integer((String[])object2, "duplicate_fragments"), ((Header)object4).integer((String[])object2, "exchange_fragments"), ((Header)object4).integer((String[])object2, "equivalent_duplicates"), ((Header)object4).text((String[])object2, "provenance"));
                    if (object6.code.isEmpty() || object6.label.isEmpty() || object6.probabilityBps <= 0 || object6.duplicateFragments <= 0 || object6.exchangeFragments != object6.duplicateFragments * object6.equivalentDuplicates || !GENERATED_PROVENANCE.equals(object6.provenance) || linkedHashMap.put(object6.code, object6) != null) {
                        throw new IllegalStateException("Invalid fashion economy tier " + object6.code);
                    }
                    n += object6.probabilityBps;
                    arrayList.add(object6);
                }
            }
            finally {
                if (object5 != null) {
                    ((BufferedReader)object5).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load fashion economy tiers.", iOException);
        }
        if (arrayList.size() != 4 || n != 10000) {
            throw new IllegalStateException("Fashion economy tier count mismatch.");
        }
        object5 = new ArrayList();
        object4 = new LinkedHashMap();
        object3 = new LinkedHashMap();
        for (FashionEconomyTier i : arrayList) {
            object3.put(i.code, new ArrayList());
        }
        try {
            object2 = FashionEconomyCatalog.reader("pool.tsv");
            try {
                String string;
                Header header = Header.read((BufferedReader)object2);
                while ((string = object2.readLine()) != null) {
                    if (string.isEmpty()) continue;
                    String[] stringArray = string.split("\\t", -1);
                    String string2 = header.text(stringArray, "stable_key");
                    FashionEconomyTier fashionEconomyTier = (FashionEconomyTier)linkedHashMap.get(header.text(stringArray, "tier_code"));
                    SourceFashionRecord sourceFashionRecord = SourceFashionCatalog.instance().byStableKey(string2);
                    FashionEconomyEntry fashionEconomyEntry = new FashionEconomyEntry(string2, fashionEconomyTier, header.integer(stringArray, "selection_weight"), header.text(stringArray, "provenance"), sourceFashionRecord);
                    if (fashionEconomyTier == null || sourceFashionRecord == null || !sourceFashionRecord.collectible || "FASH-BASE-NEIL".equals(string2) || fashionEconomyEntry.selectionWeight != 1 || !GENERATED_PROVENANCE.equals(fashionEconomyEntry.provenance) || object4.put(string2, fashionEconomyEntry) != null) {
                        throw new IllegalStateException("Invalid fashion economy pool entry " + string2);
                    }
                    object5.add(fashionEconomyEntry);
                    ((List)object3.get(fashionEconomyTier.code)).add(fashionEconomyEntry);
                }
            }
            finally {
                if (object2 != null) {
                    object2.close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load fashion economy pool.", iOException);
        }
        object2 = new int[]{13, 10, 8, 4};
        boolean bl = false;
        while (var8_18 < arrayList.size()) {
            if (((List)object3.get(((FashionEconomyTier)arrayList.get((int)var8_18)).code)).size() != object2[var8_18]) {
                throw new IllegalStateException("Fashion economy tier allocation mismatch.");
            }
            ++var8_18;
        }
        if (object5.size() != 35) {
            throw new IllegalStateException("Fashion economy pool count mismatch.");
        }
        return new FashionEconomyCatalog(arrayList, (List<FashionEconomyEntry>)object5, (Map<String, FashionEconomyEntry>)object4, (Map<String, List<FashionEconomyEntry>>)object3, properties);
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = FashionEconomyCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load fashion economy manifest.", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(FashionEconomyCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = FashionEconomyCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing fashion economy resource " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("Fashion economy manifest mismatch for " + string);
        }
    }

    public static final class DrawPreview {
        public final long drawIndex;
        public final int tierRoll;
        public final int entryIndex;
        public final FashionEconomyTier tier;
        public final FashionEconomyEntry entry;

        private DrawPreview(long l, int n, int n2, FashionEconomyTier fashionEconomyTier, FashionEconomyEntry fashionEconomyEntry) {
            this.drawIndex = l;
            this.tierRoll = n;
            this.entryIndex = n2;
            this.tier = fashionEconomyTier;
            this.entry = fashionEconomyEntry;
        }
    }

    private static final class Header {
        private final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        private Header() {
        }

        static Header read(BufferedReader bufferedReader) throws IOException {
            String string = bufferedReader.readLine();
            if (string == null) {
                throw new IllegalStateException("Empty fashion economy table.");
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
                throw new IllegalStateException("Missing fashion economy column " + string);
            }
            return stringArray[n];
        }

        int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
    }
}

