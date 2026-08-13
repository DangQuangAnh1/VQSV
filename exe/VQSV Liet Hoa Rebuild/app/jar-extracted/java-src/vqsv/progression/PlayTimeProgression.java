/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

import java.util.concurrent.TimeUnit;

public final class PlayTimeProgression {
    private long accumulatedMillis;
    private long startedAtNanos = System.nanoTime();

    public long elapsedMillis() {
        long l = Math.max(0L, System.nanoTime() - this.startedAtNanos);
        return this.accumulatedMillis + TimeUnit.NANOSECONDS.toMillis(l);
    }

    public void restore(long l) {
        this.accumulatedMillis = Math.max(0L, l);
        this.startedAtNanos = System.nanoTime();
    }
}

