/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.Graphics2D;
import vqsv.game.VqsvGameRuntime;

final class VqsvDarkRoomPresentation {
    private static final int[] CAMERA_FOCUS_Y_OFFSETS = new int[]{21, 35, 50, 0, 45};

    private VqsvDarkRoomPresentation() {
    }

    static View evaluate(VqsvGameRuntime.Scene scene) {
        if (!scene.session.world.useMap || !VqsvDarkRoomPresentation.owns(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex)) {
            return View.INACTIVE;
        }
        int n = scene.session.progression.ride.activeIndex;
        int n2 = n + 1;
        if (n2 < 0 || n2 >= CAMERA_FOCUS_Y_OFFSETS.length) {
            n2 = 0;
        }
        int n3 = scene.sourceCameraLightAnchorActive ? scene.sourceCameraLightAnchorX : scene.player.x;
        int n4 = scene.sourceCameraLightAnchorActive ? scene.sourceCameraLightAnchorY : scene.player.y;
        return new View(true, n3 - scene.session.world.cameraX, n4 - scene.session.world.cameraY - CAMERA_FOCUS_Y_OFFSETS[n2], scene.session.progression.badges.darknessVisibilityRadius());
    }

    static void render(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        View view = VqsvDarkRoomPresentation.evaluate(scene);
        if (!view.active) {
            return;
        }
        Color color = graphics2D.getColor();
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, view.centerY - view.radius);
        graphics2D.fillRect(0, view.centerY - view.radius, view.centerX - view.radius, view.radius * 2);
        graphics2D.fillRect(0, view.centerY + view.radius, 240, 320 - (view.centerY + view.radius));
        graphics2D.fillRect(view.centerX + view.radius, view.centerY - view.radius, 240 - (view.centerX + view.radius), view.radius * 2);
        graphics2D.setColor(color);
    }

    static boolean owns(int n, int n2) {
        return n == 5 && n2 == 6 || n == 4 && (n2 == 3 || n2 == 4);
    }

    static final class View {
        static final View INACTIVE = new View(false, 0, 0, 0);
        final boolean active;
        final int centerX;
        final int centerY;
        final int radius;

        private View(boolean bl, int n, int n2, int n3) {
            this.active = bl;
            this.centerX = n;
            this.centerY = n2;
            this.radius = n3;
        }
    }
}

