/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import java.util.List;
import vqsv.battle.data.BattleHeldItemRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattlePetSnapshot;
import vqsv.battle.model.BattleRenderUnit;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.model.VqsvBattleRenderAdapter;
import vqsv.pet.data.PetTaxonomyCatalog;
import vqsv.pet.data.PetTaxonomyEntry;
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.PetTraitDefinition;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.progression.EvolutionCandidate;
import vqsv.progression.UnifiedEvolutionCatalog;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;

public final class VqsvBattlePetStateView {
    public static final VqsvBattlePetStateView[] EMPTY_ARRAY = new VqsvBattlePetStateView[0];
    private static final String[] ELEMENT_NAMES = new String[]{"H\u1ecfa h\u1ec7", "M\u1ed9c h\u1ec7", "Th\u1ed5 h\u1ec7", "Th\u1ee7y h\u1ec7", "\u0110i\u1ec7n h\u1ec7", "Qu\u1ef7 h\u1ec7", "Phong h\u1ec7"};
    public final int rowIndex;
    public final int petIndex;
    public final boolean visible;
    public final boolean alive;
    public final boolean active;
    public final int speciesId;
    public final String name;
    public final int visualId;
    public final int level;
    public final int hp;
    public final int maxHp;
    public final int hpPercent;
    public final int expPercent;
    public final int attack;
    public final int defense;
    public final int speed;
    public final int elementId;
    public final String elementName;
    public final String relationText;
    public final String evolutionText;
    public final int heldItemId;
    public final int heldItemIconId;
    public final String heldItemName;
    public final int filledStars;
    public final int visibleStars;
    public final boolean taxonomyAvailable;
    public final String taxonomyElementName;
    public final int taxonomySpeciesId;
    public final String taxonomySpeciesName;
    public final int speciesTraitId;
    public final String speciesTraitKey;
    public final String speciesTraitName;
    public final String speciesTraitDescription;
    public final int physicalTraitId;
    public final String physicalTraitKey;
    public final String physicalTraitName;
    public final String physicalTraitDescription;
    public final int[] skillIds;
    public final int[] skillPp;
    public final int buffCount;
    public final int debuffCount;

    private VqsvBattlePetStateView(int n, int n2, boolean bl, boolean bl2, boolean bl3, int n3, String string, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, int n12, int n13, String string2, String string3, String string4, int n14, int n15, String string5, int n16, int n17, boolean bl4, String string6, int n18, String string7, int n19, String string8, String string9, String string10, int n20, String string11, String string12, String string13, int[] nArray, int[] nArray2, int n21, int n22) {
        this.rowIndex = n;
        this.petIndex = n2;
        this.visible = bl;
        this.alive = bl2;
        this.active = bl3;
        this.speciesId = n3;
        this.name = string;
        this.visualId = n4;
        this.level = n5;
        this.hp = n6;
        this.maxHp = n7;
        this.hpPercent = n8;
        this.expPercent = n9;
        this.attack = n10;
        this.defense = n11;
        this.speed = n12;
        this.elementId = n13;
        this.elementName = string2;
        this.relationText = string3;
        this.evolutionText = string4;
        this.heldItemId = n14;
        this.heldItemIconId = n15;
        this.heldItemName = string5;
        this.filledStars = n16;
        this.visibleStars = n17;
        this.taxonomyAvailable = bl4;
        this.taxonomyElementName = string6;
        this.taxonomySpeciesId = n18;
        this.taxonomySpeciesName = string7;
        this.speciesTraitId = n19;
        this.speciesTraitKey = string8;
        this.speciesTraitName = string9;
        this.speciesTraitDescription = string10;
        this.physicalTraitId = n20;
        this.physicalTraitKey = string11;
        this.physicalTraitName = string12;
        this.physicalTraitDescription = string13;
        this.skillIds = nArray == null ? new int[]{} : (int[])nArray.clone();
        this.skillPp = nArray2 == null ? new int[]{} : (int[])nArray2.clone();
        this.buffCount = Math.max(0, n21);
        this.debuffCount = Math.max(0, n22);
    }

    public static VqsvBattlePetStateView empty(int n) {
        return new VqsvBattlePetStateView(n, -1, false, false, false, -1, "", -1, 0, 0, 1, 0, 0, 0, 0, 0, -1, "", "", "", -1, -1, "", 0, 0, false, "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh", -1, "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh", -1, "", "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh", "Kh\u00f4ng c\u00f3 d\u1eef li\u1ec7u \u0111\u1eb7c t\u00ednh Ch\u1ee7ng h\u1ee3p l\u1ec7.", -1, "", "Ch\u01b0a x\u00e1c \u0111\u1ecbnh", "Thi\u00ean ph\u00fa ch\u01b0a \u0111\u01b0\u1ee3c g\u00e1n ho\u1eb7c d\u1eef li\u1ec7u l\u01b0u kh\u00f4ng h\u1ee3p l\u1ec7.", new int[0], new int[0], 0, 0);
    }

