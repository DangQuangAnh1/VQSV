/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import vqsv.battle.trait.PetTraitCanonicalStatus;
import vqsv.battle.trait.PetTraitHook;

public final class PetTraitBattleState {
    private final Map<PetTraitHook, Integer> hookCounts = new EnumMap<PetTraitHook, Integer>(PetTraitHook.class);
    private int entryGeneration;
    private boolean firstDamageAfterEntryArmed;
    private int firstDamageAfterEntryConsumptions;
    private int directDamageReceivedEvents;
    private boolean permanentStatsApplied;
    private int passiveHealRoundIndex = Integer.MIN_VALUE;
    private int passiveHealingCommitted;
    private boolean staticTraitBaseCaptured;
    private int staticBaseDefense;
    private int staticBaseAgility;
    private boolean nextDamagingSkillBonusArmed;
    private int nextDamagingSkillBonusConsumptions;
    private boolean opponentNonDamageBonusArmed;
    private int opponentNonDamageBonusConsumptions;
    private int paralysisAgilityStartRound = Integer.MAX_VALUE;
    private int paralysisAgilityEndRound = Integer.MIN_VALUE;
    private int directDamageAgilityStartRound = Integer.MAX_VALUE;
    private int directDamageAgilityEndRound = Integer.MIN_VALUE;
    private int directDamageAgilityCooldownUntilRound = Integer.MIN_VALUE;
    private int nonDamageHealCooldownUntilRound = Integer.MIN_VALUE;
    private int reviveUses;
    private boolean lowHpThresholdAttempted;
    private final EnumSet<PetTraitCanonicalStatus> canonicalStatuses = EnumSet.noneOf(PetTraitCanonicalStatus.class);

    public void recordHook(PetTraitHook petTraitHook) {
        this.hookCounts.put(petTraitHook, this.hookCounts.getOrDefault((Object)petTraitHook, 0) + 1);
    }

    public int hookCount(PetTraitHook petTraitHook) {
        return this.hookCounts.getOrDefault((Object)petTraitHook, 0);
    }

    public void armFirstDamageAfterEntry() {
        ++this.entryGeneration;
        this.firstDamageAfterEntryArmed = true;
    }

    public boolean consumeFirstDamageAfterEntry() {
        if (!this.firstDamageAfterEntryArmed) {
            return false;
        }
        this.firstDamageAfterEntryArmed = false;
        ++this.firstDamageAfterEntryConsumptions;
        return true;
    }

    public void recordDirectDamageReceived() {
        ++this.directDamageReceivedEvents;
    }

    public int entryGeneration() {
        return this.entryGeneration;
    }

    public boolean firstDamageAfterEntryArmed() {
        return this.firstDamageAfterEntryArmed;
    }

    public int firstDamageAfterEntryConsumptions() {
        return this.firstDamageAfterEntryConsumptions;
    }

    public int directDamageReceivedEvents() {
        return this.directDamageReceivedEvents;
    }

    public boolean permanentStatsApplied() {
        return this.permanentStatsApplied;
    }

    public void markPermanentStatsApplied() {
        this.permanentStatsApplied = true;
    }

    public int claimPassiveHealing(int n, int n2, int n3) {
        if (this.passiveHealRoundIndex != n) {
            this.passiveHealRoundIndex = n;
            this.passiveHealingCommitted = 0;
        }
        int n4 = Math.max(0, n3 - this.passiveHealingCommitted);
        int n5 = Math.min(Math.max(0, n2), n4);
        this.passiveHealingCommitted += n5;
        return n5;
    }

    public int passiveHealingCommitted(int n) {
        return this.passiveHealRoundIndex == n ? this.passiveHealingCommitted : 0;
    }

    public void captureStaticTraitBase(int n, int n2) {
        if (this.staticTraitBaseCaptured) {
            return;
        }
        this.staticTraitBaseCaptured = true;
        this.staticBaseDefense = n;
        this.staticBaseAgility = n2;
    }

    public boolean staticTraitBaseCaptured() {
        return this.staticTraitBaseCaptured;
    }

    public int staticBaseDefense() {
        return this.staticBaseDefense;
    }

