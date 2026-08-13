/*
 * Decompiled with CFR 0.152.
 */
package vqsv;

import vqsv.Main;

public final class Main320x240 {
    private Main320x240() {
    }

    public static void main(String[] stringArray) {
        if (System.getProperty("vqsv.presentation") == null) {
            System.setProperty("vqsv.presentation", "viewport320x240");
        }
        if (System.getProperty("vqsv.scale") == null && System.getenv("VQSV_SCALE") == null) {
            System.setProperty("vqsv.scale", "1");
        }
        Main.main(stringArray);
    }
}

