/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.ActorInteractionFreeWorldTrigger;
import vqsv.game.Delay;
import vqsv.game.Event;
import vqsv.game.VqsvSceneScriptSupport;

final class Scene1Room0Group2ElderScript {
    private Scene1Room0Group2ElderScript() {
    }

    static void appendTo(List<Event> list) {
        list.add(scene -> new ActorInteractionFreeWorldTrigger(1, 0, 2, 1, 1, 0, 52));
        list.add(VqsvSceneScriptSupport.dialogOp4("Neil", "B\u1ecb b\u1eaft", 0, 0));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "Nh\u1eefng con th\u1ecf tr\u00f4ng d\u1ec5 th\u01b0\u01a1ng l\u00e0m sao.", 0, -1));
        list.add(scene -> {
            scene.op5ActorEffect(0, 0, 9, 0, 0);
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(VqsvSceneScriptSupport.dialogOp4("Neil", "Tr\u01b0\u1edfng th\u00f4n ... c\u00f3 v\u1ebb m\u1ee5c ti\u00eau sai ...", 0, 0));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "Ti\u1ec3u t\u1eed th\u00fai, ng\u01b0\u01a1i bao nhi\u00eau tu\u1ed5i m\u00e0 l\u00ean m\u1eb7t d\u1ea1y ta h\u1ea3? \u0110\u00e2y, Cho ng\u01b0\u01a1i chu\u1ea9n b\u1ecb 3 s\u1ee7ng v\u1eadt. Hi\u1ec7n t\u1ea1i H\u1eafc Long Qu\u00e2n \u0111\u00e3 chi\u1ebfm l\u0129nh ph\u00e2n n\u1eeda \u0111\u1ea1i l\u1ee5c. Chi\u1ebfn \u0111\u1ed9i s\u1ee7ng v\u1eadt Ho\u00e0ng Gia c\u1ee7a ch\u00fang ta th\u00ec \u0111ang gi\u01b0\u01a1ng m\u1eaft \u1ebfch nh\u00ecn. Ng\u01b0\u01a1i mu\u1ed1n \u0111\u1ed1i ph\u00f3 b\u1ecdn h\u1ecd nh\u1ea5t \u0111\u1ecbnh ph\u1ea3i ch\u00fa \u00fd.", 0, -1));
        list.add(scene -> {
            scene.op5ActorEffect(0, 0, 14, 0, 0);
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(VqsvSceneScriptSupport.dialogOp4("Neil", "T\u1ed1t qu\u00e1! Ta \u0111i xem!", 0, 0));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "\u1eb6c, ta ch\u01b0a n\u00f3i xong. Gi\u1edd ng\u01b0\u01a1i ch\u1ec9 \u0111\u01b0\u1ee3c ch\u1ecdn m\u1ed9t, d\u00f9ng n\u00f3 \u0111\u00e1nh th\u1eafng ta m\u1edbi c\u00f3 th\u1ec3 mang \u0111i.", 0, -1));
        list.add(VqsvSceneScriptSupport.dialogOp4("Neil", "Th\u1ebf n\u00e0y ch\u1ea3 b\u1eb1ng cho \u00e0?", 0, 0));
        list.add(scene -> {
            scene.op5ActorEffect(1, 52, 3, 0, 0);
            return null;
        });
        list.add(VqsvSceneScriptSupport.taskNoticeOp45(1, "L\u1ef1a ch\u1ecdn s\u1ee7ng v\u1eadt c\u00f9ng tr\u01b0\u1edfng th\u00f4n t\u1ef7 th\u00ed.", "scene1 room0 group2"));
        list.add(scene -> {
            scene.session.story.eventState.op14CompleteEvent(1, 0, 2);
            return null;
        });
    }
}

