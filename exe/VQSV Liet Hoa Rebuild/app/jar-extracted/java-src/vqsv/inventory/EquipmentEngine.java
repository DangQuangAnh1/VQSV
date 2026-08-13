/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

import java.util.List;
import vqsv.inventory.EquipmentState;

public final class EquipmentEngine {
    public Mutation applySelection(List<EquipmentState> list, int n, int n2) {
        if (n2 < 0) {
            return new Mutation(SelectionAction.INVALID, n, n2, false, false);
        }
        EquipmentState equipmentState = EquipmentEngine.first(list, n2);
        if (equipmentState == null) {
            return new Mutation(SelectionAction.INVALID, n, n2, false, false);
        }
        boolean bl = equipmentState.equipped;
        if (n == n2) {
            equipmentState.equipped = false;
            return new Mutation(SelectionAction.UNEQUIP, n, n2, bl, equipmentState.equipped);
        }
        EquipmentState equipmentState2 = EquipmentEngine.first(list, n);
        if (equipmentState2 != null) {
            equipmentState2.equipped = false;
        }
        equipmentState.equipped = true;
        return new Mutation(SelectionAction.EQUIP, n, n2, bl, equipmentState.equipped);
    }

    public boolean equipped(EquipmentState equipmentState) {
        return equipmentState != null && equipmentState.equipped;
    }

    private static EquipmentState first(List<EquipmentState> list, int n) {
        for (EquipmentState equipmentState : list) {
            if (equipmentState.id != n) continue;
            return equipmentState;
        }
        return null;
    }

    public static final class Mutation {
        public final SelectionAction action;
        public final int previousEquipmentId;
        public final int selectedEquipmentId;
        public final boolean selectedBefore;
        public final boolean selectedAfter;

        private Mutation(SelectionAction selectionAction, int n, int n2, boolean bl, boolean bl2) {
            this.action = selectionAction;
            this.previousEquipmentId = n;
            this.selectedEquipmentId = n2;
            this.selectedBefore = bl;
            this.selectedAfter = bl2;
        }
    }

    public static enum SelectionAction {
        EQUIP,
        UNEQUIP,
        INVALID;

    }
}

