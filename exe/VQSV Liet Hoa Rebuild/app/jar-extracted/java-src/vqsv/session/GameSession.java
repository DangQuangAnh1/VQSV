/*
 * Decompiled with CFR 0.152.
 */
package vqsv.session;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import vqsv.battle.ui.VqsvBattleUiMode;
import vqsv.charm.RainbowCharmState;
import vqsv.fashion.WardrobeState;
import vqsv.inventory.BagItemState;
import vqsv.inventory.CurrencyState;
import vqsv.inventory.EquipmentState;
import vqsv.inventory.MaterialStack;
import vqsv.inventory.SpecialRewardState;
import vqsv.progression.BadgeProgression;
import vqsv.progression.EggProgression;
import vqsv.progression.EvolutionProgression;
import vqsv.progression.PetCollectionProgression;
import vqsv.progression.PlayTimeProgression;
import vqsv.progression.RideProgression;
import vqsv.quest.BranchTask;
import vqsv.quest.QuestMarker;
import vqsv.world.RecoveryCheckpointState;
import vqsv.world.StoryRetryCheckpointState;
import vqsv.world.WorldResumeMode;
import vqsv.world.event.VqsvEventState;

public final class GameSession<A, U> {
    public final WorldState world;
    public final StoryState story = new StoryState();
    public final PetState pets = new PetState();
    public final InventoryState inventory = new InventoryState();
    public final ProgressionState progression = new ProgressionState();
    public final WardrobeState fashion = new WardrobeState();
    public final RuntimeState<A, U> runtime;

    public GameSession(int n, int n2, U u) {
        this.world = new WorldState(n, n2);
        this.runtime = new RuntimeState(u);
    }

    public static final class StoryState {
        public final VqsvEventState eventState = new VqsvEventState();
        public int mainTaskProgress;
        public final List<BranchTask> branchTasks = new ArrayList<BranchTask>();
        public final List<QuestMarker> questMarkers = new ArrayList<QuestMarker>();

        public List<String> trace() {
            return this.eventState.trace();
        }
    }

    public static final class PetState {
        public final List<vqsv.pet.PetState> roster = new ArrayList<vqsv.pet.PetState>();
        public final List<vqsv.pet.PetState> bank = new ArrayList<vqsv.pet.PetState>();
        public int refreshOperations;
    }

    public static final class InventoryState {
        public final CurrencyState currency = new CurrencyState();
        public final Map<Integer, BagItemState> bagItems = new HashMap<Integer, BagItemState>();
        public final Map<Integer, SpecialRewardState> specialRewards = new HashMap<Integer, SpecialRewardState>();
        public final List<EquipmentState> equipmentItems = new ArrayList<EquipmentState>();
        public final List<MaterialStack> materialItems = new ArrayList<MaterialStack>();
    }

    public static final class ProgressionState {
        public final BadgeProgression badges = new BadgeProgression();
        public final PetCollectionProgression collection = new PetCollectionProgression();
        public final PlayTimeProgression playTime = new PlayTimeProgression();
        public int avoidMonsterTicks;
        public int avoidMonsterElapsed;
        public int encounterStepsRemaining = -1;
        public boolean battleLoseReviveArmed;
        public int battleLoseWorldMode;
        public final RecoveryCheckpointState recoveryCheckpoint = new RecoveryCheckpointState();
        public final StoryRetryCheckpointState storyRetryCheckpoint = new StoryRetryCheckpointState();
        public long dailyBadgeLastClaimEpochMillis;
        public long dailyBadgeLastClaimPlayTimeMillis;
        public long nguyenMocRaceWindowStartEpochMillis;
        public int nguyenMocRaceAttemptCount;
        public boolean nguyenMocRacePetRewardClaimed;
        public long regionalCommissionWindowStartEpochMillis;
        public int regionalCommissionCount;
        public int petBankExpansionPurchases;
        public final RainbowCharmState rainbowCharms = new RainbowCharmState();
        public final Set<String> redeemedGiftCodes = new TreeSet<String>();
        public final EggProgression egg = new EggProgression();
        public final RideProgression ride = new RideProgression();
        public boolean gameCf;
        public final EvolutionProgression evolution = new EvolutionProgression();
        public int evolutionMode;
        public int evolutionNoticeIndex;
        public boolean evolutionNoticeArmed;
        public int evolutionTutorialU = -1;
        public boolean evolutionTutorialPending;
    }

    public static final class WorldState {
        public int eventIndex;
        public int currentSceneId = -1;
        public int currentRoomIndex = -1;
        public int cameraX;
        public int cameraY;
        public int playerX;
        public int playerY;
        public boolean transmitConfirmed;
        public int transmitScene = -1;
        public int transmitRoom = -1;
        public int transmitX = -1;
        public int transmitY = -1;
        public int transmitG = -1;
        public int transmitT;
        public boolean useMap;
        public int followActorId = -1;
        public int worldEventActor = -1;
        public int battleEventActor = -1;
        public int transitionCenterX;
        public int transitionCenterY;
        public int transitionWidth;
        public int transitionHeight;
        public int transitionDirection;
        public int nextWorldF = -1;
        public int nextWorldG = -1;
        public int nextWorldActor = -1;
        public WorldResumeMode resumeMode = WorldResumeMode.LINEAR_EVENTS;
        public final Set<String> openedChests = new HashSet<String>();
        public final Set<Integer> sourceWorldFlags = new HashSet<Integer>();
        public final Map<String, WorldActorPosition> actorPositionOverrides = new HashMap<String, WorldActorPosition>();

        public void rememberActorPosition(int n, int n2, int n3, int n4, int n5) {
            WorldActorPosition worldActorPosition = new WorldActorPosition(n, n2, n3, n4, n5);
            this.actorPositionOverrides.put(worldActorPosition.key(), worldActorPosition);
        }

        public WorldActorPosition actorPosition(int n, int n2, int n3) {
            return this.actorPositionOverrides.get(WorldActorPosition.key(n, n2, n3));
        }

        public void forgetActorPosition(int n, int n2, int n3) {
            this.actorPositionOverrides.remove(WorldActorPosition.key(n, n2, n3));
        }

        private WorldState(int n, int n2) {
            this.transitionWidth = n;
            this.transitionHeight = n2;
        }
    }

    public static final class RuntimeState<A, U> {
        public A activity;
        public final U ui;
        public int battleOverlayTicks;
        public VqsvBattleUiMode battleUiMode = VqsvBattleUiMode.COMMAND;
        public int battleUiModeStartTick;
        public String battleStateName = "";
        public boolean speedX2;
        public boolean nguyenMocRaceActive;
        public int nguyenMocRaceCountdownValue;
        public int nguyenMocRaceCountdownTicks;
        public long nguyenMocRaceStartMillis;

        private RuntimeState(U u) {
            this.ui = u;
        }
    }

    public static final class WorldActorPosition {
        public final int sceneId;
        public final int roomIndex;
        public final int actorId;
        public final int x;
        public final int y;

        public WorldActorPosition(int n, int n2, int n3, int n4, int n5) {
            this.sceneId = n;
            this.roomIndex = n2;
            this.actorId = n3;
            this.x = n4;
            this.y = n5;
        }

        public String key() {
            return WorldActorPosition.key(this.sceneId, this.roomIndex, this.actorId);
        }

        private static String key(int n, int n2, int n3) {
            return n + ":" + n2 + ":" + n3;
        }
    }
}

