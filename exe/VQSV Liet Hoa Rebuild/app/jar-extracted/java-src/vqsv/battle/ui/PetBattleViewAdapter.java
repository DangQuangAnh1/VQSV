/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import vqsv.battle.model.PetBattleAdapter;
import vqsv.battle.ui.VqsvBattlePetStateView;
import vqsv.pet.PetState;

public final class PetBattleViewAdapter {
    private PetBattleViewAdapter() {
    }

    public static VqsvBattlePetStateView toPetStateView(int n, int n2, PetState petState, boolean bl) {
        return VqsvBattlePetStateView.fromPet(n, n2, PetBattleAdapter.snapshot(petState), bl);
    }
}

