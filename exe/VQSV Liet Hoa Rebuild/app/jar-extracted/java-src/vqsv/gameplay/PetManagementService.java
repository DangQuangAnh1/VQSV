/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.List;
import java.util.function.Predicate;
import vqsv.inventory.EquipmentEngine;
import vqsv.inventory.EquipmentState;
import vqsv.pet.PetState;

public final class PetManagementService {
    private final EquipmentEngine equipmentEngine = new EquipmentEngine();

    public ActivePetResult selectActivePet(List<PetState> list, int n, Predicate<PetState> predicate) {
        if (!PetManagementService.validPetIndex(list, n)) {
            return ActivePetResult.invalid(n);
        }
        PetState petState = list.get(n);
        if (!predicate.test(petState)) {
            return ActivePetResult.notLiving(n, petState.speciesId);
        }
        if (n == 0) {
            return ActivePetResult.alreadyActive(petState.speciesId);
        }
        list.remove(n);
        list.add(0, petState);
        PetManagementService.renumberSlots(list);
        return ActivePetResult.selected(n, petState.speciesId);
    }

    public ReleasePreparation prepareRelease(List<PetState> list, int n, Predicate<PetState> predicate) {
        if (!PetManagementService.validPetIndex(list, n)) {
            return ReleasePreparation.invalid(n);
        }
        PetState petState = list.get(n);
        if (predicate.test(petState)) {
            return ReleasePreparation.protectedPet(n, petState.speciesId);
        }
        return ReleasePreparation.ready(n, petState.speciesId);
    }

    public ReleaseResult confirmRelease(List<PetState> list, List<EquipmentState> list2, int n, Predicate<PetState> predicate, Predicate<PetState> predicate2) {
        if (!PetManagementService.validPetIndex(list, n)) {
            return ReleaseResult.invalid(n);
        }
        PetState petState = list.get(n);
        if (predicate.test(petState)) {
            return ReleaseResult.protectedPet(n, petState.speciesId);
        }
        if (!PetManagementService.hasOtherLivingPet(list, n, predicate2)) {
            return ReleaseResult.lastLiving(n);
        }
        PetState petState2 = petState;
        int n2 = petState2.speciesId;
        int n3 = petState2.heldEquipmentId;
        if (n3 >= 0) {
            this.equipmentEngine.applySelection(list2, n3, n3);
        }
        petState2.heldEquipmentId = -1;
        list.remove(n);
        PetManagementService.renumberSlots(list);
        int n4 = n;
        if (n4 >= list.size()) {
            n4 = Math.max(0, list.size() - 1);
        }
        return ReleaseResult.released(n, n4, n2, n3);
    }

    public EquipmentResult selectEquipment(List<PetState> list, List<EquipmentState> list2, int n, int n2) {
        if (n2 < 0 || !PetManagementService.validPetIndex(list, n)) {
            return EquipmentResult.invalid(n, n2);
        }
        PetState petState = list.get(n);
        int n3 = petState.heldEquipmentId;
        int n4 = PetManagementService.petIndexWearing(list, n2);
        EquipmentEngine.Mutation mutation = this.equipmentEngine.applySelection(list2, n3, n2);
        if (mutation.action == EquipmentEngine.SelectionAction.UNEQUIP) {
            petState.heldEquipmentId = -1;
            return EquipmentResult.unequipped(n, n2, n3, n4);
        }
        if (mutation.action != EquipmentEngine.SelectionAction.EQUIP) {
            return EquipmentResult.invalid(n, n2);
        }
        if (n3 >= 0) {
            petState.heldEquipmentId = -1;
        }
        if (PetManagementService.validPetIndex(list, n4)) {
            list.get((int)n4).heldEquipmentId = -1;
        }
        petState.heldEquipmentId = n2;
        return EquipmentResult.equipped(n, n2, n3, n4);
    }