    public int staticBaseAgility() {
        return this.staticBaseAgility;
    }

    public void armNextDamagingSkillBonus() {
        this.nextDamagingSkillBonusArmed = true;
    }

    public boolean nextDamagingSkillBonusArmed() {
        return this.nextDamagingSkillBonusArmed;
    }

    public boolean consumeNextDamagingSkillBonus() {
        if (!this.nextDamagingSkillBonusArmed) {
            return false;
        }
        this.nextDamagingSkillBonusArmed = false;
        ++this.nextDamagingSkillBonusConsumptions;
        return true;
    }

    public int nextDamagingSkillBonusConsumptions() {
        return this.nextDamagingSkillBonusConsumptions;
    }

    public void armOpponentNonDamageBonus() {
        this.opponentNonDamageBonusArmed = true;
    }

    public boolean opponentNonDamageBonusArmed() {
        return this.opponentNonDamageBonusArmed;
    }

    public boolean consumeOpponentNonDamageBonus() {
        if (!this.opponentNonDamageBonusArmed) {
            return false;
        }
        this.opponentNonDamageBonusArmed = false;
        ++this.opponentNonDamageBonusConsumptions;
        return true;
    }

    public int opponentNonDamageBonusConsumptions() {
        return this.opponentNonDamageBonusConsumptions;
    }

    public void armParalysisAgilityWindow(int n, int n2) {
        this.paralysisAgilityStartRound = n + 1;
        this.paralysisAgilityEndRound = this.paralysisAgilityStartRound + Math.max(1, n2);
    }

    public boolean paralysisAgilityActive(int n) {
        return n >= this.paralysisAgilityStartRound && n < this.paralysisAgilityEndRound;
    }

    public boolean tryArmDirectDamageAgilityWindow(int n, int n2, int n3) {
        if (n < this.directDamageAgilityCooldownUntilRound) {
            return false;
        }
        this.directDamageAgilityStartRound = n;
        this.directDamageAgilityEndRound = n + Math.max(1, n2);
        this.directDamageAgilityCooldownUntilRound = n + Math.max(0, n3);
        return true;
    }

    public boolean directDamageAgilityActive(int n) {
        return n >= this.directDamageAgilityStartRound && n < this.directDamageAgilityEndRound;
    }

    public int directDamageAgilityCooldownUntilRound() {
        return this.directDamageAgilityCooldownUntilRound;
    }

    public boolean tryStartNonDamageHealCooldown(int n, int n2) {
        if (n < this.nonDamageHealCooldownUntilRound) {
            return false;
        }
        this.nonDamageHealCooldownUntilRound = n + Math.max(0, n2);
        return true;
    }

    public int nonDamageHealCooldownUntilRound() {
        return this.nonDamageHealCooldownUntilRound;
    }

    public boolean canUseRevive(int n) {
        return this.reviveUses < Math.max(0, n);
    }

    public void recordReviveUse() {
        ++this.reviveUses;
    }

    public int reviveUses() {
        return this.reviveUses;
    }

    public boolean claimLowHpThresholdAttempt() {
        if (this.lowHpThresholdAttempted) {
            return false;
        }
        this.lowHpThresholdAttempted = true;
        return true;
    }

    public boolean lowHpThresholdAttempted() {
        return this.lowHpThresholdAttempted;
    }

    public void setCanonicalStatus(PetTraitCanonicalStatus petTraitCanonicalStatus, boolean bl) {
        if (petTraitCanonicalStatus == null) {
            throw new IllegalArgumentException("Canonical Pet trait status is required.");
        }
        if (bl) {
            this.canonicalStatuses.add(petTraitCanonicalStatus);
        } else {
            this.canonicalStatuses.remove((Object)petTraitCanonicalStatus);
        }
    }

    public boolean hasCanonicalStatus(String string) {
        PetTraitCanonicalStatus petTraitCanonicalStatus = PetTraitCanonicalStatus.fromStableKey(string);
        return petTraitCanonicalStatus != null && this.canonicalStatuses.contains((Object)petTraitCanonicalStatus);
    }
}

