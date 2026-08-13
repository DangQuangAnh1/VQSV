/*
 * Decompiled with CFR 0.152.
 */
package vqsv.source.model;

import java.util.List;
import java.util.Objects;
import vqsv.battle.model.BattleRandom;
import vqsv.source.VqsvSourceRandom;

public final class SourceBattleRandomAdapter
implements BattleRandom {
    private final VqsvSourceRandom random;

    public SourceBattleRandomAdapter(VqsvSourceRandom vqsvSourceRandom) {
        this.random = Objects.requireNonNull(vqsvSourceRandom, "random");
    }

    @Override
    public int next(String string, int n, List<String> list) {
        return this.random.a(string, n, list);
    }
}

