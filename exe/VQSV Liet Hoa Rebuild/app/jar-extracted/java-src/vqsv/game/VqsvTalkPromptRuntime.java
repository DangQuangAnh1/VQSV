/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.render.SpriteAnimator;
import vqsv.world.WorldTalkPromptEngine;

final class VqsvTalkPromptRuntime {
    private static final SpriteAnimator ANIMATION = SpriteAnimator.load(259);
    private static int activeAnimation = Integer.MIN_VALUE;

    private VqsvTalkPromptRuntime() {
    }

    static void tick(VqsvGameRuntime.Scene scene) {
        WorldTalkPromptEngine.TalkPromptRenderState talkPromptRenderState = VqsvFreeWorldRuntime.talkPromptRenderState(scene);
        if (!talkPromptRenderState.visible) {
            return;
        }
        VqsvTalkPromptRuntime.configure(talkPromptRenderState);
        ANIMATION.tick();
    }

    static void render(Graphics2D graphics2D, VqsvGameRuntime.Scene scene) {
        WorldTalkPromptEngine.TalkPromptRenderState talkPromptRenderState = VqsvFreeWorldRuntime.talkPromptRenderState(scene);
        if (!talkPromptRenderState.visible) {
            return;
        }
        VqsvTalkPromptRuntime.configure(talkPromptRenderState);
        ANIMATION.draw(graphics2D, talkPromptRenderState.x - scene.session.world.cameraX, talkPromptRenderState.y - scene.session.world.cameraY, 0);
    }

    private static void configure(WorldTalkPromptEngine.TalkPromptRenderState talkPromptRenderState) {
        if (activeAnimation == talkPromptRenderState.animation) {
            return;
        }
        activeAnimation = talkPromptRenderState.animation;
        ANIMATION.setState(talkPromptRenderState.animation);
    }
}

