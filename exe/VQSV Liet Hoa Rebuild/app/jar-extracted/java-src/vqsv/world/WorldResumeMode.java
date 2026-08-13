/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public enum WorldResumeMode {
    LINEAR_EVENTS,
    BUNNY_OP13,
    BUNNY_QUEST_RETRY,
    BUNNY_RETURN_TO_ROOM0,
    POST_GROUP6_FREE_WORLD,
    SCENE2_ROOM1_FREE_WORLD;


    public static WorldResumeMode fromSaveValue(String string) {
        if (string == null || string.isEmpty()) {
            return LINEAR_EVENTS;
        }
        try {
            return WorldResumeMode.valueOf(string);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return LINEAR_EVENTS;
        }
    }
}

