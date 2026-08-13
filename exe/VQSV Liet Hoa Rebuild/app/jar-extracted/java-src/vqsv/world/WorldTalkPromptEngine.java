/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import vqsv.world.WorldInteractionEngine;

public final class WorldTalkPromptEngine {
    public static final int SOURCE_PROMPT_SPRITE_ID = 259;
    public static final int SOURCE_PROMPT_ANIMATION = 13;
    public static final int SOURCE_PROMPT_Y_OFFSET = 40;
    private final WorldInteractionEngine interactionEngine = new WorldInteractionEngine();

    public TalkPromptRenderState evaluate(TalkPromptInput talkPromptInput, ActorCandidateLookup actorCandidateLookup) {
        if (!talkPromptInput.worldVisible || talkPromptInput.battleActive || talkPromptInput.blockingUiVisible) {
            return TalkPromptRenderState.hidden();
        }
        for (int i = 0; i < actorCandidateLookup.actorCount(); ++i) {
            WorldInteractionEngine.ActorQueryResult actorQueryResult;
            ActorCandidate actorCandidate = actorCandidateLookup.actorAt(i);
            if (!WorldTalkPromptEngine.sourceEligibleTalkActor(actorCandidate) || !(actorQueryResult = this.interactionEngine.evaluate(new WorldInteractionEngine.ActorQueryInput(false, WorldInteractionEngine.ActorQueryType.INTERACTION, actorCandidate.actorId, talkPromptInput.playerX, talkPromptInput.playerY, talkPromptInput.playerDirection), () -> new WorldInteractionEngine.ActorSnapshot(actorCandidate.available, actorCandidate.visible, actorCandidate.actorX, actorCandidate.actorY, talkPromptInput.playerMask, actorCandidate.actorMask))).matches()) continue;
            return TalkPromptRenderState.visible(actorCandidate.actorId, actorCandidate.actorX, actorCandidate.actorY - 40, 259, 13);
        }
        return TalkPromptRenderState.hidden();
    }

    private static boolean sourceEligibleTalkActor(ActorCandidate actorCandidate) {
        if (actorCandidate == null || !actorCandidate.available || !actorCandidate.visible || actorCandidate.sourceKind != 0) {
            return false;
        }
        if (actorCandidate.sourceBehavior != 1 && actorCandidate.sourceBehavior != 18) {
            return false;
        }
        return actorCandidate.spriteIndex <= 85 || actorCandidate.spriteIndex == 226 || actorCandidate.spriteIndex == 92 || actorCandidate.spriteIndex == 102 || actorCandidate.spriteIndex == 137;
    }

    public static final class TalkPromptInput {
        public final boolean worldVisible;
        public final boolean battleActive;
        public final boolean blockingUiVisible;
        public final int playerX;
        public final int playerY;
        public final int playerDirection;
        public final short[] playerMask;

        public TalkPromptInput(boolean bl, boolean bl2, boolean bl3, int n, int n2, int n3, short[] sArray) {
            this.worldVisible = bl;
            this.battleActive = bl2;
            this.blockingUiVisible = bl3;
            this.playerX = n;
            this.playerY = n2;
            this.playerDirection = n3;
            this.playerMask = sArray;
        }
    }

    public static final class TalkPromptRenderState {
        public final boolean visible;
        public final int actorId;
        public final int x;
        public final int y;
        public final int spriteId;
        public final int animation;

        private TalkPromptRenderState(boolean bl, int n, int n2, int n3, int n4, int n5) {
            this.visible = bl;
            this.actorId = n;
            this.x = n2;
            this.y = n3;
            this.spriteId = n4;
            this.animation = n5;
        }

        private static TalkPromptRenderState hidden() {
            return new TalkPromptRenderState(false, -1, 0, 0, 259, 13);
        }

        private static TalkPromptRenderState visible(int n, int n2, int n3, int n4, int n5) {
            return new TalkPromptRenderState(true, n, n2, n3, n4, n5);
        }
    }

    public static interface ActorCandidateLookup {
        public int actorCount();

        public ActorCandidate actorAt(int var1);
    }

    public static final class ActorCandidate {
        public final boolean available;
        public final boolean visible;
        public final int actorId;
        public final int spriteIndex;
        public final int sourceKind;
        public final int sourceBehavior;
        public final int actorX;
        public final int actorY;
        public final short[] actorMask;

        public ActorCandidate(boolean bl, boolean bl2, int n, int n2, int n3, int n4, int n5, int n6, short[] sArray) {
            this.available = bl;
            this.visible = bl2;
            this.actorId = n;
            this.spriteIndex = n2;
            this.sourceKind = n3;
            this.sourceBehavior = n4;
            this.actorX = n5;
            this.actorY = n6;
            this.actorMask = sArray;
        }

        public static ActorCandidate missing(int n) {
            return new ActorCandidate(false, false, n, -1, -1, -1, 0, 0, null);
        }
    }
}

