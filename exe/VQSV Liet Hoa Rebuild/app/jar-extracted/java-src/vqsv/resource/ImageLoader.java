/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import vqsv.resource.AssetPaths;
import vqsv.resource.ResourceException;
import vqsv.resource.ResourceLocator;

public final class ImageLoader {
    private final AssetPaths paths;
    private final ResourceLocator locator;
    private final Map<Path, BufferedImage> pathCache = new HashMap<Path, BufferedImage>();
    private final Map<Integer, BufferedImage> decodedIdCache = new HashMap<Integer, BufferedImage>();

    public ImageLoader(AssetPaths assetPaths) {
        this.paths = assetPaths;
        this.locator = new ResourceLocator(assetPaths);
    }

    public boolean hasDecodedImage(int n) {
        return this.locator.exists(this.paths.imgDecodedPng(n));
    }

    public boolean hasOriginalImage(int n) {
        return this.locator.exists(this.paths.imgOriginal(n));
    }

    public Optional<BufferedImage> findDecodedImage(int n) {
        if (!this.hasDecodedImage(n)) {
            return Optional.empty();
        }
        return Optional.of(this.loadDecodedImage(n));
    }

    public BufferedImage loadDecodedImage(int n) {
        BufferedImage bufferedImage = this.decodedIdCache.get(n);
        if (bufferedImage != null) {
            return bufferedImage;
        }
        BufferedImage bufferedImage2 = this.load(this.paths.imgDecodedPng(n));
        this.decodedIdCache.put(n, bufferedImage2);
        return bufferedImage2;
    }

    public BufferedImage loadOriginalImage(int n) {
        return this.load(this.paths.imgOriginal(n));
    }

    public BufferedImage load(Path path) {
        BufferedImage bufferedImage;
        block10: {
            Path path2 = path.toAbsolutePath().normalize();
            BufferedImage bufferedImage2 = this.pathCache.get(path2);
            if (bufferedImage2 != null) {
                return bufferedImage2;
            }
            InputStream inputStream = this.locator.open(path2);
            try {
                BufferedImage bufferedImage3 = ImageIO.read(inputStream);
                if (bufferedImage3 == null) {
                    throw new ResourceException("Unsupported or invalid image resource: " + String.valueOf(path2));
                }
                this.pathCache.put(path2, bufferedImage3);
                bufferedImage = bufferedImage3;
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
                    throw new ResourceException("Cannot decode image: " + String.valueOf(path2), iOException);
                }
            }
            inputStream.close();
        }
        return bufferedImage;
    }

    public int cachedPathCount() {
        return this.pathCache.size();
    }

    public int cachedDecodedIdCount() {
        return this.decodedIdCache.size();
    }
}

