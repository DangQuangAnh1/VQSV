/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle;

public final class BattleFlowEngine {
    public DispatchResult decideDispatch(DispatchInput dispatchInput) {
        if (!dispatchInput.playerAlive) {
            return new DispatchResult(DispatchCommand.PLAYER_DEFEATED, PriorityReason.PLAYER_DEFEATED);
        }
        if (!dispatchInput.enemyAlive) {
            return new DispatchResult(DispatchCommand.ENEMY_DEFEATED, PriorityReason.ENEMY_DEFEATED);
        }
        if (dispatchInput.kidnappingBattle) {
            return new DispatchResult(DispatchCommand.ENEMY_TURN, PriorityReason.KIDNAPPING);
        }
        if (!dispatchInput.enemyActionThisRound && !dispatchInput.playerActionThisRound && (dispatchInput.playerHeldItem7 || dispatchInput.enemyHeldItem7)) {
            boolean bl = dispatchInput.playerHeldItem7 || !dispatchInput.enemyHeldItem7;
            return new DispatchResult(bl ? DispatchCommand.PLAYER_TURN : DispatchCommand.ENEMY_TURN, PriorityReason.HELD_ITEM7);
        }
        if (!dispatchInput.enemyActionThisRound && !dispatchInput.playerActionThisRound && dispatchInput.enemySpeed > dispatchInput.playerSpeed) {
            return new DispatchResult(DispatchCommand.ENEMY_TURN, PriorityReason.SPEED);
        }
        if (!dispatchInput.playerActionThisRound) {
            return new DispatchResult(DispatchCommand.PLAYER_TURN, PriorityReason.PLAYER_REMAINING_ACTION);
        }
        if (!dispatchInput.enemyActionThisRound) {
            return new DispatchResult(DispatchCommand.ENEMY_TURN, PriorityReason.ENEMY_REMAINING_ACTION);
        }
        return new DispatchResult(DispatchCommand.RESET_ROUND, PriorityReason.ROUND_COMPLETE);
    }

    public CommandResult decideCommand(CommandInput commandInput) {
        switch (commandInput.commandIndex) {
            case 0: {
                return new CommandResult(CommandOutcome.OPEN_SKILL_LIST);
            }
            case 1: {
                return new CommandResult(commandInput.catchForbidden ? CommandOutcome.WARN_CATCH_FORBIDDEN : CommandOutcome.OPEN_CATCH_LIST);
            }
            case 2: {
                return new CommandResult(commandInput.playerBound ? CommandOutcome.WARN_ITEM_BOUND : CommandOutcome.OPEN_ITEM_LIST);
            }
            case 3: {
                return new CommandResult(commandInput.playerBound ? CommandOutcome.WARN_PET_BOUND : CommandOutcome.OPEN_PET_LIST);
            }
            case 4: {
                return new CommandResult(CommandOutcome.OPEN_SHOP);
            }
            case 5: {
                return new CommandResult(commandInput.playerBound ? CommandOutcome.WARN_RUN_BOUND : CommandOutcome.ENTER_RUN);
            }
        }
        return new CommandResult(CommandOutcome.RESET_INVALID_COMMAND);
    }

    public RunResult decideRun(RunInput runInput) {
        if (runInput.battleModeRestricted) {
            return new RunResult(RunOutcome.WARN_RUN_NOT_ALLOWED);
        }
        return new RunResult(RunOutcome.RUN_SUCCESS);
    }

    public BranchResult decideBranch(BranchInput branchInput) {
        if (branchInput.resultIndex < 0 || branchInput.branchTargets.length == 0) {
            return new BranchResult(-1);
        }
        int n = Math.max(0, branchInput.resultIndex);
        if (n >= branchInput.branchTargets.length) {
            n = branchInput.branchTargets.length - 1;
        }
        return new BranchResult(branchInput.branchTargets[n]);
    }

    public DefeatResult decideDefeatContinuation(DefeatInput defeatInput) {
        if (defeatInput.playerSide) {
            return new DefeatResult(defeatInput.playerHasLivingReserve ? DefeatOutcome.FORCE_PLAYER_SWITCH : DefeatOutcome.PLAYER_LOST, -1);
        }
        for (int i = Math.max(0, defeatInput.activeEnemyIndex + 1); i < defeatInput.enemyAlive.length; ++i) {
            if (!defeatInput.enemyAlive[i]) continue;
            return new DefeatResult(DefeatOutcome.REPLACE_ENEMY, i);
        }
        return new DefeatResult(DefeatOutcome.ENEMY_PARTY_DEFEATED, -1);
    }

