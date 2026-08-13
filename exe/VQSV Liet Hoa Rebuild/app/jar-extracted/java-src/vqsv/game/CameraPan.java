/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class CameraPan
implements Blocking {
    private final int actorId;
    private final int speed;
    private boolean started;

    CameraPan(int n, int n2) {
        this.actorId = n;
        this.speed = n2;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            return false;
        }
        Actor actor = scene.actors[this.actorId];
        scene.moveCameraToward(actor.x, actor.y, this.speed);
        return this.speed <= 0 || scene.cameraCenteredOn(actor.x, actor.y);
    }
}

