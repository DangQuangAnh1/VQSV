/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import vqsv.battle.trait.PetTraitMechanicFamily;
import vqsv.battle.trait.PetTraitMechanicRegistry;
import vqsv.battle.trait.PetTraitMechanicSpec;
import vqsv.battle.trait.PetTraitRuntimeSelector;

public final class PetTraitPermanentStatResolver {
    private PetTraitPermanentStatResolver() {
    }

    public static Stats project(int n, int n2, int n3, int n4, int n5, int n6) {
        PetTraitMechanicSpec petTraitMechanicSpec;
        Stats stats = new Stats(n3, n4, n5, n6);
        if (!PetTraitRuntimeSelector.productionDefault().verificationEnabled()) {
            return stats;
        }
        PetTraitMechanicRegistry petTraitMechanicRegistry = PetTraitMechanicRegistry.instance();
        PetTraitMechanicSpec petTraitMechanicSpec2 = petTraitMechanicRegistry.physical(n);
        if (petTraitMechanicSpec2 != null && petTraitMechanicSpec2.family == PetTraitMechanicFamily.PERMANENT_STAT_PERCENT) {
            if (petTraitMechanicSpec2.parameters.contains("max_hp_percent")) {
                stats = stats.withMaxHp(PetTraitPermanentStatResolver.adjust(stats.maxHp, petTraitMechanicSpec2.parameters.integer("max_hp_percent")));
            } else if (petTraitMechanicSpec2.parameters.contains("strength_percent")) {
                stats = stats.withStrength(PetTraitPermanentStatResolver.adjust(stats.strength, petTraitMechanicSpec2.parameters.integer("strength_percent")));
            } else if (petTraitMechanicSpec2.parameters.contains("defense_percent")) {
                stats = stats.withDefense(PetTraitPermanentStatResolver.adjust(stats.defense, petTraitMechanicSpec2.parameters.integer("defense_percent")));
            } else if (petTraitMechanicSpec2.parameters.contains("agility_percent")) {
                stats = stats.withAgility(PetTraitPermanentStatResolver.adjust(stats.agility, petTraitMechanicSpec2.parameters.integer("agility_percent")));
            }
        }
        if ((petTraitMechanicSpec = petTraitMechanicRegistry.species(n2)) != null && petTraitMechanicSpec.family == PetTraitMechanicFamily.DIRECT_DAMAGE_AGILITY_TRADEOFF) {
            stats = stats.withAgility(PetTraitPermanentStatResolver.adjust(stats.agility, petTraitMechanicSpec.parameters.integer("agility_percent")));
        }
        return stats;
    }

    public static int projectMaxHp(int n, int n2) {
        return PetTraitPermanentStatResolver.project((int)n, (int)-1, (int)n2, (int)1, (int)1, (int)1).maxHp;
    }

    private static int adjust(int n, int n2) {
        long l = (long)Math.max(1, n) * (100L + (long)n2) / 100L;
        return (int)Math.max(1L, Math.min(32767L, l));
    }

    public static final class Stats {
        public final int maxHp;
        public final int strength;
        public final int defense;
        public final int agility;

        private Stats(int n, int n2, int n3, int n4) {
            this.maxHp = Math.max(1, n);
            this.strength = Math.max(1, n2);
            this.defense = Math.max(1, n3);
            this.agility = Math.max(1, n4);
        }

        private Stats withMaxHp(int n) {
            return new Stats(n, this.strength, this.defense, this.agility);
        }

        private Stats withStrength(int n) {
            return new Stats(this.maxHp, n, this.defense, this.agility);
        }

        private Stats withDefense(int n) {
            return new Stats(this.maxHp, this.strength, n, this.agility);
        }

        private Stats withAgility(int n) {
            return new Stats(this.maxHp, this.strength, this.defense, n);
        }
    }
}

