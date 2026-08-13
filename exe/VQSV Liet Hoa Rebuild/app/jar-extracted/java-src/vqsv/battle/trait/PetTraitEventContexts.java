/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import vqsv.battle.trait.PetTraitBattleFormation;
import vqsv.battle.trait.PetTraitBattleParticipant;
import vqsv.battle.trait.PetTraitDamageKind;
import vqsv.battle.trait.PetTraitEventPhase;
import vqsv.battle.trait.PetTraitStatusOutcome;

public final class PetTraitEventContexts {
    private PetTraitEventContexts() {
    }

    private static PetTraitBattleParticipant require(PetTraitBattleParticipant petTraitBattleParticipant, String string) {
        if (petTraitBattleParticipant == null) {
            throw new IllegalArgumentException("Pet trait context requires " + string + ".");
        }
        return petTraitBattleParticipant;
    }

    private static PetTraitEventPhase requirePhase(PetTraitEventPhase petTraitEventPhase) {
        if (petTraitEventPhase == null) {
            throw new IllegalArgumentException("Pet trait context requires an event phase.");
        }
        return petTraitEventPhase;
    }

    private static PetTraitDamageKind requireDamageKind(PetTraitDamageKind petTraitDamageKind) {
        if (petTraitDamageKind == null) {
            throw new IllegalArgumentException("Pet trait context requires a damage kind.");
        }
        return petTraitDamageKind;
    }

