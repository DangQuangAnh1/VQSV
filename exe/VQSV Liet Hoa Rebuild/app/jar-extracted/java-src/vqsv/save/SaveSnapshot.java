/*
 * Decompiled with CFR 0.152.
 */
package vqsv.save;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.pet.data.PetTraitProfileVersion;
import vqsv.status.StatusInstance;
import vqsv.status.StatusLifecycle;
import vqsv.status.StatusState;
import vqsv.world.StoryRetryCheckpointState;
import vqsv.world.WorldResumeMode;

public final class SaveSnapshot {
    public final int schemaVersion;
    public final PetStatProfileVersion petStatProfileVersion;
    public final PetTraitProfileVersion petTraitProfileVersion;
    public final String statusProfileVersion;
    public final World world;
    public final Player player;
    public final List<Actor> actors;
    public final Story story;
    public final Inventory inventory;
    public final Fashion fashion;
    public final Progression progression;
    public final Pets pets;
    public final Runtime runtime;

    public SaveSnapshot(int n, PetStatProfileVersion petStatProfileVersion, PetTraitProfileVersion petTraitProfileVersion, String string, World world, Player player, List<Actor> list, Story story, Inventory inventory, Fashion fashion, Progression progression, Pets pets, Runtime runtime) {
        this.schemaVersion = n;
        this.petStatProfileVersion = Objects.requireNonNull(petStatProfileVersion, "petStatProfileVersion");
        this.petTraitProfileVersion = Objects.requireNonNull(petTraitProfileVersion, "petTraitProfileVersion");
        this.statusProfileVersion = Objects.requireNonNull(string, "statusProfileVersion");
        this.world = Objects.requireNonNull(world, "world");
        this.player = Objects.requireNonNull(player, "player");
        this.actors = SaveSnapshot.immutableList(list);
        this.story = Objects.requireNonNull(story, "story");
        this.inventory = Objects.requireNonNull(inventory, "inventory");
        this.fashion = Objects.requireNonNull(fashion, "fashion");
        this.progression = Objects.requireNonNull(progression, "progression");
        this.pets = Objects.requireNonNull(pets, "pets");
        this.runtime = Objects.requireNonNull(runtime, "runtime");
    }

    private static List<StatusInstance> legacyDurableDebuffs(short[][] sArray) {
        StatusState statusState = new StatusState();
        StatusLifecycle.restoreLegacy(statusState, new short[0][0], sArray, -1, -1);
        return statusState.snapshot(1);
    }

    private static List<StatusInstance> copyStatuses(List<StatusInstance> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>(list.size());
        for (StatusInstance statusInstance : list) {
            arrayList.add(statusInstance.copy());
        }
        return Collections.unmodifiableList(arrayList);
    }

    private static int[] copy(int[] nArray) {
        return nArray == null ? new int[]{} : Arrays.copyOf(nArray, nArray.length);
    }

    private static byte[] copy(byte[] byArray) {
        return byArray == null ? new byte[]{} : Arrays.copyOf(byArray, byArray.length);
    }

    private static boolean[] copy(boolean[] blArray) {
        return blArray == null ? new boolean[]{} : Arrays.copyOf(blArray, blArray.length);
    }

    private static short[][] copy(short[][] sArray) {
        if (sArray == null) {
            return new short[0][];
        }
        short[][] sArrayArray = new short[sArray.length][];
        for (int i = 0; i < sArray.length; ++i) {
            short[] sArray2 = sArray[i];
            sArrayArray[i] = sArray2 == null ? new short[]{} : Arrays.copyOf(sArray2, sArray2.length);
        }
        return sArrayArray;
    }

    private static <T> List<T> immutableList(List<T> list) {
        return Collections.unmodifiableList(new ArrayList(Objects.requireNonNull(list, "values")));
    }

    private static <K, V> Map<K, V> immutableMap(Map<K, V> map) {
        return Collections.unmodifiableMap(new LinkedHashMap<K, V>(Objects.requireNonNull(map, "values")));
    }

