/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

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
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.progression.EvolutionCandidate;
import vqsv.progression.UnifiedEvolutionCatalog;

public final class UnifiedPetCatalog {
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/rainbow-pets/unified-rainbow-pet-v3/";
    public static final int RUNTIME_BASE = 100;
    public static final int VISUAL_BASE = 1000;
    public static final int PET_COUNT = 102;
    public static final int TOTAL_SPECIES_COUNT = 202;
    public static final int EVOLUTION_COUNT = 50;
    public static final int INGREDIENT_COUNT = 142;
    private static final UnifiedPetCatalog INSTANCE = UnifiedPetCatalog.load();
    private final Map<Integer, UnifiedPetRecord> byId;
    private final Map<String, UnifiedPetRecord> byKey;
    private final Map<Integer, List<EvolutionRule>> evolutionsBySpecies;
    private final Map<String, List<EvolutionIngredient>> ingredientsByEvolution;
    private final Properties manifest;

    private UnifiedPetCatalog(Map<Integer, UnifiedPetRecord> map, Map<String, UnifiedPetRecord> map2, Map<Integer, List<EvolutionRule>> map3, Map<String, List<EvolutionIngredient>> map4, Properties properties) {
        this.byId = Collections.unmodifiableMap(map);
        this.byKey = Collections.unmodifiableMap(map2);
        this.evolutionsBySpecies = UnifiedPetCatalog.freezeLists(map3);
        this.ingredientsByEvolution = UnifiedPetCatalog.freezeLists(map4);
        this.manifest = properties;
    }

    public static UnifiedPetCatalog instance() {
        return INSTANCE;
    }

    public UnifiedPetRecord byRuntimeId(int n) {
        return this.byId.get(n);
    }

    public UnifiedPetRecord byStableKey(String string) {
        return string == null ? null : this.byKey.get(string);
    }

    public List<UnifiedPetRecord> records() {
        return Collections.unmodifiableList(new ArrayList<UnifiedPetRecord>(this.byId.values()));
    }

    public List<EvolutionRule> evolutionsFrom(int n) {
        ArrayList<EvolutionRule> arrayList = new ArrayList<EvolutionRule>();
        for (UnifiedEvolutionCatalog.Rule rule : UnifiedEvolutionCatalog.instance().evolutionsFrom(n)) {
            if (rule.fromSpeciesId < 100) continue;
            arrayList.add(UnifiedPetCatalog.legacyProjection(rule));
        }
        return Collections.unmodifiableList(arrayList);
    }

    public EvolutionRule evolutionFrom(int n, EvolutionCandidate.Kind kind) {
        for (EvolutionRule evolutionRule : this.evolutionsFrom(n)) {
            if (evolutionRule.kind != kind) continue;
            return evolutionRule;
        }
        return null;
    }

    public List<EvolutionIngredient> ingredients(String string) {
        UnifiedEvolutionCatalog.Rule rule = UnifiedEvolutionCatalog.instance().byStableKey(string);
        return rule == null || rule.fromSpeciesId < 100 ? Collections.emptyList() : UnifiedPetCatalog.legacyIngredients(rule.ingredients);
    }

    public EvolutionIngredient evolutionMaterial(int n) {
        UnifiedEvolutionCatalog.MaterialSource materialSource = UnifiedEvolutionCatalog.instance().materialSource(n);
        return materialSource == null || !"cau-vong".equals(materialSource.sourceKey) ? null : new EvolutionIngredient(materialSource.itemKey, materialSource.runtimeMaterialId, materialSource.name, 1, "acquisition", 0, materialSource.provenance);
    }

    public boolean isRainbowSpecies(int n) {
        return n >= 100 && n < 202;
    }

    public boolean isRainbowVisual(int n) {
        return n >= 1000 && n < 1102;
    }

    public String snapshotSha256() {
        return this.manifest.getProperty("snapshot_sha256");
    }

    private static EvolutionRule legacyProjection(UnifiedEvolutionCatalog.Rule rule) {
        return new EvolutionRule(rule.stableKey, rule.fromSpeciesId, rule.toSpeciesId, rule.kind, rule.requiredLevel, rule.costRank, rule.topologyProvenance, rule.recipeProvenance, UnifiedPetCatalog.legacyIngredients(rule.ingredients));
    }

    private static List<EvolutionIngredient> legacyIngredients(List<UnifiedEvolutionCatalog.Ingredient> list) {
        ArrayList<EvolutionIngredient> arrayList = new ArrayList<EvolutionIngredient>();
        for (UnifiedEvolutionCatalog.Ingredient ingredient : list) {
            arrayList.add(new EvolutionIngredient(ingredient.itemKey, ingredient.runtimeMaterialId, ingredient.name, ingredient.quantity, ingredient.role, ingredient.position, ingredient.provenance));
        }
        return Collections.unmodifiableList(arrayList);
    }

