/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vqsv.battle.data.BadgeRow;
import vqsv.battle.data.BattleBuffRow;
import vqsv.battle.data.BattleDebuffRow;
import vqsv.battle.data.BattleEffectRow;
import vqsv.battle.data.BattleHeldItemRow;
import vqsv.battle.data.BattleItemRow;
import vqsv.battle.data.BattleSkillRow;
import vqsv.battle.data.BattleSpeciesRow;
import vqsv.battle.data.BattleStatusRow;
import vqsv.battle.data.LearnThresholdRow;
import vqsv.battle.data.PetStatProfileOwner;
import vqsv.battle.data.PetStatProfileVersion;
import vqsv.battle.data.SpecialRewardRow;
import vqsv.battle.data.UnifiedSkillCatalog;
import vqsv.battle.data.UnifiedSkillProfile;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.core.GameConfig;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.pet.data.UnifiedV4PetCatalog;
import vqsv.resource.AssetPaths;
import vqsv.resource.BinaryReader;
import vqsv.resource.BinaryTables;
import vqsv.resource.ResourceLocator;
import vqsv.text.VqsvTextCodec;

public final class VqsvBattleTables {
    private static final int SOURCE_GROUP_COUNT = 9;
    private static final String UNIFIED_PET_GROWTH_V2_RESOURCE = "/vqsv/data/unified/pet-growth/unified-pet-growth-v2/db.mid";
    private static final String UNIFIED_PET_GROWTH_V3_RESOURCE = "/vqsv/data/unified/pet-growth/unified-pet-growth-v3/db.mid";
    private static final String UNIFIED_PET_GROWTH_V4_RESOURCE = "/vqsv/data/unified/pet-growth/unified-pet-growth-v4/db.mid";
    private static final Map<PetStatProfileVersion, VqsvBattleTables> PROFILE_CACHE = new EnumMap<PetStatProfileVersion, VqsvBattleTables>(PetStatProfileVersion.class);
    private static VqsvBattleTables cached;
    private final short[][][] groups;
    private final String[] texts;
    private final PetStatProfileOwner petStatProfileOwner;