    public static final class World {
        public final Integer eventIndex;
        public final int sceneId;
        public final int roomIndex;
        public final boolean hasTypedResumeMode;
        public final WorldResumeMode resumeMode;
        public final int cameraX;
        public final int cameraY;
        public final List<String> openedChests;
        public final List<Integer> sourceWorldFlags;
        public final List<WorldActorPosition> actorPositionOverrides;

        public World(Integer n, int n2, int n3, boolean bl, WorldResumeMode worldResumeMode, int n4, int n5, List<String> list, List<Integer> list2, List<WorldActorPosition> list3) {
            this.eventIndex = n;
            this.sceneId = n2;
            this.roomIndex = n3;
            this.hasTypedResumeMode = bl;
            this.resumeMode = Objects.requireNonNull(worldResumeMode, "resumeMode");
            this.cameraX = n4;
            this.cameraY = n5;
            this.openedChests = SaveSnapshot.immutableList(list);
            this.sourceWorldFlags = SaveSnapshot.immutableList(list2);
            this.actorPositionOverrides = SaveSnapshot.immutableList(list3);
        }
    }

    public static final class Player {
        public final Integer x;
        public final Integer y;
        public final Integer direction;
        public final Boolean visible;

        public Player(Integer n, Integer n2, Integer n3, Boolean bl) {
            this.x = n;
            this.y = n2;
            this.direction = n3;
            this.visible = bl;
        }
    }

    public static final class Story {
        public final int mainTaskProgress;
        public final int actorCount;
        public final Map<String, Byte> eventStates;
        public final List<BranchTask> branchTasks;

        public Story(int n, int n2, Map<String, Byte> map, List<BranchTask> list) {
            this.mainTaskProgress = n;
            this.actorCount = n2;
            this.eventStates = SaveSnapshot.immutableMap(map);
            this.branchTasks = SaveSnapshot.immutableList(list);
        }
    }

    public static final class Inventory {
        public final int money;
        public final int badges;
        public final Map<Integer, BagEntry> bagItems;
        public final List<EquipmentEntry> equipmentItems;
        public final List<MaterialEntry> materialItems;
        public final Map<Integer, SpecialRewardEntry> specialRewards;

        public Inventory(int n, int n2, Map<Integer, BagEntry> map, List<EquipmentEntry> list, List<MaterialEntry> list2, Map<Integer, SpecialRewardEntry> map2) {
            this.money = n;
            this.badges = n2;
            this.bagItems = SaveSnapshot.immutableMap(map);
            this.equipmentItems = SaveSnapshot.immutableList(list);
            this.materialItems = SaveSnapshot.immutableList(list2);
            this.specialRewards = SaveSnapshot.immutableMap(map2);
        }
    }

    public static final class Fashion {
        public final String profileVersion;
        public final String selectedStableKey;
        public final List<String> ownedStableKeys;
        public final FashionEconomy economy;

        public Fashion(String string, String string2, List<String> list, FashionEconomy fashionEconomy) {
            this.profileVersion = Objects.requireNonNull(string, "profileVersion");
            this.selectedStableKey = Objects.requireNonNull(string2, "selectedStableKey");
            this.ownedStableKeys = SaveSnapshot.immutableList(list);
            this.economy = Objects.requireNonNull(fashionEconomy, "economy");
        }
    }

