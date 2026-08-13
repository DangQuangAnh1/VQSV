/*
 * Decompiled with CFR 0.152.
 */
package vqsv.inventory;

import vqsv.data.UnifiedItemCatalog;
import vqsv.data.UnifiedItemRecord;
import vqsv.inventory.BagInventoryEngine;
import vqsv.inventory.EquipmentState;
import vqsv.inventory.MaterialInventoryEngine;
import vqsv.inventory.SpecialRewardState;
import vqsv.session.GameSession;

public final class UnifiedItemInventoryGateway {
    private static final int MAX_COUNT = 99;
    private final BagInventoryEngine bags = new BagInventoryEngine();
    private final MaterialInventoryEngine materials = new MaterialInventoryEngine();

    public AddResult add(GameSession<?, ?> gameSession, String string, int n) {
        if (gameSession == null || n <= 0) {
            return new AddResult(AddOutcome.REJECTED, null, 0, 0);
        }
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().requireActive(string);
        int n2 = this.count(gameSession, unifiedItemRecord);
        switch (unifiedItemRecord.inventoryKind) {
            case BAG: {
                this.bags.add(gameSession.inventory.bagItems, unifiedItemRecord.runtimeId, n, 0);
                break;
            }
            case MATERIAL: {
                this.materials.addStored(gameSession.inventory.materialItems, unifiedItemRecord.runtimeId, n);
                break;
            }
            case EQUIPMENT: {
                if (n2 != 0) break;
                gameSession.inventory.equipmentItems.add(new EquipmentState(unifiedItemRecord.runtimeId, false));
                break;
            }
            case SPECIAL: {
                SpecialRewardState specialRewardState = gameSession.inventory.specialRewards.computeIfAbsent(unifiedItemRecord.runtimeId, SpecialRewardState::new);
                specialRewardState.stackCount = Math.min(99, specialRewardState.stackCount + n);
                break;
            }
            case BADGE: {
                return new AddResult(AddOutcome.EXTERNAL_PROGRESSION_OWNER, unifiedItemRecord, n2, n2);
            }
            default: {
                throw new IllegalStateException("Unsupported Item inventory kind " + String.valueOf((Object)unifiedItemRecord.inventoryKind));
            }
        }
        return new AddResult(AddOutcome.ADDED, unifiedItemRecord, n2, this.count(gameSession, unifiedItemRecord));
    }

    public int count(GameSession<?, ?> gameSession, UnifiedItemRecord unifiedItemRecord) {
        if (gameSession == null || unifiedItemRecord == null) {
            return 0;
        }
        switch (unifiedItemRecord.inventoryKind) {
            case BAG: {
                return this.bags.count(gameSession.inventory.bagItems, unifiedItemRecord.runtimeId);
            }
            case MATERIAL: {
                return this.materials.count(gameSession.inventory.materialItems, unifiedItemRecord.runtimeId);
            }
            case EQUIPMENT: {
                for (EquipmentState equipmentState : gameSession.inventory.equipmentItems) {
                    if (equipmentState.id != unifiedItemRecord.runtimeId) continue;
                    return 1;
                }
                return 0;
            }
            case SPECIAL: {
                SpecialRewardState specialRewardState = gameSession.inventory.specialRewards.get(unifiedItemRecord.runtimeId);
                return specialRewardState == null ? 0 : Math.max(specialRewardState.unlocked ? 1 : 0, Math.max(0, specialRewardState.stackCount));
            }
        }
        return 0;
    }

    public UseResult attemptUse(GameSession<?, ?> gameSession, String string) {
        UnifiedItemRecord unifiedItemRecord = UnifiedItemCatalog.instance().requireActive(string);
        int n = this.count(gameSession, unifiedItemRecord);
        if (!unifiedItemRecord.mechanicsImplemented) {
            return new UseResult(UseOutcome.FEATURE_NOT_OPEN, unifiedItemRecord, n, n, "Ch\u1ee9c n\u0103ng c\u1ee7a v\u1eadt ph\u1ea9m n\u00e0y ch\u01b0a \u0111\u01b0\u1ee3c m\u1edf.");
        }
        return new UseResult(UseOutcome.DELEGATE_TO_EXISTING_OWNER, unifiedItemRecord, n, n, "");
    }

    public static final class AddResult {
        public final AddOutcome outcome;
        public final UnifiedItemRecord item;
        public final int before;
        public final int after;

        private AddResult(AddOutcome addOutcome, UnifiedItemRecord unifiedItemRecord, int n, int n2) {
            this.outcome = addOutcome;
            this.item = unifiedItemRecord;
            this.before = n;
            this.after = n2;
        }
    }

    public static enum AddOutcome {
        ADDED,
        EXTERNAL_PROGRESSION_OWNER,
        REJECTED;

    }

    public static final class UseResult {
        public final UseOutcome outcome;
        public final UnifiedItemRecord item;
        public final int before;
        public final int after;
        public final String message;

        private UseResult(UseOutcome useOutcome, UnifiedItemRecord unifiedItemRecord, int n, int n2, String string) {
            this.outcome = useOutcome;
            this.item = unifiedItemRecord;
            this.before = n;
            this.after = n2;
            this.message = string;
        }
    }

    public static enum UseOutcome {
        FEATURE_NOT_OPEN,
        DELEGATE_TO_EXISTING_OWNER;

    }
}

