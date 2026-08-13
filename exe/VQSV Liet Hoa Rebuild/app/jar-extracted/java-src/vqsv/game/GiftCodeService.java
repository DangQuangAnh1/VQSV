/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import vqsv.game.GiftCodeCatalog;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.BagItemState;
import vqsv.inventory.MaterialInventoryEngine;
import vqsv.inventory.MaterialStack;
import vqsv.inventory.SpecialRewardState;

final class GiftCodeService {
    private static final int ITEM_OVERFLOW_OFFSET = 1000;
    private final GiftCodeCatalog catalog;
    private final BagInventoryEngine bagEngine = new BagInventoryEngine();
    private final MaterialInventoryEngine materialEngine = new MaterialInventoryEngine();

    GiftCodeService() {
        this(GiftCodeCatalog.instance());
    }

    GiftCodeService(GiftCodeCatalog giftCodeCatalog) {
        this.catalog = giftCodeCatalog;
    }

    Result redeem(VqsvGameRuntime.Scene scene, String string, long l) {
        String string2 = GiftCodeCatalog.normalize(string);
        if (string2.isEmpty()) {
            return Result.of(Outcome.EMPTY, string2, "H\u00e3y nh\u1eadp m\u00e3 Giftcode.");
        }
        if (!string2.matches("[A-Z0-9_-]{4,32}")) {
            return Result.of(Outcome.INVALID, string2, "M\u00e3 ch\u1ec9 g\u1ed3m A-Z, 0-9, d\u1ea5u g\u1ea1ch ngang ho\u1eb7c g\u1ea1ch d\u01b0\u1edbi.");
        }
        if (scene.session.progression.redeemedGiftCodes.contains(string2)) {
            return Result.of(Outcome.ALREADY_REDEEMED, string2, "Giftcode n\u00e0y \u0111\u00e3 \u0111\u01b0\u1ee3c s\u1eed d\u1ee5ng trong save hi\u1ec7n t\u1ea1i.");
        }
        GiftCodeCatalog.Definition definition = this.catalog.byCode(string2);
        if (definition == null) {
            return Result.of(Outcome.INVALID, string2, "Giftcode kh\u00f4ng t\u1ed3n t\u1ea1i.");
        }
        if (!definition.active) {
            return Result.of(Outcome.INACTIVE, string2, "Giftcode hi\u1ec7n kh\u00f4ng ho\u1ea1t \u0111\u1ed9ng.");
        }
        if (l < definition.startsAtEpochMillis) {
            return Result.of(Outcome.NOT_STARTED, string2, "Giftcode ch\u01b0a \u0111\u1ebfn th\u1eddi gian s\u1eed d\u1ee5ng.");
        }
        if (definition.expiresAtEpochMillis >= 0L && l > definition.expiresAtEpochMillis) {
            return Result.of(Outcome.EXPIRED, string2, "Giftcode \u0111\u00e3 h\u1ebft h\u1ea1n.");
        }
        for (GiftCodeCatalog.EventRef object2 : definition.forbiddenEvents) {
            if (!GiftCodeService.eventComplete(scene, object2)) continue;
            return Result.of(Outcome.STORY_CONDITION, string2, "Giftcode \u0111\u00e3 h\u1ebft hi\u1ec7u l\u1ef1c do b\u1ea1n \u0111\u00e3 v\u01b0\u1ee3t qua m\u1ed1c c\u1ed1t truy\u1ec7n quy \u0111\u1ecbnh.");
        }
        for (GiftCodeCatalog.EventRef eventRef : definition.requiredEvents) {
            if (GiftCodeService.eventComplete(scene, eventRef)) continue;
            return Result.of(Outcome.STORY_CONDITION, string2, "Giftcode ch\u01b0a \u0111\u01b0\u1ee3c m\u1edf \u1edf ti\u1ebfn \u0111\u1ed9 c\u1ed1t truy\u1ec7n hi\u1ec7n t\u1ea1i.");
        }
        int n = scene.session.story.mainTaskProgress;
        if (n < definition.minTask) {
            return Result.of(Outcome.TASK_CONDITION, string2, "C\u1ea7n \u0111\u1ea1t nhi\u1ec7m v\u1ee5 ch\u00ednh " + definition.minTask + " \u0111\u1ec3 d\u00f9ng m\u00e3.");
        }
        if (definition.maxTask >= 0 && n > definition.maxTask) {
            return Result.of(Outcome.TASK_CONDITION, string2, "Giftcode kh\u00f4ng c\u00f2n ph\u00f9 h\u1ee3p v\u1edbi ti\u1ebfn \u0111\u1ed9 hi\u1ec7n t\u1ea1i.");
        }
        if (GiftCodeService.achievedBadgeCount(scene) < definition.minBadges) {
            return Result.of(Outcome.BADGE_CONDITION, string2, "C\u1ea7n s\u1edf h\u1eefu \u00edt nh\u1ea5t " + definition.minBadges + " huy ch\u01b0\u01a1ng.");
        }
        if (!this.rewardFits(scene, definition)) {
            return Result.of(Outcome.REWARD_OVERFLOW, string2, "Kh\u00f4ng th\u1ec3 nh\u1eadn qu\u00e0 v\u00ec m\u1ed9t s\u1ed1 l\u01b0\u1ee3ng trong h\u00e0nh trang \u0111\u00e3 \u0111\u1ea1t gi\u1edbi h\u1ea1n.");
        }
        Before before = Before.capture(scene);
        try {
            this.apply(scene, definition);
            scene.session.progression.redeemedGiftCodes.add(string2);
        }
        catch (RuntimeException runtimeException) {
            before.restore(scene);
            scene.session.story.trace().add("UNIFIED-DESIGN Giftcode reward rollback code=" + string2 + " error=" + runtimeException.getMessage());
            return Result.of(Outcome.REWARD_FAILED, string2, "Kh\u00f4ng th\u1ec3 nh\u1eadn \u0111\u1ee7 ph\u1ea7n qu\u00e0. Giftcode ch\u01b0a b\u1ecb \u0111\u00e1nh d\u1ea5u \u0111\u00e3 d\u00f9ng.");
        }
        scene.session.story.trace().add("UNIFIED-DESIGN Giftcode redeemed code=" + string2 + " profile=unified-giftcode-v8 reward=" + definition.description + " persistence=pending-normal-save");
        return Result.of(Outcome.REDEEMED, string2, "\u0110\u00e3 nh\u1eadn qu\u00e0: " + definition.description);
    }

