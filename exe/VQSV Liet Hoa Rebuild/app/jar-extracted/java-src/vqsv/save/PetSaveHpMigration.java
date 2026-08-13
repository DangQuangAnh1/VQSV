/*
 * Decompiled with CFR 0.152.
 */
package vqsv.save;

import java.util.Objects;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.save.SaveSnapshot;

public final class PetSaveHpMigration {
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
    private final ProfileMaxHpResolver maxHpResolver;

    public PetSaveHpMigration(ProfileMaxHpResolver profileMaxHpResolver) {
        this.maxHpResolver = Objects.requireNonNull(profileMaxHpResolver, "maxHpResolver");
    }

    public int migrateCurrentHp(int n, PetStatProfileVersion petStatProfileVersion, PetStatProfileVersion petStatProfileVersion2, int n2, SaveSnapshot.Pet pet) {
        int n3;
        Objects.requireNonNull(petStatProfileVersion, "savedProfile");
        Objects.requireNonNull(petStatProfileVersion2, "targetProfile");
        Objects.requireNonNull(pet, "pet");
        if (n != 1 && n != 2 && n != 3 && n != 4 && n != 5 && n != 6 && n != 7 && n != 8 && n != 9 && n != 10 && n != 11 && n != 12 && n != 13 && n != 14 && n != 15 && n != 16 && n != 17 && n != 18 && n != 19 && n != 20) {
            throw PetSaveHpMigration.corrupted(pet, "unsupported save schema " + n);
        }
        if (n == 1 && petStatProfileVersion != PetStatProfileVersion.SOURCE_V1) {
            throw PetSaveHpMigration.corrupted(pet, "version-1 save is not SOURCE_V1");
        }
        int n4 = n3 = n == 1 ? this.maxHpResolver.maxHp(PetStatProfileVersion.SOURCE_V1, pet, -1) : pet.maxHpAtSave;
        if (n3 <= 0) {
            throw PetSaveHpMigration.corrupted(pet, "invalid old Max HP " + n3);
        }
        int n5 = this.maxHpResolver.maxHp(petStatProfileVersion2, pet, n2);
        if (n5 <= 0) {
            throw PetSaveHpMigration.corrupted(pet, "invalid target Max HP " + n5 + " for " + petStatProfileVersion2.runtimeToken());
        }
        if (pet.currentHp == 0) {
            return 0;
        }
        if (pet.currentHp < 0) {
            if (n == 1) {
                return n5;
            }
            throw PetSaveHpMigration.corrupted(pet, "invalid current HP " + pet.currentHp);
        }
        long l = (long)pet.currentHp * (long)n5;
        long l2 = (l + (long)n3 / 2L) / (long)n3;
        return (int)Math.max(1L, Math.min((long)n5, l2));
    }

    private static IllegalStateException corrupted(SaveSnapshot.Pet pet, String string) {
        return new IllegalStateException("Corrupted Pet save: slot=" + pet.slot + ", species=" + pet.speciesId + ", " + string + ".");
    }

    public static interface ProfileMaxHpResolver {
        public int maxHp(PetStatProfileVersion var1, SaveSnapshot.Pet var2, int var3);
    }
}

