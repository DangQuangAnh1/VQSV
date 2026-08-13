/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import vqsv.game.Actor;
import vqsv.game.VqsvGameRuntime;
import vqsv.render.SpriteAnimator;

final class TempSprite {
    final int actorId;
    final SpriteAnimator anim = SpriteAnimator.load(259);
    final boolean fixedPosition;
    final int x;
    final int y;
    final int anchorOffsetY;
    int left;

    TempSprite(int n, int n2, int n3) {
        this(n, n2, n3, -40);
    }

    TempSprite(int n, int n2, int n3, short s) {
        this.actorId = n;
        this.fixedPosition = false;
        this.x = 0;
        this.y = 0;
        this.anchorOffsetY = s;
        this.left = n3;
        this.anim.setState(n2);
    }

    TempSprite(int n, int n2, int n3, int n4) {
        this.actorId = -2;
        this.fixedPosition = true;
        this.x = n;
        this.y = n2;
        this.anchorOffsetY = 0;
        this.left = n4;
        this.anim.setState(n3);
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        this.anim.tick();
        return this.anim.isOnLastFrame() || this.left-- <= 0 || !this.fixedPosition && this.actorId >= 0 && (this.actorId >= scene.actors.length || scene.actors[this.actorId] == null);
    }

    void render(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        Actor actor;
        if (this.fixedPosition) {
            this.anim.draw(graphics2D, this.x - scene.session.world.cameraX, this.y - scene.session.world.cameraY, 0);
            return;
        }
        Actor actor2 = actor = this.actorId == -1 ? scene.player : scene.actors[this.actorId];
        if (actor != null && actor.visible) {
            this.anim.draw(graphics2D, actor.x - scene.session.world.cameraX, actor.y - scene.session.world.cameraY + this.anchorOffsetY, 0);
        }
    }
}

