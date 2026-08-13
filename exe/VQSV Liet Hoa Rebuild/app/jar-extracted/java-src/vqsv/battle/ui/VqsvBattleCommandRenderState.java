/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class VqsvBattleCommandRenderState {
    public static final int COMMAND_COUNT = 6;
    public static final VqsvBattleCommandRenderState EMPTY = new VqsvBattleCommandRenderState(-1);
    public final int selectedIndex;

    public VqsvBattleCommandRenderState(int n) {
        this.selectedIndex = n >= 0 && n < 6 ? n : -1;
    }
}