    public static final class Progression {
        private final int[] badgeAchieved;
        private final int[] badgeEnhanced;
        private final byte[] collectionStates;
        private final boolean[] convenienceRewardsClaimed;
        public final long playTimeMillis;
        public final boolean gameCf;
        public final int avoidMonsterTicks;
        public final int avoidMonsterElapsed;
        public final boolean battleLoseReviveArmed;
        public final int battleLoseWorldMode;
        public final long dailyBadgeLastClaimEpochMillis;
        public final long dailyBadgeLastClaimPlayTimeMillis;
        public final long nguyenMocRaceWindowStartEpochMillis;
        public final int nguyenMocRaceAttemptCount;
        public final boolean nguyenMocRacePetRewardClaimed;
        public final long regionalCommissionWindowStartEpochMillis;
        public final int regionalCommissionCount;
        public final int petBankExpansionPurchases;
        public final RainbowCharms rainbowCharms;
        private final List<String> redeemedGiftCodes;
        public final boolean evolutionNoticeArmed;
        public final boolean eggActive;
        public final int eggActiveItemId;
        public final int eggType;
        public final int eggProgress;
        public final long eggDrawSeed;
        public final long eggDrawIndex;
        private final int[] eggKnownSpecies;
        private final int[] rideBlocked;
        public final int rideActiveIndex;
        public final int playerMoveSpeed;
        public final RecoveryCheckpoint recoveryCheckpoint;
        public final StoryRetryCheckpoint storyRetryCheckpoint;

        public Progression(int[] nArray, int[] nArray2, byte[] byArray, boolean[] blArray, long l, boolean bl, int n, int n2, boolean bl2, int n3, long l2, long l3, long l4, int n4, boolean bl3, long l5, int n5, int n6, RainbowCharms rainbowCharms, List<String> list, boolean bl4, boolean bl5, int n7, int n8, int n9, long l6, long l7, int[] nArray3, int[] nArray4, int n10, int n11, RecoveryCheckpoint recoveryCheckpoint, StoryRetryCheckpoint storyRetryCheckpoint) {
            this.badgeAchieved = SaveSnapshot.copy(nArray);
            this.badgeEnhanced = SaveSnapshot.copy(nArray2);
            this.collectionStates = SaveSnapshot.copy(byArray);
            this.convenienceRewardsClaimed = SaveSnapshot.copy(blArray);
            this.playTimeMillis = Math.max(0L, l);
            this.gameCf = bl;
            this.avoidMonsterTicks = n;
            this.avoidMonsterElapsed = n2;
            this.battleLoseReviveArmed = bl2;
            this.battleLoseWorldMode = n3;
            this.dailyBadgeLastClaimEpochMillis = Math.max(0L, l2);
            this.dailyBadgeLastClaimPlayTimeMillis = Math.max(0L, l3);
            this.nguyenMocRaceWindowStartEpochMillis = Math.max(0L, l4);
            this.nguyenMocRaceAttemptCount = Math.max(0, n4);
            this.nguyenMocRacePetRewardClaimed = bl3;
            this.regionalCommissionWindowStartEpochMillis = Math.max(0L, l5);
            this.regionalCommissionCount = Math.max(0, n5);
            if (n6 < 0 || n6 > 3) {
                throw new IllegalArgumentException("Invalid Pet-bank expansion purchases.");
            }
            this.petBankExpansionPurchases = n6;
            this.rainbowCharms = Objects.requireNonNull(rainbowCharms, "rainbowCharms");
            this.redeemedGiftCodes = SaveSnapshot.immutableList(list);
            this.evolutionNoticeArmed = bl4;
            this.eggActive = bl5;
            this.eggActiveItemId = Math.max(0, n7);
            this.eggType = n8;
            this.eggProgress = n9;
            this.eggDrawSeed = l6;
            if (l7 < 0L) {
                throw new IllegalArgumentException("Invalid egg draw index.");
            }
            this.eggDrawIndex = l7;
            this.eggKnownSpecies = SaveSnapshot.copy(nArray3);
            this.rideBlocked = SaveSnapshot.copy(nArray4);
            this.rideActiveIndex = n10;
            this.playerMoveSpeed = n11;
            this.recoveryCheckpoint = Objects.requireNonNull(recoveryCheckpoint, "recoveryCheckpoint");
            this.storyRetryCheckpoint = Objects.requireNonNull(storyRetryCheckpoint, "storyRetryCheckpoint");
        }

        public int[] eggKnownSpecies() {
            return SaveSnapshot.copy(this.eggKnownSpecies);
        }

        public List<String> redeemedGiftCodes() {
            return this.redeemedGiftCodes;
        }

        public int[] badgeAchieved() {
            return SaveSnapshot.copy(this.badgeAchieved);
        }

