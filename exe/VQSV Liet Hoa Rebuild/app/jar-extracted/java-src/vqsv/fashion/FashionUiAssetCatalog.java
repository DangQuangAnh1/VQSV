/*
 * Decompiled with CFR 0.152.
 */
package vqsv.fashion;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.imageio.ImageIO;

public final class FashionUiAssetCatalog {
    public static final String PROFILE_VERSION = "fashion-ui-v1";
    public static final String RESOURCE_ROOT = "/vqsv/data/unified/fashion/fashion-ui-v1/";
    public static final String ICON_BLIND_BAG_KEY = "FASH-UI-ICON-BLIND-BAG";
    public static final String ICON_FASHION_KEY = "FASH-UI-ICON-FASHION";
    public static final String BLIND_BAG_OPEN_KEY = "FASH-UI-ANIM-BLIND-BAG-OPEN";
    private static final int ASSET_COUNT = 3;
    private static final FashionUiAssetCatalog INSTANCE = FashionUiAssetCatalog.load();
    private final Map<String, Asset> assets;
    private final Map<String, BufferedImage> images;

    private FashionUiAssetCatalog(Map<String, Asset> map, Map<String, BufferedImage> map2) {
        this.assets = Collections.unmodifiableMap(new LinkedHashMap<String, Asset>(map));
        this.images = Collections.unmodifiableMap(new LinkedHashMap<String, BufferedImage>(map2));
    }

    public static FashionUiAssetCatalog instance() {
        return INSTANCE;
    }

    public Asset asset(String string) {
        return string == null ? null : this.assets.get(string);
    }

    public List<Asset> assets() {
        return Collections.unmodifiableList(new ArrayList<Asset>(this.assets.values()));
    }

    public BufferedImage image(String string) {
        return string == null ? null : this.images.get(string);
    }

    public BufferedImage frame(String string, int n) {
        Asset asset = this.asset(string);
        BufferedImage bufferedImage = this.image(string);
        if (asset == null || bufferedImage == null || n < 0 || n >= asset.frameCount) {
            return null;
        }
        int n2 = n % asset.columns * asset.frameWidth;
        int n3 = n / asset.columns * asset.frameHeight;
        return bufferedImage.getSubimage(n2, n3, asset.frameWidth, asset.frameHeight);
    }

    private static FashionUiAssetCatalog load() {
        Properties properties = FashionUiAssetCatalog.properties("manifest.properties");
        FashionUiAssetCatalog.require(properties, "schema_version", "1.0.0");
        FashionUiAssetCatalog.require(properties, "profile_version", PROFILE_VERSION);
        FashionUiAssetCatalog.require(properties, "provenance", "generated_unified_design");
        FashionUiAssetCatalog.require(properties, "asset_count", String.valueOf(3));
        FashionUiAssetCatalog.require(properties, "asset_manifest", "asset-manifest.tsv");
        byte[] byArray = FashionUiAssetCatalog.resourceBytes("asset-manifest.tsv");
        FashionUiAssetCatalog.require(properties, "asset_manifest_sha256", FashionUiAssetCatalog.sha256(byArray));
        Map<String, Asset> map = FashionUiAssetCatalog.parseAssets(byArray);
        LinkedHashMap<String, BufferedImage> linkedHashMap = new LinkedHashMap<String, BufferedImage>();
        MessageDigest messageDigest = FashionUiAssetCatalog.sha256Digest();
        messageDigest.update(byArray);
        for (Asset asset : map.values()) {
            BufferedImage bufferedImage;
            byte[] byArray2 = FashionUiAssetCatalog.resourceBytes(asset.resourcePath);
            if (!asset.sha256.equals(FashionUiAssetCatalog.sha256(byArray2))) {
                throw new IllegalStateException("Fashion UI checksum mismatch for " + asset.stableKey);
            }
            try {
                bufferedImage = ImageIO.read(new ByteArrayInputStream(byArray2));
            }
            catch (IOException iOException) {
                throw new IllegalStateException("Cannot decode fashion UI asset " + asset.stableKey, iOException);
            }
            FashionUiAssetCatalog.validateImage(asset, bufferedImage);
            linkedHashMap.put(asset.stableKey, bufferedImage);
            messageDigest.update(byArray2);
        }
        FashionUiAssetCatalog.require(properties, "bundle_sha256", FashionUiAssetCatalog.hex(messageDigest.digest()));
        if (!(map.size() == 3 && map.containsKey(ICON_BLIND_BAG_KEY) && map.containsKey(ICON_FASHION_KEY) && map.containsKey(BLIND_BAG_OPEN_KEY))) {
            throw new IllegalStateException("Fashion UI asset identity contract mismatch.");
        }
        return new FashionUiAssetCatalog(map, linkedHashMap);
    }