    public static final class SwitchContext
    extends BaseContext {
        public final PetTraitBattleParticipant previous;
        public final PetTraitBattleParticipant next;
        public final boolean replacementAfterFaint;

        public SwitchContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, boolean bl) {
            super(petTraitBattleFormation, n, n2);
            if (petTraitBattleParticipant == null && petTraitBattleParticipant2 == null) {
                throw new IllegalArgumentException("Switch context requires a previous or next unit.");
            }
            this.previous = petTraitBattleParticipant;
            this.next = petTraitBattleParticipant2;
            this.replacementAfterFaint = bl;
        }
    }

    public static final class RoundEndContext
    extends BaseContext {
        public final PetTraitBattleParticipant subject;

        public RoundEndContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant) {
            super(petTraitBattleFormation, n, n2);
            this.subject = PetTraitEventContexts.require(petTraitBattleParticipant, "round-end subject");
        }
    }

    public static final class SkillActionContext
    extends BaseContext {
        public final PetTraitBattleParticipant actor;
        public final PetTraitBattleParticipant target;
        public final int skillId;
        public final boolean damagingSkill;
        public final boolean directDamage;
        public final boolean hit;
        public final int committedDamage;

        public SkillActionContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3, boolean bl, boolean bl2, boolean bl3, int n4) {
            super(petTraitBattleFormation, n, n2);
            this.actor = PetTraitEventContexts.require(petTraitBattleParticipant, "skill actor");
            this.target = petTraitBattleParticipant2;
            this.skillId = n3;
            this.damagingSkill = bl;
            this.directDamage = bl2;
            this.hit = bl3;
            this.committedDamage = n4;
        }
    }

    public static final class ReceivedHealingContext
    extends BaseContext {
        public final PetTraitBattleParticipant source;
        public final PetTraitBattleParticipant receiver;
        public final int amount;

        public ReceivedHealingContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3) {
            super(petTraitBattleFormation, n, n2);
            this.source = petTraitBattleParticipant;
            this.receiver = PetTraitEventContexts.require(petTraitBattleParticipant2, "healing receiver");
            this.amount = n3;
        }

        public ReceivedHealingContext withAmount(int n) {
            return new ReceivedHealingContext(this.formation, this.roundIndex, this.actionIndex, this.source, this.receiver, n);
        }
    }

    public static final class ExperienceContext
    extends BaseContext {
        public final PetTraitBattleParticipant subject;
        public final int multiplierPercent;
        public final boolean stackable;

        public ExperienceContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, int n3, boolean bl) {
            super(petTraitBattleFormation, n, n2);
            this.subject = PetTraitEventContexts.require(petTraitBattleParticipant, "experience subject");
            this.multiplierPercent = Math.max(0, n3);
            this.stackable = bl;
        }

        public ExperienceContext withMultiplier(int n, boolean bl) {
            return new ExperienceContext(this.formation, this.roundIndex, this.actionIndex, this.subject, n, bl);
        }
    }

    public static final class DamageCommittedContext
    extends BaseContext {
        public final PetTraitBattleParticipant source;
        public final PetTraitBattleParticipant receiver;
        public final int hpBefore;
        public final int hpAfter;
        public final PetTraitDamageKind damageKind;

        public DamageCommittedContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3, int n4, PetTraitDamageKind petTraitDamageKind) {
            super(petTraitBattleFormation, n, n2);
            this.source = petTraitBattleParticipant;
            this.receiver = PetTraitEventContexts.require(petTraitBattleParticipant2, "committed-damage receiver");
            this.hpBefore = Math.max(0, n3);
            this.hpAfter = Math.max(0, n4);
            this.damageKind = PetTraitEventContexts.requireDamageKind(petTraitDamageKind);
        }
    }

    public static final class DirectDamageContext
    extends BaseContext {
        public final PetTraitBattleParticipant attacker;
        public final PetTraitBattleParticipant damageSource;
        public final PetTraitBattleParticipant damageReceiver;
        public final int skillId;
        public final int damage;
        public final boolean directDamage;
        public final PetTraitDamageKind damageKind;
        public final PetTraitEventPhase phase;

        public DirectDamageContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3, int n4, boolean bl, PetTraitEventPhase petTraitEventPhase) {
            this(petTraitBattleFormation, n, n2, petTraitBattleParticipant, petTraitBattleParticipant2, n3, n4, bl ? PetTraitDamageKind.DIRECT : PetTraitDamageKind.TURN_DAMAGE, petTraitEventPhase);
        }

        public DirectDamageContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3, int n4, PetTraitDamageKind petTraitDamageKind, PetTraitEventPhase petTraitEventPhase) {
            super(petTraitBattleFormation, n, n2);
            this.damageKind = PetTraitEventContexts.requireDamageKind(petTraitDamageKind);
            if (this.damageKind.isDirectDamage() && petTraitBattleParticipant == null) {
                throw new IllegalArgumentException("Direct Pet trait damage context requires an attacker.");
            }
            this.attacker = petTraitBattleParticipant;
            this.damageSource = petTraitBattleParticipant;
            this.damageReceiver = PetTraitEventContexts.require(petTraitBattleParticipant2, "direct-damage receiver");
            this.skillId = n3;
            this.damage = n4;
            this.directDamage = this.damageKind.isDirectDamage();
            this.phase = PetTraitEventContexts.requirePhase(petTraitEventPhase);
        }

        public DirectDamageContext withDamage(int n) {
            return new DirectDamageContext(this.formation, this.roundIndex, this.actionIndex, this.damageSource, this.damageReceiver, this.skillId, n, this.damageKind, this.phase);
        }
    }

    public static final class StatusAttemptContext
    extends BaseContext {
        public final PetTraitBattleParticipant attacker;
        public final PetTraitBattleParticipant receiver;
        public final String statusKey;
        public final int chancePercent;
        public final int resistancePercent;
        public final int durationTurns;
        public final int magnitudePercent;
        public final PetTraitStatusOutcome outcome;
        public final PetTraitEventPhase phase;

        public StatusAttemptContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, String string, int n3, int n4, int n5, PetTraitEventPhase petTraitEventPhase) {
            this(petTraitBattleFormation, n, n2, petTraitBattleParticipant, petTraitBattleParticipant2, string, n3, n4, n5, 0, PetTraitStatusOutcome.PENDING, petTraitEventPhase);
        }

        public StatusAttemptContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, String string, int n3, int n4, int n5, int n6, PetTraitStatusOutcome petTraitStatusOutcome, PetTraitEventPhase petTraitEventPhase) {
            super(petTraitBattleFormation, n, n2);
            this.attacker = PetTraitEventContexts.require(petTraitBattleParticipant, "status attacker");
            this.receiver = PetTraitEventContexts.require(petTraitBattleParticipant2, "status receiver");
            this.statusKey = string == null ? "" : string;
            this.chancePercent = n3;
            this.resistancePercent = n4;
            this.durationTurns = n5;
            this.magnitudePercent = n6;
            this.outcome = petTraitStatusOutcome == null ? PetTraitStatusOutcome.PENDING : petTraitStatusOutcome;
            this.phase = PetTraitEventContexts.requirePhase(petTraitEventPhase);
        }

        public StatusAttemptContext withProjection(int n, int n2, int n3, int n4) {
            return new StatusAttemptContext(this.formation, this.roundIndex, this.actionIndex, this.attacker, this.receiver, this.statusKey, n, n2, n3, n4, this.outcome, this.phase);
        }
    }

    public static final class TargetDefenseContext
    extends BaseContext {
        public final PetTraitBattleParticipant attacker;
        public final PetTraitBattleParticipant target;
        public final int defenseIgnorePercent;

        public TargetDefenseContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3) {
            super(petTraitBattleFormation, n, n2);
            this.attacker = PetTraitEventContexts.require(petTraitBattleParticipant, "target-defense attacker");
            this.target = PetTraitEventContexts.require(petTraitBattleParticipant2, "target-defense target");
            this.defenseIgnorePercent = n3;
        }

        public TargetDefenseContext withDefenseIgnorePercent(int n) {
            return new TargetDefenseContext(this.formation, this.roundIndex, this.actionIndex, this.attacker, this.target, n);
        }
    }

    public static final class AccuracyEvasionContext
    extends BaseContext {
        public final PetTraitBattleParticipant attacker;
        public final PetTraitBattleParticipant target;
        public final int accuracyPercent;
        public final int evasionPercent;
        public final int accuracyDebuffPoints;

        public AccuracyEvasionContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3, int n4) {
            this(petTraitBattleFormation, n, n2, petTraitBattleParticipant, petTraitBattleParticipant2, n3, n4, 0);
        }

        public AccuracyEvasionContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, PetTraitBattleParticipant petTraitBattleParticipant2, int n3, int n4, int n5) {
            super(petTraitBattleFormation, n, n2);
            this.attacker = PetTraitEventContexts.require(petTraitBattleParticipant, "accuracy attacker");
            this.target = PetTraitEventContexts.require(petTraitBattleParticipant2, "evasion target");
            this.accuracyPercent = n3;
            this.evasionPercent = n4;
            this.accuracyDebuffPoints = Math.max(0, n5);
        }

        public AccuracyEvasionContext withAccuracyAndEvasion(int n, int n2) {
            return new AccuracyEvasionContext(this.formation, this.roundIndex, this.actionIndex, this.attacker, this.target, n, n2, this.accuracyDebuffPoints);
        }
    }

    public static final class PermanentStatContext
    extends BaseContext {
        public final PetTraitBattleParticipant subject;
        public final int maxHp;
        public final int strength;
        public final int defense;
        public final int agility;

        public PermanentStatContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant, int n3, int n4, int n5, int n6) {
            super(petTraitBattleFormation, n, n2);
            this.subject = PetTraitEventContexts.require(petTraitBattleParticipant, "stat subject");
            this.maxHp = n3;
            this.strength = n4;
            this.defense = n5;
            this.agility = n6;
        }

        public PermanentStatContext withStats(int n, int n2, int n3, int n4) {
            return new PermanentStatContext(this.formation, this.roundIndex, this.actionIndex, this.subject, n, n2, n3, n4);
        }
    }

    public static final class BattleEnterContext
    extends BaseContext {
        public final PetTraitBattleParticipant subject;

        public BattleEnterContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2, PetTraitBattleParticipant petTraitBattleParticipant) {
            super(petTraitBattleFormation, n, n2);
            this.subject = PetTraitEventContexts.require(petTraitBattleParticipant, "battle-enter subject");
        }
    }

    public static abstract class BaseContext {
        public final PetTraitBattleFormation formation;
        public final int roundIndex;
        public final int actionIndex;

        BaseContext(PetTraitBattleFormation petTraitBattleFormation, int n, int n2) {
            if (petTraitBattleFormation == null) {
                throw new IllegalArgumentException("Pet trait context requires a battle formation.");
            }
            this.formation = petTraitBattleFormation;
            this.roundIndex = n;
            this.actionIndex = n2;
        }
    }
}

