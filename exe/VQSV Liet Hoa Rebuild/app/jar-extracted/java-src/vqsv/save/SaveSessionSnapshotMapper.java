/*
 * Decompiled with CFR 0.152.
 */
package vqsv.save;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemInventoryKind;
import vqsv.data.UnifiedItemRecord;
import vqsv.inventory.BagItemState;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.EquipmentState;
import vqsv.inventory.MaterialStack;
import vqsv.inventory.SpecialRewardState;
import vqsv.pet.PetState;
import vqsv.pet.data.PetTraitProfileVersion;
import vqsv.pet.data.PetTraitRoller;
import vqsv.quest.BranchTask;
import vqsv.save.PetSaveHpMigration;
import vqsv.save.PetSaveTraitMigration;
import vqsv.save.SaveSnapshot;
import vqsv.session.GameSession;
import vqsv.status.StatusLifecycle;

public final class SaveSessionSnapshotMapper {
    private final CurrencyEngine currencyEngine = new CurrencyEngine();

    public SaveSnapshot capture(GameSession<?, ?> gameSession, SaveSnapshot.Player player, List<SaveSnapshot.Actor> list, int n, PetStatProfileVersion petStatProfileVersion, PetHpSnapshotResolver petHpSnapshotResolver) {
        ArrayList<SaveSnapshot.BranchTask> arrayList4 = new ArrayList<SaveSnapshot.BranchTask>();
        for (BranchTask arrayList32 : gameSession.story.branchTasks) {
            arrayList4.add(new SaveSnapshot.BranchTask(arrayList32.taskId, arrayList32.status));
        }
        HashMap hashMap = new HashMap();
        for (Map.Entry<Integer, BagItemState> entry : gameSession.inventory.bagItems.entrySet()) {
            BagItemState bagItemState = entry.getValue();
            hashMap.put(entry.getKey(), new SaveSnapshot.BagEntry(bagItemState.id, bagItemState.count, bagItemState.bagChannel, bagItemState.keepAtZero));
        }
        ArrayList<SaveSnapshot.EquipmentEntry> arrayList = new ArrayList<SaveSnapshot.EquipmentEntry>();
        for (EquipmentState equipmentState : gameSession.inventory.equipmentItems) {
            arrayList.add(new SaveSnapshot.EquipmentEntry(equipmentState.id, equipmentState.equipped));
        }
        ArrayList<SaveSnapshot.MaterialEntry> arrayList2 = new ArrayList<SaveSnapshot.MaterialEntry>();
        for (MaterialStack materialStack : gameSession.inventory.materialItems) {
            arrayList2.add(new SaveSnapshot.MaterialEntry(materialStack.id, materialStack.count));
        }
        HashMap<Integer, SaveSnapshot.SpecialRewardEntry> hashMap2 = new HashMap<Integer, SaveSnapshot.SpecialRewardEntry>();
        for (Map.Entry<Integer, SpecialRewardState> entry : gameSession.inventory.specialRewards.entrySet()) {
            SpecialRewardState specialRewardState = entry.getValue();
            hashMap2.put(entry.getKey(), new SaveSnapshot.SpecialRewardEntry(specialRewardState.id, specialRewardState.unlocked, specialRewardState.stackCount));
        }
        ArrayList<SaveSnapshot.WorldActorPosition> arrayList3 = new ArrayList<SaveSnapshot.WorldActorPosition>();
        for (GameSession.WorldActorPosition worldActorPosition : gameSession.world.actorPositionOverrides.values()) {
            arrayList3.add(new SaveSnapshot.WorldActorPosition(worldActorPosition.sceneId, worldActorPosition.roomIndex, worldActorPosition.actorId, worldActorPosition.x, worldActorPosition.y));
        }
        return new SaveSnapshot(20, petStatProfileVersion, PetTraitProfileVersion.UNIFIED_PET_TRAITS_V2, "unified-status-v1", new SaveSnapshot.World(gameSession.world.eventIndex, gameSession.world.currentSceneId, gameSession.world.currentRoomIndex, true, gameSession.world.resumeMode, gameSession.world.cameraX, gameSession.world.cameraY, new ArrayList<String>(gameSession.world.openedChests), new ArrayList<Integer>(gameSession.world.sourceWorldFlags), arrayList3), player, list, new SaveSnapshot.Story(gameSession.story.mainTaskProgress, n, gameSession.story.eventState.snapshotStates(), arrayList4), new SaveSnapshot.Inventory(gameSession.inventory.currency.money, gameSession.inventory.currency.badges, hashMap, arrayList, arrayList2, hashMap2), new SaveSnapshot.Fashion(gameSession.fashion.profileVersion(), gameSession.fashion.selectedStableKey(), gameSession.fashion.ownedStableKeys(), new SaveSnapshot.FashionEconomy(gameSession.fashion.economy().profileVersion(), gameSession.fashion.economy().poolVersion(), gameSession.fashion.economy().blindBagCount(), gameSession.fashion.economy().fragmentCount(), gameSession.fashion.economy().drawSeed(), gameSession.fashion.economy().drawIndex())), new SaveSnapshot.Progression(gameSession.progression.badges.achievedSnapshot(), gameSession.progression.badges.enhancedSnapshot(), gameSession.progression.collection.snapshot(), gameSession.progression.collection.convenienceRewardsSnapshot(), gameSession.progression.playTime.elapsedMillis(), gameSession.progression.gameCf, gameSession.progression.avoidMonsterTicks, gameSession.progression.avoidMonsterElapsed, gameSession.progression.battleLoseReviveArmed, gameSession.progression.battleLoseWorldMode, gameSession.progression.dailyBadgeLastClaimEpochMillis, gameSession.progression.dailyBadgeLastClaimPlayTimeMillis, gameSession.progression.nguyenMocRaceWindowStartEpochMillis, gameSession.progression.nguyenMocRaceAttemptCount, gameSession.progression.nguyenMocRacePetRewardClaimed, gameSession.progression.regionalCommissionWindowStartEpochMillis, gameSession.progression.regionalCommissionCount, gameSession.progression.petBankExpansionPurchases, new SaveSnapshot.RainbowCharms(gameSession.progression.rainbowCharms.tiers(), gameSession.progression.rainbowCharms.activeId(RainbowCharmCatalog.Slot.SURVIVAL), gameSession.progression.rainbowCharms.activeId(RainbowCharmCatalog.Slot.TACTICAL), gameSession.progression.rainbowCharms.activeId(RainbowCharmCatalog.Slot.EXPLORATION), gameSession.progression.rainbowCharms.starterClaimed()), new ArrayList<String>(gameSession.progression.redeemedGiftCodes), gameSession.progression.evolutionNoticeArmed, gameSession.progression.egg.active, gameSession.progression.egg.activeEggItemId, gameSession.progression.egg.type, gameSession.progression.egg.progress, gameSession.progression.egg.drawSeed(), gameSession.progression.egg.drawIndex(), gameSession.progression.egg.knownSpecies, gameSession.progression.ride.blocked, gameSession.progression.ride.activeIndex, gameSession.progression.ride.playerMoveSpeed, new SaveSnapshot.RecoveryCheckpoint(gameSession.progression.recoveryCheckpoint.checkpointId, gameSession.progression.recoveryCheckpoint.sceneId, gameSession.progression.recoveryCheckpoint.roomIndex, gameSession.progression.recoveryCheckpoint.transitionActorId), new SaveSnapshot.StoryRetryCheckpoint(gameSession.progression.storyRetryCheckpoint.checkpointId, gameSession.progression.storyRetryCheckpoint.battleDescriptorKey, gameSession.progression.storyRetryCheckpoint.tableauKey, gameSession.progression.storyRetryCheckpoint.state, gameSession.progression.storyRetryCheckpoint.sceneId, gameSession.progression.storyRetryCheckpoint.roomIndex, gameSession.progression.storyRetryCheckpoint.groupIndex, gameSession.progression.storyRetryCheckpoint.retryPhase, gameSession.progression.storyRetryCheckpoint.playerX, gameSession.progression.storyRetryCheckpoint.playerY, gameSession.progression.storyRetryCheckpoint.playerDirection, gameSession.progression.storyRetryCheckpoint.companionRoster())), new SaveSnapshot.Pets(gameSession.pets.refreshOperations, SaveSessionSnapshotMapper.capturePets(gameSession.pets.roster, petHpSnapshotResolver), SaveSessionSnapshotMapper.capturePets(gameSession.pets.bank, petHpSnapshotResolver)), new SaveSnapshot.Runtime(gameSession.runtime.speedX2));
    }

