/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import vqsv.core.GameConfig;
import vqsv.game.Actor;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.NguyenMocC4RaceStoryData;
import vqsv.game.SourceWorldPanelOpen;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.game.VqsvSourceOps;
import vqsv.gameplay.RepeatableEconomyService;
import vqsv.gameplay.WorldRealtimeClock;
import vqsv.resource.AssetPaths;
import vqsv.resource.ImageLoader;
import vqsv.ui.text.TextBox;
import vqsv.world.WorldResumeMode;

final class NguyenMocC4RaceRuntime
implements Blocking,
SourceWorldPanelOpen {
    private static final int SCENE = 3;
    private static final int ROOM = 7;
    private static final int EXIT_ACTOR = 39;
    private static final int JILL = 40;
    private static final int FIRST_GROUP = 0;
    private static final int FIRST_OBSTACLE = 2;
    private static final int LAST_OBSTACLE = 9;
    private static final RepeatableEconomyService ECONOMY = new RepeatableEconomyService();
    private static final int MAX_ATTEMPTS = 5;
    private static final int COUNTDOWN_START = 4;
    private static final int COUNTDOWN_STEP_TICKS = 10;
    private static final int COUNTDOWN_START_TICK = 41;
    private static final BufferedImage[] COUNTDOWN_IMAGES = NguyenMocC4RaceRuntime.loadCountdownImages();
    private Blocking event;
    private boolean entered;

    NguyenMocC4RaceRuntime() {
    }

    boolean owns(VqsvGameRuntime.Scene scene) {
        return NguyenMocC4RaceRuntime.inRaceRoom(scene);
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        RepeatableEconomyService.WindowStatus windowStatus;
        if (!this.entered) {
            this.entered = true;
            windowStatus = NguyenMocC4RaceRuntime.syncRaceWindow(scene);
            scene.session.world.resumeMode = WorldResumeMode.SCENE2_ROOM1_FREE_WORLD;
            scene.session.story.trace().add("PORTED source NMC-C4-G3 race runtime active scene=3 room=7 attempts=" + windowStatus.usedCount + " opcode76=locked scene4=locked");
        }
        NguyenMocC4RaceRuntime.tickObstacleAnimations(scene);
        if (this.event != null) {
            if (this.event.tick(scene)) {
                this.event = null;
            }
            return false;
        }
        if (scene.session.runtime.nguyenMocRaceActive && scene.playerIntersectsSourceRect(208, 96, 64, 16)) {
            scene.stopPlayerForSourceEvent();
            this.event = new FinishFlow();
            return false;
        }
        if (scene.actorActivationRequested(40)) {
            scene.consumeActorActivation();
            NguyenMocC4RaceRuntime.prepareNpcEvent(scene, 40);
            windowStatus = NguyenMocC4RaceRuntime.syncRaceWindow(scene);
            this.event = scene.session.story.eventState.sourceEventStateComplete(3, 7, 0) && !windowStatus.available ? new LimitFlow() : new StartFlow(!scene.session.story.eventState.sourceEventStateComplete(3, 7, 0));
            return false;
        }
        if (scene.trySourceTransition(39, 0, 3, 6, 8)) {
            return false;
        }
        NguyenMocC4RaceRuntime.activateTouchedObstacle(scene);
        scene.tickFreeWorldPlayer();
        if (scene.session.runtime.nguyenMocRaceActive && scene.playerIntersectsSourceRect(208, 96, 64, 16)) {
            scene.stopPlayerForSourceEvent();
            this.event = new FinishFlow();
            return false;
        }
        return scene.trySourceTransition(39, 0, 3, 6, 8);
    }

    static boolean blocksPanel(VqsvGameRuntime.Scene scene) {
        return NguyenMocC4RaceRuntime.inRaceRoom(scene) && (scene.session.runtime.nguyenMocRaceActive || scene.session.runtime.nguyenMocRaceCountdownValue > 0);
    }

    static void onRoomReplacement(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (NguyenMocC4RaceRuntime.inRaceRoom(scene) && (n != 3 || n2 != 7)) {
            NguyenMocC4RaceRuntime.cancelAttempt(scene, "room-replacement target=[" + n + "," + n2 + "]");
        }
    }

    static void reconcileRoomEntry(VqsvGameRuntime.Scene scene) {
        if (!NguyenMocC4RaceRuntime.inRaceRoom(scene)) {
            return;
        }
        NguyenMocC4RaceRuntime.cancelAttempt(scene, "room-entry-reconcile");
        NguyenMocC4RaceRuntime.resetObstacles(scene);
    }

    static void resetAfterSaveRestore(VqsvGameRuntime.Scene scene) {
        NguyenMocC4RaceRuntime.cancelAttempt(scene, "save-restore transient reset");
        if (NguyenMocC4RaceRuntime.inRaceRoom(scene)) {
            NguyenMocC4RaceRuntime.resetObstacles(scene);
        }
    }

    static void renderOverlay(VqsvGameRuntime.Scene scene, Graphics2D graphics2D) {
        if (!NguyenMocC4RaceRuntime.inRaceRoom(scene) || scene.session.runtime.battleOverlayTicks > 0) {
            return;
        }
        int n = scene.session.runtime.nguyenMocRaceCountdownValue;
        if (n > 0 && n <= COUNTDOWN_IMAGES.length) {
            BufferedImage bufferedImage = COUNTDOWN_IMAGES[n - 1];
            graphics2D.drawImage((Image)bufferedImage, 120 - bufferedImage.getWidth() / 2, 160 - bufferedImage.getHeight() / 2, null);
            return;
        }
        if (scene.session.runtime.nguyenMocRaceActive && scene.session.runtime.nguyenMocRaceStartMillis > 0L) {
            String string = NguyenMocC4RaceRuntime.formatElapsed(System.currentTimeMillis() - scene.session.runtime.nguyenMocRaceStartMillis);
            scene.font.drawTaggedLine(graphics2D, string, 10, 40, string.length(), 896);
        }
    }

    static int rewardTierForElapsed(long l) {
        long l2 = Math.max(0L, l) / 1000L;
        if (l2 <= 60L) {
            return 0;
        }
        if (l2 <= 65L) {
            return 1;
        }
        if (l2 <= 130L) {
            return 2;
        }
        if (l2 <= 200L) {
            return 3;
        }
        return 4;
    }

    private static RepeatableEconomyService.WindowStatus syncRaceWindow(VqsvGameRuntime.Scene scene) {
        RepeatableEconomyService.WindowStatus windowStatus = ECONOMY.windowStatus(scene.session.progression.nguyenMocRaceWindowStartEpochMillis, scene.session.progression.nguyenMocRaceAttemptCount, 5, WorldRealtimeClock.nowMillis());
        scene.session.progression.nguyenMocRaceWindowStartEpochMillis = windowStatus.windowStartEpochMillis;
        scene.session.progression.nguyenMocRaceAttemptCount = windowStatus.usedCount;
        return windowStatus;
    }

    static String formatElapsed(long l) {
        long l2 = Math.max(0L, l);
        long l3 = l2 % 1000L;
        long l4 = l2 / 1000L;
        long l5 = l4 % 60L;
        long l6 = l4 / 60L;
        return l6 + "'" + (l5 < 10L ? "0" : "") + l5 + "\"" + (l3 < 10L ? "00" : (l3 < 100L ? "0" : "")) + l3;
    }

    private static void activateTouchedObstacle(VqsvGameRuntime.Scene scene) {
        if (!scene.session.runtime.nguyenMocRaceActive) {
            return;
        }
        int n = NguyenMocC4RaceRuntime.requestedDirection(scene);
        if (n < 0) {
            return;
        }
        scene.player.direction = n;
        for (int i = 2; i <= 9; ++i) {
            Actor actor = NguyenMocC4RaceRuntime.actor(scene, i);
            if (actor == null || actor.sourceObstacleCleared || !scene.playerInteractsActorSourceMask(i)) continue;
            actor.sourceObstacleCleared = true;
            actor.consumeCycleComplete();
            actor.applyMode(1);
            scene.session.story.trace().add("PORTED source scene3 room7 behavior7 obstacle contact actor=" + i + " state=0->1");
            break;
        }
    }

    private static void tickObstacleAnimations(VqsvGameRuntime.Scene scene) {
        if (!NguyenMocC4RaceRuntime.inRaceRoom(scene)) {
            return;
        }
        for (int i = 2; i <= 9; ++i) {
            Actor actor = NguyenMocC4RaceRuntime.actor(scene, i);
            if (actor == null || !actor.sourceObstacleCleared || actor.appliedMode != 1 || !actor.consumeCycleComplete()) continue;
            actor.applyMode(2);
            scene.session.story.trace().add("PORTED source scene3 room7 behavior7 obstacle animation actor=" + i + " state=1->2");
        }
    }

    private static void resetObstacles(VqsvGameRuntime.Scene scene) {
        for (int i = 2; i <= 9; ++i) {
            Actor actor = NguyenMocC4RaceRuntime.actor(scene, i);
            if (actor == null) continue;
            actor.sourceObstacleCleared = false;
            actor.consumeCycleComplete();
            actor.applyMode(0);
        }
        scene.session.story.trace().add("PORTED source scene3 room7 op60 actors=[2,3,4,5,6,7,8,9] states=0 transient-only");
    }

    private static void beginCountdown(VqsvGameRuntime.Scene scene) {
        scene.session.runtime.nguyenMocRaceActive = false;
        scene.session.runtime.nguyenMocRaceStartMillis = 0L;
        scene.session.runtime.nguyenMocRaceCountdownValue = 4;
        scene.session.runtime.nguyenMocRaceCountdownTicks = 0;
        scene.session.story.trace().add("PORTED source scene3 room7 op80[0] countdown=4 exactTextures=down0-down3");
    }

    private static boolean advanceCountdown(VqsvGameRuntime.Scene scene) {
        int n = ++scene.session.runtime.nguyenMocRaceCountdownTicks;
        if (scene.session.runtime.nguyenMocRaceCountdownValue > 0 && n % 10 == 0) {
            --scene.session.runtime.nguyenMocRaceCountdownValue;
        }
        if (n < 41) {
            return false;
        }
        scene.session.runtime.nguyenMocRaceCountdownValue = 0;
        scene.session.runtime.nguyenMocRaceCountdownTicks = 0;
        scene.session.runtime.nguyenMocRaceStartMillis = System.currentTimeMillis();
        scene.session.runtime.nguyenMocRaceActive = true;
        scene.session.story.trace().add("PORTED source scene3 room7 op80[0] timer start tick=41 wallClock=" + scene.session.runtime.nguyenMocRaceStartMillis);
        return true;
    }

    private static long stopTimer(VqsvGameRuntime.Scene scene) {
        long l = System.currentTimeMillis();
        long l2 = scene.session.runtime.nguyenMocRaceStartMillis <= 0L ? 0L : l - scene.session.runtime.nguyenMocRaceStartMillis;
        scene.session.runtime.nguyenMocRaceActive = false;
        scene.session.runtime.nguyenMocRaceStartMillis = 0L;
        scene.session.runtime.nguyenMocRaceCountdownValue = 0;
        scene.session.runtime.nguyenMocRaceCountdownTicks = 0;
        return Math.max(0L, l2);
    }

    private static void cancelAttempt(VqsvGameRuntime.Scene scene, String string) {
        boolean bl = scene.session.runtime.nguyenMocRaceActive || scene.session.runtime.nguyenMocRaceCountdownValue > 0 || scene.session.runtime.nguyenMocRaceStartMillis > 0L;
        scene.session.runtime.nguyenMocRaceActive = false;
        scene.session.runtime.nguyenMocRaceCountdownValue = 0;
        scene.session.runtime.nguyenMocRaceCountdownTicks = 0;
        scene.session.runtime.nguyenMocRaceStartMillis = 0L;
        if (bl) {
            scene.session.story.trace().add("PORTED source scene3 room7 transient race canceled " + string + " no reward/no attempt increment");
        }
    }

    private static void completeFirstVisit(VqsvGameRuntime.Scene scene, String string) {
        if (!scene.session.story.eventState.sourceEventStateComplete(3, 7, 0)) {
            scene.session.story.eventState.op14CompleteEvent(3, 7, 0);
            scene.session.story.trace().add("PORTED source scene3 room7 group0 op14 " + string);
        }
    }

    private static void prepareNpcEvent(VqsvGameRuntime.Scene scene, int n) {
        scene.stopPlayerForSourceEvent();
        scene.session.world.worldEventActor = n;
        Actor actor = NguyenMocC4RaceRuntime.actor(scene, n);
        if (actor == null || actor.spriteIndex > 85) {
            return;
        }
        switch (scene.player.direction) {
            case 0: {
                actor.direction = 2;
                break;
            }
            case 2: {
                actor.direction = 0;
                break;
            }
            case 1: {
                actor.direction = 3;
                break;
            }
            case 3: {
                actor.direction = 1;
                break;
            }
        }
        actor.applyMode(0);
    }

    private static void showJill(VqsvGameRuntime.Scene scene, String string) {
        scene.text = TextBox.dialog(scene.font, "Jill", string, 0, -1);
    }

    private static Actor actor(VqsvGameRuntime.Scene scene, int n) {
        return n < 0 || n >= scene.actors.length ? null : scene.actors[n];
    }

    private static boolean inRaceRoom(VqsvGameRuntime.Scene scene) {
        return scene.session.world.currentSceneId == 3 && scene.session.world.currentRoomIndex == 7;
    }

    private static int requestedDirection(VqsvGameRuntime.Scene scene) {
        if (scene.keyUp) {
            return 2;
        }
        if (scene.keyDown) {
            return 0;
        }
        if (scene.keyLeft) {
            return 3;
        }
        if (scene.keyRight) {
            return 1;
        }
        return -1;
    }

    private static BufferedImage[] loadCountdownImages() {
        AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
        ImageLoader imageLoader = new ImageLoader(assetPaths);
        BufferedImage[] bufferedImageArray = new BufferedImage[4];
        for (int i = 0; i < bufferedImageArray.length; ++i) {
            bufferedImageArray[i] = imageLoader.load(assetPaths.texDecodedPng("down" + i));
        }
        return bufferedImageArray;
    }

    private static final class FinishFlow
    implements Blocking {
        private int phase;
        private Blocking wait;

        private FinishFlow() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    long l = NguyenMocC4RaceRuntime.stopTimer(scene);
                    int n = NguyenMocC4RaceRuntime.rewardTierForElapsed(l);
                    FinishFlow.applyReward(scene, n);
                    if (scene.text != null) {
                        this.wait = VqsvSceneScriptSupport.waitForText();
                    }
                    scene.session.story.trace().add("PORTED source scene3 room7 op80[1] elapsedMs=" + l + " tier=" + n);
                    this.phase = 1;
                    return false;
                }
                case 1: {
                    this.wait = scene.op9SourceEffect("NMC-C4-G3 race finish fade-out", 2, 0, 0, 0, 0, 0);
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    scene.setPlayerPositionApprox(240, 48);
                    scene.player.direction = 0;
                    scene.player.applyMode(0);
                    this.wait = scene.op9SourceEffect("NMC-C4-G3 race finish fade-in", 1, 0, 0, 0, 0, 0);
                    this.phase = 3;
                    return false;
                }
            }
            return true;
        }

        private static void applyReward(VqsvGameRuntime.Scene scene, int n) {
            RepeatableEconomyService.RaceReward raceReward = ECONOMY.raceReward(n, scene.session.progression.nguyenMocRacePetRewardClaimed);
            switch (raceReward.kind) {
                case UNIQUE_PET: {
                    int n2 = VqsvSourceOps.op36PetReward(scene, "scene3 room7 race", 54, 5, -1, 2, 30, 45);
                    scene.session.progression.nguyenMocRacePetRewardClaimed = true;
                    scene.text = TextBox.openBox(n2 == 0 ? "\u0110\u1ea1t \u0111\u01b0\u1ee3c #2L\u1ee5c h\u00e0nh \u0111i\u1ec3u" : (n2 == 1 ? "\u0110\u1ea1t \u0111\u01b0\u1ee3c #2L\u1ee5c h\u00e0nh \u0111i\u1ec3u#0 ba l\u00f4 \u0111\u00e3 \u0111\u1ee7, \u0111\u00e3 \u0111\u1ec3 v\u00e0o ng\u00e2n h\u00e0ng" : "Kh\u00f4ng c\u00f3 kh\u00f4ng gian, \u0111\u00e3 ph\u00f3ng sinh"));
                    break;
                }
                case MONEY: {
                    scene.op31CurrencyReward(0, 0, raceReward.money);
                    scene.text = TextBox.openBox("Th\u01b0\u1edfng " + raceReward.money + " kim");
                    break;
                }
                default: {
                    scene.text = null;
                }
            }
        }
    }

    private static final class LimitFlow
    implements Blocking {
        private Blocking wait;
        private boolean shown;

        private LimitFlow() {
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (!this.shown) {
                this.shown = true;
                NguyenMocC4RaceRuntime.showJill(scene, "\u0110\u00e3 \u0111\u1ea1t m\u1ee9c gi\u1edbi h\u1ea1n trong h\u00f4m nay, kh\u00f4ng th\u1ec3 ti\u1ebfp t\u1ee5c tham gia!");
                this.wait = VqsvSceneScriptSupport.waitForText();
                return false;
            }
            return this.wait == null || this.wait.tick(scene);
        }
    }

    private static final class StartFlow
    implements Blocking {
        private final boolean first;
        private final MenuInput menu = new MenuInput();
        private int phase;
        private Blocking wait;

        private StartFlow(boolean bl) {
            this.first = bl;
        }

        @Override
        public boolean tick(VqsvGameRuntime.Scene scene) {
            if (this.wait != null) {
                if (!this.wait.tick(scene)) {
                    return false;
                }
                this.wait = null;
                return false;
            }
            switch (this.phase) {
                case 0: {
                    if (this.first) {
                        NguyenMocC4RaceRuntime.showJill(scene, "\u1ed4n ch\u1ee9, n\u01a1i n\u00e0y l\u00e0 \u0111\u1ea5u tr\u01b0\u1eddng L\u1ee5c H\u00e0nh \u0110i\u1ec3u, lu\u1eadt c\u1ee7a tr\u00f2 ch\u01a1i ch\u00ednh l\u00e0 t\u00ednh th\u1eddi gian thi ch\u1ea1y ~ n\u1ebfu trong th\u1eddi gian quy \u0111\u1ecbnh \u0111\u1ebfn \u0111\u01b0\u1ee3c \u0111\u00edch, s\u1ebd nh\u1eadn \u0111\u01b0\u1ee3c ph\u1ea7n th\u01b0\u1edfng ~ B\u1eaft \u0111\u1ea7u ch\u1ee9?");
                        this.phase = 2;
                    } else {
                        RepeatableEconomyService.WindowStatus windowStatus = NguyenMocC4RaceRuntime.syncRaceWindow(scene);
                        NguyenMocC4RaceRuntime.showJill(scene, String.format("Ng\u01b0\u01a1i \u0111\u00e3 ch\u1ea1y %s l\u1ea7n, th\u1eddi gian c\u00f2n l\u1ea1i %s.", windowStatus.usedCount, windowStatus.remainingUses()));
                        this.phase = 1;
                    }
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    return false;
                }
                case 1: {
                    NguyenMocC4RaceRuntime.showJill(scene, "T\u1ed1t, n\u01a1i n\u00e0y l\u00e0 \u0111\u1ea5u tr\u01b0\u1eddng thi L\u1ee5c H\u00e0nh \u0110i\u1ec3u. Mu\u1ed1n b\u1eaft \u0111\u1ea7u ch\u01a1i ch\u1ee9?");
                    this.wait = VqsvSceneScriptSupport.waitForText();
                    this.phase = 2;
                    return false;
                }
                case 2: {
                    this.menu.open(scene, this.first ? NguyenMocC4RaceStoryData.FIRST_MAIN_OPTIONS : NguyenMocC4RaceStoryData.REPEAT_MAIN_OPTIONS);
                    this.phase = 3;
                    return false;
                }
                case 3: {
                    Integer n = this.menu.poll(scene);
                    if (n == null) {
                        return false;
                    }
                    if (n == 0) {
                        NguyenMocC4RaceRuntime.showJill(scene, "Ph\u00ed tham gia 500 kim ti\u1ec1n, mu\u1ed1n b\u1eaft \u0111\u1ea7u tr\u1eadn \u0111\u1ea5u ch\u1ee9?");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        this.phase = 4;
                    } else if (n == 1) {
                        this.phase = 6;
                    } else {
                        if (this.first) {
                            NguyenMocC4RaceRuntime.completeFirstVisit(scene, "first menu exit");
                        }
                        return true;
                    }
                    return false;
                }
                case 4: {
                    this.menu.open(scene, NguyenMocC4RaceStoryData.ACCEPT_OPTIONS);
                    this.phase = 5;
                    return false;
                }
                case 5: {
                    Integer n = this.menu.poll(scene);
                    if (n == null) {
                        return false;
                    }
                    if (n != 0) {
                        if (this.first) {
                            NguyenMocC4RaceRuntime.completeFirstVisit(scene, "fee rejected");
                        }
                        return true;
                    }
                    RepeatableEconomyService.WindowStatus windowStatus = NguyenMocC4RaceRuntime.syncRaceWindow(scene);
                    if (!windowStatus.available) {
                        NguyenMocC4RaceRuntime.showJill(scene, "\u0110\u00e3 \u0111\u1ea1t m\u1ee9c gi\u1edbi h\u1ea1n trong h\u00f4m nay, kh\u00f4ng th\u1ec3 ti\u1ebfp t\u1ee5c tham gia!");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        this.phase = 12;
                        return false;
                    }
                    if (!VqsvSourceOps.sourceCanPay(scene, 0, 500)) {
                        scene.text = TextBox.msgWarm("Kh\u00f4ng \u0111\u1ee7 500 kim ti\u1ec1n \u0111\u1ec3 tham gia.", "Ti\u1ebfp t\u1ee5c");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        this.phase = 12;
                        return false;
                    }
                    RepeatableEconomyService.WindowStatus windowStatus2 = ECONOMY.recordStart(windowStatus);
                    scene.session.progression.nguyenMocRaceWindowStartEpochMillis = windowStatus2.windowStartEpochMillis;
                    scene.session.progression.nguyenMocRaceAttemptCount = windowStatus2.usedCount;
                    this.wait = scene.op31CurrencyReward(1, 0, 500);
                    this.phase = 8;
                    return false;
                }
                case 6: {
                    this.menu.open(scene, this.first ? NguyenMocC4RaceStoryData.FIRST_RULE_OPTIONS : NguyenMocC4RaceStoryData.REPEAT_RULE_OPTIONS);
                    this.phase = 7;
                    return false;
                }
                case 7: {
                    Integer n = this.menu.poll(scene);
                    if (n == null) {
                        return false;
                    }
                    if (n == 0) {
                        NguyenMocC4RaceRuntime.showJill(scene, this.first ? "Lu\u1eadt ch\u01a1i n\u1eb1m tr\u1ecdn trong m\u1ed9t v\u00f2ng tr\u00f2n, ng\u01b0\u1eddi ch\u01a1i ph\u1ea3i v\u1ec1 \u0111\u00edch trong th\u1eddi gian quy \u0111\u1ecbnh v\u00e0 tho\u00e1t kh\u1ecfi nh\u1eefng ch\u01b0\u1edbng ng\u1ea1i v\u1eadt ng\u1eabu nhi\u00ean g\u1eb7p ph\u1ea3i. M\u1ed9t khi \u0111\u00e3 ch\u01a1i kh\u00f4ng th\u1ec3 d\u1eebng, c\u0169ng kh\u00f4ng ch\u1ea1y \u0111\u01b0\u1ee3c." : "Lu\u1eadt ch\u01a1i n\u1eb1m g\u1ecdn trong m\u1ed9t v\u00f2ng tr\u00f2n. K\u1ebb v\u1ec1 \u0111\u00edch tr\u01b0\u1edbc trong th\u1eddi gian quy \u0111\u1ecbnh l\u00e0 th\u1eafng cu\u1ed9c. C\u1ea7n v\u01b0\u1ee3t qua c\u00e1c tr\u1edf ng\u1ea1i ng\u1eabu nhi\u00ean. M\u1ed9t khi \u0111\u00e3 b\u1eaft \u0111\u1ea7u th\u00ec kh\u00f4ng th\u1ec3 t\u1ea1m d\u1eebng, c\u0169ng kh\u00f4ng th\u1ec3 ch\u1ea1y tr\u1ed1n \u0111\u01b0\u1ee3c.");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        this.phase = 6;
                    } else if (n == 1) {
                        NguyenMocC4RaceRuntime.showJill(scene, this.first ? "Chi\u1ebfn th\u1eafng trong v\u00f2ng 200 gi\u00e2y c\u00f3 th\u1ec3 \u0111\u1ea1t \u0111\u01b0\u1ee3c Tam \u0111\u1eb3ng th\u01b0\u1edfng 600 kim ti\u1ec1n. 130 gi\u00e2y \u0111\u1ea1t Nh\u1ecb \u0111\u1eb3ng, 750 kim ti\u1ec1n. 70 gi\u00e2y \u0111\u1ea1t Nh\u1ea5t \u0111\u1eb3ng th\u01b0\u1edfng 1000 kim ti\u1ec1n. 65 gi\u00e2y s\u1ebd \u0111\u1ea1t \u0111\u01b0\u1ee3c gi\u1ea3i th\u01b0\u1edfng th\u1ea7n b\u00ed!" : "Chi\u1ebfn th\u1eafng trong 200 gi\u00e2y \u0111\u1ea1t \u0111\u01b0\u1ee3c Tam \u0111\u1eb3ng th\u01b0\u1edfng 600 kim ti\u1ec1n. 130 gi\u00e2y \u0111\u1ea1t Nh\u1ecb \u0111\u1eb3ng, 750 kim ti\u1ec1n. 70 gi\u00e2y \u0111\u1ea1t Nh\u1ea5t \u0111\u1eb3ng, 1000 kim ti\u1ec1n. 65 gi\u00e2y c\u00f3 th\u1ec3 \u0111\u1ea1t \u0111\u01b0\u1ee3c gi\u1ea3i th\u01b0\u1edfng th\u1ea7n b\u00ed!");
                        this.wait = VqsvSceneScriptSupport.waitForText();
                        this.phase = 6;
                    } else {
                        this.phase = 2;
                    }
                    return false;
                }
                case 8: {
                    this.wait = scene.op9SourceEffect("NMC-C4-G3 race start fade-out", 2, 0, 0, 0, 0, 0);
                    this.phase = 9;
                    return false;
                }
                case 9: {
                    scene.setPlayerPositionApprox(128, 72);
                    scene.player.direction = 3;
                    scene.player.applyMode(0);
                    NguyenMocC4RaceRuntime.resetObstacles(scene);
                    this.wait = scene.op9SourceEffect("NMC-C4-G3 race start fade-in", 1, 0, 0, 0, 0, 0);
                    this.phase = 10;
                    return false;
                }
                case 10: {
                    NguyenMocC4RaceRuntime.beginCountdown(scene);
                    this.phase = 11;
                    return false;
                }
                case 11: {
                    if (!NguyenMocC4RaceRuntime.advanceCountdown(scene)) {
                        return false;
                    }
                    if (this.first) {
                        NguyenMocC4RaceRuntime.completeFirstVisit(scene, "race timer started");
                    }
                    return true;
                }
                case 12: {
                    return true;
                }
            }
            return true;
        }
    }

    private static final class MenuInput {
        private boolean up;
        private boolean down;
        private boolean left;
        private boolean right;

        private MenuInput() {
        }

        void open(VqsvGameRuntime.Scene scene, String[] stringArray) {
            this.up = scene.keyUp;
            this.down = scene.keyDown;
            this.left = scene.keyLeft;
            this.right = scene.keyRight;
            scene.choice = ChoiceBox.optionUi(0, stringArray);
        }

        Integer poll(VqsvGameRuntime.Scene scene) {
            if (scene.choice == null) {
                return null;
            }
            if (scene.keyUp && !this.up || scene.keyLeft && !this.left) {
                scene.choice.move(-1);
            }
            if (scene.keyDown && !this.down || scene.keyRight && !this.right) {
                scene.choice.move(1);
            }
            this.up = scene.keyUp;
            this.down = scene.keyDown;
            this.left = scene.keyLeft;
            this.right = scene.keyRight;
            if (scene.keyBack) {
                scene.keyBack = false;
                scene.choice = null;
                return -1;
            }
            if (!scene.consumeConfirm()) {
                return null;
            }
            int n = scene.choice.selectedIndex();
            scene.choice = null;
            return n;
        }
    }
}

