/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import vqsv.core.GameConfig;
import vqsv.fashion.SourceFashionRecord;
import vqsv.render.MidpTransform;
import vqsv.render.RainbowFashionSpriteCatalog;
import vqsv.render.RainbowPetSpriteCatalog;
import vqsv.render.SpriteData;
import vqsv.render.SpriteTable;
import vqsv.render.V4PetSpriteCatalog;
import vqsv.resource.AssetPaths;

public final class SpriteAnimator {
    private static final int[][] SPRITE_TO_IMGS = SpriteAnimator.fallbackImageMappings();
    private static final SpriteTable SOURCE_SPRITE_TABLE = SpriteAnimator.loadSourceSpriteTable();
    private static final Map<String, SpriteData> CACHE = new HashMap<String, SpriteData>();
    private final SpriteData data;
    private final boolean extendedAnimation;
    private int state;
    private int cursor;
    private int delay;
    private int endBehavior = -1;

    private SpriteAnimator(SpriteData spriteData, boolean bl) {
        this.data = spriteData;
        this.extendedAnimation = bl;
        this.resetDelay();
    }

    public static SpriteAnimator load(int n) {
        return SpriteAnimator.loadResolved(n, SOURCE_SPRITE_TABLE, AssetPaths.fromWorkingTree(GameConfig.defaultConfig()), false);
    }

    public static SpriteAnimator load(AssetPaths assetPaths, int n, boolean bl) {
        SpriteTable spriteTable;
        try {
            spriteTable = SpriteTable.load(assetPaths);
        }
        catch (RuntimeException runtimeException) {
            spriteTable = null;
        }
        return SpriteAnimator.loadResolved(n, spriteTable, assetPaths, bl);
    }

    public static SpriteAnimator loadFashion(SourceFashionRecord sourceFashionRecord) {
        if (sourceFashionRecord == null) {
            throw new IllegalArgumentException("Fashion record is required.");
        }
        if (sourceFashionRecord.sourceKind == SourceFashionRecord.SourceKind.CAU_VONG) {
            String string2 = "fashion:" + sourceFashionRecord.stableKey;
            SpriteData spriteData = CACHE.computeIfAbsent(string2, string -> RainbowFashionSpriteCatalog.load(sourceFashionRecord));
            return new SpriteAnimator(spriteData, false);
        }
        return SpriteAnimator.load(sourceFashionRecord.resourceId);
    }

    private static SpriteAnimator loadResolved(int n, SpriteTable spriteTable, AssetPaths assetPaths, boolean bl) {
        if (RainbowPetSpriteCatalog.owns(n)) {
            String string2 = "rainbow:" + n;
            SpriteData spriteData = CACHE.computeIfAbsent(string2, string -> RainbowPetSpriteCatalog.load(n));
            return new SpriteAnimator(spriteData, false);
        }
        if (V4PetSpriteCatalog.owns(n)) {
            String string3 = "v4:" + n;
            SpriteData spriteData = CACHE.computeIfAbsent(string3, string -> V4PetSpriteCatalog.load(n));
            return new SpriteAnimator(spriteData, false);
        }
        SpriteRef spriteRef = SpriteRef.from(n, spriteTable);
        String string4 = spriteRef.sprId + ":" + Arrays.toString(spriteRef.imageIds);
        SpriteData spriteData = CACHE.computeIfAbsent(string4, string -> SpriteData.load(assetPaths, spriteRef.sprId, spriteRef.imageIds));
        return new SpriteAnimator(spriteData, bl);
    }

    public void setState(int n) {
        this.state = this.data.anim != null && n >= 0 && n < this.data.anim.length ? n : 0;
        this.cursor = 0;
        this.resetDelay();
    }

    public void setAnimation(byte by, byte by2, boolean bl) {
        if (this.state != by || bl) {
            this.setState(by);
        } else {
            this.resetDelay();
        }
        this.endBehavior = by2;
    }

    public int state() {
        return this.state;
    }

    public int cursor() {
        return this.cursor;
    }

    public void setCursor(int n) {
        this.cursor = n;
    }

    public void setCursorClamped(int n) {
        this.cursor = Math.max(0, Math.min(n, Math.max(0, this.frameCount() - 1)));
    }

    public boolean animationAvailable() {
        return this.animationAvailable(this.state);
    }

