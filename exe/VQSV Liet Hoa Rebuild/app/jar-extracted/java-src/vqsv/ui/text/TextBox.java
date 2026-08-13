/*
 * Decompiled with CFR 0.152.
 */
package vqsv.ui.text;

import java.util.ArrayList;
import java.util.List;
import vqsv.render.SpriteAnimator;
import vqsv.ui.layout.VqsvUiLayout;
import vqsv.ui.text.TaggedText;
import vqsv.ui.text.UiFont;

public final class TextBox {
    static final int W = 240;
    static final int H = 320;
    static final int SOURCE_NONE = 0;
    static final int SOURCE_OPENBOX = 1;
    static final int SOURCE_TASKTIP = 2;
    public static final int SOURCE_MSGWARM = 3;
    static final int OPENBOX_FRAME_X = 45;
    static final int OPENBOX_FRAME_Y = 147;
    static final int OPENBOX_FRAME_W = 150;
    static final int OPENBOX_FRAME_H_SOURCE = -1;
    static final int OPENBOX_FRAME_ALIGN = 4;
    static final int OPENBOX_TEXT_X = 47;
    static final int OPENBOX_TEXT_Y = 154;
    static final int OPENBOX_TEXT_W = 146;
    static final int OPENBOX_TEXT_H = 26;
    static final int OPENBOX_TEXT_ALIGN = 4;
    static final int OPENBOX_TEXT_COLOR = 1862801;
    static final int TASKTIP_FRAME_X = 14;
    static final int TASKTIP_FRAME_Y = 147;
    static final int TASKTIP_FRAME_W = 212;
    static final int TASKTIP_FRAME_H_SOURCE = -1;
    static final int TASKTIP_FRAME_ALIGN = 0;
    static final int TASKTIP_TEXT_X = 16;
    static final int TASKTIP_TEXT_Y = 154;
    static final int TASKTIP_TEXT_W = 208;
    static final int TASKTIP_TEXT_H = 26;
    static final int TASKTIP_TEXT_ALIGN = 4;
    static final int TASKTIP_TEXT_COLOR = 1862801;
    static final int MSGWARM_FRAME_X = 76;
    static final int MSGWARM_FRAME_Y = 106;
    static final int MSGWARM_FRAME_W = 89;
    static final int MSGWARM_FRAME_H = 79;
    static final int MSGWARM_TEXT_X = 85;
    static final int MSGWARM_TEXT_Y = 119;
    static final int MSGWARM_TEXT_W = 70;
    static final int MSGWARM_PROMPT_X = 89;
    static final int MSGWARM_PROMPT_Y = 170;
    static final int MSGWARM_PROMPT_W = 60;
    static final int DIALOG_SKIP_X = 86;
    static final int DIALOG_SKIP_Y = 235;
    static final int DIALOG_SKIP_W = 68;
    static final int DIALOG_SKIP_H = 18;
    final int x;
    final int y;
    final int w;
    final int h;
    final String text;
    final String sourcePrompt;
    final List<String> pages;
    final boolean waitKey;
    final boolean fullBackdrop;
    final boolean boxBackdrop;
    final boolean dialogBackdrop;
    public final int sourceUiKind;
    final String speaker;
    final int dialogMode;
    final int dialogPortraitIndex;
    final SpriteAnimator sourceUiAnim;
    final SpriteAnimator dialogUiAnim;
    final SpriteAnimator dialogPortraitAnim;
    int pageIndex;
    int visibleChars;
    int doneTicks;
    int sourceTextOffset;
    boolean sourceTextInitialized;
    public boolean readyForKey;
    public boolean disposed;

    TextBox(int n, int n2, int n3, int n4, String string, boolean bl) {
        this(n, n2, n3, n4, string, null, bl, false, false, false, false, "", -1);
    }

    TextBox(int n, int n2, int n3, int n4, String string, boolean bl, boolean bl2, boolean bl3) {
        this(n, n2, n3, n4, string, null, bl, bl2, bl3, false, false, "", -1);
    }

