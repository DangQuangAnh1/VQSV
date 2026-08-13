/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import vqsv.battle.model.BattleUnit;

public final class BattleTargetOwnership {
    public final BattleUnit declaredTarget;
    public final int declaredTargetSlot;
    public final BattleUnit damageReceiver;
    public final int damageReceiverSlot;
    public final boolean controlledBackfire;

    private BattleTargetOwnership(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, boolean bl) {
        this.declaredTarget = battleUnit;
        this.declaredTargetSlot = n;
        this.damageReceiver = battleUnit2;
        this.damageReceiverSlot = n2;
        this.controlledBackfire = bl;
    }

    public static BattleTargetOwnership resolve(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, boolean bl) {
        if (battleUnit == null) {
            throw new IllegalArgumentException("Battle actor is required.");
        }
        if (battleUnit2 == null) {
            throw new IllegalArgumentException("Declared battle target is required.");
        }
        BattleUnit battleUnit3 = bl ? battleUnit : battleUnit2;
        int n3 = bl ? n : n2;
        return new BattleTargetOwnership(battleUnit2, n2, battleUnit3, n3, bl);
    }
}

