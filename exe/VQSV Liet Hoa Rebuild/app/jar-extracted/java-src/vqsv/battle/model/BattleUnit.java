/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.IntUnaryOperator;
import vqsv.battle.data.BattleHeldItemRow;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.BattleStatusRow;
import vqsv.battle.data.EvolutionStatFloor;
import vqsv.battle.data.LearnThresholdRow;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.battle.data.UnifiedSkillLearnsetCatalog;
import vqsv.battle.data.UnifiedSkillProfile;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.battle.model.BattleBadgeProfile;
import vqsv.battle.model.BattleDamageResult;
import vqsv.battle.model.BattleItemUseResult;
import vqsv.battle.model.BattlePendingDebuff;
import vqsv.battle.model.BattlePetSnapshot;
import vqsv.battle.model.BattleRandom;
import vqsv.battle.model.LietHoaSkillMechanics;
import vqsv.battle.model.SourceCompatibleBattleRandom;
import vqsv.battle.model.UnifiedSkillMechanics;
import vqsv.battle.model.VqsvBattleEffectLogic;
import vqsv.battle.trait.PetTraitBattleState;
import vqsv.battle.trait.PetTraitCanonicalStatus;
import vqsv.battle.trait.PetTraitPermanentStatResolver;
import vqsv.battle.trait.PetTraitStatusAttemptBridge;
import vqsv.pet.PetQuality;
import vqsv.pet.data.PetTaxonomyCatalog;
import vqsv.pet.data.PetTaxonomyEntry;
import vqsv.pet.data.PetTraitRoller;
import vqsv.status.LietHoaDebuffMechanics;
import vqsv.status.RainbowCharmCorrosionMechanics;
import vqsv.status.RainbowControlMechanics;
import vqsv.status.RainbowStatusCatalog;
import vqsv.status.StatusCommandRestrictions;
import vqsv.status.StatusInstance;
import vqsv.status.StatusLifecycle;
import vqsv.status.StatusState;

public final class BattleUnit {
    private static final BattleRandom FALLBACK_DAMAGE_RANDOM = new SourceCompatibleBattleRandom();
    private static final int[] SOURCE_FINAL_VISUAL_BY_ELEMENT = new int[]{-1, -1, -1, -1, -1, -1, -1};
    private static BattleRandom activeDamageRandom = FALLBACK_DAMAGE_RANDOM;
    private static List<String> randomTrace;
    private static String randomTraceContext;
    public static final int STAT_QUALITY = 0;
    public static final int STAT_HP = 1;
    public static final int STAT_ATTACK = 2;
    public static final int STAT_DEFENSE = 3;
    public static final int STAT_SPEED = 4;
    public static final int STAT_FORM = 5;
    public static final int STAT_SIDE_FLAG = 6;
    public final short[] baseStats = new short[23];
    public final short[] currentStats = new short[23];
    public final short[][] buffSlots = new short[16][5];
    public final short[][] debuffSlots = new short[11][5];
    public final byte[][] activeEffectQueue = new byte[][]{{-1, -1, -1}, {-1, -1, -1}};
    public final byte[] activeEffectCount = new byte[2];
    public final short[] skillPp = new short[5];
    public final int[] skillIds = new int[5];
    public final short[] previewStats = new short[4];
    public final short[] effectScratch = new short[16];
    public final StatusState statusState = new StatusState();
    public int speciesId;
    public int level;
    public int exp;
    public int visualSpriteId;
    public int ownerSide;
    public int formationSlot = -1;
    public byte skillCount;
    public int selectedSkillId = -1;
    public byte selectedTargetSlot;
    public byte natureType;
    public int physicalTraitId = -1;
    public int speciesTraitId = -1;
    public final PetTraitBattleState traitBattleState = new PetTraitBattleState();
    public boolean turnUsed;
    public BattleUnit target;
    public int sourcePassiveTargetDefensePercent;
    public int sourcePassiveHitCheckSpeedBonus;
    public int sourcePassiveDamagePercent;
    public boolean sourcePassiveDebuffDurationHalve;
    private boolean receivedDamageSinceAction;
    private int sourcePassiveMaxHpPercent;
    private int sourcePassiveBaseDefensePercent;
    private int sourcePassiveRoundGrowthPercent;
    private int sourcePassiveRoundGrowthCap;
    private int sourcePassiveRoundGrowthCurrent;
    private boolean sourceBadgeProfileApplied;
    private int rainbowCharmSealedSkillSlots;
    private int rainbowCharmDefenseBonusPercent;
    private int rainbowCharmCorrosionBonusPercent;
    private int rainbowCharmParalysisExtensionChance;
    private int rainbowCharmParalysisExtensionTurns;

    public BattleUnit() {
        Arrays.fill(this.skillIds, -1);
    }

    public static BattleUnit enemyFromEncounter(int[] nArray) {
        int n = nArray.length > 0 ? nArray[0] : -1;
        int n2 = nArray.length > 1 ? nArray[1] : 1;
        int n3 = nArray.length > 2 ? nArray[2] : 3;
        short s = (short)(nArray.length > 3 ? nArray[3] : -1);
        BattleUnit battleUnit = BattleUnit.fromSpecies(n, n2, (short)-1, (byte)1, s, (byte)n3, null);
        String string = System.getProperty("vqsv.capture.enemyPhysicalTrait");
        battleUnit.physicalTraitId = string == null ? PetTraitRoller.instance().rollNew() : PetTraitRoller.instance().requireValid(Integer.parseInt(string));
        battleUnit.applyProductionPermanentTraitStats();
        return battleUnit;
    }

    public static BattleUnit playerFromPets(List<BattlePetSnapshot> list) {
        if (list.isEmpty()) {
            throw new IllegalStateException("BattleUnit requires at least one pet snapshot");
        }
        BattleUnit battleUnit = BattleUnit.fromPet(list.get(0), (byte)0);
        battleUnit.ownerSide = 0;
        return battleUnit;
    }

    public static BattleUnit fromPet(BattlePetSnapshot battlePetSnapshot, byte by) {
        if (battlePetSnapshot == null) {
            throw new IllegalArgumentException("Battle pet snapshot cannot be null");
        }
        BattleUnit battleUnit = BattleUnit.fromSpecies(battlePetSnapshot.speciesId, Math.max(1, battlePetSnapshot.level), battlePetSnapshot.form, by, battlePetSnapshot.quality, battlePetSnapshot.nature, battlePetSnapshot);
        battleUnit.ownerSide = by == 1 ? 1 : 0;
        battleUnit.physicalTraitId = PetTraitRoller.instance().requireValid(battlePetSnapshot.physicalTraitId);
        battleUnit.applyProductionPermanentTraitStats();
        if (battlePetSnapshot.currentHp >= 0) {
            battleUnit.setHp(battlePetSnapshot.currentHp);
        }
        battleUnit.exp = battlePetSnapshot.exp;
        List<StatusInstance> list = battlePetSnapshot.statusInstances();
        if (list.isEmpty()) {
            StatusLifecycle.restoreLegacy(battleUnit.statusState, battlePetSnapshot.buffSlots(), battlePetSnapshot.debuffSlots(), battleUnit.ownerSide, battleUnit.formationSlot);
        } else {
            for (StatusInstance statusInstance : list) {
                battleUnit.statusState.put(statusInstance);
            }
        }
        StatusLifecycle.projectLegacy(battleUnit.statusState, battleUnit.buffSlots, battleUnit.debuffSlots);
        battleUnit.restoreSourceStatusState();
        if (!battleUnit.alive()) {
            battleUnit.clearStatusesOnDeath();
        }
        return battleUnit;
    }

    public static BattleUnit fromSpecies(int n, int n2, short s, byte by, short s2, byte by2, BattlePetSnapshot battlePetSnapshot) {
        BattleUnit battleUnit = new BattleUnit();
        battleUnit.speciesId = n;
        battleUnit.level = n2;
        battleUnit.natureType = by2;
        battleUnit.ownerSide = by == 1 ? 1 : 0;
        PetTaxonomyEntry petTaxonomyEntry = PetTaxonomyCatalog.instance().byRuntimeSpeciesId(n);
        battleUnit.speciesTraitId = petTaxonomyEntry == null ? -1 : petTaxonomyEntry.speciesTraitId;
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(n);
        if (battleSpeciesRow == null || !battleSpeciesRow.validForBattle()) {
            battleUnit.baseStats[0] = (short)PetQuality.resolve(s2, 3);
            battleUnit.baseStats[1] = (short)(80 + n2 * 4);
            battleUnit.baseStats[2] = (short)(18 + n2);
            battleUnit.baseStats[3] = (short)(8 + n2 / 2);
            battleUnit.baseStats[4] = 8;
            battleUnit.visualSpriteId = -1;
        } else {
            battleUnit.baseStats[0] = (short)battleSpeciesRow.resolveQuality(s2);
            battleUnit.baseStats[1] = BattleUnit.toShort(battleSpeciesRow.statHp(n2, battleUnit.baseStats[0]));
            battleUnit.baseStats[2] = BattleUnit.toShort(battleSpeciesRow.statAttack(n2, battleUnit.baseStats[0]));
            battleUnit.baseStats[3] = BattleUnit.toShort(battleSpeciesRow.statDefense(n2, battleUnit.baseStats[0]));
            battleUnit.baseStats[4] = BattleUnit.toShort(battleSpeciesRow.statSpeed(n2, battleUnit.baseStats[0]));
            battleUnit.baseStats[5] = s;
            battleUnit.baseStats[6] = by;
            battleUnit.visualSpriteId = battleSpeciesRow.spriteId;
        }
        battleUnit.applyNatureType(by2);
        battleUnit.copyBaseToCurrent();
        battleUnit.restoreStatsForCheck();
        if (battlePetSnapshot != null) {
            battleUnit.loadSkills(battlePetSnapshot.skillIds(), battlePetSnapshot.skillPp());
        } else {
            battleUnit.loadDefaultSkillsFromSpecies();
        }
        return battleUnit;
    }

