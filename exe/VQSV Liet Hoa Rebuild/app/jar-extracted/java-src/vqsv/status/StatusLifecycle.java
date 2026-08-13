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
import vqsv.status.StatusState;
import vqsv.status.UnifiedStatusCatalog;

public final class StatusLifecycle {
    public static final String LEGACY_PROFILE_VERSION = "lh-status-v1";
    public static final String PROFILE_VERSION = "unified-status-v1";

    private StatusLifecycle() {
    }

    public static void restoreLegacy(StatusState statusState, short[][] sArray, short[][] sArray2, int n, int n2) {
        statusState.clearAll();
        StatusLifecycle.restoreLegacyBank(statusState, 0, sArray, n, n2);
        StatusLifecycle.restoreLegacyBank(statusState, 1, sArray2, n, n2);
    }

    public static void synchronizeLegacyInstance(StatusState statusState, int n, int n2, short[] sArray, int n3, int n4) {
        int n5;
        StatusDefinition statusDefinition = UnifiedStatusCatalog.instance().bySource(n, n2);
        if (statusDefinition == null) {
            return;
        }
        if (sArray == null || sArray.length < 5 || sArray[4] != 1) {
            statusState.remove(n, n2);
            return;
        }
        StatusInstance statusInstance = statusState.get(n, n2);
        int n6 = n5 = statusInstance == null ? 1 : statusInstance.stackCount;
        int n7 = statusInstance == null ? (statusDefinition.consumePolicy == StatusDefinition.ConsumePolicy.ACTION ? Math.max(1, sArray[0]) : 0) : statusInstance.remainingActions;
        int n8 = statusInstance == null ? 0 : statusInstance.flags;
        statusState.put(new StatusInstance(statusDefinition, Math.max(0, sArray[0]), n7, sArray[1], sArray[2], n5, n3, n4, sArray[3], n8));
    }

    public static void projectLegacy(StatusState statusState, short[][] sArray, short[][] sArray2) {
        StatusLifecycle.projectBank(statusState, 0, sArray);
        StatusLifecycle.projectBank(statusState, 1, sArray2);
    }

    public static void onDeath(StatusState statusState) {
        statusState.clearAll();
    }

    public static void onBattleEnd(StatusState statusState) {
        statusState.clearBank(0);
    }

    public static void cleanseDebuffs(StatusState statusState) {
        statusState.clearBank(1);
        statusState.clearBank(2);
    }

    public static void shopRecovery(StatusState statusState) {
        StatusLifecycle.cleanseDebuffs(statusState);
    }

    public static boolean hasDurableDebuffs(StatusState statusState) {
        return statusState != null && (statusState.count(1) > 0 || statusState.count(2) > 0);
    }

    public static List<StatusInstance> durableDebuffs(StatusState statusState) {
        if (statusState == null) {
            return Collections.emptyList();
        }
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>();
        arrayList.addAll(statusState.snapshot(1));
        arrayList.addAll(statusState.snapshot(2));
        return Collections.unmodifiableList(arrayList);
    }

    public static void restoreDurableDebuffs(StatusState statusState, List<StatusInstance> list) {
        statusState.clearAll();
        if (list == null) {
            return;
        }
        for (StatusInstance statusInstance : list) {
            if (!statusInstance.definition.durableOutsideBattle()) {
                throw new IllegalArgumentException("Cannot restore durable buff " + statusInstance.definition.stableKey + ".");
            }
            statusState.put(statusInstance);
        }
    }

    private static void restoreLegacyBank(StatusState statusState, int n, short[][] sArray, int n2, int n3) {
        if (sArray == null) {
            return;
        }
        for (int i = 0; i < sArray.length; ++i) {
            StatusLifecycle.synchronizeLegacyInstance(statusState, n, i, sArray[i], n2, n3);
        }
    }

    private static void projectBank(StatusState statusState, int n, short[][] sArray) {
        if (sArray == null) {
            return;
        }
        for (short[] sArray2 : sArray) {
            Arrays.fill(sArray2, (short)0);
        }
        Object object = statusState.snapshot(n).iterator();
        while (object.hasNext()) {
            StatusInstance statusInstance = (StatusInstance)object.next();
            int n2 = statusInstance.definition.sourceNumericId;
            if (n2 < 0 || n2 >= sArray.length || sArray[n2].length < 5) continue;
            sArray[n2][0] = StatusLifecycle.toShort(statusInstance.definition.consumePolicy == StatusDefinition.ConsumePolicy.CHARGE ? statusInstance.remainingActions : statusInstance.remainingTurns);
            sArray[n2][1] = StatusLifecycle.toShort(statusInstance.primaryValue);
            sArray[n2][2] = StatusLifecycle.toShort(statusInstance.secondaryValue);
            sArray[n2][3] = StatusLifecycle.toShort(statusInstance.sourceSkillId);
            sArray[n2][4] = 1;
        }
    }

    private static short toShort(int n) {
        return (short)Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, n));
    }
}