    public boolean animationAvailable(int n) {
        return this.data.anim != null && n >= 0 && n < this.data.anim.length && this.data.anim[n].length > 0;
    }

    public int frameCount() {
        return this.frameCount(this.state);
    }

    public int frameCount(int n) {
        return this.animationAvailable(n) ? this.data.anim[n].length / this.frameStride() : 0;
    }

    public int lastFrameIndex() {
        return Math.max(0, this.frameCount() - 1);
    }

    public boolean isOnLastFrame() {
        int n = this.frameCount();
        return n <= 1 || this.cursor >= n - 1;
    }

    public int cellIdAtFrame(int n) {
        return this.cellIdAtFrame(this.state, n);
    }

    public int cellIdAtFrame(int n, int n2) {
        int n3 = this.frameCount(n);
        if (n3 <= 0) {
            return -1;
        }
        int n4 = Math.max(0, Math.min(n2, n3 - 1));
        return this.cellId(n, n4);
    }

    public int animationDurationTicks(int n) {
        int n2 = 0;
        for (int i = 0; i < this.frameCount(n); ++i) {
            n2 += Math.max(1, this.frameDuration(n, i));
        }
        return n2;
    }

    public int cursorAtElapsedTickHoldLast(int n, int n2) {
        int n3 = this.frameCount(n);
        if (n3 <= 0) {
            return 0;
        }
        int n4 = Math.max(0, n2);
        for (int i = 0; i < n3; ++i) {
            int n5 = Math.max(1, this.frameDuration(n, i));
            if (n4 < n5) {
                return i;
            }
            n4 -= n5;
        }
        return n3 - 1;
    }

    public int cursorAtElapsedTick(int n) {
        int n2;
        if (!this.animationAvailable()) {
            return 0;
        }
        int n3 = Math.max(0, n);
        int n4 = 0;
        for (n2 = 0; n2 < this.frameCount(); ++n2) {
            n4 += Math.max(1, this.frameDuration(this.state, n2));
        }
        n2 = n4 <= 0 ? 0 : n3 % n4;
        int n5 = 0;
        for (int i = 0; i < this.frameCount(); ++i) {
            if (n2 >= (n5 += Math.max(1, this.frameDuration(this.state, i)))) continue;
            return i;
        }
        return 0;
    }

    public boolean tick() {
        if (!this.animationAvailable()) {
            return false;
        }
        if (this.delay > 0) {
            --this.delay;
            return false;
        }
        ++this.cursor;
        if (this.cursor >= this.frameCount()) {
            if (this.endBehavior >= 0) {
                this.setState(this.endBehavior);
            } else if (this.endBehavior == -2) {
                this.cursor = Math.max(0, this.frameCount() - 1);
                this.resetDelay();
            } else {
                this.cursor = 0;
                this.resetDelay();
            }
            return true;
        }
        this.resetDelay();
        return false;
    }

    public void tickHoldLast() {
        if (!this.animationAvailable()) {
            return;
        }
        int n = this.frameCount() - 1;
        if (this.cursor >= n) {
            return;
        }
        if (this.delay > 0) {
            --this.delay;
            return;
        }
        ++this.cursor;
        this.resetDelay();
    }

    public void resetDelay() {
        if (!this.animationAvailable() || this.cursor < 0 || this.cursor >= this.frameCount()) {
            this.delay = 0;
            return;
        }
        this.delay = Math.max(0, this.frameDuration(this.state, this.cursor) - 1);
    }

    public void draw(Graphics2D graphics2D, int n, int n2, int n3) {
        if (!this.animationAvailable()) {
            return;
        }
        this.drawCell(graphics2D, this.cellId(this.state, this.cursor), n, n2, n3);
    }

