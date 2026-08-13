/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ImageAssetReport {
    private final List<Integer> originalIds;
    private final List<Integer> decodedIds;
    private final List<Integer> missingDecodedIds;
    private final List<Integer> missingOriginalIds;

    ImageAssetReport(List<Integer> list, List<Integer> list2) {
        this.originalIds = ImageAssetReport.sortedCopy(list);
        this.decodedIds = ImageAssetReport.sortedCopy(list2);
        this.missingDecodedIds = ImageAssetReport.difference(this.originalIds, this.decodedIds);
        this.missingOriginalIds = ImageAssetReport.difference(this.decodedIds, this.originalIds);
    }

    public List<Integer> originalIds() {
        return this.originalIds;
    }

    public List<Integer> decodedIds() {
        return this.decodedIds;
    }

    public List<Integer> missingDecodedIds() {
        return this.missingDecodedIds;
    }

    public List<Integer> missingOriginalIds() {
        return this.missingOriginalIds;
    }

    public int originalCount() {
        return this.originalIds.size();
    }

    public int decodedCount() {
        return this.decodedIds.size();
    }

    public boolean isCompletePairing() {
        return this.missingDecodedIds.isEmpty() && this.missingOriginalIds.isEmpty();
    }

    public String summary() {
        return "imgInventory=original:" + this.originalCount() + " decoded:" + this.decodedCount() + " missingDecoded:" + this.missingDecodedIds.size() + " missingOriginal:" + this.missingOriginalIds.size();
    }

    public String missingSummary(int n) {
        return "imgMissing=decoded" + ImageAssetReport.limitedList(this.missingDecodedIds, n) + " original" + ImageAssetReport.limitedList(this.missingOriginalIds, n);
    }

    private static List<Integer> sortedCopy(List<Integer> list) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(list);
        Collections.sort(arrayList);
        return List.copyOf(arrayList);
    }

    private static List<Integer> difference(List<Integer> list, List<Integer> list2) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (Integer n : list) {
            if (list2.contains(n)) continue;
            arrayList.add(n);
        }
        return List.copyOf(arrayList);
    }

    private static String limitedList(List<Integer> list, int n) {
        if (list.isEmpty()) {
            return "[]";
        }
        int n2 = Math.min(list.size(), Math.max(0, n));
        String string = list.size() > n2 ? "...+" + (list.size() - n2) : "";
        return list.subList(0, n2).toString() + string;
    }
}

