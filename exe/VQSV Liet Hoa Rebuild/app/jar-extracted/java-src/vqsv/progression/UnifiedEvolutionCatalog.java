/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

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
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;
import vqsv.progression.EvolutionCandidate;

public final class UnifiedEvolutionCatalog {
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/evolutions/unified-evolution-v1/";
    public static final String VERSION = "unified-evolution-v1";
    public static final int EVOLUTION_COUNT = 88;
    public static final int INGREDIENT_COUNT = 239;
    public static final int MATERIAL_COUNT = 20;
    public static final int RAINBOW_SHOP_OVERLAY_COUNT = 15;
    private static final UnifiedEvolutionCatalog INSTANCE = UnifiedEvolutionCatalog.load();
    private final Map<String, Rule> byKey;
    private final Map<Integer, List<Rule>> bySpecies;
    private final Map<Integer, MaterialSource> materialSources;
    private final List<MaterialSource> rainbowShopOverlay;
    private final Properties manifest;

    private UnifiedEvolutionCatalog(Map<String, Rule> map, Map<Integer, List<Rule>> map2, Map<Integer, MaterialSource> map3, List<MaterialSource> list, Properties properties) {
        this.byKey = Collections.unmodifiableMap(map);
        this.bySpecies = UnifiedEvolutionCatalog.freezeLists(map2);
        this.materialSources = Collections.unmodifiableMap(map3);
        this.rainbowShopOverlay = Collections.unmodifiableList(new ArrayList<MaterialSource>(list));
        this.manifest = properties;
    }

    public static UnifiedEvolutionCatalog instance() {
        return INSTANCE;
    }

    public List<Rule> rules() {
        return Collections.unmodifiableList(new ArrayList<Rule>(this.byKey.values()));
    }

    public Rule byStableKey(String string) {
        return string == null ? null : this.byKey.get(string);
    }

    public List<Rule> evolutionsFrom(int n) {
        return this.bySpecies.getOrDefault(n, Collections.emptyList());
    }

    public Rule evolutionFrom(int n, EvolutionCandidate.Kind kind) {
        for (Rule rule : this.evolutionsFrom(n)) {
            if (kind != null && rule.kind != kind) continue;
            return rule;
        }
        return null;
    }

    public List<MaterialSource> materialSources() {
        return Collections.unmodifiableList(new ArrayList<MaterialSource>(this.materialSources.values()));
    }

    public MaterialSource materialSource(int n) {
        return this.materialSources.get(n);
    }

    public List<MaterialSource> rainbowShopOverlay() {
        return this.rainbowShopOverlay;
    }

    public MaterialSource rainbowShopOverlay(int n) {
        return n < 0 || n >= this.rainbowShopOverlay.size() ? null : this.rainbowShopOverlay.get(n);
    }

    public String snapshotSha256() {
        return this.manifest.getProperty("snapshot_sha256", "");
    }

