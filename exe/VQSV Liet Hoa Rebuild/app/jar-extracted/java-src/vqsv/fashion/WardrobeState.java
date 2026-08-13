/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import vqsv.fashion.FashionEconomyState;
import vqsv.fashion.SourceFashionCatalog;
import vqsv.fashion.SourceFashionRecord;

public final class WardrobeState {
    private final Set<String> ownedStableKeys = new LinkedHashSet<String>();
    private final FashionEconomyState economy = new FashionEconomyState();
    private String selectedStableKey;

    public WardrobeState() {
        this.ownedStableKeys.add("FASH-BASE-NEIL");
        this.selectedStableKey = "FASH-BASE-NEIL";
    }

    public String profileVersion() {
        return "source-fashion-v1";
    }

    public String selectedStableKey() {
        return this.selectedStableKey;
    }

    public FashionEconomyState economy() {
        return this.economy;
    }

    public SourceFashionRecord selectedRecord() {
        return SourceFashionCatalog.instance().byStableKey(this.selectedStableKey);
    }

    public boolean isOwned(String string) {
        return this.ownedStableKeys.contains(string);
    }

    public int ownedCount() {
        return this.ownedStableKeys.size();
    }

    public boolean grant(String string) {
        SourceFashionRecord sourceFashionRecord = WardrobeState.requireRecord(string);
        return this.ownedStableKeys.add(sourceFashionRecord.stableKey);
    }

    public boolean equip(String string) {
        SourceFashionRecord sourceFashionRecord = WardrobeState.requireRecord(string);
        if (!this.ownedStableKeys.contains(sourceFashionRecord.stableKey)) {
            return false;
        }
        this.selectedStableKey = sourceFashionRecord.stableKey;
        return true;
    }

    public List<String> ownedStableKeys() {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (SourceFashionRecord sourceFashionRecord : SourceFashionCatalog.instance().records()) {
            if (!this.ownedStableKeys.contains(sourceFashionRecord.stableKey)) continue;
            arrayList.add(sourceFashionRecord.stableKey);
        }
        return Collections.unmodifiableList(arrayList);
    }

    public void restore(String string, List<String> list, String string2) {
        if (!"source-fashion-v1".equals(string)) {
            throw new IllegalArgumentException("Unknown fashion profile version " + string + ".");
        }
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        for (String string3 : list) {
            linkedHashSet.add(WardrobeState.requireRecord((String)string3).stableKey);
        }
        linkedHashSet.add("FASH-BASE-NEIL");
        SourceFashionRecord sourceFashionRecord = WardrobeState.requireRecord(string2);
        if (!linkedHashSet.contains(sourceFashionRecord.stableKey)) {
            throw new IllegalArgumentException("Selected fashion is not owned: " + sourceFashionRecord.stableKey + ".");
        }
        this.ownedStableKeys.clear();
        this.ownedStableKeys.addAll(linkedHashSet);
        this.selectedStableKey = sourceFashionRecord.stableKey;
    }

    private static SourceFashionRecord requireRecord(String string) {
        SourceFashionRecord sourceFashionRecord = SourceFashionCatalog.instance().byStableKey(string);
        if (sourceFashionRecord == null) {
            throw new IllegalArgumentException("Unknown source fashion " + string + ".");
        }
        return sourceFashionRecord;
    }
}

