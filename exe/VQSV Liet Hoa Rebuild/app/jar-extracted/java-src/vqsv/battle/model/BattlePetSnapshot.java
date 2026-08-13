/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import vqsv.status.StatusInstance;
import vqsv.status.StatusLifecycle;
import vqsv.status.StatusState;

public final class BattlePetSnapshot {
    public final int speciesId;
    public final int level;
    public final short form;
    public final short quality;
    public final byte nature;
    public final int physicalTraitId;
    public final int currentHp;
    public final int exp;
    public final int heldItemId;
    private final int[] skillIds;
    private final int[] skillPp;
    private final short[][] buffSlots;
    private final short[][] debuffSlots;
    private final List<StatusInstance> statusInstances;

    public BattlePetSnapshot(int n, int n2, short s, short s2, byte by, int n3, int n4, int n5, int n6, int[] nArray, int[] nArray2, short[][] sArray, short[][] sArray2) {
        this(n, n2, s, s2, by, n3, n4, n5, n6, nArray, nArray2, sArray, sArray2, BattlePetSnapshot.legacyStatuses(sArray, sArray2));
    }

    public BattlePetSnapshot(int n, int n2, short s, short s2, byte by, int n3, int n4, int n5, int n6, int[] nArray, int[] nArray2, short[][] sArray, short[][] sArray2, List<StatusInstance> list) {
        this.speciesId = n;
        this.level = n2;
        this.form = s;
        this.quality = s2;
        this.nature = by;
        this.physicalTraitId = n3;
        this.currentHp = n4;
        this.exp = n5;
        this.heldItemId = n6;
        this.skillIds = Arrays.copyOf(nArray, nArray.length);
        this.skillPp = Arrays.copyOf(nArray2, nArray2.length);
        this.buffSlots = BattlePetSnapshot.copyRows(sArray);
        this.debuffSlots = BattlePetSnapshot.copyRows(sArray2);
        this.statusInstances = BattlePetSnapshot.copyStatuses(list);
    }

    public int[] skillIds() {
        return Arrays.copyOf(this.skillIds, this.skillIds.length);
    }

    public int[] skillPp() {
        return Arrays.copyOf(this.skillPp, this.skillPp.length);
    }

    public short[][] buffSlots() {
        return BattlePetSnapshot.copyRows(this.buffSlots);
    }

    public short[][] debuffSlots() {
        return BattlePetSnapshot.copyRows(this.debuffSlots);
    }

    public List<StatusInstance> statusInstances() {
        return BattlePetSnapshot.copyStatuses(this.statusInstances);
    }

    private static short[][] copyRows(short[][] sArray) {
        if (sArray == null) {
            return new short[0][];
        }
        short[][] sArrayArray = new short[sArray.length][];
        for (int i = 0; i < sArray.length; ++i) {
            sArrayArray[i] = Arrays.copyOf(sArray[i], sArray[i].length);
        }
        return sArrayArray;
    }

    private static List<StatusInstance> legacyStatuses(short[][] sArray, short[][] sArray2) {
        StatusState statusState = new StatusState();
        StatusLifecycle.restoreLegacy(statusState, sArray, sArray2, -1, -1);
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>();
        arrayList.addAll(statusState.snapshot(0));
        arrayList.addAll(statusState.snapshot(1));
        return arrayList;
    }

    private static List<StatusInstance> copyStatuses(List<StatusInstance> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>(list.size());
        for (StatusInstance statusInstance : list) {
            arrayList.add(statusInstance.copy());
        }
        return Collections.unmodifiableList(arrayList);
    }
}

