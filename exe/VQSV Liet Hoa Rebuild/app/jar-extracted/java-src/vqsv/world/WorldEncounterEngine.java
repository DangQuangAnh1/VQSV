/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import vqsv.world.UnifiedWorldAcquisitionCatalog;
import vqsv.world.VqsvWorldEncounterTable;

public final class WorldEncounterEngine {
    private static final int DEFAULT_MIN_STEPS = 40;
    private static final int DEFAULT_MAX_STEPS = 100;
    private final RandomPort random;
    private final VqsvWorldEncounterTable table;
    private final UnifiedWorldAcquisitionCatalog unifiedCatalog;
    private final boolean unifiedEnabled;

    public WorldEncounterEngine(RandomPort randomPort, VqsvWorldEncounterTable vqsvWorldEncounterTable) {
        this(randomPort, vqsvWorldEncounterTable, null, false);
    }

    public WorldEncounterEngine(RandomPort randomPort, VqsvWorldEncounterTable vqsvWorldEncounterTable, UnifiedWorldAcquisitionCatalog unifiedWorldAcquisitionCatalog, boolean bl) {
        this.random = Objects.requireNonNull(randomPort, "random");
        this.table = Objects.requireNonNull(vqsvWorldEncounterTable, "table");
        this.unifiedCatalog = unifiedWorldAcquisitionCatalog;
        this.unifiedEnabled = bl;
        if (bl && unifiedWorldAcquisitionCatalog == null) {
            throw new IllegalArgumentException("Unified encounters require an acquisition catalog");
        }
    }

    public EncounterResult afterSuccessfulMovement(EncounterInput encounterInput, EncounterState encounterState, TerrainLookup terrainLookup) {
        int n;
        int n2;
        int n3;
        List list;
        if (!encounterInput.sourceTimersEnabled) {
            return EncounterResult.none(encounterState.temporaryActorTicks, encounterState.avoidMonsterTicks, encounterState.encounterStepsRemaining, false);
        }
        int n4 = encounterState.temporaryActorTicks - 1;
        if (n4 <= 0) {
            n4 = 0;
        }
        int n5 = encounterState.avoidMonsterTicks;
        boolean bl = false;
        if (n5 > 0) {
            boolean bl2 = bl = --n5 == 0;
        }
        if (bl) {
            n5 = -1;
            return EncounterResult.none(n4, n5, encounterState.encounterStepsRemaining, true);
        }
        VqsvWorldEncounterTable.Area area = this.table.area(encounterInput.sceneId, encounterInput.roomIndex);
        if (area == null || n5 > 0 || encounterInput.rideSuppressesEncounters) {
            return EncounterResult.none(n4, n5, encounterState.encounterStepsRemaining, bl);
        }
        int n6 = encounterState.encounterStepsRemaining;
        if (n6 < 0) {
            n6 = this.resetCountdown(encounterInput.sceneId, encounterInput.roomIndex);
        }
        if (n6 > 0) {
            --n6;
        }
        if (n6 > 0) {
            return EncounterResult.none(n4, n5, n6, bl);
        }
        int n7 = terrainLookup.terrainAtPlayer();
        List<VqsvWorldEncounterTable.Entry> list2 = area.entriesForTerrain(n7);
        List<Object> list3 = list = this.unifiedEnabled ? this.unifiedCatalog.entriesFor(encounterInput.sceneId, encounterInput.roomIndex, n7) : Collections.emptyList();
        if (list2.isEmpty() && list.isEmpty()) {
            return EncounterResult.none(n4, n5, this.resetCountdown(encounterInput.sceneId, encounterInput.roomIndex), bl);
        }
        VqsvWorldEncounterTable.Entry entry = null;
        UnifiedWorldAcquisitionCatalog.EncounterEntry encounterEntry = null;
        if (!this.unifiedEnabled) {
            entry = list2.get(this.random.nextEntryIndex("world.encounter.entry", list2.size(), null));
        } else {
            n2 = n3 = list2.size() * 100;
            for (Object object : list) {
                n2 += ((UnifiedWorldAcquisitionCatalog.EncounterEntry)object).weight;
            }
            n = this.random.nextEntryIndex("world.encounter.weightedEntry", n2, null);
            if (n < n3) {
                entry = list2.get(n / 100);
            } else {
                n -= n3;
                for (UnifiedWorldAcquisitionCatalog.EncounterEntry encounterEntry2 : list) {
                    if (n < encounterEntry2.weight) {
                        encounterEntry = encounterEntry2;
                        break;
                    }
                    n -= encounterEntry2.weight;
                }
                if (encounterEntry == null) {
                    throw new IllegalStateException("Unified encounter weight selection overflow");
                }
            }
        }
        n3 = entry == null ? encounterEntry.runtimeSpeciesId : entry.speciesId;
        n2 = entry == null ? encounterEntry.minLevel : area.minLevel;
        n = entry == null ? encounterEntry.maxLevel : area.maxLevel;
        int n8 = entry == null ? encounterEntry.minNature : entry.minNature;
        int n9 = entry == null ? encounterEntry.maxNature : entry.maxNature;
        int n10 = this.random.nextInclusive("world.encounter.level", n2, n, null);
        int n11 = n8 == -1 ? -1 : this.random.nextInclusive("world.encounter.nature", n8, n9, null);
        int n12 = this.unifiedEnabled ? this.unifiedCatalog.qualityForRoll(encounterInput.mainTaskProgress, Math.min(99, this.random.nextEntryIndex("world.encounter.quality", 100, null) + encounterInput.rareEncounterBonusPercent)) : -1;
        EncounterRequest encounterRequest = new EncounterRequest(n3, n10, n11, n12);
        return new EncounterResult(n4, n5, this.resetCountdown(encounterInput.sceneId, encounterInput.roomIndex), bl, n7, encounterRequest);
    }

