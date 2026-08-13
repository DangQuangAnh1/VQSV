/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

public enum PetTraitDamageKind {
    DIRECT(true, true),
    TURN_DAMAGE(true, false),
    DELAYED(true, false),
    REFLECT(true, false),
    SELF_DAMAGE(false, false);

    private final boolean incomingDamage;
    private final boolean directDamage;

    private PetTraitDamageKind(boolean bl, boolean bl2) {
        this.incomingDamage = bl;
        this.directDamage = bl2;
    }

    public boolean isIncomingDamage() {
        return this.incomingDamage;
    }

    public boolean isDirectDamage() {
        return this.directDamage;
    }
}

