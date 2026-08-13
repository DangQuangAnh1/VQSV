/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.Blocking;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvSourceNpcDialogueFlow;

final class VqsvSourceNpcDispatchFlow
implements Blocking {
    private final Entry entry;
    private final VqsvSourceNpcDialogueFlow dialogue;
    private boolean dialogueComplete;
    private boolean directActivationConsumed;

    static Entry ordinary(int n, int n2, String string, String string2) {
        return new Entry(n, n2, string, string2, Continuation.NONE, true, -1);
    }

    static Entry service(int n, int n2, String string, String string2, Continuation continuation) {
        if (continuation == null || continuation == Continuation.NONE) {
            throw new IllegalArgumentException("Source service requires a continuation");
        }
        return new Entry(n, n2, string, string2, continuation, true, -1);
    }

    static Entry directService(int n, Continuation continuation) {
        if (continuation == null || continuation == Continuation.NONE) {
            throw new IllegalArgumentException("Source direct service requires a continuation");
        }
        return new Entry(n, -1, null, null, continuation, false, -1);
    }

    static Entry wharfService(int n, int n2, String string, String string2, int n3) {
        if (n3 < 0 || n3 > 4) {
            throw new IllegalArgumentException("Source wharf index must be Q0-Q4");
        }
        return new Entry(n, n2, string, string2, Continuation.WHARF, true, n3);
    }

    static Blocking firstRequested(VqsvGameRuntime.Scene scene, Entry ... entryArray) {
        if (entryArray == null) {
            return null;
        }
        for (Entry entry : entryArray) {
            if (entry == null || !VqsvSourceNpcDispatchFlow.visible(scene, entry.actorId) || !scene.actorActivationRequested(entry.actorId)) continue;
            return new VqsvSourceNpcDispatchFlow(entry);
        }
        return null;
    }

    private VqsvSourceNpcDispatchFlow(Entry entry) {
        this.entry = entry;
        this.dialogue = entry.dialogueBeforeContinuation ? new VqsvSourceNpcDialogueFlow(entry.actorId, entry.dialogRow, entry.speaker, entry.text) : null;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (this.dialogue != null && !this.dialogueComplete) {
            if (!this.dialogue.tick(scene)) {
                return false;
            }
            this.dialogueComplete = true;
        }
        if (this.dialogue == null && !this.directActivationConsumed) {
            this.directActivationConsumed = true;
            scene.consumeActorActivation();
            scene.stopPlayerForSourceEvent();
            scene.session.world.worldEventActor = this.entry.actorId;
        }
        switch (this.entry.continuation.ordinal()) {
            case 0: {
                return true;
            }
            case 1: {
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceMaterialShopFromWorld(scene, this.entry.actorId);
                break;
            }
            case 2: {
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceVillageItemShopFromWorld(scene, this.entry.actorId);
                break;
            }
            case 3: {
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceWorldShopFromWorld(scene, this.entry.actorId, 3, (byte)2);
                break;
            }
            case 4: {
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceWorldShopFromWorld(scene, this.entry.actorId, 4, (byte)0);
                break;
            }
            case 5: {
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceVillagePetBankFromWorld(scene, this.entry.actorId);
                break;
            }
            case 6: {
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceWharfFromWorld(scene, this.entry.actorId, this.entry.wharfIndex);
                break;
            }
            case 7: {
                ((VqsvPanelRuntime)scene.session.runtime.ui).openSourceConvenienceFromWorld(scene, this.entry.actorId);
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported source NPC continuation " + String.valueOf((Object)this.entry.continuation));
            }
        }
        scene.session.story.trace().add("PORTED source game.l NPC continuation actor=" + this.entry.actorId + " row=" + this.entry.dialogRow + " continuation=" + String.valueOf((Object)this.entry.continuation) + " room=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
        return true;
    }

    private static boolean visible(VqsvGameRuntime.Scene scene, int n) {
        return n >= 0 && n < scene.actors.length && scene.actors[n] != null && scene.actors[n].visible;
    }

    static final class Entry {
        final int actorId;
        final int dialogRow;
        final String speaker;
        final String text;
        final Continuation continuation;
        final boolean dialogueBeforeContinuation;
        final int wharfIndex;

        private Entry(int n, int n2, String string, String string2, Continuation continuation, boolean bl, int n3) {
            this.actorId = n;
            this.dialogRow = n2;
            this.speaker = string;
            this.text = string2;
            this.continuation = continuation;
            this.dialogueBeforeContinuation = bl;
            this.wharfIndex = n3;
        }
    }

    static enum Continuation {
        NONE,
        MATERIAL_SHOP,
        ITEM_SHOP,
        WORLD_MATERIAL_SHOP,
        WORLD_ITEM_SHOP,
        PET_BANK,
        WHARF,
        CONVENIENCE_SHOP;

    }
}

