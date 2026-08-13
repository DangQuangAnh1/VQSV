/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.util.Arrays;
import vqsv.core.GameConfig;
import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.BinaryTables;
import vqsv.resource.ResourceLocator;

public final class VqsvBattleAnimationTables {
    private static VqsvBattleAnimationTables cached;
    private final byte[][] effectRows;
    private final short[][] speffectRows;
    private final short[][] bloodRows;
    private final byte[][] bufBuffRows;
    private final byte[][] bufDebuffRows;
    private final byte[][] bufRowMaps;
    private final short[][] posRows;
    private final short[][][] cposGroups;

    private VqsvBattleAnimationTables(byte[][] byArray, short[][] sArray, short[][] sArray2, byte[][] byArray2, byte[][] byArray3, byte[][] byArray4, short[][] sArray3, short[][][] sArray4) {
        this.effectRows = byArray;
        this.speffectRows = sArray;
        this.bloodRows = sArray2;
        this.bufBuffRows = byArray2;
        this.bufDebuffRows = byArray3;
        this.bufRowMaps = byArray4;
        this.posRows = sArray3;
        this.cposGroups = sArray4;
    }

    public static VqsvBattleAnimationTables instance() {
        if (cached == null) {
            cached = VqsvBattleAnimationTables.load();
        }
        return cached;
    }

    public byte[] effectRow(int n) {
        if (n < 0 || n >= this.effectRows.length || this.effectRows[n] == null) {
            return new byte[0];
        }
        return Arrays.copyOf(this.effectRows[n], this.effectRows[n].length);
    }

    public short[] bloodRow(int n) {
        if (n < 0 || n >= this.bloodRows.length || this.bloodRows[n] == null) {
            return new short[0];
        }
        return Arrays.copyOf(this.bloodRows[n], this.bloodRows[n].length);
    }

    public short[] speffectRow(int n) {
        if (n < 0 || n >= this.speffectRows.length || this.speffectRows[n] == null) {
            return new short[0];
        }
        return Arrays.copyOf(this.speffectRows[n], this.speffectRows[n].length);
    }

    public byte[] bufDebufVisualRow(int n, int n2) {
        byte[][] byArray;
        if (n < 0 || n >= this.bufRowMaps.length || n2 < 0 || n2 >= this.bufRowMaps[n].length) {
            return new byte[0];
        }
        byte by = this.bufRowMaps[n][n2];
        byte[][] byArray2 = byArray = n == 0 ? this.bufBuffRows : this.bufDebuffRows;
        if (by < 0 || by >= byArray.length || byArray[by] == null) {
            return new byte[0];
        }
        return Arrays.copyOf(byArray[by], byArray[by].length);
    }

    public short[] cposRow(int n, int n2) {
        if (n < 0 || n >= this.cposGroups.length || this.cposGroups[n] == null || n2 < 0 || n2 >= this.cposGroups[n].length || this.cposGroups[n][n2] == null) {
            return new short[0];
        }
        return Arrays.copyOf(this.cposGroups[n][n2], this.cposGroups[n][n2].length);
    }

    public short[] posRow(int n) {
        if (n < 0 || n >= this.posRows.length || this.posRows[n] == null) {
            return new short[0];
        }
        return Arrays.copyOf(this.posRows[n], this.posRows[n].length);
    }

    public static String sourceSummary(int n) {
        VqsvBattleAnimationTables vqsvBattleAnimationTables = VqsvBattleAnimationTables.instance();
        return "effectRows=" + vqsvBattleAnimationTables.effectRows.length + " speffectRows=" + vqsvBattleAnimationTables.speffectRows.length + " bloodRows=" + vqsvBattleAnimationTables.bloodRows.length + " bufBuffRows=" + vqsvBattleAnimationTables.bufBuffRows.length + " bufDebuffRows=" + vqsvBattleAnimationTables.bufDebuffRows.length + " skill" + n + "=" + Arrays.toString(vqsvBattleAnimationTables.effectRow(n));
    }

    private static VqsvBattleAnimationTables load() {
        try {
            AssetPaths assetPaths = AssetPaths.fromWorkingTree(GameConfig.defaultConfig());
            ResourceLocator resourceLocator = new ResourceLocator(assetPaths);
            byte[][] byArray = VqsvBattleAnimationTables.readByteRows(resourceLocator.binary(assetPaths.scriptOriginal("effect.mid")));
            short[][] sArray = BinaryTables.readShortRows(resourceLocator.binary(assetPaths.scriptOriginal("speffect.mid")));
            short[][] sArray2 = BinaryTables.readShortRows(resourceLocator.binary(assetPaths.scriptOriginal("blood.mid")));
            BinaryReader binaryReader = resourceLocator.binary(assetPaths.scriptOriginal("bufDebuf.mid"));
            byte[][] byArray2 = VqsvBattleAnimationTables.readByteRows(binaryReader);
            byte[][] byArray3 = VqsvBattleAnimationTables.readByteRows(binaryReader);
            byte[][] byArray4 = VqsvBattleAnimationTables.readByteRows(binaryReader);
            short[][] sArray3 = BinaryTables.readShortRows(resourceLocator.binary(assetPaths.scriptOriginal("pos.mid")));
            BinaryReader binaryReader2 = resourceLocator.binary(assetPaths.scriptOriginal("cpos.mid"));
            short[][][] sArrayArray = new short[3][][];
            for (int i = 0; i < sArrayArray.length; ++i) {
                sArrayArray[i] = BinaryTables.readShortRows(binaryReader2);
            }
            return new VqsvBattleAnimationTables(byArray, sArray, sArray2, byArray2, byArray3, byArray4, sArray3, sArrayArray);
        }
        catch (RuntimeException runtimeException) {
            throw new IllegalStateException("Cannot load battle animation tables from source resources", runtimeException);
        }
    }

    private static byte[][] readByteRows(BinaryReader binaryReader) {
        int n = binaryReader.readShort();
        if (n < 0) {
            throw new IllegalStateException("Negative byte row count: " + n);
        }
        byte[][] byArrayArray = new byte[n][];
        for (int i = 0; i < n; ++i) {
            short s = binaryReader.readShort();
            if (s < 0) {
                throw new IllegalStateException("Negative byte row length: " + s);
            }
            byArrayArray[i] = binaryReader.readBytes(s);
        }
        return byArrayArray;
    }
}

