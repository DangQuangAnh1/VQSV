/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import java.util.Map;
import java.util.WeakHashMap;
import vqsv.game.Actor;
import vqsv.game.VqsvGameRuntime;
import vqsv.quest.QuestMarker;
import vqsv.render.SpriteAnimator;

final class VqsvQuestMarkerRuntime {
    private static final Map<QuestMarker, SpriteAnimator> ANIMATIONS = new WeakHashMap<QuestMarker, SpriteAnimator>();

    private VqsvQuestMarkerRuntime() {
    }

    static boolean tick(QuestMarker questMarker, VqsvGameRuntime.Scene scene) {
        Actor actor = VqsvQuestMarkerRuntime.actor(scene, questMarker.actorId);
        if (actor == null || !actor.visible) {
            ANIMATIONS.remove(questMarker);
            return true;
        }
        VqsvQuestMarkerRuntime.animation(questMarker).tick();
        return false;
    }

    static void render(QuestMarker questMarker, Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        Actor actor = VqsvQuestMarkerRuntime.actor(scene, questMarker.actorId);
        if (actor == null || !actor.visible) {
            return;
        }
        VqsvQuestMarkerRuntime.animation(questMarker).draw(graphics2D, actor.x - scene.session.world.cameraX, actor.y - scene.session.world.cameraY - 40, 0);
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
    }

    private static SpriteAnimator animation(QuestMarker questMarker) {
        SpriteAnimator spriteAnimator = ANIMATIONS.get(questMarker);
        if (spriteAnimator == null) {
            spriteAnimator = SpriteAnimator.load(259);
            spriteAnimator.setState(questMarker.animation);
            ANIMATIONS.put(questMarker, spriteAnimator);
        }
        return spriteAnimator;
    }
}

