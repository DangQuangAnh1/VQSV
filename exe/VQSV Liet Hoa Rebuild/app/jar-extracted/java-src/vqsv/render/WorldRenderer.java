/*
 * Decompiled with CFR 0.152.
 */
package vqsv.render;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import vqsv.render.MapRenderer;
import vqsv.render.WorldRenderable;

public final class WorldRenderer {
    private final MapRenderer mapRenderer;
    private final List<WorldRenderable> groundActors = new ArrayList<WorldRenderable>();
    private final List<WorldRenderable> sortedActors = new ArrayList<WorldRenderable>();
    private final List<WorldRenderable> highActors = new ArrayList<WorldRenderable>();

    public WorldRenderer(MapRenderer mapRenderer) {
        this.mapRenderer = mapRenderer;
    }

    public MapRenderer mapRenderer() {
        return this.mapRenderer;
    }

    public void add(WorldRenderable worldRenderable) {
        switch (worldRenderable.group()) {
            case 0: {
                this.groundActors.add(worldRenderable);
                break;
            }
            case 1: {
                this.sortedActors.add(worldRenderable);
                break;
            }
            case 2: {
                this.highActors.add(worldRenderable);
                break;
            }
            default: {
                throw new IllegalArgumentException("Unsupported world render group: " + worldRenderable.group());
            }
        }
    }

    public void tick() {
        this.tickGroup(this.groundActors);
        this.sortedActors.sort(Comparator.comparingInt(WorldRenderable::worldY));
        this.tickGroup(this.sortedActors);
        this.tickGroup(this.highActors);
    }

    public void render(Graphics2D graphics2D) {
        this.renderMapLayer(graphics2D, 1);
        this.renderMapLayer(graphics2D, 2);
        this.renderGroup(graphics2D, this.highActors);
        this.renderGroup(graphics2D, this.sortedActors);
        this.renderMapLayer(graphics2D, 3);
        this.renderGroup(graphics2D, this.groundActors);
    }

    public List<String> renderOrderLabels() {
        ArrayList<String> arrayList = new ArrayList<String>();
        this.appendMapLayerLabel(arrayList, 1);
        this.appendMapLayerLabel(arrayList, 2);
        this.appendActorLabels(arrayList, "group2", this.highActors);
        this.appendActorLabels(arrayList, "group1", this.sortedActors);
        this.appendMapLayerLabel(arrayList, 3);
        this.appendActorLabels(arrayList, "group0", this.groundActors);
        return arrayList;
    }

    private void renderMapLayer(Graphics2D graphics2D, int n) {
        if (this.mapRenderer.hasLayer(n)) {
            this.mapRenderer.renderLayer(graphics2D, n);
        }
    }

    private void appendMapLayerLabel(List<String> list, int n) {
        if (this.mapRenderer.hasLayer(n)) {
            list.add("map:" + n);
        }
    }

    private void appendActorLabels(List<String> list, String string, List<WorldRenderable> list2) {
        for (WorldRenderable worldRenderable : list2) {
            if (!worldRenderable.visible()) continue;
            list.add(string + ":" + String.valueOf(worldRenderable));
        }
    }

    private void tickGroup(List<WorldRenderable> list) {
        for (WorldRenderable worldRenderable : list) {
            worldRenderable.tick();
        }
    }

    private void renderGroup(Graphics2D graphics2D, List<WorldRenderable> list) {
        for (WorldRenderable worldRenderable : list) {
            if (!worldRenderable.visible()) continue;
            worldRenderable.render(graphics2D, this.mapRenderer.cameraX(), this.mapRenderer.cameraY());
        }
    }
}

