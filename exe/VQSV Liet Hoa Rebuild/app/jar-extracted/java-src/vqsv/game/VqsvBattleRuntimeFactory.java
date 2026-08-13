/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.RegisteredBattleRuntime;
import vqsv.game.VqsvBattleRuntime;
import vqsv.game.VqsvDoubleBattleRuntime;

final class VqsvBattleRuntimeFactory {
    private VqsvBattleRuntimeFactory() {
    }

    static BattleRuntimeAdapter create(BattleRequest battleRequest) {
        BattleRuntimeAdapter battleRuntimeAdapter = battleRequest.runtimeProfile().simultaneous2v2 ? new VqsvDoubleBattleRuntime(battleRequest) : new VqsvBattleRuntime(battleRequest);
        return new RegisteredBattleRuntime(battleRuntimeAdapter);
    }
}

