/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.trait;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vqsv.battle.trait.PetTraitHook;
import vqsv.battle.trait.PetTraitMechanicFamily;
import vqsv.battle.trait.PetTraitMechanicParameters;
import vqsv.battle.trait.PetTraitMechanicSpec;
import vqsv.pet.data.PetTraitCatalog;
import vqsv.pet.data.PetTraitDefinition;
import vqsv.pet.data.PetTraitSlotType;

public final class PetTraitMechanicRegistry {
    private static final String RESOURCE = "/vqsv/data/unified/pet-trait-mechanics/unified-pet-traits-v2/trait-mechanics.csv";
    private static final List<String> HEADER = Arrays.asList("trait_key", "runtime_id", "slot_type", "mechanic_family", "hook_mask", "parameter_schema", "parameters_json", "provenance");
    private static final PetTraitMechanicRegistry INSTANCE = PetTraitMechanicRegistry.load(PetTraitCatalog.instance());
    private final PetTraitMechanicSpec[] physicalSpecs;
    private final PetTraitMechanicSpec[] speciesSpecs;
    private final Map<String, PetTraitMechanicSpec> byStableKey;

    private PetTraitMechanicRegistry(PetTraitMechanicSpec[] petTraitMechanicSpecArray, PetTraitMechanicSpec[] petTraitMechanicSpecArray2, Map<String, PetTraitMechanicSpec> map) {
        this.physicalSpecs = petTraitMechanicSpecArray;
        this.speciesSpecs = petTraitMechanicSpecArray2;
        this.byStableKey = Collections.unmodifiableMap(map);
    }

    public static PetTraitMechanicRegistry instance() {
        return INSTANCE;
    }

    public int size() {
        return this.byStableKey.size();
    }

    public PetTraitMechanicSpec byStableKey(String string) {
        return this.byStableKey.get(string);
    }

    public PetTraitMechanicSpec physical(int n) {
        return n < 0 || n >= this.physicalSpecs.length ? null : this.physicalSpecs[n];
    }

    public PetTraitMechanicSpec species(int n) {
        return n < 0 || n >= this.speciesSpecs.length ? null : this.speciesSpecs[n];
    }

    private static PetTraitMechanicRegistry load(PetTraitCatalog petTraitCatalog) {
        List<List<String>> list = PetTraitMechanicRegistry.readCsv();
        if (list.size() != 39) {
            throw new IllegalStateException("Pet trait mechanics companion requires exactly 39 rows.");
        }
        PetTraitMechanicSpec[] petTraitMechanicSpecArray = new PetTraitMechanicSpec[19];
        PetTraitMechanicSpec[] petTraitMechanicSpecArray2 = new PetTraitMechanicSpec[20];
        HashMap<String, PetTraitMechanicSpec> hashMap = new HashMap<String, PetTraitMechanicSpec>();
        for (List<String> list2 : list) {
            PetTraitMechanicSpec[] petTraitMechanicSpecArray3;
            PetTraitMechanicFamily petTraitMechanicFamily;
            String string = PetTraitMechanicRegistry.required(list2, 0, "trait_key");
            int n = PetTraitMechanicRegistry.integer(list2, 1, "runtime_id");
            PetTraitSlotType petTraitSlotType = PetTraitMechanicRegistry.requireSlotType(PetTraitMechanicRegistry.required(list2, 2, "slot_type"));
            PetTraitDefinition petTraitDefinition = petTraitCatalog.byStableKey(string);
            if (petTraitDefinition == null || petTraitDefinition.runtimeId != n || petTraitDefinition.slotType != petTraitSlotType) {
                throw new IllegalStateException("Trait mechanics identity differs from frozen I1 catalog: " + string);
            }
            try {
                petTraitMechanicFamily = PetTraitMechanicFamily.valueOf(PetTraitMechanicRegistry.required(list2, 3, "mechanic_family"));
            }
            catch (IllegalArgumentException illegalArgumentException) {
                throw new IllegalStateException("Unknown Pet trait mechanic family for " + string, illegalArgumentException);
            }
            EnumSet<PetTraitHook> enumSet = PetTraitMechanicRegistry.parseHooks(PetTraitMechanicRegistry.required(list2, 4, "hook_mask"), string);
            String string2 = PetTraitMechanicRegistry.required(list2, 5, "parameter_schema");
            String string3 = PetTraitMechanicRegistry.required(list2, 6, "parameters_json");
            String string4 = PetTraitMechanicRegistry.required(list2, 7, "provenance");
            if (!(petTraitDefinition.parametersJson.equals(string3) && petTraitDefinition.provenance.equals(string4) && "unified_design".equals(string4))) {
                throw new IllegalStateException("Trait mechanics parameters/provenance differ from frozen I1 catalog: " + string);
            }
            PetTraitMechanicParameters petTraitMechanicParameters = PetTraitMechanicRegistry.parseAndValidateParameters(string, string2, string3);
            PetTraitMechanicSpec petTraitMechanicSpec = new PetTraitMechanicSpec(string, n, petTraitSlotType, petTraitMechanicFamily, enumSet, string2, petTraitMechanicParameters, string3, string4);
            if (hashMap.put(string, petTraitMechanicSpec) != null) {
                throw new IllegalStateException("Duplicate trait mechanics key: " + string);
            }
            PetTraitMechanicSpec[] petTraitMechanicSpecArray4 = petTraitMechanicSpecArray3 = petTraitSlotType == PetTraitSlotType.PHYSICAL ? petTraitMechanicSpecArray : petTraitMechanicSpecArray2;
            if (n < 0 || n >= petTraitMechanicSpecArray3.length || petTraitMechanicSpecArray3[n] != null) {
                throw new IllegalStateException("Duplicate/out-of-range trait mechanics runtime ID: " + string);
            }
            petTraitMechanicSpecArray3[n] = petTraitMechanicSpec;
        }
        PetTraitMechanicRegistry.requireComplete(petTraitMechanicSpecArray, "physical");
        PetTraitMechanicRegistry.requireComplete(petTraitMechanicSpecArray2, "species");
        return new PetTraitMechanicRegistry(petTraitMechanicSpecArray, petTraitMechanicSpecArray2, hashMap);
    }

