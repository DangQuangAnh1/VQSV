/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.battle.BattleRequest;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.charm.RainbowCharmCatalog;
import vqsv.game.BattleRuntimeAdapter;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.NguyenMocRoutePresentationPolicy;
import vqsv.game.VqsvBattleRuntimeFactory;
import vqsv.game.VqsvFreeWorldRuntime;
import vqsv.game.VqsvGameRuntime;
import vqsv.gameplay.PanelDecisionService;
import vqsv.inventory.BagInventoryEngine;
import vqsv.source.VqsvSourceRandom;
import vqsv.ui.text.TextBox;
import vqsv.world.UnifiedWorldAcquisitionCatalog;
import vqsv.world.UnifiedWorldAcquisitionProfile;
import vqsv.world.VqsvWorldEncounterTable;
import vqsv.world.WorldEncounterEngine;
import vqsv.world.WorldResumeMode;

final class VqsvFreeWorldEncounterProducer {
    private static final VqsvSourceRandom WORLD_RANDOM = VqsvSourceRandom.lazySourceSeeded();
    private static final WorldEncounterEngine.RandomPort WORLD_RANDOM_PORT = new WorldEncounterEngine.RandomPort(){

        @Override
        public int nextEntryIndex(String string, int n, List<String> list) {
            return WORLD_RANDOM.nextIntBounded(string, n, list);
        }

        @Override
        public int nextInclusive(String string, int n, int n2, List<String> list) {
            return WORLD_RANDOM.b(string, n, n2, list);
        }
    };
    private static final WorldEncounterEngine ENCOUNTER_ENGINE = new WorldEncounterEngine(WORLD_RANDOM_PORT, VqsvWorldEncounterTable.instance(), UnifiedWorldAcquisitionCatalog.instance(), UnifiedWorldAcquisitionProfile.unifiedEnabled());
    private static final PanelDecisionService PANEL_DECISIONS = new PanelDecisionService();
    private static final BagInventoryEngine BAG_ENGINE = new BagInventoryEngine();
    private static final int AVOID_MONSTER_ITEM_ID = 13;

    private VqsvFreeWorldEncounterProducer() {
    }

    static boolean battleActive(VqsvGameRuntime.Scene scene) {
        return scene.session.runtime.activity instanceof FreeWorldEncounterBattle || scene.session.runtime.activity instanceof AvoidMonsterExpiryPrompt;
    }

    static boolean afterSuccessfulMovement(VqsvGameRuntime.Scene scene) {
        WorldEncounterEngine.EncounterResult encounterResult = ENCOUNTER_ENGINE.afterSuccessfulMovement(new WorldEncounterEngine.EncounterInput(scene.session.story.mainTaskProgress != 0, scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, scene.session.progression.ride.suppressesEncounters(), scene.session.story.mainTaskProgress, scene.session.progression.rainbowCharms.activeValue(RainbowCharmCatalog.Mechanic.RARE_ENCOUNTER)), new WorldEncounterEngine.EncounterState(scene.session.progression.avoidMonsterElapsed, scene.session.progression.avoidMonsterTicks, scene.session.progression.encounterStepsRemaining), () -> scene.mapRenderer == null ? -1 : scene.mapRenderer.terrainAtWorld(scene.player.x, scene.player.y));
        scene.session.progression.avoidMonsterElapsed = encounterResult.temporaryActorTicks;
        scene.session.progression.avoidMonsterTicks = encounterResult.avoidMonsterTicks;
        scene.session.progression.encounterStepsRemaining = encounterResult.encounterStepsRemaining;
        if (encounterResult.avoidExpired) {
            scene.session.story.trace().add("PORTED source game.j.O item13 avoid expired q.y=0 -> q.y=-1");
            VqsvFreeWorldEncounterProducer.startAvoidMonsterExpiryPrompt(scene, "encounter-enabled movement");
            return true;
        }
        if (!encounterResult.startsEncounter()) {
            return false;
        }
        WorldEncounterEngine.EncounterRequest encounterRequest = encounterResult.request;
        int[] nArray = new int[]{encounterRequest.speciesId, encounterRequest.level, encounterRequest.nature, encounterRequest.quality};
        Blocking blocking = (Blocking)scene.session.runtime.activity;
        WorldResumeMode worldResumeMode = scene.session.world.resumeMode;
        BattleRequest battleRequest = new BattleRequest(encounterRequest.speciesId, new BattleRequest.Encounter(encounterRequest.speciesId, encounterRequest.level, encounterRequest.nature, encounterRequest.quality), new BattleRequest.Flags(0, 1), new BattleRequest.Mode(0, 0), new BattleRequest.BranchTargets(new int[0]), new BattleRequest.RuntimeProfile(0, false, false, "free-world petArea.mid encounter", false, new int[]{}, -1, -1, scene.session.world.currentSceneId != 3 || scene.session.world.currentRoomIndex != 7));
        BattleRuntimeAdapter battleRuntimeAdapter = VqsvBattleRuntimeFactory.create(battleRequest);
        VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
        NguyenMocRoutePresentationPolicy.enterBattle(scene, "wild-encounter");
        scene.session.runtime.activity = new FreeWorldEncounterBattle(battleRuntimeAdapter, blocking, worldResumeMode);
        scene.session.story.trace().add("PORTED source game.j.O/game.l.M free-world encounter world=[" + scene.session.world.currentSceneId + "," + scene.session.world.currentRoomIndex + "] terrain=" + encounterResult.terrain + " encounter=[" + nArray[0] + "," + nArray[1] + "," + nArray[2] + ",quality=" + nArray[3] + "] countdownReset=" + scene.session.progression.encounterStepsRemaining);
        int n = scene.session.progression.rainbowCharms.activeValue(RainbowCharmCatalog.Mechanic.RARE_ENCOUNTER);
        if (n > 0) {
            scene.session.story.trace().add("UNIFIED RAINBOW-CHARM rare_encounter_bonus percent=" + n + " quality=" + encounterRequest.quality);
        }
        return true;
    }

