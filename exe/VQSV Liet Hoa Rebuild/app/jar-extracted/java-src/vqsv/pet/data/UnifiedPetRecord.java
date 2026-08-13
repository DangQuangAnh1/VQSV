/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

import java.util.Map;
import vqsv.pet.PetQuality;
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.PetTraitDefinition;
import vqsv.pet.data.PetTraitSlotType;

public final class UnifiedPetRecord {
    public final int runtimeId;
    public final String stableKey;
    public final int sourceGameId;
    public final String name;
    public final String description;
    public final int elementId;
    public final String elementKey;
    public final int speciesId;
    public final String speciesKey;
    public final String speciesTraitKey;
    public final int speciesTraitId;
    public final int defaultQuality;
    public final int rarity;
    public final int visualId;
    public final int spriteGroup;
    public final int spriteVariant;
    public final String locationsJson;
    public final String acquisitionCode;
    public final String provenanceJson;
    public final String balanceVersion;
    private final int[] base;
    private final int[] growth;
    private final int[] offset;
    private final boolean[] perTenLevels;

    UnifiedPetRecord(String[] stringArray, Header header, PetTraitCatalog petTraitCatalog) {
        this.runtimeId = header.integer(stringArray, "runtime_id");
        this.stableKey = header.text(stringArray, "pet_key");
        this.sourceGameId = header.integer(stringArray, "source_game_id");
        this.name = header.text(stringArray, "name");
        this.description = header.text(stringArray, "description");
        this.elementId = header.integer(stringArray, "element_id");
        this.elementKey = header.text(stringArray, "element_key");
        this.speciesId = header.integer(stringArray, "species_id");
        this.speciesKey = header.text(stringArray, "species_key");
        this.speciesTraitKey = header.text(stringArray, "species_trait_key");
        PetTraitDefinition petTraitDefinition = petTraitCatalog.byStableKey(this.speciesTraitKey);
        if (petTraitDefinition == null || petTraitDefinition.slotType != PetTraitSlotType.SPECIES) {
            throw new IllegalStateException("Unknown species trait " + this.speciesTraitKey);
        }
        this.speciesTraitId = petTraitDefinition.runtimeId;
        this.defaultQuality = header.integer(stringArray, "default_quality");
        this.rarity = header.integer(stringArray, "rarity");
        this.visualId = header.integer(stringArray, "visual_id");
        this.spriteGroup = header.integer(stringArray, "sprite_group");
        this.spriteVariant = header.integer(stringArray, "sprite_variant");
        this.base = new int[]{header.integer(stringArray, "hp_base"), header.integer(stringArray, "strength_base"), header.integer(stringArray, "defense_base"), header.integer(stringArray, "agility_base")};
        this.growth = new int[]{header.integer(stringArray, "hp_growth"), header.integer(stringArray, "strength_growth"), header.integer(stringArray, "defense_growth"), header.integer(stringArray, "agility_growth")};
        this.offset = new int[]{header.integer(stringArray, "hp_offset"), header.integer(stringArray, "strength_offset"), header.integer(stringArray, "defense_offset"), header.integer(stringArray, "agility_offset")};
        this.perTenLevels = new boolean[]{false, false, true, true};
        this.locationsJson = header.text(stringArray, "locations_json");
        this.acquisitionCode = header.text(stringArray, "acquisition_code");
        this.provenanceJson = header.text(stringArray, "provenance_json");
        this.balanceVersion = header.text(stringArray, "balance_version");
    }

    public int stat(int n, int n2, int n3) {
        if (n < 0 || n >= this.base.length) {
            throw new IllegalArgumentException("Unknown Pet stat index " + n);
        }
        int n4 = Math.max(1, Math.min(50, n2));
        int n5 = PetQuality.statPercent(PetQuality.resolve(n3, this.defaultQuality));
        int n6 = this.perTenLevels[n] ? (this.base[n] + this.offset[n]) * 10 + this.growth[n] * n4 : (this.base[n] + this.offset[n] + this.growth[n] * n4) * 10;
        return Math.floorDiv(n6 * n5, 1000);
    }

    static final class Header {
        private final Map<String, Integer> indexes;

        Header(Map<String, Integer> map) {
            this.indexes = map;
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