    private static Map<String, Asset> parseAssets(byte[] byArray) {
        LinkedHashMap<String, Asset> linkedHashMap = new LinkedHashMap<String, Asset>();
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader((InputStream)new ByteArrayInputStream(byArray), StandardCharsets.UTF_8));){
            String string;
            Header header = Header.read(bufferedReader);
            while ((string = bufferedReader.readLine()) != null) {
                if (string.isEmpty()) continue;
                Asset asset = new Asset(string.split("\\t", -1), header);
                FashionUiAssetCatalog.validate(asset);
                if (linkedHashMap.put(asset.stableKey, asset) == null) continue;
                throw new IllegalStateException("Duplicate fashion UI key " + asset.stableKey);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Cannot parse fashion UI assets", iOException);
        }
        return linkedHashMap;
    }

    private static void validate(Asset asset) {
        if (!(asset.stableKey.startsWith("FASH-UI-") && asset.resourcePath.startsWith("assets/") && asset.width > 0 && asset.height > 0 && asset.frameWidth > 0 && asset.frameHeight > 0 && asset.frameCount > 0 && asset.columns > 0 && asset.rows > 0 && asset.width == asset.frameWidth * asset.columns && asset.height == asset.frameHeight * asset.rows && asset.frameCount <= asset.columns * asset.rows && "generated_unified_design".equals(asset.provenance) && asset.sha256.length() == 64)) {
            throw new IllegalStateException("Invalid fashion UI asset " + asset.stableKey);
        }
    }

    private static void validateImage(Asset asset, BufferedImage bufferedImage) {
        if (bufferedImage == null || bufferedImage.getWidth() != asset.width || bufferedImage.getHeight() != asset.height || !bufferedImage.getColorModel().hasAlpha()) {
            throw new IllegalStateException("Fashion UI image contract mismatch for " + asset.stableKey);
        }
    }

    private static Properties properties(String string) {
        Properties properties;
        block8: {
            Properties properties2 = new Properties();
            InputStream inputStream = FashionUiAssetCatalog.resource(string);
            try {
                properties2.load(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                properties = properties2;
                if (inputStream == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    throw new IllegalStateException("Cannot load fashion UI manifest", iOException);
                }
            }
            inputStream.close();
        }
        return properties;
    }

    private static byte[] resourceBytes(String string) {
        byte[] byArray;
        block8: {
            InputStream inputStream = FashionUiAssetCatalog.resource(string);
            try {
                byArray = inputStream.readAllBytes();
                if (inputStream == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    throw new IllegalStateException("Cannot read fashion UI resource " + string, iOException);
                }
            }
            inputStream.close();
        }
        return byArray;
    }

    private static InputStream resource(String string) {
        InputStream inputStream = FashionUiAssetCatalog.class.getResourceAsStream(RESOURCE_ROOT + string);
        if (inputStream == null) {
            throw new IllegalStateException("Missing fashion UI resource " + string);
        }
        return inputStream;
    }

    private static String sha256(byte[] byArray) {
        MessageDigest messageDigest = FashionUiAssetCatalog.sha256Digest();
        return FashionUiAssetCatalog.hex(messageDigest.digest(byArray));
    }

    private static MessageDigest sha256Digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("SHA-256 is unavailable", noSuchAlgorithmException);
        }
    }

    private static String hex(byte[] byArray) {
        StringBuilder stringBuilder = new StringBuilder(byArray.length * 2);
        for (byte by : byArray) {
            stringBuilder.append(String.format("%02x", by & 0xFF));
        }
        return stringBuilder.toString();
    }

    private static void require(Properties properties, String string, String string2) {
        if (!string2.equals(properties.getProperty(string))) {
            throw new IllegalStateException("Fashion UI manifest mismatch for " + string);
        }
    }

    public static final class Asset {
        public final String stableKey;
        public final String assetType;
        public final String resourcePath;
        public final int width;
        public final int height;
        public final int frameWidth;
        public final int frameHeight;
        public final int frameCount;
        public final int columns;
        public final int rows;
        public final String provenance;
        public final String sourceNote;
        public final String sha256;

        private Asset(String[] stringArray, Header header) {
            this.stableKey = header.text(stringArray, "stable_key");
            this.assetType = header.text(stringArray, "asset_type");
            this.resourcePath = header.text(stringArray, "resource_path");
            this.width = header.integer(stringArray, "width");
            this.height = header.integer(stringArray, "height");
            this.frameWidth = header.integer(stringArray, "frame_width");
            this.frameHeight = header.integer(stringArray, "frame_height");
            this.frameCount = header.integer(stringArray, "frame_count");
            this.columns = header.integer(stringArray, "columns");
            this.rows = header.integer(stringArray, "rows");
            this.provenance = header.text(stringArray, "provenance");
            this.sourceNote = header.text(stringArray, "source_note");
            this.sha256 = header.text(stringArray, "sha256");
        }
    }

    private static final class Header {
        private final Map<String, Integer> indexes = new LinkedHashMap<String, Integer>();

        private Header() {
        }

        private static Header read(BufferedReader bufferedReader) throws IOException {
            String string = bufferedReader.readLine();
            if (string == null) {
                throw new IllegalStateException("Empty fashion UI asset manifest");
            }
            Header header = new Header();
            String[] stringArray = string.split("\\t", -1);
            for (int i = 0; i < stringArray.length; ++i) {
                header.indexes.put(stringArray[i], i);
            }
            return header;
        }

        private String text(String[] stringArray, String string) {
            Integer n = this.indexes.get(string);
            if (n == null || n >= stringArray.length) {
                throw new IllegalStateException("Missing fashion UI column " + string);
            }
            return stringArray[n];
        }

        private int integer(String[] stringArray, String string) {
            return Integer.parseInt(this.text(stringArray, string));
        }
    }
}

