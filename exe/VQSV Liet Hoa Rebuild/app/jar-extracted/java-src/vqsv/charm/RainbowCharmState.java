/*
 * Decompiled with CFR 0.152.
 */
package vqsv.charm;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import vqsv.charm.RainbowCharmCatalog;

public final class RainbowCharmState {
    private final Map<Integer, Integer> tiers = new TreeMap<Integer, Integer>();
    private int survivalId = -1;
    private int tacticalId = -1;
    private int explorationId = -1;
    private boolean starterClaimed;

    public Map<Integer, Integer> tiers() {
        return Collections.unmodifiableMap(new LinkedHashMap<Integer, Integer>(this.tiers));
    }

    public boolean owns(int n) {
        return this.tiers.containsKey(n);
    }

    public int tier(int n) {
        return this.tiers.getOrDefault(n, 0);
    }

    public int activeId(RainbowCharmCatalog.Slot slot) {
        switch (slot) {
            case SURVIVAL: {
                return this.survivalId;
            }
            case TACTICAL: {
                return this.tacticalId;
            }
            case EXPLORATION: {
                return this.explorationId;
            }
        }
        throw new IllegalArgumentException("Unknown charm slot " + String.valueOf((Object)slot));
    }

    public boolean starterClaimed() {
        return this.starterClaimed;
    }

    public int activeValue(RainbowCharmCatalog.Mechanic mechanic) {
        for (RainbowCharmCatalog.Slot slot : RainbowCharmCatalog.Slot.values()) {
            int n = this.activeId(slot);
            RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(n);
            if (definition == null || definition.mechanic != mechanic || !this.owns(n)) continue;
            return definition.valueAtTier(this.tier(n));
        }
        return 0;
    }

    public void claimStarter() {
        this.starterClaimed = true;
    }

    public boolean removeLegacyAutoStarter(int n) {
        if (!this.starterClaimed || this.tier(n) != 1) {
            return false;
        }
        this.tiers.remove(n);
        if (this.survivalId == n) {
            this.survivalId = -1;
        }
        if (this.tacticalId == n) {
            this.tacticalId = -1;
        }
        if (this.explorationId == n) {
            this.explorationId = -1;
        }
        this.starterClaimed = false;
        return true;
    }

    public void grant(int n) {
        RainbowCharmCatalog.instance().require(n);
        this.tiers.putIfAbsent(n, 1);
    }

    public void setTier(int n, int n2) {
        RainbowCharmCatalog.instance().require(n);
        if (n2 < 1 || n2 > 5) {
            throw new IllegalArgumentException("Charm tier must be I-V.");
        }
        this.tiers.put(n, n2);
    }

    public void equip(int n) {
        RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().require(n);
        if (!this.owns(n)) {
            throw new IllegalStateException("Cannot equip an unowned charm.");
        }
        this.setActive(definition.slot, n);
    }

    public void clear(RainbowCharmCatalog.Slot slot) {
        this.setActive(slot, -1);
    }

    public void restore(Map<Integer, Integer> map, int n, int n2, int n3, boolean bl) {
        this.tiers.clear();
        if (map != null) {
            for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                if (RainbowCharmCatalog.instance().byRuntimeId(entry.getKey()) == null || entry.getValue() == null || entry.getValue() < 1 || entry.getValue() > 5) continue;
                this.tiers.put(entry.getKey(), entry.getValue());
            }
        }
        this.starterClaimed = bl;
        this.survivalId = this.validActive(n, RainbowCharmCatalog.Slot.SURVIVAL);
        this.tacticalId = this.validActive(n2, RainbowCharmCatalog.Slot.TACTICAL);
        this.explorationId = this.validActive(n3, RainbowCharmCatalog.Slot.EXPLORATION);
    }

    private int validActive(int n, RainbowCharmCatalog.Slot slot) {
        RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().byRuntimeId(n);
        return definition != null && definition.slot == slot && this.owns(n) ? n : -1;
    }

    private void setActive(RainbowCharmCatalog.Slot slot, int n) {
        if (n >= 0) {
            RainbowCharmCatalog.Definition definition = RainbowCharmCatalog.instance().require(n);
            if (definition.slot != slot || !this.owns(n)) {
                throw new IllegalArgumentException("Charm does not belong to slot " + String.valueOf((Object)slot));
            }
        }
        switch (slot) {
            case SURVIVAL: {
                this.survivalId = n;
                break;
            }
            case TACTICAL: {
                this.tacticalId = n;
                break;
            }
            case EXPLORATION: {
                this.explorationId = n;
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown charm slot " + String.valueOf((Object)slot));
            }
        }
    }
}

