/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.world.WorldEventEngine;

final class ActorInteractionFreeWorldTrigger
implements Blocking,
SourceWorldPanelOpen {
    private static final WorldEventEngine EVENT_ENGINE = new WorldEventEngine();
    private final int sceneId;
    private final int roomIndex;
    private final int groupIndex;
    private final int gateSceneId;
    private final int gateRoomIndex;
    private final int gateGroupIndex;
    private final int actorId;
    private boolean started;

    ActorInteractionFreeWorldTrigger(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        this.sceneId = n;
        this.roomIndex = n2;
        this.groupIndex = n3;
        this.gateSceneId = n4;
        this.gateRoomIndex = n5;
        this.gateGroupIndex = n6;
        this.actorId = n7;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (!this.started) {
            this.started = true;
            scene.session.story.trace().add("PORTED op86 gate scene=" + this.sceneId + " room=" + this.roomIndex + " group=" + this.groupIndex + " requires [" + this.gateSceneId + "," + this.gateRoomIndex + "," + this.gateGroupIndex + "]=" + scene.session.story.eventState.sourceEventState(this.gateSceneId, this.gateRoomIndex, this.gateGroupIndex));
            scene.session.story.trace().add("PORTED op16 wait actor=" + this.actorId + " game.k.u emulated by key0 + source-mask interaction");
        }
        boolean bl2 = (bl = scene.session.story.eventState.op86CheckEventState(this.gateSceneId, this.gateRoomIndex, this.gateGroupIndex)) && scene.actorActivationRequested(this.actorId);
        WorldEventEngine.EventOutcome eventOutcome = EVENT_ENGINE.evaluateTrigger(new WorldEventEngine.EventTriggerInput(bl, bl2, bl2, false, WorldEventEngine.EventCommandType.START_EVENT, this.actorId));
        if (eventOutcome.command == WorldEventEngine.EventCommand.START_EVENT) {
            scene.consumeActorActivation();
            scene.stopPlayerForSourceEvent();
            scene.session.world.worldEventActor = eventOutcome.actorId;
            scene.session.story.trace().add("PORTED op16 trigger actor=" + eventOutcome.actorId + " player=[" + scene.player.x + "," + scene.player.y + "] dir=" + scene.player.direction);
            return true;
        }
        scene.tickFreeWorldPlayer();
        return false;
    }
}

