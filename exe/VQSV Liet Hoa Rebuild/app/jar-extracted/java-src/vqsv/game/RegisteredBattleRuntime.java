/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.VqsvGameRuntime;

final class RegisteredBattleRuntime
implements BattleRuntimeAdapter {
    private final BattleRuntimeAdapter delegate;

    RegisteredBattleRuntime(BattleRuntimeAdapter battleRuntimeAdapter) {
        this.delegate = battleRuntimeAdapter;
    }

    @Override
    public boolean handleMouseWheel(VqsvGameRuntime.Scene scene, int n) {
        return this.delegate.handleMouseWheel(scene, n);
    }

    @Override
    public boolean pointerPressedScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        return this.delegate.pointerPressedScrollbar(scene, n, n2);
    }

    @Override
    public boolean scrollbarDragging() {
        return this.delegate.scrollbarDragging();
    }

    @Override
    public boolean dragScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        return this.delegate.dragScrollbar(scene, n, n2);
    }

    @Override
    public void releaseScrollbar(VqsvGameRuntime.Scene scene) {
        this.delegate.releaseScrollbar(scene);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        scene.claimBattleInputOwner(this);
        boolean bl = this.delegate.tick(scene);
        if (bl) {
            scene.releaseBattleInputOwner(this);
        }
        return bl && scene.pendingBattleLossRespawn == null;
    }
}

