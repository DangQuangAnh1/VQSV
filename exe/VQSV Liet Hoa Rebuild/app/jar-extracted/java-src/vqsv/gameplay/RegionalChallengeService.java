/*
 * Decompiled with CFR 0.152.
 */
package vqsv.gameplay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import vqsv.battle.ai.BattleAiEncounterCatalog;
import vqsv.gameplay.NpcBattleRewardService;
import vqsv.gameplay.RepeatableEconomyService;
import vqsv.progression.BadgeProgression;

public final class RegionalChallengeService {
    public static final String PROFILE_VERSION = "unified-repeatable-economy-v1";
    private static final Region[] REGIONS = new Region[]{new Region(0, "B\u00edch Th\u1ee7y", 3, "SCENE9_ROOM0_GROUP4_LEADER", new String[]{"SCENE9_ROOM0_GROUP1_LARRY", "SCENE9_ROOM0_GROUP2_PASILI", "SCENE9_ROOM0_GROUP3_AIDA"}), new Region(1, "Nguy\u00ean M\u1ed9c", 1, "SCENE9_ROOM1_GROUP2_LEADER", new String[]{"SCENE9_ROOM1_GROUP3_OLDEN", "SCENE9_ROOM1_GROUP4_MCCANQI", "SCENE9_ROOM1_GROUP5_CHINIYA"}), new Region(2, "Ni\u00eam Th\u1ed5", 4, "SCENE9_ROOM2_GROUP1_LEADER", new String[]{"SCENE9_ROOM2_GROUP0_FANNY", "SCENE4_ROOM5_GROUP8_SOLDIER", "SCENE9_ROOM2_GROUP1_LEADER"}), new Region(3, "Li\u1ec7t H\u1ecfa", 0, "SCENE9_ROOM4_GROUP3_DBELL", new String[]{"SCENE9_ROOM4_GROUP0_QUINCY", "SCENE9_ROOM4_GROUP1_SADE", "SCENE9_ROOM4_GROUP2_RALEIGH"}), new Region(4, "H\u1eafc Th\u1ea1ch", 2, "SCENE9_ROOM5_GROUP3_LEADER", new String[]{"SCENE9_ROOM5_GROUP0_ED", "SCENE9_ROOM5_GROUP1_SADIE", "SCENE9_ROOM5_GROUP2_WALTER"}), new Region(5, "Ph\u01b0\u1ee3ng Ho\u00e0ng", 6, "SCENE9_ROOM6_GROUP2_LEADER", new String[]{"SCENE9_ROOM6_GROUP0_ABE", "SCENE9_ROOM6_GROUP1_GAELLE", "SCENE9_ROOM6_GROUP2_LEADER"}), new Region(6, "B\u1ea1ch Long", 5, "SCENE9_ROOM7_GROUP4_LEADER", new String[]{"SCENE9_ROOM7_GROUP0_PHI", "SCENE9_ROOM7_GROUP1_JOEY", "SCENE9_ROOM7_GROUP2_YURI"})};
    private final BattleAiEncounterCatalog catalog;
    private final NpcBattleRewardService rewardService;
    private final RepeatableEconomyService economyService;

    public RegionalChallengeService() {
        this(BattleAiEncounterCatalog.instance(), new NpcBattleRewardService(), new RepeatableEconomyService());
    }

    RegionalChallengeService(BattleAiEncounterCatalog battleAiEncounterCatalog, NpcBattleRewardService npcBattleRewardService, RepeatableEconomyService repeatableEconomyService) {
        this.catalog = battleAiEncounterCatalog;
        this.rewardService = npcBattleRewardService;
        this.economyService = repeatableEconomyService;
    }

