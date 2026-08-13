/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class Op10PlayerTimedAction
implements Blocking {
    private final int dir;
    private final int speed;
    private int remaining;
    private boolean started;

    Op10PlayerTimedAction(int n, int n2, int n3) {
        this.dir = n;
        this.speed = n2;
        this.remaining = n3;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            scene.player.direction = this.dir;
            scene.player.applyMode(3);
            scene.player.visible = true;
            scene.session.world.playerX = scene.player.x;
            scene.session.world.playerY = scene.player.y;
            scene.setCameraCenter(scene.player.x, scene.player.y);
            return false;
        }
        if (this.remaining <= 0) {
            this.stop(scene);
            return true;
        }
        scene.player.direction = this.dir;
        scene.player.step(this.speed);
        scene.session.world.playerX = scene.player.x;
        scene.session.world.playerY = scene.player.y;
        scene.setCameraCenter(scene.player.x, scene.player.y);
        --this.remaining;
        if (this.remaining > 0) {
            return false;
        }
        this.stop(scene);
        return true;
    }

    private void stop(VqsvGameRuntime.Scene scene) {
        scene.player.direction = this.dir;
        scene.player.applyMode(0);
        scene.session.world.playerX = scene.player.x;
        scene.session.world.playerY = scene.player.y;
        scene.setCameraCenter(scene.player.x, scene.player.y);
    }
}

