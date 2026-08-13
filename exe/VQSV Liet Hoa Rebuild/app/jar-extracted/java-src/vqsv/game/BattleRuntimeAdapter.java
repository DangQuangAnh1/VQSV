/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleInputPort;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

interface BattleRuntimeAdapter
extends Blocking,
BattleInputPort<VqsvGameRuntime.Scene> {
    public boolean pointerPressedScrollbar(VqsvGameRuntime.Scene var1, int var2, int var3);

    public boolean scrollbarDragging();

    public boolean dragScrollbar(VqsvGameRuntime.Scene var1, int var2, int var3);

    public void releaseScrollbar(VqsvGameRuntime.Scene var1);
}

