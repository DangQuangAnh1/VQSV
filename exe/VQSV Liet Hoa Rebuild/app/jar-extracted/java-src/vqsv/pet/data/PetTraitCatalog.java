/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import vqsv.pet.data.CanonicalCsvResource;
import vqsv.pet.data.PetSpecies;
import vqsv.pet.data.PetTraitDefinition;
import vqsv.pet.data.PetTraitPolarity;
import vqsv.pet.data.PetTraitProfileVersion;
import vqsv.pet.data.PetTraitSlotType;

public final class PetTraitCatalog {
    private static final String RESOURCE_ROOT = "/vqsv/data/unified/pet-traits/unified-pet-traits-v2/";
    private static final String[] PHYSICAL_KEYS = new String[]{"TC-00", "TC-01", "TC-02", "TC-03", "TC-04", "TC-05", "TC-06", "TC-07", "TC-08", "TC-09", "TC-10", "TC-11", "TC-12", "V4-TRAIT-00", "V4-TRAIT-01", "V4-TRAIT-02", "V4-TRAIT-03", "V4-TRAIT-04", "V4-TRAIT-05"};
    private static final String[] SPECIES_KEYS = new String[]{"HD-01", "HD-02", "HD-03", "HD-04", "KL-01", "KL-02", "KL-03", "KL-04", "MT-01", "MT-02", "MT-03", "MT-04", "PH-01", "PH-02", "PH-03", "PH-04", "TV-01", "TV-02", "TV-03", "TV-04"};
    private static final PetTraitCatalog INSTANCE = PetTraitCatalog.load();
    private final PetTraitDefinition[] physicalTraits;
    private final PetTraitDefinition[] speciesTraits;
    private final Map<String, PetTraitDefinition> byStableKey;

    private PetTraitCatalog(PetTraitDefinition[] petTraitDefinitionArray, PetTraitDefinition[] petTraitDefinitionArray2, Map<String, PetTraitDefinition> map) {
        this.physicalTraits = petTraitDefinitionArray;
        this.speciesTraits = petTraitDefinitionArray2;
        this.byStableKey = Collections.unmodifiableMap(map);
    }

    public static PetTraitCatalog instance() {
        return INSTANCE;
    }

    public PetTraitProfileVersion profileVersion() {
        return PetTraitProfileVersion.UNIFIED_PET_TRAITS_V2;
    }

    public int traitCount() {
        return this.byStableKey.size();
    }

    public PetTraitDefinition physicalTrait(int n) {
        return n < 0 || n >= this.physicalTraits.length ? null : this.physicalTraits[n];
    }

    public PetTraitDefinition speciesTrait(int n) {
        return n < 0 || n >= this.speciesTraits.length ? null : this.speciesTraits[n];
    }

    public PetTraitDefinition byStableKey(String string) {
        return this.byStableKey.get(string);
    }

    public List<PetTraitDefinition> physicalTraits() {
        ArrayList arrayList = new ArrayList();
        Collections.addAll(arrayList, this.physicalTraits);
        return Collections.unmodifiableList(arrayList);
    }

    public List<PetTraitDefinition> speciesTraits() {
        ArrayList arrayList = new ArrayList();
        Collections.addAll(arrayList, this.speciesTraits);
        return Collections.unmodifiableList(arrayList);
    }

