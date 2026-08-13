/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class PhoenixC3StoryData {
    static final Line[] WHARF_GUARD = new Line[]{PhoenixC3StoryData.line("Binh l\u00ednh H\u1eafc Long", "H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n l\u00e0 khu v\u1ef1c nghi\u00eam c\u1ea5m th\u0103m h\u1ecfi!", -1), PhoenixC3StoryData.line("Neil", "Th\u1ea5t l\u1ec5, ta c\u0169ng kh\u00f4ng c\u00f3 \u00fd \u0111\u00f3.", 0)};
    static final Line[] GYM_ABE = new Line[]{PhoenixC3StoryData.line("Th\u1ea7n \u0110i\u1ec7n Th\u1ee7 V\u1ec7", "Ch\u00fang ta l\u00e0 nh\u1eefng v\u1ecb th\u1ea7n canh gi\u1eef \u0111i\u1ec7n!", -1), PhoenixC3StoryData.line("Abe", "Ng\u01b0\u01a1i th\u1eadt kh\u00f4ng bi\u1ebft t\u00f4n ti, d\u00e1m khinh th\u01b0\u1eddng \u00e0 ...", -1)};
    static final Line[] GYM_GAELLE = new Line[]{PhoenixC3StoryData.line("Th\u1ea7n \u0110i\u1ec7n Th\u1ee7 V\u1ec7", "K\u1ebb n\u00e0o d\u00e1m x\u00f4ng v\u00e0o H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n!", -1), PhoenixC3StoryData.line("Gaelle", "Ng\u01b0\u01a1i s\u1ebd b\u1ecf m\u1ea1ng t\u1ea1i \u0111\u00f3 th\u00f4i, ha ha!", -1)};
    static final Line[] GYM_LEADER = new Line[]{PhoenixC3StoryData.line("H\u1eafc Long Qu\u00e1n Ch\u1ee7", "H\u1eeb, n\u1ebfu nh\u01b0 ng\u01b0\u01a1i th\u1ef1c s\u1ef1 \u0111\u00e1nh b\u1ea1i l\u1ef1c l\u01b0\u1ee3ng c\u1ee7a ta, th\u00ec kh\u00f4ng ch\u1ec9 c\u00f3 huy hi\u1ec7u cho ng\u01b0\u01a1i, H\u1eafc Long Th\u1ea7n \u0110i\u1ec7n c\u0169ng \u0111\u1ec3 ng\u01b0\u01a1i \u0111\u1ecbnh \u0111o\u1ea1t!", -1), PhoenixC3StoryData.line("H\u1eafc Long Qu\u00e1n Ch\u1ee7", "C\u1ea7m l\u1ea5y \u0111i!", -1)};
    static final String LOI_DIEN_DESCRIPTION = "L\u00f4i \u0110i\u1ec7n Ch\u01b0\u01a1ng: Mang theo t\u1ea5t c\u1ea3 s\u1ee7ng v\u1eadt c\u00f4ng k\u00edch c\u00f3 thu\u1ed9c t\u00ednh c\u01b0\u1eddng h\u00f3a.";
    static final Line[] TEMPLE_HANDOFF = new Line[]{PhoenixC3StoryData.line("Yafei", "H\u1eafc Tinh Th\u1ea1ch c\u00f9ng H\u1ecfa Tinh Th\u1ea1ch \u0111\u1ec1u l\u1ea5y \u0111\u01b0\u1ee3c r\u1ed3i tr\u1edf v\u1ec1 th\u00f4i.", 1), PhoenixC3StoryData.line("Neil", "Sophie!", -1), PhoenixC3StoryData.line("Yafei", "Neil, kh\u00f4ng c\u1ea7n theo \u0111\u00e2u, c\u1ee9 tin ta.", -1), PhoenixC3StoryData.line("Neil", "Kh\u00f4ng \u0111\u01b0\u1ee3c r\u1ed3i! N\u0103ng l\u01b0\u1ee3ng \u0111\u1ee7, Phi Kh\u00f4ng \u0110\u0129nh c\u00f3 th\u1ec3 bay l\u00ean, l\u1eadp t\u1ee9c \u0111u\u1ed5i t\u1edbi Ni\u00eam Th\u1ed5 Th\u00e0nh!", -1)};
    static final String TASK_32 = "\u0110u\u1ed5i t\u1edbi Ni\u00eam Th\u1ed5 Th\u00e0nh [C\u0103n c\u1ee9 Phi Kh\u00f4ng \u0110\u0129nh], ng\u0103n c\u1ea3n Phi Kh\u00f4ng \u0110\u0129nh c\u1ea5t c\u00e1nh.";
    static final Line TEMPLE_GATE = PhoenixC3StoryData.line("Neil", "C\u1ed5ng Thi\u00ean \u0110\u1ecba c\u00f2n ch\u01b0a m\u1edf.", 0);
    static final String AMBIENT_GUARD = "Ng\u01b0\u01a1i t\u1ef1 ti\u1ec7n x\u00f4ng v\u00e0o th\u1ea7n \u0111i\u1ec7n th\u1ebf l\u00e0 ph\u1ec9 b\u00e1ng th\u1ea7n th\u00e1nh!";

    private PhoenixC3StoryData() {
    }

    private static Line line(String string, String string2, int n) {
        return new Line(string, string2, n);
    }

    static final class Line {
        final String speaker;
        final String text;
        final int side;

        private Line(String string, String string2, int n) {
            this.speaker = string;
            this.text = string2;
            this.side = n;
        }
    }
}

