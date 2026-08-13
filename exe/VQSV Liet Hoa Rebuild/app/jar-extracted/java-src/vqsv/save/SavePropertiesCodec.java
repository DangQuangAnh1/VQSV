/*
 * Decompiled with CFR 0.152.
 */
package vqsv.save;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeSet;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.fashion.FashionEconomyState;
import vqsv.fashion.WardrobeState;
import vqsv.pet.data.PetTraitProfileVersion;
import vqsv.pet.data.PetTraitRoller;
import vqsv.save.SaveSnapshot;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;
import vqsv.status.StatusLifecycle;
import vqsv.status.StatusState;
import vqsv.status.UnifiedStatusCatalog;
import vqsv.world.StoryRetryCheckpointState;
import vqsv.world.WorldResumeMode;

public final class SavePropertiesCodec {
    private static final int TAT_TRUNG_CAU_RECALL_VERSION = 14;
    private static final int DAILY_BADGE_PLAY_TIME_VERSION = 15;
    private static final int PET_BANK_EXPANSION_VERSION = 16;
    private static final int EGG_QUEUE_VERSION = 17;
    private static final int WIDE_SKILL_ID_VERSION = 18;
    private static final int V4_EGG_TYPE_VERSION = 19;
    private static final int RAINBOW_TEAM_CHARM_VERSION = 20;
    public static final int VERSION = 20;
    private static final int LEGACY_VERSION = 1;
    private static final int PROFILED_VERSION = 2;
    private static final int TRAIT_VERSION = 3;
    private static final int STATUS_VERSION = 4;
    private static final int UNIFIED_STATUS_VERSION = 5;
    private static final int UNIFIED_SPECIES_VERSION = 6;
    private static final int FASHION_VERSION = 7;
    private static final int FASHION_ECONOMY_VERSION = 8;
    private static final int DAILY_BADGE_REWARD_VERSION = 9;
    private static final int REPEATABLE_ECONOMY_VERSION = 10;
    private static final int CHECKPOINT_VERSION = 11;
    private static final int GIFT_CODE_VERSION = 12;
    private static final int EGG_DRAW_VERSION = 13;

    public Properties encode(SaveSnapshot saveSnapshot) {
        Properties properties = new Properties();
        properties.setProperty("version", String.valueOf(20));
        properties.setProperty("petStatProfileVersion", saveSnapshot.petStatProfileVersion.runtimeToken());
        if (!saveSnapshot.petTraitProfileVersion.persistable()) {
            throw new IllegalArgumentException("Cannot encode an unassigned Pet trait profile.");
        }
        properties.setProperty("petTraitProfileVersion", saveSnapshot.petTraitProfileVersion.token());
        if (!"unified-status-v1".equals(saveSnapshot.statusProfileVersion)) {
            throw new IllegalArgumentException("Cannot encode unsupported status profile " + saveSnapshot.statusProfileVersion + ".");
        }
        properties.setProperty("statusProfileVersion", saveSnapshot.statusProfileVersion);
        properties.setProperty("eventIndex", String.valueOf(saveSnapshot.world.eventIndex == null ? 0 : saveSnapshot.world.eventIndex));
        properties.setProperty("scene", String.valueOf(saveSnapshot.world.sceneId));
        properties.setProperty("room", String.valueOf(saveSnapshot.world.roomIndex));
        properties.setProperty("worldResumeMode", saveSnapshot.world.resumeMode.name());
        properties.setProperty("camera", saveSnapshot.world.cameraX + "," + saveSnapshot.world.cameraY);
        properties.setProperty("player", SavePropertiesCodec.value(saveSnapshot.player.x, 0) + "," + SavePropertiesCodec.value(saveSnapshot.player.y, 0) + "," + SavePropertiesCodec.value(saveSnapshot.player.direction, 0) + "," + SavePropertiesCodec.bool(saveSnapshot.player.visible == null || saveSnapshot.player.visible != false));
        properties.setProperty("sourceMoney", String.valueOf(saveSnapshot.inventory.money));
        properties.setProperty("sourceBadges", String.valueOf(saveSnapshot.inventory.badges));
        properties.setProperty("sourceBadgeAchieved", SavePropertiesCodec.join(saveSnapshot.progression.badgeAchieved()));
        properties.setProperty("sourceBadgeEnhanced", SavePropertiesCodec.join(saveSnapshot.progression.badgeEnhanced()));
        properties.setProperty("sourcePetCollection", SavePropertiesCodec.join(saveSnapshot.progression.collectionStates()));
        properties.setProperty("sourceConvenienceRewardsClaimed", SavePropertiesCodec.join(saveSnapshot.progression.convenienceRewardsClaimed()));
        properties.setProperty("sourcePlayTimeMillis", String.valueOf(saveSnapshot.progression.playTimeMillis));
        properties.setProperty("sourceGameCF", SavePropertiesCodec.bool(saveSnapshot.progression.gameCf));
        properties.setProperty("sourcePetRefreshOps", String.valueOf(saveSnapshot.pets.refreshOperations));
        properties.setProperty("sourceAvoidMonsterTicks", String.valueOf(saveSnapshot.progression.avoidMonsterTicks));
        properties.setProperty("sourceAvoidMonsterElapsed", String.valueOf(saveSnapshot.progression.avoidMonsterElapsed));
        properties.setProperty("sourceBattleLoseReviveArmed", SavePropertiesCodec.bool(saveSnapshot.progression.battleLoseReviveArmed));
        properties.setProperty("sourceBattleLoseWorldMode", String.valueOf(saveSnapshot.progression.battleLoseWorldMode));
        properties.setProperty("recoveryCheckpointId", saveSnapshot.progression.recoveryCheckpoint.checkpointId);
        properties.setProperty("recoveryCheckpointScene", String.valueOf(saveSnapshot.progression.recoveryCheckpoint.sceneId));
        properties.setProperty("recoveryCheckpointRoom", String.valueOf(saveSnapshot.progression.recoveryCheckpoint.roomIndex));
        properties.setProperty("recoveryCheckpointActor", String.valueOf(saveSnapshot.progression.recoveryCheckpoint.transitionActorId));
        properties.setProperty("storyRetryCheckpointId", saveSnapshot.progression.storyRetryCheckpoint.checkpointId);
        properties.setProperty("storyRetryBattleDescriptor", saveSnapshot.progression.storyRetryCheckpoint.battleDescriptorKey);
        properties.setProperty("storyRetryTableau", saveSnapshot.progression.storyRetryCheckpoint.tableauKey);
        properties.setProperty("storyRetryState", saveSnapshot.progression.storyRetryCheckpoint.state.name());
        properties.setProperty("storyRetryScene", String.valueOf(saveSnapshot.progression.storyRetryCheckpoint.sceneId));
        properties.setProperty("storyRetryRoom", String.valueOf(saveSnapshot.progression.storyRetryCheckpoint.roomIndex));
        properties.setProperty("storyRetryGroup", String.valueOf(saveSnapshot.progression.storyRetryCheckpoint.groupIndex));
        properties.setProperty("storyRetryPhase", String.valueOf(saveSnapshot.progression.storyRetryCheckpoint.retryPhase));
        properties.setProperty("storyRetryPlayer", saveSnapshot.progression.storyRetryCheckpoint.playerX + "," + saveSnapshot.progression.storyRetryCheckpoint.playerY + "," + saveSnapshot.progression.storyRetryCheckpoint.playerDirection);
        properties.setProperty("storyRetryCompanionRoster", SavePropertiesCodec.join(saveSnapshot.progression.storyRetryCheckpoint.companionRoster()));
        properties.setProperty("dailyBadgeLastClaimEpochMillis", String.valueOf(saveSnapshot.progression.dailyBadgeLastClaimEpochMillis));
        properties.setProperty("dailyBadgeLastClaimPlayTimeMillis", String.valueOf(saveSnapshot.progression.dailyBadgeLastClaimPlayTimeMillis));
        properties.setProperty("nguyenMocRaceWindowStartEpochMillis", String.valueOf(saveSnapshot.progression.nguyenMocRaceWindowStartEpochMillis));
        properties.setProperty("nguyenMocRaceAttemptCount", String.valueOf(saveSnapshot.progression.nguyenMocRaceAttemptCount));
        properties.setProperty("nguyenMocRacePetRewardClaimed", SavePropertiesCodec.bool(saveSnapshot.progression.nguyenMocRacePetRewardClaimed));
        properties.setProperty("regionalCommissionWindowStartEpochMillis", String.valueOf(saveSnapshot.progression.regionalCommissionWindowStartEpochMillis));
        properties.setProperty("regionalCommissionCount", String.valueOf(saveSnapshot.progression.regionalCommissionCount));
        properties.setProperty("petBankExpansionPurchases", String.valueOf(saveSnapshot.progression.petBankExpansionPurchases));
        SavePropertiesCodec.writeRainbowCharms(properties, saveSnapshot.progression.rainbowCharms);
        List<String> list = saveSnapshot.progression.redeemedGiftCodes();
        properties.setProperty("redeemedGiftCodeCount", String.valueOf(list.size()));
        for (int i = 0; i < list.size(); ++i) {
            properties.setProperty("redeemedGiftCode." + i, list.get(i));
        }
        properties.setProperty("sourceEvolutionNoticeArmed", SavePropertiesCodec.bool(saveSnapshot.progression.evolutionNoticeArmed));
        properties.setProperty("sourceEggActive", SavePropertiesCodec.bool(saveSnapshot.progression.eggActive));
        properties.setProperty("sourceEggActiveItemId", String.valueOf(saveSnapshot.progression.eggActiveItemId));
        properties.setProperty("sourceEggType", String.valueOf(saveSnapshot.progression.eggType));
        properties.setProperty("sourceEggProgress", String.valueOf(saveSnapshot.progression.eggProgress));
        properties.setProperty("sourceEggDrawSeed", String.valueOf(saveSnapshot.progression.eggDrawSeed));
        properties.setProperty("sourceEggDrawIndex", String.valueOf(saveSnapshot.progression.eggDrawIndex));
        properties.setProperty("sourceEggKnownSpecies", SavePropertiesCodec.join(saveSnapshot.progression.eggKnownSpecies()));
        properties.setProperty("sourceRideBlocked", SavePropertiesCodec.join(saveSnapshot.progression.rideBlocked()));
        properties.setProperty("sourceRideActiveIndex", String.valueOf(saveSnapshot.progression.rideActiveIndex));
        properties.setProperty("sourcePlayerMoveSpeed", String.valueOf(saveSnapshot.progression.playerMoveSpeed));
        properties.setProperty("runtimeSpeedX2", SavePropertiesCodec.bool(saveSnapshot.runtime.speedX2));
        properties.setProperty("sourceMainTaskProgress", String.valueOf(saveSnapshot.story.mainTaskProgress));
        SavePropertiesCodec.writeOpenedChests(properties, saveSnapshot.world.openedChests);
        SavePropertiesCodec.writeWorldFlags(properties, saveSnapshot.world.sourceWorldFlags);
        SavePropertiesCodec.writeActorPositionOverrides(properties, saveSnapshot.world.actorPositionOverrides);
        SavePropertiesCodec.writeActors(properties, saveSnapshot);
        SavePropertiesCodec.writeEventStates(properties, saveSnapshot.story.eventStates);
        SavePropertiesCodec.writeBranchTasks(properties, saveSnapshot.story.branchTasks);
        SavePropertiesCodec.writeBag(properties, saveSnapshot.inventory.bagItems);
        SavePropertiesCodec.writeEquipment(properties, saveSnapshot.inventory.equipmentItems);
        SavePropertiesCodec.writeMaterials(properties, saveSnapshot.inventory.materialItems);
        SavePropertiesCodec.writeSpecialRewards(properties, saveSnapshot.inventory.specialRewards);
        SavePropertiesCodec.writeFashion(properties, saveSnapshot.fashion);
        SavePropertiesCodec.writePets(properties, "pet", saveSnapshot.pets.roster);
        SavePropertiesCodec.writePets(properties, "bankPet", saveSnapshot.pets.bank);
        return properties;
    }

