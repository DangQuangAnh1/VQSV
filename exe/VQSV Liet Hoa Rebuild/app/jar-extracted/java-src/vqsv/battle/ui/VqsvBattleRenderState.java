/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import java.util.Arrays;
import vqsv.battle.ui.BattleStatusPresentation;
import vqsv.battle.ui.VqsvDoubleBattlePresentationState;

public final class VqsvBattleRenderState {
    public static final VqsvBattleRenderState EMPTY = new VqsvBattleRenderState(UnitState.EMPTY, UnitState.EMPTY, MarkerState.EMPTY, "", 0);
    public final UnitState enemy;
    public final UnitState player;
    public final MarkerState markers;
    public final String log;
    public final int turn;
    public final UnitState[] formationSlots;
    public final int activeActorSlot;
    public final int activeTargetSlot;
    public final VqsvDoubleBattlePresentationState doubleBattlePresentation;

    public VqsvBattleRenderState(UnitState unitState, UnitState unitState2, MarkerState markerState, String string, int n) {
        this(unitState, unitState2, markerState, string, n, new UnitState[0], -1, -1);
    }

    public VqsvBattleRenderState(UnitState unitState, UnitState unitState2, MarkerState markerState, String string, int n, UnitState[] unitStateArray, int n2, int n3) {
        this(unitState, unitState2, markerState, string, n, unitStateArray, n2, n3, VqsvDoubleBattlePresentationState.EMPTY);
    }

    public VqsvBattleRenderState(UnitState unitState, UnitState unitState2, MarkerState markerState, String string, int n, UnitState[] unitStateArray, int n2, int n3, VqsvDoubleBattlePresentationState vqsvDoubleBattlePresentationState) {
        this.enemy = unitState == null ? UnitState.EMPTY : unitState;
        this.player = unitState2 == null ? UnitState.EMPTY : unitState2;
        this.markers = markerState == null ? MarkerState.EMPTY : markerState;
        this.log = string == null ? "" : string;
        this.turn = n;
        this.formationSlots = VqsvBattleRenderState.copyFormation(unitStateArray);
        this.activeActorSlot = n2;
        this.activeTargetSlot = n3;
        this.doubleBattlePresentation = vqsvDoubleBattlePresentationState == null ? VqsvDoubleBattlePresentationState.EMPTY : vqsvDoubleBattlePresentationState;
    }

    public boolean simultaneous2v2() {
        return this.formationSlots.length == 4;
    }

    private static int[] copyCells(int[] nArray) {
        int[] nArray2 = new int[6];
        if (nArray != null) {
            System.arraycopy(nArray, 0, nArray2, 0, Math.min(nArray.length, nArray2.length));
        }
        return nArray2;
    }

    private static BattleStatusPresentation[] copyPresentations(BattleStatusPresentation[] battleStatusPresentationArray) {
        if (battleStatusPresentationArray == null || battleStatusPresentationArray.length == 0) {
            return new BattleStatusPresentation[0];
        }
        return Arrays.copyOf(battleStatusPresentationArray, Math.min(battleStatusPresentationArray.length, 6));
    }

    private static UnitState[] copyFormation(UnitState[] unitStateArray) {
        if (unitStateArray == null || unitStateArray.length == 0) {
            return new UnitState[0];
        }
        UnitState[] unitStateArray2 = new UnitState[unitStateArray.length];
        for (int i = 0; i < unitStateArray2.length; ++i) {
            unitStateArray2[i] = unitStateArray[i] == null ? UnitState.EMPTY : unitStateArray[i];
        }
        return unitStateArray2;
    }

    public static final class UnitState {
        public static final UnitState EMPTY = new UnitState("", 0, -1, 0, false, 0, 0, 0, 1, 100, 0, new int[6], new int[]{145, 145, 145, 145, 145, 145});
        public final String name;
        public final int level;
        public final int visualId;
        public final int elementId;
        public final boolean ownedSpecies;
        public final int hp;
        public final int maxHp;
        public final int energy;
        public final int maxEnergy;
        public final int powerPercent;
        public final int statusCount;
        public final int[] statusIconCells;
        public final int[] statusDurationCells;
        public final BattleStatusPresentation[] statusPresentations;

        public UnitState(String string, int n, int n2, int n3, boolean bl, int n4, int n5, int n6, int n7, int n8, int n9, int[] nArray, int[] nArray2) {
            this(string, n, n2, n3, bl, n4, n5, n6, n7, n8, n9, nArray, nArray2, new BattleStatusPresentation[0]);
        }

        public UnitState(String string, int n, int n2, int n3, boolean bl, int n4, int n5, int n6, int n7, int n8, int n9, int[] nArray, int[] nArray2, BattleStatusPresentation[] battleStatusPresentationArray) {
            this.name = string == null ? "" : string;
            this.level = n;
            this.visualId = n2;
            this.elementId = n3;
            this.ownedSpecies = bl;
            this.hp = Math.max(0, n4);
            this.maxHp = Math.max(0, n5);
            this.energy = Math.max(0, n6);
            this.maxEnergy = Math.max(1, n7);
            this.powerPercent = n8;
            this.statusPresentations = VqsvBattleRenderState.copyPresentations(battleStatusPresentationArray);
            this.statusCount = this.statusPresentations.length > 0 ? this.statusPresentations.length : Math.max(0, n9);
            this.statusIconCells = VqsvBattleRenderState.copyCells(nArray);
            this.statusDurationCells = VqsvBattleRenderState.copyCells(nArray2);
        }
    }

    public static final class MarkerState {
        public static final MarkerState EMPTY = new MarkerState(false, false, false, 144, 85, 36, 206);
        public final boolean groundVisible;
        public final boolean activeVisible;
        public final boolean activePlayerSide;
        public final int enemyX;
        public final int enemyY;
        public final int playerX;
        public final int playerY;

        public MarkerState(boolean bl, boolean bl2, boolean bl3, int n, int n2, int n3, int n4) {
            this.groundVisible = bl;
            this.activeVisible = bl2;
            this.activePlayerSide = bl3;
            this.enemyX = n;
            this.enemyY = n2;
            this.playerX = n3;
            this.playerY = n4;
        }
    }
}

