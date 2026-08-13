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
import vqsv.fashion.SourceFashionRecord;

public final class SourceFashionCatalog {
    public static final String PROFILE_VERSION = "source-fashion-v1";
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/fashion/source-fashion-v1/";
    public static final String BASE_NEIL_KEY = "FASH-BASE-NEIL";
    public static final int RECORD_COUNT = 36;
    public static final int COLLECTIBLE_COUNT = 35;
    public static final int LIET_HOA_COUNT = 15;
    public static final int CAU_VONG_COUNT = 20;
    private static final SourceFashionCatalog INSTANCE = SourceFashionCatalog.load();
    private final Map<String, SourceFashionRecord> byKey;
    private final List<SourceFashionRecord> records;
    private final Properties manifest;

    private SourceFashionCatalog(Map<String, SourceFashionRecord> map, Properties properties) {
        this.byKey = Collections.unmodifiableMap(new LinkedHashMap<String, SourceFashionRecord>(map));
        this.records = Collections.unmodifiableList(new ArrayList<SourceFashionRecord>(map.values()));
        this.manifest = properties;
    }

    public static SourceFashionCatalog instance() {
        return INSTANCE;
    }

    public SourceFashionRecord byStableKey(String string) {
        return string == null ? null : this.byKey.get(string);
    }

    public List<SourceFashionRecord> records() {
        return this.records;
    }

    public String catalogSha256() {
        return this.manifest.getProperty("catalog_sha256");
    }

    private static SourceFashionCatalog load() {
        Properties properties = SourceFashionCatalog.properties("manifest.properties");
        SourceFashionCatalog.require(properties, "schema_version", "1.0.0");
        SourceFashionCatalog.require(properties, "profile_version", PROFILE_VERSION);
        SourceFashionCatalog.require(properties, "exporter_version", "source-fashion-export-v1");
        SourceFashionCatalog.require(properties, "record_count", String.valueOf(36));
        SourceFashionCatalog.require(properties, "collectible_count", String.valueOf(35));
        SourceFashionCatalog.require(properties, "liet_hoa_count", String.valueOf(15));
        SourceFashionCatalog.require(properties, "cau_vong_count", String.valueOf(20));
        LinkedHashMap<String, SourceFashionRecord> linkedHashMap = new LinkedHashMap<String, SourceFashionRecord>();
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        try (BufferedReader bufferedReader = SourceFashionCatalog.reader("catalog.tsv");){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                SourceFashionRecord sourceFashionRecord = new SourceFashionRecord(string.split("\\t", -1), header);
                SourceFashionCatalog.validate(sourceFashionRecord);
                if (linkedHashMap.put(sourceFashionRecord.stableKey, sourceFashionRecord) != null) {
                    throw new IllegalStateException("Duplicate source fashion key " + sourceFashionRecord.stableKey);
                }
                if (sourceFashionRecord.collectible) {
                    ++n;
                }
                if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.LIET_HOA) {
                    ++n2;
                }
                if (sourceFashionRecord.sourceKind != SourceFashionRecord.SourceKind.CAU_VONG) continue;
                ++n3;
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load source fashion catalog", iOException);
        }
        if (linkedHashMap.size() != 36 || n != 35 || n2 != 15 || n3 != 20 || !linkedHashMap.containsKey(BASE_NEIL_KEY)) {
            throw new IllegalStateException("Source fashion catalog count contract mismatch.");
        }
        return new SourceFashionCatalog(linkedHashMap, properties);
    }

    private static void validate(SourceFashionRecord sourceFashionRecord) {
        if (!sourceFashionRecord.stableKey.startsWith("FASH-") || sourceFashionRecord.resourceId < 0 || sourceFashionRecord.animationBase < 0 || sourceFashionRecord.animationSpan <= 0 || !"decoded_source".equals(sourceFashionRecord.provenance) || sourceFashionRecord.pngSha256.length() != 64 || sourceFashionRecord.metadataSha256.length() != 64) {
            throw new IllegalStateException("Invalid source fashion " + sourceFashionRecord.stableKey);
        }
        if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.BASE) {
            if (!BASE_NEIL_KEY.equals(sourceFashionRecord.stableKey) || sourceFashionRecord.collectible || sourceFashionRecord.resourceId != 0) {
                throw new IllegalStateException("Invalid Neil fashion fallback.");
            }
            return;
        }
        if (!sourceFashionRecord.collectible || sourceFashionRecord.animationSpan != 6) {
            throw new IllegalStateException("Invalid collectible fashion " + sourceFashionRecord.stableKey);
        }
        if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.CAU_VONG && (sourceFashionRecord.packagedPng.isEmpty() || sourceFashionRecord.packagedMetadata.isEmpty() || !sourceFashionRecord.packagedPng.startsWith(RESOURCE_ROOT.substring(1)) || !sourceFashionRecord.packagedMetadata.startsWith(RESOURCE_ROOT.substring(1)))) {
            throw new IllegalStateException("Missing packaged Rainbow fashion " + sourceFashionRecord.stableKey);
        }
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = SourceFashionCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load source fashion manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(SourceFashionCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = SourceFashionCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing source fashion resource " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("Source fashion manifest mismatch for " + string);
        }
    }

    static final class Header {
        private final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        Header() {
        }

        static Header read(BufferedReader bufferedReader) throws IOException {
            String string = bufferedReader.readLine();
            if (string == null) {
                throw new IllegalStateException("Empty source fashion catalog");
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
                throw new IllegalStateException("Missing source fashion column " + string);
            }
            return stringArray[n];
        }

        int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
    }
}

