/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.image.BufferedImage;
import vqsv.audio.VqsvMusicPlayer;
import vqsv.core.GameConfig;
import vqsv.game.Actor;
import vqsv.game.VqsvGameRuntime;
import vqsv.resource.AssetPaths;
import vqsv.resource.ImageLoader;

final class NguyenMocRoutePresentationPolicy {
    private static final Color DEFAULT_BACK_PIC = new Color(2996676);
    private static final Color ROOM3_BACK_PIC = new Color(42158);
    private static final AssetPaths ASSETS = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
    private static final ImageLoader IMAGES = new ImageLoader(ASSETS);

    private NguyenMocRoutePresentationPolicy() {
    }

    static boolean owns(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        return n == 2 && n2 == 7 || n == 3 && n2 >= 0 && n2 <= 7 || n == 4 && n2 >= 0 && n2 <= 12 || n == 5 && n2 >= 0 && n2 <= 6 || n == 7 && n2 >= 0 && n2 <= 12 || n == 8 && n2 >= 0 && n2 <= 6 || n == 9 && (n2 >= 1 && n2 <= 5 || n2 == 7) || n == 10 && (n2 >= 1 && n2 <= 8 || n2 == 0 || n2 == 13 || n2 == 14) || n == 11 && (n2 >= 0 && n2 <= 3 || n2 == 12 || n2 == 13 || n2 >= 16 && n2 <= 28);
    }

    static boolean ownsMine(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 2 && scene.session.world.currentRoomIndex == 7;
    }

