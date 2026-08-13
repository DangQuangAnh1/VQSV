/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Objects;
import vqsv.battle.BattleRequest;
import vqsv.game.ActionSet;
import vqsv.game.Actor;
import vqsv.game.BattleEntryTransitionThenRuntime;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.Delay;
import vqsv.game.Move;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.Path;
import vqsv.game.Scene2Room1FreeWorld;
import vqsv.game.VqsvBattleEventDescriptor;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class Sc8C2Runtime {
    private Blocking event;
    private boolean entryLatched;
    private static final Line[] HIDDEN_OPENING = new Line[]{new Line("??", "C\u1ea7n ph\u1ea3i quy\u1ebft \u0111\u1ecbnh, l\u00fac n\u00e0y kh\u00f4ng th\u1ec3 l\u00e0m t\u1ed5n h\u1ea1i \u0111\u1ebfn nh\u1eefng ng\u01b0\u1eddi v\u00f4 t\u1ed9i!", -1, 0), new Line("???", "V\u00f4 t\u1ed9i sao? \u0110\u00e3 nhi\u1ec1u l\u1ea7n c\u1ea3n tr\u1edf k\u1ebf ho\u1ea1ch c\u1ee7a ch\u00fang ta.", -1, 0), new Line("Neil", "(Sophie. Nh\u01b0ng sao \u00e2m thanh n\u00e0y nghe c\u00f3 ph\u1ea7n ho\u1ea3ng h\u1ed1t...)", -1, 0), new Line("??", "K\u1ebf ho\u1ea1ch c\u1ee7a ng\u01b0\u1eddi \u0111\u00fang nh\u01b0 nh\u01b0 l\u1eddi ng\u01b0\u1eddi n\u00f3i ch\u1ee9? \u0110\u1ed3ng t\u00ecnh v\u1edbi \u00fd nguy\u1ec7n c\u1ee7a ch\u00fang ta?", -1, 0), new Line("???", "\u0110\u01b0\u01a1ng nhi\u00ean r\u1ed3i, con g\u00e1i c\u1ee7a ta, ha ha!", -1, 0), new Line("Neil", "Sophie!", -1, 0), new Line("Sophie", "Nha ...", -1, 0)};
    private static final Line[] SILIA_OPENING = new Line[]{new Line("Silia", "Con ng\u01b0\u1eddi l\u1ea1i d\u00e1m can thi\u1ec7p v\u00e0o cu\u1ed9c chi\u1ebfn c\u1ee7a c\u00e1c v\u1ecb th\u1ea7n sao?!", 2, 0), new Line("Neil", "Cu\u1ed9c chi\u1ebfn gi\u1eefa c\u00e1c v\u1ecb th\u1ea7n...", -1, 0), new Line("Sophie", "\u0110\u1ee7 r\u1ed3i, t\u1eeb khi Thi\u00ean \u0110\u1ecba chi s\u01a1 \u0111\u1ebfn nay, Thi\u00ean \u0110\u1ecba tranh \u0111\u1ea5u, nh\u00e2n lo\u1ea1i ch\u1ecbu nhi\u1ec1u tai \u01b0\u01a1ng. Ch\u00fang ta, Thi\u00ean \u0110\u1ecba v\u1ea1n v\u1eadt ng\u00e0n v\u1ea1n sinh linh tr\u1edf th\u00e0nh b\u00e0n c\u01a1 \u0111en tr\u1eafng trong tay c\u00e1c v\u1ecb th\u1ea7n. Sau n\u00e0y cu\u1ed9c chi\u1ebfn m\u1edbi ch\u1ea5m d\u1ee9t! H\u1eafc Long!", 1, 1), new Line("Silia", "Nh\u01b0 v\u1eady, n\u1ebfu ng\u01b0\u01a1i bi\u1ebfn m\u1ea5t, Thi\u00ean \u0110\u1ecba s\u1ebd ch\u1ec9 c\u00f2n nghe hi\u1ec7u tri\u1ec7u c\u1ee7a m\u1ed9t m\u00ecnh ta, t\u1eeb \u0111\u00e2y s\u1ebd kh\u00f4ng c\u00f2n ph\u00e2n tranh n\u1eefa.", 2, 0), new Line("Sophie", "\u0110\u00e2y m\u1edbi l\u00e0 m\u1ee5c \u0111\u00edch th\u1ef1c s\u1ef1 c\u1ee7a ng\u01b0\u01a1i ph\u1ea3i kh\u00f4ng? Ng\u01b0\u01a1i mu\u1ed1n tr\u1edf th\u00e0nh trung t\u00e2m quy\u1ec1n l\u1ef1c Thi\u00ean \u0110\u1ecba?", 1, 1), new Line("Silia", "Kh\u00f4ng sai! Thi\u00ean \u0110\u1ecba Chi V\u01b0\u01a1ng, kh\u00f4ng ta c\u00f2n ai x\u1ee9ng \u0111\u00e1ng?!", 2, 0)};
    private static final Line[] LIET_HOA_EXCHANGE = new Line[]{new Line("H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng", "\u00d4i, Ch\u1ee7 nh\u00e2n \u0111\u00e1ng m\u1ebfn.", -1, 0), new Line("Silia", "Li\u1ec7t H\u1ecfa, ng\u01b0\u01a1i c\u00f2n bi\u1ebft \u0111\u1ebfn ch\u1ee7 nh\u00e2n n\u00e0y sao?! M\u01b0\u1eddi s\u00e1u n\u0103m tr\u01b0\u1edbc, ng\u01b0\u01a1i \u0111\u01b0\u1ee3c h\u00f3a ki\u1ebfp th\u00e0nh B\u1ea1ch Long c\u0169ng nh\u1edd ta!", 2, 0), new Line("H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng", "\u0110\u00fang v\u1eady, ch\u00ednh l\u00e0 v\u00ec ng\u00e0i, ta m\u1edbi ch\u1ecbu c\u1ee9u n\u00e0ng. B\u1ea1ch Long \u0111\u1ea1i nh\u00e2n c\u00f9ng ng\u00e0i ch\u1eb3ng kh\u00e1c n\u00e0o l\u00e0 hai m\u1eb7t c\u1ee7a m\u1ed9t th\u1ef1c th\u1ec3 c\u00f9ng nhau c\u00e2n \u0111\u1ed1i v\u1ea1n v\u1eadt. Th\u00e2n th\u1ec3 c\u1ee7a ta tr\u1edf th\u00e0nh th\u1ee7 h\u1ed9 th\u00e1nh th\u00fa, mang tr\u00ean m\u00ecnh s\u1ee9 m\u1ea1ng b\u1ea3o v\u1ec7  s\u1ef1 an uy c\u1ee7a ng\u00e0i!", -1, 0), new Line("Silia", "Ng\u01b0\u01a1i mu\u1ed1n n\u00f3i \u0111\u1ebfn s\u1ef1 di\u1ec7t vong?", 2, 0), new Line("H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng", "\u0110\u00fang. M\u1ea5t \u0111i tr\u1eadt t\u1ef1, kh\u00ed huy\u1ebft c\u1ee7a ng\u00e0i s\u1ebd h\u1ed7n lo\u1ea1n m\u00e0 ti\u00eau t\u00e1n. B\u1ea1ch Long \u0111\u1ea1i nh\u00e2n c\u0169ng s\u1ebd theo \u0111\u00f3 m\u00e0 ti\u00eau vong.", -1, 0), new Line("Sophie", "Tranh \u0111\u1ea5u ng\u00e0n v\u1ea1n n\u0103m m\u1edbi hi\u1ec3u r\u00f5 nguy\u00ean nh\u00e2n c\u1ee7a s\u1ef1 th\u00f9 h\u1eadn l\u1ea1i kh\u00f4ng n\u1eb1m \u1edf s\u1ed1 m\u1ec7nh c\u1ee7a ch\u00fang ta, H\u1eafc Long!", 1, 1), new Line("Silia", "S\u1ed1 m\u1ec7nh n\u00e0o? S\u1ed1 m\u1ec7nh c\u1ee7a ta l\u00e0 do ta \u0111\u1ecbnh \u0111o\u1ea1t ch\u1ee9 kh\u00f4ng do ai c\u1ea3!!", 2, 0)};
    private static final Line[] SOPHIE_DECISION = new Line[]{new Line("Sophie", "Nh\u1ea5t \u0111\u1ecbnh ph\u1ea3i m\u1ed9t m\u1ea5t m\u1ed9t c\u00f2n hay sao ch\u1ee9?!", 1, 1), new Line("Neil", "Sophie, ta t\u1edbi gi\u00fap n\u00e0ng!", 0, 0), new Line("Sophie", "\u1eea!", 1, 1)};
    private static final Line[] GUARDIAN_CHALLENGE = new Line[]{new Line("Linh Quang L\u1ed9c", "Ta s\u1ebd kh\u00f4ng \u0111\u1ec3 cho ng\u01b0\u01a1i l\u00e0m \u1ea3nh h\u01b0\u1edfng H\u1eafc Long \u0111\u1ea1i nh\u00e2n.", -1, 0), new Line("Chi\u1ebfn Th\u1ea7n \u0110\u00e0", "Mu\u1ed1n gi\u00fap B\u1ea1ch Long h\u00e3y qua ta tr\u01b0\u1edbc.", -1, 0), new Line("T\u01b0\u01a1ng Qu\u00e2n Gi\u1ea3i", "Ch\u00fang ta l\u00e0 H\u1eafc Long th\u1ea7n th\u00fa, h\u00e1 l\u1ea1i \u0111\u1ec3 con ng\u01b0\u1eddi l\u00e0m c\u00e0n \u1edf n\u01a1i n\u00e0y!", -1, 0), new Line("H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng", "Con ng\u01b0\u1eddi, t\u1ea1i sao?", -1, 0), new Line("Neil", "Ta hi\u1ec3u, c\u00e1c v\u1ecb l\u00e0 4 v\u1ecb \u0110\u1ecba Gi\u1edbi Th\u1ea7n Th\u00fa, chuy\u1ec7n t\u01b0\u01a1ng lai kh\u00f4ng th\u1ec3 \u0111o\u00e1n tr\u01b0\u1edbc \u0111\u01b0\u1ee3c.", 0, 0), new Line("H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng", "Ng\u01b0\u01a1i n\u00f3i c\u00e1i g\u00ec?", -1, 0)};
    private static final Line[] HEAVENLY_GUARDIANS = new Line[]{new Line("L\u00f4i K\u1ef3 L\u00e2n", "\u0110\u00e1nh b\u1ea1i ch\u00fang c\u00f3 th\u1ec3 suy y\u1ebfu l\u1ef1c l\u01b0\u1ee3ng H\u1eafc Long.", -1, 0), new Line("Tinh V\u00e2n H\u1ea1c", "Ch\u00fang ta l\u00e0 th\u1ee7 h\u1ed9 tr\u00ean Thi\u00ean Gi\u1edbi c\u1ee7a B\u1ea1ch Long \u0111\u1ea1i nh\u00e2n.", -1, 0), new Line("Neil", "Ra v\u1eady! B\u1ed1n v\u1ecb \u0110\u1ecba Gi\u1edbi th\u1ea7n th\u00fa, \u0111\u1eafc t\u1ed9i!", 0, 0)};
    private static final Line[] AFTER_BATTLE = new Line[]{new Line("H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng", "L\u00e0m sao bi\u1ebft \u0111\u01b0\u1ee3c v\u1ecb th\u1ebf t\u01b0\u01a1ng lai c\u1ee7a ng\u01b0\u01a1i \u0111\u1ec3 ta c\u00f3 th\u1ec3 \u0111\u1ee9ng v\u1ec1 ph\u00eda ng\u01b0\u01a1i? R\u1ed1t c\u1ee5c ng\u01b0\u01a1i l\u00e0 ai?", -1, 0), new Line("Neil", "R\u1ed3i s\u1ebd bi\u1ebft, Li\u1ec7t H\u1ecfa. Th\u1eadt c\u00f3 l\u1ed7i.", -1, 0)};
    private static final Line[] G1 = new Line[]{new Line("Sophie", "Thi\u00ean \u0110\u1ecba chi s\u01a1, ng\u00e0n v\u1ea1n n\u0103m tr\u01b0\u1edbc, m\u1ed9t l\u00e0 B\u1ea1ch Long \u00f4n h\u00f2a r\u1ed9ng l\u01b0\u1ee3ng, c\u00f9ng H\u1eafc Long ch\u00ed t\u00ecnh ch\u00ed ngh\u0129a. H\u1eafc Long n\u00f3i, mu\u1ed1n s\u00e1ng t\u1ea1o m\u1ed9t th\u1ee9 ch\u1ee9a \u0111\u1ef1ng \u0111\u1ee7 hoan h\u1ec9 v\u00e0 ni\u1ec1m hy v\u1ecdng c\u1ee7a th\u1ebf gi\u1edbi. B\u1ea1ch Long n\u00f3i, th\u1ee9 \u0111\u00f3 c\u1ea7n ph\u1ea3i c\u00f3 sinh ly t\u1eed bi\u1ec7t.", -1, 0), new Line("Sophie", "V\u00ec th\u1ebf, b\u1ecdn h\u1ecd r\u1eddi \u0111\u1ebfn Nguy\u00ean Th\u1ee7y \u0110\u00edch Ng\u1ef1 Toa c\u00f9ng khai s\u00e1ng n\u00ean tr\u1eddi v\u00e0 \u0111\u1ea5t. Tr\u1eadt t\u1ef1 c\u00f9ng h\u1ed7n lo\u1ea1n t\u1ef1a nh\u01b0 Thi\u00ean \u0110\u1ecba b\u1ecb ng\u0103n b\u1edfi V\u1ea1n L\u00fd V\u00e2n.", -1, 0), new Line("Sophie", "Kh\u00f4ng bi\u1ebft v\u00ec sao tr\u1ea3i qua h\u00e0ng tr\u0103m n\u0103m, B\u1ea1ch Long \u00f4n h\u00f2a l\u1ea1i bi\u1ebfn th\u00e0nh l\u1ea1nh gi\u00e1 v\u00f4 t\u00ecnh nh\u01b0 b\u0103ng tuy\u1ebft, H\u1eafc Long ch\u00ed t\u00ecnh ch\u00ed ngh\u0129a d\u1ea7n d\u1ea7n b\u1ecb d\u1ee5c v\u1ecdng chi ph\u1ed1i.", -1, 0), new Line("Sophie", "B\u1ecdn h\u1ecd bi\u1ebfn th\u1ebf gi\u1edbi th\u00e0nh b\u00e0n c\u1edd, Thi\u00ean \u0110\u1ecba v\u1ea1n v\u1eadt th\u00e0nh qu\u00e2n c\u1edd, t\u1eebng ng\u00e0y \u0111i\u00ean cu\u1ed3ng b\u1edfi nh\u1eefng tr\u1eadn chi\u1ebfn t\u00e0n kh\u1ed1c. Cu\u1ed1i c\u00f9ng, H\u1eafc B\u1ea1ch Long r\u01a1i xu\u1ed1ng \u0110\u1ecba Gi\u1edbi.", -1, 0), new Line("Sophie", "N\u1ebfu kh\u00f4ng ph\u1ea3i b\u1ecb Li\u1ec7t H\u1ecfa mang \u0111\u1ebfn, n\u1ebfu kh\u00f4ng ph\u1ea3i b\u1ecb H\u1eafc Long l\u1ee3i d\u1ee5ng b\u1eaft \u0111i, B\u1ea1ch Long l\u00fac n\u00e0o c\u0169ng s\u1ee3 s\u1ec7t, c\u00f4ng t\u01b0 kh\u00f4ng r\u1ea1ch r\u00f2i.", -1, 0), new Line("Sophie", "H\u1eafn \u0111\u00f3ng vai ph\u1ee5 th\u00e2n, l\u1eeba g\u1ea1t ta l\u00e0 con g\u00e1i h\u1eafn.Lo cho ta \u0111\u1ea7y \u0111\u1ee7 nh\u01b0ng k\u1ef3 th\u1ef1c ch\u01b0a t\u1eebng d\u00e0nh t\u00ecnh th\u00e2n n\u00e0o cho ta.", -1, 0)};
    private static final Line[] G2 = new Line[]{new Line("Sophie", "Nh\u01b0ng l\u00e0 Yafei, th\u1eadt s\u1ef1 n\u00e0ng ta r\u1ea5t y\u00eau ph\u1ee5 th\u00e2n m\u00ecnh!", 1, 0)};
    private static final Line[] AIRSHIP_G3 = new Line[]{new Line("Sophie", "Con \u0111\u00e3 ngh\u0129 t\u00ecnh th\u00e2n l\u00e0 th\u1ee9 k\u1ef3 di\u1ec7u...", 1, 0), new Line("Silia", "Kh\u00f4ng c\u1ea7n ph\u1ea3i ngh\u0129 nhi\u1ec1u b\u1edfi ta ch\u1eb3ng ph\u1ea3i l\u00e0 ph\u1ee5 th\u00e2n c\u1ee7a con sao?", 2, 0), new Line("Sophie", "Con bi\u1ebft, nh\u01b0ng l\u00e0 Yafei ...", 1, 0)};

    Sc8C2Runtime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        if (this.event != null) {
            return true;
        }
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 8 && n2 == 6 || n == 0 && n2 == 0 && Sc8C2Runtime.complete(scene, 8, 6, 0) && !Sc8C2Runtime.complete(scene, 0, 0, 2) || n == 11 && n2 == 2 && Sc8C2Runtime.complete(scene, 8, 6, 1) && !Sc8C2Runtime.complete(scene, 11, 2, 3);
    }

    boolean blocksPanelForAtomicEvent() {
        return this.event != null;
    }

    static boolean tryEnterAncientTemple(VqsvGameRuntime.Scene scene) {
        return scene.trySourceTransition(8, 0, 8, 6, 0);
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.owns(scene)) {
            throw new IllegalStateException("SC8-C2 owner outside finale continuation");
        }
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (this.event == null && n == 0 && n2 == 0) {
            this.start(scene, new Scene0G2(this));
        } else if (this.event == null && n == 11 && n2 == 2) {
            this.start(scene, new AirshipG3(this));
        }
        if (n != 8 || n2 != 6) {
            if (this.event != null && this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        if (!this.entryLatched) {
            this.entryLatched = true;
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            NguyenMocRoutePresentationPolicy.applyActorPresentation(scene);
            NguyenMocRoutePresentationPolicy.enterWorld(scene, "runtime-start-sc8-c2");
            Sc8C2Runtime.reconcileActors(scene);
            scene.session.story.trace().add("PORTED source SC8-C2 ancient temple owner active [8,6]");
        }
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
                Sc8C2Runtime.reconcileActors(scene);
            }
            return false;
        }
        if (scene.trySourceTransition(0, 2, 8, 5, 8)) {
            return false;
        }
        if (!Sc8C2Runtime.complete(scene, 8, 6, 0)) {
            boolean bl = scene.playerIntersectsSourceRect(222, 273, 112, 16);
            if (!bl) {
                this.entryLatched = false;
            }
            if (bl) {
                this.start(scene, new FinaleG0(this));
                return false;
            }
        }
        if (Sc8C2Runtime.complete(scene, 0, 0, 2) && !Sc8C2Runtime.complete(scene, 8, 6, 1)) {
            this.start(scene, new SophieG1(this));
            return false;
        }
        if (Sc8C2Runtime.complete(scene, 11, 2, 3) && !Sc8C2Runtime.complete(scene, 8, 6, 2)) {
            this.start(scene, new SophieG2(this));
            return false;
        }
        scene.consumeActorActivation();
        scene.tickFreeWorldPlayerWithoutEncounters();
        return scene.trySourceTransition(0, 2, 8, 5, 8);
    }

    private void start(VqsvGameRuntime.Scene scene, Blocking blocking) {
        scene.stopPlayerForSourceEvent();
        scene.consumeActorActivation();
        this.event = blocking;
    }

    private static boolean complete(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        return scene.session.story.eventState.sourceEventStateComplete(n, n2, n3);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, String string) {
        Sc8C2Runtime.finish(scene, 8, 6, n, string);
    }

    private static void finish(VqsvGameRuntime.Scene scene, int n, int n2, int n3, String string) {
        scene.session.story.eventState.op14CompleteEvent(n, n2, n3);
        scene.session.story.trace().add("PORTED source SC8-C2 [" + n + "," + n2 + "," + n3 + "] op14 " + string);
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n >= 0 && n < scene.actors.length ? scene.actors[n] : null;
    }

    private static void showActor(VqsvGameRuntime.Scene scene, int n, int n2) {
        Actor actor = Sc8C2Runtime.actor(scene, n);
        if (actor == null) {
            return;
        }
        actor.visible = true;
        actor.direction = n2;
        if (actor.variant == 1 || actor.variant == 18) {
            actor.applyMode(0);
        }
    }

    private static void hideActor(VqsvGameRuntime.Scene scene, int n) {
        Actor actor = Sc8C2Runtime.actor(scene, n);
        if (actor != null) {
            actor.visible = false;
        }
    }

    private static void hidePlayer(VqsvGameRuntime.Scene scene) {
        scene.player.visible = false;
    }

    private static void show(VqsvGameRuntime.Scene scene, Line line) {
        scene.text = TextBox.dialog(scene.font, line.speaker, line.text, line.side, line.portrait);
    }

    private static void showTip(VqsvGameRuntime.Scene scene, String string) {
        scene.text = TextBox.taskTip(string);
    }

    private static void reconcileActors(VqsvGameRuntime.Scene scene) {
        if (!Sc8C2Runtime.complete(scene, 8, 6, 0)) {
            for (int i = 17; i <= 28; ++i) {
                Sc8C2Runtime.hideActor(scene, i);
            }
        }
    }

    private static Path sourceBlankPath() {
        return new Path(new int[]{0, 1}, new int[][]{{257, 262, 249}, {125, 120, 133}}, new int[][]{{193, 188, 195}, {248, 253, 247}});
    }

    private static void enterScene0Continuation(VqsvGameRuntime.Scene scene) {
        scene.markWorldTransition(0, 0, 0);
        scene.loadBlankWorldRoom(0, 0, 190, 160);
        scene.player.visible = false;
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.session.story.trace().add("PORTED source SC8-C2 atomic opcode6 target=[0,0,0] blank tableau");
    }

    private static void transferContinuation(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5, int n6, boolean bl) {
        scene.prepareTransition(n4, n5, 240, 320, n6);
        scene.markWorldTransition(n, n2, n3);
        scene.loadWorldRoom(n, n2, n4, n5);
        scene.setPlayerPositionApprox(n4, n5);
        scene.player.direction = n6;
        scene.player.applyMode(0);
        scene.player.visible = bl;
        if (!bl) {
            scene.worldUi.visible = false;
            scene.worldUi.clearRoomTitle();
        }
        scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
        scene.session.story.trace().add("PORTED source SC8-C2 atomic opcode22/opcode6 target=[" + n + "," + n2 + "," + n3 + "]");
    }

    private final class Scene0G2
    implements Blocking {
        private int phase;
        private Blocking wait;
        final /* synthetic */ Sc8C2Runtime this$0;

        private Scene0G2(Sc8C2Runtime sc8C2Runtime) {
            Sc8C2Runtime sc8C2Runtime2 = sc8C2Runtime;
            Objects.requireNonNull(sc8C2Runtime2);
            this.this$0 = sc8C2Runtime2;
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
                    Sc8C2Runtime.hidePlayer(scene);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("SC8-C2 0:0:g2 record2 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 2: {
                    VqsvSceneScriptSupport.setActive(scene, new int[]{1, 0}, new int[]{1, 3});
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = new Move(new int[]{0, 1}, new int[]{-26, 23}, new int[]{0, 0}, new int[]{5, 5}, new int[]{0, 0});
                    return false;
                }
                case 4: {
                    this.wait = new Move(new int[]{0, 1}, new int[]{0, 0}, new int[]{3, -3}, new int[]{0, 0}, new int[]{20, 20});
                    return false;
                }
                case 5: {
                    this.wait = new Move(new int[]{0, 1}, new int[]{0, 0}, new int[]{-3, 3}, new int[]{0, 0}, new int[]{10, 10});
                    return false;
                }
                case 6: {
                    this.wait = Sc8C2Runtime.sourceBlankPath();
                    return false;
                }
                case 7: {
                    this.wait = scene.op9SourceEffect("SC8-C2 0:0:g2 record8 flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 8: {
                    VqsvSceneScriptSupport.setActive(scene, new int[]{18, 19, 20, 21, 22, 23, 24, 25}, new int[]{1, 3, 1, 3, 1, 1, 1, 1});
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 10: {
                    VqsvSceneScriptSupport.hide(scene, new int[]{18, 19, 20, 21, 22, 23, 24, 25});
                    ++this.phase;
                    return false;
                }
                case 11: {
                    this.wait = Sc8C2Runtime.sourceBlankPath();
                    return false;
                }
                case 12: {
                    this.wait = scene.op9SourceEffect("SC8-C2 0:0:g2 record13 flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 13: {
                    VqsvSceneScriptSupport.setActive(scene, new int[]{26, 27, 28, 29, 30}, new int[]{1, 1, 1, 1, 1});
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 15: {
                    VqsvSceneScriptSupport.hide(scene, new int[]{26, 27, 28, 29, 30});
                    ++this.phase;
                    return false;
                }
                case 16: {
                    this.wait = Sc8C2Runtime.sourceBlankPath();
                    return false;
                }
                case 17: {
                    this.wait = scene.op9SourceEffect("SC8-C2 0:0:g2 record18 flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 18: {
                    VqsvSceneScriptSupport.setActive(scene, new int[]{31, 34}, new int[]{1, 1});
                    ++this.phase;
                    return false;
                }
                case 19: {
                    VqsvSceneScriptSupport.setActive(scene, new int[]{32, 33, 35, 36, 37, 38}, new int[]{1, 1, 1, 1, 1, 1});
                    ++this.phase;
                    return false;
                }
                case 20: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 21: {
                    VqsvSceneScriptSupport.hide(scene, new int[]{31, 32, 33, 34, 35, 36, 37, 38});
                    ++this.phase;
                    return false;
                }
                case 22: {
                    scene.op25SetGameFlag(1);
                    ++this.phase;
                    return false;
                }
                case 23: {
                    this.wait = scene.op9SourceEffect("SC8-C2 0:0:g2 record24 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 24: {
                    Sc8C2Runtime.transferContinuation(scene, 8, 6, 23, 272, 117, 0, false);
                    ++this.phase;
                    return false;
                }
            }
            Sc8C2Runtime.finish(scene, 0, 0, 2, "four-force tableau -> opcode6 [8,6,23,0]");
            this.this$0.event = new SophieG1(this.this$0);
            return false;
        }
    }

    private final class AirshipG3
    implements Blocking {
        private int phase;
        private Blocking wait;
        final /* synthetic */ Sc8C2Runtime this$0;

        private AirshipG3(Sc8C2Runtime sc8C2Runtime) {
            Sc8C2Runtime sc8C2Runtime2 = sc8C2Runtime;
            Objects.requireNonNull(sc8C2Runtime2);
            this.this$0 = sc8C2Runtime2;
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
                    Sc8C2Runtime.hidePlayer(scene);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    VqsvSceneScriptSupport.setActive(scene, new int[]{10, 11}, new int[]{0, 2});
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("SC8-C2 11:2:g3 record3 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    this.wait = new Lines(AIRSHIP_G3);
                    return false;
                }
                case 4: {
                    this.wait = scene.op9SourceEffect("SC8-C2 11:2:g3 record7 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 5: {
                    scene.session.story.trace().add("PORTED source SC8-C2 11:2:g3 op33 mode3 renderer refresh");
                    ++this.phase;
                    return false;
                }
                case 6: {
                    Sc8C2Runtime.transferContinuation(scene, 8, 6, 23, 277, 186, 0, false);
                    ++this.phase;
                    return false;
                }
            }
            Sc8C2Runtime.finish(scene, 11, 2, 3, "Sophie/Silia airship memory -> opcode6 [8,6,23,0]");
            this.this$0.event = new SophieG2(this.this$0);
            return false;
        }
    }

    private final class FinaleG0
    implements Blocking {
        private int phase;
        private Blocking wait;
        private BattleRuntimeAdapter battle;
        final /* synthetic */ Sc8C2Runtime this$0;

        private FinaleG0(Sc8C2Runtime sc8C2Runtime) {
            Sc8C2Runtime sc8C2Runtime2 = sc8C2Runtime;
            Objects.requireNonNull(sc8C2Runtime2);
            this.this$0 = sc8C2Runtime2;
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
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g0 record1 fade-out", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 1: {
                    scene.setPlayerPositionApprox(272, 255);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = new PlayerAction(0, 2);
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g0 record4 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 4: {
                    Sc8C2Runtime.showActor(scene, 17, 0);
                    ++this.phase;
                    return false;
                }
                case 5: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 6: {
                    Sc8C2Runtime.showActor(scene, 18, 0);
                    ++this.phase;
                    return false;
                }
                case 7: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 8: {
                    Sc8C2Runtime.hideActor(scene, 17);
                    Sc8C2Runtime.hideActor(scene, 18);
                    ++this.phase;
                    return false;
                }
                case 9: {
                    this.wait = new Lines(HIDDEN_OPENING);
                    return false;
                }
                case 10: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g0 record17 divine flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 11: {
                    Sc8C2Runtime.showActor(scene, 19, 1);
                    ++this.phase;
                    return false;
                }
                case 12: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 13: {
                    Sc8C2Runtime.showActor(scene, 20, 3);
                    ++this.phase;
                    return false;
                }
                case 14: {
                    this.wait = scene.op10PlayerTimedAction(2, 4, 16);
                    return false;
                }
                case 15: {
                    this.wait = new PlayerAction(0, 1);
                    return false;
                }
                case 16: {
                    this.wait = new Lines(SILIA_OPENING);
                    return false;
                }
                case 17: {
                    Sc8C2Runtime.showActor(scene, 23, 2);
                    ++this.phase;
                    return false;
                }
                case 18: {
                    this.wait = new Lines(LIET_HOA_EXCHANGE);
                    return false;
                }
                case 19: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g0 record37 divine flash", 10, 1, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 20: {
                    Sc8C2Runtime.hideActor(scene, 20);
                    ++this.phase;
                    return false;
                }
                case 21: {
                    Sc8C2Runtime.showActor(scene, 21, 3);
                    ++this.phase;
                    return false;
                }
                case 22: {
                    this.wait = new Lines(SOPHIE_DECISION);
                    return false;
                }
                case 23: {
                    Sc8C2Runtime.hideActor(scene, 19);
                    ++this.phase;
                    return false;
                }
                case 24: {
                    Sc8C2Runtime.hidePlayer(scene);
                    ++this.phase;
                    return false;
                }
                case 25: {
                    Sc8C2Runtime.hideActor(scene, 23);
                    ++this.phase;
                    return false;
                }
                case 26: {
                    Sc8C2Runtime.showActor(scene, 22, 1);
                    ++this.phase;
                    return false;
                }
                case 27: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 28: {
                    this.wait = new Move(new int[]{21, 22}, new int[]{0, 0}, new int[]{-4, -4}, new int[]{0, 0}, new int[]{20, 20});
                    return false;
                }
                case 29: {
                    Sc8C2Runtime.hideActor(scene, 21);
                    Sc8C2Runtime.hideActor(scene, 22);
                    ++this.phase;
                    return false;
                }
                case 30: {
                    for (int i = 24; i <= 28; ++i) {
                        Sc8C2Runtime.showActor(scene, i, 0);
                    }
                    ++this.phase;
                    return false;
                }
                case 31: {
                    this.wait = new Lines(new Line[]{new Line("Neil", "C\u00e1i n\u00e0y!", -1, 0)});
                    return false;
                }
                case 32: {
                    scene.op5ActorEffect(1, 28, 7, 0, 0);
                    ++this.phase;
                    return false;
                }
                case 33: {
                    this.wait = new ActionSet(new int[]{28}, new int[]{0}, new int[]{1});
                    return false;
                }
                case 34: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 35: {
                    this.wait = new ActionSet(new int[]{28}, new int[]{0}, new int[]{2});
                    return false;
                }
                case 36: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 37: {
                    this.wait = new ActionSet(new int[]{28}, new int[]{0}, new int[]{3});
                    return false;
                }
                case 38: {
                    this.wait = new Delay(5);
                    return false;
                }
                case 39: {
                    this.wait = new ActionSet(new int[]{28}, new int[]{0}, new int[]{0});
                    return false;
                }
                case 40: {
                    this.wait = new Lines(GUARDIAN_CHALLENGE);
                    return false;
                }
                case 41: {
                    Sc8C2Runtime.showTip(scene, "Thanh \u00e2m th\u00e1nh th\u00fa Thi\u00ean Gi\u1edbi truy\u1ec1n \u0111\u1ebfn t\u1eadn tr\u1eddi xanh.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 42: {
                    this.wait = new Lines(HEAVENLY_GUARDIANS);
                    return false;
                }
                case 43: {
                    if (this.battle == null) {
                        VqsvBattleEventDescriptor vqsvBattleEventDescriptor = VqsvBattleEventDescriptor.SCENE8_ROOM6_GROUP0_GUARDIANS;
                        BattleRequest battleRequest = vqsvBattleEventDescriptor.request(scene, 0);
                        NguyenMocRoutePresentationPolicy.enterBattle(scene, "sc8-c2-four-guardian");
                        this.battle = new BattleEntryTransitionThenRuntime(VqsvBattleRuntimeFactory.create(battleRequest), 6, battleRequest.mode().backgroundMode);
                    }
                    if (!this.battle.tick(scene)) {
                        return false;
                    }
                    this.battle = null;
                    NguyenMocRoutePresentationPolicy.resumeWorld(scene, "sc8-c2-four-guardian");
                    VqsvBattleEventDescriptor.SCENE8_ROOM6_GROUP0_GUARDIANS.consumeOp47(scene);
                    ++this.phase;
                    return false;
                }
                case 44: {
                    this.wait = new Lines(AFTER_BATTLE);
                    return false;
                }
                case 45: {
                    Sc8C2Runtime.showTip(scene, "L\u1ef1c l\u01b0\u1ee3ng H\u1eafc Long b\u1ecb suy y\u1ebfu!");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 46: {
                    scene.op25SetGameFlag(0);
                    ++this.phase;
                    return false;
                }
                case 47: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g0 record78 continuation fade", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 48: {
                    scene.prepareTransition(190, 160, 240, 320, 0);
                    scene.session.story.trace().add("PORTED source SC8-C2 8:6:g0 op22 [1,0,190,160,240,320]");
                    ++this.phase;
                    return false;
                }
                case 49: {
                    Sc8C2Runtime.enterScene0Continuation(scene);
                    ++this.phase;
                    return false;
                }
            }
            Sc8C2Runtime.finish(scene, 0, "four guardian finale -> opcode6 [0,0,0,0]");
            this.this$0.event = new Scene0G2(this.this$0);
            return false;
        }
    }

    private final class SophieG1
    implements Blocking {
        private int phase;
        private Blocking wait;
        final /* synthetic */ Sc8C2Runtime this$0;

        private SophieG1(Sc8C2Runtime sc8C2Runtime) {
            Sc8C2Runtime sc8C2Runtime2 = sc8C2Runtime;
            Objects.requireNonNull(sc8C2Runtime2);
            this.this$0 = sc8C2Runtime2;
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
                    Sc8C2Runtime.hidePlayer(scene);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    Sc8C2Runtime.showActor(scene, 19, 1);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    Sc8C2Runtime.hideActor(scene, 21);
                    Sc8C2Runtime.hideActor(scene, 22);
                    ++this.phase;
                    return false;
                }
                case 3: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g1 record4 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 4: {
                    Sc8C2Runtime.showTip(scene, "Sophie n\u00e2ng H\u1eafc B\u1ea3o Ch\u00e2u th\u1ea3 m\u1ea1nh xu\u1ed1ng \u0111\u1ea5t.");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 5: {
                    this.wait = new Lines(G1, 0, 5);
                    return false;
                }
                case 6: {
                    this.wait = new Delay(15);
                    return false;
                }
                case 7: {
                    this.wait = new Lines(G1, 5, 6);
                    return false;
                }
                case 8: {
                    Sc8C2Runtime.showTip(scene, "L\u00fac \u0111\u00f3, b\u00ean trong Phi Kh\u00f4ng \u0110\u0129nh...");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 9: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g1 record14 cutaway fade", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 10: {
                    scene.session.story.trace().add("PORTED source SC8-C2 8:6:g1 op33 mode2 renderer refresh");
                    ++this.phase;
                    return false;
                }
                case 11: {
                    Sc8C2Runtime.transferContinuation(scene, 11, 2, 11, 116, 133, 2, false);
                    ++this.phase;
                    return false;
                }
            }
            Sc8C2Runtime.finish(scene, 1, "Sophie account -> opcode6 [11,2,11,0]");
            this.this$0.event = new AirshipG3(this.this$0);
            return false;
        }
    }

    private final class SophieG2
    implements Blocking {
        private int phase;
        private Blocking wait;

        private SophieG2(Sc8C2Runtime sc8C2Runtime) {
            Objects.requireNonNull(sc8C2Runtime);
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
                    Sc8C2Runtime.hidePlayer(scene);
                    ++this.phase;
                    return false;
                }
                case 1: {
                    Sc8C2Runtime.showActor(scene, 19, 1);
                    ++this.phase;
                    return false;
                }
                case 2: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g2 record3 fade-in", 1, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 3: {
                    this.wait = new Lines(G2);
                    return false;
                }
                case 4: {
                    scene.text = TextBox.openBox("#FFFFFF Sophie \u0111\u00e3 quay tr\u1edf v\u1ec1 Thi\u00ean Gi\u1edbi. Ta ch\u01b0a th\u1ec3 quay tr\u1edf l\u1ea1i nh\u00e2n gian. \u0110\u1ed9t nhi\u00ean ta nh\u1edb t\u1edbi l\u1eddi n\u00f3i c\u1ee7a n\u00e0ng khi x\u01b0a, khi nh\u00ecn th\u1ea5y c\u00e1i tr\u1ee9ng \u0111\u00f3, ch\u1eb3ng kh\u00e1c n\u00e0o th\u1ea5y n\u00e0ng...");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 5: {
                    this.wait = scene.op9SourceEffect("SC8-C2 8:6:g2 record6 return fade", 2, 0, 0, 0, 0, 0);
                    if (this.wait == null) {
                        ++this.phase;
                    }
                    return false;
                }
                case 6: {
                    scene.session.story.eventState.op77RetireEvent(7, 2, 2);
                    scene.session.story.trace().add("PORTED source SC8-C2 8:6:g2 op77 retire [7,2,2]");
                    ++this.phase;
                    return false;
                }
                case 7: {
                    Sc8C2Runtime.transferContinuation(scene, 7, 2, 60, 255, 224, 1, true);
                    ++this.phase;
                    return false;
                }
            }
            Sc8C2Runtime.finish(scene, 2, "Sophie return -> opcode6 [7,2,60,0]");
            scene.session.runtime.activity = new Scene2Room1FreeWorld();
            return true;
        }
    }

    private static final class Line {
        final String speaker;
        final String text;
        final int side;
        final int portrait;

        Line(String string, String string2, int n, int n2) {
            this.speaker = string;
            this.text = string2;
            this.side = n;
            this.portrait = n2;
        }
    }

    private static final class PlayerAction
    implements Blocking {
        private final int mode;
        private final int direction;
        private boolean started;
        private int waited;

        PlayerAction(int n, int n2) {
            this.mode = n;
            this.direction = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.started) {
                this.started = true;
                scene.player.visible = true;
                scene.player.direction = this.direction;
                scene.player.applyMode(this.mode);
                return false;
            }
            ++this.waited;
            if (!scene.player.consumeCycleComplete() && this.waited <= 45) {
                return false;
            }
            scene.player.applyMode(0);
            return true;
        }
    }

    private static final class Lines
    implements Blocking {
        private final Line[] lines;
        private final int end;
        private int index;
        private Blocking wait;

        Lines(Line[] lineArray) {
            this(lineArray, 0, lineArray.length);
        }

        Lines(Line[] lineArray, int n, int n2) {
            this.lines = lineArray;
            this.index = n;
            this.end = n2;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                ++this.index;
                return false;
            }
            if (this.index >= this.end) {
                return true;
            }
            Sc8C2Runtime.show(scene, this.lines[this.index]);
            this.wait = VqsvSceneScriptSupport.waitForText();
            return false;
        }
    }
}

