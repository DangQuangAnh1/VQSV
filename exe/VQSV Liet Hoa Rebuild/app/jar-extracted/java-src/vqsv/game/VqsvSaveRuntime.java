/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.trait.PetTraitPermanentStatResolver;
import vqsv.game.Actor;
import vqsv.game.BunnyQuestRetryService;
import vqsv.game.DesktopCloudSaveSession;
import vqsv.game.NguyenMocC2Runtime;
import vqsv.game.NguyenMocC3Runtime;
import vqsv.game.NguyenMocC4DockRuntime;
import vqsv.game.NguyenMocC4RaceRuntime;
import vqsv.game.NguyenMocC4WestRuntime;
import vqsv.game.NguyenMocRoom1Runtime;
import vqsv.game.NguyenMocRoom3Runtime;
import vqsv.game.RecoveryCheckpointService;
import vqsv.game.StoryRetryService;
import vqsv.game.TatTrungCauLegacySaveMigration;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvRideRuntime;
import vqsv.game.VqsvSceneLoaders;
import vqsv.game.VqsvSourceWorldObstacleRuntime;
import vqsv.game.VqsvWorldResumeDescriptor;
import vqsv.game.XhtC1Runtime;
import vqsv.pet.PetState;
import vqsv.save.PetSaveHpMigration;
import vqsv.save.PetSaveTraitMigration;
import vqsv.save.SaveEnvelopeCodec;
import vqsv.save.SavePropertiesCodec;
import vqsv.save.SaveResumePolicy;
import vqsv.save.SaveSessionSnapshotMapper;
import vqsv.save.SaveSnapshot;
import vqsv.source.PetSourceAdapter;
import vqsv.world.WorldResumeMode;

final class VqsvSaveRuntime {
    private static final String SAVE_FILE_NAME = "vqsv_autosave.properties";
    private static final SavePropertiesCodec CODEC = new SavePropertiesCodec();
    private static final SaveEnvelopeCodec ENVELOPE_CODEC = new SaveEnvelopeCodec();
    private static final SaveSessionSnapshotMapper SNAPSHOT_MAPPER = new SaveSessionSnapshotMapper();

    private VqsvSaveRuntime() {
    }

    static boolean hasSave() {
        Path path = VqsvSaveRuntime.selectedLoadCandidate();
        return path != null && VqsvSaveRuntime.readCompatibleSnapshot(path) != null;
    }

    static boolean hasAnySaveFile() {
        for (Path path : VqsvSaveRuntime.saveLoadCandidates()) {
            if (!Files.isRegularFile(path, new LinkOption[0])) continue;
            return true;
        }
        return false;
    }

    static boolean deleteSaves() {
        boolean bl = true;
        for (Path path : VqsvSaveRuntime.saveLoadCandidates()) {
            Path path2 = path.toAbsolutePath().normalize();
            bl &= VqsvSaveRuntime.deleteRegularFile(path2);
            bl &= VqsvSaveRuntime.deleteRegularFile(VqsvSaveRuntime.temporarySavePath(path2));
        }
        return bl;
    }

