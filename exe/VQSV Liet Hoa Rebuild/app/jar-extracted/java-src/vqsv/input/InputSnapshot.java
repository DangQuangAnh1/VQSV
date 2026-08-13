/*
 * Decompiled with CFR 0.152.
 */
package vqsv.input;

import java.util.Set;

public final class InputSnapshot {
    private final Set<Integer> down;
    private final Set<Integer> pressed;
    private final boolean pointerPressed;
    private final boolean pointerReleased;
    private final boolean pointerDown;
    private final boolean pointerMoved;
    private final int pointerX;
    private final int pointerY;
    private final int pointerPressX;
    private final int pointerPressY;
    private final int pointerReleaseX;
    private final int pointerReleaseY;
    private final int wheelRotation;
    private final String typedText;

    public InputSnapshot(Set<Integer> set, Set<Integer> set2) {
        this(set, set2, false, false, false, false, -1, -1, -1, -1, -1, -1, 0, "");
    }

    public InputSnapshot(Set<Integer> set, Set<Integer> set2, boolean bl, int n, int n2) {
        this(set, set2, bl, false, bl, false, n, n2, n, n2, -1, -1, 0, "");
    }

    public InputSnapshot(Set<Integer> set, Set<Integer> set2, boolean bl, boolean bl2, int n, int n2, int n3) {
        this(set, set2, bl, false, bl, bl2, n, n2, n, n2, -1, -1, n3, "");
    }

    public InputSnapshot(Set<Integer> set, Set<Integer> set2, boolean bl, boolean bl2, boolean bl3, boolean bl4, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        this(set, set2, bl, bl2, bl3, bl4, n, n2, n3, n4, n5, n6, n7, "");
    }

    public InputSnapshot(Set<Integer> set, Set<Integer> set2, boolean bl, boolean bl2, boolean bl3, boolean bl4, int n, int n2, int n3, int n4, int n5, int n6, int n7, String string) {
        this.down = Set.copyOf(set);
        this.pressed = Set.copyOf(set2);
        this.pointerPressed = bl;
        this.pointerReleased = bl2;
        this.pointerDown = bl3;
        this.pointerMoved = bl4;
        this.pointerX = n;
        this.pointerY = n2;
        this.pointerPressX = n3;
        this.pointerPressY = n4;
        this.pointerReleaseX = n5;
        this.pointerReleaseY = n6;
        this.wheelRotation = n7;
        this.typedText = string == null ? "" : string;
    }

    public boolean isDown(int n) {
        return this.down.contains(n);
    }

    public boolean wasPressed(int n) {
        return this.pressed.contains(n);
    }

    public boolean confirmPressed() {
        return this.wasPressed(48) || this.wasPressed(10) || this.wasPressed(32);
    }

    public boolean softLeftPressed() {
        return this.wasPressed(112) || this.wasPressed(37) || this.pointerPressed && this.pointerPressX >= 0 && this.pointerPressX <= 40 && this.pointerPressY >= 280 && this.pointerPressY <= 320;
    }

    public boolean softRightPressed() {
        return this.wasPressed(113) || this.wasPressed(39) || this.pointerPressed && this.pointerPressX >= 200 && this.pointerPressX <= 240 && this.pointerPressY >= 280 && this.pointerPressY <= 320;
    }

    public boolean backPressed() {
        return this.wasPressed(27) || this.wasPressed(8);
    }

    public boolean pointerPressed() {
        return this.pointerPressed;
    }

    public boolean pointerMoved() {
        return this.pointerMoved;
    }

    public boolean pointerReleased() {
        return this.pointerReleased;
    }

    public boolean pointerDown() {
        return this.pointerDown;
    }

    public int pointerX() {
        return this.pointerX;
    }

    public int pointerY() {
        return this.pointerY;
    }

    public int pointerPressX() {
        return this.pointerPressX;
    }

    public int pointerPressY() {
        return this.pointerPressY;
    }

    public int pointerReleaseX() {
        return this.pointerReleaseX;
    }

    public int pointerReleaseY() {
        return this.pointerReleaseY;
    }

    public int wheelRotation() {
        return this.wheelRotation;
    }

    public String typedText() {
        return this.typedText;
    }
}