    public List<Integer> unlockedRegions(BadgeProgression badgeProgression) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (Region region : REGIONS) {
            if (!badgeProgression.achieved(region.badgeId)) continue;
            arrayList.add(region.index);
        }
        return Collections.unmodifiableList(arrayList);
    }

    public int resolveRegion(int n, int n2, BadgeProgression badgeProgression) {
        int n3 = RegionalChallengeService.preferredRegion(n, n2, badgeProgression);
        if (n3 >= 0 && badgeProgression.achieved(RegionalChallengeService.REGIONS[n3].badgeId)) {
            return n3;
        }
        List<Integer> list = this.unlockedRegions(badgeProgression);
        return list.isEmpty() ? -1 : list.get(list.size() - 1);
    }

    public int cycleRegion(BadgeProgression badgeProgression, int n, int n2) {
        List<Integer> list = this.unlockedRegions(badgeProgression);
        if (list.isEmpty()) {
            return -1;
        }
        int n3 = list.indexOf(n);
        if (n3 < 0) {
            n3 = 0;
        }
        int n4 = n2 < 0 ? -1 : 1;
        return list.get((n3 + n4 + list.size()) % list.size());
    }

    public ChallengePlan rematchPlan(int n) {
        Region region = RegionalChallengeService.region(n);
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = this.encounter(region.leaderDescriptor);
        int n2 = this.rewardService.quote((BattleAiEncounterCatalog.EncounterSpec)encounterSpec).money;
        return new ChallengePlan(ChallengeKind.REMATCH, region.index, region.name, region.leaderDescriptor, encounterSpec.encounterKey, this.economyService.rematchReward(n2), "T\u00e1i \u0111\u1ea5u Th\u1ee7 l\u0129nh " + region.name);
    }

    public ChallengePlan commissionPlan(int n, int n2) {
        Region region = RegionalChallengeService.region(n);
        int n3 = Math.floorMod(n2, region.commissionDescriptors.length);
        String string = region.commissionDescriptors[n3];
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = this.encounter(string);
        int n4 = this.rewardService.quote((BattleAiEncounterCatalog.EncounterSpec)encounterSpec).money;
        return new ChallengePlan(ChallengeKind.COMMISSION, region.index, region.name, string, encounterSpec.encounterKey, this.economyService.commissionReward(n4), "\u1ee6y th\u00e1c " + region.name + " " + (n3 + 1));
    }

    private BattleAiEncounterCatalog.EncounterSpec encounter(String string) {
        BattleAiEncounterCatalog.EncounterSpec encounterSpec = this.catalog.byDescriptorSymbol(string);
        if (encounterSpec == null) {
            throw new IllegalStateException("Missing repeatable encounter " + string);
        }
        return encounterSpec;
    }

    private static Region region(int n) {
        if (n < 0 || n >= REGIONS.length) {
            throw new IllegalArgumentException("Invalid regional challenge " + n);
        }
        return REGIONS[n];
    }

    private static int preferredRegion(int n, int n2, BadgeProgression badgeProgression) {
        if (n == 9) {
            switch (n2) {
                case 0: {
                    return 0;
                }
                case 1: {
                    return 1;
                }
                case 2: {
                    return 2;
                }
                case 4: {
                    return 3;
                }
                case 5: {
                    return 4;
                }
                case 6: {
                    return 5;
                }
                case 7: {
                    return 6;
                }
            }
            return -1;
        }
        if (n == 1 || n == 2) {
            return 0;
        }
        if (n == 3) {
            return 1;
        }
        if (n == 4) {
            return 2;
        }
        if (n == 5 || n == 8) {
            return badgeProgression.achieved(2) ? 4 : 3;
        }
        if (n == 6) {
            return 3;
        }
        if (n == 7) {
            return 6;
        }
        if (n == 10 || n == 11) {
            return 5;
        }
        return -1;
    }

    private static final class Region {
        private final int index;
        private final String name;
        private final int badgeId;
        private final String leaderDescriptor;
        private final String[] commissionDescriptors;

        private Region(int n, String string, int n2, String string2, String[] stringArray) {
            this.index = n;
            this.name = string;
            this.badgeId = n2;
            this.leaderDescriptor = string2;
            this.commissionDescriptors = (String[])stringArray.clone();
        }
    }

    public static final class ChallengePlan {
        public final ChallengeKind kind;
        public final int regionIndex;
        public final String regionName;
        public final String descriptorSymbol;
        public final String encounterKey;
        public final int rewardMoney;
        public final String title;

        private ChallengePlan(ChallengeKind challengeKind, int n, String string, String string2, String string3, int n2, String string4) {
            this.kind = challengeKind;
            this.regionIndex = n;
            this.regionName = string;
            this.descriptorSymbol = string2;
            this.encounterKey = string3;
            this.rewardMoney = n2;
            this.title = string4;
        }
    }

    public static enum ChallengeKind {
        REMATCH,
        COMMISSION;

    }
}

