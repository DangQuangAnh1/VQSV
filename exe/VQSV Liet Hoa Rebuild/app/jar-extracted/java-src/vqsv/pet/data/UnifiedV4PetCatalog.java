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
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemRecord;
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.progression.EvolutionCandidate;

public final class UnifiedV4PetCatalog {
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/vqsv4-pets/unified-v4-pet-v1/";
    public static final int RUNTIME_BASE = 202;
    public static final int VISUAL_BASE = 2000;
    public static final int PET_COUNT = 72;
    public static final int EVOLUTION_COUNT = 45;
    public static final int INGREDIENT_COUNT = 135;
    public static final int MUTATION_RECIPE_COUNT = 23;
    private static final UnifiedV4PetCatalog INSTANCE = UnifiedV4PetCatalog.load();
    private final Map<Integer, UnifiedPetRecord> byId;
    private final Map<String, UnifiedPetRecord> byKey;
    private final Map<Integer, List<EvolutionRule>> evolutions;
    private final Map<String, MutationRecipe> mutations;
    private final Map<Integer, MutationRecipe> mutationsBySpecies;
    private final Properties manifest;

    private UnifiedV4PetCatalog(Map<Integer, UnifiedPetRecord> map, Map<String, UnifiedPetRecord> map2, Map<Integer, List<EvolutionRule>> map3, Map<String, MutationRecipe> map4, Properties properties) {
        this.byId = Collections.unmodifiableMap(map);
        this.byKey = Collections.unmodifiableMap(map2);
        this.evolutions = UnifiedV4PetCatalog.freezeLists(map3);
        this.mutations = Collections.unmodifiableMap(map4);
        LinkedHashMap<Integer, MutationRecipe> linkedHashMap = new LinkedHashMap<Integer, MutationRecipe>();
        for (MutationRecipe mutationRecipe : map4.values()) {
            UnifiedPetRecord unifiedPetRecord = map2.get(mutationRecipe.petKey);
            if (unifiedPetRecord == null) continue;
            linkedHashMap.put(unifiedPetRecord.runtimeId, mutationRecipe);
        }
        this.mutationsBySpecies = Collections.unmodifiableMap(linkedHashMap);
        this.manifest = properties;
    }

    public static UnifiedV4PetCatalog instance() {
        return INSTANCE;
    }

    public static boolean isV4Species(int n) {
        return n >= 202 && n < 274;
    }

    public static boolean isV4Visual(int n) {
        return n >= 2000 && n < 2072;
    }

    public UnifiedPetRecord byRuntimeId(int n) {
        return this.byId.get(n);
    }

    public UnifiedPetRecord byStableKey(String string) {
        return string == null ? null : this.byKey.get(string);
    }

    public String petKey(int n) {
        UnifiedPetRecord unifiedPetRecord = this.byRuntimeId(n);
        return unifiedPetRecord == null ? null : unifiedPetRecord.stableKey;
    }

    public List<UnifiedPetRecord> records() {
        return Collections.unmodifiableList(new ArrayList<UnifiedPetRecord>(this.byId.values()));
    }

    public List<EvolutionRule> evolutionsFrom(int n) {
        return this.evolutions.getOrDefault(n, Collections.emptyList());
    }

    public EvolutionRule evolutionFrom(int n, EvolutionCandidate.Kind kind) {
        for (EvolutionRule evolutionRule : this.evolutionsFrom(n)) {
            if (kind != null && evolutionRule.kind != kind) continue;
            return evolutionRule;
        }
        return null;
    }

    public MutationRecipe mutationRecipe(int n) {
        return this.mutationsBySpecies.get(n);
    }

    public boolean hasLockedMutation(int n) {
        MutationRecipe mutationRecipe = this.mutationRecipe(n);
        return mutationRecipe != null && !"terminal_same_id_variant".equals(mutationRecipe.targetFormStatus);
    }

    public boolean hasTerminalSameIdMutation(int n) {
        MutationRecipe mutationRecipe = this.mutationRecipe(n);
        return mutationRecipe != null && "terminal_same_id_variant".equals(mutationRecipe.targetFormStatus);
    }

