/*
 * Decompiled with CFR 0.152.
 */
package vqsv.quest;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SourceTaskOfferCatalog {
    private static final String[] ACCEPT_OPTIONS = new String[]{"Ti\u1ebfp nh\u1eadn", "T\u1eeb ch\u1ed1i"};
    private static final Map<Integer, Offer> OFFERS;

    private SourceTaskOfferCatalog() {
    }

    public static Offer offer(int n) {
        Offer offer = OFFERS.get(n);
        return offer == null ? new Offer(n, new Reward[0], ACCEPT_OPTIONS, -1, "") : offer;
    }

    private static Offer itemOffer(int n, int n2, int n3) {
        return new Offer(n, new Reward[]{new Reward(RewardType.ITEM, n2, n3)}, ACCEPT_OPTIONS, -1, "");
    }

    private static Offer materialOffer(int n, int n2, int n3) {
        return new Offer(n, new Reward[]{new Reward(RewardType.MATERIAL, n2, n3)}, ACCEPT_OPTIONS, -1, "");
    }

    private static Offer specialRewardOffer(int n, int n2, int n3) {
        return new Offer(n, new Reward[]{new Reward(RewardType.SPECIAL_REWARD, n2, n3)}, ACCEPT_OPTIONS, -1, "");
    }

    private static Offer fixedIconOffer(int n, int n2, int n3) {
        return new Offer(n, new Reward[]{new Reward(RewardType.FIXED_UI_ICON, n2, n3)}, ACCEPT_OPTIONS, -1, "");
    }

    private static Offer moneyOffer(int n, int n2) {
        return new Offer(n, new Reward[]{new Reward(RewardType.MONEY, 0, n2)}, ACCEPT_OPTIONS, -1, "");
    }

    static {
        LinkedHashMap<Integer, Offer> linkedHashMap = new LinkedHashMap<Integer, Offer>();
        linkedHashMap.put(0, SourceTaskOfferCatalog.itemOffer(0, 1, 3));
        linkedHashMap.put(1, SourceTaskOfferCatalog.itemOffer(1, 1, 3));
        linkedHashMap.put(2, SourceTaskOfferCatalog.itemOffer(2, 5, 2));
        linkedHashMap.put(3, SourceTaskOfferCatalog.itemOffer(3, 2, 1));
        linkedHashMap.put(4, SourceTaskOfferCatalog.itemOffer(4, 14, 1));
        linkedHashMap.put(9, new Offer(9, new Reward[]{new Reward(RewardType.PET_SPECIES, 74, 1)}, ACCEPT_OPTIONS, -1, ""));
        linkedHashMap.put(15, SourceTaskOfferCatalog.itemOffer(15, 2, 2));
        linkedHashMap.put(18, SourceTaskOfferCatalog.itemOffer(18, 6, 5));
        linkedHashMap.put(11, SourceTaskOfferCatalog.itemOffer(11, 4, 3));
        linkedHashMap.put(13, new Offer(13, new Reward[]{new Reward(RewardType.ITEM, 4, 3)}, ACCEPT_OPTIONS, 0, "Ngu\u1ed3n cung c\u1ea5p v\u1eadt t\u01b0"));
        linkedHashMap.put(14, new Offer(14, new Reward[0], ACCEPT_OPTIONS, -1, ""));
        linkedHashMap.put(16, SourceTaskOfferCatalog.itemOffer(16, 5, 5));
        linkedHashMap.put(5, SourceTaskOfferCatalog.itemOffer(5, 11, 2));
        linkedHashMap.put(6, SourceTaskOfferCatalog.itemOffer(6, 9, 2));
        linkedHashMap.put(7, SourceTaskOfferCatalog.materialOffer(7, 15, 1));
        linkedHashMap.put(8, SourceTaskOfferCatalog.itemOffer(8, 12, 2));
        linkedHashMap.put(10, SourceTaskOfferCatalog.itemOffer(10, 5, 2));
        linkedHashMap.put(12, SourceTaskOfferCatalog.itemOffer(12, 10, 5));
        linkedHashMap.put(17, SourceTaskOfferCatalog.moneyOffer(17, 1000));
        linkedHashMap.put(19, SourceTaskOfferCatalog.itemOffer(19, 1, 5));
        linkedHashMap.put(20, SourceTaskOfferCatalog.itemOffer(20, 2, 2));
        linkedHashMap.put(21, SourceTaskOfferCatalog.specialRewardOffer(21, 2, 1));
        linkedHashMap.put(22, SourceTaskOfferCatalog.itemOffer(22, 1, 3));
        linkedHashMap.put(23, SourceTaskOfferCatalog.itemOffer(23, 4, 5));
        linkedHashMap.put(24, SourceTaskOfferCatalog.itemOffer(24, 5, 3));
        linkedHashMap.put(25, SourceTaskOfferCatalog.itemOffer(25, 2, 2));
        linkedHashMap.put(26, SourceTaskOfferCatalog.itemOffer(26, 11, 2));
        linkedHashMap.put(27, SourceTaskOfferCatalog.itemOffer(27, 13, 2));
        linkedHashMap.put(28, SourceTaskOfferCatalog.itemOffer(28, 5, 3));
        linkedHashMap.put(29, SourceTaskOfferCatalog.specialRewardOffer(29, 4, 1));
        OFFERS = Collections.unmodifiableMap(linkedHashMap);
    }

    public static final class Offer {
        public final int taskId;
        public final Reward[] rewards;
        public final String[] options;
        public final int grantedWorldFlag;
        public final String grantedQuestTokenLabel;

        private Offer(int n, Reward[] rewardArray, String[] stringArray, int n2, String string) {
            this.taskId = n;
            this.rewards = (Reward[])rewardArray.clone();
            this.options = (String[])stringArray.clone();
            this.grantedWorldFlag = n2;
            this.grantedQuestTokenLabel = string;
        }
    }

    public static final class Reward {
        public final RewardType type;
        public final int id;
        public final int quantity;

        private Reward(RewardType rewardType, int n, int n2) {
            this.type = rewardType;
            this.id = n;
            this.quantity = n2;
        }
    }

    public static enum RewardType {
        ITEM,
        MATERIAL,
        SPECIAL_REWARD,
        FIXED_UI_ICON,
        MONEY,
        PET_SPECIES;

    }
}

