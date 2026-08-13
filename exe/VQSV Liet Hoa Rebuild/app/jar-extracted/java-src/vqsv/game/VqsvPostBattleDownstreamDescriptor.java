/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

import vqsv.game.VqsvGameRuntime;
import vqsv.game.VqsvSourceOps;
import vqsv.inventory.SpecialRewardState;

final class VqsvPostBattleDownstreamDescriptor {
    static final VqsvPostBattleDownstreamDescriptor SCENE1_ROOM1_GROUP0_BUNNY = new VqsvPostBattleDownstreamDescriptor("scene1 room1 group0 Bunny").expectOp56(1, 50, 0).expectOp23(1, 0, 1).expectOp40("Tr\u1edf v\u1ec1 t\u00ecm tr\u01b0\u1edfng th\u00f4n!").expectOp14(1, 1, 0);
    static final VqsvPostBattleDownstreamDescriptor SCENE1_ROOM0_GROUP6_ELDER = new VqsvPostBattleDownstreamDescriptor("scene1 room0 group6 Elder").expectOp31(0, 0, 500).expectOp17(0, 4, 10).expectOp17(0, 11, 2).expectOp19(5, 1).expectOp23(1, 0, 4).expectOp23(1, 0, 5).expectOp45(2, "\u0110\u1ebfn B\u00edch Th\u1ee7y Th\u00e0nh.").expectOp40("Gi\u1edd c\u00f3 th\u1ec3 t\u1ef1 do di chuy\u1ec3n.").expectOp14(1, 0, 6);
    private final String label;
    private int op56Mode = Integer.MIN_VALUE;
    private int op56ActorId = -1;
    private int op56State;
    private int[][] op23 = new int[0][];
    private int[][] op17 = new int[0][];
    private int[] op19;
    private int[] op31;
    private int[] op14;
    private int op45TaskFlag = Integer.MIN_VALUE;
    private String op45Text;
    private String op40Text;

