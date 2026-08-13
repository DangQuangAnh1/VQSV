/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

import vqsv.fashion.SourceFashionCatalog;

public final class SourceFashionRecord {
    public final String stableKey;
    public final SourceKind sourceKind;
    public final String resourceFamily;
    public final int resourceId;
    public final int animationBase;
    public final int animationSpan;
    public final boolean collectible;
    public final String provenance;
    public final String sourcePng;
    public final String sourceMetadata;
    public final String packagedPng;
    public final String packagedMetadata;
    public final String pngSha256;
    public final String metadataSha256;

    SourceFashionRecord(String[] stringArray, SourceFashionCatalog.Header header) {
        this.stableKey = header.text(stringArray, "stable_key");
        this.sourceKind = SourceFashionRecord.parseKind(header.text(stringArray, "source_kind"));
        this.resourceFamily = header.text(stringArray, "resource_family");
        this.resourceId = header.integer(stringArray, "resource_id");
        this.animationBase = header.integer(stringArray, "animation_base");
        this.animationSpan = header.integer(stringArray, "animation_span");
        this.collectible = header.integer(stringArray, "collectible") == 1;
        this.provenance = header.text(stringArray, "provenance");
        this.sourcePng = header.text(stringArray, "source_png");
        this.sourceMetadata = header.text(stringArray, "source_metadata");
        this.packagedPng = header.text(stringArray, "packaged_png");
        this.packagedMetadata = header.text(stringArray, "packaged_metadata");
        this.pngSha256 = header.text(stringArray, "png_sha256");
        this.metadataSha256 = header.text(stringArray, "metadata_sha256");
    }

    private static SourceKind parseKind(String string) {
        switch (string) {
            case "base": {
                return SourceKind.BASE;
            }
            case "liet-hoa": {
                return SourceKind.LIET_HOA;
            }
            case "cau-vong": {
                return SourceKind.CAU_VONG;
            }
        }
        throw new IllegalStateException("Unknown fashion source kind " + string);
    }

    public static enum SourceKind {
        BASE,
        LIET_HOA,
        CAU_VONG;

    }
}

