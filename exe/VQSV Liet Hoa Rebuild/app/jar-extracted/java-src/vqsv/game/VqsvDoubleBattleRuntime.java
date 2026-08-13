/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import vqsv.battle.BattleActionEngine;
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
import vqsv.battle.ai.v2.BattleAiJointRoundDecisionAdapter;
import vqsv.battle.ai.v2.BattleAiJointRoundPlanner;
import vqsv.battle.ai.v2.BattleAiMemory;
import vqsv.battle.ai.v2.BattleAiObservationFactory;
import vqsv.battle.ai.v2.BattleAiV2RuntimeSelector;
import vqsv.battle.data.BattleEffectRow;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.DoubleBattleSkillScopeCatalog;
import vqsv.battle.data.UnifiedLietHoaSkillCatalog;
import vqsv.battle.data.UnifiedSkillCatalog;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.battle.data.VqsvBattleAnimationTables;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleDamageResult;
import vqsv.battle.model.BattleItemUseResult;
import vqsv.battle.model.BattlePendingDebuff;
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
import vqsv.battle.ui.VqsvBattleCommandRenderState;
import vqsv.battle.ui.VqsvBattlePetStateView;
import vqsv.battle.ui.VqsvBattleRenderState;
import vqsv.battle.ui.VqsvBattleSkillRenderState;
import vqsv.battle.ui.VqsvBattleSkillUiLayout;
import vqsv.battle.ui.VqsvBattleTargetRenderState;
import vqsv.battle.ui.VqsvBattleUiMode;
import vqsv.battle.ui.VqsvDoubleBattlePresentationState;
import vqsv.charm.RainbowCharmBattleState;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;
import vqsv.game.BattleLossWorldService;
import vqsv.game.BattlePetStateAdapter;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.P7ActorAnimation;
import vqsv.game.VqsvBattleItemUiLayout;
import vqsv.game.VqsvBattleRuntime;
import vqsv.game.VqsvChoiceUiView;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvPetStateUiLayout;
import vqsv.game.VqsvSceneView;
import vqsv.game.VqsvSourceOps;
import vqsv.gameplay.NpcBattleRewardService;
import vqsv.inventory.BagItemState;
import vqsv.pet.PetState;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.render.SpriteAnimator;
import vqsv.source.VqsvSourceRandom;
import vqsv.source.model.SourceBattleRandomAdapter;
import vqsv.status.BattleStatusPresentationProjector;
import vqsv.status.LietHoaDebuffMechanics;
import vqsv.status.RainbowCharmCorrosionMechanics;
import vqsv.status.StatusCommandRestrictions;
import vqsv.status.StatusInstance;
import vqsv.ui.layout.UiScrollbarMath;

