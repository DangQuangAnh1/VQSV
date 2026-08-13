/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle;

import java.util.Arrays;
import java.util.Objects;
import vqsv.battle.ai.BattleAiProfile;

public final class BattleRequest {
    private final int actorId;
    private final Encounter encounter;
    private final Flags flags;
    private final Mode mode;
    private final BranchTargets branchTargets;
    private final RuntimeProfile runtimeProfile;

    public BattleRequest(int n, Encounter encounter, Flags flags, Mode mode, BranchTargets branchTargets, RuntimeProfile runtimeProfile) {
        this.actorId = n;
        this.encounter = Objects.requireNonNull(encounter, "encounter");
        this.flags = Objects.requireNonNull(flags, "flags");
        this.mode = Objects.requireNonNull(mode, "mode");
        this.branchTargets = Objects.requireNonNull(branchTargets, "branchTargets");
        this.runtimeProfile = Objects.requireNonNull(runtimeProfile, "runtimeProfile");
    }

    public int actorId() {
        return this.actorId;
    }

    public Encounter encounter() {
        return this.encounter;
    }

    public Flags flags() {
        return this.flags;
    }

    public Mode mode() {
        return this.mode;
    }

    public BranchTargets branchTargets() {
        return this.branchTargets;
    }

    public RuntimeProfile runtimeProfile() {
        return this.runtimeProfile;
    }

    public static final class Encounter {
        public final int speciesId;
        public final int level;
        public final int nature;
        public final int quality;
        private final int[] sourceValues;

        public Encounter(int n, int n2, int n3) {
            this(new int[]{n, n2, n3}, -1);
        }

        public Encounter(int n, int n2, int n3, int n4) {
            this(new int[]{n, n2, n3}, n4);
        }

        public Encounter(int ... nArray) {
            this(nArray, -1);
        }

        private Encounter(int[] nArray, int n) {
            if (nArray == null || nArray.length < 3 || nArray.length % 3 != 0) {
                throw new IllegalArgumentException("Encounter requires one or more source triples");
            }
            this.sourceValues = Arrays.copyOf(nArray, nArray.length);
            this.speciesId = nArray[0];
            this.level = nArray[1];
            this.nature = nArray[2];
            if (n != -1 && (n < 1 || n > 5)) {
                throw new IllegalArgumentException("Encounter quality must be -1 or 1..5");
            }
            this.quality = n;
        }

        public int[] sourceValues() {
            return Arrays.copyOf(this.sourceValues, this.sourceValues.length);
        }
    }

    public static final class Flags {
        public final int lossRule;
        public final int inputRule;

        public Flags(int n, int n2) {
            this.lossRule = n;
            this.inputRule = n2;
        }

        public int[] sourceValues() {
            return new int[]{this.lossRule, this.inputRule};
        }
    }

    public static final class Mode {
        public final int battleMode;
        public final int backgroundMode;

        public Mode(int n, int n2) {
            this.battleMode = n;
            this.backgroundMode = n2;
        }

        public int[] sourceValues() {
            return new int[]{this.battleMode, this.backgroundMode};
        }
    }

    public static final class BranchTargets {
        private final int[] sourceValues;

        public BranchTargets(int ... nArray) {
            this.sourceValues = Arrays.copyOf(Objects.requireNonNull(nArray, "sourceValues"), nArray.length);
        }

        public int[] sourceValues() {
            return Arrays.copyOf(this.sourceValues, this.sourceValues.length);
        }
    }

