/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai;

import vqsv.battle.model.BattleUnit;

public final class BattleAiDecision {
    public final Type type;
    public final int skillId;
    public final BattleUnit target;
    public final int switchIndex;
    public final int itemId;
    public final int score;
    public final String rationale;

    private BattleAiDecision(Type type, int n, BattleUnit battleUnit, int n2, int n3, int n4, String string) {
        this.type = type;
        this.skillId = n;
        this.target = battleUnit;
        this.switchIndex = n2;
        this.itemId = n3;
        this.score = n4;
        this.rationale = string == null ? "" : string;
    }

    public static BattleAiDecision skill(int n, BattleUnit battleUnit, int n2, String string) {
        return new BattleAiDecision(Type.SKILL, n, battleUnit, -1, -1, n2, string);
    }

    public static BattleAiDecision switchTo(int n, int n2, String string) {
        return new BattleAiDecision(Type.SWITCH, -1, null, n, -1, n2, string);
    }

    public static BattleAiDecision item(int n, BattleUnit battleUnit, int n2, String string) {
        return new BattleAiDecision(Type.ITEM, -1, battleUnit, -1, n, n2, string);
    }

    public static BattleAiDecision none(String string) {
        return new BattleAiDecision(Type.NONE, -1, null, -1, -1, Integer.MIN_VALUE, string);
    }

    public static enum Type {
        SKILL,
        SWITCH,
        ITEM,
        NONE;

    }
}

