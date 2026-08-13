/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.VqsvGameRuntime;
import vqsv.inventory.BagItemState;
import vqsv.inventory.MaterialStack;

final class TatTrungCauLegacySaveMigration {
    static final int RECALL_SAVE_VERSION = 14;
    static final int ITEM_ID = 0;
    static final int OVERFLOW_MATERIAL_ID = 1000;
    static final int LEGACY_MAX_RETAINED = 2;

    private TatTrungCauLegacySaveMigration() {
    }

    static RecallResult apply(VqsvGameRuntime.Scene scene, int n) {
        long l = TatTrungCauLegacySaveMigration.totalCount(scene);
        if (n >= 14) {
            return new RecallResult(false, l, l, 0L);
        }
        int n2 = (int)Math.min(l, 2L);
        BagItemState bagItemState = scene.session.inventory.bagItems.get(0);
        if (n2 == 0) {
            if (bagItemState != null) {
                if (bagItemState.keepAtZero) {
                    bagItemState.count = 0;
                } else {
                    scene.session.inventory.bagItems.remove(0);
                }
            }
        } else if (bagItemState == null) {
            scene.session.inventory.bagItems.put(0, new BagItemState(0, n2, 0, false));
        } else {
            bagItemState.count = n2;
        }
        for (MaterialStack materialStack : scene.session.inventory.materialItems) {
            if (materialStack.id != 1000) continue;
            materialStack.count = 0;
        }
        long l2 = TatTrungCauLegacySaveMigration.totalCount(scene);
        long l3 = Math.max(0L, l - l2);
        if (l3 > 0L) {
            scene.session.story.trace().add("UNIFIED-DESIGN save-v14 Tat Trung Cau exploit recall schema=" + n + "->20 count=" + l + "->" + l2 + " recalled=" + l3);
        }
        return new RecallResult(true, l, l2, l3);
    }

    private static long totalCount(VqsvGameRuntime.Scene scene) {
        long l = 0L;
        BagItemState bagItemState = scene.session.inventory.bagItems.get(0);
        if (bagItemState != null) {
            l += (long)Math.max(0, bagItemState.count);
        }
        for (MaterialStack materialStack : scene.session.inventory.materialItems) {
            if (materialStack.id != 1000) continue;
            l += (long)Math.max(0, materialStack.count);
        }
        return l;
    }

    static final class RecallResult {
        final boolean migrated;
        final long before;
        final long after;
        final long recalled;

        RecallResult(boolean bl, long l, long l2, long l3) {
            this.migrated = bl;
            this.before = l;
            this.after = l2;
            this.recalled = l3;
        }
    }
}

