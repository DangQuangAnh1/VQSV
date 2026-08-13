/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet;

import vqsv.status.StatusLifecycle;
import vqsv.status.StatusState;

public final class PetState {
    public int speciesId;
    public int level;
    public int slot;
    public int quality;
    public int nature;
    public int physicalTraitId = -1;
    public int heldEquipmentId = -1;
    public int battleSideFlag = -1;
    public int currentHp = -1;
    public int experience;
    public int visualSpriteId;
    public final int[] skillIds = new int[]{-1, -1, -1, -1, -1};
    public final int[] skillCooldowns = new int[this.skillIds.length];
    public final short[][] sourceBuffSlots = new short[16][5];
    public final short[][] sourceDebuffSlots = new short[11][5];
    public final StatusState statusState = new StatusState();
    public int refreshCount;
    public boolean sourceActive;
    public boolean sourceTurnUsed;
    public int sourceF;
    public int sourcePendingExp;
    public int sourceExpStart;
    public boolean sourceExpParticipant;
    public boolean sourceExpDisplay;
    public int sourceSpecialUseId = -1;

    public boolean sourceK() {
        return this.sourceActive;
    }

    public void sourceD(boolean bl) {
        this.sourceActive = bl;
    }

    public void synchronizeStatusStateFromLegacy() {
        StatusLifecycle.restoreLegacy(this.statusState, this.sourceBuffSlots, this.sourceDebuffSlots, this.battleSideFlag, this.slot);
    }

    public void ensureStatusStateFromLegacy() {
        if (this.statusState.isEmpty() && (PetState.hasActive(this.sourceBuffSlots) || PetState.hasActive(this.sourceDebuffSlots))) {
            this.synchronizeStatusStateFromLegacy();
        } else {
            this.projectStatusStateToLegacy();
        }
    }

    public void projectStatusStateToLegacy() {
        StatusLifecycle.projectLegacy(this.statusState, this.sourceBuffSlots, this.sourceDebuffSlots);
    }

    private static boolean hasActive(short[][] sArray) {
        for (short[] sArray2 : sArray) {
            if (sArray2.length < 5 || sArray2[4] != 1) continue;
            return true;
        }
        return false;
    }
}