    public boolean isTerminalForm(int n) {
        return UnifiedV4PetCatalog.isV4Species(n) && this.evolutionsFrom(n).isEmpty();
    }

    public String snapshotSha256() {
        return this.manifest.getProperty("snapshot_sha256", "");
    }

    private static UnifiedV4PetCatalog load() {
        Object object;
        Object object2;
        Object object3;
        Properties properties = UnifiedV4PetCatalog.properties("manifest.properties");
        UnifiedV4PetCatalog.require(properties, "schema_version", "1.0.0");
        UnifiedV4PetCatalog.require(properties, "runtime_base", String.valueOf(202));
        UnifiedV4PetCatalog.require(properties, "visual_base", String.valueOf(2000));
        UnifiedV4PetCatalog.require(properties, "pet_count", String.valueOf(72));
        UnifiedV4PetCatalog.require(properties, "evolution_count", String.valueOf(45));
        UnifiedV4PetCatalog.require(properties, "evolution_ingredient_count", String.valueOf(135));
        UnifiedV4PetCatalog.require(properties, "mutation_recipe_count", String.valueOf(23));
        UnifiedV4PetCatalog.require(properties, "mutation_target_status", "terminal_same_id_variant");
        LinkedHashMap<Integer, UnifiedPetRecord> linkedHashMap = new LinkedHashMap<Integer, UnifiedPetRecord>();
        LinkedHashMap<String, UnifiedPetRecord> linkedHashMap2 = new LinkedHashMap<String, UnifiedPetRecord>();
        try {
            object3 = UnifiedV4PetCatalog.reader("pets.tsv");
            try {
                object2 = Header.read((BufferedReader)object3);
                while ((object = ((BufferedReader)object3).readLine()) != null) {
                    if (((String)object).isEmpty()) continue;
                    UnifiedPetRecord unifiedPetRecord = new UnifiedPetRecord(((String)object).split("\t", -1), new UnifiedPetRecord.Header(((Header)object2).indexes), PetTraitCatalog.instance());
                    UnifiedV4PetCatalog.validate(unifiedPetRecord);
                    if (linkedHashMap.put(unifiedPetRecord.runtimeId, unifiedPetRecord) == null && linkedHashMap2.put(unifiedPetRecord.stableKey, unifiedPetRecord) == null) continue;
                    throw new IllegalStateException("Duplicate V4 Pet " + unifiedPetRecord.stableKey);
                }
            }
            finally {
                if (object3 != null) {
                    ((BufferedReader)object3).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load V4 Pet catalog", iOException);
        }
        if (linkedHashMap.size() != 72) {
            throw new IllegalStateException("Expected 72 V4 Pets, got " + linkedHashMap.size());
        }
        object3 = UnifiedV4PetCatalog.loadIngredients("ingredients.tsv", 135);
        object2 = UnifiedV4PetCatalog.loadEvolutions((Map<String, List<Ingredient>>)object3, linkedHashMap2);
        object = UnifiedV4PetCatalog.loadMutations(linkedHashMap2);
        return new UnifiedV4PetCatalog(linkedHashMap, linkedHashMap2, (Map<Integer, List<EvolutionRule>>)object2, (Map<String, MutationRecipe>)object, properties);
    }

    private static Map<String, List<Ingredient>> loadIngredients(String string2, int n) {
        LinkedHashMap<String, List<Ingredient>> linkedHashMap = new LinkedHashMap<String, List<Ingredient>>();
        int n2 = 0;
        try (BufferedReader bufferedReader = UnifiedV4PetCatalog.reader(string2);){
            String string3;
            Header header = Header.read(bufferedReader);
            while ((string3 = bufferedReader.readLine()) != null) {
                if (string3.isEmpty()) continue;
                String[] stringArray = string3.split("\t", -1);
                String string4 = header.text(stringArray, "item_key");
                int n3 = header.integer(stringArray, "runtime_material_id");
                UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byStableKey(string4);
                if (unifiedItemRecord == null || unifiedItemRecord.runtimeId != n3 || unifiedItemRecord.name.isEmpty()) {
                    throw new IllegalStateException("V4 ingredient item mapping is not frozen: " + string4);
                }
                Ingredient ingredient = new Ingredient(string4, n3, header.text(stringArray, "name"), header.integer(stringArray, "quantity"), header.text(stringArray, "role"), header.integer(stringArray, "position"), header.text(stringArray, "provenance"));
                if (ingredient.quantity <= 0 || ingredient.position < 0 || ingredient.provenance.isEmpty()) {
                    throw new IllegalStateException("Invalid V4 ingredient " + string4);
                }
                linkedHashMap.computeIfAbsent(header.text(stringArray, string2.equals("ingredients.tsv") ? "evolution_key" : "mutation_key"), string -> new ArrayList()).add(ingredient);
                ++n2;
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load V4 ingredients " + string2, iOException);
        }
        if (n2 != n) {
            throw new IllegalStateException("V4 ingredient coverage mismatch");
        }
        return linkedHashMap;
    }

    private static Map<Integer, List<EvolutionRule>> loadEvolutions(Map<String, List<Ingredient>> map, Map<String, UnifiedPetRecord> map2) {
        LinkedHashMap<Integer, List<EvolutionRule>> linkedHashMap = new LinkedHashMap<Integer, List<EvolutionRule>>();
        int n2 = 0;
        try (BufferedReader bufferedReader = UnifiedV4PetCatalog.reader("evolutions.tsv");){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                String[] stringArray = string.split("\t", -1);
                int n3 = header.integer(stringArray, "from_runtime_id");
                int n4 = header.integer(stringArray, "to_runtime_id");
                if (!(UnifiedV4PetCatalog.isV4Species(n3) && UnifiedV4PetCatalog.isV4Species(n4) && n3 != n4 && map2.containsKey(header.text(stringArray, "from_pet_key")) && map2.containsKey(header.text(stringArray, "to_pet_key")))) {
                    throw new IllegalStateException("Invalid V4 topology");
                }
                String string2 = header.text(stringArray, "evolution_key");
                EvolutionRule evolutionRule = new EvolutionRule(string2, n3, n4, "mutation".equals(header.text(stringArray, "evolution_type")) ? EvolutionCandidate.Kind.MUTATION : EvolutionCandidate.Kind.EVOLUTION, header.integer(stringArray, "required_level"), header.integer(stringArray, "cost_rank"), header.text(stringArray, "topology_provenance"), header.text(stringArray, "recipe_provenance"), map.getOrDefault(string2, Collections.emptyList()));
                if (evolutionRule.ingredients.isEmpty()) {
                    throw new IllegalStateException("Missing V4 recipe " + string2);
                }
                linkedHashMap.computeIfAbsent(n3, n -> new ArrayList()).add(evolutionRule);
                ++n2;
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load V4 evolutions", iOException);
        }
        if (n2 != 45) {
            throw new IllegalStateException("V4 evolution coverage mismatch");
        }
        return linkedHashMap;
    }

    private static Map<String, MutationRecipe> loadMutations(Map<String, UnifiedPetRecord> map) {
        Map<String, List<Ingredient>> map2 = UnifiedV4PetCatalog.loadIngredients("mutation-ingredients.tsv", 69);
        LinkedHashMap<String, MutationRecipe> linkedHashMap = new LinkedHashMap<String, MutationRecipe>();
        try (BufferedReader bufferedReader = UnifiedV4PetCatalog.reader("mutation-recipes.tsv");){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                String[] stringArray = string.split("\t", -1);
                String string2 = header.text(stringArray, "pet_key");
                if (!map.containsKey(string2)) {
                    throw new IllegalStateException("Unknown mutation Pet " + string2);
                }
                MutationRecipe mutationRecipe = new MutationRecipe(header.text(stringArray, "mutation_key"), string2, header.text(stringArray, "status"), header.text(stringArray, "notes"), header.text(stringArray, "provenance"), header.text(stringArray, "target_form_status"), map2.getOrDefault(header.text(stringArray, "mutation_key"), Collections.emptyList()));
                if (mutationRecipe.ingredients.isEmpty() || !"approved_same_id_variant".equals(mutationRecipe.status) || !"terminal_same_id_variant".equals(mutationRecipe.targetFormStatus)) {
                    throw new IllegalStateException("V4 terminal mutation contract changed unexpectedly");
                }
                linkedHashMap.put(mutationRecipe.mutationKey, mutationRecipe);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load V4 mutation recipes", iOException);
        }
        if (linkedHashMap.size() != 23) {
            throw new IllegalStateException("V4 mutation coverage mismatch");
        }
        return linkedHashMap;
    }

    private static void validate(UnifiedPetRecord unifiedPetRecord) {
        if (!UnifiedV4PetCatalog.isV4Species(unifiedPetRecord.runtimeId) || !unifiedPetRecord.stableKey.startsWith("V4-") || unifiedPetRecord.visualId != 2000 + unifiedPetRecord.runtimeId - 202 || unifiedPetRecord.sourceGameId < 0 || unifiedPetRecord.spriteGroup < 1 || unifiedPetRecord.spriteVariant < 0 || unifiedPetRecord.spriteVariant > 3 || unifiedPetRecord.provenanceJson.isEmpty() || unifiedPetRecord.defaultQuality < 1 || unifiedPetRecord.defaultQuality > 5) {
            throw new IllegalStateException("Invalid V4 Pet " + unifiedPetRecord.stableKey);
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
            InputStream inputStream = UnifiedV4PetCatalog.resource(string);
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
                    throw new IllegalStateException("Cannot load V4 manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static BufferedReader reader(String string) {
        return new BufferedReader(new InputStreamReader(UnifiedV4PetCatalog.resource(string), StandardCharsets.UTF_8));
    }

    private static InputStream resource(String string) {
        InputStream inputStream = UnifiedV4PetCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing V4 resource " + string);
        }
        return inputStream;
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("V4 manifest mismatch for " + string);
        }
    }

    public static final class MutationRecipe {
        public final String mutationKey;
        public final String petKey;
        public final String status;
        public final String notes;
        public final String provenance;
        public final String targetFormStatus;
        public final List<Ingredient> ingredients;

        private MutationRecipe(String string, String string2, String string3, String string4, String string5, String string6, List<Ingredient> list) {
            this.mutationKey = string;
            this.petKey = string2;
            this.status = string3;
            this.notes = string4;
            this.provenance = string5;
            this.targetFormStatus = string6;
            this.ingredients = Collections.unmodifiableList(new ArrayList<Ingredient>(list));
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
        public final List<Ingredient> ingredients;

        private EvolutionRule(String string, int n, int n2, EvolutionCandidate.Kind kind, int n3, int n4, String string2, String string3, List<Ingredient> list) {
            this.stableKey = string;
            this.fromSpeciesId = n;
            this.toSpeciesId = n2;
            this.kind = kind;
            this.requiredLevel = n3;
            this.costRank = n4;
            this.topologyProvenance = string2;
            this.recipeProvenance = string3;
            this.ingredients = Collections.unmodifiableList(new ArrayList<Ingredient>(list));
        }
    }

    private static final class Header {
        final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        private Header() {
        }

        static Header read(BufferedReader bufferedReader) throws IOException {
            String string = bufferedReader.readLine();
            if (string == null) {
                throw new IllegalStateException("Empty V4 resource");
            }
            Header header = new Header();
            String[] stringArray = string.split("\t", -1);
            for (int i = 0; i < stringArray.length; ++i) {
                header.indexes.put(stringArray[i], i);
            }
            return header;
        }

        String text(String[] stringArray, String string) {
            Integer n = this.indexes.get(string);
            if (n == null || n >= stringArray.length) {
                throw new IllegalStateException("Missing V4 column " + string);
            }
            return stringArray[n];
        }

        int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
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