    private static PetTraitCatalog load() {
        List<List<String>> list = CanonicalCsvResource.read("/vqsv/data/unified/pet-traits/unified-pet-traits-v2/traits.csv", "runtime_id", "trait_key", "slot_type", "species_id", "species_key", "name", "polarity", "description", "parameters_json", "roll_weight", "is_cleanse_eligible", "is_active", "provenance");
        if (list.size() != PHYSICAL_KEYS.length + SPECIES_KEYS.length) {
            throw new IllegalStateException("Unified Pet trait catalog requires exactly 39 rows.");
        }
        PetTraitDefinition[] petTraitDefinitionArray = new PetTraitDefinition[PHYSICAL_KEYS.length];
        PetTraitDefinition[] petTraitDefinitionArray2 = new PetTraitDefinition[SPECIES_KEYS.length];
        HashMap<String, PetTraitDefinition> hashMap = new HashMap<String, PetTraitDefinition>();
        for (List<String> list2 : list) {
            PetSpecies petSpecies;
            int n = PetTraitCatalog.integer(list2, 0, "runtime_id");
            String string = PetTraitCatalog.required(list2, 1, "trait_key");
            PetTraitSlotType petTraitSlotType = PetTraitSlotType.require(PetTraitCatalog.required(list2, 2, "slot_type"));
            int n2 = PetTraitCatalog.integer(list2, 3, "species_id");
            String string2 = list2.get(4);
            PetSpecies petSpecies2 = petSpecies = petTraitSlotType == PetTraitSlotType.PHYSICAL ? null : PetSpecies.require(n2, string2);
            if (!(petTraitSlotType != PetTraitSlotType.PHYSICAL || n2 == -1 && string2.isEmpty())) {
                throw new IllegalStateException("Physical Pet trait must not own species metadata: " + string);
            }
            String string3 = PetTraitCatalog.required(list2, 8, "parameters_json");
            if (!(string3.equals("[]") || string3.startsWith("{") && string3.endsWith("}"))) {
                throw new IllegalStateException("Pet trait parameters are not canonical JSON: " + string);
            }
            int n3 = PetTraitCatalog.integer(list2, 9, "roll_weight");
            boolean bl = PetTraitCatalog.booleanValue(list2, 10, "is_cleanse_eligible");
            if (!PetTraitCatalog.booleanValue(list2, 11, "is_active")) {
                throw new IllegalStateException("Inactive Pet trait cannot enter runtime: " + string);
            }
            String string4 = PetTraitCatalog.required(list2, 12, "provenance");
            if (!"unified_design".equals(string4)) {
                throw new IllegalStateException("Pet trait lacks unified_design provenance: " + string);
            }
            PetTraitDefinition petTraitDefinition = new PetTraitDefinition(n, string, petTraitSlotType, petSpecies, PetTraitCatalog.required(list2, 5, "name"), PetTraitPolarity.require(PetTraitCatalog.required(list2, 6, "polarity")), PetTraitCatalog.required(list2, 7, "description"), string3, n3, bl, string4);
            if (hashMap.put(string, petTraitDefinition) != null) {
                throw new IllegalStateException("Duplicate stable Pet trait key: " + string);
            }
            if (petTraitSlotType == PetTraitSlotType.PHYSICAL) {
                PetTraitCatalog.requireIdentity(petTraitDefinition, petTraitDefinitionArray, PHYSICAL_KEYS, 1);
                continue;
            }
            PetTraitCatalog.requireIdentity(petTraitDefinition, petTraitDefinitionArray2, SPECIES_KEYS, 0);
        }
        PetTraitCatalog.requireComplete(petTraitDefinitionArray, "physical");
        PetTraitCatalog.requireComplete(petTraitDefinitionArray2, "species");
        return new PetTraitCatalog(petTraitDefinitionArray, petTraitDefinitionArray2, hashMap);
    }

    private static void requireIdentity(PetTraitDefinition petTraitDefinition, PetTraitDefinition[] petTraitDefinitionArray, String[] stringArray, int n) {
        int n2 = petTraitDefinition.runtimeId;
        if (n2 < 0 || n2 >= petTraitDefinitionArray.length || !stringArray[n2].equals(petTraitDefinition.stableKey) || petTraitDefinition.rollWeight != n || petTraitDefinitionArray[n2] != null) {
            throw new IllegalStateException("Pet trait stable-ID contract mismatch: " + petTraitDefinition.stableKey);
        }
        petTraitDefinitionArray[n2] = petTraitDefinition;
    }

    private static void requireComplete(PetTraitDefinition[] petTraitDefinitionArray, String string) {
        for (int i = 0; i < petTraitDefinitionArray.length; ++i) {
            if (petTraitDefinitionArray[i] != null) continue;
            throw new IllegalStateException("Missing " + string + " Pet trait runtime ID " + i);
        }
    }

    private static String required(List<String> list, int n, String string) {
        String string2 = list.get(n);
        if (string2 == null || string2.isEmpty()) {
            throw new IllegalStateException("Pet trait resource is missing " + string + ".");
        }
        return string2;
    }

    private static int integer(List<String> list, int n, String string) {
        try {
            return Integer.parseInt(list.get(n));
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalStateException("Invalid Pet trait integer field " + string, numberFormatException);
        }
    }

    private static boolean booleanValue(List<String> list, int n, String string) {
        int n2 = PetTraitCatalog.integer(list, n, string);
        if (n2 != 0 && n2 != 1) {
            throw new IllegalStateException("Invalid Pet trait boolean field " + string);
        }
        return n2 == 1;
    }
}