        public int[] badgeEnhanced() {
            return SaveSnapshot.copy(this.badgeEnhanced);
        }

        public byte[] collectionStates() {
            return SaveSnapshot.copy(this.collectionStates);
        }

        public boolean[] convenienceRewardsClaimed() {
            return SaveSnapshot.copy(this.convenienceRewardsClaimed);
        }

        public int[] rideBlocked() {
            return SaveSnapshot.copy(this.rideBlocked);
        }
    }

    public static final class Pets {
        public final int refreshOperations;
        public final List<Pet> roster;
        public final List<Pet> bank;

        public Pets(int n, List<Pet> list, List<Pet> list2) {
            this.refreshOperations = n;
            this.roster = SaveSnapshot.immutableList(list);
            this.bank = SaveSnapshot.immutableList(list2);
        }
    }

    public static final class Runtime {
        public final boolean speedX2;

        public Runtime(boolean bl) {
            this.speedX2 = bl;
        }
    }

    public static final class Pet {
        public final int slot;
        public final int speciesId;
        public final int level;
        public final int quality;
        public final int nature;
        public final int physicalTraitId;
        public final int refreshCount;
        public final int specialUseId;
        public final int heldEquipmentId;
        public final int battleSideFlag;
        public final int currentHp;
        public final int maxHpAtSave;
        public final int experience;
        public final int visualSpriteId;
        private final int[] skillIds;
        private final int[] skillCooldowns;
        private final short[][] buffSlots;
        private final short[][] debuffSlots;
        private final List<StatusInstance> durableStatuses;

        public Pet(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, int n12, int n13, int n14, int[] nArray, int[] nArray2, short[][] sArray, short[][] sArray2) {
            this(n, n2, n3, n4, n5, n6, n7, n8, n9, n10, n11, n12, n13, n14, nArray, nArray2, sArray, sArray2, SaveSnapshot.legacyDurableDebuffs(sArray2));
        }

        public Pet(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, int n12, int n13, int n14, int[] nArray, int[] nArray2, short[][] sArray, short[][] sArray2, List<StatusInstance> list) {
            this.slot = n;
            this.speciesId = n2;
            this.level = n3;
            this.quality = n4;
            this.nature = n5;
            this.physicalTraitId = n6;
            this.refreshCount = n7;
            this.specialUseId = n8;
            this.heldEquipmentId = n9;
            this.battleSideFlag = n10;
            this.currentHp = n11;
            this.maxHpAtSave = n12;
            this.experience = n13;
            this.visualSpriteId = n14;
            this.skillIds = SaveSnapshot.copy(nArray);
            this.skillCooldowns = SaveSnapshot.copy(nArray2);
            this.buffSlots = SaveSnapshot.copy(sArray);
            this.debuffSlots = SaveSnapshot.copy(sArray2);
            this.durableStatuses = SaveSnapshot.copyStatuses(list);
        }

        public int[] skillIds() {
            return SaveSnapshot.copy(this.skillIds);
        }

        public int[] skillCooldowns() {
            return SaveSnapshot.copy(this.skillCooldowns);
        }

        public short[][] buffSlots() {
            return SaveSnapshot.copy(this.buffSlots);
        }

        public short[][] debuffSlots() {
            return SaveSnapshot.copy(this.debuffSlots);
        }

        public List<StatusInstance> durableStatuses() {
            return SaveSnapshot.copyStatuses(this.durableStatuses);
        }
    }

    public static final class StoryRetryCheckpoint {
        public final String checkpointId;
        public final String battleDescriptorKey;
        public final String tableauKey;
        public final StoryRetryCheckpointState.State state;
        public final int sceneId;
        public final int roomIndex;
        public final int groupIndex;
        public final int retryPhase;
        public final int playerX;
        public final int playerY;
        public final int playerDirection;
        private final int[] companionRoster;

