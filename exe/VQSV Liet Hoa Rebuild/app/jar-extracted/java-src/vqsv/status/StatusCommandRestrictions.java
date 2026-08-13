/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import vqsv.status.StatusState;

public final class StatusCommandRestrictions {
    private StatusCommandRestrictions() {
    }

    public static boolean blocked(StatusState statusState, Command command) {
        if (statusState == null || command == null) {
            return false;
        }
        return statusState.has(1, 2) || statusState.has(2, 4);
    }

    public static enum Command {
        SWITCH_PET,
        RUN,
        USE_ITEM;

    }
}

