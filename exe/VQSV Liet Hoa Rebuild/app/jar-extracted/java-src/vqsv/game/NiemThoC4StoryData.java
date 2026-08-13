/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

final class NiemThoC4StoryData {
    static final Line KEWPIE_CHALLENGE = NiemThoC4StoryData.d("Kewpie", "Th\u00fa c\u01b0ng c\u1ee7a ta th\u1eadt \u0111\u00e1ng y\u00eau qu\u00e1!", -1);
    static final Line EAST_WARNING = NiemThoC4StoryData.d("Neil", "Ch\u1ed1n Th\u1ea7n Th\u00fa kh\u00f4ng ph\u1ea3i n\u01a1ing\u01b0\u1eddi th\u01b0\u1eddng c\u00f3 th\u1ec3 ti\u1ebfp c\u1eadn.", 0);
    static final Line NORTH_WARNING = NiemThoC4StoryData.d("Neil", "Vi\u1ec7c \u1edf Ni\u00eam Th\u1ed5 Th\u00e0nh coi nh\u01b0 \u0111\u00e3 xong.", 0);
    static final Line HAGEN_CHALLENGE = NiemThoC4StoryData.d("Hagen", "Kh\u00f4ng ai c\u00f3 th\u1ec3 ph\u00e1 k\u1ef7 l\u1ee5c b\u1ea5t b\u1ea1i c\u1ea3 ta!", -1);
    static final Line PEI_JI_CHALLENGE = NiemThoC4StoryData.d("Pei Ji", "Mau qu\u1ef3 xu\u1ed1ng!", -1);
    static final Line[] MU_TASK10 = new Line[]{NiemThoC4StoryData.d("Neil", "Xin h\u1ecfi..?.", 0), NiemThoC4StoryData.d("Mu", "C\u00e1m \u01a1n! Ti\u1ec3u t\u1eed, ng\u01b0\u01a1i bi\u1ebft c\u00e1i g\u1ecdi l\u00e0 h\u1ea1nh ph\u00fac ch\u1ee9?", -1), NiemThoC4StoryData.d("Mu", "H\u1ea1nh ph\u00fac l\u1edbn nh\u1ea5t ch\u00ednh l\u00e0 gi\u1eefa l\u00fac \u0111\u00f3i c\u00f3 m\u1ed9t b\u1eefa \u0103n no v\u1edbi c\u00f4 g\u00e1i m\u00e0 m\u00ecnh y\u00eau qu\u00fd!", -1), NiemThoC4StoryData.d("Neil", "... ng\u01b0\u01a1i t\u1eeb t\u1eeb \u0103n.", -1), NiemThoC4StoryData.d("Mu", ",, \u0111\u00f3 l\u00e0 c\u00e1i g\u00ec?!", -1), NiemThoC4StoryData.d("Neil", "\u0110\u1eebng nh\u00fac nh\u00edch, ta t\u1edbi \u0111\u00e2y!", -1), NiemThoC4StoryData.d("Neil", "Ng\u01b0\u01a1i kh\u00f4ng sao ch\u1edb?", -1), NiemThoC4StoryData.d("Mu", "H\u1eebm, m\u1ed9t ng\u1ee5m c\u0169ng kh\u00f4ng c\u00f2n m\u00e0 \u0103n ...", -1), NiemThoC4StoryData.d("Neil", "H\u1ea1nh ph\u00fac l\u1edbn nh\u1ea5t ch\u00ednh l\u00e0 c\u00f2n s\u1ed1ng s\u00f3t.", 0), NiemThoC4StoryData.d("Mu", "\u0110\u00fang v\u1eady \u0111\u00f3", -1)};
    static final Line LOST_CUTE_BOX = NiemThoC4StoryData.t("M\u1ea5t: Chi\u1ebfc h\u1ed9p \u0111\u00e1ng y\u00eau");

    private NiemThoC4StoryData() {
    }

    private static Line d(String string, String string2, int n) {
        return new Line(string, string2, n, false);
    }

    private static Line t(String string) {
        return new Line("", string, 0, true);
    }

    static final class Line {
        final String speaker;
        final String text;
        final int side;
        final boolean taskTip;

        Line(String string, String string2, int n, boolean bl) {
            this.speaker = string;
            this.text = string2;
            this.side = n;
            this.taskTip = bl;
        }
    }
}

