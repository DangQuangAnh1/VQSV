/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.BagItemState;
import vqsv.inventory.SpecialRewardEngine;
import vqsv.inventory.SpecialRewardState;
import vqsv.pet.PetState;
import vqsv.progression.EggProgression;
import vqsv.world.UnifiedWorldAcquisitionCatalog;

public final class EggService {
    private static final int ROSTER_CAPACITY = 6;
    private static final int[] RANDOM_THRESHOLDS = new int[]{76, 52, 28, 4, 0};
    private static final int[] RANDOM_SPECIES = new int[]{0, 56, 58, 95, 72};
    private final BagInventoryEngine bagEngine = new BagInventoryEngine();
    private final SpecialRewardEngine specialRewardEngine = new SpecialRewardEngine();

    public AccelerationResult accelerate(EggProgression eggProgression, Map<Integer, BagItemState> map, int n) {
        int n2 = eggProgression.targetProgress();
        if (eggProgression.accelerationOutcome() != EggProgression.AccelerationOutcome.READY_TO_APPLY) {
            return AccelerationResult.notAvailable(eggProgression.active, eggProgression.type, eggProgression.progress, n2, n);
        }
        if (!this.bagEngine.canRemove(map, n, 1)) {
            return AccelerationResult.missingItem(eggProgression.active, eggProgression.type, eggProgression.progress, n2, n, this.bagEngine.count(map, n));
        }
        int n3 = eggProgression.progress;
        BagInventoryEngine.Mutation mutation = this.bagEngine.remove(map, n, 1);
        eggProgression.accelerateToReady();
        return AccelerationResult.applied(eggProgression.active, eggProgression.type, n3, eggProgression.progress, n2, n, mutation.before, this.bagEngine.count(map, n));
    }

    public HatchResult hatch(EggProgression eggProgression, List<PetState> list, List<PetState> list2, IntSupplier intSupplier, HatchedPetFactory hatchedPetFactory) {
        return this.hatch(eggProgression, list, list2, 100, intSupplier, hatchedPetFactory);
    }

    public HatchResult hatch(EggProgression eggProgression, List<PetState> list, List<PetState> list2, int n, IntSupplier intSupplier, HatchedPetFactory hatchedPetFactory) {
        if (!eggProgression.active) {
            return HatchResult.inactive(eggProgression.type, eggProgression.progress, list.size(), list2.size());
        }
        if (!eggProgression.ready()) {
            return HatchResult.notReady(eggProgression.type, eggProgression.progress, list.size(), list2.size());
        }
        int n2 = EggService.storageResult(list, list2, n);
        int n3 = eggProgression.type;
        int n4 = intSupplier.getAsInt();
        int n5 = EggService.speciesForRoll(n4);
        if (n2 != 2) {
            PetState petState = hatchedPetFactory.create(n5, n2);
            if (petState == null) {
                return HatchResult.creationFailed(n3, eggProgression.progress, n5, n2, n4, list.size(), list2.size());
            }
            if (n2 == 0) {
                petState.slot = list.size();
                list.add(petState);
            } else {
                petState.slot = list2.size();
                list2.add(petState);
            }
        }
        eggProgression.completeHatch(n5);
        return HatchResult.hatched(n3, eggProgression.type, n5, n2, n4, list.size(), list2.size());
    }

    public HatchResult hatchUnified(EggProgression eggProgression, List<PetState> list, List<PetState> list2, RandomPort randomPort, IntPredicate intPredicate, boolean bl, HatchedPetFactory hatchedPetFactory) {
        return this.hatchUnified(eggProgression, list, list2, 100, randomPort, intPredicate, bl, hatchedPetFactory);
    }

    public HatchResult hatchUnified(EggProgression eggProgression, List<PetState> list, List<PetState> list2, int n, RandomPort randomPort, IntPredicate intPredicate, boolean bl, HatchedPetFactory hatchedPetFactory) {
        return this.hatchUnified(eggProgression, list, list2, n, randomPort, intPredicate, bl, hatchedPetFactory, null);
    }