    public int maxHp() {
        return this.baseStats[1];
    }

    public int hp() {
        return this.currentStats[1];
    }

    public void setHp(int n) {
        short s = this.currentStats[1];
        this.currentStats[1] = BattleUnit.toShort(Math.max(0, Math.min(this.maxHp(), n)));
        if (s > 0 && this.currentStats[1] <= 0) {
            this.clearStatusesOnDeath();
        }
    }

    private void applyProductionPermanentTraitStats() {
        if (this.traitBattleState.permanentStatsApplied()) {
            return;
        }
        PetTraitPermanentStatResolver.Stats stats = PetTraitPermanentStatResolver.project(this.physicalTraitId, this.speciesTraitId, this.baseStats[1], this.baseStats[2], this.baseStats[3], this.baseStats[4]);
        int[] nArray = new int[]{stats.maxHp, stats.strength, stats.defense, stats.agility};
        this.applyEvolutionVisibleStatFloor(nArray);
        this.baseStats[1] = BattleUnit.toShort(nArray[0]);
        this.baseStats[2] = BattleUnit.toShort(nArray[1]);
        this.baseStats[3] = BattleUnit.toShort(nArray[2]);
        this.baseStats[4] = BattleUnit.toShort(nArray[3]);
        this.copyBaseToCurrent();
        this.restoreStatsForCheck();
        this.traitBattleState.markPermanentStatsApplied();
    }

    private void applyEvolutionVisibleStatFloor(int[] nArray) {
        VqsvBattleTables vqsvBattleTables = VqsvBattleTables.instance();
        if (vqsvBattleTables.petStatProfileVersion() != PetStatProfileVersion.UNIFIED_PET_GROWTH_V5) {
            return;
        }
        int n = this.baseStats[0] <= 0 ? 3 : this.baseStats[0];
        for (int n2 : EvolutionStatFloor.ancestors(this.speciesId)) {
            BattleSpeciesRow battleSpeciesRow = vqsvBattleTables.species(n2);
            if (battleSpeciesRow == null || !battleSpeciesRow.validForBattle()) {
                throw new IllegalStateException("Evolution ancestor has no battle row: " + n2);
            }
            int[] nArray2 = new int[]{battleSpeciesRow.statHp(this.level, n), battleSpeciesRow.statAttack(this.level, n), battleSpeciesRow.statDefense(this.level, n), battleSpeciesRow.statSpeed(this.level, n)};
            BattleUnit.applyNatureType(nArray2, this.natureType);
            PetTaxonomyEntry petTaxonomyEntry = PetTaxonomyCatalog.instance().byRuntimeSpeciesId(n2);
            int n3 = petTaxonomyEntry == null ? -1 : petTaxonomyEntry.speciesTraitId;
            PetTraitPermanentStatResolver.Stats stats = PetTraitPermanentStatResolver.project(this.physicalTraitId, n3, nArray2[0], nArray2[1], nArray2[2], nArray2[3]);
            nArray[0] = Math.max(nArray[0], stats.maxHp);
            nArray[1] = Math.max(nArray[1], stats.strength);
            nArray[2] = Math.max(nArray[2], stats.defense);
            nArray[3] = Math.max(nArray[3], stats.agility);
        }
    }

    public void damage(int n) {
        int n2 = this.hp();
        this.setHp(this.hp() - Math.max(1, n));
        if (this.hp() < n2) {
            this.receivedDamageSinceAction = true;
        }
    }

    public void heal(int n) {
        this.setHp(this.hp() + Math.max(0, n));
    }

    public boolean receivedDamageSinceAction() {
        return this.receivedDamageSinceAction;
    }

    public void completeBattleAction() {
        this.receivedDamageSinceAction = false;
    }

    public int unifiedBuffStacks(int n) {
        return VqsvBattleEffectLogic.unifiedBuffStacks(this, n);
    }

    public void applyUnifiedSkillBuff(int n, int n2, int n3, int n4, int n5, int n6) {
        VqsvBattleEffectLogic.applyUnifiedSkillBuff(this, n, n2, n3, n4, n5, n6);
    }

    public boolean consumeUnifiedSkillBuff(int n) {
        return VqsvBattleEffectLogic.consumeUnifiedSkillBuff(this, n);
    }

    public boolean applyUnifiedParalysis(BattleUnit battleUnit, int n, int n2, int n3, int n4, int n5) {
        return VqsvBattleEffectLogic.applyUnifiedParalysis(this, battleUnit, n, n2, n3, n4, n5);
    }

    public boolean applyUnifiedSkillDebuff(BattleUnit battleUnit, int n, int n2, int n3, int n4) {
        return VqsvBattleEffectLogic.applyUnifiedSkillDebuff(this, battleUnit, n, n2, n3, n4);
    }

    public boolean applyVqsv4Status(BattleUnit battleUnit, String string, int n, int n2, int n3, boolean bl) {
        int n4;
        if (battleUnit == null || battleUnit.hasBuff(14)) {
            return false;
        }
        if ("bleeding".equals(string)) {
            n4 = 7;
        } else if ("sleep".equals(string)) {
            n4 = 8;
        } else {
            throw new IllegalArgumentException("Unsupported VQSV4 status " + string);
        }
        StatusInstance statusInstance = battleUnit.statusState.get(2, n4);
        if (statusInstance != null && !bl) {
            return false;
        }
        battleUnit.statusState.put(new StatusInstance(RainbowStatusCatalog.instance().bySource(n4), Math.max(1, n), n4 == 8 ? 1 : 0, Math.max(0, n2), 0, 1, this.ownerSide, this.formationSlot, n3, 0));
        battleUnit.restoreSourceStatusState();
        return true;
    }

    public int tickVqsv4BleedingRoundEnd() {
        StatusInstance statusInstance = this.statusState.get(2, 7);
        if (statusInstance == null || !this.alive()) {
            return 0;
        }
        int n = this.hp();
        int n2 = (this.maxHp() * Math.max(0, statusInstance.primaryValue) + 50) / 100;
        this.setHp(this.hp() - Math.max(1, n2));
        --statusInstance.remainingTurns;
        if (statusInstance.remainingTurns <= 0) {
            this.statusState.remove(2, 7);
        }
        this.restoreSourceStatusState();
        return Math.max(0, n - this.hp());
    }

    public boolean consumeVqsv4SleepAction() {
        StatusInstance statusInstance = this.statusState.get(2, 8);
        if (statusInstance == null) {
            return false;
        }
        this.statusState.remove(2, 8);
        this.restoreSourceStatusState();
        return true;
    }

    public boolean wakeVqsv4SleepOnDirectDamage() {
        if (!this.hasStatus(2, 8)) {
            return false;
        }
        this.statusState.remove(2, 8);
        this.restoreSourceStatusState();
        return true;
    }

    public boolean removeSemanticStatus(String string) {
        int n;
        int n2 = 2;
        switch (string) {
            case "petrified": {
                n = 0;
                break;
            }
            case "charmed": {
                n = 3;
                break;
            }
            case "bound": {
                n = 4;
                break;
            }
            case "corrosion": {
                n = 5;
                break;
            }
            case "tier_lock": {
                n = 6;
                break;
            }
            case "bleeding": {
                n = 7;
                break;
            }
            case "sleep": {
                n = 8;
                break;
            }
            default: {
                return false;
            }
        }
        boolean bl = this.statusState.remove(n2, n);
        if (bl) {
            this.restoreSourceStatusState();
        }
        return bl;
    }

