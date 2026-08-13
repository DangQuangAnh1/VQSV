/*
 * Decompiled with CFR 0.152.
 */
package vqsv.state;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;
import vqsv.game.DesktopCloudSaveSession;
import vqsv.input.InputSnapshot;
import vqsv.resource.AssetPaths;
import vqsv.state.BootFlowState;
import vqsv.state.GameState;
import vqsv.state.GameStateMachine;

public final class DesktopCloudSaveState
implements GameState {
    private final AssetPaths assets;
    private Screen screen = Screen.LOGIN;
    private final StringBuilder email = new StringBuilder();
    private final StringBuilder password = new StringBuilder();
    private boolean passwordField;
    private boolean remember;
    private int selectedSave;
    private int saveOffset;
    private String status = "Dang nhap de dong bo save voi ban web.";

    public DesktopCloudSaveState(AssetPaths assetPaths) {
        this.assets = assetPaths;
        this.email.append(DesktopCloudSaveSession.rememberedEmail());
        this.password.append(DesktopCloudSaveSession.rememberedPassword());
        this.remember = this.password.length() > 0;
    }

    @Override
    public void tick(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        if (this.screen == Screen.LOGIN) {
            this.tickLogin(inputSnapshot, gameStateMachine);
        } else {
            this.tickSaves(inputSnapshot, gameStateMachine);
        }
    }

    private void tickLogin(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        StringBuilder stringBuilder;
        if (inputSnapshot.backPressed()) {
            DesktopCloudSaveSession.selectLocal();
            gameStateMachine.replace(new BootFlowState(this.assets));
            return;
        }
        String string = inputSnapshot.typedText();
        if (!string.isEmpty()) {
            stringBuilder = this.passwordField ? this.password : this.email;
            for (int i = 0; i < string.length(); ++i) {
                if (string.charAt(i) < ' ') continue;
                stringBuilder.append(string.charAt(i));
            }
        }
        if (inputSnapshot.wasPressed(9)) {
            boolean bl = this.passwordField = !this.passwordField;
        }
        if (inputSnapshot.wasPressed(8)) {
            StringBuilder stringBuilder2 = stringBuilder = this.passwordField ? this.password : this.email;
            if (stringBuilder.length() > 0) {
                stringBuilder.deleteCharAt(stringBuilder.length() - 1);
            }
        }
        if (DesktopCloudSaveState.hit(inputSnapshot, 12, 182, 216, 204)) {
            boolean bl = this.remember = !this.remember;
        }
        if (DesktopCloudSaveState.hit(inputSnapshot, 16, 68, 224, 108)) {
            this.passwordField = false;
        }
        if (DesktopCloudSaveState.hit(inputSnapshot, 16, 122, 224, 162)) {
            this.passwordField = true;
        }
        if (inputSnapshot.wasPressed(115) || DesktopCloudSaveState.hit(inputSnapshot, 12, 254, 112, 286)) {
            DesktopCloudSaveSession.openRegistrationPage();
            this.status = "Da mo trang dang ky tren web.";
        }
        if (inputSnapshot.confirmPressed() || DesktopCloudSaveState.hit(inputSnapshot, 128, 254, 228, 286)) {
            this.status = DesktopCloudSaveSession.loginForUi(this.email.toString(), this.password.toString(), this.remember);
            if (this.status.isEmpty()) {
                this.screen = Screen.SAVES;
                this.status = "Chon save cloud hoac tiep tuc save local.";
            }
        }
    }

    private void tickSaves(InputSnapshot inputSnapshot, GameStateMachine gameStateMachine) {
        int n;
        List<String> list = DesktopCloudSaveSession.cloudSaveLabels();
        if (inputSnapshot.wasPressed(38)) {
            this.selectedSave = Math.max(0, this.selectedSave - 1);
            if (this.selectedSave < this.saveOffset) {
                this.saveOffset = this.selectedSave;
            }
        }
        if (inputSnapshot.wasPressed(40)) {
            this.selectedSave = Math.min(list.size(), this.selectedSave + 1);
            if (this.selectedSave >= this.saveOffset + 5) {
                this.saveOffset = this.selectedSave - 4;
            }
        }
        if (inputSnapshot.backPressed()) {
            DesktopCloudSaveSession.selectLocal();
            gameStateMachine.replace(new BootFlowState(this.assets));
            return;
        }
        if (inputSnapshot.pointerPressed() && inputSnapshot.pointerPressY() >= 82 && inputSnapshot.pointerPressY() < 252 && (n = (inputSnapshot.pointerPressY() - 82) / 34) >= 0 && n < 5) {
            this.selectedSave = this.saveOffset + n;
        }
        if (inputSnapshot.confirmPressed() || inputSnapshot.pointerPressed()) {
            if (DesktopCloudSaveState.hit(inputSnapshot, 12, 274, 228, 306) || this.selectedSave == list.size()) {
                DesktopCloudSaveSession.selectLocal();
                gameStateMachine.replace(new BootFlowState(this.assets));
                return;
            }
            if (this.selectedSave < list.size()) {
                this.status = DesktopCloudSaveSession.selectCloudForUi(this.selectedSave);
                if (this.status.isEmpty()) {
                    gameStateMachine.replace(new BootFlowState(this.assets));
                }
            }
        }
    }

    @Override
    public void render(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(7, 18, 33));
        graphics2D.fillRect(0, 0, 240, 320);
        graphics2D.setColor(new Color(13, 177, 211));
        graphics2D.fillRect(0, 0, 240, 42);
        graphics2D.setColor(Color.WHITE);
        graphics2D.setFont(new Font("SansSerif", 1, 18));
        graphics2D.drawString("VQSV", 16, 28);
        graphics2D.setFont(new Font("SansSerif", 1, 13));
        graphics2D.drawString(this.screen == Screen.LOGIN ? "Dang nhap" : "Chon save", 82, 27);
        if (this.screen == Screen.LOGIN) {
            this.renderLogin(graphics2D);
        } else {
            this.renderSaves(graphics2D);
        }
    }

    private void renderLogin(Graphics2D graphics2D) {
        DesktopCloudSaveState.field(graphics2D, "Tai khoan", this.email.toString(), 16, 68, !this.passwordField);
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < this.password.length(); ++i) {
            stringBuilder.append('*');
        }
        DesktopCloudSaveState.field(graphics2D, "Mat khau", stringBuilder.toString(), 16, 122, this.passwordField);
        graphics2D.setColor(new Color(210, 230, 236));
        graphics2D.fillRect(16, 182, 18, 18);
        if (this.remember) {
            graphics2D.setColor(new Color(34, 190, 154));
            graphics2D.fillRect(20, 186, 10, 10);
        }
        graphics2D.setColor(Color.WHITE);
        graphics2D.setFont(new Font("SansSerif", 0, 11));
        graphics2D.drawString("Ghi nho dang nhap", 42, 196);
        DesktopCloudSaveState.button(graphics2D, "Dang ky tren web", 12, 254, 112, 286, new Color(43, 87, 109));
        DesktopCloudSaveState.button(graphics2D, "Dang nhap", 128, 254, 228, 286, new Color(35, 155, 139));
        DesktopCloudSaveState.status(graphics2D, this.status);
    }

    private void renderSaves(Graphics2D graphics2D) {
        graphics2D.setColor(Color.WHITE);
        graphics2D.setFont(new Font("SansSerif", 0, 11));
        graphics2D.drawString("Moi lan luu chi ghi vao nguon da chon.", 12, 60);
        List<String> list = DesktopCloudSaveSession.cloudSaveLabels();
        int n = 82;
        int n2 = Math.min(5, Math.max(0, list.size() - this.saveOffset));
        int n3 = 0;
        while (n3 < n2) {
            int n4;
            DesktopCloudSaveState.button(graphics2D, list.get(n4), 12, n, 228, n + 28, (n4 = this.saveOffset + n3) == this.selectedSave ? new Color(35, 155, 139) : new Color(36, 68, 86));
            ++n3;
            n += 34;
        }
        DesktopCloudSaveState.button(graphics2D, "Choi save local tren may", 12, 274, 228, 306, this.selectedSave == list.size() ? new Color(35, 155, 139) : new Color(36, 68, 86));
        DesktopCloudSaveState.status(graphics2D, this.status);
    }

    private static void field(Graphics2D graphics2D, String string, String string2, int n, int n2, boolean bl) {
        graphics2D.setColor(new Color(220, 239, 243));
        graphics2D.fillRect(n, n2, 208, 40);
        graphics2D.setColor(bl ? new Color(35, 155, 139) : new Color(100, 135, 145));
        graphics2D.drawRect(n, n2, 208, 40);
        graphics2D.setColor(new Color(28, 65, 80));
        graphics2D.setFont(new Font("SansSerif", 1, 10));
        graphics2D.drawString(string, n + 7, n2 + 14);
        graphics2D.setFont(new Font("SansSerif", 0, 13));
        graphics2D.drawString(string2, n + 7, n2 + 31);
    }

    private static void button(Graphics2D graphics2D, String string, int n, int n2, int n3, int n4, Color color) {
        graphics2D.setColor(color);
        graphics2D.fillRect(n, n2, n3 - n, n4 - n2);
        graphics2D.setColor(Color.WHITE);
        graphics2D.setFont(new Font("SansSerif", 1, 10));
        graphics2D.drawString(string.length() > 28 ? string.substring(0, 28) : string, n + 7, n2 + 18);
    }

    private static void status(Graphics2D graphics2D, String string) {
        graphics2D.setColor(new Color(255, 222, 121));
        graphics2D.setFont(new Font("SansSerif", 0, 9));
        graphics2D.drawString(string.length() > 46 ? string.substring(0, 46) : string, 12, 312);
    }

    private static boolean hit(InputSnapshot inputSnapshot, int n, int n2, int n3, int n4) {
        return inputSnapshot.pointerPressed() && inputSnapshot.pointerPressX() >= n && inputSnapshot.pointerPressX() <= n3 && inputSnapshot.pointerPressY() >= n2 && inputSnapshot.pointerPressY() <= n4;
    }

    private static enum Screen {
        LOGIN,
        SAVES;

    }
}