    public static VqsvBattlePetStateView fromPet(int n, int n2, BattlePetSnapshot battlePetSnapshot, boolean bl) {
        BattleUnit battleUnit = BattleUnit.fromPet(VqsvBattlePetStateView.battleSafeSnapshot(battlePetSnapshot), (byte)0);
        BattleRenderUnit battleRenderUnit = VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(battlePetSnapshot.speciesId);
        int n3 = battlePetSnapshot.heldItemId;
        BattleHeldItemRow battleHeldItemRow = n3 >= 0 ? VqsvBattleTables.instance().heldItem(n3) : null;
        int n4 = battlePetSnapshot.exp;
        short s = battlePetSnapshot.quality;
        TraitPresentation traitPresentation = VqsvBattlePetStateView.traitPresentation(battlePetSnapshot);
        return new VqsvBattlePetStateView(n, n2, true, battleUnit.alive(), bl, battlePetSnapshot.speciesId, battleRenderUnit.name, battleRenderUnit.visualId, battleUnit.level, battleUnit.hp(), battleUnit.maxHp(), VqsvBattlePetStateView.percent(battleUnit.hp(), battleUnit.maxHp()), VqsvBattlePetStateView.percent(n4, VqsvBattlePetStateView.sourceNextExp(battleUnit.level)), battleUnit.currentStats[2], battleUnit.currentStats[3], battleUnit.currentStats[4], battleRenderUnit.element, VqsvBattlePetStateView.elementName(battleRenderUnit.element), VqsvBattlePetStateView.elementName(battleRenderUnit.element), VqsvBattlePetStateView.evolutionText(battlePetSnapshot.speciesId, battleSpeciesRow), n3, battleHeldItemRow == null ? -1 : battleHeldItemRow.iconCell, battleHeldItemRow == null ? "" : battleHeldItemRow.name(""), VqsvBattlePetStateView.clamp(s, 1, 5), 5, traitPresentation.taxonomyAvailable, traitPresentation.elementName, traitPresentation.speciesId, traitPresentation.speciesName, traitPresentation.speciesTraitId, traitPresentation.speciesTraitKey, traitPresentation.speciesTraitName, traitPresentation.speciesTraitDescription, battlePetSnapshot.physicalTraitId, traitPresentation.physicalTraitKey, traitPresentation.physicalTraitName, traitPresentation.physicalTraitDescription, battlePetSnapshot.skillIds(), battlePetSnapshot.skillPp(), VqsvBattlePetStateView.countStatuses(battlePetSnapshot, StatusDefinition.Kind.BUFF), VqsvBattlePetStateView.countStatuses(battlePetSnapshot, StatusDefinition.Kind.DEBUFF));
    }

    private static int countStatuses(BattlePetSnapshot battlePetSnapshot, StatusDefinition.Kind kind) {
        int n = 0;
        for (StatusInstance statusInstance : battlePetSnapshot.statusInstances()) {
            if (statusInstance.definition.kind != kind) continue;
            ++n;
        }
        return n;
    }

    private static BattlePetSnapshot battleSafeSnapshot(BattlePetSnapshot battlePetSnapshot) {
        if (PetTraitCatalog.instance().physicalTrait(battlePetSnapshot.physicalTraitId) != null) {
            return battlePetSnapshot;
        }
        return new BattlePetSnapshot(battlePetSnapshot.speciesId, battlePetSnapshot.level, battlePetSnapshot.form, battlePetSnapshot.quality, battlePetSnapshot.nature, 0, battlePetSnapshot.currentHp, battlePetSnapshot.exp, battlePetSnapshot.heldItemId, battlePetSnapshot.skillIds(), battlePetSnapshot.skillPp(), battlePetSnapshot.buffSlots(), battlePetSnapshot.debuffSlots(), battlePetSnapshot.statusInstances());
    }