    TextBox(int n, int n2, int n3, int n4, String string, List<String> list, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, String string2, int n5) {
        this.x = n;
        this.y = n2;
        this.w = n3;
        this.h = n4;
        this.text = TextBox.decodeMojibake(string);
        this.pages = TextBox.normalizePages(list);
        this.waitKey = bl;
        this.fullBackdrop = bl2;
        this.boxBackdrop = bl3;
        this.dialogBackdrop = bl4;
        this.sourceUiKind = bl5 ? 1 : 0;
        this.speaker = TextBox.decodeMojibake(string2);
        this.dialogMode = n5;
        this.dialogPortraitIndex = -1;
        this.sourcePrompt = "";
        this.sourceUiAnim = this.sourceUiKind == 0 ? null : SpriteAnimator.load(257);
        this.dialogUiAnim = null;
        this.dialogPortraitAnim = null;
        if (this.sourceUiAnim != null) {
            this.sourceUiAnim.setState(this.sourceUiKind == 2 ? 10 : 9);
        }
    }

    TextBox(int n, int n2, int n3, int n4, String string, int n5) {
        this(n, n2, n3, n4, string, n5, "");
    }

    TextBox(int n, int n2, int n3, int n4, String string, int n5, String string2) {
        this.x = n;
        this.y = n2;
        this.w = n3;
        this.h = n4;
        this.text = TextBox.decodeMojibake(string);
        this.sourcePrompt = TextBox.decodeMojibake(string2);
        this.pages = null;
        this.waitKey = true;
        this.fullBackdrop = false;
        this.boxBackdrop = false;
        this.dialogBackdrop = false;
        this.sourceUiKind = n5;
        this.speaker = "";
        this.dialogMode = -1;
        this.dialogPortraitIndex = -1;
        this.sourceUiAnim = SpriteAnimator.load(257);
        this.dialogUiAnim = null;
        this.dialogPortraitAnim = null;
        this.sourceUiAnim.setState(n5 == 2 ? 10 : 9);
    }

    TextBox(int n, int n2, int n3, int n4, String string, List<String> list, boolean bl, String string2, int n5, int n6) {
        this.x = n;
        this.y = n2;
        this.w = n3;
        this.h = n4;
        this.text = TextBox.decodeMojibake(string);
        this.pages = TextBox.normalizePages(list);
        this.waitKey = bl;
        this.fullBackdrop = false;
        this.boxBackdrop = false;
        this.dialogBackdrop = true;
        this.sourceUiKind = 0;
        this.speaker = TextBox.decodeMojibake(string2);
        this.dialogMode = n5;
        this.dialogPortraitIndex = n6;
        this.sourcePrompt = "";
        this.sourceUiAnim = null;
        this.dialogUiAnim = SpriteAnimator.load(257);
        SpriteAnimator spriteAnimator = this.dialogPortraitAnim = n6 < 0 ? null : SpriteAnimator.load(323);
        if (this.dialogPortraitAnim != null) {
            this.dialogPortraitAnim.setState(Math.max(0, n5) + (n6 << 1));
        }
    }

    public static TextBox full(int n, int n2, String string, boolean bl) {
        return new TextBox(n, n2, 240 - 2 * n, 320 - n2, string, bl, true, false);
    }

    public static TextBox box(int n, int n2, int n3, int n4, String string, boolean bl) {
        return new TextBox(n, n2, n3, n4, string, bl);
    }