    private static UnifiedEvolutionCatalog load() {
        Object object;
        Object object2;
        Object object322;
        Object object4;
        Object object5;
        Object object6;
        Properties properties = UnifiedEvolutionCatalog.properties("manifest.properties");
        UnifiedEvolutionCatalog.require(properties, "schema_version", "1.0.0");
        UnifiedEvolutionCatalog.require(properties, "data_version", "unified-2026-07-28");
        UnifiedEvolutionCatalog.require(properties, "item_balance_version", "unified-item-v1");
        UnifiedEvolutionCatalog.require(properties, "evolution_contract_version", VERSION);
        UnifiedEvolutionCatalog.require(properties, "snapshot_sha256", "bceb7c514cc5285717739bfa418b774e1fab2a24aff8fc444bb54b3457cf1d76");
        UnifiedEvolutionCatalog.require(properties, "evolution_count", String.valueOf(88));
        UnifiedEvolutionCatalog.require(properties, "ingredient_count", String.valueOf(239));
        UnifiedEvolutionCatalog.require(properties, "material_count", String.valueOf(20));
        UnifiedEvolutionCatalog.require(properties, "recipe_audit_count", String.valueOf(88));
        UnifiedEvolutionCatalog.require(properties, "liet_hoa_evolution_count", "38");
        UnifiedEvolutionCatalog.require(properties, "rainbow_evolution_count", "50");
        UnifiedEvolutionCatalog.require(properties, "liet_hoa_ingredient_count", "97");
        UnifiedEvolutionCatalog.require(properties, "rainbow_ingredient_count", "142");
        Map<String, List<Ingredient>> map = UnifiedEvolutionCatalog.loadIngredients();
        LinkedHashMap<String, Rule> linkedHashMap = new LinkedHashMap<String, Rule>();
        LinkedHashMap<Integer, List<Rule>> linkedHashMap2 = new LinkedHashMap<Integer, List<Rule>>();
        try {
            object6 = UnifiedEvolutionCatalog.reader("evolutions.tsv");
            try {
                object5 = Header.read((BufferedReader)object6);
                while ((object4 = ((BufferedReader)object6).readLine()) != null) {
                    if (((String)object4).isEmpty()) continue;
                    object322 = ((String)object4).split("\\t", -1);
                    object2 = ((Header)object5).text((String[])object322, "evolution_key");
                    EvolutionCandidate.Kind stringArray2 = "mutation".equals(((Header)object5).text((String[])object322, "evolution_type")) ? EvolutionCandidate.Kind.MUTATION : EvolutionCandidate.Kind.EVOLUTION;
                    object = new Rule((String)object2, ((Header)object5).text((String[])object322, "from_pet_key"), ((Header)object5).integer((String[])object322, "from_runtime_id"), ((Header)object5).text((String[])object322, "to_pet_key"), ((Header)object5).integer((String[])object322, "to_runtime_id"), stringArray2, ((Header)object5).integer((String[])object322, "required_level"), ((Header)object5).integer((String[])object322, "cost_rank"), ((Header)object5).text((String[])object322, "topology_provenance"), ((Header)object5).text((String[])object322, "recipe_provenance"), map.getOrDefault(object2, Collections.emptyList()));
                    UnifiedEvolutionCatalog.validate((Rule)object);
                    if (linkedHashMap.put((String)object2, (Rule)object) != null) {
                        throw new IllegalStateException("Duplicate unified evolution " + (String)object2);
                    }
                    linkedHashMap2.computeIfAbsent(((Rule)object).fromSpeciesId, n -> new ArrayList()).add(object);
                }
            }
            finally {
                if (object6 != null) {
                    ((BufferedReader)object6).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified evolutions", iOException);
        }
        if (linkedHashMap.size() != 88 || map.size() != 88) {
            throw new IllegalStateException("Unified evolution coverage is not 88/88");
        }
        object6 = new LinkedHashMap();
        object5 = new ArrayList();
        try {
            object4 = UnifiedEvolutionCatalog.reader("material-sources.tsv");
            try {
                object322 = Header.read((BufferedReader)object4);
                while ((object2 = ((BufferedReader)object4).readLine()) != null) {
                    if (((String)object2).isEmpty()) continue;
                    String[] stringArray = ((String)object2).split("\\t", -1);
                    object = new MaterialSource(((Header)object322).text(stringArray, "item_key"), ((Header)object322).integer(stringArray, "runtime_material_id"), ((Header)object322).text(stringArray, "name"), ((Header)object322).text(stringArray, "source_key"), ((Header)object322).text(stringArray, "acquisition_route"), ((Header)object322).integer(stringArray, "shop_order"), ((Header)object322).integer(stringArray, "tier"), ((Header)object322).integer(stringArray, "price"), ((Header)object322).integer(stringArray, "currency_code"), PricingPolicy.valueOf(((Header)object322).text(stringArray, "pricing_policy")), ((Header)object322).integer(stringArray, "repeatable") != 0, ((Header)object322).integer(stringArray, "unlock_task"), ((Header)object322).text(stringArray, "provenance"));
                    UnifiedEvolutionCatalog.validate((MaterialSource)object);
                    if (object6.put(((MaterialSource)object).runtimeMaterialId, object) != null) {
                        throw new IllegalStateException("Duplicate evolution material ID " + ((MaterialSource)object).runtimeMaterialId);
                    }
                    if (!"cau-vong".equals(((MaterialSource)object).sourceKey)) continue;
                    object5.add(object);
                }
            }
            finally {
                if (object4 != null) {
                    ((BufferedReader)object4).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load evolution material sources", iOException);
        }
        object5.sort(Comparator.comparingInt(materialSource -> materialSource.shopOrder));
        if (object6.size() != 20 || object5.size() != 15) {
            throw new IllegalStateException("Unified evolution material coverage is not 20/15");
        }
        for (int i = 0; i < object5.size(); ++i) {
            if (((MaterialSource)object5.get((int)i)).shopOrder == i) continue;
            throw new IllegalStateException("Evolution shop overlay order has a gap");
        }
        for (Object object322 : linkedHashMap.values()) {
            for (Ingredient ingredient : ((Rule)object322).ingredients) {
                if (object6.containsKey(ingredient.runtimeMaterialId)) continue;
                throw new IllegalStateException("Evolution ingredient has no acquisition route: " + ingredient.itemKey);
            }
        }
        return new UnifiedEvolutionCatalog(linkedHashMap, linkedHashMap2, (Map<Integer, MaterialSource>)object6, (List<MaterialSource>)object5, properties);
    }

    private static Map<String, List<Ingredient>> loadIngredients() {
        LinkedHashMap<String, List<Ingredient>> linkedHashMap = new LinkedHashMap<String, List<Ingredient>>();
        int n = 0;
        try (BufferedReader bufferedReader = UnifiedEvolutionCatalog.reader("ingredients.tsv");){
            String string2;
            Object object = Header.read(bufferedReader);
            while ((string2 = bufferedReader.readLine()) != null) {
                if (string2.isEmpty()) continue;
                String[] stringArray = string2.split("\\t", -1);
                Ingredient ingredient2 = new Ingredient(((Header)object).text(stringArray, "item_key"), ((Header)object).integer(stringArray, "runtime_material_id"), ((Header)object).text(stringArray, "name"), ((Header)object).integer(stringArray, "quantity"), ((Header)object).text(stringArray, "role"), ((Header)object).integer(stringArray, "position"), ((Header)object).text(stringArray, "provenance"));
                if (ingredient2.quantity <= 0 || ingredient2.position < 0 || ingredient2.itemKey.isEmpty() || ingredient2.name.isEmpty()) {
                    throw new IllegalStateException("Invalid unified evolution ingredient " + ingredient2.itemKey);
                }
                UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byStableKey(ingredient2.itemKey);
                if (unifiedItemRecord == null || unifiedItemRecord.inventoryKind != UnifiedItemInventoryKind.MATERIAL || unifiedItemRecord.runtimeId != ingredient2.runtimeMaterialId) {
                    throw new IllegalStateException("Unfrozen evolution Item mapping " + ingredient2.itemKey);
                }
                linkedHashMap.computeIfAbsent(((Header)object).text(stringArray, "evolution_key"), string -> new ArrayList()).add(ingredient2);
                ++n;
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified evolution ingredients", iOException);
        }
        if (n != 239) {
            throw new IllegalStateException("Expected 239 evolution ingredients, got " + n);
        }
        for (Object object : linkedHashMap.values()) {
            object.sort(Comparator.comparingInt(ingredient -> ingredient.position));
        }
        return linkedHashMap;
    }

    private static void validate(Rule rule) {
        if (rule.stableKey.isEmpty() || rule.fromPetKey.isEmpty() || rule.toPetKey.isEmpty() || rule.fromSpeciesId < 0 || rule.fromSpeciesId >= 202 || rule.toSpeciesId < 0 || rule.toSpeciesId >= 202 || rule.fromSpeciesId == rule.toSpeciesId || rule.requiredLevel <= 0 || rule.ingredients.isEmpty() || rule.topologyProvenance.isEmpty() || !"unified_design".equals(rule.recipeProvenance)) {
            throw new IllegalStateException("Invalid unified evolution " + rule.stableKey);
        }
    }

    private static void validate(MaterialSource materialSource) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byStableKey(materialSource.itemKey);
        if (unifiedItemRecord == null || unifiedItemRecord.inventoryKind != UnifiedItemInventoryKind.MATERIAL || unifiedItemRecord.runtimeId != materialSource.runtimeMaterialId || materialSource.name.isEmpty() || materialSource.acquisitionRoute.isEmpty() || !materialSource.repeatable || materialSource.unlockTask != 0 || materialSource.price < 0 || materialSource.currencyCode < 0 || materialSource.currencyCode > 2) {
            throw new IllegalStateException("Invalid evolution material source " + materialSource.itemKey);
        }
        if (materialSource.pricingPolicy == PricingPolicy.SOURCE_PRICE) {
            boolean bl;
            boolean bl2 = materialSource.tier >= 1 && materialSource.tier <= 3 && materialSource.price > 0 && materialSource.currencyCode <= 1;
            boolean bl3 = "liet-hoa".equals(materialSource.sourceKey) && materialSource.shopOrder == -1 && "legacy_material_shop".equals(materialSource.acquisitionRoute) && "decoded_source".equals(materialSource.provenance);
            boolean bl4 = bl = "cau-vong".equals(materialSource.sourceKey) && materialSource.shopOrder >= 0 && materialSource.shopOrder < 15 && "unified_material_shop_overlay".equals(materialSource.acquisitionRoute) && "unified_design".equals(materialSource.provenance);
            if (!bl2 || !bl3 && !bl) {
                throw new IllegalStateException("Invalid priced material shop source " + materialSource.itemKey);
            }
        }
    }

    private static <K, V> Map<K, List<V>> freezeLists(Map<K, List<V>> map) {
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
            InputStream inputStream = UnifiedEvolutionCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load unified evolution manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(UnifiedEvolutionCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedEvolutionCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified evolution resource " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("Unified evolution manifest mismatch for " + string);
        }
    }

    public static final class Rule {
        public final String stableKey;
        public final String fromPetKey;
        public final int fromSpeciesId;
        public final String toPetKey;
        public final int toSpeciesId;
        public final EvolutionCandidate.Kind kind;
        public final int requiredLevel;
        public final int costRank;
        public final String topologyProvenance;
        public final String recipeProvenance;
        public final List<Ingredient> ingredients;

        private Rule(String string, String string2, int n, String string3, int n2, EvolutionCandidate.Kind kind, int n3, int n4, String string4, String string5, List<Ingredient> list) {
            this.stableKey = string;
            this.fromPetKey = string2;
            this.fromSpeciesId = n;
            this.toPetKey = string3;
            this.toSpeciesId = n2;
            this.kind = kind;
            this.requiredLevel = n3;
            this.costRank = n4;
            this.topologyProvenance = string4;
            this.recipeProvenance = string5;
            this.ingredients = Collections.unmodifiableList(new ArrayList<Ingredient>(list));
        }
    }

    public static final class MaterialSource {
        public final String itemKey;
        public final int runtimeMaterialId;
        public final String name;
        public final String sourceKey;
        public final String acquisitionRoute;
        public final int shopOrder;
        public final int tier;
        public final int price;
        public final int currencyCode;
        public final PricingPolicy pricingPolicy;
        public final boolean repeatable;
        public final int unlockTask;
        public final String provenance;

        private MaterialSource(String string, int n, String string2, String string3, String string4, int n2, int n3, int n4, int n5, PricingPolicy pricingPolicy, boolean bl, int n6, String string5) {
            this.itemKey = string;
            this.runtimeMaterialId = n;
            this.name = string2;
            this.sourceKey = string3;
            this.acquisitionRoute = string4;
            this.shopOrder = n2;
            this.tier = n3;
            this.price = n4;
            this.currencyCode = n5;
            this.pricingPolicy = pricingPolicy;
            this.repeatable = bl;
            this.unlockTask = n6;
            this.provenance = string5;
        }
    }

    private static final class Header {
        private final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        private Header() {
        }

        static Header read(BufferedReader bufferedReader) throws IOException {
            String string = bufferedReader.readLine();
            if (string == null) {
                throw new IllegalStateException("Empty unified evolution resource");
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
                throw new IllegalStateException("Missing unified evolution column " + string);
            }
            return stringArray[n];
        }

        int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
    }

    public static enum PricingPolicy {
        PC_FREE,
        SOURCE_PRICE;

    }

    public static final class Ingredient {
        public final String itemKey;
        public final int runtimeMaterialId;
        public final String name;
        public final int quantity;
        public final String role;
        public final int position;
        public final String provenance;

        private Ingredient(String string, int n, String string2, int n2, String string3, int n3, String string4) {
            this.itemKey = string;
            this.runtimeMaterialId = n;
            this.name = string2;
            this.quantity = n2;
            this.role = string3;
            this.position = n3;
            this.provenance = string4;
        }
    }
}

