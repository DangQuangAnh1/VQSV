/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

public enum ResourceKind {
    IMG("img"),
    SPR("spr"),
    MAP("map"),
    MOD("mod"),
    SCRIPT("script"),
    FONT("root_misc"),
    UI("ui"),
    SOUND("sound"),
    EVENT("event");

    private final String folderName;

    private ResourceKind(String string2) {
        this.folderName = string2;
    }

    public String folderName() {
        return this.folderName;
    }
}

