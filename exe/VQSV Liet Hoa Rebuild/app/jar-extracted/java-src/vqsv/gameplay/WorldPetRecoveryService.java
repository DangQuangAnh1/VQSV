/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.List;
import vqsv.inventory.CurrencyEngine;
import vqsv.inventory.CurrencyState;
import vqsv.pet.PetState;
import vqsv.status.StatusLifecycle;

public final class WorldPetRecoveryService {
    private final CurrencyEngine currencyEngine = new CurrencyEngine();

    public Quote quote(List<PetState> list, PetRecoveryPort petRecoveryPort) {
        int n = 0;
        for (PetState petState : list) {
            petState.ensureStatusStateFromLegacy();
            int n2 = Math.max(1, petRecoveryPort.maxHp(petState));
            int n3 = petState.currentHp < 0 ? n2 : petState.currentHp;
            n = Math.max(n, Math.max(0, n2 - n3));
            if (!StatusLifecycle.hasDurableDebuffs(petState.statusState)) continue;
            n = Math.max(n, 1);
        }
        return n == 0 ? Quote.notNeeded() : Quote.ready(n);
    }

    public RecoveryResult recover(List<PetState> list, CurrencyState currencyState, PetRecoveryPort petRecoveryPort) {
        Quote quote = this.quote(list, petRecoveryPort);
        if (quote.outcome == QuoteOutcome.NO_RECOVERY_NEEDED) {
            return RecoveryResult.notNeeded(quote, currencyState.money);
        }
        if (!this.currencyEngine.canPay(currencyState, CurrencyEngine.CurrencyKind.MONEY, quote.cost)) {
            return RecoveryResult.insufficient(quote, currencyState.money);
        }
        int n = currencyState.money;
        this.currencyEngine.pay(currencyState, CurrencyEngine.CurrencyKind.MONEY, quote.cost);
        for (PetState petState : list) {
            petRecoveryPort.recoverFull(petState);
            StatusLifecycle.shopRecovery(petState.statusState);
            petState.projectStatusStateToLegacy();
        }
        return RecoveryResult.recovered(quote, list.size(), n, currencyState.money);
    }

    public static interface PetRecoveryPort {
        public int maxHp(PetState var1);

        public void recoverFull(PetState var1);
    }

    public static final class Quote {
        public final QuoteOutcome outcome;
        public final int cost;

        private Quote(QuoteOutcome quoteOutcome, int n) {
            this.outcome = quoteOutcome;
            this.cost = n;
        }

        private static Quote notNeeded() {
            return new Quote(QuoteOutcome.NO_RECOVERY_NEEDED, -1);
        }

        private static Quote ready(int n) {
            return new Quote(QuoteOutcome.READY, n);
        }
    }

    public static enum QuoteOutcome {
        NO_RECOVERY_NEEDED,
        READY;

    }

    public static final class RecoveryResult {
        public final RecoveryOutcome outcome;
        public final Quote quote;
        public final int petsRecovered;
        public final int moneyBefore;
        public final int moneyAfter;

        private RecoveryResult(RecoveryOutcome recoveryOutcome, Quote quote, int n, int n2, int n3) {
            this.outcome = recoveryOutcome;
            this.quote = quote;
            this.petsRecovered = n;
            this.moneyBefore = n2;
            this.moneyAfter = n3;
        }

        private static RecoveryResult notNeeded(Quote quote, int n) {
            return new RecoveryResult(RecoveryOutcome.NO_RECOVERY_NEEDED, quote, 0, n, n);
        }

        private static RecoveryResult insufficient(Quote quote, int n) {
            return new RecoveryResult(RecoveryOutcome.INSUFFICIENT_MONEY, quote, 0, n, n);
        }

        private static RecoveryResult recovered(Quote quote, int n, int n2, int n3) {
            return new RecoveryResult(RecoveryOutcome.RECOVERED, quote, n, n2, n3);
        }
    }

    public static enum RecoveryOutcome {
        NO_RECOVERY_NEEDED,
        INSUFFICIENT_MONEY,
        RECOVERED;

    }
}