    private boolean rewardFits(VqsvGameRuntime.Scene scene, GiftCodeCatalog.Definition definition) {
        if ((long)scene.session.inventory.currency.money + (long)definition.money > Integer.MAX_VALUE || (long)scene.session.inventory.currency.badges + (long)definition.badges > Integer.MAX_VALUE) {
            return false;
        }
        HashMap<Integer, Long> hashMap = new HashMap<Integer, Long>();
        for (GiftCodeCatalog.RewardEntry object : definition.bagItems) {
            int n = this.bagEngine.remainingCapacity(scene.session.inventory.bagItems, object.id);
            int n2 = Math.max(0, object.quantity - n);
            if (n2 <= 0) continue;
            hashMap.merge(1000 + object.id, Long.valueOf(n2), Long::sum);
        }
        for (GiftCodeCatalog.RewardEntry rewardEntry : definition.materials) {
            hashMap.merge(rewardEntry.id, Long.valueOf(rewardEntry.quantity), Long::sum);
        }
        for (Map.Entry entry : hashMap.entrySet()) {
            if ((long)this.materialEngine.count(scene.session.inventory.materialItems, (Integer)entry.getKey()) + (Long)entry.getValue() <= Integer.MAX_VALUE) continue;
            return false;
        }
        for (GiftCodeCatalog.RewardEntry rewardEntry : definition.specialRewards) {
            SpecialRewardState specialRewardState = scene.session.inventory.specialRewards.get(rewardEntry.id);
            if (!(rewardEntry.id == 0 ? (long)(specialRewardState == null ? 0 : specialRewardState.stackCount) + (long)rewardEntry.quantity > 99L : (VqsvSourceOps.sourceSpecialStackable(rewardEntry.id) ? (long)(specialRewardState == null ? 0 : specialRewardState.stackCount) + (long)rewardEntry.quantity > 99L : rewardEntry.quantity != 1 || specialRewardState != null && specialRewardState.unlocked))) continue;
            return false;
        }
        return true;
    }

    private void apply(VqsvGameRuntime.Scene scene, GiftCodeCatalog.Definition definition) {
        scene.session.inventory.currency.money += definition.money;
        scene.session.inventory.currency.badges += definition.badges;
        for (GiftCodeCatalog.RewardEntry rewardEntry : definition.bagItems) {
            int n = this.bagEngine.remainingCapacity(scene.session.inventory.bagItems, rewardEntry.id);
            int n2 = Math.min(n, rewardEntry.quantity);
            int n3 = rewardEntry.quantity - n2;
            if (n2 > 0) {
                VqsvSourceOps.sourceAddItem(scene, rewardEntry.id, n2);
            }
            if (n3 <= 0) continue;
            this.materialEngine.addRewardOverflow(scene.session.inventory.materialItems, 1000 + rewardEntry.id, n3);
        }
        for (GiftCodeCatalog.RewardEntry rewardEntry : definition.materials) {
            this.materialEngine.addRewardOverflow(scene.session.inventory.materialItems, rewardEntry.id, rewardEntry.quantity);
        }
        for (GiftCodeCatalog.RewardEntry rewardEntry : definition.specialRewards) {
            VqsvSourceOps.sourceGrantSpecialReward(scene, rewardEntry.id, rewardEntry.quantity);
        }
        Iterator<Object> iterator = definition.progressionBadges.iterator();
        while (iterator.hasNext()) {
            int n = (Integer)iterator.next();
            if (scene.session.progression.badges.achieved(n) || scene.session.progression.badges.grant(n)) continue;
            throw new IllegalStateException("Cannot grant progression badge " + n);
        }
    }

