/*
 * Decompiled with CFR 0.152.
 */
package vqsv.state;

import java.awt.Graphics2D;
import vqsv.input.InputSnapshot;
import vqsv.state.GameStateMachine;

public interface GameState {
    public void tick(InputSnapshot var1, GameStateMachine var2);

    public void render(Graphics2D var1);
}

