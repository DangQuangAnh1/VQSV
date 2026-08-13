/*
 * Decompiled with CFR 0.152.
 */
package vqsv.battle.ui;

public final class PetStateDetailUiState {
    public static final int OVERVIEW_TAB_LEFT = 30;
    public static final int OVERVIEW_TAB_RIGHT = 73;
    public static final int STATS_TAB_LEFT = 74;
    public static final int STATS_TAB_RIGHT = 116;
    public static final int TRAITS_TAB_LEFT = 117;
    public static final int TRAITS_TAB_RIGHT = 161;
    public static final int SKILLS_TAB_LEFT = 162;
    public static final int SKILLS_TAB_RIGHT = 207;
    public static final int TAB_TOP = 68;
    public static final int TAB_BOTTOM = 79;
    public static final int SPECIES_ROW_LEFT = 30;
    public static final int SPECIES_ROW_RIGHT = 206;
    public static final int SPECIES_ROW_TOP = 113;
    public static final int SPECIES_ROW_BOTTOM = 127;
    public static final int PHYSICAL_ROW_LEFT = 30;
    public static final int PHYSICAL_ROW_RIGHT = 206;
    public static final int PHYSICAL_ROW_TOP = 128;
    public static final int PHYSICAL_ROW_BOTTOM = 142;
    private Page page = Page.OVERVIEW;
    private TraitDetail traitDetail = TraitDetail.SPECIES;
    private boolean leftHeld;
    private boolean rightHeld;

    public Page page() {
        return this.page;
    }

    public TraitDetail traitDetail() {
        return this.traitDetail;
    }

    public boolean showingTraits() {
        return this.page == Page.TRAITS;
    }

    public boolean showingOverview() {
        return this.page == Page.OVERVIEW;
    }

    public boolean showingStats() {
        return this.page == Page.STATS;
    }

    public boolean showingSkills() {
        return this.page == Page.SKILLS;
    }

    public void open() {
        this.reset();
    }

    public void close() {
        this.reset();
    }

    public void reset() {
        this.page = Page.OVERVIEW;
        this.traitDetail = TraitDetail.SPECIES;
        this.leftHeld = false;
        this.rightHeld = false;
    }

    public boolean handleKeyboard(boolean bl, boolean bl2) {
        boolean bl3 = bl && !this.leftHeld;
        boolean bl4 = bl2 && !this.rightHeld;
        this.leftHeld = bl;
        this.rightHeld = bl2;
        if (bl3 == bl4) {
            return false;
        }
        if (bl4) {
            if (this.page == Page.OVERVIEW) {
                this.page = Page.STATS;
            } else if (this.page == Page.STATS) {
                this.page = Page.TRAITS;
                this.traitDetail = TraitDetail.SPECIES;
            } else if (this.page == Page.TRAITS && this.traitDetail == TraitDetail.SPECIES) {
                this.traitDetail = TraitDetail.PHYSICAL;
            } else {
                this.page = this.page == Page.TRAITS ? Page.SKILLS : Page.OVERVIEW;
            }
        } else if (this.page == Page.OVERVIEW) {
            this.page = Page.SKILLS;
        } else if (this.page == Page.SKILLS) {
            this.page = Page.TRAITS;
            this.traitDetail = TraitDetail.PHYSICAL;
        } else if (this.page == Page.TRAITS && this.traitDetail == TraitDetail.PHYSICAL) {
            this.traitDetail = TraitDetail.SPECIES;
        } else {
            this.page = this.page == Page.TRAITS ? Page.STATS : Page.OVERVIEW;
        }
        return true;
    }

    public boolean handlePointer(int n, int n2) {
        if (PetStateDetailUiState.contains(n, n2, 30, 68, 73, 79)) {
            this.page = Page.OVERVIEW;
            return true;
        }
        if (PetStateDetailUiState.contains(n, n2, 74, 68, 116, 79)) {
            this.page = Page.STATS;
            return true;
        }
        if (PetStateDetailUiState.contains(n, n2, 117, 68, 161, 79)) {
            this.page = Page.TRAITS;
            return true;
        }
        if (PetStateDetailUiState.contains(n, n2, 162, 68, 207, 79)) {
            this.page = Page.SKILLS;
            return true;
        }
        if (this.page != Page.TRAITS) {
            return false;
        }
        if (PetStateDetailUiState.contains(n, n2, 30, 113, 206, 127)) {
            this.traitDetail = TraitDetail.SPECIES;
            return true;
        }
        if (PetStateDetailUiState.contains(n, n2, 30, 128, 206, 142)) {
            this.traitDetail = TraitDetail.PHYSICAL;
            return true;
        }
        return false;
    }

    private static boolean contains(int n, int n2, int n3, int n4, int n5, int n6) {
        return n >= n3 && n < n5 && n2 >= n4 && n2 < n6;
    }

    public static enum Page {
        OVERVIEW,
        STATS,
        TRAITS,
        SKILLS;

    }

    public static enum TraitDetail {
        SPECIES,
        PHYSICAL;

    }
}

