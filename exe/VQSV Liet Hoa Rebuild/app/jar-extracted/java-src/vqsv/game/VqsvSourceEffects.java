/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.TempSprite;
import vqsv.game.VqsvGameRuntime;
import vqsv.pet.PetState;
import vqsv.source.PetSourceAdapter;

final class VqsvSourceEffects {
    private VqsvSourceEffects() {
    }

    static void op5ActorEffect(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5) {
        if (n == 0) {
            short[] sArray = scene.player.collisionMask();
            int n6 = sArray != null && sArray.length > 3 ? Math.max(0, sArray[3]) : 0;
            scene.tempSprites.add(new TempSprite(-1, n3, 120, (short)(-n6)));
        } else if (n == 1 && (n4 != 0 || n5 != 0)) {
            scene.tempSprites.add(new TempSprite(n4, n5, n3, 120));
        } else {
            scene.tempSprites.add(new TempSprite(n2, n3, 120, 0));
        }
        scene.session.story.trace().add("PORTED source op5 sprite259 effect mode=" + n + " actor=" + n2 + " anim=" + n3 + " xy=[" + n4 + "," + n5 + "]");
    }

    static void op39RefreshPets(VqsvGameRuntime.Scene scene) {
        for (PetState petState : scene.session.pets.roster) {
            PetSourceAdapter.reviveFull(petState);
            ++scene.session.pets.refreshOperations;
        }
        scene.session.story.trace().add("PORTED/PARTIAL op39 game.c case39 -> game.g.z[i].I() refresh HP=max and skill PP=max count=" + scene.session.pets.roster.size() + " refreshOps=" + scene.session.pets.refreshOperations + " pending full game.b.c() visual/runtime side effects");
    }

    static Blocking op24ViewportShake(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        scene.effect.startShake(n, n2, n3);
        scene.session.story.trace().add("PORTED source op24 viewport shake mode=" + n + " pattern=" + n2 + " values=[-5,10,-5] repeats=" + n3);
        return scene.effect::doneShake;
    }

    static void op25SetGameFlag(VqsvGameRuntime.Scene scene, int n) {
        scene.session.progression.gameCf = n == 0;
        scene.session.story.trace().add("PORTED op25 game.c.f=" + scene.session.progression.gameCf + " arg0=" + n);
    }

    static Blocking op9SourceEffect(VqsvGameRuntime.Scene scene, String string, int ... nArray) {
        int n = nArray.length > 0 ? nArray[0] : -1;
        switch (n) {
            case 1: 
            case 2: {
                int n2 = VqsvSourceEffects.sourceEffectColor(nArray);
                scene.effect.startFade(n, n2);
                scene.session.story.trace().add("PORTED source " + string + " op9 " + Arrays.toString(nArray) + " -> b.a().c(color,id) fade id=" + n + " color=0x" + String.format("%06X", n2 & 0xFFFFFF));
                return scene.effect::doneOverlay;
            }
            case 10: {
                scene.effect.startFlash(VqsvSourceEffects.argOrZero(nArray, 1), VqsvSourceEffects.argOrZero(nArray, 2));
                scene.session.story.trace().add("PORTED source " + string + " op9 " + Arrays.toString(nArray) + " -> b.a().c(0,10), b.a().d(limit,mode) flash path");
                return scene.effect::doneOverlay;
            }
            case 12: 
            case 13: {
                scene.effect.startBars(n, Math.max(1, VqsvSourceEffects.argOrZero(nArray, 1)), Math.max(1, VqsvSourceEffects.argOrZero(nArray, 2)), Math.max(1, VqsvSourceEffects.argOrZero(nArray, 3)), Math.max(0, VqsvSourceEffects.argOrZero(nArray, 4)), Math.max(0, VqsvSourceEffects.argOrZero(nArray, 5)));
                scene.session.story.trace().add("PORTED/APPROX " + string + " op9 " + Arrays.toString(nArray) + " -> b.a().a bar transition path");
                return scene.effect::doneBars;
            }
            case 16: {
                if (VqsvSourceEffects.argOrZero(nArray, 1) == 0) {
                    scene.effect.startParticles(Math.max(1, VqsvSourceEffects.argOrZero(nArray, 2)) * 10);
                } else if (VqsvSourceEffects.argOrZero(nArray, 1) == 1 || VqsvSourceEffects.argOrZero(nArray, 1) == 2) {
                    scene.effect.startFireParticles(Math.max(1, VqsvSourceEffects.argOrZero(nArray, 2)) * 10);
                } else {
                    scene.effect.stopParticles();
                }
                scene.session.story.trace().add("PORTED/APPROX " + string + " op9 " + Arrays.toString(nArray) + " -> source particle texture family");
                return null;
            }
            case 14: 
            case 15: 
            case 17: {
                scene.session.story.trace().add("PENDING " + string + " op9 " + Arrays.toString(nArray) + " source id handled by b.a() actor/texture path; not used as full renderer yet");
                return null;
            }
            case 19: 
            case 20: {
                int n3 = VqsvSourceEffects.sourceEffectColor(nArray);
                scene.effect.startPixelTransition(n, n3);
                scene.session.story.trace().add("PORTED source " + string + " op9 " + Arrays.toString(nArray) + " -> pixel transition id=" + n + " color=0x" + String.format("%06X", n3 & 0xFFFFFF));
                return scene.effect::doneOverlay;
            }
        }
        scene.session.story.trace().add("UNKNOWN " + string + " op9 " + Arrays.toString(nArray) + " unsupported source effect id");
        return null;
    }

    static void op67SetBattleActor(VqsvGameRuntime.Scene scene, int n) {
        scene.session.world.worldEventActor = n;
        scene.session.world.battleEventActor = n;
        scene.session.story.trace().add("PORTED room0 group6 op67 game.k.v=" + n);
    }

    static void op56ActorVisibility(VqsvGameRuntime.Scene scene, int n, int[] nArray, int[] nArray2) {
        for (int i = 0; i < nArray.length; ++i) {
            int n2 = nArray[i];
            if (n2 < 0 || n2 >= scene.actors.length || scene.actors[n2] == null) continue;
            Actor actor = scene.actors[n2];
            if (n == 0) {
                actor.visible = true;
                actor.direction = nArray2[Math.min(i, nArray2.length - 1)];
                actor.applyMode(0);
                continue;
            }
            if (n != 1) continue;
            actor.visible = false;
            actor.applyMode(0);
        }
        scene.session.story.trace().add("PORTED source op56 mode=" + n + " ids=" + Arrays.toString(nArray) + " states=" + Arrays.toString(nArray2));
    }

    private static int argOrZero(int[] nArray, int n) {
        return n >= 0 && n < nArray.length ? nArray[n] : 0;
    }

    private static int sourceEffectColor(int[] nArray) {
        int n = VqsvSourceEffects.argOrZero(nArray, 2) & 0xFF;
        int n2 = VqsvSourceEffects.argOrZero(nArray, 3) & 0xFF;
        int n3 = VqsvSourceEffects.argOrZero(nArray, 4) & 0xFF;
        return n << 16 | n2 << 8 | n3;
    }
}

