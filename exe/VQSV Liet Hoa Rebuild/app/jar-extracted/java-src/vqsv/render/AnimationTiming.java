/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

public final class AnimationTiming {
    private AnimationTiming() {
    }

    public static int[] scaleUniformDuration(int n, int n2, int n3) {
        if (n2 <= 0) {
            return new int[0];
        }
        int n4 = Math.max(n2, Math.max(1, Math.round((float)Math.max(1, n) / 66.0f)));
        return AnimationTiming.distribute(n4, n2);
    }

    public static int[] scaleTicks(int[] nArray, int n) {
        if (nArray == null || nArray.length == 0) {
            return new int[0];
        }
        long l = 0L;
        for (int n2 : nArray) {
            l += (long)Math.max(1, n2) * (long)Math.max(1, n);
        }
        int n3 = Math.max(nArray.length, Math.max(1, Math.round((float)l / 66.0f)));
        int[] nArray2 = new int[nArray.length];
        int n4 = n3;
        long l2 = l;
        for (int i = 0; i < nArray2.length; ++i) {
            int n5 = nArray2.length - i;
            if (n5 == 1) {
                nArray2[i] = Math.max(1, n4);
                break;
            }
            long l3 = (long)Math.max(1, nArray[i]) * (long)Math.max(1, n);
            int n6 = (int)Math.round((double)l3 * (double)n4 / (double)Math.max(1L, l2));
            nArray2[i] = n6 = Math.max(1, Math.min(n6, n4 - (n5 - 1)));
            n4 -= n6;
            l2 -= l3;
        }
        return nArray2;
    }

    private static int[] distribute(int n, int n2) {
        int[] nArray = new int[n2];
        int n3 = n / n2;
        int n4 = n % n2;
        for (int i = 0; i < n2; ++i) {
            nArray[i] = Math.max(1, n3 + (i < n4 ? 1 : 0));
        }
        return nArray;
    }
}

