/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class CameraPanPoint
implements Blocking {
    private final int x;
    private final int y;
    private final int speed;
    private boolean started;

    CameraPanPoint(int n, int n2, int n3) {
        this.x = n;
        this.y = n2;
        this.speed = n3;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            return false;
        }
        scene.moveCameraToward(this.x, this.y, this.speed);
        return this.speed <= 0 || scene.cameraCenteredOn(this.x, this.y);
    }
}

