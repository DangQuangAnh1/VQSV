/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class WorldRealtimeClock {
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy").withZone(ZoneId.systemDefault());

    private WorldRealtimeClock() {
    }

    public static long nowMillis() {
        return System.currentTimeMillis();
    }

    public static String displayTime(long l) {
        return DISPLAY_FORMAT.format(Instant.ofEpochMilli(Math.max(0L, l)));
    }

    public static String displayRemaining(long l) {
        long l2 = Math.max(0L, (l + 999L) / 1000L);
        long l3 = l2 / 3600L;
        long l4 = l2 % 3600L / 60L;
        long l5 = l2 % 60L;
        return String.format("%02d:%02d:%02d", l3, l4, l5);
    }
}

