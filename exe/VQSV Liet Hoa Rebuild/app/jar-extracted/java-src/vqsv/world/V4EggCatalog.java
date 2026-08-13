/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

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
import vqsv.pet.data.UnifiedV4PetCatalog;

public final class V4EggCatalog {
    public static final int COMMON_ITEM_ID = 11;
    public static final int DIVINE_ITEM_ID = 12;
    public static final int COMMON_PRICE = 7000;
    public static final int DIVINE_PRICE = 150000;
    public static final int JONES_EGG_ICON_CELL = 55;
    private static final String ROOT = "/vqsv/data/unified/vqsv4-eggs/unified-v4-egg-v1/";
    private static final V4EggCatalog INSTANCE = V4EggCatalog.load();
    private final Map<Integer, Pool> poolsByItem;

    private V4EggCatalog(Map<Integer, Pool> map) {
        this.poolsByItem = Collections.unmodifiableMap(map);
    }

    public static V4EggCatalog instance() {
        return INSTANCE;
    }

    public static boolean isV4Egg(int n) {
        return n == 11 || n == 12;
    }

    public Pool pool(int n) {
        return this.poolsByItem.get(n);
    }

    public List<Integer> species(int n) {
        Pool pool = this.pool(n);
        return pool == null ? Collections.emptyList() : pool.species;
    }

    public String name(int n) {
        return n == 12 ? "Tr\u1ee9ng Pet th\u1ea7n V4" : "Tr\u1ee9ng Pet V4";
    }

    public String description(int n) {
        return n == 12 ? "Tr\u1ee9ng Jones b\u00e1n, n\u1edf ng\u1eabu nhi\u00ean m\u1ed9t trong 5 Pet th\u1ea7n V4." : "Tr\u1ee9ng Jones b\u00e1n, n\u1edf ng\u1eabu nhi\u00ean Pet V4 s\u01a1 sinh ho\u1eb7c form 1.";
    }

    public int price(int n) {
        return n == 12 ? 150000 : 7000;
    }

    private static V4EggCatalog load() {
        Object object;
        Properties properties = V4EggCatalog.properties("manifest.properties");
        V4EggCatalog.require(properties, "common_pool_count", "49");
        V4EggCatalog.require(properties, "divine_pool_count", "5");
        V4EggCatalog.require(properties, "common_item_id", String.valueOf(11));
        V4EggCatalog.require(properties, "divine_item_id", String.valueOf(12));
        V4EggCatalog.require(properties, "common_price", String.valueOf(7000));
        V4EggCatalog.require(properties, "divine_price", String.valueOf(150000));
        V4EggCatalog.require(properties, "icon_cell", String.valueOf(55));
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        linkedHashMap.put(11, new ArrayList());
        linkedHashMap.put(12, new ArrayList());
        try {
            object = V4EggCatalog.reader("pool.tsv");
            try {
                String string;
                String string2 = ((BufferedReader)object).readLine();
                if (!"pool\tpet_key\truntime_id\tprovenance".equals(string2)) {
                    throw new IllegalStateException("Invalid V4 egg pool header");
                }
                while ((string = ((BufferedReader)object).readLine()) != null) {
                    if (string.isEmpty()) continue;
                    String[] stringArray = string.split("\t", -1);
                    if (stringArray.length != 4 || stringArray[3].isEmpty()) {
                        throw new IllegalStateException("Invalid V4 egg pool row");
                    }
                    int n = "DIVINE".equals(stringArray[0]) ? 12 : 11;
                    int n2 = Integer.parseInt(stringArray[2]);
                    if (!stringArray[1].startsWith("V4-") || UnifiedV4PetCatalog.instance().byRuntimeId(n2) == null || !stringArray[1].equals(UnifiedV4PetCatalog.instance().petKey(n2)) || ((List)linkedHashMap.get(n)).contains(n2)) {
                        throw new IllegalStateException("Invalid V4 egg species mapping " + stringArray[1]);
                    }
                    ((List)linkedHashMap.get(n)).add(n2);
                }
            }
            finally {
                if (object != null) {
                    ((BufferedReader)object).close();
                }
            }
        }
        catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Cannot load V4 egg pools", exception);
        }
        if (((List)linkedHashMap.get(11)).size() != 49 || ((List)linkedHashMap.get(12)).size() != 5) {
            throw new IllegalStateException("V4 egg pool count mismatch");
        }
        object = new LinkedHashMap();
        object.put(11, new Pool(11, (List)linkedHashMap.get(11)));
        object.put(12, new Pool(12, (List)linkedHashMap.get(12)));
        return new V4EggCatalog((Map<Integer, Pool>)object);
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = V4EggCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load V4 egg manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(V4EggCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = V4EggCatalog.class.getResourceAsStream(ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing V4 egg resource " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("V4 egg manifest mismatch for " + string);
        }
    }

    public static final class Pool {
        public final int itemId;
        public final List<Integer> species;

        private Pool(int n, List<Integer> list) {
            this.itemId = n;
            this.species = Collections.unmodifiableList(new ArrayList<Integer>(list));
        }
    }
}

