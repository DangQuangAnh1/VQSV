/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.world.WorldEventEngine;
import vqsv.world.WorldResumeMode;

final class Op13FreeWorldTrigger
implements Blocking,
SourceWorldPanelOpen {
    private static final WorldEventEngine EVENT_ENGINE = new WorldEventEngine();
    private final int sceneId;
    private final int roomIndex;
    private final int groupIndex;
    private final int x;
    private final int y;
    private final int w;
    private final int h;
    private boolean started;

    Op13FreeWorldTrigger(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        this.sceneId = n;
        this.roomIndex = n2;
        this.groupIndex = n3;
        this.x = n4;
        this.y = n5;
        this.w = n6;
        this.h = n7;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            scene.session.story.trace().add("PORTED/APPROX op13 wait scene=" + this.sceneId + " room=" + this.roomIndex + " group=" + this.groupIndex + " rect=[" + this.x + "," + this.y + "," + this.w + "," + this.h + "]");
        }
        if (this.tryTrigger(scene)) {
            return true;
        }
        scene.tickFreeWorldPlayer();
        return this.tryTrigger(scene);
    }

    private boolean tryTrigger(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.session.world.currentSceneId == this.sceneId && scene.session.world.currentRoomIndex == this.roomIndex && scene.playerIntersectsSourceRect(this.x, this.y, this.w, this.h);
        WorldEventEngine.EventOutcome eventOutcome = EVENT_ENGINE.evaluateTrigger(new WorldEventEngine.EventTriggerInput(true, true, bl, false, WorldEventEngine.EventCommandType.START_EVENT, -1));
        if (eventOutcome.command != WorldEventEngine.EventCommand.START_EVENT) {
            return false;
        }
        scene.stopPlayerForSourceEvent();
        scene.session.world.resumeMode = WorldResumeMode.LINEAR_EVENTS;
        scene.session.story.trace().add("PORTED/APPROX op13 trigger scene=" + this.sceneId + " room=" + this.roomIndex + " group=" + this.groupIndex + " player=[" + scene.player.x + "," + scene.player.y + "]");
        return true;
    }
}

