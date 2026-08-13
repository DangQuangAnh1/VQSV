/*
 * Decompiled with CFR 0.152.
 */
package vqsv.charm;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.inventory.EquipmentState;
import vqsv.inventory.MaterialInventoryEngine;
import vqsv.inventory.MaterialStack;
import vqsv.session.GameSession;

public final class RainbowCharmService {
    public static final int STARTER_ID = 5037;
    private static final Map<Integer, Recipe> CRAFT_RECIPES = RainbowCharmService.craftRecipes();
    private static final MaterialInventoryEngine MATERIALS = new MaterialInventoryEngine();

    public Result claimStarter(GameSession<?, ?> gameSession) {
        if (gameSession == null || gameSession.progression.rainbowCharms.starterClaimed()) {
            return Result.failure(Outcome.ALREADY_OWNED, 5037, 0, 0);
        }
        RainbowCharmService.ensureEquipment(gameSession, 5037);
        gameSession.progression.rainbowCharms.grant(5037);
        gameSession.progression.rainbowCharms.equip(5037);
        gameSession.progression.rainbowCharms.claimStarter();
        return Result.success(Outcome.STARTER_GRANTED, 5037, 0, 1);
    }

    public Result craft(GameSession<?, ?> gameSession, int n) {
        RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(n);
        Recipe recipe = CRAFT_RECIPES.get(n);
        if (gameSession == null || definition == null || recipe == null) {
            return Result.failure(Outcome.INVALID_CHARM, n, 0, 0);
        }
        if (gameSession.progression.rainbowCharms.owns(n) || RainbowCharmService.hasEquipment(gameSession.inventory.equipmentItems, n)) {
            return Result.failure(Outcome.ALREADY_OWNED, n, gameSession.progression.rainbowCharms.tier(n), gameSession.progression.rainbowCharms.tier(n));
        }
        int n2 = this.achievedBadgeCount(gameSession);
        if (n2 < definition.badgeUnlock) {
            return Result.failure(Outcome.LOCKED, n, 0, 0);
        }
        if (gameSession.inventory.currency.money < recipe.money) {
            return Result.failure(Outcome.INSUFFICIENT_MONEY, n, 0, 0);
        }
        if (!RainbowCharmService.hasMaterials(gameSession.inventory.materialItems, recipe.materials)) {
            return Result.failure(Outcome.INSUFFICIENT_MATERIALS, n, 0, 0);
        }
        RainbowCharmService.consumeMaterials(gameSession.inventory.materialItems, recipe.materials);
        gameSession.inventory.currency.money -= recipe.money;
        RainbowCharmService.ensureEquipment(gameSession, n);
        gameSession.progression.rainbowCharms.grant(n);
        return Result.success(Outcome.CRAFTED, n, 0, 1);
    }

    public Result upgrade(GameSession<?, ?> gameSession, int n) {
        RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(n);
        if (gameSession == null || definition == null || !gameSession.progression.rainbowCharms.owns(n)) {
            return Result.failure(Outcome.NOT_OWNED, n, 0, 0);
        }
        int n2 = gameSession.progression.rainbowCharms.tier(n);
        if (n2 >= 5) {
            return Result.failure(Outcome.ALREADY_MAX, n, n2, n2);
        }
        Recipe recipe = RainbowCharmService.upgradeRecipe(definition, n2);
        if (this.achievedBadgeCount(gameSession) < recipe.badgesRequired) {
            return Result.failure(Outcome.LOCKED, n, n2, n2);
        }
        if (gameSession.inventory.currency.money < recipe.money) {
            return Result.failure(Outcome.INSUFFICIENT_MONEY, n, n2, n2);
        }
        if (!RainbowCharmService.hasMaterials(gameSession.inventory.materialItems, recipe.materials)) {
            return Result.failure(Outcome.INSUFFICIENT_MATERIALS, n, n2, n2);
        }
        RainbowCharmService.consumeMaterials(gameSession.inventory.materialItems, recipe.materials);
        gameSession.inventory.currency.money -= recipe.money;
        gameSession.progression.rainbowCharms.setTier(n, n2 + 1);
        return Result.success(Outcome.UPGRADED, n, n2, n2 + 1);
    }

    public Result equip(GameSession<?, ?> gameSession, int n) {
        if (gameSession == null || RainbowCharmCatalog.instance().byRuntimeId(n) == null) {
            return Result.failure(Outcome.INVALID_CHARM, n, 0, 0);
        }
        if (!gameSession.progression.rainbowCharms.owns(n)) {
            return Result.failure(Outcome.NOT_OWNED, n, 0, 0);
        }
        int n2 = gameSession.progression.rainbowCharms.tier(n);
        gameSession.progression.rainbowCharms.equip(n);
        return Result.success(Outcome.EQUIPPED, n, n2, n2);
    }

    public Recipe craftRecipe(int n) {
        return CRAFT_RECIPES.get(n);
    }

    public Recipe nextUpgradeRecipe(RainbowCharmCatalog.Definition definition, int n) {
        return n >= 5 ? null : RainbowCharmService.upgradeRecipe(definition, n);
    }

    public int achievedBadgeCount(GameSession<?, ?> gameSession) {
        int n = 0;
        for (int n2 : gameSession.progression.badges.achievedSnapshot()) {
            if (n2 <= 0) continue;
            ++n;
        }
        return n;
    }

