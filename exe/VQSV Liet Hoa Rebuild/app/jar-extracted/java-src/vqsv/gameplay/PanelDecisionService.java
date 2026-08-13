/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.Map;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.BagItemState;
import vqsv.inventory.SpecialRewardEngine;
import vqsv.inventory.SpecialRewardState;
import vqsv.progression.RideProgression;

public final class PanelDecisionService {
    private static final int AVOID_FORBIDDEN_SCENE = 3;
    private static final int AVOID_FORBIDDEN_ROOM = 7;
    private final BagInventoryEngine bagEngine = new BagInventoryEngine();
    private final SpecialRewardEngine specialRewardEngine = new SpecialRewardEngine();

    public AvoidMonsterResult useAvoidMonsterItem(AvoidMonsterPort avoidMonsterPort, int n, int n2, int n3, int n4, int n5, Map<Integer, BagItemState> map, Map<Integer, SpecialRewardState> map2) {
        int n6 = avoidMonsterPort.ticks();
        if (n6 > 0) {
            return AvoidMonsterResult.alreadyActive(n3, n6, this.bagEngine.count(map, n3));
        }
        if (n == 3 && n2 == 7) {
            return AvoidMonsterResult.forbidden(n3, n6, this.bagEngine.count(map, n3));
        }
        if (!this.bagEngine.canRemove(map, n3, 1)) {
            return AvoidMonsterResult.missingItem(n3, n6);
        }
        BagInventoryEngine.Mutation mutation = this.bagEngine.remove(map, n3, 1);
        avoidMonsterPort.activate(n4);
        SpecialRewardState specialRewardState = map2.computeIfAbsent(n5, SpecialRewardState::new);
        SpecialRewardEngine.Mutation mutation2 = this.specialRewardEngine.stackDirect(specialRewardState, 1);
        return AvoidMonsterResult.applied(n3, n6, avoidMonsterPort.ticks(), mutation.before, this.bagEngine.count(map, n3), mutation2.stackBefore, mutation2.stackAfter);
    }

    public RideResult selectRide(RideProgression rideProgression, int n, boolean bl) {
        int n2 = rideProgression.activeIndex;
        int n3 = rideProgression.playerMoveSpeed;
        RideProgression.SelectionOutcome selectionOutcome = rideProgression.selectionOutcome(n, bl);
        if (selectionOutcome == RideProgression.SelectionOutcome.LOCKED) {
            return RideResult.unchanged(RideOutcome.LOCKED, n, n2, n3);
        }
        if (selectionOutcome == RideProgression.SelectionOutcome.BLOCKED) {
            return RideResult.unchanged(RideOutcome.BLOCKED, n, n2, n3);
        }
        rideProgression.select(n);
        return new RideResult(RideOutcome.SELECTED, n, n2, rideProgression.activeIndex, n3, rideProgression.playerMoveSpeed);
    }

    public AvoidMonsterRoute routeAvoidMonster(AvoidMonsterResult avoidMonsterResult) {
        if (avoidMonsterResult.outcome == AvoidMonsterOutcome.ALREADY_ACTIVE) {
            return new AvoidMonsterRoute(AvoidMonsterRouteOutcome.ALREADY_ACTIVE_WARNING, 13, false);
        }
        if (avoidMonsterResult.outcome == AvoidMonsterOutcome.FORBIDDEN_LOCATION) {
            return new AvoidMonsterRoute(AvoidMonsterRouteOutcome.FORBIDDEN_LOCATION_WARNING, 14, false);
        }
        if (avoidMonsterResult.outcome == AvoidMonsterOutcome.APPLIED) {
            return new AvoidMonsterRoute(AvoidMonsterRouteOutcome.SUCCESS_WARNING, 15, true);
        }
        return new AvoidMonsterRoute(AvoidMonsterRouteOutcome.MISSING_ITEM_NO_UI, 0, false);
    }

    public RideRoute routeRide(RideResult rideResult) {
        if (rideResult.outcome == RideOutcome.LOCKED) {
            return new RideRoute(RideRouteOutcome.LOCKED_WARNING, 1, false, false);
        }
        if (rideResult.outcome == RideOutcome.BLOCKED) {
            return new RideRoute(RideRouteOutcome.BLOCKED_WARNING, 2, false, false);
        }
        return new RideRoute(RideRouteOutcome.SELECTED_CLOSE, 0, true, true);
    }

    public TaskOptionResult resolveTaskOption(int n, int n2) {
        if (n < 0) {
            return new TaskOptionResult(TaskOptionOutcome.CLOSE_ONLY, n, n2);
        }
        return new TaskOptionResult(n2 == 0 ? TaskOptionOutcome.ACCEPT : TaskOptionOutcome.DECLINE, n, n2);
    }

    public RecordAccessResult recordAccess(Map<Integer, SpecialRewardState> map, int n) {
        SpecialRewardState specialRewardState = map.get(n);
        int n2 = this.specialRewardEngine.unlocked(specialRewardState) ? 1 : 0;
        return new RecordAccessResult(n2 > 0 ? RecordAccessOutcome.READY : RecordAccessOutcome.LOCKED, n, n2);
    }

