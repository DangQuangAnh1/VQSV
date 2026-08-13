/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.Delay;
import vqsv.game.Event;
import vqsv.game.Op13FreeWorldTrigger;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvRoom1Group1SavePromptWrapper;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvWorldResumeDescriptor;
import vqsv.ui.text.TextBox;

final class Scene1Room0Group0Script {
    private Scene1Room0Group0Script() {
    }

    static void appendTo(List<Event> list) {
        VqsvGameRuntime.Scene.tenYearsEventIndex = list.size();
        list.add(scene -> {
            scene.text = TextBox.full(60, 90, "#FFFFFFM\u01b0\u1eddi n\u0103m sau...", true);
            return VqsvSceneScriptSupport.waitForText();
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{36, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51}, new int[]{1, 1, 1, 1, 1, 1, 0, 1, 0, 3, 1, 0, 0, 0, 3});
            return null;
        });
        list.add(scene -> {
            scene.setPlayerPositionApprox(199, 218);
            scene.player.direction = 2;
            return null;
        });
        list.add(scene -> new Delay(30));
        list.add(scene -> {
            scene.text = TextBox.box(10, 260, 220, 50, "#1c6c91Ti\u1ebfng huy\u00ean n\u00e1o...", false);
            return null;
        });
        list.add(scene -> new Delay(60));
        list.add(scene -> {
            scene.spawnActorEffect(36, 13);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialogOp4("Ali", "Neil, th\u00f4n ta nhi\u1ec1u n\u0103m qua c\u00f3 \u00edt thi\u1ebfu ni\u00ean t\u00e0i n\u0103ng, c\u00f2n tr\u1ebb m\u00e0 c\u00f3 th\u1ec3 tham gia cu\u1ed9c thi cu\u1ed9c chi\u1ebfn s\u1ee7ng v\u1eadt Ho\u00e0ng Gia.", 0, -1));
        list.add(scene -> {
            scene.spawnActorEffect(50, 13);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialogOp4("Ti-Tan", "Neil \u0110\u00f3 kh\u00f4ng ph\u1ea3i l\u00e0 thi\u00ean t\u00e0i, khi y \u1edf c\u1eeda hu\u1ea5n luy\u1ec7n s\u1ee7ng v\u1eadt ch\u00e1u s\u1ebd ch\u00ecm v\u00e0o m\u1ed9t gi\u1ea5c ng\u1ee7 ng\u1eafn.", 0, -1));
        list.add(scene -> {
            scene.spawnActorEffect(36, 13);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialogOp4("Ali", "C\u00f3 l\u1ebd \u0111\u1ed9ng l\u1ef1c t\u1eeb khi H\u1eafc Long Qu\u00e2n b\u1eaft c\u00f3c ng\u01b0\u1eddi b\u1ea1n thanh mai tr\u00fac m\u00e3 c\u1ee7a y...", 0, -1));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "Ho!", 0, -1));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "H\u00f4m nay l\u00e0 th\u1eddi \u0111i\u1ec3m s\u00e1t h\u1ea1ch xem Neil c\u00f3 th\u1ec3 \u0111\u1ee9ng trong \u0111\u1ed9i ng\u0169 chi\u1ebfn \u0111\u1ed9i s\u1ee7ng v\u1eadt Ho\u00e0ng Gia hay kh\u00f4ng, Neil \u0111\u00e3 s\u1eb5n s\u00e0ng ch\u01b0a?", 0, -1));
        list.add(VqsvSceneScriptSupport.dialogOp4("Neil", "Tr\u01b0\u1edfng th\u00f4n, ng\u00e0i bi\u1ebft ta l\u00fac n\u00e0o c\u0169ng s\u1eb5n s\u00e0ng r\u1ed3i \u0111\u1ea5y!", 0, 0));
        list.add(VqsvSceneScriptSupport.dialogOp4("Tr\u01b0\u1edfng th\u00f4n", "T\u1ed1t l\u1eafm. Neil, ti\u1ebfn v\u1ec1 h\u01b0\u1edbng ph\u00eda \u0111\u00f4ng l\u00e0ng. N\u1ebfu c\u00f3 th\u1ec3 b\u1eaft \u0111\u01b0\u1ee3c th\u1ecf Bunny th\u00ec cu\u1ed9c s\u00e1t h\u1ea1ch coi nh\u01b0 ho\u00e0n th\u00e0nh.", 0, -1));
        list.add(scene -> scene.op17Item(0, 0, 1));
        list.add(scene -> scene.op17Item(0, 1, 2));
        list.add(scene -> scene.op17Item(0, 4, 5));
        list.add(scene -> {
            scene.op39RefreshPets();
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialogOp4("Neil", "R\u1ea5t \u0111\u01a1n gi\u1ea3n, ch\u1edd m\u1ed9t l\u00e1t", 0, 0));
        list.add(VqsvSceneScriptSupport.taskNoticeOp45(0, "Ti\u1ebfp nh\u1eadn nhi\u1ec7m v\u1ee5: \u0110\u1ebfn ph\u00eda \u0110\u00f4ng c\u1ee7a l\u00e0ng b\u1eaft s\u1ee7ng v\u1eadt.", "scene1 room0 group0"));
        list.add(scene -> scene.op10PlayerTimedAction(1, 4, 36));
        list.add(scene -> scene.op10PlayerTimedAction(0, 4, 12));
        list.add(scene -> scene.op10PlayerTimedAction(1, 4, 8));
        list.add(scene -> {
            scene.prepareTransition(55, 279, 240, 320);
            scene.op25SetGameFlag(1);
            scene.markWorldTransition(1, 1, 37);
            scene.loadScene1Room1(scene.session.world.transitionCenterX, scene.session.world.transitionCenterY);
            scene.placePlayerAtTransitionActorApprox(37, 16);
            return null;
        });
        list.add(scene -> {
            scene.session.story.eventState.op14CompleteEvent(1, 0, 0);
            scene.session.story.trace().add("PORTED source scene1 room0 group0 record29 op14 complete");
            return null;
        });
        list.add(scene -> new VqsvRoom1Group1SavePromptWrapper());
        VqsvGameRuntime.Scene.room1BunnyOp13EventIndex = list.size();
        list.add(scene -> VqsvWorldResumeDescriptor.SCENE1_ROOM1_AFTER_SAVE_TO_OP13.wrap(new Op13FreeWorldTrigger(1, 1, 0, 370, 176, 80, 32)));
    }
}