    public SessionRestoreReport restoreSession(GameSession<?, ?> gameSession, SaveSnapshot saveSnapshot, PetStatProfileVersion petStatProfileVersion, PetSaveHpMigration petSaveHpMigration, PetSaveTraitMigration petSaveTraitMigration) {
        List<Integer> list = SaveSessionSnapshotMapper.migratePetTraits(saveSnapshot.pets.roster, saveSnapshot, PetSaveTraitMigration.ContainerKind.ROSTER, petSaveTraitMigration);
        List<Integer> list2 = SaveSessionSnapshotMapper.migratePetTraits(saveSnapshot.pets.bank, saveSnapshot, PetSaveTraitMigration.ContainerKind.BANK, petSaveTraitMigration);
        List<Integer> list3 = SaveSessionSnapshotMapper.migratePetHp(saveSnapshot.pets.roster, list, saveSnapshot, petStatProfileVersion, petSaveHpMigration);
        List<Integer> list4 = SaveSessionSnapshotMapper.migratePetHp(saveSnapshot.pets.bank, list2, saveSnapshot, petStatProfileVersion, petSaveHpMigration);
        this.currencyEngine.restore(gameSession.inventory.currency, saveSnapshot.inventory.money, saveSnapshot.inventory.badges);
        gameSession.progression.badges.restore(saveSnapshot.progression.badgeAchieved(), saveSnapshot.progression.badgeEnhanced());
        gameSession.fashion.restore(saveSnapshot.fashion.profileVersion, saveSnapshot.fashion.ownedStableKeys, saveSnapshot.fashion.selectedStableKey);
        gameSession.fashion.economy().restore(saveSnapshot.fashion.economy.profileVersion, saveSnapshot.fashion.economy.poolVersion, saveSnapshot.fashion.economy.blindBagCount, saveSnapshot.fashion.economy.fragmentCount, saveSnapshot.fashion.economy.drawSeed, saveSnapshot.fashion.economy.drawIndex);
        gameSession.progression.collection.restore(saveSnapshot.progression.collectionStates());
        gameSession.progression.collection.restoreConvenienceRewards(saveSnapshot.progression.convenienceRewardsClaimed());
        gameSession.progression.playTime.restore(saveSnapshot.progression.playTimeMillis);
        gameSession.progression.gameCf = saveSnapshot.progression.gameCf;
        gameSession.pets.refreshOperations = saveSnapshot.pets.refreshOperations;
        gameSession.progression.avoidMonsterTicks = saveSnapshot.progression.avoidMonsterTicks;
        gameSession.progression.avoidMonsterElapsed = saveSnapshot.progression.avoidMonsterElapsed;
        gameSession.progression.battleLoseReviveArmed = saveSnapshot.progression.battleLoseReviveArmed;
        gameSession.progression.battleLoseWorldMode = saveSnapshot.progression.battleLoseWorldMode;
        gameSession.progression.recoveryCheckpoint.restore(saveSnapshot.progression.recoveryCheckpoint.checkpointId, saveSnapshot.progression.recoveryCheckpoint.sceneId, saveSnapshot.progression.recoveryCheckpoint.roomIndex, saveSnapshot.progression.recoveryCheckpoint.transitionActorId);
        gameSession.progression.storyRetryCheckpoint.restore(saveSnapshot.progression.storyRetryCheckpoint.checkpointId, saveSnapshot.progression.storyRetryCheckpoint.battleDescriptorKey, saveSnapshot.progression.storyRetryCheckpoint.tableauKey, saveSnapshot.progression.storyRetryCheckpoint.state, saveSnapshot.progression.storyRetryCheckpoint.sceneId, saveSnapshot.progression.storyRetryCheckpoint.roomIndex, saveSnapshot.progression.storyRetryCheckpoint.groupIndex, saveSnapshot.progression.storyRetryCheckpoint.retryPhase, saveSnapshot.progression.storyRetryCheckpoint.playerX, saveSnapshot.progression.storyRetryCheckpoint.playerY, saveSnapshot.progression.storyRetryCheckpoint.playerDirection, saveSnapshot.progression.storyRetryCheckpoint.companionRoster());
        gameSession.progression.dailyBadgeLastClaimEpochMillis = saveSnapshot.progression.dailyBadgeLastClaimEpochMillis;
        gameSession.progression.dailyBadgeLastClaimPlayTimeMillis = saveSnapshot.progression.dailyBadgeLastClaimPlayTimeMillis;
        gameSession.progression.nguyenMocRaceWindowStartEpochMillis = saveSnapshot.progression.nguyenMocRaceWindowStartEpochMillis;
        gameSession.progression.nguyenMocRaceAttemptCount = saveSnapshot.progression.nguyenMocRaceAttemptCount;
        gameSession.progression.nguyenMocRacePetRewardClaimed = saveSnapshot.progression.nguyenMocRacePetRewardClaimed;
        gameSession.progression.regionalCommissionWindowStartEpochMillis = saveSnapshot.progression.regionalCommissionWindowStartEpochMillis;
        gameSession.progression.regionalCommissionCount = saveSnapshot.progression.regionalCommissionCount;
        gameSession.progression.petBankExpansionPurchases = saveSnapshot.progression.petBankExpansionPurchases;
        gameSession.progression.rainbowCharms.restore(saveSnapshot.progression.rainbowCharms.tiers, saveSnapshot.progression.rainbowCharms.survivalId, saveSnapshot.progression.rainbowCharms.tacticalId, saveSnapshot.progression.rainbowCharms.explorationId, saveSnapshot.progression.rainbowCharms.starterClaimed);
        boolean bl = gameSession.progression.rainbowCharms.removeLegacyAutoStarter(5037);
        gameSession.progression.redeemedGiftCodes.clear();
        gameSession.progression.redeemedGiftCodes.addAll(saveSnapshot.progression.redeemedGiftCodes());
        gameSession.progression.evolutionNoticeArmed = saveSnapshot.progression.evolutionNoticeArmed;
        gameSession.progression.encounterStepsRemaining = -1;
        gameSession.progression.egg.active = saveSnapshot.progression.eggActive;
        gameSession.progression.egg.activeEggItemId = saveSnapshot.progression.eggActiveItemId;
        gameSession.progression.egg.type = saveSnapshot.progression.eggType;
        gameSession.progression.egg.progress = saveSnapshot.progression.eggProgress;
        gameSession.progression.egg.restoreDrawState(saveSnapshot.progression.eggDrawSeed, saveSnapshot.progression.eggDrawIndex);
        gameSession.progression.egg.restoreKnownSpecies(saveSnapshot.progression.eggKnownSpecies());
        gameSession.progression.ride.activeIndex = saveSnapshot.progression.rideActiveIndex;
        gameSession.progression.ride.playerMoveSpeed = saveSnapshot.progression.playerMoveSpeed;
        gameSession.runtime.speedX2 = saveSnapshot.runtime.speedX2;
        gameSession.story.mainTaskProgress = saveSnapshot.story.mainTaskProgress;
        gameSession.world.openedChests.clear();
        gameSession.world.openedChests.addAll(saveSnapshot.world.openedChests);
        gameSession.world.sourceWorldFlags.clear();
        gameSession.world.sourceWorldFlags.addAll(saveSnapshot.world.sourceWorldFlags);
        gameSession.world.actorPositionOverrides.clear();
        for (SaveSnapshot.WorldActorPosition object22 : saveSnapshot.world.actorPositionOverrides) {
            gameSession.world.rememberActorPosition(object22.sceneId, object22.roomIndex, object22.actorId, object22.x, object22.y);
        }
        gameSession.story.eventState.restoreStates(saveSnapshot.story.eventStates);
        gameSession.story.branchTasks.clear();
        for (SaveSnapshot.BranchTask branchTask : saveSnapshot.story.branchTasks) {
            gameSession.story.branchTasks.add(new BranchTask(branchTask.taskId, branchTask.status));
        }
        gameSession.inventory.bagItems.clear();
        for (SaveSnapshot.BagEntry bagEntry : saveSnapshot.inventory.bagItems.values()) {
            gameSession.inventory.bagItems.put(bagEntry.id, new BagItemState(bagEntry.id, bagEntry.count, bagEntry.bagChannel, bagEntry.keepAtZero));
        }
        gameSession.inventory.equipmentItems.clear();
        Set<Integer> set = SaveSessionSnapshotMapper.restoreEquipment(saveSnapshot.inventory.equipmentItems, gameSession.inventory.equipmentItems);
        if (bl) {
            gameSession.inventory.equipmentItems.removeIf(equipmentState -> equipmentState.id == 5037);
            set.remove(5037);
        }
        gameSession.inventory.materialItems.clear();
        for (SaveSnapshot.MaterialEntry materialEntry : saveSnapshot.inventory.materialItems) {
            gameSession.inventory.materialItems.add(new MaterialStack(materialEntry.id, materialEntry.count));
        }
        gameSession.inventory.specialRewards.clear();
        for (SaveSnapshot.SpecialRewardEntry specialRewardEntry : saveSnapshot.inventory.specialRewards.values()) {
            gameSession.inventory.specialRewards.put(specialRewardEntry.id, new SpecialRewardState(specialRewardEntry.id, specialRewardEntry.unlocked, specialRewardEntry.stackCount));
        }
        SpecialRewardState specialRewardState = gameSession.inventory.specialRewards.get(0);
        SpecialRewardState specialRewardState2 = gameSession.inventory.specialRewards.get(gameSession.progression.egg.activeEggItemId);
        if (gameSession.progression.egg.activeEggItemId > 0) {
            if (specialRewardState2 == null || specialRewardState2.stackCount <= 0 || !gameSession.progression.egg.active) {
                gameSession.progression.egg.active = false;
                gameSession.progression.egg.activeEggItemId = 0;
                gameSession.progression.egg.progress = 0;
            }
        } else if (specialRewardState != null) {
            if (saveSnapshot.schemaVersion < 17 && specialRewardState.stackCount <= 0 && (gameSession.progression.egg.active || specialRewardState.unlocked && gameSession.progression.egg.type == 0)) {
                specialRewardState.stackCount = 1;
            }
            if (specialRewardState.stackCount > 0) {
                gameSession.progression.egg.activateFromSpecialReward();
            } else if (saveSnapshot.schemaVersion >= 17) {
                gameSession.progression.egg.active = false;
                gameSession.progression.egg.progress = 0;
            }
        } else if (saveSnapshot.schemaVersion >= 17) {
            gameSession.progression.egg.active = false;
            gameSession.progression.egg.progress = 0;
        }
        HashSet<Integer> hashSet = new HashSet<Integer>();
        SaveSessionSnapshotMapper.restorePets(saveSnapshot.pets.roster, list, list3, gameSession.pets.roster, set, hashSet);
        SaveSessionSnapshotMapper.restorePets(saveSnapshot.pets.bank, list2, list4, gameSession.pets.bank, set, hashSet);
        SaveSessionSnapshotMapper.migrateLegacyRainbowCharmSelection(gameSession, saveSnapshot);
        SaveSessionSnapshotMapper.synchronizeEquipmentFlags(gameSession.inventory.equipmentItems, hashSet);
        for (PetState petState : gameSession.pets.roster) {
            gameSession.progression.collection.markCollected(petState.speciesId);
        }
        for (PetState petState : gameSession.pets.bank) {
            gameSession.progression.collection.markCollected(petState.speciesId);
        }
        return new SessionRestoreReport(gameSession.story.mainTaskProgress, gameSession.story.branchTasks.size(), saveSnapshot.petStatProfileVersion, petStatProfileVersion, saveSnapshot.petTraitProfileVersion, petSaveTraitMigration.targetProfileVersion(), SaveSessionSnapshotMapper.changedTraitCount(saveSnapshot.pets.roster, list) + SaveSessionSnapshotMapper.changedTraitCount(saveSnapshot.pets.bank, list2), SaveSessionSnapshotMapper.changedHpCount(saveSnapshot.pets.roster, list3) + SaveSessionSnapshotMapper.changedHpCount(saveSnapshot.pets.bank, list4));
    }

