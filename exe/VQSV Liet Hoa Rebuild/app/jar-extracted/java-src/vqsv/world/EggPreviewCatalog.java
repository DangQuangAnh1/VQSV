/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.world.UnifiedWorldAcquisitionCatalog;
import vqsv.world.V4EggCatalog;

public final class EggPreviewCatalog {
    private EggPreviewCatalog() {
    }

    public static List<Entry> entries(int n) {
        int n2;
        Object object;
        Object object2;
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        if (V4EggCatalog.isV4Egg(n)) {
            arrayList.addAll(V4EggCatalog.instance().species(n));
        } else {
            object2 = UnifiedWorldAcquisitionCatalog.instance();
            object = new LinkedHashSet<Integer>();
            for (n2 = 1; n2 <= 5; ++n2) {
                object.addAll(((UnifiedWorldAcquisitionCatalog)object2).eggSpeciesForQualityTier(n2));
            }
            arrayList.addAll((Collection<Integer>)object);
        }
        object2 = new ArrayList();
        object = arrayList.iterator();
        while (object.hasNext()) {
            UnifiedPetRecord unifiedPetRecord;
            n2 = (Integer)object.next();
            UnifiedPetRecord unifiedPetRecord2 = unifiedPetRecord = UnifiedV4PetCatalog.isV4Species(n2) ? UnifiedV4PetCatalog.instance().byRuntimeId(n2) : UnifiedPetCatalog.instance().byRuntimeId(n2);
            if (unifiedPetRecord != null) {
                object2.add(new Entry(n2, unifiedPetRecord.name, unifiedPetRecord.visualId));
                continue;
            }
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n2);
            if (battleSpeciesRow == null) continue;
            object2.add(new Entry(n2, battleSpeciesRow.name("Pet " + n2), battleSpeciesRow.spriteId));
        }
        return Collections.unmodifiableList(object2);
    }

    public static String eggName(int n) {
        if (V4EggCatalog.isV4Egg(n)) {
            return V4EggCatalog.instance().name(n);
        }
        return "Tr\u1ee9ng Pet th\u01b0\u1eddng";
    }

    public static final class Entry {
        public final int speciesId;
        public final String name;
        public final int visualId;

        Entry(int n, String string, int n2) {
            this.speciesId = n;
            this.name = string;
            this.visualId = n2;
        }
    }
}

