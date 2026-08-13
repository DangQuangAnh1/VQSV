/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import vqsv.data.UnifiedBadgeCatalog;

public final class UnifiedBadgeIconRenderer {
    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();

    private UnifiedBadgeIconRenderer() {
    }

    public static synchronized BufferedImage image(UnifiedBadgeCatalog.Record record) {
        BufferedImage bufferedImage;
        block12: {
            if (record == null) {
                return null;
            }
            BufferedImage bufferedImage2 = CACHE.get(record.assetResource);
            if (bufferedImage2 != null) {
                return bufferedImage2;
            }
            InputStream inputStream = UnifiedBadgeIconRenderer.class.getResourceAsStream(record.assetResource);
            try {
                if (inputStream == null) {
                    throw new IllegalStateException("Missing unified badge icon: " + record.assetResource);
                }
                BufferedImage bufferedImage3 = ImageIO.read(inputStream);
                if (bufferedImage3 == null) {
                    throw new IllegalStateException("Unreadable unified badge icon: " + record.assetResource);
                }
                CACHE.put(record.assetResource, bufferedImage3);
                bufferedImage = bufferedImage3;
                if (inputStream == null) break block12;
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
                    throw new IllegalStateException("Cannot load unified badge icon: " + record.assetResource, iOException);
                }
            }
            inputStream.close();
        }
        return bufferedImage;
    }
}

