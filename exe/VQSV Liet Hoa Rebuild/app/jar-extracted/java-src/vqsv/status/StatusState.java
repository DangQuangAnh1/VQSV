/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;
import vqsv.status.UnifiedStatusCatalog;

public final class StatusState {
    private final StatusInstance[][] instances = new StatusInstance[][]{new StatusInstance[15], new StatusInstance[11], new StatusInstance[9]};

    public boolean has(int n, int n2) {
        return this.get(n, n2) != null;
    }

    public StatusInstance get(int n, int n2) {
        if (n < 0 || n >= this.instances.length || n2 < 0 || n2 >= this.instances[n].length) {
            return null;
        }
        return this.instances[n][n2];
    }

    public void put(StatusInstance statusInstance) {
        StatusDefinition statusDefinition = statusInstance.definition;
        StatusDefinition statusDefinition2 = UnifiedStatusCatalog.instance().canonicalize(statusDefinition);
        this.instances[statusDefinition2.sourceBank][statusDefinition2.sourceNumericId] = StatusState.copyWithDefinition(statusInstance, statusDefinition2);
    }

    public boolean remove(int n, int n2) {
        if (this.get(n, n2) == null) {
            return false;
        }
        this.instances[n][n2] = null;
        return true;
    }

    public void clearBank(int n) {
        if (n >= 0 && n < this.instances.length) {
            Arrays.fill(this.instances[n], null);
        }
    }

    public void clearAll() {
        for (int i = 0; i < this.instances.length; ++i) {
            this.clearBank(i);
        }
    }

    public boolean isEmpty() {
        for (int i = 0; i < this.instances.length; ++i) {
            if (this.count(i) <= 0) continue;
            return false;
        }
        return true;
    }

    public int count(int n) {
        int n2 = 0;
        if (n < 0 || n >= this.instances.length) {
            return 0;
        }
        for (StatusInstance statusInstance : this.instances[n]) {
            if (statusInstance == null) continue;
            ++n2;
        }
        return n2;
    }

    public int[] activeIds(int n) {
        int[] nArray = new int[this.count(n)];
        int n2 = 0;
        if (n >= 0 && n < this.instances.length) {
            for (int i = 0; i < this.instances[n].length; ++i) {
                if (this.instances[n][i] == null) continue;
                nArray[n2++] = i;
            }
        }
        return nArray;
    }

    public List<StatusInstance> snapshot(int n) {
        if (n < 0 || n >= this.instances.length) {
            return Collections.emptyList();
        }
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>();
        for (StatusInstance statusInstance : this.instances[n]) {
            if (statusInstance == null) continue;
            arrayList.add(statusInstance.copy());
        }
        return Collections.unmodifiableList(arrayList);
    }

    public void replaceBank(int n, List<StatusInstance> list) {
        this.clearBank(n);
        if (list == null) {
            return;
        }
        for (StatusInstance statusInstance : list) {
            StatusDefinition statusDefinition = UnifiedStatusCatalog.instance().canonicalize(statusInstance.definition);
            if (statusDefinition.sourceBank != n) {
                throw new IllegalArgumentException("Status bank mismatch for " + statusInstance.definition.stableKey);
            }
            this.put(statusInstance);
        }
    }

    public void copyFrom(StatusState statusState) {
        this.clearAll();
        if (statusState == null) {
            return;
        }
        for (int i = 0; i < this.instances.length; ++i) {
            this.replaceBank(i, statusState.snapshot(i));
        }
    }

    private static StatusInstance copyWithDefinition(StatusInstance statusInstance, StatusDefinition statusDefinition) {
        return new StatusInstance(statusDefinition, statusInstance.remainingTurns, statusInstance.remainingActions, statusInstance.primaryValue, statusInstance.secondaryValue, statusInstance.stackCount, statusInstance.sourceSide, statusInstance.sourceSlot, statusInstance.sourceSkillId, statusInstance.flags);
    }
}