    public BankDepositResult depositToBank(List<PetState> list, List<EquipmentState> list2, List<PetState> list3, int n, int n2, Predicate<PetState> predicate) {
        if (list3 != null && list3.size() >= n2) {
            return BankDepositResult.bankFull(n, list3.size(), n2);
        }
        if (!PetManagementService.validPetIndex(list, n)) {
            return list == null || list.isEmpty() ? BankDepositResult.emptyRoster(n, PetManagementService.bankSize(list3), n2) : BankDepositResult.invalid(n, PetManagementService.bankSize(list3), n2);
        }
        if (!PetManagementService.hasOtherLivingPet(list, n, predicate)) {
            return BankDepositResult.lastLiving(n, list.get((int)n).speciesId, list.size(), PetManagementService.bankSize(list3), n2);
        }
        PetState petState = list.remove(n);
        if (petState.heldEquipmentId >= 0) {
            this.equipmentEngine.applySelection(list2, petState.heldEquipmentId, petState.heldEquipmentId);
        }
        petState.heldEquipmentId = -1;
        petState.sourceD(false);
        list3.add(petState);
        PetManagementService.renumberSlots(list);
        PetManagementService.renumberSlots(list3);
        int n3 = n;
        if (n3 >= list.size()) {
            n3 = Math.max(0, list.size() - 1);
        }
        return BankDepositResult.deposited(n, n3, petState.speciesId, list.size(), list3.size(), n2);
    }

    public BankWithdrawResult withdrawFromBank(List<PetState> list, List<PetState> list2, int n, int n2) {
        if (list != null && list.size() >= n2) {
            return BankWithdrawResult.rosterFull(n, list.size(), n2);
        }
        if (!PetManagementService.validPetIndex(list2, n)) {
            return list2 == null || list2.isEmpty() ? BankWithdrawResult.emptyBank(n, PetManagementService.rosterSize(list), n2) : BankWithdrawResult.invalid(n, PetManagementService.rosterSize(list), n2);
        }
        PetState petState = list2.remove(n);
        petState.sourceD(false);
        list.add(petState);
        PetManagementService.renumberSlots(list);
        PetManagementService.renumberSlots(list2);
        int n3 = n;
        if (n3 >= list2.size()) {
            n3 = Math.max(0, list2.size() - 1);
        }
        return BankWithdrawResult.withdrawn(n, n3, petState.speciesId, list.size(), list2.size(), n2);
    }

    public BankReleaseResult releaseFromBank(List<PetState> list, int n, Predicate<PetState> predicate) {
        if (!PetManagementService.validPetIndex(list, n)) {
            return list == null || list.isEmpty() ? BankReleaseResult.emptyBank(n, PetManagementService.bankSize(list)) : BankReleaseResult.invalid(n, PetManagementService.bankSize(list));
        }
        PetState petState = list.get(n);
        if (predicate.test(petState)) {
            return BankReleaseResult.protectedPet(n, petState.speciesId, list.size());
        }
        PetState petState2 = list.remove(n);
        int n2 = n;
        if (n2 >= list.size()) {
            n2 = Math.max(0, list.size() - 1);
        }
        PetManagementService.renumberSlots(list);
        return BankReleaseResult.released(n, n2, petState2.speciesId, list.size());
    }

    private static boolean hasOtherLivingPet(List<PetState> list, int n, Predicate<PetState> predicate) {
        for (int i = 0; i < list.size(); ++i) {
            if (i == n || !predicate.test(list.get(i))) continue;
            return true;
        }
        return false;
    }

    private static int petIndexWearing(List<PetState> list, int n) {
        for (int i = 0; i < list.size(); ++i) {
            if (list.get((int)i).heldEquipmentId != n) continue;
            return i;
        }
        return -1;
    }

    private static boolean validPetIndex(List<PetState> list, int n) {
        return list != null && n >= 0 && n < list.size();
    }

    private static int bankSize(List<PetState> list) {
        return list == null ? 0 : list.size();
    }

    private static int rosterSize(List<PetState> list) {
        return list == null ? 0 : list.size();
    }

    private static void renumberSlots(List<PetState> list) {
        for (int i = 0; i < list.size(); ++i) {
            list.get((int)i).slot = i;
        }
    }

    public static final class ActivePetResult {
        public final ActivePetOutcome outcome;
        public final int selectedIndexBefore;
        public final int selectedIndexAfter;
        public final int speciesId;

        private ActivePetResult(ActivePetOutcome activePetOutcome, int n, int n2, int n3) {
            this.outcome = activePetOutcome;
            this.selectedIndexBefore = n;
            this.selectedIndexAfter = n2;
            this.speciesId = n3;
        }

        private static ActivePetResult invalid(int n) {
            return new ActivePetResult(ActivePetOutcome.INVALID_SELECTION, n, n, -1);
        }

        private static ActivePetResult notLiving(int n, int n2) {
            return new ActivePetResult(ActivePetOutcome.NOT_LIVING, n, 0, n2);
        }

        private static ActivePetResult alreadyActive(int n) {
            return new ActivePetResult(ActivePetOutcome.ALREADY_ACTIVE, 0, 0, n);
        }

