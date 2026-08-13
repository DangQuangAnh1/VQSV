/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSavePromptBlocking;
import vqsv.game.VqsvSaveRuntime;

final class VqsvRoom1Group1SavePromptWrapper
implements Blocking {
    private final VqsvSavePromptBlocking prompt = new VqsvSavePromptBlocking(VqsvSaveRuntime.SaveRequest.checkpoint("scene1-room1-bunny-op46", 1, 1, 1));
    private boolean entered;
    private boolean completed;

    VqsvRoom1Group1SavePromptWrapper() {
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        int n;
        if (!this.entered) {
            this.entered = true;
            n = scene.session.story.eventState.sourceEventState(1, 0, 0);
            boolean bl = scene.session.story.eventState.op15CheckEventState(1, 0, 0);
            scene.session.story.trace().add("PORTED/PARTIAL room1 group1 save wrapper op15 [1,0,0] state=" + n + " gateOpen=" + bl + " sourceAccepts=3/4");
            scene.session.story.trace().add("PORTED/PARTIAL room1 group1 save wrapper op56 [0,1] actor=50 state=0 trace-only");
            scene.session.story.trace().add("PORTED/PARTIAL room1 group1 save wrapper op46 B\u1ea1n c\u00f3 mu\u1ed1n l\u01b0u tr\u1eef kh\u00f4ng?");
        }
        n = this.prompt.tick(scene);
        if (!this.completed && this.prompt.savedSuccessfully()) {
            this.completeGroup(scene, "op46 f=1 save-success-before-success-text");
        }
        if (n == 0) {
            return false;
        }
        if (!this.completed) {
            this.completeGroup(scene, this.prompt.cancelled() ? "op46 cancel then op14" : "op14");
        }
        return true;
    }

    private void completeGroup(VqsvGameRuntime.Scene scene, String string) {
        this.completed = true;
        scene.session.story.eventState.op14CompleteEvent(1, 1, 1);
        scene.session.story.trace().add("PORTED/PARTIAL room1 group1 save wrapper " + string + " complete [1,1,1]");
    }
}