    private static List<SaveSnapshot.Pet> capturePets(List<PetState> list, PetHpSnapshotResolver petHpSnapshotResolver) {
        ArrayList<SaveSnapshot.Pet> arrayList = new ArrayList<SaveSnapshot.Pet>();
        for (PetState petState : list) {
            petState.ensureStatusStateFromLegacy();
            int n = PetTraitRoller.instance().requireValid(petState.physicalTraitId);
            int n2 = petHpSnapshotResolver.currentHpForSave(petState);
            int n3 = petHpSnapshotResolver.maxHpForSave(petState);
            if (n2 < 0 || n3 <= 0) {
                throw new IllegalStateException("Cannot save Pet HP: slot=" + petState.slot + ", species=" + petState.speciesId + ", current=" + n2 + ", max=" + n3 + ".");
            }
            arrayList.add(new SaveSnapshot.Pet(petState.slot, petState.speciesId, petState.level, petState.quality, petState.nature, n, petState.refreshCount, petState.sourceSpecialUseId, petState.heldEquipmentId, petState.battleSideFlag, n2, n3, petState.experience, petState.visualSpriteId, petState.skillIds, petState.skillCooldowns, new short[16][5], petState.sourceDebuffSlots, StatusLifecycle.durableDebuffs(petState.statusState)));
        }
        return arrayList;
    }

