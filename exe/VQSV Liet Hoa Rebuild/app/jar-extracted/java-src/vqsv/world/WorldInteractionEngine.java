/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public final class WorldInteractionEngine {
    private static final int DIRECTION_DOWN = 0;
    private static final int DIRECTION_RIGHT = 1;
    private static final int DIRECTION_UP = 2;
    private static final int DIRECTION_LEFT = 3;
    private static final int INTERACTION_OFFSET = 4;
    private static final int PLAYER_HALF_SIZE = 8;
    private static final int ACTOR_HALF_WIDTH = 12;
    private static final int ACTOR_HALF_HEIGHT = 16;

    public ActorQueryResult evaluate(ActorQueryInput actorQueryInput, ActorSnapshotLookup actorSnapshotLookup) {
        boolean bl;
        if (actorQueryInput.battleActive) {
            return ActorQueryResult.noMatch(actorQueryInput.actorId, actorQueryInput.playerX, actorQueryInput.playerY);
        }
        ActorSnapshot actorSnapshot = actorSnapshotLookup.snapshot();
        if (!actorSnapshot.available || !actorSnapshot.visible) {
            return ActorQueryResult.noMatch(actorQueryInput.actorId, actorQueryInput.playerX, actorQueryInput.playerY);
        }
        int n = actorQueryInput.playerX;
        int n2 = actorQueryInput.playerY;
        if (actorQueryInput.queryType == ActorQueryType.INTERACTION) {
            switch (actorQueryInput.playerDirection) {
                case 0: {
                    n2 += 4;
                    break;
                }
                case 1: {
                    n += 4;
                    break;
                }
                case 2: {
                    n2 -= 4;
                    break;
                }
                case 3: {
                    n -= 4;
                    break;
                }
            }
        }
        if (actorSnapshot.playerMask != null && actorSnapshot.actorMask != null) {
            bl = WorldInteractionEngine.sourceMaskOverlap(n, n2, actorSnapshot.playerMask, actorSnapshot.actorX, actorSnapshot.actorY, actorSnapshot.actorMask);
        } else {
            boolean bl2 = bl = actorSnapshot.actorX + 12 >= n - 8 && actorSnapshot.actorX - 12 <= n + 8 && actorSnapshot.actorY + 16 >= n2 - 8 && actorSnapshot.actorY - 16 <= n2 + 8;
        }
        if (!bl) {
            return ActorQueryResult.noMatch(actorQueryInput.actorId, n, n2);
        }
        ActorQueryStatus actorQueryStatus = actorQueryInput.queryType == ActorQueryType.INTERACTION ? ActorQueryStatus.INTERACTION : ActorQueryStatus.INTERSECTION;
        return new ActorQueryResult(actorQueryStatus, actorQueryInput.actorId, n, n2);
    }

    private static boolean sourceMaskOverlap(int n, int n2, short[] sArray, int n3, int n4, short[] sArray2) {
        if (sArray.length < 4 || sArray2.length < 4) {
            return false;
        }
        return n + sArray[0] + sArray[2] >= n3 + sArray2[0] && n + sArray[0] <= n3 + sArray2[0] + sArray2[2] && n2 + sArray[1] <= n4 + sArray2[1] + sArray2[3] && n2 + sArray[1] + sArray[3] >= n4 + sArray2[1];
    }

    public static final class ActorQueryInput {
        public final boolean battleActive;
        public final ActorQueryType queryType;
        public final int actorId;
        public final int playerX;
        public final int playerY;
        public final int playerDirection;

        public ActorQueryInput(boolean bl, ActorQueryType actorQueryType, int n, int n2, int n3, int n4) {
            this.battleActive = bl;
            this.queryType = actorQueryType;
            this.actorId = n;
            this.playerX = n2;
            this.playerY = n3;
            this.playerDirection = n4;
        }
    }

    public static final class ActorQueryResult {
        public final ActorQueryStatus status;
        public final int actorId;
        public final int queryX;
        public final int queryY;

        private ActorQueryResult(ActorQueryStatus actorQueryStatus, int n, int n2, int n3) {
            this.status = actorQueryStatus;
            this.actorId = n;
            this.queryX = n2;
            this.queryY = n3;
        }

        private static ActorQueryResult noMatch(int n, int n2, int n3) {
            return new ActorQueryResult(ActorQueryStatus.NO_MATCH, n, n2, n3);
        }

        public boolean matches() {
            return this.status != ActorQueryStatus.NO_MATCH;
        }
    }

    public static interface ActorSnapshotLookup {
        public ActorSnapshot snapshot();
    }

    public static final class ActorSnapshot {
        public final boolean available;
        public final boolean visible;
        public final int actorX;
        public final int actorY;
        public final short[] playerMask;
        public final short[] actorMask;

        public ActorSnapshot(boolean bl, boolean bl2, int n, int n2, short[] sArray, short[] sArray2) {
            this.available = bl;
            this.visible = bl2;
            this.actorX = n;
            this.actorY = n2;
            this.playerMask = sArray;
            this.actorMask = sArray2;
        }

        public static ActorSnapshot missing() {
            return new ActorSnapshot(false, false, 0, 0, null, null);
        }
    }

    public static enum ActorQueryType {
        INTERSECTION,
        INTERACTION;

    }

    public static enum ActorQueryStatus {
        NO_MATCH,
        INTERSECTION,
        INTERACTION;

    }
}

