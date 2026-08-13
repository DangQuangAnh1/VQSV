/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import vqsv.inventory.EquipmentEngine;
import vqsv.inventory.EquipmentState;
import vqsv.pet.PetQuality;
import vqsv.pet.PetState;
import vqsv.source.PetSourceAdapter;

public final class PetQualityUpgradeService {
    public static final int ROLL_BOUND = 10000;
    private static final int[][] RATE_BASIS_POINTS = new int[][]{new int[0], {0, 4000}, {0, 1200, 3000}, {0, 300, 800, 1800}, {0, 50, 150, 500, 1000}};
    private final EquipmentEngine equipmentEngine = new EquipmentEngine();

    public int rateBasisPoints(int n, int n2) {
        if (n < 1 || n >= 5 || n2 < 1 || n2 > n) {
            return 0;
        }
        return RATE_BASIS_POINTS[n][n2];
    }

    public int combinedRateBasisPoints(int n, List<PetReference> list) {
        if (list == null || list.isEmpty() || list.size() > 2) {
            return 0;
        }
        int n2 = -1;
        int n3 = 0;
        for (PetReference petReference : list) {
            if (petReference == null || petReference.pet == null) {
                return 0;
            }
            if (n2 >= 0 && n2 != petReference.pet.quality) {
                return 0;
            }
            n2 = petReference.pet.quality;
            int n4 = this.rateBasisPoints(n, n2);
            if (n4 <= 0) {
                return 0;
            }
            n3 += n4;
        }
        return Math.min(10000, n3);
    }

    public Validation validate(List<PetState> list, List<PetState> list2, PetState petState, List<PetReference> list3, Predicate<PetState> predicate) {
        if (petState == null || PetQualityUpgradeService.indexOfIdentity(list, petState) < 0) {
            return Validation.invalid(InvalidReason.INVALID_MAIN);
        }
        if (!PetQuality.valid(petState.quality)) {
            return Validation.invalid(InvalidReason.INVALID_MAIN_QUALITY);
        }
        if (petState.quality >= 5) {
            return Validation.invalid(InvalidReason.ALREADY_MAX_QUALITY);
        }
        if (list3 == null || list3.isEmpty()) {
            return Validation.invalid(InvalidReason.NO_FODDER);
        }
        if (list3.size() > 2) {
            return Validation.invalid(InvalidReason.TOO_MANY_FODDERS);
        }
        PetState petState2 = null;
        for (PetReference petReference : list3) {
            PetState petState3;
            if (petReference == null || petReference.pet == null || petReference.location == null) {
                return Validation.invalid(InvalidReason.INVALID_FODDER_REFERENCE);
            }
            List<PetState> list4 = petReference.location == Location.ROSTER ? list : list2;
            int n = PetQualityUpgradeService.indexOfIdentity(list4, petState3 = petReference.pet);
            if (n < 0) {
                return Validation.invalid(InvalidReason.INVALID_FODDER_REFERENCE);
            }
            if (petState3 == petState) {
                return Validation.invalid(InvalidReason.MAIN_SELECTED_AS_FODDER);
            }
            if (petReference.location == Location.ROSTER && n == 0) {
                return Validation.invalid(InvalidReason.ACTIVE_PET);
            }
            if (predicate != null && predicate.test(petState3)) {
                return Validation.invalid(InvalidReason.PROTECTED_PET);
            }
            if (petState3.speciesId != petState.speciesId) {
                return Validation.invalid(InvalidReason.DIFFERENT_SPECIES_OR_FORM);
            }
            if (!PetQuality.valid(petState3.quality) || petState3.quality > petState.quality) {
                return Validation.invalid(InvalidReason.FODDER_QUALITY_TOO_HIGH);
            }
            if (petState2 != null) {
                if (petState2 == petState3) {
                    return Validation.invalid(InvalidReason.DUPLICATE_FODDER);
                }
                if (petState2.quality != petState3.quality) {
                    return Validation.invalid(InvalidReason.FODDER_QUALITY_MISMATCH);
                }
            }
            petState2 = petState3;
        }
        int n = this.combinedRateBasisPoints(petState.quality, list3);
        return n > 0 ? Validation.valid(n) : Validation.invalid(InvalidReason.UNSUPPORTED_RATE);
    }

