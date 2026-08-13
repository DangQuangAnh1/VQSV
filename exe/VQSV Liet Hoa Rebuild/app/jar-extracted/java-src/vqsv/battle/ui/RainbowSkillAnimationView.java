/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class RainbowSkillAnimationView {
    public static final RainbowSkillAnimationView EMPTY = new RainbowSkillAnimationView(false, "", -1, -1, -1, -1, -1, false, -1, false);
    public final boolean visible;
    public final String stableSkillKey;
    public final int groupId;
    public final int animationId;
    public final int frameIndex;
    public final int cellId;
    public final int targetSlot;
    public final boolean targetPlayerSide;
    public final int casterSlot;
    public final boolean casterPlayerSide;

    public RainbowSkillAnimationView(boolean bl, String string, int n, int n2, int n3, int n4, int n5, boolean bl2) {
        this(bl, string, n, n2, n3, n4, n5, bl2, n5, bl2);
    }

    public RainbowSkillAnimationView(boolean bl, String string, int n, int n2, int n3, int n4, int n5, boolean bl2, int n6, boolean bl3) {
        this.visible = bl;
        this.stableSkillKey = string == null ? "" : string;
        this.groupId = n;
        this.animationId = n2;
        this.frameIndex = n3;
        this.cellId = n4;
        this.targetSlot = n5;
        this.targetPlayerSide = bl2;
        this.casterSlot = n6;
        this.casterPlayerSide = bl3;
    }
}

