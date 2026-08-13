/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.battle.BattleRequest;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceOps;
import vqsv.ui.text.TextBox;

final class Scene1Room4Group0Script {
    private static final int TRIGGER_X = 144;
    private static final int TRIGGER_Y = 32;
    private static final int TRIGGER_W = 16;
    private static final int TRIGGER_H = 64;

    private Scene1Room4Group0Script() {
    }

    static Blocking tryStart(VqsvGameRuntime.Scene scene) {
        if (!scene.session.story.eventState.sourceEventStateComplete(1, 2, 0) || scene.session.story.eventState.sourceEventStateComplete(1, 4, 0) || !scene.playerIntersectsSourceRect(144, 32, 16, 64)) {
            return null;
        }
        return new Flow();
    }

    private static final class Flow
    implements Blocking {
        private final VqsvBattleEventDescriptor descriptor = VqsvBattleEventDescriptor.SCENE1_ROOM4_GROUP0_CHALCONE;
        private int phase;
        private Blocking wait;
        private BattleRequest battleRequest;
        private BattleRuntimeAdapter battle;

        private Flow() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.phase;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    scene.stopPlayerForSourceEvent();
                    scene.session.story.trace().add("PORTED source scene1 room4 group0 op15 [1,2,0] pass op13 rect=[144,32,16,64]");
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = Flow.dialog(scene, "Neil", "Chalcone, l\u1ea1i \u0111ang hu\u1ea5n luy\u1ec7n s\u1ee7ng v\u1eadt sao?", 0, 0);
                    return false;
                }
                case 2: {
                    this.wait = Flow.dialog(scene, "Chalcone", "Kh\u00f4ng, ch\u1edd ng\u01b0\u01a1i. Ng\u01b0\u01a1i \u0111i r\u1ed3i ta s\u1ebd kh\u00f4ng c\u00f3 \u0111\u1ed1i th\u1ee7, chi b\u1eb1ng so m\u1ed9t tr\u1eadn \u0111i?", -1, 0);
                    return false;
                }
                case 3: {
                    this.battleRequest = this.descriptor.request(scene, 0);
                    scene.session.story.trace().add("PORTED source scene1 room4 group0 op67 request boundary actor=53; battle construction deferred one update");
                    ++this.phase;
                    return false;
                }
                case 4: {
                    if (this.battle == null) {
                        this.battle = VqsvBattleRuntimeFactory.create(this.battleRequest);
                        this.battleRequest = null;
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.descriptor.consumeOp47(scene);
                    ++this.phase;
                    return false;
                }
                case 6: {
                    this.wait = Flow.dialog(scene, "Chalcone", "Tr\u00ean \u0111\u01b0\u1eddng ng\u01b0\u01a1i s\u1ebd g\u1eb7p nhi\u1ec1u k\u1ebb gi\u1ed1ng nh\u01b0 ta mang theo s\u1ee7ng v\u1eadt, n\u1ebfu nh\u01b0 g\u1eb7p b\u1ecdn h\u1ecd h\u00e3y ch\u00e0o h\u1ecfi m\u1ed9t c\u00e2u, b\u1ecdn h\u1ecd s\u1ebd gi\u00fap ng\u01b0\u01a1i nhanh ph\u00e1t tri\u1ec3n kh\u1ea3 n\u0103ng. S\u1ee7ng v\u1eadt c\u1ee7a ng\u01b0\u01a1i hi\u1ec7n kh\u00f4ng \u0111\u1ee7. Tr\u00ean th\u1ebf gi\u1edbi s\u1ee7ng v\u1eadt \u0111\u01b0\u1ee3c chia l\u00e0m b\u1ea3y h\u1ec7, c\u00f3 m\u1ed1i quan h\u1ec7 t\u01b0\u01a1ng kh\u1eafc, bi\u1ebft s\u1eed d\u1ee5ng thu\u1ed9c t\u00ednh kh\u1eafc ch\u1ebf \u0111\u1ed1i th\u1ee7 ch\u00ednh l\u00e0 m\u1ea5u ch\u1ed1t chi\u1ebfn \u0111\u1ea5u. S\u1ee7ng v\u1eadt n\u00e0y cho ng\u01b0\u01a1i, ch\u00fac ng\u01b0\u01a1i thu\u1eadn bu\u1ed3m xu\u00f4i gi\u00f3!", -1, 0);
                    return false;
                }
                case 7: {
                    this.wait = Flow.dialog(scene, "Neil", "\u0110a t\u1ea1!", 0, 0);
                    return false;
                }
                case 8: {
                    this.wait = Flow.notice(scene, "\u0110\u1ea1t \u0111\u01b0\u1ee3c \" Kim Ti\u00eam Oa Ng\u01b0u \"");
                    return false;
                }
                case 9: {
                    VqsvSourceOps.op36PetReward(scene, "scene1 room4 group0", 32, 5, 2, 0, 20, 45);
                    ++this.phase;
                    return false;
                }
                case 10: {
                    this.wait = Flow.notice(scene, "Ti\u1ebfp t\u1ee5c \u0111\u1ebfn B\u00edch Th\u1ee7y Th\u00e0nh.");
                    return false;
                }
                case 11: {
                    scene.session.story.eventState.op14CompleteEvent(1, 4, 0);
                    scene.session.story.trace().add("PORTED source scene1 room4 group0 op14 complete");
                    return true;
                }
            }
            return true;
        }

        private static Blocking dialog(VqsvGameRuntime.Scene scene, String string, String string2, int n, int n2) {
            scene.text = TextBox.dialog(scene.font, string, string2, n, n2);
            scene.session.story.trace().add("PORTED source scene1 room4 group0 op4 speaker=\"" + string + "\" side=" + n + " portrait=" + n2);
            return VqsvSceneScriptSupport.waitForText();
        }

        private static Blocking notice(VqsvGameRuntime.Scene scene, String string) {
            scene.text = TextBox.openBox(string);
            scene.session.story.trace().add("PORTED source scene1 room4 group0 op40 text=\"" + string + "\"");
            return VqsvSceneScriptSupport.waitForText();
        }
    }
}

