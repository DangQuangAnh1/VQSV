/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vqsv.status.StatusDefinition;

public final class RainbowStatusCatalog {
    public static final int DEBUFF_BANK = 2;
    public static final int SOURCE_ID_CAPACITY = 9;
    public static final int BURN_RESERVED_ID = 1;
    public static final int PARALYSIS_ALIAS_ID = 2;
    public static final int VQSV4_BLEEDING_ID = 7;
    public static final int VQSV4_SLEEP_ID = 8;
    private static final RainbowStatusCatalog INSTANCE = new RainbowStatusCatalog();
    private final StatusDefinition[] bySource = new StatusDefinition[9];
    private final Map<String, StatusDefinition> byKey = new LinkedHashMap<String, StatusDefinition>();
    private final List<StatusDefinition> definitions;

    private RainbowStatusCatalog() {
        this.register(RainbowStatusCatalog.definition(0, "petrified", "H\u00f3a \u0110\u00e1", StatusDefinition.TickPhase.ACTION_TRIGGER, StatusDefinition.ConsumePolicy.ACTION));
        this.register(RainbowStatusCatalog.definition(3, "charmed", "M\u1ecb Ho\u1eb7c", StatusDefinition.TickPhase.ACTIVE_OWNER_ROUND, StatusDefinition.ConsumePolicy.DURATION));
        this.register(RainbowStatusCatalog.definition(4, "bound", "Giam C\u1ea7m", StatusDefinition.TickPhase.ACTIVE_OWNER_ROUND, StatusDefinition.ConsumePolicy.DURATION));
        this.register(RainbowStatusCatalog.definition(5, "corrosion", "H\u1ee7 Th\u1ef1c", StatusDefinition.TickPhase.ACTIVE_OWNER_ROUND, StatusDefinition.ConsumePolicy.DURATION));
        this.register(RainbowStatusCatalog.definition(6, "tier_lock", "Phong B\u1ebf", StatusDefinition.TickPhase.ACTIVE_OWNER_ROUND, StatusDefinition.ConsumePolicy.DURATION));
        this.register(RainbowStatusCatalog.vqsv4Definition(7, "bleeding", "X\u00e9 R\u00e1ch", StatusDefinition.TickPhase.ACTIVE_OWNER_ROUND, StatusDefinition.ConsumePolicy.DURATION));
        this.register(RainbowStatusCatalog.vqsv4Definition(8, "sleep", "Ng\u1ee7", StatusDefinition.TickPhase.ACTION_TRIGGER, StatusDefinition.ConsumePolicy.ACTION));
        this.definitions = Collections.unmodifiableList(new ArrayList<StatusDefinition>(this.byKey.values()));
    }

    public static RainbowStatusCatalog instance() {
        return INSTANCE;
    }

    public StatusDefinition bySource(int n) {
        if (n < 0 || n >= this.bySource.length) {
            return null;
        }
        return this.bySource[n];
    }

    public StatusDefinition byStableKey(String string) {
        return this.byKey.get(string);
    }

    public List<StatusDefinition> definitions() {
        return this.definitions;
    }

    public boolean excludedOrReserved(int n) {
        return n == 1;
    }

    public boolean aliasOnly(int n) {
        return n == 2;
    }

    public static String sourceStableKey(int n) {
        return String.format("CV-EFFECT-11-%02d", n);
    }

    private void register(StatusDefinition statusDefinition) {
        if (this.byKey.put(statusDefinition.stableKey, statusDefinition) != null || this.bySource[statusDefinition.sourceNumericId] != null) {
            throw new IllegalStateException("Duplicate C\u1ea7u V\u1ed3ng status identity " + statusDefinition.stableKey);
        }
        this.bySource[statusDefinition.sourceNumericId] = statusDefinition;
    }

    private static StatusDefinition definition(int n, String string, String string2, StatusDefinition.TickPhase tickPhase, StatusDefinition.ConsumePolicy consumePolicy) {
        return new StatusDefinition(RainbowStatusCatalog.sourceStableKey(n), string, string2, 2, n, StatusDefinition.Kind.DEBUFF, tickPhase, StatusDefinition.RefreshPolicy.REPLACE_AND_REFRESH, consumePolicy, 1);
    }

    private static StatusDefinition vqsv4Definition(int n, String string, String string2, StatusDefinition.TickPhase tickPhase, StatusDefinition.ConsumePolicy consumePolicy) {
        return new StatusDefinition(String.format("V4-EFFECT-%02d", n - 7), string, string2, 2, n, StatusDefinition.Kind.DEBUFF, tickPhase, StatusDefinition.RefreshPolicy.REPLACE_AND_REFRESH, consumePolicy, 1);
    }
}

