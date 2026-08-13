/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.PetTraitDefinition;

public final class PetTraitRoller {
    private static final PetTraitRoller INSTANCE = new PetTraitRoller(PetTraitCatalog.instance());
    private final PetTraitDefinition[] traits;
    private final int totalWeight;

    PetTraitRoller(PetTraitCatalog petTraitCatalog) {
        List<PetTraitDefinition> list = petTraitCatalog.physicalTraits();
        this.traits = list.toArray(new PetTraitDefinition[0]);
        int n = 0;
        for (PetTraitDefinition petTraitDefinition : this.traits) {
            if (petTraitDefinition.rollWeight <= 0) {
                throw new IllegalStateException("Physical Pet trait has invalid roll weight: " + petTraitDefinition.stableKey);
            }
            n = Math.addExact(n, petTraitDefinition.rollWeight);
        }
        if (n <= 0) {
            throw new IllegalStateException("Physical Pet trait roll pool is empty.");
        }
        this.totalWeight = n;
    }

    public static PetTraitRoller instance() {
        return INSTANCE;
    }

    public int roll(long l) {
        int n = (int)Math.floorMod(l, (long)this.totalWeight);
        for (PetTraitDefinition petTraitDefinition : this.traits) {
            if (n < petTraitDefinition.rollWeight) {
                return petTraitDefinition.runtimeId;
            }
            n -= petTraitDefinition.rollWeight;
        }
        throw new IllegalStateException("Physical Pet trait weighted selection overflowed.");
    }

    public int rollNew() {
        return this.roll(ThreadLocalRandom.current().nextLong());
    }

    public boolean valid(int n) {
        return n >= 0 && n < this.traits.length && this.traits[n].runtimeId == n;
    }

    public int requireValid(int n) {
        if (!this.valid(n)) {
            throw new IllegalArgumentException("Unsupported physical Pet trait ID: " + n);
        }
        return n;
    }

    public int totalWeight() {
        return this.totalWeight;
    }
}