    public SaveSnapshot decode(Properties properties) {
        long l;
        String string;
        int n = SavePropertiesCodec.intProp(properties, "version", -1);
        if (n < 1 || n > 20) {
            return null;
        }
        PetStatProfileVersion petStatProfileVersion = n == 1 ? PetStatProfileVersion.SOURCE_V1 : PetStatProfileVersion.parse(properties.getProperty("petStatProfileVersion"));
        PetTraitProfileVersion petTraitProfileVersion = n < 3 ? PetTraitProfileVersion.LEGACY_UNASSIGNED : PetTraitProfileVersion.parse(properties.getProperty("petTraitProfileVersion"));
        String string2 = string = n < 4 ? "lh-status-v1" : properties.getProperty("statusProfileVersion", "");
        if (n < 5) {
            if (!"lh-status-v1".equals(string)) {
                throw new IllegalArgumentException("Unknown legacy status profile: " + string);
            }
        } else if (!"unified-status-v1".equals(string)) {
            throw new IllegalArgumentException("Unknown status profile: " + string);
        }
        String string3 = "unified-status-v1";
        boolean bl = properties.containsKey("worldResumeMode");
        int[] nArray = SavePropertiesCodec.ints(properties.getProperty("camera", "0,0"));
        int[] nArray2 = SavePropertiesCodec.ints(properties.getProperty("player", ""));
        SaveSnapshot.World world = new SaveSnapshot.World(SavePropertiesCodec.optionalIntProp(properties, "eventIndex"), SavePropertiesCodec.intProp(properties, "scene", -1), SavePropertiesCodec.intProp(properties, "room", -1), bl, WorldResumeMode.fromSaveValue(properties.getProperty("worldResumeMode", "")), SavePropertiesCodec.value(nArray, 0, 0), SavePropertiesCodec.value(nArray, 1, 0), SavePropertiesCodec.readOpenedChests(properties), SavePropertiesCodec.readWorldFlags(properties), SavePropertiesCodec.readActorPositionOverrides(properties));
        SaveSnapshot.Player player = new SaveSnapshot.Player(SavePropertiesCodec.optionalValue(nArray2, 0), SavePropertiesCodec.optionalValue(nArray2, 1), SavePropertiesCodec.optionalValue(nArray2, 2), nArray2.length > 3 ? Boolean.valueOf(nArray2[3] != 0) : null);
        Map<String, Byte> map = SavePropertiesCodec.readEventStates(properties);
        List<SaveSnapshot.BranchTask> list = SavePropertiesCodec.readBranchTasks(properties);
        SaveSnapshot.Story story = new SaveSnapshot.Story(SavePropertiesCodec.intProp(properties, "sourceMainTaskProgress", 0), SavePropertiesCodec.intProp(properties, "actor.count", 0), map, list);
        SaveSnapshot.Inventory inventory = new SaveSnapshot.Inventory(SavePropertiesCodec.intProp(properties, "sourceMoney", 0), SavePropertiesCodec.intProp(properties, "sourceBadges", 0), SavePropertiesCodec.readBag(properties), SavePropertiesCodec.readEquipment(properties), SavePropertiesCodec.readMaterials(properties), SavePropertiesCodec.readSpecialRewards(properties));
        SaveSnapshot.RainbowCharms rainbowCharms = SavePropertiesCodec.readRainbowCharms(properties, n, inventory.equipmentItems);
        SaveSnapshot.Fashion fashion = SavePropertiesCodec.readFashion(properties, n);
        byte[] byArray = SavePropertiesCodec.bytes(properties.getProperty("sourcePetCollection", ""));
        boolean bl2 = byArray.length > 54 && byArray[54] > 0;
        SaveSnapshot.RecoveryCheckpoint recoveryCheckpoint = n < 11 ? new SaveSnapshot.RecoveryCheckpoint("village", 1, 0, 4) : new SaveSnapshot.RecoveryCheckpoint(properties.getProperty("recoveryCheckpointId", "village"), SavePropertiesCodec.intProp(properties, "recoveryCheckpointScene", 1), SavePropertiesCodec.intProp(properties, "recoveryCheckpointRoom", 0), SavePropertiesCodec.intProp(properties, "recoveryCheckpointActor", 4));
        SaveSnapshot.StoryRetryCheckpoint storyRetryCheckpoint = SavePropertiesCodec.readStoryRetryCheckpoint(properties, n);
        long l2 = SavePropertiesCodec.longProp(properties, "sourcePlayTimeMillis", 0L);
        long l3 = l = n < 9 ? 0L : SavePropertiesCodec.requiredNonNegativeLongProp(properties, "dailyBadgeLastClaimEpochMillis");
        long l4 = n < 15 ? (l > 0L ? l2 : 0L) : SavePropertiesCodec.requiredNonNegativeLongProp(properties, "dailyBadgeLastClaimPlayTimeMillis");
        SaveSnapshot.Progression progression = new SaveSnapshot.Progression(SavePropertiesCodec.ints(properties.getProperty("sourceBadgeAchieved", "")), SavePropertiesCodec.ints(properties.getProperty("sourceBadgeEnhanced", "")), byArray, SavePropertiesCodec.booleans(properties.getProperty("sourceConvenienceRewardsClaimed", "")), l2, SavePropertiesCodec.boolProp(properties, "sourceGameCF", false), SavePropertiesCodec.intProp(properties, "sourceAvoidMonsterTicks", 0), SavePropertiesCodec.intProp(properties, "sourceAvoidMonsterElapsed", 0), SavePropertiesCodec.boolProp(properties, "sourceBattleLoseReviveArmed", false), SavePropertiesCodec.intProp(properties, "sourceBattleLoseWorldMode", 0), l, l4, n < 10 ? 0L : SavePropertiesCodec.requiredNonNegativeLongProp(properties, "nguyenMocRaceWindowStartEpochMillis"), n < 10 ? 0 : SavePropertiesCodec.requiredNonNegativeIntProp(properties, "nguyenMocRaceAttemptCount"), n < 10 ? bl2 : SavePropertiesCodec.boolProp(properties, "nguyenMocRacePetRewardClaimed", false), n < 10 ? 0L : SavePropertiesCodec.requiredNonNegativeLongProp(properties, "regionalCommissionWindowStartEpochMillis"), n < 10 ? 0 : SavePropertiesCodec.requiredNonNegativeIntProp(properties, "regionalCommissionCount"), n < 16 ? 0 : SavePropertiesCodec.requiredIntInRangeProp(properties, "petBankExpansionPurchases", 0, 3), rainbowCharms, n < 12 ? List.of() : SavePropertiesCodec.readRedeemedGiftCodes(properties), SavePropertiesCodec.boolProp(properties, "sourceEvolutionNoticeArmed", false), SavePropertiesCodec.boolProp(properties, "sourceEggActive", false), n < 19 ? 0 : SavePropertiesCodec.intProp(properties, "sourceEggActiveItemId", 0), SavePropertiesCodec.intProp(properties, "sourceEggType", 0), SavePropertiesCodec.intProp(properties, "sourceEggProgress", 0), n < 13 ? SavePropertiesCodec.deriveLegacyEggSeed(properties) : SavePropertiesCodec.requiredLongProp(properties, "sourceEggDrawSeed"), n < 13 ? Math.max(0L, (long)SavePropertiesCodec.intProp(properties, "sourceEggType", 0)) : SavePropertiesCodec.requiredNonNegativeLongProp(properties, "sourceEggDrawIndex"), SavePropertiesCodec.ints(properties.getProperty("sourceEggKnownSpecies", "")), SavePropertiesCodec.ints(properties.getProperty("sourceRideBlocked", "")), SavePropertiesCodec.intProp(properties, "sourceRideActiveIndex", -1), SavePropertiesCodec.intProp(properties, "sourcePlayerMoveSpeed", 4), recoveryCheckpoint, storyRetryCheckpoint);
        SaveSnapshot.Pets pets = new SaveSnapshot.Pets(SavePropertiesCodec.intProp(properties, "sourcePetRefreshOps", 0), SavePropertiesCodec.readPets(properties, "pet", n), SavePropertiesCodec.readPets(properties, "bankPet", n));
        SaveSnapshot.Runtime runtime = new SaveSnapshot.Runtime(SavePropertiesCodec.boolProp(properties, "runtimeSpeedX2", false));
        return new SaveSnapshot(n, petStatProfileVersion, petTraitProfileVersion, string3, world, player, SavePropertiesCodec.readActors(properties), story, inventory, fashion, progression, pets, runtime);
    }

