/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldRoomCatalog;

public final class WorldTransitionEngine {
    private static final int DIRECTION_DOWN = 0;
    private static final int DIRECTION_RIGHT = 1;
    private static final int DIRECTION_UP = 2;
    private static final int DIRECTION_LEFT = 3;

    public TransitionResult evaluate(TransitionInput transitionInput, PlayerActorIntersection playerActorIntersection) {
        int n = WorldTransitionEngine.requiredDirection(transitionInput.sourceDirectionCode);
        if (transitionInput.battleActive || !transitionInput.directionAgnostic && transitionInput.playerDirection != n) {
            return TransitionResult.blocked(n);
        }
        if (!playerActorIntersection.intersects()) {
            return TransitionResult.blocked(n);
        }
        if (!WorldTransitionEngine.implementedTarget(transitionInput.targetSceneId, transitionInput.targetRoomIndex)) {
            return TransitionResult.unsupported(n);
        }
        return TransitionResult.loadRoom(n, new RoomLoadRequest(transitionInput.targetSceneId, transitionInput.targetRoomIndex, transitionInput.targetActorId));
    }

    public static int requiredDirection(int n) {
        switch (n) {
            case 0: {
                return 2;
            }
            case 1: {
                return 3;
            }
            case 2: {
                return 0;
            }
            case 3: {
                return 1;
            }
        }
        return -1;
    }

    private static boolean implementedTarget(int n, int n2) {
        return WorldRoomCatalog.supportsTransition(n, n2);
    }

    public static final class TransitionInput {
        public final boolean battleActive;
        public final int playerDirection;
        public final int sourceDirectionCode;
        public final int targetSceneId;
        public final int targetRoomIndex;
        public final int targetActorId;
        public final boolean directionAgnostic;

        public TransitionInput(boolean bl, int n, int n2, int n3, int n4, int n5) {
            this(bl, n, n2, n3, n4, n5, false);
        }

        public TransitionInput(boolean bl, int n, int n2, int n3, int n4, int n5, boolean bl2) {
            this.battleActive = bl;
            this.playerDirection = n;
            this.sourceDirectionCode = n2;
            this.targetSceneId = n3;
            this.targetRoomIndex = n4;
            this.targetActorId = n5;
            this.directionAgnostic = bl2;
        }
    }

    public static final class TransitionResult {
        public final TransitionStatus status;
        public final int requiredDirection;
        public final RoomLoadRequest loadRequest;

        private TransitionResult(TransitionStatus transitionStatus, int n, RoomLoadRequest roomLoadRequest) {
            this.status = transitionStatus;
            this.requiredDirection = n;
            this.loadRequest = roomLoadRequest;
        }

        private static TransitionResult blocked(int n) {
            return new TransitionResult(TransitionStatus.BLOCKED, n, null);
        }

        private static TransitionResult unsupported(int n) {
            return new TransitionResult(TransitionStatus.UNSUPPORTED_TARGET, n, null);
        }

        private static TransitionResult loadRoom(int n, RoomLoadRequest roomLoadRequest) {
            return new TransitionResult(TransitionStatus.LOAD_ROOM, n, roomLoadRequest);
        }
    }

    public static interface PlayerActorIntersection {
        public boolean intersects();
    }

    public static final class RoomLoadRequest {
        public final int targetSceneId;
        public final int targetRoomIndex;
        public final int targetActorId;

        private RoomLoadRequest(int n, int n2, int n3) {
            this.targetSceneId = n;
            this.targetRoomIndex = n2;
            this.targetActorId = n3;
        }
    }

    public static enum TransitionStatus {
        BLOCKED,
        UNSUPPORTED_TARGET,
        LOAD_ROOM;

    }
}