    static void afterSuccessfulMovementWithoutEncounter(VqsvGameRuntime.Scene scene) {
        if (scene.session.story.mainTaskProgress == 0) {
            return;
        }
        if (scene.session.progression.avoidMonsterElapsed > 0) {
            --scene.session.progression.avoidMonsterElapsed;
        }
        if (scene.session.progression.avoidMonsterTicks > 0) {
            --scene.session.progression.avoidMonsterTicks;
            if (scene.session.progression.avoidMonsterTicks == 0) {
                scene.session.progression.avoidMonsterTicks = -1;
                scene.session.story.trace().add("PORTED source game.j.O item13 avoid expired without encounter producer q.y=0 -> q.y=-1");
                VqsvFreeWorldEncounterProducer.startAvoidMonsterExpiryPrompt(scene, "movement without encounter production");
            }
        }
    }

    private static void startAvoidMonsterExpiryPrompt(VqsvGameRuntime.Scene scene, String string) {
        Blocking blocking = (Blocking)scene.session.runtime.activity;
        VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
        scene.session.runtime.activity = new AvoidMonsterExpiryPrompt(blocking, string);
        scene.session.story.trace().add("PC_QOL item13 expiry prompt start route=" + string + " inventory=" + BAG_ENGINE.count(scene.session.inventory.bagItems, 13) + " resumeActivity=" + (blocking == null ? "null" : blocking.getClass().getSimpleName()));
    }

    private static PanelDecisionService.AvoidMonsterResult renewAvoidMonsterEffect(final VqsvGameRuntime.Scene scene) {
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(13);
        int n = battleItemRow == null ? 0 : battleItemRow.paramA;
        return PANEL_DECISIONS.useAvoidMonsterItem(new PanelDecisionService.AvoidMonsterPort(){

            @Override
            public int ticks() {
                return scene.session.progression.avoidMonsterTicks;
            }

            @Override
            public void activate(int n) {
                scene.session.progression.avoidMonsterTicks = n;
                scene.session.progression.avoidMonsterElapsed = 0;
            }
        }, scene.session.world.currentSceneId, scene.session.world.currentRoomIndex, 13, n, 1, scene.session.inventory.bagItems, scene.session.inventory.specialRewards);
    }

    private static final class FreeWorldEncounterBattle
    implements BattleRuntimeAdapter {
        private final BattleRuntimeAdapter battle;
        private final Blocking resumeActivity;
        private final WorldResumeMode resumeMode;

        private FreeWorldEncounterBattle(BattleRuntimeAdapter battleRuntimeAdapter, Blocking blocking, WorldResumeMode worldResumeMode) {
            this.battle = battleRuntimeAdapter;
            this.resumeActivity = blocking;
            this.resumeMode = worldResumeMode;
        }

        @Override
        public boolean handleMouseWheel(VqsvGameRuntime.Scene scene, int n) {
            return this.battle.handleMouseWheel(scene, n);
        }

        @Override
        public boolean pointerPressedScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
            return this.battle.pointerPressedScrollbar(scene, n, n2);
        }

        @Override
        public boolean scrollbarDragging() {
            return this.battle.scrollbarDragging();
        }

        @Override
        public boolean dragScrollbar(VqsvGameRuntime.Scene scene, int n, int n2) {
            return this.battle.dragScrollbar(scene, n, n2);
        }

