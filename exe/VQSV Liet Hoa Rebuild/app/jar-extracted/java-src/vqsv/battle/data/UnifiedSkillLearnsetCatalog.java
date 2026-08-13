/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import vqsv.battle.data.UnifiedSkillCatalog;
import vqsv.battle.data.UnifiedSkillRecord;
import vqsv.pet.data.UnifiedV4PetCatalog;

public final class UnifiedSkillLearnsetCatalog {
    public static final int EVOLUTION_COUNT = 133;
    private static final UnifiedSkillLearnsetCatalog INSTANCE = UnifiedSkillLearnsetCatalog.load();
    private final Map<String, List<Entry>> byPet;
    private final Map<String, List<String>> parentsByPet;
    private final Map<String, List<String>> childrenByPet;
    private final int count;

    private UnifiedSkillLearnsetCatalog(Map<String, List<Entry>> map, Map<String, List<String>> map2, Map<String, List<String>> map3, int n) {
        this.byPet = Collections.unmodifiableMap(map);
        this.parentsByPet = Collections.unmodifiableMap(map2);
        this.childrenByPet = Collections.unmodifiableMap(map3);
        this.count = n;
    }

    public static UnifiedSkillLearnsetCatalog instance() {
        return INSTANCE;
    }

    public int count() {
        return this.count;
    }

    public Set<String> petKeys() {
        return this.byPet.keySet();
    }

    public List<Entry> entries(String string) {
        List<Entry> list = this.byPet.get(string);
        return list == null ? Collections.emptyList() : list;
    }

    public List<Entry> accessibleEntries(String string) {
        if (string == null || string.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<Entry> arrayList = new ArrayList<Entry>();
        HashSet<String> hashSet = new HashSet<String>();
        HashSet<Integer> hashSet2 = new HashSet<Integer>();
        this.collectAccessible(string, string, hashSet, hashSet2, arrayList);
        arrayList.sort(Comparator.comparingInt(entry -> entry.unlockLevel).thenComparingInt(entry -> entry.sortOrder).thenComparing(entry -> entry.skillKey));
        return Collections.unmodifiableList(arrayList);
    }

    public List<Entry> progressionEntries(String string) {
        ArrayList<Entry> arrayList = new ArrayList<Entry>(this.accessibleEntries(string));
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (Entry entry2 : arrayList) {
            hashSet.add(entry2.runtimeSkillId);
        }
        this.collectDescendantEntries(string, new HashSet<String>(), hashSet, arrayList);
        arrayList.sort(Comparator.comparingInt(entry -> entry.unlockLevel).thenComparingInt(entry -> entry.sortOrder).thenComparing(entry -> entry.skillKey));
        return Collections.unmodifiableList(arrayList);
    }

    public List<Entry> familyEntries(String string) {
        if (string == null || string.isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        this.collectRoots(string, new HashSet<String>(), linkedHashSet);
        ArrayList<Entry> arrayList = new ArrayList<Entry>();
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (String string2 : linkedHashSet) {
            for (Entry entry2 : this.entries(string2)) {
                if (!hashSet.add(entry2.runtimeSkillId)) continue;
                arrayList.add(entry2);
            }
            this.collectDescendantEntries(string2, new HashSet<String>(), hashSet, arrayList);
        }
        arrayList.sort(Comparator.comparingInt(entry -> entry.unlockLevel).thenComparingInt(entry -> entry.sortOrder).thenComparing(entry -> entry.skillKey));
        return Collections.unmodifiableList(arrayList);
    }

    public int[] unlockedCandidateIds(String string, int n, int[] nArray) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (Entry entry : this.accessibleEntries(string)) {
            if (entry.unlockLevel > n || UnifiedSkillLearnsetCatalog.contains(nArray, entry.runtimeSkillId)) continue;
            arrayList.add(entry.runtimeSkillId);
        }
        return arrayList.stream().mapToInt(Integer::intValue).toArray();
    }

    public int[] newlyUnlockedCandidateIds(String string, int n, int[] nArray) {
        return this.newlyUnlockedCandidateIds(string, n - 1, n, nArray);
    }

    public int[] newlyUnlockedCandidateIds(String string, int n, int n2, int[] nArray) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        int n3 = Math.min(n, n2);
        int n4 = Math.max(n, n2);
        for (Entry entry : this.accessibleEntries(string)) {
            if (entry.unlockLevel <= n3 || entry.unlockLevel > n4 || UnifiedSkillLearnsetCatalog.contains(nArray, entry.runtimeSkillId)) continue;
            arrayList.add(entry.runtimeSkillId);
        }
        return UnifiedSkillLearnsetCatalog.distinctIds(arrayList);
    }