    public void restoreSkillPpForId(int n, int n2) {
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] != n) continue;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
            int n3 = battleSkillRow == null ? this.skillPp[i] : Math.max(0, battleSkillRow.ppMax);
            this.skillPp[i] = BattleUnit.toShort(Math.min(n3, Math.max(0, this.skillPp[i]) + Math.max(0, n2)));
            return;
        }
    }

    public boolean drainSelectedSkillPp(int n) {
        int n2;
        int n3 = -1;
        for (n2 = 0; n2 < this.skillIds.length; ++n2) {
            if (this.skillIds[n2] != this.selectedSkillId) continue;
            n3 = n2;
            break;
        }
        if (n3 < 0) {
            for (n2 = 0; n2 < this.skillIds.length; ++n2) {
                if (this.skillIds[n2] < 0 || this.skillPp[n2] <= 0) continue;
                n3 = n2;
                break;
            }
        }
        if (n3 < 0 || this.skillPp[n3] <= 0) {
            return false;
        }
        this.skillPp[n3] = (short)Math.max(0, this.skillPp[n3] - Math.max(0, n));
        return true;
    }

    public void setRainbowCharmSealedSkillSlots(int n) {
        this.rainbowCharmSealedSkillSlots = Math.max(0, Math.min(this.skillIds.length, n));
    }

    public void setRainbowCharmDefenseBonus(int n) {
        this.rainbowCharmDefenseBonusPercent = Math.max(0, Math.min(100, n));
    }

    public int rainbowCharmDefenseBonus() {
        return this.rainbowCharmDefenseBonusPercent;
    }

    public void setRainbowCharmCorrosionBonus(int n) {
        this.rainbowCharmCorrosionBonusPercent = Math.max(0, Math.min(100, n));
    }

    public int rainbowCharmCorrosionBonus() {
        return this.rainbowCharmCorrosionBonusPercent;
    }

    public void setRainbowCharmParalysisExtension(int n, int n2) {
        this.rainbowCharmParalysisExtensionChance = Math.max(0, Math.min(100, n));
        this.rainbowCharmParalysisExtensionTurns = Math.max(0, Math.min(3, n2));
    }

    public boolean tryExtendNewRainbowCharmParalysis(BattleUnit battleUnit, boolean bl) {
        if (!bl || battleUnit == null || this.rainbowCharmParalysisExtensionChance <= 0) {
            return false;
        }
        StatusInstance statusInstance = battleUnit.statusState.get(1, 10);
        if (statusInstance == null || this.sourceRandomPercent("rainbowCharm.paralysisExtension") >= this.rainbowCharmParalysisExtensionChance) {
            return false;
        }
        StatusInstance statusInstance2 = statusInstance.copy();
        statusInstance2.remainingTurns += this.rainbowCharmParalysisExtensionTurns;
        battleUnit.statusState.put(statusInstance2);
        battleUnit.restoreSourceStatusState();
        return true;
    }

    public void exhaustAllSkillPp() {
        Arrays.fill(this.skillPp, (short)0);
    }

    public void reviveTo(int n) {
        this.setHp(Math.max(0, n));
    }

    public void applySourceBadgeProfile(BattleBadgeProfile battleBadgeProfile, int n) {
        if (battleBadgeProfile == null || battleBadgeProfile == BattleBadgeProfile.NONE || this.sourceBadgeProfileApplied) {
            return;
        }
        this.sourceBadgeProfileApplied = true;
        this.sourcePassiveMaxHpPercent = battleBadgeProfile.maxHpPercent;
        this.sourcePassiveBaseDefensePercent = battleBadgeProfile.baseDefensePercent;
        this.sourcePassiveTargetDefensePercent = battleBadgeProfile.targetDefensePercent;
        this.sourcePassiveHitCheckSpeedBonus = battleBadgeProfile.hitCheckSpeedBonus;
        this.sourcePassiveRoundGrowthPercent = battleBadgeProfile.roundGrowthPercent;
        this.sourcePassiveRoundGrowthCap = battleBadgeProfile.roundGrowthCap;
        this.sourcePassiveDamagePercent = battleBadgeProfile.damagePercent;
        this.sourcePassiveDebuffDurationHalve = battleBadgeProfile.halveDebuffDuration;
        this.applySourceBadgeBaseStats();
        this.restoreSourceStatusState();
        this.setHp(n >= 0 ? n : this.maxHp());
    }

    public boolean advanceSourceBadgeRoundGrowth() {
        if (this.ownerSide != 0 || this.sourcePassiveRoundGrowthPercent <= 0 || this.sourcePassiveRoundGrowthCurrent >= this.sourcePassiveRoundGrowthCap) {
            return false;
        }
        this.sourcePassiveRoundGrowthCurrent = Math.min(this.sourcePassiveRoundGrowthCap, this.sourcePassiveRoundGrowthCurrent + this.sourcePassiveRoundGrowthPercent);
        this.currentStats[2] = BattleUnit.toShort(this.baseStats[2] * (100 + this.sourcePassiveRoundGrowthCurrent) / 100);
        this.currentStats[3] = BattleUnit.toShort(this.baseStats[3] * (100 + this.sourcePassiveRoundGrowthCurrent) / 100);
        this.currentStats[4] = BattleUnit.toShort(this.baseStats[4] * (100 + this.sourcePassiveRoundGrowthCurrent) / 100);
        return true;
    }

    public int sourceBadgeRoundGrowthCurrent() {
        return this.sourcePassiveRoundGrowthCurrent;
    }

    public int sourceHitCheckSpeed() {
        return this.currentStats[4] + this.sourcePassiveHitCheckSpeedBonus;
    }

    public boolean alive() {
        return this.hp() > 0;
    }

    public boolean hasBuff(int n) {
        return this.statusState.has(0, n);
    }

    public boolean hasDebuff(int n) {
        return this.statusState.has(1, n);
    }

    public boolean hasStatus(int n, int n2) {
        return this.statusState.has(n, n2);
    }

    public boolean commandBlocked(StatusCommandRestrictions.Command command) {
        return StatusCommandRestrictions.blocked(this.statusState, command);
    }

    public boolean runBlocked() {
        return this.commandBlocked(StatusCommandRestrictions.Command.RUN) || RainbowCharmCorrosionMechanics.blocksRun(this.statusState);
    }

    public boolean canUseSkillTier(int n) {
        return RainbowControlMechanics.canUseSkillTier(this.statusState, n);
    }

    public boolean canUseSourceSkillId(int n) {
        boolean bl;
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
        if (battleSkillRow == null) {
            return false;
        }
        boolean bl2 = bl = this.rainbowCharmSealedSkillSlots > 0 && this.statusState.has(2, 6);
        if (!bl && !this.canUseSkillTier(battleSkillRow.learnTier)) {
            return false;
        }
        if (bl) {
            for (int i = 0; i < this.rainbowCharmSealedSkillSlots; ++i) {
                if (this.skillIds[i] != n) continue;
                return false;
            }
        }
        return true;
    }

    public RainbowControlMechanics.ApplyResult applyRainbowControlSkill(String string, BattleUnit battleUnit, boolean bl, boolean bl2, int n) {
        RainbowControlMechanics.ApplyResult applyResult = RainbowControlMechanics.apply(new RainbowControlMechanics.ApplyInput(string, battleUnit == null ? null : battleUnit.statusState, bl, bl2, n, this.ownerSide, this.formationSlot, battleUnit != null && battleUnit.ownerSide == 0 && battleUnit.sourcePassiveDebuffDurationHalve));
        if (battleUnit != null && applyResult.outcome == RainbowControlMechanics.ApplyOutcome.APPLIED) {
            battleUnit.restoreSourceStatusState();
        }
        return applyResult;
    }

    public int projectIncomingDirectDamage(int n) {
        return RainbowControlMechanics.beforeIncomingDirectDamage(this.statusState, n);
    }

    public boolean consumePetrifiedAction() {
        boolean bl = RainbowControlMechanics.consumePetrifiedAction(this.statusState);
        if (bl) {
            this.restoreSourceStatusState();
        }
        return bl;
    }

    public RainbowControlMechanics.TickResult tickRainbowOwnerStatus(int n) {
        RainbowControlMechanics.TickResult tickResult = RainbowControlMechanics.tickActiveOwner(this.statusState, n);
        if (tickResult.changed) {
            this.restoreSourceStatusState();
        }
        return tickResult;
    }

    public RainbowCharmCorrosionMechanics.ApplyResult applyRainbowCharmCorrosionSkill(String string, BattleUnit battleUnit, boolean bl, int n) {
        return this.applyRainbowCharmCorrosionSkill(string, battleUnit, bl, n, null, 0);
    }

    public RainbowCharmCorrosionMechanics.ApplyResult applyRainbowCharmCorrosionSkill(String string, BattleUnit battleUnit, boolean bl, int n, IntUnaryOperator intUnaryOperator, int n2) {
        RainbowCharmCorrosionMechanics.ApplyResult applyResult = RainbowCharmCorrosionMechanics.apply(new RainbowCharmCorrosionMechanics.ApplyInput(string, battleUnit == null ? null : battleUnit.statusState, battleUnit == null ? 0 : battleUnit.maxHp(), bl, n, this.ownerSide, this.formationSlot, battleUnit != null && battleUnit.ownerSide == 0 && battleUnit.sourcePassiveDebuffDurationHalve, intUnaryOperator, n2));
        if (battleUnit != null && applyResult.outcome == RainbowCharmCorrosionMechanics.ApplyOutcome.APPLIED) {
            battleUnit.restoreSourceStatusState();
        }
        return applyResult;
    }

    public int projectOutgoingDirectDamage(int n) {
        return RainbowCharmCorrosionMechanics.beforeOutgoingDirectDamage(this.statusState, n);
    }

    public int rainbowCaptureBonusPoints() {
        return RainbowCharmCorrosionMechanics.captureBonusPoints(this.statusState);
    }

    public RainbowCharmCorrosionMechanics.TickResult tickRainbowCharmCorrosionStatus(int n, int n2, IntUnaryOperator intUnaryOperator) {
        RainbowCharmCorrosionMechanics.TickResult tickResult = RainbowCharmCorrosionMechanics.tickActiveOwner(this.statusState, n, this.maxHp(), n2);
        int n3 = 0;
        if (tickResult.requestedDamage > 0 && this.alive()) {
            int n4;
            int n5 = n4 = intUnaryOperator == null ? tickResult.requestedDamage : Math.max(0, intUnaryOperator.applyAsInt(tickResult.requestedDamage));
            if (n4 > 0) {
                int n6 = this.hp();
                this.damage(n4);
                n3 = Math.max(0, n6 - this.hp());
            }
        }
        this.restoreSourceStatusState();
        return tickResult.withCommittedDamage(n3);
    }

    public boolean commitRainbowCharmPower(RainbowCharmCorrosionMechanics.CharmPowerPlan charmPowerPlan, boolean bl) {
        boolean bl2 = RainbowCharmCorrosionMechanics.commitCharmPower(charmPowerPlan, bl);
        if (bl2) {
            this.restoreSourceStatusState();
        }
        return bl2;
    }

    public int commitRainbowCorrosionDetonation(RainbowCharmCorrosionMechanics.CorrosionDetonationPlan corrosionDetonationPlan, boolean bl) {
        int n = RainbowCharmCorrosionMechanics.commitCorrosionDetonation(corrosionDetonationPlan, bl);
        if (n > 0) {
            this.restoreSourceStatusState();
        }
        return n;
    }

    public boolean hasSkillPp(int n) {
        return n >= 0 && n < this.skillIds.length && this.skillIds[n] != -1 && this.skillPp[n] > 0;
    }

    public int skillAt(int n) {
        if (n < 0 || n >= this.skillIds.length) {
            return -1;
        }
        return this.skillIds[n];
    }

    public int skillPpAt(int n) {
        if (n < 0 || n >= this.skillPp.length) {
            return 0;
        }
        return this.skillPp[n];
    }

    public int skillPpForId(int n) {
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] != n) continue;
            return Math.max(0, this.skillPp[i]);
        }
        return 0;
    }

    public int totalSkillPpValue() {
        return this.totalSkillPp();
    }

    public int hpPercentValue() {
        return this.hpPercent();
    }

    public int activeBuffCount() {
        return this.activeBuffTotal();
    }

    public int activeDebuffCount() {
        return this.activeDebuffTotal();
    }

    public boolean hasDangerousControlStatus() {
        return this.hasDebuff(2) || this.hasDebuff(8) || this.hasDebuff(9) || this.hasDebuff(10) || this.hasStatus(2, 0) || this.hasStatus(2, 3) || this.hasStatus(2, 4) || this.hasStatus(2, 6);
    }

    public boolean hasSemanticStatus(String string) {
        if (string == null || string.isEmpty()) {
            return false;
        }
        switch (string) {
            case "seeded_damage": {
                return this.hasDebuff(0);
            }
            case "dazed": {
                return this.hasDebuff(1);
            }
            case "entangled": {
                return this.hasDebuff(2);
            }
            case "accuracy_down": {
                return this.hasDebuff(4);
            }
            case "agility_down": {
                return this.hasDebuff(5);
            }
            case "damage_down": {
                return this.hasDebuff(6);
            }
            case "defense_down": {
                return this.hasDebuff(7);
            }
            case "ghost_mirror": {
                return this.hasDebuff(8);
            }
            case "confusion": {
                return this.hasDebuff(9);
            }
            case "paralysis": {
                return this.hasDebuff(10);
            }
            case "petrified": {
                return this.hasStatus(2, 0);
            }
            case "charmed": {
                return this.hasStatus(2, 3);
            }
            case "bound": {
                return this.hasStatus(2, 4);
            }
            case "corrosion": {
                return this.hasStatus(2, 5);
            }
            case "tier_lock": {
                return this.hasStatus(2, 6);
            }
            case "bleeding": {
                return this.hasStatus(2, 7);
            }
            case "sleep": {
                return this.hasStatus(2, 8);
            }
            case "agility_up": {
                return this.hasBuff(7);
            }
            case "strength_up": {
                return this.hasBuff(10);
            }
        }
        return false;
    }

    public int validateBattleItem(int n) {
        int n2;
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        int n3 = n2 = battleItemRow == null ? -1 : battleItemRow.behavior;
        if (!this.alive() && n2 != 4) {
            return 8;
        }
        switch (n2) {
            case 0: {
                return 6;
            }
            case 1: {
                return this.hp() == this.maxHp() ? 2 : -1;
            }
            case 2: {
                return this.allSkillPpFull() ? 3 : -1;
            }
            case 3: {
                int n4 = -1;
                if (this.hp() == this.maxHp() || !this.alive()) {
                    n4 = 2;
                }
                if (!this.allSkillPpFull()) {
                    return -1;
                }
                return n4 == 2 ? 7 : -1;
            }
            case 4: {
                return this.alive() ? 1 : -1;
            }
            case 5: {
                return this.hasAnyDebuff() ? -1 : 4;
            }
            case 6: {
                return this.currentStats[6] >= 2 ? 5 : -1;
            }
        }
        return -1;
    }

    public BattleItemUseResult applyBattleItem(int n) {
        return this.applyBattleItem(n, IntUnaryOperator.identity());
    }

    public BattleItemUseResult applyBattleItem(int n, IntUnaryOperator intUnaryOperator) {
        IntUnaryOperator intUnaryOperator2 = intUnaryOperator == null ? IntUnaryOperator.identity() : intUnaryOperator;
        BattleItemRow battleItemRow = VqsvBattleTables.instance().item(n);
        int n2 = battleItemRow == null ? -1 : battleItemRow.behavior;
        int n3 = this.hp();
        int n4 = this.totalSkillPp();
        int n5 = this.activeDebuffTotal();
        switch (n2) {
            case 1: {
                int n6 = this.maxHp() * battleItemRow.paramA / 100 + battleItemRow.paramB;
                this.heal(intUnaryOperator2.applyAsInt(n6));
                break;
            }
            case 2: {
                this.restoreSkillPp(battleItemRow.paramA);
                break;
            }
            case 3: {
                int n7 = this.maxHp() * battleItemRow.paramA / 100 + battleItemRow.paramB;
                this.heal(intUnaryOperator2.applyAsInt(n7));
                this.restoreSkillPp(battleItemRow.paramC);
                break;
            }
            case 4: {
                int n8 = this.maxHp() * battleItemRow.paramA / 100 + battleItemRow.paramB;
                this.reviveTo(n8);
                this.restoreSkillPp(battleItemRow.paramC);
                break;
            }
            case 5: {
                this.clearDebuffs();
                break;
            }
            case 6: {
                this.currentStats[6] = 2;
                break;
            }
        }
        return new BattleItemUseResult(n, n2, n3, this.hp(), n4, this.totalSkillPp(), n5, this.activeDebuffTotal(), this.currentStats[6]);
    }

    public BattleDamageResult computeDamage(BattleUnit battleUnit) {
        return this.computeDamage(battleUnit, 0);
    }

    public BattleDamageResult computeDamage(BattleUnit battleUnit, int n) {
        return this.computeDamage(battleUnit, n, -1, false);
    }

    public BattleDamageResult computeDamage(BattleUnit battleUnit, int n, int n2, boolean bl) {
        return this.computeDamage(battleUnit, n, n2, bl, null);
    }

    public BattleDamageResult computeDamage(BattleUnit battleUnit, int n, int n2, boolean bl, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        boolean bl2 = battleUnit != null && this.currentStats[4] > battleUnit.currentStats[4];
        return this.computeDamage(battleUnit, n, n2, bl, bl2, petTraitStatusAttemptBridge);
    }

    public BattleDamageResult computeDamage(BattleUnit battleUnit, int n, int n2, boolean bl, boolean bl2, PetTraitStatusAttemptBridge petTraitStatusAttemptBridge) {
        int n3;
        int n4;
        int n5;
        int battlePendingDebuff;
        boolean bl3;
        UnifiedSkillMechanics.Prepared prepared;
        int n7;
        this.target = battleUnit;
        this.selectedSkillId = n7 = this.selectedSkillId >= 0 ? this.selectedSkillId : this.firstUsableSkillId();
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n7);
        UnifiedSkillMechanics.Prepared prepared2 = prepared = bl || battleSkillRow == null || !battleSkillRow.unifiedV5() ? null : UnifiedSkillMechanics.prepare(this, battleUnit, battleSkillRow.unified, bl2, petTraitStatusAttemptBridge);
        if (prepared != null) {
            prepared.commitOnUse();
        }
        boolean bl4 = !bl && battleSkillRow != null && battleSkillRow.lietHoaUnifiedV5();
        int n8 = 0;
        int n9 = 5;
        int n10 = prepared == null ? 0 : prepared.defenseIgnorePercent;
        int n11 = this.baseAttack(Math.min(100, Math.max(0, n) + n10));
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(this.speciesId);
        if (battleSpeciesRow != null && battleSpeciesRow.element >= 0 && this.visualSpriteId == BattleUnit.sourceFinalVisualForElement(battleSpeciesRow.element)) {
            n9 = 30;
        }
        n9 += this.currentStats[4] / 2;
        if (this.hasFormStatus((byte)4)) {
            BattleHeldItemRow battleHeldItemRow = VqsvBattleTables.instance().heldItem(4);
            n9 += BattleUnit.heldItemParam(battleHeldItemRow, 5, 0);
        }
        if (BattleUnit.randomPercent("damage.crit") <= n9) {
            n11 = n11 * 3 / 2;
            n8 = 1;
        }
        int n12 = battleSkillRow == null ? -1 : battleSkillRow.effectId;
        int n13 = -1;
        int n14 = n11 <= 0 ? 1 : n11;
        int n15 = n11;
        boolean bl5 = false;
        int n16 = 0;
        int n17 = -1;
        if (battleSkillRow == null) {
            n12 = -1;
        } else if (prepared != null) {
            n15 = n11 * Math.max(0, prepared.power) / 100;
            n12 = -1;
        } else if (bl4) {
            int bl32 = LietHoaSkillMechanics.resolvedPower(this, battleUnit, n7);
            n15 = n11 * Math.max(0, bl32) / 100;
            n16 = LietHoaSkillMechanics.targetBuffRemovalCount(n7);
            n17 = LietHoaSkillMechanics.consumedTargetDebuffId(n7, battleUnit);
        } else if (n7 == 18) {
            n15 = n11 * LietHoaDebuffMechanics.immediatePower(n7, battleUnit.hasDebuff(2), battleSkillRow.powerPercent) / 100;
        } else if (n7 == 19) {
            n15 = n11 * LietHoaDebuffMechanics.immediatePower(n7, false, battleSkillRow.powerPercent) / 100;
        } else if (BattleUnit.isPowerPercentSkill(n7)) {
            n15 = n11 * battleSkillRow.powerPercent / 100;
            if (randomTrace != null) {
                randomTrace.add("PORTED battle formula POWER_PERCENT skill=" + n7 + " raw=" + n11 + " powerPercent=" + battleSkillRow.powerPercent + " damageBeforeModifiers=" + n15 + " effectId=" + n12 + " source=game.b.b(target) direct switch");
            }
        } else if (n7 == 1 || n7 == 7) {
            n15 = n11 * LietHoaDebuffMechanics.immediatePower(n7, battleUnit.hasDebuff(0), battleSkillRow.powerPercent) / 100;
        } else if (n7 == 2 || n7 == 8 || n7 == 22 || n7 == 28 || n7 == 41 || n7 == 47) {
            n15 = n11 * battleSkillRow.powerPercent / 100;
            n13 = battleSkillRow.chanceOrParam;
        } else if (n7 == 3 || n7 == 9) {
            n15 = battleUnit.hasDebuff(0) ? n11 * battleSkillRow.chanceOrParam / 100 : n11 * battleSkillRow.powerPercent / 100;
        } else if (n7 == 23 || n7 == 29) {
            n15 = battleUnit.hasDebuff(1) ? n11 * battleSkillRow.chanceOrParam / 100 : n11 * battleSkillRow.powerPercent / 100;
        } else if (n7 == 43 || n7 == 49) {
            n15 = n11 * battleSkillRow.powerPercent / 100;
            bl5 = true;
        } else if (n7 == 53 || n7 == 59) {
            n15 = n11 * (battleSkillRow.chanceOrParam - this.hpPercent()) / 100;
        } else {
            if (BattleUnit.isBytecodeDefaultRawDamageSkill(n7) && randomTrace != null) {
                randomTrace.add("PORTED battle formula BYTECODE_DEFAULT_RAW_DAMAGE skill=" + n7 + " raw=" + n11 + " powerPercentIgnored=" + battleSkillRow.powerPercent + " effectIdIgnored=" + battleSkillRow.effectId + " source=javap game.b.b(target) tableswitch -> 706 default");
            }
            n12 = -1;
        }
        boolean bl6 = bl3 = battleSkillRow != null && battleSkillRow.powerPercent != 0;
        if (n2 >= 0) {
            n15 = n11 * n2 / 100;
        } else if (!bl && (battlePendingDebuff = VqsvBattleEffectLogic.applyNextDamagingSkillPower(this, n11, bl3)) >= 0) {
            n15 = battlePendingDebuff;
        }
        if (bl) {
            n12 = -1;
            n13 = -1;
            bl5 = false;
        }
        BattlePendingDebuff battlePendingDebuff2 = bl ? null : VqsvBattleEffectLogic.planTargetDebuff(this, battleUnit, n7, n12, n13, n14, petTraitStatusAttemptBridge);
        int n6 = battlePendingDebuff2 == null || !battlePendingDebuff2.appliesStatus() ? -1 : battlePendingDebuff2.effectId;
        n15 = VqsvBattleEffectLogic.applyDamageFormulaHooks(this, battleUnit, n15, bl5);
        if (this.ownerSide == 0 && this.sourcePassiveDamagePercent > 0) {
            n15 += n15 * this.sourcePassiveDamagePercent / 100;
        }
        if ((n5 = this.relationTo(battleUnit, battleSkillRow)) == 0) {
            n15 *= 3;
        } else if (n5 == 1) {
            n15 = n15 * 60 / 100;
        }
        if (n15 <= 0) {
            n15 = 1;
        } else {
            n4 = BattleUnit.randomPercent("damage.jitter");
            n3 = (n15 << 1) / 100;
            if (n4 > 50) {
                if (n3 <= 0) {
                    ++n15;
                }
            } else if (n3 <= 0) {
                --n15;
            }
            if (n15 <= 0) {
                n15 = 1;
            }
        }
        n4 = VqsvBattleEffectLogic.pendingReflectDamage(this, battleUnit, n15, bl5);
        n3 = battlePendingDebuff2 == null ? 0 : battlePendingDebuff2.supplementalDamage;
        return new BattleDamageResult(n15, n8, n6, battlePendingDebuff2, bl5 ? battleUnit : null, this, n4, n3, prepared, n16 > 0 ? battleUnit : null, n16, n17 >= 0 ? battleUnit : null, n17);
    }

    private static boolean isBytecodeDefaultRawDamageSkill(int n) {
        switch (n) {
            case 21: 
            case 27: 
            case 42: 
            case 48: 
            case 62: 
            case 67: {
                return true;
            }
        }
        return false;
    }

    public int sourceBaseAttackForCurrentTarget() {
        return Math.max(1, this.baseAttack());
    }

    public boolean hasSourceFormStatus(int n) {
        return this.hasFormStatus((byte)n);
    }

    public boolean hasSourceHeldItem(int n) {
        return this.hasFormStatus((byte)n);
    }

    public boolean rollSourceChance(int n) {
        return this.rollSourceChance("source.chance", n);
    }

    public boolean rollSourceChance(String string, int n) {
        return BattleUnit.randomPercent(string) <= n;
    }

    public int sourceRandomPercent(String string) {
        return BattleUnit.randomPercent(string);
    }

    public static void addSourceRandomTrace(String string) {
        if (randomTrace != null) {
            randomTrace.add(string);
        }
    }

    public int sourceStatusParam(int n, int n2, int n3) {
        return BattleUnit.statusParam(VqsvBattleTables.instance().status(n), n2, n3);
    }

    public int sourceHeldItemParam(int n, int n2, int n3) {
        return BattleUnit.heldItemParam(VqsvBattleTables.instance().heldItem(n), n2, n3);
    }

    public int projectIncomingStatusChanceForHeldItem(int n) {
        int n2 = Math.max(0, Math.min(100, n));
        if (!this.hasSourceHeldItem(3)) {
            return n2;
        }
        int n3 = Math.max(0, Math.min(100, this.sourceHeldItemParam(3, 5, 0)));
        return n2 * (100 - n3) / 100;
    }

    public int consumeStoredReflectDamage() {
        int n = Math.max(0, this.effectScratch[5]);
        this.effectScratch[5] = 0;
        return n;
    }

    public int applySourceBuff(int n, int n2, int n3) {
        return VqsvBattleEffectLogic.applySourceBuff(this, n, n2, n3);
    }

    public int applySourceBuff(int n, int n2, int n3, IntUnaryOperator intUnaryOperator) {
        return VqsvBattleEffectLogic.applySourceBuff(this, n, n2, n3, intUnaryOperator);
    }

    public void copySourceBuffsFrom(BattleUnit battleUnit, int n, int n2) {
        this.copySourceBuffsOnlyFrom(battleUnit, n2);
    }

    public int copySourceBuffsOnlyFrom(BattleUnit battleUnit, int n) {
        int n2;
        if (battleUnit == null) {
            return 0;
        }
        int[] nArray = battleUnit.activeStatusIds(0);
        int n3 = Math.min(2, nArray.length);
        StatusInstance[] statusInstanceArray = new StatusInstance[n3];
        int n4 = 0;
        for (n2 = 0; n2 < nArray.length && n4 < n3; ++n2) {
            int n5 = nArray[n2];
            StatusInstance statusInstance = battleUnit.statusState.get(0, n5);
            if (statusInstance == null || n5 == 11) continue;
            statusInstanceArray[n4] = statusInstance.copy();
            ++n4;
        }
        for (n2 = 0; n2 < n4; ++n2) {
            StatusInstance statusInstance = statusInstanceArray[n2];
            battleUnit.statusState.remove(0, statusInstance.definition.sourceNumericId);
            this.statusState.put(statusInstance);
        }
        battleUnit.projectStatusStateToLegacy();
        battleUnit.restoreSourceStatusState();
        this.projectStatusStateToLegacy();
        this.restoreSourceStatusState();
        return n4;
    }

    public int buffRemainingActions(int n) {
        return VqsvBattleEffectLogic.buffRemainingActions(this, n);
    }

    public boolean consumeBuffAction(int n) {
        return VqsvBattleEffectLogic.consumeBuffAction(this, n);
    }

    public int debuffRemainingActions(int n) {
        return VqsvBattleEffectLogic.debuffRemainingActions(this, n);
    }

    public boolean consumeDebuffAction(int n) {
        return VqsvBattleEffectLogic.consumeDebuffAction(this, n);
    }

    public int usableSkillCount() {
        int n = 0;
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] < 0 || this.skillPp[i] <= 0 || !this.canUseSourceSkillId(this.skillIds[i])) continue;
            ++n;
        }
        return n;
    }

    public int usableSkillIdAt(int n) {
        int n2 = this.usableSkillCount();
        if (n2 <= 0) {
            return this.firstUsableSkillId();
        }
        int n3 = Math.floorMod(n, n2);
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] < 0 || this.skillPp[i] <= 0 || !this.canUseSourceSkillId(this.skillIds[i]) || n3-- != 0) continue;
            return this.skillIds[i];
        }
        return this.firstUsableSkillId();
    }

    public boolean unifiedBuffChancePasses(int n, int n2) {
        if (n == 5) {
            return VqsvBattleEffectLogic.buff5Reflects(this, n2);
        }
        if (n == 6 && this.hasBuff(6)) {
            return VqsvBattleEffectLogic.exactRollPasses(n2, this.buffSlots[6][1]);
        }
        return false;
    }

    public int clearOneDebuff() {
        return VqsvBattleEffectLogic.clearOneDebuff(this);
    }

    public void selectSkill(int n, BattleUnit battleUnit) {
        this.target = battleUnit;
        this.selectedSkillId = n;
        this.consumeSkillPp(n);
    }

    public void consumeSkillPp(int n) {
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] != n) continue;
            this.skillPp[i] = BattleUnit.toShort(this.skillPp[i] - 1);
            this.skillPp[i] = BattleUnit.toShort(VqsvBattleEffectLogic.applySkillPpHooks(this, this.skillPp[i]));
            if (this.skillPp[i] < 0) {
                this.skillPp[i] = 0;
            }
            return;
        }
    }

    private boolean allSkillPpFull() {
        for (int i = 0; i < this.skillIds.length; ++i) {
            int n;
            if (this.skillIds[i] == -1) continue;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.skillIds[i]);
            int n2 = n = battleSkillRow == null ? 0 : battleSkillRow.ppMax;
            if (this.skillPp[i] >= n) continue;
            return false;
        }
        return true;
    }

    private void restoreSkillPp(int n) {
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] == -1) continue;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.skillIds[i]);
            int n2 = battleSkillRow == null ? 0 : battleSkillRow.ppMax;
            this.skillPp[i] = BattleUnit.toShort(Math.min(n2, this.skillPp[i] + Math.max(0, n)));
        }
    }

    public int restoreLowestSkillPp(int n) {
        int n2 = -1;
        int n3 = 0;
        int n4 = 1;
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] == -1) continue;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.skillIds[i]);
            int n5 = battleSkillRow == null ? 0 : Math.max(0, battleSkillRow.ppMax);
            int n6 = Math.max(0, this.skillPp[i]);
            if (n5 <= 0 || n6 >= n5 || n2 >= 0 && (long)n6 * (long)n4 >= (long)n3 * (long)n5) continue;
            n2 = i;
            n3 = n6;
            n4 = n5;
        }
        if (n2 >= 0) {
            this.skillPp[n2] = BattleUnit.toShort(Math.min(n4, n3 + Math.max(0, n)));
        }
        return n2;
    }

    private int totalSkillPp() {
        int n = 0;
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] == -1) continue;
            n += Math.max(0, this.skillPp[i]);
        }
        return n;
    }

    private boolean hasAnyDebuff() {
        for (int i = 0; i < this.debuffSlots.length; ++i) {
            if (!this.hasDebuff(i)) continue;
            return true;
        }
        return this.statusState.count(2) > 0;
    }

    private int activeDebuffTotal() {
        int n = 0;
        for (int i = 0; i < this.debuffSlots.length; ++i) {
            if (!this.hasDebuff(i)) continue;
            ++n;
        }
        return n + this.statusState.count(2);
    }

    private int activeBuffTotal() {
        int n = 0;
        for (int i = 0; i < this.buffSlots.length; ++i) {
            if (!this.hasBuff(i)) continue;
            ++n;
        }
        return n;
    }

    public void clearDebuffs() {
        VqsvBattleEffectLogic.clearDebuffs(this);
        this.synchronizeTraitCanonicalStatuses();
    }

    public void clearBuffs() {
        VqsvBattleEffectLogic.clearBuffs(this);
    }

    public int removeBuffs(int n) {
        return VqsvBattleEffectLogic.removeBuffs(this, n);
    }

    public boolean removeDebuff(int n) {
        return VqsvBattleEffectLogic.removeDebuff(this, n);
    }

    public int secondarySkillPowerPercent(BattleUnit battleUnit, int n, int n2) {
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
        if (battleSkillRow == null || battleSkillRow.powerPercent <= 0) {
            return 0;
        }
        int n3 = battleSkillRow.unifiedV5() ? UnifiedSkillMechanics.resolvedPower(this, battleUnit, battleSkillRow.unified) : (battleSkillRow.lietHoaUnifiedV5() ? LietHoaSkillMechanics.resolvedPower(this, battleUnit, n) : battleSkillRow.powerPercent);
        return Math.max(1, (n3 * Math.max(0, n2) + 50) / 100);
    }

    public int[] activeStatusIds(int n) {
        return this.statusState.activeIds(n);
    }

    public void synchronizeStatusFromLegacy(int n, int n2) {
        StatusInstance statusInstance = this.statusState.get(n, n2);
        this.synchronizeStatusFromLegacy(n, n2, statusInstance == null ? this.ownerSide : statusInstance.sourceSide, statusInstance == null ? this.formationSlot : statusInstance.sourceSlot);
    }

    public void synchronizeStatusFromLegacy(int n, int n2, int n3, int n4) {
        short[][] sArray;
        short[][] sArray2 = sArray = n == 0 ? this.buffSlots : this.debuffSlots;
        if (n2 < 0 || n2 >= sArray.length) {
            return;
        }
        StatusLifecycle.synchronizeLegacyInstance(this.statusState, n, n2, sArray[n2], n3, n4);
        this.rebuildStatusPresentationQueue();
    }

    public void synchronizeAllStatusesFromLegacy() {
        StatusLifecycle.restoreLegacy(this.statusState, this.buffSlots, this.debuffSlots, this.ownerSide, this.formationSlot);
        this.rebuildStatusPresentationQueue();
    }

    public void projectStatusStateToLegacy() {
        StatusLifecycle.projectLegacy(this.statusState, this.buffSlots, this.debuffSlots);
        this.rebuildStatusPresentationQueue();
    }

    public void clearStatusesOnDeath() {
        StatusLifecycle.onDeath(this.statusState);
        this.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreStatsForCheck(this);
        this.synchronizeTraitCanonicalStatuses();
    }

    public void clearBuffsAtBattleEnd() {
        StatusLifecycle.onBattleEnd(this.statusState);
        this.projectStatusStateToLegacy();
        VqsvBattleEffectLogic.restoreStatsForCheck(this);
        this.synchronizeTraitCanonicalStatuses();
    }

    public void addActiveEffect(int n, int n2) {
        int n3;
        if (n < 0 || n >= this.activeEffectQueue.length || n2 < 0) {
            return;
        }
        for (n3 = 0; n3 < this.activeEffectQueue[n].length; ++n3) {
            if (this.activeEffectQueue[n][n3] != n2) continue;
            return;
        }
        for (n3 = 0; n3 < this.activeEffectQueue[n].length; ++n3) {
            if (this.activeEffectQueue[n][n3] != -1) continue;
            this.activeEffectQueue[n][n3] = (byte)n2;
            if (this.activeEffectCount[n] < this.activeEffectQueue[n].length) {
                this.activeEffectCount[n] = (byte)(this.activeEffectCount[n] + 1);
            }
            return;
        }
        this.activeEffectQueue[n][0] = (byte)n2;
    }

    private void rebuildStatusPresentationQueue() {
        for (int i = 0; i < this.activeEffectQueue.length; ++i) {
            Arrays.fill(this.activeEffectQueue[i], (byte)-1);
            int[] nArray = this.statusState.activeIds(i);
            int n = Math.min(nArray.length, this.activeEffectQueue[i].length);
            for (int j = 0; j < n; ++j) {
                this.activeEffectQueue[i][j] = (byte)nArray[j];
            }
            this.activeEffectCount[i] = (byte)n;
        }
    }

    public void addActiveBuffEffect(int n) {
        this.addActiveEffect(0, n);
    }

    public void addActiveDebuffEffect(int n) {
        this.addActiveEffect(1, n);
    }

    public int activeEffectIdAt(int n, int n2) {
        if (n < 0 || n >= this.activeEffectQueue.length || n2 < 0 || n2 >= this.activeEffectQueue[n].length) {
            return -1;
        }
        int n3 = this.activeEffectQueue[n][n2];
        if (n == 0) {
            return this.hasBuff(n3) ? n3 : -1;
        }
        return this.hasDebuff(n3) ? n3 : -1;
    }

    public int activeBuffSlot(int n) {
        if (!this.hasBuff(n)) {
            return -1;
        }
        for (int i = 0; i < this.activeEffectQueue[0].length; ++i) {
            if (this.activeEffectQueue[0][i] != n) continue;
            return i;
        }
        return -1;
    }

    public int activeDebuffSlot(int n) {
        if (!this.hasDebuff(n)) {
            return -1;
        }
        for (int i = 0; i < this.activeEffectQueue[1].length; ++i) {
            if (this.activeEffectQueue[1][i] != n) continue;
            return i;
        }
        return -1;
    }

    public int tickSourceBuff(int n, int n2) {
        return VqsvBattleEffectLogic.tickSourceBuff(this, n, n2);
    }

    public int tickSourceBuff(int n, int n2, IntUnaryOperator intUnaryOperator) {
        return VqsvBattleEffectLogic.tickSourceBuff(this, n, n2, intUnaryOperator);
    }

    public int tickSourceDebuff(int n, int n2) {
        return VqsvBattleEffectLogic.tickSourceDebuff(this, n, n2);
    }

    public int tickSourceDebuff(int n, int n2, IntUnaryOperator intUnaryOperator) {
        return VqsvBattleEffectLogic.tickSourceDebuff(this, n, n2, intUnaryOperator);
    }

    public int tickSourceDebuff(int n, int n2, IntUnaryOperator intUnaryOperator, BiFunction<Integer, Integer, BattleUnit> biFunction, BiFunction<BattleUnit, Integer, Integer> biFunction2) {
        return VqsvBattleEffectLogic.tickSourceDebuff(this, n, n2, intUnaryOperator, biFunction, biFunction2);
    }

    public boolean clearSourceBuffForSwitch(int n) {
        return VqsvBattleEffectLogic.clearSourceBuffForSwitch(this, n);
    }

    public int nextLevelEnergy() {
        return BattleUnit.sourceLevelThreshold(this.level >= 50 ? 50 : this.level + 1);
    }

    public int[] sourceVisibleStats() {
        return new int[]{this.baseStats[1], this.baseStats[2], this.baseStats[3], this.baseStats[4]};
    }

    public boolean canSourceLevelUp() {
        return this.level < 50 && this.exp >= this.nextLevelEnergy();
    }

    public void addSourceExp(int n) {
        if (this.level >= 50) {
            return;
        }
        this.exp = Math.max(0, this.exp + Math.max(0, n));
    }

    public int[] sourceLearnCandidateSkillIds() {
        if (UnifiedSkillProfile.unifiedEnabled()) {
            return UnifiedSkillLearnsetCatalog.instance().unlockedCandidateIds(UnifiedSkillLearnsetCatalog.petKey(this.speciesId), this.level, this.skillIdsAsInts());
        }
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(this.speciesId);
        if (battleSpeciesRow == null || battleSpeciesRow.learnGroup < 0) {
            return new int[0];
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        int n = Math.max(0, battleSpeciesRow.element) * 10;
        LearnThresholdRow learnThresholdRow = VqsvBattleTables.instance().learnThreshold(battleSpeciesRow.learnGroup);
        int n2 = BattleUnit.learnTierForLevel(this.level);
        int n3 = learnThresholdRow == null ? Integer.MIN_VALUE : learnThresholdRow.maxLearnTier(n2, Integer.MIN_VALUE);
        for (int i = n; i < n + 10; ++i) {
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(i);
            if (battleSkillRow == null || battleSkillRow.learnTier > n3 || this.hasSourceSkill(i)) continue;
            arrayList.add(i);
        }
        int[] nArray = new int[arrayList.size()];
        for (int i = 0; i < arrayList.size(); ++i) {
            nArray[i] = (Integer)arrayList.get(i);
        }
        return nArray;
    }

    public boolean sourceCanLearnAfterLevelUp() {
        if (UnifiedSkillProfile.unifiedEnabled()) {
            return this.sourceLearnCandidateSkillIds().length > 0;
        }
        return this.skillCount < this.skillIds.length && this.skillCount < this.level / 10 + 1 && this.sourceLearnCandidateSkillIds().length > 0;
    }

    public int[] sourceLearnCandidateSkillIdsBetween(int n, int n2) {
        if (!UnifiedSkillProfile.unifiedEnabled()) {
            return this.sourceLearnCandidateSkillIds();
        }
        return UnifiedSkillLearnsetCatalog.instance().newlyUnlockedCandidateIds(UnifiedSkillLearnsetCatalog.petKey(this.speciesId), n, n2, this.skillIdsAsInts());
    }

    public int[] sourceEvolutionLearnCandidateSkillIds(int n) {
        if (!UnifiedSkillProfile.unifiedEnabled()) {
            return this.sourceLearnCandidateSkillIds();
        }
        return UnifiedSkillLearnsetCatalog.instance().evolutionUnlockedCandidateIds(UnifiedSkillLearnsetCatalog.petKey(n), UnifiedSkillLearnsetCatalog.petKey(this.speciesId), this.level, this.skillIdsAsInts());
    }

    public boolean learnSourceSkill(int n) {
        if (this.skillCount >= this.skillIds.length || this.hasSourceSkill(n)) {
            return false;
        }
        this.addSkill(n);
        return true;
    }

    public boolean hasFreeSkillSlot() {
        return this.skillCount < this.skillIds.length;
    }

    public boolean replaceSkillAt(int n, int n2) {
        if (n < 0 || n >= this.skillIds.length || this.skillIds[n] < 0 || n2 < 0 || VqsvBattleTables.instance().skill(n2) == null || this.hasSourceSkill(n2)) {
            return false;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n2);
        this.skillIds[n] = n2;
        this.skillPp[n] = BattleUnit.toShort(battleSkillRow.ppMax);
        return true;
    }

    public void replaceBattleDeck(int[] nArray) {
        Arrays.fill(this.skillIds, -1);
        Arrays.fill(this.skillPp, (short)0);
        this.skillCount = 0;
        if (nArray != null) {
            for (int n : nArray) {
                if (VqsvBattleTables.instance().skill(n) == null) {
                    throw new IllegalArgumentException("Authored battle deck references unknown Skill " + n);
                }
                this.addSkill(n);
            }
        }
        if (this.skillCount == 0) {
            throw new IllegalArgumentException("Authored battle deck cannot be empty");
        }
    }

    public void sourceLevelUpOnce() {
        if (!this.canSourceLevelUp()) {
            return;
        }
        ++this.level;
        this.exp = Math.max(0, this.exp - BattleUnit.sourceLevelThreshold(this.level));
        this.refreshBaseStatsForCurrentLevel();
        this.restoreSkillPpToSourceMax();
        this.setHp(this.maxHp());
    }

    public static int sourceLevelThreshold(int n) {
        if (n >= 50) {
            return 37300;
        }
        return Math.max(1, n * 15 * n - 200);
    }

    private void refreshBaseStatsForCurrentLevel() {
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(this.speciesId);
        int n = this.baseStats[0] <= 0 ? 3 : this.baseStats[0];
        short s = this.baseStats[5];
        short s2 = this.baseStats[6];
        if (battleSpeciesRow == null || !battleSpeciesRow.validForBattle()) {
            this.baseStats[1] = BattleUnit.toShort(80 + this.level * 4);
            this.baseStats[2] = BattleUnit.toShort(18 + this.level);
            this.baseStats[3] = BattleUnit.toShort(8 + this.level / 2);
            this.baseStats[4] = 8;
        } else {
            this.baseStats[1] = BattleUnit.toShort(battleSpeciesRow.statHp(this.level, n));
            this.baseStats[2] = BattleUnit.toShort(battleSpeciesRow.statAttack(this.level, n));
            this.baseStats[3] = BattleUnit.toShort(battleSpeciesRow.statDefense(this.level, n));
            this.baseStats[4] = BattleUnit.toShort(battleSpeciesRow.statSpeed(this.level, n));
        }
        this.baseStats[0] = n;
        this.baseStats[5] = s;
        this.baseStats[6] = s2;
        this.applyNatureType(this.natureType);
        this.applySourceBadgeBaseStats();
        this.restoreStatsForCheck();
    }

    private void restoreSkillPpToSourceMax() {
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] == -1) continue;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(this.skillIds[i]);
            this.skillPp[i] = BattleUnit.toShort(battleSkillRow == null ? this.skillPp[i] : battleSkillRow.ppMax);
        }
    }

    private void copyBaseToCurrent() {
        System.arraycopy(this.baseStats, 0, this.currentStats, 0, this.baseStats.length);
    }

    public void restoreStatsForCheck() {
        VqsvBattleEffectLogic.restoreStatsForCheck(this);
    }

    public void restoreSourceStatusState() {
        VqsvBattleEffectLogic.restoreSourceStatusState(this);
        this.synchronizeTraitCanonicalStatuses();
    }

    private void synchronizeTraitCanonicalStatuses() {
        this.traitBattleState.setCanonicalStatus(PetTraitCanonicalStatus.BURN, this.statusState.has(2, 1));
        this.traitBattleState.setCanonicalStatus(PetTraitCanonicalStatus.CORROSION, this.statusState.has(2, 5));
        this.traitBattleState.setCanonicalStatus(PetTraitCanonicalStatus.PARALYSIS, this.hasDebuff(10));
        this.traitBattleState.setCanonicalStatus(PetTraitCanonicalStatus.PETRIFICATION, this.statusState.has(2, 0));
        this.traitBattleState.setCanonicalStatus(PetTraitCanonicalStatus.BIND, this.statusState.has(2, 4));
    }

    private void loadSkills(int[] nArray, int[] nArray2) {
        int n = Math.min(this.skillIds.length, nArray.length);
        int n2 = 0;
        for (int i = 0; i < n; ++i) {
            int n3;
            if (nArray[i] < 0) continue;
            this.skillIds[n2] = nArray[i];
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(nArray[i]);
            int n4 = i < nArray2.length ? Math.max(0, nArray2[i]) : (n3 = battleSkillRow == null ? 0 : battleSkillRow.ppMax);
            if (UnifiedSkillProfile.unifiedEnabled() && battleSkillRow != null) {
                n3 = Math.min(n3, Math.max(0, battleSkillRow.ppMax));
            }
            this.skillPp[n2] = BattleUnit.toShort(n3);
            ++n2;
        }
        this.skillCount = (byte)n2;
    }

    private void loadDefaultSkillsFromSpecies() {
        if (UnifiedSkillProfile.unifiedEnabled()) {
            int[] nArray;
            for (int n : nArray = UnifiedSkillLearnsetCatalog.instance().initialSkillIds(UnifiedSkillLearnsetCatalog.petKey(this.speciesId), this.level)) {
                this.addSkill(n);
            }
            return;
        }
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(this.speciesId);
        int n = battleSpeciesRow == null || battleSpeciesRow.element < 0 ? 0 : battleSpeciesRow.element * 10;
        this.addSkill(n);
        if (battleSpeciesRow == null || this.level <= 5 || battleSpeciesRow.learnGroup < 0) {
            return;
        }
        int n2 = BattleUnit.learnTierForLevel(this.level);
        for (int i = n; i < n + 10 && this.skillCount < Math.min(this.skillIds.length, this.level / 10 + 1); ++i) {
            int n3;
            BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(i);
            LearnThresholdRow learnThresholdRow = VqsvBattleTables.instance().learnThreshold(battleSpeciesRow.learnGroup);
            int n4 = n3 = learnThresholdRow == null ? Integer.MIN_VALUE : learnThresholdRow.maxLearnTier(n2, Integer.MIN_VALUE);
            if (battleSkillRow == null || battleSkillRow.learnTier > n3) continue;
            this.addSkill(i);
        }
    }

    private void addSkill(int n) {
        if (this.skillCount >= this.skillIds.length) {
            return;
        }
        if (this.hasSourceSkill(n)) {
            return;
        }
        BattleSkillRow battleSkillRow = VqsvBattleTables.instance().skill(n);
        this.skillIds[this.skillCount] = n;
        this.skillPp[this.skillCount] = BattleUnit.toShort(battleSkillRow == null ? 1 : battleSkillRow.ppMax);
        this.skillCount = (byte)(this.skillCount + 1);
    }

    private boolean hasSourceSkill(int n) {
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] != n) continue;
            return true;
        }
        return false;
    }

    private int[] skillIdsAsInts() {
        int[] nArray = new int[this.skillIds.length];
        for (int i = 0; i < this.skillIds.length; ++i) {
            nArray[i] = this.skillIds[i];
        }
        return nArray;
    }

    private int firstUsableSkillId() {
        for (int i = 0; i < this.skillIds.length; ++i) {
            if (this.skillIds[i] == -1 || this.skillPp[i] <= 0 || !this.canUseSourceSkillId(this.skillIds[i])) continue;
            return this.skillIds[i];
        }
        return -1;
    }

    private int baseAttack() {
        return this.baseAttack(0);
    }

    private int baseAttack(int n) {
        BattleHeldItemRow battleHeldItemRow;
        int n2;
        if (this.target == null) {
            return this.currentStats[2];
        }
        if (this.target.ownerSide == 0 && this.target.sourcePassiveTargetDefensePercent > 0) {
            this.target.currentStats[3] = BattleUnit.toShort(this.target.baseStats[3] * (100 + this.target.sourcePassiveTargetDefensePercent) / 100);
        }
        int n3 = VqsvBattleEffectLogic.targetDefenseForSourceFormula(this.target);
        if (this.target.hasFormStatus((byte)2)) {
            BattleHeldItemRow battleHeldItemRow2 = VqsvBattleTables.instance().heldItem(2);
            n3 = n3 * (100 + BattleUnit.heldItemParam(battleHeldItemRow2, 5, 0)) / 100;
        }
        n3 = n3 * (100 - Math.max(0, Math.min(100, n))) / 100;
        int n4 = this.currentStats[2] - n3;
        if (this.hasFormStatus((byte)0) && this.currentStats[1] <= (n2 = BattleUnit.heldItemParam(battleHeldItemRow = VqsvBattleTables.instance().heldItem(0), 5, 0) * this.baseStats[1] / 100)) {
            n4 = this.currentStats[2] * (100 + BattleUnit.heldItemParam(battleHeldItemRow, 6, 0)) / 100 - n3;
        }
        return n4;
    }

    private int relationTo(BattleUnit battleUnit) {
        return this.relationTo(battleUnit, null);
    }

    private int relationTo(BattleUnit battleUnit, BattleSkillRow battleSkillRow) {
        int n;
        BattleSpeciesRow battleSpeciesRow = VqsvBattleTables.instance().species(this.speciesId);
        BattleSpeciesRow battleSpeciesRow2 = VqsvBattleTables.instance().species(battleUnit.speciesId);
        int n2 = battleSpeciesRow == null ? 0 : battleSpeciesRow.relationClass;
        int n3 = n = battleSpeciesRow2 == null ? 0 : battleSpeciesRow2.relationClass;
        int n4 = battleSkillRow != null && battleSkillRow.unifiedV5() && battleSkillRow.elementFamily >= 0 ? battleSkillRow.elementFamily : (battleSpeciesRow == null ? -1 : battleSpeciesRow.element);
        int n5 = battleSpeciesRow2 == null ? -1 : battleSpeciesRow2.element;
        boolean bl = true;
        boolean bl2 = true;
        if (n2 == 2 && n == 2) {
            bl = true;
            bl2 = true;
        } else if (n2 == 2 && n != 2) {
            bl = true;
            bl2 = false;
        } else if (n2 != 2 && n == 2) {
            bl = false;
            bl2 = true;
        }
        if (bl && BattleUnit.beats(n4, n5)) {
            return 0;
        }
        if (bl2 && BattleUnit.beats(n5, n4)) {
            return 1;
        }
        return -1;
    }

    public byte elementRelationTo(BattleUnit battleUnit) {
        return (byte)this.relationTo(battleUnit);
    }

    public byte skillElementRelationTo(BattleUnit battleUnit, int n) {
        return (byte)this.relationTo(battleUnit, VqsvBattleTables.instance().skill(n));
    }

    private int hpPercent() {
        return this.currentStats[1] * 100 / Math.max(1, this.baseStats[1]);
    }

    private boolean hasFormStatus(byte by) {
        return this.baseStats[5] == by;
    }

    private static boolean isPowerPercentSkill(int n) {
        switch (n) {
            case 0: 
            case 6: 
            case 10: 
            case 11: 
            case 12: 
            case 13: 
            case 16: 
            case 17: 
            case 18: 
            case 19: 
            case 20: 
            case 26: 
            case 30: 
            case 31: 
            case 32: 
            case 33: 
            case 36: 
            case 37: 
            case 38: 
            case 39: 
            case 40: 
            case 46: 
            case 50: 
            case 51: 
            case 52: 
            case 54: 
            case 55: 
            case 56: 
            case 57: 
            case 58: 
            case 60: 
            case 61: 
            case 63: 
            case 66: 
            case 68: 
            case 69: {
                return true;
            }
        }
        return false;
    }

    private static int sourceFinalVisualForElement(int n) {
        if (n < 0 || n >= SOURCE_FINAL_VISUAL_BY_ELEMENT.length) {
            return -1;
        }
        return SOURCE_FINAL_VISUAL_BY_ELEMENT[n];
    }

    public static void setSourceFinalVisualForElement(int n, int n2) {
        if (n >= 0 && n < SOURCE_FINAL_VISUAL_BY_ELEMENT.length) {
            BattleUnit.SOURCE_FINAL_VISUAL_BY_ELEMENT[n] = n2;
        }
    }

    public static void setRandomTrace(List<String> list, String string) {
        BattleUnit.setRandomTrace(FALLBACK_DAMAGE_RANDOM, list, string);
    }

    public static void setRandomTrace(BattleRandom battleRandom, List<String> list, String string) {
        activeDamageRandom = battleRandom == null ? FALLBACK_DAMAGE_RANDOM : battleRandom;
        randomTrace = list;
        randomTraceContext = string == null ? "" : string;
    }

    public static void clearRandomTrace() {
        activeDamageRandom = FALLBACK_DAMAGE_RANDOM;
        randomTrace = null;
        randomTraceContext = "";
    }

    private static int statusParam(BattleStatusRow battleStatusRow, int n, int n2) {
        return battleStatusRow == null ? n2 : battleStatusRow.param(n, n2);
    }

    private static int heldItemParam(BattleHeldItemRow battleHeldItemRow, int n, int n2) {
        return battleHeldItemRow == null ? n2 : battleHeldItemRow.param(n, n2);
    }

    private static int learnTierForLevel(int n) {
        int[] nArray = new int[]{5, 10, 20, 30, 40};
        int n2 = 0;
        for (int i = 0; i < nArray.length; ++i) {
            if (n < nArray[i]) continue;
            n2 = i;
        }
        return n2;
    }

    private static int randomPercent(String string) {
        String string2 = randomTraceContext.isEmpty() ? string : randomTraceContext + "." + string;
        return activeDamageRandom.next(string2, 100, randomTrace);
    }

    private static boolean beats(int n, int n2) {
        return n == 0 && n2 == 1 || n == 1 && n2 == 2 || n == 2 && n2 == 3 || n == 3 && n2 == 0 || n == 5 && n2 == 6 || n == 6 && n2 == 4 || n == 4 && n2 == 5;
    }

    private void applyNatureType(byte by) {
        int[] nArray = new int[]{this.baseStats[1], this.baseStats[2], this.baseStats[3], this.baseStats[4]};
        BattleUnit.applyNatureType(nArray, by);
        this.baseStats[1] = BattleUnit.toShort(nArray[0]);
        this.baseStats[2] = BattleUnit.toShort(nArray[1]);
        this.baseStats[3] = BattleUnit.toShort(nArray[2]);
        this.baseStats[4] = BattleUnit.toShort(nArray[3]);
    }

    private static void applyNatureType(int[] nArray, byte by) {
        switch (by) {
            case 7: {
                nArray[1] = BattleUnit.toShort(nArray[1] * 90 / 100);
                nArray[3] = BattleUnit.toShort(nArray[3] + 7);
                nArray[0] = BattleUnit.toShort(nArray[0] * 80 / 100);
                break;
            }
            case 8: {
                nArray[1] = BattleUnit.toShort(nArray[1] * 130 / 100);
                nArray[3] = BattleUnit.toShort(nArray[3] - 2);
                nArray[0] = BattleUnit.toShort(nArray[0] * 80 / 100);
                break;
            }
            case 9: {
                nArray[1] = BattleUnit.toShort(nArray[1] * 90 / 100);
                nArray[3] = BattleUnit.toShort(nArray[3] - 2);
                nArray[0] = BattleUnit.toShort(nArray[0] * 130 / 100);
                break;
            }
        }
    }

    private void applySourceBadgeBaseStats() {
        if (this.ownerSide != 0) {
            return;
        }
        if (this.sourcePassiveMaxHpPercent > 0) {
            this.baseStats[1] = BattleUnit.toShort(this.baseStats[1] * (100 + this.sourcePassiveMaxHpPercent) / 100);
        }
        if (this.sourcePassiveBaseDefensePercent > 0) {
            this.baseStats[3] = BattleUnit.toShort(this.baseStats[3] * (100 + this.sourcePassiveBaseDefensePercent) / 100);
        }
    }

    public static short toShort(int n) {
        return (short)Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, n));
    }

    static {
        randomTraceContext = "";
    }
}