    private int resetCountdown(int n, int n2) {
        int n3 = 40;
        int n4 = 100;
        if (n == 4 && n2 == 1) {
            n3 = 4;
            n4 = 8;
        }
        return this.random.nextInclusive("world.encounter.countdown", n3, n4, null);
    }

    public static interface RandomPort {
        public int nextEntryIndex(String var1, int var2, List<String> var3);

        public int nextInclusive(String var1, int var2, int var3, List<String> var4);
    }

    public static final class EncounterInput {
        public final boolean sourceTimersEnabled;
        public final int sceneId;
        public final int roomIndex;
        public final boolean rideSuppressesEncounters;
        public final int mainTaskProgress;
        public final int rareEncounterBonusPercent;

        public EncounterInput(boolean bl, int n, int n2, boolean bl2) {
            this(bl, n, n2, bl2, 0);
        }

        public EncounterInput(boolean bl, int n, int n2, boolean bl2, int n3) {
            this(bl, n, n2, bl2, n3, 0);
        }

        public EncounterInput(boolean bl, int n, int n2, boolean bl2, int n3, int n4) {
            this.sourceTimersEnabled = bl;
            this.sceneId = n;
            this.roomIndex = n2;
            this.rideSuppressesEncounters = bl2;
            this.mainTaskProgress = Math.max(0, n3);
            this.rareEncounterBonusPercent = Math.max(0, Math.min(100, n4));
        }
    }

    public static final class EncounterState {
        public final int temporaryActorTicks;
        public final int avoidMonsterTicks;
        public final int encounterStepsRemaining;

        public EncounterState(int n, int n2, int n3) {
            this.temporaryActorTicks = n;
            this.avoidMonsterTicks = n2;
            this.encounterStepsRemaining = n3;
        }
    }

    public static final class EncounterResult {
        public final int temporaryActorTicks;
        public final int avoidMonsterTicks;
        public final int encounterStepsRemaining;
        public final boolean avoidExpired;
        public final int terrain;
        public final EncounterRequest request;

        private EncounterResult(int n, int n2, int n3, boolean bl, int n4, EncounterRequest encounterRequest) {
            this.temporaryActorTicks = n;
            this.avoidMonsterTicks = n2;
            this.encounterStepsRemaining = n3;
            this.avoidExpired = bl;
            this.terrain = n4;
            this.request = encounterRequest;
        }

        private static EncounterResult none(int n, int n2, int n3, boolean bl) {
            return new EncounterResult(n, n2, n3, bl, -1, null);
        }

        public boolean startsEncounter() {
            return this.request != null;
        }
    }

    public static interface TerrainLookup {
        public int terrainAtPlayer();
    }

    public static final class EncounterRequest {
        public final int speciesId;
        public final int level;
        public final int nature;
        public final int quality;

        private EncounterRequest(int n, int n2, int n3, int n4) {
            this.speciesId = n;
            this.level = n2;
            this.nature = n3;
            this.quality = n4;
        }
    }
}

