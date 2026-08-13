/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

public final class StatusDefinition {
    public final String stableKey;
    public final String semanticKey;
    public final String displayName;
    public final int sourceBank;
    public final int sourceNumericId;
    public final Kind kind;
    public final TickPhase tickPhase;
    public final RefreshPolicy refreshPolicy;
    public final ConsumePolicy consumePolicy;
    public final int stackCap;

    public StatusDefinition(String string, String string2, String string3, int n, int n2, Kind kind, TickPhase tickPhase, RefreshPolicy refreshPolicy, ConsumePolicy consumePolicy, int n3) {
        this.stableKey = StatusDefinition.requireText(string, "stable key");
        this.semanticKey = StatusDefinition.requireText(string2, "semantic key");
        this.displayName = StatusDefinition.requireText(string3, "display name");
        if (n < 0 || n >= 3 || n2 < 0) {
            throw new IllegalArgumentException("Invalid source status identity " + string + ".");
        }
        this.sourceBank = n;
        this.sourceNumericId = n2;
        this.kind = kind;
        this.tickPhase = tickPhase;
        this.refreshPolicy = refreshPolicy;
        this.consumePolicy = consumePolicy;
        this.stackCap = Math.max(1, n3);
    }

    public StatusDefinition(String string, int n, int n2, Kind kind, TickPhase tickPhase, RefreshPolicy refreshPolicy, ConsumePolicy consumePolicy, int n3) {
        this(string, string, string, n, n2, kind, tickPhase, refreshPolicy, consumePolicy, n3);
    }

    public boolean durableOutsideBattle() {
        return this.kind == Kind.DEBUFF;
    }

    private static String requireText(String string, String string2) {
        if (string == null || string.trim().isEmpty()) {
            throw new IllegalArgumentException("Status " + string2 + " cannot be empty.");
        }
        return string;
    }

    public static enum Kind {
        BUFF,
        DEBUFF;

    }

    public static enum TickPhase {
        ACTIVE_OWNER_ROUND,
        OWNER_TURN_END,
        ACTION_TRIGGER,
        INSTANT;

    }

    public static enum RefreshPolicy {
        REPLACE_AND_REFRESH,
        STACK_AND_REFRESH,
        TRANSFER,
        INSTANT;

    }

    public static enum ConsumePolicy {
        DURATION,
        ACTION,
        CHARGE,
        INSTANT;

    }
}

