/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

public enum PetSpecies {
    THUC_VAT(0, "thuc-vat", "Th\u1ef1c V\u1eadt"),
    KIM_LOAI(1, "kim-loai", "Kim Lo\u1ea1i"),
    PHI_HANH(2, "phi-hanh", "Phi H\u00e0nh"),
    MANH_THU(3, "manh-thu", "M\u00e3nh Th\u00fa"),
    HAI_DUONG(4, "hai-duong", "H\u1ea3i D\u01b0\u01a1ng");

    public final int runtimeId;
    public final String stableKey;
    public final String displayName;

    private PetSpecies(int n2, String string2, String string3) {
        this.runtimeId = n2;
        this.stableKey = string2;
        this.displayName = string3;
    }

    static PetSpecies require(int n, String string) {
        for (PetSpecies petSpecies : PetSpecies.values()) {
            if (petSpecies.runtimeId != n || !petSpecies.stableKey.equals(string)) continue;
            return petSpecies;
        }
        throw new IllegalStateException("Unknown or mismatched Pet species " + n + ":" + string);
    }
}

