/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class HacThachC1StoryData {
    static final Line MOUNTAIN_WARNING = HacThachC1StoryData.d("Neil", "\u0110\u1ebfn ch\u1ee7 th\u00e0nh.", 0);
    static final Line[] ARRIVAL = new Line[]{HacThachC1StoryData.d("Yafei", "Ta \u0111i tr\u01b0\u1edbc g\u1eb7p ph\u1ee5 th\u00e2n, ng\u01b0\u01a1i c\u00f3 th\u1ec3 d\u1ea1o ch\u01a1i trong th\u00e0nh r\u1ed3i \u0111\u1ebfn Cung \u0111i\u1ec7n H\u1eafc Long t\u00ecm ta ", 1), HacThachC1StoryData.d("Neil", "T\u1ed1t.", -1), HacThachC1StoryData.d("Neil", "(nghe n\u00f3i H\u1eafc Th\u1ea1ch \u0110\u1ea1o Qu\u00e1n c\u00f3 th\u1ec3 d\u00f9ng Chi\u1ebfu S\u00e1ng Ch\u01b0\u01a1ng, kh\u00f4ng b\u1eb1ng nh\u00e2n c\u01a1 h\u1ed9i n\u00e0y n\u1eafm b\u1eaft. Khu s\u01a1n \u0111\u1ed9ng t\u1ed1i t\u0103m kia m\u00ecnh c\u0169ng kh\u00f4ng mu\u1ed1n tr\u1ea3i qua l\u1ea7n n\u1eefa.)", 0)};
    static final String TASK25 = "\u0110\u1ebfn [H\u01b0\u1edbng T\u00e2y H\u1eafc Th\u1ea1ch \u0110\u1ea1o Qu\u00e1n].";

    private HacThachC1StoryData() {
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

