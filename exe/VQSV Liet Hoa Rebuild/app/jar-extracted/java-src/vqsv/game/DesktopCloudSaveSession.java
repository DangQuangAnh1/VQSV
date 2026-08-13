/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import vqsv.game.DesktopCloudSaveClient;
import vqsv.game.VqsvSaveRuntime;
import vqsv.save.SaveEnvelopeCodec;

public final class DesktopCloudSaveSession {
    private static final ExecutorService SYNC = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "vqsv-cloud-save-sync");
        thread.setDaemon(true);
        return thread;
    });
    private static DesktopCloudSaveClient client;
    private static DesktopCloudSaveClient.SaveEntry activeCloud;
    private static List<DesktopCloudSaveClient.SaveEntry> cloudSaves;
    private static boolean cloudMode;

    private DesktopCloudSaveSession() {
    }

    public static void selectLocal() {
        cloudMode = false;
        activeCloud = null;
        cloudSaves = List.of();
        VqsvSaveRuntime.useSavePath(null);
    }

    public static String rememberedEmail() {
        return DesktopCloudSaveSession.remembered().getProperty("email", "");
    }

    public static String rememberedPassword() {
        return DesktopCloudSaveSession.remembered().getProperty("password", "");
    }

    public static String loginForUi(String string, String string2, boolean bl) {
        try {
            DesktopCloudSaveSession.ensureClient().login(string, string2);
            cloudSaves = client.listSaves();
            if (bl) {
                DesktopCloudSaveSession.writeRemembered(string, string2);
            } else {
                DesktopCloudSaveSession.deleteRemembered();
            }
            return "";
        }
        catch (IOException iOException) {
            return iOException.getMessage() == null ? "Khong the dang nhap." : iOException.getMessage();
        }
    }

    public static List<String> cloudSaveLabels() {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (DesktopCloudSaveClient.SaveEntry saveEntry : cloudSaves) {
            arrayList.add(saveEntry.name + " | " + saveEntry.fileName);
        }
        return arrayList;
    }

    public static String selectCloudForUi(int n) {
        if (n < 0 || n >= cloudSaves.size()) {
            return "Save cloud khong hop le.";
        }
        try {
            DesktopCloudSaveClient.SaveEntry saveEntry = cloudSaves.get(n);
            byte[] byArray = DesktopCloudSaveSession.ensureClient().download(saveEntry);
            VqsvSaveRuntime.useSavePath(VqsvSaveRuntime.cloudSavePath(saveEntry.id));
            VqsvSaveRuntime.replacePrimarySave(byArray);
            activeCloud = saveEntry;
            cloudMode = true;
            return "";
        }
        catch (IOException iOException) {
            DesktopCloudSaveSession.selectLocal();
            return iOException.getMessage() == null ? "Khong the tai save cloud." : iOException.getMessage();
        }
    }

    public static void openRegistrationPage() {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create("https://hoisinhvqsv.pages.dev"));
            }
        }
        catch (Exception exception) {
            System.err.println("VQSV registration page unavailable: " + exception.getMessage());
        }
    }

    public static void selectAtStartup() {
        DesktopCloudSaveSession.selectLocal();
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
    }

    static void afterLocalSave(Path path) {
        if (!cloudMode || client == null || activeCloud == null) {
            return;
        }
        SYNC.submit(() -> {
            try {
                client.update(activeCloud, path, "desktop");
            }
            catch (IOException iOException) {
                System.err.println("VQSV_DESKTOP_CLOUD_SYNC_FAILED " + iOException.getMessage());
            }
        });
    }

    static boolean isCloudMode() {
        return cloudMode;
    }

    private static DesktopCloudSaveClient ensureClient() {
        if (client == null) {
            client = new DesktopCloudSaveClient(System.getProperty("vqsv.api.base", System.getenv("VQSV_API_BASE")));
        }
        return client;
    }

    private static Path credentialsPath() {
        String string = System.getenv("APPDATA");
        return string != null && !string.trim().isEmpty() ? Paths.get(string, "VQSV Liet Hoa Rebuild", "account.bin") : Paths.get(System.getProperty("user.home", "."), ".vqsv-liet-hoa-rebuild", "account.bin");
    }

    private static Properties remembered() {
        try {
            Path path = DesktopCloudSaveSession.credentialsPath();
            if (Files.isRegularFile(path, new LinkOption[0])) {
                return new SaveEnvelopeCodec().decodeCompatible(Files.readAllBytes(path));
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return new Properties();
    }

    private static void writeRemembered(String string, String string2) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("email", string == null ? "" : string.trim());
        properties.setProperty("password", string2 == null ? "" : string2);
        Path path = DesktopCloudSaveSession.credentialsPath();
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
        }
        Files.write(path, new SaveEnvelopeCodec().encode(properties), new OpenOption[0]);
    }

    private static void deleteRemembered() throws IOException {
        Files.deleteIfExists(DesktopCloudSaveSession.credentialsPath());
    }

    static {
        cloudSaves = List.of();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            SYNC.shutdown();
            try {
                SYNC.awaitTermination(5L, TimeUnit.SECONDS);
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
        }, "vqsv-cloud-save-sync-shutdown"));
    }
}