    private static List<Integer> migratePetHp(List<SaveSnapshot.Pet> list, List<Integer> list2, SaveSnapshot saveSnapshot, PetStatProfileVersion petStatProfileVersion, PetSaveHpMigration petSaveHpMigration) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(list.size());
        for (int i = 0; i < list.size(); ++i) {
            SaveSnapshot.Pet pet = list.get(i);
            arrayList.add(petSaveHpMigration.migrateCurrentHp(saveSnapshot.schemaVersion, saveSnapshot.petStatProfileVersion, petStatProfileVersion, list2.get(i), pet));
        }
        return arrayList;
    }

    private static List<Integer> migratePetTraits(List<SaveSnapshot.Pet> list, SaveSnapshot saveSnapshot, PetSaveTraitMigration.ContainerKind containerKind, PetSaveTraitMigration petSaveTraitMigration) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(list.size());
        for (int i = 0; i < list.size(); ++i) {
            arrayList.add(petSaveTraitMigration.migratePhysicalTraitId(saveSnapshot.schemaVersion, saveSnapshot.petTraitProfileVersion, containerKind, i, list.get(i)));
        }
        return arrayList;
    }

    private static int changedTraitCount(List<SaveSnapshot.Pet> list, List<Integer> list2) {
        int n = 0;
        for (int i = 0; i < list.size(); ++i) {
            if (list.get((int)i).physicalTraitId == list2.get(i)) continue;
            ++n;
        }
        return n;
    }

    private static int changedHpCount(List<SaveSnapshot.Pet> list, List<Integer> list2) {
        int n = 0;
        for (int i = 0; i < list.size(); ++i) {
            if (list.get((int)i).currentHp == list2.get(i)) continue;
            ++n;
        }
        return n;
    }

    private static void restorePets(List<SaveSnapshot.Pet> list, List<Integer> list2, List<Integer> list3, List<PetState> list4, Set<Integer> set, Set<Integer> set2) {
        list4.clear();
        for (int i = 0; i < list.size(); ++i) {
            SaveSnapshot.Pet pet = list.get(i);
            PetState petState = new PetState();
            petState.slot = pet.slot;
            petState.speciesId = pet.speciesId;
            petState.level = pet.level;
            petState.quality = pet.quality;
            petState.nature = pet.nature;
            petState.physicalTraitId = list2.get(i);
            petState.refreshCount = pet.refreshCount;
            petState.sourceSpecialUseId = pet.specialUseId;
            int n = pet.heldEquipmentId;
            if (n < 0 || RainbowCharmCatalog.instance().byRuntimeId(n) != null || !set.contains(n) || !set2.add(n)) {
                n = -1;
            }
            petState.heldEquipmentId = n;
            petState.battleSideFlag = pet.battleSideFlag;
            petState.currentHp = list3.get(i);
            petState.experience = pet.experience;
            petState.visualSpriteId = pet.visualSpriteId;
            SaveSessionSnapshotMapper.copyInto(pet.skillIds(), petState.skillIds);
            SaveSessionSnapshotMapper.copyInto(pet.skillCooldowns(), petState.skillCooldowns);
            StatusLifecycle.restoreDurableDebuffs(petState.statusState, pet.durableStatuses());
            if (petState.currentHp <= 0) {
                StatusLifecycle.onDeath(petState.statusState);
            }
            petState.projectStatusStateToLegacy();
            list4.add(petState);
        }
    }

    private static void migrateLegacyRainbowCharmSelection(GameSession<?, ?> gameSession, SaveSnapshot saveSnapshot) {
        if (saveSnapshot.schemaVersion >= 20) {
            return;
        }
        ArrayList<SaveSnapshot.Pet> arrayList = new ArrayList<SaveSnapshot.Pet>();
        arrayList.addAll(saveSnapshot.pets.roster);
        arrayList.addAll(saveSnapshot.pets.bank);
        for (SaveSnapshot.Pet pet : arrayList) {
            RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(pet.heldEquipmentId);
            if (definition == null || gameSession.progression.rainbowCharms.activeId(definition.slot) >= 0 || !gameSession.progression.rainbowCharms.owns(definition.runtimeId)) continue;
            gameSession.progression.rainbowCharms.equip(definition.runtimeId);
        }
    }

    private static Set<Integer> restoreEquipment(List<SaveSnapshot.EquipmentEntry> list, List<EquipmentState> list2) {
        LinkedHashMap<Integer, Boolean> linkedHashMap = new LinkedHashMap<Integer, Boolean>();
        HashSet<Integer> hashSet = new HashSet<Integer>();
        UnifiedItemCatalog unifiedItemCatalog = UnifiedItemCatalog.instance();
        for (SaveSnapshot.EquipmentEntry object : list) {
            UnifiedItemRecord unifiedItemRecord;
            if (object == null || object.id < 0 || (unifiedItemRecord = unifiedItemCatalog.byRuntime(UnifiedItemInventoryKind.EQUIPMENT, object.id)) == null) continue;
            boolean bl = linkedHashMap.getOrDefault(object.id, false) != false || object.equipped;
            linkedHashMap.put(object.id, bl);
            if (!unifiedItemRecord.mechanicsImplemented) continue;
            hashSet.add(object.id);
        }
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            list2.add(new EquipmentState((Integer)entry.getKey(), (Boolean)entry.getValue()));
        }
        return hashSet;
    }

    private static void synchronizeEquipmentFlags(List<EquipmentState> list, Set<Integer> set) {
        for (EquipmentState equipmentState : list) {
            equipmentState.equipped = set.contains(equipmentState.id);
        }
    }

    private static void copyInto(int[] nArray, int[] nArray2) {
        for (int i = 0; i < nArray2.length && i < nArray.length; ++i) {
            nArray2[i] = nArray[i];
        }
    }

    private static void copyInto(short[][] sArray, short[][] sArray2) {
        for (int i = 0; i < sArray2.length && i < sArray.length; ++i) {
            for (int j = 0; j < sArray2[i].length && j < sArray[i].length; ++j) {
                sArray2[i][j] = sArray[i][j];
            }
        }
    }

    public static interface PetHpSnapshotResolver {
        public int currentHpForSave(PetState var1);

        public int maxHpForSave(PetState var1);
    }

    public static final class SessionRestoreReport {
        public final int mainTaskProgress;
        public final int branchTaskCount;
        public final PetStatProfileVersion savedPetStatProfile;
        public final PetStatProfileVersion activePetStatProfile;
        public final PetTraitProfileVersion savedPetTraitProfile;
        public final PetTraitProfileVersion activePetTraitProfile;
        public final int migratedPetTraitCount;
        public final int migratedPetHpCount;

        private SessionRestoreReport(int n, int n2, PetStatProfileVersion petStatProfileVersion, PetStatProfileVersion petStatProfileVersion2, PetTraitProfileVersion petTraitProfileVersion, PetTraitProfileVersion petTraitProfileVersion2, int n3, int n4) {
            this.mainTaskProgress = n;
            this.branchTaskCount = n2;
            this.savedPetStatProfile = petStatProfileVersion;
            this.activePetStatProfile = petStatProfileVersion2;
            this.savedPetTraitProfile = petTraitProfileVersion;
            this.activePetTraitProfile = petTraitProfileVersion2;
            this.migratedPetTraitCount = n3;
            this.migratedPetHpCount = n4;
        }
    }
}

