/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.Event;
import vqsv.game.Room0Group6Start;
import vqsv.game.Room0PostGroup6FreeWorld;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleScripts;
import vqsv.game.VqsvPostBattleDownstreamDescriptor;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvWorldResumeDescriptor;
import vqsv.ui.text.TextBox;

final class Scene1Room0Group6ElderBattleScript {
    private Scene1Room0Group6ElderBattleScript() {
    }

    static void appendTo(List<Event> list) {
        list.add(scene -> new Room0Group6Start());
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "Ti\u1ec3u t\u1eed th\u00fai, ti\u1ebfp chi\u00eau!", 0, -1));
        list.add(scene -> {
            scene.op67SetBattleActor(52);
            return null;
        });
        list.add(VqsvBattleScripts::room0Group6ElderBattleRuntime);
        list.add(scene -> {
            VqsvBattleEventDescriptor.SCENE1_ROOM0_GROUP6_ELDER.consumeOp47(scene);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "R\u1ea5t t\u1ed1t, nh\u01b0 v\u1eady, ch\u00fang ta c\u0169ng y\u00ean t\u00e2m. Neil, nh\u1eefng v\u1eadt n\u00e0y ng\u01b0\u01a1i mang theo, nh\u1eefng l\u00fac nguy k\u1ecbch s\u1ebd c\u1ea7n d\u00f9ng \u0111\u1ebfn.", 0, -1));
        list.add(scene -> scene.op31CurrencyReward(0, 0, 500));
        list.add(scene -> scene.op17Item(0, 4, 10));
        list.add(scene -> scene.op17Item(0, 11, 2));
        list.add(scene -> scene.op19SpecialReward(5, 1));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "M\u1ed7i khi ng\u01b0\u01a1i nh\u00ecn th\u1ea5y ho\u1eb7c \u0111\u1ea1t \u0111\u01b0\u1ee3c m\u1ed9t s\u1ee7ng v\u1eadt m\u1edbi, s\u00e1ch tranh l\u00fd s\u1ebd gia t\u0103ng ch\u1ee7ng lo\u1ea1i s\u1ee7ng v\u1eadt, do \u0111\u00f3 c\u00e0ng thu th\u1eadp nhi\u1ec1u c\u00e0ng t\u1ed1t.", 0, -1));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "Sau khi \u0111\u1ebfn B\u00edch Th\u1ee7y Th\u00e0nh, nh\u1edb t\u00ecm Abra, \u00f4ng \u1ea5y s\u1ebd gi\u00fap ng\u01b0\u01a1i tr\u1edf th\u00e0nh tay hu\u1ea5n luy\u1ec7n s\u1ee7ng v\u1eadt m\u1ea1nh m\u1ebd h\u01a1n.", 0, -1));
        list.add(VqsvSceneScriptSupport.dialogOp4("Neil", "\u1eecm, ta nh\u1edb r\u1ed3i!", 0, 0));
        list.add(scene -> {
            scene.session.story.eventState.op23MarkEventComplete(1, 0, 4);
            return null;
        });
        list.add(scene -> {
            scene.session.story.eventState.op23MarkEventComplete(1, 0, 5);
            return null;
        });
        list.add(VqsvSceneScriptSupport.taskNoticeOp45(2, "\u0110\u1ebfn B\u00edch Th\u1ee7y Th\u00e0nh.", "scene1 room0 group6"));
        list.add(scene -> {
            scene.session.story.trace().add("PORTED/APPROX room0 group6 op40 free-world notice");
            scene.text = TextBox.openBox("Gi\u1edd c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.");
            return VqsvSceneScriptSupport.waitForText();
        });
        list.add(scene -> {
            scene.session.story.eventState.op14CompleteEvent(1, 0, 6);
            scene.sourceRefreshBqTaskMarkers();
            VqsvPostBattleDownstreamDescriptor.SCENE1_ROOM0_GROUP6_ELDER.traceAndAssert(scene);
            return null;
        });
        list.add(scene -> VqsvWorldResumeDescriptor.SCENE1_ROOM0_AFTER_GROUP6_FREEWORLD.wrap(new Room0PostGroup6FreeWorld()));
    }
}

