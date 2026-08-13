/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import vqsv.battle.model.BattleUnit;
import vqsv.battle.trait.PetPhysicalTraitMechanics;
import vqsv.battle.trait.PetSpeciesTraitMechanics;
import vqsv.battle.trait.PetTraitBattleFormation;
import vqsv.battle.trait.PetTraitBattleParticipant;
import vqsv.battle.trait.PetTraitEventContexts;
import vqsv.battle.trait.PetTraitEventPhase;
import vqsv.battle.trait.PetTraitHook;
import vqsv.battle.trait.PetTraitMechanicFamily;
import vqsv.battle.trait.PetTraitMechanicRegistry;
import vqsv.battle.trait.PetTraitMechanicSpec;
import vqsv.battle.trait.PetTraitMechanicsProfile;

public final class PetTraitLifecycleDispatcher {
    private final PetTraitMechanicsProfile profile;
    private final PetTraitMechanicRegistry registry;
    private final PetPhysicalTraitMechanics physicalMechanics;
    private final PetSpeciesTraitMechanics speciesMechanics;
    private final List<String> probeTrace = new ArrayList<String>();

    public PetTraitLifecycleDispatcher(PetTraitMechanicsProfile petTraitMechanicsProfile) {
        int n;
        if (petTraitMechanicsProfile == null) {
            throw new IllegalArgumentException("Pet trait dispatcher requires a mechanics profile.");
        }
        this.profile = petTraitMechanicsProfile;
        this.registry = PetTraitMechanicRegistry.instance();
        this.physicalMechanics = new PetPhysicalTraitMechanics();
        this.speciesMechanics = new PetSpeciesTraitMechanics();
        for (n = 0; n < 19; ++n) {
            this.physicalMechanics.requireSupported(this.registry.physical(n));
        }
        for (n = 0; n < 20; ++n) {
            this.speciesMechanics.requireSupported(this.registry.species(n));
        }
    }

    public PetTraitMechanicsProfile profile() {
        return this.profile;
    }

    public void onBattleEnter(PetTraitEventContexts.BattleEnterContext battleEnterContext) {
        if (!this.enabled()) {
            return;
        }
        this.record(battleEnterContext.subject, PetTraitHook.ON_BATTLE_ENTER, battleEnterContext);
        if (this.ownsFamily(battleEnterContext.subject.unit, PetTraitMechanicFamily.FIRST_DAMAGE_AFTER_ENTRY_BONUS)) {
            battleEnterContext.subject.unit.traitBattleState.armFirstDamageAfterEntry();
        }
    }

    public PetTraitEventContexts.PermanentStatContext modifyPermanentStats(PetTraitEventContexts.PermanentStatContext permanentStatContext) {
        PetTraitMechanicSpec petTraitMechanicSpec;
        if (!this.enabled()) {
            return permanentStatContext;
        }
        this.record(permanentStatContext.subject, PetTraitHook.MODIFY_PERMANENT_STATS, permanentStatContext);
        PetTraitEventContexts.PermanentStatContext permanentStatContext2 = permanentStatContext;
        PetTraitMechanicSpec petTraitMechanicSpec2 = this.physicalSpec(permanentStatContext.subject.unit, PetTraitHook.MODIFY_PERMANENT_STATS);
        if (petTraitMechanicSpec2 != null) {
            permanentStatContext2 = this.physicalMechanics.modifyPermanentStats(petTraitMechanicSpec2, permanentStatContext2);
        }
        return (petTraitMechanicSpec = this.speciesSpec(permanentStatContext.subject.unit, PetTraitHook.MODIFY_PERMANENT_STATS)) == null ? permanentStatContext2 : this.speciesMechanics.modifyPermanentStats(petTraitMechanicSpec, permanentStatContext2);
    }