    public void drawAligned(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, int n6) {
        int[] nArray = this.animationBounds(this.state);
        if (nArray == null) {
            return;
        }
        int n7 = n;
        int n8 = n2;
        switch (n5) {
            case 4: {
                n7 = n + (n3 - nArray[2]) / 2 - nArray[0];
                n8 = n2 + (n4 - nArray[3]) / 2 - nArray[1];
                break;
            }
            case 3: {
                n7 = n - nArray[0];
                n8 = n2 + (n4 - nArray[3]) / 2 - nArray[1];
                break;
            }
            case 5: {
                n7 = n + (n3 - nArray[2]) - nArray[0];
                n8 = n2 + (n4 - nArray[3]) / 2 - nArray[1];
                break;
            }
            case 6: {
                n7 = n - nArray[0];
                n8 = n2 + (n4 - nArray[3]) - nArray[1];
                break;
            }
            case 8: {
                n7 = n + (n3 - nArray[2]) - nArray[0];
                n8 = n2 + (n4 - nArray[3]) - nArray[1];
                break;
            }
            case 7: {
                n7 = n + (n3 - nArray[2]) / 2 - nArray[0];
                n8 = n2 + (n4 - nArray[3]) - nArray[1];
                break;
            }
            case 2: {
                n7 = n + (n3 - nArray[2]) - nArray[0];
                n8 = n2 - nArray[1];
                break;
            }
            case 1: {
                n7 = n + (n3 - nArray[2]) / 2 - nArray[0];
                n8 = n2 - nArray[1];
                break;
            }
            default: {
                n7 = n - nArray[0];
                n8 = n2 - nArray[1];
            }
        }
        this.draw(graphics2D, n7, n8, n6);
    }

    public int[] cellBounds(int n) {
        return this.data.cellBounds(n);
    }

    public boolean cellAvailable(int n) {
        return n >= 0 && n < this.data.cells.length;
    }

    public int cellPartCount(int n) {
        return this.cellAvailable(n) ? this.data.cells[n].length / 4 : 0;
    }

    public int currentCellId() {
        if (!this.animationAvailable()) {
            return -1;
        }
        int n = Math.max(0, Math.min(this.cursor, this.frameCount() - 1));
        return this.cellId(this.state, n);
    }

    public int[] currentCellBounds() {
        return this.data.cellBounds(this.currentCellId());
    }

    public short[] currentCollisionMask() {
        return this.animationAvailable() ? this.data.collisionMask(this.cellId(this.state, this.cursor)) : null;
    }

    public short[] currentHitMask() {
        return this.animationAvailable() ? this.data.hitMask(this.cellId(this.state, this.cursor)) : null;
    }

    public int[] animationBounds(int n) {
        if (!this.animationAvailable(n)) {
            return null;
        }
        int n2 = Integer.MAX_VALUE;
        int n3 = Integer.MAX_VALUE;
        int n4 = Integer.MIN_VALUE;
        int n5 = Integer.MIN_VALUE;
        int n6 = this.frameCount(n);
        for (int i = 0; i < n6; ++i) {
            int[] nArray = this.data.cellBounds(this.cellId(n, i));
            if (nArray == null) continue;
            n2 = Math.min(n2, nArray[0]);
            n3 = Math.min(n3, nArray[1]);
            n4 = Math.max(n4, nArray[0] + nArray[2]);
            n5 = Math.max(n5, nArray[1] + nArray[3]);
        }
        if (n2 == Integer.MAX_VALUE) {
            return null;
        }
        return new int[]{n2, n3, n4 - n2, n5 - n3};
    }

    public void drawCell(Graphics2D graphics2D, int n, int n2, int n3, int n4) {
        int[] nArray;
        if (n < 0 || n >= this.data.cells.length) {
            return;
        }
        if (n4 == 1) {
            int[] nArray2 = new int[8];
            nArray2[0] = 2;
            nArray2[1] = 4;
            nArray2[2] = 1;
            nArray2[3] = 7;
            nArray2[4] = 0;
            nArray2[5] = 5;
            nArray2[6] = 3;
            nArray = nArray2;
            nArray2[7] = 6;
        } else {
            int[] nArray3 = new int[8];
            nArray3[0] = 0;
            nArray3[1] = 5;
            nArray3[2] = 3;
            nArray3[3] = 6;
            nArray3[4] = 2;
            nArray3[5] = 4;
            nArray3[6] = 1;
            nArray = nArray3;
            nArray3[7] = 7;
        }
        int[] nArray4 = nArray;
        short[] sArray = this.data.cells[n];
        for (int i = 0; i < sArray.length; i += 4) {
            short s = sArray[i];
            if (s < 0 || s >= this.data.frames.length) continue;
            short s2 = sArray[i + 1];
            short s3 = sArray[i + 2];
            int n5 = nArray4[sArray[i + 3] & 7];
            if (n4 == 1) {
                short s4 = this.data.frames[s][3];
                short s5 = this.data.frames[s][4];
                short s6 = sArray[i + 3] % 2 == 1 ? s5 : s4;
                SpriteAnimator.drawRegion(graphics2D, this.data.imageForFrame(s), this.data.frames[s], n5, n2 - s2 - s6, n3 + s3);
                continue;
            }
            SpriteAnimator.drawRegion(graphics2D, this.data.imageForFrame(s), this.data.frames[s], n5, n2 + s2, n3 + s3);
        }
    }

