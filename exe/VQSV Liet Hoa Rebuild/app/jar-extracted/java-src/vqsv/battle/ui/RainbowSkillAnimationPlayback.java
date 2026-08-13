/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import vqsv.battle.ui.RainbowSkillAnimationCatalog;
import vqsv.battle.ui.RainbowSkillAnimationView;

public final class RainbowSkillAnimationPlayback {
    private final RainbowSkillAnimationCatalog.Descriptor descriptor;
    private final RainbowSkillAnimationCatalog.Group group;
    private final RainbowSkillAnimationCatalog.Vqsv4Animation vqsv4Animation;
    private int frameIndex;
    private int ticksInFrame;
    private boolean finished;

    private RainbowSkillAnimationPlayback(RainbowSkillAnimationCatalog.Descriptor descriptor) {
        this.descriptor = descriptor;
        if (descriptor.vqsv4) {
            this.group = null;
            this.vqsv4Animation = RainbowSkillAnimationCatalog.instance().vqsv4Animation(descriptor.groupId);
        } else {
            this.group = RainbowSkillAnimationCatalog.instance().group(descriptor.groupId);
            this.vqsv4Animation = null;
        }
    }

    public static RainbowSkillAnimationPlayback start(String string) {
        RainbowSkillAnimationCatalog.Descriptor descriptor = RainbowSkillAnimationCatalog.instance().descriptor(string);
        return descriptor == null ? null : new RainbowSkillAnimationPlayback(descriptor);
    }

    public boolean active() {
        return !this.finished;
    }

    public int frameIndex() {
        return this.frameIndex;
    }

    public int cellId() {
        return this.finished ? -1 : (this.descriptor.vqsv4 ? this.frameIndex : this.group.cellIdAt(this.descriptor.animationId, this.frameIndex));
    }

    public void tick() {
        int n;
        if (this.finished) {
            return;
        }
        ++this.ticksInFrame;
        int n2 = n = this.descriptor.vqsv4 ? this.vqsv4Animation.durationTicksAt(this.frameIndex) : this.group.durationTicksAt(this.descriptor.animationId, this.frameIndex);
        if (this.ticksInFrame < n) {
            return;
        }
        this.ticksInFrame = 0;
        ++this.frameIndex;
        if (this.frameIndex >= this.descriptor.frameCount) {
            this.frameIndex = Math.max(0, this.descriptor.frameCount - 1);
            this.finished = true;
        }
    }

    public RainbowSkillAnimationView view(int n, boolean bl) {
        return this.view(n, bl, n, bl);
    }

    public RainbowSkillAnimationView view(int n, boolean bl, int n2, boolean bl2) {
        if (this.finished) {
            return RainbowSkillAnimationView.EMPTY;
        }
        return new RainbowSkillAnimationView(true, this.descriptor.stableSkillKey, this.descriptor.groupId, this.descriptor.animationId, this.frameIndex, this.cellId(), n, bl, n2, bl2);
    }
}

