/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.game.NiemThoEggQuestProgress;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.pet.PetState;
import vqsv.quest.BranchTask;
import vqsv.quest.QuestEngine;
import vqsv.quest.QuestMarker;

final class VqsvBranchQuestRuntime {
    private static final QuestEngine QUEST_ENGINE = new QuestEngine();
    private final List<BranchTask> tasks;
    private final List<QuestMarker> markers;

    VqsvBranchQuestRuntime(List<BranchTask> list, List<QuestMarker> list2) {
        this.tasks = list;
        this.markers = list2;
    }

    int size() {
        return this.tasks.size();
    }

    void accept(VqsvGameRuntime.Scene scene, int n) {
        int n2 = this.status(n);
        this.unlockOrUpdate(scene, n, 1);
        if (n == 6 && n2 != 1) {
            NiemThoEggQuestProgress.onAccepted(scene);
        }
        scene.session.story.trace().add("PORTED source game.e opcode49 accepted branch task F[H]=[" + n + ",1] H=" + this.tasks.size());
    }

    void unlockOrUpdate(VqsvGameRuntime.Scene scene, int n, int n2) {
        this.traceMutation(scene, QUEST_ENGINE.unlockOrUpdate(this.tasks, n, n2));
    }

    void complete(VqsvGameRuntime.Scene scene, int n) {
        QuestEngine.TaskMutation taskMutation = QUEST_ENGINE.complete(this.tasks, n);
        if (n == 6) {
            NiemThoEggQuestProgress.onCompleted(scene);
        }
        if (taskMutation.type == QuestEngine.TaskMutationType.COMPLETED_EXISTING) {
            scene.session.story.trace().add("PORTED/PARTIAL source game.e.m(" + n + ") branch task complete status=3");
            return;
        }
        scene.session.story.trace().add("PORTED/PARTIAL source game.e.F[H] branch task add taskId=" + n + " status=3 H=" + taskMutation.taskCount);
        scene.session.story.trace().add("PORTED/PARTIAL source game.e.m(" + n + ") complete added missing branch task");
    }

    int status(int n) {
        return QUEST_ENGINE.status(this.tasks, n);
    }

    void refreshBqTaskMarkers(VqsvGameRuntime.Scene scene) {
        this.markers.clear();
        int n = scene.session.world.currentSceneId;
        int n2 = scene.session.world.currentRoomIndex;
        int n3 = this.status(0);
        int n4 = this.status(1);
        int n5 = this.status(2);
        boolean bl = n == 1 && n2 == 0 && n3 == 3 && scene.session.story.eventState.sourceEventStateComplete(1, 0, 8);
        boolean bl2 = n == 1 && n2 == 0 && n3 != 3 && n3 != 1 && (scene.session.story.eventState.sourceEventStateComplete(1, 0, 6) || scene.session.story.eventState.sourceEventStateComplete(1, 0, 2) || scene.session.story.eventState.sourceEventStateComplete(1, 0, 3));
        boolean bl3 = n == 2 && n2 == 1 && n4 == 1 && scene.sourcePetRecordObtained(4, 68);
        boolean bl4 = n == 2 && n2 == 1 && n4 == 3 && scene.session.story.eventState.sourceEventStateComplete(2, 1, 6);
        boolean bl5 = n == 2 && n2 == 1 && scene.session.story.eventState.sourceEventStateComplete(2, 1, 7);
        boolean bl6 = n == 1 && n2 == 0 && n3 == 1 && scene.sourcePetRecordObtained(1, 23);
        QuestEngine.MarkerDecision markerDecision = QUEST_ENGINE.decideMarker(new QuestEngine.MarkerInput(n, n2, n3, n4, n5, bl, bl2, bl4, bl5, bl6, bl3));
        if (markerDecision.marker != null) {
            this.markers.add(markerDecision.marker);
        }
        this.appendBichThuyHubMarker(scene, n, n2);
        this.appendNguyenMocHubMarkers(scene, n, n2);
        this.appendNguyenMocDockMarker(scene, n, n2);
        this.appendNiemThoSentaMarker(scene, n, n2);
        this.appendNiemThoC2Markers(scene, n, n2);
        this.appendNiemThoC4Marker(scene, n, n2);
        this.appendHacThachC2Marker(scene, n, n2);
        this.appendHacThachC3Marker(scene, n, n2);
        this.appendBlcC1Markers(scene, n, n2);
        this.appendBlcC3Markers(scene, n, n2);
        this.appendSc8C1Markers(scene, n, n2);
        this.traceMarkerDecision(scene, markerDecision, n, n2, n4, n5);
    }

