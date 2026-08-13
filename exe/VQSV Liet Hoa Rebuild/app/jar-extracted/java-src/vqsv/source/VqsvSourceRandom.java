/*
 * Decompiled with CFR 0.152.
 */
package vqsv.source;

import java.util.List;
import java.util.Random;

public final class VqsvSourceRandom {
    private Random random;
    private boolean initialized;
    private Long injectedSeed;

    private VqsvSourceRandom() {
    }

    public static VqsvSourceRandom lazySourceSeeded() {
        return new VqsvSourceRandom();
    }

    public static VqsvSourceRandom seeded(long l) {
        VqsvSourceRandom vqsvSourceRandom = new VqsvSourceRandom();
        vqsvSourceRandom.setSeed(l);
        return vqsvSourceRandom;
    }

    public void setSeed(long l) {
        this.injectedSeed = l;
        this.random = new Random(l);
        this.initialized = true;
    }

    public void clearInjectedSeed() {
        this.injectedSeed = null;
        this.random = null;
        this.initialized = false;
    }

    public int a(String string, int n, List<String> list) {
        int n2 = this.nextRaw(string, list);
        int n3 = (n2 >>> 1) % n;
        this.log(list, string, "ae.a(int)", "bound=" + n, n2, n3);
        return n3;
    }

    public int nextIntBounded(String string, int n, List<String> list) {
        this.ensureInitialized(string, list);
        int n2 = this.random.nextInt(n);
        if (list != null) {
            list.add("RNG TRACE " + string + " helper=ae.a(int) bound=" + n + " return=" + n2 + " seed=" + String.valueOf(this.injectedSeed == null ? "runtime" : this.injectedSeed));
        }
        return n2;
    }

    public int a(String string, List<String> list) {
        int n = this.nextRaw(string, list);
        int n2 = -2 + (n >>> 1) % 4;
        this.log(list, string, "ae.a()", "range=-2..1", n, n2);
        return n2;
    }

    public int b(String string, int n, int n2, List<String> list) {
        int n3 = this.nextRaw(string, list);
        int n4 = (n3 >>> 1) % (n2 - n + 1) + n;
        this.log(list, string, "ae.b(int,int)", "range=" + n + ".." + n2, n3, n4);
        return n4;
    }

    private int nextRaw(String string, List<String> list) {
        this.ensureInitialized(string, list);
        return this.random.nextInt();
    }

    private void ensureInitialized(String string, List<String> list) {
        if (this.initialized) {
            return;
        }
        long l = System.currentTimeMillis();
        this.random = new Random(l);
        this.initialized = true;
        this.logSeed(list, string, l, false);
    }

    private void logSeed(List<String> list, String string, long l, boolean bl) {
        if (list != null) {
            list.add("RNG TRACE " + string + " seed=" + l + " source=" + (bl ? "injected" : "System.currentTimeMillis"));
        }
    }

    private void log(List<String> list, String string, String string2, String string3, int n, int n2) {
        if (list != null) {
            list.add("RNG TRACE " + string + " helper=" + string2 + " " + string3 + " raw=" + n + " return=" + n2 + " seed=" + String.valueOf(this.injectedSeed == null ? "runtime" : this.injectedSeed));
        }
    }
}