    public static final class RuntimeProfile {
        public final int forcedResultIndex;
        public final boolean sourceBattleSlice;
        public final boolean npcEnemyEntry;
        public final CapturePolicy capturePolicy;
        public final boolean simultaneous2v2;
        public final int captureSuccessResultIndex;
        public final int playerDefeatResultIndex;
        public final PlayerDefeatResolution playerDefeatResolution;
        public final boolean escapeAllowed;
        public final BattleAiProfile aiProfile;
        public final String aiEncounterKey;
        public final int npcVictoryRewardOverride;
        public final String repeatableRewardContext;
        public final String sourceBattleLabel;
        private final int[] companionRoster;

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string) {
            this(n, bl, bl2, string, false, new int[0], -1, -1);
        }

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3) {
            this(n, bl, bl2, string, bl3, new int[0], -1, -1);
        }

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3, int[] nArray) {
            this(n, bl, bl2, string, bl3, nArray, -1, -1);
        }

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3, int[] nArray, int n2) {
            this(n, bl, bl2, string, bl3, nArray, n2, -1);
        }

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3, int[] nArray, int n2, int n3) {
            this(n, bl, bl2, string, bl3, nArray, n2, n3, true);
        }

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3, int[] nArray, int n2, int n3, boolean bl4) {
            this(n, bl, bl2, string, bl3, nArray, n2, n3, bl4, BattleAiProfile.defaultFor(bl2));
        }

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3, int[] nArray, int n2, int n3, boolean bl4, BattleAiProfile battleAiProfile) {
            this(n, bl, bl2, string, bl3, nArray, n2, n3, bl4, battleAiProfile, "");
        }

        public RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3, int[] nArray, int n2, int n3, boolean bl4, BattleAiProfile battleAiProfile, String string2) {
            this(n, bl, bl2, string, bl3, nArray, n2, n3, bl4, battleAiProfile, string2, -1, "", PlayerDefeatResolution.NORMAL_WORLD_RECOVERY, CapturePolicy.forEnemyOwnership(bl2));
        }

        private RuntimeProfile(int n, boolean bl, boolean bl2, String string, boolean bl3, int[] nArray, int n2, int n3, boolean bl4, BattleAiProfile battleAiProfile, String string2, int n4, String string3, PlayerDefeatResolution playerDefeatResolution, CapturePolicy capturePolicy) {
            int[] nArray2;
            this.forcedResultIndex = n;
            this.sourceBattleSlice = bl;
            this.npcEnemyEntry = bl2;
            this.capturePolicy = Objects.requireNonNull(capturePolicy, "capturePolicy");
            this.sourceBattleLabel = Objects.requireNonNull(string, "sourceBattleLabel");
            this.simultaneous2v2 = bl3;
            this.captureSuccessResultIndex = n2;
            this.playerDefeatResultIndex = n3;
            this.playerDefeatResolution = Objects.requireNonNull(playerDefeatResolution, "playerDefeatResolution");
            this.escapeAllowed = bl4;
            this.aiProfile = Objects.requireNonNull(battleAiProfile, "aiProfile");
            this.aiEncounterKey = string2 == null ? "" : string2;
            this.npcVictoryRewardOverride = n4;
            this.repeatableRewardContext = string3 == null ? "" : string3;
            int[] nArray3 = nArray2 = nArray == null ? new int[]{} : nArray;
            if (nArray2.length % 3 != 0) {
                throw new IllegalArgumentException("Companion roster requires source triples");
            }
            this.companionRoster = Arrays.copyOf(nArray2, nArray2.length);
        }

        public RuntimeProfile withNpcVictoryReward(int n, String string) {
            if (n < 0) {
                throw new IllegalArgumentException("Repeatable reward must be non-negative");
            }
            return new RuntimeProfile(this.forcedResultIndex, this.sourceBattleSlice, this.npcEnemyEntry, this.sourceBattleLabel, this.simultaneous2v2, this.companionRoster, this.captureSuccessResultIndex, this.playerDefeatResultIndex, this.escapeAllowed, this.aiProfile, this.aiEncounterKey, n, string, this.playerDefeatResolution, this.capturePolicy);
        }

        public RuntimeProfile withPlayerDefeatResolution(int n, PlayerDefeatResolution playerDefeatResolution) {
            if (n < 0) {
                throw new IllegalArgumentException("Typed player-defeat result must be non-negative");
            }
            return new RuntimeProfile(this.forcedResultIndex, this.sourceBattleSlice, this.npcEnemyEntry, this.sourceBattleLabel, this.simultaneous2v2, this.companionRoster, this.captureSuccessResultIndex, n, this.escapeAllowed, this.aiProfile, this.aiEncounterKey, this.npcVictoryRewardOverride, this.repeatableRewardContext, Objects.requireNonNull(playerDefeatResolution, "resolution"), this.capturePolicy);
        }

        public RuntimeProfile withPlayerDefeatResolution(PlayerDefeatResolution playerDefeatResolution) {
            return new RuntimeProfile(this.forcedResultIndex, this.sourceBattleSlice, this.npcEnemyEntry, this.sourceBattleLabel, this.simultaneous2v2, this.companionRoster, this.captureSuccessResultIndex, this.playerDefeatResultIndex, this.escapeAllowed, this.aiProfile, this.aiEncounterKey, this.npcVictoryRewardOverride, this.repeatableRewardContext, Objects.requireNonNull(playerDefeatResolution, "resolution"), this.capturePolicy);
        }

        public int[] companionRoster() {
            return Arrays.copyOf(this.companionRoster, this.companionRoster.length);
        }

        public static enum PlayerDefeatResolution {
            NORMAL_WORLD_RECOVERY,
            QUEST_PET_RETRY_WORLD,
            STORY_RETRY_LOCAL,
            SCRIPTED_EVENT_CONTINUE;

        }

        public static enum CapturePolicy {
            WILD_CAPTURE_ALLOWED,
            TRAINER_OWNED_FORBIDDEN;


            static CapturePolicy forEnemyOwnership(boolean bl) {
                return bl ? TRAINER_OWNED_FORBIDDEN : WILD_CAPTURE_ALLOWED;
            }

            public boolean captureAllowed() {
                return this == WILD_CAPTURE_ALLOWED;
            }
        }
    }
}

