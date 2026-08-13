/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class XhtC4StoryData {
    static final Line[] TOMAS_RETURN = new Line[]{XhtC4StoryData.d("Neil", "Ta \u0111\u00e3 tr\u1edf v\u1ec1 ...", -1), XhtC4StoryData.d("Tomas", "\u0110\u01b0\u1ee3c r\u1ed3i, ta s\u1ebd thu tr\u1eadn \u0111\u1ed3 l\u1ea1i.", -1), XhtC4StoryData.d("Neil", "C\u1ea3m t\u1ea1 ng\u00e0i", -1)};
    static final String TOMAS_GAZE = "Th\u1ea7n quan v\u1eabn gi\u1eef \u00e1nh m\u1eb7t \u0111\u1eb9p nh\u00ecn xu\u1ed1ng \u0110\u1ecba Gi\u1edbi, \u0111\u00f4i m\u1eaft ph\u1ea3n chi\u1ebfu m\u00e0u s\u1eafc xanh lam c\u1ee7a b\u1ea7u tr\u1eddi chi\u1ebfu xu\u1ed1ng nh\u00e2n gian.";
    static final Line[] TOMAS_DEPARTURE = new Line[]{XhtC4StoryData.d("Tomas", "Ch\u00fang ta \u0111i th\u00f4i.", -1), XhtC4StoryData.d("Neil", "\u00c1nh m\u1eaft c\u1ee7a ng\u01b0\u01a1i ...", -1)};
    static final String TOMAS_SMILE = "Th\u1ea7n quan \u00f4n h\u00f2a m\u1ec9m c\u01b0\u1eddi.";
    static final Line TOMAS_PATH = XhtC4StoryData.d("Tomas", "Kh\u00f4ng sao. Ta \u1edf trong n\u00e0y \u0111\u00e3 qu\u00e1 l\u00e2u, tuy kh\u00f4ng nh\u00ecn th\u1ea5y nh\u01b0ng \u0111\u01b0\u1eddng \u0111i n\u01b0\u1edbc b\u01b0\u1edbc ta v\u1eabn nh\u1edb r\u1ea5t r\u00f5.", -1);
    static final String TASK46 = "T\u1ea1i [V\u0129nh H\u1eb1ng \u0110\u00edch Kinh Phi\u00ean] m\u1eddi Tomas ti\u1ebfn h\u00e0nh nghi th\u1ee9c th\u1eddi gian truy\u1ec1n t\u1ed1ng.";
    static final Line[] TRANSMISSION_OPEN = new Line[]{XhtC4StoryData.d("Tomas", "Chu\u1ea9n b\u1ecb xong ch\u01b0a?", -1), XhtC4StoryData.d("Neil", "\u0110\u00e3 xong!", 0), XhtC4StoryData.d("Tomas", "\u0110\u01b0\u1ee3c, b\u1eaft \u0111\u1ea7u nghi th\u1ee9c.", -1)};
    static final Line PHOENIX_GATE = XhtC4StoryData.d("H\u1ecfa Ph\u01b0\u1ee3ng Ho\u00e0ng", "Tr\u1eddi v\u00e0 \u0111\u1ea5t v\u1ed7n d\u0129 chia kh\u00f4ng gian th\u00e0nh hai c\u1ef1c. Kh\u00f4ng gian th\u00e1nh th\u00fa t\u1ee5 h\u1ed9i m\u1edf c\u00e1nh c\u1eeda Th\u1eddi Gian Thi\u00ean Kh\u1ea3i Chi M\u00f4n. L\u1ebd n\u00e0o ph\u1ea3i v\u1ec1 Thi\u00ean \u0110\u1ecba Chi S\u01a1 sao?", -1);
    static final Line ARRIVAL = XhtC4StoryData.d("Tomas", "Thi\u00ean \u0110\u1ecba v\u1ea1n v\u1eadt t\u1eeb l\u00fac h\u00ecnh th\u00e0nh \u0111\u00e3 mang h\u00ecnh th\u00e1i t\u01b0\u01a1i \u0111\u1eb9p th\u1ebf n\u00e0y.", -1);
    static final String TASK47 = "\u0110\u1ebfn [Nguy\u00ean Th\u1ee7y \u0110\u00edch Ng\u1ef1 Toa] t\u00ecm \u0111\u01b0\u1ee3c Sophie v\u00e0 Silia.";
    static final String FREE_MOVEMENT = "Hi\u1ec7n t\u1ea1i c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.";

    private XhtC4StoryData() {
    }

    private static Line d(String string, String string2, int n) {
        return new Line(string, string2, n);
    }

    static final class Line {
        final String speaker;
        final String text;
        final int side;

        Line(String string, String string2, int n) {
            this.speaker = string;
            this.text = string2;
            this.side = n;
        }
    }
}

