/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

public final class BattleRenderUnit {
    public final int speciesId;
    public final int level;
    public final int nature;
    public final String name;
    public final int maxHp;
    public final int speed;
    public final int element;
    public final int visualId;
    public final int relationClass;

    public BattleRenderUnit(int n, int n2, int n3, String string, int n4, int n5, int n6, int n7, int n8) {
        this.speciesId = n;
        this.level = n2;
        this.nature = n3;
        this.name = string;
        this.maxHp = n4;
        this.speed = n5;
        this.element = n6;
        this.visualId = n7;
        this.relationClass = n8;
    }
}