    public HatchResult hatchUnified(EggProgression eggProgression, List<PetState> list, List<PetState> list2, int n, RandomPort randomPort, IntPredicate intPredicate, boolean bl, HatchedPetFactory hatchedPetFactory, SpecialRewardState specialRewardState) {
        int n2;
        int n3;
        if (!eggProgression.active) {
            return HatchResult.inactive(eggProgression.type, eggProgression.progress, list.size(), list2.size());
        }
        if (!eggProgression.ready()) {
            return HatchResult.notReady(eggProgression.type, eggProgression.progress, list.size(), list2.size());
        }
        int n4 = EggService.storageResult(list, list2, n);
        int n5 = eggProgression.type;
        if (n4 == 2 || !eggProgression.drawAvailable()) {
            return HatchResult.creationFailed(n5, eggProgression.progress, -1, n4, -1, list.size(), list2.size());
        }
        UnifiedWorldAcquisitionCatalog unifiedWorldAcquisitionCatalog = UnifiedWorldAcquisitionCatalog.instance();
        List<Integer> list3 = unifiedWorldAcquisitionCatalog.eggSpeciesForQualityTier(n3 = unifiedWorldAcquisitionCatalog.eggQualityTierForRoll(n2 = randomPort.nextInt("egg.qualityTier", unifiedWorldAcquisitionCatalog.eggRollBound(bl)), bl));
        List<Integer> list4 = EggService.unowned(list3, intPredicate);
        List<Integer> list5 = list4.isEmpty() ? list3 : list4;
        int n6 = list5.get(randomPort.nextInt("egg.species", list5.size()));
        if (n4 != 2) {
            PetState petState = hatchedPetFactory.create(n6, n4);
            if (petState == null) {
                return HatchResult.creationFailed(n5, eggProgression.progress, n6, n4, n2, list.size(), list2.size());
            }
            if (n4 == 0) {
                petState.slot = list.size();
                list.add(petState);
            } else {
                petState.slot = list2.size();
                list2.add(petState);
            }
        }
        eggProgression.completeHatch(n6);
        if (specialRewardState != null) {
            this.specialRewardEngine.consume(specialRewardState, 1);
            eggProgression.activateNextQueuedEgg(specialRewardState.stackCount);
        }
        return HatchResult.hatched(n5, eggProgression.type, n6, n4, n2, list.size(), list2.size());
    }

    public HatchResult hatchFromPool(EggProgression eggProgression, List<PetState> list, List<PetState> list2, int n, RandomPort randomPort, IntPredicate intPredicate, List<Integer> list3, String string, HatchedPetFactory hatchedPetFactory, SpecialRewardState specialRewardState) {
        int n2;
        if (!eggProgression.active) {
            return HatchResult.inactive(eggProgression.type, eggProgression.progress, list.size(), list2.size());
        }
        if (!eggProgression.ready()) {
            return HatchResult.notReady(eggProgression.type, eggProgression.progress, list.size(), list2.size());
        }
        int n3 = EggService.storageResult(list, list2, n);
        int n4 = eggProgression.type;
        if (n3 == 2 || !eggProgression.drawAvailable() || list3 == null || list3.isEmpty()) {
            return HatchResult.creationFailed(n4, eggProgression.progress, -1, n3, -1, list.size(), list2.size());
        }
        List<Integer> list4 = EggService.unowned(list3, intPredicate);
        List<Integer> list5 = list4.isEmpty() ? list3 : list4;
        int n5 = list5.get(n2 = randomPort.nextInt(string, list5.size()));
        PetState petState = hatchedPetFactory.create(n5, n3);
        if (petState == null) {
            return HatchResult.creationFailed(n4, eggProgression.progress, n5, n3, n2, list.size(), list2.size());
        }
        if (n3 == 0) {
            petState.slot = list.size();
            list.add(petState);
        } else {
            petState.slot = list2.size();
            list2.add(petState);
        }
        int n6 = eggProgression.activeEggItemId;
        eggProgression.completeHatch(n5);
        if (specialRewardState != null) {
            this.specialRewardEngine.consume(specialRewardState, 1);
            eggProgression.activateNextQueuedEgg(specialRewardState.stackCount, n6);
        }
        return HatchResult.hatched(n4, eggProgression.type, n5, n3, n2, list.size(), list2.size());
    }

