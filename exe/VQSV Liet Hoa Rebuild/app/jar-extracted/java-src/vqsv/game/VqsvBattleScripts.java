/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.Blocking;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSourceStoryState;

final class VqsvBattleScripts {
    private VqsvBattleScripts() {
    }

    static Blocking room1BunnyBattleCaptureRuntime(VqsvGameRuntime.Scene scene) {
        VqsvSourceStoryState.ensureInitialDienMieu(scene, "room1 group0 Bunny battle entry");
        scene.session.story.trace().add("PORTED/APPROX room1 group0 op52 this.i=true game.c.j=false args=[0,1]");
        scene.session.story.trace().add("PORTED/APPROX room1 group0 op66 an.U=0");
        VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE1_ROOM1_GROUP0_BUNNY;
        return new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(vqsvBattleEventDescriptor.questPetWorldRetryRequest(scene, -1)), 6, vqsvBattleEventDescriptor.op32Mode(0));
    }

    static Blocking room0Group6ElderBattleRuntime(VqsvGameRuntime.Scene scene) {
        return VqsvBattleRuntimeFactory.create(VqsvBattleEventDescriptor.SCENE1_ROOM0_GROUP6_ELDER.request(scene, 0));
    }
}

