/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

public interface BattleEffectRow {
    public static final int BANK_BUFF = 0;
    public static final int BANK_DEBUFF = 1;
    public static final int SOURCE_GROUP_BUFF = 6;
    public static final int SOURCE_GROUP_DEBUFF = 7;

    public int bank();

    public int id();

    public int nameTextId();

    public int descriptionTextId();

    public int duration();

    public int paramA();

    public int paramB();

    public String name(String var1);

    default public boolean isBuff() {
        return this.bank() == 0;
    }

    default public boolean isDebuff() {
        return this.bank() == 1;
    }

    default public int sourceGroup() {
        return this.isBuff() ? 6 : 7;
    }

    default public String sourcePrefix() {
        return this.isBuff() ? "ap" : "aq";
    }

    default public String debugLabel(String string) {
        return (this.isBuff() ? "buff" : "debuff") + this.id() + ":" + this.name(string);
    }
}