    public static interface AvoidMonsterPort {
        public int ticks();

        public void activate(int var1);
    }

    public static final class AvoidMonsterResult {
        public final AvoidMonsterOutcome outcome;
        public final int itemId;
        public final int ticksBefore;
        public final int ticksAfter;
        public final int inventoryBefore;
        public final int inventoryAfter;
        public final int rewardStackBefore;
        public final int rewardStackAfter;

        private AvoidMonsterResult(AvoidMonsterOutcome avoidMonsterOutcome, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.outcome = avoidMonsterOutcome;
            this.itemId = n;
            this.ticksBefore = n2;
            this.ticksAfter = n3;
            this.inventoryBefore = n4;
            this.inventoryAfter = n5;
            this.rewardStackBefore = n6;
            this.rewardStackAfter = n7;
        }

        private static AvoidMonsterResult alreadyActive(int n, int n2, int n3) {
            return AvoidMonsterResult.unchanged(AvoidMonsterOutcome.ALREADY_ACTIVE, n, n2, n3);
        }

        private static AvoidMonsterResult forbidden(int n, int n2, int n3) {
            return AvoidMonsterResult.unchanged(AvoidMonsterOutcome.FORBIDDEN_LOCATION, n, n2, n3);
        }

        private static AvoidMonsterResult missingItem(int n, int n2) {
            return AvoidMonsterResult.unchanged(AvoidMonsterOutcome.MISSING_ITEM, n, n2, 0);
        }

        private static AvoidMonsterResult applied(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            return new AvoidMonsterResult(AvoidMonsterOutcome.APPLIED, n, n2, n3, n4, n5, n6, n7);
        }

        private static AvoidMonsterResult unchanged(AvoidMonsterOutcome avoidMonsterOutcome, int n, int n2, int n3) {
            return new AvoidMonsterResult(avoidMonsterOutcome, n, n2, n2, n3, n3, -1, -1);
        }
    }

    public static enum RideOutcome {
        LOCKED,
        BLOCKED,
        SELECTED;

    }

    public static final class RideResult {
        public final RideOutcome outcome;
        public final int rideIndex;
        public final int activeBefore;
        public final int activeAfter;
        public final int speedBefore;
        public final int speedAfter;

        private RideResult(RideOutcome rideOutcome, int n, int n2, int n3, int n4, int n5) {
            this.outcome = rideOutcome;
            this.rideIndex = n;
            this.activeBefore = n2;
            this.activeAfter = n3;
            this.speedBefore = n4;
            this.speedAfter = n5;
        }

        private static RideResult unchanged(RideOutcome rideOutcome, int n, int n2, int n3) {
            return new RideResult(rideOutcome, n, n2, n2, n3, n3);
        }
    }

    public static enum AvoidMonsterOutcome {
        ALREADY_ACTIVE,
        FORBIDDEN_LOCATION,
        MISSING_ITEM,
        APPLIED;

    }

    public static final class AvoidMonsterRoute {
        public final AvoidMonsterRouteOutcome outcome;
        public final int bagMessageMode;
        public final boolean clampSelection;

        private AvoidMonsterRoute(AvoidMonsterRouteOutcome avoidMonsterRouteOutcome, int n, boolean bl) {
            this.outcome = avoidMonsterRouteOutcome;
            this.bagMessageMode = n;
            this.clampSelection = bl;
        }
    }

    public static enum AvoidMonsterRouteOutcome {
        ALREADY_ACTIVE_WARNING,
        FORBIDDEN_LOCATION_WARNING,
        MISSING_ITEM_NO_UI,
        SUCCESS_WARNING;

    }

    public static final class RideRoute {
        public final RideRouteOutcome outcome;
        public final int messageMode;
        public final boolean closePanel;
        public final boolean resetPlayerMode;

        private RideRoute(RideRouteOutcome rideRouteOutcome, int n, boolean bl, boolean bl2) {
            this.outcome = rideRouteOutcome;
            this.messageMode = n;
            this.closePanel = bl;
            this.resetPlayerMode = bl2;
        }
    }

    public static enum RideRouteOutcome {
        LOCKED_WARNING,
        BLOCKED_WARNING,
        SELECTED_CLOSE;

    }

    public static final class TaskOptionResult {
        public final TaskOptionOutcome outcome;
        public final int branchTaskId;
        public final int result;

        private TaskOptionResult(TaskOptionOutcome taskOptionOutcome, int n, int n2) {
            this.outcome = taskOptionOutcome;
            this.branchTaskId = n;
            this.result = n2;
        }
    }

    public static enum TaskOptionOutcome {
        CLOSE_ONLY,
        ACCEPT,
        DECLINE;

    }

    public static final class RecordAccessResult {
        public final RecordAccessOutcome outcome;
        public final int requiredItemId;
        public final int itemCount;

        private RecordAccessResult(RecordAccessOutcome recordAccessOutcome, int n, int n2) {
            this.outcome = recordAccessOutcome;
            this.requiredItemId = n;
            this.itemCount = n2;
        }
    }

    public static enum RecordAccessOutcome {
        LOCKED,
        READY;

    }
}

