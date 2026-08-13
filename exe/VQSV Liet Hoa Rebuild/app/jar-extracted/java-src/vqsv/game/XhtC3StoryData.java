/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class XhtC3StoryData {
    static final String ICE_NOTICE = "\u0110\u00e2y l\u00e0 m\u1ed9t s\u00e2n tr\u01b0\u1ee3t, mu\u1ed1n ph\u00e1t huy c\u1ea7n ph\u1ea3i bi\u1ebft v\u1eadn d\u1ee5ng s\u1ef1 kh\u00e9o l\u00e9o v\u1ed1n c\u00f3!";
    static final Line GUARDIAN_INTRO = XhtC3StoryData.d(1, "T\u01b0\u01a1ng Qu\u00e2n Gi\u1ea3i", "Xem ra ta l\u00e0 tr\u1ea1m ki\u1ec3m so\u00e1t cu\u1ed1i c\u00f9ng. Ta s\u1ebd kh\u00f4ng \u0111\u1ec3 cho ng\u01b0\u01a1i l\u00e0m \u1ea3nh h\u01b0\u1edfng \u0111\u1ebfn \u0111\u1ea1i nghi\u1ec7p c\u1ee7a H\u1eafc Long \u0111\u1ea1i nh\u00e2n.", -1);
    static final Line[] CAPTURE_SUCCESS = new Line[]{XhtC3StoryData.d(6, "Neil", "Chuy\u1ec7n v\u1edbi H\u1eafc Long Th\u1ea7n c\u0169ng kh\u00f4ng th\u00e0nh v\u1ea5n \u0111\u1ec1. Hu\u1ed1ng chi gi\u1edd H\u1eafc Long th\u1ea7n th\u00fa \u0111\u1ec1u h\u1eebng h\u1ef1c l\u1eeda ch\u00e1y.", -1), XhtC3StoryData.d(7, "T\u01b0\u01a1ng Qu\u00e2n Gi\u1ea3i", "Ta \u0111\u00e3 thua, ng\u01b0\u01a1i c\u00f3 th\u1ec3 \u0111\u01b0\u1ee3c ph\u00e9p l\u00e0m m\u1ed9t chuy\u1ec7n. Th\u00f4i mau \u0111i \u0111\u1ebfn Thi\u00ean Gi\u1edbi.", -1)};
    static final Line[] NON_CAPTURE_SUCCESS = new Line[]{XhtC3StoryData.d(13, "Neil", "Chuy\u1ec7n v\u1edbi H\u1eafc Long Th\u1ea7n c\u0169ng kh\u00f4ng th\u00e0nh v\u1ea5n \u0111\u1ec1. Hu\u1ed1ng chi gi\u1edd H\u1eafc Long th\u1ea7n th\u00fa \u0111\u1ec1u h\u1eebng h\u1ef1c l\u1eeda ch\u00e1y.", 0), XhtC3StoryData.d(14, "T\u01b0\u01a1ng Qu\u00e2n Gi\u1ea3i", "Ta \u0111\u00e3 thua, ng\u01b0\u01a1i c\u00f3 th\u1ec3 \u0111\u01b0\u1ee3c ph\u00e9p l\u00e0m m\u1ed9t chuy\u1ec7n. Th\u00f4i mau \u0111i \u0111\u1ebfn Thi\u00ean Gi\u1edbi.", -1)};
    static final Line RETRY_INTRO = XhtC3StoryData.d(2, "Neil", "Hay l\u00e0.., th\u00f4i c\u1ea7u th\u1eed m\u1ed9t l\u1ea7n.", 0);
    static final Line RETRY_CAPTURE = XhtC3StoryData.d(7, "Neil", "Cu\u1ed1i c\u00f9ng \u0111\u00e3 ho\u00e0n th\u00e0nh \u0111i\u1ec1u t\u00e2m ni\u1ec7m", 0);
    static final Line RETRY_MISS = XhtC3StoryData.d(11, "Neil", "L\u1ea7n sau d\u00f9ng T\u1ea5t Trung C\u1ea7u th\u1eed xem.", 0);
    static final String TASK45 = "Tr\u1edf l\u1ea1i Thi\u00ean Gi\u1edbi t\u00ecm Tomas \u0111\u1ec3 t\u00ecm c\u00e1ch quay l\u1ea1i Thi\u00ean \u0110\u1ecba chi s\u01a1.";

    private XhtC3StoryData() {
    }

    private static Line d(int n, String string, String string2, int n2) {
        return new Line(n, string, string2, n2);
    }

    static final class Line {
        final int record;
        final String speaker;
        final String text;
        final int side;

        Line(int n, String string, String string2, int n2) {
            this.record = n;
            this.speaker = string;
            this.text = string2;
            this.side = n2;
        }
    }
}

