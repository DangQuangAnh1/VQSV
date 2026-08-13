/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.VqsvGameRuntime;
import vqsv.integrity.OfficialStarterPetDefinition;
import vqsv.pet.PetState;

final class VqsvSourceStoryState {
    private VqsvSourceStoryState() {
    }

    static PetState initialDienMieuPet() {
        return OfficialStarterPetDefinition.create();
    }

    static boolean ensureInitialDienMieu(VqsvGameRuntime.Scene scene, String string) {
        if (!scene.session.pets.roster.isEmpty()) {
            return false;
        }
        PetState petState = VqsvSourceStoryState.initialDienMieuPet();
        scene.session.pets.roster.add(petState);
        scene.session.progression.collection.markCollected(petState.speciesId);
        scene.session.story.trace().add("PORTED source initial pet game.k->game.g.I species=68 level=7 quality=2 nature=2 skills=[40,45] reason=" + string);
        return true;
    }
}

