/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

public final class FashionEconomyTier {
    public final String code;
    public final String label;
    public final int probabilityBps;
    public final int duplicateFragments;
    public final int exchangeFragments;
    public final int equivalentDuplicates;
    public final String provenance;

    FashionEconomyTier(String string, String string2, int n, int n2, int n3, int n4, String string3) {
        this.code = string;
        this.label = string2;
        this.probabilityBps = n;
        this.duplicateFragments = n2;
        this.exchangeFragments = n3;
        this.equivalentDuplicates = n4;
        this.provenance = string3;
    }
}

