/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle;

public final class BattleActionEngine {
    public ActiveGateResult decideActiveGate(ActiveGateInput activeGateInput) {
        if (!activeGateInput.hasUnit || activeGateInput.alreadyProcessed) {
            return new ActiveGateResult(ActiveGateOutcome.SKIP, false);
        }
        return new ActiveGateResult(ActiveGateOutcome.CONTINUE, false);
    }

    public ActiveOrderResult planActiveOrder(ActiveOrderInput activeOrderInput) {
        int[] nArray;
        int n = 0;
        for (int i = 0; i < activeOrderInput.effectIds.length; ++i) {
            nArray = activeOrderInput.effectIds[i];
            if (nArray == null) continue;
            for (int j = 0; j < nArray.length; ++j) {
                if (nArray[j] < 0) continue;
                ++n;
            }
        }
        int[] nArray2 = new int[n];
        nArray = new int[n];
        int[] nArray3 = new int[n];
        int n2 = 0;
        for (int i = 0; i < activeOrderInput.effectIds.length; ++i) {
            int[] nArray4 = activeOrderInput.effectIds[i];
            if (nArray4 == null) continue;
            for (int j = 0; j < nArray4.length; ++j) {
                int n3 = nArray4[j];
                if (n3 < 0) continue;
                nArray2[n2] = i;
                nArray[n2] = n3;
                nArray3[n2] = j;
                ++n2;
            }
        }
        return new ActiveOrderResult(n == 0 ? ActiveOrderOutcome.EMPTY : ActiveOrderOutcome.READY, nArray2, nArray, nArray3);
    }

    public ActiveEntryResult decideActiveEntry(ActiveEntryInput activeEntryInput) {
        if (!activeEntryInput.stillActive) {
            return new ActiveEntryResult(ActiveEntryOutcome.SKIP_INACTIVE);
        }
        return new ActiveEntryResult(this.needsActiveVisual(activeEntryInput.bank, activeEntryInput.effectId) ? ActiveEntryOutcome.START_VISUAL : ActiveEntryOutcome.APPLY_WITHOUT_VISUAL);
    }

    public ActiveFinishResult decideActiveFinish(ActiveFinishInput activeFinishInput) {
        if (!activeFinishInput.unitPresent) {
            return new ActiveFinishResult(ActiveFinishOutcome.RETURN_DISPATCH);
        }
        if (!activeFinishInput.unitAlive) {
            return new ActiveFinishResult(ActiveFinishOutcome.HANDLE_DEFEAT);
        }
        if (!activeFinishInput.fullQueueComplete) {
            return new ActiveFinishResult(ActiveFinishOutcome.RETURN_DISPATCH);
        }
        if (!activeFinishInput.playerSide) {
            return new ActiveFinishResult(ActiveFinishOutcome.ENEMY_SELECT_EXECUTE);
        }
        return new ActiveFinishResult(activeFinishInput.playerConfused ? ActiveFinishOutcome.PLAYER_SELECT_EXECUTE : ActiveFinishOutcome.PLAYER_COMMAND);
    }

    public int activeSegmentDuration(ActiveSegmentInput activeSegmentInput) {
        if (activeSegmentInput.visualType == 0) {
            return activeSegmentInput.startTicks * 4;
        }
        if (activeSegmentInput.specialType == 9 && activeSegmentInput.specialRow.length >= 8) {
            return Math.max(1, activeSegmentInput.specialRow[6]);
        }
        if ((activeSegmentInput.specialType == 1 || activeSegmentInput.specialType == 8) && activeSegmentInput.specialRow.length >= 3) {
            return Math.max(1, activeSegmentInput.specialRow[2]);
        }
        if (activeSegmentInput.specialType == 12 && activeSegmentInput.specialRow.length >= 8) {
            return this.type12Duration(activeSegmentInput.specialRow);
        }
        return activeSegmentInput.startTicks;
    }

    public int type12Duration(short[] sArray) {
        int n = Math.max(1, sArray.length > 5 ? sArray[5] : 1);
        int n2 = Math.max(1, (sArray.length > 7 ? sArray[7] : (short)0) + 1);
        return n * n2;
    }