    public PetTraitEventContexts.AccuracyEvasionContext modifyAccuracyAndEvasion(PetTraitEventContexts.AccuracyEvasionContext accuracyEvasionContext) {
        PetTraitMechanicSpec petTraitMechanicSpec;
        PetTraitMechanicSpec petTraitMechanicSpec2;
        if (!this.enabled()) {
            return accuracyEvasionContext;
        }
        this.record(accuracyEvasionContext.attacker, PetTraitHook.MODIFY_ACCURACY_AND_EVASION, accuracyEvasionContext);
        this.record(accuracyEvasionContext.target, PetTraitHook.MODIFY_ACCURACY_AND_EVASION, accuracyEvasionContext);
        PetTraitEventContexts.AccuracyEvasionContext accuracyEvasionContext2 = accuracyEvasionContext;
        PetTraitMechanicSpec petTraitMechanicSpec3 = this.physicalSpec(accuracyEvasionContext.attacker.unit, PetTraitHook.MODIFY_ACCURACY_AND_EVASION);
        if (petTraitMechanicSpec3 != null) {
            accuracyEvasionContext2 = this.physicalMechanics.modifyAccuracy(petTraitMechanicSpec3, accuracyEvasionContext2);
        }
        if ((petTraitMechanicSpec2 = this.speciesSpec(accuracyEvasionContext.attacker.unit, PetTraitHook.MODIFY_ACCURACY_AND_EVASION)) != null) {
            accuracyEvasionContext2 = this.speciesMechanics.modifyAttackerAccuracy(petTraitMechanicSpec2, accuracyEvasionContext2);
        }
        return (petTraitMechanicSpec = this.speciesSpec(accuracyEvasionContext.target.unit, PetTraitHook.MODIFY_ACCURACY_AND_EVASION)) == null ? accuracyEvasionContext2 : this.speciesMechanics.modifyTargetEvasion(petTraitMechanicSpec, accuracyEvasionContext2);
    }

    public PetTraitEventContexts.TargetDefenseContext modifyTargetDefense(PetTraitEventContexts.TargetDefenseContext targetDefenseContext) {
        if (!this.enabled()) {
            return targetDefenseContext;
        }
        this.record(targetDefenseContext.attacker, PetTraitHook.MODIFY_TARGET_DEFENSE, targetDefenseContext);
        PetTraitMechanicSpec petTraitMechanicSpec = this.speciesSpec(targetDefenseContext.attacker.unit, PetTraitHook.MODIFY_TARGET_DEFENSE);
        return petTraitMechanicSpec == null ? targetDefenseContext : this.speciesMechanics.modifyTargetDefense(petTraitMechanicSpec, targetDefenseContext);
    }

    public PetTraitEventContexts.StatusAttemptContext modifyStatusChanceAndResistance(PetTraitEventContexts.StatusAttemptContext statusAttemptContext) {
        PetTraitMechanicSpec petTraitMechanicSpec;
        if (!this.enabled()) {
            return statusAttemptContext;
        }
        this.record(statusAttemptContext.attacker, PetTraitHook.MODIFY_STATUS_CHANCE_AND_RESISTANCE, statusAttemptContext);
        this.record(statusAttemptContext.receiver, PetTraitHook.MODIFY_STATUS_CHANCE_AND_RESISTANCE, statusAttemptContext);
        PetTraitEventContexts.StatusAttemptContext statusAttemptContext2 = statusAttemptContext;
        PetTraitMechanicSpec petTraitMechanicSpec2 = this.speciesSpec(statusAttemptContext.attacker.unit, PetTraitHook.MODIFY_STATUS_CHANCE_AND_RESISTANCE);
        if (petTraitMechanicSpec2 != null) {
            statusAttemptContext2 = this.speciesMechanics.modifyAttackerStatus(petTraitMechanicSpec2, statusAttemptContext2);
        }
        return (petTraitMechanicSpec = this.speciesSpec(statusAttemptContext.receiver.unit, PetTraitHook.MODIFY_STATUS_CHANCE_AND_RESISTANCE)) == null ? statusAttemptContext2 : this.speciesMechanics.modifyReceiverStatus(petTraitMechanicSpec, statusAttemptContext2);
    }

