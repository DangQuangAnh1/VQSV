/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import vqsv.battle.model.BattleUnit;

public final class PetTraitBattleParticipant {
    public final BattleUnit unit;
    public final int slot;
    public final int ownerSide;

    public PetTraitBattleParticipant(BattleUnit battleUnit, int n) {
        this(battleUnit, n, battleUnit == null ? 0 : battleUnit.ownerSide);
    }

    public PetTraitBattleParticipant(BattleUnit battleUnit, int n, int n2) {
        if (battleUnit == null) {
            throw new IllegalArgumentException("Pet trait participant unit cannot be null.");
        }
        this.unit = battleUnit;
        this.slot = n;
        this.ownerSide = n2;
    }
}

