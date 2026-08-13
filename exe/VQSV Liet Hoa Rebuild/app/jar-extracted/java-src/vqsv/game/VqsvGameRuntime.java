/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.UnifiedSkillLearnsetCatalog;
import vqsv.battle.data.UnifiedSkillProfile;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleItemUseResult;
import vqsv.battle.model.BattleRenderUnit;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.model.PetBattleAdapter;
import vqsv.battle.model.VqsvBattleRenderAdapter;
import vqsv.battle.ui.PetBattleViewAdapter;
import vqsv.battle.ui.PetStateDetailUiState;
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
import vqsv.battle.ui.VqsvBattleTargetRenderState;
import vqsv.battle.ui.VqsvBattleUiMode;
import vqsv.battle.ui.VqsvMsgWarmView;
import vqsv.battle.ui.VqsvOpenBoxView;
import vqsv.data.ItemDefinition;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;
import vqsv.game.Actor;
import vqsv.game.BattleLossWorldService;
import vqsv.game.BattlePetStateAdapter;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.Event;
import vqsv.game.NguyenMocC4RaceRuntime;
import vqsv.game.Op10PlayerTimedAction;
import vqsv.game.PetQualityUpgradeAssets;
import vqsv.game.RecoveryCheckpointService;
import vqsv.game.Scene0IntroScript;
import vqsv.game.Scene1Room0Group0Script;
import vqsv.game.Scene1Room0Group2ElderScript;
import vqsv.game.Scene1Room0Group3PetScript;
import vqsv.game.Scene1Room0Group6ElderBattleScript;
import vqsv.game.Scene1Room1BunnyScript;
import vqsv.game.Scene1Room3EntryScript;
import vqsv.game.Scene2Room1FreeWorld;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.TempSprite;
import vqsv.game.VqsvBranchQuestRuntime;
import vqsv.game.VqsvChoiceUiView;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvMapLoadingRuntime;
import vqsv.game.VqsvPanelRuntime;
import vqsv.game.VqsvPetStateUiLayout;
import vqsv.game.VqsvQuestMarkerRuntime;
import vqsv.game.VqsvRideRuntime;
import vqsv.game.VqsvSceneActors;
import vqsv.game.VqsvSceneLoaders;
import vqsv.game.VqsvSceneView;
import vqsv.game.VqsvSourceEffects;
import vqsv.game.VqsvSourceEvolutionRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.game.VqsvSourceStoryState;
import vqsv.game.VqsvTalkPromptRuntime;
import vqsv.game.VqsvWorldResumeDescriptor;
import vqsv.game.WorldUi;
import vqsv.gameplay.PetBankExpansionService;
import vqsv.gameplay.PetItemService;
import vqsv.gameplay.PetManagementService;
import vqsv.gameplay.PetQualityUpgradeService;
import vqsv.inventory.BagItemState;
import vqsv.inventory.EquipmentState;
import vqsv.pet.PetState;
import vqsv.progression.EvolutionCandidate;
import vqsv.progression.EvolutionProgression;
import vqsv.render.MapRenderer;
import vqsv.render.effect.ScreenEffect;
import vqsv.session.GameSession;
import vqsv.source.PetSourceAdapter;
import vqsv.source.VqsvSourceRandom;
import vqsv.text.VqsvText;
import vqsv.ui.layout.UiScrollbarMath;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.TextBox;
import vqsv.ui.text.UiFont;
import vqsv.world.RegionalShopRespawnPolicy;
import vqsv.world.WorldResumeMode;

final class VqsvGameRuntime {
    static final int W = 240;
    static final int H = 320;
    static final int SCALE = 2;

    private VqsvGameRuntime() {
    }

    static final class Scene {
        private static final int POINTER_CAPTURE_NONE = 0;
        private static final int POINTER_CAPTURE_PANEL = 1;
        private static final int POINTER_CAPTURE_SOURCE_ITEM = 2;
        private static final int SOURCE_EVOLVE_AH_DURATION_TICKS = 10;
        private static final int POINTER_CAPTURE_SOURCE_EQUIPMENT = 3;
        private static final int POINTER_CAPTURE_BATTLE = 4;
        private static final int SOURCE_PET_BANK_PARTY_CAPACITY = 6;
        private static final int SOURCE_PET_BANK_LIST_NONE = 0;
        private static final int SOURCE_PET_BANK_LIST_WITHDRAW = 1;
        private static final int SOURCE_PET_BANK_LIST_RELEASE = 2;
        static final int SOURCE_PET_SETTING_VISIBLE_ROWS = 6;
        static final int SOURCE_SKILL_VISIBLE_ROWS = 4;
        static final int SOURCE_SKILL_STATE_EQUIPPED = 0;
        static final int SOURCE_SKILL_STATE_AVAILABLE = 1;
        static final int SOURCE_SKILL_STATE_LEVEL_LOCKED = 2;
        static final int SOURCE_SKILL_STATE_EVOLUTION_LOCKED = 3;
        static final int SOURCE_SKILL_STATE_ALTERNATE_BRANCH = 4;
        static final int SOURCE_SKILL_RELEARN_BADGE_COST = 1;
        private static final int DIALOGUE_SKIP_FAST_FORWARD_LIMIT = 256;
        static int tenYearsEventIndex = -1;
        static int room1BunnyOp13EventIndex = -1;
        final UiFont font = new UiFont();
        final ScreenEffect effect = new ScreenEffect();
        final VqsvMapLoadingRuntime sourceMapLoading = new VqsvMapLoadingRuntime();
        final Actor[] actors = VqsvSceneActors.makeActors();
        final List<Event> events = Scene.makeEvents();
        final List<TempSprite> tempSprites = new ArrayList<TempSprite>();
        final Actor player = new Actor(-1, 0, 0, 0, 0, 1, 1);
        final WorldUi worldUi = new WorldUi();
        final GameSession<Blocking, VqsvPanelRuntime> session = new GameSession(240, 320, new VqsvPanelRuntime());
        MapRenderer mapRenderer;
        boolean sourceCameraLightAnchorActive;
        int sourceCameraLightAnchorX;
        int sourceCameraLightAnchorY;
        TextBox text;
        ChoiceBox choice;
        boolean dialogueSkipActive;
        Blocking dialogueSkipOwner;
        boolean key0;
        boolean keyUp;
        boolean keyDown;
        boolean keyLeft;
        boolean keyRight;
        boolean keyBack;
        int[] battleEncounter = new int[0];
        boolean battleCanLose = false;
        boolean battleScriptLocksInput = false;
        int battleMode = -1;
        int battleBackgroundMode = -1;
        int battleResultIndex = -1;
        int battleBranchTarget = -1;
        RegionalShopRespawnPolicy.Destination pendingBattleLossRespawn;
        boolean pendingStoryRetryRecovery;
        boolean pendingQuestPetRetryRecovery;
        BufferedImage battleBackgroundSnapshot;
        VqsvBattleRenderState battleRenderState = VqsvBattleRenderState.EMPTY;
        String battleEnemyName = "";
        String battlePlayerName = "";
        String battleLog = "";
        int battleLevelUpTicks = 0;
        String battleMenuTitle = "";
        String battleMenuSubtitle = "";
        String battleMenuAction = "";
        String[] battleMenuNames = new String[0];
        String[] battleMenuValues = new String[0];
        String[] battleMenuDescriptions = new String[0];
        int[] battleMenuIds = new int[0];
        int[] battleMenuIconIds = new int[0];
        int battleMenuIndex = 0;
        int battleMenuScroll = 0;
        VqsvChoiceUiView battleChoiceUi = VqsvChoiceUiView.EMPTY;
        int battleShopConfirmItemId = -1;
        int battleShopConfirmQuantity = 1;
        int battleShopConfirmTotal = 0;
        int battleShopConfirmCurrency = 0;
        VqsvBattleShopConfirmRenderState battleShopConfirmRenderState = VqsvBattleShopConfirmRenderState.EMPTY;
        VqsvBattlePetStateView[] battlePetStateRows = VqsvBattlePetStateView.EMPTY_ARRAY;
        final PetStateDetailUiState battlePetStateDetailUi = new PetStateDetailUiState();
        String[] battleSkillNames = new String[0];
        String[] battleSkillPpLabels = new String[0];
        int[] battleSkillIds = new int[0];
        int battleSkillIndex = 0;
        int battleSkillScroll = 0;
        String battleSkillDescription = "";
        VqsvBattleSkillRenderState battleSkillRenderState = VqsvBattleSkillRenderState.EMPTY;
        VqsvBattleTargetRenderState battleTargetRenderState = VqsvBattleTargetRenderState.EMPTY;
        String[] battleTargetNames = new String[0];
        int[] battleTargetSlots = new int[0];
        int battleTargetIndex = 0;
        int battleTargetCount = 0;
        boolean battleTargetPlayerSide = false;
        int battleP7Phase = 0;
        int battleP7Ticks = 0;
        int battleP7EffectAnimState = -1;
        int battleP7EffectAnimCursor = 0;
        boolean battleP7EffectOnPlayerSide = false;
        boolean battleP7AttackerPlayerSide = false;
        boolean battleP7TargetPlayerSide = false;
        boolean battleP7DamagePlayerSide = false;
        boolean battleP7DamageVisible = false;
        String battleP7DamageText = "";
        boolean battleP7DamageCritical = false;
        String battleP7DebuffText = "";
        String battleP7MissText = "";
        boolean battleP7PostEffectVisible = false;
        boolean battleP7PostEffectPlayerSide = false;
        String battleP7PostEffectText = "";
        boolean battleP7SpecialVisible = false;
        boolean battleP7SpecialOnPlayerSide = false;
        boolean battleP7BaseHiddenPlayerSide = false;
        boolean battleP7BaseHiddenEnemySide = false;
        int battleP7BaseStatePlayerSide = 0;
        int battleP7BaseStateEnemySide = 0;
        int battleP7BaseCursorPlayerSide = -1;
        int battleP7BaseCursorEnemySide = -1;
        int battleP7PlayerOffsetX = 0;
        int battleP7PlayerOffsetY = 0;
        int battleP7EnemyOffsetX = 0;
        int battleP7EnemyOffsetY = 0;
        boolean battleP7DeathEffectVisible = false;
        boolean battleP7DeathEffectPlayerSide = false;
        int battleP7DeathEffectSpriteId = -1;
        int battleP7DeathEffectTick = 0;
        int battleP7DeathEffectDuration = 0;
        boolean battleGroundMarkersVisible = false;
        boolean battleActiveMarkerVisible = false;
        boolean battleActiveMarkerPlayerSide = false;
        int battleEnemyMarkerX = 144;
        int battleEnemyMarkerY = 85;
        int battlePlayerMarkerX = 36;
        int battlePlayerMarkerY = 206;
        boolean battleLVisible = false;
        boolean battleLPlayerSide = false;
        boolean battleLDrawAfter = false;
        int battleLType = -1;
        int battleLSpriteId = -1;
        int battleLFrame = 0;
        int battleLDirection = 0;
        short[] battleLRow = new short[0];
        boolean battleP7ActorEffectVisible = false;
        boolean battleP7ActorEffectOnPlayerSide = false;
        int battleP7ActorEffectSourceId = -1;
        int battleP7ActorEffectSpriteId = -1;
        int battleP7ActorEffectState = 0;
        int battleP7ActorEffectCursor = 0;
        int battleAnimationTick = 0;
        int battleP7SpecialType = -1;
        int battleP7SpecialAlpha = 0;
        int battleP7SpecialRed = 0;
        int battleP7SpecialGreen = 0;
        int battleP7SpecialBlue = 0;
        int battleP7SpecialDuration = 0;
        int battleP7SpecialInterval = 1;
        int battleP7SpecialTextureId = -1;
        int battleP7SpecialBlendMode = 0;
        int battleP7SpecialScrollMode = 0;
        short[] battleP7SpecialRow = new short[0];
        RainbowSkillAnimationView battleRainbowSkillAnimation = RainbowSkillAnimationView.EMPTY;
        boolean battleActiveQueueVisible = false;
        boolean battleActiveQueuePlayerSide = false;
        int battleActiveQueueBank = -1;
        int battleActiveQueueEffectId = -1;
        int battleActiveQueueBuffId = -1;
        int battleActiveQueueSegment = -1;
        int battleActiveQueueTicks = 0;
        int battlePlayerStatusCount = 0;
        int[] battlePlayerStatusIconCells = new int[6];
        int[] battlePlayerStatusDurationCells = new int[]{145, 145, 145, 145, 145, 145};
        int battleEnemyStatusCount = 0;
        int[] battleEnemyStatusIconCells = new int[6];
        int[] battleEnemyStatusDurationCells = new int[]{145, 145, 145, 145, 145, 145};
        String battleWarningTitle = "";
        String battleWarningPrompt = "";
        VqsvMsgWarmView battleMsgWarm = VqsvMsgWarmView.EMPTY;
        VqsvBattleNoticeRenderState battleNoticeRenderState = VqsvBattleNoticeRenderState.EMPTY;
        VqsvOpenBoxView battleOpenBox = VqsvOpenBoxView.EMPTY;
        VqsvBattleCatchRenderState battleCatchRenderState = VqsvBattleCatchRenderState.EMPTY;
        int battleCatchSpriteId = -1;
        int battleCatchPhase = -1;
        int battleCatchTicks = 0;
        int battleCatchAnimCursor = 0;
        int battleCatchItemId = -1;
        int battleCatchChance = 0;
        int battleCatchRoll = -1;
        boolean battleCatchCaught = false;
        boolean battleCatchVisible = false;
        boolean battleCatchEffectVisible = false;
        int battleCatchEffectDx = 0;
        int battleCatchEffectDy = 0;
        int battleCatchEffectScale10 = 10;
        boolean battleEnemyHiddenByCatch = false;
        int battleEnemyLevel;
        int battlePlayerLevel;
        int battleEnemyVisualId;
        int battlePlayerVisualId;
        int battleEnemyElement;
        int battlePlayerElement;
        boolean battleEnemyOwnedSpecies = false;
        int battleEnemyPowerPercent = 100;
        int battlePlayerPowerPercent = 100;
        boolean battleNpcEnemyEntryVisible = false;
        int battleNpcEnemyEntryTick = 0;
        int battleNpcEnemyEntryStep = -1;
        int battleNpcEnemyEntryFrame = -1;
        int battleNpcEnemyPlayerCount = 0;
        int battleNpcEnemyEnemyCount = 0;
        int battleNpcEnemyPlayerVisualId = -1;
        int battleNpcEnemyEnemyVisualId = -1;
        VqsvBattleNpcEnemyEntryRenderState battleNpcEnemyEntryRenderState = VqsvBattleNpcEnemyEntryRenderState.EMPTY;
        int battleEnemyMaxHp;
        int battleEnemyHp;
        int battlePlayerMaxHp;
        int battlePlayerHp;
        int battleTurn;
        int battleCommandIndex = 0;
        VqsvBattleCommandRenderState battleCommandRenderState = VqsvBattleCommandRenderState.EMPTY;
        int battleClickX = -1;
        int battleClickY = -1;
        int battleHoverX = -1;
        int battleHoverY = -1;
        int battleShopBuyBadges = 0;
        int battleShopBuyMoney = 0;
        private int pointerCapture;
        private BattleRuntimeAdapter activeBattleInputOwner;
        private int sourceScrollbarGrabOffset;
        private boolean worldActorPointerActivation;
        private int worldActorPointerX = -1;
        private int worldActorPointerY = -1;
        int battlePlayerEnergy;
        int battlePlayerMaxEnergy = 1;
        boolean battleCaptureTutorial;
        int battleTutorialU = -1;
        int battleTutorialV = 0;
        VqsvBattleLevelUpView battleLevelUpView = VqsvBattleLevelUpView.EMPTY;
        boolean sourcePremiumUiPercent;
        int sourceLeafRideActor = -1;
        int sourceLeafRideDirection = -1;
        int sourceLeafRidePhase;
        int sourceLeafRideTicks;
        int[] sourceTreePromptActors = new int[0];
        int[] sourceTreeCutActors = new int[0];
        boolean sourceTreeCutActive;
        final PetManagementService petManagement = new PetManagementService();
        final PetItemService petItems = new PetItemService();
        final PetQualityUpgradeService petQualityUpgrade = new PetQualityUpgradeService();
        final VqsvSourceRandom qualityUpgradeRandom = VqsvSourceRandom.lazySourceSeeded();
        final VqsvBranchQuestRuntime sourceBranchQuests;
        boolean panelTitleResetRequested;
        boolean savePromptVisible;
        String savePromptMessage;
        String savePromptStatus;
        int savePromptSelected;
        int savePromptClickX;
        int savePromptClickY;
        boolean worldPetstateVisible;
        int sourceConveniencePetstateRow;
        int sourceConveniencePetstateWarningRow;
        boolean sourcePetBankDepositMode;
        int sourcePetBankListMode;
        int sourcePetBankDepositMessageMode;
        boolean sourcePetBankReleaseConfirmMode;
        boolean sourcePetSettingVisible;
        int sourcePetSettingIndex;
        int sourcePetSettingCount;
        int sourcePetSettingScroll;
        boolean sourceSkillVisible;
        int sourceSkillIndex;
        int sourceSkillScroll;
        int sourceSkillCount;
        int sourceSkillBrowseTab;
        boolean sourceSkillLearnMode;
        boolean sourceSkillLearnReturnPortableShop;
        boolean sourceSkillLearnReturnPetstate;
        boolean sourceSkillLearnReturnBrowse;
        boolean sourceSkillRelearnMode;
        boolean sourceSkillRelearnNotice;
        int sourceSkillRelearnBrowseIndex;
        boolean sourceSkillLearnConfirm;
        boolean sourceSkillLearnDeclineConfirm;
        boolean sourceSkillLearnReplaceMode;
        boolean sourceSkillLearnReplaceConfirm;
        int sourceSkillLearnQueueIndex;
        int[] sourceSkillLearnPetIndices;
        int[] sourceSkillLearnQueueSkillIds;
        int[] sourceSkillLearnIds;
        int[] sourceSkillLearnCandidateIds;
        int sourceSkillLearnSelectedId;
        boolean sourceItemChoiceVisible;
        int sourceItemChoiceIndex;
        int sourceItemChoiceScroll;
        int sourceItemChoiceMessageMode;
        boolean sourceEquipmentChoiceVisible;
        int sourceEquipmentChoiceIndex;
        int sourceEquipmentChoiceScroll;
        int sourceEquipmentChoiceMessageMode;
        boolean sourceReleaseConfirmVisible;
        String sourceReleaseConfirmMessage;
        String sourceReleaseConfirmAction;
        int sourceReleaseWarningMode;
        int sourcePetSettingActiveWarningMode;
        boolean sourceEvolveVisible;
        boolean qualityUpgradeVisible;
        boolean qualityUpgradePickerVisible;
        PetState qualityUpgradeMain;
        final PetQualityUpgradeService.PetReference[] qualityUpgradeFodders;
        final List<PetQualityUpgradeService.PetReference> qualityUpgradeCandidates;
        int qualityUpgradeFocus;
        int qualityUpgradePickerIndex;
        int qualityUpgradePickerScroll;
        int qualityUpgradePhase;
        int qualityUpgradeTicks;
        int qualityUpgradeRateBasisPoints;
        String qualityUpgradeStatus;
        PetQualityUpgradeService.AttemptResult qualityUpgradeResult;
        int panelBagState17ItemId;
        int panelBagState17MessageMode;
        int panelBagSpecialUseId;
        int panelBagSpecialUseMessageMode;
        boolean bufferedSourceTextConfirm;
        int sourceEvolvePetIndex;
        EvolutionCandidate sourceEvolveNotice;
        EvolutionCandidate.Kind sourceEvolvePreferredKind;
        int[] sourceEvolveOldStats;
        int[] sourceEvolveNewStats;
        int sourceEvolveOldVisualId;
        int sourceEvolveNewVisualId;
        int sourceEvolvePhase;
        int sourceEvolveEffectTicks;
        boolean sourceEvolveSucceeded;
        boolean rideShortcutPendingAfterMapLoad;
        int rideShortcutPostLoadDelay;

        Scene() {
            this.sourceBranchQuests = new VqsvBranchQuestRuntime(this.session.story.branchTasks, this.session.story.questMarkers);
            this.session.inventory.bagItems.putAll(VqsvSourceOps.initialSourceBagItems());
            this.session.inventory.specialRewards.putAll(VqsvSourceOps.initialSourceSpecialRewards());
            this.session.inventory.equipmentItems.addAll(VqsvSourceOps.initialSourceEquipmentItems());
            this.session.inventory.materialItems.addAll(VqsvSourceOps.initialSourceMaterialItems());
            this.panelTitleResetRequested = false;
            this.savePromptVisible = false;
            this.savePromptMessage = "";
            this.savePromptStatus = "";
            this.savePromptSelected = 0;
            this.savePromptClickX = -1;
            this.savePromptClickY = -1;
            this.worldPetstateVisible = false;
            this.sourceConveniencePetstateRow = -1;
            this.sourceConveniencePetstateWarningRow = -1;
            this.sourcePetBankDepositMode = false;
            this.sourcePetBankListMode = 0;
            this.sourcePetBankDepositMessageMode = 0;
            this.sourcePetBankReleaseConfirmMode = false;
            this.sourcePetSettingVisible = false;
            this.sourcePetSettingIndex = 0;
            this.sourcePetSettingCount = 6;
            this.sourcePetSettingScroll = 0;
            this.sourceSkillVisible = false;
            this.sourceSkillIndex = 0;
            this.sourceSkillScroll = 0;
            this.sourceSkillCount = 5;
            this.sourceSkillBrowseTab = 0;
            this.sourceSkillLearnMode = false;
            this.sourceSkillLearnReturnPortableShop = false;
            this.sourceSkillLearnReturnPetstate = false;
            this.sourceSkillLearnReturnBrowse = false;
            this.sourceSkillRelearnMode = false;
            this.sourceSkillRelearnNotice = false;
            this.sourceSkillRelearnBrowseIndex = 0;
            this.sourceSkillLearnConfirm = false;
            this.sourceSkillLearnDeclineConfirm = false;
            this.sourceSkillLearnReplaceMode = false;
            this.sourceSkillLearnReplaceConfirm = false;
            this.sourceSkillLearnQueueIndex = -1;
            this.sourceSkillLearnPetIndices = new int[0];
            this.sourceSkillLearnQueueSkillIds = new int[0];
            this.sourceSkillLearnIds = new int[0];
            this.sourceSkillLearnCandidateIds = new int[0];
            this.sourceSkillLearnSelectedId = -1;
            this.sourceItemChoiceVisible = false;
            this.sourceItemChoiceIndex = 0;
            this.sourceItemChoiceScroll = 0;
            this.sourceItemChoiceMessageMode = 0;
            this.sourceEquipmentChoiceVisible = false;
            this.sourceEquipmentChoiceIndex = 0;
            this.sourceEquipmentChoiceScroll = 0;
            this.sourceEquipmentChoiceMessageMode = 0;
            this.sourceReleaseConfirmVisible = false;
            this.sourceReleaseConfirmMessage = "";
            this.sourceReleaseConfirmAction = "";
            this.sourceReleaseWarningMode = 0;
            this.sourcePetSettingActiveWarningMode = 0;
            this.sourceEvolveVisible = false;
            this.qualityUpgradeVisible = false;
            this.qualityUpgradePickerVisible = false;
            this.qualityUpgradeFodders = new PetQualityUpgradeService.PetReference[2];
            this.qualityUpgradeCandidates = new ArrayList<PetQualityUpgradeService.PetReference>();
            this.qualityUpgradeFocus = 0;
            this.qualityUpgradePickerIndex = 0;
            this.qualityUpgradePickerScroll = 0;
            this.qualityUpgradePhase = 0;
            this.qualityUpgradeTicks = 0;
            this.qualityUpgradeRateBasisPoints = 0;
            this.qualityUpgradeStatus = "";
            this.panelBagState17ItemId = -1;
            this.panelBagState17MessageMode = 0;
            this.panelBagSpecialUseId = -1;
            this.panelBagSpecialUseMessageMode = 0;
            this.bufferedSourceTextConfirm = false;
            this.sourceEvolvePetIndex = -1;
            this.sourceEvolveOldStats = new int[]{0, 0, 0, 0};
            this.sourceEvolveNewStats = new int[]{0, 0, 0, 0};
            this.sourceEvolveOldVisualId = -1;
            this.sourceEvolveNewVisualId = -1;
            this.sourceEvolvePhase = 0;
            this.sourceEvolveEffectTicks = 0;
            this.sourceEvolveSucceeded = false;
            this.rideShortcutPendingAfterMapLoad = false;
            this.rideShortcutPostLoadDelay = 0;
        }

        void press0() {
            this.key0 = true;
            if (this.text != null && this.text.acceptsBufferedConfirm() && !this.text.readyForKey) {
                this.bufferedSourceTextConfirm = true;
            }
        }

        void pressRideShortcut() {
            if (this.session.progression.ride.activeIndex >= 0) {
                this.rideShortcutPendingAfterMapLoad = false;
                this.rideShortcutPostLoadDelay = 0;
                this.dispatchRideShortcut("key9-hard-dismount");
                return;
            }
            if (this.sourceMapLoading.active()) {
                this.rideShortcutPendingAfterMapLoad = true;
                this.rideShortcutPostLoadDelay = 1;
                this.session.story.trace().add("PC_QOL key9 queued during source map loading scene=[" + this.session.world.currentSceneId + "," + this.session.world.currentRoomIndex + "]");
                return;
            }
            boolean bl = this.dispatchRideShortcut("key9-shortcut");
            this.rideShortcutPendingAfterMapLoad = !bl;
            int n = this.rideShortcutPostLoadDelay = bl ? 0 : 1;
            if (!bl) {
                this.session.story.trace().add("PC_QOL key9 ride UI request queued behind transient lock scene=[" + this.session.world.currentSceneId + "," + this.session.world.currentRoomIndex + "]");
            }
        }

        private boolean dispatchRideShortcut(String string) {
            if (this.session.progression.ride.activeIndex >= 0) {
                VqsvRideRuntime.dismount(this, string);
                return true;
            }
            if (((VqsvPanelRuntime)this.session.runtime.ui).visible) {
                return "RIDE".equals(((VqsvPanelRuntime)this.session.runtime.ui).modeName());
            }
            if (!this.canOpenSourcePanel()) {
                return false;
            }
            ((VqsvPanelRuntime)this.session.runtime.ui).openRideFromWorld(this);
            return true;
        }

        boolean consumeConfirm() {
            if (this.bufferedSourceTextConfirm) {
                if (this.text != null && this.text.acceptsBufferedConfirm() && this.text.readyForKey) {
                    this.bufferedSourceTextConfirm = false;
                    this.key0 = false;
                    return true;
                }
                if (this.text == null || !this.text.acceptsBufferedConfirm()) {
                    this.bufferedSourceTextConfirm = false;
                }
            }
            if (!this.key0) {
                return false;
            }
            this.key0 = false;
            return true;
        }