    private static boolean eventComplete(VqsvGameRuntime.Scene scene, GiftCodeCatalog.EventRef eventRef) {
        return scene.session.story.eventState.sourceEventStateComplete(eventRef.sceneId, eventRef.roomIndex, eventRef.groupIndex);
    }

    private static int achievedBadgeCount(VqsvGameRuntime.Scene scene) {
        int n = 0;
        for (int n2 : scene.session.progression.badges.achievedSnapshot()) {
            if (n2 <= 0) continue;
            ++n;
        }
        return n;
    }

    static enum Outcome {
        REDEEMED,
        EMPTY,
        INVALID,
        INACTIVE,
        ALREADY_REDEEMED,
        NOT_STARTED,
        EXPIRED,
        TASK_CONDITION,
        BADGE_CONDITION,
        STORY_CONDITION,
        REWARD_OVERFLOW,
        REWARD_FAILED;

    }

    static final class Result {
        final Outcome outcome;
        final String code;
        final String message;

        private Result(Outcome outcome, String string, String string2) {
            this.outcome = outcome;
            this.code = string;
            this.message = string2;
        }

        private static Result of(Outcome outcome, String string, String string2) {
            return new Result(outcome, string, string2);
        }

        boolean success() {
            return this.outcome == Outcome.REDEEMED;
        }
    }

    private static final class Before {
        final int money;
        final int badges;
        final Map<Integer, BagItemState> bagItems;
        final List<MaterialStack> materials;
        final Map<Integer, SpecialRewardState> specialRewards;
        final Set<String> redeemedCodes;
        final int[] badgeAchieved;
        final int[] badgeEnhanced;
        final boolean eggActive;
        final int eggType;
        final int eggProgress;

        private Before(int n, int n2, Map<Integer, BagItemState> map, List<MaterialStack> list, Map<Integer, SpecialRewardState> map2, Set<String> set, int[] nArray, int[] nArray2, boolean bl, int n3, int n4) {
            this.money = n;
            this.badges = n2;
            this.bagItems = map;
            this.materials = list;
            this.specialRewards = map2;
            this.redeemedCodes = set;
            this.badgeAchieved = nArray;
            this.badgeEnhanced = nArray2;
            this.eggActive = bl;
            this.eggType = n3;
            this.eggProgress = n4;
        }

        static Before capture(VqsvGameRuntime.Scene scene) {
            HashMap<Integer, BagItemState> hashMap2 = new HashMap<Integer, BagItemState>();
            for (Map.Entry<Integer, BagItemState> hashMap3 : scene.session.inventory.bagItems.entrySet()) {
                BagItemState bagItemState = hashMap3.getValue();
                hashMap2.put(hashMap3.getKey(), new BagItemState(bagItemState.id, bagItemState.count, bagItemState.bagChannel, bagItemState.keepAtZero));
            }
            ArrayList arrayList = new ArrayList();
            for (MaterialStack materialStack : scene.session.inventory.materialItems) {
                arrayList.add(new MaterialStack(materialStack.id, materialStack.count));
            }
            HashMap<Integer, SpecialRewardState> hashMap = new HashMap<Integer, SpecialRewardState>();
            for (Map.Entry<Integer, SpecialRewardState> entry : scene.session.inventory.specialRewards.entrySet()) {
                SpecialRewardState specialRewardState = entry.getValue();
                hashMap.put(entry.getKey(), new SpecialRewardState(specialRewardState.id, specialRewardState.unlocked, specialRewardState.stackCount));
            }
            return new Before(scene.session.inventory.currency.money, scene.session.inventory.currency.badges, hashMap2, arrayList, hashMap, new TreeSet<String>(scene.session.progression.redeemedGiftCodes), scene.session.progression.badges.achievedSnapshot(), scene.session.progression.badges.enhancedSnapshot(), scene.session.progression.egg.active, scene.session.progression.egg.type, scene.session.progression.egg.progress);
        }

        void restore(VqsvGameRuntime.Scene scene) {
            scene.session.inventory.currency.money = this.money;
            scene.session.inventory.currency.badges = this.badges;
            scene.session.inventory.bagItems.clear();
            scene.session.inventory.bagItems.putAll(this.bagItems);
            scene.session.inventory.materialItems.clear();
            scene.session.inventory.materialItems.addAll(this.materials);
            scene.session.inventory.specialRewards.clear();
            scene.session.inventory.specialRewards.putAll(this.specialRewards);
            scene.session.progression.redeemedGiftCodes.clear();
            scene.session.progression.redeemedGiftCodes.addAll(this.redeemedCodes);
            scene.session.progression.badges.restore(this.badgeAchieved, this.badgeEnhanced);
            scene.session.progression.egg.active = this.eggActive;
            scene.session.progression.egg.type = this.eggType;
            scene.session.progression.egg.progress = this.eggProgress;
        }
    }
}