    public int[] evolutionUnlockedCandidateIds(String string, String string2, int n, int[] nArray) {
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (Entry object : this.accessibleEntries(string)) {
            hashSet.add(object.runtimeSkillId);
        }
        ArrayList arrayList = new ArrayList();
        for (Entry entry : this.accessibleEntries(string2)) {
            if (entry.unlockLevel > n || hashSet.contains(entry.runtimeSkillId) || UnifiedSkillLearnsetCatalog.contains(nArray, entry.runtimeSkillId)) continue;
            arrayList.add(entry.runtimeSkillId);
        }
        return UnifiedSkillLearnsetCatalog.distinctIds(arrayList);
    }

    public int[] initialSkillIds(String string, int n) {
        List<Entry> list = this.accessibleEntries(string);
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        Object object = list.iterator();
        while (object.hasNext()) {
            Entry entry = object.next();
            if (entry.unlockLevel > n) continue;
            arrayList.add(entry.runtimeSkillId);
        }
        if (arrayList.isEmpty() && !list.isEmpty()) {
            arrayList.add(list.get((int)0).runtimeSkillId);
        }
        return ((Object)(object = (Object)UnifiedSkillLearnsetCatalog.distinctIds(arrayList))).length <= 5 ? object : (Object)Arrays.copyOf((int[])object, 5);
    }

    public boolean isAncestor(String string, String string2) {
        if (string == null || string2 == null) {
            return false;
        }
        HashSet<String> hashSet = new HashSet<String>();
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add(string2);
        while (!arrayList.isEmpty()) {
            String string3 = (String)arrayList.remove(arrayList.size() - 1);
            if (!hashSet.add(string3)) continue;
            if (string.equals(string3)) {
                return true;
            }
            arrayList.addAll(this.parentsByPet.getOrDefault(string3, Collections.emptyList()));
        }
        return false;
    }

    public static String lietHoaPetKey(int n) {
        if (n < 0 || n >= 100) {
            return "";
        }
        return String.format("LH-%03d", n);
    }

    public static String petKey(int n) {
        if (n >= 0 && n < 100) {
            return String.format("LH-%03d", n);
        }
        if (n >= 100 && n < 202) {
            return String.format("CV-%03d", n - 100);
        }
        if (UnifiedV4PetCatalog.isV4Species(n)) {
            String string = UnifiedV4PetCatalog.instance().petKey(n);
            return string == null ? "" : string;
        }
        return "";
    }

    private static UnifiedSkillLearnsetCatalog load() {
        Object object;
        Object object2;
        LinkedHashMap<String, List> linkedHashMap = new LinkedHashMap<String, List>();
        int n = 0;
        try {
            object2 = UnifiedSkillLearnsetCatalog.reader();
            try {
                String string2;
                object = ((BufferedReader)object2).readLine();
                if (object == null) {
                    throw new IllegalStateException("Empty unified learnset resource");
                }
                Header object3 = new Header((String)object);
                while ((string2 = ((BufferedReader)object2).readLine()) != null) {
                    if (string2.isEmpty()) continue;
                    Entry entry = new Entry(string2.split("\\t", -1), object3);
                    UnifiedSkillLearnsetCatalog.validate(entry);
                    linkedHashMap.computeIfAbsent(entry.petKey, string -> new ArrayList()).add(entry);
                    ++n;
                }
            }
            finally {
                if (object2 != null) {
                    ((BufferedReader)object2).close();
                }
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified learnsets", iOException);
        }
        if (n != 3404) {
            throw new IllegalStateException("Expected 3404 learnset rows, got " + n);
        }
        object2 = new LinkedHashMap();
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            object2.put((String)entry.getKey(), Collections.unmodifiableList((List)entry.getValue()));
        }
        object = UnifiedSkillLearnsetCatalog.loadEvolutionTopology();
        return new UnifiedSkillLearnsetCatalog((Map<String, List<Entry>>)object2, ((EvolutionTopology)object).parents, ((EvolutionTopology)object).children, n);
    }