    public void afterStatusAttempt(PetTraitEventContexts.StatusAttemptContext statusAttemptContext) {
        if (!this.enabled() || statusAttemptContext.phase != PetTraitEventPhase.POST_COMMIT) {
            return;
        }
        PetTraitMechanicSpec petTraitMechanicSpec = this.speciesSpec(statusAttemptContext.receiver.unit, PetTraitHook.MODIFY_STATUS_CHANCE_AND_RESISTANCE);
        if (petTraitMechanicSpec != null) {
            this.speciesMechanics.afterStatusAttempt(petTraitMechanicSpec, statusAttemptContext);
        }
    }

    public PetTraitEventContexts.DirectDamageContext modifyOutgoingDirectDamage(PetTraitEventContexts.DirectDamageContext directDamageContext) {
        if (this.enabled() && directDamageContext.directDamage && directDamageContext.phase == PetTraitEventPhase.PRE_COMMIT) {
            PetTraitMechanicSpec petTraitMechanicSpec;
            this.record(directDamageContext.attacker, PetTraitHook.MODIFY_OUTGOING_DIRECT_DAMAGE, directDamageContext);
            PetTraitEventContexts.DirectDamageContext directDamageContext2 = directDamageContext;
            PetTraitMechanicSpec petTraitMechanicSpec2 = this.physicalSpec(directDamageContext.attacker.unit, PetTraitHook.MODIFY_OUTGOING_DIRECT_DAMAGE);
            if (petTraitMechanicSpec2 != null) {
                directDamageContext2 = this.physicalMechanics.modifyOutgoingDamage(petTraitMechanicSpec2, directDamageContext2);
            }
            return (petTraitMechanicSpec = this.speciesSpec(directDamageContext.attacker.unit, PetTraitHook.MODIFY_OUTGOING_DIRECT_DAMAGE)) == null ? directDamageContext2 : this.speciesMechanics.modifyOutgoingDirectDamage(petTraitMechanicSpec, directDamageContext2);
        }
        return directDamageContext;
    }

    public PetTraitEventContexts.DirectDamageContext modifyIncomingDirectDamage(PetTraitEventContexts.DirectDamageContext directDamageContext) {
        if (this.enabled() && directDamageContext.directDamage && directDamageContext.phase == PetTraitEventPhase.PRE_COMMIT) {
            PetTraitMechanicSpec petTraitMechanicSpec;
            this.record(directDamageContext.damageReceiver, PetTraitHook.MODIFY_INCOMING_DIRECT_DAMAGE, directDamageContext);
            PetTraitEventContexts.DirectDamageContext directDamageContext2 = directDamageContext;
            PetTraitMechanicSpec petTraitMechanicSpec2 = this.physicalSpec(directDamageContext.damageReceiver.unit, PetTraitHook.MODIFY_INCOMING_DIRECT_DAMAGE);
            if (petTraitMechanicSpec2 != null) {
                directDamageContext2 = this.physicalMechanics.modifyIncomingDirectDamage(petTraitMechanicSpec2, directDamageContext2);
            }
            if ((petTraitMechanicSpec = this.speciesSpec(directDamageContext.damageReceiver.unit, PetTraitHook.MODIFY_INCOMING_DIRECT_DAMAGE)) != null) {
                return this.speciesMechanics.modifyIncomingDirectDamage(petTraitMechanicSpec, directDamageContext2);
            }
            return directDamageContext2;
        }
        return directDamageContext;
    }

    public PetTraitEventContexts.DirectDamageContext modifyIncomingDamage(PetTraitEventContexts.DirectDamageContext directDamageContext) {
        if (this.enabled() && directDamageContext.damageKind.isIncomingDamage() && directDamageContext.phase == PetTraitEventPhase.PRE_COMMIT) {
            this.record(directDamageContext.damageReceiver, PetTraitHook.MODIFY_INCOMING_DAMAGE, directDamageContext);
            PetTraitMechanicSpec petTraitMechanicSpec = this.speciesSpec(directDamageContext.damageReceiver.unit, PetTraitHook.MODIFY_INCOMING_DAMAGE);
            if (petTraitMechanicSpec != null) {
                return this.speciesMechanics.modifyIncomingDamage(petTraitMechanicSpec, directDamageContext);
            }
        }
        return directDamageContext;
    }

