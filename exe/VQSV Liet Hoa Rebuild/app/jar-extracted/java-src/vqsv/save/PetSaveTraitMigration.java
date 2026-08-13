/*
 * Decompiled with CFR 0.152.
 */
package vqsv.save;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import vqsv.pet.data.PetTraitProfileVersion;
import vqsv.pet.data.PetTraitRoller;
import vqsv.save.SaveSnapshot;

public final class PetSaveTraitMigration {
    private static final int LEGACY_SAVE_VERSION = 1;
    private static final int PROFILED_SAVE_VERSION = 2;
    private static final int TRAIT_SAVE_VERSION = 3;
    private static final int STATUS_SAVE_VERSION = 4;
    private static final int UNIFIED_STATUS_SAVE_VERSION = 5;
    private static final int UNIFIED_PET_SAVE_VERSION = 6;
    private static final int FASHION_SAVE_VERSION = 7;
    private static final int FASHION_ECONOMY_SAVE_VERSION = 8;
    private static final int DAILY_BADGE_REWARD_SAVE_VERSION = 9;
    private static final int REPEATABLE_ECONOMY_SAVE_VERSION = 10;
    private static final int CHECKPOINT_SAVE_VERSION = 11;
    private static final int GIFT_CODE_SAVE_VERSION = 12;
    private static final int EGG_DRAW_SAVE_VERSION = 13;
    private static final int TAT_TRUNG_CAU_RECALL_SAVE_VERSION = 14;
    private static final int DAILY_BADGE_PLAY_TIME_SAVE_VERSION = 15;
    private static final int PET_BANK_EXPANSION_SAVE_VERSION = 16;
    private static final int EGG_QUEUE_SAVE_VERSION = 17;
    private static final int WIDE_SKILL_ID_SAVE_VERSION = 18;
    private static final int V4_EGG_TYPE_SAVE_VERSION = 19;
    private static final int RAINBOW_TEAM_CHARM_SAVE_VERSION = 20;
    private static final String MIXER_VERSION = "pet-trait-old-save-roll-v1";
    private static final long FNV_OFFSET = -3750763034362895579L;
    private static final long FNV_PRIME = 1099511628211L;
    private final PetTraitRoller roller;

    public PetSaveTraitMigration() {
        this(PetTraitRoller.instance());
    }

    PetSaveTraitMigration(PetTraitRoller petTraitRoller) {
        this.roller = Objects.requireNonNull(petTraitRoller, "roller");
    }

    public int migratePhysicalTraitId(int n, PetTraitProfileVersion petTraitProfileVersion, ContainerKind containerKind, int n2, SaveSnapshot.Pet pet) {
        Objects.requireNonNull(petTraitProfileVersion, "savedProfile");
        Objects.requireNonNull(containerKind, "containerKind");
        Objects.requireNonNull(pet, "pet");
        if (n == 3 || n == 4 || n == 5 || n == 6 || n == 7 || n == 8 || n == 9 || n == 10 || n == 11 || n == 12 || n == 13 || n == 14 || n == 15 || n == 16 || n == 17 || n == 18 || n == 19 || n == 20) {
            if (petTraitProfileVersion != PetTraitProfileVersion.UNIFIED_PET_TRAITS_V1 && petTraitProfileVersion != PetTraitProfileVersion.UNIFIED_PET_TRAITS_V2) {
                throw PetSaveTraitMigration.corrupted(pet, "version-3+ save has trait profile " + petTraitProfileVersion.token());
            }
            try {
                return this.roller.requireValid(pet.physicalTraitId);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                throw PetSaveTraitMigration.corrupted(pet, "invalid physical trait ID " + pet.physicalTraitId);
            }
        }
        if (n != 1 && n != 2) {
            throw PetSaveTraitMigration.corrupted(pet, "unsupported save schema " + n);
        }
        if (petTraitProfileVersion != PetTraitProfileVersion.LEGACY_UNASSIGNED || pet.physicalTraitId != -1) {
            throw PetSaveTraitMigration.corrupted(pet, "pre-v3 save contains unexpected trait state");
        }
        return this.roller.roll(PetSaveTraitMigration.legacyEntropy(containerKind, n2, pet));
    }

    public PetTraitProfileVersion targetProfileVersion() {
        return PetTraitProfileVersion.UNIFIED_PET_TRAITS_V2;
    }

    public static String mixerVersion() {
        return MIXER_VERSION;
    }

    private static long legacyEntropy(ContainerKind containerKind, int n, SaveSnapshot.Pet pet) {
        long l = -3750763034362895579L;
        l = PetSaveTraitMigration.mix(l, MIXER_VERSION);
        l = PetSaveTraitMigration.mix(l, PetTraitProfileVersion.UNIFIED_PET_TRAITS_V1.token());
        l = PetSaveTraitMigration.mix(l, containerKind.name());
        l = PetSaveTraitMigration.mix(l, n);
        l = PetSaveTraitMigration.mix(l, pet.slot);
        l = PetSaveTraitMigration.mix(l, pet.speciesId);
        l = PetSaveTraitMigration.mix(l, pet.level);
        l = PetSaveTraitMigration.mix(l, pet.quality);
        l = PetSaveTraitMigration.mix(l, pet.nature);
        l ^= l >>> 30;
        l *= -4658895280553007687L;
        l ^= l >>> 27;
        return (l *= -7723592293110705685L) ^ l >>> 31;
    }

    private static long mix(long l, String string) {
        for (byte by : string.getBytes(StandardCharsets.UTF_8)) {
            l ^= (long)by & 0xFFL;
            l *= 1099511628211L;
        }
        return l;
    }

    private static long mix(long l, int n) {
        for (int i = 0; i < 32; i += 8) {
            l ^= (long)(n >>> i) & 0xFFL;
            l *= 1099511628211L;
        }
        return l;
    }

    private static IllegalStateException corrupted(SaveSnapshot.Pet pet, String string) {
        return new IllegalStateException("Corrupted Pet save: slot=" + pet.slot + ", species=" + pet.speciesId + ", " + string + ".");
    }

    public static enum ContainerKind {
        ROSTER,
        BANK;

    }
}

