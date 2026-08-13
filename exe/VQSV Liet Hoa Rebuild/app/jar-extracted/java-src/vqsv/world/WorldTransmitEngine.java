/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public final class WorldTransmitEngine {
    private static final int[][] TARGETS = new int[][]{{1, 0, 196, 208, 0}, {2, 1, 196, 208, 0}, {3, 3, 196, 208, 0}, {4, 5, 320, 352, 0}, {5, 3, 320, 196, 0}, {7, 2, 288, 112, 0}, {8, 0, 160, 144, 0}};

    public int destinationCount() {
        return TARGETS.length;
    }

    public TransmitRequest request(int n) {
        int n2 = Math.max(0, Math.min(n, TARGETS.length - 1));
        int[] nArray = TARGETS[n2];
        return new TransmitRequest(n2, nArray[0], nArray[1], nArray[2], nArray[3], nArray[4], -1);
    }

    public static final class TransmitRequest {
        public final int destinationIndex;
        public final int sceneId;
        public final int roomIndex;
        public final int x;
        public final int y;
        public final int worldG;
        public final int worldT;

        private TransmitRequest(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
            this.destinationIndex = n;
            this.sceneId = n2;
            this.roomIndex = n3;
            this.x = n4;
            this.y = n5;
            this.worldG = n6;
            this.worldT = n7;
        }
    }
}

