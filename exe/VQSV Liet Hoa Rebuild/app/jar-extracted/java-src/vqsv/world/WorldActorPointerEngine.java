/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public final class WorldActorPointerEngine {
    public PointerHitResult evaluate(PointerHitInput pointerHitInput, ActorSnapshotLookup actorSnapshotLookup) {
        ActorSnapshot actorSnapshot = actorSnapshotLookup.snapshot();
        if (actorSnapshot == null || !actorSnapshot.available || !actorSnapshot.visible || actorSnapshot.hitMask == null || actorSnapshot.hitMask.length < 4) {
            return PointerHitResult.miss(pointerHitInput.actorId);
        }
        int n = 0;
        while (n + 3 < actorSnapshot.hitMask.length) {
            short s = actorSnapshot.hitMask[n];
            short s2 = actorSnapshot.hitMask[n + 1];
            short s3 = actorSnapshot.hitMask[n + 2];
            short s4 = actorSnapshot.hitMask[n + 3];
            if (s3 > 0 && s4 > 0) {
                int n2 = actorSnapshot.facingLeft ? actorSnapshot.x - s - s3 : actorSnapshot.x + s;
                int n3 = actorSnapshot.y + s2;
                if (pointerHitInput.worldX >= n2 && pointerHitInput.worldX < n2 + s3 && pointerHitInput.worldY >= n3 && pointerHitInput.worldY < n3 + s4) {
                    return PointerHitResult.hit(pointerHitInput.actorId, n2, n3, s3, s4);
                }
            }
            n += 4;
        }
        return PointerHitResult.miss(pointerHitInput.actorId);
    }

    public static interface ActorSnapshotLookup {
        public ActorSnapshot snapshot();
    }

    public static final class ActorSnapshot {
        public final boolean available;
        public final boolean visible;
        public final int x;
        public final int y;
        public final boolean facingLeft;
        public final short[] hitMask;

        public ActorSnapshot(boolean bl, boolean bl2, int n, int n2, boolean bl3, short[] sArray) {
            this.available = bl;
            this.visible = bl2;
            this.x = n;
            this.y = n2;
            this.facingLeft = bl3;
            this.hitMask = sArray;
        }

        public static ActorSnapshot missing() {
            return new ActorSnapshot(false, false, 0, 0, false, null);
        }
    }

    public static final class PointerHitInput {
        public final int actorId;
        public final int worldX;
        public final int worldY;

        public PointerHitInput(int n, int n2, int n3) {
            this.actorId = n;
            this.worldX = n2;
            this.worldY = n3;
        }
    }

    public static final class PointerHitResult {
        public final boolean hit;
        public final int actorId;
        public final int left;
        public final int top;
        public final int width;
        public final int height;

        private PointerHitResult(boolean bl, int n, int n2, int n3, int n4, int n5) {
            this.hit = bl;
            this.actorId = n;
            this.left = n2;
            this.top = n3;
            this.width = n4;
            this.height = n5;
        }

        private static PointerHitResult hit(int n, int n2, int n3, int n4, int n5) {
            return new PointerHitResult(true, n, n2, n3, n4, n5);
        }

        private static PointerHitResult miss(int n) {
            return new PointerHitResult(false, n, 0, 0, 0, 0);
        }
    }
}