    static Color background(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 8 && scene.session.world.currentRoomIndex >= 0 && scene.session.world.currentRoomIndex <= 6) {
            return null;
        }
        if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 14) {
            return null;
        }
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex >= 3 && scene.session.world.currentRoomIndex <= 7 || scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 13) {
            return ROOM3_BACK_PIC;
        }
        if (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 0) {
            return ROOM3_BACK_PIC;
        }
        return NguyenMocRoutePresentationPolicy.owns(scene) ? DEFAULT_BACK_PIC : null;
    }

    static BufferedImage backgroundImage(VqsvGameRuntime.Scene scene) {
        if (scene.session.world.currentSceneId == 7 && scene.session.world.currentRoomIndex >= 0 && scene.session.world.currentRoomIndex <= 12 || scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex >= 1 && scene.session.world.currentRoomIndex <= 7) {
            return IMAGES.loadDecodedImage(19);
        }
        return scene.session.world.currentSceneId == 5 && (scene.session.world.currentRoomIndex == 0 || scene.session.world.currentRoomIndex >= 2 && scene.session.world.currentRoomIndex <= 5) ? IMAGES.loadDecodedImage(20) : null;
    }

    static void applyActorPresentation(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        if (!(n == 3 && n2 >= 0 && n2 <= 7 || n == 4 && n2 >= 0 && n2 <= 12 || n == 5 && n2 >= 0 && n2 <= 6 || n == 7 && n2 >= 0 && n2 <= 12 || n == 8 && n2 >= 0 && n2 <= 6 || n == 9 && (n2 >= 1 && n2 <= 5 || n2 == 7) || n == 10 && (n2 >= 1 && n2 <= 8 || n2 == 0 || n2 == 13 || n2 == 14) || n == 11 && (n2 >= 0 && n2 <= 3 || n2 == 12 || n2 == 13 || n2 >= 16 && n2 <= 28))) {
            return;
        }
        int n3 = 0;
        for (Actor actor : scene.actors) {
            if (actor == null || !actor.visible || actor.sourceKind != 0 || actor.variant != 0) continue;
            actor.setSourceRenderOrientation(0);
            ++n3;
        }
        scene.session.story.trace().add("PORTED source scene=" + n + " room=" + scene.session.world.currentRoomIndex + " kind0/behavior0 static orientation0 actors=" + n3);
    }

    static void enterWorld(VqsvGameRuntime.Scene scene, String string) {
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 3 && !scene.session.story.eventState.sourceEventStateComplete(3, 3, 0)) {
            scene.session.story.trace().add("PORTED source media scene=3 room=3 suppress base track3 while conditional group0 is incomplete reason=" + string);
            return;
        }
        String string2 = NguyenMocRoutePresentationPolicy.worldTrack(scene);
        if (string2 == null) {
            return;
        }
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, string2);
        scene.session.story.trace().add("PORTED source media scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex + " base track" + string2 + " reason=" + string + " enabled=" + VqsvMusicPlayer.isEnabled());
    }

    static void enterBattle(VqsvGameRuntime.Scene scene, String string) {
        if (!NguyenMocRoutePresentationPolicy.owns(scene) || scene.session.world.currentSceneId == 5) {
            return;
        }
        if (scene.session.world.currentSceneId == 8 && scene.session.world.currentRoomIndex == 0) {
            scene.session.story.trace().add("PORTED source media scene=8 room=0 battle track undefined; retain current track reason=" + string);
            return;
        }
        String string2 = scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 0 ? "1" : (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 4 ? "3" : (scene.session.world.currentSceneId == 10 && (scene.session.world.currentRoomIndex == 7 || scene.session.world.currentRoomIndex == 8) ? "0" : (scene.session.world.currentSceneId == 10 && scene.session.world.currentRoomIndex == 14 ? "2" : "4")));
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, string2);
        scene.session.story.trace().add("PORTED source media scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex + " battle track" + string2 + " reason=" + string + " enabled=" + VqsvMusicPlayer.isEnabled());
    }

    static void resumeWorld(VqsvGameRuntime.Scene scene, String string) {
        NguyenMocRoutePresentationPolicy.enterWorld(scene, "battle-return-" + string);
    }

    static void enterRoom3Event(VqsvGameRuntime.Scene scene, int n, String string) {
        String string2;
        String string3 = n == 0 ? "1" : (string2 = n == 6 ? "0" : null);
        if (string2 == null) {
            return;
        }
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, string2);
        scene.session.story.trace().add("PORTED source media scene=3 room=3 group=" + n + " event track" + string2 + " reason=" + string + " enabled=" + VqsvMusicPlayer.isEnabled());
    }

    static void finishRoom3Event(VqsvGameRuntime.Scene scene, int n, String string) {
        if (n != 0 && n != 6) {
            return;
        }
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, "3");
        scene.session.story.trace().add("PORTED source media scene=3 room=3 group=" + n + " finish -> base track3 reason=" + string + " enabled=" + VqsvMusicPlayer.isEnabled());
    }

    static void enterC2SophieCutaway(VqsvGameRuntime.Scene scene) {
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, "0");
        scene.session.story.trace().add("PORTED source media scene1 room3 C2 cutaway track0 enabled=" + VqsvMusicPlayer.isEnabled());
    }

    static void finishC2SophieCutaway(VqsvGameRuntime.Scene scene) {
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, "3");
        scene.session.story.trace().add("PORTED source media return scene11 room1 track3 enabled=" + VqsvMusicPlayer.isEnabled());
    }

    static void enterC4DockEvent(VqsvGameRuntime.Scene scene, int n, String string) {
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, "0");
        scene.session.story.trace().add("PORTED source media scene3 room6 group=" + n + " world track0 reason=" + string + " enabled=" + VqsvMusicPlayer.isEnabled());
    }

    static void finishC4DockEvent(VqsvGameRuntime.Scene scene, int n, String string) {
        VqsvMusicPlayer.startLoopIfEnabled(ASSETS, "3");
        scene.session.story.trace().add("PORTED source media scene3 room6 group=" + n + " restore track3 reason=" + string + " enabled=" + VqsvMusicPlayer.isEnabled());
    }

    private static String worldTrack(VqsvGameRuntime.Scene scene) {
        int n;
        if (NguyenMocRoutePresentationPolicy.ownsMine(scene)) {
            return "5";
        }
        if (scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex >= 0 && scene.session.world.currentRoomIndex <= 7) {
            return scene.session.world.currentRoomIndex == 7 ? "4" : "3";
        }
        if (scene.session.world.currentSceneId == 4) {
            n = scene.session.world.currentRoomIndex;
            if (n == 0 || n == 5) {
                return "3";
            }
            if (n >= 1 && n <= 4) {
                return "5";
            }
            if (n == 6) {
                return "3";
            }
            if (n == 7) {
                return "5";
            }
            if (n == 8) {
                return "1";
            }
            if (n >= 9 && n <= 12) {
                return "5";
            }
        }
        if (scene.session.world.currentSceneId == 5 && scene.session.world.currentRoomIndex >= 0 && scene.session.world.currentRoomIndex <= 6) {
            return scene.session.world.currentRoomIndex == 6 ? "5" : "1";
        }
        if (scene.session.world.currentSceneId == 7 && scene.session.world.currentRoomIndex >= 0 && scene.session.world.currentRoomIndex <= 12) {
            return "6";
        }
        if (scene.session.world.currentSceneId == 8 && scene.session.world.currentRoomIndex == 0) {
            return "3";
        }
        if (scene.session.world.currentSceneId == 9 && (scene.session.world.currentRoomIndex >= 1 && scene.session.world.currentRoomIndex <= 5 || scene.session.world.currentRoomIndex == 7)) {
            n = scene.session.world.currentRoomIndex;
            if (n == 7) {
                return "6";
            }
            return n == 1 ? "3" : (n >= 4 ? "2" : "5");
        }
        if (scene.session.world.currentSceneId == 10 && (scene.session.world.currentRoomIndex >= 1 && scene.session.world.currentRoomIndex <= 8 || scene.session.world.currentRoomIndex == 0 || scene.session.world.currentRoomIndex == 13 || scene.session.world.currentRoomIndex == 14)) {
            return scene.session.world.currentRoomIndex == 0 ? "5" : (scene.session.world.currentRoomIndex <= 7 ? "6" : "5");
        }
        if (scene.session.world.currentSceneId == 11) {
            switch (scene.session.world.currentRoomIndex) {
                case 0: {
                    return "5";
                }
                case 1: {
                    return "3";
                }
                case 2: {
                    return "2";
                }
                case 3: {
                    return "6";
                }
                case 12: {
                    return "3";
                }
                case 13: {
                    return "2";
                }
                case 16: {
                    return "3";
                }
                case 17: {
                    return "3";
                }
                case 18: 
                case 19: 
                case 20: 
                case 21: 
                case 22: 
                case 23: 
                case 24: 
                case 25: 
                case 26: 
                case 27: {
                    return "3";
                }
                case 28: {
                    return "6";
                }
            }
            return null;
        }
        return null;
    }
}

