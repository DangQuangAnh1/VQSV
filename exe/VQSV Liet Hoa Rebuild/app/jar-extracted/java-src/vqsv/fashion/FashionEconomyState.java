/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

import java.security.SecureRandom;
import vqsv.fashion.FashionEconomyCatalog;

public final class FashionEconomyState {
    private static final SecureRandom SEED_SOURCE = new SecureRandom();
    private String profileVersion = "unified-fashion-economy-v1";
    private String poolVersion = "FASH-POOL-SOURCE-V1";
    private int blindBagCount;
    private int fragmentCount;
    private long drawSeed = SEED_SOURCE.nextLong();
    private long drawIndex;

    public String profileVersion() {
        return this.profileVersion;
    }

    public String poolVersion() {
        return this.poolVersion;
    }

    public int blindBagCount() {
        return this.blindBagCount;
    }

    public int fragmentCount() {
        return this.fragmentCount;
    }

    public long drawSeed() {
        return this.drawSeed;
    }

    public long drawIndex() {
        return this.drawIndex;
    }

    public FashionEconomyCatalog.DrawPreview previewNextDraw() {
        return FashionEconomyCatalog.instance().preview(this.drawSeed, this.drawIndex);
    }

    boolean hasSupportedVersions() {
        return "unified-fashion-economy-v1".equals(this.profileVersion) && "FASH-POOL-SOURCE-V1".equals(this.poolVersion);
    }

    void commitPurchase(int n) {
        if (n <= 0 || n > 99 - this.blindBagCount) {
            throw new IllegalStateException("Invalid staged fashion bag purchase.");
        }
        this.blindBagCount += n;
    }

    void commitOpen(int n) {
        if (this.blindBagCount <= 0 || this.drawIndex == Long.MAX_VALUE || n < 0 || n > 999999 - this.fragmentCount) {
            throw new IllegalStateException("Invalid staged fashion bag open.");
        }
        --this.blindBagCount;
        this.fragmentCount += n;
        ++this.drawIndex;
    }

    void commitExchange(int n) {
        if (n <= 0 || n > this.fragmentCount) {
            throw new IllegalStateException("Invalid staged fashion exchange.");
        }
        this.fragmentCount -= n;
    }

    public void restore(String string, String string2, int n, int n2, long l, long l2) {
        if (!"unified-fashion-economy-v1".equals(string) || !"FASH-POOL-SOURCE-V1".equals(string2)) {
            throw new IllegalArgumentException("Unsupported fashion economy version.");
        }
        if (n < 0 || n > 99 || n2 < 0 || n2 > 999999 || l2 < 0L) {
            throw new IllegalArgumentException("Invalid fashion economy state.");
        }
        this.profileVersion = string;
        this.poolVersion = string2;
        this.blindBagCount = n;
        this.fragmentCount = n2;
        this.drawSeed = l;
        this.drawIndex = l2;
    }
}

