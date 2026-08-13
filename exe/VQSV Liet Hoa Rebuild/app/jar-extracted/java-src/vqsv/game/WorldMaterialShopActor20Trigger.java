/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.world.WorldEventEngine;

final class WorldMaterialShopActor20Trigger
implements Blocking,
SourceWorldPanelOpen {
    private static final int SOURCE_MATERIAL_SHOP_ACTOR_TYPE = 20;
    private static final WorldEventEngine EVENT_ENGINE = new WorldEventEngine();
    private final int actorId;
    private boolean traced;

    WorldMaterialShopActor20Trigger(int n) {
        this.actorId = n;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (!this.traced) {
            Actor actor;
            this.traced = true;
            Actor actor2 = actor = this.actorId >= 0 && this.actorId < scene.actors.length ? scene.actors[this.actorId] : null;
            if (actor == null || actor.sourceActorType != 20) {
                throw new IllegalStateException("World material shop bridge requires source actor type20 actor=" + this.actorId + " type=" + String.valueOf(actor == null ? "null" : Integer.valueOf(actor.sourceActorType)));
            }
            scene.session.story.trace().add("PORTED/PARTIAL source actor type20 bridge ready scene=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] actor=" + this.actorId + " decoded scene11 room8 actor10 values=[0,20,0,61,130,1,1,1,0,0,0,157,25]");
        }
        boolean bl2 = !(bl = ((VqsvPanelRuntime)scene.session.runtime.ui).visible) && scene.actorActivationRequested(this.actorId);
        WorldEventEngine.EventOutcome eventOutcome = EVENT_ENGINE.evaluateTrigger(new WorldEventEngine.EventTriggerInput(true, bl2, bl2, bl, WorldEventEngine.EventCommandType.OPEN_PANEL, this.actorId));
        if (eventOutcome.command == WorldEventEngine.EventCommand.OPEN_PANEL) {
            scene.consumeActorActivation();
            scene.stopPlayerForSourceEvent();
            scene.session.world.worldEventActor = eventOutcome.actorId;
            ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceMaterialShopFromWorld(scene, eventOutcome.actorId);
            scene.session.story.trace().add("PORTED/PARTIAL source game.l case2 actor type20 opens material shop actor=" + eventOutcome.actorId + " no event completion");
            return false;
        }
        if (bl) {
            return false;
        }
        scene.tickFreeWorldPlayer();
        return false;
    }
}