    static SaveResult save(VqsvGameRuntime.Scene scene, SaveRequest saveRequest) {
        if (saveRequest == null) {
            return SaveResult.failure("missing save request");
        }
        if (saveRequest.hasCheckpoint() && (saveRequest.checkpointScene != scene.session.world.currentSceneId || saveRequest.checkpointRoom != scene.session.world.currentRoomIndex)) {
            scene.session.story.trace().add("PENDING canonical save checkpoint room mismatch label=" + saveRequest.label + " checkpoint=[" + saveRequest.checkpointScene + "," + saveRequest.checkpointRoom + "] actual=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "]");
            return SaveResult.failure("checkpoint room mismatch");
        }
        WorldResumeMode worldResumeMode = scene.session.world.resumeMode;
        Map<String, Byte> map = scene.session.story.eventState.snapshotStates();
        scene.session.world.resumeMode = SaveResumePolicy.resolveSavePromptResumeMode(new SaveResumePolicy.SavePromptContext(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, scene.session.world.eventIndex, scene.session.story.eventState.sourceEventStateComplete(1, 0, 6), scene.session.story.eventState.sourceEventStateComplete(1, 1, 0), worldResumeMode));
        if (saveRequest.hasCheckpoint()) {
            scene.session.story.eventState.op14CompleteEvent(saveRequest.checkpointScene, saveRequest.checkpointRoom, saveRequest.checkpointGroup);
            scene.session.story.trace().add("PORTED canonical save checkpoint commit label=" + saveRequest.label + " event=[" + saveRequest.checkpointScene + "," + saveRequest.checkpointRoom + "," + saveRequest.checkpointGroup + "]");
        }
        Path path = VqsvSaveRuntime.primarySavePath().toAbsolutePath().normalize();
        Path path2 = VqsvSaveRuntime.temporarySavePath(path);
        try {
            SaveSnapshot saveSnapshot;
            Properties properties = CODEC.encode(VqsvSaveRuntime.captureSceneSnapshot(scene));
            SaveSnapshot saveSnapshot2 = VqsvSaveRuntime.decodeCompatibleSnapshot(properties);
            if (saveSnapshot2 == null || !properties.equals(CODEC.encode(saveSnapshot2))) {
                VqsvSaveRuntime.rollbackSaveMutations(scene, worldResumeMode, map);
                scene.session.story.trace().add("PENDING canonical save pre-write validation failed label=" + saveRequest.label + " path=" + String.valueOf(path));
                return SaveResult.failure("pre-write validation failed");
            }
            VqsvSaveRuntime.rotateValidPrimaryToBackup(path);
            VqsvSaveRuntime.writeEncryptedProperties(path2, path, properties);
            Properties properties2 = VqsvSaveRuntime.readProperties(path);
            SaveSnapshot saveSnapshot3 = saveSnapshot = properties2 == null ? null : VqsvSaveRuntime.decodeCompatibleSnapshot(properties2);
            if (properties2 == null || !properties.equals(properties2) || saveSnapshot == null) {
                VqsvSaveRuntime.rollbackSaveMutations(scene, worldResumeMode, map);
                scene.session.story.trace().add("PENDING canonical save read-back validation failed label=" + saveRequest.label + " path=" + String.valueOf(path));
                return SaveResult.failure("read-back validation failed");
            }
            scene.session.story.trace().add("PORTED canonical save committed label=" + saveRequest.label + " path=" + String.valueOf(path) + " scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex + " eventIndex=" + scene.session.world.eventIndex + " resumeMode=" + String.valueOf((Object)scene.session.world.resumeMode) + " petStatProfile=" + VqsvBattleTables.instance().petStatProfileVersion().runtimeToken() + " pets=" + scene.session.pets.roster.size());
            DesktopCloudSaveSession.afterLocalSave(path);
            return SaveResult.success(path);
        }
        catch (IOException | RuntimeException exception) {
            VqsvSaveRuntime.deleteRegularFile(path2);
            VqsvSaveRuntime.rollbackSaveMutations(scene, worldResumeMode, map);
            scene.session.story.trace().add("PENDING canonical save failed label=" + saveRequest.label + " path=" + String.valueOf(path) + " error=" + exception.getMessage());
            return SaveResult.failure(exception.getMessage());
        }
    }

    private static void rollbackSaveMutations(VqsvGameRuntime.Scene scene, WorldResumeMode worldResumeMode, Map<String, Byte> map) {
        scene.session.world.resumeMode = worldResumeMode;
        scene.session.story.eventState.restoreStates(map);
    }

    static boolean loadInto(VqsvGameRuntime.Scene scene) {
        Path path = VqsvSaveRuntime.selectedLoadCandidate();
        if (path == null) {
            return false;
        }
        SaveSnapshot saveSnapshot = VqsvSaveRuntime.readCompatibleSnapshot(path);
        if (saveSnapshot == null) {
            scene.session.story.trace().add("PENDING canonical save rejected before restore path=" + String.valueOf(path.toAbsolutePath().normalize()));
            return false;
        }
        if (!VqsvSaveRuntime.loadSnapshotInto(scene, path, saveSnapshot)) {
            scene.session.story.trace().add("PENDING canonical save rejected during restore path=" + String.valueOf(path.toAbsolutePath().normalize()));
            return false;
        }
        return true;
    }

    private static SaveSnapshot readCompatibleSnapshot(Path path) {
        Properties properties = VqsvSaveRuntime.readProperties(path);
        return properties == null ? null : VqsvSaveRuntime.decodeCompatibleSnapshot(properties);
    }

    private static SaveSnapshot decodeCompatibleSnapshot(Properties properties) {
        if (!VqsvSaveRuntime.validTypedResumeValue(properties)) {
            return null;
        }
        try {
            SaveSnapshot saveSnapshot = CODEC.decode(properties);
            return VqsvSaveRuntime.compatibleSnapshot(saveSnapshot) ? saveSnapshot : null;
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }

    static Properties readProperties(Path path) {
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return null;
        }
        try {
            return ENVELOPE_CODEC.decodeCompatible(Files.readAllBytes(path));
        }
        catch (IOException | RuntimeException exception) {
            return null;
        }
    }

    static void writeEncryptedProperties(Path path, Path path2, Properties properties) throws IOException {
        Path path3 = path2.getParent();
        if (path3 != null) {
            Files.createDirectories(path3, new FileAttribute[0]);
        }
        Files.write(path, ENVELOPE_CODEC.encode(properties), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        VqsvSaveRuntime.replaceSaveAtomically(path, path2);
    }

    private static boolean loadSnapshotInto(VqsvGameRuntime.Scene scene, Path path, SaveSnapshot saveSnapshot) {
        try {
            return VqsvSaveRuntime.restoreSnapshotInto(scene, path, saveSnapshot);
        }
        catch (RuntimeException runtimeException) {
            scene.session.story.trace().add("PENDING save restore failed path=" + String.valueOf(path.toAbsolutePath().normalize()) + " error=" + runtimeException.getMessage());
            return false;
        }
    }

    private static boolean restoreSnapshotInto(VqsvGameRuntime.Scene scene, Path path, SaveSnapshot saveSnapshot) {
        WorldResumeMode worldResumeMode;
        if (!VqsvSaveRuntime.loadRoom(scene, saveSnapshot.world.sceneId, saveSnapshot.world.roomIndex, saveSnapshot.world.cameraX, saveSnapshot.world.cameraY)) {
            return false;
        }
        if (saveSnapshot.world.eventIndex != null) {
            scene.session.world.eventIndex = saveSnapshot.world.eventIndex;
        }
        VqsvSaveRuntime.restorePlayer(scene, saveSnapshot.player);
        VqsvSaveRuntime.restoreActors(scene, saveSnapshot.actors);
        VqsvSaveRuntime.restoreSession(scene, saveSnapshot);
        TatTrungCauLegacySaveMigration.apply(scene, saveSnapshot.schemaVersion);
        RecoveryCheckpointService.migrateLegacySave(scene, saveSnapshot.schemaVersion);
        VqsvSaveRuntime.reconcileFoundationalSourceEventsAfterRestore(scene);
        boolean bl = XhtC1Runtime.repairUnauthorizedRoomResume(scene);
        XhtC1Runtime.reconcilePersistentActors(scene);
        VqsvFreeWorldRuntime.reconcileLowerBichThuyLeafAfterSaveRestore(scene);
        VqsvSceneLoaders.reconcileBichThuyPersistentActorsAfterSaveRestore(scene);
        NguyenMocRoom1Runtime.reconcilePersistentActors(scene);
        NguyenMocRoom3Runtime.reconcilePersistentActors(scene);
        NguyenMocC2Runtime.reconcilePersistentActors(scene);
        NguyenMocC3Runtime.reconcilePersistentActors(scene);
        NguyenMocC4WestRuntime.reconcilePersistentActors(scene);
        NguyenMocC4DockRuntime.reconcilePersistentActors(scene);
        NguyenMocC4RaceRuntime.resetAfterSaveRestore(scene);
        VqsvSourceWorldObstacleRuntime.reconcile(scene);
        VqsvSourceWorldObstacleRuntime.repairLegacyStrandedSave(scene);
        VqsvSaveRuntime.normalizeRestoredPetQualities(scene);
        VqsvRideRuntime.restoreAfterLoad(scene);
        WorldResumeMode worldResumeMode2 = worldResumeMode = bl ? WorldResumeMode.SCENE2_ROOM1_FREE_WORLD : saveSnapshot.world.resumeMode;
        if (!saveSnapshot.world.hasTypedResumeMode && !bl) {
            VqsvSaveRuntime.repairKnownRouteSave(scene);
            worldResumeMode = SaveResumePolicy.resolveLegacyResumeMode(new SaveResumePolicy.LegacyResumeContext(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, scene.session.world.eventIndex, VqsvSaveRuntime.room1BunnyOp13EventIndex(), scene.session.story.eventState.sourceEventStateComplete(1, 0, 6), scene.session.story.eventState.sourceEventStateComplete(1, 1, 0)));
        }
        worldResumeMode = BunnyQuestRetryService.repairLegacyStrandedResume(scene, worldResumeMode);
        scene.sourceRefreshBqTaskMarkers();
        scene.text = null;
        scene.choice = null;
        scene.session.runtime.battleOverlayTicks = 0;
        scene.savePromptVisible = false;
        try {
            scene.session.runtime.activity = VqsvWorldResumeDescriptor.restoreActivity(scene, worldResumeMode);
        }
        catch (IllegalStateException illegalStateException) {
            scene.session.story.trace().add("PENDING save typed world resume rejected mode=" + String.valueOf((Object)worldResumeMode) + " error=" + illegalStateException.getMessage());
            return false;
        }
        StoryRetryService.reconcileAfterLoad(scene);
        scene.session.story.trace().add("PORTED/PARTIAL save loaded route snapshot path=" + String.valueOf(path) + " scene=" + saveSnapshot.world.sceneId + " room=" + saveSnapshot.world.roomIndex + " eventIndex=" + scene.session.world.eventIndex + " resumeMode=" + String.valueOf((Object)scene.session.world.resumeMode) + " petStatProfile=" + saveSnapshot.petStatProfileVersion.runtimeToken() + " petTraitProfile=" + saveSnapshot.petTraitProfileVersion.token() + " pets=" + scene.session.pets.roster.size());
        return true;
    }

    static void reconcileFoundationalSourceEventsAfterRestore(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.eventState.sourceEventStateComplete(0, 0, 0)) {
            return;
        }
        scene.session.story.eventState.op14CompleteEvent(0, 0, 0);
        scene.session.story.trace().add("PORTED legacy save invariant scene0 room0 group0 completed for temple-wharf Q4 source gate");
    }

    private static boolean validTypedResumeValue(Properties properties) {
        if (!properties.containsKey("worldResumeMode")) {
            return true;
        }
        String string = properties.getProperty("worldResumeMode", "");
        try {
            WorldResumeMode.valueOf(string);
            return true;
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return false;
        }
    }

    private static boolean compatibleSnapshot(SaveSnapshot saveSnapshot) {
        if (saveSnapshot == null || !VqsvSaveRuntime.supportedRoom(saveSnapshot.world.sceneId, saveSnapshot.world.roomIndex)) {
            return false;
        }
        if (saveSnapshot.pets.roster.isEmpty() && saveSnapshot.pets.bank.isEmpty()) {
            return false;
        }
        if (saveSnapshot.world.sceneId == 10 && saveSnapshot.world.roomIndex == 12 && saveSnapshot.story.mainTaskProgress < 43) {
            return false;
        }
        if (!saveSnapshot.world.hasTypedResumeMode) {
            return true;
        }
        switch (saveSnapshot.world.resumeMode) {
            case BUNNY_OP13: {
                return saveSnapshot.world.sceneId == 1 && saveSnapshot.world.roomIndex == 1;
            }
            case BUNNY_QUEST_RETRY: {
                return VqsvSaveRuntime.supportsPostGroup6FreeWorld(saveSnapshot.world.sceneId, saveSnapshot.world.roomIndex) && !VqsvSaveRuntime.sourceEventComplete(saveSnapshot, 1, 1, 0);
            }
            case BUNNY_RETURN_TO_ROOM0: {
                return saveSnapshot.world.sceneId == 1 && saveSnapshot.world.roomIndex == 1 && VqsvSaveRuntime.sourceEventComplete(saveSnapshot, 1, 1, 0);
            }
            case POST_GROUP6_FREE_WORLD: {
                return VqsvSaveRuntime.supportsPostGroup6FreeWorld(saveSnapshot.world.sceneId, saveSnapshot.world.roomIndex) && VqsvSaveRuntime.sourceEventComplete(saveSnapshot, 1, 0, 6);
            }
            case SCENE2_ROOM1_FREE_WORLD: {
                return VqsvSaveRuntime.supportsBichThuyHub(saveSnapshot.world.sceneId, saveSnapshot.world.roomIndex);
            }
        }
        return true;
    }

    private static boolean sourceEventComplete(SaveSnapshot saveSnapshot, int n, int n2, int n3) {
        Byte by = saveSnapshot.story.eventStates.get(n + ":" + n2 + ":" + n3);
        return by != null && by == 3;
    }

    private static boolean supportedRoom(int n, int n2) {
        return n == 1 && n2 >= 0 && n2 <= 6 || VqsvSaveRuntime.supportsBichThuyHub(n, n2) || n == 11 && n2 >= 4 && n2 <= 7;
    }

    private static boolean supportsBichThuyHub(int n, int n2) {
        return n == 2 && n2 >= 0 && n2 <= 7 || n == 9 && n2 >= 0 && n2 <= 7 || n == 6 && n2 >= 0 && n2 <= 1 || n == 7 && n2 >= 0 && n2 <= 12 || n == 8 && n2 >= 0 && n2 <= 6 || n == 10 && (n2 >= 1 && n2 <= 8 || n2 == 0 || n2 >= 9 && n2 <= 11 || n2 == 12 || n2 == 13 || n2 == 14) || n == 3 && n2 >= 0 && n2 <= 7 || n == 4 && n2 >= 0 && n2 <= 12 || n == 5 && n2 >= 0 && n2 <= 6 || n == 11 && (n2 >= 0 && n2 <= 3 || n2 == 12 || n2 == 13 || n2 >= 16 && n2 <= 28 || n2 >= 8 && n2 <= 11 || n2 == 14);
    }

    private static boolean supportsPostGroup6FreeWorld(int n, int n2) {
        return n == 1 && n2 >= 0 && n2 <= 6 || n == 11 && n2 >= 4 && n2 <= 7;
    }

    private static void replaceSaveAtomically(Path path, Path path2) throws IOException {
        try {
            Files.move(path, path2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(path, path2, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static boolean deleteRegularFile(Path path) {
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            return true;
        }
        try {
            Files.deleteIfExists(path);
            return !Files.exists(path, new LinkOption[0]);
        }
        catch (IOException iOException) {
            return false;
        }
    }

    private static Path temporarySavePath(Path path) {
        Path path2 = path.getFileName();
        if (path2 == null) {
            return path.resolveSibling("vqsv_autosave.properties.tmp");
        }
        return path.resolveSibling(path2.toString() + ".tmp");
    }

    private static String savePathOverride() {
        String string = System.getProperty("vqsv.save.path");
        if (string == null || string.trim().isEmpty()) {
            return null;
        }
        return string.trim();
    }

    private static List<Path> saveLoadCandidates() {
        Path path = VqsvSaveRuntime.primarySavePath();
        return List.of((Object)path, (Object)VqsvSaveRuntime.backupSavePath(path));
    }

    static void replacePrimarySave(byte[] byArray) throws IOException {
        Path path = VqsvSaveRuntime.primarySavePath().toAbsolutePath().normalize();
        Path path2 = VqsvSaveRuntime.temporarySavePath(path);
        Path path3 = path.getParent();
        if (path3 != null) {
            Files.createDirectories(path3, new FileAttribute[0]);
        }
        Files.write(path2, byArray, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        if (VqsvSaveRuntime.readCompatibleSnapshot(path2) == null) {
            VqsvSaveRuntime.deleteRegularFile(path2);
            throw new IOException("Cloud save is not compatible with this PC build.");
        }
        VqsvSaveRuntime.replaceSaveAtomically(path2, path);
        Files.copy(path, VqsvSaveRuntime.backupSavePath(path), StandardCopyOption.REPLACE_EXISTING);
    }

    static void useSavePath(Path path) {
        if (path == null) {
            System.clearProperty("vqsv.save.path");
        } else {
            System.setProperty("vqsv.save.path", path.toAbsolutePath().normalize().toString());
        }
    }

    static Path cloudSavePath(String string) {
        String string2 = string == null ? "unknown" : string.replaceAll("[^A-Za-z0-9._-]", "_");
        String string3 = System.getenv("APPDATA");
        Path path = string3 != null && !string3.trim().isEmpty() ? Paths.get(string3, "VQSV Liet Hoa Rebuild", "cloud-save") : Paths.get(System.getProperty("user.home", "."), ".vqsv-liet-hoa-rebuild", "cloud-save");
        return path.resolve(string2).resolve(SAVE_FILE_NAME);
    }

    private static Path selectedLoadCandidate() {
        for (Path path : VqsvSaveRuntime.saveLoadCandidates()) {
            Path path2 = path.toAbsolutePath().normalize();
            if (!Files.isRegularFile(path2, new LinkOption[0]) || VqsvSaveRuntime.readCompatibleSnapshot(path2) == null) continue;
            return path2;
        }
        return null;
    }

    private static void rotateValidPrimaryToBackup(Path path) throws IOException {
        Path path2 = path.toAbsolutePath().normalize();
        if (!Files.isRegularFile(path2, new LinkOption[0]) || VqsvSaveRuntime.readCompatibleSnapshot(path2) == null) {
            return;
        }
        Path path3 = VqsvSaveRuntime.backupSavePath(path2);
        Path path4 = VqsvSaveRuntime.temporarySavePath(path3);
        Path path5 = path3.getParent();
        if (path5 != null) {
            Files.createDirectories(path5, new FileAttribute[0]);
        }
        Files.copy(path2, path4, StandardCopyOption.REPLACE_EXISTING);
        VqsvSaveRuntime.replaceSaveAtomically(path4, path3);
    }

    private static Path backupSavePath(Path path) {
        Path path2 = path.getFileName();
        String string = (path2 == null ? SAVE_FILE_NAME : path2.toString()) + ".bak";
        return path.resolveSibling(string);
    }

    private static Path primarySavePath() {
        String string = VqsvSaveRuntime.savePathOverride();
        if (string != null) {
            return Paths.get(string, new String[0]);
        }
        String string2 = System.getenv("APPDATA");
        if (string2 != null && !string2.trim().isEmpty()) {
            return Paths.get(string2, "VQSV Liet Hoa Rebuild", "save", SAVE_FILE_NAME);
        }
        return Paths.get(System.getProperty("user.home", "."), ".vqsv-liet-hoa-rebuild", "save", SAVE_FILE_NAME);
    }

    private static SaveSnapshot captureSceneSnapshot(VqsvGameRuntime.Scene scene) {
        final PetStatProfileVersion petStatProfileVersion = VqsvBattleTables.instance().petStatProfileVersion();
        return SNAPSHOT_MAPPER.capture(scene.session, new SaveSnapshot.Player(scene.session.world.playerX, scene.session.world.playerY, scene.player.direction, scene.player.visible), VqsvSaveRuntime.captureActors(scene), scene.actors.length, petStatProfileVersion, new SaveSessionSnapshotMapper.PetHpSnapshotResolver(){

            @Override
            public int currentHpForSave(PetState petState) {
                return VqsvSaveRuntime.compatibilityCurrentHp(petState);
            }

            @Override
            public int maxHpForSave(PetState petState) {
                return PetTraitPermanentStatResolver.projectMaxHp(petState.physicalTraitId, VqsvSaveRuntime.profileMaxHp(petStatProfileVersion, petState.speciesId, petState.level, petState.quality));
            }
        });
    }

    private static List<SaveSnapshot.Actor> captureActors(VqsvGameRuntime.Scene scene) {
        ArrayList<SaveSnapshot.Actor> arrayList = new ArrayList<SaveSnapshot.Actor>();
        for (int i = 0; i < scene.actors.length; ++i) {
            Actor actor = scene.actors[i];
            if (actor == null) continue;
            arrayList.add(new SaveSnapshot.Actor(i, actor.x, actor.y, actor.direction, actor.visible));
        }
        return arrayList;
    }

    private static int compatibilityCurrentHp(PetState petState) {
        if (petState.currentHp >= 0) {
            return petState.currentHp;
        }
        return PetTraitPermanentStatResolver.projectMaxHp(petState.physicalTraitId, VqsvSaveRuntime.profileMaxHp(VqsvBattleTables.instance().petStatProfileVersion(), petState.speciesId, petState.level, petState.quality));
    }

    private static int profileMaxHp(PetStatProfileVersion petStatProfileVersion, SaveSnapshot.Pet pet, int n) {
        int n2 = VqsvSaveRuntime.profileMaxHp(petStatProfileVersion, pet.speciesId, pet.level, pet.quality);
        return PetTraitPermanentStatResolver.projectMaxHp(n, n2);
    }

    private static int profileMaxHp(PetStatProfileVersion petStatProfileVersion, int n, int n2, int n3) {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.forProfile(petStatProfileVersion).species(n);
        if (battleSpeciesRow == null || !battleSpeciesRow.validForBattle()) {
            throw new IllegalStateException("Pet stat profile " + petStatProfileVersion.runtimeToken() + " has no valid species " + n + ".");
        }
        int n4 = battleSpeciesRow.statHp(Math.max(1, n2), n3);
        if (n4 <= 0) {
            throw new IllegalStateException("Pet stat profile " + petStatProfileVersion.runtimeToken() + " produced invalid Max HP " + n4 + " for species " + n + ".");
        }
        return n4;
    }

    private static void normalizeRestoredPetQualities(VqsvGameRuntime.Scene scene) {
        VqsvSaveRuntime.normalizeRestoredPetQualities(scene, scene.session.pets.roster, "roster");
        VqsvSaveRuntime.normalizeRestoredPetQualities(scene, scene.session.pets.bank, "bank");
    }

    private static void normalizeRestoredPetQualities(VqsvGameRuntime.Scene scene, List<PetState> list, String string) {
        for (PetState petState : list) {
            int n = petState.quality;
            petState.quality = PetSourceAdapter.resolveQuality(petState.speciesId, n);
            if (petState.quality == n) continue;
            scene.session.story.trace().add("PORTED source pet quality restore repair storage=" + string + " species=" + petState.speciesId + " quality=" + n + "->" + petState.quality);
        }
    }

    private static void restoreSession(VqsvGameRuntime.Scene scene, SaveSnapshot saveSnapshot) {
        PetStatProfileVersion petStatProfileVersion = VqsvBattleTables.instance().petStatProfileVersion();
        SaveSessionSnapshotMapper.SessionRestoreReport sessionRestoreReport = SNAPSHOT_MAPPER.restoreSession(scene.session, saveSnapshot, petStatProfileVersion, new PetSaveHpMigration(VqsvSaveRuntime::profileMaxHp), new PetSaveTraitMigration());
        scene.session.story.trace().add("PORTED save restore game.e.G/H/F G=" + sessionRestoreReport.mainTaskProgress + " H=" + sessionRestoreReport.branchTaskCount + " petStatProfile=" + sessionRestoreReport.savedPetStatProfile.runtimeToken() + "->" + sessionRestoreReport.activePetStatProfile.runtimeToken() + " petTraitProfile=" + sessionRestoreReport.savedPetTraitProfile.token() + "->" + sessionRestoreReport.activePetTraitProfile.token() + " traitMigrated=" + sessionRestoreReport.migratedPetTraitCount + " hpMigrated=" + sessionRestoreReport.migratedPetHpCount);
    }

    private static void restoreActors(VqsvGameRuntime.Scene scene, List<SaveSnapshot.Actor> list) {
        for (SaveSnapshot.Actor actor : list) {
            if (actor.index < 0 || actor.index >= scene.actors.length || scene.actors[actor.index] == null) continue;
            Actor actor2 = scene.actors[actor.index];
            actor2.x = actor.x == null ? actor2.x : actor.x;
            actor2.y = actor.y == null ? actor2.y : actor.y;
            actor2.direction = actor.direction == null ? actor2.direction : actor.direction;
            actor2.visible = actor.visible == null ? actor2.visible : actor.visible;
            actor2.restoreSourcePresentationAfterSave();
        }
    }

    private static void restorePlayer(VqsvGameRuntime.Scene scene, SaveSnapshot.Player player) {
        int n = player.x == null ? scene.session.world.playerX : player.x;
        int n2 = player.y == null ? scene.session.world.playerY : player.y;
        int[] nArray = VqsvFreeWorldRuntime.clampPlayerToMapBounds(scene, n, n2);
        scene.session.world.playerX = nArray[0];
        scene.session.world.playerY = nArray[1];
        scene.player.x = scene.session.world.playerX;
        scene.player.y = scene.session.world.playerY;
        scene.player.direction = player.direction == null ? scene.player.direction : player.direction;
        scene.player.visible = player.visible == null || player.visible != false;
        scene.player.applyMode(0);
        if (nArray[0] != n || nArray[1] != n2) {
            scene.session.story.trace().add("PORTED PS-2 save player bounds repair scene=" + scene.session.world.currentSceneId + " room=" + scene.session.world.currentRoomIndex + " restored=[" + n + "," + n2 + "] repaired=[" + nArray[0] + "," + nArray[1] + "]");
        }
    }

    private static void repairKnownRouteSave(VqsvGameRuntime.Scene scene) {
        SaveResumePolicy.KnownRouteRepair knownRouteRepair = SaveResumePolicy.planKnownRouteRepair(new SaveResumePolicy.KnownRouteRepairContext(scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, VqsvSaveRuntime.room1BunnyOp13EventIndex(), scene.session.story.eventState.sourceEventStateComplete(1, 1, 1), scene.session.story.eventState.sourceEventStateComplete(1, 1, 0), scene.playerIntersectsSourceRect(370, 176, 80, 32), scene.playerIntersectsSourceRect(290, 96, 240, 192)));
        if (knownRouteRepair.apply) {
            int n = scene.session.world.eventIndex;
            scene.setPlayerPositionApprox(knownRouteRepair.playerX, knownRouteRepair.playerY);
            scene.setCameraCenter(knownRouteRepair.playerX, knownRouteRepair.playerY);
            scene.session.world.eventIndex = knownRouteRepair.eventIndex;
            scene.session.story.trace().add("PORTED/PARTIAL save load unstuck room1 Bunny checkpoint -> player=[374,180] op13=[370,176,80,32] eventIndex=" + n + "->" + scene.session.world.eventIndex);
        }
    }

    private static int room1BunnyOp13EventIndex() {
        return VqsvGameRuntime.Scene.room1BunnyOp13EventIndex >= 0 ? VqsvGameRuntime.Scene.room1BunnyOp13EventIndex : 123;
    }

    private static boolean loadRoom(VqsvGameRuntime.Scene scene, int n, int n2, int n3, int n4) {
        if (n == 1 && n2 == 1) {
            scene.loadScene1Room1(n3 + 120, n4 + 160);
        } else if (n == 1 && n2 == 0) {
            scene.loadScene1Room0(n3 + 120, n4 + 160);
        } else if (n == 1 && n2 == 2) {
            scene.loadScene1Room2(n3 + 120, n4 + 160);
        } else if (n == 1 && n2 == 3) {
            scene.loadScene1Room3FreeWorld(n3 + 120, n4 + 160);
        } else if (n == 1 && n2 == 4) {
            scene.loadScene1Room4(n3 + 120, n4 + 160);
        } else if (n == 1 && n2 == 5) {
            scene.loadScene1Room5(n3 + 120, n4 + 160);
        } else if (n == 1 && n2 == 6) {
            scene.loadScene1Room6(n3 + 120, n4 + 160);
        } else if (VqsvSaveRuntime.supportsBichThuyHub(n, n2)) {
            scene.loadWorldRoom(n, n2, n3 + 120, n4 + 160);
        } else if (n == 11 && n2 == 4) {
            scene.loadScene11Room4(n3 + 120, n4 + 160);
        } else if (n == 11 && n2 == 5) {
            scene.loadScene11Room5(n3 + 120, n4 + 160);
        } else if (n == 11 && n2 == 6) {
            scene.loadScene11Room6(n3 + 120, n4 + 160);
        } else if (n == 11 && n2 == 7) {
            scene.loadScene11Room7(n3 + 120, n4 + 160);
        } else {
            return false;
        }
        scene.session.world.cameraX = n3;
        scene.session.world.cameraY = n4;
        if (scene.mapRenderer != null) {
            scene.mapRenderer.setCamera(n3, n4);
        }
        return scene.session.world.currentSceneId == n && scene.session.world.currentRoomIndex == n2;
    }

    static final class SaveResult {
        final boolean success;
        final Path path;
        final String detail;

        private SaveResult(boolean bl, Path path, String string) {
            this.success = bl;
            this.path = path;
            this.detail = string == null ? "" : string;
        }

        private static SaveResult success(Path path) {
            return new SaveResult(true, path, "");
        }

        private static SaveResult failure(String string) {
            return new SaveResult(false, null, string);
        }
    }

    static final class SaveRequest {
        final String label;
        final int checkpointScene;
        final int checkpointRoom;
        final int checkpointGroup;

        private SaveRequest(String string, int n, int n2, int n3) {
            this.label = string == null || string.trim().isEmpty() ? "unspecified" : string.trim();
            this.checkpointScene = n;
            this.checkpointRoom = n2;
            this.checkpointGroup = n3;
        }

        static SaveRequest manual(String string) {
            return new SaveRequest(string, -1, -1, -1);
        }

        static SaveRequest storyRetry(String string) {
            return new SaveRequest(string, -1, -1, -1);
        }

        static SaveRequest postCommit(String string) {
            return new SaveRequest(string, -1, -1, -1);
        }

        static SaveRequest checkpoint(String string, int n, int n2, int n3) {
            return new SaveRequest(string, n, n2, n3);
        }

        boolean hasCheckpoint() {
            return this.checkpointScene >= 0 && this.checkpointRoom >= 0 && this.checkpointGroup >= 0;
        }
    }
}

