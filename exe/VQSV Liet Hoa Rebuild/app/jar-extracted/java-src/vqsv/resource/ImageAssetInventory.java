/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import vqsv.resource.AssetPaths;
import vqsv.resource.ImageAssetReport;
import vqsv.resource.ResourceException;

public final class ImageAssetInventory {
    private static final Pattern ORIGINAL_PATTERN = Pattern.compile("img_(\\d+)\\.mid");
    private static final Pattern DECODED_PATTERN = Pattern.compile("data__img__img_(\\d+)\\.mid\\.png");
    private final AssetPaths paths;

    public ImageAssetInventory(AssetPaths assetPaths) {
        this.paths = assetPaths;
    }

    public ImageAssetReport scan() {
        List<Integer> list = ImageAssetInventory.scanIds(this.paths.imgOriginalDir(), ORIGINAL_PATTERN);
        List<Integer> list2 = ImageAssetInventory.scanIds(this.paths.imgDecodedDir(), DECODED_PATTERN);
        return new ImageAssetReport(list, list2);
    }

    private static List<Integer> scanIds(Path path2, Pattern pattern) {
        if (!Files.isDirectory(path2, new LinkOption[0])) {
            return List.of();
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        try (Stream<Path> stream = Files.list(path2);){
            stream.filter(path -> Files.isRegularFile(path, new LinkOption[0])).map(path -> path.getFileName().toString()).forEach(string -> {
                Matcher matcher = pattern.matcher((CharSequence)string);
                if (matcher.matches()) {
                    arrayList.add(Integer.parseInt(matcher.group(1)));
                }
            });
        }
        catch (IOException iOException) {
            throw new ResourceException("Cannot scan image directory: " + String.valueOf(path2), iOException);
        }
        return arrayList;
    }
}