    private static TraitPresentation traitPresentation(BattlePetSnapshot battlePetSnapshot) {
        PetTraitCatalog petTraitCatalog = PetTraitCatalog.instance();
        PetTaxonomyEntry petTaxonomyEntry = PetTaxonomyCatalog.instance().byRuntimeSpeciesId(battlePetSnapshot.speciesId);
        UnifiedPetRecord unifiedPetRecord = UnifiedV4PetCatalog.isV4Species(battlePetSnapshot.speciesId) ? UnifiedV4PetCatalog.instance().byRuntimeId(battlePetSnapshot.speciesId) : null;
        PetTraitDefinition petTraitDefinition = unifiedPetRecord == null ? null : petTraitCatalog.byStableKey(unifiedPetRecord.speciesTraitKey);
        PetTraitDefinition petTraitDefinition2 = petTaxonomyEntry == null ? petTraitDefinition : petTraitCatalog.speciesTrait(petTaxonomyEntry.speciesTraitId);
        PetTraitDefinition petTraitDefinition3 = petTraitCatalog.physicalTrait(battlePetSnapshot.physicalTraitId);
        return new TraitPresentation((petTaxonomyEntry != null || unifiedPetRecord != null) && petTraitDefinition2 != null, petTaxonomyEntry != null ? petTaxonomyEntry.combatElement.displayName : (unifiedPetRecord == null ? "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh" : unifiedPetRecord.elementKey), petTaxonomyEntry != null ? petTaxonomyEntry.species.runtimeId : (unifiedPetRecord == null ? -1 : unifiedPetRecord.speciesId), petTaxonomyEntry != null ? petTaxonomyEntry.species.displayName : (unifiedPetRecord == null ? "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh" : unifiedPetRecord.speciesKey), petTraitDefinition2 == null ? -1 : petTraitDefinition2.runtimeId, petTraitDefinition2 == null ? "" : petTraitDefinition2.stableKey, petTraitDefinition2 == null ? "Kh\u00f4ng x\u00e1c \u0111\u1ecbnh" : petTraitDefinition2.name, petTraitDefinition2 == null ? "Kh\u00f4ng c\u00f3 d\u1eef li\u1ec7u \u0111\u1eb7c t\u00ednh Ch\u1ee7ng h\u1ee3p l\u1ec7." : petTraitDefinition2.description, petTraitDefinition3 == null ? "" : petTraitDefinition3.stableKey, petTraitDefinition3 == null ? "Ch\u01b0a x\u00e1c \u0111\u1ecbnh" : petTraitDefinition3.name, petTraitDefinition3 == null ? "Thi\u00ean ph\u00fa ch\u01b0a \u0111\u01b0\u1ee3c g\u00e1n ho\u1eb7c d\u1eef li\u1ec7u l\u01b0u kh\u00f4ng h\u1ee3p l\u1ec7." : petTraitDefinition3.description);
    }

    private static String evolutionText(int n, BattleSpeciesRow battleSpeciesRow) {
        if (UnifiedV4PetCatalog.isV4Species(n)) {
            StringBuilder stringBuilder = new StringBuilder();
            for (UnifiedV4PetCatalog.EvolutionRule evolutionRule : UnifiedV4PetCatalog.instance().evolutionsFrom(n)) {
                if (evolutionRule.kind != EvolutionCandidate.Kind.EVOLUTION) continue;
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(" / ");
                }
                stringBuilder.append("Ti\u1ebfn h\u00f3a");
                String string = VqsvBattlePetStateView.speciesName(evolutionRule.toSpeciesId);
                if (string.isEmpty()) continue;
                stringBuilder.append(" > ").append(string);
            }
            return stringBuilder.toString();
        }
        List<UnifiedEvolutionCatalog.Rule> list = UnifiedEvolutionCatalog.instance().evolutionsFrom(n);
        if (!list.isEmpty()) {
            StringBuilder stringBuilder = new StringBuilder();
            for (UnifiedEvolutionCatalog.Rule rule : list) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(" / ");
                }
                stringBuilder.append(rule.kind == EvolutionCandidate.Kind.MUTATION ? "D\u1ecb h\u00f3a" : "Ti\u1ebfn h\u00f3a");
                String string = VqsvBattlePetStateView.speciesName(rule.toSpeciesId);
                if (string.isEmpty()) continue;
                stringBuilder.append(" > ").append(string);
            }
            return stringBuilder.toString();
        }
        if (battleSpeciesRow != null && battleSpeciesRow.evolutionSpeciesId >= 0) {
            String string = battleSpeciesRow.evolutionKind == 3 ? "D\u1ecb h\u00f3a" : "Ti\u1ebfn h\u00f3a";
            String string2 = VqsvBattlePetStateView.speciesName(battleSpeciesRow.evolutionSpeciesId);
            return string2.isEmpty() ? string : string + " > " + string2;
        }
        return battleSpeciesRow == null ? "Ch\u01b0a x\u00e1c \u0111\u1ecbnh" : "";
    }

    private static String speciesName(int n) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        return battleSpeciesRow == null ? "" : battleSpeciesRow.name("");
    }

    private static String elementName(int n) {
        if (n < 0 || n >= ELEMENT_NAMES.length) {
            return "";
        }
        return ELEMENT_NAMES[n];
    }

    private static int sourceNextExp(int n) {
        int n2 = n >= 50 ? 50 : Math.max(1, n + 1);
        return Math.max(1, n2 * 15 * n2 - 200);
    }

    private static int percent(int n, int n2) {
        return VqsvBattlePetStateView.clamp(n * 100 / Math.max(1, n2), 0, 100);
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static final class TraitPresentation {
        final boolean taxonomyAvailable;
        final String elementName;
        final int speciesId;
        final String speciesName;
        final int speciesTraitId;
        final String speciesTraitKey;
        final String speciesTraitName;
        final String speciesTraitDescription;
        final String physicalTraitKey;
        final String physicalTraitName;
        final String physicalTraitDescription;

        TraitPresentation(boolean bl, String string, int n, String string2, int n2, String string3, String string4, String string5, String string6, String string7, String string8) {
            this.taxonomyAvailable = bl;
            this.elementName = string;
            this.speciesId = n;
            this.speciesName = string2;
            this.speciesTraitId = n2;
            this.speciesTraitKey = string3;
            this.speciesTraitName = string4;
            this.speciesTraitDescription = string5;
            this.physicalTraitKey = string6;
            this.physicalTraitName = string7;
            this.physicalTraitDescription = string8;
        }
    }
}

