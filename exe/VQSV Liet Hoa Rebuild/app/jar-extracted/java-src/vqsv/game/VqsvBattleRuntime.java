/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntUnaryOperator;
import vqsv.battle.BattleActionEngine;
import vqsv.battle.BattleFlowEngine;
import vqsv.battle.BattleOutcomeEngine;
import vqsv.battle.BattleRequest;
import vqsv.battle.BattleSelectionEngine;
import vqsv.battle.ai.BattleAiDecision;
import vqsv.battle.ai.BattleAiDecisionEngine;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.battle.ai.BattleAiItemOption;
import vqsv.battle.ai.BattleAiProfile;
import vqsv.battle.ai.v2.BattleAiActorKey;
import vqsv.battle.ai.v2.BattleAiCampaignTelemetry;
import vqsv.battle.ai.v2.BattleAiCanaryDecisionAdapter;
import vqsv.battle.ai.v2.BattleAiMemory;
import vqsv.battle.ai.v2.BattleAiObservationFactory;
import vqsv.battle.ai.v2.BattleAiShadowPlanner;
import vqsv.battle.ai.v2.BattleAiV2RuntimeSelector;
import vqsv.battle.data.BadgeRow;
import vqsv.battle.data.BattleEffectRow;
import vqsv.battle.data.BattleHeldItemRow;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.BattleStatusRow;
import vqsv.battle.data.UnifiedLietHoaSkillCatalog;
import vqsv.battle.data.UnifiedSkillCatalog;
import vqsv.battle.data.UnifiedSkillProfile;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.data.VqsvBattleAnimationTables;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleDamageResult;
import vqsv.battle.model.BattleItemUseResult;
import vqsv.battle.model.BattlePendingDebuff;
import vqsv.battle.model.BattlePetLifecycleTrace;
import vqsv.battle.model.BattleRenderUnit;
import vqsv.battle.model.BattleTargetOwnership;
import vqsv.battle.model.BattleTargetTrace;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.model.LietHoaSkillMechanics;
import vqsv.battle.model.PetBattleAdapter;
import vqsv.battle.model.UnifiedSkillMechanics;
import vqsv.battle.model.VqsvBattleEffectLogic;
import vqsv.battle.model.VqsvBattleRenderAdapter;
import vqsv.battle.trait.PetTraitBattleFormation;
import vqsv.battle.trait.PetTraitBattleProjection;
import vqsv.battle.trait.PetTraitDamageKind;
import vqsv.battle.trait.PetTraitEventContexts;
import vqsv.battle.trait.PetTraitStatusAttemptBridge;
import vqsv.battle.ui.PetBattleViewAdapter;
import vqsv.battle.ui.RainbowSkillAnimationPlayback;
import vqsv.battle.ui.RainbowSkillAnimationView;
import vqsv.battle.ui.VqsvBattleCatchRenderState;
import vqsv.battle.ui.VqsvBattleCommandRenderState;
import vqsv.battle.ui.VqsvBattleLevelUpView;
import vqsv.battle.ui.VqsvBattleNoticeRenderState;
import vqsv.battle.ui.VqsvBattleNpcEnemyEntryRenderState;
import vqsv.battle.ui.VqsvBattlePetStateView;
import vqsv.battle.ui.VqsvBattleRenderState;
import vqsv.battle.ui.VqsvBattleShopConfirmRenderState;
import vqsv.battle.ui.VqsvBattleSkillRenderState;
import vqsv.battle.ui.VqsvBattleSkillUiLayout;
import vqsv.battle.ui.VqsvBattleTargetRenderState;
import vqsv.battle.ui.VqsvBattleUiMode;
import vqsv.battle.ui.VqsvMsgWarmView;
import vqsv.battle.ui.VqsvOpenBoxView;
import vqsv.charm.RainbowCharmBattleState;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;
import vqsv.game.Actor;
import vqsv.game.BattleLossWorldService;
import vqsv.game.BattlePetStateAdapter;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.BattleRuntimeState;
import vqsv.game.MenuAction;
import vqsv.game.P7ActorAnimation;
import vqsv.game.VqsvBattleItemUiLayout;
import vqsv.game.VqsvCatchBallUiLayout;
import vqsv.game.VqsvChoiceUiView;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPetStateUiLayout;
import vqsv.game.VqsvSceneView;
import vqsv.game.VqsvShopUiLayout;
import vqsv.game.VqsvSourceEvolutionRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.gameplay.NpcBattleRewardService;
import vqsv.gameplay.PetBankExpansionService;
import vqsv.inventory.BagItemState;
import vqsv.pet.PetState;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.progression.EvolutionCandidate;
import vqsv.render.SpriteAnimator;
import vqsv.source.PetSourceAdapter;
import vqsv.source.VqsvSourceRandom;
import vqsv.source.model.SourceBattleRandomAdapter;
import vqsv.status.BattleStatusPresentationProjector;
import vqsv.status.LietHoaDebuffMechanics;
import vqsv.status.RainbowCharmCorrosionMechanics;
import vqsv.status.StatusCommandRestrictions;
import vqsv.status.StatusInstance;
import vqsv.text.VqsvText;
import vqsv.ui.layout.UiScrollbarMath;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.TextBox;

final class VqsvBattleRuntime
implements BattleRuntimeAdapter {
    private static final int TRAIT_ENEMY_SLOT = 0;
    private static final int TRAIT_PLAYER_SLOT = 1;
    private static final int TAT_TRUNG_CAU_ITEM_ID = 0;
    private static final int SHORT_WAIT = 6;
    private static final int RESOLVE_WAIT = 10;
    private static final int EXIT_WAIT = 12;
    private static final int P7_START_TICKS = 8;
    private static final int P7_DAMAGE_TICKS = 12;
    private static final int P7_EXIT_TICKS = 6;
    private static final short[][] NPC_ENEMY_TIMELINE = new short[][]{{0}, {1}, {2}, {3}, {4, 5, 6, 7, 8}, {9}, {10}, {11, 12}, {13}, {14, 15, 16, 17, 18, 19, 20}, {21}, {22}};
    private static final VqsvSourceRandom SOURCE_RANDOM = VqsvSourceRandom.lazySourceSeeded();
    private static final SourceBattleRandomAdapter BATTLE_RANDOM = new SourceBattleRandomAdapter(SOURCE_RANDOM);
    private static final BattleFlowEngine BATTLE_FLOW_ENGINE = new BattleFlowEngine();
    private static final BattleSelectionEngine BATTLE_SELECTION_ENGINE = new BattleSelectionEngine();
    private static final BattleActionEngine BATTLE_ACTION_ENGINE = new BattleActionEngine();
    private static final BattleOutcomeEngine BATTLE_OUTCOME_ENGINE = new BattleOutcomeEngine();
    private final PetTraitBattleProjection traitProjection = PetTraitBattleProjection.production(PetTraitBattleFormation.ONE_V_ONE);
    private final int actorId;
    private final int[] encounter;
    private final int encounterQuality;
    private final int[] flags;
    private final int[] battleMode;
    private final int[] branchTargets;
    private final int forcedResultIndex;
    private final boolean sourceBattleSlice;
    private final boolean npcEnemyEntry;
    private final BattleRequest.RuntimeProfile.CapturePolicy capturePolicy;
    private final String sourceBattleLabel;
    private final int captureSuccessResultIndex;
    private final int playerDefeatResultIndex;
    private final BattleRequest.RuntimeProfile.PlayerDefeatResolution playerDefeatResolution;
    private BattleRuntimeState state = BattleRuntimeState.P0_ENTRY;
    private int wait;
    private BattleUnit[] enemyParty = new BattleUnit[0];
    private BattleRenderUnit[] enemyPartyRender = new BattleRenderUnit[0];
    private int activeEnemyIndex;
    private int pendingEnemyReplacementIndex = -1;
    private BattleUnit enemy;
    private BattleRenderUnit enemyRender;
    private BattleUnit player;
    private RainbowCharmBattleState rainbowCharms;
    private BattleRenderUnit playerRender;
    private int[] sourcePetOrder = new int[0];
    private final Map<PetState, BattleUnit> playerRosterUnits = new IdentityHashMap<PetState, BattleUnit>();
    private int playerDisplayHp;
    private int enemyDisplayHp;
    private int turn;
    private boolean entered;
    private boolean currentActorPlayer;
    private boolean playerActionThisRound;
    private boolean enemyActionThisRound;
    private boolean bunnyTutorialShown;
    private boolean bunnyTutorialWeakPromptActive;
    private boolean bunnyTutorialFirstCatchPending;
    private boolean bunnyTutorialForceFailActive;
    private boolean bunnyTutorialRetryPending;
    private boolean bunnyTutorialRetryPromptActive;
    private boolean bunnyTutorialRetryPromptAfterEnemy;
    private int bunnyTutorialU = -1;
    private int bunnyTutorialV = 0;
    private boolean bunnyCaptureQueued;
    private boolean exitFadeStarted;
    private boolean playerPetPersistedOnExit;
    private boolean wasLeftPressed;
    private boolean wasRightPressed;
    private boolean wasUpPressed;
    private boolean wasDownPressed;
    private boolean commandConfirmQueued;
    private int scrollbarDragKind;
    private int scrollbarGrabOffset;
    private short[][] battleEntryCposRows = new short[0][];
    private int battleEntryActorIndex;
    private int battleEntryFrame;
    private int battleEntryFrameTicks;
    private boolean battleEntryCposActive;
    private int npcVsEntryTicks;
    private BattleRuntimeState warningReturnState = BattleRuntimeState.P20_COMMAND;
    private String warningReturnLog = "B\u1eaft \u0111\u1ea7u tr\u1eadn";
    private int selectedItemId = -1;
    private int selectedPetIndex = -1;
    private boolean forcedPetSwitch;
    private boolean playerSwitchWasForced;
    private int playerSwitchTicks;
    private short[] playerSwitchCposRow = new short[0];
    private int selectedSkillId = -1;
    private BattleUnit[] targetUnits = new BattleUnit[0];
    private int[] targetSlots = new int[0];
    private int selectedTargetIndex = 0;
    private BattleUnit selectedTarget;
    private BattleUnit p7Attacker;
    private BattleUnit p7Target;
    private BattleUnit p7DamageReceiver;
    private int p7SkillId = -1;
    private int p7Phase = 0;
    private int p7Ticks = 0;
    private int p7Damage = 0;
    private int p7CommittedDamage = 0;
    private BattleDamageResult p7DamageResult;
    private boolean p7AttackHit = true;
    private int p7MissChance;
    private int p7HitRoll = -1;
    private boolean p7PostEffectApplied;
    private String p7PostEffectText = "";
    private boolean p7PostEffectPlayerSide;
    private boolean p7Prepared;
    private boolean p7DamageApplied;
    private boolean p7Buff12SecondaryHit;
    private int p7SecondaryPowerPercent;
    private boolean p7ConsumeDebuff8;
    private boolean p7ConsumeDebuff9;
    private boolean p7ControlledSelfHit;
    private boolean p7TargetHadBuff2;
    private int p7TargetBuff2Percent;
    private boolean p7TargetHadBuff5;
    private int p7TargetBuff5Chance;
    private boolean p7HpTweenActive;
    private boolean p7HpTweenPlayerSide;
    private int p7HpTweenStep;
    private int p7HpTweenAccum;
    private int p7HpTweenDelay;
    private boolean p7DeathEffectActive;
    private boolean p7DeathEffectPlayerSide;
    private int p7DeathEffectSpriteId = -1;
    private int p7DeathEffectTicks;
    private int p7DeathEffectDuration;
    private byte[] p7EffectRow = new byte[0];
    private RainbowSkillAnimationPlayback p7RainbowSkillAnimation;
    private short[] p7SpeffectRow = new short[0];
    private int p7EffectChunk;
    private int p7SourceI;
    private int p7SourceJ;
    private int p7SourceK;
    private int p7SourceL;
    private boolean p7FlagM;
    private boolean p7FlagN;
    private boolean p7FlagZ;
    private boolean p7FlagA;
    private boolean p7FlagB;
    private boolean p7InitialTargetEffectGatePending;
    private boolean p7InitialTargetEffectGateReleased;
    private int p7SpecialType = -1;
    private int loseRevivePhase;
    private boolean p7SpecialPrepared;
    private boolean p7SpecialActive;
    private int p7SpecialTicks;
    private boolean p7LEffectActive;
    private boolean p7LEffectPlayerSide;
    private boolean p7LEffectDrawAfter;
    private int p7LEffectTicks;
    private int p7LEffectSpeffectId = -1;
    private short[] p7LEffectRow = new short[0];
    private boolean p7BaseHiddenPlayerSide;
    private boolean p7BaseHiddenEnemySide;
    private boolean p7KoBaseHiddenPlayerSide;
    private boolean p7KoBaseHiddenEnemySide;
    private int p7BaseStatePlayerSide;
    private int p7BaseStateEnemySide;
    private int p7BaseStateStartTickPlayerSide;
    private int p7BaseStateStartTickEnemySide;
    private P7ActorAnimation p7ActorAnimation;
    private BattleUnit activeQueueUnit;
    private boolean activeQueuePlayerSide;
    private int activeQueueBank;
    private int activeQueueBuffId = -1;
    private int activeQueueDebuffId = -1;
    private int activeQueueSlot = -1;
    private final int[] activeQueueOrderBank = new int[34];
    private final int[] activeQueueOrderId = new int[34];
    private final int[] activeQueueOrderSlot = new int[34];
    private int activeQueueOrderCount;
    private int activeQueueOrderIndex;
    private byte[] activeQueueVisualRow = new byte[0];
    private int activeQueueSegment;
    private int activeQueueTicks;
    private boolean activeQueueApplied;
    private P7ActorAnimation activeQueueActorAnimation;
    private boolean playerActiveQueueProcessedThisRound;
    private boolean enemyActiveQueueProcessedThisRound;
    private int catchPhase = -1;
    private int catchPhaseTicks = 0;
    private int catchChance = 0;
    private int catchRoll = -1;
    private boolean catchCaught;
    private boolean catchTraceWritten;
    private SpriteAnimator catchAnim;
    private boolean catchAnimHoldLast;
    private int catchEffectT0;
    private int catchEffectT1;
    private int catchEffectT2;
    private int catchEffectT3;
    private int catchEffectT4;
    private int[][] catchEffectSteps;
    private int catchEffectScale10;
    private int catchEffectDx;
    private int catchEffectDy;
    private String catchWinLog;
    private int catchStorageResult = -1;
    private int catchOpenBoxState = 0;
    private final ArrayList<PetState> sourceExpParticipants = new ArrayList();
    private final ArrayList<PetState> sourceExpDisplay = new ArrayList();
    private int expDisplayIndex;
    private PetState expCurrentPet;
    private BattleUnit expCurrentUnit;
    private boolean expPrepared;
    private boolean expEligible;
    private int expAward;
    private int expDisplayValue;
    private int expHoldTicks;
    private boolean expInitialFramePending;
    private int[] expOldStats = new int[4];
    private int[] expNewStats = new int[4];
    private boolean expLevelUpPending;
    private boolean expLevelUpApplied;
    private boolean expLearningSkill;
    private boolean expLearningConfirm;
    private boolean expLearningDeclineConfirm;
    private boolean expReplacingSkill;
    private boolean expReplaceConfirm;
    private int[] expLearnSkillIds = new int[0];
    private int expLearnSkillIndex;
    private int expSelectedLearnSkill = -1;
    private int expReplaceIncomingSkill = -1;
    private int npcVsEntryStep;
    private int npcVsEntryFrameIndex;
    private short[] enemyReplacementCposRow = new short[0];
    private int enemyReplacementTicks;
    private int enemyReplacementFrameTicks;
    private final boolean escapeAllowed;
    private final BattleAiProfile aiProfile;
    private final BattleAiDecisionEngine aiDecisionEngine = new BattleAiDecisionEngine();
    private final BattleAiEncounterCatalog.EncounterSpec aiV2Encounter;
    private final BattleAiMemory aiV2Memory;
    private final BattleAiV2RuntimeSelector.Mode aiV2Mode;
    private final BattleAiCampaignTelemetry campaignTelemetry;
    private final BattleAiShadowPlanner aiV2ShadowPlanner = new BattleAiShadowPlanner();
    private final BattleAiCanaryDecisionAdapter aiV2CanaryDecisionAdapter = new BattleAiCanaryDecisionAdapter();
    private final IdentityHashMap<PetState, BattleAiActorKey> aiV2PlayerActorKeys = new IdentityHashMap();
    private final IdentityHashMap<BattleUnit, Integer> aiLastSkill = new IdentityHashMap();
    private final IdentityHashMap<BattleUnit, Integer> aiRepeatCount = new IdentityHashMap();
    private int enemyAiItemsRemaining;
    private int enemyLastTacticalSwitchTurn = -999;
    private boolean enemyReplacementTactical;
    private boolean npcVictoryRewardResolved;
    private int npcVictoryRewardMoney;
    private final int npcVictoryRewardOverride;
    private final String repeatableRewardContext;

    VqsvBattleRuntime(BattleRequest battleRequest) {
        this.actorId = battleRequest.actorId();
        this.encounter = battleRequest.encounter().sourceValues();
        this.encounterQuality = battleRequest.encounter().quality;
        this.flags = battleRequest.flags().sourceValues();
        this.battleMode = battleRequest.mode().sourceValues();
        this.branchTargets = battleRequest.branchTargets().sourceValues();
        BattleRequest.RuntimeProfile runtimeProfile = battleRequest.runtimeProfile();
        this.forcedResultIndex = runtimeProfile.forcedResultIndex;
        this.sourceBattleSlice = runtimeProfile.sourceBattleSlice;
        this.npcEnemyEntry = runtimeProfile.npcEnemyEntry;
        this.capturePolicy = runtimeProfile.capturePolicy;
        this.sourceBattleLabel = runtimeProfile.sourceBattleLabel;
        this.captureSuccessResultIndex = runtimeProfile.captureSuccessResultIndex;
        this.playerDefeatResultIndex = runtimeProfile.playerDefeatResultIndex;
        this.playerDefeatResolution = runtimeProfile.playerDefeatResolution;
        this.escapeAllowed = runtimeProfile.escapeAllowed;
        this.aiProfile = runtimeProfile.aiProfile;
        this.npcVictoryRewardOverride = runtimeProfile.npcVictoryRewardOverride;
        this.repeatableRewardContext = runtimeProfile.repeatableRewardContext;
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = this.aiV2Encounter = runtimeProfile.aiEncounterKey.isEmpty() ? null : BattleAiEncounterCatalog.instance().byEncounterKey(runtimeProfile.aiEncounterKey);
        if (!runtimeProfile.aiEncounterKey.isEmpty() && this.aiV2Encounter == null) {
            throw new IllegalArgumentException("Unknown AI-v2 encounter identity " + runtimeProfile.aiEncounterKey);
        }
        this.aiV2Memory = this.aiV2Encounter == null ? null : new BattleAiMemory(this.aiV2Encounter.memoryHorizon);
        this.aiV2Mode = BattleAiV2RuntimeSelector.current();
        this.campaignTelemetry = BattleAiCampaignTelemetry.create(this.aiV2Encounter == null ? "" : this.aiV2Encounter.encounterKey, "1V1", this.aiV2Mode.name());
        this.enemyAiItemsRemaining = this.aiProfile.itemBudget;
    }

    void clearInputLatchForManualCheckpoint() {
        this.wasLeftPressed = false;
        this.wasRightPressed = false;
        this.wasUpPressed = false;
        this.wasDownPressed = false;
        this.commandConfirmQueued = false;
    }

    @Override
    public boolean handleMouseWheel(VqsvGameRuntime.Scene scene, int n) {
        if (n == 0) {
            return false;
        }
        if (this.state == BattleRuntimeState.P3_SKILL_LIST || scene.session.runtime.battleUiMode == VqsvBattleUiMode.SKILL || scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE_SKILL) {
            return this.mouseWheelSkillList(scene, n);
        }
        if (!this.isMouseWheelMenuList(scene)) {
            return false;
        }
        int n2 = scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE ? 6 : 5;
        int n3 = scene.battleMenuNames.length;
        if (n3 <= 0) {
            return true;
        }
        int n4 = Math.max(0, n3 - n2);
        if (n4 <= 0) {
            int n5 = scene.battleMenuIndex;
            scene.battleMenuIndex = Math.max(0, Math.min(n3 - 1, scene.battleMenuIndex + n));
            if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE) {
                scene.battleChoiceUi = scene.battleChoiceUi.withSourceCursor(scene.battleMenuIndex, scene.battleMenuScroll);
                this.syncLegacyMenuFromChoice(scene);
            } else {
                this.syncMenuRenderState(scene, false);
            }
            if (scene.battleMenuIndex != n5) {
                scene.session.story.trace().add("PC_QOL mouse wheel battle list selection state=" + this.state.label + " ui=" + String.valueOf((Object)scene.session.runtime.battleUiMode) + " index=" + scene.battleMenuIndex + " rows=" + n3);
            }
            return true;
        }
        int n6 = scene.battleMenuScroll;
        int n7 = scene.battleMenuIndex;
        scene.battleMenuScroll = Math.max(0, Math.min(n4, scene.battleMenuScroll + n));
        scene.battleMenuIndex = VqsvBattleRuntime.clampIndexIntoVisible(scene.battleMenuIndex, scene.battleMenuScroll, n3, n2);
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE) {
            scene.battleChoiceUi = scene.battleChoiceUi.withViewportScroll(scene.battleMenuIndex, scene.battleMenuScroll);
            this.syncLegacyMenuFromChoice(scene);
        } else {
            this.syncMenuRenderState(scene, false);
        }
        if (scene.battleMenuScroll != n6 || scene.battleMenuIndex != n7) {
            scene.session.story.trace().add("PC_QOL mouse wheel battle list scrollbar state=" + this.state.label + " ui=" + String.valueOf((Object)scene.session.runtime.battleUiMode) + " index=" + scene.battleMenuIndex + " scroll=" + scene.battleMenuScroll);
        }
        return true;
    }

    @Override
    public boolean pointerPressedScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        int[] nArray = this.scrollbarGeometry(scene);
        if (nArray == null || nArray[4] <= nArray[5] || !UiScrollbarMath.trackContains(n, n2, nArray[0], nArray[1], nArray[2], nArray[3])) {
            return false;
        }
        int n3 = UiScrollbarMath.thumbY(nArray[1], nArray[3], nArray[6], nArray[4], nArray[5], this.battleScrollbarScroll(scene, nArray[7]));
        if (UiScrollbarMath.thumbContains(n, n2, nArray[0], nArray[2], n3, nArray[6])) {
            this.scrollbarDragKind = nArray[7];
            this.scrollbarGrabOffset = n2 - n3;
            scene.session.story.trace().add("PC_QOL battle scrollbar drag begin kind=" + this.scrollbarDragKind + " ui=" + String.valueOf((Object)scene.session.runtime.battleUiMode) + " scroll=" + this.battleScrollbarScroll(scene, this.scrollbarDragKind));
        } else {
            int n4 = UiScrollbarMath.pageScrollWithThumbHeight(n2, this.battleScrollbarScroll(scene, nArray[7]), nArray[1], nArray[3], nArray[6], nArray[4], nArray[5]);
            this.applyBattleScrollbar(scene, nArray[7], n4, "track");
        }
        return true;
    }

    @Override
    public boolean scrollbarDragging() {
        return this.scrollbarDragKind != 0;
    }

    @Override
    public boolean dragScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (this.scrollbarDragKind == 0) {
            return false;
        }
        int[] nArray = this.scrollbarGeometry(scene);
        if (nArray == null || nArray[7] != this.scrollbarDragKind || nArray[4] <= nArray[5]) {
            this.scrollbarDragKind = 0;
            this.scrollbarGrabOffset = 0;
            return false;
        }
        int n3 = UiScrollbarMath.dragScrollWithThumbHeight(n2, this.scrollbarGrabOffset, nArray[1], nArray[3], nArray[6], nArray[4], nArray[5]);
        this.applyBattleScrollbar(scene, this.scrollbarDragKind, n3, "drag");
        return true;
    }

    @Override
    public void releaseScrollbar(VqsvGameRuntime.Scene scene) {
        if (this.scrollbarDragKind != 0) {
            scene.session.story.trace().add("PC_QOL battle scrollbar drag end kind=" + this.scrollbarDragKind + " ui=" + String.valueOf((Object)scene.session.runtime.battleUiMode) + " scroll=" + this.battleScrollbarScroll(scene, this.scrollbarDragKind));
        }
        this.scrollbarDragKind = 0;
        this.scrollbarGrabOffset = 0;
    }

    private void applyBattleScrollbar(VqsvGameRuntime.Scene scene, int n, int n2, String string) {
        if (n == 2) {
            int n3 = scene.battleSkillIds.length;
            int n4 = scene.battleSkillScroll;
            int n5 = scene.battleSkillIndex;
            scene.battleSkillScroll = Math.max(0, Math.min(Math.max(0, n3 - 5), n2));
            scene.battleSkillIndex = VqsvBattleRuntime.clampIndexIntoVisible(scene.battleSkillIndex, scene.battleSkillScroll, n3, 5);
            this.updateSkillScrollAndDescription(scene);
            if (scene.battleSkillScroll != n4 || scene.battleSkillIndex != n5) {
                scene.session.story.trace().add("PC_QOL battle scrollbar " + string + " kind=skill scroll=" + scene.battleSkillScroll + " selected=" + scene.battleSkillIndex + " rows=" + n3);
            }
            return;
        }
        int n6 = scene.battleMenuNames.length;
        int n7 = scene.battleMenuScroll;
        int n8 = scene.battleMenuIndex;
        int n9 = scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE ? 6 : 5;
        scene.battleMenuScroll = Math.max(0, Math.min(Math.max(0, n6 - n9), n2));
        scene.battleMenuIndex = VqsvBattleRuntime.clampIndexIntoVisible(scene.battleMenuIndex, scene.battleMenuScroll, n6, n9);
        this.syncMenuRenderState(scene, false);
        if (scene.battleMenuScroll != n7 || scene.battleMenuIndex != n8) {
            scene.session.story.trace().add("PC_QOL battle scrollbar " + string + " kind=list ui=" + String.valueOf((Object)scene.session.runtime.battleUiMode) + " scroll=" + scene.battleMenuScroll + " selected=" + scene.battleMenuIndex + " rows=" + n6);
        }
    }

    private int battleScrollbarScroll(VqsvGameRuntime.Scene scene, int n) {
        return n == 2 ? scene.battleSkillScroll : scene.battleMenuScroll;
    }

    private int[] scrollbarGeometry(VqsvGameRuntime.Scene scene) {
        VqsvBattleUiMode vqsvBattleUiMode = scene.session.runtime.battleUiMode;
        if ((this.state == BattleRuntimeState.P3_SKILL_LIST || vqsvBattleUiMode == VqsvBattleUiMode.SKILL || vqsvBattleUiMode == VqsvBattleUiMode.CHOICE_SKILL) && scene.battleSkillIds.length > 5) {
            int n = UiScrollbarMath.thumbHeight(111, scene.battleSkillIds.length, 5, 8);
            return new int[]{137, 90, 4, 111, scene.battleSkillIds.length, 5, n, 2};
        }
        if (vqsvBattleUiMode == VqsvBattleUiMode.CHOICE && scene.battleMenuNames.length > 5) {
            if (VqsvBattleRuntime.catchBattleChoiceHitLayout(scene)) {
                int n = UiScrollbarMath.thumbHeight(113, scene.battleMenuNames.length, 5, 9);
                return new int[]{115, 99, 5, 113, scene.battleMenuNames.length, 5, n, 1};
            }
            if (VqsvBattleRuntime.modernBattleChoiceHitLayout(scene)) {
                int n = UiScrollbarMath.thumbHeight(113, scene.battleMenuNames.length, 5, 9);
                return new int[]{210, 88, 6, 113, scene.battleMenuNames.length, 5, n, 1};
            }
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("choice.ui");
            int n = vqsvUiLayout.x(50, 183);
            int n2 = vqsvUiLayout.x(51, 183);
            int n3 = Math.min(n, n2);
            int n4 = Math.max(n + Math.max(1, vqsvUiLayout.w(50, 3)), n2 + Math.max(1, vqsvUiLayout.w(51, 4)));
            return new int[]{n3, vqsvUiLayout.y(50, 98), Math.max(1, n4 - n3), 72, scene.battleMenuNames.length, 5, 8, 1};
        }
        if (vqsvBattleUiMode == VqsvBattleUiMode.SHOP_BUY && scene.battleMenuNames.length > 5) {
            int n = UiScrollbarMath.thumbHeight(103, scene.battleMenuNames.length, 5, 9);
            return new int[]{217, 99, 6, 103, scene.battleMenuNames.length, 5, n, 1};
        }
        return null;
    }

    private boolean mouseWheelSkillList(VqsvGameRuntime.Scene scene, int n) {
        int n2 = scene.battleSkillIds.length;
        if (n2 <= 0) {
            return true;
        }
        int n3 = Math.max(0, n2 - 5);
        if (n3 <= 0) {
            int n4 = scene.battleSkillIndex;
            scene.battleSkillIndex = Math.max(0, Math.min(n2 - 1, scene.battleSkillIndex + n));
            this.updateSkillScrollAndDescription(scene);
            if (scene.battleSkillIndex != n4) {
                scene.session.story.trace().add("PC_QOL mouse wheel battle skill selection index=" + scene.battleSkillIndex + " rows=" + n2);
            }
            return true;
        }
        int n5 = scene.battleSkillScroll;
        int n6 = scene.battleSkillIndex;
        scene.battleSkillScroll = Math.max(0, Math.min(n3, scene.battleSkillScroll + n));
        scene.battleSkillIndex = VqsvBattleRuntime.clampIndexIntoVisible(scene.battleSkillIndex, scene.battleSkillScroll, n2, 5);
        this.updateSkillScrollAndDescription(scene);
        if (scene.battleSkillScroll != n5 || scene.battleSkillIndex != n6) {
            scene.session.story.trace().add("PC_QOL mouse wheel battle skill scrollbar index=" + scene.battleSkillIndex + " scroll=" + scene.battleSkillScroll);
        }
        return true;
    }

    private boolean isMouseWheelMenuList(VqsvGameRuntime.Scene scene) {
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_CONFIRM || scene.session.runtime.battleUiMode == VqsvBattleUiMode.WARNING) {
            return false;
        }
        return this.state == BattleRuntimeState.P4_ITEM_LIST || this.state == BattleRuntimeState.P5_PET_SWITCH || this.state == BattleRuntimeState.P11_SHOP || this.state == BattleRuntimeState.P16_ITEM_TARGET || this.state == BattleRuntimeState.P21_CATCH_LIST || scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE || scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE || scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_BUY;
    }

    private static int clampIndexIntoVisible(int n, int n2, int n3, int n4) {
        if (n3 <= 0) {
            return 0;
        }
        int n5 = Math.max(0, Math.min(n3 - 1, n));
        if (n5 < n2) {
            n5 = n2;
        } else if (n5 >= n2 + n4) {
            n5 = n2 + n4 - 1;
        }
        return Math.max(0, Math.min(n3 - 1, n5));
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.entered) {
            this.enterBattle(scene);
        }
        scene.session.runtime.battleStateName = this.state.label;
        if (this.state != BattleRuntimeState.DONE) {
            scene.session.runtime.battleOverlayTicks = 1;
        }
        if (this.bunnyTutorialWeakPromptActive) {
            return this.tickBunnyTutorialWeakPrompt(scene);
        }
        if (this.bunnyTutorialRetryPromptActive) {
            return this.tickBunnyTutorialRetryPrompt(scene);
        }
        switch (this.state) {
            case NPC_VS_ENTRY: {
                return this.tickNpcVsEntry(scene);
            }
            case P0_ENTRY: {
                return this.tickEntry(scene);
            }
            case P20_COMMAND: {
                return this.tickCommand(scene);
            }
            case P3_SKILL_LIST: {
                return this.tickSkillList(scene);
            }
            case P6_TARGET_SELECT: {
                return this.tickTargetSelect(scene);
            }
            case P21_CATCH_LIST: {
                return this.tickCatchList(scene);
            }
            case P17_CATCH_RESULT: {
                return this.tickCatchResult(scene);
            }
            case P4_ITEM_LIST: {
                return this.tickItemList(scene);
            }
            case P16_ITEM_TARGET: {
                return this.tickItemTarget(scene);
            }
            case P5_PET_SWITCH: {
                return this.tickPetSwitch(scene);
            }
            case P11_SHOP: {
                return this.tickShop(scene);
            }
            case P10_RUN: {
                return this.tickRun(scene);
            }
            case WARNING: {
                return this.tickWarning(scene);
            }
            case P2_SELECT_EXECUTE: {
                return this.tickSelectExecute(scene);
            }
            case P7_RESOLVE: {
                return this.tickResolve(scene);
            }
            case P12_ACTIVE_QUEUE: 
            case P13_ACTIVE_QUEUE: {
                return this.tickActiveQueue(scene);
            }
            case P15_PLAYER_SWITCH: {
                return this.tickPlayerSwitchTransition(scene);
            }
            case P15_ENEMY_REPLACEMENT: {
                return this.tickEnemyReplacement(scene);
            }
            case P1_DISPATCH: {
                return this.tickDispatch(scene);
            }
            case P8_WIN: {
                return this.tickWin(scene);
            }
            case P9_LOSE: {
                return this.tickLose(scene);
            }
            case P24_LOSE_REVIVE: {
                return this.tickLoseRevive(scene);
            }
            case EXIT_FADE: {
                return this.tickExit(scene);
            }
            case DONE: {
                return true;
            }
        }
        return false;
    }

    private void enterBattle(VqsvGameRuntime.Scene scene) {
        boolean bl;
        this.rainbowCharms = new RainbowCharmBattleState(scene.session.progression.rainbowCharms);
        BattleUnit[] battleUnitArray = this.enemyParty = this.enemyPartyFromEncounter(this.encounter);
        int n = battleUnitArray.length;
        for (int i = 0; i < n; ++i) {
            BattleUnit battleUnit = battleUnitArray[i];
            scene.session.progression.collection.markSeen(battleUnit.speciesId);
        }
        this.activeEnemyIndex = 0;
        this.pendingEnemyReplacementIndex = -1;
        this.selectActiveEnemy(this.activeEnemyIndex);
        this.p7KoBaseHiddenPlayerSide = false;
        this.p7KoBaseHiddenEnemySide = false;
        if (scene.session.pets.roster.isEmpty()) {
            throw new IllegalStateException("Source battle entered without player pet state; source game.k/game.g.I or op36/op87 setup must run before encounter=" + Arrays.toString(this.encounter));
        }
        this.initializeAiV2PlayerActorKeys(scene);
        this.resetSourcePetOrder(scene);
        this.playerRosterUnits.clear();
        this.campaignTelemetry.begin(this.sourcePetOrder.length, this.maximumPlayerRosterLevel(scene), this.maximumEnemyPartyLevel());
        this.setActiveSourcePetFlags(scene, 0);
        this.setPlayer(this.sourcePlayerUnit(scene, scene.session.pets.roster.get(0)));
        for (bl = false; bl < this.enemyParty.length; bl += 1) {
            int n2 = n = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.SKILL_SEAL) ? SOURCE_RANDOM.a("battle.rainbowCharm.skillSeal.enemy" + (int)(bl ? 1 : 0), 100, scene.session.story.trace()) : -1;
            if (!this.rainbowCharms.trySeal(this.enemyParty[bl], n)) continue;
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM skill_seal enemyIndex=" + (int)(bl ? 1 : 0) + " duration=2 slots=3 roll=" + n);
        }
        this.tracePetLifecycle(scene, "1V1_ENTRY_ACTIVE", 0);
        this.traitProjection.onBattleEnter(this.enemy, 0, this.turn, 0);
        this.traitProjection.onBattleEnter(this.player, 1, this.turn, 0);
        this.playerDisplayHp = this.player.hp();
        this.enemyDisplayHp = this.enemy.hp();
        this.resetSourceExpVectors(scene);
        this.addSourceExpParticipant(scene, scene.session.pets.roster.get(0), "battle entry active f[0]");
        scene.session.world.worldEventActor = this.actorId;
        scene.session.world.battleEventActor = this.actorId;
        scene.battleEncounter = Arrays.copyOf(this.encounter, this.encounter.length);
        scene.battleCanLose = this.flags.length > 0 && this.flags[0] == 0;
        scene.battleScriptLocksInput = this.flags.length > 1 && this.flags[1] == 0;
        scene.battleMode = this.battleMode.length > 0 ? this.battleMode[0] : -1;
        scene.battleBackgroundMode = this.battleMode.length > 1 ? this.battleMode[1] : -1;
        scene.battleBackgroundSnapshot = scene.session.world.useMap && scene.mapRenderer != null ? VqsvSceneView.captureBattleBackground(scene) : null;
        scene.battleResultIndex = -2;
        scene.battleBranchTarget = VqsvBattleRuntime.BATTLE_FLOW_ENGINE.decideBranch((BattleFlowEngine.BranchInput)new BattleFlowEngine.BranchInput((int)scene.battleResultIndex, (int[])this.branchTargets)).branchTarget;
        scene.battleCaptureTutorial = this.isBunnyCaptureBattle();
        if (this.isBunnyCaptureBattle()) {
            this.setBunnyTutorialState(scene, 0, 0, "battle entry");
        } else {
            this.setBunnyTutorialState(scene, -1, 0, "non-bunny battle");
        }
        this.setBattleCommandIndex(scene, 0);
        if (this.isBichThuyCaptureTutorial()) {
            this.setBattleCommandIndex(scene, 1);
            scene.session.story.trace().add("PORTED source scene2 room2 group0 op66 mode5 locks the tutorial command to catch");
        }
        this.syncRenderState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn");
        scene.session.story.trace().add("PORTED/PARTIAL battle state machine actor=" + this.actorId + " encounter=" + Arrays.toString(this.encounter) + " flags=" + Arrays.toString(this.flags) + " mode=" + Arrays.toString(this.battleMode) + " enemy=" + this.unitDebug(this.enemy) + " enemyPartySize=" + this.enemyParty.length + " player=" + this.unitDebug(this.player) + " sourcePetOrder=" + Arrays.toString(this.sourcePetOrder) + " branchTargets=" + Arrays.toString(this.branchTargets) + " sourceSlice=" + this.sourceBattleSlice + " npcEnemyEntry=" + this.npcEnemyEntry + " battleBackground=PORTED/PARTIAL game.k captures world renderer into game.d.c before game.i state 12; renderer falls back to black if snapshot missing states=P0/P20/P3/P6/P2/P7/P1/P8/P9; command UI/catch/items/animation still pending; " + VqsvBattleTables.sourceSummary());
        if (this.aiV2Encounter != null) {
            bl = this.aiV2Mode.canCommit(this.aiV2Encounter);
            scene.session.story.trace().add("UNIFIED-DESIGN AI-V2-A3 boundary encounter=" + this.aiV2Encounter.encounterKey + " mode=" + String.valueOf((Object)this.aiV2Mode) + " memoryHorizon=" + this.aiV2Encounter.memoryHorizon + " commitEligible=" + bl + " productionDecisionOwner=" + (bl ? (this.aiV2Mode == BattleAiV2RuntimeSelector.Mode.ELIGIBLE_ENCOUNTERS_V2 || this.aiV2Mode == BattleAiV2RuntimeSelector.Mode.ALL_ENCOUNTERS_V2 ? "ai-v2-live" : "ai-v2-canary") : "source-v1") + " fallbackDecisionOwner=source-v1 saveImpact=none");
        }
        scene.battlePlayerPowerPercent = 100;
        scene.battleEnemyPowerPercent = 100;
        this.prepareBattleEntryCpos(scene);
        this.entered = true;
        if (this.npcEnemyEntry) {
            this.enterNpcVsEntry(scene);
        } else {
            this.enterState(scene, BattleRuntimeState.P0_ENTRY, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            scene.effect.startFade(1, 0);
        }
    }

    private BattleUnit[] enemyPartyFromEncounter(int[] nArray) {
        int n = nArray != null && nArray.length > 3 && nArray.length % 3 == 0 ? nArray.length / 3 : 1;
        BattleUnit[] battleUnitArray = new BattleUnit[n];
        this.enemyPartyRender = new BattleRenderUnit[n];
        for (int i = 0; i < n; ++i) {
            int[] nArray2;
            if (nArray == null || nArray.length == 0) {
                nArray2 = new int[]{};
            } else if (n > 1) {
                nArray2 = new int[]{nArray[i * 3], this.effectiveEnemyLevel(i, nArray[i * 3], nArray[i * 3 + 1]), nArray[i * 3 + 2]};
            } else {
                if (this.encounterQuality > 0) {
                    int[] nArray3 = new int[4];
                    nArray3[0] = nArray[0];
                    nArray3[1] = nArray[1];
                    nArray3[2] = nArray[2];
                    v1 = nArray3;
                    nArray3[3] = this.encounterQuality;
                } else {
                    v1 = nArray2 = Arrays.copyOf(nArray, nArray.length);
                }
                if (nArray2.length > 1) {
                    nArray2[1] = this.effectiveEnemyLevel(0, nArray2[0], nArray2[1]);
                }
            }
            battleUnitArray[i] = BattleUnit.enemyFromEncounter(nArray2);
            this.enemyPartyRender[i] = VqsvBattleRenderAdapter.toRenderUnit(battleUnitArray[i], false);
        }
        return battleUnitArray;
    }

    private int effectiveEnemyLevel(int n, int n2, int n3) {
        if (this.aiV2Encounter != null) {
            List<BattleAiEncounterCatalog.MemberSpec> list = BattleAiEncounterCatalog.instance().members(this.aiV2Encounter.encounterKey);
            if (n >= 0 && n < list.size()) {
                BattleAiEncounterCatalog.MemberSpec memberSpec = list.get(n);
                if (memberSpec.sourceSpeciesId == n2 && memberSpec.sourceLevel == n3) {
                    return memberSpec.effectiveLevel;
                }
            }
        }
        return Math.max(1, Math.min(50, n3));
    }

    private void initializeAiV2PlayerActorKeys(VqsvGameRuntime.Scene scene) {
        this.aiV2PlayerActorKeys.clear();
        for (int i = 0; i < scene.session.pets.roster.size(); ++i) {
            this.aiV2PlayerActorKeys.put(scene.session.pets.roster.get(i), BattleAiActorKey.playerMember(i + 1));
        }
    }

    private BattleAiActorKey aiV2PlayerActorKey(VqsvGameRuntime.Scene scene) {
        if (scene.session.pets.roster.isEmpty()) {
            return BattleAiActorKey.playerMember(1);
        }
        PetState petState = scene.session.pets.roster.get(0);
        BattleAiActorKey battleAiActorKey = this.aiV2PlayerActorKeys.get(petState);
        if (battleAiActorKey != null) {
            return battleAiActorKey;
        }
        battleAiActorKey = BattleAiActorKey.playerMember(this.aiV2PlayerActorKeys.size() + 1);
        this.aiV2PlayerActorKeys.put(petState, battleAiActorKey);
        return battleAiActorKey;
    }

    private BattleAiActorKey aiV2EnemyActorKey(BattleUnit battleUnit) {
        for (int i = 0; i < this.enemyParty.length; ++i) {
            if (this.enemyParty[i] != battleUnit) continue;
            return BattleAiActorKey.npcMember(i + 1);
        }
        throw new IllegalArgumentException("Battle AI enemy unit is outside the encounter roster");
    }

    private BattleAiActorKey aiV2ActorKey(VqsvGameRuntime.Scene scene, BattleUnit battleUnit) {
        return battleUnit != null && battleUnit.ownerSide == 1 ? this.aiV2EnemyActorKey(battleUnit) : this.aiV2PlayerActorKey(scene);
    }

    private void enterNpcVsEntry(VqsvGameRuntime.Scene scene) {
        Actor actor;
        this.npcVsEntryTicks = 0;
        this.npcVsEntryStep = 0;
        this.npcVsEntryFrameIndex = 0;
        scene.battleNpcEnemyEntryVisible = true;
        scene.battleNpcEnemyEntryTick = 0;
        scene.battleNpcEnemyEntryStep = 0;
        scene.battleNpcEnemyEntryFrame = NPC_ENEMY_TIMELINE[0][0];
        scene.battleNpcEnemyPlayerCount = Math.max(0, Math.min(6, scene.session.pets.roster.size()));
        scene.battleNpcEnemyEnemyCount = Math.max(0, Math.min(6, this.enemyParty == null ? 0 : this.enemyParty.length));
        scene.battleNpcEnemyPlayerVisualId = scene.player.spriteIndex;
        Actor actor2 = actor = this.actorId >= 0 && this.actorId < scene.actors.length ? scene.actors[this.actorId] : null;
        scene.battleNpcEnemyEnemyVisualId = actor != null ? actor.spriteIndex : (this.enemy != null ? this.enemyRender.visualId : -1);
        this.syncNpcEnemyEntryRenderState(scene);
        scene.session.story.trace().add("PORTED/PARTIAL battle NPC entry game.h.at()/b(step,frame) ui=/data/ui/npcEnemy.ui sprite=296 timeline=A[[0],[1],[2],[3],[4..8],[9],[10],[11,12],[13],[14..20],[21],[22]] playerCount=" + scene.battleNpcEnemyPlayerCount + " enemyCount=" + scene.battleNpcEnemyEnemyCount + " playerActorSprite=" + scene.battleNpcEnemyPlayerVisualId + " enemyActorSprite=" + scene.battleNpcEnemyEnemyVisualId + " sourceBattleLabel=" + this.sourceBattleLabel + " sourceBattleSlice=" + this.sourceBattleSlice + " actorVisualMapping=PORTED/PARTIAL");
        this.enterState(scene, BattleRuntimeState.NPC_VS_ENTRY, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 0);
    }

    private boolean tickNpcVsEntry(VqsvGameRuntime.Scene scene) {
        if (this.npcVsEntryStep < NPC_ENEMY_TIMELINE.length) {
            short[] sArray = NPC_ENEMY_TIMELINE[this.npcVsEntryStep];
            int n = sArray[this.npcVsEntryFrameIndex];
            scene.battleNpcEnemyEntryVisible = true;
            scene.battleNpcEnemyEntryTick = this.npcVsEntryTicks++;
            scene.battleNpcEnemyEntryStep = this.npcVsEntryStep++;
            scene.battleNpcEnemyEntryFrame = n;
            this.syncNpcEnemyEntryRenderState(scene);
            ++this.npcVsEntryFrameIndex;
            if (this.npcVsEntryFrameIndex >= sArray.length) {
                this.npcVsEntryFrameIndex = 0;
            }
            return false;
        }
        scene.battleNpcEnemyEntryVisible = false;
        scene.battleNpcEnemyEntryStep = -1;
        scene.battleNpcEnemyEntryFrame = -1;
        this.syncNpcEnemyEntryRenderState(scene);
        this.enterState(scene, BattleRuntimeState.P0_ENTRY, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
        scene.effect.startFade(1, 0);
        return false;
    }

    private boolean tickEntry(VqsvGameRuntime.Scene scene) {
        if (!scene.effect.doneOverlay(scene)) {
            this.applyBattleEntryCposOffset(scene);
            return false;
        }
        scene.effect.clearOverlay();
        if (this.countdown()) {
            this.applyBattleEntryCposOffset(scene);
            return false;
        }
        if (this.battleEntryCposActive && !this.tickBattleEntryCpos(scene)) {
            return false;
        }
        this.clearBattleEntryCposOffset(scene);
        this.enterState(scene, BattleRuntimeState.P1_DISPATCH, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
        return false;
    }

    private void prepareBattleEntryCpos(VqsvGameRuntime.Scene scene) {
        int n = this.sourceCposGroup();
        ArrayList<short[]> arrayList = new ArrayList<short[]>();
        for (int i = 0; i < 2; ++i) {
            short[] sArray = VqsvBattleAnimationTables.instance().cposRow(n, i);
            if (sArray.length < 4) continue;
            arrayList.add(sArray);
        }
        this.battleEntryCposRows = (short[][])arrayList.toArray((T[])new short[arrayList.size()][]);
        this.battleEntryActorIndex = 0;
        this.battleEntryFrame = 0;
        this.battleEntryFrameTicks = 0;
        this.battleEntryCposActive = this.battleEntryCposRows.length > 0;
        this.applyBattleEntryCposOffset(scene);
        this.updateBattleEntryPowerPercent(scene);
        scene.session.story.trace().add("PORTED/PARTIAL battle P0 entry cpos start group=" + n + " actors=" + this.battleEntryCposRows.length + " source=game.d.an[r][G] from /data/script/cpos.mid marker/al sprite294 rendered as footprint marker with cpos offsets powerPercent=game.h.a(b,b,b,i,total) widgets58/59");
    }

    private boolean tickBattleEntryCpos(VqsvGameRuntime.Scene scene) {
        this.applyBattleEntryCposOffset(scene);
        this.updateBattleEntryPowerPercent(scene);
        ++this.battleEntryFrameTicks;
        if (this.battleEntryFrameTicks <= 1) {
            return false;
        }
        this.battleEntryFrameTicks = 0;
        ++this.battleEntryFrame;
        if (this.battleEntryFrame < this.battleEntryFrameCount(this.battleEntryActorIndex)) {
            return false;
        }
        ++this.battleEntryActorIndex;
        this.battleEntryFrame = 0;
        if (this.battleEntryActorIndex < this.battleEntryCposRows.length) {
            this.applyBattleEntryCposOffset(scene);
            return false;
        }
        this.battleEntryCposActive = false;
        this.clearBattleEntryCposOffset(scene);
        this.updateBattleEntryPowerPercent(scene);
        scene.session.story.trace().add("PORTED/PARTIAL battle P0 entry cpos complete next=P1/P20 group=" + this.sourceCposGroup() + " playerPower=" + scene.battlePlayerPowerPercent + " enemyPower=" + scene.battleEnemyPowerPercent);
        return true;
    }

    private void updateBattleEntryPowerPercent(VqsvGameRuntime.Scene scene) {
        int n = this.sourceFinalPlayerPowerPercent();
        int n2 = this.sourceFinalEnemyPowerPercent();
        if (!this.battleEntryCposActive) {
            scene.battlePlayerPowerPercent = n;
            scene.battleEnemyPowerPercent = n2;
            return;
        }
        int n3 = 100;
        int n4 = 100;
        if (this.battleEntryActorIndex > 0) {
            n4 = n2;
        } else if (this.battleEntryActorIndex == 0) {
            n4 = this.interpolateEntryPowerPercent(n2, this.battleEntryFrame + 1, this.battleEntryFrameCount(0));
        }
        if (this.battleEntryActorIndex > 1) {
            n3 = n;
        } else if (this.battleEntryActorIndex == 1) {
            n3 = this.interpolateEntryPowerPercent(n, this.battleEntryFrame + 1, this.battleEntryFrameCount(1));
        }
        scene.battlePlayerPowerPercent = n3;
        scene.battleEnemyPowerPercent = n4;
    }

    private int interpolateEntryPowerPercent(int n, int n2, int n3) {
        int n4 = Math.max(1, n3);
        int n5 = Math.max(0, Math.min(n4, n2));
        if (n > 100) {
            return 100 + n5 * (n - 100) / n4;
        }
        if (n < 100) {
            return 100 - n5 * (100 - n) / n4;
        }
        return 100;
    }

    private int sourceFinalPlayerPowerPercent() {
        byte by = this.player.elementRelationTo(this.enemy);
        if (by == 0) {
            return 300;
        }
        if (by == 1) {
            return 60;
        }
        return 100;
    }

    private int sourceFinalEnemyPowerPercent() {
        byte by = this.player.elementRelationTo(this.enemy);
        if (by == 0) {
            return 60;
        }
        if (by == 1) {
            return 300;
        }
        return 100;
    }

    private void applyBattleEntryCposOffset(VqsvGameRuntime.Scene scene) {
        this.clearBattleEntryCposOffset(scene);
        if (!this.battleEntryCposActive) {
            return;
        }
        this.applyBattleEntryActorCposOffset(scene, 0, this.battleEntryActorIndex == 0 ? this.battleEntryFrame : (this.battleEntryActorIndex > 0 ? Integer.MAX_VALUE : 0));
        this.applyBattleEntryActorCposOffset(scene, 1, this.battleEntryActorIndex == 1 ? this.battleEntryFrame : (this.battleEntryActorIndex > 1 ? Integer.MAX_VALUE : 0));
    }

    private void applyBattleEntryActorCposOffset(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n < 0 || n >= this.battleEntryCposRows.length) {
            return;
        }
        short[] sArray = this.battleEntryCposRows[n];
        int n3 = sArray.length / 4;
        if (n3 <= 0) {
            return;
        }
        int n4 = Math.max(0, Math.min(n3 - 1, n2));
        int n5 = n4 << 2;
        int n6 = n3 - 1 << 2;
        int n7 = sArray[n5] - sArray[n6];
        int n8 = sArray[n5 + 1] - sArray[n6 + 1];
        if (n == 0) {
            scene.battleP7EnemyOffsetX = n7;
            scene.battleP7EnemyOffsetY = n8;
        } else if (n == 1) {
            scene.battleP7PlayerOffsetX = n7;
            scene.battleP7PlayerOffsetY = n8;
        }
    }

    private void clearBattleEntryCposOffset(VqsvGameRuntime.Scene scene) {
        scene.battleP7PlayerOffsetX = 0;
        scene.battleP7PlayerOffsetY = 0;
        scene.battleP7EnemyOffsetX = 0;
        scene.battleP7EnemyOffsetY = 0;
    }

    private int battleEntryFrameCount(int n) {
        if (n < 0 || n >= this.battleEntryCposRows.length) {
            return 0;
        }
        return this.battleEntryCposRows[n].length / 4;
    }

    private boolean tickDispatch(VqsvGameRuntime.Scene scene) {
        int n;
        if (this.countdown()) {
            return false;
        }
        int n2 = n = this.rainbowCharms == null ? 0 : this.rainbowCharms.tryEmergencyHeal(this.player);
        if (n > 0) {
            this.playerDisplayHp = this.player.hp();
            scene.battleLog = "B\u00f9a Cao c\u1ea5p tr\u1ecb li\u1ec7u h\u1ed3i " + n + " HP.";
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM emergency_self_heal amount=" + n + " hp=" + this.player.hp());
        }
        boolean bl = this.player.alive();
        boolean bl2 = this.enemy.alive();
        boolean bl3 = bl && bl2 && this.isKidnappingBattle();
        boolean bl4 = bl && bl2 && !bl3 && !this.enemyActionThisRound && !this.playerActionThisRound;
        boolean bl5 = bl4 && this.player != null && this.player.hasSourceFormStatus(7);
        boolean bl6 = bl4 && this.enemy != null && this.enemy.hasSourceFormStatus(7);
        BattleFlowEngine.DispatchResult dispatchResult = BATTLE_FLOW_ENGINE.decideDispatch(new BattleFlowEngine.DispatchInput(bl, bl2, bl3, this.playerActionThisRound, this.enemyActionThisRound, bl5, bl6, this.playerRender.speed, this.enemyRender.speed));
        if (dispatchResult.reason == BattleFlowEngine.PriorityReason.HELD_ITEM7) {
            scene.session.story.trace().add("PORTED battle held item7 turn priority source=game.d.T f(7) playerHeld=" + bl5 + " enemyHeld=" + bl6 + " playerFirst=" + (dispatchResult.command == BattleFlowEngine.DispatchCommand.PLAYER_TURN) + " playerSpeed=" + this.playerRender.speed + " enemySpeed=" + this.enemyRender.speed);
        }
        switch (dispatchResult.command) {
            case PLAYER_DEFEATED: {
                this.handleDeadBattleUnit(scene, this.player, true, "P1 dispatch");
                return false;
            }
            case ENEMY_DEFEATED: {
                this.handleDeadBattleUnit(scene, this.enemy, false, "P1 dispatch");
                return false;
            }
            case PLAYER_TURN: {
                if (this.tryEnterActiveQueue(scene, this.player, true)) {
                    return false;
                }
                this.currentActorPlayer = true;
                this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
                return false;
            }
            case ENEMY_TURN: {
                if (this.tryEnterActiveQueue(scene, this.enemy, false)) {
                    return false;
                }
                this.currentActorPlayer = false;
                this.executeEnemyAiDecision(scene);
                return false;
            }
            case RESET_ROUND: {
                this.player.tickVqsv4BleedingRoundEnd();
                this.enemy.tickVqsv4BleedingRoundEnd();
                this.traitProjection.onRoundEnd(this.player, 1, this.turn, 0);
                this.traitProjection.onRoundEnd(this.enemy, 0, this.turn, 0);
                this.applySourceBadgeRoundGrowth(scene);
                this.playerActionThisRound = false;
                this.enemyActionThisRound = false;
                this.playerPetPersistedOnExit = false;
                this.playerActiveQueueProcessedThisRound = false;
                this.enemyActiveQueueProcessedThisRound = false;
                ++this.turn;
                this.enterState(scene, BattleRuntimeState.P1_DISPATCH, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
                return false;
            }
        }
        throw new IllegalStateException("Unsupported battle dispatch command " + String.valueOf((Object)dispatchResult.command));
    }

    private boolean tryEnterActiveQueue(VqsvGameRuntime.Scene scene, BattleUnit battleUnit, boolean bl) {
        boolean bl2 = battleUnit != null;
        boolean bl3 = bl ? this.playerActiveQueueProcessedThisRound : this.enemyActiveQueueProcessedThisRound;
        BattleActionEngine.ActiveGateResult activeGateResult = BATTLE_ACTION_ENGINE.decideActiveGate(new BattleActionEngine.ActiveGateInput(bl2, bl3, bl2 && battleUnit.hasBuff(13), bl2 && battleUnit.hasBuff(14)));
        if (activeGateResult.outcome == BattleActionEngine.ActiveGateOutcome.SKIP) {
            return false;
        }
        if (activeGateResult.clearDebuffs) {
            battleUnit.clearDebuffs();
        }
        int[][] nArrayArray = new int[][]{battleUnit.activeStatusIds(0), battleUnit.activeStatusIds(1), battleUnit.activeStatusIds(2)};
        BattleActionEngine.ActiveOrderResult activeOrderResult = BATTLE_ACTION_ENGINE.planActiveOrder(new BattleActionEngine.ActiveOrderInput(nArrayArray));
        if (activeOrderResult.outcome == BattleActionEngine.ActiveOrderOutcome.EMPTY) {
            return false;
        }
        Arrays.fill(this.activeQueueOrderBank, -1);
        Arrays.fill(this.activeQueueOrderId, -1);
        Arrays.fill(this.activeQueueOrderSlot, -1);
        this.activeQueueOrderCount = activeOrderResult.effectIds.length;
        System.arraycopy(activeOrderResult.banks, 0, this.activeQueueOrderBank, 0, this.activeQueueOrderCount);
        System.arraycopy(activeOrderResult.effectIds, 0, this.activeQueueOrderId, 0, this.activeQueueOrderCount);
        System.arraycopy(activeOrderResult.slots, 0, this.activeQueueOrderSlot, 0, this.activeQueueOrderCount);
        this.activeQueueUnit = battleUnit;
        this.activeQueuePlayerSide = bl;
        this.activeQueueOrderIndex = 0;
        BattleRuntimeState battleRuntimeState = bl ? BattleRuntimeState.P13_ACTIVE_QUEUE : BattleRuntimeState.P12_ACTIVE_QUEUE;
        this.enterState(scene, battleRuntimeState, scene.battleLog, 0);
        scene.session.story.trace().add("PORTED/PARTIAL battle " + battleRuntimeState.label + " active queue source order count=" + this.activeQueueOrderCount + " side=" + (bl ? "player" : "enemy"));
        this.startNextActiveQueueEntry(scene, false);
        return true;
    }

    private boolean tickActiveQueue(VqsvGameRuntime.Scene scene) {
        if (this.activeQueueUnit == null || this.activeQueueBank < 0) {
            this.finishActiveQueue(scene, true);
            return false;
        }
        if (this.activeQueueSegment < this.activeQueueSegmentCount()) {
            ++this.activeQueueTicks;
            this.tickActiveQueueActorAnimation(scene);
            this.syncActiveQueueRenderState(scene);
            if (this.activeQueueActorTriggerMatched() && this.activeQueueSegment + 1 < this.activeQueueSegmentCount()) {
                ++this.activeQueueSegment;
                this.activeQueueTicks = 0;
                this.prepareActiveQueueSegment(scene);
                this.syncActiveQueueRenderState(scene);
                return false;
            }
            if (this.activeQueueVisualValue(0) == 0 && !this.activeQueueActorActionComplete()) {
                return false;
            }
            if (this.activeQueueVisualValue(0) != 0 && this.activeQueueTicks <= this.activeQueueSegmentDuration()) {
                return false;
            }
            ++this.activeQueueSegment;
            this.activeQueueTicks = 0;
            if (this.activeQueueSegment < this.activeQueueSegmentCount()) {
                this.prepareActiveQueueSegment(scene);
                this.syncActiveQueueRenderState(scene);
                return false;
            }
        }
        if (!this.activeQueueApplied) {
            this.applyActiveQueueCurrentEntry(scene, true);
            this.activeQueueApplied = true;
            this.activeQueueTicks = 0;
            return false;
        }
        ++this.activeQueueTicks;
        this.syncRenderState(scene, scene.battleLog);
        this.syncActiveQueueBookkeeping(scene);
        if (this.activeQueueTicks < 6) {
            return false;
        }
        ++this.activeQueueOrderIndex;
        this.startNextActiveQueueEntry(scene, true);
        return false;
    }

    private void startNextActiveQueueEntry(VqsvGameRuntime.Scene scene, boolean bl) {
        block5: while (this.activeQueueOrderIndex < this.activeQueueOrderCount) {
            this.activeQueueBank = this.activeQueueOrderBank[this.activeQueueOrderIndex];
            this.activeQueueBuffId = this.activeQueueIsBuff() ? this.activeQueueOrderId[this.activeQueueOrderIndex] : -1;
            this.activeQueueDebuffId = this.activeQueueIsDebuff() ? this.activeQueueOrderId[this.activeQueueOrderIndex] : -1;
            this.activeQueueSlot = this.activeQueueOrderSlot[this.activeQueueOrderIndex];
            BattleActionEngine.ActiveEntryResult activeEntryResult = BATTLE_ACTION_ENGINE.decideActiveEntry(new BattleActionEngine.ActiveEntryInput(this.activeQueueStillActive(), this.activeQueueBank, this.activeQueueEffectId()));
            switch (activeEntryResult.outcome) {
                case SKIP_INACTIVE: {
                    ++this.activeQueueOrderIndex;
                    continue block5;
                }
                case APPLY_WITHOUT_VISUAL: {
                    this.applyActiveQueueCurrentEntry(scene, false);
                    ++this.activeQueueOrderIndex;
                    if (this.activeQueueUnit.alive()) continue block5;
                    this.finishActiveQueue(scene, this.activeQueueOrderIndex >= this.activeQueueOrderCount);
                    return;
                }
                case START_VISUAL: {
                    break;
                }
                default: {
                    throw new IllegalStateException("Unsupported active queue entry outcome " + String.valueOf((Object)activeEntryResult.outcome));
                }
            }
            this.activeQueueVisualRow = VqsvBattleAnimationTables.instance().bufDebufVisualRow(this.activeQueueBank, this.activeQueueEffectId());
            this.activeQueueSegment = 0;
            this.activeQueueTicks = 0;
            this.activeQueueApplied = false;
            this.prepareActiveQueueSegment(scene);
            this.syncActiveQueueRenderState(scene);
            scene.session.story.trace().add("PORTED battle " + this.state.label + " active queue visual start bank=" + this.activeQueueBank + " id=" + this.activeQueueEffectId() + " slot=" + this.activeQueueSlot + " order=" + this.activeQueueOrderIndex + "/" + this.activeQueueOrderCount + " visual=" + this.activeQueueVisualLabel() + " duration=" + this.activeQueueDuration());
            return;
        }
        this.finishActiveQueue(scene, true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void applyActiveQueueCurrentEntry(VqsvGameRuntime.Scene scene, boolean bl) {
        BattleUnit.setRandomTrace(BATTLE_RANDOM, scene.session.story.trace(), "battle.status.traits.turn" + this.turn + ".slot" + this.activeQueueSlot);
        try {
            int n3;
            int n4;
            int n5 = this.activeQueueUnit.hp();
            short s = this.activeQueueUnit.currentStats[4];
            short s2 = this.activeQueueUnit.currentStats[3];
            short s3 = this.activeQueueUnit.currentStats[2];
            if (this.activeQueueIsBuff()) {
                n4 = this.activeQueueBuffId == 3 || this.activeQueueBuffId == 13 ? 0 : this.activeQueueUnit.tickSourceBuff(this.activeQueueBuffId, this.activeQueueSlot, n -> this.projectBattleHealing(this.activeQueueUnit, this.activeQueueUnit, n));
                n3 = 0;
            } else if (this.activeQueueBank == 1) {
                n4 = 0;
                StatusInstance statusInstance = this.activeQueueUnit.statusState.get(1, this.activeQueueDebuffId);
                BattleUnit battleUnit2 = statusInstance == null ? null : this.resolveDebuffSource(statusInstance.sourceSide, statusInstance.sourceSlot);
                int n6 = battleUnit2 == null ? 0 : battleUnit2.hp();
                PetTraitDamageKind petTraitDamageKind = this.activeQueueDebuffId == 3 ? PetTraitDamageKind.DELAYED : PetTraitDamageKind.TURN_DAMAGE;
                n3 = this.activeQueueUnit.tickSourceDebuff(this.activeQueueDebuffId, this.activeQueueSlot, n -> this.traitProjection.beforeDamage(null, 0, this.activeQueueUnit, this.traitSlot(this.activeQueueUnit), this.turn, 0, -1, n, petTraitDamageKind), this::resolveDebuffSource, (battleUnit, n) -> this.projectBattleHealing((BattleUnit)battleUnit, (BattleUnit)battleUnit, (int)n));
                if (this.activeQueueUnit.hp() < n5) {
                    this.traitProjection.afterDamage(battleUnit2, battleUnit2 == null ? 0 : this.traitSlot(battleUnit2), this.activeQueueUnit, this.traitSlot(this.activeQueueUnit), this.turn, 0, n5, petTraitDamageKind);
                }
                if (battleUnit2 != null && battleUnit2.hp() > n6) {
                    this.traitProjection.afterHealing(battleUnit2, this.traitSlot(battleUnit2), this.turn);
                }
            } else {
                n4 = 0;
                if (this.activeQueueDebuffId == 3 || this.activeQueueDebuffId == 5) {
                    StatusInstance statusInstance = this.activeQueueUnit.statusState.get(2, this.activeQueueDebuffId);
                    BattleUnit battleUnit3 = statusInstance == null ? null : this.resolveDebuffSource(statusInstance.sourceSide, statusInstance.sourceSlot);
                    int n7 = battleUnit3 == null ? -1 : this.traitSlot(battleUnit3);
                    RainbowCharmCorrosionMechanics.TickResult tickResult = this.activeQueueUnit.tickRainbowCharmCorrosionStatus(this.activeQueueDebuffId, this.rainbowCharms == null ? 0 : this.rainbowCharms.corrosionDamageBonus(battleUnit3), n2 -> this.traitProjection.beforeDamage(battleUnit3, n7, this.activeQueueUnit, this.traitSlot(this.activeQueueUnit), this.turn, 0, -1, n2, PetTraitDamageKind.TURN_DAMAGE));
                    n3 = tickResult.committedDamage;
                    if (n3 > 0) {
                        this.traitProjection.afterDamage(battleUnit3, n7, this.activeQueueUnit, this.traitSlot(this.activeQueueUnit), this.turn, 0, n5, PetTraitDamageKind.TURN_DAMAGE);
                    }
                } else {
                    n3 = 0;
                    this.activeQueueUnit.tickRainbowOwnerStatus(this.activeQueueDebuffId);
                }
            }
            if (n4 > 0) {
                this.traitProjection.afterHealing(this.activeQueueUnit, this.traitSlot(this.activeQueueUnit), this.turn);
            }
            this.clearActiveQueueSpecialRenderState(scene);
            if (bl && (this.activeQueueUnit.hp() < n5 || n3 > 0)) {
                scene.battleP7PostEffectVisible = true;
                scene.battleP7PostEffectPlayerSide = this.activeQueuePlayerSide;
                scene.battleP7PostEffectText = "" + Math.min(-1, this.activeQueueUnit.hp() - n5);
            } else if (bl && n4 > 0) {
                scene.battleP7PostEffectVisible = true;
                scene.battleP7PostEffectPlayerSide = this.activeQueuePlayerSide;
                scene.battleP7PostEffectText = "+" + n4;
            }
            this.syncRenderState(scene, scene.battleLog);
            this.syncActiveQueueBookkeeping(scene);
            scene.session.story.trace().add("PORTED battle " + this.state.label + " active queue apply bank=" + this.activeQueueBank + " id=" + this.activeQueueEffectId() + " slot=" + this.activeQueueSlot + " visualText=" + bl + " attack " + s3 + "->" + this.activeQueueUnit.currentStats[2] + " speed " + s + "->" + this.activeQueueUnit.currentStats[4] + " defense " + s2 + "->" + this.activeQueueUnit.currentStats[3] + " hp " + n5 + "->" + this.activeQueueUnit.hp() + " duration=" + this.activeQueueDuration() + " active=" + this.activeQueueStillActive());
        }
        finally {
            BattleUnit.clearRandomTrace();
        }
    }

    private void finishActiveQueue(VqsvGameRuntime.Scene scene, boolean bl) {
        boolean bl2;
        if (this.activeQueuePlayerSide) {
            this.playerActiveQueueProcessedThisRound = true;
        } else {
            this.enemyActiveQueueProcessedThisRound = true;
        }
        BattleUnit battleUnit = this.activeQueueUnit;
        boolean bl3 = this.activeQueuePlayerSide;
        BattleActionEngine.ActiveFinishResult activeFinishResult = BATTLE_ACTION_ENGINE.decideActiveFinish(new BattleActionEngine.ActiveFinishInput(battleUnit != null, battleUnit != null && battleUnit.alive(), bl, bl3, battleUnit != null && battleUnit.hasDebuff(9)));
        this.clearActiveQueueState(scene);
        boolean bl4 = battleUnit != null && battleUnit.alive() && bl && battleUnit.consumePetrifiedAction();
        boolean bl5 = bl2 = !bl4 && battleUnit != null && battleUnit.alive() && bl && battleUnit.consumeVqsv4SleepAction();
        if (bl4 || bl2) {
            if (bl3) {
                this.playerActionThisRound = true;
            } else {
                this.enemyActionThisRound = true;
            }
            String string = "H\u00f3a \u0110\u00e1 c\u00f3 hi\u1ec7u l\u1ef1c: Pet m\u1ea5t h\u00e0nh \u0111\u1ed9ng k\u1ebf ti\u1ebfp, s\u00e1t th\u01b0\u01a1ng nh\u1eadn gi\u1ea3m 30%.";
            if (bl2) {
                string = "Ng\u1ee7 c\u00f3 hi\u1ec7u l\u1ef1c: Pet m\u1ea5t h\u00e0nh \u0111\u1ed9ng k\u1ebf ti\u1ebfp.";
            }
            scene.session.story.trace().add("CVST-C2A petrified action consumed side=" + (bl3 ? "player" : "enemy") + " ownerSlot=" + battleUnit.formationSlot);
            this.enterState(scene, BattleRuntimeState.P1_DISPATCH, string, 6);
            return;
        }
        switch (activeFinishResult.outcome) {
            case RETURN_DISPATCH: {
                this.enterState(scene, BattleRuntimeState.P1_DISPATCH, scene.battleLog, 6);
                return;
            }
            case HANDLE_DEFEAT: {
                this.handleDeadBattleUnit(scene, battleUnit, bl3, "P12/P13 active queue");
                return;
            }
            case PLAYER_SELECT_EXECUTE: {
                this.currentActorPlayer = true;
                this.enterState(scene, BattleRuntimeState.P2_SELECT_EXECUTE, this.unitName(battleUnit), 6);
                return;
            }
            case PLAYER_COMMAND: {
                this.currentActorPlayer = true;
                this.enterCommandState(scene, scene.battleLog, 6);
                return;
            }
            case ENEMY_SELECT_EXECUTE: {
                this.currentActorPlayer = false;
                this.executeEnemyAiDecision(scene);
                return;
            }
        }
        throw new IllegalStateException("Unsupported active queue finish outcome " + String.valueOf((Object)activeFinishResult.outcome));
    }

    private void prepareActiveQueueSegment(VqsvGameRuntime.Scene scene) {
        int n = this.activeQueueSpeffectId();
        this.p7SpeffectRow = VqsvBattleAnimationTables.instance().speffectRow(n);
        int n2 = this.p7SpecialType = this.p7SpeffectRow.length > 0 ? this.p7SpeffectRow[0] : -1;
        if (this.activeQueueVisualValue(0) == 0) {
            this.activeQueueActorAnimation = new P7ActorAnimation(this.activeQueuePlayerSide, this.activeQueueVisualValue(1), this.activeQueueVisualValue(2));
            this.activeQueueActorAnimation.start();
        } else {
            this.activeQueueActorAnimation = null;
        }
        scene.session.story.trace().add("PORTED/PARTIAL battle " + this.state.label + " active queue visual bank=" + this.activeQueueBank + " buff=" + this.activeQueueBuffId + " debuff=" + this.activeQueueDebuffId + " segment=" + this.activeQueueSegment + " speffect=" + n + " row=" + Arrays.toString(this.p7SpeffectRow));
    }

    private int activeQueueEffectId() {
        return this.activeQueueIsBuff() ? this.activeQueueBuffId : this.activeQueueDebuffId;
    }

    private int activeQueueSegmentCount() {
        return this.activeQueueVisualRow.length / 4;
    }

    private int activeQueueSpeffectId() {
        return this.activeQueueVisualValue(0) == 1 ? this.activeQueueVisualValue(1) : -1;
    }

    private int activeQueueVisualValue(int n) {
        int n2 = this.activeQueueSegment * 4 + n;
        return n2 >= 0 && n2 < this.activeQueueVisualRow.length ? this.activeQueueVisualRow[n2] : -1;
    }

    private String activeQueueVisualLabel() {
        BattleEffectRow battleEffectRow = this.activeQueueEffectRow();
        return (battleEffectRow == null ? (this.activeQueueIsBuff() ? "ap" : "aq") : battleEffectRow.sourcePrefix()) + " id=" + this.activeQueueEffectId() + " effect=" + (battleEffectRow == null ? "missing" : battleEffectRow.debugLabel("effect" + this.activeQueueEffectId())) + " row=" + Arrays.toString(this.activeQueueVisualRow);
    }

    private BattleEffectRow activeQueueEffectRow() {
        return VqsvBattleTables.instance().effect(this.activeQueueBank, this.activeQueueEffectId());
    }

    private int activeQueueDuration() {
        if (this.activeQueueUnit == null) {
            return 0;
        }
        if (this.activeQueueIsBuff() && this.activeQueueBuffId >= 0) {
            return this.activeQueueUnit.buffSlots[this.activeQueueBuffId][0];
        }
        if (this.activeQueueIsDebuff() && this.activeQueueDebuffId >= 0) {
            StatusInstance statusInstance = this.activeQueueUnit.statusState.get(this.activeQueueBank, this.activeQueueDebuffId);
            return statusInstance == null ? 0 : statusInstance.remainingTurns;
        }
        return 0;
    }

    private boolean activeQueueStillActive() {
        if (this.activeQueueUnit == null) {
            return false;
        }
        if (this.activeQueueIsBuff() && this.activeQueueBuffId >= 0) {
            return this.activeQueueUnit.hasBuff(this.activeQueueBuffId);
        }
        if (this.activeQueueIsDebuff() && this.activeQueueDebuffId >= 0) {
            return this.activeQueueUnit.hasStatus(this.activeQueueBank, this.activeQueueDebuffId);
        }
        return false;
    }

    private boolean activeQueueIsBuff() {
        return this.activeQueueBank == 0;
    }

    private BattleUnit resolveDebuffSource(int n, int n2) {
        BattleUnit battleUnit = n == 0 ? this.player : this.enemy;
        return battleUnit != null && battleUnit.formationSlot == n2 ? battleUnit : null;
    }

    private boolean activeQueueIsDebuff() {
        return this.activeQueueBank == 1 || this.activeQueueBank == 2;
    }

    private int activeQueueSegmentDuration() {
        return BATTLE_ACTION_ENGINE.activeSegmentDuration(new BattleActionEngine.ActiveSegmentInput(this.activeQueueVisualValue(0), this.p7SpecialType, 8, this.p7SpeffectRow));
    }

    private void syncActiveQueueRenderState(VqsvGameRuntime.Scene scene) {
        boolean bl;
        this.syncRenderState(scene, scene.battleLog);
        boolean bl2 = this.activeQueueUnit != null && this.activeQueueSegment < this.activeQueueSegmentCount() && this.activeQueueVisualValue(0) == 1 && this.p7SpeffectRow.length > 0;
        scene.battleP7Ticks = this.activeQueueTicks;
        scene.battleP7SpecialVisible = bl2;
        scene.battleP7SpecialOnPlayerSide = this.activeQueuePlayerSide;
        scene.battleP7SpecialType = bl2 ? this.p7SpecialType : -1;
        scene.battleP7SpecialAlpha = bl2 && this.p7SpecialType == 9 ? this.p7SpeffectRow[1] : 0;
        scene.battleP7SpecialRed = bl2 && this.p7SpecialType == 9 ? this.p7SpeffectRow[2] : 0;
        scene.battleP7SpecialGreen = bl2 && this.p7SpecialType == 9 ? this.p7SpeffectRow[3] : 0;
        scene.battleP7SpecialBlue = bl2 && this.p7SpecialType == 9 ? this.p7SpeffectRow[4] : 0;
        scene.battleP7SpecialDuration = bl2 ? this.activeQueueSegmentDuration() : 0;
        scene.battleP7SpecialInterval = bl2 && this.p7SpecialType == 9 && this.p7SpeffectRow.length >= 8 ? Math.max(1, this.p7SpeffectRow[7]) : 1;
        scene.battleP7SpecialTextureId = bl2 && this.p7SpecialType == 1 && this.p7SpeffectRow.length >= 4 ? this.p7SpeffectRow[3] : -1;
        scene.battleP7SpecialBlendMode = bl2 && this.p7SpecialType == 1 && this.p7SpeffectRow.length >= 5 ? this.p7SpeffectRow[4] : 0;
        scene.battleP7SpecialScrollMode = bl2 && this.p7SpecialType == 1 && this.p7SpeffectRow.length >= 6 ? this.p7SpeffectRow[5] : 0;
        scene.battleP7SpecialRow = bl2 ? Arrays.copyOf(this.p7SpeffectRow, this.p7SpeffectRow.length) : new short[]{};
        scene.battleP7BaseHiddenPlayerSide = bl2 && this.activeQueuePlayerSide;
        scene.battleP7BaseHiddenEnemySide = bl2 && !this.activeQueuePlayerSide;
        scene.battleP7ActorEffectVisible = bl = this.activeQueueActorAnimation != null && this.activeQueueActorAnimation.started() && !this.activeQueueActorAnimation.stopped() && this.activeQueueVisualValue(0) == 0 && this.activeQueueSegment < this.activeQueueSegmentCount();
        scene.battleP7ActorEffectOnPlayerSide = bl && this.activeQueueActorAnimation.playerSide;
        scene.battleP7ActorEffectSpriteId = bl ? this.activeQueueActorAnimation.spriteId : -1;
        scene.battleP7ActorEffectState = bl ? this.activeQueueActorAnimation.state : 0;
        scene.battleP7ActorEffectCursor = bl ? this.activeQueueActorAnimation.cursor() : 0;
        this.syncActiveQueueBookkeeping(scene);
    }

    private void tickActiveQueueActorAnimation(VqsvGameRuntime.Scene scene) {
        if (this.activeQueueActorAnimation == null || this.activeQueueActorAnimation.stopped()) {
            return;
        }
        this.activeQueueActorAnimation.tick();
        if (this.activeQueueActorAnimation.complete()) {
            this.activeQueueActorAnimation.stop();
            scene.session.story.trace().add("PORTED/PARTIAL battle " + this.state.label + " active queue type0 ah actor action complete effect=" + this.activeQueueVisualValue(1) + " state=" + this.activeQueueVisualValue(2) + " cursor=" + this.activeQueueActorAnimation.cursor());
        }
    }

    private boolean activeQueueActorActionComplete() {
        return this.activeQueueActorAnimation == null || this.activeQueueActorAnimation.complete() || this.activeQueueActorAnimation.stopped();
    }

    private boolean activeQueueActorTriggerMatched() {
        int n = this.activeQueueVisualValue(3);
        return n >= 0 && this.activeQueueActorAnimation != null && this.activeQueueActorAnimation.frame(n);
    }

    private void syncActiveQueueBookkeeping(VqsvGameRuntime.Scene scene) {
        scene.battleActiveQueueVisible = this.activeQueueUnit != null;
        scene.battleActiveQueuePlayerSide = this.activeQueuePlayerSide;
        scene.battleActiveQueueBank = this.activeQueueBank;
        scene.battleActiveQueueEffectId = this.activeQueueBuffId >= 0 ? this.activeQueueBuffId : this.activeQueueDebuffId;
        scene.battleActiveQueueBuffId = this.activeQueueBuffId >= 0 ? this.activeQueueBuffId : this.activeQueueDebuffId;
        scene.battleActiveQueueSegment = this.activeQueueSegment;
        scene.battleActiveQueueTicks = this.activeQueueTicks;
    }

    private void clearActiveQueueSpecialRenderState(VqsvGameRuntime.Scene scene) {
        scene.battleP7SpecialVisible = false;
        scene.battleP7SpecialOnPlayerSide = false;
        scene.battleP7SpecialType = -1;
        scene.battleP7SpecialAlpha = 0;
        scene.battleP7SpecialRed = 0;
        scene.battleP7SpecialGreen = 0;
        scene.battleP7SpecialBlue = 0;
        scene.battleP7SpecialDuration = 0;
        scene.battleP7SpecialInterval = 1;
        scene.battleP7SpecialTextureId = -1;
        scene.battleP7SpecialBlendMode = 0;
        scene.battleP7SpecialScrollMode = 0;
        scene.battleP7SpecialRow = new short[0];
        scene.battleP7BaseHiddenPlayerSide = false;
        scene.battleP7BaseHiddenEnemySide = false;
        scene.battleP7BaseStatePlayerSide = 0;
        scene.battleP7BaseStateEnemySide = 0;
        scene.battleP7BaseCursorPlayerSide = -1;
        scene.battleP7BaseCursorEnemySide = -1;
        scene.battleP7ActorEffectVisible = false;
        scene.battleP7ActorEffectOnPlayerSide = false;
        scene.battleP7ActorEffectSpriteId = -1;
        scene.battleP7ActorEffectState = 0;
        scene.battleP7ActorEffectCursor = 0;
    }

    private void clearActiveQueueState(VqsvGameRuntime.Scene scene) {
        this.activeQueueUnit = null;
        this.activeQueuePlayerSide = false;
        this.activeQueueBank = -1;
        this.activeQueueBuffId = -1;
        this.activeQueueDebuffId = -1;
        this.activeQueueSlot = -1;
        Arrays.fill(this.activeQueueOrderBank, -1);
        Arrays.fill(this.activeQueueOrderId, -1);
        Arrays.fill(this.activeQueueOrderSlot, -1);
        this.activeQueueOrderCount = 0;
        this.activeQueueOrderIndex = 0;
        this.activeQueueVisualRow = new byte[0];
        this.activeQueueSegment = 0;
        this.activeQueueTicks = 0;
        this.activeQueueApplied = false;
        this.activeQueueActorAnimation = null;
        this.p7SpeffectRow = new short[0];
        this.p7SpecialType = -1;
        this.clearActiveQueueSpecialRenderState(scene);
        scene.battleActiveQueueVisible = false;
        scene.battleActiveQueuePlayerSide = false;
        scene.battleActiveQueueBank = -1;
        scene.battleActiveQueueEffectId = -1;
        scene.battleActiveQueueBuffId = -1;
        scene.battleActiveQueueSegment = -1;
        scene.battleActiveQueueTicks = 0;
    }

    private boolean tickCommand(VqsvGameRuntime.Scene scene) {
        int n;
        if (this.redirectDeadPlayerAction(scene, "1V1_DEAD_COMMAND_BLOCKED", "P20 command guard")) {
            return false;
        }
        this.queueCommandInput(scene);
        if (this.countdown()) {
            return false;
        }
        if (!this.handleCommandInput(scene)) {
            this.syncRenderState(scene, this.commandPrompt(scene));
            return false;
        }
        if (this.isBichThuyCaptureTutorial()) {
            this.setBattleCommandIndex(scene, 1);
        }
        boolean bl = (n = scene.battleCommandIndex) == 1 && this.captureForbidden();
        boolean bl2 = this.playerCommandBlocked(n);
        BattleFlowEngine.CommandResult commandResult = BATTLE_FLOW_ENGINE.decideCommand(new BattleFlowEngine.CommandInput(n, bl, bl2));
        switch (commandResult.outcome) {
            case OPEN_SKILL_LIST: {
                this.prepareSkillMenu(scene);
                this.enterState(scene, BattleRuntimeState.P3_SKILL_LIST, "Chi\u1ebfn \u0111\u1ea5u", 6);
                break;
            }
            case WARN_CATCH_FORBIDDEN: {
                this.enterWarning(scene, "Tr\u1eadn chi\u1ebfn n\u00e0y kh\u00f4ng cho b\u1eaft s\u1ee7ng v\u1eadt", BattleRuntimeState.P20_COMMAND);
                break;
            }
            case OPEN_CATCH_LIST: {
                this.prepareCatchMenu(scene);
                this.enterState(scene, BattleRuntimeState.P21_CATCH_LIST, "B\u1eaft \u0111\u01b0\u1ee3c", 6);
                break;
            }
            case WARN_ITEM_BOUND: {
                this.enterWarning(scene, "Tr\u1ea1ng th\u00e1i b\u1ecb qu\u1ea5n, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5", BattleRuntimeState.P20_COMMAND);
                break;
            }
            case OPEN_ITEM_LIST: {
                this.prepareItemMenu(scene);
                this.enterState(scene, BattleRuntimeState.P4_ITEM_LIST, "\u0110\u1ea1o c\u1ee5", 6);
                break;
            }
            case WARN_PET_BOUND: {
                this.enterWarning(scene, "Tr\u1ea1ng th\u00e1i b\u1ecb qu\u1ea5n, kh\u00f4ng th\u1ec3 \u0111\u1ed5i s\u1ee7ng v\u1eadt", BattleRuntimeState.P20_COMMAND);
                break;
            }
            case OPEN_PET_LIST: {
                this.preparePetMenu(scene);
                this.enterState(scene, BattleRuntimeState.P5_PET_SWITCH, "S\u1ee7ng v\u1eadt", 6);
                break;
            }
            case OPEN_SHOP: {
                this.prepareShopMenu(scene);
                this.enterState(scene, BattleRuntimeState.P11_SHOP, "Th\u01b0\u01a1ng \u0111i\u1ebfm", 6);
                break;
            }
            case WARN_RUN_BOUND: {
                this.enterWarning(scene, "Tr\u1ea1ng th\u00e1i b\u1ecb qu\u1ea5n, kh\u00f4ng th\u1ec3 ch\u1ea1y tr\u1ed1n", BattleRuntimeState.P20_COMMAND);
                break;
            }
            case ENTER_RUN: {
                this.enterState(scene, BattleRuntimeState.P10_RUN, "Ch\u1ea1y tr\u1ed1n", 6);
                break;
            }
            case RESET_INVALID_COMMAND: {
                this.setBattleCommandIndex(scene, 0);
                this.syncRenderState(scene, this.commandPrompt(scene));
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported battle command outcome " + String.valueOf((Object)commandResult.outcome));
            }
        }
        return false;
    }

    private boolean handleCommandInput(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.keyLeft && !this.wasLeftPressed;
        boolean bl2 = scene.keyRight && !this.wasRightPressed;
        this.wasLeftPressed = scene.keyLeft;
        this.wasRightPressed = scene.keyRight;
        if (bl) {
            this.setBattleCommandIndex(scene, (scene.battleCommandIndex + 5) % 6);
            return false;
        }
        if (bl2) {
            this.setBattleCommandIndex(scene, (scene.battleCommandIndex + 1) % 6);
            return false;
        }
        boolean bl3 = scene.keyUp && !this.wasUpPressed;
        boolean bl4 = scene.keyDown && !this.wasDownPressed;
        this.wasUpPressed = scene.keyUp;
        this.wasDownPressed = scene.keyDown;
        if (bl3) {
            this.setBattleCommandIndex(scene, (scene.battleCommandIndex + 5) % 6);
            return false;
        }
        if (bl4) {
            this.setBattleCommandIndex(scene, (scene.battleCommandIndex + 1) % 6);
            return false;
        }
        if (this.commandConfirmQueued || scene.key0) {
            this.commandConfirmQueued = false;
            scene.key0 = false;
            return true;
        }
        return false;
    }

    private void queueCommandInput(VqsvGameRuntime.Scene scene) {
        int n = this.commandIndexAt(scene.battleHoverX, scene.battleHoverY);
        if (n >= 0) {
            this.setBattleCommandIndex(scene, n);
        }
        boolean bl = VqsvBattleRuntime.battlePointerClickPending(scene);
        int n2 = this.commandIndexAt(scene.battleClickX, scene.battleClickY);
        if (n2 >= 0) {
            this.setBattleCommandIndex(scene, n2);
            this.commandConfirmQueued = true;
            scene.key0 = false;
        } else if (bl) {
            scene.key0 = false;
        } else if (scene.key0) {
            this.commandConfirmQueued = true;
        }
        scene.battleClickX = -1;
        scene.battleClickY = -1;
    }

    private int commandIndexAt(int n, int n2) {
        if (n < 0 || n2 < 286 || n2 > 319) {
            return -1;
        }
        int[] nArray = new int[]{20, 56, 98, 137, 176, 218};
        for (int i = 0; i < nArray.length; ++i) {
            if (n < nArray[i] - 18 || n > nArray[i] + 18) continue;
            return i;
        }
        return -1;
    }

    private String commandPrompt(VqsvGameRuntime.Scene scene) {
        int n = Math.max(0, Math.min(VqsvText.Battle.COMMAND_PROMPTS.length - 1, scene.battleCommandIndex));
        return VqsvText.Battle.COMMAND_PROMPTS[n];
    }

    private MenuAction handleMenuInput(VqsvGameRuntime.Scene scene) {
        int n = this.menuIndexAt(scene, scene.battleHoverX, scene.battleHoverY);
        if (n >= 0 && n < scene.battleMenuNames.length) {
            scene.battleMenuIndex = n;
            this.syncPointerMenuScroll(scene);
        }
        boolean bl = VqsvBattleRuntime.battlePointerClickPending(scene);
        int n2 = this.menuIndexAt(scene, scene.battleClickX, scene.battleClickY);
        boolean bl2 = scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE && scene.petstatePreviousArrowHit(scene.battleClickX, scene.battleClickY);
        boolean bl3 = scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE && scene.petstateNextArrowHit(scene.battleClickX, scene.battleClickY);
        boolean bl4 = VqsvBattleRuntime.battleListBackHit(scene, scene.battleClickX, scene.battleClickY);
        boolean bl5 = VqsvBattleRuntime.battleListActionHit(scene, scene.battleClickX, scene.battleClickY);
        boolean bl6 = scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE && scene.battlePetStateDetailUi.handlePointer(scene.battleClickX, scene.battleClickY);
        scene.battleClickX = -1;
        scene.battleClickY = -1;
        if (bl6) {
            scene.key0 = false;
            return MenuAction.NONE;
        }
        if (bl2 || bl3) {
            scene.key0 = false;
            if (bl2 && scene.battleMenuIndex > 0) {
                --scene.battleMenuIndex;
                this.syncMenuScroll(scene);
            } else if (bl3 && scene.battleMenuIndex < scene.battleMenuNames.length - 1) {
                ++scene.battleMenuIndex;
                this.syncMenuScroll(scene);
            }
            scene.session.story.trace().add("PC_QOL battle petstate arrow click direction=" + (bl2 ? "previous" : "next") + " selectedPet=" + scene.battleMenuIndex);
            return MenuAction.NONE;
        }
        if (bl4) {
            scene.key0 = false;
            return MenuAction.BACK;
        }
        if (n2 >= 0 && n2 < scene.battleMenuNames.length) {
            scene.battleMenuIndex = n2;
            this.syncPointerMenuScroll(scene);
            scene.key0 = false;
            if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE) {
                return MenuAction.NONE;
            }
            return MenuAction.CONFIRM;
        }
        if (bl5) {
            scene.key0 = false;
            return MenuAction.CONFIRM;
        }
        if (bl) {
            scene.key0 = false;
            return MenuAction.NONE;
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE && scene.battlePetStateDetailUi.handleKeyboard(scene.keyLeft, scene.keyRight)) {
            scene.key0 = false;
            return MenuAction.NONE;
        }
        boolean bl7 = scene.keyUp && !this.wasUpPressed;
        boolean bl8 = scene.keyDown && !this.wasDownPressed;
        this.wasUpPressed = scene.keyUp;
        this.wasDownPressed = scene.keyDown;
        if (bl7 && scene.battleMenuNames.length > 0) {
            if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE) {
                scene.battleChoiceUi = scene.battleChoiceUi.moveUpSource();
                this.syncLegacyMenuFromChoice(scene);
            } else {
                scene.battleMenuIndex = (scene.battleMenuIndex + scene.battleMenuNames.length - 1) % scene.battleMenuNames.length;
                this.syncMenuScroll(scene);
            }
            return MenuAction.NONE;
        }
        if (bl8 && scene.battleMenuNames.length > 0) {
            if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE) {
                scene.battleChoiceUi = scene.battleChoiceUi.moveDownSource();
                this.syncLegacyMenuFromChoice(scene);
            } else {
                scene.battleMenuIndex = (scene.battleMenuIndex + 1) % scene.battleMenuNames.length;
                this.syncMenuScroll(scene);
            }
            return MenuAction.NONE;
        }
        if (scene.key0) {
            scene.key0 = false;
            return MenuAction.CONFIRM;
        }
        return MenuAction.NONE;
    }

    private int menuIndexAt(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE) {
            return VqsvPetStateUiLayout.petIndexAt(n, n2, scene.battleMenuNames.length, scene.battleMenuScroll);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_BUY || scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_CONFIRM) {
            return VqsvShopUiLayout.itemIndexAt(n, n2, scene.battleMenuNames.length, scene.battleMenuScroll);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE && VqsvBattleRuntime.catchBattleChoiceHitLayout(scene)) {
            return VqsvCatchBallUiLayout.ballIndexAt(n, n2, scene.battleMenuNames.length, scene.battleMenuScroll);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE && VqsvBattleRuntime.modernBattleChoiceHitLayout(scene)) {
            return VqsvBattleItemUiLayout.itemIndexAt(n, n2, scene.battleMenuNames.length, scene.battleMenuScroll);
        }
        if (n < 54 || n > 191 || n2 < 95 || n2 > 169) {
            return -1;
        }
        int n3 = (n2 - 95) / 15;
        if (n3 < 0 || n3 >= 5) {
            return -1;
        }
        return scene.battleMenuScroll + n3;
    }

    private void syncMenuScroll(VqsvGameRuntime.Scene scene) {
        int n = scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE ? 6 : 5;
        int n2 = Math.max(0, scene.battleMenuNames.length - n);
        if (scene.battleMenuIndex < scene.battleMenuScroll) {
            scene.battleMenuScroll = scene.battleMenuIndex;
        } else if (scene.battleMenuIndex >= scene.battleMenuScroll + n) {
            scene.battleMenuScroll = scene.battleMenuIndex - (n - 1);
        }
        scene.battleMenuScroll = Math.max(0, Math.min(n2, scene.battleMenuScroll));
        this.syncMenuRenderState(scene, scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE);
    }

    private void syncPointerMenuScroll(VqsvGameRuntime.Scene scene) {
        this.syncMenuRenderState(scene, false);
    }

    private void syncLegacyMenuFromChoice(VqsvGameRuntime.Scene scene) {
        scene.battleMenuIndex = scene.battleChoiceUi.selectedIndex;
        scene.battleMenuScroll = scene.battleChoiceUi.scroll;
    }

    private void syncMenuRenderState(VqsvGameRuntime.Scene scene, boolean bl) {
        int n = scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE ? 6 : 5;
        VqsvChoiceUiView vqsvChoiceUiView = scene.battleChoiceUi == null ? VqsvChoiceUiView.EMPTY : scene.battleChoiceUi;
        vqsvChoiceUiView = vqsvChoiceUiView.withVisibleRows(n);
        scene.battleChoiceUi = bl ? vqsvChoiceUiView.withSourceCursor(scene.battleMenuIndex, scene.battleMenuScroll) : vqsvChoiceUiView.withViewportScroll(scene.battleMenuIndex, scene.battleMenuScroll);
        this.syncLegacyMenuFromChoice(scene);
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE) {
            scene.battlePetStateRows = this.buildPetStateRows(scene);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_BUY || scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_CONFIRM) {
            this.syncShopBuyRenderState(scene);
        }
    }

    private MenuAction handleSkillInput(VqsvGameRuntime.Scene scene) {
        int n = this.skillIndexAt(scene.battleHoverX, scene.battleHoverY, scene);
        if (n >= 0) {
            scene.battleSkillIndex = n;
            this.updateSkillScrollAndDescription(scene);
        }
        boolean bl = VqsvBattleRuntime.battlePointerClickPending(scene);
        int n2 = this.skillIndexAt(scene.battleClickX, scene.battleClickY, scene);
        boolean bl2 = VqsvBattleSkillUiLayout.backHit(scene.battleClickX, scene.battleClickY);
        boolean bl3 = VqsvBattleSkillUiLayout.actionHit(scene.battleClickX, scene.battleClickY);
        scene.battleClickX = -1;
        scene.battleClickY = -1;
        if (bl2) {
            scene.key0 = false;
            return MenuAction.BACK;
        }
        if (n2 >= 0) {
            scene.battleSkillIndex = n2;
            this.updateSkillScrollAndDescription(scene);
            scene.key0 = false;
            return MenuAction.CONFIRM;
        }
        if (bl3) {
            scene.key0 = false;
            return MenuAction.CONFIRM;
        }
        if (bl) {
            scene.key0 = false;
            return MenuAction.NONE;
        }
        boolean bl4 = scene.keyUp && !this.wasUpPressed;
        boolean bl5 = scene.keyDown && !this.wasDownPressed;
        this.wasUpPressed = scene.keyUp;
        this.wasDownPressed = scene.keyDown;
        if (bl4 && scene.battleSkillIds.length > 0) {
            scene.battleSkillIndex = (scene.battleSkillIndex + scene.battleSkillIds.length - 1) % scene.battleSkillIds.length;
            this.updateSkillScrollAndDescription(scene);
            return MenuAction.NONE;
        }
        if (bl5 && scene.battleSkillIds.length > 0) {
            scene.battleSkillIndex = (scene.battleSkillIndex + 1) % scene.battleSkillIds.length;
            this.updateSkillScrollAndDescription(scene);
            return MenuAction.NONE;
        }
        if (scene.key0) {
            scene.key0 = false;
            return MenuAction.CONFIRM;
        }
        return MenuAction.NONE;
    }

    private int skillIndexAt(int n, int n2, VqsvGameRuntime.Scene scene) {
        return VqsvBattleSkillUiLayout.skillIndexAt(n, n2, scene.battleSkillIds.length, scene.battleSkillScroll);
    }

    private void updateSkillScrollAndDescription(VqsvGameRuntime.Scene scene) {
        if (scene.battleSkillIds.length == 0) {
            scene.battleSkillIndex = 0;
            scene.battleSkillScroll = 0;
            scene.battleSkillDescription = "";
            this.syncSkillRenderState(scene);
            return;
        }
        scene.battleSkillIndex = Math.max(0, Math.min(scene.battleSkillIds.length - 1, scene.battleSkillIndex));
        if (scene.battleSkillIndex < scene.battleSkillScroll) {
            scene.battleSkillScroll = scene.battleSkillIndex;
        } else if (scene.battleSkillIndex >= scene.battleSkillScroll + 5) {
            scene.battleSkillScroll = scene.battleSkillIndex - 4;
        }
        scene.battleSkillScroll = Math.max(0, Math.min(Math.max(0, scene.battleSkillIds.length - 5), scene.battleSkillScroll));
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(scene.battleSkillIds[scene.battleSkillIndex]);
        scene.battleSkillDescription = battleSkillRow == null ? "" : battleSkillRow.description("");
        this.syncSkillRenderState(scene);
    }

    private void syncSkillRenderState(VqsvGameRuntime.Scene scene) {
        scene.battleSkillRenderState = new VqsvBattleSkillRenderState(scene.battleSkillNames, scene.battleSkillPpLabels, scene.battleSkillIds, scene.battleSkillIndex, scene.battleSkillScroll, scene.battleSkillDescription, 5);
    }

    private void prepareCatchMenu(VqsvGameRuntime.Scene scene) {
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<String> arrayList3 = new ArrayList<String>();
        ArrayList<Integer> arrayList4 = new ArrayList<Integer>();
        ArrayList<Integer> arrayList5 = new ArrayList<Integer>();
        for (BagItemState bagItemState : scene.session.inventory.bagItems.values()) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(bagItemState.id);
            boolean bl = VqsvSourceOps.sourceListedCatchRow(bagItemState);
            if (!bl || battleItemRow == null || battleItemRow.behavior != 0) continue;
            arrayList4.add(bagItemState.id);
            arrayList5.add(battleItemRow.iconId);
            arrayList.add(this.itemName(bagItemState.id));
            arrayList2.add(this.catchChance(bagItemState.id) + "%");
            arrayList3.add(this.catchCountText(bagItemState.count));
        }
        if (arrayList4.isEmpty() && this.isBunnyCaptureBattle()) {
            arrayList4.add(0);
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(0);
            arrayList5.add(battleItemRow == null ? -1 : battleItemRow.iconId);
            arrayList.add(this.itemName(0));
            arrayList2.add("100%");
            arrayList3.add(this.catchCountText(1));
            VqsvSourceOps.sourceSeedItem(scene, 0, 1, 0, true);
            scene.session.story.trace().add("PORTED/APPROX battle tutorial seeded source ball item=0 for P21 path");
        }
        this.setMenu(scene, "Pokemon ball", "T\u1ec9 l\u1ec7 b\u1eaft", "S\u1eed d\u1ee5ng", arrayList, arrayList2, arrayList3, arrayList4, arrayList5);
        if (this.isBunnyCaptureBattle() && this.bunnyTutorialFirstCatchPending && !this.bunnyTutorialRetryPending) {
            if (this.bunnyTutorialU == 0 && this.bunnyTutorialV < 4) {
                this.setBunnyTutorialState(scene, 0, 4, "game.d.l() V=3 choose Phong an cau prompt/list");
            }
            this.selectCatchMenuItem(scene, 1);
            scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial U=0,V=3 guide P21 cursor item=1 Phong an cau");
        } else if (this.isBunnyCaptureBattle() && this.bunnyTutorialRetryPending) {
            if (this.bunnyTutorialU == 0 && this.bunnyTutorialV < 7) {
                this.setBunnyTutorialState(scene, 0, 7, "game.d.l() V=6 re-enter P21 retry");
            }
            this.selectCatchMenuItem(scene, 0);
            scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial U=0,V=6 retry P21 cursor item=0 Tat Trung Cau");
        }
    }

    private void selectCatchMenuItem(VqsvGameRuntime.Scene scene, int n) {
        for (int i = 0; i < scene.battleMenuIds.length; ++i) {
            if (scene.battleMenuIds[i] != n) continue;
            scene.battleMenuIndex = i;
            this.syncMenuScroll(scene);
            return;
        }
    }

    private String catchCountText(int n) {
        return "S\u1ed1 l\u01b0\u1ee3ng: " + Math.max(0, n) + " c\u00e1i ";
    }

    private void prepareSkillMenu(VqsvGameRuntime.Scene scene) {
        int n;
        ArrayList<Object> arrayList = new ArrayList<Object>();
        ArrayList<CallSite> arrayList2 = new ArrayList<CallSite>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        BattleUnit battleUnit = this.player;
        if (battleUnit != null) {
            for (n = 0; n < battleUnit.skillIds.length; ++n) {
                int n2 = battleUnit.skillAt(n);
                if (n2 < 0) continue;
                BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n2);
                arrayList3.add(n2);
                arrayList.add(battleSkillRow == null ? "Skill " + n2 : battleSkillRow.name("Skill " + n2));
                int n3 = battleSkillRow == null ? 0 : battleSkillRow.ppMax;
                arrayList2.add((CallSite)((Object)(battleUnit.skillPpAt(n) + "/" + n3)));
            }
        }
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE_SKILL;
        scene.battleSkillNames = arrayList.toArray(new String[0]);
        scene.battleSkillPpLabels = arrayList2.toArray(new String[0]);
        scene.battleSkillIds = new int[arrayList3.size()];
        for (n = 0; n < arrayList3.size(); ++n) {
            scene.battleSkillIds[n] = (Integer)arrayList3.get(n);
        }
        if (scene.battleSkillIndex < 0 || scene.battleSkillIndex >= scene.battleSkillIds.length) {
            scene.battleSkillIndex = 0;
        }
        this.updateSkillScrollAndDescription(scene);
        scene.session.story.trace().add("PORTED battle P3 choiceskill.ui open skills=" + Arrays.toString(scene.battleSkillIds) + " pp=" + Arrays.toString(scene.battleSkillPpLabels));
    }

    private void prepareItemMenu(VqsvGameRuntime.Scene scene) {
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<String> arrayList3 = new ArrayList<String>();
        ArrayList<Integer> arrayList4 = new ArrayList<Integer>();
        ArrayList<Integer> arrayList5 = new ArrayList<Integer>();
        for (BagItemState bagItemState : scene.session.inventory.bagItems.values()) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(bagItemState.id);
            if (bagItemState.count <= 0 || battleItemRow == null || battleItemRow.behavior == 0) continue;
            arrayList4.add(bagItemState.id);
            arrayList5.add(battleItemRow.iconId);
            arrayList.add(this.itemName(bagItemState.id));
            arrayList2.add(String.valueOf(bagItemState.count));
            arrayList3.add(battleItemRow.description(""));
        }
        this.setMenu(scene, "\u0110\u1ea1o c\u1ee5", "S\u1ed1 l\u01b0\u1ee3ng", "S\u1eed d\u1ee5ng", arrayList, arrayList2, arrayList3, arrayList4, arrayList5);
    }

    private void prepareItemTargetMenu(VqsvGameRuntime.Scene scene) {
        this.prepareItemTargetMenu(scene, true);
    }

    private void prepareItemTargetMenu(VqsvGameRuntime.Scene scene, boolean bl) {
        if (!scene.session.pets.roster.isEmpty() && this.player != null) {
            BattlePetStateAdapter.persist(scene.session.pets.roster.get(0), this.player);
        }
        if (bl) {
            scene.battleMenuIndex = 0;
            scene.battleMenuScroll = 0;
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        this.ensureSourcePetOrder(scene);
        for (int i = 0; i < this.sourcePetOrder.length; ++i) {
            int n = this.sourcePetOrder[i];
            if (n < 0 || n >= scene.session.pets.roster.size()) continue;
            BattleUnit battleUnit = n == 0 && this.player != null ? this.player : this.sourcePlayerUnit(scene, scene.session.pets.roster.get(n));
            BattleRenderUnit battleRenderUnit = battleUnit == this.player ? this.playerRender : VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
            arrayList3.add(n);
            arrayList.add(battleRenderUnit.name);
            arrayList2.add((String)(battleUnit.alive() ? "lv" + battleUnit.level : "KO") + " " + battleUnit.hp() + "/" + battleRenderUnit.maxHp);
        }
        this.setMenu(scene, "S\u1ee7ng v\u1eadt trong h\u00e0nh trang", this.itemName(this.selectedItemId), "S\u1eed d\u1ee5ng", arrayList, arrayList2, arrayList3);
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.PET_STATE;
        scene.battlePetStateDetailUi.open();
        scene.session.runtime.battleUiModeStartTick = scene.battleAnimationTick;
        this.syncMenuRenderState(scene, false);
        scene.session.story.trace().add("PORTED/PARTIAL battle P16 petstate.ui open source=game.h.W/al/bo resetCursor=" + bl + " selectedItem=" + this.selectedItemId + " sourcePetOrder=" + Arrays.toString(this.sourcePetOrder) + " ids=" + Arrays.toString(scene.battleMenuIds) + " names=" + Arrays.toString(scene.battleMenuNames));
    }

    private void preparePetMenu(VqsvGameRuntime.Scene scene) {
        this.preparePetMenu(scene, true);
    }

    private void preparePetMenu(VqsvGameRuntime.Scene scene, boolean bl) {
        if (!scene.session.pets.roster.isEmpty() && this.player != null) {
            BattlePetStateAdapter.persist(scene.session.pets.roster.get(0), this.player);
        }
        if (bl) {
            scene.battleMenuIndex = 0;
            scene.battleMenuScroll = 0;
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        this.ensureSourcePetOrder(scene);
        for (int i = 0; i < this.sourcePetOrder.length; ++i) {
            int n = this.sourcePetOrder[i];
            if (n < 0 || n >= scene.session.pets.roster.size()) continue;
            BattleUnit battleUnit = n == 0 && this.player != null ? this.player : this.sourcePlayerUnit(scene, scene.session.pets.roster.get(n));
            BattleRenderUnit battleRenderUnit = battleUnit == this.player ? this.playerRender : VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
            arrayList3.add(n);
            arrayList.add(battleRenderUnit.name);
            arrayList2.add((String)(battleUnit.alive() ? "lv" + battleUnit.level : "KO") + " " + battleUnit.hp() + "/" + battleRenderUnit.maxHp);
        }
        this.setMenu(scene, "S\u1ee7ng v\u1eadt", "Thay \u0111\u1ed5i", "Xu\u1ea5t chi\u1ebfn", arrayList, arrayList2, arrayList3);
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.PET_STATE;
        scene.battlePetStateDetailUi.open();
        scene.session.runtime.battleUiModeStartTick = scene.battleAnimationTick;
        this.syncMenuRenderState(scene, false);
        scene.session.story.trace().add("PORTED/PARTIAL battle P5 petstate.ui open sourceProxy=sourcePets-as-game.d.f resetCursor=" + bl + " forced=" + this.forcedPetSwitch + " sourcePetOrder=" + Arrays.toString(this.sourcePetOrder) + " ids=" + Arrays.toString(scene.battleMenuIds) + " names=" + Arrays.toString(scene.battleMenuNames));
    }

    private VqsvBattlePetStateView[] buildPetStateRows(VqsvGameRuntime.Scene scene) {
        VqsvBattlePetStateView[] vqsvBattlePetStateViewArray = new VqsvBattlePetStateView[6];
        int n = Math.max(0, Math.min(scene.battleMenuScroll, Math.max(0, scene.battleMenuIds.length - vqsvBattlePetStateViewArray.length)));
        for (int i = 0; i < vqsvBattlePetStateViewArray.length; ++i) {
            int n2;
            int n3 = n + i;
            vqsvBattlePetStateViewArray[i] = n3 >= scene.battleMenuIds.length ? VqsvBattlePetStateView.empty(i) : ((n2 = scene.battleMenuIds[n3]) < 0 || n2 >= scene.session.pets.roster.size() ? VqsvBattlePetStateView.empty(i) : PetBattleViewAdapter.toPetStateView(i, n2, scene.session.pets.roster.get(n2), scene.session.pets.roster.get(n2).sourceK()));
        }
        return vqsvBattlePetStateViewArray;
    }

    private boolean hasSwitchPet(VqsvGameRuntime.Scene scene) {
        for (int i = 1; i < scene.session.pets.roster.size(); ++i) {
            if (!this.sourcePetAlive(scene, scene.session.pets.roster.get(i))) continue;
            return true;
        }
        return false;
    }

    private void handleDeadBattleUnit(VqsvGameRuntime.Scene scene, BattleUnit battleUnit, boolean bl, String string) {
        int n;
        int n2;
        if (bl) {
            this.tracePetLifecycle(scene, "1V1_PLAYER_KO_DETECTED", -1);
        }
        if (battleUnit != null) {
            battleUnit.clearStatusesOnDeath();
        }
        if (bl && this.rainbowCharms != null && (n2 = this.rainbowCharms.tryRevive(battleUnit, n = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.BATTLE_REVIVE) ? SOURCE_RANDOM.a("battle.rainbowCharm.revive", 100, scene.session.story.trace()) : -1)) > 0) {
            this.playerDisplayHp = battleUnit.hp();
            scene.battleLog = "B\u00f9a Tr\u1ecdng sinh l\u00e0m t\u00e2m \u0111\u00e3 h\u1ed3i sinh Pet.";
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM battle_revive roll=" + n + " hp=" + n2 + " context=" + string);
            this.enterState(scene, BattleRuntimeState.P1_DISPATCH, scene.battleLog, 6);
            return;
        }
        n = this.clearBuff11ReferencesToUnit(battleUnit);
        n2 = bl && this.hasSwitchPet(scene) ? 1 : 0;
        boolean[] blArray = new boolean[bl ? 0 : this.enemyParty.length];
        if (!bl) {
            for (int i = 0; i < this.enemyParty.length; ++i) {
                blArray[i] = this.enemyParty[i] != null && this.enemyParty[i].alive();
            }
        }
        BattleFlowEngine.DefeatResult defeatResult = BATTLE_FLOW_ENGINE.decideDefeatContinuation(new BattleFlowEngine.DefeatInput(bl, n2 != 0, this.activeEnemyIndex, blArray));
        switch (defeatResult.outcome) {
            case FORCE_PLAYER_SWITCH: {
                this.forcedPetSwitch = true;
                this.preparePetMenu(scene);
                this.tracePetLifecycle(scene, "1V1_FORCE_SWITCH_OPEN", -1);
                scene.session.story.trace().add("PORTED battle generic KO side0 -> P5 context=" + string + " unit=" + (battleUnit == null ? "null" : this.unitName(battleUnit)) + " clearedBuff11Refs=" + n + " source=game.d.r() live reserve");
                this.enterState(scene, BattleRuntimeState.P5_PET_SWITCH, "S\u1ee7ng v\u1eadt", 6);
                return;
            }
            case PLAYER_LOST: {
                scene.session.story.trace().add("PORTED battle generic KO side0 -> P9 context=" + string + " unit=" + (battleUnit == null ? "null" : this.unitName(battleUnit)) + " clearedBuff11Refs=" + n + " source=no live reserve");
                this.enterState(scene, BattleRuntimeState.P9_LOSE, "Neil th\u1ea5t th\u1ee7, result " + this.forcedResultIndex, 6);
                return;
            }
            case REPLACE_ENEMY: {
                this.prepareEnemyReplacement(scene, defeatResult.replacementIndex);
                scene.session.story.trace().add("PORTED battle generic KO side1 -> P15 context=" + string + " unit=" + (battleUnit == null ? "null" : this.unitName(battleUnit)) + " clearedBuff11Refs=" + n + " source=enemy replacement");
                return;
            }
            case ENEMY_PARTY_DEFEATED: {
                scene.session.story.trace().add("PORTED battle generic KO side1 -> P8 context=" + string + " unit=" + (battleUnit == null ? "null" : this.unitName(battleUnit)) + " clearedBuff11Refs=" + n + " source=no enemy replacement");
                this.enterState(scene, BattleRuntimeState.P8_WIN, this.battleWinLog(), 6);
                return;
            }
        }
        throw new IllegalStateException("Unsupported battle defeat outcome " + String.valueOf((Object)defeatResult.outcome));
    }

    private int clearBuff11ReferencesToUnit(BattleUnit battleUnit) {
        BattleUnit[] battleUnitArray;
        if (battleUnit == null) {
            return 0;
        }
        int n = 0;
        for (BattleUnit battleUnit2 : battleUnitArray = this.sourceBattleUnitsSnapshot()) {
            BattleUnit battleUnit3;
            if (battleUnit2 == null || !battleUnit2.hasBuff(11) || (battleUnit3 = this.sourceBattleUnitBySlot(battleUnit2.buffSlots[11][1])) != battleUnit || !battleUnit2.clearSourceBuffForSwitch(11)) continue;
            ++n;
        }
        return n;
    }

    private BattleUnit[] sourceBattleUnitsSnapshot() {
        ArrayList<BattleUnit> arrayList = new ArrayList<BattleUnit>();
        if (this.player != null) {
            arrayList.add(this.player);
        }
        if (this.enemyParty != null && this.enemyParty.length > 0) {
            for (BattleUnit battleUnit : this.enemyParty) {
                if (battleUnit == null || arrayList.contains(battleUnit)) continue;
                arrayList.add(battleUnit);
            }
        } else if (this.enemy != null && !arrayList.contains(this.enemy)) {
            arrayList.add(this.enemy);
        }
        return arrayList.toArray(new BattleUnit[0]);
    }

    private void prepareShopMenu(VqsvGameRuntime.Scene scene) {
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        ArrayList<Integer> arrayList4 = new ArrayList<Integer>();
        ArrayList<CallSite> arrayList5 = new ArrayList<CallSite>();
        int n = VqsvBattleTables.instance().rowCount(4);
        for (int i = 0; i < n; ++i) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(i);
            if (battleItemRow == null || !VqsvBattleRuntime.battleShopOfferAllowed(i)) continue;
            arrayList3.add(i);
            arrayList4.add(battleItemRow.iconId);
            arrayList.add(this.itemName(i));
            arrayList5.add((CallSite)((Object)(i + "=" + VqsvBattleRuntime.sourceBattleShopDisplayPrice(i, battleItemRow) + ":currency" + battleItemRow.currencyOrType)));
            arrayList2.add(String.valueOf(VqsvBattleRuntime.sourceBattleShopDisplayPrice(i, battleItemRow)));
        }
        this.setMenu(scene, "Mua s\u1eafm", "Gi\u00e1", "Mua", arrayList, arrayList2, arrayList3, arrayList4);
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.SHOP_BUY;
        scene.battleShopConfirmItemId = -1;
        scene.battleShopConfirmQuantity = 1;
        scene.battleShopConfirmTotal = 0;
        scene.battleShopConfirmCurrency = 0;
        this.syncMenuRenderState(scene, false);
        this.syncShopBuyRenderState(scene);
        scene.session.story.trace().add("PORTED/PARTIAL battle P11 game.h.a(4,0) shopbuy.ui rows=" + arrayList3.size() + " money(q.E)=" + scene.session.inventory.currency.money + " badges(q.G)=" + scene.session.inventory.currency.badges + " excludedTatTrungCau=true sourceOriginalDisplayPrices=" + String.valueOf(arrayList5));
    }

    private void setMenu(VqsvGameRuntime.Scene scene, String string, String string2, String string3, List<String> list, List<String> list2, List<Integer> list3) {
        this.setMenu(scene, string, string2, string3, list, list2, list3, Collections.emptyList());
    }

    private void setMenu(VqsvGameRuntime.Scene scene, String string, String string2, String string3, List<String> list, List<String> list2, List<Integer> list3, List<Integer> list4) {
        this.setMenu(scene, string, string2, string3, list, list2, Collections.emptyList(), list3, list4);
    }

    private void setMenu(VqsvGameRuntime.Scene scene, String string, String string2, String string3, List<String> list, List<String> list2, List<String> list3, List<Integer> list4, List<Integer> list5) {
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE;
        scene.battleMenuTitle = string;
        scene.battleMenuSubtitle = string2;
        scene.battleMenuAction = string3;
        scene.battleMenuNames = list.toArray(new String[0]);
        scene.battleMenuValues = list2.toArray(new String[0]);
        scene.battleMenuDescriptions = list3.toArray(new String[0]);
        scene.battleMenuIds = new int[list4.size()];
        scene.battleMenuIconIds = new int[list4.size()];
        for (int i = 0; i < list4.size(); ++i) {
            scene.battleMenuIds[i] = list4.get(i);
            scene.battleMenuIconIds[i] = i < list5.size() ? list5.get(i) : -1;
        }
        if (scene.battleMenuIndex < 0 || scene.battleMenuIndex >= scene.battleMenuNames.length) {
            scene.battleMenuIndex = 0;
        }
        scene.battleChoiceUi = VqsvChoiceUiView.battle(string, string2, string3, list, list2, list3, list4, list5, scene.battleMenuIndex, scene.battleMenuScroll);
        this.syncMenuScroll(scene);
    }

    private void syncShopBuyRenderState(VqsvGameRuntime.Scene scene) {
        scene.battleShopBuyBadges = scene.session.inventory.currency.badges;
        scene.battleShopBuyMoney = scene.session.inventory.currency.money;
    }

    private String itemName(int n) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        return battleItemRow == null ? "Item " + n : battleItemRow.name("Item " + n);
    }

    private int catchChance(int n) {
        return BATTLE_OUTCOME_ENGINE.calculateCatchChance(this.catchInput(n, 0, false));
    }

    private BattleOutcomeEngine.CatchInput catchInput(int n, int n2, boolean bl) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        boolean bl2 = this.player != null && this.player.hasSourceHeldItem(11);
        int n3 = bl2 ? this.player.sourceHeldItemParam(11, 5, 0) : 0;
        return new BattleOutcomeEngine.CatchInput(n, battleItemRow == null ? 100 : battleItemRow.paramA, this.enemy.hp(), this.enemyRender.maxHp, this.enemyRender.nature, this.enemy != null && this.enemy.hasDebuff(1), this.enemy != null && this.enemy.hasDebuff(2), this.enemy != null && this.enemy.hasDebuff(10), bl2, n3, (this.enemy == null ? 0 : this.enemy.rainbowCaptureBonusPoints()) + (this.rainbowCharms == null ? 0 : this.rainbowCharms.captureFailureBonusPoints()), this.enemyRender.relationClass, this.enemy.level, n2, bl);
    }

    private boolean playerHasBindStatus() {
        return this.player != null && this.player.commandBlocked(StatusCommandRestrictions.Command.SWITCH_PET);
    }

    private boolean playerCommandBlocked(int n) {
        if (this.player == null) {
            return false;
        }
        if (n == 5) {
            return this.player.runBlocked();
        }
        return (n == 2 || n == 3) && this.playerHasBindStatus();
    }

    private boolean tickSkillList(VqsvGameRuntime.Scene scene) {
        if (this.redirectDeadPlayerAction(scene, "1V1_DEAD_SKILL_BLOCKED", "P3 Skill guard")) {
            return false;
        }
        if (this.countdown()) {
            return false;
        }
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE_SKILL;
        MenuAction menuAction = this.handleSkillInput(scene);
        if (menuAction == MenuAction.BACK) {
            this.forcedPetSwitch = false;
            this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            return false;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, "Chi\u1ebfn \u0111\u1ea5u");
            return false;
        }
        boolean bl = scene.battleSkillIds.length > 0;
        boolean bl2 = this.player != null;
        int n = -1;
        int n2 = 0;
        if (bl && bl2) {
            this.selectedSkillId = scene.battleSkillIds[scene.battleSkillIndex];
            n = this.skillSlot(this.player, this.selectedSkillId);
            n2 = n < 0 ? 0 : this.player.skillPpAt(n);
        }
        BattleSelectionEngine.SkillValidationResult skillValidationResult = BATTLE_SELECTION_ENGINE.decideSkillValidation(new BattleSelectionEngine.SkillValidationInput(bl, bl2, n, n2));
        switch (skillValidationResult.outcome) {
            case SKILL_EMPTY: {
                this.enterWarning(scene, "Kh\u00f4ng c\u00f3 k\u1ef9 n\u0103ng gi\u00e1 tr\u1ecb, kh\u00f4ng c\u00e1ch n\u00e0o chi\u1ebfn \u0111\u1ea5u", BattleRuntimeState.P3_SKILL_LIST);
                return false;
            }
            case SKILL_NO_PP: {
                this.enterWarning(scene, "K\u1ef9 n\u0103ng gi\u00e1 tr\u1ecb ch\u01b0a \u0111\u1ee7", BattleRuntimeState.P3_SKILL_LIST);
                return false;
            }
            case READY: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported skill validation outcome " + String.valueOf((Object)skillValidationResult.outcome));
            }
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.selectedSkillId);
        if (battleSkillRow != null && !this.player.canUseSkillTier(battleSkillRow.learnTier)) {
            this.enterWarning(scene, "Phong B\u1ebf: kh\u00f4ng th\u1ec3 d\u00f9ng Skill Tier 2\u20133.", BattleRuntimeState.P3_SKILL_LIST);
            return false;
        }
        this.prepareTargetList(scene, this.player, this.selectedSkillId);
        scene.session.story.trace().add("PORTED battle P3 confirm skill=" + this.selectedSkillId + " name=" + (String)(battleSkillRow == null ? "Skill " + this.selectedSkillId : battleSkillRow.name("Skill " + this.selectedSkillId)) + " ppBefore=" + this.player.skillPpAt(n) + " targetSide=" + (battleSkillRow == null ? -1 : battleSkillRow.targetSide) + " targetCount=" + this.targetUnits.length + " formation=" + this.sourceFormation());
        BattleSelectionEngine.SkillTargetResult skillTargetResult = BATTLE_SELECTION_ENGINE.decideSkillTarget(new BattleSelectionEngine.SkillTargetInput(this.targetUnits.length, this.sourceFormation()));
        switch (skillTargetResult.outcome) {
            case NO_TARGET: {
                this.enterWarning(scene, "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng c\u00f3, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", BattleRuntimeState.P3_SKILL_LIST);
                return false;
            }
            case EXECUTE_DIRECT: {
                this.commitSelectedTarget(scene, 0);
                this.enterState(scene, BattleRuntimeState.P2_SELECT_EXECUTE, battleSkillRow == null ? this.playerRender.name : battleSkillRow.name("Skill " + this.selectedSkillId), 6);
                break;
            }
            case SELECT_TARGET: {
                this.enterState(scene, BattleRuntimeState.P6_TARGET_SELECT, battleSkillRow == null ? this.playerRender.name : battleSkillRow.name("Skill " + this.selectedSkillId), 6);
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported skill target outcome " + String.valueOf((Object)skillTargetResult.outcome));
            }
        }
        return false;
    }

    private void prepareTargetList(VqsvGameRuntime.Scene scene, BattleUnit battleUnit, int n) {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
        int n2 = battleSkillRow == null ? 0 : battleSkillRow.targetSide;
        boolean bl = battleUnit == this.player;
        boolean bl2 = false;
        boolean bl3 = false;
        BattleSelectionEngine.TargetPlan targetPlan = BATTLE_SELECTION_ENGINE.planTargets(new BattleSelectionEngine.TargetInput(bl, n2, this.player != null && this.player.alive(), this.enemy != null && this.enemy.alive(), bl2, bl3));
        BattleUnit[] battleUnitArray = this.targetUnitsForSlots(targetPlan.normalSlots);
        BattleUnit[] battleUnitArray2 = this.targetUnitsForSlots(targetPlan.targetSlots);
        String string = this.targetDebugNames(Arrays.asList(battleUnitArray));
        int n3 = 0;
        if (targetPlan.randomBound > 0) {
            String string2 = targetPlan.mode == BattleSelectionEngine.TargetMode.DEBUFF9_RANDOM ? "battle.target.debuff9.skill" + n : "battle.target.debuff8.gameplayFixed.skill" + n;
            n3 = SOURCE_RANDOM.a(string2, targetPlan.randomBound, scene.session.story.trace());
        }
        if (targetPlan.mode == BattleSelectionEngine.TargetMode.DEBUFF9_RANDOM) {
            this.selectedTargetIndex = BATTLE_SELECTION_ENGINE.resolveTargetIndex(targetPlan, n3);
            scene.session.story.trace().add("PORTED battle debuff9 Hon Loan target consumer source=game.d.f(attacker) skill=" + n + " sourceColumn9=" + n2 + " normalNames=" + string + " normalSlots=" + Arrays.toString(targetPlan.normalSlots) + " rerouteNames=" + this.targetDebugNames(Arrays.asList(battleUnitArray2)) + " rerouteSlots=" + Arrays.toString(targetPlan.targetSlots) + " randomIndex=" + n3 + " excludesAttacker=true skill55Producer=GAMEPLAY_FIXED");
            this.targetUnits = battleUnitArray2;
            this.targetSlots = Arrays.copyOf(targetPlan.targetSlots, targetPlan.targetSlots.length);
            this.syncTargetRenderState(scene);
            scene.session.story.trace().add("PORTED battle target vector game.d.b(skill): skill=" + n + " targetSide=" + n2 + " debuff9=true slots=" + Arrays.toString(this.targetSlots) + " names=" + Arrays.toString(scene.battleTargetNames));
            return;
        }
        if (targetPlan.mode == BattleSelectionEngine.TargetMode.DEBUFF8_ROLL) {
            this.selectedTargetIndex = BATTLE_SELECTION_ENGINE.resolveTargetIndex(targetPlan, n3);
            scene.session.story.trace().add("INTENTIONAL battle debuff8 Quy Mi target consumer GAMEPLAY_FIXED skill=" + n + " sourceColumn9=" + n2 + " roll=" + n3 + " selfChance=55 opponentChance=45 normalNames=" + string + " normalSlots=" + Arrays.toString(targetPlan.normalSlots) + " rerouteNames=" + this.targetDebugNames(Arrays.asList(battleUnitArray2)) + " selectedIndex=" + this.selectedTargetIndex + " selectedTarget=" + (battleUnitArray2.length == 0 ? "none" : this.unitName(battleUnitArray2[this.selectedTargetIndex])) + " includesAttacker=true outgoingDamageBonus=10 skill54Producer=GAMEPLAY_FIXED");
        }
        this.targetUnits = battleUnitArray2;
        this.targetSlots = Arrays.copyOf(targetPlan.targetSlots, targetPlan.targetSlots.length);
        if (targetPlan.mode == BattleSelectionEngine.TargetMode.NORMAL) {
            this.selectedTargetIndex = Math.max(0, Math.min(this.selectedTargetIndex, Math.max(0, this.targetUnits.length - 1)));
        }
        this.syncTargetRenderState(scene);
        scene.session.story.trace().add("PORTED battle target vector game.d.b(skill): skill=" + n + " targetSide=" + n2 + " slots=" + Arrays.toString(this.targetSlots) + " names=" + Arrays.toString(scene.battleTargetNames));
    }

    private BattleUnit[] targetUnitsForSlots(int[] nArray) {
        BattleUnit[] battleUnitArray = new BattleUnit[nArray.length];
        for (int i = 0; i < nArray.length; ++i) {
            battleUnitArray[i] = nArray[i] == 1 ? this.player : this.enemy;
        }
        return battleUnitArray;
    }

    private String targetDebugNames(List<BattleUnit> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (BattleUnit battleUnit : list) {
            arrayList.add(battleUnit == null ? "null" : this.unitName(battleUnit));
        }
        return arrayList.toString();
    }

    private int sourceFormation() {
        return this.battleMode.length > 0 ? this.battleMode[0] : 0;
    }

    private void syncTargetRenderState(VqsvGameRuntime.Scene scene) {
        scene.battleTargetCount = this.targetUnits.length;
        scene.battleTargetIndex = Math.max(0, Math.min(this.selectedTargetIndex, Math.max(0, this.targetUnits.length - 1)));
        scene.battleTargetNames = new String[this.targetUnits.length];
        scene.battleTargetSlots = Arrays.copyOf(this.targetSlots, this.targetSlots.length);
        scene.battleTargetPlayerSide = false;
        for (int i = 0; i < this.targetUnits.length; ++i) {
            scene.battleTargetNames[i] = this.unitName(this.targetUnits[i]);
            if (i != scene.battleTargetIndex) continue;
            scene.battleTargetPlayerSide = this.targetUnits[i] == this.player;
        }
        scene.battleTargetRenderState = new VqsvBattleTargetRenderState(scene.battleTargetNames, scene.battleTargetSlots, scene.battleTargetIndex, scene.battleTargetCount, scene.battleTargetPlayerSide);
    }

    private boolean tickTargetSelect(VqsvGameRuntime.Scene scene) {
        if (this.countdown()) {
            return false;
        }
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.TARGET;
        MenuAction menuAction = this.handleTargetInput(scene);
        this.syncTargetRenderState(scene);
        if (menuAction == MenuAction.BACK) {
            this.prepareSkillMenu(scene);
            this.enterState(scene, BattleRuntimeState.P3_SKILL_LIST, "Chi\u1ebfn \u0111\u1ea5u", 6);
            return false;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, scene.battleLog);
            return false;
        }
        BattleSelectionEngine.TargetConfirmResult targetConfirmResult = BATTLE_SELECTION_ENGINE.decideTargetConfirm(new BattleSelectionEngine.TargetConfirmInput(this.targetUnits.length));
        switch (targetConfirmResult.outcome) {
            case NO_TARGET: {
                this.enterWarning(scene, "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng c\u00f3, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", BattleRuntimeState.P3_SKILL_LIST);
                return false;
            }
            case EXECUTE_SELECTED: {
                this.commitSelectedTarget(scene, this.selectedTargetIndex);
                BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.selectedSkillId);
                this.enterState(scene, BattleRuntimeState.P2_SELECT_EXECUTE, battleSkillRow == null ? this.playerRender.name : battleSkillRow.name("Skill " + this.selectedSkillId), 6);
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported target confirmation outcome " + String.valueOf((Object)targetConfirmResult.outcome));
            }
        }
        return false;
    }

    private MenuAction handleTargetInput(VqsvGameRuntime.Scene scene) {
        int n = this.targetIndexAt(scene.battleHoverX, scene.battleHoverY);
        if (n >= 0) {
            scene.battleTargetIndex = n;
        }
        boolean bl = VqsvBattleRuntime.battlePointerClickPending(scene);
        int n2 = this.targetIndexAt(scene.battleClickX, scene.battleClickY);
        boolean bl2 = scene.battleClickX >= 0 && scene.battleClickY >= 286 && scene.battleClickX <= 38 && scene.battleClickY <= 319;
        scene.battleClickX = -1;
        scene.battleClickY = -1;
        if (bl2 || scene.keyLeft && !this.wasLeftPressed && this.targetUnits.length <= 1) {
            this.wasLeftPressed = scene.keyLeft;
            if (bl2) {
                scene.key0 = false;
            }
            return bl2 ? MenuAction.BACK : MenuAction.NONE;
        }
        if (n2 >= 0) {
            this.selectedTargetIndex = n2;
            scene.key0 = false;
            return MenuAction.CONFIRM;
        }
        if (bl) {
            scene.key0 = false;
            return MenuAction.NONE;
        }
        boolean bl3 = scene.keyLeft && !this.wasLeftPressed || scene.keyUp && !this.wasUpPressed;
        boolean bl4 = scene.keyRight && !this.wasRightPressed || scene.keyDown && !this.wasDownPressed;
        this.wasLeftPressed = scene.keyLeft;
        this.wasRightPressed = scene.keyRight;
        this.wasUpPressed = scene.keyUp;
        this.wasDownPressed = scene.keyDown;
        if (bl3 && this.targetUnits.length > 0) {
            this.selectedTargetIndex = (this.selectedTargetIndex + this.targetUnits.length - 1) % this.targetUnits.length;
            return MenuAction.NONE;
        }
        if (bl4 && this.targetUnits.length > 0) {
            this.selectedTargetIndex = (this.selectedTargetIndex + 1) % this.targetUnits.length;
            return MenuAction.NONE;
        }
        if (scene.key0) {
            scene.key0 = false;
            return MenuAction.CONFIRM;
        }
        return MenuAction.NONE;
    }

    private int targetIndexAt(int n, int n2) {
        if (n >= 132 && n <= 228 && n2 >= 70 && n2 <= 188) {
            return this.targetIndexForUnit(this.enemy);
        }
        if (n >= 18 && n <= 114 && n2 >= 140 && n2 <= 235) {
            return this.targetIndexForUnit(this.player);
        }
        return -1;
    }

    private int targetIndexForUnit(BattleUnit battleUnit) {
        for (int i = 0; i < this.targetUnits.length; ++i) {
            if (this.targetUnits[i] != battleUnit) continue;
            return i;
        }
        return -1;
    }

    private void commitSelectedTarget(VqsvGameRuntime.Scene scene, int n) {
        this.selectedTargetIndex = Math.max(0, Math.min(n, Math.max(0, this.targetUnits.length - 1)));
        this.selectedTarget = this.targetUnits[this.selectedTargetIndex];
        if (this.player != null && this.selectedTarget != null) {
            this.player.selectSkill(this.selectedSkillId, this.selectedTarget);
            this.player.selectedTargetSlot = (byte)(this.selectedTargetIndex < this.targetSlots.length ? this.targetSlots[this.selectedTargetIndex] : -1);
        }
        this.syncTargetRenderState(scene);
        scene.session.story.trace().add("PORTED battle P6/game.d.i target confirm skill=" + this.selectedSkillId + " targetIndex=" + this.selectedTargetIndex + " targetSlot=" + (this.selectedTargetIndex < this.targetSlots.length ? this.targetSlots[this.selectedTargetIndex] : -1) + " target=" + (this.selectedTarget == null ? "none" : this.unitName(this.selectedTarget)));
    }

    private int skillSlot(BattleUnit battleUnit, int n) {
        for (int i = 0; i < battleUnit.skillIds.length; ++i) {
            if (battleUnit.skillAt(i) != n) continue;
            return i;
        }
        return -1;
    }

    private boolean tickCatchList(VqsvGameRuntime.Scene scene) {
        if (this.rejectForbiddenCapture(scene, "P21 catch-list guard")) {
            return false;
        }
        if (this.countdown()) {
            return false;
        }
        if (scene.keyBack) {
            scene.keyBack = false;
            this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            return false;
        }
        MenuAction menuAction = this.handleMenuInput(scene);
        if (menuAction == MenuAction.BACK) {
            this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            return false;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, "B\u1eaft \u0111\u01b0\u1ee3c");
            return false;
        }
        boolean bl = scene.battleMenuIds.length > 0;
        int n = bl ? scene.battleMenuIds[scene.battleMenuIndex] : -1;
        BagItemState bagItemState = bl ? scene.session.inventory.bagItems.get(n) : null;
        BattleSelectionEngine.CatchSelectionResult catchSelectionResult = BATTLE_SELECTION_ENGINE.decideCatchSelection(new BattleSelectionEngine.CatchSelectionInput(bl, n, bagItemState == null ? 0 : bagItemState.count));
        switch (catchSelectionResult.outcome) {
            case NO_BALLS: {
                if (bl) {
                    scene.session.story.trace().add("PORTED/PARTIAL battle P21 game.h.ai missing-count msgwarm.ui item=" + n + " count=" + (bagItemState == null ? -1 : bagItemState.count) + "; item0 PC-free hook not taken");
                }
                this.enterWarning(scene, "S\u1ed1 l\u01b0\u1ee3ng Pokemon ball kh\u00f4ng \u0111\u1ee7", BattleRuntimeState.P21_CATCH_LIST);
                return false;
            }
            case GRANT_PC_FREE_BALL: {
                VqsvSourceOps.sourceAddItem(scene, n, 1);
                bagItemState = scene.session.inventory.bagItems.get(n);
                scene.session.story.trace().add("PORTED/REBUILD_POLICY battle P21 PC-free purchase bypass item=0 sourcePath=game.h.ai f=1; mobile purchase route removed for PC rebuild grant=1 count=" + (bagItemState == null ? -1 : bagItemState.count));
                break;
            }
            case USE_BALL: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported catch selection outcome " + String.valueOf((Object)catchSelectionResult.outcome));
            }
        }
        VqsvSourceOps.sourceRemoveItem(scene, n, 1);
        this.selectedItemId = n;
        if (this.isBunnyCaptureBattle() && this.bunnyTutorialFirstCatchPending && n == 1) {
            this.bunnyTutorialFirstCatchPending = false;
            this.bunnyTutorialForceFailActive = true;
            this.setBunnyTutorialState(scene, 0, 5, "game.d.m() V=4->5 first ball confirm force P17 fail");
            scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial game.d.m() U=0,V=4->5 first item=1 will force P17 fail");
        } else if (this.isBunnyCaptureBattle() && this.bunnyTutorialRetryPending && n == 0) {
            this.bunnyTutorialRetryPending = false;
            this.setBunnyTutorialState(scene, 0, 8, "game.d.m() V=7->8 retry ball confirm");
            scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial game.d.m() U=0,V=7->8 retry item=0");
        }
        this.initCatchResult(scene, n);
        this.enterState(scene, BattleRuntimeState.P17_CATCH_RESULT, "\u0110\u00e3 ch\u1ecdn phong \u1ea5n c\u1ea7u", 0);
        return false;
    }

    private boolean tickCatchResult(VqsvGameRuntime.Scene scene) {
        if (this.rejectForbiddenCapture(scene, "P17 catch-result guard")) {
            return false;
        }
        if (this.catchOpenBoxState != 0) {
            this.holdCatchSuccessVisuals(scene);
            if (this.tickCatchOpenBox(scene)) {
                this.enterState(scene, BattleRuntimeState.P8_WIN, this.battleWinLog(), 6);
            }
            return false;
        }
        this.syncCatchRenderState(scene, this.catchPhase);
        boolean bl = this.catchAnimAtLastFrame();
        if (this.catchPhase == 0 && bl) {
            this.advanceCatchPhase(scene, 1, "\u0110\u00e3 ch\u1ecdn phong \u1ea5n c\u1ea7u");
        } else if (this.catchPhase == 1 && bl && this.tickCatchEffectSourceLike()) {
            this.advanceCatchPhase(scene, 2, "\u0110\u00e3 ch\u1ecdn phong \u1ea5n c\u1ea7u");
        } else if (this.catchPhase == 2 && bl) {
            this.advanceCatchPhase(scene, this.catchCaught ? 3 : 4, (String)(this.catchCaught ? "B\u1eaft th\u00e0nh c\u00f4ng #2" + this.enemyRender.name : "\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t"));
        } else {
            if (this.catchPhase == 3 && bl) {
                this.holdCatchSuccessVisuals(scene);
                if (this.isBunnyCaptureBattle() && this.bunnyTutorialU == 0 && this.bunnyTutorialV == 8) {
                    this.setBunnyTutorialState(scene, -1, 0, "game.d.l() V=8 cleanup after Bunny catch success");
                }
                this.applyCatchStorage(scene);
                this.setHp(this.enemy, 0);
                this.openCatchResultBox(scene, this.catchWinLog, "game.d P17 q=3 S.b(openbox.ui)");
                return false;
            }
            if (this.catchPhase == 4 && bl && this.tickCatchEffectSourceLike()) {
                this.clearCatchVisuals(scene, true);
                if (this.rainbowCharms != null && this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.PREVENT_CAPTURE_FLEE) && !this.isBunnyCaptureBattle()) {
                    int n = this.rainbowCharms.recordCaptureFailureBonus();
                    scene.session.story.trace().add("UNIFIED RAINBOW-CHARM prevent_capture_flee sourceFailureRouteHasNoFlee=true captureBonusGained=" + n + " captureBonusTotal=" + this.rainbowCharms.captureFailureBonusPoints());
                }
                BattleOutcomeEngine.CatchFailureOutcome catchFailureOutcome = BATTLE_OUTCOME_ENGINE.decideCatchFailure(this.isBunnyCaptureBattle() && this.bunnyTutorialForceFailActive);
                switch (catchFailureOutcome) {
                    case QUEUE_BUNNY_RETRY: {
                        this.bunnyTutorialForceFailActive = false;
                        this.bunnyTutorialRetryPending = true;
                        this.bunnyTutorialRetryPromptAfterEnemy = true;
                        this.playerActionThisRound = true;
                        scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial U=0,V=5 first catch failed; queue enemy action before retry taskTip");
                        this.enterState(scene, BattleRuntimeState.P1_DISPATCH, "\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t", 6);
                        return false;
                    }
                    case RETURN_DISPATCH: {
                        this.playerActionThisRound = true;
                        this.enterState(scene, BattleRuntimeState.P1_DISPATCH, "\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t", 6);
                        return false;
                    }
                }
                throw new IllegalStateException("Unsupported catch failure outcome " + String.valueOf((Object)catchFailureOutcome));
            }
        }
        this.tickCatchObjects();
        this.syncCatchRenderState(scene, this.catchPhase);
        return false;
    }

    private boolean tickBunnyTutorialWeakPrompt(VqsvGameRuntime.Scene scene) {
        this.syncRenderState(scene, "Di L\u1eb7c th\u1ecf th\u1ecf \u0111\u00e3 b\u1ecb th\u01b0\u01a1ng, nhanh s\u1eed d\u1ee5ng phong \u1ea5n c\u1ea7u");
        if (scene.text != null && scene.text.readyForKey && scene.key0) {
            scene.text.confirm();
            scene.key0 = false;
            if (scene.text == null || scene.text.disposed) {
                scene.text = null;
                this.bunnyTutorialWeakPromptActive = false;
                this.setBunnyTutorialState(scene, 0, 3, "game.d.l() V=1 prompt closed; guide catch command");
                this.setBattleCommandIndex(scene, 1);
                scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial U=0,V=1 weak taskTip closed, return P20 with catch command selected");
                this.enterCommandState(scene, "Di L\u1eb7c th\u1ecf th\u1ecf \u0111\u00e3 b\u1ecb th\u01b0\u01a1ng, nhanh s\u1eed d\u1ee5ng phong \u1ea5n c\u1ea7u", 6);
            }
        }
        return false;
    }

    private boolean tickBunnyTutorialRetryPrompt(VqsvGameRuntime.Scene scene) {
        this.syncRenderState(scene, "\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t, th\u1eed d\u00f9ng lo\u1ea1i x\u1ecbn T\u1ea5t tr\u00fang c\u1ea7u xem sao!");
        if (scene.text != null && scene.text.readyForKey && scene.key0) {
            scene.text.confirm();
            scene.key0 = false;
            if (scene.text == null || scene.text.disposed) {
                scene.text = null;
                this.bunnyTutorialRetryPromptActive = false;
                this.setBunnyTutorialState(scene, 0, 7, "game.d.l() V=6 taskTip closed");
                this.prepareCatchMenu(scene);
                scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial U=0,V=6 prompt closed, re-enter P21");
                this.enterState(scene, BattleRuntimeState.P21_CATCH_LIST, "\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t, th\u1eed d\u00f9ng lo\u1ea1i x\u1ecbn T\u1ea5t tr\u00fang c\u1ea7u xem sao!", 6);
            }
        }
        return false;
    }

    private void initCatchResult(VqsvGameRuntime.Scene scene, int n) {
        this.catchPhase = 0;
        this.catchPhaseTicks = 0;
        this.catchRoll = this.sourceCatchRollPercent(scene);
        BattleOutcomeEngine.CatchResult catchResult = BATTLE_OUTCOME_ENGINE.decideCatch(this.catchInput(n, this.catchRoll, this.bunnyTutorialForceFailActive));
        this.catchChance = catchResult.chance;
        this.catchCaught = catchResult.caught;
        this.catchTraceWritten = false;
        this.catchWinLog = null;
        this.catchStorageResult = -1;
        this.catchOpenBoxState = 0;
        this.catchAnim = SpriteAnimator.load(269);
        this.setCatchAnimState(0, false);
        this.clearCatchEffect();
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CATCH_ANIM;
        scene.battleCatchSpriteId = 269;
        scene.battleCatchItemId = n;
        scene.battleCatchChance = this.catchChance;
        scene.battleCatchRoll = this.catchRoll;
        scene.battleCatchCaught = this.catchCaught;
        scene.battleCatchVisible = true;
        this.syncCatchRenderState(scene, this.catchPhase);
        scene.session.story.trace().add("PORTED battle P21 confirm item=" + n + " consumed=1 next=P17 sprite=269 chance=" + this.catchChance + " roll=" + this.catchRoll + " caught=" + this.catchCaught + " forceFail=" + this.bunnyTutorialForceFailActive);
    }

    private int sourceCatchRollPercent(VqsvGameRuntime.Scene scene) {
        return SOURCE_RANDOM.a("battle.P17.catch", 100, scene.session.story.trace());
    }

    private void advanceCatchPhase(VqsvGameRuntime.Scene scene, int n, String string) {
        this.catchPhase = n;
        this.catchPhaseTicks = 0;
        if (n == 1) {
            this.setCatchAnimState(1, true);
            this.startCatchEffect(new int[][]{{10, 0, 0}, {7, 0, -10}, {4, 0, -20}}, 9, false);
        } else if (n == 2) {
            this.setCatchAnimState(2, false);
            this.clearCatchEffect();
        } else if (n == 3) {
            this.setCatchAnimState(3, true);
            this.clearCatchEffect();
        } else if (n == 4) {
            this.setCatchAnimState(1, true);
            this.startCatchEffect(new int[][]{{4, 0, -20}, {6, 0, -12}, {8, 0, -4}, {10, 0, 0}}, 8, true);
        }
        this.syncCatchRenderState(scene, n);
        this.syncRenderState(scene, string);
    }

    private void syncCatchRenderState(VqsvGameRuntime.Scene scene, int n) {
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CATCH_ANIM;
        scene.battleCatchVisible = true;
        scene.battleCatchPhase = n;
        scene.battleCatchTicks = this.catchPhaseTicks;
        scene.battleCatchSpriteId = 269;
        scene.battleCatchAnimCursor = this.catchAnim == null ? 0 : this.catchAnim.cursor();
        scene.battleCatchItemId = this.selectedItemId;
        scene.battleCatchChance = this.catchChance;
        scene.battleCatchRoll = this.catchRoll;
        scene.battleCatchCaught = this.catchCaught;
        scene.battleEnemyHiddenByCatch = n >= 1;
        this.syncCatchEffectRender(scene);
        this.syncCatchRenderSnapshot(scene);
        if (!this.catchTraceWritten && n == 0) {
            this.catchTraceWritten = true;
            scene.session.story.trace().add("PORTED/PARTIAL battle P17 source-timed q=0..4 item=" + this.selectedItemId + " chance=" + this.catchChance + " roll=" + this.catchRoll + " decision=ae.a(100)<chance forceFail=" + this.bunnyTutorialForceFailActive + " caught=" + this.catchCaught + " sprite=269 from source f.aj; H/ah type8 source scale/offset/timing ported");
        }
    }

    private void setCatchAnimState(int n, boolean bl) {
        this.catchAnimHoldLast = bl;
        if (this.catchAnim != null) {
            this.catchAnim.setState(n);
        }
    }

    private boolean catchAnimAtLastFrame() {
        return this.catchAnim == null || this.catchAnim.isOnLastFrame();
    }

    private void tickCatchObjects() {
        if (this.catchAnim != null) {
            if (this.catchAnimHoldLast && this.catchAnimAtLastFrame()) {
                this.catchAnim.tickHoldLast();
            } else {
                this.catchAnim.tick();
            }
        }
        ++this.catchPhaseTicks;
    }

    private void startCatchEffect(int[][] nArray, int n, boolean bl) {
        this.catchEffectT0 = 0;
        this.catchEffectT1 = n;
        this.catchEffectT2 = 1;
        this.catchEffectT3 = Math.max(1, nArray.length);
        this.catchEffectT4 = bl ? 1 : 0;
        this.catchEffectSteps = nArray;
        this.updateCatchEffectCurrentStep();
    }

    private void clearCatchEffect() {
        this.catchEffectT0 = 0;
        this.catchEffectT1 = 0;
        this.catchEffectT2 = 1;
        this.catchEffectT3 = 1;
        this.catchEffectT4 = 0;
        this.catchEffectSteps = null;
        this.catchEffectScale10 = 10;
        this.catchEffectDx = 0;
        this.catchEffectDy = 0;
    }

    private boolean catchEffectActive() {
        return this.catchEffectSteps != null && this.catchEffectT1 > 0;
    }

    private boolean tickCatchEffectSourceLike() {
        if (!this.catchEffectActive()) {
            return true;
        }
        if (this.catchEffectT0 < this.catchEffectT1 / this.catchEffectT3 * this.catchEffectT2) {
            this.updateCatchEffectCurrentStep();
        } else {
            ++this.catchEffectT2;
            this.updateCatchEffectCurrentStep();
        }
        if (this.catchEffectT0 < this.catchEffectT1) {
            ++this.catchEffectT0;
            return false;
        }
        this.clearCatchEffect();
        return true;
    }

    private void updateCatchEffectCurrentStep() {
        if (!this.catchEffectActive()) {
            this.catchEffectScale10 = 10;
            this.catchEffectDx = 0;
            this.catchEffectDy = 0;
            return;
        }
        int n = Math.max(0, Math.min(this.catchEffectSteps.length - 1, this.catchEffectT2 - 1));
        this.catchEffectScale10 = this.catchEffectSteps[n][0];
        this.catchEffectDx = this.catchEffectSteps[n][1];
        this.catchEffectDy = this.catchEffectSteps[n][2];
    }

    private void syncCatchEffectRender(VqsvGameRuntime.Scene scene) {
        if (!this.catchEffectActive()) {
            scene.battleCatchEffectVisible = false;
            scene.battleCatchEffectDx = 0;
            scene.battleCatchEffectDy = 0;
            scene.battleCatchEffectScale10 = 10;
            return;
        }
        scene.battleCatchEffectVisible = true;
        scene.battleCatchEffectScale10 = this.catchEffectScale10;
        scene.battleCatchEffectDx = this.catchEffectDx;
        scene.battleCatchEffectDy = this.catchEffectDy;
    }

    private void holdCatchSuccessVisuals(VqsvGameRuntime.Scene scene) {
        scene.battleCatchVisible = true;
        scene.battleCatchEffectVisible = false;
        scene.battleCatchSpriteId = 269;
        scene.battleCatchPhase = 3;
        scene.battleCatchAnimCursor = this.catchAnim == null ? scene.battleCatchAnimCursor : this.catchAnim.cursor();
        scene.battleEnemyHiddenByCatch = true;
        this.clearCatchEffect();
        this.syncCatchRenderSnapshot(scene);
    }

    private void clearCatchVisuals(VqsvGameRuntime.Scene scene, boolean bl) {
        scene.battleCatchVisible = false;
        scene.battleCatchEffectVisible = false;
        if (bl) {
            scene.battleEnemyHiddenByCatch = false;
        }
        this.clearCatchEffect();
        this.syncCatchRenderSnapshot(scene);
    }

    private void syncCatchRenderSnapshot(VqsvGameRuntime.Scene scene) {
        scene.battleCatchRenderState = new VqsvBattleCatchRenderState(scene.battleCatchSpriteId, scene.battleCatchPhase, scene.battleCatchTicks, scene.battleCatchAnimCursor, scene.battleCatchItemId, scene.battleCatchChance, scene.battleCatchRoll, scene.battleCatchCaught, scene.battleCatchVisible, scene.battleCatchEffectVisible, scene.battleCatchEffectDx, scene.battleCatchEffectDy, scene.battleCatchEffectScale10, scene.battleEnemyHiddenByCatch);
    }

    private void openCatchResultBox(VqsvGameRuntime.Scene scene, String string, String string2) {
        scene.battleOpenBox = VqsvOpenBoxView.of(string);
        scene.text = TextBox.openBox(string);
        this.catchOpenBoxState = this.catchStorageResult == 1 ? 2 : 1;
        scene.session.story.trace().add("PORTED/PARTIAL battle P17 " + string2 + " f=" + this.catchOpenBoxState + " storage=" + this.catchStorageResult + " text=" + TextBox.decodeMojibake(string));
    }

    private boolean tickCatchOpenBox(VqsvGameRuntime.Scene scene) {
        this.syncRenderState(scene, this.battleWinLog());
        if (scene.text != null) {
            if (scene.text.readyForKey && scene.key0) {
                scene.text.confirm();
                scene.key0 = false;
                if (scene.text.disposed) {
                    scene.text = null;
                    scene.battleOpenBox = VqsvOpenBoxView.EMPTY;
                }
            }
            if (scene.text != null) {
                return false;
            }
        }
        BattleOutcomeEngine.CatchOpenBoxResult catchOpenBoxResult = BATTLE_OUTCOME_ENGINE.decideCatchOpenBox(this.catchOpenBoxState);
        switch (catchOpenBoxResult.outcome) {
            case SHOW_BANK_NOTICE: {
                this.catchOpenBoxState = 4;
                scene.battleOpenBox = VqsvOpenBoxView.of("S\u1ee7ng v\u1eadt ba l\u00f4 \u0111\u00e3 \u0111\u1ee7, \u0111\u00e3 \u0111\u1ec3 v\u00e0o ng\u00e2n h\u00e0ng");
                scene.text = TextBox.openBox("S\u1ee7ng v\u1eadt ba l\u00f4 \u0111\u00e3 \u0111\u1ee7, \u0111\u00e3 \u0111\u1ec3 v\u00e0o ng\u00e2n h\u00e0ng");
                scene.session.story.trace().add("PORTED/PARTIAL battle P17 S.f=2->4 second openbox.ui bank notice");
                return false;
            }
            case COMPLETE: {
                scene.session.story.trace().add("PORTED/PARTIAL battle P17 S.ax() closed f=" + this.catchOpenBoxState + " -> game.i.a().a(10)/battle exit");
                this.catchOpenBoxState = 0;
                scene.battleOpenBox = VqsvOpenBoxView.EMPTY;
                return true;
            }
            case WAIT: {
                return false;
            }
        }
        throw new IllegalStateException("Unsupported catch open-box outcome " + String.valueOf((Object)catchOpenBoxResult.outcome));
    }

    private String applyCatchStorage(VqsvGameRuntime.Scene scene) {
        if (this.captureForbidden()) {
            scene.session.story.trace().add("BLOCKED trainer-owned capture at storage boundary label=" + this.sourceBattleLabel + " npcEnemyEntry=" + this.npcEnemyEntry + " policy=" + String.valueOf((Object)this.capturePolicy));
            return "Tr\u1eadn chi\u1ebfn n\u00e0y kh\u00f4ng cho b\u1eaft s\u1ee7ng v\u1eadt";
        }
        PetState petState = BattlePetStateAdapter.caught(Math.min(scene.session.pets.roster.size(), 5), this.enemy);
        scene.session.progression.collection.markCollected(petState.speciesId);
        BattleOutcomeEngine.CatchStorageResult catchStorageResult = BATTLE_OUTCOME_ENGINE.decideCatchStorage(new BattleOutcomeEngine.CatchStorageInput(scene.session.pets.roster.size(), scene.session.pets.bank.size(), new PetBankExpansionService().capacity(scene.session)));
        this.catchStorageResult = catchStorageResult.sourceResult;
        switch (catchStorageResult.outcome) {
            case ROSTER: {
                scene.session.pets.roster.add(petState);
                scene.session.story.trace().add("PORTED battle P17 storage game.g.y=0 add bag species=" + petState.speciesId + " bagSize=" + scene.session.pets.roster.size() + " payloadLen=" + VqsvBattleRuntime.compatibilityPayloadLength(petState));
                this.catchWinLog = "B\u1eaft th\u00e0nh c\u00f4ng #2" + this.enemyRender.name;
                return this.catchWinLog;
            }
            case BANK: {
                petState.slot = scene.session.pets.bank.size();
                scene.session.pets.bank.add(petState);
                scene.session.story.trace().add("PORTED battle P17 storage game.g.y=1 add bank species=" + petState.speciesId + " bankSize=" + scene.session.pets.bank.size() + " payloadLen=" + VqsvBattleRuntime.compatibilityPayloadLength(petState));
                this.catchWinLog = "B\u1eaft th\u00e0nh c\u00f4ng #2" + this.enemyRender.name;
                return this.catchWinLog;
            }
            case RELEASE: {
                scene.session.story.trace().add("PORTED battle P17 storage game.g.y=2 full release species=" + petState.speciesId);
                this.catchWinLog = "Kh\u00f4ng c\u00f2n kh\u00f4ng gian, s\u1ee7ng v\u1eadt n\u00e0y \u0111\u00e3 ph\u00f3ng sinh";
                return this.catchWinLog;
            }
        }
        throw new IllegalStateException("Unsupported catch storage outcome " + String.valueOf((Object)catchStorageResult.outcome));
    }

    private boolean tickItemList(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (this.countdown()) {
            return false;
        }
        MenuAction menuAction = this.handleMenuInput(scene);
        if (menuAction == MenuAction.BACK) {
            this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            return false;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, "\u0110\u1ea1o c\u1ee5");
            return false;
        }
        boolean bl2 = bl = scene.battleMenuIds.length > 0;
        if (bl) {
            this.selectedItemId = scene.battleMenuIds[scene.battleMenuIndex];
        }
        BattleItemRow battleItemRow = bl ? VqsvBattleTables.instance().item(this.selectedItemId) : null;
        int n = battleItemRow == null ? -1 : battleItemRow.behavior;
        BattleSelectionEngine.ItemListResult itemListResult = BATTLE_SELECTION_ENGINE.decideItemList(new BattleSelectionEngine.ItemListInput(bl, n));
        switch (itemListResult.outcome) {
            case NO_ITEMS: {
                this.enterWarning(scene, "Kh\u00f4ng c\u00f3 \u0111\u1ea1o c\u1ee5", BattleRuntimeState.P4_ITEM_LIST);
                return false;
            }
            case NOT_IN_BATTLE: {
                this.enterWarning(scene, "Trong chi\u1ebfn \u0111\u1ea5u kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", BattleRuntimeState.P4_ITEM_LIST);
                return false;
            }
            case OPEN_TARGET_LIST: {
                this.prepareItemTargetMenu(scene);
                this.enterState(scene, BattleRuntimeState.P16_ITEM_TARGET, "\u0110\u1ea1o c\u1ee5", 6);
                return false;
            }
        }
        throw new IllegalStateException("Unsupported item list outcome " + String.valueOf((Object)itemListResult.outcome));
    }

    private boolean tickItemTarget(VqsvGameRuntime.Scene scene) {
        Object object;
        if (this.countdown()) {
            return false;
        }
        if (scene.keyBack) {
            scene.keyBack = false;
            this.prepareItemMenu(scene);
            this.enterState(scene, BattleRuntimeState.P4_ITEM_LIST, "\u0110\u1ea1o c\u1ee5", 6);
            return false;
        }
        MenuAction menuAction = this.handleMenuInput(scene);
        if (menuAction == MenuAction.BACK) {
            this.prepareItemMenu(scene);
            this.enterState(scene, BattleRuntimeState.P4_ITEM_LIST, "\u0110\u1ea1o c\u1ee5", 6);
            return false;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, "\u0110\u1ea1o c\u1ee5");
            return false;
        }
        boolean bl = scene.battleMenuIds.length > 0;
        BagItemState bagItemState = bl ? scene.session.inventory.bagItems.get(this.selectedItemId) : null;
        int n2 = bagItemState == null ? 0 : bagItemState.count;
        int n3 = -1;
        BattleUnit battleUnit = null;
        int n4 = -1;
        int n5 = -1;
        if (bl && n2 > 0 && (battleUnit = this.itemTargetUnit(scene, n3 = scene.battleMenuIds[Math.max(0, Math.min(scene.battleMenuIndex, scene.battleMenuIds.length - 1))])) != null && (n4 = battleUnit.validateBattleItem(this.selectedItemId)) == -1) {
            object = VqsvBattleTables.instance().item(this.selectedItemId);
            n5 = object == null ? -1 : ((BattleItemRow)object).behavior;
        }
        object = BATTLE_SELECTION_ENGINE.decideItemTarget(new BattleSelectionEngine.ItemTargetInput(bl, n2, battleUnit != null, n4, n5));
        switch (((BattleSelectionEngine.ItemTargetResult)object).outcome) {
            case NO_TARGET: {
                this.enterWarning(scene, "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng c\u00f3, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", BattleRuntimeState.P16_ITEM_TARGET);
                return false;
            }
            case NO_ITEM_COUNT: {
                this.enterWarning(scene, "\u0110\u00e3 kh\u00f4ng c\u00f3 \u0111\u1ea1o n\u00e0y c\u1ee5, th\u1ec9nh mua s\u1eafm", BattleRuntimeState.P4_ITEM_LIST);
                return false;
            }
            case VALIDATION_WARNING: {
                scene.session.story.trace().add("PORTED battle P16 game.b.x item=" + this.selectedItemId + " targetIndex=" + n3 + " validation=" + ((BattleSelectionEngine.ItemTargetResult)object).validationCode + " warning=" + this.itemWarning(((BattleSelectionEngine.ItemTargetResult)object).validationCode));
                this.enterWarning(scene, this.itemWarning(((BattleSelectionEngine.ItemTargetResult)object).validationCode), BattleRuntimeState.P16_ITEM_TARGET);
                return false;
            }
            case APPLY_ITEM: {
                BattleUnit battleUnit2 = battleUnit;
                BattleItemUseResult battleItemUseResult = battleUnit2.applyBattleItem(this.selectedItemId, n -> this.projectBattleHealing(battleUnit2, battleUnit2, n));
                if (battleItemUseResult.hpAfter > battleItemUseResult.hpBefore) {
                    this.traitProjection.afterHealing(battleUnit2, this.traitSlot(battleUnit2), this.turn);
                }
                VqsvSourceOps.sourceRemoveItem(scene, this.selectedItemId, 1);
                this.campaignTelemetry.recordItem(true);
                this.persistItemTarget(scene, n3, battleUnit);
                this.playerActionThisRound = true;
                scene.session.story.trace().add("PORTED battle P16 game.b.w item=" + this.selectedItemId + " behavior=" + n5 + " targetIndex=" + n3 + " hp=" + battleItemUseResult.hpBefore + "->" + battleItemUseResult.hpAfter + " pp=" + battleItemUseResult.ppBefore + "->" + battleItemUseResult.ppAfter + " debuffs=" + battleItemUseResult.debuffsBefore + "->" + battleItemUseResult.debuffsAfter + " state6=" + battleItemUseResult.sourceStateFlag + " remaining=" + VqsvSourceOps.sourceItemCount(scene, this.selectedItemId));
                this.syncRenderState(scene, "Th\u00e0nh c\u00f4ng s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5");
                this.prepareItemTargetMenu(scene, false);
                this.syncRenderState(scene, "Th\u00e0nh c\u00f4ng s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5");
                this.enterWarning(scene, "Th\u00e0nh c\u00f4ng s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5", BattleRuntimeState.P1_DISPATCH);
                return false;
            }
            case NOT_IN_BATTLE: {
                this.enterWarning(scene, "Trong chi\u1ebfn \u0111\u1ea5u kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", BattleRuntimeState.P4_ITEM_LIST);
                return false;
            }
        }
        throw new IllegalStateException("Unsupported item target outcome " + String.valueOf((Object)((BattleSelectionEngine.ItemTargetResult)object).outcome));
    }

    private BattleUnit itemTargetUnit(VqsvGameRuntime.Scene scene, int n) {
        if (n < 0) {
            return null;
        }
        if (n == 0 && this.player != null) {
            return this.player;
        }
        if (n >= scene.session.pets.roster.size()) {
            return null;
        }
        return this.sourcePlayerUnit(scene, scene.session.pets.roster.get(n));
    }

    private void persistItemTarget(VqsvGameRuntime.Scene scene, int n, BattleUnit battleUnit) {
        if (n >= 0 && n < scene.session.pets.roster.size()) {
            BattlePetStateAdapter.persist(scene.session.pets.roster.get(n), battleUnit);
        }
        if (n == 0) {
            this.setPlayer(battleUnit);
        }
    }

    private String itemWarning(int n) {
        switch (n) {
            case 0: {
                return "S\u1ee7ng v\u1eadt n\u00e0y \u0111\u00e3 t\u1eed vong, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng";
            }
            case 1: {
                return "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng c\u00f3, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng";
            }
            case 2: {
                return "M\u00e1u \u0111\u1ea7y, kh\u00f4ng c\u1ea7n s\u1eed d\u1ee5ng";
            }
            case 3: {
                return "K\u1ef9 n\u0103ng gi\u00e1 tr\u1ecb \u0111\u00e3 \u0111\u1ea7y, kh\u00f4ng c\u1ea7n s\u1eed d\u1ee5ng";
            }
            case 4: {
                return "Tr\u00ean ng\u01b0\u1eddi \u0111\u1ec1u b\u1ecb l\u1ee3i hi\u1ec7u qu\u1ea3";
            }
            case 5: {
                return "Trong h\u01b0ng ph\u1ea5n, kh\u00f4ng th\u1ec3 d\u00f9ng";
            }
            case 7: {
                return "M\u00e1u v\u00e0 k\u1ef9 n\u0103ng \u0111\u1ec1u \u0111\u00e3 \u0111\u1ea7y, kh\u00f4ng c\u1ea7n s\u1eed d\u1ee5ng";
            }
            case 8: {
                return "S\u1ee7ng v\u1eadt \u0111\u00e3 ch\u1ebft, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng";
            }
        }
        return "Trong chi\u1ebfn \u0111\u1ea5u kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng";
    }

    private boolean tickPetSwitch(VqsvGameRuntime.Scene scene) {
        BattleAiActorKey battleAiActorKey;
        boolean bl;
        if (this.countdown()) {
            return false;
        }
        if (scene.keyBack) {
            scene.keyBack = false;
            if (this.forcedPetSwitch) {
                this.tracePetLifecycle(scene, "1V1_FORCE_SWITCH_KEY_BACK_BLOCKED", -1);
                this.syncRenderState(scene, "S\u1ee7ng v\u1eadt");
                return false;
            }
            this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            return false;
        }
        MenuAction menuAction = this.handleMenuInput(scene);
        if (menuAction == MenuAction.BACK) {
            if (this.forcedPetSwitch) {
                this.tracePetLifecycle(scene, "1V1_FORCE_SWITCH_UI_BACK_BLOCKED", -1);
                this.syncRenderState(scene, "S\u1ee7ng v\u1eadt");
                return false;
            }
            this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            return false;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, "S\u1ee7ng v\u1eadt");
            return false;
        }
        boolean bl2 = bl = scene.battleMenuIds.length > 0;
        if (bl) {
            this.selectedPetIndex = scene.battleMenuIds[scene.battleMenuIndex];
        }
        this.tracePetLifecycle(scene, "1V1_SWITCH_CONFIRM_ATTEMPT", this.selectedPetIndex);
        boolean bl3 = bl && this.selectedPetIndex >= 0 && this.selectedPetIndex < scene.session.pets.roster.size();
        boolean bl4 = bl3 && this.sourcePetAlive(scene, scene.session.pets.roster.get(this.selectedPetIndex));
        boolean bl5 = bl4 && scene.session.pets.roster.get(this.selectedPetIndex).sourceK();
        BattleSelectionEngine.PetSwitchResult petSwitchResult = BATTLE_SELECTION_ENGINE.decidePetSwitch(new BattleSelectionEngine.PetSwitchInput(bl, bl3, bl4, bl5));
        switch (petSwitchResult.outcome) {
            case NO_SWITCH_PET: {
                this.enterWarning(scene, "Kh\u00f4ng c\u00f3 s\u1ee7ng v\u1eadt c\u00f3 th\u1ec3 thay \u0111\u1ed5i", BattleRuntimeState.P5_PET_SWITCH);
                return false;
            }
            case PET_CANNOT_BATTLE: {
                scene.session.story.trace().add("PORTED battle P5 game.d.a(slot) validation=0 dead selectedIndex=" + this.selectedPetIndex + " forced=" + this.forcedPetSwitch);
                this.enterWarning(scene, "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng th\u1ec3 tham chi\u1ebfn", BattleRuntimeState.P5_PET_SWITCH);
                return false;
            }
            case PET_ALREADY_ACTIVE: {
                scene.session.story.trace().add("PORTED battle P5 game.d.a(slot) validation=1 already-active selectedIndex=" + this.selectedPetIndex + " sourceK=true");
                this.enterWarning(scene, "S\u1ee7ng v\u1eadt n\u00e0y \u0111\u00e3 \u0111\u1eb7t \u1edf v\u1ecb tr\u00ed chi\u1ebfn \u0111\u1ea5u", BattleRuntimeState.P5_PET_SWITCH);
                return false;
            }
            case APPLY_SWITCH: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported pet switch outcome " + String.valueOf((Object)petSwitchResult.outcome));
            }
        }
        int n = this.clearEnemyBuff11ForPlayerSwitch();
        BattleAiActorKey battleAiActorKey2 = battleAiActorKey = this.aiV2Memory == null ? null : this.aiV2PlayerActorKey(scene);
        if (!scene.session.pets.roster.isEmpty() && this.player != null) {
            BattlePetStateAdapter.persist(scene.session.pets.roster.get(0), this.player);
        }
        BattleUnit battleUnit = this.player;
        PetState petState = scene.session.pets.roster.remove(this.selectedPetIndex);
        scene.session.pets.roster.add(0, petState);
        this.resetSourcePetOrder(scene);
        this.setActiveSourcePetFlags(scene, 0);
        this.setPlayer(this.sourcePlayerUnit(scene, scene.session.pets.roster.get(0)));
        this.tracePetLifecycle(scene, "1V1_SWITCH_COMMIT", 0);
        if (this.aiV2Memory != null) {
            this.aiV2Memory.observeSwitch(Math.max(1, this.turn), battleAiActorKey, this.aiV2PlayerActorKey(scene));
        }
        this.pruneSourceExpVectors(scene, "P5 switch");
        this.addSourceExpParticipant(scene, petState, "P5 game.d.a(slot) switched-in pet");
        this.playerActionThisRound = true;
        boolean bl6 = this.forcedPetSwitch;
        this.forcedPetSwitch = false;
        this.campaignTelemetry.recordSwitch(true, bl6);
        this.traitProjection.onSwitch(battleUnit, this.player, 1, this.turn, 0, bl6);
        scene.session.story.trace().add("PORTED/PARTIAL battle P5 game.d.a(slot) validation=-1 selectedIndex=" + this.selectedPetIndex + " newPlayer=" + this.playerRender.name + " forced=" + bl6 + " sourcePath=reorder f[slot]->f[0], mark active K/J then game.d.a(byte 15) clearedEnemyBuff11=" + n + " sourcePetOrder=" + Arrays.toString(this.sourcePetOrder));
        this.enterPlayerSwitchTransition(scene, bl6);
        return false;
    }

    private void resetSourcePetOrder(VqsvGameRuntime.Scene scene) {
        this.sourcePetOrder = new int[Math.min(6, scene.session.pets.roster.size())];
        for (int i = 0; i < this.sourcePetOrder.length; ++i) {
            this.sourcePetOrder[i] = i;
        }
    }

    private void ensureSourcePetOrder(VqsvGameRuntime.Scene scene) {
        if (this.sourcePetOrder.length != Math.min(6, scene.session.pets.roster.size())) {
            this.resetSourcePetOrder(scene);
        }
    }

    private void setActiveSourcePetFlags(VqsvGameRuntime.Scene scene, int n) {
        for (int i = 0; i < scene.session.pets.roster.size(); ++i) {
            PetState petState = scene.session.pets.roster.get(i);
            petState.sourceD(i == n);
            petState.sourceTurnUsed = false;
            petState.sourceF = 0;
        }
        if (n >= 0 && n < scene.session.pets.roster.size()) {
            scene.session.pets.roster.get((int)n).sourceTurnUsed = true;
        }
    }

    private int clearEnemyBuff11ForPlayerSwitch() {
        return this.clearBuff11ReferencesToUnit(this.player);
    }

    private BattleUnit sourcePlayerUnit(VqsvGameRuntime.Scene scene, PetState petState) {
        BattleUnit battleUnit = this.playerRosterUnits.get(petState);
        if (battleUnit == null) {
            battleUnit = PetBattleAdapter.toBattleUnit(petState, (byte)0, scene.session.progression.badges);
            this.playerRosterUnits.put(petState, battleUnit);
        }
        return battleUnit;
    }

    private void tracePetLifecycle(VqsvGameRuntime.Scene scene, String string, int n) {
        PetState petState = scene.session.pets.roster.isEmpty() ? null : scene.session.pets.roster.get(0);
        PetState petState2 = n >= 0 && n < scene.session.pets.roster.size() ? scene.session.pets.roster.get(n) : null;
        BattlePetLifecycleTrace.emit(scene.session.story.trace(), string, this.state.label, this.turn, this.forcedPetSwitch, n, petState, petState2, this.player, this.playerRender, scene.session.pets.roster);
    }

    private boolean sourcePetAlive(VqsvGameRuntime.Scene scene, PetState petState) {
        return petState != null && this.sourcePlayerUnit(scene, petState).alive();
    }

    private void applySourceBadgeRoundGrowth(VqsvGameRuntime.Scene scene) {
        if (this.player == null || !this.player.advanceSourceBadgeRoundGrowth()) {
            return;
        }
        this.setPlayer(this.player);
        scene.session.story.trace().add("PORTED battle badge[5][0/1] round growth percent=" + this.player.sourceBadgeRoundGrowthCurrent() + " attack=" + this.player.currentStats[2] + " defense=" + this.player.currentStats[3] + " speed=" + this.player.currentStats[4]);
    }

    private void enterPlayerSwitchTransition(VqsvGameRuntime.Scene scene, boolean bl) {
        this.playerSwitchWasForced = bl;
        this.playerSwitchTicks = 0;
        this.playerSwitchCposRow = VqsvBattleAnimationTables.instance().cposRow(this.playerSwitchCposGroup(), this.playerSwitchCposRow());
        this.p7KoBaseHiddenPlayerSide = false;
        this.targetUnits = new BattleUnit[0];
        this.targetSlots = new int[0];
        this.selectedTarget = null;
        this.syncRenderState(scene, "\u0110\u00e3 thay \u0111\u1ed5i s\u1ee7ng v\u1eadt: " + this.playerRender.name);
        scene.session.story.trace().add("PORTED/PARTIAL battle P15 player switch transition from game.h.X valid P5 forced=" + this.playerSwitchWasForced + " active=" + this.playerRender.name + " hp=" + this.player.hp() + "/" + this.playerRender.maxHp + " cposGroup=" + this.playerSwitchCposGroup() + " cposRow=" + this.playerSwitchCposRow() + " cposFrames=" + this.playerSwitchCposRow.length / 4);
        this.enterState(scene, BattleRuntimeState.P15_PLAYER_SWITCH, scene.battleLog, 6);
        this.applyPlayerSwitchCposOffset(scene);
    }

    private boolean tickPlayerSwitchTransition(VqsvGameRuntime.Scene scene) {
        if (this.countdown()) {
            this.applyPlayerSwitchCposOffset(scene);
            return false;
        }
        ++this.playerSwitchTicks;
        this.syncRenderState(scene, scene.battleLog);
        this.applyPlayerSwitchCposOffset(scene);
        if (this.playerSwitchTicks < this.playerSwitchCposFrameCount()) {
            return false;
        }
        scene.session.story.trace().add("PORTED/PARTIAL battle P15 player switch transition complete forced=" + this.playerSwitchWasForced + " next=P1");
        this.enterState(scene, BattleRuntimeState.P1_DISPATCH, scene.battleLog, 6);
        return false;
    }

    private void applyPlayerSwitchCposOffset(VqsvGameRuntime.Scene scene) {
        int n = this.playerSwitchCposFrameCount();
        if (n <= 0) {
            scene.battleP7PlayerOffsetX = 0;
            scene.battleP7PlayerOffsetY = 0;
            return;
        }
        int n2 = Math.max(0, Math.min(n - 1, this.playerSwitchTicks));
        int n3 = n - 1 << 2;
        int n4 = n2 << 2;
        scene.battleP7PlayerOffsetX = this.playerSwitchCposRow[n4] - this.playerSwitchCposRow[n3];
        scene.battleP7PlayerOffsetY = this.playerSwitchCposRow[n4 + 1] - this.playerSwitchCposRow[n3 + 1];
    }

    private int playerSwitchCposFrameCount() {
        return this.playerSwitchCposRow.length / 4;
    }

    private int playerSwitchCposGroup() {
        return this.sourceCposGroup();
    }

    private int sourceCposGroup() {
        int n;
        int n2 = this.battleMode.length > 0 ? this.battleMode[0] : 0;
        int n3 = n = this.battleMode.length > 1 ? this.battleMode[1] : 0;
        return n2 == 0 ? (n == 1 ? 2 : 0) : 1;
    }

    private int playerSwitchCposRow() {
        return this.playerSwitchCposGroup() == 1 ? 2 : 1;
    }

    private void prepareEnemyReplacement(VqsvGameRuntime.Scene scene, int n) {
        this.prepareEnemyReplacement(scene, n, true, false);
    }

    private void prepareEnemyReplacement(VqsvGameRuntime.Scene scene, int n, boolean bl, boolean bl2) {
        this.pendingEnemyReplacementIndex = n;
        int n2 = this.activeEnemyIndex;
        BattleUnit battleUnit = this.enemy;
        this.activeEnemyIndex = this.pendingEnemyReplacementIndex;
        this.pendingEnemyReplacementIndex = -1;
        this.selectActiveEnemy(this.activeEnemyIndex);
        this.campaignTelemetry.recordSwitch(false, bl);
        if (this.aiV2Memory != null) {
            this.aiV2Memory.observeSwitch(Math.max(1, this.turn), battleUnit == null ? null : BattleAiActorKey.npcMember(n2 + 1), BattleAiActorKey.npcMember(this.activeEnemyIndex + 1));
        }
        this.traitProjection.onSwitch(battleUnit, this.enemy, 0, this.turn, 0, bl);
        this.enemyDisplayHp = this.enemy.hp();
        this.p7KoBaseHiddenEnemySide = false;
        this.enemyActionThisRound = bl2;
        this.enemyReplacementTactical = bl2 && !bl;
        this.enemyActiveQueueProcessedThisRound = false;
        this.targetUnits = new BattleUnit[0];
        this.targetSlots = new int[0];
        this.selectedTarget = null;
        this.enemyReplacementTicks = 0;
        this.enemyReplacementFrameTicks = 0;
        this.enemyReplacementCposRow = VqsvBattleAnimationTables.instance().cposRow(this.sourceCposGroup(), 0);
        scene.session.story.trace().add("PORTED/PARTIAL battle P15 source game.d.a(byte) replacement pending oldIndex=" + n2 + " nextIndex=" + this.activeEnemyIndex + " sourceEntrySwapped=true oldIndex=" + n2 + " activeIndex=" + this.activeEnemyIndex + " next=" + this.enemyRender.name + " tactical=" + this.enemyReplacementTactical + " consumesTurn=" + bl2 + " cposGroup=" + this.sourceCposGroup() + " cposRow=0 cposFrames=" + this.enemyReplacementFrameCount());
        this.enterState(scene, BattleRuntimeState.P15_ENEMY_REPLACEMENT, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 0);
        this.applyEnemyReplacementCposOffset(scene);
    }

    private boolean tickEnemyReplacement(VqsvGameRuntime.Scene scene) {
        if (this.countdown()) {
            this.applyEnemyReplacementCposOffset(scene);
            return false;
        }
        if (this.enemy == null) {
            this.clearEnemyReplacementCposOffset(scene);
            this.enterState(scene, BattleRuntimeState.P8_WIN, this.battleWinLog(), 6);
            return false;
        }
        this.syncRenderState(scene, scene.battleLog);
        this.applyEnemyReplacementCposOffset(scene);
        ++this.enemyReplacementFrameTicks;
        if (this.enemyReplacementFrameTicks <= 1) {
            return false;
        }
        this.enemyReplacementFrameTicks = 0;
        ++this.enemyReplacementTicks;
        if (this.enemyReplacementTicks < this.enemyReplacementFrameCount()) {
            return false;
        }
        this.clearEnemyReplacementCposOffset(scene);
        scene.session.story.trace().add("PORTED/PARTIAL battle P15 source case15 swap enemy activeIndex=" + this.activeEnemyIndex + " enemy=" + this.enemyRender.name + " hp=" + this.enemy.hp() + "/" + this.enemyRender.maxHp + " cposFrames=" + this.enemyReplacementFrameCount() + " tactical=" + this.enemyReplacementTactical + " next=P1");
        this.enemyReplacementTactical = false;
        this.enterState(scene, BattleRuntimeState.P1_DISPATCH, scene.battleLog, 6);
        return false;
    }

    private void applyEnemyReplacementCposOffset(VqsvGameRuntime.Scene scene) {
        int n = this.enemyReplacementFrameCount();
        if (n <= 0) {
            scene.battleP7EnemyOffsetX = 0;
            scene.battleP7EnemyOffsetY = 0;
            return;
        }
        int n2 = Math.max(0, Math.min(n - 1, this.enemyReplacementTicks));
        int n3 = n2 << 2;
        int n4 = n - 1 << 2;
        scene.battleP7EnemyOffsetX = this.enemyReplacementCposRow[n3] - this.enemyReplacementCposRow[n4];
        scene.battleP7EnemyOffsetY = this.enemyReplacementCposRow[n3 + 1] - this.enemyReplacementCposRow[n4 + 1];
    }

    private void clearEnemyReplacementCposOffset(VqsvGameRuntime.Scene scene) {
        scene.battleP7EnemyOffsetX = 0;
        scene.battleP7EnemyOffsetY = 0;
    }

    private int enemyReplacementFrameCount() {
        return this.enemyReplacementCposRow.length / 4;
    }

    private boolean tickShop(VqsvGameRuntime.Scene scene) {
        if (this.countdown()) {
            return false;
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_CONFIRM) {
            return this.tickShopConfirm(scene);
        }
        MenuAction menuAction = this.handleMenuInput(scene);
        if (menuAction == MenuAction.BACK) {
            this.enterCommandState(scene, "B\u1eaft \u0111\u1ea7u tr\u1eadn", 6);
            return false;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
            return false;
        }
        boolean bl = scene.battleMenuIds.length > 0;
        int n = bl ? scene.battleMenuIds[scene.battleMenuIndex] : -1;
        BattleItemRow battleItemRow = bl ? VqsvBattleTables.instance().item(n) : null;
        int n2 = battleItemRow == null ? 0 : VqsvBattleRuntime.shopMaxQuantity(scene, n);
        BattleSelectionEngine.ShopSelectionResult shopSelectionResult = BATTLE_SELECTION_ENGINE.decideShopSelection(new BattleSelectionEngine.ShopSelectionInput(bl, battleItemRow != null, n2));
        switch (shopSelectionResult.outcome) {
            case NO_SHOP_ITEMS: {
                this.enterWarning(scene, "Kh\u00f4ng c\u00f3 \u0111\u1ea1o c\u1ee5 b\u00e1n", BattleRuntimeState.P11_SHOP);
                return false;
            }
            case SHOP_ITEM_FULL: {
                scene.session.story.trace().add("PORTED/PARTIAL battle P11 shop full item=" + n + " stockKind=" + VqsvBattleRuntime.battleShopStockKind(battleItemRow) + " count=" + VqsvBattleRuntime.battleShopStockCount(scene, n));
                this.enterWarning(scene, "\u0110\u1ea1o c\u1ee5 n\u00e0y \u0111\u00e3 \u0111\u1ee7", BattleRuntimeState.P11_SHOP);
                return false;
            }
            case OPEN_CONFIRM: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported shop selection outcome " + String.valueOf((Object)shopSelectionResult.outcome));
            }
        }
        scene.battleShopConfirmItemId = n;
        scene.battleShopConfirmQuantity = 1;
        this.syncShopConfirmState(scene);
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.SHOP_CONFIRM;
        scene.session.runtime.battleUiModeStartTick = scene.battleAnimationTick;
        scene.session.story.trace().add("PORTED/PARTIAL battle P11 game.h.a(byte4,0) open msgyn.ui item=" + n + " qty=1 total=" + scene.battleShopConfirmTotal + " currency=" + battleItemRow.currencyOrType);
        this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
        return false;
    }

    private boolean tickShopConfirm(VqsvGameRuntime.Scene scene) {
        int n = scene.battleShopConfirmItemId;
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        if (battleItemRow == null || !VqsvBattleRuntime.battleShopOfferAllowed(n)) {
            scene.session.story.trace().add("UNIFIED-DESIGN battle shop rejected hidden offer item=" + n);
            this.prepareShopMenu(scene);
            this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
            return false;
        }
        int n2 = VqsvBattleRuntime.shopMaxQuantity(scene, n);
        if (VqsvBattleRuntime.shopConfirmClickedQuantityLeft(scene)) {
            scene.key0 = false;
            scene.keyLeft = true;
            VqsvBattleRuntime.clearBattlePointerClick(scene);
        } else if (VqsvBattleRuntime.shopConfirmClickedQuantityRight(scene)) {
            scene.key0 = false;
            scene.keyRight = true;
            VqsvBattleRuntime.clearBattlePointerClick(scene);
        }
        if (scene.keyLeft) {
            scene.keyLeft = false;
            --scene.battleShopConfirmQuantity;
            if (scene.battleShopConfirmQuantity <= 0) {
                scene.battleShopConfirmQuantity = Math.max(1, n2);
            }
            this.syncShopConfirmState(scene);
            scene.session.story.trace().add("PORTED/PARTIAL battle P11 msgyn.ui key=16400 qty=" + scene.battleShopConfirmQuantity + " total=" + scene.battleShopConfirmTotal);
            this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
            return false;
        }
        if (scene.keyRight) {
            scene.keyRight = false;
            ++scene.battleShopConfirmQuantity;
            if (scene.battleShopConfirmQuantity > Math.max(1, n2)) {
                scene.battleShopConfirmQuantity = 1;
            }
            this.syncShopConfirmState(scene);
            scene.session.story.trace().add("PORTED/PARTIAL battle P11 msgyn.ui key=32832 qty=" + scene.battleShopConfirmQuantity + " total=" + scene.battleShopConfirmTotal);
            this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
            return false;
        }
        boolean bl = VqsvBattleRuntime.battlePointerClickPending(scene);
        boolean bl2 = VqsvBattleRuntime.shopConfirmClickedNo(scene);
        boolean bl3 = VqsvBattleRuntime.shopConfirmClickedYes(scene);
        if (scene.keyBack || bl2) {
            scene.keyBack = false;
            scene.battleClickX = -1;
            scene.battleClickY = -1;
            scene.battleShopConfirmItemId = -1;
            scene.battleShopConfirmQuantity = 1;
            this.prepareShopMenu(scene);
            scene.session.story.trace().add("PORTED/PARTIAL battle P11 close msgyn.ui f=1->0 return shopbuy.ui");
            this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
            return false;
        }
        if (bl && !bl3) {
            scene.key0 = false;
            scene.battleClickX = -1;
            scene.battleClickY = -1;
            this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
            return false;
        }
        if (!scene.key0 && !bl3) {
            this.syncRenderState(scene, "Th\u01b0\u01a1ng \u0111i\u1ebfm");
            return false;
        }
        scene.key0 = false;
        scene.battleClickX = -1;
        scene.battleClickY = -1;
        int n3 = Math.max(1, Math.min(scene.battleShopConfirmQuantity, Math.max(1, n2)));
        int n4 = VqsvBattleRuntime.shopBattleConfirmTotal(n, n3);
        BattleSelectionEngine.ShopPurchaseResult shopPurchaseResult = BATTLE_SELECTION_ENGINE.decideShopPurchase(new BattleSelectionEngine.ShopPurchaseInput(VqsvBattleRuntime.shopCanPay(scene, battleItemRow.currencyOrType, n4)));
        switch (shopPurchaseResult.outcome) {
            case NOT_ENOUGH_CURRENCY: {
                scene.session.story.trace().add("PORTED/PARTIAL battle P11 shop not-enough item=" + n + " qty=" + n3 + " total=" + n4 + " currency=" + battleItemRow.currencyOrType + " money(q.E)=" + scene.session.inventory.currency.money + " badges(q.G)=" + scene.session.inventory.currency.badges);
                this.enterWarning(scene, battleItemRow.currencyOrType == 0 ? "Kim ti\u1ec1n kh\u00f4ng \u0111\u1ee7" : "S\u1ed1 l\u01b0\u1ee3ng Huy ch\u01b0\u01a1ng ch\u01b0a \u0111\u1ee7", BattleRuntimeState.P11_SHOP);
                return false;
            }
            case BUY: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported shop purchase outcome " + String.valueOf((Object)shopPurchaseResult.outcome));
            }
        }
        VqsvSourceOps.sourcePay(scene, battleItemRow.currencyOrType, n4);
        VqsvBattleRuntime.addBattleShopStock(scene, n, n3);
        scene.session.story.trace().add("PORTED/PARTIAL battle P11 shop buy msgyn.ui item=" + n + " qty=" + n3 + " total=" + n4 + " currency=" + battleItemRow.currencyOrType + " money(q.E)=" + scene.session.inventory.currency.money + " badges(q.G)=" + scene.session.inventory.currency.badges + " stockKind=" + VqsvBattleRuntime.battleShopStockKind(battleItemRow) + " count=" + VqsvBattleRuntime.battleShopStockCount(scene, n));
        scene.battleShopConfirmItemId = -1;
        scene.battleShopConfirmQuantity = 1;
        this.enterWarning(scene, "\u0110\u00e3 th\u00e0nh c\u00f4ng mua s\u1eafm #2" + this.itemName(n) + " * " + n3, BattleRuntimeState.P11_SHOP);
        return false;
    }

    private static boolean shopConfirmClickedYes(VqsvGameRuntime.Scene scene) {
        return VqsvShopUiLayout.confirmYesHit(scene.battleClickX, scene.battleClickY);
    }

    private static boolean shopConfirmClickedNo(VqsvGameRuntime.Scene scene) {
        return VqsvShopUiLayout.confirmNoHit(scene.battleClickX, scene.battleClickY);
    }

    private static boolean shopConfirmClickedQuantityLeft(VqsvGameRuntime.Scene scene) {
        return VqsvShopUiLayout.quantityLeftHit(scene.battleClickX, scene.battleClickY);
    }

    private static boolean shopConfirmClickedQuantityRight(VqsvGameRuntime.Scene scene) {
        return VqsvShopUiLayout.quantityRightHit(scene.battleClickX, scene.battleClickY);
    }

    private static boolean shopConfirmOptionHit(VqsvGameRuntime.Scene scene, int n, int n2, int n3) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgyn.ui");
        int n4 = vqsvUiLayout.x(5, 77);
        int n5 = Math.min(vqsvUiLayout.y(n, n3), vqsvUiLayout.y(n2, n3));
        int n6 = vqsvUiLayout.x(n2, 128) + vqsvUiLayout.w(n2, 23);
        int n7 = Math.max(vqsvUiLayout.y(n, n3) + vqsvUiLayout.h(n, 10), vqsvUiLayout.y(n2, n3) + vqsvUiLayout.h(n2, 10));
        return VqsvBattleRuntime.shopConfirmHit(scene, n4 - 4, n5 - 4, n6 + 4, n7 + 4);
    }

    private static boolean shopConfirmWidgetHit(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4, int n5, int n6) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgyn.ui");
        int n7 = vqsvUiLayout.x(n, n2);
        int n8 = vqsvUiLayout.y(n, n3);
        int n9 = n7 + vqsvUiLayout.w(n, n4);
        int n10 = n8 + vqsvUiLayout.h(n, n5);
        return VqsvBattleRuntime.shopConfirmHit(scene, n7 - n6, n8 - n6, n9 + n6, n10 + n6);
    }

    private static boolean shopConfirmHit(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        return scene.battleClickX >= n && scene.battleClickX < n3 && scene.battleClickY >= n2 && scene.battleClickY < n4;
    }

    private static boolean battlePointerClickPending(VqsvGameRuntime.Scene scene) {
        return scene.battleClickX >= 0 && scene.battleClickY >= 0;
    }

    private static void clearBattlePointerClick(VqsvGameRuntime.Scene scene) {
        scene.battleClickX = -1;
        scene.battleClickY = -1;
    }

    private static boolean battleListBackHit(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_BUY) {
            return VqsvShopUiLayout.backHit(n, n2);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE) {
            return VqsvPetStateUiLayout.backHit(n, n2);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE && VqsvBattleRuntime.catchBattleChoiceHitLayout(scene)) {
            return VqsvCatchBallUiLayout.backHit(n, n2);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE && VqsvBattleRuntime.modernBattleChoiceHitLayout(scene)) {
            return VqsvBattleItemUiLayout.backHit(n, n2);
        }
        return n >= 144 && n <= 198 && n2 >= 232 && n2 <= 255;
    }

    private static boolean battleListActionHit(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.SHOP_BUY) {
            return VqsvShopUiLayout.actionHit(n, n2);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.PET_STATE) {
            return VqsvPetStateUiLayout.actionHit(n, n2);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE && VqsvBattleRuntime.catchBattleChoiceHitLayout(scene)) {
            return VqsvCatchBallUiLayout.actionHit(n, n2);
        }
        if (scene.session.runtime.battleUiMode == VqsvBattleUiMode.CHOICE && VqsvBattleRuntime.modernBattleChoiceHitLayout(scene)) {
            return VqsvBattleItemUiLayout.actionHit(n, n2);
        }
        return n >= 42 && n <= 104 && n2 >= 232 && n2 <= 267;
    }

    private static boolean modernBattleChoiceHitLayout(VqsvGameRuntime.Scene scene) {
        if (scene.battleChoiceUi == null) {
            return false;
        }
        String string = TextBox.decodeMojibake(scene.battleChoiceUi.title);
        return "\u0110\u1ea1o c\u1ee5".equals(string);
    }

    private static boolean catchBattleChoiceHitLayout(VqsvGameRuntime.Scene scene) {
        return scene.battleChoiceUi != null && "Pokemon ball".equals(TextBox.decodeMojibake(scene.battleChoiceUi.title));
    }

    private void syncShopConfirmState(VqsvGameRuntime.Scene scene) {
        int n = scene.battleShopConfirmItemId;
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        int n2 = VqsvBattleRuntime.shopMaxQuantity(scene, n);
        scene.battleShopConfirmQuantity = Math.max(1, Math.min(scene.battleShopConfirmQuantity, Math.max(1, n2)));
        scene.battleShopConfirmTotal = VqsvBattleRuntime.shopBattleConfirmTotal(n, scene.battleShopConfirmQuantity);
        scene.battleShopConfirmCurrency = battleItemRow == null ? 0 : battleItemRow.currencyOrType;
        scene.battleShopConfirmRenderState = new VqsvBattleShopConfirmRenderState(scene.battleShopConfirmItemId, scene.battleShopConfirmQuantity, scene.battleShopConfirmTotal, scene.battleShopConfirmCurrency);
    }

    private static int shopMaxQuantity(VqsvGameRuntime.Scene scene, int n) {
        if (!VqsvBattleRuntime.battleShopOfferAllowed(n)) {
            return 0;
        }
        return Math.max(0, 99 - VqsvBattleRuntime.battleShopStockCount(scene, n));
    }

    private static boolean battleShopOfferAllowed(int n) {
        return n != 0;
    }

    private static void addBattleShopStock(VqsvGameRuntime.Scene scene, int n, int n2) {
        VqsvSourceOps.sourceAddItem(scene, n, n2);
    }

    private static int battleShopStockCount(VqsvGameRuntime.Scene scene, int n) {
        return VqsvSourceOps.sourceItemCount(scene, n);
    }

    private static int battleShopInventoryItemId(int n) {
        return n;
    }

    private static String battleShopStockKind(BattleItemRow battleItemRow) {
        return "BAG_ITEM";
    }

    private static boolean battleShopItemTableMaterial(BattleItemRow battleItemRow) {
        return false;
    }

    private static int shopBattleConfirmTotal(int n, int n2) {
        return VqsvBattleRuntime.sourceBattleShopConfirmTotal(n, n2);
    }

    private static int sourceBattleShopDisplayPrice(int n, BattleItemRow battleItemRow) {
        if (battleItemRow == null) {
            return 0;
        }
        return n == 0 ? battleItemRow.priceOrValue : battleItemRow.priceOrValue << 1;
    }

    private static int sourceBattleShopConfirmTotal(int n, int n2) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        return battleItemRow == null ? 0 : n2 * battleItemRow.priceOrValue << 1;
    }

    private static boolean shopCanPay(VqsvGameRuntime.Scene scene, int n, int n2) {
        return VqsvSourceOps.sourceCanPay(scene, n, n2);
    }

    private BattleUnit sourceBattleUnitBySlot(int n) {
        if (n == 0) {
            return this.enemy;
        }
        if (n == 1) {
            return this.player;
        }
        if (this.enemyParty != null && n >= 0 && n < this.enemyParty.length) {
            return this.enemyParty[n];
        }
        return null;
    }

    private boolean tickRun(VqsvGameRuntime.Scene scene) {
        if (this.countdown()) {
            return false;
        }
        boolean bl = !this.escapeAllowed || this.battleMode.length > 1 && this.battleMode[1] > 0;
        boolean bl2 = false;
        if (bl && this.rainbowCharms != null && this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.ESCAPE_RETRY) && !this.captureForbidden() && !this.isBunnyCaptureBattle() && this.captureSuccessResultIndex < 0 && this.playerDefeatResolution == BattleRequest.RuntimeProfile.PlayerDefeatResolution.NORMAL_WORLD_RECOVERY) {
            int n = SOURCE_RANDOM.a("battle.rainbowCharm.escapeRetry", 100, scene.session.story.trace());
            bl2 = this.rainbowCharms.guaranteesWildEscape(n);
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM guaranteed_escape restrictedWild=true passed=" + bl2);
        }
        BattleFlowEngine.RunResult runResult = BATTLE_FLOW_ENGINE.decideRun(new BattleFlowEngine.RunInput(bl && !bl2));
        switch (runResult.outcome) {
            case WARN_RUN_NOT_ALLOWED: {
                this.enterWarning(scene, "Tr\u1eadn chi\u1ebfn n\u00e0y kh\u00f4ng th\u1ec3 tr\u1ed1n ch\u1ea1y", BattleRuntimeState.P20_COMMAND);
                return false;
            }
            case RUN_SUCCESS: {
                if (this.rainbowCharms != null && this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.ESCAPE_RETRY) && !bl2) {
                    int n = SOURCE_RANDOM.a("battle.rainbowCharm.escapeRetry", 100, scene.session.story.trace());
                    scene.session.story.trace().add("UNIFIED RAINBOW-CHARM guaranteed_escape sourceRunAlreadySucceeded=true retryUnused=true tierRollWouldPass=" + this.rainbowCharms.guaranteesWildEscape(n));
                }
                scene.battleResultIndex = -1;
                scene.battleBranchTarget = -1;
                this.persistActivePlayerPet(scene, "P10 run success");
                scene.session.story.trace().add("PORTED battle P10 source-parity run success");
                this.enterState(scene, BattleRuntimeState.EXIT_FADE, "Ch\u1ea1y tr\u1ed1n", 12);
                return false;
            }
        }
        throw new IllegalStateException("Unsupported battle run outcome " + String.valueOf((Object)runResult.outcome));
    }

    private boolean tickWarning(VqsvGameRuntime.Scene scene) {
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
        if (this.countdown()) {
            if (scene.key0) {
                scene.key0 = false;
                scene.battleClickX = -1;
                scene.battleClickY = -1;
            }
            return false;
        }
        if (!scene.key0) {
            return false;
        }
        scene.key0 = false;
        scene.battleClickX = -1;
        scene.battleClickY = -1;
        if (scene.text != null && scene.text.sourceUiKind == 3) {
            scene.text = null;
        }
        BattleFlowEngine.WarningResumeResult warningResumeResult = BATTLE_FLOW_ENGINE.decideWarningResume(new BattleFlowEngine.WarningResumeInput(this.warningReturnState.sourceId));
        switch (warningResumeResult.outcome) {
            case RETURN_COMMAND: {
                this.enterCommandState(scene, this.warningReturnLog, 6);
                break;
            }
            case RETURN_TARGET_SELECT: {
                this.enterState(scene, BattleRuntimeState.P6_TARGET_SELECT, this.warningReturnLog, 6);
                break;
            }
            case RETURN_CATCH_LIST: {
                this.prepareCatchMenu(scene);
                this.enterState(scene, BattleRuntimeState.P21_CATCH_LIST, "B\u1eaft \u0111\u01b0\u1ee3c", 6);
                break;
            }
            case RETURN_SKILL_LIST: {
                this.prepareSkillMenu(scene);
                this.enterState(scene, BattleRuntimeState.P3_SKILL_LIST, "Chi\u1ebfn \u0111\u1ea5u", 6);
                break;
            }
            case RETURN_ITEM_LIST: {
                this.prepareItemMenu(scene);
                this.enterState(scene, BattleRuntimeState.P4_ITEM_LIST, "\u0110\u1ea1o c\u1ee5", 6);
                break;
            }
            case RETURN_ITEM_TARGET: {
                this.prepareItemTargetMenu(scene, false);
                this.enterState(scene, BattleRuntimeState.P16_ITEM_TARGET, "\u0110\u1ea1o c\u1ee5", 6);
                break;
            }
            case RETURN_PET_SWITCH: {
                this.preparePetMenu(scene, false);
                this.enterState(scene, BattleRuntimeState.P5_PET_SWITCH, "S\u1ee7ng v\u1eadt", 6);
                break;
            }
            case RETURN_SHOP: {
                this.prepareShopMenu(scene);
                this.enterState(scene, BattleRuntimeState.P11_SHOP, "Th\u01b0\u01a1ng \u0111i\u1ebfm", 6);
                break;
            }
            case RETURN_DISPATCH: {
                this.enterState(scene, BattleRuntimeState.P1_DISPATCH, this.warningReturnLog, 6);
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported battle warning resume outcome " + String.valueOf((Object)warningResumeResult.outcome));
            }
        }
        return false;
    }

    private boolean tickSelectExecute(VqsvGameRuntime.Scene scene) {
        BattleUnit battleUnit;
        if (this.countdown()) {
            return false;
        }
        BattleUnit battleUnit2 = battleUnit = this.currentActorPlayer ? this.player : this.enemy;
        if (this.selectedSkillFor(battleUnit) < 0) {
            if (this.currentActorPlayer) {
                this.playerActionThisRound = true;
            } else {
                this.enemyActionThisRound = true;
            }
            scene.session.story.trace().add("CVST-C2A tier-lock no legal Skill side=" + (this.currentActorPlayer ? "player" : "enemy"));
            this.enterState(scene, BattleRuntimeState.P1_DISPATCH, "Phong B\u1ebf: kh\u00f4ng c\u00f2n Skill h\u1ee3p l\u1ec7 trong l\u01b0\u1ee3t n\u00e0y.", 6);
            return false;
        }
        this.prepareP7(scene);
        this.enterState(scene, BattleRuntimeState.P7_RESOLVE, this.p7SkillName(), 0);
        return false;
    }

    private boolean tickResolve(VqsvGameRuntime.Scene scene) {
        if (!this.p7Prepared) {
            this.prepareP7(scene);
        }
        if (this.p7Phase == 0) {
            this.p7Phase = 1;
            this.p7Ticks = 0;
            this.syncP7RenderState(scene, this.p7SkillName());
            scene.session.story.trace().add("PORTED/PARTIAL battle P7 enter skill=" + this.p7SkillId + " sourceEffectRow=" + Arrays.toString(this.p7EffectRow) + " chunk=" + this.p7EffectChunk + " " + VqsvBattleAnimationTables.sourceSummary(this.p7SkillId));
            return false;
        }
        if (this.p7Phase == 1) {
            ++this.p7Ticks;
            this.tickP7LEffect(scene);
            if (this.tickP7SourceEffectSequence(scene)) {
                this.syncP7RenderState(scene, this.p7SkillName());
                return false;
            }
            this.syncP7RenderState(scene, this.p7SkillName());
            if (!this.p7FlagA) {
                return false;
            }
            if (this.p7NoDamageSkill()) {
                this.applyP7PostSkillEffects(scene);
                this.markP7ActionUsed();
                this.p7Phase = 3;
                this.p7Ticks = 0;
                this.syncP7RenderState(scene, this.p7SkillName());
                scene.session.story.trace().add("PORTED battle P7 no-damage skill=" + this.p7SkillId + " because aq.c[1][skill][3] == 0; source game.d skips damage text/apply path");
                return false;
            }
            this.applyP7Damage(scene);
            this.p7Phase = 2;
            this.p7Ticks = 0;
            this.syncP7RenderState(scene, this.p7Phase2BattleLog());
            return false;
        }
        if (this.p7Phase == 2) {
            ++this.p7Ticks;
            this.tickP7HpTween();
            if (this.p7Ticks == 6 && this.p7DamageReceiver.alive()) {
                this.setP7BaseState(scene, this.p7DamageReceiver == this.player, 0);
            }
            this.syncP7RenderState(scene, scene.battleLog);
            if (this.p7DamageTextActive() || this.p7HpTweenActive) {
                return false;
            }
            if (this.p7DamageReceiver != null && !this.p7DamageReceiver.alive() && !this.p7DeathEffectActive) {
                this.startP7DeathEffect(scene, this.p7DamageReceiver == this.player);
                this.syncP7RenderState(scene, scene.battleLog);
                return false;
            }
            if (this.p7DeathEffectActive) {
                this.tickP7DeathEffect();
                this.syncP7RenderState(scene, scene.battleLog);
                if (this.p7DeathEffectActive) {
                    return false;
                }
            }
            if (this.p7DamageReceiver != null && !this.p7DamageReceiver.alive()) {
                this.applyP7PostSkillEffects(scene);
                this.p7Phase = 3;
                this.p7Ticks = 0;
                this.syncP7RenderState(scene, scene.battleLog);
                return false;
            }
            this.applyP7PostSkillEffects(scene);
            this.p7Phase = 3;
            this.p7Ticks = 0;
            this.syncP7RenderState(scene, scene.battleLog);
            return false;
        }
        ++this.p7Ticks;
        this.syncP7RenderState(scene, scene.battleLog);
        if (this.p7Ticks < 6) {
            return false;
        }
        return this.finishP7(scene);
    }

    private void prepareP7(VqsvGameRuntime.Scene scene) {
        int n;
        boolean bl;
        int n2;
        BattleUnit battleUnit = this.p7Attacker = this.currentActorPlayer ? this.player : this.enemy;
        BattleUnit battleUnit2 = this.currentActorPlayer ? (this.selectedTarget != null ? this.selectedTarget : this.enemy) : (this.p7Target = this.selectedTarget != null ? this.selectedTarget : this.player);
        if (!this.currentActorPlayer) {
            this.selectedTarget = this.p7Target;
            if (this.p7Attacker != null) {
                this.p7Attacker.selectedTargetSlot = (byte)(this.p7Target == this.player ? 1 : 0);
            }
        }
        this.p7SkillId = this.selectedSkillFor(this.p7Attacker);
        this.p7ConsumeDebuff8 = !this.p7Buff12SecondaryHit && this.p7Attacker != null && this.p7Attacker.debuffRemainingActions(8) > 0;
        boolean bl2 = this.p7ConsumeDebuff9 = !this.p7Buff12SecondaryHit && this.p7Attacker != null && this.p7Attacker.debuffRemainingActions(9) > 0;
        if (this.p7ConsumeDebuff9) {
            int n3 = this.p7Attacker.usableSkillCount();
            n2 = n3 <= 1 ? 0 : SOURCE_RANDOM.a("battle.P7.debuff9.randomUsableSkill", n3, scene.session.story.trace());
            this.p7SkillId = this.p7Attacker.usableSkillIdAt(n2);
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.p7SkillId);
            this.selectedTarget = this.p7Target = battleSkillRow != null && battleSkillRow.targetSide == 1 ? this.p7Attacker : (this.p7Attacker == this.player ? this.enemy : this.player);
            this.p7Attacker.selectSkill(this.p7SkillId, this.p7Target);
            this.p7Attacker.selectedTargetSlot = (byte)(this.p7Target == this.player ? 1 : 0);
            scene.session.story.trace().add("UNIFIED-V5 debuff9 random usable Skill attacker=" + this.unitName(this.p7Attacker) + " usable=" + n3 + " index=" + n2 + " skill=" + this.p7SkillId);
        } else if (!this.p7Buff12SecondaryHit && !this.currentActorPlayer && this.p7Attacker != null && this.p7SkillId >= 0) {
            this.p7Attacker.selectSkill(this.p7SkillId, this.p7Target);
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.p7SkillId);
        n2 = battleSkillRow != null && battleSkillRow.powerPercent > 0 ? 1 : 0;
        boolean bl3 = bl = this.p7Buff12SecondaryHit && this.p7Target == this.p7Attacker;
        if (n2 != 0 && this.p7ConsumeDebuff8) {
            n = SOURCE_RANDOM.a("battle.P7.debuff8.selfHit", 100, scene.session.story.trace());
            boolean bl4 = bl = n < LietHoaDebuffMechanics.actionSelfHitChance(8);
        }
        if (n2 != 0 && this.p7ConsumeDebuff9) {
            n = SOURCE_RANDOM.a("battle.P7.debuff9.selfHit", 100, scene.session.story.trace());
            bl |= n < LietHoaDebuffMechanics.actionSelfHitChance(9);
        }
        BattleTargetOwnership battleTargetOwnership = BattleTargetOwnership.resolve(this.p7Attacker, this.p7Attacker == this.player ? 1 : 0, this.p7Target, this.p7Target == this.player ? 1 : 0, bl);
        this.p7DamageReceiver = battleTargetOwnership.damageReceiver;
        if (bl) {
            scene.session.story.trace().add("UNIFIED-V5 controlled damaging Skill self-hit attacker=" + this.unitName(this.p7Attacker) + " declaredTarget=" + this.unitName(this.p7Target) + " damageReceiver=" + this.unitName(this.p7DamageReceiver) + " skill=" + this.p7SkillId + " debuff8=" + this.p7ConsumeDebuff8 + " debuff9=" + this.p7ConsumeDebuff9 + " opponentDamage=0");
        }
        this.p7ControlledSelfHit = bl;
        BattleTargetTrace.emit(scene.session.story.trace(), "1V1_PREPARE", this.turn, this.p7SkillId, -1, this.p7Attacker, this.p7Target, this.p7DamageReceiver, this.p7ControlledSelfHit);
        this.p7EffectRow = VqsvBattleAnimationTables.instance().effectRow(this.p7SkillId);
        this.p7RainbowSkillAnimation = battleSkillRow != null && battleSkillRow.unifiedV5() ? RainbowSkillAnimationPlayback.start(battleSkillRow.stableKey) : null;
        this.prepareP7SourceState(scene);
        this.p7Phase = 0;
        this.p7Ticks = 0;
        this.p7Damage = 0;
        this.p7DamageResult = null;
        this.p7AttackHit = true;
        this.p7CommittedDamage = 0;
        this.p7TargetHadBuff2 = false;
        this.p7TargetBuff2Percent = 0;
        this.p7TargetHadBuff5 = false;
        this.p7TargetBuff5Chance = 0;
        this.p7MissChance = 0;
        this.p7HitRoll = -1;
        this.p7PostEffectApplied = false;
        this.p7PostEffectText = "";
        this.p7PostEffectPlayerSide = false;
        this.p7DamageApplied = false;
        this.p7HpTweenActive = false;
        this.p7HpTweenPlayerSide = false;
        this.p7HpTweenStep = 0;
        this.p7HpTweenAccum = 0;
        this.p7HpTweenDelay = 0;
        this.p7DeathEffectActive = false;
        this.p7DeathEffectPlayerSide = false;
        this.p7DeathEffectSpriteId = -1;
        this.p7DeathEffectTicks = 0;
        this.p7DeathEffectDuration = 0;
        this.p7Prepared = true;
        this.clearP7RenderState(scene);
    }

    private void prepareP7SourceState(VqsvGameRuntime.Scene scene) {
        this.p7EffectChunk = 0;
        this.p7SourceI = 0;
        this.p7SourceJ = 0;
        this.p7SourceK = 0;
        this.p7SourceL = 0;
        this.p7FlagM = false;
        this.p7FlagN = false;
        this.p7FlagZ = false;
        this.p7FlagA = false;
        this.p7FlagB = false;
        this.p7InitialTargetEffectGatePending = false;
        this.p7InitialTargetEffectGateReleased = false;
        this.p7SpecialPrepared = false;
        this.p7SpecialActive = false;
        this.p7SpecialTicks = 0;
        this.p7LEffectActive = false;
        this.p7LEffectPlayerSide = false;
        this.p7LEffectDrawAfter = false;
        this.p7LEffectTicks = 0;
        this.p7LEffectSpeffectId = -1;
        this.p7LEffectRow = new short[0];
        this.p7BaseHiddenPlayerSide = false;
        this.p7BaseHiddenEnemySide = false;
        this.p7BaseStatePlayerSide = 0;
        this.p7BaseStateEnemySide = 0;
        this.p7ActorAnimation = null;
        if (this.p7RainbowSkillAnimation != null) {
            this.setP7BaseState(scene, this.p7Attacker == this.player, 1);
            scene.session.story.trace().add("UNIFIED-V5 C\u1ea7u V\u1ed3ng source VFX start skill=" + this.p7SkillId + " target=" + (this.p7Target == this.player ? "player" : "enemy"));
            return;
        }
        this.enterP7SourceChunk(scene, "initial");
    }

    private void enterP7SourceChunk(VqsvGameRuntime.Scene scene, String string) {
        this.enterP7SourceChunk(scene, string, null);
    }

    private void enterP7SourceChunk(VqsvGameRuntime.Scene scene, String string, P7ActorAnimation p7ActorAnimation) {
        this.p7EffectChunk = this.p7SourceJ = this.p7SourceI;
        this.p7SpecialPrepared = false;
        this.p7SpecialActive = false;
        this.p7SpecialTicks = 0;
        this.p7ActorAnimation = p7ActorAnimation;
        this.prepareP7SpecialEffect(scene);
        if ("initial".equals(string)) {
            this.setP7BaseState(scene, this.p7Attacker == this.player, this.p7EffectValue(0) == 0 ? 1 : 0);
        }
        if (this.p7EffectValue(1) == 1) {
            this.p7SpecialPrepared = true;
        } else {
            boolean bl;
            boolean bl2 = bl = this.p7EffectValue(0) == 0;
            boolean bl3 = bl ? this.p7Target == this.player : this.p7Attacker == this.player;
            this.p7ActorAnimation = new P7ActorAnimation(bl3, this.p7EffectValue(2), this.p7EffectValue(3));
        }
        if ("initial".equals(string) && this.p7EffectValue(0) == 0) {
            this.p7InitialTargetEffectGatePending = true;
            this.p7InitialTargetEffectGateReleased = false;
        }
        ++this.p7SourceI;
        scene.session.story.trace().add("PORTED/PARTIAL battle P7 source n() skill=" + this.p7SkillId + " chunk=" + this.p7SourceJ + " reason=" + string + " side=" + this.p7EffectValue(0) + " special=" + this.p7EffectValue(1) + " id=" + this.p7EffectValue(2) + " param=" + this.p7EffectValue(3) + " nextI=" + this.p7SourceI);
    }

    private void prepareP7SpecialEffect(VqsvGameRuntime.Scene scene) {
        this.p7SpeffectRow = new short[0];
        this.p7SpecialType = -1;
        if (this.p7EffectValue(1) != 1) {
            return;
        }
        int n = this.p7EffectValue(2);
        this.p7SpeffectRow = VqsvBattleAnimationTables.instance().speffectRow(n);
        this.p7SpecialType = this.p7SpeffectRow.length == 0 ? -1 : this.p7SpeffectRow[0];
        boolean bl = this.p7SpecialType == 9 || this.p7SpecialType == 1 || this.p7SpecialType == 7 || this.p7SpecialType == 8 || this.p7SpecialType == 12;
        scene.session.story.trace().add((bl ? "PORTED/PARTIAL" : "PENDING") + " battle P7 speffect skill=" + this.p7SkillId + " chunk=" + this.p7EffectChunk + " speffect=" + n + " row=" + Arrays.toString(this.p7SpeffectRow) + " renderer=" + (String)(bl ? "AH type " + this.p7SpecialType : "not ported in this slice"));
    }

    private int p7CurrentEffectDuration() {
        if (this.p7EffectValue(1) == 1 && this.p7SpeffectRow.length > 0) {
            if (this.p7SpecialType == 9 && this.p7SpeffectRow.length >= 8) {
                return Math.max(1, this.p7SpeffectRow[6]);
            }
            if (this.p7SpecialType == 1 && this.p7SpeffectRow.length >= 3) {
                return Math.max(1, this.p7SpeffectRow[2]);
            }
            if (this.p7SpecialType == 7 && this.p7SpeffectRow.length >= 3) {
                return Math.max(1, this.p7SpeffectRow[2]);
            }
            if (this.p7SpecialType == 8 && this.p7SpeffectRow.length >= 3) {
                return Math.max(1, this.p7SpeffectRow[2]);
            }
            if (this.p7SpecialType == 12 && this.p7SpeffectRow.length >= 8) {
                return BATTLE_ACTION_ENGINE.type12Duration(this.p7SpeffectRow);
            }
        }
        return 8;
    }

    private boolean tickP7SourceEffectSequence(VqsvGameRuntime.Scene scene) {
        if (this.p7RainbowSkillAnimation != null) {
            if (this.p7RainbowSkillAnimation.active()) {
                this.p7RainbowSkillAnimation.tick();
                if (this.p7RainbowSkillAnimation.active()) {
                    return true;
                }
            }
            this.setP7BaseState(scene, this.p7Attacker == this.player, 0);
            this.p7FlagA = true;
            this.p7FlagB = true;
            return false;
        }
        if (this.p7InitialTargetEffectGatePending && !this.p7InitialTargetEffectGateReleased) {
            int n = this.p7BaseCursor(scene, this.p7Attacker == this.player);
            if (n < 1) {
                return true;
            }
            this.p7InitialTargetEffectGateReleased = true;
            scene.session.story.trace().add("PORTED/PARTIAL battle P7 attacker state1 gate before target effect skill=" + this.p7SkillId + " cursor=" + n + " source=game.a case7 I() then r.a((byte)1,true) before target v/S playback");
            return true;
        }
        boolean bl = false;
        if (this.p7ActorAnimation != null && !this.p7ActorAnimation.stopped()) {
            bl = this.tickP7ActorAnimation(scene);
        }
        if (this.p7SpecialPrepared) {
            return this.tickP7SpecialEffect(scene) || bl;
        }
        if (bl) {
            return true;
        }
        if (this.p7FlagA) {
            return false;
        }
        this.p7FlagA = true;
        this.p7FlagB = true;
        return false;
    }

    private boolean tickP7ActorAnimation(VqsvGameRuntime.Scene scene) {
        int n;
        if (!this.p7ActorAnimation.started()) {
            this.p7ActorAnimation.start();
            this.p7FlagN = false;
            scene.session.story.trace().add("PORTED battle P7 actor u.a() start skill=" + this.p7SkillId + " chunk=" + this.p7SourceJ + " sourceEffectId=" + this.p7ActorAnimation.sourceEffectId + " sprite=" + this.p7ActorAnimation.spriteId + " state=" + this.p7ActorAnimation.state + " side=" + (this.p7ActorAnimation.playerSide ? "player" : "enemy"));
            return true;
        }
        int n2 = this.p7EffectValue(5);
        if (n2 != -1 && this.p7ActorAnimation.frame(n2)) {
            this.setP7BaseState(scene, this.p7ActorAnimation.playerSide, this.p7EffectValue(6));
            this.p7SourceK = 0;
            scene.session.story.trace().add("PORTED battle P7 chunk[5]/[6] state trigger skill=" + this.p7SkillId + " chunk=" + this.p7SourceJ + " frame=" + n2 + " state=" + this.p7EffectValue(6) + " side=" + (this.p7ActorAnimation.playerSide ? "player" : "enemy"));
        }
        if ((n = this.p7EffectValue(4)) != -1 && this.p7ActorAnimation.frame(n) && this.hasNextP7Chunk()) {
            P7ActorAnimation p7ActorAnimation;
            boolean bl = this.p7EffectValue(0) == 0;
            P7ActorAnimation p7ActorAnimation2 = p7ActorAnimation = bl ? this.p7ActorAnimation : null;
            if (!bl) {
                this.p7ActorAnimation.stop();
            }
            scene.session.story.trace().add("PORTED battle P7 chunk[4] frame trigger skill=" + this.p7SkillId + " chunk=" + this.p7SourceJ + " frame=" + n + " cursor=" + this.p7ActorAnimation.cursor() + " keepTargetActor=" + bl);
            this.enterP7SourceChunk(scene, "chunk4-frame-trigger", p7ActorAnimation);
            if (this.p7SpecialPrepared) {
                this.p7FlagM = true;
            }
            return true;
        }
        if (this.p7ActorAnimation.lastFrame()) {
            this.p7ActorAnimation.stop();
            if (this.hasNextP7Chunk()) {
                this.enterP7SourceChunk(scene, "actor-animation-complete");
                if (this.p7ActorAnimation != null) {
                    this.p7ActorAnimation.start();
                }
                if (this.p7SpecialPrepared) {
                    this.p7FlagM = true;
                }
                return true;
            }
            this.p7FlagA = true;
            this.p7FlagB = true;
            this.p7InitialTargetEffectGatePending = false;
            return false;
        }
        this.p7ActorAnimation.tick();
        return true;
    }

    private boolean tickP7SpecialEffect(VqsvGameRuntime.Scene scene) {
        if (!this.p7SpecialActive) {
            if (!this.p7FlagM && this.p7ActorAnimation != null) {
                return true;
            }
            if (this.p7SourceJ == 0) {
                this.p7FlagN = true;
            }
            this.setP7BaseState(scene, this.p7Attacker == this.player, 0);
            this.p7SpecialActive = true;
            this.p7SpecialTicks = 0;
            this.p7SourceL = this.p7SourceJ;
            this.setP7BaseHidden(this.p7EffectValue(0) == 0 ? this.p7Target == this.player : this.p7Attacker == this.player, true);
            scene.session.story.trace().add("PORTED battle P7 H.a() start skill=" + this.p7SkillId + " chunk=" + this.p7SourceJ + " ownerSide=" + this.p7EffectValue(0) + " speffectType=" + this.p7SpecialType + " actorHidden=" + (this.p7EffectValue(0) == 0 ? "target" : "attacker"));
        }
        ++this.p7SpecialTicks;
        if (this.p7SpecialTicks <= this.p7CurrentEffectDuration()) {
            return true;
        }
        this.setP7BaseHidden(this.p7EffectValueAtChunk(this.p7SourceL, 0) == 0 ? this.p7Target == this.player : this.p7Attacker == this.player, false);
        this.p7SpecialPrepared = false;
        this.p7SpecialActive = false;
        this.p7FlagM = false;
        scene.session.story.trace().add("PORTED battle P7 H.e() complete skill=" + this.p7SkillId + " chunk=" + this.p7SourceL + " restoreOwnerSide=" + this.p7EffectValueAtChunk(this.p7SourceL, 0));
        this.p7SourceL = 0;
        if (this.hasNextP7Chunk()) {
            if (this.p7EffectValueAtChunk(this.p7SourceI, 0) == 1) {
                this.p7FlagZ = true;
            }
            this.enterP7SourceChunk(scene, "special-complete");
            if (this.p7SpecialPrepared) {
                this.p7FlagM = true;
            }
            return true;
        }
        if (this.p7EffectValue(0) == 0) {
            this.p7FlagZ = true;
        }
        this.p7FlagB = true;
        this.p7FlagA = true;
        this.p7InitialTargetEffectGatePending = false;
        return false;
    }

    private boolean hasNextP7Chunk() {
        return this.p7SourceI < this.p7EffectRow.length / 7;
    }

    private void setP7BaseState(VqsvGameRuntime.Scene scene, boolean bl, int n) {
        BattleUnit battleUnit = bl ? this.player : this.enemy;
        int n2 = battleUnit == null ? -1 : this.unitVisualId(battleUnit);
        int n3 = VqsvBattleRuntime.normalizedPetAnimationState(n2, n);
        if (bl) {
            this.p7BaseStatePlayerSide = n3;
            this.p7BaseStateStartTickPlayerSide = scene.battleAnimationTick;
        } else {
            this.p7BaseStateEnemySide = n3;
            this.p7BaseStateStartTickEnemySide = scene.battleAnimationTick;
        }
    }

    private void setP7BaseHidden(boolean bl, boolean bl2) {
        if (bl) {
            this.p7BaseHiddenPlayerSide = bl2;
        } else {
            this.p7BaseHiddenEnemySide = bl2;
        }
    }

    private boolean p7NoDamageSkill() {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.p7SkillId);
        return battleSkillRow != null && BATTLE_ACTION_ENGINE.decideDamageRoute(battleSkillRow.powerPercent) == BattleActionEngine.ActionDamageOutcome.NO_DAMAGE;
    }

    private void markP7ActionUsed() {
        if (this.currentActorPlayer) {
            this.playerActionThisRound = true;
        } else {
            this.enemyActionThisRound = true;
        }
    }

    private int p7EffectAnimCursor() {
        return this.p7ActorAnimation == null ? 0 : this.p7ActorAnimation.cursor();
    }

    private boolean advanceP7EffectChunk(VqsvGameRuntime.Scene scene, String string) {
        int n = this.p7EffectRow.length / 7;
        if (this.p7EffectChunk + 1 >= n) {
            return false;
        }
        int n2 = this.p7EffectChunk++;
        this.p7Ticks = 0;
        this.prepareP7SpecialEffect(scene);
        this.syncP7RenderState(scene, this.p7SkillName());
        scene.session.story.trace().add("PORTED/PARTIAL battle P7 advance skill=" + this.p7SkillId + " chunk=" + n2 + "->" + this.p7EffectChunk + " reason=" + string + " effectRow=" + Arrays.toString(this.p7EffectRow));
        return true;
    }

    private int selectedSkillFor(BattleUnit battleUnit) {
        if (battleUnit != null) {
            int n = this.skillSlot(battleUnit, battleUnit.selectedSkillId);
            if (battleUnit.selectedSkillId >= 0 && n >= 0 && battleUnit.hasSkillPp(n) && battleUnit.canUseSourceSkillId(battleUnit.selectedSkillId)) {
                return battleUnit.selectedSkillId;
            }
            for (int i = 0; i < battleUnit.skillIds.length; ++i) {
                int n2 = battleUnit.skillAt(i);
                if (n2 < 0 || !battleUnit.hasSkillPp(i) || !battleUnit.canUseSourceSkillId(n2)) continue;
                return n2;
            }
        }
        return -1;
    }

    private String p7SkillName() {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.p7SkillId);
        return battleSkillRow == null ? (this.p7Attacker == null ? "B\u1eaft \u0111\u1ea7u tr\u1eadn" : this.unitName(this.p7Attacker)) : battleSkillRow.name("Skill " + this.p7SkillId);
    }

    private int p7EffectValue(int n) {
        return this.p7EffectValueAtChunk(this.p7EffectChunk, n);
    }

    private int p7EffectValueAtChunk(int n, int n2) {
        int n3 = n * 7 + n2;
        return n3 >= 0 && n3 < this.p7EffectRow.length ? this.p7EffectRow[n3] : -1;
    }

    private String p7Phase2BattleLog() {
        if (!this.p7AttackHit) {
            return "N\u00e9 tr\u00e1nh";
        }
        return this.unitName(this.p7Attacker) + " g\u00e2y " + this.p7Damage + " s\u00e1t th\u01b0\u01a1ng";
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    private void applyP7Damage(VqsvGameRuntime.Scene var1_1) {
        block21: {
            if (this.p7DamageApplied) {
                return;
            }
            if (this.p7DamageReceiver == null) {
                this.p7DamageReceiver = this.p7Target;
            }
            BattleUnit.setRandomTrace(VqsvBattleRuntime.BATTLE_RANDOM, var1_1.session.story.trace(), "battle.P7.skill" + this.p7SkillId);
            try {
                var2_2 = this.traitProjection.projectTargetDefenseIgnorePercent(this.p7Attacker, this.traitSlot(this.p7Attacker), this.p7DamageReceiver, this.traitSlot(this.p7DamageReceiver), this.turn, 0);
                this.p7DamageResult = this.p7Attacker.computeDamage(this.p7DamageReceiver, var2_2, this.p7Buff12SecondaryHit != false ? this.p7SecondaryPowerPercent : -1, this.p7Buff12SecondaryHit, this.currentActorPlayer ? !this.enemyActionThisRound : this.playerActionThisRound == false, new PetTraitStatusAttemptBridge(this.traitProjection, this.p7Attacker, this.traitSlot(this.p7Attacker), this.p7DamageReceiver, this.traitSlot(this.p7DamageReceiver), this.turn, 0));
            }
            finally {
                BattleUnit.clearRandomTrace();
            }
            this.p7MissChance = this.sourceP7MissChance(var1_1);
            this.p7HitRoll = this.sourceP7HitRoll(var1_1);
            var2_3 = VqsvBattleRuntime.BATTLE_ACTION_ENGINE.planActionResolution(new BattleActionEngine.ActionResolutionInput(this.p7DamageResult.resolvedDamage(), this.p7MissChance, this.p7HitRoll, this.p7DamageResult.hasSourceImmediateSideEffects()));
            this.p7Damage = var2_3.damage;
            this.p7AttackHit = var2_3.hit;
            var3_5 = false;
            if (this.p7AttackHit && this.rainbowCharms != null && this.p7DamageReceiver.ownerSide == 0) {
                v0 = var4_6 = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.EVASION) != false ? VqsvBattleRuntime.SOURCE_RANDOM.a("battle.rainbowCharm.evasion", 100, var1_1.session.story.trace()) : -1;
                if (this.rainbowCharms.tryEvade(this.p7DamageReceiver, this.p7Attacker.hasSourceHeldItem(9), var4_6)) {
                    this.p7AttackHit = false;
                    this.p7Damage = 0;
                    var3_5 = true;
                    var1_1.session.story.trace().add("UNIFIED RAINBOW-CHARM evasion_proc roll=" + var4_6 + " attacker=" + this.unitName(this.p7Attacker));
                }
            }
            this.p7TargetHadBuff2 = (var4_6 = this.p7DamageResult.clearsTargetBuffsBeforeDamage()) == 0 && this.p7DamageReceiver.hasBuff(2) != false;
            this.p7TargetBuff2Percent = this.p7TargetHadBuff2 != false ? this.p7DamageReceiver.buffSlots[2][2] : 0;
            this.p7TargetHadBuff5 = var4_6 == 0 && this.p7DamageReceiver.hasBuff(5) != false;
            this.p7TargetBuff5Chance = this.p7TargetHadBuff5 != false ? this.p7DamageReceiver.buffSlots[5][1] : 0;
            BattleUnit.setRandomTrace(VqsvBattleRuntime.BATTLE_RANDOM, var1_1.session.story.trace(), "battle.P7.traits.skill" + this.p7SkillId);
            try {
                this.p7Damage = this.traitProjection.beforeDirectDamage(this.p7Attacker, this.p7Attacker == this.player ? 1 : 0, this.p7DamageReceiver, this.p7DamageReceiver == this.player ? 1 : 0, this.turn, 0, this.p7SkillId, this.p7Damage);
                this.p7Damage = this.p7Attacker.projectOutgoingDirectDamage(this.p7Damage);
                this.p7Damage = this.p7DamageReceiver.projectIncomingDirectDamage(this.p7Damage);
                var5_7 = this.p7DamageReceiver.hp();
                if (var3_5) {
                    this.p7DamageResult.commitAfterDamageSideEffects(false);
                    this.p7DamageResult.commitUnifiedAfterDamage(false, 0);
                    break block21;
                }
                switch (1.$SwitchMap$vqsv$battle$BattleActionEngine$ActionSideEffectMode[var2_3.sideEffectMode.ordinal()]) {
                    case 1: {
                        this.p7DamageResult.commitPendingSideEffects();
                        this.p7DamageReceiver.damage(this.p7Damage);
                        this.p7DamageReceiver.wakeVqsv4SleepOnDirectDamage();
                        var6_8 = Math.max(0, var5_7 - this.p7DamageReceiver.hp());
                        this.p7DamageResult.commitAfterDamageSideEffects(true);
                        var7_9 = this.p7DamageResult.commitUnifiedAfterDamage(true, var6_8, (IntUnaryOperator)LambdaMetafactory.metafactory(null, null, null, (I)I, lambda$applyP7Damage$0(int ), (I)I)((VqsvBattleRuntime)this));
                        this.p7Damage += var7_9;
                        if (this.p7DamageResult.unifiedHealing() > 0) {
                            this.traitProjection.afterHealing(this.p7Attacker, this.traitSlot(this.p7Attacker), this.turn);
                        }
                        this.traitProjection.afterDirectDamage(this.p7Attacker, this.p7Attacker == this.player ? 1 : 0, this.p7DamageReceiver, this.p7DamageReceiver == this.player ? 1 : 0, this.turn, 0, this.p7SkillId, var6_8);
                        this.applyP7HeldItem10HpFloor(var1_1);
                        this.p7CommittedDamage = Math.max(0, var5_7 - this.p7DamageReceiver.hp());
                        this.traitProjection.afterDamage(this.p7Attacker, this.traitSlot(this.p7Attacker), this.p7DamageReceiver, this.traitSlot(this.p7DamageReceiver), this.turn, 0, var5_7, PetTraitDamageKind.DIRECT);
                        if (var2_3.setDamagedBaseState) {
                            this.setP7BaseState(var1_1, this.p7DamageReceiver == this.player, 2);
                            ** break;
                        }
lbl62:
                        // 3 sources

                        break;
                    }
                    case 2: {
                        this.p7DamageResult.commitSourceImmediateSideEffects();
                        this.p7DamageResult.commitUnifiedAfterDamage(false, 0);
                        var1_1.session.story.trace().add("PORTED battle P7 result flow committed source immediate side effects on miss skill=" + this.p7SkillId + " pendingDebuffId=" + this.p7DamageResult.appliedDebuffId + " source=game.b.b(target) mutates before game.d case7 hit text/HP gate");
                        ** break;
lbl70:
                        // 1 sources

                        break;
                    }
                    case 3: {
                        this.p7DamageResult.commitUnifiedAfterDamage(false, 0);
                        ** break;
lbl75:
                        // 1 sources

                        break;
                    }
                    default: {
                        throw new IllegalStateException("Unsupported P7 action side-effect mode " + String.valueOf((Object)var2_3.sideEffectMode));
                    }
                }
            }
            finally {
                BattleUnit.clearRandomTrace();
            }
        }
        if (var2_3.startHpTween) {
            this.startP7HpTween(this.p7DamageReceiver == this.player);
        }
        if (var2_3.markActionUsed) {
            this.markP7ActionUsed();
        }
        this.p7DamageApplied = true;
        var1_1.session.story.trace().add("PORTED/PARTIAL battle P7 hitroll skill=" + this.p7SkillId + " roll=" + this.p7HitRoll + " missChance=" + this.p7MissChance + " hit=" + this.p7AttackHit + " source=game.d case7 ae.a(100)>=missChance");
        var1_1.session.story.trace().add("PORTED/PARTIAL battle P7 damage frame skill=" + this.p7SkillId + " damage=" + this.p7Damage + " critFlag=" + this.p7DamageResult.critFlag + " appliedDebuffId=" + this.p7DamageResult.appliedDebuffId + " pendingDebuffId=" + this.p7DamageResult.appliedDebuffId + " sideEffectsCommitted=" + (this.p7AttackHit != false || this.p7DamageResult.hasSourceImmediateSideEffects() != false) + " debuffText=" + (this.p7AttackHit != false ? this.p7DebuffText() : "") + " declaredTarget=" + this.unitName(this.p7Target) + " damageReceiver=" + this.unitName(this.p7DamageReceiver) + " hp=" + this.p7DamageReceiver.hp() + "/" + this.unitMaxHp(this.p7DamageReceiver) + " hit=" + this.p7AttackHit + " bloodRow0Len=" + VqsvBattleAnimationTables.instance().bloodRow(0).length);
        BattleTargetTrace.emit(var1_1.session.story.trace(), "1V1_DAMAGE_COMMIT", this.turn, this.p7SkillId, this.p7DamageResult == null ? -1 : this.p7DamageResult.appliedDebuffId, this.p7Attacker, this.p7Target, this.p7DamageReceiver, this.p7ControlledSelfHit);
    }

    private void applyP7HeldItem10HpFloor(VqsvGameRuntime.Scene scene) {
        if (this.p7Attacker == null || this.p7DamageReceiver == null) {
            return;
        }
        BattleUnit battleUnit = this.p7Attacker;
        int n = battleUnit.sourceHeldItemParam(10, 5, 0);
        BattleActionEngine.HpFloorPlan hpFloorPlan = BATTLE_ACTION_ENGINE.planHeldItemHpFloor(new BattleActionEngine.HpFloorInput(!this.captureForbidden() && this.p7Attacker == this.player && this.p7DamageReceiver == this.enemy, battleUnit.hasSourceHeldItem(10), this.p7DamageReceiver.hp(), n));
        if (!hpFloorPlan.apply) {
            return;
        }
        int n2 = this.p7DamageReceiver.hp();
        this.setHp(this.p7DamageReceiver, n);
        scene.session.story.trace().add("PORTED battle P7 held item10 C\u1ea3m L\u00e3m Chi Di\u1ec7p HP floor target=" + this.unitName(this.p7DamageReceiver) + " hp=" + n2 + "->" + this.p7DamageReceiver.hp() + " floor=" + n + " damageTextStill=-" + this.p7Damage + " source=game.d P7 h.f((byte)10) target HP<=aq.c[3][10][5]");
    }

    private int sourceP7MissChance(VqsvGameRuntime.Scene scene) {
        if (this.p7Attacker == null || this.p7DamageReceiver == null) {
            return 0;
        }
        BattleUnit battleUnit = this.p7Attacker;
        BattleUnit battleUnit2 = this.p7DamageReceiver;
        int n = battleUnit.sourceHitCheckSpeed();
        int n2 = BATTLE_ACTION_ENGINE.calculateMissChance(new BattleActionEngine.HitChanceInput(n, battleUnit2.currentStats[4], battleUnit.hasDebuff(4), battleUnit.hasDebuff(4) ? battleUnit.debuffSlots[4][1] : 0, battleUnit.hasSourceHeldItem(9)));
        int n3 = this.traitProjection.projectMissChance(battleUnit, this.traitSlot(battleUnit), battleUnit2, this.traitSlot(battleUnit2), this.turn, 0, n2, battleUnit.hasSourceHeldItem(9), battleUnit.hasDebuff(4) ? battleUnit.debuffSlots[4][1] : 0);
        scene.session.story.trace().add("PORTED/PARTIAL battle P7 missChance skill=" + this.p7SkillId + " targetSpeed=" + battleUnit2.currentStats[4] + " attackerSpeed=" + n + " debuff4Value=" + (battleUnit.hasDebuff(4) ? battleUnit.debuffSlots[4][1] : (short)0) + " heldItem9=" + battleUnit.hasSourceHeldItem(9) + " sourceMissChance=" + n2 + " missChance=" + n3 + " source=game.d P7 h.f((byte)9)");
        return n3;
    }

    private int sourceP7HitRoll(VqsvGameRuntime.Scene scene) {
        return SOURCE_RANDOM.a("battle.P7.skill" + this.p7SkillId + ".hitroll", 100, scene.session.story.trace());
    }

    private void startP7HpTween(boolean bl) {
        this.p7HpTweenPlayerSide = bl;
        int n = bl ? this.playerDisplayHp : this.enemyDisplayHp;
        int n2 = bl ? this.player.hp() : this.enemy.hp();
        this.p7HpTweenStep = Math.max(1, Math.abs(n - n2) / 11);
        this.p7HpTweenAccum = 0;
        this.p7HpTweenDelay = 0;
        this.p7HpTweenActive = n != n2;
    }

    private void tickP7HpTween() {
        int n;
        if (!this.p7HpTweenActive) {
            return;
        }
        int n2 = this.p7HpTweenPlayerSide ? this.playerDisplayHp : this.enemyDisplayHp;
        int n3 = n = this.p7HpTweenPlayerSide ? this.player.hp() : this.enemy.hp();
        if (n2 == n) {
            this.p7HpTweenActive = false;
            this.p7HpTweenStep = 0;
            this.p7HpTweenAccum = 0;
            this.p7HpTweenDelay = 0;
            return;
        }
        ++this.p7HpTweenDelay;
        if (this.p7HpTweenDelay < 4) {
            return;
        }
        this.p7HpTweenAccum += this.p7HpTweenStep;
        n2 = n2 < n ? Math.min(n, n2 + this.p7HpTweenAccum) : Math.max(n, n2 - this.p7HpTweenAccum);
        if (this.p7HpTweenPlayerSide) {
            this.playerDisplayHp = n2;
        } else {
            this.enemyDisplayHp = n2;
        }
        if (n2 == n) {
            this.p7HpTweenActive = false;
            this.p7HpTweenStep = 0;
            this.p7HpTweenAccum = 0;
            this.p7HpTweenDelay = 0;
        }
    }

    private boolean p7DamageTextActive() {
        if (!this.p7DamageApplied) {
            return false;
        }
        return this.p7Ticks < this.p7DamageTextFrameCount();
    }

    private int p7DamageTextFrameCount() {
        if (!this.p7AttackHit) {
            return Math.max(1, VqsvBattleAnimationTables.instance().bloodRow(1).length / 2);
        }
        int n = VqsvBattleAnimationTables.instance().bloodRow(0).length / 2;
        if (this.p7DamageResult != null && this.p7DamageResult.appliedDebuffId >= 0) {
            n = Math.max(n, VqsvBattleAnimationTables.instance().bloodRow(1).length / 2);
        }
        return Math.max(1, n);
    }

    private void startP7DeathEffect(VqsvGameRuntime.Scene scene, boolean bl) {
        BattleUnit battleUnit;
        BattleUnit battleUnit2 = battleUnit = bl ? this.player : this.enemy;
        if (battleUnit == null) {
            return;
        }
        this.setP7BaseState(scene, bl, 3);
        this.setP7BaseHidden(bl, true);
        if (bl) {
            this.p7KoBaseHiddenPlayerSide = true;
        } else {
            this.p7KoBaseHiddenEnemySide = true;
        }
        this.p7DeathEffectActive = true;
        this.p7DeathEffectPlayerSide = bl;
        this.p7DeathEffectSpriteId = this.unitVisualId(battleUnit);
        this.p7DeathEffectTicks = 0;
        this.p7DeathEffectDuration = this.p7DeathEffectDuration(this.unitVisualId(battleUnit));
        scene.session.story.trace().add("PORTED/PARTIAL battle P7 U() death state3 AH type16 start side=" + (bl ? "player" : "enemy") + " visual=" + this.p7DeathEffectSpriteId + " duration=" + this.p7DeathEffectDuration + " sourceRow=[16,x,y,sprite,0,dir,0,0,4]");
    }

    private void tickP7DeathEffect() {
        if (!this.p7DeathEffectActive) {
            return;
        }
        ++this.p7DeathEffectTicks;
        if (this.p7DeathEffectTicks >= this.p7DeathEffectDuration) {
            this.p7DeathEffectActive = false;
        }
    }

    private int p7DeathEffectDuration(int n) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        if (UnifiedPetCatalog.instance().isRainbowVisual(n)) {
            return Math.max(1, spriteAnimator.animationDurationTicks(2));
        }
        int[] nArray = spriteAnimator.animationBounds(0);
        if (nArray == null || nArray[3] <= 0) {
            return 8;
        }
        return Math.max(4, nArray[3] / 4);
    }

    private boolean finishP7(VqsvGameRuntime.Scene scene) {
        this.clearP7RenderState(scene);
        if (!this.p7Buff12SecondaryHit) {
            this.campaignTelemetry.recordSkill(this.p7Attacker == this.player, !this.p7NoDamageSkill());
            this.traitProjection.afterSkillAction(this.p7Attacker, this.p7Attacker == this.player ? 1 : 0, this.p7Target, this.p7Target == this.player ? 1 : 0, this.turn, 0, this.p7SkillId, !this.p7NoDamageSkill(), true, this.p7AttackHit, this.p7AttackHit ? this.p7Damage : 0);
            if (this.p7Attacker != null) {
                this.p7Attacker.completeBattleAction();
            }
            if (this.rainbowCharms != null && this.p7Attacker != null && this.p7Target != null) {
                int n;
                int n2 = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.ENEMY_PP_DRAIN) ? SOURCE_RANDOM.a("battle.rainbowCharm.ppDrain", 100, scene.session.story.trace()) : -1;
                int n3 = n = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.SELF_PP_REFUND) ? SOURCE_RANDOM.a("battle.rainbowCharm.ppRefund", 100, scene.session.story.trace()) : -1;
                if (this.rainbowCharms.afterSkillPp(this.p7Attacker, this.p7Target, this.p7SkillId, n2, n)) {
                    scene.session.story.trace().add("UNIFIED RAINBOW-CHARM action_pp skill=" + this.p7SkillId + " drainRoll=" + n2 + " refundRoll=" + n);
                }
            }
            this.observeAiV2ResolvedAction(scene);
        }
        this.consumeP7ControlDebuffs(scene);
        if (this.isBunnyCaptureBattle() && this.currentActorPlayer && !this.bunnyTutorialShown && this.enemy.hp() <= this.enemyRender.maxHp / 2) {
            this.bunnyTutorialShown = true;
            this.bunnyTutorialWeakPromptActive = true;
            this.bunnyTutorialFirstCatchPending = true;
            this.setBunnyTutorialState(scene, 0, 1, "game.d.l() V=0->1 Bunny HP <= 50%");
            this.setBattleCommandIndex(scene, 1);
            scene.text = TextBox.taskTip("Di L\u1eb7c th\u1ecf th\u1ecf \u0111\u00e3 b\u1ecb th\u01b0\u01a1ng, nhanh s\u1eed d\u1ee5ng phong \u1ea5n c\u1ea7u");
            this.syncRenderState(scene, "Di L\u1eb7c th\u1ecf th\u1ecf \u0111\u00e3 b\u1ecb th\u01b0\u01a1ng, nhanh s\u1eed d\u1ee5ng phong \u1ea5n c\u1ea7u");
            scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial game.d.l(): HP<=50%, taskTip.ui weak prompt before P20 catch cursor; P17 animation still partial");
            this.tickP7OwnerEndRegeneration(scene);
            this.enterState(scene, BattleRuntimeState.P1_DISPATCH, "Di L\u1eb7c th\u1ecf th\u1ecf \u0111\u00e3 b\u1ecb th\u01b0\u01a1ng, nhanh s\u1eed d\u1ee5ng phong \u1ea5n c\u1ea7u", 6);
            return false;
        }
        if (this.isBunnyCaptureBattle() && !this.currentActorPlayer && this.bunnyTutorialRetryPromptAfterEnemy) {
            this.bunnyTutorialRetryPromptAfterEnemy = false;
            this.bunnyTutorialRetryPromptActive = true;
            this.setBunnyTutorialState(scene, 0, 6, "game.d.l() V=5->6 after Bunny counterattack retry taskTip");
            scene.text = TextBox.taskTip("\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t, th\u1eed d\u00f9ng lo\u1ea1i x\u1ecbn T\u1ea5t tr\u00fang c\u1ea7u xem sao!");
            this.syncRenderState(scene, "\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t, th\u1eed d\u00f9ng lo\u1ea1i x\u1ecbn T\u1ea5t tr\u00fang c\u1ea7u xem sao!");
            scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial U=0,V=5->6 after enemy P7 counterattack, taskTip retry Tat Trung Cau");
            this.tickP7OwnerEndRegeneration(scene);
            this.enterState(scene, BattleRuntimeState.P1_DISPATCH, "\u0110\u00e1ng ti\u1ebfc \u0111\u00e3 b\u1eaft tr\u01b0\u1ee3t, th\u1eed d\u00f9ng lo\u1ea1i x\u1ecbn T\u1ea5t tr\u00fang c\u1ea7u xem sao!", 6);
            return false;
        }
        if (!this.p7DamageReceiver.alive()) {
            this.consumeP7FollowUpDeadTargetMarker(scene);
            this.tickP7OwnerEndRegeneration(scene);
            this.p7Buff12SecondaryHit = false;
            this.p7SecondaryPowerPercent = 0;
            this.handleDeadBattleUnit(scene, this.p7DamageReceiver, this.p7DamageReceiver == this.player, "P7 game.d.q");
            return false;
        }
        if (this.tryEnterP7FollowUpAction(scene)) {
            return false;
        }
        this.tickP7OwnerEndRegeneration(scene);
        this.p7Buff12SecondaryHit = false;
        this.p7SecondaryPowerPercent = 0;
        this.enterState(scene, BattleRuntimeState.P1_DISPATCH, scene.battleLog, 6);
        return false;
    }

    private void observeAiV2ResolvedAction(VqsvGameRuntime.Scene scene) {
        if (this.aiV2Memory == null || this.p7Attacker == null || this.p7DamageReceiver == null || this.p7SkillId < 0) {
            return;
        }
        int n = Math.max(1, this.turn);
        BattleAiActorKey battleAiActorKey = this.aiV2ActorKey(scene, this.p7Attacker);
        BattleAiActorKey battleAiActorKey2 = this.aiV2ActorKey(scene, this.p7DamageReceiver);
        String string = VqsvBattleRuntime.aiV2SkillKey(this.p7SkillId);
        boolean bl = this.p7AttackHit && this.p7CommittedDamage > 0;
        this.aiV2Memory.observeSkill(n, battleAiActorKey, string, bl);
        if (bl) {
            this.aiV2Memory.observeDamage(n, battleAiActorKey, battleAiActorKey2, this.p7CommittedDamage);
        }
        for (int n2 : this.p7DamageReceiver.activeStatusIds(0)) {
            this.aiV2Memory.observeStatus(n, battleAiActorKey, battleAiActorKey2, String.format("BUFF-%02d", n2));
        }
        for (int n2 : this.p7DamageReceiver.activeStatusIds(1)) {
            this.aiV2Memory.observeStatus(n, battleAiActorKey, battleAiActorKey2, String.format("DEBUFF-%02d", n2));
        }
        if (!this.p7DamageReceiver.alive()) {
            this.aiV2Memory.observeKnockout(n, battleAiActorKey2);
        }
    }

    private void consumeP7ControlDebuffs(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (this.p7Buff12SecondaryHit || this.p7Attacker == null) {
            return;
        }
        boolean bl2 = this.p7ConsumeDebuff8 && this.p7Attacker.consumeDebuffAction(8);
        boolean bl3 = bl = this.p7ConsumeDebuff9 && this.p7Attacker.consumeDebuffAction(9);
        if (bl2 || bl) {
            scene.session.story.trace().add("UNIFIED-V5 action control consumed actor=" + this.unitName(this.p7Attacker) + " debuff8=" + bl2 + " debuff9=" + bl);
        }
        this.p7ConsumeDebuff8 = false;
        this.p7ConsumeDebuff9 = false;
    }

    private void tickP7OwnerEndRegeneration(VqsvGameRuntime.Scene scene) {
        if (this.p7Attacker == null || !this.p7Attacker.alive()) {
            return;
        }
        for (int n2 : new int[]{3, 13}) {
            if (!this.p7Attacker.hasBuff(n2)) continue;
            int n3 = this.p7Attacker.hp();
            int n4 = this.p7Attacker.tickSourceBuff(n2, -1, n -> this.projectBattleHealing(this.p7Attacker, this.p7Attacker, n));
            if (n4 > 0) {
                this.traitProjection.afterHealing(this.p7Attacker, this.traitSlot(this.p7Attacker), this.turn);
            }
            scene.session.story.trace().add("UNIFIED-V5 owner-turn-end buff=" + n2 + " actor=" + this.unitName(this.p7Attacker) + " heal=" + n4 + " hp=" + n3 + "->" + this.p7Attacker.hp());
        }
    }

    private void executeEnemyAiDecision(VqsvGameRuntime.Scene scene) {
        BattleAiDecision battleAiDecision = this.aiDecisionEngine.decide(new BattleAiDecisionEngine.Input(this.enemy, new BattleUnit[]{this.enemy}, new BattleUnit[]{this.player}, this.enemyParty, this.aiProfile, VqsvBattleRuntime.battleAiItemOptions(), this.enemyAiItemsRemaining, this.aiLastSkill.getOrDefault(this.enemy, -1), this.aiRepeatCount.getOrDefault(this.enemy, 0), this.turn, this.turn - this.enemyLastTacticalSwitchTurn, (string, n) -> SOURCE_RANDOM.a("battle.ai.1v1." + String.valueOf((Object)this.aiProfile.tier) + "." + string, n, scene.session.story.trace())));
        battleAiDecision = this.inspectAiV2Shadow(scene, battleAiDecision);
        scene.session.story.trace().add("UNIFIED-DESIGN BattleAI 1v1 tier=" + String.valueOf((Object)this.aiProfile.tier) + " actor=" + this.unitName(this.enemy) + " action=" + String.valueOf((Object)battleAiDecision.type) + " score=" + battleAiDecision.score + " rationale=" + battleAiDecision.rationale);
        switch (battleAiDecision.type) {
            case SWITCH: {
                this.enemyLastTacticalSwitchTurn = this.turn;
                this.prepareEnemyReplacement(scene, battleAiDecision.switchIndex, false, true);
                return;
            }
            case ITEM: {
                this.applyEnemyAiItem(scene, battleAiDecision);
                return;
            }
            case SKILL: {
                this.selectedTarget = this.legalEnemySkillTarget(battleAiDecision.skillId, battleAiDecision.target);
                this.enemy.selectedSkillId = battleAiDecision.skillId;
                this.enemy.target = this.selectedTarget;
                this.enemy.selectedTargetSlot = (byte)(this.selectedTarget == this.player ? 1 : 0);
                BattleTargetTrace.emit(scene.session.story.trace(), "1V1_AI_COMMIT", this.turn, battleAiDecision.skillId, -1, this.enemy, this.selectedTarget, this.selectedTarget, false);
                this.rememberAiSkill(this.enemy, battleAiDecision.skillId);
                this.enterState(scene, BattleRuntimeState.P2_SELECT_EXECUTE, this.enemyRender.name, 6);
                return;
            }
            case NONE: {
                this.enterState(scene, BattleRuntimeState.P2_SELECT_EXECUTE, this.enemyRender.name, 6);
                return;
            }
        }
        throw new IllegalStateException("Unsupported Battle AI decision " + String.valueOf((Object)battleAiDecision.type));
    }

    private BattleUnit legalEnemySkillTarget(int n, BattleUnit battleUnit) {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
        if (battleSkillRow == null) {
            return battleUnit == null ? this.player : battleUnit;
        }
        return battleSkillRow.targetSide == 1 ? this.enemy : this.player;
    }

    private BattleAiDecision inspectAiV2Shadow(VqsvGameRuntime.Scene scene, BattleAiDecision battleAiDecision) {
        Object object;
        if (!this.aiV2Mode.shadowEnabled || this.aiV2Encounter == null || this.aiV2Memory == null || this.enemy == null || this.player == null) {
            return battleAiDecision;
        }
        ArrayList<BattleAiObservationFactory.OwnedUnit> arrayList = new ArrayList<BattleAiObservationFactory.OwnedUnit>();
        for (int i = 0; i < this.enemyParty.length; ++i) {
            object = this.enemyParty[i];
            arrayList.add(new BattleAiObservationFactory.OwnedUnit(BattleAiActorKey.npcMember(i + 1), i + 1, (BattleUnit)object, i == this.activeEnemyIndex));
        }
        BattleAiObservationFactory.Input input = new BattleAiObservationFactory.Input(this.aiV2Encounter, Math.max(1, this.turn), this.aiV2EnemyActorKey(this.enemy), arrayList, this.aiV2PlayerActorKey(scene), this.player, this.aiV2Memory);
        try {
            object = this.aiV2ShadowPlanner.inspect(input, battleAiDecision, this.aiV2ProductionActionKey(scene, battleAiDecision));
            Objects.requireNonNull(object);
            if (((BattleAiShadowPlanner.Result)object).decisionForCommit() != battleAiDecision) {
                throw new IllegalStateException("AI-V2 shadow crossed the production decision boundary");
            }
            scene.session.story.trace().add(((BattleAiShadowPlanner.Result)object).traceLine());
            if (!this.aiV2Mode.gameplayCommitEnabled) {
                return ((BattleAiShadowPlanner.Result)object).decisionForCommit();
            }
            BattleAiCanaryDecisionAdapter.Result result = this.aiV2CanaryDecisionAdapter.project(this.aiV2Mode, input, (BattleAiShadowPlanner.Result)object, battleAiDecision);
            scene.session.story.trace().add(result.traceLine(this.aiV2Encounter.encounterKey));
            return result.decision;
        }
        catch (RuntimeException runtimeException) {
            if (!this.aiV2Mode.gameplayCommitEnabled) {
                throw runtimeException;
            }
            scene.session.story.trace().add("UNIFIED-DESIGN " + (this.aiV2Mode == BattleAiV2RuntimeSelector.Mode.ALL_ENCOUNTERS_V2 ? "AI-V2-C all encounter activation" : (this.aiV2Mode == BattleAiV2RuntimeSelector.Mode.ELIGIBLE_ENCOUNTERS_V2 ? "AI-V2-B4 eligible encounter activation" : "AI-V2-B2 Leader/Boss canary")) + " encounter=" + this.aiV2Encounter.encounterKey + " selectedV2=none controlsGameplay=false fallback=true reason=planner-exception-" + runtimeException.getClass().getSimpleName());
            return battleAiDecision;
        }
    }

    private String aiV2ProductionActionKey(VqsvGameRuntime.Scene scene, BattleAiDecision battleAiDecision) {
        switch (battleAiDecision.type) {
            case SKILL: {
                BattleUnit battleUnit = battleAiDecision.target == null ? this.player : battleAiDecision.target;
                return "SKILL:" + VqsvBattleRuntime.aiV2SkillKey(battleAiDecision.skillId) + ":" + String.valueOf(this.aiV2ActorKey(scene, battleUnit));
            }
            case ITEM: {
                BattleUnit battleUnit = battleAiDecision.target == null ? this.enemy : battleAiDecision.target;
                String string = VqsvBattleRuntime.aiV2ItemKey(battleAiDecision.itemId);
                return string.isEmpty() ? "" : "ITEM:" + string + ":" + String.valueOf(this.aiV2ActorKey(scene, battleUnit));
            }
            case SWITCH: {
                if (battleAiDecision.switchIndex < 0 || battleAiDecision.switchIndex >= this.enemyParty.length) {
                    return "";
                }
                return "SWITCH:" + String.valueOf(BattleAiActorKey.npcMember(battleAiDecision.switchIndex + 1));
            }
            case NONE: {
                return "";
            }
        }
        throw new IllegalStateException("Unsupported source-v1 AI decision " + String.valueOf((Object)battleAiDecision.type));
    }

    private void rememberAiSkill(BattleUnit battleUnit, int n) {
        int n2 = this.aiLastSkill.getOrDefault(battleUnit, -1);
        int n3 = n2 == n ? this.aiRepeatCount.getOrDefault(battleUnit, 0) + 1 : 1;
        this.aiLastSkill.put(battleUnit, n);
        this.aiRepeatCount.put(battleUnit, n3);
    }

    private void applyEnemyAiItem(VqsvGameRuntime.Scene scene, BattleAiDecision battleAiDecision) {
        Object object;
        BattleUnit battleUnit = battleAiDecision.target == null ? this.enemy : battleAiDecision.target;
        BattleItemUseResult battleItemUseResult = battleUnit.applyBattleItem(battleAiDecision.itemId, n -> this.projectBattleHealing(battleUnit, battleUnit, n));
        if (battleItemUseResult.hpAfter > battleItemUseResult.hpBefore) {
            this.traitProjection.afterHealing(battleUnit, this.traitSlot(battleUnit), this.turn);
        }
        if (battleUnit == this.enemy) {
            this.enemyDisplayHp = this.enemy.hp();
        }
        this.enemyAiItemsRemaining = Math.max(0, this.enemyAiItemsRemaining - 1);
        this.campaignTelemetry.recordItem(false);
        if (this.aiV2Memory != null && !((String)(object = VqsvBattleRuntime.aiV2ItemKey(battleAiDecision.itemId))).isEmpty()) {
            this.aiV2Memory.observeItem(Math.max(1, this.turn), this.aiV2EnemyActorKey(this.enemy), (String)object);
        }
        this.enemyActionThisRound = true;
        object = VqsvBattleTables.instance().item(battleAiDecision.itemId);
        String string = object == null ? "\u0110\u1ea1o c\u1ee5 " + battleAiDecision.itemId : ((BattleItemRow)object).name("\u0110\u1ea1o c\u1ee5 " + battleAiDecision.itemId);
        String string2 = this.unitName(this.enemy) + " d\u00f9ng " + string + ".";
        scene.session.story.trace().add("UNIFIED-DESIGN BattleAI virtual item item=" + battleAiDecision.itemId + " target=" + this.unitName(battleUnit) + " hp=" + battleItemUseResult.hpBefore + "->" + battleItemUseResult.hpAfter + " pp=" + battleItemUseResult.ppBefore + "->" + battleItemUseResult.ppAfter + " debuffs=" + battleItemUseResult.debuffsBefore + "->" + battleItemUseResult.debuffsAfter + " remainingBudget=" + this.enemyAiItemsRemaining + " playerInventoryMutation=false");
        this.syncRenderState(scene, string2);
        this.enterState(scene, BattleRuntimeState.P1_DISPATCH, string2, 10);
    }

    private static String aiV2SkillKey(int n) {
        UnifiedSkillRecord unifiedSkillRecord = UnifiedLietHoaSkillCatalog.instance().byRuntimeId(n);
        if (unifiedSkillRecord == null) {
            unifiedSkillRecord = UnifiedSkillCatalog.instance().byRuntimeId(n);
        }
        if (unifiedSkillRecord == null) {
            throw new IllegalStateException("AI-v2 observation references inactive Skill ID " + n);
        }
        return unifiedSkillRecord.stableKey;
    }

    private static String aiV2ItemKey(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.BAG, n);
        return unifiedItemRecord == null ? "" : unifiedItemRecord.stableKey;
    }

    private static List<BattleAiItemOption> battleAiItemOptions() {
        ArrayList<BattleAiItemOption> arrayList = new ArrayList<BattleAiItemOption>();
        boolean[] blArray = new boolean[7];
        for (int i = 0; i < 256; ++i) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(i);
            if (battleItemRow == null || battleItemRow.behavior < 1 || battleItemRow.behavior >= blArray.length || blArray[battleItemRow.behavior]) continue;
            blArray[battleItemRow.behavior] = true;
            arrayList.add(new BattleAiItemOption(i, battleItemRow.behavior));
        }
        return arrayList;
    }

    static int normalizedPetAnimationState(int n, int n2) {
        int n3 = Math.max(0, n2);
        if (!UnifiedPetCatalog.instance().isRainbowVisual(n) && !UnifiedV4PetCatalog.isV4Visual(n)) {
            return n3;
        }
        if (n3 >= 3) {
            return 2;
        }
        return n3 == 1 ? 1 : 0;
    }

    private void consumeP7FollowUpDeadTargetMarker(VqsvGameRuntime.Scene scene) {
        if (this.p7Attacker == null) {
            return;
        }
        if (!this.p7Buff12SecondaryHit && !this.p7NoDamageSkill() && this.p7Attacker.consumeBuffAction(12)) {
            scene.session.story.trace().add("UNIFIED-V5 battle buff12 charge consumed on damaging Skill with dead target remaining=" + this.p7Attacker.buffRemainingActions(12));
        }
    }

    private boolean tryEnterP7FollowUpAction(VqsvGameRuntime.Scene scene) {
        Object object;
        boolean bl;
        if (this.p7Buff12SecondaryHit || this.p7ControlledSelfHit) {
            return false;
        }
        boolean bl2 = this.p7Attacker != null;
        boolean bl3 = this.p7Target != null && this.p7Target.alive();
        boolean bl4 = bl = bl2 && this.p7Attacker.buffRemainingActions(12) > 0;
        if (bl && !this.p7NoDamageSkill()) {
            this.p7Attacker.consumeBuffAction(12);
            this.p7Buff12SecondaryHit = true;
            this.p7SecondaryPowerPercent = this.p7Attacker.secondarySkillPowerPercent(this.p7Target, this.p7SkillId, 60);
            this.currentActorPlayer = this.p7Attacker == this.player;
            scene.session.story.trace().add("UNIFIED-V5 battle buff12 60%-Power secondary hit remaining=" + this.p7Attacker.buffRemainingActions(12) + " noSecondPp=true noEffect=true");
            this.enterState(scene, BattleRuntimeState.P2_SELECT_EXECUTE, this.p7SkillName(), 6);
            return true;
        }
        int n = 0;
        if (this.p7SkillId == 63 || this.p7SkillId == 69) {
            object = VqsvBattleTables.instance().skill(this.p7SkillId);
            n = object != null && ((BattleSkillRow)object).lietHoaUnifiedV5() ? LietHoaSkillMechanics.repeatChance(this.p7SkillId) : (object == null ? 0 : Math.max(0, ((BattleSkillRow)object).chanceOrParam));
        }
        object = BATTLE_ACTION_ENGINE.planFollowUp(new BattleActionEngine.FollowUpInput(bl2, bl3, false, 0, this.p7SkillId, n));
        switch (((BattleActionEngine.FollowUpPlan)object).mode) {
            case NONE: {
                return false;
            }
            case BUFF12: {
                throw new IllegalStateException("Buff12 must use typed charge path.");
            }
            case SKILL_ROLL: {
                boolean bl5;
                int n2 = this.sourceP7FollowUpRoll(scene);
                boolean bl6 = bl5 = UnifiedSkillProfile.unifiedEnabled() ? BATTLE_ACTION_ENGINE.passesExactRoll(n2, ((BattleActionEngine.FollowUpPlan)object).chance) : BATTLE_ACTION_ENGINE.resolveFollowUp((BattleActionEngine.FollowUpPlan)object, n2);
                if (bl5) {
                    this.p7Buff12SecondaryHit = true;
                    int n3 = VqsvBattleRuntime.repeatPowerFractionForProfile(this.p7SkillId);
                    this.p7SecondaryPowerPercent = this.p7Attacker.secondarySkillPowerPercent(this.p7Target, this.p7SkillId, n3);
                    this.currentActorPlayer = this.p7Attacker == this.player;
                    scene.session.story.trace().add("UNIFIED-V5 battle repeat hit P2 from skill=" + this.p7SkillId + " roll=" + n2 + " chance=" + ((BattleActionEngine.FollowUpPlan)object).chance + " fraction=" + n3 + " power=" + this.p7SecondaryPowerPercent + " actor=" + this.unitName(this.p7Attacker));
                    this.enterState(scene, BattleRuntimeState.P2_SELECT_EXECUTE, this.p7SkillName(), 6);
                    return true;
                }
                scene.session.story.trace().add("PORTED/PARTIAL battle P7 game.d.q no follow-up skill=" + this.p7SkillId + " roll=" + n2 + " chance=" + ((BattleActionEngine.FollowUpPlan)object).chance);
                return false;
            }
        }
        throw new IllegalStateException("Unsupported battle follow-up mode " + String.valueOf((Object)((BattleActionEngine.FollowUpPlan)object).mode));
    }

    static int repeatPowerFractionForProfile(int n) {
        return UnifiedSkillProfile.unifiedEnabled() ? LietHoaSkillMechanics.repeatPowerPercent(n) : 100;
    }

    private int sourceP7FollowUpRoll(VqsvGameRuntime.Scene scene) {
        return SOURCE_RANDOM.a("battle.P7.q.followup.skill" + this.p7SkillId, 100, scene.session.story.trace());
    }

    private void syncP7RenderState(VqsvGameRuntime.Scene scene, String string) {
        boolean bl;
        this.syncRenderState(scene, string);
        scene.battleP7Phase = this.p7Phase;
        scene.battleP7Ticks = this.p7Ticks;
        scene.battleP7AttackerPlayerSide = this.p7Attacker == this.player;
        scene.battleP7TargetPlayerSide = this.p7Target == this.player;
        scene.battleP7DamagePlayerSide = this.p7DamageReceiver == this.player;
        boolean bl2 = this.p7EffectValue(0) == 0;
        scene.battleP7EffectOnPlayerSide = bl2 ? scene.battleP7TargetPlayerSide : scene.battleP7AttackerPlayerSide;
        scene.battleP7EffectAnimState = this.p7ActorAnimation != null ? this.p7ActorAnimation.state : 0;
        scene.battleP7EffectAnimCursor = this.p7EffectAnimCursor();
        scene.battleP7BaseHiddenPlayerSide = this.p7BaseHiddenPlayerSide || this.p7KoBaseHiddenPlayerSide;
        scene.battleP7BaseHiddenEnemySide = this.p7BaseHiddenEnemySide || this.p7KoBaseHiddenEnemySide;
        scene.battleP7BaseStatePlayerSide = this.p7BaseStatePlayerSide;
        scene.battleP7BaseStateEnemySide = this.p7BaseStateEnemySide;
        scene.battleP7BaseCursorPlayerSide = this.p7BaseCursor(scene, true);
        scene.battleP7BaseCursorEnemySide = this.p7BaseCursor(scene, false);
        scene.battleP7DeathEffectVisible = this.p7DeathEffectActive;
        scene.battleP7DeathEffectPlayerSide = this.p7DeathEffectActive && this.p7DeathEffectPlayerSide;
        scene.battleP7DeathEffectSpriteId = this.p7DeathEffectActive ? this.p7DeathEffectSpriteId : -1;
        scene.battleP7DeathEffectTick = this.p7DeathEffectActive ? this.p7DeathEffectTicks : 0;
        scene.battleP7DeathEffectDuration = this.p7DeathEffectActive ? this.p7DeathEffectDuration : 0;
        this.syncP7MotionOffsets(scene);
        this.syncP7LEffectRenderState(scene);
        scene.battleP7ActorEffectVisible = this.p7Phase == 1 && this.p7ActorAnimation != null && this.p7ActorAnimation.started() && !this.p7ActorAnimation.stopped();
        scene.battleP7ActorEffectOnPlayerSide = scene.battleP7ActorEffectVisible && this.p7ActorAnimation.playerSide;
        scene.battleP7ActorEffectSourceId = scene.battleP7ActorEffectVisible ? this.p7ActorAnimation.sourceEffectId : -1;
        scene.battleP7ActorEffectSpriteId = scene.battleP7ActorEffectVisible ? this.p7ActorAnimation.spriteId : -1;
        scene.battleP7ActorEffectState = scene.battleP7ActorEffectVisible ? this.p7ActorAnimation.state : 0;
        scene.battleP7ActorEffectCursor = scene.battleP7ActorEffectVisible ? this.p7ActorAnimation.cursor() : 0;
        scene.battleP7DamageVisible = this.p7Phase == 2 && this.p7DamageTextActive();
        scene.battleP7DamageText = scene.battleP7DamageVisible && this.p7AttackHit ? "-" + this.p7Damage : "";
        scene.battleP7DamageCritical = scene.battleP7DamageVisible && this.p7AttackHit && this.p7DamageResult != null && this.p7DamageResult.critFlag == 1;
        scene.battleP7DebuffText = scene.battleP7DamageVisible && this.p7AttackHit ? this.p7DebuffText() : "";
        scene.battleP7MissText = scene.battleP7DamageVisible && !this.p7AttackHit ? "N\u00e9 tr\u00e1nh" : "";
        scene.battleP7PostEffectVisible = this.p7Phase == 3 && !this.p7PostEffectText.isEmpty();
        scene.battleP7PostEffectPlayerSide = this.p7PostEffectPlayerSide;
        scene.battleP7PostEffectText = scene.battleP7PostEffectVisible ? this.p7PostEffectText : "";
        boolean bl3 = bl = this.p7Phase == 1 && (this.p7SpecialType == 9 || this.p7SpecialType == 1 || this.p7SpecialType == 7 || this.p7SpecialType == 8 || this.p7SpecialType == 12) && this.p7SpecialActive && this.p7SpecialTicks <= this.p7CurrentEffectDuration();
        if (bl) {
            scene.battleP7Ticks = Math.max(0, this.p7SpecialTicks - 1);
        }
        scene.battleP7SpecialVisible = bl;
        scene.battleP7SpecialOnPlayerSide = scene.battleP7EffectOnPlayerSide;
        scene.battleP7SpecialType = bl ? this.p7SpecialType : -1;
        scene.battleP7SpecialAlpha = bl && this.p7SpecialType == 9 ? this.p7SpeffectRow[1] : 0;
        scene.battleP7SpecialRed = bl && this.p7SpecialType == 9 ? this.p7SpeffectRow[2] : 0;
        scene.battleP7SpecialGreen = bl && this.p7SpecialType == 9 ? this.p7SpeffectRow[3] : 0;
        scene.battleP7SpecialBlue = bl && this.p7SpecialType == 9 ? this.p7SpeffectRow[4] : 0;
        scene.battleP7SpecialDuration = bl ? this.p7CurrentEffectDuration() : 0;
        scene.battleP7SpecialInterval = bl && this.p7SpecialType == 9 && this.p7SpeffectRow.length >= 8 ? Math.max(1, this.p7SpeffectRow[7]) : 1;
        scene.battleP7SpecialTextureId = bl && this.p7SpecialType == 1 && this.p7SpeffectRow.length >= 4 ? this.p7SpeffectRow[3] : -1;
        scene.battleP7SpecialBlendMode = bl && this.p7SpecialType == 1 && this.p7SpeffectRow.length >= 5 ? this.p7SpeffectRow[4] : 0;
        scene.battleP7SpecialScrollMode = bl && this.p7SpecialType == 1 && this.p7SpeffectRow.length >= 6 ? this.p7SpeffectRow[5] : 0;
        short[] sArray = scene.battleP7SpecialRow = bl ? Arrays.copyOf(this.p7SpeffectRow, this.p7SpeffectRow.length) : new short[]{};
        scene.battleRainbowSkillAnimation = this.p7Phase == 1 && this.p7RainbowSkillAnimation != null ? this.p7RainbowSkillAnimation.view(this.p7Target == this.player ? 1 : 0, this.p7Target == this.player, this.p7Attacker == this.player ? 1 : 0, this.p7Attacker == this.player) : RainbowSkillAnimationView.EMPTY;
    }

    private void clearP7RenderState(VqsvGameRuntime.Scene scene) {
        scene.battleP7Phase = 0;
        scene.battleP7Ticks = 0;
        scene.battleP7EffectAnimState = -1;
        scene.battleP7EffectAnimCursor = 0;
        scene.battleP7BaseHiddenPlayerSide = this.p7KoBaseHiddenPlayerSide;
        scene.battleP7BaseHiddenEnemySide = this.p7KoBaseHiddenEnemySide;
        scene.battleP7BaseStatePlayerSide = 0;
        scene.battleP7BaseStateEnemySide = 0;
        scene.battleP7BaseCursorPlayerSide = -1;
        scene.battleP7BaseCursorEnemySide = -1;
        scene.battleP7PlayerOffsetX = 0;
        scene.battleP7PlayerOffsetY = 0;
        scene.battleP7EnemyOffsetX = 0;
        scene.battleP7EnemyOffsetY = 0;
        scene.battleP7DeathEffectVisible = false;
        scene.battleP7DeathEffectPlayerSide = false;
        scene.battleP7DeathEffectSpriteId = -1;
        scene.battleP7DeathEffectTick = 0;
        scene.battleP7DeathEffectDuration = 0;
        scene.battleLVisible = false;
        scene.battleLPlayerSide = false;
        scene.battleLDrawAfter = false;
        scene.battleLType = -1;
        scene.battleLSpriteId = -1;
        scene.battleLFrame = 0;
        scene.battleLDirection = 0;
        scene.battleLRow = new short[0];
        scene.battleP7ActorEffectVisible = false;
        scene.battleP7ActorEffectOnPlayerSide = false;
        scene.battleP7ActorEffectSourceId = -1;
        scene.battleP7ActorEffectSpriteId = -1;
        scene.battleP7DamagePlayerSide = false;
        scene.battleP7ActorEffectState = 0;
        scene.battleP7ActorEffectCursor = 0;
        scene.battleP7DamageVisible = false;
        scene.battleP7DamageText = "";
        scene.battleP7DamageCritical = false;
        scene.battleP7DebuffText = "";
        scene.battleP7MissText = "";
        scene.battleP7PostEffectVisible = false;
        scene.battleP7PostEffectPlayerSide = false;
        scene.battleP7PostEffectText = "";
        scene.battleP7SpecialVisible = false;
        scene.battleP7SpecialOnPlayerSide = false;
        scene.battleP7SpecialType = -1;
        scene.battleP7SpecialAlpha = 0;
        scene.battleP7SpecialRed = 0;
        scene.battleP7SpecialGreen = 0;
        scene.battleP7SpecialBlue = 0;
        scene.battleP7SpecialDuration = 0;
        scene.battleP7SpecialInterval = 1;
        scene.battleP7SpecialTextureId = -1;
        scene.battleP7SpecialBlendMode = 0;
        scene.battleP7SpecialScrollMode = 0;
        scene.battleP7SpecialRow = new short[0];
        scene.battleRainbowSkillAnimation = RainbowSkillAnimationView.EMPTY;
    }

    private void syncP7MotionOffsets(VqsvGameRuntime.Scene scene) {
        scene.battleP7PlayerOffsetX = 0;
        scene.battleP7PlayerOffsetY = 0;
        scene.battleP7EnemyOffsetX = 0;
        scene.battleP7EnemyOffsetY = 0;
    }

    private String p7DebuffText() {
        if (this.p7DamageResult == null || this.p7DamageResult.appliedDebuffId < 0) {
            return "";
        }
        BattleEffectRow battleEffectRow = VqsvBattleTables.instance().effect(1, this.p7DamageResult.appliedDebuffId);
        return battleEffectRow == null ? "" : battleEffectRow.name("");
    }

    private void applyP7PostSkillEffects(VqsvGameRuntime.Scene scene) {
        if (this.p7PostEffectApplied) {
            return;
        }
        this.p7PostEffectApplied = true;
        if (this.p7Buff12SecondaryHit || this.p7ControlledSelfHit) {
            return;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.p7SkillId);
        if (battleSkillRow == null || this.p7Attacker == null) {
            return;
        }
        if (battleSkillRow.unifiedV5() && battleSkillRow.powerPercent == 0) {
            UnifiedSkillMechanics.NoDamageResult noDamageResult = UnifiedSkillMechanics.resolveNoDamage(this.p7Attacker, this.p7Target, battleSkillRow.unified, n -> this.projectBattleHealing(this.p7Attacker, this.p7Target, n), new PetTraitStatusAttemptBridge(this.traitProjection, this.p7Attacker, this.traitSlot(this.p7Attacker), this.p7Target, this.traitSlot(this.p7Target), this.turn, 0));
            if (noDamageResult.healing > 0) {
                this.traitProjection.afterHealing(noDamageResult.target, this.traitSlot(noDamageResult.target), this.turn);
                this.p7PostEffectText = "+" + noDamageResult.healing;
                this.p7PostEffectPlayerSide = noDamageResult.target == this.player;
            } else if (noDamageResult.statusApplied) {
                this.p7PostEffectText = battleSkillRow.name("");
                this.p7PostEffectPlayerSide = noDamageResult.target == this.player;
            }
            scene.session.story.trace().add("UNIFIED-V5 C\u1ea7u V\u1ed3ng no-damage Skill key=" + battleSkillRow.stableKey + " heal=" + noDamageResult.healing + " status=" + noDamageResult.statusApplied + " target=" + (noDamageResult.target == null ? "none" : this.unitName(noDamageResult.target)));
            return;
        }
        BattleUnit.setRandomTrace(BATTLE_RANDOM, scene.session.story.trace(), "battle.P7.skill" + this.p7SkillId);
        if (battleSkillRow.lietHoaUnifiedV5() && LietHoaSkillMechanics.ownsPostDamageHealing(this.p7SkillId)) {
            int n2 = LietHoaSkillMechanics.requestedPostDamageHealing(this.p7Attacker, this.p7SkillId, this.p7AttackHit, this.p7CommittedDamage);
            int n3 = this.p7Attacker.hp();
            int n4 = n2 <= 0 ? 0 : this.projectBattleHealing(this.p7Attacker, this.p7Attacker, n2);
            this.p7Attacker.heal(n4);
            int n5 = Math.max(0, this.p7Attacker.hp() - n3);
            if (n5 > 0) {
                this.traitProjection.afterHealing(this.p7Attacker, this.traitSlot(this.p7Attacker), this.turn);
                this.p7PostEffectText = "+" + n5;
                this.p7PostEffectPlayerSide = this.p7Attacker == this.player;
            }
            this.applyP7SourcePostDamageModifiersFromPlan(scene);
            BattleUnit.clearRandomTrace();
            scene.session.story.trace().add("UNIFIED-V5 Li\u1ec7t H\u1ecfa post-damage healing skill=" + this.p7SkillId + " hit=" + this.p7AttackHit + " committedDamage=" + this.p7CommittedDamage + " requested=" + n2 + " healed=" + n5);
            return;
        }
        boolean bl = (this.p7SkillId == 52 || this.p7SkillId == 58) && this.sourceP7LeechRollPassed(scene);
        int n6 = this.p7Attacker.hp();
        BattleActionEngine.PostSkillResolutionPlan postSkillResolutionPlan = BATTLE_ACTION_ENGINE.planPostSkillResolution(new BattleActionEngine.PostSkillResolutionInput(this.p7SkillId, battleSkillRow.effectId, battleSkillRow.effectMode, battleSkillRow.chanceOrParam, this.p7Attacker.sourceBaseAttackForCurrentTarget(), this.p7Damage, bl, this.p7Target != null && this.p7Target.alive(), this.p7AttackHit));
        if (postSkillResolutionPlan.noDamageDebuff) {
            this.applyP7NoDamageDebuffProducer(scene, battleSkillRow);
        }
        int n7 = postSkillResolutionPlan.heal;
        int n8 = postSkillResolutionPlan.buffId;
        BattleUnit battleUnit = null;
        switch (postSkillResolutionPlan.buffOwner) {
            case ATTACKER: {
                battleUnit = this.p7Attacker;
                break;
            }
            case TARGET: {
                battleUnit = this.p7Target;
                break;
            }
            case NONE: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported post-skill buff owner " + String.valueOf((Object)postSkillResolutionPlan.buffOwner));
            }
        }
        if (n7 > 0 && this.p7Attacker != null) {
            n7 = this.projectBattleHealing(this.p7Attacker, this.p7Attacker, n7);
            this.p7Attacker.heal(n7);
            this.traitProjection.afterHealing(this.p7Attacker, this.traitSlot(this.p7Attacker), this.turn);
        }
        int n9 = 0;
        if (n8 >= 0 && battleUnit != null) {
            Object object;
            int n10;
            int n11 = n10 = this.p7SkillId == 64 && this.p7Attacker != null ? (int)this.p7Attacker.selectedTargetSlot : -1;
            if (postSkillResolutionPlan.copyTargetBuffs && this.p7Attacker != null && this.p7Target != null) {
                this.p7Attacker.copySourceBuffsFrom(this.p7Target, n10, this.p7SkillId);
                n9 = 0;
            } else {
                object = battleUnit;
                n9 = ((BattleUnit)object).applySourceBuff(n8, n10, this.p7SkillId, arg_0 -> this.lambda$applyP7PostSkillEffects$1((BattleUnit)object, arg_0));
                if (n9 > 0) {
                    this.traitProjection.afterHealing((BattleUnit)object, this.traitSlot((BattleUnit)object), this.turn);
                }
            }
            object = VqsvBattleTables.instance().effect(0, n8);
            this.p7PostEffectText = n9 > 0 ? "+" + n9 : (object == null ? "" : object.name(""));
            this.p7PostEffectPlayerSide = battleUnit == this.player;
        }
        this.applyP7SourcePostDamageModifiersFromPlan(scene);
        BattleUnit.clearRandomTrace();
        if (this.p7Attacker.hp() < n6) {
            this.p7PostEffectText = "-" + (n6 - this.p7Attacker.hp());
            this.p7PostEffectPlayerSide = this.p7Attacker == this.player;
        } else if (this.p7PostEffectText.isEmpty() && n7 > 0) {
            this.p7PostEffectText = "+" + n7;
            boolean bl2 = this.p7PostEffectPlayerSide = this.p7Attacker == this.player;
        }
        if (!this.p7PostEffectText.isEmpty()) {
            scene.session.story.trace().add("PORTED/PARTIAL battle P7 game.d.q postEffect skill=" + this.p7SkillId + " text=" + this.p7PostEffectText + " selfTarget=" + postSkillResolutionPlan.sourceTargetSelf + " owner=" + (this.p7PostEffectPlayerSide ? "player" : "enemy") + " heal=" + n7 + " buffId=" + n8 + " buffHeal=" + n9 + " leechRollPassed=" + bl);
        }
    }

    private void applyP7NoDamageDebuffProducer(VqsvGameRuntime.Scene scene, BattleSkillRow battleSkillRow) {
        if (this.p7Attacker == null || this.p7Target == null || battleSkillRow == null || battleSkillRow.effectMode != 2 || battleSkillRow.effectId < 0) {
            return;
        }
        BattlePendingDebuff battlePendingDebuff = VqsvBattleEffectLogic.planTargetDebuff(this.p7Attacker, this.p7Target, this.p7SkillId, battleSkillRow.effectId, battleSkillRow.chanceOrParam, 0, new PetTraitStatusAttemptBridge(this.traitProjection, this.p7Attacker, this.traitSlot(this.p7Attacker), this.p7Target, this.traitSlot(this.p7Target), this.turn, 0));
        if (battlePendingDebuff == null) {
            scene.session.story.trace().add("INTENTIONAL battle P7 no-damage debuff producer blocked skill=" + this.p7SkillId + " debuffId=" + battleSkillRow.effectId + " chance=" + battleSkillRow.chanceOrParam + " targetBuff14=" + this.p7Target.hasBuff(14) + " sourceDeviation=GAMEPLAY_FIXED zero-power table debuff now applies through postEffect");
            return;
        }
        battlePendingDebuff.commit();
        BattleTargetTrace.emit(scene.session.story.trace(), "1V1_DEBUFF_APPLIED", this.turn, this.p7SkillId, battleSkillRow.effectId, this.p7Attacker, this.p7Target, this.p7Target, false);
        BattleEffectRow battleEffectRow = VqsvBattleTables.instance().effect(1, battleSkillRow.effectId);
        this.p7PostEffectText = battleEffectRow == null ? "" : battleEffectRow.name("");
        this.p7PostEffectPlayerSide = this.p7Target == this.player;
        scene.session.story.trace().add("INTENTIONAL battle P7 no-damage debuff producer applied skill=" + this.p7SkillId + " debuffId=" + battleSkillRow.effectId + " chance=" + battleSkillRow.chanceOrParam + " duration=" + this.p7Target.debuffSlots[battleSkillRow.effectId][0] + " value=" + this.p7Target.debuffSlots[battleSkillRow.effectId][1] + " target=" + this.unitName(this.p7Target) + " unifiedOwner=typed-action-status");
    }

    private boolean sourceP7LeechRollPassed(VqsvGameRuntime.Scene scene) {
        int n = SOURCE_RANDOM.a("battle.P7.skill52_58.leechGate", 100, scene.session.story.trace());
        boolean bl = BATTLE_ACTION_ENGINE.passesInclusiveRoll(n, 30);
        scene.session.story.trace().add("PORTED/PARTIAL battle P7 source aa skill=" + this.p7SkillId + " roll=" + n + " passed=" + bl + " hit=" + this.p7AttackHit + " source=game.d case7 sets aa before miss gate; game.d.q checks aa only");
        return bl;
    }

    private int sourceHeldItem8LeechRoll(VqsvGameRuntime.Scene scene, int n) {
        int n2 = SOURCE_RANDOM.a("battle.P7.heldItem8.leechGate", 100, scene.session.story.trace());
        boolean bl = BATTLE_ACTION_ENGINE.passesInclusiveRoll(n2, n);
        scene.session.story.trace().add("PORTED battle P7 held item8 leech roll=" + n2 + " chance=" + n + " passed=" + bl + " damage=" + this.p7Damage + " source=game.d.q h.f((byte)8) aq.c[3][8][5]");
        return n2;
    }

    private void applyP7SourcePostDamageModifiersFromPlan(VqsvGameRuntime.Scene scene) {
        int n;
        if (this.p7ControlledSelfHit) {
            return;
        }
        if (!this.p7AttackHit) {
            return;
        }
        if (this.p7Attacker == null || this.p7Target == null) {
            return;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.p7SkillId);
        if (battleSkillRow == null || battleSkillRow.targetSide != 0) {
            return;
        }
        BattleUnit battleUnit = this.p7Attacker;
        BattleUnit battleUnit2 = this.p7Target;
        boolean bl = battleUnit.hasSourceFormStatus(8);
        int n2 = bl ? battleUnit.sourceHeldItemParam(8, 5, 0) : 0;
        int n3 = bl ? this.sourceHeldItem8LeechRoll(scene, n2) : Integer.MAX_VALUE;
        int n4 = bl ? battleUnit.sourceHeldItemParam(8, 6, 0) : 0;
        boolean bl2 = this.p7TargetHadBuff2;
        int n5 = this.p7TargetBuff2Percent;
        boolean bl3 = this.p7TargetHadBuff5;
        int n6 = bl3 ? SOURCE_RANDOM.a("battle.P7.buff5", 100, scene.session.story.trace()) : Integer.MAX_VALUE;
        int n7 = bl3 && BATTLE_ACTION_ENGINE.passesExactRoll(n6, this.p7TargetBuff5Chance) ? this.p7CommittedDamage : 0;
        BattleActionEngine.PostDamageModifierPlan postDamageModifierPlan = BATTLE_ACTION_ENGINE.planPostDamageModifiers(new BattleActionEngine.PostDamageModifierInput(this.p7AttackHit, battleSkillRow.targetSide == 0, bl, this.p7Damage, this.p7CommittedDamage, n3, n2, n4, bl2, n5, bl3, n7));
        if (postDamageModifierPlan.heldItem8Leech) {
            n = battleUnit.hp();
            int n8 = this.projectBattleHealing(battleUnit, battleUnit, postDamageModifierPlan.heldItem8Heal);
            battleUnit.heal(n8);
            this.traitProjection.afterHealing(battleUnit, this.traitSlot(battleUnit), this.turn);
            scene.session.story.trace().add("PORTED battle P7 held item8 heal hp=" + n + "->" + battleUnit.hp() + " heal=" + n8 + " sourceHeal=" + postDamageModifierPlan.heldItem8Heal + " percent=" + n4 + " damage=" + this.p7Damage + " source=game.d.q d2.h.l(Z[0]*aq.c[3][8][6]/100)");
        }
        if (postDamageModifierPlan.applyBuff2Reflect) {
            n = battleUnit.hp();
            if (postDamageModifierPlan.buff2Reflect > 0) {
                this.commitTraitProjectedDamage(battleUnit2, battleUnit, postDamageModifierPlan.buff2Reflect, PetTraitDamageKind.REFLECT);
            }
            scene.session.story.trace().add("PORTED battle P7 buff2 Kinh Cuc reflect damage=" + this.p7Damage + " percent=" + n5 + " reflect=" + postDamageModifierPlan.buff2Reflect + " attackerHp=" + n + "->" + battleUnit.hp() + " source=game.d.q Z[0]*target.v[2][2]/100");
        }
        if (postDamageModifierPlan.applyBuff5Reflect) {
            n = battleUnit.hp();
            if (postDamageModifierPlan.buff5Reflect > 0) {
                this.commitTraitProjectedDamage(battleUnit2, battleUnit, postDamageModifierPlan.buff5Reflect, PetTraitDamageKind.REFLECT);
            }
            scene.session.story.trace().add("PORTED battle P7 buff5 Vo hinh reflect stored=" + postDamageModifierPlan.buff5Reflect + " attackerHp=" + n + "->" + battleUnit.hp() + " chance=" + battleUnit2.buffSlots[5][1] + " source=game.d.q target.m(5) attacker.K[5]");
        }
    }

    private void tickP7LEffect(VqsvGameRuntime.Scene scene) {
        if (this.p7LEffectActive) {
            ++this.p7LEffectTicks;
            if (this.p7LEffectTicks >= this.p7LEffectFrameCount()) {
                this.p7LEffectActive = false;
                scene.session.story.trace().add("PORTED/PARTIAL battle state1 L complete species=" + this.p7Attacker.speciesId + " speffect=" + this.p7LEffectSpeffectId);
            }
            return;
        }
        if (this.p7Attacker == null || this.unitVisualId(this.p7Attacker) < 0 || this.p7BaseStateFor(this.p7Attacker == this.player) != 1) {
            return;
        }
        int n = this.state1LEffectSpeffectId(this.p7Attacker.speciesId);
        if (n < 0) {
            return;
        }
        int n2 = this.p7BaseCursor(scene, this.p7Attacker == this.player);
        if (n2 != 1) {
            return;
        }
        this.p7LEffectRow = VqsvBattleAnimationTables.instance().speffectRow(n);
        if (this.p7LEffectRow.length == 0) {
            return;
        }
        this.p7LEffectActive = true;
        this.p7LEffectPlayerSide = this.p7Attacker == this.player;
        this.p7LEffectDrawAfter = this.p7Attacker.speciesId == 10;
        this.p7LEffectTicks = 0;
        this.p7LEffectSpeffectId = n;
        scene.session.story.trace().add("PORTED/PARTIAL battle state1 L start species=" + this.p7Attacker.speciesId + " visual=" + this.unitVisualId(this.p7Attacker) + " speffect=" + n + " row=" + Arrays.toString(this.p7LEffectRow) + " cursor=" + n2 + " drawAfter=" + this.p7LEffectDrawAfter);
    }

    private void syncP7LEffectRenderState(VqsvGameRuntime.Scene scene) {
        boolean bl;
        scene.battleLVisible = bl = this.p7LEffectActive && this.p7LEffectRow.length > 0 && this.p7Phase == 1;
        scene.battleLPlayerSide = bl && this.p7LEffectPlayerSide;
        scene.battleLDrawAfter = bl && this.p7LEffectDrawAfter;
        scene.battleLType = bl ? this.p7LEffectRow[0] : -1;
        scene.battleLSpriteId = bl && this.p7Attacker != null ? this.unitVisualId(this.p7Attacker) : -1;
        scene.battleLFrame = bl ? Math.max(0, Math.min(this.p7LEffectFrameCount() - 1, this.p7LEffectTicks)) : 0;
        scene.battleLDirection = 0;
        scene.battleLRow = bl ? Arrays.copyOf(this.p7LEffectRow, this.p7LEffectRow.length) : new short[]{};
    }

    private int p7BaseStateFor(boolean bl) {
        return bl ? this.p7BaseStatePlayerSide : this.p7BaseStateEnemySide;
    }

    private int p7BaseCursor(VqsvGameRuntime.Scene scene, boolean bl) {
        BattleUnit battleUnit;
        BattleUnit battleUnit2 = battleUnit = bl ? this.player : this.enemy;
        if (battleUnit == null || this.unitVisualId(battleUnit) < 0) {
            return -1;
        }
        int n = bl ? this.p7BaseStateStartTickPlayerSide : this.p7BaseStateStartTickEnemySide;
        return this.battleSpriteCursor(this.unitVisualId(battleUnit), this.p7BaseStateFor(bl), scene.battleAnimationTick - n);
    }

    private int p7LEffectFrameCount() {
        if (this.p7LEffectRow.length < 3) {
            return 0;
        }
        short s = this.p7LEffectRow[0];
        if (s == 11 || s == 14 || s == 15) {
            int n = Math.max(1, this.p7LEffectRow[1]);
            int n2 = 2 + (n - 1 << 2);
            return n2 + 1 < this.p7LEffectRow.length ? Math.max(1, this.p7LEffectRow[n2 + 1]) : 1;
        }
        if (s == 12) {
            return this.p7LEffectRow.length > 5 ? Math.max(1, this.p7LEffectRow[5]) : 1;
        }
        if (s == 13) {
            int n = Math.max(1, this.p7LEffectRow[1]);
            int n3 = 2 + n;
            return n3 + 1 < this.p7LEffectRow.length ? Math.max(1, this.p7LEffectRow[n3 + 1]) : 1;
        }
        return 1;
    }

    private int state1LEffectSpeffectId(int n) {
        switch (n) {
            case 0: {
                return 27;
            }
            case 10: {
                return 28;
            }
            case 91: {
                return 26;
            }
            case 92: {
                return 25;
            }
            case 97: 
            case 98: {
                return 23;
            }
            case 62: {
                return 24;
            }
            case 75: {
                return 20;
            }
            case 87: {
                return 21;
            }
        }
        return -1;
    }

    private int battleSpriteCursor(int n, int n2, int n3) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        spriteAnimator.setState(Math.max(0, n2));
        return spriteAnimator.cursorAtElapsedTick(n3);
    }

    private boolean tickWin(VqsvGameRuntime.Scene scene) {
        int n;
        if (this.countdown()) {
            return false;
        }
        if (this.tickWinExpLevelUp(scene)) {
            return false;
        }
        scene.battleResultIndex = n = BATTLE_OUTCOME_ENGINE.winResultIndex(this.isBunnyCaptureBattle(), this.forcedResultIndex, this.catchCaught, this.captureSuccessResultIndex);
        scene.battleBranchTarget = VqsvBattleRuntime.BATTLE_FLOW_ENGINE.decideBranch((BattleFlowEngine.BranchInput)new BattleFlowEngine.BranchInput((int)scene.battleResultIndex, (int[])this.branchTargets)).branchTarget;
        this.resolveNpcVictoryReward(scene);
        this.persistActivePlayerPet(scene, "P8 win");
        scene.battleLevelUpView = VqsvBattleLevelUpView.EMPTY;
        this.syncRenderState(scene, this.battleWinLog());
        scene.session.story.trace().add("PORTED/PARTIAL battle P8 resultIndex=" + scene.battleResultIndex + " branch=" + scene.battleBranchTarget + " playerHp=" + this.player.hp() + "/" + this.playerRender.maxHp + " enemyHp=" + this.enemy.hp() + "/" + this.enemyRender.maxHp);
        this.enterState(scene, BattleRuntimeState.EXIT_FADE, scene.battleLog, 12);
        return false;
    }

    private boolean tickWinExpLevelUp(VqsvGameRuntime.Scene scene) {
        int n;
        if (!this.expPrepared) {
            this.prepareWinExp(scene);
        }
        if (!this.expEligible || this.expCurrentPet == null || this.expCurrentUnit == null) {
            return false;
        }
        BattleUnit battleUnit = this.expCurrentUnit;
        if (this.expLearningSkill) {
            return this.tickLevelUpSkillLearn(scene, battleUnit);
        }
        if (this.expLevelUpPending && !this.expLevelUpApplied) {
            this.expOldStats = battleUnit.sourceVisibleStats();
            n = battleUnit.level;
            battleUnit.sourceLevelUpOnce();
            EvolutionCandidate evolutionCandidate = this.produceSourceEvolutionQueue(scene, battleUnit);
            this.expNewStats = battleUnit.sourceVisibleStats();
            this.expDisplayValue = Math.min(battleUnit.exp, battleUnit.nextLevelEnergy());
            this.expLevelUpApplied = true;
            this.expLearnSkillIds = battleUnit.sourceLearnCandidateSkillIdsBetween(n, battleUnit.level);
            this.expLearnSkillIndex = 0;
            this.expHoldTicks = 40;
            this.syncExpPetAfterExp(scene, battleUnit);
            scene.session.story.trace().add("PORTED/PARTIAL battle P22 game.h.an/ao levelUp species=" + battleUnit.speciesId + " level=" + battleUnit.level + " jIndex=" + this.expDisplayIndex + "/" + this.sourceExpDisplay.size() + " exp=" + battleUnit.exp + "/" + battleUnit.nextLevelEnergy() + " oldStats=" + Arrays.toString(this.expOldStats) + " newStats=" + Arrays.toString(this.expNewStats) + " learnSkills=" + Arrays.toString(this.expLearnSkillIds) + " evolutionQueue=" + (evolutionCandidate == null ? "none" : "created") + " evolution-ui/effect=" + (evolutionCandidate == null ? "not-required" : "QUEUED source type10 presentation"));
        }
        if (this.expLevelUpApplied) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.LEVEL_UP;
            scene.battleLevelUpView = this.levelUpView(scene, battleUnit, true);
            if (scene.key0 || this.expHoldTicks-- <= 0) {
                scene.key0 = false;
                BattleOutcomeEngine.ExpCompletionOutcome expCompletionOutcome = BATTLE_OUTCOME_ENGINE.decideExpCompletion(this.expLearnSkillIds.length > 0, battleUnit.canSourceLevelUp());
                switch (expCompletionOutcome) {
                    case OPEN_SKILL_LEARN: {
                        this.prepareLevelUpSkillMenu(scene);
                        this.expLearningSkill = true;
                        this.expLevelUpApplied = false;
                        return true;
                    }
                    case LEVEL_AGAIN: {
                        this.expLevelUpApplied = false;
                        this.expLevelUpPending = true;
                        return true;
                    }
                    case FINISH_PET: {
                        return this.finishCurrentExpPet(scene, "P8 levelUp");
                    }
                }
                throw new IllegalStateException("Unsupported EXP completion outcome " + String.valueOf((Object)expCompletionOutcome));
            }
            return true;
        }
        if (this.expInitialFramePending) {
            this.expInitialFramePending = false;
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.LEVEL_UP;
            scene.battleLevelUpView = this.levelUpView(scene, battleUnit, false);
            scene.session.story.trace().add("PORTED battle P8 game.h.a initial render before game.h.am exp=" + this.expDisplayValue + "/" + battleUnit.nextLevelEnergy() + " jIndex=" + this.expDisplayIndex + "/" + this.sourceExpDisplay.size());
            return true;
        }
        n = Math.min(battleUnit.exp, battleUnit.nextLevelEnergy());
        if (scene.key0 && this.expDisplayValue < n) {
            scene.key0 = false;
            this.expDisplayValue = n;
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.LEVEL_UP;
            scene.battleLevelUpView = this.levelUpView(scene, battleUnit, false);
            scene.session.story.trace().add("PORTED battle P8 game.h.am confirm fast-forward exp=" + this.expDisplayValue + "/" + battleUnit.nextLevelEnergy() + " jIndex=" + this.expDisplayIndex + "/" + this.sourceExpDisplay.size());
            return true;
        }
        this.expDisplayValue = Math.min(n, this.expDisplayValue + 8);
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.LEVEL_UP;
        scene.battleLevelUpView = this.levelUpView(scene, battleUnit, false);
        if (this.expDisplayValue >= n) {
            if (battleUnit.canSourceLevelUp()) {
                this.expLevelUpPending = true;
                return true;
            }
            if (scene.key0 || this.expHoldTicks++ >= 10) {
                scene.key0 = false;
                return this.finishCurrentExpPet(scene, "P8 exp");
            }
        }
        return true;
    }

    private boolean tickLevelUpSkillLearn(VqsvGameRuntime.Scene scene, BattleUnit battleUnit) {
        if (this.expReplacingSkill) {
            return this.tickLevelUpSkillReplacement(scene, battleUnit);
        }
        if (this.expLearningDeclineConfirm) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
            if (scene.keyBack) {
                scene.keyBack = false;
                this.expLearningDeclineConfirm = false;
                VqsvBattleRuntime.clearSourceWarmText(scene);
                this.prepareLevelUpSkillMenu(scene);
                return true;
            }
            if (!scene.key0) {
                return true;
            }
            scene.key0 = false;
            VqsvBattleRuntime.clearSourceWarmText(scene);
            this.expLearningDeclineConfirm = false;
            scene.session.story.trace().add("UNIFIED-V5 battle give up Skill confirmed skill=" + this.currentExpLearnSkillId() + " queue=" + this.expLearnSkillIndex + "/" + this.expLearnSkillIds.length);
            return this.finishLevelUpSkillLearning(scene, battleUnit, "P23 give up skill");
        }
        if (this.expLearningConfirm) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
            if (scene.keyBack) {
                scene.keyBack = false;
                this.expLearningConfirm = false;
                VqsvBattleRuntime.clearSourceWarmText(scene);
                this.prepareLevelUpSkillMenu(scene);
                return true;
            }
            if (scene.key0) {
                scene.key0 = false;
                VqsvBattleRuntime.clearSourceWarmText(scene);
                if (!battleUnit.hasFreeSkillSlot()) {
                    this.expLearningConfirm = false;
                    this.expReplacingSkill = true;
                    this.expReplaceConfirm = false;
                    this.expReplaceIncomingSkill = this.expSelectedLearnSkill;
                    this.prepareEquippedSkillReplacementMenu(scene, battleUnit);
                    scene.session.story.trace().add("UNIFIED-V5 battle Skill replace opened incoming=" + this.expReplaceIncomingSkill + " equipped=" + Arrays.toString(scene.battleSkillIds));
                    return true;
                }
                boolean bl = battleUnit.learnSourceSkill(this.expSelectedLearnSkill);
                this.syncExpPetAfterExp(scene, battleUnit);
                scene.session.story.trace().add("PORTED/PARTIAL battle P23 game.h.aq learn skill=" + this.expSelectedLearnSkill + " learned=" + bl + " skills=" + Arrays.toString(Arrays.copyOf(battleUnit.skillIds, (int)battleUnit.skillCount)));
                return this.finishLevelUpSkillLearning(scene, battleUnit, "P23 learn skill");
            }
            return true;
        }
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE_SKILL;
        MenuAction menuAction = this.handleSkillInput(scene);
        if (menuAction == MenuAction.BACK) {
            int n = this.currentExpLearnSkillId();
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
            String string = battleSkillRow == null ? "Skill " + n : battleSkillRow.name("Skill " + n);
            scene.battleWarningTitle = "T\u1eeb b\u1ecf h\u1ecdc " + string + "?";
            scene.battleWarningPrompt = "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c";
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
            scene.battleMsgWarm = VqsvMsgWarmView.of(scene.battleWarningTitle, scene.battleWarningPrompt);
            this.syncNoticeRenderState(scene);
            scene.text = TextBox.msgWarm(scene.battleWarningTitle, scene.battleWarningPrompt);
            this.expLearningDeclineConfirm = true;
            return true;
        }
        if (menuAction != MenuAction.CONFIRM) {
            this.syncRenderState(scene, "C\u00f3 th\u1ec3 h\u1ecdc t\u1eadp k\u1ef9 n\u0103ng m\u1edbi");
            return true;
        }
        if (scene.battleSkillIds.length == 0) {
            this.expLearningSkill = false;
            return true;
        }
        int n = Math.max(0, Math.min(scene.battleSkillIndex, scene.battleSkillIds.length - 1));
        this.expSelectedLearnSkill = scene.battleSkillIds[n];
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.expSelectedLearnSkill);
        scene.battleWarningTitle = "H\u1ecdc t\u1eadp" + (String)(battleSkillRow == null ? "Skill " + this.expSelectedLearnSkill : battleSkillRow.name("Skill " + this.expSelectedLearnSkill));
        scene.battleWarningPrompt = "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c";
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
        scene.battleMsgWarm = VqsvMsgWarmView.of(scene.battleWarningTitle, scene.battleWarningPrompt);
        this.syncNoticeRenderState(scene);
        scene.text = TextBox.msgWarm(scene.battleWarningTitle, scene.battleWarningPrompt);
        this.expLearningConfirm = true;
        scene.session.story.trace().add("PORTED/PARTIAL battle P23 game.h.aq confirm prompt skill=" + this.expSelectedLearnSkill + " candidates=" + Arrays.toString(this.expLearnSkillIds));
        return true;
    }

    private boolean tickLevelUpSkillReplacement(VqsvGameRuntime.Scene scene, BattleUnit battleUnit) {
        if (this.expReplaceConfirm) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
            if (scene.keyBack) {
                scene.keyBack = false;
                this.expReplaceConfirm = false;
                if (scene.text != null && scene.text.sourceUiKind == 3) {
                    scene.text = null;
                }
                this.prepareEquippedSkillReplacementMenu(scene, battleUnit);
                return true;
            }
            if (!scene.key0) {
                return true;
            }
            scene.key0 = false;
            if (scene.text != null && scene.text.sourceUiKind == 3) {
                scene.text = null;
            }
            int n = Math.max(0, Math.min(scene.battleSkillIndex, battleUnit.skillIds.length - 1));
            int n2 = battleUnit.skillAt(n);
            boolean bl = battleUnit.replaceSkillAt(n, this.expReplaceIncomingSkill);
            if (bl) {
                this.syncExpPetAfterExp(scene, battleUnit);
            }
            scene.session.story.trace().add("UNIFIED-V5 battle Skill replacement slot=" + n + " old=" + n2 + " new=" + this.expReplaceIncomingSkill + " replaced=" + bl + " skills=" + Arrays.toString(battleUnit.skillIds));
            return this.finishLevelUpSkillLearning(scene, battleUnit, bl ? "P23 replace skill" : "P23 replace rejected");
        }
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE_SKILL;
        MenuAction menuAction = this.handleSkillInput(scene);
        if (menuAction == MenuAction.BACK || scene.keyBack) {
            scene.keyBack = false;
            this.expReplacingSkill = false;
            this.expReplaceConfirm = false;
            this.expReplaceIncomingSkill = -1;
            this.prepareLevelUpSkillMenu(scene);
            scene.session.story.trace().add("UNIFIED-V5 battle Skill replacement back; zero mutation");
            return true;
        }
        if (menuAction != MenuAction.CONFIRM || scene.battleSkillIds.length == 0) {
            this.syncRenderState(scene, "C\u00f3 th\u1ec3 h\u1ecdc t\u1eadp k\u1ef9 n\u0103ng m\u1edbi");
            return true;
        }
        int n = Math.max(0, Math.min(scene.battleSkillIndex, scene.battleSkillIds.length - 1));
        int n3 = scene.battleSkillIds[n];
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n3);
        BattleSkillRow battleSkillRow2 = VqsvBattleTables.instance().skill(this.expReplaceIncomingSkill);
        String string = battleSkillRow == null ? "Skill " + n3 : battleSkillRow.name("Skill " + n3);
        String string2 = battleSkillRow2 == null ? "Skill " + this.expReplaceIncomingSkill : battleSkillRow2.name("Skill " + this.expReplaceIncomingSkill);
        scene.battleWarningTitle = "Thay " + string + " b\u1eb1ng " + string2;
        scene.battleWarningPrompt = "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c";
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
        scene.battleMsgWarm = VqsvMsgWarmView.of(scene.battleWarningTitle, scene.battleWarningPrompt);
        this.syncNoticeRenderState(scene);
        scene.text = TextBox.msgWarm(scene.battleWarningTitle, scene.battleWarningPrompt);
        this.expReplaceConfirm = true;
        return true;
    }

    private void prepareEquippedSkillReplacementMenu(VqsvGameRuntime.Scene scene, BattleUnit battleUnit) {
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE_SKILL;
        scene.battleSkillIndex = 0;
        scene.battleSkillScroll = 0;
        int n = Math.min(battleUnit.skillCount, battleUnit.skillIds.length);
        scene.battleSkillIds = new int[n];
        scene.battleSkillNames = new String[n];
        scene.battleSkillPpLabels = new String[n];
        for (int i = 0; i < n; ++i) {
            int n2 = battleUnit.skillAt(i);
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n2);
            scene.battleSkillIds[i] = n2;
            scene.battleSkillNames[i] = battleSkillRow == null ? "Skill " + n2 : battleSkillRow.name("Skill " + n2);
            int n3 = battleSkillRow == null ? 0 : battleSkillRow.ppMax;
            scene.battleSkillPpLabels[i] = battleUnit.skillPpAt(i) + "/" + n3;
        }
        this.updateSkillScrollAndDescription(scene);
    }

    private boolean finishLevelUpSkillLearning(VqsvGameRuntime.Scene scene, BattleUnit battleUnit, String string) {
        this.expLearningConfirm = false;
        this.expLearningDeclineConfirm = false;
        this.expReplacingSkill = false;
        this.expReplaceConfirm = false;
        this.expSelectedLearnSkill = -1;
        this.expReplaceIncomingSkill = -1;
        ++this.expLearnSkillIndex;
        if (this.expLearnSkillIndex < this.expLearnSkillIds.length) {
            this.prepareLevelUpSkillMenu(scene);
            this.expLearningSkill = true;
            scene.session.story.trace().add("UNIFIED-V5 battle next queued Skill index=" + this.expLearnSkillIndex + " skill=" + this.currentExpLearnSkillId() + " reason=" + string);
            return true;
        }
        this.expLearningSkill = false;
        this.expLearnSkillIds = new int[0];
        this.expLearnSkillIndex = 0;
        if (battleUnit.canSourceLevelUp()) {
            this.expLevelUpPending = true;
            this.expLevelUpApplied = false;
            return true;
        }
        return this.finishCurrentExpPet(scene, string);
    }

    private void prepareLevelUpSkillMenu(VqsvGameRuntime.Scene scene) {
        int[] nArray;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE_SKILL;
        scene.battleSkillIndex = 0;
        scene.battleSkillScroll = 0;
        int n = this.currentExpLearnSkillId();
        if (n < 0) {
            nArray = new int[]{};
        } else {
            int[] nArray2 = new int[1];
            nArray = nArray2;
            nArray2[0] = n;
        }
        scene.battleSkillIds = nArray;
        scene.battleSkillNames = new String[scene.battleSkillIds.length];
        scene.battleSkillPpLabels = new String[scene.battleSkillIds.length];
        for (int i = 0; i < scene.battleSkillIds.length; ++i) {
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(scene.battleSkillIds[i]);
            scene.battleSkillNames[i] = battleSkillRow == null ? "Skill " + scene.battleSkillIds[i] : battleSkillRow.name("Skill " + scene.battleSkillIds[i]);
            scene.battleSkillPpLabels[i] = battleSkillRow == null ? "" : String.valueOf(battleSkillRow.ppMax);
        }
        this.updateSkillScrollAndDescription(scene);
        scene.session.story.trace().add("PORTED/PARTIAL battle P23 game.h.ap choiceskill.ui candidates=" + Arrays.toString(scene.battleSkillIds));
    }

    private int currentExpLearnSkillId() {
        if (this.expLearnSkillIndex < 0 || this.expLearnSkillIndex >= this.expLearnSkillIds.length) {
            return -1;
        }
        return this.expLearnSkillIds[this.expLearnSkillIndex];
    }

    private static void clearSourceWarmText(VqsvGameRuntime.Scene scene) {
        if (scene.text != null && scene.text.sourceUiKind == 3) {
            scene.text = null;
        }
    }

    private void prepareWinExp(VqsvGameRuntime.Scene scene) {
        this.expPrepared = true;
        this.expEligible = BATTLE_OUTCOME_ENGINE.expEligible(new BattleOutcomeEngine.ExpEligibilityInput(this.enemy != null, this.enemy == null ? -1 : this.enemy.hp(), this.player != null, this.player != null, this.isBunnyCaptureBattle()));
        if (!this.expEligible) {
            scene.session.story.trace().add("PORTED/PARTIAL battle P8 EXP skipped eligible=false enemyHp=" + (this.enemy == null ? -1 : this.enemy.hp()) + " bunny=" + this.isBunnyCaptureBattle());
            return;
        }
        if (!scene.session.pets.roster.isEmpty() && this.player != null) {
            BattlePetStateAdapter.persist(scene.session.pets.roster.get(0), this.player);
        }
        this.prepareSourceExpAwards(scene);
        if (this.sourceExpDisplay.isEmpty()) {
            this.expEligible = false;
            scene.session.story.trace().add("PORTED/PARTIAL battle P8 EXP skipped game.d.j empty participants=" + this.sourceExpParticipants.size());
            return;
        }
        this.expDisplayIndex = 0;
        if (!this.selectCurrentExpDisplayPet(scene)) {
            this.expEligible = false;
            return;
        }
        this.expHoldTicks = 0;
    }

    private void resetSourceExpVectors(VqsvGameRuntime.Scene scene) {
        this.sourceExpParticipants.clear();
        this.sourceExpDisplay.clear();
        this.expDisplayIndex = 0;
        this.expCurrentPet = null;
        this.expCurrentUnit = null;
        this.expInitialFramePending = false;
        for (PetState petState : scene.session.pets.roster) {
            petState.sourcePendingExp = 0;
            petState.sourceExpStart = 0;
            petState.sourceExpParticipant = false;
            petState.sourceExpDisplay = false;
        }
        scene.session.story.trace().add("PORTED/PARTIAL battle EXP reset source vectors game.d.x/game.d.j/game.b.B");
    }

    private void addSourceExpParticipant(VqsvGameRuntime.Scene scene, PetState petState, String string) {
        if (petState == null || this.sourceExpParticipants.contains(petState)) {
            return;
        }
        this.sourceExpParticipants.add(petState);
        petState.sourceExpParticipant = true;
        scene.session.story.trace().add("PORTED/PARTIAL battle EXP game.d.x add species=" + petState.speciesId + " level=" + petState.level + " xSize=" + this.sourceExpParticipants.size() + " reason=" + string);
    }

    private void pruneSourceExpVectors(VqsvGameRuntime.Scene scene, String string) {
        PetState petState;
        int n;
        for (n = 0; n < this.sourceExpParticipants.size(); ++n) {
            petState = this.sourceExpParticipants.get(n);
            if (this.sourcePetAlive(scene, petState)) continue;
            petState.sourceExpParticipant = false;
            petState.sourcePendingExp = 0;
            this.sourceExpParticipants.remove(n--);
            scene.session.story.trace().add("PORTED/PARTIAL battle EXP game.d.x remove dead species=" + (petState == null ? -1 : petState.speciesId) + " reason=" + string);
        }
        for (n = 0; n < this.sourceExpDisplay.size(); ++n) {
            petState = this.sourceExpDisplay.get(n);
            if (this.sourcePetAlive(scene, petState)) continue;
            petState.sourceExpDisplay = false;
            petState.sourcePendingExp = 0;
            this.sourceExpDisplay.remove(n--);
            scene.session.story.trace().add("PORTED/PARTIAL battle EXP game.d.j remove dead species=" + (petState == null ? -1 : petState.speciesId) + " reason=" + string);
        }
    }

    /*
     * WARNING - void declaration
     */
    private void prepareSourceExpAwards(VqsvGameRuntime.Scene scene) {
        void var3_6;
        int n;
        Object object;
        this.sourceExpDisplay.clear();
        for (PetState object22 : scene.session.pets.roster) {
            object22.sourceExpDisplay = false;
        }
        this.pruneSourceExpVectors(scene, "P8 prepare");
        if (this.sourceExpParticipants.isEmpty() && !scene.session.pets.roster.isEmpty()) {
            this.addSourceExpParticipant(scene, scene.session.pets.roster.get(0), "P8 fallback active f[0]");
        }
        int n2 = Math.max(1, Math.min(6, this.sourceExpParticipants.size()));
        Object var3_5 = null;
        for (PetState petState : this.sourceExpParticipants) {
            BattleUnit battleUnit = this.sourcePlayerUnit(scene, petState);
            if (!battleUnit.alive()) continue;
            BattleUnit battleUnit2 = battleUnit;
            petState.sourceExpStart = battleUnit.exp;
            boolean bl = battleUnit.hasSourceFormStatus(5);
            int n3 = bl ? this.sourceHeldItemParam(5, 5, 0) : 0;
            object = this.traitProjection.projectExperience(battleUnit, this.traitSlot(battleUnit), this.turn, 0);
            n = BATTLE_OUTCOME_ENGINE.expAward(new BattleOutcomeEngine.ExpAwardInput(this.enemy.level, this.enemyRender.nature, Math.max(1, battleUnit.level), n2, 1000, bl, n3, ((PetTraitEventContexts.ExperienceContext)object).multiplierPercent, ((PetTraitEventContexts.ExperienceContext)object).stackable));
            petState.sourcePendingExp += n;
            this.addSourceExpDisplayPet(petState);
            scene.session.story.trace().add("PORTED/PARTIAL battle P8 game.d.h direct EXP species=" + battleUnit.speciesId + " level=" + battleUnit.level + " enemySpecies=" + this.enemy.speciesId + " enemyLevel=" + this.enemy.level + " award=" + n + " B=" + petState.sourcePendingExp + " expStart=" + petState.sourceExpStart + " participants=" + n2 + " heldItem5Multiplier=" + battleUnit.hasSourceFormStatus(5));
        }
        int n4 = var3_6 == null ? 1 : var3_6.level;
        boolean bl = scene.session.progression.badges.achieved(7);
        for (PetState petState : scene.session.pets.roster) {
            BattleUnit battleUnit;
            if (petState == null || this.sourceExpParticipants.contains(petState) || !(battleUnit = this.sourcePlayerUnit(scene, petState)).alive()) continue;
            object = BATTLE_OUTCOME_ENGINE.decideReserveShare(new BattleOutcomeEngine.ReserveShareInput(bl, battleUnit.hasSourceFormStatus(6)));
            if (((BattleOutcomeEngine.ReserveShareResult)object).outcome == BattleOutcomeEngine.ReserveShareOutcome.SKIP) continue;
            n = ((BattleOutcomeEngine.ReserveShareResult)object).divisor;
            String string = bl ? "game.g.B[7][0]==2" : "heldItem6ReserveShare f(6)";
            petState.sourceExpStart = battleUnit.exp;
            PetTraitEventContexts.ExperienceContext experienceContext = this.traitProjection.projectExperience(battleUnit, this.traitSlot(battleUnit), this.turn, 0);
            int n5 = BATTLE_OUTCOME_ENGINE.expAward(new BattleOutcomeEngine.ExpAwardInput(this.enemy.level, this.enemyRender.nature, n4, n2, n, false, 0, experienceContext.multiplierPercent, experienceContext.stackable));
            petState.sourcePendingExp += n5;
            this.addSourceExpDisplayPet(petState);
            scene.session.story.trace().add("PORTED/PARTIAL battle P8 game.d.h reserve EXP species=" + battleUnit.speciesId + " level=" + battleUnit.level + " enemySpecies=" + this.enemy.speciesId + " enemyLevel=" + this.enemy.level + " award=" + n5 + " B=" + petState.sourcePendingExp + " expStart=" + petState.sourceExpStart + " participants=" + n2 + " divisor=" + n + " levelFactorFromLastX=" + n4 + " reason=" + string);
        }
        this.consumeSourceExpAwards(scene);
    }

    private void consumeSourceExpAwards(VqsvGameRuntime.Scene scene) {
        for (int i = 0; i < this.sourceExpDisplay.size(); ++i) {
            PetState petState = this.sourceExpDisplay.get(i);
            if (!this.sourcePetAlive(scene, petState)) {
                petState.sourceExpDisplay = false;
                petState.sourcePendingExp = 0;
                this.sourceExpDisplay.remove(i--);
                scene.session.story.trace().add("PORTED battle P8 game.d.X remove dead game.d.j species=" + (petState == null ? -1 : petState.speciesId));
                continue;
            }
            BattleUnit battleUnit = this.sourcePlayerUnit(scene, petState);
            int n = Math.max(0, petState.sourcePendingExp);
            battleUnit.addSourceExp(n);
            petState.sourcePendingExp = 0;
            BattlePetStateAdapter.persist(petState, battleUnit);
            petState.sourceD(false);
            scene.session.story.trace().add("PORTED/PARTIAL battle P8 game.d.X commit B->S species=" + battleUnit.speciesId + " exp=" + petState.sourceExpStart + "->" + battleUnit.exp + " pending=" + n + " jSize=" + this.sourceExpDisplay.size() + " sourceD=false");
        }
        this.applySourcePostExpPassiveHeal(scene);
    }

    private void addSourceExpDisplayPet(PetState petState) {
        if (petState == null || this.sourceExpDisplay.contains(petState)) {
            return;
        }
        this.sourceExpDisplay.add(petState);
        petState.sourceExpDisplay = true;
    }

    private boolean selectCurrentExpDisplayPet(VqsvGameRuntime.Scene scene) {
        while (this.expDisplayIndex < this.sourceExpDisplay.size()) {
            PetState petState = this.sourceExpDisplay.get(this.expDisplayIndex);
            BattleUnit battleUnit = this.sourcePlayerUnit(scene, petState);
            if (!BATTLE_OUTCOME_ENGINE.expDisplayEligible(battleUnit.alive(), battleUnit.level)) {
                scene.session.story.trace().add("PORTED/PARTIAL battle P8 game.h.a skip jIndex=" + this.expDisplayIndex + " species=" + battleUnit.speciesId + " alive=" + battleUnit.alive() + " level=" + battleUnit.level);
                ++this.expDisplayIndex;
                continue;
            }
            this.expCurrentPet = petState;
            this.expCurrentUnit = battleUnit;
            this.expAward = Math.max(0, battleUnit.exp - Math.max(0, petState.sourceExpStart));
            this.expDisplayValue = Math.max(0, Math.min(petState.sourceExpStart, battleUnit.nextLevelEnergy()));
            this.expOldStats = battleUnit.sourceVisibleStats();
            this.expNewStats = battleUnit.sourceVisibleStats();
            this.expLevelUpPending = false;
            this.expLevelUpApplied = false;
            this.expLearningSkill = false;
            this.expLearningConfirm = false;
            this.expLearningDeclineConfirm = false;
            this.expReplacingSkill = false;
            this.expReplaceConfirm = false;
            this.expLearnSkillIds = new int[0];
            this.expLearnSkillIndex = 0;
            this.expSelectedLearnSkill = -1;
            this.expReplaceIncomingSkill = -1;
            this.expHoldTicks = 0;
            this.expInitialFramePending = true;
            this.syncExpPetAfterExp(scene, battleUnit);
            scene.session.story.trace().add("PORTED/PARTIAL battle P8 game.h.a select game.d.j index=" + this.expDisplayIndex + "/" + this.sourceExpDisplay.size() + " species=" + battleUnit.speciesId + " level=" + battleUnit.level + " exp=" + this.expDisplayValue + "->" + battleUnit.exp + "/" + battleUnit.nextLevelEnergy() + " award=" + this.expAward);
            return true;
        }
        this.expCurrentPet = null;
        this.expCurrentUnit = null;
        return false;
    }

    private boolean finishCurrentExpPet(VqsvGameRuntime.Scene scene, String string) {
        if (this.expCurrentUnit != null) {
            this.syncExpPetAfterExp(scene, this.expCurrentUnit);
        }
        scene.session.story.trace().add("PORTED/PARTIAL battle P8 finish game.d.j index=" + this.expDisplayIndex + "/" + this.sourceExpDisplay.size() + " reason=" + string);
        ++this.expDisplayIndex;
        this.expLevelUpPending = false;
        this.expLevelUpApplied = false;
        this.expLearningSkill = false;
        this.expLearningConfirm = false;
        this.expLearningDeclineConfirm = false;
        this.expReplacingSkill = false;
        this.expReplaceConfirm = false;
        this.expInitialFramePending = false;
        this.expLearnSkillIds = new int[0];
        this.expLearnSkillIndex = 0;
        this.expSelectedLearnSkill = -1;
        this.expReplaceIncomingSkill = -1;
        if (this.selectCurrentExpDisplayPet(scene)) {
            return true;
        }
        this.expEligible = false;
        return false;
    }

    private int sourceStatusParam(int n, int n2, int n3) {
        BattleStatusRow battleStatusRow = VqsvBattleTables.instance().status(n);
        return battleStatusRow == null ? n3 : battleStatusRow.param(n2, n3);
    }

    private int sourceHeldItemParam(int n, int n2, int n3) {
        BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(n);
        return battleHeldItemRow == null ? n3 : battleHeldItemRow.param(n2, n3);
    }

    private int sourcePetExp(PetState petState) {
        return petState == null ? 0 : petState.experience;
    }

    private void applySourcePostExpPassiveHeal(VqsvGameRuntime.Scene scene) {
        if (!scene.session.progression.badges.achieved(0) || !scene.session.progression.badges.enhanced(0)) {
            return;
        }
        for (PetState petState : scene.session.pets.roster) {
            if (!this.sourcePetAlive(scene, petState)) continue;
            BattleUnit battleUnit = this.sourcePlayerUnit(scene, petState);
            int n = battleUnit.hp();
            int n2 = this.sourcePostExpPassiveHealAmount(battleUnit.speciesId);
            n2 = this.projectBattleHealing(battleUnit, battleUnit, n2);
            battleUnit.heal(n2);
            this.traitProjection.afterHealing(battleUnit, this.traitSlot(battleUnit), this.turn);
            BattlePetStateAdapter.persist(petState, battleUnit);
            scene.session.story.trace().add("PORTED/PARTIAL battle P8 game.d.X passive heal B[0][0/1] species=" + battleUnit.speciesId + " hp=" + n + "->" + battleUnit.hp() + " heal=" + n2 + " sourceQ=badge[0].effectParamB");
        }
    }

    private int sourcePostExpPassiveHealAmount(int n) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        BadgeRow badgeRow = VqsvBattleTables.instance().badge(0);
        int n2 = battleSpeciesRow == null ? 0 : battleSpeciesRow.baseHp;
        int n3 = badgeRow == null ? 0 : badgeRow.effectParamB;
        return BATTLE_OUTCOME_ENGINE.passiveHealAmount(n2, n3);
    }

    private int projectBattleHealing(BattleUnit battleUnit, BattleUnit battleUnit2, int n) {
        return this.traitProjection.projectReceivedHealing(battleUnit, battleUnit == null ? 1 : this.traitSlot(battleUnit), battleUnit2, this.traitSlot(battleUnit2), this.turn, 0, n);
    }

    private void commitTraitProjectedDamage(BattleUnit battleUnit, BattleUnit battleUnit2, int n, PetTraitDamageKind petTraitDamageKind) {
        int n2 = this.traitProjection.beforeDamage(battleUnit, battleUnit == null ? 0 : this.traitSlot(battleUnit), battleUnit2, this.traitSlot(battleUnit2), this.turn, 0, -1, n, petTraitDamageKind);
        int n3 = battleUnit2.hp();
        battleUnit2.damage(n2);
        this.traitProjection.afterDamage(battleUnit, battleUnit == null ? 0 : this.traitSlot(battleUnit), battleUnit2, this.traitSlot(battleUnit2), this.turn, 0, n3, petTraitDamageKind);
    }

    private int traitSlot(BattleUnit battleUnit) {
        return battleUnit == this.enemy ? 0 : 1;
    }

    private EvolutionCandidate produceSourceEvolutionQueue(VqsvGameRuntime.Scene scene, BattleUnit battleUnit) {
        EvolutionCandidate evolutionCandidate = this.sourceEvolutionNotice(battleUnit);
        if (!scene.session.progression.evolution.enqueueIfEligible(evolutionCandidate, true)) {
            return null;
        }
        scene.session.progression.evolutionMode = 0;
        scene.session.story.trace().add("PORTED/PARTIAL battle P22 game.b.J evolution queue species=" + evolutionCandidate.currentSpeciesId + " target=" + evolutionCandidate.targetSpeciesId + " kind=" + String.valueOf((Object)evolutionCandidate.kind) + " level=" + evolutionCandidate.currentLevel + "/" + evolutionCandidate.requiredLevel + " materials=" + VqsvSourceEvolutionRuntime.materialSummary(evolutionCandidate) + " counts=" + VqsvSourceEvolutionRuntime.materialCountSummary(scene, evolutionCandidate) + " game.k.H.size=" + scene.session.progression.evolution.queue.size() + " game.k.L=[" + scene.session.progression.evolution.selection[0] + "," + scene.session.progression.evolution.selection[1] + "] game.k.I=" + scene.session.progression.evolutionMode + " ui/effect=PENDING");
        return evolutionCandidate;
    }

    private EvolutionCandidate sourceEvolutionNotice(BattleUnit battleUnit) {
        return VqsvSourceEvolutionRuntime.noticeForSpecies(battleUnit.speciesId, battleUnit.level, EvolutionCandidate.Kind.EVOLUTION);
    }

    private VqsvBattleLevelUpView levelUpView(VqsvGameRuntime.Scene scene, BattleUnit battleUnit, boolean bl) {
        int n = battleUnit.nextLevelEnergy();
        int n2 = Math.max(0, Math.min(this.expDisplayValue, n));
        BattleRenderUnit battleRenderUnit = VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
        return new VqsvBattleLevelUpView(true, bl, battleRenderUnit.name, battleRenderUnit.visualId, battleRenderUnit.element, battleUnit.level, n2, n, n2 * 100 / Math.max(1, n), this.expOldStats, this.expNewStats, bl && this.expLearnSkillIds.length > 0 ? "C\u00f3 th\u1ec3 h\u1ecdc t\u1eadp k\u1ef9 n\u0103ng m\u1edbi" : "");
    }

    private void syncExpPetAfterExp(VqsvGameRuntime.Scene scene, BattleUnit battleUnit) {
        if (this.expCurrentPet != null) {
            BattlePetStateAdapter.persist(this.expCurrentPet, battleUnit);
        }
        if (!scene.session.pets.roster.isEmpty() && scene.session.pets.roster.get(0) == this.expCurrentPet) {
            this.setPlayer(battleUnit);
        }
        this.syncRenderState(scene, this.battleWinLog());
    }

    private boolean tickLose(VqsvGameRuntime.Scene scene) {
        int n;
        if (this.countdown()) {
            return false;
        }
        if (this.playerDefeatResolution == BattleRequest.RuntimeProfile.PlayerDefeatResolution.SCRIPTED_EVENT_CONTINUE) {
            this.finishScriptedPlayerDefeat(scene);
            return false;
        }
        BattleOutcomeEngine.LoseOutcome loseOutcome = BATTLE_OUTCOME_ENGINE.decideLose(false);
        switch (loseOutcome) {
            case SHOW_REVIVE_PROMPT: {
                this.prepareLoseRevivePrompt(scene);
                this.enterState(scene, BattleRuntimeState.P24_LOSE_REVIVE, "C\u00f3 d\u00f9ng 10000 kim ti\u1ec1n \u0111\u1ec3 kh\u00f4i ph\u1ee5c tr\u1ea1ng th\u00e1i c\u1ee7a t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt trong ba l\u00f4 kh\u00f4ng?", 6);
                return false;
            }
            case RESET_TO_WORLD: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported lose outcome " + String.valueOf((Object)loseOutcome));
            }
        }
        scene.battleResultIndex = n = BATTLE_OUTCOME_ENGINE.loseResultIndex(this.forcedResultIndex, this.playerDefeatResultIndex);
        scene.battleBranchTarget = VqsvBattleRuntime.BATTLE_FLOW_ENGINE.decideBranch((BattleFlowEngine.BranchInput)new BattleFlowEngine.BranchInput((int)scene.battleResultIndex, (int[])this.branchTargets)).branchTarget;
        this.persistActivePlayerPet(scene, "P9 lose");
        this.applyPostLossWorldReset(scene, "game.d.a(byte 9) first lose -> game.i.a(10)");
        this.syncRenderState(scene, "Neil th\u1ea5t th\u1ee7, result " + scene.battleResultIndex);
        scene.session.story.trace().add("PORTED/PARTIAL battle P9 resultIndex=" + scene.battleResultIndex + " branch=" + scene.battleBranchTarget + " playerHp=" + this.player.hp() + "/" + this.playerRender.maxHp + " enemyHp=" + this.enemy.hp() + "/" + this.enemyRender.maxHp + " sourceM.l=" + scene.session.progression.battleLoseWorldMode + " sourceM.i=" + scene.session.progression.battleLoseReviveArmed);
        this.enterState(scene, BattleRuntimeState.EXIT_FADE, scene.battleLog, 12);
        return false;
    }

    private void finishScriptedPlayerDefeat(VqsvGameRuntime.Scene scene) {
        int n;
        scene.battleResultIndex = n = BATTLE_OUTCOME_ENGINE.loseResultIndex(this.forcedResultIndex, this.playerDefeatResultIndex);
        scene.battleBranchTarget = VqsvBattleRuntime.BATTLE_FLOW_ENGINE.decideBranch((BattleFlowEngine.BranchInput)new BattleFlowEngine.BranchInput((int)n, (int[])this.branchTargets)).branchTarget;
        this.playerPetPersistedOnExit = true;
        this.syncRenderState(scene, "Neil th\u1ea5t th\u1ee7, result " + n);
        scene.session.story.trace().add("PORTED source scripted player defeat label=" + this.sourceBattleLabel + " resultIndex=" + n + " branch=" + scene.battleBranchTarget + " recovery=event-continuation persistedPet=false pendingRegionalRespawn=false source=game.a.N event.u=false -> game.f state10; event.y=1");
        this.enterState(scene, BattleRuntimeState.EXIT_FADE, scene.battleLog, 12);
    }

    private void prepareLoseRevivePrompt(VqsvGameRuntime.Scene scene) {
        this.loseRevivePhase = 0;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.SMS_INFO;
        scene.battleWarningTitle = "C\u00f3 d\u00f9ng 10000 kim ti\u1ec1n \u0111\u1ec3 kh\u00f4i ph\u1ee5c tr\u1ea1ng th\u00e1i c\u1ee7a t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt trong ba l\u00f4 kh\u00f4ng?";
        scene.battleWarningPrompt = "T\u1ea1i ch\u1ed7 s\u1ed1ng l\u1ea1i";
        scene.battleMsgWarm = VqsvMsgWarmView.EMPTY;
        this.syncNoticeRenderState(scene);
        scene.text = null;
        scene.session.story.trace().add("PORTED/PARTIAL battle P24 game.d.a(byte 24)->game.h.aE /data/ui/smsInfo.ui source-backed minimal renderer money=" + scene.session.inventory.currency.money + " PC_SMS_REMOVED");
    }

    private boolean tickLoseRevive(VqsvGameRuntime.Scene scene) {
        if (this.countdown()) {
            if (VqsvBattleRuntime.battlePointerClickPending(scene)) {
                scene.key0 = false;
                VqsvBattleRuntime.clearBattlePointerClick(scene);
            }
            return false;
        }
        if (VqsvBattleRuntime.battlePointerClickPending(scene)) {
            boolean bl = VqsvBattleRuntime.loseReviveClickedConfirm(scene);
            boolean bl2 = VqsvBattleRuntime.loseReviveClickedCancel(scene);
            scene.key0 = false;
            VqsvBattleRuntime.clearBattlePointerClick(scene);
            if (bl2) {
                scene.keyBack = true;
            } else if (bl) {
                scene.key0 = true;
            }
        }
        if (scene.keyBack) {
            scene.keyBack = false;
            BattleOutcomeEngine.LoseReviveOutcome loseReviveOutcome = BATTLE_OUTCOME_ENGINE.decideLoseRevive(new BattleOutcomeEngine.LoseReviveInput(true, this.loseRevivePhase == 1, scene.session.inventory.currency.money, 10000));
            if (loseReviveOutcome == BattleOutcomeEngine.LoseReviveOutcome.FALLBACK_TO_WORLD) {
                this.applyPostLossWorldReset(scene, "game.h.aF back/cancel -> bv()");
                this.finishLoseReviveToWorld(scene, "P24 cancel");
                return false;
            }
            throw new IllegalStateException("Unsupported cancelled revive outcome " + String.valueOf((Object)loseReviveOutcome));
        }
        if (!scene.key0) {
            return false;
        }
        scene.key0 = false;
        BattleOutcomeEngine.LoseReviveOutcome loseReviveOutcome = BATTLE_OUTCOME_ENGINE.decideLoseRevive(new BattleOutcomeEngine.LoseReviveInput(false, this.loseRevivePhase == 1, scene.session.inventory.currency.money, 10000));
        switch (loseReviveOutcome) {
            case FALLBACK_TO_WORLD: {
                this.applyPostLossWorldReset(scene, "game.h.aF f=1 PC no-SMS fallback");
                this.finishLoseReviveToWorld(scene, "P24 insufficient-money confirm");
                return false;
            }
            case REVIVE: {
                VqsvSourceOps.sourcePay(scene, 0, 10000);
                this.reviveAllSourcePetsFull(scene, "game.h.aF pay 10000");
                scene.text = null;
                scene.battleMsgWarm = VqsvMsgWarmView.EMPTY;
                this.syncNoticeRenderState(scene);
                scene.session.story.trace().add("PORTED battle P24 game.h.aF q.t(10000) true q.s(-10000) all q.z[i].I/u(max) -> game.d.a(byte 0) money=" + scene.session.inventory.currency.money);
                this.enterState(scene, BattleRuntimeState.P0_ENTRY, "S\u1ee7ng v\u1eadt \u0111\u00e3 \u0111\u01b0\u1ee3c kh\u00f4i ph\u1ee5c", 6);
                return false;
            }
            case SHOW_INSUFFICIENT: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported lose revive outcome " + String.valueOf((Object)loseReviveOutcome));
            }
        }
        scene.battleWarningTitle = "Kim ti\u1ec1n ch\u01b0a \u0111\u1ee7";
        scene.battleWarningPrompt = "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c";
        scene.battleMsgWarm = VqsvMsgWarmView.of(scene.battleWarningTitle, scene.battleWarningPrompt);
        this.syncNoticeRenderState(scene);
        scene.text = TextBox.msgWarm(scene.battleWarningTitle, scene.battleWarningPrompt);
        this.loseRevivePhase = 1;
        scene.session.story.trace().add("PORTED/PARTIAL battle P24 game.h.aF q.t(10000) false shows not-enough-money and sets source f=1; next confirm would reset 1HP/1PP and enter P102 SMS, PC rebuild removes SMS and falls back to post-loss world reset on confirm");
        return false;
    }

    private static boolean loseReviveClickedConfirm(VqsvGameRuntime.Scene scene) {
        return scene.battleClickX >= 44 && scene.battleClickX <= 116 && scene.battleClickY >= 228 && scene.battleClickY <= 262;
    }

    private static boolean loseReviveClickedCancel(VqsvGameRuntime.Scene scene) {
        return scene.battleClickX >= 124 && scene.battleClickX <= 224 && scene.battleClickY >= 228 && scene.battleClickY <= 262;
    }

    private void finishLoseReviveToWorld(VqsvGameRuntime.Scene scene, String string) {
        int n;
        scene.battleResultIndex = n = BATTLE_OUTCOME_ENGINE.loseResultIndex(this.forcedResultIndex, this.playerDefeatResultIndex);
        scene.battleBranchTarget = VqsvBattleRuntime.BATTLE_FLOW_ENGINE.decideBranch((BattleFlowEngine.BranchInput)new BattleFlowEngine.BranchInput((int)scene.battleResultIndex, (int[])this.branchTargets)).branchTarget;
        this.syncRenderState(scene, "Neil th\u1ea5t th\u1ee7, result " + scene.battleResultIndex);
        scene.session.story.trace().add("PORTED/PARTIAL battle " + string + " -> game.i.a(byte 10) world reset resultIndex=" + scene.battleResultIndex + " branch=" + scene.battleBranchTarget);
        this.enterState(scene, BattleRuntimeState.EXIT_FADE, scene.battleLog, 12);
    }

    private void applyPostLossWorldReset(VqsvGameRuntime.Scene scene, String string) {
        BattleLossWorldService.prepare(scene, string, this.playerDefeatResolution);
        this.playerPetPersistedOnExit = true;
        scene.session.story.trace().add("PORTED/PARTIAL battle P9 post-loss world reset " + string + " sourceBaseline=for each game.d.p.z[i].l(1); u(1); c(); unifiedDesign=full HP/PP at regional shop entrance; game.k.a().M.l=1; M.i=true pets=" + scene.session.pets.roster.size());
    }

    private void reviveAllSourcePetsFull(VqsvGameRuntime.Scene scene, String string) {
        for (PetState petState : scene.session.pets.roster) {
            PetSourceAdapter.reviveFull(petState);
        }
        if (!scene.session.pets.roster.isEmpty()) {
            this.setPlayer(this.sourcePlayerUnit(scene, scene.session.pets.roster.get(0)));
            this.playerDisplayHp = this.player.hp();
        }
        scene.session.story.trace().add("PORTED battle P24 revive all " + string + " source=for each q.z[i].I(); u(max) pets=" + scene.session.pets.roster.size());
    }

    private boolean tickExit(VqsvGameRuntime.Scene scene) {
        if (this.countdown()) {
            return false;
        }
        if (!this.exitFadeStarted) {
            scene.battleCaptureTutorial = false;
            scene.effect.startFade(1, 0);
            this.exitFadeStarted = true;
            return false;
        }
        if (!scene.effect.doneOverlay(scene)) {
            return false;
        }
        scene.session.runtime.battleOverlayTicks = 0;
        scene.battleBackgroundSnapshot = null;
        this.campaignTelemetry.finish(scene.battleResultIndex, scene.battleBranchTarget, Math.max(1, this.turn));
        if (this.aiV2Memory != null) {
            int n = this.aiV2Memory.eventCount(Math.max(1, this.turn));
            this.aiV2Memory.clear();
            scene.session.story.trace().add("UNIFIED-DESIGN AI-V2-A3 memory disposed encounter=" + this.aiV2Encounter.encounterKey + " events=" + n + " persisted=false");
        }
        this.enterState(scene, BattleRuntimeState.DONE, scene.battleLog, 0);
        return true;
    }

    private int maximumPlayerRosterLevel(VqsvGameRuntime.Scene scene) {
        int n = 0;
        int n2 = Math.min(6, scene.session.pets.roster.size());
        for (int i = 0; i < n2; ++i) {
            n = Math.max(n, scene.session.pets.roster.get((int)i).level);
        }
        return n;
    }

    private int maximumEnemyPartyLevel() {
        int n = 0;
        for (BattleUnit battleUnit : this.enemyParty) {
            n = Math.max(n, battleUnit.level);
        }
        return n;
    }

    private void enterState(VqsvGameRuntime.Scene scene, BattleRuntimeState battleRuntimeState, String string, int n) {
        this.state = battleRuntimeState;
        this.wait = n;
        scene.session.runtime.battleStateName = battleRuntimeState.label;
        if (battleRuntimeState != BattleRuntimeState.P16_ITEM_TARGET && battleRuntimeState != BattleRuntimeState.P5_PET_SWITCH) {
            scene.battlePetStateDetailUi.close();
        }
        if (battleRuntimeState != BattleRuntimeState.P20_COMMAND) {
            this.commandConfirmQueued = false;
        }
        if (battleRuntimeState == BattleRuntimeState.P20_COMMAND) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.COMMAND;
        } else if (battleRuntimeState == BattleRuntimeState.NPC_VS_ENTRY) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.NPC_ENEMY;
        } else if (battleRuntimeState == BattleRuntimeState.WARNING) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
        } else if (battleRuntimeState == BattleRuntimeState.P17_CATCH_RESULT) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.CATCH_ANIM;
        } else if (battleRuntimeState == BattleRuntimeState.P6_TARGET_SELECT) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.TARGET;
        } else if (battleRuntimeState != BattleRuntimeState.P3_SKILL_LIST && battleRuntimeState != BattleRuntimeState.P6_TARGET_SELECT && battleRuntimeState != BattleRuntimeState.P21_CATCH_LIST && battleRuntimeState != BattleRuntimeState.P4_ITEM_LIST && battleRuntimeState != BattleRuntimeState.P16_ITEM_TARGET && battleRuntimeState != BattleRuntimeState.P5_PET_SWITCH && battleRuntimeState != BattleRuntimeState.P11_SHOP && battleRuntimeState != BattleRuntimeState.P24_LOSE_REVIVE) {
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
            scene.battleCatchVisible = false;
            scene.battleCatchEffectVisible = false;
            scene.battleEnemyHiddenByCatch = false;
            this.syncCatchRenderSnapshot(scene);
        }
        if (battleRuntimeState != BattleRuntimeState.P7_RESOLVE) {
            this.p7Prepared = false;
            this.clearP7RenderState(scene);
        }
        this.syncRenderState(scene, string);
    }

    private void enterCommandState(VqsvGameRuntime.Scene scene, String string, int n) {
        if (this.redirectDeadPlayerAction(scene, "1V1_DEAD_COMMAND_ENTER_BLOCKED", "command-state entry guard")) {
            return;
        }
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.COMMAND;
        this.enterState(scene, BattleRuntimeState.P20_COMMAND, string, n);
    }

    private boolean redirectDeadPlayerAction(VqsvGameRuntime.Scene scene, String string, String string2) {
        if (this.player != null && this.player.alive()) {
            return false;
        }
        this.tracePetLifecycle(scene, string, -1);
        this.handleDeadBattleUnit(scene, this.player, true, string2);
        return true;
    }

    private void enterWarning(VqsvGameRuntime.Scene scene, String string, BattleRuntimeState battleRuntimeState) {
        this.warningReturnState = battleRuntimeState;
        this.warningReturnLog = scene.battleLog;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.WARNING;
        scene.battleWarningTitle = string;
        scene.battleWarningPrompt = "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c";
        scene.battleMsgWarm = VqsvMsgWarmView.of(string, scene.battleWarningPrompt);
        this.syncNoticeRenderState(scene);
        scene.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
        scene.session.story.trace().add("PORTED battle warning uses game.h.E()/a(text,prompt) /data/ui/msgwarm.ui return=" + battleRuntimeState.label);
        this.enterState(scene, BattleRuntimeState.WARNING, string, 6);
    }

    private void syncNoticeRenderState(VqsvGameRuntime.Scene scene) {
        scene.battleNoticeRenderState = new VqsvBattleNoticeRenderState(scene.battleWarningTitle, scene.battleWarningPrompt, scene.battleMsgWarm);
    }

    private void setBattleCommandIndex(VqsvGameRuntime.Scene scene, int n) {
        scene.battleCommandIndex = n;
        this.syncCommandRenderState(scene);
    }

    private void syncCommandRenderState(VqsvGameRuntime.Scene scene) {
        scene.battleCommandRenderState = new VqsvBattleCommandRenderState(scene.battleCommandIndex);
    }

    private void syncNpcEnemyEntryRenderState(VqsvGameRuntime.Scene scene) {
        scene.battleNpcEnemyEntryRenderState = new VqsvBattleNpcEnemyEntryRenderState(scene.battleNpcEnemyEntryVisible, scene.battleNpcEnemyEntryStep, scene.battleNpcEnemyEntryFrame, scene.battleNpcEnemyPlayerCount, scene.battleNpcEnemyEnemyCount, scene.battleNpcEnemyPlayerVisualId, scene.battleNpcEnemyEnemyVisualId, scene.battleEnemyName, scene.battlePlayerName);
    }

    private boolean countdown() {
        if (this.wait > 0) {
            --this.wait;
            return true;
        }
        return false;
    }

    private String battleWinLog() {
        if (this.isBunnyCaptureBattle()) {
            return this.appendNpcVictoryReward("B\u1eaft \u0111\u01b0\u1ee3c Bunny, result " + this.forcedResultIndex);
        }
        if (this.catchWinLog != null) {
            return this.appendNpcVictoryReward(this.catchWinLog);
        }
        if (this.isElderBattle()) {
            return this.appendNpcVictoryReward("Tr\u1eadn s\u00e1t h\u1ea1ch ho\u00e0n t\u1ea5t");
        }
        return this.appendNpcVictoryReward("Neil th\u1ea5t th\u1ee7, result 0");
    }

    private void resolveNpcVictoryReward(VqsvGameRuntime.Scene scene) {
        if (this.npcVictoryRewardResolved) {
            return;
        }
        this.npcVictoryRewardResolved = true;
        NpcBattleRewardService.RewardResult rewardResult = new NpcBattleRewardService().grant(this.aiV2Encounter, scene.session.inventory.currency, this.npcVictoryRewardOverride);
        this.npcVictoryRewardMoney = rewardResult.money;
        if (!rewardResult.eligible) {
            return;
        }
        scene.session.story.trace().add("UNIFIED-DESIGN NPC victory reward encounter=" + rewardResult.encounterKey + " class=" + String.valueOf((Object)rewardResult.encounterClass) + " difficultyScore=" + rewardResult.difficultyScore + " money=" + rewardResult.moneyBefore + "->" + rewardResult.moneyAfter + " reward=" + rewardResult.money + (String)(this.repeatableRewardContext.isEmpty() ? "" : " repeatable=" + this.repeatableRewardContext));
    }

    private String appendNpcVictoryReward(String string) {
        if (this.npcVictoryRewardMoney <= 0) {
            return string;
        }
        return string + " Th\u01b0\u1edfng +" + this.npcVictoryRewardMoney + " kim.";
    }

    private void setBunnyTutorialState(VqsvGameRuntime.Scene scene, int n, int n2, String string) {
        this.bunnyTutorialU = n;
        this.bunnyTutorialV = n2;
        scene.battleTutorialU = n;
        scene.battleTutorialV = n2;
        if (this.isBunnyCaptureBattle()) {
            scene.session.story.trace().add("PORTED/PARTIAL bunny tutorial state U=" + n + " V=" + n2 + " reason=" + string);
        }
    }

    private void syncRenderState(VqsvGameRuntime.Scene scene, String string) {
        if (this.p7Phase != 2 || !this.p7DamageApplied) {
            this.playerDisplayHp = this.player.hp();
            this.enemyDisplayHp = this.enemy.hp();
        }
        scene.battleEnemyName = this.enemyRender.name;
        scene.battleEnemyLevel = this.enemy.level;
        scene.battleEnemyVisualId = this.enemyRender.visualId;
        scene.battleEnemyElement = this.enemyRender.element;
        scene.battleEnemyOwnedSpecies = scene.session.progression.collection.collected(this.enemy.speciesId);
        scene.battleEnemyMaxHp = this.enemyRender.maxHp;
        scene.battleEnemyHp = Math.max(0, Math.min(this.enemyRender.maxHp, this.enemyDisplayHp));
        scene.battlePlayerName = this.playerRender.name;
        scene.battlePlayerLevel = this.player.level;
        scene.battlePlayerVisualId = this.playerRender.visualId;
        scene.battlePlayerElement = this.playerRender.element;
        scene.battlePlayerMaxHp = this.playerRender.maxHp;
        scene.battlePlayerHp = Math.max(0, Math.min(this.playerRender.maxHp, this.playerDisplayHp));
        scene.battlePlayerEnergy = Math.max(0, Math.min(this.player.exp, this.player.nextLevelEnergy()));
        scene.battlePlayerMaxEnergy = this.player.nextLevelEnergy();
        byte by = this.player.elementRelationTo(this.enemy);
        if (by == 0) {
            scene.battlePlayerPowerPercent = 300;
            scene.battleEnemyPowerPercent = 60;
        } else if (by == 1) {
            scene.battlePlayerPowerPercent = 60;
            scene.battleEnemyPowerPercent = 300;
        } else {
            scene.battlePlayerPowerPercent = 100;
            scene.battleEnemyPowerPercent = 100;
        }
        scene.battleTurn = this.turn;
        scene.battleLog = string;
        scene.battlePlayerStatusCount = VqsvBattleRuntime.syncStatusSlots(this.player, scene.battlePlayerStatusIconCells, scene.battlePlayerStatusDurationCells);
        scene.battleEnemyStatusCount = VqsvBattleRuntime.syncStatusSlots(this.enemy, scene.battleEnemyStatusIconCells, scene.battleEnemyStatusDurationCells);
        this.syncBattleMarkerState(scene);
        scene.battleRenderState = this.battleRenderState(scene);
    }

    private VqsvBattleRenderState battleRenderState(VqsvGameRuntime.Scene scene) {
        return new VqsvBattleRenderState(new VqsvBattleRenderState.UnitState(scene.battleEnemyName, scene.battleEnemyLevel, scene.battleEnemyVisualId, scene.battleEnemyElement, scene.battleEnemyOwnedSpecies, scene.battleEnemyHp, scene.battleEnemyMaxHp, 0, 1, scene.battleEnemyPowerPercent, scene.battleEnemyStatusCount, scene.battleEnemyStatusIconCells, scene.battleEnemyStatusDurationCells, BattleStatusPresentationProjector.project(this.enemy)), new VqsvBattleRenderState.UnitState(scene.battlePlayerName, scene.battlePlayerLevel, scene.battlePlayerVisualId, scene.battlePlayerElement, false, scene.battlePlayerHp, scene.battlePlayerMaxHp, scene.battlePlayerEnergy, scene.battlePlayerMaxEnergy, scene.battlePlayerPowerPercent, scene.battlePlayerStatusCount, scene.battlePlayerStatusIconCells, scene.battlePlayerStatusDurationCells, BattleStatusPresentationProjector.project(this.player)), new VqsvBattleRenderState.MarkerState(scene.battleGroundMarkersVisible, scene.battleActiveMarkerVisible, scene.battleActiveMarkerPlayerSide, scene.battleEnemyMarkerX, scene.battleEnemyMarkerY, scene.battlePlayerMarkerX, scene.battlePlayerMarkerY), scene.battleLog, scene.battleTurn);
    }

    private static int syncStatusSlots(BattleUnit battleUnit, int[] nArray, int[] nArray2) {
        Arrays.fill(nArray, 0);
        Arrays.fill(nArray2, 145);
        if (battleUnit == null) {
            return 0;
        }
        int n = 0;
        for (int i = 0; i < 3 && n < 6; ++i) {
            int n2 = VqsvBattleRuntime.statusQueueId(battleUnit, 0, i);
            if (battleUnit.hasBuff(n2) && battleUnit.buffSlots[n2][0] > 0) {
                nArray[n] = n2 + 12;
                nArray2[n] = 134 + battleUnit.buffSlots[n2][0];
                ++n;
            }
            int n3 = VqsvBattleRuntime.statusQueueId(battleUnit, 1, i);
            if (n >= 6 || !battleUnit.hasDebuff(n3) || battleUnit.debuffSlots[n3][0] <= 0) continue;
            nArray[n] = n3 + 1;
            nArray2[n] = 134 + battleUnit.debuffSlots[n3][0];
            ++n;
        }
        return n;
    }

    private static int statusQueueId(BattleUnit battleUnit, int n, int n2) {
        if (n < 0 || n >= battleUnit.activeEffectQueue.length || n2 < 0 || n2 >= battleUnit.activeEffectQueue[n].length) {
            return -1;
        }
        return battleUnit.activeEffectQueue[n][n2];
    }

    private void syncBattleMarkerState(VqsvGameRuntime.Scene scene) {
        short[] sArray = VqsvBattleAnimationTables.instance().posRow(this.sourceCposGroup());
        int n = this.sourcePosQuadOffset(false);
        int n2 = this.sourcePosQuadOffset(true);
        if (sArray.length >= n + 4 && sArray.length >= n2 + 4) {
            scene.battleEnemyMarkerX = sArray[n + 2];
            scene.battleEnemyMarkerY = sArray[n + 3];
            scene.battlePlayerMarkerX = sArray[n2 + 2];
            scene.battlePlayerMarkerY = sArray[n2 + 3];
        } else {
            int n3;
            short[] sArray2 = VqsvBattleAnimationTables.instance().cposRow(this.sourceCposGroup(), 0);
            short[] sArray3 = VqsvBattleAnimationTables.instance().cposRow(this.sourceCposGroup(), this.sourceCposGroup() == 1 ? 2 : 1);
            if (sArray2.length >= 4) {
                n3 = sArray2.length - 2;
                scene.battleEnemyMarkerX = sArray2[n3];
                scene.battleEnemyMarkerY = sArray2[n3 + 1];
            }
            if (sArray3.length >= 4) {
                n3 = sArray3.length - 2;
                scene.battlePlayerMarkerX = sArray3[n3];
                scene.battlePlayerMarkerY = sArray3[n3 + 1];
            }
        }
        scene.battleGroundMarkersVisible = this.state != BattleRuntimeState.EXIT_FADE && this.state != BattleRuntimeState.DONE;
        scene.battleActiveMarkerVisible = this.state != BattleRuntimeState.P0_ENTRY && this.state != BattleRuntimeState.P1_DISPATCH && this.state != BattleRuntimeState.P8_WIN && this.state != BattleRuntimeState.P9_LOSE && this.state != BattleRuntimeState.P24_LOSE_REVIVE && this.state != BattleRuntimeState.EXIT_FADE && this.state != BattleRuntimeState.DONE;
        scene.battleActiveMarkerPlayerSide = this.currentActorPlayer || this.state == BattleRuntimeState.P20_COMMAND || this.state == BattleRuntimeState.P3_SKILL_LIST || this.state == BattleRuntimeState.P6_TARGET_SELECT || this.state == BattleRuntimeState.P21_CATCH_LIST || this.state == BattleRuntimeState.P4_ITEM_LIST || this.state == BattleRuntimeState.P16_ITEM_TARGET || this.state == BattleRuntimeState.P5_PET_SWITCH;
    }

    private int sourcePosQuadOffset(boolean bl) {
        if (this.sourceCposGroup() == 1) {
            return bl ? 8 : 0;
        }
        return bl ? 4 : 0;
    }

    private void setPlayer(BattleUnit battleUnit) {
        if (battleUnit == null) {
            throw new IllegalArgumentException("player unit");
        }
        this.player = battleUnit;
        this.player.formationSlot = 0;
        if (this.rainbowCharms != null) {
            this.rainbowCharms.applyUnitModifiers(this.player);
        }
        this.playerRender = VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
    }

    private void selectActiveEnemy(int n) {
        this.enemy = this.enemyParty[n];
        this.enemy.formationSlot = 0;
        this.enemyRender = this.enemyPartyRender[n];
    }

    private BattleRenderUnit renderFor(BattleUnit battleUnit) {
        if (battleUnit == null) {
            return null;
        }
        if (battleUnit == this.player) {
            return this.playerRender;
        }
        for (int i = 0; i < this.enemyParty.length && i < this.enemyPartyRender.length; ++i) {
            if (this.enemyParty[i] != battleUnit) continue;
            return this.enemyPartyRender[i];
        }
        return VqsvBattleRenderAdapter.toRenderUnit(battleUnit, battleUnit.ownerSide == 0);
    }

    private String unitName(BattleUnit battleUnit) {
        BattleRenderUnit battleRenderUnit = this.renderFor(battleUnit);
        return battleRenderUnit == null ? "" : battleRenderUnit.name;
    }

    private int unitMaxHp(BattleUnit battleUnit) {
        BattleRenderUnit battleRenderUnit = this.renderFor(battleUnit);
        return battleRenderUnit == null ? 1 : battleRenderUnit.maxHp;
    }

    private int unitVisualId(BattleUnit battleUnit) {
        BattleRenderUnit battleRenderUnit = this.renderFor(battleUnit);
        return battleRenderUnit == null ? -1 : battleRenderUnit.visualId;
    }

    private String unitDebug(BattleUnit battleUnit) {
        BattleRenderUnit battleRenderUnit = this.renderFor(battleUnit);
        if (battleUnit == null || battleRenderUnit == null) {
            return "null";
        }
        return battleRenderUnit.name + "(species=" + battleRenderUnit.speciesId + ",lv=" + battleRenderUnit.level + ",nature=" + battleRenderUnit.nature + ",hp=" + battleRenderUnit.maxHp + ",atk=" + Math.max(1, battleUnit.currentStats[2]) + ",def=" + Math.max(0, battleUnit.currentStats[3]) + ",spd=" + battleRenderUnit.speed + ",element=" + battleRenderUnit.element + ",visual=" + battleRenderUnit.visualId + ",relationClass=" + battleRenderUnit.relationClass + ")";
    }

    private void setHp(BattleUnit battleUnit, int n) {
        battleUnit.setHp(n);
    }

    private void persistActivePlayerPet(VqsvGameRuntime.Scene scene, String string) {
        if (this.playerPetPersistedOnExit || scene.session.pets.roster.isEmpty() || this.player == null) {
            return;
        }
        BattlePetStateAdapter.finishBattleStatuses(scene.session.pets.roster);
        BattlePetStateAdapter.finishBattle(scene.session.pets.roster.get(0), this.player);
        this.playerPetPersistedOnExit = true;
        PetState petState = scene.session.pets.roster.get(0);
        int n = petState.currentHp;
        int n2 = VqsvBattleRuntime.activeSkillCount(petState);
        scene.session.story.trace().add("PORTED/PARTIAL battle pet persistence game.d " + string + " -> source party slot0 P() species=" + scene.session.pets.roster.get((int)0).speciesId + " hpPayload6=" + n + " skillCount=" + n2 + " pending full game.d.x vector damage-delta parity");
    }

    private static int compatibilityPayloadLength(PetState petState) {
        return 10 + VqsvBattleRuntime.activeSkillCount(petState) * 2;
    }

    private static int activeSkillCount(PetState petState) {
        int n = 0;
        for (int n2 : petState.skillIds) {
            if (n2 == -1) continue;
            ++n;
        }
        return n;
    }

    private boolean isKidnappingBattle() {
        return this.encounter.length >= 2 && this.encounter[0] == 5 && this.encounter[1] == 20;
    }

    private boolean captureForbidden() {
        return !this.capturePolicy.captureAllowed() || this.battleMode.length > 0 && this.battleMode[0] == 2;
    }

    private boolean rejectForbiddenCapture(VqsvGameRuntime.Scene scene, String string) {
        if (!this.captureForbidden()) {
            return false;
        }
        scene.session.story.trace().add("BLOCKED trainer-owned capture boundary=" + string + " label=" + this.sourceBattleLabel + " npcEnemyEntry=" + this.npcEnemyEntry + " policy=" + String.valueOf((Object)this.capturePolicy));
        this.clearCatchVisuals(scene, true);
        this.enterWarning(scene, "Tr\u1eadn chi\u1ebfn n\u00e0y kh\u00f4ng cho b\u1eaft s\u1ee7ng v\u1eadt", BattleRuntimeState.P20_COMMAND);
        return true;
    }

    private boolean isBunnyCaptureBattle() {
        return this.encounter.length >= 1 && this.encounter[0] == 34;
    }

    private boolean isBichThuyCaptureTutorial() {
        return this.encounter.length >= 3 && this.encounter[0] == 29 && this.encounter[1] == 11 && "scene2 room2 group0 capture tutorial".equals(this.sourceBattleLabel);
    }

    private boolean isElderBattle() {
        return this.encounter.length >= 1 && this.encounter[0] == 68;
    }

    private /* synthetic */ int lambda$applyP7PostSkillEffects$1(BattleUnit battleUnit, int n) {
        return this.projectBattleHealing(battleUnit, battleUnit, n);
    }

    private /* synthetic */ int lambda$applyP7Damage$0(int n) {
        return this.projectBattleHealing(this.p7Attacker, this.p7Attacker, n);
    }
}

