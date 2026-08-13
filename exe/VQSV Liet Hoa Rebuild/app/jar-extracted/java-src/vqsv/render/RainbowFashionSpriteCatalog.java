/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.util.HashMap;
import java.util.Map;
import vqsv.fashion.SourceFashionCatalog;
import vqsv.fashion.SourceFashionRecord;
import vqsv.render.RainbowSpriteDataLoader;
import vqsv.render.SpriteData;

final class RainbowFashionSpriteCatalog {
    private static final Map<String, RainbowSpriteDataLoader.SourceSprite> SOURCES = new HashMap<String, RainbowSpriteDataLoader.SourceSprite>();

    private RainbowFashionSpriteCatalog() {
    }

    static SpriteData load(SourceFashionRecord sourceFashionRecord) {
        if (sourceFashionRecord.sourceKind != SourceFashionRecord.SourceKind.CAU_VONG) {
            throw new IllegalArgumentException("Not a Rainbow fashion " + sourceFashionRecord.stableKey);
        }
        String string = "/" + RainbowFashionSpriteCatalog.stripExtension(sourceFashionRecord.packagedMetadata);
        RainbowSpriteDataLoader.SourceSprite sourceSprite = SOURCES.computeIfAbsent(string, string2 -> RainbowSpriteDataLoader.load(SourceFashionCatalog.class, string, 1));
        return sourceSprite.project(sourceFashionRecord.animationBase, sourceFashionRecord.animationSpan);
    }

    private static String stripExtension(String string) {
        return string.endsWith(".data") ? string.substring(0, string.length() - 5) : string;
    }
}

