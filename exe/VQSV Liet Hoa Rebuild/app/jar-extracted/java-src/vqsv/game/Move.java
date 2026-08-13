/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class Move
implements Blocking {
    private final int[] ids;
    private final int[] dx;
    private final int[] dy;
    private final int[] tx;
    private final int[] ty;
    private boolean started;

    Move(int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, int[] nArray5) {
        this.ids = nArray;
        this.dx = nArray2;
        this.dy = nArray3;
        this.tx = nArray4;
        this.ty = nArray5;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            return false;
        }
        boolean bl = true;
        for (int i = 0; i < this.ids.length; ++i) {
            if (this.tx[i] <= 0 && this.ty[i] <= 0) continue;
            bl = false;
            int n = i;
            this.tx[n] = this.tx[n] - 1;
            int n2 = i;
            this.ty[n2] = this.ty[n2] - 1;
            Actor actor = scene.actors[this.ids[i]];
            actor.x += this.dx[i];
            actor.y += this.dy[i];
        }
        return bl;
    }
}