    private static List<Integer> unowned(List<Integer> list, IntPredicate intPredicate) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int n : list) {
            if (intPredicate.test(n)) continue;
            arrayList.add(n);
        }
        return arrayList;
    }

    public AccelerationRoute routeAcceleration(AccelerationResult accelerationResult) {
        if (accelerationResult.outcome == AccelerationOutcome.NOT_AVAILABLE) {
            return new AccelerationRoute(AccelerationRouteOutcome.NOT_AVAILABLE_WARNING, 16, false);
        }
        if (accelerationResult.outcome == AccelerationOutcome.APPLIED) {
            return new AccelerationRoute(AccelerationRouteOutcome.SUCCESS_WARNING, 17, true);
        }
        return new AccelerationRoute(AccelerationRouteOutcome.MISSING_ITEM_NO_UI, 0, false);
    }

    public HatchRoute routeHatch(HatchResult hatchResult) {
        if (hatchResult.outcome == HatchOutcome.INACTIVE) {
            return new HatchRoute(HatchRouteOutcome.INACTIVE_NO_UI, 0, false, false);
        }
        if (hatchResult.outcome == HatchOutcome.NOT_READY) {
            return new HatchRoute(HatchRouteOutcome.NOT_READY_WARNING, 20, false, false);
        }
        if (hatchResult.outcome == HatchOutcome.HATCHED) {
            return new HatchRoute(HatchRouteOutcome.SUCCESS_OPENBOX_WARNING, 18, true, true);
        }
        return new HatchRoute(HatchRouteOutcome.CREATION_FAILED_NO_UI, 0, false, false);
    }

    private static int storageResult(List<PetState> list, List<PetState> list2, int n) {
        if (list.size() < 6) {
            return 0;
        }
        if (list2.size() < Math.max(0, n)) {
            return 1;
        }
        return 2;
    }

    private static int speciesForRoll(int n) {
        int n2;
        for (n2 = 0; n2 < RANDOM_THRESHOLDS.length && n < RANDOM_THRESHOLDS[n2]; ++n2) {
        }
        n2 = Math.max(0, Math.min(n2, RANDOM_SPECIES.length - 1));
        return RANDOM_SPECIES[n2];
    }

    public static final class AccelerationResult {
        public final AccelerationOutcome outcome;
        public final boolean eggActive;
        public final int eggType;
        public final int progressBefore;
        public final int progressAfter;
        public final int targetProgress;
        public final int itemId;
        public final int inventoryBefore;
        public final int inventoryAfter;

        private AccelerationResult(AccelerationOutcome accelerationOutcome, boolean bl, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.outcome = accelerationOutcome;
            this.eggActive = bl;
            this.eggType = n;
            this.progressBefore = n2;
            this.progressAfter = n3;
            this.targetProgress = n4;
            this.itemId = n5;
            this.inventoryBefore = n6;
            this.inventoryAfter = n7;
        }

        private static AccelerationResult notAvailable(boolean bl, int n, int n2, int n3, int n4) {
            return new AccelerationResult(AccelerationOutcome.NOT_AVAILABLE, bl, n, n2, n2, n3, n4, -1, -1);
        }

        private static AccelerationResult missingItem(boolean bl, int n, int n2, int n3, int n4, int n5) {
            return new AccelerationResult(AccelerationOutcome.MISSING_ITEM, bl, n, n2, n2, n3, n4, n5, n5);
        }

        private static AccelerationResult applied(boolean bl, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            return new AccelerationResult(AccelerationOutcome.APPLIED, bl, n, n2, n3, n4, n5, n6, n7);
        }
    }

    public static interface HatchedPetFactory {
        public PetState create(int var1, int var2);
    }

    public static final class HatchResult {
        public final HatchOutcome outcome;
        public final int eggTypeBefore;
        public final int eggTypeAfter;
        public final int progress;
        public final int speciesId;
        public final int storageResult;
        public final int randomRoll;
        public final int rosterSize;
        public final int bankSize;

        private HatchResult(HatchOutcome hatchOutcome, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8) {
            this.outcome = hatchOutcome;
            this.eggTypeBefore = n;
            this.eggTypeAfter = n2;
            this.progress = n3;
            this.speciesId = n4;
            this.storageResult = n5;
            this.randomRoll = n6;
            this.rosterSize = n7;
            this.bankSize = n8;
        }

        private static HatchResult inactive(int n, int n2, int n3, int n4) {
            return HatchResult.unchanged(HatchOutcome.INACTIVE, n, n2, -1, -1, -1, n3, n4);
        }

        private static HatchResult notReady(int n, int n2, int n3, int n4) {
            return HatchResult.unchanged(HatchOutcome.NOT_READY, n, n2, -1, -1, -1, n3, n4);
        }

        private static HatchResult creationFailed(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            return HatchResult.unchanged(HatchOutcome.CREATION_FAILED, n, n2, n3, n4, n5, n6, n7);
        }

        private static HatchResult hatched(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            return new HatchResult(HatchOutcome.HATCHED, n, n2, 0, n3, n4, n5, n6, n7);
        }

        private static HatchResult unchanged(HatchOutcome hatchOutcome, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            return new HatchResult(hatchOutcome, n, n, n2, n3, n4, n5, n6, n7);
        }
    }

    public static interface RandomPort {
        public int nextInt(String var1, int var2);
    }

    public static enum AccelerationOutcome {
        NOT_AVAILABLE,
        MISSING_ITEM,
        APPLIED;

    }

    public static final class AccelerationRoute {
        public final AccelerationRouteOutcome outcome;
        public final int bagMessageMode;
        public final boolean clampSelection;

        private AccelerationRoute(AccelerationRouteOutcome accelerationRouteOutcome, int n, boolean bl) {
            this.outcome = accelerationRouteOutcome;
            this.bagMessageMode = n;
            this.clampSelection = bl;
        }
    }

    public static enum AccelerationRouteOutcome {
        NOT_AVAILABLE_WARNING,
        MISSING_ITEM_NO_UI,
        SUCCESS_WARNING;

    }

    public static enum HatchOutcome {
        INACTIVE,
        NOT_READY,
        CREATION_FAILED,
        HATCHED;

    }

    public static final class HatchRoute {
        public final HatchRouteOutcome outcome;
        public final int bagMessageMode;
        public final boolean clampSelection;
        public final boolean prepareOpenBox;

        private HatchRoute(HatchRouteOutcome hatchRouteOutcome, int n, boolean bl, boolean bl2) {
            this.outcome = hatchRouteOutcome;
            this.bagMessageMode = n;
            this.clampSelection = bl;
            this.prepareOpenBox = bl2;
        }
    }

    public static enum HatchRouteOutcome {
        INACTIVE_NO_UI,
        NOT_READY_WARNING,
        CREATION_FAILED_NO_UI,
        SUCCESS_OPENBOX_WARNING;

    }
}

