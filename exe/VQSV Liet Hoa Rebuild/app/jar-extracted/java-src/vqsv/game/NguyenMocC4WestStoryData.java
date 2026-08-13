/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class NguyenMocC4WestStoryData {
    static final Line KATE_CHALLENGE = NguyenMocC4WestStoryData.line("Kate", "Khi\u00eau chi\u1ebfn \u00e0? M\u1ea5y lo\u1ea1i s\u1ee7ng v\u1eadt n\u00e0y ta ch\u01b0a t\u1eebng th\u1ea5y qua.", -1, 0);
    static final Line KATE_VICTORY = NguyenMocC4WestStoryData.line("Kate", "\u0110\u01b0\u1ee3c \u0111\u01b0\u1ee3c! S\u1ee7ng v\u1eadt c\u1ee7a ng\u01b0\u01a1i r\u1ea5t l\u1ee3i h\u1ea1i!", -1, 0);
    static final Line KATE_AMBIENT = NguyenMocC4WestStoryData.line("Kate", "Pho t\u01b0\u1ee3ng n\u00e0y k\u1ef3 th\u1ef1c c\u00f3 ngu\u1ed3n g\u1ed1c n\u00e0o \u0111\u00f3. C\u00f3 l\u1ebd l\u00e3o nh\u00e2n b\u00ean kia bi\u1ebft \u0111\u01b0\u1ee3c.", -1, 0);
    static final Line KAMA_AMBIENT = NguyenMocC4WestStoryData.line("Kama", "Pho t\u01b0\u1ee3ng t\u1ea1i t\u00f2a th\u00e0nh \u0111\u00f3 nghe n\u00f3i l\u00e0 h\u00ecnh t\u01b0\u1ee3ng t\u1eeb th\u1eddi xa x\u01b0a t\u01b0\u1ee3ng trung cho S\u1ee9 gi\u1ea3 th\u1ea7n linh. V\u1ecb th\u1ea7n c\u01b0\u1ee1i r\u1ed3ng gi\u00e1ng xu\u1ed1ng tr\u1ea7n gian, tr\u1ee3 gi\u00fap nh\u00e2n lo\u1ea1i chi\u1ebfn th\u1eafng \u00e1c ma. Sau chi\u1ebfn th\u1eafng, v\u1ecb th\u1ea7n truy\u1ec1n th\u1ee5 tri th\u1ee9c v\u1ec1 s\u1ee7ng v\u1eadt. Nh\u1eefng ki\u1ebfn th\u1ee9c n\u00e0y ng\u00e0y c\u00e0ng \u0111\u01b0\u1ee3c nghi\u00ean c\u1ee9u s\u00e2u r\u1ed9ng h\u01a1n.", -1, 0);
    static final Line CAPTURE_START = NguyenMocC4WestStoryData.line("Neil", "Ch\u00ednh l\u00e0 ng\u01b0\u01a1i.", 0, 0);
    static final Line CAPTURE_SUCCESS = NguyenMocC4WestStoryData.line("Neil", "L\u1ee3i h\u1ea1i th\u1eadt, chuy\u1ebfn \u0111i n\u00e0y qu\u1ea3 kh\u00f4ng t\u1ec7!", 0, 0);
    static final Line CAPTURE_RETRY = NguyenMocC4WestStoryData.line("Neil", "Hay l\u00e0 d\u00f9ng T\u1ea5t Trung C\u1ea7u t\u1edbi m\u1ed9t l\u1ea7n n\u1eefa.", 0, 0);
    static final String TASK18 = "\u0110\u1ebfn [\u0110\u00f4ng Th\u00e0nh M\u00e3 \u0110\u1ea7u] g\u1eb7p Yafei.";
    static final Line TONYS_CHALLENGE = NguyenMocC4WestStoryData.line("Tonys", "Ng\u01b0\u01a1i \u0111\u00e3 th\u1ea5y qua l\u0169 s\u1ee7ng v\u1eadt c\u1ee7a ta ch\u01b0a?", -1, 0);
    static final Line TONYS_VICTORY = NguyenMocC4WestStoryData.line("Tonys", "Ha ha ... S\u1ee7ng v\u1eadt c\u1ee7a ta \u0111\u1ec1u l\u00e0 lo\u1ea1i hi\u1ebfm \u0111\u1ea5y!", -1, 0);
    static final Line TONYS_AMBIENT = NguyenMocC4WestStoryData.line("Tonys", "Di\u1ec7p T\u00e1n Oa c\u1ee7a ta l\u00e0 s\u1ee7ng v\u1eadt hi\u1ebfm \u0111\u1ea5y!", -1, 0);
    static final Line STEPHEN_CHALLENGE = NguyenMocC4WestStoryData.line("Stephen", "Ti\u1ec3u t\u1eed, \u0111\u1ec3 ta cho ng\u01b0\u01a1i th\u1ea5y th\u1ebf n\u00e0o l\u00e0 s\u1ee9c m\u1ea1nh!", -1, 0);
    static final Line STEPHEN_VICTORY = NguyenMocC4WestStoryData.line("Stephen", "Tr\u01b0\u1eddng Giang s\u00f3ng t\u1ea7ng l\u1edbp l\u1edbp.", -1, 0);
    static final Line STEPHEN_AMBIENT = NguyenMocC4WestStoryData.line("Stephen", "Con ng\u01b0\u1eddi tr\u1ebb tu\u1ed5i, th\u1eadt t\u1ed1t b\u1ee5ng.", -1, 0);

    private NguyenMocC4WestStoryData() {
    }

    private static Line line(String string, String string2, int n, int n2) {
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

