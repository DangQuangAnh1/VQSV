/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai.v2;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import vqsv.battle.ai.v2.BattleAiPolicyBias;
import vqsv.battle.ai.v2.BattleAiPolicyModifiers;

public final class BattleAiPolicyProjection {
    public final boolean commissioned;
    public final String encounterKey;
    public final String personaKey;
    public final String phaseKey;
    public final Set<BattleAiPolicyBias> biases;
    public final int personaPreferenceBonus;
    public final int phasePreferenceBonus;
    public final BattleAiPolicyModifiers modifiers;

    BattleAiPolicyProjection(boolean bl, String string, String string2, String string3, Set<BattleAiPolicyBias> set, int n, int n2, BattleAiPolicyModifiers battleAiPolicyModifiers) {
        this.commissioned = bl;
        this.encounterKey = string;
        this.personaKey = string2;
        this.phaseKey = string3;
        this.biases = set == null || set.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(EnumSet.copyOf(set));
        this.personaPreferenceBonus = Math.max(0, n);
        this.phasePreferenceBonus = Math.max(0, n2);
        this.modifiers = battleAiPolicyModifiers == null ? BattleAiPolicyModifiers.NONE : battleAiPolicyModifiers;
    }

    public static BattleAiPolicyProjection uncommissioned(String string, String string2, String string3) {
        return new BattleAiPolicyProjection(false, string, string2, string3, Collections.emptySet(), 0, 0, BattleAiPolicyModifiers.NONE);
    }

    public boolean prefers(BattleAiPolicyBias battleAiPolicyBias) {
        return this.biases.contains((Object)battleAiPolicyBias);
    }
}

