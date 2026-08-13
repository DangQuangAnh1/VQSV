/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class BattleStatusPresentation {
    public final int sourceBank;
    public final int sourceNumericId;
    public final String stableKey;
    public final String displayName;
    public final IconKind iconKind;
    public final int lietHoaAtlasCell;
    public final String resourcePath;
    public final int remainingDuration;
    public final boolean actionOwnedDuration;

    public BattleStatusPresentation(int n, int n2, String string, String string2, IconKind iconKind, int n3, String string3, int n4, boolean bl) {
        this.sourceBank = n;
        this.sourceNumericId = n2;
        this.stableKey = string == null ? "" : string;
        this.displayName = string2 == null ? "" : string2;
        this.iconKind = iconKind == null ? IconKind.LIET_HOA_ATLAS : iconKind;
        this.lietHoaAtlasCell = n3;
        this.resourcePath = string3 == null ? "" : string3;
        this.remainingDuration = Math.max(0, n4);
        this.actionOwnedDuration = bl;
    }

    public static enum IconKind {
        LIET_HOA_ATLAS,
        RAINBOW_RESOURCE;

    }
}

