/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import vqsv.core.GameConfig;
import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryTables;
import vqsv.resource.ResourceException;
import vqsv.resource.ResourceLocator;

public final class VqsvWorldEncounterTable {
    private static final VqsvWorldEncounterTable INSTANCE = VqsvWorldEncounterTable.load(AssetPaths.fromWorkingTree(GameConfig.defaultConfig()));
    private final Map<Long, Area> areas;

    private VqsvWorldEncounterTable(Map<Long, Area> map) {
        this.areas = map;
    }

    public static VqsvWorldEncounterTable instance() {
        return INSTANCE;
    }

    public Area area(int n, int n2) {
        return this.areas.get(VqsvWorldEncounterTable.key(n, n2));
    }

    private static VqsvWorldEncounterTable load(AssetPaths assetPaths) {
        short[][] sArray = BinaryTables.readShortRows(new ResourceLocator(assetPaths).binary(assetPaths.scriptOriginal("petArea.mid")));
        HashMap<Long, Area> hashMap = new HashMap<Long, Area>();
        for (int i = 0; i < sArray.length; ++i) {
            short[] sArray2 = sArray[i];
            if (sArray2.length < 3) {
                throw new ResourceException("petArea.mid row " + i + " is shorter than 3 values");
            }
            short s = sArray2[0];
            short s2 = sArray2[1];
            int n = sArray2[2];
            if (n < 0) continue;
            int n2 = 5 + n * 4;
            if (sArray2.length != n2) {
                throw new ResourceException("petArea.mid row " + i + " expected " + n2 + " values, found " + sArray2.length);
            }
            ArrayList<Entry> arrayList = new ArrayList<Entry>(n);
            for (int j = 0; j < n; ++j) {
                int n3 = 5 + j * 4;
                arrayList.add(new Entry(sArray2[n3], sArray2[n3 + 1], sArray2[n3 + 2], sArray2[n3 + 3]));
            }
            Area area = new Area(s, s2, sArray2[3], sArray2[4], arrayList);
            Area area2 = hashMap.put(VqsvWorldEncounterTable.key(s, s2), area);
            if (area2 == null) continue;
            throw new ResourceException("Duplicate petArea.mid row for scene=" + s + " room=" + s2);
        }
        return new VqsvWorldEncounterTable(Collections.unmodifiableMap(hashMap));
    }

    private static long key(int n, int n2) {
        return (long)n << 32 ^ (long)n2 & 0xFFFFFFFFL;
    }

    public static final class Area {
        public final int sceneId;
        public final int roomIndex;
        public final int minLevel;
        public final int maxLevel;
        private final List<Entry> entries;

        private Area(int n, int n2, int n3, int n4, List<Entry> list) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.minLevel = n3;
            this.maxLevel = n4;
            this.entries = Collections.unmodifiableList(new ArrayList<Entry>(list));
        }

        public List<Entry> entriesForTerrain(int n) {
            ArrayList<Entry> arrayList = new ArrayList<Entry>();
            for (Entry entry : this.entries) {
                if (entry.terrain != n) continue;
                arrayList.add(entry);
            }
            return arrayList;
        }

        public int entryCount() {
            return this.entries.size();
        }
    }

    public static final class Entry {
        public final int speciesId;
        public final int terrain;
        public final int minNature;
        public final int maxNature;

        private Entry(int n, int n2, int n3, int n4) {
            this.speciesId = n;
            this.terrain = n2;
            this.minNature = n3;
            this.maxNature = n4;
        }
    }
}