    private int frameStride() {
        return this.extendedAnimation ? 4 : 2;
    }

    private int frameDuration(int n, int n2) {
        return this.data.anim[n][n2 * this.frameStride()];
    }

    private int cellId(int n, int n2) {
        return this.data.anim[n][n2 * this.frameStride() + 1];
    }

    private static void drawRegion(Graphics2D graphics2D, BufferedImage bufferedImage, short[] sArray, int n, int n2, int n3) {
        short s = sArray[1];
        short s2 = sArray[2];
        short s3 = sArray[3];
        short s4 = sArray[4];
        if (s3 <= 0 || s4 <= 0) {
            return;
        }
        int n4 = n >= 0 && n <= 7 ? n : 0;
        MidpTransform.drawRegion(graphics2D, bufferedImage, s, s2, s3, s4, n4, n2, n3);
    }

    private static SpriteTable loadSourceSpriteTable() {
        try {
            return SpriteTable.load(AssetPaths.fromWorkingTree(GameConfig.defaultConfig()));
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }

    private static int[][] fallbackImageMappings() {
        int[][] nArrayArray;
        int[][] nArrayArray2 = new int[400][];
        for (int[] nArray : nArrayArray = new int[][]{{0, 0, 100}, {8, 8, 108}, {30, 30, 126}, {13, 13, 113}, {17, 17, 117}, {29, 29, 126}, {31, 31, 126}, {32, 32, 126}, {7, 7, 108}, {81, 81, 159}, {148, 148, 529}, {200, 200, 219}, {202, 202, 222}, {203, 203, 221}, {204, 204, 221}, {205, 205, 221}, {223, 223, 10023}, {225, 225, 218}, {243, 243, 232}, {244, 244, 232}, {289, 289, 259}, {328, 328, 820}, {65, 65, 145}, {270, 270, 250}, {271, 271, 249}, {273, 273, 251}, {275, 275, 254}, {314, 314, 249}, {342, 342, 839}, {23, 23, 123}, {25, 25, 124}, {50, 50, 136}, {51, 51, 136}, {52, 52, 136}, {53, 53, 137}, {54, 54, 137}, {66, 66, 146}, {69, 69, 149}, {92, 92, 506}, {102, 102, 574}, {137, 137, 520}, {198, 198, 212}, {201, 201, 220}, {208, 208, 220}, {209, 209, 220}, {213, 213, 223}, {230, 230, 217}, {339, 339, 836}, {84, 84, 162}, {85, 85, 163}, {101, 101, 604}, {117, 117, 605}, {133, 133, 606}, {149, 149, 607}, {161, 161, 608}, {173, 173, 609}, {185, 185, 610}, {262, 262, 300}, {264, 264, 305}, {266, 266, 303}, {83, 83, 161}, {247, 247, 238}, {259, 259, 811}, {282, 282, 261}, {284, 284, 261}, {265, 265, 301}, {267, 267, 307}, {326, 326, 164}, {327, 327, 818, 819}}) {
            nArrayArray2[nArray[0]] = Arrays.copyOfRange(nArray, 2, nArray.length);
        }
        return nArrayArray2;
    }

    private static final class SpriteRef {
        final int sprId;
        final int[] imageIds;

        SpriteRef(int n, int[] nArray) {
            this.sprId = n;
            this.imageIds = nArray;
        }

        static SpriteRef from(int n, SpriteTable spriteTable) {
            if (spriteTable != null && n >= 0 && n < spriteTable.size()) {
                int n2 = spriteTable.sprId(n);
                int[] nArray = spriteTable.imageIds(n);
                if (n2 >= 0 && nArray.length > 0) {
                    return new SpriteRef(n2, nArray);
                }
            }
            int[] nArray = n >= 0 && n < SPRITE_TO_IMGS.length ? SPRITE_TO_IMGS[n] : null;
            return new SpriteRef(n, nArray == null ? new int[]{} : nArray);
        }
    }
}

