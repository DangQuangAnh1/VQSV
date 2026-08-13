/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import vqsv.pet.data.CanonicalCsvResource;
import vqsv.pet.data.PetCombatElement;
import vqsv.pet.data.PetSpecies;
import vqsv.pet.data.PetTaxonomyEntry;
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.PetTraitDefinition;
import vqsv.pet.data.PetTraitProfileVersion;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedPetRecord;

public final class PetTaxonomyCatalog {
    private static final int LIET_HOA_COUNT = 100;
    private static final int PET_COUNT = 202;
    private static final String RESOURCE = "/vqsv/data/unified/pet-traits/unified-pet-traits-v2/taxonomy.csv";
    private static final PetTaxonomyCatalog INSTANCE = PetTaxonomyCatalog.load(PetTraitCatalog.instance());
    private final PetTaxonomyEntry[] entries;

    private PetTaxonomyCatalog(PetTaxonomyEntry[] petTaxonomyEntryArray) {
        this.entries = petTaxonomyEntryArray;
    }

    public static PetTaxonomyCatalog instance() {
        return INSTANCE;
    }

    public PetTraitProfileVersion profileVersion() {
        return PetTraitProfileVersion.UNIFIED_PET_TRAITS_V2;
    }

    public int recordCount() {
        return this.entries.length;
    }

    public PetTaxonomyEntry byRuntimeSpeciesId(int n) {
        return n < 0 || n >= this.entries.length ? null : this.entries[n];
    }

    private static PetTaxonomyCatalog load(PetTraitCatalog petTraitCatalog) {
        Object object;
        Object object2;
        List<List<String>> list = CanonicalCsvResource.read(RESOURCE, "runtime_id", "pet_key", "combat_element_id", "combat_element_key", "species_id", "species_key", "species_trait_id", "species_trait_key", "provenance");
        if (list.size() != 100) {
            throw new IllegalStateException("Unified Li\u1ec7t H\u1ecfa taxonomy requires exactly 100 rows.");
        }
        PetTaxonomyEntry[] petTaxonomyEntryArray = new PetTaxonomyEntry[202];
        HashMap<PetSpecies, Integer> hashMap = new HashMap<PetSpecies, Integer>();
        HashSet<String> hashSet = new HashSet<String>();
        for (List<String> object3 : list) {
            int n = PetTaxonomyCatalog.integer(object3, 0, "runtime_id");
            object2 = String.format("LH-%03d", n);
            if (n < 0 || n >= 100 || petTaxonomyEntryArray[n] != null || !object2.equals(object3.get(1))) {
                throw new IllegalStateException("Li\u1ec7t H\u1ecfa taxonomy stable-ID mismatch at " + object3.get(1));
            }
            object = PetCombatElement.require(PetTaxonomyCatalog.integer(object3, 2, "combat_element_id"), PetTaxonomyCatalog.required(object3, 3, "combat_element_key"));
            PetSpecies petSpecies = PetSpecies.require(PetTaxonomyCatalog.integer(object3, 4, "species_id"), PetTaxonomyCatalog.required(object3, 5, "species_key"));
            int n2 = PetTaxonomyCatalog.integer(object3, 6, "species_trait_id");
            String string = PetTaxonomyCatalog.required(object3, 7, "species_trait_key");
            PetTraitDefinition petTraitDefinition = petTraitCatalog.speciesTrait(n2);
            if (petTraitDefinition == null || !petTraitDefinition.stableKey.equals(string) || petTraitDefinition.species != petSpecies) {
                throw new IllegalStateException("Li\u1ec7t H\u1ecfa taxonomy trait/species mismatch for " + object2);
            }
            String string2 = PetTaxonomyCatalog.required(object3, 8, "provenance");
            if (!"unified_design".equals(string2)) {
                throw new IllegalStateException("Li\u1ec7t H\u1ecfa taxonomy lacks unified_design provenance for " + object2);
            }
            petTaxonomyEntryArray[n] = new PetTaxonomyEntry(n, (String)object2, (PetCombatElement)((Object)object), petSpecies, n2, string, string2);
            hashMap.put(petSpecies, hashMap.getOrDefault((Object)petSpecies, 0) + 1);
            hashSet.add(string);
        }
        PetTaxonomyCatalog.requireCount(hashMap, PetSpecies.THUC_VAT, 12);
        PetTaxonomyCatalog.requireCount(hashMap, PetSpecies.KIM_LOAI, 17);
        PetTaxonomyCatalog.requireCount(hashMap, PetSpecies.PHI_HANH, 16);
        PetTaxonomyCatalog.requireCount(hashMap, PetSpecies.MANH_THU, 42);
        PetTaxonomyCatalog.requireCount(hashMap, PetSpecies.HAI_DUONG, 13);
        if (hashSet.size() != 20) {
            throw new IllegalStateException("All 20 species traits must be used by the Li\u1ec7t H\u1ecfa taxonomy.");
        }
        for (UnifiedPetRecord unifiedPetRecord : UnifiedPetCatalog.instance().records()) {
            PetCombatElement petCombatElement = PetCombatElement.require(unifiedPetRecord.elementId, unifiedPetRecord.elementKey);
            object2 = PetSpecies.require(unifiedPetRecord.speciesId, unifiedPetRecord.speciesKey);
            object = petTraitCatalog.speciesTrait(unifiedPetRecord.speciesTraitId);
            if (object == null || !((PetTraitDefinition)object).stableKey.equals(unifiedPetRecord.speciesTraitKey) || ((PetTraitDefinition)object).species != object2 || petTaxonomyEntryArray[unifiedPetRecord.runtimeId] != null) {
                throw new IllegalStateException("Cau Vong taxonomy trait/species mismatch for " + unifiedPetRecord.stableKey);
            }
            petTaxonomyEntryArray[unifiedPetRecord.runtimeId] = new PetTaxonomyEntry(unifiedPetRecord.runtimeId, unifiedPetRecord.stableKey, petCombatElement, (PetSpecies)((Object)object2), unifiedPetRecord.speciesTraitId, unifiedPetRecord.speciesTraitKey, "unified_design");
        }
        for (int i = 0; i < petTaxonomyEntryArray.length; ++i) {
            if (petTaxonomyEntryArray[i] != null) continue;
            throw new IllegalStateException("Missing unified taxonomy runtime ID " + i);
        }
        return new PetTaxonomyCatalog(petTaxonomyEntryArray);
    }

    private static void requireCount(Map<PetSpecies, Integer> map, PetSpecies petSpecies, int n) {
        if (map.getOrDefault((Object)petSpecies, 0) != n) {
            throw new IllegalStateException("Unexpected Li\u1ec7t H\u1ecfa taxonomy count for " + petSpecies.stableKey);
        }
    }

    private static String required(List<String> list, int n, String string) {
        String string2 = list.get(n);
        if (string2 == null || string2.isEmpty()) {
            throw new IllegalStateException("Pet taxonomy resource is missing " + string + ".");
        }
        return string2;
    }

    private static int integer(List<String> list, int n, String string) {
        try {
            return Integer.parseInt(list.get(n));
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalStateException("Invalid Pet taxonomy integer field " + string, numberFormatException);
        }
    }
}

