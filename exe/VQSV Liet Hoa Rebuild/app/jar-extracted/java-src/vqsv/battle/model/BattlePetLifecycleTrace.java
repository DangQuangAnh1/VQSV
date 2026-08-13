/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.List;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleRenderUnit;
import vqsv.battle.model.BattleUnit;
import vqsv.pet.PetState;
import vqsv.pet.data.UnifiedV4PetCatalog;

public final class BattlePetLifecycleTrace {
    private static final String PROPERTY = "vqsv.targetTrace";

    private BattlePetLifecycleTrace() {
    }

    public static void emit(List<String> list, String string, String string2, int n, boolean bl, int n2, PetState petState, PetState petState2, BattleUnit battleUnit, BattleRenderUnit battleRenderUnit, List<PetState> list2) {
        if (!Boolean.parseBoolean(System.getProperty(PROPERTY, "false"))) {
            return;
        }
        String string3 = BattlePetLifecycleTrace.format(string, string2, n, bl, n2, petState, petState2, battleUnit, battleRenderUnit, list2);
        System.out.println(string3);
        if (list != null) {
            list.add(string3);
        }
    }

    public static String format(String string, String string2, int n, boolean bl, int n2, PetState petState, PetState petState2, BattleUnit battleUnit, BattleRenderUnit battleRenderUnit, List<PetState> list) {
        return "[PET-LIFECYCLE-TRACE] stage=" + BattlePetLifecycleTrace.safe(string) + " state=" + BattlePetLifecycleTrace.safe(string2) + " turn=" + n + " forced=" + bl + " selectedIndex=" + n2 + " activeState=" + BattlePetLifecycleTrace.pet(petState) + " selectedState=" + BattlePetLifecycleTrace.pet(petState2) + " activeUnit=" + BattlePetLifecycleTrace.unit(battleUnit) + " render=" + BattlePetLifecycleTrace.render(battleRenderUnit) + " stateUnitSpeciesMatch=" + BattlePetLifecycleTrace.speciesMatches(petState, battleUnit) + " unitRenderSpeciesMatch=" + BattlePetLifecycleTrace.speciesMatches(battleUnit, battleRenderUnit) + " roster=" + BattlePetLifecycleTrace.roster(list);
    }

    private static boolean speciesMatches(PetState petState, BattleUnit battleUnit) {
        return petState != null && battleUnit != null && petState.speciesId == battleUnit.speciesId;
    }

    private static boolean speciesMatches(BattleUnit battleUnit, BattleRenderUnit battleRenderUnit) {
        return battleUnit != null && battleRenderUnit != null && battleUnit.speciesId == battleRenderUnit.speciesId;
    }

    private static String pet(PetState petState) {
        if (petState == null) {
            return "null";
        }
        return "{species=" + petState.speciesId + ",key=" + BattlePetLifecycleTrace.stableKey(petState.speciesId) + ",name=" + BattlePetLifecycleTrace.name(petState.speciesId) + ",hp=" + petState.currentHp + ",active=" + petState.sourceK() + "}";
    }

    private static String unit(BattleUnit battleUnit) {
        if (battleUnit == null) {
            return "null";
        }
        return "{species=" + battleUnit.speciesId + ",key=" + BattlePetLifecycleTrace.stableKey(battleUnit.speciesId) + ",name=" + BattlePetLifecycleTrace.name(battleUnit.speciesId) + ",hp=" + battleUnit.hp() + ",maxHp=" + battleUnit.maxHp() + ",visual=" + battleUnit.visualSpriteId + "}";
    }

    private static String render(BattleRenderUnit battleRenderUnit) {
        if (battleRenderUnit == null) {
            return "null";
        }
        return "{species=" + battleRenderUnit.speciesId + ",key=" + BattlePetLifecycleTrace.stableKey(battleRenderUnit.speciesId) + ",name=" + BattlePetLifecycleTrace.safe(battleRenderUnit.name) + ",maxHp=" + battleRenderUnit.maxHp + ",visual=" + battleRenderUnit.visualId + "}";
    }

    private static String roster(List<PetState> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        StringBuilder stringBuilder = new StringBuilder("[");
        for (int i = 0; i < list.size(); ++i) {
            if (i > 0) {
                stringBuilder.append(';');
            }
            stringBuilder.append(i).append(':').append(BattlePetLifecycleTrace.pet(list.get(i)));
        }
        return stringBuilder.append(']').toString();
    }

    private static String name(int n) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        return BattlePetLifecycleTrace.safe((String)(battleSpeciesRow == null ? "species_" + n : battleSpeciesRow.name("species_" + n)));
    }

    private static String stableKey(int n) {
        if (n >= 0 && n < 100) {
            return String.format("LH-%03d", n);
        }
        if (n >= 100 && n < 202) {
            return String.format("CV-%03d", n - 100);
        }
        if (UnifiedV4PetCatalog.isV4Species(n)) {
            String string = UnifiedV4PetCatalog.instance().petKey(n);
            return string == null ? "UNKNOWN-" + n : string;
        }
        return "UNKNOWN-" + n;
    }

    private static String safe(String string) {
        if (string == null || string.isBlank()) {
            return "UNKNOWN";
        }
        return string.trim().replaceAll("\\s+", "_");
    }
}

