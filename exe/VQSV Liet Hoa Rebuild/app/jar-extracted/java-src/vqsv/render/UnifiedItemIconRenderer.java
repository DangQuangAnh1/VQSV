/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

public final class UnifiedItemIconRenderer {
    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();
    private static final Set<String> MISSING = new HashSet<String>();

    private UnifiedItemIconRenderer() {
    }

    public static boolean draw(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4) {
        BufferedImage bufferedImage = UnifiedItemIconRenderer.load(string);
        if (bufferedImage == null) {
            return false;
        }
        Object object = graphics2D.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double d = Math.min((double)n3 / (double)Math.max(1, bufferedImage.getWidth()), (double)n4 / (double)Math.max(1, bufferedImage.getHeight()));
        int n5 = Math.max(1, (int)Math.round((double)bufferedImage.getWidth() * d));
        int n6 = Math.max(1, (int)Math.round((double)bufferedImage.getHeight() * d));
        int n7 = n + (n3 - n5) / 2;
        int n8 = n2 + (n4 - n6) / 2;
        graphics2D.drawImage(bufferedImage, n7, n8, n5, n6, null);
        if (object != null) {
            graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, object);
        }
        return true;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static synchronized BufferedImage load(String string) {
        if (string == null) return null;
        if (string.isEmpty()) return null;
        if (MISSING.contains(string)) {
            return null;
        }
        BufferedImage bufferedImage3 = CACHE.get(string);
        if (bufferedImage3 != null) {
            return bufferedImage3;
        }
        try (InputStream inputStream = UnifiedItemIconRenderer.class.getResourceAsStream(string);){
            if (inputStream == null) {
                MISSING.add(string);
                BufferedImage bufferedImage2 = null;
                return bufferedImage2;
            }
            BufferedImage bufferedImage4 = ImageIO.read(inputStream);
            BufferedImage bufferedImage5 = UnifiedItemIconRenderer.cropTransparent(bufferedImage4);
            CACHE.put(string, bufferedImage5);
            BufferedImage bufferedImage = bufferedImage5;
            return bufferedImage;
        }
        catch (IOException iOException) {
            MISSING.add(string);
            return null;
        }
    }

    private static BufferedImage cropTransparent(BufferedImage bufferedImage) {
        int n = bufferedImage.getWidth();
        int n2 = bufferedImage.getHeight();
        int n3 = -1;
        int n4 = -1;
        for (int i = 0; i < bufferedImage.getHeight(); ++i) {
            for (int j = 0; j < bufferedImage.getWidth(); ++j) {
                if ((bufferedImage.getRGB(j, i) >>> 24 & 0xFF) == 0) continue;
                n = Math.min(n, j);
                n2 = Math.min(n2, i);
                n3 = Math.max(n3, j);
                n4 = Math.max(n4, i);
            }
        }
        if (n3 < n || n4 < n2) {
            return bufferedImage;
        }
        return bufferedImage.getSubimage(n, n2, n3 - n + 1, n4 - n2 + 1);
    }
}

