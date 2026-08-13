/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class Opcode34Counter
implements Blocking {
    private int n;
    private final int step;
    private int left;
    private boolean started;

    Opcode34Counter(int n, int n2, int n3) {
        this.n = n;
        this.step = n2;
        this.left = n3;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            return false;
        }
        --this.left;
        this.n -= this.step;
        if (this.left > 0) {
            return false;
        }
        this.left = 0;
        return true;
    }
}