    private static PetTraitSlotType requireSlotType(String string) {
        for (PetTraitSlotType petTraitSlotType : PetTraitSlotType.values()) {
            if (!petTraitSlotType.stableKey.equals(string)) continue;
            return petTraitSlotType;
        }
        throw new IllegalStateException("Unknown Pet trait mechanics slot type: " + string);
    }

    private static EnumSet<PetTraitHook> parseHooks(String string, String string2) {
        EnumSet<PetTraitHook> enumSet = EnumSet.noneOf(PetTraitHook.class);
        if ("NONE".equals(string)) {
            return enumSet;
        }
        for (String string3 : string.split("\\|")) {
            try {
                if (enumSet.add(PetTraitHook.valueOf(string3))) continue;
                throw new IllegalStateException("Duplicate Pet trait hook " + string3 + " for " + string2);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                throw new IllegalStateException("Unknown Pet trait hook " + string3 + " for " + string2, illegalArgumentException);
            }
        }
        return enumSet;
    }

    private static PetTraitMechanicParameters parseAndValidateParameters(String string, String string2, String string3) {
        Map<String, Object> map = new JsonCursor(string3).parseParameters();
        Map<String, SchemaField> map2 = PetTraitMechanicRegistry.parseSchema(string, string2);
        if (!map.keySet().equals(map2.keySet())) {
            throw new IllegalStateException("Trait parameter key coverage differs from schema for " + string + ": expected=" + String.valueOf(map2.keySet()) + " actual=" + String.valueOf(map.keySet()));
        }
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
        LinkedHashMap<String, BigDecimal> linkedHashMap2 = new LinkedHashMap<String, BigDecimal>();
        LinkedHashMap<String, Boolean> linkedHashMap3 = new LinkedHashMap<String, Boolean>();
        LinkedHashMap<String, String> linkedHashMap4 = new LinkedHashMap<String, String>();
        LinkedHashMap<String, List<String>> linkedHashMap5 = new LinkedHashMap<String, List<String>>();
        block7: for (Map.Entry<String, SchemaField> entry : map2.entrySet()) {
            String string4 = entry.getKey();
            SchemaField schemaField = entry.getValue();
            Object object = map.get(string4);
            switch (schemaField.type.ordinal()) {
                case 0: {
                    if (!(object instanceof Integer)) {
                        throw PetTraitMechanicRegistry.typeMismatch(string, string4, "integer");
                    }
                    int n = (Integer)object;
                    if (n < schemaField.minimum || n > schemaField.maximum) {
                        throw new IllegalStateException("Trait integer parameter out of range: " + string + "." + string4);
                    }
                    linkedHashMap.put(string4, n);
                    continue block7;
                }
                case 1: {
                    if (!(object instanceof BigDecimal)) {
                        throw PetTraitMechanicRegistry.typeMismatch(string, string4, "decimal");
                    }
                    BigDecimal bigDecimal = (BigDecimal)object;
                    if (bigDecimal.compareTo(BigDecimal.valueOf(schemaField.minimum)) < 0 || bigDecimal.compareTo(BigDecimal.valueOf(schemaField.maximum)) > 0) {
                        throw new IllegalStateException("Trait decimal parameter out of range: " + string + "." + string4);
                    }
                    linkedHashMap2.put(string4, bigDecimal);
                    continue block7;
                }
                case 2: {
                    if (!(object instanceof Boolean)) {
                        throw PetTraitMechanicRegistry.typeMismatch(string, string4, "boolean");
                    }
                    linkedHashMap3.put(string4, (Boolean)object);
                    continue block7;
                }
                case 3: {
                    if (!(object instanceof String) || ((String)object).isEmpty()) {
                        throw PetTraitMechanicRegistry.typeMismatch(string, string4, "non-empty string");
                    }
                    linkedHashMap4.put(string4, (String)object);
                    continue block7;
                }
                case 4: {
                    if (!(object instanceof List)) {
                        throw PetTraitMechanicRegistry.typeMismatch(string, string4, "string list");
                    }
                    List list = (List)object;
                    if (list.size() < schemaField.minimum || list.size() > schemaField.maximum) {
                        throw new IllegalStateException("Trait list parameter size out of range: " + string + "." + string4);
                    }
                    ArrayList<String> arrayList = new ArrayList<String>();
                    for (Object e : list) {
                        if (!(e instanceof String) || ((String)e).isEmpty()) {
                            throw PetTraitMechanicRegistry.typeMismatch(string, string4, "non-empty string list");
                        }
                        arrayList.add((String)e);
                    }
                    linkedHashMap5.put(string4, arrayList);
                    continue block7;
                }
            }
            throw new IllegalStateException("Unhandled Pet trait schema type.");
        }
        return new PetTraitMechanicParameters(linkedHashMap, linkedHashMap2, linkedHashMap3, linkedHashMap4, linkedHashMap5);
    }

