/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public final class WorldEventEngine {
    public PostGroup6Route resolvePostGroup6Route(int n, int n2) {
        if (n == 1) {
            switch (n2) {
                case 0: {
                    return PostGroup6Route.ROOM_0;
                }
                case 1: {
                    return PostGroup6Route.ROOM_1;
                }
                case 2: {
                    return PostGroup6Route.ROOM_2;
                }
                case 3: {
                    return PostGroup6Route.ROOM_3;
                }
                case 4: {
                    return PostGroup6Route.ROOM_4;
                }
                case 5: {
                    return PostGroup6Route.ROOM_5;
                }
                case 6: {
                    return PostGroup6Route.ROOM_6;
                }
            }
            return PostGroup6Route.FALLBACK;
        }
        if (n == 11) {
            switch (n2) {
                case 4: {
                    return PostGroup6Route.SCENE11_ROOM_4;
                }
                case 5: {
                    return PostGroup6Route.SCENE11_ROOM_5;
                }
                case 6: {
                    return PostGroup6Route.SCENE11_ROOM_6;
                }
                case 7: {
                    return PostGroup6Route.SCENE11_ROOM_7;
                }
            }
            return PostGroup6Route.FALLBACK;
        }
        return PostGroup6Route.FALLBACK;
    }

    public EventOutcome evaluateTrigger(EventTriggerInput eventTriggerInput) {
        if (!eventTriggerInput.gateSatisfied || !eventTriggerInput.activationRequested || !eventTriggerInput.triggerMatched || eventTriggerInput.commandType == EventCommandType.OPEN_PANEL && eventTriggerInput.panelVisible) {
            return EventOutcome.none(eventTriggerInput.actorId);
        }
        EventCommand eventCommand = eventTriggerInput.commandType == EventCommandType.OPEN_PANEL ? EventCommand.OPEN_PANEL : EventCommand.START_EVENT;
        return new EventOutcome(eventCommand, eventTriggerInput.actorId);
    }

    public DodoOutcome evaluateDodo(DodoInput dodoInput) {
        if (!dodoInput.interactionActivated) {
            return new DodoOutcome(DodoCommand.NONE);
        }
        if (!dodoInput.group7Complete && dodoInput.task0Status < 0) {
            return new DodoOutcome(DodoCommand.START_GROUP7);
        }
        if (dodoInput.task0Status == 1) {
            return new DodoOutcome(dodoInput.task0ObjectiveObtained ? DodoCommand.COMPLETE_GROUP8 : DodoCommand.OBJECTIVE_MISSING);
        }
        if (dodoInput.task0Status == 3 && dodoInput.group8Complete && !dodoInput.group9Complete && dodoInput.task1Status < 0) {
            return new DodoOutcome(DodoCommand.START_GROUP9);
        }
        return new DodoOutcome(DodoCommand.PENDING);
    }

    public ElizaOutcome evaluateEliza(ElizaInput elizaInput) {
        if (!elizaInput.interactionActivated) {
            return new ElizaOutcome(ElizaCommand.NONE);
        }
        if (elizaInput.task1Status == 1) {
            return new ElizaOutcome(elizaInput.objectiveObtained ? ElizaCommand.COMPLETE_GROUP6 : ElizaCommand.OBJECTIVE_MISSING);
        }
        if (elizaInput.task1Status == 3 && elizaInput.group6Complete && !elizaInput.group7Complete && elizaInput.task2Status < 0) {
            return new ElizaOutcome(ElizaCommand.START_GROUP7);
        }
        return new ElizaOutcome(ElizaCommand.PENDING);
    }

    public static enum PostGroup6Route {
        FALLBACK,
        ROOM_0,
        ROOM_1,
        ROOM_2,
        ROOM_3,
        ROOM_4,
        ROOM_5,
        ROOM_6,
        SCENE11_ROOM_4,
        SCENE11_ROOM_5,
        SCENE11_ROOM_6,
        SCENE11_ROOM_7;

    }

    public static final class EventTriggerInput {
        public final boolean gateSatisfied;
        public final boolean activationRequested;
        public final boolean triggerMatched;
        public final boolean panelVisible;
        public final EventCommandType commandType;
        public final int actorId;

        public EventTriggerInput(boolean bl, boolean bl2, boolean bl3, boolean bl4, EventCommandType eventCommandType, int n) {
            this.gateSatisfied = bl;
            this.activationRequested = bl2;
            this.triggerMatched = bl3;
            this.panelVisible = bl4;
            this.commandType = eventCommandType;
            this.actorId = n;
        }
    }

    public static enum EventCommandType {
        START_EVENT,
        OPEN_PANEL;

    }

    public static final class EventOutcome {
        public final EventCommand command;
        public final int actorId;

        private EventOutcome(EventCommand eventCommand, int n) {
            this.command = eventCommand;
            this.actorId = n;
        }

        private static EventOutcome none(int n) {
            return new EventOutcome(EventCommand.NONE, n);
        }
    }

    public static enum EventCommand {
        NONE,
        START_EVENT,
        OPEN_PANEL;

    }

    public static final class DodoInput {
        public final boolean interactionActivated;
        public final boolean group7Complete;
        public final boolean group8Complete;
        public final boolean group9Complete;
        public final int task0Status;
        public final int task1Status;
        public final boolean task0ObjectiveObtained;

        public DodoInput(boolean bl, boolean bl2, boolean bl3, boolean bl4, int n, int n2, boolean bl5) {
            this.interactionActivated = bl;
            this.group7Complete = bl2;
            this.group8Complete = bl3;
            this.group9Complete = bl4;
            this.task0Status = n;
            this.task1Status = n2;
            this.task0ObjectiveObtained = bl5;
        }
    }

    public static final class DodoOutcome {
        public final DodoCommand command;

        private DodoOutcome(DodoCommand dodoCommand) {
            this.command = dodoCommand;
        }
    }

    public static enum DodoCommand {
        NONE,
        START_GROUP7,
        COMPLETE_GROUP8,
        OBJECTIVE_MISSING,
        START_GROUP9,
        PENDING;

    }

    public static final class ElizaInput {
        public final boolean interactionActivated;
        public final int task1Status;
        public final int task2Status;
        public final boolean group6Complete;
        public final boolean group7Complete;
        public final boolean objectiveObtained;

        public ElizaInput(boolean bl, int n, int n2, boolean bl2, boolean bl3, boolean bl4) {
            this.interactionActivated = bl;
            this.task1Status = n;
            this.task2Status = n2;
            this.group6Complete = bl2;
            this.group7Complete = bl3;
            this.objectiveObtained = bl4;
        }
    }

    public static final class ElizaOutcome {
        public final ElizaCommand command;

        private ElizaOutcome(ElizaCommand elizaCommand) {
            this.command = elizaCommand;
        }
    }

    public static enum ElizaCommand {
        NONE,
        COMPLETE_GROUP6,
        OBJECTIVE_MISSING,
        START_GROUP7,
        PENDING;

    }
}

