/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.world.WorldResumeMode;

final class BattleThenResumeWorldRuntime
implements BattleRuntimeAdapter {
    private final BattleRuntimeAdapter battle;
    private final Blocking resumeActivity;
    private final WorldResumeMode resumeMode;
    private final String reason;

    BattleThenResumeWorldRuntime(BattleRuntimeAdapter battleRuntimeAdapter, Blocking blocking, WorldResumeMode worldResumeMode, String string) {
        this.battle = battleRuntimeAdapter;
        this.resumeActivity = blocking;
        this.resumeMode = worldResumeMode;
        this.reason = string;
    }

    @Override
    public boolean handleMouseWheel(VqsvGameRuntime.Scene scene, int n) {
        return this.battle.handleMouseWheel(scene, n);
    }

    @Override
    public boolean pointerPressedScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        return this.battle.pointerPressedScrollbar(scene, n, n2);
    }

    @Override
    public boolean scrollbarDragging() {
        return this.battle.scrollbarDragging();
    }

    @Override
    public boolean dragScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        return this.battle.dragScrollbar(scene, n, n2);
    }

    @Override
    public void releaseScrollbar(VqsvGameRuntime.Scene scene) {
        this.battle.releaseScrollbar(scene);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.battle.tick(scene)) {
            return false;
        }
        scene.session.world.resumeMode = this.resumeMode;
        scene.session.runtime.activity = this.resumeActivity;
        scene.worldUi.visible = true;
        scene.player.visible = true;
        VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
        NguyenMocRoutePresentationPolicy.resumeWorld(scene, this.reason);
        scene.session.story.trace().add("UNIFIED-DESIGN panel battle return reason=" + this.reason + " resumeMode=" + String.valueOf((Object)this.resumeMode) + " activity=" + (this.resumeActivity == null ? "null" : this.resumeActivity.getClass().getSimpleName()));
        return false;
    }
}

