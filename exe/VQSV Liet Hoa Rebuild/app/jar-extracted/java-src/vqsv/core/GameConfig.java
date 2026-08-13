/*
 * Decompiled with CFR 0.152.
 */
package vqsv.core;

import java.net.URI;
import java.nio.file.Path;

public final class GameConfig {
    public static final int LOGICAL_WIDTH = 240;
    public static final int LOGICAL_HEIGHT = 320;
    public static final int ORIGINAL_TICK_MILLIS = 66;
    private final String title;
    private final int scale;
    private final int tickMillis;
    private final Path projectRoot;
    private final Path modulesRoot;

    private GameConfig(String string, int n, int n2, Path path, Path path2) {
        this.title = string;
        this.scale = n;
        this.tickMillis = n2;
        this.projectRoot = path;
        this.modulesRoot = path2;
    }

    public static GameConfig defaultConfig() {
        Path path = GameConfig.detectProjectRoot();
        String string = System.getProperty("vqsv.modules");
        Path path2 = string == null || string.isBlank() ? path.resolve("..").resolve("modules").normalize() : Path.of((String)string, (String[])new String[0]).toAbsolutePath().normalize();
        return new GameConfig("VQSV Liet Hoa Rebuild", GameConfig.displayScale(), 66, path, path2);
    }

    private static int displayScale() {
        String string = System.getProperty("vqsv.scale");
        if (string == null || string.isBlank()) {
            string = System.getenv("VQSV_SCALE");
        }
        if (string == null || string.isBlank()) {
            return 3;
        }
        try {
            return GameConfig.clamp(Integer.parseInt(string.trim()), 1, 6);
        }
        catch (NumberFormatException numberFormatException) {
            return 3;
        }
    }

    private static Path detectProjectRoot() {
        try {
            Path path;
            Path path2;
            URI uRI = GameConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            Path path3 = Path.of((URI)uRI).toAbsolutePath().normalize();
            if (path3.getFileName() != null && path3.getFileName().toString().endsWith(".jar") && (path2 = path3.getParent()) != null && path2.getFileName() != null && "libs".equals(path2.getFileName().toString()) && (path = path2.getParent()) != null && path.getFileName() != null && "build".equals(path.getFileName().toString())) {
                return path.getParent().toAbsolutePath().normalize();
            }
            if (path3.getFileName() != null && "classes".equals(path3.getFileName().toString()) && (path2 = path3.getParent()) != null && path2.getFileName() != null && "build".equals(path2.getFileName().toString())) {
                return path2.getParent().toAbsolutePath().normalize();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return Path.of((String)System.getProperty("user.dir"), (String[])new String[0]).toAbsolutePath().normalize();
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    public String title() {
        return this.title;
    }

    public int scale() {
        return this.scale;
    }

    public int tickMillis() {
        return this.tickMillis;
    }

    public Path projectRoot() {
        return this.projectRoot;
    }

    public Path modulesRoot() {
        return this.modulesRoot;
    }
}