    private static UnifiedPetCatalog load() {
        Object object;
        Object object2;
        Properties properties = UnifiedPetCatalog.properties("manifest.properties");
        UnifiedPetCatalog.require(properties, "schema_version", "1.0.0");
        UnifiedPetCatalog.require(properties, "data_version", "unified-2026-08-01-pet-v4");
        UnifiedPetCatalog.require(properties, "balance_version", "unified-pet-stats-v4");
        UnifiedPetCatalog.require(properties, "runtime_base", String.valueOf(100));
        UnifiedPetCatalog.require(properties, "visual_base", String.valueOf(1000));
        UnifiedPetCatalog.require(properties, "pet_count", String.valueOf(102));
        UnifiedPetCatalog.require(properties, "total_species_count", String.valueOf(202));
        UnifiedPetCatalog.require(properties, "evolution_count", String.valueOf(50));
        UnifiedPetCatalog.require(properties, "evolution_ingredient_count", String.valueOf(142));
        UnifiedPetCatalog.require(properties, "asset_group_count", "53");
        LinkedHashMap<Integer, UnifiedPetRecord> linkedHashMap = new LinkedHashMap<Integer, UnifiedPetRecord>();
        LinkedHashMap<String, UnifiedPetRecord> linkedHashMap2 = new LinkedHashMap<String, UnifiedPetRecord>();
        try {
            object2 = UnifiedPetCatalog.reader("pets.tsv");
            try {
                String string;
                object = Header.read((BufferedReader)object2);
                while ((string = ((BufferedReader)object2).readLine()) != null) {
                    if (string.isEmpty()) continue;
                    UnifiedPetRecord unifiedPetRecord = new UnifiedPetRecord(string.split("\\t", -1), new UnifiedPetRecord.Header(((Header)object).indexes), PetTraitCatalog.instance());
                    UnifiedPetCatalog.validate(unifiedPetRecord);
                    if (linkedHashMap.put(unifiedPetRecord.runtimeId, unifiedPetRecord) == null && linkedHashMap2.put(unifiedPetRecord.stableKey, unifiedPetRecord) == null) continue;
                    throw new IllegalStateException("Duplicate unified Pet " + unifiedPetRecord.stableKey);
                }
            }
            finally {
                if (object2 != null) {
                    ((BufferedReader)object2).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified Pet catalog", iOException);
        }
        if (linkedHashMap.size() != 102) {
            throw new IllegalStateException("Expected 102 C\u1ea7u V\u1ed3ng Pets, got " + linkedHashMap.size());
        }
        object2 = UnifiedPetCatalog.loadIngredients();
        object = UnifiedPetCatalog.loadEvolutions((Map<String, List<EvolutionIngredient>>)object2);
        return new UnifiedPetCatalog(linkedHashMap, linkedHashMap2, (Map<Integer, List<EvolutionRule>>)object, (Map<String, List<EvolutionIngredient>>)object2, properties);
    }

    private static Map<String, List<EvolutionIngredient>> loadIngredients() {
        LinkedHashMap<String, List<EvolutionIngredient>> linkedHashMap = new LinkedHashMap<String, List<EvolutionIngredient>>();
        int n = 0;
        try (BufferedReader bufferedReader = UnifiedPetCatalog.reader("evolution-ingredients.tsv");){
            String string2;
            Header header = Header.read(bufferedReader);
            while ((string2 = bufferedReader.readLine()) != null) {
                if (string2.isEmpty()) continue;
                String[] stringArray = string2.split("\\t", -1);
                EvolutionIngredient evolutionIngredient = new EvolutionIngredient(header.text(stringArray, "item_key"), header.integer(stringArray, "runtime_material_id"), header.text(stringArray, "name"), header.integer(stringArray, "quantity"), header.text(stringArray, "role"), header.integer(stringArray, "position"), header.text(stringArray, "provenance"));
                if (evolutionIngredient.quantity <= 0 || evolutionIngredient.runtimeMaterialId < 0 || evolutionIngredient.provenance.isEmpty()) {
                    throw new IllegalStateException("Invalid evolution ingredient " + evolutionIngredient.itemKey);
                }
                linkedHashMap.computeIfAbsent(header.text(stringArray, "evolution_key"), string -> new ArrayList()).add(evolutionIngredient);
                ++n;
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified evolution ingredients", iOException);
        }
        if (n != 142) {
            throw new IllegalStateException("Expected 142 evolution ingredients, got " + n);
        }
        return linkedHashMap;
    }

    private static Map<Integer, List<EvolutionRule>> loadEvolutions(Map<String, List<EvolutionIngredient>> map) {
        LinkedHashMap<Integer, List<EvolutionRule>> linkedHashMap = new LinkedHashMap<Integer, List<EvolutionRule>>();
        int n2 = 0;
        try (BufferedReader bufferedReader = UnifiedPetCatalog.reader("evolutions.tsv");){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                String[] stringArray = string.split("\\t", -1);
                String string2 = header.text(stringArray, "evolution_key");
                EvolutionCandidate.Kind kind = "mutation".equals(header.text(stringArray, "evolution_type")) ? EvolutionCandidate.Kind.MUTATION : EvolutionCandidate.Kind.EVOLUTION;
                EvolutionRule evolutionRule = new EvolutionRule(string2, header.integer(stringArray, "from_runtime_id"), header.integer(stringArray, "to_runtime_id"), kind, header.integer(stringArray, "required_level"), header.integer(stringArray, "cost_rank"), header.text(stringArray, "topology_provenance"), header.text(stringArray, "recipe_provenance"), map.getOrDefault(string2, Collections.emptyList()));
                if (evolutionRule.fromSpeciesId < 100 || evolutionRule.toSpeciesId < 100 || evolutionRule.ingredients.isEmpty()) {
                    throw new IllegalStateException("Invalid unified evolution " + string2);
                }
                linkedHashMap.computeIfAbsent(evolutionRule.fromSpeciesId, n -> new ArrayList()).add(evolutionRule);
                ++n2;
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified evolutions", iOException);
        }
        if (n2 != 50) {
            throw new IllegalStateException("Expected 50 Rainbow evolutions, got " + n2);
        }
        return linkedHashMap;
    }

    private static void validate(UnifiedPetRecord unifiedPetRecord) {
        int n = unifiedPetRecord.runtimeId - 100;
        if (n < 0 || n >= 102 || unifiedPetRecord.sourceGameId != n || !unifiedPetRecord.stableKey.equals(String.format("CV-%03d", n)) || unifiedPetRecord.visualId != 1000 + n || unifiedPetRecord.elementId < 0 || unifiedPetRecord.elementId > 6 || unifiedPetRecord.speciesId < 0 || unifiedPetRecord.speciesId > 4 || unifiedPetRecord.spriteGroup < 1 || unifiedPetRecord.spriteGroup > 53 || unifiedPetRecord.spriteVariant < 0 || unifiedPetRecord.spriteVariant > 3 || unifiedPetRecord.provenanceJson.isEmpty()) {
            throw new IllegalStateException("Unfrozen/invalid unified Pet " + unifiedPetRecord.stableKey);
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
            InputStream inputStream = UnifiedPetCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load unified Pet manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(UnifiedPetCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedPetCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified Pet resource " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("Unified Pet manifest mismatch for " + string);
        }
    }

    public static final class EvolutionRule {
        public final String stableKey;
        public final int fromSpeciesId;
        public final int toSpeciesId;
        public final EvolutionCandidate.Kind kind;
        public final int requiredLevel;
        public final int costRank;
        public final String topologyProvenance;
        public final String recipeProvenance;
        public final List<EvolutionIngredient> ingredients;

        EvolutionRule(String string, int n, int n2, EvolutionCandidate.Kind kind, int n3, int n4, String string2, String string3, List<EvolutionIngredient> list) {
            this.stableKey = string;
            this.fromSpeciesId = n;
            this.toSpeciesId = n2;
            this.kind = kind;
            this.requiredLevel = n3;
            this.costRank = n4;
            this.topologyProvenance = string2;
            this.recipeProvenance = string3;
            this.ingredients = Collections.unmodifiableList(new ArrayList<EvolutionIngredient>(list));
        }
    }

    public static final class EvolutionIngredient {
        public final String itemKey;
        public final int runtimeMaterialId;
        public final String name;
        public final int quantity;
        public final String role;
        public final int position;
        public final String provenance;

        EvolutionIngredient(String string, int n, String string2, int n2, String string3, int n3, String string4) {
            this.itemKey = string;
            this.runtimeMaterialId = n;
            this.name = string2;
            this.quantity = n2;
            this.role = string3;
            this.position = n3;
            this.provenance = string4;
        }
    }

    private static final class Header {
        private final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        private Header() {
        }

        static Header read(BufferedReader bufferedReader) throws IOException {
            String string = bufferedReader.readLine();
            if (string == null) {
                throw new IllegalStateException("Empty unified Pet resource");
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
                throw new IllegalStateException("Missing unified Pet column " + string);
            }
            return stringArray[n];
        }

        int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
    }
}

