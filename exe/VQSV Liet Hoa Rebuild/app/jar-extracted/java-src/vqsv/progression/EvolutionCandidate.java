/*
 * Decompiled with CFR 0.152.
 */
package vqsv.progression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EvolutionCandidate {
    public final int currentSpeciesId;
    public final int currentLevel;
    public final int targetSpeciesId;
    public final int targetKind;
    public final Kind kind;
    public final int requiredLevel;
    public final int materialId;
    public final int materialNeed;
    public final String evolutionKey;
    public final List<Ingredient> ingredients;

    public EvolutionCandidate(int n, int n2, int n3, int n4, Kind kind, int n5, int n6, int n7) {
        this.currentSpeciesId = n;
        this.currentLevel = n2;
        this.targetSpeciesId = n3;
        this.targetKind = n4;
        this.kind = kind == null ? Kind.NONE : kind;
        this.requiredLevel = n5;
        this.materialId = n6;
        this.materialNeed = n7;
        this.evolutionKey = "";
        this.ingredients = n6 < 0 || n7 <= 0 ? Collections.emptyList() : Collections.singletonList(new Ingredient("", n6, "", n7));
    }

    public EvolutionCandidate(int n, int n2, int n3, int n4, Kind kind, int n5, String string, List<Ingredient> list) {
        this.currentSpeciesId = n;
        this.currentLevel = n2;
        this.targetSpeciesId = n3;
        this.targetKind = n4;
        this.kind = kind == null ? Kind.NONE : kind;
        this.requiredLevel = n5;
        this.evolutionKey = string == null ? "" : string;
        this.ingredients = Collections.unmodifiableList(new ArrayList(list == null ? Collections.emptyList() : list));
        Ingredient ingredient = this.ingredients.isEmpty() ? null : this.ingredients.get(0);
        this.materialId = ingredient == null ? -1 : ingredient.materialId;
        this.materialNeed = ingredient == null ? 0 : ingredient.quantity;
    }

    public boolean available() {
        return this.targetSpeciesId >= 0 && this.kind != Kind.NONE;
    }

    public static enum Kind {
        NONE,
        EVOLUTION,
        MUTATION;

    }

    public static final class Ingredient {
        public final String itemKey;
        public final int materialId;
        public final String name;
        public final int quantity;

        public Ingredient(String string, int n, String string2, int n2) {
            this.itemKey = string == null ? "" : string;
            this.materialId = n;
            this.name = string2 == null ? "" : string2;
            this.quantity = n2;
        }
    }
}

