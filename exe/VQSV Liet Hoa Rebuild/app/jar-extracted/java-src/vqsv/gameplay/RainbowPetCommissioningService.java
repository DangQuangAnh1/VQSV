/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import vqsv.gameplay.PetBankExpansionService;
import vqsv.pet.PetState;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.session.GameSession;
import vqsv.source.PetSourceAdapter;

public final class RainbowPetCommissioningService {
    public static final int ROSTER_CAPACITY = 6;

    public Result acquire(GameSession<?, ?> gameSession, int n, int n2, int n3) {
        Destination destination;
        if (gameSession == null || n < 0 || n >= 102) {
            return Result.invalid(n);
        }
        UnifiedPetRecord unifiedPetRecord = UnifiedPetCatalog.instance().byRuntimeId(100 + n);
        if (unifiedPetRecord == null) {
            return Result.invalid(n);
        }
        PetState petState = PetSourceAdapter.create(0, unifiedPetRecord.runtimeId, Math.max(1, Math.min(50, n2)), n3, 0, -1, -1);
        if (gameSession.pets.roster.size() < 6) {
            petState.slot = gameSession.pets.roster.size();
            gameSession.pets.roster.add(petState);
            destination = Destination.ROSTER;
        } else if (gameSession.pets.bank.size() < new PetBankExpansionService().capacity(gameSession)) {
            petState.slot = gameSession.pets.bank.size();
            gameSession.pets.bank.add(petState);
            destination = Destination.BANK;
        } else {
            return Result.full(unifiedPetRecord.runtimeId);
        }
        gameSession.progression.collection.markSeen(unifiedPetRecord.runtimeId);
        gameSession.progression.collection.markCollected(unifiedPetRecord.runtimeId);
        return Result.acquired(unifiedPetRecord.runtimeId, destination);
    }

    public static final class Result {
        public final boolean acquired;
        public final int runtimeSpeciesId;
        public final Destination destination;
        public final String reason;

        private Result(boolean bl, int n, Destination destination, String string) {
            this.acquired = bl;
            this.runtimeSpeciesId = n;
            this.destination = destination;
            this.reason = string;
        }

        static Result acquired(int n, Destination destination) {
            return new Result(true, n, destination, "");
        }

        static Result invalid(int n) {
            return new Result(false, n, Destination.NONE, "invalid-source-id");
        }

        static Result full(int n) {
            return new Result(false, n, Destination.NONE, "pet-storage-full");
        }
    }

    public static enum Destination {
        NONE,
        ROSTER,
        BANK;

    }
}

