/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.ActionSet;
import vqsv.game.CameraPan;
import vqsv.game.Delay;
import vqsv.game.Event;
import vqsv.game.Opcode34Counter;
import vqsv.game.TimedAction;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceStoryState;
import vqsv.text.VqsvText;
import vqsv.ui.text.TextBox;

final class Scene1Room3EntryScript {
    private Scene1Room3EntryScript() {
    }

    static void appendTo(List<Event> list) {
        list.add(scene -> {
            VqsvSourceStoryState.ensureInitialDienMieu(scene, "scene1 room3 group0 entry before Sophie battle");
            scene.text = TextBox.full(60, 90, VqsvText.Scene1Room3BeforeTenYears.TEXT[0], true);
            return VqsvSceneScriptSupport.waitForText();
        });
        list.add(scene -> {
            scene.effect.startFade(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{48, 49, 50}, new int[]{1, 2, 2});
            return null;
        });
        list.add(scene -> new CameraPan(49, 0));
        list.add(scene -> new Delay(15));
        list.add(scene -> new CameraPan(48, 10));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[1]));
        list.add(scene -> new ActionSet(new int[]{49, 50}, new int[]{0, 0}, new int[]{0, 0}));
        list.add(scene -> new TimedAction(new int[]{49, 50}, new int[]{0, 0}, new int[]{4, 4}, new int[]{13, 13}));
        list.add(scene -> new TimedAction(new int[]{49, 50}, new int[]{3, 3}, new int[]{4, 4}, new int[]{13, 13}));
        list.add(scene -> new TimedAction(new int[]{49, 50}, new int[]{0, 0}, new int[]{4, 4}, new int[]{23, 23}));
        list.add(scene -> new TimedAction(new int[]{49, 50}, new int[]{3, 3}, new int[]{4, 4}, new int[]{20, 20}));
        list.add(scene -> new TimedAction(new int[]{49, 50}, new int[]{2, 2}, new int[]{4, 4}, new int[]{18, 18}));
        list.add(scene -> new ActionSet(new int[]{49, 50}, new int[]{1, 1}, new int[]{3, 3}));
        list.add(scene -> new ActionSet(new int[]{49, 50}, new int[]{1, 1}, new int[]{1, 1}));
        list.add(scene -> new ActionSet(new int[]{49, 50}, new int[]{2, 2}, new int[]{2, 2}));
        list.add(scene -> {
            scene.spawnActorEffect(49, 14);
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[2]));
        list.add(scene -> new TimedAction(new int[]{48}, new int[]{0}, new int[]{4}, new int[]{6}));
        list.add(scene -> new TimedAction(new int[]{48}, new int[]{1}, new int[]{4}, new int[]{13}));
        list.add(scene -> new TimedAction(new int[]{48}, new int[]{2}, new int[]{4}, new int[]{8}));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[3]));
        list.add(scene -> {
            scene.spawnActorEffect(49, 7);
            return null;
        });
        list.add(scene -> new ActionSet(new int[]{49, 50}, new int[]{0, 0}, new int[]{0, 0}));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[4]));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[5]));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[6]));
        list.add(scene -> new TimedAction(new int[]{48, 49, 50}, new int[]{0, 0, 0}, new int[]{4, 4, 4}, new int[]{13, 13, 13}));
        list.add(scene -> new TimedAction(new int[]{48, 49, 50}, new int[]{1, 1, 1}, new int[]{4, 4, 4}, new int[]{20, 20, 20}));
        list.add(scene -> new ActionSet(new int[]{48}, new int[]{2}, new int[]{2}));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[7]));
        list.add(scene -> new ActionSet(new int[]{49}, new int[]{0}, new int[]{0}));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[8]));
        list.add(scene -> {
            scene.spawnActorEffect(48, 8);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[9]));
        list.add(scene -> new TimedAction(new int[]{49, 50}, new int[]{2, 2}, new int[]{4, 4}, new int[]{16, 16}));
        list.add(scene -> new ActionSet(new int[]{49, 50}, new int[]{0, 0}, new int[]{0, 0}));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[10]));
        list.add(VqsvSceneScriptSupport.dialog("Neil", "..."));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[11]));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[12]));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[13]));
        list.add(scene -> new Delay(15));
        list.add(scene -> new TimedAction(new int[]{48}, new int[]{2}, new int[]{4}, new int[]{10}));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[14]));
        list.add(scene -> {
            scene.spawnActorEffect(49, 5);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[15]));
        list.add(VqsvSceneScriptSupport.dialog("Neil", "..."));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[16]));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[17]));
        list.add(scene -> {
            scene.spawnActorEffect(49, 14);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[18]));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[19]));
        list.add(scene -> {
            VqsvSceneScriptSupport.setActive(scene, new int[]{53, 54, 55, 56}, new int[]{0, 0, 0, 0});
            return null;
        });
        list.add(scene -> new TimedAction(new int[]{53, 54, 55, 56}, new int[]{0, 0, 0, 0}, new int[]{4, 4, 4, 4}, new int[]{23, 23, 23, 23}));
        list.add(scene -> new TimedAction(new int[]{53, 54, 55, 56}, new int[]{3, 3, 3, 3}, new int[]{4, 4, 4, 4}, new int[]{15, 15, 15, 15}));
        list.add(scene -> new ActionSet(new int[]{53, 54, 55, 56}, new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}));
        list.add(VqsvSceneScriptSupport.dialog("??", VqsvText.Scene1Room3BeforeTenYears.TEXT[20]));
        list.add(scene -> {
            scene.spawnActorEffect(48, 7);
            return null;
        });
        list.add(scene -> {
            scene.spawnActorEffect(49, 7);
            return null;
        });
        list.add(scene -> new ActionSet(new int[]{49}, new int[]{2}, new int[]{2}));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[21]));
        list.add(scene -> new ActionSet(new int[]{49, 50}, new int[]{0, 0}, new int[]{0, 0}));
        list.add(scene -> new TimedAction(new int[]{53, 49, 56, 50}, new int[]{0, 0, 0, 0}, new int[]{6, 4, 6, 4}, new int[]{4, 4, 4, 4}));
        list.add(scene -> new TimedAction(new int[]{53, 49, 56, 50}, new int[]{2, 2, 2, 2}, new int[]{4, 4, 4, 4}, new int[]{6, 6, 6, 6}));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[22]));
        list.add(scene -> new TimedAction(new int[]{48}, new int[]{2}, new int[]{4}, new int[]{6}));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[23]));
        list.add(scene -> new ActionSet(new int[]{53, 56, 49}, new int[]{0, 0, 0}, new int[]{0, 0, 0}));
        list.add(VqsvSceneScriptSupport.dialog("??", VqsvText.Scene1Room3BeforeTenYears.TEXT[24]));
        list.add(VqsvSceneScriptSupport.dialog("??", VqsvText.Scene1Room3BeforeTenYears.TEXT[25]));
        list.add(scene -> VqsvBattleRuntimeFactory.create(VqsvBattleEventDescriptor.SCENE1_ROOM3_GROUP0_SOPHIE.scriptedDefeatRequest(scene, 0, 1)));
        list.add(scene -> {
            VqsvBattleEventDescriptor.SCENE1_ROOM3_GROUP0_SOPHIE.consumeOp47(scene);
            return null;
        });
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{50});
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialog("??", VqsvText.Scene1Room3BeforeTenYears.TEXT[26]));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[27]));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[28]));
        list.add(scene -> {
            scene.spawnActorEffect(49, 6);
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(VqsvSceneScriptSupport.dialog("Sophie", VqsvText.Scene1Room3BeforeTenYears.TEXT[29]));
        list.add(VqsvSceneScriptSupport.dialog("??", VqsvText.Scene1Room3BeforeTenYears.TEXT[30]));
        list.add(scene -> new TimedAction(new int[]{49, 53, 54, 55, 56}, new int[]{1, 1, 1, 1, 1}, new int[]{4, 4, 4, 4, 4}, new int[]{15, 15, 15, 15, 15}));
        list.add(scene -> new TimedAction(new int[]{48}, new int[]{2}, new int[]{4}, new int[]{4}));
        list.add(scene -> new TimedAction(new int[]{49, 53, 54, 55, 56}, new int[]{2, 2, 2, 2, 2}, new int[]{4, 4, 4, 4, 4}, new int[]{23, 23, 23, 23, 23}));
        list.add(scene -> {
            VqsvSceneScriptSupport.hide(scene, new int[]{49, 53, 54, 55, 56});
            return null;
        });
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> new Opcode34Counter(70, 0, 0));
        list.add(scene -> {
            scene.text = TextBox.box(20, 220, 200, 40, VqsvText.Scene1Room3BeforeTenYears.TEXT[31], true);
            return VqsvSceneScriptSupport.waitForText();
        });
        list.add(scene -> new Delay(30));
        list.add(scene -> {
            scene.text = TextBox.full(60, 90, VqsvText.Scene1Room3BeforeTenYears.TEXT[32], true);
            return VqsvSceneScriptSupport.waitForText();
        });
        list.add(scene -> {
            scene.spawnActorEffect(48, 1);
            return null;
        });
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[33]));
        list.add(scene -> {
            scene.effect.startIcon("ikon_1", 120, 100, 10);
            return scene.effect::doneOverlay;
        });
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[34]));
        list.add(scene -> {
            scene.spawnActorEffect(48, 13);
            return null;
        });
        list.add(scene -> new Delay(15));
        list.add(VqsvSceneScriptSupport.dialog("Neil", VqsvText.Scene1Room3BeforeTenYears.TEXT[35]));
        list.add(scene -> {
            scene.effect.startFade(2, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.prepareTransition(199, 218, 240, 320, 2);
            scene.markWorldTransition(1, 0, -1);
            return null;
        });
        list.add(scene -> {
            scene.loadScene1Room0(scene.session.world.transitionCenterX, scene.session.world.transitionCenterY);
            return null;
        });
        list.add(scene -> {
            scene.effect.startFade(1, 0);
            return scene.effect::doneOverlay;
        });
        list.add(scene -> {
            scene.session.story.eventState.op14CompleteEvent(1, 3, 0);
            scene.session.story.trace().add("PORTED source scene1 room3 group0 record102 op14 complete");
            return null;
        });
    }
}