        boolean actorActivationRequested(int n) {
            if (!this.key0 && !this.worldActorPointerActivation) {
                return false;
            }
            if (this.worldActorPointerActivation && !VqsvFreeWorldRuntime.worldPointerHitsActor(this, n, this.worldActorPointerX, this.worldActorPointerY)) {
                return false;
            }
            return this.playerInteractsActorSourceMask(n);
        }

        boolean sourceObstacleActivationRequested(int n) {
            if (!this.key0 && !this.worldActorPointerActivation) {
                return false;
            }
            if (this.worldActorPointerActivation) {
                boolean bl;
                Actor actor = n >= 0 && n < this.actors.length ? this.actors[n] : null;
                boolean bl2 = bl = actor != null && actor.sourceObstacleMarker != null && this.worldActorPointerX >= actor.x - 12 && this.worldActorPointerX < actor.x + 12 && this.worldActorPointerY >= actor.y - 42 && this.worldActorPointerY < actor.y - 18;
                if (!bl && !VqsvFreeWorldRuntime.worldPointerHitsActor(this, n, this.worldActorPointerX, this.worldActorPointerY)) {
                    return false;
                }
            }
            return this.playerInteractsActorSourceMask(n);
        }

        boolean chestActivationRequested(int n) {
            if (!this.key0 && !this.worldActorPointerActivation) {
                return false;
            }
            if (this.worldActorPointerActivation && !VqsvFreeWorldRuntime.worldPointerHitsActor(this, n, this.worldActorPointerX, this.worldActorPointerY)) {
                return false;
            }
            return VqsvFreeWorldRuntime.playerInteractsSourceChestMask(this, n);
        }

        void consumeActorActivation() {
            this.key0 = false;
            this.clearWorldActorPointerActivation();
        }

        void clearWorldActorPointerActivation() {
            this.worldActorPointerActivation = false;
            this.worldActorPointerX = -1;
            this.worldActorPointerY = -1;
        }

        private void armWorldActorPointerActivation(int n, int n2) {
            this.worldActorPointerActivation = true;
            this.worldActorPointerX = n + this.session.world.cameraX;
            this.worldActorPointerY = n2 + this.session.world.cameraY;
        }

        void click(int n, int n2) {
            int n3 = n / 2;
            int n4 = n2 / 2;
            this.clickGame(n3, n4);
        }

        void pointerPressedGame(int n, int n2) {
            if (this.sourceMapLoading.active()) {
                return;
            }
            if (this.pointerCapture != 0) {
                this.pointerReleasedGame(n, n2);
            }
            if (this.session.runtime.battleOverlayTicks > 0) {
                BattleRuntimeAdapter battleRuntimeAdapter = this.battleInputOwner();
                if (battleRuntimeAdapter != null && battleRuntimeAdapter.pointerPressedScrollbar(this, n, n2)) {
                    if (battleRuntimeAdapter.scrollbarDragging()) {
                        this.pointerCapture = 4;
                    }
                    return;
                }
                this.clickGame(n, n2);
                return;
            }
            if (((VqsvPanelRuntime)this.session.runtime.ui).visible) {
                if (((VqsvPanelRuntime)this.session.runtime.ui).pointerPressedScrollbar(this, n, n2)) {
                    if (((VqsvPanelRuntime)this.session.runtime.ui).scrollbarDragging()) {
                        this.pointerCapture = 1;
                    }
                    return;
                }
                this.clickGame(n, n2);
                return;
            }
            if (this.sourceItemChoiceVisible) {
                if (this.sourceItemChoiceMessageMode == 0 && this.pointerPressedSourceChoiceScrollbar(true, n, n2)) {
                    return;
                }
                this.clickGame(n, n2);
                return;
            }
            if (this.sourceEquipmentChoiceVisible) {
                if (this.sourceEquipmentChoiceMessageMode == 0 && this.pointerPressedSourceChoiceScrollbar(false, n, n2)) {
                    return;
                }
                this.clickGame(n, n2);
                return;
            }
            this.clickGame(n, n2);
        }

        void pointerMovedGame(int n, int n2) {
            if (this.sourceMapLoading.active()) {
                return;
            }
            if (this.pointerCapture == 1) {
                if (!((VqsvPanelRuntime)this.session.runtime.ui).dragScrollbar(this, n, n2)) {
                    this.pointerCapture = 0;
                }
                return;
            }
            if (this.pointerCapture == 4) {
                BattleRuntimeAdapter battleRuntimeAdapter = this.battleInputOwner();
                if (battleRuntimeAdapter == null || !battleRuntimeAdapter.dragScrollbar(this, n, n2)) {
                    this.pointerCapture = 0;
                }
                return;
            }
            if (this.pointerCapture == 2 || this.pointerCapture == 3) {
                this.dragSourceChoiceScrollbar(n2);
                return;
            }
            this.hoverGame(n, n2);
        }

        void pointerReleasedGame(int n, int n2) {
            if (this.sourceMapLoading.active()) {
                this.pointerCapture = 0;
                this.sourceScrollbarGrabOffset = 0;
                return;
            }
            if (this.pointerCapture == 1) {
                ((VqsvPanelRuntime)this.session.runtime.ui).releaseScrollbar(this);
            } else if (this.pointerCapture == 4) {
                BattleRuntimeAdapter battleRuntimeAdapter = this.battleInputOwner();
                if (battleRuntimeAdapter != null) {
                    battleRuntimeAdapter.releaseScrollbar(this);
                }
            } else if (this.pointerCapture == 2 || this.pointerCapture == 3) {
                this.session.story.trace().add("PC_QOL source choice scrollbar drag end type=" + (this.pointerCapture == 2 ? "item" : "equipment"));
            }
            this.pointerCapture = 0;
            this.sourceScrollbarGrabOffset = 0;
        }

        boolean pointerCaptureActive() {
            return this.pointerCapture != 0;
        }

        void clickGame(int n, int n2) {
            int n3;
            if (this.sourceMapLoading.active()) {
                return;
            }
            if (this.text != null) {
                if (this.text.skipClickHit(n, n2)) {
                    this.text.prepareDialogueSkip();
                    this.dialogueSkipActive = true;
                    this.dialogueSkipOwner = (Blocking)this.session.runtime.activity;
                    this.key0 = true;
                    this.session.story.trace().add("PC_QOL dialogue skip requested");
                    return;
                }
                if (this.text.confirmClickHit(n, n2)) {
                    this.key0 = true;
                    if (this.text.acceptsBufferedConfirm() && !this.text.readyForKey) {
                        this.bufferedSourceTextConfirm = true;
                    }
                }
                return;
            }
            if (this.session.runtime.battleOverlayTicks > 0) {
                this.battleClickX = n;
                this.battleClickY = n2;
                this.key0 = true;
                return;
            }
            if (((VqsvPanelRuntime)this.session.runtime.ui).visible) {
                ((VqsvPanelRuntime)this.session.runtime.ui).click(this, n, n2);
                return;
            }
            if (this.savePromptVisible) {
                this.savePromptClickX = n;
                this.savePromptClickY = n2;
                this.key0 = true;
                return;
            }
            if (this.qualityUpgradeVisible) {
                this.clickQualityUpgrade(n, n2);
                return;
            }
            if (this.sourceEvolveVisible) {
                if (Scene.sourceRightSoftkeyHit(n, n2)) {
                    this.keyBack = true;
                } else if (Scene.sourceLeftSoftkeyHit(n, n2)) {
                    this.key0 = true;
                }
                return;
            }
            if (this.sourceSkillVisible) {
                if (Scene.sourceRightSoftkeyHit(n, n2)) {
                    this.keyBack = true;
                } else {
                    int n4;
                    int n5 = n4 = this.sourceSkillLearnMode ? -1 : this.sourceSkillTabAt(n, n2);
                    if (n4 >= 0) {
                        this.switchSourceSkillBrowseTab(n4, "mouse tab");
                        return;
                    }
                    int n6 = this.sourceSkillIndexAt(n, n2);
                    if (n6 >= 0) {
                        boolean bl = n6 == this.sourceSkillIndex && (this.sourceSkillLearnMode || this.sourceSkillCanRelearnAt(n6));
                        this.sourceSkillIndex = n6;
                        if (bl) {
                            this.key0 = true;
                        }
                    } else if (Scene.sourceLeftSoftkeyHit(n, n2)) {
                        if (this.sourceSkillLearnMode || this.sourceSkillCanRelearnAt(this.sourceSkillIndex)) {
                            this.key0 = true;
                        } else {
                            this.switchSourceSkillBrowseTab(this.sourceSkillBrowseTab == 0 ? 1 : 0, "left softkey");
                        }
                    }
                }
                return;
            }
            if (this.sourceItemChoiceVisible) {
                if (Scene.sourceRightSoftkeyHit(n, n2)) {
                    this.keyBack = true;
                } else {
                    int n7 = this.sourceChoiceIndexAt(n, n2, this.sourceItemChoiceScroll, this.sourceItemChoiceSize());
                    if (n7 >= 0) {
                        this.sourceItemChoiceIndex = n7;
                        this.key0 = true;
                    } else if (Scene.sourceLeftSoftkeyHit(n, n2)) {
                        this.key0 = true;
                    }
                }
                return;
            }
            if (this.sourceEquipmentChoiceVisible) {
                if (Scene.sourceRightSoftkeyHit(n, n2)) {
                    this.keyBack = true;
                } else {
                    int n8 = this.sourceChoiceIndexAt(n, n2, this.sourceEquipmentChoiceScroll, this.sourceEquipmentChoiceSize());
                    if (n8 >= 0) {
                        this.sourceEquipmentChoiceIndex = n8;
                        this.key0 = true;
                    } else if (Scene.sourceLeftSoftkeyHit(n, n2)) {
                        this.key0 = true;
                    }
                }
                return;
            }
            if (this.sourceReleaseConfirmVisible) {
                if (Scene.sourceRightSoftkeyHit(n, n2)) {
                    this.keyBack = true;
                } else if (Scene.sourceLeftSoftkeyHit(n, n2)) {
                    this.key0 = true;
                }
                return;
            }
            if (this.sourcePetSettingVisible) {
                this.clickSourcePetSetting(n, n2);
                return;
            }
            if (this.worldPetstateVisible) {
                this.clickWorldPetstate(n, n2);
                return;
            }
            if (this.worldUi.visible && this.session.world.useMap && (n3 = this.worldUi.buttonAt(n, n2)) != 0) {
                if (n3 == 7) {
                    this.worldUi.toggleShortcutMenu();
                    this.session.story.trace().add("PC_QOL world.ui shortcut menu " + (this.worldUi.shortcutMenuExpanded() ? "expanded" : "collapsed"));
                    return;
                }
                if (n3 == 5) {
                    this.pressRideShortcut();
                    return;
                }
                if (this.canOpenSourcePanel()) {
                    if (n3 == 1) {
                        ((VqsvPanelRuntime)this.session.runtime.ui).openGameSystemFromWorld(this);
                        return;
                    }
                    if (n3 == 3) {
                        this.toggleSpeedX2("world.ui speed checkbox");
                        return;
                    }
                    if (n3 == 4) {
                        ((VqsvPanelRuntime)this.session.runtime.ui).openTaskFromWorld(this);
                        return;
                    }
                    if (n3 == 6) {
                        this.session.story.trace().add("SOURCE world.ui map animation button pressed scene=[" + this.session.world.currentSceneId + "," + this.session.world.currentRoomIndex + "]");
                        return;
                    }
                    if (n3 == 2) {
                        ((VqsvPanelRuntime)this.session.runtime.ui).open(this);
                        this.session.story.trace().add("PORTED/PARTIAL world.ui right softkey source game.k P=0 key=262144 -> P=6 game.h.k gamemenu.ui open");
                        return;
                    }
                }
                this.session.story.trace().add("PARTIAL world.ui softkey click blocked button=" + n3);
                return;
            }
            if (this.choice != null && this.choice.click(n, n2)) {
                this.key0 = true;
                return;
            }
            if (this.session.world.useMap && this.worldUi.visible) {
                this.armWorldActorPointerActivation(n, n2);
            }
        }

        void hover(int n, int n2) {
            int n3 = n / 2;
            int n4 = n2 / 2;
            this.hoverGame(n3, n4);
        }

        void hoverGame(int n, int n2) {
            if (this.sourceMapLoading.active()) {
                return;
            }
            if (this.session.runtime.battleOverlayTicks > 0) {
                this.battleHoverX = n;
                this.battleHoverY = n2;
                return;
            }
            if (((VqsvPanelRuntime)this.session.runtime.ui).visible) {
                ((VqsvPanelRuntime)this.session.runtime.ui).hover(this, n, n2);
                return;
            }
            if (this.qualityUpgradeVisible) {
                this.hoverQualityUpgrade(n, n2);
                return;
            }
            if (this.sourceSkillVisible) {
                this.hoverSourceSkill(n, n2);
                return;
            }
            if (this.sourceItemChoiceVisible) {
                this.hoverSourceItemChoice(n, n2);
                return;
            }
            if (this.sourceEquipmentChoiceVisible) {
                this.hoverSourceEquipmentChoice(n, n2);
                return;
            }
            if (this.sourcePetSettingVisible) {
                this.hoverSourcePetSetting(n, n2);
                return;
            }
            if (this.worldPetstateVisible) {
                this.hoverWorldPetstate(n, n2);
            }
        }

        void mouseWheel(int n) {
            if (this.sourceMapLoading.active()) {
                return;
            }
            if (n == 0) {
                return;
            }
            int n2 = Math.max(-5, Math.min(5, n));
            if (this.routeBattleMouseWheel(n2)) {
                return;
            }
            if (((VqsvPanelRuntime)this.session.runtime.ui).visible) {
                ((VqsvPanelRuntime)this.session.runtime.ui).mouseWheel(this, n2);
                return;
            }
            if (this.sourcePetSettingVisible) {
                this.mouseWheelSourcePetSetting(n2);
                return;
            }
            if (this.sourceSkillVisible) {
                this.mouseWheelSourceSkill(n2);
                return;
            }
            if (this.sourceItemChoiceVisible) {
                this.mouseWheelSourceItemChoice(n2);
                return;
            }
            if (this.sourceEquipmentChoiceVisible) {
                this.mouseWheelSourceEquipmentChoice(n2);
                return;
            }
            if (this.worldPetstateVisible) {
                this.mouseWheelWorldPetstate(n2);
            }
        }

        private boolean pointerPressedSourceChoiceScrollbar(boolean bl, int n, int n2) {
            int[] nArray = this.sourceChoiceScrollbarGeometry(bl);
            if (nArray == null || nArray[4] <= nArray[5] || !UiScrollbarMath.trackContains(n, n2, nArray[0], nArray[1], nArray[2], nArray[3])) {
                return false;
            }
            int n3 = nArray[6];
            int n4 = bl ? this.sourceItemChoiceScroll : this.sourceEquipmentChoiceScroll;
            int n5 = UiScrollbarMath.thumbY(nArray[1], nArray[3], n3, nArray[4], nArray[5], n4);
            if (UiScrollbarMath.thumbContains(n, n2, nArray[0], nArray[2], n5, n3)) {
                this.pointerCapture = bl ? 2 : 3;
                this.sourceScrollbarGrabOffset = n2 - n5;
                this.session.story.trace().add("PC_QOL source choice scrollbar drag begin type=" + (bl ? "item" : "equipment") + " scroll=" + n4);
            } else {
                int n6 = UiScrollbarMath.pageScrollWithThumbHeight(n2, n4, nArray[1], nArray[3], n3, nArray[4], nArray[5]);
                this.applySourceChoiceScrollbar(bl, n6, "track");
            }
            return true;
        }

        private void dragSourceChoiceScrollbar(int n) {
            boolean bl;
            boolean bl2 = bl = this.pointerCapture == 2;
            if (!bl && this.pointerCapture != 3) {
                return;
            }
            if (bl && (!this.sourceItemChoiceVisible || this.sourceItemChoiceMessageMode != 0) || !bl && (!this.sourceEquipmentChoiceVisible || this.sourceEquipmentChoiceMessageMode != 0)) {
                this.pointerCapture = 0;
                this.sourceScrollbarGrabOffset = 0;
                return;
            }
            int[] nArray = this.sourceChoiceScrollbarGeometry(bl);
            if (nArray == null || nArray[4] <= nArray[5]) {
                this.pointerCapture = 0;
                this.sourceScrollbarGrabOffset = 0;
                return;
            }
            int n2 = UiScrollbarMath.dragScrollWithThumbHeight(n, this.sourceScrollbarGrabOffset, nArray[1], nArray[3], nArray[6], nArray[4], nArray[5]);
            this.applySourceChoiceScrollbar(bl, n2, "drag");
        }

        private void applySourceChoiceScrollbar(boolean bl, int n, String string) {
            int n2 = bl ? this.sourceItemChoiceSize() : this.sourceEquipmentChoiceSize();
            int n3 = Math.max(0, n2 - 5);
            int n4 = bl ? this.sourceItemChoiceScroll : this.sourceEquipmentChoiceScroll;
            int n5 = bl ? this.sourceItemChoiceIndex : this.sourceEquipmentChoiceIndex;
            int n6 = Math.max(0, Math.min(n3, n));
            int n7 = Scene.clampIndexIntoVisible(n5, n6, n2, 5);
            if (bl) {
                this.sourceItemChoiceScroll = n6;
                this.sourceItemChoiceIndex = n7;
            } else {
                this.sourceEquipmentChoiceScroll = n6;
                this.sourceEquipmentChoiceIndex = n7;
            }
            if (n6 != n4 || n7 != n5) {
                this.session.story.trace().add("PC_QOL source choice scrollbar " + string + " type=" + (bl ? "item" : "equipment") + " scroll=" + n6 + " selected=" + n7 + " rows=" + n2);
            }
        }

        private int[] sourceChoiceScrollbarGeometry(boolean bl) {
            int n;
            int n2 = n = bl ? this.sourceItemChoiceSize() : this.sourceEquipmentChoiceSize();
            if (n <= 5) {
                return null;
            }
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("choice.ui");
            int n3 = vqsvUiLayout.x(50, 183);
            int n4 = vqsvUiLayout.x(51, 183);
            int n5 = Math.min(n3, n4);
            int n6 = Math.max(n3 + Math.max(1, vqsvUiLayout.w(50, 3)), n4 + Math.max(1, vqsvUiLayout.w(51, 4)));
            return new int[]{n5, vqsvUiLayout.y(50, 98), Math.max(1, n6 - n5), 72, n, 5, 8};
        }

        void claimBattleInputOwner(BattleRuntimeAdapter battleRuntimeAdapter) {
            this.activeBattleInputOwner = battleRuntimeAdapter;
        }

        void releaseBattleInputOwner(BattleRuntimeAdapter battleRuntimeAdapter) {
            if (this.activeBattleInputOwner == battleRuntimeAdapter) {
                this.activeBattleInputOwner = null;
            }
        }

        private BattleRuntimeAdapter battleInputOwner() {
            if (this.session.runtime.activity instanceof BattleRuntimeAdapter) {
                return (BattleRuntimeAdapter)this.session.runtime.activity;
            }
            return this.session.runtime.battleOverlayTicks > 0 ? this.activeBattleInputOwner : null;
        }

        private boolean routeBattleMouseWheel(int n) {
            BattleRuntimeAdapter battleRuntimeAdapter = this.battleInputOwner();
            if (battleRuntimeAdapter == null) {
                return false;
            }
            return battleRuntimeAdapter.handleMouseWheel(this, n);
        }

        void setMoveKey(int n, boolean bl) {
            switch (n) {
                case 38: 
                case 87: 
                case 104: {
                    this.keyUp = bl;
                    break;
                }
                case 40: 
                case 83: 
                case 98: {
                    this.keyDown = bl;
                    break;
                }
                case 37: 
                case 65: 
                case 100: {
                    this.keyLeft = bl;
                    break;
                }
                case 39: 
                case 68: 
                case 102: {
                    this.keyRight = bl;
                    break;
                }
                case 8: 
                case 27: {
                    this.keyBack = bl;
                    break;
                }
            }
        }

        boolean panelTextEntryActive() {
            return ((VqsvPanelRuntime)this.session.runtime.ui).visible && ((VqsvPanelRuntime)this.session.runtime.ui).textEntryActive();
        }

        void typePanelText(String string) {
            if (((VqsvPanelRuntime)this.session.runtime.ui).visible) {
                ((VqsvPanelRuntime)this.session.runtime.ui).typeText(this, string);
            }
        }

        void clearInputForManualCheckpoint() {
            this.key0 = false;
            this.keyUp = false;
            this.keyDown = false;
            this.keyLeft = false;
            this.keyRight = false;
            this.keyBack = false;
            this.battleClickX = -1;
            this.battleClickY = -1;
            this.battleHoverX = -1;
            this.battleHoverY = -1;
            this.savePromptClickX = -1;
            this.savePromptClickY = -1;
            this.clearWorldActorPointerActivation();
        }

        boolean speedX2Enabled() {
            return this.session.runtime.speedX2;
        }

        boolean sourceMapLoadingActive() {
            return this.sourceMapLoading.active();
        }

        void beginSourceMapLoading(int n, int n2, int n3, int n4) {
            this.pointerCapture = 0;
            this.sourceScrollbarGrabOffset = 0;
            this.dialogueSkipActive = false;
            this.dialogueSkipOwner = null;
            this.clearInputForManualCheckpoint();
            this.effect.clearOverlay();
            this.sourceMapLoading.begin(this, n, n2, n3, n4);
        }

        void setSpeedX2ForNewGame(boolean bl) {
            this.session.runtime.speedX2 = bl;
            this.session.story.trace().add("PC_QOL title menu speed x2 new-game enabled=" + bl);
        }

        void toggleSpeedX2(String string) {
            this.session.runtime.speedX2 = !this.session.runtime.speedX2;
            this.session.story.trace().add("PC_QOL speed x2 toggle enabled=" + this.session.runtime.speedX2 + " source=" + string);
        }

        void skipIntroToTenYearsLaterForRelease() {
            if (tenYearsEventIndex < 0) {
                throw new IllegalStateException("Ten-years-later event index was not registered");
            }
            this.prepareTransition(199, 218, 240, 320, 2);
            this.markWorldTransition(1, 0, -1);
            this.loadScene1Room0(this.session.world.transitionCenterX, this.session.world.transitionCenterY);
            this.session.runtime.activity = null;
            this.text = null;
            this.choice = null;
            this.dialogueSkipActive = false;
            this.dialogueSkipOwner = null;
            this.session.runtime.battleOverlayTicks = 0;
            this.session.world.eventIndex = tenYearsEventIndex;
            VqsvSourceStoryState.ensureInitialDienMieu(this, "release skip intro ten-years-after");
            this.session.story.trace().add("REBUILD_POLICY new-game skip intro -> source transition scene1 room0 center=[199,218] group0 ten-years eventIndex=" + this.session.world.eventIndex);
        }

        void requestPanelTitleResetFromSourceOption() {
            this.panelTitleResetRequested = true;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.n option.ui confirm c=0 reset game.i.a/b=0 game.g.y=false route game.i.a(7)->game.f.d/state8");
        }

        boolean consumePanelTitleResetRequestForRelease() {
            boolean bl = this.panelTitleResetRequested;
            this.panelTitleResetRequested = false;
            return bl;
        }