    public static TextBox openBox(String string) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("openbox.ui");
        return new TextBox(vqsvUiLayout.x(2, 47), vqsvUiLayout.y(2, 154), vqsvUiLayout.w(2, 146), vqsvUiLayout.h(2, 26), string, 1);
    }

    public static TextBox taskTip(String string) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("taskTip.ui");
        return new TextBox(vqsvUiLayout.x(2, 16), vqsvUiLayout.y(2, 154), vqsvUiLayout.w(2, 208), vqsvUiLayout.h(2, 26), string, 2);
    }

    public static TextBox msgWarm(String string, String string2) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgwarm.ui");
        VqsvUiLayout.UiWidget uiWidget = vqsvUiLayout.widget(7);
        return new TextBox(vqsvUiLayout.x(7, 85), vqsvUiLayout.y(7, 119), vqsvUiLayout.w(7, 70), vqsvUiLayout.h(7, 18), string, 3, string2);
    }

    public static TextBox dialog(UiFont uiFont, String string, String string2, int n) {
        return TextBox.dialog(uiFont, string, string2, n, -1);
    }

    public static TextBox dialog(UiFont uiFont, String string, String string2, int n, int n2) {
        VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("dialog.ui");
        int n3 = vqsvUiLayout.x(14, 6);
        int n4 = vqsvUiLayout.y(14, 264);
        int n5 = vqsvUiLayout.w(14, 230);
        int n6 = vqsvUiLayout.h(14, 52);
        String string3 = "#000000" + TextBox.decodeMojibake(string2);
        List<String> list = TextBox.paginateTagged(uiFont, string3, n5, 4);
        return new TextBox(n3, n4, n5, n6, string3, list, true, TextBox.decodeMojibake(string), n, n2);
    }

    static List<String> normalizePages(List<String> list) {
        if (list == null) {
            return null;
        }
        ArrayList<String> arrayList = new ArrayList<String>(list.size());
        for (String string : list) {
            arrayList.add(TextBox.decodeMojibake(string));
        }
        return arrayList;
    }

    public static String decodeMojibake(String string) {
        return TaggedText.decode(string);
    }

    public void tick(UiFont uiFont) {
        if (this.sourceUiKind != 0 && this.sourceUiAnim != null) {
            this.sourceUiAnim.tickHoldLast();
        }
        if (this.dialogBackdrop && this.dialogPortraitAnim != null) {
            this.dialogPortraitAnim.tickHoldLast();
        }
        if (this.sourceUiKind != 0) {
            if (!this.sourceUiTextReady()) {
                return;
            }
            this.tickSourceUiText(uiFont);
            return;
        }
        int n = TextBox.visibleLength(this.currentText());
        if (this.visibleChars < n) {
            this.visibleChars = Math.min(n, this.visibleChars + 2);
            this.doneTicks = 0;
        } else {
            ++this.doneTicks;
            if (this.waitKey && this.doneTicks > 38) {
                this.readyForKey = true;
            }
        }
    }

    void tickSourceUiText(UiFont uiFont) {
        int n;
        this.visibleChars = n = TextBox.visibleLength(this.currentText());
        if (!this.sourceTextInitialized) {
            this.sourceTextOffset = 0;
            this.sourceTextInitialized = true;
        }
        if (this.sourceUiKind == 3) {
            int n2;
            VqsvUiLayout vqsvUiLayout = VqsvUiLayout.load("msgwarm.ui");
            int n3 = vqsvUiLayout.w(7, 70);
            int n4 = uiFont.taggedWidth(this.currentText());
            int n5 = vqsvUiLayout.w(6, 60);
            int n6 = uiFont.taggedWidth(this.sourcePrompt == null ? "" : this.sourcePrompt);
            int n7 = Math.max(n4 > n3 ? n4 : 0, n6 > n5 ? n6 : 0);
            int n8 = n2 = n4 > n3 ? n3 : n5;
            if (n7 > 0 && this.doneTicks > 8) {
                int n9 = n7 + n2 + 12;
                this.sourceTextOffset = (this.sourceTextOffset + 1) % Math.max(1, n9);
            }
            ++this.doneTicks;
            if (this.waitKey && this.doneTicks > 10) {
                this.readyForKey = true;
            }
            return;
        }
        if (this.sourceUiKind == 2) {
            int n10 = uiFont.taggedWidth(this.currentText()) + this.w + 12;
            this.sourceTextOffset = (this.sourceTextOffset + 1) % Math.max(1, n10);
            ++this.doneTicks;
            this.readyForKey = this.waitKey;
            return;
        }
        if (uiFont.taggedWidth(this.currentText()) > this.w && this.doneTicks > 8) {
            int n11 = uiFont.taggedWidth(this.currentText()) + this.w + 12;
            this.sourceTextOffset = (this.sourceTextOffset + 1) % Math.max(1, n11);
        }
        ++this.doneTicks;
        if (this.waitKey && this.doneTicks > 10) {
            this.readyForKey = true;
        }
    }

    boolean sourceUiTextReady() {
        if (this.sourceUiKind == 3) {
            return true;
        }
        if (this.sourceUiAnim == null) {
            return false;
        }
        int n = this.sourceUiKind == 2 ? 4 : 3;
        int n2 = this.sourceUiLastCursor();
        return this.sourceUiAnim.cursor() >= Math.min(n, n2);
    }

    private int sourceUiLastCursor() {
        if (this.sourceUiAnim == null || !this.sourceUiAnim.animationAvailable()) {
            return 0;
        }
        return this.sourceUiAnim.lastFrameIndex();
    }

    static String visibleTaggedPrefix(String string, int n) {
        StringBuilder stringBuilder = new StringBuilder();
        int n2 = 0;
        for (int i = 0; i < string.length() && n2 < n; ++i) {
            char c = string.charAt(i);
            if (c == '#' && i + 6 < string.length()) {
                stringBuilder.append(string, i, i + 7);
                i += 6;
                continue;
            }
            stringBuilder.append(c);
            ++n2;
        }
        return stringBuilder.toString();
    }

    public boolean confirm() {
        int n = TextBox.visibleLength(this.currentText());
        if (this.visibleChars < n) {
            this.visibleChars = n;
            this.doneTicks = 39;
            this.readyForKey = true;
            return false;
        }
        if (this.pages != null && this.pageIndex + 1 < this.pages.size()) {
            ++this.pageIndex;
            this.visibleChars = 0;
            this.doneTicks = 0;
            this.readyForKey = false;
            return false;
        }
        this.disposed = true;
        return true;
    }

    public boolean acceptsBufferedConfirm() {
        return this.sourceUiKind == 1 || this.sourceUiKind == 2;
    }

    public boolean waitsForConfirm() {
        return this.waitKey;
    }

    public boolean confirmClickHit(int n, int n2) {
        if (!this.waitKey) {
            return false;
        }
        if (this.sourceUiKind == 3) {
            return TextBox.hit(n, n2, 76, 106, 89, 79) || TextBox.hit(n, n2, 81, 166, 76, 18);
        }
        if (this.sourceUiKind == 1) {
            return TextBox.hit(n, n2, 45, 147, 150, 42);
        }
        if (this.sourceUiKind == 2) {
            return TextBox.hit(n, n2, 14, 147, 212, 42);
        }
        if (this.dialogBackdrop) {
            return TextBox.hit(n, n2, 0, 256, 240, 64) || TextBox.hit(n, n2, 1, 231, 62, 28) || TextBox.hit(n, n2, 178, 231, 62, 28);
        }
        if (this.boxBackdrop) {
            return TextBox.hit(n, n2, this.x - 4, this.y - 4, this.w + 8, this.h + 8);
        }
        if (this.fullBackdrop) {
            return TextBox.hit(n, n2, 0, 286, 240, 34);
        }
        return TextBox.hit(n, n2, this.x, this.y, this.w, this.h);
    }

    public boolean skipClickHit(int n, int n2) {
        return this.dialogBackdrop && TextBox.hit(n, n2, 86, 235, 68, 18);
    }

    public boolean prepareDialogueSkip() {
        if (!this.dialogBackdrop) {
            return false;
        }
        if (this.pages != null && !this.pages.isEmpty()) {
            this.pageIndex = this.pages.size() - 1;
        }
        this.visibleChars = TextBox.visibleLength(this.currentText());
        this.doneTicks = 39;
        this.readyForKey = true;
        return true;
    }

    public boolean isSkippableDialogue() {
        return this.dialogBackdrop;
    }

    public boolean endsDialogueSkipChain() {
        return this.sourceUiKind == 2 || this.sourceUiKind == 3;
    }

    private static boolean hit(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n <= n3 + n5 && n2 >= n4 && n2 <= n4 + n6;
    }

    String currentText() {
        if (this.pages == null || this.pages.isEmpty()) {
            return this.text;
        }
        return this.pages.get(this.pageIndex);
    }

    public static int visibleLength(String string) {
        return TaggedText.visibleLength(string);
    }

    static boolean isHexColorTag(String string, int n) {
        return TaggedText.isHexColorTag(string, n);
    }

    static boolean isSourceColorTag(String string, int n) {
        return TaggedText.isSourceColorTag(string, n);
    }

    static List<String> paginateTagged(UiFont uiFont, String string, int n, int n2) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        String string2 = "#FFFFFF";
        int n3 = 0;
        int n4 = 0;
        int n5 = n - uiFont.spaceWord;
        stringBuilder.append(string2);
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '#' && i + 6 < string.length()) {
                string2 = string.substring(i, i + 7);
                stringBuilder.append(string2);
                i += 6;
                continue;
            }
            int n6 = uiFont.charWidth(c);
            int n7 = n4 + n6;
            if (n7 > n - 10 || c == ' ' && n7 > n5) {
                n4 = 0;
                if (++n3 >= n2) {
                    arrayList.add(stringBuilder.toString());
                    stringBuilder = new StringBuilder();
                    stringBuilder.append(string2);
                    n3 = 0;
                }
                if (c == ' ') continue;
            }
            stringBuilder.append(c);
            n4 += n6;
        }
        if (TextBox.visibleLength(stringBuilder.toString()) > 0 || arrayList.isEmpty()) {
            arrayList.add(stringBuilder.toString());
        }
        return arrayList;
    }
}

