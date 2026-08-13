/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import java.util.Arrays;

public final class VqsvBattleNpcEnemyEntryRenderState {
    private static final short[][] TIMELINE = new short[][]{{0}, {1}, {2}, {3}, {4, 5, 6, 7, 8}, {9}, {10}, {11, 12}, {13}, {14, 15, 16, 17, 18, 19, 20}, {21}, {22}};
    public static final VqsvBattleNpcEnemyEntryRenderState EMPTY = new VqsvBattleNpcEnemyEntryRenderState(false, -1, -1, 0, 0, -1, -1, "", "");
    public final boolean visibleEntry;
    public final int step;
    public final int frame;
    public final int playerCount;
    public final int enemyCount;
    public final int playerVisualId;
    public final int enemyVisualId;
    public final String enemyName;
    public final String playerName;
    public final int[] cells = new int[37];
    public final boolean[] visible = new boolean[37];
    public int mainCell = 0;
    public boolean overlay36;
    public boolean exitSlotRows;

    public VqsvBattleNpcEnemyEntryRenderState(boolean bl, int n, int n2, int n3, int n4, int n5, int n6, String string, String string2) {
        this.visibleEntry = bl;
        this.step = n;
        this.frame = n2;
        this.playerCount = Math.max(0, Math.min(6, n3));
        this.enemyCount = Math.max(0, Math.min(6, n4));
        this.playerVisualId = n5;
        this.enemyVisualId = n6;
        this.enemyName = string == null ? "" : string;
        this.playerName = string2 == null ? "" : string2;
        Arrays.fill(this.cells, -1);
        this.applyTimeline();
    }

    private void applyTimeline() {
        int n = this.step < 0 ? 0 : this.step;
        int n2 = this.frame < 0 ? 0 : this.frame;
        for (int i = 0; i < TIMELINE.length && i <= n; ++i) {
            short[] sArray;
            for (short s : sArray = TIMELINE[i]) {
                this.apply(i, s);
                if (i != n || s != n2) continue;
                return;
            }
        }
    }

    private void apply(int n, int n2) {
        switch (n) {
            case 0: {
                this.mainCell = n2;
                return;
            }
            case 1: {
                this.visible[2] = true;
                this.visible[3] = true;
                this.mainCell = n2;
                return;
            }
            case 2: {
                this.visible[2] = false;
                this.visible[3] = false;
                this.visible[34] = true;
                this.visible[35] = true;
                this.mainCell = n2;
                return;
            }
            case 3: {
                this.visible[34] = false;
                this.visible[35] = false;
                this.visible[4] = true;
                this.visible[5] = true;
                this.mainCell = n2;
                if (n2 - 3 < this.enemyCount) {
                    this.setCell(6, 6);
                }
                if (n2 - 3 < this.playerCount) {
                    this.setCell(18, 6);
                }
                return;
            }
            case 4: {
                this.setCell(6 + (n2 - 3 << 1), n2 - 3 < this.enemyCount ? 6 : 5);
                this.setCell(7 + (n2 - 4 << 1), n2 - 4 < this.enemyCount ? 6 : 5);
                this.setCell(19 + (n2 - 4 << 1), n2 - 4 < this.playerCount ? 6 : 5);
                this.setCell(18 + (n2 - 3 << 1), n2 - 3 < this.playerCount ? 6 : 5);
                return;
            }
            case 5: {
                this.setCell(7 + (n2 - 4 << 1), n2 - 4 < this.enemyCount ? 6 : 5);
                this.setCell(19 + (n2 - 4 << 1), n2 - 4 < this.playerCount ? 6 : 5);
                return;
            }
            case 6: {
                this.setCell(30, 8);
                this.setCell(31, 7);
                return;
            }
            case 7: {
                this.setCell(32, 8);
                this.setCell(33, 7);
                this.cells[30] = -1;
                this.cells[31] = -1;
                return;
            }
            case 8: {
                this.overlay36 = true;
                return;
            }
            case 9: {
                this.overlay36 = false;
                return;
            }
            case 10: {
                this.mainCell = 4;
                this.cells[32] = -1;
                this.cells[33] = -1;
                this.visible[4] = false;
                this.visible[5] = false;
                this.exitSlotRows = true;
                return;
            }
            case 11: {
                this.visible[4] = false;
                this.visible[5] = false;
                for (int i = 7; i < 19; i += 2) {
                    this.cells[i] = -1;
                    this.cells[i + 12] = -1;
                }
                this.mainCell = 0;
                this.exitSlotRows = false;
                return;
            }
        }
    }

    private void setCell(int n, int n2) {
        if (n >= 0 && n < this.cells.length) {
            this.cells[n] = n2;
        }
    }
}

