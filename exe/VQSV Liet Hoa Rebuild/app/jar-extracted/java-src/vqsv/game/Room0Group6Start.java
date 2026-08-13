/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;

final class Room0Group6Start
implements Blocking {
    private int phase;
    private int wait;
    private Blocking effectWait;

    Room0Group6Start() {
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!scene.session.story.eventState.op15CheckEventState(1, 0, 3)) {
            scene.tickFreeWorldPlayer();
            return false;
        }
        if (this.phase == 0) {
            scene.session.story.trace().add("PORTED room0 group6 op15 [1,0,3] pass");
            scene.setPlayerPositionApprox(199, 218);
            scene.player.direction = 2;
            scene.session.story.trace().add("PORTED/APPROX room0 group6 op8 set player=[199,218]");
            scene.player.applyMode(2);
            this.wait = 24;
            scene.session.story.trace().add("PORTED/APPROX room0 group6 op7 actor=-1 state=0 action=2");
            this.phase = 1;
            return false;
        }
        if (this.phase == 1) {
            if (this.wait-- > 0) {
                return false;
            }
            scene.player.applyMode(0);
            this.effectWait = scene.op9SourceEffect("room0 group6", 1, 0, 0, 0, 0, 0);
            this.phase = 2;
            return false;
        }
        return this.effectWait == null || this.effectWait.tick(scene);
    }
}