    private static EvolutionTopology loadEvolutionTopology() {
        LinkedHashMap<String, List<String>> linkedHashMap = new LinkedHashMap<String, List<String>>();
        LinkedHashMap<String, List<String>> linkedHashMap2 = new LinkedHashMap<String, List<String>>();
        int n = 0;
        try (BufferedReader bufferedReader = UnifiedSkillLearnsetCatalog.evolutionReader();){
            String string2;
            String string3 = bufferedReader.readLine();
            if (string3 == null) {
                throw new IllegalStateException("Empty unified learnset evolution resource");
            }
            Header header = new Header(string3);
            while ((string2 = bufferedReader.readLine()) != null) {
                if (string2.isEmpty()) continue;
                String[] stringArray = string2.split("\\t", -1);
                String string4 = header.text(stringArray, "from_pet_key");
                String string5 = header.text(stringArray, "to_pet_key");
                if (string4.isEmpty() || string5.isEmpty() || string4.equals(string5)) {
                    throw new IllegalStateException("Invalid unified evolution edge " + string4 + "->" + string5);
                }
                linkedHashMap.computeIfAbsent(string5, string -> new ArrayList()).add(string4);
                linkedHashMap2.computeIfAbsent(string4, string -> new ArrayList()).add(string5);
                ++n;
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot load unified learnset evolution topology", iOException);
        }
        if (n != 133) {
            throw new IllegalStateException("Expected 133 evolution edges, got " + n);
        }
        return new EvolutionTopology(UnifiedSkillLearnsetCatalog.freezeTopology(linkedHashMap), UnifiedSkillLearnsetCatalog.freezeTopology(linkedHashMap2));
    }

    private static Map<String, List<String>> freezeTopology(Map<String, List<String>> map) {
        LinkedHashMap<String, List<String>> linkedHashMap = new LinkedHashMap<String, List<String>>();
        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            linkedHashMap.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
        }
        return Collections.unmodifiableMap(linkedHashMap);
    }

    private static void validate(Entry entry) {
        if (entry.petKey.isEmpty() || entry.skillKey.isEmpty() || entry.requiredFormPetKey.isEmpty() || entry.unlockLevel < 1 || entry.unlockLevel > 50) {
            throw new IllegalStateException("Invalid unified learnset row " + entry.skillKey);
        }
        if (!(entry.grantSet.equals("legacy-v5") || entry.grantSet.equals("vqsv4-additive-v1") || entry.grantSet.equals("vqsv4-native-v1") || entry.grantSet.equals("vqsv4-bridge-v1"))) {
            throw new IllegalStateException("Invalid learnset grant set " + entry.grantSet);
        }
        if (!(entry.progressionGrade.equals("basic") || entry.progressionGrade.equals("advanced") || entry.progressionGrade.equals("elite") || entry.progressionGrade.equals("ultimate"))) {
            throw new IllegalStateException("Invalid learnset progression grade " + entry.progressionGrade);
        }
        if (entry.skillKey.startsWith("CV-SKILL-") || entry.skillKey.startsWith("V4-SKILL-")) {
            UnifiedSkillRecord unifiedSkillRecord = UnifiedSkillCatalog.instance().byRuntimeId(entry.runtimeSkillId);
            if (unifiedSkillRecord == null || !unifiedSkillRecord.stableKey.equals(entry.skillKey)) {
                throw new IllegalStateException("Inactive/unmapped CV Skill in learnset " + entry.skillKey);
            }
        } else if (!entry.skillKey.startsWith("LH-SKILL-") || entry.runtimeSkillId < 0 || entry.runtimeSkillId >= 70) {
            throw new IllegalStateException("Invalid Li\u1ec7t H\u1ecfa Skill in learnset " + entry.skillKey);
        }
    }