    public int afterDirectDamage(PetTraitEventContexts.DirectDamageContext directDamageContext) {
        if (!this.enabled() || !directDamageContext.directDamage || directDamageContext.phase != PetTraitEventPhase.POST_COMMIT) {
            return 0;
        }
        this.record(directDamageContext.damageReceiver, PetTraitHook.AFTER_DIRECT_DAMAGE, directDamageContext);
        int n = 0;
        PetTraitMechanicSpec petTraitMechanicSpec = this.speciesSpec(directDamageContext.damageReceiver.unit, PetTraitHook.AFTER_DIRECT_DAMAGE);
        if (petTraitMechanicSpec != null) {
            n = this.speciesMechanics.afterDirectDamage(petTraitMechanicSpec, directDamageContext);
        }
        if (this.ownsFamily(directDamageContext.damageReceiver.unit, PetTraitMechanicFamily.AFTER_RECEIVING_DIRECT_DAMAGE_AGILITY_WINDOW)) {
            directDamageContext.damageReceiver.unit.traitBattleState.recordDirectDamageReceived();
        }
        return n;
    }

    public void afterDamage(PetTraitEventContexts.DamageCommittedContext damageCommittedContext) {
        if (!this.enabled() || damageCommittedContext.hpAfter >= damageCommittedContext.hpBefore) {
            return;
        }
        this.record(damageCommittedContext.receiver, PetTraitHook.AFTER_DAMAGE, damageCommittedContext);
        PetTraitMechanicSpec petTraitMechanicSpec = this.physicalSpec(damageCommittedContext.receiver.unit, PetTraitHook.AFTER_DAMAGE);
        if (petTraitMechanicSpec != null) {
            this.physicalMechanics.afterDamage(petTraitMechanicSpec, damageCommittedContext);
        }
    }

    public PetTraitEventContexts.ExperienceContext modifyExperience(PetTraitEventContexts.ExperienceContext experienceContext) {
        if (!this.enabled()) {
            return experienceContext;
        }
        this.record(experienceContext.subject, PetTraitHook.MODIFY_EXPERIENCE, experienceContext);
        PetTraitMechanicSpec petTraitMechanicSpec = this.physicalSpec(experienceContext.subject.unit, PetTraitHook.MODIFY_EXPERIENCE);
        return petTraitMechanicSpec == null ? experienceContext : this.physicalMechanics.modifyExperience(petTraitMechanicSpec, experienceContext);
    }

    public PetTraitEventContexts.ReceivedHealingContext modifyReceivedHealing(PetTraitEventContexts.ReceivedHealingContext receivedHealingContext) {
        if (!this.enabled()) {
            return receivedHealingContext;
        }
        this.record(receivedHealingContext.receiver, PetTraitHook.MODIFY_RECEIVED_HEALING, receivedHealingContext);
        PetTraitMechanicSpec petTraitMechanicSpec = this.physicalSpec(receivedHealingContext.receiver.unit, PetTraitHook.MODIFY_RECEIVED_HEALING);
        if (petTraitMechanicSpec != null) {
            return this.physicalMechanics.modifyReceivedHealing(petTraitMechanicSpec, receivedHealingContext);
        }
        return receivedHealingContext;
    }

    public int afterSkillAction(PetTraitEventContexts.SkillActionContext skillActionContext) {
        if (!this.enabled()) {
            return 0;
        }
        this.record(skillActionContext.actor, PetTraitHook.AFTER_SKILL_ACTION, skillActionContext);
        int n = 0;
        PetTraitMechanicSpec petTraitMechanicSpec = this.speciesSpec(skillActionContext.actor.unit, PetTraitHook.AFTER_SKILL_ACTION);
        if (petTraitMechanicSpec != null) {
            n = this.speciesMechanics.afterSkillAction(petTraitMechanicSpec, skillActionContext);
        }
        if (skillActionContext.damagingSkill && skillActionContext.hit && skillActionContext.committedDamage > 0 && this.ownsFamily(skillActionContext.actor.unit, PetTraitMechanicFamily.FIRST_DAMAGE_AFTER_ENTRY_BONUS)) {
            skillActionContext.actor.unit.traitBattleState.consumeFirstDamageAfterEntry();
        }
        return n;
    }

