/*
 * Decompiled with CFR 0.152.
 */
package vqsv;

import java.awt.GraphicsEnvironment;
import javax.swing.JOptionPane;
import vqsv.core.GameApp;
import vqsv.core.GameConfig;
import vqsv.integrity.ClientIntegrityGuard;
import vqsv.resource.AssetPaths;

public final class Main {
    private Main() {
    }

    public static void main(String[] stringArray) {
        if (System.getProperty("sun.java2d.uiScale") == null) {
            System.setProperty("sun.java2d.uiScale", "1");
        }
        if (System.getProperty("awt.useSystemAAFontSettings") == null) {
            System.setProperty("awt.useSystemAAFontSettings", "off");
        }
        if (!Main.verifyClientIntegrity()) {
            return;
        }
        GameConfig gameConfig = GameConfig.defaultConfig();
        AssetPaths assetPaths = AssetPaths.fromWorkingTree(gameConfig);
        GameApp gameApp = new GameApp(gameConfig, assetPaths);
        gameApp.start();
    }

    private static boolean verifyClientIntegrity() {
        try {
            ClientIntegrityGuard.verifyOrThrow();
            return true;
        }
        catch (ClientIntegrityGuard.IntegrityException integrityException) {
            String string = "Client game \u0111\u00e3 b\u1ecb s\u1eeda \u0111\u1ed5i ho\u1eb7c h\u01b0 h\u1ecfng.\nGame s\u1ebd kh\u00f4ng kh\u1edfi \u0111\u1ed9ng \u0111\u1ec3 b\u1ea3o v\u1ec7 d\u1eef li\u1ec7u ch\u01a1i.\n\n" + integrityException.getMessage() + "\n\nH\u00e3y x\u00f3a b\u1ea3n hi\u1ec7n t\u1ea1i v\u00e0 c\u00e0i l\u1ea1i t\u1eeb g\u00f3i ph\u00e1t h\u00e0nh ch\u00ednh th\u1ee9c.";
            System.err.println(string.replace('\n', ' '));
            if (!GraphicsEnvironment.isHeadless()) {
                try {
                    JOptionPane.showMessageDialog(null, string, "VQSV - Ph\u00e1t hi\u1ec7n client b\u1ecb ch\u1ec9nh s\u1eeda", 0);
                }
                catch (RuntimeException runtimeException) {
                    // empty catch block
                }
            }
            return false;
        }
    }
}

