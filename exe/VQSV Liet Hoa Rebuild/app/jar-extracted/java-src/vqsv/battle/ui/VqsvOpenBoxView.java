/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import vqsv.text.VqsvTextCodec;

public final class VqsvOpenBoxView {
    public static final VqsvOpenBoxView EMPTY = new VqsvOpenBoxView("");
    public static final int FRAME_WIDGET_ID = 1;
    public static final int TEXT_WIDGET_ID = 2;
    public static final int SPRITE_BANK = 257;
    public static final int FRAME_ANIM_STATE = 9;
    public static final int READY_CURSOR = 3;
    public final String message;

    private VqsvOpenBoxView(String string) {
        this.message = VqsvTextCodec.decodeMojibake(string == null ? "" : string);
    }

    public static VqsvOpenBoxView of(String string) {
        return new VqsvOpenBoxView(string);
    }

    public boolean visible() {
        return !this.message.isEmpty();
    }

    public String widgetText(int n) {
        return n == 2 ? this.message : "";
    }
}

