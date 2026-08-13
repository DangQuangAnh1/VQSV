/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.ActorTransitionFreeWorldTrigger;
import vqsv.game.Event;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleScripts;
import vqsv.game.VqsvPostBattleDownstreamDescriptor;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvWorldResumeDescriptor;

final class Scene1Room1BunnyScript {
    private Scene1Room1BunnyScript() {
    }

    static void appendTo(List<Event> list) {
        list.add(VqsvBattleScripts::room1BunnyBattleCaptureRuntime);
        list.add(scene -> {
            VqsvBattleEventDescriptor.SCENE1_ROOM1_GROUP0_BUNNY.consumeOp47(scene);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialog("Neil", "Ch\u00ednh l\u00e0 con th\u1ecf c\u1ee7a ng\u01b0\u01a1i, mau gi\u00fap ta b\u00e1o c\u00e1o k\u1ebft qu\u1ea3 \u0111\u1ec3 v\u01b0\u1ee3t qua"));
        list.add(scene -> {
            scene.op56ActorVisibility(1, new int[]{50}, new int[]{0});
            return null;
        });
        list.add(scene -> {
            scene.session.story.eventState.op23MarkEventComplete(1, 0, 1);
            return null;
        });
        list.add(VqsvSceneScriptSupport.taskNotice("Tr\u1edf v\u1ec1 t\u00ecm tr\u01b0\u1edfng th\u00f4n!"));
        list.add(scene -> {
            scene.session.story.eventState.op14CompleteEvent(1, 1, 0);
            VqsvPostBattleDownstreamDescriptor.SCENE1_ROOM1_GROUP0_BUNNY.traceAndAssert(scene);
            scene.session.story.trace().add("PORTED op86 gate preview [1,1,0]=" + scene.session.story.eventState.sourceEventState(1, 1, 0) + " complete=" + scene.session.story.eventState.sourceEventStateComplete(1, 1, 0));
            return VqsvWorldResumeDescriptor.SCENE1_ROOM1_AFTER_BUNNY_TO_ROOM0.wrap(new ActorTransitionFreeWorldTrigger(1, 1, 37, 3, 1, 0, 30));
        });
    }
}

