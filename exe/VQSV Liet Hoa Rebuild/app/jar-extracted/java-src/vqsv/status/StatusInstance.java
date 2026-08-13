/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import vqsv.status.StatusDefinition;

public final class StatusInstance {
    public final StatusDefinition definition;
    public int remainingTurns;
    public int remainingActions;
    public int primaryValue;
    public int secondaryValue;
    public int stackCount;
    public int sourceSide;
    public int sourceSlot;
    public int sourceSkillId;
    public int flags;

    public StatusInstance(StatusDefinition statusDefinition, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9) {
        if (statusDefinition == null) {
            throw new IllegalArgumentException("Status definition cannot be null.");
        }
        this.definition = statusDefinition;
        this.remainingTurns = Math.max(0, n);
        this.remainingActions = Math.max(0, n2);
        this.primaryValue = n3;
        this.secondaryValue = n4;
        this.stackCount = Math.max(1, n5);
        this.sourceSide = n6;
        this.sourceSlot = n7;
        this.sourceSkillId = n8;
        this.flags = n9;
    }

    public StatusInstance copy() {
        return new StatusInstance(this.definition, this.remainingTurns, this.remainingActions, this.primaryValue, this.secondaryValue, this.stackCount, this.sourceSide, this.sourceSlot, this.sourceSkillId, this.flags);
    }
}