        private static ActivePetResult selected(int n, int n2) {
            return new ActivePetResult(ActivePetOutcome.SELECTED, n, 0, n2);
        }
    }

    public static final class ReleasePreparation {
        public final ReleasePreparationOutcome outcome;
        public final int selectedIndex;
        public final int speciesId;

        private ReleasePreparation(ReleasePreparationOutcome releasePreparationOutcome, int n, int n2) {
            this.outcome = releasePreparationOutcome;
            this.selectedIndex = n;
            this.speciesId = n2;
        }

        private static ReleasePreparation invalid(int n) {
            return new ReleasePreparation(ReleasePreparationOutcome.INVALID_SELECTION, n, -1);
        }

        private static ReleasePreparation protectedPet(int n, int n2) {
            return new ReleasePreparation(ReleasePreparationOutcome.PROTECTED, n, n2);
        }

        private static ReleasePreparation ready(int n, int n2) {
            return new ReleasePreparation(ReleasePreparationOutcome.READY, n, n2);
        }
    }

    public static final class ReleaseResult {
        public final ReleaseOutcome outcome;
        public final int selectedIndexBefore;
        public final int selectedIndexAfter;
        public final int removedSpeciesId;
        public final int removedEquipmentId;

        private ReleaseResult(ReleaseOutcome releaseOutcome, int n, int n2, int n3, int n4) {
            this.outcome = releaseOutcome;
            this.selectedIndexBefore = n;
            this.selectedIndexAfter = n2;
            this.removedSpeciesId = n3;
            this.removedEquipmentId = n4;
        }

        private static ReleaseResult invalid(int n) {
            return new ReleaseResult(ReleaseOutcome.INVALID_SELECTION, n, n, -1, -1);
        }

        private static ReleaseResult lastLiving(int n) {
            return new ReleaseResult(ReleaseOutcome.LAST_LIVING, n, n, -1, -1);
        }

        private static ReleaseResult protectedPet(int n, int n2) {
            return new ReleaseResult(ReleaseOutcome.PROTECTED, n, n, n2, -1);
        }

        private static ReleaseResult released(int n, int n2, int n3, int n4) {
            return new ReleaseResult(ReleaseOutcome.RELEASED, n, n2, n3, n4);
        }
    }

    public static final class EquipmentResult {
        public final EquipmentOutcome outcome;
        public final int selectedPetIndex;
        public final int selectedEquipmentId;
        public final int previousEquipmentId;
        public final int previousPetIndex;

        private EquipmentResult(EquipmentOutcome equipmentOutcome, int n, int n2, int n3, int n4) {
            this.outcome = equipmentOutcome;
            this.selectedPetIndex = n;
            this.selectedEquipmentId = n2;
            this.previousEquipmentId = n3;
            this.previousPetIndex = n4;
        }

        private static EquipmentResult invalid(int n, int n2) {
            return new EquipmentResult(EquipmentOutcome.INVALID_SELECTION, n, n2, -1, -1);
        }

        private static EquipmentResult unequipped(int n, int n2, int n3, int n4) {
            return new EquipmentResult(EquipmentOutcome.UNEQUIPPED, n, n2, n3, n4);
        }

        private static EquipmentResult equipped(int n, int n2, int n3, int n4) {
            return new EquipmentResult(EquipmentOutcome.EQUIPPED, n, n2, n3, n4);
        }
    }

    public static final class BankDepositResult {
        public final BankDepositOutcome outcome;
        public final int selectedIndexBefore;
        public final int selectedIndexAfter;
        public final int speciesId;
        public final int rosterSizeAfter;
        public final int bankSizeAfter;
        public final int bankCapacity;

        private BankDepositResult(BankDepositOutcome bankDepositOutcome, int n, int n2, int n3, int n4, int n5, int n6) {
            this.outcome = bankDepositOutcome;
            this.selectedIndexBefore = n;
            this.selectedIndexAfter = n2;
            this.speciesId = n3;
            this.rosterSizeAfter = n4;
            this.bankSizeAfter = n5;
            this.bankCapacity = n6;
        }

        private static BankDepositResult invalid(int n, int n2, int n3) {
            return new BankDepositResult(BankDepositOutcome.INVALID_SELECTION, n, n, -1, -1, n2, n3);
        }

        private static BankDepositResult emptyRoster(int n, int n2, int n3) {
            return new BankDepositResult(BankDepositOutcome.EMPTY_ROSTER, n, n, -1, 0, n2, n3);
        }

        private static BankDepositResult bankFull(int n, int n2, int n3) {
            return new BankDepositResult(BankDepositOutcome.BANK_FULL, n, n, -1, -1, n2, n3);
        }

