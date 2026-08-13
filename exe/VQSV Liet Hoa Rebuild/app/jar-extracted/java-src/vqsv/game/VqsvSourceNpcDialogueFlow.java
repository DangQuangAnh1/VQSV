/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.ui.text.TextBox;

final class VqsvSourceNpcDialogueFlow
implements Blocking {
    private final int actorId;
    private final int dialogRow;
    private final String speaker;
    private final String text;
    private final boolean activationAlreadyConsumed;
    private Blocking wait;
    private boolean started;
    private boolean restoreDirection;
    private int originalDirection;

    VqsvSourceNpcDialogueFlow(int n, int n2, String string, String string2) {
        this(n, n2, string, string2, false);
    }

    VqsvSourceNpcDialogueFlow(int n, int n2, String string, String string2, boolean bl) {
        if (string == null || string.isEmpty()) {
            throw new IllegalArgumentException("Source NPC dialogue requires a speaker");
        }
        this.actorId = n;
        this.dialogRow = n2;
        this.speaker = string;
        this.text = string2 == null ? "" : string2;
        this.activationAlreadyConsumed = bl;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.started) {
            this.started = true;
            if (!this.activationAlreadyConsumed) {
                scene.consumeActorActivation();
            }
            scene.stopPlayerForSourceEvent();
            scene.session.world.worldEventActor = this.actorId;
            this.faceActorTowardPlayer(scene);
            scene.text = TextBox.dialog(scene.font, this.speaker, this.text, 1, -1);
            this.wait = VqsvSceneScriptSupport.waitForText();
            scene.session.story.trace().add("PORTED source game.l state23 npcDialog row=" + this.dialogRow + " actor=" + this.actorId + " speaker=\"" + this.speaker + "\" side=1 portrait=-1 room=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
            return false;
        }
        if (this.wait != null && !this.wait.tick(scene)) {
            return false;
        }
        this.restoreActorDirection(scene);
        scene.player.applyMode(0);
        return true;
    }

    private void faceActorTowardPlayer(VqsvGameRuntime.Scene scene) {
        Actor actor = this.actor(scene);
        if (actor == null || actor.spriteIndex > 85) {
            return;
        }
        this.restoreDirection = true;
        this.originalDirection = actor.direction;
        actor.direction = VqsvSourceNpcDialogueFlow.oppositeDirection(scene.player.direction);
        actor.applyMode(0);
    }

    private void restoreActorDirection(VqsvGameRuntime.Scene scene) {
        Actor actor = this.actor(scene);
        if (actor == null) {
            return;
        }
        if (this.restoreDirection) {
            actor.direction = this.originalDirection;
        }
        actor.applyMode(0);
    }

    private Actor actor(VqsvGameRuntime.Scene scene) {
        return this.actorId >= 0 && this.actorId < scene.actors.length ? scene.actors[this.actorId] : null;
    }

    private static int oppositeDirection(int n) {
        switch (n) {
            case 0: {
                return 2;
            }
            case 2: {
                return 0;
            }
            case 3: {
                return 1;
            }
            case 1: {
                return 3;
            }
        }
        return n;
    }
}