        @Override
        public void releaseScrollbar(VqsvGameRuntime.Scene scene) {
            this.battle.releaseScrollbar(scene);
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.battle.tick(scene)) {
                return false;
            }
            scene.session.world.resumeMode = this.resumeMode;
            scene.session.runtime.activity = this.resumeActivity;
            scene.worldUi.visible = true;
            scene.player.visible = true;
            VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
            NguyenMocRoutePresentationPolicy.resumeWorld(scene, "wild-encounter");
            scene.session.story.trace().add("PORTED source free-world encounter battle return resumeMode=" + String.valueOf((Object)this.resumeMode) + " activity=" + (this.resumeActivity == null ? "null" : this.resumeActivity.getClass().getSimpleName()));
            return false;
        }
    }

    private static final class AvoidMonsterExpiryPrompt
    implements Blocking {
        private final Blocking resumeActivity;
        private final String expiryRoute;
        private int phase;
        private boolean upWasDown;
        private boolean downWasDown;
        private boolean leftWasDown;
        private boolean rightWasDown;

        private AvoidMonsterExpiryPrompt(Blocking blocking, String string) {
            this.resumeActivity = blocking;
            this.expiryRoute = string;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
            if (this.phase == 0) {
                boolean bl = BAG_ENGINE.count(scene.session.inventory.bagItems, 13) > 0;
                scene.text = TextBox.taskTip(bl ? "T\u1ecb Qu\u00e1i Ho\u00e0n \u0111\u00e3 h\u1ebft t\u00e1c d\u1ee5ng. B\u1ea1n c\u00f3 mu\u1ed1n ti\u1ebfp t\u1ee5c s\u1eed d\u1ee5ng kh\u00f4ng?" : "B\u1ea1n \u0111\u00e3 h\u1ebft T\u1ecb Qu\u00e1i Ho\u00e0n \u0111\u1ec3 s\u1eed d\u1ee5ng.");
                this.phase = bl ? 1 : 4;
                return false;
            }
            if (this.phase == 1 || this.phase == 4 || this.phase == 5) {
                if (scene.text != null) {
                    if (scene.text.readyForKey && scene.consumeConfirm()) {
                        scene.text.confirm();
                    }
                    return false;
                }
                if (this.phase == 1) {
                    scene.choice = ChoiceBox.optionUi(0, new String[]{"Ti\u1ebfp t\u1ee5c d\u00f9ng", "Kh\u00f4ng d\u00f9ng"});
                    this.upWasDown = scene.keyUp;
                    this.downWasDown = scene.keyDown;
                    this.leftWasDown = scene.keyLeft;
                    this.rightWasDown = scene.keyRight;
                    this.phase = 2;
                    return false;
                }
                this.resumeWorld(scene, this.phase == 4 ? "exhausted" : "renewal-rejected");
                return false;
            }
            if (this.phase == 2) {
                if (scene.keyUp && !this.upWasDown || scene.keyLeft && !this.leftWasDown) {
                    scene.choice.move(-1);
                }
                if (scene.keyDown && !this.downWasDown || scene.keyRight && !this.rightWasDown) {
                    scene.choice.move(1);
                }
                this.upWasDown = scene.keyUp;
                this.downWasDown = scene.keyDown;
                this.leftWasDown = scene.keyLeft;
                this.rightWasDown = scene.keyRight;
                if (scene.keyBack) {
                    scene.keyBack = false;
                    scene.choice = null;
                    this.resumeWorld(scene, "renewal-declined");
                    return false;
                }
                if (!scene.consumeConfirm()) {
                    return false;
                }
                int n = scene.choice.selectedIndex();
                scene.choice = null;
                if (n != 0) {
                    this.resumeWorld(scene, "renewal-declined");
                    return false;
                }
                PanelDecisionService.AvoidMonsterResult avoidMonsterResult = VqsvFreeWorldEncounterProducer.renewAvoidMonsterEffect(scene);
                if (avoidMonsterResult.outcome == PanelDecisionService.AvoidMonsterOutcome.APPLIED) {
                    scene.session.story.trace().add("PC_QOL item13 expiry renewal applied route=" + this.expiryRoute + " inventory=" + avoidMonsterResult.inventoryBefore + "->" + avoidMonsterResult.inventoryAfter + " ticks=" + avoidMonsterResult.ticksBefore + "->" + avoidMonsterResult.ticksAfter + " rewardStack=" + avoidMonsterResult.rewardStackBefore + "->" + avoidMonsterResult.rewardStackAfter);
                    this.resumeWorld(scene, "renewal-applied");
                    return false;
                }
                scene.text = TextBox.taskTip(avoidMonsterResult.outcome == PanelDecisionService.AvoidMonsterOutcome.MISSING_ITEM ? "B\u1ea1n \u0111\u00e3 h\u1ebft T\u1ecb Qu\u00e1i Ho\u00e0n \u0111\u1ec3 s\u1eed d\u1ee5ng." : "N\u01a1i n\u00e0y kh\u00f4ng c\u00e1ch n\u00e0o s\u1eed d\u1ee5ng tr\u00e1nh qu\u00e1i ho\u00e0n");
                this.phase = 5;
                scene.session.story.trace().add("PC_QOL item13 expiry renewal not applied route=" + this.expiryRoute + " outcome=" + String.valueOf((Object)avoidMonsterResult.outcome));
                return false;
            }
            return false;
        }

        private void resumeWorld(VqsvGameRuntime.Scene scene, String string) {
            scene.choice = null;
            scene.session.runtime.activity = this.resumeActivity;
            scene.worldUi.visible = true;
            scene.player.visible = true;
            VqsvFreeWorldRuntime.stopPlayerForSourceEvent(scene);
            scene.session.story.trace().add("PC_QOL item13 expiry prompt finish route=" + this.expiryRoute + " outcome=" + string + " ticks=" + scene.session.progression.avoidMonsterTicks + " inventory=" + BAG_ENGINE.count(scene.session.inventory.bagItems, 13));
        }
    }
}

