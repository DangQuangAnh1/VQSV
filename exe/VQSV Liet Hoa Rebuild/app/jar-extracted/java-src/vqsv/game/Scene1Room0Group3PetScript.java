/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.util.List;
import vqsv.game.Event;
import vqsv.game.Room0Group3PetOffer;

final class Scene1Room0Group3PetScript {
    private Scene1Room0Group3PetScript() {
    }

    static void appendTo(List<Event> list) {
        list.add(scene -> new Room0Group3PetOffer());
    }
}

