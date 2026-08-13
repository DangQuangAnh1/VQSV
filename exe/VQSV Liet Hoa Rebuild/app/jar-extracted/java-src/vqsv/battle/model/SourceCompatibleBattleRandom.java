/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.List;
import java.util.Random;
import vqsv.battle.model.BattleRandom;

final class SourceCompatibleBattleRandom
implements BattleRandom {
    private Random random;

    SourceCompatibleBattleRandom() {
    }

    @Override
    public int next(String string, int n, List<String> list) {
        if (this.random == null) {
            long l = System.currentTimeMillis();
            this.random = new Random(l);
            if (list != null) {
                list.add("RNG TRACE " + string + " seed=" + l + " source=System.currentTimeMillis");
            }
        }
        int n2 = this.random.nextInt();
        int n3 = (n2 >>> 1) % n;
        if (list != null) {
            list.add("RNG TRACE " + string + " helper=ae.a(int) bound=" + n + " raw=" + n2 + " return=" + n3 + " seed=runtime");
        }
        return n3;
    }
}

