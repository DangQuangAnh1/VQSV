/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.fashion.SourceFashionRecord;
import vqsv.game.VqsvGameRuntime;

final class VqsvPlayerAppearanceRuntime {
    private VqsvPlayerAppearanceRuntime() {
    }

    static void selectFashion(VqsvGameRuntime.Scene scene, String string, String string2) {
        if (scene.session.fashion.equip(string)) {
            VqsvPlayerAppearanceRuntime.applyEffectiveAppearance(scene, string2);
        }
    }

    static void applyEffectiveAppearance(VqsvGameRuntime.Scene scene, String string) {
        int n = scene.session.progression.ride.activeIndex;
        SourceFashionRecord sourceFashionRecord = scene.session.fashion.selectedRecord();
        if (n >= 0) {
            scene.player.setVisualSpriteIndex(n + 1);
        } else if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.BASE) {
            scene.player.setVisualSpriteIndex(0);
        } else {
            scene.player.setFashionVisual(sourceFashionRecord);
        }
        scene.session.story.trace().add("FASH-I1 effective player appearance source=" + string + " selected=" + scene.session.fashion.selectedStableKey() + " mounted=" + (n >= 0) + " effective=" + VqsvPlayerAppearanceRuntime.effectiveStableKey(scene));
    }

    static String effectiveStableKey(VqsvGameRuntime.Scene scene) {
        return scene.session.progression.ride.activeIndex >= 0 ? "FASH-BASE-NEIL" : scene.session.fashion.selectedStableKey();
    }
}

