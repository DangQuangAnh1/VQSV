/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import vqsv.core.GameConfig;
import vqsv.resource.ResourceKind;

public final class AssetPaths {
    private final Path modulesRoot;

    private AssetPaths(Path path) {
        this.modulesRoot = path;
    }

    public static AssetPaths fromWorkingTree(GameConfig gameConfig) {
        return new AssetPaths(gameConfig.modulesRoot());
    }

    public Path modulesRoot() {
        return this.modulesRoot;
    }

    public Path moduleRoot(ResourceKind resourceKind) {
        return this.modulesRoot.resolve(resourceKind.folderName()).normalize();
    }

    public Path original(ResourceKind resourceKind, String string) {
        return this.moduleRoot(resourceKind).resolve("original").resolve(string).normalize();
    }

    public Path decoded(ResourceKind resourceKind, String string) {
        return this.moduleRoot(resourceKind).resolve("decoded").resolve(string).normalize();
    }

    public Path manifest(ResourceKind resourceKind) {
        return this.moduleRoot(resourceKind).resolve("manifest.csv").normalize();
    }

    public Path imgOriginal(int n) {
        return this.original(ResourceKind.IMG, "img_" + n + ".mid");
    }

    public Path imgOriginalDir() {
        return this.moduleRoot(ResourceKind.IMG).resolve("original").normalize();
    }

    public Path imgDecodedPng(int n) {
        return this.decoded(ResourceKind.IMG, "data__img__img_" + n + ".mid.png");
    }

    public Path imgDecodedDir() {
        return this.moduleRoot(ResourceKind.IMG).resolve("decoded").normalize();
    }

    public Path logoDecodedPng(String string) {
        return this.modulesRoot.resolve("logo").resolve("decoded").resolve("data__logo__" + string + ".png").normalize();
    }

    public Path logoOriginalPng(String string) {
        return this.modulesRoot.resolve("logo").resolve("original").resolve(string + ".png").normalize();
    }

    public Path logoCustomPng(String string) {
        return this.modulesRoot.resolve("logo").resolve("custom").resolve(string + ".png").normalize();
    }

    public Path texDecodedPng(String string) {
        return this.modulesRoot.resolve("tex").resolve("decoded").resolve("data__tex__" + string + ".png").normalize();
    }

    public Path texOriginalMid(String string) {
        return this.modulesRoot.resolve("tex").resolve("original").resolve(string + ".mid").normalize();
    }

    public Path sprOriginal(int n) {
        return this.original(ResourceKind.SPR, "spr_" + n + "_all(r)");
    }

    public Path sprDecodedJson(int n) {
        return this.decoded(ResourceKind.SPR, "data__spr__spr_" + n + "_all(r).json");
    }

    public Path mapOriginal(int n) {
        return this.original(ResourceKind.MAP, "map_" + n + ".mid");
    }

    public Path mapDecodedJson(int n) {
        return this.decoded(ResourceKind.MAP, "data__map__map_" + n + ".mid.json");
    }

    public Path modOriginal(int n) {
        return this.original(ResourceKind.MOD, "mod_" + n + ".mid");
    }

    public Path modInfoOriginal() {
        return this.original(ResourceKind.MOD, "modInfo.mid");
    }

    public Path modDecodedJson(int n) {
        return this.decoded(ResourceKind.MOD, "data__mod__mod_" + n + ".mid.json");
    }

    public Path modInfoDecodedJson() {
        return this.decoded(ResourceKind.MOD, "data__mod__modInfo.mid.json");
    }

    public Path scriptOriginal(String string) {
        return this.original(ResourceKind.SCRIPT, string);
    }

    public Path spriteTableOriginal() {
        return this.scriptOriginal("sprite.mid");
    }

    public Path fontBin() {
        return this.modulesRoot.resolve("root_misc").resolve("original").resolve("font.bin").normalize();
    }

    public Path uiOriginal(String string) {
        return this.original(ResourceKind.UI, string);
    }

    public Path ui(String string) {
        return this.uiOriginal(string);
    }

    public Path soundOriginal(String string) {
        return this.original(ResourceKind.SOUND, string);
    }

    public Path eventDecoded(String string) {
        return this.modulesRoot.resolve("event").resolve("decoded").resolve(string);
    }

    public Path eventOriginalMid(int n) {
        return this.original(ResourceKind.EVENT, "scene_" + n + ".mid");
    }

    public Path eventOriginalMib(int n) {
        return this.original(ResourceKind.EVENT, "scene_" + n + ".mib");
    }

    public Path eventDecodedMidJson(int n) {
        return this.decoded(ResourceKind.EVENT, "data__event__scene_" + n + ".mid.json");
    }

    public Path eventDecodedMibJson(int n) {
        return this.decoded(ResourceKind.EVENT, "data__event__scene_" + n + ".mib.json");
    }

    public Path sourceCfr(String string) {
        return this.modulesRoot.resolve("source_code").resolve("decoded").resolve("decompiled_source_cfr").resolve(string);
    }

    public boolean modulesRootExists() {
        return Files.isDirectory(this.modulesRoot, new LinkOption[0]);
    }

    public boolean hasUi(String string) {
        return Files.isRegularFile(this.ui(string), new LinkOption[0]);
    }
}

