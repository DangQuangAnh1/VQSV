/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import vqsv.battle.ui.VqsvMsgWarmView;

public final class VqsvBattleNoticeRenderState {
    public static final VqsvBattleNoticeRenderState EMPTY = new VqsvBattleNoticeRenderState("", "", VqsvMsgWarmView.EMPTY);
    public final String title;
    public final String prompt;
    public final VqsvMsgWarmView msgWarm;

    public VqsvBattleNoticeRenderState(String string, String string2, VqsvMsgWarmView vqsvMsgWarmView) {
        this.title = string == null ? "" : string;
        this.prompt = string2 == null ? "" : string2;
        this.msgWarm = vqsvMsgWarmView == null ? VqsvMsgWarmView.EMPTY : vqsvMsgWarmView;
    }

    public VqsvMsgWarmView warningView() {
        return this.msgWarm.visible() ? this.msgWarm : VqsvMsgWarmView.of(this.title, this.prompt);
    }
}