    private VqsvBattleTables(short[][][] sArray, String[] stringArray, PetStatProfileOwner petStatProfileOwner) {
        this.groups = sArray;
        this.texts = stringArray;
        this.petStatProfileOwner = petStatProfileOwner;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static VqsvBattleTables instance() {
        if (cached == null) {
            cached = VqsvBattleTables.load();
            Map<PetStatProfileVersion, VqsvBattleTables> map = PROFILE_CACHE;
            synchronized (map) {
                PROFILE_CACHE.put(cached.petStatProfileVersion(), cached);
            }
        }
        return cached;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static VqsvBattleTables forProfile(PetStatProfileVersion petStatProfileVersion) {
        Objects.requireNonNull(petStatProfileVersion, "profile");
        VqsvBattleTables vqsvBattleTables = VqsvBattleTables.instance();
        if (vqsvBattleTables.petStatProfileVersion() == petStatProfileVersion) {
            return vqsvBattleTables;
        }
        Map<PetStatProfileVersion, VqsvBattleTables> map = PROFILE_CACHE;
        synchronized (map) {
            VqsvBattleTables vqsvBattleTables2 = PROFILE_CACHE.get((Object)petStatProfileVersion);
            if (vqsvBattleTables2 != null) {
                return vqsvBattleTables2;
            }
            VqsvBattleTables vqsvBattleTables3 = VqsvBattleTables.loadForProfile(petStatProfileVersion, AssetPaths.fromWorkingTree(GameConfig.defaultConfig()));
            PROFILE_CACHE.put(petStatProfileVersion, vqsvBattleTables3);
            return vqsvBattleTables3;
        }
    }

    public static String sourceSummary() {
        VqsvBattleTables vqsvBattleTables = VqsvBattleTables.instance();
        StringBuilder stringBuilder = new StringBuilder("battleTables");
        stringBuilder.append(" profile=").append(vqsvBattleTables.petStatProfileVersion().runtimeToken());
        for (int i = 0; i < 9; ++i) {
            stringBuilder.append(" g").append(i).append('=').append(vqsvBattleTables.rowCount(i));
        }
        BattleSpeciesRow battleSpeciesRow = vqsvBattleTables.species(34);
        BattleSpeciesRow battleSpeciesRow2 = vqsvBattleTables.species(68);
        BattleSpeciesRow battleSpeciesRow3 = vqsvBattleTables.species(5);
        stringBuilder.append(" species34=").append(battleSpeciesRow == null ? "missing" : battleSpeciesRow.shortDebugName());
        stringBuilder.append(" species68=").append(battleSpeciesRow2 == null ? "missing" : battleSpeciesRow2.shortDebugName());
        stringBuilder.append(" species5=").append(battleSpeciesRow3 == null ? "missing" : battleSpeciesRow3.shortDebugName());
        return stringBuilder.toString();
    }

    private static VqsvBattleTables load() {
        PetStatProfileVersion petStatProfileVersion = PetStatProfileVersion.runtimeSelection();
        try {
            return VqsvBattleTables.loadForProfile(petStatProfileVersion, AssetPaths.fromWorkingTree(GameConfig.defaultConfig()));
        }
        catch (RuntimeException runtimeException) {
            throw new IllegalStateException("Cannot load battle tables for profile " + petStatProfileVersion.runtimeToken(), runtimeException);
        }
    }

    static VqsvBattleTables loadForProfile(PetStatProfileVersion petStatProfileVersion, AssetPaths assetPaths) {
        BinaryReader binaryReader = petStatProfileVersion == PetStatProfileVersion.SOURCE_V1 ? new ResourceLocator(assetPaths).binary(assetPaths.scriptOriginal("db.mid")) : VqsvBattleTables.unifiedPetGrowthReader(petStatProfileVersion);
        short[][][] sArrayArray = new short[9][][];
        for (int i = 0; i < sArrayArray.length; ++i) {
            sArrayArray[i] = BinaryTables.readShortRows(binaryReader);
        }
        PetStatProfileOwner petStatProfileOwner = petStatProfileVersion == PetStatProfileVersion.SOURCE_V1 ? PetStatProfileOwner.sourceV1() : PetStatProfileOwner.unifiedPetGrowth(petStatProfileVersion, BinaryTables.readShortRows(binaryReader));
        if (binaryReader.hasRemaining()) {
            throw new IllegalStateException("Pet stat db.mid contains unexpected trailing bytes for profile " + petStatProfileVersion.runtimeToken());
        }
        return new VqsvBattleTables(sArrayArray, VqsvBattleTables.readTextRows(assetPaths), petStatProfileOwner);
    }

    private static BinaryReader unifiedPetGrowthReader(PetStatProfileVersion petStatProfileVersion) {
        BinaryReader binaryReader;
        block15: {
            String string;
            if (petStatProfileVersion == PetStatProfileVersion.UNIFIED_PET_GROWTH_V2) {
                string = UNIFIED_PET_GROWTH_V2_RESOURCE;
            } else if (petStatProfileVersion == PetStatProfileVersion.UNIFIED_PET_GROWTH_V3) {
                string = UNIFIED_PET_GROWTH_V3_RESOURCE;
            } else if (petStatProfileVersion == PetStatProfileVersion.UNIFIED_PET_GROWTH_V4 || petStatProfileVersion == PetStatProfileVersion.UNIFIED_PET_GROWTH_V5) {
                string = UNIFIED_PET_GROWTH_V4_RESOURCE;
            } else {
                throw new IllegalArgumentException("No unified Pet growth resource for " + petStatProfileVersion.runtimeToken());
            }
            InputStream inputStream = VqsvBattleTables.class.getResourceAsStream(string);
            try {
                if (inputStream == null) {
                    throw new IllegalStateException("Missing unified Pet growth resource: " + string);
                }
                binaryReader = new BinaryReader(inputStream.readAllBytes(), string);
                if (inputStream == null) break block15;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    throw new IllegalStateException("Cannot read unified Pet growth resource: " + string, iOException);
                }
            }
            inputStream.close();
        }
        return binaryReader;
    }

    public PetStatProfileVersion petStatProfileVersion() {
        return this.petStatProfileOwner.version();
    }

    PetStatProfileOwner petStatProfileOwner() {
        return this.petStatProfileOwner;
    }

    public int rowCount(int n) {
        short[][] sArray = this.groupRows(n);
        return sArray == null ? 0 : sArray.length;
    }

    public short[] row(int n, int n2) {
        short[][] sArray = this.groupRows(n);
        if (sArray == null || n2 < 0 || n2 >= sArray.length) {
            return null;
        }
        return sArray[n2] == null ? null : Arrays.copyOf(sArray[n2], sArray[n2].length);
    }

    public BattleSpeciesRow species(int n) {
        short[] sArray = this.row(0, n);
        if (sArray != null) {
            return new BattleSpeciesRow(this, n, sArray);
        }
        if (this.petStatProfileVersion() == PetStatProfileVersion.SOURCE_V1 || !UnifiedSkillProfile.unifiedEnabled()) {
            return null;
        }
        UnifiedPetRecord unifiedPetRecord = UnifiedPetCatalog.instance().byRuntimeId(n);
        if (unifiedPetRecord == null) {
            unifiedPetRecord = UnifiedV4PetCatalog.instance().byRuntimeId(n);
        }
        return unifiedPetRecord == null ? null : new BattleSpeciesRow(this, unifiedPetRecord);
    }

    public BattleSkillRow skill(int n) {
        UnifiedSkillRecord unifiedSkillRecord;
        UnifiedSkillRecord unifiedSkillRecord2 = unifiedSkillRecord = UnifiedSkillProfile.unifiedEnabled() ? UnifiedSkillCatalog.instance().byRuntimeId(n) : null;
        if (unifiedSkillRecord != null) {
            return new BattleSkillRow(this, unifiedSkillRecord);
        }
        short[] sArray = this.row(1, n);
        if (sArray != null) {
            return new BattleSkillRow(this, n, sArray);
        }
        return null;
    }

    public BadgeRow badge(int n) {
        short[] sArray = this.row(2, n);
        return sArray == null ? null : new BadgeRow(this, n, sArray);
    }

    public BattleStatusRow status(int n) {
        short[] sArray = this.row(3, n);
        return sArray == null ? null : new BattleStatusRow(this, n, sArray);
    }

    public BattleHeldItemRow heldItem(int n) {
        short[] sArray = this.row(3, n);
        return sArray == null ? null : new BattleHeldItemRow(this, n, sArray);
    }

    public BattleItemRow item(int n) {
        short[] sArray = this.row(4, n);
        return sArray == null ? null : new BattleItemRow(this, n, sArray);
    }

    public SpecialRewardRow specialReward(int n) {
        short[] sArray = this.row(5, n);
        return sArray == null ? null : new SpecialRewardRow(this, n, sArray);
    }

    public BattleBuffRow buff(int n) {
        short[] sArray = this.row(6, n);
        return sArray == null ? null : new BattleBuffRow(this, n, sArray);
    }

    public BattleDebuffRow debuff(int n) {
        short[] sArray = this.row(7, n);
        return sArray == null ? null : new BattleDebuffRow(this, n, sArray);
    }

    public LearnThresholdRow learnThreshold(int n) {
        short[] sArray = this.row(8, n);
        return sArray == null ? null : new LearnThresholdRow(n, sArray);
    }

    public BattleEffectRow effect(int n, int n2) {
        if (n == 0) {
            return this.buff(n2);
        }
        if (n == 1) {
            return this.debuff(n2);
        }
        return null;
    }

    public String text(int n, String string) {
        if (n < 0 || n >= this.texts.length || this.texts[n] == null || this.texts[n].isEmpty()) {
            return string;
        }
        return this.texts[n];
    }

    private short[][] groupRows(int n) {
        if (n < 0 || n >= this.groups.length) {
            return null;
        }
        return this.groups[n];
    }

    private static String[] readTextRows(AssetPaths assetPaths) {
        Path path = assetPaths.modulesRoot().resolve("script").resolve("decoded").resolve("data__script__chs.mid.json");
        try {
            String string = Files.readString((Path)path, (Charset)StandardCharsets.UTF_8);
            ArrayList<String> arrayList = new ArrayList<String>();
            Matcher matcher = Pattern.compile("\\[\\s*\"((?:\\\\.|[^\"])*)\"\\s*\\]").matcher(string);
            while (matcher.find()) {
                arrayList.add(VqsvTextCodec.decodeMojibake(VqsvBattleTables.unescapeJsonString(matcher.group(1))));
            }
            return arrayList.toArray(new String[0]);
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot read source battle text rows: " + String.valueOf(path), iOException);
        }
    }

    private static String unescapeJsonString(String string) {
        StringBuilder stringBuilder = new StringBuilder(string.length());
        block7: for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c != '\\' || i + 1 >= string.length()) {
                stringBuilder.append(c);
                continue;
            }
            char c2 = string.charAt(++i);
            switch (c2) {
                case '\"': 
                case '/': 
                case '\\': {
                    stringBuilder.append(c2);
                    continue block7;
                }
                case 'n': {
                    stringBuilder.append('\n');
                    continue block7;
                }
                case 'r': {
                    stringBuilder.append('\r');
                    continue block7;
                }
                case 't': {
                    stringBuilder.append('\t');
                    continue block7;
                }
                case 'u': {
                    if (i + 4 >= string.length()) continue block7;
                    stringBuilder.append((char)Integer.parseInt(string.substring(i + 1, i + 5), 16));
                    i += 4;
                    continue block7;
                }
                default: {
                    stringBuilder.append(c2);
                }
            }
        }
        return stringBuilder.toString();
    }

    public static int get(short[] sArray, int n, int n2) {
        if (sArray == null || n < 0 || n >= sArray.length) {
            return n2;
        }
        return sArray[n];
    }
}

