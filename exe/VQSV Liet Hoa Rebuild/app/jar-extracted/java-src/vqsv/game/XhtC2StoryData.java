/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class XhtC2StoryData {
    static final Line[] INITIAL_INTRO = new Line[]{XhtC2StoryData.d(2, "Neil", "Ha ha! Ha ha ha ha!", 0), XhtC2StoryData.d(3, "Chi\u1ebfn Th\u1ea7n \u0110\u00e0", "To gan! Ch\u00ednh l\u00e0 con ng\u01b0\u1eddi d\u00e1m ph\u00e1 s\u1ef1 y\u00ean t\u0129nh c\u1ee7a ta l\u1ea1i c\u00f2n c\u1ea5t ti\u1ebfng c\u01b0\u1eddi ng\u1ea1o m\u1ea1n khinh mi\u1ec7t!", -1), XhtC2StoryData.d(4, "Neil", "Kh\u00f4ng kh\u00f4ng, th\u1ef1c xin l\u1ed7i. Th\u1ef1c l\u00e0 v\u00ec lo\u00e0i ng\u01b0\u1eddi ch\u00fang t\u00f4i ch\u01b0a t\u1eebng \u0111\u01b0\u1ee3c di\u1ec7n ki\u1ebfn ng\u00e0i. Tr\u01b0\u1edbc gi\u1edd v\u1eabn th\u1eafc m\u1eafc kh\u00f4ng r\u00f5 ng\u00e0i l\u00e0 ng\u1ef1a hay l\u1ea1c \u0111\u00e0, nh\u01b0ng gi\u1edd t\u00f4i \u0111\u00e3 r\u00f5 r\u1ed3i. T\u00f4i c\u00f3 th\u1ec3 tr\u1edf v\u1ec1 \u0111\u1ec3 n\u00f3i v\u1edbi m\u1ecdi ng\u01b0\u1eddi k\u1ebft th\u00fac cu\u1ed9c tranh lu\u1eadn \u0111\u00f3", 0), XhtC2StoryData.d(5, "Chi\u1ebfn Th\u1ea7n \u0110\u00e0", "H\u1eebm, mau ch\u1ecbu ch\u1ebft \u0111i!", -1)};
    static final Line[] SUCCESS = new Line[]{XhtC2StoryData.d(10, "Chi\u1ebfn Th\u1ea7n \u0110\u00e0", "Ta l\u1edbn l\u00ean gi\u1ed1ng l\u1ea1c \u0111\u00e0, nh\u01b0ng k\u1ef3 th\u1ef1c ta l\u00e0 gi\u1ed1ng ng\u1ef1a!", -1), XhtC2StoryData.d(11, "Neil", "Oh, ra v\u1eady. Xin ng\u00e0i gi\u00fap ta truy\u1ec1n quay l\u1ea1i Thi\u00ean \u0110\u1ecba chi s\u01a1.", 0), XhtC2StoryData.d(12, "Chi\u1ebfn Th\u1ea7n \u0110\u00e0", "\u0110i\u1ec1u \u0111\u00f3 kh\u00f4ng kh\u00f3. Nh\u01b0ng...C\u00e1c ng\u01b0\u01a1i k\u1ebf ti\u1ebfp mu\u1ed1n \u0111i \u0111\u00e1nh H\u00e0 Gi\u1ea3i sao? C\u00f3 th\u1ec3 cho ta tham gia \u0111\u01b0\u1ee3c kh\u00f4ng? M\u1ea5y ng\u00e0n n\u0103m nay ta v\u1ed1n gai m\u1eaft h\u1eafn r\u1ed3i.", -1)};
    static final Line RETRY_INTRO = XhtC2StoryData.d(2, "Neil", "Hay l\u00e0 th\u1eed d\u00f9ng T\u1ea5t Trung C\u1ea7u l\u1ea7n n\u1eefa xem sao.", 0);
    static final Line RETRY_CAPTURE = XhtC2StoryData.d(7, "Neil", "Cu\u1ed1i c\u00f9ng \u0111\u00e3 ho\u00e0n th\u00e0nh \u0111\u01b0\u1ee3c \u0111i\u1ec1u t\u00e2m ni\u1ec7m n\u00e0y.", 0);
    static final Line RETRY_MISS = XhtC2StoryData.d(11, "Neil", "Th\u1ea5t chi giao... c\u00f3 l\u1ebd l\u1ea7n sau th\u1eed d\u00f9ng T\u1ea5t Trung C\u1ea7u v\u1eady", 0);
    static final Line SCENERY_NOTICE = XhtC2StoryData.d(1, "Neil", "Nh\u1eefng kh\u1ed1i h\u00ecnh khi\u1ebfn cho m\u1eb7t \u0111\u1ea5t v\u1edbi \u0111\u00e1 tr\u1eafng t\u1ea1o th\u00e0nh h\u00ecnh h\u00e0i nh\u1eefng lo\u00e0i s\u1ee7ng v\u1eadt? Th\u1eed ph\u00e1 v\u1ee1 n\u00f3 xem c\u00f3 g\u00ec?", -1);
    static final String TASK44 = "Ni\u00eam Th\u1ed5 Th\u00e0nh, tinh qu\u1eb7ng m\u1ecf, th\u1ee9c t\u1ec9nh T\u01b0\u1edbng Qu\u00e2n Gi\u1ea3i.";

    private XhtC2StoryData() {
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