    public WarningResumeResult decideWarningResume(WarningResumeInput warningResumeInput) {
        switch (warningResumeInput.returnStateId) {
            case 20: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_COMMAND);
            }
            case 6: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_TARGET_SELECT);
            }
            case 21: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_CATCH_LIST);
            }
            case 3: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_SKILL_LIST);
            }
            case 4: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_ITEM_LIST);
            }
            case 16: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_ITEM_TARGET);
            }
            case 5: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_PET_SWITCH);
            }
            case 11: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_SHOP);
            }
            case 1: {
                return new WarningResumeResult(WarningResumeOutcome.RETURN_DISPATCH);
            }
        }
        return new WarningResumeResult(WarningResumeOutcome.RETURN_COMMAND);
    }

    public static final class DispatchInput {
        public final boolean playerAlive;
        public final boolean enemyAlive;
        public final boolean kidnappingBattle;
        public final boolean playerActionThisRound;
        public final boolean enemyActionThisRound;
        public final boolean playerHeldItem7;
        public final boolean enemyHeldItem7;
        public final int playerSpeed;
        public final int enemySpeed;

        public DispatchInput(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7, int n, int n2) {
            this.playerAlive = bl;
            this.enemyAlive = bl2;
            this.kidnappingBattle = bl3;
            this.playerActionThisRound = bl4;
            this.enemyActionThisRound = bl5;
            this.playerHeldItem7 = bl6;
            this.enemyHeldItem7 = bl7;
            this.playerSpeed = n;
            this.enemySpeed = n2;
        }
    }

    public static final class DispatchResult {
        public final DispatchCommand command;
        public final PriorityReason reason;

        private DispatchResult(DispatchCommand dispatchCommand, PriorityReason priorityReason) {
            this.command = dispatchCommand;
            this.reason = priorityReason;
        }
    }

    public static enum DispatchCommand {
        PLAYER_DEFEATED,
        ENEMY_DEFEATED,
        PLAYER_TURN,
        ENEMY_TURN,
        RESET_ROUND;

    }

    public static enum PriorityReason {
        PLAYER_DEFEATED,
        ENEMY_DEFEATED,
        KIDNAPPING,
        HELD_ITEM7,
        SPEED,
        PLAYER_REMAINING_ACTION,
        ENEMY_REMAINING_ACTION,
        ROUND_COMPLETE;

    }

    public static final class CommandInput {
        public final int commandIndex;
        public final boolean catchForbidden;
        public final boolean playerBound;

        public CommandInput(int n, boolean bl, boolean bl2) {
            this.commandIndex = n;
            this.catchForbidden = bl;
            this.playerBound = bl2;
        }
    }

    public static final class CommandResult {
        public final CommandOutcome outcome;

        private CommandResult(CommandOutcome commandOutcome) {
            this.outcome = commandOutcome;
        }
    }

    public static enum CommandOutcome {
        OPEN_SKILL_LIST,
        WARN_CATCH_FORBIDDEN,
        OPEN_CATCH_LIST,
        WARN_ITEM_BOUND,
        OPEN_ITEM_LIST,
        WARN_PET_BOUND,
        OPEN_PET_LIST,
        OPEN_SHOP,
        WARN_RUN_BOUND,
        ENTER_RUN,
        RESET_INVALID_COMMAND;

    }

    public static final class RunInput {
        public final boolean battleModeRestricted;

        public RunInput(boolean bl) {
            this.battleModeRestricted = bl;
        }
    }

    public static final class RunResult {
        public final RunOutcome outcome;

        private RunResult(RunOutcome runOutcome) {
            this.outcome = runOutcome;
        }
    }

    public static enum RunOutcome {
        WARN_RUN_NOT_ALLOWED,
        RUN_SUCCESS;

    }

    public static final class BranchInput {
        public final int resultIndex;
        public final int[] branchTargets;

        public BranchInput(int n, int[] nArray) {
            this.resultIndex = n;
            this.branchTargets = nArray;
        }
    }

    public static final class BranchResult {
        public final int branchTarget;

        private BranchResult(int n) {
            this.branchTarget = n;
        }
    }

    public static final class DefeatInput {
        public final boolean playerSide;
        public final boolean playerHasLivingReserve;
        public final int activeEnemyIndex;
        public final boolean[] enemyAlive;

        public DefeatInput(boolean bl, boolean bl2, int n, boolean[] blArray) {
            this.playerSide = bl;
            this.playerHasLivingReserve = bl2;
            this.activeEnemyIndex = n;
            this.enemyAlive = blArray;
        }
    }

    public static final class DefeatResult {
        public final DefeatOutcome outcome;
        public final int replacementIndex;

        private DefeatResult(DefeatOutcome defeatOutcome, int n) {
            this.outcome = defeatOutcome;
            this.replacementIndex = n;
        }
    }

    public static enum DefeatOutcome {
        FORCE_PLAYER_SWITCH,
        PLAYER_LOST,
        REPLACE_ENEMY,
        ENEMY_PARTY_DEFEATED;

    }

    public static final class WarningResumeInput {
        public final int returnStateId;

        public WarningResumeInput(int n) {
            this.returnStateId = n;
        }
    }

    public static final class WarningResumeResult {
        public final WarningResumeOutcome outcome;

        private WarningResumeResult(WarningResumeOutcome warningResumeOutcome) {
            this.outcome = warningResumeOutcome;
        }
    }

    public static enum WarningResumeOutcome {
        RETURN_COMMAND,
        RETURN_TARGET_SELECT,
        RETURN_CATCH_LIST,
        RETURN_SKILL_LIST,
        RETURN_ITEM_LIST,
        RETURN_ITEM_TARGET,
        RETURN_PET_SWITCH,
        RETURN_SHOP,
        RETURN_DISPATCH;

    }
}