        public StoryRetryCheckpoint(String string, String string2, String string3, StoryRetryCheckpointState.State state, int n, int n2, int n3, int n4, int n5, int n6, int n7, int[] nArray) {
            this.checkpointId = Objects.requireNonNull(string, "checkpointId");
            this.battleDescriptorKey = Objects.requireNonNull(string2, "battleDescriptorKey");
            this.tableauKey = Objects.requireNonNull(string3, "tableauKey");
            this.state = Objects.requireNonNull(state, "state");
            this.sceneId = n;
            this.roomIndex = n2;
            this.groupIndex = n3;
            this.retryPhase = n4;
            this.playerX = n5;
            this.playerY = n6;
            this.playerDirection = n7;
            this.companionRoster = SaveSnapshot.copy(nArray);
        }

        public int[] companionRoster() {
            return SaveSnapshot.copy(this.companionRoster);
        }

        public static StoryRetryCheckpoint none() {
            return new StoryRetryCheckpoint("", "", "", StoryRetryCheckpointState.State.NONE, -1, -1, -1, -1, 0, 0, 0, new int[0]);
        }
    }

    public static final class RecoveryCheckpoint {
        public final String checkpointId;
        public final int sceneId;
        public final int roomIndex;
        public final int transitionActorId;

        public RecoveryCheckpoint(String string, int n, int n2, int n3) {
            this.checkpointId = Objects.requireNonNull(string, "checkpointId");
            this.sceneId = n;
            this.roomIndex = n2;
            this.transitionActorId = n3;
        }
    }

    public static final class RainbowCharms {
        public final Map<Integer, Integer> tiers;
        public final int survivalId;
        public final int tacticalId;
        public final int explorationId;
        public final boolean starterClaimed;

        public RainbowCharms(Map<Integer, Integer> map, int n, int n2, int n3, boolean bl) {
            this.tiers = SaveSnapshot.immutableMap(map);
            this.survivalId = n;
            this.tacticalId = n2;
            this.explorationId = n3;
            this.starterClaimed = bl;
        }
    }

    public static final class SpecialRewardEntry {
        public final int id;
        public final boolean unlocked;
        public final int stackCount;

        public SpecialRewardEntry(int n, boolean bl, int n2) {
            this.id = n;
            this.unlocked = bl;
            this.stackCount = n2;
        }
    }

    public static final class MaterialEntry {
        public final int id;
        public final int count;

        public MaterialEntry(int n, int n2) {
            this.id = n;
            this.count = n2;
        }
    }

    public static final class EquipmentEntry {
        public final int id;
        public final boolean equipped;

        public EquipmentEntry(int n, boolean bl) {
            this.id = n;
            this.equipped = bl;
        }
    }

    public static final class BagEntry {
        public final int id;
        public final int count;
        public final int bagChannel;
        public final boolean keepAtZero;

        public BagEntry(int n, int n2, int n3, boolean bl) {
            this.id = n;
            this.count = n2;
            this.bagChannel = n3;
            this.keepAtZero = bl;
        }
    }

    public static final class FashionEconomy {
        public final String profileVersion;
        public final String poolVersion;
        public final int blindBagCount;
        public final int fragmentCount;
        public final long drawSeed;
        public final long drawIndex;

        public FashionEconomy(String string, String string2, int n, int n2, long l, long l2) {
            this.profileVersion = Objects.requireNonNull(string, "fashion economy profileVersion");
            this.poolVersion = Objects.requireNonNull(string2, "fashion poolVersion");
            this.blindBagCount = n;
            this.fragmentCount = n2;
            this.drawSeed = l;
            this.drawIndex = l2;
        }
    }

    public static final class BranchTask {
        public final int taskId;
        public final int status;

        public BranchTask(int n, int n2) {
            this.taskId = n;
            this.status = n2;
        }
    }

    public static final class Actor {
        public final int index;
        public final Integer x;
        public final Integer y;
        public final Integer direction;
        public final Boolean visible;

        public Actor(int n, Integer n2, Integer n3, Integer n4, Boolean bl) {
            this.index = n;
            this.x = n2;
            this.y = n3;
            this.direction = n4;
            this.visible = bl;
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
    }
}

