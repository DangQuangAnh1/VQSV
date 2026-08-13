/*
 * Decompiled with CFR 0.152.
 */
package vqsv.input;

import java.util.HashSet;
import java.util.Set;
import vqsv.input.InputSnapshot;

public final class InputState {
    private final Set<Integer> down = new HashSet<Integer>();
    private final Set<Integer> pressed = new HashSet<Integer>();
    private boolean pointerPressed;
    private boolean pointerReleased;
    private boolean pointerDown;
    private boolean pointerMoved;
    private int pointerX = -1;
    private int pointerY = -1;
    private int pointerPressX = -1;
    private int pointerPressY = -1;
    private int pointerReleaseX = -1;
    private int pointerReleaseY = -1;
    private int wheelRotation;
    private final StringBuilder typedText = new StringBuilder();

    public synchronized void setKey(int n, boolean bl) {
        if (bl) {
            if (this.down.add(n)) {
                this.pressed.add(n);
            }
        } else {
            this.down.remove(n);
        }
    }

    public synchronized InputSnapshot drainSnapshot() {
        InputSnapshot inputSnapshot = new InputSnapshot(this.down, this.pressed, this.pointerPressed, this.pointerReleased, this.pointerDown, this.pointerMoved, this.pointerX, this.pointerY, this.pointerPressX, this.pointerPressY, this.pointerReleaseX, this.pointerReleaseY, this.wheelRotation, this.typedText.toString());
        this.pressed.clear();
        this.pointerPressed = false;
        this.pointerReleased = false;
        this.pointerMoved = false;
        this.wheelRotation = 0;
        this.typedText.setLength(0);
        return inputSnapshot;
    }

    public synchronized void cancelForFocusLoss() {
        this.down.clear();
        this.pressed.clear();
        this.pointerPressed = false;
        this.pointerMoved = false;
        this.wheelRotation = 0;
        this.typedText.setLength(0);
        if (this.pointerDown) {
            this.pointerReleased = true;
            this.pointerReleaseX = this.pointerX;
            this.pointerReleaseY = this.pointerY;
        }
        this.pointerDown = false;
    }

    public synchronized void pressPointer(int n, int n2) {
        this.pointerPressed = true;
        this.pointerDown = true;
        this.pointerX = n;
        this.pointerY = n2;
        this.pointerPressX = n;
        this.pointerPressY = n2;
    }

    public synchronized void releasePointer(int n, int n2) {
        this.pointerReleased = true;
        this.pointerDown = false;
        this.pointerX = n;
        this.pointerY = n2;
        this.pointerReleaseX = n;
        this.pointerReleaseY = n2;
    }

    public synchronized void movePointer(int n, int n2) {
        this.pointerMoved = true;
        this.pointerX = n;
        this.pointerY = n2;
    }

    public synchronized void rotateWheel(int n) {
        this.wheelRotation += n;
    }

    public synchronized void typeCharacter(char c) {
        this.typedText.append(c);
    }

    public synchronized void typeText(String string) {
        if (string != null) {
            this.typedText.append(string);
        }
    }
}

