/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class BlcC2StoryData {
    static final String AILIE_AMBIENT = "Thi\u00ean Gi\u1edbi kh\u00f4ng c\u1ea7n ph\u1ea3i thay \u0111\u1ed5i.";
    static final String RACHEL_AMBIENT = "Cu\u1ed9c s\u1ed1ng c\u1ee7a nh\u00e2n lo\u1ea1i v\u1ed1n ng\u1eafn ng\u1ee7i nh\u01b0ng ng\u01b0\u1ee3c l\u1ea1i Thi\u00ean nh\u00e2n l\u1ea1i c\u00f3 th\u1ec3 s\u1ed1ng l\u00e2u h\u00e0ng tr\u0103m n\u0103m.";
    static final String ROUTE_TITLE = "Th\u00f4i T\u01b0\u01a1ng T\u1eed Di\u1ec5n K\u1ef3.";
    static final String LASER_HELP = "D\u00f9ng tia laser c\u00f3 th\u1ec3 th\u00f4ng qua. N\u1ebfu b\u1ea1n v\u00f4 t\u00ecnh \u0111\u1ea9y sai, c\u00f3 th\u1ec3 nh\u1ea5n v\u00e0o n\u00fat m\u00e0u tr\u1eafng \u0111\u1ec3 ph\u1ee5c h\u1ed3i.";
    static final String FREE_MOVEMENT = "Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.";
    static final String TASK36 = "Tr\u1edf l\u1ea1i [V\u0129nh H\u1eb1ng \u0110\u00edch Kinh Phi\u00ean] Th\u00e1nh \u0110i\u1ec7n t\u00ecm Tomas.";
    static final String TASK37 = "\u0110\u1ebfn [Kh\u00f4ng Gian Minh T\u01b0\u1edfng] th\u1ee9c t\u1ec9nh Minh V\u01b0\u01a1ng Long.";
    static final Line AILIE_CHALLENGE = BlcC2StoryData.d("Ailie", "Ng\u01b0\u01a1i l\u00e0 ai? Ta \u0111ang r\u1ea5t ch\u00e1n gh\u00e9t nh\u00e2n lo\u1ea1i \u0111\u00e2y.", -1, 0);
    static final Line[] GUARDIAN_INTRO = new Line[]{BlcC2StoryData.d("L\u00f4i K\u1ef3 L\u00e2n", "M\u1ed9t con ng\u01b0\u1eddi mang theo H\u1eafc Long th\u00fa t\u00ecm ta, c\u00f3 chuy\u1ec7n g\u00ec?", -1, 0), BlcC2StoryData.d("Neil", "Ch\u00fang t\u00f4i \u0111\u00e3 \u0111\u01b0\u1ee3c th\u1ea7n quan Thi\u00ean Gi\u1edbi cho ph\u00e9p, xin ng\u00e0i gi\u00fap ch\u00fang t\u00f4i m\u1edf ra con \u0111\u01b0\u1eddng Thi\u00ean \u0110\u1ecba truy\u1ec1n t\u1ed1ng.", 0, 0), BlcC2StoryData.d("L\u00f4i K\u1ef3 L\u00e2n", "Thi\u00ean \u0110\u1ecba c\u00e1ch xa nhau ngh\u00ecn v\u1ea1n d\u1eb7m, m\u1ed7i tr\u0103m n\u0103m ch\u1ec9 g\u1eb7p nhau m\u1ed9t l\u1ea7n, cho n\u00ean \u0111\u00e2u c\u00f3 d\u1ec5 d\u00e0ng g\u00ec g\u1eb7p \u0111\u01b0\u1ee3c. \u0110\u00e1nh b\u1ea1i ta r\u1ed3i h\u00e3y n\u00f3i.", -1, 0)};
    static final Line GUARDIAN_SUCCESS = BlcC2StoryData.d("Neil", "H\u00f4 ... \u0111\u00e1nh cho ta ch\u1ebft \u0111i s\u1ed1ng l\u1ea1i, cu\u1ed1i c\u00f9ng c\u0169ng ho\u00e0n th\u00e0nh.", 0, 0);
    static final Line RETRY_OPEN = BlcC2StoryData.d("Neil", "Hay l\u00e0 th\u1eed d\u00f9ng T\u1ea5t Trung C\u1ea7u m\u1ed9t l\u1ea7n n\u1eefa.", 0, 0);
    static final Line RETRY_CAPTURED = BlcC2StoryData.d("Neil", "Cu\u1ed1i c\u00f9ng c\u0169ng ho\u00e0n th\u00e0nh \u0111i\u1ec1u t\u00e2m ni\u1ec7m n\u00e0y", 0, 0);
    static final Line RETRY_MISSED = BlcC2StoryData.d("Neil", "C\u00f3 l\u1ebd l\u1ea7n sau d\u00f9ng th\u1eed T\u1ea5t Trung C\u1ea7u xem sao.", 0, 0);
    static final Line WINGS = BlcC2StoryData.d("Tomas", "V\u1eady l\u00e0 \u0111\u00e3 ho\u00e0n th\u00e0nh. C\u00e1i n\u00e0y cho c\u1eadu, n\u00f3 s\u1ebd gi\u00fap c\u1eadu bay l\u01b0\u1ee3n nh\u01b0 chim.", -1, 0);

    private BlcC2StoryData() {
    }

    private static Line d(String string, String string2, int n, int n2) {
        return new Line(string, string2, n, n2);
    }

    static final class Line {
        final String speaker;
        final String text;
        final int side;
        final int portrait;

        private Line(String string, String string2, int n, int n2) {
            this.speaker = string;
            this.text = string2;
            this.side = n;
            this.portrait = n2;
        }
    }
}

