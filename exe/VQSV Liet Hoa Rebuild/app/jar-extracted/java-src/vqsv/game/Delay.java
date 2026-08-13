/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class Delay
implements Blocking {
    private int left;
    private boolean started;

    Delay(int n) {
        this.left = n;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            --this.left;
            return false;
        }
        return --this.left <= 0;
    }
}

