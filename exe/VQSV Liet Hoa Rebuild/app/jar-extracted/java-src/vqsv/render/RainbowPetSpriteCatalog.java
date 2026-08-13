/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.util.HashMap;
import java.util.Map;
import vqsv.pet.data.UnifiedPetCatalog;
import vqsv.pet.data.UnifiedPetRecord;
import vqsv.render.RainbowSpriteDataLoader;
import vqsv.render.SpriteData;

final class RainbowPetSpriteCatalog {
    private static final String ROOT = "/vqsv/data/unified/rainbow-pets/unified-rainbow-pet-v3/npc2/";
    private static final Map<Integer, RainbowSpriteDataLoader.SourceSprite> GROUPS = new HashMap<Integer, RainbowSpriteDataLoader.SourceSprite>();

    private RainbowPetSpriteCatalog() {
    }

    static boolean owns(int n) {
        return UnifiedPetCatalog.instance().isRainbowVisual(n);
    }

    static SpriteData load(int n) {
        UnifiedPetRecord unifiedPetRecord = UnifiedPetCatalog.instance().byRuntimeId(100 + n - 1000);
        if (unifiedPetRecord == null || unifiedPetRecord.visualId != n) {
            throw new IllegalStateException("Unknown Rainbow Pet visual " + n);
        }
        RainbowSpriteDataLoader.SourceSprite sourceSprite = GROUPS.computeIfAbsent(unifiedPetRecord.spriteGroup, RainbowPetSpriteCatalog::loadGroup);
        int n2 = unifiedPetRecord.spriteVariant * 3;
        if (n2 < 0 || n2 + 2 >= sourceSprite.animationCount()) {
            throw new IllegalStateException("Missing Rainbow idle/action/faint visual " + n);
        }
        return sourceSprite.project(n2, 3);
    }

    private static RainbowSpriteDataLoader.SourceSprite loadGroup(int n) {
        return RainbowSpriteDataLoader.load(RainbowPetSpriteCatalog.class, ROOT + n, RainbowPetSpriteCatalog.shortMetadata(n) ? 2 : 1);
    }

    private static boolean shortMetadata(int n) {
        switch (n) {
            case 4: 
            case 6: 
            case 8: 
            case 13: 
            case 18: 
            case 19: 
            case 23: 
            case 25: 
            case 26: 
            case 43: 
            case 44: 
            case 45: 
            case 46: 
            case 47: 
            case 48: 
            case 49: 
            case 50: 
            case 51: 
            case 52: 
            case 53: {
                return true;
            }
        }
        return false;
    }
}

