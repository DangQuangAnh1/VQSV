/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ai;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import vqsv.battle.ai.BattleAiProfile;

public final class BattleAiCatalog {
    private static final Set<String> BOSS = BattleAiCatalog.keys("9:0:4", "9:1:2", "9:2:1", "9:5:3", "9:6:2", "9:7:4", "8:6:0", "10:11:0", "10:11:1", "10:12:1", "10:12:4", "10:0:1", "10:0:3", "10:14:0", "11:14:0", "11:13:2", "10:4:3", "10:4:5", "10:8:0", "10:8:3", "10:7:0", "10:7:1");
    private static final Set<String> ELITE = BattleAiCatalog.keys("9:0:1", "9:0:2", "9:0:3", "9:1:3", "9:1:4", "9:1:5", "9:2:0", "9:3:0", "9:3:1", "9:4:0", "9:4:1", "9:4:2", "9:4:3", "9:5:0", "9:5:1", "9:5:2", "9:6:0", "9:6:1", "9:7:0", "9:7:1", "9:7:2", "9:7:3", "4:2:2", "4:2:3", "4:2:4", "4:3:0", "4:3:1", "4:3:2", "4:4:2", "4:4:3", "4:4:4", "4:5:2", "4:5:6", "4:5:8", "4:6:0", "4:7:0", "4:9:0", "4:11:2", "4:12:0", "4:12:1", "2:0:1", "6:0:0", "7:3:1", "7:4:0", "7:5:0", "7:6:5", "7:9:1", "7:10:2", "7:11:0", "7:12:0", "7:12:1");

    private BattleAiCatalog() {
    }

    public static BattleAiProfile forEvent(int n, int n2, int n3, boolean bl) {
        if (!bl) {
            return BattleAiProfile.WILD;
        }
        String string = BattleAiCatalog.key(n, n2, n3);
        if (BOSS.contains(string)) {
            return BattleAiProfile.BOSS;
        }
        if (ELITE.contains(string)) {
            return BattleAiProfile.ELITE;
        }
        return BattleAiProfile.TRAINER;
    }

    private static Set<String> keys(String ... stringArray) {
        return new HashSet<String>(Arrays.asList(stringArray));
    }

    private static String key(int n, int n2, int n3) {
        return n + ":" + n2 + ":" + n3;
    }
}