    public int calculateMissChance(HitChanceInput hitChanceInput) {
        int n = hitChanceInput.targetSpeed - hitChanceInput.attackerSpeed << 1;
        if (hitChanceInput.attackerHasDebuff4) {
            n += Math.max(0, hitChanceInput.debuff4Value);
        }
        if (hitChanceInput.attackerHasHeldItem9) {
            return 0;
        }
        return Math.max(0, Math.min(95, n));
    }

    public boolean isHit(int n, int n2) {
        return n >= n2;
    }

    public ActionResolutionPlan planActionResolution(ActionResolutionInput actionResolutionInput) {
        boolean bl = this.isHit(actionResolutionInput.hitRoll, actionResolutionInput.missChance);
        ActionSideEffectMode actionSideEffectMode = bl ? ActionSideEffectMode.COMMIT_PENDING : (actionResolutionInput.hasSourceImmediateSideEffects ? ActionSideEffectMode.COMMIT_SOURCE_IMMEDIATE : ActionSideEffectMode.NONE);
        return new ActionResolutionPlan(Math.max(1, actionResolutionInput.rawDamage), bl, actionSideEffectMode, true, true, bl);
    }

    public ActionDamageOutcome decideDamageRoute(int n) {
        return n == 0 ? ActionDamageOutcome.NO_DAMAGE : ActionDamageOutcome.APPLY_DAMAGE;
    }

    public HpFloorPlan planHeldItemHpFloor(HpFloorInput hpFloorInput) {
        return new HpFloorPlan(hpFloorInput.contextAllowsFloor && hpFloorInput.attackerHasHeldItem10 && this.shouldApplyHeldItemHpFloor(hpFloorInput.targetHp, hpFloorInput.floor));
    }

    public FollowUpPlan planFollowUp(FollowUpInput followUpInput) {
        if (!followUpInput.attackerAvailable || !followUpInput.targetAlive) {
            return new FollowUpPlan(FollowUpMode.NONE, 0);
        }
        if (followUpInput.hasBuff12 && followUpInput.buff12Scratch == 2) {
            return new FollowUpPlan(FollowUpMode.BUFF12, 100);
        }
        if (followUpInput.skillId == 63 || followUpInput.skillId == 69) {
            return new FollowUpPlan(FollowUpMode.SKILL_ROLL, Math.max(0, followUpInput.skillChance));
        }
        return new FollowUpPlan(FollowUpMode.NONE, 0);
    }

    public boolean resolveFollowUp(FollowUpPlan followUpPlan, int n) {
        return followUpPlan.mode == FollowUpMode.BUFF12 || followUpPlan.mode == FollowUpMode.SKILL_ROLL && n <= followUpPlan.chance;
    }

    public PostSkillPlan planPostSkill(PostSkillInput postSkillInput) {
        switch (postSkillInput.skillId) {
            case 54: 
            case 55: {
                return new PostSkillPlan(PostSkillMode.NO_DAMAGE_DEBUFF, postSkillInput.effectId);
            }
            case 11: 
            case 17: {
                return new PostSkillPlan(PostSkillMode.HEAL_FROM_ATTACK, -1);
            }
            case 21: 
            case 27: 
            case 42: 
            case 48: 
            case 62: 
            case 68: {
                return new PostSkillPlan(PostSkillMode.APPLY_ATTACKER_BUFF, postSkillInput.effectId);
            }
            case 52: 
            case 58: {
                return new PostSkillPlan(PostSkillMode.LEECH_AND_BUFF, postSkillInput.effectId);
            }
            case 64: {
                return new PostSkillPlan(PostSkillMode.COPY_TARGET_BUFFS, postSkillInput.effectId);
            }
        }
        return new PostSkillPlan(postSkillInput.effectMode == 1 ? PostSkillMode.APPLY_TARGET_BUFF : PostSkillMode.NONE, postSkillInput.effectId);
    }

