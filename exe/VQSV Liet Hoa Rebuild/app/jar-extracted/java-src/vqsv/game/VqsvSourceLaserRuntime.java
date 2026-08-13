/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.Graphics2D;
import vqsv.game.Actor;
import vqsv.game.VqsvGameRuntime;

final class VqsvSourceLaserRuntime {
    private static final int SEGMENT_SIZE = 16;
    private static final Color OUTER_COLOR = new Color(65280);
    private static final Color INNER_COLOR = Color.WHITE;

    private VqsvSourceLaserRuntime() {
    }

    static boolean isLaser(Actor actor) {
        return actor != null && actor.sourceKind == 0 && actor.variant == 14;
    }

    static int beamSegments(VqsvGameRuntime.Scene scene, Actor actor) {
        int n;
        if (!VqsvSourceLaserRuntime.isLaser(actor) || !actor.visible || scene.mapRenderer == null) {
            return 0;
        }
        int n2 = (scene.mapRenderer.mapWidthPixels() + scene.mapRenderer.mapHeightPixels()) / 16 + 2;
        for (n = 0; n < n2; ++n) {
            int n3;
            int n4 = 16 * (n + 1);
            int n5 = actor.x + VqsvSourceLaserRuntime.directionDx(actor.direction, n4);
            if (!VqsvSourceLaserRuntime.hitsSourceActor(scene, actor, n5, n3 = actor.y + VqsvSourceLaserRuntime.directionDy(actor.direction, n4)) && scene.mapRenderer.terrainAtWorld(n5, n3) == 0) continue;
            return n;
        }
        return n;
    }

    static short[] expandedCollisionMask(VqsvGameRuntime.Scene scene, Actor actor) {
        short[] sArray;
        short[] sArray2 = sArray = actor == null ? null : actor.collisionMask();
        if (sArray == null || sArray.length < 4) {
            return null;
        }
        int n = VqsvSourceLaserRuntime.beamSegments(scene, actor) * 16;
        int n2 = sArray[0];
        int n3 = sArray[1];
        int n4 = sArray[2];
        int n5 = sArray[3];
        switch (actor.direction) {
            case 1: {
                n4 += n;
                break;
            }
            case 3: {
                n2 -= n;
                n4 += n;
                break;
            }
            case 2: {
                n3 -= n;
                n5 += n;
                break;
            }
            case 0: {
                n5 += n;
                break;
            }
        }
        return new short[]{VqsvSourceLaserRuntime.clampShort(n2), VqsvSourceLaserRuntime.clampShort(n3), VqsvSourceLaserRuntime.clampShort(n4), VqsvSourceLaserRuntime.clampShort(n5)};
    }

    static void render(VqsvGameRuntime.Scene scene, Graphics2D graphics2D, Actor actor) {
        if (!VqsvSourceLaserRuntime.isLaser(actor) || !actor.visible) {
            return;
        }
        int n = VqsvSourceLaserRuntime.beamSegments(scene, actor);
        int n2 = n * 16;
        int n3 = actor.sourceLaserPulse;
        int n4 = VqsvSourceLaserRuntime.sourceHitHeight(actor);
        int n5 = scene.session.world.cameraX;
        int n6 = scene.session.world.cameraY;
        switch (actor.direction) {
            case 2: {
                VqsvSourceLaserRuntime.fillBeam(graphics2D, actor.x - n5, actor.y - n4 - n6 - n2 + 8, n3, n2, true);
                break;
            }
            case 0: {
                VqsvSourceLaserRuntime.fillBeam(graphics2D, actor.x - n5, actor.y - n4 - n6 + 20, n3, (n + 1) * 16, true);
                break;
            }
            case 3: {
                VqsvSourceLaserRuntime.fillBeam(graphics2D, actor.x - n5 - 8 - n2, actor.y - n4 - n6 + 13, n3, n2, false);
                break;
            }
            case 1: {
                VqsvSourceLaserRuntime.fillBeam(graphics2D, actor.x - n5 + 7, actor.y - n4 - n6 + 13, n3, n2, false);
                break;
            }
        }
    }

    private static boolean hitsSourceActor(VqsvGameRuntime.Scene scene, Actor actor, int n, int n2) {
        for (Actor actor2 : scene.actors) {
            short[] sArray;
            if (actor2 == null || actor2.variant == actor.variant || (sArray = actor2.collisionMask()) == null || sArray.length < 4 || n < actor2.x + sArray[0] || n > actor2.x + sArray[0] + sArray[2] || n2 < actor2.y + sArray[1] || n2 > actor2.y + sArray[1] + sArray[3]) continue;
            return true;
        }
        return false;
    }

    private static void fillBeam(Graphics2D graphics2D, int n, int n2, int n3, int n4, boolean bl) {
        int n5 = n3 + 5;
        int n6 = n3 + 3;
        graphics2D.setColor(OUTER_COLOR);
        if (bl) {
            graphics2D.fillRect(n - n5 / 2, n2, n5, n4);
        } else {
            graphics2D.fillRect(n, n2 - n5 / 2, n4, n5);
        }
        graphics2D.setColor(INNER_COLOR);
        if (bl) {
            graphics2D.fillRect(n - n6 / 2, n2, n6, n4);
        } else {
            graphics2D.fillRect(n, n2 - n6 / 2, n4, n6);
        }
    }

    private static int sourceHitHeight(Actor actor) {
        short[] sArray = actor.hitMask();
        return sArray == null || sArray.length < 4 ? 0 : sArray[3];
    }

    private static int directionDx(int n, int n2) {
        return n == 1 ? n2 : (n == 3 ? -n2 : 0);
    }

    private static int directionDy(int n, int n2) {
        return n == 0 ? n2 : (n == 2 ? -n2 : 0);
    }

    private static short clampShort(int n) {
        return (short)Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, n));
    }
}

