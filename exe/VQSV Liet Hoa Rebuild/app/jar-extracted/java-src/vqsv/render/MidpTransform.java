/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

public final class MidpTransform {
    public static final int TRANS_NONE = 0;
    public static final int TRANS_MIRROR_ROT180 = 1;
    public static final int TRANS_MIRROR = 2;
    public static final int TRANS_ROT180 = 3;
    public static final int TRANS_MIRROR_ROT270 = 4;
    public static final int TRANS_ROT90 = 5;
    public static final int TRANS_ROT270 = 6;
    public static final int TRANS_MIRROR_ROT90 = 7;

    private MidpTransform() {
    }

    public static void drawRegion(Graphics2D graphics2D, BufferedImage bufferedImage, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        BufferedImage bufferedImage2 = bufferedImage.getSubimage(n, n2, n3, n4);
        BufferedImage bufferedImage3 = MidpTransform.transform(bufferedImage2, n5);
        graphics2D.drawImage((Image)bufferedImage3, n6, n7, null);
    }

    public static BufferedImage transform(BufferedImage bufferedImage, int n) {
        int n2 = bufferedImage.getWidth();
        int n3 = bufferedImage.getHeight();
        int n4 = MidpTransform.swapsAxes(n) ? n3 : n2;
        int n5 = MidpTransform.swapsAxes(n) ? n2 : n3;
        BufferedImage bufferedImage2 = new BufferedImage(n4, n5, 2);
        for (int i = 0; i < n3; ++i) {
            for (int j = 0; j < n2; ++j) {
                int[] nArray = MidpTransform.mapPoint(j, i, n2, n3, n);
                bufferedImage2.setRGB(nArray[0], nArray[1], bufferedImage.getRGB(j, i));
            }
        }
        return bufferedImage2;
    }

    private static boolean swapsAxes(int n) {
        return n == 5 || n == 6 || n == 7 || n == 4;
    }

    private static int[] mapPoint(int n, int n2, int n3, int n4, int n5) {
        switch (n5) {
            case 0: {
                return new int[]{n, n2};
            }
            case 5: {
                return new int[]{n4 - 1 - n2, n};
            }
            case 3: {
                return new int[]{n3 - 1 - n, n4 - 1 - n2};
            }
            case 6: {
                return new int[]{n2, n3 - 1 - n};
            }
            case 2: {
                return new int[]{n3 - 1 - n, n2};
            }
            case 1: {
                return new int[]{n, n4 - 1 - n2};
            }
            case 7: {
                return new int[]{n4 - 1 - n2, n3 - 1 - n};
            }
            case 4: {
                return new int[]{n2, n};
            }
        }
        throw new IllegalArgumentException("Unsupported MIDP transform: " + n5);
    }
}