    private static Map<String, SchemaField> parseSchema(String string, String string2) {
        LinkedHashMap<String, SchemaField> linkedHashMap = new LinkedHashMap<String, SchemaField>();
        if ("none".equals(string2)) {
            return linkedHashMap;
        }
        for (String string3 : string2.split(";")) {
            SchemaField schemaField;
            int n = string3.indexOf(58);
            if (n <= 0 || n == string3.length() - 1) {
                throw new IllegalStateException("Invalid trait parameter schema for " + string);
            }
            String string4 = string3.substring(0, n);
            String string5 = string3.substring(n + 1);
            if ("boolean".equals(string5)) {
                schemaField = new SchemaField(SchemaType.BOOLEAN, 0, 0);
            } else if ("string".equals(string5)) {
                schemaField = new SchemaField(SchemaType.STRING, 0, 0);
            } else if (string5.startsWith("int[") && string5.endsWith("]")) {
                var11_11 = PetTraitMechanicRegistry.parseRange(string, string5.substring(4, string5.length() - 1));
                schemaField = new SchemaField(SchemaType.INTEGER, var11_11[0], var11_11[1]);
            } else if (string5.startsWith("decimal[") && string5.endsWith("]")) {
                var11_11 = PetTraitMechanicRegistry.parseRange(string, string5.substring(8, string5.length() - 1));
                schemaField = new SchemaField(SchemaType.DECIMAL, var11_11[0], var11_11[1]);
            } else if (string5.startsWith("string_list[") && string5.endsWith("]")) {
                var11_11 = PetTraitMechanicRegistry.parseRange(string, string5.substring(12, string5.length() - 1));
                schemaField = new SchemaField(SchemaType.STRING_LIST, var11_11[0], var11_11[1]);
            } else {
                throw new IllegalStateException("Unknown trait parameter schema type for " + string + ": " + string5);
            }
            if (linkedHashMap.put(string4, schemaField) == null) continue;
            throw new IllegalStateException("Duplicate trait parameter schema key for " + string + ": " + string4);
        }
        return linkedHashMap;
    }

