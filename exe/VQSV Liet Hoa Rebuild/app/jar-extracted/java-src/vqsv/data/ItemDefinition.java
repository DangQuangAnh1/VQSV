/*
 * Decompiled with CFR 0.152.
 */
package vqsv.data;

import vqsv.data.UnifiedItemAliasRecord;
import vqsv.data.UnifiedItemRecord;

public final class ItemDefinition {
    public final int id;
    public final int textId;
    public final int iconCell;
    public final int descriptionTextId;
    public final String name;
    public final String description;
    public final int bagChannel;
    public final String stableKey;
    public final String iconResource;
    public final boolean mechanicsImplemented;

    public ItemDefinition(int n, int n2, int n3, int n4, String string, String string2, int n5) {
        this.id = n;
        this.textId = n2;
        this.iconCell = n3;
        this.descriptionTextId = n4;
        this.name = string;
        this.description = string2;
        this.bagChannel = n5;
        this.stableKey = "";
        this.iconResource = "";
        this.mechanicsImplemented = true;
    }

    public ItemDefinition(UnifiedItemRecord unifiedItemRecord, int n) {
        this.id = unifiedItemRecord.runtimeId;
        this.textId = 0;
        this.iconCell = unifiedItemRecord.frameId < 0 ? 0 : unifiedItemRecord.frameId;
        this.descriptionTextId = 0;
        this.name = unifiedItemRecord.name;
        this.description = unifiedItemRecord.description;
        this.bagChannel = n;
        this.stableKey = unifiedItemRecord.stableKey;
        this.iconResource = unifiedItemRecord.iconResource;
        this.mechanicsImplemented = unifiedItemRecord.mechanicsImplemented;
    }

    public ItemDefinition(UnifiedItemAliasRecord unifiedItemAliasRecord, UnifiedItemRecord unifiedItemRecord, int n) {
        this.id = unifiedItemRecord.runtimeId;
        this.textId = 0;
        this.iconCell = unifiedItemAliasRecord.frameId < 0 ? 0 : unifiedItemAliasRecord.frameId;
        this.descriptionTextId = 0;
        this.name = unifiedItemAliasRecord.name;
        this.description = unifiedItemAliasRecord.description;
        this.bagChannel = n;
        this.stableKey = unifiedItemAliasRecord.stableKey;
        this.iconResource = unifiedItemAliasRecord.iconResource;
        this.mechanicsImplemented = unifiedItemRecord.mechanicsImplemented;
    }
}

