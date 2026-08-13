/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import vqsv.battle.data.PetStatProfileVersion;
import vqsv.battle.data.VqsvBattleTables;
import vqsv.pet.PetQuality;

public final class PetStatProfileOwner {
    private static final int LIET_HOA_PET_COUNT = 100;
    private static final int UNIFIED_SCHEMA_REVISION = 2;
    private static final int UNIFIED_VALUE_SCALE = 10;
    private static final int UNIFIED_GROWTH_DENOMINATOR = 49;
    private static final int UNIFIED_ROW_WIDTH = 12;
    private static final int MAX_LEVEL = 50;
    private static final int SHORT_MAXIMUM = Short.MAX_VALUE;
    private static final int STAT_HP = 0;
    private static final int STAT_STRENGTH = 1;
    private static final int STAT_DEFENSE = 2;
    private static final int STAT_AGILITY = 3;
    private final PetStatProfileVersion version;
    private final UnifiedGrowthFormula[] unifiedFormulas;

    private PetStatProfileOwner(PetStatProfileVersion petStatProfileVersion, UnifiedGrowthFormula[] unifiedGrowthFormulaArray) {
        this.version = petStatProfileVersion;
        this.unifiedFormulas = unifiedGrowthFormulaArray;
    }

    static PetStatProfileOwner sourceV1() {
        return new PetStatProfileOwner(PetStatProfileVersion.SOURCE_V1, null);
    }

    static PetStatProfileOwner unifiedPetGrowth(PetStatProfileVersion petStatProfileVersion, short[][] sArray) {
        if (petStatProfileVersion == null || petStatProfileVersion == PetStatProfileVersion.SOURCE_V1) {
            throw new IllegalArgumentException("Unified Pet growth requires a unified version.");
        }
        if (sArray == null || sArray.length != 100) {
            throw new IllegalStateException("Unified Pet stat profile requires exactly 100 Li\u1ec7t H\u1ecfa rows.");
        }
        UnifiedGrowthFormula[] unifiedGrowthFormulaArray = new UnifiedGrowthFormula[sArray.length];
        for (int i = 0; i < sArray.length; ++i) {
            unifiedGrowthFormulaArray[i] = UnifiedGrowthFormula.fromRow(i, sArray[i]);
        }
        PetStatProfileOwner petStatProfileOwner = new PetStatProfileOwner(petStatProfileVersion, unifiedGrowthFormulaArray);
        petStatProfileOwner.validateUnifiedInvariants();
        return petStatProfileOwner;
    }

    public PetStatProfileVersion version() {
        return this.version;
    }

    public int profileCount() {
        return this.unifiedFormulas == null ? 0 : this.unifiedFormulas.length;
    }

    int hp(int n, short[] sArray, int n2, int n3) {
        return this.calculate(n, sArray, n2, n3, 0);
    }

    int strength(int n, short[] sArray, int n2, int n3) {
        return this.calculate(n, sArray, n2, n3, 1);
    }

    int defense(int n, short[] sArray, int n2, int n3) {
        return this.calculate(n, sArray, n2, n3, 2);
    }

    int agility(int n, short[] sArray, int n2, int n3) {
        return this.calculate(n, sArray, n2, n3, 3);
    }

    private int calculate(int n, short[] sArray, int n2, int n3, int n4) {
        int n5 = PetQuality.resolve(n3, 3);
        if (this.version == PetStatProfileVersion.SOURCE_V1) {
            return PetStatProfileOwner.calculateSource(sArray, n2, n5, n4);
        }
        if (n < 0 || n >= this.unifiedFormulas.length) {
            throw new IllegalArgumentException("Unified Pet stat profile has no Li\u1ec7t H\u1ecfa runtime ID " + n + ".");
        }
        return this.unifiedFormulas[n].calculate(n2, PetQuality.statPercent(n5), n4);
    }

