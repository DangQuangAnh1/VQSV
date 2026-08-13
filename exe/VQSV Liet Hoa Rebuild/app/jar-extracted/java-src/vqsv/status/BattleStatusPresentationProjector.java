/*
 * Decompiled with CFR 0.152.
 */
package vqsv.status;

import java.util.ArrayList;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.ui.BattleStatusPresentation;
import vqsv.status.RainbowStatusCatalog;
import vqsv.status.StatusDefinition;
import vqsv.status.StatusInstance;

public final class BattleStatusPresentationProjector {
    public static final int MAX_VISIBLE = 6;
    private static final int[] BANK_ORDER = new int[]{0, 1, 2};

    private BattleStatusPresentationProjector() {
    }

    public static BattleStatusPresentation[] project(BattleUnit battleUnit) {
        if (battleUnit == null) {
            return new BattleStatusPresentation[0];
        }
        int[][] nArrayArray = new int[BANK_ORDER.length][];
        for (int i = 0; i < BANK_ORDER.length; ++i) {
            nArrayArray[i] = battleUnit.activeStatusIds(BANK_ORDER[i]);
        }
        ArrayList<BattleStatusPresentation> arrayList = new ArrayList<BattleStatusPresentation>(6);
        int n = 0;
        while (arrayList.size() < 6) {
            boolean bl = false;
            for (int i = 0; i < BANK_ORDER.length && arrayList.size() < 6; ++i) {
                if (n >= nArrayArray[i].length) continue;
                bl = true;
                BattleStatusPresentation battleStatusPresentation = BattleStatusPresentationProjector.presentation(battleUnit, BANK_ORDER[i], nArrayArray[i][n]);
                if (battleStatusPresentation == null) continue;
                arrayList.add(battleStatusPresentation);
            }
            if (!bl) break;
            ++n;
        }
        return arrayList.toArray(new BattleStatusPresentation[0]);
    }

    private static BattleStatusPresentation presentation(BattleUnit battleUnit, int n, int n2) {
        int n3;
        StatusInstance statusInstance = battleUnit.statusState.get(n, n2);
        if (statusInstance == null) {
            return null;
        }
        StatusDefinition statusDefinition = statusInstance.definition;
        boolean bl = statusInstance.remainingActions > 0 && (statusDefinition.consumePolicy == StatusDefinition.ConsumePolicy.ACTION || statusDefinition.consumePolicy == StatusDefinition.ConsumePolicy.CHARGE);
        int n4 = n3 = bl ? statusInstance.remainingActions : statusInstance.remainingTurns;
        if (n == 2) {
            RainbowStatusCatalog rainbowStatusCatalog = RainbowStatusCatalog.instance();
            if (rainbowStatusCatalog.excludedOrReserved(n2) || rainbowStatusCatalog.aliasOnly(n2) || rainbowStatusCatalog.bySource(n2) == null) {
                return null;
            }
            return new BattleStatusPresentation(n, n2, statusDefinition.stableKey, statusDefinition.displayName, BattleStatusPresentation.IconKind.RAINBOW_RESOURCE, -1, BattleStatusPresentationProjector.rainbowIconResource(n2), n3, bl);
        }
        int n5 = n == 0 ? n2 + 12 : n2 + 1;
        return new BattleStatusPresentation(n, n2, statusDefinition.stableKey, statusDefinition.displayName, BattleStatusPresentation.IconKind.LIET_HOA_ATLAS, n5, "", n3, bl);
    }

    public static String rainbowIconResource(int n) {
        return "/vqsv/status/rainbow/icons/e" + n + ".png";
    }
}

