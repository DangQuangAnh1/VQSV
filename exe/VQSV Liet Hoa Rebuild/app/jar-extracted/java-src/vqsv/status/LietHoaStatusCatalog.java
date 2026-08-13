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

public final class LietHoaStatusCatalog {
    public static final int BUFF_BANK = 0;
    public static final int DEBUFF_BANK = 1;
    public static final int BUFF_COUNT = 15;
    public static final int DEBUFF_COUNT = 11;
    private static final String[] BUFF_NAMES = new String[]{"S\u00fac L\u1ef1c", "Ph\u00e1 Ph\u1ee7", "Kinh C\u1ee9c", "Kh\u00f4i ph\u1ee5c", "Ph\u00f2ng ng\u1ef1", "V\u00f4 h\u00ecnh", "Ki\u00ean nh\u1eabn", "Linh X\u1ea3o", "\u0110i\u1ec7n \u00e1p", "H\u1ecfa Th\u1ea1ch", "Man L\u1ef1c", "Th\u00e2u Th\u1ee7", "Gia T\u1ed1c", "Th\u1ea1ch H\u00f3a", "Th\u1ea1ch Phu"};
    private static final String[] DEBUFF_NAMES = new String[]{"Gieo H\u1ea1t", "M\u00ea Mu\u1ed9i", "Qu\u1ea5n Quanh", "Th\u1ef1c Lo\u1ea1i", "M\u1ee5c", "Ch\u1eadm Ch\u1ea1p", "Nh\u1ee5t Ch\u00ed", "Ph\u00f2ng Ng\u1ef1", "Qu\u1ef7 M\u1ecb", "H\u1ed7n Lo\u1ea1n", "T\u00ea Li\u1ec7t"};
    private static final LietHoaStatusCatalog INSTANCE = new LietHoaStatusCatalog();
    private final StatusDefinition[][] bySource = new StatusDefinition[][]{new StatusDefinition[15], new StatusDefinition[11]};
    private final Map<String, StatusDefinition> byKey = new LinkedHashMap<String, StatusDefinition>();
    private final List<StatusDefinition> definitions;

    private LietHoaStatusCatalog() {
        int n;
        for (n = 0; n < 15; ++n) {
            this.register(LietHoaStatusCatalog.definition(0, n));
        }
        for (n = 0; n < 11; ++n) {
            this.register(LietHoaStatusCatalog.definition(1, n));
        }
        this.definitions = Collections.unmodifiableList(new ArrayList<StatusDefinition>(this.byKey.values()));
    }

    public static LietHoaStatusCatalog instance() {
        return INSTANCE;
    }

    public StatusDefinition bySource(int n, int n2) {
        if (n < 0 || n >= this.bySource.length || n2 < 0 || n2 >= this.bySource[n].length) {
            return null;
        }
        return this.bySource[n][n2];
    }

    public StatusDefinition requireStableKey(String string) {
        StatusDefinition statusDefinition = this.byKey.get(string);
        if (statusDefinition == null) {
            throw new IllegalArgumentException("Unknown Li\u1ec7t H\u1ecfa status key: " + string);
        }
        return statusDefinition;
    }

    public List<StatusDefinition> definitions() {
        return this.definitions;
    }

    private void register(StatusDefinition statusDefinition) {
        if (this.byKey.put(statusDefinition.stableKey, statusDefinition) != null || this.bySource[statusDefinition.sourceBank][statusDefinition.sourceNumericId] != null) {
            throw new IllegalStateException("Duplicate Li\u1ec7t H\u1ecfa status identity " + statusDefinition.stableKey);
        }
        this.bySource[statusDefinition.sourceBank][statusDefinition.sourceNumericId] = statusDefinition;
    }

    private static StatusDefinition definition(int n, int n2) {
        StatusDefinition.Kind kind = n == 0 ? StatusDefinition.Kind.BUFF : StatusDefinition.Kind.DEBUFF;
        StatusDefinition.TickPhase tickPhase = StatusDefinition.TickPhase.ACTIVE_OWNER_ROUND;
        StatusDefinition.RefreshPolicy refreshPolicy = StatusDefinition.RefreshPolicy.REPLACE_AND_REFRESH;
        StatusDefinition.ConsumePolicy consumePolicy = StatusDefinition.ConsumePolicy.DURATION;
        int n3 = 1;
        if (n == 0 && (n2 == 3 || n2 == 13)) {
            tickPhase = StatusDefinition.TickPhase.OWNER_TURN_END;
        }
        if (n == 0 && n2 == 4) {
            refreshPolicy = StatusDefinition.RefreshPolicy.STACK_AND_REFRESH;
            n3 = 3;
        } else if (n == 0 && n2 == 11) {
            tickPhase = StatusDefinition.TickPhase.INSTANT;
            refreshPolicy = StatusDefinition.RefreshPolicy.TRANSFER;
            consumePolicy = StatusDefinition.ConsumePolicy.INSTANT;
        } else if (n == 0 && n2 == 12) {
            tickPhase = StatusDefinition.TickPhase.ACTION_TRIGGER;
            consumePolicy = StatusDefinition.ConsumePolicy.CHARGE;
        } else if (n == 0 && n2 == 0) {
            tickPhase = StatusDefinition.TickPhase.ACTION_TRIGGER;
            consumePolicy = StatusDefinition.ConsumePolicy.ACTION;
        } else if (n == 1 && (n2 == 8 || n2 == 9)) {
            tickPhase = StatusDefinition.TickPhase.ACTION_TRIGGER;
            consumePolicy = StatusDefinition.ConsumePolicy.ACTION;
        }
        return new StatusDefinition(String.format("LH-EFFECT-%d-%02d", n + 6, n2), n == 1 && n2 == 10 ? "paralysis" : String.format("lh-status-%d-%02d", n, n2), n == 0 ? BUFF_NAMES[n2] : DEBUFF_NAMES[n2], n, n2, kind, tickPhase, refreshPolicy, consumePolicy, n3);
    }
}