    public void afterOpponentSkillAction(PetTraitEventContexts.SkillActionContext skillActionContext, PetTraitBattleParticipant petTraitBattleParticipant) {
        if (!this.enabled() || petTraitBattleParticipant == null || petTraitBattleParticipant.ownerSide == skillActionContext.actor.ownerSide) {
            return;
        }
        PetTraitMechanicSpec petTraitMechanicSpec = this.speciesSpec(petTraitBattleParticipant.unit, PetTraitHook.AFTER_SKILL_ACTION);
        if (petTraitMechanicSpec != null && petTraitMechanicSpec.family == PetTraitMechanicFamily.OPPONENT_NON_DAMAGE_NEXT_ATTACK) {
            this.speciesMechanics.afterOpponentSkillAction(petTraitMechanicSpec, skillActionContext, petTraitBattleParticipant);
        }
    }

    public void onRoundEnd(PetTraitEventContexts.RoundEndContext roundEndContext) {
        PetTraitMechanicSpec petTraitMechanicSpec;
        if (!this.enabled()) {
            return;
        }
        this.record(roundEndContext.subject, PetTraitHook.ON_ROUND_END, roundEndContext);
        PetTraitMechanicSpec petTraitMechanicSpec2 = this.physicalSpec(roundEndContext.subject.unit, PetTraitHook.ON_ROUND_END);
        if (petTraitMechanicSpec2 != null) {
            this.physicalMechanics.onRoundEnd(petTraitMechanicSpec2, roundEndContext);
        }
        if ((petTraitMechanicSpec = this.speciesSpec(roundEndContext.subject.unit, PetTraitHook.ON_ROUND_END)) != null) {
            this.speciesMechanics.onRoundEnd(petTraitMechanicSpec, roundEndContext);
        }
        this.refreshDynamicStats(roundEndContext.subject, roundEndContext.roundIndex + 1);
    }

    public void onSwitchOut(PetTraitEventContexts.SwitchContext switchContext) {
        if (this.enabled() && switchContext.previous != null) {
            this.record(switchContext.previous, PetTraitHook.ON_SWITCH_OUT, switchContext);
        }
    }

    public void onSwitchIn(PetTraitEventContexts.SwitchContext switchContext) {
        if (!this.enabled() || switchContext.next == null) {
            return;
        }
        this.record(switchContext.next, PetTraitHook.ON_SWITCH_IN, switchContext);
        if (this.ownsFamily(switchContext.next.unit, PetTraitMechanicFamily.FIRST_DAMAGE_AFTER_ENTRY_BONUS)) {
            switchContext.next.unit.traitBattleState.armFirstDamageAfterEntry();
        }
    }

    public List<String> probeTrace() {
        return Collections.unmodifiableList(new ArrayList<String>(this.probeTrace));
    }

    public void refreshDynamicStats(PetTraitBattleParticipant petTraitBattleParticipant, int n) {
        if (!this.enabled() || petTraitBattleParticipant == null) {
            return;
        }
        PetTraitMechanicSpec petTraitMechanicSpec = this.registry.species(petTraitBattleParticipant.unit.speciesTraitId);
        if (petTraitMechanicSpec != null) {
            this.speciesMechanics.refreshDynamicStats(petTraitMechanicSpec, petTraitBattleParticipant.unit, n);
        }
    }