    public PostSkillResolutionPlan planPostSkillResolution(PostSkillResolutionInput postSkillResolutionInput) {
        PostSkillPlan postSkillPlan = this.planPostSkill(new PostSkillInput(postSkillResolutionInput.skillId, postSkillResolutionInput.effectId, postSkillResolutionInput.effectMode));
        int n = 0;
        int n2 = -1;
        PostSkillBuffOwner postSkillBuffOwner = PostSkillBuffOwner.NONE;
        boolean bl = true;
        boolean bl2 = false;
        boolean bl3 = false;
        switch (postSkillPlan.mode.ordinal()) {
            case 1: {
                bl2 = true;
                break;
            }
            case 2: {
                n = Math.max(1, postSkillResolutionInput.attackerBaseAttack * postSkillResolutionInput.chanceOrParam / 100);
                break;
            }
            case 3: {
                if (this.isHitGatedSelfBuff(postSkillResolutionInput.skillId) && !postSkillResolutionInput.attackHit) break;
                n2 = postSkillPlan.effectId;
                postSkillBuffOwner = PostSkillBuffOwner.ATTACKER;
                break;
            }
            case 4: {
                if (postSkillResolutionInput.leechRollPassed) {
                    n = this.percentAmount(postSkillResolutionInput.damage, postSkillResolutionInput.chanceOrParam);
                }
                n2 = postSkillPlan.effectId;
                postSkillBuffOwner = PostSkillBuffOwner.ATTACKER;
                break;
            }
            case 5: {
                n2 = postSkillPlan.effectId;
                postSkillBuffOwner = PostSkillBuffOwner.ATTACKER;
                bl3 = true;
                break;
            }
            case 6: {
                if (!postSkillResolutionInput.targetAvailable) break;
                n2 = postSkillPlan.effectId;
                postSkillBuffOwner = PostSkillBuffOwner.TARGET;
                bl = false;
                break;
            }
            case 0: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported post-skill mode " + String.valueOf((Object)postSkillPlan.mode));
            }
        }
        return new PostSkillResolutionPlan(postSkillPlan.mode, n, n2, postSkillBuffOwner, bl, bl2, bl3);
    }

    private boolean isHitGatedSelfBuff(int n) {
        switch (n) {
            case 21: 
            case 27: 
            case 42: 
            case 48: 
            case 62: 
            case 68: {
                return true;
            }
        }
        return false;
    }

    public PostDamageModifierPlan planPostDamageModifiers(PostDamageModifierInput postDamageModifierInput) {
        if (!postDamageModifierInput.attackHit || !postDamageModifierInput.targetSideOpponent) {
            return PostDamageModifierPlan.EMPTY;
        }
        boolean bl = postDamageModifierInput.attackerHasFormStatus8 && this.passesInclusiveRoll(postDamageModifierInput.heldItem8Roll, postDamageModifierInput.heldItem8Chance);
        int n = bl ? this.percentAmount(postDamageModifierInput.damage, postDamageModifierInput.heldItem8HealPercent) : 0;
        int n2 = postDamageModifierInput.targetHasBuff2 ? this.percentAmount(postDamageModifierInput.receivedDamage, postDamageModifierInput.buff2Percent) : 0;
        int n3 = postDamageModifierInput.targetHasBuff5 ? Math.max(0, postDamageModifierInput.buff5StoredDamage) : 0;
        return new PostDamageModifierPlan(bl, n, postDamageModifierInput.targetHasBuff2, n2, postDamageModifierInput.targetHasBuff5, n3);
    }

    public boolean passesInclusiveRoll(int n, int n2) {
        return n <= n2;
    }

    public boolean passesExactRoll(int n, int n2) {
        return n >= 0 && n < Math.max(0, Math.min(100, n2));
    }

    public int percentAmount(int n, int n2) {
        return Math.max(0, n * n2 / 100);
    }

    public boolean shouldApplyHeldItemHpFloor(int n, int n2) {
        return n2 > 0 && n <= n2;
    }

    private boolean needsActiveVisual(int n, int n2) {
        int[] nArray;
        int[] nArray2;
        if (n < 0 || n > 1) {
            return false;
        }
        if (n == 0) {
            int[] nArray3 = new int[3];
            nArray3[0] = 3;
            nArray3[1] = 5;
            nArray2 = nArray3;
            nArray3[2] = 13;
        } else {
            int[] nArray4 = new int[7];
            nArray4[0] = 0;
            nArray4[1] = 1;
            nArray4[2] = 2;
            nArray4[3] = 3;
            nArray4[4] = 8;
            nArray4[5] = 9;
            nArray2 = nArray4;
            nArray4[6] = 10;
        }
        for (int n3 : nArray = nArray2) {
            if (n3 != n2) continue;
            return true;
        }
        return false;
    }

    public static final class ActiveGateInput {
        public final boolean hasUnit;
        public final boolean alreadyProcessed;
        public final boolean hasBuff13;
        public final boolean hasBuff14;

        public ActiveGateInput(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
            this.hasUnit = bl;
            this.alreadyProcessed = bl2;
            this.hasBuff13 = bl3;
            this.hasBuff14 = bl4;
        }
    }

    public static final class ActiveGateResult {
        public final ActiveGateOutcome outcome;
        public final boolean clearDebuffs;

        private ActiveGateResult(ActiveGateOutcome activeGateOutcome, boolean bl) {
            this.outcome = activeGateOutcome;
            this.clearDebuffs = bl;
        }
    }

    public static enum ActiveGateOutcome {
        SKIP,
        CONTINUE;

    }

    public static final class ActiveOrderInput {
        public final int[][] effectIds;

        public ActiveOrderInput(int[][] nArray) {
            this.effectIds = nArray;
        }
    }

    public static final class ActiveOrderResult {
        public final ActiveOrderOutcome outcome;
        public final int[] banks;
        public final int[] effectIds;
        public final int[] slots;

        private ActiveOrderResult(ActiveOrderOutcome activeOrderOutcome, int[] nArray, int[] nArray2, int[] nArray3) {
            this.outcome = activeOrderOutcome;
            this.banks = nArray;
            this.effectIds = nArray2;
            this.slots = nArray3;
        }
    }

    public static enum ActiveOrderOutcome {
        EMPTY,
        READY;

    }

    public static final class ActiveEntryInput {
        public final boolean stillActive;
        public final int bank;
        public final int effectId;

        public ActiveEntryInput(boolean bl, int n, int n2) {
            this.stillActive = bl;
            this.bank = n;
            this.effectId = n2;
        }
    }

    public static final class ActiveEntryResult {
        public final ActiveEntryOutcome outcome;

        private ActiveEntryResult(ActiveEntryOutcome activeEntryOutcome) {
            this.outcome = activeEntryOutcome;
        }
    }

    public static enum ActiveEntryOutcome {
        SKIP_INACTIVE,
        APPLY_WITHOUT_VISUAL,
        START_VISUAL;

    }

    public static final class ActiveFinishInput {
        public final boolean unitPresent;
        public final boolean unitAlive;
        public final boolean fullQueueComplete;
        public final boolean playerSide;
        public final boolean playerConfused;

        public ActiveFinishInput(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5) {
            this.unitPresent = bl;
            this.unitAlive = bl2;
            this.fullQueueComplete = bl3;
            this.playerSide = bl4;
            this.playerConfused = bl5;
        }
    }

    public static final class ActiveFinishResult {
        public final ActiveFinishOutcome outcome;

        private ActiveFinishResult(ActiveFinishOutcome activeFinishOutcome) {
            this.outcome = activeFinishOutcome;
        }
    }

    public static enum ActiveFinishOutcome {
        RETURN_DISPATCH,
        HANDLE_DEFEAT,
        PLAYER_COMMAND,
        PLAYER_SELECT_EXECUTE,
        ENEMY_SELECT_EXECUTE;

    }

    public static final class ActiveSegmentInput {
        public final int visualType;
        public final int specialType;
        public final int startTicks;
        public final short[] specialRow;

        public ActiveSegmentInput(int n, int n2, int n3, short[] sArray) {
            this.visualType = n;
            this.specialType = n2;
            this.startTicks = n3;
            this.specialRow = sArray;
        }
    }

    public static final class HitChanceInput {
        public final int attackerSpeed;
        public final int targetSpeed;
        public final int debuff4Value;
        public final boolean attackerHasDebuff4;
        public final boolean attackerHasHeldItem9;

        public HitChanceInput(int n, int n2, boolean bl, int n3, boolean bl2) {
            this.attackerSpeed = n;
            this.targetSpeed = n2;
            this.attackerHasDebuff4 = bl;
            this.debuff4Value = n3;
            this.attackerHasHeldItem9 = bl2;
        }
    }

    public static final class ActionResolutionInput {
        public final int rawDamage;
        public final int missChance;
        public final int hitRoll;
        public final boolean hasSourceImmediateSideEffects;

        public ActionResolutionInput(int n, int n2, int n3, boolean bl) {
            this.rawDamage = n;
            this.missChance = n2;
            this.hitRoll = n3;
            this.hasSourceImmediateSideEffects = bl;
        }
    }

    public static enum ActionSideEffectMode {
        NONE,
        COMMIT_PENDING,
        COMMIT_SOURCE_IMMEDIATE;

    }

    public static final class ActionResolutionPlan {
        public final int damage;
        public final boolean hit;
        public final ActionSideEffectMode sideEffectMode;
        public final boolean startHpTween;
        public final boolean markActionUsed;
        public final boolean setDamagedBaseState;

        private ActionResolutionPlan(int n, boolean bl, ActionSideEffectMode actionSideEffectMode, boolean bl2, boolean bl3, boolean bl4) {
            this.damage = n;
            this.hit = bl;
            this.sideEffectMode = actionSideEffectMode;
            this.startHpTween = bl2;
            this.markActionUsed = bl3;
            this.setDamagedBaseState = bl4;
        }
    }

    public static enum ActionDamageOutcome {
        NO_DAMAGE,
        APPLY_DAMAGE;

    }

    public static final class HpFloorPlan {
        public final boolean apply;

        private HpFloorPlan(boolean bl) {
            this.apply = bl;
        }
    }

    public static final class HpFloorInput {
        public final boolean contextAllowsFloor;
        public final boolean attackerHasHeldItem10;
        public final int targetHp;
        public final int floor;

        public HpFloorInput(boolean bl, int n, int n2) {
            this(true, bl, n, n2);
        }

        public HpFloorInput(boolean bl, boolean bl2, int n, int n2) {
            this.contextAllowsFloor = bl;
            this.attackerHasHeldItem10 = bl2;
            this.targetHp = n;
            this.floor = n2;
        }
    }

    public static final class FollowUpInput {
        public final boolean attackerAvailable;
        public final boolean targetAlive;
        public final boolean hasBuff12;
        public final int buff12Scratch;
        public final int skillId;
        public final int skillChance;

        public FollowUpInput(boolean bl, boolean bl2, boolean bl3, int n, int n2, int n3) {
            this.attackerAvailable = bl;
            this.targetAlive = bl2;
            this.hasBuff12 = bl3;
            this.buff12Scratch = n;
            this.skillId = n2;
            this.skillChance = n3;
        }
    }

    public static final class FollowUpPlan {
        public final FollowUpMode mode;
        public final int chance;

        private FollowUpPlan(FollowUpMode followUpMode, int n) {
            this.mode = followUpMode;
            this.chance = n;
        }
    }

    public static enum FollowUpMode {
        NONE,
        BUFF12,
        SKILL_ROLL;

    }

    public static final class PostSkillInput {
        public final int skillId;
        public final int effectId;
        public final int effectMode;

        public PostSkillInput(int n, int n2, int n3) {
            this.skillId = n;
            this.effectId = n2;
            this.effectMode = n3;
        }
    }

    public static final class PostSkillPlan {
        public final PostSkillMode mode;
        public final int effectId;

        private PostSkillPlan(PostSkillMode postSkillMode, int n) {
            this.mode = postSkillMode;
            this.effectId = n;
        }
    }

    public static enum PostSkillMode {
        NONE,
        NO_DAMAGE_DEBUFF,
        HEAL_FROM_ATTACK,
        APPLY_ATTACKER_BUFF,
        LEECH_AND_BUFF,
        COPY_TARGET_BUFFS,
        APPLY_TARGET_BUFF;

    }

    public static final class PostSkillResolutionInput {
        public final int skillId;
        public final int effectId;
        public final int effectMode;
        public final int chanceOrParam;
        public final int attackerBaseAttack;
        public final int damage;
        public final boolean leechRollPassed;
        public final boolean targetAvailable;
        public final boolean attackHit;

        public PostSkillResolutionInput(int n, int n2, int n3, int n4, int n5, int n6, boolean bl, boolean bl2, boolean bl3) {
            this.skillId = n;
            this.effectId = n2;
            this.effectMode = n3;
            this.chanceOrParam = n4;
            this.attackerBaseAttack = n5;
            this.damage = n6;
            this.leechRollPassed = bl;
            this.targetAvailable = bl2;
            this.attackHit = bl3;
        }
    }

    public static enum PostSkillBuffOwner {
        NONE,
        ATTACKER,
        TARGET;

    }

    public static final class PostSkillResolutionPlan {
        public final PostSkillMode mode;
        public final int heal;
        public final int buffId;
        public final PostSkillBuffOwner buffOwner;
        public final boolean sourceTargetSelf;
        public final boolean noDamageDebuff;
        public final boolean copyTargetBuffs;

        private PostSkillResolutionPlan(PostSkillMode postSkillMode, int n, int n2, PostSkillBuffOwner postSkillBuffOwner, boolean bl, boolean bl2, boolean bl3) {
            this.mode = postSkillMode;
            this.heal = n;
            this.buffId = n2;
            this.buffOwner = postSkillBuffOwner;
            this.sourceTargetSelf = bl;
            this.noDamageDebuff = bl2;
            this.copyTargetBuffs = bl3;
        }
    }

    public static final class PostDamageModifierInput {
        public final boolean attackHit;
        public final boolean targetSideOpponent;
        public final boolean attackerHasFormStatus8;
        public final boolean targetHasBuff2;
        public final boolean targetHasBuff5;
        public final int damage;
        public final int receivedDamage;
        public final int heldItem8Roll;
        public final int heldItem8Chance;
        public final int heldItem8HealPercent;
        public final int buff2Percent;
        public final int buff5StoredDamage;

        public PostDamageModifierInput(boolean bl, boolean bl2, boolean bl3, int n, int n2, int n3, int n4, int n5, boolean bl4, int n6, boolean bl5, int n7) {
            this.attackHit = bl;
            this.targetSideOpponent = bl2;
            this.attackerHasFormStatus8 = bl3;
            this.damage = n;
            this.receivedDamage = Math.max(0, n2);
            this.heldItem8Roll = n3;
            this.heldItem8Chance = n4;
            this.heldItem8HealPercent = n5;
            this.targetHasBuff2 = bl4;
            this.buff2Percent = n6;
            this.targetHasBuff5 = bl5;
            this.buff5StoredDamage = n7;
        }
    }

    public static final class PostDamageModifierPlan {
        public static final PostDamageModifierPlan EMPTY = new PostDamageModifierPlan(false, 0, false, 0, false, 0);
        public final boolean heldItem8Leech;
        public final boolean applyBuff2Reflect;
        public final boolean applyBuff5Reflect;
        public final int heldItem8Heal;
        public final int buff2Reflect;
        public final int buff5Reflect;

        private PostDamageModifierPlan(boolean bl, int n, boolean bl2, int n2, boolean bl3, int n3) {
            this.heldItem8Leech = bl;
            this.heldItem8Heal = n;
            this.applyBuff2Reflect = bl2;
            this.buff2Reflect = n2;
            this.applyBuff5Reflect = bl3;
            this.buff5Reflect = n3;
        }
    }
}

