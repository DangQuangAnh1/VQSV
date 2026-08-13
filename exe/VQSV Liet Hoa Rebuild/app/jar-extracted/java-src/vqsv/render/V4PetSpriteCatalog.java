/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.render.AnimationTiming;
import vqsv.render.SpriteData;

final class V4PetSpriteCatalog {
    private static final String ROOT = "/vqsv/data/unified/vqsv4-pets/unified-v4-pet-v1/";
    private static final String SCALE_PROFILE = "vqsv4-cv-stage-scale-v1";
    private static final Map<Integer, Descriptor> DESCRIPTORS = V4PetSpriteCatalog.loadDescriptors();

    private V4PetSpriteCatalog() {
    }

    static boolean owns(int n) {
        return UnifiedV4PetCatalog.isV4Visual(n);
    }

    static SpriteData load(int n) {
        Descriptor descriptor = DESCRIPTORS.get(n);
        if (descriptor == null) {
            throw new IllegalStateException("Unknown V4 visual " + n);
        }
        if (!SCALE_PROFILE.equals(descriptor.scaleProfileVersion)) {
            throw new IllegalStateException("Unsupported V4 scale profile " + descriptor.scaleProfileVersion + " for " + n);
        }
        BufferedImage bufferedImage = V4PetSpriteCatalog.image(descriptor.actionResource);
        BufferedImage bufferedImage2 = V4PetSpriteCatalog.image(descriptor.idleResource);
        int n2 = Math.max(1, descriptor.frameCount);
        if (bufferedImage2.getWidth() != descriptor.idleWidth || bufferedImage2.getHeight() != descriptor.idleHeight || bufferedImage.getWidth() != descriptor.actionWidth * n2 || bufferedImage.getHeight() != descriptor.actionHeight) {
            throw new IllegalStateException("V4 sprite dimensions do not match scale profile " + n);
        }
        short[][] sArrayArray = new short[n2 + 1][];
        short[][] sArrayArray2 = new short[n2 + 1][];
        short[][] sArrayArray3 = new short[3][];
        sArrayArray[0] = new short[]{1, 0, 0, (short)descriptor.idleWidth, (short)descriptor.idleHeight};
        sArrayArray2[0] = new short[]{0, (short)descriptor.idleOriginX, (short)descriptor.idleOriginY, 0};
        int[] nArray = AnimationTiming.scaleUniformDuration(descriptor.durationMs, n2, descriptor.sourceTickMs);
        short[] sArray = new short[n2 * 2];
        for (int i = 0; i < n2; ++i) {
            sArrayArray[i + 1] = new short[]{0, (short)(i * descriptor.actionWidth), 0, (short)descriptor.actionWidth, (short)descriptor.actionHeight};
            sArrayArray2[i + 1] = new short[]{(short)(i + 1), (short)descriptor.actionOriginX, (short)descriptor.actionOriginY, 0};
            sArray[i * 2] = (short)nArray[i];
            sArray[i * 2 + 1] = (short)(i + 1);
        }
        sArrayArray3[0] = new short[]{1, 0};
        sArrayArray3[1] = sArray;
        sArrayArray3[2] = new short[]{1, 0};
        return new SpriteData(sArrayArray, sArrayArray2, sArrayArray3, null, null, new BufferedImage[]{bufferedImage, bufferedImage2});
    }

    private static Map<Integer, Descriptor> loadDescriptors() {
        HashMap<Integer, Descriptor> hashMap = new HashMap<Integer, Descriptor>();
        try (InputStream inputStream = V4PetSpriteCatalog.class.getResourceAsStream("/vqsv/data/unified/vqsv4-pets/unified-v4-pet-v1/sprites.tsv");){
            String string;
            if (inputStream == null) {
                throw new IllegalStateException("Missing V4 sprite metadata");
            }
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String[] stringArray = bufferedReader.readLine().split("\t", -1);
            HashMap<String, Integer> hashMap2 = new HashMap<String, Integer>();
            for (int i = 0; i < stringArray.length; ++i) {
                hashMap2.put(stringArray[i], i);
            }
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                String[] stringArray2 = string.split("\t", -1);
                int n = Integer.parseInt(stringArray2[(Integer)hashMap2.get("visual_id")]);
                hashMap.put(n, new Descriptor(stringArray2[(Integer)hashMap2.get("idle_resource")], stringArray2[(Integer)hashMap2.get("action_resource")], Integer.parseInt(stringArray2[(Integer)hashMap2.get("frame_count")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("duration_ms")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("tick_ms")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("idle_width")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("idle_height")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("idle_origin_x")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("idle_origin_y")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("action_width")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("action_height")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("action_origin_x")]), Integer.parseInt(stringArray2[(Integer)hashMap2.get("action_origin_y")]), stringArray2[(Integer)hashMap2.get("scale_profile_version")]));
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load V4 sprite metadata", iOException);
        }
        if (hashMap.size() != 72) {
            throw new IllegalStateException("V4 sprite coverage is not 72");
        }
        return hashMap;
    }

    private static BufferedImage image(String string) {
        BufferedImage bufferedImage;
        block10: {
            InputStream inputStream = V4PetSpriteCatalog.class.getResourceAsStream(string);
            try {
                if (inputStream == null) {
                    throw new IllegalStateException("Missing V4 sprite asset " + string);
                }
                BufferedImage bufferedImage2 = ImageIO.read(inputStream);
                if (bufferedImage2 == null) {
                    throw new IllegalStateException("Unreadable V4 sprite asset " + string);
                }
                bufferedImage = bufferedImage2;
                if (inputStream == null) break block10;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    throw new IllegalStateException("Cannot read V4 sprite asset " + string, iOException);
                }
            }
            inputStream.close();
        }
        return bufferedImage;
    }

    private static final class Descriptor {
        final String idleResource;
        final String actionResource;
        final int frameCount;
        final int durationMs;
        final int sourceTickMs;
        final int idleWidth;
        final int idleHeight;
        final int idleOriginX;
        final int idleOriginY;
        final int actionWidth;
        final int actionHeight;
        final int actionOriginX;
        final int actionOriginY;
        final String scaleProfileVersion;

        Descriptor(String string, String string2, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10, int n11, String string3) {
            this.idleResource = string;
            this.actionResource = string2;
            this.frameCount = n;
            this.durationMs = n2;
            this.sourceTickMs = n3;
            this.idleWidth = n4;
            this.idleHeight = n5;
            this.idleOriginX = n6;
            this.idleOriginY = n7;
            this.actionWidth = n8;
            this.actionHeight = n9;
            this.actionOriginX = n10;
            this.actionOriginY = n11;
            this.scaleProfileVersion = string3;
        }
    }
}

