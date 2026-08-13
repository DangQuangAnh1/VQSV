/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.function.IntUnaryOperator;
import vqsv.battle.model.BattlePendingDebuff;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.model.UnifiedSkillMechanics;

public final class BattleDamageResult {
    public final int damage;
    public final int supplementalDamage;
    public final int critFlag;
    public final int appliedDebuffId;
    private final BattlePendingDebuff pendingDebuff;
    private final BattleUnit pendingBuffClearTarget;
    private final BattleUnit pendingReflectAttacker;
    private final int pendingReflectDamage;
    private final UnifiedSkillMechanics.Prepared unifiedSkill;
    private final BattleUnit pendingBuffRemovalTarget;
    private final int pendingBuffRemovalCount;
    private final BattleUnit pendingDebuffRemovalTarget;
    private final int pendingDebuffRemovalId;

    public BattleDamageResult(int n, int n2, int n3) {
        this(n, n2, n3, null, null, null, 0, 0);
    }

    public BattleDamageResult(int n, int n2, int n3, BattlePendingDebuff battlePendingDebuff, BattleUnit battleUnit, BattleUnit battleUnit2, int n4, int n5) {
        this(n, n2, n3, battlePendingDebuff, battleUnit, battleUnit2, n4, n5, null, null, 0, null, -1);
    }

    public BattleDamageResult(int n, int n2, int n3, BattlePendingDebuff battlePendingDebuff, BattleUnit battleUnit, BattleUnit battleUnit2, int n4, int n5, UnifiedSkillMechanics.Prepared prepared, BattleUnit battleUnit3, int n6, BattleUnit battleUnit4, int n7) {
        this.damage = n;
        this.supplementalDamage = Math.max(0, n5);
        this.critFlag = n2;
        this.appliedDebuffId = n3;
        this.pendingDebuff = battlePendingDebuff;
        this.pendingBuffClearTarget = battleUnit;
        this.pendingReflectAttacker = battleUnit2;
        this.pendingReflectDamage = n4;
        this.unifiedSkill = prepared;
        this.pendingBuffRemovalTarget = battleUnit3;
        this.pendingBuffRemovalCount = Math.max(0, n6);
        this.pendingDebuffRemovalTarget = battleUnit4;
        this.pendingDebuffRemovalId = n7;
    }

    public void commitPendingSideEffects() {
        this.commitSourceImmediateSideEffects();
        if (this.pendingDebuff != null) {
            this.pendingDebuff.commit();
        }
        if (this.pendingReflectAttacker != null && this.pendingReflectDamage > 0) {
            this.pendingReflectAttacker.effectScratch[5] = BattleUnit.toShort(this.pendingReflectDamage);
        }
    }

    public void commitSourceImmediateSideEffects() {
        if (this.pendingBuffClearTarget != null) {
            this.pendingBuffClearTarget.clearBuffs();
        }
    }

    public boolean hasPendingSideEffects() {
        return this.pendingBuffClearTarget != null || this.pendingDebuff != null || this.pendingReflectDamage > 0 || this.pendingBuffRemovalTarget != null || this.pendingDebuffRemovalTarget != null;
    }

    public boolean hasSourceImmediateSideEffects() {
        return this.pendingBuffClearTarget != null;
    }

    public int resolvedDamage() {
        return Math.max(1, this.damage + this.supplementalDamage);
    }

    public boolean clearsTargetBuffsBeforeDamage() {
        return this.pendingBuffClearTarget != null;
    }

    public int commitUnifiedAfterDamage(boolean bl, int n) {
        return this.unifiedSkill == null ? 0 : this.unifiedSkill.commitAfterDamage(bl, n);
    }

    public void commitAfterDamageSideEffects(boolean bl) {
        if (!bl) {
            return;
        }
        if (this.pendingBuffRemovalTarget != null && this.pendingBuffRemovalCount > 0) {
            this.pendingBuffRemovalTarget.removeBuffs(this.pendingBuffRemovalCount);
        }
        if (this.pendingDebuffRemovalTarget != null && this.pendingDebuffRemovalId >= 0) {
            this.pendingDebuffRemovalTarget.removeDebuff(this.pendingDebuffRemovalId);
        }
    }

    public int commitUnifiedAfterDamage(boolean bl, int n, IntUnaryOperator intUnaryOperator) {
        return this.unifiedSkill == null ? 0 : this.unifiedSkill.commitAfterDamage(bl, n, intUnaryOperator);
    }

    public int unifiedHealing() {
        return this.unifiedSkill == null ? 0 : this.unifiedSkill.committedHealing();
    }
}

