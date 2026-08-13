/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.world.WorldResumeMode;
import vqsv.world.WorldTransitionEngine;

final class ActorTransitionFreeWorldTrigger
implements Blocking,
SourceWorldPanelOpen {
    private final int sceneId;
    private final int roomIndex;
    private final int actorId;
    private final int requiredDirection;
    private final int targetSceneId;
    private final int targetRoomIndex;
    private final int targetActorId;
    private boolean started;

    ActorTransitionFreeWorldTrigger(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        this.sceneId = n;
        this.roomIndex = n2;
        this.actorId = n3;
        this.requiredDirection = n4;
        this.targetSceneId = n5;
        this.targetRoomIndex = n6;
        this.targetActorId = n7;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            scene.session.story.trace().add("PORTED/APPROX type1 transition wait scene=" + this.sceneId + " room=" + this.roomIndex + " actor=" + this.actorId + " requiredDir=" + this.requiredDirection + " target=[" + this.targetSceneId + "," + this.targetRoomIndex + "," + this.targetActorId + "]");
        }
        if (this.trigger(scene)) {
            return true;
        }
        scene.tickFreeWorldPlayer();
        return this.trigger(scene);
    }

    private boolean trigger(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.trySourceTransition(this.actorId, ActorTransitionFreeWorldTrigger.sourceCFromRequiredDirection(this.requiredDirection), this.targetSceneId, this.targetRoomIndex, this.targetActorId);
        if (bl) {
            scene.session.world.resumeMode = WorldResumeMode.LINEAR_EVENTS;
        }
        return bl;
    }

    private static int sourceCFromRequiredDirection(int n) {
        for (int i = 0; i < 4; ++i) {
            if (WorldTransitionEngine.requiredDirection(i) != n) continue;
            return i;
        }
        return -1;
    }
}

