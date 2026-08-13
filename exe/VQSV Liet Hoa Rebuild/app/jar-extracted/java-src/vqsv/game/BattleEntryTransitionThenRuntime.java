/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.VqsvGameRuntime;

final class BattleEntryTransitionThenRuntime
implements BattleRuntimeAdapter {
    private final BattleRuntimeAdapter runtime;
    private final int sourceEffectId;
    private final int sourceMode;
    private boolean started;
    private boolean runtimeStarted;

    BattleEntryTransitionThenRuntime(BattleRuntimeAdapter battleRuntimeAdapter, int n, int n2) {
        this.runtime = battleRuntimeAdapter;
        this.sourceEffectId = n;
        this.sourceMode = n2;
    }

    @Override
    public boolean handleMouseWheel(VqsvGameRuntime.Scene scene, int n) {
        return this.runtimeStarted && this.runtime.handleMouseWheel(scene, n);
    }

    @Override
    public boolean pointerPressedScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        return this.runtimeStarted && this.runtime.pointerPressedScrollbar(scene, n, n2);
    }

    @Override
    public boolean scrollbarDragging() {
        return this.runtimeStarted && this.runtime.scrollbarDragging();
    }

    @Override
    public boolean dragScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        return this.runtimeStarted && this.runtime.dragScrollbar(scene, n, n2);
    }

    @Override
    public void releaseScrollbar(VqsvGameRuntime.Scene scene) {
        if (this.runtimeStarted) {
            this.runtime.releaseScrollbar(scene);
        }
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            if (this.sourceEffectId == 6) {
                scene.effect.startBattleEntryTransition(this.sourceMode);
            } else {
                scene.effect.startFlash(14, 0);
            }
            scene.session.story.trace().add("PORTED/PARTIAL battle op32 pre-entry transition sourceEffect=" + this.sourceEffectId + " mode=" + this.sourceMode + " exact root b.java pixel parity pending");
            return false;
        }
        if (!this.runtimeStarted) {
            if (!scene.effect.doneOverlay(scene)) {
                return false;
            }
            this.runtimeStarted = true;
            scene.effect.clearOverlay();
        }
        return this.runtime.tick(scene);
    }
}

