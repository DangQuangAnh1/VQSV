/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.util.List;
import vqsv.battle.data.EvolutionStatFloor;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.pet.PetQuality;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.pet.data.UnifiedV4PetCatalog;

public final class BattleSpeciesRow {
    public final int id;
    public final int nameTextId;
    public final int element;
    public final int evolutionKind;
    public final int quality;
    public final int rarity;
    public final int baseHp;
    public final int spriteId;
    public final int learnGroup;
    public final int evolutionSpeciesId;
    public final int evolutionMaterialId;
    public final int evolutionMaterialNeed;
    public final int relationClass;
    private final short[] raw;
    private final VqsvBattleTables tables;
    private final UnifiedPetRecord unified;

    BattleSpeciesRow(VqsvBattleTables vqsvBattleTables, int n, short[] sArray) {
        this.tables = vqsvBattleTables;
        this.id = n;
        this.raw = sArray;
        this.unified = null;
        this.nameTextId = VqsvBattleTables.get(sArray, 0, -1);
        this.element = VqsvBattleTables.get(sArray, 1, -1);
        this.evolutionKind = VqsvBattleTables.get(sArray, 2, -1);
        this.quality = VqsvBattleTables.get(sArray, 3, 1);
        this.rarity = VqsvBattleTables.get(sArray, 4, 5);
        this.baseHp = VqsvBattleTables.get(sArray, 5, 0);
        this.spriteId = VqsvBattleTables.get(sArray, 17, -1);
        this.learnGroup = VqsvBattleTables.get(sArray, 18, -1);
        this.evolutionSpeciesId = VqsvBattleTables.get(sArray, 19, -1);
        this.evolutionMaterialId = VqsvBattleTables.get(sArray, 20, -13) + 12;
        this.evolutionMaterialNeed = VqsvBattleTables.get(sArray, 21, 0);
        this.relationClass = VqsvBattleTables.get(sArray, 22, 0);
    }

    BattleSpeciesRow(VqsvBattleTables vqsvBattleTables, UnifiedPetRecord unifiedPetRecord) {
        this.tables = vqsvBattleTables;
        this.id = unifiedPetRecord.runtimeId;
        this.raw = null;
        this.unified = unifiedPetRecord;
        this.nameTextId = -1;
        this.element = unifiedPetRecord.elementId;
        this.evolutionKind = 0;
        this.quality = unifiedPetRecord.defaultQuality;
        this.rarity = unifiedPetRecord.rarity;
        this.baseHp = unifiedPetRecord.stat(0, 1, 3);
        this.spriteId = unifiedPetRecord.visualId;
        this.learnGroup = unifiedPetRecord.sourceGameId;
        int n = -1;
        int n2 = -1;
        int n3 = 0;
        if (UnifiedV4PetCatalog.isV4Species(unifiedPetRecord.runtimeId)) {
            List<UnifiedV4PetCatalog.EvolutionRule> list = UnifiedV4PetCatalog.instance().evolutionsFrom(unifiedPetRecord.runtimeId);
            UnifiedV4PetCatalog.EvolutionRule evolutionRule = list.isEmpty() ? null : list.get(0);
            n = evolutionRule == null ? -1 : evolutionRule.toSpeciesId;
            UnifiedV4PetCatalog.Ingredient ingredient = evolutionRule == null || evolutionRule.ingredients.isEmpty() ? null : evolutionRule.ingredients.get(0);
            n2 = ingredient == null ? -1 : ingredient.runtimeMaterialId;
            n3 = ingredient == null ? 0 : ingredient.quantity;
        } else {
            List<UnifiedPetCatalog.EvolutionRule> list = UnifiedPetCatalog.instance().evolutionsFrom(unifiedPetRecord.runtimeId);
            UnifiedPetCatalog.EvolutionRule evolutionRule = list.isEmpty() ? null : list.get(0);
            n = evolutionRule == null ? -1 : evolutionRule.toSpeciesId;
            UnifiedPetCatalog.EvolutionIngredient evolutionIngredient = evolutionRule == null || evolutionRule.ingredients.isEmpty() ? null : evolutionRule.ingredients.get(0);
            n2 = evolutionIngredient == null ? -1 : evolutionIngredient.runtimeMaterialId;
            n3 = evolutionIngredient == null ? 0 : evolutionIngredient.quantity;
        }
        this.evolutionSpeciesId = n;
        this.evolutionMaterialId = n2;
        this.evolutionMaterialNeed = n3;
        this.relationClass = 0;
    }

    public boolean validForBattle() {
        return this.unified != null || this.raw.length >= 23;
    }

    public boolean releaseProtected() {
        return this.relationClass == 2;
    }

    public int defaultQuality() {
        return PetQuality.resolve(this.quality, 3);
    }

    public int resolveQuality(int n) {
        return PetQuality.resolve(n, this.defaultQuality());
    }

    public String name(String string) {
        return this.unified == null ? this.tables.text(this.nameTextId, string) : this.unified.name;
    }

    public int statHp(int n, int n2) {
        return this.stat(0, n, n2);
    }

    public int statAttack(int n, int n2) {
        return this.stat(1, n, n2);
    }

    public int statDefense(int n, int n2) {
        return this.stat(2, n, n2);
    }

    public int statSpeed(int n, int n2) {
        return this.stat(3, n, n2);
    }

    private int stat(int n, int n2, int n3) {
        int n4 = this.resolveQuality(n3);
        int n5 = this.rawStat(n, n2, n4);
        return EvolutionStatFloor.apply(this.tables, this.id, n, n2, n4, n5);
    }

    int rawStat(int n, int n2, int n3) {
        int n4 = this.resolveQuality(n3);
        if (this.unified != null) {
            return this.unified.stat(n, n2, n4);
        }
        switch (n) {
            case 0: {
                return this.tables.petStatProfileOwner().hp(this.id, this.raw, n2, n4);
            }
            case 1: {
                return this.tables.petStatProfileOwner().strength(this.id, this.raw, n2, n4);
            }
            case 2: {
                return this.tables.petStatProfileOwner().defense(this.id, this.raw, n2, n4);
            }
            case 3: {
                return this.tables.petStatProfileOwner().agility(this.id, this.raw, n2, n4);
            }
        }
        throw new IllegalArgumentException("Unknown Pet stat index " + n);
    }

    public String shortDebugName() {
        return this.name("species " + this.id) + "[id=" + this.id + ",element=" + this.element + ",sprite=" + this.spriteId + ",relationClass=" + this.relationClass + "]";
    }
}

