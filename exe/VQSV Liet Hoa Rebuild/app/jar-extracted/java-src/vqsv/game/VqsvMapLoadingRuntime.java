/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Color;
import java.awt.Graphics2D;
import vqsv.game.VqsvGameRuntime;
import vqsv.source.VqsvSourceRandom;

final class VqsvMapLoadingRuntime {
    static final int TOTAL_TICKS = 16;
    private static final int SOURCE_BAR_WIDTH = 148;
    private static final String[] SOURCE_TIPS = new String[]{"H\u1ecfa h\u1ec7 kh\u1eafc m\u1ed9c h\u1ec7", "M\u1ed9c h\u1ec7 kh\u1eafc th\u1ed5 h\u1ec7", "Th\u1ed5 h\u1ec7 kh\u1eafc th\u1ee7y h\u1ec7", "Th\u1ee7y h\u1ec7 kh\u1eafc h\u1ecfa h\u1ec7", "Qu\u1ef7 h\u1ec7 kh\u1eafc phong h\u1ec7", "Phong h\u1ec7 kh\u1eafc \u0111i\u1ec7n h\u1ec7", "\u0110i\u1ec7n h\u1ec7 kh\u1eafc qu\u1ef7 h\u1ec7"};
    private static final VqsvSourceRandom SOURCE_RANDOM = VqsvSourceRandom.lazySourceSeeded();
    private boolean active;
    private int elapsedTicks;
    private int tipIndex;
    private int fromScene;
    private int fromRoom;
    private int toScene;
    private int toRoom;

    VqsvMapLoadingRuntime() {
    }

    void begin(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        this.active = true;
        this.elapsedTicks = 0;
        this.fromScene = n;
        this.fromRoom = n2;
        this.toScene = n3;
        this.toRoom = n4;
        this.tipIndex = SOURCE_RANDOM.a("game.f state9 map-loading tip", SOURCE_TIPS.length, scene.session.story.trace());
        scene.session.story.trace().add("PORTED source game.f state9 map loading begin from=[" + this.fromScene + "," + this.fromRoom + "] to=[" + this.toScene + "," + this.toRoom + "] tipIndex=" + this.tipIndex + " totalTicks=16 progressPixels=148");
    }

    boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.active) {
            return false;
        }
        ++this.elapsedTicks;
        if (this.elapsedTicks >= 16) {
            this.active = false;
            scene.session.story.trace().add("PORTED source game.f state9 map loading complete from=[" + this.fromScene + "," + this.fromRoom + "] to=[" + this.toScene + "," + this.toRoom + "] tipIndex=" + this.tipIndex);
        }
        return true;
    }

    boolean active() {
        return this.active;
    }

    int progressPixels() {
        return Math.min(148, this.elapsedTicks * 10);
    }

    String tip() {
        return SOURCE_TIPS[this.tipIndex];
    }

    int tipIndex() {
        return this.tipIndex;
    }

    void render(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRect(45, 272, 150, 5);
        graphics2D.setColor(new Color(7877410));
        graphics2D.fillRect(46, 273, 148, 3);
        graphics2D.setColor(new Color(16707204));
        graphics2D.fillRect(46, 273, this.progressPixels(), 3);
        String string = this.tip();
        int n = Math.max(0, (240 - scene.font.taggedWidth(string)) / 2);
        scene.font.drawTaggedLine(graphics2D, string, n, 250, string.length(), 0xFFFFFF);
    }
}