    public AttemptResult attempt(List<PetState> list, List<PetState> list2, List<EquipmentState> list3, PetState petState, List<PetReference> list4, Predicate<PetState> predicate, int n) {
        Object object;
        Validation validation = this.validate(list, list2, petState, list4, predicate);
        if (!validation.valid) {
            return AttemptResult.invalid(validation.reason);
        }
        if (n < 0 || n >= 10000) {
            return AttemptResult.invalid(InvalidReason.INVALID_ROLL);
        }
        int n2 = petState.quality;
        int n3 = PetSourceAdapter.maxHp(petState);
        int n4 = Math.max(0, Math.min(n3, PetSourceAdapter.ensureCurrentHp(petState)));
        boolean bl = n < validation.rateBasisPoints;
        int n5 = bl ? n2 + 1 : Math.max(1, n2 - 1);
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (PetReference petReference : list4) {
            object = petReference.pet;
            if (((PetState)object).heldEquipmentId < 0) continue;
            int n6 = ((PetState)object).heldEquipmentId;
            this.equipmentEngine.applySelection(list3, n6, n6);
            ((PetState)object).heldEquipmentId = -1;
            arrayList.add(n6);
        }
        for (PetReference petReference : list4) {
            object = petReference.location == Location.ROSTER ? list : list2;
            PetQualityUpgradeService.removeIdentity((List<PetState>)object, petReference.pet);
        }
        PetQualityUpgradeService.renumberSlots(list);
        PetQualityUpgradeService.renumberSlots(list2);
        petState.quality = n5;
        int n7 = PetSourceAdapter.maxHp(petState);
        if (n4 == 0) {
            petState.currentHp = 0;
        } else {
            long l = ((long)n4 * (long)n7 + (long)n3 / 2L) / (long)n3;
            petState.currentHp = Math.max(1, Math.min(n7, (int)l));
        }
        return AttemptResult.resolved(bl ? Outcome.SUCCESS : Outcome.FAILURE, validation.rateBasisPoints, n, n2, n5, n4, n3, petState.currentHp, n7, list4.size(), arrayList);
    }

    private static int indexOfIdentity(List<PetState> list, PetState petState) {
        if (list == null) {
            return -1;
        }
        for (int i = 0; i < list.size(); ++i) {
            if (list.get(i) != petState) continue;
            return i;
        }
        return -1;
    }

    private static void removeIdentity(List<PetState> list, PetState petState) {
        int n = PetQualityUpgradeService.indexOfIdentity(list, petState);
        if (n >= 0) {
            list.remove(n);
        }
    }

    private static void renumberSlots(List<PetState> list) {
        if (list == null) {
            return;
        }
        for (int i = 0; i < list.size(); ++i) {
            list.get((int)i).slot = i;
        }
    }

    public static final class PetReference {
        public final Location location;
        public final PetState pet;

        public PetReference(Location location, PetState petState) {
            this.location = location;
            this.pet = petState;
        }
    }

    public static enum InvalidReason {
        NONE,
        INVALID_MAIN,
        INVALID_MAIN_QUALITY,
        ALREADY_MAX_QUALITY,
        NO_FODDER,
        TOO_MANY_FODDERS,
        INVALID_FODDER_REFERENCE,
        MAIN_SELECTED_AS_FODDER,
        ACTIVE_PET,
        PROTECTED_PET,
        DIFFERENT_SPECIES_OR_FORM,
        FODDER_QUALITY_TOO_HIGH,
        DUPLICATE_FODDER,
        FODDER_QUALITY_MISMATCH,
        UNSUPPORTED_RATE,
        INVALID_ROLL;

    }

    public static final class Validation {
        public final boolean valid;
        public final InvalidReason reason;
        public final int rateBasisPoints;

        private Validation(boolean bl, InvalidReason invalidReason, int n) {
            this.valid = bl;
            this.reason = invalidReason;
            this.rateBasisPoints = n;
        }

        private static Validation valid(int n) {
            return new Validation(true, InvalidReason.NONE, n);
        }

        private static Validation invalid(InvalidReason invalidReason) {
            return new Validation(false, invalidReason, 0);
        }
    }

    public static enum Location {
        ROSTER,
        BANK;

    }

    public static final class AttemptResult {
        public final Outcome outcome;
        public final InvalidReason invalidReason;
        public final int rateBasisPoints;
        public final int roll;
        public final int qualityBefore;
        public final int qualityAfter;
        public final int hpBefore;
        public final int maxHpBefore;
        public final int hpAfter;
        public final int maxHpAfter;
        public final int consumedCount;
        public final List<Integer> returnedEquipmentIds;

        private AttemptResult(Outcome outcome, InvalidReason invalidReason, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, List<Integer> list) {
            this.outcome = outcome;
            this.invalidReason = invalidReason;
            this.rateBasisPoints = n;
            this.roll = n2;
            this.qualityBefore = n3;
            this.qualityAfter = n4;
            this.hpBefore = n5;
            this.maxHpBefore = n6;
            this.hpAfter = n7;
            this.maxHpAfter = n8;
            this.consumedCount = n9;
            this.returnedEquipmentIds = list;
        }

        private static AttemptResult invalid(InvalidReason invalidReason) {
            return new AttemptResult(Outcome.INVALID, invalidReason, 0, -1, -1, -1, -1, -1, -1, -1, 0, Collections.emptyList());
        }

        private static AttemptResult resolved(Outcome outcome, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, List<Integer> list) {
            return new AttemptResult(outcome, InvalidReason.NONE, n, n2, n3, n4, n5, n6, n7, n8, n9, Collections.unmodifiableList(new ArrayList<Integer>(list)));
        }
    }

    public static enum Outcome {
        INVALID,
        SUCCESS,
        FAILURE;

    }
}