        void tick() {
            boolean bl;
            int n;
            if (this.sourceMapLoading.tick(this)) {
                this.clearInputForManualCheckpoint();
                return;
            }
            RecoveryCheckpointService.observeReachedHub(this);
            this.effect.tick();
            this.worldUi.tick();
            if (this.session.runtime.battleOverlayTicks > 0 || this.worldPetstateVisible || this.sourcePetSettingVisible || this.sourceSkillVisible || this.sourceItemChoiceVisible || this.sourceEquipmentChoiceVisible || this.sourceReleaseConfirmVisible || this.sourceEvolveVisible || this.qualityUpgradeVisible) {
                ++this.battleAnimationTick;
            }
            this.battleLevelUpTicks = this.session.runtime.battleUiMode == VqsvBattleUiMode.LEVEL_UP ? ++this.battleLevelUpTicks : 0;
            if (this.text != null) {
                this.text.tick(this.font);
                if (this.dialogueSkipActive && this.text.isSkippableDialogue()) {
                    this.text.prepareDialogueSkip();
                    this.key0 = true;
                }
                if (this.text.disposed) {
                    this.text = null;
                    this.bufferedSourceTextConfirm = false;
                }
            }
            if (this.rideShortcutPendingAfterMapLoad && !this.sourceMapLoading.active()) {
                if (this.session.progression.ride.activeIndex >= 0) {
                    this.rideShortcutPendingAfterMapLoad = false;
                    this.rideShortcutPostLoadDelay = 0;
                    this.session.story.trace().add("PC_QOL queued key9 ride UI request cleared because a ride became active before retry");
                } else if (this.rideShortcutPostLoadDelay > 0) {
                    --this.rideShortcutPostLoadDelay;
                } else {
                    n = this.dispatchRideShortcut("key9-map-load-retry");
                    boolean bl2 = this.rideShortcutPendingAfterMapLoad = n == 0;
                    if (n == 0) {
                        this.rideShortcutPostLoadDelay = 1;
                    }
                    if (n != 0) {
                        this.session.story.trace().add("PC_QOL key9 map-loading retry dispatched=true scene=[" + this.session.world.currentSceneId + "," + this.session.world.currentRoomIndex + "]");
                    }
                }
            }
            if (!((VqsvPanelRuntime)this.session.runtime.ui).visible && this.keyBack && this.canOpenSourcePanel()) {
                ((VqsvPanelRuntime)this.session.runtime.ui).open(this);
                this.keyBack = false;
                this.key0 = false;
                return;
            }
            if (((VqsvPanelRuntime)this.session.runtime.ui).visible) {
                ((VqsvPanelRuntime)this.session.runtime.ui).tick(this);
                return;
            }
            if (this.qualityUpgradeVisible) {
                this.tickQualityUpgrade();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                this.keyLeft = false;
                this.keyRight = false;
                return;
            }
            if (this.sourceEvolveVisible) {
                this.tickSourceEvolve();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourceSkillVisible) {
                this.tickSourceSkill();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                this.keyLeft = false;
                this.keyRight = false;
                return;
            }
            if (this.sourceItemChoiceMessageMode != 0) {
                this.tickSourceItemChoiceMessage();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourceEquipmentChoiceMessageMode != 0) {
                this.tickSourceEquipmentChoiceMessage();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourceReleaseWarningMode != 0) {
                this.tickSourceReleaseWarningMessage();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourcePetSettingActiveWarningMode != 0) {
                this.tickSourcePetSettingActiveWarningMessage();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.panelBagState17MessageMode != 0) {
                this.tickPanelBagState17Message();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.panelBagSpecialUseMessageMode != 0) {
                this.tickPanelBagSpecialUseMessage();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourcePetBankDepositMessageMode != 0) {
                this.tickSourcePetBankDepositMessage();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourceConveniencePetstateWarningRow >= 0) {
                this.tickSourceConveniencePetstateWarning();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourceItemChoiceVisible) {
                this.tickSourceItemChoice();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourceEquipmentChoiceVisible) {
                this.tickSourceEquipmentChoice();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourceReleaseConfirmVisible) {
                this.tickSourceReleaseConfirm();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.sourcePetSettingVisible) {
                this.tickSourcePetSetting();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            if (this.worldPetstateVisible) {
                this.tickWorldPetstate();
                this.key0 = false;
                this.keyBack = false;
                this.keyUp = false;
                this.keyDown = false;
                return;
            }
            for (n = this.tempSprites.size() - 1; n >= 0; --n) {
                if (!this.tempSprites.get(n).tick(this)) continue;
                this.tempSprites.remove(n);
            }
            for (n = this.session.story.questMarkers.size() - 1; n >= 0; --n) {
                if (!VqsvQuestMarkerRuntime.tick(this.session.story.questMarkers.get(n), this)) continue;
                this.session.story.questMarkers.remove(n);
            }
            VqsvTalkPromptRuntime.tick(this);
            this.resumeRoom1BunnyOp13IfStranded();
            Blocking blocking = (Blocking)this.session.runtime.activity;
            boolean bl3 = bl = blocking != null;
            if (blocking != null) {
                boolean bl4 = blocking.tick(this);
                bl4 = this.fastForwardSkippedDialogue(blocking, bl4);
                if (BattleLossWorldService.applyPending(this)) {
                    this.finishDialogueSkip("battle-loss");
                    this.clearInputForManualCheckpoint();
                    return;
                }
                if (this.sourceMapLoading.active()) {
                    if (bl4 && this.session.runtime.activity == blocking) {
                        this.session.runtime.activity = null;
                    }
                    this.clearInputForManualCheckpoint();
                    return;
                }
                if (!bl4) {
                    this.finishDialogueSkipAtBoundary();
                    this.key0 = false;
                    for (Actor actor : this.actors) {
                        if (actor == null) continue;
                        actor.tick();
                    }
                    this.player.tick();
                    this.updateCameraFollow();
                    return;
                }
                if (this.session.runtime.activity == blocking) {
                    this.session.runtime.activity = null;
                }
            }
            this.finishDialogueSkipAtBoundary();
            if (this.session.runtime.activity == null && this.startSourceEvolutionTutorialBridgeIfReady()) {
                this.key0 = false;
                for (Actor actor : this.actors) {
                    if (actor == null) continue;
                    actor.tick();
                }
                this.player.tick();
                this.updateCameraFollow();
                return;
            }
            if (this.session.runtime.activity == null && this.startSourceEvolutionNoticeIfReady()) {
                this.key0 = false;
                for (Actor actor : this.actors) {
                    if (actor == null) continue;
                    actor.tick();
                }
                this.player.tick();
                this.updateCameraFollow();
                return;
            }
            if (!bl && this.session.runtime.activity == null && this.session.world.eventIndex < this.events.size()) {
                Blocking blocking2 = this.events.get(this.session.world.eventIndex++).start(this);
                this.session.runtime.activity = blocking2;
                if (blocking2 != null) {
                    if (this.dialogueSkipActive && this.text != null && this.text.isSkippableDialogue()) {
                        this.text.prepareDialogueSkip();
                        this.key0 = true;
                    }
                    int n2 = blocking2.tick(this) ? 1 : 0;
                    if ((n2 = this.fastForwardSkippedDialogue(blocking2, n2 != 0)) && this.session.runtime.activity == blocking2) {
                        this.session.runtime.activity = null;
                    }
                }
                this.finishDialogueSkipAtBoundary();
            }
            if (this.sourceMapLoading.active()) {
                this.clearInputForManualCheckpoint();
                return;
            }
            this.key0 = false;
            this.keyBack = false;
            for (Actor actor : this.actors) {
                if (actor == null) continue;
                actor.tick();
            }
            this.player.tick();
            this.updateCameraFollow();
        }

        private boolean fastForwardSkippedDialogue(Blocking blocking, boolean bl) {
            if (!this.dialogueSkipActive || blocking == null) {
                return bl;
            }
            this.clearDisposedSkippedDialogue();
            int n = 0;
            while (!bl && this.session.runtime.activity == blocking && this.text != null && this.text.isSkippableDialogue()) {
                if (n++ >= 256) {
                    this.finishDialogueSkip("fast-forward-guard");
                    break;
                }
                this.text.prepareDialogueSkip();
                this.key0 = true;
                bl = blocking.tick(this);
                this.clearDisposedSkippedDialogue();
            }
            return bl;
        }

        private void clearDisposedSkippedDialogue() {
            if (this.dialogueSkipActive && this.text != null && this.text.disposed) {
                this.text = null;
                this.bufferedSourceTextConfirm = false;
            }
        }

        private void finishDialogueSkipAtBoundary() {
            if (!this.dialogueSkipActive) {
                return;
            }
            if (this.text != null && this.text.endsDialogueSkipChain()) {
                this.finishDialogueSkip("text-boundary");
                return;
            }
            if (this.choice != null || this.session.runtime.battleOverlayTicks > 0 || ((VqsvPanelRuntime)this.session.runtime.ui).visible || this.savePromptVisible || this.worldPetstateVisible || this.sourceSkillVisible || this.sourceItemChoiceVisible || this.sourceEquipmentChoiceVisible || this.sourceReleaseConfirmVisible || this.sourceEvolveVisible || this.qualityUpgradeVisible) {
                this.finishDialogueSkip("modal-boundary");
                return;
            }
            if (this.session.runtime.activity == null && this.text == null && this.session.world.eventIndex >= this.events.size()) {
                this.finishDialogueSkip("script-complete");
            }
        }

        private void finishDialogueSkip(String string) {
            if (!this.dialogueSkipActive && this.dialogueSkipOwner == null) {
                return;
            }
            this.dialogueSkipActive = false;
            this.dialogueSkipOwner = null;
            this.key0 = false;
            this.session.story.trace().add("PC_QOL dialogue skip completed reason=" + string);
        }

        private boolean canOpenSourcePanel() {
            if (!this.session.world.useMap || this.session.runtime.battleOverlayTicks > 0 || this.text != null || this.choice != null || this.savePromptVisible || this.worldPetstateVisible || this.sourceSkillVisible || this.sourceItemChoiceVisible || this.sourceEquipmentChoiceVisible || this.sourceReleaseConfirmVisible || this.sourceEvolveVisible || this.qualityUpgradeVisible || this.sourceTreeCutActive || NguyenMocC4RaceRuntime.blocksPanel(this) || Scene2Room1FreeWorld.blocksPanel(this)) {
                return false;
            }
            return this.session.runtime.activity == null || this.session.runtime.activity instanceof SourceWorldPanelOpen;
        }

        private void resumeRoom1BunnyOp13IfStranded() {
            if (this.session.runtime.activity != null || room1BunnyOp13EventIndex < 0 || this.session.world.resumeMode != WorldResumeMode.BUNNY_OP13 || this.session.world.currentSceneId != 1 || this.session.world.currentRoomIndex != 1 || !this.session.story.eventState.sourceEventStateComplete(1, 1, 1) || this.session.story.eventState.sourceEventStateComplete(1, 1, 0) || this.text != null || this.choice != null || this.savePromptVisible || this.session.runtime.battleOverlayTicks > 0 || this.worldPetstateVisible || this.sourceSkillVisible || this.sourceItemChoiceVisible || this.sourceEquipmentChoiceVisible || this.sourceReleaseConfirmVisible || this.sourceEvolveVisible || this.qualityUpgradeVisible) {
                return;
            }
            if (this.session.world.eventIndex != room1BunnyOp13EventIndex && this.session.world.eventIndex != room1BunnyOp13EventIndex + 1) {
                return;
            }
            this.session.runtime.activity = VqsvWorldResumeDescriptor.restoreActivity(this, WorldResumeMode.BUNNY_OP13);
            this.session.story.trace().add("PORTED/PARTIAL recovered stranded room1 Bunny op13 free-world blocker eventIndex=" + this.session.world.eventIndex + " player=[" + this.player.x + "," + this.player.y + "]");
        }

        private boolean startSourceEvolutionNoticeIfReady() {
            if (this.session.progression.evolutionMode != 0 || this.session.progression.evolution.queue.isEmpty()) {
                return false;
            }
            if (this.text != null || this.choice != null || this.savePromptVisible || this.worldPetstateVisible || this.sourcePetSettingVisible || this.sourceSkillVisible || this.sourceItemChoiceVisible || this.sourceEquipmentChoiceVisible || this.sourceReleaseConfirmVisible || this.session.runtime.battleOverlayTicks > 0 || this.session.world.eventIndex < this.events.size()) {
                return false;
            }
            if (this.session.progression.evolutionNoticeIndex >= this.session.progression.evolution.queue.size()) {
                this.session.progression.evolution.queue.clear();
                this.session.progression.evolutionNoticeIndex = 0;
                this.session.progression.evolutionMode = 1;
                this.session.story.trace().add("PORTED/PARTIAL game.k evolution notice queue exhausted game.k.H.clear ac=0 game.k.I=1");
                this.restoreCommissionedWorldOwnerAfterEvolutionNotice();
                return false;
            }
            EvolutionCandidate evolutionCandidate = this.session.progression.evolution.queue.get(this.session.progression.evolutionNoticeIndex);
            boolean bl = this.session.progression.evolutionNoticeIndex == this.session.progression.evolution.queue.size() - 1 && this.session.progression.evolution.selection[0] != -1;
            String string = evolutionCandidate.targetKind == 3 ? "D\u1ecb ho\u00e1" : "Ti\u1ebfn h\u00f3a";
            String string2 = this.sourceEvolutionPetName(evolutionCandidate);
            this.text = bl ? TextBox.msgWarm(VqsvText.Evolution.noticeDetailed(string2, string), "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c") : TextBox.openBox(VqsvText.Evolution.noticeSimple(string2, string));
            this.session.runtime.activity = new EvolutionNoticeBlocking(bl);
            this.session.story.trace().add("PORTED/PARTIAL game.k evolution notice consume ac=" + this.session.progression.evolutionNoticeIndex + " species=" + evolutionCandidate.currentSpeciesId + " target=" + evolutionCandidate.targetSpeciesId + " targetKind=" + evolutionCandidate.targetKind + " detail=" + bl + " text=" + (bl ? "S.a/msgwarm-shaped" : "S.b/openbox-shaped") + " prompt=" + (bl ? "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c" : "none") + " evolve.ui=PENDING");
            ++this.session.progression.evolutionNoticeIndex;
            return true;
        }

        private void restoreCommissionedWorldOwnerAfterEvolutionNotice() {
            if (this.session.runtime.activity != null || this.session.progression.evolutionTutorialPending || this.session.world.resumeMode != WorldResumeMode.SCENE2_ROOM1_FREE_WORLD) {
                return;
            }
            this.session.runtime.activity = VqsvWorldResumeDescriptor.restoreActivity(this, this.session.world.resumeMode);
            this.session.story.trace().add("PORTED source evolution notice preserves commissioned free-world owner resumeMode=" + String.valueOf((Object)this.session.world.resumeMode) + " world=[" + this.session.world.currentSceneId + "," + this.session.world.currentRoomIndex + "]");
        }

        private boolean startSourceEvolutionTutorialBridgeIfReady() {
            if (!this.session.progression.evolutionTutorialPending || this.session.progression.evolutionNoticeArmed || this.session.progression.evolution.selection[0] == -1) {
                return false;
            }
            if (this.text != null || this.choice != null || this.savePromptVisible || this.worldPetstateVisible || this.sourcePetSettingVisible || this.sourceSkillVisible || this.sourceItemChoiceVisible || this.sourceEquipmentChoiceVisible || this.sourceReleaseConfirmVisible || this.session.runtime.battleOverlayTicks > 0 || this.session.world.eventIndex < this.events.size()) {
                return false;
            }
            if (!this.key0) {
                return false;
            }
            this.session.progression.evolutionTutorialPending = false;
            this.session.progression.evolutionNoticeArmed = true;
            this.session.progression.evolutionTutorialU = 4;
            this.openWorldPetstate();
            int n = this.findSourceEvolutionPetIndex();
            if (n >= 0) {
                this.battleMenuIndex = n;
            }
            this.session.story.trace().add("PORTED/PARTIAL game.k evolution tutorial bridge U=4 K=true L=[" + this.session.progression.evolution.selection[0] + "," + this.session.progression.evolution.selection[1] + "] selectedPetIndex=" + this.battleMenuIndex + " next=evolve.ui-on-confirm");
            return true;
        }

        private int findSourceEvolutionPetIndex() {
            for (int i = 0; i < this.session.pets.roster.size(); ++i) {
                PetState petState = this.session.pets.roster.get(i);
                if (petState.level != this.session.progression.evolution.selection[0] || petState.speciesId != this.session.progression.evolution.selection[1]) continue;
                return i;
            }
            return -1;
        }

        private String sourceEvolutionPetName(EvolutionCandidate evolutionCandidate) {
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(evolutionCandidate.currentSpeciesId);
            if (battleSpeciesRow != null && battleSpeciesRow.validForBattle()) {
                return battleSpeciesRow.name("Pet " + evolutionCandidate.currentSpeciesId);
            }
            return "Pet " + evolutionCandidate.currentSpeciesId;
        }

        void render(Graphics2D graphics2D) {
            VqsvSceneView.render(this, graphics2D);
        }

        void openWorldPetstate() {
            this.sourcePetBankDepositMode = false;
            this.sourcePetBankListMode = 0;
            this.sourcePetBankDepositMessageMode = 0;
            this.sourcePetBankReleaseConfirmMode = false;
            this.panelBagState17ItemId = -1;
            this.openWorldPetstateInternal(true);
        }

        void openSourceConveniencePetstate(int n) {
            if (n != 1 && n != 2) {
                throw new IllegalArgumentException("Convenience petstate requires row 1 or 2");
            }
            this.sourceConveniencePetstateRow = n;
            this.sourceConveniencePetstateWarningRow = -1;
            this.sourcePetBankDepositMode = false;
            this.sourcePetBankListMode = 0;
            this.sourcePetBankDepositMessageMode = 0;
            this.sourcePetBankReleaseConfirmMode = false;
            this.panelBagState17ItemId = -1;
            this.panelBagSpecialUseId = -1;
            this.openWorldPetstateInternal(true);
        }

        void openSourcePetBankDepositPetstate() {
            this.panelBagState17ItemId = -1;
            this.panelBagSpecialUseId = -1;
            this.sourcePetBankDepositMode = true;
            this.sourcePetBankListMode = 0;
            this.sourcePetBankDepositMessageMode = 0;
            this.sourcePetBankReleaseConfirmMode = false;
            this.openWorldPetstateInternal(false);
            this.battleMenuAction = "G\u1edfi l\u1ea1i";
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.Z source pet bank deposit state7 open petstate.ui b=1 action=G\u1edfi l\u1ea1i roster=" + this.session.pets.roster.size() + " bank=" + this.session.pets.bank.size());
        }

        void openSourcePetBankWithdrawPetstate() {
            this.openSourcePetBankStoragePetstate(1, "L\u1ea5y ra");
        }

        void openSourcePetBankReleasePetstate() {
            this.openSourcePetBankStoragePetstate(2, "Ph\u00f3ng sinh");
        }

        private void openSourcePetBankStoragePetstate(int n, String string) {
            this.panelBagState17ItemId = -1;
            this.panelBagSpecialUseId = -1;
            this.sourcePetBankDepositMode = false;
            this.sourcePetBankListMode = n;
            this.sourcePetBankDepositMessageMode = 0;
            this.sourcePetBankReleaseConfirmMode = false;
            this.openWorldPetstateInternal(false);
            this.battleMenuAction = string;
            this.session.story.trace().add("PORTED/PARTIAL panel game.k.B source pet bank storage state15 open petstate.ui mode=" + this.sourcePetBankListMode + " action=" + string + " roster=" + this.session.pets.roster.size() + " bank=" + this.session.pets.bank.size());
        }

        void openPanelBagState17Petstate(int n) {
            this.panelBagState17ItemId = n;
            this.openWorldPetstateInternal(true);
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.ac default itemId=" + n + " this.s=itemId o.a(17) close bag.ui -> game.h.W petstate.ui c=" + this.battleMenuIndex);
        }

        void openPanelBagSpecialUsePetstate(int n) {
            this.panelBagSpecialUseId = n;
            this.openWorldPetstateInternal(true);
            this.battleMenuAction = "S\u1eed d\u1ee5ng";
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.ac bagTab=3 q.O case" + n + " this.s=specialId o.a(19) close bag.ui -> game.h.W petstate.ui c=" + this.battleMenuIndex);
        }

        private void openWorldPetstateInternal(boolean bl) {
            if (bl) {
                VqsvSourceStoryState.ensureInitialDienMieu(this, "repair before world petstate open when party is empty");
            }
            List<PetState> list = this.sourcePetBankListMode == 0 ? this.session.pets.roster : this.session.pets.bank;
            this.worldPetstateVisible = true;
            this.battlePetStateDetailUi.open();
            this.session.runtime.battleUiModeStartTick = this.battleAnimationTick;
            this.battleMenuTitle = "S\u1ee7ng v\u1eadt trong h\u00e0nh trang";
            this.battleMenuSubtitle = "";
            this.battleMenuAction = "";
            this.battleMenuNames = new String[list.size()];
            this.battleMenuValues = new String[list.size()];
            this.battleMenuDescriptions = new String[0];
            this.battleMenuIds = new int[list.size()];
            this.battleMenuIconIds = new int[list.size()];
            for (int i = 0; i < list.size(); ++i) {
                BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(list.get(i), (byte)0, this.session.progression.badges);
                BattleRenderUnit battleRenderUnit = VqsvBattleRenderAdapter.toRenderUnit(battleUnit, true);
                this.battleMenuIds[i] = i;
                this.battleMenuIconIds[i] = -1;
                this.battleMenuNames[i] = battleRenderUnit.name;
                this.battleMenuValues[i] = (String)(battleUnit.alive() ? "lv" + battleUnit.level : "KO") + " " + battleUnit.hp() + "/" + battleRenderUnit.maxHp;
            }
            if (this.battleMenuIndex < 0 || this.battleMenuIndex >= list.size()) {
                this.battleMenuIndex = 0;
            }
            this.keepWorldPetstateSelectionVisible();
            this.rebuildWorldPetstateRows();
            this.session.story.trace().add("PORTED/PARTIAL world petstate.ui open owner=game.k rows=" + Arrays.toString(this.battleMenuIds));
        }

        private void tickWorldPetstate() {
            if (this.battlePetStateDetailUi.handleKeyboard(this.keyLeft, this.keyRight)) {
                this.key0 = false;
                return;
            }
            if (this.keyUp && this.battleMenuIndex > 0) {
                --this.battleMenuIndex;
                this.keepWorldPetstateSelectionVisible();
                this.rebuildWorldPetstateRows();
                if (this.panelBagState17ItemId >= 0) {
                    this.session.story.trace().add("PORTED/PARTIAL panel game.h.Z key=4100 itemId=" + this.panelBagState17ItemId + " selectedPet=" + this.battleMenuIndex);
                }
            } else if (this.keyDown && this.battleMenuIndex < this.battleMenuIds.length - 1) {
                ++this.battleMenuIndex;
                this.keepWorldPetstateSelectionVisible();
                this.rebuildWorldPetstateRows();
                if (this.panelBagState17ItemId >= 0) {
                    this.session.story.trace().add("PORTED/PARTIAL panel game.h.Z key=8448 itemId=" + this.panelBagState17ItemId + " selectedPet=" + this.battleMenuIndex);
                }
            }
            if (this.keyBack) {
                this.closeWorldPetstateDetailUi();
                if (this.sourcePetBankDepositMode) {
                    this.sourcePetBankDepositMode = false;
                    ((VqsvPanelRuntime)this.session.runtime.ui).openSourceVillagePetBankFromWorld(this, this.session.world.worldEventActor);
                    this.session.story.trace().add("PORTED/PARTIAL game.h.C back source pet bank deposit close petstate.ui -> game.k.D shop.ui selected=" + this.battleMenuIndex);
                } else if (this.sourcePetBankListMode != 0) {
                    int n = this.sourcePetBankListMode;
                    this.sourcePetBankListMode = 0;
                    ((VqsvPanelRuntime)this.session.runtime.ui).openSourceVillagePetBankFromWorld(this, this.session.world.worldEventActor);
                    this.session.story.trace().add("PORTED/PARTIAL game.k.aa back source pet bank storage close petstate.ui mode=" + n + " -> game.k.D shop.ui selected=" + this.battleMenuIndex);
                } else if (this.sourceConveniencePetstateRow >= 0) {
                    int n = this.sourceConveniencePetstateRow;
                    this.sourceConveniencePetstateRow = -1;
                    this.sourceConveniencePetstateWarningRow = -1;
                    ((VqsvPanelRuntime)this.session.runtime.ui).reopenSourceNguyenMocConvenienceAfterPetstate(this, n);
                } else if (this.panelBagState17ItemId >= 0) {
                    int n = this.panelBagState17ItemId;
                    this.panelBagState17ItemId = -1;
                    ((VqsvPanelRuntime)this.session.runtime.ui).returnToBagFromState17Back(this, n);
                } else if (this.panelBagSpecialUseId >= 0) {
                    int n = this.panelBagSpecialUseId;
                    this.panelBagSpecialUseId = -1;
                    ((VqsvPanelRuntime)this.session.runtime.ui).returnToBagFromSpecialUseBack(this, n);
                } else if (this.session.progression.evolutionTutorialU != 4) {
                    ((VqsvPanelRuntime)this.session.runtime.ui).openMenuAt(this, 1, "game.h.X back petstate.ui -> P=6");
                }
                this.session.story.trace().add("PORTED/PARTIAL game.h.X back close petstate.ui selected=" + this.battleMenuIndex);
                return;
            }
            if (this.key0) {
                if (this.panelBagSpecialUseId >= 0) {
                    this.confirmPanelBagSpecialUse();
                    return;
                }
                if (this.panelBagState17ItemId >= 0) {
                    this.confirmPanelBagState17();
                    return;
                }
                if (this.sourcePetBankDepositMode) {
                    this.confirmSourcePetBankDeposit();
                    return;
                }
                if (this.sourcePetBankListMode == 1) {
                    this.confirmSourcePetBankWithdraw();
                    return;
                }
                if (this.sourcePetBankListMode == 2) {
                    this.openSourcePetBankReleaseConfirm();
                    return;
                }
                if (this.sourceConveniencePetstateRow >= 0) {
                    this.confirmSourceConveniencePetstate();
                    return;
                }
                if (this.session.progression.evolutionTutorialU == 4 && this.battleMenuIndex >= 0 && this.battleMenuIndex < this.session.pets.roster.size()) {
                    PetState petState = this.session.pets.roster.get(this.battleMenuIndex);
                    if (petState.level == this.session.progression.evolution.selection[0] && petState.speciesId == this.session.progression.evolution.selection[1]) {
                        this.openSourceEvolveUi(this.battleMenuIndex);
                        return;
                    }
                    this.session.story.trace().add("PORTED/PARTIAL game.k U=4 petstate wrong selection index=" + this.battleMenuIndex + " species=" + petState.speciesId + " level=" + petState.level + " expected L=[" + this.session.progression.evolution.selection[0] + "," + this.session.progression.evolution.selection[1] + "]");
                    return;
                }
                if (this.battleMenuIndex < 0 || this.battleMenuIndex >= this.session.pets.roster.size()) {
                    this.session.story.trace().add("VERIFIED defensive-inert panel game.h.X petstate confirm ignored empty/invalid index=" + this.battleMenuIndex + " pets=" + this.session.pets.roster.size());
                    return;
                }
                this.openSourcePetSettingFromPetstate();
            }
        }

        private void confirmSourceConveniencePetstate() {
            int n = this.sourceConveniencePetstateRow;
            EvolutionCandidate.Kind kind = n == 1 ? EvolutionCandidate.Kind.EVOLUTION : EvolutionCandidate.Kind.MUTATION;
            EvolutionCandidate evolutionCandidate = VqsvSourceEvolutionRuntime.noticeForPet(this, this.battleMenuIndex, kind);
            if (evolutionCandidate != null && evolutionCandidate.available()) {
                this.sourceConveniencePetstateRow = -1;
                this.sourceConveniencePetstateWarningRow = -1;
                this.session.story.trace().add("PORTED source game.k.aa convenience petstate confirm serviceRow=" + n + " selectedPet=" + this.battleMenuIndex + " kind=" + String.valueOf((Object)evolutionCandidate.kind) + " -> game.h.bl evolve.ui");
                this.openSourceEvolveUi(this.battleMenuIndex, kind);
                return;
            }
            String string = n == 1 ? "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng th\u1ec3 ti\u1ebfn h\u00f3a" : "S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng th\u1ec3 d\u1ecb ho\u00e1";
            this.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.sourceConveniencePetstateWarningRow = n;
            this.session.story.trace().add("PORTED source game.k.aa convenience petstate reject serviceRow=" + n + " selectedPet=" + this.battleMenuIndex + " actualKind=" + String.valueOf((Object)(evolutionCandidate == null ? EvolutionCandidate.Kind.NONE : evolutionCandidate.kind)) + " -> msgwarm.ui stay petstate.ui");
        }

        private void tickSourceConveniencePetstateWarning() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    int n = this.sourceConveniencePetstateWarningRow;
                    this.sourceConveniencePetstateWarningRow = -1;
                    this.session.story.trace().add("PORTED source game.k.aa convenience msgwarm close serviceRow=" + n + " -> state7 petstate.ui selectedPet=" + this.battleMenuIndex);
                }
            }
        }

        private void keepWorldPetstateSelectionVisible() {
            int n = Math.max(0, this.battleMenuIds.length - 6);
            if (this.battleMenuIndex < this.battleMenuScroll) {
                this.battleMenuScroll = this.battleMenuIndex;
            } else if (this.battleMenuIndex >= this.battleMenuScroll + 6) {
                this.battleMenuScroll = this.battleMenuIndex - 5;
            }
            this.battleMenuScroll = Math.max(0, Math.min(n, this.battleMenuScroll));
        }

        private void rebuildWorldPetstateRows() {
            boolean bl = this.sourcePetBankListMode == 0;
            List<PetState> list = bl ? this.session.pets.roster : this.session.pets.bank;
            this.battlePetStateRows = new VqsvBattlePetStateView[6];
            int n = Math.max(0, Math.min(this.battleMenuScroll, Math.max(0, this.battleMenuIds.length - this.battlePetStateRows.length)));
            for (int i = 0; i < this.battlePetStateRows.length; ++i) {
                int n2 = n + i;
                if (n2 >= this.battleMenuIds.length) {
                    this.battlePetStateRows[i] = VqsvBattlePetStateView.empty(i);
                    continue;
                }
                int n3 = this.battleMenuIds[n2];
                if (n3 < 0 || n3 >= list.size()) {
                    this.battlePetStateRows[i] = VqsvBattlePetStateView.empty(i);
                    continue;
                }
                PetState petState = list.get(n3);
                this.battlePetStateRows[i] = PetBattleViewAdapter.toPetStateView(i, n3, petState, bl && (n3 == 0 || petState.sourceK()));
            }
            this.syncWorldPetstateChoiceView();
        }

        private void syncWorldPetstateChoiceView() {
            this.battleChoiceUi = VqsvChoiceUiView.battle(this.battleMenuTitle, this.battleMenuSubtitle, this.battleMenuAction, Scene.stringList(this.battleMenuNames), Scene.stringList(this.battleMenuValues), new ArrayList<String>(), Scene.intList(this.battleMenuIds), Scene.intList(this.battleMenuIconIds), this.battleMenuIndex, this.battleMenuScroll).withVisibleRows(6).withViewportScroll(this.battleMenuIndex, this.battleMenuScroll);
        }

        private static List<String> stringList(String[] stringArray) {
            ArrayList<String> arrayList = new ArrayList<String>();
            if (stringArray != null) {
                for (String string : stringArray) {
                    arrayList.add(string);
                }
            }
            return arrayList;
        }

        private static List<Integer> intList(int[] nArray) {
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            if (nArray != null) {
                for (int n : nArray) {
                    arrayList.add(n);
                }
            }
            return arrayList;
        }

        private void mouseWheelWorldPetstate(int n) {
            int n2 = this.battleMenuIds.length;
            if (n2 <= 0) {
                return;
            }
            int n3 = Math.max(0, this.battleMenuIds.length - 6);
            if (n3 <= 0) {
                int n4 = this.battleMenuIndex;
                this.battleMenuIndex = Math.max(0, Math.min(n2 - 1, this.battleMenuIndex + n));
                if (this.battleMenuIndex != n4) {
                    this.rebuildWorldPetstateRows();
                    this.session.story.trace().add("PC_QOL mouse wheel world petstate selection selectedPet=" + this.battleMenuIndex + " rows=" + n2);
                }
                return;
            }
            int n5 = this.battleMenuScroll;
            int n6 = this.battleMenuIndex;
            this.battleMenuScroll = Math.max(0, Math.min(n3, this.battleMenuScroll + n));
            this.battleMenuIndex = Scene.clampIndexIntoVisible(this.battleMenuIndex, this.battleMenuScroll, n2, 6);
            if (this.battleMenuScroll != n5 || this.battleMenuIndex != n6) {
                this.rebuildWorldPetstateRows();
                this.session.story.trace().add("PC_QOL mouse wheel world petstate scrollbar scroll=" + this.battleMenuScroll + " selectedPet=" + this.battleMenuIndex + " rows=" + this.battleMenuIds.length);
            }
        }

        private void confirmSourcePetBankDeposit() {
            PetManagementService.BankDepositResult bankDepositResult = this.petManagement.depositToBank(this.session.pets.roster, this.session.inventory.equipmentItems, this.session.pets.bank, this.battleMenuIndex, new PetBankExpansionService().capacity(this.session), this::sourcePetLiving);
            if (bankDepositResult.outcome == PetManagementService.BankDepositOutcome.BANK_FULL) {
                this.text = TextBox.msgWarm("Ng\u00e2n h\u00e0ng \u0111\u00e3 \u0111\u1ea7y, kh\u00f4ng th\u1ec3 g\u1edfi l\u1ea1i", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourcePetBankDepositMessageMode = 1;
                this.session.story.trace().add("PORTED panel game.k.aa state7 deposit bank full q.A()=false bank=" + bankDepositResult.bankSizeAfter + " capacity=" + bankDepositResult.bankCapacity + " -> msgwarm.ui f=1");
                return;
            }
            if (bankDepositResult.outcome == PetManagementService.BankDepositOutcome.LAST_LIVING) {
                this.text = TextBox.msgWarm("Ba l\u00f4 ph\u1ea3i l\u01b0u \u00edt nh\u1ea5t 1 s\u1ee7ng v\u1eadt", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourcePetBankDepositMessageMode = 1;
                this.session.story.trace().add("PORTED panel game.k.aa state7 deposit blocked last living q.i(b)=false selectedPet=" + this.battleMenuIndex + " species=" + bankDepositResult.speciesId + " -> msgwarm.ui f=1");
                return;
            }
            if (bankDepositResult.outcome == PetManagementService.BankDepositOutcome.EMPTY_ROSTER || bankDepositResult.outcome == PetManagementService.BankDepositOutcome.INVALID_SELECTION) {
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state7 deposit ignored outcome=" + String.valueOf((Object)bankDepositResult.outcome) + " selectedPet=" + this.battleMenuIndex + " roster=" + this.session.pets.roster.size() + " bank=" + this.session.pets.bank.size());
                return;
            }
            this.battleMenuIndex = bankDepositResult.selectedIndexAfter;
            this.session.story.trace().add("PORTED panel game.k.aa state7 deposit q.b(A[b].Q()) q.n(b) selectedPet=" + bankDepositResult.selectedIndexBefore + " species=" + bankDepositResult.speciesId + " roster=" + (bankDepositResult.rosterSizeAfter + 1) + "->" + bankDepositResult.rosterSizeAfter + " bank=" + (bankDepositResult.bankSizeAfter - 1) + "->" + bankDepositResult.bankSizeAfter);
            if (this.session.pets.roster.isEmpty()) {
                this.closeWorldPetstateDetailUi();
                this.sourcePetBankDepositMode = false;
                ((VqsvPanelRuntime)this.session.runtime.ui).openSourceVillagePetBankFromWorld(this, this.session.world.worldEventActor);
                this.session.story.trace().add("PORTED panel game.h.C state7 deposit q.P empty close petstate.ui -> game.k.D shop.ui");
                return;
            }
            this.openSourcePetBankDepositPetstate();
        }

        private void confirmSourcePetBankWithdraw() {
            PetManagementService.BankWithdrawResult bankWithdrawResult = this.petManagement.withdrawFromBank(this.session.pets.roster, this.session.pets.bank, this.battleMenuIndex, 6);
            if (bankWithdrawResult.outcome == PetManagementService.BankWithdrawOutcome.ROSTER_FULL) {
                this.text = TextBox.msgWarm("Ba l\u00f4 S\u1ee7ng v\u1eadt \u0111\u00e3 \u0111\u1ee7", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourcePetBankDepositMessageMode = 1;
                this.session.story.trace().add("PORTED panel game.h.C state15 withdraw party full q.B=" + bankWithdrawResult.rosterSizeAfter + " capacity=" + bankWithdrawResult.rosterCapacity + " -> msgwarm.ui f=1");
                return;
            }
            if (bankWithdrawResult.outcome == PetManagementService.BankWithdrawOutcome.EMPTY_BANK || bankWithdrawResult.outcome == PetManagementService.BankWithdrawOutcome.INVALID_SELECTION) {
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state15 withdraw ignored outcome=" + String.valueOf((Object)bankWithdrawResult.outcome) + " selectedBankPet=" + this.battleMenuIndex + " roster=" + this.session.pets.roster.size() + " bank=" + this.session.pets.bank.size());
                return;
            }
            this.battleMenuIndex = bankWithdrawResult.selectedIndexAfter;
            this.session.story.trace().add("PORTED panel game.h.C state15 withdraw q.r(h) selectedBankPet=" + bankWithdrawResult.selectedIndexBefore + " species=" + bankWithdrawResult.speciesId + " roster=" + (bankWithdrawResult.rosterSizeAfter - 1) + "->" + bankWithdrawResult.rosterSizeAfter + " bank=" + (bankWithdrawResult.bankSizeAfter + 1) + "->" + bankWithdrawResult.bankSizeAfter);
            if (this.session.pets.bank.isEmpty()) {
                this.closeWorldPetstateDetailUi();
                this.sourcePetBankListMode = 0;
                ((VqsvPanelRuntime)this.session.runtime.ui).openSourceVillagePetBankFromWorld(this, this.session.world.worldEventActor);
                this.session.story.trace().add("PORTED panel game.h.C state15 withdraw q.P empty close petstate.ui -> game.k.D shop.ui");
                return;
            }
            this.openSourcePetBankWithdrawPetstate();
        }

        private void openSourcePetBankReleaseConfirm() {
            if (this.battleMenuIndex < 0 || this.battleMenuIndex >= this.session.pets.bank.size()) {
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state15 release ignored invalid selectedBankPet=" + this.battleMenuIndex + " bank=" + this.session.pets.bank.size());
                return;
            }
            PetState petState = this.session.pets.bank.get(this.battleMenuIndex);
            if (this.sourceReleaseProtectedPet(petState)) {
                this.text = TextBox.msgWarm("Th\u1ea7n th\u00fa kh\u00f4ng th\u1ec3 ph\u00f3ng sinh", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourcePetBankDepositMessageMode = 1;
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state15 release protected aq.c[0][species][22]==2 selectedBankPet=" + this.battleMenuIndex + " species=" + petState.speciesId + " -> msgwarm.ui f=2");
                return;
            }
            this.sourcePetBankReleaseConfirmMode = true;
            this.sourceReleaseConfirmVisible = true;
            this.sourceReleaseConfirmMessage = "B\u1ea1n mu\u1ed1n ph\u00f3ng sinh s\u1ee7ng v\u1eadt n\u00e0y?";
            this.sourceReleaseConfirmAction = "X\u00e1c nh\u1eadn";
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state15 release -> msgconfirm.ui f=1 selectedBankPet=" + this.battleMenuIndex + " species=" + petState.speciesId);
        }

        private void confirmSourcePetBankRelease() {
            PetManagementService.BankReleaseResult bankReleaseResult = this.petManagement.releaseFromBank(this.session.pets.bank, this.battleMenuIndex, this::sourceReleaseProtectedPet);
            this.sourceReleaseConfirmVisible = false;
            this.sourcePetBankReleaseConfirmMode = false;
            if (bankReleaseResult.outcome == PetManagementService.BankReleaseOutcome.PROTECTED) {
                this.text = TextBox.msgWarm("Th\u1ea7n th\u00fa kh\u00f4ng th\u1ec3 ph\u00f3ng sinh", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourcePetBankDepositMessageMode = 1;
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state15 release protected on confirm selectedBankPet=" + this.battleMenuIndex + " species=" + bankReleaseResult.speciesId);
                return;
            }
            if (bankReleaseResult.outcome == PetManagementService.BankReleaseOutcome.EMPTY_BANK || bankReleaseResult.outcome == PetManagementService.BankReleaseOutcome.INVALID_SELECTION) {
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state15 release ignored outcome=" + String.valueOf((Object)bankReleaseResult.outcome) + " selectedBankPet=" + this.battleMenuIndex + " bank=" + this.session.pets.bank.size());
                this.openSourcePetBankReleasePetstate();
                return;
            }
            this.battleMenuIndex = bankReleaseResult.selectedIndexAfter;
            this.session.story.trace().add("PORTED panel game.h.C state15 release confirm q.m(P[h][2]) q.q(h) selectedBankPet=" + bankReleaseResult.selectedIndexBefore + " species=" + bankReleaseResult.speciesId + " bank=" + (bankReleaseResult.bankSizeAfter + 1) + "->" + bankReleaseResult.bankSizeAfter);
            if (this.session.pets.bank.isEmpty()) {
                this.closeWorldPetstateDetailUi();
                this.sourcePetBankListMode = 0;
                ((VqsvPanelRuntime)this.session.runtime.ui).openSourceVillagePetBankFromWorld(this, this.session.world.worldEventActor);
                return;
            }
            this.openSourcePetBankReleasePetstate();
        }

        private void tickSourcePetBankDepositMessage() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    this.sourcePetBankDepositMessageMode = 0;
                    this.session.story.trace().add("PORTED panel game.h.C state7 close msgwarm.ui f=1->0 stay petstate.ui selectedPet=" + this.battleMenuIndex);
                }
            }
        }

        private void confirmPanelBagSpecialUse() {
            int n = this.panelBagSpecialUseId;
            PetItemService.SpecialItemResult specialItemResult = this.petItems.useSpecialItem(this.session.pets.roster, this.battleMenuIndex, this.session.inventory.specialRewards, n);
            if (specialItemResult.outcome == PetItemService.SpecialItemOutcome.INVALID_SELECTION) {
                this.beginPanelBagSpecialUseWarning("Kh\u00f4ng c\u00f3 s\u1ee7ng v\u1eadt", 2, "invalid selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (specialItemResult.outcome == PetItemService.SpecialItemOutcome.LEVEL_TOO_LOW) {
                this.beginPanelBagSpecialUseWarning("Ch\u1ec9 c\u00f3 th\u1ec3 cho 50 c\u1ea5p s\u1ee7ng v\u1eadt s\u1eed d\u1ee5ng", 2, "level=" + specialItemResult.petLevel + " selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (specialItemResult.outcome == PetItemService.SpecialItemOutcome.MISSING_REWARD) {
                this.beginPanelBagSpecialUseWarning("Kh\u00f4ng c\u00f3 \u0111\u1ee7 \u0111\u1ea1o c\u1ee5", 2, "missing stack specialId=" + n);
                return;
            }
            this.rebuildWorldPetstateRows();
            this.text = TextBox.msgWarm("S\u1eed d\u1ee5ng th\u00e0nh c\u00f4ng", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.panelBagSpecialUseMessageMode = 1;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.ab state19 success q.e(s,b)=true game.b.i(" + n + ") selectedPet=" + this.battleMenuIndex + " level=" + specialItemResult.petLevel + " specialUse=" + specialItemResult.specialUseBefore + "->" + specialItemResult.specialUseAfter + " stack=" + specialItemResult.stackBefore + "->" + specialItemResult.stackAfter + " msgwarm.ui f=1");
        }

        private void beginPanelBagSpecialUseWarning(String string, int n, String string2) {
            this.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.panelBagSpecialUseMessageMode = n;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.ab state19 msgwarm.ui f=" + n + " specialId=" + this.panelBagSpecialUseId + " reason=" + string2 + " message=" + string);
        }

        private void tickPanelBagSpecialUseMessage() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    if (this.panelBagSpecialUseMessageMode == 1) {
                        int n = this.panelBagSpecialUseId;
                        this.panelBagSpecialUseId = -1;
                        this.panelBagSpecialUseMessageMode = 0;
                        this.closeWorldPetstateDetailUi();
                        ((VqsvPanelRuntime)this.session.runtime.ui).returnToBagFromSpecialUseBack(this, n);
                        this.session.story.trace().add("PORTED/PARTIAL panel game.h.ab state19 close msgwarm.ui+petstate.ui f=1->0 return state8/bag.ui specialId=" + n + " selectedPet=" + this.battleMenuIndex);
                    } else {
                        this.session.story.trace().add("PORTED/PARTIAL panel game.h.ab state19 close msgwarm.ui f=2->0 stay petstate.ui specialId=" + this.panelBagSpecialUseId + " selectedPet=" + this.battleMenuIndex);
                        this.panelBagSpecialUseMessageMode = 0;
                    }
                }
            }
        }

        private void confirmPanelBagState17() {
            int n = this.panelBagState17ItemId;
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
            int n2 = battleItemRow == null ? -1 : battleItemRow.behavior;
            BattleUnit battleUnit = this.battleMenuIndex >= 0 && this.battleMenuIndex < this.session.pets.roster.size() ? PetBattleAdapter.toBattleUnit(this.session.pets.roster.get(this.battleMenuIndex), (byte)0, this.session.progression.badges) : null;
            PetItemService.BattleItemResult battleItemResult = this.petItems.useBattleItem(Scene.battleItemTarget(battleUnit), this.session.inventory.bagItems, n, n2, false);
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.NO_TARGET) {
                this.beginPanelBagState17Warning("S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng c\u00f3, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", 1, "invalid selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.TARGET_REJECTED) {
                this.beginPanelBagState17Warning(Scene.sourceItemChoiceWarning(battleItemResult.validation), 1, "game.b.x itemId=" + n + " validation=" + battleItemResult.validation + " selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.MISSING_ITEM) {
                this.beginPanelBagState17Warning("\u0110\u00e3 kh\u00f4ng c\u00f3 \u0111\u1ea1o n\u00e0y c\u1ee5, th\u1ec9nh mua s\u1eafm", 2, "q.b itemId=" + n + " qty=1 false selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.INVALID_ITEM || battleItemResult.outcome == PetItemService.BattleItemOutcome.FORBIDDEN || battleItemResult.outcome == PetItemService.BattleItemOutcome.UNSUPPORTED_BEHAVIOR) {
                this.beginPanelBagState17Warning("\u0110\u1ea1o c\u1ee5 n\u00e0y kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", 1, "unsupported behavior=" + n2 + " itemId=" + n);
                return;
            }
            BattlePetStateAdapter.persist(this.session.pets.roster.get(this.battleMenuIndex), battleUnit);
            this.openPanelBagState17Petstate(n);
            this.text = TextBox.msgWarm("Th\u00e0nh c\u00f4ng s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.panelBagState17MessageMode = 1;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.Z->bo state17 success game.b.w itemId=" + n + " behavior=" + n2 + " selectedPet=" + this.battleMenuIndex + " hp=" + battleItemResult.effect.hpBefore + "->" + battleItemResult.effect.hpAfter + " pp=" + battleItemResult.effect.ppBefore + "->" + battleItemResult.effect.ppAfter + " debuffs=" + battleItemResult.effect.debuffsBefore + "->" + battleItemResult.effect.debuffsAfter + " state6=" + battleItemResult.effect.sourceStateFlag + " remaining=" + battleItemResult.inventoryAfter + " e(c) refresh petstate.ui msgwarm.ui f=1");
        }

        private void beginPanelBagState17Warning(String string, int n, String string2) {
            this.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.panelBagState17MessageMode = n;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.Z->bo state17 msgwarm.ui f=" + n + " reason=" + string2 + " message=" + string);
        }

        private void tickPanelBagState17Message() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    int n = this.panelBagState17MessageMode;
                    if (n == 2) {
                        int n2 = this.panelBagState17ItemId;
                        this.panelBagState17ItemId = -1;
                        this.panelBagState17MessageMode = 0;
                        this.closeWorldPetstateDetailUi();
                        ((VqsvPanelRuntime)this.session.runtime.ui).returnToBagFromState17Back(this, n2);
                        this.session.story.trace().add("PORTED/PARTIAL panel game.h.Z->bo state17 close msgwarm.ui+petstate.ui f=2->0 return state8/bag.ui itemId=" + n2 + " selectedPet=" + this.battleMenuIndex);
                    } else {
                        this.session.story.trace().add("PORTED/PARTIAL panel game.h.Z->bo state17 close msgwarm.ui f=1->0 stay petstate.ui itemId=" + this.panelBagState17ItemId + " selectedPet=" + this.battleMenuIndex);
                        this.panelBagState17MessageMode = 0;
                    }
                }
            }
        }

        private void openSourcePetSettingFromPetstate() {
            EvolutionCandidate evolutionCandidate = VqsvSourceEvolutionRuntime.noticeForPet(this, this.battleMenuIndex);
            this.sourcePetSettingCount = evolutionCandidate == null || !evolutionCandidate.available() ? 6 : 7;
            this.sourcePetSettingIndex = Math.max(0, Math.min(this.sourcePetSettingIndex, this.sourcePetSettingCount - 1));
            this.keepSourcePetSettingSelectionVisible();
            this.sourcePetSettingVisible = true;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petstate confirm -> petsetting.ui f=1 c=" + this.sourcePetSettingIndex + " rows=" + this.sourcePetSettingCount + " evolutionKind=" + String.valueOf((Object)(evolutionCandidate == null ? EvolutionCandidate.Kind.NONE : evolutionCandidate.kind)) + " selectedPet=" + this.battleMenuIndex);
        }

        private void tickSourcePetSetting() {
            if (this.keyUp && this.sourcePetSettingIndex > 0) {
                --this.sourcePetSettingIndex;
                this.keepSourcePetSettingSelectionVisible();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting key=4100 c=" + this.sourcePetSettingIndex);
            } else if (this.keyDown && this.sourcePetSettingIndex < this.sourcePetSettingCount - 1) {
                ++this.sourcePetSettingIndex;
                this.keepSourcePetSettingSelectionVisible();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting key=8448 c=" + this.sourcePetSettingIndex);
            } else if (this.keyBack) {
                this.sourcePetSettingVisible = false;
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X back close petsetting.ui -> petstate.ui c=" + this.sourcePetSettingIndex);
            } else if (this.key0) {
                if (this.sourcePetSettingIndex == 0) {
                    this.openSourceItemChoiceFromPetSetting();
                    return;
                }
                if (this.sourcePetSettingIndex == 1) {
                    this.confirmSourcePetSettingActivePet();
                    return;
                }
                if (this.sourcePetSettingIndex == 2) {
                    this.openSourceEquipmentChoiceFromPetSetting();
                    return;
                }
                if (this.sourcePetSettingIndex == 3) {
                    this.openSourceReleaseConfirmFromPetSetting();
                    return;
                }
                if (this.sourcePetSettingIndex == 4) {
                    this.openSourceSkillUiFromPetSetting();
                    return;
                }
                if (this.sourcePetSettingIndex == 5) {
                    this.openQualityUpgradeFromPetSetting();
                    return;
                }
                if (this.sourcePetSettingIndex == 6 && this.sourcePetSettingCount == 7) {
                    this.openSourceEvolveUiFromPetSetting();
                    return;
                }
                this.session.story.trace().add("VERIFIED defensive-inert panel game.h.X petsetting confirm c=" + this.sourcePetSettingIndex + " action=" + this.sourcePetSettingActionLabel(this.sourcePetSettingIndex) + " unreachable outside validated row count");
            }
        }

        private void openQualityUpgradeFromPetSetting() {
            if (this.battleMenuIndex < 0 || this.battleMenuIndex >= this.session.pets.roster.size()) {
                return;
            }
            this.qualityUpgradeMain = this.session.pets.roster.get(this.battleMenuIndex);
            this.qualityUpgradeFodders[0] = null;
            this.qualityUpgradeFodders[1] = null;
            this.qualityUpgradeFocus = 0;
            this.qualityUpgradePhase = 0;
            this.qualityUpgradeTicks = 0;
            this.qualityUpgradeRateBasisPoints = 0;
            this.qualityUpgradeStatus = this.qualityUpgradeMain.quality >= 5 ? "Pet \u0111\u00e3 \u0111\u1ea1t ph\u1ea9m t\u1ed1i \u0111a" : "Ch\u1ecdn 1 ho\u1eb7c 2 Pet ph\u00f4i";
            this.qualityUpgradeResult = null;
            this.qualityUpgradePickerVisible = false;
            this.qualityUpgradeVisible = true;
            this.sourcePetSettingVisible = false;
            this.closeWorldPetstateDetailUi();
            this.session.story.trace().add("UNIFIED_DESIGN quality-upgrade open main=" + this.qualityUpgradeMain.speciesId + " quality=" + this.qualityUpgradeMain.quality);
        }

        private void tickQualityUpgrade() {
            if (this.qualityUpgradePhase == 1) {
                ++this.qualityUpgradeTicks;
                this.qualityUpgradeStatus = this.qualityUpgradeTicks < 4 ? "\u0110ang kh\u00f3a th\u1ebb n\u00e2ng ph\u1ea9m..." : (this.qualityUpgradeTicks < 10 ? "L\u00f5i n\u0103ng l\u01b0\u1ee3ng \u0111ang n\u1ea1p..." : "\u0110ang truy\u1ec1n ph\u1ea9m ch\u1ea5t...");
                if (this.qualityUpgradeTicks >= PetQualityUpgradeAssets.CHARGE_COMMIT_TICK) {
                    this.commitQualityUpgrade();
                }
                return;
            }
            if (this.qualityUpgradePhase == 2) {
                ++this.qualityUpgradeTicks;
                int n = PetQualityUpgradeAssets.resultDurationTicks(this.qualityUpgradeResult != null && this.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.SUCCESS);
                if (this.qualityUpgradeTicks >= n && this.qualityUpgradeResult != null) {
                    String string = this.qualityUpgradeStatus = this.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.SUCCESS ? "N\u00e2ng ph\u1ea9m th\u00e0nh c\u00f4ng!" : "N\u00e2ng ph\u1ea9m th\u1ea5t b\u1ea1i";
                }
                if (this.key0 && this.qualityUpgradeTicks >= n) {
                    this.closeQualityUpgradeToPetstate();
                }
                return;
            }
            if (this.qualityUpgradePickerVisible) {
                this.tickQualityUpgradePicker();
                return;
            }
            if (this.keyLeft) {
                this.qualityUpgradeFocus = (this.qualityUpgradeFocus + 2) % 3;
            } else if (this.keyRight) {
                this.qualityUpgradeFocus = (this.qualityUpgradeFocus + 1) % 3;
            } else if (this.keyBack) {
                this.closeQualityUpgradeToPetstate();
            } else if (this.key0) {
                if (this.qualityUpgradeFocus < 2) {
                    this.openQualityUpgradePicker(this.qualityUpgradeFocus);
                } else {
                    this.startQualityUpgradeAttempt();
                }
            }
        }

        private void openQualityUpgradePicker(int n) {
            this.qualityUpgradeFocus = Math.max(0, Math.min(1, n));
            this.rebuildQualityUpgradeCandidates();
            this.qualityUpgradePickerIndex = 0;
            this.qualityUpgradePickerScroll = 0;
            this.qualityUpgradePickerVisible = true;
            this.qualityUpgradeStatus = this.qualityUpgradeCandidates.isEmpty() ? "Kh\u00f4ng c\u00f3 Pet ph\u00f4i ph\u00f9 h\u1ee3p" : "Ch\u1ecdn Pet ph\u00f4i";
        }

        private void tickQualityUpgradePicker() {
            int n = this.qualityUpgradeCandidates.size();
            if (this.keyBack) {
                this.qualityUpgradePickerVisible = false;
                this.updateQualityUpgradeRate();
                return;
            }
            if (n == 0) {
                return;
            }
            if (this.keyUp) {
                this.qualityUpgradePickerIndex = (this.qualityUpgradePickerIndex + n - 1) % n;
            } else if (this.keyDown) {
                this.qualityUpgradePickerIndex = (this.qualityUpgradePickerIndex + 1) % n;
            } else if (this.key0) {
                this.qualityUpgradeFodders[this.qualityUpgradeFocus] = this.qualityUpgradeCandidates.get(this.qualityUpgradePickerIndex);
                this.qualityUpgradePickerVisible = false;
                this.updateQualityUpgradeRate();
                return;
            }
            if (this.qualityUpgradePickerIndex < this.qualityUpgradePickerScroll) {
                this.qualityUpgradePickerScroll = this.qualityUpgradePickerIndex;
            } else if (this.qualityUpgradePickerIndex >= this.qualityUpgradePickerScroll + 5) {
                this.qualityUpgradePickerScroll = this.qualityUpgradePickerIndex - 4;
            }
        }

        private void rebuildQualityUpgradeCandidates() {
            this.qualityUpgradeCandidates.clear();
            if (this.qualityUpgradeMain == null || this.qualityUpgradeMain.quality >= 5) {
                return;
            }
            for (int i = 1; i < this.session.pets.roster.size(); ++i) {
                this.addQualityUpgradeCandidate(new PetQualityUpgradeService.PetReference(PetQualityUpgradeService.Location.ROSTER, this.session.pets.roster.get(i)));
            }
            for (PetState petState : this.session.pets.bank) {
                this.addQualityUpgradeCandidate(new PetQualityUpgradeService.PetReference(PetQualityUpgradeService.Location.BANK, petState));
            }
        }

        private void addQualityUpgradeCandidate(PetQualityUpgradeService.PetReference petReference) {
            ArrayList<PetQualityUpgradeService.PetReference> arrayList = new ArrayList<PetQualityUpgradeService.PetReference>();
            int n = this.qualityUpgradeFocus == 0 ? 1 : 0;
            PetQualityUpgradeService.PetReference petReference2 = this.qualityUpgradeFodders[n];
            if (petReference2 != null) {
                arrayList.add(petReference2);
            }
            arrayList.add(petReference);
            PetQualityUpgradeService.Validation validation = this.petQualityUpgrade.validate(this.session.pets.roster, this.session.pets.bank, this.qualityUpgradeMain, arrayList, this::sourceReleaseProtectedPet);
            if (validation.valid) {
                this.qualityUpgradeCandidates.add(petReference);
            }
        }

        private List<PetQualityUpgradeService.PetReference> selectedQualityUpgradeFodders() {
            ArrayList<PetQualityUpgradeService.PetReference> arrayList = new ArrayList<PetQualityUpgradeService.PetReference>();
            if (this.qualityUpgradeFodders[0] != null) {
                arrayList.add(this.qualityUpgradeFodders[0]);
            }
            if (this.qualityUpgradeFodders[1] != null) {
                arrayList.add(this.qualityUpgradeFodders[1]);
            }
            return arrayList;
        }

        private void updateQualityUpgradeRate() {
            List<PetQualityUpgradeService.PetReference> list = this.selectedQualityUpgradeFodders();
            PetQualityUpgradeService.Validation validation = this.petQualityUpgrade.validate(this.session.pets.roster, this.session.pets.bank, this.qualityUpgradeMain, list, this::sourceReleaseProtectedPet);
            this.qualityUpgradeRateBasisPoints = validation.valid ? validation.rateBasisPoints : 0;
            this.qualityUpgradeStatus = validation.valid ? "S\u1eb5n s\u00e0ng n\u00e2ng ph\u1ea9m" : Scene.qualityUpgradeReason(validation.reason);
        }

        private void startQualityUpgradeAttempt() {
            List<PetQualityUpgradeService.PetReference> list = this.selectedQualityUpgradeFodders();
            PetQualityUpgradeService.Validation validation = this.petQualityUpgrade.validate(this.session.pets.roster, this.session.pets.bank, this.qualityUpgradeMain, list, this::sourceReleaseProtectedPet);
            if (!validation.valid) {
                this.qualityUpgradeRateBasisPoints = 0;
                this.qualityUpgradeStatus = Scene.qualityUpgradeReason(validation.reason);
                return;
            }
            this.qualityUpgradeRateBasisPoints = validation.rateBasisPoints;
            this.qualityUpgradeStatus = "\u0110ang kh\u00f3a th\u1ebb n\u00e2ng ph\u1ea9m...";
            this.qualityUpgradePhase = 1;
            this.qualityUpgradeTicks = 0;
        }

        private void commitQualityUpgrade() {
            int n = this.qualityUpgradeRandom.nextIntBounded("unified.quality-upgrade", 10000, this.session.story.trace());
            this.qualityUpgradeResult = this.petQualityUpgrade.attempt(this.session.pets.roster, this.session.pets.bank, this.session.inventory.equipmentItems, this.qualityUpgradeMain, this.selectedQualityUpgradeFodders(), this::sourceReleaseProtectedPet, n);
            if (this.qualityUpgradeResult.outcome == PetQualityUpgradeService.Outcome.INVALID) {
                this.qualityUpgradePhase = 0;
                this.qualityUpgradeTicks = 0;
                this.qualityUpgradeStatus = Scene.qualityUpgradeReason(this.qualityUpgradeResult.invalidReason);
                return;
            }
            this.qualityUpgradePhase = 2;
            this.qualityUpgradeTicks = 0;
            this.qualityUpgradeStatus = "\u0110ang m\u1edf kh\u00f3a ph\u1ea9m m\u1edbi...";
            this.session.story.trace().add("UNIFIED_DESIGN quality-upgrade result=" + String.valueOf((Object)this.qualityUpgradeResult.outcome) + " rate=" + this.qualityUpgradeResult.rateBasisPoints + " roll=" + this.qualityUpgradeResult.roll + " quality=" + this.qualityUpgradeResult.qualityBefore + "->" + this.qualityUpgradeResult.qualityAfter + " consumed=" + this.qualityUpgradeResult.consumedCount);
        }

        private void closeQualityUpgradeToPetstate() {
            PetState petState = this.qualityUpgradeMain;
            this.qualityUpgradeVisible = false;
            this.qualityUpgradePickerVisible = false;
            this.qualityUpgradePhase = 0;
            this.qualityUpgradeTicks = 0;
            int n = 0;
            for (int i = 0; i < this.session.pets.roster.size(); ++i) {
                if (this.session.pets.roster.get(i) != petState) continue;
                n = i;
                break;
            }
            this.battleMenuIndex = n;
            this.openWorldPetstate();
            this.battleMenuIndex = n;
            this.keepWorldPetstateSelectionVisible();
            this.rebuildWorldPetstateRows();
        }

        private static String qualityUpgradeReason(PetQualityUpgradeService.InvalidReason invalidReason) {
            if (invalidReason == null) {
                return "Kh\u00f4ng th\u1ec3 n\u00e2ng ph\u1ea9m";
            }
            switch (invalidReason) {
                case ALREADY_MAX_QUALITY: {
                    return "Pet \u0111\u00e3 \u0111\u1ea1t ph\u1ea9m t\u1ed1i \u0111a";
                }
                case NO_FODDER: {
                    return "H\u00e3y ch\u1ecdn \u00edt nh\u1ea5t 1 Pet ph\u00f4i";
                }
                case ACTIVE_PET: {
                    return "Pet \u0111ang xu\u1ea5t chi\u1ebfn kh\u00f4ng th\u1ec3 l\u00e0m ph\u00f4i";
                }
                case PROTECTED_PET: {
                    return "Pet b\u1ea3o h\u1ed9 kh\u00f4ng th\u1ec3 l\u00e0m ph\u00f4i";
                }
                case DIFFERENT_SPECIES_OR_FORM: {
                    return "Ph\u00f4i ph\u1ea3i c\u00f9ng species v\u00e0 h\u00ecnh th\u00e1i";
                }
                case FODDER_QUALITY_TOO_HIGH: {
                    return "Sao ph\u00f4i kh\u00f4ng \u0111\u01b0\u1ee3c cao h\u01a1n Pet ch\u00ednh";
                }
                case DUPLICATE_FODDER: {
                    return "Hai \u00f4 kh\u00f4ng th\u1ec3 d\u00f9ng c\u00f9ng m\u1ed9t Pet";
                }
                case FODDER_QUALITY_MISMATCH: {
                    return "Hai Pet ph\u00f4i ph\u1ea3i c\u00f9ng s\u1ed1 sao";
                }
            }
            return "Kh\u00f4ng th\u1ec3 n\u00e2ng ph\u1ea9m v\u1edbi l\u1ef1a ch\u1ecdn n\u00e0y";
        }

        private void clickQualityUpgrade(int n, int n2) {
            if (this.qualityUpgradePhase == 1) {
                return;
            }
            if (this.qualityUpgradePhase == 2) {
                if (Scene.sourceLeftSoftkeyHit(n, n2)) {
                    this.key0 = true;
                }
                return;
            }
            if (Scene.sourceRightSoftkeyHit(n, n2)) {
                this.keyBack = true;
                return;
            }
            if (!this.qualityUpgradePickerVisible && Scene.sourceLeftSoftkeyHit(n, n2)) {
                if (this.qualityUpgradeFocus == 2) {
                    this.qualityUpgradeFocus = 0;
                }
                this.key0 = true;
                return;
            }
            if (this.qualityUpgradePickerVisible) {
                int n3 = this.qualityUpgradeCandidateIndexAt(n, n2);
                if (n3 >= 0) {
                    this.qualityUpgradePickerIndex = n3;
                    this.key0 = true;
                }
                return;
            }
            if (n >= 8 && n <= 68 && n2 >= 74 && n2 <= 180) {
                this.qualityUpgradeFocus = 0;
                this.key0 = true;
            } else if (n >= 172 && n <= 232 && n2 >= 74 && n2 <= 180) {
                this.qualityUpgradeFocus = 1;
                this.key0 = true;
            } else if (n >= 70 && n <= 170 && n2 >= 249 && n2 <= 281) {
                this.qualityUpgradeFocus = 2;
                this.key0 = true;
            }
        }

        private void hoverQualityUpgrade(int n, int n2) {
            if (this.qualityUpgradePhase != 0) {
                return;
            }
            if (this.qualityUpgradePickerVisible) {
                int n3 = this.qualityUpgradeCandidateIndexAt(n, n2);
                if (n3 >= 0) {
                    this.qualityUpgradePickerIndex = n3;
                }
                return;
            }
            if (n >= 8 && n <= 68 && n2 >= 74 && n2 <= 180) {
                this.qualityUpgradeFocus = 0;
            } else if (n >= 172 && n <= 232 && n2 >= 74 && n2 <= 180) {
                this.qualityUpgradeFocus = 1;
            } else if (n >= 70 && n <= 170 && n2 >= 249 && n2 <= 281) {
                this.qualityUpgradeFocus = 2;
            }
        }

        private int qualityUpgradeCandidateIndexAt(int n, int n2) {
            if (n < 12 || n > 228 || n2 < 82 || n2 >= 252) {
                return -1;
            }
            int n3 = (n2 - 82) / 34;
            int n4 = this.qualityUpgradePickerScroll + n3;
            return n3 < 5 && n4 < this.qualityUpgradeCandidates.size() ? n4 : -1;
        }

        private void openSourceEvolveUiFromPetSetting() {
            EvolutionCandidate evolutionCandidate = VqsvSourceEvolutionRuntime.noticeForPet(this, this.battleMenuIndex);
            if (evolutionCandidate == null || !evolutionCandidate.available()) {
                this.session.story.trace().add("VERIFIED defensive-inert panel game.h.X petsetting c=6 ignored no source R selectedPet=" + this.battleMenuIndex + " rows=" + this.sourcePetSettingCount);
                return;
            }
            this.sourcePetSettingVisible = false;
            this.closeWorldPetstateDetailUi();
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=6 o.m(); bg(); label=" + this.sourcePetSettingEvolutionLabel() + " selectedPet=" + this.battleMenuIndex + " species=" + evolutionCandidate.currentSpeciesId + " target=" + evolutionCandidate.targetSpeciesId + " kind=" + String.valueOf((Object)evolutionCandidate.kind));
            this.openSourceEvolveUi(this.battleMenuIndex);
        }

        private void confirmSourcePetSettingActivePet() {
            PetManagementService.ActivePetResult activePetResult = this.petManagement.selectActivePet(this.session.pets.roster, this.battleMenuIndex, this::sourcePetLiving);
            if (activePetResult.outcome == PetManagementService.ActivePetOutcome.INVALID_SELECTION) {
                this.sourcePetSettingVisible = false;
                this.openWorldPetstate();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=1 ignored invalid selectedPet=" + this.battleMenuIndex + " pets=" + this.session.pets.roster.size());
                return;
            }
            if (activePetResult.outcome == PetManagementService.ActivePetOutcome.NOT_LIVING) {
                this.sourcePetSettingVisible = false;
                this.sourcePetSettingActiveWarningMode = 1;
                this.battleMenuIndex = activePetResult.selectedIndexAfter;
                this.openWorldPetstate();
                this.text = TextBox.msgWarm("S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng th\u1ec3 tham chi\u1ebfn", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.session.story.trace().add("PORTED panel game.h.X petsetting c=1 !q.z[b].S() -> msgwarm.ui f=2 close petsetting.ui b=0 selectedPetDead=true");
                return;
            }
            if (activePetResult.outcome == PetManagementService.ActivePetOutcome.ALREADY_ACTIVE) {
                this.sourcePetSettingVisible = false;
                this.sourcePetSettingActiveWarningMode = 2;
                this.battleMenuIndex = activePetResult.selectedIndexAfter;
                this.openWorldPetstate();
                this.text = TextBox.msgWarm("S\u1ee7ng v\u1eadt n\u00e0y \u0111\u00e3 xu\u1ea5t chi\u1ebfn", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.session.story.trace().add("PORTED panel game.h.X petsetting c=1 b==0 -> msgwarm.ui f=2 close petsetting.ui already deployed");
                return;
            }
            this.battleMenuIndex = activePetResult.selectedIndexAfter;
            this.sourcePetSettingIndex = 0;
            this.sourcePetSettingVisible = false;
            this.openWorldPetstate();
            this.session.story.trace().add("PORTED panel game.h.X petsetting c=1 game.g.p move selected to front selectedIndex=" + activePetResult.selectedIndexBefore + " species=" + activePetResult.speciesId + " f=0 b=0 refresh petstate.ui close petsetting.ui");
        }

        private void tickSourcePetSettingActiveWarningMessage() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    int n = this.sourcePetSettingActiveWarningMode;
                    this.sourcePetSettingActiveWarningMode = 0;
                    this.openWorldPetstate();
                    this.session.story.trace().add("PORTED panel game.h.X petsetting c=1 msgwarm key=131104 close msgwarm.ui f=2->0 mode=" + n + " return petstate.ui selectedPet=" + this.battleMenuIndex);
                }
            }
        }

        private void openSourceReleaseConfirmFromPetSetting() {
            PetManagementService.ReleasePreparation releasePreparation = this.petManagement.prepareRelease(this.session.pets.roster, this.battleMenuIndex, this::sourceReleaseProtectedPet);
            if (releasePreparation.outcome == PetManagementService.ReleasePreparationOutcome.INVALID_SELECTION) {
                this.sourcePetSettingVisible = false;
                this.openWorldPetstate();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=3 release ignored invalid selectedPet=" + this.battleMenuIndex + " pets=" + this.session.pets.roster.size());
                return;
            }
            if (releasePreparation.outcome == PetManagementService.ReleasePreparationOutcome.PROTECTED) {
                this.sourcePetSettingVisible = false;
                this.sourceReleaseConfirmVisible = false;
                this.sourceReleaseWarningMode = 2;
                this.text = TextBox.msgWarm("Th\u1ea7n th\u00fa kh\u00f4ng th\u1ec3 ph\u00f3ng sinh", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=3 protected aq.c[0][species][22]==2 -> msgwarm.ui f=3 close petsetting.ui selectedPet=" + this.battleMenuIndex + " species=" + releasePreparation.speciesId);
                return;
            }
            this.sourceReleaseConfirmVisible = true;
            this.sourceReleaseConfirmMessage = "B\u1ea1n mu\u1ed1n ph\u00f3ng sinh s\u1ee7ng v\u1eadt n\u00e0y?";
            this.sourceReleaseConfirmAction = "X\u00e1c nh\u1eadn";
            this.sourcePetSettingVisible = false;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=3 -> msgconfirm.ui f=2 close petsetting.ui message=Ban muon phong sinh sung vat nay? selectedPet=" + this.battleMenuIndex + " mutation=confirm-path-ported");
        }

        private void tickSourceReleaseConfirm() {
            if (this.keyBack) {
                this.sourceReleaseConfirmVisible = false;
                if (this.sourcePetBankReleaseConfirmMode) {
                    this.sourcePetBankReleaseConfirmMode = false;
                    this.openSourcePetBankReleasePetstate();
                    this.session.story.trace().add("PORTED/PARTIAL panel game.h.C state15 release msgconfirm key=786432 close msgconfirm.ui f=1->0 return bank petstate.ui selectedBankPet=" + this.battleMenuIndex);
                } else {
                    this.openWorldPetstate();
                    this.session.story.trace().add("PORTED/PARTIAL panel game.h.X release msgconfirm key=786432 close msgconfirm.ui f=2->0 return petstate.ui selectedPet=" + this.battleMenuIndex);
                }
            } else if (this.key0) {
                if (this.sourcePetBankReleaseConfirmMode) {
                    this.confirmSourcePetBankRelease();
                } else {
                    this.confirmSourceReleasePet();
                }
            }
        }

        private void confirmSourceReleasePet() {
            PetManagementService.ReleaseResult releaseResult = this.petManagement.confirmRelease(this.session.pets.roster, this.session.inventory.equipmentItems, this.battleMenuIndex, this::sourceReleaseProtectedPet, this::sourcePetLiving);
            if (releaseResult.outcome == PetManagementService.ReleaseOutcome.INVALID_SELECTION) {
                this.sourceReleaseConfirmVisible = false;
                this.openWorldPetstate();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X release msgconfirm key=131072 ignored invalid selectedPet=" + this.battleMenuIndex + " pets=" + this.session.pets.roster.size());
                return;
            }
            if (releaseResult.outcome == PetManagementService.ReleaseOutcome.PROTECTED) {
                this.sourceReleaseConfirmVisible = false;
                this.sourceReleaseWarningMode = 2;
                this.text = TextBox.msgWarm("Th\u1ea7n th\u00fa kh\u00f4ng th\u1ec3 ph\u00f3ng sinh", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.session.story.trace().add("PORTED panel game.h.X release confirm revalidated protected selectedPet=" + this.battleMenuIndex + " species=" + releaseResult.removedSpeciesId + " -> msgwarm.ui f=3");
                return;
            }
            if (releaseResult.outcome == PetManagementService.ReleaseOutcome.LAST_LIVING) {
                this.sourceReleaseConfirmVisible = false;
                this.sourceReleaseWarningMode = 1;
                this.text = TextBox.msgWarm("Ba l\u00f4 ph\u1ea3i l\u01b0u \u00edt nh\u1ea5t 1 s\u1ee7ng v\u1eadt", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X release msgconfirm key=131072 q.o(selectedPet)=false -> msgwarm.ui f=3 close msgconfirm.ui selectedPet=" + this.battleMenuIndex + " pets=" + this.session.pets.roster.size());
                return;
            }
            this.battleMenuIndex = releaseResult.selectedIndexAfter;
            this.sourceReleaseConfirmVisible = false;
            this.openWorldPetstate();
            this.session.story.trace().add("PORTED panel game.h.X release msgconfirm key=131072 q.o(selectedPet)=true game.g.l equipmentId=" + releaseResult.removedEquipmentId + " game.g.m remove selected species=" + releaseResult.removedSpeciesId + " refresh petstate.ui close msgconfirm.ui selectedPet=" + this.battleMenuIndex + " pets=" + this.session.pets.roster.size());
        }

        private void tickSourceReleaseWarningMessage() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    int n = this.sourceReleaseWarningMode;
                    this.sourceReleaseWarningMode = 0;
                    this.openWorldPetstate();
                    this.session.story.trace().add("PORTED/PARTIAL panel game.h.X release msgwarm key=131104 close msgwarm.ui f=3->0 mode=" + n + " return petstate.ui selectedPet=" + this.battleMenuIndex);
                }
            }
        }

        private boolean sourcePetLiving(PetState petState) {
            if (petState == null) {
                return false;
            }
            return PetSourceAdapter.ensureCurrentHp(petState) > 0;
        }

        private boolean sourceReleaseProtectedPet(PetState petState) {
            if (petState == null) {
                return false;
            }
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
            return battleSpeciesRow != null && battleSpeciesRow.releaseProtected();
        }

        private void openSourceEquipmentChoiceFromPetSetting() {
            this.sourceEquipmentChoiceIndex = Scene.clampSourceChoiceIndex(this.sourceEquipmentChoiceIndex, this.sourceEquipmentChoiceSize());
            this.sourceEquipmentChoiceScroll = Scene.clampSourceChoiceScroll(this.sourceEquipmentChoiceScroll, this.sourceEquipmentChoiceIndex, this.sourceEquipmentChoiceSize());
            this.sourceEquipmentChoiceVisible = true;
            this.sourcePetSettingVisible = false;
            this.closeWorldPetstateDetailUi();
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=2 -> choice.ui f=2 r=0 close petsetting.ui+petstate.ui title=Vat pham trang suc subtitle=Trang thai q.L-mapped rows=" + this.sourceEquipmentChoiceSize() + " selectedPet=" + this.battleMenuIndex + " petEquipment=" + this.selectedSourceEquipmentId());
        }

        private void tickSourceEquipmentChoice() {
            int n = this.sourceEquipmentChoiceSize();
            if (this.keyUp && n > 0) {
                --this.sourceEquipmentChoiceIndex;
                if (this.sourceEquipmentChoiceIndex < 0) {
                    this.sourceEquipmentChoiceIndex = n - 1;
                    this.sourceEquipmentChoiceScroll = Math.max(0, n - 5);
                } else if (this.sourceEquipmentChoiceIndex < this.sourceEquipmentChoiceScroll) {
                    this.sourceEquipmentChoiceScroll = this.sourceEquipmentChoiceIndex;
                }
                this.sourceEquipmentChoiceScroll = Scene.clampSourceChoiceScroll(this.sourceEquipmentChoiceScroll, this.sourceEquipmentChoiceIndex, n);
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui equipment key=4100 h=" + this.sourceEquipmentChoiceIndex + " w=" + this.sourceEquipmentChoiceScroll);
            } else if (this.keyDown && n > 0) {
                ++this.sourceEquipmentChoiceIndex;
                if (this.sourceEquipmentChoiceIndex >= n) {
                    this.sourceEquipmentChoiceIndex = 0;
                    this.sourceEquipmentChoiceScroll = 0;
                } else if (this.sourceEquipmentChoiceIndex >= this.sourceEquipmentChoiceScroll + 5) {
                    ++this.sourceEquipmentChoiceScroll;
                }
                this.sourceEquipmentChoiceScroll = Scene.clampSourceChoiceScroll(this.sourceEquipmentChoiceScroll, this.sourceEquipmentChoiceIndex, n);
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui equipment key=8448 h=" + this.sourceEquipmentChoiceIndex + " w=" + this.sourceEquipmentChoiceScroll);
            } else if (this.keyBack) {
                this.sourceEquipmentChoiceVisible = false;
                this.openWorldPetstate();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui equipment key=262144 e(b) refresh petstate.ui close choice.ui selectedPet=" + this.battleMenuIndex);
            } else if (this.key0) {
                this.confirmSourceEquipmentChoice();
            }
        }

        private void confirmSourceEquipmentChoice() {
            int n = this.sourceEquipmentChoiceItemIdAt(this.sourceEquipmentChoiceIndex);
            UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().byRuntime(UnifiedItemInventoryKind.EQUIPMENT, n);
            if (unifiedItemRecord != null && !unifiedItemRecord.mechanicsImplemented) {
                this.text = TextBox.msgWarm("Ch\u1ee9c n\u0103ng c\u1ee7a v\u1eadt ph\u1ea9m n\u00e0y ch\u01b0a \u0111\u01b0\u1ee3c m\u1edf.", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceEquipmentChoiceMessageMode = 3;
                this.session.story.trace().add("UNIFIED_ITEM feature-not-open route=pet-equipment stableKey=" + unifiedItemRecord.stableKey + " mechanic=" + unifiedItemRecord.mechanicKey + " runtimeId=" + unifiedItemRecord.runtimeId + " mutation=zero");
                return;
            }
            PetManagementService.EquipmentResult equipmentResult = this.petManagement.selectEquipment(this.session.pets.roster, this.session.inventory.equipmentItems, this.battleMenuIndex, n);
            if (equipmentResult.outcome == PetManagementService.EquipmentOutcome.INVALID_SELECTION) {
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui equipment confirm ignored q.L emptyOrNoPet h=" + this.sourceEquipmentChoiceIndex + " selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (equipmentResult.outcome == PetManagementService.EquipmentOutcome.UNEQUIPPED) {
                this.text = TextBox.msgWarm("Th\u00e0nh c\u00f4ng d\u1ee1 xu\u1ed1ng", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceEquipmentChoiceMessageMode = 3;
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui equipment success game.g.l itemId=" + n + " pet=" + this.battleMenuIndex + " message=Thanh cong do xuong f=3 keep choice.ui until confirm");
                return;
            }
            this.text = TextBox.msgWarm("Th\u00e0nh c\u00f4ng mang theo", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.sourceEquipmentChoiceMessageMode = 3;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui equipment success game.g.f itemId=" + n + " pet=" + this.battleMenuIndex + " oldEquipment=" + equipmentResult.previousEquipmentId + " previousPet=" + equipmentResult.previousPetIndex + " message=Thanh cong mang theo f=3 keep choice.ui until confirm");
        }

        private void tickSourceEquipmentChoiceMessage() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    this.sourceEquipmentChoiceVisible = false;
                    this.openWorldPetstate();
                    this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui equipment close msgwarm.ui f=3->2 refresh petstate.ui close choice.ui selectedPet=" + this.battleMenuIndex);
                    this.sourceEquipmentChoiceMessageMode = 0;
                }
            }
        }

        private int sourcePetEquipmentId(PetState petState) {
            if (petState == null) {
                return -1;
            }
            return petState.heldEquipmentId;
        }

        private void openSourceItemChoiceFromPetSetting() {
            this.sourceItemChoiceIndex = Scene.clampSourceChoiceIndex(this.sourceItemChoiceIndex, this.sourceItemChoiceSize());
            this.sourceItemChoiceScroll = Scene.clampSourceChoiceScroll(this.sourceItemChoiceScroll, this.sourceItemChoiceIndex, this.sourceItemChoiceSize());
            this.sourceItemChoiceVisible = true;
            this.sourcePetSettingVisible = false;
            this.closeWorldPetstateDetailUi();
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=0 -> choice.ui f=2 r=0 close petsetting.ui+petstate.ui title=Dao cu subtitle=So luong q.J-mapped rows=" + this.sourceItemChoiceSize() + " selectedPet=" + this.battleMenuIndex);
        }

        private void tickSourceItemChoice() {
            int n = this.sourceItemChoiceSize();
            if (this.keyUp && n > 0) {
                --this.sourceItemChoiceIndex;
                if (this.sourceItemChoiceIndex < 0) {
                    this.sourceItemChoiceIndex = n - 1;
                    this.sourceItemChoiceScroll = Math.max(0, n - 5);
                } else if (this.sourceItemChoiceIndex < this.sourceItemChoiceScroll) {
                    this.sourceItemChoiceScroll = this.sourceItemChoiceIndex;
                }
                this.sourceItemChoiceScroll = Scene.clampSourceChoiceScroll(this.sourceItemChoiceScroll, this.sourceItemChoiceIndex, n);
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item key=4100 r=" + this.sourceItemChoiceIndex + " w=" + this.sourceItemChoiceScroll);
            } else if (this.keyDown && n > 0) {
                ++this.sourceItemChoiceIndex;
                if (this.sourceItemChoiceIndex >= n) {
                    this.sourceItemChoiceIndex = 0;
                    this.sourceItemChoiceScroll = 0;
                } else if (this.sourceItemChoiceIndex >= this.sourceItemChoiceScroll + 5) {
                    ++this.sourceItemChoiceScroll;
                }
                this.sourceItemChoiceScroll = Scene.clampSourceChoiceScroll(this.sourceItemChoiceScroll, this.sourceItemChoiceIndex, n);
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item key=8448 r=" + this.sourceItemChoiceIndex + " w=" + this.sourceItemChoiceScroll);
            } else if (this.keyBack) {
                this.sourceItemChoiceVisible = false;
                this.openWorldPetstate();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item key=262144 e(b) refresh petstate.ui close choice.ui selectedPet=" + this.battleMenuIndex);
            } else if (this.key0) {
                this.confirmSourceItemChoice();
            }
        }

        private void confirmSourceItemChoice() {
            int n = this.sourceItemChoiceItemIdAt(this.sourceItemChoiceIndex);
            BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
            int n2 = battleItemRow == null ? -1 : battleItemRow.behavior;
            BattleUnit battleUnit = this.battleMenuIndex >= 0 && this.battleMenuIndex < this.session.pets.roster.size() ? PetBattleAdapter.toBattleUnit(this.session.pets.roster.get(this.battleMenuIndex), (byte)0, this.session.progression.badges) : null;
            PetItemService.BattleItemResult battleItemResult = this.petItems.useBattleItem(Scene.battleItemTarget(battleUnit), this.session.inventory.bagItems, n, n2, n == 13 || n == 14);
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.INVALID_ITEM) {
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item confirm ignored q.J empty selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.FORBIDDEN) {
                this.beginSourceItemChoiceWarning("\u0110\u1ea1o c\u1ee5 n\u00e0y kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", 3, "source forbidden itemId=" + n);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.NO_TARGET) {
                this.beginSourceItemChoiceWarning("S\u1ee7ng v\u1eadt n\u00e0y kh\u00f4ng c\u00f3, kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", 3, "invalid selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.TARGET_REJECTED) {
                this.beginSourceItemChoiceWarning(Scene.sourceItemChoiceWarning(battleItemResult.validation), 3, "game.b.x itemId=" + n + " validation=" + battleItemResult.validation + " selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.MISSING_ITEM) {
                this.beginSourceItemChoiceWarning("\u0110\u00e3 kh\u00f4ng c\u00f3 \u0111\u1ea1o n\u00e0y c\u1ee5, th\u1ec9nh mua s\u1eafm", 3, "missing-count itemId=" + n);
                return;
            }
            if (battleItemResult.outcome == PetItemService.BattleItemOutcome.UNSUPPORTED_BEHAVIOR) {
                this.beginSourceItemChoiceWarning("\u0110\u1ea1o c\u1ee5 n\u00e0y kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng", 3, "unsupported behavior=" + n2 + " itemId=" + n);
                return;
            }
            BattlePetStateAdapter.persist(this.session.pets.roster.get(this.battleMenuIndex), battleUnit);
            this.sourceItemChoiceVisible = false;
            this.openWorldPetstate();
            this.text = TextBox.msgWarm("Th\u00e0nh c\u00f4ng s\u1eed d\u1ee5ng \u0111\u1ea1o c\u1ee5", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.sourceItemChoiceMessageMode = 4;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item success game.b.w itemId=" + n + " behavior=" + n2 + " selectedPet=" + this.battleMenuIndex + " hp=" + battleItemResult.effect.hpBefore + "->" + battleItemResult.effect.hpAfter + " pp=" + battleItemResult.effect.ppBefore + "->" + battleItemResult.effect.ppAfter + " debuffs=" + battleItemResult.effect.debuffsBefore + "->" + battleItemResult.effect.debuffsAfter + " state6=" + battleItemResult.effect.sourceStateFlag + " remaining=" + battleItemResult.inventoryAfter + " close choice.ui refresh petstate.ui f=4");
        }

        private void beginSourceItemChoiceWarning(String string, int n, String string2) {
            this.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.sourceItemChoiceMessageMode = n;
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item msgwarm f=" + n + " reason=" + string2 + " message=" + string);
        }

        private void tickSourceItemChoiceMessage() {
            if (this.text != null && this.text.readyForKey && this.key0) {
                this.text.confirm();
                if (this.text.disposed) {
                    this.text = null;
                    if (this.sourceItemChoiceMessageMode == 3) {
                        this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item close msgwarm.ui f=3->2 return choice.ui");
                    } else if (this.sourceItemChoiceMessageMode == 4) {
                        this.session.story.trace().add("PORTED/PARTIAL panel game.h.X choice.ui item close msgwarm.ui f=4->0 stay petstate.ui");
                    }
                    this.sourceItemChoiceMessageMode = 0;
                }
            }
        }

        private static String sourceItemChoiceWarning(int n) {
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
            return "\u0110\u1ea1o c\u1ee5 n\u00e0y kh\u00f4ng th\u1ec3 s\u1eed d\u1ee5ng";
        }

        private static PetItemService.BattleItemTarget battleItemTarget(final BattleUnit battleUnit) {
            if (battleUnit == null) {
                return null;
            }
            return new PetItemService.BattleItemTarget(){

                @Override
                public int validateBattleItem(int n) {
                    return battleUnit.validateBattleItem(n);
                }

                @Override
                public PetItemService.BattleItemEffect applyBattleItem(int n) {
                    BattleItemUseResult battleItemUseResult = battleUnit.applyBattleItem(n);
                    return new PetItemService.BattleItemEffect(battleItemUseResult.hpBefore, battleItemUseResult.hpAfter, battleItemUseResult.ppBefore, battleItemUseResult.ppAfter, battleItemUseResult.debuffsBefore, battleItemUseResult.debuffsAfter, battleItemUseResult.sourceStateFlag);
                }
            };
        }

        VqsvChoiceUiView sourceItemChoiceView() {
            ArrayList<String> arrayList = new ArrayList<String>();
            ArrayList<String> arrayList2 = new ArrayList<String>();
            ArrayList<String> arrayList3 = new ArrayList<String>();
            ArrayList<Integer> arrayList4 = new ArrayList<Integer>();
            ArrayList<Integer> arrayList5 = new ArrayList<Integer>();
            ArrayList<String> arrayList6 = new ArrayList<String>();
            for (BagItemState bagItemState : this.sourceItemChoiceRows()) {
                ItemDefinition itemDefinition = VqsvSourceOps.sourceItem(bagItemState.id);
                arrayList.add(itemDefinition.name);
                arrayList2.add(String.valueOf(bagItemState.count));
                arrayList3.add(itemDefinition.description);
                arrayList4.add(bagItemState.id);
                arrayList5.add(itemDefinition.iconCell);
                arrayList6.add(itemDefinition.iconResource);
            }
            return VqsvChoiceUiView.battle("\u0110\u1ea1o c\u1ee5", "S\u1ed1 l\u01b0\u1ee3ng", "S\u1eed d\u1ee5ng", arrayList, arrayList2, arrayList3, arrayList4, arrayList5, arrayList6, this.sourceItemChoiceIndex, this.sourceItemChoiceScroll).withAlternateSoftkeys("S\u1eed d\u1ee5ng").withSourceCursor(this.sourceItemChoiceIndex, this.sourceItemChoiceScroll);
        }

        int sourceItemChoiceSize() {
            return this.sourceItemChoiceRows().size();
        }

        int sourceItemChoiceItemIdAt(int n) {
            List<BagItemState> list = this.sourceItemChoiceRows();
            if (n < 0 || n >= list.size()) {
                return -1;
            }
            return list.get((int)n).id;
        }

        private List<BagItemState> sourceItemChoiceRows() {
            ArrayList<BagItemState> arrayList = new ArrayList<BagItemState>();
            for (BagItemState bagItemState2 : this.session.inventory.bagItems.values()) {
                if (bagItemState2.bagChannel == 0 || bagItemState2.count <= 0) continue;
                arrayList.add(bagItemState2);
            }
            arrayList.sort(Comparator.comparingInt(bagItemState -> bagItemState.id));
            return arrayList;
        }

        VqsvChoiceUiView sourceEquipmentChoiceView() {
            ArrayList<String> arrayList = new ArrayList<String>();
            ArrayList<String> arrayList2 = new ArrayList<String>();
            ArrayList<String> arrayList3 = new ArrayList<String>();
            ArrayList<Integer> arrayList4 = new ArrayList<Integer>();
            ArrayList<Integer> arrayList5 = new ArrayList<Integer>();
            ArrayList<String> arrayList6 = new ArrayList<String>();
            for (EquipmentState equipmentState : this.sourceEquipmentChoiceRows()) {
                ItemDefinition itemDefinition = VqsvSourceOps.sourceEquipmentItem(equipmentState.id);
                arrayList.add(itemDefinition.name);
                arrayList2.add(this.sourceEquipmentStatusText(equipmentState));
                arrayList3.add(itemDefinition.description);
                arrayList4.add(equipmentState.id);
                arrayList5.add(itemDefinition.iconCell);
                arrayList6.add(itemDefinition.iconResource);
            }
            return VqsvChoiceUiView.battle("V\u1eadt ph\u1ea9m trang s\u1ee9c", "Tr\u1ea1ng th\u00e1i", this.sourceEquipmentActionText(), arrayList, arrayList2, arrayList3, arrayList4, arrayList5, arrayList6, this.sourceEquipmentChoiceIndex, this.sourceEquipmentChoiceScroll).withAlternateSoftkeys(this.sourceEquipmentActionText()).withSourceCursor(this.sourceEquipmentChoiceIndex, this.sourceEquipmentChoiceScroll);
        }

        int sourceEquipmentChoiceSize() {
            return this.sourceEquipmentChoiceRows().size();
        }

        int sourceEquipmentChoiceItemIdAt(int n) {
            List<EquipmentState> list = this.sourceEquipmentChoiceRows();
            if (n < 0 || n >= list.size()) {
                return -1;
            }
            return list.get((int)n).id;
        }

        private List<EquipmentState> sourceEquipmentChoiceRows() {
            return new ArrayList<EquipmentState>(this.session.inventory.equipmentItems);
        }

        private String sourceEquipmentStatusText(EquipmentState equipmentState) {
            if (equipmentState == null) {
                return "";
            }
            if (this.selectedSourceEquipmentId() == equipmentState.id) {
                return "\u0110\u00e3 mang theo";
            }
            return VqsvSourceOps.sourceEquipmentEquipped(equipmentState) ? "B\u1ecb mang theo" : "";
        }

        private String sourceEquipmentActionText() {
            int n = this.sourceEquipmentChoiceItemIdAt(this.sourceEquipmentChoiceIndex);
            return n >= 0 && this.selectedSourceEquipmentId() == n ? "D\u1ee1 xu\u1ed1ng" : "Mang theo";
        }

        int selectedSourceEquipmentId() {
            if (this.battleMenuIndex < 0 || this.battleMenuIndex >= this.session.pets.roster.size()) {
                return -1;
            }
            return this.sourcePetEquipmentId(this.session.pets.roster.get(this.battleMenuIndex));
        }

        private static int clampSourceChoiceIndex(int n, int n2) {
            if (n2 <= 0) {
                return 0;
            }
            return Math.max(0, Math.min(n2 - 1, n));
        }

        private static int clampSourceChoiceScroll(int n, int n2, int n3) {
            int n4 = Math.max(0, n3 - 5);
            int n5 = Math.max(0, Math.min(n4, n));
            if (n2 < n5) {
                n5 = n2;
            } else if (n2 >= n5 + 5) {
                n5 = n2 - 4;
            }
            return Math.max(0, Math.min(n4, n5));
        }

        private void mouseWheelSourceItemChoice(int n) {
            int n2 = this.sourceItemChoiceSize();
            if (n2 <= 0) {
                return;
            }
            int n3 = Math.max(0, n2 - 5);
            if (n3 <= 0) {
                int n4 = this.sourceItemChoiceIndex;
                this.sourceItemChoiceIndex = Math.max(0, Math.min(n2 - 1, this.sourceItemChoiceIndex + n));
                if (this.sourceItemChoiceIndex != n4) {
                    this.session.story.trace().add("PC_QOL mouse wheel choice.ui item selection r=" + this.sourceItemChoiceIndex + " size=" + n2);
                }
                return;
            }
            int n5 = this.sourceItemChoiceScroll;
            int n6 = this.sourceItemChoiceIndex;
            this.sourceItemChoiceScroll = Math.max(0, Math.min(n3, this.sourceItemChoiceScroll + n));
            this.sourceItemChoiceIndex = Scene.clampIndexIntoVisible(this.sourceItemChoiceIndex, this.sourceItemChoiceScroll, n2, 5);
            if (this.sourceItemChoiceScroll != n5 || this.sourceItemChoiceIndex != n6) {
                this.session.story.trace().add("PC_QOL mouse wheel choice.ui item scrollbar r=" + this.sourceItemChoiceIndex + " w=" + this.sourceItemChoiceScroll);
            }
        }

        private void mouseWheelSourceEquipmentChoice(int n) {
            int n2 = this.sourceEquipmentChoiceSize();
            if (n2 <= 0) {
                return;
            }
            int n3 = Math.max(0, n2 - 5);
            if (n3 <= 0) {
                int n4 = this.sourceEquipmentChoiceIndex;
                this.sourceEquipmentChoiceIndex = Math.max(0, Math.min(n2 - 1, this.sourceEquipmentChoiceIndex + n));
                if (this.sourceEquipmentChoiceIndex != n4) {
                    this.session.story.trace().add("PC_QOL mouse wheel choice.ui equipment selection h=" + this.sourceEquipmentChoiceIndex + " size=" + n2);
                }
                return;
            }
            int n5 = this.sourceEquipmentChoiceScroll;
            int n6 = this.sourceEquipmentChoiceIndex;
            this.sourceEquipmentChoiceScroll = Math.max(0, Math.min(n3, this.sourceEquipmentChoiceScroll + n));
            this.sourceEquipmentChoiceIndex = Scene.clampIndexIntoVisible(this.sourceEquipmentChoiceIndex, this.sourceEquipmentChoiceScroll, n2, 5);
            if (this.sourceEquipmentChoiceScroll != n5 || this.sourceEquipmentChoiceIndex != n6) {
                this.session.story.trace().add("PC_QOL mouse wheel choice.ui equipment scrollbar h=" + this.sourceEquipmentChoiceIndex + " w=" + this.sourceEquipmentChoiceScroll);
            }
        }

        private void mouseWheelSourceSkill(int n) {
            if (this.sourceSkillCount <= 0) {
                return;
            }
            if (this.sourceSkillCount > 4) {
                int n2 = this.sourceSkillScroll;
                int n3 = this.sourceSkillIndex;
                int n4 = Math.max(0, this.sourceSkillCount - 4);
                this.sourceSkillScroll = Math.max(0, Math.min(n4, this.sourceSkillScroll + n));
                this.sourceSkillIndex = Scene.clampIndexIntoVisible(this.sourceSkillIndex, this.sourceSkillScroll, this.sourceSkillCount, 4);
                if (this.sourceSkillScroll != n2 || this.sourceSkillIndex != n3) {
                    this.session.story.trace().add("PC_QOL mouse wheel skill.ui scrollbar index=" + this.sourceSkillIndex + " scroll=" + this.sourceSkillScroll + " rows=" + this.sourceSkillCount);
                }
                return;
            }
            int n5 = this.sourceSkillIndex;
            this.sourceSkillIndex = Math.max(0, Math.min(this.sourceSkillCount - 1, this.sourceSkillIndex + n));
            if (this.sourceSkillIndex != n5) {
                this.session.story.trace().add("PC_QOL mouse wheel skill.ui selection index=" + this.sourceSkillIndex + " rows=" + this.sourceSkillCount);
            }
        }

        private void mouseWheelSourcePetSetting(int n) {
            if (this.sourcePetSettingCount <= 0) {
                return;
            }
            int n2 = this.sourcePetSettingIndex;
            int n3 = this.sourcePetSettingScroll;
            this.sourcePetSettingIndex = Math.max(0, Math.min(this.sourcePetSettingCount - 1, this.sourcePetSettingIndex + n));
            this.keepSourcePetSettingSelectionVisible();
            if (this.sourcePetSettingIndex != n2 || this.sourcePetSettingScroll != n3) {
                this.session.story.trace().add("PC_QOL mouse wheel petsetting.ui selection index=" + this.sourcePetSettingIndex + " scroll=" + this.sourcePetSettingScroll + " rows=" + this.sourcePetSettingCount);
            }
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

        private void openSourceSkillUiFromPetSetting() {
            this.sourceSkillIndex = 0;
            this.sourceSkillScroll = 0;
            this.sourceSkillBrowseTab = 0;
            this.sourceSkillLearnMode = false;
            this.sourceSkillLearnConfirm = false;
            this.sourceSkillLearnDeclineConfirm = false;
            this.sourceSkillLearnReturnPortableShop = false;
            this.sourceSkillLearnReturnPetstate = false;
            this.sourceSkillLearnReturnBrowse = false;
            this.sourceSkillRelearnMode = false;
            this.sourceSkillRelearnNotice = false;
            this.sourceSkillRelearnBrowseIndex = 0;
            this.sourceSkillLearnQueueIndex = -1;
            this.sourceSkillLearnPetIndices = new int[0];
            this.sourceSkillLearnQueueSkillIds = new int[0];
            this.sourceSkillLearnIds = new int[0];
            this.sourceSkillLearnSelectedId = -1;
            this.sourceSkillVisible = true;
            this.sourcePetSettingVisible = false;
            this.closeWorldPetstateDetailUi();
            this.refreshSourceSkillBrowseRows();
            PetState petState = this.selectedSourceSkillPet();
            this.session.story.trace().add("PORTED/PARTIAL panel game.h.X petsetting c=4 -> skill.ui f=2 r=0 close petsetting.ui+petstate.ui selectedPet=" + this.battleMenuIndex + " species=" + (petState == null ? -1 : petState.speciesId) + " skills=" + Arrays.toString(petState == null ? new int[]{} : petState.skillIds) + " uiRows=4 sourcePetSlots=" + (petState == null ? 0 : petState.skillIds.length));
        }

        private void tickSourceSkill() {
            if (this.sourceSkillLearnMode) {
                this.tickSourceSkillLearn();
                return;
            }
            if (this.sourceSkillRelearnNotice) {
                if (this.key0 || this.keyBack) {
                    this.sourceSkillRelearnNotice = false;
                    if (this.text != null && this.text.sourceUiKind == 3) {
                        this.text = null;
                    }
                }
                return;
            }
            if (this.keyLeft || this.keyRight) {
                this.switchSourceSkillBrowseTab(this.keyLeft ? 0 : 1, "keyboard tab");
            } else if (this.keyUp && this.sourceSkillIndex > 0) {
                --this.sourceSkillIndex;
                this.syncSourceSkillScrollToIndex();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X skill.ui p.a.b(prev) r=" + this.sourceSkillIndex + " desc=" + !this.sourceSkillDescription().isEmpty());
            } else if (this.keyDown && this.sourceSkillIndex < this.sourceSkillCount - 1) {
                ++this.sourceSkillIndex;
                this.syncSourceSkillScrollToIndex();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X skill.ui p.a.b(next) r=" + this.sourceSkillIndex + " desc=" + !this.sourceSkillDescription().isEmpty());
            } else if (this.keyBack) {
                this.sourceSkillVisible = false;
                this.openWorldPetstate();
                this.session.story.trace().add("PORTED/PARTIAL panel game.h.X skill.ui key=262144 e(b) refresh petstate.ui close skill.ui selectedPet=" + this.battleMenuIndex);
            } else if (this.key0) {
                this.beginSourceSkillRelearn();
            }
        }

        private boolean sourceSkillCanRelearnAt(int n) {
            return this.sourceSkillPoolTab() && n >= 0 && n < this.sourceSkillCount && this.sourceSkillStateAt(n) == 1;
        }

        String sourceSkillPrimaryActionLabel() {
            if (this.sourceSkillLearnMode) {
                return "Ch\u1ecdn";
            }
            return this.sourceSkillCanRelearnAt(this.sourceSkillIndex) ? "H\u1ecdc l\u1ea1i - 1 HH" : "\u0110\u1ed5i tab";
        }

        private void beginSourceSkillRelearn() {
            if (!this.sourceSkillCanRelearnAt(this.sourceSkillIndex)) {
                this.session.story.trace().add("UNIFIED_DESIGN Skill relearn blocked index=" + this.sourceSkillIndex + " tab=" + this.sourceSkillBrowseTab + " state=" + (this.sourceSkillCount == 0 ? -1 : this.sourceSkillStateAt(this.sourceSkillIndex)));
                return;
            }
            int n = this.sourceSkillIdAt(this.sourceSkillIndex);
            this.sourceSkillRelearnBrowseIndex = this.sourceSkillIndex;
            if (!VqsvSourceOps.sourceCanPay(this, 1, 1)) {
                this.showSourceSkillRelearnNotice("Kh\u00f4ng \u0111\u1ee7 Huy hi\u1ec7u \u0111\u1ec3 h\u1ecdc l\u1ea1i k\u1ef9 n\u0103ng.");
                return;
            }
            this.sourceSkillLearnReturnBrowse = true;
            this.sourceSkillRelearnMode = true;
            this.sourceSkillLearnMode = true;
            this.sourceSkillLearnConfirm = true;
            this.sourceSkillLearnDeclineConfirm = false;
            this.sourceSkillLearnReplaceMode = false;
            this.sourceSkillLearnReplaceConfirm = false;
            this.sourceSkillLearnQueueIndex = 0;
            this.sourceSkillLearnPetIndices = new int[]{this.battleMenuIndex};
            this.sourceSkillLearnQueueSkillIds = new int[]{n};
            this.sourceSkillLearnIds = new int[]{n};
            this.sourceSkillLearnCandidateIds = new int[]{n};
            this.sourceSkillLearnSelectedId = n;
            this.sourceSkillCount = 1;
            this.sourceSkillIndex = 0;
            this.sourceSkillScroll = 0;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
            String string = battleSkillRow == null ? "Skill " + n : battleSkillRow.name("Skill " + n);
            this.text = TextBox.msgWarm("H\u1ecdc l\u1ea1i " + string + " v\u1edbi gi\u00e1 1 Huy hi\u1ec7u?", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.session.story.trace().add("UNIFIED_DESIGN Skill relearn confirm petIndex=" + this.battleMenuIndex + " skill=" + n + " cost=1 badges=" + this.session.inventory.currency.badges);
        }

        private boolean sourceSkillRelearnCanPay() {
            return !this.sourceSkillRelearnMode || VqsvSourceOps.sourceCanPay(this, 1, 1);
        }

        private void paySourceSkillRelearnIfNeeded(boolean bl) {
            if (this.sourceSkillRelearnMode && bl) {
                VqsvSourceOps.sourcePay(this, 1, 1);
            }
        }

        private void showSourceSkillRelearnNotice(String string) {
            this.returnToSourceSkillBrowse("relearn blocked");
            this.sourceSkillRelearnNotice = true;
            this.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
            this.session.story.trace().add("UNIFIED_DESIGN Skill relearn notice message=" + string + " badges=" + this.session.inventory.currency.badges);
        }

        private void switchSourceSkillBrowseTab(int n, String string) {
            int n2;
            if (this.sourceSkillLearnMode) {
                return;
            }
            int n3 = n2 = n <= 0 ? 0 : 1;
            if (this.sourceSkillBrowseTab == n2 && this.sourceSkillCount > 0) {
                return;
            }
            this.sourceSkillBrowseTab = n2;
            this.sourceSkillIndex = 0;
            this.sourceSkillScroll = 0;
            this.refreshSourceSkillBrowseRows();
            this.session.story.trace().add("UNIFIED-V5 skill management tab tab=" + this.sourceSkillBrowseTab + " rows=" + this.sourceSkillCount + " reason=" + string);
        }

        private void refreshSourceSkillBrowseRows() {
            if (this.sourceSkillLearnMode) {
                return;
            }
            this.sourceSkillCount = this.sourceSkillBrowseTab == 0 ? this.sourceSkillEquippedCount() : this.sourceSkillPoolEntries().size();
            this.sourceSkillIndex = Math.max(0, Math.min(Math.max(0, this.sourceSkillCount - 1), this.sourceSkillIndex));
            this.syncSourceSkillScrollToIndex();
        }

        boolean openSourceSkillLearnQueue(List<Integer> list, boolean bl, String string) {
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
            for (Integer n : list) {
                int n2 = n == null ? -1 : n;
                for (int n3 : this.sourceSkillLearnCandidatesForPet(n2)) {
                    arrayList.add(n2);
                    arrayList2.add(n3);
                }
            }
            return this.openSourceSkillLearnQueue(arrayList, arrayList2, bl, false, string);
        }

        boolean openSourceSkillLearnQueueForLevelTransitions(List<Integer> list, List<Integer> list2, boolean bl, String string) {
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
            for (int i = 0; i < list.size(); ++i) {
                int n;
                int n2 = list.get(i) == null ? -1 : list.get(i);
                int n3 = n = i < list2.size() && list2.get(i) != null ? list2.get(i) : -1;
                if (n2 < 0 || n2 >= this.session.pets.roster.size()) continue;
                PetState petState = this.session.pets.roster.get(n2);
                BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(petState, (byte)0, this.session.progression.badges);
                for (int n4 : battleUnit.sourceLearnCandidateSkillIdsBetween(n, petState.level)) {
                    arrayList.add(n2);
                    arrayList2.add(n4);
                }
            }
            return this.openSourceSkillLearnQueue(arrayList, arrayList2, bl, false, string);
        }

        private boolean openSourceEvolutionSkillLearnQueue(int n, int n2, String string) {
            if (n < 0 || n >= this.session.pets.roster.size()) {
                return false;
            }
            PetState petState = this.session.pets.roster.get(n);
            BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(petState, (byte)0, this.session.progression.badges);
            int[] nArray = battleUnit.sourceEvolutionLearnCandidateSkillIds(n2);
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
            for (int n3 : nArray) {
                arrayList.add(n);
                arrayList2.add(n3);
            }
            return this.openSourceSkillLearnQueue(arrayList, arrayList2, false, true, string);
        }

        private boolean openSourceSkillLearnQueue(List<Integer> list, List<Integer> list2, boolean bl, boolean bl2, String string) {
            if (list.isEmpty() || list.size() != list2.size()) {
                this.session.story.trace().add("PORTED/PARTIAL source skill learn queue empty reason=" + string);
                return false;
            }
            this.sourceSkillLearnPetIndices = new int[list.size()];
            this.sourceSkillLearnQueueSkillIds = new int[list2.size()];
            for (int i = 0; i < list.size(); ++i) {
                this.sourceSkillLearnPetIndices[i] = list.get(i);
                this.sourceSkillLearnQueueSkillIds[i] = list2.get(i);
            }
            this.sourceSkillLearnReturnPortableShop = bl;
            this.sourceSkillLearnReturnPetstate = bl2;
            this.sourceSkillLearnReturnBrowse = false;
            this.sourceSkillRelearnMode = false;
            this.sourceSkillRelearnNotice = false;
            this.sourceSkillLearnMode = true;
            this.sourceSkillLearnConfirm = false;
            this.sourceSkillLearnDeclineConfirm = false;
            this.sourceSkillLearnReplaceMode = false;
            this.sourceSkillLearnReplaceConfirm = false;
            this.sourceSkillLearnQueueIndex = -1;
            this.sourceSkillLearnSelectedId = -1;
            this.sourceSkillVisible = true;
            this.sourcePetSettingVisible = false;
            this.closeWorldPetstateDetailUi();
            ((VqsvPanelRuntime)this.session.runtime.ui).suspendForSourceSkillLearn(this, bl);
            this.session.story.trace().add("PORTED/PARTIAL source product3 opens skill learn queue size=" + this.sourceSkillLearnPetIndices.length + " returnPortableShop=" + bl + " reason=" + string);
            return this.openNextSourceSkillLearnPet(string);
        }

        private void tickSourceSkillLearn() {
            if (this.sourceSkillLearnReplaceMode) {
                this.tickSourceSkillReplacement();
                return;
            }
            if (this.sourceSkillLearnDeclineConfirm) {
                if (this.keyBack) {
                    this.sourceSkillLearnDeclineConfirm = false;
                    if (this.text != null && this.text.sourceUiKind == 3) {
                        this.text = null;
                    }
                    return;
                }
                if (!this.key0) {
                    return;
                }
                this.key0 = false;
                this.sourceSkillLearnDeclineConfirm = false;
                if (this.text != null && this.text.sourceUiKind == 3) {
                    this.text = null;
                }
                this.session.story.trace().add("UNIFIED-V5 source give up Skill confirmed petIndex=" + this.battleMenuIndex + " skill=" + this.sourceSkillLearnSelectedId);
                this.openNextSourceSkillLearnPet("give up current skill");
                return;
            }
            if (this.sourceSkillLearnConfirm) {
                if (this.keyBack) {
                    if (this.sourceSkillRelearnMode) {
                        this.returnToSourceSkillBrowse("relearn confirm cancelled");
                        return;
                    }
                    this.sourceSkillLearnConfirm = false;
                    this.sourceSkillLearnSelectedId = -1;
                    if (this.text != null && this.text.sourceUiKind == 3) {
                        this.text = null;
                    }
                    this.session.story.trace().add("PORTED/PARTIAL source choiceskill learn confirm back petIndex=" + this.battleMenuIndex);
                    return;
                }
                if (!this.key0) {
                    return;
                }
                this.key0 = false;
                if (this.text != null && this.text.sourceUiKind == 3) {
                    this.text = null;
                }
                if (!this.sourceSkillRelearnCanPay()) {
                    this.showSourceSkillRelearnNotice("Kh\u00f4ng \u0111\u1ee7 Huy hi\u1ec7u \u0111\u1ec3 h\u1ecdc l\u1ea1i k\u1ef9 n\u0103ng.");
                    return;
                }
                if (this.learnSelectedSourceSkill()) {
                    this.openNextSourceSkillLearnPet("learned skill");
                }
                return;
            }
            if ((this.keyUp || this.keyLeft) && this.sourceSkillIndex > 0) {
                --this.sourceSkillIndex;
                this.syncSourceSkillScrollToIndex();
                this.session.story.trace().add("PORTED/PARTIAL source choiceskill learn prev petIndex=" + this.battleMenuIndex + " index=" + this.sourceSkillIndex);
            } else if ((this.keyDown || this.keyRight) && this.sourceSkillIndex < this.sourceSkillCount - 1) {
                ++this.sourceSkillIndex;
                this.syncSourceSkillScrollToIndex();
                this.session.story.trace().add("PORTED/PARTIAL source choiceskill learn next petIndex=" + this.battleMenuIndex + " index=" + this.sourceSkillIndex);
            } else if (this.keyBack) {
                this.sourceSkillLearnSelectedId = this.sourceSkillIdAt(this.sourceSkillIndex);
                BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.sourceSkillLearnSelectedId);
                String string = battleSkillRow == null ? "Skill " + this.sourceSkillLearnSelectedId : battleSkillRow.name("Skill " + this.sourceSkillLearnSelectedId);
                this.text = TextBox.msgWarm("T\u1eeb b\u1ecf h\u1ecdc " + string + "?", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceSkillLearnDeclineConfirm = true;
            } else if (this.key0) {
                this.sourceSkillLearnSelectedId = this.sourceSkillIdAt(this.sourceSkillIndex);
                BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.sourceSkillLearnSelectedId);
                String string = battleSkillRow == null ? "Skill " + this.sourceSkillLearnSelectedId : battleSkillRow.name("Skill " + this.sourceSkillLearnSelectedId);
                this.text = TextBox.msgWarm("H\u1ecdc t\u1eadp" + string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceSkillLearnConfirm = true;
                this.session.story.trace().add("PORTED/PARTIAL source choiceskill learn confirm petIndex=" + this.battleMenuIndex + " skill=" + this.sourceSkillLearnSelectedId);
            }
        }

        private boolean openNextSourceSkillLearnPet(String string) {
            this.sourceSkillLearnConfirm = false;
            this.sourceSkillLearnDeclineConfirm = false;
            this.sourceSkillLearnSelectedId = -1;
            while (++this.sourceSkillLearnQueueIndex < this.sourceSkillLearnPetIndices.length) {
                int n = this.sourceSkillLearnPetIndices[this.sourceSkillLearnQueueIndex];
                int n2 = this.sourceSkillLearnQueueSkillIds[this.sourceSkillLearnQueueIndex];
                if (n < 0 || n >= this.session.pets.roster.size() || n2 < 0) {
                    this.session.story.trace().add("PORTED/PARTIAL source skill learn queue skip empty petIndex=" + n + " reason=" + string);
                    continue;
                }
                this.battleMenuIndex = n;
                this.sourceSkillLearnIds = new int[]{n2};
                this.sourceSkillLearnCandidateIds = new int[]{n2};
                this.sourceSkillCount = 1;
                this.sourceSkillIndex = 0;
                this.sourceSkillScroll = 0;
                this.sourceSkillVisible = true;
                this.sourceSkillLearnMode = true;
                this.session.story.trace().add("PORTED/PARTIAL source levelUp.ui -> choiceskill.ui petIndex=" + n + " species=" + this.selectedSourceSkillSpeciesId() + " level=" + this.sourceSkillPetLevel() + " candidate=" + n2 + " reason=" + string);
                return true;
            }
            this.closeSourceSkillLearnQueue(string);
            return false;
        }

        private boolean learnSelectedSourceSkill() {
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null || this.sourceSkillLearnSelectedId < 0) {
                return true;
            }
            BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(petState, (byte)0, this.session.progression.badges);
            if (!battleUnit.hasFreeSkillSlot()) {
                this.beginSourceSkillReplacement(petState);
                return false;
            }
            boolean bl = battleUnit.learnSourceSkill(this.sourceSkillLearnSelectedId);
            if (bl) {
                BattlePetStateAdapter.persist(petState, battleUnit);
                this.paySourceSkillRelearnIfNeeded(true);
            }
            this.session.story.trace().add("PORTED/PARTIAL source choiceskill learn apply petIndex=" + this.battleMenuIndex + " species=" + petState.speciesId + " skill=" + this.sourceSkillLearnSelectedId + " learned=" + bl + " skills=" + Arrays.toString(petState.skillIds));
            return true;
        }

        private void beginSourceSkillReplacement(PetState petState) {
            this.sourceSkillLearnReplaceMode = true;
            this.sourceSkillLearnReplaceConfirm = false;
            this.sourceSkillLearnConfirm = false;
            this.sourceSkillLearnCandidateIds = Arrays.copyOf(this.sourceSkillLearnIds, this.sourceSkillLearnIds.length);
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            for (int n : petState.skillIds) {
                if (n < 0) continue;
                arrayList.add(n);
            }
            this.sourceSkillLearnIds = arrayList.stream().mapToInt(Integer::intValue).toArray();
            this.sourceSkillCount = this.sourceSkillLearnIds.length;
            this.sourceSkillIndex = 0;
            this.sourceSkillScroll = 0;
            this.text = TextBox.taskTip("Ch\u1ecdn Skill c\u0169 c\u1ea7n thay th\u1ebf");
            this.session.story.trace().add("UNIFIED-V5 Skill replace selection opened petIndex=" + this.battleMenuIndex + " incoming=" + this.sourceSkillLearnSelectedId + " equipped=" + Arrays.toString(this.sourceSkillLearnIds));
        }

        private void tickSourceSkillReplacement() {
            if (this.sourceSkillLearnReplaceConfirm) {
                if (this.keyBack) {
                    this.sourceSkillLearnReplaceConfirm = false;
                    if (this.text != null && this.text.sourceUiKind == 3) {
                        this.text = null;
                    }
                    return;
                }
                if (!this.key0) {
                    return;
                }
                this.key0 = false;
                if (this.text != null && this.text.sourceUiKind == 3) {
                    this.text = null;
                }
                if (!this.sourceSkillRelearnCanPay()) {
                    this.showSourceSkillRelearnNotice("Kh\u00f4ng \u0111\u1ee7 Huy hi\u1ec7u \u0111\u1ec3 h\u1ecdc l\u1ea1i k\u1ef9 n\u0103ng.");
                    return;
                }
                if (this.replaceSelectedSourceSkill()) {
                    this.openNextSourceSkillLearnPet("replaced skill");
                }
                return;
            }
            if ((this.keyUp || this.keyLeft) && this.sourceSkillIndex > 0) {
                --this.sourceSkillIndex;
                this.syncSourceSkillScrollToIndex();
            } else if ((this.keyDown || this.keyRight) && this.sourceSkillIndex < this.sourceSkillCount - 1) {
                ++this.sourceSkillIndex;
                this.syncSourceSkillScrollToIndex();
            } else if (this.keyBack) {
                if (this.sourceSkillRelearnMode) {
                    this.returnToSourceSkillBrowse("relearn replacement cancelled");
                    return;
                }
                this.sourceSkillLearnReplaceMode = false;
                this.sourceSkillLearnIds = Arrays.copyOf(this.sourceSkillLearnCandidateIds, this.sourceSkillLearnCandidateIds.length);
                this.sourceSkillCount = this.sourceSkillLearnIds.length;
                this.sourceSkillIndex = 0;
                this.sourceSkillScroll = 0;
                this.text = null;
            } else if (this.key0 && this.sourceSkillCount > 0) {
                int n = this.sourceSkillIdAt(this.sourceSkillIndex);
                BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
                BattleSkillRow battleSkillRow2 = VqsvBattleTables.instance().skill(this.sourceSkillLearnSelectedId);
                Object object = battleSkillRow == null ? "Skill " + n : battleSkillRow.name("");
                Object object2 = battleSkillRow2 == null ? "Skill " + this.sourceSkillLearnSelectedId : battleSkillRow2.name("");
                this.text = TextBox.msgWarm("Thay " + (String)object + " b\u1eb1ng " + (String)object2, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceSkillLearnReplaceConfirm = true;
            }
        }

        private boolean replaceSelectedSourceSkill() {
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null || this.sourceSkillLearnSelectedId < 0) {
                return false;
            }
            BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(petState, (byte)0, this.session.progression.badges);
            int n = this.sourceSkillIdAt(this.sourceSkillIndex);
            boolean bl = battleUnit.replaceSkillAt(this.sourceSkillIndex, this.sourceSkillLearnSelectedId);
            if (bl) {
                BattlePetStateAdapter.persist(petState, battleUnit);
                this.paySourceSkillRelearnIfNeeded(true);
            }
            this.session.story.trace().add("UNIFIED-V5 Skill replacement petIndex=" + this.battleMenuIndex + " slot=" + this.sourceSkillIndex + " old=" + n + " new=" + this.sourceSkillLearnSelectedId + " replaced=" + bl + " skills=" + Arrays.toString(petState.skillIds));
            return bl;
        }

        private void closeSourceSkillLearnQueue(String string) {
            boolean bl = this.sourceSkillLearnReturnPortableShop;
            boolean bl2 = this.sourceSkillLearnReturnPetstate;
            boolean bl3 = this.sourceSkillLearnReturnBrowse;
            this.sourceSkillVisible = false;
            this.sourceSkillLearnMode = false;
            this.sourceSkillLearnReturnPortableShop = false;
            this.sourceSkillLearnReturnPetstate = false;
            this.sourceSkillLearnReturnBrowse = false;
            this.sourceSkillLearnConfirm = false;
            this.sourceSkillLearnDeclineConfirm = false;
            this.sourceSkillLearnReplaceMode = false;
            this.sourceSkillLearnReplaceConfirm = false;
            this.sourceSkillLearnQueueIndex = -1;
            this.sourceSkillLearnPetIndices = new int[0];
            this.sourceSkillLearnQueueSkillIds = new int[0];
            this.sourceSkillLearnIds = new int[0];
            this.sourceSkillLearnCandidateIds = new int[0];
            this.sourceSkillLearnSelectedId = -1;
            this.sourceSkillRelearnMode = false;
            this.sourceSkillCount = 5;
            this.sourceSkillIndex = 0;
            this.sourceSkillScroll = 0;
            this.session.story.trace().add("PORTED/PARTIAL source choiceskill learn queue complete reason=" + string + " reopenPortableShop=" + bl);
            if (bl3) {
                this.returnToSourceSkillBrowse(string);
            } else if (bl) {
                ((VqsvPanelRuntime)this.session.runtime.ui).reopenPortableShopAfterSourceSkillLearn(this);
            } else if (bl2) {
                this.openWorldPetstate();
            }
        }

        private int[] sourceSkillLearnCandidatesForPet(int n) {
            if (n < 0 || n >= this.session.pets.roster.size()) {
                return new int[0];
            }
            BattleUnit battleUnit = PetBattleAdapter.toBattleUnit(this.session.pets.roster.get(n), (byte)0, this.session.progression.badges);
            return battleUnit.sourceCanLearnAfterLevelUp() ? battleUnit.sourceLearnCandidateSkillIds() : new int[]{};
        }

        private void syncSourceSkillScrollToIndex() {
            if (this.sourceSkillIndex < this.sourceSkillScroll) {
                this.sourceSkillScroll = this.sourceSkillIndex;
            } else if (this.sourceSkillIndex >= this.sourceSkillScroll + 4) {
                this.sourceSkillScroll = this.sourceSkillIndex - 4 + 1;
            }
            this.sourceSkillScroll = Math.max(0, Math.min(Math.max(0, this.sourceSkillCount - 4), this.sourceSkillScroll));
        }

        int sourceSkillDisplayIndexAt(int n) {
            return this.sourceSkillScroll + n;
        }

        PetState selectedSourceSkillPet() {
            if (this.battleMenuIndex < 0 || this.battleMenuIndex >= this.session.pets.roster.size()) {
                return null;
            }
            return this.session.pets.roster.get(this.battleMenuIndex);
        }

        private int selectedSourceSkillSpeciesId() {
            PetState petState = this.selectedSourceSkillPet();
            return petState == null ? -1 : petState.speciesId;
        }

        String sourceSkillPetName() {
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null) {
                return "";
            }
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
            return battleSpeciesRow == null ? "Pet " + petState.speciesId : battleSpeciesRow.name("Pet " + petState.speciesId);
        }

        int sourceSkillPetLevel() {
            PetState petState = this.selectedSourceSkillPet();
            return petState == null ? 0 : petState.level;
        }

        int sourceSkillPetVisualId() {
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null) {
                return -1;
            }
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
            return battleSpeciesRow == null ? -1 : battleSpeciesRow.spriteId;
        }

        int sourceSkillIdAt(int n) {
            if (this.sourceSkillLearnMode) {
                if (n < 0 || n >= this.sourceSkillLearnIds.length) {
                    return -1;
                }
                return this.sourceSkillLearnIds[n];
            }
            if (this.sourceSkillBrowseTab == 1) {
                List<UnifiedSkillLearnsetCatalog.Entry> list = this.sourceSkillPoolEntries();
                return n < 0 || n >= list.size() ? -1 : list.get((int)n).runtimeSkillId;
            }
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null || n < 0) {
                return -1;
            }
            int n2 = 0;
            for (int n3 : petState.skillIds) {
                if (n3 < 0 || n2++ != n) continue;
                return n3;
            }
            return -1;
        }

        String sourceSkillNameAt(int n) {
            int n2 = this.sourceSkillIdAt(n);
            if (n2 == -1) {
                return "";
            }
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n2);
            return battleSkillRow == null ? "Skill " + n2 : battleSkillRow.name("Skill " + n2);
        }

        String sourceSkillDescription() {
            int n = this.sourceSkillIdAt(this.sourceSkillIndex);
            if (n == -1) {
                return "";
            }
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
            String string = battleSkillRow == null ? "" : battleSkillRow.description("");
            return this.sourceSkillCanRelearnAt(this.sourceSkillIndex) ? "Gi\u00e1: 1 Huy hi\u1ec7u. " + string : string;
        }

        boolean sourceSkillPoolTab() {
            return !this.sourceSkillLearnMode && this.sourceSkillBrowseTab == 1;
        }

        int sourceSkillEquippedCount() {
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null) {
                return 0;
            }
            int n = 0;
            for (int n2 : petState.skillIds) {
                if (n2 < 0) continue;
                ++n;
            }
            return n;
        }

        int sourceSkillPoolTotalCount() {
            return this.sourceSkillPoolEntries().size();
        }

        int sourceSkillPoolUnlockedCount() {
            int n = 0;
            for (int i = 0; i < this.sourceSkillPoolEntries().size(); ++i) {
                int n2 = this.sourceSkillStateAt(i, true);
                if (n2 != 0 && n2 != 1) continue;
                ++n;
            }
            return n;
        }

        int sourceSkillStateAt(int n) {
            return this.sourceSkillStateAt(n, this.sourceSkillPoolTab());
        }

        private int sourceSkillStateAt(int n, boolean bl) {
            List<UnifiedSkillLearnsetCatalog.Entry> list = this.sourceSkillPoolEntries();
            int n2 = bl ? (n >= 0 && n < list.size() ? list.get((int)n).runtimeSkillId : -1) : this.sourceSkillIdAt(n);
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null || n2 < 0) {
                return 4;
            }
            for (int n3 : petState.skillIds) {
                if (n3 != n2) continue;
                return 0;
            }
            if (!bl) {
                return 1;
            }
            UnifiedSkillLearnsetCatalog.Entry entry = list.get(n);
            String string = UnifiedSkillLearnsetCatalog.petKey(petState.speciesId);
            UnifiedSkillLearnsetCatalog unifiedSkillLearnsetCatalog = UnifiedSkillLearnsetCatalog.instance();
            if (unifiedSkillLearnsetCatalog.isAncestor(entry.requiredFormPetKey, string)) {
                return entry.unlockLevel <= petState.level ? 1 : 2;
            }
            if (unifiedSkillLearnsetCatalog.isAncestor(string, entry.requiredFormPetKey)) {
                return 3;
            }
            return 4;
        }

        String sourceSkillStatusAt(int n) {
            int n2 = this.sourceSkillStateAt(n);
            if (n2 == 0) {
                return "\u0110ang d\u00f9ng";
            }
            if (n2 == 1) {
                return this.sourceSkillPoolTab() ? "C\u00f3 th\u1ec3 h\u1ecdc l\u1ea1i" : "\u0110\u00e3 m\u1edf";
            }
            UnifiedSkillLearnsetCatalog.Entry entry = this.sourceSkillPoolEntryAt(n);
            if (n2 == 2) {
                return entry == null ? "Ch\u01b0a m\u1edf" : "M\u1edf Lv." + entry.unlockLevel;
            }
            if (n2 == 3) {
                return entry == null ? "C\u1ea7n ti\u1ebfn h\u00f3a" : "C\u1ea7n " + this.sourceSkillGrantPetName(entry.requiredFormPetKey);
            }
            return "Kh\u00e1c nh\u00e1nh";
        }

        String sourceSkillRowStatusAt(int n) {
            int n2 = this.sourceSkillStateAt(n);
            if (n2 == 3) {
                return "Kh\u00f3a ti\u1ebfn h\u00f3a";
            }
            return this.sourceSkillStatusAt(n);
        }

        String sourceSkillPpAt(int n) {
            int n2 = this.sourceSkillIdAt(n);
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n2);
            if (battleSkillRow == null) {
                return "PP --";
            }
            PetState petState = this.selectedSourceSkillPet();
            if (petState != null) {
                for (int i = 0; i < petState.skillIds.length; ++i) {
                    if (petState.skillIds[i] != n2) continue;
                    return "PP " + petState.skillCooldowns[i] + "/" + battleSkillRow.ppMax;
                }
            }
            return "PP --/" + battleSkillRow.ppMax;
        }

        String sourceSkillMetaAt(int n) {
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.sourceSkillIdAt(n));
            if (battleSkillRow == null) {
                return "";
            }
            String string = battleSkillRow.powerPercent > 0 ? String.valueOf(battleSkillRow.powerPercent) : "--";
            return "H\u1ec7 " + Scene.sourceSkillElementName(battleSkillRow.elementFamily) + "  |  L\u1ef1c " + string + "  |  " + this.sourceSkillPpAt(n);
        }

        private List<UnifiedSkillLearnsetCatalog.Entry> sourceSkillPoolEntries() {
            PetState petState = this.selectedSourceSkillPet();
            if (petState == null || !UnifiedSkillProfile.unifiedEnabled()) {
                return Collections.emptyList();
            }
            return UnifiedSkillLearnsetCatalog.instance().familyEntries(UnifiedSkillLearnsetCatalog.petKey(petState.speciesId));
        }

        private UnifiedSkillLearnsetCatalog.Entry sourceSkillPoolEntryAt(int n) {
            if (!this.sourceSkillPoolTab()) {
                return null;
            }
            List<UnifiedSkillLearnsetCatalog.Entry> list = this.sourceSkillPoolEntries();
            return n < 0 || n >= list.size() ? null : list.get(n);
        }

        private String sourceSkillGrantPetName(String string) {
            if (string == null || !string.startsWith("LH-") && !string.startsWith("CV-")) {
                return "ti\u1ebfn h\u00f3a";
            }
            try {
                int n = Integer.parseInt(string.substring(3)) + (string.startsWith("CV-") ? 100 : 0);
                BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
                return battleSpeciesRow == null ? string : battleSpeciesRow.name(string);
            }
            catch (NumberFormatException numberFormatException) {
                return string;
            }
        }

        private static String sourceSkillElementName(int n) {
            switch (n) {
                case 0: {
                    return "H\u1ecfa";
                }
                case 1: {
                    return "M\u1ed9c";
                }
                case 2: {
                    return "Th\u1ed5";
                }
                case 3: {
                    return "Th\u1ee7y";
                }
                case 4: {
                    return "\u0110i\u1ec7n";
                }
                case 5: {
                    return "Qu\u1ef7";
                }
                case 6: {
                    return "Phong";
                }
            }
            return "Kh\u00f4ng";
        }

        String sourcePetSettingEvolutionLabel() {
            EvolutionCandidate evolutionCandidate = VqsvSourceEvolutionRuntime.noticeForPet(this, this.battleMenuIndex);
            if (evolutionCandidate == null || !evolutionCandidate.available()) {
                return "";
            }
            return evolutionCandidate.kind == EvolutionCandidate.Kind.MUTATION ? "D\u1ecb ho\u00e1" : "Ti\u1ebfn h\u00f3a";
        }

        String sourcePetSettingActionLabel(int n) {
            switch (n) {
                case 0: {
                    return "\u0110\u1ea1o c\u1ee5";
                }
                case 1: {
                    return "Chi\u1ebfn \u0111\u1ea5u";
                }
                case 2: {
                    return "V\u1eadt ph\u1ea9m trang s\u1ee9c";
                }
                case 3: {
                    return "Ph\u00f3ng sinh";
                }
                case 4: {
                    return "K\u1ef9 n\u0103ng";
                }
                case 5: {
                    return "N\u00e2ng ph\u1ea9m";
                }
                case 6: {
                    return this.sourcePetSettingEvolutionLabel();
                }
            }
            return "";
        }

        private void openSourceEvolveUi(int n) {
            this.openSourceEvolveUi(n, null);
        }

        private void openSourceEvolveUi(int n, EvolutionCandidate.Kind kind) {
            this.sourceEvolvePreferredKind = kind;
            this.sourceEvolveNotice = VqsvSourceEvolutionRuntime.noticeForPet(this, n, kind);
            this.sourceEvolveVisible = true;
            this.sourceEvolvePetIndex = n;
            this.sourceEvolvePhase = 0;
            this.sourceEvolveEffectTicks = 0;
            this.sourceEvolveSucceeded = false;
            this.closeWorldPetstateDetailUi();
            this.refreshSourceEvolvePanelFromPet();
            this.session.story.trace().add("PORTED/PARTIAL game.h.bg evolve.ui open petIndex=" + n + " notice=" + (String)(this.sourceEvolveNotice == null ? "none" : this.sourceEvolveNotice.currentSpeciesId + "->" + this.sourceEvolveNotice.targetSpeciesId) + " widget=10/38/40/45/46 stats=19..22/31..34");
        }

        private void tickSourceEvolve() {
            if (this.sourceEvolvePhase == 1) {
                ++this.sourceEvolveEffectTicks;
                if (this.sourceEvolveEffectTicks >= this.sourceEvolveType10Duration()) {
                    EvolutionCandidate evolutionCandidate = this.sourceEvolveNotice;
                    VqsvSourceEvolutionRuntime.mutatePet(this, this.sourceEvolvePetIndex, evolutionCandidate);
                    String string = evolutionCandidate.targetKind == 3 ? "D\u1ecb ho\u00e1" : "Ti\u1ebfn h\u00f3a";
                    String string2 = this.sourceEvolutionTargetName(evolutionCandidate);
                    this.sourceEvolveNotice = evolutionCandidate;
                    this.sourceEvolveOldVisualId = this.sourceEvolveNewVisualId;
                    this.text = TextBox.msgWarm(string + " th\u00e0nh #2" + string2, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                    this.sourceEvolvePhase = 2;
                    this.sourceEvolveSucceeded = true;
                    this.session.story.trace().add("PORTED/PARTIAL game.h.bh ah effect complete successMsg target=" + evolutionCandidate.targetSpeciesId + " preserve evolve.ui stats current=" + (String)(this.sourceEvolveNotice == null ? "none" : this.sourceEvolveNotice.currentSpeciesId + "->" + this.sourceEvolveNotice.targetSpeciesId));
                }
                return;
            }
            if (this.text != null) {
                if (this.text.readyForKey && this.key0) {
                    this.text.confirm();
                    this.key0 = false;
                    if (this.sourceEvolvePhase == 2) {
                        if (this.sourceEvolveSucceeded) {
                            int n2 = this.sourceEvolvePetIndex;
                            int n3 = this.sourceEvolveNotice == null ? -1 : this.sourceEvolveNotice.currentSpeciesId;
                            int n4 = n2 >= 0 && n2 < this.session.pets.roster.size() ? this.session.pets.roster.get((int)n2).speciesId : -1;
                            this.text = null;
                            this.closeSourceEvolveUi(true);
                            boolean bl = this.openSourceEvolutionSkillLearnQueue(n2, n3, "evolution " + n3 + "->" + n4);
                            if (!bl) {
                                this.openWorldPetstate();
                            }
                            this.session.story.trace().add("UNIFIED-V5 evolution success closeout species=" + n3 + "->" + n4 + " learnQueueOpened=" + bl);
                        } else {
                            this.sourceEvolvePhase = 0;
                            this.session.story.trace().add("PORTED/PARTIAL game.h.bh close msgwarm warning return f=2 evolve.ui");
                        }
                    }
                }
                return;
            }
            if (this.keyBack && this.sourceEvolvePhase < 2) {
                this.closeSourceEvolveUi(false);
                this.session.story.trace().add("PORTED game.h.bh back key closes evolve.ui f<3");
                return;
            }
            if (!this.key0) {
                return;
            }
            int n5 = this.sourceEvolvePetIndex >= 0 && this.sourceEvolvePetIndex < this.session.pets.roster.size() ? this.session.pets.roster.get((int)this.sourceEvolvePetIndex).level : -1;
            EvolutionProgression.ConfirmOutcome confirmOutcome = this.session.progression.evolution.confirm(this.sourceEvolveNotice, n5, n -> VqsvSourceEvolutionRuntime.materialCount(this, n));
            if (confirmOutcome == EvolutionProgression.ConfirmOutcome.NO_TARGET) {
                this.text = TextBox.msgWarm("Kh\u00f4ng th\u1ec3 l\u1ea1i ti\u1ebfn h\u00f3a ho\u1eb7c d\u1ecb ho\u00e1", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceEvolvePhase = 2;
                return;
            }
            if (confirmOutcome == EvolutionProgression.ConfirmOutcome.LEVEL_TOO_LOW) {
                this.text = TextBox.msgWarm(VqsvText.Evolution.levelTooLow(this.sourceEvolveNotice.requiredLevel), "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceEvolvePhase = 2;
                return;
            }
            if (confirmOutcome == EvolutionProgression.ConfirmOutcome.MATERIAL_TOO_LOW) {
                String string = this.sourceEvolveNotice.kind == EvolutionCandidate.Kind.MUTATION ? "T\u00e0i li\u1ec7u ch\u01b0a \u0111\u1ee7, kh\u00f4ng th\u1ec3 d\u1ecb ho\u00e1" : "T\u00e0i li\u1ec7u ch\u01b0a \u0111\u1ee7, kh\u00f4ng th\u1ec3 ti\u1ebfn h\u00f3a";
                this.text = TextBox.msgWarm(string, "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceEvolvePhase = 2;
                return;
            }
            if (!VqsvSourceEvolutionRuntime.consumeMaterials(this, this.sourceEvolveNotice)) {
                this.text = TextBox.msgWarm(this.sourceEvolveNotice.kind == EvolutionCandidate.Kind.MUTATION ? "T\u00e0i li\u1ec7u ch\u01b0a \u0111\u1ee7, kh\u00f4ng th\u1ec3 d\u1ecb ho\u00e1" : "T\u00e0i li\u1ec7u ch\u01b0a \u0111\u1ee7, kh\u00f4ng th\u1ec3 ti\u1ebfn h\u00f3a", "Nh\u1ea5n n\u00fat 5 \u0111\u1ec3 ti\u1ebfp t\u1ee5c");
                this.sourceEvolvePhase = 2;
                this.session.story.trace().add("UNIFIED-EVOLUTION transaction aborted zero mutation recipe=" + this.sourceEvolveNotice.evolutionKey);
                return;
            }
            this.sourceEvolvePhase = 1;
            this.sourceEvolveEffectTicks = 0;
            this.session.story.trace().add("PORTED/PARTIAL game.h.bh start ah type10 row=[0,0,10,0,0," + this.sourceEvolveOldVisualId + ",0,0," + this.sourceEvolveNewVisualId + ",0,0] t=[0," + this.sourceEvolveNewVisualId + ",0,0] consume materials=" + VqsvSourceEvolutionRuntime.materialSummary(this.sourceEvolveNotice));
        }

        private void refreshSourceEvolvePanelFromPet() {
            int[] nArray;
            if (this.sourceEvolvePetIndex < 0 || this.sourceEvolvePetIndex >= this.session.pets.roster.size()) {
                this.sourceEvolveNotice = null;
                this.sourceEvolveOldStats = new int[]{0, 0, 0, 0};
                this.sourceEvolveNewStats = new int[]{0, 0, 0, 0};
                this.sourceEvolveOldVisualId = -1;
                this.sourceEvolveNewVisualId = -1;
                return;
            }
            PetState petState = this.session.pets.roster.get(this.sourceEvolvePetIndex);
            this.sourceEvolveNotice = VqsvSourceEvolutionRuntime.noticeForPet(this, this.sourceEvolvePetIndex, this.sourceEvolvePreferredKind);
            this.sourceEvolveOldStats = VqsvSourceEvolutionRuntime.visibleStats(this, petState);
            if (this.sourceEvolveNotice == null) {
                int[] nArray2 = new int[4];
                nArray2[0] = 0;
                nArray2[1] = 0;
                nArray2[2] = 0;
                nArray = nArray2;
                nArray2[3] = 0;
            } else {
                nArray = VqsvSourceEvolutionRuntime.targetVisibleStats(this, petState, this.sourceEvolveNotice.targetSpeciesId);
            }
            this.sourceEvolveNewStats = nArray;
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
            BattleSpeciesRow battleSpeciesRow2 = this.sourceEvolveNotice == null ? null : VqsvBattleTables.instance().species(this.sourceEvolveNotice.targetSpeciesId);
            this.sourceEvolveOldVisualId = battleSpeciesRow == null ? -1 : battleSpeciesRow.spriteId;
            this.sourceEvolveNewVisualId = battleSpeciesRow2 == null ? -1 : battleSpeciesRow2.spriteId;
            this.session.story.trace().add("PORTED/PARTIAL game.h.bh refresh evolve.ui current=" + petState.speciesId + " next=" + (this.sourceEvolveNotice == null ? -1 : this.sourceEvolveNotice.targetSpeciesId) + " materials=" + VqsvSourceEvolutionRuntime.materialSummary(this.sourceEvolveNotice) + " counts=" + VqsvSourceEvolutionRuntime.materialCountSummary(this, this.sourceEvolveNotice));
        }

        private int sourceEvolveType10Duration() {
            return 10;
        }

        private void closeSourceEvolveUi(boolean bl) {
            this.sourceEvolveVisible = false;
            this.sourceEvolvePetIndex = -1;
            this.sourceEvolveNotice = null;
            this.sourceEvolvePreferredKind = null;
            this.sourceEvolvePhase = 0;
            this.sourceEvolveEffectTicks = 0;
            this.sourceEvolveSucceeded = false;
            this.session.progression.evolution.selection[0] = -1;
            this.session.progression.evolution.selection[1] = -1;
            this.session.progression.evolutionTutorialU = -1;
            this.session.story.trace().add("PORTED/PARTIAL game.h.bh close evolve.ui success=" + bl + " reset game.k.L and tutorial U");
        }

        private String sourceEvolutionTargetName(EvolutionCandidate evolutionCandidate) {
            BattleSpeciesRow battleSpeciesRow;
            BattleSpeciesRow battleSpeciesRow2 = battleSpeciesRow = evolutionCandidate == null ? null : VqsvBattleTables.instance().species(evolutionCandidate.targetSpeciesId);
            if (battleSpeciesRow != null && battleSpeciesRow.validForBattle()) {
                return battleSpeciesRow.name("Pet " + evolutionCandidate.targetSpeciesId);
            }
            return evolutionCandidate == null ? "" : "Pet " + evolutionCandidate.targetSpeciesId;
        }

        private void hoverWorldPetstate(int n, int n2) {
            int n3 = this.worldPetstateIndexAt(n, n2);
            if (n3 >= 0 && n3 < this.battleMenuIds.length && n3 != this.battleMenuIndex) {
                this.battleMenuIndex = n3;
                this.rebuildWorldPetstateRows();
            }
        }

        private void clickWorldPetstate(int n, int n2) {
            if (this.battlePetStateDetailUi.handlePointer(n, n2)) {
                this.key0 = false;
                return;
            }
            if (VqsvPetStateUiLayout.headerBackHit(n, n2)) {
                this.keyBack = true;
                this.session.story.trace().add("PC_QOL petstate.ui header back arrow click -> game.h.X back close petstate.ui");
                return;
            }
            if (this.petstatePreviousArrowHit(n, n2)) {
                if (this.battleMenuIndex > 0) {
                    --this.battleMenuIndex;
                    this.keepWorldPetstateSelectionVisible();
                    this.rebuildWorldPetstateRows();
                }
                this.session.story.trace().add("PC_QOL petstate.ui previous arrow click selectedPet=" + this.battleMenuIndex);
                return;
            }
            if (this.petstateNextArrowHit(n, n2)) {
                if (this.battleMenuIndex < this.battleMenuIds.length - 1) {
                    ++this.battleMenuIndex;
                    this.keepWorldPetstateSelectionVisible();
                    this.rebuildWorldPetstateRows();
                }
                this.session.story.trace().add("PC_QOL petstate.ui next arrow click selectedPet=" + this.battleMenuIndex);
                return;
            }
            int n3 = this.worldPetstateIndexAt(n, n2);
            if (n3 >= 0 && n3 < this.battleMenuIds.length) {
                this.battleMenuIndex = n3;
                this.rebuildWorldPetstateRows();
                return;
            }
            if (VqsvPetStateUiLayout.actionHit(n, n2)) {
                this.key0 = true;
                return;
            }
            if (VqsvPetStateUiLayout.backHit(n, n2)) {
                this.keyBack = true;
            }
        }

        private void closeWorldPetstateDetailUi() {
            this.worldPetstateVisible = false;
            this.battlePetStateDetailUi.close();
        }

        private void clickSourcePetSetting(int n, int n2) {
            int n3 = this.sourcePetSettingIndexAt(n, n2);
            if (n3 >= 0) {
                this.sourcePetSettingIndex = n3;
                this.key0 = true;
                return;
            }
            if (Scene.sourceRightSoftkeyHit(n, n2)) {
                this.keyBack = true;
                return;
            }
            if (Scene.sourceLeftSoftkeyHit(n, n2)) {
                this.key0 = true;
            }
        }

        private int worldPetstateIndexAt(int n, int n2) {
            int n3 = Math.max(0, Math.min(this.battleMenuScroll, Math.max(0, this.battleMenuIds.length - 6)));
            return VqsvPetStateUiLayout.petIndexAt(n, n2, this.battleMenuIds.length, n3);
        }

        boolean petstatePreviousArrowHit(int n, int n2) {
            return VqsvPetStateUiLayout.previousHit(n, n2);
        }

        boolean petstateNextArrowHit(int n, int n2) {
            return VqsvPetStateUiLayout.nextHit(n, n2);
        }

        private void hoverSourceSkill(int n, int n2) {
            int n3 = this.sourceSkillIndexAt(n, n2);
            if (n3 >= 0) {
                this.sourceSkillIndex = n3;
            }
        }

        private int sourceSkillIndexAt(int n, int n2) {
            if (n < 18 || n >= 222 || n2 < 134 || n2 >= 210) {
                return -1;
            }
            int n3 = (n2 - 134) / 19;
            int n4 = this.sourceSkillScroll + n3;
            return n3 >= 0 && n3 < 4 && n4 >= 0 && n4 < this.sourceSkillCount ? n4 : -1;
        }

        private int sourceSkillTabAt(int n, int n2) {
            if (n < 18 || n >= 222 || n2 < 110 || n2 >= 132) {
                return -1;
            }
            return n < 120 ? 0 : 1;
        }

        private void hoverSourcePetSetting(int n, int n2) {
            int n3 = this.sourcePetSettingIndexAt(n, n2);
            if (n3 >= 0) {
                this.sourcePetSettingIndex = n3;
            }
        }

        private void returnToSourceSkillBrowse(String string) {
            if (this.text != null && this.text.sourceUiKind == 3) {
                this.text = null;
            }
            this.sourceSkillVisible = true;
            this.sourceSkillLearnMode = false;
            this.sourceSkillLearnConfirm = false;
            this.sourceSkillLearnDeclineConfirm = false;
            this.sourceSkillLearnReplaceMode = false;
            this.sourceSkillLearnReplaceConfirm = false;
            this.sourceSkillLearnReturnBrowse = false;
            this.sourceSkillRelearnMode = false;
            this.sourceSkillBrowseTab = 1;
            this.sourceSkillIndex = this.sourceSkillRelearnBrowseIndex;
            this.sourceSkillScroll = 0;
            this.sourceSkillLearnQueueIndex = -1;
            this.sourceSkillLearnPetIndices = new int[0];
            this.sourceSkillLearnQueueSkillIds = new int[0];
            this.sourceSkillLearnIds = new int[0];
            this.sourceSkillLearnCandidateIds = new int[0];
            this.sourceSkillLearnSelectedId = -1;
            this.refreshSourceSkillBrowseRows();
            this.session.story.trace().add("UNIFIED_DESIGN Skill relearn return browse reason=" + string + " index=" + this.sourceSkillIndex + " badges=" + this.session.inventory.currency.badges);
        }

        private void keepSourcePetSettingSelectionVisible() {
            int n = Math.max(0, this.sourcePetSettingCount - 6);
            if (this.sourcePetSettingIndex < this.sourcePetSettingScroll) {
                this.sourcePetSettingScroll = this.sourcePetSettingIndex;
            } else if (this.sourcePetSettingIndex >= this.sourcePetSettingScroll + 6) {
                this.sourcePetSettingScroll = this.sourcePetSettingIndex - 6 + 1;
            }
            this.sourcePetSettingScroll = Math.max(0, Math.min(n, this.sourcePetSettingScroll));
        }

        private int sourcePetSettingIndexAt(int n, int n2) {
            int n3;
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("petsetting.ui");
            int[] nArray = new int[]{5, 6, 7, 8, 10, 9};
            for (int i = 0; i < nArray.length && (n3 = this.sourcePetSettingScroll + i) < this.sourcePetSettingCount; ++i) {
                VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(nArray[i]);
                if (uiWidget == null || n < uiWidget.x - 18 || n > uiWidget.x + Math.max(76, uiWidget.w) + 8 || n2 < uiWidget.y - 2 || n2 > uiWidget.y + 14) continue;
                return n3;
            }
            return -1;
        }

        private void hoverSourceItemChoice(int n, int n2) {
            int n3 = this.sourceChoiceIndexAt(n, n2, this.sourceItemChoiceScroll, this.sourceItemChoiceSize());
            if (n3 >= 0) {
                this.sourceItemChoiceIndex = n3;
            }
        }

        private void hoverSourceEquipmentChoice(int n, int n2) {
            int n3 = this.sourceChoiceIndexAt(n, n2, this.sourceEquipmentChoiceScroll, this.sourceEquipmentChoiceSize());
            if (n3 >= 0) {
                this.sourceEquipmentChoiceIndex = n3;
            }
        }

        private int sourceChoiceIndexAt(int n, int n2, int n3, int n4) {
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("choice.ui");
            for (int i = 0; i < 5; ++i) {
                VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(11 + i * 5);
                if (uiWidget == null || n < uiWidget.x - 4 || n > uiWidget.x + 136 || n2 < uiWidget.y - 2 || n2 > uiWidget.y + 14) continue;
                int n5 = n3 + i;
                return n5 >= 0 && n5 < n4 ? n5 : -1;
            }
            return -1;
        }

        private static boolean sourceLeftSoftkeyHit(int n, int n2) {
            return n >= 0 && n <= 50 && n2 >= 288 && n2 < 320;
        }

        private static boolean sourceRightSoftkeyHit(int n, int n2) {
            return n >= 190 && n < 240 && n2 >= 288 && n2 < 320;
        }

        void setCameraCenter(int n, int n2) {
            VqsvSceneView.setCameraCenter(this, n, n2);
        }

        void moveCameraToward(int n, int n2, int n3) {
            VqsvSceneView.moveCameraToward(this, n, n2, n3);
        }

        boolean cameraCenteredOn(int n, int n2) {
            return VqsvSceneView.cameraCenteredOn(this, n, n2);
        }

        void followActor(int n) {
            VqsvSceneView.followActor(this, n);
        }

        void stopCameraFollow() {
            VqsvSceneView.stopCameraFollow(this);
        }

        void updateCameraFollow() {
            VqsvSceneView.updateCameraFollow(this);
        }

        private static List<Event> makeEvents() {
            ArrayList<Event> arrayList = new ArrayList<Event>();
            Scene0IntroScript.appendTo(arrayList);
            Scene1Room3EntryScript.appendTo(arrayList);
            Scene1Room0Group0Script.appendTo(arrayList);
            Scene1Room1BunnyScript.appendTo(arrayList);
            Scene1Room0Group2ElderScript.appendTo(arrayList);
            Scene1Room0Group3PetScript.appendTo(arrayList);
            Scene1Room0Group6ElderBattleScript.appendTo(arrayList);
            return arrayList;
        }

        void prepareTransition(int n, int n2, int n3, int n4) {
            VqsvFreeWorldRuntime.prepareTransition(this, n, n2, n3, n4);
        }

        void prepareTransition(int n, int n2, int n3, int n4, int n5) {
            VqsvFreeWorldRuntime.prepareTransition(this, n, n2, n3, n4, n5);
        }

        void markWorldTransition(int n, int n2, int n3) {
            VqsvFreeWorldRuntime.markWorldTransition(this, n, n2, n3);
        }

        boolean trySourceTransition(int n, int n2, int n3, int n4, int n5) {
            return VqsvFreeWorldRuntime.trySourceTransition(this, n, n2, n3, n4, n5);
        }

        private void reloadBlankRoom(int n, int n2) {
            this.session.world.useMap = false;
            this.mapRenderer = null;
            this.session.world.followActorId = -1;
            Actor[] actorArray = VqsvSceneActors.makeActors();
            for (int i = 0; i < actorArray.length; ++i) {
                this.actors[i] = actorArray[i];
            }
            this.setCameraCenter(n, n2);
        }

        void reloadBlankRoomCenteredOnActor(int n) {
            this.reloadBlankRoom(0, 0);
            Actor actor = this.actors[n];
            this.setCameraCenter(actor.x, actor.y);
        }

        void loadBlankWorldRoom(int n, int n2, int n3, int n4) {
            this.session.world.currentSceneId = n;
            this.session.world.currentRoomIndex = n2;
            this.tempSprites.clear();
            this.worldUi.visible = false;
            this.worldUi.clearRoomTitle();
            this.reloadBlankRoom(n3, n4);
        }

        void loadScene7Room2(int n, int n2) {
            VqsvSceneLoaders.loadScene7Room2(this, n, n2);
        }

        void loadRoom1(int n, int n2) {
            VqsvSceneLoaders.loadRoom1(this, n, n2);
        }

        void loadScene5Room3(int n, int n2) {
            VqsvSceneLoaders.loadScene5Room3(this, n, n2);
        }

        void loadScene1Room3Entry(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room3Entry(this, n, n2);
        }

        void loadScene1Room3FreeWorld(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room3FreeWorld(this, n, n2);
        }

        void loadScene1Room4(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room4(this, n, n2);
        }

        void loadScene1Room5(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room5(this, n, n2);
        }

        void loadScene1Room6(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room6(this, n, n2);
        }

        void loadScene1Room0(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room0(this, n, n2);
        }

        void loadScene1Room1(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room1(this, n, n2);
        }

        void loadScene1Room2(int n, int n2) {
            VqsvSceneLoaders.loadScene1Room2(this, n, n2);
        }

        void loadScene2Room1(int n, int n2) {
            VqsvSceneLoaders.loadScene2Room1(this, n, n2);
        }

        void loadWorldRoom(int n, int n2, int n3, int n4) {
            VqsvSceneLoaders.loadWorldRoom(this, n, n2, n3, n4);
        }

        void loadWorldRoomWithoutMapLoading(int n, int n2, int n3, int n4) {
            VqsvSceneLoaders.loadWorldRoomWithoutMapLoading(this, n, n2, n3, n4);
        }

        void loadScene11Room4(int n, int n2) {
            VqsvSceneLoaders.loadScene11Room4(this, n, n2);
        }

        void loadScene11Room5(int n, int n2) {
            VqsvSceneLoaders.loadScene11Room5(this, n, n2);
        }

        void loadScene11Room6(int n, int n2) {
            VqsvSceneLoaders.loadScene11Room6(this, n, n2);
        }

        void loadScene11Room7(int n, int n2) {
            VqsvSceneLoaders.loadScene11Room7(this, n, n2);
        }

        void spawnActorEffect(int n, int n2) {
            if (n == -1 || n >= 0 && n < this.actors.length && this.actors[n] != null) {
                this.tempSprites.add(new TempSprite(n, n2, 120));
            }
        }

        void op5ActorEffect(int n, int n2, int n3, int n4, int n5) {
            VqsvSourceEffects.op5ActorEffect(this, n, n2, n3, n4, n5);
        }

        Blocking op24ViewportShake(int n, int n2, int n3) {
            return VqsvSourceEffects.op24ViewportShake(this, n, n2, n3);
        }

        void setPlayerPositionApprox(int n, int n2) {
            VqsvFreeWorldRuntime.setPlayerPositionApprox(this, n, n2);
        }

        void placePlayerAtTransitionActorApprox(int n, int n2) {
            VqsvFreeWorldRuntime.placePlayerAtTransitionActorApprox(this, n, n2);
        }

        void tickFreeWorldPlayer() {
            VqsvFreeWorldRuntime.tickFreeWorldPlayer(this);
        }

        void tickFreeWorldPlayerWithoutEncounters() {
            VqsvFreeWorldRuntime.tickFreeWorldPlayerWithoutEncounters(this);
        }

        boolean playerIntersectsSourceRect(int n, int n2, int n3, int n4) {
            return VqsvFreeWorldRuntime.playerIntersectsSourceRect(this, n, n2, n3, n4);
        }

        boolean playerSourcePointInRect(int n, int n2, int n3, int n4) {
            return VqsvFreeWorldRuntime.playerSourcePointInRect(this, n, n2, n3, n4);
        }

        boolean playerIntersectsActorSourceMask(int n, boolean bl) {
            return VqsvFreeWorldRuntime.playerIntersectsActorSourceMask(this, n, bl);
        }

        boolean playerIntersectsSourceTransitionMask(int n) {
            return VqsvFreeWorldRuntime.playerIntersectsSourceTransitionMask(this, n);
        }

        boolean playerInteractsActorSourceMask(int n) {
            return VqsvFreeWorldRuntime.playerInteractsActorSourceMask(this, n);
        }

        void stopPlayerForSourceEvent() {
            VqsvFreeWorldRuntime.stopPlayerForSourceEvent(this);
        }

        Blocking op17Item(int n, int n2, int n3) {
            return VqsvSourceOps.op17Item(this, n, n2, n3);
        }

        Blocking op18Material(int n, int n2, int n3) {
            return VqsvSourceOps.op18Material(this, n, n2, n3);
        }

        void op39RefreshPets() {
            VqsvSourceEffects.op39RefreshPets(this);
        }

        void op25SetGameFlag(int n) {
            VqsvSourceEffects.op25SetGameFlag(this, n);
        }

        Blocking op9SourceEffect(String string, int ... nArray) {
            return VqsvSourceEffects.op9SourceEffect(this, string, nArray);
        }

        void op67SetBattleActor(int n) {
            VqsvSourceEffects.op67SetBattleActor(this, n);
        }

        Blocking op31CurrencyReward(int n, int n2, int n3) {
            return VqsvSourceOps.op31CurrencyReward(this, n, n2, n3);
        }

        Blocking op19SpecialReward(int n, int n2) {
            return VqsvSourceOps.op19SpecialReward(this, n, n2);
        }

        void op56ActorVisibility(int n, int[] nArray, int[] nArray2) {
            VqsvSourceEffects.op56ActorVisibility(this, n, nArray, nArray2);
        }

        void sourceSetMainTaskProgress(int n, String string) {
            this.session.story.mainTaskProgress = Math.max(0, n);
            this.session.story.trace().add("PORTED source game.e.G main task progress=" + this.session.story.mainTaskProgress + " via " + string);
        }

        void sourceAcceptBranchTask(int n) {
            this.sourceBranchQuests.accept(this, n);
        }

        void sourceUnlockBranchTask(int n, int n2) {
            this.sourceBranchQuests.unlockOrUpdate(this, n, n2);
        }

        void sourceCompleteBranchTask(int n) {
            this.sourceBranchQuests.complete(this, n);
        }

        void sourceRefreshBqTaskMarkers() {
            this.sourceBranchQuests.refreshBqTaskMarkers(this);
        }

        int sourceBranchTaskStatus(int n) {
            return this.sourceBranchQuests.status(n);
        }

        boolean sourcePetRecordObtained(int n, int n2) {
            boolean bl = this.session.progression.collection.collected(n2);
            this.session.story.trace().add("PORTED source game.j.a(category,species)=" + (bl ? (byte)2 : this.session.progression.collection.status(n2)) + " category=" + n + " species=" + n2);
            return bl;
        }

        Blocking op10PlayerTimedAction(int n, int n2, int n3) {
            return new Op10PlayerTimedAction(n, n2, n3);
        }

        private static final class EvolutionNoticeBlocking
        implements Blocking {
            final boolean detailed;

            EvolutionNoticeBlocking(boolean bl) {
                this.detailed = bl;
            }

            @Override
            public boolean tick(Scene scene) {
                if (scene.text != null && scene.text.readyForKey && scene.consumeConfirm()) {
                    scene.text.confirm();
                    if (this.detailed) {
                        scene.session.progression.evolutionTutorialPending = true;
                    }
                    return true;
                }
                return false;
            }
        }
    }
}

