/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

import vqsv.fashion.FashionEconomyTier;
import vqsv.fashion.SourceFashionRecord;

public final class FashionEconomyEntry {
    public final String stableKey;
    public final FashionEconomyTier tier;
    public final int selectionWeight;
    public final String provenance;
    public final SourceFashionRecord sourceFashion;

    FashionEconomyEntry(String string, FashionEconomyTier fashionEconomyTier, int n, String string2, SourceFashionRecord sourceFashionRecord) {
        this.stableKey = string;
        this.tier = fashionEconomyTier;
        this.selectionWeight = n;
        this.provenance = string2;
        this.sourceFashion = sourceFashionRecord;
    }
}

