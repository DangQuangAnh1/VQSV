/*
 * Decompiled with CFR 0.152.
 */
package vqsv.game;

enum BattleRuntimeState {
    NPC_VS_ENTRY(-4, "NPCVS"),
    P0_ENTRY(0, "P0"),
    P20_COMMAND(20, "P20"),
    P3_SKILL_LIST(3, "P3"),
    P6_TARGET_SELECT(6, "P6"),
    P21_CATCH_LIST(21, "P21"),
    P17_CATCH_RESULT(17, "P17"),
    P4_ITEM_LIST(4, "P4"),
    P16_ITEM_TARGET(16, "P16"),
    P5_PET_SWITCH(5, "P5"),
    P11_SHOP(11, "P11"),
    P10_RUN(10, "P10"),
    WARNING(-3, "WARN"),
    P2_SELECT_EXECUTE(2, "P2"),
    P7_RESOLVE(7, "P7"),
    P12_ACTIVE_QUEUE(12, "P12"),
    P13_ACTIVE_QUEUE(13, "P13"),
    P15_PLAYER_SWITCH(15, "P15"),
    P15_ENEMY_REPLACEMENT(15, "P15"),
    P1_DISPATCH(1, "P1"),
    P8_WIN(8, "P8"),
    P9_LOSE(9, "P9"),
    P24_LOSE_REVIVE(24, "P24"),
    EXIT_FADE(-1, "EXIT"),
    DONE(-2, "DONE");

    final int sourceId;
    final String label;

    private BattleRuntimeState(int n2, String string2) {
        this.sourceId = n2;
        this.label = string2;
    }
}