    private static BufferedReader reader() {
        InputStream inputStream = UnifiedSkillLearnsetCatalog.class.getResourceAsStream("/vqsv/data/unified/skills/unified-skill-v8/learnsets.tsv");
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified learnsets.tsv");
        }
        return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
    }

    private static BufferedReader evolutionReader() {
        InputStream inputStream = UnifiedSkillLearnsetCatalog.class.getResourceAsStream("/vqsv/data/unified/skills/unified-skill-v8/learnset-evolutions.tsv");
        if (inputStream == null) {
            throw new IllegalStateException("Missing unified learnset-evolutions.tsv");
        }
        return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
    }

    private void collectAccessible(String string, String string2, Set<String> set, Set<Integer> set2, List<Entry> list) {
        if (!set.add(string)) {
            return;
        }
        for (String object : this.parentsByPet.getOrDefault(string, Collections.emptyList())) {
            this.collectAccessible(object, string2, set, set2, list);
        }
        for (Entry entry : this.entries(string)) {
            if (!this.isAncestor(entry.requiredFormPetKey, string2) || !set2.add(entry.runtimeSkillId)) continue;
            list.add(entry);
        }
    }

    private void collectDescendantEntries(String string, Set<String> set, Set<Integer> set2, List<Entry> list) {
        if (!set.add(string)) {
            return;
        }
        for (String string2 : this.childrenByPet.getOrDefault(string, Collections.emptyList())) {
            for (Entry entry : this.entries(string2)) {
                if (!set2.add(entry.runtimeSkillId)) continue;
                list.add(entry);
            }
            this.collectDescendantEntries(string2, set, set2, list);
        }
    }

    private void collectRoots(String string, Set<String> set, Set<String> set2) {
        if (!set.add(string)) {
            return;
        }
        List list = this.parentsByPet.getOrDefault(string, Collections.emptyList());
        if (list.isEmpty()) {
            set2.add(string);
            return;
        }
        for (String string2 : list) {
            this.collectRoots(string2, set, set2);
        }
    }

    private static int[] distinctIds(List<Integer> list) {
        LinkedHashSet<Integer> linkedHashSet = new LinkedHashSet<Integer>(list);
        return linkedHashSet.stream().mapToInt(Integer::intValue).toArray();
    }

    private static boolean contains(int[] nArray, int n) {
        if (nArray == null) {
            return false;
        }
        for (int n2 : nArray) {
            if (n2 != n) continue;
            return true;
        }
        return false;
    }

    public static final class Entry {
        public final String petKey;
        public final String skillKey;
        public final int runtimeSkillId;
        public final String grantSet;
        public final String progressionGrade;
        public final String requiredFormPetKey;
        public final int unlockLevel;
        public final String sourceType;
        public final String combatRole;
        public final boolean signature;
        public final int sortOrder;
        public final String provenance;

        private Entry(String[] stringArray, Header header) {
            this.petKey = header.text(stringArray, "pet_key");
            this.skillKey = header.text(stringArray, "skill_key");
            this.runtimeSkillId = header.integer(stringArray, "runtime_skill_id");
            this.grantSet = header.text(stringArray, "grant_set");
            this.progressionGrade = header.text(stringArray, "progression_grade");
            this.requiredFormPetKey = header.text(stringArray, "required_form_pet_key");
            this.unlockLevel = header.integer(stringArray, "unlock_level");
            this.sourceType = header.text(stringArray, "source_type");
            this.combatRole = header.text(stringArray, "combat_role");
            this.signature = header.integer(stringArray, "is_signature") == 1;
            this.sortOrder = header.integer(stringArray, "sort_order");
            this.provenance = header.text(stringArray, "provenance");
        }
    }

    private static final class Header {
        private final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        private Header(String string) {
            String[] stringArray = string.split("\\t", -1);
            for (int i = 0; i < stringArray.length; ++i) {
                this.indexes.put(stringArray[i], i);
            }
        }

        private String text(String[] stringArray, String string) {
            Integer n = this.indexes.get(string);
            if (n == null || n >= stringArray.length) {
                throw new IllegalStateException("Missing learnset column " + string);
            }
            return stringArray[n];
        }

        private int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
    }

    private static final class EvolutionTopology {
        private final Map<String, List<String>> parents;
        private final Map<String, List<String>> children;

        private EvolutionTopology(Map<String, List<String>> map, Map<String, List<String>> map2) {
            this.parents = map;
            this.children = map2;
        }
    }
}