    private VqsvPostBattleDownstreamDescriptor(String string) {
        this.label = string;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp56(int n, int n2, int n3) {
        this.op56Mode = n;
        this.op56ActorId = n2;
        this.op56State = n3;
        return this;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp23(int n, int n2, int n3) {
        this.op23 = VqsvPostBattleDownstreamDescriptor.append(this.op23, new int[]{n, n2, n3});
        return this;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp17(int n, int n2, int n3) {
        this.op17 = VqsvPostBattleDownstreamDescriptor.append(this.op17, new int[]{n, n2, n3});
        return this;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp19(int n, int n2) {
        this.op19 = new int[]{n, n2};
        return this;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp31(int n, int n2, int n3) {
        this.op31 = new int[]{n, n2, n3};
        return this;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp45(int n, String string) {
        this.op45TaskFlag = n;
        this.op45Text = string;
        return this;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp40(String string) {
        this.op40Text = string;
        return this;
    }

    private VqsvPostBattleDownstreamDescriptor expectOp14(int n, int n2, int n3) {
        this.op14 = new int[]{n, n2, n3};
        return this;
    }

    void traceAndAssert(VqsvGameRuntime.Scene scene) {
        int n = scene.session.world.eventIndex;
        this.assertOp56(scene);
        this.assertOp31(scene);
        this.assertOp17(scene);
        this.assertOp19(scene);
        this.assertOp23(scene);
        this.assertOp14(scene);
        this.traceOp45(scene);
        this.traceOp40(scene);
        if (scene.session.world.eventIndex != n) {
            throw new IllegalStateException("Post-battle downstream descriptor mutated eventIndex for " + this.label + " before=" + n + " after=" + scene.session.world.eventIndex);
        }
        scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " trace/assert complete no eventIndex mutation");
    }

    private void assertOp56(VqsvGameRuntime.Scene scene) {
        if (this.op56Mode == Integer.MIN_VALUE) {
            return;
        }
        if (this.op56ActorId >= 0 && this.op56ActorId < scene.actors.length && scene.actors[this.op56ActorId] != null) {
            boolean bl;
            boolean bl2 = bl = this.op56Mode == 0;
            if (scene.actors[this.op56ActorId].visible != bl) {
                throw new IllegalStateException(this.label + " op56 actor visibility mismatch actor=" + this.op56ActorId + " expectedVisible=" + bl + " actual=" + scene.actors[this.op56ActorId].visible);
            }
        }
        scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op56 mode=" + this.op56Mode + " actor=" + this.op56ActorId + " state=" + this.op56State);
    }

    private void assertOp31(VqsvGameRuntime.Scene scene) {
        if (this.op31 == null) {
            return;
        }
        if (this.op31[0] == 0 && this.op31[1] == 0 && scene.session.inventory.currency.money < this.op31[2]) {
            throw new IllegalStateException(this.label + " op31 money missing expectedAtLeast=" + this.op31[2] + " actual=" + scene.session.inventory.currency.money);
        }
        scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op31 [" + this.op31[0] + "," + this.op31[1] + "," + this.op31[2] + "] money=" + scene.session.inventory.currency.money + " badges=" + scene.session.inventory.currency.badges);
    }

    private void assertOp17(VqsvGameRuntime.Scene scene) {
        for (int[] nArray : this.op17) {
            int n = nArray[1];
            int n2 = nArray[2];
            if (nArray[0] == 0 && VqsvSourceOps.sourceItemCount(scene, n) < n2) {
                throw new IllegalStateException(this.label + " op17 item missing item=" + n + " expectedAtLeast=" + n2 + " actual=" + VqsvSourceOps.sourceItemCount(scene, n));
            }
            scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op17 [" + nArray[0] + "," + n + "," + n2 + "] count=" + VqsvSourceOps.sourceItemCount(scene, n));
        }
    }

    private void assertOp19(VqsvGameRuntime.Scene scene) {
        boolean bl;
        if (this.op19 == null) {
            return;
        }
        SpecialRewardState specialRewardState = scene.session.inventory.specialRewards.get(this.op19[0]);
        int n = specialRewardState == null ? 0 : specialRewardState.stackCount;
        boolean bl2 = bl = specialRewardState != null && specialRewardState.unlocked;
        if (n < this.op19[1] && !bl) {
            throw new IllegalStateException(this.label + " op19 reward missing reward=" + this.op19[0] + " expectedQty=" + this.op19[1] + " stack=" + n + " unlocked=" + bl);
        }
        scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op19 [" + this.op19[0] + "," + this.op19[1] + "] stack=" + n + " unlocked=" + bl);
    }

    private void assertOp23(VqsvGameRuntime.Scene scene) {
        for (int[] nArray : this.op23) {
            if (!scene.session.story.eventState.sourceEventStateComplete(nArray[0], nArray[1], nArray[2])) {
                throw new IllegalStateException(this.label + " op23 event state incomplete [" + nArray[0] + "," + nArray[1] + "," + nArray[2] + "]=" + scene.session.story.eventState.sourceEventState(nArray[0], nArray[1], nArray[2]));
            }
            scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op23 [" + nArray[0] + "," + nArray[1] + "," + nArray[2] + "]=3");
        }
    }

    private void assertOp14(VqsvGameRuntime.Scene scene) {
        if (this.op14 == null) {
            return;
        }
        if (!scene.session.story.eventState.sourceEventStateComplete(this.op14[0], this.op14[1], this.op14[2])) {
            throw new IllegalStateException(this.label + " op14 event state incomplete [" + this.op14[0] + "," + this.op14[1] + "," + this.op14[2] + "]=" + scene.session.story.eventState.sourceEventState(this.op14[0], this.op14[1], this.op14[2]));
        }
        scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op14 [" + this.op14[0] + "," + this.op14[1] + "," + this.op14[2] + "]=3");
    }

    private void traceOp45(VqsvGameRuntime.Scene scene) {
        if (this.op45TaskFlag == Integer.MIN_VALUE) {
            return;
        }
        scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op45 taskFlag=" + this.op45TaskFlag + " text=\"" + this.op45Text + "\" game.c.t trace-only");
    }

    private void traceOp40(VqsvGameRuntime.Scene scene) {
        if (this.op40Text == null) {
            return;
        }
        scene.session.story.trace().add("PORTED/PARTIAL source PostBattleDownstreamDescriptor " + this.label + " op40 text=\"" + this.op40Text + "\"");
    }

    private static int[][] append(int[][] nArray, int[] nArray2) {
        int[][] nArrayArray = new int[nArray.length + 1][];
        System.arraycopy(nArray, 0, nArrayArray, 0, nArray.length);
        nArrayArray[nArray.length] = nArray2;
        return nArrayArray;
    }
}

