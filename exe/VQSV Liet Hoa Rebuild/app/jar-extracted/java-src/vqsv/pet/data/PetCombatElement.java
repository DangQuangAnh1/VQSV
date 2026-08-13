/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

public enum PetCombatElement {
    HOA(0, "hoa", "H\u1ecfa"),
    MOC(1, "moc", "M\u1ed9c"),
    THO(2, "tho", "Th\u1ed5"),
    THUY(3, "thuy", "Th\u1ee7y"),
    DIEN(4, "dien", "\u0110i\u1ec7n"),
    QUY(5, "quy", "Qu\u1ef7"),
    PHONG(6, "phong", "Phong");

    public final int runtimeId;
    public final String stableKey;
    public final String displayName;

    private PetCombatElement(int n2, String string2, String string3) {
        this.runtimeId = n2;
        this.stableKey = string2;
        this.displayName = string3;
    }

    static PetCombatElement require(int n, String string) {
        for (PetCombatElement petCombatElement : PetCombatElement.values()) {
            if (petCombatElement.runtimeId != n || !petCombatElement.stableKey.equals(string)) continue;
            return petCombatElement;
        }
        throw new IllegalStateException("Unknown or mismatched combat element " + n + ":" + string);
    }
}

