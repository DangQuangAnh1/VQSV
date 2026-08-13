/*
 * Decompiled with CFR 0.152.
 */
package vqsv.world;

public final class RegionalShopRespawnPolicy {
    private static final Destination VILLAGE = new Destination("village", 1, 0, 4);
    private static final Destination BICH_THUY = new Destination("bich-thuy", 2, 1, 9);
    private static final Destination NGUYEN_MOC = new Destination("nguyen-moc", 3, 3, 14);
    private static final Destination NIEM_THO = new Destination("niem-tho", 4, 0, 5);
    private static final Destination HAC_THACH_NORTH = new Destination("hac-thach-north", 5, 3, 4);
    private static final Destination HAC_THACH_SOUTH = new Destination("hac-thach-south", 5, 5, 11);
    private static final Destination BLC = new Destination("blc", 4, 0, 5);
    private static final Destination THIEN_GIOI_GUARDIAN = new Destination("thien-gioi-guardian", 10, 6, 5);

    private RegionalShopRespawnPolicy() {
    }

    public static Destination resolveForStoryProgress(int n, int n2, int n3) {
        if ((n == 1 || n == 2) && n3 < 3) {
            return VILLAGE;
        }
        return RegionalShopRespawnPolicy.resolve(n, n2);
    }

    public static Destination resolve(int n, int n2) {
        switch (n) {
            case 1: {
                return VILLAGE;
            }
            case 2: {
                return BICH_THUY;
            }
            case 3: {
                return NGUYEN_MOC;
            }
            case 4: {
                return NIEM_THO;
            }
            case 5: {
                return n2 <= 3 ? HAC_THACH_NORTH : HAC_THACH_SOUTH;
            }
            case 6: {
                return HAC_THACH_SOUTH;
            }
            case 7: 
            case 8: {
                return BLC;
            }
            case 9: {
                return RegionalShopRespawnPolicy.gymDestination(n2);
            }
            case 10: {
                return RegionalShopRespawnPolicy.specialAreaDestination(n2);
            }
            case 11: {
                return RegionalShopRespawnPolicy.interiorDestination(n2);
            }
        }
        return null;
    }

    public static Destination byKey(String string) {
        if (string == null) {
            return null;
        }
        switch (string) {
            case "village": {
                return VILLAGE;
            }
            case "bich-thuy": {
                return BICH_THUY;
            }
            case "nguyen-moc": {
                return NGUYEN_MOC;
            }
            case "niem-tho": {
                return NIEM_THO;
            }
            case "hac-thach-north": {
                return HAC_THACH_NORTH;
            }
            case "hac-thach-south": {
                return HAC_THACH_SOUTH;
            }
            case "blc": {
                return BLC;
            }
            case "thien-gioi-guardian": {
                return THIEN_GIOI_GUARDIAN;
            }
        }
        return null;
    }

    public static Destination tinhVanGuardianRecovery() {
        return THIEN_GIOI_GUARDIAN;
    }

    private static Destination gymDestination(int n) {
        switch (n) {
            case 0: {
                return BICH_THUY;
            }
            case 1: {
                return NGUYEN_MOC;
            }
            case 2: 
            case 3: {
                return NIEM_THO;
            }
            case 4: {
                return HAC_THACH_NORTH;
            }
            case 5: 
            case 6: {
                return HAC_THACH_SOUTH;
            }
            case 7: {
                return BLC;
            }
        }
        return null;
    }

    private static Destination specialAreaDestination(int n) {
        if (n >= 9 && n <= 11) {
            return BICH_THUY;
        }
        if (n == 13 || n == 14) {
            return HAC_THACH_SOUTH;
        }
        if (n >= 0 && n <= 8 || n == 12) {
            return BLC;
        }
        return null;
    }

    private static Destination interiorDestination(int n) {
        switch (n) {
            case 0: 
            case 1: 
            case 12: 
            case 13: 
            case 16: {
                return NGUYEN_MOC;
            }
            case 2: {
                return HAC_THACH_SOUTH;
            }
            case 3: 
            case 28: {
                return BLC;
            }
            case 4: 
            case 5: 
            case 6: 
            case 7: {
                return VILLAGE;
            }
            case 8: 
            case 9: 
            case 10: 
            case 11: 
            case 14: {
                return BICH_THUY;
            }
            case 17: 
            case 18: 
            case 19: 
            case 20: 
            case 21: 
            case 22: {
                return NIEM_THO;
            }
            case 23: 
            case 24: 
            case 25: {
                return HAC_THACH_NORTH;
            }
            case 26: 
            case 27: {
                return HAC_THACH_SOUTH;
            }
        }
        return null;
    }

    public static final class Destination {
        public final String regionKey;
        public final int sceneId;
        public final int roomIndex;
        public final int transitionActorId;

        private Destination(String string, int n, int n2, int n3) {
            this.regionKey = string;
            this.sceneId = n;
            this.roomIndex = n2;
            this.transitionActorId = n3;
        }
    }
}

