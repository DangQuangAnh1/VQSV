/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class ActionSet
implements Blocking {
    private final int[] ids;
    private final int[] modes;
    private final int[] dirs;
    private final int[] waited;
    private final boolean[] done;
    private boolean started;

    ActionSet(int[] nArray, int[] nArray2, int[] nArray3) {
        this.ids = nArray;
        this.modes = nArray2;
        this.dirs = nArray3;
        this.waited = new int[nArray.length];
        this.done = new boolean[nArray.length];
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            for (int i = 0; i < this.ids.length; ++i) {
                Actor actor = scene.actors[this.ids[i]];
                if (actor == null) continue;
                actor.direction = this.dirs[i];
                actor.applyMode(this.modes[i]);
            }
            return false;
        }
        boolean bl = true;
        for (int i = 0; i < this.ids.length; ++i) {
            if (this.done[i]) continue;
            Actor actor = scene.actors[this.ids[i]];
            int n = i;
            this.waited[n] = this.waited[n] + 1;
            if (actor == null || actor.consumeCycleComplete() || this.waited[i] > 45) {
                if (actor != null) {
                    actor.applyMode(0);
                }
                this.done[i] = true;
                continue;
            }
            bl = false;
        }
        return bl;
    }
}