final class VqsvDoubleBattleRuntime
implements BattleRuntimeAdapter {
    private static final int ENEMY_A = 0;
    private static final int ENEMY_B = 1;
    private static final int PLAYER = 2;
    private static final int ALLY = 3;
    private static final int CPOS_GROUP = 1;
    private static final int CPOS_VALUES_PER_FRAME = 4;
    private static final int CPOS_TICKS_PER_FRAME = 2;
    private static final int TRAINER_ROSTER_LIMIT = 3;
    private static final int P7_START_TICKS = 8;
    private static final int P7_DAMAGE_TICKS = 12;
    private static final int P7_EXIT_TICKS = 6;
    private static final int ACTION_HOLD_TICKS = 16;
    private static final int RESULT_HOLD_TICKS = 24;
    private static final VqsvSourceRandom SOURCE_RANDOM = VqsvSourceRandom.lazySourceSeeded();
    private static final SourceBattleRandomAdapter BATTLE_RANDOM = new SourceBattleRandomAdapter(SOURCE_RANDOM);
    private static final BattleActionEngine BATTLE_ACTION_ENGINE = new BattleActionEngine();
    private final PetTraitBattleProjection traitProjection = PetTraitBattleProjection.production(PetTraitBattleFormation.TWO_V_TWO);
    private final int actorId;
    private final int[] encounter;
    private final int[] flags;
    private final int[] mode;
    private final int[] branches;
    private final int[] companionRosterSource;
    private final String label;
    private final boolean playerControlsBoth;
    private final BattleRequest.RuntimeProfile.PlayerDefeatResolution playerDefeatResolution;
    private final BattleUnit[] slots = new BattleUnit[4];
    private RainbowCharmBattleState rainbowCharms;
    private final PetState[] rosterOwners = new PetState[2];
    private final Map<PetState, BattleUnit> rosterUnits = new IdentityHashMap<PetState, BattleUnit>();
    private final List<PetState> playerBattleOwners = new ArrayList<PetState>();
    private final List<BattleUnit> enemyRoster = new ArrayList<BattleUnit>();
    private final int[] enemyRosterIndices = new int[]{-1, -1};
    private final List<BattleUnit> companionRoster = new ArrayList<BattleUnit>();
    private final List<PetState> participantOwners = new ArrayList<PetState>();
    private final short[][] cposRows = new short[4][];
    private final int[] actorX = new int[4];
    private final int[] actorY = new int[4];
    private final int[] markerX = new int[4];
    private final int[] markerY = new int[4];
    private final boolean[] slotVisible = new boolean[4];
    private final boolean[] actionHidden = new boolean[4];
    private final int[] spriteStates = new int[4];
    private final int[] spriteStateStartTicks = new int[4];
    private final int[] displayHp = new int[4];
    private final QueuedAction[] playerSelections = new QueuedAction[2];
    private final BattleOutcomeEngine outcomeEngine = new BattleOutcomeEngine();
    private final BattleSelectionEngine selectionEngine = new BattleSelectionEngine();
    private final List<QueuedAction> actions = new ArrayList<QueuedAction>();
    private final boolean[] actedThisRound = new boolean[4];
    private final BattleAiDecisionEngine aiDecisionEngine = new BattleAiDecisionEngine();
    private final BattleAiEncounterCatalog.EncounterSpec aiV2Encounter;
    private final BattleAiMemory aiV2Memory;
    private final BattleAiV2RuntimeSelector.Mode aiV2Mode;
    private final BattleAiCampaignTelemetry campaignTelemetry;
    private final BattleAiJointRoundPlanner aiV2JointPlanner = new BattleAiJointRoundPlanner();
    private final BattleAiJointRoundDecisionAdapter aiV2JointAdapter = new BattleAiJointRoundDecisionAdapter();
    private final Map<BattleUnit, Integer> aiLastSkill = new IdentityHashMap<BattleUnit, Integer>();
    private final Map<BattleUnit, Integer> aiRepeatCount = new IdentityHashMap<BattleUnit, Integer>();
    private final BattleAiProfile enemyAiProfile;
    private int enemyAiItemsRemaining;
    private boolean npcVictoryRewardResolved;
    private int npcVictoryRewardMoney;
    private String expSummary = "";
    private final int npcVictoryRewardOverride;
    private final String repeatableRewardContext;
    private State state = State.ENTRY;
    private int turn = 1;
    private int wait;
    private int actionIndex;
    private int statusProcessedTurn;
    private int selectedSkillIndex;
    private int skillScroll;
    private int selectedSkillId = -1;
    private int selectedItemId = -1;
    private int selectedTargetIndex;
    private int[] targetSlots = new int[0];
    private int activeActorSlot = -1;
    private int activeTargetSlot = -1;
    private int commandActorSlot = 2;
    private int entrySlot;
    private int entryCadence;
    private final int[] entryFrames = new int[4];
    private int replacementSlot = -1;
    private int replacementFrame;
    private int replacementCadence;
    private int companionRosterIndex;
    private ReplacementContinuation replacementContinuation = ReplacementContinuation.RESOLVE;
    private boolean forcedReplacement;
    private QueuedAction currentAction;
    private BattleUnit actionActor;
    private BattleUnit actionTarget;
    private BattleUnit actionDamageReceiver;
    private int actionActorSlot = -1;
    private int actionTargetSlot = -1;
    private int actionDamageReceiverSlot = -1;
    private int actionSkillId = -1;
    private int actionPhase;
    private int actionTicks;
    private byte[] actionEffectRow = new byte[0];
    private RainbowSkillAnimationPlayback actionRainbowSkillAnimation;
    private int actionEffectChunk;
    private P7ActorAnimation actionActorAnimation;
    private boolean actionSpecialActive;
    private int actionSpecialTicks;
    private int actionSpecialType = -1;
    private short[] actionSpecialRow = new short[0];
    private int actionEffectSlot = -1;
    private BattleDamageResult actionDamageResult;
    private int actionDamage;
    private int actionCommittedDamage;
    private boolean actionBuff12SecondaryHit;
    private boolean actionGroupSecondaryHit;
    private int actionSecondaryPowerPercent;
    private boolean actionConsumeDebuff8;
    private boolean actionConsumeDebuff9;
    private boolean actionControlledSelfHit;
    private boolean actionTargetHadBuff2;
    private int actionTargetBuff2Percent;
    private boolean actionTargetHadBuff5;
    private int actionTargetBuff5Chance;
    private boolean actionHit;
    private int actionHitRoll = -1;
    private int actionMissChance;
    private boolean actionDamageApplied;
    private int actionHpTweenStep;
    private int actionHpTweenAccum;
    private int actionHpTweenDelay;
    private boolean actionHpTweenActive;
    private boolean actionPostApplied;
    private String actionPostText = "";
    private int actionPostSlot = -1;
    private boolean actionDeathActive;
    private int actionDeathTicks;
    private int actionDeathDuration;
    private int actionDeathSlot = -1;
    private boolean actionLEffectActive;
    private boolean actionLEffectDrawAfter;
    private int actionLEffectTicks;
    private int actionLEffectSpeffectId = -1;
    private short[] actionLEffectRow = new short[0];
    private boolean entered;
    private boolean wasLeft;
    private boolean wasRight;
    private boolean wasUp;
    private boolean wasDown;
    private int scrollbarDragKind;
    private int scrollbarGrabOffset;

    VqsvDoubleBattleRuntime(BattleRequest battleRequest) {
        this.actorId = battleRequest.actorId();
        this.encounter = battleRequest.encounter().sourceValues();
        this.flags = battleRequest.flags().sourceValues();
        this.mode = battleRequest.mode().sourceValues();
        this.branches = battleRequest.branchTargets().sourceValues();
        this.companionRosterSource = battleRequest.runtimeProfile().companionRoster();
        this.label = battleRequest.runtimeProfile().sourceBattleLabel;
        this.playerDefeatResolution = battleRequest.runtimeProfile().playerDefeatResolution;
        this.enemyAiProfile = battleRequest.runtimeProfile().aiProfile;
        this.npcVictoryRewardOverride = battleRequest.runtimeProfile().npcVictoryRewardOverride;
        this.repeatableRewardContext = battleRequest.runtimeProfile().repeatableRewardContext;
        String string = battleRequest.runtimeProfile().aiEncounterKey;
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = this.aiV2Encounter = string.isEmpty() ? null : BattleAiEncounterCatalog.instance().byEncounterKey(string);
        if (!string.isEmpty() && this.aiV2Encounter == null) {
            throw new IllegalArgumentException("Unknown AI-v2 encounter identity " + string);
        }
        this.playerControlsBoth = this.aiV2Encounter != null && (this.aiV2Encounter.encounterClass == BattleAiEncounterCatalog.EncounterClass.GYM_TRAINER || this.aiV2Encounter.encounterClass == BattleAiEncounterCatalog.EncounterClass.GYM_LEADER);
        this.aiV2Memory = this.aiV2Encounter == null ? null : new BattleAiMemory(this.aiV2Encounter.memoryHorizon);
        this.aiV2Mode = BattleAiV2RuntimeSelector.current();
        this.campaignTelemetry = BattleAiCampaignTelemetry.create(this.aiV2Encounter == null ? "" : this.aiV2Encounter.encounterKey, "2V2", this.aiV2Mode.name());
        this.enemyAiItemsRemaining = this.enemyAiProfile.itemBudget;
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!this.entered) {
            this.enter(scene);
        }
        if (this.wait > 0) {
            --this.wait;
            this.syncRenderState(scene);
            return false;
        }
        switch (this.state.ordinal()) {
            case 0: {
                this.tickEntry(scene);
                break;
            }
            case 1: {
                this.tickCommand(scene);
                break;
            }
            case 2: {
                this.tickSkill(scene);
                break;
            }
            case 3: {
                this.tickTarget(scene);
                break;
            }
            case 4: {
                this.tickItemList(scene);
                break;
            }
            case 5: {
                this.tickItemTarget(scene);
                break;
            }
            case 6: {
                this.tickPetSelect(scene);
                break;
            }
            case 7: {
                this.tickReplacement(scene);
                break;
            }
            case 8: {
                this.tickResolve(scene);
                break;
            }
            case 9: {
                this.tickAction(scene);
                break;
            }
            case 10: {
                this.finish(scene);
                break;
            }
            case 11: {
                return true;
            }
        }
        this.syncRenderState(scene);
        return this.state == State.DONE;
    }

    /*
     * WARNING - void declaration
     */
    private void enter(VqsvGameRuntime.Scene scene) {
        boolean bl;
        int n;
        this.rainbowCharms = new RainbowCharmBattleState(scene.session.progression.rainbowCharms);
        if (this.encounter.length < 6 || this.encounter.length % 3 != 0) {
            throw new IllegalStateException("2v2 requires at least two enemy triples: " + Arrays.toString(this.encounter));
        }
        for (int i = 0; i < this.encounter.length / 3; ++i) {
            BattleUnit object = BattleUnit.enemyFromEncounter(Arrays.copyOfRange(this.encounter, i * 3, i * 3 + 3));
            this.applyAuthoredEnemyDeck(object, i + 1);
            this.enemyRoster.add(object);
        }
        this.enemyRosterIndices[0] = 0;
        this.enemyRosterIndices[1] = 1;
        this.slots[0] = this.enemyRoster.get(0);
        this.slots[1] = this.enemyRoster.get(1);
        for (PetState n3 : scene.session.pets.roster) {
            if (this.playerBattleOwners.size() >= 3) break;
            this.playerBattleOwners.add(n3);
            this.rosterUnits.put(n3, this.sourcePlayerUnit(scene, n3));
        }
        this.rosterOwners[0] = this.firstLivingPlayerBattleOwner();
        if (this.rosterOwners[0] == null) {
            throw new IllegalStateException("2v2 player roster requires one living pet in its first 3 slots; roster=" + scene.session.pets.roster.size());
        }
        this.slots[2] = this.rosterUnits.get(this.rosterOwners[0]);
        this.rosterUnits.put(this.rosterOwners[0], this.slots[2]);
        this.participantOwners.add(this.rosterOwners[0]);
        for (BattleUnit battleUnit : this.rosterUnits.values()) {
            this.rainbowCharms.applyUnitModifiers(battleUnit);
        }
        if (this.playerControlsBoth) {
            this.rosterOwners[1] = this.firstLivingPlayerBattleOwner(this.rosterOwners[0]);
            if (this.rosterOwners[1] == null) {
                throw new IllegalStateException("Gym 2v2 requires two living roster pets for " + this.label);
            }
            this.slots[3] = this.rosterUnits.get(this.rosterOwners[1]);
            this.rosterUnits.put(this.rosterOwners[1], this.slots[3]);
            this.participantOwners.add(this.rosterOwners[1]);
        } else {
            void var3_14;
            if (this.companionRosterSource.length == 0 || this.companionRosterSource.length % 3 != 0) {
                throw new IllegalStateException("2v2 companion roster is missing source triples for " + this.label);
            }
            int n2 = Math.min(3, this.companionRosterSource.length / 3);
            boolean bl2 = false;
            while (var3_14 < n2) {
                this.companionRoster.add(BattleUnit.enemyFromEncounter(Arrays.copyOfRange(this.companionRosterSource, (int)(var3_14 * 3), (int)(var3_14 * 3 + 3))));
                ++var3_14;
            }
            this.companionRosterIndex = this.firstLivingCompanionIndex(0);
            if (this.companionRosterIndex < 0) {
                throw new IllegalStateException("2v2 companion roster has no living pet for " + this.label);
            }
            this.slots[3] = this.companionRoster.get(this.companionRosterIndex);
        }
        for (n = 0; n <= 1; ++n) {
            int n2;
            int n3 = n2 = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.SKILL_SEAL) ? SOURCE_RANDOM.a("battle.2v2.rainbowCharm.skillSeal.slot" + n, 100, scene.session.story.trace()) : -1;
            if (!this.rainbowCharms.trySeal(this.slots[n], n2)) continue;
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM 2v2 skill_seal slot=" + n + " duration=2 slots=3 roll=" + n2);
        }
        this.campaignTelemetry.begin(this.playerBattleOwners.size(), this.maximumPlayerRosterLevel(), Math.max(this.slots[0].level, this.slots[1].level));
        if (!this.playerControlsBoth) {
            this.rosterOwners[1] = null;
        }
        for (n = 0; n < this.slots.length; ++n) {
            this.slots[n].formationSlot = n;
            this.traitProjection.onBattleEnter(this.slots[n], n, this.turn, 0);
        }
        for (PetState petState : scene.session.pets.roster) {
            petState.sourceD(false);
            petState.sourceTurnUsed = false;
            petState.sourceF = 0;
        }
        this.rosterOwners[0].sourceD(true);
        if (this.rosterOwners[1] != null) {
            this.rosterOwners[1].sourceD(true);
        }
        for (bl = false; bl < this.slots.length; bl += 1) {
            this.cposRows[bl] = VqsvBattleAnimationTables.instance().cposRow(1, bl ? 1 : 0);
            this.entryFrames[bl] = 0;
            this.applyCposFrame(bl ? 1 : 0, 0);
            this.slotVisible[bl] = true;
            this.displayHp[bl] = this.slots[bl].hp();
            this.spriteStates[bl] = 0;
            this.spriteStateStartTicks[bl] = scene.battleAnimationTick;
        }
        this.entrySlot = 0;
        this.entryCadence = 0;
        for (bl = false; bl < 2 != 0; bl += 1) {
            scene.session.progression.collection.markSeen(this.slots[bl].speciesId);
        }
        scene.session.world.worldEventActor = this.actorId;
        scene.session.world.battleEventActor = this.actorId;
        scene.battleEncounter = Arrays.copyOf(this.encounter, this.encounter.length);
        scene.battleCanLose = this.flags.length > 0 && this.flags[0] == 0;
        scene.battleScriptLocksInput = this.flags.length > 1 && this.flags[1] == 0;
        scene.battleMode = this.mode.length > 0 ? this.mode[0] : 1;
        scene.battleBackgroundMode = this.mode.length > 1 ? this.mode[1] : 2;
        scene.battleBackgroundSnapshot = scene.session.world.useMap && scene.mapRenderer != null ? VqsvSceneView.captureBattleBackground(scene) : null;
        scene.battleResultIndex = -2;
        scene.battleBranchTarget = -1;
        scene.session.runtime.battleOverlayTicks = 1;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
        scene.session.runtime.battleStateName = "2V2_ENTRY";
        scene.battleCommandIndex = 0;
        scene.battleCommandRenderState = new VqsvBattleCommandRenderState(0);
        scene.battleLog = "B\u1eaft \u0111\u1ea7u tr\u1eadn";
        this.state = State.ENTRY;
        this.wait = 0;
        this.entered = true;
        scene.session.story.trace().add("PORTED source op54 simultaneous2v2 label=" + this.label + " enemyRows=" + Arrays.toString(this.encounter) + " playerSpecies=" + this.slots[2].speciesId + " allySpecies=" + this.slots[3].speciesId + " ownership=" + (this.playerControlsBoth ? "player-command slots2+3" : "player-command slot2,companion-ai slot3") + " playerRosterCap=" + this.playerBattleOwners.size() + " companionRoster=" + Arrays.toString(this.companionRosterSource) + " cposGroup=1 cposFrames=" + Arrays.toString(new int[]{this.cposFrameCount(0), this.cposFrameCount(1), this.cposFrameCount(2), this.cposFrameCount(3)}) + " sourceSlots=[enemy0,enemy1,player0,player1]");
        if (this.aiV2Encounter != null) {
            bl = this.aiV2Mode.canCommit(this.aiV2Encounter);
            scene.session.story.trace().add("UNIFIED-DESIGN AI-V2-C 2v2 boundary encounter=" + this.aiV2Encounter.encounterKey + " mode=" + String.valueOf((Object)this.aiV2Mode) + " memoryHorizon=" + this.aiV2Encounter.memoryHorizon + " commitEligible=" + bl + " productionDecisionOwner=" + (bl ? "ai-v2-joint" : "source-v1") + " fallbackDecisionOwner=source-v1 sourceSlots=[NPC-M01,NPC-M02,PLAYER-M01,PLAYER-M02] saveImpact=none");
        }
        this.syncRenderState(scene);
    }

    private void tickEntry(VqsvGameRuntime.Scene scene) {
        if (this.entrySlot >= this.slots.length) {
            for (int i = 0; i < this.slots.length; ++i) {
                this.applyCposFrame(i, Math.max(0, this.cposFrameCount(i) - 1));
            }
            this.beginPlayerDecisions(scene);
            return;
        }
        int n = this.cposFrameCount(this.entrySlot);
        if (n <= 0) {
            ++this.entrySlot;
            this.entryCadence = 0;
            return;
        }
        int n2 = Math.max(0, Math.min(n - 1, this.entryFrames[this.entrySlot]));
        this.applyCposFrame(this.entrySlot, n2);
        if ((this.entrySlot & 1) == 0 && this.entrySlot + 1 < this.slots.length && n2 > n - 3) {
            int n3 = this.entrySlot + 1;
            this.entryFrames[n3] = Math.min(Math.max(0, this.cposFrameCount(n3) - 1), this.entryFrames[n3] + 1);
            this.applyCposFrame(n3, this.entryFrames[n3]);
        }
        ++this.entryCadence;
        if (this.entryCadence < 2) {
            return;
        }
        this.entryCadence = 0;
        int n4 = this.entrySlot;
        this.entryFrames[n4] = this.entryFrames[n4] + 1;
        if (this.entryFrames[this.entrySlot] < n) {
            return;
        }
        this.entryFrames[this.entrySlot] = n - 1;
        this.applyCposFrame(this.entrySlot, this.entryFrames[this.entrySlot]);
        ++this.entrySlot;
    }

    private void beginPlayerDecisions(VqsvGameRuntime.Scene scene) {
        int n;
        this.processRoundStatuses(scene);
        for (n = 2; n <= 3; ++n) {
            if (this.slots[n].alive()) continue;
            this.tryRainbowCharmRevive(scene, n, "round-status");
        }
        n = this.firstDeadEnemySlotWithReserve();
        if (n >= 0) {
            this.beginForcedReplacement(scene, n, ReplacementContinuation.BEGIN_COMMANDS);
            return;
        }
        int n2 = this.firstDeadPlayerSlotWithReserve(scene);
        if (n2 >= 0) {
            this.beginForcedReplacement(scene, n2, ReplacementContinuation.BEGIN_COMMANDS);
            return;
        }
        if (this.battleFinished(scene)) {
            return;
        }
        Arrays.fill(this.playerSelections, null);
        this.enterNextPlayerCommand(scene, 2);
    }

    private void enterNextPlayerCommand(VqsvGameRuntime.Scene scene, int n) {
        int n2 = this.playerControlsBoth ? 3 : 2;
        for (int i = Math.max(2, n); i <= n2; ++i) {
            int n3;
            int n4;
            if (!this.slots[i].alive()) continue;
            if (this.slots[i].debuffRemainingActions(9) > 0 && (n4 = this.chooseAiTarget(i, n3 = this.randomUsableSkill(scene, this.slots[i], i, "player"))) >= 0) {
                this.playerSelections[i - 2] = new QueuedAction(i, n4, n3, this.slots[i], false, true);
                scene.session.story.trace().add("UNIFIED-V5 2v2 debuff9 bypasses player command actorSlot=" + i + " skill=" + n3 + " targetSlot=" + n4);
                continue;
            }
            this.enterCommandForSlot(scene, i);
            return;
        }
        this.buildRoundActions(scene);
    }

    private void enterCommandForSlot(VqsvGameRuntime.Scene scene, int n) {
        this.commandActorSlot = n;
        this.activeActorSlot = n;
        this.activeTargetSlot = -1;
        this.state = State.COMMAND;
        scene.session.runtime.battleStateName = "2V2_COMMAND_SLOT" + n;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.COMMAND;
        scene.battleCommandIndex = 0;
        scene.battleCommandRenderState = new VqsvBattleCommandRenderState(0);
        scene.battleLog = "Ch\u1ecdn h\u00e0nh \u0111\u1ed9ng cho " + this.name(n);
        this.clearEdges(scene);
    }

    private void tickCommand(VqsvGameRuntime.Scene scene) {
        int n = VqsvDoubleBattleRuntime.commandIndexAt(scene.battleHoverX, scene.battleHoverY);
        if (n >= 0) {
            scene.battleCommandIndex = n;
        }
        boolean bl = VqsvDoubleBattleRuntime.pointerClickPending(scene);
        int n2 = VqsvDoubleBattleRuntime.commandIndexAt(scene.battleClickX, scene.battleClickY);
        if (n2 >= 0) {
            scene.battleCommandIndex = n2;
            scene.key0 = true;
        } else if (bl) {
            scene.key0 = false;
        }
        VqsvDoubleBattleRuntime.clearClick(scene);
        int n3 = this.navigationDelta(scene);
        if (n3 < 0) {
            scene.battleCommandIndex = (scene.battleCommandIndex + 5) % 6;
        } else if (n3 > 0) {
            scene.battleCommandIndex = (scene.battleCommandIndex + 1) % 6;
        }
        scene.battleCommandRenderState = new VqsvBattleCommandRenderState(scene.battleCommandIndex);
        if (!this.consumeConfirm(scene)) {
            return;
        }
        if (scene.battleCommandIndex == 3) {
            if (this.slots[this.commandActorSlot].commandBlocked(StatusCommandRestrictions.Command.SWITCH_PET)) {
                scene.battleLog = "Tr\u1ea1ng th\u00e1i b\u1ecb qu\u1ea5n, kh\u00f4ng th\u1ec3 \u0111\u1ed5i s\u1ee7ng v\u1eadt";
                this.wait = 12;
                return;
            }
            this.openPetSelect(scene, this.commandActorSlot, false, ReplacementContinuation.NEXT_COMMAND);
            return;
        }
        if (scene.battleCommandIndex == 1) {
            scene.battleLog = "Tr\u1eadn chi\u1ebfn n\u00e0y kh\u00f4ng cho b\u1eaft s\u1ee7ng v\u1eadt";
            this.wait = 12;
            return;
        }
        if (scene.battleCommandIndex == 2) {
            if (this.slots[this.commandActorSlot].commandBlocked(StatusCommandRestrictions.Command.USE_ITEM)) {
                scene.battleLog = "Tr\u1ea1ng th\u00e1i b\u1ecb qu\u1ea5n, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5";
                this.wait = 12;
                return;
            }
            this.prepareItemMenu(scene);
            return;
        }
        if (scene.battleCommandIndex != 0) {
            scene.battleLog = "Tr\u1eadn ph\u1ed1i h\u1ee3p 2v2 ch\u1ec9 nh\u1eadn l\u1ec7nh chi\u1ebfn \u0111\u1ea5u.";
            this.wait = 12;
            return;
        }
        this.prepareSkillState(scene);
    }

    private void prepareItemMenu(VqsvGameRuntime.Scene scene) {
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<String> arrayList3 = new ArrayList<String>();
        ArrayList<Integer> arrayList4 = new ArrayList<Integer>();
        ArrayList<Integer> arrayList5 = new ArrayList<Integer>();
        for (BagItemState bagItemState : scene.session.inventory.bagItems.values()) {
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(bagItemState.id);
            int n = bagItemState.count - this.reservedItemCount(bagItemState.id);
            if (n <= 0 || battleItemRow == null || battleItemRow.behavior == 0) continue;
            arrayList.add(VqsvDoubleBattleRuntime.itemName(bagItemState.id));
            arrayList2.add(String.valueOf(n));
            arrayList3.add(battleItemRow.description(""));
            arrayList4.add(bagItemState.id);
            arrayList5.add(battleItemRow.iconId);
        }
        scene.battleMenuIndex = 0;
        scene.battleMenuScroll = 0;
        scene.battleMenuTitle = "\u0110\u1ea1o c\u1ee5";
        scene.battleMenuSubtitle = "S\u1ed1 l\u01b0\u1ee3ng";
        scene.battleMenuAction = "S\u1eed d\u1ee5ng";
        scene.battleMenuNames = arrayList.toArray(new String[0]);
        scene.battleMenuValues = arrayList2.toArray(new String[0]);
        scene.battleMenuDescriptions = arrayList3.toArray(new String[0]);
        scene.battleMenuIds = arrayList4.stream().mapToInt(Integer::intValue).toArray();
        scene.battleMenuIconIds = arrayList5.stream().mapToInt(Integer::intValue).toArray();
        scene.battleChoiceUi = VqsvChoiceUiView.battle(scene.battleMenuTitle, scene.battleMenuSubtitle, scene.battleMenuAction, arrayList, arrayList2, arrayList3, arrayList4, arrayList5, 0, 0);
        this.state = State.ITEM_LIST;
        scene.session.runtime.battleStateName = "2V2_ITEM_LIST_SLOT" + this.commandActorSlot;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE;
        this.clearEdges(scene);
    }

    private void tickItemList(VqsvGameRuntime.Scene scene) {
        int n;
        int n2 = scene.battleMenuIds.length;
        int n3 = VqsvBattleItemUiLayout.itemIndexAt(scene.battleHoverX, scene.battleHoverY, n2, scene.battleMenuScroll);
        if (n3 >= 0) {
            scene.battleMenuIndex = n3;
        }
        boolean bl = VqsvDoubleBattleRuntime.pointerClickPending(scene);
        int n4 = VqsvBattleItemUiLayout.itemIndexAt(scene.battleClickX, scene.battleClickY, n2, scene.battleMenuScroll);
        boolean bl2 = VqsvBattleItemUiLayout.actionHit(scene.battleClickX, scene.battleClickY);
        boolean bl3 = VqsvBattleItemUiLayout.backHit(scene.battleClickX, scene.battleClickY);
        VqsvDoubleBattleRuntime.clearClick(scene);
        if (bl3 || this.consumeBack(scene)) {
            this.enterCommandForSlot(scene, this.commandActorSlot);
            return;
        }
        if (n2 > 0) {
            n = this.verticalNavigationDelta(scene);
            if (n < 0) {
                scene.battleMenuIndex = (scene.battleMenuIndex + n2 - 1) % n2;
            }
            if (n > 0) {
                scene.battleMenuIndex = (scene.battleMenuIndex + 1) % n2;
            }
            this.syncItemMenuCursor(scene);
        }
        n = 0;
        if (n4 >= 0) {
            scene.battleMenuIndex = n4;
            this.syncItemMenuCursor(scene);
        } else if (bl2) {
            n = 1;
        } else if (!bl) {
            n = this.consumeConfirm(scene) ? 1 : 0;
        }
        if (n == 0) {
            return;
        }
        if (n2 == 0) {
            scene.battleLog = "Kh\u00f4ng c\u00f3 \u0111\u1ea1o c\u1ee5";
            this.wait = 10;
            return;
        }
        this.selectedItemId = scene.battleMenuIds[scene.battleMenuIndex];
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(this.selectedItemId);
        BattleSelectionEngine.ItemListResult itemListResult = this.selectionEngine.decideItemList(new BattleSelectionEngine.ItemListInput(true, battleItemRow == null ? -1 : battleItemRow.behavior));
        if (itemListResult.outcome != BattleSelectionEngine.ItemListOutcome.OPEN_TARGET_LIST) {
            scene.battleLog = "Trong chi\u1ebfn \u0111\u1ea5u kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng";
            this.wait = 10;
            return;
        }
        this.prepareItemTargetMenu(scene);
    }

    private void prepareItemTargetMenu(VqsvGameRuntime.Scene scene) {
        this.persistRosterUnits();
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        for (PetState petState : this.playerBattleOwners) {
            int n = scene.session.pets.roster.indexOf(petState);
            if (n < 0) continue;
            BattleUnit battleUnit = this.unitForOwner(scene, petState);
            BattleRenderUnit battleRenderUnit = VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
            arrayList.add(battleRenderUnit.name);
            arrayList2.add((String)(battleUnit.alive() ? "lv" + battleUnit.level : "KO") + " " + battleUnit.hp() + "/" + battleRenderUnit.maxHp);
            arrayList3.add(n);
        }
        scene.battleMenuIndex = 0;
        scene.battleMenuScroll = 0;
        scene.battleMenuTitle = "S\u1ee7ng v\u1eadt trong h\u00e0nh trang";
        scene.battleMenuSubtitle = VqsvDoubleBattleRuntime.itemName(this.selectedItemId);
        scene.battleMenuAction = "S\u1eed d\u1ee5ng";
        scene.battleMenuNames = arrayList.toArray(new String[0]);
        scene.battleMenuValues = arrayList2.toArray(new String[0]);
        scene.battleMenuDescriptions = new String[0];
        scene.battleMenuIds = arrayList3.stream().mapToInt(Integer::intValue).toArray();
        scene.battleMenuIconIds = new int[arrayList3.size()];
        Arrays.fill(scene.battleMenuIconIds, -1);
        scene.battleChoiceUi = VqsvChoiceUiView.battle(scene.battleMenuTitle, scene.battleMenuSubtitle, scene.battleMenuAction, arrayList, arrayList2, Collections.emptyList(), arrayList3, Collections.emptyList(), 0, 0).withVisibleRows(6);
        scene.battlePetStateDetailUi.open();
        this.state = State.ITEM_TARGET;
        scene.session.runtime.battleStateName = "2V2_ITEM_TARGET_SLOT" + this.commandActorSlot;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.PET_STATE;
        this.syncPetMenuState(scene);
        this.clearEdges(scene);
    }

    private void tickItemTarget(VqsvGameRuntime.Scene scene) {
        int n;
        int n2 = VqsvDoubleBattleRuntime.petMenuIndexAt(scene.battleHoverX, scene.battleHoverY, scene.battleMenuScroll, scene.battleMenuIds.length);
        if (n2 >= 0) {
            scene.battleMenuIndex = n2;
            this.syncPetMenuScroll(scene);
        }
        int n3 = VqsvDoubleBattleRuntime.petMenuIndexAt(scene.battleClickX, scene.battleClickY, scene.battleMenuScroll, scene.battleMenuIds.length);
        boolean bl = VqsvPetStateUiLayout.actionHit(scene.battleClickX, scene.battleClickY);
        boolean bl2 = VqsvPetStateUiLayout.backHit(scene.battleClickX, scene.battleClickY);
        boolean bl3 = VqsvDoubleBattleRuntime.pointerClickPending(scene);
        VqsvDoubleBattleRuntime.clearClick(scene);
        if (bl2 || this.consumeBack(scene)) {
            scene.battlePetStateDetailUi.close();
            this.prepareItemMenu(scene);
            return;
        }
        int n4 = scene.battleMenuIds.length;
        if (n4 > 0) {
            n = this.verticalNavigationDelta(scene);
            if (n < 0) {
                scene.battleMenuIndex = (scene.battleMenuIndex + n4 - 1) % n4;
            }
            if (n > 0) {
                scene.battleMenuIndex = (scene.battleMenuIndex + 1) % n4;
            }
            this.syncPetMenuScroll(scene);
        }
        n = 0;
        if (n3 >= 0) {
            scene.battleMenuIndex = n3;
            this.syncPetMenuScroll(scene);
        } else if (bl) {
            n = 1;
        } else if (!bl3) {
            n = this.consumeConfirm(scene) ? 1 : 0;
        }
        if (n == 0 || n4 == 0) {
            return;
        }
        int n5 = scene.battleMenuIds[scene.battleMenuIndex];
        PetState petState = scene.session.pets.roster.get(n5);
        BattleUnit battleUnit = this.unitForOwner(scene, petState);
        int n6 = VqsvSourceOps.sourceItemCount(scene, this.selectedItemId) - this.reservedItemCount(this.selectedItemId);
        int n7 = battleUnit.validateBattleItem(this.selectedItemId);
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(this.selectedItemId);
        BattleSelectionEngine.ItemTargetResult itemTargetResult = this.selectionEngine.decideItemTarget(new BattleSelectionEngine.ItemTargetInput(true, n6, true, n7, battleItemRow == null ? -1 : battleItemRow.behavior));
        if (itemTargetResult.outcome != BattleSelectionEngine.ItemTargetOutcome.APPLY_ITEM) {
            scene.battleLog = itemTargetResult.outcome == BattleSelectionEngine.ItemTargetOutcome.NO_ITEM_COUNT ? "\u0110\u00e3 kh\u00f4ng c\u00f3 \u0111\u1ea1o n\u00e0y c\u1ee5, th\u1ec9nh mua s\u1eafm" : VqsvDoubleBattleRuntime.itemWarning(itemTargetResult.validationCode);
            this.setPetMenuMessage(scene, scene.battleLog);
            this.wait = 10;
            return;
        }
        int n8 = this.slotOf(battleUnit);
        this.playerSelections[this.commandActorSlot - 2] = QueuedAction.playerItem(this.commandActorSlot, n8, this.selectedItemId, this.slots[this.commandActorSlot], petState);
        scene.session.story.trace().add("UNIFIED-DESIGN 2v2 player item queued actorSlot=" + this.commandActorSlot + " targetRoster=" + n5 + " targetSlot=" + n8 + " item=" + this.selectedItemId + " inventoryMutation=false");
        scene.battlePetStateDetailUi.close();
        this.enterNextPlayerCommand(scene, this.commandActorSlot + 1);
    }

    private void syncItemMenuCursor(VqsvGameRuntime.Scene scene) {
        int n = scene.battleMenuIds.length;
        int n2 = Math.max(0, n - 5);
        if (scene.battleMenuIndex < scene.battleMenuScroll) {
            scene.battleMenuScroll = scene.battleMenuIndex;
        }
        if (scene.battleMenuIndex >= scene.battleMenuScroll + 5) {
            scene.battleMenuScroll = scene.battleMenuIndex - 5 + 1;
        }
        scene.battleMenuScroll = Math.max(0, Math.min(n2, scene.battleMenuScroll));
        scene.battleChoiceUi = scene.battleChoiceUi.withViewportScroll(scene.battleMenuIndex, scene.battleMenuScroll);
    }

    private int reservedItemCount(int n) {
        int n2 = 0;
        for (QueuedAction queuedAction : this.playerSelections) {
            if (queuedAction == null || !queuedAction.playerItem || queuedAction.itemId != n) continue;
            ++n2;
        }
        return n2;
    }

    private static String itemName(int n) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        return battleItemRow == null ? "Item " + n : battleItemRow.name("Item " + n);
    }

    private static String itemWarning(int n) {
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

    private void prepareSkillState(VqsvGameRuntime.Scene scene) {
        this.selectedSkillIndex = this.firstUsableSkillIndex(this.slots[this.commandActorSlot]);
        this.skillScroll = 0;
        this.state = State.SKILL;
        scene.session.runtime.battleStateName = "2V2_SKILL";
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.CHOICE_SKILL;
        this.syncSkillState(scene);
        this.clearEdges(scene);
    }

    private void tickSkill(VqsvGameRuntime.Scene scene) {
        int n = this.skillCount(this.slots[this.commandActorSlot]);
        if (n == 0) {
            throw new IllegalStateException("2v2 player has no battle skill");
        }
        int n2 = VqsvDoubleBattleRuntime.skillIndexAt(scene.battleHoverX, scene.battleHoverY, n, this.skillScroll);
        if (n2 >= 0) {
            this.selectedSkillIndex = n2;
        }
        boolean bl = VqsvDoubleBattleRuntime.pointerClickPending(scene);
        int n3 = VqsvDoubleBattleRuntime.skillIndexAt(scene.battleClickX, scene.battleClickY, n, this.skillScroll);
        boolean bl2 = VqsvBattleSkillUiLayout.actionHit(scene.battleClickX, scene.battleClickY);
        if (n3 >= 0) {
            this.selectedSkillIndex = n3;
            scene.key0 = true;
        }
        boolean bl3 = VqsvBattleSkillUiLayout.backHit(scene.battleClickX, scene.battleClickY);
        if (bl2) {
            scene.key0 = true;
        }
        if (bl && n3 < 0 && !bl3 && !bl2) {
            scene.key0 = false;
        }
        VqsvDoubleBattleRuntime.clearClick(scene);
        if (bl3 || this.consumeBack(scene)) {
            this.enterCommandForSlot(scene, this.commandActorSlot);
            return;
        }
        int n4 = this.navigationDelta(scene);
        if (n4 < 0) {
            this.selectedSkillIndex = (this.selectedSkillIndex + n - 1) % n;
        } else if (n4 > 0) {
            this.selectedSkillIndex = (this.selectedSkillIndex + 1) % n;
        }
        this.syncSkillState(scene);
        if (!this.consumeConfirm(scene)) {
            return;
        }
        this.selectedSkillId = this.slots[this.commandActorSlot].skillAt(this.selectedSkillIndex);
        if (!this.slots[this.commandActorSlot].hasSkillPp(this.selectedSkillIndex)) {
            scene.battleLog = "K\u1ef9 n\u0103ng \u0111\u00e3 h\u1ebft PP.";
            this.wait = 10;
            return;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.selectedSkillId);
        if (battleSkillRow != null && !this.slots[this.commandActorSlot].canUseSkillTier(battleSkillRow.learnTier)) {
            scene.battleLog = "Phong B\u1ebf: kh\u00f4ng th\u1ec3 d\u00f9ng Skill Tier 2\u20133.";
            this.wait = 10;
            return;
        }
        this.targetSlots = this.legalTargets(this.commandActorSlot, this.selectedSkillId);
        if (this.targetSlots.length == 0) {
            scene.battleLog = "Kh\u00f4ng c\u00f2n m\u1ee5c ti\u00eau h\u1ee3p l\u1ec7.";
            this.wait = 10;
            return;
        }
        this.selectedTargetIndex = 0;
        this.state = State.TARGET;
        scene.session.runtime.battleStateName = "2V2_TARGET";
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.TARGET;
        this.syncTargetState(scene);
        this.clearEdges(scene);
    }

    private void tickTarget(VqsvGameRuntime.Scene scene) {
        boolean bl;
        int n = this.targetIndexAt(scene.battleHoverX, scene.battleHoverY);
        if (n >= 0) {
            this.selectedTargetIndex = n;
        }
        boolean bl2 = VqsvDoubleBattleRuntime.pointerClickPending(scene);
        int n2 = this.targetIndexAt(scene.battleClickX, scene.battleClickY);
        if (n2 >= 0) {
            this.selectedTargetIndex = n2;
            scene.key0 = true;
        }
        boolean bl3 = bl = scene.battleClickX >= 0 && scene.battleClickY >= 286 && scene.battleClickX <= 38 && scene.battleClickY <= 319;
        if (bl2 && n2 < 0 && !bl) {
            scene.key0 = false;
        }
        VqsvDoubleBattleRuntime.clearClick(scene);
        if (bl || this.consumeBack(scene)) {
            scene.key0 = false;
            this.prepareSkillState(scene);
            return;
        }
        int n3 = this.navigationDelta(scene);
        if (n3 < 0) {
            this.selectedTargetIndex = (this.selectedTargetIndex + this.targetSlots.length - 1) % this.targetSlots.length;
        } else if (n3 > 0) {
            this.selectedTargetIndex = (this.selectedTargetIndex + 1) % this.targetSlots.length;
        }
        this.syncTargetState(scene);
        if (this.consumeConfirm(scene)) {
            int n4 = this.targetSlots[this.selectedTargetIndex];
            this.playerSelections[this.commandActorSlot - 2] = new QueuedAction(this.commandActorSlot, n4, this.selectedSkillId, this.slots[this.commandActorSlot]);
            scene.session.story.trace().add("PORTED source op54 player command slot=" + this.commandActorSlot + " skill=" + this.selectedSkillId + " targetSlot=" + n4);
            this.enterNextPlayerCommand(scene, this.commandActorSlot + 1);
        }
    }

    private void buildRoundActions(VqsvGameRuntime.Scene scene) {
        int n;
        int n2;
        this.actions.clear();
        Arrays.fill(this.actedThisRound, false);
        for (QueuedAction queuedAction3 : this.playerSelections) {
            if (queuedAction3 == null || this.slots[queuedAction3.actorSlot] != queuedAction3.actor || !queuedAction3.actor.alive()) continue;
            this.actions.add(queuedAction3);
        }
        if (!this.playerControlsBoth && this.slots[3].alive()) {
            int n3;
            int n4;
            BattleAiDecision battleAiDecision = this.chooseAiDecision(scene, 3, BattleAiProfile.COMPANION, 0);
            n2 = battleAiDecision.skillId;
            int n5 = n4 = this.slots[3].debuffRemainingActions(9) > 0 ? 1 : 0;
            if (n4 != 0) {
                n2 = this.randomUsableSkill(scene, this.slots[3], 3, "ally");
            }
            int n6 = n3 = n4 != 0 ? this.chooseAiTarget(3, n2) : this.slotOf(battleAiDecision.target);
            if (n2 >= 0 && n3 >= 0) {
                this.actions.add(new QueuedAction(3, n3, n2, this.slots[3], false, n4 != 0));
                this.rememberAiSkill(this.slots[3], n2);
                scene.session.story.trace().add("UNIFIED-DESIGN BattleAI 2v2 companion slot=3 skill=" + n2 + " targetSlot=" + n3 + " rationale=" + battleAiDecision.rationale);
            }
        }
        BattleAiDecision[] battleAiDecisionArray = new BattleAiDecision[2];
        n2 = this.enemyAiItemsRemaining;
        for (int n7 : new int[]{0, 1}) {
            BattleAiDecision battleAiDecision;
            if (!this.slots[n7].alive()) continue;
            battleAiDecisionArray[n7] = battleAiDecision = this.chooseAiDecision(scene, n7, this.enemyAiProfile, n2);
            if (battleAiDecision.type != BattleAiDecision.Type.ITEM || this.slotOf(battleAiDecision.target) < 0) continue;
            n2 = Math.max(0, n2 - 1);
        }
        Object object = Arrays.asList(battleAiDecisionArray);
        int n8 = n = this.slots[0].alive() && this.slots[1].alive() && this.slots[0].debuffRemainingActions(9) <= 0 && this.slots[1].debuffRemainingActions(9) <= 0 ? 1 : 0;
        if (n != 0) {
            object = this.inspectAiV2JointRound(scene, (List<BattleAiDecision>)object);
        }
        for (int n9 : new int[]{0, 1}) {
            int n10;
            boolean bl;
            int n11;
            BattleAiDecision battleAiDecision;
            if (!this.slots[n9].alive() || (battleAiDecision = (BattleAiDecision)object.get(n9)) == null) continue;
            if (battleAiDecision.type == BattleAiDecision.Type.ITEM) {
                n11 = this.slotOf(battleAiDecision.target);
                if (n11 < 0) continue;
                this.actions.add(QueuedAction.item(n9, n11, battleAiDecision.itemId, this.slots[n9]));
                this.enemyAiItemsRemaining = Math.max(0, this.enemyAiItemsRemaining - 1);
                this.observeAiV2Item(n9, battleAiDecision.itemId);
                scene.session.story.trace().add("UNIFIED-DESIGN BattleAI 2v2 virtual item queued tier=" + String.valueOf((Object)this.enemyAiProfile.tier) + " actorSlot=" + n9 + " targetSlot=" + n11 + " item=" + battleAiDecision.itemId + " remainingBudget=" + this.enemyAiItemsRemaining);
                continue;
            }
            n11 = battleAiDecision.skillId;
            boolean bl2 = bl = this.slots[n9].debuffRemainingActions(9) > 0;
            if (bl) {
                n11 = this.randomUsableSkill(scene, this.slots[n9], n9, "enemy");
            }
            int n12 = n10 = bl ? this.chooseAiTarget(n9, n11) : this.slotOf(battleAiDecision.target);
            if (n11 < 0 || n10 < 0) continue;
            this.actions.add(new QueuedAction(n9, n10, n11, this.slots[n9], false, bl));
            this.rememberAiSkill(this.slots[n9], n11);
            scene.session.story.trace().add("UNIFIED-DESIGN BattleAI 2v2 enemy tier=" + String.valueOf((Object)this.enemyAiProfile.tier) + " actorSlot=" + n9 + " skill=" + n11 + " targetSlot=" + n10 + " score=" + battleAiDecision.score + " rationale=" + battleAiDecision.rationale);
        }
        this.actions.sort((queuedAction, queuedAction2) -> VqsvDoubleBattleRuntime.compareActionOrder(queuedAction.actor, queuedAction.actorSlot, queuedAction2.actor, queuedAction2.actorSlot));
        this.actionIndex = 0;
        this.state = State.RESOLVE;
        scene.session.runtime.battleStateName = "2V2_RESOLVE";
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
        scene.battleLog = "L\u01b0\u1ee3t " + this.turn + " b\u1eaft \u0111\u1ea7u.";
        this.wait = 8;
    }

    private void tickResolve(VqsvGameRuntime.Scene scene) {
        boolean bl;
        int n;
        int n3;
        for (n3 = 2; n3 <= 3 && this.rainbowCharms != null; ++n3) {
            n = this.rainbowCharms.tryEmergencyHeal(this.slots[n3]);
            if (n <= 0) continue;
            this.displayHp[n3] = this.slots[n3].hp();
            scene.battleLog = "B\u00f9a Cao c\u1ea5p tr\u1ecb li\u1ec7u h\u1ed3i " + n + " HP.";
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM 2v2 emergency_self_heal slot=" + n3 + " amount=" + n + " hp=" + this.slots[n3].hp());
            break;
        }
        if ((n3 = this.firstDeadEnemySlotWithReserve()) >= 0) {
            this.beginForcedReplacement(scene, n3, ReplacementContinuation.RESOLVE);
            return;
        }
        n = this.firstDeadPlayerSlotWithReserve(scene);
        if (n >= 0) {
            this.beginForcedReplacement(scene, n, ReplacementContinuation.RESOLVE);
            return;
        }
        if (this.actionIndex >= this.actions.size()) {
            if (this.battleFinished(scene)) {
                return;
            }
            for (int i = 0; i < this.slots.length; ++i) {
                this.slots[i].tickVqsv4BleedingRoundEnd();
                this.traitProjection.onRoundEnd(this.slots[i], i, this.turn, this.actionIndex);
            }
            ++this.turn;
            this.beginPlayerDecisions(scene);
            return;
        }
        QueuedAction queuedAction = this.actions.get(this.actionIndex++);
        BattleUnit battleUnit = queuedAction.actor;
        if (this.slots[queuedAction.actorSlot] != battleUnit || !battleUnit.alive()) {
            this.wait = 2;
            return;
        }
        this.actedThisRound[queuedAction.actorSlot] = true;
        boolean bl2 = !queuedAction.buff12SecondaryHit && battleUnit.consumePetrifiedAction();
        boolean bl3 = bl = !bl2 && !queuedAction.buff12SecondaryHit && battleUnit.consumeVqsv4SleepAction();
        if (bl2 || bl) {
            scene.battleLog = "H\u00f3a \u0110\u00e1 c\u00f3 hi\u1ec7u l\u1ef1c: " + this.name(queuedAction.actorSlot) + " m\u1ea5t h\u00e0nh \u0111\u1ed9ng k\u1ebf ti\u1ebfp.";
            if (bl) {
                scene.battleLog = "Ng\u1ee7 c\u00f3 hi\u1ec7u l\u1ef1c: " + this.name(queuedAction.actorSlot) + " m\u1ea5t h\u00e0nh \u0111\u1ed9ng k\u1ebf ti\u1ebfp.";
            }
            scene.session.story.trace().add("CVST-C2A 2v2 petrified action consumed turn=" + this.turn + " slot=" + queuedAction.actorSlot);
            this.wait = 10;
            return;
        }
        if (queuedAction.itemId >= 0) {
            BattleItemRow battleItemRow;
            int n4;
            BattleUnit battleUnit2 = queuedAction.playerItem ? this.unitForOwner(scene, queuedAction.itemTargetOwner) : this.slots[queuedAction.targetSlot];
            int n5 = this.slotOf(battleUnit2);
            int n6 = queuedAction.playerItem ? VqsvSourceOps.sourceItemCount(scene, queuedAction.itemId) : -1;
            int n7 = n4 = battleUnit2 == null ? 1 : battleUnit2.validateBattleItem(queuedAction.itemId);
            if (queuedAction.playerItem && (n6 <= 0 || n4 != -1)) {
                battleUnit.completeBattleAction();
                scene.battleLog = n6 <= 0 ? "\u0110\u00e3 kh\u00f4ng c\u00f3 \u0111\u1ea1o n\u00e0y c\u1ee5, th\u1ec9nh mua s\u1eafm" : VqsvDoubleBattleRuntime.itemWarning(n4);
                scene.session.story.trace().add("UNIFIED-DESIGN 2v2 player item rejected actorSlot=" + queuedAction.actorSlot + " item=" + queuedAction.itemId + " count=" + n6 + " validation=" + n4 + " playerInventoryMutation=false");
                this.wait = 12;
                return;
            }
            int n8 = n5 >= 0 ? n5 : queuedAction.actorSlot;
            BattleItemUseResult battleItemUseResult = battleUnit2.applyBattleItem(queuedAction.itemId, n2 -> this.projectBattleHealing(battleUnit, queuedAction.actorSlot, battleUnit2, n8, n2));
            if (battleItemUseResult.hpAfter > battleItemUseResult.hpBefore) {
                this.traitProjection.afterHealing(battleUnit2, n8, this.turn);
            }
            if (queuedAction.playerItem) {
                VqsvSourceOps.sourceRemoveItem(scene, queuedAction.itemId, 1);
                BattlePetStateAdapter.persist(queuedAction.itemTargetOwner, battleUnit2);
            }
            this.campaignTelemetry.recordItem(queuedAction.actorSlot >= 2);
            if (n5 >= 0) {
                this.displayHp[n5] = battleUnit2.hp();
            }
            String string = (battleItemRow = VqsvBattleTables.instance().item(queuedAction.itemId)) == null ? "\u0110\u1ea1o c\u1ee5 " + queuedAction.itemId : battleItemRow.name("\u0110\u1ea1o c\u1ee5 " + queuedAction.itemId);
            scene.battleLog = this.name(queuedAction.actorSlot) + " d\u00f9ng " + string + ".";
            battleUnit.completeBattleAction();
            scene.session.story.trace().add((queuedAction.playerItem ? "UNIFIED-DESIGN 2v2 player item apply" : "UNIFIED-DESIGN BattleAI 2v2 virtual item apply") + " actorSlot=" + queuedAction.actorSlot + " targetSlot=" + n5 + " item=" + queuedAction.itemId + " hp=" + battleItemUseResult.hpBefore + "->" + battleItemUseResult.hpAfter + " pp=" + battleItemUseResult.ppBefore + "->" + battleItemUseResult.ppAfter + " debuffs=" + battleItemUseResult.debuffsBefore + "->" + battleItemUseResult.debuffsAfter + " playerInventoryMutation=" + queuedAction.playerItem + (String)(queuedAction.playerItem ? " remaining=" + VqsvSourceOps.sourceItemCount(scene, queuedAction.itemId) : ""));
            this.wait = 12;
            return;
        }
        int n9 = queuedAction.targetSlot;
        if (!this.slots[n9].alive()) {
            n9 = this.chooseAiTarget(queuedAction.actorSlot, queuedAction.skillId);
        }
        if (n9 < 0) {
            this.wait = 2;
            return;
        }
        BattleUnit battleUnit3 = this.slots[n9];
        this.prepareAction(scene, queuedAction, n9, battleUnit, battleUnit3);
    }

    private void prepareAction(VqsvGameRuntime.Scene scene, QueuedAction queuedAction, int n, BattleUnit battleUnit, BattleUnit battleUnit2) {
        int n2;
        boolean bl;
        int n3 = queuedAction.skillId;
        boolean bl2 = queuedAction.controlSkillResolved;
        if (!queuedAction.buff12SecondaryHit && battleUnit.debuffRemainingActions(9) > 0 && !bl2) {
            n3 = this.randomUsableSkill(scene, battleUnit, queuedAction.actorSlot, "late");
            n = this.chooseAiTarget(queuedAction.actorSlot, n3);
            if (n >= 0) {
                battleUnit2 = this.slots[n];
            }
            bl2 = true;
        }
        this.actionConsumeDebuff8 = !queuedAction.buff12SecondaryHit && battleUnit.debuffRemainingActions(8) > 0;
        this.actionConsumeDebuff9 = !queuedAction.buff12SecondaryHit && battleUnit.debuffRemainingActions(9) > 0;
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n3);
        boolean bl3 = battleSkillRow != null && battleSkillRow.powerPercent > 0;
        boolean bl4 = bl = queuedAction.buff12SecondaryHit && battleUnit2 == battleUnit;
        if (bl3 && this.actionConsumeDebuff8) {
            n2 = SOURCE_RANDOM.a("battle.2v2.debuff8.selfHit.slot" + queuedAction.actorSlot, 100, scene.session.story.trace());
            boolean bl5 = bl = n2 < LietHoaDebuffMechanics.actionSelfHitChance(8);
        }
        if (bl3 && this.actionConsumeDebuff9) {
            n2 = SOURCE_RANDOM.a("battle.2v2.debuff9.selfHit.slot" + queuedAction.actorSlot, 100, scene.session.story.trace());
            bl |= n2 < LietHoaDebuffMechanics.actionSelfHitChance(9);
        }
        BattleTargetOwnership battleTargetOwnership = BattleTargetOwnership.resolve(battleUnit, queuedAction.actorSlot, battleUnit2, n, bl);
        if (bl) {
            scene.session.story.trace().add("UNIFIED-V5 2v2 controlled self-hit actorSlot=" + queuedAction.actorSlot + " declaredTargetSlot=" + battleTargetOwnership.declaredTargetSlot + " damageReceiverSlot=" + battleTargetOwnership.damageReceiverSlot + " skill=" + n3 + " debuff8=" + this.actionConsumeDebuff8 + " debuff9=" + this.actionConsumeDebuff9 + " opponentDamage=0");
        }
        this.actionControlledSelfHit = bl;
        this.currentAction = queuedAction;
        this.actionActor = battleUnit;
        this.actionTarget = battleUnit2;
        this.actionDamageReceiver = battleTargetOwnership.damageReceiver;
        this.actionActorSlot = queuedAction.actorSlot;
        this.actionTargetSlot = n;
        this.actionDamageReceiverSlot = battleTargetOwnership.damageReceiverSlot;
        BattleTargetTrace.emit(scene.session.story.trace(), "2V2_PREPARE", this.turn, n3, -1, battleUnit, battleUnit2, this.actionDamageReceiver, this.actionControlledSelfHit);
        this.actionSkillId = n3;
        this.actionBuff12SecondaryHit = queuedAction.buff12SecondaryHit;
        this.actionGroupSecondaryHit = queuedAction.groupSecondary;
        this.actionSecondaryPowerPercent = queuedAction.secondaryPowerPercent;
        this.activeActorSlot = this.actionActorSlot;
        this.activeTargetSlot = this.actionTargetSlot;
        if (this.actionBuff12SecondaryHit) {
            this.actionActor.target = this.actionTarget;
            this.actionActor.selectedSkillId = this.actionSkillId;
        } else {
            this.actionActor.selectSkill(this.actionSkillId, this.actionTarget);
        }
        this.actionActor.selectedTargetSlot = (byte)this.actionTargetSlot;
        this.actionEffectRow = queuedAction.groupSecondary ? new byte[]{} : VqsvBattleAnimationTables.instance().effectRow(this.actionSkillId);
        this.actionRainbowSkillAnimation = !queuedAction.groupSecondary && battleSkillRow != null && battleSkillRow.unifiedV5() ? RainbowSkillAnimationPlayback.start(battleSkillRow.stableKey) : null;
        this.actionEffectChunk = 0;
        this.actionActorAnimation = null;
        this.actionSpecialActive = false;
        this.actionSpecialTicks = 0;
        this.actionSpecialType = -1;
        this.actionSpecialRow = new short[0];
        this.actionEffectSlot = -1;
        this.actionDamageResult = null;
        this.actionDamage = 0;
        this.actionHit = true;
        this.actionCommittedDamage = 0;
        this.actionTargetHadBuff2 = false;
        this.actionTargetBuff2Percent = 0;
        this.actionTargetHadBuff5 = false;
        this.actionTargetBuff5Chance = 0;
        this.actionHitRoll = -1;
        this.actionMissChance = 0;
        this.actionDamageApplied = false;
        this.actionHpTweenActive = false;
        this.actionHpTweenStep = 0;
        this.actionHpTweenAccum = 0;
        this.actionHpTweenDelay = 0;
        this.actionPostApplied = false;
        this.actionPostText = "";
        this.actionPostSlot = -1;
        this.actionDeathActive = false;
        this.actionDeathTicks = 0;
        this.actionDeathDuration = 0;
        this.actionDeathSlot = -1;
        this.actionLEffectActive = false;
        this.actionLEffectDrawAfter = false;
        this.actionLEffectTicks = 0;
        this.actionLEffectSpeffectId = -1;
        this.actionLEffectRow = new short[0];
        Arrays.fill(this.actionHidden, false);
        Arrays.fill(this.spriteStates, 0);
        for (int i = 0; i < this.spriteStateStartTicks.length; ++i) {
            this.spriteStateStartTicks[i] = scene.battleAnimationTick;
        }
        this.actionPhase = 0;
        this.actionTicks = 0;
        this.state = State.ACTION;
        scene.session.runtime.battleStateName = "2V2_ACTION_SLOT" + this.actionActorSlot;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
        scene.battleLog = this.name(this.actionActorSlot) + " d\u00f9ng " + this.actionSkillName();
        if (this.actionRainbowSkillAnimation != null) {
            this.actionEffectSlot = this.actionTargetSlot;
            this.setActionSpriteState(scene, this.actionActorSlot, 1);
            scene.session.story.trace().add("UNIFIED-V5 2v2 C\u1ea7u V\u1ed3ng source VFX start skill=" + this.actionSkillId + " actorSlot=" + this.actionActorSlot + " targetSlot=" + this.actionTargetSlot);
        } else {
            this.enterActionEffectChunk(scene);
        }
        scene.session.story.trace().add("PORTED/PARTIAL source op54 P7 prepare turn=" + this.turn + " actorSlot=" + this.actionActorSlot + " targetSlot=" + this.actionTargetSlot + " skill=" + this.actionSkillId + " effectChunks=" + this.actionEffectChunkCount());
    }

    private void tickAction(VqsvGameRuntime.Scene scene) {
        if (this.actionPhase == 0) {
            boolean bl;
            ++this.actionTicks;
            this.tickActionLEffect(scene);
            if (this.tickActionEffectSequence(scene)) {
                return;
            }
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.actionSkillId);
            boolean bl2 = bl = battleSkillRow != null && BATTLE_ACTION_ENGINE.decideDamageRoute(battleSkillRow.powerPercent) == BattleActionEngine.ActionDamageOutcome.NO_DAMAGE;
            if (bl) {
                this.applyActionPostEffects(scene);
                this.actionPhase = 2;
                this.actionTicks = 0;
                return;
            }
            this.applyActionDamage(scene);
            this.actionPhase = 1;
            this.actionTicks = 0;
            return;
        }
        if (this.actionPhase == 1) {
            ++this.actionTicks;
            this.tickActionHpTween();
            if (this.actionTicks == 6 && this.actionDamageReceiver.alive()) {
                this.setActionSpriteState(scene, this.actionDamageReceiverSlot, 0);
            }
            if (this.actionDamageTextActive() || this.actionHpTweenActive) {
                return;
            }
            if (!this.actionDamageReceiver.alive() && !this.actionDeathActive && this.actionDeathSlot < 0) {
                this.startActionDeath(scene, this.actionDamageReceiverSlot);
                return;
            }
            if (this.actionDeathActive) {
                ++this.actionDeathTicks;
                if (this.actionDeathTicks < this.actionDeathDuration) {
                    return;
                }
                this.actionDeathActive = false;
                this.slotVisible[this.actionDeathSlot] = false;
            }
            if (this.actionDamageReceiver.alive()) {
                this.applyActionPostEffects(scene);
            }
            this.actionPhase = 2;
            this.actionTicks = 0;
            return;
        }
        if (this.actionPhase == 2) {
            ++this.actionTicks;
            if (this.actionTicks < 6) {
                return;
            }
            if (this.actionActor != this.actionTarget && !this.actionActor.alive() && this.slotVisible[this.actionActorSlot]) {
                this.startActionDeath(scene, this.actionActorSlot);
                this.actionPhase = 4;
                this.actionTicks = 0;
                return;
            }
            this.actionPhase = 3;
            this.actionTicks = 0;
            return;
        }
        if (this.actionPhase == 4) {
            ++this.actionDeathTicks;
            if (this.actionDeathTicks < this.actionDeathDuration) {
                return;
            }
            this.actionDeathActive = false;
            this.slotVisible[this.actionDeathSlot] = false;
            this.actionPhase = 3;
            this.actionTicks = 0;
            return;
        }
        ++this.actionTicks;
        if (this.actionTicks < 6) {
            return;
        }
        this.finishAction(scene);
    }

    private void enterActionEffectChunk(VqsvGameRuntime.Scene scene) {
        if (this.actionEffectChunk >= this.actionEffectChunkCount()) {
            this.actionActorAnimation = null;
            this.actionSpecialActive = false;
            this.actionEffectSlot = -1;
            return;
        }
        int n = this.actionEffectValue(0);
        int n2 = this.actionEffectSlot = n == 0 ? this.actionTargetSlot : this.actionActorSlot;
        if (this.actionEffectChunk == 0 && n == 0) {
            this.setActionSpriteState(scene, this.actionActorSlot, 1);
        }
        this.actionActorAnimation = null;
        this.actionSpecialActive = this.actionEffectValue(1) == 1;
        this.actionSpecialTicks = 0;
        this.actionSpecialType = -1;
        this.actionSpecialRow = new short[0];
        if (this.actionSpecialActive) {
            this.actionSpecialRow = VqsvBattleAnimationTables.instance().speffectRow(this.actionEffectValue(2));
            this.actionSpecialType = this.actionSpecialRow.length == 0 ? -1 : this.actionSpecialRow[0];
            this.actionHidden[this.actionEffectSlot] = VqsvDoubleBattleRuntime.isSupportedActionSpecialType(this.actionSpecialType);
        } else {
            this.actionActorAnimation = new P7ActorAnimation(this.actionEffectSlot >= 2, this.actionEffectValue(2), this.actionEffectValue(3));
            this.actionActorAnimation.start();
        }
        scene.session.story.trace().add("PORTED/PARTIAL source op54 P7 chunk=" + this.actionEffectChunk + " ownerSlot=" + this.actionEffectSlot + " special=" + this.actionSpecialActive + " effectId=" + this.actionEffectValue(2) + " state=" + this.actionEffectValue(3));
    }

    private boolean tickActionEffectSequence(VqsvGameRuntime.Scene scene) {
        int n;
        if (this.actionRainbowSkillAnimation != null) {
            if (this.actionRainbowSkillAnimation.active()) {
                this.actionRainbowSkillAnimation.tick();
                if (this.actionRainbowSkillAnimation.active()) {
                    return true;
                }
            }
            this.setActionSpriteState(scene, this.actionActorSlot, 0);
            return false;
        }
        if (this.actionEffectChunk >= this.actionEffectChunkCount()) {
            return false;
        }
        if (this.actionSpecialActive) {
            ++this.actionSpecialTicks;
            if (this.actionSpecialTicks <= this.actionSpecialDuration()) {
                return true;
            }
            this.actionHidden[this.actionEffectSlot] = false;
            return this.advanceActionEffectChunk(scene);
        }
        if (this.actionActorAnimation == null) {
            return this.advanceActionEffectChunk(scene);
        }
        int n2 = this.actionEffectValue(5);
        if (n2 >= 0 && this.actionActorAnimation.frame(n2)) {
            this.setActionSpriteState(scene, this.actionEffectSlot, this.actionEffectValue(6));
        }
        if ((n = this.actionEffectValue(4)) >= 0 && this.actionActorAnimation.frame(n) && this.actionEffectChunk + 1 < this.actionEffectChunkCount()) {
            this.actionActorAnimation.stop();
            return this.advanceActionEffectChunk(scene);
        }
        if (this.actionActorAnimation.lastFrame()) {
            this.actionActorAnimation.stop();
            return this.advanceActionEffectChunk(scene);
        }
        this.actionActorAnimation.tick();
        return true;
    }

    private boolean advanceActionEffectChunk(VqsvGameRuntime.Scene scene) {
        ++this.actionEffectChunk;
        if (this.actionEffectChunk >= this.actionEffectChunkCount()) {
            this.actionActorAnimation = null;
            this.actionSpecialActive = false;
            this.actionEffectSlot = -1;
            return false;
        }
        this.enterActionEffectChunk(scene);
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    private void applyActionDamage(VqsvGameRuntime.Scene var1_1) {
        block20: {
            if (this.actionDamageApplied) {
                return;
            }
            if (this.actionDamageReceiver == null) {
                this.actionDamageReceiver = this.actionTarget;
                this.actionDamageReceiverSlot = this.actionTargetSlot;
            }
            BattleUnit.setRandomTrace(VqsvDoubleBattleRuntime.BATTLE_RANDOM, var1_1.session.story.trace(), "battle.2v2.P7.slot" + this.actionActorSlot + ".skill" + this.actionSkillId);
            try {
                var2_2 = this.traitProjection.projectTargetDefenseIgnorePercent(this.actionActor, this.actionActorSlot, this.actionDamageReceiver, this.actionDamageReceiverSlot, this.turn, this.actionIndex);
                this.actionDamageResult = this.actionActor.computeDamage(this.actionDamageReceiver, var2_2, this.actionBuff12SecondaryHit != false ? this.actionSecondaryPowerPercent : -1, this.actionBuff12SecondaryHit, this.actionTargetSlot < 0 || this.actedThisRound[this.actionTargetSlot] == false, new PetTraitStatusAttemptBridge(this.traitProjection, this.actionActor, this.actionActorSlot, this.actionDamageReceiver, this.actionDamageReceiverSlot, this.turn, this.actionIndex));
            }
            finally {
                BattleUnit.clearRandomTrace();
            }
            var2_2 = VqsvDoubleBattleRuntime.BATTLE_ACTION_ENGINE.calculateMissChance(new BattleActionEngine.HitChanceInput(this.actionActor.sourceHitCheckSpeed(), this.actionDamageReceiver.currentStats[4], this.actionActor.hasDebuff(4), this.actionActor.hasDebuff(4) != false ? this.actionActor.debuffSlots[4][1] : 0, this.actionActor.hasSourceHeldItem(9)));
            this.actionMissChance = this.traitProjection.projectMissChance(this.actionActor, this.actionActorSlot, this.actionDamageReceiver, this.actionDamageReceiverSlot, this.turn, this.actionIndex, var2_2, this.actionActor.hasSourceHeldItem(9), this.actionActor.hasDebuff(4) != false ? this.actionActor.debuffSlots[4][1] : 0);
            this.actionHitRoll = VqsvDoubleBattleRuntime.SOURCE_RANDOM.a("battle.2v2.P7.skill" + this.actionSkillId + ".hitroll", 100, var1_1.session.story.trace());
            var3_4 = VqsvDoubleBattleRuntime.BATTLE_ACTION_ENGINE.planActionResolution(new BattleActionEngine.ActionResolutionInput(this.actionDamageResult.resolvedDamage(), this.actionMissChance, this.actionHitRoll, this.actionDamageResult.hasSourceImmediateSideEffects()));
            this.actionDamage = var3_4.damage;
            this.actionHit = var3_4.hit;
            var4_5 = false;
            if (this.actionHit && this.rainbowCharms != null && this.actionDamageReceiver.ownerSide == 0) {
                v0 = var5_6 = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.EVASION) != false ? VqsvDoubleBattleRuntime.SOURCE_RANDOM.a("battle.2v2.rainbowCharm.evasion", 100, var1_1.session.story.trace()) : -1;
                if (this.rainbowCharms.tryEvade(this.actionDamageReceiver, this.actionActor.hasSourceHeldItem(9), var5_6)) {
                    this.actionHit = false;
                    this.actionDamage = 0;
                    var4_5 = true;
                    var1_1.session.story.trace().add("UNIFIED RAINBOW-CHARM 2v2 evasion_proc roll=" + var5_6 + " targetSlot=" + this.actionDamageReceiverSlot);
                }
            }
            this.actionTargetHadBuff2 = (var5_6 = this.actionDamageResult.clearsTargetBuffsBeforeDamage()) == 0 && this.actionDamageReceiver.hasBuff(2) != false;
            this.actionTargetBuff2Percent = this.actionTargetHadBuff2 != false ? this.actionDamageReceiver.buffSlots[2][2] : 0;
            this.actionTargetHadBuff5 = var5_6 == 0 && this.actionDamageReceiver.hasBuff(5) != false;
            this.actionTargetBuff5Chance = this.actionTargetHadBuff5 != false ? this.actionDamageReceiver.buffSlots[5][1] : 0;
            BattleUnit.setRandomTrace(VqsvDoubleBattleRuntime.BATTLE_RANDOM, var1_1.session.story.trace(), "battle.2v2.P7.traits.slot" + this.actionActorSlot + ".skill" + this.actionSkillId);
            try {
                this.actionDamage = this.traitProjection.beforeDirectDamage(this.actionActor, this.actionActorSlot, this.actionDamageReceiver, this.actionDamageReceiverSlot, this.turn, this.actionIndex, this.actionSkillId, this.actionDamage);
                this.actionDamage = this.actionActor.projectOutgoingDirectDamage(this.actionDamage);
                this.actionDamage = this.actionDamageReceiver.projectIncomingDirectDamage(this.actionDamage);
                var6_7 = this.actionDamageReceiver.hp();
                if (var4_5) {
                    this.actionDamageResult.commitAfterDamageSideEffects(false);
                    this.actionDamageResult.commitUnifiedAfterDamage(false, 0);
                    break block20;
                }
                switch (1.$SwitchMap$vqsv$battle$BattleActionEngine$ActionSideEffectMode[var3_4.sideEffectMode.ordinal()]) {
                    case 1: {
                        this.actionDamageResult.commitPendingSideEffects();
                        this.actionDamageReceiver.damage(this.actionDamage);
                        this.actionDamageReceiver.wakeVqsv4SleepOnDirectDamage();
                        var7_8 = Math.max(0, var6_7 - this.actionDamageReceiver.hp());
                        this.actionDamageResult.commitAfterDamageSideEffects(true);
                        var8_9 = this.actionDamageResult.commitUnifiedAfterDamage(true, var7_8, (IntUnaryOperator)LambdaMetafactory.metafactory(null, null, null, (I)I, lambda$applyActionDamage$0(int ), (I)I)((VqsvDoubleBattleRuntime)this));
                        this.actionDamage += var8_9;
                        if (this.actionDamageResult.unifiedHealing() > 0) {
                            this.traitProjection.afterHealing(this.actionActor, this.actionActorSlot, this.turn);
                        }
                        this.traitProjection.afterDirectDamage(this.actionActor, this.actionActorSlot, this.actionDamageReceiver, this.actionDamageReceiverSlot, this.turn, this.actionIndex, this.actionSkillId, var7_8);
                        this.applyActionHeldItem10Floor();
                        this.actionCommittedDamage = Math.max(0, var6_7 - this.actionDamageReceiver.hp());
                        this.traitProjection.afterDamage(this.actionActor, this.actionActorSlot, this.actionDamageReceiver, this.actionDamageReceiverSlot, this.turn, this.actionIndex, var6_7, PetTraitDamageKind.DIRECT);
                        if (var3_4.setDamagedBaseState) {
                            this.setActionSpriteState(var1_1, this.actionDamageReceiverSlot, 2);
                            ** break;
                        }
lbl64:
                        // 3 sources

                        break;
                    }
                    case 2: {
                        this.actionDamageResult.commitSourceImmediateSideEffects();
                        this.actionDamageResult.commitUnifiedAfterDamage(false, 0);
                        ** break;
lbl70:
                        // 1 sources

                        break;
                    }
                    case 3: {
                        this.actionDamageResult.commitUnifiedAfterDamage(false, 0);
                        ** break;
lbl75:
                        // 1 sources

                        break;
                    }
                    default: {
                        throw new IllegalStateException("Unsupported 2v2 P7 side effect mode " + String.valueOf((Object)var3_4.sideEffectMode));
                    }
                }
            }
            finally {
                BattleUnit.clearRandomTrace();
            }
        }
        if (var3_4.startHpTween) {
            this.startActionHpTween();
        }
        this.actionDamageApplied = true;
        var1_1.battleLog = this.actionHit != false ? this.name(this.actionActorSlot) + " g\u00e2y " + this.actionDamage + " s\u00e1t th\u01b0\u01a1ng" : "N\u00e9 tr\u00e1nh";
        var1_1.session.story.trace().add("PORTED/PARTIAL source op54 P7 damage turn=" + this.turn + " actorSlot=" + this.actionActorSlot + " declaredTargetSlot=" + this.actionTargetSlot + " damageReceiverSlot=" + this.actionDamageReceiverSlot + " skill=" + this.actionSkillId + " roll=" + this.actionHitRoll + " missChance=" + this.actionMissChance + " hit=" + this.actionHit + " damage=" + this.actionDamage + " targetHp=" + this.actionDamageReceiver.hp());
        BattleTargetTrace.emit(var1_1.session.story.trace(), "2V2_DAMAGE_COMMIT", this.turn, this.actionSkillId, this.actionDamageResult == null ? -1 : this.actionDamageResult.appliedDebuffId, this.actionActor, this.actionTarget, this.actionDamageReceiver, this.actionControlledSelfHit);
    }

    private void applyActionHeldItem10Floor() {
        int n = this.actionActor.sourceHeldItemParam(10, 5, 0);
        BattleActionEngine.HpFloorPlan hpFloorPlan = BATTLE_ACTION_ENGINE.planHeldItemHpFloor(new BattleActionEngine.HpFloorInput(false, this.actionActor.hasSourceHeldItem(10), this.actionDamageReceiver.hp(), n));
        if (hpFloorPlan.apply) {
            this.actionDamageReceiver.setHp(n);
        }
    }

    private void startActionHpTween() {
        int n = this.displayHp[this.actionDamageReceiverSlot];
        int n2 = this.actionDamageReceiver.hp();
        this.actionHpTweenStep = Math.max(1, Math.abs(n - n2) / 11);
        this.actionHpTweenAccum = 0;
        this.actionHpTweenDelay = 0;
        this.actionHpTweenActive = n != n2;
    }

    private void tickActionHpTween() {
        if (!this.actionHpTweenActive) {
            return;
        }
        int n = this.displayHp[this.actionDamageReceiverSlot];
        int n2 = this.actionDamageReceiver.hp();
        if (n == n2) {
            this.actionHpTweenActive = false;
            return;
        }
        ++this.actionHpTweenDelay;
        if (this.actionHpTweenDelay < 4) {
            return;
        }
        this.actionHpTweenAccum += this.actionHpTweenStep;
        int n3 = this.displayHp[this.actionDamageReceiverSlot] = n < n2 ? Math.min(n2, n + this.actionHpTweenAccum) : Math.max(n2, n - this.actionHpTweenAccum);
        if (this.displayHp[this.actionDamageReceiverSlot] == n2) {
            this.actionHpTweenActive = false;
        }
    }

    private void startActionDeath(VqsvGameRuntime.Scene scene, int n) {
        this.slots[n].clearStatusesOnDeath();
        this.actionDeathSlot = n;
        this.actionDeathActive = true;
        this.actionDeathTicks = 0;
        this.actionDeathDuration = this.actionDeathDuration(this.render((int)n).visualId);
        this.setActionSpriteState(scene, n, 3);
        this.actionHidden[n] = true;
        scene.session.story.trace().add("PORTED/PARTIAL source op54 P7 death slot=" + n + " visual=" + this.render((int)n).visualId + " duration=" + this.actionDeathDuration);
    }

    private int actionDeathDuration(int n) {
        SpriteAnimator spriteAnimator = SpriteAnimator.load(n);
        if (UnifiedPetCatalog.instance().isRainbowVisual(n)) {
            return Math.max(1, spriteAnimator.animationDurationTicks(2));
        }
        int[] nArray = spriteAnimator.animationBounds(0);
        return nArray == null || nArray[3] <= 0 ? 8 : Math.max(4, nArray[3] / 4);
    }

    private void applyActionPostEffects(VqsvGameRuntime.Scene scene) {
        if (this.actionPostApplied) {
            return;
        }
        this.actionPostApplied = true;
        if (this.actionBuff12SecondaryHit && !this.actionGroupSecondaryHit || this.actionControlledSelfHit) {
            return;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.actionSkillId);
        if (battleSkillRow == null) {
            return;
        }
        if (battleSkillRow.unifiedV5() && battleSkillRow.powerPercent == 0) {
            UnifiedSkillMechanics.NoDamageResult noDamageResult = UnifiedSkillMechanics.resolveNoDamage(this.actionActor, this.actionTarget, battleSkillRow.unified, n -> this.projectBattleHealing(this.actionActor, this.actionActorSlot, this.actionTarget, this.actionTargetSlot, n), new PetTraitStatusAttemptBridge(this.traitProjection, this.actionActor, this.actionActorSlot, this.actionTarget, this.actionTargetSlot, this.turn, this.actionIndex));
            if (noDamageResult.healing > 0) {
                this.traitProjection.afterHealing(noDamageResult.target, noDamageResult.target == this.actionActor ? this.actionActorSlot : this.actionTargetSlot, this.turn);
                this.actionPostText = "+" + noDamageResult.healing;
                this.actionPostSlot = noDamageResult.target == this.actionActor ? this.actionActorSlot : this.actionTargetSlot;
                this.displayHp[this.actionPostSlot] = noDamageResult.target.hp();
            } else if (noDamageResult.statusApplied) {
                this.actionPostText = battleSkillRow.name("");
                this.actionPostSlot = this.actionTargetSlot;
            }
            scene.session.story.trace().add("UNIFIED-V5 2v2 C\u1ea7u V\u1ed3ng no-damage Skill key=" + battleSkillRow.stableKey + " heal=" + noDamageResult.healing + " status=" + noDamageResult.statusApplied + " targetSlot=" + this.actionPostSlot);
            return;
        }
        BattleUnit.setRandomTrace(BATTLE_RANDOM, scene.session.story.trace(), "battle.2v2.P7.post.skill" + this.actionSkillId);
        if (battleSkillRow.lietHoaUnifiedV5() && LietHoaSkillMechanics.ownsPostDamageHealing(this.actionSkillId)) {
            int n2 = LietHoaSkillMechanics.requestedPostDamageHealing(this.actionActor, this.actionSkillId, this.actionHit, this.actionCommittedDamage);
            int n3 = this.actionActor.hp();
            int n4 = n2 <= 0 ? 0 : this.projectBattleHealing(this.actionActor, this.actionActorSlot, this.actionActor, this.actionActorSlot, n2);
            this.actionActor.heal(n4);
            int n5 = Math.max(0, this.actionActor.hp() - n3);
            if (n5 > 0) {
                this.traitProjection.afterHealing(this.actionActor, this.actionActorSlot, this.turn);
                this.actionPostText = "+" + n5;
                this.actionPostSlot = this.actionActorSlot;
            }
            this.applyActionPostDamageModifiers(scene);
            this.displayHp[this.actionActorSlot] = this.actionActor.hp();
            BattleUnit.clearRandomTrace();
            scene.session.story.trace().add("UNIFIED-V5 2v2 Li\u1ec7t H\u1ecfa post-damage healing skill=" + this.actionSkillId + " hit=" + this.actionHit + " committedDamage=" + this.actionCommittedDamage + " requested=" + n2 + " healed=" + n5);
            return;
        }
        boolean bl = (this.actionSkillId == 52 || this.actionSkillId == 58) && BATTLE_ACTION_ENGINE.passesInclusiveRoll(SOURCE_RANDOM.a("battle.2v2.P7.leech.skill" + this.actionSkillId, 100, scene.session.story.trace()), 30);
        int n6 = this.actionActor.hp();
        BattleActionEngine.PostSkillResolutionPlan postSkillResolutionPlan = BATTLE_ACTION_ENGINE.planPostSkillResolution(new BattleActionEngine.PostSkillResolutionInput(this.actionSkillId, battleSkillRow.effectId, battleSkillRow.effectMode, battleSkillRow.chanceOrParam, this.actionActor.sourceBaseAttackForCurrentTarget(), this.actionDamage, bl, this.actionTarget != null && this.actionTarget.alive(), this.actionHit));
        if (postSkillResolutionPlan.noDamageDebuff) {
            this.applyActionNoDamageDebuff(scene, battleSkillRow);
        }
        BattleUnit battleUnit = null;
        switch (postSkillResolutionPlan.buffOwner) {
            case ATTACKER: {
                battleUnit = this.actionActor;
                break;
            }
            case TARGET: {
                battleUnit = this.actionTarget;
                break;
            }
            case NONE: {
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported 2v2 P7 buff owner " + String.valueOf((Object)postSkillResolutionPlan.buffOwner));
            }
        }
        int n7 = postSkillResolutionPlan.heal;
        if (n7 > 0) {
            n7 = this.projectBattleHealing(this.actionActor, this.actionActorSlot, this.actionActor, this.actionActorSlot, n7);
            this.actionActor.heal(n7);
            this.traitProjection.afterHealing(this.actionActor, this.actionActorSlot, this.turn);
        }
        int n8 = 0;
        if (postSkillResolutionPlan.buffId >= 0 && battleUnit != null) {
            Object object;
            if (postSkillResolutionPlan.copyTargetBuffs) {
                this.actionActor.copySourceBuffsFrom(this.actionTarget, this.actionTargetSlot, this.actionSkillId);
            } else {
                int n9 = (object = battleUnit) == this.actionActor ? this.actionActorSlot : this.actionTargetSlot;
                n8 = ((BattleUnit)object).applySourceBuff(postSkillResolutionPlan.buffId, this.actionTargetSlot, this.actionSkillId, arg_0 -> this.lambda$applyActionPostEffects$1((BattleUnit)object, n9, arg_0));
                if (n8 > 0) {
                    this.traitProjection.afterHealing((BattleUnit)object, n9, this.turn);
                }
            }
            object = VqsvBattleTables.instance().effect(0, postSkillResolutionPlan.buffId);
            this.actionPostText = n8 > 0 ? "+" + n8 : (object == null ? "" : object.name(""));
            this.actionPostSlot = battleUnit == this.actionActor ? this.actionActorSlot : this.actionTargetSlot;
        }
        this.applyActionPostDamageModifiers(scene);
        BattleUnit.clearRandomTrace();
        if (this.actionActor.hp() < n6) {
            this.actionPostText = "-" + (n6 - this.actionActor.hp());
            this.actionPostSlot = this.actionActorSlot;
        } else if (this.actionPostText.isEmpty() && n7 > 0) {
            this.actionPostText = "+" + n7;
            this.actionPostSlot = this.actionActorSlot;
        }
        this.displayHp[this.actionActorSlot] = this.actionActor.hp();
    }

    private void applyActionNoDamageDebuff(VqsvGameRuntime.Scene scene, BattleSkillRow battleSkillRow) {
        if (this.actionTarget == null || battleSkillRow.effectMode != 2 || battleSkillRow.effectId < 0) {
            return;
        }
        BattlePendingDebuff battlePendingDebuff = VqsvBattleEffectLogic.planTargetDebuff(this.actionActor, this.actionTarget, this.actionSkillId, battleSkillRow.effectId, battleSkillRow.chanceOrParam, 0, new PetTraitStatusAttemptBridge(this.traitProjection, this.actionActor, this.actionActorSlot, this.actionTarget, this.actionTargetSlot, this.turn, this.actionIndex));
        if (battlePendingDebuff == null) {
            return;
        }
        battlePendingDebuff.commit();
        BattleTargetTrace.emit(scene.session.story.trace(), "2V2_DEBUFF_APPLIED", this.turn, this.actionSkillId, battleSkillRow.effectId, this.actionActor, this.actionTarget, this.actionTarget, false);
        BattleEffectRow battleEffectRow = VqsvBattleTables.instance().effect(1, battleSkillRow.effectId);
        this.actionPostText = battleEffectRow == null ? "" : battleEffectRow.name("");
        this.actionPostSlot = this.actionTargetSlot;
    }

    private void applyActionPostDamageModifiers(VqsvGameRuntime.Scene scene) {
        if (!this.actionHit || this.actionTarget == null || this.actionControlledSelfHit) {
            return;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.actionSkillId);
        if (battleSkillRow == null || battleSkillRow.targetSide != 0) {
            return;
        }
        boolean bl = this.actionActor.hasSourceFormStatus(8);
        int n = bl ? this.actionActor.sourceHeldItemParam(8, 5, 0) : 0;
        int n2 = bl ? SOURCE_RANDOM.a("battle.2v2.P7.held8", 100, scene.session.story.trace()) : Integer.MAX_VALUE;
        int n3 = bl ? this.actionActor.sourceHeldItemParam(8, 6, 0) : 0;
        boolean bl2 = this.actionTargetHadBuff2;
        int n4 = this.actionTargetBuff2Percent;
        boolean bl3 = this.actionTargetHadBuff5;
        int n5 = bl3 ? SOURCE_RANDOM.a("battle.2v2.P7.buff5", 100, scene.session.story.trace()) : Integer.MAX_VALUE;
        int n6 = bl3 && BATTLE_ACTION_ENGINE.passesExactRoll(n5, this.actionTargetBuff5Chance) ? this.actionCommittedDamage : 0;
        BattleActionEngine.PostDamageModifierPlan postDamageModifierPlan = BATTLE_ACTION_ENGINE.planPostDamageModifiers(new BattleActionEngine.PostDamageModifierInput(this.actionHit, true, bl, this.actionDamage, this.actionCommittedDamage, n2, n, n3, bl2, n4, bl3, n6));
        if (postDamageModifierPlan.heldItem8Leech) {
            this.actionActor.heal(this.projectBattleHealing(this.actionActor, this.actionActorSlot, this.actionActor, this.actionActorSlot, postDamageModifierPlan.heldItem8Heal));
            this.traitProjection.afterHealing(this.actionActor, this.actionActorSlot, this.turn);
        }
        if (postDamageModifierPlan.applyBuff2Reflect && postDamageModifierPlan.buff2Reflect > 0) {
            this.commitTraitProjectedReflect(postDamageModifierPlan.buff2Reflect);
        }
        if (postDamageModifierPlan.applyBuff5Reflect && postDamageModifierPlan.buff5Reflect > 0) {
            this.commitTraitProjectedReflect(postDamageModifierPlan.buff5Reflect);
        }
    }

    private void commitTraitProjectedReflect(int n) {
        int n2 = this.traitProjection.beforeDamage(this.actionTarget, this.actionTargetSlot, this.actionActor, this.actionActorSlot, this.turn, this.actionIndex, this.actionSkillId, n, PetTraitDamageKind.REFLECT);
        int n3 = this.actionActor.hp();
        this.actionActor.damage(n2);
        this.traitProjection.afterDamage(this.actionTarget, this.actionTargetSlot, this.actionActor, this.actionActorSlot, this.turn, this.actionIndex, n3, PetTraitDamageKind.REFLECT);
    }

    private void finishAction(VqsvGameRuntime.Scene scene) {
        int n;
        if (!this.actionBuff12SecondaryHit) {
            if (this.actionActorSlot >= 0 && this.actionActorSlot < this.actedThisRound.length) {
                this.actedThisRound[this.actionActorSlot] = true;
            }
            this.campaignTelemetry.recordSkill(this.actionActorSlot >= 2, this.isActionDamagingSkill());
            this.traitProjection.afterSkillAction(this.actionActor, this.actionActorSlot, this.actionTarget, this.actionTargetSlot, this.turn, this.actionIndex, this.actionSkillId, this.isActionDamagingSkill(), true, this.actionHit, this.actionHit ? this.actionDamage : 0);
            if (this.actionActor != null) {
                this.actionActor.completeBattleAction();
            }
            if (this.rainbowCharms != null && this.actionActor != null && this.actionTarget != null) {
                int n2;
                n = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.ENEMY_PP_DRAIN) ? SOURCE_RANDOM.a("battle.2v2.rainbowCharm.ppDrain", 100, scene.session.story.trace()) : -1;
                int n3 = n2 = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.SELF_PP_REFUND) ? SOURCE_RANDOM.a("battle.2v2.rainbowCharm.ppRefund", 100, scene.session.story.trace()) : -1;
                if (this.rainbowCharms.afterSkillPp(this.actionActor, this.actionTarget, this.actionSkillId, n, n2)) {
                    scene.session.story.trace().add("UNIFIED RAINBOW-CHARM 2v2 action_pp actorSlot=" + this.actionActorSlot + " skill=" + this.actionSkillId);
                }
            }
            this.observeAiV2ResolvedAction();
        }
        this.consumeActionControlDebuffs(scene);
        this.persistRosterUnits();
        Arrays.fill(this.actionHidden, false);
        Arrays.fill(this.spriteStates, 0);
        n = 0;
        if (!this.actionDamageReceiver.alive()) {
            this.tryRainbowCharmRevive(scene, this.actionDamageReceiverSlot, "direct-action");
        }
        if (!this.actionBuff12SecondaryHit && !this.actionControlledSelfHit) {
            n = this.queueActionFollowUp(scene);
        }
        if (!this.actionDamageReceiver.alive()) {
            this.slotVisible[this.actionDamageReceiverSlot] = false;
            this.displayHp[this.actionDamageReceiverSlot] = 0;
            if (!this.actionBuff12SecondaryHit && this.isActionDamagingSkill()) {
                this.actionActor.consumeBuffAction(12);
            }
        } else if (!this.actionControlledSelfHit) {
            // empty if block
        }
        if (n == 0) {
            this.tickActionOwnerEndRegeneration(scene);
        }
        this.clearActionSceneState(scene);
        scene.session.story.trace().add("PORTED/PARTIAL source op54 P7 complete turn=" + this.turn + " actorSlot=" + this.actionActorSlot + " declaredTargetSlot=" + this.actionTargetSlot + " damageReceiverSlot=" + this.actionDamageReceiverSlot + " skill=" + this.actionSkillId + " actorHp=" + this.actionActor.hp() + " targetHp=" + this.actionDamageReceiver.hp());
        this.currentAction = null;
        this.actionActor = null;
        this.actionTarget = null;
        this.actionDamageReceiver = null;
        this.actionActorSlot = -1;
        this.actionTargetSlot = -1;
        this.actionDamageReceiverSlot = -1;
        this.actionEffectSlot = -1;
        this.actionPostSlot = -1;
        this.actionDeathSlot = -1;
        this.state = State.RESOLVE;
        scene.session.runtime.battleStateName = "2V2_RESOLVE";
        this.activeActorSlot = -1;
        this.activeTargetSlot = -1;
    }

    private void observeAiV2ResolvedAction() {
        if (this.aiV2Memory == null || this.actionActor == null || this.actionDamageReceiver == null || this.actionSkillId < 0 || this.actionActorSlot < 0 || this.actionDamageReceiverSlot < 0) {
            return;
        }
        int n = Math.max(1, this.turn);
        BattleAiActorKey battleAiActorKey = this.aiV2ActorKey(this.actionActorSlot);
        BattleAiActorKey battleAiActorKey2 = this.aiV2ActorKey(this.actionDamageReceiverSlot);
        boolean bl = this.actionHit && this.actionCommittedDamage > 0;
        this.aiV2Memory.observeSkill(n, battleAiActorKey, VqsvDoubleBattleRuntime.aiV2SkillKey(this.actionSkillId), bl);
        if (bl) {
            this.aiV2Memory.observeDamage(n, battleAiActorKey, battleAiActorKey2, this.actionCommittedDamage);
        }
        for (int n2 : this.actionDamageReceiver.activeStatusIds(0)) {
            this.aiV2Memory.observeStatus(n, battleAiActorKey, battleAiActorKey2, String.format("BUFF-%02d", n2));
        }
        for (int n2 : this.actionDamageReceiver.activeStatusIds(1)) {
            this.aiV2Memory.observeStatus(n, battleAiActorKey, battleAiActorKey2, String.format("DEBUFF-%02d", n2));
        }
        for (int n2 : this.actionDamageReceiver.activeStatusIds(2)) {
            this.aiV2Memory.observeStatus(n, battleAiActorKey, battleAiActorKey2, String.format("RAINBOW-%02d", n2));
        }
        if (!this.actionDamageReceiver.alive()) {
            this.aiV2Memory.observeKnockout(n, battleAiActorKey2);
        }
    }

    private boolean isActionDamagingSkill() {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.actionSkillId);
        return battleSkillRow == null || BATTLE_ACTION_ENGINE.decideDamageRoute(battleSkillRow.powerPercent) != BattleActionEngine.ActionDamageOutcome.NO_DAMAGE;
    }

    private int projectBattleHealing(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2, int n3) {
        return this.traitProjection.projectReceivedHealing(battleUnit, n, battleUnit2, n2, this.turn, this.actionIndex, n3);
    }

    private boolean queueActionFollowUp(VqsvGameRuntime.Scene scene) {
        boolean bl;
        int n;
        boolean bl2;
        if (this.actionBuff12SecondaryHit) {
            return false;
        }
        int n2 = this.groupSecondaryTarget(this.actionActorSlot, this.actionTargetSlot, this.actionSkillId);
        if (n2 >= 0) {
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.actionSkillId);
            int n3 = DoubleBattleSkillScopeCatalog.powerScalePercent(DoubleBattleSkillScopeCatalog.scope(battleSkillRow), battleSkillRow);
            int n4 = battleSkillRow == null ? 0 : battleSkillRow.powerPercent * n3 / 100;
            this.actions.add(this.actionIndex, QueuedAction.groupSecondary(this.actionActorSlot, n2, this.actionSkillId, this.actionActor, n4));
            scene.session.story.trace().add("UNIFIED-DESIGN 2v2 group target queued skill=" + this.actionSkillId + " actorSlot=" + this.actionActorSlot + " primaryTargetSlot=" + this.actionTargetSlot + " secondaryTargetSlot=" + n2 + " powerScale=" + n3 + "%");
            return true;
        }
        boolean bl3 = bl2 = this.actionActor.buffRemainingActions(12) > 0;
        if (bl2 && this.isActionDamagingSkill()) {
            this.actionActor.consumeBuffAction(12);
            int n5 = this.actionActor.secondarySkillPowerPercent(this.actionTarget, this.actionSkillId, 60);
            this.actions.add(this.actionIndex, new QueuedAction(this.actionActorSlot, this.actionTargetSlot, this.actionSkillId, this.actionActor, true, false, n5));
            scene.session.story.trace().add("UNIFIED-V5 2v2 buff12 60%-Power secondary queued remaining=" + this.actionActor.buffRemainingActions(12) + " noSecondPp=true noEffect=true");
            return true;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.actionSkillId);
        int n6 = battleSkillRow != null && battleSkillRow.lietHoaUnifiedV5() ? LietHoaSkillMechanics.repeatChance(this.actionSkillId) : (battleSkillRow == null ? 0 : Math.max(0, battleSkillRow.chanceOrParam));
        BattleActionEngine.FollowUpPlan followUpPlan = BATTLE_ACTION_ENGINE.planFollowUp(new BattleActionEngine.FollowUpInput(this.actionActor.alive(), this.actionTarget.alive(), false, 0, this.actionSkillId, n6));
        switch (followUpPlan.mode) {
            case NONE: {
                return false;
            }
            case BUFF12: {
                throw new IllegalStateException("Buff12 must use typed charge path.");
            }
            case SKILL_ROLL: {
                n = SOURCE_RANDOM.a("battle.2v2.P7.followup.skill" + this.actionSkillId, 100, scene.session.story.trace());
                bl = battleSkillRow != null && battleSkillRow.lietHoaUnifiedV5() ? BATTLE_ACTION_ENGINE.passesExactRoll(n, followUpPlan.chance) : BATTLE_ACTION_ENGINE.resolveFollowUp(followUpPlan, n);
                break;
            }
            default: {
                throw new IllegalStateException("Unsupported 2v2 follow-up " + String.valueOf((Object)followUpPlan.mode));
            }
        }
        if (!bl) {
            return false;
        }
        n = battleSkillRow != null && battleSkillRow.lietHoaUnifiedV5() ? LietHoaSkillMechanics.repeatPowerPercent(this.actionSkillId) : 100;
        int n7 = this.actionActor.secondarySkillPowerPercent(this.actionTarget, this.actionSkillId, n);
        this.actions.add(this.actionIndex, new QueuedAction(this.actionActorSlot, this.actionTargetSlot, this.actionSkillId, this.actionActor, true, false, n7));
        scene.session.story.trace().add("UNIFIED-V5 2v2 repeat hit queued actorSlot=" + this.actionActorSlot + " targetSlot=" + this.actionTargetSlot + " skill=" + this.actionSkillId + " fraction=" + n + " power=" + n7 + " mode=" + String.valueOf((Object)followUpPlan.mode));
        return true;
    }

    private void consumeActionControlDebuffs(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (this.actionBuff12SecondaryHit || this.actionActor == null) {
            return;
        }
        boolean bl2 = this.actionConsumeDebuff8 && this.actionActor.consumeDebuffAction(8);
        boolean bl3 = bl = this.actionConsumeDebuff9 && this.actionActor.consumeDebuffAction(9);
        if (bl2 || bl) {
            scene.session.story.trace().add("UNIFIED-V5 2v2 action control consumed actorSlot=" + this.actionActorSlot + " debuff8=" + bl2 + " debuff9=" + bl);
        }
        this.actionConsumeDebuff8 = false;
        this.actionConsumeDebuff9 = false;
    }

    private int randomUsableSkill(VqsvGameRuntime.Scene scene, BattleUnit battleUnit, int n, String string) {
        int n2 = battleUnit.usableSkillCount();
        int n3 = n2 <= 1 ? 0 : SOURCE_RANDOM.a("battle.2v2.debuff9.randomUsableSkill." + string + ".slot" + n, n2, scene.session.story.trace());
        return battleUnit.usableSkillIdAt(n3);
    }

    private void tickActionOwnerEndRegeneration(VqsvGameRuntime.Scene scene) {
        if (this.actionActor == null || !this.actionActor.alive()) {
            return;
        }
        for (int n2 : new int[]{3, 13}) {
            if (!this.actionActor.hasBuff(n2)) continue;
            int n3 = this.actionActor.hp();
            int n4 = this.actionActor.tickSourceBuff(n2, -1, n -> this.projectBattleHealing(this.actionActor, this.actionActorSlot, this.actionActor, this.actionActorSlot, n));
            if (n4 > 0) {
                this.traitProjection.afterHealing(this.actionActor, this.actionActorSlot, this.turn);
            }
            scene.session.story.trace().add("UNIFIED-V5 2v2 owner-turn-end buff=" + n2 + " actorSlot=" + this.actionActorSlot + " heal=" + n4 + " hp=" + n3 + "->" + this.actionActor.hp());
        }
    }

    private void setActionSpriteState(VqsvGameRuntime.Scene scene, int n, int n2) {
        int n3;
        if (n < 0 || n >= this.spriteStates.length) {
            return;
        }
        int n4 = this.render((int)n).visualId;
        this.spriteStates[n] = n3 = VqsvBattleRuntime.normalizedPetAnimationState(n4, n2);
        this.spriteStateStartTicks[n] = scene.battleAnimationTick;
    }

    private int actionSpriteCursor(VqsvGameRuntime.Scene scene, int n) {
        if (n < 0 || n >= this.slots.length || this.render((int)n).visualId < 0) {
            return -1;
        }
        SpriteAnimator spriteAnimator = SpriteAnimator.load(this.render((int)n).visualId);
        spriteAnimator.setState(this.spriteStates[n]);
        return spriteAnimator.cursorAtElapsedTick(Math.max(0, scene.battleAnimationTick - this.spriteStateStartTicks[n]));
    }

    private int actionEffectChunkCount() {
        return this.actionEffectRow.length / 7;
    }

    private int actionEffectValue(int n) {
        int n2 = this.actionEffectChunk * 7 + n;
        return n2 >= 0 && n2 < this.actionEffectRow.length ? this.actionEffectRow[n2] : -1;
    }

    private int actionSpecialDuration() {
        if (this.actionSpecialType == 9 && this.actionSpecialRow.length >= 8) {
            return Math.max(1, this.actionSpecialRow[6]);
        }
        if ((this.actionSpecialType == 1 || this.actionSpecialType == 7 || this.actionSpecialType == 8) && this.actionSpecialRow.length >= 3) {
            return Math.max(1, this.actionSpecialRow[2]);
        }
        if (this.actionSpecialType == 12 && this.actionSpecialRow.length >= 8) {
            return BATTLE_ACTION_ENGINE.type12Duration(this.actionSpecialRow);
        }
        return 8;
    }

    private boolean actionDamageTextActive() {
        if (!this.actionDamageApplied) {
            return false;
        }
        short[] sArray = VqsvBattleAnimationTables.instance().bloodRow(this.actionHit ? 0 : 1);
        int n = Math.max(1, sArray.length / 2);
        if (this.actionHit && this.actionDamageResult != null && this.actionDamageResult.appliedDebuffId >= 0) {
            n = Math.max(n, VqsvBattleAnimationTables.instance().bloodRow(1).length / 2);
        }
        return this.actionTicks < n;
    }

    private String actionSkillName() {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.actionSkillId);
        return battleSkillRow == null ? "K\u1ef9 n\u0103ng " + this.actionSkillId : battleSkillRow.name("K\u1ef9 n\u0103ng " + this.actionSkillId);
    }

    private static boolean isSupportedActionSpecialType(int n) {
        return n == 1 || n == 7 || n == 8 || n == 9 || n == 12;
    }

    private void tickActionLEffect(VqsvGameRuntime.Scene scene) {
        if (this.actionLEffectActive) {
            ++this.actionLEffectTicks;
            if (this.actionLEffectTicks >= this.actionLEffectFrameCount()) {
                this.actionLEffectActive = false;
                scene.session.story.trace().add("PORTED/PARTIAL source op54 state1 L complete species=" + this.actionActor.speciesId + " slot=" + this.actionActorSlot + " speffect=" + this.actionLEffectSpeffectId);
            }
            return;
        }
        if (this.actionActor == null || this.actionActorSlot < 0 || this.render((int)this.actionActorSlot).visualId < 0 || this.spriteStates[this.actionActorSlot] != 1) {
            return;
        }
        int n = VqsvDoubleBattleRuntime.state1LEffectSpeffectId(this.actionActor.speciesId);
        if (n < 0 || this.actionSpriteCursor(scene, this.actionActorSlot) != 1) {
            return;
        }
        this.actionLEffectRow = VqsvBattleAnimationTables.instance().speffectRow(n);
        if (this.actionLEffectRow.length == 0) {
            return;
        }
        this.actionLEffectActive = true;
        this.actionLEffectDrawAfter = this.actionActor.speciesId == 10;
        this.actionLEffectTicks = 0;
        this.actionLEffectSpeffectId = n;
        scene.session.story.trace().add("PORTED/PARTIAL source op54 state1 L start species=" + this.actionActor.speciesId + " slot=" + this.actionActorSlot + " speffect=" + n + " row=" + Arrays.toString(this.actionLEffectRow) + " drawAfter=" + this.actionLEffectDrawAfter);
    }

    private int actionLEffectFrameCount() {
        if (this.actionLEffectRow.length < 3) {
            return 0;
        }
        short s = this.actionLEffectRow[0];
        if (s == 11 || s == 14 || s == 15) {
            int n = Math.max(1, this.actionLEffectRow[1]);
            int n2 = 2 + (n - 1 << 2);
            return n2 + 1 < this.actionLEffectRow.length ? Math.max(1, this.actionLEffectRow[n2 + 1]) : 1;
        }
        if (s == 12) {
            return this.actionLEffectRow.length > 5 ? Math.max(1, this.actionLEffectRow[5]) : 1;
        }
        if (s == 13) {
            int n = Math.max(1, this.actionLEffectRow[1]);
            int n3 = 2 + n;
            return n3 + 1 < this.actionLEffectRow.length ? Math.max(1, this.actionLEffectRow[n3 + 1]) : 1;
        }
        return 1;
    }

    private static int state1LEffectSpeffectId(int n) {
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

    private void clearActionSceneState(VqsvGameRuntime.Scene scene) {
        scene.battleP7Phase = 0;
        scene.battleP7Ticks = 0;
        scene.battleP7EffectAnimState = -1;
        scene.battleP7EffectAnimCursor = 0;
        scene.battleP7EffectOnPlayerSide = false;
        scene.battleP7AttackerPlayerSide = false;
        scene.battleP7TargetPlayerSide = false;
        scene.battleP7DamagePlayerSide = false;
        scene.battleP7BaseHiddenPlayerSide = false;
        scene.battleP7BaseHiddenEnemySide = false;
        scene.battleP7BaseStatePlayerSide = 0;
        scene.battleP7BaseStateEnemySide = 0;
        scene.battleP7BaseCursorPlayerSide = -1;
        scene.battleP7BaseCursorEnemySide = -1;
        scene.battleP7PlayerOffsetX = 0;
        scene.battleP7PlayerOffsetY = 0;
        scene.battleP7EnemyOffsetX = 0;
        scene.battleP7EnemyOffsetY = 0;
        scene.battleP7ActorEffectVisible = false;
        scene.battleP7ActorEffectOnPlayerSide = false;
        scene.battleP7ActorEffectSourceId = -1;
        scene.battleP7ActorEffectSpriteId = -1;
        scene.battleP7ActorEffectState = 0;
        scene.battleP7ActorEffectCursor = 0;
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
        scene.battleP7DamageVisible = false;
        scene.battleP7DamageCritical = false;
        scene.battleP7PostEffectVisible = false;
        scene.battleP7PostEffectPlayerSide = false;
        scene.battleP7DeathEffectVisible = false;
        scene.battleP7DeathEffectPlayerSide = false;
        scene.battleP7DeathEffectSpriteId = -1;
        scene.battleP7DeathEffectTick = 0;
        scene.battleP7DeathEffectDuration = 0;
        scene.battleP7DamageText = "";
        scene.battleP7DebuffText = "";
        scene.battleP7MissText = "";
        scene.battleP7PostEffectText = "";
        scene.battleLVisible = false;
        scene.battleLPlayerSide = false;
        scene.battleLDrawAfter = false;
        scene.battleLType = -1;
        scene.battleLSpriteId = -1;
        scene.battleLFrame = 0;
        scene.battleLDirection = 0;
        scene.battleLRow = new short[0];
        scene.battleRainbowSkillAnimation = RainbowSkillAnimationView.EMPTY;
    }

    private void beginForcedReplacement(VqsvGameRuntime.Scene scene, int n, ReplacementContinuation replacementContinuation) {
        if (n >= 2 && (n == 2 || this.playerControlsBoth)) {
            this.openPetSelect(scene, n, true, replacementContinuation);
            return;
        }
        if (n == 0 || n == 1) {
            int n2 = this.firstLivingEnemyReserveIndex();
            if (n2 >= 0) {
                this.forcedReplacement = true;
                this.replacementSlot = n;
                this.replacementContinuation = replacementContinuation;
                this.startEnemyReplacement(scene, n, n2);
            }
            return;
        }
        int n3 = this.firstLivingCompanionReserveIndex();
        if (n3 < 0) {
            return;
        }
        this.forcedReplacement = true;
        this.replacementSlot = n;
        this.replacementContinuation = replacementContinuation;
        scene.session.story.trace().add("PORTED/PARTIAL source op54 companion AI replacement slot=" + n + " companionIndex=" + n3 + " species=" + this.companionRoster.get((int)n3).speciesId + " continuation=" + String.valueOf((Object)replacementContinuation));
        this.startCompanionReplacement(scene, n3);
    }

    private void openPetSelect(VqsvGameRuntime.Scene scene, int n, boolean bl, ReplacementContinuation replacementContinuation) {
        this.persistRosterUnits();
        this.replacementSlot = n;
        this.forcedReplacement = bl;
        this.replacementContinuation = replacementContinuation;
        scene.battleMenuIndex = 0;
        scene.battleMenuScroll = 0;
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        for (PetState petState : this.playerBattleOwners) {
            int n2 = scene.session.pets.roster.indexOf(petState);
            if (n2 < 0) continue;
            BattleUnit battleUnit = this.activeUnitForOwner(petState);
            if (battleUnit == null) {
                battleUnit = this.unitForOwner(scene, petState);
            }
            BattleRenderUnit battleRenderUnit = VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
            arrayList.add(battleRenderUnit.name);
            arrayList2.add((String)(battleUnit.alive() ? "lv" + battleUnit.level : "KO") + " " + battleUnit.hp() + "/" + battleRenderUnit.maxHp);
            arrayList3.add(n2);
        }
        scene.battleMenuTitle = "S\u1ee7ng v\u1eadt";
        scene.battleMenuSubtitle = bl ? "Ch\u1ecdn pet thay th\u1ebf" : "Thay \u0111\u1ed5i";
        scene.battleMenuAction = "Xu\u1ea5t chi\u1ebfn";
        scene.battleMenuNames = arrayList.toArray(new String[0]);
        scene.battleMenuValues = arrayList2.toArray(new String[0]);
        scene.battleMenuDescriptions = new String[0];
        scene.battleMenuIds = new int[arrayList3.size()];
        scene.battleMenuIconIds = new int[arrayList3.size()];
        Arrays.fill(scene.battleMenuIconIds, -1);
        for (int i = 0; i < arrayList3.size(); ++i) {
            scene.battleMenuIds[i] = (Integer)arrayList3.get(i);
        }
        scene.battleChoiceUi = VqsvChoiceUiView.battle(scene.battleMenuTitle, scene.battleMenuSubtitle, scene.battleMenuAction, arrayList, arrayList2, Collections.emptyList(), arrayList3, Collections.emptyList(), 0, 0).withVisibleRows(6);
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.PET_STATE;
        scene.battlePetStateDetailUi.open();
        scene.session.runtime.battleUiModeStartTick = scene.battleAnimationTick;
        scene.session.runtime.battleStateName = bl ? "2V2_FORCED_REPLACEMENT_SELECT_SLOT" + n : "2V2_MANUAL_SWITCH_SELECT_SLOT" + n;
        this.state = State.PET_SELECT;
        this.syncPetMenuState(scene);
        this.clearEdges(scene);
        scene.session.story.trace().add("PORTED source op54 P5 pet select slot=" + n + " forced=" + bl + " continuation=" + String.valueOf((Object)replacementContinuation) + " activeSpecies=[" + this.slots[2].speciesId + "," + this.slots[3].speciesId + "]");
    }

    private void tickPetSelect(VqsvGameRuntime.Scene scene) {
        int n;
        boolean bl;
        int n2 = VqsvDoubleBattleRuntime.petMenuIndexAt(scene.battleHoverX, scene.battleHoverY, scene.battleMenuScroll, scene.battleMenuIds.length);
        if (n2 >= 0 && n2 < scene.battleMenuIds.length) {
            scene.battleMenuIndex = n2;
            this.syncPetMenuScroll(scene);
        }
        int n3 = VqsvDoubleBattleRuntime.petMenuIndexAt(scene.battleClickX, scene.battleClickY, scene.battleMenuScroll, scene.battleMenuIds.length);
        boolean bl2 = scene.petstatePreviousArrowHit(scene.battleClickX, scene.battleClickY);
        boolean bl3 = scene.petstateNextArrowHit(scene.battleClickX, scene.battleClickY);
        boolean bl4 = VqsvPetStateUiLayout.backHit(scene.battleClickX, scene.battleClickY);
        boolean bl5 = VqsvPetStateUiLayout.actionHit(scene.battleClickX, scene.battleClickY);
        boolean bl6 = scene.battlePetStateDetailUi.handlePointer(scene.battleClickX, scene.battleClickY);
        boolean bl7 = scene.battleClickX >= 0 && scene.battleClickY >= 0;
        VqsvDoubleBattleRuntime.clearClick(scene);
        if (bl6) {
            scene.key0 = false;
            return;
        }
        if ((bl4 || this.consumeBack(scene)) && !this.forcedReplacement) {
            scene.battlePetStateDetailUi.close();
            this.enterCommandForSlot(scene, this.replacementSlot);
            return;
        }
        boolean bl8 = scene.battlePetStateDetailUi.handleKeyboard(scene.keyLeft, scene.keyRight);
        int n4 = this.verticalNavigationDelta(scene);
        boolean bl9 = bl2 && scene.battleMenuIndex > 0;
        boolean bl10 = bl = bl3 && scene.battleMenuIndex < scene.battleMenuIds.length - 1;
        int n5 = bl9 ? -1 : (n = bl ? 1 : n4);
        if (bl2 || bl3) {
            n3 = -1;
            scene.key0 = false;
        }
        if (scene.battleMenuIds.length > 0) {
            if (n < 0) {
                scene.battleMenuIndex = (scene.battleMenuIndex + scene.battleMenuIds.length - 1) % scene.battleMenuIds.length;
            } else if (n > 0) {
                scene.battleMenuIndex = (scene.battleMenuIndex + 1) % scene.battleMenuIds.length;
            }
            this.syncPetMenuScroll(scene);
        }
        if (bl2 || bl3) {
            scene.session.story.trace().add("PC_QOL 2v2 petstate arrow click direction=" + (bl2 ? "previous" : "next") + " selectedPet=" + scene.battleMenuIndex + " replacementSlot=" + this.replacementSlot);
        }
        if (bl8) {
            scene.key0 = false;
        }
        boolean bl11 = false;
        if (n3 >= 0 && n3 < scene.battleMenuIds.length) {
            scene.battleMenuIndex = n3;
            this.syncPetMenuScroll(scene);
            scene.key0 = false;
        } else if (bl5) {
            bl11 = true;
            scene.key0 = false;
        } else if (!bl7) {
            bl11 = this.consumeConfirm(scene);
        } else {
            scene.key0 = false;
        }
        if (!bl11 || scene.battleMenuIds.length == 0) {
            return;
        }
        int n6 = scene.battleMenuIds[Math.max(0, Math.min(scene.battleMenuIndex, scene.battleMenuIds.length - 1))];
        if (n6 < 0 || n6 >= scene.session.pets.roster.size()) {
            scene.battleLog = "Kh\u00f4ng c\u00f3 s\u1ee7ng v\u1eadt c\u00f3 th\u1ec3 thay \u0111\u1ed5i";
            this.setPetMenuMessage(scene, scene.battleLog);
            this.wait = 10;
            return;
        }
        PetState petState = scene.session.pets.roster.get(n6);
        if (petState == this.rosterOwners[0] || petState == this.rosterOwners[1]) {
            scene.battleLog = "S\u1ee7ng v\u1eadt n\u00e0y \u0111\u00e3 \u0111\u1eb7t \u1edf v\u1ecb tr\u00ed chi\u1ebfn \u0111\u1ea5u";
            this.setPetMenuMessage(scene, scene.battleLog);
            this.wait = 10;
            return;
        }
        BattleUnit battleUnit = this.unitForOwner(scene, petState);
        if (!battleUnit.alive()) {
            scene.battleLog = "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng th\u1ec3 tham chi\u1ebfn";
            this.setPetMenuMessage(scene, scene.battleLog);
            this.wait = 10;
            return;
        }
        this.startReplacement(scene, this.replacementSlot, petState, battleUnit);
    }

    private void startReplacement(VqsvGameRuntime.Scene scene, int n, PetState petState, BattleUnit battleUnit) {
        if (n < 2 || n > 3 || n == 3 && !this.playerControlsBoth) {
            throw new IllegalStateException("Player replacement cannot own slot " + n);
        }
        int n2 = n - 2;
        PetState petState2 = this.rosterOwners[n2];
        BattleUnit battleUnit2 = this.slots[n];
        BattlePetStateAdapter.persist(petState2, battleUnit2);
        petState2.sourceD(false);
        petState2.sourceTurnUsed = true;
        petState.sourceD(true);
        petState.sourceTurnUsed = true;
        this.rosterOwners[n2] = petState;
        battleUnit.formationSlot = n;
        this.slots[n] = battleUnit;
        this.rosterUnits.put(petState2, battleUnit2);
        this.rosterUnits.put(petState, battleUnit);
        if (!this.participantOwners.contains(petState)) {
            this.participantOwners.add(petState);
        }
        if (n2 < this.playerSelections.length) {
            this.playerSelections[n2] = null;
        }
        this.startReplacementPresentation(scene, n, battleUnit2, battleUnit);
    }

    private void startCompanionReplacement(VqsvGameRuntime.Scene scene, int n) {
        BattleUnit battleUnit = this.slots[3];
        this.companionRosterIndex = n;
        BattleUnit battleUnit2 = this.companionRoster.get(n);
        battleUnit2.formationSlot = 3;
        this.slots[3] = battleUnit2;
        this.startReplacementPresentation(scene, 3, battleUnit, battleUnit2);
    }

    private void startEnemyReplacement(VqsvGameRuntime.Scene scene, int n, int n2) {
        BattleUnit battleUnit = this.slots[n];
        this.enemyRosterIndices[n] = n2;
        BattleUnit battleUnit2 = this.enemyRoster.get(n2);
        battleUnit2.formationSlot = n;
        this.slots[n] = battleUnit2;
        scene.session.progression.collection.markSeen(battleUnit2.speciesId);
        scene.session.story.trace().add("UNIFIED-DESIGN gym 2v2 enemy replacement slot=" + n + " member=" + (n2 + 1) + " species=" + battleUnit2.speciesId);
        this.startReplacementPresentation(scene, n, battleUnit, battleUnit2);
    }

    private void startReplacementPresentation(VqsvGameRuntime.Scene scene, int n, BattleUnit battleUnit, BattleUnit battleUnit2) {
        this.campaignTelemetry.recordSwitch(n >= 2, this.forcedReplacement);
        this.traitProjection.onSwitch(battleUnit, battleUnit2, n, this.turn, this.actionIndex, !battleUnit.alive());
        scene.battlePetStateDetailUi.close();
        this.replacementFrame = 0;
        this.replacementCadence = 0;
        this.slotVisible[n] = true;
        this.actionHidden[n] = false;
        this.spriteStates[n] = 0;
        this.spriteStateStartTicks[n] = scene.battleAnimationTick;
        this.displayHp[n] = battleUnit2.hp();
        this.applyCposFrame(n, 0);
        this.state = State.REPLACEMENT;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
        scene.session.runtime.battleStateName = "2V2_REPLACEMENT_SLOT" + n;
        this.activeActorSlot = n;
        this.activeTargetSlot = -1;
        scene.battleLog = "\u0110\u00e3 thay \u0111\u1ed5i s\u1ee7ng v\u1eadt: " + this.name(n);
        this.clearEdges(scene);
        scene.session.story.trace().add("PORTED source op54 P15 replacement slot=" + n + " forced=" + this.forcedReplacement + " oldSpecies=" + battleUnit.speciesId + " newSpecies=" + battleUnit2.speciesId + " cposGroup=1 cposRow=" + n + " frames=" + this.cposFrameCount(n));
    }

    private void tickReplacement(VqsvGameRuntime.Scene scene) {
        int n = this.cposFrameCount(this.replacementSlot);
        if (n <= 0) {
            this.finishReplacement(scene);
            return;
        }
        this.applyCposFrame(this.replacementSlot, this.replacementFrame);
        ++this.replacementCadence;
        if (this.replacementCadence < 2) {
            return;
        }
        this.replacementCadence = 0;
        ++this.replacementFrame;
        if (this.replacementFrame < n) {
            return;
        }
        this.replacementFrame = n - 1;
        this.applyCposFrame(this.replacementSlot, this.replacementFrame);
        this.finishReplacement(scene);
    }

    private void finishReplacement(VqsvGameRuntime.Scene scene) {
        int n = this.replacementSlot;
        ReplacementContinuation replacementContinuation = this.replacementContinuation;
        this.replacementSlot = -1;
        this.forcedReplacement = false;
        if (replacementContinuation == ReplacementContinuation.BEGIN_COMMANDS) {
            this.beginPlayerDecisions(scene);
        } else if (replacementContinuation == ReplacementContinuation.NEXT_COMMAND) {
            this.enterNextPlayerCommand(scene, n + 1);
        } else {
            this.state = State.RESOLVE;
            scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
            scene.session.runtime.battleStateName = "2V2_RESOLVE";
            this.activeActorSlot = -1;
            this.activeTargetSlot = -1;
        }
    }

    private int firstDeadPlayerSlotWithReserve(VqsvGameRuntime.Scene scene) {
        if (!this.slots[2].alive() && this.hasLivingPlayerReserve(scene)) {
            return 2;
        }
        if (!this.slots[3].alive() && this.playerControlsBoth && this.hasLivingPlayerReserve(scene)) {
            return 3;
        }
        if (!this.slots[3].alive() && !this.playerControlsBoth && this.firstLivingCompanionReserveIndex() >= 0) {
            return 3;
        }
        return -1;
    }

    private int firstDeadEnemySlotWithReserve() {
        if (this.firstLivingEnemyReserveIndex() < 0) {
            return -1;
        }
        if (!this.slots[0].alive()) {
            return 0;
        }
        if (!this.slots[1].alive()) {
            return 1;
        }
        return -1;
    }

    private int tryRainbowCharmRevive(VqsvGameRuntime.Scene scene, int n, String string) {
        if (this.rainbowCharms == null || n < 0 || n >= this.slots.length || this.slots[n] == null || this.slots[n].ownerSide != 0 || this.slots[n].alive()) {
            return 0;
        }
        int n2 = this.rainbowCharms.hasMechanic(RainbowCharmCatalog.Mechanic.BATTLE_REVIVE) ? SOURCE_RANDOM.a("battle.2v2.rainbowCharm.revive", 100, scene.session.story.trace()) : -1;
        int n3 = this.rainbowCharms.tryRevive(this.slots[n], n2);
        if (n3 > 0) {
            this.slotVisible[n] = true;
            this.displayHp[n] = n3;
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM 2v2 battle_revive slot=" + n + " roll=" + n2 + " hp=" + n3 + " context=" + string);
        }
        return n3;
    }

    private boolean hasLivingPlayerReserve(VqsvGameRuntime.Scene scene) {
        for (PetState petState : this.playerBattleOwners) {
            if (petState == this.rosterOwners[0] || petState == this.rosterOwners[1] || !this.unitForOwner(scene, petState).alive()) continue;
            return true;
        }
        return false;
    }

    private PetState firstLivingPlayerBattleOwner() {
        return this.firstLivingPlayerBattleOwner(null);
    }

    private PetState firstLivingPlayerBattleOwner(PetState petState) {
        for (PetState petState2 : this.playerBattleOwners) {
            BattleUnit battleUnit = this.rosterUnits.get(petState2);
            if (petState2 == petState || battleUnit == null || !battleUnit.alive()) continue;
            return petState2;
        }
        return null;
    }

    private int firstLivingCompanionIndex(int n) {
        for (int i = Math.max(0, n); i < this.companionRoster.size(); ++i) {
            if (!this.companionRoster.get(i).alive()) continue;
            return i;
        }
        return -1;
    }

    private int firstLivingCompanionReserveIndex() {
        for (int i = 0; i < this.companionRoster.size(); ++i) {
            if (i == this.companionRosterIndex || !this.companionRoster.get(i).alive()) continue;
            return i;
        }
        return -1;
    }

    private int firstLivingEnemyReserveIndex() {
        for (int i = 0; i < this.enemyRoster.size(); ++i) {
            if (i == this.enemyRosterIndices[0] || i == this.enemyRosterIndices[1] || !this.enemyRoster.get(i).alive()) continue;
            return i;
        }
        return -1;
    }

    private BattleUnit activeUnitForOwner(PetState petState) {
        if (petState == this.rosterOwners[0]) {
            return this.slots[2];
        }
        if (petState == this.rosterOwners[1]) {
            return this.slots[3];
        }
        return null;
    }

    private BattleUnit sourcePlayerUnit(VqsvGameRuntime.Scene scene, PetState petState) {
        return PetBattleAdapter.toBattleUnit(petState, (byte)0, scene.session.progression.badges);
    }

    private BattleUnit unitForOwner(VqsvGameRuntime.Scene scene, PetState petState) {
        BattleUnit battleUnit = this.rosterUnits.get(petState);
        if (battleUnit == null) {
            battleUnit = this.sourcePlayerUnit(scene, petState);
            this.rosterUnits.put(petState, battleUnit);
        }
        return battleUnit;
    }

    private void syncPetMenuScroll(VqsvGameRuntime.Scene scene) {
        int n = 6;
        int n2 = Math.max(0, scene.battleMenuIds.length - n);
        if (scene.battleMenuIndex < scene.battleMenuScroll) {
            scene.battleMenuScroll = scene.battleMenuIndex;
        } else if (scene.battleMenuIndex >= scene.battleMenuScroll + n) {
            scene.battleMenuScroll = scene.battleMenuIndex - n + 1;
        }
        scene.battleMenuScroll = Math.max(0, Math.min(n2, scene.battleMenuScroll));
        this.syncPetMenuState(scene);
    }

    private void syncPetMenuState(VqsvGameRuntime.Scene scene) {
        scene.battleChoiceUi = scene.battleChoiceUi.withVisibleRows(6).withViewportScroll(scene.battleMenuIndex, scene.battleMenuScroll);
        scene.battleMenuIndex = scene.battleChoiceUi.selectedIndex;
        scene.battleMenuScroll = scene.battleChoiceUi.scroll;
        VqsvBattlePetStateView[] vqsvBattlePetStateViewArray = new VqsvBattlePetStateView[6];
        int n = scene.battleMenuScroll;
        for (int i = 0; i < vqsvBattlePetStateViewArray.length; ++i) {
            PetState petState;
            int n2;
            int n3 = n + i;
            vqsvBattlePetStateViewArray[i] = n3 >= scene.battleMenuIds.length ? VqsvBattlePetStateView.empty(i) : PetBattleViewAdapter.toPetStateView(i, n2, petState, (petState = scene.session.pets.roster.get(n2 = scene.battleMenuIds[n3])) == this.rosterOwners[0] || petState == this.rosterOwners[1]);
        }
        scene.battlePetStateRows = vqsvBattlePetStateViewArray;
    }

    private void setPetMenuMessage(VqsvGameRuntime.Scene scene, String string) {
        scene.battleMenuSubtitle = string == null ? "" : string;
        List<String> list = Arrays.asList(scene.battleMenuNames);
        List<String> list2 = Arrays.asList(scene.battleMenuValues);
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int n : scene.battleMenuIds) {
            arrayList.add(n);
        }
        scene.battleChoiceUi = VqsvChoiceUiView.battle(scene.battleMenuTitle, scene.battleMenuSubtitle, scene.battleMenuAction, list, list2, Collections.emptyList(), arrayList, Collections.emptyList(), scene.battleMenuIndex, scene.battleMenuScroll).withVisibleRows(6);
        this.syncPetMenuState(scene);
    }

    private static int petMenuIndexAt(int n, int n2, int n3, int n4) {
        return VqsvPetStateUiLayout.petIndexAt(n, n2, n4, n3);
    }

    private int cposFrameCount(int n) {
        short[] sArray = n >= 0 && n < this.cposRows.length ? this.cposRows[n] : null;
        return sArray == null ? 0 : sArray.length / 4;
    }

    private void applyCposFrame(int n, int n2) {
        int n3;
        int n4;
        short[] sArray = n >= 0 && n < this.cposRows.length ? this.cposRows[n] : null;
        int n5 = n4 = sArray == null ? 0 : sArray.length / 4;
        if (n4 > 0) {
            int n6 = Math.max(0, Math.min(n4 - 1, n2));
            int n7 = n6 * 4;
            this.actorX[n] = sArray[n7];
            this.actorY[n] = sArray[n7 + 1];
            this.markerX[n] = sArray[n7 + 2];
            this.markerY[n] = sArray[n7 + 3];
            return;
        }
        short[] sArray2 = VqsvBattleAnimationTables.instance().posRow(1);
        if (sArray2.length >= (n3 = n * 4) + 4) {
            this.actorX[n] = sArray2[n3];
            this.actorY[n] = sArray2[n3 + 1];
            this.markerX[n] = sArray2[n3 + 2];
            this.markerY[n] = sArray2[n3 + 3];
        }
    }

    private boolean battleFinished(VqsvGameRuntime.Scene scene) {
        if (!this.slots[0].alive() && !this.slots[1].alive() && this.firstLivingEnemyReserveIndex() < 0) {
            this.awardExp(scene);
            this.enterResult(scene, 0, "Chi\u1ebfn th\u1eafng!" + (String)(this.expSummary.isEmpty() ? "" : " " + this.expSummary));
            return true;
        }
        if (!this.slots[2].alive() && !this.slots[3].alive()) {
            this.enterResult(scene, 1, "Th\u1ea5t b\u1ea1i!");
            return true;
        }
        return false;
    }

    private void enterResult(VqsvGameRuntime.Scene scene, int n, String object) {
        this.finishBattleStatuses(scene);
        this.persistRosterUnits();
        if (n == 0) {
            this.resolveNpcVictoryReward(scene);
            if (this.npcVictoryRewardMoney > 0) {
                object = (String)object + " Th\u01b0\u1edfng +" + this.npcVictoryRewardMoney + " kim.";
            }
        }
        scene.battleResultIndex = n;
        scene.battleBranchTarget = n >= 0 && n < this.branches.length ? this.branches[n] : -1;
        scene.battleLog = object;
        this.state = State.RESULT;
        scene.session.runtime.battleStateName = n == 0 ? "2V2_WIN" : "2V2_LOSE";
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
        this.activeActorSlot = -1;
        this.activeTargetSlot = -1;
        this.wait = 24;
        scene.session.story.trace().add("PORTED source op54 simultaneous2v2 result=" + n + " branch=" + scene.battleBranchTarget + " enemyHp=[" + this.slots[0].hp() + "," + this.slots[1].hp() + "] playerHp=[" + this.slots[2].hp() + "," + this.slots[3].hp() + "]");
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

    private void awardExp(VqsvGameRuntime.Scene scene) {
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        int n4 = 0;
        for (PetState object2 : this.participantOwners) {
            BattleUnit battleUnit = this.rosterUnits.get(object2);
            if (battleUnit == null || !battleUnit.alive()) continue;
            ++n4;
        }
        if (n4 <= 0) {
            return;
        }
        for (PetState petState : this.participantOwners) {
            BattleUnit battleUnit = this.rosterUnits.get(petState);
            if (battleUnit == null || !battleUnit.alive()) continue;
            int n5 = 0;
            boolean bl = battleUnit.hasSourceHeldItem(5);
            int n6 = bl ? battleUnit.sourceHeldItemParam(5, 5, 0) : 0;
            PetTraitEventContexts.ExperienceContext experienceContext = this.traitProjection.projectExperience(battleUnit, battleUnit.formationSlot, this.turn, this.actionIndex);
            for (BattleUnit battleUnit2 : this.enemyRoster) {
                BattleRenderUnit battleRenderUnit = VqsvBattleRenderAdapter.toRenderUnit(battleUnit2, false);
                n5 += this.outcomeEngine.expAward(new BattleOutcomeEngine.ExpAwardInput(battleUnit2.level, battleRenderUnit.nature, battleUnit.level, n4, 1000, bl, n6, experienceContext.multiplierPercent, experienceContext.stackable));
            }
            battleUnit.addSourceExp(n5);
            n += n5;
            scene.session.story.trace().add("PORTED op54 2v2 EXP rosterSlot=" + petState.slot + " species=" + battleUnit.speciesId + " award=" + n5 + " participants=" + n4 + " heldItem5Multiplier=" + n6);
        }
        int n7 = 1;
        for (PetState petState : this.participantOwners) {
            BattleUnit battleUnit = this.rosterUnits.get(petState);
            if (battleUnit == null || !battleUnit.alive()) continue;
            n7 = battleUnit.level;
        }
        boolean bl = scene.session.progression.badges.achieved(7);
        for (PetState petState : scene.session.pets.roster) {
            BattleUnit battleUnit;
            if (petState == null || this.participantOwners.contains(petState) || !(battleUnit = this.unitForOwner(scene, petState)).alive()) continue;
            BattleOutcomeEngine.ReserveShareResult reserveShareResult = this.outcomeEngine.decideReserveShare(new BattleOutcomeEngine.ReserveShareInput(bl, battleUnit.hasSourceHeldItem(6)));
            if (reserveShareResult.outcome == BattleOutcomeEngine.ReserveShareOutcome.SKIP) continue;
            int n8 = 0;
            PetTraitEventContexts.ExperienceContext experienceContext = this.traitProjection.projectExperience(battleUnit, battleUnit.formationSlot, this.turn, this.actionIndex);
            for (BattleUnit battleUnit3 : this.enemyRoster) {
                BattleRenderUnit battleRenderUnit = VqsvBattleRenderAdapter.toRenderUnit(battleUnit3, false);
                n8 += this.outcomeEngine.expAward(new BattleOutcomeEngine.ExpAwardInput(battleUnit3.level, battleRenderUnit.nature, n7, n4, reserveShareResult.divisor, false, 0, experienceContext.multiplierPercent, experienceContext.stackable));
            }
            battleUnit.addSourceExp(n8);
            n2 += n8;
            scene.session.story.trace().add("UNIFIED-DESIGN 2v2 reserve EXP rosterSlot=" + petState.slot + " species=" + battleUnit.speciesId + " award=" + n8 + " participants=" + n4 + " divisor=" + reserveShareResult.divisor + " heldItem6=" + battleUnit.hasSourceHeldItem(6) + " globalShare=" + bl);
        }
        this.persistRosterUnits();
        this.expSummary = "EXP tr\u1ef1c ti\u1ebfp +" + n + ", d\u1ef1 b\u1ecb +" + n2 + (String)(n3 > 0 ? ", l\u00ean c\u1ea5p " + n3 + " l\u1ea7n." : ".");
        scene.session.story.trace().add("UNIFIED-DESIGN 2v2 EXP summary " + this.expSummary + " rule=alive-entered-participants-divide-defeated-enemy-roster");
    }

    static int heldItemActionPriority(BattleUnit battleUnit) {
        if (battleUnit == null || !battleUnit.hasSourceHeldItem(7)) {
            return 0;
        }
        return 1;
    }

    static int compareActionOrder(BattleUnit battleUnit, int n, BattleUnit battleUnit2, int n2) {
        int n3 = Integer.compare(VqsvDoubleBattleRuntime.heldItemActionPriority(battleUnit2), VqsvDoubleBattleRuntime.heldItemActionPriority(battleUnit));
        if (n3 != 0) {
            return n3;
        }
        int n4 = Integer.compare(battleUnit2.currentStats[4], battleUnit.currentStats[4]);
        return n4 != 0 ? n4 : Integer.compare(n, n2);
    }

    private void finish(VqsvGameRuntime.Scene scene) {
        this.finishBattleStatuses(scene);
        this.persistRosterUnits();
        if (scene.battleResultIndex == 0) {
            this.applyDeferredDoubleBattleProgression(scene);
        }
        for (PetState petState : scene.session.pets.roster) {
            petState.sourceD(false);
            petState.sourceTurnUsed = false;
        }
        scene.session.runtime.battleOverlayTicks = 0;
        scene.session.runtime.battleUiMode = VqsvBattleUiMode.BATTLE;
        scene.session.runtime.battleStateName = "2V2_DONE";
        scene.battleBackgroundSnapshot = null;
        scene.battleRenderState = VqsvBattleRenderState.EMPTY;
        scene.battleSkillRenderState = VqsvBattleSkillRenderState.EMPTY;
        scene.battleTargetRenderState = VqsvBattleTargetRenderState.EMPTY;
        scene.battleCommandRenderState = VqsvBattleCommandRenderState.EMPTY;
        this.campaignTelemetry.finish(scene.battleResultIndex, scene.battleBranchTarget, Math.max(1, this.turn));
        if (this.aiV2Memory != null) {
            int n = this.aiV2Memory.eventCount(Math.max(1, this.turn));
            this.aiV2Memory.clear();
            scene.session.story.trace().add("UNIFIED-DESIGN AI-V2-C memory disposed encounter=" + this.aiV2Encounter.encounterKey + " events=" + n + " persisted=false");
        }
        if (scene.battleResultIndex == 1) {
            BattleLossWorldService.prepare(scene, "source op54 simultaneous2v2 defeat", this.playerDefeatResolution);
        }
        this.state = State.DONE;
    }

    private void applyDeferredDoubleBattleProgression(VqsvGameRuntime.Scene scene) {
        for (PetState petState : this.participantOwners) {
            BattleUnit battleUnit = this.rosterUnits.get(petState);
            if (battleUnit == null || !battleUnit.alive()) continue;
            int n = 0;
            while (battleUnit.canSourceLevelUp()) {
                int n2 = battleUnit.level;
                battleUnit.sourceLevelUpOnce();
                ++n;
                for (int n3 : battleUnit.sourceLearnCandidateSkillIdsBetween(n2, battleUnit.level)) {
                    if (VqsvDoubleBattleRuntime.containsSkill(battleUnit, n3)) continue;
                    if (battleUnit.hasFreeSkillSlot()) {
                        battleUnit.learnSourceSkill(n3);
                        continue;
                    }
                    scene.session.story.trace().add("UNIFIED-DESIGN 2v2 EXP skill pending species=" + battleUnit.speciesId + " skill=" + n3 + " policy=skill-dashboard");
                }
            }
            if (n <= 0) continue;
            BattlePetStateAdapter.persist(petState, battleUnit);
            scene.session.story.trace().add("UNIFIED-DESIGN 2v2 deferred progression species=" + battleUnit.speciesId + " levels=" + n + " level=" + battleUnit.level + " afterResultWindow=true");
        }
    }

    private static boolean containsSkill(BattleUnit battleUnit, int n) {
        for (int i = 0; i < battleUnit.skillCount; ++i) {
            if (battleUnit.skillIds[i] != n) continue;
            return true;
        }
        return false;
    }

    private int maximumPlayerRosterLevel() {
        int n = 0;
        for (PetState petState : this.playerBattleOwners) {
            n = Math.max(n, petState.level);
        }
        return n;
    }

    private void syncRenderState(VqsvGameRuntime.Scene scene) {
        if (!this.entered || this.state == State.DONE) {
            return;
        }
        int n = 0;
        int n2 = 2;
        VqsvBattleRenderState.UnitState[] unitStateArray = new VqsvBattleRenderState.UnitState[4];
        for (int i = 0; i < unitStateArray.length; ++i) {
            unitStateArray[i] = this.unitState(i, i == n2 ? this.slots[i].exp : 0);
        }
        VqsvBattleRenderState.UnitState unitState = unitStateArray[n];
        VqsvBattleRenderState.UnitState unitState2 = unitStateArray[n2];
        VqsvDoubleBattlePresentationState.SlotState[] slotStateArray = new VqsvDoubleBattlePresentationState.SlotState[this.slots.length];
        for (int i = 0; i < this.slots.length; ++i) {
            boolean bl = this.state == State.ACTION && i == this.actionDamageReceiverSlot && this.actionDeathSlot < 0;
            slotStateArray[i] = new VqsvDoubleBattlePresentationState.SlotState(this.actorX[i], this.actorY[i], this.markerX[i], this.markerY[i], this.slotVisible[i] && !this.actionHidden[i] && (this.slots[i].alive() || bl), this.spriteStates[i], this.actionSpriteCursor(scene, i));
        }
        this.syncActionSceneState(scene);
        scene.battleRenderState = new VqsvBattleRenderState(unitState, unitState2, new VqsvBattleRenderState.MarkerState(true, this.activeActorSlot >= 0, this.activeActorSlot >= 2, 88, 46, 86, 196), scene.battleLog, this.turn, unitStateArray, this.activeActorSlot, this.activeTargetSlot, new VqsvDoubleBattlePresentationState(slotStateArray, this.actionActorSlot, this.actionTargetSlot, this.actionDamageReceiverSlot, this.actionEffectSlot, this.actionPostSlot, this.actionDeathSlot, this.actionLEffectActive ? this.actionActorSlot : -1));
        scene.battleTurn = this.turn;
        scene.battleEnemyVisualId = unitState.visualId;
        scene.battlePlayerVisualId = unitState2.visualId;
    }

    private VqsvBattleRenderState.UnitState unitState(int n, int n2) {
        BattleUnit battleUnit = this.slots[n];
        BattleRenderUnit battleRenderUnit = this.render(n);
        return new VqsvBattleRenderState.UnitState(battleRenderUnit.name, battleRenderUnit.level, battleRenderUnit.visualId, battleRenderUnit.element, false, this.displayHp[n], battleRenderUnit.maxHp, n2, n >= 2 ? battleUnit.nextLevelEnergy() : 1, 100, 0, new int[6], new int[]{145, 145, 145, 145, 145, 145}, BattleStatusPresentationProjector.project(battleUnit));
    }

    private void syncActionSceneState(VqsvGameRuntime.Scene scene) {
        boolean bl;
        boolean bl2;
        int n;
        if (this.state != State.ACTION) {
            this.clearActionSceneState(scene);
            return;
        }
        scene.battleP7Phase = this.actionPhase == 0 ? 1 : (this.actionPhase == 1 ? 2 : 3);
        scene.battleP7Ticks = this.actionPhase == 0 && this.actionSpecialActive ? this.actionSpecialTicks : this.actionTicks;
        scene.battleP7AttackerPlayerSide = this.actionActorSlot >= 2;
        scene.battleP7TargetPlayerSide = this.actionTargetSlot >= 2;
        scene.battleP7DamagePlayerSide = this.actionDamageReceiverSlot >= 2;
        scene.battleP7EffectOnPlayerSide = this.actionEffectSlot >= 2;
        int n2 = this.actionEffectSlot >= 0 ? this.spriteStates[this.actionEffectSlot] : 0;
        int n3 = n = this.actionEffectSlot >= 0 ? this.actionSpriteCursor(scene, this.actionEffectSlot) : -1;
        if (this.actionEffectSlot >= 2) {
            scene.battleP7BaseStatePlayerSide = n2;
            scene.battleP7BaseCursorPlayerSide = n;
        } else {
            scene.battleP7BaseStateEnemySide = n2;
            scene.battleP7BaseCursorEnemySide = n;
        }
        scene.battleP7ActorEffectVisible = this.actionPhase == 0 && this.actionActorAnimation != null && this.actionActorAnimation.started() && !this.actionActorAnimation.stopped();
        scene.battleP7ActorEffectOnPlayerSide = this.actionEffectSlot >= 2;
        scene.battleP7ActorEffectSourceId = scene.battleP7ActorEffectVisible ? this.actionActorAnimation.sourceEffectId : -1;
        scene.battleP7ActorEffectSpriteId = scene.battleP7ActorEffectVisible ? this.actionActorAnimation.spriteId : -1;
        scene.battleP7ActorEffectState = scene.battleP7ActorEffectVisible ? this.actionActorAnimation.state : 0;
        scene.battleP7ActorEffectCursor = scene.battleP7ActorEffectVisible ? this.actionActorAnimation.cursor() : 0;
        scene.battleP7SpecialVisible = bl2 = this.actionPhase == 0 && this.actionSpecialActive && VqsvDoubleBattleRuntime.isSupportedActionSpecialType(this.actionSpecialType) && this.actionSpecialTicks <= this.actionSpecialDuration();
        scene.battleP7SpecialOnPlayerSide = this.actionEffectSlot >= 2;
        scene.battleP7SpecialType = bl2 ? this.actionSpecialType : -1;
        scene.battleP7SpecialAlpha = this.specialValue(1, 0);
        scene.battleP7SpecialRed = this.specialValue(2, 0);
        scene.battleP7SpecialGreen = this.specialValue(3, 0);
        scene.battleP7SpecialBlue = this.specialValue(4, 0);
        scene.battleP7SpecialDuration = bl2 ? this.actionSpecialDuration() : 0;
        scene.battleP7SpecialInterval = this.actionSpecialType == 9 ? Math.max(1, this.specialValue(7, 1)) : 1;
        scene.battleP7SpecialTextureId = this.actionSpecialType == 1 ? this.specialValue(3, -1) : -1;
        scene.battleP7SpecialBlendMode = this.actionSpecialType == 1 ? this.specialValue(4, 0) : 0;
        scene.battleP7SpecialScrollMode = this.actionSpecialType == 1 ? this.specialValue(5, 0) : 0;
        scene.battleP7SpecialRow = bl2 ? Arrays.copyOf(this.actionSpecialRow, this.actionSpecialRow.length) : new short[]{};
        scene.battleP7DamageVisible = this.actionPhase == 1 && this.actionDamageTextActive();
        scene.battleP7DamageText = scene.battleP7DamageVisible && this.actionHit ? "-" + this.actionDamage : "";
        scene.battleP7DamageCritical = scene.battleP7DamageVisible && this.actionHit && this.actionDamageResult != null && this.actionDamageResult.critFlag == 1;
        scene.battleP7DebuffText = scene.battleP7DamageVisible && this.actionHit ? this.actionDebuffText() : "";
        scene.battleP7MissText = scene.battleP7DamageVisible && !this.actionHit ? "N\u00e9 tr\u00e1nh" : "";
        scene.battleP7PostEffectVisible = this.actionPhase == 2 && !this.actionPostText.isEmpty();
        scene.battleP7PostEffectPlayerSide = this.actionPostSlot >= 2;
        scene.battleP7PostEffectText = scene.battleP7PostEffectVisible ? this.actionPostText : "";
        scene.battleP7DeathEffectVisible = this.actionDeathActive;
        scene.battleP7DeathEffectPlayerSide = this.actionDeathSlot >= 2;
        scene.battleP7DeathEffectSpriteId = this.actionDeathSlot >= 0 ? this.render((int)this.actionDeathSlot).visualId : -1;
        scene.battleP7DeathEffectTick = this.actionDeathTicks;
        scene.battleP7DeathEffectDuration = this.actionDeathDuration;
        scene.battleLVisible = bl = this.actionPhase == 0 && this.actionLEffectActive && this.actionLEffectRow.length > 0;
        scene.battleLPlayerSide = bl && this.actionActorSlot >= 2;
        scene.battleLDrawAfter = bl && this.actionLEffectDrawAfter;
        scene.battleLType = bl ? this.actionLEffectRow[0] : -1;
        scene.battleLSpriteId = bl ? this.render((int)this.actionActorSlot).visualId : -1;
        scene.battleLFrame = bl ? Math.max(0, Math.min(this.actionLEffectFrameCount() - 1, this.actionLEffectTicks)) : 0;
        scene.battleLDirection = 0;
        short[] sArray = scene.battleLRow = bl ? Arrays.copyOf(this.actionLEffectRow, this.actionLEffectRow.length) : new short[]{};
        scene.battleRainbowSkillAnimation = this.actionPhase == 0 && this.actionRainbowSkillAnimation != null ? this.actionRainbowSkillAnimation.view(this.actionTargetSlot, this.actionTargetSlot >= 2, this.actionActorSlot, this.actionActorSlot >= 2) : RainbowSkillAnimationView.EMPTY;
    }

    private int specialValue(int n, int n2) {
        return n >= 0 && n < this.actionSpecialRow.length ? this.actionSpecialRow[n] : n2;
    }

    private String actionDebuffText() {
        if (this.actionDamageResult == null || this.actionDamageResult.appliedDebuffId < 0) {
            return "";
        }
        BattleEffectRow battleEffectRow = VqsvBattleTables.instance().effect(1, this.actionDamageResult.appliedDebuffId);
        return battleEffectRow == null ? "" : battleEffectRow.name("");
    }

    private void syncSkillState(VqsvGameRuntime.Scene scene) {
        BattleUnit battleUnit = this.slots[this.commandActorSlot];
        int n = this.skillCount(battleUnit);
        String[] stringArray = new String[n];
        String[] stringArray2 = new String[n];
        int[] nArray = new int[n];
        for (int i = 0; i < n; ++i) {
            nArray[i] = battleUnit.skillAt(i);
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(nArray[i]);
            stringArray[i] = battleSkillRow == null ? "K\u1ef9 n\u0103ng " + nArray[i] : battleSkillRow.name("K\u1ef9 n\u0103ng " + nArray[i]);
            stringArray2[i] = battleUnit.skillPpAt(i) + "/" + (battleSkillRow == null ? battleUnit.skillPpAt(i) : battleSkillRow.ppMax);
        }
        BattleSkillRow battleSkillRow = n == 0 ? null : VqsvBattleTables.instance().skill(nArray[Math.max(0, Math.min(n - 1, this.selectedSkillIndex))]);
        int n2 = this.selectedSkillIndex = n == 0 ? 0 : Math.max(0, Math.min(n - 1, this.selectedSkillIndex));
        if (this.selectedSkillIndex < this.skillScroll) {
            this.skillScroll = this.selectedSkillIndex;
        } else if (this.selectedSkillIndex >= this.skillScroll + 5) {
            this.skillScroll = this.selectedSkillIndex - 4;
        }
        this.skillScroll = Math.max(0, Math.min(Math.max(0, n - 5), this.skillScroll));
        scene.battleSkillNames = stringArray;
        scene.battleSkillPpLabels = stringArray2;
        scene.battleSkillIds = nArray;
        scene.battleSkillIndex = this.selectedSkillIndex;
        scene.battleSkillScroll = this.skillScroll;
        scene.battleSkillDescription = battleSkillRow == null ? "" : battleSkillRow.description("");
        scene.battleSkillRenderState = new VqsvBattleSkillRenderState(stringArray, stringArray2, nArray, this.selectedSkillIndex, this.skillScroll, scene.battleSkillDescription, 5);
    }

    private void syncTargetState(VqsvGameRuntime.Scene scene) {
        String[] stringArray = new String[this.targetSlots.length];
        for (int i = 0; i < this.targetSlots.length; ++i) {
            stringArray[i] = this.name(this.targetSlots[i]);
        }
        this.selectedTargetIndex = Math.max(0, Math.min(this.selectedTargetIndex, this.targetSlots.length - 1));
        this.activeTargetSlot = this.targetSlots[this.selectedTargetIndex];
        scene.battleTargetRenderState = new VqsvBattleTargetRenderState(stringArray, this.targetSlots, this.selectedTargetIndex, this.targetSlots.length, this.activeTargetSlot >= 2);
    }

    private int[] legalTargets(int n, int n2) {
        int[] nArray;
        boolean bl;
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n2);
        boolean bl2 = bl = battleSkillRow != null && battleSkillRow.targetSide == 1;
        if (DoubleBattleSkillScopeCatalog.scope(battleSkillRow) == DoubleBattleSkillScopeCatalog.Scope.ALL_ALLIES) {
            bl = true;
        }
        if (n >= 2) {
            if (bl) {
                int[] nArray2 = new int[2];
                nArray2[0] = 2;
                nArray = nArray2;
                nArray2[1] = 3;
            } else {
                int[] nArray3 = new int[2];
                nArray3[0] = 0;
                nArray = nArray3;
                nArray3[1] = 1;
            }
        } else if (bl) {
            int[] nArray4 = new int[2];
            nArray4[0] = 0;
            nArray = nArray4;
            nArray4[1] = 1;
        } else {
            int[] nArray5 = new int[2];
            nArray5[0] = 2;
            nArray = nArray5;
            nArray5[1] = 3;
        }
        int[] nArray6 = nArray;
        int n3 = 0;
        for (int n4 : nArray6) {
            if (!this.slots[n4].alive()) continue;
            ++n3;
        }
        int[] nArray7 = new int[n3];
        int n5 = 0;
        for (int n6 : nArray6) {
            if (!this.slots[n6].alive()) continue;
            nArray7[n5++] = n6;
        }
        return nArray7;
    }

    private int groupSecondaryTarget(int n, int n2, int n3) {
        int[] nArray;
        boolean bl;
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n3);
        DoubleBattleSkillScopeCatalog.Scope scope = DoubleBattleSkillScopeCatalog.scope(battleSkillRow);
        boolean bl2 = scope == DoubleBattleSkillScopeCatalog.Scope.ALL_ENEMIES;
        boolean bl3 = bl = scope == DoubleBattleSkillScopeCatalog.Scope.ALL_ALLIES;
        if (!bl2 && !bl) {
            return -1;
        }
        if (bl) {
            int[] nArray2;
            if (n >= 2) {
                int[] nArray3 = new int[2];
                nArray3[0] = 2;
                nArray2 = nArray3;
                nArray3[1] = 3;
            } else {
                int[] nArray4 = new int[2];
                nArray4[0] = 0;
                nArray2 = nArray4;
                nArray4[1] = 1;
            }
            nArray = nArray2;
        } else {
            int[] nArray5;
            if (n >= 2) {
                int[] nArray6 = new int[2];
                nArray6[0] = 0;
                nArray5 = nArray6;
                nArray6[1] = 1;
            } else {
                int[] nArray7 = new int[2];
                nArray7[0] = 2;
                nArray5 = nArray7;
                nArray7[1] = 3;
            }
            nArray = nArray5;
        }
        for (int n4 : nArray) {
            if (n4 == n2 || this.slots[n4] == null || !this.slots[n4].alive()) continue;
            return n4;
        }
        return -1;
    }

    private BattleAiDecision chooseAiDecision(VqsvGameRuntime.Scene scene, int n, BattleAiProfile battleAiProfile, int n3) {
        BattleUnit[] battleUnitArray;
        BattleUnit[] battleUnitArray2;
        boolean bl;
        BattleUnit battleUnit = this.slots[n];
        boolean bl2 = bl = n >= 2;
        if (bl) {
            BattleUnit[] battleUnitArray3 = new BattleUnit[2];
            battleUnitArray3[0] = this.slots[2];
            battleUnitArray2 = battleUnitArray3;
            battleUnitArray3[1] = this.slots[3];
        } else {
            BattleUnit[] battleUnitArray4 = new BattleUnit[2];
            battleUnitArray4[0] = this.slots[0];
            battleUnitArray2 = battleUnitArray4;
            battleUnitArray4[1] = this.slots[1];
        }
        BattleUnit[] battleUnitArray5 = battleUnitArray2;
        if (bl) {
            BattleUnit[] battleUnitArray6 = new BattleUnit[2];
            battleUnitArray6[0] = this.slots[0];
            battleUnitArray = battleUnitArray6;
            battleUnitArray6[1] = this.slots[1];
        } else {
            BattleUnit[] battleUnitArray7 = new BattleUnit[2];
            battleUnitArray7[0] = this.slots[2];
            battleUnitArray = battleUnitArray7;
            battleUnitArray7[1] = this.slots[3];
        }
        BattleUnit[] battleUnitArray8 = battleUnitArray;
        return this.aiDecisionEngine.decide(new BattleAiDecisionEngine.Input(battleUnit, battleUnitArray5, battleUnitArray8, new BattleUnit[]{}, battleAiProfile, n3 > 0 ? VqsvDoubleBattleRuntime.battleAiItemOptions() : Collections.emptyList(), n3, this.aiLastSkill.getOrDefault(battleUnit, -1), this.aiRepeatCount.getOrDefault(battleUnit, 0), this.turn, Integer.MAX_VALUE, (string, n2) -> SOURCE_RANDOM.a("battle.ai.2v2." + String.valueOf((Object)battleAiProfile.tier) + ".slot" + n + "." + string, n2, scene.session.story.trace())));
    }

    private List<BattleAiDecision> inspectAiV2JointRound(VqsvGameRuntime.Scene scene, List<BattleAiDecision> list) {
        if (!this.aiV2Mode.shadowEnabled || this.aiV2Encounter == null || this.aiV2Memory == null || list.size() != 2 || list.get(0) == null || list.get(1) == null) {
            return list;
        }
        List<BattleAiObservationFactory.Input> list2 = Arrays.asList(this.aiV2Input(0), this.aiV2Input(1));
        List<String> list3 = Arrays.asList(this.aiV2ProductionActionKey(0, list.get(0)), this.aiV2ProductionActionKey(1, list.get(1)));
        try {
            BattleAiJointRoundPlanner.Result result = this.aiV2JointPlanner.inspect(list2, list, list3);
            scene.session.story.trace().add(result.traceLine());
            if (!this.aiV2Mode.gameplayCommitEnabled) {
                return list;
            }
            BattleAiJointRoundDecisionAdapter.Result result2 = this.aiV2JointAdapter.project(this.aiV2Mode, list2, result, list);
            scene.session.story.trace().add(result2.traceLine(this.aiV2Encounter.encounterKey));
            return result2.decisions;
        }
        catch (RuntimeException runtimeException) {
            if (!this.aiV2Mode.gameplayCommitEnabled) {
                throw runtimeException;
            }
            scene.session.story.trace().add("UNIFIED-DESIGN AI-V2-C simultaneous 2v2 joint commit encounter=" + this.aiV2Encounter.encounterKey + " selectedV2=none controlsGameplay=false fallback=true reason=planner-exception-" + runtimeException.getClass().getSimpleName());
            return list;
        }
    }

    private BattleAiObservationFactory.Input aiV2Input(int n) {
        ArrayList<BattleAiObservationFactory.OwnedUnit> arrayList = new ArrayList<BattleAiObservationFactory.OwnedUnit>();
        for (int i = 0; i < this.enemyRoster.size(); ++i) {
            arrayList.add(new BattleAiObservationFactory.OwnedUnit(BattleAiActorKey.npcMember(i + 1), i + 1, this.enemyRoster.get(i), i == this.enemyRosterIndices[0] || i == this.enemyRosterIndices[1]));
        }
        List<BattleAiObservationFactory.VisibleUnit> list = Arrays.asList(new BattleAiObservationFactory.VisibleUnit(this.aiV2PlayerActorKey(2), this.slots[2]), new BattleAiObservationFactory.VisibleUnit(this.aiV2PlayerActorKey(3), this.slots[3]));
        return new BattleAiObservationFactory.Input(this.aiV2Encounter, Math.max(1, this.turn), this.aiV2ActorKey(n), arrayList, list, this.aiV2Memory);
    }

    private String aiV2ProductionActionKey(int n, BattleAiDecision battleAiDecision) {
        switch (battleAiDecision.type) {
            case SKILL: {
                int n2 = this.slotOf(battleAiDecision.target);
                return n2 < 0 ? "" : "SKILL:" + VqsvDoubleBattleRuntime.aiV2SkillKey(battleAiDecision.skillId) + ":" + String.valueOf(this.aiV2ActorKey(n2));
            }
            case ITEM: {
                int n3 = this.slotOf(battleAiDecision.target);
                String string = VqsvDoubleBattleRuntime.aiV2ItemKey(battleAiDecision.itemId);
                return n3 < 0 || string.isEmpty() ? "" : "ITEM:" + string + ":" + String.valueOf(this.aiV2ActorKey(n3));
            }
            case SWITCH: {
                return "";
            }
            case NONE: {
                return "";
            }
        }
        throw new IllegalStateException("Unsupported source-v1 2v2 AI decision " + String.valueOf((Object)battleAiDecision.type));
    }

    private BattleAiActorKey aiV2ActorKey(int n) {
        switch (n) {
            case 0: {
                return BattleAiActorKey.npcMember(this.enemyRosterIndices[0] + 1);
            }
            case 1: {
                return BattleAiActorKey.npcMember(this.enemyRosterIndices[1] + 1);
            }
            case 2: {
                return this.aiV2PlayerActorKey(2);
            }
            case 3: {
                return this.aiV2PlayerActorKey(3);
            }
        }
        throw new IllegalArgumentException("Unknown 2v2 formation slot " + n);
    }

    private BattleAiActorKey aiV2PlayerActorKey(int n) {
        int n2;
        int n3 = n - 2;
        if (n3 >= 0 && n3 < this.rosterOwners.length && this.rosterOwners[n3] != null && (n2 = this.playerBattleOwners.indexOf(this.rosterOwners[n3])) >= 0) {
            return BattleAiActorKey.playerMember(n2 + 1);
        }
        return BattleAiActorKey.playerMember(Math.max(1, n3 + 1));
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

    private void applyAuthoredEnemyDeck(BattleUnit battleUnit, int n) {
        if (this.aiV2Encounter == null) {
            return;
        }
        List<BattleAiEncounterCatalog.DeckEntry> list = BattleAiEncounterCatalog.instance().deck(this.aiV2Encounter.encounterKey, n);
        int[] nArray = new int[list.size()];
        for (int i = 0; i < list.size(); ++i) {
            String string = list.get((int)i).skillKey;
            if (string.startsWith("LH-SKILL-")) {
                nArray[i] = Integer.parseInt(string.substring(9));
                continue;
            }
            UnifiedSkillRecord unifiedSkillRecord = UnifiedSkillCatalog.instance().byStableKey(string);
            if (unifiedSkillRecord == null) {
                throw new IllegalStateException("Authored 2v2 deck references inactive Skill " + string);
            }
            nArray[i] = unifiedSkillRecord.runtimeId;
        }
        battleUnit.replaceBattleDeck(nArray);
    }

    private static String aiV2ItemKey(int n) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.BAG, n);
        return unifiedItemRecord == null ? "" : unifiedItemRecord.stableKey;
    }

    private void observeAiV2Item(int n, int n2) {
        if (this.aiV2Memory == null) {
            return;
        }
        String string = VqsvDoubleBattleRuntime.aiV2ItemKey(n2);
        if (!string.isEmpty()) {
            this.aiV2Memory.observeItem(Math.max(1, this.turn), this.aiV2ActorKey(n), string);
        }
    }

    private void rememberAiSkill(BattleUnit battleUnit, int n) {
        int n2 = this.aiLastSkill.getOrDefault(battleUnit, -1);
        int n3 = n2 == n ? this.aiRepeatCount.getOrDefault(battleUnit, 0) + 1 : 1;
        this.aiLastSkill.put(battleUnit, n);
        this.aiRepeatCount.put(battleUnit, n3);
    }

    private int slotOf(BattleUnit battleUnit) {
        if (battleUnit == null) {
            return -1;
        }
        for (int i = 0; i < this.slots.length; ++i) {
            if (this.slots[i] != battleUnit) continue;
            return i;
        }
        return -1;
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

    private int chooseAiTarget(int n, int n2) {
        int[] nArray = this.legalTargets(n, n2);
        return nArray.length == 0 ? -1 : nArray[Math.floorMod(this.turn + n, nArray.length)];
    }

    private int firstUsableSkillIndex(BattleUnit battleUnit) {
        for (int i = 0; i < battleUnit.skillIds.length; ++i) {
            if (!battleUnit.hasSkillPp(i) || !battleUnit.canUseSourceSkillId(battleUnit.skillAt(i))) continue;
            return i;
        }
        return 0;
    }

    private int skillCount(BattleUnit battleUnit) {
        int n;
        for (n = 0; n < battleUnit.skillIds.length && battleUnit.skillAt(n) >= 0; ++n) {
        }
        return n;
    }

    private BattleRenderUnit render(int n) {
        return VqsvBattleRenderAdapter.toRenderUnit(this.slots[n], n >= 2);
    }

    private String name(int n) {
        return this.render((int)n).name;
    }

    private void persistRosterUnits() {
        for (int i = 0; i < this.rosterOwners.length; ++i) {
            if (this.rosterOwners[i] == null) continue;
            this.rosterUnits.put(this.rosterOwners[i], this.slots[2 + i]);
        }
        for (Map.Entry<PetState, BattleUnit> entry : this.rosterUnits.entrySet()) {
            BattlePetStateAdapter.persist(entry.getKey(), entry.getValue());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void processRoundStatuses(VqsvGameRuntime.Scene scene) {
        if (this.statusProcessedTurn == this.turn) {
            return;
        }
        this.statusProcessedTurn = this.turn;
        BattleUnit.setRandomTrace(BATTLE_RANDOM, scene.session.story.trace(), "battle.2v2.status.traits.turn" + this.turn);
        try {
            for (int i = 0; i < this.slots.length; ++i) {
                int n4;
                BattleUnit battleUnit2;
                StatusInstance statusInstance;
                int n5 = i;
                BattleUnit battleUnit3 = this.slots[i];
                if (battleUnit3 == null || !battleUnit3.alive()) continue;
                int n6 = battleUnit3.hp();
                for (int n7 : battleUnit3.activeStatusIds(0)) {
                    if (n7 == 3 || n7 == 13) continue;
                    battleUnit3.tickSourceBuff(n7, -1, n2 -> this.projectBattleHealing(battleUnit3, n5, battleUnit3, n5, n2));
                }
                for (int n7 : battleUnit3.activeStatusIds(1)) {
                    statusInstance = battleUnit3.statusState.get(1, n7);
                    battleUnit2 = statusInstance == null ? null : this.resolveDebuffSource(statusInstance.sourceSide, statusInstance.sourceSlot);
                    n4 = battleUnit2 == null ? 0 : battleUnit2.hp();
                    PetTraitDamageKind petTraitDamageKind = n7 == 3 ? PetTraitDamageKind.DELAYED : PetTraitDamageKind.TURN_DAMAGE;
                    int n8 = battleUnit3.hp();
                    int n9 = battleUnit3.tickSourceDebuff(n7, -1, n2 -> this.traitProjection.beforeDamage(null, -1, battleUnit3, n5, this.turn, this.actionIndex, -1, n2, petTraitDamageKind), this::resolveDebuffSource, (battleUnit, n) -> this.projectBattleHealing((BattleUnit)battleUnit, battleUnit.formationSlot, (BattleUnit)battleUnit, battleUnit.formationSlot, (int)n));
                    if (n9 > 0) {
                        this.traitProjection.afterDamage(battleUnit2, battleUnit2 == null ? -1 : battleUnit2.formationSlot, battleUnit3, n5, this.turn, this.actionIndex, n8, petTraitDamageKind);
                    }
                    if (battleUnit2 != null && battleUnit2.hp() > n4) {
                        this.traitProjection.afterHealing(battleUnit2, battleUnit2.formationSlot, this.turn);
                    }
                    if (battleUnit3.alive()) continue;
                    battleUnit3.clearStatusesOnDeath();
                    this.slotVisible[n5] = false;
                    break;
                }
                for (int n7 : battleUnit3.activeStatusIds(2)) {
                    if (n7 == 3 || n7 == 5) {
                        statusInstance = battleUnit3.statusState.get(2, n7);
                        battleUnit2 = statusInstance == null ? null : this.resolveDebuffSource(statusInstance.sourceSide, statusInstance.sourceSlot);
                        n4 = battleUnit2 == null ? -1 : battleUnit2.formationSlot;
                        int n10 = battleUnit3.hp();
                        RainbowCharmCorrosionMechanics.TickResult tickResult = battleUnit3.tickRainbowCharmCorrosionStatus(n7, this.rainbowCharms == null ? 0 : this.rainbowCharms.corrosionDamageBonus(battleUnit2), n3 -> this.traitProjection.beforeDamage(battleUnit2, n4, battleUnit3, n5, this.turn, this.actionIndex, -1, n3, PetTraitDamageKind.TURN_DAMAGE));
                        if (tickResult.committedDamage > 0) {
                            this.traitProjection.afterDamage(battleUnit2, n4, battleUnit3, n5, this.turn, this.actionIndex, n10, PetTraitDamageKind.TURN_DAMAGE);
                        }
                        if (battleUnit3.alive()) continue;
                        battleUnit3.clearStatusesOnDeath();
                        this.slotVisible[n5] = false;
                        break;
                    }
                    battleUnit3.tickRainbowOwnerStatus(n7);
                }
                this.displayHp[n5] = battleUnit3.hp();
                scene.session.story.trace().add("PORTED LHST-C1 2v2 active-owner status tick turn=" + this.turn + " slot=" + n5 + " hp=" + n6 + "->" + battleUnit3.hp() + " buffs=" + Arrays.toString(battleUnit3.activeStatusIds(0)) + " debuffs=" + Arrays.toString(battleUnit3.activeStatusIds(1)) + " rainbow=" + Arrays.toString(battleUnit3.activeStatusIds(2)));
            }
        }
        finally {
            BattleUnit.clearRandomTrace();
        }
    }

    private void finishBattleStatuses(VqsvGameRuntime.Scene scene) {
        Set set = Collections.newSetFromMap(new IdentityHashMap());
        for (BattleUnit battleUnit : this.slots) {
            if (battleUnit == null || !set.add(battleUnit)) continue;
            battleUnit.clearBuffsAtBattleEnd();
        }
        for (BattleUnit battleUnit : this.rosterUnits.values()) {
            if (battleUnit == null || !set.add(battleUnit)) continue;
            battleUnit.clearBuffsAtBattleEnd();
        }
        BattlePetStateAdapter.finishBattleStatuses(scene.session.pets.roster);
    }

    private BattleUnit resolveDebuffSource(int n, int n2) {
        boolean bl;
        if (n2 < 0 || n2 >= this.slots.length) {
            return null;
        }
        BattleUnit battleUnit = this.slots[n2];
        if (battleUnit == null) {
            return null;
        }
        boolean bl2 = bl = n2 >= 2;
        return battleUnit.ownerSide == n && bl == (n == 0) ? battleUnit : null;
    }

    private int navigationDelta(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.keyLeft && !this.wasLeft || scene.keyUp && !this.wasUp;
        boolean bl2 = scene.keyRight && !this.wasRight || scene.keyDown && !this.wasDown;
        this.updateEdges(scene);
        return bl ? -1 : (bl2 ? 1 : 0);
    }

    private int verticalNavigationDelta(VqsvGameRuntime.Scene scene) {
        boolean bl = scene.keyUp && !this.wasUp;
        boolean bl2 = scene.keyDown && !this.wasDown;
        this.updateEdges(scene);
        return bl ? -1 : (bl2 ? 1 : 0);
    }

    private void updateEdges(VqsvGameRuntime.Scene scene) {
        this.wasLeft = scene.keyLeft;
        this.wasRight = scene.keyRight;
        this.wasUp = scene.keyUp;
        this.wasDown = scene.keyDown;
    }

    private void clearEdges(VqsvGameRuntime.Scene scene) {
        this.wasLeft = scene.keyLeft;
        this.wasRight = scene.keyRight;
        this.wasUp = scene.keyUp;
        this.wasDown = scene.keyDown;
    }

    private boolean consumeConfirm(VqsvGameRuntime.Scene scene) {
        if (!scene.key0) {
            return false;
        }
        scene.key0 = false;
        return true;
    }

    private boolean consumeBack(VqsvGameRuntime.Scene scene) {
        if (!scene.keyBack) {
            return false;
        }
        scene.keyBack = false;
        return true;
    }

    private static void clearClick(VqsvGameRuntime.Scene scene) {
        scene.battleClickX = -1;
        scene.battleClickY = -1;
    }

    private static int commandIndexAt(int n, int n2) {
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

    private static int skillIndexAt(int n, int n2, int n3, int n4) {
        return VqsvBattleSkillUiLayout.skillIndexAt(n, n2, n3, n4);
    }

    private static boolean pointerClickPending(VqsvGameRuntime.Scene scene) {
        return scene.battleClickX >= 0 && scene.battleClickY >= 0;
    }

    private int targetIndexAt(int n, int n2) {
        if (n < 0 || n2 < 0) {
            return -1;
        }
        for (int i = 0; i < this.targetSlots.length; ++i) {
            int n3 = this.targetSlots[i];
            if (n < this.actorX[n3] - 35 || n > this.actorX[n3] + 35 || n2 < this.actorY[n3] - 55 || n2 > this.actorY[n3] + 25) continue;
            return i;
        }
        return -1;
    }

    @Override
    public boolean handleMouseWheel(VqsvGameRuntime.Scene scene, int n) {
        if (n == 0) {
            return false;
        }
        if (this.state == State.PET_SELECT) {
            int n2 = scene.battleMenuIds.length;
            if (n2 > 0) {
                scene.battleMenuIndex = Math.max(0, Math.min(n2 - 1, scene.battleMenuIndex + n));
                this.syncPetMenuScroll(scene);
            }
            return true;
        }
        if (this.state == State.ITEM_LIST || this.state == State.ITEM_TARGET) {
            int n3 = scene.battleMenuIds.length;
            if (n3 > 0) {
                scene.battleMenuIndex = Math.max(0, Math.min(n3 - 1, scene.battleMenuIndex + n));
                if (this.state == State.ITEM_LIST) {
                    this.syncItemMenuCursor(scene);
                } else {
                    this.syncPetMenuScroll(scene);
                }
            }
            return true;
        }
        if (this.state != State.SKILL) {
            return false;
        }
        int n4 = this.skillCount(this.slots[this.commandActorSlot]);
        if (n4 > 0) {
            if (n4 <= 5) {
                this.selectedSkillIndex = Math.max(0, Math.min(n4 - 1, this.selectedSkillIndex + n));
            } else {
                this.skillScroll = Math.max(0, Math.min(n4 - 5, this.skillScroll + n));
                this.selectedSkillIndex = VqsvDoubleBattleRuntime.clampIndexIntoVisible(this.selectedSkillIndex, this.skillScroll, n4, 5);
            }
            this.syncSkillState(scene);
        }
        return true;
    }

    @Override
    public boolean pointerPressedScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
        int[] nArray = this.scrollbarGeometry();
        if (nArray == null || !UiScrollbarMath.trackContains(n, n2, nArray[0], nArray[1], nArray[2], nArray[3])) {
            return false;
        }
        int n3 = UiScrollbarMath.thumbY(nArray[1], nArray[3], nArray[6], nArray[4], nArray[5], this.skillScroll);
        if (UiScrollbarMath.thumbContains(n, n2, nArray[0], nArray[2], n3, nArray[6])) {
            this.scrollbarDragKind = 1;
            this.scrollbarGrabOffset = n2 - n3;
        } else {
            int n4 = UiScrollbarMath.pageScrollWithThumbHeight(n2, this.skillScroll, nArray[1], nArray[3], nArray[6], nArray[4], nArray[5]);
            this.applySkillScrollbar(scene, n4);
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
        int[] nArray = this.scrollbarGeometry();
        if (nArray == null) {
            this.scrollbarDragKind = 0;
            this.scrollbarGrabOffset = 0;
            return false;
        }
        int n3 = UiScrollbarMath.dragScrollWithThumbHeight(n2, this.scrollbarGrabOffset, nArray[1], nArray[3], nArray[6], nArray[4], nArray[5]);
        this.applySkillScrollbar(scene, n3);
        return true;
    }

    @Override
    public void releaseScrollbar(VqsvGameRuntime.Scene scene) {
        this.scrollbarDragKind = 0;
        this.scrollbarGrabOffset = 0;
    }

    private int[] scrollbarGeometry() {
        if (this.state != State.SKILL || this.commandActorSlot < 0 || this.commandActorSlot >= this.slots.length) {
            return null;
        }
        int n = this.skillCount(this.slots[this.commandActorSlot]);
        if (n <= 5) {
            return null;
        }
        int n2 = UiScrollbarMath.thumbHeight(111, n, 5, 8);
        return new int[]{137, 90, 4, 111, n, 5, n2};
    }

    private void applySkillScrollbar(VqsvGameRuntime.Scene scene, int n) {
        int n2 = this.skillCount(this.slots[this.commandActorSlot]);
        this.skillScroll = Math.max(0, Math.min(Math.max(0, n2 - 5), n));
        this.selectedSkillIndex = VqsvDoubleBattleRuntime.clampIndexIntoVisible(this.selectedSkillIndex, this.skillScroll, n2, 5);
        this.syncSkillState(scene);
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

    private /* synthetic */ int lambda$applyActionPostEffects$1(BattleUnit battleUnit, int n, int n2) {
        return this.projectBattleHealing(battleUnit, n, battleUnit, n, n2);
    }

    private /* synthetic */ int lambda$applyActionDamage$0(int n) {
        return this.projectBattleHealing(this.actionActor, this.actionActorSlot, this.actionActor, this.actionActorSlot, n);
    }

    private static final class QueuedAction {
        final int actorSlot;
        final int targetSlot;
        final int skillId;
        final BattleUnit actor;
        final boolean buff12SecondaryHit;
        final boolean groupSecondary;
        final boolean controlSkillResolved;
        final int secondaryPowerPercent;
        final int itemId;
        final boolean playerItem;
        final PetState itemTargetOwner;

        QueuedAction(int n, int n2, int n3, BattleUnit battleUnit) {
            this(n, n2, n3, battleUnit, false, false, 0);
        }

        QueuedAction(int n, int n2, int n3, BattleUnit battleUnit, boolean bl) {
            this(n, n2, n3, battleUnit, bl, false, bl ? 60 : 0);
        }

        QueuedAction(int n, int n2, int n3, BattleUnit battleUnit, boolean bl, boolean bl2) {
            this(n, n2, n3, battleUnit, bl, bl2, bl ? 60 : 0);
        }

        QueuedAction(int n, int n2, int n3, BattleUnit battleUnit, boolean bl, boolean bl2, int n4) {
            this(n, n2, n3, battleUnit, bl, bl2, n4, -1, false, null, false);
        }

        private QueuedAction(int n, int n2, int n3, BattleUnit battleUnit, boolean bl, boolean bl2, int n4, int n5, boolean bl3, PetState petState, boolean bl4) {
            this.actorSlot = n;
            this.targetSlot = n2;
            this.skillId = n3;
            this.actor = battleUnit;
            this.buff12SecondaryHit = bl;
            this.groupSecondary = bl4;
            this.controlSkillResolved = bl2;
            this.secondaryPowerPercent = Math.max(0, n4);
            this.itemId = n5;
            this.playerItem = bl3;
            this.itemTargetOwner = petState;
        }

        static QueuedAction item(int n, int n2, int n3, BattleUnit battleUnit) {
            return new QueuedAction(n, n2, -1, battleUnit, false, false, 0, n3, false, null, false);
        }

        static QueuedAction playerItem(int n, int n2, int n3, BattleUnit battleUnit, PetState petState) {
            return new QueuedAction(n, n2, -1, battleUnit, false, false, 0, n3, true, petState, false);
        }

        static QueuedAction groupSecondary(int n, int n2, int n3, BattleUnit battleUnit, int n4) {
            return new QueuedAction(n, n2, n3, battleUnit, true, true, n4, -1, false, null, true);
        }
    }

    private static enum State {
        ENTRY,
        COMMAND,
        SKILL,
        TARGET,
        ITEM_LIST,
        ITEM_TARGET,
        PET_SELECT,
        REPLACEMENT,
        RESOLVE,
        ACTION,
        RESULT,
        DONE;

    }

    private static enum ReplacementContinuation {
        BEGIN_COMMANDS,
        NEXT_COMMAND,
        RESOLVE;

    }
}