    private void appendSc8C1Markers(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n != 8 || n2 != 0 || !scene.session.story.eventState.sourceEventStateInactive(8, 0, 4)) {
            return;
        }
        if (this.status(28) < 0 && !scene.session.story.eventState.sourceEventStateComplete(8, 0, 0)) {
            this.markers.add(new QuestMarker(26, 7, "source SC8 task28 offer"));
        } else if (this.status(28) == 1 && !scene.session.story.eventState.sourceEventStateComplete(8, 0, 1)) {
            this.markers.add(new QuestMarker(26, scene.session.story.eventState.sourceEventStateComplete(8, 4, 0) ? 1 : 15, "source SC8 task28 completion after 8:4:g0"));
        }
        if (scene.session.story.eventState.sourceEventStateComplete(8, 0, 1) && this.status(29) < 0 && !scene.session.story.eventState.sourceEventStateComplete(8, 0, 2)) {
            this.markers.add(new QuestMarker(27, 7, "source SC8 task29 offer"));
        } else if (this.status(29) == 1 && !scene.session.story.eventState.sourceEventStateComplete(8, 0, 3)) {
            this.markers.add(new QuestMarker(27, VqsvSourceOps.sourceCanRemoveItem(scene, 5, 20) ? 1 : 15, "source SC8 task29 completion"));
        }
    }

    private void appendBlcC3Markers(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n == 7 && n2 == 8 && this.status(26) == 1 && !scene.session.story.eventState.sourceEventStateComplete(7, 8, 0)) {
            this.markers.add(new QuestMarker(13, scene.session.world.sourceWorldFlags.contains(20) ? 1 : 15, "source BLC task26 completion"));
            return;
        }
        if (n != 7 || n2 != 10) {
            return;
        }
        if (this.status(23) < 0 && !scene.session.story.eventState.sourceEventStateComplete(7, 10, 0)) {
            this.markers.add(new QuestMarker(13, 7, "source BLC task23 offer"));
        } else if (this.status(23) == 1 && !scene.session.story.eventState.sourceEventStateComplete(7, 10, 1)) {
            this.markers.add(new QuestMarker(13, 1, "source BLC task23 completion"));
        }
    }

    private void appendBlcC1Markers(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n == 7 && n2 == 3) {
            QuestMarker questMarker = null;
            if (this.status(22) < 0 && !scene.session.story.eventState.sourceEventStateComplete(7, 3, 0)) {
                questMarker = new QuestMarker(22, 7, "source BLC task22 offer");
            } else if (this.status(22) == 1 && !scene.session.story.eventState.sourceEventStateComplete(7, 3, 1)) {
                questMarker = new QuestMarker(22, VqsvBranchQuestRuntime.blcTask22Ready(scene) ? 1 : 15, "source BLC task22 completion");
            }
            if (questMarker != null) {
                this.markers.add(questMarker);
            }
            return;
        }
        if (n == 7 && n2 == 6) {
            boolean bl;
            boolean bl2 = bl = this.status(24) < 0 && !scene.session.story.eventState.sourceEventStateComplete(7, 6, 0) || scene.session.story.eventState.sourceEventStateComplete(11, 3, 0) && this.status(25) < 0 && !scene.session.story.eventState.sourceEventStateComplete(7, 6, 1) || scene.session.story.eventState.sourceEventStateComplete(11, 3, 1) && this.status(26) < 0 && !scene.session.story.eventState.sourceEventStateComplete(7, 6, 2) || scene.session.story.eventState.sourceEventStateComplete(7, 8, 0) && this.status(27) < 0 && !scene.session.story.eventState.sourceEventStateComplete(7, 6, 3);
            if (bl) {
                this.markers.add(new QuestMarker(22, 7, "source BLC lucky-fruit offer"));
            }
            return;
        }
        if (n != 11 || n2 != 3) {
            return;
        }
        boolean bl = scene.session.world.sourceWorldFlags.contains(20);
        if (this.status(24) == 1 && !scene.session.story.eventState.sourceEventStateComplete(11, 3, 0)) {
            this.markers.add(new QuestMarker(16, bl ? 1 : 15, "source BLC task24 completion"));
        }
        if (this.status(25) == 1 && !scene.session.story.eventState.sourceEventStateComplete(11, 3, 1)) {
            this.markers.add(new QuestMarker(17, bl ? 1 : 15, "source BLC task25 completion"));
        }
        if (this.status(27) == 1 && !scene.session.story.eventState.sourceEventStateComplete(11, 3, 6)) {
            this.markers.add(new QuestMarker(23, bl ? 1 : 15, "source BLC task27 completion"));
        }
    }

    private static boolean blcTask22Ready(VqsvGameRuntime.Scene scene) {
        boolean[] blArray = new boolean[4];
        for (PetState petState : scene.session.pets.roster) {
            BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(petState.speciesId);
            if (battleSpeciesRow == null || battleSpeciesRow.element < 0 || battleSpeciesRow.element >= blArray.length) continue;
            blArray[battleSpeciesRow.element] = true;
        }
        for (Object object : (Object)blArray) {
            if (object != false) continue;
            return false;
        }
        return true;
    }

    private void appendHacThachC3Marker(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n != 5 || n2 != 5) {
            return;
        }
        QuestMarker questMarker = null;
        Object object = "none";
        if (this.status(20) == 1 && !scene.session.story.eventState.sourceEventStateComplete(5, 5, 0)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(11, 22, 1) && scene.session.world.sourceWorldFlags.contains(1);
            questMarker = new QuestMarker(13, bl ? 1 : 15, "source bqTask task20 completion");
            object = "task20-completion-ready=" + bl;
        } else if (scene.session.story.eventState.sourceEventStateComplete(5, 5, 0) && this.status(21) < 0 && !scene.session.story.eventState.sourceEventStateComplete(5, 5, 1)) {
            questMarker = new QuestMarker(13, 7, "source bqTask task21 offer");
            object = "task21-offer";
        } else if (this.status(21) == 1 && !scene.session.story.eventState.sourceEventStateComplete(5, 5, 2)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(5, 6, 0) && scene.session.world.sourceWorldFlags.contains(3);
            questMarker = new QuestMarker(13, bl ? 1 : 15, "source bqTask task21 completion");
            object = "task21-completion-ready=" + bl;
        }
        if (questMarker != null) {
            this.markers.add(questMarker);
        }
        scene.session.story.trace().add("PORTED source game.e.G HTC-C3 marker actor13=" + (questMarker == null ? -1 : questMarker.animation) + " owner=" + (String)object);
    }

    private void appendHacThachC2Marker(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n != 5 || n2 != 3) {
            return;
        }
        QuestMarker questMarker = null;
        Object object = "none";
        if (this.status(7) == 1 && !scene.session.story.eventState.sourceEventStateComplete(5, 3, 1)) {
            boolean bl = scene.session.world.sourceWorldFlags.contains(2);
            questMarker = new QuestMarker(53, bl ? 1 : 15, "source bqTask task7 completion");
            object = "task7-completion-ready=" + bl;
        } else if (scene.session.story.eventState.sourceEventStateComplete(5, 3, 1) && this.status(8) < 0 && !scene.session.story.eventState.sourceEventStateComplete(5, 3, 2)) {
            questMarker = new QuestMarker(53, 7, "source bqTask task8 offer");
            object = "task8-offer";
        }
        if (questMarker != null) {
            this.markers.add(questMarker);
        }
        scene.session.story.trace().add("PORTED source game.e.G HTC-C2 marker actor53=" + (questMarker == null ? -1 : questMarker.animation) + " owner=" + (String)object);
    }

    private void appendNiemThoC4Marker(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n != 4 || n2 != 12 || this.status(10) != 1 || scene.session.story.eventState.sourceEventStateComplete(4, 12, 0)) {
            return;
        }
        boolean bl = scene.session.story.eventState.sourceEventStateComplete(11, 19, 0) && scene.session.world.sourceWorldFlags.contains(7);
        this.markers.add(new QuestMarker(13, bl ? 1 : 15, "source bqTask task10 completion"));
        scene.session.story.trace().add("PORTED source game.e.G NTC-C4 task10 marker actor13=" + (bl ? 1 : 15) + " ready=" + bl);
    }

    private void appendNiemThoC2Markers(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n == 4 && n2 == 5) {
            this.appendNiemThoC2CityMarkers(scene);
            return;
        }
        QuestMarker questMarker = null;
        Object object = "none";
        if (n == 11 && n2 == 19 && this.status(10) < 0 && !scene.session.story.eventState.sourceEventStateComplete(11, 19, 0)) {
            questMarker = new QuestMarker(8, 7, "source bqTask task10 offer");
            object = "task10-offer";
        } else if (n == 11 && n2 == 21) {
            if (this.status(12) == 1 && !scene.session.story.eventState.sourceEventStateComplete(11, 21, 1)) {
                boolean bl = scene.session.story.eventState.sourceEventStateComplete(4, 5, 6) && scene.session.world.sourceWorldFlags.contains(13);
                questMarker = new QuestMarker(9, bl ? 1 : 15, "source bqTask task12 completion");
                object = "task12-completion-ready=" + bl;
            } else if (this.status(12) < 0 && !scene.session.story.eventState.sourceEventStateComplete(11, 21, 0)) {
                questMarker = new QuestMarker(9, 7, "source bqTask task12 offer");
                object = "task12-offer";
            }
        } else if (n == 11 && n2 == 22) {
            if (this.status(19) == 1 && !scene.session.story.eventState.sourceEventStateComplete(11, 22, 0)) {
                boolean bl = scene.session.story.eventState.sourceEventStateComplete(4, 5, 11) && scene.session.world.sourceWorldFlags.contains(12);
                questMarker = new QuestMarker(9, bl ? 1 : 15, "source bqTask task19 completion");
                object = "task19-completion-ready=" + bl;
            } else if (scene.session.story.eventState.sourceEventStateComplete(11, 22, 0) && this.status(20) < 0 && !scene.session.story.eventState.sourceEventStateComplete(11, 22, 1)) {
                questMarker = new QuestMarker(9, 7, "source bqTask task20 offer");
                object = "task20-offer";
            }
        }
        if (questMarker != null) {
            this.markers.add(questMarker);
        }
        if (n == 11 && n2 >= 18 && n2 <= 22) {
            scene.session.story.trace().add("PORTED source game.e.G NTC-C2 interior marker room=" + n2 + " actor=" + (questMarker == null ? -1 : questMarker.actorId) + " animation=" + (questMarker == null ? -1 : questMarker.animation) + " owner=" + (String)object);
        }
    }

    private void appendNiemThoC2CityMarkers(VqsvGameRuntime.Scene scene) {
        boolean bl;
        QuestMarker questMarker = null;
        QuestMarker questMarker2 = null;
        QuestMarker questMarker3 = null;
        QuestMarker questMarker4 = null;
        QuestMarker questMarker5 = null;
        if (this.status(4) == 1 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 0)) {
            questMarker = new QuestMarker(27, scene.sourcePetRecordObtained(2, 38) ? 1 : 15, "source bqTask task4 completion");
        } else if (scene.session.story.eventState.sourceEventStateComplete(4, 5, 0) && this.status(5) < 0 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 1)) {
            questMarker = new QuestMarker(27, 7, "source bqTask task5 offer");
        }
        if (this.status(5) == 1 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 2)) {
            questMarker2 = new QuestMarker(43, scene.session.story.eventState.sourceEventStateComplete(4, 5, 1) ? 1 : 15, "source bqTask task5 completion");
        } else if (scene.session.story.eventState.sourceEventStateComplete(4, 5, 2) && this.status(6) < 0 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 3)) {
            questMarker2 = new QuestMarker(43, 7, "source bqTask task6 offer");
        } else if (this.status(6) == 1 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 4)) {
            questMarker2 = new QuestMarker(43, NiemThoEggQuestProgress.isReady(scene) ? 1 : 15, "unified task16 successful egg hatch completion");
        } else if (scene.session.story.eventState.sourceEventStateComplete(4, 5, 4) && this.status(7) < 0 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 5)) {
            questMarker2 = new QuestMarker(43, 7, "source bqTask task7 offer");
        }
        if (this.status(17) < 0 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 7)) {
            questMarker3 = new QuestMarker(30, 7, "source bqTask task17 offer");
        } else if (this.status(17) == 1 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 9)) {
            bl = scene.session.story.eventState.sourceEventStateComplete(4, 5, 8) && scene.session.world.sourceWorldFlags.contains(14);
            questMarker3 = new QuestMarker(30, bl ? 1 : 15, "source bqTask task17 completion");
        }
        if (this.status(18) == 1 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 10)) {
            bl = scene.session.story.eventState.sourceEventStateComplete(3, 3, 7) && scene.session.world.sourceWorldFlags.contains(11);
            questMarker4 = new QuestMarker(32, bl ? 1 : 15, "source bqTask task18 completion");
        } else if (scene.session.story.eventState.sourceEventStateComplete(4, 5, 10) && this.status(19) < 0 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 11)) {
            questMarker4 = new QuestMarker(32, 7, "source bqTask task19 offer");
        }
        if (scene.session.story.mainTaskProgress == 19 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 17)) {
            questMarker5 = new QuestMarker(34, 7, "source main task19 Jones handoff");
        } else if (scene.session.story.mainTaskProgress == 20 && !scene.session.story.eventState.sourceEventStateComplete(4, 5, 18)) {
            questMarker5 = new QuestMarker(34, scene.sourcePetRecordObtained(1, 19) ? 1 : 15, "source main task20 Jones completion");
        }
        QuestMarker[] questMarkerArray = new QuestMarker[]{questMarker, questMarker2, questMarker3, questMarker4, questMarker5};
        int n = 0;
        for (QuestMarker questMarker6 : questMarkerArray) {
            if (questMarker6 == null) continue;
            this.markers.add(questMarker6);
            ++n;
        }
        scene.session.story.trace().add("PORTED source game.e.G NTC-C2 city markers=" + n);
    }

    private void appendNiemThoSentaMarker(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n != 4 || n2 != 2) {
            return;
        }
        QuestMarker questMarker = null;
        Object object = "none";
        if (this.status(3) == 1 && !scene.session.story.eventState.sourceEventStateComplete(4, 2, 0)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(3, 3, 2) && scene.session.world.sourceWorldFlags.contains(6);
            questMarker = new QuestMarker(10, bl ? 1 : 15, "source bqTask task3 completion");
            object = "task3-active-ready=" + bl;
        } else if (scene.session.story.eventState.sourceEventStateComplete(4, 2, 0) && this.status(4) < 0 && !scene.session.story.eventState.sourceEventStateComplete(4, 2, 1)) {
            questMarker = new QuestMarker(10, 7, "source bqTask task4 offer");
            object = "task4-offer";
        } else if (this.status(9) == 1 && !scene.session.story.eventState.sourceEventStateComplete(4, 2, 2)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(3, 3, 4);
            questMarker = new QuestMarker(10, bl ? 1 : 15, "source bqTask task9 completion");
            object = "task9-active-ready=" + bl;
        }
        if (questMarker != null) {
            this.markers.add(questMarker);
        }
        scene.session.story.trace().add("PORTED source game.e.G Niem Tho room2 marker actor10=" + (questMarker == null ? -1 : questMarker.animation) + " owner=" + (String)object);
    }

    private void appendNguyenMocDockMarker(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n != 3 || n2 != 6) {
            return;
        }
        QuestMarker questMarker = null;
        Object object = "none";
        int n3 = this.status(14);
        int n4 = this.status(15);
        if (n3 < 0 && !scene.session.story.eventState.sourceEventStateComplete(3, 6, 0)) {
            questMarker = new QuestMarker(25, 7, "source bqTask task14 offer");
            object = "task14-offer";
        } else if (n3 == 1 && !scene.session.story.eventState.sourceEventStateComplete(3, 6, 1)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(3, 6, 0) && scene.sourcePetRecordObtained(2, 39);
            questMarker = new QuestMarker(25, bl ? 1 : 15, "source bqTask task14 completion");
            object = "task14-active-ready=" + bl;
        } else if (n4 == 1 && !scene.session.story.eventState.sourceEventStateComplete(3, 6, 2)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(4, 7, 0);
            questMarker = new QuestMarker(25, bl ? 1 : 15, "source bqTask task15 completion");
            object = "task15-active-ready=" + bl;
        }
        if (questMarker != null) {
            this.markers.add(questMarker);
        }
        scene.session.story.trace().add("PORTED source game.e.G Nguyen Moc room6 marker actor25=" + (questMarker == null ? -1 : questMarker.animation) + " owner=" + (String)object);
    }

    private void appendNguyenMocHubMarkers(VqsvGameRuntime.Scene scene, int n, int n2) {
        QuestMarker questMarker;
        if (n != 3 || n2 != 3) {
            return;
        }
        QuestMarker questMarker2 = this.nguyenMocKateMarker(scene);
        if (questMarker2 != null) {
            this.markers.add(questMarker2);
        }
        if ((questMarker = this.nguyenMocArnoldMarker(scene)) != null) {
            this.markers.add(questMarker);
        }
        scene.session.story.trace().add("PORTED source game.e.G Nguyen Moc room3 markers Kate=" + (questMarker2 == null ? -1 : questMarker2.animation) + " Arnold=" + (questMarker == null ? -1 : questMarker.animation));
    }

    private QuestMarker nguyenMocKateMarker(VqsvGameRuntime.Scene scene) {
        if (this.status(2) == 1 && !scene.session.story.eventState.sourceEventStateComplete(3, 3, 1)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(2, 1, 7) && scene.sourcePetRecordObtained(1, 24);
            return new QuestMarker(51, bl ? 1 : 15, "source bqTask task2 completion");
        }
        if (this.status(8) == 1 && !scene.session.story.eventState.sourceEventStateComplete(3, 3, 3)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(5, 3, 2) && scene.sourcePetRecordObtained(5, 83);
            return new QuestMarker(51, bl ? 1 : 15, "source bqTask task8 completion");
        }
        if (this.status(3) < 0 && scene.session.story.eventState.sourceEventStateComplete(3, 3, 1)) {
            return new QuestMarker(51, 7, "source bqTask task3 offer");
        }
        if (this.status(9) < 0 && scene.session.story.eventState.sourceEventStateComplete(3, 3, 3)) {
            return new QuestMarker(51, 7, "source bqTask task9 offer");
        }
        if (this.status(15) < 0 && scene.session.story.eventState.sourceEventStateComplete(3, 6, 1)) {
            return new QuestMarker(51, 7, "source bqTask task15 offer");
        }
        return null;
    }

    private QuestMarker nguyenMocArnoldMarker(VqsvGameRuntime.Scene scene) {
        if (this.status(13) == 1 && !scene.session.story.eventState.sourceEventStateComplete(3, 3, 8)) {
            boolean bl = scene.session.story.eventState.sourceEventStateComplete(11, 10, 0) && scene.session.world.sourceWorldFlags.contains(0);
            return new QuestMarker(52, bl ? 1 : 15, "source bqTask task13 completion");
        }
        if (this.status(18) < 0 && scene.session.story.eventState.sourceEventStateComplete(9, 1, 2)) {
            return new QuestMarker(52, 7, "source bqTask task18 offer");
        }
        return null;
    }

    private void appendBichThuyHubMarker(VqsvGameRuntime.Scene scene, int n, int n2) {
        if (n == 2 && n2 == 2) {
            int n3 = this.status(16);
            if (n3 < 0) {
                this.markers.add(new QuestMarker(13, 7, "source bqTask task16 offer"));
            } else if (n3 == 1) {
                this.markers.add(new QuestMarker(13, VqsvSourceOps.sourceCanRemoveItem(scene, 8, 3) ? 1 : 15, "source bqTask task16 active"));
            }
            return;
        }
        if (n == 11 && n2 == 10 && this.status(13) < 0) {
            this.markers.add(new QuestMarker(7, 7, "source bqTask task13 offer"));
            return;
        }
        if (n == 11 && n2 == 11) {
            int n4 = this.status(11);
            if (n4 < 0) {
                this.markers.add(new QuestMarker(9, 7, "source bqTask task11 offer"));
            } else if (n4 == 1) {
                this.markers.add(new QuestMarker(9, scene.sourcePetRecordObtained(6, 88) ? 1 : 15, "source bqTask task11 active"));
            }
        }
    }

    private void traceMutation(VqsvGameRuntime.Scene scene, QuestEngine.TaskMutation taskMutation) {
        if (taskMutation.type == QuestEngine.TaskMutationType.UPDATED) {
            scene.session.story.trace().add("PORTED/PARTIAL source game.e.F branch task update taskId=" + taskMutation.taskId + " status=" + taskMutation.status + " H=" + taskMutation.taskCount);
            return;
        }
        scene.session.story.trace().add("PORTED/PARTIAL source game.e.F[H] branch task add taskId=" + taskMutation.taskId + " status=" + taskMutation.status + " H=" + taskMutation.taskCount);
    }

    private void traceMarkerDecision(VqsvGameRuntime.Scene scene, QuestEngine.MarkerDecision markerDecision, int n, int n2, int n3, int n4) {
        switch (markerDecision.outcome) {
            case SKIPPED_OTHER_ROOM: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask markers skipped scene=" + n + " room=" + n2);
                break;
            }
            case ROOM0_TASK1_ACCEPTED_CLEAR: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask row1 accepted clears room0 marker; aq[1]=[2,1,6] scene2 active marker pending");
                break;
            }
            case ROOM0_TASK1_COMPLETED_CLEAR: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask row1 completed clears room0 marker; ap[2]=[2,1,7] belongs scene2 room1");
                break;
            }
            case ROOM0_TASK1_AVAILABLE: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask ap marker taskId=1 actor=35 sprite=259 anim=7 after task0 group8 complete");
                break;
            }
            case ROOM0_TASK0_COMPLETED_CLEAR: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask task0 completed marker cleared actor=35");
                break;
            }
            case ROOM0_TASK0_ACTIVE: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask aq marker taskId=0 status=1 actor=35 sprite=259 anim=15");
                break;
            }
            case ROOM0_TASK0_AVAILABLE: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask ap marker taskId=0 actor=35 sprite=259 anim=7");
                break;
            }
            case ROOM0_NO_MARKER: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask no marker taskId=0 prereq incomplete");
                break;
            }
            case SCENE2_TASK1_ACTIVE: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask aq marker taskId=1 status=1 actor=73 sprite=259 anim=" + markerDecision.marker.animation + " objective category=4 species=68 ready=" + markerDecision.objectiveReady);
                break;
            }
            case SCENE2_TASK2_AVAILABLE: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask ap marker taskId=2 actor=73 sprite=259 anim=7 after task1 group6 complete");
                break;
            }
            case SCENE2_TASK2_ACCEPTED_CLEAR: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask row2 accepted clears scene2 room1 marker; aq[2]=[3,3,1] target outside current room");
                break;
            }
            case SCENE2_TASK1_COMPLETED_CLEAR: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask task1 completed scene2 room1 marker cleared actor=73 task2Status=" + n4);
                break;
            }
            case SCENE2_TASK1_UNAVAILABLE: {
                scene.session.story.trace().add("PORTED/PARTIAL source game.e.G bqTask scene2 room1 task1 unavailable status=" + n3);
                break;
            }
            default: {
                throw new IllegalStateException("Unhandled quest marker outcome " + String.valueOf((Object)markerDecision.outcome));
            }
        }
    }
}

