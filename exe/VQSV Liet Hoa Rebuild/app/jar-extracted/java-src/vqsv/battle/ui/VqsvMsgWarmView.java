/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

import vqsv.text.VqsvTextCodec;

public final class VqsvMsgWarmView {
    public static final VqsvMsgWarmView EMPTY = new VqsvMsgWarmView("", "");
    public static final int FRAME_WIDGET_ID = 8;
    public static final int MESSAGE_WIDGET_ID = 7;
    public static final int PROMPT_WIDGET_ID = 6;
    public static final int FRAME_SPRITE_CELL = 128;
    public final String message;
    public final String prompt;

    private VqsvMsgWarmView(String string, String string2) {
        this.message = VqsvTextCodec.decodeMojibake(string == null ? "" : string);
        this.prompt = VqsvTextCodec.decodeMojibake(string2 == null ? "" : string2);
    }

    public static VqsvMsgWarmView of(String string, String string2) {
        return new VqsvMsgWarmView(string, string2);
    }

    public boolean visible() {
        return !this.message.isEmpty() || !this.prompt.isEmpty();
    }

    public String widgetText(int n) {
        if (n == 7) {
            return this.message;
        }
        if (n == 6) {
            return this.prompt;
        }
        return "";
    }
}