    public int projectPassiveHealing(PetTraitBattleFormation petTraitBattleFormation, PetTraitBattleParticipant petTraitBattleParticipant, int n, int n2, int n3) {
        if (!this.enabled() || petTraitBattleParticipant == null || n3 <= 0 || !petTraitBattleParticipant.unit.alive()) {
            return 0;
        }
        PetTraitEventContexts.ReceivedHealingContext receivedHealingContext = this.modifyReceivedHealing(new PetTraitEventContexts.ReceivedHealingContext(petTraitBattleFormation, n, n2, petTraitBattleParticipant, petTraitBattleParticipant, n3));
        PetTraitMechanicSpec petTraitMechanicSpec = this.registry.physical(10);
        int n4 = petTraitMechanicSpec.parameters.integer("passive_heal_cap_percent");
        int n5 = petTraitBattleParticipant.unit.maxHp() * n4 / 100;
        int n6 = Math.max(0, petTraitBattleParticipant.unit.maxHp() - petTraitBattleParticipant.unit.hp());
        return petTraitBattleParticipant.unit.traitBattleState.claimPassiveHealing(n, Math.min(n6, receivedHealingContext.amount), n5);
    }

    private boolean enabled() {
        return this.profile.verificationEnabled();
    }

    private boolean ownsFamily(BattleUnit battleUnit, PetTraitMechanicFamily petTraitMechanicFamily) {
        PetTraitMechanicSpec petTraitMechanicSpec = this.registry.physical(battleUnit.physicalTraitId);
        PetTraitMechanicSpec petTraitMechanicSpec2 = this.registry.species(battleUnit.speciesTraitId);
        return petTraitMechanicSpec != null && petTraitMechanicSpec.family == petTraitMechanicFamily || petTraitMechanicSpec2 != null && petTraitMechanicSpec2.family == petTraitMechanicFamily;
    }

    private PetTraitMechanicSpec physicalSpec(BattleUnit battleUnit, PetTraitHook petTraitHook) {
        PetTraitMechanicSpec petTraitMechanicSpec = this.registry.physical(battleUnit.physicalTraitId);
        return petTraitMechanicSpec != null && petTraitMechanicSpec.hasHook(petTraitHook) ? petTraitMechanicSpec : null;
    }

    private PetTraitMechanicSpec speciesSpec(BattleUnit battleUnit, PetTraitHook petTraitHook) {
        PetTraitMechanicSpec petTraitMechanicSpec = this.registry.species(battleUnit.speciesTraitId);
        return petTraitMechanicSpec != null && petTraitMechanicSpec.hasHook(petTraitHook) ? petTraitMechanicSpec : null;
    }

    private void record(PetTraitBattleParticipant petTraitBattleParticipant, PetTraitHook petTraitHook, PetTraitEventContexts.BaseContext baseContext) {
        for (PetTraitMechanicSpec petTraitMechanicSpec : this.specs(petTraitBattleParticipant.unit)) {
            if (!petTraitMechanicSpec.hasHook(petTraitHook)) continue;
            petTraitBattleParticipant.unit.traitBattleState.recordHook(petTraitHook);
            this.probeTrace.add(String.valueOf((Object)baseContext.formation) + ":r" + baseContext.roundIndex + ":a" + baseContext.actionIndex + ":slot" + petTraitBattleParticipant.slot + ":side" + petTraitBattleParticipant.ownerSide + ":" + String.valueOf((Object)petTraitHook) + ":" + petTraitMechanicSpec.stableKey);
        }
    }

    private List<PetTraitMechanicSpec> specs(BattleUnit battleUnit) {
        ArrayList<PetTraitMechanicSpec> arrayList = new ArrayList<PetTraitMechanicSpec>(2);
        PetTraitMechanicSpec petTraitMechanicSpec = this.registry.physical(battleUnit.physicalTraitId);
        PetTraitMechanicSpec petTraitMechanicSpec2 = this.registry.species(battleUnit.speciesTraitId);
        if (petTraitMechanicSpec != null) {
            arrayList.add(petTraitMechanicSpec);
        }
        if (petTraitMechanicSpec2 != null) {
            arrayList.add(petTraitMechanicSpec2);
        }
        return arrayList;
    }
}

