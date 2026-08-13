/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vqsv.status.LietHoaStatusCatalog;
import vqsv.status.RainbowStatusCatalog;
import vqsv.status.StatusDefinition;

public final class UnifiedStatusCatalog {
    public static final int BANK_COUNT = 3;
    public static final String RAINBOW_PARALYSIS_ALIAS = "CV-EFFECT-11-02";
    private static final UnifiedStatusCatalog INSTANCE = new UnifiedStatusCatalog();
    private final Map<String, StatusDefinition> canonicalByKey = new LinkedHashMap<String, StatusDefinition>();
    private final List<StatusDefinition> definitions;
    private final StatusDefinition canonicalParalysis;

    private UnifiedStatusCatalog() {
        for (StatusDefinition statusDefinition : LietHoaStatusCatalog.instance().definitions()) {
            this.register(statusDefinition);
        }
        for (StatusDefinition statusDefinition : RainbowStatusCatalog.instance().definitions()) {
            this.register(statusDefinition);
        }
        this.canonicalParalysis = LietHoaStatusCatalog.instance().bySource(1, 10);
        this.canonicalByKey.put(RAINBOW_PARALYSIS_ALIAS, this.canonicalParalysis);
        ArrayList<StatusDefinition> arrayList = new ArrayList<StatusDefinition>(LietHoaStatusCatalog.instance().definitions());
        arrayList.addAll(RainbowStatusCatalog.instance().definitions());
        this.definitions = Collections.unmodifiableList(arrayList);
    }

    public static UnifiedStatusCatalog instance() {
        return INSTANCE;
    }

    public int bankCapacity(int n) {
        if (n == 0) {
            return 15;
        }
        if (n == 1) {
            return 11;
        }
        if (n == 2) {
            return 9;
        }
        throw new IllegalArgumentException("Unknown status bank " + n + ".");
    }

    public StatusDefinition bySource(int n, int n2) {
        if (n == 0 || n == 1) {
            return LietHoaStatusCatalog.instance().bySource(n, n2);
        }
        if (n != 2) {
            return null;
        }
        if (n2 == 2) {
            return this.canonicalParalysis;
        }
        return RainbowStatusCatalog.instance().bySource(n2);
    }

    public StatusDefinition requireStableKey(String string) {
        StatusDefinition statusDefinition = this.canonicalByKey.get(string);
        if (statusDefinition == null) {
            throw new IllegalArgumentException("Unknown unified status key: " + string);
        }
        return statusDefinition;
    }

    public StatusDefinition requirePersistedIdentity(String string, int n, int n2) {
        if (RAINBOW_PARALYSIS_ALIAS.equals(string) && n == 2 && n2 == 2) {
            return this.canonicalParalysis;
        }
        if (n == 2 && RainbowStatusCatalog.instance().excludedOrReserved(n2)) {
            throw new IllegalArgumentException("Excluded C\u1ea7u V\u1ed3ng status cannot enter save: " + string);
        }
        StatusDefinition statusDefinition = this.requireStableKey(string);
        if (statusDefinition.sourceBank != n || statusDefinition.sourceNumericId != n2) {
            throw new IllegalArgumentException("Status stable/numeric identity mismatch for " + string);
        }
        return statusDefinition;
    }

    public StatusDefinition canonicalize(StatusDefinition statusDefinition) {
        if (statusDefinition == null) {
            throw new IllegalArgumentException("Status definition cannot be null.");
        }
        StatusDefinition statusDefinition2 = this.requireStableKey(statusDefinition.stableKey);
        if (statusDefinition2.sourceBank != statusDefinition.sourceBank || statusDefinition2.sourceNumericId != statusDefinition.sourceNumericId) {
            throw new IllegalArgumentException("Status stable/numeric identity mismatch for " + statusDefinition.stableKey);
        }
        return statusDefinition2;
    }

    public boolean excludedOrReserved(int n, int n2) {
        return n == 2 && RainbowStatusCatalog.instance().excludedOrReserved(n2);
    }

    public boolean aliasOnly(int n, int n2) {
        return n == 2 && RainbowStatusCatalog.instance().aliasOnly(n2);
    }

    public List<StatusDefinition> definitions() {
        return this.definitions;
    }

    private void register(StatusDefinition statusDefinition) {
        if (this.canonicalByKey.put(statusDefinition.stableKey, statusDefinition) != null) {
            throw new IllegalStateException("Duplicate unified status key " + statusDefinition.stableKey);
        }
    }
}

