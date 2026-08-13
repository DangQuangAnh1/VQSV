/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class VqsvEventState {
    private final List<String> trace = new ArrayList<String>();
    private final Map<String, Byte> states = new HashMap<String, Byte>();

    public List<String> trace() {
        return this.trace;
    }

    public int sourceEventState(int n, int n2, int n3) {
        return this.states.getOrDefault(VqsvEventState.key(n, n2, n3), (byte)0).byteValue();
    }

    public boolean sourceEventStateComplete(int n, int n2, int n3) {
        return this.sourceEventState(n, n2, n3) == 3;
    }

    public boolean sourceEventStateInactive(int n, int n2, int n3) {
        int n4 = this.sourceEventState(n, n2, n3);
        return n4 == 3 || n4 == 4;
    }

    public boolean sourceEventStateDispatchable(int n, int n2, int n3) {
        int n4 = this.sourceEventState(n, n2, n3);
        return n4 == 0 || n4 == 4;
    }

    public boolean op15CheckEventState(int n, int n2, int n3) {
        int n4 = this.sourceEventState(n, n2, n3);
        return n4 == 3 || n4 == 4;
    }

    public boolean op86CheckEventState(int n, int n2, int n3) {
        return this.sourceEventStateComplete(n, n2, n3);
    }

    public Map<String, Byte> snapshotStates() {
        return new HashMap<String, Byte>(this.states);
    }

    public void restoreStates(Map<String, Byte> map) {
        this.states.clear();
        if (map != null) {
            this.states.putAll(map);
        }
        this.trace.add("PORTED/PARTIAL save restore event states=" + this.states.size());
    }

    public void op23MarkEventComplete(int n, int n2, int n3) {
        this.setSourceEventState(n, n2, n3, 3, "op23");
    }

    public void op14CompleteEvent(int n, int n2, int n3) {
        this.setSourceEventState(n, n2, n3, 3, "op14");
    }

    public void op42RepeatEvent(int n, int n2, int n3) {
        this.setSourceEventState(n, n2, n3, 4, "op42");
    }

    public void op77RetireEvent(int n, int n2, int n3) {
        this.setSourceEventState(n, n2, n3, 4, "op77");
    }

    private void setSourceEventState(int n, int n2, int n3, int n4, String string) {
        this.states.put(VqsvEventState.key(n, n2, n3), (byte)n4);
        this.trace.add("PORTED sourceEventState [" + n + "," + n2 + "," + n3 + "]=" + n4 + " via " + string);
    }

    private static String key(int n, int n2, int n3) {
        return n + ":" + n2 + ":" + n3;
    }
}