    private static int calculateSource(short[] sArray, int n, int n2, int n3) {
        int n4;
        int n5;
        int n6;
        int n7 = VqsvBattleTables.get(sArray, n6, 0) + VqsvBattleTables.get(sArray, n5, 0) * n / (switch (n3) {
            case 0 -> {
                n6 = 5;
                n5 = 6;
                n4 = 7;
                yield 1;
            }
            case 1 -> {
                n6 = 8;
                n5 = 9;
                n4 = 10;
                yield 1;
            }
            case 2 -> {
                n6 = 11;
                n5 = 12;
                n4 = 13;
                yield 10;
            }
            case 3 -> {
                n6 = 14;
                n5 = 15;
                n4 = 16;
                yield 10;
            }
            default -> throw new IllegalArgumentException("Unknown Pet battle stat index: " + n3);
        }) + VqsvBattleTables.get(sArray, n4, 0);
        return n7 * PetQuality.statPercent(n2) / 100;
    }

    private void validateUnifiedInvariants() {
        for (int i = 0; i < this.unifiedFormulas.length; ++i) {
            UnifiedGrowthFormula unifiedGrowthFormula = this.unifiedFormulas[i];
            for (int j = 0; j <= 3; ++j) {
                int n;
                int n2;
                int[][] nArray = new int[6][51];
                for (n2 = 1; n2 <= 5; ++n2) {
                    for (n = 1; n <= 50; ++n) {
                        int n3 = unifiedGrowthFormula.calculate(n, PetQuality.statPercent(n2), j);
                        if (n3 <= 0 || n3 > Short.MAX_VALUE) {
                            throw new IllegalStateException("Unified Pet stat is outside runtime range for LH-" + String.format("%03d", i) + ", stat=" + j + ", level=" + n + ", quality=" + n2 + ": " + n3);
                        }
                        if (n > 1 && n3 < nArray[n2][n - 1]) {
                            throw new IllegalStateException("Unified Pet stat decreases with level for runtime ID " + i);
                        }
                        nArray[n2][n] = n3;
                    }
                }
                for (n2 = 1; n2 <= 50; ++n2) {
                    for (n = 2; n <= 5; ++n) {
                        if (nArray[n][n2] >= nArray[n - 1][n2]) continue;
                        throw new IllegalStateException("Unified Pet stat decreases with quality for runtime ID " + i);
                    }
                }
            }
        }
    }

    private static final class UnifiedGrowthFormula {
        private final int[] baseLevelOneX10;
        private final int[] growthNumeratorX10;

        private UnifiedGrowthFormula(int[] nArray, int[] nArray2) {
            this.baseLevelOneX10 = nArray;
            this.growthNumeratorX10 = nArray2;
        }

        private static UnifiedGrowthFormula fromRow(int n, short[] sArray) {
            if (sArray == null || sArray.length != 12) {
                throw new IllegalStateException("Unified Pet growth row " + n + " must contain 12 signed shorts.");
            }
            if (sArray[0] != n || sArray[1] != 2 || sArray[2] != 10 || sArray[3] != 49) {
                throw new IllegalStateException("Unified Pet growth row header mismatch for runtime ID " + n);
            }
            int[] nArray = new int[4];
            int[] nArray2 = new int[4];
            for (int i = 0; i < nArray.length; ++i) {
                nArray[i] = sArray[4 + i * 2];
                nArray2[i] = sArray[5 + i * 2];
                if (nArray[i] > 0 && nArray2[i] >= 0) continue;
                throw new IllegalStateException("Invalid unified Pet growth payload for runtime ID " + n + ", stat=" + i);
            }
            return new UnifiedGrowthFormula(nArray, nArray2);
        }

        private int calculate(int n, int n2, int n3) {
            if (n < 1 || n > 50) {
                throw new IllegalArgumentException("Unified Pet stat level must be in [1, 50], got " + n);
            }
            long l = (long)this.baseLevelOneX10[n3] * 49L + (long)this.growthNumeratorX10[n3] * (long)(n - 1);
            long l2 = l * (long)n2;
            long l3 = 49000L;
            long l4 = l2 / l3;
            if (l4 < Integer.MIN_VALUE || l4 > Integer.MAX_VALUE) {
                throw new ArithmeticException("Unified Pet stat exceeds integer range.");
            }
            return (int)l4;
        }
    }
}