    private static void writeRainbowCharms(Properties properties, SaveSnapshot.RainbowCharms rainbowCharms) {
        properties.setProperty("rainbowCharm.count", String.valueOf(rainbowCharms.tiers.size()));
        int n = 0;
        for (Integer n2 : new TreeSet<Integer>(rainbowCharms.tiers.keySet())) {
            properties.setProperty("rainbowCharm." + n, n2 + "," + String.valueOf(rainbowCharms.tiers.get(n2)));
            ++n;
        }
        properties.setProperty("rainbowCharm.active", rainbowCharms.survivalId + "," + rainbowCharms.tacticalId + "," + rainbowCharms.explorationId);
        properties.setProperty("rainbowCharm.starterClaimed", SavePropertiesCodec.bool(rainbowCharms.starterClaimed));
    }

    private static SaveSnapshot.RainbowCharms readRainbowCharms(Properties properties, int n, List<SaveSnapshot.EquipmentEntry> list) {
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        if (n < 20) {
            for (SaveSnapshot.EquipmentEntry equipmentEntry : list) {
                if (RainbowCharmCatalog.instance().byRuntimeId(equipmentEntry.id) == null) continue;
                linkedHashMap.put(equipmentEntry.id, 1);
            }
            return new SaveSnapshot.RainbowCharms(linkedHashMap, -1, -1, -1, false);
        }
        int n2 = SavePropertiesCodec.requiredNonNegativeIntProp(properties, "rainbowCharm.count");
        if (n2 > RainbowCharmCatalog.instance().definitions().size()) {
            throw new IllegalStateException("Corrupted Rainbow charm count: " + n2);
        }
        for (int i = 0; i < n2; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty("rainbowCharm." + i, ""));
            if (nArray.length == 2 && RainbowCharmCatalog.instance().byRuntimeId(nArray[0]) != null && nArray[1] >= 1 && nArray[1] <= 5 && linkedHashMap.put(nArray[0], nArray[1]) == null) continue;
            throw new IllegalStateException("Corrupted Rainbow charm row " + i + ".");
        }
        int[] nArray = SavePropertiesCodec.ints(properties.getProperty("rainbowCharm.active", "-1,-1,-1"));
        if (nArray.length != 3) {
            throw new IllegalStateException("Corrupted Rainbow charm active slots.");
        }
        return new SaveSnapshot.RainbowCharms(linkedHashMap, nArray[0], nArray[1], nArray[2], SavePropertiesCodec.boolProp(properties, "rainbowCharm.starterClaimed", false));
    }

    private static List<String> readRedeemedGiftCodes(Properties properties) {
        int n = SavePropertiesCodec.requiredNonNegativeIntProp(properties, "redeemedGiftCodeCount");
        if (n > 4096) {
            throw new IllegalStateException("Corrupted gift-code count: " + n);
        }
        TreeSet<String> treeSet = new TreeSet<String>();
        for (int i = 0; i < n; ++i) {
            String string = properties.getProperty("redeemedGiftCode." + i, "").trim();
            if (string.matches("[A-Z0-9_-]{4,32}") && treeSet.add(string)) continue;
            throw new IllegalStateException("Corrupted redeemed gift code at index " + i + ": " + string);
        }
        return new ArrayList<String>(treeSet);
    }

    private static SaveSnapshot.StoryRetryCheckpoint readStoryRetryCheckpoint(Properties properties, int n) {
        StoryRetryCheckpointState.State state;
        if (n < 11) {
            return SaveSnapshot.StoryRetryCheckpoint.none();
        }
        try {
            state = StoryRetryCheckpointState.State.valueOf(properties.getProperty("storyRetryState", "NONE"));
        }
        catch (IllegalArgumentException illegalArgumentException) {
            throw new IllegalArgumentException("Unknown story retry checkpoint state", illegalArgumentException);
        }
        int[] nArray = SavePropertiesCodec.ints(properties.getProperty("storyRetryPlayer", "0,0,0"));
        return new SaveSnapshot.StoryRetryCheckpoint(properties.getProperty("storyRetryCheckpointId", ""), properties.getProperty("storyRetryBattleDescriptor", ""), properties.getProperty("storyRetryTableau", ""), state, SavePropertiesCodec.intProp(properties, "storyRetryScene", -1), SavePropertiesCodec.intProp(properties, "storyRetryRoom", -1), SavePropertiesCodec.intProp(properties, "storyRetryGroup", -1), SavePropertiesCodec.intProp(properties, "storyRetryPhase", -1), SavePropertiesCodec.value(nArray, 0, 0), SavePropertiesCodec.value(nArray, 1, 0), SavePropertiesCodec.value(nArray, 2, 0), SavePropertiesCodec.ints(properties.getProperty("storyRetryCompanionRoster", "")));
    }

    private static void writeFashion(Properties properties, SaveSnapshot.Fashion fashion) {
        WardrobeState wardrobeState = new WardrobeState();
        wardrobeState.restore(fashion.profileVersion, fashion.ownedStableKeys, fashion.selectedStableKey);
        properties.setProperty("fashionProfileVersion", wardrobeState.profileVersion());
        properties.setProperty("fashionSelected", wardrobeState.selectedStableKey());
        List<String> list = wardrobeState.ownedStableKeys();
        properties.setProperty("fashionOwned.count", String.valueOf(list.size()));
        for (int i = 0; i < list.size(); ++i) {
            properties.setProperty("fashionOwned." + i, list.get(i));
        }
        FashionEconomyState fashionEconomyState = new FashionEconomyState();
        fashionEconomyState.restore(fashion.economy.profileVersion, fashion.economy.poolVersion, fashion.economy.blindBagCount, fashion.economy.fragmentCount, fashion.economy.drawSeed, fashion.economy.drawIndex);
        properties.setProperty("fashionEconomyProfileVersion", fashionEconomyState.profileVersion());
        properties.setProperty("fashionPoolVersion", fashionEconomyState.poolVersion());
        properties.setProperty("fashionBlindBagCount", String.valueOf(fashionEconomyState.blindBagCount()));
        properties.setProperty("fashionFragmentCount", String.valueOf(fashionEconomyState.fragmentCount()));
        properties.setProperty("fashionDrawSeed", String.valueOf(fashionEconomyState.drawSeed()));
        properties.setProperty("fashionDrawIndex", String.valueOf(fashionEconomyState.drawIndex()));
    }

    private static SaveSnapshot.Fashion readFashion(Properties properties, int n) {
        if (n < 7) {
            return new SaveSnapshot.Fashion("source-fashion-v1", "FASH-BASE-NEIL", Collections.singletonList("FASH-BASE-NEIL"), SavePropertiesCodec.readFashionEconomy(properties, n));
        }
        String string = properties.getProperty("fashionProfileVersion", "").trim();
        String string2 = properties.getProperty("fashionSelected", "").trim();
        int n2 = SavePropertiesCodec.intProp(properties, "fashionOwned.count", -1);
        if (n2 < 0 || string2.isEmpty()) {
            throw new IllegalArgumentException("Version-7 save has malformed fashion state.");
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (int i = 0; i < n2; ++i) {
            String string3 = properties.getProperty("fashionOwned." + i, "").trim();
            if (string3.isEmpty()) {
                throw new IllegalArgumentException("Version-7 save is missing fashionOwned." + i + ".");
            }
            arrayList.add(string3);
        }
        WardrobeState wardrobeState = new WardrobeState();
        wardrobeState.restore(string, arrayList, string2);
        return new SaveSnapshot.Fashion(wardrobeState.profileVersion(), wardrobeState.selectedStableKey(), wardrobeState.ownedStableKeys(), SavePropertiesCodec.readFashionEconomy(properties, n));
    }

    private static SaveSnapshot.FashionEconomy readFashionEconomy(Properties properties, int n) {
        if (n < 8) {
            return new SaveSnapshot.FashionEconomy("unified-fashion-economy-v1", "FASH-POOL-SOURCE-V1", 0, 0, SavePropertiesCodec.deriveLegacyFashionSeed(properties), 0L);
        }
        String string = SavePropertiesCodec.requiredTextProp(properties, "fashionEconomyProfileVersion");
        String string2 = SavePropertiesCodec.requiredTextProp(properties, "fashionPoolVersion");
        int n2 = SavePropertiesCodec.requiredIntProp(properties, "fashionBlindBagCount");
        int n3 = SavePropertiesCodec.requiredIntProp(properties, "fashionFragmentCount");
        long l = SavePropertiesCodec.requiredLongProp(properties, "fashionDrawSeed");
        long l2 = SavePropertiesCodec.requiredLongProp(properties, "fashionDrawIndex");
        FashionEconomyState fashionEconomyState = new FashionEconomyState();
        fashionEconomyState.restore(string, string2, n2, n3, l, l2);
        return new SaveSnapshot.FashionEconomy(fashionEconomyState.profileVersion(), fashionEconomyState.poolVersion(), fashionEconomyState.blindBagCount(), fashionEconomyState.fragmentCount(), fashionEconomyState.drawSeed(), fashionEconomyState.drawIndex());
    }

    private static long deriveLegacyFashionSeed(Properties properties) {
        Object object;
        String string2;
        int n;
        String[] stringArray = new String[]{"version", "eventIndex", "scene", "room", "camera", "player", "sourceMainTaskProgress", "sourceMoney", "sourceBadges", "sourcePlayTimeMillis", "sourcePetRefreshOps", "fashionProfileVersion", "fashionSelected"};
        StringBuilder stringBuilder = new StringBuilder("fashion-legacy-seed-v1\n");
        String[] stringArray2 = stringArray;
        int n2 = stringArray2.length;
        for (n = 0; n < n2; ++n) {
            string2 = stringArray2[n];
            stringBuilder.append(string2).append('=').append(properties.getProperty(string2, "").trim()).append('\n');
        }
        int n3 = SavePropertiesCodec.intProp(properties, "fashionOwned.count", 0);
        TreeSet<String> treeSet = new TreeSet<String>();
        for (n = 0; n < Math.max(0, n3); ++n) {
            string2 = properties.getProperty("fashionOwned." + n, "").trim();
            if (string2.isEmpty()) continue;
            treeSet.add(string2);
        }
        for (String string2 : treeSet) {
            stringBuilder.append("fashionOwned=").append(string2).append('\n');
        }
        try {
            object = MessageDigest.getInstance("SHA-256").digest(stringBuilder.toString().getBytes(StandardCharsets.UTF_8));
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 is unavailable.", noSuchAlgorithmException);
        }
        long l = 0L;
        for (int i = 0; i < 8; ++i) {
            l = l << 8 | (long)object[i] & 0xFFL;
        }
        return l;
    }

    private static long deriveLegacyEggSeed(Properties properties) {
        byte[] byArray;
        String[] stringArray = new String[]{"version", "eventIndex", "scene", "room", "player", "sourceMainTaskProgress", "sourcePlayTimeMillis", "sourceEggActive", "sourceEggType", "sourceEggProgress", "sourceEggKnownSpecies", "fashionDrawSeed"};
        StringBuilder stringBuilder = new StringBuilder("egg-legacy-seed-v1\n");
        for (String i : stringArray) {
            stringBuilder.append(i).append('=').append(properties.getProperty(i, "").trim()).append('\n');
        }
        try {
            byArray = MessageDigest.getInstance("SHA-256").digest(stringBuilder.toString().getBytes(StandardCharsets.UTF_8));
        }
        catch (NoSuchAlgorithmException l) {
            throw new IllegalStateException("SHA-256 is unavailable.", l);
        }
        long l = 0L;
        for (int i = 0; i < 8; ++i) {
            l = l << 8 | (long)byArray[i] & 0xFFL;
        }
        return l;
    }

    private static void writeActors(Properties properties, SaveSnapshot saveSnapshot) {
        properties.setProperty("actor.count", String.valueOf(saveSnapshot.story.actorCount));
        for (SaveSnapshot.Actor actor : saveSnapshot.actors) {
            properties.setProperty("actor." + actor.index, SavePropertiesCodec.value(actor.x, 0) + "," + SavePropertiesCodec.value(actor.y, 0) + "," + SavePropertiesCodec.value(actor.direction, 0) + "," + SavePropertiesCodec.bool(actor.visible == null || actor.visible != false));
        }
    }

    private static void writeOpenedChests(Properties properties, List<String> list) {
        ArrayList<String> arrayList = new ArrayList<String>(list);
        Collections.sort(arrayList);
        properties.setProperty("sourceOpenedChest.count", String.valueOf(arrayList.size()));
        for (int i = 0; i < arrayList.size(); ++i) {
            properties.setProperty("sourceOpenedChest." + i, (String)arrayList.get(i));
        }
    }

    private static List<String> readOpenedChests(Properties properties) {
        ArrayList<String> arrayList = new ArrayList<String>();
        int n = SavePropertiesCodec.intProp(properties, "sourceOpenedChest.count", 0);
        for (int i = 0; i < n; ++i) {
            String string = properties.getProperty("sourceOpenedChest." + i, "").trim();
            if (string.isEmpty()) continue;
            arrayList.add(string);
        }
        return arrayList;
    }

    private static void writeWorldFlags(Properties properties, List<Integer> list) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(list);
        Collections.sort(arrayList);
        properties.setProperty("sourceWorldFlag.count", String.valueOf(arrayList.size()));
        for (int i = 0; i < arrayList.size(); ++i) {
            properties.setProperty("sourceWorldFlag." + i, String.valueOf(arrayList.get(i)));
        }
    }

    private static List<Integer> readWorldFlags(Properties properties) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        int n = SavePropertiesCodec.intProp(properties, "sourceWorldFlag.count", 0);
        for (int i = 0; i < n; ++i) {
            int n2 = SavePropertiesCodec.intProp(properties, "sourceWorldFlag." + i, -1);
            if (n2 < 0) continue;
            arrayList.add(n2);
        }
        return arrayList;
    }

    private static void writeActorPositionOverrides(Properties properties, List<SaveSnapshot.WorldActorPosition> list) {
        ArrayList<SaveSnapshot.WorldActorPosition> arrayList = new ArrayList<SaveSnapshot.WorldActorPosition>(list);
        arrayList.sort((worldActorPosition, worldActorPosition2) -> {
            int n = Integer.compare(worldActorPosition.sceneId, worldActorPosition2.sceneId);
            if (n == 0) {
                n = Integer.compare(worldActorPosition.roomIndex, worldActorPosition2.roomIndex);
            }
            if (n == 0) {
                n = Integer.compare(worldActorPosition.actorId, worldActorPosition2.actorId);
            }
            return n;
        });
        properties.setProperty("sourceActorPosition.count", String.valueOf(arrayList.size()));
        for (int i = 0; i < arrayList.size(); ++i) {
            SaveSnapshot.WorldActorPosition worldActorPosition3 = (SaveSnapshot.WorldActorPosition)arrayList.get(i);
            properties.setProperty("sourceActorPosition." + i, worldActorPosition3.sceneId + "," + worldActorPosition3.roomIndex + "," + worldActorPosition3.actorId + "," + worldActorPosition3.x + "," + worldActorPosition3.y);
        }
    }

    private static List<SaveSnapshot.WorldActorPosition> readActorPositionOverrides(Properties properties) {
        ArrayList<SaveSnapshot.WorldActorPosition> arrayList = new ArrayList<SaveSnapshot.WorldActorPosition>();
        int n = SavePropertiesCodec.intProp(properties, "sourceActorPosition.count", 0);
        for (int i = 0; i < n; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty("sourceActorPosition." + i, ""));
            if (nArray.length < 5 || nArray[0] < 0 || nArray[1] < 0 || nArray[2] < 0) continue;
            arrayList.add(new SaveSnapshot.WorldActorPosition(nArray[0], nArray[1], nArray[2], nArray[3], nArray[4]));
        }
        return arrayList;
    }

    private static List<SaveSnapshot.Actor> readActors(Properties properties) {
        ArrayList<SaveSnapshot.Actor> arrayList = new ArrayList<SaveSnapshot.Actor>();
        for (String string : new TreeSet<String>(properties.stringPropertyNames())) {
            int n;
            String string2;
            if (!string.startsWith("actor.") || "count".equals(string2 = string.substring("actor.".length())) || (n = SavePropertiesCodec.parseInt(string2, -1)) < 0) continue;
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty(string, ""));
            arrayList.add(new SaveSnapshot.Actor(n, SavePropertiesCodec.optionalValue(nArray, 0), SavePropertiesCodec.optionalValue(nArray, 1), SavePropertiesCodec.optionalValue(nArray, 2), nArray.length > 3 ? Boolean.valueOf(nArray[3] != 0) : null));
        }
        return arrayList;
    }

    private static void writeEventStates(Properties properties, Map<String, Byte> map) {
        properties.setProperty("eventState.count", String.valueOf(map.size()));
        int n = 0;
        for (String string : new TreeSet<String>(map.keySet())) {
            properties.setProperty("eventState." + n, string + "=" + String.valueOf(map.get(string)));
            ++n;
        }
    }

    private static Map<String, Byte> readEventStates(Properties properties) {
        HashMap<String, Byte> hashMap = new HashMap<String, Byte>();
        int n = SavePropertiesCodec.intProp(properties, "eventState.count", 0);
        for (int i = 0; i < n; ++i) {
            String string = properties.getProperty("eventState." + i, "");
            int n2 = string.indexOf(61);
            if (n2 <= 0) continue;
            hashMap.put(string.substring(0, n2), (byte)SavePropertiesCodec.parseInt(string.substring(n2 + 1), 0));
        }
        return hashMap;
    }

    private static void writeBranchTasks(Properties properties, List<SaveSnapshot.BranchTask> list) {
        properties.setProperty("branchTask.count", String.valueOf(list.size()));
        for (int i = 0; i < list.size(); ++i) {
            SaveSnapshot.BranchTask branchTask = list.get(i);
            properties.setProperty("branchTask." + i, branchTask.taskId + "," + branchTask.status);
        }
    }

    private static List<SaveSnapshot.BranchTask> readBranchTasks(Properties properties) {
        ArrayList<SaveSnapshot.BranchTask> arrayList = new ArrayList<SaveSnapshot.BranchTask>();
        int n = SavePropertiesCodec.intProp(properties, "branchTask.count", 0);
        for (int i = 0; i < n; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty("branchTask." + i, ""));
            if (nArray.length < 2) continue;
            arrayList.add(new SaveSnapshot.BranchTask(nArray[0], nArray[1]));
        }
        return arrayList;
    }

    private static void writeBag(Properties properties, Map<Integer, SaveSnapshot.BagEntry> map) {
        properties.setProperty("bag.count", String.valueOf(map.size()));
        int n = 0;
        for (Integer n2 : new TreeSet<Integer>(map.keySet())) {
            SaveSnapshot.BagEntry bagEntry = map.get(n2);
            properties.setProperty("bag." + n, bagEntry.id + "," + bagEntry.count + "," + bagEntry.bagChannel + "," + SavePropertiesCodec.bool(bagEntry.keepAtZero));
            ++n;
        }
    }

    private static Map<Integer, SaveSnapshot.BagEntry> readBag(Properties properties) {
        HashMap<Integer, SaveSnapshot.BagEntry> hashMap = new HashMap<Integer, SaveSnapshot.BagEntry>();
        int n = SavePropertiesCodec.intProp(properties, "bag.count", 0);
        for (int i = 0; i < n; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty("bag." + i, ""));
            if (nArray.length < 4) continue;
            hashMap.put(nArray[0], new SaveSnapshot.BagEntry(nArray[0], nArray[1], nArray[2], nArray[3] != 0));
        }
        return hashMap;
    }

    private static void writeEquipment(Properties properties, List<SaveSnapshot.EquipmentEntry> list) {
        properties.setProperty("equipment.count", String.valueOf(list.size()));
        for (int i = 0; i < list.size(); ++i) {
            SaveSnapshot.EquipmentEntry equipmentEntry = list.get(i);
            properties.setProperty("equipment." + i, equipmentEntry.id + "," + SavePropertiesCodec.bool(equipmentEntry.equipped));
        }
    }

    private static List<SaveSnapshot.EquipmentEntry> readEquipment(Properties properties) {
        ArrayList<SaveSnapshot.EquipmentEntry> arrayList = new ArrayList<SaveSnapshot.EquipmentEntry>();
        int n = SavePropertiesCodec.intProp(properties, "equipment.count", 0);
        for (int i = 0; i < n; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty("equipment." + i, ""));
            if (nArray.length < 2) continue;
            arrayList.add(new SaveSnapshot.EquipmentEntry(nArray[0], nArray[1] != 0));
        }
        return arrayList;
    }

    private static void writeMaterials(Properties properties, List<SaveSnapshot.MaterialEntry> list) {
        properties.setProperty("material.count", String.valueOf(list.size()));
        for (int i = 0; i < list.size(); ++i) {
            SaveSnapshot.MaterialEntry materialEntry = list.get(i);
            properties.setProperty("material." + i, materialEntry.id + "," + materialEntry.count);
        }
    }

    private static List<SaveSnapshot.MaterialEntry> readMaterials(Properties properties) {
        ArrayList<SaveSnapshot.MaterialEntry> arrayList = new ArrayList<SaveSnapshot.MaterialEntry>();
        int n = SavePropertiesCodec.intProp(properties, "material.count", 0);
        for (int i = 0; i < n; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty("material." + i, ""));
            if (nArray.length < 2) continue;
            arrayList.add(new SaveSnapshot.MaterialEntry(nArray[0], nArray[1]));
        }
        return arrayList;
    }

    private static void writeSpecialRewards(Properties properties, Map<Integer, SaveSnapshot.SpecialRewardEntry> map) {
        properties.setProperty("special.count", String.valueOf(map.size()));
        int n = 0;
        for (Integer n2 : new TreeSet<Integer>(map.keySet())) {
            SaveSnapshot.SpecialRewardEntry specialRewardEntry = map.get(n2);
            properties.setProperty("special." + n, specialRewardEntry.id + "," + SavePropertiesCodec.bool(specialRewardEntry.unlocked) + "," + specialRewardEntry.stackCount);
            ++n;
        }
    }

    private static Map<Integer, SaveSnapshot.SpecialRewardEntry> readSpecialRewards(Properties properties) {
        HashMap<Integer, SaveSnapshot.SpecialRewardEntry> hashMap = new HashMap<Integer, SaveSnapshot.SpecialRewardEntry>();
        int n = SavePropertiesCodec.intProp(properties, "special.count", 0);
        for (int i = 0; i < n; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty("special." + i, ""));
            if (nArray.length < 3) continue;
            hashMap.put(nArray[0], new SaveSnapshot.SpecialRewardEntry(nArray[0], nArray[1] != 0, nArray[2]));
        }
        return hashMap;
    }

    private static void writePets(Properties properties, String string, List<SaveSnapshot.Pet> list) {
        properties.setProperty(string + ".count", String.valueOf(list.size()));
        for (int i = 0; i < list.size(); ++i) {
            SaveSnapshot.Pet pet = list.get(i);
            properties.setProperty(string + "." + i + ".core", pet.slot + "," + pet.speciesId + "," + pet.level + "," + pet.quality + "," + pet.nature + "," + pet.refreshCount);
            properties.setProperty(string + "." + i + ".skills", SavePropertiesCodec.join(pet.skillIds()));
            properties.setProperty(string + "." + i + ".cooldowns", SavePropertiesCodec.join(pet.skillCooldowns()));
            properties.setProperty(string + "." + i + ".payload", SavePropertiesCodec.join(SavePropertiesCodec.petPayload(pet)));
            properties.setProperty(string + "." + i + ".maxHpAtSave", String.valueOf(pet.maxHpAtSave));
            PetTraitRoller.instance().requireValid(pet.physicalTraitId);
            properties.setProperty(string + "." + i + ".physicalTraitId", String.valueOf(pet.physicalTraitId));
            SavePropertiesCodec.writeStatuses(properties, string + "." + i, pet.durableStatuses());
            properties.setProperty(string + "." + i + ".specialUse", String.valueOf(pet.specialUseId));
        }
    }

    private static List<SaveSnapshot.Pet> readPets(Properties properties, String string, int n) {
        ArrayList<SaveSnapshot.Pet> arrayList = new ArrayList<SaveSnapshot.Pet>();
        int n2 = SavePropertiesCodec.intProp(properties, string + ".count", 0);
        for (int i = 0; i < n2; ++i) {
            int[] nArray = SavePropertiesCodec.ints(properties.getProperty(string + "." + i + ".core", ""));
            if (nArray.length < 5) continue;
            int n3 = nArray[1];
            if (n3 < 0 || n3 >= 274 || n < 6 && n3 >= 100) {
                throw new IllegalArgumentException("Saved Pet species ID is incompatible with schema v" + n + ": " + n3);
            }
            int[] nArray2 = SavePropertiesCodec.ints(properties.getProperty(string + "." + i + ".payload", ""));
            int n4 = SavePropertiesCodec.value(nArray2, 4, nArray[3]);
            if (n4 <= 0) {
                n4 = nArray[3];
            }
            int n5 = SavePropertiesCodec.readPhysicalTraitId(properties, string, i, n);
            short[][] sArray = n < 4 ? SavePropertiesCodec.rows(SavePropertiesCodec.ints(properties.getProperty(string + "." + i + ".buffSlots", "")), 16, 5) : new short[16][5];
            short[][] sArray2 = n < 4 ? SavePropertiesCodec.rows(SavePropertiesCodec.ints(properties.getProperty(string + "." + i + ".debuffSlots", "")), 11, 5) : new short[11][5];
            List<StatusInstance> list = n < 4 ? SavePropertiesCodec.legacyDurableDebuffs(sArray2) : SavePropertiesCodec.readStatuses(properties, string + "." + i);
            arrayList.add(new SaveSnapshot.Pet(nArray[0], nArray[1], nArray[2], n4, SavePropertiesCodec.value(nArray2, 5, nArray[4]), n5, SavePropertiesCodec.value(nArray, 5, 0), SavePropertiesCodec.intProp(properties, string + "." + i + ".specialUse", -1), SavePropertiesCodec.value(nArray2, 2, -1), SavePropertiesCodec.value(nArray2, 3, -1), SavePropertiesCodec.value(nArray2, 6, -1), n == 1 ? -1 : SavePropertiesCodec.intProp(properties, string + "." + i + ".maxHpAtSave", -1), SavePropertiesCodec.value(nArray2, 7, 0), SavePropertiesCodec.value(nArray2, 8, 0), SavePropertiesCodec.ints(properties.getProperty(string + "." + i + ".skills", "")), SavePropertiesCodec.ints(properties.getProperty(string + "." + i + ".cooldowns", "")), sArray, sArray2, list));
        }
        return arrayList;
    }

    private static void writeStatuses(Properties properties, String string, List<StatusInstance> list) {
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>();
        for (StatusInstance statusInstance3 : list) {
            if (!statusInstance3.definition.durableOutsideBattle()) {
                throw new IllegalArgumentException("Current save schema cannot persist buff " + statusInstance3.definition.stableKey + ".");
            }
            StatusDefinition statusDefinition = UnifiedStatusCatalog.instance().canonicalize(statusInstance3.definition);
            arrayList.add(new StatusInstance(statusDefinition, statusInstance3.remainingTurns, statusInstance3.remainingActions, statusInstance3.primaryValue, statusInstance3.secondaryValue, statusInstance3.stackCount, statusInstance3.sourceSide, statusInstance3.sourceSlot, statusInstance3.sourceSkillId, statusInstance3.flags));
        }
        arrayList.sort((statusInstance, statusInstance2) -> {
            int n = Integer.compare(statusInstance.definition.sourceBank, statusInstance2.definition.sourceBank);
            return n != 0 ? n : Integer.compare(statusInstance.definition.sourceNumericId, statusInstance2.definition.sourceNumericId);
        });
        properties.setProperty(string + ".status.count", String.valueOf(arrayList.size()));
        for (int i = 0; i < arrayList.size(); ++i) {
            StatusInstance statusInstance3;
            statusInstance3 = (StatusInstance)arrayList.get(i);
            properties.setProperty(string + ".status." + i, statusInstance3.definition.stableKey + "," + statusInstance3.definition.sourceBank + "," + statusInstance3.definition.sourceNumericId + "," + statusInstance3.remainingTurns + "," + statusInstance3.remainingActions + "," + statusInstance3.primaryValue + "," + statusInstance3.secondaryValue + "," + statusInstance3.stackCount + "," + statusInstance3.sourceSide + "," + statusInstance3.sourceSlot + "," + statusInstance3.sourceSkillId + "," + statusInstance3.flags);
        }
    }

    private static List<StatusInstance> readStatuses(Properties properties, String string) {
        int n = SavePropertiesCodec.intProp(properties, string + ".status.count", 0);
        ArrayList<StatusInstance> arrayList = new ArrayList<StatusInstance>(n);
        HashSet<String> hashSet = new HashSet<String>();
        for (int i = 0; i < n; ++i) {
            StatusDefinition statusDefinition;
            String string2 = string + ".status." + i;
            String string3 = properties.getProperty(string2, "");
            String[] stringArray = string3.split(",", -1);
            if (stringArray.length != 12) {
                throw new IllegalArgumentException("Malformed saved status row " + string2 + ".");
            }
            int n2 = SavePropertiesCodec.parseInt(stringArray[1], -1);
            int n3 = SavePropertiesCodec.parseInt(stringArray[2], -1);
            try {
                statusDefinition = UnifiedStatusCatalog.instance().requirePersistedIdentity(stringArray[0], n2, n3);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                throw new IllegalArgumentException("Saved status identity mismatch at " + string2 + ".", illegalArgumentException);
            }
            if (!statusDefinition.durableOutsideBattle()) {
                throw new IllegalArgumentException("Saved status identity mismatch at " + string2 + ".");
            }
            if (!hashSet.add(statusDefinition.semanticKey)) {
                throw new IllegalArgumentException("Duplicate saved status semantic " + statusDefinition.semanticKey + ".");
            }
            arrayList.add(new StatusInstance(statusDefinition, SavePropertiesCodec.nonNegative(stringArray[3], string2 + " remainingTurns"), SavePropertiesCodec.nonNegative(stringArray[4], string2 + " remainingActions"), SavePropertiesCodec.parseInt(stringArray[5], 0), SavePropertiesCodec.parseInt(stringArray[6], 0), Math.max(1, SavePropertiesCodec.parseInt(stringArray[7], 1)), SavePropertiesCodec.parseInt(stringArray[8], -1), SavePropertiesCodec.parseInt(stringArray[9], -1), SavePropertiesCodec.parseInt(stringArray[10], -1), SavePropertiesCodec.parseInt(stringArray[11], 0)));
        }
        return arrayList;
    }

    private static List<StatusInstance> legacyDurableDebuffs(short[][] sArray) {
        StatusState statusState = new StatusState();
        StatusLifecycle.restoreLegacy(statusState, new short[0][0], sArray, -1, -1);
        return StatusLifecycle.durableDebuffs(statusState);
    }

    private static int nonNegative(String string, String string2) {
        int n = SavePropertiesCodec.parseInt(string, -1);
        if (n < 0) {
            throw new IllegalArgumentException(string2 + " cannot be negative.");
        }
        return n;
    }

    private static int readPhysicalTraitId(Properties properties, String string, int n, int n2) {
        if (n2 < 3) {
            return -1;
        }
        String string2 = string + "." + n + ".physicalTraitId";
        if (!properties.containsKey(string2)) {
            throw new IllegalArgumentException("Version-3+ save is missing " + string2 + ".");
        }
        int n3 = SavePropertiesCodec.intProp(properties, string2, -1);
        return PetTraitRoller.instance().requireValid(n3);
    }

    private static int[] petPayload(SaveSnapshot.Pet pet) {
        int[] nArray = pet.skillIds();
        int[] nArray2 = pet.skillCooldowns();
        int n = 0;
        for (int n2 : nArray) {
            if (n2 == -1) continue;
            ++n;
        }
        int[] nArray3 = new int[10 + n * 2];
        nArray3[0] = pet.speciesId;
        nArray3[1] = pet.level;
        nArray3[2] = pet.heldEquipmentId;
        nArray3[3] = pet.battleSideFlag;
        nArray3[4] = pet.quality;
        nArray3[5] = pet.nature;
        nArray3[6] = pet.currentHp;
        nArray3[7] = pet.experience;
        nArray3[8] = pet.visualSpriteId;
        nArray3[9] = n;
        int n3 = 0;
        for (int i = 0; i < nArray.length; ++i) {
            if (nArray[i] == -1) continue;
            nArray3[10 + n3] = nArray[i];
            nArray3[10 + n + n3] = SavePropertiesCodec.value(nArray2, i, 0);
            ++n3;
        }
        return nArray3;
    }

    private static short[][] rows(int[] nArray, int n, int n2) {
        short[][] sArray = new short[n][n2];
        int n3 = 0;
        for (int i = 0; i < n && n3 < nArray.length; ++i) {
            for (int j = 0; j < n2 && n3 < nArray.length; ++j) {
                sArray[i][j] = (short)nArray[n3++];
            }
        }
        return sArray;
    }

    private static String join(int[] nArray) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < nArray.length; ++i) {
            if (i > 0) {
                stringBuilder.append(',');
            }
            stringBuilder.append(nArray[i]);
        }
        return stringBuilder.toString();
    }

    private static String join(byte[] byArray) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < byArray.length; ++i) {
            if (i > 0) {
                stringBuilder.append(',');
            }
            stringBuilder.append(byArray[i]);
        }
        return stringBuilder.toString();
    }

    private static String join(boolean[] blArray) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < blArray.length; ++i) {
            if (i > 0) {
                stringBuilder.append(',');
            }
            stringBuilder.append(blArray[i] ? 1 : 0);
        }
        return stringBuilder.toString();
    }

    private static byte[] bytes(String string) {
        int[] nArray = SavePropertiesCodec.ints(string);
        byte[] byArray = new byte[nArray.length];
        for (int i = 0; i < nArray.length; ++i) {
            byArray[i] = (byte)nArray[i];
        }
        return byArray;
    }

    private static boolean[] booleans(String string) {
        int[] nArray = SavePropertiesCodec.ints(string);
        boolean[] blArray = new boolean[nArray.length];
        for (int i = 0; i < nArray.length; ++i) {
            blArray[i] = nArray[i] != 0;
        }
        return blArray;
    }

    private static String join(short[][] sArray) {
        StringBuilder stringBuilder = new StringBuilder();
        boolean bl = true;
        short[][] sArray2 = sArray;
        int n = sArray2.length;
        for (int i = 0; i < n; ++i) {
            short[] sArray3;
            for (short s : sArray3 = sArray2[i]) {
                if (!bl) {
                    stringBuilder.append(',');
                }
                stringBuilder.append(s);
                bl = false;
            }
        }
        return stringBuilder.toString();
    }

    private static int[] ints(String string) {
        if (string == null || string.isEmpty()) {
            return new int[0];
        }
        String[] stringArray = string.split(",");
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        String[] objectArray = stringArray;
        int n = objectArray.length;
        for (int i = 0; i < n; ++i) {
            String string2 = objectArray[i];
            if (string2.isEmpty()) continue;
            arrayList.add(SavePropertiesCodec.parseInt(string2, 0));
        }
        int[] nArray = new int[arrayList.size()];
        for (n = 0; n < arrayList.size(); ++n) {
            nArray[n] = (Integer)arrayList.get(n);
        }
        return nArray;
    }

    private static Integer optionalIntProp(Properties properties, String string) {
        String string2 = properties.getProperty(string);
        if (string2 == null) {
            return null;
        }
        try {
            return Integer.parseInt(string2.trim());
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }

    private static int intProp(Properties properties, String string, int n) {
        return SavePropertiesCodec.parseInt(properties.getProperty(string), n);
    }

    private static long longProp(Properties properties, String string, long l) {
        try {
            return Long.parseLong(properties.getProperty(string, "").trim());
        }
        catch (RuntimeException runtimeException) {
            return l;
        }
    }

    private static String requiredTextProp(Properties properties, String string) {
        String string2 = properties.getProperty(string, "").trim();
        if (string2.isEmpty()) {
            throw new IllegalArgumentException("Missing required save property " + string + ".");
        }
        return string2;
    }

    private static int requiredIntProp(Properties properties, String string) {
        String string2 = SavePropertiesCodec.requiredTextProp(properties, string);
        try {
            return Integer.parseInt(string2);
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalArgumentException("Invalid integer save property " + string + ".", numberFormatException);
        }
    }

    private static long requiredLongProp(Properties properties, String string) {
        String string2 = SavePropertiesCodec.requiredTextProp(properties, string);
        try {
            return Long.parseLong(string2);
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalArgumentException("Invalid long save property " + string + ".", numberFormatException);
        }
    }

    private static long requiredNonNegativeLongProp(Properties properties, String string) {
        long l = SavePropertiesCodec.requiredLongProp(properties, string);
        if (l < 0L) {
            throw new IllegalArgumentException("Save property " + string + " cannot be negative.");
        }
        return l;
    }

    private static int requiredNonNegativeIntProp(Properties properties, String string) {
        int n = SavePropertiesCodec.requiredIntProp(properties, string);
        if (n < 0) {
            throw new IllegalArgumentException("Save property " + string + " cannot be negative.");
        }
        return n;
    }

    private static int requiredIntInRangeProp(Properties properties, String string, int n, int n2) {
        int n3 = SavePropertiesCodec.requiredIntProp(properties, string);
        if (n3 < n || n3 > n2) {
            throw new IllegalArgumentException("Save property " + string + " must be between " + n + " and " + n2 + ".");
        }
        return n3;
    }

    private static boolean boolProp(Properties properties, String string, boolean bl) {
        String string2 = properties.getProperty(string);
        if (string2 == null) {
            return bl;
        }
        return "1".equals(string2) || "true".equalsIgnoreCase(string2);
    }

    private static int parseInt(String string, int n) {
        try {
            return Integer.parseInt(string.trim());
        }
        catch (RuntimeException runtimeException) {
            return n;
        }
    }

    private static int value(int[] nArray, int n, int n2) {
        return n >= 0 && n < nArray.length ? nArray[n] : n2;
    }

    private static int value(Integer n, int n2) {
        return n == null ? n2 : n;
    }

    private static Integer optionalValue(int[] nArray, int n) {
        return n >= 0 && n < nArray.length ? Integer.valueOf(nArray[n]) : null;
    }

    private static String bool(boolean bl) {
        return bl ? "1" : "0";
    }
}

