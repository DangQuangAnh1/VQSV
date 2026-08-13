/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

import java.util.Arrays;

public final class StoryRetryCheckpointState {
    public String checkpointId = "";
    public String battleDescriptorKey = "";
    public String tableauKey = "";
    public State state = State.NONE;
    public int sceneId = -1;
    public int roomIndex = -1;
    public int groupIndex = -1;
    public int retryPhase = -1;
    public int playerX;
    public int playerY;
    public int playerDirection;
    private int[] companionRoster = new int[0];

    public boolean active() {
        return this.state != State.NONE && this.state != State.COMMITTED;
    }

    public boolean matches(String string) {
        return string != null && string.equals(this.checkpointId) && this.active();
    }

    public void arm(String string, String string2, String string3, int n, int n2, int n3, int n4, int n5, int n6, int n7, int[] nArray) {
        this.checkpointId = StoryRetryCheckpointState.required(string, "checkpointId");
        this.battleDescriptorKey = StoryRetryCheckpointState.required(string2, "battleDescriptorKey");
        this.tableauKey = string3 == null ? "" : string3;
        this.sceneId = n;
        this.roomIndex = n2;
        this.groupIndex = n3;
        this.retryPhase = n4;
        this.playerX = n5;
        this.playerY = n6;
        this.playerDirection = n7;
        this.companionRoster = StoryRetryCheckpointState.copy(nArray);
        this.state = State.ARMED;
    }

    public void restore(String string, String string2, String string3, State state, int n, int n2, int n3, int n4, int n5, int n6, int n7, int[] nArray) {
        this.clear();
        if (state == null || state == State.NONE) {
            return;
        }
        this.checkpointId = string == null ? "" : string;
        this.battleDescriptorKey = string2 == null ? "" : string2;
        this.tableauKey = string3 == null ? "" : string3;
        this.state = state;
        this.sceneId = n;
        this.roomIndex = n2;
        this.groupIndex = n3;
        this.retryPhase = n4;
        this.playerX = n5;
        this.playerY = n6;
        this.playerDirection = n7;
        this.companionRoster = StoryRetryCheckpointState.copy(nArray);
    }

    public void beginBattle() {
        if (this.state == State.ARMED || this.state == State.SUSPENDED) {
            this.state = State.RESOLVING;
        }
    }

    public void recoverForPrompt() {
        if (this.state != State.NONE && this.state != State.COMMITTED) {
            this.state = State.ARMED;
        }
    }

    public void suspend() {
        if (this.active()) {
            this.state = State.SUSPENDED;
        }
    }

    public void commit() {
        if (this.state != State.NONE) {
            this.state = State.COMMITTED;
        }
    }

    public void clear() {
        this.checkpointId = "";
        this.battleDescriptorKey = "";
        this.tableauKey = "";
        this.state = State.NONE;
        this.sceneId = -1;
        this.roomIndex = -1;
        this.groupIndex = -1;
        this.retryPhase = -1;
        this.playerX = 0;
        this.playerY = 0;
        this.playerDirection = 0;
        this.companionRoster = new int[0];
    }

    public int[] companionRoster() {
        return StoryRetryCheckpointState.copy(this.companionRoster);
    }

    private static String required(String string, String string2) {
        if (string == null || string.isEmpty()) {
            throw new IllegalArgumentException(string2 + " is required");
        }
        return string;
    }

    private static int[] copy(int[] nArray) {
        return nArray == null ? new int[]{} : Arrays.copyOf(nArray, nArray.length);
    }

    public static enum State {
        NONE,
        ARMED,
        RESOLVING,
        SUSPENDED,
        COMMITTED;

    }
}

