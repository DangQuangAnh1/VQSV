/*
 * Decompiled with CFR 0.152.
 */
package vqsv.quest;

import java.util.List;
import vqsv.quest.BranchTask;
import vqsv.quest.QuestMarker;

public final class QuestEngine {
    public TaskMutation unlockOrUpdate(List<BranchTask> list, int n, int n2) {
        for (BranchTask branchTask : list) {
            if (branchTask.taskId != n) continue;
            branchTask.status = n2;
            return new TaskMutation(TaskMutationType.UPDATED, n, n2, list.size());
        }
        list.add(new BranchTask(n, n2));
        return new TaskMutation(TaskMutationType.ADDED, n, n2, list.size());
    }

    public TaskMutation complete(List<BranchTask> list, int n) {
        for (BranchTask branchTask : list) {
            if (branchTask.taskId != n) continue;
            branchTask.status = 3;
            return new TaskMutation(TaskMutationType.COMPLETED_EXISTING, n, 3, list.size());
        }
        list.add(new BranchTask(n, 3));
        return new TaskMutation(TaskMutationType.COMPLETED_ADDED, n, 3, list.size());
    }

    public int status(List<BranchTask> list, int n) {
        for (BranchTask branchTask : list) {
            if (branchTask.taskId != n) continue;
            return branchTask.status;
        }
        return -1;
    }

    public MarkerDecision decideMarker(MarkerInput markerInput) {
        if (markerInput.sceneId == 2 && markerInput.roomIndex == 1) {
            return this.decideScene2Room1(markerInput);
        }
        if (markerInput.sceneId != 1 || markerInput.roomIndex != 0) {
            return new MarkerDecision(MarkerOutcome.SKIPPED_OTHER_ROOM, null, markerInput.objectiveReady);
        }
        if (markerInput.task0Status == 3) {
            if (markerInput.room0Group8Complete) {
                if (markerInput.task1Status == 1) {
                    return new MarkerDecision(MarkerOutcome.ROOM0_TASK1_ACCEPTED_CLEAR, null, markerInput.objectiveReady);
                }
                if (markerInput.task1Status == 3) {
                    return new MarkerDecision(MarkerOutcome.ROOM0_TASK1_COMPLETED_CLEAR, null, markerInput.objectiveReady);
                }
                return new MarkerDecision(MarkerOutcome.ROOM0_TASK1_AVAILABLE, new QuestMarker(35, 7, "bqTask ap[1]=[1,0,9] opcode43 available branch task1"), markerInput.objectiveReady);
            }
            return new MarkerDecision(MarkerOutcome.ROOM0_TASK0_COMPLETED_CLEAR, null, markerInput.objectiveReady);
        }
        if (markerInput.task0Status == 1) {
            return new MarkerDecision(MarkerOutcome.ROOM0_TASK0_ACTIVE, new QuestMarker(35, markerInput.task0ObjectiveReady ? 1 : 15, markerInput.task0ObjectiveReady ? "bqTask aq[0]=[1,0,8] ready branch task0 objective species23" : "bqTask aq[0]=[1,0,8] active branch task"), markerInput.objectiveReady);
        }
        if (markerInput.room0PrerequisiteComplete) {
            return new MarkerDecision(MarkerOutcome.ROOM0_TASK0_AVAILABLE, new QuestMarker(35, 7, "bqTask ap[0]=[1,0,7] opcode43 available branch task"), markerInput.objectiveReady);
        }
        return new MarkerDecision(MarkerOutcome.ROOM0_NO_MARKER, null, markerInput.objectiveReady);
    }

    private MarkerDecision decideScene2Room1(MarkerInput markerInput) {
        if (markerInput.task1Status == 1) {
            int n = markerInput.objectiveReady ? 1 : 15;
            return new MarkerDecision(MarkerOutcome.SCENE2_TASK1_ACTIVE, new QuestMarker(73, n, markerInput.objectiveReady ? "bqTask aq[1]=[2,1,6] ready branch task1 objective species68" : "bqTask aq[1]=[2,1,6] active branch task1"), markerInput.objectiveReady);
        }
        if (markerInput.task1Status == 3) {
            if (markerInput.scene2Group6Complete && !markerInput.scene2Group7Complete && markerInput.task2Status < 0) {
                return new MarkerDecision(MarkerOutcome.SCENE2_TASK2_AVAILABLE, new QuestMarker(73, 7, "bqTask ap[2]=[2,1,7] opcode43 available branch task2"), markerInput.objectiveReady);
            }
            if (markerInput.task2Status == 1) {
                return new MarkerDecision(MarkerOutcome.SCENE2_TASK2_ACCEPTED_CLEAR, null, markerInput.objectiveReady);
            }
            return new MarkerDecision(MarkerOutcome.SCENE2_TASK1_COMPLETED_CLEAR, null, markerInput.objectiveReady);
        }
        return new MarkerDecision(MarkerOutcome.SCENE2_TASK1_UNAVAILABLE, null, markerInput.objectiveReady);
    }

    public static final class TaskMutation {
        public final TaskMutationType type;
        public final int taskId;
        public final int status;
        public final int taskCount;

        private TaskMutation(TaskMutationType taskMutationType, int n, int n2, int n3) {
            this.type = taskMutationType;
            this.taskId = n;
            this.status = n2;
            this.taskCount = n3;
        }
    }

    public static enum TaskMutationType {
        ADDED,
        UPDATED,
        COMPLETED_EXISTING,
        COMPLETED_ADDED;

    }

    public static final class MarkerInput {
        public final int sceneId;
        public final int roomIndex;
        public final int task0Status;
        public final int task1Status;
        public final int task2Status;
        public final boolean room0Group8Complete;
        public final boolean room0PrerequisiteComplete;
        public final boolean scene2Group6Complete;
        public final boolean scene2Group7Complete;
        public final boolean task0ObjectiveReady;
        public final boolean objectiveReady;

        public MarkerInput(int n, int n2, int n3, int n4, int n5, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.task0Status = n3;
            this.task1Status = n4;
            this.task2Status = n5;
            this.room0Group8Complete = bl;
            this.room0PrerequisiteComplete = bl2;
            this.scene2Group6Complete = bl3;
            this.scene2Group7Complete = bl4;
            this.task0ObjectiveReady = bl5;
            this.objectiveReady = bl6;
        }
    }

    public static final class MarkerDecision {
        public final MarkerOutcome outcome;
        public final QuestMarker marker;
        public final boolean objectiveReady;

        private MarkerDecision(MarkerOutcome markerOutcome, QuestMarker questMarker, boolean bl) {
            this.outcome = markerOutcome;
            this.marker = questMarker;
            this.objectiveReady = bl;
        }
    }

    public static enum MarkerOutcome {
        SKIPPED_OTHER_ROOM,
        ROOM0_TASK1_ACCEPTED_CLEAR,
        ROOM0_TASK1_COMPLETED_CLEAR,
        ROOM0_TASK1_AVAILABLE,
        ROOM0_TASK0_COMPLETED_CLEAR,
        ROOM0_TASK0_ACTIVE,
        ROOM0_TASK0_AVAILABLE,
        ROOM0_NO_MARKER,
        SCENE2_TASK1_ACTIVE,
        SCENE2_TASK2_AVAILABLE,
        SCENE2_TASK2_ACCEPTED_CLEAR,
        SCENE2_TASK1_COMPLETED_CLEAR,
        SCENE2_TASK1_UNAVAILABLE;

    }
}