    private static int[] parseRange(String string, String string2) {
        String[] stringArray = string2.split("\\.\\.", -1);
        if (stringArray.length != 2) {
            throw new IllegalStateException("Invalid trait parameter range for " + string);
        }
        try {
            int n = Integer.parseInt(stringArray[0]);
            int n2 = Integer.parseInt(stringArray[1]);
            if (n > n2) {
                throw new IllegalStateException("Reversed trait parameter range for " + string);
            }
            return new int[]{n, n2};
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalStateException("Invalid trait parameter range for " + string, numberFormatException);
        }
    }

    private static IllegalStateException typeMismatch(String string, String string2, String string3) {
        return new IllegalStateException("Trait parameter type mismatch: " + string + "." + string2 + " expected " + string3);
    }

    private static void requireComplete(PetTraitMechanicSpec[] petTraitMechanicSpecArray, String string) {
        for (int i = 0; i < petTraitMechanicSpecArray.length; ++i) {
            if (petTraitMechanicSpecArray[i] != null) continue;
            throw new IllegalStateException("Missing " + string + " trait mechanics runtime ID " + i);
        }
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static List<List<String>> readCsv() {
        try (InputStream inputStream = PetTraitMechanicRegistry.class.getResourceAsStream(RESOURCE);){
            List<Object> list;
            if (inputStream == null) {
                throw new IllegalStateException("Missing Pet trait mechanics resource: /vqsv/data/unified/pet-trait-mechanics/unified-pet-traits-v2/trait-mechanics.csv");
            }
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));){
                String string;
                List<String> list2 = PetTraitMechanicRegistry.parseCsvLine(bufferedReader.readLine());
                if (!HEADER.equals(list2)) {
                    throw new IllegalStateException("Unexpected Pet trait mechanics CSV header.");
                }
                ArrayList<List<Object>> arrayList = new ArrayList<List<Object>>();
                while ((string = bufferedReader.readLine()) != null) {
                    if (string.isEmpty()) {
                        throw new IllegalStateException("Blank Pet trait mechanics CSV row.");
                    }
                    list = PetTraitMechanicRegistry.parseCsvLine(string);
                    if (list.size() != HEADER.size()) {
                        throw new IllegalStateException("Pet trait mechanics CSV row width mismatch.");
                    }
                    arrayList.add(list);
                }
                list = arrayList;
            }
            return list;
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot read Pet trait mechanics resource.", iOException);
        }
    }

    private static List<String> parseCsvLine(String string) {
        if (string == null) {
            throw new IllegalStateException("Pet trait mechanics CSV is empty.");
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        boolean bl = false;
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '\"') {
                if (bl && i + 1 < string.length() && string.charAt(i + 1) == '\"') {
                    stringBuilder.append('\"');
                    ++i;
                    continue;
                }
                bl = !bl;
                continue;
            }
            if (c == ',' && !bl) {
                arrayList.add(stringBuilder.toString());
                stringBuilder.setLength(0);
                continue;
            }
            stringBuilder.append(c);
        }
        if (bl) {
            throw new IllegalStateException("Unterminated Pet trait mechanics CSV quote.");
        }
        arrayList.add(stringBuilder.toString());
        return arrayList;
    }

    private static String required(List<String> list, int n, String string) {
        String string2 = list.get(n);
        if (string2 == null || string2.isEmpty()) {
            throw new IllegalStateException("Pet trait mechanics row is missing " + string + ".");
        }
        return string2;
    }

    private static int integer(List<String> list, int n, String string) {
        try {
            return Integer.parseInt(PetTraitMechanicRegistry.required(list, n, string));
        }
        catch (NumberFormatException numberFormatException) {
            throw new IllegalStateException("Invalid Pet trait mechanics integer " + string, numberFormatException);
        }
    }

    private static final class JsonCursor {
        private final String source;
        private int index;

        JsonCursor(String string) {
            this.source = string;
        }

        Map<String, Object> parseParameters() {
            this.skipWhitespace();
            if (this.peek('[')) {
                this.expect('[');
                this.skipWhitespace();
                this.expect(']');
                this.finish();
                return Collections.emptyMap();
            }
            this.expect('{');
            LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
            this.skipWhitespace();
            if (this.peek('}')) {
                this.expect('}');
                this.finish();
                return linkedHashMap;
            }
            while (true) {
                String string = this.parseString();
                this.skipWhitespace();
                this.expect(':');
                this.skipWhitespace();
                Object object = this.parseValue();
                if (linkedHashMap.put(string, object) != null) {
                    throw this.error("Duplicate JSON parameter key " + string);
                }
                this.skipWhitespace();
                if (this.peek('}')) {
                    this.expect('}');
                    this.finish();
                    return linkedHashMap;
                }
                this.expect(',');
                this.skipWhitespace();
            }
        }

        private Object parseValue() {
            if (this.peek('\"')) {
                return this.parseString();
            }
            if (this.peek('[')) {
                return this.parseStringList();
            }
            if (this.source.startsWith("true", this.index)) {
                this.index += 4;
                return Boolean.TRUE;
            }
            if (this.source.startsWith("false", this.index)) {
                this.index += 5;
                return Boolean.FALSE;
            }
            int n = this.index++;
            if (this.peek('-')) {
                // empty if block
            }
            while (this.index < this.source.length() && Character.isDigit(this.source.charAt(this.index))) {
                ++this.index;
            }
            boolean bl = false;
            if (this.index < this.source.length() && this.source.charAt(this.index) == '.') {
                bl = true;
                ++this.index;
                int n2 = this.index;
                while (this.index < this.source.length() && Character.isDigit(this.source.charAt(this.index))) {
                    ++this.index;
                }
                if (n2 == this.index) {
                    throw this.error("Invalid JSON decimal parameter");
                }
            }
            if (n == this.index || this.source.charAt(n) == '-' && n + 1 == this.index) {
                throw this.error("Unsupported JSON parameter value");
            }
            try {
                String string = this.source.substring(n, this.index);
                return bl ? new BigDecimal(string) : Integer.valueOf(Integer.parseInt(string));
            }
            catch (NumberFormatException numberFormatException) {
                throw this.error("Invalid JSON integer parameter");
            }
        }

        private List<String> parseStringList() {
            this.expect('[');
            ArrayList<String> arrayList = new ArrayList<String>();
            this.skipWhitespace();
            if (this.peek(']')) {
                this.expect(']');
                return arrayList;
            }
            while (true) {
                arrayList.add(this.parseString());
                this.skipWhitespace();
                if (this.peek(']')) {
                    this.expect(']');
                    return arrayList;
                }
                this.expect(',');
                this.skipWhitespace();
            }
        }

        private String parseString() {
            this.expect('\"');
            StringBuilder stringBuilder = new StringBuilder();
            while (this.index < this.source.length()) {
                char c;
                if ((c = this.source.charAt(this.index++)) == '\"') {
                    return stringBuilder.toString();
                }
                if (c == '\\') {
                    if (this.index >= this.source.length()) {
                        throw this.error("Unterminated JSON escape");
                    }
                    char c2 = this.source.charAt(this.index++);
                    switch (c2) {
                        case '\"': 
                        case '/': 
                        case '\\': {
                            stringBuilder.append(c2);
                            break;
                        }
                        case 'b': {
                            stringBuilder.append('\b');
                            break;
                        }
                        case 'f': {
                            stringBuilder.append('\f');
                            break;
                        }
                        case 'n': {
                            stringBuilder.append('\n');
                            break;
                        }
                        case 'r': {
                            stringBuilder.append('\r');
                            break;
                        }
                        case 't': {
                            stringBuilder.append('\t');
                            break;
                        }
                        default: {
                            throw this.error("Unsupported JSON escape");
                        }
                    }
                    continue;
                }
                stringBuilder.append(c);
            }
            throw this.error("Unterminated JSON string");
        }

        private void finish() {
            this.skipWhitespace();
            if (this.index != this.source.length()) {
                throw this.error("Trailing JSON parameter content");
            }
        }

        private void skipWhitespace() {
            while (this.index < this.source.length() && Character.isWhitespace(this.source.charAt(this.index))) {
                ++this.index;
            }
        }

        private boolean peek(char c) {
            return this.index < this.source.length() && this.source.charAt(this.index) == c;
        }

        private void expect(char c) {
            if (!this.peek(c)) {
                throw this.error("Expected '" + c + "'");
            }
            ++this.index;
        }

        private IllegalStateException error(String string) {
            return new IllegalStateException(string + " at character " + this.index + " in trait parameters JSON.");
        }
    }

    private static final class SchemaField {
        final SchemaType type;
        final int minimum;
        final int maximum;

        SchemaField(SchemaType schemaType, int n, int n2) {
            this.type = schemaType;
            this.minimum = n;
            this.maximum = n2;
        }
    }

    private static enum SchemaType {
        INTEGER,
        DECIMAL,
        BOOLEAN,
        STRING,
        STRING_LIST;

    }
}

