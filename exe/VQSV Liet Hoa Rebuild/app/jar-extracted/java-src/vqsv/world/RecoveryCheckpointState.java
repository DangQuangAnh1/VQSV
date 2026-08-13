/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.RegionalShopRespawnPolicy;

public final class RecoveryCheckpointState {
    public String checkpointId = "village";
    public int sceneId = 1;
    public int roomIndex = 0;
    public int transitionActorId = 4;

    public void restore(String string, int n, int n2, int n3) {
        this.checkpointId = string == null || string.isEmpty() ? "village" : string;
        this.sceneId = n;
        this.roomIndex = n2;
        this.transitionActorId = n3;
    }

    public void unlock(RegionalShopRespawnPolicy.Destination destination) {
        if (destination == null) {
            return;
        }
        this.restore(destination.regionKey, destination.sceneId, destination.roomIndex, destination.transitionActorId);
    }
}

