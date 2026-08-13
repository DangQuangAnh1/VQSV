/*
 * Decompiled with CFR 0.152.
 */
package vqsv.pet.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class CanonicalCsvResource {
    private CanonicalCsvResource() {
    }

    /*
     * Enabled aggressive exception aggregation
     */
    static List<List<String>> read(String string, String ... stringArray) {
        try (InputStream inputStream = CanonicalCsvResource.class.getResourceAsStream(string);){
            List<Object> list;
            if (inputStream == null) {
                throw new IllegalStateException("Missing generated Pet data resource: " + string);
            }
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));){
                String string2;
                String string3 = bufferedReader.readLine();
                List<String> list2 = CanonicalCsvResource.parseLine(string3);
                if (!list2.equals(Arrays.asList(stringArray))) {
                    throw new IllegalStateException("Generated Pet data resource has an unexpected header: " + string);
                }
                ArrayList<List<Object>> arrayList = new ArrayList<List<Object>>();
                while ((string2 = bufferedReader.readLine()) != null) {
                    if (string2.isEmpty()) {
                        throw new IllegalStateException("Generated Pet data resource contains a blank row: " + string);
                    }
                    list = CanonicalCsvResource.parseLine(string2);
                    if (list.size() != stringArray.length) {
                        throw new IllegalStateException("Generated Pet data row width mismatch in " + string);
                    }
                    arrayList.add(Collections.unmodifiableList(list));
                }
                list = Collections.unmodifiableList(arrayList);
            }
            return list;
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot read generated Pet data resource: " + string, iOException);
        }
    }

    private static List<String> parseLine(String string) {
        if (string == null) {
            throw new IllegalStateException("Generated Pet data CSV is empty.");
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
            throw new IllegalStateException("Generated Pet data CSV has an unterminated quote.");
        }
        arrayList.add(stringBuilder.toString());
        return arrayList;
    }
}

