/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PetTraitMechanicParameters {
    private final Map<String, Integer> integers;
    private final Map<String, BigDecimal> decimals;
    private final Map<String, Boolean> booleans;
    private final Map<String, String> strings;
    private final Map<String, List<String>> stringLists;

    PetTraitMechanicParameters(Map<String, Integer> map, Map<String, BigDecimal> map2, Map<String, Boolean> map3, Map<String, String> map4, Map<String, List<String>> map5) {
        this.integers = Collections.unmodifiableMap(new LinkedHashMap<String, Integer>(map));
        this.decimals = Collections.unmodifiableMap(new LinkedHashMap<String, BigDecimal>(map2));
        this.booleans = Collections.unmodifiableMap(new LinkedHashMap<String, Boolean>(map3));
        this.strings = Collections.unmodifiableMap(new LinkedHashMap<String, String>(map4));
        LinkedHashMap<String, List<String>> linkedHashMap = new LinkedHashMap<String, List<String>>();
        for (Map.Entry<String, List<String>> entry : map5.entrySet()) {
            linkedHashMap.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
        }
        this.stringLists = Collections.unmodifiableMap(linkedHashMap);
    }

    public int integer(String string) {
        Integer n = this.integers.get(string);
        if (n == null) {
            throw new IllegalArgumentException("Trait parameter is not an integer: " + string);
        }
        return n;
    }

    public BigDecimal decimal(String string) {
        BigDecimal bigDecimal = this.decimals.get(string);
        if (bigDecimal == null) {
            throw new IllegalArgumentException("Trait parameter is not a decimal: " + string);
        }
        return bigDecimal;
    }

    public boolean bool(String string) {
        Boolean bl = this.booleans.get(string);
        if (bl == null) {
            throw new IllegalArgumentException("Trait parameter is not a boolean: " + string);
        }
        return bl;
    }

    public String string(String string) {
        String string2 = this.strings.get(string);
        if (string2 == null) {
            throw new IllegalArgumentException("Trait parameter is not a string: " + string);
        }
        return string2;
    }

    public List<String> stringList(String string) {
        List<String> list = this.stringLists.get(string);
        if (list == null) {
            throw new IllegalArgumentException("Trait parameter is not a string list: " + string);
        }
        return list;
    }

    public boolean contains(String string) {
        return this.integers.containsKey(string) || this.decimals.containsKey(string) || this.booleans.containsKey(string) || this.strings.containsKey(string) || this.stringLists.containsKey(string);
    }

    public int size() {
        return this.integers.size() + this.decimals.size() + this.booleans.size() + this.strings.size() + this.stringLists.size();
    }

    Set<String> keys() {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        linkedHashSet.addAll(this.integers.keySet());
        linkedHashSet.addAll(this.decimals.keySet());
        linkedHashSet.addAll(this.booleans.keySet());
        linkedHashSet.addAll(this.strings.keySet());
        linkedHashSet.addAll(this.stringLists.keySet());
        return Collections.unmodifiableSet(linkedHashSet);
    }
}

