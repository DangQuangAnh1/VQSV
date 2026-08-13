/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public final class WorldEngine {
    private static final int DIRECTION_DOWN = 0;
    private static final int DIRECTION_RIGHT = 1;
    private static final int DIRECTION_UP = 2;
    private static final int DIRECTION_LEFT = 3;
    private static final int DEFAULT_MOVE_SPEED = 4;
    private static final int SOURCE_SLIDE_SPEED = 4;
    private static final int TERRAIN_BLOCKED = 1;
    private static final int TERRAIN_BADGE_GATED = 2;
    private static final int TERRAIN_2_BADGE_ID = 3;
    private static final int HAI_AU_AIRBORNE_ANCHOR_Y = 25;
    private static final short[] INTERACTIVE_ACTOR_FALLBACK_COLLISION = new short[]{-12, -16, 24, 32};

    public MovementResult tickMovement(MovementInput movementInput, MovementState movementState, MapBounds mapBounds, TerrainLookup terrainLookup, BadgeLookup badgeLookup, ActorLookup actorLookup) {
        int n = movementState.direction;
        boolean bl = true;
        if (movementInput.up) {
            n = 2;
        } else if (movementInput.down) {
            n = 0;
        } else if (movementInput.left) {
            n = 3;
        } else if (movementInput.right) {
            n = 1;
        } else {
            bl = false;
        }
        if (!bl) {
            return new MovementResult(movementState.x, movementState.y, movementState.direction, false, false);
        }
        int n2 = Math.max(1, movementState.configuredSpeed <= 0 ? 4 : movementState.configuredSpeed);
        if (movementState.movementMode == MovementMode.HAI_AU_FLIGHT) {
            return WorldEngine.tickHaiAuFlight(movementState, n, n2, mapBounds);
        }
        if (WorldEngine.blockedByActor(movementState.x, movementState.y, n, n2, actorLookup)) {
            return new MovementResult(movementState.x, movementState.y, n, true, false);
        }
        boolean bl2 = badgeLookup.achieved(3);
        MovementStep movementStep = this.resolveTerrainStep(movementState.x, movementState.y, n, n2, mapBounds, terrainLookup, bl2);
        if (!movementStep.allowed) {
            return new MovementResult(movementState.x, movementState.y, n, true, false);
        }
        int n3 = movementState.x;
        int n4 = movementState.y;
        switch (movementStep.direction) {
            case 0: {
                n4 += movementStep.speed;
                break;
            }
            case 1: {
                n3 += movementStep.speed;
                break;
            }
            case 2: {
                n4 -= movementStep.speed;
                break;
            }
            case 3: {
                n3 -= movementStep.speed;
                break;
            }
        }
        return new MovementResult(n3, n4, movementStep.direction, true, true);
    }

    private static MovementResult tickHaiAuFlight(MovementState movementState, int n, int n2, MapBounds mapBounds) {
        int n3 = movementState.x;
        int n4 = movementState.y;
        switch (n) {
            case 0: {
                n4 += n2;
                break;
            }
            case 1: {
                n3 += n2;
                break;
            }
            case 2: {
                n4 -= n2;
                break;
            }
            case 3: {
                n3 -= n2;
                break;
            }
            default: {
                return new MovementResult(movementState.x, movementState.y, movementState.direction, true, false);
            }
        }
        if (!mapBounds.present || WorldEngine.outside(mapBounds, n3, n4 - 25)) {
            return new MovementResult(movementState.x, movementState.y, n, true, false);
        }
        return new MovementResult(n3, n4, n, true, true);
    }

    public boolean canLandFromHaiAu(int n, int n2, TerrainLookup terrainLookup) {
        return terrainLookup != null && terrainLookup.terrainAt(n + 7, n2 + 7) == 0 && terrainLookup.terrainAt(n - 8, n2 - 8) == 0;
    }

    private static boolean blockedByActor(int n, int n2, int n3, int n4, ActorLookup actorLookup) {
        int n5 = n;
        int n6 = n2;
        switch (n3) {
            case 0: {
                n6 += n4;
                break;
            }
            case 1: {
                n5 += n4;
                break;
            }
            case 2: {
                n6 -= n4;
                break;
            }
            case 3: {
                n5 -= n4;
                break;
            }
            default: {
                return false;
            }
        }
        short[] sArray = actorLookup.playerCollisionMask();
        if (sArray == null || sArray.length < 4) {
            return false;
        }
        for (int i = 0; i < actorLookup.actorCount(); ++i) {
            boolean bl;
            short[] sArray2;
            ActorSnapshot actorSnapshot = actorLookup.actorAt(i);
            if (actorSnapshot == null || !actorSnapshot.available || !actorSnapshot.visible || !WorldEngine.staticSourceActorBlocks(actorSnapshot.sourceKind, actorSnapshot.sourceBehavior) || (sArray2 = WorldEngine.collisionMaskFor(actorSnapshot)) == null || !WorldEngine.sourceMaskOverlap(n5, n6, sArray, actorSnapshot.x, actorSnapshot.y, sArray2) || (bl = WorldEngine.sourceMaskOverlap(n, n2, sArray, actorSnapshot.x, actorSnapshot.y, sArray2)) && WorldEngine.movesAwayFromActor(n, n2, n5, n6, sArray, actorSnapshot.x, actorSnapshot.y, sArray2)) continue;
            return true;
        }
        return false;
    }

    private static boolean movesAwayFromActor(int n, int n2, int n3, int n4, short[] sArray, int n5, int n6, short[] sArray2) {
        long l = 2L * (long)(n3 + sArray[0]) + (long)sArray[2];
        long l2 = 2L * (long)(n5 + sArray2[0]) + (long)sArray2[2];
        long l3 = l - l2;
        long l4 = 2L * (long)(n4 + sArray[1]) + (long)sArray[3];
        long l5 = 2L * (long)(n6 + sArray2[1]) + (long)sArray2[3];
        long l6 = l4 - l5;
        long l7 = l3 * l3 + l6 * l6;
        long l8 = 2L * (long)(n + sArray[0]) + (long)sArray[2];
        long l9 = l8 - l2;
        long l10 = 2L * (long)(n2 + sArray[1]) + (long)sArray[3];
        long l11 = l10 - l5;
        long l12 = l9 * l9 + l11 * l11;
        return l7 > l12 || l7 == l12 && (WorldEngine.crossesCenter(l9, l3) || WorldEngine.crossesCenter(l11, l6));
    }

    private static boolean crossesCenter(long l, long l2) {
        return l < 0L && l2 > 0L || l > 0L && l2 < 0L;
    }

    private static short[] collisionMaskFor(ActorSnapshot actorSnapshot) {
        if (actorSnapshot.collisionMask != null && actorSnapshot.collisionMask.length >= 4) {
            return actorSnapshot.collisionMask;
        }
        if (actorSnapshot.sourceKind == 0 && (actorSnapshot.sourceBehavior == 1 || actorSnapshot.sourceBehavior == 18)) {
            return INTERACTIVE_ACTOR_FALLBACK_COLLISION;
        }
        return null;
    }

    private static boolean staticSourceActorBlocks(int n, int n2) {
        if (n == 0) {
            return n2 == 0 || n2 == 1 || n2 == 7 || n2 == 18;
        }
        if (n == 1) {
            return n2 == 3;
        }
        return n == 3;
    }

    private static boolean sourceMaskOverlap(int n, int n2, short[] sArray, int n3, int n4, short[] sArray2) {
        return n + sArray[0] + sArray[2] >= n3 + sArray2[0] && n + sArray[0] <= n3 + sArray2[0] + sArray2[2] && n2 + sArray[1] <= n4 + sArray2[1] + sArray2[3] && n2 + sArray[1] + sArray[3] >= n4 + sArray2[1];
    }

    private MovementStep resolveTerrainStep(int n, int n2, int n3, int n4, MapBounds mapBounds, TerrainLookup terrainLookup, boolean bl) {
        int n5 = mapBounds.actorHalfSize;
        int n6 = n - n5;
        int n7 = n + n5 - 1;
        int n8 = n2 - n5;
        int n9 = n2 + n5 - 1;
        int n10 = n5 * 2;
        switch (n3) {
            case 2: {
                int n11 = n8 - n4;
                if (WorldEngine.outside(mapBounds, n, n11)) {
                    return MovementStep.blocked();
                }
                return this.resolveLeadingEdge(terrainLookup.terrainAt(n6, n11), terrainLookup.terrainAt(n7, n11), terrainLookup.terrainAt(n, n11), terrainLookup.terrainAt(n - n10, n11), terrainLookup.terrainAt(n + n10, n11), terrainLookup.terrainAt(n - n10, n2), terrainLookup.terrainAt(n + n10, n2), 3, 1, n3, n4, bl);
            }
            case 0: {
                int n12 = n9 + n4;
                if (WorldEngine.outside(mapBounds, n, n12)) {
                    return MovementStep.blocked();
                }
                return this.resolveLeadingEdge(terrainLookup.terrainAt(n6, n12), terrainLookup.terrainAt(n7, n12), terrainLookup.terrainAt(n, n12), terrainLookup.terrainAt(n6 - n10, n12), terrainLookup.terrainAt(n7 + n10, n12), terrainLookup.terrainAt(n - n10, n2), terrainLookup.terrainAt(n + n10, n2), 3, 1, n3, n4, bl);
            }
            case 3: {
                int n13 = n6 - n4;
                if (WorldEngine.outside(mapBounds, n13, n2)) {
                    return MovementStep.blocked();
                }
                return this.resolveLeadingEdge(terrainLookup.terrainAt(n13, n8), terrainLookup.terrainAt(n13, n9), terrainLookup.terrainAt(n13, n2), terrainLookup.terrainAt(n13, n8 - n10), terrainLookup.terrainAt(n13, n9 + n10), terrainLookup.terrainAt(n, n2 - n10), terrainLookup.terrainAt(n, n2 + n10), 2, 0, n3, n4, bl);
            }
            case 1: {
                int n14 = n7 + n4;
                if (WorldEngine.outside(mapBounds, n14, n2)) {
                    return MovementStep.blocked();
                }
                return this.resolveLeadingEdge(terrainLookup.terrainAt(n14, n8), terrainLookup.terrainAt(n14, n9), terrainLookup.terrainAt(n14, n2), terrainLookup.terrainAt(n14, n8 - n10), terrainLookup.terrainAt(n14, n9 + n10), terrainLookup.terrainAt(n, n2 - n10), terrainLookup.terrainAt(n, n2 + n10), 2, 0, n3, n4, bl);
            }
        }
        return MovementStep.blocked();
    }

    private MovementStep resolveLeadingEdge(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, boolean bl) {
        boolean bl2 = WorldEngine.passable(n, bl);
        boolean bl3 = WorldEngine.passable(n2, bl);
        if (!bl2 && !bl3) {
            if (!WorldEngine.passable(n4, bl)) {
                return WorldEngine.slideStep(n5, n9, bl);
            }
            if (!WorldEngine.passable(n5, bl)) {
                return WorldEngine.slideStep(n4, n8, bl);
            }
            if (WorldEngine.passable(n7, bl)) {
                return WorldEngine.slideStep(n5, n9, bl);
            }
            if (WorldEngine.passable(n6, bl)) {
                return WorldEngine.slideStep(n4, n8, bl);
            }
            return MovementStep.blocked();
        }
        if (!bl2) {
            return WorldEngine.slideStep(n2, n9, bl);
        }
        if (!bl3) {
            return WorldEngine.slideStep(n, n8, bl);
        }
        if (!WorldEngine.passable(n3, bl)) {
            return MovementStep.blocked();
        }
        return MovementStep.allowed(n10, n11);
    }

    private static MovementStep slideStep(int n, int n2, boolean bl) {
        return WorldEngine.passable(n, bl) ? MovementStep.allowed(n2, 4) : MovementStep.blocked();
    }

    private static boolean passable(int n, boolean bl) {
        if (n == 1) {
            return false;
        }
        return n != 2 || bl;
    }

    private static boolean outside(MapBounds mapBounds, int n, int n2) {
        return mapBounds.present && (n <= 0 || n >= mapBounds.widthPixels || n2 <= 0 || n2 >= mapBounds.heightPixels);
    }

    public static final class MovementState {
        public final int x;
        public final int y;
        public final int direction;
        public final int configuredSpeed;
        public final MovementMode movementMode;

        public MovementState(int n, int n2, int n3, int n4) {
            this(n, n2, n3, n4, MovementMode.NORMAL);
        }

        public MovementState(int n, int n2, int n3, int n4, MovementMode movementMode) {
            this.x = n;
            this.y = n2;
            this.direction = n3;
            this.configuredSpeed = n4;
            this.movementMode = movementMode == null ? MovementMode.NORMAL : movementMode;
        }
    }

    public static final class MovementInput {
        public final boolean up;
        public final boolean down;
        public final boolean left;
        public final boolean right;

        public MovementInput(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
            this.up = bl;
            this.down = bl2;
            this.left = bl3;
            this.right = bl4;
        }
    }

    public static final class MovementResult {
        public final int x;
        public final int y;
        public final int direction;
        public final boolean movementIntent;
        public final boolean moved;

        public MovementResult(int n, int n2, int n3, boolean bl, boolean bl2) {
            this.x = n;
            this.y = n2;
            this.direction = n3;
            this.movementIntent = bl;
            this.moved = bl2;
        }
    }

    public static enum MovementMode {
        NORMAL,
        HAI_AU_FLIGHT;

    }

    public static final class MapBounds {
        public final boolean present;
        public final int widthPixels;
        public final int heightPixels;
        public final int actorHalfSize;

        public MapBounds(boolean bl, int n, int n2, int n3) {
            this.present = bl;
            this.widthPixels = n;
            this.heightPixels = n2;
            this.actorHalfSize = n3;
        }
    }

    public static interface ActorLookup {
        public short[] playerCollisionMask();

        public int actorCount();

        public ActorSnapshot actorAt(int var1);
    }

    public static interface BadgeLookup {
        public boolean achieved(int var1);
    }

    public static interface TerrainLookup {
        public int terrainAt(int var1, int var2);
    }

    private static final class MovementStep {
        private final boolean allowed;
        private final int direction;
        private final int speed;

        private MovementStep(boolean bl, int n, int n2) {
            this.allowed = bl;
            this.direction = n;
            this.speed = n2;
        }

        private static MovementStep blocked() {
            return new MovementStep(false, -1, 0);
        }

        private static MovementStep allowed(int n, int n2) {
            return new MovementStep(true, n, n2);
        }
    }

    public static final class ActorSnapshot {
        public final boolean available;
        public final boolean visible;
        public final int sourceKind;
        public final int sourceBehavior;
        public final int x;
        public final int y;
        public final short[] collisionMask;

        public ActorSnapshot(boolean bl, boolean bl2, int n, int n2, int n3, int n4, short[] sArray) {
            this.available = bl;
            this.visible = bl2;
            this.sourceKind = n;
            this.sourceBehavior = n2;
            this.x = n3;
            this.y = n4;
            this.collisionMask = sArray;
        }

        public static ActorSnapshot missing() {
            return new ActorSnapshot(false, false, -1, -1, 0, 0, null);
        }
    }
}