        private static BankDepositResult lastLiving(int n, int n2, int n3, int n4, int n5) {
            return new BankDepositResult(BankDepositOutcome.LAST_LIVING, n, n, n2, n3, n4, n5);
        }

        private static BankDepositResult deposited(int n, int n2, int n3, int n4, int n5, int n6) {
            return new BankDepositResult(BankDepositOutcome.DEPOSITED, n, n2, n3, n4, n5, n6);
        }
    }

    public static final class BankWithdrawResult {
        public final BankWithdrawOutcome outcome;
        public final int selectedIndexBefore;
        public final int selectedIndexAfter;
        public final int speciesId;
        public final int rosterSizeAfter;
        public final int bankSizeAfter;
        public final int rosterCapacity;

        private BankWithdrawResult(BankWithdrawOutcome bankWithdrawOutcome, int n, int n2, int n3, int n4, int n5, int n6) {
            this.outcome = bankWithdrawOutcome;
            this.selectedIndexBefore = n;
            this.selectedIndexAfter = n2;
            this.speciesId = n3;
            this.rosterSizeAfter = n4;
            this.bankSizeAfter = n5;
            this.rosterCapacity = n6;
        }

        private static BankWithdrawResult invalid(int n, int n2, int n3) {
            return new BankWithdrawResult(BankWithdrawOutcome.INVALID_SELECTION, n, n, -1, n2, -1, n3);
        }

        private static BankWithdrawResult emptyBank(int n, int n2, int n3) {
            return new BankWithdrawResult(BankWithdrawOutcome.EMPTY_BANK, n, n, -1, n2, 0, n3);
        }

        private static BankWithdrawResult rosterFull(int n, int n2, int n3) {
            return new BankWithdrawResult(BankWithdrawOutcome.ROSTER_FULL, n, n, -1, n2, -1, n3);
        }

        private static BankWithdrawResult withdrawn(int n, int n2, int n3, int n4, int n5, int n6) {
            return new BankWithdrawResult(BankWithdrawOutcome.WITHDRAWN, n, n2, n3, n4, n5, n6);
        }
    }

    public static final class BankReleaseResult {
        public final BankReleaseOutcome outcome;
        public final int selectedIndexBefore;
        public final int selectedIndexAfter;
        public final int speciesId;
        public final int bankSizeAfter;

        private BankReleaseResult(BankReleaseOutcome bankReleaseOutcome, int n, int n2, int n3, int n4) {
            this.outcome = bankReleaseOutcome;
            this.selectedIndexBefore = n;
            this.selectedIndexAfter = n2;
            this.speciesId = n3;
            this.bankSizeAfter = n4;
        }

        private static BankReleaseResult invalid(int n, int n2) {
            return new BankReleaseResult(BankReleaseOutcome.INVALID_SELECTION, n, n, -1, n2);
        }

        private static BankReleaseResult emptyBank(int n, int n2) {
            return new BankReleaseResult(BankReleaseOutcome.EMPTY_BANK, n, n, -1, n2);
        }

        private static BankReleaseResult protectedPet(int n, int n2, int n3) {
            return new BankReleaseResult(BankReleaseOutcome.PROTECTED, n, n, n2, n3);
        }

        private static BankReleaseResult released(int n, int n2, int n3, int n4) {
            return new BankReleaseResult(BankReleaseOutcome.RELEASED, n, n2, n3, n4);
        }
    }

    public static enum BankReleaseOutcome {
        INVALID_SELECTION,
        EMPTY_BANK,
        PROTECTED,
        RELEASED;

    }

    public static enum BankWithdrawOutcome {
        INVALID_SELECTION,
        EMPTY_BANK,
        ROSTER_FULL,
        WITHDRAWN;

    }

    public static enum BankDepositOutcome {
        INVALID_SELECTION,
        EMPTY_ROSTER,
        BANK_FULL,
        LAST_LIVING,
        DEPOSITED;

    }

    public static enum EquipmentOutcome {
        INVALID_SELECTION,
        UNEQUIPPED,
        EQUIPPED;

    }

    public static enum ReleaseOutcome {
        INVALID_SELECTION,
        PROTECTED,
        LAST_LIVING,
        RELEASED;

    }

    public static enum ReleasePreparationOutcome {
        INVALID_SELECTION,
        PROTECTED,
        READY;

    }

    public static enum ActivePetOutcome {
        INVALID_SELECTION,
        NOT_LIVING,
        ALREADY_ACTIVE,
        SELECTED;

    }
}

