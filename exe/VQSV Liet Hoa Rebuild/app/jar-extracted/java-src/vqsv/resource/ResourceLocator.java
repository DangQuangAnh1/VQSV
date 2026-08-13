/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.ResourceException;

public final class ResourceLocator {
    private final AssetPaths paths;

    public ResourceLocator(AssetPaths assetPaths) {
        this.paths = assetPaths;
    }

    public AssetPaths paths() {
        return this.paths;
    }

    public boolean exists(Path path) {
        return Files.isRegularFile(path, new LinkOption[0]);
    }

    public Path requireFile(Path path) {
        Path path2 = path.toAbsolutePath().normalize();
        if (!Files.isRegularFile(path2, new LinkOption[0])) {
            throw new ResourceException("Missing resource file: " + String.valueOf(path2));
        }
        return path2;
    }

    public InputStream open(Path path) {
        try {
            return Files.newInputStream(this.requireFile(path), new OpenOption[0]);
        }
        catch (IOException iOException) {
            throw new ResourceException("Cannot open resource: " + String.valueOf(path), iOException);
        }
    }

    public byte[] readBytes(Path path) {
        Path path2 = this.requireFile(path);
        try {
            return Files.readAllBytes(path2);
        }
        catch (IOException iOException) {
            throw new ResourceException("Cannot read resource: " + String.valueOf(path2), iOException);
        }
    }

    public String readUtf8(Path path) {
        return new String(this.readBytes(path), StandardCharsets.UTF_8);
    }

    public BinaryReader binary(Path path) {
        Path path2 = this.requireFile(path);
        return BinaryReader.of(this.readBytes(path2), path2);
    }
}

