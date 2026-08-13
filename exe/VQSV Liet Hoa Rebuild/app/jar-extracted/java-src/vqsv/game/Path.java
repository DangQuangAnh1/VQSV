/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class Path
implements Blocking {
    private final int[] ids;
    private final int[][] xs;
    private final int[][] ys;
    private int step;
    private boolean started;

    Path(int[] nArray, int[][] nArray2, int[][] nArray3) {
        this.ids = nArray;
        this.xs = nArray2;
        this.ys = nArray3;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            return false;
        }
        if (this.step >= this.xs[0].length) {
            return true;
        }
        for (int i = 0; i < this.ids.length; ++i) {
            Actor actor = scene.actors[this.ids[i]];
            actor.x = this.xs[i][this.step];
            actor.y = this.ys[i][this.step];
        }
        ++this.step;
        return this.step >= this.xs[0].length;
    }
}

