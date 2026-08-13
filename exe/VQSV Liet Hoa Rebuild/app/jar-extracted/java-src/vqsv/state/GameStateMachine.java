/*
 * Decompiled with CFR 0.152.
 */
package vqsv.state;

import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.Deque;
import vqsv.input.InputSnapshot;
import vqsv.state.GameState;

public final class GameStateMachine {
    private final Deque<GameState> stack = new ArrayDeque<GameState>();

    public void replace(GameState gameState) {
        this.stack.clear();
        this.stack.push(gameState);
    }

    public void push(GameState gameState) {
        this.stack.push(gameState);
    }

    public void pop() {
        if (!this.stack.isEmpty()) {
            this.stack.pop();
        }
    }

    public void tick(InputSnapshot inputSnapshot) {
        GameState gameState = this.stack.peek();
        if (gameState != null) {
            gameState.tick(inputSnapshot, this);
        }
    }

    public void render(Graphics2D graphics2D) {
        GameState gameState = this.stack.peek();
        if (gameState != null) {
            gameState.render(graphics2D);
        }
    }
}

