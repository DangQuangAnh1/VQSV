/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import vqsv.battle.model.BattleUnit;
import vqsv.battle.trait.PetTraitEventContexts;
import vqsv.battle.trait.PetTraitMechanicFamily;
import vqsv.battle.trait.PetTraitMechanicSpec;
import vqsv.pet.data.PetTraitSlotType;

public final class PetPhysicalTraitMechanics {
    public PetTraitEventContexts.PermanentStatContext modifyPermanentStats(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.PermanentStatContext permanentStatContext) {
        PetPhysicalTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.PERMANENT_STAT_PERCENT);
        int n = permanentStatContext.maxHp;
        int n2 = permanentStatContext.strength;
        int n3 = permanentStatContext.defense;
        int n4 = permanentStatContext.agility;
        if (petTraitMechanicSpec.parameters.contains("max_hp_percent")) {
            n = PetPhysicalTraitMechanics.positiveStat(n, petTraitMechanicSpec.parameters.integer("max_hp_percent"));
        } else if (petTraitMechanicSpec.parameters.contains("strength_percent")) {
            n2 = PetPhysicalTraitMechanics.positiveStat(n2, petTraitMechanicSpec.parameters.integer("strength_percent"));
        } else if (petTraitMechanicSpec.parameters.contains("defense_percent")) {
            n3 = PetPhysicalTraitMechanics.positiveStat(n3, petTraitMechanicSpec.parameters.integer("defense_percent"));
        } else if (petTraitMechanicSpec.parameters.contains("agility_percent")) {
            n4 = PetPhysicalTraitMechanics.positiveStat(n4, petTraitMechanicSpec.parameters.integer("agility_percent"));
        } else {
            throw PetPhysicalTraitMechanics.unsupported(petTraitMechanicSpec, "permanent stat parameter");
        }
        return permanentStatContext.withStats(n, n2, n3, n4);
    }

    public PetTraitEventContexts.AccuracyEvasionContext modifyAccuracy(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.AccuracyEvasionContext accuracyEvasionContext) {
        PetPhysicalTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.DAMAGE_ACCURACY_TRADEOFF);
        int n = PetPhysicalTraitMechanics.clampPercent(accuracyEvasionContext.accuracyPercent + petTraitMechanicSpec.parameters.integer("accuracy_points"));
        return accuracyEvasionContext.withAccuracyAndEvasion(n, accuracyEvasionContext.evasionPercent);
    }

    public PetTraitEventContexts.DirectDamageContext modifyOutgoingDamage(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DirectDamageContext directDamageContext) {
        PetPhysicalTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.DAMAGE_ACCURACY_TRADEOFF);
        int n = directDamageContext.damage <= 0 ? 0 : Math.max(1, PetPhysicalTraitMechanics.adjustByPercent(directDamageContext.damage, petTraitMechanicSpec.parameters.integer("damage_percent")));
        return directDamageContext.withDamage(n);
    }

    public PetTraitEventContexts.DirectDamageContext modifyIncomingDirectDamage(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DirectDamageContext directDamageContext) {
        int n;
        PetPhysicalTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.CHANCE_INCOMING_DIRECT_DAMAGE_PERCENT);
        if (!directDamageContext.directDamage || directDamageContext.damage <= 0) {
            return directDamageContext;
        }
        int n2 = petTraitMechanicSpec.parameters.integer("trigger_chance_percent");
        int n3 = directDamageContext.damageReceiver.unit.sourceRandomPercent("trait." + petTraitMechanicSpec.stableKey + ".incoming-direct-damage");
        boolean bl = n3 < n2;
        BattleUnit.addSourceRandomTrace("UNIFIED-TRAIT " + petTraitMechanicSpec.stableKey + " incoming-direct-damage roll=" + n3 + " chance=" + n2 + " triggered=" + bl + " before=" + directDamageContext.damage);
        if (!bl) {
            return directDamageContext;
        }
        if (petTraitMechanicSpec.parameters.contains("damage_reduction_percent")) {
            n = -petTraitMechanicSpec.parameters.integer("damage_reduction_percent");
        } else if (petTraitMechanicSpec.parameters.contains("damage_received_percent")) {
            n = petTraitMechanicSpec.parameters.integer("damage_received_percent");
        } else {
            throw PetPhysicalTraitMechanics.unsupported(petTraitMechanicSpec, "incoming damage percent parameter");
        }
        int n4 = Math.max(1, PetPhysicalTraitMechanics.adjustByPercent(directDamageContext.damage, n));
        BattleUnit.addSourceRandomTrace("UNIFIED-TRAIT " + petTraitMechanicSpec.stableKey + " incoming-direct-damage result=" + n4);
        return directDamageContext.withDamage(n4);
    }

    public void afterDamage(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DamageCommittedContext damageCommittedContext) {
        PetPhysicalTraitMechanics.requirePhysical(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family == PetTraitMechanicFamily.CHANCE_REVIVE_ON_FAINT) {
            PetPhysicalTraitMechanics.attemptRevive(petTraitMechanicSpec, damageCommittedContext);
            return;
        }
        if (petTraitMechanicSpec.family == PetTraitMechanicFamily.LOW_HP_SELF_DAMAGE_ONCE) {
            PetPhysicalTraitMechanics.attemptLowHpLoss(petTraitMechanicSpec, damageCommittedContext);
            return;
        }
        throw PetPhysicalTraitMechanics.unsupported(petTraitMechanicSpec, "after-damage mechanic family");
    }

    public PetTraitEventContexts.ExperienceContext modifyExperience(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.ExperienceContext experienceContext) {
        PetPhysicalTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.EXPERIENCE_MULTIPLIER);
        int n = petTraitMechanicSpec.parameters.decimal("experience_multiplier").movePointRight(2).intValueExact();
        return experienceContext.withMultiplier(n, petTraitMechanicSpec.parameters.bool("stackable"));
    }

    public PetTraitEventContexts.ReceivedHealingContext modifyReceivedHealing(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.ReceivedHealingContext receivedHealingContext) {
        PetPhysicalTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.HEALING_RECEIVED_PERCENT);
        int n = receivedHealingContext.amount <= 0 ? 0 : Math.max(0, PetPhysicalTraitMechanics.adjustByPercent(receivedHealingContext.amount, petTraitMechanicSpec.parameters.integer("healing_received_percent")));
        return receivedHealingContext.withAmount(n);
    }

    public void onRoundEnd(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.RoundEndContext roundEndContext) {
        PetPhysicalTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.ROUND_END_PASSIVE_HEAL);
        BattleUnit battleUnit = roundEndContext.subject.unit;
        if (!battleUnit.alive() || PetPhysicalTraitMechanics.blocked(battleUnit, petTraitMechanicSpec)) {
            return;
        }
        int n = Math.max(0, battleUnit.maxHp() - battleUnit.hp());
        int n2 = PetPhysicalTraitMechanics.percentOfMaxHp(battleUnit.maxHp(), petTraitMechanicSpec.parameters.integer("heal_max_hp_percent"));
        int n3 = PetPhysicalTraitMechanics.percentOfMaxHp(battleUnit.maxHp(), petTraitMechanicSpec.parameters.integer("passive_heal_cap_percent"));
        int n4 = battleUnit.traitBattleState.claimPassiveHealing(roundEndContext.roundIndex, Math.min(n, n2), n3);
        if (n4 > 0) {
            battleUnit.heal(n4);
        }
    }

    public void requireSupported(PetTraitMechanicSpec petTraitMechanicSpec) {
        PetPhysicalTraitMechanics.requirePhysical(petTraitMechanicSpec);
        switch (petTraitMechanicSpec.family) {
            case NO_EFFECT: 
            case PERMANENT_STAT_PERCENT: 
            case HEALING_RECEIVED_PERCENT: 
            case ROUND_END_PASSIVE_HEAL: 
            case DAMAGE_ACCURACY_TRADEOFF: 
            case CHANCE_INCOMING_DIRECT_DAMAGE_PERCENT: 
            case CHANCE_REVIVE_ON_FAINT: 
            case EXPERIENCE_MULTIPLIER: 
            case LOW_HP_SELF_DAMAGE_ONCE: {
                return;
            }
        }
        throw PetPhysicalTraitMechanics.unsupported(petTraitMechanicSpec, "physical mechanic family");
    }

    private static boolean blocked(BattleUnit battleUnit, PetTraitMechanicSpec petTraitMechanicSpec) {
        for (String string : petTraitMechanicSpec.parameters.stringList("blocked_by")) {
            if (!battleUnit.traitBattleState.hasCanonicalStatus(string)) continue;
            return true;
        }
        return false;
    }

    private static void attemptRevive(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DamageCommittedContext damageCommittedContext) {
        BattleUnit battleUnit = damageCommittedContext.receiver.unit;
        int n = petTraitMechanicSpec.parameters.integer("max_uses_per_battle");
        if (damageCommittedContext.hpBefore <= 0 || battleUnit.hp() > 0 || !battleUnit.traitBattleState.canUseRevive(n)) {
            return;
        }
        int n2 = petTraitMechanicSpec.parameters.integer("trigger_chance_percent");
        int n3 = battleUnit.sourceRandomPercent("trait." + petTraitMechanicSpec.stableKey + ".revive");
        boolean bl = n3 < n2;
        BattleUnit.addSourceRandomTrace("UNIFIED-TRAIT " + petTraitMechanicSpec.stableKey + " revive roll=" + n3 + " chance=" + n2 + " triggered=" + bl + " uses=" + battleUnit.traitBattleState.reviveUses() + "/" + n);
        if (!bl) {
            return;
        }
        int n4 = Math.max(1, PetPhysicalTraitMechanics.percentOfMaxHp(battleUnit.maxHp(), petTraitMechanicSpec.parameters.integer("revive_hp_percent")));
        battleUnit.reviveTo(n4);
        battleUnit.traitBattleState.recordReviveUse();
        BattleUnit.addSourceRandomTrace("UNIFIED-TRAIT " + petTraitMechanicSpec.stableKey + " revive result hp=" + battleUnit.hp());
    }

    private static void attemptLowHpLoss(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DamageCommittedContext damageCommittedContext) {
        BattleUnit battleUnit = damageCommittedContext.receiver.unit;
        if (damageCommittedContext.hpBefore <= 0 || battleUnit.hp() <= 0) {
            return;
        }
        int n = petTraitMechanicSpec.parameters.integer("hp_below_percent");
        if (PetPhysicalTraitMechanics.belowPercent(damageCommittedContext.hpBefore, battleUnit.maxHp(), n) || !PetPhysicalTraitMechanics.belowPercent(battleUnit.hp(), battleUnit.maxHp(), n) || !battleUnit.traitBattleState.claimLowHpThresholdAttempt()) {
            return;
        }
        if (petTraitMechanicSpec.parameters.integer("max_uses_per_battle") != 1) {
            throw PetPhysicalTraitMechanics.unsupported(petTraitMechanicSpec, "low-HP trigger requires one attempt per battle");
        }
        int n2 = petTraitMechanicSpec.parameters.integer("trigger_chance_percent");
        int n3 = battleUnit.sourceRandomPercent("trait." + petTraitMechanicSpec.stableKey + ".low-hp-loss");
        boolean bl = n3 < n2;
        BattleUnit.addSourceRandomTrace("UNIFIED-TRAIT " + petTraitMechanicSpec.stableKey + " low-hp-loss roll=" + n3 + " chance=" + n2 + " triggered=" + bl + " hp=" + damageCommittedContext.hpBefore + "->" + battleUnit.hp());
        if (!bl) {
            return;
        }
        int n4 = PetPhysicalTraitMechanics.percentOfMaxHp(battleUnit.maxHp(), petTraitMechanicSpec.parameters.integer("lose_max_hp_percent"));
        int n5 = Math.max(1, petTraitMechanicSpec.parameters.integer("minimum_hp"));
        battleUnit.setHp(Math.max(n5, battleUnit.hp() - n4));
        BattleUnit.addSourceRandomTrace("UNIFIED-TRAIT " + petTraitMechanicSpec.stableKey + " low-hp-loss result hp=" + battleUnit.hp());
    }

    private static boolean belowPercent(int n, int n2, int n3) {
        return (long)n * 100L < (long)Math.max(1, n2) * (long)n3;
    }

    private static int positiveStat(int n, int n2) {
        return Math.max(1, PetPhysicalTraitMechanics.adjustByPercent(n, n2));
    }

    private static int percentOfMaxHp(int n, int n2) {
        long l = (long)n * (long)n2 / 100L;
        return l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)Math.max(0L, l);
    }

    private static int adjustByPercent(int n, int n2) {
        long l = (long)n * (100L + (long)n2) / 100L;
        return l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)l;
    }

    private static int clampPercent(int n) {
        return Math.max(0, Math.min(100, n));
    }

    private static void requireFamily(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitMechanicFamily petTraitMechanicFamily) {
        PetPhysicalTraitMechanics.requirePhysical(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family != petTraitMechanicFamily) {
            throw PetPhysicalTraitMechanics.unsupported(petTraitMechanicSpec, "expected family " + String.valueOf((Object)petTraitMechanicFamily));
        }
    }

    private static void requirePhysical(PetTraitMechanicSpec petTraitMechanicSpec) {
        if (petTraitMechanicSpec == null || petTraitMechanicSpec.slotType != PetTraitSlotType.PHYSICAL) {
            throw new IllegalArgumentException("Physical trait mechanic spec is required.");
        }
    }

    private static IllegalStateException unsupported(PetTraitMechanicSpec petTraitMechanicSpec, String string) {
        return new IllegalStateException("Unsupported physical Pet trait " + petTraitMechanicSpec.stableKey + ": " + string + ".");
    }
}

