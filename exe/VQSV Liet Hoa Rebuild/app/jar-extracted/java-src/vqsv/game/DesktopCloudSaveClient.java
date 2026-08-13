/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DesktopCloudSaveClient {
    private static final Pattern JSON_STRING = Pattern.compile("\\\"%s\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"])*)\\\"");
    private static final String DEFAULT_API = "https://hoisinhvqsv.pages.dev/api";
    private final URI api;
    private String cookie = "";
    private User user;

    DesktopCloudSaveClient(String string) {
        Object object;
        Object object2 = object = string == null || string.isBlank() ? DEFAULT_API : string.trim();
        while (((String)object).endsWith("/")) {
            object = ((String)object).substring(0, ((String)object).length() - 1);
        }
        object = (String)object + "/";
        this.api = URI.create((String)object);
    }

    User login(String string, String string2) throws IOException {
        return this.authenticate("auth/login", string, string2);
    }

    User register(String string, String string2) throws IOException {
        return this.authenticate("auth/register", string, string2);
    }

    private User authenticate(String string, String string2, String string3) throws IOException {
        String string4 = "{\"email\":\"" + DesktopCloudSaveClient.jsonEscape(string2) + "\",\"password\":\"" + DesktopCloudSaveClient.jsonEscape(string3) + "\"}";
        Response response = this.request("POST", string, string4.getBytes(StandardCharsets.UTF_8), "application/json; charset=utf-8");
        String string5 = DesktopCloudSaveClient.jsonString(response.text(), "id");
        String string6 = DesktopCloudSaveClient.jsonString(response.text(), "email");
        if (string5 == null || string6 == null) {
            throw new IOException(DesktopCloudSaveClient.errorMessage(response.text(), response.status));
        }
        this.user = new User(string5, string6);
        return this.user;
    }

    List<SaveEntry> listSaves() throws IOException {
        Response response = this.request("GET", "saves", null, null);
        String string = response.text();
        if (response.status / 100 != 2) {
            throw new IOException(DesktopCloudSaveClient.errorMessage(string, response.status));
        }
        ArrayList<SaveEntry> arrayList = new ArrayList<SaveEntry>();
        Matcher matcher = Pattern.compile("\\{([^{}]*)\\}").matcher(string);
        while (matcher.find()) {
            String string2 = matcher.group(1);
            String string3 = DesktopCloudSaveClient.jsonString(string2, "id");
            String string4 = DesktopCloudSaveClient.jsonString(string2, "name");
            if (string3 == null || string4 == null) continue;
            String string5 = DesktopCloudSaveClient.jsonString(string2, "fileName");
            String string6 = DesktopCloudSaveClient.jsonString(string2, "updatedAt");
            long l = 0L;
            try {
                l = string6 == null ? 0L : Long.parseLong(string6);
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
            arrayList.add(new SaveEntry(string3, string4, string5 == null ? "vqsv-save.bin" : string5, l));
        }
        return arrayList;
    }

    byte[] download(SaveEntry saveEntry) throws IOException {
        Response response = this.request("GET", "saves/" + DesktopCloudSaveClient.encode(saveEntry.id), null, null);
        if (response.status / 100 != 2) {
            throw new IOException(DesktopCloudSaveClient.errorMessage(response.text(), response.status));
        }
        return response.bytes;
    }

    void update(SaveEntry saveEntry, Path path, String string) throws IOException {
        Response response = this.upload("PUT", "saves/" + DesktopCloudSaveClient.encode(saveEntry.id), path, saveEntry.name, string);
        if (response.status / 100 != 2) {
            throw new IOException(DesktopCloudSaveClient.errorMessage(response.text(), response.status));
        }
    }

    SaveEntry uploadNew(Path path, String string, String string2) throws IOException {
        Response response = this.upload("POST", "saves", path, string, string2);
        String string3 = DesktopCloudSaveClient.jsonString(response.text(), "id");
        if (string3 == null) {
            throw new IOException(DesktopCloudSaveClient.errorMessage(response.text(), response.status));
        }
        return new SaveEntry(string3, string, path.getFileName().toString(), System.currentTimeMillis());
    }

    private Response upload(String string, String string2, Path path, String string3, String string4) throws IOException {
        byte[] byArray = Files.readAllBytes(path);
        String string5 = "----VQSVDesktop" + Long.toHexString(System.nanoTime());
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(byArray.length + 512);
        DesktopCloudSaveClient.multipartField(byteArrayOutputStream, string5, "name", string3);
        DesktopCloudSaveClient.multipartField(byteArrayOutputStream, string5, "gameVersion", string4);
        byteArrayOutputStream.write(("--" + string5 + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"" + String.valueOf(path.getFileName()) + "\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        byteArrayOutputStream.write(byArray);
        byteArrayOutputStream.write(("\r\n--" + string5 + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return this.request(string, string2, byteArrayOutputStream.toByteArray(), "multipart/form-data; boundary=" + string5);
    }

    private static void multipartField(ByteArrayOutputStream byteArrayOutputStream, String string, String string2, String string3) throws IOException {
        byteArrayOutputStream.write(("--" + string + "\r\nContent-Disposition: form-data; name=\"" + string2 + "\"\r\n\r\n" + (string3 == null ? "" : string3) + "\r\n").getBytes(StandardCharsets.UTF_8));
    }

    private Response request(String string, String string2, byte[] byArray, String string3) throws IOException {
        int n;
        String string4;
        URL uRL = this.api.resolve(string2).toURL();
        HttpURLConnection httpURLConnection = (HttpURLConnection)uRL.openConnection();
        httpURLConnection.setRequestMethod(string);
        httpURLConnection.setConnectTimeout(10000);
        httpURLConnection.setReadTimeout(20000);
        httpURLConnection.setUseCaches(false);
        httpURLConnection.setRequestProperty("Accept", "application/json, application/octet-stream");
        if (!this.cookie.isEmpty()) {
            httpURLConnection.setRequestProperty("Cookie", this.cookie);
        }
        if (byArray != null) {
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setRequestProperty("Content-Type", string3);
            httpURLConnection.setFixedLengthStreamingMode(byArray.length);
            httpURLConnection.getOutputStream().write(byArray);
        }
        if ((string4 = httpURLConnection.getHeaderField("Set-Cookie")) != null && !string4.isBlank()) {
            this.cookie = string4.split(";", 2)[0];
        }
        InputStream inputStream = (n = httpURLConnection.getResponseCode()) >= 400 ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream();
        byte[] byArray2 = inputStream == null ? new byte[]{} : DesktopCloudSaveClient.readAll(inputStream);
        httpURLConnection.disconnect();
        return new Response(n, byArray2);
    }

    private static byte[] readAll(InputStream inputStream) throws IOException {
        try (InputStream inputStream2 = inputStream;){
            byte[] byArray;
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();){
                int n;
                byte[] byArray2 = new byte[8192];
                while ((n = inputStream2.read(byArray2)) >= 0) {
                    byteArrayOutputStream.write(byArray2, 0, n);
                }
                byArray = byteArrayOutputStream.toByteArray();
            }
            return byArray;
        }
    }

    private static String jsonString(String string, String string2) {
        Matcher matcher = Pattern.compile(String.format(JSON_STRING.pattern(), Pattern.quote(string2))).matcher(string == null ? "" : string);
        return matcher.find() ? DesktopCloudSaveClient.jsonUnescape(matcher.group(1)) : null;
    }

    private static String errorMessage(String string, int n) {
        String string2 = DesktopCloudSaveClient.jsonString(string, "error");
        return string2 == null || string2.isBlank() ? "Cloud request failed (HTTP " + n + ")" : string2;
    }

    private static String jsonEscape(String string) {
        return string == null ? "" : string.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private static String jsonUnescape(String string) {
        return string.replace("\\\"", "\"").replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r");
    }

    private static String encode(String string) {
        return URLEncoder.encode((String)string, (Charset)StandardCharsets.UTF_8).replace("+", "%20");
    }

    static final class User {
        final String id;
        final String email;

        User(String string, String string2) {
            this.id = string;
            this.email = string2;
        }
    }

    private static final class Response {
        final int status;
        final byte[] bytes;

        Response(int n, byte[] byArray) {
            this.status = n;
            this.bytes = byArray;
        }

        String text() {
            return new String(this.bytes, StandardCharsets.UTF_8);
        }
    }

    static final class SaveEntry {
        final String id;
        final String name;
        final String fileName;
        final long updatedAt;

        SaveEntry(String string, String string2, String string3, long l) {
            this.id = string;
            this.name = string2;
            this.fileName = string3;
            this.updatedAt = l;
        }

        public String toString() {
            return this.name + " (" + this.fileName + ")";
        }
    }
}