    private static Recipe upgradeRecipe(RainbowCharmCatalog.Definition definition, int n) {
        if (!definition.speciesRestricted()) {
            switch (n) {
                case 1: {
                    return RainbowCharmService.recipe(2000, 2, 12, 3);
                }
                case 2: {
                    return RainbowCharmService.recipe(5000, 4, 12, 5, 13, 1);
                }
                case 3: {
                    return RainbowCharmService.recipe(12000, 6, 13, 2, 15, 1);
                }
                case 4: {
                    return RainbowCharmService.recipe(30000, 8, 14, 1, 16, 1);
                }
            }
            throw new IllegalArgumentException("No upgrade recipe for tier " + n);
        }
        int n2 = definition.speciesBasicMaterial;
        int n3 = n2 + 1;
        int n4 = n2 + 2;
        switch (n) {
            case 1: {
                return RainbowCharmService.recipe(2000, 2, n2, 3, 12, 2);
            }
            case 2: {
                return RainbowCharmService.recipe(5000, 4, n2, 5, n3, 1, 12, 3);
            }
            case 3: {
                return RainbowCharmService.recipe(12000, 6, n3, 3, 13, 1);
            }
            case 4: {
                return RainbowCharmService.recipe(30000, 8, n3, 5, n4, 1, 14, 1);
            }
        }
        throw new IllegalArgumentException("No upgrade recipe for tier " + n);
    }

    private static Map<Integer, Recipe> craftRecipes() {
        LinkedHashMap<Integer, Recipe> linkedHashMap = new LinkedHashMap<Integer, Recipe>();
        linkedHashMap.put(5037, RainbowCharmService.recipe(5000, 0, 12, 5, 15, 1));
        linkedHashMap.put(5039, RainbowCharmService.recipe(7500, 4, 12, 5, 13, 1));
        linkedHashMap.put(5040, RainbowCharmService.recipe(5000, 0, 3000, 4, 3001, 1, 12, 2));
        linkedHashMap.put(5041, RainbowCharmService.recipe(5000, 0, 3009, 4, 3010, 1, 12, 2));
        linkedHashMap.put(5042, RainbowCharmService.recipe(5000, 0, 3003, 4, 3004, 1, 12, 2));
        linkedHashMap.put(5043, RainbowCharmService.recipe(5000, 0, 3006, 4, 3007, 1, 12, 2));
        linkedHashMap.put(5044, RainbowCharmService.recipe(5000, 0, 3012, 4, 3013, 1, 12, 2));
        linkedHashMap.put(5047, RainbowCharmService.recipe(20000, 8, 15, 2, 16, 1, 14, 1));
        linkedHashMap.put(5048, RainbowCharmService.recipe(5000, 0, 12, 5, 13, 1));
        linkedHashMap.put(5050, RainbowCharmService.recipe(5000, 0, 12, 4, 15, 1));
        linkedHashMap.put(5051, RainbowCharmService.recipe(5000, 0, 12, 4, 13, 1));
        linkedHashMap.put(5057, RainbowCharmService.recipe(7500, 6, 12, 5, 15, 1));
        return Collections.unmodifiableMap(linkedHashMap);
    }

    private static Recipe recipe(int n, int n2, int ... nArray) {
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        int n3 = 0;
        while (n3 + 1 < nArray.length) {
            linkedHashMap.put(nArray[n3], nArray[n3 + 1]);
            n3 += 2;
        }
        return new Recipe(n, n2, linkedHashMap);
    }

    private static boolean hasMaterials(List<MaterialStack> list, Map<Integer, Integer> map) {
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (MATERIALS.count(list, entry.getKey()) >= entry.getValue()) continue;
            return false;
        }
        return true;
    }

    private static void consumeMaterials(List<MaterialStack> list, Map<Integer, Integer> map) {
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            MATERIALS.removeStored(list, entry.getKey(), entry.getValue());
        }
    }

    private static boolean hasEquipment(List<EquipmentState> list, int n) {
        for (EquipmentState equipmentState : list) {
            if (equipmentState.id != n) continue;
            return true;
        }
        return false;
    }

    private static void ensureEquipment(GameSession<?, ?> gameSession, int n) {
        if (!RainbowCharmService.hasEquipment(gameSession.inventory.equipmentItems, n)) {
            gameSession.inventory.equipmentItems.add(new EquipmentState(n, false));
        }
    }

    public static enum Outcome {
        STARTER_GRANTED,
        CRAFTED,
        UPGRADED,
        EQUIPPED,
        INVALID_CHARM,
        NOT_OWNED,
        ALREADY_OWNED,
        ALREADY_MAX,
        LOCKED,
        INSUFFICIENT_MONEY,
        INSUFFICIENT_MATERIALS;

    }

    public static final class Result {
        public final Outcome outcome;
        public final int runtimeId;
        public final int tierBefore;
        public final int tierAfter;

        private Result(Outcome outcome, int n, int n2, int n3) {
            this.outcome = outcome;
            this.runtimeId = n;
            this.tierBefore = n2;
            this.tierAfter = n3;
        }

        public boolean succeeded() {
            return this.outcome == Outcome.STARTER_GRANTED || this.outcome == Outcome.CRAFTED || this.outcome == Outcome.UPGRADED || this.outcome == Outcome.EQUIPPED;
        }

        private static Result success(Outcome outcome, int n, int n2, int n3) {
            return new Result(outcome, n, n2, n3);
        }

        private static Result failure(Outcome outcome, int n, int n2, int n3) {
            return new Result(outcome, n, n2, n3);
        }
    }

    public static final class Recipe {
        public final int money;
        public final int badgesRequired;
        public final Map<Integer, Integer> materials;

        private Recipe(int n, int n2, Map<Integer, Integer> map) {
            this.money = n;
            this.badgesRequired = n2;
            this.materials = Collections.unmodifiableMap(new LinkedHashMap<Integer, Integer>(map));
        }
    }
}

