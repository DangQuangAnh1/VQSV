/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class TimedAction
implements Blocking {
    private final int[] ids;
    private final int[] dirs;
    private final int[] speeds;
    private final int[] durations;
    private final int[] remaining;
    private boolean started;
    private int left;

    TimedAction(int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4) {
        this.ids = nArray;
        this.dirs = nArray2;
        this.speeds = nArray3;
        this.durations = nArray4;
        this.remaining = Arrays.copyOf(nArray4, nArray4.length);
        for (int n : nArray4) {
            this.left = Math.max(this.left, n);
        }
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            for (int i = 0; i < this.ids.length; ++i) {
                Actor actor = scene.actors[this.ids[i]];
                if (actor == null) continue;
                actor.direction = this.dirs[i];
                actor.applyMode(3);
            }
            return false;
        }
        boolean bl = true;
        for (int i = 0; i < this.ids.length; ++i) {
            if (this.remaining[i] <= 0) continue;
            Actor actor = scene.actors[this.ids[i]];
            if (actor != null) {
                actor.step(this.speeds[i]);
            }
            int n = i;
            this.remaining[n] = this.remaining[n] - 1;
            if (this.remaining[i] <= 0) continue;
            bl = false;
        }
        if (!bl) {
            return false;
        }
        for (int n : this.ids) {
            Actor actor = scene.actors[n];
            if (actor == null) continue;
            actor.applyMode(0);
        }
        return true;
    }
}

