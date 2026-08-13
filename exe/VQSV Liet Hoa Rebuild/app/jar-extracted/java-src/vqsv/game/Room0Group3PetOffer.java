/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.Arrays;
import vqsv.game.Blocking;
import vqsv.game.ChoiceBox;
import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSceneScriptSupport;
import vqsv.pet.PetState;
import vqsv.source.PetSourceAdapter;
import vqsv.text.VqsvText;
import vqsv.ui.text.TextBox;

final class Room0Group3PetOffer
implements Blocking {
    private static final int[] PET_IDS = new int[]{53, 54, 55};
    private static final int[] PET_BRANCH_TARGETS = new int[]{4, 8, 12};
    private static final int[][] OP87_ARGS = new int[][]{{0, 51, 7, 3, 2, 30, 45, 0}, {0, 16, 7, 3, 2, 10, 45, 0}, {0, 6, 7, 3, 2, 0, 45, 0}};
    private boolean started;
    private int phase;
    private int selectedActor = -1;
    private int selectedPetIndex = -1;
    private int choiceIndex;
    private boolean upWasDown;
    private boolean downWasDown;
    private boolean leftWasDown;
    private boolean rightWasDown;
    private Blocking effectWait;

    Room0Group3PetOffer() {
    }

    @Override
    public boolean tick(VqsvGameRuntime.Scene scene) {
        if (!scene.session.story.eventState.op15CheckEventState(1, 0, 2)) {
            scene.tickFreeWorldPlayer();
            return false;
        }
        if (!this.started) {
            this.started = true;
            VqsvSceneScriptSupport.setActive(scene, PET_IDS, new int[]{0, 0, 0});
            scene.session.story.trace().add("PORTED room0 group3 op15 [1,0,2] pass");
            scene.session.story.trace().add("PORTED room0 group3 op2 show pets ids=[53,54,55] dirs=[0,0,0]");
            scene.session.story.trace().add("PORTED room0 group3 op38 wait pets=[53,54,55] branches=[4,8,12]");
        }
        if (this.phase == 0) {
            for (int i = 0; i < PET_IDS.length; ++i) {
                int n = PET_IDS[i];
                if (!scene.actorActivationRequested(n)) continue;
                scene.consumeActorActivation();
                this.selectedActor = n;
                this.selectedPetIndex = i;
                scene.stopPlayerForSourceEvent();
                scene.session.story.trace().add("PORTED room0 group3 op38 selected actor=" + n + " branch=" + PET_BRANCH_TARGETS[i]);
                scene.session.story.trace().add("PORTED op4 dialog.ui speaker=\"Tr\u01b0\u1edfng th\u00f4n\" side=0 portrait=-1");
                scene.text = TextBox.dialog(scene.font, "Tr\u01b0\u1edfng th\u00f4n", Room0Group3PetOffer.petDescription(n), 0, -1);
                this.phase = 1;
                return false;
            }
            scene.tickFreeWorldPlayer();
            return false;
        }
        if (this.phase == 1) {
            if (scene.text != null && scene.text.readyForKey && scene.key0) {
                scene.text.confirm();
                return false;
            }
            if (scene.text == null) {
                this.choiceIndex = 0;
                this.upWasDown = scene.keyUp;
                this.downWasDown = scene.keyDown;
                this.leftWasDown = scene.keyLeft;
                this.rightWasDown = scene.keyRight;
                scene.choice = ChoiceBox.optionUi(0, VqsvText.Scene1Room0Group3.YES_NO_OPTIONS);
                scene.session.story.trace().add("PORTED/APPROX room0 group3 op35 choice shown actor=" + this.selectedActor + " branches=" + this.op35BranchesForSelectedPet() + "; source game.h mode=0 /data/ui/option.ui coordinates/cells ported, full ao renderer pending");
                this.phase = 2;
            }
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
            if (scene.choice != null && scene.key0) {
                this.choiceIndex = scene.choice.selectedIndex();
                scene.choice = null;
                if (this.choiceIndex == 1) {
                    scene.session.story.trace().add("PORTED room0 group3 op35 selected No branch target=2 return to op38");
                    this.phase = 0;
                    this.selectedActor = -1;
                    this.selectedPetIndex = -1;
                    return false;
                }
                this.applyOp87(scene);
                scene.text = TextBox.openBox("\u0110\u1ea1t \u0111\u01b0\u1ee3c: " + Room0Group3PetOffer.petRewardName(this.selectedActor));
                this.phase = 3;
            }
            return false;
        }
        if (this.phase == 3) {
            if (scene.text != null && scene.text.readyForKey && scene.key0) {
                scene.text.confirm();
                scene.session.story.trace().add("PORTED room0 group3 op41 [16] jump to record 15");
                VqsvSceneScriptSupport.hide(scene, PET_IDS);
                scene.session.story.trace().add("PORTED room0 group3 op3 hide pets ids=[53,54,55] states=[1,1,1]");
                this.effectWait = scene.op9SourceEffect("room0 group3", 2, 0, 0, 0, 0, 0);
                this.phase = 4;
            }
            return false;
        }
        if (this.phase == 4) {
            if (this.effectWait != null && !this.effectWait.tick(scene)) {
                return false;
            }
            this.effectWait = null;
            this.phase = 5;
            return false;
        }
        if (this.phase == 5) {
            scene.session.story.eventState.op14CompleteEvent(1, 0, 3);
            scene.session.story.trace().add("PORTED room0 group3 op14 complete");
            return true;
        }
        return false;
    }

    private void applyOp87(VqsvGameRuntime.Scene scene) {
        Room0Group3PetOffer.applySourceOp87(scene, this.selectedPetIndex);
    }

    static void applySourceOp87(VqsvGameRuntime.Scene scene, int n) {
        int[] nArray = OP87_ARGS[n];
        if (nArray[0] == 0) {
            PetState petState = PetSourceAdapter.create(nArray[7], nArray[1], nArray[2], nArray[3], nArray[4], nArray[5], nArray[6]);
            int n2 = Math.max(0, Math.min(nArray[7], scene.session.pets.roster.size()));
            scene.session.pets.roster.add(n2, petState);
            scene.session.progression.collection.markCollected(petState.speciesId);
            for (int i = 0; i < scene.session.pets.roster.size(); ++i) {
                scene.session.pets.roster.get((int)i).slot = i;
            }
            scene.session.story.trace().add("PORTED room0 group3 op87 insertPet args=" + Arrays.toString(nArray) + " source=game.e case87 -> game.j.a(slot,species,level,...) insertAt=" + n2 + " stored slot=" + scene.session.pets.roster.get((int)n2).slot + " species=" + petState.speciesId + " level=" + petState.level + " skills=[" + petState.skillIds[0] + "," + petState.skillIds[1] + "]; full game.g pet inventory UI still pending");
        } else {
            scene.session.story.trace().add("UNKNOWN room0 group3 op87 unsupported mode args=" + Arrays.toString(nArray));
        }
    }

    private String op35BranchesForSelectedPet() {
        switch (this.selectedActor) {
            case 53: {
                return "[6,2]";
            }
            case 54: {
                return "[10,2]";
            }
            case 55: {
                return "[14,2]";
            }
        }
        return "[]";
    }

    private static String petRewardName(int n) {
        switch (n) {
            case 53: {
                return "Th\u1ee7y th\u1ee7 c\u00e1nh c\u1ee5t PenGuin: S\u1ee7ng v\u1eadt thu\u1ed9c h\u1ec7 Th\u1ee7y, c\u00f3 t\u00ednh ch\u1ea5t c\u1ee7a v\u1eadt ch\u1ea5t ch\u1ee9a d\u1ea7u v\u0169 mao, s\u1eed h\u1eafn c\u00f3 th\u1ec3 di chuy\u1ec3n linh ho\u1ea1t.";
            }
            case 54: {
                return "\u00d4 L\u00e1 \u1ebech Frog: S\u1ee7ng v\u1eadt thu\u1ed9c h\u1ec7 M\u1ed9c, ph\u1ea7n \u0111u\u00f4i l\u1edbn gi\u00f3ng nh\u01b0 chi\u1ebfc l\u00e1 c\u00f3 th\u1ec3 xem l\u00e0 th\u1ee9 v\u0169 kh\u00ed h\u00e0nh \u0111\u1ed9ng v\u00e0 ph\u00f2ng ng\u1ef1.";
            }
            case 55: {
                return "R\u1ed3ng B\u1ea3o B\u1ed1i: S\u1ee7ng v\u1eadt thu\u1ed9c h\u1ec7 H\u1ecfa, c\u00f3 kh\u1ea3 n\u0103ng phun ra H\u1ecfa Di\u1ec5m th\u1ea7n k\u1ef3, v\u1ebb b\u1ec1 ngo\u00e0i r\u1ea5t \u0111\u00e1ng y\u00eau nh\u01b0ng \u1ea9n ch\u1ee9a th\u1ef1c l\u1ef1c kh\u00f4ng t\u1ea7m th\u01b0\u1eddng.";
            }
        }
        return "S\u1ee7ng v\u1eadt";
    }

    private static String petDescription(int n) {
        switch (n) {
            case 53: {
                return "Th\u1ee7y th\u1ee7 c\u00e1nh c\u1ee5t PenGuin: S\u1ee7ng v\u1eadt thu\u1ed9c h\u1ec7 Th\u1ee7y, c\u00f3 t\u00ednh ch\u1ea5t c\u1ee7a v\u1eadt ch\u1ea5t ch\u1ee9a d\u1ea7u v\u0169 mao, s\u1eed h\u1eafn c\u00f3 th\u1ec3 di chuy\u1ec3n linh ho\u1ea1t.";
            }
            case 54: {
                return "\u00d4 L\u00e1 \u1ebech Frog: S\u1ee7ng v\u1eadt thu\u1ed9c h\u1ec7 M\u1ed9c, ph\u1ea7n \u0111u\u00f4i l\u1edbn gi\u00f3ng nh\u01b0 chi\u1ebfc l\u00e1 c\u00f3 th\u1ec3 xem l\u00e0 th\u1ee9 v\u0169 kh\u00ed h\u00e0nh \u0111\u1ed9ng v\u00e0 ph\u00f2ng ng\u1ef1.";
            }
            case 55: {
                return "R\u1ed3ng B\u1ea3o B\u1ed1i: S\u1ee7ng v\u1eadt thu\u1ed9c h\u1ec7 H\u1ecfa, c\u00f3 kh\u1ea3 n\u0103ng phun ra H\u1ecfa Di\u1ec5m th\u1ea7n k\u1ef3, v\u1ebb b\u1ec1 ngo\u00e0i r\u1ea5t \u0111\u00e1ng y\u00eau nh\u01b0ng \u1ea9n ch\u1ee9a th\u1ef1c l\u1ef1c kh\u00f4ng t\u1ea7m th\u01b0\u1eddng.";
            }
        }
        return "";
    }
}

