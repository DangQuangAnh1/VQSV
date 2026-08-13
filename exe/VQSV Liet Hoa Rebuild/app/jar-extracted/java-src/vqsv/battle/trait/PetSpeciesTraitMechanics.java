/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import vqsv.battle.model.BattleUnit;
import vqsv.battle.trait.PetTraitBattleParticipant;
import vqsv.battle.trait.PetTraitBattleState;
import vqsv.battle.trait.PetTraitCanonicalStatus;
import vqsv.battle.trait.PetTraitEventContexts;
import vqsv.battle.trait.PetTraitEventPhase;
import vqsv.battle.trait.PetTraitMechanicFamily;
import vqsv.battle.trait.PetTraitMechanicSpec;
import vqsv.battle.trait.PetTraitStatusOutcome;
import vqsv.pet.data.PetTraitSlotType;

public final class PetSpeciesTraitMechanics {
    public PetTraitEventContexts.PermanentStatContext modifyPermanentStats(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.PermanentStatContext permanentStatContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family != PetTraitMechanicFamily.DIRECT_DAMAGE_AGILITY_TRADEOFF) {
            return permanentStatContext;
        }
        int n = PetSpeciesTraitMechanics.positiveStat(permanentStatContext.agility, petTraitMechanicSpec.parameters.integer("agility_percent"));
        return permanentStatContext.withStats(permanentStatContext.maxHp, permanentStatContext.strength, permanentStatContext.defense, n);
    }

    public PetTraitEventContexts.AccuracyEvasionContext modifyAttackerAccuracy(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.AccuracyEvasionContext accuracyEvasionContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        switch (petTraitMechanicSpec.family) {
            case ACCURACY_DEFENSE_IGNORE: {
                return accuracyEvasionContext.withAccuracyAndEvasion(PetSpeciesTraitMechanics.clampPercent(accuracyEvasionContext.accuracyPercent + petTraitMechanicSpec.parameters.integer("accuracy_points")), accuracyEvasionContext.evasionPercent);
            }
            case ACCURACY_DEBUFF_MITIGATION_FLOOR: {
                int n = Math.max(petTraitMechanicSpec.parameters.integer("accuracy_floor_percent"), accuracyEvasionContext.accuracyPercent);
                return accuracyEvasionContext.withAccuracyAndEvasion(PetSpeciesTraitMechanics.clampPercent(n), accuracyEvasionContext.evasionPercent);
            }
        }
        return accuracyEvasionContext;
    }

    public PetTraitEventContexts.AccuracyEvasionContext modifyTargetEvasion(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.AccuracyEvasionContext accuracyEvasionContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family != PetTraitMechanicFamily.EVASION_WITH_PASSIVE_CAP) {
            return accuracyEvasionContext;
        }
        int n = Math.min(petTraitMechanicSpec.parameters.integer("passive_evasion_cap_percent"), accuracyEvasionContext.evasionPercent + petTraitMechanicSpec.parameters.integer("evasion_points"));
        return accuracyEvasionContext.withAccuracyAndEvasion(accuracyEvasionContext.accuracyPercent, PetSpeciesTraitMechanics.clampPercent(n));
    }

    public PetTraitEventContexts.TargetDefenseContext modifyTargetDefense(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.TargetDefenseContext targetDefenseContext) {
        PetSpeciesTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.ACCURACY_DEFENSE_IGNORE);
        return targetDefenseContext.withDefenseIgnorePercent(PetSpeciesTraitMechanics.clampPercent(targetDefenseContext.defenseIgnorePercent + petTraitMechanicSpec.parameters.integer("defense_ignore_percent")));
    }

    public PetTraitEventContexts.StatusAttemptContext modifyAttackerStatus(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.StatusAttemptContext statusAttemptContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (statusAttemptContext.phase != PetTraitEventPhase.PRE_COMMIT || petTraitMechanicSpec.family != PetTraitMechanicFamily.OFFENSIVE_STATUS_CHANCE || !PetSpeciesTraitMechanics.containsStatus(petTraitMechanicSpec, statusAttemptContext.statusKey)) {
            return statusAttemptContext;
        }
        int n = Math.min(petTraitMechanicSpec.parameters.integer("chance_cap_percent"), statusAttemptContext.chancePercent + petTraitMechanicSpec.parameters.integer("status_chance_points"));
        return statusAttemptContext.withProjection(PetSpeciesTraitMechanics.clampPercent(n), statusAttemptContext.resistancePercent, statusAttemptContext.durationTurns, statusAttemptContext.magnitudePercent);
    }

    public PetTraitEventContexts.StatusAttemptContext modifyReceiverStatus(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.StatusAttemptContext statusAttemptContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (statusAttemptContext.phase != PetTraitEventPhase.PRE_COMMIT) {
            return statusAttemptContext;
        }
        switch (petTraitMechanicSpec.family) {
            case MULTI_STATUS_RESISTANCE: {
                if (PetSpeciesTraitMechanics.containsStatus(petTraitMechanicSpec, statusAttemptContext.statusKey)) {
                    return statusAttemptContext.withProjection(statusAttemptContext.chancePercent, PetSpeciesTraitMechanics.clampPercent(statusAttemptContext.resistancePercent + petTraitMechanicSpec.parameters.integer("resistance_points")), statusAttemptContext.durationTurns, statusAttemptContext.magnitudePercent);
                }
                return statusAttemptContext;
            }
            case PARALYSIS_RESIST_AGILITY_WINDOW: {
                if (PetTraitCanonicalStatus.PARALYSIS.stableKey.equals(statusAttemptContext.statusKey)) {
                    return statusAttemptContext.withProjection(statusAttemptContext.chancePercent, PetSpeciesTraitMechanics.clampPercent(statusAttemptContext.resistancePercent + petTraitMechanicSpec.parameters.integer("paralysis_resistance_points")), statusAttemptContext.durationTurns, statusAttemptContext.magnitudePercent);
                }
                return statusAttemptContext;
            }
            case ACCURACY_DEBUFF_MITIGATION_FLOOR: {
                if (PetTraitCanonicalStatus.ACCURACY_DOWN.stableKey.equals(statusAttemptContext.statusKey)) {
                    int n = PetSpeciesTraitMechanics.scalePercent(statusAttemptContext.magnitudePercent, 100 - petTraitMechanicSpec.parameters.integer("accuracy_debuff_reduction_percent"));
                    return statusAttemptContext.withProjection(statusAttemptContext.chancePercent, statusAttemptContext.resistancePercent, statusAttemptContext.durationTurns, n);
                }
                return statusAttemptContext;
            }
            case STAT_DEBUFF_AND_BIND_REDUCTION: {
                PetTraitCanonicalStatus petTraitCanonicalStatus = PetTraitCanonicalStatus.fromStableKey(statusAttemptContext.statusKey);
                int n = statusAttemptContext.durationTurns;
                int n2 = statusAttemptContext.magnitudePercent;
                if (petTraitCanonicalStatus != null && petTraitCanonicalStatus.isStatDebuff()) {
                    n2 = PetSpeciesTraitMechanics.scalePercent(n2, 100 - petTraitMechanicSpec.parameters.integer("stat_debuff_reduction_percent"));
                }
                if (petTraitCanonicalStatus == PetTraitCanonicalStatus.BIND) {
                    n = Math.max(petTraitMechanicSpec.parameters.integer("minimum_bind_turns"), n - petTraitMechanicSpec.parameters.integer("bind_duration_reduction"));
                }
                return statusAttemptContext.withProjection(statusAttemptContext.chancePercent, statusAttemptContext.resistancePercent, n, n2);
            }
        }
        return statusAttemptContext;
    }

    public void afterStatusAttempt(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.StatusAttemptContext statusAttemptContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family == PetTraitMechanicFamily.PARALYSIS_RESIST_AGILITY_WINDOW && statusAttemptContext.phase == PetTraitEventPhase.POST_COMMIT && statusAttemptContext.outcome == PetTraitStatusOutcome.RESISTED && PetTraitCanonicalStatus.PARALYSIS.stableKey.equals(statusAttemptContext.statusKey)) {
            statusAttemptContext.receiver.unit.traitBattleState.armParalysisAgilityWindow(statusAttemptContext.roundIndex, petTraitMechanicSpec.parameters.integer("duration_turns"));
        }
    }

    public PetTraitEventContexts.DirectDamageContext modifyOutgoingDirectDamage(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DirectDamageContext directDamageContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        BattleUnit battleUnit = directDamageContext.attacker.unit;
        int n = 0;
        switch (petTraitMechanicSpec.family) {
            case AFTER_DIRECT_DAMAGE_NEXT_SKILL: {
                if (!battleUnit.traitBattleState.nextDamagingSkillBonusArmed()) break;
                n = petTraitMechanicSpec.parameters.integer("next_skill_damage_percent");
                break;
            }
            case DIRECT_DAMAGE_AGILITY_TRADEOFF: {
                n = petTraitMechanicSpec.parameters.integer("direct_damage_percent");
                break;
            }
            case TARGET_HP_THRESHOLD_DAMAGE: {
                if (!PetSpeciesTraitMechanics.belowPercent(directDamageContext.damageReceiver.unit, petTraitMechanicSpec.parameters.integer("target_hp_below_percent"))) break;
                n = petTraitMechanicSpec.parameters.integer("damage_percent");
                break;
            }
            case OPPONENT_NON_DAMAGE_NEXT_ATTACK: {
                if (!battleUnit.traitBattleState.opponentNonDamageBonusArmed()) break;
                n = petTraitMechanicSpec.parameters.integer("next_attack_damage_percent");
                break;
            }
            case LOW_HP_DAMAGE_DEFENSE_TRADEOFF: {
                if (!PetSpeciesTraitMechanics.belowPercent(battleUnit, petTraitMechanicSpec.parameters.integer("hp_below_percent"))) break;
                n = petTraitMechanicSpec.parameters.integer("damage_percent");
                break;
            }
            case FIRST_DAMAGE_AFTER_ENTRY_BONUS: {
                if (!battleUnit.traitBattleState.firstDamageAfterEntryArmed()) break;
                n = petTraitMechanicSpec.parameters.integer("first_hit_damage_percent");
                break;
            }
        }
        return n == 0 ? directDamageContext : directDamageContext.withDamage(PetSpeciesTraitMechanics.positiveDamage(directDamageContext.damage, n));
    }

    public PetTraitEventContexts.DirectDamageContext modifyIncomingDirectDamage(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DirectDamageContext directDamageContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family != PetTraitMechanicFamily.DIRECT_DAMAGE_REDUCTION) {
            return directDamageContext;
        }
        return directDamageContext.withDamage(PetSpeciesTraitMechanics.positiveDamage(directDamageContext.damage, -petTraitMechanicSpec.parameters.integer("direct_damage_reduction_percent")));
    }

    public PetTraitEventContexts.DirectDamageContext modifyIncomingDamage(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DirectDamageContext directDamageContext) {
        PetSpeciesTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.HP_THRESHOLD_DAMAGE_REDUCTION);
        if (!directDamageContext.damageKind.isIncomingDamage() || !PetSpeciesTraitMechanics.atLeastPercent(directDamageContext.damageReceiver.unit, petTraitMechanicSpec.parameters.integer("hp_at_least_percent"))) {
            return directDamageContext;
        }
        return directDamageContext.withDamage(PetSpeciesTraitMechanics.positiveDamage(directDamageContext.damage, -petTraitMechanicSpec.parameters.integer("damage_reduction_percent")));
    }

    public int afterDirectDamage(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.DirectDamageContext directDamageContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (directDamageContext.damage <= 0) {
            return 0;
        }
        switch (petTraitMechanicSpec.family) {
            case AFTER_DIRECT_DAMAGE_NEXT_SKILL: {
                directDamageContext.damageReceiver.unit.traitBattleState.armNextDamagingSkillBonus();
                return 0;
            }
            case AFTER_RECEIVING_DIRECT_DAMAGE_AGILITY_WINDOW: {
                directDamageContext.damageReceiver.unit.traitBattleState.tryArmDirectDamageAgilityWindow(directDamageContext.roundIndex, petTraitMechanicSpec.parameters.integer("duration_turns"), petTraitMechanicSpec.parameters.integer("cooldown_turns"));
                return 0;
            }
            case DIRECT_DAMAGE_REFLECT_WITH_CAP: {
                if (directDamageContext.attacker == null || !directDamageContext.attacker.unit.alive()) {
                    return 0;
                }
                int n = PetSpeciesTraitMechanics.scalePercent(directDamageContext.damage, petTraitMechanicSpec.parameters.integer("reflect_damage_percent"));
                int n2 = PetSpeciesTraitMechanics.scalePercent(directDamageContext.attacker.unit.maxHp(), petTraitMechanicSpec.parameters.integer("attacker_max_hp_cap_percent"));
                return Math.min(Math.max(1, n), Math.max(1, n2));
            }
        }
        return 0;
    }

    public int afterSkillAction(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.SkillActionContext skillActionContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        BattleUnit battleUnit = skillActionContext.actor.unit;
        switch (petTraitMechanicSpec.family) {
            case AFTER_DIRECT_DAMAGE_NEXT_SKILL: {
                if (skillActionContext.damagingSkill) {
                    battleUnit.traitBattleState.consumeNextDamagingSkillBonus();
                }
                return 0;
            }
            case OPPONENT_NON_DAMAGE_NEXT_ATTACK: {
                if (skillActionContext.damagingSkill) {
                    battleUnit.traitBattleState.consumeOpponentNonDamageBonus();
                }
                return 0;
            }
            case NON_DAMAGE_SKILL_HEAL_COOLDOWN: {
                if (!skillActionContext.damagingSkill && battleUnit.alive() && battleUnit.traitBattleState.tryStartNonDamageHealCooldown(skillActionContext.roundIndex, petTraitMechanicSpec.parameters.integer("cooldown_turns"))) {
                    return PetSpeciesTraitMechanics.scalePercent(battleUnit.maxHp(), petTraitMechanicSpec.parameters.integer("heal_max_hp_percent"));
                }
                return 0;
            }
        }
        return 0;
    }

    public void afterOpponentSkillAction(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.SkillActionContext skillActionContext, PetTraitBattleParticipant petTraitBattleParticipant) {
        PetSpeciesTraitMechanics.requireFamily(petTraitMechanicSpec, PetTraitMechanicFamily.OPPONENT_NON_DAMAGE_NEXT_ATTACK);
        if (!skillActionContext.damagingSkill) {
            petTraitBattleParticipant.unit.traitBattleState.armOpponentNonDamageBonus();
        }
    }

    public void onRoundEnd(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitEventContexts.RoundEndContext roundEndContext) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family == PetTraitMechanicFamily.INTERVAL_PP_RESTORE && roundEndContext.subject.unit.alive() && roundEndContext.roundIndex > 0 && roundEndContext.roundIndex % petTraitMechanicSpec.parameters.integer("interval_turns") == 0) {
            roundEndContext.subject.unit.restoreLowestSkillPp(petTraitMechanicSpec.parameters.integer("restore_pp"));
        }
    }

    public void refreshDynamicStats(PetTraitMechanicSpec petTraitMechanicSpec, BattleUnit battleUnit, int n) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family != PetTraitMechanicFamily.PARALYSIS_RESIST_AGILITY_WINDOW && petTraitMechanicSpec.family != PetTraitMechanicFamily.AFTER_RECEIVING_DIRECT_DAMAGE_AGILITY_WINDOW && petTraitMechanicSpec.family != PetTraitMechanicFamily.LOW_HP_DAMAGE_DEFENSE_TRADEOFF) {
            return;
        }
        PetTraitBattleState petTraitBattleState = battleUnit.traitBattleState;
        if (!petTraitBattleState.staticTraitBaseCaptured()) {
            petTraitBattleState.captureStaticTraitBase(battleUnit.baseStats[3], battleUnit.baseStats[4]);
        }
        int n2 = petTraitBattleState.staticBaseDefense();
        int n3 = petTraitBattleState.staticBaseAgility();
        switch (petTraitMechanicSpec.family) {
            case PARALYSIS_RESIST_AGILITY_WINDOW: {
                if (!petTraitBattleState.paralysisAgilityActive(n)) break;
                n3 = PetSpeciesTraitMechanics.positiveStat(n3, petTraitMechanicSpec.parameters.integer("resist_agility_percent"));
                break;
            }
            case AFTER_RECEIVING_DIRECT_DAMAGE_AGILITY_WINDOW: {
                if (!petTraitBattleState.directDamageAgilityActive(n)) break;
                n3 = PetSpeciesTraitMechanics.positiveStat(n3, petTraitMechanicSpec.parameters.integer("agility_percent"));
                break;
            }
            case LOW_HP_DAMAGE_DEFENSE_TRADEOFF: {
                if (!PetSpeciesTraitMechanics.belowPercent(battleUnit, petTraitMechanicSpec.parameters.integer("hp_below_percent"))) break;
                n2 = PetSpeciesTraitMechanics.positiveStat(n2, petTraitMechanicSpec.parameters.integer("defense_percent"));
                break;
            }
        }
        battleUnit.baseStats[3] = BattleUnit.toShort(n2);
        battleUnit.baseStats[4] = BattleUnit.toShort(n3);
        battleUnit.restoreSourceStatusState();
    }

    public void requireSupported(PetTraitMechanicSpec petTraitMechanicSpec) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        switch (petTraitMechanicSpec.family) {
            case ACCURACY_DEFENSE_IGNORE: 
            case ACCURACY_DEBUFF_MITIGATION_FLOOR: 
            case MULTI_STATUS_RESISTANCE: 
            case PARALYSIS_RESIST_AGILITY_WINDOW: 
            case STAT_DEBUFF_AND_BIND_REDUCTION: 
            case AFTER_DIRECT_DAMAGE_NEXT_SKILL: 
            case DIRECT_DAMAGE_AGILITY_TRADEOFF: 
            case TARGET_HP_THRESHOLD_DAMAGE: 
            case OPPONENT_NON_DAMAGE_NEXT_ATTACK: 
            case LOW_HP_DAMAGE_DEFENSE_TRADEOFF: 
            case FIRST_DAMAGE_AFTER_ENTRY_BONUS: 
            case AFTER_RECEIVING_DIRECT_DAMAGE_AGILITY_WINDOW: 
            case DIRECT_DAMAGE_REFLECT_WITH_CAP: 
            case NON_DAMAGE_SKILL_HEAL_COOLDOWN: 
            case INTERVAL_PP_RESTORE: 
            case HP_THRESHOLD_DAMAGE_REDUCTION: 
            case DIRECT_DAMAGE_REDUCTION: 
            case EVASION_WITH_PASSIVE_CAP: 
            case OFFENSIVE_STATUS_CHANCE: {
                return;
            }
        }
        throw PetSpeciesTraitMechanics.unsupported(petTraitMechanicSpec, "species mechanic family");
    }

    private static boolean containsStatus(PetTraitMechanicSpec petTraitMechanicSpec, String string) {
        return petTraitMechanicSpec.parameters.stringList("statuses").contains(string);
    }

    private static boolean belowPercent(BattleUnit battleUnit, int n) {
        return (long)battleUnit.hp() * 100L < (long)battleUnit.maxHp() * (long)n;
    }

    private static boolean atLeastPercent(BattleUnit battleUnit, int n) {
        return (long)battleUnit.hp() * 100L >= (long)battleUnit.maxHp() * (long)n;
    }

    private static int positiveDamage(int n, int n2) {
        return n <= 0 ? 0 : Math.max(1, PetSpeciesTraitMechanics.adjustByPercent(n, n2));
    }

    private static int positiveStat(int n, int n2) {
        return Math.max(1, PetSpeciesTraitMechanics.adjustByPercent(n, n2));
    }

    private static int adjustByPercent(int n, int n2) {
        long l = (long)n * (100L + (long)n2) / 100L;
        return l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)l;
    }

    private static int scalePercent(int n, int n2) {
        long l = (long)Math.max(0, n) * (long)Math.max(0, n2) / 100L;
        return l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)l;
    }

    private static int clampPercent(int n) {
        return Math.max(0, Math.min(100, n));
    }

    private static void requireFamily(PetTraitMechanicSpec petTraitMechanicSpec, PetTraitMechanicFamily petTraitMechanicFamily) {
        PetSpeciesTraitMechanics.requireSpecies(petTraitMechanicSpec);
        if (petTraitMechanicSpec.family != petTraitMechanicFamily) {
            throw PetSpeciesTraitMechanics.unsupported(petTraitMechanicSpec, "expected family " + String.valueOf((Object)petTraitMechanicFamily));
        }
    }

    private static void requireSpecies(PetTraitMechanicSpec petTraitMechanicSpec) {
        if (petTraitMechanicSpec == null || petTraitMechanicSpec.slotType != PetTraitSlotType.SPECIES) {
            throw new IllegalArgumentException("Species trait mechanic spec is required.");
        }
    }

    private static IllegalStateException unsupported(PetTraitMechanicSpec petTraitMechanicSpec, String string) {
        return new IllegalStateException("Unsupported species Pet trait " + petTraitMechanicSpec.stableKey + ": " + string + ".");
    }
}

